package ru.playsoftware.j2meloader.applist;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/** Latar XMB JAVAX: gelombang neon pelan + scanline cyberpunk. */
public class XmbBackgroundView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private long start = System.currentTimeMillis();

    public XmbBackgroundView(Context c) { super(c); }
    public XmbBackgroundView(Context c, @Nullable AttributeSet a) { super(c, a); }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        canvas.drawColor(Color.rgb(7, 11, 20));
        float t = (System.currentTimeMillis() - start) / 1000f;
        int[] colors = {Color.argb(46, 0, 229, 255), Color.argb(30, 255, 45, 149), Color.argb(22, 255, 213, 0)};
        for (int i = 0; i < 3; i++) {
            path.reset();
            float base = h * (0.32f + i * 0.16f);
            for (int x = 0; x <= w; x += 16) {
                float y = base + (float) Math.sin(x * 0.008f + t * (0.22f + i * 0.08f) + i * 1.7f) * h * 0.045f;
                if (x == 0) path.moveTo(x, y); else path.lineTo(x, y);
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2.5f - i * 0.5f);
            paint.setColor(colors[i]);
            canvas.drawPath(path, paint);
        }
        paint.setStrokeWidth(1f);
        paint.setColor(Color.argb(18, 255, 255, 255));
        for (int y = 0; y < h; y += 6) canvas.drawLine(0, y, w, y, paint);
        postInvalidateDelayed(50);
    }
}
