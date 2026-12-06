package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.List;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleCollisionEnvironmentService {
   @NotNull
   private final VehicleEntity vehicle;

   public VehicleCollisionEnvironmentService(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
   }

   @NotNull
   public final Vec3 collide(@NotNull Vec3 requestedMovement, boolean allowAirborneStep) {
      Intrinsics.checkNotNullParameter(requestedMovement, "requestedMovement");
      if (requestedMovement.lengthSqr() == 0.0) {
         return requestedMovement;
      } else {
         AABB bounds = this.vehicle.getMovementCollisionBounds();
         Vec3 collisions = AircraftEntityCollisionService.INSTANCE
            .tryCollide(this.vehicle, requestedMovement, bounds, allowAirborneStep || this.vehicle.onGround(), this.vehicle.getStepHeight());
         if (collisions != null) {
            int $i$a$_let_VehicleCollisionEnvironmentService$collide$1 = 0;
            return collisions;
         } else {
            List collisionsx = this.vehicle.level().getEntityCollisions(this.vehicle, bounds.expandTowards(requestedMovement));
            return VehicleCollisionSolver.INSTANCE
               .collide(
                  requestedMovement,
                  bounds,
                  allowAirborneStep || this.vehicle.onGround(),
                  this.vehicle.getStepHeight(),
                  (_a0, _a1) -> VehicleCollisionEnvironmentService.collide$lambda$1(this, collisionsx, _a0, _a1)
               );
         }
      }
   }

   // $VF: synthetic method
   public static Vec3 collide$default(VehicleCollisionEnvironmentService var0, Vec3 var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      return var0.collide(var1, var2);
   }

   public final void move(
      @NotNull MoverType movementType,
      @NotNull Vec3 requestedMovement,
      boolean allowAirborneStep,
      @Nullable Function1<? super Vec3, ? extends Vec3> constrainResolved
   ) {
      Intrinsics.checkNotNullParameter(movementType, "movementType");
      Intrinsics.checkNotNullParameter(requestedMovement, "requestedMovement");
      ProfilerFiller profiler = this.vehicle.level().getProfiler();
      profiler.push("move");

      try {
         Vec3 backedOffMovement;
         Vec3 var10000;
         label158: {
            backedOffMovement = this.vehicle.backOffFromEdgeForCollision$superbwarfare(requestedMovement, movementType);
            Vec3 nativeResolved = this.collide(backedOffMovement, allowAirborneStep);
            if (constrainResolved != null) {
               var10000 = (Vec3)constrainResolved.invoke(nativeResolved);
               if (var10000 != null) {
                  break label158;
               }
            }

            var10000 = nativeResolved;
         }

         Vec3 resolved = var10000;
         if (resolved.lengthSqr() > 1.0E-7) {
            this.vehicle.setPos(this.vehicle.getX() + resolved.x, this.vehicle.getY() + resolved.y, this.vehicle.getZ() + resolved.z);
         }

         profiler.popPush("rest");
         boolean collidedX = !Mth.equal(backedOffMovement.x, resolved.x);
         boolean collidedZ = !Mth.equal(backedOffMovement.z, resolved.z);
         this.vehicle.horizontalCollision = collidedX || collidedZ;
         this.vehicle.verticalCollision = backedOffMovement.y != resolved.y;
         this.vehicle.verticalCollisionBelow = this.vehicle.verticalCollision && backedOffMovement.y < 0.0;
         this.vehicle.minorHorizontalCollision = this.vehicle.horizontalCollision
            ? this.vehicle.isHorizontalCollisionMinorForCollision$superbwarfare(resolved)
            : false;
         this.vehicle.setOnGroundForCollision$superbwarfare(this.vehicle.verticalCollisionBelow, resolved);
         BlockPos onPosition = this.vehicle.getOnPositionForCollision$superbwarfare(0.2F);
         BlockState blockState = this.vehicle.level().getBlockState(onPosition);
         if (!this.vehicle.isRemoved()) {
            if (this.vehicle.horizontalCollision) {
               Vec3 motion = this.vehicle.getDeltaMovement();
               this.vehicle.setDeltaMovement(collidedX ? 0.0 : motion.x, motion.y, collidedZ ? 0.0 : motion.z);
            }

            Block block = blockState.getBlock();
            if (backedOffMovement.y != resolved.y) {
               block.updateEntityAfterFallOn((BlockGetter)this.vehicle.level(), this.vehicle);
            }

            if (this.vehicle.onGround()) {
               block.stepOn(this.vehicle.level(), onPosition, blockState, this.vehicle);
            }

            return;
         }
      } finally {
         profiler.pop();
      }
   }

   // $VF: synthetic method
   public static void move$default(VehicleCollisionEnvironmentService var0, MoverType var1, Vec3 var2, boolean var3, Function1 var4, int var5, Object var6) {
      if ((var5 & 4) != 0) {
         var3 = false;
      }

      if ((var5 & 8) != 0) {
         var4 = null;
      }

      var0.move(var1, var2, var3, var4);
   }

   private static final Vec3 collide$lambda$1(VehicleCollisionEnvironmentService this$0, List $collisions, Vec3 movement, AABB box) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(movement, "movement");
      Intrinsics.checkNotNullParameter(box, "box");
      VehicleEntity var10000 = this$0.vehicle;
      Intrinsics.checkNotNull($collisions);
      return var10000.resolveCollisionBoundingBox$superbwarfare(movement, box, $collisions);
   }
}
