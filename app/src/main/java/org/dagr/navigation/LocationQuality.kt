package org.dagr.navigation

import java.util.Locale

/** A newer fix replaces the current one regardless of accuracy once the current is this old. */
internal const val FIX_REPLACE_AFTER_MILLIS = 20_000L

/** A fix older than this is shown as a past fix, not a live position. */
internal const val FIX_STALE_AFTER_MILLIS = 30_000L

private const val UNKNOWN_ACCURACY_METERS = 10_000f
private const val SIGNIFICANTLY_LESS_ACCURATE_METERS = 200f

internal data class FixQuality(
    val elapsedRealtimeMillis: Long,
    val accuracyMeters: Float?,
    val provider: String?
)

/**
 * Chooses between fixes from several providers (GPS, fused, network): prefer the more accurate
 * one, but let a newer fix win once the current one has gone stale (for example GPS lost indoors).
 */
internal fun isBetterFix(candidate: FixQuality, current: FixQuality?): Boolean {
    if (current == null) return true
    val timeDelta = candidate.elapsedRealtimeMillis - current.elapsedRealtimeMillis
    if (timeDelta > FIX_REPLACE_AFTER_MILLIS) return true
    if (timeDelta < -FIX_REPLACE_AFTER_MILLIS) return false

    val accuracyDelta = (candidate.accuracyMeters ?: UNKNOWN_ACCURACY_METERS) -
        (current.accuracyMeters ?: UNKNOWN_ACCURACY_METERS)
    val isNewer = timeDelta > 0
    return when {
        accuracyDelta < 0f -> true
        isNewer && accuracyDelta == 0f -> true
        isNewer && accuracyDelta <= SIGNIFICANTLY_LESS_ACCURATE_METERS &&
            candidate.provider == current.provider -> true
        else -> false
    }
}

internal fun providerLabel(provider: String?): String = when (provider) {
    "gps" -> "GPS"
    "network" -> "NETWORK"
    "fused" -> "FUSED"
    null -> "UNKNOWN"
    else -> provider.uppercase(Locale.US)
}

/** Header status for a fix, honest about its source, accuracy and age. */
internal fun describeFix(provider: String?, accuracyMeters: Float?, ageMillis: Long): String {
    val source = providerLabel(provider)
    if (ageMillis > FIX_STALE_AFTER_MILLIS) {
        val seconds = ageMillis / 1000
        val age = when {
            seconds < 120 -> "${seconds}S"
            seconds < 7200 -> "${seconds / 60} MIN"
            else -> "${seconds / 3600} H"
        }
        return "LAST $source FIX $age AGO"
    }
    val accuracy = accuracyMeters?.let { " ±${it.toInt()} M" }.orEmpty()
    return "$source FIX$accuracy"
}
