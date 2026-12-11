package com.xyloryn.owner.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.xyloryn.owner.R
import com.xyloryn.owner.data.DemoVehicleGatewayRepository
import com.xyloryn.owner.data.VehicleGatewayRepository
import com.xyloryn.owner.model.ActionConfirmation
import com.xyloryn.owner.model.AlertSeverity
import com.xyloryn.owner.model.AppLanguage
import com.xyloryn.owner.model.BiometricGateState
import com.xyloryn.owner.model.ControlsSubTab
import com.xyloryn.owner.model.DriveMode
import com.xyloryn.owner.model.EngineStartState
import com.xyloryn.owner.model.OwnerTab
import com.xyloryn.owner.model.OwnerUiState
import com.xyloryn.owner.model.QuickActionType
import com.xyloryn.owner.model.ServicesSubTab
import com.xyloryn.owner.model.TelemetryLoadState
import com.xyloryn.owner.model.VehicleAlert
import com.xyloryn.owner.model.VehicleGalleryView
import com.xyloryn.owner.model.VehicleSubTab
import com.xyloryn.owner.model.VirtualPaintFinish
import com.xyloryn.owner.model.XylorynThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OwnerViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: VehicleGatewayRepository = DemoVehicleGatewayRepository()

    private val _uiState = MutableStateFlow(OwnerUiState())
    val uiState: StateFlow<OwnerUiState> = _uiState.asStateFlow()

    private var confirmationJob: Job? = null
    private var telemetryJob: Job? = null
    private var engineJob: Job? = null
    private var notificationTickerJob: Job? = null
    private var simulatedAlertCursor = 0

    private val simulatedAlertPool = listOf(
        R.string.sim_alert_maint to AlertSeverity.ADVISORY,
        R.string.sim_alert_cooling to AlertSeverity.INFO,
        R.string.sim_alert_tires to AlertSeverity.PRIORITY,
        R.string.sim_alert_systems to AlertSeverity.INFO,
        R.string.sim_alert_security to AlertSeverity.INFO
    )

    init {
        startSimulatedNotificationTicker()
    }

    fun completeSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun onBiometricSuccess() {
        _uiState.update {
            it.copy(
                biometricState = BiometricGateState.AUTHENTICATED,
                biometricErrorMessage = null
            )
        }
    }

    fun onBiometricError(message: String) {
        _uiState.update {
            it.copy(
                biometricState = BiometricGateState.LOCKED,
                biometricErrorMessage = message
            )
        }
    }

    fun selectTab(tab: OwnerTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectVehicleSubTab(subTab: VehicleSubTab) {
        _uiState.update { it.copy(vehicleSubTab = subTab) }
    }

    fun selectControlsSubTab(subTab: ControlsSubTab) {
        _uiState.update { it.copy(controlsSubTab = subTab) }
    }

    fun selectServicesSubTab(subTab: ServicesSubTab) {
        _uiState.update { it.copy(servicesSubTab = subTab) }
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(language = language) }
    }

    fun setThemeMode(mode: XylorynThemeMode) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    /**
     * In-app UI simulation for the 3-Rotor Wankel Rotary Engine Start Experience.
     */
    fun toggleEngineStartSimulation() {
        val currentState = _uiState.value.vehicleStatus.engineState
        engineJob?.cancel()

        if (currentState == EngineStartState.ENGINE_RUNNING ||
            currentState == EngineStartState.ENGINE_STARTING ||
            currentState == EngineStartState.IGNITION
        ) {
            // Smooth shutdown
            engineJob = viewModelScope.launch {
                _uiState.update { state ->
                    state.copy(
                        vehicleStatus = state.vehicleStatus.copy(
                            engineState = EngineStartState.ENGINE_OFF,
                            rpm = 0,
                            engineTempCelsius = 36
                        )
                    )
                }
            }
            return
        }

        engineJob = viewModelScope.launch {
            // 1. IGNITION
            _uiState.update { state ->
                state.copy(
                    vehicleStatus = state.vehicleStatus.copy(
                        engineState = EngineStartState.IGNITION,
                        rpm = 220
                    )
                )
            }
            delay(700L)

            // 2. ENGINE STARTING (3-Rotor flare)
            _uiState.update { state ->
                state.copy(
                    vehicleStatus = state.vehicleStatus.copy(
                        engineState = EngineStartState.ENGINE_STARTING,
                        rpm = 3400,
                        engineTempCelsius = 64
                    )
                )
            }
            delay(1150L)

            // 3. ENGINE RUNNING (settled rotary idle)
            _uiState.update { state ->
                state.copy(
                    vehicleStatus = state.vehicleStatus.copy(
                        engineState = EngineStartState.ENGINE_RUNNING,
                        rpm = 1150,
                        engineTempCelsius = 82
                    )
                )
            }
        }
    }

    fun triggerQuickAction(action: QuickActionType) {
        confirmationJob?.cancel()
        val ctx = getApplication<Application>()
        val currentState = _uiState.value
        val currentStatus = currentState.vehicleStatus

        val message = when (action) {
            QuickActionType.LOCK -> ctx.getString(R.string.confirm_locked)
            QuickActionType.UNLOCK -> ctx.getString(R.string.confirm_unlocked)
            QuickActionType.LIGHTS -> ctx.getString(
                if (!currentStatus.lightsActive) R.string.confirm_lights_on else R.string.confirm_lights_off
            )
            QuickActionType.CLIMATE -> {
                if (!currentStatus.climateActive) {
                    ctx.getString(R.string.confirm_climate_on, currentState.targetCabinTemp)
                } else {
                    ctx.getString(R.string.confirm_climate_off)
                }
            }
            QuickActionType.TRUNK -> ctx.getString(
                if (!currentStatus.isTrunkOpen) R.string.confirm_trunk_open else R.string.confirm_trunk_closed
            )
            QuickActionType.FIND_VEHICLE -> ctx.getString(R.string.confirm_find)
        }

        viewModelScope.launch {
            val updated = repository.executeDemoCommand(action, currentStatus)
            _uiState.update { state ->
                state.copy(
                    vehicleStatus = updated,
                    lastConfirmation = ActionConfirmation(action = action, message = message)
                )
            }
        }

        confirmationJob = viewModelScope.launch {
            delay(3200L)
            _uiState.update { state ->
                state.copy(
                    lastConfirmation = null,
                    vehicleStatus = state.vehicleStatus.copy(beaconActive = false)
                )
            }
        }
    }

    fun refreshTelemetry(simulateError: Boolean = false) {
        telemetryJob?.cancel()
        telemetryJob = viewModelScope.launch {
            _uiState.update { it.copy(telemetryState = TelemetryLoadState.LOADING) }
            val result = repository.fetchDemoTelemetry(simulateError)
            result.fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            telemetryState = TelemetryLoadState.READY,
                            vehicleStatus = state.vehicleStatus.copy(isConnected = true)
                        )
                    }
                },
                onFailure = {
                    _uiState.update { state ->
                        state.copy(
                            telemetryState = TelemetryLoadState.ERROR,
                            vehicleStatus = state.vehicleStatus.copy(isConnected = false)
                        )
                    }
                }
            )
        }
    }

    private fun startSimulatedNotificationTicker() {
        notificationTickerJob?.cancel()
        notificationTickerJob = viewModelScope.launch {
            while (isActive) {
                delay(120_000L) // Every 2 minutes in Demo Mode
                if (_uiState.value.demoNotificationsEnabled) {
                    val (msgRes, severity) = simulatedAlertPool[simulatedAlertCursor % simulatedAlertPool.size]
                    simulatedAlertCursor++
                    val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                    val newAlert = VehicleAlert(
                        id = System.currentTimeMillis(),
                        messageRes = msgRes,
                        timestampLabel = timeStr,
                        severity = severity,
                        isUnread = true
                    )
                    _uiState.update { state ->
                        state.copy(alerts = (listOf(newAlert) + state.alerts).take(20))
                    }
                }
            }
        }
    }

    fun setDemoNotificationsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(demoNotificationsEnabled = enabled) }
    }

    fun toggleNotificationsSheet(show: Boolean) {
        _uiState.update { state ->
            val updatedAlerts = if (show) state.alerts.map { it.copy(isUnread = false) } else state.alerts
            state.copy(showNotificationsSheet = show, alerts = updatedAlerts)
        }
    }

    fun selectAlertSeverity(severity: AlertSeverity?) {
        _uiState.update { it.copy(selectedAlertSeverity = severity) }
    }

    fun clearAllAlerts() {
        _uiState.update { it.copy(alerts = emptyList()) }
    }

    fun toggleEmergencySheet(show: Boolean) {
        _uiState.update { it.copy(showEmergencySheet = show) }
    }

    fun triggerEmergencyDispatchDemo() {
        _uiState.update { it.copy(emergencyDispatchedDemo = true) }
    }

    fun selectGalleryView(view: VehicleGalleryView) {
        _uiState.update { it.copy(selectedGalleryView = view) }
    }

    fun selectPaintFinish(finish: VirtualPaintFinish) {
        _uiState.update { it.copy(selectedPaintFinish = finish) }
    }

    fun setDriveMode(mode: DriveMode) {
        _uiState.update { it.copy(driveMode = mode) }
    }

    fun setCabinTemp(temp: Int) {
        _uiState.update { it.copy(targetCabinTemp = temp.coerceIn(16, 26)) }
    }

    fun setAmbientGlow(percent: Float) {
        _uiState.update { it.copy(ambientGlowPercent = percent.coerceIn(0f, 1f)) }
    }

    fun setValetMode(enabled: Boolean) {
        _uiState.update { it.copy(valetModeEnabled = enabled) }
    }

    fun setPrivacyMode(enabled: Boolean) {
        _uiState.update { it.copy(privacyModeEnabled = enabled) }
    }

    fun toggleDigitalKey(active: Boolean) {
        _uiState.update { it.copy(digitalKeyActive = active) }
    }

    fun toggleWindowVent() {
        _uiState.update { state ->
            state.copy(
                vehicleStatus = state.vehicleStatus.copy(
                    windowsVented = !state.vehicleStatus.windowsVented
                )
            )
        }
    }

    fun toggleClimateSchedule(scheduleId: String) {
        _uiState.update { state ->
            state.copy(
                climateSchedules = state.climateSchedules.map { item ->
                    if (item.id == scheduleId) item.copy(enabled = !item.enabled) else item
                }
            )
        }
    }

    fun toggleMediaPlay() {
        _uiState.update { it.copy(isMediaPlaying = !it.isMediaPlaying) }
    }

    fun nextMediaTrack() {
        _uiState.update { state ->
            val next = (state.currentTrackIndex + 1) % state.mediaTracks.size
            state.copy(currentTrackIndex = next, mediaProgress = 0.08f)
        }
    }

    fun prevMediaTrack() {
        _uiState.update { state ->
            val prev = if (state.currentTrackIndex == 0) state.mediaTracks.lastIndex else state.currentTrackIndex - 1
            state.copy(currentTrackIndex = prev, mediaProgress = 0.08f)
        }
    }

    fun selectDriverProfile(profileId: String) {
        _uiState.update { state ->
            val profile = state.driverProfiles.find { it.id == profileId }
            state.copy(
                activeDriverId = profileId,
                driveMode = profile?.preferredMode ?: state.driveMode,
                targetCabinTemp = profile?.preferredTemp ?: state.targetCabinTemp
            )
        }
    }

    fun requestConciergeDemo() {
        _uiState.update { it.copy(conciergeRequested = true) }
    }

    fun stageOtaUpdateDemo() {
        _uiState.update { it.copy(otaUpdateStaged = true) }
    }
}
