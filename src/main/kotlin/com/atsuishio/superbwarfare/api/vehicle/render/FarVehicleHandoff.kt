package com.atsuishio.superbwarfare.api.vehicle.render

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation
import net.minecraft.util.Mth
import net.minecraft.world.phys.Vec3
import java.util.UUID
import kotlin.math.abs

class FarVehicleHandoff {
    data class ClockOverlap(
        val farAnchor: Vec3,
        val farYaw: Float,
        val farAuthority: Vec3,
        val trackedAuthority: Vec3
    )

    private data class State(
        val identity: String,
        val copy: Boolean,
        val tick: Double,
        val anchor: Vec3,
        val yaw: Float,
        val velocity: Vec3,
        val offset: Vec3 = Vec3.ZERO,
        val yawOffset: Float = 0.0f,
        val started: Double = Double.NEGATIVE_INFINITY,
        val overlap: ClockOverlap? = null
    )

    private val states = LinkedHashMap<UUID, State>(16, 0.75f, true)

    internal val size: Int
        get() = states.size

    fun clear() {
        states.clear()
    }

    fun forget(id: UUID) {
        states.remove(id)
    }

    fun sample(
        id: UUID,
        identity: String,
        copy: Boolean,
        tick: Double,
        input: VehicleChassisPresentation,
        overlap: ClockOverlap? = null
    ): VehicleChassisPresentation {
        if (tick.isInfinite() || tick.isNaN() || !finite(input.anchor) ||
            input.chassisYawDegrees.isInfinite() || input.chassisYawDegrees.isNaN()
        ) {
            forget(id)
            return input
        }

        val previous = states[id]?.takeIf {
            it.identity == identity &&
                tick >= it.tick &&
                tick - it.tick <= 2.0 &&
                input.mode != VehicleChassisPresentation.Mode.DISCONTINUITY
        }

        var offset = previous?.offset ?: Vec3.ZERO
        var yawOffset = previous?.yawOffset ?: 0.0f
        var started = previous?.started ?: Double.NEGATIVE_INFINITY

        if (previous != null && previous.copy != copy) {
            val dtClamped = (tick - previous.tick).coerceAtMost(LEGACY_POSITION_TICKS)
            val correction = previous.anchor.add(previous.velocity.scale(dtClamped)).subtract(input.anchor)
            val weight = Mth.wrapDegrees(previous.yaw - input.chassisYawDegrees)
            val incoming = if (copy) previous.overlap else null
            val incomingAnchor = incoming?.farAnchor?.add(previous.velocity.scale(dtClamped))
            val validCorrection = correction.lengthSqr() <= MAX_CORRECTION_SQUARED || (
                incoming != null &&
                    incomingAnchor != null &&
                    incomingAnchor.distanceToSqr(input.anchor) <= MAX_CORRECTION_SQUARED &&
                    explainedByLegacyClock(correction, previous.velocity) &&
                    abs(Mth.wrapDegrees(incoming.farYaw - input.chassisYawDegrees)) <= 45.0f
                )
            if (validCorrection && abs(weight) <= 45.0f) {
                offset = correction
                yawOffset = weight
                started = tick
            } else {
                offset = Vec3.ZERO
                yawOffset = 0.0f
            }
        }

        val progress = ((tick - started) / BLEND_TICKS).coerceIn(0.0, 1.0)
        val blend = 1.0 - progress * progress * (3.0 - 2.0 * progress)
        val anchor = input.anchor.add(offset.scale(blend))
        val yaw = input.chassisYawDegrees + yawOffset * blend.toFloat()
        val dt = if (previous == null) 0.0 else tick - previous.tick
        val velocity = if (previous != null && dt > 1.0e-6) {
            anchor.subtract(previous.anchor).scale(1.0 / dt).takeIf { it.lengthSqr() <= MAX_CORRECTION_SQUARED }
                ?: Vec3.ZERO
        } else {
            previous?.velocity ?: Vec3.ZERO
        }

        val validOverlap = overlap?.takeIf {
            !copy &&
                input.mode === VehicleChassisPresentation.Mode.LEGACY &&
                finite(it.farAnchor) &&
                !it.farYaw.isInfinite() && !it.farYaw.isNaN() &&
                finite(it.farAuthority) &&
                finite(it.trackedAuthority) &&
                it.farAuthority.distanceToSqr(it.trackedAuthority) <= MAX_CORRECTION_SQUARED
        }

        states[id] = State(identity, copy, tick, anchor, yaw, velocity, offset, yawOffset, started, validOverlap)
        while (states.size > 256) {
            states.remove(states.keys.first())
        }

        return input.copy(
            pose = input.pose.copy(yawDegrees = yaw, anchor = anchor),
            anchor = anchor,
            chassisYawDegrees = yaw
        )
    }

    private fun explainedByLegacyClock(correction: Vec3, velocity: Vec3): Boolean {
        val speedSquared = velocity.lengthSqr()
        val proj = if (speedSquared > 1.0e-6) correction.dot(velocity) / speedSquared else 0.0
        return correction.subtract(velocity.scale(proj.coerceIn(-10.0, 10.0))).lengthSqr() <= MAX_CORRECTION_SQUARED
    }

    private fun finite(point: Vec3): Boolean =
        !point.x.isInfinite() && !point.x.isNaN() &&
            !point.y.isInfinite() && !point.y.isNaN() &&
            !point.z.isInfinite() && !point.z.isNaN()

    companion object {
        const val BLEND_TICKS: Double = 6.0
        private const val MAX_CORRECTION_SQUARED: Double = 64.0
        private const val LEGACY_POSITION_TICKS: Double = 1.0
    }
}
