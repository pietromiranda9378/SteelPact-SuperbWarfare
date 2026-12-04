package com.atsuishio.superbwarfare.api.vehicle.render

import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.saveddata.SavedData
import java.util.UUID
import kotlin.math.abs
import kotlin.math.min

class FarVehicleIndex : SavedData() {
    data class Position(val x: Double, val z: Double)

    val positions = LinkedHashMap<UUID, Position>()

    fun put(id: UUID, x: Double, z: Double) {
        if (x.isInfinite() || x.isNaN() || z.isInfinite() || z.isNaN() || abs(x) > 3.0e7 || abs(z) > 3.0e7) {
            return
        }
        if (id in positions || positions.size < 65536) {
            val next = Position(x, z)
            if (positions.put(id, next) != next) {
                setDirty()
            }
        }
    }

    fun remove(id: UUID) {
        if (positions.remove(id) != null) {
            setDirty()
        }
    }

    fun discover(list: ListTag, depth: Int = 0) {
        if (depth > 16) return
        for (i in 0 until min(list.size, 1024)) {
            val tag = list.getCompound(i)
            if (tag.hasUUID("UUID") && tag.contains("TurretHealth") && tag.contains("LeftWheelHealth")) {
                val p = tag.getList("Pos", 6)
                val id = tag.getUUID("UUID")
                if (p.size == 3 && id !in positions) {
                    put(id, p.getDouble(0), p.getDouble(2))
                }
            }
            discover(tag.getList("Passengers", 10), depth + 1)
        }
    }

    override fun save(tag: CompoundTag): CompoundTag {
        val list = ListTag()
        for ((id, p) in positions) {
            val entry = CompoundTag()
            entry.putUUID("UUID", id)
            entry.putDouble("X", p.x)
            entry.putDouble("Z", p.z)
            list.add(entry)
        }
        tag.put("Vehicles", list)
        return tag
    }

    companion object {
        fun load(tag: CompoundTag): FarVehicleIndex {
            val index = FarVehicleIndex()
            val list = tag.getList("Vehicles", 10)
            for (i in 0 until min(list.size, 65536)) {
                val entry = list.getCompound(i)
                if (entry.hasUUID("UUID")) {
                    index.put(entry.getUUID("UUID"), entry.getDouble("X"), entry.getDouble("Z"))
                }
            }
            return index
        }

        fun get(level: ServerLevel): FarVehicleIndex =
            level.dataStorage.computeIfAbsent(::load, ::FarVehicleIndex, "sbw_far_vehicle_index")
    }
}
