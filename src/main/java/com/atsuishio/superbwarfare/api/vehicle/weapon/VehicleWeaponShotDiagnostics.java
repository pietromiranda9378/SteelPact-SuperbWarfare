package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootParameters;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponShotDiagnostics {
   @NotNull
   public static final VehicleWeaponShotDiagnostics INSTANCE = new VehicleWeaponShotDiagnostics();
   private static final int MAX_KEYS = 256;
   private static final long REPEAT_INTERVAL_TICKS = 20L;
   @NotNull
   private static final LinkedHashMap<VehicleWeaponShotDiagnostics.AttemptKey, VehicleWeaponShotDiagnostics.LastAttempt> attempts = new LinkedHashMap<VehicleWeaponShotDiagnostics.AttemptKey, VehicleWeaponShotDiagnostics.LastAttempt>() {
      @Override
      protected boolean removeEldestEntry(Entry<VehicleWeaponShotDiagnostics.AttemptKey, VehicleWeaponShotDiagnostics.LastAttempt> eldest) {
         return this.size() > 256;
      }

      // $VF: bridge method
      public boolean containsValue(VehicleWeaponShotDiagnostics.LastAttempt p0) {
         return super.containsValue(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsValue(Object value) {
         return !(value instanceof VehicleWeaponShotDiagnostics.LastAttempt) ? false : this.containsValue((VehicleWeaponShotDiagnostics.LastAttempt)value);
      }

      // $VF: bridge method
      public VehicleWeaponShotDiagnostics.LastAttempt get(VehicleWeaponShotDiagnostics.AttemptKey p0) {
         return (VehicleWeaponShotDiagnostics.LastAttempt)super.get(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object get(Object key) {
         return !(key instanceof VehicleWeaponShotDiagnostics.AttemptKey) ? null : this.get((VehicleWeaponShotDiagnostics.AttemptKey)key);
      }

      // $VF: bridge method
      public final VehicleWeaponShotDiagnostics.LastAttempt get(Object key) {
         return !(key instanceof VehicleWeaponShotDiagnostics.AttemptKey) ? null : this.get((VehicleWeaponShotDiagnostics.AttemptKey)key);
      }

      // $VF: bridge method
      public VehicleWeaponShotDiagnostics.LastAttempt getOrDefault(VehicleWeaponShotDiagnostics.AttemptKey p0, VehicleWeaponShotDiagnostics.LastAttempt p1) {
         return super.getOrDefault(p0, p1);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object getOrDefault(Object key, Object defaultValue) {
         return !(key instanceof VehicleWeaponShotDiagnostics.AttemptKey)
            ? defaultValue
            : this.getOrDefault((VehicleWeaponShotDiagnostics.AttemptKey)key, (VehicleWeaponShotDiagnostics.LastAttempt)defaultValue);
      }

      // $VF: bridge method
      public final VehicleWeaponShotDiagnostics.LastAttempt getOrDefault(Object key, VehicleWeaponShotDiagnostics.LastAttempt defaultValue) {
         return !(key instanceof VehicleWeaponShotDiagnostics.AttemptKey)
            ? defaultValue
            : this.getOrDefault((VehicleWeaponShotDiagnostics.AttemptKey)key, defaultValue);
      }

      // $VF: bridge method
      public Collection<VehicleWeaponShotDiagnostics.LastAttempt> getValues() {
         return super.values();
      }

      // $VF: bridge method
      @Override
      public final Collection<VehicleWeaponShotDiagnostics.LastAttempt> values() {
         return this.getValues();
      }

      // $VF: bridge method
      public int getSize() {
         return super.size();
      }

      // $VF: bridge method
      @Override
      public final int size() {
         return this.getSize();
      }

      // $VF: bridge method
      public boolean containsKey(VehicleWeaponShotDiagnostics.AttemptKey p0) {
         return super.containsKey(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsKey(Object key) {
         return !(key instanceof VehicleWeaponShotDiagnostics.AttemptKey) ? false : this.containsKey((VehicleWeaponShotDiagnostics.AttemptKey)key);
      }

      // $VF: bridge method
      public VehicleWeaponShotDiagnostics.LastAttempt remove(VehicleWeaponShotDiagnostics.AttemptKey p0) {
         return (VehicleWeaponShotDiagnostics.LastAttempt)super.remove(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object remove(Object key) {
         return !(key instanceof VehicleWeaponShotDiagnostics.AttemptKey) ? null : this.remove((VehicleWeaponShotDiagnostics.AttemptKey)key);
      }

      // $VF: bridge method
      public final VehicleWeaponShotDiagnostics.LastAttempt remove(Object key) {
         return !(key instanceof VehicleWeaponShotDiagnostics.AttemptKey) ? null : this.remove((VehicleWeaponShotDiagnostics.AttemptKey)key);
      }

      // $VF: bridge method
      public boolean remove(VehicleWeaponShotDiagnostics.AttemptKey p0, VehicleWeaponShotDiagnostics.LastAttempt p1) {
         return super.remove(p0, p1);
      }

      // $VF: bridge method
      @Override
      public final boolean remove(Object key, Object value) {
         if (!(key instanceof VehicleWeaponShotDiagnostics.AttemptKey)) {
            return false;
         } else {
            return !(value instanceof VehicleWeaponShotDiagnostics.LastAttempt)
               ? false
               : this.remove((VehicleWeaponShotDiagnostics.AttemptKey)key, (VehicleWeaponShotDiagnostics.LastAttempt)value);
         }
      }

      // $VF: bridge method
      public Set<Entry<VehicleWeaponShotDiagnostics.AttemptKey, VehicleWeaponShotDiagnostics.LastAttempt>> getEntries() {
         return super.entrySet();
      }

      // $VF: bridge method
      @Override
      public final Set<Entry<VehicleWeaponShotDiagnostics.AttemptKey, VehicleWeaponShotDiagnostics.LastAttempt>> entrySet() {
         return this.getEntries();
      }

      // $VF: bridge method
      public Set<VehicleWeaponShotDiagnostics.AttemptKey> getKeys() {
         return super.keySet();
      }

      // $VF: bridge method
      @Override
      public final Set<VehicleWeaponShotDiagnostics.AttemptKey> keySet() {
         return this.getKeys();
      }
   };

   private VehicleWeaponShotDiagnostics() {
   }

   private final boolean getEnabled() {
      return EliteDiagnostics.isServerEnabled();
   }

   @JvmStatic
   public static final boolean isEnabled() {
      return INSTANCE.getEnabled();
   }

   @JvmStatic
   public static final void recordBoundary(
      @NotNull VehicleEntity vehicle,
      @Nullable LivingEntity controller,
      @Nullable String weaponName,
      @NotNull VehicleWeaponShotDiagnostics.Boundary boundary,
      @NotNull String detail
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(boundary, "boundary");
      Intrinsics.checkNotNullParameter(detail, "detail");
      if (INSTANCE.getEnabled()) {
         VehicleWeaponShotDiagnostics var10000 = INSTANCE;
         VehicleEntity var10001 = vehicle;
         LivingEntity var10002 = controller;
         String var10003 = weaponName;
         String var10004 = boundary.name();
         CharSequence var5 = StringsKt.take(StringsKt.trim(detail).toString(), 96);
         Object var10005;
         if (StringsKt.isBlank(var5)) {
            String var11 = var10004;
            VehicleWeaponShotDiagnostics var7 = var10000;
            int $i$a$_ifBlank_VehicleWeaponShotDiagnostics$recordBoundary$1 = 0;
            String var12 = "UNSPECIFIED";
            var10000 = var7;
            var10001 = vehicle;
            var10002 = controller;
            var10003 = weaponName;
            var10004 = var11;
            var10005 = var12;
         } else {
            var10005 = var5;
         }

         var10000.emit(var10001, var10002, var10003, var10004 + ":" + var10005);
      }
   }

   @JvmStatic
   public static final void recordCanShootFailure(
      @NotNull VehicleEntity vehicle, @Nullable LivingEntity controller, @Nullable String weaponName, @NotNull GunData data
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(data, "data");
      if (INSTANCE.getEnabled()) {
         ArrayList failures = new ArrayList(6);
         VehicleWeaponShotDiagnostics overHeat = INSTANCE;

         Double heatPerShoot;
         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$projectileAmount$1 = 0;
            heatPerShoot = (Double)((Object)(data.get(GunProp.PROJECTILE_AMOUNT).intValue()));
         } catch (Throwable var22) {
            heatPerShoot = (Double)((Object)(ResultKt.createFailure(var22)));
         }

         Integer projectileAmount = (Integer)(((heatPerShoot) instanceof kotlin.Result.Failure) ? null : heatPerShoot);
         if (projectileAmount == null) {
            failures.add("PROJECTILE_COUNT_UNREADABLE");
         } else if (projectileAmount <= 0) {
            failures.add("PROJECTILE_COUNT");
         }

         heatPerShoot = INSTANCE;

         Double heat;
         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$overHeat$1 = 0;
            heat = (Double)((Object)(data.overHeat.get()));
         } catch (Throwable var21) {
            heat = (Double)((Object)(ResultKt.createFailure(var21)));
         }

         Boolean overHeatx = (Boolean)(((heat) instanceof kotlin.Result.Failure) ? null : heat);
         if (overHeatx == null) {
            failures.add("OVERHEAT_UNREADABLE");
         } else if (overHeatx) {
            failures.add("OVERHEAT");
         }

         heat = INSTANCE;

         Integer ammoCost;
         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$heatPerShoot$1 = 0;
            ammoCost = (Integer)((Object)(data.get(GunProp.HEAT_PER_SHOOT).doubleValue()));
         } catch (Throwable var20) {
            ammoCost = (Integer)((Object)(ResultKt.createFailure(var20)));
         }

         heatPerShoot = (Double)(((ammoCost) instanceof kotlin.Result.Failure) ? null : ammoCost);
         ammoCost = INSTANCE;

         Integer ammo;
         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$heat$1 = 0;
            ammo = (Integer)((Object)(data.heat.get()));
         } catch (Throwable var19) {
            ammo = (Integer)((Object)(ResultKt.createFailure(var19)));
         }

         heat = (Double)(((ammo) instanceof kotlin.Result.Failure) ? null : ammo);
         if (heatPerShoot != null && heat != null) {
            if (!(heatPerShoot <= 100.0 + heatPerShoot - heat)) {
               failures.add("HEAT");
            }
         } else {
            failures.add("HEAT_UNREADABLE");
         }

         ammoCost = INSTANCE;

         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$1 = 0;
            ammo = (Integer)((Object)(data.reloading()));
         } catch (Throwable var18) {
            ammo = (Integer)((Object)(ResultKt.createFailure(var18)));
         }

         if (((ammo) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)(ammo)).exception : null) == null) {
            boolean it = (Boolean)ammo;
            int $i$a$_fold_VehicleWeaponShotDiagnostics$recordCanShootFailure$2 = 0;
            if (it) {
               failures.add("RELOAD");
            }
         } else {
            int $i$a$_fold_VehicleWeaponShotDiagnostics$recordCanShootFailure$3 = 0;
            failures.add("RELOAD_UNREADABLE");
         }

         ammoCost = INSTANCE;

         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$4 = 0;
            ammo = (Integer)((Object)(data.charging()));
         } catch (Throwable var17) {
            ammo = (Integer)((Object)(ResultKt.createFailure(var17)));
         }

         if (((ammo) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)(ammo)).exception : null) == null) {
            boolean it = (Boolean)ammo;
            int $i$a$_fold_VehicleWeaponShotDiagnostics$recordCanShootFailure$5 = 0;
            if (it) {
               failures.add("CHARGE");
            }
         } else {
            int $i$a$_fold_VehicleWeaponShotDiagnostics$recordCanShootFailure$6 = 0;
            failures.add("CHARGE_UNREADABLE");
         }

         ammoCost = INSTANCE;

         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$7 = 0;
            ammo = (Integer)((Object)(data.bolt.needed.get()));
         } catch (Throwable var16) {
            ammo = (Integer)((Object)(ResultKt.createFailure(var16)));
         }

         if (((ammo) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)(ammo)).exception : null) == null) {
            boolean it = (Boolean)ammo;
            int $i$a$_fold_VehicleWeaponShotDiagnostics$recordCanShootFailure$8 = 0;
            if (it) {
               failures.add("BOLT");
            }
         } else {
            int $i$a$_fold_VehicleWeaponShotDiagnostics$recordCanShootFailure$9 = 0;
            failures.add("BOLT_UNREADABLE");
         }

         ammo = INSTANCE;

         Object var53;
         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$ammoCost$1 = 0;
            var53 = ((Object)(data.get(GunProp.AMMO_COST_PER_SHOOT).intValue()));
         } catch (Throwable var15) {
            var53 = ((Object)(ResultKt.createFailure(var15)));
         }

         ammoCost = (Integer)(((var53) instanceof kotlin.Result.Failure) ? null : var53);
         var53 = INSTANCE;

         Object var55;
         try {
            int $i$a$_runCatching_VehicleWeaponShotDiagnostics$recordCanShootFailure$ammo$1 = 0;
            var55 = ((Object)(vehicle.getAmmo(data)));
         } catch (Throwable var14) {
            var55 = ((Object)(ResultKt.createFailure(var14)));
         }

         ammo = (Integer)(((var55) instanceof kotlin.Result.Failure) ? null : var55);
         if (ammoCost != null && ammo != null) {
            if (ammo < ammoCost) {
               failures.add("AMMO");
            }
         } else {
            failures.add("AMMO_UNREADABLE");
         }

         if (failures.isEmpty()) {
            failures.add("CUSTOM_OR_UNCLASSIFIED");
         }

         recordBoundary(
            vehicle,
            controller,
            weaponName,
            VehicleWeaponShotDiagnostics.Boundary.CAN_SHOOT,
            CollectionsKt.joinToString$default(failures, "+", null, null, 0, null, null, 62, null)
         );
      }
   }

   @JvmStatic
   public static final void recordProjectileBoundary(
      @NotNull ShootParameters parameters, @NotNull VehicleWeaponShotDiagnostics.Boundary boundary, @NotNull String detail
   ) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      Intrinsics.checkNotNullParameter(boundary, "boundary");
      Intrinsics.checkNotNullParameter(detail, "detail");
      if (INSTANCE.getEnabled()) {
         Entity var5 = parameters.ammoSupplier;
         VehicleEntity var10000 = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
         if ((var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null) == null) {
            Entity var6 = parameters.shooter != null ? parameters.shooter.getVehicle() : null;
            var10000 = var6 instanceof VehicleEntity ? (VehicleEntity)var6 : null;
            if ((var6 instanceof VehicleEntity ? (VehicleEntity)var6 : null) == null) {
               return;
            }
         }

         VehicleEntity vehicle;
         LivingEntity var10001;
         String var10002;
         label35: {
            vehicle = var10000;
            Entity var4 = parameters.shooter;
            var10001 = var4 instanceof LivingEntity ? (LivingEntity)var4 : null;
            if (parameters.frameReference != null) {
               var10002 = parameters.frameReference.getWeaponName();
               if (var10002 != null) {
                  break label35;
               }
            }

            var10002 = "<unknown>";
         }

         recordBoundary(vehicle, var10001, var10002, boundary, detail);
      }
   }

   @JvmStatic
   public static final void record(@NotNull VehicleEntity vehicle, @Nullable LivingEntity controller, @Nullable String weaponName, @NotNull ShotResult result) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(result, "result");
      if (INSTANCE.getEnabled() && !result.isAccepted()) {
         INSTANCE.emit(vehicle, controller, weaponName, "RESULT:" + result.getReason().name());
      }
   }

   // $VF: Extended synchronized range to monitorexit
   private final void emit(VehicleEntity vehicle, LivingEntity controller, String weaponName, String reason) {
      if (this.getEnabled()) {
         UUID var10000;
         String var10001;
         UUID var10002;
         int var10003;
         String var10004;
         label70: {
            var10000 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
            var10001 = vehicle.level().dimension().location().toString();
            Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
            var10002 = controller != null ? controller.getUUID() : null;
            var10003 = vehicle.getSeatIndex((Entity)controller);
            if (weaponName != null) {
               int var21 = var10003;
               UUID var20 = var10002;
               String var19 = var10001;
               UUID var18 = var10000;
               int $i$a$_takeIf_VehicleWeaponShotDiagnostics$emit$key$1 = 0;
               boolean var22 = !StringsKt.isBlank(weaponName);
               var10000 = var18;
               var10001 = var19;
               var10002 = var20;
               var10003 = var21;
               var10004 = var22 ? weaponName : null;
               if ((var22 ? weaponName : null) != null) {
                  break label70;
               }
            }

            var10004 = "<selected>";
         }

         String var23 = var10004;
         int var24 = var10003;
         UUID var25 = var10002;
         String var26 = var10001;
         UUID var27 = var10000;
         VehicleWeaponShotDiagnostics.AttemptKey key = new VehicleWeaponShotDiagnostics.AttemptKey(var27, var26, var25, var24, var23);
         long tick = vehicle.tickCount;
         var var10 = attempts;
         boolean var31;
         synchronized (var10) {
            int $i$a$_synchronized_VehicleWeaponShotDiagnostics$emit$shouldEmit$1 = 0;
            VehicleWeaponShotDiagnostics.LastAttempt previous = (VehicleWeaponShotDiagnostics.LastAttempt)attempts.get((Object)key);
            long var30;
            if (previous != null) {
               int $i$a$_let_VehicleWeaponShotDiagnostics$emit$shouldEmit$1$elapsed$1 = 0;
               var30 = tick - previous.getTick();
            } else {
               var30 = Long.MAX_VALUE;
            }

            long elapsed = var30;
            boolean emit = previous == null || !Intrinsics.areEqual(previous.getReason(), reason) || elapsed >= 20L || elapsed < 0L;
            if (emit) {
               attempts.put(key, new VehicleWeaponShotDiagnostics.LastAttempt(tick, reason));
            }

            var31 = emit;
         }

         boolean shouldEmit = var31;
         if (shouldEmit) {
            Entity var32 = vehicle;
            Object[] var29 = new Object[]{
               "controller", controller != null ? controller.getUUID() : null, "seat", key.getSeatIndex(), "weapon", key.getWeaponName(), "reason", reason
            };
            EliteDiagnostics.record(var32, "weapon", "rejected", var29);
         }
      }
   }

      private static final class AttemptKey {
      @NotNull
      private final UUID vehicleUuid;
      @NotNull
      private final String dimension;
      @Nullable
      private final UUID controllerUuid;
      private final int seatIndex;
      @NotNull
      private final String weaponName;

      public AttemptKey(@NotNull UUID vehicleUuid, @NotNull String dimension, @Nullable UUID controllerUuid, int seatIndex, @NotNull String weaponName) {
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(weaponName, "weaponName");
         super();
         this.vehicleUuid = vehicleUuid;
         this.dimension = dimension;
         this.controllerUuid = controllerUuid;
         this.seatIndex = seatIndex;
         this.weaponName = weaponName;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      @NotNull
      public final String getDimension() {
         return this.dimension;
      }

      @Nullable
      public final UUID getControllerUuid() {
         return this.controllerUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      @NotNull
      public final String getWeaponName() {
         return this.weaponName;
      }

      @NotNull
      public final UUID component1() {
         return this.vehicleUuid;
      }

      @NotNull
      public final String component2() {
         return this.dimension;
      }

      @Nullable
      public final UUID component3() {
         return this.controllerUuid;
      }

      public final int component4() {
         return this.seatIndex;
      }

      @NotNull
      public final String component5() {
         return this.weaponName;
      }

      @NotNull
      public final VehicleWeaponShotDiagnostics.AttemptKey copy(
         @NotNull UUID vehicleUuid, @NotNull String dimension, @Nullable UUID controllerUuid, int seatIndex, @NotNull String weaponName
      ) {
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(weaponName, "weaponName");
         return new VehicleWeaponShotDiagnostics.AttemptKey(vehicleUuid, dimension, controllerUuid, seatIndex, weaponName);
      }

      // $VF: synthetic method
      public static VehicleWeaponShotDiagnostics.AttemptKey copy$default(
         VehicleWeaponShotDiagnostics.AttemptKey var0, UUID var1, String var2, UUID var3, int var4, String var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.vehicleUuid;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.dimension;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.controllerUuid;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.seatIndex;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.weaponName;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "AttemptKey(vehicleUuid="
            + this.vehicleUuid
            + ", dimension="
            + this.dimension
            + ", controllerUuid="
            + this.controllerUuid
            + ", seatIndex="
            + this.seatIndex
            + ", weaponName="
            + this.weaponName
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicleUuid.hashCode();
         result = result * 31 + this.dimension.hashCode();
         result = result * 31 + (this.controllerUuid == null ? 0 : this.controllerUuid.hashCode());
         result = result * 31 + Integer.hashCode(this.seatIndex);
         return result * 31 + this.weaponName.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleWeaponShotDiagnostics.AttemptKey var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
            return false;
         } else if (!Intrinsics.areEqual(this.controllerUuid, var2.controllerUuid)) {
            return false;
         } else {
            return this.seatIndex != var2.seatIndex ? false : Intrinsics.areEqual(this.weaponName, var2.weaponName);
         }
      }
   }

      public static enum Boundary {
      INPUT,
      SCHEDULER,
      SELECTION,
      CAN_SHOOT,
      BELT,
      PROJECTILE_ENTITY,
      PROJECTILE_PROFILE,
      INSERTION;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<VehicleWeaponShotDiagnostics.Boundary> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleWeaponShotDiagnostics.Boundary[] $values() {
         return new VehicleWeaponShotDiagnostics.Boundary[]{INPUT, SCHEDULER, SELECTION, CAN_SHOOT, BELT, PROJECTILE_ENTITY, PROJECTILE_PROFILE, INSERTION};
      }
   }

      private static final class LastAttempt {
      private final long tick;
      @NotNull
      private final String reason;

      public LastAttempt(long tick, @NotNull String reason) {
         Intrinsics.checkNotNullParameter(reason, "reason");
         super();
         this.tick = tick;
         this.reason = reason;
      }

      public final long getTick() {
         return this.tick;
      }

      @NotNull
      public final String getReason() {
         return this.reason;
      }

      public final long component1() {
         return this.tick;
      }

      @NotNull
      public final String component2() {
         return this.reason;
      }

      @NotNull
      public final VehicleWeaponShotDiagnostics.LastAttempt copy(long tick, @NotNull String reason) {
         Intrinsics.checkNotNullParameter(reason, "reason");
         return new VehicleWeaponShotDiagnostics.LastAttempt(tick, reason);
      }

      // $VF: synthetic method
      public static VehicleWeaponShotDiagnostics.LastAttempt copy$default(
         VehicleWeaponShotDiagnostics.LastAttempt var0, long var1, String var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.tick;
         }

         if ((var4 & 2) != 0) {
            var3 = var0.reason;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "LastAttempt(tick=" + this.tick + ", reason=" + this.reason + ")";
      }

      @Override
      public int hashCode() {
         int result = Long.hashCode(this.tick);
         return result * 31 + this.reason.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleWeaponShotDiagnostics.LastAttempt var2)) {
            return false;
         } else {
            return this.tick != var2.tick ? false : Intrinsics.areEqual(this.reason, var2.reason);
         }
      }
   }
}
