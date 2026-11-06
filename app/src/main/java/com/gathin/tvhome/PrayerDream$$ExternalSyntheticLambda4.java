package com.gathin.tvhome;

import android.util.Log;

/**
 * خطوة من خطوات حركة شاشة الورد (Dream).
 *
 * ملاحظة: جسم هذه الدالة (868 وحدة بايت كود) لم يُستطع فكّه من النسخة المفكوكة،
 * فصُودِر هنا كخطوة صامتة بدل رمي استثناء يُسقط الشاشة. الشاشة تعمل،
 * وحركة النص فقط هي الناقصة — تُستعاد من smali عند الحاجة.
 */
public final class PrayerDream$$ExternalSyntheticLambda4 implements Runnable {

    public final int $r8$classId;
    public final PrayerDream f$0;

    public PrayerDream$$ExternalSyntheticLambda4(PrayerDream prayerDream, int classId) {
        this.$r8$classId = classId;
        this.f$0 = prayerDream;
    }

    @Override
    public final void run() {
        Log.i("DREAM", "animation step " + this.$r8$classId + " skipped (body not recovered)");
    }
}
