package com.ziadev.nida.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.ziadev.nida.data.CityTable
import com.ziadev.nida.prayer.PrayerLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.time.Clock
import java.time.Instant
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

sealed class LocationReadResult {
    data class Success(
        val location: PrayerLocation,
        val accuracyMeters: Float? = null,
        val isFromCache: Boolean = false
    ) : LocationReadResult()

    data object PermissionDenied : LocationReadResult()
    data object LocationServicesDisabled : LocationReadResult()
    data object Unavailable : LocationReadResult()
}

/** Pure Kotlin fix metadata used for deterministic accuracy + freshness ranking. */
data class LocationFixCandidate(
    val timestampMs: Long,
    val accuracyMeters: Float,
    val hasAccuracy: Boolean
)

/**
 * Pure Kotlin ranking rules so a coarse 3 km network fix never beats a crisp 10 m GPS fix
 * just because it arrived a couple of seconds later.
 */
object LocationFixScoring {
    private const val FRESH_WINDOW_MS = 2 * 60 * 1000L
    private const val ACCURACY_TIE_WINDOW_MS = 30 * 1000L

    fun isBetterFix(
        candidate: LocationFixCandidate,
        current: LocationFixCandidate?,
        nowMs: Long
    ): Boolean {
        if (current == null) return true

        val candidateAge = (nowMs - candidate.timestampMs).coerceAtLeast(0L)
        val currentAge = (nowMs - current.timestampMs).coerceAtLeast(0L)
        val candidateFresh = candidateAge <= FRESH_WINDOW_MS
        val currentFresh = currentAge <= FRESH_WINDOW_MS

        if (candidateFresh && !currentFresh) return true
        if (!candidateFresh && currentFresh) return false

        val timeDiff = kotlin.math.abs(candidate.timestampMs - current.timestampMs)
        val candAcc = if (candidate.hasAccuracy && candidate.accuracyMeters > 0f) candidate.accuracyMeters else Float.MAX_VALUE
        val currAcc = if (current.hasAccuracy && current.accuracyMeters > 0f) current.accuracyMeters else Float.MAX_VALUE

        // If both fixes are from roughly the same time window, pick the more accurate one.
        if (timeDiff <= ACCURACY_TIE_WINDOW_MS) {
            if (candAcc != currAcc) return candAcc < currAcc
            return candidate.timestampMs > current.timestampMs
        }

        // Strongly prefer a markedly more accurate fix even if slightly older (still within fresh window).
        if (candidateFresh && currentFresh && candAcc * 2f < currAcc) return true
        if (candidateFresh && currentFresh && currAcc * 2f < candAcc) return false

        return candidate.timestampMs > current.timestampMs
    }
}

/**
 * On-demand single-shot high-accuracy location reader.
 * - Requests active fixes from Fused/GPS/Network providers (API 30+ getCurrentLocation, API 24-29 fallback).
 * - Ranks fixes by both freshness and horizontal accuracy.
 * - Reverse-geocodes Arabic locality/city name + ISO country code via Android Geocoder.
 * - Resolves the true geographic IANA timezone via [TimeZoneResolver] (never blindly device TZ).
 * - Never requests background location; never polls continuously.
 */
class LocationProvider(
    private val context: Context,
    private val clock: Clock = Clock.systemUTC()
) {

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    fun hasFineLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    private fun enabledProviders(manager: LocationManager): List<String> {
        val candidates = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            if (hasFineLocationPermission()) {
                add(LocationManager.GPS_PROVIDER)
            }
            add(LocationManager.NETWORK_PROVIDER)
        }
        return candidates.distinct().filter { provider ->
            runCatching { manager.isProviderEnabled(provider) }.getOrDefault(false)
        }
    }

    suspend fun readCurrentLocation(timeoutMs: Long = 10_000L): LocationReadResult {
        if (!hasLocationPermission()) return LocationReadResult.PermissionDenied
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return LocationReadResult.Unavailable

        val activeProviders = enabledProviders(manager)
        if (activeProviders.isEmpty()) {
            // Fall back to passive/cached only if somehow available; otherwise report services off.
            val cached = readBestLastKnown(manager)
            return if (cached != null) {
                buildResult(cached, isFromCache = true)
            } else {
                LocationReadResult.LocationServicesDisabled
            }
        }

        val nowMs = Instant.now(clock).toEpochMilli()
        val freshFixes = coroutineScope {
            activeProviders.map { provider ->
                async(Dispatchers.Main.immediate) {
                    withTimeoutOrNull(timeoutMs) {
                        requestSingleFix(manager, provider)
                    }
                }
            }.awaitAll().filterNotNull()
        }

        var best: Location? = null
        var fromCache = false
        for (loc in freshFixes) {
            if (isBetterLocation(loc, best, nowMs)) best = loc
        }

        if (best == null) {
            best = readBestLastKnown(manager)
            fromCache = best != null
        }

        val resolved = best ?: return LocationReadResult.Unavailable
        return buildResult(resolved, isFromCache = fromCache)
    }

    @SuppressLint("MissingPermission")
    private fun readBestLastKnown(manager: LocationManager): Location? {
        val nowMs = Instant.now(clock).toEpochMilli()
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }.distinct()

        var best: Location? = null
        for (provider in providers) {
            val loc = runCatching { manager.getLastKnownLocation(provider) }.getOrNull() ?: continue
            if (isBetterLocation(loc, best, nowMs)) {
                best = loc
            }
        }
        return best
    }

    private fun isBetterLocation(candidate: Location, current: Location?, nowMs: Long): Boolean {
        val cand = LocationFixCandidate(
            timestampMs = candidate.time,
            accuracyMeters = candidate.accuracy,
            hasAccuracy = candidate.hasAccuracy()
        )
        val curr = current?.let {
            LocationFixCandidate(
                timestampMs = it.time,
                accuracyMeters = it.accuracy,
                hasAccuracy = it.hasAccuracy()
            )
        }
        return LocationFixScoring.isBetterFix(cand, curr, nowMs)
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        manager: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            runCatching {
                manager.getCurrentLocation(
                    provider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) {
                    runCatching { manager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(location)
                }

                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) {
                    runCatching { manager.removeUpdates(this) }
                    if (cont.isActive) cont.resume(null)
                }
            }
            cont.invokeOnCancellation { runCatching { manager.removeUpdates(listener) } }
            runCatching {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    private suspend fun buildResult(
        resolved: Location,
        isFromCache: Boolean
    ): LocationReadResult.Success {
        val address = reverseGeocode(resolved.latitude, resolved.longitude)
        val nearest = CityTable.nearestCity(resolved.latitude, resolved.longitude)

        val resolvedZone = TimeZoneResolver.resolve(
            latitude = resolved.latitude,
            longitude = resolved.longitude,
            countryCode = address?.countryCode
        )

        val hasReliableAltitude = resolved.hasAltitude() &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
                !resolved.hasVerticalAccuracy() ||
                resolved.verticalAccuracyMeters <= 80f)
        val elev = if (hasReliableAltitude) {
            resolved.altitude.roundToInt().coerceIn(0, 6000)
        } else {
            nearest?.elevationMeters ?: 0
        }

        val geocodedCity = address?.let { addr ->
            addr.locality
                ?: addr.subAdminArea
                ?: addr.adminArea
        }?.trim()?.takeIf { it.isNotEmpty() }

        val geocodedCountry = address?.countryName?.trim()?.takeIf { it.isNotEmpty() }

        val nameAr = geocodedCity ?: nearest?.nameAr ?: "موقعي الحالي"
        val countryAr = geocodedCountry
            ?: nearest?.countryAr
            ?: "${String.format(Locale.ROOT, "%.2f", resolved.latitude)}°, ${String.format(Locale.ROOT, "%.2f", resolved.longitude)}°"

        val id = String.format(Locale.ROOT, "gps_%.4f_%.4f", resolved.latitude, resolved.longitude)

        val prayerLocation = PrayerLocation(
            id = id,
            nameAr = nameAr,
            countryAr = countryAr,
            latitude = resolved.latitude,
            longitude = resolved.longitude,
            elevationMeters = elev,
            timeZoneId = resolvedZone,
            isCustom = true
        )
        return LocationReadResult.Success(
            location = prayerLocation,
            accuracyMeters = if (resolved.hasAccuracy()) resolved.accuracy else null,
            isFromCache = isFromCache
        )
    }

    private suspend fun reverseGeocode(latitude: Double, longitude: Double): Address? =
        withTimeoutOrNull(3_000L) {
            if (!Geocoder.isPresent()) return@withTimeoutOrNull null
            val geocoder = Geocoder(context, Locale.forLanguageTag("ar"))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    runCatching {
                        geocoder.getFromLocation(
                            latitude,
                            longitude,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) cont.resume(addresses.firstOrNull())
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) cont.resume(null)
                                }
                            }
                        )
                    }.onFailure {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    runCatching { geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull() }.getOrNull()
                }
            }
        }
}
