package com.gathin.tvhome;

import java.util.function.IntConsumer;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class HomeOptionsActivity$$ExternalSyntheticLambda7 implements IntConsumer {
    public final /* synthetic */ HomeOptionsActivity f$0;

    public /* synthetic */ HomeOptionsActivity$$ExternalSyntheticLambda7(HomeOptionsActivity homeOptionsActivity) {
        this.f$0 = homeOptionsActivity;
    }

    @Override // java.util.function.IntConsumer
    public final void accept(int i) {
        String[] strArr = HomeOptionsActivity.BG_NAMES;
        this.f$0.getSharedPreferences("home_ui", 0).edit().putInt("adhan", i).apply();
    }
}
