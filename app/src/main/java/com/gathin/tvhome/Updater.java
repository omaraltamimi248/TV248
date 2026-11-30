package com.gathin.tvhome;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.core.content.FileProvider;

import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * تحديث التطبيق: يقرأ update.json من المستودع، ويحمّل الـAPK ويثبّته.
 */
public final class Updater {

    private static final String META_URL =
            "https://raw.githubusercontent.com/omaraltamimi248/TV248/main/update.json";

    public interface Callback {
        void onResult(boolean available, String versionName, String apkUrl, String error);
    }

    private Updater() {
    }

    public static int currentVersionCode(Context c) {
        try {
            PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            return (int) (pi.versionCode & 0x7fffffff);
        } catch (Exception e) {
            return 0;
        }
    }

    public static void checkAsync(Context context, Callback cb) {
        Context app = context.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            String ver = null;
            String url = null;
            String err = null;
            boolean available = false;
            try {
                JSONObject meta = new JSONObject(httpGet(META_URL));
                int code = meta.optInt("versionCode", 0);
                ver = meta.optString("versionName", "");
                url = meta.optString("apk", "");
                available = code > currentVersionCode(app) && !url.isEmpty();
            } catch (Exception e) {
                err = e.getClass().getSimpleName();
            }
            final String fVer = ver;
            final String fUrl = url;
            final String fErr = err;
            final boolean fAvail = available;
            main.post(() -> cb.onResult(fAvail, fVer, fUrl, fErr));
        }).start();
    }

    /** يحمّل الـAPK ثم يفتح شاشة التثبيت. */
    public static void downloadAndInstall(Activity activity, String apkUrl) {
        new Thread(() -> {
            File out = new File(activity.getCacheDir(), "tv248-update.apk");
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(apkUrl).openConnection();
                c.setConnectTimeout(20000);
                c.setReadTimeout(60000);
                c.setInstanceFollowRedirects(true);
                c.setRequestProperty("User-Agent", "TV248-updater");
                InputStream in = c.getInputStream();
                FileOutputStream fos = new FileOutputStream(out);
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) {
                    fos.write(buf, 0, n);
                }
                in.close();
                fos.close();
                activity.runOnUiThread(() -> install(activity, out));
            } catch (Exception e) {
                Log.i("UPDATE", "download failed: " + e);
                activity.runOnUiThread(() -> android.widget.Toast
                        .makeText(activity, "تعذّر تحميل التحديث", android.widget.Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private static void install(Activity activity, File apk) {
        Uri uri = FileProvider.getUriForFile(activity, activity.getPackageName() + ".files", apk);
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            activity.startActivity(i);
        } catch (Exception e) {
            android.widget.Toast.makeText(activity, "فعّل «تثبيت تطبيقات غير معروفة» لهذا التطبيق أولًا",
                    android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private static String httpGet(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(12000);
        c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent", "TV248-updater");
        InputStream in = c.getInputStream();
        java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) {
            bos.write(buf, 0, n);
        }
        in.close();
        c.disconnect();
        return new String(bos.toByteArray(), "UTF-8");
    }
}
