package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSurface
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSurface.Budget
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep.Body
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep.Contact
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Query
import com.atsuishio.superbwarfare.tools.OBB
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

internal object AircraftTerrainContactQuery {
   private const val GEAR_FLOOR_TOLERANCE_BLOCKS: Double = 0.15
   private const val GEAR_EMBEDDED_LIFT_BLOCKS: Double = 0.5
   private const val GEAR_REST_TOLERANCE_BLOCKS: Double = 1.0E-4

   public fun resolve(body: Body, box: OBB, gear: Boolean, movement: Vec3, obstacle: AABB, raw: Contact, terrain: List<AABB>, budget: Budget): Query {
      if (gear && box.extents().lengthSquared() == 0.0) {
         val floorDepth: Vec3 = body.getBounds().getCenter().add(movement.scale(raw.getFraction()))
         val depth: DoubleArray = new double[]{floorDepth.x, floorDepth.y, floorDepth.z}
         val var41: DoubleArray = new double[]{obstacle.minX, obstacle.minY, obstacle.minZ}
         val var43: DoubleArray = new double[]{obstacle.maxX, obstacle.maxY, obstacle.maxZ}
         var var46: Vec3 = null
         var lifted: Double = 0.0

         for (int axis = 0; axis < 3; axis++) {
            for (boolean positive : CollectionsKt.listOf(new java.lang.Boolean[]{false, true})) {
               val plane: Double = if (var52) var43[axis] else var41[axis]
               if (!(Math.abs(depth[axis] - (if (var52) var43[axis] else var41[axis])) > 1.0E-6)) {
                  val sign: Double = if (var52) 1.0 else -1.0
                  val candidate: Vec3 = Vec3(
                     if (axis == 0) (if (var52) 1.0 else -1.0) else 0.0,
                     if (axis == 1) (if (var52) 1.0 else -1.0) else 0.0,
                     if (axis == 2) (if (var52) 1.0 else -1.0) else 0.0
                  )
                  val closing: Double = -movement.dot(candidate)
                  if (!(closing <= 1.0E-9) && AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(candidate, box)) {
                     var exposed: Boolean = true

                     for (AABB neighbor : terrain) {
                        if (neighbor != obstacle) {
                           budget.setRemaining(budget.getRemaining() + -1)
                           if (budget.getRemaining() < 0) {
                              return AircraftTerrainMotionSolver.Query(null, true, false)
                           }

                           var high: DoubleArray = new double[]{neighbor.minX, neighbor.minY, neighbor.minZ}
                           val low: DoubleArray = high
                           val crosses: DoubleArray = new double[]{neighbor.maxX, neighbor.maxY, neighbor.maxZ}
                           high = crosses
                           if (if (var52)
                              high[axis] <= plane + 1.0E-7 && crosses[axis] > plane + 1.0E-7
                              else
                              crosses[axis] >= plane - 1.0E-7 && high[axis] < plane - 1.0E-7) {
                              val `$this$all$iv`: java.lang.Iterable = (IntRange(0, 2)) as java.lang.Iterable
                              var var10000: Boolean
                              if (`$this$all$iv` is java.util.Collection && (`$this$all$iv` as java.util.Collection).isEmpty()) {
                                 var10000 = true
                              } else {
                                 val var34: java.util.Iterator = `$this$all$iv`.iterator()

                                 while (true) {
                                    if (!var34.hasNext()) {
                                       var10000 = true
                                       break
                                    }

                                    val `element$iv`: Int = (var34 as IntIterator).nextInt()
                                    if (`element$iv` != axis
                                       && (!(depth[`element$iv`] > low[`element$iv`] + 1.0E-7) || !(depth[`element$iv`] < high[`element$iv`] - 1.0E-7))) {
                                       var10000 = false
                                       break
                                    }
                                 }
                              }

                              if (var10000) {
                                 exposed = false
                                 break
                              }
                           }
                        }
                     }

                     if (exposed && closing > lifted) {
                        var46 = candidate
                        lifted = closing
                     }
                  }
               }
            }
         }

         if (var46 != null) {
            return AircraftTerrainMotionSolver.Query(FixedWingContactSweep.Contact.copy$default(raw, 0.0, var46, false, 0.0, 13, null), true, true)
         }

         if (!raw.getInitiallyOverlapping()) {
            return AircraftTerrainMotionSolver.Query(null, true, true)
         }
      }

      if (gear && box.extents().lengthSquared() == 0.0 && raw.getInitiallyOverlapping()) {
         val var39: Vec3 = body.getBounds().getCenter()
         val var40: Double = obstacle.maxY - var39.y
         var var45: Boolean = 0.0 <= obstacle.maxY - var39.y
            && obstacle.maxY - var39.y <= 0.5
            && movement.y <= 0.0
            && (obstacle.maxY - var39.y > 1.0E-7 || movement.y < -1.0E-9)
            && AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(Vec3(0.0, 1.0, 0.0), box)
         if (var45) {
            for (AABB neighborx : terrain) {
               if (neighborx != obstacle) {
                  budget.setRemaining(budget.getRemaining() + -1)
                  if (budget.getRemaining() < 0) {
                     return AircraftTerrainMotionSolver.Query(null, true, false)
                  }

                  if (var39.x >= neighborx.minX
                     && var39.x <= neighborx.maxX
                     && var39.z >= neighborx.minZ
                     && var39.z <= neighborx.maxZ
                     && neighborx.minY <= obstacle.maxY + 1.0E-7
                     && neighborx.maxY > obstacle.maxY + 1.0E-7) {
                     var45 = false
                     break
                  }
               }
            }
         }

         return AircraftTerrainMotionSolver.Query(
            if (var45) FixedWingContactSweep.Contact.copy$default(raw, 0.0, Vec3(0.0, 1.0, 0.0), false, var40, 5, null) else null, true, true
         )
      } else {
         val var38: Double = obstacle.maxY - body.getBounds().minY
         val var42: Boolean = gear
            && raw.getInitiallyOverlapping()
            && AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(Vec3(0.0, 1.0, 0.0), box)
            && (-1.0E-7 <= var38 && var38 <= 0.15 || raw.getNormal().y > 0.5 && -1.0E-7 <= var38 && var38 <= 0.5)
         val var44: FixedWingContactSurface.Result = FixedWingContactSurface.INSTANCE.resolve(body, movement, obstacle, raw, terrain, budget, gear, var42)
         val var56: Vec3 = var44.getNormal()
         if (var56 == null) {
            return AircraftTerrainMotionSolver.Query(null, gear, var44.getComplete())
         } else {
            val var49: Boolean = var42 && var56.y > 0.5
            val depth: Double = if (var42 && var56.y > 0.5) RangesKt.coerceAtLeast(var38, 0.0) else raw.getPenetrationDepth()
            return AircraftTerrainMotionSolver.Query(
               if ((!gear || AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(var56, box))
                     && (!var49 || !(var38 <= 1.0E-4) || !(movement.dot(var56) >= -1.0E-9))
                     && (depth > 1.0E-7 || movement.dot(var56) < -1.0E-9))
                  FixedWingContactSweep.Contact.copy$default(raw, 0.0, var56, false, depth, 5, null)
                  else
                  null,
               gear,
               var44.getComplete()
            )
         }
      }
   }

   public fun preferred(contact: Contact, gear: Boolean, previous: Contact?, previousGear: Boolean): Boolean {
      return previous == null
         || contact.getFraction() < previous.getFraction() - 1.0E-8
         || Math.abs(contact.getFraction() - previous.getFraction()) <= 1.0E-8 && !gear && previousGear
   }
}
