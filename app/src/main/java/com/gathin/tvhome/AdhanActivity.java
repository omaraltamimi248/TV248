package com.gathin.tvhome;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewPropertyAnimator;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Random;

/* JADX INFO: loaded from: classes.dex */
public class AdhanActivity extends Activity {
    public static final /* synthetic */ int $r8$clinit = 0;
    public int attempts;
    public TextView cancelButton;
    public final Handler handler = new Handler(Looper.getMainLooper());
    public MediaPlayer player;
    public boolean test;

    /* JADX INFO: renamed from: com.gathin.tvhome.AdhanActivity$1, reason: invalid class name */
    public final class AnonymousClass1 implements Runnable {
        public final /* synthetic */ int $r8$classId;
        public final /* synthetic */ Object this$0;
        public final /* synthetic */ Object val$badge;

        public /* synthetic */ AnonymousClass1(Object obj, Object obj2, int i) {
            this.$r8$classId = i;
            this.this$0 = obj;
            this.val$badge = obj2;
        }

        @Override // java.lang.Runnable
        public final void run() {
            TextView textView = (TextView) this.val$badge;
            AdhanActivity adhanActivity = (AdhanActivity) this.this$0;
            MediaPlayer mediaPlayer = adhanActivity.player;
            if (mediaPlayer != null) {
                try {
                    int currentPosition = mediaPlayer.getCurrentPosition() / 1000;
                    int duration = adhanActivity.player.getDuration() / 1000;
                    textView.setText("\u266a \u0627\u0644\u0635\u0648\u062a \u064a\u0634\u062a\u063a\u0644 \u00b7 " + (currentPosition / 60) + ":" + String.format("%02d", Integer.valueOf(currentPosition % 60)) + " / " + (duration / 60) + ":" + String.format("%02d", Integer.valueOf(duration % 60)));
                } catch (Exception unused) {
                    textView.setText("\u266a \u0627\u0644\u0635\u0648\u062a \u064a\u0634\u062a\u063a\u0644\u2026");
                }
            }
            adhanActivity.handler.postDelayed(this, 1000L);
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public final boolean dispatchKeyEvent(KeyEvent keyEvent) {
        TextView textView;
        if (keyEvent.getAction() != 0) {
            if (this.test) {
                return super.dispatchKeyEvent(keyEvent);
            }
            return true;
        }
        int keyCode = keyEvent.getKeyCode();
        if ((keyCode == 23 || keyCode == 66 || keyCode == 160) && (textView = this.cancelButton) != null) {
            textView.performClick();
            return true;
        }
        if (this.test) {
            Log.i("ADHAN", "key dismiss code=" + keyCode);
            finish();
        }
        return true;
    }

    public final int dp(int i) {
        return Math.round(i * getResources().getDisplayMetrics().density);
    }

    @Override // android.app.Activity
    public final void onBackPressed() {
        if (this.test) {
            finish();
        }
    }

    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        int i;
        super.onCreate(bundle);
        getWindow().addFlags(128);
        this.test = getIntent().getBooleanExtra("test", false);
        int intExtra = getIntent().getIntExtra("style", -1);
        if (intExtra < 0) {
            int i2 = WordOfDay.prefs(this).getInt("adhan", 7);
            intExtra = i2 < 0 ? 0 : Math.min(i2, 7);
        }
        if (intExtra >= 7) {
            intExtra = new Random().nextInt(7);
        }
        if (intExtra == 0) {
            i = R.layout.adhan_mecca;
        } else if (intExtra == 1) {
            i = R.layout.adhan_madinah;
        } else if (intExtra == 2) {
            i = R.layout.adhan_hail;
        } else if (intExtra == 3) {
            i = R.layout.adhan_jaloud;
        } else if (intExtra == 4) {
            i = R.layout.adhan_adi;
        } else {
            i = intExtra == 5 ? R.layout.adhan_mutlaq : R.layout.adhan_kingfahd;
        }
        setContentView(i);
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getAssets(), "fonts/thmanyah.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(getAssets(), "fonts/aref.ttf");
        String stringExtra = getIntent().getStringExtra("prayer");
        if (stringExtra == null || stringExtra.isEmpty()) {
            stringExtra = "المغرب";
        }
        String stringExtra2 = getIntent().getStringExtra("time");
        if (stringExtra2 == null) {
            stringExtra2 = "";
        }
        TextView textView = (TextView) findViewById(R.id.adhanPrayer);
        TextView textView2 = (TextView) findViewById(R.id.adhanWhen);
        TextView textView3 = (TextView) findViewById(R.id.adhanTime);
        TextView textView4 = (TextView) findViewById(R.id.adhanWords);
        TextView textView5 = (TextView) findViewById(R.id.adhanPlace);
        if (textView != null) {
            textView.setText(stringExtra);
            textView.setTypeface(typefaceCreateFromAsset2);
        }
        if (textView3 != null) {
            textView3.setText(stringExtra2);
            textView3.setTypeface(typefaceCreateFromAsset);
        }
        if (textView2 != null) {
            textView2.setTypeface(typefaceCreateFromAsset);
        }
        if (textView4 != null) {
            textView4.setTypeface(typefaceCreateFromAsset);
        }
        if (textView5 != null) {
            textView5.setTypeface(typefaceCreateFromAsset2);
        }
        TextView textView6 = new TextView(this);
        this.cancelButton = textView6;
        textView6.setText("إلغاء");
        this.cancelButton.setTextColor(-793400);
        this.cancelButton.setTextSize(15.0f);
        this.cancelButton.setTypeface(typefaceCreateFromAsset2);
        this.cancelButton.setGravity(17);
        this.cancelButton.setPadding(dp(26), dp(10), dp(26), dp(10));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-1728053248);
        gradientDrawable.setCornerRadius(dp(999));
        gradientDrawable.setStroke(dp(1), -1713324410);
        this.cancelButton.setBackground(gradientDrawable);
        this.cancelButton.setFocusable(true);
        this.cancelButton.setClickable(true);
        this.cancelButton.setOnClickListener(new AdhanActivity$$ExternalSyntheticLambda5(this, 0));
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2, 8388693);
        layoutParams.setMargins(0, 0, dp(48), dp(36));
        ((ViewGroup) findViewById(android.R.id.content)).addView(this.cancelButton, layoutParams);
        this.cancelButton.requestFocus();
        playAdhan();
        Log.i("ADHAN", "started test=" + this.test);
        boolean z = this.test;
        Handler handler = this.handler;
        if (z) {
            Toast.makeText(this, "تجربة الأذان تشتغل · أي زر يوقفها", 1).show();
            TextView textView7 = new TextView(this);
            textView7.setTextColor(-1456257);
            textView7.setTextSize(14.0f);
            textView7.setTypeface(typefaceCreateFromAsset);
            textView7.setText("♪ الصوت يشتغل…");
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-2, -2, 81);
            layoutParams2.bottomMargin = Math.round(getResources().getDisplayMetrics().density * 26.0f);
            ((ViewGroup) findViewById(android.R.id.content)).addView(textView7, layoutParams2);
            handler.post(new AnonymousClass1(this, textView7, 0));
        }
        handler.postDelayed(new AdhanActivity$$ExternalSyntheticLambda0(this, 0), 1200000L);
    }

    @Override // android.app.Activity
    public final void onDestroy() {
        super.onDestroy();
        Log.i("ADHAN", "onDestroy");
        this.handler.removeCallbacksAndMessages(null);
        MediaPlayer mediaPlayer = this.player;
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    this.player.stop();
                }
            } catch (Exception unused) {
            }
            this.player.release();
            this.player = null;
        }
    }

    /* JADX WARN: Code duplicated, block: B:51:0x00d2 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public final void playAdhan() {
        this.attempts++;
        AudioManager audioManager = (AudioManager) getSystemService("audio");
        try {
            MediaPlayer mediaPlayer = new MediaPlayer();
            this.player = mediaPlayer;
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(2).build());
            File file = new File(getCacheDir(), "adhan_makki.mp3");
            if (!file.exists() || file.length() < 1000000) {
                InputStream inputStreamOpenRawResource = getResources().openRawResource(R.raw.adhan_makki);
                try {
                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                    try {
                        byte[] bArr = new byte[65536];
                        while (true) {
                            int i = inputStreamOpenRawResource.read(bArr);
                            if (i <= 0) {
                                break;
                            }
                            fileOutputStream.write(bArr, 0, i);
                        }
                    } finally {
                        fileOutputStream.close();
                    }
                } finally {
                    inputStreamOpenRawResource.close();
                }
            }
            Log.i("ADHAN", "clip len=" + file.length() + " path=" + file.getAbsolutePath());
            this.player.setDataSource(file.getAbsolutePath());
            this.player.setOnPreparedListener(new AdhanActivity$$ExternalSyntheticLambda1(audioManager));
            this.player.setOnCompletionListener(new PrayerDream$$ExternalSyntheticLambda1(this, 1));
            this.player.setOnErrorListener(new PrayerDream$$ExternalSyntheticLambda2(this, 1));
            this.player.prepareAsync();
        } catch (Exception e) {
            Log.i("ADHAN", "setup failed attempt=" + this.attempts + " " + e);
            MediaPlayer mediaPlayer2 = this.player;
            if (mediaPlayer2 != null) {
                try {
                    mediaPlayer2.reset();
                } catch (Exception unused) {
                }
                try {
                    this.player.release();
                } catch (Exception unused2) {
                }
                this.player = null;
            }
            if (this.attempts < 2) {
                this.handler.postDelayed(new AdhanActivity$$ExternalSyntheticLambda0(this, 1), 700L);
            }
        }
    }
}
