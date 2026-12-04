package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.config.server.BlastConfig
import com.atsuishio.superbwarfare.tools.ParticleTool
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue

object TntBlast {
    const val CM_SUBMUNITION_KEY = "superbwarfare:cannon_shell#cm_submunition"
    const val AIR_BURST_KEY = "superbwarfare:auto_aimable#air_burst"
    const val HE_BULLET_KEY = "superbwarfare:perk/he_bullet"
    const val MICRO_MISSILE_KEY = "superbwarfare:perk/micro_missile"
    const val FIREFLY_KEY = "superbwarfare:perk/firefly"
    const val HAND_GRENADE_KEY = "superbwarfare:hand_grenade"
    const val RGO_GRENADE_KEY = "superbwarfare:rgo_grenade"
    const val C4_KEY = "superbwarfare:c4"
    const val CLAYMORE_KEY = "superbwarfare:claymore"
    const val BLU_43_KEY = "superbwarfare:blu_43"
    const val EDD_KEY = "superbwarfare:edd"
    const val TM_62_KEY = "superbwarfare:tm_62"
    const val LUNGE_MINE_KEY = "superbwarfare:lunge_mine"
    const val PTKM_1R_KEY = "superbwarfare:ptkm_1r"
    const val PTKM_PROJECTILE_KEY = "superbwarfare:ptkm_projectile"

    data class Plan(
        val kg: Double,
        val parameters: BlastParameters,
        val radii: BlastRadii,
        val penetratorDirection: Vec3?,
    ) {
        val producesShockwave: Boolean
            get() = BlastModel.producesShockwave(kg, parameters)
    }

    @JvmStatic
    fun active(kg: Double): Boolean = BlastModel.valid(kg) && BlastConfig.enabled()

    @JvmStatic
    fun active(entity: Entity?): Boolean = entity != null && active(TntEquivalents.resolve(entity))

    @JvmOverloads
    @JvmStatic
    fun plan(kg: Double, penetratorDirection: Vec3? = null): Plan? {
        if (!active(kg)) return null
        val parameters = BlastConfig.parameters()
        val direction = penetratorDirection
            ?.takeIf {
                it.x.isFinite() && it.y.isFinite() && it.z.isFinite() && it.lengthSqr() > 1.0e-8
            }
            ?.normalize()
        return Plan(kg, parameters, BlastModel.radii(kg, parameters), direction)
    }

    @JvmStatic
    fun configuredCharge(entity: Entity?, config: DoubleValue, key: String): Double {
        entity?.let {
            TntEquivalents.explicit(it)?.let { explicitKg -> return explicitKg }
        }
        return TntDefaults.configured(config, key)
    }

    @JvmStatic
    fun tableCharge(key: String): Double = TntDefaults.get(key) ?: 0.0

    @JvmStatic
    fun fireballRadius(entity: Entity?): Double {
        if (entity == null) return 0.0
        val kg = TntEquivalents.resolve(entity)
        return if (active(kg)) BlastModel.radius(BlastConfig.parameters().fireballK, kg) else 0.0
    }

    @JvmStatic
    fun fireballDiameter(entity: Entity?): Float = (2.0 * fireballRadius(entity)).toFloat()

    @JvmStatic
    fun farQueryRadius(entity: Entity?): Double {
        if (entity == null) return 0.0
        val kg = TntEquivalents.resolve(entity)
        if (!active(kg)) return 0.0
        val parameters = BlastConfig.parameters()
        return BlastModel.queryRadius(BlastModel.radii(kg, parameters), parameters) * 0.5
    }

    @JvmStatic
    fun particleType(
        authored: ParticleTool.ParticleType,
        presentationRadius: Double,
    ): ParticleTool.ParticleType {
        val types = ParticleTool.ParticleType.values()
        val index = BlastModel.presentationTier(presentationRadius).coerceIn(0, types.size - 1)
        val byRadius = types[index]
        return if (byRadius.ordinal > authored.ordinal) byRadius else authored
    }

    @JvmStatic
    fun presentationRadius(entity: Entity?): Double {
        if (entity == null) return 0.0
        val kg = TntEquivalents.resolve(entity)
        return if (active(kg)) BlastModel.radii(kg, BlastConfig.parameters()).severe else 0.0
    }
}
