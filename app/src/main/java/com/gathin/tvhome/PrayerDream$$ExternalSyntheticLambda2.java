package com.gathin.tvhome;

import android.content.ContextWrapper;
import android.media.MediaPlayer;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class PrayerDream$$ExternalSyntheticLambda2 implements MediaPlayer.OnErrorListener {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ ContextWrapper f$0;

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda2(ContextWrapper contextWrapper, int i) {
        this.$r8$classId = i;
        this.f$0 = contextWrapper;
    }

    @Override // android.media.MediaPlayer.OnErrorListener
    public final boolean onError(MediaPlayer mediaPlayer, int i, int i2) {
        ContextWrapper contextWrapper = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                String[][] strArr = PrayerDream.PRAYERS;
                ((PrayerDream) contextWrapper).releaseAudioPlayer(mediaPlayer);
                break;
            default:
                int i3 = AdhanActivity.$r8$clinit;
                AdhanActivity adhanActivity = (AdhanActivity) contextWrapper;
                adhanActivity.getClass();
                Log.i("ADHAN", "onError what=" + i + " extra=" + i2 + " attempt=" + adhanActivity.attempts);
                MediaPlayer mediaPlayer2 = adhanActivity.player;
                if (mediaPlayer2 != null) {
                    try {
                        mediaPlayer2.reset();
                        break;
                    } catch (Exception unused) {
                    }
                    try {
                        adhanActivity.player.release();
                        break;
                    } catch (Exception unused2) {
                    }
                    adhanActivity.player = null;
                }
                if (adhanActivity.attempts < 2) {
                    adhanActivity.handler.postDelayed(new AdhanActivity$$ExternalSyntheticLambda0(adhanActivity, 1), 700L);
                }
                break;
        }
        return true;
    }
}
