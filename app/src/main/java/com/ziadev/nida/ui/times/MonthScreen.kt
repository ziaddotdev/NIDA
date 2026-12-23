package com.ziadev.nida.ui.times

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ziadev.nida.R
import com.ziadev.nida.data.CityTable
import com.ziadev.nida.prayer.ArabicFormat
import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.prayer.PrayerDay
import com.ziadev.nida.prayer.PrayerEngine
import com.ziadev.nida.ui.NidaUiState
import com.ziadev.nida.ui.components.Hairline
import com.ziadev.nida.ui.components.SectionHeader
import com.ziadev.nida.ui.theme.NidaTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Full month timetable almanac screen (§8). Today is highlighted and auto-scrolled into view.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthScreen(
    state: NidaUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val useArabicDigits = state.settings.useArabicNumerals
    val today = state.today?.date
    var selectedDay by remember { mutableStateOf<PrayerDay?>(null) }
    val listState = rememberLazyListState()

    // Read outside the item lambda: a value captured there that changes identity on every emission
    // (the whole state object did) stops every row from skipping, which is what made a minute tick
    // reformat the whole visible month.
    val todayGlyph = state.nextPrayer?.glyphState ?: com.ziadev.nida.prayer.DayGlyphState.BETWEEN_PRAYERS
    val city = remember(state.settings.location, state.settings.useDeviceTimeZone) {
        state.settings.effectiveLocation()
    }
    val rowHairline = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)

    val monthLabel = remember(state.monthYear) {
        val fmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("ar-EG-u-nu-latn"))
        ArabicFormat.toArabicDigits(fmt.format(state.monthYear.atDay(1)))
    }

    LaunchedEffect(state.monthYear) {
        val todayIndex = state.monthDays.indexOfFirst { it.date == today }
        if (todayIndex > 2) {
            listState.scrollToItem((todayIndex - 2).coerceAtLeast(0))
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.times_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = city.nameAr,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Month switcher bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrevMonth,
                    modifier = Modifier.testTag("month_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.times_prev_month)
                    )
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onResetMonth)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onNextMonth,
                    modifier = Modifier.testTag("month_next_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.times_next_month)
                    )
                }
            }

            if (state.settings.elevationCorrectionEnabled && city.elevationMeters > 0) {
                Text(
                    text = stringResource(
                        R.string.times_elevation_note,
                        city.elevationMeters
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Hairline()
            // Column headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TableHeaderCell(stringResource(R.string.times_col_day), Modifier.weight(0.9f))
                TableHeaderCell(Prayer.FAJR.arabicName, Modifier.weight(1f))
                TableHeaderCell(Prayer.DHUHR.arabicName, Modifier.weight(1f))
                TableHeaderCell(Prayer.ASR.arabicName, Modifier.weight(1f))
                TableHeaderCell(Prayer.MAGHRIB.arabicName, Modifier.weight(1f))
                TableHeaderCell(Prayer.ISHA.arabicName, Modifier.weight(1f))
            }
            Hairline()

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f)
            ) {
                items(state.monthDays, key = { it.date }) { day ->
                    val isToday = day.date == today
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { selectedDay = day }
                            .background(
                                if (isToday) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.background
                            )
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val dayNum = ArabicFormat.formatNumber(day.date.dayOfMonth, useArabicDigits)
                        Row(
                            modifier = Modifier.weight(0.9f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isToday) {
                                com.ziadev.nida.ui.home.StateGlyph(
                                    state = todayGlyph,
                                    size = 12.dp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = dayNum,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                color = if (isToday) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                        TableTimeCell(day, Prayer.FAJR, isToday, useArabicDigits, Modifier.weight(1f))
                        TableTimeCell(day, Prayer.DHUHR, isToday, useArabicDigits, Modifier.weight(1f))
                        TableTimeCell(day, Prayer.ASR, isToday, useArabicDigits, Modifier.weight(1f))
                        TableTimeCell(day, Prayer.MAGHRIB, isToday, useArabicDigits, Modifier.weight(1f))
                        TableTimeCell(day, Prayer.ISHA, isToday, useArabicDigits, Modifier.weight(1f))
                    }
                    Hairline(color = rowHairline)
                }
            }
        }
    }

    selectedDay?.let { day ->
        ModalBottomSheet(
            onDismissRequest = { selectedDay = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            val fmt = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.forLanguageTag("ar-EG-u-nu-latn"))
            val dayLabel = ArabicFormat.toArabicDigits(fmt.format(day.date))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                SectionHeader(title = dayLabel)
                Prayer.entries.forEach { prayer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = prayer.arabicName,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (prayer.isObligatory) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = ArabicFormat.formatTime(day.displayInstant(prayer), day.zoneId, useArabicDigits),
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.SemiBold,
                            color = if (prayer.isObligatory) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Hairline()
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, modifier: Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Composable
private fun TableTimeCell(
    day: PrayerDay,
    prayer: Prayer,
    isToday: Boolean,
    useArabicDigits: Boolean,
    modifier: Modifier
) {
    Text(
        text = ArabicFormat.formatTime(day.displayInstant(prayer), day.zoneId, useArabicDigits),
        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
        fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
        color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
private fun MonthPreview() {
    val cairo = CityTable.DEFAULT_CITY
    val ym = YearMonth.of(2026, 12)
    val days = PrayerEngine.calculateRange(cairo, ym.atDay(1), ym.lengthOfMonth())
    NidaTheme {
        MonthScreen(
            state = NidaUiState(
                isLoading = false,
                today = days.getOrNull(22),
                monthYear = ym,
                monthDays = days
            ),
            onPrevMonth = {},
            onNextMonth = {},
            onResetMonth = {}
        )
    }
}
