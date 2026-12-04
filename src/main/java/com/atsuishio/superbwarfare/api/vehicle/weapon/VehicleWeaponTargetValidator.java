package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponTargetValidator {
   @NotNull
   public static final VehicleWeaponTargetValidator INSTANCE = new VehicleWeaponTargetValidator();
   @NotNull
   private static final VehicleWeaponTarget NONE = new VehicleWeaponTarget(null, null, 3, null);
   private static final double BLOCK_TARGET_TOLERANCE_SQR = 2.25;

   private VehicleWeaponTargetValidator() {
   }

   @NotNull
   public final VehicleWeaponTarget sanitize(
      @NotNull VehicleEntity vehicle, @NotNull VehicleWeaponSelection selection, @Nullable UUID entityUuid, @Nullable Vec3 position
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(selection, "selection");
      GunData var10000 = vehicle.getGunData(selection.getSeatIndex(), selection.getWeaponIndex());
      if (var10000 == null) {
         return NONE;
      } else {
         GunData data = var10000;
         SeekWeaponInfo var7 = data.get(GunProp.SEEK_WEAPON_INFO);
         if (var7 == null) {
            return NONE;
         } else {
            SeekWeaponInfo seeker = var7;
            return seeker.getOnlyLockBlock()
               ? this.validatePosition(vehicle, selection, seeker, position)
               : (seeker.getOnlyLockEntity() ? this.validateEntity(vehicle, selection, seeker, entityUuid) : NONE);
         }
      }
   }

   private final VehicleWeaponTarget validateEntity(VehicleEntity vehicle, VehicleWeaponSelection selection, SeekWeaponInfo seeker, UUID uuid) {
      if (uuid != null) {
         int $i$a$_let_VehicleWeaponTargetValidator$validateEntity$target$1 = 0;
         Level var10000 = vehicle.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         Entity var16 = EntityFindUtil.findEntity(var10000, uuid.toString());
         if (var16 != null) {
            Entity target = var16;
            LivingEntity controller = selection.getController();
            Vec3 origin = this.seekOrigin(vehicle, (Entity)controller);
            Vec3 var14 = vehicle.getSeekVec((Entity)controller, 1.0F);
            if (var14 != null) {
               int $i$a$_takeUnless_VehicleWeaponTargetValidator$validateEntity$direction$1 = 0;
               Vec3 var10 = !(var14.lengthSqr() <= 1.0E-12) ? var14 : null;
               if (var10 != null) {
                  Vec3 var15 = target.getBoundingBox().getCenter();
                  if (!this.isAllowedEntity(vehicle, (Entity)controller, target, seeker)) {
                     return NONE;
                  }

                  if (origin.distanceToSqr(var15) > this.allowedRangeSqr(target, seeker)) {
                     return NONE;
                  }

                  Vec3 var10001 = origin.vectorTo(var15);
                  Intrinsics.checkNotNullExpressionValue(var10001, "vectorTo(...)");
                  if (VectorToolKt.angleTo(var10, var10001) > seeker.getSeekAngle()) {
                     return NONE;
                  }

                  Entity var10002 = (Entity)controller;
                  Vec3 var10004 = target.getEyePosition();
                  Intrinsics.checkNotNullExpressionValue(var10004, "getEyePosition(...)");
                  if (!this.hasLineOfSight(vehicle, var10002, origin, var10004)) {
                     return NONE;
                  }

                  return new VehicleWeaponTarget(target.getUUID(), null, 2, null);
               }
            }

            return NONE;
         }
      }

      return NONE;
   }

   private final VehicleWeaponTarget validatePosition(VehicleEntity vehicle, VehicleWeaponSelection selection, SeekWeaponInfo seeker, Vec3 position) {
      if (position != null && this.isFinite(position)) {
         LivingEntity controller = selection.getController();
         Vec3 origin = this.seekOrigin(vehicle, (Entity)controller);
         Vec3 hit = vehicle.getSeekVec((Entity)controller, 1.0F);
         if (hit != null) {
            int $i$a$_takeUnless_VehicleWeaponTargetValidator$validatePosition$direction$1 = 0;
            Vec3 var9 = !(hit.lengthSqr() <= 1.0E-12) ? hit : null;
            if (var9 != null) {
               if (origin.distanceToSqr(position) > seeker.getSeekRange() * seeker.getSeekRange()) {
                  return NONE;
               }

               Vec3 var10001 = origin.vectorTo(position);
               Intrinsics.checkNotNullExpressionValue(var10001, "vectorTo(...)");
               if (VectorToolKt.angleTo(var9, var10001) > seeker.getSeekAngle()) {
                  return NONE;
               }

               BlockHitResult hitx = vehicle.level().clip(new ClipContext(origin, position, Block.COLLIDER, Fluid.NONE, (Entity)controller));
               if (hitx.getType() == Type.BLOCK && hitx.getLocation().distanceToSqr(position) > 2.25) {
                  return NONE;
               }

               return new VehicleWeaponTarget(null, position, 1, null);
            }
         }

         return NONE;
      } else {
         return NONE;
      }
   }

   private final boolean isAllowedEntity(VehicleEntity vehicle, Entity controller, Entity target, SeekWeaponInfo seeker) {
      return target != vehicle
         && target != controller
         && target.getVehicle() == null
         && SeekTool.BASIC_FILTER.test(target)
         && SeekTool.NOT_IN_SMOKE.test(target)
         && !SeekTool.IS_FRIENDLY.test(controller, target)
         && target.getBoundingBox().getSize() >= seeker.getMinTargetSize()
         && SeekTool.IN_HEIGHT_RANGE.test(target, seeker.getMinTargetHeight(), seeker.getMaxTargetHeight());
   }

   private final double allowedRangeSqr(Entity target, SeekWeaponInfo seeker) {
      double trackMultiplier = target instanceof VehicleEntity && seeker.getAffectedByStealthTarget()
         ? ((VehicleEntity)target).computed().trackDistanceMultiply
         : 1.0;
      double directRange = seeker.getSeekRange() * trackMultiplier;
      double allowedRange = seeker.getCanGuidedByRadar() ? Math.max(directRange, seeker.getMaxGuidedRange()) : directRange;
      return allowedRange * allowedRange;
   }

   private final Vec3 seekOrigin(VehicleEntity vehicle, Entity controller) {
      Vec3 var10000 = vehicle.getSeekPos(controller, 1.0F);
      if (var10000 == null) {
         var10000 = vehicle.getViewPos(controller, 1.0F);
         if (var10000 == null) {
            var10000 = vehicle.getShootPosForHud(controller, 1.0F);
         }
      }

      return var10000;
   }

   private final boolean hasLineOfSight(VehicleEntity vehicle, Entity controller, Vec3 origin, Vec3 target) {
      return vehicle.level().clip(new ClipContext(origin, target, Block.COLLIDER, Fluid.NONE, controller)).getType() != Type.BLOCK;
   }

   private final boolean isFinite(Vec3 $this$isFinite) {
      double var2 = $this$isFinite.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = $this$isFinite.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = $this$isFinite.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }
}
