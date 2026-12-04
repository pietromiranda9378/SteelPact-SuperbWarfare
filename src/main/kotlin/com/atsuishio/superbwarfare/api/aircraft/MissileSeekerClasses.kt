package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.compat.ffa.AircraftFfaBridge
import com.atsuishio.superbwarfare.config.server.CountermeasureConfig
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraftforge.event.AddReloadListenerEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(modid = "superbwarfare")
object MissileSeekerClasses {
    private val AIR_TO_AIR_MODES: Set<String> = setOf("INFRARED", "ACTIVE_RADAR", "SEMI_ACTIVE_RADAR")
    private val RESOLVABLE_MODES: Set<String> =
        AIR_TO_AIR_MODES + setOf("ANTI_RADIATION", "GROUND_INFRARED", "ACTIVE_SURFACE_RADAR")
    val IRCCM_MODES: Set<String> = setOf("NONE", "FOV_GATE", "SUSPENSION", "DUAL_BAND_IIR", "PHOTOCONTRAST")
    private const val WORLD_SCALE: Double = 0.32651888421966885

    var table: Table = Table(emptyMap(), emptyMap())
        private set

    fun resolve(store: JsonObject): SeekerClass? {
        return runCatching { table.resolve(store) }.getOrNull()
    }

    fun writeTo(
        tag: CompoundTag,
        store: JsonObject,
        motor: MissileMotorTable.Entry? = MissileMotorTable.resolve(store),
        dopplerGateMs: Double = CountermeasureConfig.dopplerGateMs(),
        terrainMask: Boolean = CountermeasureConfig.terrainMask()
    ): Boolean {
        val seekerClass = resolve(store) ?: return false
        val motorSeeker = motor?.seeker?.takeIf { (it.kind == "IR") == seekerClass.infrared }

        tag.putString("SeekerClass", seekerClass.id)
        tag.putBoolean("SeekerInfrared", seekerClass.infrared)
        tag.putDouble("SeekerThreshold", seekerClass.threshold)
        tag.putDouble("SeekerRejection", seekerClass.rejection)
        tag.putDouble("SeekerGateDegrees", seekerClass.gateDegrees)
        tag.putBoolean("SeekerReacquire", seekerClass.reacquire)
        tag.putDouble("SeekerReacquireSeconds", seekerClass.reacquireSeconds)
        tag.putBoolean("SeekerRearAspectOnly", seekerClass.rearAspectOnly)
        tag.putBoolean("SeekerDoppler", seekerClass.doppler)
        tag.putDouble("SeekerSusceptibility", seekerClass.susceptibility)
        tag.putDouble("SeekerEccm", seekerClass.eccm)
        tag.putDouble("SeekerNotchAlone", seekerClass.notchAlone)
        val fov = seekerClass.fovDegrees
            ?: motorSeeker?.fovDegrees
            ?: if (seekerClass.infrared) 4.0 else 30.0
        tag.putDouble("SeekerFovDegrees", fov.coerceIn(0.05, 120.0))
        tag.putDouble("DopplerGateBlocksPerTick", dopplerGateBlocksPerTick(dopplerGateMs))
        tag.putBoolean("SeekerTerrainMask", terrainMask)
        tag.putDouble("SeekerTerrainMemorySeconds", (motorSeeker?.memorySeconds ?: 1.0).coerceIn(0.0, 30.0))
        tag.putString("SeekerIrccmMode", seekerClass.irccmMode)
        tag.putDouble("SeekerSuspensionSeconds", seekerClass.suspensionSeconds)
        tag.putDouble("SeekerDopplerGateScale", seekerClass.dopplerGateScale)
        tag.putBoolean("SeekerMultipathSensitive", seekerClass.multipathSensitive)
        return true
    }

    fun writeIfKinematic(tag: CompoundTag, store: JsonObject, motor: MissileMotorTable.Entry?) {
        if (CountermeasureConfig.kinematic() && AircraftFfaBridge.kinematicSeekers()) {
            writeTo(tag, store, motor ?: MissileMotorTable.resolve(store))
        }
    }

    fun dopplerGateBlocksPerTick(ms: Double): Double {
        return (ms * WORLD_SCALE / 20.0).coerceIn(1.0E-4, 20.0)
    }

    private fun number(json: JsonObject, key: String, fallback: Double): Double {
        val el = json.get(key) ?: return fallback
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isNumber) {
            throw IllegalArgumentException("$key must be a number")
        }
        return el.asDouble
    }

    private fun flag(json: JsonObject, key: String, fallback: Boolean): Boolean {
        val el = json.get(key) ?: return fallback
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isBoolean) {
            throw IllegalArgumentException("$key must be a boolean")
        }
        return el.asBoolean
    }

    private fun text(json: JsonObject, key: String, fallback: String): String {
        val el = json.get(key) ?: return fallback
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isString) {
            throw IllegalArgumentException("$key must be a string")
        }
        return el.asString
    }

    internal fun parseClass(id: String, json: JsonObject, base: SeekerClass? = null): SeekerClass {
        val infrared = base?.infrared ?: flag(json, "Infrared", false)
        return SeekerClass(
            id = base?.id ?: id,
            infrared = infrared,
            threshold = number(json, "Threshold", base?.threshold ?: 0.0),
            rejection = number(json, "Rejection", base?.rejection ?: 0.0),
            gateDegrees = number(json, "GateDegrees", base?.gateDegrees ?: 0.0),
            reacquire = flag(json, "Reacquire", base?.reacquire ?: false),
            reacquireSeconds = number(json, "ReacquireSeconds", base?.reacquireSeconds ?: 0.0),
            rearAspectOnly = flag(json, "RearAspectOnly", base?.rearAspectOnly ?: false),
            doppler = flag(json, "Doppler", base?.doppler ?: false),
            susceptibility = number(json, "Susceptibility", base?.susceptibility ?: 0.0),
            eccm = number(json, "Eccm", base?.eccm ?: 0.0),
            notchAlone = number(json, "NotchAlone", base?.notchAlone ?: 0.0),
            fovDegrees = if (json.get("FovDegrees") != null) number(json, "FovDegrees", 0.0) else base?.fovDegrees,
            irccmMode = text(json, "IrccmMode", base?.irccmMode ?: "NONE"),
            suspensionSeconds = number(json, "SuspensionSeconds", base?.suspensionSeconds ?: 0.45),
            dopplerGateScale = number(json, "DopplerGateScale", base?.dopplerGateScale ?: 1.0),
            multipathSensitive = flag(json, "MultipathSensitive", base?.multipathSensitive ?: !infrared),
            antiRadiation = flag(json, "AntiRadiation", base?.antiRadiation ?: false),
            groundInfrared = flag(json, "GroundInfrared", base?.groundInfrared ?: false)
        )
    }

    internal fun parse(
        files: Collection<JsonObject>,
        log: (String, Exception) -> Unit = { _, _ -> }
    ): Table {
        val classes = LinkedHashMap<String, SeekerClass>()
        val missiles = LinkedHashMap<String, SeekerClass>()

        for (file in files) {
            val schema = file.get("Schema")
            if (schema == null || schema.asInt != 1) {
                throw IllegalArgumentException("Schema must be 1")
            }
            file.getAsJsonObject("Classes")?.entrySet()?.forEach { (id, value) ->
                try {
                    classes[id] = parseClass(id, value.asJsonObject)
                } catch (e: Exception) {
                    log(id, e)
                }
            }
        }

        for (file in files) {
            file.getAsJsonObject("Missiles")?.entrySet()?.forEach { (id, value) ->
                try {
                    val key = MissileMotorTable.normalize(id)
                    val resolved = if (value.isJsonPrimitive) {
                        classes[value.asString]
                            ?: throw IllegalArgumentException("Unknown seeker class ${value.asString}")
                    } else {
                        val o = value.asJsonObject
                        val base = classes[o.get("Class")?.asString]
                            ?: throw IllegalArgumentException("Unknown seeker class ${o.get("Class")}")
                        parseClass(id, o, base)
                    }
                    missiles[key] = resolved
                } catch (e: Exception) {
                    log(id, e)
                }
            }
        }

        return Table(classes, missiles)
    }

    internal fun install(value: Table) {
        table = value
    }

    @SubscribeEvent
    fun reload(event: AddReloadListenerEvent) {
        event.addListener(Listener())
    }

    private class Listener : SimpleJsonResourceReloadListener(Gson(), "sbw/countermeasure_tolerance") {
        override fun apply(
            input: Map<ResourceLocation, JsonElement>,
            resources: ResourceManager,
            profiler: ProfilerFiller
        ) {
            val files = input.entries.mapNotNull { (id, value) ->
                runCatching { value.asJsonObject }
                    .onFailure { Mod.LOGGER.error("Invalid countermeasure tolerance file {}", id) }
                    .getOrNull()
            }
            table = runCatching {
                parse(files) { id, e ->
                    Mod.LOGGER.error("Invalid seeker class {}: {}", id, e.message)
                }
            }.onFailure {
                Mod.LOGGER.error("Invalid countermeasure tolerance table: {}", it.message)
            }.getOrElse { Table(emptyMap(), emptyMap()) }
        }
    }

    data class SeekerClass(
        val id: String,
        val infrared: Boolean,
        val threshold: Double = 0.0,
        val rejection: Double = 0.0,
        val gateDegrees: Double = 0.0,
        val reacquire: Boolean = false,
        val reacquireSeconds: Double = 0.0,
        val rearAspectOnly: Boolean = false,
        val doppler: Boolean = false,
        val susceptibility: Double = 0.0,
        val eccm: Double = 0.0,
        val notchAlone: Double = 0.0,
        val fovDegrees: Double? = null,
        val irccmMode: String = "NONE",
        val suspensionSeconds: Double = 0.45,
        val dopplerGateScale: Double = 1.0,
        val multipathSensitive: Boolean = !infrared,
        val antiRadiation: Boolean = false,
        val groundInfrared: Boolean = false
    ) {
        init {
            if (id.isBlank() || id.length > 16) {
                throw IllegalArgumentException("Seeker class id must be 1-16 characters")
            }
            check(threshold, 0.0..100.0, "Threshold")
            check(rejection, 0.0..1.0, "Rejection")
            check(gateDegrees, 0.0..30.0, "GateDegrees")
            check(reacquireSeconds, 0.0..30.0, "ReacquireSeconds")
            check(susceptibility, 0.0..1.0, "Susceptibility")
            check(eccm, 0.0..1.0, "Eccm")
            check(notchAlone, 0.0..1.0, "NotchAlone")
            check(suspensionSeconds, 0.0..10.0, "SuspensionSeconds")
            check(dopplerGateScale, 0.1..5.0, "DopplerGateScale")
            if (irccmMode !in IRCCM_MODES) {
                throw IllegalArgumentException("Seeker IrccmMode invalid: $irccmMode")
            }
            fovDegrees?.let { check(it, 0.05..120.0, "FovDegrees") }
            if (infrared && threshold <= 0.0) {
                throw IllegalArgumentException("An infrared class needs a threshold")
            }
        }

        private fun check(x: Double, range: ClosedFloatingPointRange<Double>, name: String) {
            if (!x.isFinite() || x !in range) {
                throw IllegalArgumentException("Seeker $name out of range: $x")
            }
        }
    }

    data class Table(
        val classes: Map<String, SeekerClass>,
        val missiles: Map<String, SeekerClass>
    ) {
        fun resolve(store: JsonObject): SeekerClass? {
            val mode = runCatching { store.getAsJsonObject("Guidance")?.get("Mode")?.asString }.getOrNull()
                ?: return null
            if (mode !in RESOLVABLE_MODES) return null

            val keys = buildList {
                store.get("MissileId")?.asString?.let { add(MissileMotorTable.normalize(it)) }
                addAll(MissileMotorTable.designations(store.get("Name")?.asString ?: ""))
                MissileMotorTable.resolve(store)?.id?.let { add(MissileMotorTable.normalize(it)) }
                AircraftMissileLauncher.visualModel(store)?.let { add(MissileMotorTable.normalize(it)) }
            }

            return keys.firstNotNullOfOrNull { key ->
                val candidate = missiles[key] ?: return@firstNotNullOfOrNull null
                val matches = when (mode) {
                    "GROUND_INFRARED" -> candidate.groundInfrared
                    "ANTI_RADIATION" -> candidate.antiRadiation
                    "INFRARED" -> candidate.infrared && !candidate.groundInfrared && !candidate.antiRadiation
                    "ACTIVE_RADAR", "SEMI_ACTIVE_RADAR", "ACTIVE_SURFACE_RADAR" ->
                        !candidate.infrared && !candidate.groundInfrared && !candidate.antiRadiation
                    else -> false
                }
                if (matches) candidate else null
            }
        }
    }
}
