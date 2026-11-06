package com.gathin.tvhome;

import android.view.KeyEvent;
import android.view.View;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class HomeAppsActivity$$ExternalSyntheticLambda2 implements View.OnKeyListener {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ Object f$0;
    public final /* synthetic */ Object f$1;

    public /* synthetic */ HomeAppsActivity$$ExternalSyntheticLambda2(HomeAppsActivity homeAppsActivity, String str, TextView textView) {
        this.$r8$classId = 0;
        this.f$0 = homeAppsActivity;
        this.f$1 = str;
    }

    /* JADX WARN: Code duplicated, block: B:52:0x0096  */
    @Override // android.view.View.OnKeyListener
    public final boolean onKey(View view, int i, KeyEvent keyEvent) {
        boolean z = true;
        Object obj = this.f$1;
        Object obj2 = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                char[] cArr = HomeAppsActivity.AR;
                HomeAppsActivity homeAppsActivity = (HomeAppsActivity) obj2;
                homeAppsActivity.getClass();
                if (keyEvent.getAction() == 0) {
                    String str = (String) obj;
                    if (i == 23 || i == 66) {
                        homeAppsActivity.toggle(str);
                        return true;
                    }
                    if (i == 21 || i == 22) {
                        LinkedHashSet linkedHashSet = homeAppsActivity.chosen;
                        if (!linkedHashSet.contains(str)) {
                            return true;
                        }
                        int i2 = i != 21 ? 1 : -1;
                        ArrayList arrayList = new ArrayList(linkedHashSet);
                        int iIndexOf = arrayList.indexOf(str);
                        int i3 = i2 + iIndexOf;
                        if (iIndexOf < 0 || i3 < 0 || i3 >= arrayList.size()) {
                            return true;
                        }
                        Collections.swap(arrayList, iIndexOf, i3);
                        linkedHashSet.clear();
                        linkedHashSet.addAll(arrayList);
                        WordOfDay.setHomeApps(homeAppsActivity, new ArrayList(linkedHashSet));
                        homeAppsActivity.refreshMarks();
                        return true;
                    }
                }
                return false;
            case 1:
                AppAdapter.Holder holder = (AppAdapter.Holder) obj2;
                holder.getClass();
                if (keyEvent.getAction() != 0) {
                    return false;
                }
                if (i != 19 && i != 20 && i != 21 && i != 22) {
                    return false;
                }
                int bindingAdapterPosition = holder.getBindingAdapterPosition();
                AppAdapter.TileListener tileListener = (AppAdapter.TileListener) obj;
                if (tileListener == null || bindingAdapterPosition == -1) {
                    z = false;
                } else {
                    MainActivity mainActivity = (MainActivity) tileListener;
                    int itemCount = mainActivity.adapter.getItemCount();
                    if (i == 21) {
                        if (bindingAdapterPosition % MainActivity.COLUMNS != 0) {
                            z = false;
                        }
                    } else if (i == 22) {
                        int i4 = MainActivity.COLUMNS;
                        if (bindingAdapterPosition % i4 != i4 - 1 && bindingAdapterPosition != itemCount - 1) {
                            z = false;
                        }
                    } else {
                        if (i == 19) {
                            int i5 = MainActivity.COLUMNS;
                            if (bindingAdapterPosition < i5) {
                                z = false;
                            } else {
                                mainActivity.focusTile(bindingAdapterPosition - i5);
                            }
                        } else {
                            int i6 = itemCount - 1;
                            int i7 = MainActivity.COLUMNS;
                            if (bindingAdapterPosition < (i6 / i7) * i7) {
                                mainActivity.focusTile(Math.min(bindingAdapterPosition + i7, i6));
                            }
                        }
                    }
                }
                return z;
            default:
                String[] strArr = HomeOptionsActivity.BG_NAMES;
                ((HomeOptionsActivity) obj2).getClass();
                if (keyEvent.getAction() == 0) {
                    HomeOptionsActivity.Row row = (HomeOptionsActivity.Row) obj;
                    if (row.values != null) {
                        if (i == 22 || i == 23 || i == 66) {
                            HomeOptionsActivity.cycle(row, 1);
                            return true;
                        }
                        if (i == 21) {
                            HomeOptionsActivity.cycle(row, -1);
                            return true;
                        }
                    }
                }
                return false;
        }
    }

    public /* synthetic */ HomeAppsActivity$$ExternalSyntheticLambda2(Object obj, Object obj2, int i) {
        this.$r8$classId = i;
        this.f$0 = obj;
        this.f$1 = obj2;
    }
}
