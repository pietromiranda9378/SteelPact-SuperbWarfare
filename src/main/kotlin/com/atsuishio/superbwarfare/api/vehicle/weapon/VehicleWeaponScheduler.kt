package com.atsuishio.superbwarfare.api.vehicle.weapon

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason
import com.atsuishio.superbwarfare.api.weapon.ShotResult
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.phys.Vec3
import java.util.ArrayDeque
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

class VehicleWeaponScheduler(private val vehicle: VehicleEntity) {
    private val triggerIntents = VehicleWeaponTriggerIntents<TriggerIntent, ResolvedVehicleWeaponSchedule>(
        currentSeat = { uuid -> findPassenger(uuid)?.let { vehicle.getSeatIndex(it) } },
        resolve = { uuid, slot ->
            findPassenger(uuid)?.let { controller ->
                when (slot) {
                    VehicleWeaponSlot.PRIMARY -> VehicleWeaponScheduleProviders.resolve(vehicle, controller)
                    VehicleWeaponSlot.SECONDARY -> resolveSecondary(controller)
                }
            }
        }
    )
    private val states = LinkedHashMap<String, RuntimeState>()
    private val activeTriggers = LinkedHashMap<ScheduleKey, ActiveTrigger>()
    private val lastSeatHoldTicks = HashMap<ScheduleKey, Int>()
    private val lastAcceptedTickByWeapon = HashMap<String, Int>()
    private val snapshotBuffer = ArrayList<VehicleWeaponScheduleSnapshot>()
    private var executingSchedule: ResolvedVehicleWeaponSchedule? = null
    private var lastSyncedPayload = ""
    private var clientPayload = ""
    private var clientSnapshots: List<VehicleWeaponScheduleSnapshot> = emptyList()

    fun hasSchedule(controller: LivingEntity): Boolean = VehicleWeaponScheduleProviders.hasSchedule(vehicle, controller)

    fun updateTrigger(controller: LivingEntity, held: Boolean, targetEntityUuid: UUID?, targetPos: Vec3?): Boolean {
        val resolved = VehicleWeaponScheduleProviders.resolve(vehicle, controller)
        if (!held) {
            triggerIntents.release(VehicleWeaponSlot.PRIMARY, controller.uuid)
            releaseIntentEdge(controller, resolved?.selection, VehicleWeaponSlot.PRIMARY)
            return true
        }
        if (resolved == null) {
            triggerIntents.release(VehicleWeaponSlot.PRIMARY, controller.uuid)
            VehicleWeaponShotDiagnostics.recordBoundary(
                vehicle,
                controller,
                vehicle.getGunName(vehicle.getSeatIndex(controller)) ?: "<selected>",
                VehicleWeaponShotDiagnostics.Boundary.SCHEDULER,
                "NO_RESOLVED_SELECTION"
            )
            VehicleWeaponShotDiagnostics.record(
                vehicle,
                controller,
                "<selected>",
                ShotResult.rejected(ShotRejectionReason.NO_WEAPON)
            )
            return false
        }
        triggerIntents.retain(
            VehicleWeaponSlot.PRIMARY,
            controller.uuid,
            vehicle.getSeatIndex(controller),
            TriggerIntent(targetEntityUuid, targetPos)
        )
        return true
    }

    fun updateSecondaryTrigger(controller: LivingEntity, held: Boolean): Boolean {
        val resolved = resolveSecondary(controller)
        if (!held) {
            triggerIntents.release(VehicleWeaponSlot.SECONDARY, controller.uuid)
            releaseIntentEdge(controller, resolved?.selection, VehicleWeaponSlot.SECONDARY)
            return true
        }
        if (resolved == null) {
            triggerIntents.release(VehicleWeaponSlot.SECONDARY, controller.uuid)
            VehicleWeaponShotDiagnostics.recordBoundary(
                vehicle,
                controller,
                vehicle.getGunName(vehicle.getSeatIndex(controller)) ?: "<secondary>",
                VehicleWeaponShotDiagnostics.Boundary.SCHEDULER,
                "NO_RESOLVED_SECONDARY"
            )
            VehicleWeaponShotDiagnostics.record(
                vehicle,
                controller,
                "<secondary>",
                ShotResult.rejected(ShotRejectionReason.NO_WEAPON)
            )
            return false
        }
        triggerIntents.retain(
            VehicleWeaponSlot.SECONDARY,
            controller.uuid,
            vehicle.getSeatIndex(controller),
            TriggerIntent(null, null)
        )
        return true
    }

    private fun releaseIntentEdge(controller: LivingEntity, selection: VehicleWeaponSelection?, slot: VehicleWeaponSlot) {
        if (selection != null) {
            releaseUnlessHeld(physicalWeapon(selection.scheduleKey()))
        }
        for ((key, trigger) in activeTriggers) {
            if (trigger.slot === slot && trigger.origin.controller.uuid == controller.uuid) {
                releaseUnlessHeld(physicalWeapon(key))
            }
        }
    }

    private fun releaseUnlessHeld(weapon: String) {
        val stillHeld = triggerIntents.anyHolding { anchor, slot ->
            VehicleFixedGunBanks.expand(anchor, slot === VehicleWeaponSlot.PRIMARY)
                ?.any { it.selection.weaponName == weapon } == true
        }
        if (!stillHeld) {
            states[weapon]?.releaseEdge()
        }
    }

    fun tick() {
        if (vehicle.level().isClientSide) return
        val tick = vehicle.tickCount
        refreshActiveTriggers()
        for (key in activeTriggers.keys) {
            lastSeatHoldTicks[key] = tick
        }
        lastSeatHoldTicks.entries.removeIf { (key, heldTick) ->
            tick - heldTick > SEAT_HOLD_MEMORY_TICKS || vehicle.getGunName(key.seatIndex, key.weaponIndex) != key.weaponName
        }

        if (activeTriggers.isEmpty() && states.values.all { it.isStableIdle() }) {
            if (states.keys.removeAll { vehicle.getGunData(it) == null }) {
                syncSnapshots()
            }
            return
        }

        val heldWeapons = activeTriggers.keys.mapTo(HashSet()) { physicalWeapon(it) }
        for ((weapon, state) in states) {
            state.tick(tick, weapon in heldWeapons)
        }

        val fired = HashSet<String>()
        for ((key, trigger) in activeTriggers) {
            if (admitsSharedAttempt(fired, key)) {
                processTrigger(key, trigger, tick, fired)
            }
        }
        syncSnapshots()
    }

    fun holdsCurrentWeapon(seatIndex: Int, weaponIndex: Int): Boolean {
        if (vehicle.level().isClientSide || seatIndex < 0 || weaponIndex < 0) return false
        val controller = vehicle.getNthEntity(seatIndex) as? LivingEntity ?: return false
        val name = vehicle.getGunName(seatIndex, weaponIndex) ?: return false
        return triggerIntents.holds(controller.uuid, seatIndex) { anchor, slot ->
            VehicleFixedGunBanks.expand(anchor, slot === VehicleWeaponSlot.PRIMARY)
                ?.any {
                    it.selection.seatIndex == seatIndex &&
                        it.selection.weaponIndex == weaponIndex &&
                        it.selection.weaponName == name
                } == true
        }
    }

    fun isWeaponTriggerActive(weaponName: String): Boolean {
        return !vehicle.level().isClientSide && triggerIntents.anyHolding { anchor, slot ->
            VehicleFixedGunBanks.expand(anchor, slot === VehicleWeaponSlot.PRIMARY)
                ?.any { physicalWeapon(it.selection.scheduleKey()) == weaponName } == true
        }
    }

    fun firedWeaponThisTick(weaponName: String): Boolean {
        return !vehicle.level().isClientSide && lastAcceptedTickByWeapon[weaponName] == vehicle.tickCount
    }

    private fun refreshActiveTriggers() {
        activeTriggers.clear()
        for (slot in VehicleWeaponSlot.entries) {
            triggerIntents.refresh(
                slot,
                unresolved = { uuid ->
                    val controller = findPassenger(uuid) ?: return@refresh
                    VehicleWeaponShotDiagnostics.recordBoundary(
                        vehicle,
                        controller,
                        vehicle.getGunName(vehicle.getSeatIndex(controller))
                            ?: if (slot === VehicleWeaponSlot.PRIMARY) "<selected>" else "<secondary>",
                        VehicleWeaponShotDiagnostics.Boundary.SCHEDULER,
                        if (slot === VehicleWeaponSlot.PRIMARY) "NO_RESOLVED_SELECTION" else "NO_RESOLVED_SECONDARY"
                    )
                    VehicleWeaponShotDiagnostics.record(
                        vehicle,
                        controller,
                        if (slot === VehicleWeaponSlot.PRIMARY) "<selected>" else "<secondary>",
                        ShotResult.rejected(ShotRejectionReason.NO_WEAPON)
                    )
                },
                activate = ::activate
            )
        }
    }

    private fun activate(anchor: ResolvedVehicleWeaponSchedule, intent: TriggerIntent, slot: VehicleWeaponSlot): Boolean {
        var refusal = ""
        val expanded = VehicleFixedGunBanks.expand(anchor, slot === VehicleWeaponSlot.PRIMARY) { refusal = it }
        if (expanded == null) {
            VehicleWeaponShotDiagnostics.recordBoundary(
                vehicle,
                anchor.selection.controller,
                anchor.selection.weaponName,
                VehicleWeaponShotDiagnostics.Boundary.SCHEDULER,
                "INVALID_FIXED_GUN_BANK: $refusal"
            )
            warnRefusedBank(anchor.selection, refusal)
            return false
        }
        val origin = anchor.selection
        val definition = vehicle.computed()
        val fixedBank = VehicleFixedGunBanks.bankSnapshot(origin)
        for (resolved in expanded) {
            val key = resolved.selection.scheduleKey()
            if (!activeTriggers.containsKey(key)) {
                activeTriggers[key] = ActiveTrigger(resolved, intent, origin, slot, definition, fixedBank)
                val weapon = physicalWeapon(key)
                val state = states[weapon]
                if (state == null) {
                    states[weapon] = RuntimeState(resolved.profile)
                } else if (!state.matches(resolved.profile)) {
                    state.retarget(resolved.profile)
                }
            }
        }
        return true
    }

    private fun warnRefusedBank(selection: VehicleWeaponSelection, reason: String) {
        val type = EntityType.getKey(vehicle.type)
        if (refusedBanks.add("$type/${selection.seatIndex}/${selection.weaponName}/$reason")) {
            Mod.LOGGER.warn(
                "Fixed gun bank of {} seat {} weapon {} cannot fire: {}",
                type,
                selection.seatIndex,
                selection.weaponName,
                reason
            )
        }
    }

    private fun isCurrent(trigger: ActiveTrigger): Boolean {
        val selection = trigger.resolved.selection
        val controller = selection.controller
        val origin = trigger.origin
        if (!controller.isAlive ||
            controller.vehicle !== vehicle ||
            vehicle.getSeatIndex(controller) != origin.seatIndex ||
            vehicle.computed() !== trigger.definition ||
            vehicle.getGunName(selection.seatIndex, selection.weaponIndex) != selection.weaponName
        ) {
            return false
        }
        val selected = when (trigger.slot) {
            VehicleWeaponSlot.PRIMARY -> vehicle.getSelectedWeapon(origin.seatIndex)
            VehicleWeaponSlot.SECONDARY -> vehicle.getSecondaryWeaponIndex(origin.seatIndex)
        }
        if (selected != origin.weaponIndex || vehicle.getGunName(origin.seatIndex, origin.weaponIndex) != origin.weaponName) {
            return false
        }
        val bank = trigger.fixedBank ?: return selection.weaponIndex == origin.weaponIndex
        if (VehicleFixedGunBanks.bankSnapshot(origin) == bank && selection.weaponName in bank) {
            return VehicleFixedGunBanks.permitsEvent(selection, trigger.resolved.profile)
        }
        return false
    }

    private fun processTrigger(key: ScheduleKey, trigger: ActiveTrigger, tick: Int, fired: MutableSet<String>) {
        val state = states[physicalWeapon(key)] ?: return
        val maxEvents = trigger.resolved.profile.maxCatchUpEvents
        for (i in 0 until maxEvents) {
            if (!state.canAttempt()) {
                fired.add(physicalWeapon(key))
                return
            }
            state.consumeCredit()
            val result = execute(trigger)
            if (!result.isAccepted) {
                state.recordRejected(result)
                if (result.reason != ShotRejectionReason.NO_WEAPON) {
                    fired.add(physicalWeapon(key))
                }
                return
            }
            fired.add(physicalWeapon(key))
            notifyAcceptedShot(trigger, result, state, key, tick)
        }
    }

    private fun notifyAcceptedShot(
        trigger: ActiveTrigger,
        result: ShotResult,
        state: RuntimeState,
        key: ScheduleKey,
        tick: Int,
    ) {
        lastAcceptedTickByWeapon[physicalWeapon(key)] = tick
        val scheduledSoundDue = state.recordAccepted(tick)
        val snapshot = state.snapshot(key)
        try {
            trigger.resolved.provider.onAcceptedShot(
                trigger.resolved.selection,
                result,
                snapshot,
                scheduledSoundDue,
                trigger.resolved.profile.soundPitch(snapshot.heatFraction)
            )
        } catch (e: RuntimeException) {
            Mod.LOGGER.warn(
                "Vehicle weapon schedule provider {} failed after accepted shot on entity {}",
                trigger.resolved.providerId,
                vehicle.id,
                e
            )
        }
    }

    fun shouldEmitNativeSound(): Boolean = executingSchedule?.profile?.emitNativeSound ?: true

    fun executingEventRpm(weapon: String): Int? {
        return executingSchedule?.takeIf { it.selection.weaponName == weapon }?.profile?.eventRpm
    }

    fun permitsDirectAttempt(controller: LivingEntity): Boolean {
        return executingSchedule != null || !hasSchedule(controller)
    }

    fun snapshot(seatIndex: Int, weaponIndex: Int): VehicleWeaponScheduleSnapshot? {
        val name = vehicle.getGunName(seatIndex, weaponIndex) ?: return null
        val key = ScheduleKey(seatIndex, weaponIndex, name)
        return states[physicalWeapon(key)]?.snapshot(key, seatHolds(key))
    }

    private fun seatHolds(key: ScheduleKey): Boolean {
        if (activeTriggers.containsKey(key)) return true
        val state = states[physicalWeapon(key)] ?: return false
        return heldWithinGrace(lastSeatHoldTicks[key], vehicle.tickCount, state.releaseGraceTicks())
    }

    fun clientSnapshot(payload: String, seatIndex: Int, weaponIndex: Int): VehicleWeaponScheduleSnapshot? {
        if (payload != clientPayload) {
            clientPayload = payload
            clientSnapshots = VehicleWeaponScheduleSnapshots.decode(payload)
        }
        return clientSnapshots.firstOrNull { it.seatIndex == seatIndex && it.weaponIndex == weaponIndex }
    }

    private fun execute(trigger: ActiveTrigger): ShotResult {
        if (!isCurrent(trigger)) {
            val selection = trigger.resolved.selection
            VehicleWeaponShotDiagnostics.recordBoundary(
                vehicle,
                selection.controller,
                selection.weaponName,
                VehicleWeaponShotDiagnostics.Boundary.SCHEDULER,
                "STALE_OR_UNSUPPORTED_TRIGGER_CONTEXT"
            )
            return ShotResult.rejected(ShotRejectionReason.NO_WEAPON, selection.weaponName)
        }
        val previous = executingSchedule
        executingSchedule = trigger.resolved
        return try {
            val selection = trigger.resolved.selection
            val target = VehicleWeaponTargetValidator.sanitize(
                vehicle,
                selection,
                trigger.intent.targetEntityUuid,
                trigger.intent.targetPos
            )
            AircraftRoundConsolidation.withRequestedWeight(trigger.resolved.profile.roundWeight) {
                if (selection.weaponIndex == vehicle.getSelectedWeapon(selection.seatIndex)) {
                    vehicle.vehicleShootResult(selection.controller, target.entityUuid, target.position)
                } else {
                    vehicle.vehicleShootResult(selection.controller, selection.weaponName, target.entityUuid, target.position)
                }
            }
        } finally {
            executingSchedule = previous
        }
    }

    private fun syncSnapshots() {
        snapshotBuffer.clear()
        val lists = if (states.isEmpty()) {
            emptyList()
        } else {
            List(vehicle.maxPassengers) { seat -> vehicle.getWeaponIds(seat) }
        }
        for ((weapon, state) in states) {
            for (seat in lists.indices) {
                val index = lists[seat].indexOf(weapon)
                if (index >= 0) {
                    val key = ScheduleKey(seat, index, weapon)
                    snapshotBuffer.add(state.snapshot(key, seatHolds(key)))
                }
            }
        }
        val payload = VehicleWeaponScheduleSnapshots.encode(snapshotBuffer)
        if (payload != lastSyncedPayload) {
            lastSyncedPayload = payload
            vehicle.publishWeaponScheduleSnapshots(payload)
        }
    }

    private fun findPassenger(uuid: UUID): LivingEntity? {
        for (passenger in vehicle.passengers) {
            if (passenger is LivingEntity && passenger.uuid == uuid && passenger.isAlive && passenger.vehicle === vehicle) {
                return passenger
            }
        }
        return null
    }

    private fun resolveSecondary(controller: LivingEntity): ResolvedVehicleWeaponSchedule? {
        val index = vehicle.getSecondaryWeaponIndex(vehicle.getSeatIndex(controller)) ?: return null
        return VehicleWeaponScheduleProviders.resolve(vehicle, controller, index)
    }

    private fun VehicleWeaponSelection.scheduleKey(): ScheduleKey = ScheduleKey(seatIndex, weaponIndex, weaponName)

    private data class ActiveTrigger(
        val resolved: ResolvedVehicleWeaponSchedule,
        val intent: TriggerIntent,
        val origin: VehicleWeaponSelection,
        val slot: VehicleWeaponSlot,
        val definition: DefaultVehicleData,
        val fixedBank: List<String>?,
    )

    internal companion object {
        private const val SEAT_HOLD_MEMORY_TICKS = 40
        private val refusedBanks: MutableSet<String> = ConcurrentHashMap.newKeySet()

        internal fun physicalWeapon(key: ScheduleKey): String = key.weaponName

        internal fun admitsSharedAttempt(fired: Set<String>, candidate: ScheduleKey): Boolean {
            return physicalWeapon(candidate) !in fired
        }

        internal fun heldWithinGrace(lastHeldTick: Int?, tick: Int, grace: Int): Boolean {
            return lastHeldTick != null && tick - lastHeldTick <= grace
        }
    }

    internal class RuntimeState(private var profile: VehicleWeaponScheduleProfile) {
        private val recentProjectileTicks = ArrayDeque<Int>()
        private var lastCreditTick = Int.MIN_VALUE
        private var lastTriggerActivityTick = Int.MIN_VALUE
        private var bulletsSinceSound = 0
        private var firstSoundAfterPress = true
        private var rawTriggerHeld = false
        private var triggerHeld = false
        private var shotCredits = 0.0
        private var overheatTicks = 0
        private var acceptedSequence = 0L
        private var acceptedOnCurrentPress = false
        private var lastDecision = "idle"
        private var spinUpStartedAt = Int.MIN_VALUE
        private var spinUpRemaining = profile.spinUpTicks

        fun releaseEdge() {
            rawTriggerHeld = false
            resetSpinUp()
            if (!profile.repeatWhileHeld) {
                releaseTrigger()
                lastTriggerActivityTick = Int.MIN_VALUE
            }
        }

        fun tick(tick: Int, held: Boolean) {
            val continuouslyHeld = held && rawTriggerHeld
            rawTriggerHeld = held
            if (held) {
                lastTriggerActivityTick = tick
            }
            tickOverheatCooldown()
            trimRecentProjectileTicks(tick)
            val wasSpunUp = spinUpRemaining == 0
            updateSpinUp(tick, held && overheatTicks <= 0)
            advanceShotCredits(
                tick,
                continuouslyHeld && overheatTicks <= 0 && spinUpRemaining == 0 && (profile.spinUpTicks == 0 || wasSpunUp)
            )
            if ((held || hasRecentTriggerActivity(tick)) && overheatTicks <= 0) {
                if (!triggerHeld) {
                    firstSoundAfterPress = true
                    acceptedOnCurrentPress = false
                    lastDecision = "pressed"
                }
                triggerHeld = true
            } else {
                decayHeatAfterRelease(tick)
                releaseTrigger()
            }
        }

        fun canAttempt(): Boolean {
            if (!rawTriggerHeld || !triggerHeld) {
                lastDecision = "reject_idle"
                return false
            }
            if (spinUpRemaining > 0) {
                lastDecision = "reject_spin_up"
                return false
            }
            if (shotCredits < 1.0) {
                lastDecision = "reject_cooldown"
                return false
            }
            if (!profile.repeatWhileHeld && acceptedOnCurrentPress) {
                lastDecision = "reject_semi_held"
                return false
            }
            return true
        }

        fun consumeCredit() {
            shotCredits = max(0.0, shotCredits - 1.0)
            lastDecision = "attempt"
        }

        fun recordRejected(result: ShotResult) {
            if (result.reason === ShotRejectionReason.CANNOT_SHOOT) {
                shotCredits = min(1.0, shotCredits + 1.0)
            }
            lastDecision = "reject_${result.reason.name.lowercase(Locale.ROOT)}"
        }

        fun recordAccepted(tick: Int): Boolean {
            acceptedSequence++
            acceptedOnCurrentPress = true
            val firstShot = firstSoundAfterPress
            firstSoundAfterPress = false
            bulletsSinceSound += profile.roundsPerEvent
            recordProjectileHeat(tick)
            if (!firstShot && bulletsSinceSound < profile.soundIntervalProjectiles) {
                return false
            }
            bulletsSinceSound = 0
            return true
        }

        fun snapshot(key: ScheduleKey): VehicleWeaponScheduleSnapshot = snapshot(key, true)

        fun snapshot(key: ScheduleKey, seatHolding: Boolean): VehicleWeaponScheduleSnapshot {
            val heat = heatFraction()
            val held = triggerHeld && seatHolding
            val spinning = triggerHeld && seatHolding && overheatTicks <= 0
            val spinFraction = if (profile.spinUpTicks == 0) {
                1.0
            } else {
                (1.0 - spinUpRemaining.toDouble() / profile.spinUpTicks.toDouble()).coerceIn(0.0, 1.0)
            }
            return VehicleWeaponScheduleSnapshot(
                profileId = profile.id,
                seatIndex = key.seatIndex,
                weaponIndex = key.weaponIndex,
                triggerHeld = held,
                visualStage = if (spinning) (4 * spinFraction).toInt() else -1,
                currentRpm = if (spinning) (profile.bulletRpm * spinFraction).toInt() else 0,
                maxRpm = profile.bulletRpm,
                shotCredits = shotCredits,
                heatFraction = heat,
                overheatTicks = overheatTicks,
                acceptedSequence = acceptedSequence,
                lastDecision = lastDecision
            )
        }

        private fun advanceShotCredits(tick: Int, allowCatchUp: Boolean) {
            if (lastCreditTick == Int.MIN_VALUE) {
                lastCreditTick = tick
                shotCredits = 1.0
                return
            }
            val accrued = shotCredits + max(0, tick - lastCreditTick) * (profile.eventRpm / 1200.0)
            shotCredits = if (!allowCatchUp) {
                min(1.0, accrued)
            } else {
                min(profile.maxCatchUpEvents.toDouble(), floor(accrued)) + (accrued - floor(accrued))
            }
            lastCreditTick = tick
        }

        private fun resetSpinUp() {
            spinUpStartedAt = Int.MIN_VALUE
            spinUpRemaining = profile.spinUpTicks
        }

        private fun updateSpinUp(tick: Int, held: Boolean) {
            if (!held) {
                resetSpinUp()
                return
            }
            if (spinUpStartedAt == Int.MIN_VALUE || tick < spinUpStartedAt) {
                spinUpStartedAt = tick
            }
            spinUpRemaining = max(0, profile.spinUpTicks - max(0, tick - spinUpStartedAt))
        }

        private fun recordProjectileHeat(tick: Int) {
            val policy = profile.heatPolicy ?: return
            trimRecentProjectileTicks(tick)
            repeat(profile.roundsPerEvent) {
                recentProjectileTicks.addLast(tick)
            }
            lastDecision = "accepted"
            if (recentProjectileTicks.size >= policy.projectileLimit) {
                recentProjectileTicks.clear()
                overheatTicks = policy.cooldownTicks
                releaseTrigger()
                lastDecision = "overheat"
            }
        }

        private fun trimRecentProjectileTicks(tick: Int) {
            val policy = profile.heatPolicy ?: return
            while (recentProjectileTicks.isNotEmpty() && tick - recentProjectileTicks.first() > policy.windowTicks) {
                recentProjectileTicks.removeFirst()
            }
        }

        private fun tickOverheatCooldown() {
            if (overheatTicks <= 0) return
            overheatTicks--
            if (overheatTicks <= 0) {
                overheatTicks = 0
                recentProjectileTicks.clear()
                lastTriggerActivityTick = Int.MIN_VALUE
                firstSoundAfterPress = true
                lastDecision = "cooled"
            }
        }

        private fun decayHeatAfterRelease(tick: Int) {
            val policy = profile.heatPolicy ?: return
            if (recentProjectileTicks.isNotEmpty() && !hasRecentTriggerActivity(tick) && tick % policy.releaseDecayTicks == 0) {
                recentProjectileTicks.removeFirst()
            }
        }

        private fun releaseTrigger() {
            if (triggerHeld) {
                lastDecision = "released"
            }
            triggerHeld = false
        }

        private fun heatFraction(): Double {
            if (overheatTicks > 0) return 1.0
            val policy = profile.heatPolicy ?: return 0.0
            return (recentProjectileTicks.size.toDouble() / policy.projectileLimit.toDouble()).coerceIn(0.0, 1.0)
        }

        private fun hasRecentTriggerActivity(tick: Int): Boolean {
            return lastTriggerActivityTick != Int.MIN_VALUE && tick - lastTriggerActivityTick <= profile.releaseGraceTicks
        }

        fun isStableIdle(): Boolean {
            return !rawTriggerHeld && !triggerHeld && overheatTicks == 0 && recentProjectileTicks.isEmpty()
        }

        fun matches(profile: VehicleWeaponScheduleProfile): Boolean = this.profile == profile

        fun releaseGraceTicks(): Int = profile.releaseGraceTicks

        fun retarget(next: VehicleWeaponScheduleProfile) {
            if (next == profile) return
            profile = next
            shotCredits = min(shotCredits, max(1.0, next.maxCatchUpEvents.toDouble()))
        }
    }

    internal data class ScheduleKey(
        val seatIndex: Int,
        val weaponIndex: Int,
        val weaponName: String,
    )

    private data class TriggerIntent(
        val targetEntityUuid: UUID?,
        val targetPos: Vec3?,
    )
}
