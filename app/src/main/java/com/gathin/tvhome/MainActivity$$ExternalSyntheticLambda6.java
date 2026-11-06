package com.gathin.tvhome;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class MainActivity$$ExternalSyntheticLambda6 implements Runnable {
    public final /* synthetic */ MainActivity f$0;
    public final /* synthetic */ int f$1;

    public /* synthetic */ MainActivity$$ExternalSyntheticLambda6(MainActivity mainActivity, int i) {
        this.f$0 = mainActivity;
        this.f$1 = i;
    }

    @Override // java.lang.Runnable
    public final void run() {
        int i = MainActivity.COLUMNS;
        MainActivity mainActivity = this.f$0;
        int i2 = this.f$1;
        mainActivity.ambientColor = i2;
        int i3 = i2 & 16777215;
        mainActivity.ambientGlow.setColors(new int[]{1543503872 | i3, 637534208 | i3, i3});
        mainActivity.ambient.animate().alpha(1.0f).setDuration(500L).start();
    }
}
