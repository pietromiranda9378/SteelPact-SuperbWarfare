package com.atsuishio.superbwarfare.api.aircraft

internal object AircraftWeaponGroups {
    fun podAlias(storeId: String): String {
        return if (storeId == "berts_vehicle_pack:gsh23_pod") "AircraftGunPods" else "AircraftGunPods:$storeId"
    }

    fun groups(mounts: List<Mount>): List<Group> {
        val result = ArrayList<Group>()
        val gunPods = mounts.filter { it.category == "GUN_POD" }
        var emittedGunPods = false
        val seenStoreIds = HashSet<String>()

        for (mount in mounts) {
            if (mount.category == "GUN_POD") {
                if (!emittedGunPods) {
                    emittedGunPods = true
                    val channels = gunPods.flatMap { it.channels }.distinct()
                    if (channels.isNotEmpty()) {
                        result.add(
                            Group(
                                representative = "AircraftGunPods",
                                storeId = gunPods.first().storeId,
                                category = "GUN_POD",
                                storeName = "Gun pods",
                                members = channels,
                                mounts = gunPods.map { it.id }
                            )
                        )
                    }
                }
            } else if (seenStoreIds.add(mount.storeId)) {
                val matching = mounts.filter { it.storeId == mount.storeId }
                val first = matching.first()
                if (matching.any { it.category != first.category }) continue
                val members = when (first.category) {
                    "ROCKET_POD" -> matching.flatMap { it.channels }.distinct()
                    "BOMB", "AIR_TO_AIR", "AIR_TO_GROUND", "LASER_GUIDED", "COMMAND_GUIDED", "ANTI_RADIATION", "CRUISE" ->
                        matching.map { "AircraftStore:${it.id}" }
                    else -> emptyList()
                }
                if (members.isNotEmpty()) {
                    result.add(
                        Group(
                            representative = members.first(),
                            storeId = first.storeId,
                            category = first.category,
                            storeName = first.storeName,
                            members = members,
                            mounts = matching.map { it.id }
                        )
                    )
                }
            }
        }
        return result
    }

    fun orderedLiveMounts(mounts: List<String>, cursor: Int, remaining: (String) -> Int): List<String> {
        if (mounts.isEmpty()) return emptyList()
        val start = Math.floorMod(cursor, mounts.size)
        return mounts.indices
            .map { index -> mounts[(start + index) % mounts.size] }
            .filter { remaining(it) > 0 }
    }

    data class Group(
        val representative: String,
        val storeId: String,
        val category: String,
        val storeName: String,
        val members: List<String>,
        val mounts: List<String>
    )

    data class Mount(
        val id: String,
        val storeId: String,
        val category: String,
        val channels: List<String>,
        val storeName: String = storeId
    )
}
