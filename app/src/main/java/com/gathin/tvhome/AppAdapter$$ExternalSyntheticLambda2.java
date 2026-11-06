package com.gathin.tvhome;

import java.util.Comparator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class AppAdapter$$ExternalSyntheticLambda2 implements Comparator {
    public final /* synthetic */ AppAdapter f$0;

    public /* synthetic */ AppAdapter$$ExternalSyntheticLambda2(AppAdapter appAdapter) {
        this.f$0 = appAdapter;
    }

    @Override // java.util.Comparator
    public final int compare(Object obj, Object obj2) {
        AppAdapter.Entry entry = (AppAdapter.Entry) obj;
        AppAdapter.Entry entry2 = (AppAdapter.Entry) obj2;
        AppAdapter appAdapter = this.f$0;
        appAdapter.getClass();
        String str = entry.pkg;
        List list = appAdapter.favourites;
        int iIndexOf = list.indexOf(str);
        int iIndexOf2 = list.indexOf(entry2.pkg);
        if (iIndexOf < 0 && iIndexOf2 < 0) {
            return entry.label.compareToIgnoreCase(entry2.label);
        }
        if (iIndexOf < 0) {
            return 1;
        }
        if (iIndexOf2 < 0) {
            return -1;
        }
        return Integer.compare(iIndexOf, iIndexOf2);
    }
}
