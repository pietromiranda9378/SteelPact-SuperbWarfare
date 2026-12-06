package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.abs
import kotlin.math.roundToLong

class HelicopterThrust {
    private var thrustSteps: Int = 0
    private var pinned: Boolean = false

    fun thrust(): Double = thrustSteps / STEPS.toDouble()

    fun onMark(): Boolean = thrustSteps == MARK

    fun atZero(): Boolean = thrustSteps == 0

    fun move(thrustUp: Boolean, thrustDown: Boolean) {
        if (pinned) return
        thrustSteps = when {
            thrustUp != thrustDown -> clampSteps(thrustSteps + if (thrustUp) THRUST_STEP else -THRUST_STEP)
            thrustSteps > MARK -> maxOf(MARK, thrustSteps - RETURN_STEP)
            thrustSteps in 1 until MARK -> minOf(MARK, thrustSteps + RETURN_STEP)
            else -> thrustSteps
        }
    }

    fun parkOnTheGround() {
        if (pinned) return
        thrustSteps = 0
    }

    fun centreInTheAir() {
        if (pinned) return
        if (thrustSteps > 0) {
            thrustSteps = MARK
        }
    }

    fun takeOverInTheAir() {
        if (pinned) return
        thrustSteps = MARK
    }

    fun reset() {
        pinned = false
        thrustSteps = 0
    }

    fun pinThrustForTest(thrustShare: Double) {
        thrustSteps = exactStep(thrustShare)
        pinned = true
    }

    companion object {
        const val STEPS: Int = 1200
        const val DT: Double = 0.05
        const val THRUST_PER_SECOND: Double = 0.4
        const val THRUST_RETURN_PER_SECOND: Double = 0.15
        const val HOVER_MARK: Double = 0.5
        const val MARK: Int = 600

        @JvmField
        val THRUST_STEP: Int = HelicopterLevers.steps(THRUST_PER_SECOND, "THRUST_PER_SECOND")

        @JvmField
        val RETURN_STEP: Int = HelicopterLevers.steps(THRUST_RETURN_PER_SECOND, "THRUST_RETURN_PER_SECOND")

        @JvmStatic
        fun liftDemand(thrustShare: Double, floor: Double, trim: Double): Double =
            HelicopterLevers.liftDemand(thrustShare, floor, trim)

        private fun exactStep(share: Double): Int {
            val exact = share * STEPS
            val whole = if (exact.isFinite()) exact.roundToLong() else -1L
            require(exact.isFinite() && whole in 0L..STEPS.toLong() && abs(exact - whole) <= 1.0E-9) {
                "Helicopter thrust: $share is not a whole step of 1/1200"
            }
            return whole.toInt()
        }

        private fun clampSteps(steps: Int): Int = steps.coerceIn(0, STEPS)
    }
}
