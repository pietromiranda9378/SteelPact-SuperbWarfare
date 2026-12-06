package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.tools.VectorTool
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

object NominalProjectileMotion {
    @JvmStatic
    fun launchSpeed(data: GunData, level: Level, position: Vec3): Double {
        val configured = data.get(GunProp.VELOCITY).toFloat()
        return (if (VectorTool.isInLiquid(level, position)) 2.0F + 0.05F * configured else configured).toDouble()
    }

    @JvmStatic
    fun initialMotion(direction: Vec3, launchSpeed: Double, inheritedPlatformMotion: Vec3): Vec3 {
        return direction.normalize().scale(launchSpeed).add(inheritedPlatformMotion)
    }

    @JvmStatic
    fun afterStep(currentMotion: Vec3, gravityPerTick: Double): Vec3 {
        return currentMotion.add(0.0, -gravityPerTick, 0.0)
    }

    @JvmStatic
    fun afterFastThrowableAirStep(currentMotion: Vec3, gravityPerTick: Double): Vec3 {
        val vanillaResult = currentMotion.scale(0.99F.toDouble()).add(0.0, -gravityPerTick, 0.0)
        return finiteThrowableStep(vanillaResult, gravityPerTick, 0.99F, gravityPerTick)
            ?: afterVanillaThrowableStep(vanillaResult, gravityPerTick, 0.99F, gravityPerTick)
    }

    @JvmStatic
    fun afterAirStep(currentMotion: Vec3, gravityPerTick: Double, model: NominalMotionModel): Vec3 {
        return when (model) {
            NominalMotionModel.DIRECT_LINEAR_GRAVITY -> afterStep(currentMotion, gravityPerTick)
            NominalMotionModel.FAST_THROWABLE_LINEAR_GRAVITY_AIR -> afterFastThrowableAirStep(currentMotion, gravityPerTick)
        }
    }

    @JvmStatic
    fun afterVanillaThrowableStep(
        vanillaResultMotion: Vec3,
        vanillaGravity: Double,
        vanillaDrag: Float,
        configuredGravity: Double,
    ): Vec3 {
        return vanillaResultMotion.add(0.0, vanillaGravity, 0.0)
            .scale((1.0F / vanillaDrag).toDouble())
            .add(0.0, -configuredGravity, 0.0)
    }

    @JvmStatic
    fun finiteThrowableStep(
        v: Vec3,
        vanillaGravity: Double,
        vanillaDrag: Float,
        configuredGravity: Double,
    ): Vec3? {
        val inverseDrag = (1.0F / vanillaDrag).toDouble()
        if (v.javaClass == Vec3::class.java &&
            v.x.isFinite() &&
            v.y.isFinite() &&
            v.z.isFinite() &&
            vanillaGravity.isFinite() &&
            configuredGravity.isFinite() &&
            vanillaDrag.isFinite() &&
            inverseDrag.isFinite()
        ) {
            return Vec3(
                v.x * inverseDrag,
                (v.y + vanillaGravity) * inverseDrag - configuredGravity,
                v.z * inverseDrag
            )
        }
        return null
    }
}
