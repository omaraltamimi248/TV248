package com.gathin.tvhome;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.function.IntConsumer;

/**
 * شاشة الخيارات — شكل واحد معتمد: القائمة يمين، ومعاينة مصغّرة حيّة يسار.
 * المعاينة تعكس الخلفية وصيغة الوقت وشكل الخط وتطبيقات الواجهة، بمقاسات ثابتة
 * حتى لا يتغيّر تخطيط البطاقة.
 */
public class HomeOptionsActivity extends Activity {

    public static final String[] BG_NAMES = {"تلقائي", "خلفية ١", "خلفية ٢", "خلفية ٣", "خلفية ٤",
            "خلفية ٥", "خلفية ٦", "خلفية ٧", "خلفية ٨", "خلفية ٩"};
    public static final char[] AR = "٠١٢٣٤٥٦٧٨٩".toCharArray();

    public ImageView bgView;
    public LinearLayout list;
    public FrameLayout previewCard;
    public ImageView previewThumb;
    public TextView previewTime;
    public TextView previewDate;
    public TextView previewApps;
    public ImageView previewAdhanThumb;
    public TextView previewAdhanName;
    public final ArrayList<Row> rows = new ArrayList<>();
    private static final int[] ADHAN_IMAGES = {R.drawable.adhan_mecca, R.drawable.adhan_madinah,
            R.drawable.adhan_hail, R.drawable.adhan_jaloud, R.drawable.adhan_adi,
            R.drawable.adhan_mutlaq, R.drawable.adhan_kingfahd};
    private static final String[] ADHAN_NAMES = {"مكة المكرمة", "المدينة المنورة", "مسجد الجراد",
            "مسجد الجلعود", "عدي بن حاتم", "مسجد المطلق", "جامع الملك فهد", "تلقائي"};

    public final int[] backgrounds = {R.drawable.bg_1, R.drawable.bg_2, R.drawable.bg_3, R.drawable.bg_4,
            R.drawable.bg_5, R.drawable.bg_6, R.drawable.bg_7, R.drawable.bg_8, R.drawable.bg_9};

    private Typeface uiFace;
    private final Handler ticker = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            refreshPreview();
            ticker.postDelayed(this, 1000);
        }
    };

    public final class Row {
        public Runnable action;
        public int index;
        public IntConsumer onChange;
        public String subtitle;
        public TextView value;
        public String[] values;
        public LinearLayout view;

        public final void show() {
            if (values != null) {
                value.setText(values[index]);
            } else if (subtitle != null) {
                value.setText(subtitle);
            } else {
                value.setText("›");
            }
        }
    }

    public static void cycle(Row row, int delta) {
        int next = row.index + delta;
        String[] names = row.values;
        row.index = ((next % names.length) + names.length) % names.length;
        row.show();
        if (row.onChange != null) {
            row.onChange.accept(row.index);
        }
    }

    public static String two(int v) {
        StringBuilder sb = new StringBuilder();
        sb.append(AR[(v / 10) % 10]);
        sb.append(AR[v % 10]);
        return sb.toString();
    }

    private static String ar(int v) {
        StringBuilder sb = new StringBuilder();
        for (char ch : String.valueOf(v).toCharArray()) {
            sb.append(ch >= '0' && ch <= '9' ? AR[ch - '0'] : ch);
        }
        return sb.toString();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        uiFace = getResources().getFont(R.font.tajawal);
        setContentView(buildRoot());
        buildRows();
        applyBackground(getSharedPreferences("home_ui", 0).getInt("bg", -1));
        refreshPreview();
        if (list.getChildCount() > 0) {
            View first = list.getChildAt(0);
            first.post(first::requestFocus);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshPreview();
        ticker.postDelayed(tick, 1000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        ticker.removeCallbacks(tick);
    }

    // ---------------------------------------------------------------- layout

    private View buildRoot() {
        FrameLayout root = new FrameLayout(this);

        bgView = new ImageView(this);
        bgView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(bgView, new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(this);
        scrim.setBackgroundColor(0xE00A0704);
        root.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundResource(R.drawable.gold_frame);
        FrameLayout.LayoutParams frameLp = new FrameLayout.LayoutParams(-1, -1);
        frameLp.setMargins(dp(16), dp(16), dp(16), dp(16));
        root.addView(frame, frameLp);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(48), dp(30), dp(48), dp(26));
        frame.addView(content, new FrameLayout.LayoutParams(-1, -1));

        TextView title = new TextView(this);
        title.setText("خيارات الشاشة");
        title.setTextColor(0xFFF3E4C8);
        title.setTextSize(30);
        title.setTypeface(uiFace);
        content.addView(title);

        TextView hint = new TextView(this);
        hint.setText("↑ ↓ للتنقّل   ·   ← → للتغيير   ·   رجوع للخروج");
        hint.setTextColor(0xFF8A7B61);
        hint.setTextSize(13);
        hint.setTypeface(uiFace);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-2, -2);
        hintLp.topMargin = dp(4);
        hintLp.bottomMargin = dp(14);
        content.addView(hint, hintLp);

        FrameLayout body = new FrameLayout(this);
        content.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        body.addView(row, new FrameLayout.LayoutParams(-1, -1));

        // البطاقة تُضاف أولًا ⇒ يسار، والقائمة بعدها ⇒ يمين.
        previewCard = new FrameLayout(this);
        previewCard.setBackgroundResource(R.drawable.option_row_bg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(dp(350), dp(300));
        cardLp.topMargin = dp(10);
        cardLp.setMarginEnd(dp(28));
        row.addView(previewCard, cardLp);

        previewThumb = new ImageView(this);
        previewThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        previewThumb.setAlpha(0.8f);
        previewCard.addView(previewThumb, new FrameLayout.LayoutParams(-1, -1));

        View shade = new View(this);
        shade.setBackgroundColor(0x59000000);
        previewCard.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout cardInner = new LinearLayout(this);
        cardInner.setOrientation(LinearLayout.VERTICAL);
        cardInner.setGravity(Gravity.CENTER);
        cardInner.setPadding(dp(10), 0, dp(10), dp(12));
        previewCard.addView(cardInner, new FrameLayout.LayoutParams(-1, -1));

        previewTime = new TextView(this);
        previewTime.setTextColor(0xFFF6E7C9);
        previewTime.setTextSize(34);
        previewTime.setGravity(Gravity.CENTER);
        cardInner.addView(previewTime);

        previewDate = new TextView(this);
        previewDate.setTextColor(0xFFD7C7A6);
        previewDate.setTextSize(12);
        previewDate.setGravity(Gravity.CENTER);
        previewDate.setPadding(0, dp(6), 0, 0);
        cardInner.addView(previewDate);

        previewApps = new TextView(this);
        previewApps.setTextColor(0xFFC9B58C);
        previewApps.setTextSize(9);
        previewApps.setGravity(Gravity.CENTER);
        previewApps.setPadding(0, dp(12), 0, 0);
        previewApps.setSingleLine(true);
        previewApps.setEllipsize(android.text.TextUtils.TruncateAt.END);
        cardInner.addView(previewApps);

        LinearLayout adhanRow = new LinearLayout(this);
        adhanRow.setOrientation(LinearLayout.HORIZONTAL);
        adhanRow.setGravity(Gravity.CENTER);
        adhanRow.setPadding(0, dp(12), 0, 0);

        previewAdhanThumb = new ImageView(this);
        previewAdhanThumb.setScaleType(ImageView.ScaleType.FIT_CENTER);
        adhanRow.addView(previewAdhanThumb, new LinearLayout.LayoutParams(dp(96), dp(56)));

        previewAdhanName = new TextView(this);
        previewAdhanName.setTextColor(0xFFC9B58C);
        previewAdhanName.setTextSize(9);
        previewAdhanName.setPadding(dp(8), 0, 0, 0);
        adhanRow.addView(previewAdhanName);

        cardInner.addView(adhanRow);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        row.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1f));

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(-1, -2));

        return root;
    }

    // ----------------------------------------------------------------- rows

    private void buildRows() {
        SharedPreferences p = getSharedPreferences("home_ui", 0);

        addChoice("الخط العربي", WordOfDay.FONT_NAMES, WordOfDay.font(this),
                new HomeOptionsActivity$$ExternalSyntheticLambda0(this, p, 0));
        addChoice("حجم الخط", WordOfDay.SIZE_NAMES, WordOfDay.size(this),
                new HomeOptionsActivity$$ExternalSyntheticLambda0(this, p, 1));
        addChoice("الخلفية", BG_NAMES, p.getInt("bg", -1) + 1,
                new HomeOptionsActivity$$ExternalSyntheticLambda0(this, p, 2));
        addChoice("صيغة الوقت", new String[]{"١٢ ساعة", "٢٤ ساعة"}, p.getBoolean("clock24", false) ? 1 : 0,
                new HomeOptionsActivity$$ExternalSyntheticLambda0(this, p, 3));

        int adhan = WordOfDay.prefs(this).getInt("adhan", 7);
        addChoice("شاشة الأذان", ADHAN_NAMES, adhan < 0 ? 0 : Math.min(adhan, 7),
                new HomeOptionsActivity$$ExternalSyntheticLambda7(this));

        addAction("الدوريات", "روشن · الدرجة الأولى · الإنجليزي · الأبطال",
                () -> startActivity(new android.content.Intent(this, LeaguesActivity.class)));

        addChoice("مباريات اليوم", new String[]{"✓", "—"},
                SportsSettings.showToday(this) ? 0 : 1,
                i -> SportsSettings.setShowToday(this, i == 0));
        addChoice("نتائج الأمس", new String[]{"✓", "—"},
                SportsSettings.showYesterday(this) ? 0 : 1,
                i -> SportsSettings.setShowYesterday(this, i == 0));

        String[] preValues = {"بدون", "٥ دقائق", "١٠ دقائق", "١٥ دقيقة"};
        int[] preMinutes = {0, 5, 10, 15};
        int preIdx = 2;
        for (int i = 0; i < preMinutes.length; i++) {
            if (preMinutes[i] == p.getInt("pre_minutes", 10)) {
                preIdx = i;
            }
        }
        final int[] preSel = {preIdx};
        addChoice("تنبيه قبل الأذان", preValues, preIdx,
                i -> p.edit().putInt("pre_minutes", preMinutes[i]).apply());

        addChoice("الوضع الليلي", new String[]{"✓", "—"},
                p.getBoolean("night_mode", true) ? 0 : 1,
                i -> {
                    p.edit().putBoolean("night_mode", i == 0).apply();
                    applyBackground(p.getInt("bg", -1));
                });

        addAction("تحديث التطبيق", "فحص وتحميل نسخة جديدة", this::checkUpdate);

        addAction("النسخة الاحتياطية", "تصدير واسترجاع الإعدادات",
                () -> startActivity(new android.content.Intent(this, BackupActivity.class)));

        addAction("تجربة الأذان", "تشغيل", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 6));
        addAction("الورد", "معلوماته وإعداداته", () -> startActivity(new android.content.Intent(this, WordSettingsActivity.class)));
        addAction("الشبكة", "فتح إعدادات Wi-Fi", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 3));
        addAction("تطبيقات الواجهة", "اختر حتى ٧ تطبيقات",
                new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 2));
        addAction("إعدادات الجهاز", "إعدادات النظام", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 0));
        addAction("إعادة الضبط", "المظهر الافتراضي", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 4));
    }

    public void addAction(String label, String subtitle, Runnable action) {
        Row row = new Row();
        row.action = action;
        row.subtitle = subtitle;
        row.view = rowView(label, row);
        row.show();
        row.view.setOnClickListener(new AdhanActivity$$ExternalSyntheticLambda5(row, 1));
        row.view.setOnKeyListener(new HomeOptionsActivity$$ExternalSyntheticLambda14(row));
        rows.add(row);
        list.addView(row.view);
    }

    public void addChoice(String label, String[] values, int index, IntConsumer onChange) {
        Row row = new Row();
        row.values = values;
        row.index = ((index % values.length) + values.length) % values.length;
        row.onChange = onChange;
        row.view = rowView(label, row);
        row.show();
        rows.add(row);
        list.addView(row.view);
    }

    /** فحص التحديث من المستودع ثم تثبيته إن وُجد. */
    private void checkUpdate() {
        android.widget.Toast.makeText(this, "جاري فحص التحديث…", android.widget.Toast.LENGTH_SHORT).show();
        Updater.checkAsync(this, (available, versionName, apkUrl, error) -> {
            if (error != null) {
                android.widget.Toast.makeText(this, "تعذّر الفحص: " + error, android.widget.Toast.LENGTH_LONG).show();
                return;
            }
            if (!available) {
                android.widget.Toast.makeText(this, "أنت على أحدث نسخة", android.widget.Toast.LENGTH_LONG).show();
                return;
            }
            android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_NoActionBar);
            b.setTitle("تحديث " + versionName)
                    .setMessage("يتوفر إصدار جديد. تحميله وتثبيته الآن؟")
                    .setPositiveButton("تحديث", (d, w) -> Updater.downloadAndInstall(this, apkUrl))
                    .setNegativeButton("لاحقًا", null)
                    .show();
        });
    }

    public final void applyBackground(int index) {
        int[] all = backgrounds;
        int res = (index < 0 || index >= all.length) ? all[2] : all[index];
        bgView.setImageResource(res);
        if (previewThumb != null) {
            previewThumb.setImageResource(res);
        }
    }

    /** معاينة حيّة: خلفية + ساعة (١٢/٢٤) + شكل الخط + تطبيقات الواجهة، بمقاسات ثابتة. */
    public final void refreshPreview() {
        if (previewTime == null) {
            return;
        }
        Typeface font = WordOfDay.typeface(this);
        previewTime.setTypeface(font);
        previewDate.setTypeface(font);
        previewApps.setTypeface(font);

        Calendar c = Calendar.getInstance();
        String time;
        if (getSharedPreferences("home_ui", 0).getBoolean("clock24", false)) {
            time = two(c.get(Calendar.HOUR_OF_DAY)) + ":" + two(c.get(Calendar.MINUTE));
        } else {
            int hour = c.get(Calendar.HOUR_OF_DAY) % 12;
            if (hour == 0) {
                hour = 12;
            }
            time = ar(hour) + ":" + two(c.get(Calendar.MINUTE))
                    + (c.get(Calendar.HOUR_OF_DAY) < 12 ? " ص" : " م");
        }
        int size = Math.max(0, Math.min(WordOfDay.SCALES.length - 1, WordOfDay.size(this)));
        float scale = WordOfDay.SCALES[size];
        previewTime.setTextSize(34f * Math.max(0.80f, Math.min(1.20f, scale)));
        previewTime.setText(time);
        previewDate.setText(new SimpleDateFormat("EEEE، d MMMM", new Locale("ar")).format(c.getTime()));
        previewApps.setText(appsLine());

        int adhan = WordOfDay.prefs(this).getInt("adhan", 7);
        adhan = adhan < 0 || adhan > 7 ? 7 : adhan;
        int image = ADHAN_IMAGES[adhan == 7 ? 0 : adhan];
        previewAdhanThumb.setImageResource(image);
        previewAdhanName.setText("الأذان · " + ADHAN_NAMES[adhan]);
    }

    /** أسماء أول ٤ تطبيقات في الواجهة — تعكس ما يختاره المستخدم. */
    private String appsLine() {
        PackageManager pm = getPackageManager();
        StringBuilder sb = new StringBuilder();
        int shown = 0;
        for (String pkg : WordOfDay.homeApps(this)) {
            if (shown >= 4) {
                break;
            }
            try {
                String label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
                if (sb.length() > 0) {
                    sb.append("  ✦  ");
                }
                sb.append(label);
                shown++;
            } catch (Exception ignored) {
            }
        }
        return sb.toString();
    }

    private LinearLayout rowView(String label, Row row) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        layout.setBackgroundResource(R.drawable.option_row_bg);
        layout.setFocusable(true);
        layout.setClickable(true);
        layout.setPadding(dp(22), dp(12), dp(22), dp(12));

        TextView valueView = new TextView(this);
        valueView.setTextSize(18);
        valueView.setTextColor(0xFFE9C77F);
        valueView.setTypeface(uiFace);
        valueView.setGravity(Gravity.LEFT);
        row.value = valueView;

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(19);
        labelView.setTextColor(0xFFCDBFA6);
        labelView.setTypeface(uiFace);
        labelView.setGravity(Gravity.RIGHT);

        layout.addView(valueView, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(0, -2, 1f);
        labelLp.leftMargin = dp(24);
        layout.addView(labelView, labelLp);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(9);
        layout.setLayoutParams(lp);

        layout.setOnKeyListener(new HomeAppsActivity$$ExternalSyntheticLambda2(this, row, 2));
        layout.setOnClickListener(new AppAdapter$$ExternalSyntheticLambda0(this, row, 2));
        return layout;
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}
