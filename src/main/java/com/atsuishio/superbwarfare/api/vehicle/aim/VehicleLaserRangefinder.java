package com.atsuishio.superbwarfare.api.vehicle.aim;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionTarget;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor;
import com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile;
import com.atsuishio.superbwarfare.data.projectile.ProjectileCombatData;
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemKind;
import com.atsuishio.superbwarfare.data.vehicle.WeaponSystemMetadata;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.world.phys.ProjectileHitSelection;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleLaserRangefinder {
   @NotNull
   public static final VehicleLaserRangefinder INSTANCE = new VehicleLaserRangefinder();

   private VehicleLaserRangefinder() {
   }

   public final boolean enabled(@NotNull VehicleEntity vehicle, int seat, int weapon) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (vehicle.resolveVehicleFlightStrategy() == null
         && vehicle.getVehicleType() != VehicleType.AIRPLANE
         && vehicle.getVehicleType() != VehicleType.HELICOPTER) {
         String var10000 = vehicle.getGunName(seat, weapon);
         if (var10000 == null) {
            return false;
         } else {
            String name = var10000;
            GunData var11 = vehicle.getGunData(name);
            if (var11 == null) {
               return false;
            } else {
               ProjectileCombatData var13 = null;
               Object var15 = null;
               NominalBallisticsDescriptor nominal;
               label53: {
                  GunData gun = var11;
                  nominal = gun.getDefault().getNominalBallistics();
                  if (nominal != null) {
                     var10000 = nominal.getProjectileProfile();
                     if (var10000 != null) {
                        String it = var10000;
                        int $i$a$_let_VehicleLaserRangefinder$enabled$combat$1 = 0;
                        DefaultProjectileProfile var14 = CustomData.PROJECTILE_PROFILE.get(it);
                        var13 = var14 != null ? var14.getCombat() : null;
                        break label53;
                     }
                  }

                  var13 = null;
               }

               String var16;
               String var17;
               label47: {
                  ProjectileCombatData combat = var13;
                  var15 = WeaponSystemMetadata.Companion;
                  ResourceLocation var10001 = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
                  var16 = var10001 != null ? var10001.toString() : null;
                  if (combat != null) {
                     ResourceLocation var10003 = combat.getWeaponId();
                     if (var10003 != null) {
                        var17 = var10003.toString();
                        break label47;
                     }
                  }

                  var17 = null;
               }

               WeaponSystemKind kind = WeaponSystemMetadata.Companion.resolve(var16, name, var17, VehicleLaserRangefinder::enabled$lambda$1);
               return vehicle.computed().getHasFCS() || this.isCannon$superbwarfare(kind, nominal != null ? nominal.getProjectileType() : null);
            }
         }
      } else {
         return false;
      }
   }

   public final boolean isCannon$superbwarfare(@Nullable WeaponSystemKind kind, @Nullable String projectileType) {
      return kind != null
         ? kind == WeaponSystemKind.TANK_CANNON || kind == WeaponSystemKind.AUTOCANNON
         : Intrinsics.areEqual(projectileType, "superbwarfare:cannon_shell")
            || Intrinsics.areEqual(projectileType, "superbwarfare:small_cannon_shell")
            || Intrinsics.areEqual(projectileType, "superbwarfare:gun_grenade");
   }

   public final boolean isLaserTransparent$superbwarfare(@NotNull BlockState state) {
      Intrinsics.checkNotNullParameter(state, "state");
      if (state.isAir()) {
         return true;
      } else {
         Block block = state.getBlock();
         if (!(block instanceof LeavesBlock) && !(block instanceof WebBlock) && !(block instanceof VineBlock)) {
            if (block instanceof SnowLayerBlock && ((Number)state.getValue((Property)SnowLayerBlock.LAYERS)).intValue() <= 1) {
               return true;
            } else {
               return state.is(BlockTags.LEAVES) ? true : Intrinsics.areEqual(BuiltInRegistries.BLOCK.getKey(block).getPath(), "barbed_wire");
            }
         } else {
            return true;
         }
      }
   }

   @Nullable
   public final Vec3 clipLaserBlock$superbwarfare(
      @NotNull ClipContext context, @NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull Vec3 start, @NotNull Vec3 end
   ) {
      Intrinsics.checkNotNullParameter(context, "context");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Vec3 var10000;
      if (this.isLaserTransparent$superbwarfare(state)) {
         var10000 = null;
      } else {
         BlockHitResult var7 = context.getBlockShape(state, level, pos).clip(start, end, pos);
         var10000 = var7 != null ? var7.getLocation() : null;
      }

      return var10000;
   }

   @Nullable
   public final Double measure(@NotNull ServerLevel level, @Nullable Entity source, @NotNull Vec3 start, @NotNull Vec3 direction, double range) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Vec3 end = start.add(direction.normalize().scale(range));
      ClipContext context = new ClipContext(start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, source);
      Intrinsics.checkNotNull(end);
      VehicleLaserRangefinder.TerrainLimit terrain = this.traceTerrain$superbwarfare(start, end, _a0 -> VehicleLaserRangefinder.measure$lambda$2(level, context, start, end, _a0));
      Pair var10000 = this.nearestSurfaceHit(level, source, start, end, terrain.getPoint(), terrain.getLimitSquared());
      if (var10000 != null) {
         Vec3 var12 = (Vec3)var10000.getFirst();
         if (var12 != null) {
            Vec3 p0 = var12;
            int $i$a$_let_VehicleLaserRangefinder$measure$1 = 0;
            return start.distanceTo(p0);
         }
      }

      return null;
   }

   @Nullable
   public final VehicleLaserRangefinder.LaserReturn measureReturn(
      @NotNull ServerLevel level, @Nullable Entity source, @NotNull Vec3 start, @NotNull Vec3 direction, double range
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Vec3 end = start.add(direction.normalize().scale(range));
      ClipContext context = new ClipContext(start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, source);
      Intrinsics.checkNotNull(end);
      VehicleLaserRangefinder.TerrainLimit terrain = this.traceTerrain$superbwarfare(start, end, _a0 -> VehicleLaserRangefinder.measureReturn$lambda$3(level, context, start, end, _a0));
      Pair var10000 = this.nearestSurfaceHit(level, source, start, end, terrain.getPoint(), terrain.getLimitSquared());
      if (var10000 == null) {
         return null;
      } else {
         Pair hit = var10000;
         return new VehicleLaserRangefinder.LaserReturn(start.distanceTo((Vec3)hit.getFirst()), (VehicleEntity)hit.getSecond());
      }
   }

   @NotNull
   public final CompletableFuture<Double> measureAsync(
      @NotNull ServerLevel level, @Nullable Entity source, @NotNull Vec3 start, @NotNull Vec3 direction, double range, boolean includeVehicles
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(direction, "direction");
      CompletableFuture var10000 = this.measureReturnAsync(level, source, start, direction, range, includeVehicles)
         .thenApply(_a0 -> VehicleLaserRangefinder.measureAsync$lambda$4((VehicleLaserRangefinder.LaserReturn)_a0));
      Intrinsics.checkNotNullExpressionValue(var10000, "thenApply(...)");
      return var10000;
   }

   // $VF: synthetic method
   public static CompletableFuture measureAsync$default(
      VehicleLaserRangefinder var0, ServerLevel var1, Entity var2, Vec3 var3, Vec3 var4, double var5, boolean var7, int var8, Object var9
   ) {
      if ((var8 & 32) != 0) {
         var7 = true;
      }

      return var0.measureAsync(var1, var2, var3, var4, var5, var7);
   }

   @NotNull
   public final CompletableFuture<VehicleLaserRangefinder.LaserReturn> measureReturnAsync(
      @NotNull ServerLevel level, @Nullable Entity source, @NotNull Vec3 start, @NotNull Vec3 direction, double range, boolean includeVehicles
   ) {
      Double var25 = 0.0;
      Object var23 = null;
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Vec3 fullEnd = start.add(direction.normalize().scale(range));
      Pair var10000;
      if (includeVehicles) {
         Intrinsics.checkNotNull(fullEnd);
         var10000 = nearestEntityHit$default(this, level, source, start, fullEnd, range * range, null, 32, null);
      } else {
         var10000 = null;
      }

      Pair entityHit;
      label40: {
         entityHit = var10000;
         if (entityHit != null) {
            var23 = (Vec3)entityHit.getFirst();
            if (var23 != null) {
               break label40;
            }
         }

         var23 = fullEnd;
      }

      Vec3 end;
      LinkedHashMap missing;
      VehicleLaserRangefinder.TerrainLimit terrain;
      label35: {
         end = ((Vec3)var23);
         ClipContext context = new ClipContext(start, end, net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, source);
         missing = new LinkedHashMap();
         Intrinsics.checkNotNull(end);
         terrain = this.traceTerrain$superbwarfare(start, end, _a0 -> VehicleLaserRangefinder.measureReturnAsync$lambda$7(level, missing, context, start, end, _a0));
         if (entityHit != null) {
            Vec3 var24 = (Vec3)entityHit.getFirst();
            if (var24 != null) {
               Vec3 p0 = var24;
               int $i$a$_let_VehicleLaserRangefinder$measureReturnAsync$entityDistance$1 = 0;
               var25 = start.distanceTo(p0);
               break label35;
            }
         }

         var25 = null;
      }

      Double entityDistance = var25;
      Vec3 var26 = terrain.getPoint();
      if (var26 == null) {
         var26 = entityHit != null ? (Vec3)entityHit.getFirst() : null;
      }

      Vec3 known = var26;
      if (missing.isEmpty()) {
         var10000 = entityHit;
         VehicleLaserRangefinder.TerrainLimit var10001 = terrain;
         Double var10002 = entityDistance;
         Double var10003;
         if (known != null) {
            int $i$a$_let_VehicleLaserRangefinder$measureReturnAsync$1 = 0;
            Double var22 = start.distanceTo(known);
            var10000 = entityHit;
            var10001 = terrain;
            var10002 = entityDistance;
            var10003 = var22;
         } else {
            var10003 = null;
         }

         CompletableFuture var29 = CompletableFuture.completedFuture(measureReturnAsync$resolve(var10000, var10001, var10002, var10003));
         Intrinsics.checkNotNullExpressionValue(var29, "completedFuture(...)");
         return var29;
      } else {
         CompletableFuture var27 = VehicleLaserSavedTerrain.INSTANCE
            .trace(level, start, end, missing, known)
            .thenApply(_dist -> VehicleLaserRangefinder.measureReturnAsync$resolve(entityHit, terrain, entityDistance, (Double)_dist));
         Intrinsics.checkNotNullExpressionValue(var27, "thenApply(...)");
         return var27;
      }
   }

   // $VF: synthetic method
   public static CompletableFuture measureReturnAsync$default(
      VehicleLaserRangefinder var0, ServerLevel var1, Entity var2, Vec3 var3, Vec3 var4, double var5, boolean var7, int var8, Object var9
   ) {
      if ((var8 & 32) != 0) {
         var7 = true;
      }

      return var0.measureReturnAsync(var1, var2, var3, var4, var5, var7);
   }

   private final Pair<Vec3, VehicleEntity> nearestSurfaceHit(ServerLevel level, Entity source, Vec3 start, Vec3 end, Vec3 known, double maximumSquared) {
      Pair var10000 = this.nearestEntityHit(level, source, start, end, maximumSquared, known);
      if (var10000 == null) {
         if (known != null) {
            int $i$a$_let_VehicleLaserRangefinder$nearestSurfaceHit$1 = 0;
            var10000 = TuplesKt.to(known, null);
         } else {
            var10000 = null;
         }
      }

      return var10000;
   }

   private final Pair<Vec3, VehicleEntity> nearestEntityHit(ServerLevel level, Entity source, Vec3 start, Vec3 end, double maximumSquared, Vec3 known) {
      AABB var21 = null;
      Pair closest = null;
      double var10000;
      if (known != null) {
         int $i$a$_let_VehicleLaserRangefinder$nearestEntityHit$distanceSquared$1 = 0;
         var10000 = Math.min(maximumSquared, start.distanceToSqr(known));
      } else {
         var10000 = maximumSquared;
      }

      double distanceSquared;
      AABB ray;
      Entity sourceRoot;
      label67: {
         distanceSquared = var10000;
         ray = new AABB(start, end);
         sourceRoot = source != null ? source.getRootVehicle() : null;
         if (sourceRoot != null) {
            AABB var20 = sourceRoot.getBoundingBox();
            if (var20 != null) {
               var21 = var20.inflate(1.5);
               break label67;
            }
         }

         var21 = null;
      }

      AABB hullClearance = var21;

      for (Entity target : level.getAllEntities()) {
         if (target != source
            && !target.isRemoved()
            && target.isAlive()
            && !target.isSpectator()
            && (sourceRoot == null || target.getRootVehicle() != sourceRoot)) {
            if (target instanceof VehicleEntity) {
               if (((VehicleEntity)target).getBoundingBox().inflate(64.0).intersects(ray)) {
                  Vec3 hit = this.vehicleRayHit$superbwarfare((VehicleEntity)target, start, end);
                  if (this.isNearer$superbwarfare(start, hit, distanceSquared)) {
                     Intrinsics.checkNotNull(hit);
                     closest = TuplesKt.to(hit, target);
                     distanceSquared = start.distanceToSqr(hit);
                  }
               }
            } else if (target instanceof LivingEntity
               && !((LivingEntity)target).isInvisible()
               && (hullClearance == null || !((LivingEntity)target).getBoundingBox().intersects(hullClearance))
               && ((LivingEntity)target).getBoundingBox().intersects(ray)) {
               Vec3 hit = (Vec3)((LivingEntity)target).getBoundingBox().clip(start, end).orElse(null);
               if (this.isNearer$superbwarfare(start, hit, distanceSquared)) {
                  Intrinsics.checkNotNull(hit);
                  closest = TuplesKt.to(hit, null);
                  distanceSquared = start.distanceToSqr(hit);
               }
            }
         }
      }

      return closest;
   }

   // $VF: synthetic method
   static Pair nearestEntityHit$default(
      VehicleLaserRangefinder var0, ServerLevel var1, Entity var2, Vec3 var3, Vec3 var4, double var5, Vec3 var7, int var8, Object var9
   ) {
      if ((var8 & 32) != 0) {
         var7 = null;
      }

      return var0.nearestEntityHit(var1, var2, var3, var4, var5, var7);
   }

   @Nullable
   public final Vec3 vehicleRayHit$superbwarfare(@NotNull VehicleEntity target, @NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Vec3 var4;
      if (target instanceof ProjectileCollisionTarget && target.usesDetailedProjectileCollision()) {
         ProjectileCollisionTarget.Hit var5 = target.clipProjectile(start, end);
         var4 = var5 != null ? var5.point() : null;
      } else if (!target.enableAABB()) {
         ProjectileCollisionTarget.Hit var10000 = ProjectileHitSelection.nearestObb(target.getOBBs(), start, end, 0.0);
         var4 = var10000 != null ? var10000.point() : null;
      } else {
         var4 = (Vec3)target.getBoundingBox().clip(start, end).orElse(null);
      }

      return var4;
   }

   @NotNull
   public final VehicleLaserRangefinder.TerrainLimit traceTerrain$superbwarfare(
      @NotNull Vec3 start, @NotNull Vec3 end, @NotNull Function1<? super BlockPos, VehicleLaserRangefinder.TerrainProbe> probe
   ) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Intrinsics.checkNotNullParameter(probe, "probe");
      Object var10000 = BlockGetter.traverseBlocks(
         start, end, probe, (_a0, _a1) -> VehicleLaserRangefinder.traceTerrain$lambda$15(start, end, _a0, _a1), _a0 -> VehicleLaserRangefinder.traceTerrain$lambda$16(start, end, _a0)
      );
      Intrinsics.checkNotNullExpressionValue(var10000, "traverseBlocks(...)");
      return (VehicleLaserRangefinder.TerrainLimit)var10000;
   }

   public final boolean isNearer$superbwarfare(@NotNull Vec3 start, @Nullable Vec3 point, double limitSquared) {
      Intrinsics.checkNotNullParameter(start, "start");
      if (point == null) {
         return false;
      } else {
         int $i$a$_let_VehicleLaserRangefinder$isNearer$distance$1 = 0;
         double distance = start.distanceToSqr(point);
         return !Double.isInfinite(distance) && !Double.isNaN(distance) && distance >= 0.0 && distance < limitSquared;
      }
   }

   private static final WeaponSystemMetadata enabled$lambda$1(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return CustomData.WEAPON_SYSTEM_METADATA.get(it);
   }

   private static final VehicleLaserRangefinder.TerrainProbe measure$lambda$2(ServerLevel $level, ClipContext $context, Vec3 $start, Vec3 $end, BlockPos pos) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($context, "$context");
      Intrinsics.checkNotNullParameter($start, "$start");
      Intrinsics.checkNotNullParameter(pos, "pos");
      VehicleLaserRangefinder.TerrainProbe var10000;
      if (!$level.hasChunkAt(pos)) {
         var10000 = new VehicleLaserRangefinder.TerrainProbe(false, null);
      } else {
         VehicleLaserRangefinder var10003 = INSTANCE;
         BlockState var10005 = $level.getBlockState(pos);
         Intrinsics.checkNotNullExpressionValue(var10005, "getBlockState(...)");
         BlockGetter var10006 = (BlockGetter)$level;
         Intrinsics.checkNotNull($end);
         var10000 = new VehicleLaserRangefinder.TerrainProbe(true, var10003.clipLaserBlock$superbwarfare($context, var10005, var10006, pos, $start, $end));
      }

      return var10000;
   }

   private static final VehicleLaserRangefinder.TerrainProbe measureReturn$lambda$3(
      ServerLevel $level, ClipContext $context, Vec3 $start, Vec3 $end, BlockPos pos
   ) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($context, "$context");
      Intrinsics.checkNotNullParameter($start, "$start");
      Intrinsics.checkNotNullParameter(pos, "pos");
      VehicleLaserRangefinder.TerrainProbe var10000;
      if (!$level.hasChunkAt(pos)) {
         var10000 = new VehicleLaserRangefinder.TerrainProbe(false, null);
      } else {
         VehicleLaserRangefinder var10003 = INSTANCE;
         BlockState var10005 = $level.getBlockState(pos);
         Intrinsics.checkNotNullExpressionValue(var10005, "getBlockState(...)");
         BlockGetter var10006 = (BlockGetter)$level;
         Intrinsics.checkNotNull($end);
         var10000 = new VehicleLaserRangefinder.TerrainProbe(true, var10003.clipLaserBlock$superbwarfare($context, var10005, var10006, pos, $start, $end));
      }

      return var10000;
   }

   private static final Double measureAsync$lambda$4(VehicleLaserRangefinder.LaserReturn it) {
      return it != null ? it.getDistance() : null;
   }

   private static final Double measureAsync$lambda$5(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Double)$tmp0.invoke(p0);
   }

   private static final VehicleLaserRangefinder.TerrainProbe measureReturnAsync$lambda$7(
      ServerLevel $level, LinkedHashMap $missing, ClipContext $context, Vec3 $start, Vec3 $end, BlockPos pos
   ) {
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter($missing, "$missing");
      Intrinsics.checkNotNullParameter($context, "$context");
      Intrinsics.checkNotNullParameter($start, "$start");
      Intrinsics.checkNotNullParameter(pos, "pos");
      VehicleLaserRangefinder.TerrainProbe var13;
      if (!$level.hasChunkAt(pos)) {
         if (!$level.isOutsideBuildHeight(pos)) {
            Map $this$getOrPut$iv = $missing;
            Object key$iv = new ChunkPos(pos);
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(key$iv);
            List<BlockPos> _missList;
            if (value$iv == null) {
               int $i$a$_getOrPut_VehicleLaserRangefinder$measureReturnAsync$terrain$1$1 = 0;
               Object answer$iv = new ArrayList();
               $this$getOrPut$iv.put(key$iv, answer$iv);
               _missList = (List<BlockPos>)answer$iv;
            } else {
               _missList = (List<BlockPos>)value$iv;
            }

            BlockPos var10001 = pos.immutable();
            Intrinsics.checkNotNullExpressionValue(var10001, "immutable(...)");
            _missList.add(var10001);
         }

         var13 = new VehicleLaserRangefinder.TerrainProbe(true, null);
      } else {
         VehicleLaserRangefinder var10003 = INSTANCE;
         BlockState var10005 = $level.getBlockState(pos);
         Intrinsics.checkNotNullExpressionValue(var10005, "getBlockState(...)");
         BlockGetter var10006 = (BlockGetter)$level;
         Intrinsics.checkNotNull($end);
         var13 = new VehicleLaserRangefinder.TerrainProbe(true, var10003.clipLaserBlock$superbwarfare($context, var10005, var10006, pos, $start, $end));
      }

      return var13;
   }

   private static final VehicleLaserRangefinder.LaserReturn measureReturnAsync$resolve(
      Pair<? extends Vec3, ? extends VehicleEntity> entityHit, VehicleLaserRangefinder.TerrainLimit terrain, Double entityDistance, Double distance
   ) {
      VehicleLaserRangefinder.LaserReturn var15;
      if (distance != null) {
         double var10000 = 0.0;
         VehicleEntity var16;
         label29: {
            double it = distance.doubleValue();
            int $i$a$_let_VehicleLaserRangefinder$measureReturnAsync$resolve$1 = 0;
            var10000 = it;
            if (entityHit != null) {
               var16 = (VehicleEntity)entityHit.getSecond();
               if (var16 != null) {
                  VehicleEntity var7 = var16;
                  int $i$a$_takeIf_VehicleLaserRangefinder$measureReturnAsync$resolve$1$1 = 0;
                  boolean var11 = terrain.getPoint() == null && entityDistance != null && it >= entityDistance - 1.0E-6;
                  var10000 = it;
                  var16 = var11 ? var7 : null;
                  break label29;
               }
            }

            var16 = null;
         }

         VehicleEntity var12 = var16;
         double var13 = var10000;
         var15 = new VehicleLaserRangefinder.LaserReturn(var13, var12);
      } else {
         var15 = null;
      }

      return var15;
   }

   private static final VehicleLaserRangefinder.LaserReturn measureReturnAsync$lambda$12(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (VehicleLaserRangefinder.LaserReturn)$tmp0.invoke(p0);
   }

   private static final VehicleLaserRangefinder.TerrainLimit traceTerrain$lambda$15(Vec3 $start, Vec3 $end, Function1 lookup, BlockPos pos) {
      Intrinsics.checkNotNullParameter($start, "$start");
      Intrinsics.checkNotNullParameter($end, "$end");
      Intrinsics.checkNotNull(pos);
      VehicleLaserRangefinder.TerrainProbe cell = (VehicleLaserRangefinder.TerrainProbe)lookup.invoke(pos);
      VehicleLaserRangefinder.TerrainLimit var10000;
      if (!cell.getLoaded()) {
         Vec3 boundary = new AABB(pos).contains($start) ? $start : new AABB(pos).clip($start, $end).orElse($start);
         var10000 = new VehicleLaserRangefinder.TerrainLimit(null, $start.distanceToSqr(boundary));
      } else {
         var10000 = cell.getPoint() != null ? new VehicleLaserRangefinder.TerrainLimit(cell.getPoint(), $start.distanceToSqr(cell.getPoint())) : null;
      }

      return var10000;
   }

   private static final VehicleLaserRangefinder.TerrainLimit traceTerrain$lambda$16(Vec3 $start, Vec3 $end, Function1 it) {
      Intrinsics.checkNotNullParameter($start, "$start");
      Intrinsics.checkNotNullParameter($end, "$end");
      return new VehicleLaserRangefinder.TerrainLimit(null, $start.distanceToSqr($end));
   }

      public static final class LaserReturn {
      private final double distance;
      @Nullable
      private final VehicleEntity vehicle;

      public LaserReturn(double distance, @Nullable VehicleEntity vehicle) {
         this.distance = distance;
         this.vehicle = vehicle;
      }

      public final double getDistance() {
         return this.distance;
      }

      @Nullable
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      public final double component1() {
         return this.distance;
      }

      @Nullable
      public final VehicleEntity component2() {
         return this.vehicle;
      }

      @NotNull
      public final VehicleLaserRangefinder.LaserReturn copy(double distance, @Nullable VehicleEntity vehicle) {
         return new VehicleLaserRangefinder.LaserReturn(distance, vehicle);
      }

      // $VF: synthetic method
      public static VehicleLaserRangefinder.LaserReturn copy$default(
         VehicleLaserRangefinder.LaserReturn var0, double var1, VehicleEntity var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.distance;
         }

         if ((var4 & 2) != 0) {
            var3 = var0.vehicle;
         }

         return var0.copy(var1, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "LaserReturn(distance=" + this.distance + ", vehicle=" + this.vehicle + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.distance);
         return result * 31 + (this.vehicle == null ? 0 : this.vehicle.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleLaserRangefinder.LaserReturn var2)) {
            return false;
         } else {
            return Double.compare(this.distance, var2.distance) != 0 ? false : Intrinsics.areEqual(this.vehicle, var2.vehicle);
         }
      }
   }

      public static final class TerrainLimit {
      @Nullable
      private final Vec3 point;
      private final double limitSquared;

      public TerrainLimit(@Nullable Vec3 point, double limitSquared) {
         this.point = point;
         this.limitSquared = limitSquared;
      }

      @Nullable
      public final Vec3 getPoint() {
         return this.point;
      }

      public final double getLimitSquared() {
         return this.limitSquared;
      }

      @Nullable
      public final Vec3 component1() {
         return this.point;
      }

      public final double component2() {
         return this.limitSquared;
      }

      @NotNull
      public final VehicleLaserRangefinder.TerrainLimit copy(@Nullable Vec3 point, double limitSquared) {
         return new VehicleLaserRangefinder.TerrainLimit(point, limitSquared);
      }

      // $VF: synthetic method
      public static VehicleLaserRangefinder.TerrainLimit copy$default(VehicleLaserRangefinder.TerrainLimit var0, Vec3 var1, double var2, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.point;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.limitSquared;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "TerrainLimit(point=" + this.point + ", limitSquared=" + this.limitSquared + ")";
      }

      @Override
      public int hashCode() {
         int result = this.point == null ? 0 : this.point.hashCode();
         return result * 31 + Double.hashCode(this.limitSquared);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleLaserRangefinder.TerrainLimit var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.point, var2.point) ? false : Double.compare(this.limitSquared, var2.limitSquared) == 0;
         }
      }
   }

      public static final class TerrainProbe {
      private final boolean loaded;
      @Nullable
      private final Vec3 point;

      public TerrainProbe(boolean loaded, @Nullable Vec3 point) {
         this.loaded = loaded;
         this.point = point;
      }

      public final boolean getLoaded() {
         return this.loaded;
      }

      @Nullable
      public final Vec3 getPoint() {
         return this.point;
      }

      public final boolean component1() {
         return this.loaded;
      }

      @Nullable
      public final Vec3 component2() {
         return this.point;
      }

      @NotNull
      public final VehicleLaserRangefinder.TerrainProbe copy(boolean loaded, @Nullable Vec3 point) {
         return new VehicleLaserRangefinder.TerrainProbe(loaded, point);
      }

      // $VF: synthetic method
      public static VehicleLaserRangefinder.TerrainProbe copy$default(VehicleLaserRangefinder.TerrainProbe var0, boolean var1, Vec3 var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.loaded;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.point;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "TerrainProbe(loaded=" + this.loaded + ", point=" + this.point + ")";
      }

      @Override
      public int hashCode() {
         int result = Boolean.hashCode(this.loaded);
         return result * 31 + (this.point == null ? 0 : this.point.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleLaserRangefinder.TerrainProbe var2)) {
            return false;
         } else {
            return this.loaded != var2.loaded ? false : Intrinsics.areEqual(this.point, var2.point);
         }
      }
   }
}
