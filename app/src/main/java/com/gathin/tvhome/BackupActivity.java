package com.gathin.tvhome;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

/**
 * نسخة احتياطية للإعدادات: تصدير ملف JSON واسترجاعه.
 */
public class BackupActivity extends Activity {

    private static final int REQ_EXPORT = 11;
    private static final int REQ_IMPORT = 12;
    private static final String[] STORES = {"home_ui", "home_info"};
    /** مفاتيح وقتية لا تُنقل. */
    private static final String[] SKIP = {"word_day", "word_v1", "word_v2", "word_t1", "word_t2",
            "word_ref", "word_hadith_text", "word_hadith_ref", "prayer_day", "bg_hour", "bg_slot", "bg_idx"};

    private Typeface face;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        face = Typeface.createFromAsset(getAssets(), "fonts/tajawal.ttf");

        FrameLayout root = new FrameLayout(this);
        View bg = new View(this);
        bg.setBackgroundColor(0xFF0A0704);
        root.addView(bg, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(64), dp(40), dp(64), dp(32));
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));

        TextView title = new TextView(this);
        title.setText("النسخة الاحتياطية");
        title.setTextColor(0xFFF3E4C8);
        title.setTextSize(30);
        title.setTypeface(face);
        content.addView(title);

        status = new TextView(this);
        status.setText("تحفظ إعدادات الشاشة (الخط، الحجم، الخلفية، الأذان، الورد، المباريات).");
        status.setTextColor(0xFF9A8B70);
        status.setTextSize(14);
        status.setTypeface(face);
        status.setPadding(0, dp(8), 0, dp(20));
        content.addView(status);

        content.addView(row("تصدير نسخة", v -> export()));
        content.addView(row("استرجاع نسخة", v -> importBackup()));

        setContentView(root);
    }

    private View row(String label, View.OnClickListener click) {
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextSize(22);
        tv.setTextColor(0xFFE9C77F);
        tv.setTypeface(face);
        tv.setGravity(Gravity.RIGHT);
        tv.setPadding(dp(24), dp(16), dp(24), dp(16));
        tv.setBackgroundResource(R.drawable.option_row_bg);
        tv.setFocusable(true);
        tv.setClickable(true);
        tv.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(10);
        tv.setLayoutParams(lp);
        return tv;
    }

    private void export() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, "tv248-backup.json");
        startActivityForResult(i, REQ_EXPORT);
    }

    private void importBackup() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        startActivityForResult(i, REQ_IMPORT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        try {
            if (requestCode == REQ_EXPORT) {
                write(uri);
                status.setText("تم حفظ النسخة ✓");
            } else if (requestCode == REQ_IMPORT) {
                read(uri);
                status.setText("تم الاسترجاع ✓ — أعد تشغيل الشاشة ليُطبَّق.");
            }
        } catch (Exception e) {
            status.setText("فشل: " + e.getClass().getSimpleName());
        }
    }

    private void write(Uri uri) throws Exception {
        JSONObject all = new JSONObject();
        for (String store : STORES) {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, ?> e : getSharedPreferences(store, MODE_PRIVATE).getAll().entrySet()) {
                if (skip(e.getKey())) {
                    continue;
                }
                obj.put(e.getKey(), String.valueOf(e.getValue()));
            }
            all.put(store, obj);
        }
        OutputStream out = getContentResolver().openOutputStream(uri);
        if (out == null) {
            throw new IllegalStateException("no stream");
        }
        out.write(all.toString().getBytes("UTF-8"));
        out.close();
    }

    private void read(Uri uri) throws Exception {
        InputStream in = getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new IllegalStateException("no stream");
        }
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            bos.write(buf, 0, n);
        }
        in.close();

        JSONObject all = new JSONObject(new String(bos.toByteArray(), "UTF-8"));
        for (String store : STORES) {
            JSONObject obj = all.optJSONObject(store);
            if (obj == null) {
                continue;
            }
            SharedPreferences.Editor ed = getSharedPreferences(store, MODE_PRIVATE).edit();
            java.util.Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                String v = obj.optString(k, "");
                if ("true".equals(v) || "false".equals(v)) {
                    ed.putBoolean(k, Boolean.parseBoolean(v));
                } else {
                    try {
                        ed.putInt(k, Integer.parseInt(v));
                    } catch (Exception e) {
                        ed.putString(k, v);
                    }
                }
            }
            ed.apply();
        }
    }

    private boolean skip(String k) {
        for (String s : SKIP) {
            if (s.equals(k) || k.startsWith("prayer_at_") || k.startsWith("adhan_") || k.startsWith("clubs_list_")) {
                return true;
            }
        }
        return false;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
