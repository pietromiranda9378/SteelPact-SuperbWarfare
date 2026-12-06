package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.phys.Vec3

object BallisticPass {
    @JvmStatic
    fun after(
        round: SmoothedBallisticProjectile,
        stepStart: Vec3,
        stepVelocity: Vec3,
        factor: Double,
        tick: Int
    ): Step {
        require(factor.isFinite() && factor > 0.0) {
            "Pass velocity factor $factor of ${round.javaClass.name} on step $tick"
        }
        val scaled = stepVelocity.scale(factor)
        return Step(stepStart.add(scaled), round.ballisticStepAt(tick, scaled))
    }

    class Step(val end: Vec3, val velocity: Vec3)
}
