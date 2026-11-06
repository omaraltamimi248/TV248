package com.gathin.tvhome;

import android.widget.LinearLayout;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class PrayerDream$$ExternalSyntheticLambda6 implements Runnable {
    public final /* synthetic */ PrayerDream f$0;
    public final /* synthetic */ boolean f$1;
    public final /* synthetic */ int f$2;
    public final /* synthetic */ LinearLayout f$3;

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda6(PrayerDream prayerDream, boolean z, int i, LinearLayout linearLayout) {
        this.f$0 = prayerDream;
        this.f$1 = z;
        this.f$2 = i;
        this.f$3 = linearLayout;
    }

    @Override // java.lang.Runnable
    public final void run() {
        PrayerDream prayerDream = this.f$0;
        boolean z = this.f$1;
        int i = this.f$2;
        if (z) {
            prayerDream.resultPage = i;
        } else {
            prayerDream.matchPage = i;
        }
        String str = z ? prayerDream.resultsData : prayerDream.matchesData;
        LinearLayout linearLayout = this.f$3;
        prayerDream.buildFixtureList(str, linearLayout, z, i);
        prayerDream.updateFixturePageLabel(z);
        linearLayout.setAlpha(0.0f);
        linearLayout.animate().alpha(1.0f).setDuration(250L).start();
    }
}
