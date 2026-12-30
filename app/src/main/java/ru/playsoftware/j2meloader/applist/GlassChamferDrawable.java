package ru.playsoftware.j2meloader.applist;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Panel sudut potong futuristik JAVAX.
 * Terpilih/fokus: glass kaca + ular neon cyan satu warna mengikuti perimeter.
 */
public class GlassChamferDrawable extends Drawable {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private boolean active;

    public void setActive(boolean active) {
        if (this.active != active) { this.active = active; invalidateSelf(); }
    }
    public boolean isActive() { return active; }

    private Path chamferPath(float l, float t, float r, float b, float c) {
        path.reset();
        path.moveTo(l + c, t);
        path.lineTo(r - c, t); path.lineTo(r, t + c);
        path.lineTo(r, b - c); path.lineTo(r - c, b);
        path.lineTo(l + c, b); path.lineTo(l, b - c);
        path.lineTo(l, t + c); path.close();
        return path;
    }

    @Override public void draw(@NonNull Canvas canvas) {
        float l = getBounds().left + 3, t = getBounds().top + 3;
        float r = getBounds().right - 3, b = getBounds().bottom - 3;
        float cut = Math.min(18f, (b - t) * 0.32f);
        Path p = chamferPath(l, t, r, b, cut);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(active ? Color.argb(56, 0, 229, 255) : Color.argb(34, 16, 28, 48));
        canvas.drawPath(p, fill);
        if (active) {
            // pantulan glass menyapu permukaan
            float sweep = ((System.currentTimeMillis() % 2400) / 2400f) * (r - l + 160) - 80;
            canvas.save(); canvas.clipPath(p);
            fill.setColor(Color.argb(28, 255, 255, 255));
            Path shine = new Path();
            shine.moveTo(l + sweep, b); shine.lineTo(l + sweep + 46, t);
            shine.lineTo(l + sweep + 92, t); shine.lineTo(l + sweep + 46, b); shine.close();
            canvas.drawPath(shine, fill);
            canvas.restore();
        }
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(active ? 2f : 1.2f);
        stroke.setColor(active ? Color.argb(120, 0, 229, 255) : Color.argb(70, 0, 229, 255));
        canvas.drawPath(p, stroke);
        if (active) {
            // ular neon cyan solid satu warna, mengikuti perimeter sudut potong
            PathMeasure measure = new PathMeasure(p, true);
            float len = measure.getLength();
            float seg = len * 0.28f;
            float offset = (System.currentTimeMillis() % 1800) / 1800f * len;
            stroke.setStrokeWidth(3.4f);
            stroke.setColor(Color.rgb(0, 229, 255));
            stroke.setShadowLayer(9f, 0, 0, Color.rgb(0, 229, 255));
            Path snake = new Path();
            float end = offset + seg;
            if (end <= len) {
                measure.getSegment(offset, end, snake, true);
            } else {
                measure.getSegment(offset, len, snake, true);
                Path rest = new Path();
                measure.getSegment(0, end - len, rest, true);
                snake.addPath(rest);
            }
            canvas.drawPath(snake, stroke);
            stroke.clearShadowLayer();
        }
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(@Nullable ColorFilter colorFilter) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
