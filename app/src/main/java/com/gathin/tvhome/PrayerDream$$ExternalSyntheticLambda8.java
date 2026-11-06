package com.gathin.tvhome;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class PrayerDream$$ExternalSyntheticLambda8 implements Runnable {
    public final /* synthetic */ int $r8$classId = 2;
    public final /* synthetic */ Object f$0;
    public final /* synthetic */ int f$1;
    public final /* synthetic */ Object f$2;

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda8(int i, Bitmap bitmap, ImageView imageView) {
        this.f$1 = i;
        this.f$0 = bitmap;
        this.f$2 = imageView;
    }

    @Override // java.lang.Runnable
    public final void run() {
        Object obj = this.f$2;
        Object obj2 = this.f$0;
        int i = this.f$1;
        switch (this.$r8$classId) {
            case 0:
                String[][] strArr = PrayerDream.PRAYERS;
                PrayerDream prayerDream = (PrayerDream) obj2;
                prayerDream.getClass();
                Bitmap bitmapDecodeFile = null;
                try {
                    File file = new File(prayerDream.getCacheDir(), "logo_" + i + ".png");
                    bitmapDecodeFile = file.exists() ? BitmapFactory.decodeFile(file.getAbsolutePath()) : null;
                    if (bitmapDecodeFile == null) {
                        HttpURLConnection httpURLConnection = (HttpURLConnection) new URL("https://imagecache.365scores.com/image/upload/f_png,w_120,h_120,c_limit/Competitors/" + i).openConnection();
                        httpURLConnection.setConnectTimeout(8000);
                        httpURLConnection.setReadTimeout(8000);
                        httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0");
                        try {
                            InputStream inputStream = httpURLConnection.getInputStream();
                            try {
                                bitmapDecodeFile = BitmapFactory.decodeStream(inputStream);
                                if (inputStream != null) {
                                    inputStream.close();
                                }
                                httpURLConnection.disconnect();
                                if (bitmapDecodeFile != null) {
                                    FileOutputStream fileOutputStream = new FileOutputStream(file);
                                    try {
                                        bitmapDecodeFile.compress(Bitmap.CompressFormat.PNG, 100, fileOutputStream);
                                        fileOutputStream.close();
                                    } catch (Throwable th) {
                                        try {
                                            fileOutputStream.close();
                                            break;
                                        } catch (Throwable th2) {
                                            th.addSuppressed(th2);
                                        }
                                        throw th;
                                    }
                                }
                            } catch (Throwable th3) {
                                if (inputStream != null) {
                                    try {
                                        inputStream.close();
                                    } catch (Throwable th4) {
                                        th3.addSuppressed(th4);
                                    }
                                    break;
                                }
                                throw th3;
                            }
                        } catch (Throwable th5) {
                            httpURLConnection.disconnect();
                            throw th5;
                        }
                    }
                } catch (Exception unused) {
                }
                if (bitmapDecodeFile == null) {
                    return;
                }
                prayerDream.handler.post(new PrayerDream$$ExternalSyntheticLambda8(i, bitmapDecodeFile, (ImageView) obj));
                return;
            case 1:
                MainActivity mainActivity = (MainActivity) obj2;
                AppAdapter appAdapter = mainActivity.adapter;
                String str = (String) obj;
                int i2 = -1;
                if (str == null) {
                    appAdapter.getClass();
                } else {
                    int i3 = 0;
                    while (true) {
                        ArrayList arrayList = appAdapter.items;
                        if (i3 < arrayList.size()) {
                            if (((AppAdapter.Entry) arrayList.get(i3)).component.flattenToShortString().equals(str)) {
                                i2 = i3;
                            } else {
                                i3++;
                            }
                        }
                    }
                }
                if (i2 >= 0) {
                    i = i2;
                }
                mainActivity.focusTile(i);
                return;
            default:
                Bitmap bitmap = (Bitmap) obj2;
                PrayerDream.LOGOS.put(Integer.valueOf(i), bitmap);
                ((ImageView) obj).setImageBitmap(bitmap);
                return;
        }
    }

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda8(MainActivity mainActivity, String str, int i) {
        this.f$0 = mainActivity;
        this.f$2 = str;
        this.f$1 = i;
    }

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda8(PrayerDream prayerDream, int i, ImageView imageView) {
        this.f$0 = prayerDream;
        this.f$1 = i;
        this.f$2 = imageView;
    }
}
