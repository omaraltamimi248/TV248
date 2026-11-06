package com.gathin.tvhome;

import android.content.SharedPreferences;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class MainActivity$$ExternalSyntheticLambda16 implements Runnable {
    public final /* synthetic */ MainActivity f$0;
    public final /* synthetic */ String f$1;
    public final /* synthetic */ List f$2;
    public final /* synthetic */ String f$3;
    public final /* synthetic */ String f$4;
    public final /* synthetic */ String f$5;
    public final /* synthetic */ String f$6;

    public /* synthetic */ MainActivity$$ExternalSyntheticLambda16(MainActivity mainActivity, String str, ArrayList arrayList, String str2, String str3, String str4, String str5) {
        this.f$0 = mainActivity;
        this.f$1 = str;
        this.f$2 = arrayList;
        this.f$3 = str2;
        this.f$4 = str3;
        this.f$5 = str4;
        this.f$6 = str5;
    }

    @Override // java.lang.Runnable
    public final void run() {
        int i = MainActivity.COLUMNS;
        MainActivity mainActivity = this.f$0;
        SharedPreferences.Editor editorEdit = mainActivity.getSharedPreferences("home_info", 0).edit();
        String str = this.f$1;
        if (str != null && str.split(",").length == 5) {
            mainActivity.applyTimes(str);
            editorEdit.putString("times", str);
        }
        if (mainActivity.alertCard != null && !mainActivity.alertDemo) {
            mainActivity.renderAlerts((ArrayList) this.f$2);
        }
        String str2 = this.f$3;
        if (str2 != null) {
            mainActivity.wTemp.setText("\u2066" + str2 + "\u2069");
            TextView textView = mainActivity.wCond;
            StringBuilder sb = new StringBuilder();
            String str3 = this.f$4;
            sb.append(str3);
            sb.append(" · ");
            String str4 = this.f$5;
            sb.append(str4);
            textView.setText(sb.toString());
            TextView textView2 = mainActivity.wIcon;
            String str5 = this.f$6;
            textView2.setText(str5);
            mainActivity.wWind.setText(str4);
            editorEdit.putString("temp", str2).putString("cond", str3).putString("icon", str5).putString("wind", str4);
        }
        editorEdit.apply();
        if (mainActivity.getSharedPreferences("home_ui", 0).getInt("bg", -1) < 0) {
            mainActivity.applyBackgroundForNow(false);
        }
        long[] jArr = mainActivity.prayerAt;
        new Thread(new WordOfDay$$ExternalSyntheticLambda0(mainActivity, jArr.length > 0 ? jArr[0] : 0L, false)).start();
        mainActivity.refreshWordTexts();
        mainActivity.applyWordCard();
        mainActivity.updateCountdown();
    }
}
