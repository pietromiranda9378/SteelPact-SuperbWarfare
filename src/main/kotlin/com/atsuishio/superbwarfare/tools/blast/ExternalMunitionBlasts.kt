package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftHitRules
import com.atsuishio.superbwarfare.api.projectile.HeavyWarheadBlastPolicy
import com.atsuishio.superbwarfare.config.server.BlastConfig
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ExperienceOrb
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.level.ExplosionEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(bus = EventBusSubscriber.Bus.FORGE)
object ExternalMunitionBlasts {
    private const val EXTERNAL_KEY = "SbwExternalMunition"
    private const val DETONATED_KEY = "SbwExternalMunitionDetonated"
    private const val SHAPED_BLAST_KEY = "SbwExternalShapedBlast"
    private const val HIT_CLASS_KEY = "SbwExternalAirHitClass"

    private val capture = ThreadLocal<MutableList<Entity>?>()

    @JvmStatic
    fun storeHitClass(store: JsonObject): AircraftHitRules.MissileClass? {
        store.get("AirHitClass")?.asString?.let {
            return AircraftHitRules.MissileClass.valueOf(it)
        }
        if (store.get("Category")?.asString != "AIR_TO_AIR") {
            return null
        }
        return when (store.getAsJsonObject("Guidance")?.get("Mode")?.asString) {
            "SEMI_ACTIVE_RADAR", "ACTIVE_RADAR" -> AircraftHitRules.MissileClass.MEDIUM
            "INFRARED" -> AircraftHitRules.MissileClass.SHORT
            else -> null
        }
    }

    @JvmStatic
    fun hitClass(entity: Entity): AircraftHitRules.MissileClass? {
        if (!isExternal(entity)) return null
        val name = entity.persistentData.getString(HIT_CLASS_KEY).takeIf { it.isNotEmpty() } ?: return null
        return runCatching { AircraftHitRules.MissileClass.valueOf(name) }.getOrNull()
    }

    @JvmStatic
    fun storeCharge(store: JsonObject): Double {
        val value = store.getAsJsonObject("Flight")?.get("TntEquivalentKg")
            ?: store.get("TntEquivalentKg")
        val raw = runCatching { value?.asDouble ?: 0.0 }.getOrDefault(0.0)
        return TntEquivalents.sanitize(raw)
    }

    @JvmStatic
    fun storeShapedBlast(store: JsonObject): JsonObject? =
        store.getAsJsonObject("Flight")
            ?.get("ShapedVehicleBlast")
            ?.takeIf { it.isJsonObject }
            ?.asJsonObject

    @JvmStatic
    fun <T> launch(level: Level, kg: Double, action: () -> T): T =
        launch(level, kg, null, action)

    @JvmStatic
    fun <T> launch(level: Level, kg: Double, shapedBlast: JsonObject?, action: () -> T): T =
        launch(level, kg, shapedBlast, null, action)

    @JvmStatic
    fun <T> launch(
        level: Level,
        kg: Double,
        shapedBlast: JsonObject?,
        hitClass: AircraftHitRules.MissileClass?,
        action: () -> T,
    ): T {
        if (level.isClientSide || !TntBlast.active(kg) || !BlastConfig.externalMunitionBlasts()) {
            return action()
        }
        val previous = capture.get()
        val spawned = ArrayList<Entity>(2)
        capture.set(spawned)
        return try {
            action()
        } finally {
            capture.set(previous)
            val munition = spawned.firstOrNull { it is Projectile } ?: spawned.firstOrNull()
            if (munition != null && munition.isAlive) {
                TntEquivalents.set(munition, kg)
                munition.persistentData.putBoolean(EXTERNAL_KEY, true)
                shapedBlast?.let { munition.persistentData.putString(SHAPED_BLAST_KEY, it.toString()) }
                hitClass?.let { munition.persistentData.putString(HIT_CLASS_KEY, it.name) }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    fun onJoin(event: EntityJoinLevelEvent) {
        val spawned = capture.get() ?: return
        if (!event.level.isClientSide && !event.loadedFromDisk() && !event.isCanceled) {
            val entity = event.entity
            if (entity !is Player && entity !is VehicleEntity && entity !is ItemEntity && entity !is ExperienceOrb) {
                spawned.add(entity)
            }
        }
    }

    @SubscribeEvent
    fun onDetonate(event: ExplosionEvent.Detonate) {
        val explosion = event.explosion
        if (explosion is CustomExplosion || event.level.isClientSide) return
        val source = explosion.directSourceEntity ?: explosion.exploder ?: return
        if (!claim(source)) return
        val kg = TntEquivalents.resolve(source)
        if (TntBlast.active(kg)) {
            event.affectedEntities.clear()
            event.affectedBlocks.clear()
            schedule(source, explosion.position, kg)
        }
    }

    @SubscribeEvent
    fun onLeave(event: EntityLeaveLevelEvent) {
        val entity = event.entity
        if (event.level.isClientSide) return
        val reason = entity.removalReason
        if ((reason === Entity.RemovalReason.KILLED || reason === Entity.RemovalReason.DISCARDED) && claim(entity)) {
            val kg = TntEquivalents.resolve(entity)
            if (TntBlast.active(kg)) {
                schedule(entity, entity.position(), kg)
            }
        }
    }

    @JvmStatic
    fun isExternal(entity: Entity?): Boolean =
        entity?.persistentData?.getBoolean(EXTERNAL_KEY) == true

    @JvmStatic
    fun shapedBlast(entity: Entity): HeavyWarheadBlastPolicy? {
        val raw = entity.persistentData.getString(SHAPED_BLAST_KEY)
        if (raw.isEmpty()) return null
        return runCatching {
            HeavyWarheadBlastPolicy.parse(JsonParser.parseString(raw).asJsonObject)
        }.getOrNull()
    }

    @JvmStatic
    fun ownsVehicleDamage(source: DamageSource): Boolean =
        source.directEntity?.persistentData?.contains(SHAPED_BLAST_KEY) == true

    private fun claim(entity: Entity): Boolean {
        val data = entity.persistentData
        if (data.getBoolean(EXTERNAL_KEY) && !data.getBoolean(DETONATED_KEY)) {
            data.putBoolean(DETONATED_KEY, true)
            return true
        }
        return false
    }

    private fun schedule(source: Entity, at: Vec3, kg: Double) {
        if (source.level() is ServerLevel) {
            val attacker = (source as? Projectile)?.owner
            Mod.queueServerWork(0) {
                CustomExplosion.Builder(source)
                    .attacker(attacker ?: source)
                    .position(at)
                    .damage(0f)
                    .radius(0f)
                    .tntEquivalent(kg)
                    .emitFx(false)
                    .explode()
            }
        }
    }
}
