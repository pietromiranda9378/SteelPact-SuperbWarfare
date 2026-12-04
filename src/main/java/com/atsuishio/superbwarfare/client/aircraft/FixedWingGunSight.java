package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleMuzzleFrame;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalShotSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleRangeBallistics;
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.VehicleShotPredictionService;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ShootPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;

@OnlyIn(Dist.CLIENT)
public final class FixedWingGunSight {
   @NotNull
   public static final FixedWingGunSight INSTANCE = new FixedWingGunSight();
   public static final double DEFAULT_RANGE = 600.0;
   public static final double MAX_RANGE = 1000.0;
   private static int vehicleId = -1;
   @Nullable
   private static Object level;
   @Nullable
   private static Vec3 point;
   private static long frameNanos;

   private FixedWingGunSight() {
   }

   @NotNull
   public final FixedWingGunSight.Sight aimPoint(
      @NotNull VehicleEntity vehicle, @NotNull Player player, float partialTick, @NotNull Vec3 camera, @NotNull Vec3 forward
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(camera, "camera");
      Intrinsics.checkNotNullParameter(forward, "forward");
      Vec3 direction = forward.normalize();
      Intrinsics.checkNotNull(direction);
      double range = this.sightRange$superbwarfare(vehicle, player, camera, direction);
      FixedWingGunSight var11 = this;

      FixedWingGunSight $this$aimPoint_u24lambda_u241;
      try {
         $this$aimPoint_u24lambda_u241 = var11;
         int $i$a$-runCatching-FixedWingGunSight$aimPoint$gunPoint$1 = 0;
         NominalShotSnapshot var14 = VehicleShotPredictionService.captureClientNominalSnapshotIfFiredNow(vehicle, (Entity)player, partialTick).getSnapshot();
         Vec3 var10000;
         if (var14 != null) {
            int $i$a$-let-FixedWingGunSight$aimPoint$gunPoint$1$1 = 0;
            var10000 = VehicleRangeBallistics.INSTANCE.atRangePlane(var14, camera, direction, range);
         } else {
            var10000 = null;
         }

         $this$aimPoint_u24lambda_u241 = (FixedWingGunSight)Result.constructor-impl(var10000);
      } catch (Throwable var17) {
         $this$aimPoint_u24lambda_u241 = (FixedWingGunSight)Result.constructor-impl(ResultKt.createFailure(var17));
      }

      Vec3 world = (Vec3)(Result.isFailure-impl($this$aimPoint_u24lambda_u241) ? null : $this$aimPoint_u24lambda_u241);
      Vec3 var25;
      if (world != null) {
         label69: {
            int $i$a$-takeIf-FixedWingGunSight$aimPoint$gunPoint$2 = 0;
            double var21 = world.x;
            if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
               var21 = world.y;
               if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
                  var21 = world.z;
                  if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
                     var24 = true;
                     break label69;
                  }
               }
            }

            var24 = false;
         }

         var25 = var24 ? world : null;
      } else {
         var25 = null;
      }

      Vec3 gunPoint = var25;
      var25 = gunPoint;
      if (gunPoint == null) {
         var25 = camera.add(direction.scale(range));
      }

      world = var25;
      vehicleId = vehicle.getId();
      level = vehicle.level();
      point = world;
      frameNanos = System.nanoTime();
      Intrinsics.checkNotNull(world);
      return new FixedWingGunSight.Sight(world, range, gunPoint != null);
   }

   @NotNull
   public final FixedWingGunSight.Sight pilotBallisticSight(
      @NotNull VehicleEntity vehicle, @NotNull Player player, float partialTick, @NotNull Vec3 referenceOrigin, @NotNull Vec3 bodyForward
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(referenceOrigin, "referenceOrigin");
      Intrinsics.checkNotNullParameter(bodyForward, "bodyForward");
      Vec3 fallbackDirection = bodyForward.normalize();
      FixedWingGunSight range = this;

      FixedWingGunSight $this$pilotBallisticSight_u24lambda_u243;
      try {
         $this$pilotBallisticSight_u24lambda_u243 = range;
         int $i$a$-runCatching-FixedWingGunSight$pilotBallisticSight$snapshot$1 = 0;
         $this$pilotBallisticSight_u24lambda_u243 = (FixedWingGunSight)Result.constructor-impl(
            VehicleShotPredictionService.captureClientNominalSnapshotIfFiredNow(vehicle, (Entity)player, partialTick).getSnapshot()
         );
      } catch (Throwable var19) {
         $this$pilotBallisticSight_u24lambda_u243 = (FixedWingGunSight)Result.constructor-impl(ResultKt.createFailure(var19));
      }

      NominalShotSnapshot traceDirection = (NominalShotSnapshot)(
         Result.isFailure-impl($this$pilotBallisticSight_u24lambda_u243) ? null : $this$pilotBallisticSight_u24lambda_u243
      );
      NominalShotSnapshot var10000;
      if (traceDirection != null) {
         int $i$a$-let-FixedWingGunSight$pilotBallisticSight$snapshot$2 = 0;
         var10000 = INSTANCE.centerSymmetricWingPod(vehicle, partialTick, traceDirection);
      } else {
         var10000 = null;
      }

      NominalShotSnapshot snapshot;
      label154: {
         snapshot = var10000;
         if (snapshot != null) {
            VehicleMuzzleFrame var21 = snapshot.getMuzzle();
            if (var21 != null) {
               $this$pilotBallisticSight_u24lambda_u243 = var21.getDirection();
               if ($this$pilotBallisticSight_u24lambda_u243 != null) {
                  label144: {
                     int $i$a$-takeIf-FixedWingGunSight$pilotBallisticSight$traceDirection$1 = 0;
                     double var15 = $this$pilotBallisticSight_u24lambda_u243.x;
                     if (!Double.isInfinite(var15) && !Double.isNaN(var15)) {
                        var15 = $this$pilotBallisticSight_u24lambda_u243.y;
                        if (!Double.isInfinite(var15) && !Double.isNaN(var15)) {
                           var15 = $this$pilotBallisticSight_u24lambda_u243.z;
                           if (!Double.isInfinite(var15) && !Double.isNaN(var15) && $this$pilotBallisticSight_u24lambda_u243.lengthSqr() > 1.0E-12) {
                              var38 = true;
                              break label144;
                           }
                        }
                     }

                     var38 = false;
                  }

                  Vec3 var26 = var38 ? $this$pilotBallisticSight_u24lambda_u243 : null;
                  if (var26 != null) {
                     Vec3 world = var26.normalize();
                     if (world != null) {
                        var39 = world;
                        break label154;
                     }
                  }
               }
            }
         }

         var39 = fallbackDirection;
      }

      Vec3 traceDirectionx = var39;
      Intrinsics.checkNotNull(traceDirectionx);
      double rangex = this.sightRange$superbwarfare(vehicle, player, referenceOrigin, traceDirectionx);
      FixedWingGunSight it = this;

      FixedWingGunSight $this$pilotBallisticSight_u24lambda_u247;
      try {
         $this$pilotBallisticSight_u24lambda_u247 = it;
         int $i$a$-runCatching-FixedWingGunSight$pilotBallisticSight$gunPoint$1 = 0;
         Vec3 var40;
         if (snapshot != null) {
            int $i$a$-let-FixedWingGunSight$pilotBallisticSight$gunPoint$1$1 = 0;
            var40 = VehicleRangeBallistics.INSTANCE.atRangePlane(snapshot, referenceOrigin, traceDirectionx, rangex);
         } else {
            var40 = null;
         }

         $this$pilotBallisticSight_u24lambda_u247 = (FixedWingGunSight)Result.constructor-impl(var40);
      } catch (Throwable var18) {
         $this$pilotBallisticSight_u24lambda_u247 = (FixedWingGunSight)Result.constructor-impl(ResultKt.createFailure(var18));
      }

      Vec3 world = (Vec3)(Result.isFailure-impl($this$pilotBallisticSight_u24lambda_u247) ? null : $this$pilotBallisticSight_u24lambda_u247);
      Vec3 var42;
      if (world != null) {
         label115: {
            int $i$a$-takeIf-FixedWingGunSight$pilotBallisticSight$gunPoint$2 = 0;
            double itx = world.x;
            if (!Double.isInfinite(itx) && !Double.isNaN(itx)) {
               itx = world.y;
               if (!Double.isInfinite(itx) && !Double.isNaN(itx)) {
                  itx = world.z;
                  if (!Double.isInfinite(itx) && !Double.isNaN(itx)) {
                     var41 = true;
                     break label115;
                  }
               }
            }

            var41 = false;
         }

         var42 = var41 ? world : null;
      } else {
         var42 = null;
      }

      Vec3 gunPoint = var42;
      Vec3 var43 = gunPoint;
      if (gunPoint == null) {
         var43 = referenceOrigin.add(fallbackDirection.scale(rangex));
      }

      world = var43;
      vehicleId = vehicle.getId();
      level = vehicle.level();
      point = world;
      frameNanos = System.nanoTime();
      Intrinsics.checkNotNull(world);
      return new FixedWingGunSight.Sight(world, rangex, gunPoint != null);
   }

   private final NominalShotSnapshot centerSymmetricWingPod(VehicleEntity vehicle, float partialTick, NominalShotSnapshot snapshot) {
      GunData var10000 = vehicle.getGunData(snapshot.getSeatIndex(), snapshot.getSelectedWeaponIndex());
      if (var10000 == null) {
         return snapshot;
      } else {
         GunData gunData = var10000;
         ShootPos shootPos = gunData.get(GunProp.SHOOT_POS);
         String transformName = shootPos.getTransform();
         if (!Intrinsics.areEqual(transformName, "Vehicle") && !Intrinsics.areEqual(transformName, "Default")) {
            return snapshot;
         } else {
            label130: {
               ArrayList positions = shootPos.getPositions();
               if (positions.size() >= 2) {
                  Iterator hull = positions.iterator();
                  if (!hull.hasNext()) {
                     throw new NoSuchElementException();
                  }

                  Vec3 it = (Vec3)hull.next();
                  int $i$a$-minOf-FixedWingGunSight$centerSymmetricWingPod$spansBothSides$1 = 0;
                  double localDir = it.x;

                  while (hull.hasNext()) {
                     Vec3 itx = (Vec3)hull.next();
                     int $i$a$-minOf-FixedWingGunSight$centerSymmetricWingPod$spansBothSides$1x = 0;
                     double centeredDir = itx.x;
                     localDir = Math.min(localDir, centeredDir);
                  }

                  if (localDir < -0.05) {
                     hull = positions.iterator();
                     if (!hull.hasNext()) {
                        throw new NoSuchElementException();
                     }

                     it = (Vec3)hull.next();
                     $i$a$-minOf-FixedWingGunSight$centerSymmetricWingPod$spansBothSides$1 = 0;
                     localDir = it.x;

                     while (hull.hasNext()) {
                        Vec3 itx = (Vec3)hull.next();
                        int $i$a$-maxOf-FixedWingGunSight$centerSymmetricWingPod$spansBothSides$2 = 0;
                        double var35 = itx.x;
                        localDir = Math.max(localDir, var35);
                     }

                     if (localDir > 0.05) {
                        var43 = true;
                        break label130;
                     }
                  }
               }

               var43 = false;
            }

            boolean spansBothSides = var43;
            boolean pairedChannel = this.hasOppositeSideChannel(vehicle, snapshot.getSeatIndex(), snapshot.getWeaponName());
            if (!spansBothSides && !pairedChannel) {
               return snapshot;
            } else {
               Matrix4d hullx = vehicle.getVehicleTransform(partialTick);
               Matrix4d inv = new Matrix4d((Matrix4dc)hullx).invert();
               Vector3d localPos = inv.transformPosition(
                  new Vector3d(snapshot.getMuzzle().getPosition().x, snapshot.getMuzzle().getPosition().y, snapshot.getMuzzle().getPosition().z)
               );
               Vector3d localDir = inv.transformDirection(
                  new Vector3d(snapshot.getMuzzle().getDirection().x, snapshot.getMuzzle().getDirection().y, snapshot.getMuzzle().getDirection().z)
               );
               localPos.x = 0.0;
               localDir.x = 0.0;
               if (localDir.lengthSquared() <= 1.0E-12) {
                  return snapshot;
               } else {
                  localDir.normalize();
                  Vector3d worldPos4 = hullx.transformPosition(localPos);
                  Vector3d worldDir3 = hullx.transformDirection(localDir).normalize();
                  Vec3 centeredOrigin = new Vec3(worldPos4.x, worldPos4.y, worldPos4.z);
                  Vec3 centeredDir = new Vec3(worldDir3.x, worldDir3.y, worldDir3.z);
                  double centeredMuzzle = centeredOrigin.x;
                  if (!Double.isInfinite(centeredMuzzle) && !Double.isNaN(centeredMuzzle)) {
                     centeredMuzzle = centeredOrigin.y;
                     if (!Double.isInfinite(centeredMuzzle) && !Double.isNaN(centeredMuzzle)) {
                        centeredMuzzle = centeredOrigin.z;
                        if (!Double.isInfinite(centeredMuzzle) && !Double.isNaN(centeredMuzzle)) {
                           centeredMuzzle = centeredDir.x;
                           if (!Double.isInfinite(centeredMuzzle) && !Double.isNaN(centeredMuzzle)) {
                              centeredMuzzle = centeredDir.y;
                              if (!Double.isInfinite(centeredMuzzle) && !Double.isNaN(centeredMuzzle)) {
                                 centeredMuzzle = centeredDir.z;
                                 if (!Double.isInfinite(centeredMuzzle) && !Double.isNaN(centeredMuzzle)) {
                                    VehicleMuzzleFrame centeredMuzzlex = VehicleMuzzleFrame.copy$default(
                                       snapshot.getMuzzle(), null, centeredOrigin, centeredDir, centeredOrigin, centeredDir, null, 33, null
                                    );
                                    Vec3 centeredMotion = NominalProjectileMotion.initialMotion(
                                       centeredDir, snapshot.getLaunchSpeedBlocksPerTick(), snapshot.getInheritedPlatformMotion()
                                    );
                                    RocketMotorFlight var44 = snapshot.getRocketFlight();
                                    RocketMotorFlight var45;
                                    if (var44 != null) {
                                       RocketMotorFlight it = var44;
                                       int $i$a$-let-FixedWingGunSight$centerSymmetricWingPod$centeredRocket$1 = 0;
                                       var45 = new RocketMotorFlight(it.getMotor(), 0.0, 0.0, centeredDir);
                                    } else {
                                       var45 = null;
                                    }

                                    RocketMotorFlight centeredRocket = var45;
                                    return NominalShotSnapshot.copy$default(
                                       snapshot,
                                       null,
                                       0,
                                       0,
                                       null,
                                       null,
                                       null,
                                       centeredMuzzlex,
                                       0.0,
                                       null,
                                       centeredMotion,
                                       0.0,
                                       0,
                                       0,
                                       0.0,
                                       null,
                                       null,
                                       null,
                                       centeredRocket,
                                       130495,
                                       null
                                    );
                                 }
                              }
                           }
                        }
                     }
                  }

                  return snapshot;
               }
            }
         }
      }
   }

   private final boolean hasOppositeSideChannel(VehicleEntity vehicle, int seatIndex, String weaponName) {
      SeatInfo var10000 = (SeatInfo)CollectionsKt.getOrNull(vehicle.computed().seats(), seatIndex);
      if (var10000 != null) {
         List var6 = var10000.weapons();
         if (var6 != null) {
            List seat = var6;
            String var7;
            if (StringsKt.contains$default(weaponName, "_left", false, 2, null)) {
               var7 = StringsKt.replaceFirst$default(weaponName, "_left", "_right", false, 4, null);
            } else if (StringsKt.contains$default(weaponName, "_right", false, 2, null)) {
               var7 = StringsKt.replaceFirst$default(weaponName, "_right", "_left", false, 4, null);
            } else if (StringsKt.contains$default(weaponName, "Left", false, 2, null)) {
               var7 = StringsKt.replaceFirst$default(weaponName, "Left", "Right", false, 4, null);
            } else {
               if (!StringsKt.contains$default(weaponName, "Right", false, 2, null)) {
                  return false;
               }

               var7 = StringsKt.replaceFirst$default(weaponName, "Right", "Left", false, 4, null);
            }

            String opposite = var7;
            return !Intrinsics.areEqual(opposite, weaponName) && seat.contains(opposite);
         }
      }

      return false;
   }

   public final double sightRange$superbwarfare(@NotNull VehicleEntity vehicle, @NotNull Player player, @NotNull Vec3 camera, @NotNull Vec3 direction) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(camera, "camera");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Level level = vehicle.level();
      Vec3 end = camera.add(direction.scale(1000.0));
      BlockHitResult block = level.clip(new ClipContext(camera, end, Block.COLLIDER, Fluid.NONE, (Entity)player));
      double range = block.getType() == Type.MISS ? Double.POSITIVE_INFINITY : block.getLocation().subtract(camera).dot(direction);
      double limit = !Double.isInfinite(range) && !Double.isNaN(range) ? range : 1000.0;
      Vec3 reach = camera.add(direction.scale(limit));
      ClientLevel world = Minecraft.getInstance().level;
      if (world == level) {
         for (Entity entity : world.entitiesForRendering()) {
            Intrinsics.checkNotNull(entity);
            if (this.targetable(entity, vehicle, player)) {
               AABB box = entity.getBoundingBox().inflate(entity.getPickRadius() + 0.3);
               Vec3 var10000 = (Vec3)box.clip(camera, reach).orElse(null);
               if (var10000 != null) {
                  Vec3 hit = var10000;
                  double depth = hit.subtract(camera).dot(direction);
                  if (1.0 <= depth ? depth <= range : false) {
                     range = depth;
                  }
               }
            }
         }
      }

      return !Double.isInfinite(range) && !Double.isNaN(range) && range >= 1.0 ? range : 600.0;
   }

   private final boolean targetable(Entity entity, VehicleEntity vehicle, Player player) {
      if (entity != vehicle
         && entity != player
         && !entity.isRemoved()
         && !entity.isSpectator()
         && entity.getRootVehicle() != vehicle
         && (entity instanceof VehicleEntity || entity.isPickable())) {
         double var4 = entity.getBoundingBox().getSize();
         if (0.2 <= var4 ? var4 <= 64.0 : false) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   public final Vec3 laserRay(@NotNull VehicleEntity vehicle, @NotNull Vec3 origin) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(origin, "origin");
      if (point == null) {
         return null;
      } else {
         Vec3 target = point;
         if (vehicleId == vehicle.getId() && level == vehicle.level() && System.nanoTime() - frameNanos <= 500000000L) {
            Vec3 ray = target.subtract(origin);
            double length = ray.length();
            return length > 0.001 && !Double.isInfinite(length) && !Double.isNaN(length) ? ray.scale(1.0 / length) : null;
         } else {
            return null;
         }
      }
   }

   public final void reset() {
      vehicleId = -1;
      level = null;
      point = null;
      frameNanos = 0L;
   }

      public static final class Sight {
      @NotNull
      private final Vec3 point;
      private final double range;
      private final boolean gunSolved;

      public Sight(@NotNull Vec3 point, double range, boolean gunSolved) {
         Intrinsics.checkNotNullParameter(point, "point");
         super();
         this.point = point;
         this.range = range;
         this.gunSolved = gunSolved;
      }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      public final double getRange() {
         return this.range;
      }

      public final boolean getGunSolved() {
         return this.gunSolved;
      }

      @NotNull
      public final Vec3 component1() {
         return this.point;
      }

      public final double component2() {
         return this.range;
      }

      public final boolean component3() {
         return this.gunSolved;
      }

      @NotNull
      public final FixedWingGunSight.Sight copy(@NotNull Vec3 point, double range, boolean gunSolved) {
         Intrinsics.checkNotNullParameter(point, "point");
         return new FixedWingGunSight.Sight(point, range, gunSolved);
      }

      // $VF: synthetic method
      public static FixedWingGunSight.Sight copy$default(FixedWingGunSight.Sight var0, Vec3 var1, double var2, boolean var4, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.point;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.range;
         }

         if ((var5 & 4) != 0) {
            var4 = var0.gunSolved;
         }

         return var0.copy(var1, var2, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Sight(point=" + this.point + ", range=" + this.range + ", gunSolved=" + this.gunSolved + ")";
      }

      @Override
      public int hashCode() {
         int result = this.point.hashCode();
         result = result * 31 + Double.hashCode(this.range);
         return result * 31 + Boolean.hashCode(this.gunSolved);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FixedWingGunSight.Sight var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.point, var2.point)) {
            return false;
         } else {
            return Double.compare(this.range, var2.range) != 0 ? false : this.gunSolved == var2.gunSolved;
         }
      }
   }
}
