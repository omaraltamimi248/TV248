# tvhome — شاشة المنزل (Android TV)

لانشر عربي مخصّص لأجهزة Android TV (Mi Box 4 و Haier). يعرض الوقت والتاريخ الهجري/الميلادي، الطقس، المواقيت، المباريات، وأذان ملء الشاشة فوق أي تطبيق.

## الميزات

- ساعة عربية + تاريخ هجري (أم القرى) وميلادي.
- طقس حائل من Open-Meteo + شارة تنبيه أرصاد (NCM) بلون المستوى.
- مواقيت الصلاة من Aladhan (الفجر → العشاء، الفجر يمين).
- شريط مباريات من 365Scores (روشن، يلو، الإنجليزي، أوروبا): المباشر ذهبي، المنتهية رملي، نتائج الأمس رمادي.
- **الأذان:** شاشة ملء الشاشة فوق أي تطبيق عبر `AlarmManager.setAlarmClock` + full-screen intent، مع ٧ تصاميم + تلقائي، وزر «إلغاء» صغير.
- **الورد اليومي:** آيتان من سورة البقرة + تفسير الميسر (api.alquran.cloud) + حديث من صحيح البخاري، من بعد الفجر إلى ٨ صباحًا، الأحد–الخميس، مع حفظ التقدّم اليومي.
- الخيارات: ١٥ خطًا عربيًا، ١٠ درجات لحجم الخط (١–١٠)، ٩ خلفيات + تبديل تلقائي كل ٥ دقائق، صيغة ١٢/٢٤ ساعة، تطبيقات الواجهة (حتى ٧).

## البناء

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME=$HOME/Library/Android/sdk
./gradlew assembleRelease     # أو assembleDebug
```

Gradle 8.9 + AGP 8.5.2، compileSdk 34، minSdk 26.

## التثبيت على الجهاز

```bash
adb connect 192.168.100.8:5555        # Haier (الصالة)
adb connect 192.168.100.29:5555       # Mi Box (المجلس)
adb push app/build/outputs/apk/release/app-release.apk /data/local/tmp/tvhome.apk
adb shell pm install -r /data/local/tmp/tvhome.apk
```

## ملاحظات تقنية

- الأذان يحتاج على بعض الأجهزة: `appops set com.gathin.tvhome USE_FULL_SCREEN_INTENT allow`.
- التلفزيون Haier يحتاج تعطيل لوشر النظام: `pm disable-user --user 0 com.spocky.projengmenu` و`com.google.android.tvlauncher`.
- المجلد `docs/` فيه سجل الحالة (HANDOFF.md) — يُقرأ أولًا في أي جلسة جديدة.

## المصدر

المشروع أُعيد بناؤه من APK الإصدار 13.5 (فكّ بـ jadx) بعد فقدان المصدر الأصلي. بعض الأصناف تحتوي كودًا مكتبيًا مدموجًا من R8 تم تنظيفه.
