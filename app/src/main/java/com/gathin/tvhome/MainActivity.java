package com.gathin.tvhome;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.tv.TvInputManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.SuperscriptSpan;
import android.util.AndroidRuntimeException;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.dynamicanimation.animation.FloatPropertyCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.Security;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.chrono.HijrahDate;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends Activity implements AppAdapter.TileListener {
    public static int COLUMNS = 4;
    public static String lastFocusedKey;
    public AppAdapter adapter;
    public View alertCard;
    public boolean alertDemo;
    public View ambient;
    public int ambientColor;
    public GradientDrawable ambientGlow;
    public boolean anyLive;
    public ImageView background;
    public int bgIndex;
    public TextView btnOptions;
    public TextView clockView;
    public TextView dateView;
    public TextView dayName;
    public float density;
    public LinearLayout dockRow;
    public View firstDock;
    public TextView footer;
    public GlassView glass;
    public float glassScrollShift;
    public boolean glassShown;
    public TextView greeting;
    public RecyclerView grid;
    public FrameLayout gridWrap;
    public TextView heroName;
    public boolean heroShown;
    public ArrayList ncmCached;
    public long ncmFetchedAt;
    public LinearLayout prayerStrip;
    public FrameLayout root;
    public TextView shamsiDate;
    public LinearLayout sportsBox;
    public TextView sportsCount;
    public TextView sportsResultsText;
    public TextView sportsTodayText;
    public SpringAnimation springX;
    public SpringAnimation springY;
    public TextView wCd;
    public TextView wCond;
    public TextView wIcon;
    public TextView wTemp;
    public TextView wWind;
    public View wordCard;
    public TextView wordHadith;
    public TextView wordHadithRef;
    public TextView wordRef;
    public TextView wordTafsir;
    public boolean wordTest;
    public TextView wordVerse;
    public static final int[] NIGHT_BACKGROUNDS = {R.drawable.bg_night_1, R.drawable.bg_night_2,
            R.drawable.bg_night_3, R.drawable.bg_night_4, R.drawable.bg_night_5, R.drawable.bg_night_6,
            R.drawable.bg_night_7, R.drawable.bg_night_8, R.drawable.bg_night_9};

    /** هل نحن في الوضع الليلي (بعد العشاء أو قبل الفجر)؟ */
    public static boolean isNight(Context c) {
        if (!c.getSharedPreferences("home_ui", 0).getBoolean("night_mode", true)) {
            return false;
        }
        SharedPreferences p = c.getSharedPreferences("home_info", 0);
        long isha = p.getLong("prayer_at_4", 0L);
        long fajr = p.getLong("prayer_at_0", 0L);
        long now = System.currentTimeMillis();
        if (fajr > 0 && now < fajr) {
            return true;
        }
        return isha > 0 && now >= isha;
    }

    /** صورة الخلفية المناسبة حسب الوقت. */
    public static int bgRes(Context c, int index) {
        int i = ((index % 9) + 9) % 9;
        return isNight(c) ? NIGHT_BACKGROUNDS[i] : BACKGROUNDS[i];
    }

    public static final int[] BACKGROUNDS = {R.drawable.bg_1, R.drawable.bg_2, R.drawable.bg_3, R.drawable.bg_4, R.drawable.bg_5, R.drawable.bg_6, R.drawable.bg_7, R.drawable.bg_8, R.drawable.bg_9};
    public static final String[] HIJRI_MONTHS = {"محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"};
    public static int lastFocused = 0;
    public static final int[] COMPS = {649, 5502, 7, 572};
    public static final String[][] SHORT_NAMES = {new String[]{"مانشستر يونايتد", "مان يونايتد"}, new String[]{"مانشستر سيتي", "مان سيتي"}, new String[]{"نيوكاسل يونايتد", "نيوكاسل"}, new String[]{"توتنهام هوتسبير", "توتنهام"}, new String[]{"كريستال بالاس", "بالاس"}, new String[]{"برايتون أند هوف ألبيون", "برايتون"}, new String[]{"نوتينغهام فورست", "فورست"}, new String[]{"شيفيلد يونايتد", "شيفيلد"}, new String[]{"ليدز يونايتد", "ليدز"}, new String[]{"وست هام يونايتد", "وست هام"}, new String[]{"إيبسويتش تاون", "إيبسويتش"}, new String[]{"هال سيتي", "هال"}, new String[]{"كوفنتري سيتي", "كوفنتري"}, new String[]{"ليستر سيتي", "ليستر"}, new String[]{"وولفرهامبتون واندررز", "وولفز"}, new String[]{"أستون فيلا", "فيلا"}, new String[]{"بورنموث", "بورنموث"}, new String[]{"سندرلاند", "سندرلاند"}};
    public final Handler clockHandler = new Handler(Looper.getMainLooper());
    public final AnonymousClass1 clockTick = new AnonymousClass1(this, 0);
    public final Handler sportsHandler = new Handler(Looper.getMainLooper());
    public final AnonymousClass1 sportsTick = new AnonymousClass1(this, 1);
    public final String[] PRAYER_NAMES = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
    public final String[] PRAYER_KEYS = {"Fajr", "Dhuhr", "Asr", "Maghrib", "Isha"};
    public final long[] prayerAt = new long[5];
    public final TextView[] prayerTimes = new TextView[5];
    public final TextView[] prayerLabels = new TextView[5];
    public final Handler infoHandler = new Handler(Looper.getMainLooper());
    public final AnonymousClass1 tick = new AnonymousClass1(this, 2);
    public final Handler handler = new Handler(Looper.getMainLooper());
    public final AnonymousClass4 networkCallback = new AnonymousClass4(this, 0);
    public final AnonymousClass5 inputCallback = new AnonymousClass5();
    public final AnonymousClass4 vpnCallback = new AnonymousClass4(this, 1);
    public final AnonymousClass1 minuteTick = new AnonymousClass1(this, 3);

    /* JADX INFO: renamed from: com.gathin.tvhome.MainActivity$1, reason: invalid class name */
    public final class AnonymousClass1 implements Runnable {
        public final /* synthetic */ int $r8$classId;
        public final /* synthetic */ MainActivity this$0;

        public /* synthetic */ AnonymousClass1(MainActivity mainActivity, int i) {
            this.$r8$classId = i;
            this.this$0 = mainActivity;
        }

        @Override // java.lang.Runnable
        public final void run() {
            String str;
            String str2;
            MainActivity mainActivity = this.this$0;
            switch (this.$r8$classId) {
                case 0:
                    if (mainActivity.clockView != null) {
                        Calendar calendar = Calendar.getInstance();
                        if (WordOfDay.prefs(mainActivity).getBoolean("clock24", false)) {
                            str = MainActivity.ar2(calendar.get(11)) + ":" + MainActivity.ar2(calendar.get(12));
                            str2 = "";
                        } else {
                            int i = calendar.get(10);
                            if (i == 0) {
                                i = 12;
                            }
                            str = MainActivity.ar(i) + ":" + MainActivity.ar2(calendar.get(12));
                            str2 = calendar.get(11) < 12 ? " ص" : " م";
                        }
                        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder(str + str2);
                        if (!str2.isEmpty()) {
                            int length = spannableStringBuilder.length();
                            int i2 = length - 1;
                            spannableStringBuilder.setSpan(new RelativeSizeSpan(0.34f), i2, length, 33);
                            spannableStringBuilder.setSpan(new SuperscriptSpan(), i2, length, 33);
                            spannableStringBuilder.setSpan(new ForegroundColorSpan(-2509974), i2, length, 33);
                        }
                        mainActivity.clockView.setText(spannableStringBuilder);
                    }
                    mainActivity.clockHandler.postDelayed(this, 1000L);
                    break;
                case 1:
                    int i3 = MainActivity.COLUMNS;
                    mainActivity.getClass();
                    new Thread(new MainActivity$$ExternalSyntheticLambda1(mainActivity, 1)).start();
                    break;
                case 2:
                    int i4 = MainActivity.COLUMNS;
                    mainActivity.updateCountdown();
                    mainActivity.infoHandler.postDelayed(this, 30000L);
                    break;
                default:
                    int i5 = MainActivity.COLUMNS;
                    mainActivity.updateGreeting();
                    mainActivity.getClass();
                    mainActivity.getClass();
                    long jCurrentTimeMillis = System.currentTimeMillis();
                    String str3 = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
                    for (int i6 = 0; i6 < 5; i6++) {
                        long j = mainActivity.prayerAt[i6];
                        if (j > 0 && jCurrentTimeMillis >= j && jCurrentTimeMillis - j <= 150000
                                && mainActivity.getSharedPreferences("home_ui", 0).getBoolean("adhan_on", true)) {
                            String str4 = "adhan_" + i6 + "_" + str3;
                            SharedPreferences sharedPreferences = mainActivity.getSharedPreferences("home_info", 0);
                            if (!sharedPreferences.getBoolean(str4, false)) {
                                sharedPreferences.edit().putBoolean(str4, true).apply();
                                Intent intent = new Intent(mainActivity, (Class<?>) AdhanActivity.class);
                                intent.putExtra("prayer", mainActivity.PRAYER_NAMES[i6]);
                                intent.putExtra("time", mainActivity.prayerTimes[i6].getText().toString());
                                mainActivity.startActivity(intent);
                                mainActivity.handler.postDelayed(this, 60000L);
                                break;
                            }
                        }
                    }
                    mainActivity.handler.postDelayed(this, 60000L);
                    break;
            }
        }
    }

    /* JADX INFO: renamed from: com.gathin.tvhome.MainActivity$10, reason: invalid class name */
    public final class AnonymousClass10 extends RecyclerView.OnScrollListener {
        public final /* synthetic */ int val$pos;

        public AnonymousClass10(int i) {
            this.val$pos = i;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
        public final void onScrollStateChanged(RecyclerView recyclerView, int i) {
            if (i != 0) {
                return;
            }
            recyclerView.removeOnScrollListener(this);
            RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = recyclerView.findViewHolderForAdapterPosition(this.val$pos);
            View viewFindViewById = viewHolderFindViewHolderForAdapterPosition != null ? viewHolderFindViewHolderForAdapterPosition.itemView.findViewById(R.id.card) : recyclerView.getChildAt(0);
            if (viewFindViewById != null) {
                viewFindViewById.requestFocus();
            }
        }
    }

    /* JADX INFO: renamed from: com.gathin.tvhome.MainActivity$11, reason: invalid class name */
    public static final class AnonymousClass11 implements Runnable {
        public final /* synthetic */ float val$max;
        public final /* synthetic */ float val$min;
        public final /* synthetic */ TextView val$v;

        public AnonymousClass11(TextView textView, float f, float f2) {
            this.val$v = textView;
            this.val$max = f;
            this.val$min = f2;
        }

        @Override // java.lang.Runnable
        public final void run() {
            TextView textView = this.val$v;
            CharSequence text = textView.getText();
            int width = (textView.getWidth() - textView.getPaddingStart()) - textView.getPaddingEnd();
            if (text == null || width <= 0) {
                return;
            }
            float fMax = this.val$max;
            textView.setTextSize(fMax);
            float fMeasureText = textView.getPaint().measureText(text.toString());
            float f = width;
            if (fMeasureText > f) {
                fMax = Math.max(this.val$min, ((fMax * f) / fMeasureText) * 0.96f);
            }
            textView.setTextSize(fMax);
        }
    }

    /* JADX INFO: renamed from: com.gathin.tvhome.MainActivity$4, reason: invalid class name */
    public final class AnonymousClass4 extends ConnectivityManager.NetworkCallback {
        public final /* synthetic */ int $r8$classId;
        public final /* synthetic */ MainActivity this$0;

        public /* synthetic */ AnonymousClass4(MainActivity mainActivity, int i) {
            this.$r8$classId = i;
            this.this$0 = mainActivity;
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public final void onAvailable(Network network) {
            switch (this.$r8$classId) {
                case 0:
                    MainActivity mainActivity = this.this$0;
                    mainActivity.handler.post(new MainActivity$$ExternalSyntheticLambda1(mainActivity, 5));
                    break;
                default:
                    MainActivity mainActivity2 = this.this$0;
                    mainActivity2.handler.post(new MainActivity$$ExternalSyntheticLambda1(mainActivity2, 5));
                    break;
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public final void onLost(Network network) {
            switch (this.$r8$classId) {
                case 0:
                    MainActivity mainActivity = this.this$0;
                    mainActivity.handler.post(new MainActivity$$ExternalSyntheticLambda1(mainActivity, 5));
                    break;
                default:
                    MainActivity mainActivity2 = this.this$0;
                    mainActivity2.handler.post(new MainActivity$$ExternalSyntheticLambda1(mainActivity2, 5));
                    break;
            }
        }
    }

    /* JADX INFO: renamed from: com.gathin.tvhome.MainActivity$5, reason: invalid class name */
    public final class AnonymousClass5 extends TvInputManager.TvInputCallback {
        public AnonymousClass5() {
        }

        @Override // android.media.tv.TvInputManager.TvInputCallback
        public final void onInputAdded(String str) {
            int i = MainActivity.COLUMNS;
            MainActivity.this.getClass();
        }

        @Override // android.media.tv.TvInputManager.TvInputCallback
        public final void onInputRemoved(String str) {
            int i = MainActivity.COLUMNS;
            MainActivity.this.getClass();
        }
    }

    /* JADX INFO: renamed from: com.gathin.tvhome.MainActivity$8, reason: invalid class name */
    public final class AnonymousClass8 extends RecyclerView.OnScrollListener {
        public final /* synthetic */ Object this$0;

        public /* synthetic */ AnonymousClass8(Object obj, int i) {
            this.this$0 = obj;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
        public final void onScrolled(RecyclerView recyclerView, int i, int i3) {
            MainActivity mainActivity = (MainActivity) this.this$0;
            if (mainActivity.glassShown) {
                float f = i;
                mainActivity.glassScrollShift -= f;
                GlassView glassView = mainActivity.glass;
                glassView.setTranslationY(glassView.getTranslationY() - f);
            }
        }
    }

    /* JADX INFO: renamed from: com.gathin.tvhome.MainActivity$9, reason: invalid class name */
    public final class AnonymousClass9 extends FloatPropertyCompat<View> {
        public AnonymousClass9() {
            super("translationY");
        }

        @Override // androidx.dynamicanimation.animation.FloatPropertyCompat
        public final float getValue(View obj) {
            return obj.getTranslationY() - MainActivity.this.glassScrollShift;
        }

        @Override // androidx.dynamicanimation.animation.FloatPropertyCompat
        public final void setValue(View obj, float f) {
            obj.setTranslationY(f + MainActivity.this.glassScrollShift);
        }
    }

    public static String ar(int i) {
        char[] charArray = "٠١٢٣٤٥٦٧٨٩".toCharArray();
        StringBuilder sb = new StringBuilder();
        for (char c : String.valueOf(i).toCharArray()) {
            if (c >= '0' && c <= '9') {
                c = charArray[c - '0'];
            }
            sb.append(c);
        }
        return sb.toString();
    }

    public static String ar2(int i) {
        return arabizeDigits(i < 10 ? "0" + i : String.valueOf(i));
    }

    public static String arabicHour(String str) {
        String str2;
        try {
            int i = Integer.parseInt(str.substring(11, 13));
            int i2 = Integer.parseInt(str.substring(14, 16));
            int i3 = i % 12;
            if (i3 == 0) {
                i3 = 12;
            }
            if (i < 12) {
                str2 = "صباحاً";
            } else {
                str2 = i < 16 ? "ظهراً" : "مساءً";
            }
            return ar(i3) + ":" + ar2(i2) + " " + str2;
        } catch (Exception unused) {
            return "";
        }
    }

    public static String arabizeDigits(String str) {
        if (str == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        char[] charArray = str.toCharArray();
        int length = charArray.length;
        for (int i = 0; i < length; i++) {
            char c = charArray[i];
            sb.append((c < '0' || c > '9') ? String.valueOf(c) : ar(c - '0'));
        }
        return sb.toString();
    }

    public static String clockOf(long j) {
        String str;
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(j);
        int i = calendar.get(11);
        int i2 = calendar.get(12);
        int i3 = i % 12;
        if (i3 == 0) {
            i3 = 12;
        }
        if (i < 12) {
            str = "صباحاً";
        } else {
            str = i < 16 ? "ظهراً" : "مساءً";
        }
        return ar(i3) + ":" + ar2(i2) + " " + str;
    }

    public static ArrayList demoAlerts() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new String[]{"أمطار غزيرة", "إنذار أحمر", "حتى ٩ م", "3", "red"});
        arrayList.add(new String[]{"أمطار متوسطة", "إنذار برتقالي", "حتى ١:٠٠ ص", "2", "orange"});
        arrayList.add(new String[]{"رياح نشطة", "تنبيه أصفر", "حتى ١١ م", "1", "yellow"});
        return arrayList;
    }

    public static ArrayList fetchGames(android.content.Context ctx, int i) {
        String str;
        ArrayList arrayList = new ArrayList();
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.add(5, i);
            String str2 = new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(calendar.getTime());
            JSONArray jSONArrayOptJSONArray = new JSONObject(httpGet("https://webws.365scores.com/web/games/?appTypeId=5&langId=27&timezoneName=Asia/Riyadh&userCountryId=174&sports=1&startDate=" + str2 + "&endDate=" + str2)).optJSONArray("games");
            for (int i2 = 0; jSONArrayOptJSONArray != null && i2 < jSONArrayOptJSONArray.length(); i2++) {
                JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i2);
                if (jSONObjectOptJSONObject != null) {
                    int iOptInt = jSONObjectOptJSONObject.optInt("competitionId", -1);
                    boolean z = SportsSettings.compAllowed(ctx, iOptInt);
                    if (z) {
                        JSONObject jSONObjectOptJSONObject2 = jSONObjectOptJSONObject.optJSONObject("homeCompetitor");
                        JSONObject jSONObjectOptJSONObject3 = jSONObjectOptJSONObject.optJSONObject("awayCompetitor");
                        if (jSONObjectOptJSONObject2 != null && jSONObjectOptJSONObject3 != null) {
                            int iRound = (int) Math.round(jSONObjectOptJSONObject2.optDouble("score", -1.0d));
                            int iRound2 = (int) Math.round(jSONObjectOptJSONObject3.optDouble("score", -1.0d));
                            try {
                                Locale locale = Locale.US;
                                Date date = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", locale).parse(jSONObjectOptJSONObject.optString("startTime", ""));
                                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", locale);
                                simpleDateFormat.setTimeZone(TimeZone.getTimeZone("Asia/Riyadh"));
                                str = simpleDateFormat.format(date);
                            } catch (Exception unused) {
                                str = "";
                            }
                            String rawHome = jSONObjectOptJSONObject2.optString("name", "");
                            String rawAway = jSONObjectOptJSONObject3.optString("name", "");
                            if (!SportsSettings.teamAllowed(ctx, iOptInt, rawHome, rawAway)) {
                                continue;
                            }
                            arrayList.add(new String[]{"", shortName(rawHome), shortName(rawAway), String.valueOf(iRound), String.valueOf(iRound2), jSONObjectOptJSONObject.optString("statusText", ""), str, jSONObjectOptJSONObject.optString("gameTimeDisplay", ""), String.valueOf(iOptInt)});
                        }
                    }
                }
            }
        } catch (Exception e) {
            Log.i("SPORTS", "fetch failed: " + e);
        }
        return arrayList;
    }

    public static String httpGet(String str) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
        httpURLConnection.setConnectTimeout(12000);
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0");
        InputStream inputStream = httpURLConnection.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[8192];
        while (true) {
            int i = inputStream.read(bArr);
            if (i <= 0) {
                inputStream.close();
                httpURLConnection.disconnect();
                return new String(byteArrayOutputStream.toByteArray(), "UTF-8");
            }
            byteArrayOutputStream.write(bArr, 0, i);
        }
    }

    public static String httpPostJson(String str) throws IOException {
        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://www.ncm.gov.sa/manned-alerts").openConnection();
        httpURLConnection.setRequestMethod("POST");
        httpURLConnection.setConnectTimeout(12000);
        httpURLConnection.setReadTimeout(15000);
        httpURLConnection.setRequestProperty("Content-Type", "application/json");
        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0");
        httpURLConnection.setRequestProperty("Referer", "https://www.ncm.gov.sa/ar/early-warning");
        httpURLConnection.setDoOutput(true);
        OutputStream outputStream = httpURLConnection.getOutputStream();
        outputStream.write(str.getBytes("UTF-8"));
        outputStream.close();
        InputStream inputStream = httpURLConnection.getInputStream();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[8192];
        while (true) {
            int i = inputStream.read(bArr);
            if (i <= 0) {
                inputStream.close();
                httpURLConnection.disconnect();
                return new String(byteArrayOutputStream.toByteArray(), "UTF-8");
            }
            byteArrayOutputStream.write(bArr, 0, i);
        }
    }

    public static long ncmMillis(String str) {
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            simpleDateFormat.setTimeZone(TimeZone.getTimeZone("Asia/Riyadh"));
            Date date = simpleDateFormat.parse(str);
            if (date == null) {
                return 0L;
            }
            return date.getTime();
        } catch (Exception unused) {
            return 0L;
        }
    }

    public static int num(String str) {
        try {
            return Integer.parseInt(str.trim());
        } catch (Exception unused) {
            return -1;
        }
    }

    public static int priorityOf(String[] strArr) {
        boolean z = (strArr[5].contains("لم تبدأ") || strArr[5].isEmpty()) ? false : true;
        int i = 99;
        try {
            if (strArr.length > 8) {
                i = Integer.parseInt(strArr[8]);
            }
        } catch (Exception unused) {
        }
        int i2 = 3;
        for (int i3 = 0; i3 < 4; i3++) {
            if (COMPS[i3] == i) {
                i2 = i3;
            }
        }
        return (z ? 0 : 10) + i2;
    }

    public static String shortName(String str) {
        if (str == null) {
            return "";
        }
        String[][] strArr = SHORT_NAMES;
        for (int i = 0; i < 18; i++) {
            String[] strArr2 = strArr[i];
            if (str.contains(strArr2[0])) {
                return str.replace(strArr2[0], strArr2[1]);
            }
        }
        return str;
    }

    public static void txt(TextView textView, Typeface typeface, float f, float f2) {
        if (textView == null) {
            return;
        }
        textView.setTypeface(typeface);
        textView.setTextSize(2, f * f2);
    }

    public final void applyBackground(boolean z, int i) {
        this.bgIndex = ((i % 9) + 9) % 9;
        getSharedPreferences("home", 0).edit().putInt("bg", this.bgIndex).apply();
        if (z) {
            this.background.animate().alpha(0.0f).setDuration(220L).withEndAction(new MainActivity$$ExternalSyntheticLambda1(this, 3)).start();
        } else {
            this.background.setImageResource(bgRes(this, this.bgIndex));
        }
    }

    public final void applyBackgroundForNow(boolean z) {
        int i = getSharedPreferences("home_ui", 0).getInt("bg", -1);
        if (i >= 0) {
            applyBackground(z, i);
            return;
        }
        SharedPreferences sharedPreferences = getSharedPreferences("home", 0);
        long jCurrentTimeMillis = System.currentTimeMillis() / 300000;
        int i2 = sharedPreferences.getLong("bg_slot", -1L) == jCurrentTimeMillis ? sharedPreferences.getInt("bg_idx", -1) : -1;
        if (i2 < 0) {
            i2 = (int) (jCurrentTimeMillis % ((long) 9));
        }
        applyBackground(z, i2);
        sharedPreferences.edit().putLong("bg_slot", jCurrentTimeMillis).putInt("bg_idx", i2).apply();
    }

    public final void applyStyle() {
        Typeface typeface = WordOfDay.typeface(this);
        Typeface font = WordOfDay.font(this) == 0 ? getResources().getFont(R.font.thuluth) : typeface;
        float f = WordOfDay.SCALES[WordOfDay.size(this)];
        txt(this.clockView, typeface, 62.0f, f);
        txt(this.greeting, typeface, 14.0f, f);
        TextView textView = this.dayName;
        if (textView != null) {
            textView.setTypeface(font);
        }
        txt(this.dayName, font, 30.0f, f);
        txt(this.shamsiDate, typeface, 15.0f, f);
        txt(this.dateView, typeface, 13.0f, f);
        txt((TextView) findViewById(R.id.wCity), typeface, 19.0f, f);
        txt(this.sportsTodayText, typeface, 13.0f, f);
        txt(this.sportsResultsText, typeface, 12.0f, f);
        txt(this.sportsCount, typeface, 11.0f, f);
        txt(this.wTemp, typeface, 38.0f, f);
        txt(this.wCond, typeface, 15.0f, f);
        txt(this.wWind, typeface, 12.0f, f);
        txt(this.wCd, typeface, 14.0f, f);
        txt(this.wIcon, typeface, 28.0f, f);
        txt(this.footer, typeface, 10.0f, f);
        if (this.btnOptions == null) {
            TextView textView2 = (TextView) findViewById(R.id.btnOptions);
            this.btnOptions = textView2;
            textView2.setOnClickListener(new MainActivity$$ExternalSyntheticLambda7(this, 0));
        }
        if (this.btnOptions.getVisibility() == 0) {
            txt(this.btnOptions, typeface, 16.0f, f);
        }
        for (int i = 0; i < 5; i++) {
            txt(this.prayerLabels[i], typeface, 15.0f, f);
            txt(this.prayerTimes[i], typeface, 20.0f, f);
        }
        buildDock();
        Handler handler = this.clockHandler;
        AnonymousClass1 anonymousClass1 = this.clockTick;
        handler.removeCallbacks(anonymousClass1);
        handler.post(anonymousClass1);
    }

    public final void applyTimes(String str) {
        long[] jArr = this.prayerAt;
        TextView[] textViewArr = this.prayerTimes;
        String[] strArrSplit = str.split(",");
        SharedPreferences.Editor editorEdit = getSharedPreferences("home_info", 0).edit();
        editorEdit.putString("prayer_day", new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()));
        for (int i = 0; i < 5 && i < strArrSplit.length; i++) {
            String strTrim = strArrSplit[i].trim();
            if (strTrim.length() >= 5) {
                try {
                    int i2 = Integer.parseInt(strTrim.substring(0, 2));
                    int i3 = Integer.parseInt(strTrim.substring(3, 5));
                    int i4 = i2 % 12;
                    if (i4 == 0) {
                        i4 = 12;
                    }
                    textViewArr[i].setText(ar(i4) + ":" + ar2(i3));
                    Calendar calendar = Calendar.getInstance();
                    calendar.set(11, i2);
                    calendar.set(12, i3);
                    calendar.set(13, 0);
                    calendar.set(14, 0);
                    jArr[i] = calendar.getTimeInMillis();
                    editorEdit.putLong("prayer_at_" + i, jArr[i]);
                    editorEdit.putString("prayer_txt_" + i, textViewArr[i].getText().toString());
                    editorEdit.putString("prayer_name_" + i, this.PRAYER_NAMES[i]);
                } catch (Exception unused) {
                }
            }
        }
        editorEdit.apply();
        WordOfDay.schedule(this);
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0031  */
    public final void applyWordCard() {
        boolean z;
        if (this.wordCard == null) {
            return;
        }
        boolean z2 = true;
        if (getSharedPreferences("home_ui", 0).getBoolean("word_auto", true)) {
            long[] jArr = this.prayerAt;
            if (!WordOfDay.inWindow(this, jArr.length > 0 ? jArr[0] : 0L) || WordOfDay.verse(this).isEmpty()) {
                z = false;
            } else {
                z = true;
            }
        } else {
            z = false;
        }
        if (!this.wordTest && !z) {
            z2 = false;
        }
        this.wordCard.setVisibility(z2 ? 0 : 8);
        LinearLayout linearLayout = this.sportsBox;
        if (linearLayout == null || !z2) {
            return;
        }
        linearLayout.setVisibility(8);
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0098 A[PHI: r7
      0x0098: PHI (r7v8 java.lang.String) = 
      (r7v1 java.lang.String)
      (r7v2 java.lang.String)
      (r7v3 java.lang.String)
      (r7v4 java.lang.String)
      (r7v5 java.lang.String)
     binds: [B:16:0x0096, B:19:0x00a0, B:22:0x00a9, B:25:0x00b2, B:28:0x00bb] A[DONT_GENERATE, DONT_INLINE]] */
    public final void buildDock() {
        String strTrim;
        this.dockRow.removeAllViews();
        this.firstDock = null;
        PackageManager packageManager = getPackageManager();
        ArrayList arrayList = new ArrayList();
        for (String str : WordOfDay.homeApps(this)) {
            try {
                arrayList.add(new String[]{str, packageManager.getApplicationLabel(packageManager.getApplicationInfo(str, 0)).toString()});
            } catch (Exception unused) {
            }
        }
        float f = WordOfDay.SCALES[WordOfDay.size(this)];
        Typeface typeface = WordOfDay.typeface(this);
        if (this.dockRow.getChildCount() == 0) {
            this.dockRow.addView(dockItem("خيارات", true, new MainActivity$$ExternalSyntheticLambda7(this, 1), f, typeface));
            this.dockRow.addView(separator());
        }
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            String str2 = ((String[]) arrayList.get(size))[0];
            this.dockRow.addView(separator());
            LinearLayout linearLayout = this.dockRow;
            String str3 = ((String[]) arrayList.get(size))[1];
            if (str3 == null) {
                strTrim = "";
            } else {
                strTrim = str3.trim();
                String str4 = "Google Play";
                if (strTrim.contains("Google Play")) {
                    strTrim = str4;
                } else {
                    str4 = "IPTV";
                    if (strTrim.startsWith("IPTV")) {
                        strTrim = str4;
                    } else {
                        str4 = "شاهد";
                        if (strTrim.contains("شاهد")) {
                            strTrim = str4;
                        } else {
                            str4 = "الإعدادات";
                            if (strTrim.contains("الإعدادات")) {
                                strTrim = str4;
                            } else {
                                str4 = "YouTube";
                                if (strTrim.contains("YouTube")) {
                                    strTrim = str4;
                                } else if (strTrim.length() > 14) {
                                    strTrim = strTrim.substring(0, 13) + "…";
                                }
                            }
                        }
                    }
                }
            }
            linearLayout.addView(dockItem(strTrim, false, new AppAdapter$$ExternalSyntheticLambda0(this, str2, 3), f, typeface));
        }
        LinearLayout linearLayout2 = this.dockRow;
        this.firstDock = linearLayout2.getChildAt(linearLayout2.getChildCount() - 1);
        HorizontalScrollView horizontalScrollView = (HorizontalScrollView) findViewById(R.id.dockScroll);
        horizontalScrollView.post(new PrayerDream$$ExternalSyntheticLambda3(horizontalScrollView, 2));
    }

    public final TextView dockItem(String str, boolean z, View.OnClickListener onClickListener, float f, Typeface typeface) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(2, f * 14.0f);
        textView.setTypeface(typeface);
        textView.setTextColor(z ? -1456257 : -219158828);
        textView.setGravity(17);
        textView.setPadding(dp(7), dp(5), dp(7), dp(5));
        textView.setBackgroundResource(R.drawable.dock_item_bg);
        textView.setFocusable(true);
        textView.setClickable(true);
        textView.setOnClickListener(onClickListener);
        textView.setOnFocusChangeListener(new MainActivity$$ExternalSyntheticLambda14(z));
        textView.setOnKeyListener(new MainActivity$$ExternalSyntheticLambda15());
        return textView;
    }

    public final int dp(int i) {
        return Math.round(i * this.density);
    }

    public final List fetchNcmAlert() {
        ArrayList arrayList;
        JSONArray jSONArray;
        if (System.currentTimeMillis() - this.ncmFetchedAt < 600000) {
            return this.ncmCached;
        }
        this.ncmFetchedAt = System.currentTimeMillis();
        try {
            Locale locale = Locale.US;
            JSONArray jSONArrayOptJSONArray = new JSONObject(httpPostJson("{\"from_date\":\"" + new SimpleDateFormat("yyyy-MM-dd", locale).format(new Date()) + "\",\"to_date\":\"" + new SimpleDateFormat("yyyy-MM-dd", locale).format(new Date(System.currentTimeMillis() + 259200000)) + "\",\"lang\":\"ar\"}")).optJSONArray("data");
            long jCurrentTimeMillis = System.currentTimeMillis();
            arrayList = new ArrayList();
            int i = 0;
            while (jSONArrayOptJSONArray != null && i < jSONArrayOptJSONArray.length()) {
                JSONObject jSONObjectOptJSONObject = jSONArrayOptJSONArray.optJSONObject(i);
                if (jSONObjectOptJSONObject == null) {
                    jSONArray = jSONArrayOptJSONArray;
                } else {
                    JSONObject jSONObjectOptJSONObject2 = jSONObjectOptJSONObject.optJSONObject("region");
                    String strOptString = "";
                    if ((jSONObjectOptJSONObject2 == null ? "" : jSONObjectOptJSONObject2.optString("ar", "")).contains("حائل")) {
                        long jNcmMillis = ncmMillis(jSONObjectOptJSONObject.optString("fromDate", ""));
                        long jNcmMillis2 = ncmMillis(jSONObjectOptJSONObject.optString("toDate", ""));
                        if (jNcmMillis2 > jCurrentTimeMillis && jNcmMillis <= 86400000 + jCurrentTimeMillis) {
                            JSONObject jSONObjectOptJSONObject3 = jSONObjectOptJSONObject.optJSONObject("alert_type");
                            JSONObject jSONObjectOptJSONObject4 = jSONObjectOptJSONObject.optJSONObject("alert_status");
                            String strOptString2 = jSONObjectOptJSONObject4 != null ? jSONObjectOptJSONObject4.optString("ar", "تنبيه جوي") : "تنبيه جوي";
                            String strOptString3 = jSONObjectOptJSONObject3 != null ? jSONObjectOptJSONObject3.optString("ar", "تنبيه") : "تنبيه";
                            StringBuilder sb = new StringBuilder();
                            sb.append("حتى ");
                            String strClockOf = clockOf(jNcmMillis2);
                            sb.append(strClockOf == null ? "" : strClockOf.replace("صباحاً", "ص").replace("مساءً", "م").replace("ظهراً", "ظ"));
                            String string = sb.toString();
                            String strOptString4 = jSONObjectOptJSONObject3 == null ? "orange" : jSONObjectOptJSONObject3.optString("color", "orange");
                            Iterator it = arrayList.iterator();
                            while (true) {
                                int i2 = 1;
                                if (!it.hasNext()) {
                                    jSONArray = jSONArrayOptJSONArray;
                                    if (jSONObjectOptJSONObject3 != null) {
                                        strOptString = jSONObjectOptJSONObject3.optString("color", "");
                                    }
                                    if (strOptString.contains("red")) {
                                        i2 = 3;
                                    } else if (strOptString.contains("orange")) {
                                        i2 = 2;
                                    } else if (!strOptString.contains("yellow")) {
                                        i2 = 0;
                                    }
                                    arrayList.add(new String[]{strOptString2, strOptString3, string, String.valueOf(i2), strOptString4});
                                    break;
                                }
                                String[] strArr = (String[]) it.next();
                                jSONArray = jSONArrayOptJSONArray;
                                if (strArr[0].equals(strOptString2) && strArr[1].equals(strOptString3) && strArr[2].equals(string)) {
                                    break;
                                }
                                jSONArrayOptJSONArray = jSONArray;
                            }
                        }
                    }
                    jSONArray = jSONArrayOptJSONArray;
                }
                i++;
                jSONArrayOptJSONArray = jSONArray;
            }
            Collections.sort(arrayList, new PrayerDream$$ExternalSyntheticLambda10(2));
        } catch (Exception e) {
            Log.i("NCM", "fetch failed: " + e);
            arrayList = null;
        }
        this.ncmCached = arrayList;
        return arrayList;
    }

    public final void focusTile(int i) {
        if (this.adapter.items.size() == 0) {
            return;
        }
        int iMax = Math.max(0, Math.min(i, this.adapter.items.size() - 1));
        RecyclerView.ViewHolder viewHolderFindViewHolderForAdapterPosition = this.grid.findViewHolderForAdapterPosition(iMax);
        if (viewHolderFindViewHolderForAdapterPosition != null) {
            View viewFindViewById = viewHolderFindViewHolderForAdapterPosition.itemView.findViewById(R.id.card);
            if (viewFindViewById.isFocused()) {
                onTileFocused(viewFindViewById, iMax);
                return;
            } else {
                viewFindViewById.requestFocus();
                return;
            }
        }
        this.grid.addOnScrollListener(new AnonymousClass10(iMax));
        RecyclerView recyclerView = this.grid;
        if (recyclerView.isLayoutSuppressed()) {
            return;
        }
        RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
        if (layoutManager == null) {
            Log.e("RecyclerView", "Cannot smooth scroll without a LayoutManager set. Call setLayoutManager with a non-null argument.");
        } else {
            layoutManager.smoothScrollToPosition(recyclerView, null, iMax);
        }
    }

    public final void hideHero() {
        if (this.heroShown) {
            this.heroShown = false;
            this.heroName.animate().alpha(0.0f).setDuration(160L).start();
            this.ambient.animate().alpha(0.0f).setDuration(300L).start();
        }
    }

    @Override // android.app.Activity
    public final void onBackPressed() {
        FrameLayout frameLayout = this.gridWrap;
        if (frameLayout == null || frameLayout.getVisibility() != 0) {
            return;
        }
        if (this.glassShown) {
            this.glassShown = false;
            this.glass.animate().alpha(0.0f).setDuration(160L).start();
        }
        hideHero();
        this.gridWrap.setVisibility(8);
        this.dockRow.post(new MainActivity$$ExternalSyntheticLambda1(this, 4));
    }

    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        getWindow().addFlags(128);
        if (getIntent() != null && getIntent().getBooleanExtra("word_reset", false)) {
            getSharedPreferences("home_info", 0).edit().remove("word_day").putInt("word_next", 1).putInt("word_hadith", 0).apply();
        }
        if (getIntent() != null && getIntent().getIntExtra("word_start", 0) > 0) {
            getSharedPreferences("home_info", 0).edit().remove("word_day").remove("word_v1").remove("word_v2").putInt("word_next", getIntent().getIntExtra("word_start", 1)).apply();
        }
        super.onCreate(bundle);
        if (!getSharedPreferences("home_ui", MODE_PRIVATE).getBoolean("setup_done", false)) {
            startActivity(new android.content.Intent(this, SetupActivity.class));
        }
        setContentView(R.layout.activity_main);
        startPixelShift();
        WordOfDay.scheduleDailyRefresh(this);
        this.density = getResources().getDisplayMetrics().density;
        COLUMNS = Math.max(1, getResources().getInteger(R.integer.columns));
        getString(R.string.live_tv_package).getClass();
        this.root = (FrameLayout) findViewById(R.id.root);
        this.glass = (GlassView) findViewById(R.id.glass);
        this.ambient = findViewById(R.id.ambient);
        this.background = (ImageView) findViewById(R.id.background);
        this.dateView = (TextView) findViewById(R.id.date);
        this.heroName = (TextView) findViewById(R.id.heroName);
        GradientDrawable gradientDrawable = new GradientDrawable();
        this.ambientGlow = gradientDrawable;
        gradientDrawable.setGradientType(1);
        this.ambientGlow.setGradientCenter(0.32f, 0.42f);
        this.ambient.setBackground(this.ambientGlow);
        this.ambient.addOnLayoutChangeListener(new ClockDream$$ExternalSyntheticLambda0(this, 1));
        this.greeting = (TextView) findViewById(R.id.greeting);
        this.clockView = (TextView) findViewById(R.id.clock);
        this.clockHandler.post(this.clockTick);
        this.shamsiDate = (TextView) findViewById(R.id.shamsiDate);
        try {
            Log.i("NCM", "conscrypt installed");
        } catch (Throwable th) {
            Log.i("NCM", "conscrypt unavailable: " + th);
        }
        this.wordCard = findViewById(R.id.wordCard);
        this.wordVerse = (TextView) findViewById(R.id.wordVerse);
        this.wordRef = (TextView) findViewById(R.id.wordRef);
        this.wordHadith = (TextView) findViewById(R.id.wordHadith);
        this.wordHadithRef = (TextView) findViewById(R.id.wordHadithRef);
        this.wordTafsir = (TextView) findViewById(R.id.wordTafsir);
        if (this.wordVerse != null) {
            Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getAssets(), "fonts/amiri.ttf");
            this.wordVerse.setTypeface(typefaceCreateFromAsset);
            this.wordHadith.setTypeface(typefaceCreateFromAsset);
            refreshWordTexts();
        }
        this.alertCard = findViewById(R.id.alertCard);
        if (getIntent() != null && getIntent().getBooleanExtra("test_alert", false)) {
            this.alertDemo = true;
            this.alertCard.setVisibility(0);
            renderAlerts(demoAlerts());
        }
        this.dayName = (TextView) findViewById(R.id.dayName);
        getString(R.string.vpn_app).getClass();
        applyBackgroundForNow(false);
        RecyclerView recyclerView = (RecyclerView) findViewById(R.id.grid);
        this.grid = recyclerView;
        recyclerView.setLayoutManager(new GridLayoutManager(this, COLUMNS));
        this.grid.setHasFixedSize(true);
        this.grid.setItemAnimator(null);
        this.grid.addItemDecoration(new DockDecoration(COLUMNS, this.density));
        this.grid.setLayoutAnimation(new LayoutAnimationController(AnimationUtils.loadAnimation(this, R.anim.tile_enter), 0.06f));
        AppAdapter appAdapter = new AppAdapter(this, this, COLUMNS);
        this.adapter = appAdapter;
        this.grid.setAdapter(appAdapter);
        this.gridWrap = (FrameLayout) findViewById(R.id.gridWrap);
        this.dockRow = (LinearLayout) findViewById(R.id.dockRow);
        this.prayerStrip = (LinearLayout) findViewById(R.id.prayerStrip);
        this.wIcon = (TextView) findViewById(R.id.wIcon);
        this.wTemp = (TextView) findViewById(R.id.wTemp);
        this.wCond = (TextView) findViewById(R.id.wCond);
        this.wWind = (TextView) findViewById(R.id.wWind);
        this.wCd = (TextView) findViewById(R.id.wCd);
        this.footer = (TextView) findViewById(R.id.footer);
        this.sportsBox = (LinearLayout) findViewById(R.id.sportsBox);
        this.sportsCount = (TextView) findViewById(R.id.sportsCount);
        this.sportsResultsText = (TextView) findViewById(R.id.sportsResultsText);
        this.sportsTodayText = (TextView) findViewById(R.id.sportsTodayText);
        View viewFindViewById = findViewById(R.id.sportsHeader);
        if (viewFindViewById != null) {
            viewFindViewById.setVisibility(8);
        }
        this.prayerStrip.removeAllViews();
        for (int i = 4; i >= 0; i--) {
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setGravity(17);
            linearLayout.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textView = new TextView(this);
            textView.setText(this.PRAYER_NAMES[i]);
            textView.setTextColor(-638589228);
            textView.setGravity(17);
            textView.setIncludeFontPadding(true);
            TextView textView2 = new TextView(this);
            textView2.setText("—");
            textView2.setTextColor(-529454);
            textView2.setGravity(17);
            textView2.setIncludeFontPadding(true);
            linearLayout.addView(textView);
            linearLayout.addView(textView2);
            this.prayerStrip.addView(linearLayout);
            this.prayerLabels[i] = textView;
            this.prayerTimes[i] = textView2;
            if (i > 0) {
                View view = new View(this);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(1), dp(38));
                layoutParams.topMargin = dp(10);
                view.setLayoutParams(layoutParams);
                view.setBackgroundColor(1507439466);
                this.prayerStrip.addView(view);
            }
        }
        buildDock();
        SharedPreferences sharedPreferences = getSharedPreferences("home_info", 0);
        String string = sharedPreferences.getString("times", "");
        if (!string.isEmpty()) {
            applyTimes(string);
        }
        String string2 = sharedPreferences.getString("temp", "");
        if (!string2.isEmpty()) {
            this.wTemp.setText("\u2066" + string2 + "\u2069");
            this.wCond.setText(sharedPreferences.getString("cond", ""));
            this.wIcon.setText(sharedPreferences.getString("icon", "⛅"));
            this.wWind.setText(sharedPreferences.getString("wind", ""));
        }
        updateCountdown();
        this.grid.addOnScrollListener(new AnonymousClass8(this, 0));
        this.springX = new SpringAnimation(this.glass, SpringAnimation.TRANSLATION_X);
        SpringAnimation springAnimation = new SpringAnimation(this.glass, new AnonymousClass9());
        this.springY = springAnimation;
        SpringAnimation[] springAnimationArr = {this.springX, springAnimation};
        for (int i2 = 0; i2 < 2; i2++) {
            SpringAnimation springAnimation2 = springAnimationArr[i2];
            SpringForce springForce = new SpringForce();
            springForce.setStiffness(260.0f);
            springForce.setDampingRatio(0.58f);
            springAnimation2.setSpring(springForce);
        }
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != 0) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 42);
        }
        WordOfDay.schedule(this);
        if (getIntent() != null && getIntent().getBooleanExtra("test_alarm", false)) {
            WordOfDay.scheduleTest(this);
        }
        if (getIntent() != null && getIntent().getBooleanExtra("test_word", false)) {
            this.wordTest = true;
            new Thread(new WordOfDay$$ExternalSyntheticLambda0(this, 0L, true)).start();
            this.infoHandler.postDelayed(new MainActivity$$ExternalSyntheticLambda1(this, 0), 4000L);
            applyWordCard();
        }
        if (getIntent() != null && getIntent().getBooleanExtra("test_adhan", false)) {
            startActivity(new Intent(this, (Class<?>) AdhanActivity.class).putExtra("test", true).putExtra("style", -1).putExtra("prayer", "المغرب").putExtra("time", "٥:٣٧ م"));
        }
        View viewFindViewById2 = findViewById(R.id.btnOptions);
        if (viewFindViewById2 != null) {
            viewFindViewById2.setVisibility(8);
        }
        applyStyle();
        getWindow().getDecorView().getViewTreeObserver().addOnGlobalFocusChangeListener(new MainActivity$$ExternalSyntheticLambda2(this));
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(ConnectivityManager.class);
        TvInputManager tvInputManager = (TvInputManager) getSystemService("tv_input");
        if (tvInputManager != null) {
            tvInputManager.registerCallback(this.inputCallback, this.handler);
        }
        if (connectivityManager != null) {
            connectivityManager.registerDefaultNetworkCallback(this.networkCallback);
            connectivityManager.registerNetworkCallback(new NetworkRequest.Builder().addTransportType(4).removeCapability(15).build(), this.vpnCallback);
        }
    }

    /** إزاحة بكسل بسيطة كل ٤٥ ثانية ضد احتراق الشاشة. */
    private void startPixelShift() {
        final View root = findViewById(android.R.id.content);
        final int step = Math.max(1, Math.round(3 * getResources().getDisplayMetrics().density));
        final int[][] offsets = {{0, 0}, {step, 0}, {step, step}, {0, step}, {-step, step}, {-step, 0}, {-step, -step}, {0, -step}};
        final int[] idx = {0};
        final Handler h = new Handler(android.os.Looper.getMainLooper());
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                int[] o = offsets[idx[0] % offsets.length];
                idx[0]++;
                if (root != null) {
                    root.animate().translationX(o[0]).translationY(o[1]).setDuration(1200).start();
                }
                h.postDelayed(this, 45000L);
            }
        }, 45000L);
    }

    @Override // android.app.Activity
    public final void onDestroy() {
        super.onDestroy();
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(ConnectivityManager.class);
        TvInputManager tvInputManager = (TvInputManager) getSystemService("tv_input");
        if (tvInputManager != null) {
            tvInputManager.unregisterCallback(this.inputCallback);
        }
        if (connectivityManager != null) {
            connectivityManager.unregisterNetworkCallback(this.networkCallback);
            connectivityManager.unregisterNetworkCallback(this.vpnCallback);
        }
    }

    @Override // android.app.Activity
    public final void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        this.wordTest = intent != null && intent.getBooleanExtra("test_word", false);
        applyWordCard();
        if (intent != null && intent.getBooleanExtra("test_alert", false)) {
            this.alertDemo = true;
            View view = this.alertCard;
            if (view != null) {
                view.setVisibility(0);
                renderAlerts(demoAlerts());
            }
        }
        if (intent != null && intent.getBooleanExtra("test_alarm", false)) {
            WordOfDay.scheduleTest(this);
        }
        if (intent == null || !intent.getBooleanExtra("test_adhan", false)) {
            return;
        }
        startActivity(new Intent(this, (Class<?>) AdhanActivity.class).putExtra("test", true).putExtra("style", -1).putExtra("prayer", "المغرب").putExtra("time", "٥:٣٧ م"));
    }

    @Override // android.app.Activity
    public final void onPause() {
        super.onPause();
        this.handler.removeCallbacks(this.minuteTick);
        this.infoHandler.removeCallbacks(this.tick);
        this.clockHandler.removeCallbacks(this.clockTick);
        this.sportsHandler.removeCallbacks(this.sportsTick);
    }

    @Override // android.app.Activity
    public final void onResume() {
        super.onResume();
        // رجوع من الخيارات: نعيد جلب المباريات فورًا حتى يظهر أثر فلاتر الدوريات/الأندية.
        if (this.sportsHandler != null && this.sportsTick != null) {
            this.sportsHandler.removeCallbacks(this.sportsTick);
            this.sportsHandler.post(this.sportsTick);
        }
        this.glassShown = false;
        this.glass.setAlpha(0.0f);
        this.heroShown = false;
        this.heroName.setAlpha(0.0f);
        this.ambient.setAlpha(0.0f);
        String str = lastFocusedKey;
        int i = lastFocused;
        AppAdapter appAdapter = this.adapter;
        Context context = appAdapter.ctx;
        PackageManager packageManager = context.getPackageManager();
        List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LEANBACK_LAUNCHER"), 0);
        ArrayList arrayList = new ArrayList();
        for (ResolveInfo resolveInfo : listQueryIntentActivities) {
            ActivityInfo activityInfo = resolveInfo.activityInfo;
            if (activityInfo != null) {
                String str2 = activityInfo.packageName;
                if (!str2.equals(context.getPackageName()) && !appAdapter.hidden.contains(str2)) {
                    Drawable drawableLoadBanner = resolveInfo.activityInfo.loadBanner(packageManager);
                    if (drawableLoadBanner == null) {
                        drawableLoadBanner = resolveInfo.activityInfo.applicationInfo.loadBanner(packageManager);
                    }
                    arrayList.add(new AppAdapter.Entry(String.valueOf(resolveInfo.loadLabel(packageManager)), new ComponentName(str2, resolveInfo.activityInfo.name), drawableLoadBanner, resolveInfo.loadIcon(packageManager)));
                }
            }
        }
        Collections.sort(arrayList, new AppAdapter$$ExternalSyntheticLambda2(appAdapter));
        if (context.getResources().getBoolean(R.bool.show_home_settings_shortcut) && packageManager.resolveActivity(new Intent("android.settings.HOME_SETTINGS"), 0) != null) {
            arrayList.add(new AppAdapter.Entry(context.getString(R.string.home_settings), new ComponentName(context, (Class<?>) HomeSettingsActivity.class), null, context.getDrawable(R.drawable.ic_home_settings)));
        }
        ArrayList arrayList2 = appAdapter.items;
        arrayList2.clear();
        arrayList2.addAll(arrayList);
        appAdapter.notifyDataSetChanged();
        this.grid.scheduleLayoutAnimation();
        updateGreeting();
        applyStyle();
        applyBackgroundForNow(true);
        this.handler.postDelayed(this.minuteTick, 60000L);
        FrameLayout frameLayout = this.gridWrap;
        if (frameLayout == null || frameLayout.getVisibility() != 0) {
            this.dockRow.post(new MainActivity$$ExternalSyntheticLambda1(this, 4));
        } else {
            this.grid.post(new PrayerDream$$ExternalSyntheticLambda8(this, str, i));
        }
        Handler handler = this.infoHandler;
        AnonymousClass1 anonymousClass1 = this.tick;
        handler.removeCallbacks(anonymousClass1);
        handler.post(anonymousClass1);
        Handler handler2 = this.clockHandler;
        AnonymousClass1 anonymousClass2 = this.clockTick;
        handler2.removeCallbacks(anonymousClass2);
        handler2.post(anonymousClass2);
        new Thread(new MainActivity$$ExternalSyntheticLambda1(this, 2)).start();
        Handler handler3 = this.sportsHandler;
        AnonymousClass1 anonymousClass3 = this.sportsTick;
        handler3.removeCallbacks(anonymousClass3);
        handler3.postDelayed(anonymousClass3, 800L);
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0072  */
    /* JADX WARN: Code duplicated, block: B:16:0x008f  */
    /* JADX WARN: Code duplicated, block: B:18:0x00a0  */
    /* JADX WARN: Code duplicated, block: B:20:0x00a4  */
    /* JADX WARN: Code duplicated, block: B:23:0x00b6  */
    /* JADX WARN: Code duplicated, block: B:25:0x00ba  */
    /* JADX WARN: Code duplicated, block: B:27:0x00dd  */
    /* JADX WARN: Code duplicated, block: B:29:0x00e3  */
    /* JADX WARN: Code duplicated, block: B:31:0x00e9  */
    /* JADX WARN: Code duplicated, block: B:34:0x0100  */
    /* JADX WARN: Code duplicated, block: B:36:0x0116  */
    /* JADX WARN: Code duplicated, block: B:39:0x0123  */
    /* JADX WARN: Code duplicated, block: B:41:0x012b  */
    /* JADX WARN: Code duplicated, block: B:42:0x0134  */
    /* JADX WARN: Code duplicated, block: B:46:0x0140  */
    /* JADX WARN: Code duplicated, block: B:49:0x014a  */
    /* JADX WARN: Code duplicated, block: B:51:0x0154  */
    /* JADX WARN: Code duplicated, block: B:54:0x0159  */
    /* JADX WARN: Code duplicated, block: B:57:0x015f  */
    /* JADX WARN: Code duplicated, block: B:59:0x0165  */
    /* JADX WARN: Code duplicated, block: B:62:0x019d  */
    /* JADX WARN: Code duplicated, block: B:64:0x01a0  */
    /* JADX WARN: Code duplicated, block: B:66:0x01d0  */
    /* JADX WARN: Code duplicated, block: B:71:0x01ee  */
    /* JADX WARN: Code duplicated, block: B:72:0x0211  */
    /* JADX WARN: Code duplicated, block: B:75:0x0237  */
    /* JADX WARN: Code duplicated, block: B:78:0x025d  */
    /* JADX WARN: Code duplicated, block: B:79:0x02af A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:80:0x02b1  */
    /* JADX WARN: Code duplicated, block: B:82:0x02da  */
    /* JADX WARN: Code duplicated, block: B:83:0x02fa  */
    /* JADX WARN: Code duplicated, block: B:84:0x0300  */
    /* JADX WARN: Code duplicated, block: B:89:0x01d2 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:91:? A[RETURN, SYNTHETIC] */
    public final void onTileFocused(View view, int i) {
        Rect rect;
        int i2;
        float f;
        float height;
        float fExactCenterX;
        float fExactCenterY;
        ViewGroup.LayoutParams layoutParams;
        int i3;
        char c;
        View view2;
        int top;
        AppAdapter appAdapter;
        String str = "";
        AppAdapter appAdapter2;
        int iHSVToColor;
        float height2;
        boolean z;
        ArrayList arrayList;
        AppAdapter.Entry entry;
        Drawable drawableMutate;
        int i4;
        Bitmap bitmapCreateBitmap;
        float[] fArr;
        long jRed;
        float f2;
        long jGreen;
        long jBlue;
        int i5;
        int pixel;
        float fMin;
        ArrayList arrayList2;
        SpringAnimation springAnimation;
        SpringAnimation springAnimation2;
        lastFocused = i;
        AppAdapter appAdapter3 = this.adapter;
        if (i >= 0) {
            ArrayList arrayList3 = appAdapter3.items;
            String strFlattenToShortString = i < arrayList3.size() ? ((AppAdapter.Entry) arrayList3.get(i)).component.flattenToShortString() : null;
            lastFocusedKey = strFlattenToShortString;
            i2 = 0;
            rect = new Rect(0, 0, view.getWidth(), view.getHeight());
            this.root.offsetDescendantRectToMyCoords(view, rect);
            f = this.density * 6.0f;
            float f3 = f * 2.0f;
            float width = (view.getWidth() * 1.1f) + f3;
            height = (view.getHeight() * 1.1f) + f3;
            fExactCenterX = rect.exactCenterX() - (width / 2.0f);
            fExactCenterY = rect.exactCenterY() - (height / 2.0f);
            layoutParams = this.glass.getLayoutParams();
            i3 = (int) width;
            if (layoutParams.width == i3 || layoutParams.height != ((int) height)) {
                layoutParams.width = i3;
                layoutParams.height = (int) height;
                this.glass.setLayoutParams(layoutParams);
                this.glass.setRadius((this.density * 16.0f * 1.1f) + f);
            }
            c = 1;
            if (this.glassShown) {
                this.springX.animateToFinalPosition(fExactCenterX);
                this.springY.animateToFinalPosition(fExactCenterY - this.glassScrollShift);
            } else {
                this.springX.cancel();
                this.springY.cancel();
                this.glass.setTranslationX(fExactCenterX);
                this.glass.setTranslationY(fExactCenterY);
                this.glass.animate().alpha(1.0f).setDuration(180L).start();
                this.glassShown = true;
            }
            view2 = (View) view.getParent();
            if (i < COLUMNS) {
                hideHero();
                int i6 = (int) f;
                this.grid.requestChildRectangleOnScreen(view2, new Rect(0, (-i6) * 2, view2.getWidth(), view2.getHeight() + i6), false);
                return;
            }
            top = (view2.getTop() - ((int) (this.density * 6.0f))) - this.grid.getPaddingTop();
            if (Math.abs(top) > 1) {
                this.grid.smoothScrollBy(0, top);
            }
            float f4 = rect.top - top;
            appAdapter = this.adapter;
            if (i >= 0) {
                arrayList2 = appAdapter.items;
                if (i < arrayList2.size()) {
                    str = ((AppAdapter.Entry) arrayList2.get(i)).label;
                }
                appAdapter2 = this.adapter;
                iHSVToColor = -12303292;
                if (i >= 0) {
                    arrayList = appAdapter2.items;
                    if (i < arrayList.size()) {
                        entry = (AppAdapter.Entry) arrayList.get(i);
                        if (entry.ambient == 0) {
                            drawableMutate = entry.banner;
                            if (drawableMutate == null) {
                                drawableMutate = entry.icon;
                            }
                            if (drawableMutate != null) {
                                if (drawableMutate.getConstantState() != null) {
                                    drawableMutate = drawableMutate.getConstantState().newDrawable().mutate();
                                }
                                Rect rect2 = new Rect(drawableMutate.getBounds());
                                i4 = 12;
                                bitmapCreateBitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888);
                                Canvas canvas = new Canvas(bitmapCreateBitmap);
                                drawableMutate.setBounds(0, 0, 12, 12);
                                drawableMutate.draw(canvas);
                                drawableMutate.setBounds(rect2);
                                fArr = new float[3];
                                jRed = 0;
                                f2 = -1.0f;
                                jGreen = 0;
                                jBlue = 0;
                                while (i2 < i4) {
                                    i5 = 0;
                                    while (i5 < i4) {
                                        pixel = bitmapCreateBitmap.getPixel(i5, i2);
                                        jRed += (long) Color.red(pixel);
                                        jGreen += (long) Color.green(pixel);
                                        jBlue += (long) Color.blue(pixel);
                                        Color.colorToHSV(pixel, fArr);
                                        fMin = Math.min(1.0f, 1.4f * fArr[2]) * fArr[c];
                                        if (fMin > f2) {
                                            f2 = fMin;
                                            iHSVToColor = pixel;
                                        }
                                        i5++;
                                        c = 1;
                                        i4 = 12;
                                    }
                                    i2++;
                                    c = 1;
                                    i4 = 12;
                                }
                                bitmapCreateBitmap.recycle();
                                if (f2 < 0.25f) {
                                    long j = 144;
                                    Color.colorToHSV(Color.rgb((int) (jRed / j), (int) (jGreen / j), (int) (jBlue / j)), fArr);
                                    fArr[2] = Math.max(fArr[2], 0.55f);
                                    iHSVToColor = Color.HSVToColor(fArr);
                                } else {
                                    Color.colorToHSV(iHSVToColor, fArr);
                                    fArr[1] = Math.min(1.0f, fArr[1] * 1.1f);
                                    fArr[2] = Math.max(0.5f, fArr[2]);
                                    iHSVToColor = Color.HSVToColor(fArr);
                                }
                            }
                            entry.ambient = iHSVToColor;
                        }
                        iHSVToColor = entry.ambient;
                    }
                } else {
                    appAdapter2.getClass();
                }
                float f5 = this.density;
                height2 = ((f4 - (14.0f * f5)) - (f5 * 26.0f)) - this.heroName.getHeight();
                z = !str.contentEquals(this.heroName.getText());
                if (!this.heroShown) {
                    if (z) {
                        this.heroName.setY(height2);
                        return;
                    }
                    this.heroName.animate().alpha(0.0f).translationX(this.density * (-12.0f)).setDuration(120L).withEndAction(new MainActivity$$ExternalSyntheticLambda5(this, str, height2)).start();
                    if (iHSVToColor != this.ambientColor) {
                        this.ambient.animate().alpha(0.35f).setDuration(200L).withEndAction(new MainActivity$$ExternalSyntheticLambda6(this, iHSVToColor)).start();
                        return;
                    }
                    return;
                }
                this.heroName.setText(str);
                this.heroName.setY(height2);
                this.heroName.setTranslationX(0.0f);
                this.heroName.animate().alpha(1.0f).setDuration(260L).start();
                this.ambientColor = iHSVToColor;
                int i7 = 16777215 & iHSVToColor;
                this.ambientGlow.setColors(new int[]{1543503872 | i7, 637534208 | i7, i7});
                this.ambient.animate().alpha(1.0f).setDuration(600L).start();
                this.heroShown = true;
            }
            appAdapter.getClass();
            str = "";
            appAdapter2 = this.adapter;
            iHSVToColor = -12303292;
            if (i >= 0) {
                arrayList = appAdapter2.items;
                if (i < arrayList.size()) {
                    entry = (AppAdapter.Entry) arrayList.get(i);
                    if (entry.ambient == 0) {
                        drawableMutate = entry.banner;
                        if (drawableMutate == null) {
                            drawableMutate = entry.icon;
                        }
                        if (drawableMutate != null) {
                            if (drawableMutate.getConstantState() != null) {
                                drawableMutate = drawableMutate.getConstantState().newDrawable().mutate();
                            }
                            Rect rect3 = new Rect(drawableMutate.getBounds());
                            i4 = 12;
                            bitmapCreateBitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888);
                            Canvas canvas2 = new Canvas(bitmapCreateBitmap);
                            drawableMutate.setBounds(0, 0, 12, 12);
                            drawableMutate.draw(canvas2);
                            drawableMutate.setBounds(rect3);
                            fArr = new float[3];
                            jRed = 0;
                            f2 = -1.0f;
                            jGreen = 0;
                            jBlue = 0;
                            while (i2 < i4) {
                                i5 = 0;
                                while (i5 < i4) {
                                    pixel = bitmapCreateBitmap.getPixel(i5, i2);
                                    jRed += (long) Color.red(pixel);
                                    jGreen += (long) Color.green(pixel);
                                    jBlue += (long) Color.blue(pixel);
                                    Color.colorToHSV(pixel, fArr);
                                    fMin = Math.min(1.0f, 1.4f * fArr[2]) * fArr[c];
                                    if (fMin > f2) {
                                        f2 = fMin;
                                        iHSVToColor = pixel;
                                    }
                                    i5++;
                                    c = 1;
                                    i4 = 12;
                                }
                                i2++;
                                c = 1;
                                i4 = 12;
                            }
                            bitmapCreateBitmap.recycle();
                            if (f2 < 0.25f) {
                                long j2 = 144;
                                Color.colorToHSV(Color.rgb((int) (jRed / j2), (int) (jGreen / j2), (int) (jBlue / j2)), fArr);
                                fArr[2] = Math.max(fArr[2], 0.55f);
                                iHSVToColor = Color.HSVToColor(fArr);
                            } else {
                                Color.colorToHSV(iHSVToColor, fArr);
                                fArr[1] = Math.min(1.0f, fArr[1] * 1.1f);
                                fArr[2] = Math.max(0.5f, fArr[2]);
                                iHSVToColor = Color.HSVToColor(fArr);
                            }
                        }
                        entry.ambient = iHSVToColor;
                    }
                    iHSVToColor = entry.ambient;
                }
            } else {
                appAdapter2.getClass();
            }
            float f6 = this.density;
            height2 = ((f4 - (14.0f * f6)) - (f6 * 26.0f)) - this.heroName.getHeight();
            z = !str.contentEquals(this.heroName.getText());
            if (!this.heroShown) {
                if (z) {
                    this.heroName.setY(height2);
                    return;
                }
                this.heroName.animate().alpha(0.0f).translationX(this.density * (-12.0f)).setDuration(120L).withEndAction(new MainActivity$$ExternalSyntheticLambda5(this, str, height2)).start();
                if (iHSVToColor != this.ambientColor) {
                    this.ambient.animate().alpha(0.35f).setDuration(200L).withEndAction(new MainActivity$$ExternalSyntheticLambda6(this, iHSVToColor)).start();
                    return;
                }
                return;
            }
            this.heroName.setText(str);
            this.heroName.setY(height2);
            this.heroName.setTranslationX(0.0f);
            this.heroName.animate().alpha(1.0f).setDuration(260L).start();
            this.ambientColor = iHSVToColor;
            int i8 = 16777215 & iHSVToColor;
            this.ambientGlow.setColors(new int[]{1543503872 | i8, 637534208 | i8, i8});
            this.ambient.animate().alpha(1.0f).setDuration(600L).start();
            this.heroShown = true;
        }
        appAdapter3.getClass();
        lastFocusedKey = (i >= 0 && i < appAdapter3.items.size()) ? ((AppAdapter.Entry) appAdapter3.items.get(i)).component.flattenToShortString() : null;
        i2 = 0;
        rect = new Rect(0, 0, view.getWidth(), view.getHeight());
        this.root.offsetDescendantRectToMyCoords(view, rect);
        f = this.density * 6.0f;
        float f7 = f * 2.0f;
        float width2 = (view.getWidth() * 1.1f) + f7;
        height = (view.getHeight() * 1.1f) + f7;
        fExactCenterX = rect.exactCenterX() - (width2 / 2.0f);
        fExactCenterY = rect.exactCenterY() - (height / 2.0f);
        layoutParams = this.glass.getLayoutParams();
        i3 = (int) width2;
        if (layoutParams.width == i3) {
            layoutParams.width = i3;
            layoutParams.height = (int) height;
            this.glass.setLayoutParams(layoutParams);
            this.glass.setRadius((this.density * 16.0f * 1.1f) + f);
        } else {
            layoutParams.width = i3;
            layoutParams.height = (int) height;
            this.glass.setLayoutParams(layoutParams);
            this.glass.setRadius((this.density * 16.0f * 1.1f) + f);
        }
        c = 1;
        if (this.glassShown) {
            this.springX.cancel();
            this.springY.cancel();
            this.glass.setTranslationX(fExactCenterX);
            this.glass.setTranslationY(fExactCenterY);
            this.glass.animate().alpha(1.0f).setDuration(180L).start();
            this.glassShown = true;
        } else {
            this.springX.animateToFinalPosition(fExactCenterX);
            this.springY.animateToFinalPosition(fExactCenterY - this.glassScrollShift);
        }
        view2 = (View) view.getParent();
        if (i < COLUMNS) {
            hideHero();
            int i9 = (int) f;
            this.grid.requestChildRectangleOnScreen(view2, new Rect(0, (-i9) * 2, view2.getWidth(), view2.getHeight() + i9), false);
            return;
        }
        top = (view2.getTop() - ((int) (this.density * 6.0f))) - this.grid.getPaddingTop();
        if (Math.abs(top) > 1) {
            this.grid.smoothScrollBy(0, top);
        }
        float f8 = rect.top - top;
        appAdapter = this.adapter;
        if (i >= 0) {
            arrayList2 = appAdapter.items;
            if (i < arrayList2.size()) {
                str = ((AppAdapter.Entry) arrayList2.get(i)).label;
            }
            appAdapter2 = this.adapter;
            iHSVToColor = -12303292;
            if (i >= 0) {
                arrayList = appAdapter2.items;
                if (i < arrayList.size()) {
                    entry = (AppAdapter.Entry) arrayList.get(i);
                    if (entry.ambient == 0) {
                        drawableMutate = entry.banner;
                        if (drawableMutate == null) {
                            drawableMutate = entry.icon;
                        }
                        if (drawableMutate != null) {
                            if (drawableMutate.getConstantState() != null) {
                                drawableMutate = drawableMutate.getConstantState().newDrawable().mutate();
                            }
                            Rect rect4 = new Rect(drawableMutate.getBounds());
                            i4 = 12;
                            bitmapCreateBitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888);
                            Canvas canvas3 = new Canvas(bitmapCreateBitmap);
                            drawableMutate.setBounds(0, 0, 12, 12);
                            drawableMutate.draw(canvas3);
                            drawableMutate.setBounds(rect4);
                            fArr = new float[3];
                            jRed = 0;
                            f2 = -1.0f;
                            jGreen = 0;
                            jBlue = 0;
                            while (i2 < i4) {
                                i5 = 0;
                                while (i5 < i4) {
                                    pixel = bitmapCreateBitmap.getPixel(i5, i2);
                                    jRed += (long) Color.red(pixel);
                                    jGreen += (long) Color.green(pixel);
                                    jBlue += (long) Color.blue(pixel);
                                    Color.colorToHSV(pixel, fArr);
                                    fMin = Math.min(1.0f, 1.4f * fArr[2]) * fArr[c];
                                    if (fMin > f2) {
                                        f2 = fMin;
                                        iHSVToColor = pixel;
                                    }
                                    i5++;
                                    c = 1;
                                    i4 = 12;
                                }
                                i2++;
                                c = 1;
                                i4 = 12;
                            }
                            bitmapCreateBitmap.recycle();
                            if (f2 < 0.25f) {
                                long j3 = 144;
                                Color.colorToHSV(Color.rgb((int) (jRed / j3), (int) (jGreen / j3), (int) (jBlue / j3)), fArr);
                                fArr[2] = Math.max(fArr[2], 0.55f);
                                iHSVToColor = Color.HSVToColor(fArr);
                            } else {
                                Color.colorToHSV(iHSVToColor, fArr);
                                fArr[1] = Math.min(1.0f, fArr[1] * 1.1f);
                                fArr[2] = Math.max(0.5f, fArr[2]);
                                iHSVToColor = Color.HSVToColor(fArr);
                            }
                        }
                        entry.ambient = iHSVToColor;
                    }
                    iHSVToColor = entry.ambient;
                }
            } else {
                appAdapter2.getClass();
            }
            float f9 = this.density;
            height2 = ((f8 - (14.0f * f9)) - (f9 * 26.0f)) - this.heroName.getHeight();
            z = !str.contentEquals(this.heroName.getText());
            if (!this.heroShown) {
                if (z) {
                    this.heroName.setY(height2);
                    return;
                }
                this.heroName.animate().alpha(0.0f).translationX(this.density * (-12.0f)).setDuration(120L).withEndAction(new MainActivity$$ExternalSyntheticLambda5(this, str, height2)).start();
                if (iHSVToColor != this.ambientColor) {
                    this.ambient.animate().alpha(0.35f).setDuration(200L).withEndAction(new MainActivity$$ExternalSyntheticLambda6(this, iHSVToColor)).start();
                    return;
                }
                return;
            }
            this.heroName.setText(str);
            this.heroName.setY(height2);
            this.heroName.setTranslationX(0.0f);
            this.heroName.animate().alpha(1.0f).setDuration(260L).start();
            this.ambientColor = iHSVToColor;
            int i10 = 16777215 & iHSVToColor;
            this.ambientGlow.setColors(new int[]{1543503872 | i10, 637534208 | i10, i10});
            this.ambient.animate().alpha(1.0f).setDuration(600L).start();
            this.heroShown = true;
        }
        appAdapter.getClass();
        str = "";
        appAdapter2 = this.adapter;
        iHSVToColor = -12303292;
        if (i >= 0) {
            arrayList = appAdapter2.items;
            if (i < arrayList.size()) {
                entry = (AppAdapter.Entry) arrayList.get(i);
                if (entry.ambient == 0) {
                    drawableMutate = entry.banner;
                    if (drawableMutate == null) {
                        drawableMutate = entry.icon;
                    }
                    if (drawableMutate != null) {
                        if (drawableMutate.getConstantState() != null) {
                            drawableMutate = drawableMutate.getConstantState().newDrawable().mutate();
                        }
                        Rect rect5 = new Rect(drawableMutate.getBounds());
                        i4 = 12;
                        bitmapCreateBitmap = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888);
                        Canvas canvas4 = new Canvas(bitmapCreateBitmap);
                        drawableMutate.setBounds(0, 0, 12, 12);
                        drawableMutate.draw(canvas4);
                        drawableMutate.setBounds(rect5);
                        fArr = new float[3];
                        jRed = 0;
                        f2 = -1.0f;
                        jGreen = 0;
                        jBlue = 0;
                        while (i2 < i4) {
                            i5 = 0;
                            while (i5 < i4) {
                                pixel = bitmapCreateBitmap.getPixel(i5, i2);
                                jRed += (long) Color.red(pixel);
                                jGreen += (long) Color.green(pixel);
                                jBlue += (long) Color.blue(pixel);
                                Color.colorToHSV(pixel, fArr);
                                fMin = Math.min(1.0f, 1.4f * fArr[2]) * fArr[c];
                                if (fMin > f2) {
                                    f2 = fMin;
                                    iHSVToColor = pixel;
                                }
                                i5++;
                                c = 1;
                                i4 = 12;
                            }
                            i2++;
                            c = 1;
                            i4 = 12;
                        }
                        bitmapCreateBitmap.recycle();
                        if (f2 < 0.25f) {
                            long j4 = 144;
                            Color.colorToHSV(Color.rgb((int) (jRed / j4), (int) (jGreen / j4), (int) (jBlue / j4)), fArr);
                            fArr[2] = Math.max(fArr[2], 0.55f);
                            iHSVToColor = Color.HSVToColor(fArr);
                        } else {
                            Color.colorToHSV(iHSVToColor, fArr);
                            fArr[1] = Math.min(1.0f, fArr[1] * 1.1f);
                            fArr[2] = Math.max(0.5f, fArr[2]);
                            iHSVToColor = Color.HSVToColor(fArr);
                        }
                    }
                    entry.ambient = iHSVToColor;
                }
                iHSVToColor = entry.ambient;
            }
        } else {
            appAdapter2.getClass();
        }
        float f10 = this.density;
        height2 = ((f8 - (14.0f * f10)) - (f10 * 26.0f)) - this.heroName.getHeight();
        z = !str.contentEquals(this.heroName.getText());
        if (!this.heroShown) {
            if (z) {
                this.heroName.setY(height2);
                return;
            }
            this.heroName.animate().alpha(0.0f).translationX(this.density * (-12.0f)).setDuration(120L).withEndAction(new MainActivity$$ExternalSyntheticLambda5(this, str, height2)).start();
            if (iHSVToColor != this.ambientColor) {
                this.ambient.animate().alpha(0.35f).setDuration(200L).withEndAction(new MainActivity$$ExternalSyntheticLambda6(this, iHSVToColor)).start();
                return;
            }
            return;
        }
        this.heroName.setText(str);
        this.heroName.setY(height2);
        this.heroName.setTranslationX(0.0f);
        this.heroName.animate().alpha(1.0f).setDuration(260L).start();
        this.ambientColor = iHSVToColor;
        int i11 = 16777215 & iHSVToColor;
        this.ambientGlow.setColors(new int[]{1543503872 | i11, 637534208 | i11, i11});
        this.ambient.animate().alpha(1.0f).setDuration(600L).start();
        this.heroShown = true;
    }

    public final void refreshWordTexts() {
        if (this.wordVerse == null) {
            return;
        }
        this.wordVerse.setText(WordOfDay.verse(this));
        this.wordRef.setText(getSharedPreferences("home_info", 0).getString("word_ref", ""));
        TextView textView = this.wordTafsir;
        SharedPreferences sharedPreferences = getSharedPreferences("home_info", 0);
        String string = sharedPreferences.getString("word_t1", "");
        String string2 = sharedPreferences.getString("word_t2", "");
        if (string.isEmpty()) {
            string = string2;
        } else if (!string2.isEmpty()) {
            string = string + "\n" + string2;
        }
        textView.setText(string);
        this.wordHadith.setText(getSharedPreferences("home_info", 0).getString("word_hadith_text", ""));
        this.wordHadithRef.setText(getSharedPreferences("home_info", 0).getString("word_hadith_ref", ""));
    }

    public final void renderAlerts(ArrayList arrayList) {
        int i;
        char c;
        String strTrim;
        int i2;
        int i3;
        View view = this.alertCard;
        if (view == null) {
            return;
        }
        LinearLayout linearLayout = (LinearLayout) view;
        linearLayout.removeAllViews();
        if (arrayList.isEmpty()) {
            linearLayout.setVisibility(8);
            return;
        }
        float f = getResources().getDisplayMetrics().density;
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getAssets(), "fonts/tajawal.ttf");
        int iMin = Math.min(arrayList.size(), 3);
        int i4 = 0;
        int i5 = 0;
        while (i5 < iMin) {
            String[] strArr = (String[]) arrayList.get(i5);
            String str = strArr.length > 4 ? strArr[4] : "orange";
            boolean zContains = str.contains("red");
            boolean zContains2 = str.contains("yellow");
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(i4);
            linearLayout2.setGravity(16);
            if (zContains) {
                i = R.drawable.alert_chip_bg_red;
            } else {
                i = zContains2 ? R.drawable.alert_chip_bg_yellow : R.drawable.alert_chip_bg;
            }
            linearLayout2.setBackgroundResource(i);
            int i6 = (int) (3.0f * f);
            linearLayout2.setPadding((int) (10.0f * f), i6, i6, i6);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            if (i5 > 0) {
                layoutParams.topMargin = (int) (5.0f * f);
            }
            linearLayout2.setLayoutParams(layoutParams);
            TextView textView = new TextView(this);
            textView.setText("⚠ " + strArr[i4]);
            textView.setTextColor(-3616);
            textView.setTextSize(12.0f);
            textView.setTypeface(typefaceCreateFromAsset);
            linearLayout2.addView(textView);
            TextView textView2 = new TextView(this);
            StringBuilder sb = new StringBuilder();
            String str2 = strArr[1];
            if (str2 == null) {
                strTrim = "";
                c = 2;
            } else {
                String strTrim2 = str2.replace("الإنذار", "").replace("إنذار", "").replace("تنبيه", "").trim();
                if (strTrim2.startsWith("ال")) {
                    c = 2;
                    strTrim2 = strTrim2.substring(2);
                } else {
                    c = 2;
                }
                strTrim = strTrim2.trim();
            }
            sb.append(strTrim);
            sb.append(" · ");
            sb.append(strArr[c]);
            textView2.setText(sb.toString());
            if (zContains2) {
                i2 = -12965376;
            } else {
                i2 = zContains ? -1 : -12972794;
            }
            textView2.setTextColor(i2);
            textView2.setTextSize(9.0f);
            if (zContains) {
                i3 = R.drawable.alert_chip_badge_red;
            } else {
                i3 = zContains2 ? R.drawable.alert_chip_badge_yellow : R.drawable.alert_chip_badge;
            }
            textView2.setBackgroundResource(i3);
            int i7 = (int) (8.0f * f);
            int i8 = (int) (2.0f * f);
            textView2.setPadding(i7, i8, i7, i8);
            textView2.setTypeface(typefaceCreateFromAsset);
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams2.setMarginStart((int) (6.0f * f));
            textView2.setLayoutParams(layoutParams2);
            linearLayout2.addView(textView2);
            linearLayout.addView(linearLayout2);
            i5++;
            i4 = 0;
        }
        linearLayout.setVisibility(i4);
    }

    public final TextView separator() {
        TextView textView = new TextView(this);
        textView.setText("✦");
        textView.setTextSize(2, 11.0f);
        textView.setTextColor(-1277578390);
        textView.setPadding(dp(3), 0, dp(3), 0);
        textView.setFocusable(false);
        return textView;
    }

    public final void updateCountdown() {
        String str;
        String str2;
        long jCurrentTimeMillis = System.currentTimeMillis();
        long[] jArr = this.prayerAt;
        if (jArr[0] <= 0) {
            this.wCd.setText("");
            return;
        }
        int i = -1;
        long j = Long.MAX_VALUE;
        for (int i2 = 0; i2 < 5; i2++) {
            long j2 = jArr[i2];
            if (j2 > jCurrentTimeMillis && j2 < j) {
                i = i2;
                j = j2;
            }
        }
        String[] strArr = this.PRAYER_NAMES;
        if (i >= 0) {
            str = strArr[i];
        } else {
            String str3 = strArr[0];
            j = jArr[0] + 86400000;
            str = str3;
        }
        long jMax = Math.max(0L, j - jCurrentTimeMillis);
        long j3 = jMax / 3600000;
        long j4 = (jMax % 3600000) / 60000;
        if (j3 <= 0) {
            str2 = str + " بعد " + ar((int) Math.max(1L, j4)) + " دقيقة";
        } else if (j3 == 1) {
            str2 = str + " بعد ساعة و" + ar((int) j4) + " دقيقة";
        } else if (j3 == 2) {
            str2 = str + " بعد ساعتين و" + ar((int) j4) + " دقيقة";
        } else {
            str2 = str + " بعد " + ar((int) j3) + " ساعات و" + ar((int) j4) + " دقيقة";
        }
        this.wCd.setText(str2);
    }

    public final void updateGreeting() {
        String str;
        int i = Calendar.getInstance().get(11);
        int i2 = R.string.good_night;
        if (i >= 5) {
            if (i < 12) {
                i2 = R.string.good_morning;
            } else if (i < 17) {
                i2 = R.string.good_afternoon;
            } else if (i < 22) {
                i2 = R.string.good_evening;
            }
        }
        this.greeting.setText(i2);
        Calendar calendar = Calendar.getInstance();
        Locale locale = new Locale("ar", "EG");
        this.dayName.setText(new SimpleDateFormat("EEEE", locale).format(calendar.getTime()));
        TextView textView = this.shamsiDate;
        try {
            HijrahDate hijrahDateNow = HijrahDate.now(ZoneId.of("Asia/Riyadh"));
            str = ar(hijrahDateNow.get(ChronoField.DAY_OF_MONTH)) + " " + HIJRI_MONTHS[hijrahDateNow.get(ChronoField.MONTH_OF_YEAR) - 1] + " " + ar(hijrahDateNow.get(ChronoField.YEAR)) + " هـ";
        } catch (Exception unused) {
            str = "";
        }
        textView.setText(str);
        this.dateView.setText(arabizeDigits(new SimpleDateFormat("d MMMM yyyy", locale).format(calendar.getTime())) + " مـ");
    }
}
