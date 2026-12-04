package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.Mod
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.minecraftforge.event.AddReloadListenerEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets
import java.util.Locale

@EventBusSubscriber(modid = Mod.MODID)
object AircraftDefaultPresets {
    const val ANTI_AIR: String = "Anti-Air"
    const val ANTI_GROUND: String = "Anti-Ground"
    const val MULTIROLE: String = "Multirole"
    val ORDERED_NAMES: List<String> = listOf(ANTI_AIR, ANTI_GROUND, MULTIROLE)

    @Volatile
    private var byVehicle: Map<ResourceLocation, Map<String, Map<String, String>>> = emptyMap()

    @Volatile
    private var classpathLoaded: Boolean = false

    @SubscribeEvent
    fun onAddReloadListeners(event: AddReloadListenerEvent) {
        event.addListener(ResourceManagerReloadListener { manager -> reloadFromManager(manager) })
    }

    @JvmStatic
    fun canonicalPresetName(roleOrName: String): String? {
        val normalized = roleOrName.trim().lowercase(Locale.ROOT)
            .replace("-", "")
            .replace("_", "")
            .replace(" ", "")
        return when (normalized) {
            "antiair", "aa" -> ANTI_AIR
            "antiground", "ag", "cas", "strike" -> ANTI_GROUND
            "multirole", "multi" -> MULTIROLE
            else -> null
        }
    }

    @JvmStatic
    fun presetsFor(vehicleTypeId: ResourceLocation): Map<String, Map<String, String>> {
        val current = if (byVehicle.isEmpty() && !classpathLoaded) {
            loadFromClasspath()
        } else {
            byVehicle
        }
        return current[vehicleTypeId].orEmpty()
    }

    @JvmStatic
    fun selectionsForRole(vehicleTypeId: ResourceLocation, roleOrName: String): Map<String, String>? {
        val key = canonicalPresetName(roleOrName) ?: roleOrName
        return presetsFor(vehicleTypeId)[key]
    }

    internal fun toPresetCompound(definition: JsonObject, selections: Map<String, String>): CompoundTag {
        val selTag = CompoundTag()
        val countsTag = CompoundTag()
        val available = AircraftArmamentRegistry.mounts(definition).associateBy { it.get("Id").asString }
        for ((mountId, storeId) in selections) {
            val mount = available[mountId] ?: continue
            val allowed = mount.getAsJsonArray("AllowedStores")?.any { it.asString == storeId } == true
            if (!allowed) continue
            val store = AircraftArmamentRegistry.stores[ResourceLocation.tryParse(storeId)] ?: continue
            selTag.putString(mountId, storeId)
            countsTag.putInt(mountId, store.get("FixedRackCount")?.asInt ?: 1)
        }
        val tag = CompoundTag()
        tag.put("Selections", selTag)
        tag.put("Counts", countsTag)
        return tag
    }

    private fun reloadFromManager(manager: ResourceManager) {
        val merged = LinkedHashMap<ResourceLocation, Map<String, Map<String, String>>>()
        for (ns in manager.namespaces) {
            val loc = ResourceLocation(ns, "aircraft_default_presets.json")
            for (res in manager.getResourceStack(loc)) {
                runCatching {
                    res.open().use { stream ->
                        val root = JsonParser.parseReader(InputStreamReader(stream, StandardCharsets.UTF_8)).asJsonObject
                        parseInto(root, merged)
                    }
                }.onFailure { error ->
                    Mod.LOGGER.error("Failed to parse default aircraft presets from {}: {}", loc, error.message)
                }
            }
        }
        if (merged.isNotEmpty()) {
            byVehicle = merged
            classpathLoaded = true
        }
    }

    @Synchronized
    private fun loadFromClasspath(): Map<ResourceLocation, Map<String, Map<String, String>>> {
        if (byVehicle.isNotEmpty()) return byVehicle
        classpathLoaded = true
        val merged = LinkedHashMap<ResourceLocation, Map<String, Map<String, String>>>()
        for (ns in listOf("berts_vehicle_pack", "superbwarfare")) {
            val path = "/data/$ns/aircraft_default_presets.json"
            val stream = AircraftDefaultPresets::class.java.getResourceAsStream(path) ?: continue
            runCatching {
                stream.use { s ->
                    val root = JsonParser.parseReader(InputStreamReader(s, StandardCharsets.UTF_8)).asJsonObject
                    parseInto(root, merged)
                }
            }.onFailure { error ->
                Mod.LOGGER.error("Failed to load classpath aircraft presets {}: {}", path, error.message)
            }
        }
        byVehicle = merged
        return merged
    }

    internal fun parseInto(root: JsonObject, out: MutableMap<ResourceLocation, Map<String, Map<String, String>>>) {
        require(root.get("version")?.asInt == 1) { "Unsupported aircraft_default_presets version" }
        val aircraft = root.getAsJsonObject("aircraft") ?: return
        for ((vehKey, presetsEl) in aircraft.entrySet()) {
            val vehId = ResourceLocation.tryParse(vehKey) ?: continue
            val presetsObj = presetsEl.asJsonObject
            val presetMap = LinkedHashMap<String, Map<String, String>>()
            for ((presetName, selEl) in presetsObj.entrySet()) {
                val selObj = selEl.asJsonObject
                val choices = LinkedHashMap<String, String>()
                for ((mountId, storeEl) in selObj.entrySet()) {
                    choices[mountId] = storeEl.asString
                }
                presetMap[presetName] = choices
            }
            out[vehId] = presetMap
        }
    }
}
