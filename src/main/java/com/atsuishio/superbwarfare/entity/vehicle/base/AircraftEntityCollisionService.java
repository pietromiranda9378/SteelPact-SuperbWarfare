package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftEntityCollisionService {
   @NotNull
   public static final AircraftEntityCollisionService INSTANCE = new AircraftEntityCollisionService();

   private AircraftEntityCollisionService() {
   }

   @JvmStatic
   @Nullable
   public static final Vec3 tryCollide(@NotNull Entity entity, @NotNull Vec3 requested) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(requested, "requested");
      AircraftEntityCollisionService var10000 = INSTANCE;
      AABB var10003 = entity.getBoundingBox();
      Intrinsics.checkNotNullExpressionValue(var10003, "getBoundingBox(...)");
      return var10000.tryCollide(entity, requested, var10003, entity.onGround(), entity.getStepHeight());
   }

   @Nullable
   public final Vec3 tryCollide(@NotNull Entity entity, @NotNull Vec3 requested, @NotNull AABB bounds, boolean grounded, double stepHeight) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(requested, "requested");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      if (!entity.noPhysics
         && !entity.isSpectator()
         && !(entity instanceof Projectile)
         && (!(entity instanceof VehicleEntity) || ((VehicleEntity)entity).getAircraftCollisionSnapshot(1.0F) == null)) {
         AABB broad = bounds.expandTowards(requested).inflate(RangesKt.coerceAtLeast(stepHeight, 0.0) + 1.0E-7);
         List candidates = entity.level().getEntities(entity, broad, _a0 -> AircraftEntityCollisionService.tryCollide$lambda$0(entity, (Entity)_a0));
         Intrinsics.checkNotNull(candidates);
         Iterable $this$filterIsInstance$iv = candidates;
         int $i$f$filterIsInstance = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterIsInstanceTo = 0;

         for (Object element$iv$iv : $this$filterIsInstance$iv) {
            if (element$iv$iv instanceof VehicleEntity) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         $this$filterIsInstance$iv = (Iterable & List)destination$iv$iv;
         $i$f$filterIsInstance = 0;
         destination$iv$iv = new ArrayList();
         $i$f$filterIsInstanceTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : $this$filterIsInstance$iv) {
            int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            VehicleEntity vehicle = (VehicleEntity)element$iv$iv$iv;
            int $i$a$_mapNotNull_AircraftEntityCollisionService$tryCollide$aircraft$1 = 0;
            AircraftCollisionSnapshot var10000 = vehicle.getAircraftCollisionSnapshot(1.0F);
            Pair var51;
            if (var10000 != null) {
               AircraftCollisionSnapshot it = var10000;
               int $i$a$_let_AircraftEntityCollisionService$tryCollide$aircraft$1$1 = 0;
               var51 = TuplesKt.to(vehicle, it);
            } else {
               var51 = null;
            }

            if (var51 != null) {
               Object it$iv$iv = var51;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         List aircraft = (List)destination$iv$iv;
         if (aircraft.isEmpty()) {
            return null;
         } else {
            Iterable $this$flatMap$iv = aircraft;
            int $i$f$flatMap = 0;
            var destination$iv$ivx = new ArrayList();
            int $i$f$flatMapTo = 0;

            for (Object element$iv$ivx : $this$flatMap$iv) {
               Pair it = (Pair)element$iv$ivx;
               int $i$a$_flatMap_AircraftEntityCollisionService$tryCollide$parts$1 = 0;
               Iterable list$iv$iv = ((AircraftCollisionSnapshot)it.getSecond()).activeObbs$superbwarfare();
               CollectionsKt.addAll(destination$iv$ivx, list$iv$iv);
            }

            List parts = (List)destination$iv$ivx;
            ArrayList nativeVal = new ArrayList();

            for (Entity other : (java.util.List<Entity>)(candidates)) {
               var $this$any$iv = aircraft;
               $i$f$flatMapTo = 0;
               boolean var52;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var52 = false;
               } else {
                  label116: {
                     for (Object element$iv : $this$any$iv) {
                        Pair it = (Pair)element$iv;
                        int $i$a$_any_AircraftEntityCollisionService$tryCollide$1 = 0;
                        if (it.getFirst() == other) {
                           var52 = true;
                           break label116;
                        }
                     }

                     var52 = false;
                  }
               }

               if (!var52 && entity.canCollideWith(other)) {
                  nativeVal.add(Shapes.create(other.getBoundingBox()));
               }
            }

            Vec3 result = VehicleCollisionSolver.INSTANCE.collide(requested, bounds, grounded, stepHeight, (_a0, _a1) -> AircraftEntityCollisionService.tryCollide$lambda$7(parts, entity, nativeVal, _a0, _a1));
            if (!Intrinsics.areEqual(result, requested)) {
               Level var53 = entity.level();
               Intrinsics.checkNotNullExpressionValue(var53, "level(...)");
               if (EliteDiagnostics.isEnabled(var53)) {
                  Object[] var36 = new Object[]{
                     "aircraft_ids",
                     CollectionsKt.joinToString(aircraft, ",", "", "", -1, "...", AircraftEntityCollisionService::tryCollide$lambda$8),
                     "active_parts",
                     parts.size(),
                     "requested_x",
                     requested.x,
                     "requested_y",
                     requested.y,
                     "requested_z",
                     requested.z,
                     "admitted_x",
                     result.x,
                     "admitted_y",
                     result.y,
                     "admitted_z",
                     result.z
                  };
                  EliteDiagnostics.record(entity, "aircraft_entity_collision", "MOVE", var36);
               }
            }

            return result;
         }
      } else {
         return null;
      }
   }

   private static final boolean tryCollide$lambda$0(Entity $entity, Entity it) {
      Intrinsics.checkNotNullParameter($entity, "$entity");
      return !it.isRemoved() && !it.isSpectator() && !$entity.isPassengerOfSameVehicle(it);
   }

   private static final boolean tryCollide$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final Vec3 tryCollide$lambda$7$lambda$6(Entity $entity, ArrayList $nativeVal, Vec3 axisMovement, AABB axisBounds) {
      Intrinsics.checkNotNullParameter($entity, "$entity");
      Intrinsics.checkNotNullParameter($nativeVal, "$nativeVal");
      Intrinsics.checkNotNullParameter(axisMovement, "axisMovement");
      Intrinsics.checkNotNullParameter(axisBounds, "axisBounds");
      Vec3 var10000 = Entity.collideBoundingBox($entity, axisMovement, axisBounds, $entity.level(), $nativeVal);
      Intrinsics.checkNotNullExpressionValue(var10000, "collideBoundingBox(...)");
      return var10000;
   }

   private static final Vec3 tryCollide$lambda$7(List $parts, Entity $entity, ArrayList $nativeVal, Vec3 movement, AABB box) {
      Intrinsics.checkNotNullParameter($parts, "$parts");
      Intrinsics.checkNotNullParameter($entity, "$entity");
      Intrinsics.checkNotNullParameter($nativeVal, "$nativeVal");
      Intrinsics.checkNotNullParameter(movement, "movement");
      Intrinsics.checkNotNullParameter(box, "box");
      return AircraftEntityMovement.INSTANCE.resolve(movement, box, $parts, (_a0, _a1) -> AircraftEntityCollisionService.tryCollide$lambda$7$lambda$6($entity, $nativeVal, _a0, _a1));
   }

   private static final CharSequence tryCollide$lambda$8(Pair it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return String.valueOf(((VehicleEntity)it.getFirst()).getId());
   }
}
