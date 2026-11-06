package com.gathin.tvhome;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class AppAdapter$$ExternalSyntheticLambda1 implements View.OnLongClickListener {
    public final /* synthetic */ AppAdapter f$0;
    public final /* synthetic */ AppAdapter.Entry f$1;

    public /* synthetic */ AppAdapter$$ExternalSyntheticLambda1(AppAdapter appAdapter, AppAdapter.Entry entry) {
        this.f$0 = appAdapter;
        this.f$1 = entry;
    }

    @Override // android.view.View.OnLongClickListener
    public final boolean onLongClick(View view) {
        AppAdapter appAdapter = this.f$0;
        appAdapter.getClass();
        Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + this.f$1.pkg));
        intent.addFlags(268435456);
        try {
            appAdapter.ctx.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException unused) {
            return true;
        }
    }
}
