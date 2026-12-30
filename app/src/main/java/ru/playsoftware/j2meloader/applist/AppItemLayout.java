/*
 *  Copyright 2022 Yury Kharchenko
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package ru.playsoftware.j2meloader.applist;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ContextMenu;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.LinearLayoutCompat;

public class AppItemLayout extends LinearLayoutCompat {
	private AppItemMenuInfo menuInfo;
	private final GlassChamferDrawable glass = new GlassChamferDrawable();
	private final Runnable animator = new Runnable() {
		@Override public void run() {
			if (glass.isActive()) { glass.invalidateSelf(); postDelayed(this, 50); }
		}
	};

	public AppItemLayout(@NonNull Context context) {
		super(context);
		init();
	}

	public AppItemLayout(@NonNull Context context, @Nullable AttributeSet attrs) {
		super(context, attrs);
		init();
	}

	public AppItemLayout(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		init();
	}

	private void init() {
		setBackground(glass);
		setFocusable(true);
	}

	@Override
	protected void drawableStateChanged() {
		super.drawableStateChanged();
		boolean active = isFocused() || isPressed() || isSelected();
		glass.setActive(active);
		removeCallbacks(animator);
		if (active) post(animator);
	}

	@Override
	protected void onDetachedFromWindow() {
		removeCallbacks(animator);
		super.onDetachedFromWindow();
	}

	@Override
	protected ContextMenu.ContextMenuInfo getContextMenuInfo() {
		if (menuInfo == null) {
			menuInfo = new AppItemMenuInfo();
		}
		menuInfo.appItem = ((AppItem) getTag());
		return menuInfo;
	}

	public static class AppItemMenuInfo implements ContextMenu.ContextMenuInfo {
		public AppItem appItem;
	}
}
