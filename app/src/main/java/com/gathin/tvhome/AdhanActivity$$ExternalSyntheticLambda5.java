package com.gathin.tvhome;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class AdhanActivity$$ExternalSyntheticLambda5 implements View.OnClickListener {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ Object f$0;

    public /* synthetic */ AdhanActivity$$ExternalSyntheticLambda5(Object obj, int i) {
        this.$r8$classId = i;
        this.f$0 = obj;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        Object obj = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                int i = AdhanActivity.$r8$clinit;
                ((AdhanActivity) obj).finish();
                break;
            default:
                String[] strArr = HomeOptionsActivity.BG_NAMES;
                Runnable runnable = ((HomeOptionsActivity.Row) obj).action;
                if (runnable != null) {
                    runnable.run();
                }
                break;
        }
    }
}
