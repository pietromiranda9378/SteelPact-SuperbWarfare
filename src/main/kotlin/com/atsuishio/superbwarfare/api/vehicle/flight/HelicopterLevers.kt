package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.abs
import kotlin.math.roundToLong

class HelicopterLevers {
    private var throttleSteps: Int = 0
    private var collectiveSteps: Int = MARK
    private var pinned: Boolean = false

    fun throttle(): Double = throttleSteps / STEPS.toDouble()

    fun collective(): Double = collectiveSteps / STEPS.toDouble()

    fun collectiveOnMark(): Boolean = collectiveSteps == MARK

    fun move(throttleUp: Boolean, throttleDown: Boolean, collectiveUp: Boolean, collectiveDown: Boolean) {
        if (pinned) return
        if (throttleUp != throttleDown) {
            throttleSteps = clampSteps(throttleSteps + if (throttleUp) THROTTLE_STEP else -THROTTLE_STEP)
        }
        collectiveSteps = when {
            collectiveUp != collectiveDown -> clampSteps(collectiveSteps + if (collectiveUp) COLLECTIVE_STEP else -COLLECTIVE_STEP)
            collectiveSteps > MARK -> maxOf(MARK, collectiveSteps - RETURN_STEP)
            collectiveSteps < MARK -> minOf(MARK, collectiveSteps + RETURN_STEP)
            else -> collectiveSteps
        }
    }

    fun parkOnTheGround() {
        if (pinned) return
        throttleSteps = 0
        collectiveSteps = 0
    }

    fun centreCollective() {
        if (pinned) return
        collectiveSteps = MARK
    }

    fun takeOverInTheAir() {
        if (pinned) return
        throttleSteps = STEPS
        collectiveSteps = MARK
    }

    fun reset() {
        pinned = false
        throttleSteps = 0
        collectiveSteps = MARK
    }

    fun pinForTest(throttleShare: Double, collectiveShare: Double) {
        throttleSteps = exactStep(throttleShare, "throttle")
        collectiveSteps = exactStep(collectiveShare, "collective")
        pinned = true
    }

    companion object {
        const val STEPS: Int = 1200
        const val DT: Double = 0.05
        const val THROTTLE_PER_SECOND: Double = 0.5
        const val COLLECTIVE_PER_SECOND: Double = 0.4
        const val COLLECTIVE_RETURN_PER_SECOND: Double = 0.15
        const val HOVER_MARK: Double = 0.5
        const val MARK: Int = 600

        @JvmField
        val THROTTLE_STEP: Int = steps(THROTTLE_PER_SECOND, "THROTTLE_PER_SECOND")

        @JvmField
        val COLLECTIVE_STEP: Int = steps(COLLECTIVE_PER_SECOND, "COLLECTIVE_PER_SECOND")

        @JvmField
        val RETURN_STEP: Int = steps(COLLECTIVE_RETURN_PER_SECOND, "COLLECTIVE_RETURN_PER_SECOND")

        fun steps(perSecond: Double, name: String): Int {
            val exact = perSecond * DT * STEPS
            val whole = if (exact.isFinite()) exact.roundToLong() else 0L
            check(exact.isFinite() && whole in 1L..STEPS.toLong() && abs(exact - whole) <= 1.0E-9) {
                "Helicopter levers: $name = $perSecond per second is $exact steps of 1/1200 per tick; it must be a whole number from 1 to 1200 (a multiple of ${1.0 / (STEPS * DT)} per second) (file HelicopterLevers.kt)"
            }
            return whole.toInt()
        }

        fun liftDemand(collectiveShare: Double, floor: Double, trim: Double): Double = when {
            collectiveShare <= 0.0 -> floor
            collectiveShare >= 1.0 -> 1.0
            collectiveShare == HOVER_MARK -> trim
            collectiveShare < HOVER_MARK -> floor + (trim - floor) * (collectiveShare / HOVER_MARK)
            else -> trim + (1.0 - trim) * ((collectiveShare - HOVER_MARK) / (1.0 - HOVER_MARK))
        }

        private fun exactStep(share: Double, what: String): Int {
            val exact = share * STEPS
            val whole = if (exact.isFinite()) exact.roundToLong() else -1L
            require(exact.isFinite() && whole in 0L..STEPS.toLong() && abs(exact - whole) <= 1.0E-9) {
                "Helicopter levers: $what $share is not a whole step of 1/1200"
            }
            return whole.toInt()
        }

        private fun clampSteps(steps: Int): Int = steps.coerceIn(0, STEPS)
    }
}
