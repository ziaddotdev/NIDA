# نداء (NIDA)

تطبيق أندرويد لمواقيت الصلاة والأذان. المواقيت بتتحسب على الجهاز نفسه من غير إنترنت، وصوت الأذان بيتحمّل مرة واحدة على جهازك من المصدر اللي تختاره.

NIDA is an Android prayer-times and adhan app. Times are computed on the device, offline. The adhan audio is downloaded once to your device from a source you pick.

## لقطات

| اليوم | الشهر | الأذان | الإعدادات |
| --- | --- | --- | --- |
| ![شاشة اليوم](docs/screenshots/today.jpg) | ![مواقيت الشهر](docs/screenshots/month.jpg) | ![صوت الأذان](docs/screenshots/adhan.jpg) | ![الإعدادات](docs/screenshots/settings.jpg) |

---

## بالعربي

### إيه نداء

نداء بيحسب مواقيت الصلوات الخمس على الموبايل نفسه بمكتبة `adhan2` (معادلات Jean Meeus)، من غير أي طلب شبكة. الافتراضي طريقة الهيئة المصرية العامة للمساحة (١٩.٥° / ١٧.٥°)، وفيه ١١ طريقة تانية غيرها، وآخرها زوايا مخصصة تدخلها بنفسك.

الأذان نفسه مش مدمج في التطبيق: بتختار مصدر (أرشيف، AlAdhan، IslamCan، لينك، أو ملف من جهازك)، والتطبيق بينزّله ويحفظه، وبعدها بيشتغل من غير إنترنت.

### اللي شغال دلوقتي

**الترحيب (٣ خطوات):** المكان (موقع الجهاز أو اختيار مدينة)، طريقة الحساب، والأذونات (إشعارات، منبّه دقيق، البطارية).

**شاشة اليوم:**
- عدّاد تنازلي للصلاة الجاية.
- مواقيت النهاردة كلها.
- حالة الأذان (شغال / مقفول) واختصار للمصدر.
- تحذيرات واضحة: إذن المنبّه الدقيق ناقص، الإشعارات مقفولة، المواقيت قديمة، توقيت الجهاز مختلف عن توقيت المدينة، صلاة فاتت.

**مواقيت الشهر:** الشهر كله في جدول، النهاردة مثبت، وملاحظة عن تصحيح الارتفاع.

**شاشة الأذان:**
- اختيار المصدر، وبحث جوه القايمة.
- حالة التنزيل: جاهز، بينزل، ناقص، تالف، أو الملف اتغيّر.
- تجربة الصوت قبل ما تحفظه.
- تشغيل الأذان لكل صلاة لوحدها.
- وقت التنبيه قبل الأذان (٥–٦٠ دقيقة)، وهامش تقديم بسيط.
- تشغيل الأذان حتى لو الموبايل صامت.
- لينك مخصص، أو ملف من الجهاز.
- مسح الكاش.

**الإعدادات:**
- المكان: بحث في المدن المدمجة، إحداثيات مخصصة، تصحيح الارتفاع.
- طريقة الحساب: ١٢ اختيار، آخرهم زوايا مخصصة للفجر والعشاء.
- المذهب (شافعي / حنفي)، وخطوط العرض العالية.
- تعديل بالدقايق لكل صلاة.
- أرقام عربية أو لاتينية.
- المنبّه الدقيق، الإشعارات، وتحسين البطارية (مع مساعدة لماركات الموبايلات اللي بتقفل التطبيقات).
- عن التطبيق، الخصوصية، وحدود التطبيق، والرخص.

### إزاي بيشتغل

- **الحساب:** `PrayerEngine` + `adhan2`، على الجهاز، بدون شبكة. `PrayerClock` بيتعامل مع عدّاد الوقت وإعادة الحساب.
- **التنبيه:** `AlarmScheduler` بيستخدم `setAlarmClock` لأذان الصلاة (بيعدّي الـDoze وبيصحّي الشاشة)، و`setAndAllowWhileIdle` / `setExactAndAllowWhileIdle` للتنبيه اللي قبل الأذان.
- **إعادة الجدولة:** مستقبلات للريستارت، تغيير الوقت، تغيير التوقيت الزمني، تغيير التاريخ، وتغيّر صلاحية المنبّه الدقيق، ومعاهم `WorkManager`.
- **الصوت:** `AdhanService` خدمة أمامية (`mediaPlayback`)، والتنزيل بيتم بـ`AdhanDownloadWorker` + `AdhanCache`.
- **التخزين:** Room للمواقيت، وDataStore للإعدادات.

### المتطلبات

| الحاجة | الإصدار |
| --- | --- |
| JDK | 17 أو أحدث |
| Android SDK | 37 (compileSdk و targetSdk) |
| minSdk | 26 |
| Gradle | 9.3.1 (الـwrapper في الريبو) |
| AGP | 9.1.1 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.06.01 |

### البناء

```bash
git clone https://github.com/ziaddotdev/NIDA.git
cd NIDA
chmod +x gradlew
```

**نسخة تجريبية (debug):** إعداد الـdebug بيوقّع بـ`debug.keystore` في جذر الريبو، والملف ده مش مرفوع. لو مش موجود، اعمله مرة واحدة:

```bash
keytool -genkeypair -v -keystore debug.keystore \
  -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"
./gradlew :app:assembleDebug
```

الناتج: `app/build/outputs/apk/debug/app-debug.apk`

**نسخة إنتاجية محليًا:**

```bash
export KEYSTORE_PATH=/absolute/path/to/my-upload-key.jks
export STORE_PASSWORD=...
export KEY_PASSWORD=...
./gradlew :app:assembleRelease
```

الـkeystore نفسه مش في الريبو ومش هيتحط فيه. اسم المفتاح جوه الـkeystore لازم يكون `upload`.

**على GitHub:** من تبويب Actions، شغّل `Release` واكتب رقم الإصدار. الـworkflow بيبني، بيتأكد إن الـAPK متوقّع بنفس شهادة تطبيق LOADERS، وبينشر الـrelease بس لما تختار `publish`. الأسرار المطلوبة: `KEYSTORE_BASE64` و`STORE_PASSWORD` و`KEY_PASSWORD` (نفس أسرار `loaders-media-collector`).

**الاختبارات:**

```bash
./gradlew :app:testDebugUnitTest
```

فيه اختبارات لمحرك المواقيت، وعدّاد الوقت، وحل التوقيت الزمني والمكان (Robolectric).

### الخصوصية

- مفيش تحليلات، مفيش إعلانات، و`AD_ID` متشال صريح من المانيفست.
- الموقع بيتطلب وقت الحاجة بس، ومفيش موقع في الخلفية.
- الإعدادات والمواقيت بتفضل على الجهاز.
- الشبكة بتتستخدم في حاجة واحدة: تنزيل صوت الأذان اللي انت اخترته.

### ملاحظات للكود

- `applicationId` و`namespace` والحزم كلها `com.ziadev.nida`. لو هتغيّر الـ`applicationId`، ده يتعمل قبل أول نشر على متجر، لأن تغييره بعد النشر بيكسر التحديثات.
- الـ`release` build لسه من غير تصغير (`isMinifyEnabled = false`).
- `public/assets/aistudio/` فيها ملفات المواصفات اللي بني عليها المشروع.

### اللي مش في الريبو

- الـkeystore ومفتاح التوقيع (عن قصد).
- صوت الأذان: بيتحمّل على الجهاز وقت الاستخدام.
- `google-services.json`: مش مستخدم، والـ`google-services` plugin شغال في وضع التحذير بس.
- بيانات المتجر (الوصف، الأيقونات الكبيرة، لقطات الشاشة).

### الرخصة

الكود تحت رخصة MIT، شوف [LICENSE.md](LICENSE.md). الخطوط والمكتبات ومصادر الصوت ليها شروطها في [NOTICE.md](NOTICE.md).

---

## English

### What NIDA is

NIDA computes the five daily prayer times on the phone itself with `adhan2` (Jean Meeus equations), with no network call. The default is the Egyptian General Authority of Survey (19.5° / 17.5°); eleven other methods and custom angles are available.

The adhan audio is not bundled: you pick a source (Archive.org, AlAdhan CDN, IslamCan, a custom URL, or a file on your device), the app downloads it and keeps it, and after that it plays offline.

### What works today

**Onboarding (3 steps):** location (device GPS or a city), calculation method, and permissions (notifications, exact alarm, battery).

**Today screen:**
- Countdown to the next prayer.
- Today's times.
- Adhan state and a shortcut to the source.
- Clear warnings: exact-alarm permission missing, notifications off, times are stale, device timezone differs from the city's, a prayer was missed.

**Month screen:** the whole month in a table, today pinned, and a note about elevation correction.

**Adhan screen:**
- Source picker with search.
- Download state: ready, downloading, missing, broken, or changed.
- Preview before keeping it.
- Per-prayer enable.
- Pre-adhan lead time (5–60 minutes) and a small advance margin.
- Play even when the phone is silenced.
- Custom URL, or a local file.
- Clear cache.

**Settings:**
- Location: search the bundled cities, custom coordinates, elevation correction.
- Calculation method: 12 entries, the last one custom Fajr/Isha angles.
- Madhab (Shafi / Hanafi) and high-latitude options.
- Per-prayer minute adjustments.
- Arabic or Latin numerals.
- Exact alarms, notifications, battery optimisation (with help for OEMs that kill background apps).
- About, privacy, limits, licences.

### How it works

- **Times:** `PrayerEngine` + `adhan2`, on device, no network. `PrayerClock` handles the ticking and recomputation.
- **Alarms:** `AlarmScheduler` uses `setAlarmClock` for the adhan (Doze-immune, wakes the screen) and `setAndAllowWhileIdle` / `setExactAndAllowWhileIdle` for the pre-adhan alert.
- **Rescheduling:** receivers for boot, time change, timezone change, date change and exact-alarm permission changes, plus `WorkManager`.
- **Audio:** `AdhanService` is a foreground `mediaPlayback` service; downloads go through `AdhanDownloadWorker` and `AdhanCache`.
- **Storage:** Room for times, DataStore for settings.

### Requirements

| | |
| --- | --- |
| JDK | 17 or newer |
| Android SDK | 37 (compileSdk and targetSdk) |
| minSdk | 26 |
| Gradle | 9.3.1 (wrapper included) |
| AGP | 9.1.1 |
| Kotlin | 2.4.21 |
| Compose BOM | 2026.06.01 |

### Build

```bash
git clone https://github.com/ziaddotdev/NIDA.git
cd NIDA
chmod +x gradlew
```

**Debug:** the debug build type signs with `debug.keystore` at the repository root, which is not committed. Create it once:

```bash
keytool -genkeypair -v -keystore debug.keystore \
  -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"
./gradlew :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

**Release, locally:**

```bash
export KEYSTORE_PATH=/absolute/path/to/my-upload-key.jks
export STORE_PASSWORD=...
export KEY_PASSWORD=...
./gradlew :app:assembleRelease
```

The keystore is never committed. The key alias inside it must be `upload`.

**On GitHub:** in the Actions tab, run `Release` with the version name. The workflow builds, checks that the APK carries the same certificate as the published LOADERS app, and only publishes a release when `publish` is set. Required secrets: `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD` (the same secrets `loaders-media-collector` uses).

**Tests:**

```bash
./gradlew :app:testDebugUnitTest
```

Covers the prayer engine, the clock, and timezone/location resolution (Robolectric).

### Privacy

- No analytics, no ads, and the `AD_ID` permission is explicitly removed from the manifest.
- Location is requested on demand only; there is no background location.
- Settings and times stay on the device.
- The network is used for one thing: downloading the adhan audio you chose.

### Code notes

- `applicationId`, `namespace` and the packages are all `com.ziadev.nida`. If you ever change `applicationId`, do it before the first store release, since changing it after publishing breaks updates.
- The release build type still runs without shrinking (`isMinifyEnabled = false`).
- `public/assets/aistudio/` holds the spec documents the project was built from.

### Not in this repository

- The signing keystore and key (on purpose).
- Adhan audio: downloaded to the device at runtime.
- `google-services.json`: unused; the `google-services` plugin runs in warning mode.
- Store listing assets (description, feature graphic, screenshots).

### Licence

Code is MIT, see [LICENSE.md](LICENSE.md). Fonts, libraries and audio sources have their own terms, listed in [NOTICE.md](NOTICE.md).
