package com.ziadev.nida.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/** The tallest the next-prayer hero gets, and the shortest before the column scrolls instead. */
private val HERO_SIZE = 248.dp
private val HERO_MIN_SIZE = 150.dp

/**
 * The hero's design container. Every hero metric below is stated at this size, and the whole
 * block scales down with the container on a phone that is too short for the full design.
 */
private val HERO_DESIGN_SIZE = 200.dp

/** Prayer name, remaining time and unit label sizes at [HERO_DESIGN_SIZE]. */
private val HERO_NAME_SIZE = 38.dp
private val HERO_DIGIT_SIZE = 108.dp
private val HERO_UNIT_SIZE = 14.dp

/**
 * Baseline to baseline distances read off the approved mock: the name's baseline to the digits',
 * and the digits' to the unit labels'. The runs are placed by baseline rather than by line box,
 * because a line box carries leading that moves the ink and would break those two gaps.
 */
private val HERO_NAME_TO_DIGITS = 94.dp
private val HERO_DIGITS_TO_UNIT = 21.dp

/** The name's baseline, measured from the top of the hero's ink block at [HERO_DESIGN_SIZE]. */
private val HERO_NAME_BASELINE = 27.dp

/** Ink height of the whole hero block at [HERO_DESIGN_SIZE]. */
private val HERO_BLOCK_HEIGHT = 145.dp

/** The separator between the hours and minutes blocks. */
private const val COLON = ":"

/** The unit labels stay quieter than the number: ink at 56% over the page background. */
private const val HERO_UNIT_ALPHA = 0.56f

/** One row of the day's timetable. All six have to fit beside the hero. */
private val PRAYER_ROW_MIN_HEIGHT = 44.dp

/**
 * Everything in the home column that is not the hero: the top spacer, the header, the section
 * rule and the spacers around the hero, the timetable heading with its two rules, the six rows,
 * the closing spacer and the pinned actions bar under the scroll area.
 *
 * The hero takes whatever height is left over, up to [HERO_SIZE], so a phone that is not
 * tall enough for the whole design still shows the entire day instead of hiding المغرب and
 * العشاء behind the actions bar.
 */
private val HOME_CHROME_HEIGHT = 8.dp + 48.dp + 12.dp + 20.dp + 8.dp + 12.dp + 34.dp +
    PRAYER_ROW_MIN_HEIGHT * 6 + 12.dp + 57.dp

private val DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.forLanguageTag("ar-EG-u-nu-latn"))

/** One row of the day's timetable. [muted] is for الشروق: a time, not a prayer. */
@Immutable
private data class PrayerTimeRow(
    val name: String,
    val time: String,
    val isCurrent: Boolean = false,
    val muted: Boolean = false
)

/**
 * Home screen per NIDA-Fix-03:
 *  - Clean dot-free wordmark header + city & Arabic-Indic date.
 *  - Section rule for "الصلاة الجاية", then the flat hero: prayer name, the remaining time as the
 *    loudest thing on the screen, and a small unit label under each half of the number. No shape,
 *    no perimeter, no marker dot (client direction for 1.0.2).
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

    // effectiveLocation() copies the location and asks for the system zone when the device zone is
    // in use, so it is remembered rather than called on every recomposition.
    val cityName = remember(state.settings.location, state.settings.useDeviceTimeZone) {
        state.settings.effectiveLocation()
    }.nameAr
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
            HERO_SIZE
        } else {
            (maxHeight - HOME_CHROME_HEIGHT).coerceIn(HERO_MIN_SIZE, HERO_SIZE)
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
                            // Six time formats are not free, and this block used to rebuild them on
                            // every emission, which is once a minute. They only change when the day
                            // or the current prayer does.
                            val rows = remember(today, startIsToday, next.previousPrayer) {
                                Prayer.entries.map { prayer ->
                                    val isCurrent = startIsToday && prayer == next.previousPrayer && prayer.isObligatory
                                    PrayerTimeRow(
                                        name = prayer.arabicName,
                                        time = PrayerClock.format(today.displayInstant(prayer), today.zoneId),
                                        isCurrent = isCurrent,
                                        muted = !prayer.isObligatory
                                    )
                                }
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
                                            heroSize = HERO_SIZE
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
 * The next-prayer hero: the prayer name, the remaining time as the loudest thing on the screen,
 * and one small unit label under each half of the number. Flat on the page background: no shape,
 * no perimeter, no marker dot.
 *
 * The block is centred inside a container [heroSize] tall, which is what keeps the timetable
 * where the mock puts it: the hero is the only elastic part of the column (see
 * [HOME_CHROME_HEIGHT]), so a phone that is too short shrinks the whole block instead of hiding
 * a prayer behind the actions bar.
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
    // The percent line is gone from the hero by the client's call, but the spoken description
    // still carries it for a screen reader.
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
    val digitColor = if (inLeadWindow) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val nameColor = MaterialTheme.colorScheme.onSurface
    val unitColor = MaterialTheme.colorScheme.onSurface.copy(alpha = HERO_UNIT_ALPHA)

    val density = LocalDensity.current
    val scale = (heroSize / HERO_DESIGN_SIZE).coerceAtMost(1f)
    // Sizes are stated in dp and converted with toSp(), so the hero keeps the mock's proportions
    // whatever the phone's font scale is. A hero that followed the font scale would grow past the
    // space the column has for it, and the client asked for a size that never moves.
    val nameSp = with(density) { (HERO_NAME_SIZE * scale).toSp() }
    val digitSp = with(density) { (HERO_DIGIT_SIZE * scale).toSp() }
    val unitSp = with(density) { (HERO_UNIT_SIZE * scale).toSp() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heroSize)
            .semantics(mergeDescendants = true) { contentDescription = announcement }
            .testTag("next_prayer_hero"),
        contentAlignment = Alignment.Center
    ) {
        CountdownBlock(
            name = next.nextPrayer.arabicName,
            hours = PrayerClock.formatCountdownHours(countdown),
            minutes = PrayerClock.formatCountdownMinutes(countdown),
            hoursUnit = stringResource(R.string.hour_short),
            minutesUnit = stringResource(R.string.minute_short),
            nameStyle = MaterialTheme.typography.headlineMedium.copy(
                fontSize = nameSp,
                lineHeight = nameSp
            ),
            digitStyle = MaterialTheme.typography.displayLarge.copy(
                fontSize = digitSp,
                lineHeight = digitSp
            ),
            unitStyle = MaterialTheme.typography.labelMedium.copy(
                fontSize = unitSp,
                lineHeight = unitSp
            ),
            nameColor = nameColor,
            digitColor = digitColor,
            unitColor = unitColor,
            scale = scale
        )
    }
}

/**
 * Lays the hero's six runs out by baseline.
 *
 * The name, the hours block, the colon and the minutes block sit on one measured baseline chain,
 * and each unit label is centred under its own digit block, never under the number as a whole.
 * Baseline placement is what keeps the mock's gaps: a line box carries leading the mock never
 * accounted for, and using it would push the name away from the digits.
 *
 * Order follows the layout direction, because the runs are in reading order: the hours block
 * comes first, so it takes the right side in Arabic and the left side in English.
 */
@Composable
private fun CountdownBlock(
    name: String,
    hours: String,
    minutes: String,
    hoursUnit: String,
    minutesUnit: String,
    nameStyle: TextStyle,
    digitStyle: TextStyle,
    unitStyle: TextStyle,
    nameColor: Color,
    digitColor: Color,
    unitColor: Color,
    scale: Float
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current
    val nameBaseline = with(density) { (HERO_NAME_BASELINE * scale).toPx() }
    val nameToDigits = with(density) { (HERO_NAME_TO_DIGITS * scale).toPx() }
    val digitsToUnit = with(density) { (HERO_DIGITS_TO_UNIT * scale).toPx() }
    val blockHeight = with(density) { (HERO_BLOCK_HEIGHT * scale).toPx() }

    Layout(
        content = {
            HeroRun(text = name, style = nameStyle, color = nameColor)
            HeroRun(text = hours, style = digitStyle, color = digitColor)
            HeroRun(text = COLON, style = digitStyle, color = digitColor)
            HeroRun(text = minutes, style = digitStyle, color = digitColor)
            HeroRun(text = hoursUnit, style = unitStyle, color = unitColor)
            HeroRun(text = minutesUnit, style = unitStyle, color = unitColor)
        }
    ) { measurables, _ ->
        val loose = Constraints(0, Constraints.Infinity, 0, Constraints.Infinity)
        val places = measurables.map { it.measure(loose) }
        val namePlace = places[0]
        val hoursPlace = places[1]
        val colonPlace = places[2]
        val minutesPlace = places[3]
        val hoursUnitPlace = places[4]
        val minutesUnitPlace = places[5]

        val numberWidth = hoursPlace.width + colonPlace.width + minutesPlace.width
        val width = maxOf(numberWidth, namePlace.width)
        val numberLeft = (width - numberWidth) / 2

        val hoursX: Int
        val colonX: Int
        val minutesX: Int
        if (rtl) {
            hoursX = numberLeft + numberWidth - hoursPlace.width
            colonX = hoursX - colonPlace.width
            minutesX = colonX - minutesPlace.width
        } else {
            hoursX = numberLeft
            colonX = hoursX + hoursPlace.width
            minutesX = colonX + colonPlace.width
        }

        val digitsBaselineY = nameBaseline + nameToDigits
        val unitBaselineY = digitsBaselineY + digitsToUnit

        layout(width, blockHeight.roundToInt()) {
            namePlace.place(
                x = (width - namePlace.width) / 2,
                y = (nameBaseline - namePlace.baseline()).roundToInt()
            )
            hoursPlace.place(hoursX, (digitsBaselineY - hoursPlace.baseline()).roundToInt())
            colonPlace.place(colonX, (digitsBaselineY - colonPlace.baseline()).roundToInt())
            minutesPlace.place(minutesX, (digitsBaselineY - minutesPlace.baseline()).roundToInt())
            hoursUnitPlace.place(
                x = hoursX + (hoursPlace.width - hoursUnitPlace.width) / 2,
                y = (unitBaselineY - hoursUnitPlace.baseline()).roundToInt()
            )
            minutesUnitPlace.place(
                x = minutesX + (minutesPlace.width - minutesUnitPlace.width) / 2,
                y = (unitBaselineY - minutesUnitPlace.baseline()).roundToInt()
            )
        }
    }
}

/** One text run of the hero: a single line, never wrapped, whatever the number is. */
@Composable
private fun HeroRun(text: String, style: TextStyle, color: Color) {
    Text(
        text = text,
        style = style,
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip
    )
}

/** The run's measured baseline, or its bottom edge when the run reports none. */
private fun Placeable.baseline(): Int {
    val line = this[FirstBaseline]
    return if (line == AlignmentLine.Unspecified) height else line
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
