package com.atsuishio.superbwarfare.client.camera

import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.tan

class VehicleZoomSmoother @JvmOverloads constructor(
    private val ratePerSecond: Double = DEFAULT_RATE_PER_SECOND
) {
    var current: Double = 1.0
        private set

    private var lastTimeNanos: Long = Long.MIN_VALUE
    private var contextVehicleId: Int = NO_CONTEXT
    private var contextSeatIndex: Int = NO_CONTEXT
    private var contextMode: Mode = Mode.NONE

    fun reset() {
        current = 1.0
        lastTimeNanos = Long.MIN_VALUE
        contextVehicleId = NO_CONTEXT
        contextSeatIndex = NO_CONTEXT
        contextMode = Mode.NONE
    }

    fun sample(
        vehicleId: Int,
        seatIndex: Int,
        mode: Mode,
        targetMagnification: Double,
        nowNanos: Long,
        advance: Boolean = true
    ): Double {
        val clampedTarget = sanitize(targetMagnification)
        if (vehicleId != contextVehicleId || seatIndex != contextSeatIndex || mode != contextMode) {
            contextVehicleId = vehicleId
            contextSeatIndex = seatIndex
            contextMode = mode
            current = 1.0
            lastTimeNanos = nowNanos
            return current
        }
        if (!advance) {
            return current
        }
        val dtSeconds = if (lastTimeNanos == Long.MIN_VALUE) {
            0.0
        } else {
            ((nowNanos - lastTimeNanos) * 1.0E-9).coerceIn(0.0, MAX_STEP_SECONDS)
        }
        lastTimeNanos = nowNanos
        current = step(current, clampedTarget, dtSeconds, ratePerSecond)
        return current
    }

    fun currentForSeat(vehicleId: Int, seatIndex: Int): Double {
        return if (vehicleId == contextVehicleId && seatIndex == contextSeatIndex) current else 1.0
    }

    enum class Mode {
        NONE,
        OPTICAL,
        POD
    }

    companion object {
        const val DEFAULT_RATE_PER_SECOND: Double = 14.0
        private const val MAX_STEP_SECONDS: Double = 0.25
        private const val SNAP_LOG_EPSILON: Double = 1.0E-4
        private const val NO_CONTEXT: Int = Int.MIN_VALUE

        @JvmStatic
        fun sanitize(magnification: Double): Double {
            return if (magnification.isFinite() && magnification > 1.0) magnification else 1.0
        }

        @JvmStatic
        fun step(
            current: Double,
            target: Double,
            dtSeconds: Double,
            ratePerSecond: Double = DEFAULT_RATE_PER_SECOND
        ): Double {
            val cur = sanitize(current)
            val tgt = sanitize(target)
            if (dtSeconds <= 0.0 || !dtSeconds.isFinite()) {
                return cur
            }
            if (!ratePerSecond.isFinite() || ratePerSecond <= 0.0) {
                return tgt
            }
            val logCur = ln(cur)
            val logTgt = ln(tgt)
            val delta = logTgt - logCur
            if (abs(delta) <= SNAP_LOG_EPSILON) {
                return tgt
            }
            val nextLog = logCur + delta * (1.0 - exp(-ratePerSecond * dtSeconds))
            return if (abs(logTgt - nextLog) <= SNAP_LOG_EPSILON) tgt else exp(nextLog)
        }

        @JvmStatic
        fun applyOpticalFov(baseFovDegrees: Double, magnification: Double): Double {
            val mag = sanitize(magnification)
            return if (mag <= 1.0) baseFovDegrees else baseFovDegrees / mag
        }

        @JvmStatic
        fun applyPodFov(baseFovDegrees: Double, magnification: Double): Double {
            val mag = sanitize(magnification)
            return if (mag <= 1.0) {
                baseFovDegrees
            } else {
                Math.toDegrees(2.0 * atan(tan(Math.toRadians(baseFovDegrees) / 2.0) / mag))
            }
        }
    }
}
