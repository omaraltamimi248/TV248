package com.gathin.tvhome;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class AdhanActivity$$ExternalSyntheticLambda0 implements Runnable {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ AdhanActivity f$0;

    public /* synthetic */ AdhanActivity$$ExternalSyntheticLambda0(AdhanActivity adhanActivity, int i) {
        this.$r8$classId = i;
        this.f$0 = adhanActivity;
    }

    @Override // java.lang.Runnable
    public final void run() {
        AdhanActivity adhanActivity = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                adhanActivity.finish();
                break;
            default:
                int i = AdhanActivity.$r8$clinit;
                adhanActivity.playAdhan();
                break;
        }
    }
}
