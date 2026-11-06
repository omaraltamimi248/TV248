package com.gathin.tvhome;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class MainActivity$$ExternalSyntheticLambda5 implements Runnable {
    public final /* synthetic */ MainActivity f$0;
    public final /* synthetic */ String f$1;
    public final /* synthetic */ float f$2;

    public /* synthetic */ MainActivity$$ExternalSyntheticLambda5(MainActivity mainActivity, String str, float f) {
        this.f$0 = mainActivity;
        this.f$1 = str;
        this.f$2 = f;
    }

    @Override // java.lang.Runnable
    public final void run() {
        MainActivity mainActivity = this.f$0;
        mainActivity.heroName.setText(this.f$1);
        mainActivity.heroName.setY(this.f$2);
        mainActivity.heroName.setTranslationX(mainActivity.density * 12.0f);
        mainActivity.heroName.animate().alpha(1.0f).translationX(0.0f).setDuration(200L).start();
    }
}
