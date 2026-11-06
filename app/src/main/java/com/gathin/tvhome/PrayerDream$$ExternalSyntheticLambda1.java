package com.gathin.tvhome;

import android.content.ContextWrapper;
import android.media.MediaPlayer;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class PrayerDream$$ExternalSyntheticLambda1 implements MediaPlayer.OnCompletionListener {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ ContextWrapper f$0;

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda1(ContextWrapper contextWrapper, int i) {
        this.$r8$classId = i;
        this.f$0 = contextWrapper;
    }

    @Override // android.media.MediaPlayer.OnCompletionListener
    public final void onCompletion(MediaPlayer mediaPlayer) {
        ContextWrapper contextWrapper = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                String[][] strArr = PrayerDream.PRAYERS;
                ((PrayerDream) contextWrapper).releaseAudioPlayer(mediaPlayer);
                break;
            default:
                int i = AdhanActivity.$r8$clinit;
                AdhanActivity adhanActivity = (AdhanActivity) contextWrapper;
                adhanActivity.getClass();
                Log.i("ADHAN", "onCompletion pos=" + mediaPlayer.getCurrentPosition() + " dur=" + mediaPlayer.getDuration());
                adhanActivity.finish();
                break;
        }
    }
}
