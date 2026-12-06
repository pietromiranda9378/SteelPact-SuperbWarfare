package com.atsuishio.superbwarfare.api.vehicle.flight

import kotlin.math.max
import net.minecraft.world.phys.Vec3

object FixedWingImpactModel {
    const val BODY_LETHAL_NORMAL_SPEED = 6.0
    private const val BODY_SAFE_NORMAL_SPEED = 0.2
    const val GEAR_SAFE_SINK_SPEED = 3.0
    const val GEAR_LETHAL_SINK_SPEED = 9.0
    private const val GEAR_MAX_SINK_DAMAGE = 0.6
    const val GEAR_STRIKE_SAFE_SPEED = 3.0
    const val GEAR_STRIKE_LETHAL_SPEED = 30.0
    private const val GEAR_MAX_STRIKE_DAMAGE = 0.5
    const val ROLL_SCRAPE_NORMAL_SPEED = 1.5
    private const val ROLL_SCRAPE_MAX_DAMAGE = 0.02
    const val WING_SHEAR_NORMAL_SPEED = 3.0

    data class Damage(val healthFraction: Double, val destructive: Boolean)

    fun afterWingLoss(
        detachedWings: Int,
        complete: Boolean,
        bodyContact: Boolean,
        gearImpactSpeed: Double,
        totalSpeedSquared: Double,
        ordinary: Damage
    ): Damage {
        if (detachedWings == 0 || !complete) return ordinary
        return if ((bodyContact && totalSpeedSquared >= 4.0) || gearImpactSpeed >= 0.1) {
            Damage(1.0, true)
        } else {
            ordinary
        }
    }

    @JvmOverloads
    fun evaluate(
        normalSpeedSquared: Double,
        totalSpeedSquared: Double,
        safeGearContact: Boolean,
        groundRoll: Boolean = false
    ): Damage {
        require(normalSpeedSquared.isFinite() && normalSpeedSquared >= 0.0)
        require(totalSpeedSquared.isFinite() && totalSpeedSquared >= normalSpeedSquared)

        if (safeGearContact) {
            return graded(normalSpeedSquared, GEAR_SAFE_SINK_SPEED, GEAR_LETHAL_SINK_SPEED, GEAR_MAX_SINK_DAMAGE)
        }
        if (normalSpeedSquared >= BODY_LETHAL_NORMAL_SPEED * BODY_LETHAL_NORMAL_SPEED) {
            return Damage(1.0, true)
        }
        val impact = ((normalSpeedSquared - BODY_SAFE_NORMAL_SPEED * BODY_SAFE_NORMAL_SPEED) /
            (BODY_LETHAL_NORMAL_SPEED * BODY_LETHAL_NORMAL_SPEED - BODY_SAFE_NORMAL_SPEED * BODY_SAFE_NORMAL_SPEED)).coerceIn(0.0, 1.0)
        return if (groundRoll && normalSpeedSquared < ROLL_SCRAPE_NORMAL_SPEED * ROLL_SCRAPE_NORMAL_SPEED) {
            val scrape = if (totalSpeedSquared >= 4.0) 0.002 + 0.01 * totalSpeedSquared / 3600.0 else 0.0
            Damage(max(impact, scrape).coerceAtMost(ROLL_SCRAPE_MAX_DAMAGE), false)
        } else {
            val slide = if (totalSpeedSquared >= 4.0) (0.005 + 0.1 * totalSpeedSquared / 3600.0).coerceAtMost(0.25) else 0.0
            Damage(max(impact, slide), false)
        }
    }

    fun gearStrike(normalSpeedSquared: Double): Damage {
        require(normalSpeedSquared.isFinite() && normalSpeedSquared >= 0.0)
        return graded(normalSpeedSquared, GEAR_STRIKE_SAFE_SPEED, GEAR_STRIKE_LETHAL_SPEED, GEAR_MAX_STRIKE_DAMAGE)
    }

    fun shearsWing(incoming: Vec3, contactNormal: Vec3): Boolean {
        return max(0.0, -incoming.dot(contactNormal)) * 20.0 >= WING_SHEAR_NORMAL_SPEED
    }

    fun strongest(first: Damage, second: Damage): Damage {
        return Damage(max(first.healthFraction, second.healthFraction), first.destructive || second.destructive)
    }

    private fun graded(normalSpeedSquared: Double, safe: Double, lethal: Double, maximum: Double): Damage {
        return if (normalSpeedSquared >= lethal * lethal) {
            Damage(1.0, true)
        } else {
            Damage(maximum * ((normalSpeedSquared - safe * safe) / (lethal * lethal - safe * safe)).coerceIn(0.0, 1.0), false)
        }
    }
}
