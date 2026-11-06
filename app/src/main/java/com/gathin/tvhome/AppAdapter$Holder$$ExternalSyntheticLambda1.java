package com.gathin.tvhome;

import android.view.View;
import android.view.ViewPropertyAnimator;
import android.view.animation.OvershootInterpolator;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class AppAdapter$Holder$$ExternalSyntheticLambda1 implements View.OnFocusChangeListener {
    public final /* synthetic */ AppAdapter.Holder f$0;
    public final /* synthetic */ int f$1;
    public final /* synthetic */ float f$2;
    public final /* synthetic */ AppAdapter.TileListener f$3;

    public /* synthetic */ AppAdapter$Holder$$ExternalSyntheticLambda1(AppAdapter.Holder holder, int i, float f, AppAdapter.TileListener tileListener) {
        this.f$0 = holder;
        this.f$1 = i;
        this.f$2 = f;
        this.f$3 = tileListener;
    }

    @Override // android.view.View.OnFocusChangeListener
    public final void onFocusChange(View view, boolean z) {
        float f;
        AppAdapter.TileListener tileListener;
        AppAdapter.Holder holder = this.f$0;
        holder.getClass();
        float f2 = 1.0f;
        float f3 = z ? 1.1f : 1.0f;
        view.animate().scaleX(f3).scaleY(f3).setDuration(z ? 260L : 180L).setInterpolator(new OvershootInterpolator(z ? 1.6f : 0.0f)).start();
        int bindingAdapterPosition = holder.getBindingAdapterPosition();
        ViewPropertyAnimator viewPropertyAnimatorAnimate = holder.name.animate();
        if (!z && (bindingAdapterPosition < 0 || bindingAdapterPosition >= this.f$1)) {
            f2 = 0.0f;
        }
        ViewPropertyAnimator viewPropertyAnimatorAlpha = viewPropertyAnimatorAnimate.alpha(f2);
        float f4 = this.f$2;
        if (z) {
            f = 4.0f;
        } else {
            f4 = -f4;
            f = 6.0f;
        }
        viewPropertyAnimatorAlpha.translationY(f4 * f).setDuration(220L).start();
        int bindingAdapterPosition2 = holder.getBindingAdapterPosition();
        if (!z || (tileListener = this.f$3) == null || bindingAdapterPosition2 == -1) {
            return;
        }
        ((MainActivity) tileListener).onTileFocused(view, bindingAdapterPosition2);
    }
}
