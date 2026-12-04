package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.audio.FireLoopFarCue;
import com.atsuishio.superbwarfare.api.audio.SpatialAudio;
import com.atsuishio.superbwarfare.data.gun.FireLoopInfo;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SoundInfo;
import com.atsuishio.superbwarfare.diagnostics.VehicleWeaponAudioDiagnostics;
import java.util.HashMap;
import java.util.LinkedHashMap;
import kotlin.Triple;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleGunAudioService {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final HashMap<ResourceLocation, Long> fireLoopFarCues;

   public VehicleGunAudioService(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.fireLoopFarCues = new HashMap<>();
   }

   public final void play(@Nullable LivingEntity living, @NotNull String weaponName) {
      Intrinsics.checkNotNullParameter(weaponName, "weaponName");
      GunData var10000 = this.vehicle.getGunData(weaponName);
      if (var10000 != null) {
         GunData gunData = var10000;
         Vec3 pos = this.vehicle.getShootPos(weaponName, 1.0F);
         this.play(living, gunData, pos);
      }
   }

   public final void play(@Nullable LivingEntity living, int seatIndex) {
      GunData var10000 = this.vehicle.getGunData(seatIndex);
      if (var10000 != null) {
         GunData gunData = var10000;
         Vec3 pos = this.vehicle.getShootPos((Entity)living, 1.0F);
         this.play(living, gunData, pos);
      }
   }

   public final void play(@Nullable LivingEntity living, @Nullable GunData gunData, @Nullable Vec3 pos) {
      Level weaponHeat = this.vehicle.level();
      ServerLevel var10000 = weaponHeat instanceof ServerLevel ? (ServerLevel)weaponHeat : null;
      if ((weaponHeat instanceof ServerLevel ? (ServerLevel)weaponHeat : null) != null) {
         ServerLevel serverLevel = var10000;
         if (gunData != null) {
            SoundInfo soundInfo = gunData.get(GunProp.SOUND_INFO);
            FireLoopInfo var28 = soundInfo.getFireLoop();
            if (var28 != null) {
               int $i$a$_let_VehicleGunAudioService$play$1 = 0;
               VehicleWeaponAudioDiagnostics.recordServer(
                  this.vehicle,
                  living,
                  gunData,
                  "VEHICLE_FIRE_3P",
                  VehicleWeaponAudioDiagnostics.Disposition.FALLBACK_SUPPRESSED,
                  soundInfo.fire3P,
                  "fire_loop"
               );
               if (pos != null) {
                  int $i$a$_let_VehicleGunAudioService$play$1$1 = 0;
                  Entity var10001 = this.vehicle;
                  Float var33 = soundInfo.volume;
                  float var34 = var33.floatValue();
                  Entity it = var10001;
                  int $i$a$_takeIf_VehicleGunAudioService$play$1$1$1 = 0;
                  boolean var38 = !Float.isInfinite(var34) && !Float.isNaN(var34) && var34 > 0.0F;
                  FireLoopFarCue.shot(serverLevel, it, var28, pos, (var38 ? var33 : null) != null ? var38 ? var33 : null : 1.0F, this.fireLoopFarCues);
               }
            } else {
               int weaponHeatx = (int)Math.round(gunData.heat.get());
               float pitch = weaponHeatx <= 60 ? 1.0F : (float)(1 - 0.011 * Math.abs(60 - weaponHeatx));
               Entity listener = null;
               if (living == null || living.getVehicle() == this.vehicle && living.getVehicle() != null) {
                  listener = (Entity & LivingEntity)(living != null && gunData.item.nativeFireSoundOwnsListener(gunData, (Entity)living) ? living : null);
               } else {
                  listener = null;
               }

               double soundRadius = gunData.get(GunProp.SOUND_RADIUS).doubleValue();
               SoundEvent fire3P = soundInfo.fire3P;
               SoundEvent fire3PFar = soundInfo.fire3PFar;
               SoundEvent fire3PVeryFar = soundInfo.getFire3PVeryFar();
               LinkedHashMap soundsByLocation = new LinkedHashMap();
               play$addSound(soundsByLocation, this, living, gunData, fire3P, (float)(soundRadius * 0.4F * soundInfo.fire3PGain), "VEHICLE_FIRE_3P");
               play$addSound(soundsByLocation, this, living, gunData, fire3PFar, (float)(soundRadius * 0.7F * soundInfo.fire3PFarGain), "VEHICLE_FIRE_FAR");
               play$addSound(
                  soundsByLocation, this, living, gunData, fire3PVeryFar, (float)(soundRadius * soundInfo.getFire3PVeryFarGain()), "VEHICLE_FIRE_VERY_FAR"
               );
               if (pos != null) {
                  int $i$a$_let_VehicleGunAudioService$play$2 = 0;

                  for (Object var41 : soundsByLocation.values()) {
                     SoundEvent sound;
                     float radius;
                     String channel;
                     LivingEntity var42;
                     label107: {
                        Intrinsics.checkNotNullExpressionValue(var41, "next(...)");
                        Triple var19 = (Triple)var41;
                        sound = (SoundEvent)var19.component1();
                        radius = ((Number)var19.component2()).floatValue();
                        channel = (String)var19.component3();
                        var42 = (LivingEntity)listener;
                        if ((LivingEntity)listener != null) {
                           var42 = var42.getUUID();
                           if (var42 != null) {
                              break label107;
                           }
                        }

                        var42 = "<none>";
                     }

                     VehicleWeaponAudioDiagnostics.recordServer(
                        this.vehicle,
                        living,
                        gunData,
                        channel,
                        VehicleWeaponAudioDiagnostics.Disposition.PLAYED,
                        sound,
                        "radius=" + radius + " pitch=" + pitch + " listener=" + var42
                     );
                  }

                  SpatialAudio.Cue cue = SpatialAudio.weaponCue(
                     soundInfo.getFire1P(),
                     fire3P,
                     fire3PFar,
                     fire3PVeryFar,
                     (float)(soundRadius * 0.4F * soundInfo.fire3PGain),
                     (float)(soundRadius * 0.7F * soundInfo.fire3PFarGain),
                     (float)(soundRadius * soundInfo.getFire3PVeryFarGain())
                  );
                  Float var37 = soundInfo.volume;
                  float var39 = var37.floatValue();
                  int $i$a$_takeIf_VehicleGunAudioService$play$2$1 = 0;
                  boolean var27 = !Float.isInfinite(var39) && !Float.isNaN(var39) && var39 > 0.0F;
                  float var10003 = (var27 ? var37 : null) != null ? var27 ? var37 : null : 1.0F;
                  Entity var10005 = this.vehicle;
                  LivingEntity var10006 = living;
                  if (living == null) {
                     var10006 = this.vehicle.getControllingPassenger();
                  }

                  SpatialAudio.emit$default(
                     serverLevel,
                     pos,
                     cue,
                     var10003,
                     pitch,
                     var10005,
                     (Entity)var10006,
                     SpatialAudio.Category.WEAPON,
                     gunData.vehicleWeaponIdentity,
                     0.0,
                     512,
                     null
                  );
               }
            }
         }
      }
   }

   private static final void play$addSound(
      LinkedHashMap<ResourceLocation, Triple<SoundEvent, Float, String>> soundsByLocation,
      VehicleGunAudioService this$0,
      LivingEntity $living,
      GunData $gunData,
      SoundEvent sound,
      float radius,
      String channel
   ) {
      if (sound != null) {
         Triple existing = (Triple)soundsByLocation.get(sound.getLocation());
         if (existing == null) {
            soundsByLocation.put(sound.getLocation(), new Triple(sound, radius, channel));
         } else if (radius > ((Number)existing.getSecond()).floatValue()) {
            VehicleWeaponAudioDiagnostics.recordServer(
               this$0.vehicle,
               $living,
               $gunData,
               (String)existing.getThird(),
               VehicleWeaponAudioDiagnostics.Disposition.DUPLICATE_SUPPRESSED,
               (SoundEvent)existing.getFirst(),
               "same_event_as=" + channel + " kept_radius=" + radius + " suppressed_radius=" + existing.getSecond()
            );
            soundsByLocation.put(sound.getLocation(), new Triple(sound, radius, channel));
         } else {
            VehicleWeaponAudioDiagnostics.recordServer(
               this$0.vehicle,
               $living,
               $gunData,
               channel,
               VehicleWeaponAudioDiagnostics.Disposition.DUPLICATE_SUPPRESSED,
               sound,
               "same_event_as=" + existing.getThird() + " kept_radius=" + existing.getSecond() + " suppressed_radius=" + radius
            );
         }
      }
   }
}
