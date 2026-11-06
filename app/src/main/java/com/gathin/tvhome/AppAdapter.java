package com.gathin.tvhome;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class AppAdapter extends RecyclerView.Adapter<AppAdapter.Holder> {
    public static int CARD_PX;
    public static int TILE_H_PX;
    public static int TILE_W_PX;
    public final Context ctx;
    public final int dockSize;
    public final List favourites;
    public final HashSet hidden;
    public final ArrayList items = new ArrayList();
    public final TileListener listener;

    public static final class Entry {
        public int ambient;
        public final Drawable banner;
        public final ComponentName component;
        public final Drawable icon;
        public final String label;
        public final String pkg;

        public Entry(String str, ComponentName componentName, Drawable drawable, Drawable drawable2) {
            this.label = str;
            this.component = componentName;
            this.pkg = componentName.getPackageName();
            this.banner = drawable;
            this.icon = drawable2;
        }
    }

    public static final class Holder extends RecyclerView.ViewHolder {
        public final ImageView banner;
        public final View card;
        public final ImageView icon;
        public final TextView label;
        public final TextView name;

        /* JADX INFO: renamed from: com.gathin.tvhome.AppAdapter$Holder$1, reason: invalid class name */
        public final class AnonymousClass1 extends ViewOutlineProvider {
            public final /* synthetic */ float val$radius;

            public AnonymousClass1(float f) {
                this.val$radius = f;
            }

            @Override // android.view.ViewOutlineProvider
            public final void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), this.val$radius);
            }
        }

        public Holder(View view, TileListener tileListener, int i) {
            super(view);
            View viewFindViewById = view.findViewById(R.id.card);
            this.card = viewFindViewById;
            this.banner = (ImageView) view.findViewById(R.id.banner);
            this.icon = (ImageView) view.findViewById(R.id.icon);
            this.label = (TextView) view.findViewById(R.id.label);
            this.name = (TextView) view.findViewById(R.id.name);
            float f = view.getResources().getDisplayMetrics().density;
            viewFindViewById.setOutlineProvider(new AnonymousClass1(16.0f * f));
            viewFindViewById.setClipToOutline(true);
            viewFindViewById.setOnKeyListener(new HomeAppsActivity$$ExternalSyntheticLambda2(this, tileListener, 1));
            viewFindViewById.setOnFocusChangeListener(new AppAdapter$Holder$$ExternalSyntheticLambda1(this, i, f, tileListener));
        }
    }

    public interface TileListener {
    }

    public AppAdapter(Context context, TileListener tileListener, int i) {
        this.ctx = context;
        this.listener = tileListener;
        this.dockSize = i;
        this.favourites = Arrays.asList(context.getResources().getStringArray(R.array.dock_apps));
        this.hidden = new HashSet(Arrays.asList(context.getResources().getStringArray(R.array.hidden_apps)));
        setHasStableIds(true);
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        int iMax = Math.max(72, ((((int) (displayMetrics.widthPixels / displayMetrics.density)) - 112) - ((Math.max(1, i) - 1) * 8)) / Math.max(1, i));
        float f = displayMetrics.density;
        TILE_W_PX = (int) (iMax * f);
        float f2 = iMax - 12;
        CARD_PX = (int) (f2 * f);
        TILE_H_PX = (int) (f2 * 0.6f * f);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final int getItemCount() {
        return this.items.size();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final long getItemId(int i) {
        return ((Entry) this.items.get(i)).component.flattenToShortString().hashCode();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final Holder onCreateViewHolder(ViewGroup viewGroup, int i) {
        View viewInflate = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.item_app, viewGroup, false);
        Holder holder = new Holder(viewInflate, this.listener, this.dockSize);
        float f = viewInflate.getResources().getDisplayMetrics().density;
        View view = holder.card;
        ViewGroup.LayoutParams layoutParams = view.getLayoutParams();
        layoutParams.width = CARD_PX;
        layoutParams.height = TILE_H_PX;
        view.setLayoutParams(layoutParams);
        int i2 = TILE_W_PX;
        TextView textView = holder.name;
        textView.setWidth(i2);
        ViewGroup.MarginLayoutParams marginLayoutParams = (ViewGroup.MarginLayoutParams) textView.getLayoutParams();
        marginLayoutParams.topMargin = TILE_H_PX + ((int) (f * 6.0f));
        textView.setLayoutParams(marginLayoutParams);
        return holder;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public final void onBindViewHolder(Holder holder, int i) {
        Entry entry = (Entry) this.items.get(i);
        boolean z = i < this.dockSize;
        holder.name.setText(entry.label);
        holder.name.setVisibility(0);
        View view = holder.card;
        boolean isFocused = view.isFocused();
        holder.name.setAlpha((z || isFocused) ? 1.0f : 0.0f);
        view.setScaleX(isFocused ? 1.1f : 1.0f);
        view.setScaleY(isFocused ? 1.1f : 1.0f);
        float density = view.getResources().getDisplayMetrics().density;
        view.setBackgroundResource(z ? R.drawable.dock_plate : R.drawable.tile_bg);
        int i2 = (int) ((z ? 36 : 42) * density);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(i2, i2);
        layoutParams.gravity = 17;
        holder.icon.setLayoutParams(layoutParams);
        holder.icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        TextView label = holder.label;
        ImageView banner = holder.banner;
        if (entry.banner != null) {
            banner.setImageDrawable(entry.banner);
            banner.setScaleType(ImageView.ScaleType.CENTER_CROP);
            banner.setVisibility(0);
            holder.icon.setVisibility(8);
            label.setVisibility(8);
        } else {
            banner.setImageDrawable(null);
            banner.setVisibility(8);
            holder.icon.setImageDrawable(entry.icon);
            holder.icon.setVisibility(0);
            if (z) {
                label.setVisibility(8);
            } else {
                label.setText(entry.label);
                label.setVisibility(0);
            }
        }
        view.setOnClickListener(new AppAdapter$$ExternalSyntheticLambda0(this, entry, 0));
        view.setOnLongClickListener(new AppAdapter$$ExternalSyntheticLambda1(this, entry));
    }
}
