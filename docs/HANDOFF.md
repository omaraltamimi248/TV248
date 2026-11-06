# HANDOFF — tvhome

اقرأ هذا الملف كامل قبل أي عمل على المشروع.

## الحالة

- المصدر الأصلي ضاع (كان في `~/.hermes/cache/scratch/tv-vibehack` وانمسح بالتنظيف التلقائي).
- النسخة المرجعية: APK **13.5** (versionCode 99) في `../apk/tvhome-13.5.apk` (sha256 `ec16489f…4604`).
- المصدر الحالي: فكّ jadx، **يبني بنجاح** (`assembleDebug`)، الإصدار **13.6 / versionCode 100**، مثبّت ومُتحقَّق على Haier وMi Box.
- شاشة الخيارات: ثلاثة أشكال تُبدَّل من خيار «شكل الخيارات» (`home_ui.options_style`): ٠ قائمة، ١ قائمة + معاينة مصغّرة، ٢ بطاقات. لا تعرض المعاينة شكل الخط/حجمه.
- التوقيع: مفتاح Android Debug نفسه (`CN=Android Debug`)، فالتحديث فوق النسخة القديمة يحافظ على الإعدادات.
- آخر commit: `1f83bf7` (مستودع git محلي، بدون remote).

## الأجهزة

| الجهاز | العنوان | ملاحظات |
|---|---|---|
| Haier (الصالة) | `192.168.100.8:5555` | أندرويد 14، الصفحة الرئيسية الافتراضية، locale ar-AE |
| Mi Box 4 (المجلس) | `192.168.100.29:5555` | أندرويد 9، كثير السقوط عن الشبكة |

## أوامر البناء والتثبيت

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME=$HOME/Library/Android/sdk
~/.gradle/wrapper/dists/gradle-8.9-bin/90cnw93cvbtalezasaz0blq0a/gradle-8.9/bin/gradle assembleDebug --no-daemon --console=plain

adb -s 192.168.100.8:5555 push app/build/outputs/apk/debug/app-debug.apk /data/local/tmp/tvhome.apk
adb -s 192.168.100.8:5555 shell pm install -r /data/local/tmp/tvhome.apk
```

- AGP 8.5.2 + Gradle 8.9 (AGP 8.10 يحتاج Gradle 8.11 غير الموجود محليًا).
- `res/values/public.xml` و `attrs.xml` محذوفان (تعارض موارد مع androidx).
- مصادر المكتبات المفكوكة (`androidx/`, `org/`, `kotlin/`, `android/`) محذوفة، والاعتماد على Maven.

## ما يجب ألّا ينكسر

- **الأذان فوق أي تطبيق** (`AdhanScheduler`, `AdhanAlarmReceiver`, `BootReceiver`) — لا تلمس `setAlarmClock` أو `setFullScreenIntent`.
- **الورد** (`WordOfDay`) — نافذة الفجر→٨ص، أحد–خميس، `word_next` في `home_info`.
- **المباريات** — `fetchGames()` و`MainActivity$$ExternalSyntheticLambda17` (الرندر) و`COMPS = {649, 5502, 7, 572}`.
- **الخلفيات التلقائية** كل ٥ دقائق (`bg_slot = now/300000`).
- **منع نوم الشاشة**: `FLAG_KEEP_SCREEN_ON` في `MainActivity.onCreate`.

## عيوب معروفة

1. ~~المباريات المؤجلة تظهر بدون وقت~~ — أُصلح في 13.6: تُكتب «مؤجلة».
2. `PrayerDream$$ExternalSyntheticLambda4` (حركة نص شاشة الورد) جسمها لم يُفكّ — صُودِر كخطوة صامتة تسجّل في اللوج؛ الشاشة تعمل لكن الحركة ناقصة. تُستعاد من smali إذا لزم.
2. علامة الدرجة (°) موضعها حساس للتخطيط.
3. Mi Box يتقطّع عن adb كثيرًا.

## ألوان الهوية

ذهبي `#E9C77F`، نص كريمي `#EFE6D4`، خلفية `#0A0704`، بطاقة كريمية `#F3E7D0`، منتهية اليوم `#C2B49B`، أمس `#6E675C`.
