package com.atsuishio.superbwarfare.api.vehicle.aim

data class VehicleAimSnapshot(
    val sequence: Int,
    val serverTick: Long,
    val channel: VehicleAimChannel,
    val seatIndex: Int,
    val selectedWeaponIndex: Int,
    val mode: VehicleAimMode,
    val targetYaw: Float,
    val targetPitch: Float,
    val actualYaw: Float,
    val actualPitch: Float,
    val locked: Boolean,
    val laidRangeBlocks: Float = Float.NaN
) {
    fun encode(): String {
        return buildString(104) {
            append(sequence).append(',')
            append(serverTick).append(',')
            append(channel.name).append(',')
            append(seatIndex).append(',')
            append(selectedWeaponIndex).append(',')
            append(mode.name).append(',')
            append(targetYaw).append(',')
            append(targetPitch).append(',')
            append(actualYaw).append(',')
            append(actualPitch).append(',')
            append(if (locked) 1 else 0)
            if (laidRangeBlocks.isFinite()) {
                append(',').append(laidRangeBlocks)
            }
        }
    }

    companion object {
        fun decode(payload: String): VehicleAimSnapshot? {
            val f = payload.split(',', limit = 12)
            if (f.size != 11 && f.size != 12) {
                return null
            }
            val parsed = runCatching {
                VehicleAimSnapshot(
                    sequence = f[0].toInt(),
                    serverTick = f[1].toLong(),
                    channel = VehicleAimChannel.valueOf(f[2]),
                    seatIndex = f[3].toInt(),
                    selectedWeaponIndex = f[4].toInt(),
                    mode = VehicleAimMode.valueOf(f[5]),
                    targetYaw = f[6].toFloat(),
                    targetPitch = f[7].toFloat(),
                    actualYaw = f[8].toFloat(),
                    actualPitch = f[9].toFloat(),
                    locked = f[10] == "1",
                    laidRangeBlocks = if (f.size == 12) f[11].toFloat() else Float.NaN
                )
            }.getOrNull() ?: return null

            val valid = parsed.seatIndex >= 0 &&
                parsed.targetYaw.isFinite() &&
                parsed.targetPitch.isFinite() &&
                parsed.actualYaw.isFinite() &&
                parsed.actualPitch.isFinite() &&
                (parsed.laidRangeBlocks.isNaN() || (parsed.laidRangeBlocks.isFinite() && parsed.laidRangeBlocks > 0.0f))

            return if (valid) parsed else null
        }
    }
}

object VehicleAimSnapshots {
    @JvmStatic
    fun encode(snapshots: Collection<VehicleAimSnapshot>): String {
        if (snapshots.size < 2) {
            return snapshots.firstOrNull()?.encode().orEmpty()
        }
        return snapshots.sortedBy { it.channel.ordinal }.joinToString("|") { it.encode() }
    }

    @JvmStatic
    fun decode(payload: String?): List<VehicleAimSnapshot> {
        return decodeStrict(payload) ?: emptyList()
    }

    @JvmStatic
    fun decodeStrict(payload: String?): List<VehicleAimSnapshot>? {
        if (payload.isNullOrBlank()) {
            return emptyList()
        }
        val fields = payload.split('|')
        val decoded = ArrayList<VehicleAimSnapshot>(fields.size)
        for (field in fields) {
            val snapshot = VehicleAimSnapshot.decode(field) ?: return null
            decoded.add(snapshot)
        }
        return decoded
    }
}
