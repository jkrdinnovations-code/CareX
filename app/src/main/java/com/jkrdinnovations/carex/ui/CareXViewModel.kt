package com.jkrdinnovations.carex.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jkrdinnovations.carex.data.AllInOneStatus
import com.jkrdinnovations.carex.data.AllInOneStepResult
import com.jkrdinnovations.carex.data.AppLanguage
import com.jkrdinnovations.carex.data.AuditSnapshot
import com.jkrdinnovations.carex.data.CareXNotifications
import com.jkrdinnovations.carex.data.CareXPrefs
import com.jkrdinnovations.carex.data.CareXRoute
import com.jkrdinnovations.carex.data.CareXTab
import com.jkrdinnovations.carex.data.CareXUiState
import com.jkrdinnovations.carex.data.DeviceTelemetryRepository
import com.jkrdinnovations.carex.data.RunXStepState
import com.jkrdinnovations.carex.data.RunXStepStatus
import com.jkrdinnovations.carex.data.TelemetryFormat
import com.jkrdinnovations.carex.data.UserAppItem
import com.jkrdinnovations.carex.data.stringsFor
import com.jkrdinnovations.carex.widget.WidgetXGlanceWidget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class CareXViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext: Context = application.applicationContext
    private val prefs = CareXPrefs(appContext)
    private val repository = DeviceTelemetryRepository(appContext)

    private val _uiState = MutableStateFlow(
        CareXUiState(
            language = prefs.getLanguage(),
            lastScanTimeLabel = prefs.getLastScanTime(),
            telemetry = prefs.loadCachedTelemetrySnapshot(),
            hideSystemApps = true,
            auditHistory = prefs.getAuditHistory(),
            alertsEnabled = prefs.getAlertsEnabled() && CareXNotifications.hasNotificationPermission(appContext),
        ),
    )
    val uiState: StateFlow<CareXUiState> = _uiState.asStateFlow()

    private var runXJob: Job? = null
    private var allInOneJob: Job? = null
    private var clearIssuesJob: Job? = null

    init {
        refreshTelemetry(showToast = false)
        loadApps()
    }

    /**
     * Reconciles OS-level runtime state on ON_RESUME:
     * - Syncs Optional Health Alerts switch with actual POST_NOTIFICATIONS permission.
     * - Refreshes telemetry without resetting values to zero.
     */
    fun reconcileRuntimeState() {
        val osGranted = CareXNotifications.hasNotificationPermission(appContext)
        val storedAlerts = prefs.getAlertsEnabled()
        if (storedAlerts && !osGranted) {
            prefs.setAlertsEnabled(false)
            _uiState.update { it.copy(alertsEnabled = false) }
        } else {
            _uiState.update { it.copy(alertsEnabled = storedAlerts && osGranted) }
        }
        refreshTelemetry(showToast = false)
    }

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun setLanguage(language: AppLanguage) {
        prefs.setLanguage(language) // synchronous commit() before Widget X updateAll()
        _uiState.update { it.copy(language = language) }
        viewModelScope.launch(Dispatchers.IO) {
            WidgetXGlanceWidget.updateAllNow(appContext)
        }
    }

    fun setAlertsEnabled(enabled: Boolean) {
        val actuallyAllowed = if (enabled) CareXNotifications.hasNotificationPermission(appContext) else false
        val finalEnabled = enabled && actuallyAllowed
        prefs.setAlertsEnabled(finalEnabled)
        _uiState.update { it.copy(alertsEnabled = finalEnabled) }
        val strings = stringsFor(_uiState.value.language)
        if (finalEnabled) {
            CareXNotifications.postAlertsEnabledConfirmation(
                context = appContext,
                title = strings.appName,
                body = strings.menuAlertsEnabledToast,
            )
            showStatusMessage(strings.menuAlertsEnabledToast)
        } else if (enabled) {
            showStatusMessage(strings.menuAlertsDeniedToast)
        } else {
            showStatusMessage(strings.menuAlertsDisabledToast)
        }
    }

    fun selectTab(tab: CareXTab) {
        val changed = _uiState.value.currentRoute != CareXRoute.Tab(tab)
        _uiState.update { state ->
            val target = CareXRoute.Tab(tab)
            if (state.currentRoute == target) state
            else state.copy(
                backStack = listOf(CareXRoute.Tab(CareXTab.HOME)).let { base ->
                    if (tab == CareXTab.HOME) base else base + target
                },
            )
        }
        if (changed) {
            refreshTelemetry(showToast = false)
            if (tab == CareXTab.SCAN || tab == CareXTab.BOOST) {
                loadApps()
            }
        }
    }

    fun openRoute(route: CareXRoute) {
        _uiState.update { state ->
            if (state.currentRoute == route) state
            else state.copy(backStack = state.backStack + route)
        }
    }

    /**
     * Deterministic back-stack reset for Widget X deep-links:
     * System Back from Report X, Run X, or any tab launched via Widget X ALWAYS returns cleanly to Home X.
     */
    fun navigateFromWidget(destination: String) {
        dismissSplash()
        val home = CareXRoute.Tab(CareXTab.HOME)
        when (destination) {
            WidgetXGlanceWidget.DEST_HOME -> {
                _uiState.update { it.copy(backStack = listOf(home), showBrandSheet = false) }
            }
            WidgetXGlanceWidget.DEST_CLEAN -> {
                _uiState.update { it.copy(backStack = listOf(home, CareXRoute.Tab(CareXTab.CLEAN)), showBrandSheet = false) }
            }
            WidgetXGlanceWidget.DEST_SCAN -> {
                _uiState.update { it.copy(backStack = listOf(home, CareXRoute.Tab(CareXTab.SCAN)), showBrandSheet = false) }
            }
            WidgetXGlanceWidget.DEST_BOOST -> {
                _uiState.update { it.copy(backStack = listOf(home, CareXRoute.Tab(CareXTab.BOOST)), showBrandSheet = false) }
            }
            WidgetXGlanceWidget.DEST_COOL -> {
                _uiState.update { it.copy(backStack = listOf(home, CareXRoute.Tab(CareXTab.COOL)), showBrandSheet = false) }
            }
            WidgetXGlanceWidget.DEST_REPORT -> {
                _uiState.update { it.copy(backStack = listOf(home, CareXRoute.ReportX), showBrandSheet = false) }
            }
            WidgetXGlanceWidget.DEST_RUN_X -> {
                _uiState.update { it.copy(backStack = listOf(home, CareXRoute.RunX), showBrandSheet = false) }
                startRunX()
            }
        }
    }

    fun openRunXAndStart() {
        openRoute(CareXRoute.RunX)
        startRunX()
    }

    fun finishRunXToHome() {
        _uiState.update { state ->
            state.copy(backStack = listOf(CareXRoute.Tab(CareXTab.HOME)))
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value
        if (current.showAllInOneSheet) {
            _uiState.update { it.copy(showAllInOneSheet = false) }
            return true
        }
        if (current.showBrandSheet) {
            _uiState.update { it.copy(showBrandSheet = false) }
            return true
        }
        return if (current.backStack.size > 1) {
            _uiState.update { it.copy(backStack = it.backStack.dropLast(1)) }
            true
        } else {
            false
        }
    }

    fun setShowBrandSheet(show: Boolean) {
        _uiState.update { it.copy(showBrandSheet = show) }
    }

    fun setShowAllInOneSheet(show: Boolean) {
        _uiState.update { it.copy(showAllInOneSheet = show) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun refreshTelemetry(showToast: Boolean = true) {
        viewModelScope.launch {
            val fresh = withContext(Dispatchers.IO) {
                val read = repository.readTelemetry()
                prefs.saveWidgetSnapshot(read)
                WidgetXGlanceWidget.updateAllNow(appContext)
                read
            }
            _uiState.update { state ->
                val strings = stringsFor(state.language)
                state.copy(
                    telemetry = if (fresh.hasTelemetry) fresh else state.telemetry,
                    statusMessage = if (showToast) strings.refreshed else state.statusMessage,
                )
            }
        }
    }

    fun loadApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) { repository.loadUserApps(hideSystemApps = true) }
            _uiState.update { it.copy(userApps = apps) }
        }
    }

    fun clearLocalCache() {
        viewModelScope.launch {
            val currentKb = _uiState.value.telemetry.ownCacheKb
            val fresh = withContext(Dispatchers.IO) {
                val clearedKb = if (currentKb > 0L) repository.clearOwnCache() else 0L
                val read = repository.readTelemetry()
                prefs.saveWidgetSnapshot(read)
                WidgetXGlanceWidget.updateAllNow(appContext)
                read to clearedKb
            }
            _uiState.update { state ->
                val strings = stringsFor(state.language)
                val (read, clearedKb) = fresh
                val statusMsg = when {
                    currentKb <= 0L && read.ownCacheKb <= 0L -> strings.cleanCacheEmpty
                    read.ownCacheKb <= 0L -> "Cleared $clearedKb KiB • 0 KiB remaining • Cookies untouched"
                    else -> "Cleared $clearedKb KiB • ${read.ownCacheKb} KiB remaining • Cookies untouched"
                }
                state.copy(
                    telemetry = if (read.hasTelemetry) read else state.telemetry,
                    statusMessage = statusMsg,
                )
            }
        }
    }

    fun runLocalScan() {
        if (_uiState.value.isScanning) return
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            delay(800L)
            val apps = withContext(Dispatchers.IO) { repository.loadUserApps(hideSystemApps = true) }
            val fresh = withContext(Dispatchers.IO) { repository.readTelemetry() }
            val stamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            prefs.setLastScanTime(stamp)
            prefs.saveWidgetSnapshot(fresh)
            WidgetXGlanceWidget.updateAllNow(appContext)
            _uiState.update { state ->
                state.copy(
                    isScanning = false,
                    userApps = apps,
                    telemetry = if (fresh.hasTelemetry) fresh else state.telemetry,
                    lastScanTimeLabel = stamp,
                    statusMessage = stringsFor(state.language).scanProtected,
                )
            }
        }
    }

    fun saveManualAuditSnapshot() {
        recordAuditSnapshot(source = "Report X Audit")
        showStatusMessage(stringsFor(_uiState.value.language).reportSnapshotSaved)
    }

    private fun recordAuditSnapshot(source: String) {
        val current = _uiState.value
        val timestamp = SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()).format(Date())
        val snapshot = AuditSnapshot(
            id = UUID.randomUUID().toString(),
            timestampLabel = timestamp,
            storageUsedPercent = current.telemetry.storageUsedPercent,
            freeStorageGb = current.telemetry.freeStorageGb,
            ramUsedPercent = current.telemetry.ramUsedPercent,
            freeRamMb = current.telemetry.freeRamMb,
            userAppCount = current.userApps.size,
            apkCount = 0,
            sourceLabel = source,
        )
        val updated = (listOf(snapshot) + current.auditHistory).take(20)
        prefs.saveAuditHistory(updated)
        _uiState.update { it.copy(auditHistory = updated) }
    }

    /**
     * Strict read-only sequential Run X pipeline:
     * Scan X -> Clean X -> Cool X -> Boost X -> Final Success.
     * ZERO delete actions, ZERO auto-cleanup, ZERO automatic file deletion.
     */
    fun startRunX() {
        runXJob?.cancel()
        runXJob = viewModelScope.launch {
            val initialSteps = listOf(
                RunXStepState("scan", RunXStepStatus.PENDING),
                RunXStepState("clean", RunXStepStatus.PENDING),
                RunXStepState("cool", RunXStepStatus.PENDING),
                RunXStepState("boost", RunXStepStatus.PENDING),
            )
            _uiState.update {
                it.copy(
                    isRunXRunning = true,
                    runXCompleted = false,
                    runXProgress = 0.05f,
                    runXSteps = initialSteps,
                )
            }

            // Step 1: Scan X (read-only user-app hygiene check)
            updateRunXStep(0, RunXStepStatus.RUNNING, "", 0.15f)
            val apps = withContext(Dispatchers.IO) { repository.loadUserApps(hideSystemApps = true) }
            val flaggedCount = apps.count { it.isSystemAdjacent }
            delay(450L)
            updateRunXStep(0, RunXStepStatus.DONE, "${apps.size} user apps checked • $flaggedCount flagged", 0.30f)

            // Step 2: Clean X (strict read-only storage review; zero auto-delete)
            updateRunXStep(1, RunXStepStatus.RUNNING, "", 0.45f)
            val t1 = withContext(Dispatchers.IO) { repository.readTelemetry() }
            delay(450L)
            updateRunXStep(
                1,
                RunXStepStatus.DONE,
                if (t1.hasStorageTelemetry) {
                    "${TelemetryFormat.formatGiB(t1.freeStorageGb, true)} free • 0 files deleted"
                } else {
                    "Storage Unavailable • 0 files deleted"
                },
                0.55f,
            )

            // Step 3: Cool X (read-only BatteryManager & PowerManager thermal reading)
            updateRunXStep(2, RunXStepStatus.RUNNING, "", 0.70f)
            delay(450L)
            val tempText = if (t1.batteryTempC != null) {
                "${TelemetryFormat.formatTempC(t1.batteryTempC)} • ${t1.batteryHealthLabel} • Thermal: ${t1.thermalStatusLabel}"
            } else {
                "Unavailable • Thermal: ${t1.thermalStatusLabel}"
            }
            updateRunXStep(2, RunXStepStatus.DONE, tempText, 0.80f)

            // Step 4: Boost X (read-only ActivityManager RAM snapshot)
            updateRunXStep(3, RunXStepStatus.RUNNING, "", 0.92f)
            val t2 = withContext(Dispatchers.IO) { repository.readTelemetry() }
            delay(450L)
            val stamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            prefs.setLastScanTime(stamp)
            prefs.saveWidgetSnapshot(t2)
            WidgetXGlanceWidget.updateAllNow(appContext)
            updateRunXStep(
                3,
                RunXStepStatus.DONE,
                if (t2.hasRamTelemetry) {
                    val lowMemTag = if (t2.isLowMemory) " • Low Memory" else ""
                    "${t2.freeRamMb} MiB free (${t2.ramUsedPercent}% used)$lowMemTag"
                } else {
                    "RAM Unavailable"
                },
                1f,
            )

            _uiState.update { state ->
                state.copy(
                    telemetry = if (t2.hasTelemetry) t2 else state.telemetry,
                    userApps = apps,
                    lastScanTimeLabel = stamp,
                    isRunXRunning = false,
                    runXCompleted = true,
                    runXProgress = 1f,
                )
            }
            recordAuditSnapshot(source = "Run X Pipeline")
        }
    }

    private fun updateRunXStep(
        index: Int,
        status: RunXStepStatus,
        detail: String,
        progress: Float,
    ) {
        _uiState.update { state ->
            val updated = state.runXSteps.toMutableList()
            if (index in updated.indices) {
                updated[index] = updated[index].copy(status = status, detail = detail)
            }
            state.copy(runXSteps = updated, runXProgress = progress)
        }
    }

    /**
     * Home X Phase 1 — Live 4-Step Audit (strictly real device telemetry, zero SAF, zero fake kills/detections):
     * 1. Clean X (StatFs storage + ownCacheKb)
     * 2. Scan X (local user-app & permission hygiene; real flagged package names only)
     * 3. Boost X (ActivityManager RAM snapshot only)
     * 4. Cool X (BatteryManager °C, charging state, voltage & health check)
     */
    fun startAllInOneCheck() {
        if (_uiState.value.isAllInOneRunning || _uiState.value.isClearingIssues) return
        allInOneJob?.cancel()
        clearIssuesJob?.cancel()
        allInOneJob = viewModelScope.launch {
            val strings = stringsFor(_uiState.value.language)
            val initial = listOf(
                AllInOneStepResult("clean", strings.tabClean, AllInOneStatus.PENDING, 0f),
                AllInOneStepResult("scan", strings.tabScan, AllInOneStatus.PENDING, 0f),
                AllInOneStepResult("boost", strings.tabBoost, AllInOneStatus.PENDING, 0f),
                AllInOneStepResult("cool", strings.tabCool, AllInOneStatus.PENDING, 0f),
            )
            _uiState.update {
                it.copy(
                    isAllInOneRunning = true,
                    isClearingIssues = false,
                    clearPhaseSteps = emptyList(),
                    flaggedPackages = emptyList(),
                    showAllInOneSheet = false,
                    allInOneSteps = initial,
                )
            }

            // Step 1: Clean X (StatFs storage + ownCacheKb — zero SAF)
            updateAllInOneStep(0, AllInOneStatus.RUNNING, 0.35f, "Reading StatFs & cache…", null)
            delay(300L)
            val cleanEval = withContext(Dispatchers.IO) {
                val t = repository.readTelemetry()
                val freeStr = TelemetryFormat.formatGiB(t.freeStorageGb, t.hasStorageTelemetry)
                val pctStr = TelemetryFormat.formatPercent(t.storageUsedPercent, t.hasStorageTelemetry)
                val causes = mutableListOf<String>()
                var status = AllInOneStatus.OK

                if (!t.hasStorageTelemetry) {
                    status = AllInOneStatus.FAULT
                    causes.add("StatFs storage reading is unavailable.")
                } else if (t.storageUsedPercent >= 85) {
                    status = AllInOneStatus.WARNING
                    causes.add("Storage is $pctStr used ($freeStr free).")
                }
                if (t.ownCacheKb > 0L) {
                    if (status == AllInOneStatus.OK) status = AllInOneStatus.WARNING
                    causes.add("${t.ownCacheKb} KiB temporary local cache can be cleared (cookies untouched).")
                }

                val cacheText = "${t.ownCacheKb} KiB cache"
                val storageSummary = if (t.hasStorageTelemetry) "$freeStr free ($pctStr)" else "Storage Unavailable"
                Triple(
                    t,
                    status,
                    "$storageSummary • $cacheText",
                ) to causes.takeIf { it.isNotEmpty() }?.joinToString(" ")
            }
            val tClean = cleanEval.first.first
            val cleanStatus = cleanEval.first.second
            val cleanSummary = cleanEval.first.third
            val cleanCause = cleanEval.second
            updateAllInOneStep(0, cleanStatus, 1f, cleanSummary, cleanCause)

            // Step 2: Scan X (local user-app & permission hygiene check)
            updateAllInOneStep(1, AllInOneStatus.RUNNING, 0.35f, "Inspecting launcher apps…", null)
            delay(300L)
            val scanEval: Pair<Triple<List<UserAppItem>, AllInOneStatus, String>, Pair<List<String>, String?>> =
                withContext(Dispatchers.IO) {
                    try {
                        val apps = repository.loadUserApps(hideSystemApps = true)
                        val primaryCount = apps.count { !it.isSystemAdjacent }
                        val flagged = apps.filter { it.isSystemAdjacent }
                        val flaggedPkgs = flagged.map { it.packageName }
                        if (flagged.isNotEmpty()) {
                            val names = flaggedPkgs.take(3).joinToString(", ")
                            val extra = if (flaggedPkgs.size > 3) " (+${flaggedPkgs.size - 3} more)" else ""
                            Triple(
                                apps,
                                AllInOneStatus.WARNING,
                                "$primaryCount user apps • ${flaggedPkgs.size} flagged",
                            ) to (flaggedPkgs to "System-adjacent package(s): $names$extra. No virus DB used; use App Info or Play Protect.")
                        } else {
                            Triple(
                                apps,
                                AllInOneStatus.OK,
                                "$primaryCount user apps • 0 flagged",
                            ) to (emptyList<String>() to null)
                        }
                    } catch (e: Exception) {
                        Triple(
                            emptyList<UserAppItem>(),
                            AllInOneStatus.FAULT,
                            "PackageManager query failed",
                        ) to (emptyList<String>() to (e.message ?: "Unable to read launcher apps via PackageManager."))
                    }
                }
            val scannedApps = scanEval.first.first
            val scanStatus = scanEval.first.second
            val scanSummary = scanEval.first.third
            val flaggedPackages = scanEval.second.first
            val scanCause = scanEval.second.second
            updateAllInOneStep(1, scanStatus, 1f, scanSummary, scanCause)

            // Step 3: Boost X (ActivityManager RAM snapshot only — no fake kill/boost)
            updateAllInOneStep(2, AllInOneStatus.RUNNING, 0.35f, "Taking ActivityManager snapshot…", null)
            delay(300L)
            val tBoost = withContext(Dispatchers.IO) { repository.readTelemetry() }
            val boostStatus: AllInOneStatus
            val boostSummary: String
            val boostCause: String?
            if (!tBoost.hasRamTelemetry) {
                boostStatus = AllInOneStatus.FAULT
                boostSummary = "RAM Unavailable"
                boostCause = "ActivityManager.getMemoryInfo returned unavailable RAM data."
            } else if (tBoost.isLowMemory || tBoost.ramUsedPercent >= 85) {
                boostStatus = AllInOneStatus.WARNING
                val lowMemLabel = if (tBoost.isLowMemory) " • Low Memory" else ""
                boostSummary = "${tBoost.freeRamMb} MiB free / ${tBoost.totalRamMb} MiB (${tBoost.ramUsedPercent}%)$lowMemLabel"
                boostCause = if (tBoost.isLowMemory) {
                    "System reports lowMemory=true (${tBoost.ramUsedPercent}% used; snapshot only, no apps killed)."
                } else {
                    "RAM load is ${tBoost.ramUsedPercent}% (snapshot only; no background apps force-killed)."
                }
            } else {
                boostStatus = AllInOneStatus.OK
                boostSummary = "${tBoost.freeRamMb} MiB free / ${tBoost.totalRamMb} MiB (${tBoost.ramUsedPercent}%)"
                boostCause = null
            }
            updateAllInOneStep(2, boostStatus, 1f, boostSummary, boostCause)

            // Step 4: Cool X (BatteryManager °C, charging, voltage & PowerManager thermal status)
            updateAllInOneStep(3, AllInOneStatus.RUNNING, 0.35f, "Reading Battery & Thermal sensors…", null)
            delay(300L)
            val temp = tBoost.batteryTempC
            val powerLabel = if (!tBoost.hasBatteryTelemetry) "Unavailable" else if (tBoost.isCharging) "Charging" else "On battery"
            val voltageText = if (tBoost.batteryVoltageMv > 0) "${tBoost.batteryVoltageMv} mV" else "Unavailable"
            val thermalLabel = tBoost.thermalStatusLabel
            val thermalElevated = thermalLabel == "Moderate" || thermalLabel == "Severe" ||
                thermalLabel == "Critical" || thermalLabel == "Emergency" || thermalLabel == "Shutdown"
            val coolStatus: AllInOneStatus
            val coolSummary: String
            val coolCause: String?
            when {
                temp == null -> {
                    coolStatus = if (thermalElevated) AllInOneStatus.WARNING else AllInOneStatus.FAULT
                    coolSummary = "Unavailable • $powerLabel • Thermal: $thermalLabel"
                    coolCause = if (thermalElevated) {
                        "Battery temp unavailable; PowerManager reports thermal status: $thermalLabel."
                    } else {
                        "BatteryManager returned no temperature reading (Thermal: $thermalLabel)."
                    }
                }
                temp >= 40f || thermalElevated || tBoost.batteryHealthLabel == "Overheat" || tBoost.batteryHealthLabel == "Over Voltage" -> {
                    coolStatus = AllInOneStatus.WARNING
                    coolSummary = "${TelemetryFormat.formatTempC(temp)} • $powerLabel • $voltageText • $thermalLabel"
                    coolCause = "Battery at ${TelemetryFormat.formatTempC(temp)} (${tBoost.batteryHealthLabel}, Thermal: $thermalLabel, $powerLabel) — rest advised."
                }
                temp >= 35f -> {
                    coolStatus = AllInOneStatus.WARNING
                    coolSummary = "${TelemetryFormat.formatTempC(temp)} • $powerLabel • $voltageText • $thermalLabel"
                    coolCause = "Slightly elevated battery temperature (${TelemetryFormat.formatTempC(temp)}, Thermal: $thermalLabel, $powerLabel)."
                }
                else -> {
                    coolStatus = AllInOneStatus.OK
                    coolSummary = "${TelemetryFormat.formatTempC(temp)} • $powerLabel • $voltageText • $thermalLabel"
                    coolCause = null
                }
            }
            updateAllInOneStep(3, coolStatus, 1f, coolSummary, coolCause)

            val stamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            withContext(Dispatchers.IO) {
                prefs.setLastScanTime(stamp)
                prefs.saveWidgetSnapshot(tBoost)
                WidgetXGlanceWidget.updateAllNow(appContext)
            }

            _uiState.update { state ->
                state.copy(
                    telemetry = if (tBoost.hasTelemetry) tBoost else if (tClean.hasTelemetry) tClean else state.telemetry,
                    userApps = if (scannedApps.isNotEmpty()) scannedApps else state.userApps,
                    flaggedPackages = flaggedPackages,
                    lastScanTimeLabel = stamp,
                    isAllInOneRunning = false,
                    showAllInOneSheet = true,
                )
            }
            recordAuditSnapshot(source = "All-in-One Audit")
        }
    }

    /**
     * Home X Phase 2 — Sequential Clear (strictly real actions only, zero ads/paywalls/fake kills):
     * 1. Clear ownCacheKb (cookies & WebView storage explicitly untouched)
     * 2. Android Storage Settings shortcut ready
     * 3. App Info shortcut for flagged packages (if any)
     * 4. Live telemetry re-check (StatFs, ActivityManager, BatteryManager)
     */
    fun startClearIssuesPhase() {
        if (_uiState.value.isAllInOneRunning || _uiState.value.isClearingIssues) return
        clearIssuesJob?.cancel()
        clearIssuesJob = viewModelScope.launch {
            val flagged = _uiState.value.flaggedPackages
            val initial = listOf(
                AllInOneStepResult("clear_cache", "Local Cache", AllInOneStatus.PENDING, 0f),
                AllInOneStepResult("storage_shortcut", "Storage Settings", AllInOneStatus.PENDING, 0f),
                AllInOneStepResult("app_info", "Flagged App Info", AllInOneStatus.PENDING, 0f),
                AllInOneStepResult("recheck", "Live Re-check", AllInOneStatus.PENDING, 0f),
            )
            _uiState.update {
                it.copy(
                    isClearingIssues = true,
                    showAllInOneSheet = false,
                    clearPhaseSteps = initial,
                )
            }

            // 1. Clear ownCacheKb (cacheDir + codeCacheDir only; cookies untouched) and verify post-clear size
            updateClearPhaseStep(0, AllInOneStatus.RUNNING, 0.4f, "Clearing local cache (cookies safe)…", null)
            delay(280L)
            val (cacheClearedKb, remainingKb) = withContext(Dispatchers.IO) {
                val cleared = if (_uiState.value.telemetry.ownCacheKb > 0L) repository.clearOwnCache() else 0L
                val afterRead = repository.readTelemetry()
                cleared to afterRead.ownCacheKb
            }
            val cacheSummary = when {
                cacheClearedKb > 0L && remainingKb <= 0L -> "Cleared $cacheClearedKb KiB • 0 KiB remaining • Cookies untouched"
                cacheClearedKb > 0L -> "Cleared $cacheClearedKb KiB • $remainingKb KiB remaining • Cookies untouched"
                remainingKb <= 0L -> "0 KiB cache • Cookies untouched"
                else -> "$remainingKb KiB cache remaining • Cookies untouched"
            }
            updateClearPhaseStep(0, AllInOneStatus.OK, 1f, cacheSummary, null)

            // 2. Android Storage Settings shortcut
            updateClearPhaseStep(1, AllInOneStatus.RUNNING, 0.5f, "Preparing OS shortcut…", null)
            delay(240L)
            updateClearPhaseStep(
                1,
                AllInOneStatus.OK,
                1f,
                "Tap to open Android Storage Settings",
                null,
            )

            // 3. App Info shortcut for flagged packages
            updateClearPhaseStep(2, AllInOneStatus.RUNNING, 0.5f, "Checking flagged packages…", null)
            delay(240L)
            if (flagged.isNotEmpty()) {
                updateClearPhaseStep(
                    2,
                    AllInOneStatus.WARNING,
                    1f,
                    "${flagged.size} flagged • Tap App Info (${flagged.first()})",
                    "Review or uninstall manually via OS App Info.",
                )
            } else {
                updateClearPhaseStep(
                    2,
                    AllInOneStatus.OK,
                    1f,
                    "0 flagged packages",
                    null,
                )
            }

            // 4. Live re-check of real device telemetry
            updateClearPhaseStep(3, AllInOneStatus.RUNNING, 0.4f, "Re-reading live sensors…", null)
            delay(280L)
            val fresh = withContext(Dispatchers.IO) {
                val read = repository.readTelemetry()
                prefs.saveWidgetSnapshot(read)
                WidgetXGlanceWidget.updateAllNow(appContext)
                read
            }
            val freeStr = TelemetryFormat.formatGiB(fresh.freeStorageGb, fresh.hasStorageTelemetry)
            val ramStr = TelemetryFormat.formatPercent(fresh.ramUsedPercent, fresh.hasRamTelemetry)
            val tempStr = TelemetryFormat.formatTempC(fresh.batteryTempC)
            val recheckSummary = "$freeStr free • RAM $ramStr • $tempStr"
            updateClearPhaseStep(3, AllInOneStatus.OK, 1f, recheckSummary, null)

            val stamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            _uiState.update { state ->
                state.copy(
                    telemetry = if (fresh.hasTelemetry) fresh else state.telemetry,
                    lastScanTimeLabel = stamp,
                    isClearingIssues = false,
                    statusMessage = "Clear phase complete • Cookies untouched",
                )
            }
            recordAuditSnapshot(source = "Clear Issues Re-check")
        }
    }

    private fun updateAllInOneStep(
        index: Int,
        status: AllInOneStatus,
        progress: Float,
        summary: String,
        causeDetail: String?,
    ) {
        _uiState.update { state ->
            val updated = state.allInOneSteps.toMutableList()
            if (index in updated.indices) {
                updated[index] = updated[index].copy(
                    status = status,
                    progress = progress,
                    summary = summary,
                    causeDetail = causeDetail,
                )
            }
            state.copy(allInOneSteps = updated)
        }
    }

    private fun updateClearPhaseStep(
        index: Int,
        status: AllInOneStatus,
        progress: Float,
        summary: String,
        causeDetail: String?,
    ) {
        _uiState.update { state ->
            val updated = state.clearPhaseSteps.toMutableList()
            if (index in updated.indices) {
                updated[index] = updated[index].copy(
                    status = status,
                    progress = progress,
                    summary = summary,
                    causeDetail = causeDetail,
                )
            }
            state.copy(clearPhaseSteps = updated)
        }
    }
}
