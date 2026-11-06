package com.gathin.tvhome;

import android.view.View;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class MainActivity$$ExternalSyntheticLambda14 implements View.OnFocusChangeListener {
    public final /* synthetic */ boolean f$0;

    public /* synthetic */ MainActivity$$ExternalSyntheticLambda14(boolean z) {
        this.f$0 = z;
    }

    @Override // android.view.View.OnFocusChangeListener
    public final void onFocusChange(View view, boolean z) {
        int i;
        int i2 = MainActivity.COLUMNS;
        view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(0L).start();
        TextView textView = (TextView) view;
        if (z) {
            i = -463919;
        } else {
            i = this.f$0 ? -1456257 : -219158828;
        }
        textView.setTextColor(i);
    }
}
