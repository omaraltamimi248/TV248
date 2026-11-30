package com.gathin.tvhome;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * مهمة منتصف الليل: تجلب مواقيت اليوم وتجدول أذان الفجر وبقية الصلوات
 * حتى لو كانت الشاشة نائمة أو التطبيق مغلقًا — وبذلك لا يسقط أذان الفجر.
 */
public class DailyRefreshReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        final PendingResult pending = goAsync();
        final Context app = context.getApplicationContext();
        new Thread(() -> {
            try {
                WordOfDay.fetchTimesHeadless(app);
                WordOfDay.schedule(app);
            } catch (Exception e) {
                android.util.Log.i("ADHAN", "daily refresh failed: " + e);
            } finally {
                WordOfDay.scheduleDailyRefresh(app);
                pending.finish();
            }
        }).start();
    }
}
