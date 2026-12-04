package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.vehicle.weapon.GroundSamLauncher
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.Entity
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.lang.reflect.Method
import java.util.WeakHashMap

@EventBusSubscriber(modid = "superbwarfare")
object AircraftMobileRadar {
    const val MAX_RANGE: Int = 5000
    private val states = WeakHashMap<VehicleEntity, RadarState>()

    private val api: Pair<Method, Method>? by lazy {
        runCatching {
            val cls = Class.forName("dev.ballistics.MobileRadarHooks")
            cls.getMethod("setRadar", Entity::class.java, Int::class.javaPrimitiveType) to
                cls.getMethod("clearRadar", Entity::class.java)
        }.getOrNull()
    }

    internal val ffaMaxRange: Int by lazy {
        runCatching {
            Class.forName("dev.ballistics.MobileRadarHooks").getField("MAX_RANGE").getInt(null)
        }.getOrDefault(4096)
    }

    private fun currentRevision(): Long {
        return AircraftArmamentRegistry.revision * 31L + GroundSamLauncher.revision
    }

    private fun resolveConfig(vehicle: VehicleEntity, state: RadarState, revision: Long) {
        if (state.defRevision == revision) return
        val radar = AircraftArmamentManager.definition(vehicle)?.getAsJsonObject("Radar")
        val groundRange = if (radar == null) GroundSamLauncher.radarRange(vehicle) else null
        val enabledByDef = radar?.get("Enabled")?.asBoolean == true || groundRange != null
        val resolvedRange = if (enabledByDef) {
            val raw = groundRange ?: radar?.get("Range")?.asInt ?: 1000
            raw.coerceAtMost(ffaMaxRange)
        } else {
            0
        }
        state.hasRadar = enabledByDef
        state.range = resolvedRange
        state.defRevision = revision
    }

    private fun update(vehicle: VehicleEntity, state: RadarState, revision: Long) {
        if (state.defRevision != revision) {
            resolveConfig(vehicle, state, revision)
        }
        if (!state.hasRadar && !state.ffaRegistered) {
            state.enabled = false
            return
        }
        val shouldRegister = !vehicle.isRemoved &&
            !vehicle.isWreck &&
            vehicle.health > 0.0f &&
            state.hasRadar &&
            state.range >= 16
        val targetRange = if (shouldRegister) state.range else -1
        state.enabled = shouldRegister && !vehicle.persistentData.getBoolean("FfaRadarOff")
        if (shouldRegister != state.ffaRegistered || targetRange != state.ffaRange) {
            runCatching {
                if (shouldRegister) {
                    api?.first?.invoke(null, vehicle, targetRange)
                } else {
                    api?.second?.invoke(null, vehicle)
                }
            }
            state.ffaRegistered = shouldRegister
            state.ffaRange = targetRange
        }
    }

    @JvmStatic
    fun refresh(vehicle: VehicleEntity) {
        if (vehicle.level().isClientSide) return
        val state = states.getOrPut(vehicle) { RadarState() }
        update(vehicle, state, currentRevision())
    }

    @JvmStatic
    fun isRadarEmitting(vehicle: VehicleEntity): Boolean {
        val state = states[vehicle] ?: return false
        return state.hasRadar && state.enabled
    }

    @JvmStatic
    fun hasRadar(vehicle: VehicleEntity): Boolean {
        return states[vehicle]?.hasRadar == true
    }

    @SubscribeEvent
    fun joined(event: EntityJoinLevelEvent) {
        tracked(event.entity)
    }

    @JvmStatic
    fun tracked(entity: Entity) {
        if (entity.level().isClientSide) return
        val vehicle = entity as? VehicleEntity ?: return
        val state = states.getOrPut(vehicle) { RadarState() }
        update(vehicle, state, currentRevision())
    }

    @SubscribeEvent
    fun left(event: EntityLeaveLevelEvent) {
        val vehicle = event.entity as? VehicleEntity ?: return
        val previous = states.remove(vehicle)
        if (previous != null && previous.ffaRegistered) {
            runCatching {
                api?.second?.invoke(null, vehicle)
            }
        }
    }

    @SubscribeEvent
    fun tick(event: TickEvent.LevelTickEvent) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide) return
        if (event.level.gameTime % 20L != 0L) return
        val revision = currentRevision()
        val iterator = states.entries.iterator()
        while (iterator.hasNext()) {
            val (vehicle, state) = iterator.next()
            if (vehicle.isRemoved) {
                if (state.ffaRegistered) {
                    runCatching {
                        api?.second?.invoke(null, vehicle)
                    }
                }
                iterator.remove()
            } else if (vehicle.level() === event.level && (state.hasRadar || state.ffaRegistered || state.defRevision != revision)) {
                update(vehicle, state, revision)
            }
        }
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        states.clear()
    }

    private class RadarState(
        var hasRadar: Boolean = false,
        var enabled: Boolean = false,
        var range: Int = 0,
        var defRevision: Long = Long.MIN_VALUE,
        var ffaRegistered: Boolean = false,
        var ffaRange: Int = -1
    )
}
