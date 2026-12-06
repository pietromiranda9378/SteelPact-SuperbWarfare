package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftLoadoutLoad {
   @NotNull
   public static final AircraftLoadoutLoad INSTANCE = new AircraftLoadoutLoad();
   @NotNull
   public static final String DRAG_AREA = "DragAreaM2";
   public static final double AIR_DENSITY = 1.225;
   private static final double ROLL_GYRATION_SEMI_SPAN = 0.38;
   private static final double OUTER_STATION_SPAN = 0.7;
   private static final double RACK_DRAG_PER_KG = 2.0E-4;

   private AircraftLoadoutLoad() {
   }

   @NotNull
   public final AircraftLoadoutLoad.Effect effect(double referenceMassKg, @NotNull AircraftLoadoutLoad.Load load) {
      Intrinsics.checkNotNullParameter(load, "load");
      if (referenceMassKg > 0.0 && !Double.isInfinite(referenceMassKg) && !Double.isNaN(referenceMassKg) && load.getMassKg() > 0.0) {
         double total = referenceMassKg + load.getMassKg();
         double massScale = referenceMassKg / total;
         double semiSpan = load.getSemiSpan() / 0.7;
         double airframeInertia = referenceMassKg * Math.pow(0.38 * semiSpan, 2);
         double rollScale = airframeInertia > 0.0 ? airframeInertia / (airframeInertia + load.getRollInertiaKgM2()) : 1.0;
         return new AircraftLoadoutLoad.Effect(
            massScale, massScale, RangesKt.coerceIn(rollScale, 0.2, 1.0), 0.6125 * RangesKt.coerceAtLeast(load.getDragAreaM2(), 0.0) / total
         );
      } else {
         return AircraftLoadoutLoad.Effect.NONE;
      }
   }

   @JvmStatic
   @NotNull
   public static final AircraftLoadoutLoad.Load of(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
      if (var10000 == null) {
         return AircraftLoadoutLoad.Load.EMPTY;
      } else {
         JsonObject definition = var10000;
         double mass = 0.0;
         double drag = 0.0;
         double inertia = 0.0;
         double span = 0.0;

         for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(definition)) {
            String id = mount.get("Id").getAsString();
            List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
            JsonElement var31 = mount.get("Internal");
            if (var31 != null ? !var31.getAsBoolean() : true) {
               Iterator capacity = positions.iterator();
               if (!capacity.hasNext()) {
                  throw new NoSuchElementException();
               }

               Vec3 it = (Vec3)capacity.next();
               int $i$a$_maxOf_AircraftLoadoutLoad$of$1 = 0;
               double share = Math.abs(it.x);

               while (capacity.hasNext()) {
                  Vec3 itx = (Vec3)capacity.next();
                  int $i$a$_maxOf_AircraftLoadoutLoad$of$1x = 0;
                  double index = Math.abs(itx.x);
                  share = Math.max(share, index);
               }

               span = Math.max(span, share);
            }

            AircraftArmamentManager var32 = AircraftArmamentManager.INSTANCE;
            Intrinsics.checkNotNull(id);
            var10000 = var32.equippedStore$superbwarfare(vehicle, id);
            if (var10000 != null) {
               JsonObject store = var10000;
               int capacity = AircraftArmamentManager.INSTANCE.mountCapacity$superbwarfare(vehicle, id);
               if (capacity > 0) {
                  JsonElement var34 = store.get("Capacity");
                  int perRound = RangesKt.coerceAtLeast(var34 != null ? var34.getAsInt() : 1, 1);
                  int copies = RangesKt.coerceAtLeast(capacity / (perRound * positions.size()), 1);
                  double share = INSTANCE.released(store) ? (double)AircraftArmamentManager.INSTANCE.mountRemaining$superbwarfare(vehicle, id) / capacity : 1.0;
                  AircraftLoadoutLoad var35 = INSTANCE;
                  JsonElement var10004 = mount.get("Internal");
                  Pair each = var35.mountLoad(store, copies, share, var10004 != null ? var10004.getAsBoolean() : false);
                  Iterator var29 = AircraftArmamentRegistry.INSTANCE.storePositions(mount, store).iterator();

                  while (var29.hasNext()) {
                     int index = ((Number)var29.next()).intValue();
                     Vec3 p = (Vec3)positions.get(index);
                     mass += ((Number)each.getFirst()).doubleValue();
                     drag += ((Number)each.getSecond()).doubleValue();
                     inertia += ((Number)each.getFirst()).doubleValue() * p.x * p.x;
                  }
               }
            }
         }

         return new AircraftLoadoutLoad.Load(mass, drag, inertia, span);
      }
   }

   public final boolean released(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      String[] var2 = new String[]{"BOMB", "AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "CRUISE", "LASER_GUIDED", "COMMAND_GUIDED"};
      Iterable var10000 = SetsKt.setOf(var2);
      JsonElement var10001 = store.get("Category");
      return CollectionsKt.contains(var10000, var10001 != null ? var10001.getAsString() : null);
   }

   @NotNull
   public final Pair<Double, Double> mountLoad(@NotNull JsonObject store, int copies, double share, boolean internal) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("RackMassKg");
      double rack = var10000 != null ? var10000.getAsDouble() : 0.0;
      double full = AircraftArmamentRegistry.INSTANCE.selectionMassKg(store, copies);
      double payload = RangesKt.coerceAtLeast(full - rack, 0.0) * (this.released(store) ? RangesKt.coerceIn(share, 0.0, 1.0) : 1.0);
      if (internal) {
         return TuplesKt.to(payload + rack, 0.0);
      } else {
         Double var27 = 0.0;
         label75: {
            var10000 = store.get("DragAreaM2");
            if (var10000 != null) {
               JsonElement drag = var10000;
               int $i$a$_takeIf_AircraftLoadoutLoad$mountLoad$authored$1 = 0;
               var10000 = drag.isJsonPrimitive() && drag.getAsJsonPrimitive().isNumber() ? drag : null;
               if (var10000 != null) {
                  Double var24 = var10000.getAsDouble();
                  double it = var24.doubleValue();
                  int $i$a$_takeIf_AircraftLoadoutLoad$mountLoad$authored$2 = 0;
                  var27 = !Double.isInfinite(it) && !Double.isNaN(it) && it >= 0.0 ? var24 : null;
                  break label75;
               }
            }

            var27 = null;
         }

         Double authored = var27;
         double dragPerCopy = authored != null ? authored : this.estimatedDragArea(store, full / copies);
         double drag = dragPerCopy * copies * (this.released(store) ? RangesKt.coerceIn(share, 0.0, 1.0) : 1.0) + (rack > 0.0 ? 2.0E-4 * rack : 0.0);
         return TuplesKt.to(payload + rack, drag);
      }
   }

   public final double estimatedDragArea(@NotNull JsonObject store, double massKg) {
      Intrinsics.checkNotNullParameter(store, "store");
      if (!(massKg > 0.0)) {
         return 0.0;
      } else {
         double var7;
         label75: {
            label74: {
               label73: {
                  JsonElement var10000 = store.get("Category");
                  String var6 = var10000 != null ? var10000.getAsString() : null;
                  if (var6 != null) {
                     switch (var6.hashCode()) {
                        case -1499952900:
                           if (var6.equals("LASER_GUIDED")) {
                              break label74;
                           }
                           break;
                        case -1194581675:
                           if (var6.equals("ECM_POD")) {
                              break label73;
                           }
                           break;
                        case -1150626692:
                           if (var6.equals("COMMAND_GUIDED")) {
                              break label74;
                           }
                           break;
                        case -912900581:
                           if (var6.equals("AIR_TO_AIR")) {
                              break label74;
                           }
                           break;
                        case -778408493:
                           if (var6.equals("FUEL_TANK")) {
                              var7 = 4.0E-4;
                              break label75;
                           }
                           break;
                        case -682735377:
                           if (var6.equals("GUN_TURRET")) {
                              var7 = 0.0;
                              break label75;
                           }
                           break;
                        case -308208906:
                           if (var6.equals("AIR_TO_GROUND")) {
                              break label74;
                           }
                           break;
                        case 327883716:
                           if (var6.equals("ANTI_RADIATION")) {
                              break label74;
                           }
                           break;
                        case 626485945:
                           if (var6.equals("MISSILE_LAUNCHER")) {
                              var7 = 0.002;
                              break label75;
                           }
                           break;
                        case 714151482:
                           if (var6.equals("ROCKET_POD")) {
                              var7 = 0.004;
                              break label75;
                           }
                           break;
                        case 859725131:
                           if (var6.equals("VISUAL_ONLY")) {
                              var7 = 8.0E-4;
                              break label75;
                           }
                           break;
                        case 1046754540:
                           if (var6.equals("ELECTRONIC_SUPPORT")) {
                              break label73;
                           }
                           break;
                        case 1096673926:
                           if (var6.equals("GUN_POD")) {
                              var7 = 0.002;
                              break label75;
                           }
                           break;
                        case 1407399287:
                           if (var6.equals("TARGETING_POD")) {
                              break label73;
                           }
                           break;
                        case 1996486869:
                           if (var6.equals("CRUISE")) {
                              break label74;
                           }
                     }
                  }

                  var7 = 8.0E-4;
                  break label75;
               }

               var7 = 0.0012;
               break label75;
            }

            var7 = 6.0E-4;
         }

         double k = var7;
         return k * Math.pow(massKg, 0.6666666666666666);
      }
   }

      public static final class Effect {
      @NotNull
      public static final AircraftLoadoutLoad.Effect.Companion Companion = new AircraftLoadoutLoad.Effect.Companion(null);
      private final double thrustScale;
      private final double liftScale;
      private final double rollScale;
      private final double extraParasiteDragPerMetre;
      @JvmField
      @NotNull
      public static final AircraftLoadoutLoad.Effect NONE = new AircraftLoadoutLoad.Effect(1.0, 1.0, 1.0, 0.0);

      public Effect(double thrustScale, double liftScale, double rollScale, double extraParasiteDragPerMetre) {
         this.thrustScale = thrustScale;
         this.liftScale = liftScale;
         this.rollScale = rollScale;
         this.extraParasiteDragPerMetre = extraParasiteDragPerMetre;
      }

      public final double getThrustScale() {
         return this.thrustScale;
      }

      public final double getLiftScale() {
         return this.liftScale;
      }

      public final double getRollScale() {
         return this.rollScale;
      }

      public final double getExtraParasiteDragPerMetre() {
         return this.extraParasiteDragPerMetre;
      }

      public final double parasiteDragPerMetre(double simulationLengthScale) {
         return simulationLengthScale > 0.0 ? this.extraParasiteDragPerMetre / simulationLengthScale : 0.0;
      }

      public final double component1() {
         return this.thrustScale;
      }

      public final double component2() {
         return this.liftScale;
      }

      public final double component3() {
         return this.rollScale;
      }

      public final double component4() {
         return this.extraParasiteDragPerMetre;
      }

      @NotNull
      public final AircraftLoadoutLoad.Effect copy(double thrustScale, double liftScale, double rollScale, double extraParasiteDragPerMetre) {
         return new AircraftLoadoutLoad.Effect(thrustScale, liftScale, rollScale, extraParasiteDragPerMetre);
      }

      // $VF: synthetic method
      public static AircraftLoadoutLoad.Effect copy$default(
         AircraftLoadoutLoad.Effect var0, double var1, double var3, double var5, double var7, int var9, Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.thrustScale;
         }

         if ((var9 & 2) != 0) {
            var3 = var0.liftScale;
         }

         if ((var9 & 4) != 0) {
            var5 = var0.rollScale;
         }

         if ((var9 & 8) != 0) {
            var7 = var0.extraParasiteDragPerMetre;
         }

         return var0.copy(var1, var3, var5, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Effect(thrustScale="
            + this.thrustScale
            + ", liftScale="
            + this.liftScale
            + ", rollScale="
            + this.rollScale
            + ", extraParasiteDragPerMetre="
            + this.extraParasiteDragPerMetre
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.thrustScale);
         result = result * 31 + Double.hashCode(this.liftScale);
         result = result * 31 + Double.hashCode(this.rollScale);
         return result * 31 + Double.hashCode(this.extraParasiteDragPerMetre);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutLoad.Effect var2)) {
            return false;
         } else if (Double.compare(this.thrustScale, var2.thrustScale) != 0) {
            return false;
         } else if (Double.compare(this.liftScale, var2.liftScale) != 0) {
            return false;
         } else {
            return Double.compare(this.rollScale, var2.rollScale) != 0
               ? false
               : Double.compare(this.extraParasiteDragPerMetre, var2.extraParasiteDragPerMetre) == 0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static final class Load {
      @NotNull
      public static final AircraftLoadoutLoad.Load.Companion Companion = new AircraftLoadoutLoad.Load.Companion(null);
      private final double massKg;
      private final double dragAreaM2;
      private final double rollInertiaKgM2;
      private final double semiSpan;
      @JvmField
      @NotNull
      public static final AircraftLoadoutLoad.Load EMPTY = new AircraftLoadoutLoad.Load(0.0, 0.0, 0.0, 0.0);

      public Load(double massKg, double dragAreaM2, double rollInertiaKgM2, double semiSpan) {
         this.massKg = massKg;
         this.dragAreaM2 = dragAreaM2;
         this.rollInertiaKgM2 = rollInertiaKgM2;
         this.semiSpan = semiSpan;
      }

      public final double getMassKg() {
         return this.massKg;
      }

      public final double getDragAreaM2() {
         return this.dragAreaM2;
      }

      public final double getRollInertiaKgM2() {
         return this.rollInertiaKgM2;
      }

      public final double getSemiSpan() {
         return this.semiSpan;
      }

      public final double component1() {
         return this.massKg;
      }

      public final double component2() {
         return this.dragAreaM2;
      }

      public final double component3() {
         return this.rollInertiaKgM2;
      }

      public final double component4() {
         return this.semiSpan;
      }

      @NotNull
      public final AircraftLoadoutLoad.Load copy(double massKg, double dragAreaM2, double rollInertiaKgM2, double semiSpan) {
         return new AircraftLoadoutLoad.Load(massKg, dragAreaM2, rollInertiaKgM2, semiSpan);
      }

      // $VF: synthetic method
      public static AircraftLoadoutLoad.Load copy$default(
         AircraftLoadoutLoad.Load var0, double var1, double var3, double var5, double var7, int var9, Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.massKg;
         }

         if ((var9 & 2) != 0) {
            var3 = var0.dragAreaM2;
         }

         if ((var9 & 4) != 0) {
            var5 = var0.rollInertiaKgM2;
         }

         if ((var9 & 8) != 0) {
            var7 = var0.semiSpan;
         }

         return var0.copy(var1, var3, var5, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Load(massKg="
            + this.massKg
            + ", dragAreaM2="
            + this.dragAreaM2
            + ", rollInertiaKgM2="
            + this.rollInertiaKgM2
            + ", semiSpan="
            + this.semiSpan
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.massKg);
         result = result * 31 + Double.hashCode(this.dragAreaM2);
         result = result * 31 + Double.hashCode(this.rollInertiaKgM2);
         return result * 31 + Double.hashCode(this.semiSpan);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutLoad.Load var2)) {
            return false;
         } else if (Double.compare(this.massKg, var2.massKg) != 0) {
            return false;
         } else if (Double.compare(this.dragAreaM2, var2.dragAreaM2) != 0) {
            return false;
         } else {
            return Double.compare(this.rollInertiaKgM2, var2.rollInertiaKgM2) != 0 ? false : Double.compare(this.semiSpan, var2.semiSpan) == 0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }
}
