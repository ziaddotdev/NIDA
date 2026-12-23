package com.ziadev.nida.ui.home

import android.graphics.Matrix
import android.graphics.Path as AndroidPath
import android.graphics.PathMeasure
import android.graphics.RectF
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.toPath
import com.ziadev.nida.R
import com.ziadev.nida.data.CityTable
import com.ziadev.nida.location.TimeZoneResolver
import com.ziadev.nida.prayer.NextPrayerStatus
import com.ziadev.nida.prayer.NidaDigits
import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.prayer.PrayerClock
import com.ziadev.nida.prayer.PrayerDay
import com.ziadev.nida.prayer.PrayerEngine
import com.ziadev.nida.ui.NidaUiState
import com.ziadev.nida.ui.components.NidaWordmark
import com.ziadev.nida.ui.components.NoticeStrip
import com.ziadev.nida.ui.components.NoticeTone
import com.ziadev.nida.ui.components.StateBlock
import com.ziadev.nida.ui.theme.NidaMotion
import com.ziadev.nida.ui.theme.NidaTheme
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/** Static 12-sided cookie hero container size holding the countdown inside. */
private val COOKIE_HERO_SIZE = 248.dp

/** The smallest the hero may get before the column is allowed to scroll instead. */
private val COOKIE_HERO_MIN_SIZE = 150.dp

/** One row of the day's timetable. All six have to fit beside the hero. */
private val PRAYER_ROW_MIN_HEIGHT = 44.dp

/**
 * Everything in the home column that is not the hero: the top spacer, the header, the section
 * rule and the spacers around the hero, the timetable heading with its two rules, the six rows,
 * the closing spacer and the pinned actions bar under the scroll area.
 *
 * The hero takes whatever height is left over, up to [COOKIE_HERO_SIZE], so a phone that is not
 * tall enough for the whole design still shows the entire day instead of hiding المغرب and
 * العشاء behind the actions bar.
 */
private val HOME_CHROME_HEIGHT = 8.dp + 48.dp + 12.dp + 20.dp + 8.dp + 12.dp + 34.dp +
    PRAYER_ROW_MIN_HEIGHT * 6 + 12.dp + 57.dp

private val DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.forLanguageTag("ar-EG-u-nu-latn"))

/** One row of the day's timetable. [muted] is for الشروق: a time, not a prayer. */
private data class PrayerTimeRow(
    val name: String,
    val time: String,
    val isCurrent: Boolean = false,
    val muted: Boolean = false
)

/**
 * Home screen per NIDA-Fix-03:
 *  - Clean dot-free wordmark header + city & Arabic-Indic date.
 *  - StateGlyph (24 dp) anchored on hairline rule at start of "الصلاة الجاية".
 *  - Determinate Material 3 Expressive LoadingIndicator walking 6 polygons (no infinite spin).
 *  - Text sits UNDER the filled shape (never ink on ink): prayer name, countdown (capped 1.3x),
 *    "ساعة : دقيقة", and percentage line ("عدّى ٦٢٪").
 *  - Hairline leader rows in Arabic-Indic digits via PrayerClock / NidaDigits.
 *  - Pinned bottom actions bar outside scroll.
 */
@Composable
fun HomeScreen(
    state: NidaUiState,
    onToggleAdhanMaster: (Boolean) -> Unit,
    onOpenCityPicker: () -> Unit,
    onOpenSettings: () -> Unit,
    onUseDeviceTz: (Boolean) -> Unit,
    onDismissMissed: () -> Unit,
    onStopActiveAdhan: () -> Unit,
    onMarkRevealShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = state.today
    val next = state.nextPrayer

    var contentVisible by remember { mutableStateOf(state.settings.wordmarkRevealShown) }
    LaunchedEffect(state.settings.wordmarkRevealShown) {
        if (!state.settings.wordmarkRevealShown) {
            delay(NidaMotion.REVEAL_DURATION_MS.toLong())
            contentVisible = true
            onMarkRevealShown()
        }
    }

    val cityName = state.settings.effectiveLocation().nameAr
    val dateLabel = remember(today?.date) {
        today?.date?.let { NidaDigits.of(DATE_FORMATTER.format(it)) }.orEmpty()
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clickable(enabled = !contentVisible) {
                contentVisible = true
                onMarkRevealShown()
            }
    ) {
        val isTwoPane = maxWidth >= 680.dp

        // The hero is the only elastic thing on this screen; see HOME_CHROME_HEIGHT.
        val heroSize = if (isTwoPane) {
            COOKIE_HERO_SIZE
        } else {
            (maxHeight - HOME_CHROME_HEIGHT).coerceIn(COOKIE_HERO_MIN_SIZE, COOKIE_HERO_SIZE)
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = if (isTwoPane) 960.dp else 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(Modifier.height(8.dp))
                HomeHeader(
                    city = cityName,
                    dateLabel = dateLabel,
                    onCityClick = onOpenCityPicker
                )

                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(animationSpec = NidaMotion.stateTween())
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HomeNotices(
                            state = state,
                            onUseDeviceTz = onUseDeviceTz,
                            onDismissMissed = onDismissMissed,
                            onStopActiveAdhan = onStopActiveAdhan,
                            onOpenSettings = onOpenSettings
                        )

                        if (today == null || next == null) {
                            Spacer(Modifier.height(24.dp))
                            StateBlock(
                                title = stringResource(R.string.home_error_location),
                                actionLabel = stringResource(R.string.home_action_city),
                                onAction = onOpenCityPicker
                            )
                        } else {
                            val startIsToday = next.previousInstant.atZone(today.zoneId).toLocalDate() == today.date
                            val rows = Prayer.entries.map { prayer ->
                                val isCurrent = startIsToday && prayer == next.previousPrayer && prayer.isObligatory
                                PrayerTimeRow(
                                    name = prayer.arabicName,
                                    time = PrayerClock.format(today.displayInstant(prayer), today.zoneId),
                                    isCurrent = isCurrent,
                                    muted = !prayer.isObligatory
                                )
                            }
                            val leadMinutes = if (state.settings.preAdhanLeadMinutes > 0) {
                                state.settings.preAdhanLeadMinutes
                            } else {
                                15
                            }
                            val intervalMin = (next.totalDurationSeconds / 60L).coerceAtLeast(1L)
                            val leadStart = (1f - leadMinutes.toFloat() / intervalMin.toFloat()).coerceIn(0f, 1f)

                            if (isTwoPane) {
                                Spacer(Modifier.height(24.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        NextPrayerLine()
                                        Spacer(Modifier.height(12.dp))
                                        NextPrayerCountdown(
                                            next = next,
                                            leadStart = leadStart,
                                            heroSize = COOKIE_HERO_SIZE
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1.1f)) {
                                        TodayTimetable(rows = rows)
                                    }
                                }
                            } else {
                                Spacer(Modifier.height(12.dp))
                                NextPrayerLine()

                                Spacer(Modifier.height(8.dp))
                                NextPrayerCountdown(
                                    next = next,
                                    leadStart = leadStart,
                                    heroSize = heroSize,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )

                                Spacer(Modifier.height(12.dp))
                                TodayTimetable(rows = rows)
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                    }
                }
            }

            BottomActions(
                adhanEnabled = state.settings.adhanMasterEnabled,
                onToggleAdhan = onToggleAdhanMaster,
                onOpenCity = onOpenCityPicker,
                onOpenSettings = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (isTwoPane) 960.dp else 600.dp)
            )
        }
    }
}

@Composable
private fun HomeHeader(
    city: String,
    dateLabel: String,
    onCityClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable(onClick = onCityClick)
                .testTag("home_header_city_button"),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = city,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        NidaWordmark(fontSize = 28.sp)
    }
}

/**
 * Clean section header rule without any oval glyph beside the text (avoids looking like '0').
 */
@Composable
private fun NextPrayerLine() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "الصلاة الجاية",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}

/**
 * Precomputed geometry of the static 12-sided cookie contour scaled to a specific pixel size,
 * so the thin countdown line hugs every crest and valley with zero offset and starts at 12 o'clock.
 */
private class CookieContour(
    val fullPath: AndroidPath,
    val totalLength: Float,
    val topDistance: Float,
    val isClockwise: Boolean
) {
    private val measure = PathMeasure(fullPath, true)
    private val scratchPos = FloatArray(2)

    fun extractRemaining(fractionRemaining: Float, out: AndroidPath): Offset {
        out.reset()
        val f = fractionRemaining.coerceIn(0f, 1f)
        if (totalLength <= 0f) return Offset.Zero

        val remLen = totalLength * f
        val startDist: Float
        val tipDist: Float
        if (isClockwise) {
            // Elapsed portion sweeps clockwise from 12 o'clock; remaining runs clockwise back to 12 o'clock.
            val elapsedLen = totalLength - remLen
            startDist = wrap(topDistance + elapsedLen)
            tipDist = startDist
        } else {
            // Winding is counter-clockwise: remaining spans CCW from 12 o'clock, leaving elapsed CW from 12 o'clock.
            startDist = topDistance
            tipDist = wrap(topDistance + remLen)
        }

        if (f >= 0.999f) {
            out.addPath(fullPath)
        } else if (f > 0.001f) {
            val end = startDist + remLen
            if (end <= totalLength) {
                measure.getSegment(startDist, end, out, true)
            } else {
                measure.getSegment(startDist, totalLength, out, true)
                measure.getSegment(0f, end - totalLength, out, false)
            }
        }

        measure.getPosTan(tipDist, scratchPos, null)
        return Offset(scratchPos[0], scratchPos[1])
    }

    private fun wrap(d: Float): Float = ((d % totalLength) + totalLength) % totalLength
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun buildCookieContour(width: Float, height: Float, insetPx: Float): CookieContour {
    val raw = MaterialShapes.Cookie12Sided.toPath()
    val bounds = RectF()
    raw.computeBounds(bounds, true)

    val availW = (width - insetPx * 2f).coerceAtLeast(1f)
    val availH = (height - insetPx * 2f).coerceAtLeast(1f)
    val bw = bounds.width().coerceAtLeast(0.001f)
    val bh = bounds.height().coerceAtLeast(0.001f)
    val scale = minOf(availW / bw, availH / bh)

    val matrix = Matrix().apply {
        postTranslate(-bounds.centerX(), -bounds.centerY())
        postScale(scale, scale)
        postTranslate(width / 2f, height / 2f)
    }
    raw.transform(matrix)

    val measure = PathMeasure(raw, true)
    val total = measure.length
    val pos = FloatArray(2)
    val centerX = width / 2f
    val samples = 720
    var bestDist = 0f
    var bestY = Float.MAX_VALUE
    var bestDx = Float.MAX_VALUE

    for (i in 0 until samples) {
        val d = (i.toFloat() / samples) * total
        measure.getPosTan(d, pos, null)
        val dx = kotlin.math.abs(pos[0] - centerX)
        if (pos[1] < bestY - 0.25f || (kotlin.math.abs(pos[1] - bestY) <= 0.25f && dx < bestDx)) {
            bestY = pos[1]
            bestDx = dx
            bestDist = d
        }
    }

    val topPos = FloatArray(2)
    val nextPos = FloatArray(2)
    measure.getPosTan(bestDist, topPos, null)
    measure.getPosTan(((bestDist + (total / samples)) % total), nextPos, null)
    val clockwise = nextPos[0] >= topPos[0]

    return CookieContour(
        fullPath = raw,
        totalLength = total,
        topDistance = bestDist,
        isClockwise = clockwise
    )
}

/**
 * Static 12-sided cookie shape holding the remaining-time countdown inside it,
 * with a thin exact progress line tracing the scalloped perimeter clockwise to 12 o'clock.
 * Zero morphing, zero spinning, zero idle motion.
 */
@Composable
private fun NextPrayerCountdown(
    next: NextPrayerStatus,
    leadStart: Float,
    heroSize: Dp,
    modifier: Modifier = Modifier
) {
    val countdown = PrayerClock.countdownRoundedUp(next.secondsRemaining)
    val percentDone = (next.fractionElapsed * 100f).roundToInt().coerceIn(0, 100)
    val fractionRemaining = (1f - next.fractionElapsed).coerceIn(0f, 1f)
    val percentText = "عدّى " + NidaDigits.of(percentDone) + "٪"
    val announcement = NidaDigits.of(
        String.format(
            Locale.ROOT,
            "%s بعد %d س و %d د، عدّى %d بالميّة من الوقت",
            next.nextPrayer.arabicName,
            countdown.hours,
            countdown.minutes,
            percentDone
        )
    )

    val inLeadWindow = next.fractionElapsed >= leadStart
    val containerColor = MaterialTheme.colorScheme.primaryContainer
    val trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
    val progressColor = MaterialTheme.colorScheme.primary
    val countdownColor = if (inLeadWindow) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    val mutedTextColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
    val segmentPath = remember { AndroidPath() }

    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(heroSize)
            .semantics(mergeDescendants = true) { contentDescription = announcement }
            .testTag("next_prayer_hero")
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val progressStrokeDp = if (inLeadWindow) 3.dp else 2.5.dp
        val dotRadiusDp = if (inLeadWindow) 4.5.dp else 4.dp
        val insetPx = with(density) { (dotRadiusDp + 1.5.dp).toPx() }

        val contour = remember(widthPx, heightPx, insetPx) {
            buildCookieContour(widthPx, heightPx, insetPx)
        }
        val composeFullPath = remember(contour) { contour.fullPath.asComposePath() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Static cookie fill
            drawPath(path = composeFullPath, color = containerColor)

            // Delicate full-perimeter track representing the total prayer interval
            drawPath(
                path = composeFullPath,
                color = trackColor,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Exact remaining-time line hugging every scalloped edge, ending at 12 o'clock
            val tip = contour.extractRemaining(fractionRemaining, segmentPath)
            if (fractionRemaining > 0.001f) {
                drawPath(
                    path = segmentPath.asComposePath(),
                    color = progressColor,
                    style = Stroke(
                        width = progressStrokeDp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // Crisp static marker dot pinpointing the exact live countdown position on the edge
            if (fractionRemaining in 0.001f..0.999f) {
                val r = dotRadiusDp.toPx()
                drawCircle(color = containerColor, radius = r + 1.5.dp.toPx(), center = tip)
                drawCircle(color = progressColor, radius = r, center = tip)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = next.nextPrayer.arabicName,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.semantics { heading() }
            )
            Spacer(Modifier.height(2.dp))
            // Hours and minutes are two separate blocks with a hairline between them. One run of
            // four digits reads as a single blob, and a lone ٩ in Cairo Bold is easy to mistake for
            // ٥; a divider and a real gap keep the two parts apart. Laid out left to right because
            // that is the direction the digits themselves run, even in an RTL screen.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = NidaDigits.of(countdown.hours.toString()),
                        style = countdownStyle(heroSize),
                        color = countdownColor
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = heroSize * 0.055f)
                            .width(1.5.dp)
                            .height(heroSize * 0.15f)
                            .background(countdownColor.copy(alpha = 0.4f))
                    )
                    Text(
                        text = NidaDigits.of(String.format(Locale.ROOT, "%02d", countdown.minutes)),
                        style = countdownStyle(heroSize),
                        color = countdownColor
                    )
                }
            }
            Text(
                text = "باقي · ساعة : دقيقة",
                style = MaterialTheme.typography.labelSmall,
                color = mutedTextColor
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = percentText,
                style = MaterialTheme.typography.labelSmall,
                color = mutedTextColor
            )
        }
    }
}

/**
 * Countdown type size for a hero of this size. The digits take roughly a quarter of the hero's
 * height so they stay the loudest thing on the screen even after the hero shrinks to fit the day.
 */
@Composable
private fun countdownStyle(heroSize: Dp): TextStyle {
    val density = LocalDensity.current
    val base = heroSize.value * 0.30f
    val size = with(density) { (base * density.fontScale.coerceAtMost(1.22f)).dp.toSp() }
    return MaterialTheme.typography.displayLarge.copy(fontSize = size, lineHeight = size)
}

@Composable
private fun TodayTimetable(rows: List<PrayerTimeRow>) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.home_today_times),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(7.dp))
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
        Spacer(Modifier.height(6.dp))
        rows.forEach { row -> PrayerRow(row) }
    }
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
            .heightIn(min = PRAYER_ROW_MIN_HEIGHT)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = row.name,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (row.isCurrent) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = color
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
        Text(
            text = row.time,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (row.isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = color,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun BottomActions(
    adhanEnabled: Boolean,
    onToggleAdhan: (Boolean) -> Unit,
    onOpenCity: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 24.dp)) {
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { onToggleAdhan(!adhanEnabled) },
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("home_toggle_adhan_button")
            ) {
                Text(
                    text = if (adhanEnabled) stringResource(R.string.home_adhan_on)
                    else stringResource(R.string.home_adhan_off),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            VerticalDivider(
                modifier = Modifier.height(24.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            TextButton(
                onClick = onOpenCity,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("home_action_city_button")
            ) {
                Text(
                    text = stringResource(R.string.home_action_city),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            VerticalDivider(
                modifier = Modifier.height(24.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            TextButton(
                onClick = onOpenSettings,
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("home_action_settings_button")
            ) {
                Text(
                    text = stringResource(R.string.home_action_settings),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun HomeNotices(
    state: NidaUiState,
    onUseDeviceTz: (Boolean) -> Unit,
    onDismissMissed: () -> Unit,
    onStopActiveAdhan: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val active = state.activeAdhanPrayer
    if (active != null) {
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.home_playing_adhan, active),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onStopActiveAdhan)
                        .padding(horizontal = 10.dp)
                        .testTag("home_stop_adhan_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Stop,
                            contentDescription = stringResource(R.string.home_stop_adhan),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.home_stop_adhan),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    val missedName = state.settings.lastMissedPrayerName
    if (missedName != null) {
        Spacer(modifier = Modifier.height(10.dp))
        NoticeStrip(
            text = stringResource(R.string.home_missed_prayer, missedName),
            tone = NoticeTone.INFO,
            actionLabel = stringResource(R.string.times_close),
            onAction = onDismissMissed
        )
    }

    if (!state.permissions.exactAlarmGranted) {
        Spacer(modifier = Modifier.height(10.dp))
        NoticeStrip(
            text = stringResource(R.string.home_exact_alarm_warning),
            tone = NoticeTone.ALERT,
            actionLabel = stringResource(R.string.home_action_settings),
            onAction = onOpenSettings
        )
    } else if (!state.permissions.notificationsGranted) {
        Spacer(modifier = Modifier.height(10.dp))
        NoticeStrip(
            text = stringResource(R.string.home_notif_warning),
            tone = NoticeTone.ALERT,
            actionLabel = stringResource(R.string.home_action_settings),
            onAction = onOpenSettings
        )
    }

    val tzMismatch = state.timezoneMismatch
    if (tzMismatch != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.small)
                .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val cityClockNote = if (state.nowInstant != Instant.EPOCH) {
                val cityZone = state.settings.location.zoneId()
                val cityTime = PrayerClock.format(state.nowInstant, cityZone)
                val offset = TimeZoneResolver.formatOffsetAr(tzMismatch.second, state.nowInstant)
                " · ${state.settings.location.nameAr}: $cityTime ($offset)"
            } else {
                ""
            }
            val activeNote = if (state.settings.useDeviceTimeZone) {
                "بتستخدم توقيت الجهاز (${tzMismatch.first})$cityClockNote"
            } else {
                "توقيت الجهاز مختلف عن المدينة$cityClockNote"
            }
            Text(
                text = activeNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val usingCity = !state.settings.useDeviceTimeZone
                TextButton(
                    onClick = { onUseDeviceTz(false) },
                    colors = if (usingCity) {
                        ButtonDefaults.textButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        ButtonDefaults.textButtonColors()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        stringResource(R.string.home_use_city_tz),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                TextButton(
                    onClick = { onUseDeviceTz(true) },
                    colors = if (!usingCity) {
                        ButtonDefaults.textButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        ButtonDefaults.textButtonColors()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        stringResource(R.string.home_use_device_tz),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    if (!state.settings.adhanMasterEnabled) {
        Spacer(modifier = Modifier.height(10.dp))
        NoticeStrip(
            text = stringResource(R.string.home_no_alerts),
            tone = NoticeTone.INFO
        )
    }

    if (state.isTimesStale) {
        Spacer(modifier = Modifier.height(10.dp))
        NoticeStrip(
            text = stringResource(R.string.home_stale_warning),
            tone = NoticeTone.INFO
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun HomeDarkPreview() {
    val cairo = CityTable.DEFAULT_CITY
    val date = LocalDate.of(2026, 12, 22)
    val y = PrayerEngine.calculateDay(cairo, date.minusDays(1))
    val t = PrayerEngine.calculateDay(cairo, date)
    val tm = PrayerEngine.calculateDay(cairo, date.plusDays(1))
    val now = PrayerClock.instantAt(date, java.time.LocalTime.of(8, 5), cairo.zoneId())
    val next = PrayerEngine.nextObligatoryPrayer(now, y, t, tm)
    NidaTheme(darkTheme = true) {
        HomeScreen(
            state = NidaUiState(
                isLoading = false,
                settings = com.ziadev.nida.data.NidaSettings(wordmarkRevealShown = true),
                yesterday = y,
                today = t,
                tomorrow = tm,
                nextPrayer = next
            ),
            onToggleAdhanMaster = {},
            onOpenCityPicker = {},
            onOpenSettings = {},
            onUseDeviceTz = {},
            onDismissMissed = {},
            onStopActiveAdhan = {},
            onMarkRevealShown = {}
        )
    }
}
