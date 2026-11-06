package com.gathin.tvhome;

import android.content.SharedPreferences;
import java.util.function.IntConsumer;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class HomeOptionsActivity$$ExternalSyntheticLambda0 implements IntConsumer {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ HomeOptionsActivity f$0;
    public final /* synthetic */ SharedPreferences f$1;

    public /* synthetic */ HomeOptionsActivity$$ExternalSyntheticLambda0(HomeOptionsActivity homeOptionsActivity, SharedPreferences sharedPreferences, int i) {
        this.$r8$classId = i;
        this.f$0 = homeOptionsActivity;
        this.f$1 = sharedPreferences;
    }

    @Override // java.util.function.IntConsumer
    public final void accept(int i) {
        SharedPreferences sharedPreferences = this.f$1;
        HomeOptionsActivity homeOptionsActivity = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                String[] strArr = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                sharedPreferences.edit().putInt("font", i).apply();
                homeOptionsActivity.refreshPreview();
                break;
            case 1:
                String[] strArr2 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                sharedPreferences.edit().putInt("size", i).apply();
                homeOptionsActivity.refreshPreview();
                break;
            case 2:
                String[] strArr3 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                int i2 = i - 1;
                sharedPreferences.edit().putInt("bg", i2).apply();
                homeOptionsActivity.applyBackground(i2);
                break;
            default:
                String[] strArr4 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                sharedPreferences.edit().putBoolean("clock24", i == 1).apply();
                homeOptionsActivity.refreshPreview();
                break;
        }
    }
}
