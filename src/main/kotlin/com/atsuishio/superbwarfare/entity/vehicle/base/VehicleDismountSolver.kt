package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.tools.OBB
import java.util.function.Predicate
import java.util.function.UnaryOperator
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.entity.vehicle.DismountHelper
import net.minecraft.world.level.CollisionGetter
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

public object VehicleDismountSolver {
   private const val BOX_MARGIN: Double = 0.05
   private const val OBB_MARGIN: Double = 0.05
   private const val WALKABLE_DECK_TOLERANCE: Double = 0.15
   private const val GROUND_SNAP_MAX_DELTA: Double = 1.75
   private final val RADIAL_STEP_RINGS: DoubleArray = new double[]{0.0, 0.75, 1.5, 2.5, 3.5}
   private final val STEP_OUT_EXTENSIONS: DoubleArray = new double[]{0.5, 1.0, 1.75, 2.5, 3.5}
   private final val PROBE_ANGLES_DEG: DoubleArray = new double[]{90.0, -90.0, 120.0, -120.0, 150.0, -150.0, 180.0, 60.0, -60.0, 30.0, -30.0, 0.0}

   @JvmStatic
   public fun playerBoundsAt(feet: Vec3, playerWidth: Double, playerHeight: Double): AABB {
      return AABB(
         feet.x - playerWidth * 0.5, feet.y, feet.z - playerWidth * 0.5, feet.x + playerWidth * 0.5, feet.y + playerHeight, feet.z + playerWidth * 0.5
      )
   }

   @JvmOverloads
   @JvmStatic
   public fun isClearCandidate(
      candidate: Vec3,
      vehicleBox: AABB,
      obbs: List<OBB>,
      playerWidth: Double,
      playerHeight: Double,
      worldClear: Predicate<AABB>,
      checkVehicleBox: Boolean = true
   ): Boolean {
      var playerBox: Double = candidate.x
      if (!java.lang.Double.isInfinite(candidate.x) && !java.lang.Double.isNaN(playerBox)) {
         playerBox = candidate.y
         if (!java.lang.Double.isInfinite(candidate.y) && !java.lang.Double.isNaN(playerBox)) {
            playerBox = candidate.z
            if (!java.lang.Double.isInfinite(candidate.z) && !java.lang.Double.isNaN(playerBox)) {
               val var22: AABB = playerBoundsAt(candidate, playerWidth, playerHeight)
               if (!worldClear.test(var22)) {
                  return false
               }

               val walkableDeck: Boolean = candidate.y >= vehicleBox.maxY - 0.15
               if (checkVehicleBox && !(candidate.y >= vehicleBox.maxY - 0.15) && var22.intersects(vehicleBox.inflate(0.05))) {
                  return false
               }

               val inflateXZ: Double = playerWidth * 0.5 + 0.05
               val inflateY: Double = if (walkableDeck) 0.0 else playerWidth * 0.5 + 0.05
               val obbProbeBox: AABB = if (walkableDeck)
                  AABB(var22.minX, RangesKt.coerceAtMost(candidate.y + 0.15, var22.maxY - 0.05), var22.minZ, var22.maxX, var22.maxY, var22.maxZ)
                  else
                  var22

               for (OBB obb : obbs) {
                  if (OBB.Companion.isColliding(obb.inflate(inflateXZ, inflateY, inflateXZ), obbProbeBox)) {
                     return false
                  }
               }

               return true
            }
         }
      }

      return false
   }

   @JvmOverloads
   @JvmStatic
   public fun snapToNearbyFloor(level: CollisionGetter, candidate: Vec3, maxDelta: Double = 1.75): Vec3? {
      val baseX: Double = candidate.x
      val baseZ: Double = candidate.z
      val bx: Int = Mth.floor(candidate.x)
      val by: Int = Mth.floor(candidate.y)
      val bz: Int = Mth.floor(baseZ)
      var best: Vec3 = null
      var bestDist: Double = java.lang.Double.POSITIVE_INFINITY

      val var15: IntArray
      for (int dy : var15) {
         val pos: BlockPos = BlockPos(bx, by + dy, bz)
         val floorHeight: Double = level.getBlockFloorHeight(pos)
         if (DismountHelper.isBlockFloorValid(floorHeight)) {
            val y: Double = pos.getY() + floorHeight
            val dist: Double = Math.abs(y - candidate.y)
            if (dist <= maxDelta && dist < bestDist) {
               bestDist = dist
               best = Vec3(baseX, y, baseZ)
            }
         }
      }

      return best
   }

   @JvmStatic
   public fun solve(
      vehicleCenter: Vec3,
      vehicleYawDeg: Float,
      vehicleBox: AABB,
      obbs: List<OBB>,
      grounded: Boolean,
      playerWidth: Double,
      playerHeight: Double,
      primaryCandidate: Vec3?,
      secondaryCandidate: Vec3?,
      worldClear: Predicate<AABB>,
      floorSnapper: UnaryOperator<Vec3?>?
   ): Vec3? {
      return INSTANCE.solveInternal(
         vehicleCenter,
         vehicleYawDeg,
         vehicleBox,
         obbs,
         grounded,
         playerWidth,
         playerHeight,
         primaryCandidate,
         secondaryCandidate,
         worldClear,
         floorSnapper,
         true
      )
   }

   private fun solveInternal(
      vehicleCenter: Vec3,
      vehicleYawDeg: Float,
      vehicleBox: AABB,
      obbs: List<OBB>,
      grounded: Boolean,
      playerWidth: Double,
      playerHeight: Double,
      primaryCandidate: Vec3?,
      secondaryCandidate: Vec3?,
      worldClear: Predicate<AABB>,
      floorSnapper: UnaryOperator<Vec3?>?,
      checkVehicleBox: Boolean
   ): Vec3? {
      var halfW: Vec3 = solveInternal$tryCandidate(
         vehicleBox, grounded, floorSnapper, obbs, playerWidth, playerHeight, worldClear, checkVehicleBox, primaryCandidate
      )
      if (halfW != null) {
         return halfW
      } else {
         halfW = solveInternal$tryCandidate(
            vehicleBox, grounded, floorSnapper, obbs, playerWidth, playerHeight, worldClear, checkVehicleBox, secondaryCandidate
         )
         if (halfW != null) {
            return halfW
         } else {
            val var69: Double = playerWidth * 0.5
            val probeY: Double = if (primaryCandidate != null)
               primaryCandidate.y
               else
               (if (secondaryCandidate != null) secondaryCandidate.y else vehicleBox.minY)
            val yawRad: Double = Math.toRadians(vehicleYawDeg.toDouble())
            val fwdX: Double = -Math.sin(yawRad)
            val fwdZ: Double = Math.cos(yawRad)
            val rightX: Double = -fwdZ
            val rightZ: Double = fwdX
            var bestOutwardFallback: Vec3 = null
            val alwaysWorldClear: Predicate = VehicleDismountSolver::solveInternal$lambda$2

            for (double ring : RADIAL_STEP_RINGS) {
               for (double angleDeg : PROBE_ANGLES_DEG) {
                  val a: Double = Math.toRadians(angleDeg)
                  val cosA: Double = Math.cos(a)
                  val sinA: Double = Math.sin(a)
                  val dirX: Double = fwdX * cosA + rightX * sinA
                  val dirZ: Double = fwdZ * cosA + rightZ * sinA
                  val dist: Double = this.horizontalExtentAlong(
                        vehicleCenter.x, vehicleCenter.z, dirX, fwdZ * cosA + rightZ * sinA, vehicleBox, obbs, checkVehicleBox
                     )
                     + var69
                     + 0.05
                     + 0.15
                     + ring
                  val cx: Double = vehicleCenter.x + dirX * dist
                  val cz: Double = vehicleCenter.z + dirZ * dist

                  val var10000: DoubleArray
                  for (double dy : var10000) {
                     val probe: Vec3 = Vec3(cx, probeY + dy, cz)
                     if (bestOutwardFallback == null && isClearCandidate(probe, vehicleBox, obbs, playerWidth, playerHeight, alwaysWorldClear, checkVehicleBox)
                        )
                      {
                        bestOutwardFallback = probe
                     }

                     val var65: Vec3 = solveInternal$tryCandidate(
                        vehicleBox, grounded, floorSnapper, obbs, playerWidth, playerHeight, worldClear, checkVehicleBox, probe
                     )
                     if (var65 != null) {
                        return var65
                     }
                  }
               }
            }

            return bestOutwardFallback
         }
      }
   }

   @JvmStatic
   public fun solveStepOut(
      vehicleCenter: Vec3,
      vehicleYawDeg: Float,
      vehicleBox: AABB,
      obbs: List<OBB>,
      grounded: Boolean,
      playerWidth: Double,
      playerHeight: Double,
      exitPoint: Vec3,
      worldClear: Predicate<AABB>,
      floorSnapper: UnaryOperator<Vec3?>?
   ): Vec3 {
      if (grounded && floorSnapper != null) {
         val dx: Vec3 = floorSnapper.apply(exitPoint)
         if (dx != null && isClearCandidate(dx, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false)) {
            return dx
         }
      }

      if (isClearCandidate(exitPoint, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false)) {
         return exitPoint
      } else {
         val var29: Double = exitPoint.x - vehicleCenter.x
         val dz: Double = exitPoint.z - vehicleCenter.z
         val horizLen: Double = Math.hypot(var29, exitPoint.z - vehicleCenter.z)
         if (horizLen > 1.0E-4) {
            val ux: Double = var29 / horizLen
            val uz: Double = dz / horizLen

            for (double ext : STEP_OUT_EXTENSIONS) {
               val extended: Vec3 = Vec3(exitPoint.x + ux * ext, exitPoint.y, exitPoint.z + uz * ext)
               if (grounded && floorSnapper != null) {
                  val snapped: Vec3 = floorSnapper.apply(extended)
                  if (snapped != null && isClearCandidate(snapped, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false)) {
                     return snapped
                  }
               }

               if (isClearCandidate(extended, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false)) {
                  return extended
               }
            }
         }

         var var10000: Vec3 = INSTANCE.solveInternal(
            vehicleCenter, vehicleYawDeg, vehicleBox, obbs, grounded, playerWidth, playerHeight, exitPoint, null, worldClear, floorSnapper, false
         )
         if (var10000 == null) {
            var10000 = exitPoint
         }

         return var10000
      }
   }

   private fun horizontalExtentAlong(
      centerX: Double,
      centerZ: Double,
      dirX: Double,
      dirZ: Double,
      vehicleBox: AABB,
      obbs: List<OBB>,
      includeVehicleBox: Boolean
   ): Double {
      var maxProj: Double = 0.0
      if (includeVehicleBox) {
         var obb: DoubleArray = new double[]{vehicleBox.minX, vehicleBox.maxX}
         obb = new double[]{vehicleBox.minZ, vehicleBox.maxZ}

         for (double px : zs) {
            for (double pz : zs) {
               val proj: Double = (px - centerX) * dirX + (pz - centerZ) * dirZ
               if ((px - centerX) * dirX + (pz - centerZ) * dirZ > maxProj) {
                  maxProj = proj
               }
            }
         }
      }

      for (OBB obb : obbs) {
         for (Vector3d v : obb.getVertices()) {
            val var33: Double = (v.x - centerX) * dirX + (v.z - centerZ) * dirZ
            if ((v.x - centerX) * dirX + (v.z - centerZ) * dirZ > maxProj) {
               maxProj = var33
            }
         }
      }

      return maxProj
   }

   @JvmOverloads
   @JvmStatic
   fun isClearCandidate(candidate: Vec3, vehicleBox: AABB, obbs: MutableList<OBB>, playerWidth: Double, playerHeight: Double, worldClear: Predicate<AABB>): Boolean {
      return isClearCandidate$default(candidate, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false, 64, null)
   }

   @JvmOverloads
   @JvmStatic
   fun snapToNearbyFloor(level: CollisionGetter, candidate: Vec3): Vec3 {
      return snapToNearbyFloor$default(level, candidate, 0.0, 4, null)
   }

   @JvmStatic
   fun `solveInternal$tryCandidate`(
      `$vehicleBox`: AABB,
      `$grounded`: Boolean,
      `$floorSnapper`: UnaryOperator<Vec3>,
      `$obbs`: MutableList<OBB>,
      `$playerWidth`: Double,
      `$playerHeight`: Double,
      `$worldClear`: Predicate<AABB>,
      `$checkVehicleBox`: Boolean,
      raw: Vec3
   ): Vec3 {
      if (raw == null) {
         return null
      } else {
         if (`$grounded` && `$floorSnapper` != null && !(raw.y >= `$vehicleBox`.maxY - 0.15)) {
            val snapped: Vec3 = `$floorSnapper`.apply(raw)
            if (snapped != null && isClearCandidate(snapped, `$vehicleBox`, `$obbs`, `$playerWidth`, `$playerHeight`, `$worldClear`, `$checkVehicleBox`)) {
               return snapped
            }
         }

         return if (isClearCandidate(raw, `$vehicleBox`, `$obbs`, `$playerWidth`, `$playerHeight`, `$worldClear`, `$checkVehicleBox`)) raw else null
      }
   }

   @JvmStatic
   fun `solveInternal$lambda$2`(it: AABB): Boolean {
      return true
   }
}
