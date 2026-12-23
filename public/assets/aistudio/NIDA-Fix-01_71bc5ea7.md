# نداء: المواقيت والواجهة، باتش 01

**الكود الكامل للملفات التلاتة في §10 في الآخر، جاهز للنسخ.**

## 0. مفيش ريبو، فده مش diff على شجرتك

دورت على الكود في حساب `ziaddotdev`: `list-repos` رجّع 14 ريبو (loaders-media-collector، zzz، zzz-web، loaders-site، ziadyahya، ziaddotdev.github.io، register، LOADERS، ytdlp-android-kit، sdd، vitejs-vite-xvtpkwiz، Neo-Store، paletto، youtuaudio)، ومفيش فيهم نداء ولا أي حاجة فيها مواقيت. و`search-code` على `nida` و`prayer` و`مواقيت` و`athan` و`com.ziadev.nida` رجّع صفر.

يعني مش هقدر أقولك «السطر ٤٧ في الملف كذا»، لأني مشفتش الملف. اللي جاي كله مبني على حاجتين: الأرقام اللي في السكرين شوت، والسبيك بتاع نداء (NIDA-Build-Spec). الباتش نفسه ملفات جديدة بتتحط في المشروع، مش تعديل على ملفات موجودة، فمفيش تعارض مع شجرتك.

## 1. السبب الجذري

الستة كلهم متأخرين ١٤ ساعة بالظبط، والدقايق زي ما هي:

| الصلاة | الحقيقي (٢٢ ديسمبر، القاهرة) | التطبيق | الفرق |
|---|---|---|---|
| الفجر | 05:14 | 19:14 | +14 |
| الشروق | 06:47 | 20:47 | +14 |
| الظهر | 11:55 | 01:55 | +14 |
| العصر | 14:41 | 04:41 | +14 |
| المغرب | 17:01 | 07:01 | +14 |
| العشاء | 18:23 | 08:23 | +14 |

**الدقايق سليمة في الستة.** يعني الحساب الفلكي والـ`Instant` اللي طالع من المكتبة صح، والغلط كله في الطريق من الـ`Instant` للي بيتكتب على الشاشة. لو الحساب كان بايظ، الدقايق كانت اختلفت.

الـ١٤ دول مش رقم واحد، دول غلطتين راكبين على بعض:

1. **+2: المنطقة اتطبقت مرتين.** حاجة زي `LocalDateTime.of(date, time).toInstant(ZoneOffset.UTC)`، أو `Date.from(local.atZone(ZoneOffset.UTC).toInstant())`، أو `plusHours(2)` مكتوبة بإيد. النتيجة إن الـ`Instant` نفسه متزح ٢ ساعة.
2. **+12: خلط ١٢/٢٤.** الساعة بتتطبع بـ`(h + 12) % 24` أو `%12` غلط أو `hh` مع رقم ٢٤ ساعة. الستة كلهم بيطلعوا صح لو حسبت `(h + 12) % 24` على القيمة اللي اتزحنت ٢ ساعة.

الاتنين مع بعض = ١٤، وبيفسّروا الستة سطور بالحرف.

## 2. الإثبات من العدّاد

الساعة كانت 8:05، والظهر 11:55، يعني فاضل **3 س و 50 د**. التطبيق كتب **5 س و 50 د**. والفرق مش عشوائي: 8:05 + 5:50 = **13:55**، وده بالظبط 11:55 + 2.

تلات استنتاجات من سطر واحد:

- الـ+2 موجود في الـ`Instant` نفسه، مش في الفورمات بس، لأن العدّاد بيحسب على instants مش على نصوص.
- الـ+12 مش موجود في العدّاد، فهو في الفورمات بس.
- التطبيق اختار **الظهر** صح، والشروق عدّى. يعني اختيار الصلاة الجاية كان مظبوط، والغلط في العرض وفي الهدف.

عشان كده الإصلاح مش «اطرح ١٤»، ده ترقيع هيكسر تاني في الصيف. الإصلاح إن التحويل يحصل في مكان واحد.

**دور على الحاجات دي في مشروعك** (دي اللي بتعمل الـ+2 والـ+12):

```
toInstant(ZoneOffset.UTC)      ZoneOffset.UTC      atZone(ZoneOffset.UTC)
plusHours(2)                   hours + 2           "+02"      "GMT+2"
% 12                           + 12                ofPattern("hh      SimpleDateFormat("hh
Calendar.HOUR (مش HOUR_OF_DAY) TimeZone.getDefault
```

## 3. الباتش: إيه اللي جواه

`0001-nida-fix-01.patch` بيضيف ٣ ملفات، ومفيش فيه أي تعديل على ملف موجود، فبيتركب نضيف:

| الملف | بيعمل إيه |
|---|---|
| `prayer/src/main/kotlin/com/ziadev/nida/prayer/PrayerClock.kt` | مكان واحد للتحويل: `Instant` ← ساعة حائط ← نص. مع `next()` و`countdown()` و`progress()` |
| `prayer/src/test/kotlin/com/ziadev/nida/prayer/PrayerClockTest.kt` | الاختبارات: أرقام السبيك، أرقام السكرين شوت، الصيف (UTC+3)، وتخطي الشروق، والقلبة لبكرة |
| `app/src/main/kotlin/com/ziadev/nida/ui/home/NidaHome.kt` | شاشة Home كاملة بالخمس إصلاحات، على التوكنز والأدوار في السبيك وملف التايبوغرافي |

التركيب من جذر المشروع:

```bash
git apply 0001-nida-fix-01.patch      # أو: git am 0001-nida-fix-01.patch
./gradlew :prayer:test
```

لو موديول المواقيت عندك مش اسمه `:prayer`، انقل الملفين لمكانهم. مفيش أي اعتماديات جديدة: `java.time` والـMaterial 3 اللي عندك.

## 4. التوصيل في ٣ خطوات

**١. الـengine يرجّع instants، مش ساعات.** `PrayerEngine` يرجّع `PrayerDay(date, List<PrayerMoment>)` والـ`PrayerMoment` جواه `Instant`. ممنوع يرجّع `LocalTime` ولا نص، لأن أول ما الساعة تبقى نص، المنطقة بتضيع.

**٢. الـViewModel يبني الحالة من `PrayerClock` وبس:**

```kotlin
private val zone: ZoneId = ZoneId.of("Africa/Cairo")   // أو توقيت المدينة المختارة

fun state(now: Instant): HomeUiState {
    val today = engine.day(LocalDate.now(zone), zone)
    val tomorrow = engine.day(LocalDate.now(zone).plusDays(1), zone)
    val next = PrayerClock.next(today, tomorrow, now) ?: error("no next prayer")
    val left = PrayerClock.countdown(next.target.instant, now)

    return HomeUiState(
        city = "القاهرة",
        dateLabel = DATE.format(LocalDate.now(zone)),
        nextPrayerName = next.target.prayer.arabic,
        countdown = String.format(Locale.ROOT, "%d:%02d", left.hours, left.minutes),
        progress = PrayerClock.progress(next.previous.instant, next.target.instant, now),
        rows = today.ordered().map { m ->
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

private val DATE = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.forLanguageTag("ar-EG-u-nu-latn"))
```

`Locale.ROOT` في `String.format` مش تفصيلة: بـ`Locale("ar")` الأرقام بتطلع هندية (٣:٥٠)، وده بيكسر قاعدة «أرقام لاتينية في كل الشاشات». و`-u-nu-latn` في الـlocale بيمنع نفس الحكاية في التاريخ.

**٣. الشاشة:** بدّل الـroute القديم بـ`NidaHome(state, onToggleAdhan, onOpenCity, onOpenSettings)`. الشاشة مبتحسبش وقت خالص، بتعرض نصوص جاهزة.

## 5. مراجعة اختيار الصلاة الجاية

`PrayerClock.next()` بيشتغل بقواعد صريحة، وكل واحدة ليها اختبار في الباتش:

- **الشروق مش صلاة.** بيتخطى كهدف، وبيفضل صالح كبداية للفترة (الـring بيتقاس من الشروق للظهر، وده صح).
- **أول صلاة بعد «دلوقتي» بالظبط** (`isAfter`)، فلو الوقت لسه ما جاش بثانية، بتفضل هي الهدف.
- **بعد العشاء بتبقى فجر بكرة**، لأن الدالة بتاخد يوم بكرة كباراميتر. من غير ده، الساعة 11 بالليل التطبيق هيقولك «فجر النهارده» وده وقت عدّى.

نتايج الاختبارات المتوقعة: 8:05 ← الظهر 3:50. 5:20 ← الظهر (مش الشروق). 11:00 بالليل ← فجر بكرة 6:15. الصيف 21 يونيو ← UTC+3، والشتا 23 ديسمبر ← UTC+2.

## 6. الواجهة: الخمسة عيوب

الصورة المرفقة `NIDA-Home-Fix-01.png` فيها «قبل» و«بعد» جنب بعض. **دي موك أب HTML للشكل المستهدف، مش سكرين شوت من البيلد**، لأني مش عندي المشروع ولا أندرويد هنا. الأرقام والأحجام فيها من السبيك وملف التايبوغرافي.

| العيب | السبب المرجّح | الإصلاح في `NidaHome.kt` |
|---|---|---|
| فراغ ميت في النص | `Spacer` بوزن كبير أو `Arrangement.SpaceBetween` على عمود بياخد الشاشة كلها | إيقاع ثابت 34 / 14 / 30، والمحتوى كله في `Column` بيتسكرول، وشريط الأزرار تحت لوحده |
| الرقم «0» الزيادة | نص متجمّع بإيد (`Text("0" + ...)`) أو `%` على رقم غلط، أو `AnimatedContent` سايب قيمته الأولى | العدّاد بقى نص واحد من `String.format` في الـViewModel، مفيش أي تجميع في الشاشة |
| الحلقة ناقصة | `drawArc` من غير `track` كامل، وبداية زاوية غلط | `track` كامل 1.5dp + قوس بنسبة الوقت المنقضي من 12 بالظبط، `useCenter = false` |
| المعلومة مكررة | جملة فوق الـring + نفس الأرقام جواه | العدّاد مرة واحدة، جوه الـring. فوقه بس «الصلاة الجاية» |
| الصف مش مقروء | `SpaceBetween` بين الاسم والوقت | خط رفيع 1dp بينهم (leader)، فالصف بيتقري كسطر واحد زي جدول مطبوع |

الـring على وجه التحديد:

```kotlin
drawArc(track, startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(w))
drawArc(accent, startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
        style = Stroke(w, cap = StrokeCap.Round))
```

عن «0» الزيادة: مش هقدر أأكد مصدره من غير الكومبوزابل نفسه. لو لسه ظاهر بعد الباتش، ابعتهولي وأنا أشوفه. القاعدة اللي بيمنعها الباتش: مفيش حرف واحد في الشاشة بيتكتب برة دالة الفورمات.

## 7. حاجات تانية في الوقت، مش متصلّحة

مصلحتهاش، ومحتاجة قرارك:

1. **+2 ثابت في أي مكان تاني.** لو فيه `"Africa/Cairo"` متحوّلة لـ`+02:00` في أي ملف تاني (الألارم، الويدجت، الإشعار)، الصيف هيتأخر ساعة، لأن مصر بقت +3 من آخر جمعة في أبريل لآخر خميس في أكتوبر.
2. **تاريخ الحساب.** `DateComponents` لازم ياخد التاريخ المحلي للمدينة، مش تاريخ UTC. بعد نص الليل UTC، التاريخ بيختلف فيوم كامل.
3. **التقريب والألارم.** العرض يتقرّب للدقيقة، والألارم يتضبط على الـ`Instant` بالظبط، زي §4.5. أي ألارم مبني على نص متقرّب هيفرق دقيقة.
4. **إعادة الحساب.** محتاج يستجيب لـ`ACTION_TIMEZONE_CHANGED` و`ACTION_TIME_CHANGED` و`ACTION_DATE_CHANGED`، وميستخدمش كاش أقدم من آخر واحد فيهم.
5. **العشاء بعد نص الليل** في البلاد العالية، وتثبيت كل صلاة على يومها الشمسي مش على «النهارده» كساعة.

## 8. لو لسه فيه غلط بعد الباتش

حط السطرين دول مرة، وابعتلي المخرَج:

```kotlin
Log.d("NIDA", "instant=${next.target.instant} zone=${zone} offset=${zone.rules.getOffset(now)}")
Log.d("NIDA", "shown=${PrayerClock.format(next.target.instant, zone)} countdown=${state.countdown}")
```

لو الـ`offset` +02:00 والـ`shown` صح، المشكلة بقت في مكان تاني في الشاشة، ولو الـ`instant` نفسه غلط يبقى الغلط في الـengine لسه.

## 9. متعملش

- متطرحش ١٤ ولا ١٢ من أي وقت. ده بيصلّح النهارده وبيبوّظ الصيف.
- متخزّنش وقت كـ`LocalTime` أو نص في الموديل. `Instant` وبس.
- متعملش `toInstant(ZoneOffset.UTC)` على ساعة حائط. دايمًا `atZone(zone)`.
- متطبعش وقت بـ`hh` أو `SimpleDateFormat` أو `Calendar.HOUR`. `HH:mm` مع `Locale.ROOT`.
- متبنيش العدّاد ولا الأوقات بتجميع نصوص في الكومبوزابل.
- متحطش ارتفاع ثابت ولا `maxLines` على نص عادي، ومتنساش سقف 1.3× على أرقام العدّاد بس.

---

## 10. الكود كامل، ملف ملف

دي الملفات التلاتة بنصّها. انسخ منها على طول، ومحتاجش تفتح الـ`.patch`.

### `app/src/main/kotlin/com/ziadev/nida/ui/home/NidaHome.kt`

```kotlin
package com.ziadev.nida.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** One row of the day's list. [muted] is for الشروق: a time, not a prayer. */
data class PrayerTimeRow(
    val name: String,
    val time: String,
    val isCurrent: Boolean = false,
    val muted: Boolean = false,
)

/**
 * Everything the screen draws, already formatted. The screen does no time arithmetic:
 * [countdown] and [progress] come from PrayerClock, [rows] from PrayerClock.format.
 */
data class HomeUiState(
    val city: String,
    val dateLabel: String,
    val nextPrayerName: String,
    val countdown: String,
    val progress: Float,
    val rows: List<PrayerTimeRow>,
    val adhanEnabled: Boolean,
)

/**
 * Home, rebuilt against the five things that were wrong:
 *
 *  1. No dead band in the middle. The list starts one 30 dp step under the ring.
 *  2. No stray "0". Nothing on this screen is built by gluing characters together; the
 *     countdown is one string from one place.
 *  3. The ring is a full track plus a proportional arc from 12 o'clock. It can never look
 *     like a fragment floating in space.
 *  4. The countdown appears once. It used to be a sentence above the ring and the same
 *     numbers inside it.
 *  5. Name and time are joined by a hairline leader, so the row reads as one line.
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
                Text(
                    text = "الصلاة الجاية",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(14.dp))
                CountdownRing(
                    progress = state.progress,
                    modifier = Modifier
                        .size(232.dp)
                        .align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = state.nextPrayerName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = state.countdown,
                        style = countdownStyle(),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "ساعة : دقيقة",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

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

@Composable
private fun Header(city: String, dateLabel: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = city, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
        Text(
            text = dateLabel,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * A 1 dp track and an accent arc for the elapsed part of the interval. Starts at twelve
 * o'clock, grows clockwise, and is drawn with useCenter = false so it stays a ring.
 */
@Composable
private fun CountdownRing(
    progress: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val track = MaterialTheme.colorScheme.outlineVariant
    val accent = MaterialTheme.colorScheme.primary
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "countdownRing",
    )

    Box(modifier = modifier.semantics(mergeDescendants = true) {}, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 1.5.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth),
            )
            if (animated > 0f) {
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) { content() }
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
 *  3. Display is always 24-hour ("05:14"), Latin digits, Locale.ROOT. One format, one place.
 */
object PrayerClock {

    private val HH_MM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

    /** Wall clock in [zone]. The only place an Instant becomes a time a human sees. */
    fun wallClock(instant: Instant, zone: ZoneId): LocalTime = instant.atZone(zone).toLocalTime()

    /** "05:14" in [zone]. 24-hour, never a 12-hour pattern, never a manual +12. */
    fun format(instant: Instant, zone: ZoneId): String = wallClock(instant, zone).format(HH_MM)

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
        assertEquals("05:15", PrayerClock.format(dec23.momentOf(Prayer.FAJR)!!.instant, cairo))
        assertEquals("06:48", PrayerClock.format(dec23.momentOf(Prayer.SUNRISE)!!.instant, cairo))
        assertEquals("11:54", PrayerClock.format(dec23.momentOf(Prayer.DHUHR)!!.instant, cairo))
        assertEquals("14:42", PrayerClock.format(dec23.momentOf(Prayer.ASR)!!.instant, cairo))
        assertEquals("17:00", PrayerClock.format(dec23.momentOf(Prayer.MAGHRIB)!!.instant, cairo))
        assertEquals("18:24", PrayerClock.format(dec23.momentOf(Prayer.ISHA)!!.instant, cairo))
    }

    @Test
    fun `rebuilding a local time as UTC is what shifted the app by two hours`() {
        // The bug, kept as a test so it cannot come back: a wall clock read as UTC.
        val wrong = LocalDateTime.of(2026, 12, 23, 11, 54).toInstant(ZoneOffset.UTC)
        assertEquals("13:54", PrayerClock.format(wrong, cairo))

        // The right way: the zone's own rules.
        val right = PrayerClock.instantAt(day, LocalTime.of(11, 54), cairo)
        assertEquals("11:54", PrayerClock.format(right, cairo))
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
        assertEquals("11:54", PrayerClock.format(dhuhr, cairo))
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
    fun `countdown never goes negative`() {
        val c = PrayerClock.countdown(at("11:54"), at("12:30"))
        assertEquals(0L, c.totalSeconds)
    }
}
```
