package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.compat.ffa.AircraftFfaBridge
import com.atsuishio.superbwarfare.config.server.CountermeasureConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork
import com.atsuishio.superbwarfare.tools.InventoryTool
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d
import java.util.UUID
import kotlin.math.abs
import kotlin.math.sign
import kotlin.math.sqrt

class AircraftCountermeasures(private val vehicle: VehicleEntity) {
    private var state: AircraftCountermeasureState = AircraftCountermeasureState()
    private var sentLevels: Int = -1
    private var threat: Int = 0
    private var rwrSearchActive: Boolean = false
    private var nextWarningAt: Long = 0L
    private var unlimited: Boolean = false
    private var unlimitedCheckedAt: Long = Long.MIN_VALUE
    private var lastPilotId: UUID? = null
    private val aircraftEntity: Boolean by lazy(LazyThreadSafetyMode.NONE) { isAircraft(vehicle) }
    private var cachedDefinition: AircraftCountermeasureDefinition? = null
    private var cachedEcmPods: Int = 0
    private var cachedExtraFlares: Int = 0
    private var cachedExtraChaff: Int = 0
    private var cachedPodRefreshAt: Long = Long.MIN_VALUE
    private var cachedLoadoutRevision: Long = Long.MIN_VALUE
    private var lastWireLevels: Int = Int.MIN_VALUE
    private var lastWireTimers: Int = Int.MIN_VALUE
    private var program: Program = Program.SINGLE
    private var chaffBurstSeq: Int = 0
    private var flareBurstSeq: Int = 0
    private var prevFlarePressed: Boolean = false
    private var prevChaffPressed: Boolean = false
    private var salvoFlaresLeft: Int = 0
    private var salvoChaffLeft: Int = 0
    private var nextSalvoFlareAt: Long = 0L
    private var nextSalvoChaffAt: Long = 0L
    private var periodicFlareUntil: Long = 0L
    private var periodicChaffUntil: Long = 0L
    private var nextPeriodicFlareAt: Long = 0L
    private var nextPeriodicChaffAt: Long = 0L
    private var crewFlareHeld: Boolean = false
    private var crewChaffHeld: Boolean = false
    private var crewInputTick: Long = Long.MIN_VALUE
    private var prevVelocity: Vec3? = null
    private var sentEcmLevel: Int = -1
    private var sentRotorDoppler: Double = Double.NaN
    private var electronicSentAt: Long = Long.MIN_VALUE
    private var ffaThreatIncoming: Int = 0
    private var lastSentRwrJson: String = ""
    private val kinematic: KinematicCountermeasureState = KinematicCountermeasureState()
    private var flaresLeft: Int = -1
    private var chaffLeft: Int = -1
    private var sentKinematicLevels: Int = -1
    private var levelsSentAt: Long = Long.MIN_VALUE
    private var sentHeat: Double = Double.NaN
    private var sentG: Double = 0.0
    private var signatureSentAt: Long = Long.MIN_VALUE

    fun cycleProgram(player: ServerPlayer) {
        if (!aircraftEntity || vehicle.isRemoved || vehicle.isWreck || !vehicle.isAlive) return
        if (player.vehicle !== vehicle || player.isSpectator) return
        program = program.next()
        salvoFlaresLeft = 0
        salvoChaffLeft = 0
        periodicFlareUntil = 0L
        periodicChaffUntil = 0L
        for (passenger in vehicle.passengers) {
            if (passenger is ServerPlayer) {
                passenger.displayClientMessage(Component.literal("CM Program: ${program.displayName}"), true)
                passenger.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.35f, 1.35f)
            }
        }
    }

    fun acceptCrewInput(now: Long, flareHeld: Boolean, chaffHeld: Boolean) {
        if (!aircraftEntity) return
        crewFlareHeld = flareHeld
        crewChaffHeld = chaffHeld
        crewInputTick = now
    }

    fun tick() {
        val level = vehicle.level() as? ServerLevel ?: return
        val now = level.gameTime
        val intact = !vehicle.isRemoved && !vehicle.isWreck && vehicle.isAlive
        val radarEmitting = intact && AircraftMobileRadar.isRadarEmitting(vehicle)
        if (!aircraftEntity) {
            publishIfChanged(
                AircraftCountermeasureWire.pack(
                    0,
                    0,
                    0,
                    false,
                    IncomingMissileWarning.filterByHardware(
                        if (intact) IncomingMissileWarning.flags(vehicle) else 0,
                        radarEmitting,
                        false,
                        CountermeasureConfig.strictWarningHardware(),
                    ),
                    radarEmitting,
                ),
                0,
            )
            return
        }

        val loadoutRev = AircraftArmamentManager.equipmentRevision(vehicle)
        if (now - cachedPodRefreshAt >= SIGNATURE_REFRESH_TICKS || cachedLoadoutRevision != loadoutRev) {
            cachedDefinition = definition(vehicle)
            if (intact) {
                cachedEcmPods = AircraftArmamentManager.ecmPodCount(vehicle)
                val bonuses = AircraftArmamentManager.dispenserPodBonuses(vehicle)
                if (flaresLeft >= 0 && bonuses.first > cachedExtraFlares) {
                    flaresLeft = (flaresLeft + (bonuses.first - cachedExtraFlares)).coerceAtMost(AircraftCartridges.MAX_COUNT)
                }
                if (chaffLeft >= 0 && bonuses.second > cachedExtraChaff) {
                    chaffLeft = (chaffLeft + (bonuses.second - cachedExtraChaff)).coerceAtMost(AircraftCartridges.MAX_COUNT)
                }
                cachedExtraFlares = bonuses.first
                cachedExtraChaff = bonuses.second
            } else {
                cachedEcmPods = 0
                cachedExtraFlares = 0
                cachedExtraChaff = 0
            }
            cachedPodRefreshAt = now
            cachedLoadoutRevision = loadoutRev
        }

        val definition = cachedDefinition
        val ecmPods = if (intact) cachedEcmPods else 0
        val strict = CountermeasureConfig.strictWarningHardware()
        val hasRwr = (definition != null && definition.radarWarningReceiver) || radarEmitting
        val hasMaw = definition != null && definition.missileApproachWarning

        if (definition != null && intact) {
            val pilot = vehicle.getNthEntity(0) as? ServerPlayer
            val pilotControlled = pilot != null && pilot.isAlive && !pilot.isSpectator && pilot.vehicle === vehicle
            val crewControlled = vehicle.passengers.any { it is ServerPlayer && it.isAlive && !it.isSpectator }
            val pilotId = pilot?.uuid
            if (now - unlimitedCheckedAt >= SIGNATURE_REFRESH_TICKS || pilotId != lastPilotId) {
                unlimited = hasUnlimitedSupply(vehicle, pilot)
                unlimitedCheckedAt = now
                lastPilotId = pilotId
            }

            if (crewControlled && (hasRwr || hasMaw || !strict)) {
                if (now % 5L == 0L) {
                    pollFfaThreats(now, hasRwr, hasMaw, strict)
                }
            } else {
                threat = 0
                rwrSearchActive = false
                ffaThreatIncoming = 0
                clearRwrClientIfNeeded()
            }

            val incoming = IncomingMissileWarning.filterByHardware(
                IncomingMissileWarning.flags(vehicle),
                hasRwr,
                hasMaw,
                strict,
            ) or ffaThreatIncoming
            val crewLeaseValid = now - crewInputTick <= 25L
            val flarePressed = (pilotControlled && vehicle.decoyInputDown()) || (crewLeaseValid && crewFlareHeld)
            val chaffPressed = (pilotControlled && (vehicle.vehicleFlightControlBits and CHAFF_INPUT_BIT) != 0) ||
                (crewLeaseValid && crewChaffHeld)
            val flareEdge = flarePressed && !prevFlarePressed
            val chaffEdge = chaffPressed && !prevChaffPressed
            prevFlarePressed = flarePressed
            prevChaffPressed = chaffPressed

            var wantFlares = flarePressed
            var wantChaff = chaffPressed
            when (program) {
                Program.SINGLE -> {}
                Program.SALVO_3 -> {
                    if (flareEdge) {
                        salvoFlaresLeft = 3
                        nextSalvoFlareAt = now
                    }
                    if (chaffEdge) {
                        salvoChaffLeft = 3
                        nextSalvoChaffAt = now
                    }
                    if (salvoFlaresLeft > 0 && now >= nextSalvoFlareAt) wantFlares = true
                    if (salvoChaffLeft > 0 && now >= nextSalvoChaffAt) wantChaff = true
                }
                Program.PERIODIC_AUTO -> {
                    if (flareEdge) {
                        periodicFlareUntil = if (now < periodicFlareUntil) 0L else now + PERIODIC_DURATION_TICKS
                        nextPeriodicFlareAt = now
                    }
                    if (chaffEdge) {
                        periodicChaffUntil = if (now < periodicChaffUntil) 0L else now + PERIODIC_DURATION_TICKS
                        nextPeriodicChaffAt = now
                    }
                    if (now < periodicFlareUntil && now >= nextPeriodicFlareAt) wantFlares = true
                    if (now < periodicChaffUntil && now >= nextPeriodicChaffAt) wantChaff = true
                }
                Program.MIXED_FLARE_CHAFF -> {
                    val both = flarePressed || chaffPressed
                    wantFlares = both
                    wantChaff = both
                }
            }

            val flaresEnabled = definition.flares || cachedExtraFlares > 0
            val chaffEnabled = definition.chaff || cachedExtraChaff > 0
            if (CountermeasureConfig.kinematic()) {
                kinematicTick(
                    level,
                    now,
                    definition,
                    flaresEnabled,
                    chaffEnabled,
                    crewControlled,
                    wantFlares,
                    wantChaff,
                    incoming,
                    ecmPods,
                    radarEmitting,
                )
                return
            }

            val flareItem = ModItems.FLARE_AMMUNITION.get()
            val chaffItem = ModItems.CHAFF_AMMUNITION.get()
            var output = state.tick(
                now,
                wantFlares && countItem(flareItem) >= 2,
                wantChaff && countItem(chaffItem) >= 1,
                flaresEnabled,
                chaffEnabled,
                definition.flaresPerSecond,
                definition.flaresPerBurst,
                definition.chaffReleaseTicks,
                ecmPods,
            )
            val chaffStarted = output.chaffStarted
            if (output.flarePairs > 0) {
                if (launchPair(level, definition)) {
                    consumeItem(flareItem, 2)
                    onFlaresReleased(now)
                } else {
                    state.abortPair()
                    output = state.tick(
                        now,
                        false,
                        false,
                        flaresEnabled,
                        chaffEnabled,
                        definition.flaresPerSecond,
                        definition.flaresPerBurst,
                        definition.chaffReleaseTicks,
                        ecmPods,
                    )
                }
            }
            if (chaffStarted) {
                consumeItem(chaffItem, 1)
                onChaffReleased(level, now)
            }

            val guidanceChaff = guidanceLevel(level, output.chaffLevel, output.chaffQuarters)
            val levels = output.flareLevel or (guidanceChaff shl 8)
            if (sentLevels != levels) {
                AircraftFfaBridge.levels(vehicle, guidanceChaff, output.flareLevel)
                sentLevels = levels
            }
            warnCrew(crewControlled, now, incoming, hasRwr)
            publishIfChanged(
                AircraftCountermeasureWire.pack(
                    output.flareLevel,
                    output.chaffLevel,
                    threat,
                    output.chaffEmitting,
                    incoming,
                    radarEmitting,
                ),
                AircraftCountermeasureWire.packTimers(
                    output.flareCooldown,
                    output.chaffCooldown,
                    program.code,
                    chaffBurstSeq,
                    flareBurstSeq,
                ),
            )
            vehicle.setDecoyReady(flaresEnabled && output.flareCooldown == 0 && countItem(flareItem) >= 2)
            vehicle.setDecoyReloadCoolDown(output.flareCooldown)
        } else {
            val guidanceChaff = guidanceLevel(level, ecmPods / 4, ecmPods % 4)
            if (sentLevels != (guidanceChaff shl 8)) {
                AircraftFfaBridge.levels(vehicle, guidanceChaff, 0)
            }
            sentLevels = guidanceChaff shl 8
            if (intact && CountermeasureConfig.kinematic()) {
                pushSignature(now)
                pushElectronicState(now, ecmPods)
            }
            val crewControlled = intact && vehicle.passengers.any { it is ServerPlayer && it.isAlive && !it.isSpectator }
            if (crewControlled && (hasRwr || hasMaw || !strict) && now % 5L == 0L) {
                pollFfaThreats(now, hasRwr, hasMaw, strict)
            } else if (!crewControlled) {
                threat = 0
                rwrSearchActive = false
                ffaThreatIncoming = 0
                clearRwrClientIfNeeded()
            }
            publishIfChanged(
                AircraftCountermeasureWire.pack(
                    0,
                    0,
                    threat,
                    false,
                    IncomingMissileWarning.filterByHardware(
                        if (intact) IncomingMissileWarning.flags(vehicle) else 0,
                        hasRwr,
                        hasMaw,
                        strict,
                    ) or ffaThreatIncoming,
                    radarEmitting,
                ),
                0,
            )
        }
    }

    private fun onFlaresReleased(now: Long) {
        flareBurstSeq = (flareBurstSeq + 1) and 3
        if (program == Program.SALVO_3 && salvoFlaresLeft > 0) {
            salvoFlaresLeft--
            nextSalvoFlareAt = now + SALVO_SPACING_TICKS
        }
        if (program == Program.PERIODIC_AUTO && now < periodicFlareUntil) {
            nextPeriodicFlareAt = now + PERIODIC_INTERVAL_TICKS
        }
    }

    private fun onChaffReleased(level: ServerLevel, now: Long) {
        chaffBurstSeq = (chaffBurstSeq + 1) and 3
        level.playSound(
            null,
            vehicle,
            ModSounds.DECOY_RELEASE.get(),
            vehicle.soundSource,
            0.75f,
            1.55f + level.random.nextFloat() * 0.18f,
        )
        if (program == Program.SALVO_3 && salvoChaffLeft > 0) {
            salvoChaffLeft--
            nextSalvoChaffAt = now + SALVO_SPACING_TICKS
        }
        if (program == Program.PERIODIC_AUTO && now < periodicChaffUntil) {
            nextPeriodicChaffAt = now + PERIODIC_INTERVAL_TICKS
        }
    }

    private fun publishIfChanged(levels: Int, timers: Int) {
        if (levels != lastWireLevels || timers != lastWireTimers) {
            vehicle.publishAircraftCountermeasures(levels, timers)
            lastWireLevels = levels
            lastWireTimers = timers
        }
    }

    private fun warnCrew(crewControlled: Boolean, now: Long, incoming: Int, hasRwr: Boolean) {
        if (!crewControlled || !hasRwr) {
            nextWarningAt = now
            return
        }
        val effectiveTier = when {
            threat >= 2 -> 3
            threat == 1 -> 2
            rwrSearchActive && incoming == 0 -> 1
            else -> 0
        }
        if (effectiveTier == 0) {
            nextWarningAt = now
            return
        }
        if (effectiveTier < 3 && incoming != 0) return
        if (now < nextWarningAt) return

        val (sound, volume, pitch, cadence) = when (effectiveTier) {
            2 -> ToneSpec(ModSounds.LOCKED_WARNING.get(), 0.36f, 1.0f, 14L)
            3 -> ToneSpec(ModSounds.MISSILE_LOCKED.get(), 0.45f, 1.15f, 8L)
            else -> ToneSpec(ModSounds.LOCKING_WARNING.get(), 0.22f, 0.92f, 32L)
        }
        for (passenger in vehicle.passengers) {
            if (passenger is ServerPlayer && passenger.isAlive && !passenger.isSpectator) {
                passenger.playNotifySound(sound, SoundSource.PLAYERS, volume, pitch)
            }
        }
        nextWarningAt = now + cadence
    }

    private fun pollFfaThreats(now: Long, hasRwr: Boolean, hasMaw: Boolean, strict: Boolean) {
        val rawThreats = AircraftFfaBridge.activeThreats(vehicle)
        var observedThreat = 0
        var searchPaint = false
        var incomingFlags = 0
        val rwrEntries = JsonArray()

        for (tag in rawThreats) {
            val kind = tag.getString("Kind")
            val mode = tag.getString("Mode")
            val activePitbull = tag.getBoolean("ActivePitbull")
            val isIrMissile = kind == "MISSILE" && (mode == "INFRARED" || mode == "GROUND_INFRARED")
            val isRadarMissile = kind == "MISSILE" && !isIrMissile
            val isRadarLock = kind == "RADAR_LOCK"
            val isRadarSearch = kind == "RADAR_SEARCH"
            val visible = !strict || when {
                isIrMissile -> hasMaw
                isRadarMissile || isRadarLock || isRadarSearch -> hasRwr
                else -> hasRwr
            }
            if (!visible) continue

            when {
                isIrMissile -> incomingFlags = incomingFlags or 1 or 4
                isRadarMissile -> {
                    observedThreat = maxOf(observedThreat, 2)
                    incomingFlags = incomingFlags or 1
                    if (mode != "ANTI_RADIATION") {
                        incomingFlags = incomingFlags or 8
                    }
                }
                isRadarLock -> observedThreat = maxOf(observedThreat, 1)
                isRadarSearch -> searchPaint = true
            }

            if (rwrEntries.size() < MAX_RWR_SYNC_THREATS) {
                val entry = JsonObject()
                entry.addProperty("Kind", kind)
                entry.addProperty("Mode", mode)
                entry.addProperty("ActivePitbull", activePitbull)
                entry.addProperty("X", tag.getDouble("SourceX"))
                entry.addProperty("Y", tag.getDouble("SourceY"))
                entry.addProperty("Z", tag.getDouble("SourceZ"))
                entry.addProperty("Distance", tag.getDouble("Distance"))
                entry.addProperty("EntityId", tag.getInt("EntityId"))
                if (tag.contains("Range")) {
                    entry.addProperty("Range", tag.getInt("Range"))
                }
                rwrEntries.add(entry)
            }
        }

        if (rawThreats.isEmpty() && (hasRwr || !strict)) {
            observedThreat = maxOf(observedThreat, AircraftFfaBridge.threatLevel(vehicle))
        }
        if (observedThreat > threat) {
            nextWarningAt = now
        }
        threat = observedThreat
        rwrSearchActive = searchPaint
        ffaThreatIncoming = incomingFlags

        val serialized = rwrEntries.toString()
        if (serialized != lastSentRwrJson) {
            lastSentRwrJson = serialized
            val payload = JsonObject()
            payload.addProperty("Vehicle", vehicle.uuid.toString())
            payload.addProperty("EntityId", vehicle.id)
            payload.add("RwrThreats", rwrEntries)
            for (passenger in vehicle.passengers) {
                if (passenger is ServerPlayer && passenger.isAlive && !passenger.isSpectator) {
                    AircraftArmamentNetwork.send(passenger, payload)
                }
            }
        }
    }

    private fun clearRwrClientIfNeeded() {
        if (lastSentRwrJson.isEmpty() || lastSentRwrJson == "[]") return
        lastSentRwrJson = "[]"
        val payload = JsonObject()
        payload.addProperty("Vehicle", vehicle.uuid.toString())
        payload.addProperty("EntityId", vehicle.id)
        payload.add("RwrThreats", JsonArray())
        for (passenger in vehicle.passengers) {
            if (passenger is ServerPlayer && passenger.isAlive && !passenger.isSpectator) {
                AircraftArmamentNetwork.send(passenger, payload)
            }
        }
    }

    private fun kinematicTick(
        level: ServerLevel,
        now: Long,
        definition: AircraftCountermeasureDefinition,
        flaresEnabled: Boolean,
        chaffEnabled: Boolean,
        crewControlled: Boolean,
        wantFlares: Boolean,
        wantChaff: Boolean,
        incoming: Int,
        ecmPods: Int,
        radarEmitting: Boolean,
    ) {
        val share = CountermeasureConfig.splitChaffShare()
        val capacity = AircraftCartridges.capacity(definition, share, cachedExtraFlares, cachedExtraChaff)
        if (flaresLeft < 0 || chaffLeft < 0) {
            val builtIn = AircraftCartridges.builtIn(definition, share)
            flaresLeft = (builtIn.flares + cachedExtraFlares).coerceAtMost(capacity.flares)
            chaffLeft = (builtIn.chaff + cachedExtraChaff).coerceAtMost(capacity.chaff)
        }
        flaresLeft = flaresLeft.coerceIn(0, capacity.flares)
        chaffLeft = chaffLeft.coerceIn(0, capacity.chaff)

        val output = kinematic.tick(
            now,
            wantFlares,
            wantChaff,
            flaresEnabled,
            chaffEnabled,
            definition.flaresPerSecond,
            if (unlimited) Int.MAX_VALUE else flaresLeft,
            if (unlimited) Int.MAX_VALUE else chaffLeft,
            ecmPods,
        )
        if (output.flares > 0) {
            if (launchFlares(level, definition, output.flares)) {
                if (!unlimited) flaresLeft -= output.flares
                onFlaresReleased(now)
            } else {
                kinematic.abortFlares()
            }
        }
        if (output.chaff > 0) {
            if (!unlimited) chaffLeft -= output.chaff
            onChaffReleased(level, now)
        }

        val guidanceChaff = guidanceLevel(level, output.chaffLevel, output.chaffQuarters)
        val levels = output.flareLevel or (guidanceChaff shl 8)
        if (sentKinematicLevels != levels || now - levelsSentAt >= LEVEL_REFRESH_TICKS) {
            AircraftFfaBridge.timedLevels(vehicle, guidanceChaff, output.flareLevel, 20)
            sentKinematicLevels = levels
            levelsSentAt = now
        }

        pushSignature(now)
        pushElectronicState(now, ecmPods)
        warnCrew(crewControlled, now, incoming, definition.radarWarningReceiver || radarEmitting)

        val shownFlares = if (unlimited) AircraftCountermeasureWire.COUNT_MAX else flaresLeft
        val shownChaff = if (unlimited) AircraftCountermeasureWire.COUNT_MAX else chaffLeft
        publishIfChanged(
            AircraftCountermeasureWire.pack(
                output.flareLevel,
                output.chaffLevel,
                threat,
                output.chaffEmitting,
                incoming,
                radarEmitting,
            ),
            AircraftCountermeasureWire.packCounts(
                shownFlares,
                shownChaff,
                program.code,
                chaffBurstSeq,
                flareBurstSeq,
            ),
        )
        vehicle.setDecoyReady(flaresEnabled && (unlimited || flaresLeft > 0))
        vehicle.setDecoyReloadCoolDown(0)
    }

    internal fun currentCartridges(): AircraftCartridges.Counts? {
        if (!aircraftEntity) return null
        val definition = cachedDefinition ?: definition(vehicle) ?: return null
        val share = CountermeasureConfig.splitChaffShare()
        val cap = AircraftCartridges.capacity(definition, share, cachedExtraFlares, cachedExtraChaff)
        val builtIn by lazy { AircraftCartridges.builtIn(definition, share) }
        return AircraftCartridges.Counts(
            if (flaresLeft >= 0) flaresLeft.coerceIn(0, cap.flares) else (builtIn.flares + cachedExtraFlares).coerceAtMost(cap.flares),
            if (chaffLeft >= 0) chaffLeft.coerceIn(0, cap.chaff) else (builtIn.chaff + cachedExtraChaff).coerceAtMost(cap.chaff),
        )
    }

    internal fun cartridgeCapacity(): AircraftCartridges.Counts? {
        if (!aircraftEntity) return null
        val definition = cachedDefinition ?: definition(vehicle) ?: return null
        return AircraftCartridges.capacity(definition, CountermeasureConfig.splitChaffShare(), cachedExtraFlares, cachedExtraChaff)
    }

    internal fun rearmCartridges(addFlares: Int, addChaff: Int) {
        if (!aircraftEntity) return
        val definition = cachedDefinition ?: definition(vehicle) ?: return
        val bonus = AircraftArmamentManager.dispenserPodBonuses(vehicle)
        cachedExtraFlares = bonus.first
        cachedExtraChaff = bonus.second
        val share = CountermeasureConfig.splitChaffShare()
        val cap = AircraftCartridges.capacity(definition, share, cachedExtraFlares, cachedExtraChaff)
        if (flaresLeft < 0 || chaffLeft < 0) {
            val base = AircraftCartridges.builtIn(definition, share)
            flaresLeft = (base.flares + cachedExtraFlares).coerceAtMost(cap.flares)
            chaffLeft = (base.chaff + cachedExtraChaff).coerceAtMost(cap.chaff)
        }
        flaresLeft = (flaresLeft + addFlares.coerceAtLeast(0)).coerceIn(0, cap.flares)
        chaffLeft = (chaffLeft + addChaff.coerceAtLeast(0)).coerceIn(0, cap.chaff)
        lastWireTimers = Int.MIN_VALUE
    }

    private fun refill(capacity: AircraftCartridges.Counts) {
        val flareItem = ModItems.FLARE_AMMUNITION.get()
        val chaffItem = ModItems.CHAFF_AMMUNITION.get()
        val flareItems = AircraftCartridges.flareItemsToLoad(flaresLeft, capacity.flares, countItem(flareItem))
        if (flareItems > 0) {
            consumeItem(flareItem, flareItems)
            flaresLeft += flareItems
        }
        val chaffItems = AircraftCartridges.chaffItemsToLoad(chaffLeft, capacity.chaff, countItem(chaffItem))
        if (chaffItems > 0) {
            consumeItem(chaffItem, chaffItems)
            chaffLeft = minOf(capacity.chaff, chaffLeft + chaffItems * AircraftCartridges.CHAFF_CARTRIDGES_PER_ITEM)
        }
    }

    private fun pushSignature(now: Long) {
        val helicopter = vehicle.vehicleType === VehicleType.HELICOPTER
        val snapshot = vehicle.getVehicleFlightInstrumentSnapshot(1.0f)
        val heat = AircraftCartridges.heat(
            helicopter,
            vehicle.engineRunning(),
            snapshot.controlSurfaces?.afterburnerActive == true,
            snapshot.throttle,
        )
        val gLoad = computeGLoad(helicopter, snapshot.fixedWingSignedLiftG)
        vehicle.lastAircraftGLoad = gLoad
        if (AircraftCartridges.signatureChanged(sentHeat, sentG, heat, gLoad) || now - signatureSentAt >= SIGNATURE_REFRESH_TICKS) {
            AircraftFfaBridge.signature(vehicle, heat, gLoad, 40)
            sentHeat = heat
            sentG = gLoad
            signatureSentAt = now
        }
    }

    private fun computeGLoad(helicopter: Boolean, fixedWingG: Double?): Double {
        val vel = vehicle.deltaMovement
        val prev = prevVelocity
        prevVelocity = vel
        if (!helicopter && fixedWingG != null && fixedWingG.isFinite()) {
            return fixedWingG
        }
        if (prev != null && vel.x.isFinite() && vel.y.isFinite() && vel.z.isFinite()) {
            val dv = vel.subtract(prev)
            val ax = dv.x * 1225.044
            val ay = dv.y * 1225.044 + 9.80665
            val az = dv.z * 1225.044
            val g = sqrt(ax * ax + ay * ay + az * az) / 9.80665
            return if (g.isFinite()) g.coerceIn(0.5, 6.0) else 1.0
        }
        return 1.0
    }

    private fun pushElectronicState(now: Long, ecmPods: Int) {
        val level = ecmPods.coerceIn(0, 3)
        val rotorFloor = if (vehicle.vehicleType === VehicleType.HELICOPTER && vehicle.engineRunning()) HELI_ROTOR_DOPPLER_FLOOR else 0.0
        if (level != sentEcmLevel || rotorFloor != sentRotorDoppler || now - electronicSentAt >= SIGNATURE_REFRESH_TICKS) {
            AircraftFfaBridge.setElectronicState(vehicle, level, rotorFloor, 40)
            sentEcmLevel = level
            sentRotorDoppler = rotorFloor
            electronicSentAt = now
        }
    }

    private fun launchFlares(level: ServerLevel, definition: AircraftCountermeasureDefinition, count: Int): Boolean {
        val transform = vehicle.getVehicleTransform(1.0f)
        val launched = ArrayList<FlareDecoyEntity>(2)
        for ((index, local) in listOf(definition.flareLeftPos, definition.flareRightPos).take(count).withIndex()) {
            val pos = transform.transformPosition(Vector3d(local.x, local.y, local.z))
            val dirLocal = ejectionLocalDirection(local, index)
            val dir = transform.transformDirection(Vector3d(dirLocal.x, dirLocal.y, dirLocal.z)).normalize()
            val flare = FlareDecoyEntity(level)
            flare.setCountermeasureLifetimeTicks(88)
            flare.setPos(pos.x, pos.y, pos.z)
            flare.deltaMovement = vehicle.deltaMovement.add(Vec3(dir.x, dir.y, dir.z).scale(definition.flareEjectionSpeed))
            if (!level.addFreshEntity(flare)) {
                launched.forEach { it.discard() }
                return false
            }
            launched.add(flare)
        }
        launched.forEach { AircraftFfaBridge.registerFlare(it, vehicle) }
        level.playSound(
            null,
            vehicle,
            ModSounds.AIRCRAFT_FLARE_RELEASE.get(),
            vehicle.soundSource,
            1.0f,
            0.93f + level.random.nextFloat() * 0.14f,
        )
        return true
    }

    private fun guidanceLevel(level: ServerLevel, whole: Int, quarters: Int): Int {
        return whole + if (quarters > 0 && level.random.nextInt(4) < quarters) 1 else 0
    }

    private fun launchPair(level: ServerLevel, definition: AircraftCountermeasureDefinition): Boolean {
        val transform = vehicle.getVehicleTransform(1.0f)
        val launched = ArrayList<FlareDecoyEntity>(2)
        for ((index, local) in listOf(definition.flareLeftPos, definition.flareRightPos).withIndex()) {
            val pos = transform.transformPosition(Vector3d(local.x, local.y, local.z))
            val dirLocal = ejectionLocalDirection(local, index)
            val dir = transform.transformDirection(Vector3d(dirLocal.x, dirLocal.y, dirLocal.z)).normalize()
            val flare = FlareDecoyEntity(level)
            flare.setCountermeasureLifetimeTicks(AircraftCountermeasureState.FLARE_LIFETIME_TICKS)
            flare.setPos(pos.x, pos.y, pos.z)
            flare.deltaMovement = vehicle.deltaMovement.add(Vec3(dir.x, dir.y, dir.z).scale(definition.flareEjectionSpeed))
            if (!level.addFreshEntity(flare)) {
                launched.forEach { it.discard() }
                return false
            }
            launched.add(flare)
        }
        launched.forEach { AircraftFfaBridge.registerFlare(it) }
        level.playSound(
            null,
            vehicle,
            ModSounds.AIRCRAFT_FLARE_RELEASE.get(),
            vehicle.soundSource,
            1.0f,
            0.93f + level.random.nextFloat() * 0.14f,
        )
        return true
    }

    private fun countItem(item: Item): Int {
        if (unlimited) return Int.MAX_VALUE
        var total = 0
        for (slot in 0 until vehicle.inventory.slots) {
            val stack = vehicle.inventory.getStackInSlot(slot)
            if (stack.`is`(item)) total += stack.count
        }
        return total
    }

    private fun consumeItem(item: Item, amount: Int) {
        if (unlimited) return
        require(countItem(item) >= amount)
        var remaining = amount
        for (slot in 0 until vehicle.inventory.slots) {
            val stack = vehicle.inventory.getStackInSlot(slot)
            if (stack.`is`(item)) {
                remaining -= vehicle.inventory.extractItem(slot, remaining, false).count
                if (remaining == 0) break
            }
        }
        check(remaining == 0)
    }

    fun save(tag: CompoundTag) {
        val saved = CompoundTag()
        saved.putLong("FlareReadyAt", state.flareReadyAt)
        saved.putLong("ChaffReadyAt", state.chaffReadyAt)
        saved.putInt("BurstUsed", state.burstExpenditure())
        saved.putInt("CmProgram", program.code)
        if (flaresLeft >= 0 && chaffLeft >= 0) {
            saved.putInt("FlareCartridges", flaresLeft)
            saved.putInt("ChaffCartridges", chaffLeft)
        }
        tag.put("AircraftCountermeasures", saved)
    }

    fun load(tag: CompoundTag) {
        val saved = tag.getCompound("AircraftCountermeasures")
        state.restore(
            vehicle.level().gameTime,
            saved.getLong("FlareReadyAt"),
            saved.getLong("ChaffReadyAt"),
            saved.getInt("BurstUsed"),
        )
        kinematic.restore(vehicle.level().gameTime)
        if (saved.contains("CmProgram", 99)) {
            program = Program.fromCode(saved.getInt("CmProgram"))
        }
        if (saved.contains("FlareCartridges", 99) && saved.contains("ChaffCartridges", 99)) {
            flaresLeft = saved.getInt("FlareCartridges").coerceIn(0, AircraftCartridges.MAX_COUNT)
            chaffLeft = saved.getInt("ChaffCartridges").coerceIn(0, AircraftCartridges.MAX_COUNT)
        }
    }

    companion object {
        const val CHAFF_INPUT_BIT: Int = 512
        const val DECOY_INPUT_BIT: Int = 64
        const val CYCLE_PROGRAM_ACTION: String = "superbwarfare:cycle_cm_program"
        const val LEVEL_REFRESH_TICKS: Int = 10
        const val SIGNATURE_REFRESH_TICKS: Int = 20
        const val HELI_ROTOR_DOPPLER_FLOOR: Double = 0.3
        private const val SALVO_SPACING_TICKS: Long = 3L
        private const val PERIODIC_INTERVAL_TICKS: Long = 10L
        private const val PERIODIC_DURATION_TICKS: Long = 80L
        private const val MAX_RWR_SYNC_THREATS: Int = 24
        private val legacyFlares: AircraftCountermeasureDefinition = AircraftCountermeasureDefinition(flares = true)

        fun ejectionLocalDirection(local: Vec3, index: Int): Vec3 {
            val side = if (abs(local.x) > 1.0E-4) sign(local.x) else if (index == 0) 1.0 else -1.0
            return Vec3(side, -0.25, -0.35).normalize()
        }

        fun hasUnlimitedSupply(vehicle: VehicleEntity, pilot: Player?): Boolean {
            return InventoryTool.hasCreativeAmmoBoxForVehicle(vehicle) ||
                (pilot != null && InventoryTool.hasCreativeAmmoBox(pilot))
        }

        fun isAircraft(vehicle: VehicleEntity): Boolean {
            return vehicle.vehicleType === VehicleType.AIRPLANE ||
                vehicle.vehicleType === VehicleType.HELICOPTER ||
                vehicle.isFixedWingFlightVehicle
        }

        fun definition(vehicle: VehicleEntity): AircraftCountermeasureDefinition? {
            if (!isAircraft(vehicle)) return null
            val data = vehicle.computed()
            return data.countermeasures ?: if (data.hasDecoy) legacyFlares else null
        }
    }

    enum class Program(val code: Int, val shortLabel: String, val displayName: String) {
        SINGLE(0, "1x", "Single"),
        SALVO_3(1, "3x", "Salvo 3"),
        PERIODIC_AUTO(2, "AUTO", "Periodic Auto"),
        MIXED_FLARE_CHAFF(3, "F+C", "Mixed Flare+Chaff");

        fun next(): Program = fromCode((code + 1) and 3)

        companion object {
            fun fromCode(code: Int): Program {
                return entries.firstOrNull { it.code == (code and 3) } ?: SINGLE
            }
        }
    }

    private data class ToneSpec(val sound: SoundEvent, val volume: Float, val pitch: Float, val cadence: Long)
}
