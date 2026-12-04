package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonObject
import net.minecraft.world.phys.Vec3

object AircraftEcmPods {
    const val CATEGORY: String = "ECM_POD"
    private val EXTRA_CM_CATEGORIES: Set<String> = setOf(CATEGORY, "AIR_TO_AIR")

    fun isPod(store: JsonObject?): Boolean {
        return store?.get("Category")?.asString == CATEGORY
    }

    fun validateStore(store: JsonObject) {
        val category = store.get("Category")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString

        for (key in listOf("ExtraFlares", "ExtraChaff")) {
            val value = store.get(key) ?: continue
            require(category in EXTRA_CM_CATEGORIES) { "$key is only supported on ECM_POD and AIR_TO_AIR stores." }
            require(
                value.isJsonPrimitive &&
                    value.asJsonPrimitive.isNumber &&
                    value.asBigDecimal.intValueExact() in 0..2000
            ) { "$key must be an integer in 0..2000" }
        }

        if (category == CATEGORY) {
            require(store.has("Model") && store.has("Texture")) {
                "An ECM pod needs its physical model."
            }
            val forbidden = listOf(
                "TargetingPod",
                "ElectronicSupport",
                "Guidance",
                "FuelTank",
                "CommandGuidance",
                "Flight",
                "Bomb",
                "ProjectileProfile",
                "LaunchGunProfile",
                "GunProfile",
                "AmmoItem",
            )
            require(forbidden.none { store.has(it) }) {
                "An ECM pod cannot supply a sensor, fuel or firing payload."
            }
        }
    }

    fun extraCartridges(
        definition: JsonObject,
        selections: (String) -> String?,
        store: (String) -> JsonObject?,
        detached: (Vec3) -> Boolean,
    ): Pair<Int, Int> {
        var extraFlares = 0
        var extraChaff = 0
        val shared = runCatching { AircraftStoreAttachment.sharedAdapters(definition) }.getOrDefault(emptyMap())
        val sharedPylons = runCatching { AircraftStoreAttachment.sharedPylonAdapters(definition) }.getOrDefault(emptyMap())

        for (mount in AircraftArmamentRegistry.mounts(definition)) {
            val storeId = selections(mount.get("Id").asString) ?: continue
            val allowed = mount.getAsJsonArray("AllowedStores")?.any { it.asString == storeId } == true
            if (!allowed) continue
            val fitted = store(storeId) ?: continue
            val category = fitted.get("Category")
                ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                ?.asString

            var perPosFlares = 0
            var perPosChaff = 0
            if (category in EXTRA_CM_CATEGORIES) {
                perPosFlares += fitted.get("ExtraFlares")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
                    ?.asInt
                    ?.coerceIn(0, 2000) ?: 0
                perPosChaff += fitted.get("ExtraChaff")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
                    ?.asInt
                    ?.coerceIn(0, 2000) ?: 0
            }

            val pylonAdapter = runCatching {
                AircraftStoreAttachment.pylonAdapter(mount, sharedPylons, shared)
            }.getOrNull()
            if (pylonAdapter != null && pylonAdapter.appliesTo(storeId)) {
                perPosFlares += pylonAdapter.extraFlares
                perPosChaff += pylonAdapter.extraChaff
            }

            val adapter = runCatching {
                AircraftStoreAttachment.adapter(mount, fitted, storeId, shared)
            }.getOrNull()
            if (adapter != null) {
                perPosFlares += adapter.extraFlares
                perPosChaff += adapter.extraChaff
            }

            if (perPosFlares == 0 && perPosChaff == 0) continue
            val positions = AircraftArmamentRegistry.mountPositions(mount)
            val active = AircraftArmamentRegistry.storePositions(mount, fitted).count { index ->
                !detached(positions[index])
            }
            extraFlares = (extraFlares + perPosFlares * active).coerceAtMost(2000)
            extraChaff = (extraChaff + perPosChaff * active).coerceAtMost(2000)
        }
        return extraFlares to extraChaff
    }

    fun count(
        definition: JsonObject,
        selections: (String) -> String?,
        store: (String) -> JsonObject?,
        detached: (Vec3) -> Boolean,
    ): Int {
        var pods = 0
        for (mount in AircraftArmamentRegistry.mounts(definition)) {
            val id = selections(mount.get("Id").asString) ?: continue
            val allowed = mount.getAsJsonArray("AllowedStores")?.any { it.asString == id } == true
            if (!allowed) continue
            val pod = store(id)
            if (!isPod(pod)) continue
            val positions = AircraftArmamentRegistry.mountPositions(mount)
            pods += AircraftArmamentRegistry.storePositions(mount, pod!!).count { index ->
                !detached(positions[index])
            }
        }
        return pods
    }
}
