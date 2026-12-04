package com.atsuishio.superbwarfare.api.weapon

import net.minecraft.world.phys.Vec3
import java.util.UUID

enum class FlightRoundSampleStatus {
    UNOWNED,
    WAITING,
    ACTIVE,
    ENDED
}

data class FlightRoundClientSample(
    val status: FlightRoundSampleStatus,
    val position: Vec3,
    val velocity: Vec3,
    val simulationAge: Double
) {
    companion object {
        @JvmField
        val UNOWNED: FlightRoundClientSample = FlightRoundClientSample(FlightRoundSampleStatus.UNOWNED, Vec3.ZERO, Vec3.ZERO, 0.0)

        @JvmField
        val WAITING: FlightRoundClientSample = FlightRoundClientSample(FlightRoundSampleStatus.WAITING, Vec3.ZERO, Vec3.ZERO, 0.0)

        @JvmField
        val ENDED: FlightRoundClientSample = FlightRoundClientSample(FlightRoundSampleStatus.ENDED, Vec3.ZERO, Vec3.ZERO, 0.0)
    }
}

fun interface FlightRoundSampleProvider {
    fun sample(projectileId: UUID, partialTicks: Float): FlightRoundClientSample
}

fun interface FlightRoundAgeSampleProvider {
    fun sample(projectileId: UUID, partialTicks: Float, simulationAge: Double): FlightRoundClientSample
}
