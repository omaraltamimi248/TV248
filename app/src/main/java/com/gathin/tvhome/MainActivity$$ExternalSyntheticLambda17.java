package com.gathin.tvhome;

import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class MainActivity$$ExternalSyntheticLambda17 implements Runnable {
    public final /* synthetic */ MainActivity f$0;
    public final /* synthetic */ List f$1;
    public final /* synthetic */ List f$2;

    public /* synthetic */ MainActivity$$ExternalSyntheticLambda17(MainActivity mainActivity, ArrayList arrayList, ArrayList arrayList2) {
        this.f$0 = mainActivity;
        this.f$1 = arrayList;
        this.f$2 = arrayList2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        char c;
        String str;
        String string;
        String string2;
        MainActivity mainActivity = this.f$0;
        mainActivity.anyLive = false;
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        ArrayList<String[]> arrayList = new ArrayList();
        List list = this.f$1;
        ArrayList arrayList2 = new ArrayList(list);
        Collections.sort(arrayList2, new PrayerDream$$ExternalSyntheticLambda10(3));
        Iterator it = arrayList2.iterator();
        while (true) {
            boolean zHasNext = it.hasNext();
            c = 5;
            str = "";
            if (!zHasNext) {
                break;
            }
            String[] strArr = (String[]) it.next();
            if (strArr[5].contains("انتهت")) {
                arrayList.add(strArr);
            } else {
                boolean z = (strArr[5].contains("لم تبدأ") || strArr[5].isEmpty() || strArr[5].contains("تأجلت")) ? false : true;
                if (z) {
                    mainActivity.anyLive = true;
                }
                if (spannableStringBuilder.length() > 0) {
                    spannableStringBuilder.append((CharSequence) "   ✦   ");
                }
                if (z) {
                    String strArabizeDigits = (strArr.length <= 7 || strArr[7].isEmpty()) ? "" : MainActivity.arabizeDigits(strArr[7]);
                    String str2 = (MainActivity.num(strArr[3]) < 0 || MainActivity.num(strArr[4]) < 0) ? "" : MainActivity.ar(MainActivity.num(strArr[3])) + " – " + MainActivity.ar(MainActivity.num(strArr[4]));
                    StringBuilder sb = new StringBuilder();
                    sb.append((strArr[1] + " " + str2 + " " + strArr[2]).replace("  ", " "));
                    if (!strArabizeDigits.isEmpty()) {
                        str = " (" + strArabizeDigits + ")";
                    }
                    sb.append(str);
                    string2 = sb.toString();
                } else {
                    StringBuilder sb2 = new StringBuilder();
                    sb2.append(strArr[1]);
                    sb2.append(" ");
                    String str3 = strArr[6];
                    string = str3;
                    if (strArr[5].contains("تأجلت")) {
                        string = "مؤجلة";
                    } else {
                    try {
                        int i = Integer.parseInt(str3.substring(0, 2));
                        int i2 = Integer.parseInt(str3.substring(3, 5));
                        try {
                            if (mainActivity.getSharedPreferences("home_ui", 0).getBoolean("clock24", false)) {
                                string = MainActivity.ar2(i) + "٫" + MainActivity.ar2(i2);
                            } else {
                                int i3 = i % 12;
                                if (i3 == 0) {
                                    i3 = 12;
                                }
                                StringBuilder sb3 = new StringBuilder();
                                sb3.append(MainActivity.ar(i3));
                                sb3.append("٫");
                                sb3.append(MainActivity.ar2(i2));
                                sb3.append(i < 12 ? " ص" : " م");
                                string = sb3.toString();
                            }
                        } catch (Exception unused) {
                            string = str3;
                        }
                    } catch (Exception unused2) {
                    }
                    }
                    sb2.append(string.replace(" م", "").replace(" ص", ""));
                    sb2.append(" ");
                    sb2.append(strArr[2]);
                    string2 = sb2.toString();
                }
                int length = spannableStringBuilder.length();
                spannableStringBuilder.append((CharSequence) string2);
                if (strArr[5].contains("تأجلت")) {
                    // «مؤجلة» بوسم أحمر يشبه شارة إنذار الطقس.
                    int at = string2.indexOf("مؤجلة");
                    if (at >= 0) {
                        int st = length + at;
                        int en = st + "مؤجلة".length();
                        spannableStringBuilder.setSpan(new ForegroundColorSpan(0xFFFF6B5E), st, en, 33);
                        spannableStringBuilder.setSpan(new android.text.style.BackgroundColorSpan(0x33FF3B30), st, en, 33);
                        spannableStringBuilder.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD), st, en, 33);
                    }
                }
                if (z) {
                    spannableStringBuilder.setSpan(new ForegroundColorSpan(-995700), length, spannableStringBuilder.length(), 33);
                }
                it = it;
            }
        }
        mainActivity.sportsTodayText.setText(spannableStringBuilder);
        mainActivity.sportsTodayText.setSelected(false);
        TextView textView = mainActivity.sportsTodayText;
        if (textView != null) {
            MainActivity.AnonymousClass11 anonymousClass11 = new MainActivity.AnonymousClass11(textView, 15.0f, 7.0f);
            textView.post(anonymousClass11);
            textView.postDelayed(anonymousClass11, 350L);
        }
        TextView textView2 = mainActivity.sportsCount;
        if (!list.isEmpty()) {
            str = MainActivity.ar(list.size()) + " مباريات";
        }
        textView2.setText(str);
        mainActivity.sportsTodayText.setVisibility(spannableStringBuilder.length() == 0 ? 8 : 0);
        SpannableStringBuilder spannableStringBuilder2 = new SpannableStringBuilder();
        for (String[] strArr2 : arrayList) {
            if (spannableStringBuilder2.length() > 0) {
                spannableStringBuilder2.append((CharSequence) "   ✦   ");
            }
            int length2 = spannableStringBuilder2.length();
            spannableStringBuilder2.append((CharSequence) strArr2[1]).append((CharSequence) " ").append((CharSequence) MainActivity.ar(MainActivity.num(strArr2[3]))).append((CharSequence) " – ").append((CharSequence) MainActivity.ar(MainActivity.num(strArr2[4]))).append((CharSequence) " ").append((CharSequence) strArr2[2]);
            spannableStringBuilder2.setSpan(new ForegroundColorSpan(-4016997), length2, spannableStringBuilder2.length(), 33);
        }
        for (Object o : this.f$2) {
            String[] strArr3 = (String[]) o;
            if (strArr3[c].contains("انتهت")) {
                if (spannableStringBuilder2.length() > 0) {
                    spannableStringBuilder2.append((CharSequence) "   ✦   ");
                }
                int length3 = spannableStringBuilder2.length();
                spannableStringBuilder2.append((CharSequence) strArr3[1]).append((CharSequence) " ").append((CharSequence) MainActivity.ar(MainActivity.num(strArr3[3]))).append((CharSequence) " – ").append((CharSequence) MainActivity.ar(MainActivity.num(strArr3[4]))).append((CharSequence) " ").append((CharSequence) strArr3[2]);
                spannableStringBuilder2.setSpan(new ForegroundColorSpan(-9541796), length3, spannableStringBuilder2.length(), 33);
                c = 5;
            }
        }
        mainActivity.sportsResultsText.setTextColor(-7700626);
        mainActivity.sportsResultsText.setText(spannableStringBuilder2);
        mainActivity.sportsResultsText.setSelected(false);
        TextView textView3 = mainActivity.sportsResultsText;
        if (textView3 != null) {
            MainActivity.AnonymousClass11 anonymousClass12 = new MainActivity.AnonymousClass11(textView3, 14.0f, 6.0f);
            textView3.post(anonymousClass12);
            textView3.postDelayed(anonymousClass12, 350L);
        }
        mainActivity.sportsResultsText.setVisibility(spannableStringBuilder2.length() == 0 ? 8 : 0);
        View view = mainActivity.wordCard;
        mainActivity.sportsBox.setVisibility(((view != null && view.getVisibility() == 0) || (spannableStringBuilder.length() == 0 && spannableStringBuilder2.length() == 0)) ? 8 : 0);
    }
}
