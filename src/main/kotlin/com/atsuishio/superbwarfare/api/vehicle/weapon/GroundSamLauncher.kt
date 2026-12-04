package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.aircraft.AircraftHitRules
import com.atsuishio.superbwarfare.api.aircraft.AircraftHitRules.MissileClass
import com.atsuishio.superbwarfare.api.aircraft.AircraftMissileLauncher
import com.atsuishio.superbwarfare.data.gun.ShootParameters
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.AddReloadListenerEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.PlayerTickEvent
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries
import java.util.WeakHashMap
import kotlin.math.roundToInt

@EventBusSubscriber(modid = "superbwarfare")
object GroundSamLauncher {
    const val CHANNEL_PREFIX = "ground_sam:"
    val DEFAULT_HIT_CLASS: MissileClass = MissileClass.SHORT

    private var definitions: Map<ResourceLocation, Definition> = emptyMap()
    var revision: Long = 0L
        private set

    private val active = WeakHashMap<ServerPlayer, Engagement>()
    private val lastStatus = WeakHashMap<ServerPlayer, Int>()

    fun definition(vehicle: VehicleEntity): Definition? {
        val id = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type) ?: return null
        return definitions[id]
    }

    @JvmStatic
    fun radarRange(vehicle: VehicleEntity): Int? = definition(vehicle)?.radarRange

    private fun store(vehicle: VehicleEntity, weapon: String?): JsonObject? {
        if (weapon == null) return null
        return definition(vehicle)?.weapons?.get(weapon)
    }

    private fun refuses(store: JsonObject): Boolean {
        return store.get("WithoutLock")?.asString == "REFUSE"
    }

    @JvmStatic
    fun tryLaunch(parameters: ShootParameters): Boolean? {
        val vehicle = parameters.ammoSupplier as? VehicleEntity ?: return null
        if (vehicle.level().isClientSide) return null
        val weapon = parameters.data.vehicleWeaponIdentity ?: return null
        val store = store(vehicle, weapon) ?: return null
        if (!AircraftMissileLauncher.available()) return null
        val player = parameters.shooter as? ServerPlayer ?: return null
        val channel = "$CHANNEL_PREFIX$weapon"
        if (AircraftMissileLauncher.updateTowardSeeker(vehicle, player, channel, parameters.shootDirection, store) == 2 &&
            AircraftMissileLauncher.launchAt(vehicle, player, channel, parameters.shootPosition, parameters.shootDirection, store)
        ) {
            return true
        }
        if (!refuses(store)) return null
        player.displayClientMessage(Component.literal("${label(store)}: no lock").withStyle(ChatFormatting.RED), true)
        return false
    }

    private fun label(store: JsonObject): String = store.get("Name")?.asString ?: "SAM"

    private fun release(player: ServerPlayer) {
        active.remove(player)?.let {
            AircraftMissileLauncher.clear(it.vehicle, it.channel)
        }
        lastStatus.remove(player)
    }

    @SubscribeEvent
    fun tick(event: PlayerTickEvent) {
        if (event.phase !== Phase.END) return
        val player = event.player as? ServerPlayer ?: return
        val vehicle = player.vehicle as? VehicleEntity
        if (vehicle == null || vehicle.isWreck() || definitions.isEmpty()) {
            if (active.containsKey(player)) release(player)
            return
        }
        val weapon = vehicle.getGunName(vehicle.getSeatIndex(player))
        val store = store(vehicle, weapon)
        if (store == null || weapon == null) {
            if (active.containsKey(player)) release(player)
            return
        }
        val channel = "$CHANNEL_PREFIX$weapon"
        val engagement = Engagement(vehicle, channel)
        val previous = active.put(player, engagement)
        if (previous != null && previous != engagement) {
            AircraftMissileLauncher.clear(previous.vehicle, previous.channel)
        }
        val status = AircraftMissileLauncher.updateTowardSeeker(vehicle, player, channel, vehicle.getShootVec(weapon, 1.0F), store)
        if (status >= 0) {
            hud(player, vehicle, store, channel, status)
        }
    }

    private fun hud(player: ServerPlayer, vehicle: VehicleEntity, store: JsonObject, channel: String, status: Int) {
        val now = player.serverLevel().gameTime
        val changed = lastStatus.put(player, status) != status
        val manual = !refuses(store)
        val text = when (status) {
            1 -> {
                val pct = (AircraftMissileLauncher.state(vehicle, channel).getDouble("Progress").coerceIn(0.0, 1.0) * 100).roundToInt()
                Component.literal("${label(store)}: ACQUIRING $pct%").withStyle(ChatFormatting.YELLOW)
            }
            2 -> {
                val tone = AircraftMissileLauncher.state(vehicle, channel)
                val dist = vehicle.position().distanceTo(Vec3(tone.getDouble("TargetX"), tone.getDouble("TargetY"), tone.getDouble("TargetZ"))).roundToInt()
                Component.literal("${label(store)}: LOCK $dist m — FIRE").withStyle(ChatFormatting.GREEN)
            }
            else -> Component.literal("${label(store)}: SEARCH${if (manual) " · manual guidance" else ""}").withStyle(ChatFormatting.GRAY)
        }
        if (changed || now % 10L == 0L) {
            player.displayClientMessage(text, true)
        }

        val soundKey = when (status) {
            1 -> if (now % 6L == 0L) "LockingSound" else null
            2 -> if (changed || now % 12L == 0L) "LockedSound" else null
            else -> null
        }
        if (soundKey != null) {
            val soundId = store.get(soundKey)?.asString
                ?: if (soundKey == "LockingSound") "superbwarfare:javelin_locking" else "superbwarfare:javelin_locked"
            ResourceLocation.tryParse(soundId)?.let {
                player.playNotifySound(SoundEvent.createVariableRangeEvent(it), SoundSource.PLAYERS, 1.0F, 1.0F)
            }
        }
    }

    @SubscribeEvent
    fun loggedOut(event: PlayerLoggedOutEvent) {
        (event.entity as? ServerPlayer)?.let(::release)
    }

    @SubscribeEvent
    fun stopped(event: ServerStoppedEvent) {
        active.clear()
        lastStatus.clear()
    }

    internal fun parse(obj: JsonObject): Definition {
        val schema = obj.get("Schema")
        require(schema != null && schema.asInt == 1) { "Schema must be 1" }
        val radarRange = obj.getAsJsonObject("Radar")?.get("Range")?.asInt
        if (radarRange != null) {
            require(radarRange in 16..4096) { "Radar.Range must be 16..4096" }
        }
        val weapons = LinkedHashMap<String, JsonObject>()
        val weaponEntries = obj.getAsJsonObject("Weapons")?.entrySet() ?: emptySet()
        for ((name, element) in weaponEntries) {
            val store = element.asJsonObject.deepCopy()
            require(AircraftMissileLauncher.guidance(store) != null) { "$name has no Guidance" }
            val withoutLock = store.get("WithoutLock")?.asString
            require(withoutLock in setOf(null, "NATIVE", "REFUSE")) { "$name WithoutLock must be NATIVE or REFUSE" }
            if (!store.has("AirHitClass")) {
                store.addProperty("AirHitClass", DEFAULT_HIT_CLASS.name)
            }
            val parsedClass = runCatching { MissileClass.valueOf(store.get("AirHitClass").asString) }.getOrNull()
            require(parsedClass != null) {
                "$name AirHitClass must be one of ${MissileClass.entries.joinToString()}"
            }
            weapons[name] = store
        }
        require(weapons.isNotEmpty() || radarRange != null) { "No weapons" }
        return Definition(radarRange, weapons)
    }

    @SubscribeEvent
    fun reload(event: AddReloadListenerEvent) {
        event.addListener(Listener())
    }

    data class Definition(
        val radarRange: Int?,
        val weapons: Map<String, JsonObject>,
    )

    private data class Engagement(
        val vehicle: VehicleEntity,
        val channel: String,
    )

    private class Listener : SimpleJsonResourceReloadListener(Gson(), "sbw/ground_sams") {
        override fun apply(input: Map<ResourceLocation, JsonElement>, resources: ResourceManager, profiler: ProfilerFiller) {
            val loaded = LinkedHashMap<ResourceLocation, Definition>()
            for ((id, value) in input) {
                try {
                    loaded[id] = parse(value.asJsonObject)
                } catch (e: Exception) {
                    Mod.LOGGER.error("Invalid ground SAM {}: {}", id, e.message)
                }
            }
            definitions = loaded
            revision++
        }
    }
}
