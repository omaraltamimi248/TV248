# TV248

لانشر عربي مخصّص لأجهزة Android TV (Mi Box، Haier، وغيرها): شاشة منزل أنيقة بالوقت والتاريخ الهجري والطقس والمواقيت والمباريات، مع أذان ملء الشاشة فوق أي تطبيق، وورد يومي.

![الشاشة الرئيسية](docs/screenshots/home.jpg)

## الميزات

- **شاشة المنزل:** ساعة عربية، تاريخ هجري (أم القرى) وميلادي، طقس حائل، وشارة تنبيه أرصاد بلون المستوى.
- **المواقيت:** من الفجر إلى العشاء (Aladhan)، مع عدّاد للصلاة القادمة.
- **الأذان:** يظهر فوق أي تطبيق عبر `AlarmManager.setAlarmClock` + full-screen intent، ٧ تصاميم + تلقائي، وزر «إلغاء» صغير.
- **الورد اليومي:** آية أو آيتان من سورة البقرة + تفسير الميسر + حديث من صحيح البخاري، من بعد الفجر إلى وقت تختاره، مع حفظ التقدّم اليومي.
- **المباريات:** شريط من 365Scores (روشن، الدرجة الأولى، الإنجليزي، الأبطال) مع فلترة حسب الدوريات والأندية، «مؤجلة» بوسم أحمر، ونتائج الأمس بلون مختلف.
- **الخيارات:** ١٤ خطًا عربيًا، ١٠ درجات لحجم الخط، ٩ خلفيات + تبديل تلقائي، صيغة ١٢/٢٤، تطبيقات الواجهة (حتى ٧)، ومعاينة مصغّرة حيّة.
- **معالج أول تشغيل:** ترحيب ← الخلفية ← الأذان ← الورد ← المباريات.

| الخيارات | الدوريات | الأندية |
|---|---|---|
| ![options](docs/screenshots/options.jpg) | ![leagues](docs/screenshots/leagues.jpg) | ![clubs](docs/screenshots/clubs.jpg) |

## البناء

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
export ANDROID_HOME=$HOME/Library/Android/sdk
./gradlew assembleDebug       # للتجربة
./gradlew assembleRelease     # موقّع بمفتاح الإصدار (keystore.properties)
```

- Gradle 8.9 · AGP 8.5.2 · compileSdk 34 · minSdk 26.
- التوقيع: ضع `keystore.properties` في جذر المشروع (غير مرفوع للمستودع):
  ```
  storeFile=مسار/الملف.jks
  storePassword=...
  keyAlias=tv248
  keyPassword=...
  ```

## التثبيت

```bash
adb connect <IP>:5555
adb install -r app/build/outputs/apk/release/app-release.apk
```

على بعض أجهزة TV يلزم منح إذن الظهور فوق التطبيقات:
```bash
adb shell appops set com.gathin.tvhome USE_FULL_SCREEN_INTENT allow
```

## بنية المشروع

```
app/src/main/java/com/gathin/tvhome/
  MainActivity.java         الشاشة الرئيسية (الساعة، الطقس، المباريات، المواقيت)
  HomeOptionsActivity.java  شاشة الخيارات + المعاينة الحيّة
  SetupActivity.java        معالج أول تشغيل
  LeaguesActivity.java      تفعيل الدوريات
  ClubsActivity.java        اختيار الأندية لكل دوري
  WordSettingsActivity.java إعدادات الورد
  WordOfDay.java            جلب الورد وحفظ التقدّم
  SportsSettings.java       إعدادات المباريات
  AdhanActivity.java        شاشة الأذان
  AdhanScheduler.java       جدولة الأذان
app/src/main/res/           التخطيطات والرسومات
app/src/main/assets/fonts/  الخطوط (OFL)
```

## ملاحظات

- المصدر أُعيد بناؤه من APK بعد فقدان المشروع الأصلي، ثم نُظّف من كود المكتبات المدموج وأُصلح.
- الخطوط المرفقة بترخيص SIL Open Font License. خط «ثمانية» غير مرفق لأسباب ترخيصية.
- البيانات من: Aladhan (المواقيت)، Open-Meteo (الطقس)، 365Scores (المباريات)، api.alquran.cloud (الورد).

## الرخصة

MIT — راجع [LICENSE](LICENSE).
