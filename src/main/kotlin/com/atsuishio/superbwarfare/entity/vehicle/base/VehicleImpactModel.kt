package com.atsuishio.superbwarfare.entity.vehicle.base

import kotlin.enums.EnumEntries
import net.minecraft.world.phys.Vec3

internal object VehicleImpactModel {
   public const val RESTITUTION: Double = 0.15
   public const val HARMLESS_SPEED_MPS: Double = 3.0
   public const val GROUND_TOUGHNESS: Double = 150.0
   public const val AIRCRAFT_TOUGHNESS: Double = 100.0
   public const val HEAVY_CAP_MIN: Double = 0.3
   public const val WING_HULL_FACTOR: Double = 0.5
   public const val WING_SHEAR_FRACTION: Double = 0.4
   public const val GEAR_FACTOR: Double = 0.15
   public const val GEAR_CAP: Double = 0.5
   public const val MAX_GROUND_DELTA: Double = 1.0
   public const val MAX_AIRCRAFT_DELTA: Double = 2.5
   public const val SEPARATION_SPEED: Double = 0.1

   public fun resolve(
      a: com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Body,
      b: com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Body,
      normal: Vec3,
      overlapDepth: Double = 0.0
   ): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Outcome {
      val n: Vec3 = normal.normalize()
      val mA: Double = this.safeMass(a.getMass())
      val mB: Double = this.safeMass(b.getMass())
      val inverseSum: Double = 1.0 / mA + 1.0 / mB
      val closing: Double = -a.getVelocity().subtract(b.getVelocity()).dot(n)
      var impulse: Double = if (closing > 0.0) 1.15 * closing / inverseSum else 0.0
      if (overlapDepth > 0.0) {
         val speed: Double = Math.min(0.1, overlapDepth) - (Math.max(closing, 0.0) * 0.15 - Math.min(closing, 0.0))
         if (speed > 0.0) {
            impulse += speed / inverseSum
         }
      }

      impulse = Math.min(impulse, Math.min(this.cap(a.getAircraft()) * mA, this.cap(b.getAircraft()) * mB))
      val var46: Vec3 = if (impulse > 0.0) n.scale(impulse / mA) else Vec3.ZERO
      val deltaB: Vec3 = if (impulse > 0.0) n.scale(-impulse / mB) else Vec3.ZERO
      val var47: Double = Math.max(closing, 0.0) * 20.0 - 3.0
      if (var47 <= 0.0) {
         return VehicleImpactModel.Outcome(var46, deltaB, closing, 0.0, 0.0, false, false, false, false, false, false, 1536, null)
      } else {
         val rawA: Double = 0.5 * (mA * mB / (mA + mB)) * var47 * var47 * 0.9775 * (mB / (mA + mB)) / (this.toughness(a) * mA)
         val rawB: Double = 0.5 * (mA * mB / (mA + mB)) * var47 * var47 * 0.9775 * (mA / (mA + mB)) / (this.toughness(b) * mB)
         val capA: Double = this.heavyCap(mA, mB)
         val capB: Double = this.heavyCap(mB, mA)
         val var33: VehicleImpactModel.ZoneDamage = this.zoneDamage(a, Math.min(rawA, capA))
         val damageA: Double = var33.component1()
         val lethalA: Boolean = var33.component2()
         val shearA: Boolean = var33.component3()
         val var38: VehicleImpactModel.ZoneDamage = this.zoneDamage(b, Math.min(rawB, capB))
         val damageB: Double = var38.component1()
         val lethalB: Boolean = var38.component2()
         val shearB: Boolean = var38.component3()
         return VehicleImpactModel.Outcome(
            var46,
            deltaB,
            closing,
            damageA,
            damageB,
            lethalA && java.lang.Double.isInfinite(capA),
            lethalB && java.lang.Double.isInfinite(capB),
            shearA && java.lang.Double.isInfinite(capA),
            shearB && java.lang.Double.isInfinite(capB),
            !java.lang.Double.isInfinite(capA) && !java.lang.Double.isNaN(capA),
            !java.lang.Double.isInfinite(capB) && !java.lang.Double.isNaN(capB)
         )
      }
   }

   public fun heavyCap(own: Double, other: Double): Double {
      return if (other / own >= 0.5) java.lang.Double.POSITIVE_INFINITY else 0.3 + 0.7 * RangesKt.coerceIn((other / own - 0.1) / 0.4, 0.0, 1.0)
   }

   private fun zoneDamage(body: com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Body, raw: Double): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.ZoneDamage {
      if (!(raw <= 0.0) && !java.lang.Double.isInfinite(raw) && !java.lang.Double.isNaN(raw)) {
         val hull: java.util.Collection = body.getZones()
         val zones: java.util.Set = (if (hull.isEmpty()) SetsKt.setOf(VehicleImpactModel.Zone.BODY) else hull) as java.util.Set
         return if (zones.contains(VehicleImpactModel.Zone.BODY))
            VehicleImpactModel.ZoneDamage(raw, raw >= 1.0, false)
            else
            (
               if (zones.contains(VehicleImpactModel.Zone.WING))
                  VehicleImpactModel.ZoneDamage(raw * 0.5, raw * 0.5 >= 1.0, body.getAircraft() && raw >= 0.4)
                  else
                  VehicleImpactModel.ZoneDamage(Math.min(raw * 0.15, 0.5), false, false)
            )
      } else {
         return VehicleImpactModel.ZoneDamage(0.0, false, false)
      }
   }

   private fun toughness(body: com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Body): Double {
      return if (body.getAircraft()) 100.0 else 150.0
   }

   private fun safeMass(mass: Double): Double {
      return if (!java.lang.Double.isInfinite(mass) && !java.lang.Double.isNaN(mass) && mass > 0.0) RangesKt.coerceAtLeast(mass, 0.05) else 1.0
   }

   private fun cap(aircraft: Boolean): Double {
      return if (aircraft) 2.5 else 1.0
   }

   public data class Body(mass: Double,
      velocity: Vec3,
      aircraft: Boolean,
      zones: Set<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Zone> = SetsKt.setOf(VehicleImpactModel.Zone.BODY)
   ) {
      public final val mass: Double
      public final val velocity: Vec3
      public final val aircraft: Boolean
      public final val zones: Set<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Zone>

      init {
         this.mass = mass
         this.velocity = velocity
         this.aircraft = aircraft
         this.zones = zones
      }

      public operator fun component1(): Double {
         return this.mass
      }

      public operator fun component2(): Vec3 {
         return this.velocity
      }

      public operator fun component3(): Boolean {
         return this.aircraft
      }

      public operator fun component4(): Set<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Zone> {
         return this.zones
      }

      public fun copy(
         mass: Double = this.mass,
         velocity: Vec3 = this.velocity,
         aircraft: Boolean = this.aircraft,
         zones: Set<com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Zone> = this.zones
      ): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Body {
         return VehicleImpactModel.Body(mass, velocity, aircraft, zones)
      }

      public override fun toString(): String {
         return "Body(mass=${this.mass}, velocity=${this.velocity}, aircraft=${this.aircraft}, zones=${this.zones})"
      }

      public override fun hashCode(): Int {
         return ((java.lang.Double.hashCode(this.mass) * 31 + this.velocity.hashCode()) * 31 + java.lang.Boolean.hashCode(this.aircraft)) * 31
            + this.zones.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleImpactModel.Body) {
            return false
         } else {
            val var2: VehicleImpactModel.Body = other as VehicleImpactModel.Body
            if (java.lang.Double.compare(this.mass, (other as VehicleImpactModel.Body).mass) != 0) {
               return false
            } else if (!(this.velocity == var2.velocity)) {
               return false
            } else if (this.aircraft != var2.aircraft) {
               return false
            } else {
               return this.zones == var2.zones
            }
         }
      }
   }

   public data class Outcome(deltaA: Vec3,
      deltaB: Vec3,
      closingSpeed: Double,
      damageA: Double,
      damageB: Double,
      lethalA: Boolean,
      lethalB: Boolean,
      shearA: Boolean,
      shearB: Boolean,
      protectedA: Boolean = false,
      protectedB: Boolean = false
   ) {
      public final val deltaA: Vec3
      public final val deltaB: Vec3
      public final val closingSpeed: Double
      public final val damageA: Double
      public final val damageB: Double
      public final val lethalA: Boolean
      public final val lethalB: Boolean
      public final val shearA: Boolean
      public final val shearB: Boolean
      public final val protectedA: Boolean
      public final val protectedB: Boolean

      public final val damages: Boolean
         public final get() {
            return this.damageA > 0.0 || this.damageB > 0.0
         }


      init {
         this.deltaA = deltaA
         this.deltaB = deltaB
         this.closingSpeed = closingSpeed
         this.damageA = damageA
         this.damageB = damageB
         this.lethalA = lethalA
         this.lethalB = lethalB
         this.shearA = shearA
         this.shearB = shearB
         this.protectedA = protectedA
         this.protectedB = protectedB
      }

      public operator fun component1(): Vec3 {
         return this.deltaA
      }

      public operator fun component2(): Vec3 {
         return this.deltaB
      }

      public operator fun component3(): Double {
         return this.closingSpeed
      }

      public operator fun component4(): Double {
         return this.damageA
      }

      public operator fun component5(): Double {
         return this.damageB
      }

      public operator fun component6(): Boolean {
         return this.lethalA
      }

      public operator fun component7(): Boolean {
         return this.lethalB
      }

      public operator fun component8(): Boolean {
         return this.shearA
      }

      public operator fun component9(): Boolean {
         return this.shearB
      }

      public operator fun component10(): Boolean {
         return this.protectedA
      }

      public operator fun component11(): Boolean {
         return this.protectedB
      }

      public fun copy(
         deltaA: Vec3 = this.deltaA,
         deltaB: Vec3 = this.deltaB,
         closingSpeed: Double = this.closingSpeed,
         damageA: Double = this.damageA,
         damageB: Double = this.damageB,
         lethalA: Boolean = this.lethalA,
         lethalB: Boolean = this.lethalB,
         shearA: Boolean = this.shearA,
         shearB: Boolean = this.shearB,
         protectedA: Boolean = this.protectedA,
         protectedB: Boolean = this.protectedB
      ): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Outcome {
         return VehicleImpactModel.Outcome(deltaA, deltaB, closingSpeed, damageA, damageB, lethalA, lethalB, shearA, shearB, protectedA, protectedB)
      }

      public override fun toString(): String {
         return "Outcome(deltaA=${this.deltaA}, deltaB=${this.deltaB}, closingSpeed=${this.closingSpeed}, damageA=${this.damageA}, damageB=${this.damageB}, lethalA=${this.lethalA}, lethalB=${this.lethalB}, shearA=${this.shearA}, shearB=${this.shearB}, protectedA=${this.protectedA}, protectedB=${this.protectedB})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           (
                                    (
                                             (
                                                      (
                                                               (
                                                                        (
                                                                                 (this.deltaA.hashCode() * 31 + this.deltaB.hashCode()) * 31
                                                                                    + java.lang.Double.hashCode(this.closingSpeed)
                                                                              )
                                                                              * 31
                                                                           + java.lang.Double.hashCode(this.damageA)
                                                                     )
                                                                     * 31
                                                                  + java.lang.Double.hashCode(this.damageB)
                                                            )
                                                            * 31
                                                         + java.lang.Boolean.hashCode(this.lethalA)
                                                   )
                                                   * 31
                                                + java.lang.Boolean.hashCode(this.lethalB)
                                          )
                                          * 31
                                       + java.lang.Boolean.hashCode(this.shearA)
                                 )
                                 * 31
                              + java.lang.Boolean.hashCode(this.shearB)
                        )
                        * 31
                     + java.lang.Boolean.hashCode(this.protectedA)
               )
               * 31
            + java.lang.Boolean.hashCode(this.protectedB)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleImpactModel.Outcome) {
            return false
         } else {
            val var2: VehicleImpactModel.Outcome = other as VehicleImpactModel.Outcome
            if (!(this.deltaA == (other as VehicleImpactModel.Outcome).deltaA)) {
               return false
            } else if (!(this.deltaB == var2.deltaB)) {
               return false
            } else if (java.lang.Double.compare(this.closingSpeed, var2.closingSpeed) != 0) {
               return false
            } else if (java.lang.Double.compare(this.damageA, var2.damageA) != 0) {
               return false
            } else if (java.lang.Double.compare(this.damageB, var2.damageB) != 0) {
               return false
            } else if (this.lethalA != var2.lethalA) {
               return false
            } else if (this.lethalB != var2.lethalB) {
               return false
            } else if (this.shearA != var2.shearA) {
               return false
            } else if (this.shearB != var2.shearB) {
               return false
            } else if (this.protectedA != var2.protectedA) {
               return false
            } else {
               return this.protectedB == var2.protectedB
            }
         }
      }
   }

   public enum class Zone {
      BODY,
      WING,
      GEAR
      @JvmStatic
      fun getEntries(): EnumEntries<VehicleImpactModel.Zone> {
         return $ENTRIES;
      }
   }

   private data class ZoneDamage(fraction: Double, lethal: Boolean, shear: Boolean) {
      public final val fraction: Double
      public final val lethal: Boolean
      public final val shear: Boolean

      init {
         this.fraction = fraction
         this.lethal = lethal
         this.shear = shear
      }

      public operator fun component1(): Double {
         return this.fraction
      }

      public operator fun component2(): Boolean {
         return this.lethal
      }

      public operator fun component3(): Boolean {
         return this.shear
      }

      public fun copy(fraction: Double = this.fraction, lethal: Boolean = this.lethal, shear: Boolean = this.shear): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.ZoneDamage {
         return VehicleImpactModel.ZoneDamage(fraction, lethal, shear)
      }

      public override fun toString(): String {
         return "ZoneDamage(fraction=${this.fraction}, lethal=${this.lethal}, shear=${this.shear})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Double.hashCode(this.fraction) * 31 + java.lang.Boolean.hashCode(this.lethal)) * 31 + java.lang.Boolean.hashCode(this.shear)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleImpactModel.ZoneDamage) {
            return false
         } else {
            val var2: VehicleImpactModel.ZoneDamage = other as VehicleImpactModel.ZoneDamage
            if (java.lang.Double.compare(this.fraction, (other as VehicleImpactModel.ZoneDamage).fraction) != 0) {
               return false
            } else if (this.lethal != var2.lethal) {
               return false
            } else {
               return this.shear == var2.shear
            }
         }
      }
   }
}
