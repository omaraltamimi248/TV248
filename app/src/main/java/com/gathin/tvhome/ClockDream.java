package com.gathin.tvhome;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.view.View;
import android.view.ViewPropertyAnimator;
import java.util.Random;

/* JADX INFO: loaded from: classes.dex */
public class ClockDream extends DreamService {
    public static final int[] PALETTE = {-13935361, -16735334, -7716868, -2071013, -2739348};
    public int colorIndex;
    public View content;
    public GradientDrawable glow;
    public int glowColor;
    public final Handler handler = new Handler(Looper.getMainLooper());
    public final Random random = new Random();
    public final AnonymousClass1 tick = new AnonymousClass1(this, 0);

    /* JADX INFO: renamed from: com.gathin.tvhome.ClockDream$1, reason: invalid class name */
    public final class AnonymousClass1 implements Runnable {
        public final /* synthetic */ int $r8$classId;
        public final /* synthetic */ Object this$0;

        public /* synthetic */ AnonymousClass1(Object obj, int i) {
            this.$r8$classId = i;
            this.this$0 = obj;
        }

        @Override // java.lang.Runnable
        public final void run() {
            ClockDream clockDream = (ClockDream) this.this$0;
            clockDream.content.animate().alpha(0.0f).setDuration(900L).withEndAction(new ClockDream$$ExternalSyntheticLambda1(clockDream, 1)).start();
            int i2 = clockDream.glowColor;
            clockDream.colorIndex = (clockDream.colorIndex + 1) % 5;
            ValueAnimator valueAnimatorOfObject = ValueAnimator.ofObject(new ArgbEvaluator(), Integer.valueOf(i2), Integer.valueOf(ClockDream.PALETTE[clockDream.colorIndex]));
            valueAnimatorOfObject.setDuration(8000L);
            valueAnimatorOfObject.addUpdateListener(new ClockDream$$ExternalSyntheticLambda2(clockDream));
            valueAnimatorOfObject.start();
            clockDream.handler.postDelayed(this, 60000L);
        }
    }

    @Override // android.service.dreams.DreamService, android.view.Window.Callback
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        setContentView(R.layout.dream_clock);
        this.content = findViewById(R.id.dreamContent);
        View viewFindViewById = findViewById(R.id.dreamAmbient);
        GradientDrawable gradientDrawable = new GradientDrawable();
        this.glow = gradientDrawable;
        gradientDrawable.setGradientType(1);
        viewFindViewById.setBackground(this.glow);
        viewFindViewById.addOnLayoutChangeListener(new ClockDream$$ExternalSyntheticLambda0(this, 0));
        int iNextInt = this.random.nextInt(5);
        this.colorIndex = iNextInt;
        int i = PALETTE[iNextInt];
        this.glowColor = i;
        int i2 = i & 16777215;
        this.glow.setColors(new int[]{1073741824 | i2, 335544320 | i2, i2});
    }

    @Override // android.service.dreams.DreamService, android.view.Window.Callback
    public final void onDetachedFromWindow() {
        this.handler.removeCallbacks(this.tick);
        super.onDetachedFromWindow();
    }

    @Override // android.service.dreams.DreamService
    public final void onDreamingStarted() {
        super.onDreamingStarted();
        this.content.setAlpha(0.0f);
        this.content.post(new ClockDream$$ExternalSyntheticLambda1(this, 0));
        this.handler.postDelayed(this.tick, 60000L);
    }

    @Override // android.service.dreams.DreamService
    public final void onDreamingStopped() {
        this.handler.removeCallbacks(this.tick);
        super.onDreamingStopped();
    }

    public final void placeClock() {
        View view = (View) this.content.getParent();
        int iMax = Math.max(0, view.getWidth() - this.content.getWidth());
        int iMax2 = Math.max(0, view.getHeight() - this.content.getHeight());
        Random random = this.random;
        float fNextFloat = ((random.nextFloat() * 0.8f) + 0.1f) * iMax;
        float fNextFloat2 = ((random.nextFloat() * 0.8f) + 0.1f) * iMax2;
        this.content.setX(fNextFloat);
        this.content.setY(fNextFloat2);
        if (view.getWidth() <= 0 || view.getHeight() <= 0) {
            return;
        }
        this.glow.setGradientCenter(((this.content.getWidth() / 2.0f) + fNextFloat) / view.getWidth(), ((this.content.getHeight() / 2.0f) + fNextFloat2) / view.getHeight());
    }
}
