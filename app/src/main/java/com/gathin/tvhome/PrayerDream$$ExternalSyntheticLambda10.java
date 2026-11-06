package com.gathin.tvhome;

import java.util.Comparator;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class PrayerDream$$ExternalSyntheticLambda10 implements Comparator {
    public final /* synthetic */ int $r8$classId;

    public /* synthetic */ PrayerDream$$ExternalSyntheticLambda10(int i) {
        this.$r8$classId = i;
    }

    @Override // java.util.Comparator
    public final int compare(Object obj, Object obj2) {
        switch (this.$r8$classId) {
            case 0:
                JSONObject jSONObject = (JSONObject) obj;
                JSONObject jSONObject2 = (JSONObject) obj2;
                String[][] strArr = PrayerDream.PRAYERS;
                int iCompare = Integer.compare(PrayerDream.compIndex(jSONObject.optInt("competitionId", -1)), PrayerDream.compIndex(jSONObject2.optInt("competitionId", -1)));
                return iCompare != 0 ? iCompare : jSONObject.optString("startTime", "").compareTo(jSONObject2.optString("startTime", ""));
            case 1:
                char[] cArr = HomeAppsActivity.AR;
                return ((String[]) obj)[1].compareToIgnoreCase(((String[]) obj2)[1]);
            case 2:
                int i = MainActivity.COLUMNS;
                return Integer.compare(Integer.parseInt(((String[]) obj2)[3]), Integer.parseInt(((String[]) obj)[3]));
            default:
                return Integer.compare(MainActivity.priorityOf((String[]) obj), MainActivity.priorityOf((String[]) obj2));
        }
    }
}
