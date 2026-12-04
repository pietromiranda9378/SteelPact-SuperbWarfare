package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.client.sound.FastProjectileSoundInstance
import com.atsuishio.superbwarfare.client.sound.HornSoundInstance
import com.atsuishio.superbwarfare.client.sound.SteelCoilMoveSoundInstance
import com.atsuishio.superbwarfare.client.sound.VehicleFireSoundInstance
import com.atsuishio.superbwarfare.client.sound.VehicleLoopSoundProviderRegistry
import com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle
import com.atsuishio.superbwarfare.client.sound.VehicleSoundInstance
import com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController
import com.atsuishio.superbwarfare.entity.living.SteelCoilEntity
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.tools.MinecraftUtil.mc
import net.minecraft.sounds.SoundSource
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn
import java.util.Collections
import java.util.WeakHashMap
import java.util.function.BiConsumer
import java.util.function.Consumer
import java.util.function.Predicate
import kotlin.math.sqrt

@OnlyIn(Dist.CLIENT)
object ModSoundInstances {
    private val flybyPlayed: MutableSet<FastThrowableProjectile> =
        Collections.newSetFromMap(WeakHashMap())

    fun init() {
        VehicleEntity.playTrackSound = Consumer { vehicle ->
            if (vehicle != null) {
                VehicleNativeLoopSoundLifecycle.ensure(vehicle, VehicleNativeLoopSoundLifecycle.Channel.TRACK) {
                    VehicleSoundInstance.TrackSound(vehicle)
                }
            }
        }
        VehicleEntity.playEngineSound = Consumer { vehicle ->
            if (vehicle != null) {
                VehicleNativeLoopSoundLifecycle.ensure(vehicle, VehicleNativeLoopSoundLifecycle.Channel.ENGINE) {
                    VehicleSoundInstance.EngineSound(vehicle)
                }
            }
        }
        VehicleEntity.authoredEngineAudio = Predicate { VehicleAudioController.ownsEngine(it) }
        VehicleEntity.authoredTurretAudio = Predicate { VehicleAudioController.ownsTurret(it) }
        VehicleEntity.tickCustomLoopSound = BiConsumer { vehicle, channel ->
            if (vehicle != null) {
                VehicleLoopSoundProviderRegistry.tickLoop(vehicle, channel)
            }
        }
        VehicleEntity.playSwimSound = Consumer { vehicle ->
            if (vehicle != null) {
                VehicleNativeLoopSoundLifecycle.ensure(vehicle, VehicleNativeLoopSoundLifecycle.Channel.SWIM) {
                    VehicleSoundInstance.SwimSound(vehicle)
                }
            }
        }
        VehicleEntity.playHornSound =
            Consumer { mc.soundManager.play(HornSoundInstance.VehicleHornSound(it)) }
        VehicleEntity.playStukaSound =
            Consumer { mc.soundManager.play(VehicleSoundInstance.StukaSound(it)) }
        VehicleEntity.playHeliCrashSound =
            Consumer { mc.soundManager.play(VehicleSoundInstance.HeliCrashSound(it)) }
        VehicleEntity.playVehicleSkipSound =
            Consumer { mc.soundManager.play(VehicleSoundInstance.SkipSound(it)) }
//        VehicleEntity.playInCarMusic = vehicle -> {
//            if (NetMusicCompatHolder.canPlayMusic(vehicle)) {
//                NetMusicCompatHolder.playMusic(vehicle);
//            } else {
//                mc.soundManager.play(InCarMusicInstance.InCarMusicSound(vehicle));
//            }
//        };
        VehicleEntity.playFireSound =
            Consumer { mc.soundManager.play(VehicleFireSoundInstance.VehicleFireSound(it)) }
        FastThrowableProjectile.playFlySound =
            Consumer { mc.soundManager.play(FastProjectileSoundInstance.FlySound(it)) }
        FastThrowableProjectile.playCoastSound =
            Consumer { mc.soundManager.play(FastProjectileSoundInstance.CoastSound(it)) }
        FastThrowableProjectile.playNearFlySound =
            Consumer { handleNearFlyby(it) }
        SteelCoilEntity.playMoveSound =
            Consumer { mc.soundManager.play(SteelCoilMoveSoundInstance.SteelCoilMoveSound(it)) }
    }

    private fun handleNearFlyby(projectile: FastThrowableProjectile) {
        if (flybyPlayed.contains(projectile)) return
        if (projectile is SmallRocketEntity || projectile is MediumRocketEntity) return
        val player = mc.player ?: return
        val level = mc.level ?: return
        if (projectile.level() !== level) return

        val ownOrOwnVehicle =
            projectile.owner?.uuid == player.uuid ||
                projectile.clientShooterId() == player.id ||
                (player.rootVehicle != null && projectile.clientShooterRootVehicleId() == player.rootVehicle.id)

        val velocity = projectile.deltaMovement
        val previousRelative = net.minecraft.world.phys.Vec3(projectile.xo, projectile.yo, projectile.zo)
            .subtract(player.eyePosition)
        val currentRelative = projectile.position().subtract(player.eyePosition)

        if (!NearFlybyPolicy.shouldPlay(false, ownOrOwnVehicle, velocity, previousRelative, currentRelative)) {
            return
        }

        val speedSqr = velocity.lengthSqr()
        val distSqr = currentRelative.lengthSqr()
        flybyPlayed.add(projectile)

        val speed = sqrt(speedSqr)
        val supersonic = speed >= 3.0
        val sound = if (supersonic) ModSounds.SONIC_BOOM.get() else ModSounds.SHELL_FLY.get()
        val volume = if (supersonic) {
            (1.1f - (sqrt(distSqr) / 36.0).toFloat()).coerceIn(0.35f, 1.1f)
        } else {
            (0.75f - (sqrt(distSqr) / 40.0).toFloat()).coerceIn(0.25f, 0.75f)
        }
        val pitch = if (supersonic) {
            (1.25f + ((speed - 3.0) * 0.05).toFloat()).coerceIn(1.15f, 1.55f)
        } else {
            (1.05f + ((speed - 1.2) * 0.12).toFloat()).coerceIn(0.95f, 1.45f)
        }

        level.playLocalSound(
            projectile.x,
            projectile.y,
            projectile.z,
            sound,
            SoundSource.AMBIENT,
            volume,
            pitch,
            false
        )
    }
}
