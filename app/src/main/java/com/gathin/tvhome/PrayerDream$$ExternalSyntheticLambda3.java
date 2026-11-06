package com.gathin.tvhome;

import android.view.KeyEvent;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class PrayerDream$$ExternalSyntheticLambda3 implements Runnable {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ KeyEvent.Callback f$0;

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda3(KeyEvent.Callback callback, int i) {
        this.$r8$classId = i;
        this.f$0 = callback;
    }

    @Override // java.lang.Runnable
    public final void run() {
        KeyEvent.Callback callback = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                String[][] strArr = PrayerDream.PRAYERS;
                ((ScrollView) callback).scrollTo(0, 0);
                break;
            case 1:
                ((LinearLayout) ((HomeAppsActivity) callback).rows.get(0)).requestFocus();
                break;
            default:
                int i = MainActivity.COLUMNS;
                ((HorizontalScrollView) callback).fullScroll(66);
                break;
        }
    }
}
