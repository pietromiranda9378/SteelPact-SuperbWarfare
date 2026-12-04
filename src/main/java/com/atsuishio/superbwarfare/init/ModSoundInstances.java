package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.client.sound.FastProjectileSoundInstance;
import com.atsuishio.superbwarfare.client.sound.HornSoundInstance;
import com.atsuishio.superbwarfare.client.sound.SteelCoilMoveSoundInstance;
import com.atsuishio.superbwarfare.client.sound.VehicleFireSoundInstance;
import com.atsuishio.superbwarfare.client.sound.VehicleLoopSoundProviderRegistry;
import com.atsuishio.superbwarfare.client.sound.VehicleNativeLoopSoundLifecycle;
import com.atsuishio.superbwarfare.client.sound.VehicleSoundInstance;
import com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundChannel;
import com.atsuishio.superbwarfare.entity.living.SteelCoilEntity;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class ModSoundInstances {
   @NotNull
   public static final ModSoundInstances INSTANCE = new ModSoundInstances();
   private static final Set<FastThrowableProjectile> flybyPlayed = Collections.newSetFromMap(new WeakHashMap<>());

   private ModSoundInstances() {
   }

   public final void init() {
      VehicleEntity.playTrackSound = ModSoundInstances::init$lambda$1;
      VehicleEntity.playEngineSound = ModSoundInstances::init$lambda$3;
      VehicleEntity.authoredEngineAudio = ModSoundInstances::init$lambda$4;
      VehicleEntity.authoredTurretAudio = ModSoundInstances::init$lambda$5;
      VehicleEntity.tickCustomLoopSound = ModSoundInstances::init$lambda$6;
      VehicleEntity.playSwimSound = ModSoundInstances::init$lambda$8;
      VehicleEntity.playHornSound = ModSoundInstances::init$lambda$9;
      VehicleEntity.playStukaSound = ModSoundInstances::init$lambda$10;
      VehicleEntity.playHeliCrashSound = ModSoundInstances::init$lambda$11;
      VehicleEntity.playVehicleSkipSound = ModSoundInstances::init$lambda$12;
      VehicleEntity.playFireSound = ModSoundInstances::init$lambda$13;
      FastThrowableProjectile.Companion.setPlayFlySound(ModSoundInstances::init$lambda$14);
      FastThrowableProjectile.Companion.setPlayCoastSound(ModSoundInstances::init$lambda$15);
      FastThrowableProjectile.Companion.setPlayNearFlySound(ModSoundInstances::init$lambda$16);
      SteelCoilEntity.Companion.setPlayMoveSound(ModSoundInstances::init$lambda$17);
   }

   private final void handleNearFlyby(FastThrowableProjectile projectile) {
      if (!flybyPlayed.contains(projectile)) {
         if (!(projectile instanceof SmallRocketEntity) && !(projectile instanceof MediumRocketEntity)) {
            LocalPlayer var10000 = MinecraftUtil.getMc().player;
            if (var10000 != null) {
               LocalPlayer player = var10000;
               ClientLevel var21 = MinecraftUtil.getMc().level;
               if (var21 != null) {
                  ClientLevel level = var21;
                  if (projectile.level() == level) {
                     boolean var25 = false;
                     label86: {
                        Entity var22 = projectile.getOwner();
                        if (!Intrinsics.areEqual(var22 != null ? var22.getUUID() : null, player.getUUID())) {
                           Integer var23 = projectile.clientShooterId();
                           int velocity = player.getId();
                           label63:
                           if (var23 == null || var23 != velocity) {
                              if (player.getRootVehicle() != null) {
                                 Integer var24 = projectile.clientShooterRootVehicleId();
                                 velocity = player.getRootVehicle().getId();
                                 if (var24 != null && var24 == velocity) {
                                    break label63;
                                 }
                              }

                              var25 = false;
                              break label86;
                           }
                        }

                        var25 = true;
                     }

                     boolean ownLaunch = var25;
                     Vec3 velocity = projectile.getDeltaMovement();
                     Vec3 prevRel = new Vec3(projectile.xo, projectile.yo, projectile.zo).subtract(player.getEyePosition());
                     Vec3 rel = projectile.position().subtract(player.getEyePosition());
                     NearFlybyPolicy var26 = NearFlybyPolicy.INSTANCE;
                     Intrinsics.checkNotNull(velocity);
                     Intrinsics.checkNotNull(prevRel);
                     Intrinsics.checkNotNull(rel);
                     if (var26.shouldPlay(false, ownLaunch, velocity, prevRel, rel)) {
                        double speedSqr = velocity.lengthSqr();
                        double distSqr = rel.lengthSqr();
                        flybyPlayed.add(projectile);
                        double speed = Math.sqrt(speedSqr);
                        boolean supersonic = speed >= 3.0;
                        SoundEvent volume = supersonic ? (SoundEvent)ModSounds.SONIC_BOOM.get() : (SoundEvent)ModSounds.SHELL_FLY.get();
                        Intrinsics.checkNotNull(volume);
                        float volumex = supersonic
                           ? RangesKt.coerceIn(1.1F - (float)(Math.sqrt(distSqr) / 36.0), 0.35F, 1.1F)
                           : RangesKt.coerceIn(0.75F - (float)(Math.sqrt(distSqr) / 40.0), 0.25F, 0.75F);
                        float pitch = supersonic
                           ? RangesKt.coerceIn(1.25F + (float)((speed - 3.0) * 0.05), 1.15F, 1.55F)
                           : RangesKt.coerceIn(1.05F + (float)((speed - 1.2) * 0.12), 0.95F, 1.45F);
                        level.playLocalSound(projectile.getX(), projectile.getY(), projectile.getZ(), volume, SoundSource.AMBIENT, volumex, pitch, false);
                     }
                  }
               }
            }
         }
      }
   }

   private static final VehicleSoundInstance init$lambda$1$lambda$0(VehicleEntity $vehicle) {
      return new VehicleSoundInstance.TrackSound($vehicle);
   }

   private static final void init$lambda$1(VehicleEntity vehicle) {
      if (vehicle != null) {
         VehicleNativeLoopSoundLifecycle.ensure(vehicle, VehicleNativeLoopSoundLifecycle.Channel.TRACK, () -> ModSoundInstances.init$lambda$1$lambda$0(vehicle));
      }
   }

   private static final VehicleSoundInstance init$lambda$3$lambda$2(VehicleEntity $vehicle) {
      return new VehicleSoundInstance.EngineSound($vehicle);
   }

   private static final void init$lambda$3(VehicleEntity vehicle) {
      if (vehicle != null) {
         VehicleNativeLoopSoundLifecycle.ensure(vehicle, VehicleNativeLoopSoundLifecycle.Channel.ENGINE, () -> ModSoundInstances.init$lambda$3$lambda$2(vehicle));
      }
   }

   private static final boolean init$lambda$4(VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return VehicleAudioController.ownsEngine(it);
   }

   private static final boolean init$lambda$5(VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return VehicleAudioController.ownsTurret(it);
   }

   private static final void init$lambda$6(VehicleEntity vehicle, VehicleLoopSoundChannel channel) {
      Intrinsics.checkNotNullParameter(channel, "channel");
      if (vehicle != null) {
         VehicleLoopSoundProviderRegistry.tickLoop(vehicle, channel);
      }
   }

   private static final VehicleSoundInstance init$lambda$8$lambda$7(VehicleEntity $vehicle) {
      return new VehicleSoundInstance.SwimSound($vehicle);
   }

   private static final void init$lambda$8(VehicleEntity vehicle) {
      if (vehicle != null) {
         VehicleNativeLoopSoundLifecycle.ensure(vehicle, VehicleNativeLoopSoundLifecycle.Channel.SWIM, () -> ModSoundInstances.init$lambda$8$lambda$7(vehicle));
      }
   }

   private static final void init$lambda$9(VehicleEntity it) {
      MinecraftUtil.getMc().getSoundManager().play((SoundInstance)(new HornSoundInstance.VehicleHornSound(it)));
   }

   private static final void init$lambda$10(VehicleEntity it) {
      MinecraftUtil.getMc().getSoundManager().play((SoundInstance)(new VehicleSoundInstance.StukaSound(it)));
   }

   private static final void init$lambda$11(VehicleEntity it) {
      MinecraftUtil.getMc().getSoundManager().play((SoundInstance)(new VehicleSoundInstance.HeliCrashSound(it)));
   }

   private static final void init$lambda$12(VehicleEntity it) {
      MinecraftUtil.getMc().getSoundManager().play((SoundInstance)(new VehicleSoundInstance.SkipSound(it)));
   }

   private static final void init$lambda$13(VehicleEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      MinecraftUtil.getMc().getSoundManager().play((SoundInstance)(new VehicleFireSoundInstance.VehicleFireSound(it)));
   }

   private static final void init$lambda$14(FastThrowableProjectile it) {
      Intrinsics.checkNotNullParameter(it, "it");
      MinecraftUtil.getMc().getSoundManager().play((SoundInstance)(new FastProjectileSoundInstance.FlySound(it)));
   }

   private static final void init$lambda$15(FastThrowableProjectile it) {
      Intrinsics.checkNotNullParameter(it, "it");
      MinecraftUtil.getMc().getSoundManager().play((SoundInstance)(new FastProjectileSoundInstance.CoastSound(it)));
   }

   private static final void init$lambda$16(FastThrowableProjectile projectile) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      INSTANCE.handleNearFlyby(projectile);
   }

   private static final void init$lambda$17(SteelCoilEntity it) {
      Intrinsics.checkNotNullParameter(it, "it");
      MinecraftUtil.getMc().getSoundManager().play((SoundInstance)(new SteelCoilMoveSoundInstance.SteelCoilMoveSound(it)));
   }
}
