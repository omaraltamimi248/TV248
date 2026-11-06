package com.gathin.tvhome;

import android.view.KeyEvent;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class HomeOptionsActivity$$ExternalSyntheticLambda14 implements View.OnKeyListener {
    public final /* synthetic */ HomeOptionsActivity.Row f$0;

    public /* synthetic */ HomeOptionsActivity$$ExternalSyntheticLambda14(HomeOptionsActivity.Row row) {
        this.f$0 = row;
    }

    @Override // android.view.View.OnKeyListener
    public final boolean onKey(View view, int i, KeyEvent keyEvent) {
        String[] strArr = HomeOptionsActivity.BG_NAMES;
        if (keyEvent.getAction() != 0) {
            return false;
        }
        if (i == 23 || i == 66) {
            Runnable runnable = this.f$0.action;
            if (runnable != null) {
                runnable.run();
            }
        } else if (i != 21 && i != 22) {
            return false;
        }
        return true;
    }
}
