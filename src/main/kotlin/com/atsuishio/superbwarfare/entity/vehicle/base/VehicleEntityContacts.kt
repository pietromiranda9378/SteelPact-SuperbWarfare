package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionPart
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionRole
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.entity.OBBEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Zone
import com.atsuishio.superbwarfare.tools.OBB
import java.util.ArrayList
import java.util.HashSet
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Vector3d
import org.joml.Vector3dc

internal object VehicleEntityContacts {
   public fun parts(entity: Entity): List<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Part> {
      if (entity is VehicleEntity) {
         val bounds: AircraftCollisionSnapshot = (entity as VehicleEntity).getAircraftCollisionSnapshot(1.0F)
         if (bounds != null) {
            var var20: java.lang.Iterable = bounds.getParts()
            var var24: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filter$iv) {
               if ((`item$iv$iv` as AircraftCollisionPart).getActive()) {
                  var24.add(`item$iv$iv`)
               }
            }

            var20 = var24 as java.util.List
            var24 = ArrayList(CollectionsKt.collectionSizeOrDefault(var24 as java.util.List, 10))

            for (Object item$iv$iv : $this$filter$iv) {
               var24.add(
                  VehicleEntityContacts.Part(
                     (var29 as AircraftCollisionPart).toObb$superbwarfare(),
                     (var29 as AircraftCollisionPart).getRole() === AircraftCollisionRole.FUSELAGE,
                     if ((var29 as AircraftCollisionPart).getRole() === AircraftCollisionRole.LANDING_GEAR)
                        VehicleImpactModel.Zone.GEAR
                        else
                        (if ((var29 as AircraftCollisionPart).getWingSide() != 0) VehicleImpactModel.Zone.WING else VehicleImpactModel.Zone.BODY)
                  )
               )
            }

            return var24 as MutableList<VehicleEntityContacts.Part>
         }
      }

      if (entity is OBBEntity && !(entity as OBBEntity).enableAABB()) {
         val var18: java.lang.Iterable = (entity as OBBEntity).getOBBs()
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var18, 10))

         for (Object item$iv$iv : $this$map$iv) {
            `destination$iv$iv`.add(VehicleEntityContacts.Part(`item$iv$iv` as OBB, true, null, 4, null))
         }

         return `destination$iv$iv` as MutableList<VehicleEntityContacts.Part>
      } else {
         val var17: AABB = entity.getBoundingBox()
         val var10004: OBB.Companion = OBB.Companion
         val var10005: Vec3 = var17.getCenter()
         val var32: Vector3d = var10004.vec3ToVector3d(var10005)
         val var33: Vector3d = Vector3d(var17.getXsize(), var17.getYsize(), var17.getZsize()).mul(0.5)
         return CollectionsKt.listOf(VehicleEntityContacts.Part(OBB(var32, var33, Quaterniond(), OBB.Part.BODY), true, null, 4, null))
      }
   }

   public fun find(vehicle: VehicleEntity, other: Entity, movement: Vec3): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Contact? {
      return this.find(this.parts(vehicle), this.parts(other), movement)
   }

   public fun find(
      own: List<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Part>,
      other: List<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Part>,
      movement: Vec3
   ): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Contact? {
      var nearest: VehicleEntityContacts.Contact = null

      for (VehicleEntityContacts.Part first : own) {
         for (VehicleEntityContacts.Part second : other) {
            val var10000: FixedWingContactSweep.Contact = this.sweep(first.getBox(), second.getBox(), movement)
            if (var10000 != null) {
               if (nearest == null || var10000.getFraction() < nearest.getFraction() - 1.0E-8) {
                  nearest = VehicleEntityContacts.Contact(var10000.getFraction(), first.getBody(), second.getBody())
               } else if (Math.abs(var10000.getFraction() - nearest.getFraction()) <= 1.0E-8) {
                  nearest = VehicleEntityContacts.Contact.copy$default(
                     nearest, 0.0, nearest.getOwnBody() || first.getBody(), nearest.getOtherBody() || second.getBody(), 1, null
                  )
               }
            }
         }
      }

      return nearest
   }

   public fun impact(
      own: List<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Part>,
      other: List<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Part>,
      relativeMovement: Vec3
   ): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Impact? {
      var overlapDepth: Double = -1.0
      var overlapNormal: Vec3 = Vec3.ZERO
      val overlapOwn: HashSet = HashSet()
      val overlapOther: HashSet = HashSet()
      var fraction: Double = java.lang.Double.POSITIVE_INFINITY
      var sweepNormal: Vec3 = Vec3.ZERO
      val sweepOwn: HashSet = HashSet()
      val sweepOther: HashSet = HashSet()

      for (VehicleEntityContacts.Part first : own) {
         for (VehicleEntityContacts.Part second : other) {
            val var10000: FixedWingContactSweep.Contact = this.sweep(first.getBox(), second.getBox(), relativeMovement)
            if (var10000 != null) {
               if (var10000.getInitiallyOverlapping()) {
                  overlapOwn.add(first.getZone())
                  overlapOther.add(second.getZone())
                  if (var10000.getPenetrationDepth() > overlapDepth) {
                     overlapDepth = var10000.getPenetrationDepth()
                     overlapNormal = var10000.getNormal()
                  }
               } else if (var10000.getFraction() < fraction - 1.0E-8) {
                  fraction = var10000.getFraction()
                  sweepNormal = var10000.getNormal()
                  sweepOwn.clear()
                  sweepOther.clear()
                  sweepOwn.add(first.getZone())
                  sweepOther.add(second.getZone())
               } else if (Math.abs(var10000.getFraction() - fraction) <= 1.0E-8) {
                  sweepOwn.add(first.getZone())
                  sweepOther.add(second.getZone())
               }
            }
         }
      }

      if (overlapDepth >= 0.0 && overlapNormal.lengthSqr() > 1.0E-12) {
         return VehicleEntityContacts.Impact(0.0, overlapNormal, RangesKt.coerceAtLeast(overlapDepth, 1.0E-4), overlapOwn, overlapOther)
      } else if (!java.lang.Double.isInfinite(fraction) && !java.lang.Double.isNaN(fraction) && sweepNormal.lengthSqr() > 1.0E-12) {
         return VehicleEntityContacts.Impact(fraction, sweepNormal, 0.0, sweepOwn, sweepOther)
      } else {
         return null
      }
   }

   public fun sweep(first: OBB, second: OBB, movement: Vec3): FixedWingContactSweep.Contact? {
      val inverse: Quaterniond = Quaterniond(second.rotation() as Quaterniondc).conjugate()
      val center: Vector3d = inverse.transform(Vector3d(first.center as Vector3dc).sub(second.center as Vector3dc))
      val rotation: Quaterniond = Quaterniond(inverse as Quaterniondc).mul(first.rotation() as Quaterniondc)
      val var10003: Vector3d = Vector3d(first.extents() as Vector3dc)
      val relative: OBB = OBB(center, var10003, rotation, OBB.Part.BODY)
      val localMotion: Vector3d = inverse.transform(Vector3d(movement.x, movement.y, movement.z))
      val extents: Vector3d = second.extents()
      val var10000: FixedWingContactSweep.Contact = FixedWingContactSweep.Body(relative)
         .sweep(Vec3(localMotion.x, localMotion.y, localMotion.z), AABB(-extents.x, -extents.y, -extents.z, extents.x, extents.y, extents.z))
      if (var10000 == null) {
         return null
      } else {
         val normal: Vector3d = second.rotation().transform(Vector3d(var10000.getNormal().x, var10000.getNormal().y, var10000.getNormal().z))
         return FixedWingContactSweep.Contact.copy$default(var10000, 0.0, Vec3(normal.x, normal.y, normal.z), false, 0.0, 13, null)
      }
   }

   public data class Contact(fraction: Double, ownBody: Boolean, otherBody: Boolean) {
      public final val fraction: Double
      public final val ownBody: Boolean
      public final val otherBody: Boolean

      init {
         this.fraction = fraction
         this.ownBody = ownBody
         this.otherBody = otherBody
      }

      public operator fun component1(): Double {
         return this.fraction
      }

      public operator fun component2(): Boolean {
         return this.ownBody
      }

      public operator fun component3(): Boolean {
         return this.otherBody
      }

      public fun copy(fraction: Double = this.fraction, ownBody: Boolean = this.ownBody, otherBody: Boolean = this.otherBody): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Contact {
         return VehicleEntityContacts.Contact(fraction, ownBody, otherBody)
      }

      public override fun toString(): String {
         return "Contact(fraction=${this.fraction}, ownBody=${this.ownBody}, otherBody=${this.otherBody})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.fraction) * 31 + java.lang.Boolean.hashCode(this.ownBody)) * 31 + java.lang.Boolean.hashCode(this.otherBody)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleEntityContacts.Contact) {
            return false
         } else {
            val var2: VehicleEntityContacts.Contact = other as VehicleEntityContacts.Contact
            if (java.lang.Double.compare(this.fraction, (other as VehicleEntityContacts.Contact).fraction) != 0) {
               return false
            } else if (this.ownBody != var2.ownBody) {
               return false
            } else {
               return this.otherBody == var2.otherBody
            }
         }
      }
   }

   public data class Impact(fraction: Double, normal: Vec3, depth: Double, ownZones: Set<Zone>, otherZones: Set<Zone>) {
      public final val fraction: Double
      public final val normal: Vec3
      public final val depth: Double
      public final val ownZones: Set<Zone>
      public final val otherZones: Set<Zone>

      init {
         this.fraction = fraction
         this.normal = normal
         this.depth = depth
         this.ownZones = ownZones
         this.otherZones = otherZones
      }

      public operator fun component1(): Double {
         return this.fraction
      }

      public operator fun component2(): Vec3 {
         return this.normal
      }

      public operator fun component3(): Double {
         return this.depth
      }

      public operator fun component4(): Set<Zone> {
         return this.ownZones
      }

      public operator fun component5(): Set<Zone> {
         return this.otherZones
      }

      public fun copy(
         fraction: Double = this.fraction,
         normal: Vec3 = this.normal,
         depth: Double = this.depth,
         ownZones: Set<Zone> = this.ownZones,
         otherZones: Set<Zone> = this.otherZones
      ): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Impact {
         return VehicleEntityContacts.Impact(fraction, normal, depth, ownZones, otherZones)
      }

      public override fun toString(): String {
         return "Impact(fraction=${this.fraction}, normal=${this.normal}, depth=${this.depth}, ownZones=${this.ownZones}, otherZones=${this.otherZones})"
      }

      public override fun hashCode(): Int {
         return (
                  ((java.lang.Double.hashCode(this.fraction) * 31 + this.normal.hashCode()) * 31 + java.lang.Double.hashCode(this.depth)) * 31
                     + this.ownZones.hashCode()
               )
               * 31
            + this.otherZones.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleEntityContacts.Impact) {
            return false
         } else {
            val var2: VehicleEntityContacts.Impact = other as VehicleEntityContacts.Impact
            if (java.lang.Double.compare(this.fraction, (other as VehicleEntityContacts.Impact).fraction) != 0) {
               return false
            } else if (!(this.normal == var2.normal)) {
               return false
            } else if (java.lang.Double.compare(this.depth, var2.depth) != 0) {
               return false
            } else if (!(this.ownZones == var2.ownZones)) {
               return false
            } else {
               return this.otherZones == var2.otherZones
            }
         }
      }
   }

   public data class Part(box: OBB, body: Boolean, zone: Zone = VehicleImpactModel.Zone.BODY) {
      public final val box: OBB
      public final val body: Boolean
      public final val zone: Zone

      init {
         this.box = box
         this.body = body
         this.zone = zone
      }

      public operator fun component1(): OBB {
         return this.box
      }

      public operator fun component2(): Boolean {
         return this.body
      }

      public operator fun component3(): Zone {
         return this.zone
      }

      public fun copy(box: OBB = this.box, body: Boolean = this.body, zone: Zone = this.zone): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Part {
         return VehicleEntityContacts.Part(box, body, zone)
      }

      public override fun toString(): String {
         return "Part(box=${this.box}, body=${this.body}, zone=${this.zone})"
      }

      public override fun hashCode(): Int {
         return (this.box.hashCode() * 31 + java.lang.Boolean.hashCode(this.body)) * 31 + this.zone.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleEntityContacts.Part) {
            return false
         } else {
            val var2: VehicleEntityContacts.Part = other as VehicleEntityContacts.Part
            if (!(this.box == (other as VehicleEntityContacts.Part).box)) {
               return false
            } else if (this.body != var2.body) {
               return false
            } else {
               return this.zone === var2.zone
            }
         }
      }
   }
}
