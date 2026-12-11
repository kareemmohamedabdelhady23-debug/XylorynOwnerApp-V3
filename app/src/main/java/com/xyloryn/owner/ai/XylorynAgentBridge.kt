package com.xyloryn.owner.ai

import com.xyloryn.owner.model.VehicleStatusData

/**
 * Extensible contract reserved for future GitHub Agent or external AI service integration.
 * Intentionally unimplemented in V3 so no fake AI responses or simulated network claims exist.
 */
interface XylorynAgentBridge {
    val isConnected: Boolean
    suspend fun queryVehicleContext(prompt: String, telemetrySnapshot: VehicleStatusData): Result<String>
}

class UnconfiguredAgentBridge : XylorynAgentBridge {
    override val isConnected: Boolean = false

    override suspend fun queryVehicleContext(
        prompt: String,
        telemetrySnapshot: VehicleStatusData
    ): Result<String> = Result.failure(UnsupportedOperationException("External Agent not configured in V3"))
}
