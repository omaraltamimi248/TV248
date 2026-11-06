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
    @Override // android.content.BroadcastReceiver
    public final void onReceive(Context context, Intent intent) {
        if (intent == null) {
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
