package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelTouchdown;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleLandingImpactPresentation;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;

public final class AircraftWheelSupportService {
   @NotNull
   private static final AircraftWheelSupportService.Companion Companion = new AircraftWheelSupportService.Companion(null);
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final FixedWingWorldContactProbe probe;
   @Nullable
   private AircraftTerrainContact definition;
   @NotNull
   private List<AircraftWheelGeometry.Wheel> wheels;
   @NotNull
   private Map<String, ? extends Vec3> previousPoints;
   @NotNull
   private Map<String, ? extends Vec3> expectedPoints;
   @Nullable
   private Integer previousTick;
   @Nullable
   private Float mainSupportPitch;
   @NotNull
   private final AircraftWheelContactEvents events;
   @NotNull
   private final AircraftWheelSupportKernel kernel;
   private boolean supported;
   @Deprecated
   public static final double MAX_PIVOT_DEGREES = 10.0;

   public AircraftWheelSupportService(@NotNull VehicleEntity vehicle, @NotNull FixedWingWorldContactProbe probe) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(probe, "probe");
      this.vehicle = vehicle;
      this.probe = probe;
      this.wheels = CollectionsKt.emptyList();
      this.previousPoints = MapsKt.emptyMap();
      this.expectedPoints = MapsKt.emptyMap();
      this.events = new AircraftWheelContactEvents();
      this.kernel = new AircraftWheelSupportKernel((_a0, _a1, _a2) -> AircraftWheelSupportService.kernel$lambda$0(this, _a0, _a1, _a2));
   }

   public final boolean getActive() {
      return this.definition != null;
   }

   public final boolean getSupported() {
      return this.supported;
   }

   public final void pivotOnMainGear() {
      if (this.mainSupportPitch != null) {
         float pitch = this.mainSupportPitch;
         this.mainSupportPitch = null;
         AircraftTerrainContact var10000 = this.vehicle.computed().getAircraftTerrainContact();
         if (var10000 != null) {
            AircraftTerrainContact data = var10000;
            int delta = this.vehicle.tickCount - 1;
            if (this.previousTick != null
               && this.previousTick == delta
               && this.vehicle.getAircraftWreckImpactTime() < 0L
               && data.validWheelContacts()
               && data.gearDeployed(this.vehicle.getSynchedGearRot())) {
               double deltax = Mth.wrapDegrees(this.vehicle.getXRot() - pitch);
               double roll = this.vehicle.getRoll();
               if (!(Math.abs(deltax) < 1.0E-6) && !(Math.abs(deltax) > 10.0) && !(Math.abs(roll) > 15.0)) {
                  Matrix4d frame = this.vehicle.getVehicleTransform(1.0F);
                  double pivot = this.vehicle.getRotateOffsetHeight();
                  Matrix4d before = AircraftWheelGeometry.INSTANCE.pitchAround(frame, new Vec3(0.0, pivot, 0.0), roll, -deltax);
                  Iterable correction = AircraftWheelGeometry.INSTANCE.sample(data, frame);
                  int $i$f$filter = 0;
                  var destination$iv$iv = new ArrayList();
                  int $i$f$filterTo = 0;

                  for (Object element$iv$iv : correction) {
                     AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$iv$iv;
                     int $i$a$_filter_AircraftWheelSupportService$pivotOnMainGear$anchor$1 = 0;
                     if (it.getGroup() == AircraftWheelContactGroup.MAIN) {
                        destination$iv$iv.add(element$iv$iv);
                     }
                  }

                  correction = (List)destination$iv$iv;
                  $i$f$filter = 0;
                  Iterator iterator$iv = correction.iterator();
                  AircraftWheelGeometry.Wheel _pivoted = null;
                  if (!iterator$iv.hasNext()) {
                     _pivoted = null;
                  } else {
                     Object _acc$iv = iterator$iv.next();
                     if (!iterator$iv.hasNext()) {
                        _pivoted = (AircraftWheelGeometry.Wheel)_acc$iv;
                     } else {
                        AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)_acc$iv;
                        int $i$a$_minByOrNull_AircraftWheelSupportService$pivotOnMainGear$anchor$2 = 0;
                        double minValue$iv = it.getWorld().y;

                        do {
                           Object e$iv = iterator$iv.next();
                           AircraftWheelGeometry.Wheel itx = (AircraftWheelGeometry.Wheel)e$iv;
                           int $i$a$_minByOrNull_AircraftWheelSupportService$pivotOnMainGear$anchor$2x = 0;
                           double v$iv = itx.getWorld().y;
                           if (Double.compare(minValue$iv, v$iv) > 0) {
                              _acc$iv = e$iv;
                              minValue$iv = v$iv;
                           }
                        } while (iterator$iv.hasNext());

                        _pivoted = (AircraftWheelGeometry.Wheel)_acc$iv;
                     }
                  }

                  AircraftWheelGeometry.Wheel pivoted = _pivoted;
                  if (pivoted != null) {
                     Vec3 var27 = pivoted.getLocalSupport();
                     if (var27 != null) {
                        Matrix4d var25 = AircraftWheelGeometry.INSTANCE.pitchAround(before, var27, roll, deltax);
                        Vec3 correctionx = AircraftWheelGeometry.INSTANCE.originCorrection(before, var25, pivot, roll, deltax);
                        double var30 = correctionx.x;
                        if (!Double.isInfinite(var30) && !Double.isNaN(var30)) {
                           double var31 = correctionx.y;
                           if (!Double.isInfinite(var31) && !Double.isNaN(var31)) {
                              double var32 = correctionx.z;
                              if (!Double.isInfinite(var32) && !Double.isNaN(var32)) {
                                 this.vehicle
                                    .setPos(this.vehicle.getX() + correctionx.x, this.vehicle.getY() + correctionx.y, this.vehicle.getZ() + correctionx.z);
                                 return;
                              }
                           }
                        }

                        return;
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public final List<OBBInfo> prepare(@NotNull AircraftCollisionSnapshot snapshot, @NotNull Vec3 requested) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(requested, "requested");
      AircraftTerrainContact data = this.vehicle.computed().getAircraftTerrainContact();
      AircraftWheelSupportService var10000 = this;
      AircraftTerrainContact var10001;
      if (data != null) {
         int $i$a$_takeIf_AircraftWheelSupportService$prepare$1 = 0;
         boolean var17 = this.vehicle.getAircraftWreckImpactTime() < 0L
            && (this.vehicle.isFixedWingFlightVehicle() || this.vehicle.getVehicleType() == VehicleType.HELICOPTER && data.hasWheelVolumes())
            && data.validWheelContacts()
            && data.gearDeployed(this.vehicle.getSynchedGearRot());
         var10000 = this;
         var10001 = var17 ? data : null;
      } else {
         var10001 = null;
      }

      var10000.definition = var10001;
      if (this.definition == null) {
         AircraftWheelSupportService $this$prepare_u24lambda_u244 = this;
         int $i$a$_run_AircraftWheelSupportService$prepare$selected$1 = 0;
         $this$prepare_u24lambda_u244.events.sample($this$prepare_u24lambda_u244.vehicle.level().getGameTime(), false, MapsKt.emptyMap(), MapsKt.emptyMap());
         $this$prepare_u24lambda_u244.previousPoints = MapsKt.emptyMap();
         $this$prepare_u24lambda_u244.wheels = CollectionsKt.emptyList();
         $this$prepare_u24lambda_u244.previousTick = null;
         $this$prepare_u24lambda_u244.supported = false;
         $this$prepare_u24lambda_u244.mainSupportPitch = null;
         return snapshot.terrainInfos$superbwarfare();
      } else {
         AircraftTerrainContact selected = this.definition;
         this.wheels = AircraftWheelGeometry.INSTANCE.sample(selected, this.vehicle.getVehicleTransform(1.0F));
         int $this$map$iv = this.vehicle.tickCount - 1;
         if (this.previousTick == null || this.previousTick != $this$map$iv) {
            this.previousPoints = MapsKt.emptyMap();
         }

         Iterable var18 = this.wheels;
         int $i$f$associate = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var18, 10)), 16);
         Map destination$iv$iv = new LinkedHashMap(capacity$iv);
         int $i$f$associateTo = 0;

         for (Object element$iv$iv : var18) {
            AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$iv$iv;
            int $i$a$_associate_AircraftWheelSupportService$prepare$2 = 0;
            Pair var36 = TuplesKt.to(it.getId(), it.getWorld().add(requested));
            destination$iv$iv.put(var36.getFirst(), var36.getSecond());
         }

         this.expectedPoints = destination$iv$iv;
         Iterable $this$filterNot$iv = snapshot.terrainInfos$superbwarfare();
         $i$f$associate = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$filterNotTo = 0;

         for (Object element$iv$iv : $this$filterNot$iv) {
            OBBInfo it = (OBBInfo)element$iv$iv;
            int $i$a$_filterNot_AircraftWheelSupportService$prepare$3 = 0;
            if (!it.getLandingGear()) {
               destination$iv$ivx.add(element$iv$iv);
            }
         }

         var var37 = (Collection & List)destination$iv$ivx;
         Iterable var20 = this.wheels;
         Collection var16 = var37;
         $i$f$associate = 0;
         destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var20, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : var20) {
            AircraftWheelGeometry.Wheel var34 = (AircraftWheelGeometry.Wheel)item$iv$iv;
            int $i$a$_map_AircraftWheelSupportService$prepare$4 = 0;
            destination$iv$ivx.add(var34.terrainInfo());
         }

         return CollectionsKt.plus(var16, (List)destination$iv$ivx);
      }
   }

   @NotNull
   public final OBB gearEnvelope() {
      return AircraftWheelGeometry.INSTANCE.envelope(this.wheels);
   }

   public final void afterMove(@NotNull AircraftTerrainMotionSolver.Result motion) {
      Intrinsics.checkNotNullParameter(motion, "motion");
      if (this.definition != null) {
         Object var113 = null;
         Object var107 = null;
         AircraftTerrainContact data = this.definition;
         Matrix4d frame = this.vehicle.getVehicleTransform(1.0F);
         List samples = AircraftWheelGeometry.INSTANCE.sample(data, frame);
         VehicleFlightStrategy weight = this.vehicle.resolveVehicleFlightStrategy();
         FixedWingFlightStrategy strategy = weight instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)weight : null;
         double weightx = !motion.getComplete() || motion.getBodyContact() || this.vehicle.isWreck() || AircraftWreckBreakup.mask(this.vehicle) != 0
            ? 0.0
            : (
               strategy != null
                  ? strategy.groundGearSettleWeight$superbwarfare(this.vehicle.getDeltaMovement().length() * 20.0)
                  : (
                     motion.getGearGroundContact()
                           && this.vehicle.getDeltaMovement().y <= 0.001
                           && this.vehicle.getDeltaMovement().horizontalDistanceSqr() < 0.0625
                        ? 1.0
                        : 0.0
                  )
            );
         double capture = strategy != null && weightx > 0.5 && Math.abs(this.vehicle.getDeltaMovement().y) <= 0.03 ? 0.12 : 0.0;
         var $this$any$iv = data.bodyVolumes();
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            label294: {
               for (Object element$iv : $this$any$iv) {
                  AircraftTerrainBox it = (AircraftTerrainBox)element$iv;
                  int $i$a$_any_AircraftWheelSupportService$afterMove$poses$1 = 0;
                  if (!Intrinsics.areEqual(it.getBone(), "hull")) {
                     var10000 = true;
                     break label294;
                  }
               }

               var10000 = false;
            }
         }

         Function1 poses = var10000 ? AircraftSurfaceModules.INSTANCE.boneMatrices$superbwarfare(this.vehicle, 1.0F) : null;
         AircraftWheelSupportKernel.Plan plan = this.kernel.plan(data, frame, this.vehicle.getRoll(), weightx, capture, poses);
         AircraftWheelSupportKernel.Contacts support = plan.getContacts();
         if (plan.getDeltaPitch() != 0.0 || !Intrinsics.areEqual(plan.getFrame(), frame)) {
            Vec3 correction = AircraftWheelGeometry.INSTANCE
               .originCorrection(frame, plan.getFrame(), this.vehicle.getRotateOffsetHeight(), this.vehicle.getRoll(), plan.getDeltaPitch());
            this.vehicle.setPos(this.vehicle.getX() + correction.x, this.vehicle.getY() + correction.y, this.vehicle.getZ() + correction.z);
            this.vehicle.acceptWheelSupportPitch$superbwarfare((float)(this.vehicle.getXRot() + plan.getDeltaPitch()));
            List changed = AircraftWheelGeometry.INSTANCE.sample(data, this.vehicle.getVehicleTransform(1.0F));
            this.expectedPoints = AircraftWheelGeometry.INSTANCE.addRotation(this.expectedPoints, samples, changed);
            samples = changed;
            support = this.kernel.contacts(changed);
         }

         if (motion.getComplete()
            && support.getComplete()
            && !support.getRows().isEmpty()
            && !motion.getBodyContact()
            && this.vehicle.getDeltaMovement().y <= 0.0) {
            this.vehicle.setOnGroundForCollision$superbwarfare(true, motion.getMovement());
            this.vehicle.verticalCollisionBelow = true;
            this.vehicle.setDeltaMovement(this.vehicle.getDeltaMovement().x, 0.0, this.vehicle.getDeltaMovement().z);
         }

         Iterable $this$groupBy$iv = support.getRows();
         int $i$f$groupBy = 0;
         Map destination$iv$iv = new LinkedHashMap();
         int $i$f$groupByTo = 0;

         for (Object element$iv$iv : $this$groupBy$iv) {
            AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)element$iv$iv;
            int $i$a$_groupBy_AircraftWheelSupportService$afterMove$grouped$1 = 0;
            Object key$iv$iv = it.getWheel().getGroup();
            int $i$f$getOrPut = 0;
            Object value$iv$iv$iv = destination$iv$iv.get(key$iv$iv);
            Object var104;
            if (value$iv$iv$iv == null) {
               int $i$a$_getOrPut_CollectionsKt___CollectionsKt$groupByTo$list$1$iv$iv = 0;
               Object answer$iv$iv$iv = new ArrayList();
               destination$iv$iv.put(key$iv$iv, answer$iv$iv$iv);
               var104 = answer$iv$iv$iv;
            } else {
               var104 = value$iv$iv$iv;
            }

            List list$iv$iv = (List)var104;
            list$iv$iv.add(element$iv$iv);
         }

         AircraftWheelGeometry var105 = AircraftWheelGeometry.INSTANCE;
         List var10001 = support.getRows();
         Iterable var57 = this.wheels;
         Map var43 = this.previousPoints;
         List var42 = var10001;
         AircraftWheelGeometry var41 = var105;
         int $i$f$associate = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var57, 10)), 16);
         Map destination$iv$ivx = new LinkedHashMap(capacity$iv);
         int $i$f$associateTo = 0;

         for (Object element$iv$iv : var57) {
            AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$iv$iv;
            int $i$a$_associate_AircraftWheelSupportService$afterMove$speeds$1 = 0;
            Pair var92 = TuplesKt.to(it.getId(), it.getWorld());
            destination$iv$ivx.put(var92.getFirst(), var92.getSecond());
         }

         Map speeds = var41.closingSpeeds(var42, var43, destination$iv$ivx, this.expectedPoints);
         AircraftWheelContactEvents var106 = this.events;
         long var111 = this.vehicle.level().getGameTime();
         boolean var44 = motion.getComplete() && support.getComplete();
         long var102 = var111;
         AircraftWheelContactEvents var101 = var106;
         int $i$f$mapValues = 0;
         destination$iv$ivx = new LinkedHashMap(MapsKt.mapCapacity(destination$iv$iv.size()));
         $i$f$associateTo = 0;
         Iterable $this$associateByTo$iv$iv$iv = destination$iv$iv.entrySet();
         int $i$f$associateByTo = 0;

         for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
            Entry var95 = (Entry)element$iv$iv$iv;
            int $i$a$_associateByTo_MapsKt__MapsKt$mapValuesTo$1$iv$iv = 0;
            var10001 = (List)var95.getKey();
            Entry var28 = (Entry)element$iv$iv$iv;
            Object var46 = var10001;
            int $i$a$_mapValues_AircraftWheelSupportService$afterMove$emitted$1 = 0;
            List rows = (List)var28.getValue();
            Iterable $this$map$iv = rows;
            int $i$f$map = 0;
            var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)item$iv$iv;
               int $i$a$_map_AircraftWheelSupportService$afterMove$emitted$1$1 = 0;
               destination$iv$ivxx.add(it.getPoint());
            }

            List var47 = (List)destination$iv$ivxx;
            destination$iv$ivx.put(var46, var47);
         }

         List emitted = var101.sample(var102, var44, destination$iv$ivx, speeds);
         if (!this.vehicle.isWreck() && !motion.getBodyContact()) {
            Iterable $this$forEach$iv = emitted;
            int $i$f$forEach = 0;

            for (Object element$ivx : $this$forEach$iv) {
               AircraftWheelTouchdown it = (AircraftWheelTouchdown)element$ivx;
               int $i$a$_forEach_AircraftWheelSupportService$afterMove$1 = 0;
               VehicleLandingImpactPresentation.onWheelTouchdown(this.vehicle, it);
            }
         }

         Iterable var61 = samples;
         int $i$f$associatex = 0;
         $i$f$groupByTo = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var61, 10)), 16);
         Map destination$iv$ivxx = new LinkedHashMap($i$f$groupByTo);
         int $i$f$associateTox = 0;

         for (Object element$iv$iv : var61) {
            AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$iv$iv;
            int $i$a$_associate_AircraftWheelSupportService$afterMove$2 = 0;
            Pair var97 = TuplesKt.to(it.getId(), it.getWorld());
            destination$iv$ivxx.put(var97.getFirst(), var97.getSecond());
         }

         label179: {
            this.previousPoints = destination$iv$ivxx;
            this.previousTick = this.vehicle.tickCount;
            this.supported = motion.getComplete() && support.getComplete() && !support.getRows().isEmpty();
            var107 = this;
            if (this.supported && !motion.getBodyContact()) {
               var var62 = support.getRows();
               int $i$f$anyx = 0;
               if (var62 instanceof Collection && ((Collection)var62).isEmpty()) {
                  var10000 = false;
               } else {
                  label298: {
                     for (Object element$ivx : var62) {
                        AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)element$ivx;
                        int $i$a$_any_AircraftWheelSupportService$afterMove$3 = 0;
                        if (it.getWheel().getGroup() == AircraftWheelContactGroup.MAIN) {
                           var10000 = true;
                           break label298;
                        }
                     }

                     var10000 = false;
                  }
               }

               boolean var103 = var10000;
               var107 = this;
               if (var103) {
                  var113 = this.vehicle.getXRot();
                  break label179;
               }
            }

            var113 = null;
         }

         ((AircraftWheelSupportService)var107).mainSupportPitch = (Float)var113;
         Level var109 = this.vehicle.level();
         Intrinsics.checkNotNullExpressionValue(var109, "level(...)");
         if (EliteDiagnostics.isEnabled(var109) && (plan.getDeltaPitch() != 0.0 || !emitted.isEmpty() || this.vehicle.tickCount % 20 == 0)) {
            Entity var110 = this.vehicle;
            Object[] var63 = new Object[12];
            var63[0] = "main";
            List var10005 = (List)destination$iv$iv.get(AircraftWheelContactGroup.MAIN);
            var63[1] = var10005 != null ? var10005.size() : 0;
            var63[2] = "nose";
            var10005 = (List)destination$iv$iv.get(AircraftWheelContactGroup.NOSE);
            var63[3] = var10005 != null ? var10005.size() : 0;
            var63[4] = "tail";
            var10005 = (List)destination$iv$iv.get(AircraftWheelContactGroup.TAIL);
            var63[5] = var10005 != null ? var10005.size() : 0;
            var63[6] = "pitch_adjustment_degrees";
            var63[7] = plan.getDeltaPitch();
            var63[8] = "query_complete";
            var63[9] = support.getComplete();
            var63[10] = "touchdown_events";
            var63[11] = emitted.size();
            EliteDiagnostics.record(var110, "aircraft_wheel_contact", "SUPPORT", var63);
         }
      }
   }

   private static final AircraftWheelSupportKernel.Probe kernel$lambda$0(AircraftWheelSupportService this$0, List boxes, Vec3 movement, Vec3 offset) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(boxes, "boxes");
      Intrinsics.checkNotNullParameter(movement, "movement");
      Intrinsics.checkNotNullParameter(offset, "offset");
      FixedWingWorldContactProbe.Result result = FixedWingWorldContactProbe.sample$default(this$0.probe, movement, offset, null, null, boxes, 12, null);
      return new AircraftWheelSupportKernel.Probe(result.getContact(), result.getComplete(), result.getBodyOverlap());
   }

      private static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
