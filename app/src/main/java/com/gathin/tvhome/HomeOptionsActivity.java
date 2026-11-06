package com.gathin.tvhome;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.util.function.IntConsumer;

/* JADX INFO: loaded from: classes.dex */
public class HomeOptionsActivity extends Activity {
    public ImageView bgView;
    public LinearLayout list;
    public TextView pvApps;
    public TextView pvDate;
    public TextView pvDay;
    public TextView pvPrayers;
    public TextView pvTime;
    public static final String[] BG_NAMES = {"تلقائي", "خلفية ١", "خلفية ٢", "خلفية ٣", "خلفية ٤", "خلفية ٥", "خلفية ٦", "خلفية ٧", "خلفية ٨", "خلفية ٩"};
    public static final char[] AR = "٠١٢٣٤٥٦٧٨٩".toCharArray();
    public final ArrayList rows = new ArrayList();
    public final int[] backgrounds = {R.drawable.bg_1, R.drawable.bg_2, R.drawable.bg_3, R.drawable.bg_4, R.drawable.bg_5, R.drawable.bg_6, R.drawable.bg_7, R.drawable.bg_8, R.drawable.bg_9};

    public final class Row {
        public Runnable action;
        public int index;
        public IntConsumer onChange;
        public String subtitle;
        public TextView value;
        public String[] values;
        public LinearLayout view;

        public final void show() {
            String[] strArr = this.values;
            if (strArr != null) {
                this.value.setText(strArr[this.index]);
                return;
            }
            String str = this.subtitle;
            if (str != null) {
                this.value.setText(str);
            } else {
                this.value.setText("›");
            }
        }
    }

    public static void cycle(Row row, int i) {
        int i2 = row.index + i;
        String[] strArr = row.values;
        row.index = ((i2 % strArr.length) + strArr.length) % strArr.length;
        row.show();
        IntConsumer intConsumer = row.onChange;
        if (intConsumer != null) {
            intConsumer.accept(row.index);
        }
    }

    public static String two(int i) {
        StringBuilder sb = new StringBuilder("");
        char[] cArr = AR;
        sb.append(cArr[(i / 10) % 10]);
        sb.append(cArr[i % 10]);
        return sb.toString();
    }

    public final void addAction(String str, String str2, Runnable runnable) {
        Row row = new Row();
        row.action = runnable;
        row.subtitle = str2;
        row.view = rowView(str, row);
        row.show();
        row.view.setOnClickListener(new AdhanActivity$$ExternalSyntheticLambda5(row, 1));
        row.view.setOnKeyListener(new HomeOptionsActivity$$ExternalSyntheticLambda14(row));
        this.rows.add(row);
        this.list.addView(row.view);
    }

    public final void addChoice(String str, String[] strArr, int i, IntConsumer intConsumer) {
        Row row = new Row();
        row.values = strArr;
        row.index = ((i % strArr.length) + strArr.length) % strArr.length;
        row.onChange = intConsumer;
        row.view = rowView(str, row);
        row.show();
        this.rows.add(row);
        this.list.addView(row.view);
    }

    public final void applyBackground(int i) {
        int[] iArr = this.backgrounds;
        this.bgView.setImageResource((i < 0 || i >= iArr.length) ? iArr[2] : iArr[i]);
    }

    public final int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.activity_options);
        this.list = (LinearLayout) findViewById(R.id.optionsList);
        this.bgView = (ImageView) findViewById(R.id.optionsBg);
        this.pvTime = (TextView) findViewById(R.id.pvTime);
        this.pvDay = (TextView) findViewById(R.id.pvDay);
        this.pvDate = (TextView) findViewById(R.id.pvDate);
        this.pvPrayers = (TextView) findViewById(R.id.pvPrayers);
        this.pvApps = (TextView) findViewById(R.id.pvApps);
        SharedPreferences sharedPreferences = getSharedPreferences("home_ui", 0);
        addChoice("الخط العربي", WordOfDay.FONT_NAMES, WordOfDay.font(this), new HomeOptionsActivity$$ExternalSyntheticLambda0(this, sharedPreferences, 0));
        addChoice("حجم الخط", WordOfDay.SIZE_NAMES, WordOfDay.size(this), new HomeOptionsActivity$$ExternalSyntheticLambda0(this, sharedPreferences, 1));
        addChoice("الخلفية", BG_NAMES, getSharedPreferences("home_ui", 0).getInt("bg", -1) + 1, new HomeOptionsActivity$$ExternalSyntheticLambda0(this, sharedPreferences, 2));
        addChoice("صيغة الوقت", new String[]{"١٢ ساعة", "٢٤ ساعة"}, getSharedPreferences("home_ui", 0).getBoolean("clock24", false) ? 1 : 0, new HomeOptionsActivity$$ExternalSyntheticLambda0(this, sharedPreferences, 3));
        String[] strArr = {"مكة المكرمة", "المدينة المنورة", "مسجد الجراد", "مسجد الجلعود", "عدي بن حاتم", "مسجد المطلق", "جامع الملك فهد بن عبدالعزيز", "تلقائي"};
        int i = WordOfDay.prefs(this).getInt("adhan", 7);
        addChoice("شاشة الأذان", strArr, i < 0 ? 0 : Math.min(i, 7), new HomeOptionsActivity$$ExternalSyntheticLambda7(this));
        addAction("تجربة الأذان", "تشغيل", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 6));
        addAction("تجربة تنبيه الطقس", "شكل التنبيه على الواجهة", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 7));
        addAction("تجربة الورد", "البطاقة على الواجهة", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 1));
        addAction("تطبيقات الواجهة", "اختر حتى ٧ تطبيقات", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 2));
        addAction("الشبكة", "فتح إعدادات Wi-Fi", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 3));
        addAction("إعدادات الجهاز", "إعدادات النظام", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 0));
        addAction("إعادة الضبط", "المظهر الافتراضي", new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 4));
        applyBackground(getSharedPreferences("home_ui", 0).getInt("bg", -1));
        refreshPreview();
        this.list.post(new HomeOptionsActivity$$ExternalSyntheticLambda1(this, 5));
    }

    public final void refreshPreview() {
        Typeface typeface = WordOfDay.typeface(this);
        float f = WordOfDay.SCALES[WordOfDay.size(this)];
        this.pvTime.setTypeface(typeface);
        this.pvTime.setTextSize(2, 52.0f * f);
        this.pvDay.setTypeface(typeface);
        this.pvDay.setTextSize(2, 26.0f * f);
        this.pvDate.setTypeface(typeface);
        float f2 = 15.0f * f;
        this.pvDate.setTextSize(2, f2);
        this.pvPrayers.setTypeface(typeface);
        this.pvPrayers.setTextSize(2, f * 14.0f);
        this.pvApps.setTypeface(typeface);
        this.pvApps.setTextSize(2, f2);
        Calendar calendar = Calendar.getInstance();
        if (WordOfDay.prefs(this).getBoolean("clock24", false)) {
            this.pvTime.setText(two(calendar.get(11)) + ":" + two(calendar.get(12)));
        } else {
            int i = calendar.get(10);
            if (i == 0) {
                i = 12;
            }
            TextView textView = this.pvTime;
            StringBuilder sb = new StringBuilder();
            StringBuilder sb2 = new StringBuilder();
            for (char c : String.valueOf(i).toCharArray()) {
                sb2.append(AR[c - '0']);
            }
            sb.append(sb2.toString());
            sb.append(":");
            sb.append(two(calendar.get(12)));
            sb.append(calendar.get(11) < 12 ? " ص" : " م");
            textView.setText(sb.toString());
        }
        this.pvDay.setText(new SimpleDateFormat("EEEE", new Locale("ar")).format(calendar.getTime()));
    }

    public final LinearLayout rowView(String str, Row row) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setBackgroundResource(R.drawable.option_row_bg);
        linearLayout.setFocusable(true);
        linearLayout.setClickable(true);
        linearLayout.setPadding(dp(22), dp(13), dp(22), dp(13));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(9);
        linearLayout.setLayoutParams(layoutParams);
        TextView textView = new TextView(this);
        textView.setTextSize(2, 19.0f);
        textView.setTextColor(-1456257);
        textView.setGravity(3);
        textView.setTypeface(getResources().getFont(R.font.thmanyah));
        linearLayout.addView(textView);
        row.value = textView;
        TextView textView2 = new TextView(this);
        textView2.setText(str);
        textView2.setTextSize(2, 21.0f);
        textView2.setTextColor(-856608);
        textView2.setTypeface(getResources().getFont(R.font.thmanyah));
        textView2.setGravity(5);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.leftMargin = dp(24);
        linearLayout.addView(textView2, layoutParams2);
        linearLayout.setOnKeyListener(new HomeAppsActivity$$ExternalSyntheticLambda2(this, row, 2));
        linearLayout.setOnClickListener(new AppAdapter$$ExternalSyntheticLambda0(this, row, 2));
        return linearLayout;
    }
}
