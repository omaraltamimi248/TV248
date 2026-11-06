package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;
import androidx.recyclerview.widget.RecyclerView;

/* JADX INFO: loaded from: classes.dex */
public final class DockDecoration extends RecyclerView.ItemDecoration {
    public final Paint band;
    public final float density;
    public final int dockSize;
    public final Paint edge;
    public final RectF rect;

    public DockDecoration(int i, float f) {
        Paint paint = new Paint(1);
        this.band = paint;
        Paint paint2 = new Paint(1);
        this.edge = paint2;
        this.rect = new RectF();
        this.dockSize = i;
        this.density = f;
        paint.setColor(1291845632);
        paint2.setStyle(Paint.Style.STROKE);
        paint2.setStrokeWidth(f);
        paint2.setColor(654311423);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.ItemDecoration
    public final void getItemOffsets(Rect rect, View view, RecyclerView recyclerView, RecyclerView.State state) {
        int adapterPositionInRecyclerView = recyclerView.getChildAdapterPosition(view);
        if (adapterPositionInRecyclerView < 0 || adapterPositionInRecyclerView >= this.dockSize) {
            return;
        }
        float f = this.density;
        rect.top = (int) (6.0f * f);
        rect.bottom = (int) (f * 12.0f);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.ItemDecoration
    public final void onDraw(Canvas canvas, RecyclerView recyclerView, RecyclerView.State state) {
        RectF rectF;
        View viewFindViewById;
        int i = 0;
        boolean z = false;
        while (true) {
            int childCount = recyclerView.getChildCount();
            rectF = this.rect;
            if (i >= childCount) {
                break;
            }
            View childAt = recyclerView.getChildAt(i);
            int adapterPositionInRecyclerView = recyclerView.getChildAdapterPosition(childAt);
            if (adapterPositionInRecyclerView >= 0 && adapterPositionInRecyclerView < this.dockSize && (viewFindViewById = childAt.findViewById(R.id.card)) != null) {
                float left = viewFindViewById.getLeft() + childAt.getLeft();
                float translationY = childAt.getTranslationY() + viewFindViewById.getTop() + childAt.getTop();
                float width = viewFindViewById.getWidth() + left;
                float height = viewFindViewById.getHeight() + translationY;
                if (z) {
                    rectF.union(left, translationY, width, height);
                } else {
                    rectF.set(left, translationY, width, height);
                    z = true;
                }
            }
            i++;
        }
        if (z) {
            float f = this.density;
            float f2 = -(14.0f * f);
            rectF.inset(f2, f2);
            float f3 = f * 26.0f;
            canvas.drawRoundRect(rectF, f3, f3, this.band);
            canvas.drawRoundRect(rectF, f3, f3, this.edge);
        }
    }
}
