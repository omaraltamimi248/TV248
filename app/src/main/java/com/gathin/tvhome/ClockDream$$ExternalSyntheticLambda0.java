package com.gathin.tvhome;

import android.content.ContextWrapper;
import android.view.View;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class ClockDream$$ExternalSyntheticLambda0 implements View.OnLayoutChangeListener {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ ContextWrapper f$0;

    public /* synthetic */ ClockDream$$ExternalSyntheticLambda0(ContextWrapper contextWrapper, int i) {
        this.$r8$classId = i;
        this.f$0 = contextWrapper;
    }

    @Override // android.view.View.OnLayoutChangeListener
    public final void onLayoutChange(View view, int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        ContextWrapper contextWrapper = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                ((ClockDream) contextWrapper).glow.setGradientRadius((i3 - i) * 0.55f);
                break;
            case 1:
                ((MainActivity) contextWrapper).ambientGlow.setGradientRadius((i3 - i) * 0.62f);
                break;
            default:
                String[][] strArr = PrayerDream.PRAYERS;
                PrayerDream prayerDream = (PrayerDream) contextWrapper;
                prayerDream.getClass();
                if (i4 - i2 != i8 - i6 || i3 - i != i7 - i5) {
                    prayerDream.lastBand = -1;
                    prayerDream.lastBandWidth = -1;
                    TextView textView = prayerDream.dayWord;
                    if (textView != null) {
                        textView.post(new PrayerDream$$ExternalSyntheticLambda4(prayerDream, 1));
                        break;
                    }
                }
                break;
        }
    }
}
