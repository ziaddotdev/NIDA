package com.ziadev.nida.ui.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ziadev.nida.BuildConfig
import com.ziadev.nida.R
import com.ziadev.nida.prayer.ArabicFormat
import com.ziadev.nida.prayer.HighLatitudeOption
import com.ziadev.nida.prayer.MadhabOption
import com.ziadev.nida.prayer.NidaMethod
import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.ui.NidaUiState
import com.ziadev.nida.ui.components.Hairline
import com.ziadev.nida.ui.components.SectionHeader
import com.ziadev.nida.ui.theme.NidaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: NidaUiState,
    onOpenCityPicker: () -> Unit,
    onSelectMethod: (NidaMethod) -> Unit,
    onSetCustomAngles: (Double, Double) -> Unit,
    onSelectMadhab: (MadhabOption) -> Unit,
    onSelectHighLat: (HighLatitudeOption) -> Unit,
    onToggleElevationCorrection: (Boolean) -> Unit,
    onUpdateAdjustment: (Prayer, Int) -> Unit,
    onResetAdjustments: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onToggleArabicNumerals: (Boolean) -> Unit,
    onUseDeviceTz: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = state.settings
    val useArabicDigits = settings.useArabicNumerals

    var showMethodSheet by remember { mutableStateOf(false) }
    var showAdjustSheet by remember { mutableStateOf(false) }
    var showOemSheet by remember { mutableStateOf(false) }
    var showAdvanced by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Calculation & location
            Column {
                SectionHeader(title = stringResource(R.string.settings_section_calc))
                SettingsRow(
                    title = stringResource(R.string.settings_location),
                    value = "${settings.location.nameAr} (${ArabicFormat.toArabicDigits(settings.location.elevationMeters.toString())}م)",
                    onClick = onOpenCityPicker,
                    testTag = "settings_location_row"
                )
                Hairline()
                SettingsRow(
                    title = stringResource(R.string.settings_method),
                    value = settings.method.arabicName,
                    subtitle = ArabicFormat.toArabicDigits(settings.method.anglesLabel),
                    onClick = { showMethodSheet = true },
                    testTag = "settings_method_row"
                )
                Hairline()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.settings_madhab),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MadhabOption.entries.forEach { option ->
                            FilterChip(
                                selected = settings.madhab == option,
                                onClick = { onSelectMadhab(option) },
                                label = { Text(option.arabicName) },
                                shape = MaterialTheme.shapes.medium
                            )
                        }
                    }
                }
                Hairline()
                SettingsRow(
                    title = stringResource(R.string.settings_adjust),
                    value = if (settings.adjustments.isZero) ArabicFormat.toArabicDigits("0 د") else "معدّل",
                    subtitle = stringResource(R.string.settings_adjust_note),
                    onClick = { showAdjustSheet = true },
                    testTag = "settings_adjust_row"
                )
                Hairline()

                // Advanced disclosure
                SettingsRow(
                    title = stringResource(R.string.settings_advanced),
                    value = if (showAdvanced) "إخفاء" else "عرض",
                    onClick = { showAdvanced = !showAdvanced }
                )
                if (showAdvanced) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "تصحيح الارتفاع والانكسار",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Switch(
                                checked = settings.elevationCorrectionEnabled,
                                onCheckedChange = onToggleElevationCorrection
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.home_use_device_tz),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Switch(
                                checked = settings.useDeviceTimeZone,
                                onCheckedChange = onUseDeviceTz
                            )
                        }
                        Text(
                            text = stringResource(R.string.settings_high_lat_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.settings_high_lat_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HighLatitudeOption.entries.forEach { opt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelectHighLat(opt) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = settings.highLatitudeOption == opt,
                                    onClick = { onSelectHighLat(opt) }
                                )
                                Text(
                                    text = opt.arabicName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Background & permissions
            Column {
                SectionHeader(title = stringResource(R.string.settings_section_bg))
                SettingsRow(
                    title = stringResource(R.string.settings_exact_alarm),
                    value = if (state.permissions.exactAlarmGranted) stringResource(R.string.settings_state_on)
                    else stringResource(R.string.settings_state_missing),
                    valueIsAlert = !state.permissions.exactAlarmGranted,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }
                        }
                    }
                )
                Hairline()
                SettingsRow(
                    title = stringResource(R.string.settings_notifications),
                    value = if (state.permissions.notificationsGranted) stringResource(R.string.settings_state_on)
                    else stringResource(R.string.settings_state_off),
                    valueIsAlert = !state.permissions.notificationsGranted,
                    onClick = {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        runCatching { context.startActivity(intent) }
                    }
                )
                Hairline()
                SettingsRow(
                    title = stringResource(R.string.settings_battery),
                    value = if (state.permissions.batteryUnrestricted) stringResource(R.string.onboarding_perm_allowed)
                    else stringResource(R.string.settings_state_missing),
                    onClick = {
                        val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                            data = Uri.parse("package:${context.packageName}")
                        }
                        val fallback = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        runCatching { context.startActivity(direct) }
                            .onFailure { runCatching { context.startActivity(fallback) } }
                    }
                )
                Hairline()
                SettingsRow(
                    title = stringResource(R.string.settings_oem_help),
                    value = Build.MANUFACTURER.replaceFirstChar { it.uppercase() },
                    onClick = { showOemSheet = true },
                    testTag = "settings_oem_help_row"
                )
                Hairline()
            }

            // About, privacy, honest limits, licences
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(title = stringResource(R.string.settings_section_about))
                InfoBlock(
                    title = stringResource(R.string.settings_privacy_title),
                    body = stringResource(R.string.settings_privacy_body)
                )
                InfoBlock(
                    title = stringResource(R.string.settings_limits_title),
                    body = stringResource(R.string.settings_limits_body)
                )
                InfoBlock(
                    title = stringResource(R.string.settings_licences_title),
                    body = stringResource(R.string.settings_licences_body)
                )
                Text(
                    text = stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showMethodSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMethodSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            MethodPickerSheetContent(
                selectedMethod = settings.method,
                customFajr = settings.customFajrAngle,
                customIsha = settings.customIshaAngle,
                onSelectMethod = {
                    onSelectMethod(it)
                    if (it != NidaMethod.OTHER) showMethodSheet = false
                },
                onSaveCustomAngles = { f, i ->
                    onSetCustomAngles(f, i)
                    onSelectMethod(NidaMethod.OTHER)
                    showMethodSheet = false
                }
            )
        }
    }

    if (showAdjustSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAdjustSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_adjust),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onResetAdjustments,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.settings_reset))
                    }
                }
                Text(
                    text = stringResource(R.string.settings_adjust_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Hairline()
                Prayer.entries.forEach { prayer ->
                    val current = settings.adjustments.forPrayer(prayer)
                    val sign = if (current > 0) "+" else ""
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = prayer.arabicName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onUpdateAdjustment(prayer, current - 1) }
                            ) {
                                Icon(Icons.Outlined.Remove, contentDescription = "نقص دقيقة")
                            }
                            Text(
                                text = "$sign${ArabicFormat.formatNumber(current, useArabicDigits)} د",
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold,
                                color = if (current != 0) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { onUpdateAdjustment(prayer, current + 1) }
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = "زود دقيقة")
                            }
                        }
                    }
                    Hairline()
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showOemSheet) {
        val guidance = remember { oemGuidanceFor(Build.MANUFACTURER) }
        ModalBottomSheet(
            onDismissRequest = { showOemSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = guidance.titleAr,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = guidance.stepsAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(guidance.url)))
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.open_dontkillmyapp))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun MethodPickerSheetContent(
    selectedMethod: NidaMethod,
    customFajr: Double,
    customIsha: Double,
    onSelectMethod: (NidaMethod) -> Unit,
    onSaveCustomAngles: (Double, Double) -> Unit
) {
    var fajrText by remember { mutableStateOf(customFajr.toString()) }
    var ishaText by remember { mutableStateOf(customIsha.toString()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_method),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        NidaMethod.entries.forEach { method ->
            val selected = method == selectedMethod
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onSelectMethod(method) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = selected, onClick = { onSelectMethod(method) })
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = method.arabicName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${ArabicFormat.toArabicDigits(method.anglesLabel)} — ${method.regionNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (method.hasCautionNote) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Hairline()
        }

        if (selectedMethod == NidaMethod.OTHER) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fajrText,
                    onValueChange = { fajrText = it },
                    label = { Text(stringResource(R.string.settings_fajr_angle)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = ishaText,
                    onValueChange = { ishaText = it },
                    label = { Text(stringResource(R.string.settings_isha_angle)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    val f = fajrText.toDoubleOrNull() ?: return@Button
                    val i = ishaText.toDoubleOrNull() ?: return@Button
                    onSaveCustomAngles(f, i)
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.settings_save))
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SettingsRow(
    title: String,
    value: String,
    subtitle: String? = null,
    valueIsAlert: Boolean = false,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (valueIsAlert) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary
        )
        Icon(
            imageVector = Icons.Outlined.ChevronLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun InfoBlock(title: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class OemGuidance(val titleAr: String, val stepsAr: String, val url: String)

private fun oemGuidanceFor(manufacturer: String): OemGuidance {
    val m = manufacturer.lowercase()
    return when {
        m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> OemGuidance(
            titleAr = "خطوات Xiaomi / Redmi / POCO",
            stepsAr = "1. فعّل التشغيل التلقائي (Autostart) لتطبيق نداء.\n2. من إعدادات البطارية اختار «بدون قيود».\n3. اقفل التطبيق في شاشة التطبيقات المفتوحة لو احتجت.",
            url = "https://dontkillmyapp.com/xiaomi"
        )
        m.contains("samsung") -> OemGuidance(
            titleAr = "خطوات Samsung (One UI)",
            stepsAr = "1. افتح البطارية ← حدود استخدام الخلفية.\n2. شيل نداء من «التطبيقات النائمة» و«التطبيقات ذات النوم العميق».\n3. ضيف نداء في «التطبيقات التي لا تنام أبداً».",
            url = "https://dontkillmyapp.com/samsung"
        )
        m.contains("oppo") || m.contains("realme") || m.contains("oneplus") -> OemGuidance(
            titleAr = "خطوات Oppo / realme / OnePlus",
            stepsAr = "1. من مدير بدء التشغيل اسمح بتشغيل نداء تلقائياً.\n2. من إعدادات البطارية فعّل «السماح بالنشاط في الخلفية».",
            url = "https://dontkillmyapp.com/oneplus"
        )
        m.contains("huawei") || m.contains("honor") -> OemGuidance(
            titleAr = "خطوات Huawei / Honor",
            stepsAr = "1. افتح البطارية ← تشغيل التطبيقات.\n2. اختار نداء ← إدارة يدوياً.\n3. فعّل التلات خيارات (التشغيل التلقائي، الثانوي، العمل في الخلفية).",
            url = "https://dontkillmyapp.com/huawei"
        )
        m.contains("vivo") || m.contains("iqoo") -> OemGuidance(
            titleAr = "خطوات vivo / iQOO",
            stepsAr = "1. فعّل التشغيل التلقائي لتطبيق نداء.\n2. اسمح باستهلاك الطاقة العالي في الخلفية.",
            url = "https://dontkillmyapp.com/vivo"
        )
        else -> OemGuidance(
            titleAr = "مساعدة تشغيل الخلفية",
            stepsAr = "1. تأكد إن استثناء البطارية مفعّل لتطبيق نداء.\n2. تأكد إن إذن المنبّه الدقيق والتنبيهات مسموحين.\n3. راجع موقع dontkillmyapp لو جهازك بيقفل التطبيقات.",
            url = "https://dontkillmyapp.com"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsPreview() {
    NidaTheme {
        SettingsScreen(
            state = NidaUiState(isLoading = false),
            onOpenCityPicker = {},
            onSelectMethod = {},
            onSetCustomAngles = { _, _ -> },
            onSelectMadhab = {},
            onSelectHighLat = {},
            onToggleElevationCorrection = {},
            onUpdateAdjustment = { _, _ -> },
            onResetAdjustments = {},
            onToggleArabicNumerals = {},
            onUseDeviceTz = {}
        )
    }
}
