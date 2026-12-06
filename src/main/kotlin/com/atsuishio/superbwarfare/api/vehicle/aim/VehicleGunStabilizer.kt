package com.atsuishio.superbwarfare.api.vehicle.aim

import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

data class VehicleGunStabilizerPlane(
    val bandwidthSeconds: Float,
    val leak: Float
) {
    init {
        require(bandwidthSeconds.isFinite() && bandwidthSeconds >= 0.0f) { "bandwidthSeconds" }
        require(leak.isFinite() && leak in 0.0f..1.0f) { "leak" }
    }
}

data class VehicleGunStabilizerSpec(
    val traverse: VehicleGunStabilizerPlane?,
    val elevation: VehicleGunStabilizerPlane?,
    val relaySeconds: Float = DEFAULT_RELAY_SECONDS
) {
    val stabilized: Boolean
        get() = traverse != null || elevation != null

    init {
        require(relaySeconds.isFinite() && relaySeconds > 0.0f) { "relaySeconds" }
    }

    companion object {
        const val DEFAULT_RELAY_SECONDS = 0.3f

        @JvmField
        val NONE = VehicleGunStabilizerSpec(null, null)

        @JvmField
        val GEN1 = twoPlane(0.12f, 0.08f)

        @JvmField
        val GEN2 = twoPlane(0.05f, 0.03f)

        @JvmField
        val GEN3 = twoPlane(0.02f, 0.01f)

        @JvmStatic
        fun twoPlane(bandwidthSeconds: Float, leak: Float): VehicleGunStabilizerSpec {
            val plane = VehicleGunStabilizerPlane(bandwidthSeconds, leak)
            return VehicleGunStabilizerSpec(plane, plane)
        }

        @JvmStatic
        fun verticalOnly(bandwidthSeconds: Float, leak: Float): VehicleGunStabilizerSpec {
            return VehicleGunStabilizerSpec(null, VehicleGunStabilizerPlane(bandwidthSeconds, leak))
        }
    }
}

class VehicleGunStabilizerState {
    var yawResidual: Float = 0.0f
        private set

    var pitchResidual: Float = 0.0f
        private set

    private var yawRateEstimate: Float = 0.0f
    private var pitchRateEstimate: Float = 0.0f

    fun reset() {
        yawResidual = 0.0f
        pitchResidual = 0.0f
        yawRateEstimate = 0.0f
        pitchRateEstimate = 0.0f
    }

    fun step(
        spec: VehicleGunStabilizerSpec,
        yawDisturbance: Float,
        pitchDisturbance: Float,
        operational: Boolean,
        dtSeconds: Float = TICK_SECONDS
    ) {
        if (!yawDisturbance.isFinite() || !pitchDisturbance.isFinite() ||
            abs(yawDisturbance) > MAX_TICK_DISTURBANCE_DEGREES ||
            abs(pitchDisturbance) > MAX_TICK_DISTURBANCE_DEGREES
        ) {
            reset()
            return
        }

        val relay = exp((-dtSeconds / spec.relaySeconds).toDouble()).toFloat()
        val yawPlane = if (operational) spec.traverse else null
        val pitchPlane = if (operational) spec.elevation else null

        yawRateEstimate = estimate(yawPlane, yawRateEstimate, yawDisturbance, dtSeconds)
        pitchRateEstimate = estimate(pitchPlane, pitchRateEstimate, pitchDisturbance, dtSeconds)

        val yawCancelled = yawPlane?.let { (1.0f - it.leak) * yawRateEstimate } ?: 0.0f
        val pitchCancelled = pitchPlane?.let { (1.0f - it.leak) * pitchRateEstimate } ?: 0.0f

        yawResidual = settle((yawResidual + yawDisturbance - yawCancelled) * relay)
        pitchResidual = settle((pitchResidual + pitchDisturbance - pitchCancelled) * relay)
    }

    private fun estimate(
        plane: VehicleGunStabilizerPlane?,
        previous: Float,
        disturbance: Float,
        dt: Float
    ): Float {
        if (plane == null) return 0.0f
        if (plane.bandwidthSeconds <= 0.0f) return disturbance
        val gain = 1.0f - exp((-dt / plane.bandwidthSeconds).toDouble()).toFloat()
        return previous + gain * (disturbance - previous)
    }

    private fun settle(value: Float): Float {
        return if (abs(value) < SETTLED_DEGREES) 0.0f else value
    }

    companion object {
        const val TICK_SECONDS = 0.05f
        const val MAX_TICK_DISTURBANCE_DEGREES = 20.0f
        const val SETTLED_DEGREES = 1.0E-4f
    }
}

internal object VehicleGunStabilizerMath {
    private val UP = Vec3(0.0, 1.0, 0.0)
    private const val OVERTURN_COS = 0.5

    fun localDirection(yawDegrees: Float, pitchDegrees: Float): Vec3 {
        val yaw = Math.toRadians(yawDegrees.toDouble())
        val pitch = Math.toRadians(pitchDegrees.toDouble())
        val horizontal = cos(pitch)
        return Vec3(sin(yaw) * horizontal, -sin(pitch), cos(yaw) * horizontal)
    }

    fun closeAimDirection(
        command: Vec3,
        spec: VehicleGunStabilizerSpec?,
        targetYawDegrees: Float,
        targetPitchDegrees: Float,
        localToWorld: (Vec3) -> Vec3
    ): Vec3 {
        return if (spec != null && spec.stabilized) {
            localToWorld(localDirection(targetYawDegrees, targetPitchDegrees))
        } else {
            command
        }
    }

    fun hullDisturbance(
        previousLocalToWorld: (Vec3) -> Vec3,
        currentWorldToLocal: (Vec3) -> Vec3,
        yawDegrees: Float,
        pitchDegrees: Float
    ): VehicleAimMath.DirectionAngles {
        val local = currentWorldToLocal(previousLocalToWorld(localDirection(yawDegrees, pitchDegrees)))
        val held = VehicleAimMath.directionAngles(local.x, local.y, local.z)
        return VehicleAimMath.DirectionAngles(
            Mth.wrapDegrees(held.yaw - yawDegrees),
            held.pitch - pitchDegrees
        )
    }

    fun overturned(localToWorld: (Vec3) -> Vec3): Boolean {
        return localToWorld(UP).y < OVERTURN_COS
    }
}
