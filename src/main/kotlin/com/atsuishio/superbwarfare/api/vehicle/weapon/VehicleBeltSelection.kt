package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.TickEvent.PlayerTickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.registries.ForgeRegistries
import java.util.WeakHashMap
import kotlin.math.abs

@EventBusSubscriber(modid = "superbwarfare")
object VehicleBeltSelection {
    const val SECONDARY_TAG = "SecondaryAmmoType"
    private const val SAVED_TAG = "SbwBeltChoices"
    const val STOPPED_SPEED = 0.05
    private val lastSeat = WeakHashMap<ServerPlayer, String>()

    @JvmStatic
    fun belts(data: GunData): List<Belt> {
        val consumers = data.get(GunProp.AMMO_CONSUMER)
        val belted = consumers.mapIndexedNotNull { index, consumer -> belt(index, consumer) }
        if (belted.isNotEmpty()) return belted

        val fallback = data.default.name?.takeIf { it.isNotBlank() }
        val names = consumers.map { consumer ->
            consumer.override?.get("Name")?.takeIf { it.isJsonPrimitive }?.asString
        }
        return singleShells(names, fallback)
    }

    @JvmStatic
    fun singleShells(names: List<String?>, fallback: String?): List<Belt> {
        if (names.size < 2) return emptyList()
        val base = names.mapIndexed { index, name ->
            name?.takeIf { it.isNotBlank() } ?: fallback ?: "Ammo ${index + 1}"
        }
        val repeated = base.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        return base.mapIndexed { index, name ->
            val label = if (name in repeated) "$name #${index + 1}" else name
            Belt(index, label, listOf(BeltRound(1, name, "INHERIT")))
        }
    }

    private fun belt(index: Int, consumer: AmmoConsumer): Belt? {
        val beltObj = consumer.override?.getAsJsonObject("ProjectileBelt") ?: return null
        val rounds = beltObj.getAsJsonArray("Rounds")?.mapNotNull { element ->
            val obj = element as? JsonObject ?: return@mapNotNull null
            val label = obj.get("DisplayLabel")?.asString ?: obj.get("Round")?.asString ?: "?"
            val shots = obj.get("Shots")?.asInt ?: 1
            val tracer = obj.get("Tracer")?.asString ?: "INHERIT"
            BeltRound(shots, label, tracer)
        } ?: emptyList()
        val name = beltObj.get("Name")?.asString?.takeIf { it.isNotBlank() }
            ?: beltObj.get("Name")?.asString
            ?: "Belt ${index + 1}"
        return Belt(index, name, rounds)
    }

    @JvmStatic
    fun sequenceText(rounds: List<BeltRound>): String {
        return rounds.joinToString(", ") { "${it.shots}x ${it.label}${if (traced(it.tracer)) " (tracer)" else ""}" }
    }

    @JvmStatic
    fun traced(tracer: String): Boolean {
        return tracer !in setOf("NONE", "SUPPRESS", "INHERIT")
    }

    @JvmStatic
    fun canEdit(vehicle: VehicleEntity): Boolean {
        return stopped(vehicle.onGround(), vehicle.deltaMovement.x, vehicle.deltaMovement.y, vehicle.deltaMovement.z)
    }

    @JvmStatic
    fun stopped(onGround: Boolean, dx: Double, dy: Double, dz: Double): Boolean {
        return onGround && dx * dx + dz * dz <= STOPPED_SPEED * STOPPED_SPEED && abs(dy) <= 0.2
    }

    @JvmStatic
    fun beltGuns(vehicle: VehicleEntity, seat: Int): List<String> {
        return vehicle.getWeaponIds(seat).filter { weapon ->
            val data = vehicle.getGunData(weapon)
            data != null && belts(data).isNotEmpty()
        }
    }

    @JvmStatic
    fun secondary(data: GunData): Int {
        return if (data.data().contains(SECONDARY_TAG)) data.data().getInt(SECONDARY_TAG) else -1
    }

    @JvmStatic
    fun configured(data: GunData): Boolean = VehicleBeltSetupState.configured(data.data())

    @JvmStatic
    fun swapTarget(selected: Int, secondary: Int, size: Int): Int? {
        return if (secondary in 0 until size && secondary != selected) secondary else null
    }

    @JvmStatic
    fun swap(vehicle: VehicleEntity, data: GunData): Boolean {
        val size = data.get(GunProp.AMMO_CONSUMER).size
        val selected = data.selectedAmmoType.get()
        val target = swapTarget(selected, secondary(data), size) ?: return false
        val transition = data.changeAmmoConsumerWithResult(target, vehicle.ammoSupplier, vehicle.vehicleReloadTransitionPolicy())
        if (transition.previousAmmoConsumerIndex == transition.selectedAmmoConsumerIndex) {
            return false
        }
        data.data().putInt(SECONDARY_TAG, selected)
        return true
    }

    @JvmStatic
    fun select(player: ServerPlayer, weapon: String, primary: Int, secondary: Int, save: Boolean): Boolean {
        val vehicle = player.vehicle as? VehicleEntity ?: return false
        val seat = vehicle.getSeatIndex(player)
        if (!canEdit(vehicle) || !vehicle.getWeaponIds(seat).contains(weapon)) return false
        val data = vehicle.getGunData(weapon) ?: return false
        val indices = belts(data).map { it.index }.toSet()
        if (primary !in indices || (secondary != -1 && secondary !in indices)) return false
        apply(vehicle, weapon, primary, secondary)
        if (save) {
            save(player, vehicle, seat, weapon, belts(data))
        }
        return true
    }

    private fun apply(vehicle: VehicleEntity, weapon: String, primary: Int, secondary: Int) {
        vehicle.modifyGunData(weapon) { data ->
            if (data.selectedAmmoType.get() != primary) {
                data.changeAmmoConsumerWithResult(primary, vehicle.ammoSupplier, vehicle.vehicleReloadTransitionPolicy())
                VehicleReloadAudio.cancel(vehicle, data.vehicleWeaponIdentity, "belt_selected")
            }
            if (secondary != primary && secondary >= 0) {
                data.data().putInt(SECONDARY_TAG, secondary)
            } else {
                data.data().remove(SECONDARY_TAG)
            }
            if (data.selectedAmmoType.get() == primary) {
                VehicleBeltSetupState.confirm(data.data())
            }
        }
    }

    @JvmStatic
    fun saveKey(vehicleType: String, seat: Int, weapon: String): String = "$vehicleType|$seat|$weapon"

    private fun vehicleType(vehicle: VehicleEntity): String {
        return ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type).toString()
    }

    private fun savedRoot(player: Player): CompoundTag {
        val persisted = player.persistentData.getCompound("PlayerPersisted")
        player.persistentData.put("PlayerPersisted", persisted)
        if (!persisted.contains(SAVED_TAG)) {
            persisted.put(SAVED_TAG, CompoundTag())
        }
        return persisted.getCompound(SAVED_TAG)
    }

    private fun save(player: Player, vehicle: VehicleEntity, seat: Int, weapon: String, belts: List<Belt>) {
        val data = vehicle.getGunData(weapon) ?: return
        val tag = CompoundTag()
        belts.firstOrNull { it.index == data.selectedAmmoType.get() }?.let {
            tag.putString("Primary", it.name)
        }
        belts.firstOrNull { it.index == secondary(data) }?.let {
            tag.putString("Secondary", it.name)
        }
        savedRoot(player).put(saveKey(vehicleType(vehicle), seat, weapon), tag)
    }

    private fun applySaved(player: ServerPlayer, vehicle: VehicleEntity, seat: Int) {
        val root = savedRoot(player)
        for (weapon in vehicle.getWeaponIds(seat)) {
            val tag = root.getCompound(saveKey(vehicleType(vehicle), seat, weapon))
            if (tag.isEmpty) continue
            val data = vehicle.getGunData(weapon) ?: continue
            val belts = belts(data)
            val primary = belts.firstOrNull { it.name == tag.getString("Primary") }?.index ?: continue
            val secondary = belts.firstOrNull { it.name == tag.getString("Secondary") }?.index ?: -1
            if (primary != data.selectedAmmoType.get() || secondary != secondary(data) || !configured(data)) {
                apply(vehicle, weapon, primary, secondary)
            }
        }
    }

    @SubscribeEvent
    fun onPlayerTick(event: PlayerTickEvent) {
        if (event.phase !== Phase.END) return
        val player = event.player as? ServerPlayer ?: return
        if (player.tickCount % 10 != 0) return
        val vehicle = player.vehicle as? VehicleEntity
        val seat = vehicle?.getSeatIndex(player) ?: -1
        val key = if (vehicle != null && seat >= 0) "${vehicle.uuid}|$seat" else ""
        if (lastSeat.put(player, key) != key && vehicle != null && seat >= 0) {
            applySaved(player, vehicle, seat)
        }
    }

    data class Belt(
        val index: Int,
        val name: String,
        val rounds: List<BeltRound>,
    )

    data class BeltRound(
        val shots: Int,
        val label: String,
        val tracer: String,
    )
}
