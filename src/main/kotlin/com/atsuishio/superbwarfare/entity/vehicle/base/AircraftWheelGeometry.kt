package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftWheelContact
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelSupportKernel.Contact
import com.atsuishio.superbwarfare.tools.OBB
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.NoSuchElementException
import java.util.Map.Entry
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Quaterniond
import org.joml.Vector3d

internal object AircraftWheelGeometry {
   public fun pointInfo(point: Vec3, orientation: Quaterniond = Quaterniond()): OBBInfo {
      val var3: OBBInfo = OBBInfo()
      var3.setSize(Vec3.ZERO)
      var3.setLandingGear(true)
      var3.getOBB().center.set(point.x, point.y, point.z)
      var3.getOBB().updateRotation(orientation)
      return var3
   }

   public fun sample(definition: AircraftTerrainContact, frame: Matrix4d): List<com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelGeometry.Wheel> {
      val orientation: Quaterniond = frame.getNormalizedRotation(Quaterniond())
      val `$this$map$iv`: java.lang.Iterable = definition.getWheelContacts()
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (Object item$iv$iv : $this$map$iv) {
         val wheel: AircraftWheelContact = `item$iv$iv` as AircraftWheelContact
         val bounds: AircraftTerrainBox = (`item$iv$iv` as AircraftWheelContact).getBounds()
         val var10000: AircraftWheelGeometry.Wheel
         if (bounds == null) {
            val var53: Vec3 = INSTANCE.transform(frame, wheel.getPosition())
            var10000 = AircraftWheelGeometry.Wheel(wheel, var53, orientation, null, null, 24, null)
         } else {
            val `$this$map$ivx`: java.lang.Iterable = (IntRange(0, 7)) as java.lang.Iterable
            val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$ivx`, 10))
            val `$i$f$reduce`: java.util.Iterator = `$this$map$ivx`.iterator()

            while ($i$f$reduce.hasNext()) {
               val `item$iv$ivx`: Int = (`$i$f$reduce` as IntIterator).nextInt()
               `destination$iv$ivx`.add(
                  Vec3(
                     if ((`item$iv$ivx` and 1) == 0) bounds.getMinimum().x else bounds.getMaximum().x,
                     if ((`item$iv$ivx` and 2) == 0) bounds.getMinimum().y else bounds.getMaximum().y,
                     if ((`item$iv$ivx` and 4) == 0) bounds.getMinimum().z else bounds.getMaximum().z
                  )
               )
            }

            val corners: java.util.List = `destination$iv$ivx` as java.util.List
            val var35: java.util.Iterator = (`destination$iv$ivx` as java.util.List).iterator()
            if (!var35.hasNext()) {
               throw NoSuchElementException()
            }

            var var25: Double = INSTANCE.transform(frame, var35.next() as Vec3).y

            while (var35.hasNext()) {
               var25 = Math.min(var25, INSTANCE.transform(frame, var35.next() as Vec3).y)
            }

            val lowest: Double = var25
            val var36: java.lang.Iterable = corners
            val `destination$iv$ivxx`: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filter$iv) {
               if (INSTANCE.transform(frame, var49 as Vec3).y <= lowest + 1.0E-8) {
                  `destination$iv$ivxx`.add(var49)
               }
            }

            val supports: java.util.List = `destination$iv$ivxx` as java.util.List
            val var44: java.util.Iterator = (`destination$iv$ivxx` as java.util.List).iterator()
            if (!var44.hasNext()) {
               throw UnsupportedOperationException("Empty collection can't be reduced.")
            }

            var var45: Any = var44.next()

            while (iterator$iv.hasNext()) {
               var45 = (var45 as Vec3).add(var44.next() as Vec3)
            }

            val var37: Vec3 = (var45 as Vec3).scale(1.0 / supports.size().toDouble())
            val var10003: AircraftWheelGeometry = INSTANCE
            val var52: Vec3 = var10003.transform(frame, var37)
            val var10006: AircraftWheelGeometry = INSTANCE
            val var10008: Vec3 = bounds.getMinimum().add(bounds.getMaximum()).scale(0.5)
            var10000 = AircraftWheelGeometry.Wheel(wheel, var52, orientation, var37, var10006.transform(frame, var10008))
         }

         `destination$iv$iv`.add(var10000)
      }

      return `destination$iv$iv` as MutableList<AircraftWheelGeometry.Wheel>
   }

   public fun envelope(wheels: List<com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelGeometry.Wheel>): OBB {
      val min: java.lang.Iterable = wheels
      val half: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(wheels, 10))

      for (Object item$iv$iv : $this$map$iv) {
         half.add(FixedWingContactSweep.Body((`item$iv$iv` as AircraftWheelGeometry.Wheel).terrainInfo().getOBB()).getBounds())
      }

      val boxes: java.util.List = half as java.util.List
      var center: java.util.Iterator = (half as java.util.List).iterator()
      if (!center.hasNext()) {
         throw NoSuchElementException()
      } else {
         var var56: Double = (center.next() as AABB).minX

         while (center.hasNext()) {
            var56 = Math.min(var56, (center.next() as AABB).minX)
         }

         center = boxes.iterator()
         if (!center.hasNext()) {
            throw NoSuchElementException()
         } else {
            var56 = (center.next() as AABB).minY

            while (center.hasNext()) {
               var56 = Math.min(var56, (center.next() as AABB).minY)
            }

            center = boxes.iterator()
            if (!center.hasNext()) {
               throw NoSuchElementException()
            } else {
               var56 = (center.next() as AABB).minZ

               while (center.hasNext()) {
                  var56 = Math.min(var56, (center.next() as AABB).minZ)
               }

               val var34: Vec3 = Vec3(var56, var56, var56)
               val var46: java.util.Iterator = boxes.iterator()
               if (!var46.hasNext()) {
                  throw NoSuchElementException()
               } else {
                  var var62: Double = (var46.next() as AABB).maxX

                  while (var46.hasNext()) {
                     var62 = Math.max(var62, (var46.next() as AABB).maxX)
                  }

                  val var47: java.util.Iterator = boxes.iterator()
                  if (!var47.hasNext()) {
                     throw NoSuchElementException()
                  } else {
                     var62 = (var47.next() as AABB).maxY

                     while (var47.hasNext()) {
                        var62 = Math.max(var62, (var47.next() as AABB).maxY)
                     }

                     val var48: java.util.Iterator = boxes.iterator()
                     if (!var48.hasNext()) {
                        throw NoSuchElementException()
                     } else {
                        var62 = (var48.next() as AABB).maxZ

                        while (var48.hasNext()) {
                           var62 = Math.max(var62, (var48.next() as AABB).maxZ)
                        }

                        val var37: Vec3 = Vec3(var62, var62, var62)
                        val var42: Vec3 = var34.add(var37).scale(0.5)
                        val var49: Vec3 = var37.subtract(var34).scale(0.5)
                        return OBB(Vector3d(var42.x, var42.y, var42.z), Vector3d(var49.x, var49.y, var49.z), Quaterniond(), OBB.Part.BODY)
                     }
                  }
               }
            }
         }
      }
   }

   public fun transform(frame: Matrix4d, point: Vec3): Vec3 {
      val value: Vector3d = frame.transformPosition(Vector3d(point.x, point.y, point.z))
      return Vec3(value.x, value.y, value.z)
   }

   public fun addRotation(
      expected: Map<String, Vec3>,
      before: List<com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelGeometry.Wheel>,
      after: List<com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelGeometry.Wheel>
   ): Map<String, Vec3> {
      val next: java.lang.Iterable = before
      var `destination$iv$iv`: java.util.Map = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(before, 10)), 16)
      )

      for (Object element$iv$iv : $this$associateBy$iv) {
         `destination$iv$iv`.put((`$i$f$associateByTo` as AircraftWheelGeometry.Wheel).getId(), `$i$f$associateByTo`)
      }

      val old: java.util.Map = `destination$iv$iv`
      val `$this$associateBy$ivx`: java.lang.Iterable = after
      val `destination$iv$ivx`: java.util.Map = LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(after, 10)), 16)
      )

      for (Object element$iv$iv : $this$associateBy$ivx) {
         `destination$iv$ivx`.put((var36 as AircraftWheelGeometry.Wheel).getId(), var36)
      }

      val var25: java.util.Map = `destination$iv$ivx`
      `destination$iv$iv` = LinkedHashMap(MapsKt.mapCapacity(expected.size()))

      val var33: java.lang.Iterable
      for (Object element$iv$iv$iv : var33) {
         val id: java.lang.String = (var39 as Entry).getKey() as java.lang.String
         `destination$iv$iv`.put(
            (var39 as Entry).getKey(),
            ((var39 as Entry).getValue() as Vec3)
               .add(
                  (MapsKt.getValue(var25, id) as AircraftWheelGeometry.Wheel)
                     .getWorld()
                     .subtract((MapsKt.getValue(old, id) as AircraftWheelGeometry.Wheel).getWorld())
               )
         )
      }

      return `destination$iv$iv`
   }

   public fun closingSpeeds(contacts: List<Contact>, previous: Map<String, Vec3>, initial: Map<String, Vec3>, expected: Map<String, Vec3>): Map<
         AircraftWheelContactGroup,
         Double
      > {
      val `$this$mapValues$iv`: java.lang.Iterable = contacts
      var `destination$iv$iv`: java.util.Map = LinkedHashMap()

      for (Object element$iv$iv : $this$groupBy$iv) {
         val `it$iv$iv`: Any = (`$i$f$associateByTo` as AircraftWheelSupportKernel.Contact).getWheel().getGroup()
         val `value$iv$iv$iv`: Any = `destination$iv$iv`.get(`it$iv$iv`)
         val var10000: Any
         if (`value$iv$iv$iv` == null) {
            val var47: Any = ArrayList()
            `destination$iv$iv`.put(`it$iv$iv`, var47)
            var10000 = var47
         } else {
            var10000 = `value$iv$iv$iv`
         }

         (var10000 as java.util.List).add(`$i$f$associateByTo`)
      }

      `destination$iv$iv` = LinkedHashMap(MapsKt.mapCapacity(`destination$iv$iv`.size()))

      val var39: java.lang.Iterable
      for (Object element$iv$iv$iv : var39) {
         val var10001: Any = (var43 as Entry).getKey()
         val var20: java.util.Iterator = ((var43 as Entry).getValue() as java.util.List).iterator()
         if (!var20.hasNext()) {
            throw NoSuchElementException()
         }

         val row: AircraftWheelSupportKernel.Contact = var20.next() as AircraftWheelSupportKernel.Contact
         var var51: Vec3 = previous.get(row.getWheel().getId()) as Vec3
         if (var51 == null) {
            var51 = MapsKt.getValue(initial, row.getWheel().getId()) as Vec3
         }

         var var27: Double = Math.max(0.0, var51.y - (MapsKt.getValue(expected, row.getWheel().getId()) as Vec3).y)

         while (var20.hasNext()) {
            val rowx: AircraftWheelSupportKernel.Contact = var20.next() as AircraftWheelSupportKernel.Contact
            var51 = previous.get(rowx.getWheel().getId()) as Vec3
            if (var51 == null) {
               var51 = MapsKt.getValue(initial, rowx.getWheel().getId()) as Vec3
            }

            var27 = Math.max(var27, Math.max(0.0, var51.y - (MapsKt.getValue(expected, rowx.getWheel().getId()) as Vec3).y))
         }

         `destination$iv$iv`.put(var10001, var27)
      }

      return `destination$iv$iv`
   }

   public fun pitchAround(frame: Matrix4d, localAnchor: Vec3, rollDegrees: Double, deltaDegrees: Double): Matrix4d {
      val var10000: Matrix4d = Matrix4d(frame as Matrix4dc)
         .translate(localAnchor.x, localAnchor.y, localAnchor.z)
         .rotateZ(Math.toRadians(-rollDegrees))
         .rotateX(Math.toRadians(deltaDegrees))
         .rotateZ(Math.toRadians(rollDegrees))
         .translate(-localAnchor.x, -localAnchor.y, -localAnchor.z)
      return var10000
   }

   public fun originCorrection(frame: Matrix4d, pitchedFrame: Matrix4d, nativePivot: Double, rollDegrees: Double, deltaDegrees: Double): Vec3 {
      val natural: Matrix4d = this.pitchAround(frame, Vec3(0.0, nativePivot, 0.0), rollDegrees, deltaDegrees)
      val var10002: Vec3 = Vec3.ZERO
      var var10000: Vec3 = this.transform(pitchedFrame, var10002)
      val var10003: Vec3 = Vec3.ZERO
      var10000 = var10000.subtract(this.transform(natural, var10003))
      return var10000
   }

   public fun settleDelta(frame: Matrix4d, anchor: Vec3, secondary: Vec3, floorY: Double, rollDegrees: Double, weight: Double): Double {
      val current: Vec3 = this.transform(frame, secondary)
      val gap: Double = current.y - floorY
      if (!(current.y - floorY <= 1.0E-5) && !(weight <= 0.0)) {
         val derivative: Double = (this.transform(this.pitchAround(frame, anchor, rollDegrees, 0.01), secondary).y - current.y) / 0.01
         return if (Math.abs(derivative) < 1.0E-6) 0.0 else RangesKt.coerceIn(-gap / derivative * 0.15, -0.4, 0.4) * RangesKt.coerceIn(weight, 0.0, 1.0)
      } else {
         return 0.0
      }
   }

   public data class Wheel(definition: AircraftWheelContact,
      world: Vec3,
      orientation: Quaterniond,
      localSupport: Vec3 = definition.getPosition(),
      center: Vec3 = world
   ) {
      public final val definition: AircraftWheelContact
      public final val world: Vec3
      public final val orientation: Quaterniond
      public final val localSupport: Vec3
      public final val center: Vec3

      public final val id: String
         public final get() {
            return this.definition.getId()
         }


      public final val group: AircraftWheelContactGroup
         public final get() {
            return this.definition.getGroup()
         }


      init {
         this.definition = definition
         this.world = world
         this.orientation = orientation
         this.localSupport = localSupport
         this.center = center
      }

      public fun terrainInfo(): OBBInfo {
         val var1: OBBInfo = AircraftWheelGeometry.INSTANCE.pointInfo(this.center, this.orientation)
         val var10000: AircraftTerrainBox = this.definition.getBounds()
         if (var10000 != null) {
            var1.setSize(var10000.getMaximum().subtract(var10000.getMinimum()).scale(0.5))
            var1.getOBB().extents().set(var1.getSize().x, var1.getSize().y, var1.getSize().z)
         }

         return var1
      }

      public operator fun component1(): AircraftWheelContact {
         return this.definition
      }

      public operator fun component2(): Vec3 {
         return this.world
      }

      public operator fun component3(): Quaterniond {
         return this.orientation
      }

      public operator fun component4(): Vec3 {
         return this.localSupport
      }

      public operator fun component5(): Vec3 {
         return this.center
      }

      public fun copy(
         definition: AircraftWheelContact = this.definition,
         world: Vec3 = this.world,
         orientation: Quaterniond = this.orientation,
         localSupport: Vec3 = this.localSupport,
         center: Vec3 = this.center
      ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftWheelGeometry.Wheel {
         return AircraftWheelGeometry.Wheel(definition, world, orientation, localSupport, center)
      }

      public override fun toString(): String {
         return "Wheel(definition=${this.definition}, world=${this.world}, orientation=${this.orientation}, localSupport=${this.localSupport}, center=${this.center})"
      }

      public override fun hashCode(): Int {
         return (((this.definition.hashCode() * 31 + this.world.hashCode()) * 31 + this.orientation.hashCode()) * 31 + this.localSupport.hashCode()) * 31
            + this.center.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftWheelGeometry.Wheel) {
            return false
         } else {
            val var2: AircraftWheelGeometry.Wheel = other as AircraftWheelGeometry.Wheel
            if (!(this.definition == (other as AircraftWheelGeometry.Wheel).definition)) {
               return false
            } else if (!(this.world == var2.world)) {
               return false
            } else if (!(this.orientation == var2.orientation)) {
               return false
            } else if (!(this.localSupport == var2.localSupport)) {
               return false
            } else {
               return this.center == var2.center
            }
         }
      }
   }
}
