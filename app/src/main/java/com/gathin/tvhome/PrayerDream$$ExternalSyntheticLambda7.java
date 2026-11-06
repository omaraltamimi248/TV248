package com.gathin.tvhome;

import android.content.SharedPreferences;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class PrayerDream$$ExternalSyntheticLambda7 implements Runnable {
    public final /* synthetic */ PrayerDream f$0;
    public final /* synthetic */ String f$1;
    public final /* synthetic */ String f$10;
    public final /* synthetic */ String f$11;
    public final /* synthetic */ String f$2;
    public final /* synthetic */ String f$3;
    public final /* synthetic */ String f$4;
    public final /* synthetic */ String f$5;
    public final /* synthetic */ String f$6;
    public final /* synthetic */ String f$7;
    public final /* synthetic */ String f$8;
    public final /* synthetic */ String f$9;

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda7(PrayerDream prayerDream, String str, String str2, String str3, String str4, String str5, String str6, String str7, String str8, String str9, String str10, String str11) {
        this.f$0 = prayerDream;
        this.f$1 = str;
        this.f$2 = str2;
        this.f$3 = str3;
        this.f$4 = str4;
        this.f$5 = str5;
        this.f$6 = str6;
        this.f$7 = str7;
        this.f$8 = str8;
        this.f$9 = str9;
        this.f$10 = str10;
        this.f$11 = str11;
    }

    @Override // java.lang.Runnable
    public final void run() {
        String[][] strArr = PrayerDream.PRAYERS;
        PrayerDream prayerDream = this.f$0;
        SharedPreferences sharedPreferences = prayerDream.getSharedPreferences("prayer_dream", 0);
        SharedPreferences.Editor editorEdit = sharedPreferences.edit();
        String str = this.f$1;
        if (str != null) {
            prayerDream.times = str.split(",");
            editorEdit.putString("times", str);
            prayerDream.buildPrayers();
        }
        String str2 = this.f$2;
        if (str2 != null) {
            prayerDream.hijriView.setText(str2);
            editorEdit.putString("hijri", str2);
        }
        String str3 = this.f$3;
        if (str3 != null) {
            prayerDream.tempView.setText(str3);
            TextView textView = prayerDream.conditionView;
            String str4 = this.f$4;
            textView.setText(str4);
            TextView textView2 = prayerDream.weatherIcon;
            String str5 = this.f$5;
            textView2.setText(str5 == null ? "🌤️" : str5);
            SharedPreferences.Editor editorPutString = editorEdit.putString("temp", str3).putString("condition", str4);
            if (str5 == null) {
                str5 = "🌤️";
            }
            editorPutString.putString("wicon", str5);
        }
        String str6 = this.f$6;
        if (str6 != null) {
            String str7 = this.f$7;
            String str8 = this.f$8;
            String str9 = this.f$9;
            prayerDream.buildRain(str6, str7, str8, str9);
            editorEdit.putString("days", str6).putString("probs", str7).putString("temps", str8).putString("codes", str9);
        }
        String str10 = this.f$10;
        if (str10 != null) {
            prayerDream.buildMatches(str10);
            editorEdit.putString("matches4", str10);
        }
        String str11 = this.f$11;
        if (str11 != null) {
            prayerDream.buildResults(str11);
            editorEdit.putString("results4", str11);
        }
        boolean z = (str == null && str2 == null && str3 == null && str6 == null && str10 == null && str11 == null) ? false : true;
        long jCurrentTimeMillis = z ? System.currentTimeMillis() : sharedPreferences.getLong("last_update", 0L);
        if (z) {
            editorEdit.putLong("last_update", jCurrentTimeMillis);
        }
        prayerDream.statusView.setText(PrayerDream.statusLine(jCurrentTimeMillis, !z));
        editorEdit.apply();
        prayerDream.updateCountdown();
    }
}
