package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.EnumMap

class VehicleSettingsStore private constructor(
    private val engine: EnumMap<VehicleSettingsCategory, Float>,
    private val firing: EnumMap<VehicleSettingsCategory, Float>,
    private var effects: Float
) {
    val aircraftEffectsVolume: Float
        get() = effects

    fun engineVolume(category: VehicleSettingsCategory): Float = engine.getValue(category)

    fun firingVolume(category: VehicleSettingsCategory): Float = firing.getValue(category)

    fun setEngineVolume(category: VehicleSettingsCategory, value: Float) {
        engine[category] = level(value)
    }

    fun setFiringVolume(category: VehicleSettingsCategory, value: Float) {
        firing[category] = level(value)
    }

    fun setAircraftEffectsVolume(value: Float) {
        effects = level(value)
    }

    fun save(path: Path) {
        val root = JsonObject()
        root.addProperty("format", FORMAT)
        root.addProperty("version", VERSION)
        root.addProperty("aircraftEffectsVolume", effects)

        val categories = JsonObject()
        for (category in VehicleSettingsCategory.entries) {
            val page = JsonObject()
            page.addProperty("engineVolume", engine.getValue(category))
            page.addProperty("firingVolume", firing.getValue(category))
            categories.add(category.name, page)
        }
        root.add("categories", categories)

        Files.createDirectories(path.toAbsolutePath().parent)
        val tmp = path.resolveSibling("${path.fileName}.tmp")
        Files.writeString(tmp, GsonBuilder().setPrettyPrinting().create().toJson(root))
        Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }

    companion object {
        const val FORMAT = "bvp-vehicle-settings"
        const val VERSION = 2
        const val CONTROLS_VERSION = 1
        const val MAX_LEVEL = 2.0f

        private fun level(value: Float): Float {
            require(value.isFinite() && value in 0.0f..MAX_LEVEL) {
                "Sound level $value is outside 0..$MAX_LEVEL"
            }
            return value
        }

        fun create(): VehicleSettingsStore {
            val engine = EnumMap<VehicleSettingsCategory, Float>(VehicleSettingsCategory::class.java)
            val firing = EnumMap<VehicleSettingsCategory, Float>(VehicleSettingsCategory::class.java)
            for (category in VehicleSettingsCategory.entries) {
                engine[category] = 1.0f
                firing[category] = 1.0f
            }
            return VehicleSettingsStore(engine, firing, 1.0f)
        }

        fun formatVersion(path: Path): Int? {
            require(Files.size(path) <= 1048576L) {
                "${path.fileName} is larger than 1 MiB"
            }
            val root = JsonParser.parseString(Files.readString(path))
            if (!root.isJsonObject) {
                return null
            }
            val obj = root.asJsonObject
            val format = obj.get("format")?.takeIf { it.isJsonPrimitive }?.asString
            val version = obj.get("version")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
            return if (format == FORMAT && version != null) version.asInt else null
        }

        fun load(path: Path): VehicleSettingsStore {
            require(Files.size(path) <= 1048576L) {
                "${path.fileName} is larger than 1 MiB"
            }
            val root = JsonParser.parseString(Files.readString(path)).asJsonObject
            val format = root.get("format")?.takeIf { it.isJsonPrimitive }?.asString
            val version = root.get("version")?.takeIf { it.isJsonPrimitive }?.asInt
            require(format == FORMAT && version == VERSION) {
                "${path.fileName} has format '$format' version $version; this build reads only '$FORMAT' version $VERSION"
            }

            val store = create()
            store.effects = level(number(root, "aircraftEffectsVolume"))
            val categories = root.get("categories")?.takeIf { it.isJsonObject }?.asJsonObject
                ?: throw IllegalArgumentException("${path.fileName} has no 'categories' object")

            for (category in VehicleSettingsCategory.entries) {
                val entry = categories.get(category.name)?.takeIf { it.isJsonObject }?.asJsonObject
                    ?: throw IllegalArgumentException("${path.fileName} has no '${category.name}' entry")
                store.engine[category] = level(number(entry, "engineVolume"))
                store.firing[category] = level(number(entry, "firingVolume"))
            }

            return store
        }

        private fun number(owner: JsonObject, name: String): Float {
            val value = owner.get(name)
            require(value != null && value.isJsonPrimitive && value.asJsonPrimitive.isNumber) {
                "'$name' is not a number"
            }
            return value.asFloat
        }
    }
}
