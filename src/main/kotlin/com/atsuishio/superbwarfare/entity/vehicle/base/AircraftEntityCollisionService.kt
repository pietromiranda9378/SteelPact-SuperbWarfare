package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import java.util.ArrayList
import kotlin.jvm.functions.Function1
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.Shapes

internal object AircraftEntityCollisionService {
   @JvmStatic
   public fun tryCollide(entity: Entity, requested: Vec3): Vec3? {
      val var10000: AircraftEntityCollisionService = INSTANCE
      val var10003: AABB = entity.getBoundingBox()
      return var10000.tryCollide(entity, requested, var10003, entity.onGround(), entity.getStepHeight().toDouble())
   }

   public fun tryCollide(entity: Entity, requested: Vec3, bounds: AABB, grounded: Boolean, stepHeight: Double): Vec3? {
      if (!entity.noPhysics
         && !entity.isSpectator()
         && entity !is Projectile
         && (entity !is VehicleEntity || (entity as VehicleEntity).getAircraftCollisionSnapshot(1.0F) == null)) {
         val candidates: java.util.List = entity.level()
            .getEntities(
               entity,
               bounds.expandTowards(requested).inflate(RangesKt.coerceAtLeast(stepHeight, 0.0) + 1.0E-7),
               AircraftEntityCollisionService::tryCollide$lambda$1
            )
         var parts: java.lang.Iterable = candidates
         var other: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filterIsInstance$iv) {
            if (`$i$f$forEach` is VehicleEntity) {
               other.add(`$i$f$forEach`)
            }
         }

         parts = other as java.util.List
         other = ArrayList()

         for (Object element$iv$iv$iv : $this$filterIsInstance$iv) {
            val var10000: AircraftCollisionSnapshot = (it as VehicleEntity).getAircraftCollisionSnapshot(1.0F)
            val var51: Pair = if (var10000 != null) TuplesKt.to(it as VehicleEntity, var10000) else null
            if (var51 != null) {
               other.add(var51)
            }
         }

         val aircraft: java.util.List = other as java.util.List
         if ((other as java.util.List).isEmpty()) {
            return null
         } else {
            val var30: java.lang.Iterable = aircraft
            val `destination$iv$ivx`: java.util.Collection = ArrayList()

            for (Object element$iv$ivx : $this$flatMap$iv) {
               CollectionsKt.addAll(`destination$iv$ivx`, ((`element$iv$ivx` as Pair).getSecond() as AircraftCollisionSnapshot).activeObbs$superbwarfare())
            }

            val var28: java.util.List = `destination$iv$ivx` as java.util.List
            val var31: ArrayList = ArrayList()

            for (Entity otherx : candidates) {
               val var39: java.lang.Iterable = aircraft
               var var52: Boolean
               if (aircraft is java.util.Collection && (aircraft as java.util.Collection).isEmpty()) {
                  var52 = false
               } else {
                  run label116@{
                     for (Object element$iv : $this$any$iv) {
                        if ((var46 as Pair).getFirst() === otherx) {
                           var52 = true
                           return@label116
                        }
                     }

                     var52 = false
                  }
               }

               if (!var52 && entity.canCollideWith(otherx)) {
                  var31.add(Shapes.create(otherx.getBoundingBox()))
               }
            }

            val var33: Vec3 = VehicleCollisionSolver.INSTANCE
               .collide(requested, bounds, grounded, stepHeight, AircraftEntityCollisionService::tryCollide$lambda$7)
            if (!(var33 == requested)) {
               val var53: Level = entity.level()
               if (EliteDiagnostics.isEnabled(var53)) {
                  EliteDiagnostics.record(
                     entity,
                     "aircraft_entity_collision",
                     "MOVE",
                     "aircraft_ids",
                     CollectionsKt.joinToString$default(aircraft, ",", null, null, 0, null, AircraftEntityCollisionService::tryCollide$lambda$8, 30, null),
                     "active_parts",
                     var28.size(),
                     "requested_x",
                     requested.x,
                     "requested_y",
                     requested.y,
                     "requested_z",
                     requested.z,
                     "admitted_x",
                     var33.x,
                     "admitted_y",
                     var33.y,
                     "admitted_z",
                     var33.z
                  )
               }
            }

            return var33
         }
      } else {
         return null
      }
   }

   @JvmStatic
   fun `tryCollide$lambda$0`(`$entity`: Entity, it: Entity): Boolean {
      return !it.isRemoved() && !it.isSpectator() && !`$entity`.isPassengerOfSameVehicle(it)
   }

   @JvmStatic
   fun `tryCollide$lambda$1`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `tryCollide$lambda$7$lambda$6`(`$entity`: Entity, `$native`: ArrayList, axisMovement: Vec3, axisBounds: AABB): Vec3 {
      val var10000: Vec3 = Entity.collideBoundingBox(`$entity`, axisMovement, axisBounds, `$entity`.level(), `$native`)
      return var10000
   }

   @JvmStatic
   fun `tryCollide$lambda$7`(`$parts`: java.util.List, `$entity`: Entity, `$native`: ArrayList, movement: Vec3, box: AABB): Vec3 {
      return AircraftEntityMovement.INSTANCE.resolve(movement, box, `$parts`, AircraftEntityCollisionService::tryCollide$lambda$7$lambda$6)
   }

   @JvmStatic
   fun `tryCollide$lambda$8`(it: Pair): java.lang.CharSequence {
      return java.lang.String.valueOf((it.getFirst() as VehicleEntity).getId())
   }
}
