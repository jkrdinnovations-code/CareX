package com.jkrdinnovations.carex.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Local-only SharedPreferences persistence using synchronous commit() for safety-critical state
 * (Pin / Never Delete APK locks, language, alerts toggle, SAF tree URI) to prevent loss on force-close.
 */
class CareXPrefs(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun safeGetString(key: String, default: String? = null): String? =
        try { prefs.getString(key, default) } catch (_: Exception) { default }

    private fun safeGetBoolean(key: String, default: Boolean = false): Boolean =
        try { prefs.getBoolean(key, default) } catch (_: Exception) { default }

    private fun safeGetInt(key: String, default: Int = 0): Int =
        try { prefs.getInt(key, default) } catch (_: Exception) { default }

    private fun safeGetLong(key: String, default: Long = 0L): Long =
        try { prefs.getLong(key, default) } catch (_: Exception) { default }

    fun getLanguage(): AppLanguage =
        AppLanguage.fromCode(safeGetString(KEY_LANGUAGE, AppLanguage.EN.code))

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).commit()
    }

    fun getLastScanTime(): String = safeGetString(KEY_LAST_SCAN, "") ?: ""

    fun setLastScanTime(label: String) {
        prefs.edit().putString(KEY_LAST_SCAN, label).commit()
    }

    fun getAlertsEnabled(): Boolean = safeGetBoolean(KEY_ALERTS_ENABLED, false)

    fun setAlertsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ALERTS_ENABLED, enabled).commit()
    }

    fun getSafTreeUri(): String? = safeGetString(KEY_SAF_TREE_URI, null)

    fun getSafTreeLabel(): String? = safeGetString(KEY_SAF_TREE_LABEL, null)

    fun setSafTree(uriString: String, label: String) {
        prefs.edit()
            .putString(KEY_SAF_TREE_URI, uriString)
            .putString(KEY_SAF_TREE_LABEL, label)
            .commit()
    }

    fun clearSafTree() {
        prefs.edit()
            .remove(KEY_SAF_TREE_URI)
            .remove(KEY_SAF_TREE_LABEL)
            .commit()
    }

    /**
     * Persists APK "Pin / Never Delete" locks as a JSON array with synchronous commit()
     * (avoids Android's historic SharedPreferences.putStringSet mutation/loss bugs).
     */
    fun getPinnedApkKeys(): Set<String> {
        val jsonRaw = safeGetString(KEY_PINNED_APKS_JSON, null)
        if (!jsonRaw.isNullOrBlank()) {
            return try {
                val arr = JSONArray(jsonRaw)
                buildSet {
                    for (i in 0 until arr.length()) {
                        val v = arr.optString(i)
                        if (v.isNotBlank()) add(v)
                    }
                }
            } catch (_: Exception) {
                emptySet()
            }
        }
        // One-time read migration from legacy StringSet key if present
        return try {
            prefs.getStringSet(KEY_PINNED_APKS_LEGACY, emptySet())?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun setPinnedApkKeys(keys: Set<String>) {
        val arr = JSONArray()
        keys.sorted().forEach { key ->
            if (key.isNotBlank()) arr.put(key)
        }
        prefs.edit()
            .putString(KEY_PINNED_APKS_JSON, arr.toString())
            .remove(KEY_PINNED_APKS_LEGACY)
            .commit()
    }

    fun getAuditHistory(): List<AuditSnapshot> {
        val raw = safeGetString(KEY_AUDIT_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        AuditSnapshot(
                            id = obj.optString("id", "$i"),
                            timestampLabel = obj.optString("timestampLabel", ""),
                            storageUsedPercent = obj.optInt("storageUsedPercent", 0),
                            freeStorageGb = obj.optDouble("freeStorageGb", 0.0),
                            ramUsedPercent = obj.optInt("ramUsedPercent", 0),
                            freeRamMb = obj.optLong("freeRamMb", 0L),
                            userAppCount = obj.optInt("userAppCount", 0),
                            apkCount = obj.optInt("apkCount", 0),
                            sourceLabel = obj.optString("sourceLabel", "Audit"),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAuditHistory(items: List<AuditSnapshot>) {
        val array = JSONArray()
        items.take(MAX_HISTORY).forEach { snap ->
            val obj = JSONObject()
                .put("id", snap.id)
                .put("timestampLabel", snap.timestampLabel)
                .put("storageUsedPercent", snap.storageUsedPercent)
                .put("freeStorageGb", snap.freeStorageGb)
                .put("ramUsedPercent", snap.ramUsedPercent)
                .put("freeRamMb", snap.freeRamMb)
                .put("userAppCount", snap.userAppCount)
                .put("apkCount", snap.apkCount)
                .put("sourceLabel", snap.sourceLabel)
            array.put(obj)
        }
        prefs.edit().putString(KEY_AUDIT_HISTORY, array.toString()).commit()
    }

    fun saveWidgetSnapshot(telemetry: DeviceTelemetry) {
        prefs.edit()
            .putBoolean(KEY_HAS_SNAPSHOT, telemetry.hasTelemetry)
            .putInt(KEY_HEALTH, telemetry.healthScore)
            .putString(KEY_FREE_GIB, telemetry.freeStorageGb.toString())
            .putString(KEY_TOTAL_GIB, telemetry.totalStorageGb.toString())
            .putInt(KEY_STORAGE_PCT, telemetry.storageUsedPercent)
            .putString(KEY_TEMP_RAW, telemetry.batteryTempC?.toString() ?: "")
            .putInt(KEY_RAM_PCT, telemetry.ramUsedPercent)
            .putLong(KEY_FREE_RAM_MB, telemetry.freeRamMb)
            .putLong(KEY_TOTAL_RAM_MB, telemetry.totalRamMb)
            .commit()
    }

    fun loadCachedTelemetrySnapshot(): DeviceTelemetry {
        val hasSnapshot = safeGetBoolean(KEY_HAS_SNAPSHOT, false)
        if (!hasSnapshot) return DeviceTelemetry(hasTelemetry = false)
        val freeGiB = safeGetString(KEY_FREE_GIB, null)?.toDoubleOrNull() ?: 0.0
        val totalGiB = safeGetString(KEY_TOTAL_GIB, null)?.toDoubleOrNull() ?: 0.0
        val tempC = safeGetString(KEY_TEMP_RAW, null)?.takeIf { it.isNotBlank() }?.toFloatOrNull()
        val totalRam = safeGetLong(KEY_TOTAL_RAM_MB, 0L)
        val freeRam = safeGetLong(KEY_FREE_RAM_MB, 0L)
        return DeviceTelemetry(
            hasTelemetry = totalGiB > 0.0 || totalRam > 0L,
            hasStorageTelemetry = totalGiB > 0.0,
            hasRamTelemetry = totalRam > 0L,
            hasBatteryTelemetry = tempC != null,
            healthScore = safeGetInt(KEY_HEALTH, 0),
            batteryTempC = tempC,
            freeStorageGb = freeGiB,
            totalStorageGb = totalGiB,
            usedStorageGb = (totalGiB - freeGiB).coerceAtLeast(0.0),
            storageUsedPercent = safeGetInt(KEY_STORAGE_PCT, 0),
            freeRamMb = freeRam,
            totalRamMb = totalRam,
            usedRamMb = (totalRam - freeRam).coerceAtLeast(0L),
            ramUsedPercent = safeGetInt(KEY_RAM_PCT, 0),
        )
    }

    companion object {
        private const val PREFS_NAME = "carex_local_prefs"
        private const val KEY_LANGUAGE = "language_code"
        private const val KEY_LAST_SCAN = "last_scan_time"
        private const val KEY_ALERTS_ENABLED = "optional_alerts_enabled"
        private const val KEY_SAF_TREE_URI = "saf_tree_uri"
        private const val KEY_SAF_TREE_LABEL = "saf_tree_label"
        private const val KEY_PINNED_APKS_JSON = "pinned_apk_keys_json"
        private const val KEY_PINNED_APKS_LEGACY = "pinned_apk_keys"
        private const val KEY_AUDIT_HISTORY = "audit_history_json"
        private const val KEY_HAS_SNAPSHOT = "widget_has_snapshot"
        private const val KEY_HEALTH = "widget_health"
        private const val KEY_FREE_GIB = "widget_free_gib"
        private const val KEY_TOTAL_GIB = "widget_total_gib"
        private const val KEY_STORAGE_PCT = "widget_storage_pct"
        private const val KEY_TEMP_RAW = "widget_temp_raw"
        private const val KEY_RAM_PCT = "widget_ram_pct"
        private const val KEY_FREE_RAM_MB = "widget_free_ram_mb"
        private const val KEY_TOTAL_RAM_MB = "widget_total_ram_mb"
        private const val MAX_HISTORY = 20
    }
}
