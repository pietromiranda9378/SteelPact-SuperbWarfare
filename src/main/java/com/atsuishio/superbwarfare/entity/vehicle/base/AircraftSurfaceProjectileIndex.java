package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public final class AircraftSurfaceProjectileIndex {
   @NotNull
   public static final AircraftSurfaceProjectileIndex INSTANCE = new AircraftSurfaceProjectileIndex();
   @NotNull
   private static final WeakHashMap<Level, PhysicalBoundsIndex<VehicleEntity>> levels = new WeakHashMap<>();

   private AircraftSurfaceProjectileIndex() {
   }

   public final synchronized void update(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && vehicle.isAddedToWorld() && !vehicle.isRemoved()) {
         AABB bounds = AircraftSurfaceModules.discoveryBounds(vehicle);
         if (bounds == null) {
            this.remove(vehicle);
         } else {
            Map $this$getOrPut$iv = levels;
            Object key$iv = vehicle.level();
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(key$iv);
            Object var10000;
            if (value$iv == null) {
               int $i$a$_getOrPut_AircraftSurfaceProjectileIndex$update$1 = 0;
               Object answer$iv = new PhysicalBoundsIndex();
               $this$getOrPut$iv.put(key$iv, answer$iv);
               var10000 = answer$iv;
            } else {
               var10000 = value$iv;
            }

            ((PhysicalBoundsIndex)var10000).update(vehicle, bounds);
         }
      }
   }

   public final synchronized void remove(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      PhysicalBoundsIndex var10000 = levels.get(vehicle.level());
      if (var10000 != null) {
         var10000.remove(vehicle);
      }
   }

   @JvmStatic
   @NotNull
   public static final synchronized List<VehicleEntity> query(@NotNull Level level, @NotNull AABB bounds) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      if (level.isClientSide) {
         return CollectionsKt.emptyList();
      } else {
         PhysicalBoundsIndex var10000 = levels.get(level);
         if (var10000 != null) {
            List var12 = var10000.query(bounds);
            if (var12 != null) {
               List hits = var12;
               List var13;
               if (hits.isEmpty()) {
                  var13 = hits;
               } else {
                  Iterable $this$filter$iv = hits;
                  int $i$f$filter = 0;
                  var destination$iv$iv = new ArrayList();
                  int $i$f$filterTo = 0;

                  for (Object element$iv$iv : $this$filter$iv) {
                     VehicleEntity it = (VehicleEntity)element$iv$iv;
                     int $i$a$_filter_AircraftSurfaceProjectileIndex$query$1 = 0;
                     if (!it.isRemoved() && it.isAddedToWorld() && it.level() == level) {
                        destination$iv$iv.add(element$iv$iv);
                     }
                  }

                  var13 = (List)destination$iv$iv;
               }

               return var13;
            }
         }

         return CollectionsKt.emptyList();
      }
   }
}
