package com.atsuishio.superbwarfare.api.weapon

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SoundInfo
import com.atsuishio.superbwarfare.data.gun.value.ReloadState
import com.atsuishio.superbwarfare.diagnostics.VehicleWeaponAudioDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.receive.VehicleReloadSoundMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraftforge.event.level.LevelEvent.Unload
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.network.PacketDistributor
import java.util.UUID

@EventBusSubscriber
object VehicleReloadAudio {
    private const val VEHICLE_RELOAD_SOUND_TTL_TICKS: Long = 512L
    private const val MAX_VEHICLE_RELOAD_SOUND_KEYS: Int = 512
    private val vehicleReloadSoundCycles = LinkedHashMap<VehicleReloadSoundKey, VehicleReloadSoundCycle>(64, 0.75F, true)
    private var lastPruneTick: Long = Long.MIN_VALUE
    private const val SAME_CLIP_WINDOW_TICKS: Int = 40
    private val recentClips = HashMap<SameClipKey, Long>()

    private fun vehicleReloadSoundKey(vehicle: VehicleEntity, data: GunData): VehicleReloadSoundKey? {
        val weaponIdentity = data.vehicleWeaponIdentity?.takeIf { it.isNotBlank() } ?: return null
        val reloadRevision = data.reload.soundCycleRevision()
        if (reloadRevision <= 0) return null
        return VehicleReloadSoundKey(vehicle.level(), vehicle.uuid, weaponIdentity, reloadRevision)
    }

    private fun pruneVehicleReloadSoundCycles(gameTime: Long) {
        if (lastPruneTick == gameTime && vehicleReloadSoundCycles.size <= MAX_VEHICLE_RELOAD_SOUND_KEYS) {
            return
        }
        lastPruneTick = gameTime

        val stale = vehicleReloadSoundCycles.entries.iterator()
        while (stale.hasNext()) {
            val entry = stale.next()
            if (entry.key.level.gameTime - entry.value.lastSeenGameTime > VEHICLE_RELOAD_SOUND_TTL_TICKS) {
                stopVehicleReloadSoundCycle(entry.key, entry.value, "cycle_ttl_expired")
                stale.remove()
            }
        }

        while (vehicleReloadSoundCycles.size > MAX_VEHICLE_RELOAD_SOUND_KEYS) {
            val oldest = vehicleReloadSoundCycles.entries.iterator()
            if (!oldest.hasNext()) break
            val entry = oldest.next()
            stopVehicleReloadSoundCycle(entry.key, entry.value, "cycle_capacity_evicted")
            oldest.remove()
        }
    }

    fun begin(vehicle: VehicleEntity, data: GunData, gameTime: Long) {
        if (vehicle.level().isClientSide || !owns(vehicle, data)) return
        val key = vehicleReloadSoundKey(vehicle, data) ?: return

        val obsolete = vehicleReloadSoundCycles.entries.iterator()
        while (obsolete.hasNext()) {
            val entry = obsolete.next()
            if (entry.key.level === key.level &&
                entry.key.vehicleUuid == key.vehicleUuid &&
                entry.key.weaponIdentity == key.weaponIdentity &&
                entry.key != key
            ) {
                stopVehicleReloadSoundCycle(entry.key, entry.value, "reload_revision_replaced")
                obsolete.remove()
            }
        }

        val cycle = vehicleReloadSoundCycles.getOrPut(key) {
            VehicleReloadSoundCycle(lastSeenGameTime = gameTime, lastRemainingTicks = data.reload.time())
        }
        cycle.lastSeenGameTime = gameTime
        pruneVehicleReloadSoundCycles(gameTime)
    }

    fun finish(vehicle: VehicleEntity, data: GunData) {
        val key = vehicleReloadSoundKey(vehicle, data) ?: return
        val cycle = vehicleReloadSoundCycles[key] ?: return
        cycle.retire()
        stopVehicleReloadSoundCycle(key, cycle, "authoritative_reload_complete")
    }

    private fun stopVehicleReloadSoundCycle(
        key: VehicleReloadSoundKey,
        cycle: VehicleReloadSoundCycle,
        reason: String
    ) {
        if (!cycle.emitted || cycle.stopSent) return
        val sound = cycle.emittedSound ?: return
        cycle.stopSent = true

        val serverLevel = key.level as? ServerLevel ?: return
        val listeners = cycle.listenerUuids.toList()
        cycle.listenerUuids.clear()

        for (listenerUuid in listeners) {
            val player = serverLevel.server.playerList.getPlayer(listenerUuid)
            if (player != null) {
                sendStop(player, key, cycle, sound)
            }
        }

        val vehicle = serverLevel.getEntity(key.vehicleUuid) as? VehicleEntity ?: return
        val gunData = vehicle.getGunData(key.weaponIdentity)
        val controller = vehicle.controllingPassenger
        VehicleWeaponAudioDiagnostics.recordServer(
            vehicle,
            controller,
            gunData,
            "TYPED_VEHICLE_RELOAD_STOP",
            VehicleWeaponAudioDiagnostics.Disposition.AUTHORITATIVE_STOP,
            sound,
            "reason=$reason listeners=${listeners.size} reload_ticks=${cycle.reloadDurationTicks} clip_ticks=${cycle.clipDurationTicks}"
        )
    }

    private fun sendStop(
        listener: ServerPlayer,
        key: VehicleReloadSoundKey,
        cycle: VehicleReloadSoundCycle,
        sound: SoundEvent
    ) {
        val target = PacketDistributor.PLAYER.with { listener }
        MinecraftUtil.sendPacketTo(
            target,
            VehicleReloadSoundMessage(
                cycle.playbackId,
                key.level.dimension().location(),
                -1,
                key.vehicleUuid,
                key.weaponIdentity,
                key.reloadRevision,
                sound.location,
                0,
                cycle.localOnly,
                true
            )
        )
    }

    @SubscribeEvent
    fun unload(event: Unload) {
        val iterator = vehicleReloadSoundCycles.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.key.level === event.level) {
                stopVehicleReloadSoundCycle(entry.key, entry.value, "level_unloaded")
                iterator.remove()
            }
        }
    }

    @JvmOverloads
    @JvmStatic
    fun cancel(vehicle: VehicleEntity, weaponIdentity: String? = null, reason: String = "vehicle_context_cancelled") {
        if (vehicle.level().isClientSide) return
        for (entry in vehicleReloadSoundCycles.entries) {
            if (entry.key.level === vehicle.level() &&
                entry.key.vehicleUuid == vehicle.uuid &&
                (weaponIdentity == null || entry.key.weaponIdentity == weaponIdentity)
            ) {
                entry.value.retire()
                stopVehicleReloadSoundCycle(entry.key, entry.value, reason)
            }
        }
    }

    @JvmStatic
    fun detachListener(vehicle: VehicleEntity, listenerUuid: UUID, reason: String = "listener_detached") {
        if (vehicle.level().isClientSide) return
        val serverLevel = vehicle.level() as? ServerLevel ?: return

        for ((key, cycle) in vehicleReloadSoundCycles.entries) {
            if (key.level === vehicle.level() &&
                key.vehicleUuid == vehicle.uuid &&
                cycle.localOnly &&
                cycle.emitted &&
                !cycle.stopSent &&
                cycle.listenerUuids.remove(listenerUuid)
            ) {
                val sound = cycle.emittedSound ?: continue
                serverLevel.server.playerList.getPlayer(listenerUuid)?.let { player ->
                    sendStop(player, key, cycle, sound)
                }
                VehicleWeaponAudioDiagnostics.recordServer(
                    vehicle,
                    vehicle.controllingPassenger,
                    vehicle.getGunData(key.weaponIdentity),
                    "TYPED_VEHICLE_RELOAD_STOP",
                    VehicleWeaponAudioDiagnostics.Disposition.AUTHORITATIVE_STOP,
                    sound,
                    "reason=$reason listener=$listenerUuid"
                )
            }
        }
    }

    fun reconcile(vehicle: VehicleEntity, data: GunData, gameTime: Long) {
        val key = vehicleReloadSoundKey(vehicle, data) ?: return
        val cycle = vehicleReloadSoundCycles[key] ?: return
        if (cycle.retired) return

        val reason = cycle.observe(data.reload.time(), data.reloading(), gameTime)
        if (reason != null) {
            stopVehicleReloadSoundCycle(key, cycle, reason)
        } else {
            pruneVehicleReloadSoundCycles(gameTime)
        }
    }

    private fun retainVehicleReloadSoundEmission(
        vehicle: VehicleEntity,
        data: GunData,
        sound: SoundEvent,
        listeners: Collection<ServerPlayer>,
        reloadDurationTicks: Int,
        clipDurationTicks: Int,
        localOnly: Boolean
    ) {
        val key = vehicleReloadSoundKey(vehicle, data) ?: return
        val cycle = vehicleReloadSoundCycles[key] ?: return
        cycle.emittedSound = sound
        cycle.listenerUuids.clear()
        cycle.listenerUuids.addAll(listeners.map { it.uuid })
        cycle.reloadDurationTicks = reloadDurationTicks
        cycle.clipDurationTicks = clipDurationTicks
        cycle.lastRemainingTicks = data.reload.time()
        cycle.localOnly = localOnly
    }

    private fun claimVehicleReloadSound(
        vehicle: VehicleEntity,
        data: GunData,
        gameTime: Long
    ): VehicleReloadSoundClaim {
        val key = vehicleReloadSoundKey(vehicle, data) ?: return VehicleReloadSoundClaim.INVALID_KEY
        pruneVehicleReloadSoundCycles(gameTime)
        val cycle = vehicleReloadSoundCycles[key] ?: return VehicleReloadSoundClaim.NO_ACTIVE_CYCLE
        if (cycle.retired) return VehicleReloadSoundClaim.NO_ACTIVE_CYCLE
        cycle.lastSeenGameTime = gameTime
        if (cycle.emitted) return VehicleReloadSoundClaim.DUPLICATE
        return if (cycle.claim()) VehicleReloadSoundClaim.CLAIMED else VehicleReloadSoundClaim.NO_ACTIVE_CYCLE
    }

    private fun isConfiguredVehicleReloadSound(sound: SoundEvent): Boolean {
        return sound.location != SoundEvents.EMPTY.location
    }

    fun tick(vehicle: VehicleEntity, data: GunData) {
        if (vehicle.level().isClientSide || !data.reloading()) return
        val key = vehicleReloadSoundKey(vehicle, data) ?: return
        val cycle = vehicleReloadSoundCycles[key] ?: return
        if (cycle.emitted || cycle.retired) return

        val soundInfo = data.get(GunProp.SOUND_INFO)
        val reloadDuration = data.reload.total().takeIf { it > 0 } ?: if (data.reload.state() === ReloadState.NORMAL_RELOADING) {
            data.get(GunProp.NORMAL_RELOAD_TIME)
        } else {
            data.get(GunProp.EMPTY_RELOAD_TIME)
        }
        val countdown = VehicleReloadSoundTiming.countdownFor(
            reloadDuration,
            soundInfo.vehicleReloadClipDurationTicks,
            soundInfo.vehicleReloadSoundTime,
            if (data.item.isOpenBolt(data)) 1 else 2
        )
        val remaining = data.reload.time()
        if (remaining in 3..countdown) {
            emit(vehicle, data, soundInfo, reloadDuration)
        }
    }

    private fun hasConfiguredVehicleReloadSound(soundInfo: SoundInfo): Boolean {
        return isConfiguredVehicleReloadSound(soundInfo.vehicleReload) ||
            isConfiguredVehicleReloadSound(soundInfo.vehicleReload3p)
    }

    fun owns(shooter: Entity?, data: GunData): Boolean {
        return (shooter is VehicleEntity || shooter?.vehicle is VehicleEntity) &&
            !data.vehicleWeaponIdentity.isNullOrBlank() &&
            hasConfiguredVehicleReloadSound(data.get(GunProp.SOUND_INFO))
    }

    fun recordFallbackSuppressed(shooter: Entity?, data: GunData, channel: String, sound: SoundEvent?) {
        val vehicle = (shooter as? VehicleEntity) ?: (shooter?.vehicle as? VehicleEntity) ?: return
        val operator = (shooter as? net.minecraft.world.entity.LivingEntity) ?: vehicle.controllingPassenger
        VehicleWeaponAudioDiagnostics.recordServer(
            vehicle,
            operator,
            data,
            channel,
            VehicleWeaponAudioDiagnostics.Disposition.FALLBACK_SUPPRESSED,
            sound,
            "typed_vehicle_reload_owner=true"
        )
    }

    fun recordNativePlayed(shooter: ServerPlayer, data: GunData, channel: String, sound: SoundEvent) {
        val vehicle = shooter.vehicle as? VehicleEntity ?: return
        VehicleWeaponAudioDiagnostics.recordServer(
            vehicle,
            shooter,
            data,
            channel,
            VehicleWeaponAudioDiagnostics.Disposition.PLAYED,
            sound,
            "typed_vehicle_reload_owner=false"
        )
    }

    @JvmStatic
    fun operatorListeners(vehicle: VehicleEntity, weaponIdentity: String): List<ServerPlayer> {
        val matching = vehicle.passengers
            .filterIsInstance<ServerPlayer>()
            .filter { player ->
                val seat = vehicle.getSeatIndex(player)
                seat >= 0 && vehicle.getWeaponIds(seat).contains(weaponIdentity)
            }
        return matching.ifEmpty { listOfNotNull(vehicle.controllingPassenger as? ServerPlayer) }
    }

    @JvmOverloads
    @JvmStatic
    fun playOperatorCue(operator: Entity?, sound: SoundEvent?, volume: Float = 1.0F, pitch: Float = 1.0F) {
        val player = operator as? ServerPlayer ?: return
        if (sound != null && sound.location != SoundEvents.EMPTY.location) {
            player.playNotifySound(sound, SoundSource.PLAYERS, volume, pitch)
        }
    }

    private fun emit(vehicle: VehicleEntity, data: GunData, soundInfo: SoundInfo, reloadDurationTicks: Int) {
        val local = soundInfo.vehicleReload
        val remote = soundInfo.vehicleReload3p
        val hasLocal = isConfiguredVehicleReloadSound(local)
        val hasRemote = isConfiguredVehicleReloadSound(remote)
        val controller = vehicle.controllingPassenger

        if (!hasLocal && !hasRemote) {
            VehicleWeaponAudioDiagnostics.recordServer(
                vehicle,
                controller,
                data,
                "TYPED_VEHICLE_RELOAD",
                VehicleWeaponAudioDiagnostics.Disposition.NO_SOUND_CONFIGURED
            )
            return
        }

        val selectedSound = if (hasLocal) local else remote
        val claim = claimVehicleReloadSound(vehicle, data, vehicle.level().gameTime)
        when (claim) {
            VehicleReloadSoundClaim.CLAIMED -> {
                val key = vehicleReloadSoundKey(vehicle, data) ?: return
                val cycle = vehicleReloadSoundCycles[key] ?: return
                val gameTime = vehicle.level().gameTime
                val clipTicks = soundInfo.vehicleReloadClipDurationTicks.takeIf { it > 0 } ?: SAME_CLIP_WINDOW_TICKS
                val listeners = operatorListeners(vehicle, key.weaponIdentity).filter { player ->
                    val clipKey = SameClipKey(vehicle.uuid, player.uuid, selectedSound.location.toString())
                    val last = recentClips[clipKey]
                    if (last != null && gameTime - last in 0 until clipTicks) {
                        false
                    } else {
                        recentClips[clipKey] = gameTime
                        true
                    }
                }
                if (recentClips.size > 256) {
                    recentClips.entries.removeIf { gameTime - it.value > 1200L }
                }

                retainVehicleReloadSoundEmission(
                    vehicle,
                    data,
                    selectedSound,
                    listeners,
                    reloadDurationTicks,
                    soundInfo.vehicleReloadClipDurationTicks,
                    true
                )
                VehicleWeaponAudioDiagnostics.recordServer(
                    vehicle,
                    controller,
                    data,
                    "TYPED_VEHICLE_RELOAD_LOCAL",
                    VehicleWeaponAudioDiagnostics.Disposition.PLAYED,
                    selectedSound,
                    "cycle=${cycle.playbackId} listener_count=${listeners.size}"
                )
                if (listeners.isEmpty()) return

                val message = VehicleReloadSoundMessage(
                    cycle.playbackId,
                    vehicle.level().dimension().location(),
                    vehicle.id,
                    vehicle.uuid,
                    key.weaponIdentity,
                    key.reloadRevision,
                    selectedSound.location,
                    VehicleReloadSoundTiming.ticksUntilCompletion(data.reload.time()).coerceIn(1, 1200),
                    true,
                    false
                )
                for (listener in listeners) {
                    MinecraftUtil.sendPacketTo(PacketDistributor.PLAYER.with { listener }, message)
                }
            }
            VehicleReloadSoundClaim.DUPLICATE -> {
                VehicleWeaponAudioDiagnostics.recordServer(
                    vehicle,
                    controller,
                    data,
                    "TYPED_VEHICLE_RELOAD_LOCAL",
                    VehicleWeaponAudioDiagnostics.Disposition.DUPLICATE_SUPPRESSED,
                    selectedSound,
                    "claim=${claim.name}"
                )
            }
            else -> {
                VehicleWeaponAudioDiagnostics.recordServer(
                    vehicle,
                    controller,
                    data,
                    "TYPED_VEHICLE_RELOAD_LOCAL",
                    VehicleWeaponAudioDiagnostics.Disposition.CLAIM_REJECTED,
                    selectedSound,
                    "claim=${claim.name}"
                )
            }
        }
    }

    private data class SameClipKey(val vehicle: UUID, val listener: UUID, val sound: String)

    private enum class VehicleReloadSoundClaim {
        CLAIMED,
        DUPLICATE,
        INVALID_KEY,
        NO_ACTIVE_CYCLE
    }

    internal class VehicleReloadSoundCycle(
        var lastSeenGameTime: Long,
        val playbackId: UUID = UUID.randomUUID(),
        var emittedSound: SoundEvent? = null,
        val listenerUuids: LinkedHashSet<UUID> = LinkedHashSet(),
        var reloadDurationTicks: Int = 0,
        var clipDurationTicks: Int = 0,
        var lastRemainingTicks: Int = Int.MAX_VALUE,
        var localOnly: Boolean = false,
        var stopSent: Boolean = false
    ) {
        var emitted: Boolean = false
            private set

        var retired: Boolean = false
            private set

        fun claim(): Boolean {
            if (!emitted && !retired) {
                emitted = true
                return true
            }
            return false
        }

        fun retire() {
            retired = true
        }

        fun observe(remaining: Int, reloading: Boolean, gameTime: Long): String? {
            if (retired) return null
            val reason = if (reloading && remaining > 0) {
                if (lastRemainingTicks == Int.MAX_VALUE || (remaining <= lastRemainingTicks && remaining >= lastRemainingTicks - 1)) {
                    null
                } else {
                    "reload_timer_discontinuity"
                }
            } else {
                "reload_cancelled_or_reset"
            }
            if (reason != null) {
                retire()
            } else {
                lastRemainingTicks = remaining
                lastSeenGameTime = gameTime
            }
            return reason
        }
    }

    private data class VehicleReloadSoundKey(
        val level: Level,
        val vehicleUuid: UUID,
        val weaponIdentity: String,
        val reloadRevision: Int
    )
}
