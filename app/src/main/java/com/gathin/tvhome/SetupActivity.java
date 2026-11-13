package com.gathin.tvhome;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * معالج أول تشغيل: ترحيب ← الخلفية ← الأذان ← الورد ← المباريات.
 * ← → للتغيير، OK للتالي، رجوع للسابق.
 */
public class SetupActivity extends Activity {

    private static final String[] ADHAN_NAMES = {"مكة المكرمة", "المدينة المنورة", "مسجد الجراد",
            "مسجد الجلعود", "عدي بن حاتم", "مسجد المطلق", "جامع الملك فهد", "تلقائي"};
    private static final int[] ADHAN_IMAGES = {R.drawable.adhan_mecca, R.drawable.adhan_madinah,
            R.drawable.adhan_hail, R.drawable.adhan_jaloud, R.drawable.adhan_adi,
            R.drawable.adhan_mutlaq, R.drawable.adhan_kingfahd, R.drawable.adhan_mecca};
    private static final int[] BGS = {R.drawable.bg_1, R.drawable.bg_2, R.drawable.bg_3,
            R.drawable.bg_4, R.drawable.bg_5, R.drawable.bg_6, R.drawable.bg_7, R.drawable.bg_8, R.drawable.bg_9};

    private Typeface face;
    private SharedPreferences ui;
    private int step;
    private int bg = 1;
    private int adhanStyle = 0;
    private boolean adhanOn = true;
    private boolean wordOn = true;
    private boolean sportsOn = true;

    private ImageView bgView;
    private TextView title;
    private TextView subtitle;
    private TextView value;
    private ImageView thumb;
    private TextView dots;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        face = Typeface.createFromAsset(getAssets(), "fonts/tajawal.ttf");
        ui = getSharedPreferences("home_ui", MODE_PRIVATE);

        bg = ui.getInt("bg", 1);
        if (bg < 0 || bg >= BGS.length) {
            bg = 1;
        }
        adhanStyle = Math.min(ui.getInt("adhan", 0), 6);
        adhanOn = ui.getBoolean("adhan_on", true);
        wordOn = ui.getBoolean("word_on", true);
        sportsOn = ui.getBoolean("sports_on", true);

        buildUi();
        render();
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);

        bgView = new ImageView(this);
        bgView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bgView.setImageResource(BGS[bg]);
        root.addView(bgView, new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(this);
        scrim.setBackgroundColor(0xE60A0704);
        root.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundResource(R.drawable.gold_frame);
        FrameLayout.LayoutParams frameLp = new FrameLayout.LayoutParams(-1, -1);
        frameLp.setMargins(dp(16), dp(16), dp(16), dp(16));
        root.addView(frame, frameLp);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(70), dp(40), dp(70), dp(34));
        frame.addView(content, new FrameLayout.LayoutParams(-1, -1));

        // الشعار
        LinearLayout logo = new LinearLayout(this);
        logo.setOrientation(LinearLayout.HORIZONTAL);
        logo.setGravity(Gravity.CENTER);

        TextView mark = new TextView(this);
        mark.setText("▣");
        mark.setTextSize(30);
        mark.setTextColor(0xFFE9C77F);
        mark.setTypeface(face);
        logo.addView(mark);

        TextView brand = new TextView(this);
        brand.setText("  TV248");
        brand.setTextSize(30);
        brand.setTextColor(0xFFF3E4C8);
        brand.setTypeface(face);
        brand.setLetterSpacing(0.14f);
        logo.addView(brand);

        content.addView(logo);

        title = new TextView(this);
        title.setTextSize(34);
        title.setTextColor(0xFFF3E4C8);
        title.setTypeface(face);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-2, -2);
        titleLp.topMargin = dp(34);
        content.addView(title, titleLp);

        subtitle = new TextView(this);
        subtitle.setTextSize(16);
        subtitle.setTextColor(0xFF9A8B70);
        subtitle.setTypeface(face);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-2, -2);
        subLp.topMargin = dp(8);
        content.addView(subtitle, subLp);

        thumb = new ImageView(this);
        thumb.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams thumbLp = new LinearLayout.LayoutParams(dp(300), dp(168));
        thumbLp.topMargin = dp(20);
        content.addView(thumb, thumbLp);

        value = new TextView(this);
        value.setTextSize(26);
        value.setTextColor(0xFFE9C77F);
        value.setTypeface(face);
        value.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(-2, -2);
        valueLp.topMargin = dp(16);
        content.addView(value, valueLp);

        dots = new TextView(this);
        dots.setTextSize(18);
        dots.setTextColor(0xFF7C6F58);
        dots.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(-2, -2);
        dotsLp.topMargin = dp(18);
        content.addView(dots, dotsLp);

        View spacer = new View(this);
        content.addView(spacer, new LinearLayout.LayoutParams(-1, 0, 1f));

        TextView hint = new TextView(this);
        hint.setPadding(0, dp(10), 0, 0);
        hint.setText("← →  تغيير     ·     OK  التالي     ·     رجوع  السابق");
        hint.setTextSize(13);
        hint.setTextColor(0xFF7C6F58);
        hint.setTypeface(face);
        hint.setGravity(Gravity.CENTER);
        content.addView(hint, new LinearLayout.LayoutParams(-2, -2));

        root.setFocusableInTouchMode(true);
        root.requestFocus();
        root.setOnKeyListener((v, keyCode, event) -> handleKey(keyCode, event));

        setContentView(root);
    }

    private boolean handleKey(int keyCode, KeyEvent event) {
        if (event.getAction() != KeyEvent.ACTION_DOWN) {
            return false;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT || keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            int dir = keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1;
            change(dir);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_CENTER || keyCode == KeyEvent.KEYCODE_ENTER) {
            next();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (step > 0) {
                step--;
                render();
            } else {
                finish();
            }
            return true;
        }
        return false;
    }

    private void change(int dir) {
        switch (step) {
            case 0:
                break;
            case 1:
                bg = ((bg + dir) % BGS.length + BGS.length) % BGS.length;
                bgView.setImageResource(BGS[bg]);
                ui.edit().putInt("bg", bg).apply();
                break;
            case 2:
                if (adhanOn) {
                    adhanStyle = ((adhanStyle + dir) % 7 + 7) % 7;
                    ui.edit().putInt("adhan", adhanStyle).apply();
                } else {
                    adhanOn = true;
                    ui.edit().putBoolean("adhan_on", true).apply();
                }
                break;
            case 3:
                wordOn = !wordOn;
                ui.edit().putBoolean("word_on", wordOn).apply();
                break;
            case 4:
                sportsOn = !sportsOn;
                ui.edit().putBoolean("sports_on", sportsOn).apply();
                SportsSettings.setShowToday(this, sportsOn);
                SportsSettings.setShowYesterday(this, sportsOn);
                break;
            default:
                break;
        }
        render();
    }

    private void next() {
        if (step >= 5) {
            ui.edit().putBoolean("setup_done", true).apply();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        step++;
        render();
    }

    private void render() {
        String[] titles = {"أهلًا بك", "الخلفية", "الأذان", "الورد اليومي", "المباريات", "جاهز"};
        String[] subs = {
                "شاشتك العربية صارت جاهزة — أربع خطوات وتخلص.",
                "اختر خلفية الشاشة الرئيسية.",
                "تشغيل الأذان واختيار تصميمه.",
                "آيتان وتفسير وحديث من البخاري بعد الفجر.",
                "شريط نتائج ومباريات الدوريات التي تهمك.",
                "كل شيء جاهز — اضغط OK للدخول."};

        title.setText(titles[step]);
        subtitle.setText(subs[step]);

        StringBuilder d = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            d.append(i == step ? "● " : "○ ");
        }
        dots.setText(d.toString().trim());

        thumb.setVisibility(step == 1 || step == 2 ? View.VISIBLE : View.GONE);
        value.setVisibility(step == 0 || step == 5 ? View.GONE : View.VISIBLE);

        switch (step) {
            case 1:
                thumb.setImageResource(BGS[bg]);
                value.setText("خلفية " + ar(bg + 1));
                break;
            case 2:
                thumb.setImageResource(ADHAN_IMAGES[adhanStyle]);
                value.setText(adhanOn ? "مفعّل · " + ADHAN_NAMES[adhanStyle] : "موقوف — اضغط → للتشغيل");
                break;
            case 3:
                value.setText(wordOn ? "✓ مفعّل" : "— موقوف");
                break;
            case 4:
                value.setText(sportsOn ? "✓ مفعّل" : "— موقوف");
                break;
            default:
                break;
        }
    }

    private static String ar(int v) {
        char[] map = "٠١٢٣٤٥٦٧٨٩".toCharArray();
        StringBuilder sb = new StringBuilder();
        for (char ch : String.valueOf(v).toCharArray()) {
            sb.append(ch >= '0' && ch <= '9' ? map[ch - '0'] : ch);
        }
        return sb.toString();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
