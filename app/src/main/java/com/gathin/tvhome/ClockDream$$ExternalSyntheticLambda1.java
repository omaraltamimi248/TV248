package com.gathin.tvhome;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class ClockDream$$ExternalSyntheticLambda1 implements Runnable {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ ClockDream f$0;

    public /* synthetic */ ClockDream$$ExternalSyntheticLambda1(ClockDream clockDream, int i) {
        this.$r8$classId = i;
        this.f$0 = clockDream;
    }

    @Override // java.lang.Runnable
    public final void run() {
        ClockDream clockDream = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                int[] iArr = ClockDream.PALETTE;
                clockDream.placeClock();
                clockDream.content.animate().alpha(1.0f).setDuration(1200L).start();
                break;
            default:
                int[] iArr2 = ClockDream.PALETTE;
                clockDream.placeClock();
                clockDream.content.animate().alpha(1.0f).setDuration(1200L).start();
                break;
        }
    }
}
