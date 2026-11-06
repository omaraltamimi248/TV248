package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public class GlassView extends View {
    public final Path clip;
    public final float density;
    public final Paint fill;
    public final Paint glow;
    public float radius;
    public final RectF rect;
    public final Paint rim;
    public final Paint specular;

    public GlassView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.fill = new Paint(1);
        this.specular = new Paint(1);
        Paint paint = new Paint(1);
        this.rim = paint;
        Paint paint2 = new Paint(1);
        this.glow = paint2;
        this.rect = new RectF();
        this.clip = new Path();
        float f = getResources().getDisplayMetrics().density;
        this.density = f;
        this.radius = 20.0f * f;
        Paint.Style style = Paint.Style.STROKE;
        paint.setStyle(style);
        paint.setStrokeWidth(f * 1.5f);
        paint.setColor(-855638017);
        paint2.setStyle(style);
    }

    @Override // android.view.View
    public final void onDraw(Canvas canvas) {
        float f = this.density;
        float f2 = 6.0f * f;
        RectF rectF = this.rect;
        rectF.set(f2, f2, getWidth() - f2, getHeight() - f2);
        for (int i = 1; i <= 3; i++) {
            Paint paint = this.glow;
            float f3 = i;
            paint.setStrokeWidth(2.0f * f3 * f);
            paint.setColor(((48 / i) << 24) | 16777215);
            float f4 = f3 * f;
            float f5 = rectF.left - f4;
            float f6 = rectF.top - f4;
            float f7 = rectF.right + f4;
            float f8 = rectF.bottom + f4;
            float f9 = this.radius;
            canvas.drawRoundRect(f5, f6, f7, f8, f9 + f4, f9 + f4, paint);
        }
        float f10 = this.radius;
        canvas.drawRoundRect(rectF, f10, f10, this.fill);
        Path path = this.clip;
        path.reset();
        float f11 = this.radius;
        path.addRoundRect(rectF, f11, f11, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(path);
        float f12 = rectF.left;
        float f13 = rectF.top;
        canvas.drawRect(f12, f13, rectF.right, (rectF.height() * 0.45f) + f13, this.specular);
        canvas.restore();
        float f14 = this.radius;
        canvas.drawRoundRect(rectF, f14, f14, this.rim);
    }

    @Override // android.view.View
    public final void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        Paint paint = this.fill;
        float f = i2;
        Shader.TileMode tileMode = Shader.TileMode.CLAMP;
        paint.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, f, 1040187391, 318767103, tileMode));
        this.specular.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, f * 0.45f, 1728053247, 16777215, tileMode));
    }

    public void setRadius(float f) {
        this.radius = f;
        invalidate();
    }
}
