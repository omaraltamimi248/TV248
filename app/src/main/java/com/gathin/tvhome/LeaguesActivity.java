package com.gathin.tvhome;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * اختيار الدوريات الظاهرة في شريط المباريات.
 * ← → يفعّل/يوقف الدوري، و OK يفتح اختيار أنديته.
 */
public class LeaguesActivity extends Activity {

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
        content.setPadding(dp(64), dp(40), dp(64), dp(34));
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));

        TextView title = new TextView(this);
        title.setText("الدوريات");
        title.setTextColor(0xFFF3E4C8);
        title.setTextSize(30);
        title.setTypeface(face);
        content.addView(title);

        TextView hint = new TextView(this);
        hint.setText("← → لتفعيل الدوري   ·   OK لاختيار الأندية   ·   رجوع للخروج");
        hint.setTextColor(0xFF8A7B61);
        hint.setTextSize(13);
        hint.setTypeface(face);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-2, -2);
        hintLp.topMargin = dp(4);
        hintLp.bottomMargin = dp(20);
        content.addView(hint, hintLp);

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        content.addView(list, new LinearLayout.LayoutParams(-1, 0, 1f));

        setContentView(root);
        build();
    }

    private void build() {
        list.removeAllViews();
        for (int i = 0; i < SportsSettings.COMPS.length; i++) {
            final int comp = SportsSettings.COMPS[i];
            final TextView row = new TextView(this);
            row.setTextSize(21);
            row.setTypeface(face);
            row.setPadding(dp(24), dp(16), dp(24), dp(16));
            row.setBackgroundResource(R.drawable.option_row_bg);
            row.setFocusable(true);
            row.setClickable(true);
            row.setGravity(Gravity.RIGHT);
            updateRow(row, comp, i);

            row.setOnKeyListener((v, keyCode, event) -> {
                if (event.getAction() != android.view.KeyEvent.ACTION_DOWN) {
                    return false;
                }
                if (keyCode == android.view.KeyEvent.KEYCODE_DPAD_LEFT
                        || keyCode == android.view.KeyEvent.KEYCODE_DPAD_RIGHT) {
                    SportsSettings.setCompEnabled(this, comp, !SportsSettings.isCompEnabled(this, comp));
                    updateRow((TextView) v, comp, indexOf(comp));
                    return true;
                }
                return false;
            });
            row.setOnClickListener(v -> {
                startActivity(new Intent(this, ClubsActivity.class).putExtra("comp", comp));
            });

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(10);
            list.addView(row, lp);
        }
        if (list.getChildCount() > 0) {
            list.getChildAt(0).requestFocus();
        }
    }

    private int indexOf(int comp) {
        for (int i = 0; i < SportsSettings.COMPS.length; i++) {
            if (SportsSettings.COMPS[i] == comp) {
                return i;
            }
        }
        return 0;
    }

    private void updateRow(TextView row, int comp, int index) {
        boolean on = SportsSettings.isCompEnabled(this, comp);
        int clubs = SportsSettings.clubs(this, comp).size();
        String tail = clubs == 0 ? "كل الأندية" : SportsSettings.clubs(this, comp).size() + " أندية";
        row.setText(SportsSettings.COMP_NAMES[index] + (on ? "    ✓ " + tail : "    — موقوف"));
        row.setTextColor(on ? 0xFFF3E4C8 : 0xFF7C6F58);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onResume() {
        super.onResume();
        build();
    }
}
