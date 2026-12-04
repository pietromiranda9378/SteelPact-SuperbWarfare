package com.atsuishio.superbwarfare.client.renderer

import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics
import com.atsuishio.superbwarfare.api.vehicle.flight.WreckDebrisPhysics.Rest
import java.util.ArrayList
import java.util.NoSuchElementException
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import org.joml.Quaternionfc
import org.joml.Vector3f
import org.joml.Vector3fc

public class AircraftDebrisMotion(position: Vec3,
   velocity: Vec3,
   orientation: Quaternionf,
   spin: Vec3,
   phase: Double,
   gravity: Double = 0.024516625,
   bounceLimit: Int = 0,
   halfExtents: Vec3? = null,
   rest: Rest = WreckDebrisPhysics.Rest.ANY,
   friction: Double = 0.55,
   airDrag: Double = 0.998,
   groundLife: Int = 200,
   maxAge: Int = 1200
) {
   private final val spin: Vec3
   private final val phase: Double
   private final val gravity: Double
   private final val bounceLimit: Int
   private final val halfExtents: Vec3?
   private final val rest: Rest
   private final val friction: Double
   private final val airDrag: Double
   private final val groundLife: Int
   private final val maxAge: Int

   public final var previousPosition: Vec3
      private set

   public final var position: Vec3
      private set

   public final var velocity: Vec3
      private set

   public final var previousOrientation: Quaternionf
      private set

   public final var orientation: Quaternionf
      private set

   public final var grounded: Boolean
      private set

   public final var age: Int
      private set

   public final var groundedTicks: Int
      private set

   public final var bounces: Int
      private set

   public final var impacted: Boolean
      private set

   public final var scrapePoint: Vec3?
      private set

   public final var previousScrapePoint: Vec3?
      private set

   public final var scrapeRadius: Double
      private set

   public final var slideDistance: Double
      private set

   public final var maxPenetration: Double
      private set

   public final var pinnedTicks: Int
      private set

   public final var restAge: Int
      private set

   private final var tipRate: Float
   private final var rolling: Boolean
   private final var lastLean: Vec3?
   private final var quietTicks: Int

   public final val expired: Boolean
      public final get() {
         return this.groundedTicks >= this.groundLife || this.age >= this.maxAge
      }


   public final val supports: List<Vec3>
   public final val sweepSamples: List<Vec3>

   init {
      var var10000: AircraftDebrisMotion
      var var10001: java.util.List
      run label20@{
         super()
         this.spin = spin
         this.phase = phase
         this.gravity = gravity
         this.bounceLimit = bounceLimit
         this.halfExtents = halfExtents
         this.rest = rest
         this.friction = friction
         this.airDrag = airDrag
         this.groundLife = groundLife
         this.maxAge = maxAge
         this.previousPosition = position
         this.position = position
         this.velocity = velocity
         this.previousOrientation = Quaternionf(orientation as Quaternionfc)
         this.orientation = Quaternionf(orientation as Quaternionfc)
         this.restAge = -1
         var10000 = this
         if (this.halfExtents != null) {
            var10001 = AircraftDebrisMotion.Companion.access$samples(Companion, this.halfExtents, 2)
            var10000 = this
            if (var10001 != null) {
               return@label20
            }
         }

         var10001 = CollectionsKt.listOf(Vec3.ZERO)
      }

      var var10002: java.lang.Iterable
      run label15@{
         var10000.supports = var10001
         var10000 = this
         var10001 = CollectionsKt.listOf(Vec3.ZERO)
         if (this.halfExtents != null) {
            val var22: java.util.List = AircraftDebrisMotion.Companion.access$samples(Companion, this.halfExtents, 3)
            var10000 = this
            if (var22 != null) {
               var10002 = var22
               return@label15
            }
         }

         var10002 = CollectionsKt.emptyList()
      }

      var10000.sweepSamples = CollectionsKt.plus(var10001, var10002)
   }

   public fun offset(local: Vec3, rotation: Quaternionf = this.orientation): Vec3 {
      val turned: Vector3f = rotation.transform(Vector3f(local.x.toFloat(), local.y.toFloat(), local.z.toFloat()))
      return Vec3(turned.x, turned.y, turned.z)
   }

   public fun sweep(from: Vec3, to: Vec3, cast: (Vec3, Vec3) -> com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Contact?): com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Contact? {
      val `$this$minByOrNull$iv`: java.lang.Iterable = this.sweepSamples
      val `minElem$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         val offset: Vec3 = offset$default(this, `element$iv$iv$iv` as Vec3, null, 2, null)
         val sampleFrom: Vec3 = from.add(offset)
         val sampleTo: Vec3 = to.add(offset)
         var var10000: AircraftDebrisMotion.Contact = cast.invoke(sampleFrom, sampleTo) as AircraftDebrisMotion.Contact
         if (var10000 != null) {
            var10000 = new AircraftDebrisMotion.Contact
            val var10002: Vec3 = var10000.getPosition().subtract(offset)
            val var10003: Vec3 = var10000.getNormal()
            var var10004: Vec3 = var10000.getPoint()
            if (var10004 == null) {
               var10004 = var10000.getPosition()
            }

            var10000./* $VF: Unable to resugar constructor */<init>(var10002, var10003, var10004, var10000.fractionAlong(sampleFrom, sampleTo))
         } else {
            var10000 = null
         }

         if (var10000 != null) {
            `minElem$iv`.add(var10000)
         }
      }

      val `iterator$iv`: java.util.Iterator = (`minElem$iv` as java.util.List).iterator()
      val var36: Any
      if (!`iterator$iv`.hasNext()) {
         var36 = null
      } else {
         var var28: Any = `iterator$iv`.next()
         if (!`iterator$iv`.hasNext()) {
            var36 = var28
         } else {
            var var30: Double = (var28 as AircraftDebrisMotion.Contact).fractionAlong(from, to)

            do {
               val var31: Any = `iterator$iv`.next()
               val var33: Double = (var31 as AircraftDebrisMotion.Contact).fractionAlong(from, to)
               if (java.lang.Double.compare(var30, var33) > 0) {
                  var28 = var31
                  var30 = var33
               }
            } while (iterator$iv.hasNext())

            var36 = var28
         }
      }

      return var36 as AircraftDebrisMotion.Contact
   }

   @JvmOverloads
   public fun separate(offset: Vec3, normal: Vec3, referenceVelocity: Vec3 = Vec3.ZERO, velocityShare: Double = 1.0) {
      this.position = this.position.add(offset)
      val relInto: Double = this.velocity.subtract(referenceVelocity).dot(normal)
      if (relInto < 0.0) {
         this.velocity = this.velocity.subtract(normal.scale(relInto * velocityShare))
      }

      this.quietTicks = 0
   }

   public fun placeOn(surface: com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Surface, climb: Int = 4) {
      this.depenetrate(surface, climb)
      this.previousPosition = this.position
   }

   public fun tick(
      collision: (Vec3, Vec3) -> com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Contact?,
      surface: com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Surface? = null
   ) {
      this.previousPosition = this.position
      this.previousOrientation.set(this.orientation as Quaternionfc)
      this.previousScrapePoint = this.scrapePoint
      this.scrapePoint = null
      var wasGrounded: Int = this.age++
      if (this.impacted) {
         wasGrounded = this.groundedTicks++
      }

      val var33: Boolean = this.grounded
      this.grounded = false
      this.velocity = this.velocity.scale(this.airDrag)
      if (var33) {
         this.velocity = WreckDebrisPhysics.INSTANCE.slide(this.velocity, this.friction, this.gravity)
      }

      this.velocity = this.velocity.add(0.0, -this.gravity, 0.0)
      val start: Vec3 = this.position
      val requested: Double = this.velocity.horizontalDistance()
      var groundNormal: Vec3 = null
      var remaining: Vec3 = this.velocity

      for (int sweep = 0; sweep < 3; sweep++) {
         val target: Vec3 = this.position.add(remaining)
         var var10001: Vec3 = this.position
         val turned: AircraftDebrisMotion.Contact = collision.invoke(var10001, target) as AircraftDebrisMotion.Contact
         if (turned == null) {
            this.position = target
            break
         }

         this.impacted = true
         val wobble: Vec3 = turned.getNormal().normalize()
         val fraction: Double = turned.fractionAlong(this.position, target)
         val floor: Boolean = wobble.y > 0.5
         if (!(wobble.y > 0.5) && Math.abs(wobble.y) < 0.5 && surface != null && (var33 || this.grounded)) {
            val it: java.lang.Double = this.stepRise(turned, wobble, surface)
            if (it != null) {
               this.position = turned.getPosition().add(wobble.scale(0.003)).add(0.0, it, 0.0)
               this.velocity = this.velocity.scale(0.9)
               remaining = this.velocity.scale(1.toDouble() - fraction)
               if (remaining.lengthSqr() < 1.0E-10) {
                  break
               }
               continue
            }
         }

         val var41: Double = this.velocity.dot(wobble)
         this.position = turned.getPosition().add(wobble.scale(if (floor) -0.18 else 0.003))
         if (var41 < 0.0) {
            if (!floor || !var33 && !this.grounded) {
               val var50: WreckDebrisPhysics = WreckDebrisPhysics.INSTANCE
               val var10002: Vec3 = this.velocity
               var10001 = var50.deflect(var10002, wobble)
            } else {
               var10001 = this.velocity.subtract(wobble.scale(var41))
            }

            this.velocity = var10001
         }

         if (floor) {
            this.grounded = true
            groundNormal = wobble
            this.velocity = this.velocity.subtract(wobble.scale(this.velocity.dot(wobble)))
            if (this.velocity.lengthSqr() < 2.5E-5) {
               this.velocity = Vec3.ZERO
            }
         }

         remaining = this.velocity.scale(1.toDouble() - fraction)
         if (remaining.lengthSqr() < 1.0E-10) {
            break
         }
      }

      val var34: Double = this.position.subtract(start).horizontalDistance()
      if (this.grounded) {
         this.slideDistance += var34
         if (requested > 0.05 && var34 < requested * 0.2) {
            val var35: Int = this.pinnedTicks++
         }
      }

      var var36: Boolean = false
      if (!this.grounded || groundNormal == null) {
         this.tipRate = 0.0F
         this.lastLean = null
         this.quietTicks = 0
         val var38: Double = Math.sin(this.age.toDouble() * 0.071 + this.phase)
         this.orientation
            .rotateXYZ(
               (float)(this.spin.x * (1.toDouble() + var38 * 0.45)),
               (float)(this.spin.y * (1.toDouble() + Math.sin(this.age.toDouble() * 0.093 + this.phase) * 0.35)),
               (float)(this.spin.z * (1.toDouble() - var38 * 0.35))
            )
            .normalize()
         var36 = true
      } else if (surface == null) {
         var var39: java.util.Iterator = this.supports.iterator()
         if (!var39.hasNext()) {
            throw NoSuchElementException()
         }

         var var18: Double = offset$default(this, var39.next() as Vec3, null, 2, null).y

         while (var39.hasNext()) {
            var18 = Math.min(var18, offset$default(this, var39.next() as Vec3, null, 2, null).y)
         }

         this.orientation.set(WreckDebrisPhysics.INSTANCE.settle(this.orientation, groundNormal, 0.12F, this.halfExtents, this.rest) as Quaternionfc)
         val var14: java.lang.Iterable = this.supports
         val var25: Vec3 = this.position
         var39 = var14.iterator()
         if (!var39.hasNext()) {
            throw NoSuchElementException()
         }

         var18 = offset$default(this, var39.next() as Vec3, null, 2, null).y

         while (var39.hasNext()) {
            var18 = Math.min(var18, offset$default(this, var39.next() as Vec3, null, 2, null).y)
         }

         this.position = var25.add(0.0, var18 - var18, 0.0)
         this.scrapePoint = this.position.add(0.0, var18 + 0.18, 0.0)
      } else {
         this.quietTicks = if (this.velocity.horizontalDistanceSqr() < 1.0E-8 && this.tipRate == 0.0F) this.quietTicks + 1 else 0
         if (this.quietTicks > 4 && this.restAge < 0) {
            this.restAge = this.age - 4
         }

         if (this.quietTicks <= 4 || this.age % 8 == 0) {
            var36 = this.restOnSupports(surface)
         }
      }

      if (surface != null && (var36 || var34 > 1.0E-4 || !this.grounded) && (this.impacted || this.nearTerrain(surface))) {
         depenetrate$default(this, surface, 0, 2, null)
      }
   }

   private fun nearTerrain(surface: com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Surface): Boolean {
      val reach: Double = (if (this.halfExtents != null) this.halfExtents.length() else 0.0) + 1.0
      val var10001: Vec3 = this.position.add(0.0, reach, 0.0)
      return surface.below(var10001, reach * 2.toDouble() + 1.0) != null
   }

   private fun stepRise(
      contact: com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Contact,
      normal: Vec3,
      surface: com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Surface
   ): Double? {
      val var10000: Vec3 = contact.getPoint()
      if (var10000 == null) {
         return null
      } else {
         val column: java.lang.Iterable = this.supports
         val var17: Double = contact.getPosition().y
         val top: java.util.Iterator = column.iterator()
         if (!top.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var11: Double = offset$default(this, top.next() as Vec3, null, 2, null).y

            while (top.hasNext()) {
               var11 = Math.min(var11, offset$default(this, top.next() as Vec3, null, 2, null).y)
            }

            val lowest: Double = var17 + var11
            val var21: Vec3 = var10000.subtract(normal.scale(0.08))
            val var24: java.lang.Double = surface.below(Vec3(var21.x, lowest + 0.18 + 1.05 + 0.05, var21.z), 1.4500000000000002)
            if (var24 != null) {
               val var22: Double = var24
               if (java.lang.Double.isInfinite(var22)) {
                  return null
               } else {
                  return if (!(var22 - 0.18 - lowest > 1.05) && !(var22 - 0.18 - lowest < -0.05)) RangesKt.coerceAtLeast(var22 - 0.18 - lowest, 0.01) else null
               }
            } else {
               return null
            }
         }
      }
   }

   private fun restOnSupports(surface: com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Surface): Boolean {
      val low: java.lang.Iterable = this.supports
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.supports, 10))

      for (Object item$iv$iv : $this$map$iv) {
         `destination$iv$iv`.add(offset$default(this, contacts as Vec3, null, 2, null))
      }

      val offsets: java.util.List = `destination$iv$iv` as java.util.List
      val var42: java.util.Iterator = (`destination$iv$iv` as java.util.List).iterator()
      if (!var42.hasNext()) {
         throw NoSuchElementException()
      } else {
         var var48: Double = (var42.next() as Vec3).y

         while (var42.hasNext()) {
            var48 = Math.min(var48, (var42.next() as Vec3).y)
         }

         val var41: Double = var48
         val var44: java.lang.Iterable = offsets
         val var37: Double = this.position.y
         val var47: java.util.Iterator = var44.iterator()
         if (!var47.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var54: Double = (var47.next() as Vec3).y

            while (var47.hasNext()) {
               var54 = Math.max(var54, (var47.next() as Vec3).y)
            }

            val top: Double = var37 + var54 + 0.3
            val var45: Double = var37 + var54 + 0.3 - (this.position.y + var48) + 1.05
            val var50: ArrayList = ArrayList()
            var var52: Double = 0.0
            var var55: Double = 0.0
            var var57: Double = java.lang.Double.NEGATIVE_INFINITY

            for (Vec3 o : offsets) {
               if (!(o.y > var41 + 1.05)) {
                  val var10000: java.lang.Double = surface.below(Vec3(this.position.x + o.x, top, this.position.z + o.z), var45)
                  if (var10000 != null) {
                     val centerZ: Double = var10000
                     if (!java.lang.Double.isInfinite(centerZ) && !(this.position.y + o.y - centerZ > 0.06)) {
                        var50.add(o)
                        var52 += o.x
                        var55 += o.z
                        var57 = Math.max(var57, centerZ)
                     }
                  }
               }
            }

            if (var50.isEmpty()) {
               this.scrapePoint = this.position.add(0.0, var41 + 0.18, 0.0)
               return false
            } else {
               val var58: Double = var52 / var50.size()
               val var59: Double = var55 / var50.size()
               this.scrapePoint = Vec3(this.position.x + var58, var57 + 0.04, this.position.z + var59)
               val delta: java.util.Iterator = var50.iterator()
               if (!delta.hasNext()) {
                  throw NoSuchElementException()
               } else {
                  val angle: Vec3 = delta.next() as Vec3
                  var axis: Double = Math.hypot(angle.x - var58, angle.z - var59)

                  while (delta.hasNext()) {
                     val itx: Vec3 = delta.next() as Vec3
                     axis = Math.max(axis, Math.hypot(itx.x - var58, itx.z - var59))
                  }

                  this.scrapeRadius = RangesKt.coerceAtMost(axis, 3.0)
                  val var60: Vec3 = Vec3(0.0, 1.0, 0.0)
                  if (!this.rolling && ArraysKt.contains(this.rest.getAxes(), WreckDebrisPhysics.INSTANCE.verticalAxis(this.orientation, var60))) {
                     val var64: WreckDebrisPhysics.Overhang = WreckDebrisPhysics.INSTANCE
                        .overhang(
                           var50,
                           0.03,
                           if (this.velocity.horizontalDistanceSqr() > 1.0E-8) this.velocity else Vec3(Math.cos(this.phase), 0.0, Math.sin(this.phase))
                        )
                     if (var64 == null) {
                        this.tipRate = 0.0F
                        this.lastLean = null
                        return false
                     } else {
                        if (this.lastLean != null && this.lastLean.dot(var64.getLean()) < 0.0) {
                           this.tipRate = 0.0F
                        }

                        this.lastLean = var64.getLean()
                        this.tipRate = Math.min(this.tipRate + 0.008F, 0.1F)
                        val var78: Vec3 = this.position.add(var64.getPivot())
                        val var79: Vec3 = var60.cross(var64.getLean()).normalize()
                        this.topple(var78, var79, this.tipRate)
                        return true
                     }
                  } else {
                     this.lastLean = null
                     this.rolling = true
                     val var61: Quaternionf = WreckDebrisPhysics.INSTANCE
                        .restTarget(this.orientation, var60, this.halfExtents, this.rest)
                        .mul(Quaternionf(this.orientation as Quaternionfc).conjugate() as Quaternionfc)
                     if (var61.w < 0.0F) {
                        var61.set(-var61.x, -var61.y, -var61.z, -var61.w)
                     }

                     val var63: Float = 2.0F * Math.acos.toFloat()(RangesKt.coerceIn(var61.w, -1.0F, 1.0F).toDouble())
                     val var65: Float = Math.sqrt.toFloat()(RangesKt.coerceAtLeast(1.0F - var61.w * var61.w, 0.0F).toDouble())
                     if (!(var63 < 0.001F) && !(var65 < 1.0E-6F)) {
                        val var66: Vec3 = Vec3(var61.x / var65, var61.y / var65, var61.z / var65)
                        val fall: Vec3 = var66.cross(var60)
                        val `iterator$iv`: java.util.Iterator = var50.iterator()
                        if (!`iterator$iv`.hasNext()) {
                           throw NoSuchElementException()
                        } else {
                           var `maxElem$iv`: Any = `iterator$iv`.next()
                           val var76: Any
                           if (!`iterator$iv`.hasNext()) {
                              var76 = `maxElem$iv`
                           } else {
                              var var73: Double = (`maxElem$iv` as Vec3).x * fall.x + (`maxElem$iv` as Vec3).z * fall.z

                              do {
                                 val var74: Any = `iterator$iv`.next()
                                 val var75: Double = (var74 as Vec3).x * fall.x + (var74 as Vec3).z * fall.z
                                 if (java.lang.Double.compare(var73, (var74 as Vec3).x * fall.x + (var74 as Vec3).z * fall.z) < 0) {
                                    `maxElem$iv` = var74
                                    var73 = var75
                                 }
                              } while (iterator$iv.hasNext())

                              var76 = `maxElem$iv`
                           }

                           val var68: Vec3 = var76 as Vec3
                           this.tipRate = Math.min(this.tipRate + 0.008F, 0.1F)
                           val var71: Float = Math.min(var63, this.tipRate)
                           val var10001: Vec3 = this.position.add(var68)
                           val var10002: Quaternionf = Quaternionf().rotationAxis(var71, var66.x.toFloat(), var66.y.toFloat(), var66.z.toFloat())
                           this.rotateAbout(var10001, var10002)
                           if (var71 >= var63) {
                              this.rolling = false
                              this.tipRate = 0.0F
                           }

                           return true
                        }
                     } else {
                        this.rolling = false
                        this.tipRate = 0.0F
                        return false
                     }
                  }
               }
            }
         }
      }
   }

   private fun topple(pivot: Vec3, axis: Vec3, rate: Float) {
      val up: Vec3 = Vec3(0.0, 1.0, 0.0)
      val step: Quaternionf = Quaternionf().rotationAxis(rate, axis.x.toFloat(), axis.y.toFloat(), axis.z.toFloat())
      val face: Int = WreckDebrisPhysics.INSTANCE.verticalAxis(this.orientation, up)
      val local: Vector3f = Vector3f(if (face == 0) 1.0F else 0.0F, if (face == 1) 1.0F else 0.0F, if (face == 2) 1.0F else 0.0F)
      val world: Vector3f = Quaternionf(this.orientation as Quaternionfc).transform(Vector3f(local as Vector3fc))
      if (world.y < 0.0F) {
         world.negate()
      }

      val before: Float = Math.acos.toFloat()(RangesKt.coerceIn(world.y, -1.0F, 1.0F).toDouble())
      if (ArraysKt.contains(this.rest.getAxes(), face)
         && Math.acos.toFloat()(
               RangesKt.coerceIn.toDouble()(
                  Math.abs(
                     Quaternionf(Quaternionf().rotationAxis(rate * 0.05F, axis.x.toFloat(), axis.y.toFloat(), axis.z.toFloat()) as Quaternionfc)
                        .mul(this.orientation as Quaternionfc)
                        .transform(Vector3f(local as Vector3fc))
                        .y
                  ),
                  0.0F,
                  1.0F
               )
            )
            < before
         && before <= rate) {
         val var10002: Quaternionf = Quaternionf().rotationTo(world as Vector3fc, (Vector3f(0.0F, 1.0F, 0.0F)) as Vector3fc)
         this.rotateAbout(pivot, var10002)
         this.tipRate = 0.0F
         this.lastLean = null
      } else {
         this.rotateAbout(pivot, step)
      }
   }

   private fun rotateAbout(pivot: Vec3, rotation: Quaternionf) {
      val arm: Vec3 = this.position.subtract(pivot)
      val turned: Vector3f = Quaternionf(rotation as Quaternionfc).transform(Vector3f(arm.x.toFloat(), arm.y.toFloat(), arm.z.toFloat()))
      this.position = pivot.add(turned.x.toDouble(), turned.y.toDouble(), turned.z.toDouble())
      this.orientation.set(Quaternionf(rotation as Quaternionfc).mul(this.orientation as Quaternionfc) as Quaternionfc).normalize()
   }

   public fun depenetrate(surface: com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Surface, climb: Int = 0): Double {
      val low: java.lang.Iterable = this.supports
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(this.supports, 10))

      for (Object item$iv$iv : $this$map$iv) {
         `destination$iv$iv`.add(offset$default(this, heights as Vec3, null, 2, null))
      }

      val offsets: java.util.List = `destination$iv$iv` as java.util.List
      val var22: java.util.Iterator = (`destination$iv$iv` as java.util.List).iterator()
      if (!var22.hasNext()) {
         throw NoSuchElementException()
      } else {
         var var27: Double = (var22.next() as Vec3).y

         while (var22.hasNext()) {
            var27 = Math.min(var27, (var22.next() as Vec3).y)
         }

         val var21: Double = var27
         val var26: java.util.Iterator = offsets.iterator()
         if (!var26.hasNext()) {
            throw NoSuchElementException()
         } else {
            var var34: Double = (var26.next() as Vec3).y

            while (var26.hasNext()) {
               var34 = Math.max(var34, (var26.next() as Vec3).y)
            }

            val high: Double = var34
            val var24: Double = if (climb > 0) var34 - var27 + climb + 1.05 else 1.23
            var var31: Int = 0
            val var35: Int = offsets.size()

            val var36: DoubleArray
            for (var36 = new double[var35]; var31 < var35; var31++) {
               var36[var31] = java.lang.Double.NaN
            }

            val var29: DoubleArray = var36
            var var32: Double = 0.0
            val var37: java.util.Iterator = offsets.iterator()
            var var40: Int = 0

            while (var37.hasNext()) {
               val var42: Int = var40++
               val var43: Vec3 = var37.next() as Vec3
               if (!(var43.y > var21 + 1.05)) {
                  var height: java.lang.Double = null
                  var needed: Int = 0
                  val var19: Int = RangesKt.coerceAtLeast(climb, 0)
                  if (0 <= var19) {
                     while (true) {
                        height = surface.below(
                           Vec3(this.position.x + var43.x, this.position.y + high + 0.3 + needed.toDouble(), this.position.z + var43.z),
                           high - var21 + 2.0 + needed.toDouble()
                        )
                        if (height == null || !java.lang.Double.isInfinite(height) || needed == var19) {
                           break
                        }

                        needed++
                     }
                  }

                  if (height != null && !java.lang.Double.isInfinite(height)) {
                     var29[var42] = height
                     val var44: Double = height - 0.18 - (this.position.y + var43.y)
                     if (var44 > var32 && var44 <= var24) {
                        var32 = var44
                     }
                  }
               }
            }

            if (var32 > 0.0) {
               this.position = this.position.add(0.0, var32, 0.0)
               if (this.velocity.y < 0.0) {
                  this.velocity = Vec3(this.velocity.x, 0.0, this.velocity.z)
               }
            }

            var var38: Int = 0

            for (int var41 = offsets.size(); index < var41; index++) {
               if (!java.lang.Double.isNaN(var29[var38])) {
                  this.maxPenetration = Math.max(this.maxPenetration, var29[var38] - (this.position.y + (offsets.get(var38) as Vec3).y))
               }
            }

            return var32
         }
      }
   }

   @JvmOverloads
   fun separate(offset: Vec3, normal: Vec3, referenceVelocity: Vec3) {
      separate$default(this, offset, normal, referenceVelocity, 0.0, 8, null)
   }

   @JvmOverloads
   fun separate(offset: Vec3, normal: Vec3) {
      separate$default(this, offset, normal, null, 0.0, 12, null)
   }

   public companion object {
      public const val BURIED: Double

      private fun samples(half: Vec3, nonZero: Int): List<Vec3> {
         val var3: java.util.List = CollectionsKt.createListBuilder()
         val `$this$samples_u24lambda_u240`: java.util.List = var3

         for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
               for (int k = -1; k < 2; k++) {
                  if ((if (i != 0) 1 else 0) + (if (j != 0) 1 else 0) + (if (k != 0) 1 else 0) >= nonZero) {
                     `$this$samples_u24lambda_u240`.add(Vec3(half.x * i.toDouble(), half.y * j.toDouble(), half.z * k.toDouble()))
                  }
               }
            }
         }

         return CollectionsKt.build(var3)
      }
   }

      public data class Contact(position: Vec3, normal: Vec3, point: Vec3? = null, fraction: Double? = null) {
      public final val position: Vec3
      public final val normal: Vec3
      public final val point: Vec3?
      public final val fraction: Double?

      init {
         this.position = position
         this.normal = normal
         this.point = point
         this.fraction = fraction
      }

      public fun fractionAlong(from: Vec3, to: Vec3): Double {
         val delta: java.lang.Double = this.fraction
         if (this.fraction != null) {
            val it: Double = this.fraction.toDouble()
            val var4: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) delta else null
            if (var4 != null) {
               return RangesKt.coerceIn(var4.toDouble(), 0.0, 1.0)
            }
         }

         val var11: Vec3 = to.subtract(from)
         return if (var11.lengthSqr() > 1.0E-18) RangesKt.coerceIn(this.position.subtract(from).dot(var11) / var11.lengthSqr(), 0.0, 1.0) else 0.0
      }

      public operator fun component1(): Vec3 {
         return this.position
      }

      public operator fun component2(): Vec3 {
         return this.normal
      }

      public operator fun component3(): Vec3? {
         return this.point
      }

      public operator fun component4(): Double? {
         return this.fraction
      }

      public fun copy(position: Vec3 = this.position, normal: Vec3 = this.normal, point: Vec3? = this.point, fraction: Double? = this.fraction): com.atsuishio.superbwarfare.client.renderer.AircraftDebrisMotion.Contact {
         return AircraftDebrisMotion.Contact(position, normal, point, fraction)
      }

      public override fun toString(): String {
         return "Contact(position=${this.position}, normal=${this.normal}, point=${this.point}, fraction=${this.fraction})"
      }

      public override fun hashCode(): Int {
         return ((this.position.hashCode() * 31 + this.normal.hashCode()) * 31 + (if (this.point == null) 0 else this.point.hashCode())) * 31
            + (if (this.fraction == null) 0 else this.fraction.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftDebrisMotion.Contact) {
            return false
         } else {
            val var2: AircraftDebrisMotion.Contact = other as AircraftDebrisMotion.Contact
            if (!(this.position == (other as AircraftDebrisMotion.Contact).position)) {
               return false
            } else if (!(this.normal == var2.normal)) {
               return false
            } else if (!(this.point == var2.point)) {
               return false
            } else {
               return this.fraction == var2.fraction
            }
         }
      }
   }

   public fun interface Surface {
      public abstract fun below(from: Vec3, depth: Double): Double? {
      }
   }
}
