package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelTouchdown
import java.util.ArrayList
import net.minecraft.world.phys.Vec3

internal class AircraftWheelContactEvents {
   private final val gates: Map<AircraftWheelContactGroup, AircraftGearImpactGate>
   private final var sequence: Long

   public fun sample(tick: Long, complete: Boolean, contacts: Map<AircraftWheelContactGroup, List<Vec3>>, speeds: Map<AircraftWheelContactGroup, Double>): List<
         AircraftWheelTouchdown
      > {
      val `$this$mapNotNull$iv`: java.lang.Iterable = AircraftWheelContactGroup.getEntries() as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         val group: AircraftWheelContactGroup = `element$iv$iv$iv` as AircraftWheelContactGroup
         var var10000: java.util.List = contacts.get(`element$iv$iv$iv` as AircraftWheelContactGroup) as java.util.List
         if (var10000 == null) {
            var10000 = CollectionsKt.emptyList()
         }

         val var24: AircraftGearImpactGate = MapsKt.getValue(this.gates, group) as AircraftGearImpactGate
         val var10003: Boolean = !var10000.isEmpty()
         val var10004: java.lang.Double = speeds.get(group) as java.lang.Double
         val speed: Double = var24.sample(tick, complete, var10003, var10004 ?: 0.0)
         val var25: AircraftWheelTouchdown
         if (speed <= 0.0) {
            var25 = null
         } else {
            this.sequence++
            var25 = AircraftWheelTouchdown(this.sequence, tick, group, var10000, speed)
         }

         if (var25 != null) {
            `destination$iv$iv`.add(var25)
         }
      }

      return `destination$iv$iv` as MutableList<AircraftWheelTouchdown>
   }
}
