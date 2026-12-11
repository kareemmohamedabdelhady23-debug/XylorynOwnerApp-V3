package com.xyloryn.owner.model

import androidx.annotation.StringRes
import com.xyloryn.owner.R

enum class AppLanguage(val tag: String, val isRtl: Boolean) {
    ENGLISH("en", false),
    ARABIC("ar", true)
}

enum class XylorynThemeMode(@StringRes val labelRes: Int) {
    OBSIDIAN(R.string.theme_obsidian),
    BLOOD_RED(R.string.theme_blood_red),
    TITANIUM(R.string.theme_titanium)
}

enum class OwnerTab(@StringRes val labelRes: Int) {
    HOME(R.string.nav_home),
    VEHICLE(R.string.nav_vehicle),
    CONTROLS(R.string.nav_controls),
    SERVICES(R.string.nav_services),
    PROFILE(R.string.nav_profile)
}

enum class VehicleSubTab(@StringRes val labelRes: Int) {
    GARAGE(R.string.tab_garage),
    INTELLIGENCE(R.string.tab_intelligence),
    TRIPS_NAV(R.string.tab_trips_nav)
}

enum class ControlsSubTab(@StringRes val labelRes: Int) {
    REMOTE(R.string.tab_remote),
    CLIMATE(R.string.tab_climate),
    SECURITY(R.string.tab_security),
    MEDIA(R.string.tab_media)
}

enum class ServicesSubTab(@StringRes val labelRes: Int) {
    MAINTENANCE(R.string.tab_maintenance),
    OTA(R.string.tab_ota),
    ASSISTANCE(R.string.tab_assistance)
}

enum class TelemetryLoadState {
    LOADING,
    READY,
    ERROR
}

enum class BiometricGateState {
    LOCKED,
    AUTHENTICATED
}

enum class EngineStartState(@StringRes val labelRes: Int) {
    ENGINE_OFF(R.string.engine_state_off),
    IGNITION(R.string.engine_state_ignition),
    ENGINE_STARTING(R.string.engine_state_starting),
    ENGINE_RUNNING(R.string.engine_state_running)
}

enum class QuickActionType {
    LOCK,
    UNLOCK,
    LIGHTS,
    CLIMATE,
    TRUNK,
    FIND_VEHICLE
}

enum class DriveMode(@StringRes val labelRes: Int) {
    SILENCE(R.string.mode_silence),
    CONTROL(R.string.mode_control),
    POWER(R.string.mode_power)
}

enum class VehicleGalleryView(@StringRes val labelRes: Int, val drawableRes: Int) {
    FRONT(R.string.view_front, R.drawable.xyloryn_front),
    REAR(R.string.view_rear, R.drawable.xyloryn_rear),
    SIDE(R.string.view_side, R.drawable.xyloryn_aero),
    INTERIOR(R.string.view_interior, R.drawable.xyloryn_interior),
    ENGINE(R.string.view_engine, R.drawable.xyloryn_engine)
}

enum class VirtualPaintFinish(@StringRes val labelRes: Int, val tintHex: Long) {
    OBSIDIAN_CARBON(R.string.paint_obsidian, 0x00000000),
    CRIMSON_STEALTH(R.string.paint_crimson, 0x26A00018),
    TITANIUM_FROST(R.string.paint_titanium, 0x22A7ADB4)
}

enum class AlertSeverity(@StringRes val labelRes: Int) {
    INFO(R.string.notif_severity_info),
    ADVISORY(R.string.notif_severity_advisory),
    PRIORITY(R.string.notif_severity_priority)
}

data class VehicleAlert(
    val id: Long,
    @StringRes val messageRes: Int,
    val timestampLabel: String,
    val severity: AlertSeverity,
    val isUnread: Boolean = true
)

data class ActionConfirmation(
    val action: QuickActionType,
    val message: String,
    val eventId: Long = System.currentTimeMillis()
)

data class VehicleStatusData(
    val isConnected: Boolean = true,
    val isLocked: Boolean = true,
    val isTrunkOpen: Boolean = false,
    val windowsVented: Boolean = false,
    val engineState: EngineStartState = EngineStartState.ENGINE_OFF,
    val rpm: Int = 0,
    val batteryPercent: Int = 94,
    val fuelPercent: Int = 78,
    val tireFrontPsi: Int = 34,
    val tireRearPsi: Int = 36,
    val engineTempCelsius: Int = 36,
    val coolingTempCelsius: Int = 78,
    val maintenanceRemainingKm: Int = 3570,
    val healthPercent: Int = 98,
    val lightsActive: Boolean = false,
    val climateActive: Boolean = false,
    val beaconActive: Boolean = false
)

data class ClimateSchedule(
    val id: String,
    val label: String,
    val timeLabel: String,
    val targetTemp: Int,
    val enabled: Boolean
)

data class TripRecord(
    val id: String,
    val routeName: String,
    val distanceKm: Double,
    val durationMin: Int,
    val avgConsumption: Double,
    val dateLabel: String
)

data class TimelineEvent(
    val id: String,
    val title: String,
    val detail: String,
    val dateLabel: String,
    val isHighlight: Boolean = false
)

data class MediaTrack(
    val id: String,
    val title: String,
    val artist: String,
    val playlist: String,
    val durationSec: Int
)

data class DriverProfile(
    val id: String,
    val name: String,
    val roleLabel: String,
    val preferredMode: DriveMode,
    val preferredTemp: Int
)

data class OwnerUiState(
    val showSplash: Boolean = true,
    val biometricState: BiometricGateState = BiometricGateState.LOCKED,
    val biometricErrorMessage: String? = null,
    val selectedTab: OwnerTab = OwnerTab.HOME,
    val vehicleSubTab: VehicleSubTab = VehicleSubTab.GARAGE,
    val controlsSubTab: ControlsSubTab = ControlsSubTab.REMOTE,
    val servicesSubTab: ServicesSubTab = ServicesSubTab.MAINTENANCE,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: XylorynThemeMode = XylorynThemeMode.OBSIDIAN,
    val telemetryState: TelemetryLoadState = TelemetryLoadState.READY,
    val vehicleStatus: VehicleStatusData = VehicleStatusData(),
    val lastConfirmation: ActionConfirmation? = null,
    val demoNotificationsEnabled: Boolean = true,
    val alerts: List<VehicleAlert> = listOf(
        VehicleAlert(1L, R.string.sim_alert_systems, "Just now", AlertSeverity.INFO),
        VehicleAlert(2L, R.string.sim_alert_cooling, "2m ago", AlertSeverity.INFO),
        VehicleAlert(3L, R.string.sim_alert_maint, "18m ago", AlertSeverity.ADVISORY),
        VehicleAlert(4L, R.string.sim_alert_tires, "1h ago", AlertSeverity.PRIORITY, isUnread = false)
    ),
    val selectedAlertSeverity: AlertSeverity? = null,
    val showNotificationsSheet: Boolean = false,
    val showEmergencySheet: Boolean = false,
    val emergencyDispatchedDemo: Boolean = false,
    val selectedGalleryView: VehicleGalleryView = VehicleGalleryView.FRONT,
    val selectedPaintFinish: VirtualPaintFinish = VirtualPaintFinish.OBSIDIAN_CARBON,
    val driveMode: DriveMode = DriveMode.CONTROL,
    val targetCabinTemp: Int = 20,
    val ambientGlowPercent: Float = 0.72f,
    val valetModeEnabled: Boolean = false,
    val privacyModeEnabled: Boolean = false,
    val digitalKeyActive: Boolean = true,
    val climateSchedules: List<ClimateSchedule> = listOf(
        ClimateSchedule("cs1", "Morning Departure", "07:30 AM", 20, true),
        ClimateSchedule("cs2", "Evening Lounge", "06:15 PM", 19, false)
    ),
    val savedLocations: List<String> = listOf(
        "Kareem Private Atelier • Bay B2",
        "Yas Marina Circuit (42.6 km • 31 min)",
        "XYLORYN Flagship Lounge (18.4 km • 19 min)"
    ),
    val tripReports: List<TripRecord> = listOf(
        TripRecord("t1", "Yas Marina Circuit", 42.6, 31, 14.2, "Dec 09"),
        TripRecord("t2", "Coastal Highway Run", 68.4, 48, 12.9, "Dec 05"),
        TripRecord("t3", "Downtown Atelier", 18.4, 19, 13.8, "Dec 02")
    ),
    val timelineEvents: List<TimelineEvent> = listOf(
        TimelineEvent("e1", "XYLORYN OS 3.0.0 Verified", "3-Rotor thermal telemetry calibration active", "Dec 11", true),
        TimelineEvent("e2", "Pirelli Trofeo RS Balance Check", "All 4 corners calibrated (34/36 PSI)", "Dec 04"),
        TimelineEvent("e3", "1,000 km Rotary Break-In Inspection", "Apex seal & fluid verification passed", "Nov 18"),
        TimelineEvent("e4", "Founders Circle Delivery", "XYLORYN SUPER EDITION SP delivered to Kareem", "Oct 12", true)
    ),
    val mediaTracks: List<MediaTrack> = listOf(
        MediaTrack("m1", "Midnight Rotary", "XYLORYN Soundscapes", "Silent Autobahn", 214),
        MediaTrack("m2", "Crimson Horizon", "Atelier Sessions", "Night Drive", 192),
        MediaTrack("m3", "Apex Telemetry", "Studio Analog", "Track Focus", 246)
    ),
    val currentTrackIndex: Int = 0,
    val isMediaPlaying: Boolean = false,
    val mediaProgress: Float = 0.34f,
    val driverProfiles: List<DriverProfile> = listOf(
        DriverProfile("d1", "Kareem", "Primary Owner", DriveMode.CONTROL, 20),
        DriverProfile("d2", "Track Guest", "Restricted", DriveMode.SILENCE, 19)
    ),
    val activeDriverId: String = "d1",
    val conciergeRequested: Boolean = false,
    val otaUpdateStaged: Boolean = false
)
