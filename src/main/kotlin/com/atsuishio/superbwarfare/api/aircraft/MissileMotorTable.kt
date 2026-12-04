package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.Mod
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
import java.util.Locale

@EventBusSubscriber(modid = "superbwarfare")
object MissileMotorTable {
    private const val SOUND_SPEED: Double = 340.29
    private const val GRAVITY: Double = 9.80665
    const val SUMMARY_KEY: String = "MotorSummary"
    val ALIASES: Map<String, String> = mapOf("aim9g_x2" to "aim9g")
    val SMOKE_PROFILES: Set<String> = setOf("SMOKELESS", "LOW_SMOKE", "SMOKY", "HEAVY")
    val ARM_MEMORY_MODES: Set<String> = setOf("", "NONE", "INS_STATIC", "MMW_TERMINAL")

    var table: Table = Table(emptyMap(), emptyMap(), emptySet())
        private set

    fun resolve(store: JsonObject): Entry? {
        return runCatching { table.resolve(store) }.getOrNull()
    }

    fun normalize(text: String): String {
        return text.lowercase(Locale.ROOT).filter { it in 'a'..'z' || it in '0'..'9' }
    }

    internal fun designations(name: String): List<String> {
        val head = name.substringBefore(" ·")
            .replace(Regex("\\([^)]*\\)"), " ")
            .trim()
            .replace(Regex("^\\d+\\s*[×xX]\\s*"), "")
            .trim()
        return listOf(normalize(head), normalize(head.substringBefore(' ')))
            .filter { it.isNotEmpty() }
            .distinct()
    }

    private fun bounded(json: JsonObject, key: String, range: ClosedFloatingPointRange<Double>): Double {
        val el = json.get(key) ?: throw IllegalStateException("Missing motor $key")
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isNumber) {
            throw IllegalArgumentException("Motor $key must be a number")
        }
        val value = el.asDouble
        if (!value.isFinite() || value !in range) {
            throw IllegalArgumentException("Motor $key out of range: $value")
        }
        return value
    }

    private fun optionalBounded(
        json: JsonObject,
        key: String,
        range: ClosedFloatingPointRange<Double>,
        fallback: Double
    ): Double {
        return if (json.has(key)) bounded(json, key, range) else fallback
    }

    private fun optionalFlag(json: JsonObject, key: String, fallback: Boolean): Boolean {
        val el = json.get(key) ?: return fallback
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isBoolean) {
            throw IllegalArgumentException("Motor $key must be a boolean")
        }
        return el.asBoolean
    }

    private fun optionalEnum(json: JsonObject, key: String, allowed: Set<String>, fallback: String): String {
        val el = json.get(key) ?: return fallback
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isString) {
            throw IllegalArgumentException("Motor $key must be a string")
        }
        val value = el.asString
        if (value !in allowed) {
            throw IllegalArgumentException("Motor $key invalid value '$value'")
        }
        return value
    }

    internal fun parseEntry(id: String, json: JsonObject, defaultSpeedScale: Double = 1.0): Entry {
        val massKg = bounded(json, "massKg", 0.1..100000.0)
        val stages = json.getAsJsonArray("stages").map { el ->
            val stage = el.asJsonObject
            Stage(
                seconds = bounded(stage, "seconds", 0.001..1000.0),
                thrustN = bounded(stage, "thrustN", 0.0..1.0E7),
                massLossKg = bounded(stage, "massLossKg", 0.0..100000.0)
            )
        }
        require(stages.size in 1..2) { "Motors have one or two stages" }
        require(stages.sumOf { it.massLossKg } < massKg) { "Motor burns more than the missile's mass" }

        return Entry(
            id = id,
            massKg = massKg,
            motorDelaySeconds = bounded(json, "motorDelaySeconds", 0.0..60.0),
            stages = stages,
            dragAreaM2 = bounded(json, "dragAreaM2", 0.0..100.0),
            machMax = bounded(json, "machMax", 0.1..10.0),
            maxLoadFactorG = bounded(json, "maxLoadFactorG", 0.1..120.0),
            cornerMach = bounded(json, "cornerMach", 0.1..10.0),
            maxAoaRad = bounded(json, "maxAoaRad", 0.0..1.6),
            thrustVectorRad = bounded(json, "thrustVectorRad", 0.0..1.6),
            peakMach = bounded(json, "peakMach", 0.1..10.0),
            boostAcceleration = bounded(json, "boostAcceleration", 0.0..16.0),
            seeker = json.getAsJsonObject("seeker")?.let { parseSeeker(it) },
            speedScale = if (json.has("speedScale")) bounded(json, "speedScale", 1.0..4.0) else defaultSpeedScale,
            smokeProfile = optionalEnum(json, "smokeProfile", SMOKE_PROFILES, "SMOKY"),
            guidanceDelaySeconds = optionalBounded(json, "guidanceDelaySeconds", 0.0..10.0, 0.3),
            loftEnabled = optionalFlag(json, "loftEnabled", false),
            loftAngleDeg = optionalBounded(json, "loftAngleDeg", 0.0..60.0, 16.0),
            activeRangeBlocks = optionalBounded(json, "activeRangeBlocks", 0.0..5000.0, 0.0),
            seaSkimAltitude = optionalBounded(json, "seaSkimAltitude", 0.0..500.0, 0.0),
            proximityRadius = optionalBounded(json, "proximityRadius", 0.0..50.0, 0.0),
            fuseArmDistance = optionalBounded(json, "fuseArmDistance", 0.0..500.0, 18.0),
            armMemoryMode = optionalEnum(json, "armMemoryMode", ARM_MEMORY_MODES, "")
        )
    }

    internal fun parseSeeker(json: JsonObject): Seeker {
        val kind = json.get("kind")?.asString
        if (kind !in setOf("IR", "RADAR")) {
            throw IllegalArgumentException("Seeker kind must be IR or RADAR")
        }
        val lockAngleMaxDeg = bounded(json, "lockAngleMaxDeg", 1.0..120.0)
        val gimbalDeg = bounded(json, "gimbalDeg", 1.0..120.0)
        require(gimbalDeg >= lockAngleMaxDeg) { "Seeker gimbal narrower than its lock limit" }

        val radarDesignationEl = json.get("radarDesignation")
        val radarDesignation = if (radarDesignationEl != null) {
            if (!radarDesignationEl.isJsonPrimitive || !radarDesignationEl.asJsonPrimitive.isBoolean) {
                throw IllegalArgumentException("Seeker radarDesignation must be a boolean")
            }
            radarDesignationEl.asBoolean
        } else {
            false
        }
        if (radarDesignation && kind != "IR") {
            throw IllegalArgumentException("Only an IR seeker is designated by the radar")
        }

        val warmUp = optionalBounded(json, "warmUpSeconds", 0.0..10.0, 0.0)
        return Seeker(
            kind = kind!!,
            fovDegrees = bounded(json, "fovDeg", 0.05..90.0),
            lockAngleMaxDegrees = lockAngleMaxDeg,
            gimbalDegrees = gimbalDeg,
            rateMaxDegreesPerSecond = bounded(json, "rateMaxDegS", 0.5..1000.0),
            memorySeconds = bounded(json, "memorySeconds", 0.0..30.0),
            lockSeconds = bounded(json, "lockSeconds", 0.0..10.0),
            radarDesignation = radarDesignation,
            warmUpSeconds = warmUp
        )
    }

    internal fun parse(
        files: Collection<JsonObject>,
        log: (String, Exception) -> Unit = { _, _ -> }
    ): Table {
        val entries = LinkedHashMap<String, Entry>()
        val aliases = LinkedHashMap<String, String>()
        for ((from, to) in ALIASES) {
            aliases[normalize(from)] = to
        }
        val unresolved = LinkedHashSet<String>()

        for (file in files) {
            val schema = file.get("Schema")
            if (schema == null || schema.asInt != 1) {
                throw IllegalArgumentException("Schema must be 1")
            }
            val speedScale = if (file.has("SpeedScale")) bounded(file, "SpeedScale", 1.0..4.0) else 1.0
            for ((id, value) in file.getAsJsonObject("Missiles").entrySet()) {
                try {
                    entries[normalize(id)] = parseEntry(id, value.asJsonObject, speedScale)
                } catch (e: Exception) {
                    log(id, e)
                }
            }
            file.getAsJsonObject("Aliases")?.entrySet()?.forEach { (from, to) ->
                aliases[normalize(from)] = to.asString
            }
            file.getAsJsonArray("Unresolved")?.forEach { el ->
                unresolved.add(normalize(el.asString))
            }
        }

        return Table(entries, aliases, unresolved)
    }

    internal fun install(value: Table) {
        table = value
    }

    @SubscribeEvent
    fun reload(event: AddReloadListenerEvent) {
        event.addListener(Listener())
    }

    data class Entry(
        val id: String,
        val massKg: Double,
        val motorDelaySeconds: Double,
        val stages: List<Stage>,
        val dragAreaM2: Double,
        val machMax: Double,
        val maxLoadFactorG: Double,
        val cornerMach: Double,
        val maxAoaRad: Double,
        val thrustVectorRad: Double,
        val peakMach: Double,
        val boostAcceleration: Double,
        val seeker: Seeker? = null,
        val speedScale: Double = 1.0,
        val smokeProfile: String = "SMOKY",
        val guidanceDelaySeconds: Double = 0.3,
        val loftEnabled: Boolean = false,
        val loftAngleDeg: Double = 16.0,
        val activeRangeBlocks: Double = 0.0,
        val seaSkimAltitude: Double = 0.0,
        val proximityRadius: Double = 0.0,
        val fuseArmDistance: Double = 18.0,
        val armMemoryMode: String = ""
    ) {
        val burnSeconds: Double
            get() = stages.sumOf { it.seconds }

        val cornerTurnDegrees: Double
            get() = Math.toDegrees(GRAVITY * maxLoadFactorG / (cornerMach * SOUND_SPEED))

        fun writeTo(tag: CompoundTag) {
            tag.putString("MissileId", id)
            tag.putDouble("MassKg", massKg)
            tag.putDouble("MotorDelaySeconds", motorDelaySeconds)
            stages.forEachIndexed { index, stage ->
                tag.putDouble("Stage${index}Seconds", stage.seconds)
                tag.putDouble("Stage${index}ThrustN", stage.thrustN)
                tag.putDouble("Stage${index}MassLossKg", stage.massLossKg)
            }
            tag.putDouble("DragAreaM2", dragAreaM2)
            tag.putDouble("MachMax", machMax)
            tag.putDouble("MaxLoadFactorG", maxLoadFactorG)
            tag.putDouble("CornerMach", cornerMach)
            tag.putDouble("MaxAoaRad", maxAoaRad)
            tag.putDouble("ThrustVectorRad", thrustVectorRad)
            if (speedScale != 1.0) {
                tag.putDouble("SpeedScale", speedScale)
            }
            tag.putString("SmokeProfile", smokeProfile)
            tag.putDouble("GuidanceDelaySeconds", guidanceDelaySeconds)
            tag.putBoolean("LoftEnabled", loftEnabled)
            tag.putDouble("LoftAngleDeg", loftAngleDeg)
            if (activeRangeBlocks > 0.0) {
                tag.putDouble("ActiveRangeBlocks", activeRangeBlocks)
            }
            if (seaSkimAltitude > 0.0) {
                tag.putDouble("SeaSkimAltitude", seaSkimAltitude)
            }
            if (proximityRadius > 0.0) {
                tag.putDouble("ProximityRadius", proximityRadius)
            }
            tag.putDouble("FuseArmDistance", fuseArmDistance)
            if (armMemoryMode.isNotEmpty()) {
                tag.putString("ArmMemoryMode", armMemoryMode)
            }
        }

        fun summary(): JsonObject {
            return JsonObject().apply {
                addProperty("G", maxLoadFactorG)
                addProperty("B", burnSeconds)
                addProperty("M", peakMach)
                addProperty("A", boostAcceleration)
                addProperty("T", cornerTurnDegrees)
                if (speedScale != 1.0) {
                    addProperty("S", speedScale)
                }
            }
        }
    }

    private class Listener : SimpleJsonResourceReloadListener(Gson(), "sbw/missile_motors") {
        override fun apply(
            input: Map<ResourceLocation, JsonElement>,
            resources: ResourceManager,
            profiler: ProfilerFiller
        ) {
            val files = input.entries.mapNotNull { (id, value) ->
                runCatching { value.asJsonObject }
                    .onFailure { Mod.LOGGER.error("Invalid missile motor file {}", id) }
                    .getOrNull()
            }
            table = runCatching {
                parse(files) { id, e ->
                    Mod.LOGGER.error("Invalid missile motor {}: {}", id, e.message)
                }
            }.onFailure {
                Mod.LOGGER.error("Invalid missile motor table: {}", it.message)
            }.getOrElse { Table(emptyMap(), emptyMap(), emptySet()) }
        }
    }

    data class Seeker(
        val kind: String,
        val fovDegrees: Double,
        val lockAngleMaxDegrees: Double,
        val gimbalDegrees: Double,
        val rateMaxDegreesPerSecond: Double,
        val memorySeconds: Double,
        val lockSeconds: Double,
        val radarDesignation: Boolean = false,
        val warmUpSeconds: Double = 0.0
    ) {
        fun toTag(): CompoundTag {
            return CompoundTag().apply {
                putDouble("FovDegrees", fovDegrees)
                putDouble("LockAngleMaxDegrees", lockAngleMaxDegrees)
                putDouble("GimbalDegrees", gimbalDegrees)
                putDouble("RateMaxDegreesPerSecond", rateMaxDegreesPerSecond)
                putDouble("MemorySeconds", memorySeconds)
                putDouble("LockSeconds", lockSeconds)
                if (radarDesignation) {
                    putBoolean("RadarDesignation", true)
                }
                if (warmUpSeconds > 0.0) {
                    putDouble("WarmUpSeconds", warmUpSeconds)
                }
            }
        }
    }

    data class Stage(
        val seconds: Double,
        val thrustN: Double,
        val massLossKg: Double
    )

    data class Table(
        val entries: Map<String, Entry>,
        val aliases: Map<String, String>,
        val unresolved: Set<String>
    ) {
        fun resolve(store: JsonObject): Entry? {
            store.get("MissileId")?.asString?.let { designation ->
                return entries[normalize(designation)]
            }
            val name = store.get("Name")?.asString ?: ""
            for (designation in designations(name)) {
                lookup(designation)?.let { return it }
            }
            val visual = AircraftMissileLauncher.visualModel(store)
            return visual?.let { lookup(normalize(it)) }
        }

        private fun lookup(key: String): Entry? {
            entries[key]?.let { return it }
            val alias = aliases[key]
                ?: ALIASES.entries.firstOrNull { normalize(it.key) == key }?.value
                ?: return null
            return entries[normalize(alias)]
        }

        fun legacy(store: JsonObject): Boolean {
            val name = store.get("Name")?.asString ?: ""
            return designations(name).any { it in unresolved }
        }
    }
}
