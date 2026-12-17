package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftMobileRadar;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentClient;
import com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot;
import com.atsuishio.superbwarfare.client.aircraft.AircraftSeekView;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RadarDisplayState {
   @NotNull
   public static final RadarDisplayState.Companion Companion = new RadarDisplayState.Companion(null);
   private final double rangeScale;
   private final double heading;
   private final double sweep;
   @NotNull
   private final List<RadarDisplayState.Contact> contacts;
   private final boolean live;
   private final boolean hasRadar;
   private final boolean emitting;
   @NotNull
   private final String mode;
   private final double ppiSweepDeg;
   private final double maxRange;
   public static final double AZIMUTH_LIMIT = 60.0;
   private static final double DEFAULT_RANGE = 2000.0;
   @NotNull
   private static final double[] SELECTABLE_SCALES;
   @NotNull
   private static final double[] SCALES;
   @JvmField
   @NotNull
   public static final RadarDisplayState STILL = new RadarDisplayState(
      1000.0, 0.0, 0.0, CollectionsKt.emptyList(), false, true, false, null, 0.0, 0.0, 896, null
   );

   @JvmOverloads
   public RadarDisplayState(
      double rangeScale,
      double heading,
      double sweep,
      @NotNull List<RadarDisplayState.Contact> contacts,
      boolean live,
      boolean hasRadar,
      boolean emitting,
      @NotNull String mode,
      double ppiSweepDeg,
      double maxRange
   ) {
      super();
      Intrinsics.checkNotNullParameter(contacts, "contacts");
      Intrinsics.checkNotNullParameter(mode, "mode");
      this.rangeScale = rangeScale;
      this.heading = heading;
      this.sweep = sweep;
      this.contacts = contacts;
      this.live = live;
      this.hasRadar = hasRadar;
      this.emitting = emitting;
      this.mode = mode;
      this.ppiSweepDeg = ppiSweepDeg;
      this.maxRange = maxRange;
   }

   // $VF: synthetic method
   public RadarDisplayState(
      double var1,
      double var3,
      double var5,
      List var7,
      boolean var8,
      boolean var9,
      boolean var10,
      String var11,
      double var12,
      double var14,
      int var16,
      DefaultConstructorMarker var17
   ) {
      this(var1, var3, var5, var7, var8, ((var16 & 32) != 0 ? (true) : var9), ((var16 & 64) != 0 ? (var8) : var10), ((var16 & 128) != 0 ? ("RWS") : var11), ((var16 & 256) != 0 ? (0.0) : var12), ((var16 & 512) != 0 ? (2000.0) : var14));
   }

   public final double getRangeScale() {
      return this.rangeScale;
   }

   public final double getHeading() {
      return this.heading;
   }

   public final double getSweep() {
      return this.sweep;
   }

   @NotNull
   public final List<RadarDisplayState.Contact> getContacts() {
      return this.contacts;
   }

   public final boolean getLive() {
      return this.live;
   }

   public final boolean getHasRadar() {
      return this.hasRadar;
   }

   public final boolean getEmitting() {
      return this.emitting;
   }

   @NotNull
   public final String getMode() {
      return this.mode;
   }

   public final double getPpiSweepDeg() {
      return this.ppiSweepDeg;
   }

   public final double getMaxRange() {
      return this.maxRange;
   }

   @NotNull
   public final RadarDisplayState.Status getStatus() {
      return !this.hasRadar
         ? RadarDisplayState.Status.NO_RADAR
         : (this.emitting && this.live ? RadarDisplayState.Status.ACTIVE : RadarDisplayState.Status.STANDBY);
   }

   public final double component1() {
      return this.rangeScale;
   }

   public final double component2() {
      return this.heading;
   }

   public final double component3() {
      return this.sweep;
   }

   @NotNull
   public final List<RadarDisplayState.Contact> component4() {
      return this.contacts;
   }

   public final boolean component5() {
      return this.live;
   }

   public final boolean component6() {
      return this.hasRadar;
   }

   public final boolean component7() {
      return this.emitting;
   }

   @NotNull
   public final String component8() {
      return this.mode;
   }

   public final double component9() {
      return this.ppiSweepDeg;
   }

   public final double component10() {
      return this.maxRange;
   }

   @NotNull
   public final RadarDisplayState copy(
      double rangeScale,
      double heading,
      double sweep,
      @NotNull List<RadarDisplayState.Contact> contacts,
      boolean live,
      boolean hasRadar,
      boolean emitting,
      @NotNull String mode,
      double ppiSweepDeg,
      double maxRange
   ) {
      Intrinsics.checkNotNullParameter(contacts, "contacts");
      Intrinsics.checkNotNullParameter(mode, "mode");
      return new RadarDisplayState(rangeScale, heading, sweep, contacts, live, hasRadar, emitting, mode, ppiSweepDeg, maxRange);
   }

   // $VF: synthetic method
   public static RadarDisplayState copy$default(
      RadarDisplayState var0,
      double var1,
      double var3,
      double var5,
      List var7,
      boolean var8,
      boolean var9,
      boolean var10,
      String var11,
      double var12,
      double var14,
      int var16,
      Object var17
   ) {
      if ((var16 & 1) != 0) {
         var1 = var0.rangeScale;
      }

      if ((var16 & 2) != 0) {
         var3 = var0.heading;
      }

      if ((var16 & 4) != 0) {
         var5 = var0.sweep;
      }

      if ((var16 & 8) != 0) {
         var7 = var0.contacts;
      }

      if ((var16 & 16) != 0) {
         var8 = var0.live;
      }

      if ((var16 & 32) != 0) {
         var9 = var0.hasRadar;
      }

      if ((var16 & 64) != 0) {
         var10 = var0.emitting;
      }

      if ((var16 & 128) != 0) {
         var11 = var0.mode;
      }

      if ((var16 & 256) != 0) {
         var12 = var0.ppiSweepDeg;
      }

      if ((var16 & 512) != 0) {
         var14 = var0.maxRange;
      }

      return var0.copy(var1, var3, var5, var7, var8, var9, var10, var11, var12, var14);
   }

   @NotNull
   @Override
   public String toString() {
      return "RadarDisplayState(rangeScale="
         + this.rangeScale
         + ", heading="
         + this.heading
         + ", sweep="
         + this.sweep
         + ", contacts="
         + this.contacts
         + ", live="
         + this.live
         + ", hasRadar="
         + this.hasRadar
         + ", emitting="
         + this.emitting
         + ", mode="
         + this.mode
         + ", ppiSweepDeg="
         + this.ppiSweepDeg
         + ", maxRange="
         + this.maxRange
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.rangeScale);
      result = result * 31 + Double.hashCode(this.heading);
      result = result * 31 + Double.hashCode(this.sweep);
      result = result * 31 + this.contacts.hashCode();
      result = result * 31 + Boolean.hashCode(this.live);
      result = result * 31 + Boolean.hashCode(this.hasRadar);
      result = result * 31 + Boolean.hashCode(this.emitting);
      result = result * 31 + this.mode.hashCode();
      result = result * 31 + Double.hashCode(this.ppiSweepDeg);
      return result * 31 + Double.hashCode(this.maxRange);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RadarDisplayState var2)) {
         return false;
      } else if (Double.compare(this.rangeScale, var2.rangeScale) != 0) {
         return false;
      } else if (Double.compare(this.heading, var2.heading) != 0) {
         return false;
      } else if (Double.compare(this.sweep, var2.sweep) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.contacts, var2.contacts)) {
         return false;
      } else if (this.live != var2.live) {
         return false;
      } else if (this.hasRadar != var2.hasRadar) {
         return false;
      } else if (this.emitting != var2.emitting) {
         return false;
      } else if (!Intrinsics.areEqual(this.mode, var2.mode)) {
         return false;
      } else {
         return Double.compare(this.ppiSweepDeg, var2.ppiSweepDeg) != 0 ? false : Double.compare(this.maxRange, var2.maxRange) == 0;
      }
   }

   @JvmOverloads
   public RadarDisplayState(
      double rangeScale,
      double heading,
      double sweep,
      @NotNull List<RadarDisplayState.Contact> contacts,
      boolean live,
      boolean hasRadar,
      boolean emitting,
      @NotNull String mode,
      double ppiSweepDeg
   ) {
      this(rangeScale, heading, sweep, contacts, live, hasRadar, emitting, mode, ppiSweepDeg, 0.0, 512, null);
      Intrinsics.checkNotNullParameter(contacts, "contacts");
      Intrinsics.checkNotNullParameter(mode, "mode");
   }

   @JvmOverloads
   public RadarDisplayState(
      double rangeScale,
      double heading,
      double sweep,
      @NotNull List<RadarDisplayState.Contact> contacts,
      boolean live,
      boolean hasRadar,
      boolean emitting,
      @NotNull String mode
   ) {
      this(rangeScale, heading, sweep, contacts, live, hasRadar, emitting, mode, 0.0, 0.0, 768, null);
      Intrinsics.checkNotNullParameter(contacts, "contacts");
      Intrinsics.checkNotNullParameter(mode, "mode");
   }

   @JvmOverloads
   public RadarDisplayState(
      double rangeScale, double heading, double sweep, @NotNull List<RadarDisplayState.Contact> contacts, boolean live, boolean hasRadar, boolean emitting
   ) {
      this(rangeScale, heading, sweep, contacts, live, hasRadar, emitting, null, 0.0, 0.0, 896, null);
      Intrinsics.checkNotNullParameter(contacts, "contacts");
   }

   @JvmOverloads
   public RadarDisplayState(double rangeScale, double heading, double sweep, @NotNull List<RadarDisplayState.Contact> contacts, boolean live, boolean hasRadar) {
      this(rangeScale, heading, sweep, contacts, live, hasRadar, false, null, 0.0, 0.0, 960, null);
      Intrinsics.checkNotNullParameter(contacts, "contacts");
   }

   @JvmOverloads
   public RadarDisplayState(double rangeScale, double heading, double sweep, @NotNull List<RadarDisplayState.Contact> contacts, boolean live) {
      this(rangeScale, heading, sweep, contacts, live, false, false, null, 0.0, 0.0, 992, null);
      Intrinsics.checkNotNullParameter(contacts, "contacts");
   }

   @JvmStatic
   @NotNull
   public static final RadarDisplayState.Status resolveStatus(boolean hasRadarDefinition, boolean isEmitting, boolean radarOffFlag) {
      return Companion.resolveStatus(hasRadarDefinition, isEmitting, radarOffFlag);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final RadarDisplayState sample(
      @NotNull VehicleEntity vehicle, float partialTick, @Nullable Double rangeOverride, @NotNull String modeOverride, boolean full360
   ) {
      return Companion.sample(vehicle, partialTick, rangeOverride, modeOverride, full360);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final RadarDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick, @Nullable Double rangeOverride, @NotNull String modeOverride) {
      return Companion.sample(vehicle, partialTick, rangeOverride, modeOverride);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final RadarDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick, @Nullable Double rangeOverride) {
      return Companion.sample(vehicle, partialTick, rangeOverride);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final RadarDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick) {
      return Companion.sample(vehicle, partialTick);
   }

   static {
      double[] var0 = new double[]{500.0, 1000.0, 2000.0, 4000.0};
      SELECTABLE_SCALES = var0;
      var0 = new double[]{250.0, 500.0, 1000.0, 2000.0, 4000.0};
      SCALES = var0;
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final double[] getSELECTABLE_SCALES() {
         return RadarDisplayState.SELECTABLE_SCALES;
      }

      @JvmStatic
      @NotNull
      public final RadarDisplayState.Status resolveStatus(boolean hasRadarDefinition, boolean isEmitting, boolean radarOffFlag) {
         return !hasRadarDefinition
            ? RadarDisplayState.Status.NO_RADAR
            : (isEmitting && !radarOffFlag ? RadarDisplayState.Status.ACTIVE : RadarDisplayState.Status.STANDBY);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final RadarDisplayState sample(
         @NotNull VehicleEntity vehicle, float partialTick, @Nullable Double rangeOverride, @NotNull String modeOverride, boolean full360
      ) {
         Object status = null;
         Object var141 = null;
         double var140 = 0.0;
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(modeOverride, "modeOverride");
         Level level = vehicle.level();
         RadarDisplayState.Companion hasRadarDef = this;

         Object $this$sample_u24lambda_u240;
         try {
            $this$sample_u24lambda_u240 = hasRadarDef;
            int $i$a$_runCatching_RadarDisplayState$Companion$sample$radar$1 = 0;
            JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
            $this$sample_u24lambda_u240 = (var10000 != null ? var10000.getAsJsonObject("Radar") : null);
         } catch (Throwable var83) {
            $this$sample_u24lambda_u240 = (ResultKt.createFailure(var83));
         }

         JsonObject radar;
         boolean var137;
         label427: {
            radar = (JsonObject)((($this$sample_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$sample_u24lambda_u240);
            if (radar != null) {
               JsonElement var136 = radar.get("Enabled");
               if (var136 != null) {
                  var137 = var136.getAsBoolean();
                  break label427;
               }
            }

            var137 = false;
         }

         boolean hasRadarDefx = var137 || AircraftMobileRadar.hasRadar(vehicle);
         RadarDisplayState.Companion var87 = this;

         Object $this$sample_u24lambda_u241;
         try {
            $this$sample_u24lambda_u241 = var87;
            int $i$a$_runCatching_RadarDisplayState$Companion$sample$radarOffFlag$1 = 0;
            $this$sample_u24lambda_u241 = (vehicle.getPersistentData().getBoolean("FfaRadarOff"));
         } catch (Throwable var82) {
            $this$sample_u24lambda_u241 = (ResultKt.createFailure(var82));
         }

         label416: {
            Boolean var91 = false;
            boolean radarOffFlag = (Boolean)((($this$sample_u24lambda_u241) instanceof kotlin.Result.Failure) ? var91 : $this$sample_u24lambda_u241);
            status = this.resolveStatus(hasRadarDefx, vehicle.isRadarEmitting(), radarOffFlag);
            if (radar != null) {
               JsonElement var138 = radar.get("Range");
               if (var138 != null) {
                  Double heading = var138.getAsDouble();
                  double it = heading.doubleValue();
                  int $i$a$_takeIf_RadarDisplayState$Companion$sample$range$1 = 0;
                  Double var139 = it > 0.0 && !Double.isInfinite(it) && !Double.isNaN(it) ? heading : null;
                  if (var139 != null) {
                     var140 = var139;
                     break label416;
                  }
               }
            }

            var140 = 2000.0;
         }

         double range = var140;
         double[] $this$firstOrNull$iv = RadarDisplayState.SCALES;
         int $i$f$firstOrNull = 0;
         int var95 = 0;
         int time = $this$firstOrNull$iv.length;

         while (true) {
            if (var95 >= time) {
               var141 = null;
               break;
            }

            double element$iv = $this$firstOrNull$iv[var95];
            int $i$a$_firstOrNull_RadarDisplayState$Companion$sample$maxScale$1 = 0;
            if (element$iv >= range) {
               var141 = element$iv;
               break;
            }

            var95++;
         }

         double maxScale = var141 != null ? ((Number)var141).doubleValue() : ArraysKt.last(RadarDisplayState.SCALES);
         Float var96 = vehicle.getResolvedChassisYaw(partialTick);
         float it = var96.floatValue();
         int $i$a$_takeIf_RadarDisplayState$Companion$sample$yaw$1 = 0;
         Float var142 = !Float.isInfinite(it) && !Float.isNaN(it) ? var96 : null;
         double yaw = var142 != null ? var142.floatValue() : Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot());
         double heading = Mth.positiveModulo(yaw + 180.0, 360.0);
         double timex = Util.getMillis() / 50.0;
         double ppiSweepDeg = timex * 9.0 % 360.0;
         if (status != RadarDisplayState.Status.ACTIVE) {
            double shownScale = rangeOverride != null ? RangesKt.coerceIn((double)rangeOverride, 250.0, maxScale) : Math.min(1000.0, maxScale);
            return new RadarDisplayState(
               shownScale, heading, 0.0, CollectionsKt.emptyList(), false, status != RadarDisplayState.Status.NO_RADAR, false, modeOverride, ppiSweepDeg, range
            );
         } else {
            double var154 = 0.0;
            Object var150 = null;
            Entity var148 = null;
            UUID var145 = null;
            double ox;
            double oy;
            double oz;
            Entity lockedEntity;
            label380: {
               ox = Mth.lerp(partialTick, vehicle.xo, vehicle.getX());
               oy = Mth.lerp(partialTick, vehicle.yo, vehicle.getY());
               oz = Mth.lerp(partialTick, vehicle.zo, vehicle.getZ());
               lockedEntity = ClientEventHandler.lockOnVehicle ? ClientEventHandler.lockingEntityVehicle : null;
               AircraftArmamentSnapshot var143 = AircraftArmamentClient.getVehicleSnapshot(vehicle);
               if (var143 != null) {
                  AircraftSeekView var144 = var143.getSeek();
                  if (var144 != null) {
                     var145 = var144.getTarget();
                     break label380;
                  }
               }

               var145 = null;
            }

            UUID seekLockedUuid = var145;
            UUID var146 = seekLockedUuid;
            if (seekLockedUuid == null) {
               var146 = lockedEntity != null ? lockedEntity.getUUID() : null;
            }

            UUID lockedUuid;
            ArrayList out;
            HashSet seen;
            LocalPlayer self;
            label374: {
               lockedUuid = var146;
               out = new ArrayList();
               seen = new HashSet();
               seen.add(vehicle.getUUID().toString());
               self = Minecraft.getInstance().player;
               if (self != null) {
                  int $i$a$_takeIf_RadarDisplayState$Companion$sample$selfCrew$1 = 0;
                  LocalPlayer var147 = self.getVehicle() == vehicle ? self : null;
                  if (var147 != null) {
                     var148 = (Entity)var147;
                     break label374;
                  }
               }

               var148 = vehicle.getFirstPassenger();
            }

            Entity selfCrew;
            double azLimit;
            label367: {
               selfCrew = ((Entity)var148);
               azLimit = full360 ? 180.0 : 60.0;
               ClientLevel var149 = level instanceof ClientLevel ? (ClientLevel)level : null;
               if ((level instanceof ClientLevel ? (ClientLevel)level : null) != null) {
                  var150 = var149.entitiesForRendering();
                  if (var150 != null) {
                     break label367;
                  }
               }

               var150 = CollectionsKt.emptyList();
            }

            for (Entity e : (Iterable<Entity>)var150) {
               if (e != vehicle && !e.isRemoved()) {
                  if (e instanceof VehicleEntity) {
                     if (FarVehicleClient.INSTANCE.shouldUseRenderCopy((VehicleEntity)e)) {
                        continue;
                     }

                     seen.add(((VehicleEntity)e).getUUID().toString());
                  }

                  Entity var151;
                  if (e instanceof VehicleEntity && !((VehicleEntity)e).isWreck()) {
                     var151 = e;
                  } else {
                     if (!(e instanceof Player) || e == self || ((Player)e).getVehicle() != null || ((Player)e).isSpectator() || ((Player)e).onGround()) {
                        continue;
                     }

                     var151 = e;
                  }

                  Entity target = var151;
                  double dx = target.getX() - ox;
                  double dz = target.getZ() - oz;
                  double horizontal = Math.sqrt(dx * dx + dz * dz);
                  if (!(horizontal > range) && !(horizontal < 4.0)) {
                     double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
                     double bearing = Mth.wrapDegrees(targetYaw - yaw);
                     if (!(Math.abs(bearing) > azLimit)) {
                        double dy = target.getY() - oy;
                        boolean air = !target.onGround()
                           && (
                              !(target instanceof VehicleEntity)
                                 || ((VehicleEntity)target).isFixedWingFlightVehicle()
                                 || ((VehicleEntity)target).getY()
                                       - level.getHeight(Types.MOTION_BLOCKING, ((VehicleEntity)target).getBlockX(), ((VehicleEntity)target).getBlockZ())
                                    > 4.0
                           );
                        Vec3 rel = target.getDeltaMovement().subtract(vehicle.getDeltaMovement());
                        double closing = -(rel.x * dx + rel.z * dz) / horizontal * 20.0 * 3.6;
                        boolean isLocked = target == lockedEntity || seekLockedUuid != null && Intrinsics.areEqual(target.getUUID(), seekLockedUuid);
                        boolean friendly = this.isFriendly(vehicle, selfCrew, target);
                        out.add(new RadarDisplayState.Contact(bearing, horizontal, dy, air, isLocked, closing, friendly));
                     }
                  }
               }
            }

            if (FarVehicleClient.INSTANCE.currentLevel() == level) {
               for (FarVehicleStore.Entry entry : FarVehicleClient.INSTANCE.getStore().values()) {
                  FarVehicleSnapshot snap = entry.getCurrent();
                  if (!snap.getWreck() && seen.add(snap.getUuid())) {
                     double dx = snap.getX() - ox;
                     double dz = snap.getZ() - oz;
                     double horizontal = Math.sqrt(dx * dx + dz * dz);
                     if (!Double.isInfinite(horizontal) && !Double.isNaN(horizontal) && !(horizontal > range) && !(horizontal < 4.0)) {
                        double targetYaw = Math.toDegrees(Math.atan2(-dx, dz));
                        double bearing = Mth.wrapDegrees(targetYaw - yaw);
                        if (!(Math.abs(bearing) > azLimit)) {
                           double dy = snap.getY() - oy;
                           double relX = snap.getMotionX() - vehicle.getDeltaMovement().x;
                           double relZ = snap.getMotionZ() - vehicle.getDeltaMovement().z;
                           double closing = -(relX * dx + relZ * dz) / horizontal * 20.0 * 3.6;
                           boolean isLocked = lockedUuid != null && Intrinsics.areEqual(snap.getUuid(), lockedUuid.toString());
                           out.add(new RadarDisplayState.Contact(bearing, horizontal, dy, !snap.getGrounded(), isLocked, closing, false));
                        }
                     }
                  }
               }
            }

            double sweep;
            label468: {
               Object var153 = null;
               double phase = timex % 40.0 / 20.0;
               sweep = phase < 1.0 ? -60.0 + phase * 2 * 60.0 : 60.0 - (phase - 1.0) * 2 * 60.0;
               if (rangeOverride != null) {
                  double $this$filter$iv = rangeOverride;
                  if (!Double.isInfinite($this$filter$iv) && !Double.isNaN($this$filter$iv) && rangeOverride > 0.0) {
                     var154 = RangesKt.coerceIn((double)rangeOverride, 250.0, Math.max(maxScale, 4000.0));
                     break label468;
                  }
               }

               Iterator $i$f$filterTo = out.iterator();
               Double var152;
               if (!$i$f$filterTo.hasNext()) {
                  var152 = null;
               } else {
                  RadarDisplayState.Contact itx = (RadarDisplayState.Contact)$i$f$filterTo.next();
                  int $i$a$_maxOfOrNull_RadarDisplayState$Companion$sample$scale$farthest$1 = 0;
                  double var126 = itx.getRange();

                  while ($i$f$filterTo.hasNext()) {
                     RadarDisplayState.Contact itxx = (RadarDisplayState.Contact)$i$f$filterTo.next();
                     int $i$a$_maxOfOrNull_RadarDisplayState$Companion$sample$scale$farthest$1x = 0;
                     double var133 = itxx.getRange();
                     var126 = Math.max(var126, var133);
                  }

                  var152 = var126;
               }

               double farthest = var152 != null ? var152 : 0.0;
               double[] $this$firstOrNull$ivx = RadarDisplayState.SCALES;
               int $i$f$firstOrNullx = 0;
               int var121 = 0;
               int var123 = $this$firstOrNull$ivx.length;

               while (true) {
                  if (var121 >= var123) {
                     var153 = null;
                     break;
                  }

                  double element$iv = $this$firstOrNull$ivx[var121];
                  int $i$a$_firstOrNull_RadarDisplayState$Companion$sample$scale$1 = 0;
                  if (element$iv >= Math.max(250.0, farthest * 1.3) && element$iv <= maxScale) {
                     var153 = element$iv;
                     break;
                  }

                  var121++;
               }

               var154 = var153 != null ? ((Number)var153).doubleValue() : maxScale;
            }

            double scale = var154;
            Iterable var111 = out;
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : var111) {
               RadarDisplayState.Contact itx = (RadarDisplayState.Contact)element$iv$iv;
               int $i$a$_filter_RadarDisplayState$Companion$sample$1 = 0;
               if (itx.getRange() <= scale) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            List var66 = (List)destination$iv$iv;
            boolean var72 = true;
            boolean var73 = true;
            boolean var74 = true;
            return new RadarDisplayState(scale, heading, sweep, var66, var74, var73, var72, modeOverride, ppiSweepDeg, range);
         }
      }

      // $VF: synthetic method
      public static RadarDisplayState sample$default(
         RadarDisplayState.Companion var0, VehicleEntity var1, float var2, Double var3, String var4, boolean var5, int var6, Object var7
      ) {
         if ((var6 & 4) != 0) {
            var3 = null;
         }

         if ((var6 & 8) != 0) {
            var4 = "RWS";
         }

         if ((var6 & 16) != 0) {
            var5 = false;
         }

         return var0.sample(var1, var2, var3, var4, var5);
      }

      private final boolean isFriendly(VehicleEntity selfVehicle, Entity selfCrew, Entity target) {
         if (com.atsuishio.superbwarfare.compat.SteelPactFactionBridge.areFriendly(selfCrew != null ? selfCrew : selfVehicle, target)) {
            return true;
         }
         if (selfVehicle.getTeam() != null && target.isAlliedTo(selfVehicle)) {
            return true;
         } else {
            if (selfCrew != null && selfCrew.getTeam() != null) {
               if (target.isAlliedTo(selfCrew)) {
                  return true;
               }

               if (target instanceof VehicleEntity) {
                  ImmutableList var10000 = target.passengers;
                  Intrinsics.checkNotNullExpressionValue(target.passengers, "passengers");
                  Iterable $this$any$iv = (Iterable)var10000;
                  int $i$f$any = 0;
                  boolean var10;
                  if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                     var10 = false;
                  } else {
                     Iterator var6 = $this$any$iv.iterator();

                     while (true) {
                        if (!var6.hasNext()) {
                           var10 = false;
                           break;
                        }

                        Object element$iv = var6.next();
                        Entity it = (Entity)element$iv;
                        int $i$a$_any_RadarDisplayState$Companion$isFriendly$1 = 0;
                        if (it.isAlliedTo(selfCrew)) {
                           var10 = true;
                           break;
                        }
                     }
                  }

                  if (var10) {
                     return true;
                  }
               }
            }

            return false;
         }
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final RadarDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick, @Nullable Double rangeOverride, @NotNull String modeOverride) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(modeOverride, "modeOverride");
         return sample$default(this, vehicle, partialTick, rangeOverride, modeOverride, false, 16, null);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final RadarDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick, @Nullable Double rangeOverride) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return sample$default(this, vehicle, partialTick, rangeOverride, null, false, 24, null);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final RadarDisplayState sample(@NotNull VehicleEntity vehicle, float partialTick) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return sample$default(this, vehicle, partialTick, null, null, false, 28, null);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Contact {
      private final double bearing;
      private final double range;
      private final double relativeAltitude;
      private final boolean air;
      private final boolean locked;
      private final double closing;
      private final boolean friendly;

      @JvmOverloads
      public Contact(double bearing, double range, double relativeAltitude, boolean air, boolean locked, double closing, boolean friendly) {
         this.bearing = bearing;
         this.range = range;
         this.relativeAltitude = relativeAltitude;
         this.air = air;
         this.locked = locked;
         this.closing = closing;
         this.friendly = friendly;
      }

      // $VF: synthetic method
      public Contact(double var1, double var3, double var5, boolean var7, boolean var8, double var9, boolean var11, int var12, DefaultConstructorMarker var13) {
      this(var1, var3, var5, var7, var8, var9, ((var12 & 64) != 0 ? (false) : var11));
   }

      public final double getBearing() {
         return this.bearing;
      }

      public final double getRange() {
         return this.range;
      }

      public final double getRelativeAltitude() {
         return this.relativeAltitude;
      }

      public final boolean getAir() {
         return this.air;
      }

      public final boolean getLocked() {
         return this.locked;
      }

      public final double getClosing() {
         return this.closing;
      }

      public final boolean getFriendly() {
         return this.friendly;
      }

      public final double component1() {
         return this.bearing;
      }

      public final double component2() {
         return this.range;
      }

      public final double component3() {
         return this.relativeAltitude;
      }

      public final boolean component4() {
         return this.air;
      }

      public final boolean component5() {
         return this.locked;
      }

      public final double component6() {
         return this.closing;
      }

      public final boolean component7() {
         return this.friendly;
      }

      @NotNull
      public final RadarDisplayState.Contact copy(
         double bearing, double range, double relativeAltitude, boolean air, boolean locked, double closing, boolean friendly
      ) {
         return new RadarDisplayState.Contact(bearing, range, relativeAltitude, air, locked, closing, friendly);
      }

      // $VF: synthetic method
      public static RadarDisplayState.Contact copy$default(
         RadarDisplayState.Contact var0, double var1, double var3, double var5, boolean var7, boolean var8, double var9, boolean var11, int var12, Object var13
      ) {
         if ((var12 & 1) != 0) {
            var1 = var0.bearing;
         }

         if ((var12 & 2) != 0) {
            var3 = var0.range;
         }

         if ((var12 & 4) != 0) {
            var5 = var0.relativeAltitude;
         }

         if ((var12 & 8) != 0) {
            var7 = var0.air;
         }

         if ((var12 & 16) != 0) {
            var8 = var0.locked;
         }

         if ((var12 & 32) != 0) {
            var9 = var0.closing;
         }

         if ((var12 & 64) != 0) {
            var11 = var0.friendly;
         }

         return var0.copy(var1, var3, var5, var7, var8, var9, var11);
      }

      @NotNull
      @Override
      public String toString() {
         return "Contact(bearing="
            + this.bearing
            + ", range="
            + this.range
            + ", relativeAltitude="
            + this.relativeAltitude
            + ", air="
            + this.air
            + ", locked="
            + this.locked
            + ", closing="
            + this.closing
            + ", friendly="
            + this.friendly
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.bearing);
         result = result * 31 + Double.hashCode(this.range);
         result = result * 31 + Double.hashCode(this.relativeAltitude);
         result = result * 31 + Boolean.hashCode(this.air);
         result = result * 31 + Boolean.hashCode(this.locked);
         result = result * 31 + Double.hashCode(this.closing);
         return result * 31 + Boolean.hashCode(this.friendly);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RadarDisplayState.Contact var2)) {
            return false;
         } else if (Double.compare(this.bearing, var2.bearing) != 0) {
            return false;
         } else if (Double.compare(this.range, var2.range) != 0) {
            return false;
         } else if (Double.compare(this.relativeAltitude, var2.relativeAltitude) != 0) {
            return false;
         } else if (this.air != var2.air) {
            return false;
         } else if (this.locked != var2.locked) {
            return false;
         } else {
            return Double.compare(this.closing, var2.closing) != 0 ? false : this.friendly == var2.friendly;
         }
      }

      @JvmOverloads
      public Contact(double bearing, double range, double relativeAltitude, boolean air, boolean locked, double closing) {
         this(bearing, range, relativeAltitude, air, locked, closing, false, 64, null);
      }
   }

      public static enum Status {
      NO_RADAR,
      STANDBY,
      ACTIVE;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<RadarDisplayState.Status> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final RadarDisplayState.Status[] $values() {
         return new RadarDisplayState.Status[]{NO_RADAR, STANDBY, ACTIVE};
      }
   }
}
