package com.ziadev.nida.ui.settings

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ziadev.nida.R
import com.ziadev.nida.data.CityTable
import com.ziadev.nida.location.TimeZoneResolver
import com.ziadev.nida.prayer.NidaDigits
import com.ziadev.nida.prayer.PrayerLocation
import com.ziadev.nida.ui.components.Hairline
import com.ziadev.nida.ui.components.NoticeStrip
import com.ziadev.nida.ui.components.NoticeTone
import com.ziadev.nida.ui.components.SectionHeader
import java.util.Locale

private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

/** Converts Arabic-Indic digits and decimal comma to standard Double parsing format. */
private fun parseCoordinate(raw: String): Double? {
    val normalized = buildString(raw.length) {
        for (ch in raw.trim()) {
            val idx = ARABIC_DIGITS.indexOf(ch)
            when {
                idx >= 0 -> append(('0' + idx))
                ch == '٫' || ch == ',' -> append('.')
                else -> append(ch)
            }
        }
    }
    return normalized.toDoubleOrNull()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerSheet(
    currentLocation: PrayerLocation,
    isLocating: Boolean,
    locationServicesDisabled: Boolean,
    locationFeedback: String?,
    onSelectCity: (PrayerLocation) -> Unit,
    onRequestGps: (onSuccess: () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var showCustomCoords by remember { mutableStateOf(false) }
    var latText by remember { mutableStateOf(currentLocation.latitude.toString()) }
    var lonText by remember { mutableStateOf(currentLocation.longitude.toString()) }
    var elevText by remember { mutableStateOf(currentLocation.elevationMeters.toString()) }

    val cities = remember(query) { CityTable.search(query) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        ) {
            onRequestGps(onDismiss)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_location),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        locationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    enabled = !isLocating,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("city_picker_gps_button")
                ) {
                    if (isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("جاري تحديد موقعك...", maxLines = 1)
                    } else {
                        Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.onboarding_use_gps), maxLines = 1)
                    }
                }

                OutlinedButton(
                    onClick = { showCustomCoords = !showCustomCoords },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.settings_custom_coords))
                }
            }

            if (locationFeedback != null) {
                NoticeStrip(
                    text = locationFeedback,
                    tone = if (locationServicesDisabled) NoticeTone.ALERT else NoticeTone.INFO,
                    actionLabel = if (locationServicesDisabled) "تفعيل الموقع" else null,
                    onAction = if (locationServicesDisabled) {
                        {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                            }
                        }
                    } else null
                )
            }

            if (showCustomCoords) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = stringResource(R.string.settings_custom_coords))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = latText,
                            onValueChange = { latText = it },
                            label = { Text(stringResource(R.string.settings_lat_label)) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lonText,
                            onValueChange = { lonText = it },
                            label = { Text(stringResource(R.string.settings_lon_label)) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = elevText,
                        onValueChange = { elevText = it },
                        label = { Text(stringResource(R.string.settings_elev_label)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val lat = parseCoordinate(latText)?.coerceIn(-65.0, 65.0) ?: return@Button
                            val lon = parseCoordinate(lonText)?.coerceIn(-180.0, 180.0) ?: return@Button
                            val elev = parseCoordinate(elevText)?.toInt()?.coerceIn(0, 6000) ?: 0
                            val resolvedZone = TimeZoneResolver.resolve(lat, lon)
                            val nearest = CityTable.nearestCity(lat, lon)
                            onSelectCity(
                                PrayerLocation(
                                    id = String.format(Locale.ROOT, "custom_%.4f_%.4f", lat, lon),
                                    nameAr = nearest?.nameAr ?: "موقع مخصص",
                                    countryAr = nearest?.countryAr
                                        ?: "${String.format(Locale.ROOT, "%.2f", lat)}°, ${String.format(Locale.ROOT, "%.2f", lon)}°",
                                    latitude = lat,
                                    longitude = lon,
                                    elevationMeters = elev,
                                    timeZoneId = resolvedZone,
                                    isCustom = true
                                )
                            )
                            onDismiss()
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.settings_save))
                    }
                }
            } else {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.settings_search_city)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("city_picker_search")
                )

                LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                    items(cities, key = { it.id }) { city ->
                        val selected = city.id == currentLocation.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clickable {
                                    onSelectCity(city)
                                    onDismiss()
                                }
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.background
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = city.nameAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${city.countryAr} · ${NidaDigits.of(city.elevationMeters)}م · ${city.timeZoneId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "مختارة",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Hairline()
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
