package com.gathin.tvhome;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Typeface;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public abstract class WordOfDay {
    public static final String[] HADITHS = {"«إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى»", "«المسلم من سلم المسلمون من لسانه ويده، والمهاجر من هجر ما نهى الله عنه»", "«لا يؤمن أحدكم حتى يحب لأخيه ما يحب لنفسه»", "«من كان يؤمن بالله واليوم الآخر فليقل خيرًا أو ليصمت»", "«الكلمة الطيبة صدقة»", "«اتقوا النار ولو بشق تمرة»", "«الطهور شطر الإيمان»", "«خيركم من تعلم القرآن وعلمه»", "«من قرأ حرفًا من كتاب الله فله به حسنة»", "«اقرؤوا القرآن فإنه يأتي يوم القيامة شفيعًا لأصحابه»", "«الراحمون يرحمهم الرحمن»", "«من لا يرحم لا يُرحم»", "«تبسّمك في وجه أخيك صدقة»", "«أحب الأعمال إلى الله أدومها وإن قلّ»", "«من سلك طريقًا يلتمس فيه علمًا سهّل الله له طريقًا إلى الجنة»", "«الدال على الخير كفاعله»", "«من حسن إسلام المرء تركه ما لا يعنيه»", "«المرء مع من أحب»"};
    public static final String[] HADITH_REFS = {"صحيح البخاري · ١", "صحيح البخاري · ١٠", "صحيح البخاري · ١٣", "صحيح البخاري · ٦٠١٨", "صحيح البخاري · ٢٩٨٩", "صحيح البخاري · ١٤١٧", "صحيح البخاري · ٣٤", "صحيح البخاري · ٥٠٢٧", "صحيح البخاري · ٤٩٣٧", "صحيح البخاري · ٥٠٢٧", "صحيح البخاري · ٦٠٠٩", "صحيح البخاري · ٥٩٩٧", "صحيح البخاري · ٥٨٦٥", "صحيح البخاري · ٦٤٦٤", "صحيح البخاري · ٨٠", "صحيح البخاري · ٦٤٧١", "صحيح البخاري · ٦١٢٦", "صحيح البخاري · ٦١٦٨"};
    public static final String[] NAMES = {"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
    public static final String[] FONTS = {"tajawal", "aref", "amiri", "cairo", "tajawal", "almarai", "changa", "elmessiri", "lemonada", "markazi", "mada", "notokufi", "notonaskh", "reemkufi", "scheherazade"};
    public static final String[] FONT_NAMES = {"ثمانية", "عارف رقعة", "أميري", "القاهرة", "تجوال", "المراعي", "تشانغا", "المصري", "ليموندا", "مركزي", "مدى", "كوفي نوتو", "نسخ نوتو", "ريم كوفي", "شهرزاد"};
    public static final float[] SCALES = {0.7f, 0.78f, 0.86f, 0.94f, 1.0f, 1.06f, 1.12f, 1.18f, 1.25f, 1.32f};
    public static final String[] SIZE_NAMES = {"١", "٢", "٣", "٤", "٥", "٦", "٧", "٨", "٩", "١٠"};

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

    public static String fetch(String str) {
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
            httpURLConnection.setConnectTimeout(12000);
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setRequestProperty("User-Agent", "personal-tv/1.0");
            InputStream inputStream = httpURLConnection.getInputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[8192];
            while (true) {
                int i = inputStream.read(bArr);
                if (i <= 0) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, i);
            }
            inputStream.close();
            httpURLConnection.disconnect();
            JSONObject jSONObjectOptJSONObject = new JSONObject(new String(byteArrayOutputStream.toByteArray(), "UTF-8")).optJSONObject("data");
            return jSONObjectOptJSONObject == null ? "" : jSONObjectOptJSONObject.optString("text", "");
        } catch (Exception unused) {
            return "";
        }
    }

    public static int font(Context context) {
        int i = prefs(context).getInt("font", 0);
        if (i < 0) {
            return 0;
        }
        return Math.min(i, 14);
    }

    public static String[] homeApps(Context context) {
        String string = prefs(context).getString("apps", null);
        if (string == null) {
            return context.getResources().getStringArray(R.array.dock_apps);
        }
        return string.trim().isEmpty() ? new String[0] : string.split(",");
    }

    public static boolean inWindow(Context context, long fajr) {
        SharedPreferences ui = context.getSharedPreferences("home_ui", 0);
        if (!ui.getBoolean("word_on", true)) {
            return false;
        }
        Calendar now = Calendar.getInstance();
        int day = now.get(Calendar.DAY_OF_WEEK);
        boolean workdaysOnly = ui.getInt("word_days", 0) == 0;
        if (workdaysOnly && (day == Calendar.FRIDAY || day == Calendar.SATURDAY)) {
            return false;
        }
        Calendar start = Calendar.getInstance();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        long today = start.getTimeInMillis();
        long end = today + ui.getInt("word_end", 8) * 3600000L;
        long begin = fajr > 0 ? fajr : today + 4 * 3600000L;
        long t = System.currentTimeMillis();
        return t >= begin && t < end;
    }

    public static int iqamaDelayMinutes(int i) {
        if (i < 0 || i >= 6 || i == 1) {
            return 0;
        }
        if (i == 0) {
            return 25;
        }
        return i == 4 ? 10 : 20;
    }

    public static int nextPrayerIndex(long[] jArr, long j) {
        int i = -1;
        if (jArr == null) {
            return -1;
        }
        long j2 = Long.MAX_VALUE;
        for (int i2 = 0; i2 < jArr.length && i2 < 6; i2++) {
            long j3 = jArr[i2];
            if (i2 != 1 && j3 > 0 && j3 != Long.MAX_VALUE) {
                if (j3 <= j) {
                    j3 += (((j - j3) / 86400000) + 1) * 86400000;
                }
                if (j3 < j2) {
                    i = i2;
                    j2 = j3;
                }
            }
        }
        return i;
    }

    public static PendingIntent pending(Context context, int i, String str, String str2) {
        return PendingIntent.getBroadcast(context, i + 100, new Intent(context, (Class<?>) AdhanAlarmReceiver.class).setAction("com.gathin.tvhome.ADHAN_ALARM").putExtra("index", i).putExtra("name", str).putExtra("time", str2), 201326592);
    }

    public static int pendingIqamaIndex(long[] jArr, long j) {
        int i = -1;
        if (jArr == null) {
            return -1;
        }
        long j2 = Long.MIN_VALUE;
        for (int i2 = 0; i2 < jArr.length && i2 < 6; i2++) {
            int iIqamaDelayMinutes = iqamaDelayMinutes(i2);
            long j3 = jArr[i2];
            if (iIqamaDelayMinutes != 0 && j3 > 0 && j3 != Long.MAX_VALUE) {
                long j4 = (((long) iIqamaDelayMinutes) * 60000) + j3;
                if (j >= j3 && j < j4 && j3 > j2) {
                    i = i2;
                    j2 = j3;
                }
            }
        }
        return i;
    }

    public static int prayerAudioEventIndex(long[] jArr, long j) {
        int i = -1;
        if (jArr != null && j > 0) {
            long j2 = Long.MIN_VALUE;
            for (int i2 = 0; i2 < jArr.length && i2 < 6; i2++) {
                long j3 = jArr[i2];
                if (i2 != 1 && j3 > 0 && j3 != Long.MAX_VALUE && j >= j3 && j - j3 < 30000 && j3 > j2) {
                    i = i2;
                    j2 = j3;
                }
            }
        }
        return i;
    }

    public static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("home_ui", 0);
    }

    public static synchronized void refresh(Context context, long j, boolean z) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("home_info", 0);
        String str = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        if (str.equals(sharedPreferences.getString("word_day", ""))) {
            return;
        }
        if (z || inWindow(context, j)) {
            int i = 1;
            int count = Math.min(2, Math.max(1, context.getSharedPreferences("home_ui", 0).getInt("word_count", 2)));
            int iMax = Math.max(1, Math.min(285, sharedPreferences.getInt("word_next", 1)));
            String strFetch = fetch("https://api.alquran.cloud/v1/ayah/2:" + iMax + "/quran-uthmani");
            StringBuilder sb = new StringBuilder("https://api.alquran.cloud/v1/ayah/2:");
            int i2 = Math.min(286, iMax + 1);
            sb.append(i2);
            sb.append("/quran-uthmani");
            String strFetch2 = count > 1 ? fetch(sb.toString()) : "";
            String strFetch3 = fetch("https://api.alquran.cloud/v1/ayah/2:" + iMax + "/ar.muyassar");
            String strFetch4 = count > 1 ? fetch("https://api.alquran.cloud/v1/ayah/2:" + i2 + "/ar.muyassar") : "";
            if (!strFetch.isEmpty() && (count == 1 || !strFetch2.isEmpty())) {
                int i3 = sharedPreferences.getInt("word_hadith", 0);
                String[] strArr = HADITHS;
                int i4 = i3 % 18;
                SharedPreferences.Editor editorPutInt = sharedPreferences.edit().putString("word_day", str).putString("word_v1", strFetch).putString("word_v2", strFetch2).putString("word_t1", strFetch3).putString("word_t2", strFetch4).putString("word_ref", count > 1 ? "سورة البقرة · " + ar(iMax) + "–" + ar(i2) : "سورة البقرة · " + ar(iMax)).putString("word_hadith_text", strArr[i4]).putString("word_hadith_ref", HADITH_REFS[i4]).putInt("word_hadith", i4 + 1);
                int i5 = iMax + count;
                if (i5 <= 285) {
                    i = i5;
                }
                editorPutInt.putInt("word_next", i).apply();
                Log.i("WORD", "prepared " + iMax + "-" + i2);
            }
        }
    }

    public static void schedule(Context context) {
        if (!context.getSharedPreferences("home_ui", 0).getBoolean("adhan_on", true)) {
            return;
        }
        AlarmManager alarmManager = (AlarmManager) context.getSystemService("alarm");
        if (alarmManager == null) {
            return;
        }
        SharedPreferences sharedPreferences = context.getSharedPreferences("home_info", 0);
        if (new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date()).equals(sharedPreferences.getString("prayer_day", ""))) {
            for (int i = 0; i < 5; i++) {
                long j = sharedPreferences.getLong("prayer_at_" + i, 0L);
                PendingIntent pendingIntentPending = pending(context, i, sharedPreferences.getString("prayer_name_" + i, NAMES[i]), sharedPreferences.getString("prayer_txt_" + i, ""));
                alarmManager.cancel(pendingIntentPending);
                if (j > System.currentTimeMillis() + 5000) {
                    try {
                        alarmManager.setAlarmClock(new AlarmManager.AlarmClockInfo(j, pendingIntentPending), pendingIntentPending);
                    } catch (SecurityException unused) {
                        alarmManager.setAndAllowWhileIdle(0, j, pendingIntentPending);
                    }
                }
            }
        }
    }

    public static void scheduleTest(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService("alarm");
        if (alarmManager == null) {
            return;
        }
        long jCurrentTimeMillis = (((long) 8) * 1000) + System.currentTimeMillis();
        PendingIntent pendingIntentPending = pending(context, -1, "المغرب", "الآن");
        try {
            alarmManager.setAlarmClock(new AlarmManager.AlarmClockInfo(jCurrentTimeMillis, pendingIntentPending), pendingIntentPending);
        } catch (SecurityException unused) {
            alarmManager.setAndAllowWhileIdle(0, jCurrentTimeMillis, pendingIntentPending);
        }
    }

    public static void setHomeApps(Context context, ArrayList arrayList) {
        prefs(context).edit().putString("apps", String.join(",", arrayList)).apply();
    }

    public static int size(Context context) {
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        if (!sharedPreferencesPrefs.getBoolean("size_v2", false)) {
            int i = sharedPreferencesPrefs.getInt("size", 1);
            int i2 = 2;
            if (i != 0) {
                i2 = i == 2 ? 8 : 4;
            }
            sharedPreferencesPrefs.edit().putInt("size", i2).putBoolean("size_v2", true).apply();
        }
        int i3 = sharedPreferencesPrefs.getInt("size", 4);
        if (i3 < 0) {
            return 0;
        }
        return Math.min(i3, 9);
    }

    public static Typeface typeface(Context context) {
        int iFont = font(context);
        try {
            AssetManager assets = context.getAssets();
            StringBuilder sb = new StringBuilder("fonts/");
            sb.append(FONTS[iFont < 0 ? 0 : Math.min(iFont, 14)]);
            sb.append(".ttf");
            return Typeface.createFromAsset(assets, sb.toString());
        } catch (Exception unused) {
            return Typeface.DEFAULT;
        }
    }

    public static String verse(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("home_info", 0);
        String string = sharedPreferences.getString("word_v1", "");
        String string2 = sharedPreferences.getString("word_v2", "");
        if (string.isEmpty()) {
            return "";
        }
        return string + "\n" + string2;
    }
}
