package com.atsuishio.superbwarfare.api.vehicle.action

import net.minecraft.resources.ResourceLocation
import java.util.UUID

data class VehicleActionSnapshot(
    val actionId: ResourceLocation,
    val sequence: Int,
    val serverTick: Long,
    val operatorId: UUID,
    val phaseId: ResourceLocation,
    val phaseTicks: Int,
    val targetId: ResourceLocation?,
    val inputHeld: Boolean
) {
    fun encode(): String = buildString(128) {
        append(actionId).append(',')
        append(sequence).append(',')
        append(serverTick).append(',')
        append(operatorId).append(',')
        append(phaseId).append(',')
        append(phaseTicks.coerceAtLeast(0)).append(',')
        append(targetId?.toString() ?: "").append(',')
        append(if (inputHeld) 1 else 0)
    }

    companion object {
        fun decode(payload: String): VehicleActionSnapshot? {
            val fields = payload.split(',', limit = 8)
            if (fields.size != 8) return null
            val snapshot = runCatching {
                VehicleActionSnapshot(
                    actionId = ResourceLocation(fields[0]),
                    sequence = fields[1].toInt(),
                    serverTick = fields[2].toLong(),
                    operatorId = UUID.fromString(fields[3]),
                    phaseId = ResourceLocation(fields[4]),
                    phaseTicks = fields[5].toInt(),
                    targetId = fields[6].takeIf { it.isNotEmpty() }?.let(::ResourceLocation),
                    inputHeld = fields[7] == "1"
                )
            }.getOrNull()
            return snapshot?.takeIf { it.phaseTicks >= 0 }
        }
    }
}

object VehicleActionSnapshots {
    @JvmStatic
    fun encode(snapshots: Collection<VehicleActionSnapshot>): String {
        if (snapshots.size < 2) {
            return snapshots.firstOrNull()?.encode() ?: ""
        }
        return snapshots.sortedBy { it.actionId.toString() }.joinToString("|") { it.encode() }
    }

    @JvmStatic
    fun decode(payload: String?): List<VehicleActionSnapshot> {
        if (payload.isNullOrBlank()) return emptyList()
        return payload.split('|').mapNotNull(VehicleActionSnapshot::decode)
    }
}
