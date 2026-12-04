package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.nbt.CompoundTag
import java.util.Locale

object AircraftRocketPodOrder {
    private const val LAST_SIDE: String = "BvpRocketLastSide"
    private const val NEXT_CHANNEL: String = "BvpRocketNextChannel"
    private const val GROUP_ORDER: String = "BvpRocketGroupOrder"

    internal fun ordered(candidates: List<Candidate>, last: Side?, cursor: Int): List<Candidate> {
        if (candidates.isEmpty()) return emptyList()
        val preferred = if (last == Side.LEFT) Side.RIGHT else Side.LEFT
        val start = Math.floorMod(cursor, candidates.size)
        val rotated = candidates.indices.map { index -> candidates[(start + index) % candidates.size] }
        return rotated.filter { it.side == preferred } + rotated.filter { it.side != preferred }
    }

    internal fun side(attachment: String?, lateral: Double): Side {
        if (attachment != null) {
            val words = attachment.lowercase(Locale.ROOT).split('_', '-', ' ', '.', ':', '/')
            if (words.contains("left")) return Side.LEFT
            if (words.contains("right")) return Side.RIGHT
        }
        return if (lateral < -1.0E-6) Side.RIGHT else Side.LEFT
    }

    internal fun candidates(vehicle: VehicleEntity, trigger: String): List<Candidate>? {
        val group = AircraftArmamentManager.groupFor(vehicle, trigger)
            ?.takeIf { it.category == "ROCKET_POD" }
            ?: return null
        val ready = group.members.mapNotNull { member ->
            val gun = vehicle.getGunData(member) ?: return@mapNotNull null
            if (gun.ammo.get() <= 0) return@mapNotNull null
            Candidate(member, side(gun.firePositionAttachment(), gun.firePosition().x))
        }
        val tag = vehicle.persistentData.getCompound(GROUP_ORDER).getCompound(group.representative)
        val last = when (tag.getString(LAST_SIDE)) {
            "left" -> Side.LEFT
            "right" -> Side.RIGHT
            else -> null
        }
        return ordered(ready, last, tag.getInt(NEXT_CHANNEL))
    }

    internal fun accepted(vehicle: VehicleEntity, channel: String, side: Side) {
        val group = AircraftArmamentManager.groupFor(vehicle, channel)
            ?.takeIf { it.category == "ROCKET_POD" }
            ?: return
        val index = group.members.indexOf(channel)
        if (index < 0) return
        val order = vehicle.persistentData.getCompound(GROUP_ORDER)
        val tag = order.getCompound(group.representative)
        tag.putString(LAST_SIDE, if (side == Side.LEFT) "left" else "right")
        tag.putInt(NEXT_CHANNEL, (index + 1) % group.members.size)
        order.put(group.representative, tag)
        vehicle.persistentData.put(GROUP_ORDER, order)
    }

    fun clear(vehicle: VehicleEntity) {
        vehicle.persistentData.remove(LAST_SIDE)
        vehicle.persistentData.remove(NEXT_CHANNEL)
        vehicle.persistentData.remove(GROUP_ORDER)
    }

    internal data class Candidate(val name: String, val side: Side)

    internal enum class Side {
        LEFT,
        RIGHT
    }
}
