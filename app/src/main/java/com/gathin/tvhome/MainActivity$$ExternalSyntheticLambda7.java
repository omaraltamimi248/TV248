package com.gathin.tvhome;

import android.content.Intent;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class MainActivity$$ExternalSyntheticLambda7 implements View.OnClickListener {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ MainActivity f$0;

    public /* synthetic */ MainActivity$$ExternalSyntheticLambda7(MainActivity mainActivity, int i) {
        this.$r8$classId = i;
        this.f$0 = mainActivity;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        MainActivity mainActivity = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                int i = MainActivity.COLUMNS;
                mainActivity.getClass();
                mainActivity.startActivity(new Intent(mainActivity, (Class<?>) HomeOptionsActivity.class));
                break;
            default:
                int i2 = MainActivity.COLUMNS;
                mainActivity.getClass();
                mainActivity.startActivity(new Intent(mainActivity, (Class<?>) HomeOptionsActivity.class));
                break;
        }
    }
}
