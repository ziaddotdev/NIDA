package com.ziadev.nida.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ziadev.nida.prayer.CalculationConfig
import com.ziadev.nida.prayer.HighLatitudeOption
import com.ziadev.nida.prayer.MadhabOption
import com.ziadev.nida.prayer.NidaMethod
import com.ziadev.nida.prayer.Prayer
import com.ziadev.nida.prayer.PrayerAdjustmentsConfig
import com.ziadev.nida.prayer.PrayerLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.ZoneId

private val Context.nidaDataStore: DataStore<Preferences> by preferencesDataStore(name = "nida_settings")

@Immutable
data class NidaSettings(
    val onboardingCompleted: Boolean = false,
    val location: PrayerLocation = CityTable.DEFAULT_CITY,
    val useDeviceTimeZone: Boolean = false,
    val method: NidaMethod = NidaMethod.EGYPTIAN,
    val madhab: MadhabOption = MadhabOption.SHAFI,
    val highLatitudeOption: HighLatitudeOption = HighLatitudeOption.AUTO,
    val customFajrAngle: Double = 19.5,
    val customIshaAngle: Double = 17.5,
    val elevationCorrectionEnabled: Boolean = true,
    val adjustments: PrayerAdjustmentsConfig = PrayerAdjustmentsConfig(),
    val adhanMasterEnabled: Boolean = true,
    val enabledPrayers: Set<Prayer> = Prayer.OBLIGATORY.toSet(),
    val preAdhanLeadMinutes: Int = 15, // 0 = off, else 5..60
    val safetyMarginMinutes: Int = 0, // تقديم الأذان: 0..5
    val playWhenSilent: Boolean = true,
    val useArabicNumerals: Boolean = true,
    val selectedSourceId: String = "archive_refaat_cairo",
    val customSourceUrl: String = "",
    val localFileLabel: String = "",
    val notificationPermissionAsked: Boolean = false,
    val lastComputedAtMs: Long = 0L,
    val lastMissedPrayerName: String? = null,
    val lastMissedPrayerTime: String? = null,
    val wordmarkRevealShown: Boolean = false
) {
    fun effectiveLocation(): PrayerLocation {
        return if (useDeviceTimeZone) {
            location.copy(timeZoneId = ZoneId.systemDefault().id)
        } else {
            location
        }
    }

    fun calculationConfig(): CalculationConfig = CalculationConfig(
        method = method,
        madhab = madhab,
        highLatitudeOption = highLatitudeOption,
        customFajrAngle = customFajrAngle,
        customIshaAngle = customIshaAngle,
        elevationCorrectionEnabled = elevationCorrectionEnabled,
        adjustments = adjustments
    )
}

class SettingsStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LOC_ID = stringPreferencesKey("loc_id")
        val LOC_NAME = stringPreferencesKey("loc_name")
        val LOC_COUNTRY = stringPreferencesKey("loc_country")
        val LOC_LAT = doublePreferencesKey("loc_lat")
        val LOC_LON = doublePreferencesKey("loc_lon")
        val LOC_ELEV = intPreferencesKey("loc_elev")
        val LOC_TZ = stringPreferencesKey("loc_tz")
        val LOC_CUSTOM = booleanPreferencesKey("loc_custom")
        val USE_DEVICE_TZ = booleanPreferencesKey("use_device_tz")
        val METHOD = stringPreferencesKey("method")
        val MADHAB = stringPreferencesKey("madhab")
        val HIGH_LAT = stringPreferencesKey("high_lat")
        val CUSTOM_FAJR = doublePreferencesKey("custom_fajr")
        val CUSTOM_ISHA = doublePreferencesKey("custom_isha")
        val ELEV_CORRECTION = booleanPreferencesKey("elev_correction")
        val ADJ_FAJR = intPreferencesKey("adj_fajr")
        val ADJ_SUNRISE = intPreferencesKey("adj_sunrise")
        val ADJ_DHUHR = intPreferencesKey("adj_dhuhr")
        val ADJ_ASR = intPreferencesKey("adj_asr")
        val ADJ_MAGHRIB = intPreferencesKey("adj_maghrib")
        val ADJ_ISHA = intPreferencesKey("adj_isha")
        val ADHAN_MASTER = booleanPreferencesKey("adhan_master")
        val ENABLED_FAJR = booleanPreferencesKey("enabled_fajr")
        val ENABLED_DHUHR = booleanPreferencesKey("enabled_dhuhr")
        val ENABLED_ASR = booleanPreferencesKey("enabled_asr")
        val ENABLED_MAGHRIB = booleanPreferencesKey("enabled_maghrib")
        val ENABLED_ISHA = booleanPreferencesKey("enabled_isha")
        val PRE_ADHAN_LEAD = intPreferencesKey("pre_adhan_lead")
        val SAFETY_MARGIN = intPreferencesKey("safety_margin")
        val PLAY_WHEN_SILENT = booleanPreferencesKey("play_when_silent")
        val USE_ARABIC_NUMERALS = booleanPreferencesKey("use_arabic_numerals")
        val SELECTED_SOURCE_ID = stringPreferencesKey("selected_source_id")
        val CUSTOM_SOURCE_URL = stringPreferencesKey("custom_source_url")
        val LOCAL_FILE_LABEL = stringPreferencesKey("local_file_label")
        val NOTIF_ASKED = booleanPreferencesKey("notif_asked")
        val LAST_COMPUTED = longPreferencesKey("last_computed_ms")
        val MISSED_NAME = stringPreferencesKey("missed_prayer_name")
        val MISSED_TIME = stringPreferencesKey("missed_prayer_time")
        val WORDMARK_REVEAL_SHOWN = booleanPreferencesKey("wordmark_reveal_shown")
    }

    val settingsFlow: Flow<NidaSettings> = context.nidaDataStore.data.map { p ->
        val defaultLoc = CityTable.DEFAULT_CITY
        val locId = p[Keys.LOC_ID] ?: defaultLoc.id
        val locName = p[Keys.LOC_NAME] ?: defaultLoc.nameAr
        val isCustom = p[Keys.LOC_CUSTOM] ?: false
        val isCoordinateEntry = isCustom || locId.startsWith("gps_") || locId.startsWith("custom_")
        val matchedCity = if (!isCoordinateEntry) {
            CityTable.CITIES.firstOrNull { it.id == locId || it.nameAr == locName }
        } else {
            null
        }
        val loc = PrayerLocation(
            id = locId,
            nameAr = locName,
            countryAr = p[Keys.LOC_COUNTRY] ?: defaultLoc.countryAr,
            latitude = p[Keys.LOC_LAT] ?: defaultLoc.latitude,
            longitude = p[Keys.LOC_LON] ?: defaultLoc.longitude,
            elevationMeters = p[Keys.LOC_ELEV] ?: defaultLoc.elevationMeters,
            timeZoneId = matchedCity?.timeZoneId ?: (p[Keys.LOC_TZ] ?: defaultLoc.timeZoneId),
            isCustom = if (matchedCity != null) false else isCustom
        )
        val enabled = buildSet {
            if (p[Keys.ENABLED_FAJR] != false) add(Prayer.FAJR)
            if (p[Keys.ENABLED_DHUHR] != false) add(Prayer.DHUHR)
            if (p[Keys.ENABLED_ASR] != false) add(Prayer.ASR)
            if (p[Keys.ENABLED_MAGHRIB] != false) add(Prayer.MAGHRIB)
            if (p[Keys.ENABLED_ISHA] != false) add(Prayer.ISHA)
        }
        NidaSettings(
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            location = loc,
            useDeviceTimeZone = p[Keys.USE_DEVICE_TZ] ?: false,
            method = NidaMethod.fromNameOrDefault(p[Keys.METHOD]),
            madhab = MadhabOption.entries.firstOrNull { it.name == p[Keys.MADHAB] } ?: MadhabOption.SHAFI,
            highLatitudeOption = HighLatitudeOption.entries.firstOrNull { it.name == p[Keys.HIGH_LAT] } ?: HighLatitudeOption.AUTO,
            customFajrAngle = p[Keys.CUSTOM_FAJR] ?: 19.5,
            customIshaAngle = p[Keys.CUSTOM_ISHA] ?: 17.5,
            elevationCorrectionEnabled = p[Keys.ELEV_CORRECTION] ?: true,
            adjustments = PrayerAdjustmentsConfig(
                fajr = p[Keys.ADJ_FAJR] ?: 0,
                sunrise = p[Keys.ADJ_SUNRISE] ?: 0,
                dhuhr = p[Keys.ADJ_DHUHR] ?: 0,
                asr = p[Keys.ADJ_ASR] ?: 0,
                maghrib = p[Keys.ADJ_MAGHRIB] ?: 0,
                isha = p[Keys.ADJ_ISHA] ?: 0
            ),
            adhanMasterEnabled = p[Keys.ADHAN_MASTER] ?: true,
            enabledPrayers = enabled,
            preAdhanLeadMinutes = p[Keys.PRE_ADHAN_LEAD] ?: 15,
            safetyMarginMinutes = (p[Keys.SAFETY_MARGIN] ?: 0).coerceIn(0, 5),
            playWhenSilent = p[Keys.PLAY_WHEN_SILENT] ?: true,
            useArabicNumerals = p[Keys.USE_ARABIC_NUMERALS] ?: true,
            selectedSourceId = p[Keys.SELECTED_SOURCE_ID] ?: "archive_refaat_cairo",
            customSourceUrl = p[Keys.CUSTOM_SOURCE_URL] ?: "",
            localFileLabel = p[Keys.LOCAL_FILE_LABEL] ?: "",
            notificationPermissionAsked = p[Keys.NOTIF_ASKED] ?: false,
            lastComputedAtMs = p[Keys.LAST_COMPUTED] ?: 0L,
            lastMissedPrayerName = p[Keys.MISSED_NAME],
            lastMissedPrayerTime = p[Keys.MISSED_TIME],
            wordmarkRevealShown = p[Keys.WORDMARK_REVEAL_SHOWN] ?: false
        )
    }

    suspend fun current(): NidaSettings = settingsFlow.first()

    suspend fun completeOnboarding() = context.nidaDataStore.edit {
        it[Keys.ONBOARDING_COMPLETED] = true
    }

    suspend fun setLocation(loc: PrayerLocation) = context.nidaDataStore.edit {
        it[Keys.LOC_ID] = loc.id
        it[Keys.LOC_NAME] = loc.nameAr
        it[Keys.LOC_COUNTRY] = loc.countryAr
        it[Keys.LOC_LAT] = loc.latitude
        it[Keys.LOC_LON] = loc.longitude
        it[Keys.LOC_ELEV] = loc.elevationMeters
        it[Keys.LOC_TZ] = loc.timeZoneId
        it[Keys.LOC_CUSTOM] = loc.isCustom
    }

    suspend fun setUseDeviceTimeZone(useDevice: Boolean) = context.nidaDataStore.edit {
        it[Keys.USE_DEVICE_TZ] = useDevice
    }

    suspend fun setMethod(method: NidaMethod) = context.nidaDataStore.edit {
        it[Keys.METHOD] = method.name
    }

    suspend fun setCustomAngles(fajr: Double, isha: Double) = context.nidaDataStore.edit {
        it[Keys.CUSTOM_FAJR] = fajr.coerceIn(10.0, 25.0)
        it[Keys.CUSTOM_ISHA] = isha.coerceIn(10.0, 25.0)
    }

    suspend fun setMadhab(madhab: MadhabOption) = context.nidaDataStore.edit {
        it[Keys.MADHAB] = madhab.name
    }

    suspend fun setHighLatitudeOption(opt: HighLatitudeOption) = context.nidaDataStore.edit {
        it[Keys.HIGH_LAT] = opt.name
    }

    suspend fun setElevationCorrectionEnabled(enabled: Boolean) = context.nidaDataStore.edit {
        it[Keys.ELEV_CORRECTION] = enabled
    }

    suspend fun setAdjustments(adj: PrayerAdjustmentsConfig) = context.nidaDataStore.edit {
        it[Keys.ADJ_FAJR] = adj.fajr.coerceIn(-30, 30)
        it[Keys.ADJ_SUNRISE] = adj.sunrise.coerceIn(-30, 30)
        it[Keys.ADJ_DHUHR] = adj.dhuhr.coerceIn(-30, 30)
        it[Keys.ADJ_ASR] = adj.asr.coerceIn(-30, 30)
        it[Keys.ADJ_MAGHRIB] = adj.maghrib.coerceIn(-30, 30)
        it[Keys.ADJ_ISHA] = adj.isha.coerceIn(-30, 30)
    }

    suspend fun setAdhanMasterEnabled(enabled: Boolean) = context.nidaDataStore.edit {
        it[Keys.ADHAN_MASTER] = enabled
    }

    suspend fun setPrayerEnabled(prayer: Prayer, enabled: Boolean) = context.nidaDataStore.edit {
        val key = when (prayer) {
            Prayer.FAJR -> Keys.ENABLED_FAJR
            Prayer.DHUHR -> Keys.ENABLED_DHUHR
            Prayer.ASR -> Keys.ENABLED_ASR
            Prayer.MAGHRIB -> Keys.ENABLED_MAGHRIB
            Prayer.ISHA -> Keys.ENABLED_ISHA
            Prayer.SUNRISE -> return@edit
        }
        it[key] = enabled
    }

    suspend fun setPreAdhanLeadMinutes(minutes: Int) = context.nidaDataStore.edit {
        it[Keys.PRE_ADHAN_LEAD] = if (minutes <= 0) 0 else minutes.coerceIn(5, 60)
    }

    suspend fun setSafetyMarginMinutes(minutes: Int) = context.nidaDataStore.edit {
        it[Keys.SAFETY_MARGIN] = minutes.coerceIn(0, 5)
    }

    suspend fun setPlayWhenSilent(enabled: Boolean) = context.nidaDataStore.edit {
        it[Keys.PLAY_WHEN_SILENT] = enabled
    }

    suspend fun setUseArabicNumerals(enabled: Boolean) = context.nidaDataStore.edit {
        it[Keys.USE_ARABIC_NUMERALS] = enabled
    }

    suspend fun setSelectedSource(sourceId: String, customUrl: String? = null, localLabel: String? = null) =
        context.nidaDataStore.edit {
            it[Keys.SELECTED_SOURCE_ID] = sourceId
            if (customUrl != null) it[Keys.CUSTOM_SOURCE_URL] = customUrl
            if (localLabel != null) it[Keys.LOCAL_FILE_LABEL] = localLabel
        }

    suspend fun markNotificationPermissionAsked() = context.nidaDataStore.edit {
        it[Keys.NOTIF_ASKED] = true
    }

    suspend fun setLastComputedAt(ms: Long) = context.nidaDataStore.edit {
        it[Keys.LAST_COMPUTED] = ms
    }

    suspend fun setMissedPrayer(nameAr: String?, timeStr: String?) = context.nidaDataStore.edit {
        if (nameAr == null || timeStr == null) {
            it.remove(Keys.MISSED_NAME)
            it.remove(Keys.MISSED_TIME)
        } else {
            it[Keys.MISSED_NAME] = nameAr
            it[Keys.MISSED_TIME] = timeStr
        }
    }

    suspend fun markWordmarkRevealShown() = context.nidaDataStore.edit {
        it[Keys.WORDMARK_REVEAL_SHOWN] = true
    }
}
