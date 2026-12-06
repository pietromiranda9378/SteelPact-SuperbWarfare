package com.atsuishio.superbwarfare.tools.blast

import com.atsuishio.superbwarfare.Mod
import com.google.gson.Gson
import com.google.gson.JsonElement
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraft.world.entity.Entity
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue
import net.minecraftforge.event.AddReloadListenerEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries

@EventBusSubscriber(bus = EventBusSubscriber.Bus.FORGE)
object TntDefaults : SimpleJsonResourceReloadListener(Gson(), "blast") {
    @Volatile
    private var entries: Map<String, Double> = emptyMap()

    override fun apply(
        objects: Map<ResourceLocation, JsonElement>,
        manager: ResourceManager,
        profiler: ProfilerFiller,
    ) {
        val merged = LinkedHashMap<String, Double>()
        for ((id, json) in objects.entries.sortedBy { it.key.toString() }) {
            try {
                merged.putAll(TntDefaultTable.parse(json))
            } catch (e: RuntimeException) {
                Mod.LOGGER.error("Ignoring invalid TNT-equivalent table {}: {}", id, e.message)
            }
        }
        entries = merged
        Mod.LOGGER.debug("Loaded {} TNT-equivalent defaults", merged.size)
    }

    @JvmStatic
    fun get(key: String): Double? = entries[key]

    @JvmStatic
    fun forEntity(entity: Entity): Double? {
        if (entries.isEmpty()) return null
        val key = ForgeRegistries.ENTITY_TYPES.getKey(entity.type) ?: return null
        return entries[key.toString()]
    }

    @JvmStatic
    fun configured(value: DoubleValue, key: String): Double {
        val configValue = runCatching { value.get() }.getOrDefault(-1.0)
        return TntDefaultTable.configuredOrTable(configValue, get(key))
    }

    @SubscribeEvent
    fun onAddReloadListeners(event: AddReloadListenerEvent) {
        event.addListener(this)
    }
}
