package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.api.aircraft.AircraftRearmPolicy.DemandLine
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.config.server.CountermeasureConfig
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.google.gson.JsonObject
import net.minecraft.locale.Language
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraftforge.items.IItemHandler
import net.minecraftforge.items.wrapper.CombinedInvWrapper
import net.minecraftforge.items.wrapper.PlayerMainInvWrapper
import net.minecraftforge.items.wrapper.PlayerOffhandInvWrapper
import net.minecraftforge.registries.ForgeRegistries
import java.util.Locale
import java.util.UUID
import java.util.WeakHashMap
import kotlin.math.min

object AircraftRearmManager {
    const val TAKEOFF_KEY: String = "BvpAircraftTakeoffLoadout"
    private const val PLAYER_AMMO_PREFIX: String = "player_ammo:"
    private val states = WeakHashMap<VehicleEntity, TrackState>()

    private fun state(vehicle: VehicleEntity): TrackState {
        return states.getOrPut(vehicle) { TrackState() }
    }

    @JvmStatic
    fun takeoffTag(vehicle: VehicleEntity): CompoundTag? {
        val root = vehicle.persistentData
        if (!root.contains(TAKEOFF_KEY, 10)) return null
        val tag = root.getCompound(TAKEOFF_KEY)
        return tag.takeIf { it.getBoolean("Saved") }
    }

    @JvmStatic
    fun captureTakeoffSnapshot(vehicle: VehicleEntity) {
        if (vehicle.level().isClientSide || !AircraftCountermeasures.isAircraft(vehicle)) return
        val tag = CompoundTag()
        tag.putBoolean("Saved", true)
        val def = AircraftArmamentManager.definition(vehicle)
        val selOut = CompoundTag()
        val countsOut = CompoundTag()

        if (def != null) {
            val eq = AircraftArmamentManager.equipmentTag(vehicle)
            val sel = eq.getCompound("Selections")
            val counts = eq.getCompound("Counts")
            val mountsById = AircraftArmamentRegistry.mounts(def).associateBy { it.get("Id").asString }

            for (mountId in sel.allKeys) {
                val mount = mountsById[mountId] ?: continue
                val storeId = sel.getString(mountId)
                val allowed = mount.getAsJsonArray("AllowedStores")?.any { it.asString == storeId } == true
                if (!allowed) continue
                val store = AircraftArmamentRegistry.stores[ResourceLocation.tryParse(storeId)] ?: continue
                selOut.putString(mountId, storeId)
                countsOut.putInt(mountId, counts.getInt(mountId).coerceIn(1, AircraftPylonRacks.maxCopies(def, mount, store)))
            }

            for ((mountId, defaultFit) in AircraftGunTurrets.defaults(def)) {
                if (!selOut.contains(mountId)) {
                    selOut.putString(mountId, defaultFit)
                    countsOut.putInt(mountId, 1)
                }
            }
        }

        tag.put("Selections", selOut)
        tag.put("Counts", countsOut)

        val gunsOut = CompoundTag()
        for (weaponName in activeGunChannelsFor(vehicle, def, selOut)) {
            val data = vehicle.gunDataMap[weaponName] ?: continue
            if (!data.useBackpackAmmo() && !data.meleeOnly()) {
                val mag = data.get(GunProp.MAGAZINE)
                if (mag > 0) {
                    gunsOut.putInt(weaponName, mag)
                }
            }
        }
        tag.put("GunTargets", gunsOut)

        val cmCap = targetCountermeasureCapacity(vehicle, def, selOut)
        tag.putInt("FlareTarget", cmCap.flares)
        tag.putInt("ChaffTarget", cmCap.chaff)
        vehicle.persistentData.put(TAKEOFF_KEY, tag)
    }

    @JvmStatic
    fun onLoadoutConfigured(vehicle: VehicleEntity) {
        if (vehicle.level().isClientSide || !AircraftCountermeasures.isAircraft(vehicle)) return
        val st = state(vehicle)
        st.active = null
        st.partialConfirmPilot = null
        st.partialConfirmUntil = Long.MIN_VALUE
        captureTakeoffSnapshot(vehicle)
        st.lastSentJson = ""
    }

    @JvmStatic
    @JvmOverloads
    fun cancelIfActive(vehicle: VehicleEntity, reason: String? = null) {
        val st = states[vehicle] ?: return
        val active = st.active ?: return
        st.active = null
        val now = vehicle.level().gameTime
        if (!reason.isNullOrBlank()) {
            st.noticeText = reason
            st.noticeMissing = ""
            st.noticeUntil = now + 80L
        }
        st.lastSentJson = ""
        val pilot = (vehicle.level() as? ServerLevel)?.getPlayerByUUID(active.pilotId) as? ServerPlayer
        if (pilot != null && pilot.vehicle === vehicle && !reason.isNullOrBlank()) {
            pilot.displayClientMessage(Component.literal(reason), true)
        }
    }

    @JvmStatic
    fun tickAircraft(vehicle: VehicleEntity) {
        if (vehicle.level().isClientSide || !AircraftCountermeasures.isAircraft(vehicle)) return
        val level = vehicle.level() as? ServerLevel ?: return
        val now = level.gameTime
        val st = state(vehicle)

        if (!vehicle.isAlive || vehicle.isWreck || vehicle.isRemoved) {
            if (st.active != null) {
                cancelIfActive(vehicle)
            }
            return
        }

        val onGround = vehicle.onGround()
        if (st.wasOnGround && !onGround) {
            if (takeoffTag(vehicle) == null || !hasAnyExpenditure(vehicle)) {
                captureTakeoffSnapshot(vehicle)
            }
            if (st.active != null) {
                cancelIfActive(vehicle, "Re-arm cancelled — aircraft moved.")
            }
            st.partialConfirmPilot = null
            st.partialConfirmUntil = Long.MIN_VALUE
        }
        st.wasOnGround = onGround

        val pilot = seatedPilot(vehicle)
        val stopped = AircraftRearmPolicy.isStoppedOnGround(vehicle)
        val active = st.active
        if (active != null) {
            if (!stopped) {
                cancelIfActive(vehicle, "Re-arm cancelled — aircraft moved.")
                syncToPilot(vehicle, pilot, st, now)
            } else if (pilot != null && pilot.uuid == active.pilotId) {
                active.ticksRemaining--
                if (active.ticksRemaining <= 0) {
                    st.active = null
                    finishRearm(pilot, vehicle, active.partial, st, now)
                    syncToPilot(vehicle, pilot, st, now)
                } else if (active.ticksRemaining % 2 == 0) {
                    syncToPilot(vehicle, pilot, st, now)
                }
            } else {
                cancelIfActive(vehicle, "Re-arm cancelled.")
            }
        } else if (pilot == null) {
            st.lastSentPilot = null
            st.lastSentJson = ""
        } else {
            if (st.partialConfirmPilot != null && now > st.partialConfirmUntil) {
                st.partialConfirmPilot = null
                st.partialConfirmUntil = Long.MIN_VALUE
            }
            if (st.noticeText.isNotEmpty() && now > st.noticeUntil) {
                st.noticeText = ""
                st.noticeMissing = ""
            }
            if (st.lastSentPilot != pilot.uuid || now - st.lastCheckTick >= 5L) {
                st.lastCheckTick = now
                syncToPilot(vehicle, pilot, st, now)
            }
        }
    }

    @JvmStatic
    fun handleRequest(player: ServerPlayer, vehicle: VehicleEntity, body: JsonObject) {
        if (!AircraftCountermeasures.isAircraft(vehicle)) return
        if (seatedPilot(vehicle) !== player) return

        val level = player.serverLevel()
        val now = level.gameTime
        val st = state(vehicle)
        val rawLabel = body.get("KeyLabel")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
            ?.asString
            ?.trim()
            ?.take(16)
            ?: ""
        val keyLabel = if (rawLabel.isBlank()) "F" else rawLabel

        if (st.active != null) return

        if (!AircraftRearmPolicy.isStoppedOnGround(vehicle)) {
            st.noticeText = "Land and come to a complete stop to re-arm."
            st.noticeMissing = ""
            st.noticeUntil = now + 60L
            player.displayClientMessage(Component.literal("Land and come to a complete stop to re-arm."), true)
            syncToPilot(vehicle, player, st, now)
            return
        }

        var takeoff = takeoffTag(vehicle)
        if (takeoff == null) {
            captureTakeoffSnapshot(vehicle)
            takeoff = takeoffTag(vehicle) ?: return
        }

        val demands = buildDemands(vehicle, takeoff).first
        val exempt = isExempt(player, vehicle)
        val plan = AircraftRearmPolicy.plan(
            demands,
            if (exempt) emptyMap() else collectAvailableItems(player, vehicle, demands),
            exempt
        )

        when (plan.outcome) {
            AircraftRearmPolicy.Outcome.UP_TO_DATE -> {
                st.noticeText = "Aircraft munitions are already fully loaded."
                st.noticeMissing = ""
                st.noticeUntil = now + 60L
                st.partialConfirmPilot = null
                player.displayClientMessage(Component.literal("Aircraft munitions are already fully loaded."), true)
            }
            AircraftRearmPolicy.Outcome.FULL -> {
                st.partialConfirmPilot = null
                st.partialConfirmUntil = Long.MIN_VALUE
                st.noticeText = ""
                st.noticeMissing = ""
                st.active = ActiveRearm(player.uuid, false, AircraftRearmPolicy.REARM_DURATION_TICKS, keyLabel)
                level.playSound(null, vehicle.x, vehicle.y, vehicle.z, SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.45f, 1.35f)
            }
            AircraftRearmPolicy.Outcome.NONE -> {
                st.partialConfirmPilot = null
                st.partialConfirmUntil = Long.MIN_VALUE
                val missingText = AircraftRearmPolicy.formatMissing(plan.shortfalls, ::describeAmmoKey)
                val msg = "Re-arm requires: $missingText"
                st.noticeText = msg
                st.noticeMissing = missingText
                st.noticeUntil = now + 120L
                player.displayClientMessage(Component.literal(msg.take(220)), true)
                if (msg.length > 100) {
                    player.sendSystemMessage(Component.literal(msg))
                }
            }
            AircraftRearmPolicy.Outcome.PARTIAL -> {
                if (st.partialConfirmPilot == player.uuid && now <= st.partialConfirmUntil) {
                    st.partialConfirmPilot = null
                    st.partialConfirmUntil = Long.MIN_VALUE
                    st.noticeText = ""
                    st.noticeMissing = ""
                    st.active = ActiveRearm(player.uuid, true, AircraftRearmPolicy.REARM_DURATION_TICKS, keyLabel)
                    level.playSound(null, vehicle.x, vehicle.y, vehicle.z, SoundEvents.ANVIL_USE, SoundSource.NEUTRAL, 0.45f, 1.25f)
                } else {
                    val missingText = AircraftRearmPolicy.formatMissing(plan.shortfalls, ::describeAmmoKey)
                    val prompt = AircraftRearmPolicy.partialPromptMessage(keyLabel)
                    st.partialConfirmPilot = player.uuid
                    st.partialConfirmUntil = now + AircraftRearmPolicy.PARTIAL_CONFIRM_WINDOW_TICKS
                    st.noticeText = prompt
                    st.noticeMissing = "Re-arm requires: $missingText"
                    st.noticeUntil = st.partialConfirmUntil
                    player.displayClientMessage(Component.literal(prompt), true)
                    player.sendSystemMessage(Component.literal("Re-arm requires: $missingText"))
                    player.sendSystemMessage(Component.literal(prompt))
                }
            }
        }

        st.lastSentJson = ""
        syncToPilot(vehicle, player, st, now)
    }

    private fun finishRearm(
        player: ServerPlayer,
        vehicle: VehicleEntity,
        allowPartial: Boolean,
        st: TrackState,
        now: Long
    ) {
        val takeoff = takeoffTag(vehicle) ?: return
        val (demands, gunConsumers) = buildDemands(vehicle, takeoff)
        val exempt = isExempt(player, vehicle)
        val plan = AircraftRearmPolicy.plan(
            demands,
            if (exempt) emptyMap() else collectAvailableItems(player, vehicle, demands),
            exempt
        )

        if (!plan.needsWork) {
            st.noticeText = "Re-arm complete."
            st.noticeMissing = ""
            st.noticeUntil = now + 60L
            return
        }
        if (plan.outcome == AircraftRearmPolicy.Outcome.NONE || (!allowPartial && plan.outcome == AircraftRearmPolicy.Outcome.PARTIAL)) {
            val missing = AircraftRearmPolicy.formatMissing(plan.shortfalls, ::describeAmmoKey)
            val msg = "Re-arm interrupted — missing: $missing"
            st.noticeText = msg
            st.noticeMissing = missing
            st.noticeUntil = now + 100L
            player.displayClientMessage(Component.literal(msg.take(220)), true)
            return
        }

        if (!exempt) {
            consumeItems(player, vehicle, plan.itemsToConsume, gunConsumers)
        }

        val def = AircraftArmamentManager.definition(vehicle)
        val eq = AircraftArmamentManager.equipmentTag(vehicle)
        val selTag = eq.getCompound("Selections")
        val countsTag = eq.getCompound("Counts")
        val firedTag = eq.getCompound("Fired")
        val paidTag = eq.getCompound("Paid")
        val takeoffSel = takeoff.getCompound("Selections")
        val takeoffCounts = takeoff.getCompound("Counts")
        var armamentChanged = false
        var addFlares = 0
        var addChaff = 0

        for (alloc in plan.allocations) {
            val line = alloc.line
            when (line.kind) {
                AircraftRearmPolicy.LineKind.PYLON_STORE -> {
                    val mountId = line.id
                    val storeId = takeoffSel.getString(mountId)
                    val copies = takeoffCounts.getInt(mountId).coerceAtLeast(1)
                    val mount = def?.let { AircraftArmamentRegistry.mounts(it) }
                        ?.firstOrNull { it.get("Id").asString == mountId } ?: continue
                    val store = AircraftArmamentRegistry.stores[ResourceLocation.tryParse(storeId)] ?: continue
                    val cap = AircraftArmamentRegistry.mountCapacity(mount, store.get("Capacity")?.asInt ?: 1) * copies
                    val sameFit = selTag.getString(mountId) == storeId && countsTag.getInt(mountId).coerceAtLeast(1) == copies
                    val currentRemaining = if (sameFit) (cap - firedTag.getInt(mountId)).coerceIn(0, cap) else 0
                    val newRemaining = (currentRemaining + alloc.unitsToRestore).coerceIn(0, cap)
                    if (newRemaining > 0 || line.freePylonRestore) {
                        selTag.putString(mountId, storeId)
                        countsTag.putInt(mountId, copies)
                        val newFired = (cap - newRemaining).coerceAtLeast(0)
                        if (newFired == 0) {
                            firedTag.remove(mountId)
                        } else {
                            firedTag.putInt(mountId, newFired)
                        }
                        if (!exempt && alloc.itemsToConsume > 0) {
                            val prevPaid = if (sameFit) paidTag.getInt(mountId) else 0
                            paidTag.putInt(mountId, (prevPaid + alloc.unitsToRestore).coerceIn(0, newRemaining))
                        } else if (!sameFit) {
                            paidTag.remove(mountId)
                        }
                        armamentChanged = true
                    }
                }
                AircraftRearmPolicy.LineKind.GUN_MAGAZINE -> {
                    vehicle.modifyGunData(line.id) { data ->
                        val mag = data.get(GunProp.MAGAZINE)
                        val current = data.ammo.get().coerceIn(0, mag)
                        val restored = alloc.unitsToRestore.coerceAtLeast(0)
                        val freeVirtual = min(restored, line.freeVirtualUnits.coerceAtLeast(0))
                        if (!exempt && freeVirtual > 0) {
                            data.virtualAmmo.add(-freeVirtual)
                        }
                        if (!exempt && alloc.itemsToConsume > 0 && line.unitsPerItem > 1) {
                            val leftover = (alloc.itemsToConsume * line.unitsPerItem - (restored - freeVirtual).coerceAtLeast(0)).coerceAtLeast(0)
                            if (leftover > 0) {
                                data.virtualAmmo.add(leftover)
                            }
                        }
                        data.resetStatus()
                        data.ammo.set((current + restored).coerceIn(0, mag))
                    }
                }
                AircraftRearmPolicy.LineKind.FLARES -> addFlares += alloc.unitsToRestore
                AircraftRearmPolicy.LineKind.CHAFF -> addChaff += alloc.unitsToRestore
            }
        }

        if (armamentChanged) {
            eq.put("Selections", selTag)
            eq.put("Counts", countsTag)
            eq.put("Fired", firedTag)
            eq.put("Paid", paidTag)
            eq.remove("LastFire")
            eq.remove("GroupCursor")
            eq.putLong("Revision", eq.getLong("Revision") + 1L)
            AircraftArmamentManager.publishFromRearm(vehicle)
        }
        if (addFlares > 0 || addChaff > 0) {
            vehicle.aircraftCountermeasuresAccess().rearmCartridges(addFlares, addChaff)
        }
        vehicle.setChanged()
        vehicle.level().playSound(null, vehicle.x, vehicle.y, vehicle.z, SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.85f, 1.15f)
        val msg = if (plan.outcome == AircraftRearmPolicy.Outcome.PARTIAL) "Partial re-arm complete." else "Re-arm complete."
        st.noticeText = msg
        st.noticeMissing = ""
        st.noticeUntil = now + 70L
        st.lastSentJson = ""
        player.displayClientMessage(Component.literal(msg), true)
    }

    private fun syncToPilot(
        vehicle: VehicleEntity,
        pilot: ServerPlayer?,
        st: TrackState,
        now: Long
    ) {
        if (pilot == null) return
        val stopped = AircraftRearmPolicy.isStoppedOnGround(vehicle)
        val active = st.active
        val needsRearm = if (stopped && active == null) {
            val takeoff = takeoffTag(vehicle)
            takeoff != null && buildDemands(vehicle, takeoff).first.isNotEmpty()
        } else {
            false
        }
        val showPrompt = stopped && active == null && needsRearm
        val partialPending = showPrompt && st.partialConfirmPilot == pilot.uuid && now <= st.partialConfirmUntil
        val noticeActive = st.noticeText.isNotEmpty() && now <= st.noticeUntil

        val payload = JsonObject().apply {
            addProperty("Vehicle", vehicle.uuid.toString())
            addProperty("EntityId", vehicle.id)
            add(
                "Rearm",
                JsonObject().apply {
                    addProperty("ShowPrompt", showPrompt)
                    addProperty("Active", active != null)
                    addProperty("Partial", active?.partial == true)
                    addProperty("TicksLeft", active?.ticksRemaining ?: 0)
                    addProperty("TotalTicks", AircraftRearmPolicy.REARM_DURATION_TICKS)
                    addProperty("PartialPending", partialPending)
                    addProperty("Notice", if (noticeActive) st.noticeText else "")
                    addProperty("Missing", if (noticeActive) st.noticeMissing else "")
                }
            )
        }
        val json = payload.toString()
        if (json != st.lastSentJson || st.lastSentPilot != pilot.uuid) {
            st.lastSentJson = json
            st.lastSentPilot = pilot.uuid
            AircraftArmamentNetwork.send(pilot, payload)
        }
    }

    private fun buildDemands(
        vehicle: VehicleEntity,
        takeoff: CompoundTag
    ): Pair<List<DemandLine>, Map<String, Pair<GunData, AmmoConsumer>>> {
        val lines = ArrayList<DemandLine>()
        val gunConsumers = LinkedHashMap<String, Pair<GunData, AmmoConsumer>>()
        val def = AircraftArmamentManager.definition(vehicle)

        if (def != null) {
            val eq = AircraftArmamentManager.equipmentTag(vehicle)
            val sel = eq.getCompound("Selections")
            val counts = eq.getCompound("Counts")
            val fired = eq.getCompound("Fired")
            val takeoffSel = takeoff.getCompound("Selections")
            val takeoffCounts = takeoff.getCompound("Counts")
            val mountsById = AircraftArmamentRegistry.mounts(def).associateBy { it.get("Id").asString }

            for (mountId in takeoffSel.allKeys) {
                val mount = mountsById[mountId] ?: continue
                val storeId = takeoffSel.getString(mountId)
                val store = AircraftArmamentRegistry.stores[ResourceLocation.tryParse(storeId)] ?: continue
                val copies = takeoffCounts.getInt(mountId).coerceAtLeast(1)
                if (AircraftArmamentRegistry.mountPositions(mount).all { AircraftWreckBreakup.detachedAt(vehicle, it) }) {
                    continue
                }
                val cap = AircraftArmamentRegistry.mountCapacity(mount, store.get("Capacity")?.asInt ?: 1) * copies
                val sameFit = sel.getString(mountId) == storeId && counts.getInt(mountId).coerceAtLeast(1) == copies
                if (AircraftLoadoutCost.releasedStore(store)) {
                    val targetAttached = AircraftLoadoutCost.attached(cap, 0) {
                        AircraftWreckBreakup.detachedAt(vehicle, AircraftPylonRacks.launchPosition(mount, store, copies, it, storeId))
                    }
                    val currentAttached = if (sameFit) {
                        AircraftLoadoutCost.attached(cap, fired.getInt(mountId)) {
                            AircraftWreckBreakup.detachedAt(vehicle, AircraftPylonRacks.launchPosition(mount, store, copies, it, storeId))
                        }
                    } else {
                        0
                    }
                    val missing = (targetAttached - currentAttached).coerceAtLeast(0)
                    if (missing > 0) {
                        lines.add(
                            DemandLine(
                                id = mountId,
                                kind = AircraftRearmPolicy.LineKind.PYLON_STORE,
                                unitsMissing = missing,
                                ammoItemId = AircraftLoadoutCost.ammoId(store)
                            )
                        )
                    }
                } else if (!sameFit) {
                    lines.add(
                        DemandLine(
                            id = mountId,
                            kind = AircraftRearmPolicy.LineKind.PYLON_STORE,
                            unitsMissing = 0,
                            ammoItemId = null,
                            freePylonRestore = true
                        )
                    )
                }
            }
        }

        val gunTargets = takeoff.getCompound("GunTargets")
        for (weaponName in gunTargets.allKeys) {
            val data = vehicle.gunDataMap[weaponName] ?: continue
            if (data.useBackpackAmmo() || data.meleeOnly()) continue
            val mag = data.get(GunProp.MAGAZINE)
            if (mag <= 0) continue
            val target = gunTargets.getInt(weaponName).coerceIn(1, mag)
            val current = data.ammo.get().coerceIn(0, mag)
            val missing = (target - current).coerceAtLeast(0)
            if (missing > 0) {
                val consumer = data.selectedAmmoConsumer()
                if (!consumer.initialized()) {
                    consumer.init()
                }
                val unitsPerItem = consumer.loadAmount.coerceAtLeast(1)
                val virtualUnits = data.virtualAmmo.get().coerceAtLeast(0)
                val ammoKey = when (consumer.type) {
                    AmmoConsumer.AmmoConsumeType.INFINITE, AmmoConsumer.AmmoConsumeType.EMPTY -> null
                    AmmoConsumer.AmmoConsumeType.ITEM -> {
                        val stack = consumer.stack()
                        if (!stack.isEmpty && stack.item != Items.AIR) {
                            ForgeRegistries.ITEMS.getKey(stack.item)?.toString()
                        } else {
                            null
                        }
                    }
                    AmmoConsumer.AmmoConsumeType.PLAYER_AMMO ->
                        consumer.playerAmmoType?.let { "$PLAYER_AMMO_PREFIX${it.name}" }
                    else -> null
                }
                if (ammoKey != null && ammoKey.startsWith(PLAYER_AMMO_PREFIX)) {
                    gunConsumers[ammoKey] = data to consumer
                }
                lines.add(
                    DemandLine(
                        id = weaponName,
                        kind = AircraftRearmPolicy.LineKind.GUN_MAGAZINE,
                        unitsMissing = missing,
                        ammoItemId = ammoKey,
                        unitsPerItem = unitsPerItem,
                        freeVirtualUnits = virtualUnits
                    )
                )
            }
        }

        if (CountermeasureConfig.kinematic()) {
            val cm = vehicle.aircraftCountermeasuresAccess().currentCartridges()
            if (cm != null) {
                val targetFlares = takeoff.getInt("FlareTarget").coerceAtLeast(0)
                val targetChaff = takeoff.getInt("ChaffTarget").coerceAtLeast(0)
                val missingFlares = (targetFlares - cm.flares).coerceAtLeast(0)
                val missingChaff = (targetChaff - cm.chaff).coerceAtLeast(0)
                if (missingFlares > 0) {
                    lines.add(
                        DemandLine(
                            id = "flares",
                            kind = AircraftRearmPolicy.LineKind.FLARES,
                            unitsMissing = missingFlares,
                            ammoItemId = ForgeRegistries.ITEMS.getKey(ModItems.FLARE_AMMUNITION.get())?.toString()
                        )
                    )
                }
                if (missingChaff > 0) {
                    lines.add(
                        DemandLine(
                            id = "chaff",
                            kind = AircraftRearmPolicy.LineKind.CHAFF,
                            unitsMissing = missingChaff,
                            ammoItemId = ForgeRegistries.ITEMS.getKey(ModItems.CHAFF_AMMUNITION.get())?.toString(),
                            unitsPerItem = 16
                        )
                    )
                }
            }
        }

        return lines to gunConsumers
    }

    private fun hasAnyExpenditure(vehicle: VehicleEntity): Boolean {
        val eq = AircraftArmamentManager.equipmentTag(vehicle)
        val fired = eq.getCompound("Fired")
        if (fired.allKeys.any { fired.getInt(it) > 0 }) return true

        val def = AircraftArmamentManager.definition(vehicle)
        for (weaponName in activeGunChannelsFor(vehicle, def, eq.getCompound("Selections"))) {
            val data = vehicle.gunDataMap[weaponName] ?: continue
            if (!data.useBackpackAmmo() && !data.meleeOnly()) {
                val mag = data.get(GunProp.MAGAZINE)
                if (mag > 0 && data.ammo.get() < mag) return true
            }
        }

        val access = vehicle.aircraftCountermeasuresAccess()
        val cur = access.currentCartridges()
        val cap = access.cartridgeCapacity()
        return cur != null && cap != null && (cur.flares < cap.flares || cur.chaff < cap.chaff)
    }

    private fun activeGunChannelsFor(
        vehicle: VehicleEntity,
        def: JsonObject?,
        selections: CompoundTag
    ): Set<String> {
        val out = LinkedHashSet<String>()
        if (def == null) {
            out.addAll(vehicle.gunDataMap.keys)
            return out
        }
        def.getAsJsonArray("BuiltInWeapons")?.forEach { out.add(it.asString) }
        val suspended = def.getAsJsonArray("SuspendedWeapons")?.mapTo(HashSet()) { it.asString } ?: emptySet()
        for (name in vehicle.gunDataMap.keys) {
            if (name !in suspended) {
                out.add(name)
            }
        }
        for (mount in AircraftArmamentRegistry.mounts(def)) {
            val id = mount.get("Id")?.asString ?: continue
            val storeId = selections.getString(id).takeIf { it.isNotBlank() } ?: continue
            out.addAll(AircraftArmamentManager.nativeWeapons(mount, storeId))
        }
        return out
    }

    private fun targetCountermeasureCapacity(
        vehicle: VehicleEntity,
        def: JsonObject?,
        selections: CompoundTag
    ): AircraftCartridges.Counts {
        val cmDef = AircraftCountermeasures.definition(vehicle) ?: return AircraftCartridges.Counts(0, 0)
        val share = CountermeasureConfig.splitChaffShare()
        val bonus = if (def != null) {
            AircraftEcmPods.extraCartridges(
                def,
                { id -> selections.getString(id).takeIf { it.isNotBlank() } },
                { storeId -> AircraftArmamentRegistry.stores[ResourceLocation.tryParse(storeId)] },
                { point -> AircraftWreckBreakup.detachedAt(vehicle, point) }
            )
        } else {
            0 to 0
        }
        return AircraftCartridges.capacity(cmDef, share, bonus.first, bonus.second)
    }

    private fun isExempt(player: ServerPlayer, vehicle: VehicleEntity): Boolean {
        return AircraftLoadoutCost.exempt(
            player.isCreative,
            InventoryTool.hasCreativeAmmoBox(player),
            InventoryTool.hasCreativeAmmoBoxForVehicle(vehicle)
        )
    }

    private fun playerInventory(player: ServerPlayer): IItemHandler {
        return CombinedInvWrapper(
            PlayerMainInvWrapper(player.inventory),
            PlayerOffhandInvWrapper(player.inventory)
        )
    }

    private fun collectAvailableItems(
        player: ServerPlayer,
        vehicle: VehicleEntity,
        demands: List<DemandLine>
    ): Map<String, Int> {
        val neededKeys = demands.mapNotNullTo(LinkedHashSet()) { it.ammoItemId }
        val pInv = playerInventory(player)
        val vInv = vehicle.inventory
        val out = LinkedHashMap<String, Int>()

        for (key in neededKeys) {
            if (key.startsWith(PLAYER_AMMO_PREFIX)) {
                val ammoName = key.removePrefix(PLAYER_AMMO_PREFIX)
                val ammo = Ammo.entries.firstOrNull { it.name == ammoName } ?: continue
                out[key] = ammo.get(player) +
                    InventoryTool.countAmmoItem(pInv, ammo) +
                    InventoryTool.countAmmoItem(vInv, ammo)
            } else {
                val item = resolveItem(key) ?: continue
                out[key] = AircraftLoadoutCost.count(vInv, item) + AircraftLoadoutCost.count(pInv, item)
            }
        }
        return out
    }

    private fun consumeItems(
        player: ServerPlayer,
        vehicle: VehicleEntity,
        itemsToConsume: Map<String, Int>,
        gunConsumers: Map<String, Pair<GunData, AmmoConsumer>>
    ) {
        val pInv = playerInventory(player)
        val vInv = vehicle.inventory
        for ((key, amount) in itemsToConsume) {
            if (amount <= 0) continue
            if (key.startsWith(PLAYER_AMMO_PREFIX)) {
                val ammoName = key.removePrefix(PLAYER_AMMO_PREFIX)
                val ammo = Ammo.entries.firstOrNull { it.name == ammoName } ?: continue
                var rem = amount
                val inVeh = min(amount, InventoryTool.countAmmoItem(vInv, ammo))
                if (inVeh > 0) {
                    InventoryTool.consumeAmmoItem(vInv, ammo, inVeh)
                    rem -= inVeh
                }
                if (rem > 0) {
                    val inPlayer = min(rem, ammo.get(player))
                    if (inPlayer > 0) {
                        ammo.add(player, -inPlayer)
                        rem -= inPlayer
                    }
                }
                if (rem > 0) {
                    val inPlayerBoxes = min(rem, InventoryTool.countAmmoItem(pInv, ammo))
                    if (inPlayerBoxes > 0) {
                        InventoryTool.consumeAmmoItem(pInv, ammo, inPlayerBoxes)
                    }
                }
            } else {
                val item = resolveItem(key) ?: continue
                val remaining = extractItem(vInv, item, amount)
                if (remaining > 0) {
                    extractItem(pInv, item, remaining)
                }
            }
        }
    }

    private fun extractItem(handler: IItemHandler, item: Item, amount: Int): Int {
        var remaining = amount
        for (slot in 0 until handler.slots) {
            if (remaining <= 0) break
            if (handler.getStackInSlot(slot).is(item)) {
                val taken = handler.extractItem(slot, remaining, false)
                if (!taken.isEmpty) {
                    remaining -= taken.count
                }
            }
        }
        return remaining.coerceAtLeast(0)
    }

    private fun resolveItem(key: String): Item? {
        val id = ResourceLocation.tryParse(key)?.takeIf { ForgeRegistries.ITEMS.containsKey(it) } ?: return null
        return ForgeRegistries.ITEMS.getValue(id)?.takeIf { it != Items.AIR }
    }

    private fun describeAmmoKey(key: String): String {
        if (key.startsWith(PLAYER_AMMO_PREFIX)) {
            val words = key.removePrefix(PLAYER_AMMO_PREFIX).lowercase(Locale.ROOT).split('_')
            return "${words.joinToString(" ") { w -> w.replaceFirstChar { it.uppercaseChar() } }} Ammo"
        }
        val item = resolveItem(key) ?: return key
        val descId = item.descriptionId
        if (Language.getInstance().has(descId)) {
            return Language.getInstance().getOrDefault(descId)
        }
        return key.substringAfter(':')
            .split('_', '/')
            .filter { it.isNotEmpty() }
            .joinToString(" ") { w -> w.replaceFirstChar { it.uppercaseChar() } }
    }

    private fun seatedPilot(vehicle: VehicleEntity): ServerPlayer? {
        val pilot = vehicle.getNthEntity(0) as? ServerPlayer ?: return null
        return pilot.takeIf { it.vehicle === vehicle && it.isAlive && !it.isSpectator }
    }

    @JvmStatic
    fun clearRuntime() {
        states.clear()
    }

    private class ActiveRearm(
        val pilotId: UUID,
        val partial: Boolean,
        var ticksRemaining: Int,
        val keyLabel: String
    )

    private class TrackState {
        var wasOnGround: Boolean = true
        var active: ActiveRearm? = null
        var partialConfirmPilot: UUID? = null
        var partialConfirmUntil: Long = Long.MIN_VALUE
        var noticeText: String = ""
        var noticeMissing: String = ""
        var noticeUntil: Long = Long.MIN_VALUE
        var lastSentJson: String = ""
        var lastSentPilot: UUID? = null
        var lastCheckTick: Long = Long.MIN_VALUE
    }
}
