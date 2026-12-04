package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingImpactModel
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep.Contact
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingImpactModel.Damage
import com.atsuishio.superbwarfare.tools.OBB
import kotlin.jvm.functions.Function2
import net.minecraft.world.phys.Vec3
import org.joml.Vector3d

internal object AircraftTerrainMotionSolver {
   public const val MAX_GEAR_STEP_BLOCKS: Double = 1.0
   private const val SUPPORT_EPSILON: Double = 1.0E-6
   private const val ROLL_TOUCHDOWN_BLOCKS_PER_TICK: Double = 0.15
   private const val STEP_CLIMB_TOLERANCE_BLOCKS_PER_TICK: Double = 0.1
   private const val GEAR_WALL_STOP_BLOCKS_PER_TICK: Double = 0.25
   private const val GEAR_WALL_SPEED_RETENTION: Double = 0.5

   public fun acceptsGearContact(normal: Vec3, box: OBB): Boolean {
      if (normal.y <= 0.5) {
         return true
      } else {
         val up: Vector3d = box.getAxes()[1]
         return normal.x * up.x + normal.y * up.y + normal.z * up.z >= 0.7071067811865476
      }
   }

   public fun gearSupportReach(body: OBB, gear: OBB, direction: Vec3): Vec3 {
      val horizontal: Vec3 = Vec3(direction.x, 0.0, direction.z)
      if (horizontal.lengthSqr() < 1.0E-12) {
         val var6: Vec3 = Vec3.ZERO
         return var6
      } else {
         val unit: Vec3 = horizontal.normalize()
         val var10000: Vec3 = unit.scale(Math.max(0.0, gearSupportReach$leading(unit, body) - gearSupportReach$leading(unit, gear)) + 4.0E-6)
         return var10000
      }
   }

   public fun resolve(
      requested: Vec3,
      incoming: Vec3,
      previouslyGearSupported: Boolean = false,
      gearSupportReach: Vec3 = Vec3.ZERO,
      query: (Vec3, Vec3) -> com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Query
   ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result {
      val direct: AircraftTerrainMotionSolver.Result = this.sweep(requested, incoming, previouslyGearSupported, query)
      if (!direct.getComplete()) {
         return direct
      } else {
         val touchdown: Boolean = !previouslyGearSupported && direct.getGearGroundContact() && direct.getGearImpactSpeedBlocksPerTick() <= 0.15
         if (!previouslyGearSupported && !touchdown) {
            return direct
         } else if (!(requested.y > 0.1) && !(incoming.y > 0.1)) {
            val impact: AircraftTerrainMotionSolver.Result = if (touchdown) direct else null
            val horizontal: Vec3 = Vec3(requested.x, 0.0, requested.z)
            val climbing: Boolean = requested.y > 0.0 || incoming.y > 0.0
            val lowest: Double = if (requested.y > 0.0 || incoming.y > 0.0) direct.getMovement().y - 1.0E-6 else java.lang.Double.NEGATIVE_INFINITY
            if ((direct.getHorizontal() || !direct.getGearGroundContact() && !climbing) && horizontal.add(gearSupportReach).lengthSqr() > 1.0E-12) {
               val distance: Vec3 = Vec3(0.0, 1.000001, 0.0)
               val var10002: Vec3 = Vec3.ZERO
               val up: AircraftTerrainMotionSolver.Query = query.invoke(distance, var10002) as AircraftTerrainMotionSolver.Query
               val down: FixedWingContactSweep.Contact = up.getContact()
               if (up.getComplete() && (down == null || up.getGear() && down.getNormal().y > 0.5)) {
                  if (horizontal.lengthSqr() > 1.0E-12) {
                     val support: AircraftTerrainMotionSolver.Result = this.stepAt(horizontal, incoming, direct, distance, impact, query)
                     if (support != null) {
                        val contact: AircraftTerrainMotionSolver.Result = if (support.getMovement().y >= lowest) support else null
                        if (contact != null) {
                           return contact
                        }
                     }
                  }

                  val var23: AircraftTerrainMotionSolver.Result = this.aheadStep(horizontal, incoming, direct, distance, gearSupportReach, impact, query)
                  if (var23 != null) {
                     val var25: AircraftTerrainMotionSolver.Result = if (var23.getMovement().y >= lowest) var23 else null
                     if (var25 != null) {
                        return var25
                     }
                  }
               }
            }

            if (previouslyGearSupported && !climbing) {
               if (!direct.getBodyContact() && !direct.getHorizontal() && (!direct.getGearGroundContact() || horizontal.lengthSqr() > 1.0E-12)) {
                  val var21: Double = 1.000001 + direct.getMovement().y
                  if (var21 > 1.0E-6) {
                     val var22: Vec3 = Vec3(0.0, -var21, 0.0)
                     val var24: AircraftTerrainMotionSolver.Query = query.invoke(var22, direct.getMovement()) as AircraftTerrainMotionSolver.Query
                     val var26: FixedWingContactSweep.Contact = var24.getContact()
                     if (var24.getComplete() && var24.getGear() && var26 != null && var26.getNormal().y > 0.5 && var26.getPenetrationDepth() <= 1.0E-6) {
                        val followed: Vec3 = direct.getMovement().add(var22.scale(var26.getFraction()))
                        return supported$default(this, followed, direct.getVelocity(), followed.y - direct.getMovement().y, false, null, false, 56, null)
                     }

                     if (direct.getGearGroundContact()) {
                        return AircraftTerrainMotionSolver.Result.copy$default(
                           direct, null, null, false, false, false, false, false, 0.0, false, null, false, 0.0, 0.0, false, 15355, null
                        )
                     }
                  }
               }

               return direct
            } else {
               return direct
            }
         } else {
            return direct
         }
      }
   }

   private fun stepAt(
      horizontal: Vec3,
      incoming: Vec3,
      direct: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result,
      rise: Vec3,
      impact: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result?,
      query: (Vec3, Vec3) -> com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Query
   ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result? {
      val across: AircraftTerrainMotionSolver.Query = query.invoke(horizontal, rise) as AircraftTerrainMotionSolver.Query
      if (across.getComplete() && across.getContact() == null) {
         val down: Vec3 = Vec3(0.0, -2.000002, 0.0)
         val var10002: Vec3 = rise.add(horizontal)
         val support: AircraftTerrainMotionSolver.Query = query.invoke(down, var10002) as AircraftTerrainMotionSolver.Query
         val var10000: FixedWingContactSweep.Contact = support.getContact()
         if (var10000 == null) {
            return null
         } else if (support.getComplete() && support.getGear() && !(var10000.getNormal().y <= 0.5) && !(var10000.getPenetrationDepth() > 1.0E-6)) {
            val height: Double = rise.y + down.y * var10000.getFraction()
            if (!(-1.000001 <= height) || !(height <= 1.000001)) {
               return null
            } else {
               val stepped: Vec3 = Vec3(horizontal.x, height, horizontal.z)
               return this.supported(stepped, incoming, stepped.y - direct.getMovement().y, direct.getHorizontal() || height > 1.0E-6, impact, true)
            }
         } else {
            return null
         }
      } else {
         return null
      }
   }

   private fun aheadStep(
      horizontal: Vec3,
      incoming: Vec3,
      direct: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result,
      rise: Vec3,
      gearSupportReach: Vec3,
      impact: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result?,
      query: (Vec3, Vec3) -> com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Query
   ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result? {
      if (gearSupportReach.lengthSqr() <= 1.0E-12) {
         return null
      } else {
         val supportDestination: Vec3 = horizontal.add(gearSupportReach)
         val across: AircraftTerrainMotionSolver.Query = query.invoke(supportDestination, rise) as AircraftTerrainMotionSolver.Query
         if (!direct.getBodyContact() && direct.getHorizontal() && across.getComplete() && across.getContact() != null && !across.getGear()) {
            val var10005: Vec3 = supportDestination.scale(across.getContact().getFraction())
            val destination: AircraftTerrainMotionSolver.Result = this.partialStepImpact(horizontal, incoming, direct, rise, var10005, query)
            if (destination != null) {
               return destination
            }
         }

         if (across.getComplete() && across.getContact() == null) {
            val var19: Vec3 = rise.add(supportDestination)
            val down: Vec3 = Vec3(0.0, -2.000002, 0.0)
            val support: AircraftTerrainMotionSolver.Query = query.invoke(down, var19) as AircraftTerrainMotionSolver.Query
            val var10000: FixedWingContactSweep.Contact = support.getContact()
            if (var10000 == null) {
               return null
            } else if (support.getComplete() && support.getGear() && !(var10000.getNormal().y <= 0.5) && !(var10000.getPenetrationDepth() > 1.0E-6)) {
               val height: Double = var19.y + down.y * var10000.getFraction()
               val stepped: Vec3 = Vec3(horizontal.x, height, horizontal.z)
               val var10001: Vec3 = Vec3(0.0, height - rise.y, 0.0)
               val var10002: Vec3 = rise.add(horizontal)
               val actualDescent: AircraftTerrainMotionSolver.Query = query.invoke(var10001, var10002) as AircraftTerrainMotionSolver.Query
               val actualContact: FixedWingContactSweep.Contact = actualDescent.getContact()
               return if (-1.0 <= height
                     && height <= 1.000001
                     && actualDescent.getComplete()
                     && (actualContact == null || actualDescent.getGear() && actualContact.getNormal().y > 0.5 && actualContact.getFraction() >= 0.999999))
                  this.supported(stepped, incoming, stepped.y - direct.getMovement().y, direct.getHorizontal() || height > 1.0E-6, impact, true)
                  else
                  null
            } else {
               return null
            }
         } else {
            return null
         }
      }
   }

   private fun partialStepImpact(
      horizontal: Vec3,
      incoming: Vec3,
      direct: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result,
      rise: Vec3,
      raisedContact: Vec3,
      query: (Vec3, Vec3) -> com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Query
   ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result? {
      val down: Vec3 = Vec3(0.0, -2.000002, 0.0)
      var var10000: java.lang.Double = partialStepImpact$supportHeight(query, down, rise, raisedContact)
      if (var10000 == null) {
         return null
      } else {
         val height: Double = var10000
         val stepped: AircraftTerrainMotionSolver.Result = this.sweep(horizontal, incoming, true, AircraftTerrainMotionSolver::partialStepImpact$lambda$7)
         if (stepped.getComplete()
            && (stepped.getBodyContact() || !(stepped.getMovement().subtract(horizontal).lengthSqr() > 1.0E-12))
            && !(stepped.getMovement().dot(horizontal) <= direct.getMovement().dot(horizontal) + 1.0E-6)) {
            var10000 = partialStepImpact$supportHeight(query, down, rise, stepped.getMovement())
            if (var10000 != null) {
               if (Math.abs(var10000 - height) > 1.0E-6) {
                  return null
               } else {
                  val var10001: Vec3 = stepped.getMovement().add(0.0, height, 0.0)
                  return AircraftTerrainMotionSolver.Result.copy$default(
                     stepped,
                     var10001,
                     Vec3(stepped.getVelocity().x, 0.0, stepped.getVelocity().z),
                     true,
                     false,
                     true,
                     false,
                     true,
                     0.0,
                     false,
                     null,
                     true,
                     0.0,
                     height - direct.getMovement().y,
                     true,
                     936,
                     null
                  )
               }
            } else {
               return null
            }
         } else {
            return null
         }
      }
   }

   private fun supported(
      movement: Vec3,
      incoming: Vec3,
      adjustment: Double,
      stepped: Boolean = false,
      impact: com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result? = null,
      climb: Boolean = false
   ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result {
      var var10000: AircraftTerrainMotionSolver.Result
      var var10003: Vec3
      var var10011: FixedWingImpactModel.Damage
      run label20@{
         var10000 = new AircraftTerrainMotionSolver.Result
         var10003 = Vec3(incoming.x, if (climb) Math.max(0.0, incoming.y) else 0.0, incoming.z)
         if (impact != null) {
            var10011 = impact.getDamage()
            if (var10011 != null) {
               return@label20
            }
         }

         var10011 = FixedWingImpactModel.Damage(0.0, false)
      }

      var10000./* $VF: Unable to resugar constructor */<init>(
         movement,
         var10003,
         true,
         false,
         true,
         false,
         true,
         0.0,
         true,
         var10011,
         true,
         if (impact != null) impact.getGearImpactSpeedBlocksPerTick() else 0.0,
         adjustment,
         stepped
      )
      return var10000
   }

   private fun sweep(
      requested: Vec3,
      incoming: Vec3,
      groundRoll: Boolean,
      query: (Vec3, Vec3) -> com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Query
   ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result {
      var velocity: Vec3 = incoming
      var admitted: Vec3 = Vec3.ZERO
      var remaining: Vec3 = requested
      var below: Boolean = false
      var horizontal: Boolean = false
      var vertical: Boolean = false
      var bodyContact: Boolean = false
      var gearContact: Boolean = false
      var gearGroundContact: Boolean = false
      var gearImpactSpeedBlocksPerTick: Double = 0.0
      var gearStrikeSpeedSquared: Double = 0.0
      var normalSpeedSquared: Double = 0.0
      var complete: Boolean = true

      for (int iteration = 0; iteration < 4; iteration++) {
         val sample: AircraftTerrainMotionSolver.Query = query.invoke(remaining, admitted) as AircraftTerrainMotionSolver.Query
         if (!sample.getComplete()) {
            complete = false
            break
         }

         val damage: FixedWingContactSweep.Contact = sample.getContact()
         if (damage == null) {
            admitted = admitted.add(remaining)
            break
         }

         val sink: Vec3 = damage.getNormal()
         val into: Double = remaining.dot(sink)
         if (damage.getInitiallyOverlapping() && damage.getPenetrationDepth() > 1.0E-7) {
            admitted = admitted.add(sink.scale(RangesKt.coerceAtMost(damage.getPenetrationDepth() + 1.0E-7, 0.5)))
         }

         admitted = admitted.add(remaining.scale(damage.getFraction()))
         remaining = remaining.scale(1.0 - damage.getFraction())
         if (into < 0.0) {
            remaining = remaining.subtract(sink.scale(remaining.dot(sink)))
         }

         val wheelFace: Boolean = sample.getGear() && Math.abs(sink.y) <= 0.5
         val velocityInto: Double = velocity.dot(sink)
         if (velocityInto < 0.0) {
            velocity = velocity.subtract(sink.scale(velocityInto - (if (wheelFace && -velocityInto > 0.25) velocityInto * 0.5 else 0.0)))
         }

         below = below || sink.y > 0.5
         horizontal = horizontal || Math.abs(sink.x) > 0.5 || Math.abs(sink.z) > 0.5
         vertical = vertical || Math.abs(sink.y) > 0.5
         if (sample.getGear()) {
            gearContact = true
            if (sink.y > 0.5) {
               gearGroundContact = true
               gearImpactSpeedBlocksPerTick = Math.max(gearImpactSpeedBlocksPerTick, Math.max(0.0, -incoming.dot(sink)))
            } else {
               val var36: Double = Math.max(0.0, -incoming.dot(sink)) * 20.0
               gearStrikeSpeedSquared = Math.max(gearStrikeSpeedSquared, var36 * var36)
            }
         } else {
            bodyContact = true
            val var37: Double = Math.max(0.0, -incoming.dot(sink)) * 20.0
            normalSpeedSquared = Math.max(normalSpeedSquared, var37 * var37)
         }

         if (remaining.lengthSqr() < 1.0E-14 && damage.getPenetrationDepth() <= 1.0E-7) {
            break
         }
      }

      val var32: Double = incoming.lengthSqr() * 400.0
      var var33: FixedWingImpactModel.Damage = FixedWingImpactModel.Damage(0.0, false)
      if (bodyContact) {
         var33 = FixedWingImpactModel.INSTANCE.evaluate(RangesKt.coerceAtMost(normalSpeedSquared, var32), var32, false, groundRoll || gearGroundContact)
      }

      if (gearGroundContact) {
         var33 = FixedWingImpactModel.INSTANCE
            .strongest(
               var33,
               FixedWingImpactModel.evaluate$default(
                  FixedWingImpactModel.INSTANCE,
                  RangesKt.coerceAtMost(gearImpactSpeedBlocksPerTick * 20.0 * (gearImpactSpeedBlocksPerTick * 20.0), var32),
                  var32,
                  true,
                  false,
                  8,
                  null
               )
            )
      }

      if (gearStrikeSpeedSquared > 0.0) {
         var33 = FixedWingImpactModel.INSTANCE.strongest(var33, FixedWingImpactModel.INSTANCE.gearStrike(RangesKt.coerceAtMost(gearStrikeSpeedSquared, var32)))
      }

      val var35: Vec3 = if (complete) velocity else Vec3.ZERO
      return AircraftTerrainMotionSolver.Result(
         admitted,
         var35,
         below,
         horizontal,
         vertical,
         bodyContact,
         gearContact,
         normalSpeedSquared,
         complete,
         var33,
         gearGroundContact,
         gearImpactSpeedBlocksPerTick,
         0.0,
         false,
         12288,
         null
      )
   }

   @JvmStatic
   fun `gearSupportReach$leading`(unit: Vec3, box: OBB): Double {
      val axes: Array<Vector3d> = box.getAxes()
      val extents: DoubleArray = new double[]{box.extents().x, box.extents().y, box.extents().z}
      val var10000: Double = box.center.x * unit.x + box.center.z * unit.z
      val var17: java.lang.Iterable = ArraysKt.getIndices(axes) as java.lang.Iterable
      var var5: Double = 0.0
      val var7: java.util.Iterator = var17.iterator()

      while (var7.hasNext()) {
         val var8: Int = (var7 as IntIterator).nextInt()
         var5 += Math.abs(axes[var8].x * unit.x + axes[var8].z * unit.z) * extents[var8]
      }

      return var10000 + var5
   }

   @JvmStatic
   fun `partialStepImpact$supportHeight`(`$query`: (Vec3?, Vec3?) -> AircraftTerrainMotionSolver.Query, down: Vec3, `$rise`: Vec3, destination: Vec3): java.lang.Double {
      val var10002: Vec3 = `$rise`.add(destination.x, 0.0, destination.z)
      val sample: AircraftTerrainMotionSolver.Query = `$query`.invoke(down, var10002) as AircraftTerrainMotionSolver.Query
      val var10000: FixedWingContactSweep.Contact = sample.getContact()
      if (var10000 == null) {
         return null
      } else if (sample.getComplete() && sample.getGear() && !(var10000.getNormal().y <= 0.5) && !(var10000.getPenetrationDepth() > 1.0E-6)) {
         val var6: java.lang.Double = `$rise`.y + down.y * var10000.getFraction()
         val it: Double = var6.toDouble()
         return if (it > 1.0E-6 && it <= 1.000001) var6 else null
      } else {
         return null
      }
   }

   @JvmStatic
   fun `partialStepImpact$lambda$7`(`$query`: Function2, `$offset`: Vec3, movement: Vec3, admitted: Vec3): AircraftTerrainMotionSolver.Query {
      val var10002: Vec3 = `$offset`.add(admitted)
      return `$query`.invoke(movement, var10002) as AircraftTerrainMotionSolver.Query
   }

   public data class Query(contact: Contact?, gear: Boolean, complete: Boolean) {
      public final val contact: Contact?
      public final val gear: Boolean
      public final val complete: Boolean

      init {
         this.contact = contact
         this.gear = gear
         this.complete = complete
      }

      public operator fun component1(): Contact? {
         return this.contact
      }

      public operator fun component2(): Boolean {
         return this.gear
      }

      public operator fun component3(): Boolean {
         return this.complete
      }

      public fun copy(contact: Contact? = this.contact, gear: Boolean = this.gear, complete: Boolean = this.complete): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Query {
         return AircraftTerrainMotionSolver.Query(contact, gear, complete)
      }

      public override fun toString(): String {
         return "Query(contact=${this.contact}, gear=${this.gear}, complete=${this.complete})"
      }

      public override fun hashCode(): Int {
         return ((if (this.contact == null) 0 else this.contact.hashCode()) * 31 + java.lang.Boolean.hashCode(this.gear)) * 31
            + java.lang.Boolean.hashCode(this.complete)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftTerrainMotionSolver.Query) {
            return false
         } else {
            val var2: AircraftTerrainMotionSolver.Query = other as AircraftTerrainMotionSolver.Query
            if (!(this.contact == (other as AircraftTerrainMotionSolver.Query).contact)) {
               return false
            } else if (this.gear != var2.gear) {
               return false
            } else {
               return this.complete == var2.complete
            }
         }
      }
   }

   public data class Result(movement: Vec3,
      velocity: Vec3,
      below: Boolean,
      horizontal: Boolean,
      vertical: Boolean,
      bodyContact: Boolean,
      gearContact: Boolean,
      normalSpeedSquared: Double,
      complete: Boolean,
      damage: Damage,
      gearGroundContact: Boolean,
      gearImpactSpeedBlocksPerTick: Double,
      supportAdjustmentBlocks: Double = 0.0,
      gearStepUsed: Boolean = false
   ) {
      public final val movement: Vec3
      public final val velocity: Vec3
      public final val below: Boolean
      public final val horizontal: Boolean
      public final val vertical: Boolean
      public final val bodyContact: Boolean
      public final val gearContact: Boolean
      public final val normalSpeedSquared: Double
      public final val complete: Boolean
      public final val damage: Damage
      public final val gearGroundContact: Boolean
      public final val gearImpactSpeedBlocksPerTick: Double
      public final val supportAdjustmentBlocks: Double
      public final val gearStepUsed: Boolean

      init {
         this.movement = movement
         this.velocity = velocity
         this.below = below
         this.horizontal = horizontal
         this.vertical = vertical
         this.bodyContact = bodyContact
         this.gearContact = gearContact
         this.normalSpeedSquared = normalSpeedSquared
         this.complete = complete
         this.damage = damage
         this.gearGroundContact = gearGroundContact
         this.gearImpactSpeedBlocksPerTick = gearImpactSpeedBlocksPerTick
         this.supportAdjustmentBlocks = supportAdjustmentBlocks
         this.gearStepUsed = gearStepUsed
      }

      public operator fun component1(): Vec3 {
         return this.movement
      }

      public operator fun component2(): Vec3 {
         return this.velocity
      }

      public operator fun component3(): Boolean {
         return this.below
      }

      public operator fun component4(): Boolean {
         return this.horizontal
      }

      public operator fun component5(): Boolean {
         return this.vertical
      }

      public operator fun component6(): Boolean {
         return this.bodyContact
      }

      public operator fun component7(): Boolean {
         return this.gearContact
      }

      public operator fun component8(): Double {
         return this.normalSpeedSquared
      }

      public operator fun component9(): Boolean {
         return this.complete
      }

      public operator fun component10(): Damage {
         return this.damage
      }

      public operator fun component11(): Boolean {
         return this.gearGroundContact
      }

      public operator fun component12(): Double {
         return this.gearImpactSpeedBlocksPerTick
      }

      public operator fun component13(): Double {
         return this.supportAdjustmentBlocks
      }

      public operator fun component14(): Boolean {
         return this.gearStepUsed
      }

      public fun copy(
         movement: Vec3 = this.movement,
         velocity: Vec3 = this.velocity,
         below: Boolean = this.below,
         horizontal: Boolean = this.horizontal,
         vertical: Boolean = this.vertical,
         bodyContact: Boolean = this.bodyContact,
         gearContact: Boolean = this.gearContact,
         normalSpeedSquared: Double = this.normalSpeedSquared,
         complete: Boolean = this.complete,
         damage: Damage = this.damage,
         gearGroundContact: Boolean = this.gearGroundContact,
         gearImpactSpeedBlocksPerTick: Double = this.gearImpactSpeedBlocksPerTick,
         supportAdjustmentBlocks: Double = this.supportAdjustmentBlocks,
         gearStepUsed: Boolean = this.gearStepUsed
      ): com.atsuishio.superbwarfare.entity.vehicle.base.AircraftTerrainMotionSolver.Result {
         return AircraftTerrainMotionSolver.Result(
            movement,
            velocity,
            below,
            horizontal,
            vertical,
            bodyContact,
            gearContact,
            normalSpeedSquared,
            complete,
            damage,
            gearGroundContact,
            gearImpactSpeedBlocksPerTick,
            supportAdjustmentBlocks,
            gearStepUsed
         )
      }

      public override fun toString(): String {
         return "Result(movement=${this.movement}, velocity=${this.velocity}, below=${this.below}, horizontal=${this.horizontal}, vertical=${this.vertical}, bodyContact=${this.bodyContact}, gearContact=${this.gearContact}, normalSpeedSquared=${this.normalSpeedSquared}, complete=${this.complete}, damage=${this.damage}, gearGroundContact=${this.gearGroundContact}, gearImpactSpeedBlocksPerTick=${this.gearImpactSpeedBlocksPerTick}, supportAdjustmentBlocks=${this.supportAdjustmentBlocks}, gearStepUsed=${this.gearStepUsed})"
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
                                                                                 (
                                                                                          (
                                                                                                   (
                                                                                                            (
                                                                                                                     this.movement.hashCode() * 31
                                                                                                                        + this.velocity.hashCode()
                                                                                                                  )
                                                                                                                  * 31
                                                                                                               + java.lang.Boolean.hashCode(this.below)
                                                                                                         )
                                                                                                         * 31
                                                                                                      + java.lang.Boolean.hashCode(this.horizontal)
                                                                                                )
                                                                                                * 31
                                                                                             + java.lang.Boolean.hashCode(this.vertical)
                                                                                       )
                                                                                       * 31
                                                                                    + java.lang.Boolean.hashCode(this.bodyContact)
                                                                              )
                                                                              * 31
                                                                           + java.lang.Boolean.hashCode(this.gearContact)
                                                                     )
                                                                     * 31
                                                                  + java.lang.Double.hashCode(this.normalSpeedSquared)
                                                            )
                                                            * 31
                                                         + java.lang.Boolean.hashCode(this.complete)
                                                   )
                                                   * 31
                                                + this.damage.hashCode()
                                          )
                                          * 31
                                       + java.lang.Boolean.hashCode(this.gearGroundContact)
                                 )
                                 * 31
                              + java.lang.Double.hashCode(this.gearImpactSpeedBlocksPerTick)
                        )
                        * 31
                     + java.lang.Double.hashCode(this.supportAdjustmentBlocks)
               )
               * 31
            + java.lang.Boolean.hashCode(this.gearStepUsed)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftTerrainMotionSolver.Result) {
            return false
         } else {
            val var2: AircraftTerrainMotionSolver.Result = other as AircraftTerrainMotionSolver.Result
            if (!(this.movement == (other as AircraftTerrainMotionSolver.Result).movement)) {
               return false
            } else if (!(this.velocity == var2.velocity)) {
               return false
            } else if (this.below != var2.below) {
               return false
            } else if (this.horizontal != var2.horizontal) {
               return false
            } else if (this.vertical != var2.vertical) {
               return false
            } else if (this.bodyContact != var2.bodyContact) {
               return false
            } else if (this.gearContact != var2.gearContact) {
               return false
            } else if (java.lang.Double.compare(this.normalSpeedSquared, var2.normalSpeedSquared) != 0) {
               return false
            } else if (this.complete != var2.complete) {
               return false
            } else if (!(this.damage == var2.damage)) {
               return false
            } else if (this.gearGroundContact != var2.gearGroundContact) {
               return false
            } else if (java.lang.Double.compare(this.gearImpactSpeedBlocksPerTick, var2.gearImpactSpeedBlocksPerTick) != 0) {
               return false
            } else if (java.lang.Double.compare(this.supportAdjustmentBlocks, var2.supportAdjustmentBlocks) != 0) {
               return false
            } else {
               return this.gearStepUsed == var2.gearStepUsed
            }
         }
      }
   }
}
