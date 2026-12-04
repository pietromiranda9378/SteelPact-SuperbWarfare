package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.registries.ForgeRegistries

object AircraftLoadoutSnapshots {
    const val KEY: String = "BvpAircraftReloadSnapshots"
    const val MAX_SNAPSHOTS: Int = 32

    private fun all(player: ServerPlayer): CompoundTag {
        val root = player.persistentData
        if (!root.contains(KEY, 10)) {
            root.put(KEY, CompoundTag())
        }
        return root.getCompound(KEY)
    }

    fun record(player: ServerPlayer, vehicle: VehicleEntity, equipment: CompoundTag) {
        val all = all(player)
        val key = vehicle.uuid.toString()
        all.remove(key)
        while (all.allKeys.size >= MAX_SNAPSHOTS) {
            val oldest = all.allKeys.minByOrNull { all.getCompound(it).getLong("Time") } ?: break
            all.remove(oldest)
        }
        val tag = CompoundTag()
        tag.putString("Type", ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type).toString())
        tag.putLong("Time", player.serverLevel().gameTime)
        tag.put("Selections", equipment.getCompound("Selections").copy())
        tag.put("Counts", equipment.getCompound("Counts").copy())
        all.put(key, tag)
    }

    fun snapshot(player: ServerPlayer, vehicle: VehicleEntity): CompoundTag? {
        val tag = all(player).getCompound(vehicle.uuid.toString())
        return if (!tag.isEmpty) tag else null
    }

    fun restore(player: ServerPlayer, vehicle: VehicleEntity): String {
        val name = vehicle.displayName.string
        val snap = snapshot(player, vehicle)
            ?: throw IllegalArgumentException(
                "No saved loadout for this $name: open the pylon menu (loadout editor) and close it once to save one."
            )
        require(snap.getString("Type") == ForgeRegistries.ENTITY_TYPES.getKey(vehicle.type).toString()) {
            "The saved loadout belongs to another aircraft type."
        }
        val stations = AircraftArmamentManager.adminRestore(
            vehicle,
            snap.getCompound("Selections"),
            snap.getCompound("Counts"),
        )
        return if (stations == 0) {
            "$name reset to its clean loadout and refilled."
        } else {
            "$name refitted to your last loadout ($stations station${if (stations == 1) "" else "s"}) and refilled."
        }
    }
}
