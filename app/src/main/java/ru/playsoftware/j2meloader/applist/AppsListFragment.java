/*
 * Copyright 2015-2016 Nickolay Savchenko
 * Copyright 2017-2020 Nikita Shakarun
 * Copyright 2019-2026 Yury Kharchenko
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package ru.playsoftware.j2meloader.applist;

import static ru.playsoftware.j2meloader.util.Constants.KEY_APP_URI;
import static ru.playsoftware.j2meloader.util.Constants.PREF_APPS_VIEW;
import static ru.playsoftware.j2meloader.util.Constants.PREF_APP_SORT;
import static ru.playsoftware.j2meloader.util.Constants.PREF_LAST_PATH;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.pm.ShortcutManagerCompat;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.core.widget.TextViewCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.GridLayoutManager;

import com.google.android.material.textfield.TextInputLayout;
import com.nononsenseapps.filepicker.FilePickerActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import io.reactivex.Observable;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.disposables.Disposable;
import ru.playsoftware.j2meloader.R;
import ru.playsoftware.j2meloader.config.Config;
import ru.playsoftware.j2meloader.config.ProfileModel;
import ru.playsoftware.j2meloader.config.ProfilesManager;
import ru.playsoftware.j2meloader.config.ProfilesActivity;
import ru.playsoftware.j2meloader.databinding.DialogInputBinding;
import ru.playsoftware.j2meloader.databinding.FragmentAppslistBinding;
import ru.playsoftware.j2meloader.filepicker.FilteredFilePickerActivity;
import ru.playsoftware.j2meloader.info.AboutDialogFragment;
import ru.playsoftware.j2meloader.info.HelpDialogFragment;
import ru.playsoftware.j2meloader.settings.SettingsActivity;
import ru.playsoftware.j2meloader.util.AppUtils;
import ru.playsoftware.j2meloader.util.LogUtils;
import ru.woesss.j2me.installer.InstallerDialog;

public class AppsListFragment extends Fragment implements MenuProvider, AppsListAdapter.OnItemClickListener {

	private final ActivityResultLauncher<Void> openFileLauncher = registerForActivityResult(
			new ActivityResultContract<Void, java.util.List<Uri>>() {
				@NonNull
				@Override
				public Intent createIntent(@NonNull Context context, Void input) {
					Intent i = new Intent(context, FilteredFilePickerActivity.class);
					i.putExtra(FilePickerActivity.EXTRA_ALLOW_MULTIPLE, true);
					i.putExtra(FilePickerActivity.EXTRA_SINGLE_CLICK, false);
					i.putExtra(FilePickerActivity.EXTRA_ALLOW_CREATE_DIR, false);
					i.putExtra(FilePickerActivity.EXTRA_MODE, FilePickerActivity.MODE_FILE);
					String path = preferences.getString(PREF_LAST_PATH, null);
					if (path == null) {
						File dir = Environment.getExternalStorageDirectory();
						if (dir.canRead()) {
							path = dir.getAbsolutePath();
						}
					}
					i.putExtra(FilePickerActivity.EXTRA_START_PATH, path);
					return i;
				}

				@Override
				public java.util.List<Uri> parseResult(int resultCode, @Nullable Intent intent) {
					java.util.List<Uri> uris = new java.util.ArrayList<>();
					if (resultCode == Activity.RESULT_OK && intent != null) {
						if (intent.getClipData() != null) {
							for (int i = 0; i < intent.getClipData().getItemCount(); i++) {
								Uri u = intent.getClipData().getItemAt(i).getUri();
								if (u != null) uris.add(u);
							}
						}
						if (uris.isEmpty() && intent.getData() != null) uris.add(intent.getData());
					}
					return uris;
				}
			},
			this::onActivityResult);
	private final AppsListAdapter adapter = new AppsListAdapter(this);
	private Uri appUri;
	private SharedPreferences preferences;
	private AppListModel appListViewModel;
	private Disposable searchViewDisposable;
	private GridLayoutManager layoutManager;
	private FragmentAppslistBinding binding;
	private DividerItemDecoration itemDecoration;
	private int category = 0;
	private String activeCollection = null;
	private List<AppItem> allItems = new ArrayList<>();
	private final GlassChamferDrawable[] catDrawables = new GlassChamferDrawable[4];
	private AppItem pendingCoverItem;
	private final ActivityResultLauncher<String> backupLauncher = registerForActivityResult(
			new ActivityResultContracts.GetContent(), this::onBackupPicked);
	private final ActivityResultLauncher<String> coverLauncher = registerForActivityResult(
			new ActivityResultContracts.GetContent(), this::onCoverPicked);

	public static AppsListFragment newInstance(Uri data) {
		AppsListFragment fragment = new AppsListFragment();
		Bundle args = new Bundle();
		args.putParcelable(KEY_APP_URI, data);
		fragment.setArguments(args);
		return fragment;
	}

	@Override
	public void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		Bundle args = requireArguments();
		appUri = args.getParcelable(KEY_APP_URI);
		args.remove(KEY_APP_URI);
		FragmentActivity activity = requireActivity();
		preferences = PreferenceManager.getDefaultSharedPreferences(activity);
		appListViewModel = new ViewModelProvider(activity).get(AppListModel.class);
	}


	@Override
	public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
		binding = FragmentAppslistBinding.inflate(inflater, container, false);
		return binding.getRoot();
	}

	@Override
	public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
		MenuHost menuHost = requireActivity();
		menuHost.addMenuProvider(this, getViewLifecycleOwner());

		int viewType = preferences.getInt(PREF_APPS_VIEW, AppsListAdapter.LAYOUT_TYPE_GRID);
		int spanCount;
		if (viewType == AppsListAdapter.LAYOUT_TYPE_GRID) {
			spanCount = getResources().getConfiguration().screenWidthDp / 90;
		} else {
			spanCount = 1;
			itemDecoration = new DividerItemDecoration(view.getContext(), DividerItemDecoration.VERTICAL);
			binding.list.addItemDecoration(itemDecoration);
		}
		adapter.setLayout(viewType);
		layoutManager = new GridLayoutManager(requireContext(), spanCount);
		requireActivity().addOnConfigurationChangedListener(configuration -> {
			if (adapter.getItemViewType(0) == AppsListAdapter.LAYOUT_TYPE_GRID) {
				layoutManager.setSpanCount(configuration.screenWidthDp / 90);
			}
		});
		for (int i = 0; i < 4; i++) catDrawables[i] = new GlassChamferDrawable();
		GlassChamferDrawable catGlass = catDrawables[0];
		catGlass.setActive(true);
		binding.catFavorit.setBackground(catDrawables[1]);
		binding.catTerakhir.setBackground(catDrawables[2]);
		binding.catKoleksi.setBackground(catDrawables[3]);
		binding.catSemua.setBackground(catGlass);
		binding.catSemua.post(new Runnable() {
			@Override public void run() {
				for (GlassChamferDrawable d : catDrawables) if (d != null) d.invalidateSelf();
				binding.catSemua.postDelayed(this, 50);
			}
		});
		binding.catSemua.setOnClickListener(v -> setCategory(0));
		binding.catFavorit.setOnClickListener(v -> setCategory(1));
		binding.catTerakhir.setOnClickListener(v -> setCategory(2));
		binding.catKoleksi.setOnClickListener(v -> showCollections());
		binding.catAtur.setOnClickListener(v ->
				startActivity(new Intent(requireContext(), SettingsActivity.class)));
		binding.list.setLayoutManager(layoutManager);
		binding.list.setAdapter(adapter);
		binding.fab.setOnClickListener(v -> openFileLauncher.launch(null));
		appListViewModel.getAppList().observe(getViewLifecycleOwner(), this::onDbUpdated);
	}

	@Override
	public void onDestroy() {
		if (searchViewDisposable != null) {
			searchViewDisposable.dispose();
		}
		super.onDestroy();
	}


	private Set<String> favoriteIds() {
		return new HashSet<>(preferences.getStringSet("javax_favorites", new HashSet<>()));
	}

	private List<String> recentIds() {
		String raw = preferences.getString("javax_recent", "");
		List<String> out = new ArrayList<>();
		if (!raw.isEmpty()) for (String id : raw.split(",")) out.add(id);
		return out;
	}

	private java.util.Map<String, String> collectionMap() {
		java.util.Map<String, String> map = new java.util.HashMap<>();
		for (String e : preferences.getStringSet("javax_collections", new HashSet<>())) {
			int i = e.indexOf('=');
			if (i > 0) map.put(e.substring(0, i), e.substring(i + 1));
		}
		return map;
	}

	private void setCategory(int cat) {
		category = cat;
		if (cat != 3) activeCollection = null;
		for (int i = 0; i < 4; i++) if (catDrawables[i] != null) catDrawables[i].setActive(i == cat);
		applyCategory();
	}

	private void showCollections() {
		java.util.Map<String, String> map = collectionMap();
		if (map.isEmpty()) {
			Toast.makeText(requireContext(),
				"Belum ada koleksi. Tekan lama game, pilih Masuk Koleksi.",
				Toast.LENGTH_LONG).show();
			return;
		}
		List<String> names = new ArrayList<>(new HashSet<>(map.values()));
		java.util.Collections.sort(names);
		names.add(0, "Semua Koleksi");
		new AlertDialog.Builder(requireActivity())
				.setTitle("Koleksi")
				.setItems(names.toArray(new String[0]), (d, which) -> {
					activeCollection = which == 0 ? null : names.get(which);
					setCategory(3);
				}).show();
	}

	private void applyCategory() {
		List<AppItem> out = new ArrayList<>();
		if (category == 1) {
			Set<String> fav = favoriteIds();
			for (AppItem it : allItems) if (fav.contains(String.valueOf(it.getId()))) out.add(it);
		} else if (category == 2) {
			for (String id : recentIds())
				for (AppItem it : allItems)
					if (String.valueOf(it.getId()).equals(id)) out.add(it);
		} else if (category == 3) {
			java.util.Map<String, String> map = collectionMap();
			for (AppItem it : allItems) {
				String name = map.get(String.valueOf(it.getId()));
				if (name != null && (activeCollection == null || activeCollection.equals(name))) out.add(it);
			}
		} else {
			out.addAll(allItems);
		}
		adapter.submitList(out);
		if (out.isEmpty()) {
			binding.empty.setText(category == 1 ? "Belum ada favorit. Tekan lama game untuk menandai."
					: category == 2 ? "Belum ada game yang dimainkan."
					: category == 3 ? "Koleksi ini kosong."
					: getString(R.string.no_data_for_display));
			binding.empty.setVisibility(View.VISIBLE);
		} else {
			binding.empty.setVisibility(View.GONE);
		}
	}

	private void toggleFavorite(AppItem item) {
		Set<String> fav = favoriteIds();
		String id = String.valueOf(item.getId());
		if (fav.contains(id)) { fav.remove(id); Toast.makeText(requireContext(), "Dihapus dari Favorit", Toast.LENGTH_SHORT).show(); }
		else { fav.add(id); Toast.makeText(requireContext(), "Masuk Favorit", Toast.LENGTH_SHORT).show(); }
		preferences.edit().putStringSet("javax_favorites", fav).apply();
		applyCategory();
	}

	private void assignCollection(AppItem item) {
		TextInputLayout layout = DialogInputBinding.inflate(getLayoutInflater()).getRoot();
		EditText editText = Objects.requireNonNull(layout.getEditText());
		String current = collectionMap().get(String.valueOf(item.getId()));
		if (current != null) editText.setText(current);
		new AlertDialog.Builder(requireActivity())
				.setTitle("Nama Koleksi")
				.setView(layout)
				.setPositiveButton(android.R.string.ok, (d, i) -> {
					String name = editText.getText().toString().trim();
					java.util.Map<String, String> map = collectionMap();
					if (name.isEmpty()) map.remove(String.valueOf(item.getId()));
					else map.put(String.valueOf(item.getId()), name);
					Set<String> set = new HashSet<>();
					for (java.util.Map.Entry<String, String> e : map.entrySet()) set.add(e.getKey() + "=" + e.getValue());
					preferences.edit().putStringSet("javax_collections", set).apply();
					applyCategory();
				})
				.setNegativeButton(android.R.string.cancel, null)
				.show();
	}

	private void alertRename(AppItem item) {
		TextInputLayout layout = DialogInputBinding.inflate(getLayoutInflater()).getRoot();
		EditText editText = Objects.requireNonNull(layout.getEditText());
		editText.setText(item.getTitle());
		AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity())
				.setTitle(R.string.action_context_rename)
				.setView(layout)
				.setPositiveButton(android.R.string.ok, (dialogInterface, i) -> {
					String title = editText.getText().toString().trim();
					if (title.equals("")) {
						Toast.makeText(getActivity(), R.string.error, Toast.LENGTH_SHORT).show();
					} else {
						item.setTitle(title);
						appListViewModel.updateApp(item);
					}
				})
				.setNegativeButton(android.R.string.cancel, null);
		builder.show();
	}

	private void alertDelete(AppItem item) {
		AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity())
				.setTitle(android.R.string.dialog_alert_title)
				.setMessage(R.string.message_delete)
				.setPositiveButton(android.R.string.ok, (dialogInterface, i) ->
						appListViewModel.deleteApp(item))
				.setNegativeButton(android.R.string.cancel, null);
		builder.show();
	}

	@Override
	public void onClick(AppItem item) {
		List<String> recent = recentIds();
		recent.remove(String.valueOf(item.getId()));
		recent.add(0, String.valueOf(item.getId()));
		while (recent.size() > 30) recent.remove(recent.size() - 1);
		preferences.edit().putString("javax_recent", String.join(",", recent)).apply();
		snapshotData(item, "otomatis-sebelum-main", true);
		Config.startApp(requireContext(), item.getTitle(), item.getPathExt());
	}

	@Override
	public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
									ContextMenu.ContextMenuInfo menuInfo) {
		MenuInflater inflater = requireActivity().getMenuInflater();
		inflater.inflate(R.menu.context_main, menu);
		if (!ShortcutManagerCompat.isRequestPinShortcutSupported(requireContext())) {
			menu.findItem(R.id.action_context_shortcut).setVisible(false);
		}

		AppItem appItem = ((AppItemLayout.AppItemMenuInfo) menuInfo).appItem;
		if (!new File(appItem.getPathExt() + Config.MIDLET_RES_FILE).exists()) {
			menu.findItem(R.id.action_context_reinstall).setVisible(false);
		}
	}

	@Override
	public boolean onContextItemSelected(MenuItem item) {
		AppItem appItem = ((AppItemLayout.AppItemMenuInfo) Objects.requireNonNull(item.getMenuInfo())).appItem;
		int itemId = item.getItemId();
		if (itemId == R.id.action_context_favorite) {
			toggleFavorite(appItem);
		} else if (itemId == R.id.action_context_collection) {
			assignCollection(appItem);
		} else if (itemId == R.id.action_context_vault) {
			showVault(appItem);
		} else if (itemId == R.id.action_context_preset) {
			showPresets(appItem);
		} else if (itemId == R.id.action_context_cover) {
			pendingCoverItem = appItem;
			coverLauncher.launch("image/*");
		} else if (itemId == R.id.action_context_shortcut) {
			AppUtils.addShortcut(requireActivity(), appItem);
		} else if (itemId == R.id.action_context_rename) {
			alertRename(appItem);
		} else if (itemId == R.id.action_context_settings) {
			Config.openSettings(requireActivity(), appItem.getTitle(), appItem.getPathExt());
		} else if (itemId == R.id.action_context_reinstall) {
			InstallerDialog.newInstance(appItem.getId()).show(getParentFragmentManager(), "installer");
		} else if (itemId == R.id.action_context_delete) {
			alertDelete(appItem);
		} else {
			return super.onContextItemSelected(item);
		}
		return true;
	}





	private File gameDataDir(AppItem item) {
		return new File(Config.getDataDir(), new File(item.getPathExt()).getName());
	}

	private File vaultDir(AppItem item) {
		return new File(Config.getEmulatorDir() + "/vault", new File(item.getPathExt()).getName());
	}

	private void snapshotData(AppItem item, String slot, boolean silent) {
		new Thread(() -> {
			try {
				File dest = new File(vaultDir(item), slot);
				deleteDir(dest);
				copyDir(gameDataDir(item), dest);
				if (!silent) requireActivity().runOnUiThread(() ->
						Toast.makeText(requireContext(), "Snapshot tersimpan: " + slot,
								Toast.LENGTH_SHORT).show());
			} catch (IOException ignored) {
			}
		}).start();
	}

	private void deleteDir(File f) {
		if (!f.exists()) return;
		File[] children = f.listFiles();
		if (children != null) for (File c : children) deleteDir(c);
		f.delete();
	}

	private void showVault(AppItem item) {
		File[] slots = vaultDir(item).listFiles(File::isDirectory);
		java.util.List<String> names = new ArrayList<>();
		names.add("Buat Snapshot Baru");
		if (slots != null) {
			java.util.Arrays.sort(slots, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
			for (File slot : slots) names.add("Pulihkan: " + slot.getName());
		}
		new AlertDialog.Builder(requireContext())
				.setTitle("Save Vault")
				.setItems(names.toArray(new String[0]), (d, which) -> {
					if (which == 0) {
						String stamp = new java.text.SimpleDateFormat("yyyyMMdd-HHmmss",
								java.util.Locale.US).format(new java.util.Date());
						snapshotData(item, stamp, false);
					} else {
						File slot = slots[which - 1];
						new Thread(() -> {
							try {
								deleteDir(gameDataDir(item));
								copyDir(slot, gameDataDir(item));
								requireActivity().runOnUiThread(() ->
										Toast.makeText(requireContext(),
												"Snapshot dipulihkan: " + slot.getName(),
												Toast.LENGTH_SHORT).show());
							} catch (IOException ignored) {
							}
						}).start();
					}
				})
				.show();
	}

	private void exportBackup() {
		Toast.makeText(requireContext(), "Membuat backup...", Toast.LENGTH_SHORT).show();
		new Thread(() -> {
			try {
				File outDir = Environment.getExternalStoragePublicDirectory(
						Environment.DIRECTORY_DOWNLOADS);
				String stamp = new java.text.SimpleDateFormat("yyyyMMdd-HHmmss",
						java.util.Locale.US).format(new java.util.Date());
				File out = new File(outDir, "javax-backup-" + stamp + ".zip");
				try (java.util.zip.ZipOutputStream zip = new java.util.zip.ZipOutputStream(
						new FileOutputStream(out))) {
					String base = Config.getEmulatorDir();
					for (String part : new String[]{"converted", "configs", "data", "vault"}) {
						zipDir(zip, new File(base, part), part);
					}
					zip.putNextEntry(new java.util.zip.ZipEntry("javax-prefs.txt"));
					String prefs = "favorites=" + preferences.getStringSet("javax_favorites", new HashSet<>())
							+ "\nrecent=" + preferences.getString("javax_recent", "")
							+ "\ncollections=" + preferences.getStringSet("javax_collections", new HashSet<>());
					zip.write(prefs.getBytes(java.nio.charset.StandardCharsets.UTF_8));
					zip.closeEntry();
				}
				requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(),
						"Backup tersimpan: Download/" + out.getName(), Toast.LENGTH_LONG).show());
			} catch (IOException e) {
				requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(),
						"Gagal membuat backup", Toast.LENGTH_SHORT).show());
			}
		}).start();
	}

	private void zipDir(java.util.zip.ZipOutputStream zip, File dir, String prefix) throws IOException {
		File[] children = dir.listFiles();
		if (children == null) return;
		for (File child : children) {
			String entry = prefix + "/" + child.getName();
			if (child.isDirectory()) {
				zipDir(zip, child, entry);
			} else {
				zip.putNextEntry(new java.util.zip.ZipEntry(entry));
				try (InputStream in = new java.io.FileInputStream(child)) {
					byte[] buf = new byte[8192];
					int len;
					while ((len = in.read(buf)) > 0) zip.write(buf, 0, len);
				}
				zip.closeEntry();
			}
		}
	}

	private void onBackupPicked(Uri uri) {
		if (uri == null) return;
		Toast.makeText(requireContext(), "Mengimpor backup...", Toast.LENGTH_SHORT).show();
		new Thread(() -> {
			int count = 0;
			try (InputStream in = requireContext().getContentResolver().openInputStream(uri);
					java.util.zip.ZipInputStream zip = new java.util.zip.ZipInputStream(in)) {
				java.util.zip.ZipEntry entry;
				File base = new File(Config.getEmulatorDir());
				String basePath = base.getCanonicalPath();
				while ((entry = zip.getNextEntry()) != null) {
					File dest = new File(base, entry.getName());
					if (!dest.getCanonicalPath().startsWith(basePath)) continue;
					if (entry.isDirectory()) {
						dest.mkdirs();
					} else {
						if (dest.getParentFile() != null) dest.getParentFile().mkdirs();
						try (FileOutputStream out = new FileOutputStream(dest)) {
							byte[] buf = new byte[8192];
							int len;
							while ((len = zip.read(buf)) > 0) out.write(buf, 0, len);
						}
						count++;
					}
					zip.closeEntry();
				}
			} catch (IOException ignored) {
			}
			int result = count;
			requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(),
					result > 0 ? "Backup terimpor (" + result + " file). Game baru: pakai Impor Library Lama bila belum muncul."
							: "Gagal mengimpor backup",
					Toast.LENGTH_LONG).show());
		}).start();
	}

	private void importOldLibrary() {
		Toast.makeText(requireContext(), "Memindai library JL-Mod / J2ME Loader lama...",
				Toast.LENGTH_SHORT).show();
		new Thread(() -> {
			int imported = 0;
			String[] oldDirs = {"JL-Mod", "J2ME-Loader", "J2ME Loader"};
			File storage = Environment.getExternalStorageDirectory();
			for (String oldName : oldDirs) {
				File converted = new File(storage, oldName + "/converted");
				File[] games = converted.listFiles();
				if (games == null) continue;
				for (File game : games) {
					if (!game.isDirectory()) continue;
					if (!new File(game, "res.jar").exists()) continue;
					File dest = new File(Config.getAppDir(), game.getName());
					if (dest.exists()) continue;
					try {
						copyDir(game, dest);
						copyDir(new File(storage, oldName + "/configs/" + game.getName()),
								new File(Config.getConfigsDir(), game.getName()));
						copyDir(new File(storage, oldName + "/data/" + game.getName()),
								new File(Config.getDataDir(), game.getName()));
						appListViewModel.addApp(new AppItem(game.getName(), game.getName(),
								"Impor " + oldName, ""));
						imported++;
					} catch (IOException ignored) {
					}
				}
			}
			int result = imported;
			requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(),
					result > 0 ? result + " game terimpor dari library lama"
							: "Tidak ada game baru di folder JL-Mod / J2ME-Loader lama",
					Toast.LENGTH_LONG).show());
		}).start();
	}

	private void copyDir(File src, File dest) throws IOException {
		if (!src.exists()) return;
		if (src.isDirectory()) {
			dest.mkdirs();
			File[] children = src.listFiles();
			if (children != null) {
				for (File child : children) copyDir(child, new File(dest, child.getName()));
			}
		} else {
			if (dest.getParentFile() != null) dest.getParentFile().mkdirs();
			try (InputStream in = new java.io.FileInputStream(src);
					FileOutputStream out = new FileOutputStream(dest)) {
				byte[] buf = new byte[8192];
				int len;
				while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
			}
		}
	}

	private void showPresets(AppItem appItem) {
		String[] names = {"Nokia 240x320", "Nokia 176x208", "Sony Ericsson 240x320",
				"Nokia 128x160", "Layar Penuh"};
		int[][] sizes = {{240, 320}, {176, 208}, {240, 320}, {128, 160}, {0, 0}};
		new AlertDialog.Builder(requireContext())
				.setTitle("Preset Perangkat")
				.setItems(names, (d, which) -> applyPreset(appItem, names[which], sizes[which][0], sizes[which][1]))
				.show();
	}

	private void applyPreset(AppItem appItem, String name, int width, int height) {
		String path = appItem.getPathExt();
		String dirName = new File(path).getName();
		File configDir = new File(Config.getConfigsDir(), dirName);
		configDir.mkdirs();
		ProfileModel params = ProfilesManager.loadConfig(configDir);
		if (params == null) params = new ProfileModel(configDir);
		params.dir = configDir;
		params.screenWidth = width;
		params.screenHeight = height;
		params.screenScaleToFit = true;
		params.screenKeepAspectRatio = width != 0;
		params.forceFullscreen = width == 0;
		params.showKeyboard = true;
		params.touchInput = true;
		boolean ok = ProfilesManager.saveConfig(params);
		Toast.makeText(requireContext(),
				ok ? "Preset " + name + " terpasang" : "Gagal memasang preset",
				Toast.LENGTH_SHORT).show();
	}

	private void onCoverPicked(Uri uri) {
		if (uri == null || pendingCoverItem == null) return;
		AppItem target = pendingCoverItem;
		pendingCoverItem = null;
		try (InputStream in = requireContext().getContentResolver().openInputStream(uri)) {
			Bitmap bmp = BitmapFactory.decodeStream(in);
			if (bmp == null) throw new IOException("gambar tidak terbaca");
			int max = 512;
			if (bmp.getWidth() > max || bmp.getHeight() > max) {
				float scale = Math.min((float) max / bmp.getWidth(), (float) max / bmp.getHeight());
				bmp = Bitmap.createScaledBitmap(bmp, Math.max(1, Math.round(bmp.getWidth() * scale)),
						Math.max(1, Math.round(bmp.getHeight() * scale)), true);
			}
			File out = new File(target.getImagePathExt());
			if (out.getParentFile() != null) out.getParentFile().mkdirs();
			try (FileOutputStream fos = new FileOutputStream(out)) {
				bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
			}
			adapter.notifyDataSetChanged();
			Toast.makeText(requireContext(), "Cover kustom terpasang", Toast.LENGTH_SHORT).show();
		} catch (Exception e) {
			Toast.makeText(requireContext(), "Gagal memasang cover", Toast.LENGTH_SHORT).show();
		}
	}

	@Override
	public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
		menuInflater.inflate(R.menu.main, menu);
		final MenuItem searchItem = menu.findItem(R.id.action_search);
		SearchView searchView = (SearchView) Objects.requireNonNull(searchItem.getActionView());
		if (searchViewDisposable != null) {
			searchViewDisposable.dispose();
		}
		searchViewDisposable = Observable.create((ObservableOnSubscribe<String>) emitter ->
						searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
							@Override
							public boolean onQueryTextSubmit(String query) {
								emitter.onNext(query);
								return true;
							}

							@Override
							public boolean onQueryTextChange(String newText) {
								emitter.onNext(newText);
								return true;
							}
						})).debounce(300, TimeUnit.MILLISECONDS)
				.map(String::toLowerCase)
				.distinctUntilChanged()
				.subscribe(appListViewModel::setAppListFilter);
		int type = preferences.getInt(PREF_APPS_VIEW, AppsListAdapter.LAYOUT_TYPE_GRID);
		if (type == AppsListAdapter.LAYOUT_TYPE_LIST) {
			menu.findItem(R.id.action_view).setIcon(R.drawable.ic_action_apps_view_grid);
		}
	}

	@SuppressLint("NotifyDataSetChanged")
	@Override
	public boolean onMenuItemSelected(MenuItem item) {
		FragmentActivity activity = requireActivity();
		int itemId = item.getItemId();
		if (itemId == R.id.action_about) {
			AboutDialogFragment aboutDialogFragment = new AboutDialogFragment();
			aboutDialogFragment.show(getChildFragmentManager(), "about");
		} else if (itemId == R.id.action_profiles) {
			Intent intentProfiles = new Intent(activity, ProfilesActivity.class);
			startActivity(intentProfiles);
		} else if (item.getItemId() == R.id.action_settings) {
			startActivity(new Intent(activity, SettingsActivity.class));
		} else if (itemId == R.id.action_help) {
			HelpDialogFragment helpDialogFragment = new HelpDialogFragment();
			helpDialogFragment.show(getChildFragmentManager(), "help");
		} else if (itemId == R.id.action_save_log) {
			try {
				LogUtils.writeLog();
				Toast.makeText(activity, R.string.log_saved, Toast.LENGTH_SHORT).show();
			} catch (IOException e) {
				e.printStackTrace();
				Toast.makeText(activity, R.string.error, Toast.LENGTH_SHORT).show();
			}
		} else if (itemId == R.id.action_exit_app) {
			activity.finish();
		} else if (itemId == R.id.action_sort) {
			showSortDialog();
		} else if (itemId == R.id.action_view) {
			int viewType = adapter.getItemViewType(0);
			viewType = (viewType + 1) % 2;
			if (viewType == AppsListAdapter.LAYOUT_TYPE_LIST) {
				item.setIcon(R.drawable.ic_action_apps_view_grid);
			} else {
				item.setIcon(R.drawable.ic_action_apps_view_list);
			}
			int spanCount;
			if (viewType == AppsListAdapter.LAYOUT_TYPE_GRID) {
				spanCount = getResources().getConfiguration().screenWidthDp / 90;
				if (itemDecoration != null) {
					binding.list.removeItemDecoration(itemDecoration);
				}
			} else {
				spanCount = 1;
				if (itemDecoration == null) {
					itemDecoration = new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL);
				}
				binding.list.addItemDecoration(itemDecoration);
			}
			layoutManager.setSpanCount(spanCount);
			adapter.setLayout(viewType);
			adapter.notifyDataSetChanged();
			preferences.edit().putInt(PREF_APPS_VIEW, viewType).apply();
		} else {
			return false;
		}
		return true;
	}

	private void showSortDialog() {
		int variant = preferences.getInt(PREF_APP_SORT, 0);
		FragmentActivity activity = requireActivity();
		AlertDialog.Builder builder = new AlertDialog.Builder(activity)
				.setTitle(R.string.pref_app_sort_title)
				.setAdapter(new SortAdapter(activity, variant), (d, v) -> setSort(v));
		builder.show();
	}

	private void setSort(int sortVariant) {
		if (preferences.getInt(PREF_APP_SORT, 0) == sortVariant) {
			sortVariant |= 0x80000000;
		}
		preferences.edit().putInt(PREF_APP_SORT, sortVariant).apply();
	}

	private void onDbUpdated(List<AppItem> items) {
		allItems = items;
		applyCategory();
		if (items.isEmpty()) {
			String filter = appListViewModel.getAppFilter();
			if (filter.isEmpty()) {
				binding.empty.setText(R.string.no_data_for_display);
			} else {
				binding.empty.setText(getResources().getString(R.string.msg_no_matches, filter));
			}
			binding.empty.setVisibility(View.VISIBLE);
		} else {
			binding.empty.setVisibility(View.GONE);
		}
		if (appUri != null) {
			InstallerDialog.newInstance(appUri).show(getParentFragmentManager(), "installer");
			appUri = null;
		}
	}

	private final java.util.ArrayDeque<Uri> installQueue = new java.util.ArrayDeque<>();
	private boolean installerWatching;

	private void onActivityResult(java.util.List<Uri> uris) {
		if (uris == null || uris.isEmpty()) {
			return;
		}
		preferences.edit()
				.putString(PREF_LAST_PATH, uris.get(0).getPath())
				.apply();
		installQueue.addAll(uris);
		if (uris.size() > 1) {
			android.widget.Toast.makeText(requireContext(),
					uris.size() + " file antre instal", android.widget.Toast.LENGTH_SHORT).show();
		}
		showNextInstaller();
	}

	private void showNextInstaller() {
		if (getParentFragmentManager().findFragmentByTag("installer") != null) {
			if (!installerWatching) {
				installerWatching = true;
				new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
					installerWatching = false;
					showNextInstaller();
				}, 700);
			}
			return;
		}
		Uri next = installQueue.poll();
		if (next != null) {
			InstallerDialog.newInstance(next).show(getParentFragmentManager(), "installer");
			showNextInstaller();
		}
	}

	private static class SortAdapter extends ArrayAdapter<String> {
		private final int variant;
		private final Drawable drawableArrowDown;
		private final Drawable drawableArrowUp;

		public SortAdapter(Context context, int variant) {
			super(context,
					android.R.layout.simple_list_item_1,
					context.getResources().getStringArray(R.array.pref_app_sort_entries));
			this.variant = variant;
			drawableArrowDown = AppCompatResources.getDrawable(context, R.drawable.ic_arrow_down);
			drawableArrowUp = AppCompatResources.getDrawable(context, R.drawable.ic_arrow_up);
		}

		@NonNull
		@Override
		public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
			TextView tv = (TextView) super.getView(position, convertView, parent);
			if ((variant & 0x7FFFFFFF) == position) {
				TextViewCompat.setCompoundDrawablesRelativeWithIntrinsicBounds(tv, null, null,
						variant >= 0 ? drawableArrowDown : drawableArrowUp, null);
			} else {
				tv.setCompoundDrawables(null, null, null, null);
			}
			return tv;
		}
	}
}
