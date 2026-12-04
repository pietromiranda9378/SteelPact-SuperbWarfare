package com.atsuishio.superbwarfare.client.camera

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent
import java.util.ArrayDeque
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.pow

class FixedWingCameraMotion {
    private val yaw = Axis()
    private val pitch = Axis()
    private var frame: Long = Long.MIN_VALUE
    private var nanos: Long = 0L
    private var angles: Pair<Double, Double> = 0.0 to 0.0
    private val targets = ArrayDeque<TargetSample>()

    private fun delayedTarget(
        now: Long,
        targetYaw: Double,
        targetPitch: Double,
        baseYaw: Double,
        basePitch: Double
    ): TargetSample {
        if (targets.isEmpty()) {
            targets.add(TargetSample(now - CHASE_DELAY_NANOS, baseYaw + yaw.value, basePitch + pitch.value))
        }

        val last = targets.last
        if (now - last.nanos < 1_000_000L) {
            targets.removeLast()
            targets.add(TargetSample(last.nanos, targetYaw, targetPitch))
        } else {
            targets.add(TargetSample(now, targetYaw, targetPitch))
        }

        val cutoff = now - CHASE_DELAY_NANOS
        while (targets.size > 1) {
            val first = targets.removeFirst()
            if (targets.first.nanos > cutoff) {
                targets.addFirst(first)
                break
            }
        }

        return targets.first
    }

    fun advance(
        frameId: Long,
        nowNanos: Long,
        target: FixedWingPilotIntent?,
        baseYaw: Double,
        basePitch: Double,
        strength: Double,
        manual: Boolean
    ) {
        if (frame == frameId) return
        val seconds = if (frame == Long.MIN_VALUE) 0.0 else (nowNanos - nanos) * 1.0E-9
        frame = frameId
        nanos = nowNanos

        if (!baseYaw.isFinite() ||
            !basePitch.isFinite() ||
            !strength.isFinite() ||
            strength <= 0.0 ||
            target == null ||
            !seconds.isFinite() ||
            seconds < 0.0
        ) {
            yaw.reset()
            pitch.reset()
            targets.clear()
            angles = 0.0 to 0.0
            return
        }

        val dt = if (seconds > 0.25) {
            yaw.stop()
            pitch.stop()
            targets.clear()
            0.0
        } else {
            seconds.coerceAtMost(MAX_FRAME_GAP_SECONDS)
        }

        fun distance(y: Double, p: Double): Double {
            return wrap(y - baseYaw - yaw.value).pow(2) + wrap(p - basePitch - pitch.value).pow(2)
        }

        var aimYaw = Math.toDegrees(atan2(-target.directionX, target.directionZ))
        var aimPitch = Math.toDegrees(atan2(-target.directionY, hypot(target.directionX, target.directionZ)))
        val alternateYaw = aimYaw + 180.0
        val alternatePitch = 180.0 - aimPitch
        if (distance(alternateYaw, alternatePitch) < distance(aimYaw, aimPitch)) {
            aimYaw = alternateYaw
            aimPitch = alternatePitch
        }

        val delayed = delayedTarget(nowNanos, aimYaw, aimPitch, baseYaw, basePitch)
        val desiredYaw = yaw.value + wrap(delayed.yaw - baseYaw - yaw.value)
        val desiredPitch = pitch.value + wrap(delayed.pitch - basePitch - pitch.value)
        val frequency = 12.0 + 24.0 * strength.coerceIn(0.0, 1.0)
        yaw.advance(desiredYaw, dt, frequency)
        pitch.advance(desiredPitch, dt, frequency)
        angles = yaw.value to pitch.value
    }

    fun sample(): Pair<Double, Double> = angles

    fun reset() {
        yaw.reset()
        pitch.reset()
        targets.clear()
        angles = 0.0 to 0.0
        frame = Long.MIN_VALUE
        nanos = 0L
    }

    private class Axis {
        var value: Double = 0.0
            internal set
        var velocity: Double = 0.0
            internal set

        fun advance(target: Double, seconds: Double, frequency: Double) {
            val error = value - target
            val impulse = (velocity + frequency * error) * seconds
            val decay = exp(-frequency * seconds)
            value = target + (error + impulse) * decay
            velocity = (velocity - frequency * impulse) * decay
            if (abs(value - target) < 1.0E-8 && abs(velocity) < 1.0E-8) {
                value = target
                velocity = 0.0
            }
        }

        fun stop() {
            velocity = 0.0
        }

        fun reset() {
            value = 0.0
            velocity = 0.0
        }
    }

    private data class TargetSample(
        val nanos: Long,
        val yaw: Double,
        val pitch: Double
    )

    companion object {
        private const val CHASE_DELAY_NANOS = 75_000_000L
        private const val MAX_FRAME_GAP_SECONDS = 0.1

        private fun wrap(degrees: Double): Double {
            return ((degrees + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
        }
    }
}
