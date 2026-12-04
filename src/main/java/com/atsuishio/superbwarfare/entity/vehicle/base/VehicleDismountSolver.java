package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.tools.OBB;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public final class VehicleDismountSolver {
   @NotNull
   public static final VehicleDismountSolver INSTANCE = new VehicleDismountSolver();
   private static final double BOX_MARGIN = 0.05;
   private static final double OBB_MARGIN = 0.05;
   private static final double WALKABLE_DECK_TOLERANCE = 0.15;
   private static final double GROUND_SNAP_MAX_DELTA = 1.75;
   @NotNull
   private static final double[] RADIAL_STEP_RINGS;
   @NotNull
   private static final double[] STEP_OUT_EXTENSIONS;
   @NotNull
   private static final double[] PROBE_ANGLES_DEG;

   private VehicleDismountSolver() {
   }

   @JvmStatic
   @NotNull
   public static final AABB playerBoundsAt(@NotNull Vec3 feet, double playerWidth, double playerHeight) {
      Intrinsics.checkNotNullParameter(feet, "feet");
      double halfW = playerWidth * 0.5;
      return new AABB(feet.x - halfW, feet.y, feet.z - halfW, feet.x + halfW, feet.y + playerHeight, feet.z + halfW);
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean isClearCandidate(
      @NotNull Vec3 candidate,
      @NotNull AABB vehicleBox,
      @NotNull List<OBB> obbs,
      double playerWidth,
      double playerHeight,
      @NotNull Predicate<AABB> worldClear,
      boolean checkVehicleBox
   ) {
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      Intrinsics.checkNotNullParameter(vehicleBox, "vehicleBox");
      Intrinsics.checkNotNullParameter(obbs, "obbs");
      Intrinsics.checkNotNullParameter(worldClear, "worldClear");
      double playerBox = candidate.x;
      if (!Double.isInfinite(playerBox) && !Double.isNaN(playerBox)) {
         playerBox = candidate.y;
         if (!Double.isInfinite(playerBox) && !Double.isNaN(playerBox)) {
            playerBox = candidate.z;
            if (!Double.isInfinite(playerBox) && !Double.isNaN(playerBox)) {
               AABB playerBoxx = playerBoundsAt(candidate, playerWidth, playerHeight);
               if (!worldClear.test(playerBoxx)) {
                  return false;
               }

               boolean walkableDeck = candidate.y >= vehicleBox.maxY - 0.15;
               if (checkVehicleBox && !walkableDeck && playerBoxx.intersects(vehicleBox.inflate(0.05))) {
                  return false;
               }

               double halfW = playerWidth * 0.5;
               double inflateXZ = halfW + 0.05;
               double inflateY = walkableDeck ? 0.0 : inflateXZ;
               AABB obbProbeBox = walkableDeck
                  ? new AABB(
                     playerBoxx.minX,
                     RangesKt.coerceAtMost(candidate.y + 0.15, playerBoxx.maxY - 0.05),
                     playerBoxx.minZ,
                     playerBoxx.maxX,
                     playerBoxx.maxY,
                     playerBoxx.maxZ
                  )
                  : playerBoxx;

               for (OBB obb : obbs) {
                  if (OBB.Companion.isColliding(obb.inflate(inflateXZ, inflateY, inflateXZ), obbProbeBox)) {
                     return false;
                  }
               }

               return true;
            }
         }
      }

      return false;
   }

   // $VF: synthetic method
   public static boolean isClearCandidate$default(
      Vec3 var0, AABB var1, List var2, double var3, double var5, Predicate var7, boolean var8, int var9, Object var10
   ) {
      if ((var9 & 64) != 0) {
         var8 = true;
      }

      return isClearCandidate(var0, var1, var2, var3, var5, var7, var8);
   }

   @JvmStatic
   @JvmOverloads
   @Nullable
   public static final Vec3 snapToNearbyFloor(@NotNull CollisionGetter level, @NotNull Vec3 candidate, double maxDelta) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      double baseX = candidate.x;
      double baseZ = candidate.z;
      int bx = Mth.floor(baseX);
      int by = Mth.floor(candidate.y);
      int bz = Mth.floor(baseZ);
      Vec3 best = null;
      double bestDist = Double.POSITIVE_INFINITY;
      int[] var15 = new int[]{0, -1, 1, -2, 2};
      int[] var14 = var15;
      int var25 = 0;

      for (int var16 = var15.length; var25 < var16; var25++) {
         int dy = var14[var25];
         BlockPos pos = new BlockPos(bx, by + dy, bz);
         double floorHeight = level.getBlockFloorHeight(pos);
         if (DismountHelper.isBlockFloorValid(floorHeight)) {
            double y = pos.getY() + floorHeight;
            double dist = Math.abs(y - candidate.y);
            if (dist <= maxDelta && dist < bestDist) {
               bestDist = dist;
               best = new Vec3(baseX, y, baseZ);
            }
         }
      }

      return best;
   }

   // $VF: synthetic method
   public static Vec3 snapToNearbyFloor$default(CollisionGetter var0, Vec3 var1, double var2, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var2 = 1.75;
      }

      return snapToNearbyFloor(var0, var1, var2);
   }

   @JvmStatic
   @Nullable
   public static final Vec3 solve(
      @NotNull Vec3 vehicleCenter,
      float vehicleYawDeg,
      @NotNull AABB vehicleBox,
      @NotNull List<OBB> obbs,
      boolean grounded,
      double playerWidth,
      double playerHeight,
      @Nullable Vec3 primaryCandidate,
      @Nullable Vec3 secondaryCandidate,
      @NotNull Predicate<AABB> worldClear,
      @Nullable UnaryOperator<Vec3> floorSnapper
   ) {
      Intrinsics.checkNotNullParameter(vehicleCenter, "vehicleCenter");
      Intrinsics.checkNotNullParameter(vehicleBox, "vehicleBox");
      Intrinsics.checkNotNullParameter(obbs, "obbs");
      Intrinsics.checkNotNullParameter(worldClear, "worldClear");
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
      );
   }

   private final Vec3 solveInternal(
      Vec3 vehicleCenter,
      float vehicleYawDeg,
      AABB vehicleBox,
      List<OBB> obbs,
      boolean grounded,
      double playerWidth,
      double playerHeight,
      Vec3 primaryCandidate,
      Vec3 secondaryCandidate,
      Predicate<AABB> worldClear,
      UnaryOperator<Vec3> floorSnapper,
      boolean checkVehicleBox
   ) {
      Vec3 halfW = solveInternal$tryCandidate(
         vehicleBox, grounded, floorSnapper, obbs, playerWidth, playerHeight, worldClear, checkVehicleBox, primaryCandidate
      );
      if (halfW != null) {
         int $i$a$_let_VehicleDismountSolver$solveInternal$1 = 0;
         return halfW;
      } else {
         halfW = solveInternal$tryCandidate(
            vehicleBox, grounded, floorSnapper, obbs, playerWidth, playerHeight, worldClear, checkVehicleBox, secondaryCandidate
         );
         if (halfW != null) {
            int $i$a$_let_VehicleDismountSolver$solveInternal$2 = 0;
            return halfW;
         } else {
            double halfWx = playerWidth * 0.5;
            double probeY = primaryCandidate != null ? primaryCandidate.y : (secondaryCandidate != null ? secondaryCandidate.y : vehicleBox.minY);
            double yawRad = Math.toRadians(vehicleYawDeg);
            double fwdX = -Math.sin(yawRad);
            double fwdZ = Math.cos(yawRad);
            double rightX = -fwdZ;
            double rightZ = fwdX;
            Vec3 bestOutwardFallback = null;
            Predicate alwaysWorldClear = _a0 -> VehicleDismountSolver.solveInternal$lambda$2((AABB)_a0);
            double[] var31 = RADIAL_STEP_RINGS;
            int var32 = 0;

            for (int var33 = var31.length; var32 < var33; var32++) {
               double ring = var31[var32];
               double[] var36 = PROBE_ANGLES_DEG;
               int var37 = 0;

               for (int var38 = var36.length; var37 < var38; var37++) {
                  double angleDeg = var36[var37];
                  double a = Math.toRadians(angleDeg);
                  double cosA = Math.cos(a);
                  double sinA = Math.sin(a);
                  double dirX = fwdX * cosA + rightX * sinA;
                  double dirZ = fwdZ * cosA + rightZ * sinA;
                  double extent = this.horizontalExtentAlong(vehicleCenter.x, vehicleCenter.z, dirX, dirZ, vehicleBox, obbs, checkVehicleBox);
                  double dist = extent + halfWx + 0.05 + 0.15 + ring;
                  double cx = vehicleCenter.x + dirX * dist;
                  double cz = vehicleCenter.z + dirZ * dist;
                  double[] var10000;
                  if (grounded) {
                     double[] var60 = new double[]{0.0, 0.75, -0.5, 1.5};
                     var10000 = var60;
                  } else {
                     double[] var71 = new double[]{0.0, 0.5, -0.5};
                     var10000 = var71;
                  }

                  double[] yOffsets = var10000;
                  int var72 = 0;

                  for (int var61 = yOffsets.length; var72 < var61; var72++) {
                     double dy = yOffsets[var72];
                     Vec3 probe = new Vec3(cx, probeY + dy, cz);
                     if (bestOutwardFallback == null && isClearCandidate(probe, vehicleBox, obbs, playerWidth, playerHeight, alwaysWorldClear, checkVehicleBox)
                        )
                      {
                        bestOutwardFallback = probe;
                     }

                     Vec3 var65 = solveInternal$tryCandidate(
                        vehicleBox, grounded, floorSnapper, obbs, playerWidth, playerHeight, worldClear, checkVehicleBox, probe
                     );
                     if (var65 != null) {
                        int $i$a$_let_VehicleDismountSolver$solveInternal$3 = 0;
                        return var65;
                     }
                  }
               }
            }

            return bestOutwardFallback;
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final Vec3 solveStepOut(
      @NotNull Vec3 vehicleCenter,
      float vehicleYawDeg,
      @NotNull AABB vehicleBox,
      @NotNull List<OBB> obbs,
      boolean grounded,
      double playerWidth,
      double playerHeight,
      @NotNull Vec3 exitPoint,
      @NotNull Predicate<AABB> worldClear,
      @Nullable UnaryOperator<Vec3> floorSnapper
   ) {
      Intrinsics.checkNotNullParameter(vehicleCenter, "vehicleCenter");
      Intrinsics.checkNotNullParameter(vehicleBox, "vehicleBox");
      Intrinsics.checkNotNullParameter(obbs, "obbs");
      Intrinsics.checkNotNullParameter(exitPoint, "exitPoint");
      Intrinsics.checkNotNullParameter(worldClear, "worldClear");
      if (grounded && floorSnapper != null) {
         Vec3 snapped = floorSnapper.apply(exitPoint);
         if (snapped != null && isClearCandidate(snapped, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false)) {
            return snapped;
         }
      }

      if (isClearCandidate(exitPoint, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false)) {
         return exitPoint;
      } else {
         double dx = exitPoint.x - vehicleCenter.x;
         double dz = exitPoint.z - vehicleCenter.z;
         double horizLen = Math.hypot(dx, dz);
         if (horizLen > 1.0E-4) {
            double ux = dx / horizLen;
            double uz = dz / horizLen;
            double[] var22 = STEP_OUT_EXTENSIONS;
            int var23 = 0;

            for (int var24 = var22.length; var23 < var24; var23++) {
               double ext = var22[var23];
               Vec3 extended = new Vec3(exitPoint.x + ux * ext, exitPoint.y, exitPoint.z + uz * ext);
               if (grounded && floorSnapper != null) {
                  Vec3 snapped = floorSnapper.apply(extended);
                  if (snapped != null && isClearCandidate(snapped, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false)) {
                     return snapped;
                  }
               }

               if (isClearCandidate(extended, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false)) {
                  return extended;
               }
            }
         }

         Vec3 var10000 = INSTANCE.solveInternal(
            vehicleCenter, vehicleYawDeg, vehicleBox, obbs, grounded, playerWidth, playerHeight, exitPoint, null, worldClear, floorSnapper, false
         );
         if (var10000 == null) {
            var10000 = exitPoint;
         }

         return var10000;
      }
   }

   private final double horizontalExtentAlong(
      double centerX, double centerZ, double dirX, double dirZ, AABB vehicleBox, List<OBB> obbs, boolean includeVehicleBox
   ) {
      double maxProj = 0.0;
      if (includeVehicleBox) {
         double[] zs = new double[]{vehicleBox.minX, vehicleBox.maxX};
         double[] xs = zs;
         double[] var16 = new double[]{vehicleBox.minZ, vehicleBox.maxZ};
         zs = var16;
         int var29 = 0;

         for (int var17 = zs.length; var29 < var17; var29++) {
            double px = xs[var29];
            int proj = 0;

            for (int var21 = zs.length; proj < var21; proj++) {
               double pz = zs[proj];
               double projx = (px - centerX) * dirX + (pz - centerZ) * dirZ;
               if (projx > maxProj) {
                  maxProj = projx;
               }
            }
         }
      }

      for (OBB obb : obbs) {
         Vector3d[] var30 = obb.getVertices();
         int var31 = 0;

         for (int var32 = var30.length; var31 < var32; var31++) {
            Vector3d v = var30[var31];
            double proj = (v.x - centerX) * dirX + (v.z - centerZ) * dirZ;
            if (proj > maxProj) {
               maxProj = proj;
            }
         }
      }

      return maxProj;
   }

   @JvmStatic
   @JvmOverloads
   public static final boolean isClearCandidate(
      @NotNull Vec3 candidate, @NotNull AABB vehicleBox, @NotNull List<OBB> obbs, double playerWidth, double playerHeight, @NotNull Predicate<AABB> worldClear
   ) {
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      Intrinsics.checkNotNullParameter(vehicleBox, "vehicleBox");
      Intrinsics.checkNotNullParameter(obbs, "obbs");
      Intrinsics.checkNotNullParameter(worldClear, "worldClear");
      return isClearCandidate$default(candidate, vehicleBox, obbs, playerWidth, playerHeight, worldClear, false, 64, null);
   }

   @JvmStatic
   @JvmOverloads
   @Nullable
   public static final Vec3 snapToNearbyFloor(@NotNull CollisionGetter level, @NotNull Vec3 candidate) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(candidate, "candidate");
      return snapToNearbyFloor$default(level, candidate, 0.0, 4, null);
   }

   private static final Vec3 solveInternal$tryCandidate(
      AABB $vehicleBox,
      boolean $grounded,
      UnaryOperator<Vec3> $floorSnapper,
      List<OBB> $obbs,
      double $playerWidth,
      double $playerHeight,
      Predicate<AABB> $worldClear,
      boolean $checkVehicleBox,
      Vec3 raw
   ) {
      if (raw == null) {
         return null;
      } else {
         boolean walkableDeck = raw.y >= $vehicleBox.maxY - 0.15;
         if ($grounded && $floorSnapper != null && !walkableDeck) {
            Vec3 snapped = $floorSnapper.apply(raw);
            if (snapped != null && isClearCandidate(snapped, $vehicleBox, $obbs, $playerWidth, $playerHeight, $worldClear, $checkVehicleBox)) {
               return snapped;
            }
         }

         return isClearCandidate(raw, $vehicleBox, $obbs, $playerWidth, $playerHeight, $worldClear, $checkVehicleBox) ? raw : null;
      }
   }

   private static final boolean solveInternal$lambda$2(AABB it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return true;
   }

   static {
      double[] var0 = new double[]{0.0, 0.75, 1.5, 2.5, 3.5};
      RADIAL_STEP_RINGS = var0;
      var0 = new double[]{0.5, 1.0, 1.75, 2.5, 3.5};
      STEP_OUT_EXTENSIONS = var0;
      var0 = new double[]{90.0, -90.0, 120.0, -120.0, 150.0, -150.0, 180.0, 60.0, -60.0, 30.0, -30.0, 0.0};
      PROBE_ANGLES_DEG = var0;
   }
}
