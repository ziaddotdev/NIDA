# نداء (NIDA)
## Build specification v1.0, 23 December 2026

> **بالعربي، في سطرين:** الملف ده مواصفات بناء كاملة لتطبيق مواقيت صلاة وأذان، مكتوبة بحيث أي AI بيكتب كود ينفذها من غير ما يسأل. الإصدارات كلها مثبّتة، والحاجات اللي مش متأكدين منها مكتوبة في قسم «الحدود والحقائق» في الآخر، مش مخبّية. اقرا القسم ده الأول قبل ما تكتب سطر كود.

---

## المهم, in six beats

1. **التطبيق بيعمل إيه.** بيعرف مواقيت الصلوات الخمس في مكانه، ينبّهه قبل كل صلاة، ويشغّل الأذان في وقتها. والشاشة مقفولة، والموبايل نايم، وبعد الريستارت، ومن غير إنترنت.
2. **الاسم.** نداء. الباكدج `com.ziadev.nida`، والاتنين بيتقفلوا من أول تنزيل.
3. **الدقة.** الحساب بمكتبة adhan2 بمعادلات Meeus، والطريقة الافتراضية الهيئة المصرية العامة للمساحة، 19.5 و17.5 درجة. وفيه تصحيح للارتفاع والانكسار، وضبط يدوي لكل صلاة، والهدف إن الفرق مع جدول الهيئة يبقى دقيقتين على الأكثر.
4. **الخلفية.** المنبّه بيضرب بـ`setAlarmClock`، والأذان بيتشغّل من foreground service، وكل حاجة بتترتب تاني بعد الريستارت، ومكتوب خطوات لكل موبايل صيني وكوري. والحدود مكتوبة بصراحة: لو الإذن اتقفل أو التطبيق اتوقف، مفيش ضمان.
5. **الأذان.** التطبيق بينزّله من مصدره، مش شايله جواه. والمصادر متأكدين منها النهاردة، ومنها تسجيلات للحرم على archive.org. ولو النت قطع، فيه ملف محفوظ وتنبيه في الميعاد مهما حصل.
6. **القرارات.** الخط (ثمانية أو IBM Plex)، ومصدر الأذان، وتأكيد الاسم، والقبلة والتاريخ الهجري.

---

## 0. How to use this document

This is an execution spec, not a pitch. A coding agent should be able to build v1 from it without asking a question. Where a decision belongs to the owner (Ziad) it is marked **DECISION** and listed again in §14. Where something could not be verified on 23 December 2026 it is marked **UNVERIFIED** and repeated in §13.

Non-negotiables, in order:

1. The adhan fires at the right minute. Everything else is negotiable.
2. The app never lies about what it can do. If the OS may block something, the UI says so.
3. Nothing leaves the phone. No account, no analytics, no server.
4. The interface looks like one person with taste made it. §7 is the test.

Build order: §3 project skeleton → §4 prayer engine + its tests → §5 scheduling → §6 audio → §7 design → §8 screens → §10 tests. Do not build screens before the engine tests pass; a beautiful app with wrong times is the failure mode this spec exists to prevent.

**Scope of this build: personal.** The app is for Ziad's own phone. It is not released, not published, and not shared. That turns the two licensing sections (§6 audio, §7.2 font) from blockers into choices, and it removes the store from the picture entirely (§11). It does not soften anything else. Accuracy (§4), background reliability (§5), the design standard (§7) and the limits (§13) get harder to get right on a personal app, not easier, because there is no beta user, no crash report and no review to catch a mistake before it is just a missed prayer.

---

## 1. What NIDA is, and what it does not do

**It is:** an Android app that knows the five prayer times for where the user is, tells them a set number of minutes before each one, and plays the adhan at the time, with the screen off, in Doze, after a reboot, without a network.

**It is not:**

- Not a Quran reader, not a qibla compass, not a tasbih counter, not a mosque finder. v1 has none of these.
- Not an account. No sign-in, no sync, no cloud backup of anything.
- Not analytics. No Firebase, no Crashlytics, no Sentry, no ad SDK, no attribution SDK, no "anonymous usage statistics".
- Not a server. There is no backend. If the user enables a custom streaming adhan URL, that URL is theirs and the app only plays it.
- Not a social product. No streaks, no badges, no notifications asking the user to come back.
- Not a background-location app. Location is read on demand, never tracked.
- Not a product. No store listing, no support address, no privacy policy URL, no update server. It is for one phone.
- Not a replacement for the mosque. The app is a reminder; the muadhin's voice from the minaret is the reference. §4.8 says how the app handles disagreement.

---

## 2. Identity, fixed at first release, never changes after

| Field | Value | Why |
|---|---|---|
| Name (Arabic) | **نداء** | The call. The adhan is النِّداء in classical usage; the word is one clean unit, reads as a wordmark, and is not the crowded "أذان / مواقيت / ميقات". |
| Name (Latin) | **NIDA** | Stable transliteration for the package, the Play listing, the file names. |
| Package / applicationId | **`com.ziadev.nida`** | Matches his other app (`com.ziadev.loaders`). |
| Store listing title (only if it ever leaves his phone) | **نداء, مواقيت الصلاة والأذان** | Searchable by what people type, without the app's own name being generic. |
| First versionName | `1.0.0` | |
| First versionCode | `1` | |

**Frozen from the first install:** `applicationId`, the signing key, the DataStore/Room schema authority (`nida.db`), the notification channel IDs' prefixes, the exported component names. Changing any of these breaks updates on installed devices, or loses the user's settings.

**Why not "ميقات" (the obvious name):** it is already the name of at least five prayer apps on Google Play and the App Store (`com.geospatialtechnology.visualqiblah` "Miqat: Prayer Times, Qibla", `ميقات · Miqat`, `ميقات, أوقات الصلاة` on iOS). For a personal app a collision costs nothing, but a name everyone already uses is a worse wordmark, and نداء is the better word anyway: the adhan is النِّداء.

**Why fix the name now:** the package name follows the name, and the package name is the one thing that cannot change after the first install without losing his settings and the alarm schedule. The launcher label can be renamed later; `com.ziadev.nida` cannot. Confirm the word once, then leave the package alone.

The wordmark is the Arabic word **نداء** set in Thmanyah Serif Display (§7.2). There is no separate logo symbol in v1: the type is the mark. The dot of the ي and the tail of the ء are the only graphic elements allowed to be treated decoratively (the splash draw-in, the icon).

---

## 3. Toolchain, pinned

These are the versions a sibling build verified on 22 December 2026. **Re-check each one the day you start**, a Gradle/AGP bump is a half-day of work and this spec should not silently rot.

| Component | Version | Note |
|---|---|---|
| JDK | 17 | AGP 9.x requires 17+. Set `jvmToolchain(17)`. |
| Gradle | 9.9.4 | Wrapper committed. |
| AGP | 9.5.3 | Requires Android Studio Rabbit 2 or newer. |
| Kotlin | 2.5.0 | Compose compiler is the Kotlin plugin now; no separate version. |
| Compose BOM | 2026.12.00 | `androidx.compose:compose-bom:2026.12.00`. |
| compileSdk / targetSdk | 36 (Android 16) | Play requires a current target; 36 is current at the time of writing. |
| minSdk | **26** (Android 8.0) | Not lower: `adhan2` needs `java.time` at 26, and FGS/notification behaviour below 26 costs more code than it earns. Covers ~97% of active devices. |
| Compose BOM | **`2026.12.00`** | Latest stable, verified on Google's Maven repository on 23 Dec 2026. It pins `androidx.compose.ui` and `foundation` at **1.13.1**. |
| Material 3 | **`androidx.compose.material3:material3:1.5.0`** | Latest stable on Google's Maven on 23 Dec 2026 (1.6.0-alpha03 exists; do not use it). Take it through the BOM where the BOM pins it, and pin 1.5.0 explicitly if the BOM lags. |
| activity-compose | `1.13.1` | |
| lifecycle-runtime-compose | `2.11.1` | |
| navigation-compose | `2.10.2` | Only if the app uses more than three destinations; §8 fits in one Activity and a simple state machine. |
| core-splashscreen | `1.2.0` | The platform splash API used in §7.5. |
| work-runtime-ktx | `2.12.0` | The daily reschedule and the adhan download. |
| datastore-preferences | `1.3.0` | Settings. |
| room-runtime | `2.8.5` | Cached schedule; KSP compiler matching the same version. |
| Prayer library | **`com.batoulapps.adhan:adhan2:0.0.7`** | MIT. See §4. |

**Modules**

```
nida/
  app/            Android application, UI, DI, scheduling glue
  prayer/         pure Kotlin/JVM: calculation, method table, timezone mapping, no Android imports
  app/src/test/   unit tests for :prayer run on the JVM, no device needed
```

`:prayer` must not import `android.*`. That is what makes the accuracy tests runnable in CI in two seconds, and it is the only reason the accuracy work in §4 is verifiable at all.

`gradle.properties`: `android.useAndroidX=true`, `org.gradle.jvmargs=-Xmx4g`, R8 on for release, `isMinifyEnabled=true`, `isShrinkResources=true`. Keep the `adhan2` and kotlinx-datetime classes in the default keep rules; add a `-keep class com.batoulapps.adhan2.** { *; }` rule only if R8 strips something in release, and prove it with a release-build test, not by assumption.

---

## 4. Prayer times, the heart of the app

### 4.1 Library

**`com.batoulapps.adhan:adhan2:0.0.7`**, MIT licensed, Kotlin Multiplatform, no external dependencies. Latest release tag `adhan2-v0.0.7`, published 13 June 2026 (GitHub: `batoulapps/adhan-kotlin`). Its own README states the astronomical calculations are "high precision equations directly from the book *Astronomical Algorithms* by Jean Meeus", the reference recommended by the US Naval Observatory. The package name inside the library is `com.batoulapps.adhan2`, not `com.batoulapps.adhan`.

Do not write your own solar equations. Do not copy PrayTimes.js. One engine, one set of tests.

### 4.2 Calculation method, default and options

Default for a Cairo user: **`CalculationMethod.EGYPTIAN`**, the Egyptian General Authority of Survey. Verified in the library source on 23 Dec 2026:

```kotlin
EGYPTIAN -> CalculationParameters(
    fajrAngle = 19.5,
    ishaAngle = 17.5,
    method = this,
    methodAdjustments = PrayerAdjustments(dhuhr = 1)   // +1 minute already inside the library
)
```

**Do not add the Dhuhr +1 minute yourself.** It is already applied by `EGYPTIAN`. A double adjustment is the single most common bug in prayer apps that wrap this library.

The full method list ships in the picker, with the angles shown next to each name so the user can see what they are choosing:

| Enum | Name shown (Arabic) | Fajr / Isha | Region note |
|---|---|---|---|
| `EGYPTIAN` | الهيئة المصرية العامة للمساحة | 19.5° / 17.5° | Default. Egypt, Syria, Iraq, Lebanon, Malaysia. |
| `UMM_AL_QURA` | أم القرى, مكة المكرمة | 18.5° / 90 min after Maghrib | Arabian Peninsula. +30 min on Isha in Ramadan (app applies it automatically when the Hijri month is 9). |
| `MUSLIM_WORLD_LEAGUE` | رابطة العالم الإسلامي | 18° / 17° | Europe, Far East, parts of the Americas. |
| `KARACHI` | جامعة العلوم الإسلامية, كراتشي | 18° / 18° | Pakistan, India, Bangladesh, Afghanistan. |
| `DUBAI` | دبي | 18.2° / 18.2° | Gulf. |
| `KUWAIT` | الكويت | 18° / 17.5° | |
| `QATAR` | قطر | 18° / 90 min | |
| `SINGAPORE` | سنغافورة | 20° / 18° | |
| `TURKEY` | ديانت, تركيا | 18° / 17° | |
| `MOON_SIGHTING_COMMITTEE` | لجنة رؤية الهلال | 18° / 18° | Seasonal adjustments built in. |
| `NORTH_AMERICA` | ISNA, أمريكا الشمالية | 15° / 15° | Included for completeness; the library's own source calls it "not recommended". Say so in the UI subtitle rather than hiding it. |
| `OTHER` | مخصص | user-entered angles | Advanced screen only. |

Asr: `Madhab.SHAFI` (shadow factor 1) is the default and the Egyptian norm; `Madhab.HANAFI` (factor 2) is a switch. The label in the UI is **العصر: الجمهور / الحنفي**, not "Shafi/Hanafi" alone, Egyptians recognise the first wording.

### 4.3 High latitude

`HighLatitudeRule.recommendedFor(coordinates)` returns `SEVENTH_OF_THE_NIGHT` above 48° latitude and `MIDDLE_OF_THE_NIGHT` below. Both are implemented in the library (`TWILIGHT_ANGLE` is the third). Egypt never needs this; a user in Oslo does. Expose the rule only under an "advanced" disclosure, defaulted from `recommendedFor`, and write one sentence under it: *"في البلاد اللي فيها الفجر والعشاء مش بيبانوا في الصيف، القاعدة دي بتحدد بديل."*

### 4.4 What "high accuracy" actually means here

The solar position itself is not the weak link: Meeus's equations give the sun's declination and the equation of time to well under a minute of time at Egyptian latitudes. The uncertainty comes from four other places, and the spec addresses each one by name:

1. **Refraction and the solar disc.** Sunrise/sunset use a depression angle of **0.833°** = 34′ mean refraction at the horizon + 16′ solar semi-diameter. This is a convention, not a measurement; real refraction varies with pressure and temperature by up to ~0.2°, i.e. tens of seconds to a minute.
2. **Elevation.** `adhan2` takes only `Coordinates(lat, lon)`, no altitude. At Cairo's ~23 m the horizon dip is 1.76·√23 ≈ 8.4′ ≈ 0.14°, which is **under a minute** of time. At Taif (1,500 m) it is ≈ 1.13°, about **five minutes**. Implement the correction ourselves and default it on:

   ```
   dipArcMin = 1.76 * sqrt(elevationMeters)
   // add dipArcMin/60 to the depression angle used for Sunrise and Maghrib
   ```

   Expose elevation in the location editor (default 0, filled from a small built-in city table, editable).
3. **Twilight angle.** Fajr and Isha are *not* observations of the sun's centre; they are a modelled depression angle standing in for true dawn (الفجر الصادق) and the red/white twilight. 19.5°/17.5° is the Egyptian Authority's convention. Two authorities can differ by 2–4 minutes on the same morning and both be "correct". The app must never present its Isha as the only truth.
4. **The device clock and the timezone.** A phone whose clock is 4 minutes fast produces a wrong adhan with perfect mathematics. Compute in UTC `Instant`, store `Instant`, and convert to wall-clock only at display time with `ZoneId.systemDefault()`. Never store "05:15" as a string and hope.

Egypt's DST is tzdata-driven (last Friday of April → last Thursday of October, UTC+3 in summer, reintroduced in 2023). Do not hardcode an offset. Use `java.time` and the platform tz database, and reschedule on `ACTION_TIMEZONE_CHANGED`.

### 4.5 Rounding and scheduling precision

The library rounds to the nearest minute (`Rounding`). That is right for display and wrong for scheduling.

- **Display:** round to the nearest minute.
- **Alarm:** fire at the exact computed `Instant`, minus the user's safety margin (default **0 min**, range 0–5, setting name «تقديم الأذان»).
- **Pre-adhan alert:** `adhanInstant − leadMinutes` (default **15 min**, range 5–60, plus "off").
- Never let a rounded display value drive an alarm.

### 4.6 Verified numbers (acceptance fixture)

Computed and cross-checked on 23 December 2026 for **Cairo, 30.0444 N, 31.2357 E, Africa/Cairo (UTC+2)**, method Egyptian General Authority of Survey (19.5°/17.5°), Asr Shafi:

| Prayer | AlAdhan API (method 5) | IslamicFinder (Cairo) | Agree |
|---|---|---|---|
| Fajr | 05:15 | 05:15 | ✓ |
| Sunrise | 06:48 | 06:47 | ±1 |
| Dhuhr | 11:54 | 11:55 | ±1 |
| Asr | 14:42 | 14:42 | ✓ |
| Maghrib | 17:00 | 17:01 | ±1 |
| Isha | 18:24 | 18:23 | ±1 |

Sources: `api.aladhan.com/v1/timings/23-12-2026?latitude=30.0444&longitude=31.2357&method=5&timezonestring=Africa/Cairo` and `islamicfinder.org/world/egypt/360630/cairo/`.

**Acceptance test (must be in `:prayer` tests, not a manual check):** with these inputs, the engine's output is within **±1 minute** of every row above. If it is not, the bug is in how parameters or the timezone are passed, not in the astronomy, check that you passed `DateComponents(localYear, localMonth, localDay)` and converted the returned UTC instants with `Africa/Cairo`, not with a fixed +2.

Add a second fixture for a summer date to catch a fixed-offset bug: **Cairo, 21 June 2026, UTC+3**, the output must shift by exactly one hour relative to a UTC+2 computation, not by zero and not by two.

Third fixture, high latitude: **London, 51.5074 N, −0.1278 E, 21 June 2026, Europe/London, MWL**, `HighLatitudeRule.SEVENTH_OF_THE_NIGHT`. Assert Fajr and Isha exist, are ordered before/after Sunrise and Maghrib, and that Isha does not land after midnight.

### 4.7 Calculation vs the mosque

The Egyptian Authority publishes a monthly timetable (الهيئة المصرية العامة للمساحة) and Egyptian mosques follow it, not an app. A 1–3 minute difference between NIDA and the local mosque is normal and expected, because the Authority applies its own rounding and its own twilight convention.

So the app ships the fix for it: **per-prayer manual adjustment, ±30 minutes, in one minute steps** («ضبط يدوي»), saved per location. Show a line under it: *«لو أذان جامعك بيختلف عن التطبيق، ظبطه من هنا بدل ما تغيّر طريقة الحساب.»* That single feature prevents most one-star reviews of prayer apps.

**Target, not a measured result:** agreement with the Egyptian Authority's printed Cairo timetable within ±2 minutes across a full month. **UNVERIFIED**, the Authority's PDF was not fetched during this spec; the first person to build this should pull a month and record the deltas in `prayer/src/test/resources/egypt-authority-cairo-2027.csv`. Until that file exists, claim ±2 minutes to nobody.

### 4.8 Sanity rules the engine must enforce

- Times must be monotonically ordered: Fajr < Sunrise < Dhuhr < Asr < Maghrib < Isha. If not, log and fall back to the previous valid day rather than showing nonsense.
- Isha may cross midnight at high latitudes; key each prayer to its own solar day, never to "today" as a clock concept.
- If the device timezone differs from the location's timezone (user travelling, VPN, manual tz), show a one-line notice with both, and offer «استخدم توقيت الجهاز» / «استخدم توقيت المدينة».
- Recompute on: app open, `ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED`, `ACTION_DATE_CHANGED`, location change, method change, adjustment change. Never trust a cached list older than the last of those events.

---

## 5. Background operation, where prayer apps actually fail

The architecture is three layers, and each layer exists because the one above it is not reliable on its own.

```
AlarmManager (setAlarmClock)
      ↓ BroadcastReceiver  (AdhanReceiver / PreAdhanReceiver)
Foreground service, type=mediaPlayback  → MediaPlayer → audio out
      ↓
Notification (heads-up, with a Stop action)
```

### 5.1 Exact alarms and the permission

- Declare **`SCHEDULE_EXACT_ALARM`**. On Android 14+ (apps targeting 33+), this permission is **denied by default** for newly installed apps, including on restore-to-a-new-device. The app must check `alarmManager.canScheduleExactAlarms()` before every schedule call and, when false, show an in-app screen that opens `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM`.
- Register a receiver for **`AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`** and reschedule everything the moment the user grants it.
- **`USE_EXACT_ALARM` is worth using here, precisely because this build never goes to Play.** It is granted at install with no user step, which removes the whole permission dance. Google Play restricts it to alarm, timer and calendar apps and reviews the declaration; a sideloaded personal build is not reviewed, so declaring it is legitimate. Keep `SCHEDULE_EXACT_ALARM` in the manifest as well and keep the `canScheduleExactAlarms()` check: some devices and some user actions can still take exact alarms away, and the app must notice and say so rather than fail quietly.
- Use **`setAlarmClock(AlarmClockInfo(triggerAt, showIntent), operation)`** for the adhan, and for the pre-alert when the lead time is under 15 minutes. Why: `setAlarmClock` is the only alarm type that is not deferred by Doze, it wakes the device, and the system exits Doze shortly before it fires. It also shows the next alarm in the status bar, which for a prayer app is a feature, not clutter.
- `setExactAndAllowWhileIdle` is the fallback for the pre-alert only, and note its limit: it cannot fire more than **once per nine minutes per app** while the device is idle. A 15-minute lead never hits that; a 5-minute lead with two prayers in the same window can.
- PendingIntent request codes must be unique per (prayer × day offset), and the intent must carry `FLAG_IMMUTABLE`. Reuse the same PendingIntent per slot so a reschedule replaces rather than stacks.

### 5.2 Scheduling window

Schedule the next **7 days** of adhan alarms and pre-alerts. Top up daily with a `WorkManager` periodic job at 00:05 local, and top up again on every app open. Never schedule 30 days: after a timezone change or a method change, 30 stale alarms are worse than 7 fresh ones.

### 5.3 Boot, updates, and time changes

`RECEIVE_BOOT_COMPLETED` + a receiver for `BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`, `TIME_SET`, `TIMEZONE_CHANGED`, `DATE_CHANGED` → **reschedule only, never play**.

Android 15 (API 35) forbids a `BOOT_COMPLETED` receiver from starting a `mediaPlayback` foreground service, it throws `ForegroundServiceStartNotAllowedException`. So there is no "adhan on boot" path, and no catch-up playback for an adhan missed while the phone was off. If the app opens and a prayer was missed, it says so quietly («فاتك أذان المغرب»), it does not play it late.

If the adhan must survive before first unlock, mark the receiver `directBootAware` and keep the alarm schedule in device-protected storage. Otherwise skip it; do not half-implement it.

### 5.4 Notification permission and channels

- **`POST_NOTIFICATIONS`** (Android 13+) is a runtime permission. Ask for it in onboarding step 3, with one sentence about why, and never again after a denial, instead show a settings row that says it is off.
- Channels, created in `Application.onCreate`:

| ID | Importance | Sound | Purpose |
|---|---|---|---|
| `pre_adhan_v1` | HIGH | user's chosen alert tone | The "اقترب وقت الصلاة" heads-up. |
| `adhan_v1` | HIGH | **silent** | The playing-adhan notification (the sound comes from the service, not the channel). Has a Stop action. |
| `quiet_v1` | LOW | none | Missed prayer, schedule repair, permission problems. |

Channel settings are immutable after creation. If you ever need a different default sound, create `pre_adhan_v2` and delete v1. Do not try to mutate v1.

### 5.5 Playing the adhan

```kotlin
class AdhanService : Service() {
    override fun onStartCommand(...): Int {
        startForeground(NOTIF_ID, buildNotification(), FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        val mp = MediaPlayer().apply {
            setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build())
            setWakeMode(this@AdhanService, PowerManager.PARTIAL_WAKE_LOCK)
            setDataSource(file)
            setOnCompletionListener { stopSelf() }
            prepare(); start()
        }
        return START_NOT_STICKY
    }
}
```

- Manifest: `android:foregroundServiceType="mediaPlayback"`, plus `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK`.
- **Exact alarms are exempt from the foreground-service launch restrictions** (Android's own alarms documentation says so). That exemption is the whole reason this architecture works; do not replace the alarm with a `WorkManager` job, which is not exempt and will be delayed by Doze.
- Audio focus: request `AUDIOFOCUS_GAIN_TRANSIENT` and abandon on completion. Duck, never pause the user's music permanently.
- Volume: `USAGE_ALARM` routes to the alarm stream, which is what a muadhin should use. Offer «شغّل الأذان حتى لو الموبايل صامت» (default on). Note honestly in the settings subtitle that on some phones the alarm stream is also muted by Do Not Disturb, and the app cannot override that without notification-policy access.
- Cap playback at the file's length + 5 s, and always offer Stop. A five-minute adhan the user cannot silence is a one-star review.
- If audio fails to start (file missing, codec), post a quiet notification instead of failing silently.

### 5.6 Do Not Disturb, battery optimisation, and OEM killers

- **Battery optimisation:** for a personal build, declare `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` and send him straight to `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` from an onboarding row («خلي أندرويد ميقفلش التطبيق»). Play restricts that permission; nothing here does. Keep `ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS` as the fallback if the dialog does not appear.
- **OEM killers.** Detect `Build.MANUFACTURER` and show the matching steps, with a link to `dontkillmyapp.com/<vendor>`:
  - Xiaomi / Redmi / POCO (MIUI, HyperOS): Autostart on, Battery saver → No restrictions.
  - Oppo / realme / OnePlus (ColorOS, OxygenOS): Startup manager allow, battery "Allow background activity".
  - Samsung (One UI): Battery → Background usage limits → remove from "Sleeping apps" / "Deep sleeping apps".
  - Huawei / Honor: App launch → Manage manually, all three toggles on.
  - vivo / iQOO: Autostart on, high background power consumption allowed.
  This is the single highest-value screen in the app for real users, and the one that most apps hide. Give it a permanent row in Settings, not only in onboarding.
- **What Android now makes impossible, stated plainly and repeated in the app's help screen:**
  - A user can deny exact alarms, and then the app cannot guarantee the minute, only "approximately".
  - A user can force-stop the app; nothing fires until it is opened again.
  - A phone that is off has no alarms; there is no catch-up adhan.
  - Some OEM builds kill background services regardless of every setting above.
  - Full-screen takeover is not reliable: since Android 14, `USE_FULL_SCREEN_INTENT` is limited to calling and alarm apps, and Play revokes it for everything else. A sideloaded build is granted it at install and is not revoked, so an optional «شاشة أذان» can actually work here, but check `NotificationManager.canUseFullScreenIntent()` and treat it as a bonus. The heads-up notification plus audio is the mechanism that must work.
  - Notification trampolines (starting an activity from a notification tap through a service/broadcast) are blocked since Android 12; the notification's content intent must be a plain activity `PendingIntent`.

---

## 6. Adhan audio: downloaded from a source, never bundled

The app does not ship an adhan. It fetches one from a source, caches it, and plays the cached file. That is the design he asked for, and it is also the design that keeps the APK small and lets him change the voice without touching the code.

### 6.1 What this means in one paragraph

A list of sources is compiled into the app (the table below, all verified on 23 December 2026). He picks one, or pastes a URL of his own, or points at a file on his phone. The app downloads it once into its private storage, keeps it, and plays the cached copy from then on. Nothing is fetched at prayer time. If the download has never succeeded, §6.5 says exactly what happens instead, and the notification still fires on the second.

### 6.2 Sources, checked today

Every URL below was fetched on 23 December 2026 and returned a live audio response. Status, content type and byte size are what the server actually returned, not what a page claimed.

**A. AlAdhan CDN: `https://cdn.aladhan.com/audio/adhans/`** (linked from aladhan.com/download-adhans, which is still live)

| File | Who | Bytes | Status |
|---|---|---|---|
| `a1.mp3` | Ahmad al-Nafees | 3,418,938 | 200, `audio/mpeg` |
| `a2.mp3` | Hafiz Mustafa Özcan (Turkey) | 3,805,132 | 200, `audio/mpeg` |
| `a3.mp3` | "Adhan" from Karl Jenkins' Mass for Peace | 2,999,080 | 200, `audio/mpeg` |
| `a4.mp3` | Mishary Rashid Alafasy (Dubai One TV) | 5,375,044 | 200, `audio/mpeg` |
| `a7.mp3` | Mishary Rashid Alafasy | 3,881,483 | 200, `audio/mpeg` |
| `a9.mp3` | Mishary Rashid Alafasy | 4,114,842 | 200, `audio/mpeg` |
| `a11-mansour-al-zahrani.mp3` | Mansour Al-Zahrani | 3,358,625 | 200, `audio/mpeg` |

Serves `Accept-Ranges: bytes`, an `ETag`, and `Cache-Control: max-age=6048000` (about 7 days). It is a CDN built to serve these files, so repeated fetching is reasonable. Two honest notes: **there is no Makkah or Madinah file on this page any more** (older copies of the page had them), and **`a3` is not a mosque recording**, it is the adhan from a concert piece, so it will sound like one.

**B. Internet Archive: Haram recordings, direct files**

| Item | File | Bytes | Status |
|---|---|---|---|
| `AdhanAleshaaOfAlharamAlmakki8-12-1435` (Adhan al-Isha, Masjid al-Haram) | `AdhanAleshaa8121435.mp3` | 3,820,147 | 302 → 200, `audio/mpeg` |
| same item, Ogg copy | `AdhanAleshaa8121435.ogg` | 2,191,962 | in item metadata |
| `AdhanSheikhNasserQathami` (Nasser Al-Qathami, a Haram muadhin) | `AdzanNaserAlqathami.mp3` | 2,235,681 | 302 → 200, `audio/mpeg` |
| `AdhanMaghribIsha27-9-13` (Makkah, Maghrib, 27 Sep 2013) | `MakkahAdhanAl-maghrib27thSeptember2013.mp3` | 2,559,749 | in item metadata |
| same item (Isha) | `MakkahAdhanAl-isha27thSeptember2013.mp3` | 2,179,899 | in item metadata |

Download URL shape: `https://archive.org/download/<identifier>/<filename>`. Serves `Accept-Ranges: bytes`, so resuming works. This is the source that actually gives him the Haram, and it is the one to use. Note: **none of these items states a licence** (`licenseurl` and `rights` are both empty in the item metadata), so it is a personal-use source, not a cleared one.

**C. IslamCan: `https://www.islamcan.com/audio/adhan/azanN.mp3`** (N = 1 to 21)

21 files, all `audio/mpeg`, roughly 0.5 to 0.7 MB each (azan1 = 670,770, azan5 = 644,473, azan21 = 489,989). A small site on nginx with `Accept-Ranges: bytes`. It works, but it is somebody's hobby server: fetch one file once, keep it, do not poll it.

**D. Wikimedia Commons: the two Haram recordings, as video files**

`Adhan, Great Mosque of Mecca - Jan 21, 2013.webm` (9,359,941 bytes, `video/webm`, CC BY 3.0, Seyfula Islam) and `Maghrib Adhan at the Masjid al-Haram, Mecca - 25 Feb 2012.webm` (32,255,226 bytes, CC BY 3.0, 3omar Faruq), both downloadable from `upload.wikimedia.org`. They are video containers, so the app cannot use them directly; they are a source for him to extract audio from and then import as a file (§6.6).

**E. Two that do not work, so he does not go looking.** `mp3quran.net` is a Quran recitation library: its API responds, and there is no adhan section on it. `gph.gov.sa`, the Presidency that runs the two mosques, did not answer a request from here at all, and it publishes no public audio endpoint; there is **no official source** for Haram adhan audio, which is why the Haram recordings live on the Archive.

### 6.3 The download

- **Where:** `filesDir/adhan/<sha1(url)>.<ext>`, plus a small index (DataStore or a JSON file) holding url, sha256, byte count, `fetchedAt`, `ETag`.
- **How:** a `WorkManager` job with `NetworkType.CONNECTED`, unique work name derived from the URL, and a `Range` header for resume when the server sent `Accept-Ranges: bytes` (all three sources above do).
- **Integrity before it counts:** write to `<name>.part`, check the byte count against `Content-Length`, open it with `MediaMetadataRetriever` and require a duration over 10 seconds, then rename to the final name, then update the index. **A partial file must never be able to become the playable file.**
- **Never delete the good copy first.** Download the new file alongside the old one; only after verification does the old one get replaced. A failed download leaves a working adhan in place.
- **Retries:** three attempts with backoff (10 s, 60 s, 5 min), then give up quietly and show the state in Settings. No dialog, no notification about a download failure; it is not the user's problem until prayer time, and by then §6.5 covers it.
- **When it runs:** on first launch after the source is chosen, then a daily top-up at 03:00 local, then any time he taps «نزّل الآن». A 3 to 5 MB file on any connection is a few seconds; this is not a background problem worth engineering.
- **Storage:** cap 25 MB, keep at most 3 files, evict the oldest. One file is normally enough; the extras exist so a source change does not break the fallback.
- **Progressive playback: no.** Do not start playing a file that is still downloading. The wait is seconds, and a truncated adhan at the moment of prayer is exactly the failure this app exists to prevent.
- **If a URL starts 404ing:** keep the cached file, set the source status to «المصدر مش شغال، بنستخدم النسخة المحفوظة», and let him point at a new URL. The source is a setting precisely so URL rot costs a settings change, not a release.

### 6.4 Sources can change under the same URL

The app stores the `sha256` of what it downloaded. If a later fetch returns different bytes, it is treated as a new file: the old one stays as the fallback until the new one verifies, and the Settings row says the file changed. That is the whole protection against a URL quietly serving something else, and it costs one line of code.

### 6.5 When the download never happened, or he is offline at prayer time

This is the part that decides whether the app is trustworthy, so it is a fixed chain, in this order:

1. **The file cached for this prayer** (if per-prayer sources are configured).
2. **The last good file**, whichever prayer it was fetched for. The adhan text is the same; playing yesterday's file is the right answer at 4 a.m. with no network.
3. **A four-second bundled takbir tone** in `res/raw`. This is a tone, not an adhan, so it does not contradict "download it, do not bundle it", and it means silence is never the outcome.
4. **The notification's own sound.**

And underneath all four: **the alarm and the notification do not depend on the network, the file, or the download.** They are scheduled from the computed `Instant` (§4.5) and fire whether or not an audio file exists. The adhan audio is best-effort; the timing is not.

### 6.6 Replacing a source with his own file

Two ways, both ending in the same cache and the same playback path:

- **A URL he pastes** into Settings: any direct audio URL. It is fetched, verified and cached exactly like a built-in source, and labelled «مصدرك».
- **A file on his phone:** `ACTION_OPEN_DOCUMENT` with `audio/*`, copied into the cache, verified the same way, labelled «ملفك». This is the path for a Haram recording he has as a video: extract the audio once with any tool, import it, and the app never touches the network for it again.

Whatever the source, the Settings screen shows: the source name, its state, the size, when it was fetched, a «جرّب» button, and «غيّر المصدر». One screen, no hidden state.

### 6.7 What downloading actually costs him

- **It is not a licence.** Fetching a file from a public URL does not clear its rights; the copyright position is the same as bundling. What changes is that he redistributes nothing, and it stays on his phone. For a personal app that is the realistic answer, and it is the honest one: if he ever shares the APK, the audio is not in it.
- **Some servers will block or throttle.** A CDN will not; a hobby site might; a site that geo-blocks Egypt will fail from Egypt. The retry and the fallback chain exist for this, and the app must treat a 403 the same as a timeout.
- **URLs rot.** A working URL today can 404 next year, and nothing in the app can prevent it. That is why the source is a setting, why the cached copy is kept, and why a failed refresh never deletes a working file.
- **A file can be wrong.** Someone's upload may be a different recitation, a lecture with an adhan in the middle, or a concert piece (`a3` above). Listen once with «جرّب» before trusting it; the app cannot judge what is a good adhan.

---

## 7. Interface, "looks like a human made it", made concrete

The brief is a standard, not a mood. Here is the standard.

### 7.0 Compose and Material 3, pinned and held to a standard

The UI is Jetpack Compose, Material 3, no XML layouts anywhere, no `findViewById`, no `AppCompat` themes. Pinned: **Compose BOM `2026.12.00`** (which pins `compose.ui` and `foundation` at **1.13.1**), **`androidx.compose.material3:material3:1.5.0`**, `activity-compose 1.13.1`, `lifecycle-runtime-compose 2.11.1`, `core-splashscreen 1.2.0`. All verified on Google's Maven repository on 23 December 2026. If the BOM does not pin material3 at 1.5.0, declare 1.5.0 explicitly and check the resolved graph with `./gradlew :app:dependencies`.

"Highest standard" here is a checklist, not an adjective:

- **Material 3 components only**, from `androidx.compose.material3`, styled by our own `MaterialTheme` (colour, typography, shapes). No `material2`, no mixing.
- **Dynamic colour off.** `dynamicColor = false` everywhere: the palette in §7.3 is the brand, and a phone's wallpaper must not repaint it. That single default is why most Material apps look identical to each other.
- **Edge-to-edge mandatory.** `targetSdk 36` removes the opt-out; handle insets with `WindowInsets` and `Scaffold`, never with a manual status-bar padding constant.
- **Predictive back enabled** (`android:enableOnBackInvokedCallback="true"`), because Android 16 turns it on by default and an app that ignores it feels broken.
- **Adaptive layouts:** use `WindowSizeClass`; Home is a single column on a phone and two panes (times list + next prayer) on a tablet or unfolded device. Nothing stretches to 900 dp wide.
- **Our own `Typography` object** built from the Thmanyah fonts (§7.2), our own `Shapes` (§7.3), and the Material motion specs replaced by the two durations in §7.4.
- **Accessibility is part of the standard:** 48 dp minimum touch targets, 4.5:1 contrast, `contentDescription` on everything that is not text, font scale up to 2.0 without clipping, RTL checked by forcing it, and TalkBack reading the next prayer as one sentence.
- **Ripple stays.** Removing touch feedback to look custom is the tell of a designer who has not shipped.
- **Screenshot tests** on the five screens at 360 dp and 411 dp width, light and dark. A layout regression is a bug like any other.

### 7.1 The tells that make an app read as AI-generated (forbidden)

1. Purple/indigo gradients, glassmorphism, blurred colour blobs behind content.
2. Emoji as icons, ✨ sparkles, or "AI" shimmer effects anywhere.
3. Everything centred, everything 24 dp rounded, every card the same size.
4. Three identical feature cards with an icon, a bold line and two grey lines.
5. A three-slide onboarding tour that explains the app instead of doing anything.
6. Placeholder copy that explains itself («هنا يمكنك إدارة إعداداتك»).
7. Exclamation marks, «بكل بساطة», «الآن يمكنك», «دعنا نبدأ», "Welcome to your new...".
8. Material's default purple, default elevation shadows, default FAB.
9. Uniform 16 dp padding everywhere, no rhythm, no optical alignment.
10. A stock illustration of a mosque silhouette or a generic "Islamic pattern" tile.

If a screen could be produced by a prompt like "prayer app UI, modern, minimal", it is wrong. The reference is a printed Egyptian almanac: paper, ink, one accent, precise rules and numbers set with care.

### 7.2 Type

- **Headings and the wordmark: Thmanyah Serif Display** (خط ثمانية للعناوين), weights 400/700. **Body: Thmanyah Serif Text** or **Thmanyah Sans**, weights 400/500/700, the family ships both (font.thmanyah.com).
- **Licence.** The Thmanyah licence (font.thmanyah.com/licenses) permits commercial and personal use, permits embedding the font in apps and products, and permits shipping it **"only as part of a compiled, packaged or obfuscated product"**. What it forbids is redistributing the font files: selling them, hosting them, making them downloadable, or letting anyone extract them as font files. It also forbids modifying the font or making a derivative of it.
  - For this app, which never leaves his phone, embedding is simply fine. Put the `.ttf`/`.otf` in `res/font` and ship it. The redistribution clauses describe a situation this build does not create.
  - The one thing to avoid is publishing the font files themselves: do not commit them to a public repository, do not attach them to a release, do not put them on a CDN. A private repo is fine.
  - Do not subset, convert, rename or "optimise" the font. Modification is prohibited by the licence, and subsetting an Arabic font also breaks its shaping.
  - Do not use the eight-dots mark or the name «ثمانية» as the app's identity, or in a way that suggests the company endorses it. Using the typeface is not using the brand.
  - If it ever does leave his phone and he wants certainty in writing, the licence names its own contact for edge cases: `Ask@thmanyah.com`.
- **Fallback, only if he prefers it:** **IBM Plex Sans Arabic**, SIL OFL 1.1 (`github.com/IBM/plex`, "Copyright © 2017 IBM Corp. with Reserved Font Name Plex"), freely embeddable, modifiable and redistributable, and already the font his other app ships, so the two apps would read as one person's work. Nothing forces this choice; it is there if he likes the look or wants to keep the option of sharing later.
- Arabic typesetting rules: line height 1.65–1.75 for body, 1.25 for display; no letter-spacing on Arabic (ever); no faux bold, use the real weight; numerals in Latin form by default (`٠٥:١٥` optional in settings); do not justify.

### 7.3 Tokens

| Token | Light | Dark |
|---|---|---|
| `paper` (background) | `#F7F4EE` | `#0E0C0A` |
| `ink` (primary text) | `#14110E` | `#F2EEE6` |
| `inkMuted` | `#5B544C` | `#A79E92` |
| `rule` (hairlines) | `#DED7CA` | `#2A2621` |
| `accent` | `#1F5C4B` (deep green) | `#6FB39B` |
| `alert` | `#9B2C1F` | `#E08A7B` |

One accent only. No gradients. No shadows except a single 2 dp elevation on the adhan-playing notification card. Spacing scale: 4 / 8 / 12 / 16 / 24 / 32 / 48. Corner radius: **2 dp for cards, 4 dp for buttons, 8 dp for the bottom sheet only**, nothing is 20 dp. Hairline rules (1 px) do the work that cards usually do.

### 7.4 Motion

220 ms `ease-out` for state changes, 320 ms `ease-in-out` for the one hero transition (the countdown ring at the top of Home). The ring ticks once per minute, not per second. No bounce, no overshoot, no parallax, no confetti. A single mask-reveal of the wordmark on first launch, 320 ms, once per install, and it must be skippable by tapping.

### 7.5 The icon and the splash, both text, as asked

- **Icon:** adaptive icon, 108×108 dp with the 66 dp safe zone. Foreground = the word **نداء** set in Thmanyah Serif Display, optically centred, ink on paper; or, for legibility at 48 dp, the single letter **ن** with its dot as the only accent. Background = solid `paper`. Provide the **monochrome layer** so Android 13+ themed icons work (a pure-alpha silhouette of the same letter). No gradient, no mosque, no crescent, no star, no border.
- **Splash:** the platform `SplashScreen` API (`androidx.core:core-splashscreen`), `windowSplashScreenBackground = paper`, `windowSplashScreenAnimatedIcon = the wordmark vector`. No custom splash activity, no spinner, no progress bar, no "loading" text. When the app is ready, the wordmark stays where it is and the content fades in beneath it, so the splash and Home look like one screen rather than two.
- Android 12+ shows the icon at a fixed 240 dp circle; design the mark to survive being cropped to that circle.

### 7.6 Copy

Egyptian Arabic, second person, short. Numbers, not adjectives. No exclamation marks. Every string lives in `strings.xml` with Arabic as the default locale, there is no English build in v1, and the app is RTL-first: test with `android:supportsRtl="true"` and a forced RTL layout, never with hardcoded left/right.

Examples of the register:
- Home, next prayer: «المغرب بعد ٤٢ دقيقة», not «استعد لصلاة المغرب!».
- Permission screen: «محتاجين إذن التنبيهات عشان ننبهك قبل الأذان. من غير الإذن التطبيق مش هيقدر يعمل حاجة.»
- Empty/off state: «مفيش تنبيهات شغالة دلوقتي.»
- Error: «مش عارفين موقعك. اختار مدينتك من الإعدادات.»

---

## 8. Screens

**Onboarding (3 steps, no more):** location (GPS with a manual city fallback) → calculation method (pre-selected to Egyptian, with the angles visible) → notification + exact-alarm permissions. No feature tour, no "welcome" slide.

**Home:** the next prayer as the largest thing on screen with a countdown, a thin ring or rule that encodes the fraction of the interval elapsed, then today's five times as a quiet list with the current one marked by the accent colour, then a single row of actions: «الأذان شغال» toggle, «المدينة», «الإعدادات». One screen, no scrolling needed at 6.1".

**Times:** the month, one row per day, today pinned. Tap a day to see its five times. This is the screen that makes the app credible to someone who checks the mosque's printed table.

**Adhan:** the source (one of the verified URLs in §6.2, or a URL he pastes, or a file he picks), the download state of that source (متاح / بيتنزّل / مش متحمّل / المصدر مش شغال), a «نزّل الآن» button with a progress line, a «جرّب الأذان» button that plays the cached file, per-prayer enable, volume behaviour, and «شغّل حتى لو صامت».

**Settings:** location, method, madhab, per-prayer adjustments, pre-adhan lead time, adhan settings, notifications, background help (OEM steps + battery), about, licences, privacy (a single paragraph saying nothing is collected).

**States that must exist on every screen:** loading, empty, offline, permission-denied, location-unavailable, times-stale, error. Each with its own one-line copy. A screen without an error state is unfinished.

---

## 9. Data, storage, privacy

- `DataStore (Preferences)` for settings; `Room` for the cached 7-day schedule and the city table. Nothing else.
- `INTERNET` is declared, and used for exactly one thing: fetching the adhan audio file (§6). No other call leaves the device. No telemetry endpoint, no time API, no update check, no image loading from a URL.
- Location: `ACCESS_COARSE_LOCATION` first; `ACCESS_FINE_LOCATION` optional with a visible reason. Never `ACCESS_BACKGROUND_LOCATION`. Read once, cache the coordinate, never poll.
- No identifiers collected, no advertising ID (declare `AD_ID` permission absent), no crash reporting SDK. If a crash log is ever wanted, it is a user-initiated "export log" to a file they choose.
- No Data Safety form to fill in, because there is no store. The property it would have described still holds: no data collected, no data shared, nothing to declare.

---

## 10. Tests and acceptance

**Unit (`:prayer`, JVM, no device):** the three fixtures in §4.6, plus: DST transition day in Egypt (last Thursday of October 2026), a date that crosses midnight for Isha in London, a southern-hemisphere city (Cape Town) for sign errors, and the ordering invariant of §4.8.

**Instrumented:** alarm scheduled → device time moved forward → service starts and audio plays; permission denied → app shows the permission screen and does not crash; reboot → alarms rescheduled; timezone change → schedule rebuilt.

**Manual matrix:** a personal build has one test device, which makes each line below more important, not less. Run it on his own phone and on any other device he can borrow: force-stop, reboot, 8 hours idle overnight, airplane mode, battery saver on, DND on, and a manufacturer that is not the one he owns. Record whether the adhan fired and within how many seconds.

**Definition of done for v1:** a full week on the owner's own phone where every adhan fired within ±10 seconds of the computed time, including at least one night in Doze and one reboot.

---

## 11. Build and install

- **Signing:** a personal build still wants one stable signing key. With a fixed key, each new build installs over the last one and keeps every setting and the scheduled alarms; with a new key every time, Android refuses the update and he starts from zero. Generate the keystore once, keep it outside the repo (and a copy somewhere he will still have in a year), never commit it.
- **Build:** `./gradlew :app:assembleRelease`, then `adb install -r app/build/outputs/apk/release/app-release.apk`. Keep the `versionCode` moving so a rollback is possible by reinstalling an older APK he kept.
- **No store, no review, no declarations.** That is why §5.1 can use `USE_EXACT_ALARM` and §5.6 can ask for the battery-optimisation exemption directly. Nothing here waits on Google.
- If it ever does go to Play, the four things that would need declaring are: exact alarm usage, the `mediaPlayback` foreground service type, the notification permission rationale, and a Data Safety form that honestly says nothing is collected.

---

## 12. File layout

```
app/src/main/java/com/ziadev/nida/
  NidaApp.kt                 Application: channels, WorkManager init
  di/                        one small manual object graph (no Hilt at this size)
  ui/home/                   HomeScreen, NextPrayerRing, PrayerRow
  ui/times/                  MonthScreen
  ui/settings/               SettingsScreen, MethodPicker, AdjustScreen
  ui/onboarding/             LocationStep, MethodStep, PermissionStep
  ui/theme/                  Color.kt, Type.kt (Thmanyah fonts), Shape.kt, Motion.kt
  ui/components/             Wordmark, Hairline, SectionHeader, StateBlock
  schedule/                  AlarmScheduler, AdhanReceiver, PreAdhanReceiver,
                             BootReceiver, TimeChangeReceiver, RescheduleWorker
  audio/                     AdhanService, AdhanPlayer, AudioRepository
  download/                  AdhanSource (url table), AdhanDownloader (resume, verify,
                             atomic rename), AdhanCache (index, eviction, fallback chain)
  data/                      SettingsStore (DataStore), ScheduleDao (Room), CityTable
  location/                  LocationProvider, CitySearch
prayer/src/main/kotlin/com/ziadev/nida/prayer/
  PrayerEngine.kt            wraps adhan2, applies elevation + adjustments
  Methods.kt                 method table with Arabic labels
  Models.kt                  Prayer, PrayerDay, Instant-based
prayer/src/test/kotlin/...   the fixtures from §4.6
app/src/main/res/font/       thmanyah_*.ttf  (not committed to a public repo)
```

---

## 13. Limits and honest caveats

1. **The prayer numbers are cross-checked, not certified.** Two independent published services agree with each other to ±1 minute for Cairo on 23 Dec 2026 (§4.6). Neither is the Egyptian Authority's own table. The ±2 minute target against that table is a target until someone builds the CSV.
2. **Twilight is a convention.** Fajr and Isha will differ by minutes from another app or another mosque and both will be defensible. The manual adjustment feature exists for exactly this.
3. **The Thmanyah licence was read, not negotiated.** It permits embedding in an app and restricts redistributing the font files. For a personal app that never leaves his phone, that is settled. It would need a second look only if the APK or the repo is ever shared.
4. **The recording he chooses is his own call, and downloading is not a licence.** Personal use is not a distribution question, so a Haram item from the Archive or an aladhan file is his to fetch. Nothing is bundled, so nothing travels with the APK, which is the one real advantage of the download model.
5. **`USE_EXACT_ALARM` is a Play restriction, and there is no Play here.** On a sideloaded build it is granted at install. Keep the `canScheduleExactAlarms()` check anyway, because a device or a user can still take exact alarms away.
6. **OEM behaviour is not testable from here.** The Xiaomi/Samsung/Oppo matrix in §10 is a promise the builder has to keep on real hardware.
7. **Versions are pinned to 22 and 23 Dec 2026.** Kotlin, AGP and Gradle were verified on 22 Dec; Compose BOM 2026.12.00, material3 1.5.0 and the AndroidX set on 23 Dec from Google's Maven. They move monthly; re-verify at the start of the build.
8. **Nobody else is testing this.** A personal app has no beta users and no crash reports. The matrix in §10 collapses to his own phone, which makes the first week the real test: if the adhan misses once, that is the whole failure, and he is the one who discovers it.
9. **The source list is a snapshot taken today.** Four sources answered and two did not: mp3quran has no adhan section, and gph.gov.sa did not respond at all. Two of the working sources state no licence for the files. URLs rot, CDNs change policy, and a 200 today is not a 200 in a year; the app is built so that costs a settings change, not a release.
10. **Nothing here was compiled.** This is a specification; no line of it has been through a compiler or a device.
11. **The name is a preference now, not a legal question.** No store search or trademark check matters for a personal app. The reason to fix it at the start is narrower and harder: the package name follows it, and the package name cannot change after the first install.

---

## 14. Decisions for Ziad

1. **Font:** Thmanyah embedded is fine for a personal app and is the recommendation. IBM Plex Sans Arabic stays on the table only if he prefers the look, or wants to keep the option of sharing the app later without thinking about it.
2. **Adhan source:** which of the verified sources is the default. The Archive items are the Haram ones (`AdhanAleshaaOfAlharamAlmakki8-12-1435` for Isha from the Haram, `AdhanSheikhNasserQathami` for Al-Qathami); the aladhan CDN has cleaner files but no Makkah or Madinah entry any more. If he already has a recording he loves, a file of his own is the shortest route and needs no source at all.
3. **Name:** confirm **نداء / `com.ziadev.nida`** before the first build, because the package name is the one thing that cannot change later. The word itself can still be changed in the launcher.
4. **Qibla and Hijri date:** out of v1 on purpose. Say the word and they become v1.1.

---

*Prepared 23 December 2026. Every version, licence and number in this document was checked against its source on that date; the sources are named inline so they can be re-checked before the build starts.*
