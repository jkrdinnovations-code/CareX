package com.jkrdinnovations.carex.data

enum class CareXTab {
    HOME,
    CLEAN,
    SCAN,
    BOOST,
    COOL,
}

sealed interface CareXRoute {
    data class Tab(val tab: CareXTab) : CareXRoute
    data object RunX : CareXRoute
    data object ReportX : CareXRoute
    data object ManageStorage : CareXRoute
    data object Menu : CareXRoute
    data object PrivacyPolicy : CareXRoute
    data object PermissionsGuide : CareXRoute
}

data class DeviceTelemetry(
    val hasTelemetry: Boolean = false,
    val hasStorageTelemetry: Boolean = false,
    val hasRamTelemetry: Boolean = false,
    val hasBatteryTelemetry: Boolean = false,
    val healthScore: Int = 0,
    val batteryTempC: Float? = null,
    val batteryLevel: Int = -1,
    val isCharging: Boolean = false,
    val batteryVoltageMv: Int = 0,
    val batteryHealthLabel: String = "Unavailable",
    val thermalStatusLabel: String = "Unavailable",
    val freeStorageGb: Double = 0.0,
    val totalStorageGb: Double = 0.0,
    val usedStorageGb: Double = 0.0,
    val storageUsedPercent: Int = 0,
    val freeRamMb: Long = 0L,
    val totalRamMb: Long = 0L,
    val usedRamMb: Long = 0L,
    val ramUsedPercent: Int = 0,
    val isLowMemory: Boolean = false,
    val ownCacheKb: Long = 0L,
    val deviceModel: String = "",
    val androidVersion: String = "",
    val lastSampledTimeLabel: String = "",
)

data class UserAppItem(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val isSystemAdjacent: Boolean = false,
)

data class ApkFileItem(
    val uriString: String,
    val displayName: String,
    val sizeBytes: Long,
    val isPinned: Boolean = false,
    val isChecked: Boolean = false, // STRICT SAFETY: Every APK always starts UNCHECKED
)

data class SafScanResult(
    val apks: List<ApkFileItem>,
    val accessRevoked: Boolean = false,
    val totalFileCount: Int = 0,
)

data class AuditSnapshot(
    val id: String,
    val timestampLabel: String,
    val storageUsedPercent: Int,
    val freeStorageGb: Double,
    val ramUsedPercent: Int,
    val freeRamMb: Long,
    val userAppCount: Int,
    val apkCount: Int,
    val sourceLabel: String,
)

enum class RunXStepStatus {
    PENDING,
    RUNNING,
    DONE,
}

data class RunXStepState(
    val id: String,
    val status: RunXStepStatus = RunXStepStatus.PENDING,
    val detail: String = "",
)

enum class AllInOneStatus {
    PENDING,
    RUNNING,
    OK,
    WARNING,
    FAULT,
}

data class AllInOneStepResult(
    val id: String,
    val title: String,
    val status: AllInOneStatus = AllInOneStatus.PENDING,
    val progress: Float = 0f,
    val summary: String = "",
    val causeDetail: String? = null,
)

data class CareXUiState(
    val showSplash: Boolean = true,
    val language: AppLanguage = AppLanguage.EN,
    val backStack: List<CareXRoute> = listOf(CareXRoute.Tab(CareXTab.HOME)),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val userApps: List<UserAppItem> = emptyList(),
    val hideSystemApps: Boolean = true,
    val isScanning: Boolean = false,
    val lastScanTimeLabel: String = "",
    val scanPassCount: Int = 4,
    val isRunXRunning: Boolean = false,
    val runXProgress: Float = 0f,
    val runXCompleted: Boolean = false,
    val runXSteps: List<RunXStepState> = emptyList(),
    val isAllInOneRunning: Boolean = false,
    val allInOneSteps: List<AllInOneStepResult> = emptyList(),
    val isClearingIssues: Boolean = false,
    val clearPhaseSteps: List<AllInOneStepResult> = emptyList(),
    val flaggedPackages: List<String> = emptyList(),
    val showAllInOneSheet: Boolean = false,
    val selectedSafUriString: String? = null,
    val selectedSafUriLabel: String? = null,
    val safTotalFilesCount: Int = 0,
    val apkFiles: List<ApkFileItem> = emptyList(),
    val isScanningApks: Boolean = false,
    val pinnedApkKeys: Set<String> = emptySet(),
    val auditHistory: List<AuditSnapshot> = emptyList(),
    val alertsEnabled: Boolean = false,
    val showBrandSheet: Boolean = false,
    val statusMessage: String? = null,
) {
    val currentRoute: CareXRoute
        get() = backStack.lastOrNull() ?: CareXRoute.Tab(CareXTab.HOME)

    val activeTab: CareXTab
        get() = (backStack.lastOrNull { it is CareXRoute.Tab } as? CareXRoute.Tab)?.tab ?: CareXTab.HOME
}
