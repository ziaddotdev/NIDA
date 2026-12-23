package com.ziadev.nida.ui.adhan

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ziadev.nida.R
import com.ziadev.nida.download.AdhanSourceGroup
import com.ziadev.nida.download.AdhanSources
import com.ziadev.nida.download.SourceDownloadState
import com.ziadev.nida.prayer.ArabicFormat
import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.ui.NidaUiState
import com.ziadev.nida.ui.components.Hairline
import com.ziadev.nida.ui.components.NoticeStrip
import com.ziadev.nida.ui.components.NoticeTone
import com.ziadev.nida.ui.components.SectionHeader
import com.ziadev.nida.ui.theme.NidaTheme
import java.text.DecimalFormat

/**
 * Adhan audio source, cache state, download controls, preview playback, and alert timing (§6, §8).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdhanScreen(
    state: NidaUiState,
    onSelectSource: (sourceId: String, customUrl: String?) -> Unit,
    onDownloadNow: () -> Unit,
    onImportLocalAudio: (Uri, String) -> Unit,
    onTogglePreview: () -> Unit,
    onTogglePrayerEnabled: (Prayer, Boolean) -> Unit,
    onChangePreAdhanLead: (Int) -> Unit,
    onChangeSafetyMargin: (Int) -> Unit,
    onTogglePlayWhenSilent: (Boolean) -> Unit,
    onClearCache: () -> Unit = {},
    onTestAdhanNotification: () -> Unit = {},
    onStopActiveAdhan: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = state.settings
    val cache = state.cacheSnapshot
    val useArabicDigits = settings.useArabicNumerals
    var showSourceSheet by remember { mutableStateOf(false) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onTestAdhanNotification()
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val label = queryDisplayName(context, uri) ?: "ملف صوت"
            onImportLocalAudio(uri, label)
        }
    }

    val activeSourceTitle = when (settings.selectedSourceId) {
        AdhanSources.CUSTOM_URL_ID -> stringResource(R.string.adhan_custom_url_tag)
        AdhanSources.LOCAL_FILE_ID -> settings.localFileLabel.ifBlank { stringResource(R.string.adhan_local_file_tag) }
        else -> AdhanSources.findById(settings.selectedSourceId)?.titleAr ?: AdhanSources.BUILT_IN.first().titleAr
    }
    val activeSourceSubtitle = when (settings.selectedSourceId) {
        AdhanSources.CUSTOM_URL_ID -> settings.customSourceUrl
        AdhanSources.LOCAL_FILE_ID -> stringResource(R.string.adhan_local_file_tag)
        else -> AdhanSources.findById(settings.selectedSourceId)?.subtitleAr ?: ""
    }

    val statusText = when (cache.activeState) {
        SourceDownloadState.READY -> stringResource(R.string.adhan_status_ready)
        SourceDownloadState.DOWNLOADING -> stringResource(R.string.adhan_status_downloading)
        SourceDownloadState.MISSING -> stringResource(R.string.adhan_status_missing)
        SourceDownloadState.BROKEN_USING_CACHE -> stringResource(R.string.adhan_status_broken)
        SourceDownloadState.CHANGED_UPDATING -> stringResource(R.string.adhan_status_changed)
    }

    val totalSizeLabel = remember(cache.totalBytes) {
        formatBytesArabic(cache.totalBytes)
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
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.adhan_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (!state.isOnline) {
                NoticeStrip(
                    text = stringResource(R.string.state_offline),
                    tone = NoticeTone.INFO
                )
            }

            // Source card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.adhan_source_section),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = when (cache.activeState) {
                            SourceDownloadState.READY -> MaterialTheme.colorScheme.primary
                            SourceDownloadState.BROKEN_USING_CACHE -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Text(
                    text = activeSourceTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (activeSourceSubtitle.isNotBlank()) {
                    Text(
                        text = activeSourceSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (cache.activeState == SourceDownloadState.DOWNLOADING) {
                    LinearProgressIndicator(
                        progress = { cache.progressPercent / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "${ArabicFormat.formatNumber(cache.progressPercent, useArabicDigits)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                state.downloadFeedback?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (settings.selectedSourceId != AdhanSources.LOCAL_FILE_ID) {
                        Button(
                            onClick = onDownloadNow,
                            shape = MaterialTheme.shapes.medium,
                            enabled = cache.activeState != SourceDownloadState.DOWNLOADING,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("adhan_download_button")
                        ) {
                            Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.adhan_download_now))
                        }
                    }

                    OutlinedButton(
                        onClick = onTogglePreview,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("adhan_preview_button")
                    ) {
                        Icon(
                            imageVector = if (state.isPreviewPlaying) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (state.isPreviewPlaying) stringResource(R.string.adhan_stop_play)
                            else stringResource(R.string.adhan_test_play)
                        )
                    }
                }

                // Quick one-tap toggle between default Cairo (محمد رفعت) and Haram (توفيق خوج) per Update 01 §1.7 & §1.10
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stringResource(R.string.adhan_quick_switch_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = settings.selectedSourceId == AdhanSources.DEFAULT_ID,
                            onClick = { onSelectSource(AdhanSources.DEFAULT_ID, null) },
                            label = { Text(stringResource(R.string.adhan_quick_refaat)) },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.testTag("adhan_quick_refaat_chip")
                        )
                        FilterChip(
                            selected = settings.selectedSourceId == AdhanSources.HARAM_QUICK_ID,
                            onClick = { onSelectSource(AdhanSources.HARAM_QUICK_ID, null) },
                            label = { Text(stringResource(R.string.adhan_quick_haram)) },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.testTag("adhan_quick_haram_chip")
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (state.activeAdhanPrayer != null) {
                            onStopActiveAdhan()
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onTestAdhanNotification()
                        }
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("adhan_test_notification_button")
                ) {
                    Icon(
                        imageVector = if (state.activeAdhanPrayer != null) {
                            Icons.Outlined.Stop
                        } else {
                            Icons.Outlined.NotificationsActive
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (state.activeAdhanPrayer != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.activeAdhanPrayer != null) {
                            stringResource(R.string.notif_adhan_stop)
                        } else {
                            stringResource(R.string.adhan_test_notification)
                        },
                        color = if (state.activeAdhanPrayer != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }

                OutlinedButton(
                    onClick = { showSourceSheet = true },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("adhan_change_source_button")
                ) {
                    Text(stringResource(R.string.adhan_change_source))
                }

                if (cache.entries.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearCache,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("adhan_clear_cache_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.adhan_clear_cache),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.adhan_cache_note, totalSizeLabel),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            NoticeStrip(
                text = stringResource(R.string.adhan_fallback_note),
                tone = NoticeTone.INFO
            )

            // Per-prayer toggles
            Column(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(title = stringResource(R.string.adhan_per_prayer_section))
                Prayer.OBLIGATORY.forEach { prayer ->
                    val enabled = prayer in settings.enabledPrayers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable { onTogglePrayerEnabled(prayer, !enabled) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = prayer.arabicName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Switch(
                            checked = enabled,
                            onCheckedChange = { onTogglePrayerEnabled(prayer, it) }
                        )
                    }
                    Hairline()
                }
            }

            // Pre-adhan lead time
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = stringResource(R.string.adhan_lead_time_section))
                val leadOptions = listOf(0, 5, 10, 15, 20, 30, 45, 60)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    leadOptions.forEach { min ->
                        val label = if (min == 0) stringResource(R.string.settings_off)
                        else "${ArabicFormat.formatNumber(min, useArabicDigits)} د"
                        FilterChip(
                            selected = settings.preAdhanLeadMinutes == min,
                            onClick = { onChangePreAdhanLead(min) },
                            label = { Text(label) },
                            shape = MaterialTheme.shapes.medium
                        )
                    }
                }
            }

            // Safety margin (تقديم الأذان 0..5)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = stringResource(R.string.adhan_safety_margin_title))
                Text(
                    text = stringResource(R.string.adhan_safety_margin_sub),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (0..5).forEach { min ->
                        FilterChip(
                            selected = settings.safetyMarginMinutes == min,
                            onClick = { onChangeSafetyMargin(min) },
                            label = { Text("${ArabicFormat.formatNumber(min, useArabicDigits)} د") },
                            shape = MaterialTheme.shapes.medium
                        )
                    }
                }
            }

            // Play when silent
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                    .clickable { onTogglePlayWhenSilent(!settings.playWhenSilent) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.adhan_play_silent_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.adhan_play_silent_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.playWhenSilent,
                    onCheckedChange = onTogglePlayWhenSilent
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showSourceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSourceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            SourcePickerSheetContent(
                selectedSourceId = settings.selectedSourceId,
                currentCustomUrl = settings.customSourceUrl,
                onPickBuiltIn = { id ->
                    onSelectSource(id, null)
                    showSourceSheet = false
                },
                onSaveCustomUrl = { url ->
                    onSelectSource(AdhanSources.CUSTOM_URL_ID, url)
                    showSourceSheet = false
                },
                onPickLocalFile = {
                    showSourceSheet = false
                    filePickerLauncher.launch(arrayOf("audio/*"))
                }
            )
        }
    }
}

@Composable
private fun SourcePickerSheetContent(
    selectedSourceId: String,
    currentCustomUrl: String,
    onPickBuiltIn: (String) -> Unit,
    onSaveCustomUrl: (String) -> Unit,
    onPickLocalFile: () -> Unit
) {
    var customUrl by remember { mutableStateOf(currentCustomUrl) }
    var searchQuery by remember { mutableStateOf("") }
    val normalizedQuery = searchQuery.trim()

    val orderedGroups = remember {
        listOf(
            AdhanSourceGroup.ARCHIVE_EGYPT,
            AdhanSourceGroup.ARCHIVE_HARAM,
            AdhanSourceGroup.ARCHIVE_NABAWI,
            AdhanSourceGroup.ARCHIVE_RECITERS,
            AdhanSourceGroup.ALADHAN_CDN,
            AdhanSourceGroup.ISLAMCAN
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.adhan_change_source),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(stringResource(R.string.adhan_search_source)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("adhan_source_search_input")
        )

        if (normalizedQuery.isEmpty()) {
            OutlinedButton(
                onClick = onPickLocalFile,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("pick_local_audio_button")
            ) {
                Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.adhan_pick_file))
            }

            // Custom URL
            SectionHeader(title = stringResource(R.string.adhan_custom_url_tag))
            OutlinedTextField(
                value = customUrl,
                onValueChange = { customUrl = it },
                label = { Text(stringResource(R.string.adhan_custom_url_label)) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { if (customUrl.isNotBlank()) onSaveCustomUrl(customUrl.trim()) },
                enabled = customUrl.startsWith("https://") || customUrl.startsWith("http://"),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.adhan_custom_url_save))
            }
        }

        // Grouped verified built-in sources (§6.2 + Update 01 F–I)
        var anyResult = false
        orderedGroups.forEach { group ->
            val items = AdhanSources.BUILT_IN.filter { src ->
                src.group == group && (
                    normalizedQuery.isEmpty() ||
                        src.titleAr.contains(normalizedQuery, ignoreCase = true) ||
                        src.subtitleAr.contains(normalizedQuery, ignoreCase = true) ||
                        group.labelAr.contains(normalizedQuery, ignoreCase = true)
                    )
            }
            if (items.isNotEmpty()) {
                anyResult = true
                SectionHeader(title = group.labelAr)
                items.forEach { src ->
                    val selected = src.id == selectedSourceId
                    val sizeLabel = formatBytesArabic(src.approxSizeBytes)
                    val metaLine = buildString {
                        if (src.subtitleAr.isNotBlank()) {
                            append(src.subtitleAr)
                        }
                        if (src.durationLabel.isNotBlank() && !src.subtitleAr.contains(src.durationLabel)) {
                            if (isNotEmpty()) append(" · ")
                            append(src.durationLabel)
                        }
                        if (isNotEmpty()) append(" · ")
                        append(sizeLabel)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable { onPickBuiltIn(src.id) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected, onClick = { onPickBuiltIn(src.id) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = src.titleAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (src.isCaution) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = metaLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (src.isCaution) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Hairline()
                }
            }
        }
        if (!anyResult) {
            Text(
                text = stringResource(R.string.state_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 24.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun formatBytesArabic(bytes: Long): String {
    if (bytes < 1024L * 1024L) {
        val kb = (bytes / 1024.0).toInt().coerceAtLeast(if (bytes > 0) 1 else 0)
        return "$kb ك.ب"
    }
    return "${DecimalFormat("0.0").format(bytes / (1024.0 * 1024.0))} ميجا"
}

private fun queryDisplayName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
}

@Preview(showBackground = true)
@Composable
private fun AdhanPreview() {
    NidaTheme {
        AdhanScreen(
            state = NidaUiState(isLoading = false),
            onSelectSource = { _, _ -> },
            onDownloadNow = {},
            onImportLocalAudio = { _, _ -> },
            onTogglePreview = {},
            onTogglePrayerEnabled = { _, _ -> },
            onChangePreAdhanLead = {},
            onChangeSafetyMargin = {},
            onTogglePlayWhenSilent = {},
            onClearCache = {}
        )
    }
}
