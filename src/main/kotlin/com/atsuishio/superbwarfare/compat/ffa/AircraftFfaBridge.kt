package com.atsuishio.superbwarfare.compat.ffa

import java.lang.reflect.Method
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.entity.Entity
import net.minecraftforge.fml.ModList
import org.slf4j.LoggerFactory

object AircraftFfaBridge {

    private val logger = LoggerFactory.getLogger(AircraftFfaBridge::class.java)
    private var resolved = false
    private var api: Api? = null
    private var kinematicApi: KinematicApi? = null
    private var overhaulApi: OverhaulApi? = null

    private fun resolve(): Api? {
        if (resolved) return api
        resolved = true
        if (!ModList.get().isLoaded("ballistics")) return null
        try {
            val hooks = Class.forName("dev.ballistics.CountermeasureHooks")
            api = Api(
                levels = hooks.getMethod("setLevels", Entity::class.java, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType),
                flare = hooks.getMethod("registerFlare", Entity::class.java),
                threat = Class.forName("dev.ballistics.AircraftThreatHooks").getMethod("threatLevel", Entity::class.java),
            )
        } catch (e: ReflectiveOperationException) {
            logger.warn("FFA aircraft API unavailable; standalone countermeasures remain active", e)
        } catch (e: LinkageError) {
            logger.warn("FFA aircraft API linkage failed; standalone countermeasures remain active", e)
        }
        return api
    }

    private fun invoke(call: (Api) -> Any?): Any? {
        val methods = resolve() ?: return null
        return try {
            call(methods)
        } catch (e: ReflectiveOperationException) {
            api = null
            logger.warn("FFA aircraft bridge disabled after invocation failure", e)
            null
        } catch (e: LinkageError) {
            api = null
            logger.warn("FFA aircraft bridge disabled after linkage failure", e)
            null
        }
    }

    fun levels(vehicle: Entity, chaff: Int, flares: Int) {
        invoke { it.levels.invoke(null, vehicle, chaff, flares) }
    }

    fun registerFlare(flare: Entity) {
        invoke { it.flare.invoke(null, flare) }
    }

    fun threatLevel(vehicle: Entity): Int {
        return (invoke { it.threat.invoke(null, vehicle) } as? Number)?.toInt()?.coerceIn(0, 2) ?: 0
    }

    private fun kinematic(): KinematicApi? {
        if (resolve() == null) return null
        kinematicApi?.let { return it }
        val hooks = runCatching { Class.forName("dev.ballistics.CountermeasureHooks") }.getOrNull() ?: return null
        val intType = Int::class.javaPrimitiveType
        val doubleType = Double::class.javaPrimitiveType
        return KinematicApi(
            timedLevels = runCatching { hooks.getMethod("setTimedLevels", Entity::class.java, intType, intType, intType) }.getOrNull(),
            signature = runCatching { hooks.getMethod("setSignature", Entity::class.java, doubleType, doubleType, intType) }.getOrNull(),
            ownedFlare = runCatching { hooks.getMethod("registerFlare", Entity::class.java, Entity::class.java) }.getOrNull(),
        ).also { kinematicApi = it }
    }

    fun timedLevels(vehicle: Entity, chaff: Int, flares: Int, ticks: Int) {
        val method = kinematic()?.timedLevels
        if (method != null) {
            invoke { method.invoke(null, vehicle, chaff, flares, ticks) }
            return
        }
        levels(vehicle, chaff, flares)
    }

    fun signature(vehicle: Entity, heat: Double, gLoad: Double, ticks: Int) {
        val method = kinematic()?.signature ?: return
        invoke { method.invoke(null, vehicle, heat, gLoad, ticks) }
    }

    fun registerFlare(flare: Entity, owner: Entity) {
        val method = kinematic()?.ownedFlare
        if (method != null) {
            invoke { method.invoke(null, flare, owner) }
            return
        }
        registerFlare(flare)
    }

    fun kinematicSeekers(): Boolean = kinematic()?.signature != null

    private fun overhaul(): OverhaulApi? {
        if (resolve() == null) return null
        overhaulApi?.let { return it }
        val intType = Int::class.javaPrimitiveType
        val doubleType = Double::class.javaPrimitiveType
        val cmHooks = runCatching { Class.forName("dev.ballistics.CountermeasureHooks") }.getOrNull()
        val threatHooks = runCatching { Class.forName("dev.ballistics.AircraftThreatHooks") }.getOrNull()
        val missileHooks = runCatching { Class.forName("dev.ballistics.AircraftMissileHooks") }.getOrNull()
        return OverhaulApi(
            electronicState = cmHooks?.let {
                runCatching { it.getMethod("setElectronicState", Entity::class.java, intType, doubleType, intType) }.getOrNull()
            },
            activeThreats = threatHooks?.let {
                runCatching { it.getMethod("activeThreats", Entity::class.java) }.getOrNull()
            },
            supportsOverhaulV1 = missileHooks?.let {
                runCatching { it.getMethod("supportsOverhaulV1") }.getOrNull()
            },
        ).also { overhaulApi = it }
    }

    fun setElectronicState(vehicle: Entity, ecmLevel: Int, rotorDopplerFloor: Double, ticks: Int) {
        val method = overhaul()?.electronicState ?: return
        invoke { method.invoke(null, vehicle, ecmLevel, rotorDopplerFloor, ticks) }
    }

    fun activeThreats(vehicle: Entity): List<CompoundTag> {
        val method = overhaul()?.activeThreats ?: return emptyList()
        val raw = invoke { method.invoke(null, vehicle) } as? List<*> ?: return emptyList()
        return raw.filterIsInstance<CompoundTag>()
    }

    fun supportsOverhaulV1(): Boolean {
        val method = overhaul()?.supportsOverhaulV1 ?: return false
        return invoke { method.invoke(null) } == true
    }

    private data class Api(
        val levels: Method,
        val flare: Method,
        val threat: Method,
    )

    private data class KinematicApi(
        val timedLevels: Method?,
        val signature: Method?,
        val ownedFlare: Method?,
    )

    private data class OverhaulApi(
        val electronicState: Method?,
        val activeThreats: Method?,
        val supportsOverhaulV1: Method?,
    )
}
