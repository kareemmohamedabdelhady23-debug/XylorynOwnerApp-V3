package com.xyloryn.owner.data

import com.xyloryn.owner.model.QuickActionType
import com.xyloryn.owner.model.VehicleStatusData
import kotlinx.coroutines.delay

/**
 * Clean abstraction for future secure XYLORYN vehicle telemetry and command API integration.
 * No credentials, API keys, or simulated-as-real claims are stored here.
 */
interface VehicleGatewayRepository {
    suspend fun fetchDemoTelemetry(simulateError: Boolean = false): Result<VehicleStatusData>
    suspend fun executeDemoCommand(
        action: QuickActionType,
        current: VehicleStatusData
    ): VehicleStatusData
}

class DemoVehicleGatewayRepository : VehicleGatewayRepository {

    override suspend fun fetchDemoTelemetry(simulateError: Boolean): Result<VehicleStatusData> {
        delay(850L)
        return if (simulateError) {
            Result.failure(IllegalStateException("Demo gateway timeout"))
        } else {
            Result.success(VehicleStatusData(isConnected = true))
        }
    }

    override suspend fun executeDemoCommand(
        action: QuickActionType,
        current: VehicleStatusData
    ): VehicleStatusData {
        return when (action) {
            QuickActionType.LOCK -> current.copy(isLocked = true)
            QuickActionType.UNLOCK -> current.copy(isLocked = false)
            QuickActionType.LIGHTS -> current.copy(lightsActive = !current.lightsActive)
            QuickActionType.CLIMATE -> current.copy(climateActive = !current.climateActive)
            QuickActionType.TRUNK -> current.copy(isTrunkOpen = !current.isTrunkOpen)
            QuickActionType.FIND_VEHICLE -> current.copy(beaconActive = true)
        }
    }
}
