package com.atsuishio.superbwarfare.api.aircraft

import com.google.common.collect.MapMaker
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3

object AircraftTargetingPods {
    const val CATEGORY: String = "TARGETING_POD"
    const val POD: String = "TargetingPod"
    const val ANY_PYLON: String = "AnyPylon"
    const val EXCEPT_MOUNTS: String = "ExceptMounts"
    const val MOUNT: String = "Mount"
    const val MOUNT_POSITION: String = "MountPosition"
    private val MOUNT_ID = Regex("[a-zA-Z0-9_.-]{1,48}")
    private val universal: MutableMap<JsonObject, Universal> = MapMaker().weakKeys().makeMap()

    fun validateStore(store: JsonObject) {
        val category = store.get("Category")?.asString
        if ((category == CATEGORY) != store.has(POD)) {
            throw IllegalArgumentException("A TARGETING_POD store needs a TargetingPod block, and only it has one")
        }

        val anyPylon = store.get(ANY_PYLON)
        if (anyPylon != null) {
            if ((category != CATEGORY && category != AircraftEcmPods.CATEGORY) || !anyPylon.isJsonObject) {
                throw IllegalArgumentException("AnyPylon is an object on a TARGETING_POD or ECM pod store")
            }
            val block = anyPylon.asJsonObject
            if (!block.keySet().all { it == EXCEPT_MOUNTS }) {
                throw IllegalArgumentException("Unknown AnyPylon key")
            }
            val except = block.get(EXCEPT_MOUNTS)
            if (except != null) {
                val valid = except.isJsonArray &&
                    except.asJsonArray.size() <= 32 &&
                    except.asJsonArray.all { it.isJsonPrimitive && it.asJsonPrimitive.isString && MOUNT_ID.matches(it.asString) }
                if (!valid) {
                    throw IllegalArgumentException("ExceptMounts lists up to 32 mount ids")
                }
            }
        }

        val pod = store.get(POD)
        if (pod != null) {
            if (!pod.isJsonObject || !store.has("Model")) {
                throw IllegalArgumentException("TargetingPod describes the eye of a modelled pod")
            }
            val block = pod.asJsonObject
            val allowedKeys = setOf("Eye", "YawLimit", "PitchMin", "PitchMax", "MaxZoom", "Range")
            if (!block.keySet().all { it in allowedKeys }) {
                throw IllegalArgumentException("Unknown TargetingPod key")
            }
            val eye = AircraftArmamentRegistry.vector(block.get("Eye"))
                ?: throw IllegalArgumentException("TargetingPod Eye must be a finite [x, y, z]")
            if (eye.length() > 8.0) {
                throw IllegalArgumentException("TargetingPod Eye is outside the store model")
            }
            validateGimbal(block)
        }
    }

    fun validateGimbal(pod: JsonObject) {
        fun number(key: String): Double {
            val element = pod.get(key)
                ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
                ?: throw IllegalArgumentException("$key must be a number")
            return element.asDouble
        }

        val yawLimit = number("YawLimit")
        require(yawLimit in 0.0..180.0)
        val pitchMin = number("PitchMin")
        require(pitchMin in -90.0..90.0)
        val pitchMax = number("PitchMax")
        require(pitchMin <= pitchMax && pitchMax <= 90.0)
        if (pod.get("MaxZoom") != null) {
            val maxZoom = number("MaxZoom")
            require(maxZoom.isFinite() && maxZoom in 1.0..24.0)
        }
        if (pod.get("Range") != null) {
            val range = number("Range")
            require(range.isFinite() && range in 1.0..8192.0)
        }
    }

    fun isPod(store: JsonObject?): Boolean {
        return store?.get("Category")?.asString == CATEGORY && store.has(POD)
    }

    fun offeredOn(store: JsonObject, mount: JsonObject): Boolean {
        val anyPylon = store.getAsJsonObject(ANY_PYLON) ?: return false
        if (!isPod(store) && !AircraftEcmPods.isPod(store)) return false
        if (mount.get("Internal")?.asBoolean == true) return false
        val allowUniversal = mount.get("AllowUniversalStores")
        if (allowUniversal != null) {
            if (!allowUniversal.isJsonPrimitive || !allowUniversal.asJsonPrimitive.isBoolean) {
                throw IllegalArgumentException("Mount AllowUniversalStores must be Boolean")
            }
            if (!allowUniversal.asBoolean) return false
        }
        val id = mount.get("Id")?.asString ?: return false
        val except = anyPylon.getAsJsonArray(EXCEPT_MOUNTS) ?: return true
        return except.none { it.asString == id }
    }

    fun withUniversalStores(definition: JsonObject, stores: Map<ResourceLocation, JsonObject>): JsonObject {
        if (definition.get("AllowUniversalStores")?.asBoolean == false) return definition
        universal[definition]?.takeIf { it.stores === stores }?.let { return it.definition }

        val offered = stores.entries.filter { (_, store) ->
            store.has(ANY_PYLON) && (isPod(store) || AircraftEcmPods.isPod(store))
        }
        var result = definition
        if (offered.isNotEmpty()) {
            val copy = definition.deepCopy()
            var changed = false
            for (mount in AircraftArmamentRegistry.mounts(copy)) {
                for ((id, store) in offered) {
                    if (offeredOn(store, mount)) {
                        val allowed = mount.getAsJsonArray("AllowedStores") ?: JsonArray().also {
                            mount.add("AllowedStores", it)
                        }
                        if (allowed.none { it.asString == id.toString() }) {
                            allowed.add(id.toString())
                            changed = true
                        }
                    }
                }
            }
            if (changed) {
                result = copy
            }
        }
        universal[definition] = Universal(stores, result)
        return result
    }

    fun eye(mount: JsonObject, store: JsonObject, storeId: String?, position: Int): Vec3 {
        val eye = requireNotNull(AircraftArmamentRegistry.vector(store.getAsJsonObject(POD)?.get("Eye")))
        val anchors = AircraftStoreAttachment.anchors(store)
        val placement = AircraftPylonRacks.layout(mount, store, 1, storeId).placements.first { it.position == position }
        return placement.point.add(anchors.hullDelta(eye.subtract(placement.anchor)))
    }

    fun storePod(mount: JsonObject, store: JsonObject, storeId: String?, position: Int): JsonObject {
        val gimbal = store.getAsJsonObject(POD)
        val eye = eye(mount, store, storeId, position)
        return JsonObject().apply {
            add(
                "Position",
                JsonArray().apply {
                    add(eye.x)
                    add(eye.y)
                    add(eye.z)
                }
            )
            for (key in listOf("YawLimit", "PitchMin", "PitchMax", "MaxZoom", "Range")) {
                gimbal.get(key)?.let { add(key, it.deepCopy()) }
            }
            val storeName = store.get("Name")?.asString ?: "Targeting pod"
            val mountName = mount.get("Name")?.asString ?: mount.get("Id").asString
            addProperty("Source", "$storeName on $mountName")
            addProperty(MOUNT, mount.get("Id").asString)
            addProperty(MOUNT_POSITION, position)
        }
    }

    fun effective(
        definition: JsonObject,
        selections: (String) -> String?,
        store: (String) -> JsonObject?,
        detached: (Vec3) -> Boolean
    ): JsonObject? {
        definition.getAsJsonObject("Pod")?.let { return it }
        for (mount in AircraftArmamentRegistry.mounts(definition)) {
            if (mount.get("Internal")?.asBoolean == true) continue
            val storeId = selections(mount.get("Id").asString) ?: continue
            val allowed = mount.getAsJsonArray("AllowedStores")?.any { it.asString == storeId } == true
            if (!allowed) continue
            val resolvedStore = store(storeId)?.takeIf(::isPod) ?: continue
            for (placement in AircraftPylonRacks.layout(mount, resolvedStore, 1, storeId).placements) {
                if (!detached(placement.point)) {
                    return storePod(mount, resolvedStore, storeId, placement.position)
                }
            }
        }
        return null
    }

    fun sweptPosition(definition: JsonObject, pod: JsonObject, speed: Double): Vec3? {
        val base = AircraftArmamentRegistry.vector(pod.get("Position")) ?: return null
        val mountId = pod.get(MOUNT)?.asString ?: return base
        val mount = AircraftArmamentRegistry.mounts(definition).firstOrNull { it.get("Id").asString == mountId }
            ?: return base
        val index = pod.get(MOUNT_POSITION)?.asInt ?: return base
        if (index !in AircraftArmamentRegistry.mountPositions(mount).indices) return base
        return AircraftMountSweep.position(mount, index, base, speed)
    }

    fun sweptPositionAtFraction(definition: JsonObject, pod: JsonObject, fraction: Double): Vec3? {
        val base = AircraftArmamentRegistry.vector(pod.get("Position")) ?: return null
        val mountId = pod.get(MOUNT)?.asString ?: return base
        val mount = AircraftArmamentRegistry.mounts(definition).firstOrNull { it.get("Id").asString == mountId }
            ?: return base
        val index = pod.get(MOUNT_POSITION)?.asInt ?: return base
        if (index !in AircraftArmamentRegistry.mountPositions(mount).indices) return base
        return AircraftMountSweep.positionAtFraction(mount, index, base, fraction)
    }

    private class Universal(
        val stores: Map<ResourceLocation, JsonObject>,
        val definition: JsonObject
    )
}
