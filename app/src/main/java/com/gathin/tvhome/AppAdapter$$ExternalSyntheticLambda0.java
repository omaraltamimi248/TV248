package com.gathin.tvhome;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class AppAdapter$$ExternalSyntheticLambda0 implements View.OnClickListener {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ Object f$0;
    public final /* synthetic */ Object f$1;

    public /* synthetic */ AppAdapter$$ExternalSyntheticLambda0(HomeAppsActivity homeAppsActivity, String str, TextView textView) {
        this.$r8$classId = 1;
        this.f$0 = homeAppsActivity;
        this.f$1 = str;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        Object obj = this.f$1;
        Object obj2 = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                AppAdapter appAdapter = (AppAdapter) obj2;
                appAdapter.getClass();
                AppAdapter.Entry entry = (AppAdapter.Entry) obj;
                ComponentName componentName = entry.component;
                Context context = appAdapter.ctx;
                if (componentName.equals(new ComponentName(context, (Class<?>) HomeSettingsActivity.class))) {
                    context.startActivity(new Intent(context, (Class<?>) HomeSettingsActivity.class).addFlags(268435456));
                } else {
                    try {
                        context.startActivity(new Intent("android.intent.action.MAIN").addCategory("android.intent.category.LEANBACK_LAUNCHER").setComponent(entry.component).addFlags(270532608));
                    } catch (Exception unused) {
                        Toast.makeText(context, context.getString(R.string.cant_open, entry.label), 0).show();
                        return;
                    }
                }
                break;
            case 1:
                char[] cArr = HomeAppsActivity.AR;
                ((HomeAppsActivity) obj2).toggle((String) obj);
                break;
            case 2:
                String[] strArr = HomeOptionsActivity.BG_NAMES;
                ((HomeOptionsActivity) obj2).getClass();
                HomeOptionsActivity.Row row = (HomeOptionsActivity.Row) obj;
                if (row.values != null) {
                    HomeOptionsActivity.cycle(row, 1);
                }
                break;
            default:
                int i = MainActivity.COLUMNS;
                MainActivity mainActivity = (MainActivity) obj2;
                Intent launchIntentForPackage = mainActivity.getPackageManager().getLaunchIntentForPackage((String) obj);
                if (launchIntentForPackage != null) {
                    launchIntentForPackage.addFlags(268435456);
                    try {
                        mainActivity.startActivity(launchIntentForPackage);
                    } catch (Exception unused2) {
                        return;
                    }
                    break;
                }
                break;
        }
    }

    public /* synthetic */ AppAdapter$$ExternalSyntheticLambda0(Object obj, Object obj2, int i) {
        this.$r8$classId = i;
        this.f$0 = obj;
        this.f$1 = obj2;
    }
}
