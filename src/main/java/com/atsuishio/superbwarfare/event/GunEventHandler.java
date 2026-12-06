package com.atsuishio.superbwarfare.event;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftRearmPolicy;
import com.atsuishio.superbwarfare.api.event.ReloadEvent;
import com.atsuishio.superbwarfare.api.weapon.DepletionReload;
import com.atsuishio.superbwarfare.api.weapon.VehicleReloadAudio;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ReloadType;
import com.atsuishio.superbwarfare.data.gun.SoundInfo;
import com.atsuishio.superbwarfare.data.gun.subdata.Reload;
import com.atsuishio.superbwarfare.data.gun.value.ReloadState;
import com.atsuishio.superbwarfare.diagnostics.VehicleWeaponAudioDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunShotPairing;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.MissingMappingsEvent.Mapping;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber
public final class GunEventHandler {
   @NotNull
   public static final GunEventHandler INSTANCE = new GunEventHandler();

   private GunEventHandler() {
   }

   private final void handleGunBolt(GunData data) {
      if (!data.item.useSpecialFireProcedure(data)) {
         data.bolt.actionTimer.reduce();
         Consumer var10000 = data.item.boltTimeBehaviors.get(data.bolt.actionTimer.get());
         if (var10000 != null) {
            var10000.accept(data);
         }

         if (data.bolt.actionTimer.get() == 1) {
            data.bolt.needed.set(false);
         }
      }
   }

   public final void playGunBoltSounds(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter instanceof ServerPlayer) {
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         SoundEvent sound = soundInfo.getBolt();
         if (sound != null) {
            SoundTool.playLocalSound((ServerPlayer)shooter, sound, 2.0F, 1.0F);
         }

         double shooterHeight = ((ServerPlayer)shooter)
            .getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (Vec3i)((ServerPlayer)shooter)
                     .level()
                     .clip(
                        new ClipContext(
                           ((ServerPlayer)shooter).getEyePosition(),
                           ((ServerPlayer)shooter).getEyePosition().add(new Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           shooter
                        )
                     )
                     .getBlockPos()
               )
            );
         Mod.Companion.queueServerWork((int)(data.bolt.actionTimer.get() / 2.0 + 1.5 * shooterHeight), () -> GunEventHandler.playGunBoltSounds$lambda$0(data, shooter, shooterHeight));
      }
   }

   private final void finishReload(Entity shooter, GunData data) {
      if (data.item.isOpenBolt(data)) {
         if (!data.hasEnoughAmmoToShoot(shooter)) {
            this.finishGunEmptyReload(shooter, data);
         } else {
            this.finishGunNormalReload(shooter, data);
         }
      } else {
         this.finishGunEmptyReload(shooter, data);
      }

      data.reload.setTime(0);
      data.reload.setState(ReloadState.NOT_RELOADING);
      data.reload.reloadStarter.finish();
   }

   public final void init(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (!data.initialized()) {
         data.initialize();
         if (shooter instanceof Player && ((Player)shooter).isCreative()) {
            data.ammo.set(data.get(GunProp.MAGAZINE).intValue());
         }
      }
   }

   public final void tickPerk(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      Collection $this$toTypedArray$iv = (Collection)Perk.Type.getEntries();
      int $i$f$toTypedArray = 0;
      Perk.Type[] var3 = ((java.util.Collection<Perk.Type>)$this$toTypedArray$iv).toArray(new Perk.Type[0]);
      int var14 = 0;

      for (int var15 = var3.length; var14 < var15; var14++) {
         Perk.Type type = var3[var14];
         List instance = data.perk.getInstances(type);
         Iterable $this$forEach$iv = instance;
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            PerkInstance it = (PerkInstance)element$iv;
            int $i$a$_forEach_GunEventHandler$tickPerk$1 = 0;
            it.perk().tick(data, it, shooter);
         }
      }
   }

   public final void autoReload(@Nullable Entity shooter, @NotNull GunData data, boolean inMainHand) {
      Intrinsics.checkNotNullParameter(data, "data");
      Boolean var10000 = data.get(GunProp.AUTO_RELOAD);
      if (var10000 != null) {
         boolean autoReload = var10000;
         if (inMainHand && autoReload && !data.hasEnoughAmmoToShoot(shooter)) {
            this.tryStartReload(shooter, data);
         }
      }
   }

   public final void tryStartReload(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (!data.useBackpackAmmo() && !data.meleeOnly()) {
         if (AircraftRearmPolicy.canInAirReload(shooter, data)) {
            if ((shooter == null || !shooter.isSpectator())
               && !data.charging()
               && !data.reloading()
               && data.reload.time() == 0
               && data.bolt.actionTimer.get() == 0) {
               if (!data.hasBackupAmmo(shooter)) {
                  return;
               }

               Set reloadTypes = data.get(GunProp.RELOAD_TYPES);
               boolean canMagazineReload = reloadTypes.contains(ReloadType.MAGAZINE) && !reloadTypes.contains(ReloadType.CLIP);
               boolean canClipLoad = !data.hasEnoughAmmoToShoot(shooter) && reloadTypes.contains(ReloadType.CLIP);
               boolean canSingleReload = reloadTypes.contains(ReloadType.ITERATIVE);
               if (!canMagazineReload && !canClipLoad) {
                  if (!canSingleReload || data.ammo.get() >= data.get(GunProp.MAGAZINE).intValue()) {
                     return;
                  }

                  data.reload.singleReloadStarter.markStart();
               } else {
                  int magazine = data.get(GunProp.MAGAZINE).intValue();
                  int extra = data.item.isOpenBolt(data) && data.item.hasBulletInBarrel(data) ? 1 : 0;
                  int maxAmmo = magazine + extra;
                  if (data.ammo.get() < maxAmmo) {
                     data.startReload();
                  }
               }

               data.burstAmount.reset();
               data.save();
            }
         }
      }
   }

   public final void handleCooldown(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (data.get(GunProp.OVERHEAT_ENABLED) && (!(shooter instanceof VehicleEntity) || !((VehicleEntity)shooter).isTankMountedHeavyMachineGun(data))) {
         double rate = 1.0;
         if (shooter != null) {
            if (shooter.wasInPowderSnow) {
               rate = data.get(GunProp.IN_SNOW_COOLDOWN_RATE).doubleValue();
            } else if (shooter.isInWaterOrRain()) {
               rate = data.get(GunProp.IN_WATER_COOLDOWN_RATE).doubleValue();
            } else if (shooter.isOnFire()) {
               rate = data.get(GunProp.IN_FIRE_COOLDOWN_RATE).doubleValue();
            } else if (shooter.isInLava()) {
               rate = data.get(GunProp.IN_LAVA_COOLDOWN_RATE).doubleValue();
            }
         }

         data.heat.set(Math.max(data.heat.get() - data.get(GunProp.NATURAL_COOLDOWN).doubleValue() * rate, 0.0));
         if (data.heat.get() < 80.0 && data.overHeat.get()) {
            data.overHeat.set(false);
         }
      } else {
         data.heat.set(0.0);
         data.overHeat.set(false);
      }
   }

   public final void redrawExtraAmmo(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      boolean hasBulletInBarrel = data.item.hasBulletInBarrel(data);
      int ammoCount = data.ammo.get();
      int magazine = data.get(GunProp.MAGAZINE).intValue();
      if (hasBulletInBarrel && ammoCount > magazine + 1 || !hasBulletInBarrel && ammoCount > magazine) {
         int excessRounds = ammoCount - magazine - (hasBulletInBarrel ? 1 : 0);
         if (shooter != null) {
            data.withdrawAmmoRounds(shooter, excessRounds);
         }
      }
   }

   public final void gunTick(@Nullable Entity shooter, @NotNull GunData data, boolean inMainHand) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (inMainHand && shooter instanceof ServerPlayer) {
         GunShotPairing.INSTANCE.checkReload((ServerPlayer)shooter, data);
      }

      this.init(shooter, data);
      this.autoReload(shooter, data, inMainHand);
      this.tickPerk(shooter, data);
      this.handleCooldown(shooter, data);
      this.redrawExtraAmmo(shooter, data);
      data.shootAnimationTimer.set(Math.max(data.shootAnimationTimer.get() - 1, 0));
      data.shootTimer.set(Math.max(data.shootTimer.get() - 1, 0));
      if (inMainHand) {
         this.handleGunBolt(data);
         VehicleEntity vehicleShooter = shooter instanceof VehicleEntity ? (VehicleEntity)shooter : null;
         if (vehicleShooter != null) {
            VehicleReloadAudio.INSTANCE.reconcile(vehicleShooter, data, vehicleShooter.level().getGameTime());
         }

         boolean reloadStarted = data.reload.reloadStarter.start();
         if (reloadStarted) {
            MinecraftUtil.postEvent(new ReloadEvent.Pre(shooter, data));
            if (vehicleShooter != null) {
               data.reload.beginSoundCycle();
            }

            this.startReload(shooter, data);
            if (vehicleShooter != null) {
               data.reload.applyPendingProgress();
            }
         }

         if (reloadStarted && vehicleShooter != null) {
            VehicleReloadAudio.INSTANCE.begin(vehicleShooter, data, vehicleShooter.level().getGameTime());
            LivingEntity var6 = vehicleShooter.getControllingPassenger();
            VehicleWeaponAudioDiagnostics.recordServer$default(
               vehicleShooter,
               var6 instanceof LivingEntity ? var6 : null,
               data,
               "RELOAD_LIFECYCLE",
               VehicleWeaponAudioDiagnostics.Disposition.RELOAD_STARTED,
               null,
               null,
               96,
               null
            );
         }

         if (vehicleShooter != null) {
            VehicleReloadAudio.INSTANCE.tick(vehicleShooter, data);
         }

         data.reload.reduce();
         Consumer var10000 = data.item.reloadTimeBehaviors.get(data.reload.time());
         if (var10000 != null) {
            var10000.accept(data);
         }

         if (data.reload.countdownFinished()) {
            if (vehicleShooter != null) {
               LivingEntity var7 = vehicleShooter.getControllingPassenger();
               VehicleWeaponAudioDiagnostics.recordServer$default(
                  vehicleShooter,
                  var7 instanceof LivingEntity ? var7 : null,
                  data,
                  "RELOAD_LIFECYCLE",
                  VehicleWeaponAudioDiagnostics.Disposition.RELOAD_FINISHED,
                  null,
                  null,
                  96,
                  null
               );
            }

            this.finishReload(shooter, data);
            if (vehicleShooter != null) {
               VehicleReloadAudio.INSTANCE.finish(vehicleShooter, data);
            }
         }

         this.handleGunSingleReload(shooter, data);
         Intrinsics.checkNotNull(shooter);
         this.handleSentinelCharge(shooter, data);
      }

      if (inMainHand && !data.reloading()) {
         if (data.currentAvailableShots(shooter) <= data.item.hideBulletChainBelowShots()) {
            data.hideBulletChain.set(true);
         }

         if (!data.hasEnoughAmmoToShoot(shooter)) {
            data.item.whenNoAmmo(data);
         }
      }

      data.item.tick(shooter, data, inMainHand);
      data.save();
   }

   private final void startReload(Entity shooter, GunData data) {
      Reload reload = data.reload;
      if (!AircraftRearmPolicy.canInAirReload(shooter, data)) {
         reload.setTime(0);
         reload.setState(ReloadState.NOT_RELOADING);
         reload.reloadStarter.finish();
      } else {
         boolean typedVehicleReloadOwnsAudio = VehicleReloadAudio.INSTANCE.owns(shooter, data);
         Integer aircraftGunTicks = AircraftRearmPolicy.reloadDurationOverrideTicks(shooter, data);
         Integer var10000 = aircraftGunTicks;
         if (aircraftGunTicks == null) {
            var10000 = DepletionReload.ticks(data, reload.consumeFullChange());
         }

         Integer depletion = var10000;
         reload.setTotal(depletion != null ? depletion : 0);
         if (data.item.isOpenBolt(data)) {
            if (!data.hasEnoughAmmoToShoot(shooter)) {
               reload.setTime((depletion != null ? depletion : data.get(GunProp.EMPTY_RELOAD_TIME).intValue()) + 1);
               reload.setState(ReloadState.EMPTY_RELOADING);
               if (!typedVehicleReloadOwnsAudio) {
                  this.playGunEmptyReloadSounds(shooter, data);
               } else {
                  VehicleReloadAudio.INSTANCE.recordFallbackSuppressed(shooter, data, "NATIVE_RELOAD_EMPTY", data.get(GunProp.SOUND_INFO).getReloadEmpty());
               }
            } else {
               reload.setTime((depletion != null ? depletion : data.get(GunProp.NORMAL_RELOAD_TIME).intValue()) + 1);
               reload.setState(ReloadState.NORMAL_RELOADING);
               if (!typedVehicleReloadOwnsAudio) {
                  this.playGunNormalReloadSounds(shooter, data);
               } else {
                  VehicleReloadAudio.INSTANCE.recordFallbackSuppressed(shooter, data, "NATIVE_RELOAD_NORMAL", data.get(GunProp.SOUND_INFO).getReloadNormal());
               }
            }
         } else {
            reload.setTime((depletion != null ? depletion : data.get(GunProp.EMPTY_RELOAD_TIME).intValue()) + 2);
            reload.setState(ReloadState.EMPTY_RELOADING);
            if (!typedVehicleReloadOwnsAudio) {
               this.playGunEmptyReloadSounds(shooter, data);
            } else {
               VehicleReloadAudio.INSTANCE.recordFallbackSuppressed(shooter, data, "NATIVE_RELOAD_EMPTY", data.get(GunProp.SOUND_INFO).getReloadEmpty());
            }
         }
      }
   }

   public final void finishGunNormalReload(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      data.reloadAmmo(shooter, data.item().hasBulletInBarrel(data));
      MinecraftUtil.postEvent(new ReloadEvent.Post(shooter, data));
   }

   public final void finishGunEmptyReload(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      GunData.reloadAmmo$default(data, shooter, false, 2, null);
      MinecraftUtil.postEvent(new ReloadEvent.Post(shooter, data));
   }

   public final void playGunEmptyReloadSounds(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter instanceof ServerPlayer) {
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         SoundEvent sound = soundInfo.getReloadEmpty();
         if (sound != null) {
            VehicleReloadAudio.INSTANCE.recordNativePlayed((ServerPlayer)shooter, data, "NATIVE_RELOAD_EMPTY", sound);
            SoundTool.playLocalSound((ServerPlayer)shooter, sound, 8.0F, 1.0F);
         }
      }
   }

   public final void playGunNormalReloadSounds(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter instanceof ServerPlayer) {
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         SoundEvent sound = soundInfo.getReloadNormal();
         if (sound != null) {
            VehicleReloadAudio.INSTANCE.recordNativePlayed((ServerPlayer)shooter, data, "NATIVE_RELOAD_NORMAL", sound);
            SoundTool.playLocalSound((ServerPlayer)shooter, sound, 8.0F, 1.0F);
         }
      }
   }

   private final void handleGunSingleReload(Entity shooter, GunData data) {
      ItemStack stack = data.stack();
      Reload reload = data.reload;
      Lazy typedVehicleReloadOwnsAudio$delegate = LazyKt.lazy(LazyThreadSafetyMode.NONE, () -> GunEventHandler.handleGunSingleReload$lambda$2(shooter, data));
      reload.prepareTimer.reduce();
      reload.prepareLoadTimer.reduce();
      reload.iterativeLoadTimer.reduce();
      reload.finishTimer.reduce();
      if (reload.singleReloadStarter.start()) {
         if (!AircraftRearmPolicy.canInAirReload(shooter, data)) {
            reload.singleReloadStarter.finish();
            return;
         }

         MinecraftUtil.postEvent(new ReloadEvent.Pre(shooter, data));
         if (data.get(GunProp.PREPARE_LOAD_TIME).intValue() == 0 || data.hasEnoughAmmoToShoot(shooter) && !stack.is((Item)ModItems.SECONDARY_CATACLYSM.get())) {
            if (data.get(GunProp.PREPARE_EMPTY_TIME).intValue() != 0 && !data.hasEnoughAmmoToShoot(shooter)) {
               if (!handleGunSingleReload$lambda$3(typedVehicleReloadOwnsAudio$delegate)) {
                  this.playGunEmptyPrepareSounds(shooter, data);
               } else {
                  VehicleReloadAudio.INSTANCE
                     .recordFallbackSuppressed(shooter, data, "NATIVE_RELOAD_PREPARE_EMPTY", data.get(GunProp.SOUND_INFO).getReloadPrepareEmpty());
               }

               int prepareEmptyTime = data.get(GunProp.PREPARE_EMPTY_TIME).intValue();
               reload.prepareTimer.set(prepareEmptyTime + 1);
            } else {
               if (!handleGunSingleReload$lambda$3(typedVehicleReloadOwnsAudio$delegate)) {
                  this.playGunPrepareReloadSounds(shooter, data);
               } else {
                  VehicleReloadAudio.INSTANCE.recordFallbackSuppressed(shooter, data, "NATIVE_RELOAD_PREPARE", data.get(GunProp.SOUND_INFO).getReloadPrepare());
               }

               int prepareTime = data.get(GunProp.PREPARE_TIME).intValue();
               reload.prepareTimer.set(prepareTime + 1);
            }
         } else {
            if (!handleGunSingleReload$lambda$3(typedVehicleReloadOwnsAudio$delegate)) {
               this.playGunPrepareLoadReloadSounds(shooter, data);
            } else {
               VehicleReloadAudio.INSTANCE
                  .recordFallbackSuppressed(shooter, data, "NATIVE_RELOAD_PREPARE_LOAD", data.get(GunProp.SOUND_INFO).getReloadPrepareLoad());
            }

            int prepareLoadTime = data.get(GunProp.PREPARE_LOAD_TIME).intValue();
            reload.prepareLoadTimer.set(prepareLoadTime + 1);
         }

         data.forceStop.set(false);
         data.stopped.set(false);
         reload.setStage(1);
         reload.setState(ReloadState.NORMAL_RELOADING);
      }

      if (reload.prepareLoadTimer.get() == data.get(GunProp.PREPARE_AMMO_LOAD_TIME).intValue()) {
         this.prepareLoad(shooter, data);
      }

      if (reload.prepareTimer.get() == 1 || reload.prepareLoadTimer.get() == 1) {
         if (data.hasBackupAmmo(shooter) && data.ammo.get() < data.get(GunProp.MAGAZINE).intValue()) {
            reload.setStage(2);
         } else {
            reload.stage3Starter.markStart();
         }
      }

      if (data.forceStop.get() && reload.stage() == 2 && reload.iterativeLoadTimer.get() > 0) {
         data.stopped.set(true);
      }

      if ((reload.prepareTimer.get() == 0 || reload.iterativeLoadTimer.get() == 0)
         && reload.stage() == 2
         && reload.iterativeLoadTimer.get() == 0
         && !data.stopped.get()
         && data.ammo.get() < data.get(GunProp.MAGAZINE).intValue()) {
         if (!handleGunSingleReload$lambda$3(typedVehicleReloadOwnsAudio$delegate)) {
            this.playGunLoopReloadSounds(shooter, data);
         } else {
            VehicleReloadAudio.INSTANCE.recordFallbackSuppressed(shooter, data, "NATIVE_RELOAD_LOOP", data.get(GunProp.SOUND_INFO).getReloadLoop());
         }

         int iterativeTime = data.get(GunProp.ITERATIVE_TIME).intValue();
         reload.iterativeLoadTimer.set(iterativeTime);
         data.loadIndex.set(data.loadIndex.get() == 1 ? 0 : 1);
      }

      if (data.get(GunProp.ITERATIVE_AMMO_LOAD_TIME).intValue() == reload.iterativeLoadTimer.get()) {
         this.iterativeLoad(shooter, data);
      }

      if (reload.iterativeLoadTimer.get() == 1) {
         if (!data.hasBackupAmmo(shooter) || data.ammo.get() >= data.get(GunProp.MAGAZINE).intValue()) {
            reload.setStage(3);
         }

         if (data.stopped.get()) {
            reload.setStage(3);
            data.stopped.set(false);
            data.forceStop.set(false);
         }
      }

      if (reload.iterativeLoadTimer.get() == 1 && reload.stage() == 3 || reload.stage3Starter.shouldStart()) {
         reload.setStage(3);
         reload.stage3Starter.finish();
         int finishTime = data.get(GunProp.FINISH_TIME).intValue();
         reload.finishTimer.set(finishTime + 2);
         if (!handleGunSingleReload$lambda$3(typedVehicleReloadOwnsAudio$delegate)) {
            this.playGunEndReloadSounds(shooter, data);
         } else {
            VehicleReloadAudio.INSTANCE.recordFallbackSuppressed(shooter, data, "NATIVE_RELOAD_END", data.get(GunProp.SOUND_INFO).getReloadEnd());
         }
      }

      if (stack.getItem() == ModItems.MARLIN.get() && reload.finishTimer.get() == 10) {
         data.isEmpty.set(false);
         data.closeStrike.set(false);
      }

      if (reload.finishTimer.get() == 1) {
         reload.setStage(0);
         if (data.get(GunProp.BOLT_ACTION_TIME).intValue() > 0) {
            data.bolt.needed.set(false);
         }

         reload.setState(ReloadState.NOT_RELOADING);
         reload.singleReloadStarter.finish();
         MinecraftUtil.postEvent(new ReloadEvent.Post(shooter, data));
      }
   }

   public final void prepareLoad(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      int required = Math.min(data.get(GunProp.MAGAZINE).intValue() - data.ammo.get(), 1);
      int available = Math.min(required, data.countBackupAmmo(shooter));
      data.ammo.add(available);
      if (!InventoryTool.hasCreativeAmmoBox(shooter)) {
         data.consumeBackupAmmo(shooter, available);
      }
   }

   public final void iterativeLoad(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      int required = Math.min(data.get(GunProp.MAGAZINE).intValue() - data.ammo.get(), data.get(GunProp.ITERATIVE_LOAD_AMOUNT).intValue());
      int available = Math.min(required, data.countBackupAmmo(shooter));
      data.ammo.add(available);
      if (!InventoryTool.hasCreativeAmmoBox(shooter)) {
         data.consumeBackupAmmo(shooter, available);
      }
   }

   public final void playGunPrepareReloadSounds(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter instanceof ServerPlayer) {
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         SoundEvent sound = soundInfo.getReloadPrepare();
         if (sound != null) {
            VehicleReloadAudio.INSTANCE.recordNativePlayed((ServerPlayer)shooter, data, "NATIVE_RELOAD_PREPARE", sound);
            SoundTool.playLocalSound((ServerPlayer)shooter, sound, 10.0F, 1.0F);
         }
      }
   }

   public final void playGunEmptyPrepareSounds(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter instanceof ServerPlayer) {
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         SoundEvent sound = soundInfo.getReloadPrepareEmpty();
         if (sound != null) {
            VehicleReloadAudio.INSTANCE.recordNativePlayed((ServerPlayer)shooter, data, "NATIVE_RELOAD_PREPARE_EMPTY", sound);
            SoundTool.playLocalSound((ServerPlayer)shooter, sound, 10.0F, 1.0F);
         }

         double shooterHeight = ((ServerPlayer)shooter)
            .getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (Vec3i)((ServerPlayer)shooter)
                     .level()
                     .clip(
                        new ClipContext(
                           ((ServerPlayer)shooter).getEyePosition(),
                           ((ServerPlayer)shooter).getEyePosition().add(new Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           shooter
                        )
                     )
                     .getBlockPos()
               )
            );
         Mod.Companion
            .queueServerWork(
               (int)(data.get(GunProp.PREPARE_EMPTY_TIME).doubleValue() / 2.0 + 3 + 1.5 * shooterHeight), () -> GunEventHandler.playGunEmptyPrepareSounds$lambda$4(data, shooter, shooterHeight)
            );
      }
   }

   public final void playGunPrepareLoadReloadSounds(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter instanceof ServerPlayer) {
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         SoundEvent sound = soundInfo.getReloadPrepareLoad();
         if (sound != null) {
            VehicleReloadAudio.INSTANCE.recordNativePlayed((ServerPlayer)shooter, data, "NATIVE_RELOAD_PREPARE_LOAD", sound);
            SoundTool.playLocalSound((ServerPlayer)shooter, sound, 10.0F, 1.0F);
         }

         double shooterHeight = ((ServerPlayer)shooter)
            .getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (Vec3i)((ServerPlayer)shooter)
                     .level()
                     .clip(
                        new ClipContext(
                           ((ServerPlayer)shooter).getEyePosition(),
                           ((ServerPlayer)shooter).getEyePosition().add(new Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           shooter
                        )
                     )
                     .getBlockPos()
               )
            );
         Mod.Companion.queueServerWork((int)(8 + 1.5 * shooterHeight), () -> GunEventHandler.playGunPrepareLoadReloadSounds$lambda$5(data, shooter, shooterHeight));
      }
   }

   public final void playGunLoopReloadSounds(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter instanceof ServerPlayer) {
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         SoundEvent sound = soundInfo.getReloadLoop();
         if (sound != null) {
            VehicleReloadAudio.INSTANCE.recordNativePlayed((ServerPlayer)shooter, data, "NATIVE_RELOAD_LOOP", sound);
            SoundTool.playLocalSound((ServerPlayer)shooter, sound, 10.0F, 1.0F);
         }
      }
   }

   public final void playGunEndReloadSounds(@Nullable Entity shooter, @NotNull GunData data) {
      Intrinsics.checkNotNullParameter(data, "data");
      if (shooter instanceof ServerPlayer) {
         SoundInfo soundInfo = data.get(GunProp.SOUND_INFO);
         SoundEvent sound = soundInfo.getReloadEnd();
         if (sound != null) {
            VehicleReloadAudio.INSTANCE.recordNativePlayed((ServerPlayer)shooter, data, "NATIVE_RELOAD_END", sound);
            SoundTool.playLocalSound((ServerPlayer)shooter, sound, 10.0F, 1.0F);
         }

         double shooterHeight = ((ServerPlayer)shooter)
            .getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  (Vec3i)((ServerPlayer)shooter)
                     .level()
                     .clip(
                        new ClipContext(
                           ((ServerPlayer)shooter).getEyePosition(),
                           ((ServerPlayer)shooter).getEyePosition().add(new Vec3(0.0, -1.0, 0.0).scale(10.0)),
                           Block.OUTLINE,
                           Fluid.NONE,
                           shooter
                        )
                     )
                     .getBlockPos()
               )
            );
         if (data.stack.is((Item)ModItems.MARLIN.get())) {
            Mod.Companion.queueServerWork((int)(5 + 1.5 * shooterHeight), () -> GunEventHandler.playGunEndReloadSounds$lambda$6(shooter, shooterHeight));
         }
      }
   }

   private final void handleSentinelCharge(Entity entity, GunData data) {
      if (data.charge.starter.start()) {
         data.charge.timer.set(127);
         if (entity instanceof ServerPlayer var10000) {
            Object var10001 = ModSounds.SENTINEL_CHARGE.get();
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            SoundTool.playLocalSound(var10000, (SoundEvent)var10001, 2.0F, 1.0F);
         }
      }

      data.charge.timer.reduce();
      if (data.charge.timer.get() == 17) {
         LazyOptional var16 = entity.getCapability(ForgeCapabilities.ITEM_HANDLER);
         Intrinsics.checkNotNullExpressionValue(var16, "getCapability(...)");
         LazyOptional cap = var16;
         if (!cap.resolve().isEmpty()) {
            var16 = (LazyOptional)cap.resolve().get();
            Intrinsics.checkNotNullExpressionValue(var16, "get(...)");
            IItemHandler itemHandler = (IItemHandler)var16;
            int i = 0;

            for (int var6 = itemHandler.getSlots(); i < var6; i++) {
               ItemStack var18 = itemHandler.getStackInSlot(i);
               Intrinsics.checkNotNullExpressionValue(var18, "getStackInSlot(...)");
               ItemStack cell = var18;
               if (cell.is((Item)ModItems.CELL.get())) {
                  var16 = data.stack().getCapability(ForgeCapabilities.ENERGY);
                  Intrinsics.checkNotNullExpressionValue(var16, "getCapability(...)");
                  LazyOptional stackCap = var16;
                  if (stackCap.isPresent()) {
                     var16 = (LazyOptional)stackCap.resolve().get();
                     Intrinsics.checkNotNullExpressionValue(var16, "get(...)");
                     IEnergyStorage stackStorage = (IEnergyStorage)var16;
                     int stackMaxEnergy = stackStorage.getMaxEnergyStored();
                     int stackEnergy = stackStorage.getEnergyStored();
                     var16 = cell.getCapability(ForgeCapabilities.ENERGY);
                     Intrinsics.checkNotNullExpressionValue(var16, "getCapability(...)");
                     LazyOptional cellCap = var16;
                     if (cellCap.isPresent()) {
                        var16 = (LazyOptional)cellCap.resolve().get();
                        Intrinsics.checkNotNullExpressionValue(var16, "get(...)");
                        IEnergyStorage cellStorage = (IEnergyStorage)var16;
                        int cellEnergy = cellStorage.getEnergyStored();
                        int stackEnergyNeed = Math.min(cellEnergy, stackMaxEnergy - stackEnergy);
                        if (cellEnergy > 0) {
                           stackStorage.receiveEnergy(stackEnergyNeed, false);
                        }

                        cellStorage.extractEnergy(stackEnergyNeed, false);
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onMissingMappings_1(@NotNull MissingMappingsEvent event) {
      INSTANCE.onMissingMappings(event);
   }

   public final void onMissingMappings(@NotNull MissingMappingsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");

      for (Mapping mapping : event.getAllMappings(Registries.ITEM)) {
         if (Intrinsics.areEqual("superbwarfare", mapping.getKey().getNamespace())) {
            String item = mapping.getKey().getPath();
            if (item != null) {
               switch (item.hashCode()) {
                  case -1255643574:
                     if (item.equals("aurelia_sceptre")) {
                        mapping.remap(ModItems.SUPER_STAR_SHOOTER.get());
                     }
                     break;
                  case -1247065020:
                     if (item.equals("us_helmet_pastg")) {
                        mapping.remap(ModItems.US_HELMET_PASGT.get());
                     }
                     break;
                  case -1204231559:
                     if (item.equals("abekiri")) {
                        mapping.remap(ModItems.HOMEMADE_SHOTGUN.get());
                     }
                     break;
                  case -48078989:
                     if (item.equals("m2hb_blueprint")) {
                        mapping.remap(ModItems.M_2_HB_BLUEPRINT.get());
                     }
                     break;
                  case 96519:
                     if (item.equals("agm")) {
                        mapping.remap(ModItems.LARGE_ANTI_GROUND_MISSILE.get());
                     }
                     break;
                  case 1115735076:
                     if (item.equals("rocket_70")) {
                        mapping.remap(ModItems.SMALL_ROCKET.get());
                     }
                     break;
                  case 1912822953:
                     if (item.equals("wire_guide_missile")) {
                        mapping.remap(ModItems.MEDIUM_ANTI_GROUND_MISSILE.get());
                     }
               }
            }
         }
      }
   }

   private static final void playGunBoltSounds$lambda$0(GunData $data, Entity $shooter, double $shooterHeight) {
      Intrinsics.checkNotNullParameter($data, "$data");
      if (GunData.selectedAmmoConsumer$default($data, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
         Ammo ammoType = GunData.selectedAmmoConsumer$default($data, null, 1, null).getPlayerAmmoType();
         switch (ammoType == null ? -1 : GunEventHandler.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)ammoType).ordinal()]) {
            case 1:
               ServerPlayer var6 = (ServerPlayer)$shooter;
               Object var9 = ModSounds.SHELL_CASING_SHOTGUN.get();
               Intrinsics.checkNotNullExpressionValue(var9, "get(...)");
               SoundTool.playLocalSound(var6, (SoundEvent)var9, (float)Math.max(0.75 - 0.12 * $shooterHeight, 0.0), 1.0F);
               break;
            case 2:
            case 3:
               ServerPlayer var5 = (ServerPlayer)$shooter;
               Object var8 = ModSounds.SHELL_CASING_50CAL.get();
               Intrinsics.checkNotNullExpressionValue(var8, "get(...)");
               SoundTool.playLocalSound(var5, (SoundEvent)var8, (float)Math.max(1 - 0.15 * $shooterHeight, 0.0), 1.0F);
               break;
            default:
               ServerPlayer var10000 = (ServerPlayer)$shooter;
               Object var10001 = ModSounds.SHELL_CASING_NORMAL.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               SoundTool.playLocalSound(var10000, (SoundEvent)var10001, (float)Math.max(1.5 - 0.2 * $shooterHeight, 0.0), 1.0F);
         }
      } else {
         ServerPlayer var7 = (ServerPlayer)$shooter;
         Object var10 = ModSounds.SHELL_CASING_NORMAL.get();
         Intrinsics.checkNotNullExpressionValue(var10, "get(...)");
         SoundTool.playLocalSound(var7, (SoundEvent)var10, (float)Math.max(1.5 - 0.2 * $shooterHeight, 0.0), 1.0F);
      }
   }

   private static final boolean handleGunSingleReload$lambda$2(Entity $shooter, GunData $data) {
      Intrinsics.checkNotNullParameter($data, "$data");
      return VehicleReloadAudio.INSTANCE.owns($shooter, $data);
   }

   private static final boolean handleGunSingleReload$lambda$3(Lazy<Boolean> $typedVehicleReloadOwnsAudio$delegate) {
      return (Boolean)$typedVehicleReloadOwnsAudio$delegate.getValue();
   }

   private static final void playGunEmptyPrepareSounds$lambda$4(GunData $data, Entity $shooter, double $shooterHeight) {
      Intrinsics.checkNotNullParameter($data, "$data");
      if (GunData.selectedAmmoConsumer$default($data, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
         Ammo ammoType = GunData.selectedAmmoConsumer$default($data, null, 1, null).getPlayerAmmoType();
         switch (ammoType == null ? -1 : GunEventHandler.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)ammoType).ordinal()]) {
            case 1:
               ServerPlayer var6 = (ServerPlayer)$shooter;
               Object var9 = ModSounds.SHELL_CASING_SHOTGUN.get();
               Intrinsics.checkNotNullExpressionValue(var9, "get(...)");
               SoundTool.playLocalSound(var6, (SoundEvent)var9, (float)Math.max(0.75 - 0.12 * $shooterHeight, 0.0), 1.0F);
               break;
            case 2:
            case 3:
               ServerPlayer var5 = (ServerPlayer)$shooter;
               Object var8 = ModSounds.SHELL_CASING_50CAL.get();
               Intrinsics.checkNotNullExpressionValue(var8, "get(...)");
               SoundTool.playLocalSound(var5, (SoundEvent)var8, (float)Math.max(1 - 0.15 * $shooterHeight, 0.0), 1.0F);
               break;
            default:
               ServerPlayer var10000 = (ServerPlayer)$shooter;
               Object var10001 = ModSounds.SHELL_CASING_NORMAL.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               SoundTool.playLocalSound(var10000, (SoundEvent)var10001, (float)Math.max(1.5 - 0.2 * $shooterHeight, 0.0), 1.0F);
         }
      } else {
         ServerPlayer var7 = (ServerPlayer)$shooter;
         Object var10 = ModSounds.SHELL_CASING_NORMAL.get();
         Intrinsics.checkNotNullExpressionValue(var10, "get(...)");
         SoundTool.playLocalSound(var7, (SoundEvent)var10, (float)Math.max(1.5 - 0.2 * $shooterHeight, 0.0), 1.0F);
      }
   }

   private static final void playGunPrepareLoadReloadSounds$lambda$5(GunData $data, Entity $shooter, double $shooterHeight) {
      Intrinsics.checkNotNullParameter($data, "$data");
      if (GunData.selectedAmmoConsumer$default($data, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
         Ammo ammoType = GunData.selectedAmmoConsumer$default($data, null, 1, null).getPlayerAmmoType();
         switch (ammoType == null ? -1 : GunEventHandler.WhenMappings.$EnumSwitchMapping$0[((Enum<?>)ammoType).ordinal()]) {
            case 1:
               ServerPlayer var6 = (ServerPlayer)$shooter;
               Object var9 = ModSounds.SHELL_CASING_SHOTGUN.get();
               Intrinsics.checkNotNullExpressionValue(var9, "get(...)");
               SoundTool.playLocalSound(var6, (SoundEvent)var9, (float)Math.max(0.75 - 0.12 * $shooterHeight, 0.0), 1.0F);
               break;
            case 2:
            case 3:
               ServerPlayer var5 = (ServerPlayer)$shooter;
               Object var8 = ModSounds.SHELL_CASING_50CAL.get();
               Intrinsics.checkNotNullExpressionValue(var8, "get(...)");
               SoundTool.playLocalSound(var5, (SoundEvent)var8, (float)Math.max(1 - 0.15 * $shooterHeight, 0.0), 1.0F);
               break;
            default:
               ServerPlayer var10000 = (ServerPlayer)$shooter;
               Object var10001 = ModSounds.SHELL_CASING_NORMAL.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               SoundTool.playLocalSound(var10000, (SoundEvent)var10001, (float)Math.max(1.5 - 0.2 * $shooterHeight, 0.0), 1.0F);
         }
      } else {
         ServerPlayer var7 = (ServerPlayer)$shooter;
         Object var10 = ModSounds.SHELL_CASING_NORMAL.get();
         Intrinsics.checkNotNullExpressionValue(var10, "get(...)");
         SoundTool.playLocalSound(var7, (SoundEvent)var10, (float)Math.max(1.5 - 0.2 * $shooterHeight, 0.0), 1.0F);
      }
   }

   private static final void playGunEndReloadSounds$lambda$6(Entity $shooter, double $shooterHeight) {
      ServerPlayer var10000 = (ServerPlayer)$shooter;
      Object var10001 = ModSounds.SHELL_CASING_NORMAL.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      SoundTool.playLocalSound(var10000, (SoundEvent)var10001, (float)Math.max(1.5 - 0.2 * $shooterHeight, 0.0), 1.0F);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Ammo.values().length];

         try {
            var0[Ammo.SHOTGUN.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Ammo.SNIPER.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Ammo.HEAVY.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
