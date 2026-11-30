package com.gathin.tvhome;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class AdhanAlarmReceiver extends BroadcastReceiver {
    /** تنبيه قبل الأذان: إشعار بنغمة قصيرة بدون شاشة كاملة. */
    private void preAdhan(Context context, Intent intent) {
        int index = intent.getIntExtra("index", -1);
        String name = intent.getStringExtra("name");
        String time = intent.getStringExtra("time");
        if (name == null) {
            name = "الصلاة";
        }
        NotificationManager nm = (NotificationManager) context.getSystemService("notification");
        if (nm == null) {
            return;
        }
        android.net.Uri sound = android.net.Uri.parse("android.resource://" + context.getPackageName() + "/" + R.raw.chime);
        NotificationChannel ch = new NotificationChannel("pre_adhan", "تنبيه قبل الأذان", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("نغمة قصيرة قبل دخول وقت الصلاة");
        ch.setSound(sound, new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
        nm.createNotificationChannel(ch);
        Intent open = new Intent(context, (Class<?>) MainActivity.class).addFlags(335544320);
        PendingIntent pi = PendingIntent.getActivity(context, index + 900, open, 201326592);
        Notification.Builder b = new Notification.Builder(context, "pre_adhan");
        b.setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("بعد قليل · صلاة " + name)
                .setContentText(time == null ? "" : time)
                .setAutoCancel(true)
                .setContentIntent(pi);
        try {
            nm.notify(index + 950, b.build());
        } catch (Exception ignored) {
        }
    }

    @Override // android.content.BroadcastReceiver
    public final void onReceive(Context context, Intent intent) {
        if (intent == null) {
            return;
        }
        if ("com.gathin.tvhome.ADHAN_PRE".equals(intent.getAction())) {
            preAdhan(context, intent);
            return;
        }
        int intExtra = intent.getIntExtra("index", -1);
        String stringExtra = intent.getStringExtra("name");
        String stringExtra2 = intent.getStringExtra("time");
        if (stringExtra == null) {
            stringExtra = "الصلاة";
        }
        if (stringExtra2 == null) {
            stringExtra2 = "";
        }
        if (intExtra >= 0) {
            String str = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
            SharedPreferences sharedPreferences = context.getSharedPreferences("home_info", 0);
            String str2 = "adhan_" + intExtra + "_" + str;
            if (sharedPreferences.getBoolean(str2, false)) {
                return;
            } else {
                sharedPreferences.edit().putBoolean(str2, true).apply();
            }
        }
        Intent intentAddFlags = new Intent(context, (Class<?>) AdhanActivity.class).putExtra("prayer", stringExtra).putExtra("time", stringExtra2).putExtra("style", -1).addFlags(335544320);
        PendingIntent activity = PendingIntent.getActivity(context, Math.max(intExtra, 0) + 500, intentAddFlags, 201326592);
        NotificationManager notificationManager = (NotificationManager) context.getSystemService("notification");
        if (notificationManager != null) {
            NotificationChannel notificationChannel = new NotificationChannel("adhan", "الأذان", 4);
            notificationChannel.setDescription("شاشة الأذان عند دخول الوقت");
            notificationChannel.setLockscreenVisibility(1);
            notificationChannel.setSound(null, null);
            notificationManager.createNotificationChannel(notificationChannel);
            Notification.Builder builder = new Notification.Builder(context, "adhan");
            builder.setSmallIcon(R.mipmap.ic_launcher).setContentTitle("حان الآن وقت صلاة ".concat(stringExtra)).setContentText(stringExtra2).setCategory("alarm").setPriority(2).setAutoCancel(true).setOngoing(false).setFullScreenIntent(activity, true).setContentIntent(activity);
            try {
                notificationManager.notify(Math.max(intExtra, 0) + 700, builder.build());
            } catch (Exception unused) {
            }
        }
        try {
            context.startActivity(intentAddFlags);
        } catch (Exception unused2) {
        }
    }
}
