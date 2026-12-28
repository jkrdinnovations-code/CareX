package com.jkrdinnovations.carex.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class DeviceTelemetryRepository(private val context: Context) {

    fun readTelemetry(): DeviceTelemetry {
        val statFs = try {
            StatFs(Environment.getDataDirectory().path)
        } catch (_: Exception) {
            null
        }
        val totalBytes = statFs?.totalBytes?.toDouble() ?: 0.0
        val freeBytes = statFs?.availableBytes?.toDouble() ?: 0.0
        val usedBytes = (totalBytes - freeBytes).coerceAtLeast(0.0)
        val totalGiB = totalBytes / TelemetryFormat.BYTES_PER_GIB
        val freeGiB = freeBytes / TelemetryFormat.BYTES_PER_GIB
        val usedGiB = usedBytes / TelemetryFormat.BYTES_PER_GIB
        val hasStorageTelemetry = totalBytes > 0.0
        val storagePct = if (hasStorageTelemetry) ((usedBytes / totalBytes) * 100.0).roundToInt().coerceIn(0, 100) else 0

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        val hasRamRead = try {
            if (activityManager != null) {
                activityManager.getMemoryInfo(memoryInfo)
                memoryInfo.totalMem > 0L
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
        val totalRamMb = if (hasRamRead) memoryInfo.totalMem / TelemetryFormat.BYTES_PER_MIB else 0L
        val freeRamMb = if (hasRamRead) memoryInfo.availMem / TelemetryFormat.BYTES_PER_MIB else 0L
        val usedRamMb = (totalRamMb - freeRamMb).coerceAtLeast(0L)
        val hasRamTelemetry = totalRamMb > 0L
        val ramPct = if (hasRamTelemetry) ((usedRamMb.toDouble() / totalRamMb.toDouble()) * 100.0).roundToInt().coerceIn(0, 100) else 0
        val isLowMemory = if (hasRamTelemetry) memoryInfo.lowMemory else false

        val batteryIntent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Exception) {
            null
        }
        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempC = if (rawTemp > 0) rawTemp / 10f else null
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt().coerceIn(0, 100) else -1
        val hasBatteryTelemetry = batteryIntent != null && (tempC != null || batteryPct >= 0)
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0
        val healthCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
            ?: BatteryManager.BATTERY_HEALTH_UNKNOWN
        val healthLabel = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Replace"
            else -> "Unavailable"
        }

        val thermalStatusLabel = readThermalStatusLabel()

        // Strictly own cacheDir and codeCacheDir only (never externalCacheDir or WebView cookies)
        val cacheKb = (directorySizeBytes(context.cacheDir) + directorySizeBytes(context.codeCacheDir)) / 1024L

        // Compute deterministic read-only status index strictly from real device metrics
        val hasAnyTelemetry = hasStorageTelemetry || hasRamTelemetry
        val clampedScore = if (!hasAnyTelemetry) {
            0
        } else {
            var score = 100
            if (hasStorageTelemetry) {
                if (storagePct > 85) score -= 18 else if (storagePct > 70) score -= 8
            }
            if (hasRamTelemetry) {
                if (isLowMemory || ramPct > 85) score -= 14 else if (ramPct > 70) score -= 6
            }
            if (tempC != null) {
                if (tempC >= 42f) score -= 22 else if (tempC >= 38f) score -= 10
            }
            score.coerceIn(0, 100)
        }

        return DeviceTelemetry(
            hasTelemetry = hasAnyTelemetry,
            hasStorageTelemetry = hasStorageTelemetry,
            hasRamTelemetry = hasRamTelemetry,
            hasBatteryTelemetry = hasBatteryTelemetry,
            healthScore = clampedScore,
            batteryTempC = tempC,
            batteryLevel = batteryPct,
            isCharging = isCharging,
            batteryVoltageMv = voltageMv,
            batteryHealthLabel = healthLabel,
            thermalStatusLabel = thermalStatusLabel,
            freeStorageGb = freeGiB,
            totalStorageGb = totalGiB,
            usedStorageGb = usedGiB,
            storageUsedPercent = storagePct,
            freeRamMb = freeRamMb,
            totalRamMb = totalRamMb,
            usedRamMb = usedRamMb,
            ramUsedPercent = ramPct,
            isLowMemory = isLowMemory,
            ownCacheKb = cacheKb,
            deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}".trim(),
            androidVersion = "Android ${Build.VERSION.RELEASE}",
            lastSampledTimeLabel = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()),
        )
    }

    private fun readThermalStatusLabel(): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return "Unavailable"
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return "Unavailable"
        return try {
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "Normal"
                PowerManager.THERMAL_STATUS_LIGHT -> "Light"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
                PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergency"
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "Shutdown"
                else -> "Unavailable"
            }
        } catch (_: Exception) {
            "Unavailable"
        }
    }

    /**
     * Lists user-installed launcher apps ONLY via standard MAIN/LAUNCHER intent query.
     * System and critical OS apps are strictly hidden by default for user safety.
     */
    fun loadUserApps(hideSystemApps: Boolean = true): List<UserAppItem> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        } catch (_: Exception) {
            emptyList()
        }

        val myPkg = context.packageName
        return resolved
            .mapNotNull { info ->
                val appInfo = info.activityInfo?.applicationInfo ?: return@mapNotNull null
                val pkg = appInfo.packageName ?: return@mapNotNull null
                if (pkg == myPkg) return@mapNotNull null
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0 ||
                    isCriticalPackage(pkg)
                if (hideSystemApps && isSystem) return@mapNotNull null
                val label = try {
                    pm.getApplicationLabel(appInfo).toString()
                } catch (_: Exception) {
                    pkg
                }
                val version = try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L)).versionName ?: "Unavailable"
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getPackageInfo(pkg, 0).versionName ?: "Unavailable"
                    }
                } catch (_: Exception) {
                    "Unavailable"
                }
                UserAppItem(
                    packageName = pkg,
                    appName = label,
                    versionName = version,
                    isSystemAdjacent = isSystemAdjacentPackage(pkg, appInfo),
                )
            }
            .distinctBy { it.packageName }
            .sortedWith(compareBy<UserAppItem> { it.isSystemAdjacent }.thenBy { it.appName.lowercase() })
    }

    /**
     * Clears only Care X's own temporary cache directories.
     * Cookies, WebView storage, and app preferences are explicitly untouched.
     */
    fun clearOwnCache(): Long {
        val before = directorySizeBytes(context.cacheDir) + directorySizeBytes(context.codeCacheDir)
        deleteChildren(context.cacheDir, preserveCookies = true)
        deleteChildren(context.codeCacheDir, preserveCookies = true)
        val after = directorySizeBytes(context.cacheDir) + directorySizeBytes(context.codeCacheDir)
        return ((before - after).coerceAtLeast(0L)) / 1024L
    }

    private fun isCriticalPackage(pkg: String): Boolean {
        return pkg == "android" ||
            pkg.startsWith("com.android.") ||
            pkg.startsWith("com.google.android.gms") ||
            pkg.startsWith("com.google.android.gsf") ||
            pkg.startsWith("com.google.android.webview") ||
            pkg.contains("systemui") ||
            pkg.contains("launcher")
    }

    /**
     * Classifies obscure internal, OEM, or diagnostic/test packages that lack FLAG_SYSTEM
     * so Scan X can surface them inside a collapsed "System-Adjacent / Advanced" section.
     */
    private fun isSystemAdjacentPackage(pkg: String, appInfo: ApplicationInfo): Boolean {
        if ((appInfo.flags and ApplicationInfo.FLAG_TEST_ONLY) != 0) return true
        val p = pkg.lowercase(Locale.US)
        return p.startsWith("com.google.android.apps.mtaas") ||
            p.startsWith("com.google.android.apps.internal") ||
            p.startsWith("com.google.android.apps.carrier") ||
            p.startsWith("com.google.android.apps.work") ||
            p.startsWith("com.google.android.apps.restore") ||
            p.startsWith("com.google.android.apps.setupwizard") ||
            p.startsWith("com.google.android.apps.turbo") ||
            p.startsWith("com.google.android.ext.") ||
            p.startsWith("com.google.android.networkstack") ||
            p.startsWith("com.google.android.overlay") ||
            p.startsWith("com.google.android.packageinstaller") ||
            p.startsWith("com.google.android.permissioncontroller") ||
            p.startsWith("com.google.android.providers.") ||
            p.startsWith("com.google.android.setupwizard") ||
            p.startsWith("com.google.android.tts") ||
            p.startsWith("com.google.android.ims") ||
            p.startsWith("com.google.android.dialer") ||
            p.contains(".mtaas") ||
            p.contains(".cts.") ||
            p.endsWith(".cts") ||
            p.contains(".overlay") ||
            p.endsWith(".test") ||
            p.contains(".test.") ||
            p.startsWith("com.qualcomm.") ||
            p.startsWith("com.mediatek.") ||
            p.startsWith("com.qti.") ||
            p.startsWith("vendor.") ||
            p == "com.android.shell" ||
            p == "com.android.traceur"
    }

    private fun directorySizeBytes(dir: File?): Long {
        if (dir == null) return 0L
        return try {
            if (!dir.exists()) return 0L
            var total = 0L
            val files = dir.listFiles() ?: return 0L
            for (file in files) {
                total += if (file.isDirectory) directorySizeBytes(file) else file.length()
            }
            total
        } catch (_: Exception) {
            0L
        }
    }

    private fun deleteChildren(dir: File?, preserveCookies: Boolean = false) {
        val files = try {
            dir?.listFiles()
        } catch (_: Exception) {
            null
        } ?: return
        for (file in files) {
            val lower = file.name.lowercase(Locale.US)
            if (preserveCookies && (lower.contains("cookie") || lower.contains("webview"))) {
                continue
            }
            if (file.isDirectory) {
                deleteChildren(file, preserveCookies = preserveCookies)
            }
            try {
                file.delete()
            } catch (_: Exception) {
                // Ignore read-only or concurrently removed cache entries.
            }
        }
    }
}
