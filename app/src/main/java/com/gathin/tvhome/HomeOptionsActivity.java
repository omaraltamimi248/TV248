package com.gathin.tvhome;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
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
 * شاشة الخيارات — ثلاثة أشكال قابلة للتبديل من داخل الشاشة نفسها:
 *   ٠ قائمة نظيفة (بدون معاينة)
 *   ١ قائمة + معاينة مصغّرة للخلفية والساعة (بدون معاينة للخط)
 *   ٢ شبكة بطاقات
 */
public class HomeOptionsActivity extends Activity {

    public static final String[] BG_NAMES = {"تلقائي", "خلفية ١", "خلفية ٢", "خلفية ٣", "خلفية ٤",
            "خلفية ٥", "خلفية ٦", "خلفية ٧", "خلفية ٨", "خلفية ٩"};
    public static final char[] AR = "٠١٢٣٤٥٦٧٨٩".toCharArray();
    private static final String[] STYLE_NAMES = {"قائمة", "معاينة", "بطاقات"};

    public ImageView bgView;
    public LinearLayout list;
    public FrameLayout previewCard;
    public TextView previewTime;
    public ImageView previewThumb;
    public TextView previewDate;
    public final ArrayList<Row> rows = new ArrayList<>();
    public final int[] backgrounds = {R.drawable.bg_1, R.drawable.bg_2, R.drawable.bg_3, R.drawable.bg_4,
            R.drawable.bg_5, R.drawable.bg_6, R.drawable.bg_7, R.drawable.bg_8, R.drawable.bg_9};

    private int style;
    private int tileWidth;
    private Typeface face;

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

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        face = getResources().getFont(R.font.thmanyah);
        style = getSharedPreferences("home_ui", 0).getInt("options_style", 0);
        setContentView(buildRoot());
        buildRows();
        applyBackground(getSharedPreferences("home_ui", 0).getInt("bg", -1));
        refreshPreview();
        View first = (style == 2 && gridContainer != null && gridContainer.getChildCount() > 0)
                ? ((LinearLayout) gridContainer.getChildAt(0)).getChildAt(
                        ((LinearLayout) gridContainer.getChildAt(0)).getChildCount() - 1)
                : (list.getChildCount() > 0 ? list.getChildAt(0) : null);
        if (first != null) {
            first.post(first::requestFocus);
        }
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
        content.setPadding(dp(48), dp(34), dp(48), dp(28));
        frame.addView(content, new FrameLayout.LayoutParams(-1, -1));

        TextView title = new TextView(this);
        title.setText("خيارات الشاشة");
        title.setTextColor(0xFFF3E4C8);
        title.setTextSize(30);
        title.setTypeface(face);
        content.addView(title);

        TextView hint = new TextView(this);
        hint.setText("↑ ↓ للتنقّل   ·   ← → للتغيير   ·   رجوع للخروج");
        hint.setTextColor(0xFF8A7B61);
        hint.setTextSize(13);
        hint.setTypeface(face);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-2, -2);
        hintLp.topMargin = dp(4);
        hintLp.bottomMargin = dp(16);
        content.addView(hint, hintLp);

        FrameLayout body = new FrameLayout(this);
        content.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));

        if (style == 2) {
            buildGrid(body);
        } else if (style == 1) {
            buildSplit(body);
        } else {
            buildSingle(body);
        }
        return root;
    }

    private void buildSingle(FrameLayout body) {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -1);
        lp.setMargins(dp(4), 0, dp(4), 0);
        body.addView(scroll, lp);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(-1, -2));
    }

    private void buildSplit(FrameLayout body) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        body.addView(row, new FrameLayout.LayoutParams(-1, -1));

        // البطاقة تُضاف أولًا فتقع يسارًا، والقائمة بعدها تقع يمينًا.
        previewCard = new FrameLayout(this);
        previewCard.setBackgroundResource(R.drawable.option_row_bg);
        previewCard.setClipToOutline(true);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(dp(360), dp(230));
        cardLp.topMargin = dp(10);
        cardLp.setMarginEnd(dp(26));
        row.addView(previewCard, cardLp);

        ImageView thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumb.setAlpha(0.8f);
        previewCard.addView(thumb, new FrameLayout.LayoutParams(-1, -1));
        previewThumb = thumb;

        View shade = new View(this);
        shade.setBackgroundColor(0x59000000);
        previewCard.addView(shade, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout cardInner = new LinearLayout(this);
        cardInner.setOrientation(LinearLayout.VERTICAL);
        cardInner.setGravity(Gravity.CENTER);
        cardInner.setPadding(0, 0, 0, dp(14));
        previewCard.addView(cardInner, new FrameLayout.LayoutParams(-1, -1));

        previewTime = new TextView(this);
        previewTime.setTextColor(0xFFF6E7C9);
        previewTime.setTextSize(36);
        previewTime.setTypeface(face);
        previewTime.setGravity(Gravity.CENTER);
        cardInner.addView(previewTime);

        previewDate = new TextView(this);
        previewDate.setTextColor(0xFFD7C7A6);
        previewDate.setTextSize(12);
        previewDate.setTypeface(face);
        previewDate.setGravity(Gravity.CENTER);
        previewDate.setPadding(0, dp(6), 0, 0);
        cardInner.addView(previewDate);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        row.addView(scroll, new LinearLayout.LayoutParams(0, -1, 1f));

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(-1, -2));
    }

    private void buildGrid(FrameLayout body) {
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        body.addView(scroll, new FrameLayout.LayoutParams(-1, -1));

        gridContainer = new LinearLayout(this);
        gridContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(gridContainer, new FrameLayout.LayoutParams(-1, -2));

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setVisibility(View.GONE);
        body.addView(list, new ViewGroup.LayoutParams(0, 0));
    }

    private LinearLayout gridContainer;
    private int gridCount;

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

        String[] adhanNames = {"مكة المكرمة", "المدينة المنورة", "مسجد الجراد", "مسجد الجلعود",
                "عدي بن حاتم", "مسجد المطلق", "جامع الملك فهد بن عبدالعزيز", "تلقائي"};
        int adhan = WordOfDay.prefs(this).getInt("adhan", 7);
        addChoice("شاشة الأذان", adhanNames, adhan < 0 ? 0 : Math.min(adhan, 7),
                new HomeOptionsActivity$$ExternalSyntheticLambda7(this));

        addChoice("شكل الخيارات", STYLE_NAMES, style, index -> {
            getSharedPreferences("home_ui", 0).edit().putInt("options_style", index).apply();
            recreate();
        });

        addAction("تجربة الأذان", "تشغيل", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 6));
        addAction("تجربة تنبيه الطقس", "شكل التنبيه على الواجهة", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 7));
        addAction("تجربة الورد", "البطاقة على الواجهة", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 1));
        addAction("تطبيقات الواجهة", "اختر حتى ٧ تطبيقات", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 2));
        addAction("الشبكة", "فتح إعدادات Wi-Fi", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 3));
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
        attach(row.view);
    }

    public void addChoice(String label, String[] values, int index, IntConsumer onChange) {
        Row row = new Row();
        row.values = values;
        row.index = ((index % values.length) + values.length) % values.length;
        row.onChange = onChange;
        row.view = rowView(label, row);
        row.show();
        rows.add(row);
        attach(row.view);

    }

    private void attach(View view) {
        if (style == 2 && gridContainer != null) {
            int n = gridCount++;
            int rowIndex = n / 3;
            int col = n % 3;
            while (gridContainer.getChildCount() <= rowIndex) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                gridContainer.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
            LinearLayout target = (LinearLayout) gridContainer.getChildAt(rowIndex);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(100), 1f);
            lp.setMargins(dp(6), dp(6), dp(6), dp(6));
            // الصف LTR: الإضافة في المقدمة تجعل أول خيار في أقصى اليمين.
            target.addView(view, 0, lp);
        } else {
            list.addView(view);
        }
    }

    public final void applyBackground(int index) {
        int[] all = backgrounds;
        int res = (index < 0 || index >= all.length) ? all[2] : all[index];
        bgView.setImageResource(res);
        if (previewThumb != null) {
            previewThumb.setImageResource(res);
        }
    }

    /** معاينة الساعة بخلفية الشاشة — بدون معاينة لشكل الخط أو حجمه. */
    public final void refreshPreview() {
        if (previewTime == null) {
            return;
        }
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
        previewTime.setText(time);
        previewDate.setText(new SimpleDateFormat("EEEE، d MMMM", new Locale("ar")).format(c.getTime()));
    }

    private static String ar(int v) {
        StringBuilder sb = new StringBuilder();
        for (char ch : String.valueOf(v).toCharArray()) {
            sb.append(ch >= '0' && ch <= '9' ? AR[ch - '0'] : ch);
        }
        return sb.toString();
    }

    private final android.os.Handler previewTick = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable previewRunnable = new Runnable() {
        @Override
        public void run() {
            refreshPreview();
            previewTick.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        previewTick.postDelayed(previewRunnable, 1000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        previewTick.removeCallbacks(previewRunnable);
    }

    private LinearLayout rowView(String label, Row row) {
        // نفس بنية الشاشة الأصلية (مجربة على الأجهزة) — تتغيّر الأحجام فقط في وضع البطاقات.
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(style == 2 ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        layout.setBackgroundResource(R.drawable.option_row_bg);
        layout.setFocusable(true);
        layout.setClickable(true);
        layout.setPadding(dp(22), dp(style == 2 ? 14 : 12), dp(22), dp(style == 2 ? 14 : 12));

        TextView valueView = new TextView(this);
        valueView.setTextSize(style == 2 ? 21 : 18);
        valueView.setTextColor(0xFFE9C77F);
        valueView.setTypeface(face);
        valueView.setGravity(style == 2 ? Gravity.RIGHT : Gravity.LEFT);
        row.value = valueView;

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(style == 2 ? 15 : 19);
        labelView.setTextColor(0xFFCDBFA6);
        labelView.setTypeface(face);
        labelView.setGravity(style == 2 ? Gravity.RIGHT : Gravity.RIGHT);

        if (style == 2) {
            layout.addView(labelView, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(-1, -2);
            valueLp.topMargin = dp(4);
            layout.addView(valueView, valueLp);
        } else {
            layout.addView(valueView, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(0, -2, 1f);
            labelLp.leftMargin = dp(24);
            layout.addView(labelView, labelLp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(9);
            layout.setLayoutParams(lp);
        }

        if (style == 2) {
            // في البطاقات: الأسهم تتنقّل بين البطاقات، و OK يغيّر القيمة.
            layout.setOnKeyListener((v, keyCode, event) -> false);
            layout.setOnClickListener(v -> {
                if (row.values != null) {
                    cycle(row, 1);
                } else if (row.action != null) {
                    row.action.run();
                }
            });
        } else {
            layout.setOnKeyListener(new HomeAppsActivity$$ExternalSyntheticLambda2(this, row, 2));
            layout.setOnClickListener(new AppAdapter$$ExternalSyntheticLambda0(this, row, 2));
        }
        return layout;
    }

    @Override
    public void onBackPressed() {
        finish();
    }
}
