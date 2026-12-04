package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.value.ReloadState;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponAudioDiagnostics {
   @NotNull
   public static final VehicleWeaponAudioDiagnostics INSTANCE = new VehicleWeaponAudioDiagnostics();

   private VehicleWeaponAudioDiagnostics() {
   }

   @JvmStatic
   @JvmOverloads
   public static final void recordServer(
      @NotNull VehicleEntity vehicle,
      @Nullable LivingEntity controller,
      @Nullable GunData data,
      @NotNull String channel,
      @NotNull VehicleWeaponAudioDiagnostics.Disposition disposition,
      @Nullable SoundEvent sound,
      @Nullable String detail
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(disposition, "disposition");
      if (EliteDiagnostics.isServerEnabled()) {
         Object[] var7;
         String var8;
         Entity var10000;
         String var10002;
         label60: {
            var10000 = vehicle;
            var10002 = disposition.name();
            var7 = new Object[]{
               "channel",
               channel,
               "controller",
               controller != null ? controller.getUUID() : null,
               "seat",
               vehicle.getSeatIndex((Entity)controller),
               "weapon",
               data != null ? data.vehicleWeaponIdentity : null,
               "sound_event",
               sound != null ? sound.getLocation() : null,
               "loaded",
               data != null && data.ammo != null ? data.ammo.get() : null,
               "capacity",
               data != null ? data.get(GunProp.MAGAZINE) : null,
               "reserve",
               data != null ? data.countBackupAmmo(vehicle.getAmmoSupplier()) : null,
               "reload_revision",
               data != null && data.reload != null ? data.reload.soundCycleRevision() : null,
               "remaining_ticks",
               data != null && data.reload != null ? data.reload.time() : null,
               "reload_state",
               null,
               null,
               null,
               null,
               null
            };
            if (data != null && data.reload != null) {
               ReloadState var10005 = data.reload.state();
               if (var10005 != null) {
                  var8 = var10005.name();
                  break label60;
               }
            }

            var8 = null;
         }

         var7[21] = var8;
         var7[22] = "reload_stage";
         var7[23] = data != null && data.reload != null ? data.reload.stage() : null;
         var7[24] = "detail";
         var7[25] = detail;
         EliteDiagnostics.record(var10000, "audio", var10002, var7);
      }
   }

   // $VF: synthetic method
   public static void recordServer$default(
      VehicleEntity var0,
      LivingEntity var1,
      GunData var2,
      String var3,
      VehicleWeaponAudioDiagnostics.Disposition var4,
      SoundEvent var5,
      String var6,
      int var7,
      Object var8
   ) {
      if ((var7 & 32) != 0) {
         var5 = null;
      }

      if ((var7 & 64) != 0) {
         var6 = null;
      }

      recordServer(var0, var1, var2, var3, var4, var5, var6);
   }

   @JvmStatic
   @JvmOverloads
   public static final void recordServer(
      @NotNull VehicleEntity vehicle,
      @Nullable LivingEntity controller,
      @Nullable GunData data,
      @NotNull String channel,
      @NotNull VehicleWeaponAudioDiagnostics.Disposition disposition,
      @Nullable SoundEvent sound
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(disposition, "disposition");
      recordServer$default(vehicle, controller, data, channel, disposition, sound, null, 64, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void recordServer(
      @NotNull VehicleEntity vehicle,
      @Nullable LivingEntity controller,
      @Nullable GunData data,
      @NotNull String channel,
      @NotNull VehicleWeaponAudioDiagnostics.Disposition disposition
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(channel, "channel");
      Intrinsics.checkNotNullParameter(disposition, "disposition");
      recordServer$default(vehicle, controller, data, channel, disposition, null, null, 96, null);
   }

      public static enum Disposition {
      PLAYED,
      RELOAD_STARTED,
      RELOAD_FINISHED,
      AUTHORITATIVE_STOP,
      DUPLICATE_SUPPRESSED,
      FALLBACK_SUPPRESSED,
      CLAIM_REJECTED,
      NO_SOUND_CONFIGURED,
      CLIENT_RESOLVED;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<VehicleWeaponAudioDiagnostics.Disposition> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleWeaponAudioDiagnostics.Disposition[] $values() {
         return new VehicleWeaponAudioDiagnostics.Disposition[]{
            PLAYED,
            RELOAD_STARTED,
            RELOAD_FINISHED,
            AUTHORITATIVE_STOP,
            DUPLICATE_SUPPRESSED,
            FALLBACK_SUPPRESSED,
            CLAIM_REJECTED,
            NO_SOUND_CONFIGURED,
            CLIENT_RESOLVED
         };
      }
   }
}
