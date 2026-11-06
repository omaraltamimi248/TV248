package com.gathin.tvhome;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

/* JADX INFO: loaded from: classes.dex */
public class HomeSettingsActivity extends Activity {
    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        try {
            try {
                startActivity(new Intent("android.settings.HOME_SETTINGS"));
                Toast.makeText(this, R.string.home_settings_help, 1).show();
            } catch (ActivityNotFoundException | SecurityException unused) {
                Toast.makeText(this, R.string.not_available, 1).show();
            }
        } finally {
            finish();
        }
    }
}
