package com.gathin.tvhome;

import android.media.AudioManager;
import android.media.MediaPlayer;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class AdhanActivity$$ExternalSyntheticLambda1 implements MediaPlayer.OnPreparedListener {
    public final /* synthetic */ AudioManager f$0;

    public /* synthetic */ AdhanActivity$$ExternalSyntheticLambda1(AudioManager audioManager) {
        this.f$0 = audioManager;
    }

    @Override // android.media.MediaPlayer.OnPreparedListener
    public final void onPrepared(MediaPlayer mediaPlayer) {
        int i = AdhanActivity.$r8$clinit;
        AudioManager audioManager = this.f$0;
        if (audioManager != null) {
            try {
                audioManager.requestAudioFocus(null, 3, 1);
            } catch (Exception unused) {
            }
        }
        mediaPlayer.start();
    }
}
