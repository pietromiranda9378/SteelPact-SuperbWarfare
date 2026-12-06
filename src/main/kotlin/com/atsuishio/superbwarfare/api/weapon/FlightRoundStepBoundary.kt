package com.atsuishio.superbwarfare.api.weapon

import net.minecraft.world.phys.Vec3

internal class FlightRoundStepBoundary(position: Vec3, velocity: Vec3) {
    private var endPosition: Vec3 = position
    private var endVelocity: Vec3 = velocity

    fun changedBeforeStep(position: Vec3, velocity: Vec3): Boolean {
        return position != endPosition || velocity != endVelocity
    }

    fun complete(position: Vec3, velocity: Vec3) {
        endPosition = position
        endVelocity = velocity
    }
}
