package com.gathin.tvhome;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewPropertyAnimator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.core.content.res.ResourcesCompat;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class PrayerDream extends DreamService {
    public MediaPlayer activeAudioPlayer;
    public TextView ampmView;
    public TextView clockView;
    public TextView conditionView;
    public View content;
    public TextView countdownView;
    public TextView dayWord;
    public TextView gregDate;
    public TextView hijriView;
    public LinearLayout matchList;
    public int matchPage;
    public TextView matchPageLabel;
    public ScrollView matchScroll;
    public LinearLayout prayerRow;
    public LinearLayout rainRow;
    public LinearLayout resultList;
    public int resultPage;
    public TextView resultPageLabel;
    public ScrollView resultScroll;
    public TextView statusView;
    public TextView tempView;
    public TextView weatherIcon;
    public static final String[][] PRAYERS = {new String[]{"الفجر", "Fajr"}, new String[]{"الشروق", "Sunrise"}, new String[]{"الظهر", "Dhuhr"}, new String[]{"العصر", "Asr"}, new String[]{"المغرب", "Maghrib"}, new String[]{"العشاء", "Isha"}};
    public static final String[] AR_DAYS = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    public static final String[] AR_MONTHS = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};
    public static final int[] COMPS = {649, 5502, 7, 572};
    public static final String[] COMP_NAMES = {"روشن", "يلو", "إنجليزي", "أوروبا"};
    public static final int[] PRAYER_ICONS = {R.drawable.ic_prayer_fajr, R.drawable.ic_prayer_sunrise, R.drawable.ic_prayer_sun, R.drawable.ic_prayer_sun, R.drawable.ic_prayer_sunset, R.drawable.ic_prayer_night};
    public static final ConcurrentHashMap LOGOS = new ConcurrentHashMap();
    public final Handler handler = new Handler(Looper.getMainLooper());
    public final Random random = new Random();
    public final SimpleDateFormat apiDate = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
    public String matchesData = "";
    public String resultsData = "";
    public int lastBand = -1;
    public int lastBandWidth = -1;
    public final ExecutorService logoPool = Executors.newFixedThreadPool(4);
    public String[] times = new String[6];
    public final long[] prayerAt = new long[6];
    public final AnonymousClass1 tick = new AnonymousClass1(this, 0);
    public final AnonymousClass1 nudge = new AnonymousClass1(this, 1);
    public final AnonymousClass1 groupPageTick = new AnonymousClass1(this, 2);

    /* JADX INFO: renamed from: com.gathin.tvhome.PrayerDream$1, reason: invalid class name */
    public final class AnonymousClass1 implements Runnable {
        public final /* synthetic */ int $r8$classId;
        public final /* synthetic */ PrayerDream this$0;

        public /* synthetic */ AnonymousClass1(PrayerDream prayerDream, int i) {
            this.$r8$classId = i;
            this.this$0 = prayerDream;
        }

        @Override // java.lang.Runnable
        public final void run() {
            switch (this.$r8$classId) {
                case 0:
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    PrayerDream prayerDream = this.this$0;
                    long[] jArr = prayerDream.prayerAt;
                    int iPrayerAudioEventIndex = WordOfDay.prayerAudioEventIndex(jArr, jCurrentTimeMillis);
                    if (iPrayerAudioEventIndex >= 0) {
                        prayerDream.playPrayerAudioOnce("adhan", iPrayerAudioEventIndex, jArr[iPrayerAudioEventIndex], R.raw.adhan_makki);
                    }
                    long[] jArr2 = new long[jArr.length];
                    for (int i = 0; i < jArr.length; i++) {
                        int iIqamaDelayMinutes = WordOfDay.iqamaDelayMinutes(i);
                        long j = Long.MAX_VALUE;
                        if (iIqamaDelayMinutes != 0) {
                            long j2 = jArr[i];
                            if (j2 > 0 && j2 != Long.MAX_VALUE) {
                                j = (((long) iIqamaDelayMinutes) * 60000) + j2;
                            }
                        }
                        jArr2[i] = j;
                    }
                    int iPrayerAudioEventIndex2 = WordOfDay.prayerAudioEventIndex(jArr2, jCurrentTimeMillis);
                    if (iPrayerAudioEventIndex2 >= 0) {
                        prayerDream.playPrayerAudioOnce("iqama", iPrayerAudioEventIndex2, jArr2[iPrayerAudioEventIndex2], R.raw.iqama);
                    }
                    prayerDream.updateCountdown();
                    prayerDream.handler.postDelayed(this, 1000L);
                    break;
                case 1:
                    PrayerDream prayerDream2 = this.this$0;
                    View view = prayerDream2.content;
                    if (view != null) {
                        ViewPropertyAnimator viewPropertyAnimatorAnimate = view.animate();
                        Random random = prayerDream2.random;
                        viewPropertyAnimatorAnimate.translationX(prayerDream2.dp(random.nextInt(13) - 6)).translationY(prayerDream2.dp(random.nextInt(13) - 6)).setDuration(2500L).start();
                    }
                    prayerDream2.handler.postDelayed(this, 60000L);
                    break;
                default:
                    PrayerDream prayerDream3 = this.this$0;
                    PrayerDream.m3$$Nest$madvanceFixturePage(prayerDream3, false);
                    PrayerDream.m3$$Nest$madvanceFixturePage(prayerDream3, true);
                    prayerDream3.handler.postDelayed(this, 5000L);
                    break;
            }
        }
    }

    /* JADX INFO: renamed from: -$$Nest$madvanceFixturePage, reason: not valid java name */
    public static void m3$$Nest$madvanceFixturePage(PrayerDream prayerDream, boolean z) {
        String str = z ? prayerDream.resultsData : prayerDream.matchesData;
        prayerDream.getClass();
        int size = fixtureRows(str).size();
        int i = size > 0 ? (size + 4) / 5 : 0;
        if (i <= 1) {
            return;
        }
        int i2 = ((z ? prayerDream.resultPage : prayerDream.matchPage) + 1) % i;
        LinearLayout linearLayout = z ? prayerDream.resultList : prayerDream.matchList;
        if (linearLayout == null) {
            return;
        }
        linearLayout.animate().cancel();
        linearLayout.animate().alpha(0.0f).setDuration(250L).withEndAction(new PrayerDream$$ExternalSyntheticLambda6(prayerDream, z, i2, linearLayout)).start();
    }

    public static String ar(String str) {
        if (str == null) {
            return "";
        }
        char[] charArray = "٠١٢٣٤٥٦٧٨٩".toCharArray();
        StringBuilder sb = new StringBuilder(str.length());
        for (char c : str.toCharArray()) {
            if (c < '0' || c > '9') {
                sb.append(c);
            } else {
                sb.append(charArray[c - '0']);
            }
        }
        return sb.toString();
    }

    public static int compIndex(int i) {
        for (int i2 = 0; i2 < 4; i2++) {
            if (COMPS[i2] == i) {
                return i2;
            }
        }
        return -1;
    }

    public static String emoji(int i) {
        if (i == 0) {
            return "☀️";
        }
        if (i <= 2) {
            return "🌤️";
        }
        if (i == 3) {
            return "☁️";
        }
        if (i == 45 || i == 48) {
            return "🌫️";
        }
        if (i <= 57) {
            return "🌦️";
        }
        if (i <= 67) {
            return "🌧️";
        }
        if (i <= 77) {
            return "🌨️";
        }
        return i <= 82 ? "🌦️" : "⛈️";
    }

    public static String fetchGames(Date date, boolean z) throws IOException, org.json.JSONException {
        String str;
        String str2;
        String str3;
        Locale locale = Locale.US;
        String str4 = new SimpleDateFormat("yyyy-MM-dd", locale).format(date);
        String strReplace = new SimpleDateFormat("dd/MM/yyyy", locale).format(date).replace("/", "%2F");
        JSONArray jSONArrayOptJSONArray = new JSONObject(get("https://webws.365scores.com/web/games/?appTypeId=5&langId=27&timezoneName=Asia/Riyadh&userCountryId=174&sports=1&startDate=" + strReplace + "&endDate=" + strReplace)).optJSONArray("games");
        if (jSONArrayOptJSONArray == null) {
            return "";
        }
        ArrayList arrayList = new ArrayList();
        int i = 0;
        while (true) {
            str = "statusText";
            str2 = "awayCompetitor";
            str3 = "startTime";
            if (i >= jSONArrayOptJSONArray.length()) {
                break;
            }
            JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
            if (jSONObjectOptJSONObject != null && jSONObjectOptJSONObject.optString("startTime", "").startsWith(str4) && compIndex(jSONObjectOptJSONObject.optInt("competitionId", -1)) >= 0) {
                JSONObject jSONObjectOptJSONObject2 = jSONObjectOptJSONObject.optJSONObject("homeCompetitor");
                JSONObject jSONObjectOptJSONObject3 = jSONObjectOptJSONObject.optJSONObject("awayCompetitor");
                int iOptDouble = jSONObjectOptJSONObject2 != null ? (int) jSONObjectOptJSONObject2.optDouble("score", -1.0d) : -1;
                int iOptDouble2 = jSONObjectOptJSONObject3 == null ? -1 : (int) jSONObjectOptJSONObject3.optDouble("score", -1.0d);
                String strOptString = jSONObjectOptJSONObject.optString("statusText", "");
                boolean z2 = iOptDouble >= 0 && iOptDouble2 >= 0 && !strOptString.contains("مؤجلة") && !strOptString.contains("ملغاة");
                if (!z || z2) {
                    arrayList.add(jSONObjectOptJSONObject);
                }
            }
            i++;
        }
        arrayList.sort(new PrayerDream$$ExternalSyntheticLambda10(0));
        ArrayList arrayList2 = new ArrayList();
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            JSONObject jSONObject = (JSONObject) it.next();
            JSONObject jSONObjectOptJSONObject4 = jSONObject.optJSONObject("homeCompetitor");
            JSONObject jSONObjectOptJSONObject5 = jSONObject.optJSONObject(str2);
            if (jSONObjectOptJSONObject4 != null && jSONObjectOptJSONObject5 != null) {
                String strOptString2 = jSONObject.optString(str3, "");
                Iterator it2 = it;
                String strSubstring = strOptString2.length() >= 16 ? strOptString2.substring(11, 16) : "";
                String strOptString3 = jSONObject.optString(str, "");
                String str5 = str;
                String str6 = str2;
                String str7 = str3;
                int iOptDouble3 = (int) jSONObjectOptJSONObject4.optDouble("score", -1.0d);
                ArrayList arrayList3 = arrayList2;
                String str8 = strSubstring;
                int iOptDouble4 = (int) jSONObjectOptJSONObject5.optDouble("score", -1.0d);
                boolean z3 = iOptDouble3 >= 0 && iOptDouble4 >= 0 && !strOptString3.contains("مؤجلة") && !strOptString3.contains("ملغاة");
                String str9 = COMP_NAMES[compIndex(jSONObject.optInt("competitionId", -1))];
                String strAr = z3 ? ar(iOptDouble3 + " - " + iOptDouble4) : "";
                if (!z && !strAr.isEmpty()) {
                    str9 = str9 + " · " + strAr;
                }
                if (!z) {
                    strAr = fmt12(str8);
                }
                arrayList3.add(strAr + "\t" + jSONObjectOptJSONObject4.optString("name", "") + " × " + jSONObjectOptJSONObject5.optString("name", "") + "\t" + str9 + "\t" + jSONObjectOptJSONObject4.optInt("id", -1) + "\t" + jSONObjectOptJSONObject5.optInt("id", -1));
                arrayList2 = arrayList3;
                str3 = str7;
                str2 = str6;
                it = it2;
                str = str5;
            }
        }
        ArrayList<String> arrayList4 = arrayList2;
        StringBuilder sb = new StringBuilder();
        for (String str10 : arrayList4) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(str10);
        }
        return sb.toString();
    }

    public static ArrayList fixtureRows(String str) {
        ArrayList arrayList = new ArrayList();
        if (str != null && !str.trim().isEmpty()) {
            for (String str2 : str.split("\n")) {
                if (!str2.trim().isEmpty() && str2.split("\t").length >= 2) {
                    arrayList.add(str2);
                }
            }
        }
        return arrayList;
    }

    public static String fmt12(String str) {
        try {
            String[] strArrSplit = str.trim().split(":");
            int i = 12;
            int i2 = Integer.parseInt(strArrSplit[0]) % 12;
            if (i2 != 0) {
                i = i2;
            }
            return ar(String.valueOf(i)) + ":" + ar(strArrSplit[1]);
        } catch (Exception unused) {
            return str;
        }
    }

    public static String get(String str) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        httpURLConnection.setConnectTimeout(8000);
        httpURLConnection.setReadTimeout(8000);
        httpURLConnection.setRequestProperty("Accept", "application/json");
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0");
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
            try {
                StringBuilder sb = new StringBuilder();
                while (true) {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        String string = sb.toString();
                        httpURLConnection.disconnect();
                        return string;
                    }
                    sb.append(line);
                }
            } finally {
                bufferedReader.close();
            }
        } catch (IOException e) {
            httpURLConnection.disconnect();
            throw e;
        }
    }

    public static int intAt(String[] strArr, int i) {
        try {
            return Integer.parseInt(strArr[i].trim());
        } catch (Exception unused) {
            return 0;
        }
    }

    public static String statusLine(long j, boolean z) {
        String string;
        StringBuilder sb = new StringBuilder("الإصدار ");
        sb.append(ar("13.5"));
        sb.append(" · تحديث التطبيق رقم ");
        sb.append(ar(String.valueOf(6)));
        sb.append(" · ");
        if (j <= 0) {
            string = z ? "لا تتوفر بيانات محفوظة" : "";
        } else {
            String str = new SimpleDateFormat("HH:mm", Locale.US).format(new Date(j));
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(j);
            String str2 = calendar.get(11) < 12 ? "ص" : "م";
            StringBuilder sb2 = new StringBuilder();
            sb2.append(z ? "آخر تحديث للبيانات محفوظ " : "آخر تحديث للبيانات ");
            sb2.append(fmt12(str));
            sb2.append(" ");
            sb2.append(str2);
            string = sb2.toString();
        }
        sb.append(string);
        return sb.toString();
    }

    public static String two(long j) {
        if (j >= 10) {
            return String.valueOf(j);
        }
        return "0" + j;
    }

    public final void buildFixtureList(String str, LinearLayout linearLayout, boolean z, int i) {
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        linearLayout.setGravity(16);
        ArrayList arrayListFixtureRows = fixtureRows(str);
        int i2 = 17;
        int i3 = -1;
        if (arrayListFixtureRows.isEmpty()) {
            TextView textView = new TextView(this);
            textView.setText(z ? "ما فيه نتائج أمس" : "لا مباريات اليوم");
            textView.setTextColor(-1711276033);
            textView.setTextSize(12.0f);
            textView.setTypeface(font());
            textView.setGravity(17);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(-1, dp(48)));
            return;
        }
        int i4 = 0;
        int i5 = i > 0 ? i * 5 : 0;
        int iMin = Math.min(arrayListFixtureRows.size(), i5 + 5);
        while (i5 < iMin) {
            String[] strArrSplit = ((String) arrayListFixtureRows.get(i5)).split("\t");
            int iIntAt = strArrSplit.length > 3 ? intAt(strArrSplit, 3) : i3;
            int iIntAt2 = strArrSplit.length > 4 ? intAt(strArrSplit, 4) : i3;
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            linearLayout2.setGravity(i2);
            linearLayout2.setTag("fixture-row");
            linearLayout2.setPadding(dp(4), i4, dp(4), i4);
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(i4);
            linearLayout3.setGravity(i2);
            ImageView imageViewLogoView = iIntAt2 > 0 ? logoView(iIntAt2) : null;
            ImageView imageViewLogoView2 = iIntAt > 0 ? logoView(iIntAt) : null;
            if (imageViewLogoView != null) {
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(18), dp(18));
                layoutParams.setMarginStart(dp(3));
                layoutParams.setMarginEnd(dp(3));
                linearLayout3.addView(imageViewLogoView, layoutParams);
            }
            TextView textView2 = new TextView(this);
            textView2.setText(strArrSplit[1]);
            textView2.setTextColor(-526345);
            textView2.setTextSize(11.0f);
            textView2.setTypeface(font());
            textView2.setGravity(17);
            textView2.setSingleLine(true);
            textView2.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            linearLayout3.addView(textView2, new LinearLayout.LayoutParams(0, -1, 1.0f));
            if (imageViewLogoView2 != null) {
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(dp(18), dp(18));
                layoutParams2.setMarginStart(dp(3));
                layoutParams2.setMarginEnd(dp(3));
                linearLayout3.addView(imageViewLogoView2, layoutParams2);
            }
            linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, dp(24)));
            FrameLayout frameLayout = new FrameLayout(this);
            TextView textView3 = new TextView(this);
            textView3.setText(strArrSplit.length > 2 ? strArrSplit[2] : "");
            textView3.setTextColor(-1711276033);
            textView3.setTextSize(8.0f);
            textView3.setTypeface(font());
            textView3.setGravity(19);
            textView3.setSingleLine(true);
            textView3.setEllipsize(TextUtils.TruncateAt.END);
            frameLayout.addView(textView3, new FrameLayout.LayoutParams(dp(80), -1, 19));
            TextView textView4 = new TextView(this);
            textView4.setText(strArrSplit[0]);
            textView4.setTextColor(-2509974);
            textView4.setTextSize(10.0f);
            textView4.setTypeface(font(), 1);
            textView4.setGravity(17);
            textView4.setSingleLine(true);
            textView4.setBackgroundResource(R.drawable.time_chip);
            textView4.setPadding(dp(4), dp(1), dp(4), dp(1));
            frameLayout.addView(textView4, new FrameLayout.LayoutParams(dp(58), dp(18), 17));
            linearLayout2.addView(frameLayout, new LinearLayout.LayoutParams(-1, dp(20)));
            linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, dp(50)));
            View view = new View(this);
            view.setBackgroundColor(654311423);
            linearLayout.addView(view, new LinearLayout.LayoutParams(-1, dp(1)));
            i5++;
            i4 = 0;
            i3 = -1;
            i2 = 17;
        }
        ScrollView scrollView = z ? this.resultScroll : this.matchScroll;
        if (scrollView != null) {
            scrollView.post(new PrayerDream$$ExternalSyntheticLambda3(scrollView, 0));
        }
    }

    public final void buildMatches(String str) {
        if (str == null) {
            str = "";
        }
        this.matchesData = str;
        this.matchPage = 0;
        LinearLayout linearLayout = this.matchList;
        if (linearLayout != null) {
            linearLayout.animate().cancel();
            this.matchList.setAlpha(1.0f);
        }
        buildFixtureList(this.matchesData, this.matchList, false, this.matchPage);
        updateFixturePageLabel(false);
    }

    public final void buildPrayers() {
        long[] jArr;
        long timeInMillis;
        LinearLayout linearLayout = this.prayerRow;
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        long jCurrentTimeMillis = System.currentTimeMillis();
        int i = 0;
        while (true) {
            jArr = this.prayerAt;
            if (i >= 6) {
                break;
            }
            try {
                String[] strArrSplit = this.times[i].trim().split(":");
                Calendar calendar = Calendar.getInstance();
                calendar.set(11, Integer.parseInt(strArrSplit[0]));
                calendar.set(12, Integer.parseInt(strArrSplit[1]));
                calendar.set(13, 0);
                calendar.set(14, 0);
                timeInMillis = calendar.getTimeInMillis();
            } catch (Exception unused) {
                timeInMillis = Long.MAX_VALUE;
            }
            jArr[i] = timeInMillis;
            i++;
        }
        int iPendingIqamaIndex = WordOfDay.pendingIqamaIndex(jArr, jCurrentTimeMillis);
        if (iPendingIqamaIndex < 0) {
            iPendingIqamaIndex = WordOfDay.nextPrayerIndex(jArr, jCurrentTimeMillis);
        }
        int i2 = 0;
        while (i2 < 6) {
            if (i2 != 1) {
                LinearLayout linearLayout2 = new LinearLayout(this);
                linearLayout2.setOrientation(1);
                linearLayout2.setGravity(17);
                boolean z = i2 == iPendingIqamaIndex;
                linearLayout2.setBackgroundResource(z ? R.drawable.dream_card_active : R.drawable.dream_card);
                linearLayout2.setPadding(dp(5), dp(2), dp(5), dp(2));
                ImageView imageView = new ImageView(this);
                imageView.setImageResource(PRAYER_ICONS[i2]);
                imageView.setColorFilter(z ? -2509974 : -1275068417);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(12), dp(12));
                layoutParams.bottomMargin = dp(1);
                imageView.setLayoutParams(layoutParams);
                TextView textView = new TextView(this);
                textView.setText(PRAYERS[i2][0]);
                textView.setTextColor(z ? -2509974 : -1711276033);
                textView.setTextSize(9.0f);
                textView.setGravity(17);
                textView.setTypeface(font());
                TextView textView2 = new TextView(this);
                String str = this.times[i2];
                textView2.setText((str == null || str.isEmpty()) ? "—" : fmt12(this.times[i2]));
                textView2.setTextColor(z ? -526345 : -419430401);
                textView2.setTextSize(15.0f);
                textView2.setGravity(17);
                textView2.setTypeface(font(), 1);
                textView2.setIncludeFontPadding(false);
                linearLayout2.addView(imageView);
                linearLayout2.addView(textView);
                linearLayout2.addView(textView2);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                layoutParams2.setMarginStart(dp(4));
                layoutParams2.setMarginEnd(dp(4));
                this.prayerRow.addView(linearLayout2, 0, layoutParams2);
            }
            i2++;
        }
        updateCountdown();
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r13v0, types: [android.view.View, android.view.ViewGroup, android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r6v0 */
    /* JADX WARN: Type inference failed for: r6v1 */
    /* JADX WARN: Type inference failed for: r6v3, types: [android.view.ViewGroup] */
    /* JADX WARN: Type inference failed for: r6v4 */
    /* JADX WARN: Type inference failed for: r6v5 */
    /* JADX WARN: Type inference failed for: r6v6 */
    public final void buildRain(String str, String str2, String str3, String str4) {
        LinearLayout r6 = null;
        LinearLayout linearLayout = this.rainRow;
        if (linearLayout == null) {
            return;
        }
        linearLayout.removeAllViews();
        if (str == null || str.isEmpty()) {
            return;
        }
        String[] strArrSplit = str.split(",");
        String str5 = "";
        String[] strArrSplit2 = (str2 == null ? "" : str2).split(",");
        String[] strArrSplit3 = (str3 == null ? "" : str3).split(",");
        if (str4 != null) {
            str5 = str4;
        }
        String[] strArrSplit4 = str5.split(",");
        int i = 0;
        LinearLayout r7 = null;
        int i2 = 0;
        while (i2 < strArrSplit.length && i2 < 7) {
            if (i2 == 0 || i2 == 4) {
                r6 = r7;
                LinearLayout linearLayout2 = new LinearLayout(this);
                linearLayout2.setOrientation(i);
                linearLayout2.setGravity(16);
                this.rainRow.addView(linearLayout2, new LinearLayout.LayoutParams(-1, i, 1.0f));
                r6 = linearLayout2;
            }
            int iIntAt = intAt(strArrSplit2, i2);
            int iIntAt2 = intAt(strArrSplit4, i2);
            String strTrim = strArrSplit3.length > i2 ? strArrSplit3[i2].trim() : "—";
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(1);
            linearLayout3.setGravity(17);
            linearLayout3.setBackgroundResource(R.drawable.dream_mini);
            linearLayout3.setPadding(dp(2), dp(4), dp(2), dp(4));
            TextView textView = new TextView(this);
            textView.setText(strArrSplit[i2]);
            textView.setTextColor(-1711276033);
            textView.setTextSize(12.0f);
            textView.setGravity(17);
            textView.setTypeface(font());
            LinearLayout linearLayout4 = new LinearLayout(this);
            linearLayout4.setOrientation(0);
            linearLayout4.setGravity(17);
            TextView textView2 = new TextView(this);
            textView2.setText(emoji(iIntAt2));
            textView2.setTextSize(13.0f);
            textView2.setIncludeFontPadding(false);
            textView2.setGravity(17);
            TextView textView3 = new TextView(this);
            textView3.setText(ar(strTrim) + "°");
            textView3.setTextColor(-526345);
            textView3.setTextSize(15.0f);
            textView3.setGravity(17);
            textView3.setPadding(dp(3), 0, 0, 0);
            textView3.setTypeface(font(), 1);
            linearLayout4.addView(textView2);
            linearLayout4.addView(textView3);
            TextView textView4 = new TextView(this);
            textView4.setText(ar(String.valueOf(iIntAt)) + "٪");
            textView4.setTextColor(iIntAt >= 30 ? -8407335 : -1711276033);
            textView4.setTextSize(15.0f);
            textView4.setGravity(17);
            textView4.setPadding(dp(4), 0, 0, 0);
            textView4.setTypeface(font(), 1);
            linearLayout3.addView(textView);
            linearLayout3.addView(linearLayout4);
            linearLayout3.addView(textView4);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.setMarginStart(dp(4));
            layoutParams.setMarginEnd(dp(4));
            r6.addView(linearLayout3, 0, layoutParams);
            i2++;
            i = 0;
            r7 = r6;
        }
    }

    public final void buildResults(String str) {
        if (str == null) {
            str = "";
        }
        this.resultsData = str;
        this.resultPage = 0;
        LinearLayout linearLayout = this.resultList;
        if (linearLayout != null) {
            linearLayout.animate().cancel();
            this.resultList.setAlpha(1.0f);
        }
        buildFixtureList(this.resultsData, this.resultList, true, this.resultPage);
        updateFixturePageLabel(true);
    }

    public final int dp(int i) {
        return (int) TypedValue.applyDimension(1, i, getResources().getDisplayMetrics());
    }

    public final Typeface font() {
        Typeface typefaceCreateFromResourcesFamilyXml = isRestricted() ? null : ResourcesCompat.getFont(this, R.font.thmanyah);
        return typefaceCreateFromResourcesFamilyXml == null ? Typeface.DEFAULT : Typeface.create(typefaceCreateFromResourcesFamilyXml, 0);
    }

    public final ImageView logoView(int i) {
        ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(dp(6));
        gradientDrawable.setColor(-1052689);
        imageView.setBackground(gradientDrawable);
        imageView.setPadding(dp(2), dp(2), dp(2), dp(2));
        Bitmap bitmap = (Bitmap) LOGOS.get(Integer.valueOf(i));
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        } else {
            ExecutorService executorService = this.logoPool;
            if (executorService != null) {
                executorService.execute(new PrayerDream$$ExternalSyntheticLambda8(this, i, imageView));
            }
        }
        return imageView;
    }

    @Override // android.service.dreams.DreamService, android.view.Window.Callback
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        setContentView(R.layout.dream_prayer);
        this.content = findViewById(R.id.dreamRoot);
        this.prayerRow = (LinearLayout) findViewById(R.id.prayerRow);
        this.rainRow = (LinearLayout) findViewById(R.id.rainGrid);
        this.matchList = (LinearLayout) findViewById(R.id.matchList);
        this.resultList = (LinearLayout) findViewById(R.id.resultList);
        this.matchScroll = (ScrollView) findViewById(R.id.matchScroll);
        this.resultScroll = (ScrollView) findViewById(R.id.resultScroll);
        this.matchPageLabel = (TextView) findViewById(R.id.matchPageLabel);
        this.resultPageLabel = (TextView) findViewById(R.id.resultPageLabel);
        this.tempView = (TextView) findViewById(R.id.temp);
        this.conditionView = (TextView) findViewById(R.id.condition);
        this.hijriView = (TextView) findViewById(R.id.hijri);
        this.statusView = (TextView) findViewById(R.id.status);
        this.countdownView = (TextView) findViewById(R.id.countdown);
        this.clockView = (TextView) findViewById(R.id.clock);
        this.ampmView = (TextView) findViewById(R.id.ampm);
        this.weatherIcon = (TextView) findViewById(R.id.weatherIcon);
        this.dayWord = (TextView) findViewById(R.id.dayWord);
        this.gregDate = (TextView) findViewById(R.id.gregDate);
        Calendar calendar = Calendar.getInstance();
        TextView textView = this.dayWord;
        if (textView != null) {
            textView.setText(AR_DAYS[calendar.get(7) - 1]);
        }
        TextView textView2 = this.gregDate;
        if (textView2 != null) {
            textView2.setText(ar(String.valueOf(calendar.get(5))) + " " + AR_MONTHS[calendar.get(2)] + " " + ar(String.valueOf(calendar.get(1))) + " · حائل");
        }
        this.dayWord.addOnLayoutChangeListener(new ClockDream$$ExternalSyntheticLambda0(this, 2));
        SharedPreferences sharedPreferences = getSharedPreferences("prayer_dream", 0);
        if (sharedPreferences.contains("times")) {
            String[] strArrSplit = sharedPreferences.getString("times", "").split(",");
            if (strArrSplit.length == 6) {
                this.times = strArrSplit;
            }
            this.hijriView.setText(sharedPreferences.getString("hijri", ""));
            this.tempView.setText(sharedPreferences.getString("temp", "—"));
            this.conditionView.setText(sharedPreferences.getString("condition", ""));
            this.weatherIcon.setText(sharedPreferences.getString("wicon", "🌤️"));
            buildPrayers();
            buildRain(sharedPreferences.getString("days", ""), sharedPreferences.getString("probs", ""), sharedPreferences.getString("temps", ""), sharedPreferences.getString("codes", ""));
            buildMatches(sharedPreferences.getString("matches4", ""));
            buildResults(sharedPreferences.getString("results4", ""));
            this.statusView.setText(statusLine(sharedPreferences.getLong("last_update", 0L), true));
        } else {
            this.statusView.setText(statusLine(0L, true));
        }
        TextView textView3 = this.dayWord;
        if (textView3 != null) {
            textView3.post(new PrayerDream$$ExternalSyntheticLambda4(this, 1));
        }
        new Thread(new PrayerDream$$ExternalSyntheticLambda4(this, 0)).start();
    }

    @Override // android.service.dreams.DreamService, android.view.Window.Callback
    public final void onDetachedFromWindow() {
        Handler handler = this.handler;
        handler.removeCallbacks(this.tick);
        handler.removeCallbacks(this.groupPageTick);
        handler.removeCallbacks(this.nudge);
        ExecutorService executorService = this.logoPool;
        if (executorService != null) {
            executorService.shutdownNow();
        }
        super.onDetachedFromWindow();
    }

    @Override // android.service.dreams.DreamService
    public final void onDreamingStarted() {
        super.onDreamingStarted();
        this.content.setAlpha(0.0f);
        this.content.animate().alpha(1.0f).setDuration(900L).start();
        Handler handler = this.handler;
        handler.post(this.tick);
        AnonymousClass1 anonymousClass1 = this.groupPageTick;
        handler.removeCallbacks(anonymousClass1);
        handler.postDelayed(anonymousClass1, 5000L);
        handler.postDelayed(this.nudge, 60000L);
    }

    @Override // android.service.dreams.DreamService
    public final void onDreamingStopped() {
        Handler handler = this.handler;
        handler.removeCallbacks(this.tick);
        handler.removeCallbacks(this.groupPageTick);
        handler.removeCallbacks(this.nudge);
        super.onDreamingStopped();
    }

    public final void playPrayerAudioOnce(String str, int i, long j, int i2) {
        int iGenerateAudioSessionId;
        MediaPlayer mediaPlayerCreate;
        String str2 = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(j)) + "-" + i;
        String strConcat = "last_audio_".concat(str);
        SharedPreferences sharedPreferences = getSharedPreferences("prayer_dream", 0);
        if (str2.equals(sharedPreferences.getString(strConcat, ""))) {
            return;
        }
        AudioAttributes audioAttributesBuild = new AudioAttributes.Builder().setUsage(4).setContentType(1).build();
        AudioManager audioManager = (AudioManager) getSystemService("audio");
        if (audioManager == null || (iGenerateAudioSessionId = audioManager.generateAudioSessionId()) == -1 || (mediaPlayerCreate = MediaPlayer.create(this, i2, audioAttributesBuild, iGenerateAudioSessionId)) == null) {
            return;
        }
        sharedPreferences.edit().putString(strConcat, str2).apply();
        MediaPlayer mediaPlayer = this.activeAudioPlayer;
        if (mediaPlayer != null) {
            releaseAudioPlayer(mediaPlayer);
        }
        this.activeAudioPlayer = mediaPlayerCreate;
        mediaPlayerCreate.setOnCompletionListener(new PrayerDream$$ExternalSyntheticLambda1(this, 0));
        mediaPlayerCreate.setOnErrorListener(new PrayerDream$$ExternalSyntheticLambda2(this, 0));
        try {
            mediaPlayerCreate.start();
        } catch (RuntimeException unused) {
            releaseAudioPlayer(mediaPlayerCreate);
            sharedPreferences.edit().remove(strConcat).apply();
        }
    }

    public final void releaseAudioPlayer(MediaPlayer mediaPlayer) {
        if (this.activeAudioPlayer == mediaPlayer) {
            this.activeAudioPlayer = null;
        }
        try {
            mediaPlayer.release();
        } catch (RuntimeException unused) {
        }
    }

    public final void updateCountdown() {
        long jIqamaDelayMinutes;
        String str;
        if (this.countdownView == null) {
            return;
        }
        Calendar calendar = Calendar.getInstance();
        int i = calendar.get(11);
        int i2 = i % 12;
        if (i2 == 0) {
            i2 = 12;
        }
        TextView textView = this.clockView;
        if (textView != null) {
            textView.setText(ar(i2 + ":" + two(calendar.get(12))));
        }
        TextView textView2 = this.ampmView;
        if (textView2 != null) {
            textView2.setText(i < 12 ? "ص" : "م");
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        long[] jArr = this.prayerAt;
        int iPendingIqamaIndex = WordOfDay.pendingIqamaIndex(jArr, jCurrentTimeMillis);
        int iNextPrayerIndex = iPendingIqamaIndex >= 0 ? iPendingIqamaIndex : WordOfDay.nextPrayerIndex(jArr, jCurrentTimeMillis);
        if (iNextPrayerIndex < 0) {
            this.countdownView.setText("");
            return;
        }
        String[][] strArr = PRAYERS;
        if (iPendingIqamaIndex >= 0) {
            jIqamaDelayMinutes = (((long) WordOfDay.iqamaDelayMinutes(iNextPrayerIndex)) * 60000) + jArr[iNextPrayerIndex];
            str = "على إقامة " + strArr[iNextPrayerIndex][0];
        } else {
            long j = jArr[iNextPrayerIndex];
            jIqamaDelayMinutes = j <= jCurrentTimeMillis ? ((((jCurrentTimeMillis - j) / 86400000) + 1) * 86400000) + j : j;
            str = "على " + strArr[iNextPrayerIndex][0];
        }
        long jMax = Math.max(0L, (jIqamaDelayMinutes - jCurrentTimeMillis) / 1000);
        this.countdownView.setTypeface(font(), 1);
        this.countdownView.setText("باقي " + ar(String.valueOf(jMax / 3600)) + ":" + ar(two((jMax % 3600) / 60)) + ":" + ar(two(jMax % 60)) + " " + str);
    }

    public final void updateFixturePageLabel(boolean z) {
        String str;
        int size = fixtureRows(z ? this.resultsData : this.matchesData).size();
        int i = size > 0 ? (size + 4) / 5 : 0;
        TextView textView = z ? this.resultPageLabel : this.matchPageLabel;
        int i2 = z ? this.resultPage : this.matchPage;
        if (textView != null) {
            if (i > 1) {
                str = "مجموعة " + ar(String.valueOf(i2 + 1)) + " من " + ar(String.valueOf(i));
            } else {
                str = "";
            }
            textView.setText(str);
        }
    }
}
