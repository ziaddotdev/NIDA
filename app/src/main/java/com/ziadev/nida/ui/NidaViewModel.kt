package com.ziadev.nida.ui

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import androidx.core.content.ContextCompat
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ziadev.nida.NidaApp
import com.ziadev.nida.audio.AdhanService
import com.ziadev.nida.data.NidaSettings
import com.ziadev.nida.download.AdhanCacheSnapshot
import com.ziadev.nida.download.AdhanDownloadWorker
import com.ziadev.nida.download.AdhanSources
import com.ziadev.nida.download.DownloadOutcome
import com.ziadev.nida.download.SourceDownloadState
import com.ziadev.nida.location.LocationReadResult
import com.ziadev.nida.location.TimeZoneResolver
import com.ziadev.nida.prayer.HighLatitudeOption
import com.ziadev.nida.prayer.MadhabOption
import com.ziadev.nida.prayer.NextPrayerStatus
import com.ziadev.nida.prayer.NidaDigits
import com.ziadev.nida.prayer.NidaMethod
import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.prayer.PrayerAdjustmentsConfig
import com.ziadev.nida.prayer.PrayerClock
import com.ziadev.nida.prayer.PrayerDay
import com.ziadev.nida.prayer.PrayerEngine
import com.ziadev.nida.prayer.PrayerLocation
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
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

enum class AppTab { HOME, TIMES, ADHAN, SETTINGS }

@Immutable
data class PermissionSnapshot(
    val exactAlarmGranted: Boolean = true,
    val notificationsGranted: Boolean = true,
    val batteryUnrestricted: Boolean = false,
    val fullScreenIntentAllowed: Boolean = false
)

@Immutable
data class NidaUiState(
    val isLoading: Boolean = true,
    val settings: NidaSettings = NidaSettings(),
    val yesterday: PrayerDay? = null,
    val today: PrayerDay? = null,
    val tomorrow: PrayerDay? = null,
    val nextPrayer: NextPrayerStatus? = null,
    val monthYear: YearMonth = YearMonth.now(),
    val monthDays: List<PrayerDay> = emptyList(),
    val permissions: PermissionSnapshot = PermissionSnapshot(),
    val isOnline: Boolean = true,
    val isTimesStale: Boolean = false,
    val timezoneMismatch: Pair<String, String>? = null, // deviceTz to cityTz
    val nowInstant: Instant = Instant.EPOCH,
    val isLocating: Boolean = false,
    val locationServicesDisabled: Boolean = false,
    val locationFeedback: String? = null,
    val downloadFeedback: String? = null,
    val cacheSnapshot: AdhanCacheSnapshot = AdhanCacheSnapshot(),
    val isPreviewPlaying: Boolean = false,
    val activeAdhanPrayer: String? = null,
    val errorMessage: String? = null
)

class NidaViewModel(
    application: Application,
    private val clock: Clock = (application as NidaApp).container.clock
) : AndroidViewModel(application) {

    private val app = application as NidaApp
    private val container = app.container

    private val _selectedMonth = MutableStateFlow(currentYearMonth())
    private val _permissions = MutableStateFlow(readPermissions(app))
    private val _manualRefreshTick = MutableStateFlow(0L)
    private val _isLocating = MutableStateFlow(false)
    private val _locationServicesDisabled = MutableStateFlow(false)
    private val _locationFeedback = MutableStateFlow<String?>(null)
    private val _downloadFeedback = MutableStateFlow<String?>(null)
    private val _isOnline = MutableStateFlow(checkOnline(app))
    private val _errorMessage = MutableStateFlow<String?>(null)

    /**
     * Memoises the calculated days so the per-minute state rebuild only moves the countdown
     * instead of recalculating the month and the three days around today (see [PrayerDayCache]).
     */
    private val prayerCache = PrayerDayCache()

    /**
     * Emits immediately on collection (so returning from background recalculates right away),
     * then lands 250 ms after each minute boundary while a RESUMED collector is active (Fix-05 §2).
     */
    private fun ticks(): Flow<Instant> = flow {
        while (true) {
            val at = Instant.now(clock)
            emit(at)
            delay(PrayerClock.millisUntilNextMinute(at))
        }
    }

    private val clockTickFlow: Flow<Instant> = combine(ticks(), _manualRefreshTick) { _, _ ->
        Instant.now(clock)
    }

    private val baseFlow = combine(
        container.settingsStore.settingsFlow,
        _selectedMonth,
        _permissions,
        clockTickFlow
    ) { settings, month, perms, now ->
        Quad(settings, month, perms, now)
    }

    private val locationStateFlow = combine(
        _isLocating,
        _locationServicesDisabled,
        _locationFeedback
    ) { locating, disabled, feedback ->
        Triple(locating, disabled, feedback)
    }

    private val statusFlow = combine(
        container.adhanCache.snapshot,
        container.adhanPlayer.isPlaying,
        AdhanService.activePrayerName,
        locationStateFlow,
        _downloadFeedback
    ) { cache, previewPlaying, activeAdhan, locState, dlFb ->
        StatusPack(cache, previewPlaying, activeAdhan, locState.first, locState.second, locState.third, dlFb)
    }

    val uiState: StateFlow<NidaUiState> = combine(
        baseFlow,
        statusFlow,
        _isOnline,
        _errorMessage
    ) { quad, status, online, err ->
        val (settings, month, perms, now) = quad
        val loc = settings.effectiveLocation()
        val zone = loc.zoneId()
        val config = settings.calculationConfig()

        // Only the next-prayer status depends on the tick: the days themselves are cached, so a
        // new minute reuses them instead of recalculating three days and the whole month.
        val todayDate = now.atZone(zone).toLocalDate()
        val yesterday = prayerCache.day(loc, config, todayDate.minusDays(1))
        val today = prayerCache.day(loc, config, todayDate)
        val tomorrow = prayerCache.day(loc, config, todayDate.plusDays(1))
        val next = PrayerEngine.nextObligatoryPrayer(now, yesterday, today, tomorrow)

        val monthDays = prayerCache.range(loc, config, month.atDay(1), month.lengthOfMonth())

        val deviceTz = ZoneId.systemDefault().id
        val cityTz = settings.location.timeZoneId
        val tzMismatch = if (deviceTz != cityTz) deviceTz to cityTz else null

        val stale = settings.lastComputedAtMs > 0L &&
            (now.toEpochMilli() - settings.lastComputedAtMs) > 24L * 3600L * 1000L

        NidaUiState(
            isLoading = false,
            settings = settings,
            yesterday = yesterday,
            today = today,
            tomorrow = tomorrow,
            nextPrayer = next,
            monthYear = month,
            monthDays = monthDays,
            permissions = perms,
            isOnline = online,
            isTimesStale = stale,
            timezoneMismatch = tzMismatch,
            nowInstant = now,
            isLocating = status.isLocating,
            locationServicesDisabled = status.locationServicesDisabled,
            locationFeedback = status.locFeedback,
            downloadFeedback = status.dlFeedback,
            cacheSnapshot = status.cache,
            isPreviewPlaying = status.previewPlaying,
            activeAdhanPrayer = status.activeAdhan,
            errorMessage = err
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            // Zero stop timeout so returning from a short background trip restarts upstream immediately.
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0),
            initialValue = NidaUiState()
        )

    init {
        refreshSystemStateAndSchedule()
    }

    private fun currentYearMonth(): YearMonth =
        YearMonth.from(Instant.now(clock).atZone(ZoneId.systemDefault()))

    fun refreshSystemStateAndSchedule() {
        _permissions.value = readPermissions(app)
        _isOnline.value = checkOnline(app)
        _manualRefreshTick.value += 1L
        viewModelScope.launch {
            runCatching {
                val settings = container.settingsStore.current()
                container.alarmScheduler.updateMissedPrayerNotice(settings)
                container.alarmScheduler.recomputeAndSchedule()
                com.ziadev.nida.schedule.RescheduleWorker.scheduleDaily(app)
                com.ziadev.nida.download.AdhanDownloadWorker.scheduleDailyRefresh(app)
            }.onFailure {
                _errorMessage.value = "مش قادرين نحدّث جدول المنبّهات دلوقتي."
            }
        }
    }

    fun refreshPermissionsOnly() {
        _permissions.value = readPermissions(app)
        _isOnline.value = checkOnline(app)
    }

    fun dismissMissedPrayer() {
        viewModelScope.launch { container.settingsStore.setMissedPrayer(null, null) }
    }

    fun markWordmarkRevealShown() {
        viewModelScope.launch { container.settingsStore.markWordmarkRevealShown() }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            container.settingsStore.completeOnboarding()
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun selectCity(location: PrayerLocation) {
        viewModelScope.launch {
            container.settingsStore.setLocation(location)
            container.settingsStore.setUseDeviceTimeZone(false)
            _locationServicesDisabled.value = false
            _selectedMonth.value = YearMonth.from(Instant.now(clock).atZone(location.zoneId()))
            _manualRefreshTick.value += 1L
            container.alarmScheduler.recomputeAndSchedule(Instant.now(clock))
        }
    }

    fun readGpsLocation(onSuccess: () -> Unit = {}) {
        if (_isLocating.value) return
        viewModelScope.launch {
            _isLocating.value = true
            _locationServicesDisabled.value = false
            _locationFeedback.value = null
            when (val result = container.locationProvider.readCurrentLocation()) {
                is LocationReadResult.Success -> {
                    val accText = result.accuracyMeters?.let { " · دقة ${NidaDigits.of(it.toInt().coerceAtLeast(1))} م" }.orEmpty()
                    val cacheNote = if (result.isFromCache) " (آخر موقع محفوظ)" else ""
                    val offsetText = TimeZoneResolver.formatOffsetAr(result.location.timeZoneId, Instant.now(clock))
                    container.settingsStore.setLocation(result.location)
                    container.settingsStore.setUseDeviceTimeZone(false)
                    _selectedMonth.value = YearMonth.from(Instant.now(clock).atZone(result.location.zoneId()))
                    _manualRefreshTick.value += 1L
                    _locationFeedback.value = "تم تحديد موقعك: ${result.location.nameAr}$cacheNote$accText ($offsetText)"
                    container.alarmScheduler.recomputeAndSchedule(Instant.now(clock))
                    onSuccess()
                }
                LocationReadResult.PermissionDenied -> {
                    _locationFeedback.value = "اسمح بصلاحية الموقع عشان نجيب موقعك بدقة، أو اختار مدينتك من القايمة."
                }
                LocationReadResult.LocationServicesDisabled -> {
                    _locationServicesDisabled.value = true
                    _locationFeedback.value = "خدمة الموقع (GPS) مقفولة على الجهاز. فعّلها وحاول تاني."
                }
                LocationReadResult.Unavailable -> {
                    _locationFeedback.value = "مش قادرين نجيب إشارة موقع دقيقة دلوقتي. جرّب في مكان مفتوح أو اختار مدينتك من القايمة."
                }
            }
            _isLocating.value = false
        }
    }

    fun setLocationFeedback(message: String?) {
        _locationFeedback.value = message
    }

    fun setUseDeviceTimeZone(useDevice: Boolean) {
        viewModelScope.launch {
            container.settingsStore.setUseDeviceTimeZone(useDevice)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setElevationMeters(meters: Int) {
        viewModelScope.launch {
            val current = container.settingsStore.current().location
            container.settingsStore.setLocation(current.copy(elevationMeters = meters.coerceIn(0, 6000)))
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setElevationCorrectionEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.settingsStore.setElevationCorrectionEnabled(enabled)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setMethod(method: NidaMethod) {
        viewModelScope.launch {
            container.settingsStore.setMethod(method)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setCustomAngles(fajr: Double, isha: Double) {
        viewModelScope.launch {
            container.settingsStore.setCustomAngles(fajr, isha)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setMadhab(madhab: MadhabOption) {
        viewModelScope.launch {
            container.settingsStore.setMadhab(madhab)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setHighLatitudeOption(opt: HighLatitudeOption) {
        viewModelScope.launch {
            container.settingsStore.setHighLatitudeOption(opt)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun updateAdjustment(prayer: Prayer, minutes: Int) {
        viewModelScope.launch {
            val current = container.settingsStore.current().adjustments
            container.settingsStore.setAdjustments(current.withPrayer(prayer, minutes))
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun resetAdjustments() {
        viewModelScope.launch {
            container.settingsStore.setAdjustments(PrayerAdjustmentsConfig())
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setAdhanMasterEnabled(enabled: Boolean) {
        viewModelScope.launch {
            container.settingsStore.setAdhanMasterEnabled(enabled)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setPrayerEnabled(prayer: Prayer, enabled: Boolean) {
        viewModelScope.launch {
            container.settingsStore.setPrayerEnabled(prayer, enabled)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setPreAdhanLeadMinutes(minutes: Int) {
        viewModelScope.launch {
            container.settingsStore.setPreAdhanLeadMinutes(minutes)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setSafetyMarginMinutes(minutes: Int) {
        viewModelScope.launch {
            container.settingsStore.setSafetyMarginMinutes(minutes)
            container.alarmScheduler.recomputeAndSchedule()
        }
    }

    fun setPlayWhenSilent(enabled: Boolean) {
        viewModelScope.launch {
            container.settingsStore.setPlayWhenSilent(enabled)
        }
    }

    fun setUseArabicNumerals(enabled: Boolean) {
        viewModelScope.launch {
            container.settingsStore.setUseArabicNumerals(enabled)
        }
    }

    fun markNotificationPermissionAsked() {
        viewModelScope.launch {
            container.settingsStore.markNotificationPermissionAsked()
        }
    }

    fun changeMonth(delta: Long) {
        _selectedMonth.value = _selectedMonth.value.plusMonths(delta)
    }

    fun resetMonthToCurrent() {
        _selectedMonth.value = currentYearMonth()
    }

    fun selectAdhanSource(sourceId: String, customUrl: String? = null) {
        viewModelScope.launch {
            container.settingsStore.setSelectedSource(sourceId, customUrl = customUrl)
            val targetUrl = when (sourceId) {
                AdhanSources.CUSTOM_URL_ID -> customUrl ?: container.settingsStore.current().customSourceUrl
                AdhanSources.LOCAL_FILE_ID -> null
                else -> AdhanSources.findById(sourceId)?.url
            }
            if (!targetUrl.isNullOrBlank()) {
                val cached = container.adhanCache.findEntryForUrl(targetUrl)
                if (cached != null) {
                    container.adhanCache.updateState(SourceDownloadState.READY, 100)
                } else {
                    container.adhanCache.updateState(SourceDownloadState.MISSING, 0)
                }
            }
            _downloadFeedback.value = null
        }
    }

    fun downloadSelectedSourceNow() {
        viewModelScope.launch {
            val settings = container.settingsStore.current()
            val url = when (settings.selectedSourceId) {
                AdhanSources.CUSTOM_URL_ID -> settings.customSourceUrl.takeIf { it.isNotBlank() }
                AdhanSources.LOCAL_FILE_ID -> return@launch
                else -> AdhanSources.findById(settings.selectedSourceId)?.url
            }
            if (url.isNullOrBlank()) {
                _downloadFeedback.value = "اكتب رابط صوت صالح الأول."
                return@launch
            }
            _downloadFeedback.value = null
            when (val outcome = container.adhanDownloader.downloadAndVerify(url)) {
                is DownloadOutcome.Verified -> {
                    _downloadFeedback.value = if (outcome.contentChanged) {
                        "اتنزّل الملف الجديد واتحفظ (محتوى المصدر اتغيّر)."
                    } else {
                        "اتحمّل الملف واتحفظ بنجاح."
                    }
                }
                is DownloadOutcome.Failed -> {
                    _downloadFeedback.value = outcome.reasonAr
                    // Queue background retry via WorkManager as well (§6.3)
                    AdhanDownloadWorker.enqueueNow(app, url)
                }
            }
        }
    }

    fun importLocalAudio(uri: Uri, displayLabel: String) {
        viewModelScope.launch {
            container.adhanCache.importLocalAudio(uri)
                .onSuccess {
                    container.settingsStore.setSelectedSource(
                        AdhanSources.LOCAL_FILE_ID,
                        localLabel = displayLabel
                    )
                    _downloadFeedback.value = "اتحفظ ملفك على الجهاز ومش محتاج إنترنت."
                }
                .onFailure { err ->
                    _downloadFeedback.value = err.message ?: "مش قادرين نستورد الملف."
                }
        }
    }

    fun clearAdhanCache() {
        container.adhanPlayer.stop()
        container.adhanCache.clearAll()
        _downloadFeedback.value = "اتمسح الملف المحفوظ. نغمة التنبيه الاحتياطية هتشتغل في الميعاد لحد ما تنزّل غيره."
    }

    fun togglePreviewPlayback() {
        if (container.adhanPlayer.isPlaying.value) {
            container.adhanPlayer.stop()
            return
        }
        viewModelScope.launch {
            val settings = container.settingsStore.current()
            val preferredUrl = when (settings.selectedSourceId) {
                AdhanSources.CUSTOM_URL_ID -> settings.customSourceUrl.takeIf { it.isNotBlank() }
                AdhanSources.LOCAL_FILE_ID -> container.adhanCache.snapshot.value.entries
                    .firstOrNull { it.isLocalImport }?.urlOrUri
                else -> AdhanSources.findById(settings.selectedSourceId)?.url
            }
            val file = container.adhanCache.resolvePlayableFile(preferredUrl)
            val label = if (file != null) {
                AdhanSources.findById(settings.selectedSourceId)?.titleAr
                    ?: settings.localFileLabel.ifBlank { "الأذان المحفوظ" }
            } else {
                "نغمة تنبيه احتياطية (4 ثواني)"
            }
            container.adhanPlayer.playPreview(file, label)
        }
    }

    fun testAdhanNotification() {
        val state = uiState.value
        val next = state.nextPrayer
        val zone = state.settings.effectiveLocation().zoneId()
        val prayerName = next?.nextPrayer?.arabicName ?: "الصلاة"
        val prayerTime = next?.let { PrayerClock.format(it.nextDisplayInstant, zone) }.orEmpty()
        runCatching {
            AdhanService.startPlay(app, prayerName, prayerTime)
        }.onFailure {
            _downloadFeedback.value = "مش قادرين نشغّل إشعار الأذان دلوقتي. تأكد من إذن التنبيهات."
        }
    }

    fun stopActiveAdhanService() {
        AdhanService.stop(app)
    }

    override fun onCleared() {
        container.adhanPlayer.stop()
        super.onCleared()
    }

    private data class Quad(
        val settings: NidaSettings,
        val month: YearMonth,
        val permissions: PermissionSnapshot,
        val now: Instant
    )

    private data class StatusPack(
        val cache: AdhanCacheSnapshot,
        val previewPlaying: Boolean,
        val activeAdhan: String?,
        val isLocating: Boolean,
        val locationServicesDisabled: Boolean,
        val locFeedback: String?,
        val dlFeedback: String?
    )

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val clock = (application as NidaApp).container.clock
                    return NidaViewModel(application, clock) as T
                }
            }

        fun readPermissions(context: Context): PermissionSnapshot {
            val am = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
            val exact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                am.canScheduleExactAlarms()
            } else true

            val notif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true

            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            val batteryOk = pm.isIgnoringBatteryOptimizations(context.packageName)

            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val fullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                nm.canUseFullScreenIntent()
            } else true

            return PermissionSnapshot(
                exactAlarmGranted = exact,
                notificationsGranted = notif,
                batteryUnrestricted = batteryOk,
                fullScreenIntentAllowed = fullScreen
            )
        }

        fun checkOnline(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }
    }
}
