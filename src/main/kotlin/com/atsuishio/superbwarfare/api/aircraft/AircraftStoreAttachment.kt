package com.atsuishio.superbwarfare.api.aircraft

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import java.math.BigDecimal
import java.util.Collections

object AircraftStoreAttachment {
    const val STATIONS: String = "Stations"
    const val LEFT_STATIONS: String = "LeftStations"
    const val RIGHT_STATIONS: String = "RightStations"
    const val SIDE_ANCHORS: String = "SideMountAnchors"
    const val SIDE_MODELS: String = "SideModels"
    const val AXIS: String = "MountAxis"
    const val LAUNCH_OFFSET_OVERRIDE: String = "LaunchOffsetOverride"
    const val RACK_ADAPTER: String = "RackAdapter"
    const val MOUNT_ADAPTERS: String = "RackAdapters"
    const val ADAPTERS: String = "Adapters"
    const val ADAPTER_REF: String = "AdapterRef"
    const val PYLON_ADAPTER: String = "PylonAdapter"
    const val PYLON_ADAPTERS: String = "PylonAdapters"
    const val PYLON_ADAPTER_REF: String = "PylonAdapterRef"
    const val LUG_OFFSET: String = "LugOffset"
    const val RIGHT_MODEL: String = "RightModel"
    const val RIGHT_TEXTURE: String = "RightTexture"
    const val MIRROR_RIGHT: String = "MirrorRight"
    const val EXCEPT_STORES: String = "ExceptStores"
    const val ONLY_STORES: String = "OnlyStores"
    const val ROTATION: String = "Rotation"
    const val PREFER_ADAPTER: String = "PreferRackAdapter"
    const val MAX_STATIONS: Int = 32
    const val MAX_SHARED_ADAPTERS: Int = 192
    const val MAX_STATION_REACH: Double = 4.0
    const val MAX_ADAPTER_REACH: Double = 4.0

    private val ADAPTER_KEYS: Set<String> = setOf(
        "Model",
        "Texture",
        "MountAnchor",
        "Stations",
        "AdapterRef",
        "Rotation",
        "SideModels",
        "Scale",
        "ModelForward",
        "ExtraFlares",
        "ExtraChaff"
    )
    private val PYLON_ADAPTER_KEYS: Set<String> = ADAPTER_KEYS + setOf(
        "PylonAdapterRef",
        "LugOffset",
        "RightModel",
        "RightTexture",
        "MirrorRight",
        "ExceptStores",
        "OnlyStores"
    )

    private fun negateZeroSafe(v: Double): Double = if (v == 0.0) 0.0 else -v

    private fun mirrorRotation(rot: Vec3): Vec3 = Vec3(rot.x, negateZeroSafe(rot.y), negateZeroSafe(rot.z))

    private fun combineRotation(a: Vec3?, b: Vec3?): Vec3? = when {
        a == null -> b
        b == null -> a
        else -> a.add(b)
    }

    fun stationsFor(stations: List<Station>, copies: Int, store: String?): List<Station>? {
        val matching = stations.filter { it.serves(copies, store) }
        return if (matching.size >= copies) matching.take(copies) else null
    }

    fun primary(stations: List<Station>, position: Vec3): Vec3 {
        return stations.firstOrNull {
            it.face == Face.BOTTOM && it.stores == null && (it.copies == null || it.copies.contains(1))
        }?.point ?: position
    }

    @JvmOverloads
    fun layout(
        positions: List<Vec3>,
        stations: List<List<Station>>,
        pair: Boolean,
        internal: Boolean,
        anchors: Anchors,
        adapter: RackAdapter?,
        copies: Int,
        spacing: Vec3,
        columns: Int? = null,
        store: String? = null,
        preferAdapter: Boolean = false,
        only: Int? = null,
        pylonAdapter: PylonAdapter? = null
    ): Layout {
        require(copies >= 1)
        require(only == null || only in positions.indices)

        val activePylon = pylonAdapter?.takeIf { it.appliesTo(store) }
        val hasStationOrAdapter = internal && (stations.any { it.isNotEmpty() } || adapter != null)

        if (internal && !hasStationOrAdapter) {
            if (activePylon == null) {
                val placements = (0 until copies).flatMap {
                    positions.mapIndexed { index, point ->
                        Placement(point, Face.BOTTOM, anchors.top, point.add(anchors.launchOffset), index)
                    }
                }
                return Layout(placements, emptyList())
            }
            val adapters = ArrayList<AdapterPlacement>()
            val basePlacements = positions.mapIndexedNotNull { index, point ->
                if (only != null && index != only) return@mapIndexedNotNull null
                val mirror = activePylon.shouldMirror(pair, index, point)
                val lugOffset = activePylon.effectiveLugOffset(mirror)
                val lugRot = activePylon.effectiveLugRotationDeg(mirror)
                adapters.add(AdapterPlacement(index, point, activePylon.adapter, activePylon.effectiveRotationDeg(mirror)))
                val effectivePoint = point.add(lugOffset)
                Placement(
                    effectivePoint,
                    activePylon.effectiveLugFace(mirror),
                    anchors.top,
                    effectivePoint.add(anchors.launchOffset),
                    index,
                    lugRot
                )
            }
            val placements = (0 until copies).flatMap { basePlacements }
            return Layout(placements, adapters)
        }

        val adapters = ArrayList<AdapterPlacement>()
        val perPosition = positions.mapIndexedNotNull { index, pos ->
            if (only != null && index != only) return@mapIndexedNotNull null
            val posStations = stations.getOrNull(index) ?: emptyList()
            val chosen = stationsFor(posStations, copies, store)
            val basePoint = primary(posStations, pos)
            val mirrorPylon = activePylon != null && activePylon.shouldMirror(pair, index, pos)
            val lugOffset = activePylon?.effectiveLugOffset(mirrorPylon) ?: Vec3.ZERO
            val pylonRot = activePylon?.effectiveRotationDeg(mirrorPylon)
            val lugRot = activePylon?.effectiveLugRotationDeg(mirrorPylon)
            val lugFace = activePylon?.effectiveLugFace(mirrorPylon) ?: Face.BOTTOM
            val effectiveBase = if (activePylon != null) basePoint.add(lugOffset) else basePoint
            if (activePylon != null) {
                adapters.add(AdapterPlacement(index, basePoint, activePylon.adapter, pylonRot))
            }

            val list: List<Placement> = if (chosen == null || (preferAdapter && adapter != null && adapter.stations.size == copies)) {
                if (adapter != null && adapter.stations.size == copies) {
                    val mirrorAdapter = pair && index == 1
                    val adapterRot = if (mirrorAdapter) adapter.rotationDeg?.let(::mirrorRotation) else adapter.rotationDeg
                    adapters.add(AdapterPlacement(index, effectiveBase, adapter, lugRot?.let { combineRotation(it, adapterRot) }))
                    val combinedRot = combineRotation(lugRot, adapterRot)
                    adapter.stations.map { rawStation ->
                        val station = if (mirrorAdapter) rawStation.mirrored() else rawStation
                        anchors.placement(effectiveBase.add(station.point), station.face, combineRotation(combinedRot, station.rotationDeg))
                    }
                } else {
                    (0 until copies).map { copy ->
                        val offset = if (internal && copies > 12) {
                            Vec3.ZERO
                        } else {
                            AircraftPylonRacks.offset(copy, copies, spacing, columns)
                        }
                        anchors.placement(effectiveBase.add(offset), lugFace, lugRot)
                    }
                }
            } else {
                chosen.map { station ->
                    val rel = if (activePylon != null) station.point.add(lugOffset) else station.point
                    val face = if (activePylon != null && station.face == Face.BOTTOM && lugFace != Face.BOTTOM) {
                        lugFace
                    } else {
                        station.face
                    }
                    anchors.placement(rel, face, combineRotation(lugRot, station.rotationDeg))
                }
            }
            list.map { it.copy(position = index) }
        }

        val placements = (0 until copies).flatMap { copy ->
            perPosition.map { it[copy] }
        }
        return Layout(placements, adapters)
    }

    private fun vector(value: JsonElement?, limit: Double, what: String): Vec3 {
        val vec = AircraftArmamentRegistry.vector(value)
            ?: throw IllegalArgumentException("$what must be a finite [x, y, z]")
        if (vec.length() > limit) {
            throw IllegalArgumentException("$what is too far from its reference point")
        }
        return vec
    }

    private fun ids(element: JsonElement?, what: String, minSize: Int = 1): Set<String> {
        val array = element as? JsonArray
            ?: throw IllegalArgumentException("$what must be a list of store ids")
        if (array.size() !in minSize..256) {
            throw IllegalArgumentException("$what must list $minSize to 256 stores")
        }
        val list = array.map { item ->
            if (!item.isJsonPrimitive || !item.asJsonPrimitive.isString) {
                throw IllegalArgumentException("$what must be a list of store ids")
            }
            val id = item.asString
            if (id.length > 128 || ResourceLocation.tryParse(id) == null) {
                throw IllegalArgumentException("$what contains invalid store id: $id")
            }
            id
        }
        if (list.distinct().size != list.size) {
            throw IllegalArgumentException("$what cannot contain duplicate store ids")
        }
        return list.toCollection(LinkedHashSet())
    }

    private fun rotation(value: JsonElement?, what: String): Vec3 {
        val rot = AircraftArmamentRegistry.vector(value)
            ?: throw IllegalArgumentException("$what must be a finite [pitch, yaw, roll]")
        if (rot.x !in -180.0..180.0 || rot.y !in -180.0..180.0 || rot.z !in -180.0..180.0) {
            throw IllegalArgumentException("$what angles must be within -180..180 degrees")
        }
        return rot
    }

    fun station(json: JsonElement, reference: Vec3, reach: Double = MAX_STATION_REACH): Station {
        if (!json.isJsonObject) {
            throw IllegalArgumentException("A station must be an object")
        }
        val obj = json.asJsonObject
        val allowedKeys = setOf("Point", "Face", "Copies", "Stores", "ExceptStores", "Rotation")
        if (!obj.keySet().all { it in allowedKeys }) {
            throw IllegalArgumentException("Unknown station key")
        }
        val point = vector(obj.get("Point"), 128.0, "Station Point")
        if (point.distanceTo(reference) > reach) {
            throw IllegalArgumentException("Station Point is too far from its mount")
        }
        val faceEl = obj.get("Face")
        val face = if (faceEl != null) {
            if (!faceEl.isJsonPrimitive || !faceEl.asJsonPrimitive.isString) {
                throw IllegalArgumentException("Face must be a string")
            }
            Face.of(faceEl.asString)
        } else {
            Face.BOTTOM
        }
        val copiesEl = obj.get("Copies")
        val copies = if (copiesEl != null) {
            val arr = copiesEl as? JsonArray ?: throw IllegalArgumentException("Copies must be a list")
            require(arr.size() in 1..12)
            val parsed = arr.map { el ->
                el.asBigDecimal.intValueExact().also { require(it in 1..12) }
            }
            require(parsed.distinct().size == parsed.size)
            parsed.toSet()
        } else {
            null
        }
        val rot = obj.get("Rotation")?.let { rotation(it, "Station Rotation") }
        val stores = obj.get("Stores")?.let { ids(it, "Stores") }
        val except = obj.get("ExceptStores")?.let { ids(it, "ExceptStores") } ?: emptySet()
        return Station(point, face, copies, stores, except, rot)
    }

    private fun stationList(json: JsonElement?, reference: Vec3): List<Station> {
        if (json == null) return emptyList()
        val arr = json as? JsonArray ?: throw IllegalArgumentException("Stations must be a list")
        if (arr.size() !in 1..MAX_STATIONS) {
            throw IllegalArgumentException("A mount has 1 to 32 stations")
        }
        return arr.map { station(it, reference) }
    }

    fun stations(mount: JsonObject): List<List<Station>> {
        val positions = AircraftArmamentRegistry.mountPositions(mount)
        return if (mount.has("Position")) {
            listOf(stationList(mount.get(STATIONS), positions[0]))
        } else {
            listOf(
                stationList(mount.get(LEFT_STATIONS), positions[0]),
                stationList(mount.get(RIGHT_STATIONS), positions[1])
            )
        }
    }

    @JvmOverloads
    fun validateMount(
        mount: JsonObject,
        shared: Map<String, JsonObject> = emptyMap(),
        sharedPylons: Map<String, JsonObject> = emptyMap()
    ) {
        mountAdapters(mount, shared)
        pylonAdapter(mount, sharedPylons, shared)
        val single = mount.has("Position")
        if (single) {
            if (mount.has(LEFT_STATIONS) || mount.has(RIGHT_STATIONS)) {
                throw IllegalArgumentException("A single mount uses Stations")
            }
        } else if (mount.has(STATIONS)) {
            throw IllegalArgumentException("A paired mount uses LeftStations and RightStations")
        }

        val lists = stations(mount)
        if (lists.all { it.isEmpty() }) return

        val allowed = (mount.getAsJsonArray("AllowedStores") ?: JsonArray()).map { it.asString }.toSet()
        for (list in lists) {
            for (station in list) {
                val storesOk = (station.stores ?: emptySet()).all { it in allowed }
                val exceptOk = station.except.all { it in allowed }
                if (!storesOk || !exceptOk) {
                    throw IllegalArgumentException("Station stores must be allowed on the mount")
                }
            }
        }
        if (!single) {
            val left = lists[0]
            val right = lists[1]
            if (left.size != right.size) {
                throw IllegalArgumentException("LeftStations and RightStations must mirror each other")
            }
            for ((l, r) in left.zip(right)) {
                if (l.face.mirrored() != r.face || l.copies != r.copies || l.stores != r.stores || l.except != r.except) {
                    throw IllegalArgumentException("LeftStations and RightStations must mirror each other")
                }
            }
        }
    }

    fun sideModel(store: JsonObject): SideModel? {
        val el = store.get(SIDE_MODELS) ?: return null
        if (!el.isJsonObject || !store.has("Model")) {
            throw IllegalArgumentException("SideModels describes an authored model")
        }
        val sides = el.asJsonObject
        if (sides.keySet() != setOf("Right")) {
            throw IllegalArgumentException("SideModels holds the Right model")
        }
        val right = sides.get("Right")
        if (!right.isJsonObject || right.asJsonObject.keySet() != setOf("Model", "Texture")) {
            throw IllegalArgumentException("SideModels Right needs Model and Texture")
        }
        fun location(key: String): ResourceLocation {
            val raw = right.asJsonObject.get(key)
                ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                ?.asString
            if (raw == null || raw.length > 128) {
                throw IllegalArgumentException("SideModels $key must be a resource location")
            }
            return ResourceLocation.tryParse(raw)
                ?: throw IllegalArgumentException("SideModels $key must be a resource location")
        }
        return SideModel(location("Model"), location("Texture"))
    }

    fun anchors(store: JsonObject): Anchors {
        val sides = store.getAsJsonObject(SIDE_ANCHORS)
        val top = AircraftStoreMountAnchor.read(store)
        val left = sides?.get("Left")?.let { AircraftArmamentRegistry.vector(it) }
        val right = sides?.get("Right")?.let { AircraftArmamentRegistry.vector(it) }
        val axis = store.get(AXIS)?.let { AircraftArmamentRegistry.vector(it) }
        val forward = store.get("ModelForward")?.asString ?: "-Z"
        val scale = store.get("Scale")?.asDouble ?: 1.0
        val launchOffset = AircraftArmamentRegistry.vector(store.get("LaunchOffset")) ?: Vec3.ZERO
        val launchOffsetOverride = store.get(LAUNCH_OFFSET_OVERRIDE)?.asBoolean == true
        return Anchors(top, left, right, axis, forward, scale, launchOffset, launchOffsetOverride)
    }

    fun sharedAdapters(definition: JsonObject): Map<String, JsonObject> {
        val el = definition.get(ADAPTERS) ?: return emptyMap()
        if (!el.isJsonObject || el.asJsonObject.size() > MAX_SHARED_ADAPTERS) {
            throw IllegalArgumentException("Adapters must be an object with at most 192 entries")
        }
        val out = LinkedHashMap<String, JsonObject>()
        val nameRegex = Regex("[a-zA-Z0-9_.:/-]{1,64}")
        for ((name, value) in el.asJsonObject.entrySet()) {
            if (!nameRegex.matches(name)) {
                throw IllegalArgumentException("Invalid shared adapter ID: $name")
            }
            if (!value.isJsonObject) {
                throw IllegalArgumentException("Shared adapter $name must be an object")
            }
            val obj = value.asJsonObject
            if (obj.has(ADAPTER_REF)) {
                throw IllegalArgumentException("Shared adapter $name cannot chain AdapterRef")
            }
            parseAdapter(obj)
            out[name] = obj
        }
        return Collections.unmodifiableMap(out)
    }

    fun sharedPylonAdapters(definition: JsonObject): Map<String, JsonObject> {
        val el = definition.get(PYLON_ADAPTERS) ?: return emptyMap()
        if (el.isJsonNull) return emptyMap()
        if (!el.isJsonObject || el.asJsonObject.size() > MAX_SHARED_ADAPTERS) {
            throw IllegalArgumentException("PylonAdapters must be an object with at most 192 entries")
        }
        val out = LinkedHashMap<String, JsonObject>()
        val nameRegex = Regex("[a-zA-Z0-9_.:/-]{1,64}")
        for ((name, value) in el.asJsonObject.entrySet()) {
            if (!nameRegex.matches(name)) {
                throw IllegalArgumentException("Invalid shared pylon adapter ID: $name")
            }
            if (!value.isJsonObject) {
                throw IllegalArgumentException("Shared pylon adapter $name must be an object")
            }
            val obj = value.asJsonObject
            if (obj.has(ADAPTER_REF) || obj.has(PYLON_ADAPTER_REF)) {
                throw IllegalArgumentException("Shared pylon adapter $name cannot chain AdapterRef or PylonAdapterRef")
            }
            parsePylonAdapter(obj, context = "Shared pylon adapter '$name'")
            out[name] = obj
        }
        return Collections.unmodifiableMap(out)
    }

    private fun mergePylonTemplate(template: JsonObject, override: JsonObject, context: String): JsonObject {
        if (override.has(LUG_OFFSET) && override.has(STATIONS)) {
            throw IllegalArgumentException("$context: cannot specify both LugOffset and Stations")
        }
        if (override.has(SIDE_MODELS) && (override.has(RIGHT_MODEL) || override.has(RIGHT_TEXTURE))) {
            throw IllegalArgumentException("$context: cannot combine SideModels with RightModel/RightTexture")
        }
        val merged = template.deepCopy()
        if (override.has(LUG_OFFSET)) merged.remove(STATIONS)
        if (override.has(STATIONS)) merged.remove(LUG_OFFSET)
        if (override.has(SIDE_MODELS)) {
            merged.remove(RIGHT_MODEL)
            merged.remove(RIGHT_TEXTURE)
        }
        if (override.has(RIGHT_MODEL) || override.has(RIGHT_TEXTURE)) {
            merged.remove(SIDE_MODELS)
        }
        for ((k, v) in override.entrySet()) {
            if (k != ADAPTER_REF && k != PYLON_ADAPTER_REF) {
                merged.add(k, v.deepCopy())
            }
        }
        return merged
    }

    fun resolveSharedAdapters(definition: JsonObject): JsonObject {
        val shared = sharedAdapters(definition)
        val sharedPylons = sharedPylonAdapters(definition)
        if (shared.isEmpty() && sharedPylons.isEmpty()) return definition.deepCopy()

        val copy = definition.deepCopy()
        for (mount in AircraftArmamentRegistry.mounts(copy)) {
            val map = mount.getAsJsonObject(MOUNT_ADAPTERS)
            if (map != null) {
                for ((key, el) in map.entrySet().toList()) {
                    if (!el.isJsonObject) continue
                    val obj = el.asJsonObject
                    val refKey = obj.get(ADAPTER_REF)
                        ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                        ?.asString
                        ?: continue
                    val base = shared[refKey] ?: throw IllegalArgumentException("Unknown AdapterRef: $refKey")
                    val template = base.deepCopy()
                    for ((k, v) in obj.entrySet()) {
                        if (k != ADAPTER_REF) {
                            template.add(k, v.deepCopy())
                        }
                    }
                    map.add(key, template)
                }
            }

            val pylonEl = mount.get(PYLON_ADAPTER)
            if (pylonEl != null && !pylonEl.isJsonNull) {
                val mountId = mount.get("Id")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                    ?.asString
                    ?: "<unnamed>"
                val context = "PylonAdapter on mount $mountId"
                if (pylonEl.isJsonPrimitive && pylonEl.asJsonPrimitive.isString) {
                    val refKey = pylonEl.asString
                    val base = sharedPylons[refKey] ?: shared[refKey]
                        ?: throw IllegalArgumentException("$context: Unknown PylonAdapterRef '$refKey'")
                    mount.add(PYLON_ADAPTER, base.deepCopy())
                } else if (pylonEl.isJsonObject) {
                    val obj = pylonEl.asJsonObject
                    if (obj.has(PYLON_ADAPTER_REF) && obj.has(ADAPTER_REF)) {
                        throw IllegalArgumentException("$context: cannot specify both AdapterRef and PylonAdapterRef")
                    }
                    val refAttr = when {
                        obj.has(PYLON_ADAPTER_REF) -> PYLON_ADAPTER_REF
                        obj.has(ADAPTER_REF) -> ADAPTER_REF
                        else -> null
                    }
                    if (refAttr != null) {
                        val refVal = obj.get(refAttr)
                        if (!refVal.isJsonPrimitive || !refVal.asJsonPrimitive.isString) {
                            throw IllegalArgumentException("$context: $refAttr must be a string")
                        }
                        val refKey = refVal.asString
                        val base = sharedPylons[refKey] ?: shared[refKey]
                            ?: throw IllegalArgumentException("$context: Unknown $refAttr '$refKey'")
                        mount.add(PYLON_ADAPTER, mergePylonTemplate(base, obj, context))
                    }
                }
            }
        }
        return copy
    }

    @JvmOverloads
    fun pylonAdapter(
        mount: JsonObject,
        sharedPylons: Map<String, JsonObject> = emptyMap(),
        sharedAdapters: Map<String, JsonObject> = emptyMap()
    ): PylonAdapter? {
        val raw = mount.get(PYLON_ADAPTER) ?: return null
        if (raw.isJsonNull) return null
        val mountId = mount.get("Id")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString
            ?: "<unnamed>"
        return parsePylonAdapter(raw, sharedPylons, sharedAdapters, "PylonAdapter on mount $mountId")
    }

    fun adapter(store: JsonObject): RackAdapter? {
        val el = store.get(RACK_ADAPTER) ?: return null
        if (!el.isJsonObject) {
            throw IllegalArgumentException("RackAdapter must be an object")
        }
        return parseAdapter(el.asJsonObject)
    }

    @JvmOverloads
    fun mountAdapters(mount: JsonObject, shared: Map<String, JsonObject> = emptyMap()): Map<String, RackAdapter> {
        val raw = mount.get(MOUNT_ADAPTERS) ?: return emptyMap()
        if (!raw.isJsonObject || raw.asJsonObject.size() > 256) {
            throw IllegalArgumentException("RackAdapters exceeds the bounded store catalogue")
        }
        val allowedEl = mount.get("AllowedStores")
        val allowed = if (allowedEl != null) {
            if (!allowedEl.isJsonArray || allowedEl.asJsonArray.size() > 256) {
                throw IllegalArgumentException("AllowedStores must be a bounded list")
            }
            if (allowedEl.asJsonArray.size() == 0) emptySet() else ids(allowedEl, "AllowedStores")
        } else {
            null
        }
        val result = LinkedHashMap<String, RackAdapter>()
        for ((storeId, desc) in raw.asJsonObject.entrySet()) {
            if (storeId.length > 128 || ResourceLocation.tryParse(storeId) == null) {
                throw IllegalArgumentException("Invalid RackAdapters store ID")
            }
            if (allowed != null && storeId !in allowed) {
                throw IllegalArgumentException("RackAdapters store must be allowed on mount: $storeId")
            }
            if (!desc.isJsonObject) {
                throw IllegalArgumentException("RackAdapters descriptor must be an object")
            }
            result[storeId] = parseAdapter(desc.asJsonObject, shared)
        }
        return Collections.unmodifiableMap(result)
    }

    @JvmOverloads
    fun adapter(
        mount: JsonObject,
        store: JsonObject,
        storeId: String?,
        shared: Map<String, JsonObject> = emptyMap()
    ): RackAdapter? {
        return mountAdapters(mount, shared)[storeId] ?: adapter(store)
    }

    @JvmOverloads
    fun prefersAdapter(
        mount: JsonObject,
        store: JsonObject,
        storeId: String?,
        shared: Map<String, JsonObject> = emptyMap()
    ): Boolean {
        return mountAdapters(mount, shared).containsKey(storeId) || prefersAdapter(store)
    }

    fun prefersAdapter(store: JsonObject): Boolean {
        val el = store.get(PREFER_ADAPTER) ?: return false
        if (!el.isJsonPrimitive || !el.asJsonPrimitive.isBoolean) {
            throw IllegalArgumentException("PreferRackAdapter must be boolean")
        }
        return el.asBoolean
    }

    private fun parseResourceLocation(element: JsonElement?, what: String): ResourceLocation {
        val raw = element
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString
            ?: throw IllegalArgumentException("$what is required")
        if (raw.length > 128) {
            throw IllegalArgumentException("$what is too long")
        }
        return ResourceLocation.tryParse(raw)
            ?: throw IllegalArgumentException("$what must be a resource location")
    }

    private fun parseAdapterSideModel(
        sideRaw: JsonElement,
        fallbackTexture: ResourceLocation,
        context: String
    ): SideModel {
        if (!sideRaw.isJsonObject || sideRaw.asJsonObject.keySet() != setOf("Right")) {
            throw IllegalArgumentException("$context SideModels holds Right")
        }
        val rightEl = sideRaw.asJsonObject.get("Right")
        if (rightEl.isJsonPrimitive && rightEl.asJsonPrimitive.isString) {
            val raw = rightEl.asString
            if (raw.length > 128) {
                throw IllegalArgumentException("$context SideModels Right model too long")
            }
            val model = ResourceLocation.tryParse(raw)
                ?: throw IllegalArgumentException("Invalid $context Right model")
            return SideModel(model, fallbackTexture)
        }
        if (!rightEl.isJsonObject ||
            !rightEl.asJsonObject.keySet().all { it in setOf("Model", "Texture") } ||
            !rightEl.asJsonObject.has("Model")
        ) {
            throw IllegalArgumentException("$context SideModels Right needs Model (and optional Texture)")
        }
        val obj = rightEl.asJsonObject
        val model = parseResourceLocation(obj.get("Model"), "$context SideModels Model")
        val texture = obj.get("Texture")?.let { parseResourceLocation(it, "$context SideModels Texture") }
            ?: fallbackTexture
        return SideModel(model, texture)
    }

    private fun parseAdapterScale(element: JsonElement?, context: String): Double {
        if (element == null) return 1.0
        if (!element.isJsonPrimitive || !element.asJsonPrimitive.isNumber) {
            throw IllegalArgumentException("$context Scale must be numeric")
        }
        val scale = element.asDouble
        if (!scale.isFinite() || scale !in 0.001..32.0) {
            throw IllegalArgumentException("$context Scale out of range")
        }
        return scale
    }

    private fun parseAdapterForward(element: JsonElement?, context: String): String {
        if (element == null) return "-Z"
        if (!element.isJsonPrimitive || !element.asJsonPrimitive.isString || element.asString !in AircraftStoreModelForward.values) {
            throw IllegalArgumentException("$context ModelForward must be -Z or +Z")
        }
        return element.asString
    }

    private fun parseAdapterExtraCm(effective: JsonObject, key: String, context: String): Int {
        val el = effective.get(key) ?: return 0
        val valid = el.isJsonPrimitive && el.asJsonPrimitive.isNumber &&
            runCatching { el.asBigDecimal.intValueExact() in 0..2000 }.getOrDefault(false)
        if (!valid) {
            throw IllegalArgumentException("$context $key must be an integer in 0..2000")
        }
        return el.asInt
    }

    private fun parsePylonAdapter(
        raw: JsonElement,
        sharedPylons: Map<String, JsonObject> = emptyMap(),
        sharedAdapters: Map<String, JsonObject> = emptyMap(),
        context: String = "PylonAdapter"
    ): PylonAdapter {
        val effective: JsonObject = if (raw.isJsonPrimitive && raw.asJsonPrimitive.isString) {
            val ref = raw.asString
            sharedPylons[ref] ?: sharedAdapters[ref]
                ?: throw IllegalArgumentException("$context: Unknown PylonAdapterRef '$ref'")
        } else {
            if (!raw.isJsonObject) {
                throw IllegalArgumentException("$context must be an object or shared adapter ID")
            }
            val obj = raw.asJsonObject
            obj.keySet().firstOrNull { it !in PYLON_ADAPTER_KEYS }?.let { badKey ->
                throw IllegalArgumentException("$context: Unknown key '$badKey'")
            }
            if (obj.has(ADAPTER_REF) && obj.has(PYLON_ADAPTER_REF)) {
                throw IllegalArgumentException("$context: cannot specify both AdapterRef and PylonAdapterRef")
            }
            if (obj.has(LUG_OFFSET) && obj.has(STATIONS)) {
                throw IllegalArgumentException("$context: cannot specify both LugOffset and Stations")
            }
            if (obj.has(SIDE_MODELS) && (obj.has(RIGHT_MODEL) || obj.has(RIGHT_TEXTURE))) {
                throw IllegalArgumentException("$context: cannot combine SideModels with RightModel/RightTexture")
            }
            val refAttr = when {
                obj.has(PYLON_ADAPTER_REF) -> PYLON_ADAPTER_REF
                obj.has(ADAPTER_REF) -> ADAPTER_REF
                else -> null
            }
            if (refAttr != null) {
                val refEl = obj.get(refAttr)
                if (!refEl.isJsonPrimitive || !refEl.asJsonPrimitive.isString) {
                    throw IllegalArgumentException("$context: $refAttr must be a string")
                }
                val ref = refEl.asString
                val base = sharedPylons[ref] ?: sharedAdapters[ref]
                    ?: throw IllegalArgumentException("$context: Unknown $refAttr '$ref'")
                mergePylonTemplate(base, obj, context)
            } else {
                obj
            }
        }

        effective.keySet().firstOrNull { it !in PYLON_ADAPTER_KEYS }?.let { badKey ->
            throw IllegalArgumentException("$context: Unknown key '$badKey'")
        }
        if (effective.has(LUG_OFFSET) && effective.has(STATIONS)) {
            throw IllegalArgumentException("$context: cannot specify both LugOffset and Stations")
        }
        if (effective.has(SIDE_MODELS) && (effective.has(RIGHT_MODEL) || effective.has(RIGHT_TEXTURE))) {
            throw IllegalArgumentException("$context: cannot combine SideModels with RightModel/RightTexture")
        }

        val model = parseResourceLocation(effective.get("Model"), "$context Model")
        val texture = parseResourceLocation(effective.get("Texture"), "$context Texture")
        val anchor = effective.get("MountAnchor")?.let { vector(it, 8.0, "$context MountAnchor") } ?: Vec3.ZERO

        val lugOffset: Vec3
        val lugFace: Face
        val lugRot: Vec3?
        if (effective.has(LUG_OFFSET)) {
            lugOffset = vector(effective.get(LUG_OFFSET), MAX_ADAPTER_REACH, "$context LugOffset")
            lugFace = Face.BOTTOM
            lugRot = null
        } else if (effective.has(STATIONS)) {
            val arr = effective.get(STATIONS) as? JsonArray
                ?: throw IllegalArgumentException("$context Stations must be a list")
            if (arr.size() != 1) {
                throw IllegalArgumentException("$context Stations must have exactly 1 entry (bottom lug)")
            }
            val s = station(arr[0], Vec3.ZERO, MAX_ADAPTER_REACH)
            if (s.copies != null || s.stores != null || s.except.isNotEmpty()) {
                throw IllegalArgumentException("$context station cannot filter copies or stores")
            }
            lugOffset = s.point
            lugFace = s.face
            lugRot = s.rotationDeg
        } else {
            lugOffset = Vec3.ZERO
            lugFace = Face.BOTTOM
            lugRot = null
        }

        val rot = effective.get(ROTATION)?.let { rotation(it, "$context Rotation") }
        val rightModel = when {
            effective.has(SIDE_MODELS) -> parseAdapterSideModel(effective.get(SIDE_MODELS), texture, context)
            effective.has(RIGHT_MODEL) || effective.has(RIGHT_TEXTURE) -> SideModel(
                effective.get(RIGHT_MODEL)?.let { parseResourceLocation(it, "$context RightModel") } ?: model,
                effective.get(RIGHT_TEXTURE)?.let { parseResourceLocation(it, "$context RightTexture") } ?: texture
            )
            else -> null
        }
        val scale = parseAdapterScale(effective.get("Scale"), context)
        val modelForward = parseAdapterForward(effective.get("ModelForward"), context)
        val mirrorEl = effective.get(MIRROR_RIGHT)
        val mirrorRight = if (mirrorEl != null) {
            if (!mirrorEl.isJsonPrimitive || !mirrorEl.asJsonPrimitive.isBoolean) {
                throw IllegalArgumentException("$context MirrorRight must be boolean")
            }
            mirrorEl.asBoolean
        } else {
            null
        }
        val exceptStores = effective.get(EXCEPT_STORES)?.let { ids(it, "$context ExceptStores", 0) } ?: emptySet()
        val onlyStores = effective.get(ONLY_STORES)?.let { ids(it, "$context OnlyStores", 1) }
        if (onlyStores != null) {
            val overlap = onlyStores.intersect(exceptStores)
            if (overlap.isNotEmpty()) {
                throw IllegalArgumentException("$context: OnlyStores and ExceptStores cannot overlap: $overlap")
            }
        }

        val adapter = RackAdapter(
            model = model,
            texture = texture,
            anchor = anchor,
            stations = Collections.singletonList(Station(lugOffset, lugFace, rotationDeg = lugRot)),
            rotationDeg = rot,
            rightModel = rightModel,
            scale = scale,
            modelForward = modelForward,
            extraFlares = parseAdapterExtraCm(effective, "ExtraFlares", context),
            extraChaff = parseAdapterExtraCm(effective, "ExtraChaff", context)
        )
        return PylonAdapter(
            adapter = adapter,
            lugOffset = lugOffset,
            lugFace = lugFace,
            lugRotationDeg = lugRot,
            exceptStores = Collections.unmodifiableSet(exceptStores),
            onlyStores = onlyStores?.let { Collections.unmodifiableSet(it) },
            mirrorRight = mirrorRight
        )
    }

    private fun parseAdapter(raw: JsonObject, shared: Map<String, JsonObject> = emptyMap()): RackAdapter {
        if (!raw.keySet().all { it in ADAPTER_KEYS }) {
            throw IllegalArgumentException("Unknown RackAdapter key")
        }
        val refEl = raw.get(ADAPTER_REF)
        val effective = if (refEl != null) {
            if (!refEl.isJsonPrimitive || !refEl.asJsonPrimitive.isString) {
                throw IllegalArgumentException("AdapterRef must be a string")
            }
            val ref = refEl.asString
            val base = shared[ref] ?: throw IllegalArgumentException("Unknown AdapterRef: $ref")
            base.deepCopy().apply {
                for ((k, v) in raw.entrySet()) {
                    if (k != ADAPTER_REF) add(k, v)
                }
            }
        } else {
            raw
        }

        val model = parseResourceLocation(effective.get("Model"), "RackAdapter Model")
        val texture = parseResourceLocation(effective.get("Texture"), "RackAdapter Texture")
        val anchor = effective.get("MountAnchor")?.let { vector(it, 8.0, "RackAdapter MountAnchor") } ?: Vec3.ZERO
        val stationsArr = effective.get(STATIONS) as? JsonArray
            ?: throw IllegalArgumentException("RackAdapter Stations must be a list")
        if (stationsArr.size() !in 1..12) {
            throw IllegalArgumentException("RackAdapter carries 1 to 12 copies")
        }
        val stations = stationsArr.map { station(it, Vec3.ZERO, MAX_ADAPTER_REACH) }
        if (!stations.all { it.copies == null && it.stores == null && it.except.isEmpty() }) {
            throw IllegalArgumentException("RackAdapter stations carry every copy")
        }
        val rot = effective.get(ROTATION)?.let { rotation(it, "RackAdapter Rotation") }
        val rightModel = effective.get(SIDE_MODELS)?.let { parseAdapterSideModel(it, texture, "RackAdapter") }
        val scale = parseAdapterScale(effective.get("Scale"), "RackAdapter")
        val modelForward = parseAdapterForward(effective.get("ModelForward"), "RackAdapter")
        return RackAdapter(
            model = model,
            texture = texture,
            anchor = anchor,
            stations = Collections.unmodifiableList(stations),
            rotationDeg = rot,
            rightModel = rightModel,
            scale = scale,
            modelForward = modelForward,
            extraFlares = parseAdapterExtraCm(effective, "ExtraFlares", "RackAdapter"),
            extraChaff = parseAdapterExtraCm(effective, "ExtraChaff", "RackAdapter")
        )
    }

    fun validateStore(store: JsonObject) {
        prefersAdapter(store)
        val nativePayloadEl = store.get("NativePayloadModel")
        if (nativePayloadEl != null) {
            if (!nativePayloadEl.isJsonPrimitive || !nativePayloadEl.asJsonPrimitive.isBoolean) {
                throw IllegalArgumentException("NativePayloadModel must be boolean")
            }
            if (nativePayloadEl.asBoolean) {
                val cap = store.get("Capacity")
                val valid = store.get("Category")?.asString == "ROCKET_POD" &&
                    cap != null && cap.isJsonPrimitive && cap.asJsonPrimitive.isNumber &&
                    cap.asBigDecimal.compareTo(BigDecimal.ONE) == 0 &&
                    store.get("FixedRackCount") == null
                if (!valid) {
                    throw IllegalArgumentException("NativePayloadModel requires one native rocket")
                }
                for (key in listOf("Model", "Texture")) {
                    val el = store.get(key)
                    if (el == null || !el.isJsonPrimitive || !el.asJsonPrimitive.isString || ResourceLocation.tryParse(el.asString) == null) {
                        throw IllegalArgumentException("NativePayloadModel requires $key")
                    }
                }
            }
        }

        val sideAnchorsEl = store.get(SIDE_ANCHORS)
        if (sideAnchorsEl != null) {
            if (!store.has("Model") || !sideAnchorsEl.isJsonObject) {
                throw IllegalArgumentException("SideMountAnchors describes an authored model")
            }
            val obj = sideAnchorsEl.asJsonObject
            if (obj.keySet() != setOf("Left", "Right")) {
                throw IllegalArgumentException("SideMountAnchors needs Left and Right")
            }
            for (key in listOf("Left", "Right")) {
                vector(obj.get(key), 8.0, "SideMountAnchors $key")
            }
        }

        sideModel(store)

        val axisEl = store.get(AXIS)
        if (axisEl != null) {
            if (!store.has("Model")) {
                throw IllegalArgumentException("MountAxis describes an authored model")
            }
            vector(axisEl, 8.0, "MountAxis")
        }

        val launchOffsetOverrideEl = store.get(LAUNCH_OFFSET_OVERRIDE)
        if (launchOffsetOverrideEl != null) {
            if (!launchOffsetOverrideEl.isJsonPrimitive || !launchOffsetOverrideEl.asJsonPrimitive.isBoolean || !store.has("LaunchOffset")) {
                throw IllegalArgumentException("LaunchOffsetOverride is a boolean that needs LaunchOffset")
            }
        }

        val rackAdapterEl = store.get(RACK_ADAPTER)
        if (rackAdapterEl != null) {
            if (!rackAdapterEl.isJsonObject || !store.has("Model")) {
                throw IllegalArgumentException("RackAdapter belongs to a modelled fixed rack store")
            }
            val adapter = requireNotNull(adapter(store))
            val expectedCopies = store.get("FixedRackCount")?.asInt ?: 1
            if (adapter.stations.size != expectedCopies) {
                throw IllegalArgumentException("RackAdapter needs one station per rack copy")
            }
        }
    }

    data class AdapterPlacement @JvmOverloads constructor(
        val position: Int,
        val point: Vec3,
        val adapter: RackAdapter,
        val rotationDeg: Vec3? = null
    ) {
        fun translated(offset: Vec3): AdapterPlacement = copy(point = point.add(offset))
    }

    data class Anchors @JvmOverloads constructor(
        val top: Vec3 = Vec3.ZERO,
        val left: Vec3? = null,
        val right: Vec3? = null,
        val axis: Vec3? = null,
        val modelForward: String = "-Z",
        val scale: Double = 1.0,
        val launchOffset: Vec3 = Vec3.ZERO,
        val launchOffsetOverride: Boolean = false
    ) {
        fun anchor(face: Face): Vec3 = when (face) {
            Face.BOTTOM -> top
            Face.RIGHT -> right ?: top
            Face.LEFT -> left ?: top
        }

        fun hullDelta(model: Vec3): Vec3 {
            val d = model.scale(scale)
            return if (modelForward == "+Z") d else Vec3(-d.x, d.y, -d.z)
        }

        @JvmOverloads
        fun placement(point: Vec3, face: Face, rotationDeg: Vec3? = null): Placement {
            val anchor = anchor(face)
            val launch = if (axis != null && !launchOffsetOverride) {
                point.add(hullDelta(axis.subtract(anchor)))
            } else {
                point.add(launchOffset)
            }
            return Placement(point, face, anchor, launch, rotationDeg = rotationDeg)
        }
    }

    enum class Face(val key: String) {
        BOTTOM("bottom"),
        LEFT("left"),
        RIGHT("right");

        fun mirrored(): Face = when (this) {
            LEFT -> RIGHT
            RIGHT -> LEFT
            BOTTOM -> BOTTOM
        }

        companion object {
            fun of(key: String): Face {
                return entries.firstOrNull { it.key == key }
                    ?: throw IllegalArgumentException("Face must be bottom, left or right")
            }
        }
    }

    data class Layout(
        val placements: List<Placement>,
        val adapters: List<AdapterPlacement>
    ) {
        val points: List<Vec3>
            get() = placements.map { it.point }
    }

    data class Placement @JvmOverloads constructor(
        val point: Vec3,
        val face: Face,
        val anchor: Vec3,
        val launch: Vec3,
        val position: Int = -1,
        val rotationDeg: Vec3? = null
    ) {
        fun translated(offset: Vec3): Placement = copy(point = point.add(offset), launch = launch.add(offset))
    }

    data class PylonAdapter @JvmOverloads constructor(
        val adapter: RackAdapter,
        val lugOffset: Vec3 = Vec3.ZERO,
        val lugFace: Face = Face.BOTTOM,
        val lugRotationDeg: Vec3? = null,
        val exceptStores: Set<String> = emptySet(),
        val onlyStores: Set<String>? = null,
        val mirrorRight: Boolean? = null
    ) {
        val model: ResourceLocation get() = adapter.model
        val texture: ResourceLocation get() = adapter.texture
        val anchor: Vec3 get() = adapter.anchor
        val rotationDeg: Vec3? get() = adapter.rotationDeg
        val rightModel: SideModel? get() = adapter.rightModel
        val scale: Double get() = adapter.scale
        val modelForward: String get() = adapter.modelForward
        val extraFlares: Int get() = adapter.extraFlares
        val extraChaff: Int get() = adapter.extraChaff

        fun appliesTo(storeId: String?): Boolean {
            if (storeId != null && storeId in exceptStores) return false
            if (onlyStores == null) return true
            return storeId != null && storeId in onlyStores
        }

        fun shouldMirror(pair: Boolean, index: Int, position: Vec3): Boolean {
            return if (pair) {
                (mirrorRight == null || mirrorRight) && index == 1
            } else {
                mirrorRight == true && position.x < 0.0
            }
        }

        fun effectiveLugOffset(mirror: Boolean): Vec3 {
            return if (mirror && lugOffset.x != 0.0) Vec3(-lugOffset.x, lugOffset.y, lugOffset.z) else lugOffset
        }

        fun effectiveLugFace(mirror: Boolean): Face {
            return if (mirror) lugFace.mirrored() else lugFace
        }

        fun effectiveRotationDeg(mirror: Boolean): Vec3? {
            return if (mirror) adapter.rotationDeg?.let(::mirrorRotation) else adapter.rotationDeg
        }

        fun effectiveLugRotationDeg(mirror: Boolean): Vec3? {
            return combineRotation(effectiveRotationDeg(mirror), if (mirror) lugRotationDeg?.let(::mirrorRotation) else lugRotationDeg)
        }
    }

    data class RackAdapter @JvmOverloads constructor(
        val model: ResourceLocation,
        val texture: ResourceLocation,
        val anchor: Vec3,
        val stations: List<Station>,
        val rotationDeg: Vec3? = null,
        val rightModel: SideModel? = null,
        val scale: Double = 1.0,
        val modelForward: String = "-Z",
        val extraFlares: Int = 0,
        val extraChaff: Int = 0
    ) {
        val mountYawDegrees: Float
            get() = AircraftStoreModelForward.mountYawDegrees(modelForward)

        fun modelAt(point: Vec3): ResourceLocation {
            return if (point.x < 0.0 && rightModel != null) rightModel.model else model
        }

        fun textureAt(point: Vec3): ResourceLocation {
            return if (point.x < 0.0 && rightModel != null) rightModel.texture else texture
        }
    }

    data class SideModel(
        val model: ResourceLocation,
        val texture: ResourceLocation
    )

    data class Station @JvmOverloads constructor(
        val point: Vec3,
        val face: Face = Face.BOTTOM,
        val copies: Set<Int>? = null,
        val stores: Set<String>? = null,
        val except: Set<String> = emptySet(),
        val rotationDeg: Vec3? = null
    ) {
        fun serves(copies: Int, store: String?): Boolean {
            return (this.copies == null || copies in this.copies) &&
                (this.stores == null || store in this.stores) &&
                store !in this.except
        }

        fun mirrored(): Station {
            return copy(
                point = Vec3(-point.x, point.y, point.z),
                face = face.mirrored(),
                rotationDeg = rotationDeg?.let { Vec3(it.x, -it.y, -it.z) }
            )
        }
    }
}
