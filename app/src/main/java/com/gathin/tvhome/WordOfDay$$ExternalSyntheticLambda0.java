package com.gathin.tvhome;

import android.content.Context;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class WordOfDay$$ExternalSyntheticLambda0 implements Runnable {
    public final /* synthetic */ Context f$0;
    public final /* synthetic */ long f$1;
    public final /* synthetic */ boolean f$2;

    public /* synthetic */ WordOfDay$$ExternalSyntheticLambda0(Context context, long j, boolean z) {
        this.f$0 = context;
        this.f$1 = j;
        this.f$2 = z;
    }

    @Override // java.lang.Runnable
    public final void run() {
        try {
            WordOfDay.refresh(this.f$0, this.f$1, this.f$2);
        } catch (Exception e) {
            Log.i("WORD", "refresh failed: " + e);
        }
    }
}
