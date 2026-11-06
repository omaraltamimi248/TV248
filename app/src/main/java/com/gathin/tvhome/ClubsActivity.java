package com.gathin.tvhome;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * اختيار أندية دوري معيّن (متعدد). القائمة الفاضية = كل الأندية.
 * تُجلب الأندية من جدول ترتيب 365Scores وتُخزَّن عند أول فتح.
 */
public class ClubsActivity extends Activity {

    private Typeface face;
    private LinearLayout list;
    private int comp;
    private final List<String> clubs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        face = getResources().getFont(R.font.thmanyah);
        comp = getIntent().getIntExtra("comp", 649);

        FrameLayout root = new FrameLayout(this);
        View bg = new View(this);
        bg.setBackgroundColor(0xFF0A0704);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(64), dp(40), dp(64), dp(34));
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));

        TextView title = new TextView(this);
        title.setText("أندية " + compName(comp));
        title.setTextColor(0xFFF3E4C8);
        title.setTextSize(28);
        title.setTypeface(face);
        content.addView(title);

        TextView hint = new TextView(this);
        hint.setText("OK لتحديد/إلغاء النادي   ·   لا تختر شيئًا = كل الأندية");
        hint.setTextColor(0xFF8A7B61);
        hint.setTextSize(13);
        hint.setTypeface(face);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-2, -2);
        hintLp.topMargin = dp(4);
        hintLp.bottomMargin = dp(18);
        content.addView(hint, hintLp);

        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list, new android.widget.FrameLayout.LayoutParams(-1, -2));

        setContentView(root);

        List<String> cached = cachedClubs();
        if (!cached.isEmpty()) {
            clubs.addAll(cached);
            render();
        } else {
            loading();
            loadFromApi();
        }
    }

    private String compName(int id) {
        for (int i = 0; i < SportsSettings.COMPS.length; i++) {
            if (SportsSettings.COMPS[i] == id) {
                return SportsSettings.COMP_NAMES[i];
            }
        }
        return "الدوري";
    }

    private String cacheKey() {
        return "clubs_list_" + comp;
    }

    private List<String> cachedClubs() {
        List<String> out = new ArrayList<>();
        String raw = getSharedPreferences(SportsSettings.PREFS, MODE_PRIVATE)
                .getString(cacheKey(), "");
        if (raw == null || raw.isEmpty()) {
            return out;
        }
        for (String part : raw.split("\\|")) {
            if (!part.trim().isEmpty()) {
                out.add(part.trim());
            }
        }
        return out;
    }

    private void loading() {
        list.removeAllViews();
        TextView tv = new TextView(this);
        tv.setText("جاري جلب الأندية…");
        tv.setTextColor(0xFF9A8B70);
        tv.setTextSize(18);
        tv.setTypeface(face);
        list.addView(tv);
    }

    private void loadFromApi() {
        new Thread(() -> {
            List<String> fetched = new ArrayList<>();
            try {
                String url = "https://webws.365scores.com/web/standings/?appTypeId=5&langId=27"
                        + "&timezoneName=Asia/Riyadh&userCountryId=174&competitions=" + comp;
                JSONObject root = new JSONObject(MainActivity.httpGet(url));
                JSONArray standings = root.optJSONArray("standings");
                for (int i = 0; standings != null && i < standings.length(); i++) {
                    JSONArray rows = standings.optJSONObject(i) == null ? null
                            : standings.optJSONObject(i).optJSONArray("rows");
                    for (int j = 0; rows != null && j < rows.length(); j++) {
                        JSONObject competitor = rows.optJSONObject(j) == null ? null
                                : rows.optJSONObject(j).optJSONObject("competitor");
                        String name = competitor == null ? "" : competitor.optString("name", "");
                        if (!name.isEmpty() && !fetched.contains(name)) {
                            fetched.add(name);
                        }
                    }
                }
            } catch (Exception e) {
                android.util.Log.i("SPORTS", "clubs fetch failed: " + e);
            }
            final List<String> result = fetched;
            runOnUiThread(() -> {
                clubs.clear();
                clubs.addAll(result);
                if (!result.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    for (String n : result) {
                        if (sb.length() > 0) {
                            sb.append('|');
                        }
                        sb.append(n);
                    }
                    getSharedPreferences(SportsSettings.PREFS, MODE_PRIVATE).edit()
                            .putString(cacheKey(), sb.toString()).apply();
                }
                render();
            });
        }).start();
    }

    private void render() {
        list.removeAllViews();
        List<String> chosen = SportsSettings.clubs(this, comp);
        for (String club : clubs) {
            TextView row = new TextView(this);
            boolean on = chosen.contains(club);
            row.setText((on ? "✓  " : "     ") + club);
            row.setTextSize(19);
            row.setTypeface(face);
            row.setTextColor(on ? 0xFFE9C77F : 0xFFCFC2A9);
            row.setPadding(dp(24), dp(12), dp(24), dp(12));
            row.setBackgroundResource(R.drawable.option_row_bg);
            row.setFocusable(true);
            row.setClickable(true);
            row.setGravity(Gravity.RIGHT);
            row.setOnClickListener(v -> toggle(club));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.bottomMargin = dp(8);
            list.addView(row, lp);
        }

        TextView clear = new TextView(this);
        clear.setText("إظهار كل الأندية");
        clear.setTextSize(17);
        clear.setTypeface(face);
        clear.setTextColor(0xFF9A8B70);
        clear.setPadding(dp(24), dp(12), dp(24), dp(12));
        clear.setBackgroundResource(R.drawable.option_row_bg);
        clear.setFocusable(true);
        clear.setClickable(true);
        clear.setGravity(Gravity.RIGHT);
        clear.setOnClickListener(v -> {
            SportsSettings.setClubs(this, comp, new ArrayList<>());
            render();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        list.addView(clear, lp);

        if (list.getChildCount() > 0) {
            list.getChildAt(0).requestFocus();
        }
    }

    private void toggle(String club) {
        List<String> chosen = new ArrayList<>(SportsSettings.clubs(this, comp));
        if (chosen.contains(club)) {
            chosen.remove(club);
        } else {
            chosen.add(club);
        }
        SportsSettings.setClubs(this, comp, chosen);
        render();
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
