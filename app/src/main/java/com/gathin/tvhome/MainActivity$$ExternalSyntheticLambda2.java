package com.gathin.tvhome;

import android.view.View;
import android.view.ViewTreeObserver;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class MainActivity$$ExternalSyntheticLambda2 implements ViewTreeObserver.OnGlobalFocusChangeListener {
    public final /* synthetic */ MainActivity f$0;

    public /* synthetic */ MainActivity$$ExternalSyntheticLambda2(MainActivity mainActivity) {
        this.f$0 = mainActivity;
    }

    @Override // android.view.ViewTreeObserver.OnGlobalFocusChangeListener
    public final void onGlobalFocusChanged(View view, View view2) {
        int i = MainActivity.COLUMNS;
        MainActivity mainActivity = this.f$0;
        if (view2 != null) {
            mainActivity.getClass();
            if (view2.getId() == R.id.card) {
                return;
            }
        }
        if (mainActivity.glassShown) {
            mainActivity.glassShown = false;
            mainActivity.glass.animate().alpha(0.0f).setDuration(160L).start();
        }
        mainActivity.hideHero();
    }
}
