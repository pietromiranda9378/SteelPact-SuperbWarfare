package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.gson.JsonObject
import net.minecraft.core.BlockPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.max

object AircraftBombTargeting {
    private const val LEGACY_KEY: String = "BvpBombGpsTarget"
    private const val KEY: String = "BvpGpsWaypoints"
    const val MAX_SLOTS: Int = 32

    @JvmStatic
    fun isGpsStore(store: JsonObject?): Boolean {
        if (store == null) return false
        if (store.getAsJsonObject("Bomb")?.get("Mode")?.asString == "GPS") return true
        return store.get("Category")?.asString == "CRUISE" && store.has("Flight") && !store.has("Guidance")
    }

    @JvmStatic
    fun gpsCapacity(aircraft: Entity): Int {
        val vehicle = aircraft as? VehicleEntity ?: return 0
        val definition = AircraftArmamentManager.definition(vehicle) ?: return 0
        var total = 0
        for (mount in AircraftArmamentRegistry.mounts(definition)) {
            val id = mount.get("Id")?.asString ?: continue
            if (isGpsStore(AircraftArmamentManager.equippedStore(vehicle, id))) {
                total += AircraftArmamentManager.mountRemaining(vehicle, id)
            }
        }
        return total.coerceIn(0, MAX_SLOTS)
    }

    @JvmStatic
    fun gpsSlots(aircraft: Entity): List<BlockPos?> {
        val vehicle = aircraft as? VehicleEntity ?: return emptyList()
        val stored = read(vehicle)
        return List(max(gpsCapacity(vehicle), 0)) { stored.getOrNull(it) }
    }

    @JvmStatic
    fun setGpsTarget(player: ServerPlayer, aircraft: Entity, slot: Int, target: BlockPos): Boolean {
        val vehicle = aircraft as? VehicleEntity ?: return false
        if (!operator(player, vehicle) || AircraftArmamentManager.definition(vehicle) == null) return false
        val level = player.serverLevel()
        if (target.y !in level.minBuildHeight until level.maxBuildHeight ||
            abs(target.x) > 30000000 ||
            abs(target.z) > 30000000
        ) {
            return false
        }
        if (slot !in 0 until max(1, gpsCapacity(vehicle))) return false

        val slots = read(vehicle).toMutableList()
        while (slots.size <= slot) {
            slots.add(null)
        }
        slots[slot] = target
        write(vehicle, slots)
        return true
    }

    @JvmStatic
    fun setDiagnosticGpsTarget(aircraft: VehicleEntity, target: BlockPos) {
        check(java.lang.Boolean.getBoolean("bvp.diagnostics.scenarios"))
        write(aircraft, listOf(target))
    }

    @JvmStatic
    fun setGpsTarget(player: ServerPlayer, aircraft: Entity, target: BlockPos): Boolean {
        val vehicle = aircraft as? VehicleEntity ?: return false
        val slot = gpsSlots(vehicle).indexOfFirst { it == null }
        return setGpsTarget(player, aircraft, if (slot >= 0) slot else 0, target)
    }

    @JvmStatic
    fun clearGpsTarget(player: ServerPlayer, aircraft: Entity, slot: Int): Boolean {
        val vehicle = aircraft as? VehicleEntity ?: return false
        if (!operator(player, vehicle)) return false
        val slots = read(vehicle).toMutableList()
        if (slot !in slots.indices) return false
        slots[slot] = null
        write(vehicle, slots)
        return true
    }

    @JvmStatic
    fun clearGpsTarget(player: ServerPlayer, aircraft: Entity): Boolean {
        val vehicle = aircraft as? VehicleEntity ?: return false
        if (!operator(player, vehicle)) return false
        write(vehicle, emptyList())
        return true
    }

    @JvmStatic
    fun gpsTarget(vehicle: VehicleEntity): Vec3? {
        return read(vehicle).take(gpsCapacity(vehicle)).firstOrNull { it != null }?.center
    }

    @JvmStatic
    fun gpsTargetWithin(vehicle: VehicleEntity, origin: Vec3, range: Double): Vec3? {
        val level = vehicle.level()
        return read(vehicle).take(gpsCapacity(vehicle)).firstNotNullOfOrNull { pos ->
            pos?.takeIf { it.y in level.minBuildHeight until level.maxBuildHeight }
                ?.center
                ?.takeIf {
                    abs(it.x) <= 2.99999E7 &&
                        abs(it.z) <= 2.99999E7 &&
                        it.subtract(origin).horizontalDistance() <= range + 1.0
                }
        }
    }

    @JvmStatic
    internal fun storedWaypoints(vehicle: VehicleEntity): List<BlockPos?> {
        return read(vehicle)
    }

    @JvmStatic
    fun usedWaypoint(before: List<BlockPos?>, after: List<BlockPos?>): Vec3? {
        val index = before.indices.firstOrNull { before[it] != null && before[it] != after.getOrNull(it) }
        return index?.let { before[it]?.center }
    }

    @JvmStatic
    fun consumeGpsTarget(vehicle: VehicleEntity, used: Vec3?) {
        if (used == null) return
        val slots = read(vehicle).toMutableList()
        val index = slots.indexOfFirst { it != null && it.center == used }
        if (index >= 0) {
            slots.removeAt(index)
            write(vehicle, slots)
        }
    }

    private fun operator(player: ServerPlayer, vehicle: VehicleEntity): Boolean {
        return player.vehicle === vehicle &&
            vehicle.getSeatIndex(player) == 0 &&
            player.level() === vehicle.level() &&
            player.isAlive &&
            !player.isSpectator &&
            vehicle.isAlive &&
            !vehicle.isWreck
    }

    private fun read(vehicle: VehicleEntity): List<BlockPos?> {
        val data = vehicle.persistentData
        if (data.contains(LEGACY_KEY)) {
            val legacy = BlockPos.of(data.getLong(LEGACY_KEY))
            data.remove(LEGACY_KEY)
            write(vehicle, listOf(legacy) + readList(data).drop(1))
        }
        return readList(data)
    }

    private fun readList(data: CompoundTag): List<BlockPos?> {
        if (!data.contains(KEY, 9)) return emptyList()
        val list = data.getList(KEY, 10)
        return List(minOf(list.size, MAX_SLOTS)) { index ->
            val entry = list.getCompound(index)
            if (entry.contains("Pos", 4)) BlockPos.of(entry.getLong("Pos")) else null
        }
    }

    private fun write(vehicle: VehicleEntity, slots: List<BlockPos?>) {
        val trimmed = slots.take(MAX_SLOTS).dropLastWhile { it == null }
        if (trimmed.isEmpty()) {
            vehicle.persistentData.remove(KEY)
            return
        }
        val list = ListTag()
        for (pos in trimmed) {
            val tag = CompoundTag()
            if (pos != null) {
                tag.putLong("Pos", pos.asLong())
            }
            list.add(tag)
        }
        vehicle.persistentData.put(KEY, list)
    }
}
