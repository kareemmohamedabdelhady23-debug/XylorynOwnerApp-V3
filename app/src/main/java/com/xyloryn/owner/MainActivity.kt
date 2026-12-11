package com.xyloryn.owner

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.BiometricGateState
import com.xyloryn.owner.model.OwnerTab
import com.xyloryn.owner.model.ServicesSubTab
import com.xyloryn.owner.ui.components.XylorynBottomBar
import com.xyloryn.owner.ui.screens.BiometricLockScreen
import com.xyloryn.owner.ui.screens.ControlsScreen
import com.xyloryn.owner.ui.screens.HomeScreen
import com.xyloryn.owner.ui.screens.ProfileScreen
import com.xyloryn.owner.ui.screens.ServicesScreen
import com.xyloryn.owner.ui.screens.SplashScreen
import com.xyloryn.owner.ui.screens.VehicleScreen
import com.xyloryn.owner.ui.theme.LocalXylorynPalette
import com.xyloryn.owner.ui.theme.XylorynTheme
import com.xyloryn.owner.viewmodel.OwnerViewModel

private enum class AppFlowStage {
    SPLASH,
    BIOMETRIC_LOCK,
    MAIN_SHELL
}

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: OwnerViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val applyLanguage: (AppLanguage) -> Unit = { target ->
                viewModel.setLanguage(target)
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(target.tag)
                )
            }

            val layoutDirection = if (uiState.language.isRtl) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            val flowStage = when {
                uiState.showSplash -> AppFlowStage.SPLASH
                uiState.biometricState != BiometricGateState.AUTHENTICATED -> AppFlowStage.BIOMETRIC_LOCK
                else -> AppFlowStage.MAIN_SHELL
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                XylorynTheme(themeMode = uiState.themeMode) {
                    AnimatedContent(
                        targetState = flowStage,
                        transitionSpec = {
                            fadeIn(tween(480, easing = FastOutSlowInEasing)) togetherWith
                                fadeOut(tween(380, easing = FastOutSlowInEasing))
                        },
                        label = "v3_flow_stage"
                    ) { stage ->
                        when (stage) {
                            AppFlowStage.SPLASH -> SplashScreen(
                                onFinished = { viewModel.completeSplash() }
                            )

                            AppFlowStage.BIOMETRIC_LOCK -> BiometricLockScreen(
                                errorMessage = uiState.biometricErrorMessage,
                                onAuthSucceeded = { viewModel.onBiometricSuccess() },
                                onAuthError = { msg -> viewModel.onBiometricError(msg) }
                            )

                            AppFlowStage.MAIN_SHELL -> MainOwnerShell(
                                viewModel = viewModel,
                                onSelectLanguage = applyLanguage
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainOwnerShell(
    viewModel: OwnerViewModel,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalXylorynPalette.current

    BackHandler(enabled = uiState.selectedTab != OwnerTab.HOME) {
        viewModel.selectTab(OwnerTab.HOME)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        AnimatedContent(
            targetState = uiState.selectedTab,
            transitionSpec = {
                fadeIn(tween(260, easing = FastOutSlowInEasing)) togetherWith
                    fadeOut(tween(180, easing = FastOutSlowInEasing))
            },
            label = "v3_tab_transition",
            modifier = Modifier.fillMaxSize()
        ) { tab ->
            when (tab) {
                OwnerTab.HOME -> HomeScreen(
                    uiState = uiState,
                    onToggleEngineStart = viewModel::toggleEngineStartSimulation,
                    onQuickAction = viewModel::triggerQuickAction,
                    onRefreshTelemetry = { viewModel.refreshTelemetry(simulateError = false) },
                    onOpenGarage = { viewModel.selectTab(OwnerTab.VEHICLE) },
                    onOpenNotifications = { viewModel.toggleNotificationsSheet(true) },
                    onCloseNotifications = { viewModel.toggleNotificationsSheet(false) },
                    onSelectAlertSeverity = viewModel::selectAlertSeverity,
                    onToggleDemoNotifications = viewModel::setDemoNotificationsEnabled,
                    onClearAlerts = viewModel::clearAllAlerts,
                    onOpenEmergency = { viewModel.toggleEmergencySheet(true) },
                    onCloseEmergency = { viewModel.toggleEmergencySheet(false) },
                    onTriggerEmergencyDemo = viewModel::triggerEmergencyDispatchDemo,
                    onOpenMaintenance = {
                        viewModel.selectServicesSubTab(ServicesSubTab.MAINTENANCE)
                        viewModel.selectTab(OwnerTab.SERVICES)
                    },
                    onOpenProfile = { viewModel.selectTab(OwnerTab.PROFILE) },
                    onToggleLanguage = {
                        val next = if (uiState.language == AppLanguage.ENGLISH) {
                            AppLanguage.ARABIC
                        } else {
                            AppLanguage.ENGLISH
                        }
                        onSelectLanguage(next)
                    }
                )

                OwnerTab.VEHICLE -> VehicleScreen(
                    uiState = uiState,
                    onSelectSubTab = viewModel::selectVehicleSubTab,
                    onSelectView = viewModel::selectGalleryView,
                    onSelectPaint = viewModel::selectPaintFinish
                )

                OwnerTab.CONTROLS -> ControlsScreen(
                    uiState = uiState,
                    onSelectSubTab = viewModel::selectControlsSubTab,
                    onQuickAction = viewModel::triggerQuickAction,
                    onToggleWindowVent = viewModel::toggleWindowVent,
                    onSelectDriveMode = viewModel::setDriveMode,
                    onCabinTempChange = viewModel::setCabinTemp,
                    onAmbientGlowChange = viewModel::setAmbientGlow,
                    onToggleSchedule = viewModel::toggleClimateSchedule,
                    onValetModeChange = viewModel::setValetMode,
                    onPrivacyModeChange = viewModel::setPrivacyMode,
                    onToggleDigitalKey = viewModel::toggleDigitalKey,
                    onToggleMediaPlay = viewModel::toggleMediaPlay,
                    onNextTrack = viewModel::nextMediaTrack,
                    onPrevTrack = viewModel::prevMediaTrack
                )

                OwnerTab.SERVICES -> ServicesScreen(
                    uiState = uiState,
                    onSelectSubTab = viewModel::selectServicesSubTab,
                    onRequestConcierge = viewModel::requestConciergeDemo,
                    onStageOtaDemo = viewModel::stageOtaUpdateDemo,
                    onTriggerEmergencyDemo = viewModel::triggerEmergencyDispatchDemo
                )

                OwnerTab.PROFILE -> ProfileScreen(
                    uiState = uiState,
                    onSelectDriverProfile = viewModel::selectDriverProfile,
                    onSelectThemeMode = viewModel::setThemeMode,
                    onSelectLanguage = onSelectLanguage,
                    onSimulateLoading = {
                        viewModel.selectTab(OwnerTab.HOME)
                        viewModel.refreshTelemetry(simulateError = false)
                    },
                    onSimulateError = {
                        viewModel.selectTab(OwnerTab.HOME)
                        viewModel.refreshTelemetry(simulateError = true)
                    }
                )
            }
        }

        XylorynBottomBar(
            selectedTab = uiState.selectedTab,
            onSelectTab = viewModel::selectTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
