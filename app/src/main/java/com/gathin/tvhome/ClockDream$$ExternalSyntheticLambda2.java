package com.gathin.tvhome;

import android.animation.ValueAnimator;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class ClockDream$$ExternalSyntheticLambda2 implements ValueAnimator.AnimatorUpdateListener {
    public final /* synthetic */ ClockDream f$0;

    public /* synthetic */ ClockDream$$ExternalSyntheticLambda2(ClockDream clockDream) {
        this.f$0 = clockDream;
    }

    @Override // android.animation.ValueAnimator.AnimatorUpdateListener
    public final void onAnimationUpdate(ValueAnimator valueAnimator) {
        int[] iArr = ClockDream.PALETTE;
        ClockDream clockDream = this.f$0;
        clockDream.getClass();
        int iIntValue = ((Integer) valueAnimator.getAnimatedValue()).intValue();
        clockDream.glowColor = iIntValue;
        int i = iIntValue & 16777215;
        clockDream.glow.setColors(new int[]{1073741824 | i, 335544320 | i, i});
    }
}
