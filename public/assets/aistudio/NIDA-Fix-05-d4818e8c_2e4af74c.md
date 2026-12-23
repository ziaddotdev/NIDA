# نداء: ساعة حقيقية (Fix-05)

ده ملف واحد. مش بيلمس شكل ولا لون ولا قرار من قراراتك. بيصلّح حاجة واحدة: الشاشة كانت بتفتح، تحسب مرة، وتقف.

Fix-04 هو الأساس. أي حاجة مش مذكورة هنا زي ما هي في Fix-04.

## 0. اللي كان ناقص، بالسطر

| اللي في الكود | إيه المشكلة | الأثر |
|---|---|---|
| `fun state(now: Instant)` | دالة نضيفة، بس **مفيش حد بينادي عليها** غير مرة واحدة وقت الفتح. مفيش ticker، مفيش flow، مفيش `collect` | ٦:٣٧ و٦:٥٣ نفس الشاشة بالحرف |
| `LocalDate.now(zone)` جوه `state()` | اليوم بيتقرا من ساعة الجهاز، والوقت جاي باراميتر | لو الاتنين اختلفوا، التاريخ من يوم والصلاة من يوم |
| الشاشة بتاخد `state` مرة | مفيش مصدر وقت أصلاً، فمفيش حاجة تتغيّر | العدّاد بيقف على ٥:١٥ |

النتيجة اللي انت شفتها: ٦:٣٧ الشاشة قالت الظهر و٥:١٥، و٦:٥٣ لسه بتقول الظهر و٥:١٥. الأرقام نفسها كانت صح، اللي غلط إنها محسوبة مرة واحدة. وده بالظبط اللي انت قصدته بـ«معلومات ثابتة»: مش رقم مكتوب بالنص في الكود، ده رقم محسوب مرة ومسكوه.

## 1. مصدر وقت واحد

`Clock` من `java.time`، بيتحقن في الـViewModel. مفيش `Instant.now()` من غير clock في التطبيق كله، ومفيش `LocalDate.now()` ولا `System.currentTimeMillis()`.

فايدتين، والاتنين مش نظريين:

1. **الاختبار.** `Clock.fixed(...)` بيخليك تقول «الساعة ٦:٥٣، اعرض الشاشة» وتقارن. من غير حقن، كل اختبار بيبقى رهينة الوقت اللي بيتشغّل فيه.
2. **مكان واحد.** لو عايز تسرّع الساعة في الديبج، بتغيّر سطر واحد.

`Clock.system(ZONE)` بيتكتب **مرة واحدة** في التطبيق كله، عند بناء الـViewModel:

```kotlin
val viewModel: HomeViewModel = viewModel {
    HomeViewModel(engine = prayerEngine, settings = settings, clock = Clock.system(ZONE))
}
```

لو عندك Hilt، السطر ده يبقى `@Provides fun clock(): Clock = Clock.system(ZONE)`، والـViewModel بياخده زي أي ديبنيدنسي.

## 2. التيكر

### 2.1 إمتى بينبعث

كل حد دقيقة، مش كل ٢٠ ثانية. السبب: مفيش حاجة على الشاشة بتعرض ثواني. العدّاد `ساعة:دقيقة`، فقيمة ممكن تتغيّر ١٤٤٠ مرة في اليوم مش ٤٣٢٠. التيك كل ٢٠ ثانية بيعيد بناء الحالة تلات مرات في الدقيقة عشان رقم بيتغيّر مرة.

والأهم إن التيك مضبوط على حد الدقيقة نفسه، فالعدّاد بيقلب في نفس اللحظة اللي ساعة التليفون بتقلب فيها، مش متأخر ٢٠ ثانية.

### 2.2 ليه بعد الحد بـ٢٥٠ ملي ثانية، والعدّاد بيتقرّب لفوق

الشاشة بتعرض `ساعة:دقيقة` ومفيش فيها ثواني. فالساعة ٦:٥٣ وربع، الظهر فاضل عليه ٤ ساعات و٥٨ دقيقة و٥٩ ثانية وربع. الشاشة تقول ٤:٥٨ ولا ٤:٥٩؟

اللي حد بيجيبه بطرح الساعتين هو ٤:٥٩ (١١:٥٢ ناقص ٦:٥٣). عشان كده العدّاد بيتقرّب **لفوق** لأقرب دقيقة: لو فاضل ولو ثانية، الدقيقة دي لسه مخلصتش.

والتيك بيقع بعد حد الدقيقة بـ٢٥٠ ملي ثانية، مش قبله، لحاجتين:

1. **الصلاة تقلب في وقتها.** لو التيك وقع قبل الحد، الحالة بتتحسب والظهر لسه مجاش، فالشاشة تفضل تقول «الظهر ٠:٠١» دقيقة كاملة بعد الأذان. بعده بـ٢٥٠ ملي، العصر يظهر بعد الأذان بربع ثانية.
2. **التقريب لفوق محتاج يكون جوه الدقيقة الجديدة.** عند ٦:٥٣:٠٠.٢٥ المتبقي ٤:٥٨:٥٩.٧٥، والتقريب لفوق يدّي ٤:٥٩. لو التيك وقع قبل الحد بلحظة، كان يدّي ٥:٠٠، وهي دقيقة زيادة.

الـ٢٥٠ مش رقم سحري: أي حاجة أصغر من الدقيقة بكتير بتشتغل. وظيفتها تبعد عن الحد بالقد اللي يغطي تأخير المؤقت.

### 2.3 الفلو

```kotlin
private fun ticks(): Flow<Instant> = flow {
    while (true) {
        val at = Instant.now(clock)
        emit(at)
        delay(millisUntilNextMinute(at))
    }
}
```

أول ما حد يبدأ يجمع، بيطلع قيمة فوراً من غير انتظار. وده اللي بيخلي الرجوع من الخلفية يحسب على طول بدل ما يستنى لحد الدقيقة الجاية.

### 2.4 يشتغل وهو `RESUMED` بس

```kotlin
val state: StateFlow<HomeUiState> = combine(ticks(), adhanEnabled) { at, adhan -> snapshot(at, adhan) }
    .flowOn(Dispatchers.Default)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0),
        initialValue = snapshot(Instant.now(clock), adhanEnabled.value),
    )
```

تلات حاجات في تلات سطور:

- **`WhileSubscribed(0)`**: التيكر عايش طول ما في حد بيجمع، وبيقف أول ما مفيش. الصفر مقصود: لو خلّيتها ٥ ثواني، وانت رجعت للشاشة في خلال ٥ ثواني، الـflow مش هيعيد التشغيل، والشاشة تفضل على القيمة القديمة لحد الدقيقة الجاية. وده بالظبط العيب اللي بنصلّحه.
- **الجمع في الشاشة بـ`RESUMED`**: `collectAsStateWithLifecycle(minActiveState = Lifecycle.State.RESUMED)`. يعني التطبيق في الخلفية = مفيش جمع = مفيش تيكر = مفيش شغل. والرجوع = جمع جديد = أول إصدار فوراً.
- **`initialValue`**: محسوبة وقت البناء، فالإطار الأول للشاشة بيبقى صح من غير ما يستنى أول تيك.

`flowOn(Dispatchers.Default)`: الـengine ممكن يحسب فلك. مرة في الدقيقة على الـmain thread ممكن تسقّط إطار. لو الـengine بيكاش النتيجة بالتاريخ، السطر ده زيادة ومش بيضر.

## 3. الحساب نضيف

`buildHomeState` دالة عادية، مدخلها الوقت والمنطقة وتلات أيام وعلامة الأذان، ومخرجها `HomeUiState`. مفيش جواها ولا سطر بيقرا ساعة:

```kotlin
val date = now.atZone(zone).toLocalDate()
```

`today` باراميتر هو يوم `now` نفسه، والـViewModel بيجيب التلات أيام من نفس اللحظة، فمستحيل التاريخ يطلع من يوم والقايمة من يوم تاني.

وخلّيتها تاخد التلات أيام بدل ما تاخد الـengine: كده الاختبار بيبنيها من أرقام مكتوبة عنده، ومحتاجش أي fake للأنجين ولا يعرف شكله.

## 4. مراجعة `next()` على الخمس حالات

راجعتها كلها على يوم السكرين شوت. الأرقام تحت: ٢٣ ديسمبر فجر ٠٥:١٣، شروق ٠٦:٤٨، ظهر ١١:٥٢، عصر ١٤:٤٠، مغرب ١٧:٠٠، عشا ١٨:٢٤. وإمبارح عشا ١٨:٢٣، وبكرة فجر ٠٥:١٣.

| الحالة | الساعة | الصلاة الجاية | بداية الفترة | السابق | حالة اليوم | العدّاد | النسبة |
|---|---|---|---|---|---|---|---|
| ليلة ١٢ | ٠٠:٣٠ | الفجر ٠٥:١٣ | عشا إمبارح ١٨:٢٣ | عشا إمبارح | مقفول | ٤:٤٣ | ٥٦٪ |
| بين الفجر والشروق | ٠٥:٣٠ | الظهر ١١:٥٢ | الفجر ٠٥:١٣ | الفجر | داخل وقت الصلاة | ٦:٢٢ | ٤٪ |
| بين الشروق والظهر | ٠٦:٥٣ | الظهر ١١:٥٢ | الفجر ٠٥:١٣ | الشروق ٠٦:٤٨ | بين صلاتين | ٤:٥٩ | ٢٥٪ |
| بعد العشاء | ١٩:٠٠ | فجر بكرة ٠٥:١٣ | العشا ١٨:٢٤ | العشا | مقفول | ١٠:١٣ | ٥٪ |

**الحكم: المعادلة صح في الخمسة، وصفر تغيير في `PrayerClock.kt`.** كل اللي عملته إني حطيت الخمسة في اختبار واحد (اختبار ٨.١) عشان أي حد يلمسها بعد كده يقع في وشه.

تلات حاجات في الجدول تستاهل نظرة:

1. **الشروق مش بداية فترة، بس هو «السابق».** عشان كده سطر ٠٦:٥٣ بدايته الفجر وحالته «بين صلاتين». لو الشروق بقى بداية، النسبة ترجع لورا لما يعدّي، وده عيب من نفس نوع اللي بنصلّحه.
2. **بعد العشاء الهدف فجر بكرة، مش عشا النهارده.** الـ`indexOfFirst` بيدوّر على أول صلاة بعد `now` في اللستة اللي فيها بكرة، فمستحيل يرجع لصلاة عدّت.
3. **ثغرة واحدة، مش بيوصلها الـViewModel.** لو `yesterday` مش مبعوت، ساعة ٠٠:٣٠ مفيش حاجة عدّت في اللستة، فالفترة تبقى من الهدف للهدف، والنسبة صفر، والحالة تتقرا «داخل وقت الصلاة» غلط. الـ`snapshot` بيبعت التلات أيام دايماً، فالفرع ده مش بيتنفّذ؛ سايبه زي ما هو عشان الشاشة تفضل حيّة لو الأنجين رجّع يوم فاضي، وده مسجّل هنا وفي الاختبار.

## 5. مفيش رقم ثابت

اللي فضل حرفياً في كود الإنتاج، كله إعدادات مش أوقات:

| الحرف | فين | ليه ده مش «معلومة ثابتة» |
|---|---|---|
| `Africa/Cairo` | `ZONE` | المنطقة، وبتتغيّر من شاشة المدينة |
| `القاهرة` | `CITY` | الاسم المعروض، نفس السبب |
| `15` | `LEAD_MINUTES` | مدة التنبيه قبل الأذان، من السبيك |
| `EEEE d MMMM` | `DATE` | نمط الفورمات |
| `60_000` و`250` | التيكر | حساب، مش وقت |

مفيش ولا وقت صلاة، ولا تاريخ، ولا `05:13` في `app/src/main` ولا في `prayer/src/main`. والأمرين دول لازم يطلعوا فاضيين:

```bash
rg -n '\b\d{1,2}:\d{2}\b' app/src/main prayer/src/main
rg -n 'LocalDate\.now|LocalTime\.now|ZonedDateTime\.now|Instant\.now\(\)|System\.currentTimeMillis|Calendar\.getInstance' app/src/main prayer/src/main
```

`Instant.now(clock)` بيعدّي من التاني عشان واخد الـclock. و`Clock.system` لازم يطلع مرة واحدة بس:

```bash
rg -n 'Clock\.system' app/src/main
```

## 6. الشاشة: مفيش `remember` بيمسك قيمة قديمة

راجعت كل `remember` في `NidaHome.kt` بعد Fix-04:

| مكانه | بيمسك إيه | بيبقى قديم؟ |
|---|---|---|
| `rememberIndicatorProgress` ← `remember { Animatable(...) }` | قيمة الأنيميشن بس | لأ. `rememberUpdatedState(elapsed)` و`LaunchedEffect(elapsed)` بيحرّكوه لأي قيمة جديدة |
| `remember { mutableStateOf(prayerKey) }` و`closing` | مفتاح الصلاة | لأ، بيتكتبوا جوه الـ`LaunchedEffect` |
| `rememberScrollState()` في القايمة | مكان السكرول | لأ، وده المطلوب: القايمة ما تقفزش كل دقيقة |
| `Crossfade(targetState = state.nextPrayerName)` | الاسم وقت الانتقال | لأ، المحتوى بيقرا `state` الحالية كل recomposition |
| `animateColorAsState` و`animateFloatAsState` | قيمة متحركة | لأ، `targetValue` بتتحسب من الحالة الجديدة كل مرة |

مفيش ولا `remember` واحد بيمسك `HomeUiState` نفسها. الـ`state` باراميتر بيتغيّر كل دقيقة، والشاشة بتعيد الرسم.

والقاعدة من هنا ورايح: أي `remember` جديد يتكتب فوقه بيمسك إيه، وليه ده مش بيانات.

## 7. الكود

قطعتين: ملف جديد للـViewModel، وسطر بيتغيّر في الـroute. `NidaHome.kt` و`PrayerClock.kt` زي ما هما في Fix-04، صفر تغيير.

### 7.1 `app/src/main/kotlin/com/ziadev/nida/ui/home/HomeViewModel.kt` (ملف جديد)

```kotlin
package com.ziadev.nida.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ziadev.nida.prayer.NidaDigits
import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.prayer.PrayerClock
import com.ziadev.nida.prayer.PrayerDay
import com.ziadev.nida.prayer.PrayerEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/** Config, not a computed value. The city screen is what will change these two. */
private val ZONE: ZoneId = ZoneId.of("Africa/Cairo")
private const val CITY = "القاهرة"

/** Fix-04, kept: the same lead as the pre-adhan notification. */
private const val LEAD_MINUTES = 15

private val DATE = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.forLanguageTag("ar-EG-u-nu-latn"))

private const val MINUTE_MS = 60_000L

/**
 * Fix-05 §2.2: a quarter of a second after the minute, not before it.
 *
 * The countdown is rounded up, so a tick that lands just before the boundary would show one
 * minute too many and would leave the prayer that just arrived on screen for another minute.
 * Landing just after it makes the flip and the number both right.
 */
private const val OFFSET_MS = 250L

/**
 * Home's state, and the one clock it comes from.
 *
 * Fix-05: the screen used to be built once, on open, and never again, so at 06:53 it still
 * showed the 06:37 countdown. There is now one [Clock] in the app, injected here, and one
 * flow that rebuilds the whole state at every minute boundary while the screen is RESUMED.
 */
class HomeViewModel(
    private val engine: PrayerEngine,
    private val settings: SettingsStore,
    private val clock: Clock,
) : ViewModel() {

    /** Toggling the adhan has to repaint now, not at the next minute. */
    private val adhanEnabled = MutableStateFlow(settings.adhanEnabled)

    val state: StateFlow<HomeUiState> = combine(ticks(), adhanEnabled) { at, adhan ->
        snapshot(at, adhan)
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            // Zero on purpose: a stop timeout would keep the upstream alive through a quick
            // trip to the background, and the screen would come back to a stale value.
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0),
            initialValue = snapshot(Instant.now(clock), adhanEnabled.value),
        )

    /**
     * One emission now, then one just before every minute. Emitting first is what makes the
     * return from the background compute immediately instead of waiting for the next minute.
     */
    private fun ticks(): Flow<Instant> = flow {
        while (true) {
            val at = Instant.now(clock)
            emit(at)
            delay(millisUntilNextMinute(at))
        }
    }

    /** The three days around [at], from the same instant, so they cannot disagree. */
    private fun snapshot(at: Instant, adhan: Boolean): HomeUiState {
        val today = at.atZone(ZONE).toLocalDate()
        return buildHomeState(
            now = at,
            zone = ZONE,
            yesterday = engine.day(today.minusDays(1), ZONE),
            today = engine.day(today, ZONE),
            tomorrow = engine.day(today.plusDays(1), ZONE),
            adhanEnabled = adhan,
        )
    }

    fun setAdhan(enabled: Boolean) {
        settings.adhanEnabled = enabled
        adhanEnabled.value = enabled
    }
}

/**
 * Everything Home draws, from one instant and nothing else.
 *
 * No `now()` of any kind inside: [now] is the only clock this function has. That is the
 * whole of Fix-05 §3, and it is why the test can say "the screen at 06:53" and mean it.
 *
 * The three days are parameters instead of the engine so this stays a pure function of its
 * inputs, and so the test needs no fake engine.
 */
internal fun buildHomeState(
    now: Instant,
    zone: ZoneId,
    yesterday: PrayerDay,
    today: PrayerDay,
    tomorrow: PrayerDay?,
    adhanEnabled: Boolean,
): HomeUiState {
    // Fix-05: the day comes from the instant that was passed, never from the device clock.
    val date = now.atZone(zone).toLocalDate()

    val next = PrayerClock.next(today, tomorrow, now, yesterday) ?: error("no next prayer")

    // Fix-05 §2.2: the label is hours:minutes, so the number is rounded up. At 06:53 the
    // adhan is 4:59 away; a floored 4:58 would read a minute short of the clock subtraction.
    val raw = PrayerClock.countdown(next.target.instant, now)
    val leftMinutes = raw.hours * 60L + raw.minutes + (if (raw.seconds > 0L) 1L else 0L)
    val leftHours = leftMinutes / 60L
    val leftMins = leftMinutes % 60L

    val progress = PrayerClock.progress(next.start.instant, next.target.instant, now)
    val percentDone = (progress * 100f).roundToInt()

    val intervalMinutes = Duration.between(next.start.instant, next.target.instant).toMinutes()
    val leadStart = if (intervalMinutes <= 0L) 1f
        else (1f - LEAD_MINUTES.toFloat() / intervalMinutes.toFloat()).coerceIn(0f, 1f)

    val dayState = when {
        next.previous.prayer == Prayer.ISHA -> DayState.Closed
        next.previous.prayer.isPrayer -> DayState.InPrayer
        else -> DayState.Between
    }

    return HomeUiState(
        city = CITY,
        dateLabel = NidaDigits.of(DATE.format(date)),
        nextPrayerName = next.target.prayer.arabic,
        countdown = NidaDigits.of(String.format(Locale.ROOT, "%d:%02d", leftHours, leftMins)),
        progress = progress,
        leadStart = leadStart,
        dayState = dayState,
        announcement = NidaDigits.of(
            String.format(
                Locale.ROOT,
                "%s بعد %d س و %d د، عدّى %d بالميّة من الوقت",
                next.target.prayer.arabic,
                leftHours,
                leftMins,
                percentDone,
            ),
        ),
        rows = today.ordered().map { m ->
            PrayerTimeRow(
                name = m.prayer.arabic,
                time = PrayerClock.format(m.instant, zone),
                isCurrent = m.prayer == next.start.prayer,
                muted = !m.prayer.isPrayer,
            )
        },
        adhanEnabled = adhanEnabled,
    )
}

/**
 * Milliseconds from [now] to a quarter second after the next whole minute.
 *
 * Epoch minutes line up with wall-clock minutes in every zone whose offset is a whole number
 * of minutes, which is every zone in use. That is why this is a modulo and not
 * `truncatedTo(MINUTES).plusMinutes(1)`: on the night Egypt springs forward, local midnight
 * does not exist, and adding a minute to 23:59 resolves to 01:00, which parks the ticker for
 * an hour.
 */
internal fun millisUntilNextMinute(now: Instant): Long {
    val intoMinute = Math.floorMod(now.toEpochMilli(), MINUTE_MS)
    return MINUTE_MS - intoMinute + OFFSET_MS
}
```

ملاحظتين على الكود: `PrayerEngine` و`SettingsStore` بأسماء مشروعك زي ما هي في Fix-03. لو `settings.adhanEnabled` مش خاصية بتتحط فيها، نادي الـsetter اللي عندك في `setAdhan` بدل السطر الأول، وسيب `adhanEnabled.value` زي ما هو.

### 7.2 الـroute

`collectAsStateWithLifecycle` بياخد `minActiveState` من `lifecycle-runtime-compose` 2.7.0. لو نسختك أقدم، البديل تحت الكود.

```kotlin
@Composable
fun NidaHomeRoute(
    viewModel: HomeViewModel,
    onOpenCity: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    // RESUMED, not STARTED: the ticker is tied to this collection. Background means no
    // collection, which means no ticker; coming back collects again, and the ticker's first
    // emission is now.
    val state by viewModel.state.collectAsStateWithLifecycle(
        minActiveState = Lifecycle.State.RESUMED,
    )

    Scaffold(bottomBar = { NidaBottomBar() }) { inner ->
        NidaHome(
            state = state,
            onToggleAdhan = viewModel::setAdhan,
            onOpenCity = onOpenCity,
            onOpenSettings = onOpenSettings,
            contentPadding = inner,
        )
    }
}
```

البديل لو النسخة أقدم:

```kotlin
val lifecycle = LocalLifecycleOwner.current.lifecycle
val state by produceState(viewModel.state.value, viewModel) {
    lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
        viewModel.state.collect { value = it }
    }
}
```

والتيكر بيقف لوحده لما الـcomposable يخرج من الشجرة، لأن الـ`stateIn` بيفصل.

## 8. الاختبارات

### 8.1 في `PrayerClockTest.kt` (موديول `prayer`)

الخمس حالات في اختبار واحد. الأوقات تحت fixtures، ومكتوب فوقها كده:

```kotlin
    /** Fixtures, test only: ٢٤ ديسمبر (بكرة). ٢٢ و٢٣ ديسمبر موجودين فوق، ومش بيعيدوا. */
    private val dec24 = cairoDay(
        LocalDate.of(2026, 12, 24),
        listOf(
            Prayer.FAJR to "05:13",
            Prayer.SUNRISE to "06:48",
            Prayer.DHUHR to "11:51",
            Prayer.ASR to "14:39",
            Prayer.MAGHRIB to "16:59",
            Prayer.ISHA to "18:24",
        ),
    )

    /** [at] القديمة مربوطة بـ٢٢ ديسمبر. دي بتاخد اليوم صريح، لأن الحالات تحت على ٢٣. */
    private fun atOn(date: LocalDate, hhmm: String): Instant =
        PrayerClock.instantAt(date, LocalTime.parse(hhmm), cairo)

    private data class NextCase(
        val label: String,
        val now: Instant,
        val target: Instant,
        val start: Instant,
        val previous: Instant,
    )

    @Test
    fun `the next prayer comes from the clock alone, in every moment of the day`() {
        val d22 = LocalDate.of(2026, 12, 22)
        val d23 = LocalDate.of(2026, 12, 23)
        val d24 = LocalDate.of(2026, 12, 24)

        val cases = listOf(
            // ليلة ١٢: الفجر جاي، والفترة من عشاء إمبارح.
            NextCase("00:30", atOn(d23, "00:30"), atOn(d23, "05:13"), atOn(d22, "18:23"), atOn(d22, "18:23")),
            // بين الفجر والشروق: لسه في وقت الفجر، والشروق مش بداية فترة.
            NextCase("05:30", atOn(d23, "05:30"), atOn(d23, "11:52"), atOn(d23, "05:13"), atOn(d23, "05:13")),
            // بعد الشروق: الفترة لسه من الفجر، والسابق بقى الشروق.
            NextCase("06:53", atOn(d23, "06:53"), atOn(d23, "11:52"), atOn(d23, "05:13"), atOn(d23, "06:48")),
            // بعد العشاء: الهدف فجر بكرة، والفترة من عشا النهارده.
            NextCase("19:00", atOn(d23, "19:00"), atOn(d24, "05:13"), atOn(d23, "18:24"), atOn(d23, "18:24")),
        )

        cases.forEach { c ->
            val next = PrayerClock.next(dec23Build, dec24, c.now, dec22)!!
            assertEquals("${c.label}: target", c.target, next.target.instant)
            assertEquals("${c.label}: start", c.start, next.start.instant)
            assertEquals("${c.label}: previous", c.previous, next.previous.instant)
            assertFalse("${c.label}: start in the future", next.start.instant.isAfter(c.now))
            assertFalse("${c.label}: previous in the future", next.previous.instant.isAfter(c.now))
        }
    }

    @Test
    fun `the 06_53 countdown is 4 hours 59, not the 06_37 one`() {
        val now = atOn(LocalDate.of(2026, 12, 23), "06:53")
        val next = PrayerClock.next(dec23Build, dec24, now, dec22)!!
        val left = PrayerClock.countdown(next.target.instant, now)

        assertEquals(Prayer.DHUHR, next.target.prayer)
        assertEquals(4L, left.hours)
        assertEquals(59L, left.minutes)
    }
```

`cairoDay` و`cairo` و`dec22` موجودين من Fix-03، و`dec23Build` من Fix-04. الجديد بس `dec24` و`atOn` و`NextCase`.

### 8.2 في `app/src/test/kotlin/com/ziadev/nida/ui/home/HomeStateTest.kt` (ملف جديد)

ده اللي بيثبّت شكوى المستخدم نفسها: نفس اليوم، ساعتين مختلفتين، شاشتين مختلفتين.

```kotlin
package com.ziadev.nida.ui.home

import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.prayer.PrayerClock
import com.ziadev.nida.prayer.PrayerDay
import com.ziadev.nida.prayer.PrayerMoment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Fixtures, test only. Production code carries no time literal at all, so every prayer
 * minute below has to live here.
 */
class HomeStateTest {

    private val cairo: ZoneId = ZoneId.of("Africa/Cairo")

    private fun day(date: String, times: List<Pair<Prayer, String>>): PrayerDay {
        val d = LocalDate.parse(date)
        return PrayerDay(
            date = d,
            moments = times.map { (prayer, hhmm) ->
                PrayerMoment(prayer, PrayerClock.instantAt(d, LocalTime.parse(hhmm), cairo))
            },
        )
    }

    private fun at(local: String): Instant =
        LocalDateTime.parse(local).atZone(cairo).toInstant()

    private fun state(now: String, yesterday: PrayerDay, today: PrayerDay, tomorrow: PrayerDay?) =
        buildHomeState(
            now = at(now),
            zone = cairo,
            yesterday = yesterday,
            today = today,
            tomorrow = tomorrow,
            adhanEnabled = true,
        )

    private val dec22 = day(
        "2026-12-22",
        listOf(
            Prayer.FAJR to "05:14", Prayer.SUNRISE to "06:47", Prayer.DHUHR to "11:55",
            Prayer.ASR to "14:41", Prayer.MAGHRIB to "17:01", Prayer.ISHA to "18:23",
        ),
    )

    private val dec23 = day(
        "2026-12-23",
        listOf(
            Prayer.FAJR to "05:13", Prayer.SUNRISE to "06:48", Prayer.DHUHR to "11:52",
            Prayer.ASR to "14:40", Prayer.MAGHRIB to "17:00", Prayer.ISHA to "18:24",
        ),
    )

    private val dec24 = day(
        "2026-12-24",
        listOf(
            Prayer.FAJR to "05:13", Prayer.SUNRISE to "06:48", Prayer.DHUHR to "11:51",
            Prayer.ASR to "14:39", Prayer.MAGHRIB to "16:59", Prayer.ISHA to "18:24",
        ),
    )

    @Test
    fun `the screen at 06_53 is not the screen at 06_37`() {
        val early = state("2026-12-23T06:37", dec22, dec23, dec24)
        val later = state("2026-12-23T06:53", dec22, dec23, dec24)

        // الصلاة الجاية ما اتغيّرتش: الظهر.
        assertEquals("الظهر", early.nextPrayerName)
        assertEquals("الظهر", later.nextPrayerName)

        // السكرين شوت: ٦:٣٧ و٥:١٥. وبعد نص ساعة لازم تبقى ٤:٥٩.
        assertEquals("٥:١٥", early.countdown)
        assertEquals("٤:٥٩", later.countdown)

        // والنسبة بتزيد، مش واقفة على صفر ولا على قيمة واحدة.
        assertTrue("progress must grow", later.progress > early.progress)
        assertTrue("21 percent at 06:37", early.progress > 0.20f && early.progress < 0.22f)
        assertTrue("25 percent at 06:53", later.progress > 0.24f && later.progress < 0.26f)

        // ونفس اللحظة بتدّي نفس الحالة كل مرة: الدالة مش بتقرا ساعة.
        assertEquals(early, state("2026-12-23T06:37", dec22, dec23, dec24))
    }

    @Test
    fun `at midnight the date rolls with the instant, not with the device clock`() {
        val before = state("2026-12-23T23:59", dec22, dec23, dec24)
        val after = state("2026-12-24T00:01", dec23, dec24, null)

        // قبل نص الليل: العشا خلص، والفجر جاي بكرة.
        assertEquals("الفجر", before.nextPrayerName)
        assertEquals(DayState.Closed, before.dayState)
        assertTrue(before.dateLabel.contains("٢٣"))

        // بعده: نفس الصلاة، بس اليوم اتغيّر والعدّاد اتصفّر.
        assertEquals("الفجر", after.nextPrayerName)
        assertEquals("٥:١٢", after.countdown)
        assertTrue(after.dateLabel.contains("٢٤"))
        assertNotEquals(before.dateLabel, after.dateLabel)
    }

    @Test
    fun `the tick lands a quarter second after the minute`() {
        // ١٢ ثانية و٤٠٠ ملي في الدقيقة: فاضل ٤٧:٨٥٠.
        assertEquals(47_850L, millisUntilNextMinute(at("2026-12-23T06:53:12.400")))
        // ٥٩.٩ ثانية: الحد على بعد ١٠٠ ملي، والتيك بعده بـ٢٥٠، يعني ٣٥٠.
        assertEquals(350L, millisUntilNextMinute(at("2026-12-23T06:52:59.900")))
        // بالظبط على الحد: ٦٠:٢٥٠، يعني الدقيقة الجاية.
        assertEquals(60_250L, millisUntilNextMinute(at("2026-12-23T06:53:00.000")))
    }
}
```

المتوقع من `./gradlew :prayer:test :app:testDebugUnitTest`: كله أخضر، والاختبارات القديمة زي ما هي.

## 9. متعملش

- متحطش `LocalDate.now()` ولا `Instant.now()` من غير clock تحت `app/src/main` ولا `prayer/src/main`. الأمر في §5 هو الحكم.
- متغيّرش `WhileSubscribed(0)` لـ٥٠٠٠ من غير ما تحسب الرجوع من الخلفية: دي بالظبط اللحظة اللي الشاشة هتفضل فيها قديمة.
- متخلّيش التيك كل ٢٠ ثانية وتحسب إن الشاشة بقت أسرع: مفيش ثواني معروضة، فهي تلات إعادة حساب في الدقيقة لرقم بيتغيّر مرة.
- متقدّمش التيك قبل الحد عشان «يسبق» الساعة: الصلاة اللي جاية تفضل على الشاشة دقيقة زيادة بعد الأذان، والعدّاد يبقى دقيقة زيادة.
- متخزّنش `HomeUiState` في `remember` في الشاشة عشان «توفّر الحساب». الحساب رخيص، والقيمة القديمة هي العيب.
- متغيّرش `countdown` ولا `progress` ولا `next`. التلاتة اتظبطوا في Fix-04.
- متضيفش سطر نسبة ولا label تحت العدّاد. القرار ده اتاخد.
- متعملش Service ولا WorkManager: الشاشة بس هي اللي محتاجة الوقت ده، و`RESUMED` كفاية.

## 10. تلات سطور

١. **اللي كان ناقص:** `state(now)` كانت دالة نضيفة ومفيش حاجة بتنادي عليها غير مرة واحدة، فمفيش تيكر ولا flow، وجواها `LocalDate.now(zone)` بتقرا من ساعة الجهاز. عشان كده ٦:٥٣ كانت لسه بتقول ٥:١٥.

٢. **الساعة بقت بتشتغل:** `Clock` واحد محقون في الـViewModel، وفلو بينبعث بعد كل حد دقيقة ويبني `HomeUiState` من الصفر من الوقت الحقيقي، شغال طول ما الشاشة `RESUMED` وبيقف في الخلفية ويحسب فوراً لما ترجع. ٦:٥٣ بقت تقول الظهر و٤:٥٩، والمعادلة نفسها ما اتلمستش.

٣. **اللي سايبه لك:** `ZONE` و`CITY` لسه ثابتين، لأن شاشة المدينة مش موصولة بعد. غير كده مفيش حاجة محتاجة قرار.
