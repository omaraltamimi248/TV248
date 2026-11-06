package com.gathin.tvhome;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class HomeOptionsActivity$$ExternalSyntheticLambda1 implements Runnable {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ HomeOptionsActivity f$0;

    public /* synthetic */ HomeOptionsActivity$$ExternalSyntheticLambda1(HomeOptionsActivity homeOptionsActivity, int i) {
        this.$r8$classId = i;
        this.f$0 = homeOptionsActivity;
    }

    @Override // java.lang.Runnable
    public final void run() {
        HomeOptionsActivity homeOptionsActivity = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                String[] strArr = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                homeOptionsActivity.startActivity(new Intent("android.settings.SETTINGS"));
                break;
            case 1:
                String[] strArr2 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                Intent intent = new Intent(homeOptionsActivity, (Class<?>) MainActivity.class);
                intent.putExtra("test_word", true);
                intent.addFlags(603979776);
                homeOptionsActivity.startActivity(intent);
                break;
            case 2:
                String[] strArr3 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                homeOptionsActivity.startActivity(new Intent(homeOptionsActivity, (Class<?>) HomeAppsActivity.class));
                break;
            case 3:
                String[] strArr4 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                homeOptionsActivity.startActivity(new Intent("android.settings.WIFI_SETTINGS"));
                break;
            case 4:
                String[] strArr5 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getSharedPreferences("home_ui", 0).edit().putInt("font", 0).putInt("size", 1).putInt("bg", -1).putBoolean("clock24", false).apply();
                for (Object o : homeOptionsActivity.rows) {
                    HomeOptionsActivity.Row row = (HomeOptionsActivity.Row) o;
                    if (row.values != null) {
                        View childAt = row.view.getChildAt(0);
                        String string = childAt instanceof TextView ? ((TextView) childAt).getText().toString() : "";
                        if ("الخط العربي".equals(string)) {
                            row.index = WordOfDay.font(homeOptionsActivity);
                        } else if ("حجم الخط".equals(string)) {
                            row.index = WordOfDay.size(homeOptionsActivity);
                        } else if ("الخلفية".equals(string)) {
                            row.index = homeOptionsActivity.getSharedPreferences("home_ui", 0).getInt("bg", -1) + 1;
                        } else if ("صيغة الوقت".equals(string)) {
                            row.index = homeOptionsActivity.getSharedPreferences("home_ui", 0).getBoolean("clock24", false) ? 1 : 0;
                        }
                        row.show();
                    }
                }
                homeOptionsActivity.applyBackground(homeOptionsActivity.getSharedPreferences("home_ui", 0).getInt("bg", -1));
                homeOptionsActivity.refreshPreview();
                Toast.makeText(homeOptionsActivity, "رجعت الإعدادات الافتراضية", 0).show();
                break;
            case 5:
                ArrayList arrayList = homeOptionsActivity.rows;
                if (!arrayList.isEmpty()) {
                    ((HomeOptionsActivity.Row) arrayList.get(0)).view.requestFocus();
                }
                break;
            case 6:
                String[] strArr6 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                homeOptionsActivity.startActivity(new Intent(homeOptionsActivity, (Class<?>) AdhanActivity.class).putExtra("style", -1).putExtra("test", true).putExtra("prayer", "المغرب").putExtra("time", "٥:٣٧ م"));
                break;
            default:
                String[] strArr7 = HomeOptionsActivity.BG_NAMES;
                homeOptionsActivity.getClass();
                Intent intent2 = new Intent(homeOptionsActivity, (Class<?>) MainActivity.class);
                intent2.putExtra("test_alert", true);
                intent2.addFlags(603979776);
                homeOptionsActivity.startActivity(intent2);
                break;
        }
    }
}
