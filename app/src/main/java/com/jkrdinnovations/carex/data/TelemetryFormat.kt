package com.jkrdinnovations.carex.data

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Single source of truth for StatFs binary GiB formatting and BatteryManager °C rounding.
 * Prevents GB vs GiB drift and 0-decimal vs 1-decimal mismatch across tabs, Hero Panel, and Widget X.
 */
object TelemetryFormat {
    const val BYTES_PER_MIB = 1024L * 1024L
    const val BYTES_PER_GIB = 1024.0 * 1024.0 * 1024.0

    fun formatGiB(valueGiB: Double, hasTelemetry: Boolean = true): String {
        if (!hasTelemetry || valueGiB.isNaN() || valueGiB.isInfinite()) return "Unavailable"
        val rounded = (valueGiB * 10.0).roundToInt() / 10.0
        return String.format(Locale.US, "%.1f GiB", rounded)
    }

    fun formatGiBShort(valueGiB: Double, hasTelemetry: Boolean = true): String {
        if (!hasTelemetry || valueGiB.isNaN() || valueGiB.isInfinite()) return "Unavailable"
        val rounded = (valueGiB * 10.0).roundToInt() / 10.0
        return String.format(Locale.US, "%.1fG", rounded)
    }

    fun formatTempC(tempC: Float?): String {
        if (tempC == null || tempC.isNaN() || tempC.isInfinite() || tempC <= 0f) return "Unavailable"
        val rounded = (tempC * 10f).roundToInt() / 10f
        return String.format(Locale.US, "%.1f°C", rounded)
    }

    fun formatPercent(percent: Int, hasTelemetry: Boolean = true): String {
        if (!hasTelemetry) return "Unavailable"
        return "${percent.coerceIn(0, 100)}%"
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "Unknown size"
        val kib = bytes / 1024.0
        val mib = kib / 1024.0
        return when {
            mib >= 1024.0 -> String.format(Locale.US, "%.1f GiB", mib / 1024.0)
            mib >= 1.0 -> String.format(Locale.US, "%.1f MiB", mib)
            else -> String.format(Locale.US, "%.0f KiB", kib)
        }
    }
}
