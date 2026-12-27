package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CareXRoute
import com.example.data.CareXTab
import com.example.data.stringsFor
import com.example.ui.CareXViewModel
import com.example.ui.components.CareXBackground
import com.example.ui.components.CareXBottomBar
import com.example.ui.components.GlobalHeader
import com.example.ui.components.HeroArtworkBanner
import com.example.ui.screens.BoostXScreen
import com.example.ui.screens.CleanXScreen
import com.example.ui.screens.CoolXScreen
import com.example.ui.screens.HomeXScreen
import com.example.ui.screens.ManageStorageScreen
import com.example.ui.screens.MenuScreen
import com.example.ui.screens.PermissionsGuideScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ReportXScreen
import com.example.ui.screens.RunXScreen
import com.example.ui.screens.ScanXScreen
import com.example.ui.screens.SplashOverlay
import com.example.ui.theme.CareXTheme
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlueElevated
import com.example.ui.theme.TextPrimary
import com.example.widget.WidgetXGlanceWidget

class MainActivity : ComponentActivity() {

    private val viewModel: CareXViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NavyDeep.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(NavyDeep.toArgb()),
        )
        handleLaunchIntent(intent)

        setContent {
            CareXTheme {
                CareXApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(intent: Intent?) {
        val dest = intent?.getStringExtra(WidgetXGlanceWidget.EXTRA_WIDGET_DEST)
            ?: intent?.data?.takeIf { it.scheme == "carex" && it.host == "widget" }?.lastPathSegment
            ?: return
        viewModel.navigateFromWidget(dest)
        // Clear extra so configuration changes do not replay deep-link reset
        intent?.removeExtra(WidgetXGlanceWidget.EXTRA_WIDGET_DEST)
    }
}

@Composable
private fun CareXApp(viewModel: CareXViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { stringsFor(state.language) }
    val layoutDirection = if (state.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Reconcile Optional Health Alerts switch & live telemetry whenever user returns from OS Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.reconcileRuntimeState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Clean back-stack handling for sub-screens and non-home tabs
    val canPop = state.showBrandSheet || state.backStack.size > 1
    BackHandler(enabled = canPop && !state.showSplash) {
        viewModel.navigateBack()
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Crossfade(targetState = state.showSplash, label = "splashFade") { showSplash ->
            if (showSplash) {
                SplashOverlay(onFinished = viewModel::dismissSplash)
            } else {
                CareXBackground {
                    val isSubScreen = state.currentRoute !is CareXRoute.Tab

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = RoyalBlueElevated,
                                    contentColor = TextPrimary,
                                    actionColor = GoldBright,
                                )
                            }
                        },
                        topBar = {
                            GlobalHeader(
                                strings = strings,
                                currentLanguage = state.language,
                                showBackButton = isSubScreen,
                                onBackClick = { viewModel.navigateBack() },
                                onLanguageSelected = viewModel::setLanguage,
                                onMenuClick = { viewModel.openRoute(CareXRoute.Menu) },
                                modifier = Modifier.statusBarsPadding(),
                            )
                        },
                        bottomBar = {
                            CareXBottomBar(
                                activeTab = state.activeTab,
                                isOnSubScreen = isSubScreen,
                                strings = strings,
                                onTabSelected = { tab -> viewModel.selectTab(tab) },
                            )
                        },
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            HeroArtworkBanner(contentDescription = strings.appName)

                            Box(modifier = Modifier.weight(1f)) {
                                AnimatedContent(
                                    targetState = state.currentRoute,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "routeTransition",
                                ) { route ->
                                    when (route) {
                                        is CareXRoute.Tab -> when (route.tab) {
                                            CareXTab.HOME -> HomeXScreen(
                                                isAllInOneRunning = state.isAllInOneRunning,
                                                allInOneSteps = state.allInOneSteps,
                                                isClearingIssues = state.isClearingIssues,
                                                clearPhaseSteps = state.clearPhaseSteps,
                                                flaggedPackages = state.flaggedPackages,
                                                showSummarySheet = state.showAllInOneSheet,
                                                strings = strings,
                                                onRunAllInOne = viewModel::startAllInOneCheck,
                                                onRunClearIssues = viewModel::startClearIssuesPhase,
                                                onShowSummarySheetChange = viewModel::setShowAllInOneSheet,
                                                onOpenReportX = { viewModel.openRoute(CareXRoute.ReportX) },
                                            )
                                            CareXTab.CLEAN -> CleanXScreen(
                                                telemetry = state.telemetry,
                                                strings = strings,
                                                onClearOwnCache = { viewModel.clearLocalCache() },
                                            )
                                            CareXTab.SCAN -> ScanXScreen(
                                                userApps = state.userApps,
                                                isScanning = state.isScanning,
                                                lastScanTimeLabel = state.lastScanTimeLabel,
                                                strings = strings,
                                                onRunLocalScan = { viewModel.runLocalScan() },
                                            )
                                            CareXTab.BOOST -> BoostXScreen(
                                                telemetry = state.telemetry,
                                                userApps = state.userApps,
                                                strings = strings,
                                                onRefreshMemory = {
                                                    viewModel.refreshTelemetry(showToast = false)
                                                    viewModel.showStatusMessage(strings.boostDoneMessage)
                                                },
                                            )
                                            CareXTab.COOL -> CoolXScreen(
                                                telemetry = state.telemetry,
                                                strings = strings,
                                                onActivateThermalGuide = {
                                                    viewModel.refreshTelemetry(showToast = false)
                                                    viewModel.showStatusMessage(strings.coolDoneMessage)
                                                },
                                            )
                                        }
                                        CareXRoute.RunX -> RunXScreen(
                                            isRunning = state.isRunXRunning,
                                            completed = state.runXCompleted,
                                            progress = state.runXProgress,
                                            steps = state.runXSteps,
                                            strings = strings,
                                            onStartAgain = { viewModel.startRunX() },
                                            onDoneToHome = { viewModel.finishRunXToHome() },
                                        )
                                        CareXRoute.ReportX -> ReportXScreen(
                                            telemetry = state.telemetry,
                                            userAppsCount = state.userApps.size,
                                            auditHistory = state.auditHistory,
                                            strings = strings,
                                            onOpenManageStorage = { viewModel.openRoute(CareXRoute.ManageStorage) },
                                            onSaveSnapshot = { viewModel.saveManualAuditSnapshot() },
                                        )
                                        CareXRoute.ManageStorage -> ManageStorageScreen(
                                            telemetry = state.telemetry,
                                            userApps = state.userApps,
                                            strings = strings,
                                            onClearOwnCache = { viewModel.clearLocalCache() },
                                        )
                                        CareXRoute.Menu -> MenuScreen(
                                            currentLanguage = state.language,
                                            strings = strings,
                                            alertsEnabled = state.alertsEnabled,
                                            showBrandSheet = state.showBrandSheet,
                                            onLanguageSelected = viewModel::setLanguage,
                                            onAlertsToggle = viewModel::setAlertsEnabled,
                                            onAlertsDenied = { viewModel.showStatusMessage(strings.menuAlertsDeniedToast) },
                                            onOpenReportX = { viewModel.openRoute(CareXRoute.ReportX) },
                                            onOpenPrivacyPolicy = { viewModel.openRoute(CareXRoute.PrivacyPolicy) },
                                            onOpenPermissionsGuide = { viewModel.openRoute(CareXRoute.PermissionsGuide) },
                                            onShowBrandSheetChange = viewModel::setShowBrandSheet,
                                        )
                                        CareXRoute.PrivacyPolicy -> PrivacyPolicyScreen(strings = strings)
                                        CareXRoute.PermissionsGuide -> PermissionsGuideScreen(
                                            strings = strings,
                                            onPinMessage = { viewModel.showStatusMessage(it) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
