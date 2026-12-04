package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.event.VehicleDataEvent
import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.data.vehicle.subdata.WeaponData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.AircraftArmamentSyncMessage
import com.atsuishio.superbwarfare.tools.FormatTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.world.VehicleLaserRangefinder
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.mojang.brigadier.context.CommandContext
import java.lang.ref.WeakReference
import java.util.Collections
import java.util.IdentityHashMap
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.Locale
import java.util.UUID
import java.util.WeakHashMap
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import java.util.function.BiConsumer
import java.util.function.Function
import net.minecraft.ChatFormatting
import net.minecraft.commands.CommandSourceStack
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.protocol.Packet
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.TickEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.event.server.ServerStoppedEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod
import net.minecraftforge.network.PacketDistributor
import software.bernie.geckolib.core.animation.AnimationState

@Mod.EventBusSubscriber(modid = "superbwarfare", bus = Mod.EventBusSubscriber.Bus.FORGE)
object AircraftArmamentManager {
    private val leases = ConcurrentHashMap<UUID, Lease>()
    private val pendingHolds = ConcurrentHashMap<UUID, PendingHold>()
    private val designationGeneration = ConcurrentHashMap<UUID, Long>()
    private val designations = ConcurrentHashMap<UUID, LaserDesignation>()
    private val externalDesignations = ConcurrentHashMap<UUID, LaserDesignation>()
    private val watchers = ConcurrentHashMap<UUID, MutableSet<UUID>>()
    private val sentSnapshots = ConcurrentHashMap<UUID, MutableMap<Int, String>>()
    private val clientStores = ConcurrentHashMap<Int, CompoundTag>()
    private val clientRevisions = ConcurrentHashMap<Int, Long>()
    private val groupCaches: MutableMap<VehicleEntity, GroupCache> = Collections.synchronizedMap(IdentityHashMap())
    private val selectionMemos: MutableMap<VehicleEntity, SelectionMemo> = Collections.synchronizedMap(WeakHashMap())
    private val podChannelMemos: MutableMap<VehicleEntity, PodChannelMemo> = Collections.synchronizedMap(WeakHashMap())
    private val visualReceipts: MutableMap<VehicleEntity, VisualReceipt> = Collections.synchronizedMap(WeakHashMap())
    private val diagnosticCounts = ConcurrentHashMap<String, Int>()
    private val diagnosticTick = ConcurrentHashMap<String, Long>()
    private val diagnosticLogs = ConcurrentHashMap<String, Boolean>()

    private fun nextGeneration(id: UUID): Long {
        val next = (designationGeneration[id] ?: 0L) + 1L
        designationGeneration[id] = next
        return next
    }

    private fun recordDiagnostic(
        vehicle: VehicleEntity,
        kind: String,
        tick: Long,
        staleEpoch: Boolean = false,
        wrongDimension: Boolean = false,
    ) {
        val key = "${vehicle.uuid}|$kind"
        val prevCount = diagnosticCounts[key] ?: 0
        val prevTick = diagnosticTick[key] ?: Long.MIN_VALUE
        val nextCount = if (tick - prevTick <= 1L) prevCount + 1 else 1
        diagnosticCounts[key] = nextCount
        diagnosticTick[key] = tick
        if (nextCount >= 4 && diagnosticLogs.putIfAbsent(key, true) == null) {
            AircraftManualCommand.recordAnomaly(
                kind,
                "vehicle=${vehicle.type.descriptionId} uuid=${vehicle.uuid} tick=$tick staleEpoch=$staleEpoch wrongDimension=$wrongDimension",
            )
        }
    }

    private fun equipmentRevision(vehicle: VehicleEntity): Long = equipment(vehicle).getLong("Revision")

    @JvmStatic
    fun hasExternalDesignation(vehicle: VehicleEntity): Boolean {
        val level = vehicle.level() as? ServerLevel ?: return false
        return activeExternalDesignation(vehicle, level) != null
    }

    private fun activeExternalDesignation(vehicle: VehicleEntity, level: ServerLevel): LaserDesignation? {
        val ext = externalDesignations[vehicle.uuid] ?: return null
        if (ext.dimension != level.dimension().location().toString() || level.gameTime > ext.expiresAt) {
            externalDesignations.remove(vehicle.uuid, ext)
            return null
        }
        return ext
    }

    @JvmStatic
    fun setExternalDesignation(vehicle: VehicleEntity, spot: Vec3?, sourceVehicle: VehicleEntity?) {
        val level = vehicle.level() as? ServerLevel ?: return
        if (spot == null) {
            externalDesignations.remove(vehicle.uuid)
            return
        }
        val source = sourceVehicle ?: vehicle
        val dir = spot.subtract(source.position())
        val normDir = if (dir.lengthSqr() > 1.0E-6) dir.normalize() else Vec3(0.0, 0.0, 1.0)
        externalDesignations[vehicle.uuid] = LaserDesignation(
            targetPoint = spot,
            sourceId = source.uuid,
            dimension = level.dimension().location().toString(),
            expiresAt = level.gameTime + 10L,
            range = spot.distanceTo(source.position()).coerceAtLeast(1.0),
            direction = normDir,
            podMode = false,
            equipmentRevision = equipmentRevision(vehicle),
            targetEntityId = null,
        )
    }

    private fun storeTag(vehicle: VehicleEntity): CompoundTag? {
        val server = vehicle.level().isClientSide
        return if (server) {
            clientStores[vehicle.id] ?: equipmentIfPresent(vehicle)
        } else {
            equipment(vehicle)
        }
    }

    internal fun equipmentIfPresent(vehicle: VehicleEntity): CompoundTag? {
        val data = vehicle.persistentData
        return if (data.contains("AircraftArmament", 10)) data.getCompound("AircraftArmament") else null
    }

    private fun equipment(vehicle: VehicleEntity): CompoundTag {
        val data = vehicle.persistentData
        if (!data.contains("AircraftArmament", 10)) {
            data.put("AircraftArmament", CompoundTag())
        }
        return data.getCompound("AircraftArmament")
    }

    private fun definition(vehicle: VehicleEntity): JsonObject? =
        AircraftArmamentRegistry.definition(vehicle.type)

    private fun mounts(definition: JsonObject): List<JsonObject> =
        AircraftArmamentRegistry.mounts(definition)

    private fun mountById(definition: JsonObject, mountId: String): JsonObject? =
        mounts(definition).firstOrNull { it.get("Id")?.asString == mountId }

    private fun storeById(storeId: String): JsonObject? =
        AircraftArmamentRegistry.store(storeId)

    internal fun hasStoredSelection(vehicle: VehicleEntity): Boolean {
        val root = storeTag(vehicle) ?: return false
        return root.contains("Mounts", 10) && !root.getCompound("Mounts").isEmpty
    }

    internal fun storedRackCounts(vehicle: VehicleEntity): Map<String, Int> {
        val root = storeTag(vehicle) ?: return emptyMap()
        if (!root.contains("Racks", 10)) return emptyMap()
        val racks = root.getCompound("Racks")
        if (racks.isEmpty) return emptyMap()
        val out = LinkedHashMap<String, Int>()
        for (key in racks.allKeys) {
            out[key] = racks.getInt(key).coerceAtLeast(1)
        }
        return out
    }

    private fun resolveRackCount(
        mount: JsonObject,
        store: JsonObject,
        storedCounts: Map<String, Int>,
        mountId: String,
    ): Int {
        val stored = storedCounts[mountId]
        return if (stored != null) {
            AircraftPylonRacks.clampCount(mount, store, stored)
        } else {
            AircraftPylonRacks.defaultCount(mount, store)
        }
    }

    internal fun rackCount(vehicle: VehicleEntity, mountId: String): Int {
        val def = definition(vehicle) ?: return 1
        val mount = mountById(def, mountId) ?: return 1
        val storeId = storedSelection(vehicle)[mountId] ?: return 1
        val store = storeById(storeId) ?: return 1
        return resolveRackCount(mount, store, storedRackCounts(vehicle), mountId)
    }

    internal fun mountCapacity(vehicle: VehicleEntity, mountId: String): Int {
        val def = definition(vehicle) ?: return 1
        val mount = mountById(def, mountId) ?: return 1
        val storeId = storedSelection(vehicle)[mountId] ?: return 1
        val store = storeById(storeId) ?: return 1
        return AircraftPylonRacks.capacity(mount, store, rackCount(vehicle, mountId), storeId)
    }

    internal fun selectedStoreCount(vehicle: VehicleEntity, storeId: String): Int {
        var total = 0
        for ((_, sid) in storedSelection(vehicle)) {
            if (sid == storeId) total++
        }
        return total
    }

    private fun selectedMountCount(
        selection: Map<String, String>,
        mount: JsonObject,
        storeId: String,
    ): Int {
        val id = mount.get("Id")?.asString
        var total = 0
        for ((_, sid) in selection) {
            if (sid == storeId) total++
        }
        if (id != null && selection.containsKey(id)) {
            total--
        }
        return total
    }

    private fun activeLaunchPosition(
        vehicle: VehicleEntity,
        mountObj: JsonObject,
        store: JsonObject,
        storeId: String,
        mountId: String,
        firedCount: Int,
        copies: Int,
    ): Vec3 {
        val cap = AircraftPylonRacks.capacity(mountObj, store, copies, storeId)
        var used = firedCount.coerceIn(0, (cap - 1).coerceAtLeast(0))
        while (used < cap - 1 && AircraftWreckBreakup.detachedAt(
                vehicle,
                AircraftPylonRacks.launchPosition(mountObj, store, copies, used, storeId),
            )
        ) {
            used++
        }
        return AircraftPylonRacks.launchPosition(mountObj, store, copies, used, storeId)
    }

    @JvmStatic
    fun activeStores(vehicle: VehicleEntity): Map<String, JsonObject> {
        val def = definition(vehicle) ?: return emptyMap()
        val stored = storedSelection(vehicle)
        if (stored.isEmpty()) return emptyMap()
        val out = LinkedHashMap<String, JsonObject>()
        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val storeId = stored[mountId] ?: continue
            val store = storeById(storeId) ?: continue
            out[mountId] = store
        }
        return out
    }

    @JvmStatic
    fun fittedStoreEntries(vehicle: VehicleEntity): List<FittedStoreEntry> {
        val def = definition(vehicle) ?: return emptyList()
        val stored = storedSelection(vehicle)
        if (stored.isEmpty()) return emptyList()
        val root = storeTag(vehicle) ?: return emptyList()
        val fired = root.getCompound("Fired")
        val rackCounts = storedRackCounts(vehicle)
        val out = ArrayList<FittedStoreEntry>()
        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val storeId = stored[mountId] ?: continue
            val store = storeById(storeId) ?: continue
            val copies = resolveRackCount(mount, store, rackCounts, mountId)
            val total = AircraftPylonRacks.capacity(mount, store, copies, storeId)
            val remaining = (total - fired.getInt(mountId)).coerceIn(0, total)
            if (remaining > 0) {
                out.add(FittedStoreEntry(mountId, mount, storeId, store, copies, total, remaining))
            }
        }
        return out
    }

    @JvmStatic
    fun activeStoresOfKind(vehicle: VehicleEntity, vararg kinds: String): List<Pair<String, JsonObject>> {
        val kindSet = kinds.map { it.lowercase(Locale.ROOT) }.toSet()
        val out = ArrayList<Pair<String, JsonObject>>()
        for ((mountId, store) in activeStores(vehicle)) {
            val kind = store.get("Kind")?.asString?.lowercase(Locale.ROOT)
            if (kind != null && kind in kindSet) {
                out.add(mountId to store)
            }
        }
        return out
    }

    @JvmStatic
    fun externalFuelTankBonus(vehicle: VehicleEntity): Int {
        val def = definition(vehicle) ?: return 0
        val stored = storedSelection(vehicle)
        if (stored.isEmpty()) return 0
        val root = storeTag(vehicle) ?: return 0
        val fired = root.getCompound("Fired")
        val rackCounts = storedRackCounts(vehicle)
        var total = 0
        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val storeId = stored[mountId] ?: continue
            val store = storeById(storeId) ?: continue
            if (!AircraftExternalFuelTanks.isFuelTank(store)) continue
            val copies = resolveRackCount(mount, store, rackCounts, mountId)
            val cap = AircraftPylonRacks.capacity(mount, store, copies, storeId)
            val remaining = (cap - fired.getInt(mountId)).coerceIn(0, cap)
            if (remaining > 0) {
                total += AircraftExternalFuelTanks.fuelAmount(store) * remaining
            }
        }
        return total
    }

    @JvmStatic
    fun fittedDragIndex(vehicle: VehicleEntity): Double {
        var total = 0.0
        for (entry in fittedStoreEntries(vehicle)) {
            val drag = AircraftLoadoutRules.storeDragIndex(entry.store)
            val rackDrag = AircraftPylonRacks.rackDragIndex(entry.mount, entry.store, entry.rackCopies, entry.storeId)
            val baseTotal = entry.totalCapacity.coerceAtLeast(1)
            total += drag * (entry.remainingCount.toDouble() / baseTotal.toDouble()) * entry.rackCopies + rackDrag
        }
        return total
    }

    @JvmStatic
    fun fittedMassKg(vehicle: VehicleEntity): Double {
        var total = 0.0
        for (entry in fittedStoreEntries(vehicle)) {
            val mass = AircraftLoadoutRules.storeMassKg(entry.store)
            val rackMass = AircraftPylonRacks.rackMassKg(entry.mount, entry.store, entry.rackCopies, entry.storeId)
            val baseTotal = entry.totalCapacity.coerceAtLeast(1)
            total += mass * (entry.remainingCount.toDouble() / baseTotal.toDouble()) * entry.rackCopies + rackMass
        }
        return total
    }

    @JvmStatic
    fun isArmed(vehicle: VehicleEntity): Boolean {
        val entries = fittedStoreEntries(vehicle)
        for (entry in entries) {
            if (!AircraftExternalFuelTanks.isFuelTank(entry.store)) return true
        }
        return false
    }

    private fun storeSelection(vehicle: VehicleEntity, mountId: String, storeId: String?, copies: Int = 1) {
        val root = equipment(vehicle)
        val mounts = root.getCompound("Mounts")
        val racks = root.getCompound("Racks")
        if (storeId == null || storeId.isBlank()) {
            mounts.remove(mountId)
            racks.remove(mountId)
        } else {
            mounts.putString(mountId, storeId)
            if (copies > 1) {
                racks.putInt(mountId, copies)
            } else {
                racks.remove(mountId)
            }
        }
        root.put("Mounts", mounts)
        root.put("Racks", racks)
        val fired = root.getCompound("Fired")
        fired.remove(mountId)
        root.put("Fired", fired)
        val times = root.getCompound("LastFire")
        times.remove(mountId)
        root.put("LastFire", times)
        root.putLong("Revision", root.getLong("Revision") + 1L)
    }

    private fun storedSelection(vehicle: VehicleEntity): Map<String, String> {
        val root = storeTag(vehicle) ?: return emptyMap()
        if (!root.contains("Mounts", 10)) return emptyMap()
        val mounts = root.getCompound("Mounts")
        if (mounts.isEmpty) return emptyMap()
        val out = LinkedHashMap<String, String>()
        for (key in mounts.allKeys) {
            val v = mounts.getString(key)
            if (v.isNotBlank()) out[key] = v
        }
        return out
    }

    private fun storedPresetId(vehicle: VehicleEntity): String? {
        val root = storeTag(vehicle) ?: return null
        val id = root.getString("PresetId")
        return id.ifBlank { null }
    }

    private fun setStoredPresetId(vehicle: VehicleEntity, presetId: String?) {
        val root = equipment(vehicle)
        if (presetId.isNullOrBlank()) {
            root.remove("PresetId")
        } else {
            root.putString("PresetId", presetId)
        }
        root.putLong("Revision", root.getLong("Revision") + 1L)
    }

    private fun clearStoredEquipment(vehicle: VehicleEntity) {
        val root = equipment(vehicle)
        root.remove("Mounts")
        root.remove("Racks")
        root.remove("Fired")
        root.remove("LastFire")
        root.remove("PresetId")
        root.putLong("Revision", root.getLong("Revision") + 1L)
    }

    private fun storeRevision(vehicle: VehicleEntity): Long {
        if (vehicle.level().isClientSide) {
            val rev = clientRevisions[vehicle.id]
            if (rev != null) return rev
        }
        return storeTag(vehicle)?.getLong("Revision") ?: 0L
    }

    @JvmStatic
    fun weaponSelectionRevision(vehicle: VehicleEntity): Int = storeRevision(vehicle).toInt()

    @JvmStatic
    fun selectableWeapon(vehicle: VehicleEntity, weaponName: String?): Boolean {
        if (weaponName.isNullOrBlank()) return false
        if (storeWeapon(vehicle, weaponName)) return true
        return false
    }

    @JvmStatic
    fun storeWeapon(vehicle: VehicleEntity, weaponName: String?): Boolean {
        if (weaponName.isNullOrBlank()) return false
        return storeForWeapon(vehicle, weaponName) != null
    }

    @JvmStatic
    fun guidedStoreWeapon(vehicle: VehicleEntity, weaponName: String?): Boolean {
        val store = storeForWeapon(vehicle, weaponName) ?: return false
        val kind = store.get("Kind")?.asString?.lowercase(Locale.ROOT) ?: return false
        return kind == "missile" || kind == "guided_bomb" || kind == "cruise_missile" || kind == "anti_radiation_missile"
    }

    @JvmStatic
    fun crewSharedStoreWeapon(vehicle: VehicleEntity, weaponName: String?): Boolean {
        val store = storeForWeapon(vehicle, weaponName) ?: return false
        return store.get("CrewShared")?.asBoolean == true
    }

    @JvmStatic
    fun storeForWeapon(vehicle: VehicleEntity, weaponName: String?): JsonObject? {
        if (weaponName.isNullOrBlank()) return null
        val def = definition(vehicle) ?: return null
        val group = fittedGroups(vehicle).firstOrNull { it.groupId == weaponName }
        if (group != null) return group.store
        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val storeId = storedSelection(vehicle)[mountId] ?: continue
            val store = storeById(storeId) ?: continue
            if (groupIdFor(vehicle, def, mount, storeId, store) == weaponName) {
                return store
            }
        }
        return null
    }

    @JvmStatic
    fun groupMembers(vehicle: VehicleEntity, groupId: String?): List<Pair<String, JsonObject>> {
        if (groupId.isNullOrBlank()) return emptyList()
        val def = definition(vehicle) ?: return emptyList()
        val stored = storedSelection(vehicle)
        if (stored.isEmpty()) return emptyList()
        val out = ArrayList<Pair<String, JsonObject>>()
        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val storeId = stored[mountId] ?: continue
            val store = storeById(storeId) ?: continue
            if (groupIdFor(vehicle, def, mount, storeId, store) == groupId) {
                out.add(mountId to store)
            }
        }
        return out
    }

    private fun groupIdFor(
        vehicle: VehicleEntity,
        definition: JsonObject,
        mount: JsonObject,
        storeId: String,
        store: JsonObject,
    ): String {
        val explicit = store.get("GroupId")?.asString
        if (!explicit.isNullOrBlank()) return explicit
        return "store:$storeId"
    }

    private fun fittedGroups(vehicle: VehicleEntity): List<FittedGroup> {
        val def = definition(vehicle) ?: return emptyList()
        val rev = storeRevision(vehicle)
        val cached = groupCaches[vehicle]
        if (cached != null && cached.revision == rev) {
            return cached.groups
        }
        val stored = storedSelection(vehicle)
        if (stored.isEmpty()) {
            groupCaches[vehicle] = GroupCache(rev, emptyList())
            return emptyList()
        }
        val root = storeTag(vehicle)
        val fired = root?.getCompound("Fired")
        val rackCounts = storedRackCounts(vehicle)
        val grouped = LinkedHashMap<String, MutableList<FittedStoreEntry>>()
        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val storeId = stored[mountId] ?: continue
            val store = storeById(storeId) ?: continue
            val copies = resolveRackCount(mount, store, rackCounts, mountId)
            val total = AircraftPylonRacks.capacity(mount, store, copies, storeId)
            val remaining = (total - (fired?.getInt(mountId) ?: 0)).coerceIn(0, total)
            val gid = groupIdFor(vehicle, def, mount, storeId, store)
            grouped.getOrPut(gid) { ArrayList() }.add(
                FittedStoreEntry(mountId, mount, storeId, store, copies, total, remaining),
            )
        }
        val groups = ArrayList<FittedGroup>(grouped.size)
        for ((gid, entries) in grouped) {
            val rep = entries.first()
            val totalRemaining = entries.sumOf { it.remainingCount }
            val totalCapacity = entries.sumOf { it.totalCapacity }
            groups.add(
                FittedGroup(
                    groupId = gid,
                    storeId = rep.storeId,
                    store = rep.store,
                    entries = entries,
                    remainingCount = totalRemaining,
                    totalCapacity = totalCapacity,
                ),
            )
        }
        groupCaches[vehicle] = GroupCache(rev, groups)
        return groups
    }

    @JvmStatic
    fun gunPodChannels(vehicle: VehicleEntity): List<GunPodChannel> {
        val rev = storeRevision(vehicle)
        val memo = podChannelMemos[vehicle]
        if (memo != null && memo.revision == rev) {
            return memo.channels
        }
        val def = definition(vehicle) ?: return emptyList()
        val stored = storedSelection(vehicle)
        if (stored.isEmpty()) {
            podChannelMemos[vehicle] = PodChannelMemo(rev, emptyList())
            return emptyList()
        }
        val rackCounts = storedRackCounts(vehicle)
        val out = ArrayList<GunPodChannel>()
        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val storeId = stored[mountId] ?: continue
            val store = storeById(storeId) ?: continue
            if (store.get("Kind")?.asString?.lowercase(Locale.ROOT) != "gun_pod") continue
            val copies = resolveRackCount(mount, store, rackCounts, mountId)
            val gid = groupIdFor(vehicle, def, mount, storeId, store)
            out.add(GunPodChannel(gid, mountId, mount, storeId, store, copies))
        }
        podChannelMemos[vehicle] = PodChannelMemo(rev, out)
        return out
    }

    @JvmStatic
    fun weaponPresentation(vehicle: VehicleEntity, weaponName: String?): AircraftWeaponPresentation? {
        if (weaponName.isNullOrBlank()) return null
        val group = fittedGroups(vehicle).firstOrNull { it.groupId == weaponName } ?: return null
        val store = group.store
        val kind = store.get("Kind")?.asString?.lowercase(Locale.ROOT) ?: "store"
        val displayName = store.get("Name")?.asString ?: group.storeId
        val icon = store.get("Icon")?.asString ?: ""
        val guidance = AircraftGuidanceLabels.labelFor(store)
        return AircraftWeaponPresentation(
            groupId = group.groupId,
            storeId = group.storeId,
            kind = kind,
            displayName = displayName,
            iconPath = icon,
            guidanceLabel = guidance,
            remaining = group.remainingCount,
            capacity = group.totalCapacity,
        )
    }

    @JvmStatic
    fun tryFireStore(vehicle: VehicleEntity, shooter: LivingEntity, weaponName: String?): ShotResult {
        if (weaponName.isNullOrBlank()) return ShotResult.PASS
        val player = shooter as? ServerPlayer ?: return ShotResult.PASS
        val group = fittedGroups(vehicle).firstOrNull { it.groupId == weaponName } ?: return ShotResult.PASS
        val result = runCatching {
            fire(player, vehicle, group.storeId, weaponName)
        }
        return if (result.isSuccess) ShotResult.FIRED else ShotResult.BLOCKED
    }

    @JvmStatic
    fun sightActive(vehicle: VehicleEntity, seatIndex: Int): Boolean {
        val player = vehicle.getNthEntity(seatIndex) as? Player ?: return false
        return AircraftHelmetSight.isActive(vehicle, player)
    }

    @JvmStatic
    fun designationPoint(vehicle: VehicleEntity): Vec3? {
        val level = vehicle.level() as? ServerLevel ?: return null
        val own = designations[vehicle.uuid]
        if (own != null && own.dimension == level.dimension().location().toString() && level.gameTime <= own.expiresAt) {
            return own.targetPoint
        }
        return activeExternalDesignation(vehicle, level)?.targetPoint
    }

    @JvmStatic
    fun designationRange(vehicle: VehicleEntity): Double? {
        val level = vehicle.level() as? ServerLevel ?: return null
        val own = designations[vehicle.uuid]
        if (own != null && own.dimension == level.dimension().location().toString() && level.gameTime <= own.expiresAt) {
            return own.range
        }
        return activeExternalDesignation(vehicle, level)?.range
    }

    @JvmStatic
    fun designationTargetEntityId(vehicle: VehicleEntity): Int? {
        val level = vehicle.level() as? ServerLevel ?: return null
        val own = designations[vehicle.uuid]
        if (own != null && own.dimension == level.dimension().location().toString() && level.gameTime <= own.expiresAt) {
            return own.targetEntityId
        }
        return activeExternalDesignation(vehicle, level)?.targetEntityId
    }

    private fun helmetLine(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        selectedGroup: String,
        store: JsonObject,
    ): Pair<Vec3, Vec3>? {
        val line = AircraftHelmetSight.sightLine(vehicle, player, selectedGroup, store) ?: return null
        return line.first to line.second
    }

    private fun helmetLaunchForward(vehicle: VehicleEntity, selectedGroup: String, store: JsonObject): Vec3? {
        val player = vehicle.firstPassenger as? ServerPlayer ?: return null
        return helmetLine(vehicle, player, selectedGroup, store)?.second
    }

    @JvmStatic
    fun equipDefaultPreset(vehicle: VehicleEntity, presetId: String?): Int {
        val def = definition(vehicle) ?: return 0
        val preset = if (presetId.isNullOrBlank()) {
            AircraftDefaultPresets.defaultPreset(def)
        } else {
            AircraftDefaultPresets.presetById(def, presetId)
        } ?: return 0
        val entries = AircraftDefaultPresets.entries(preset)
        clearStoredEquipment(vehicle)
        var count = 0
        for ((mountId, pair) in entries) {
            val (storeId, copies) = pair
            val mount = mountById(def, mountId) ?: continue
            val store = storeById(storeId) ?: continue
            if (!AircraftLoadoutRules.compatible(def, mount, storeId, store)) continue
            val clamped = AircraftPylonRacks.clampCount(mount, store, copies)
            storeSelection(vehicle, mountId, storeId, clamped)
            count++
        }
        setStoredPresetId(vehicle, preset.get("Id")?.asString)
        syncToWatchers(vehicle)
        return count
    }

    @JvmStatic
    fun syncToPlayer(vehicle: VehicleEntity, player: ServerPlayer) {
        val root = equipment(vehicle).copy()
        val rev = root.getLong("Revision")
        val encoded = root.toString()
        val sent = sentSnapshots.getOrPut(player.uuid) { LinkedHashMap() }
        if (sent[vehicle.id] == encoded) return
        sent[vehicle.id] = encoded
        while (sent.size > 256) {
            sent.remove(sent.keys.first())
        }
        val msg = AircraftArmamentSyncMessage(vehicle.id, root, rev)
        com.atsuishio.superbwarfare.Mod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with { player }, msg)
    }

    @JvmStatic
    fun syncToWatchers(vehicle: VehicleEntity) {
        val level = vehicle.level() as? ServerLevel ?: return
        val ids = watchers[vehicle.uuid] ?: return
        for (uid in ids.toList()) {
            val player = level.server.playerList.getPlayer(uid)
            if (player != null) {
                syncToPlayer(vehicle, player)
            }
        }
    }

    @JvmStatic
    fun handleClientSync(vehicleId: Int, data: CompoundTag, revision: Long) {
        val prevRev = clientRevisions[vehicleId]
        if (prevRev != null && revision < prevRev) return
        clientStores[vehicleId] = data
        clientRevisions[vehicleId] = revision
    }

    private fun targetAircraft(player: ServerPlayer, range: Double = 24.0): VehicleEntity? {
        val current = player.vehicle as? VehicleEntity
        if (current != null && definition(current) != null) return current
        val eye = player.eyePosition
        val look = player.lookAngle
        val end = eye.add(look.scale(range))
        val box = player.boundingBox.expandTowards(look.scale(range)).inflate(2.0)
        val candidates = player.level().getEntities(player, box) { it is VehicleEntity && definition(it) != null }
        var best: VehicleEntity? = null
        var bestDist = Double.MAX_VALUE
        for (entity in candidates) {
            val vehicle = entity as? VehicleEntity ?: continue
            val hit = vehicle.boundingBox.inflate(0.8).clip(eye, end).orElse(null) ?: continue
            val d = eye.distanceToSqr(hit)
            if (d < bestDist) {
                bestDist = d
                best = vehicle
            }
        }
        return best
    }

    private fun requireTarget(player: ServerPlayer): VehicleEntity {
        val vehicle = targetAircraft(player)
        require(vehicle != null) { "Look at or sit in an aircraft with armament support." }
        return vehicle
    }

    private fun requirePodOrWeaponAccess(player: ServerPlayer, vehicle: VehicleEntity) {
        require(player.vehicle == vehicle || player.distanceToSqr(vehicle) <= 256.0) {
            "Move closer to or board the aircraft first."
        }
    }

    private fun requireMaintenanceAccess(player: ServerPlayer, vehicle: VehicleEntity) {
        require(player.distanceToSqr(vehicle) <= 256.0) {
            "Move within 16 blocks of the aircraft."
        }
        require(vehicle.onGround() || player.isCreative) {
            "Land the aircraft to modify its external stores."
        }
    }

    private fun sendText(player: ServerPlayer, text: String, formatting: ChatFormatting = ChatFormatting.GRAY) {
        player.sendSystemMessage(Component.literal(text).withStyle(formatting))
    }

    private fun clickableButton(label: String, command: String, color: ChatFormatting): MutableComponent =
        Component.literal(label).withStyle(
            Style.EMPTY
                .withColor(color)
                .withClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, command)),
        )

    @JvmStatic
    fun menuRequest(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        val def = definition(vehicle) ?: throw IllegalArgumentException("This aircraft has no armament definition.")
        val stored = storedSelection(vehicle)
        val rackCounts = storedRackCounts(vehicle)
        sendText(player, "=== ${vehicle.displayName.string} Armament ===", ChatFormatting.GOLD)
        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val mountName = mount.get("Name")?.asString ?: mountId
            val storeId = stored[mountId]
            val store = storeId?.let { storeById(it) }
            val line = Component.literal(" [$mountName] ").withStyle(ChatFormatting.YELLOW)
            if (store != null && storeId != null) {
                val copies = resolveRackCount(mount, store, rackCounts, mountId)
                val storeName = store.get("Name")?.asString ?: storeId
                line.append(Component.literal("$storeName x$copies ").withStyle(ChatFormatting.WHITE))
                line.append(clickableButton("[Change] ", "/sbw_aircraft select $mountId", ChatFormatting.AQUA))
                line.append(clickableButton("[Clear]", "/sbw_aircraft clear $mountId", ChatFormatting.RED))
            } else {
                line.append(Component.literal("Empty ").withStyle(ChatFormatting.DARK_GRAY))
                line.append(clickableButton("[Fit Store]", "/sbw_aircraft select $mountId", ChatFormatting.GREEN))
            }
            player.sendSystemMessage(line)
        }
        val footer = Component.literal(" ")
            .append(clickableButton("[Presets] ", "/sbw_aircraft presets", ChatFormatting.AQUA))
            .append(clickableButton("[Reload All] ", "/sbw_aircraft reload", ChatFormatting.GREEN))
            .append(clickableButton("[Clear All]", "/sbw_aircraft clear_all", ChatFormatting.RED))
        player.sendSystemMessage(footer)
        return 1
    }

    @JvmStatic
    fun selectRequest(ctx: CommandContext<CommandSourceStack>, mountId: String): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        val def = definition(vehicle) ?: throw IllegalArgumentException("This aircraft has no armament definition.")
        val mount = mountById(def, mountId) ?: throw IllegalArgumentException("Unknown hardpoint: $mountId")
        val mountName = mount.get("Name")?.asString ?: mountId
        sendText(player, "--- Stores for $mountName ---", ChatFormatting.GOLD)
        for ((storeId, store) in AircraftArmamentRegistry.allStores()) {
            if (!AircraftLoadoutRules.compatible(def, mount, storeId, store)) continue
            val storeName = store.get("Name")?.asString ?: storeId
            val cost = AircraftLoadoutCost.formatCost(store)
            val line = Component.literal(" ")
                .append(clickableButton("[$storeName]", "/sbw_aircraft fit $mountId $storeId 1", ChatFormatting.GREEN))
                .append(Component.literal(" ($cost)").withStyle(ChatFormatting.GRAY))
            player.sendSystemMessage(line)
        }
        return 1
    }

    @JvmStatic
    fun fitRequest(ctx: CommandContext<CommandSourceStack>, mountId: String, storeId: String, copies: Int): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        requireMaintenanceAccess(player, vehicle)
        val def = definition(vehicle) ?: throw IllegalArgumentException("This aircraft has no armament definition.")
        val mount = mountById(def, mountId) ?: throw IllegalArgumentException("Unknown hardpoint: $mountId")
        val store = storeById(storeId) ?: throw IllegalArgumentException("Unknown store: $storeId")
        require(AircraftLoadoutRules.compatible(def, mount, storeId, store)) {
            "Store $storeId is not compatible with hardpoint $mountId."
        }
        val clamped = AircraftPylonRacks.clampCount(mount, store, copies)
        val current = storedSelection(vehicle)
        val limit = AircraftLoadoutRules.storeLimit(def, storeId, store)
        if (limit > 0 && selectedMountCount(current, mount, storeId) >= limit) {
            throw IllegalArgumentException("Maximum count ($limit) reached for $storeId on this aircraft.")
        }
        if (!player.isCreative) {
            AircraftLoadoutCost.consumeForStore(player, store, clamped)
        }
        storeSelection(vehicle, mountId, storeId, clamped)
        setStoredPresetId(vehicle, null)
        syncToWatchers(vehicle)
        val storeName = store.get("Name")?.asString ?: storeId
        sendText(player, "Fitted $storeName x$clamped on $mountId.", ChatFormatting.GREEN)
        return 1
    }

    @JvmStatic
    fun clearRequest(ctx: CommandContext<CommandSourceStack>, mountId: String): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        requireMaintenanceAccess(player, vehicle)
        storeSelection(vehicle, mountId, null, 1)
        setStoredPresetId(vehicle, null)
        syncToWatchers(vehicle)
        sendText(player, "Cleared hardpoint $mountId.", ChatFormatting.YELLOW)
        return 1
    }

    @JvmStatic
    fun clearAllRequest(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        requireMaintenanceAccess(player, vehicle)
        clearStoredEquipment(vehicle)
        syncToWatchers(vehicle)
        sendText(player, "Cleared all external stores.", ChatFormatting.YELLOW)
        return 1
    }

    @JvmStatic
    fun reloadRequest(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        requireMaintenanceAccess(player, vehicle)
        val root = equipment(vehicle)
        root.remove("Fired")
        root.remove("LastFire")
        root.putLong("Revision", root.getLong("Revision") + 1L)
        syncToWatchers(vehicle)
        sendText(player, "Rearmed all fitted stores.", ChatFormatting.GREEN)
        return 1
    }

    @JvmStatic
    fun presetsRequest(ctx: CommandContext<CommandSourceStack>): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        val def = definition(vehicle) ?: throw IllegalArgumentException("This aircraft has no armament definition.")
        val presets = AircraftDefaultPresets.presets(def)
        sendText(player, "--- Loadout Presets ---", ChatFormatting.GOLD)
        for (preset in presets) {
            val id = preset.get("Id")?.asString ?: continue
            val name = preset.get("Name")?.asString ?: id
            val line = Component.literal(" ")
                .append(clickableButton("[$name]", "/sbw_aircraft preset $id", ChatFormatting.AQUA))
            player.sendSystemMessage(line)
        }
        val saved = AircraftLoadoutLoad.savedNames(player)
        for (name in saved) {
            val line = Component.literal(" ")
                .append(clickableButton("[Saved: $name]", "/sbw_aircraft load $name", ChatFormatting.GREEN))
            player.sendSystemMessage(line)
        }
        return 1
    }

    @JvmStatic
    fun presetRequest(ctx: CommandContext<CommandSourceStack>, presetId: String): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        requireMaintenanceAccess(player, vehicle)
        val equipped = equipDefaultPreset(vehicle, presetId)
        require(equipped > 0) { "Unknown or empty preset: $presetId" }
        sendText(player, "Equipped preset $presetId ($equipped stations).", ChatFormatting.GREEN)
        return equipped
    }

    @JvmStatic
    fun saveLoadoutRequest(ctx: CommandContext<CommandSourceStack>, name: String): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        val def = definition(vehicle) ?: throw IllegalArgumentException("This aircraft has no armament definition.")
        val defId = def.get("Id")?.asString ?: vehicle.type.descriptionId
        val root = equipment(vehicle)
        val mounts = root.getCompound("Mounts")
        val racks = root.getCompound("Racks")
        val entries = LinkedHashMap<String, Pair<String, Int>>()
        for (k in mounts.allKeys) {
            val sid = mounts.getString(k)
            if (sid.isNotBlank()) {
                entries[k] = sid to racks.getInt(k).coerceAtLeast(1)
            }
        }
        AircraftLoadoutLoad.save(player, defId, name, entries)
        sendText(player, "Saved loadout '$name' (${entries.size} stations).", ChatFormatting.GREEN)
        return 1
    }

    @JvmStatic
    fun loadLoadoutRequest(ctx: CommandContext<CommandSourceStack>, name: String): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        requireMaintenanceAccess(player, vehicle)
        val def = definition(vehicle) ?: throw IllegalArgumentException("This aircraft has no armament definition.")
        val defId = def.get("Id")?.asString ?: vehicle.type.descriptionId
        val loaded = AircraftLoadoutLoad.load(player, defId, name)
            ?: throw IllegalArgumentException("No saved loadout named '$name' for this aircraft.")
        clearStoredEquipment(vehicle)
        var count = 0
        for ((mountId, pair) in loaded) {
            val (storeId, copies) = pair
            val mount = mountById(def, mountId) ?: continue
            val store = storeById(storeId) ?: continue
            if (!AircraftLoadoutRules.compatible(def, mount, storeId, store)) continue
            storeSelection(vehicle, mountId, storeId, AircraftPylonRacks.clampCount(mount, store, copies))
            count++
        }
        syncToWatchers(vehicle)
        sendText(player, "Loaded '$name' ($count stations).", ChatFormatting.GREEN)
        return count
    }

    @JvmStatic
    fun fireRequest(ctx: CommandContext<CommandSourceStack>, storeId: String): Int {
        val player = ctx.source.playerOrException
        val vehicle = requireTarget(player)
        requirePodOrWeaponAccess(player, vehicle)
        fire(player, vehicle, storeId, null)
        return 1
    }

    @JvmStatic
    fun fire(player: ServerPlayer, vehicle: VehicleEntity, storeId: String, groupOverride: String?) {
        val def = definition(vehicle) ?: throw IllegalArgumentException("This aircraft has no armament definition.")
        val store = storeById(storeId) ?: throw IllegalArgumentException("Unknown store: $storeId")
        val kind = store.get("Kind")?.asString?.lowercase(Locale.ROOT) ?: "store"
        val guidedMissile = kind == "missile" || kind == "anti_radiation_missile"
        val bomb = kind == "bomb" || kind == "guided_bomb" || kind == "cluster_bomb" || kind == "penetrator_bomb"
        val cruise = kind == "cruise_missile"
        val laser = kind == "laser_pod" || kind == "rocket_pod"
        if (!guidedMissile && !bomb && !cruise && !laser) {
            throw IllegalArgumentException("This store has no firing implementation yet.")
        }

        val matchingMounts = ArrayList<Pair<String, JsonObject>>()
        val stored = storedSelection(vehicle)
        val state = equipment(vehicle)
        val firedTag = state.getCompound("Fired")
        val rackCounts = storedRackCounts(vehicle)

        for (mount in mounts(def)) {
            val mountId = mount.get("Id")?.asString ?: continue
            val fittedId = stored[mountId] ?: continue
            if (fittedId != storeId) continue
            val gid = groupIdFor(vehicle, def, mount, fittedId, store)
            if (groupOverride != null && gid != groupOverride) continue
            val copies = resolveRackCount(mount, store, rackCounts, mountId)
            val cap = AircraftPylonRacks.capacity(mount, store, copies, fittedId)
            if (firedTag.getInt(mountId) < cap) {
                matchingMounts.add(mountId to mount)
            }
        }
        require(matchingMounts.isNotEmpty()) { "Hardpoint is empty; refit on the ground." }

        val (mountId, pair) = matchingMounts.first()
        val selectedGroup = groupOverride ?: groupIdFor(vehicle, def, pair, storeId, store)
        val equipped = fittedGroups(vehicle).map { it.groupId }.toSet()
        require(selectedGroup in equipped) { "Select this store in a weapon slot first." }

        if (guidedMissile) {
            val lock = AircraftMissileLauncher.update(
                vehicle,
                player,
                selectedGroup,
                store,
                helmetLine(vehicle, player, selectedGroup, store),
            )
            require(lock >= 0) { "Compatible Fire From Above missile support is unavailable." }
            require(lock == 2) { "Hold the target in the seeker cone until locked." }
        }

        val launchForward = if (guidedMissile) helmetLaunchForward(vehicle, selectedGroup, store) else null
        val cap = mountCapacity(vehicle, mountId)
        val copies = rackCount(vehicle, mountId)
        var used = firedTag.getInt(mountId)
        while (used >= 0 && used < cap && AircraftWreckBreakup.detachedAt(
                vehicle,
                AircraftPylonRacks.launchPosition(pair, store, copies, used, storeId),
            )
        ) {
            used++
        }
        require(used in 0 until cap) { "Hardpoint is empty; refit on the ground." }

        val times = state.getCompound("LastFire")
        val now = player.serverLevel().gameTime
        require(!times.contains(mountId) || now - times.getLong(mountId) >= 2L) { "Launcher is cycling." }

        val posIndex = used % AircraftArmamentRegistry.mountPositions(pair).size.coerceAtLeast(1)
        val neutralMount = AircraftPylonRacks.launchPosition(pair, store, copies, used, storeId)
        val mount = if (vehicle.hasVariableWingSweep()) {
            AircraftMountSweep.positionAtFraction(pair, posIndex, neutralMount, vehicle.synchedWingSweep)
        } else {
            AircraftMountSweep.position(pair, posIndex, neutralMount, vehicle.deltaMovement.length())
        }
        require(!AircraftWreckBreakup.detachedAt(vehicle, mount)) {
            "This weapon station was detached with the wing."
        }

        val offset = AircraftPylonRacks.launchOffset(pair, store, copies, used, storeId)
        val launched = AircraftSensorTelemetry.launch(vehicle, player, selectedGroup, store) {
            when {
                guidedMissile -> AircraftMissileLauncher.launch(vehicle, player, selectedGroup, mount, store, offset, launchForward)
                bomb -> AircraftBombLauncher.launch(vehicle, player, mount, store, selectedGroup, offset)
                cruise -> AircraftCruiseLauncher.launch(vehicle, player, mount, store, offset)
                else -> AircraftLaserLauncher.launch(vehicle, player, mount, store, selectedGroup, offset)
            }
        }
        require(launched) { "Munition release failed or launch conditions changed." }

        firedTag.putInt(mountId, used + 1)
        state.put("Fired", firedTag)
        times.putLong(mountId, now)
        state.put("LastFire", times)
        state.putLong("Revision", state.getLong("Revision") + 1L)
        syncToWatchers(vehicle)
    }

    @JvmStatic
    fun designateAsync(
        vehicle: VehicleEntity,
        player: ServerPlayer,
        podMode: Boolean,
        stabilizeOnly: Boolean = false,
        range: Double = 2048.0,
    ) {
        val level = player.serverLevel()
        val lease = leases.computeIfAbsent(vehicle.uuid) { Lease(WeakReference(vehicle)) }
        if (stabilizeOnly && lease.stabilizing) return
        if (!stabilizeOnly && lease.designating) return
        if (stabilizeOnly) lease.stabilizing = true else lease.designating = true

        val generation = nextGeneration(vehicle.uuid)
        val rev = equipmentRevision(vehicle)
        val origin = player.eyePosition
        val direction = player.lookAngle
        val hold = pendingHolds[vehicle.uuid] ?: PendingHold(origin, direction, level.gameTime)
        val stabilizeRequest = level.gameTime
        val future: CompletableFuture<Double?> = CompletableFuture.supplyAsync {
            val hit = VehicleLaserRangefinder.trace(level, origin, direction, range)
            hit?.distance
        }
        future.whenComplete { distance, error ->
            level.server.execute {
                if (stabilizeOnly) lease.stabilizing = false else lease.designating = false
                if (error != null || distance == null) return@execute
                if ((designationGeneration[vehicle.uuid] ?: 0L) != generation) {
                    recordDiagnostic(vehicle, "stale_designation", level.gameTime, staleEpoch = true)
                    return@execute
                }
                if (vehicle.level() !== level) {
                    recordDiagnostic(vehicle, "dimension_mismatch", level.gameTime, wrongDimension = true)
                    return@execute
                }
                if (equipmentRevision(vehicle) != rev) return@execute
                val clamped = distance.coerceIn(1.0, range)
                val targetPoint = origin.add(direction.scale(clamped))
                designations[vehicle.uuid] = LaserDesignation(
                    targetPoint = targetPoint,
                    sourceId = player.uuid,
                    dimension = level.dimension().location().toString(),
                    expiresAt = level.gameTime + 20L,
                    range = clamped,
                    direction = direction,
                    podMode = podMode,
                    equipmentRevision = rev,
                    targetEntityId = null,
                )
                pendingHolds[vehicle.uuid] = hold.copy(lastUpdateTick = stabilizeRequest)
            }
        }
    }

    @SubscribeEvent
    @JvmStatic
    fun tick(event: TickEvent.ServerTickEvent) {
        if (event.phase != TickEvent.Phase.END) return
        val server = event.server ?: return
        val it = leases.entries.iterator()
        while (it.hasNext()) {
            val (uid, lease) = it.next()
            val vehicle = lease.vehicleRef.get()
            if (vehicle == null || !vehicle.isAlive) {
                it.remove()
                designations.remove(uid)
                externalDesignations.remove(uid)
                pendingHolds.remove(uid)
                watchers.remove(uid)
                continue
            }
            val level = vehicle.level() as? ServerLevel ?: continue
            val driver = vehicle.firstPassenger as? ServerPlayer
            if (driver != null) {
                AircraftMissileLauncher.tickGuidance(vehicle, driver, level.gameTime)
            }
            if (level.gameTime % 20L == 0L) {
                syncToWatchers(vehicle)
            }
        }
        if (server.tickCount % 200 == 0) {
            diagnosticCounts.clear()
            diagnosticTick.clear()
        }
    }

    @SubscribeEvent
    @JvmStatic
    fun mounted(event: net.minecraftforge.event.entity.EntityMountEvent) {
        if (!event.isMounting) return
        val player = event.entityMounting as? ServerPlayer ?: return
        val vehicle = event.entityBeingMounted as? VehicleEntity ?: return
        if (definition(vehicle) == null) return
        watchers.getOrPut(vehicle.uuid) { ConcurrentHashMap.newKeySet() }.add(player.uuid)
        syncToPlayer(vehicle, player)
    }

    @SubscribeEvent
    @JvmStatic
    fun tracking(event: PlayerEvent.StartTracking) {
        val player = event.entity as? ServerPlayer ?: return
        val vehicle = event.target as? VehicleEntity ?: return
        if (definition(vehicle) == null) return
        watchers.getOrPut(vehicle.uuid) { ConcurrentHashMap.newKeySet() }.add(player.uuid)
        syncToPlayer(vehicle, player)
    }

    @SubscribeEvent
    @JvmStatic
    fun untracking(event: PlayerEvent.StopTracking) {
        val player = event.entity as? ServerPlayer ?: return
        val vehicle = event.target as? VehicleEntity ?: return
        watchers[vehicle.uuid]?.remove(player.uuid)
    }

    @SubscribeEvent
    @JvmStatic
    fun logout(event: PlayerEvent.PlayerLoggedOutEvent) {
        val player = event.entity as? ServerPlayer ?: return
        sentSnapshots.remove(player.uuid)
        for (set in watchers.values) {
            set.remove(player.uuid)
        }
    }

    @SubscribeEvent
    @JvmStatic
    fun dimensionChanged(event: PlayerEvent.PlayerChangedDimensionEvent) {
        val player = event.entity as? ServerPlayer ?: return
        sentSnapshots.remove(player.uuid)
        for (set in watchers.values) {
            set.remove(player.uuid)
        }
    }

    @SubscribeEvent
    @JvmStatic
    fun clone(event: PlayerEvent.Clone) {
        val player = event.entity as? ServerPlayer ?: return
        sentSnapshots.remove(player.uuid)
    }

    @SubscribeEvent
    @JvmStatic
    fun stopped(event: ServerStoppedEvent) {
        for (lease in leases.values) {
            val vehicle = lease.vehicleRef.get()
            if (vehicle != null) {
                AircraftMissileLauncher.clear(vehicle)
            }
        }
        leases.clear()
        pendingHolds.clear()
        designationGeneration.clear()
        designations.clear()
        externalDesignations.clear()
        watchers.clear()
        sentSnapshots.clear()
        clientStores.clear()
        clientRevisions.clear()
        groupCaches.clear()
        selectionMemos.clear()
        podChannelMemos.clear()
        visualReceipts.clear()
        diagnosticCounts.clear()
        diagnosticTick.clear()
        diagnosticLogs.clear()
    }

    data class FittedStoreEntry(
        val mountId: String,
        val mount: JsonObject,
        val storeId: String,
        val store: JsonObject,
        val rackCopies: Int,
        val totalCapacity: Int,
        val remainingCount: Int,
    )

    data class FittedGroup(
        val groupId: String,
        val storeId: String,
        val store: JsonObject,
        val entries: List<FittedStoreEntry>,
        val remainingCount: Int,
        val totalCapacity: Int,
    )

    data class GunPodChannel(
        val groupId: String,
        val mountId: String,
        val mount: JsonObject,
        val storeId: String,
        val store: JsonObject,
        val rackCopies: Int,
    )

    private data class GroupCache(
        val revision: Long,
        val groups: List<FittedGroup>,
    )

    private data class SelectionMemo(
        val revision: Long,
        val selection: Map<String, String>,
    )

    private data class PodChannelMemo(
        val revision: Long,
        val channels: List<GunPodChannel>,
    )

    private data class VisualReceipt(
        val revision: Long,
        val hash: Int,
    )

    private data class LaserDesignation(
        val targetPoint: Vec3,
        val sourceId: UUID,
        val dimension: String,
        val expiresAt: Long,
        val range: Double,
        val direction: Vec3,
        val podMode: Boolean,
        val equipmentRevision: Long,
        val targetEntityId: Int?,
    )

    private data class PendingHold(
        val origin: Vec3,
        val direction: Vec3,
        val lastUpdateTick: Long,
    )

    private class Lease(val vehicleRef: WeakReference<VehicleEntity>) {
        @Volatile
        var designating: Boolean = false

        @Volatile
        var stabilizing: Boolean = false
    }
}
