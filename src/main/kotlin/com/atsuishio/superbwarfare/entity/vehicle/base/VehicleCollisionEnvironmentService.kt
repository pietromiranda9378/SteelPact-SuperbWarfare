package com.atsuishio.superbwarfare.entity.vehicle.base

import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraft.world.entity.MoverType
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

internal class VehicleCollisionEnvironmentService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity

   init {
      this.vehicle = vehicle
   }

   public fun collide(requestedMovement: Vec3, allowAirborneStep: Boolean = false): Vec3 {
      label21@
      if (requestedMovement.lengthSqr() == 0.0) {
         return requestedMovement
      } else {
         val bounds: AABB = this.vehicle.getMovementCollisionBounds()
         val collisions: Vec3 = AircraftEntityCollisionService.INSTANCE
            .tryCollide(this.vehicle, requestedMovement, bounds, allowAirborneStep || this.vehicle.onGround(), this.vehicle.getStepHeight().toDouble())
         return collisions ?: VehicleCollisionSolver.INSTANCE
            .collide(
               requestedMovement,
               bounds,
               allowAirborneStep || this.vehicle.onGround(),
               this.vehicle.getStepHeight().toDouble(),
               VehicleCollisionEnvironmentService::collide$lambda$1
            )
      }
   }

   public fun move(movementType: MoverType, requestedMovement: Vec3, allowAirborneStep: Boolean = false, constrainResolved: ((Vec3) -> Vec3)? = null) {
      run label111@{
         val profiler: ProfilerFiller = this.vehicle.level().getProfiler()
         profiler.push("move")

         run label108@{
            try {
               var backedOffMovement: Vec3
               var var10000: Vec3
               run label99@{
                  backedOffMovement = this.vehicle.backOffFromEdgeForCollision$superbwarfare(requestedMovement, movementType)
                  val nativeResolved: Vec3 = this.collide(backedOffMovement, allowAirborneStep)
                  if (constrainResolved != null) {
                     var10000 = constrainResolved.invoke(nativeResolved) as Vec3
                     if (var10000 != null) {
                        return@label99
                     }
                  }

                  var10000 = nativeResolved
               }

               if (var10000.lengthSqr() > 1.0E-7) {
                  this.vehicle.setPos(this.vehicle.getX() + var10000.x, this.vehicle.getY() + var10000.y, this.vehicle.getZ() + var10000.z)
               }

               profiler.popPush("rest")
               val collidedX: Boolean = !Mth.equal(backedOffMovement.x, var10000.x)
               val collidedZ: Boolean = !Mth.equal(backedOffMovement.z, var10000.z)
               this.vehicle.horizontalCollision = collidedX || collidedZ
               this.vehicle.verticalCollision = backedOffMovement.y != var10000.y
               this.vehicle.verticalCollisionBelow = this.vehicle.verticalCollision && backedOffMovement.y < 0.0
               this.vehicle.minorHorizontalCollision = this.vehicle.horizontalCollision
                  && this.vehicle.isHorizontalCollisionMinorForCollision$superbwarfare(var10000)
               this.vehicle.setOnGroundForCollision$superbwarfare(this.vehicle.verticalCollisionBelow, var10000)
               val onPosition: BlockPos = this.vehicle.getOnPositionForCollision$superbwarfare(0.2F)
               val blockState: BlockState = this.vehicle.level().getBlockState(onPosition)
               if (this.vehicle.isRemoved()) {
                  return@label108
               }

               if (this.vehicle.horizontalCollision) {
                  val block: Vec3 = this.vehicle.getDeltaMovement()
                  this.vehicle.setDeltaMovement(if (collidedX) 0.0 else block.x, block.y, if (collidedZ) 0.0 else block.z)
               }

               val var16: Block = blockState.getBlock()
               if (backedOffMovement.y != var10000.y) {
                  var16.updateEntityAfterFallOn(this.vehicle.level() as BlockGetter, this.vehicle)
               }

               if (this.vehicle.onGround()) {
                  var16.stepOn(this.vehicle.level(), onPosition, blockState, this.vehicle)
               }
            } catch (var14: java.lang.Throwable) {
               profiler.pop()
            }

            profiler.pop()
         }

         profiler.pop()
      }
   }

   @JvmStatic
   fun `collide$lambda$1`(`this$0`: VehicleCollisionEnvironmentService, `$collisions`: java.util.List, movement: Vec3, box: AABB): Vec3 {
      val var10000: VehicleEntity = `this$0`.vehicle
      return var10000.resolveCollisionBoundingBox$superbwarfare(movement, box, `$collisions`)
   }
}
