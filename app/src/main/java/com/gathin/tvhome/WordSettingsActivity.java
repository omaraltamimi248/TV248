package com.gathin.tvhome;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * الورد اليومي: معلوماته وإعداداته.
 */
public class WordSettingsActivity extends Activity {

    private static final String[] ENDS = {"٧ ص", "٨ ص", "٩ ص", "١٠ ص"};
    private static final int[] END_HOURS = {7, 8, 9, 10};
    private static final String[] DAYS = {"أحد – خميس", "كل الأيام"};
    private static final String[] COUNTS = {"آية", "آيتان"};
    private static final String[] ONOFF = {"✓", "—"};

    private Typeface face;
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        face = getResources().getFont(R.font.thmanyah);

        FrameLayout root = new FrameLayout(this);
        View bg = new View(this);
        bg.setBackgroundColor(0xFF0A0704);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(64), dp(38), dp(64), dp(30));
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));

        TextView title = new TextView(this);
        title.setText("الورد اليومي");
        title.setTextColor(0xFFF3E4C8);
        title.setTextSize(30);
        title.setTypeface(face);
        content.addView(title);

        TextView info = new TextView(this);
        info.setText(infoText());
        info.setTextColor(0xFF9A8B70);
        info.setTextSize(14);
        info.setTypeface(face);
        info.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(-1, -2);
        infoLp.topMargin = dp(10);
        infoLp.bottomMargin = dp(18);
        content.addView(info, infoLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new FrameLayout.LayoutParams(-1, -2));

        setContentView(root);
        build();
    }

    private String infoText() {
        android.content.SharedPreferences info = getSharedPreferences("home_info", MODE_PRIVATE);
        String verse = info.getString("word_ref", "");
        String hadith = info.getString("word_hadith_ref", "");
        if (verse == null || verse.isEmpty()) {
            verse = "لم يُجهَّز ورد اليوم بعد (يُجهَّز بعد الفجر)";
        }
        return "ورد اليوم: " + verse + "   ·   الحديث: " + (hadith == null || hadith.isEmpty() ? "—" : hadith)
                + "\nآيتان من سورة البقرة + تفسير الميسر + حديث من صحيح البخاري، ويتقدّم تلقائيًا كل يوم.";
    }

    private void build() {
        list.removeAllViews();
        SharedPreferences p = getSharedPreferences("home_ui", 0);

        addChoice("الورد", ONOFF, p.getBoolean("word_on", true) ? 0 : 1,
                i -> p.edit().putBoolean("word_on", i == 0).apply());
        addChoice("ينتهي عند", ENDS, indexOfEnd(p.getInt("word_end", 8)),
                i -> p.edit().putInt("word_end", END_HOURS[i]).apply());
        addChoice("الأيام", DAYS, p.getInt("word_days", 0),
                i -> p.edit().putInt("word_days", i).apply());
        addChoice("عدد الآيات", COUNTS, p.getInt("word_count", 2) == 1 ? 0 : 1,
                i -> p.edit().putInt("word_count", i == 0 ? 1 : 2).apply());
        addChoice("التفسير", ONOFF, p.getBoolean("word_tafsir", true) ? 0 : 1,
                i -> p.edit().putBoolean("word_tafsir", i == 0).apply());
    }

    private int indexOfEnd(int hour) {
        for (int i = 0; i < END_HOURS.length; i++) {
            if (END_HOURS[i] == hour) {
                return i;
            }
        }
        return 1;
    }

    private void addChoice(String label, String[] values, int index, java.util.function.IntConsumer onChange) {
        final int[] current = {index};
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundResource(R.drawable.option_row_bg);
        row.setFocusable(true);
        row.setClickable(true);
        row.setPadding(dp(22), dp(12), dp(22), dp(12));

        TextView value = new TextView(this);
        value.setText(values[current[0]]);
        value.setTextColor(0xFFE9C77F);
        value.setTextSize(18);
        value.setTypeface(face);
        value.setGravity(Gravity.LEFT);

        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(0xFFCDBFA6);
        name.setTextSize(19);
        name.setTypeface(face);
        name.setGravity(Gravity.RIGHT);

        row.addView(value, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(0, -2, 1f);
        nameLp.leftMargin = dp(24);
        row.addView(name, nameLp);

        row.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() != android.view.KeyEvent.ACTION_DOWN) {
                return false;
            }
            if (keyCode == android.view.KeyEvent.KEYCODE_DPAD_LEFT) {
                current[0] = (current[0] - 1 + values.length) % values.length;
            } else if (keyCode == android.view.KeyEvent.KEYCODE_DPAD_RIGHT) {
                current[0] = (current[0] + 1) % values.length;
            } else {
                return false;
            }
            value.setText(values[current[0]]);
            onChange.accept(current[0]);
            return true;
        });

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(9);
        list.addView(row, lp);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
