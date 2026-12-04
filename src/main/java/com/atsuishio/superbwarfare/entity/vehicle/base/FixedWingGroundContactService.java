package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingImpactModel;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.RegistryAccess;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingGroundContactService {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final FixedWingWorldContactProbe probe;
   @NotNull
   private final FixedWingGearSupportProbe gearProbe;
   private int lastContactTick;
   private double previousGearMinimum;
   @Nullable
   private Vec3 previousPosition;
   private int previousPoseTick;
   @NotNull
   private List<OBB> gear;
   private double rotationLift;
   @Nullable
   private Vec3 supportedMovement;
   @Nullable
   private Double initialSupportFloor;
   private Vec3 requestedMovement;
   private boolean nativeCeilingCollision;
   @Nullable
   private List<FixedWingContactSweep.Body> previousBodies;
   @Nullable
   private List<FixedWingContactSweep.Body> initialSupportBodies;

   public FixedWingGroundContactService(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.probe = new FixedWingWorldContactProbe(this.vehicle);
      this.gearProbe = new FixedWingGearSupportProbe(this.vehicle);
      this.lastContactTick = Integer.MIN_VALUE;
      this.previousGearMinimum = Double.NaN;
      this.previousPoseTick = Integer.MIN_VALUE;
      this.gear = CollectionsKt.emptyList();
      this.requestedMovement = Vec3.ZERO;
   }

   public final void beginMove(@NotNull Vec3 requested) {
      Intrinsics.checkNotNullParameter(requested, "requested");
      this.supportedMovement = null;
      this.initialSupportFloor = null;
      this.initialSupportBodies = null;
      this.requestedMovement = requested;
      this.nativeCeilingCollision = false;
      this.rotationLift = 0.0;
      this.vehicle.updateOBB();
      Iterable minimum = this.vehicle.getObb();
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : minimum) {
         OBBInfo it = (OBBInfo)element$iv$iv;
         int $i$a$_filter_FixedWingGroundContactService$beginMove$1 = 0;
         if (it.getLandingGear()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      minimum = (Iterable & List)destination$iv$iv;
      $i$f$filter = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(minimum, 10));
      $i$f$filterTo = 0;

      for (Object item$iv$iv : minimum) {
         OBBInfo var26 = (OBBInfo)item$iv$iv;
         int $i$a$_map_FixedWingGroundContactService$beginMove$2 = 0;
         OBB var10000 = var26.getOBB();
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         destination$iv$iv.add(var10000.move(var10001));
      }

      this.gear = (List<OBB>)destination$iv$iv;
      Double var29 = this.gearMinimum(this.gear);
      if (var29 == null) {
         FixedWingGroundContactService $this$beginMove_u24lambda_u242 = this;
         int $i$a$_run_FixedWingGroundContactService$beginMove$minimum$1 = 0;
         $this$beginMove_u24lambda_u242.gear = CollectionsKt.emptyList();
      } else {
         boolean var31 = false;
         Object var15 = null;
         label82: {
            var15 = var29;
            if (this.previousPoseTick == this.vehicle.tickCount - 1) {
               boolean var30;
               if (this.previousPosition != null) {
                  double it = this.previousPosition.distanceToSqr(this.vehicle.position());
                  int $i$a$_let_FixedWingGroundContactService$beginMove$continuous$1 = 0;
                  var30 = it < 1.0E-10;
               } else {
                  var30 = false;
               }

               if (var30) {
                  var31 = true;
                  break label82;
               }
            }

            var31 = false;
         }

         boolean continuous = var31;
         if (this.vehicle.onGround()) {
            double var32 = 0.0;
            label74: {
               if (continuous) {
                  double var22 = this.previousGearMinimum;
                  if (!Double.isInfinite(var22) && !Double.isNaN(var22)) {
                     var32 = this.previousGearMinimum - var15;
                     break label74;
                  }
               }

               var32 = 0.0;
            }

            double rotationDrop = var32;
            this.rotationLift = RangesKt.coerceIn(rotationDrop + 0.00501, 0.0, 0.5);
            if (continuous) {
               double var23 = this.previousGearMinimum;
               if (!Double.isInfinite(var23)
                  && !Double.isNaN(var23)
                  && (this.previousBodies != null ? this.previousBodies.size() == this.vehicle.getObb().size() : false)) {
                  this.initialSupportFloor = this.previousGearMinimum;
                  this.initialSupportBodies = this.previousBodies;
               }
            }
         }
      }
   }

   private final Double gearMinimum(List<OBB> boxes) {
      Double var2;
      try {
         Iterator var3 = boxes.iterator();
         Double var10000;
         if (!var3.hasNext()) {
            var10000 = null;
         } else {
            OBB it = (OBB)var3.next();
            int $i$a$_minOfOrNull_FixedWingGroundContactService$gearMinimum$1 = 0;
            double var6 = new FixedWingContactSweep.Body(it).getBounds().minY;

            while (var3.hasNext()) {
               OBB itx = (OBB)var3.next();
               int $i$a$_minOfOrNull_FixedWingGroundContactService$gearMinimum$1x = 0;
               double var10 = new FixedWingContactSweep.Body(itx).getBounds().minY;
               var6 = Math.min(var6, var10);
            }

            var10000 = var6;
         }

         var2 = var10000;
      } catch (IllegalArgumentException var12) {
         var2 = null;
      }

      return var2;
   }

   @NotNull
   public final Vec3 constrainMovement(@NotNull Vec3 nativeResolved, @NotNull Function1<? super Vec3, ? extends Vec3> collide) {
      Intrinsics.checkNotNullParameter(nativeResolved, "nativeResolved");
      Intrinsics.checkNotNullParameter(collide, "collide");
      this.nativeCeilingCollision = this.requestedMovement.y > 0.0 && nativeResolved.y < this.requestedMovement.y - 1.0E-7;
      boolean gearDown = !this.vehicle.hasFixedWingLandingGear() || this.vehicle.getSynchedGearRot() <= 0.15F;
      if (!this.vehicle.isWreck() && gearDown && !(Math.abs(this.vehicle.getRoll()) > 10.0F)) {
         float result = this.vehicle.getXRot();
         if (-20.0F <= result ? result <= 10.0F : false) {
            if (nativeResolved.y > this.rotationLift + 1.0E-6) {
               return nativeResolved;
            }

            FixedWingGearSupportProbe.Result resultx = this.gearProbe.sample(this.gear, nativeResolved, this.rotationLift);
            if (!resultx.getComplete() && this.vehicle.tickCount % 20 == 0) {
               Level var10000 = this.vehicle.level();
               Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
               if (EliteDiagnostics.isEnabled(var10000)) {
                  Entity var18 = this.vehicle;
                  Object[] height = new Object[]{"query_cells", resultx.getCells(), "gear_boxes", this.gear.size()};
                  EliteDiagnostics.record(var18, "fixed_wing_contact", "SUPPORT_QUERY_UNKNOWN", height);
               }
            }

            Double var19 = resultx.getHeight();
            if (var19 == null) {
               return nativeResolved;
            }

            FixedWingWorldContactProbe.Result clearance;
            label127: {
               double var15 = var19;
               Vec3 candidate = new Vec3(nativeResolved.x, Math.max(nativeResolved.y, var15), nativeResolved.z);
               if (candidate.y > 1.0E-7 && candidate.y > nativeResolved.y + 1.0E-7) {
                  boolean var23 = false;
                  Vec3 lift = new Vec3(0.0, candidate.y, 0.0);
                  FixedWingWorldContactProbe var20 = this.probe;
                  Vec3 var10002 = Vec3.ZERO;
                  Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                  clearance = FixedWingWorldContactProbe.sample$default(var20, lift, var10002, null, null, null, 28, null);
                  if (!clearance.getComplete()) {
                     break label127;
                  }

                  label93: {
                     FixedWingContactSweep.Contact var21 = clearance.getContact();
                     if (var21 != null) {
                        Vec3 var22 = var21.getNormal();
                        if (var22 != null) {
                           double it = var22.dot(lift);
                           int $i$a$_let_FixedWingGroundContactService$constrainMovement$1 = 0;
                           var23 = it < -1.0E-8;
                           break label93;
                        }
                     }

                     var23 = false;
                  }

                  if (var23) {
                     break label127;
                  }
               }

               Vec3 admitted = candidate.y > nativeResolved.y + 1.0E-7 ? (Vec3)collide.invoke(candidate) : nativeResolved;
               if (admitted.distanceToSqr(candidate) > 1.0E-12) {
                  return nativeResolved;
               }

               this.supportedMovement = admitted;
               if (this.rotationLift > 1.0E-5 && this.vehicle.tickCount % 20 == 0) {
                  Level var24 = this.vehicle.level();
                  Intrinsics.checkNotNullExpressionValue(var24, "level(...)");
                  if (EliteDiagnostics.isEnabled(var24)) {
                     Entity var25 = this.vehicle;
                     Object[] var17 = new Object[]{
                        "query_cells",
                        resultx.getCells(),
                        "query_complete",
                        resultx.getComplete(),
                        "rotation_allowance",
                        this.rotationLift,
                        "requested_y",
                        nativeResolved.y,
                        "admitted_y",
                        admitted.y
                     };
                     EliteDiagnostics.record(var25, "fixed_wing_contact", "WHEEL_SUPPORT", var17);
                  }
               }

               return admitted;
            }

            if (!clearance.getComplete() && this.vehicle.tickCount % 20 == 0) {
               Level var26 = this.vehicle.level();
               Intrinsics.checkNotNullExpressionValue(var26, "level(...)");
               if (EliteDiagnostics.isEnabled(var26)) {
                  Entity var27 = this.vehicle;
                  Object[] var10 = new Object[]{"query_cells", clearance.getCells()};
                  EliteDiagnostics.record(var27, "fixed_wing_contact", "SUPPORT_PATH_UNKNOWN", var10);
               }
            }

            return nativeResolved;
         }
      }

      return nativeResolved;
   }

   public final boolean recentContact() {
      return this.lastContactTick != Integer.MIN_VALUE && this.vehicle.tickCount >= this.lastContactTick && this.vehicle.tickCount - this.lastContactTick <= 1;
   }

   public final void afterMove(@NotNull Vec3 requested, @NotNull Vec3 incomingVelocity, @NotNull Vec3 previousPosition) {
      Intrinsics.checkNotNullParameter(requested, "requested");
      Intrinsics.checkNotNullParameter(incomingVelocity, "incomingVelocity");
      Intrinsics.checkNotNullParameter(previousPosition, "previousPosition");
      if (!this.vehicle.level().isClientSide && !this.vehicle.isWreck() && this.vehicle.isFixedWingFlightVehicle()) {
         Object var80 = null;
         Vec3 resolved = this.vehicle.position().subtract(previousPosition);
         boolean var10000;
         if (this.supportedMovement != null) {
            double it = this.supportedMovement.distanceToSqr(resolved);
            int $i$a$_let_FixedWingGroundContactService$afterMove$supported$1 = 0;
            var10000 = it < 1.0E-10;
         } else {
            var10000 = false;
         }

         boolean supported = (boolean)var10000;
         if (supported) {
            VehicleEntity var79 = this.vehicle;
            Intrinsics.checkNotNull(resolved);
            var79.setOnGroundForCollision$superbwarfare(true, resolved);
            this.vehicle.verticalCollisionBelow = true;
            this.vehicle.setDeltaMovement(this.vehicle.getDeltaMovement().x, 0.0, this.vehicle.getDeltaMovement().z);
            this.lastContactTick = this.vehicle.tickCount;
         }

         this.vehicle.updateOBB();
         Iterable clippedY = this.vehicle.getObb();
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : clippedY) {
            OBBInfo it = (OBBInfo)element$iv$iv;
            int $i$a$_filter_FixedWingGroundContactService$afterMove$1 = 0;
            if (it.getLandingGear()) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List var34 = (List)destination$iv$iv;
         clippedY = var34;
         $i$f$filter = 0;
         destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(clippedY, 10));
         $i$f$filterTo = 0;

         for (Object item$iv$iv : clippedY) {
            OBBInfo var62 = (OBBInfo)item$iv$iv;
            int $i$a$_map_FixedWingGroundContactService$afterMove$2 = 0;
            destination$iv$iv.add(var62.getOBB());
         }

         var34 = (List)destination$iv$iv;
         Double var10001 = this.gearMinimum(var34);
         this.previousGearMinimum = var10001 != null ? var10001 : Double.NaN;
         FixedWingGroundContactService var32 = this;

         List clippedX;
         try {
            Iterable var39 = this.vehicle.getObb();
            int $i$f$map = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var39, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : var39) {
               OBBInfo var59 = (OBBInfo)item$iv$iv;
               int $i$a$_map_FixedWingGroundContactService$afterMove$3 = 0;
               destination$iv$ivx.add(new FixedWingContactSweep.Body(var59.getOBB()));
            }

            List var91 = (List)destination$iv$ivx;
            var80 = var32;
            clippedX = var91;
         } catch (IllegalArgumentException var38) {
            var80 = this;
            clippedX = null;
         }

         var80.previousBodies = clippedX;
         this.previousPosition = this.vehicle.position();
         this.previousPoseTick = this.vehicle.tickCount;
         boolean clippedXx = Math.abs(requested.x - resolved.x) > 1.0E-7;
         boolean clippedYx = Math.abs(requested.y - resolved.y) > 1.0E-7;
         boolean clippedZ = Math.abs(requested.z - resolved.z) > 1.0E-7;
         double poseLift = supported ? Math.max(0.0, resolved.y) : 0.0;
         FixedWingWorldContactProbe.Result var82;
         if (!(requested.lengthSqr() > 1.0E-8) && !supported) {
            var82 = null;
         } else {
            FixedWingWorldContactProbe var81 = this.probe;
            Intrinsics.checkNotNull(resolved);
            Vec3 var10002 = previousPosition.subtract(this.vehicle.position());
            Intrinsics.checkNotNullExpressionValue(var10002, "subtract(...)");
            Double var56 = this.initialSupportFloor;
            Vec3 var77 = var10002;
            FixedWingWorldContactProbe var74 = var81;
            int $i$a$_takeIf_FixedWingGroundContactService$afterMove$observed$1 = 0;
            boolean var35 = poseLift > 0.0;
            var82 = FixedWingWorldContactProbe.sample$default(var74, resolved, var77, var35 ? var56 : null, this.initialSupportBodies, null, 16, null);
         }

         FixedWingWorldContactProbe.Result observed = var82;
         FixedWingContactSweep.Contact authored = observed != null ? observed.getContact() : null;
         if (observed != null && !observed.getComplete() && this.vehicle.tickCount % 20 == 0) {
            Level var83 = this.vehicle.level();
            Intrinsics.checkNotNullExpressionValue(var83, "level(...)");
            if (EliteDiagnostics.isEnabled(var83)) {
               Entity var84 = this.vehicle;
               Object[] var60 = new Object[]{
                  "query_cells", observed.getCells(), "empty_sections", observed.getEmptySections(), "boxes", this.vehicle.getObb().size(), "gear_boxes", null
               };
               var var65 = this.vehicle.getObb();
               byte var36 = 7;
               String var78 = "QUERY_UNKNOWN";
               String var33 = "fixed_wing_contact";
               Entity var75 = var84;
               int $i$f$count = 0;
               int _var10000_cnt;
if (var65 instanceof Collection && ((Collection)var65).isEmpty()) {
                  _var10000_cnt = 0;
               } else {
                  int count$iv = 0;

                  for (Object element$iv : var65) {
                     OBBInfo it = (OBBInfo)element$iv;
                     int $i$a$_count_FixedWingGroundContactService$afterMove$4 = 0;
                     if (it.getLandingGear()) {
                        if (++count$iv < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  _var10000_cnt = count$iv;
               }

               int var37 = _var10000_cnt;
               var60[var36] = var37;
               EliteDiagnostics.record(var75, var33, var78, var60);
            }
         }

         boolean bodyOverlap = observed != null ? observed.getBodyOverlap() : false;
         if (clippedXx || clippedYx || clippedZ || authored != null || bodyOverlap) {
            this.lastContactTick = this.vehicle.tickCount;
            double speedSquared = incomingVelocity.lengthSqr() * 400.0;
            double clippedNormalSquared = (
                  (clippedXx ? incomingVelocity.x * incomingVelocity.x : 0.0)
                     + (!clippedYx || supported && !(incomingVelocity.y < 0.0) && !this.nativeCeilingCollision ? 0.0 : incomingVelocity.y * incomingVelocity.y)
                     + (clippedZ ? incomingVelocity.z * incomingVelocity.z : 0.0)
               )
               * 400.0;
            double var86;
            if (authored != null) {
               int $i$a$_let_FixedWingGroundContactService$afterMove$authoredNormal$1 = 0;
               var86 = Math.max(0.0, -incomingVelocity.dot(authored.getNormal())) * 20.0;
            } else {
               var86 = 0.0;
            }

            double authoredNormal = var86;
            double normalSquared = RangesKt.coerceAtMost(Math.max(clippedNormalSquared, authoredNormal * authoredNormal), speedSquared);
            if (!Double.isInfinite(speedSquared) && !Double.isNaN(speedSquared) && !Double.isInfinite(normalSquared) && !Double.isNaN(normalSquared)) {
               boolean var87 = false;
               label269: {
                  boolean gearDown = !this.vehicle.hasFixedWingLandingGear() || this.vehicle.getSynchedGearRot() <= 0.15F;
                  if (gearDown && Math.abs(this.vehicle.getRoll()) <= 10.0F) {
                     float var72 = this.vehicle.getXRot();
                     if (-20.0F <= var72 ? var72 <= 10.0F : false) {
                        var87 = true;
                        break label269;
                     }
                  }

                  var87 = false;
               }

               boolean safeAttitude = var87;
               boolean safeNativeSupport = !clippedXx && !clippedZ && (supported || clippedYx && requested.y < 0.0);
               boolean safeAuthoredSupport = !bodyOverlap && (authored == null || observed.getLandingGear() && authored.getNormal().y >= 0.7);
               boolean safeGear = !this.nativeCeilingCollision
                  && safeAttitude
                  && safeAuthoredSupport
                  && (safeNativeSupport || authored != null && observed.getLandingGear() && authored.getNormal().y >= 0.7);
               FixedWingImpactModel.Damage damage = FixedWingImpactModel.evaluate$default(
                  FixedWingImpactModel.INSTANCE, normalSquared, speedSquared, safeGear, false, 8, null
               );
               if (!(damage.getHealthFraction() <= 0.0) && (damage.getDestructive() || this.vehicle.getCollisionCoolDown() <= 0)) {
                  RegistryAccess var88 = this.vehicle.level().registryAccess();
                  Intrinsics.checkNotNullExpressionValue(var88, "registryAccess(...)");
                  Entity var92 = this.vehicle;
                  Entity var93 = this.vehicle.getLastDriver();
                  if (var93 == null) {
                     var93 = this.vehicle;
                  }

                  DamageSource source = ModDamageTypes.causeVehicleStrikeDamage(var88, var92, var93);
                  ResolvedVehicleDamageResult result = this.vehicle
                     .applyResolvedDamage(
                        new ResolvedVehicleDamageRequest(
                           source,
                           (float)(this.vehicle.getMaxHealth() * damage.getHealthFraction()),
                           ResolvedVehicleModulePolicy.SKIP_NATIVE,
                           null,
                           false,
                           damage.getDestructive(),
                           24,
                           null
                        )
                     );
                  if (result.getAccepted()) {
                     this.vehicle.setCollisionCoolDown(4);
                     this.vehicle.level().playSound(null, this.vehicle, (SoundEvent)ModSounds.VEHICLE_STRIKE.get(), this.vehicle.getSoundSource(), 1.0F, 1.0F);
                  }

                  Level var89 = this.vehicle.level();
                  Intrinsics.checkNotNullExpressionValue(var89, "level(...)");
                  if (EliteDiagnostics.isEnabled(var89)) {
                     Entity var90 = this.vehicle;
                     Object[] var31 = new Object[]{
                        "normal_speed_squared_mps",
                        normalSquared,
                        "total_speed_squared_mps",
                        speedSquared,
                        "safe_gear",
                        safeGear,
                        "destructive",
                        damage.getDestructive(),
                        "authored_contact",
                        authored != null,
                        "body_overlap",
                        bodyOverlap,
                        "wheel_support",
                        supported,
                        "rotation_lift",
                        poseLift,
                        "query_complete",
                        observed != null ? observed.getComplete() : null,
                        "query_cells",
                        observed != null ? observed.getCells() : null,
                        "empty_sections",
                        observed != null ? observed.getEmptySections() : null,
                        "accepted",
                        result.getAccepted(),
                        "damage",
                        result.getAppliedDamage()
                     };
                     EliteDiagnostics.record(var90, "fixed_wing_contact", "IMPACT", var31);
                  }
               }
            }
         }
      }
   }
}
