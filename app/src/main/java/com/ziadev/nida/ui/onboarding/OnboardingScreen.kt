package com.ziadev.nida.ui.onboarding

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ziadev.nida.R
import com.ziadev.nida.data.CityTable
import com.ziadev.nida.prayer.NidaMethod
import com.ziadev.nida.prayer.PrayerLocation
import com.ziadev.nida.ui.NidaUiState
import com.ziadev.nida.ui.components.Hairline
import com.ziadev.nida.ui.components.NidaWordmark
import com.ziadev.nida.ui.components.NoticeStrip
import com.ziadev.nida.ui.components.NoticeTone
import com.ziadev.nida.ui.theme.NidaTheme

/**
 * Exactly 3 functional onboarding steps (§8):
 * 1) Location (GPS or manual city)
 * 2) Calculation method (default Egyptian with angles visible)
 * 3) Notifications + Exact Alarm + Battery exemption
 * No welcome slide, no feature tour.
 */
@Composable
fun OnboardingScreen(
    state: NidaUiState,
    onSelectCity: (PrayerLocation) -> Unit,
    onRequestGpsLocation: () -> Unit,
    onLocationFeedback: (String?) -> Unit,
    onSelectMethod: (NidaMethod) -> Unit,
    onNotificationAsked: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onComplete: () -> Unit
) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    val context = LocalContext.current

    BackHandler(enabled = step > 1) { step -= 1 }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) {
            onRequestGpsLocation()
        } else {
            onLocationFeedback(context.getString(R.string.onboarding_location_denied))
        }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onNotificationAsked()
        onRefreshPermissions()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NidaWordmark()
                Text(
                    text = stringResource(R.string.onboarding_step_label, step),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Hairline()
            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = Modifier.weight(1f)) {
                when (step) {
                    1 -> LocationStep(
                        selectedCity = state.settings.location,
                        isLocating = state.isLocating,
                        locationServicesDisabled = state.locationServicesDisabled,
                        feedback = state.locationFeedback,
                        onSelectCity = onSelectCity,
                        onUseGps = {
                            locationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        onOpenLocationSettings = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                            }
                        }
                    )

                    2 -> MethodStep(
                        selectedMethod = state.settings.method,
                        onSelectMethod = onSelectMethod
                    )

                    else -> PermissionStep(
                        exactGranted = state.permissions.exactAlarmGranted,
                        notifGranted = state.permissions.notificationsGranted,
                        batteryUnrestricted = state.permissions.batteryUnrestricted,
                        onRequestNotifications = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onOpenExactAlarmSettings = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        },
                        onRequestBatteryExemption = {
                            val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                data = Uri.parse("package:${context.packageName}")
                            }
                            val fallback = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                            runCatching { context.startActivity(direct) }
                                .onFailure { runCatching { context.startActivity(fallback) } }
                        }
                    )
                }
            }

            Hairline()
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step -= 1 },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_back_button")
                    ) {
                        Text(stringResource(R.string.onboarding_back))
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        if (step < 3) step += 1 else onComplete()
                    },
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(if (step < 3) "onboarding_next_button" else "onboarding_finish_button")
                ) {
                    Text(
                        text = if (step < 3) stringResource(R.string.onboarding_next)
                        else stringResource(R.string.onboarding_finish)
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationStep(
    selectedCity: PrayerLocation,
    isLocating: Boolean,
    locationServicesDisabled: Boolean,
    feedback: String?,
    onSelectCity: (PrayerLocation) -> Unit,
    onUseGps: () -> Unit,
    onOpenLocationSettings: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val cities = remember(query) { CityTable.search(query) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.onboarding_location_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_location_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onUseGps,
            enabled = !isLocating,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("onboarding_gps_button")
        ) {
            if (isLocating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("جاري تحديد موقعك...")
            } else {
                Icon(
                    imageVector = Icons.Outlined.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(stringResource(R.string.onboarding_use_gps))
            }
        }

        if (feedback != null) {
            Spacer(modifier = Modifier.height(12.dp))
            NoticeStrip(
                text = feedback,
                tone = if (locationServicesDisabled) NoticeTone.ALERT else NoticeTone.INFO,
                actionLabel = if (locationServicesDisabled) "تفعيل الموقع" else null,
                onAction = if (locationServicesDisabled) onOpenLocationSettings else null
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.settings_search_city)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_city_search")
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(cities, key = { it.id }) { city ->
                val selected = city.id == selectedCity.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { onSelectCity(city) }
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.background
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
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
                            text = "${city.countryAr} · ${city.timeZoneId}",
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
}

@Composable
private fun MethodStep(
    selectedMethod: NidaMethod,
    onSelectMethod: (NidaMethod) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.onboarding_method_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.onboarding_method_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(NidaMethod.entries.filter { it != NidaMethod.OTHER }) { method ->
                val selected = method == selectedMethod
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable { onSelectMethod(method) }
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.background
                        )
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected,
                        onClick = { onSelectMethod(method) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = method.arabicName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${method.anglesLabel} — ${method.regionNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (method.hasCautionNote) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Hairline()
            }
        }
    }
}

@Composable
private fun PermissionStep(
    exactGranted: Boolean,
    notifGranted: Boolean,
    batteryUnrestricted: Boolean,
    onRequestNotifications: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onRequestBatteryExemption: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.onboarding_perm_title),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))

        PermissionRow(
            title = stringResource(R.string.settings_notifications),
            subtitle = stringResource(R.string.onboarding_perm_notifications_body),
            granted = notifGranted,
            actionLabel = stringResource(R.string.onboarding_perm_allow),
            onAction = onRequestNotifications
        )

        PermissionRow(
            title = stringResource(R.string.settings_exact_alarm),
            subtitle = stringResource(R.string.onboarding_perm_exact_body),
            granted = exactGranted,
            actionLabel = stringResource(R.string.onboarding_perm_open_settings),
            onAction = onOpenExactAlarmSettings
        )

        PermissionRow(
            title = stringResource(R.string.settings_battery),
            subtitle = stringResource(R.string.onboarding_perm_battery_body),
            granted = batteryUnrestricted,
            actionLabel = stringResource(R.string.onboarding_perm_allow),
            onAction = onRequestBatteryExemption
        )
    }
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (granted) {
            Text(
                text = stringResource(R.string.onboarding_perm_allowed),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            TextButton(
                onClick = onAction,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingPreview() {
    NidaTheme {
        OnboardingScreen(
            state = NidaUiState(),
            onSelectCity = {},
            onRequestGpsLocation = {},
            onLocationFeedback = {},
            onSelectMethod = {},
            onNotificationAsked = {},
            onRefreshPermissions = {},
            onComplete = {}
        )
    }
}
