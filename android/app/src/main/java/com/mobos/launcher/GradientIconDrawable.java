package com.mobos.launcher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Dessine un drawable avec un dégradé appliqué à son alpha : les traits et
 * les pleins de l’icône prennent le dégradé, le fond reste transparent.
 */
final class GradientIconDrawable extends Drawable {

    private final Drawable source;
    private final int[] colors;
    private final Paint gradient = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Bitmap mask;
    private Canvas maskCanvas;

    GradientIconDrawable(Drawable source, int[] colors) {
        this.source = source;
        this.colors = colors;
    }

    @Override
    public void draw(Canvas canvas) {
        android.graphics.Rect b = getBounds();
        int w = b.width();
        int h = b.height();
        if (w <= 0 || h <= 0) return;

        if (mask == null || mask.getWidth() != w || mask.getHeight() != h) {
            mask = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            maskCanvas = new Canvas(mask);
        }
        mask.eraseColor(Color.TRANSPARENT);

        source.setBounds(0, 0, w, h);
        source.draw(maskCanvas);

        gradient.setShader(new LinearGradient(0, 0, w, h, colors, null, Shader.TileMode.CLAMP));
        gradient.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        maskCanvas.drawRect(0, 0, w, h, gradient);
        gradient.setXfermode(null);

        canvas.drawBitmap(mask, b.left, b.top, null);
    }

    @Override
    public void setAlpha(int alpha) {
        source.setAlpha(alpha);
        gradient.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        source.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public int getIntrinsicWidth() {
        return source.getIntrinsicWidth();
    }

    @Override
    public int getIntrinsicHeight() {
        return source.getIntrinsicHeight();
    }
}
