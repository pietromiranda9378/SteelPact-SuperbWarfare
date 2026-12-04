package com.atsuishio.superbwarfare.entity.vehicle.base

import java.util.ArrayList
import java.util.WeakHashMap
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB

internal object AircraftCollisionIndex {
   private final val levels: WeakHashMap<Level, PhysicalBoundsIndex<VehicleEntity>> = WeakHashMap()

   @Synchronized
   public fun update(vehicle: VehicleEntity, bounds: AABB) {
      if (vehicle.isAddedToWorld() && !vehicle.isRemoved()) {
         val `$this$getOrPut$iv`: java.util.Map = levels
         val `key$iv`: Any = vehicle.level()
         val `value$iv`: Any = `$this$getOrPut$iv`.get(`key$iv`)
         val var10000: Any
         if (`value$iv` == null) {
            val var8: Any = PhysicalBoundsIndex()
            `$this$getOrPut$iv`.put(`key$iv`, var8)
            var10000 = var8
         } else {
            var10000 = `value$iv`
         }

         (var10000 as PhysicalBoundsIndex).update(vehicle, bounds)
      }
   }

   @Synchronized
   public fun remove(vehicle: VehicleEntity) {
      val var10000: PhysicalBoundsIndex = levels.get(vehicle.level())
      if (var10000 != null) {
         var10000.remove(vehicle)
      }
   }

   @Synchronized
   @JvmStatic
   public fun query(level: Level, bounds: AABB): List<VehicleEntity> {
      val var10000: PhysicalBoundsIndex = levels.get(level)
      if (var10000 != null) {
         val var12: java.util.List = var10000.query(bounds)
         if (var12 != null) {
            val var13: java.util.List
            if (var12.isEmpty()) {
               var13 = var12
            } else {
               val `$this$filter$iv`: java.lang.Iterable = var12
               val `destination$iv$iv`: java.util.Collection = ArrayList()

               for (Object element$iv$iv : $this$filter$iv) {
                  if (!(`element$iv$iv` as VehicleEntity).isRemoved()
                     && (`element$iv$iv` as VehicleEntity).isAddedToWorld()
                     && (`element$iv$iv` as VehicleEntity).level() === level) {
                     `destination$iv$iv`.add(`element$iv$iv`)
                  }
               }

               var13 = `destination$iv$iv` as java.util.List
            }

            return var13
         }
      }

      return CollectionsKt.emptyList()
   }
}
