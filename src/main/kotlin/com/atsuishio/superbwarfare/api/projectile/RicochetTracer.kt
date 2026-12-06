package com.atsuishio.superbwarfare.api.projectile

import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3

object RicochetTracer {
    const val SPEED_FACTOR: Double = 0.5
    private val DEFAULT_RGB: FloatArray = floatArrayOf(1.0f, 0.62f, 0.3f)

    @JvmStatic
    fun tracerVelocity(reflected: Vec3): Vec3 {
        val v = reflected.scale(SPEED_FACTOR)
        val speed = v.length()
        return if (speed > 64.0) v.scale(64.0 / speed) else v
    }

    @JvmStatic
    fun send(projectile: Projectile, from: Vec3, reflected: Vec3) {
    }
}
