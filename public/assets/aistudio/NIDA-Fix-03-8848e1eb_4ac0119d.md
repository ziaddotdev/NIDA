# نداء: المواقيت والواجهة، ملف واحد (Fix-03)

**ده بديل Fix-02 كله. الكود الكامل للملفات في §10 في الآخر، جاهز للنسخ، ومعه اللولب القديم كملحق في §11.**

اللي اتغيّر عن Fix-02 في تلات حاجات، وزيادة واحدة صغيرة:

1. **دايرة الصلاة بقت `LoadingIndicator` بتاع جوجل**، النسخة اللي بتاخد `progress`، بأشكال من `MaterialShapes`. اللولب اللي رسمناه اتشال من الشاشة، وكوده لسه موجود في §11 لو رجع له.
2. **الأرقام هندية** (٠١٢٣٤٥٦٧٨٩) في كل حاجة بتتقرا، بدالة مكتوبة بإيدنا مش بـ`Locale`.
3. **النص تحت الشكل مش جواه**، وده مش اختيار جمالي: `LoadingIndicator` شكل مليان مفيش فيه فتحة، فالعدّاد فوقه بيبقى حبر على حبر. التفاصيل في §2.
4. زيادة صغيرة على الطلب: **سطر النسبة** تحت العدّاد، عشان النسبة تفضل مقروءة والشكل مش بيرسم track ولا رقم. سطر واحد، وطريقة شيله في §2.5.

## 0. مفيش ريبو، فده مش diff على شجرتك

زي Fix-02: مفيش ريبو لنداء في حساب `ziaddotdev`، فمفيش «السطر رقم كذا في الملف كذا». الملفات هنا جديدة بتتحط في المشروع، مش تعديل على ملفات موجودة.

## 1. السبب الجذري، مختصر

الستة كلهم كانوا متأخرين ١٤ ساعة بالظبط، والدقايق زي ما هي:

| الصلاة | الحقيقي (٢٢ ديسمبر، القاهرة) | التطبيق | الفرق |
|---|---|---|---|
| الفجر | ٠٥:١٤ | ١٩:١٤ | +١٤ |
| الشروق | ٠٦:٤٧ | ٢٠:٤٧ | +١٤ |
| الظهر | ١١:٥٥ | ٠١:٥٥ | +١٤ |
| العصر | ١٤:٤١ | ٠٤:٤١ | +١٤ |
| المغرب | ١٧:٠١ | ٠٧:٠١ | +١٤ |
| العشاء | ١٨:٢٣ | ٠٨:٢٣ | +١٤ |

الدقايق سليمة في الستة، يعني الحساب الفلكي والـ`Instant` اللي طالع من المكتبة صح، والغلط كله في الطريق من الـ`Instant` للي بيتكتب على الشاشة. الـ١٤ مش رقم واحد، دول غلطتين راكبين على بعض:

1. **+٢: المنطقة اتطبقت مرتين.** حاجة زي `LocalDateTime.of(date, time).toInstant(ZoneOffset.UTC)` أو `plusHours(2)` مكتوبة بإيد.
2. **+١٢: خلط ١٢/٢٤.** الساعة بتتطبع بـ`(h + 12) % 24` أو بـ`hh` مع رقم ٢٤ ساعة.

**الإثبات من العدّاد:** الساعة كانت ٨:٠٥ والظهر ١١:٥٥، يعني فاضل ٣ س و ٥٠ د. التطبيق كتب ٥ س و ٥٠ د. و ٨:٠٥ + ٥:٥٠ = ١٣:٥٥، بالظبط ١١:٥٥ + ٢. يعني الـ+٢ جوه الوقت، والـ+١٢ في العرض بس.

عشان كده الإصلاح مش «اطرح ١٤»، ده ترقيع هيكسر في الصيف. الإصلاح إن التحويل يحصل في مكان واحد، وده اللي `PrayerClock.kt` بيعمله.

**دور على الحاجات دي في مشروعك** (هي اللي بتعمل الـ+٢ والـ+١٢):

```
toInstant(ZoneOffset.UTC)      ZoneOffset.UTC      atZone(ZoneOffset.UTC)
plusHours(2)                   hours + 2           "+02"      "GMT+2"
% 12                           + 12                ofPattern("hh      SimpleDateFormat("hh
Calendar.HOUR (مش HOUR_OF_DAY) TimeZone.getDefault
```

## 2. الدايرة بقت كومبوننت جوجل: `LoadingIndicator`

### 2.1 التوقيع، من المرجع مش من الذاكرة

التوقيع اللي في الكود هو اللي في `androidx.compose.material3.LoadingIndicator`، الموجود من `material3` **١.٥.٠** (النسخة اللي السبيك مثبّتها في §3):

```kotlin
@ExperimentalMaterial3ExpressiveApi
@Composable
fun LoadingIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = LoadingIndicatorDefaults.indicatorColor,
    polygons: List<RoundedPolygon> = LoadingIndicatorDefaults.DeterminateIndicatorPolygons,
)
```

اللي بياخد `progress` بيرسم الشكل عند النسبة اللي انت بتبعتها، وبيمشي بين الـ`polygons` على طول النسبة. النسخة التانية (من غير `progress`) بتلف لوحدها على طول، ودي **ممنوعة** في السبيك §7.4 («مفيش أنيميشن مالوش نهاية»)، فمش مستخدمة هنا أصلاً.

الشرط اللي في المرجع ومهم: `polygons` لازم فيها **اتنين على الأقل**، وإلا `IllegalArgumentException`. احنا باعتين ستة.

### 2.2 النداء في الشاشة

```kotlin
LoadingIndicator(
    progress = { progress },
    modifier = Modifier.size(INDICATOR_SIZE),
    color = indicatorColor,
    polygons = PRAYER_POLYGONS,
)
```

`progress` هو `PrayerClock.progress(previous, target, now)`، يعني نسبة الوقت اللي عدّى من الفترة، من ٠ لـ١، بنفس اللي كان بيحرّك اللولب. مفيش رقم جديد ومفيش حساب جديد في الشاشة.

اللون `ink`، وبيتحول `accent` في آخر ١٥ دقيقة، زي قاعدة §7.4.1 بالحرف. اللون بيتحرك في ٤٢٠ms بنفس المنحنى.

الحجم ٢٠٠dp، نفس صندوق اللولب. الشكل بيتمط في المربع اللي انت بتديهوله، فتكبّره أو تصغّره من كونست واحد.

حاجة صغيرة في التوكنز: `LoadingIndicator` بيرسم الشكل في «الحجم النشط» جوه الكونتينر، وده أصغر من الكونتينر نفسه (٤٨dp كونتينر و٣٨dp نشط في توكنز M3). يعني الشكل المرسوم جوه الـ٢٠٠dp هيبان حوالي ٧٩٪ من الصندوق. لو طلع أصغر من اللي في دماغك على الجهاز، كبّر `INDICATOR_SIZE` لحد ما يبان صح، مفيش حاجة تانية بتتأثر.

### 2.3 الأشكال الستة، وليه دول

```kotlin
MaterialShapes.Pill
MaterialShapes.Oval
MaterialShapes.Cookie4Sided
MaterialShapes.Cookie6Sided
MaterialShapes.Cookie12Sided
MaterialShapes.Circle
```

ليه السلسلة دي بالظبط:

1. **الترتيب ليه اتجاه واحد.** عدد الأضلاع بيزيد: صفر (بيضاوي ممدود) ← ٤ ← ٦ ← ١٢ ← دايرة. العين بتقرا سفر في اتجاه واحد، مش وميض بين أشكال عشوائية. لو حطيت `SoftBurst` وبعدها `Pentagon` وبعدها `Oval`، الشكل بيروح وييجي ومش بيقول حاجة.
2. **كلهم محدّبين ومستديرين.** مفيش شكل فيهم بيتقاطع مع نفسه وقت المورف، ومفيش زوايا حادة بتطلع في نص الطريق.
3. **مفيش شكل «إنذار».** `Sunny` و`SoftBurst` و`Boom` و`Flower` بيقروا كتنبيه أو كديكور، والتطبيق ده مفيهوش ديكور (السبيك §7.1).
4. **الأول والآخر ليهم معنى في الشاشة.** `Pill` هو عدسة ممدودة، وهي نفس شكل `StateGlyph` وقت «بين الصلوات» (§3). و`Circle` هي نفس الدايرة اللي `StateGlyph` بيرسمها وقت «داخل وقت الصلاة». يعني وقت الأذان، المؤشرين بيقولوا نفس الحاجة بنفس الشكل.
5. **ستة، واحدة لكل فترة.** الفترة بين كل صلاة واللي بعدها بتاخد الشكل من أوله لآخره، فالستة مواقيت = ست فترات في اليوم، كل واحدة بتتقفل على دايرة.

المورف بين كل شكلين بياخد خُمس النسبة، يعني كل خُمس من الوقت بيغيّر شكل. لو حبيت الشكل يتغيّر أسرع أو أبطأ، زوّد أو قلّل عدد الأشكال، مش محتاج تلمس حاجة تانية.

### 2.4 الحاجة اللي لازم تعرفها: الشكل مليان

`LoadingIndicator` بيرسم **شكل مليان** بلون واحد. مفيش track، ومفيش فتحة في النص، ومفيش نسبة مكتوبة. يعني:

- **النص جوه الشكل مش هيبان.** «الظهر» و«٣:٥٠» لو اتحطوا فوق شكل حبر مليان، بيبقوا حبر على حبر. عشان كده الشكل فوق والنص تحته في `Column` واحد، والشكل لسه هو الهيرو بحجمه ٢٠٠dp.
- **ده كمان بيشيل برانش الـfont scale** اللي كان في Fix-02 (النص تحت اللولب فوق ١.٥×). مفيش حاجة جوه صندوق ممكن تتقص، فمفيش برانش.
- **لو عايز النص جوه بأي شكل**، الطريق الوحيد إنك ترسم الشكل بإيدك مع فتحة في النص، وده معناه ترجع للولب أو لحلقة، والاتنين مرفوضين في §7.4.7. القرار هنا: شكل جوجل، والنص تحته.

### 2.5 النسبة: الشكل لوحده مش بيقول رقم

المورف بيقول «الوقت بيتحرك»، مش «فاضل ٣:٥٠» ولا «عدّى ٦٢٪». عشان كده في سطر واحد تحت العدّاد:

```
عدّى ٦٢٪
```

سطر واحد، `labelMedium`، `inkMuted`، جاي من الـViewModel زي أي نص تاني (`percent`). لو مش عايزه، شيل `Text(text = state.percent, ...)` من `NextPrayerCountdown` وامسح `percent` من `HomeUiState`، والباقي مش بيتأثر.

## 3. المؤشّر المتغير الشكل، زي Fix-02 بالحرف

`StateGlyph` بتاع §7.4.2 ما اتغيّرش: شكل واحد مقفول، ٢٤dp على الهوم، وبيغيّر شكله مع حالة اليوم. الشكل هو المعنى، واللون بس بيأكد، فاللي عنده عمى ألوان بيقراه زي أي حد.

| الحالة | نصف القطر الرأسي `a` | الأفقي `b` | الإطار | الخط الداخلي | المعنى |
|---|---|---|---|---|---|
| بين الصلوات | ٧.٢dp | ٣.٦dp | `inkMuted` ١.٥dp | `rule` من `-b` لـ`+b` | عدسة ضيقة: الوقت فتحة، وهي مفتوحة |
| داخل وقت الصلاة | ٨.٤dp | ٨.٤dp | `accent` ١.٥dp | `accent`، ±١٤dp، بيعدي الخط | دايرة كاملة: النداء طالع |
| بعد آخر صلاة | ٢.٠dp | ٩.٦dp | `rule` ١.٥dp | `rule`، ±٩.٦dp | خط مسطح: اليوم اتقفل |

الحركة ٥٢٠ms على `CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)`، وطول الذراع بيتحرك معاها عشان الشكل يبقى صالح في كل نقطة بين الاتنين. ومكانه: أول سطر الصلاة الجاية، على خط شعرة بيجري لآخر عمود المحتوى.

مين بيحدد الحالة: الـViewModel، بتلات قواعد صريحة:

- `previous == ISHA` ← `Closed`.
- `previous.isPrayer` ← `InPrayer`.
- غير كده ← `Between`.

الشروق مش صلاة، فالفترة بين الفجر والشروق بتتحسب `InPrayer`، واللي بعد الشروق `Between`.

## 4. سيكوينس تغيير الصلاة

ده الـ«هيرو مومنت» الوحيد في الشاشة، و٣٢٠ms في التلاتة:

1. `animateTo(1f, 160ms)` على `EASE_EMPHASIZED`: الشكل بيقفل على دايرة كاملة.
2. `snapTo(0f)`: فريم واحد، من غير أنيميشن.
3. اسم الصلاة الجاية والعدّاد بيتقلبوا لبعض بـ`Crossfade` ١٦٠ms، والفترة الجديدة بتبدأ من صفر.

السبب زي Fix-02: لو خليت الشكل يرجع من ٠.٩٨ لـ٠ بأنيميشن، بيتقري كأنه فك لفة، مش بداية جديدة.

**حاجة جديدة لازم تعرفها:** في اللولب كان الـsnap رجوع خط رفيع لمكانه، فمش باين. في الشكل المليان، الـsnap معناه إن الدايرة تبقى عدسة في فريم واحد. القفزة دي بتتغطى بالـcrossfade بتاع النص في نفس الـ١٦٠ms، وبتتقري كبداية فترة، وده المعنى المطلوب. لو حسّيتها تقيلة في الإيد، البديل أربع سطور: بدل الـsnap، غلّف `LoadingIndicator` في `animateFloatAsState` على `alpha` من ١ لـ٠ في ١٦٠ms، وبعدها ابدأ من صفر وارجع لـ١. قولّي وأعمله.

`animateFloatAsState` اللي كانت جوه `NextPrayerSpiral` في §7.4.1 بقت في `rememberIndicatorProgress`، واللي بيمسك `Animatable` واحد للتلات بيت دول. الـ٤٢٠ms والـeasing زي ما هما.

وفيه حاجة صغيرة من Fix-02 لسه موجودة: الـ`LaunchedEffect` التاني مقفول بـ`closing`، عشان لو الدقيقة عدّت في نص السيكوينس ميرجعش يحرك الشكل لتحت.

## 5. الخمس إصلاحات، لسه موجودة

| العيب | السبب المرجّح | الإصلاح في `NidaHome.kt` |
|---|---|---|
| فراغ ميت في النص | `Spacer` بوزن كبير أو `SpaceBetween` على عمود بياخد الشاشة كلها | إيقاع ثابت ٣٤ / ١٤ / ٣٠، والمحتوى كله في `Column` بيتسكرول، وشريط الأزرار تحت لوحده |
| الرقم «٠» الزيادة | نص متجمّع بإيد (`Text("0" + ...)`) أو `AnimatedContent` سايب قيمته الأولى | العدّاد نص واحد من `String.format` في الـViewModel، مفيش أي تجميع في الشاشة |
| المؤشّر ناقص أو سبينر | `drawArc` من غير `track` كامل، أو حلقة أصلاً | الشكل المليان بيتحرك مع النسبة، وفوق كده سطر النسبة المئوية، فمفيش حالة «مفيش مؤشر» |
| المعلومة مكررة | جملة فوق الشكل + نفس الأرقام جواه | العدّاد مرة واحدة تحت الشكل، وفوقه سطر واحد: «الصلاة الجاية» + المؤشّر |
| الصف مش مقروء | `SpaceBetween` بين الاسم والوقت | خط رفيع ١dp بينهم، فالصف بيتقري كسطر واحد زي جدول مطبوع |

زيادة على كده، العدّاد لسه `ink` مش `accent`. §7.4.1 بتقول العدّاد بـ`ink`، والأكسنت بقى معناه حاجة واحدة بس: آخر ١٥ دقيقة قبل الأذان. الأكسنت دلوقتي على لون الشكل، مش على الرقم.

والـ«معلومة مكررة» بقت أنضف: قبل كده كان فيه جملة فوق الحلقة ونفس الأرقام جواها. دلوقتي فيه سطر واحد فوق الشكل («الصلاة الجاية» + المؤشّر)، والشكل، وتحته الاسم والعدّاد والنسبة. مفيش رقم بيتكرر مرتين.

## 6. التوصيل: الـViewModel هو اللي بيحسب، الشاشة بتعرض

الشاشة مبتحسبش وقت خالص. بتاخد `HomeUiState` جاهزة، وفيها الحقول دي:

| الحقل | إيه ده | مين بيحسبه |
|---|---|---|
| `progress` | نسبة الوقت اللي عدّى من الفترة، من ٠ لـ١ | `PrayerClock.progress` |
| `percent` | «عدّى ٦٢٪» | الـViewModel، من نفس الـ`progress` |
| `leadStart` | النسبة اللي عندها الأكسنت يبدأ، يعني `1 - 15 / دقايق الفترة` | الـViewModel |
| `dayState` | `Between` أو `InPrayer` أو `Closed` | الـViewModel، بالقواعد التلاتة في §3 |
| `announcement` | جملة واحدة للـTalkBack | الـViewModel |

`announcement` موجود عشان نفس قاعدة Fix-01: مفيش حرف واحد في الشاشة بيتكتب برة دالة الفورمات. جملة الـTalkBack نص، فبتتجمّع في الـViewModel زي أي نص تاني.

### 6.1 الأرقام: القرار، والتنفيذ

**القرار: هندية (٠١٢٣٤٥٦٧٨٩) في كل الواجهة.** ده بيحسم التعارض اللي كان في السبيك بين §7.2 (لاتيني افتراضي، والهندي «اختياري في الإعدادات») و§7.6 (كل الأمثلة مكتوبة هندي). من هنا ورايح، §7.2 تتقرا كده: الأرقام هندية، ومفيش خيار لاتيني في v1.

**إزاي:** دالة صغيرة في `PrayerClock.kt` اسمها `NidaDigits`، بجدول عشرة حروف، بتحوّل أي ASCII رقم لهندي:

```kotlin
object NidaDigits {
    private const val ARABIC = "٠١٢٣٤٥٦٧٨٩"

    fun of(text: String): String = buildString(text.length) {
        for (ch in text) append(if (ch in '0'..'9') ARABIC[ch - '0'] else ch)
    }

    fun of(value: Long): String = of(value.toString())
    fun of(value: Int): String = of(value.toLong())
}
```

**ليه مش `Locale`:** `ar-EG-u-nu-arab` بيرجع هندي على معظم الأجهزة ولاتيني على بعضها، وتليفون لغته الافتراضية مش عربية بيتجاهلها، و`Locale` بتتغيّر تحت التطبيق (لو المستخدم غيّر لغة النظام) فتخلي شاشة واحدة فيها نظامين أرقام. عشرة حروف في جدول مش بتعمل حاجة من دول، والنتيجة واحدة على كل جهاز.

**فين بتتطبق:** المواقيت (`٠٥:١٤`)، العدّاد (`٣:٥٠`)، التاريخ، النسبة (`٦٢٪`)، وجملة الـTalkBack. `PrayerClock.format` بترجّع هندي بنفسها، فأي شاشة بتاخد منها وقت بتاخده هندي من غير ما تعمل حاجة. أي رقم تاني في الشاشة بيتحول في الـViewModel قبل ما يدخل `HomeUiState`.

**القاعدة اللي بتتنفذ:** ممنوع لاتيني وهندي في نفس الشاشة. المصدر (`PrayerClock`, المكتبة, الاختبارات) بيفضل ASCII، والتحويل بيحصل عند الحدود بس: في `format` وفي الـViewModel.

### 6.2 كود الـViewModel

```kotlin
private val zone: ZoneId = ZoneId.of("Africa/Cairo")

/**
 * The pattern stays Latin (`-u-nu-latn`) and the digits are converted by [NidaDigits] after
 * it. That is the point of Fix-03 §6: the locale decides the words of the date, our table
 * decides the digits, so no phone can mix the two.
 */
private val DATE = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.forLanguageTag("ar-EG-u-nu-latn"))

/** §4.5: same lead as the pre-adhan notification. */
private const val LEAD_MINUTES = 15

fun state(now: Instant): HomeUiState {
    val today = LocalDate.now(zone)
    val day = engine.day(today, zone)
    val tomorrow = engine.day(today.plusDays(1), zone)
    val next = PrayerClock.next(day, tomorrow, now) ?: error("no next prayer")

    val left = PrayerClock.countdown(next.target.instant, now)
    val progress = PrayerClock.progress(next.previous.instant, next.target.instant, now)
    val percentDone = (progress * 100f).roundToInt()

    val intervalMinutes = Duration.between(next.previous.instant, next.target.instant).toMinutes()
    val leadStart = if (intervalMinutes <= 0L) 1f
        else (1f - LEAD_MINUTES.toFloat() / intervalMinutes.toFloat()).coerceIn(0f, 1f)

    val dayState = when {
        next.previous.prayer == Prayer.ISHA -> DayState.Closed
        next.previous.prayer.isPrayer -> DayState.InPrayer
        else -> DayState.Between
    }

    return HomeUiState(
        city = "القاهرة",
        dateLabel = NidaDigits.of(DATE.format(today)),
        nextPrayerName = next.target.prayer.arabic,
        countdown = NidaDigits.of(String.format(Locale.ROOT, "%d:%02d", left.hours, left.minutes)),
        percent = "عدّى " + NidaDigits.of(percentDone) + "٪",
        progress = progress,
        leadStart = leadStart,
        dayState = dayState,
        announcement = NidaDigits.of(
            String.format(
                Locale.ROOT,
                "%s بعد %d س و %d د، عدّى %d بالميّة من الوقت",
                next.target.prayer.arabic,
                left.hours,
                left.minutes,
                percentDone,
            ),
        ),
        rows = day.ordered().map { m ->
            PrayerTimeRow(
                name = m.prayer.arabic,
                time = PrayerClock.format(m.instant, zone),
                isCurrent = m.prayer == next.previous.prayer && m.prayer.isPrayer,
                muted = !m.prayer.isPrayer,
            )
        },
        adhanEnabled = settings.adhanEnabled,
    )
}
```

محتاج `import kotlin.math.roundToInt`.

**الـtick.** الشاشة مش بتحسب: الـViewModel بيبعت `progress` و`countdown` و`percent` جديدين كل ما الوقت يتغير، والشكل بيمشي عليهم في ٤٢٠ms. مصدر حقيقة واحد، والنتيجة على الشاشة هي هي.

**التوصيل في تلات خطوات:**

1. الـengine يرجّع instants، مش ساعات: `PrayerDay(date, List<PrayerMoment>)` وجوه `Instant`. ممنوع `LocalTime` ولا نص.
2. الـViewModel يبني `HomeUiState` من `PrayerClock` وبس.
3. الشاشة: بدّل الـroute القديم بـ`NidaHome(state, onToggleAdhan, onOpenCity, onOpenSettings)`.

## 7. التوكنز والأدوار

مفيش لون ولا مقاس مخترع في الملف. كل حاجة من §7.3 و§7.2، والربط بأدوار الماتيريال 3:

| التوكن | لايت | دارك | دور M3 في الكود |
|---|---|---|---|
| `paper` | `#F7F4EE` | `#0E0C0A` | `colorScheme.background` |
| `ink` | `#14110E` | `#F2EEE6` | `colorScheme.onSurface` |
| `inkMuted` | `#5B544C` | `#A79E92` | `colorScheme.onSurfaceVariant` |
| `rule` | `#DED7CA` | `#2A2621` | `colorScheme.outlineVariant` |
| `accent` | `#1F5C4B` | `#6FB39B` | `colorScheme.primary` |

الشكل بياخد `colorScheme.onSurface`، يعني `ink` في اللايت و`F2EEE6` في الدارك، والاتنين مقروئين على `paper` من غير أي حساب. ولما يتحول `accent` في آخر ١٥ دقيقة، التحول بيحصل على نفس التوكن `primary` اللي في الثيم، فالدارك بيبقى `6FB39B` لوحده.

الأدوار: `headlineLarge` لاسم الصلاة، `displayLarge` للعدّاد (٥٦sp بسقف ١.٣× على الـfont scale)، `titleSmall` للسطور الصغيرة، `bodyLarge` لصفوف المواقيت، `labelMedium` للتاريخ و«ساعة : دقيقة» وسطر النسبة، `labelLarge` لأزرار الشريط السفلي.

المسافات من سلم §7.3 (٤ / ٨ / ١٢ / ١٦ / ٢٤ / ٣٢ / ٤٨) ومفيش حاجة براه. الإيقاع الرأسي ١٦ / ٣٤ / ١٤ / ٣٠، والمسافة بين الشكل والنص ١٦dp، وبين العدّاد والنسبة ٤dp.

**اعتمادية واحدة تستحق ذكر:** `MaterialShapes` و`RoundedPolygon` جايين من `androidx.graphics:graphics-shapes`، و`material3` ١.٥.٠ بيجيبه معاه. لو الـIDE مالقاش `RoundedPolygon`، ضيف `implementation("androidx.graphics:graphics-shapes:...")` بالإصدار اللي الـBOM بيحدده. مش محتاج تضيفه لو `material3` نسخة ١.٥.٠ وموجود في الـclasspath.

## 8. إيه اللي اتغيّر عن Fix-02، وإيه اللي لسه محتاج قرارك

**اتغيّر:**

1. `NextPrayerSpiral` اتشال من الشاشة. مكانه `LoadingIndicator(progress = ...)` بأشكال `MaterialShapes`.
2. اللولب نفسه لسه في الملف، في §11 كملحق، بكوده كامل ومستورداته، ومش بيتستدعى من أي حاجة.
3. النص (الاسم والعدّاد) بقى تحت الشكل، مش جواه، والبرانش بتاع الـfont scale اتشال.
4. `HomeUiState` زادت `percent`.
5. الأرقام كلها هندية، و`PrayerClock.format` بترجّع هندي، وفيه `NidaDigits` واختبارين جداد ليها.
6. الـ`Animatable` بقى اسمه `rememberIndicatorProgress`، ونفس التلات بيت.
7. لون الشكل بيتحول `accent` في آخر ١٥ دقيقة (`animateColorAsState` ٤٢٠ms)، وده اللي كان اللولب بيعمله بخط تاني.
8. `StateGlyph` والخمس إصلاحات والاختبارات زي ما هما.

**محتاج قرارك:**

1. **النص تحت الشكل.** مش اختياري مع الشكل المليان: مفيش فتحة في النص. لو الشكل نفسه عاجبك بس عايز الرقم جواه، الطريق الوحيد إننا نرسم شكلنا، وده اللي انت لسه رافضه. القرار: شكل جوجل + نص تحته.
2. **سطر النسبة.** موجود (`عدّى ٦٢٪`). لو مش عايزه، شيله بسطر واحد زي ما في §2.5.
3. **القفزة وقت تغيير الصلاة.** الدايرة بتبقى عدسة في فريم واحد. لو تقيلة، فيه بديل fade في §4، أربع سطور.
4. **الحجم ٢٠٠dp.** ده صندوق اللولب. الشكل المليان بيبان أكبر من الخط الرفيع اللي كان، فلو حسّيته تقيل على الشاشة، ١٦٠dp رقم واحد في `INDICATOR_SIZE`.
5. **الأشكال الستة.** لو عايز سلسلة تانية، بدّلها في `PRAYER_POLYGONS` بس. الشرط الوحيد: مترجعش لشكل مليان زوايا حادة ولا `SoftBurst` ولا `Sunny`، دول بيقروا كإنذار.
6. **§7.2 في السبيك.** لسه مكتوب فيها «لاتيني افتراضي، والهندي اختياري». القرار بقى هندي، فالسطر ده لازم يتعدّل في السبيك، مش في الكود.
7. **المسار.** الباتش مفترض موديول اسمه `prayer`. لو مشروعك موديول واحد، حرّك `PrayerClock.kt` و`PrayerClockTest.kt` تحت `app/src/main/kotlin/com/ziadev/nida/prayer` بنفس الباكدج، والكود نفسه مش بيتغيّر.
8. **`NidaHome.kt` شاشة جديدة، مش تعديل على شاشتك.** شايلة الشريط السفلي بتاعك بنفس الأسماء، بس هي مكتوبة من الأول. متحطهاش مكان شاشتك قبل ما تقرر.
9. **تقسيم الملفات.** §7.4.8 بتقول `StateGlyph.kt` في `ui/home` و`Motion.kt` في `ui/theme`. هنا كله في `NidaHome.kt` عشان النسخ يبقى أبسط. لو عايز تقسيم السبيك: `EASE_STANDARD` و`EASE_EMPHASIZED` لـ`Motion.kt`، و`StateGlyph` لملفه في نفس الباكدج، والملحق لـ`NextPrayerSpiral.kt` في `ui/home`.
10. **المؤشّر في شاشة المواقيت.** §7.4.2 بيقول ١٢dp هناك. `StateGlyph` واخد `glyphSize` باراميتر، فبتحط `glyphSize = 12.dp` وقت ما تعمل الشاشة دي.

## 9. متعملش

- متطرحش ١٤ ولا ١٢ من أي وقت. ده بيصلّح النهارده وبيبوّظ الصيف.
- متخزّنش وقت كـ`LocalTime` أو نص في الموديل. `Instant` وبس.
- متعملش `toInstant(ZoneOffset.UTC)` على ساعة حائط. دايمًا `atZone(zone)`.
- متطبعش وقت بـ`hh` أو `SimpleDateFormat` أو `Calendar.HOUR`. `HH:mm` مع `Locale.ROOT`، وبعدها `NidaDigits`.
- متعتمدش على `Locale` في الأرقام. `ar-EG-u-nu-arab` بتنجح على جهاز وبتفشل على التاني.
- متخلطش لاتيني وهندي في نفس الشاشة. التحويل في مكانين بس: `PrayerClock.format` والـViewModel.
- متستخدمش `LoadingIndicator` النسخة اللي بيلف (من غير `progress`). دي أنيميشن مالوش نهاية، ممنوع في §7.4، وبتقول «بيحمّل» مش «عدّى ٦٢٪».
- متحطش نص جوه الشكل المليان. حبر على حبر.
- متستخدمش `LoadingIndicator` في أي مكان تاني كحالة تحميل حقيقية. الشكل ده بقى معنى الصلاة الجاية، ولو ظهر في شاشة تانية كسبينر، المعنى بيتلخبط.
- متحطش `drawArc` ولا `CircularProgressIndicator` مكان الشكل. ممنوع بالنص في §7.4.7.
- متبنيش العدّاد ولا الأوقات ولا النسبة بتجميع نصوص في الكومبوزابل.
- متحطش ارتفاع ثابت ولا `maxLines` على نص عادي، ومتنساش سقف ١.٣× على أرقام العدّاد بس.

---

## 10. الكود كامل، ملف ملف

تلات ملفات أساسية وملحق واحد. انسخ على طول.

| الملف | بيعمل إيه |
|---|---|
| `app/src/main/kotlin/com/ziadev/nida/ui/home/NidaHome.kt` | شاشة اليوم: الشكل، المؤشّر، العدّاد، النسبة، الصفوف، الشريط السفلي |
| `prayer/src/main/kotlin/com/ziadev/nida/prayer/PrayerClock.kt` | مكان واحد للتحويل: Instant ← ساعة حائط ← نص، مع `next` و`countdown` و`progress` و`NidaDigits` |
| `prayer/src/test/kotlin/com/ziadev/nida/prayer/PrayerClockTest.kt` | الاختبارات: أرقام السبيك، أرقام السكرين شوت، الصيف، تخطي الشروق، القلبة لبكرة، والأرقام الهندية |

الاختبارات بتتشغّل بـ`./gradlew :prayer:test`، والمتوقع: ٨:٠٥ ← الظهر ٣:٥٠، و٥:٢٠ ← الظهر مش الشروق، و١١ بالليل ← فجر بكرة ٦ ساعات، والصيف ٢١ يونيو UTC+3، و`٠١٢٣٤٥٦٧٨٩` من `NidaDigits.of("0123456789")`.

### `app/src/main/kotlin/com/ziadev/nida/ui/home/NidaHome.kt`

```kotlin
package com.ziadev.nida.ui.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon

/**
 * The two curves of NIDA-Update-01 §7.4, in one place so no screen invents its own.
 * §7.4.8 says these live in ui/theme/Motion.kt. If that file exists in the project,
 * move these two vals there and delete them from here, the values do not change.
 */
private val EASE_STANDARD: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private val EASE_EMPHASIZED: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/** Fix-03 §3: the indicator is the hero of the screen, so it keeps the 200 dp box. */
private val INDICATOR_SIZE = 200.dp

/**
 * Fix-03 §3: six shapes, one per interval of the day, walked in one direction only.
 * Pill (a lens: the interval just started) then Oval, then 4, 6 and 12 sides, then Circle
 * (the adhan). All six are convex and rounded, so no morph crosses itself, and the vertex
 * count only ever goes up, so the eye reads travel and not flicker. Circle is last because
 * it is the same circle [StateGlyph] draws while a prayer is in: at the adhan the two
 * indicators say the same thing.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val PRAYER_POLYGONS: List<RoundedPolygon> = listOf(
    MaterialShapes.Pill,
    MaterialShapes.Oval,
    MaterialShapes.Cookie4Sided,
    MaterialShapes.Cookie6Sided,
    MaterialShapes.Cookie12Sided,
    MaterialShapes.Circle,
)

/** §7.4.2: the circle constant for the four cubics of the glyph. */
private const val K = 0.5523f

/** One row of the day's list. [muted] is for الشروق: a time, not a prayer. */
data class PrayerTimeRow(
    val name: String,
    val time: String,
    val isCurrent: Boolean = false,
    val muted: Boolean = false,
)

/** §7.4.2: the three shapes of the state glyph, and the only three states of the day. */
enum class DayState { Between, InPrayer, Closed }

/**
 * Everything the screen draws, already formatted. The screen does no time arithmetic:
 * [countdown], [progress], [leadStart], [announcement] and [rows] all come from the
 * ViewModel, built on PrayerClock.
 */
data class HomeUiState(
    val city: String,
    val dateLabel: String,
    val nextPrayerName: String,
    val countdown: String,
    val percent: String,
    val progress: Float,
    val leadStart: Float,
    val dayState: DayState,
    val announcement: String,
    val rows: List<PrayerTimeRow>,
    val adhanEnabled: Boolean,
)

/**
 * Home, rebuilt against the five things that were wrong, with the two indicators of
 * NIDA-Update-01 §7.4 in place of the plain ring:
 *
 *  1. No dead band in the middle. The list starts one 30 dp step under the indicator.
 *  2. No stray "0". Nothing on this screen is built by gluing characters together.
 *  3. The indicator is Material 3's own [LoadingIndicator], the determinate version, so
 *     the shape is Google's and not ours. It walks [PRAYER_POLYGONS] as the interval
 *     elapses, and it draws no track and no percentage of its own.
 *  4. The countdown appears once, under the indicator, with the percentage under it.
 *  5. Name and time are joined by a hairline leader, so the row reads as one line.
 *
 * The state glyph of §7.4.2 sits at the start of the next-prayer line, on the rule.
 */
@Composable
fun NidaHome(
    state: HomeUiState,
    onToggleAdhan: (Boolean) -> Unit,
    onOpenCity: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
            ) {
                Spacer(Modifier.height(16.dp))
                Header(state.city, state.dateLabel)

                Spacer(Modifier.height(34.dp))
                NextPrayerLine(state.dayState)

                Spacer(Modifier.height(14.dp))
                NextPrayerCountdown(
                    state = state,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )

                Spacer(Modifier.height(30.dp))
                Text(
                    text = "مواقيت اليوم",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(7.dp))
                HorizontalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                Spacer(Modifier.height(6.dp))

                state.rows.forEach { row -> PrayerRow(row) }

                Spacer(Modifier.height(24.dp))
            }

            BottomActions(
                adhanEnabled = state.adhanEnabled,
                onToggleAdhan = onToggleAdhan,
                onOpenCity = onOpenCity,
                onOpenSettings = onOpenSettings,
            )
        }
    }
}

/**
 * §7.4.2: the state glyph at the start of the next-prayer line, on a hairline rule that
 * runs to the edge of the content column. The glyph's inner line is allowed to cross the
 * rule, which is why it is drawn past the glyph's own box.
 */
@Composable
private fun NextPrayerLine(dayState: DayState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StateGlyph(state = dayState)
        Spacer(Modifier.width(16.dp))
        Text(
            text = "الصلاة الجاية",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
    }
}

/**
 * The indicator, the countdown, and the one hero moment: when the next prayer changes, the
 * indicator closes to a full circle in 160 ms, snaps back to the pill at 0, and the text
 * cross-fades over 160 ms.
 *
 * Why the text is under the shape and not inside it: [LoadingIndicator] is a filled
 * polygon with no track and no hole, so a countdown drawn on top of it is ink on ink. The
 * shape stays the hero at [INDICATOR_SIZE]; the name, the number and the percentage sit
 * under it, which is also what removes the font scale branch of Fix-02 (§7.4.5): nothing
 * can be clipped by a box it is not inside.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NextPrayerCountdown(
    state: HomeUiState,
    modifier: Modifier = Modifier,
) {
    val progress = rememberIndicatorProgress(
        elapsed = state.progress,
        prayerKey = state.nextPrayerName,
    )

    // §7.4.1 kept: the accent means one thing only, the last 15 minutes before the adhan.
    val indicatorColor by animateColorAsState(
        targetValue = if (progress >= state.leadStart) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 420, easing = EASE_STANDARD),
        label = "indicatorColor",
    )

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = state.announcement
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LoadingIndicator(
            progress = { progress },
            modifier = Modifier.size(INDICATOR_SIZE),
            color = indicatorColor,
            polygons = PRAYER_POLYGONS,
        )

        Spacer(Modifier.height(16.dp))

        Crossfade(
            targetState = state.nextPrayerName,
            animationSpec = tween(durationMillis = 160, easing = EASE_STANDARD),
            label = "nextPrayer",
        ) { name ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = state.countdown,
                    style = countdownStyle(),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "ساعة : دقيقة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = state.percent,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * One `Animatable` feeds the indicator, so the two motions can never fight.
 *
 *  - Ordinary minute: one 420 ms morph, twelve times an hour.
 *  - Prayer change: close to 1 in 160 ms, snap to 0, then let the new interval start.
 *    Animating back from 0.98 to 0.0 would read as an unwind.
 *
 * This is Fix-02's `rememberSpiralSweep` with the same three beats; only what it drives
 * changed, from our spiral to Google's shape.
 */
@Composable
private fun rememberIndicatorProgress(elapsed: Float, prayerKey: String): Float {
    val progress = remember { Animatable(elapsed.coerceIn(0f, 1f)) }
    val latest by rememberUpdatedState(elapsed.coerceIn(0f, 1f))
    var shownKey by remember { mutableStateOf(prayerKey) }
    var closing by remember { mutableStateOf(false) }

    LaunchedEffect(prayerKey) {
        if (prayerKey != shownKey) {
            shownKey = prayerKey
            closing = true
            progress.animateTo(1f, tween(durationMillis = 160, easing = EASE_EMPHASIZED))
            progress.snapTo(0f)
            closing = false
        }
        progress.animateTo(latest, tween(durationMillis = 420, easing = EASE_STANDARD))
    }

    LaunchedEffect(elapsed) {
        if (!closing) {
            progress.animateTo(latest, tween(durationMillis = 420, easing = EASE_STANDARD))
        }
    }

    return progress.value
}


/**
 * §7.4.2: one closed outline whose shape is the state of the day. A lens between prayers,
 * a circle while the prayer is in, a flat line after the last one. Nothing pulses.
 *
 * The geometry is written for a 24 dp box and scaled by [glyphSize], so the same composable
 * serves Home at 24 dp and the Times list at 12 dp.
 */
@Composable
fun StateGlyph(
    state: DayState,
    modifier: Modifier = Modifier,
    glyphSize: Dp = 24.dp,
) {
    val inkMuted = MaterialTheme.colorScheme.onSurfaceVariant
    val rule = MaterialTheme.colorScheme.outlineVariant
    val accent = MaterialTheme.colorScheme.primary

    val targetA = when (state) {
        DayState.Between -> 7.2f
        DayState.InPrayer -> 8.4f
        DayState.Closed -> 2.0f
    }
    val targetB = when (state) {
        DayState.Between -> 3.6f
        DayState.InPrayer -> 8.4f
        DayState.Closed -> 9.6f
    }
    val targetArm = when (state) {
        DayState.Between -> 3.6f
        DayState.InPrayer -> 14f
        DayState.Closed -> 9.6f
    }
    val targetOutline = when (state) {
        DayState.Between -> inkMuted
        DayState.InPrayer -> accent
        DayState.Closed -> rule
    }
    val targetInner = if (state == DayState.InPrayer) accent else rule

    val a by animateFloatAsState(
        targetValue = targetA,
        animationSpec = tween(durationMillis = 520, easing = EASE_EMPHASIZED),
        label = "glyphA",
    )
    val b by animateFloatAsState(
        targetValue = targetB,
        animationSpec = tween(durationMillis = 520, easing = EASE_EMPHASIZED),
        label = "glyphB",
    )
    // The inner line is animated too, so the circle's arm grows out of the lens instead of
    // jumping from 3.6 dp to 14 dp in one frame.
    val arm by animateFloatAsState(
        targetValue = targetArm,
        animationSpec = tween(durationMillis = 520, easing = EASE_EMPHASIZED),
        label = "glyphArm",
    )
    val outline by animateColorAsState(
        targetValue = targetOutline,
        animationSpec = tween(durationMillis = 520, easing = EASE_EMPHASIZED),
        label = "glyphOutline",
    )
    val inner by animateColorAsState(
        targetValue = targetInner,
        animationSpec = tween(durationMillis = 520, easing = EASE_EMPHASIZED),
        label = "glyphInner",
    )

    Canvas(modifier = modifier.size(glyphSize).clearAndSetSemantics {}) {
        val unit = size.minDimension / 24f
        val c = center
        drawPath(
            path = glyphPath(c, a * unit, b * unit),
            color = outline,
            style = Stroke(width = 1.5f * unit),
        )
        drawLine(
            color = inner,
            start = Offset(c.x - arm * unit, c.y),
            end = Offset(c.x + arm * unit, c.y),
            strokeWidth = 1.5f * unit,
        )
    }
}

/** §7.4.2: four cubics parameterised by [a] and [b], so every shape between is valid. */
private fun glyphPath(c: Offset, a: Float, b: Float): Path = Path().apply {
    moveTo(c.x, c.y - a)
    cubicTo(c.x + K * b, c.y - a, c.x + b, c.y - K * a, c.x + b, c.y)
    cubicTo(c.x + b, c.y + K * a, c.x + K * b, c.y + a, c.x, c.y + a)
    cubicTo(c.x - K * b, c.y + a, c.x - b, c.y + K * a, c.x - b, c.y)
    cubicTo(c.x - b, c.y - K * a, c.x - K * b, c.y - a, c.x, c.y - a)
    close()
}

@Composable
private fun Header(city: String, dateLabel: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = city,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        )
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * 56 sp capped at 1.3x. At font scale 2.0 the numerals would otherwise take the whole
 * screen; everything else on the page still grows to 2.0.
 */
@Composable
private fun countdownStyle(): TextStyle {
    val density = LocalDensity.current
    val size = with(density) { (56f * density.fontScale.coerceAtMost(1.3f)).dp.toSp() }
    return MaterialTheme.typography.displayLarge.copy(fontSize = size, lineHeight = size)
}

@Composable
private fun PrayerRow(row: PrayerTimeRow) {
    val color = when {
        row.isCurrent -> MaterialTheme.colorScheme.primary
        row.muted -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = row.name, style = MaterialTheme.typography.bodyLarge, color = color)
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant),
        )
        Text(
            text = row.time,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = color,
        )
    }
}

@Composable
private fun BottomActions(
    adhanEnabled: Boolean,
    onToggleAdhan: (Boolean) -> Unit,
    onOpenCity: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = { onToggleAdhan(!adhanEnabled) },
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = if (adhanEnabled) "الأذان شغال" else "الأذان مقفول",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            VerticalDivider(
                modifier = Modifier.height(24.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            TextButton(
                onClick = onOpenCity,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(text = "المدينة", style = MaterialTheme.typography.labelLarge)
            }
            VerticalDivider(
                modifier = Modifier.height(24.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            TextButton(
                onClick = onOpenSettings,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text(text = "الإعدادات", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
```

### `prayer/src/main/kotlin/com/ziadev/nida/prayer/PrayerClock.kt`

```kotlin
package com.ziadev.nida.prayer

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The six entries of a solar day. Sunrise is a time, not a prayer: it is shown in the
 * list and it is a valid start for the countdown interval, but the countdown never
 * targets it.
 */
enum class Prayer(val arabic: String, val isPrayer: Boolean) {
    FAJR("الفجر", true),
    SUNRISE("الشروق", false),
    DHUHR("الظهر", true),
    ASR("العصر", true),
    MAGHRIB("المغرب", true),
    ISHA("العشاء", true);

    companion object {
        val prayers: List<Prayer> = Prayer.entries.filter { it.isPrayer }
    }
}

/**
 * NIDA-Fix-03 §6: Arabic-Indic digits everywhere in the UI, ٠١٢٣٤٥٦٧٨٩.
 *
 * The mapping is written here, character by character, instead of trusting a locale.
 * `ar-EG-u-nu-arab` renders Arabic-Indic on most phones and Latin on some, a phone whose
 * default locale is not Arabic ignores it, and a `Locale` that changes under the app turns
 * one screen into two numeral systems. Ten characters in a table cannot do any of that.
 */
object NidaDigits {

    private const val ARABIC = "٠١٢٣٤٥٦٧٨٩"

    /** Replaces every ASCII digit, and leaves everything else alone. */
    fun of(text: String): String = buildString(text.length) {
        for (ch in text) append(if (ch in '0'..'9') ARABIC[ch - '0'] else ch)
    }

    fun of(value: Long): String = of(value.toString())

    fun of(value: Int): String = of(value.toLong())
}

/** One prayer on one solar day. The instant is UTC; the zone is only for display. */
data class PrayerMoment(val prayer: Prayer, val instant: Instant)

data class PrayerDay(val date: LocalDate, val moments: List<PrayerMoment>) {
    fun momentOf(prayer: Prayer): PrayerMoment? = moments.firstOrNull { it.prayer == prayer }
    fun ordered(): List<PrayerMoment> = moments.sortedBy { it.instant }
}

/** The next prayer and the moment its interval started (a prayer, or sunrise). */
data class NextPrayer(val target: PrayerMoment, val previous: PrayerMoment)

data class Countdown(val hours: Long, val minutes: Long, val seconds: Long) {
    val totalSeconds: Long get() = hours * 3600L + minutes * 60L + seconds
}

/**
 * Every conversion between an instant and something a person reads happens here, once.
 *
 * Rules this file exists to enforce:
 *  1. An Instant is never turned into a clock time anywhere else. No offset arithmetic,
 *     no "+2", no hardcoded Cairo hours.
 *  2. A LocalTime is only turned back into an Instant with a real ZoneId, never with
 *     ZoneOffset.UTC. Doing that is what shifts every prayer by the zone offset.
 *  3. Display is always 24-hour, Arabic-Indic digits, and one format in one place.
 *  4. Every digit a person reads goes through [NidaDigits]. No `String.format` result reaches
 *     a Text without it, and no locale decides the digits for us.
 */
object PrayerClock {

    private val HH_MM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

    /** Wall clock in [zone]. The only place an Instant becomes a time a human sees. */
    fun wallClock(instant: Instant, zone: ZoneId): LocalTime = instant.atZone(zone).toLocalTime()

    /** "٠٥:١٤" in [zone]. 24-hour, never a 12-hour pattern, never a manual +12. */
    fun format(instant: Instant, zone: ZoneId): String =
        NidaDigits.of(wallClock(instant, zone).format(HH_MM))

    /**
     * Rebuild an Instant from a wall clock, using the zone's real rules, so DST is the
     * platform's problem and not ours.
     */
    fun instantAt(date: LocalDate, time: LocalTime, zone: ZoneId): Instant =
        date.atTime(time).atZone(zone).toInstant()

    /** Remaining time, never negative. */
    fun countdown(target: Instant, now: Instant): Countdown {
        val seconds = Duration.between(now, target).seconds.coerceAtLeast(0L)
        return Countdown(seconds / 3600L, (seconds % 3600L) / 60L, seconds % 60L)
    }

    /** Fraction of the interval [from, to] already elapsed, clamped to 0f..1f. */
    fun progress(from: Instant, to: Instant, now: Instant): Float {
        val span = Duration.between(from, to).seconds
        if (span <= 0L) return 0f
        val done = Duration.between(from, now).seconds.toDouble()
        return (done / span.toDouble()).coerceIn(0.0, 1.0).toFloat()
    }

    /**
     * The next prayer strictly after [now]. Sunrise is skipped. When today's prayers are
     * all behind us, [tomorrow] answers, so the countdown never points at a time from the
     * wrong day.
     */
    fun next(today: PrayerDay, tomorrow: PrayerDay?, now: Instant): NextPrayer? {
        val ordered = buildList {
            addAll(today.ordered())
            tomorrow?.let { addAll(it.ordered()) }
        }
        val index = ordered.indexOfFirst { it.prayer.isPrayer && it.instant.isAfter(now) }
        if (index < 0) return null
        val previous = ordered.subList(0, index).lastOrNull() ?: ordered[index]
        return NextPrayer(target = ordered[index], previous = previous)
    }
}
```

### `prayer/src/test/kotlin/com/ziadev/nida/prayer/PrayerClockTest.kt`

```kotlin
package com.ziadev.nida.prayer

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Fixtures from NIDA-Build-Spec §4.6: Cairo, 30.0444 N, 31.2357 E, Africa/Cairo,
 * Egyptian General Authority of Survey, Asr Shafi.
 */
class PrayerClockTest {

    private val cairo: ZoneId = ZoneId.of("Africa/Cairo")
    private val day: LocalDate = LocalDate.of(2026, 12, 23)

    private fun cairoDay(date: LocalDate, times: List<Pair<Prayer, String>>): PrayerDay =
        PrayerDay(
            date = date,
            moments = times.map { (prayer, hhmm) ->
                PrayerMoment(prayer, PrayerClock.instantAt(date, LocalTime.parse(hhmm), cairo))
            },
        )

    private val dec23 = cairoDay(
        day,
        listOf(
            Prayer.FAJR to "05:15",
            Prayer.SUNRISE to "06:48",
            Prayer.DHUHR to "11:54",
            Prayer.ASR to "14:42",
            Prayer.MAGHRIB to "17:00",
            Prayer.ISHA to "18:24",
        ),
    )

    /** The screenshot's day: Cairo, Tuesday 22 December 2026, the times the app got wrong. */
    private val screenshotDay = LocalDate.of(2026, 12, 22)
    private val dec22 = cairoDay(
        screenshotDay,
        listOf(
            Prayer.FAJR to "05:14",
            Prayer.SUNRISE to "06:47",
            Prayer.DHUHR to "11:55",
            Prayer.ASR to "14:41",
            Prayer.MAGHRIB to "17:01",
            Prayer.ISHA to "18:23",
        ),
    )

    private fun at(hhmm: String): Instant =
        PrayerClock.instantAt(screenshotDay, LocalTime.parse(hhmm), cairo)

    @Test
    fun `display is the Cairo wall clock, 24 hour`() {
        assertEquals("٠٥:١٥", PrayerClock.format(dec23.momentOf(Prayer.FAJR)!!.instant, cairo))
        assertEquals("٠٦:٤٨", PrayerClock.format(dec23.momentOf(Prayer.SUNRISE)!!.instant, cairo))
        assertEquals("١١:٥٤", PrayerClock.format(dec23.momentOf(Prayer.DHUHR)!!.instant, cairo))
        assertEquals("١٤:٤٢", PrayerClock.format(dec23.momentOf(Prayer.ASR)!!.instant, cairo))
        assertEquals("١٧:٠٠", PrayerClock.format(dec23.momentOf(Prayer.MAGHRIB)!!.instant, cairo))
        assertEquals("١٨:٢٤", PrayerClock.format(dec23.momentOf(Prayer.ISHA)!!.instant, cairo))
    }

    @Test
    fun `rebuilding a local time as UTC is what shifted the app by two hours`() {
        // The bug, kept as a test so it cannot come back: a wall clock read as UTC.
        val wrong = LocalDateTime.of(2026, 12, 23, 11, 54).toInstant(ZoneOffset.UTC)
        assertEquals("١٣:٥٤", PrayerClock.format(wrong, cairo))

        // The right way: the zone's own rules.
        val right = PrayerClock.instantAt(day, LocalTime.of(11, 54), cairo)
        assertEquals("١١:٥٤", PrayerClock.format(right, cairo))
    }

    @Test
    fun `next prayer at 08_05 is Dhuhr, three hours fifty, and sunrise is skipped`() {
        val next = PrayerClock.next(dec22, null, at("08:05"))
        assertNotNull(next)
        assertEquals(Prayer.DHUHR, next!!.target.prayer)
        assertEquals(Prayer.SUNRISE, next.previous.prayer)

        val c = PrayerClock.countdown(next.target.instant, at("08:05"))
        assertEquals(3L, c.hours)
        assertEquals(50L, c.minutes)
        assertEquals(0L, c.seconds)
    }

    @Test
    fun `next prayer never lands on sunrise`() {
        // 05:20 is after Fajr, before sunrise: the answer must be Dhuhr, not sunrise.
        val next = PrayerClock.next(dec22, null, at("05:20"))
        assertEquals(Prayer.DHUHR, next!!.target.prayer)
    }

    @Test
    fun `after isha the countdown rolls to tomorrow fajr`() {
        val tomorrow = cairoDay(
            screenshotDay.plusDays(1),
            listOf(
                Prayer.FAJR to "05:15",
                Prayer.SUNRISE to "06:48",
                Prayer.DHUHR to "11:55",
                Prayer.ASR to "14:42",
                Prayer.MAGHRIB to "17:01",
                Prayer.ISHA to "18:24",
            ),
        )
        val next = PrayerClock.next(dec22, tomorrow, at("23:00"))
        assertNotNull(next)
        assertEquals(Prayer.FAJR, next!!.target.prayer)
        assertEquals(tomorrow.date, next.target.instant.atZone(cairo).toLocalDate())
        assertEquals(6L, PrayerClock.countdown(next.target.instant, at("23:00")).hours)
    }

    @Test
    fun `summer date uses UTC plus three, not a fixed plus two`() {
        val summer = LocalDate.of(2026, 6, 21)
        val dhuhr = PrayerClock.instantAt(summer, LocalTime.of(11, 54), cairo)
        assertEquals("١١:٥٤", PrayerClock.format(dhuhr, cairo))
        assertEquals(3 * 3600, cairo.rules.getOffset(dhuhr).totalSeconds)
    }

    @Test
    fun `ring progress is the elapsed fraction of the interval, clamped`() {
        val from = dec22.momentOf(Prayer.SUNRISE)!!.instant
        val to = dec22.momentOf(Prayer.DHUHR)!!.instant
        val p = PrayerClock.progress(from, to, at("08:05"))
        assertTrue(p > 0.24f && p < 0.26f) // 78 of 308 minutes
        assertEquals(0f, PrayerClock.progress(from, to, at("05:00")), 0.0001f)
        assertEquals(1f, PrayerClock.progress(from, to, at("12:30")), 0.0001f)
    }

    @Test
    fun `digits are Arabic-Indic, mapped by hand and not by a locale`() {
        assertEquals("٠١٢٣٤٥٦٧٨٩", NidaDigits.of("0123456789"))
        assertEquals("٠٥:١٤", NidaDigits.of("05:14"))
        assertEquals("٣:٥٠", NidaDigits.of("3:50"))
        assertEquals("٦٢٪", NidaDigits.of("62٪"))
        assertEquals("عدّى ٦٢٪ من الوقت", NidaDigits.of("عدّى 62٪ من الوقت"))
        assertEquals("الظهر ١١:٥٥", NidaDigits.of("الظهر 11:55"))
        assertEquals("", NidaDigits.of(""))
        assertEquals("٣", NidaDigits.of(3L))
        assertEquals("٢٠٢٦", NidaDigits.of(2026))
        // Nothing Latin survives, on any input.
        assertFalse(NidaDigits.of("2026-12-23 11:55").any { it in '0'..'9' })
    }

    @Test
    fun `a formatted time never carries a Latin digit`() {
        val text = PrayerClock.format(dec22.momentOf(Prayer.ASR)!!.instant, cairo)
        assertEquals("١٤:٤١", text)
        assertFalse(text.any { it in '0'..'9' })
    }

    @Test
    fun `countdown never goes negative`() {
        val c = PrayerClock.countdown(at("11:54"), at("12:30"))
        assertEquals(0L, c.totalSeconds)
    }
}
```


---

## 11. الملحق: اللولب، لو رجع له

ده كود §7.4.1 زي ما كان في Fix-02، بالحرف. **مش بيتستدعى من `NidaHome.kt`**، و`NidaHome.kt` مش فيه أي استيراد ليه. حطيته هنا عشان لو الشكل المليان مش عاجبه بعد ما يشوفه على الجهاز، الرجوع يبقى استيراد واحد ونداء واحد، مش إعادة كتابة.

ملاحظتين لو رجع له:

1. الملف ده فيه `TURNS` و`SPIRAL_STEPS` كـ`private const`، ومش موجودين في `NidaHome.kt`، فمفيش تعارض أسماء لو الملفين في نفس الباكدج.
2. الرجوع معناه كمان ترجّع النص جوه الشكل والبرانش بتاع الـfont scale. الاتنين في Fix-02، مش في الملف ده.

### `app/src/main/kotlin/com/ziadev/nida/ui/home/NextPrayerSpiral.kt`

```kotlin
package com.ziadev.nida.ui.home

// APPENDIX: the spiral of NIDA-Update-01 §7.4.1, kept as it was in Fix-02.
// Nothing in NidaHome.kt calls it. It is here so it can come back with one import and one
// call if the native indicator is ever dropped. Do not mix it with the indicator on the
// same screen: §7.4.7 forbids the ring, and two different progress shapes side by side
// would read as two different progress values.

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** §7.4.1: 2.25 turns, ends 90 degrees past two full turns. */
private const val TURNS = 2.25f

/** §7.4.1: 240 samples. Below 160 the curve visibly facets at 120 Hz. */
private const val SPIRAL_STEPS = 240

/**
 * §7.4.1, the spiral itself. An Archimedean spiral of [TURNS] turns drawn as a hairline
 * track in `rule`, inked with `ink` up to [elapsed], and with the last stretch before the
 * prayer inked in `accent` from [leadStart].
 *
 * The track is a separate draw node from the progress on purpose: it reads no animated
 * state, so Compose does not re-record a 240 point path every frame for nothing.
 *
 * One change from the snippet in §7.4.1: the `animateFloatAsState` that used to live here
 * now lives in `rememberIndicatorProgress` in NidaHome.kt. The prayer change needs an `Animatable` for its
 * three beats, and two animations on the same value would fight. The 420 ms, the easing
 * and the geometry are unchanged.
 */
@Composable
fun NextPrayerSpiral(
    elapsed: Float,
    leadStart: Float,
    modifier: Modifier = Modifier,
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val inkColor = MaterialTheme.colorScheme.onSurface
    val accentColor = MaterialTheme.colorScheme.primary
    val paperColor = MaterialTheme.colorScheme.background
    val progress = elapsed.coerceIn(0f, 1f)
    val lead = leadStart.coerceIn(0f, 1f)

    BoxWithConstraints(modifier) {
        val side = minOf(maxWidth, maxHeight)
        val c = Offset(side.toPx() / 2f, side.toPx() / 2f)
        val r0 = 10.dp.toPx()
        val r1 = side.toPx() / 2f - 8.dp.toPx()
        val path = remember(side, r0, r1) { spiralPath(c, r0, r1, TURNS, SPIRAL_STEPS) }
        val measure = remember(path) { PathMeasure().apply { setPath(path, false) } }
        val seg = remember { Path() }
        val head = remember { FloatArray(2) }

        Spacer(
            Modifier
                .matchParentSize()
                .drawBehind {
                    drawPath(
                        path = path,
                        color = trackColor,
                        style = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round),
                    )
                },
        )

        Canvas(Modifier.matchParentSize()) {
            val len = measure.length
            val width = (if (dark) 2.0f else 2.25f).dp.toPx()

            seg.reset()
            measure.getSegment(0f, len * progress, seg, true)
            drawPath(seg, inkColor, style = Stroke(width = width, cap = StrokeCap.Round))

            if (progress > lead) {
                seg.reset()
                measure.getSegment(len * lead, len * progress, seg, true)
                drawPath(seg, accentColor, style = Stroke(width = width, cap = StrokeCap.Round))
            }

            if (measure.getPosTan(len * progress, head, null)) {
                val at = Offset(head[0], head[1])
                if (dark) {
                    // accent is dimmer than ink in dark, so the dot is inverted to stay legible.
                    drawCircle(paperColor, 2.6.dp.toPx(), at)
                    drawCircle(accentColor, 2.6.dp.toPx(), at, style = Stroke(1.25.dp.toPx()))
                } else {
                    drawCircle(accentColor, 3.0.dp.toPx(), at)
                }
            }
        }
    }
}

/** §7.4.1: the spiral, sampled at [steps] points, starting at twelve o'clock. */
private fun spiralPath(c: Offset, r0: Float, r1: Float, turns: Float, steps: Int): Path =
    Path().apply {
        for (i in 0..steps) {
            val t = i / steps.toFloat()
            val theta = t * turns * 2f * PI.toFloat() - PI.toFloat() / 2f
            val r = r0 + (r1 - r0) * t
            val x = c.x + r * cos(theta)
            val y = c.y + r * sin(theta)
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
    }
```

