package com.gathin.tvhome;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class WordActivity extends Activity {
    @Override // android.app.Activity, android.view.Window.Callback
    public final boolean dispatchKeyEvent(KeyEvent keyEvent) {
        if (keyEvent.getAction() != 0) {
            return true;
        }
        finish();
        return true;
    }

    @Override // android.app.Activity
    public final void onBackPressed() {
        finish();
    }

    @Override // android.app.Activity
    public final void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().addFlags(128);
        setContentView(R.layout.activity_word);
        Typeface typefaceCreateFromAsset = Typeface.createFromAsset(getAssets(), "fonts/thmanyah.ttf");
        Typeface typefaceCreateFromAsset2 = Typeface.createFromAsset(getAssets(), "fonts/amiri.ttf");
        Typeface typefaceCreateFromAsset3 = Typeface.createFromAsset(getAssets(), "fonts/aref.ttf");
        TextView textView = (TextView) findViewById(R.id.wordVerse);
        TextView textView2 = (TextView) findViewById(R.id.wordRef);
        TextView textView3 = (TextView) findViewById(R.id.wordHadith);
        TextView textView4 = (TextView) findViewById(R.id.wordHadithRef);
        TextView textView5 = (TextView) findViewById(R.id.wordTag);
        TextView textView6 = (TextView) findViewById(R.id.wordHadithTag);
        TextView textView7 = (TextView) findViewById(R.id.wordHint);
        textView.setText(WordOfDay.verse(this));
        textView.setTypeface(typefaceCreateFromAsset2);
        textView2.setText(getSharedPreferences("home_info", 0).getString("word_ref", ""));
        textView2.setTypeface(typefaceCreateFromAsset);
        textView3.setText(getSharedPreferences("home_info", 0).getString("word_hadith_text", ""));
        textView3.setTypeface(typefaceCreateFromAsset2);
        textView4.setText(getSharedPreferences("home_info", 0).getString("word_hadith_ref", ""));
        textView4.setTypeface(typefaceCreateFromAsset);
        textView5.setTypeface(typefaceCreateFromAsset3);
        textView6.setTypeface(typefaceCreateFromAsset3);
        textView7.setTypeface(typefaceCreateFromAsset);
    }
}
