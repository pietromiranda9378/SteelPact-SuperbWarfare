package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.max
import kotlin.math.min

object BaseHelicopterPower {
    const val FULL = 0.12
    const val STARTED = 0.045
    const val FLOOR_PER_LIFT = 0.058
    const val LIFT_FACTOR = 0.66
    const val UP_PER_TICK = 0.007
    const val DOWN_PER_TICK = 0.005
    const val MIN_UP = 0.2
    const val ROTOR_PER_POWER = 0.9972285350036032

    @JvmStatic
    fun target(throttle: Double, collective: Double, onGround: Boolean, liftSpeed: Double, gravity: Double, upY: Double): Double {
        require(throttle.isFinite() && throttle in 0.0..1.0) { "Base helicopter levers: throttle $throttle" }
        require(collective.isFinite() && collective in 0.0..1.0) { "Base helicopter levers: collective $collective" }
        require(liftSpeed.isFinite() && liftSpeed > 0.0) { "Base helicopter levers: LiftSpeed $liftSpeed is not above 0" }
        require(gravity.isFinite() && gravity >= 0.0) { "Base helicopter levers: gravity $gravity per tick" }
        require(upY.isFinite()) { "Base helicopter levers: rotor axis up $upY is not a number" }

        val floor = FLOOR_PER_LIFT / liftSpeed
        val hold = gravity / (LIFT_FACTOR * liftSpeed * max(upY, MIN_UP) * ROTOR_PER_POWER)
        require(floor < hold || hold >= FULL) {
            "Base helicopter levers: S's floor $floor is not below the power that holds height $hold (LiftSpeed $liftSpeed, gravity $gravity): the hover mark would not hold height"
        }

        val trim = min(hold, FULL)
        val raw = if (onGround && collective <= 0.5) {
            min(STARTED, min(floor, trim))
        } else {
            HelicopterLevers.liftDemand(collective, min(floor, trim) / FULL, trim / FULL) * FULL
        }
        return min(raw, throttle * FULL)
    }

    @JvmStatic
    fun step(power: Double, target: Double, increment: Double, decrement: Double): Double {
        require(power.isFinite() && target.isFinite()) { "Base helicopter levers: power $power, target $target" }
        require(increment.isFinite() && increment > 0.0 && decrement.isFinite() && decrement > 0.0) {
            "Base helicopter levers: Increment $increment, Decrement $decrement must be above 0"
        }
        return (power + (target - power).coerceIn(-DOWN_PER_TICK * decrement, UP_PER_TICK * increment)).coerceIn(0.0, FULL)
    }
}
