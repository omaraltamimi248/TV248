package com.gathin.tvhome;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;

/* JADX INFO: loaded from: classes.dex */
public class HomeAppsActivity extends Activity {
    public static final char[] AR = "٠١٢٣٤٥٦٧٨٩".toCharArray();
    public TextView counter;
    public final ArrayList apps = new ArrayList();
    public final LinkedHashSet chosen = new LinkedHashSet();
    public final ArrayList rows = new ArrayList();
    public final ArrayList marks = new ArrayList();
    public final ArrayList rowPkgs = new ArrayList();

    public static String arabic(int i) {
        return String.valueOf(AR[Math.max(0, Math.min(9, i))]);
    }

    public final int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        ArrayList arrayList;
        LinkedHashSet linkedHashSet;
        ArrayList arrayList2;
        super.onCreate(bundle);
        setContentView(R.layout.activity_home_apps);
        this.counter = (TextView) findViewById(R.id.appsCounter);
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.appsList);
        PackageManager packageManager = getPackageManager();
        LinkedHashSet linkedHashSet2 = new LinkedHashSet();
        String[] strArr = {"android.intent.category.LEANBACK_LAUNCHER", "android.intent.category.LAUNCHER"};
        int i = 0;
        while (true) {
            arrayList = this.apps;
            if (i >= 2) {
                break;
            }
            String str = strArr[i];
            for (ResolveInfo resolveInfo : packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory(str), 0)) {
                String str2 = resolveInfo.activityInfo.packageName;
                if (!str2.equals(getPackageName()) && linkedHashSet2.add(str2) && ((resolveInfo.activityInfo.applicationInfo.flags & 1) == 0 || "android.intent.category.LEANBACK_LAUNCHER".equals(str))) {
                    arrayList.add(new String[]{str2, resolveInfo.loadLabel(packageManager).toString()});
                }
            }
            i++;
        }
        arrayList.sort(new PrayerDream$$ExternalSyntheticLambda10(1));
        ArrayList arrayList3 = new ArrayList();
        String[] strArrHomeApps = WordOfDay.homeApps(this);
        int length = strArrHomeApps.length;
        int i2 = 0;
        while (true) {
            linkedHashSet = this.chosen;
            if (i2 >= length) {
                break;
            }
            String str3 = strArrHomeApps[i2];
            try {
                getPackageManager().getApplicationInfo(str3, 0);
                linkedHashSet.add(str3);
                arrayList3.add(str3);
            } catch (Exception unused) {
            }
            i2++;
        }
        WordOfDay.setHomeApps(this, arrayList3);
        Iterator it = arrayList.iterator();
        while (true) {
            boolean zHasNext = it.hasNext();
            arrayList2 = this.rows;
            if (!zHasNext) {
                break;
            }
            String[] strArr2 = (String[]) it.next();
            String str4 = strArr2[0];
            String str5 = strArr2[1];
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setBackgroundResource(R.drawable.option_row_bg);
            linearLayout2.setFocusable(true);
            linearLayout2.setClickable(true);
            linearLayout2.setPadding(dp(22), dp(13), dp(22), dp(13));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.bottomMargin = dp(9);
            linearLayout2.setLayoutParams(layoutParams);
            TextView textView = new TextView(this);
            textView.setText(linkedHashSet.contains(str4) ? arabic(new ArrayList(linkedHashSet).indexOf(str4) + 1) : "");
            textView.setTextSize(2, 22.0f);
            textView.setTextColor(-1456257);
            textView.setMinWidth(dp(34));
            linearLayout2.addView(textView);
            TextView textView2 = new TextView(this);
            textView2.setText(str5);
            textView2.setTextSize(2, 21.0f);
            textView2.setTextColor(-856608);
            textView2.setTypeface(getResources().getFont(R.font.thmanyah));
            textView2.setGravity(5);
            linearLayout2.addView(textView2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout2.setOnClickListener(new AppAdapter$$ExternalSyntheticLambda0(this, str4, textView));
            linearLayout2.setOnKeyListener(new HomeAppsActivity$$ExternalSyntheticLambda2(this, str4, textView));
            arrayList2.add(linearLayout2);
            this.marks.add(textView);
            this.rowPkgs.add(str4);
            linearLayout.addView(linearLayout2);
        }
        updateCounter();
        if (arrayList2.isEmpty()) {
            return;
        }
        linearLayout.post(new PrayerDream$$ExternalSyntheticLambda3(this, 1));
    }

    public final void refreshMarks() {
        ArrayList arrayList = new ArrayList(this.chosen);
        int i = 0;
        while (true) {
            ArrayList arrayList2 = this.rowPkgs;
            if (i >= arrayList2.size()) {
                return;
            }
            int iIndexOf = arrayList.indexOf(arrayList2.get(i));
            ((TextView) this.marks.get(i)).setText(iIndexOf >= 0 ? arabic(iIndexOf + 1) : "");
            i++;
        }
    }

    public final void toggle(String str) {
        LinkedHashSet linkedHashSet = this.chosen;
        if (linkedHashSet.contains(str)) {
            linkedHashSet.remove(str);
        } else {
            if (linkedHashSet.size() >= 7) {
                Toast.makeText(this, "الحد " + arabic(7) + " تطبيقات", 0).show();
                return;
            }
            linkedHashSet.add(str);
        }
        WordOfDay.setHomeApps(this, new ArrayList(linkedHashSet));
        refreshMarks();
        updateCounter();
    }

    public final void updateCounter() {
        this.counter.setText(arabic(this.chosen.size()) + " / " + arabic(7));
    }
}
