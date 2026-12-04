package com.atsuishio.superbwarfare.api.projectile.impact

import com.atsuishio.superbwarfare.Mod
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentSkipListMap
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3

object VehicleImpactOutcomes {
    private val predictors = ConcurrentSkipListMap<String, Registered>()
    private val externallyResolved = ConcurrentHashMap<Pair<EntityType<*>, EntityType<*>>, Boolean>()
    private val missingReported = ConcurrentHashMap<EntityType<*>, IntArray>()

    @JvmStatic
    fun register(id: ResourceLocation, predictor: Predictor) {
        predictors[id.toString()] = Registered(id, predictor)
    }

    @JvmStatic
    fun unregister(id: ResourceLocation) {
        predictors.remove(id.toString())
    }

    @JvmStatic
    fun predict(projectile: Entity, target: Entity, hitVec: Vec3, direction: Vec3): Boolean? {
        for (registered in predictors.values) {
            val result = try {
                registered.predictor.endsFlight(projectile, target, hitVec, direction)
            } catch (e: RuntimeException) {
                Mod.LOGGER.error(
                    "[SBW PROJECTILE] Vehicle impact predictor {} threw for {} hit by {}; the round family's own rule decides what is drawn",
                    registered.id,
                    EntityType.getKey(target.type),
                    EntityType.getKey(projectile.type),
                    e
                )
                null
            }
            if (result != null) return result
        }
        return null
    }

    @JvmStatic
    fun externallyResolved(owner: Entity?, projectile: Projectile, target: Entity, hitVec: Vec3): Boolean {
        return externallyResolved.computeIfAbsent(target.rootVehicle.type to target.type) {
            VehicleImpactVolumes.query(ProjectileImpactContext.entity(owner, projectile, target, hitVec)).isNotEmpty()
        }
    }

    @JvmStatic
    fun reportMissingPredictor(target: Entity, projectile: Entity) {
        val counter = missingReported.computeIfAbsent(target.rootVehicle.type) { IntArray(2) }
        counter[0]++
        val nowSeconds = (System.nanoTime() / 1_000_000_000L).toInt()
        if (counter[1] == 0 || nowSeconds - counter[1] >= 60) {
            Mod.LOGGER.error(
                "[SBW PROJECTILE] {} contact(s) of {} with {} (struck: {}) are resolved by an addon (impact volumes) but no vehicle impact predictor answers for it; the round family's own rule decides what is drawn",
                counter[0],
                EntityType.getKey(projectile.type),
                EntityType.getKey(target.rootVehicle.type),
                EntityType.getKey(target.type)
            )
            counter[0] = 0
            counter[1] = maxOf(nowSeconds, 1)
        }
    }

    @JvmStatic
    fun checkOutcome(projectile: Entity, target: Entity, hitVec: Vec3, predicted: Boolean?, endedFlight: Boolean) {
        if (predicted != null && predicted != endedFlight) {
            Mod.LOGGER.warn(
                "[SBW PROJECTILE] Vehicle impact predictor disagreed with the real outcome: {} {} on {} at ({}, {}, {}): predicted {}, real {}",
                EntityType.getKey(projectile.type),
                projectile.stringUUID,
                EntityType.getKey(target.type),
                java.lang.String.format("%.2f", hitVec.x),
                java.lang.String.format("%.2f", hitVec.y),
                java.lang.String.format("%.2f", hitVec.z),
                if (predicted) "ends" else "passes",
                if (endedFlight) "ends" else "passes"
            )
        }
    }

    fun interface Predictor {
        fun endsFlight(projectile: Entity, target: Entity, hitVec: Vec3, direction: Vec3): Boolean?
    }

    private class Registered(val id: ResourceLocation, val predictor: Predictor)
}
