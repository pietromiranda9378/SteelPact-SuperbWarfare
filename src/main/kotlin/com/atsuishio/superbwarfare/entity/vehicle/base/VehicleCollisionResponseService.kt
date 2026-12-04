package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionPart
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy
import com.atsuishio.superbwarfare.api.vehicle.deck.DeckSurfaceEntity
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntityContacts.Impact
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleImpactModel.Zone
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleMotionUtils
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModSounds
import java.util.HashMap
import kotlin.jvm.functions.Function1
import net.minecraft.core.RegistryAccess
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3

internal class VehicleCollisionResponseService(vehicle: VehicleEntity) {
   private final val vehicle: VehicleEntity
   private final val resolvedTick: HashMap<Int, Long>
   private final val lastHit: HashMap<Int, Pair<Long, Double>>

   public final var contactTick: Long
      private set

   public final var movedTick: Long
      private set

   init {
      this.vehicle = vehicle
      this.resolvedTick = new HashMap<>()
      this.lastHit = new HashMap<>()
      this.contactTick = java.lang.Long.MIN_VALUE
      this.movedTick = java.lang.Long.MIN_VALUE
   }

   public fun touchedVehicleThisTick(): Boolean {
      return this.contactTick == this.vehicle.level().getGameTime()
   }

   public fun tick() {
      if (!this.vehicle.level().isClientSide && !this.vehicle.isRemoved() && !this.vehicle.noPhysics && this.vehicle.getVehicle() == null) {
         if (this.vehicle.getVehicleType() != VehicleType.DRONE) {
            if (this.vehicle !is DeckSurfaceEntity) {
               if (this.vehicle.getDeltaMovement().lengthSqr() > 1.0E-6 || this.vehicle.tickCount % 4 == 0) {
                  val gameTime: Long = this.vehicle.level().getGameTime()
                  if (this.vehicle.tickCount % 100 == 0) {
                     this.prune(gameTime)
                  }

                  val bounds: AABB = VehicleMotionUtils.INSTANCE.calculateCombinedAABBOptimized(this.vehicle)
                  val candidates: java.util.List = this.vehicle
                     .level()
                     .getEntitiesOfClass(
                        VehicleEntity.class,
                        bounds.expandTowards(this.vehicle.getDeltaMovement()).inflate(12.0),
                        VehicleCollisionResponseService::tick$lambda$1
                     )
                  if (!candidates.isEmpty()) {
                     var own: Any = null

                     for (VehicleEntity other : candidates) {
                        if (this.vehicle.isRemoved() || !this.vehicle.isAlive()) {
                           return
                        }

                        var var10000: java.lang.Long = this.resolvedTick.get(other.getId())
                        if (var10000 != null) {
                           if (var10000 == gameTime) {
                              continue
                           }
                        }

                        if (!other.isRemoved()) {
                           val var19: VehicleMotionUtils = VehicleMotionUtils.INSTANCE
                           if (var19.calculateCombinedAABBOptimized(other)
                              .expandTowards(other.getDeltaMovement())
                              .intersects(bounds.expandTowards(this.vehicle.getDeltaMovement()).inflate(0.05))) {
                              var10000 = (java.lang.Long)own
                              if (own == null) {
                                 val relative: java.util.List = VehicleEntityContacts.INSTANCE.parts(this.vehicle)
                                 own = relative
                                 var10000 = relative
                              }

                              if (var10000.isEmpty()) {
                                 return
                              }

                              val otherMotion: Vec3 = if (other.getCollisionResponse$superbwarfare().movedTick == gameTime)
                                 Vec3.ZERO
                                 else
                                 other.getDeltaMovement()
                              val var17: Vec3 = this.vehicle.getDeltaMovement().subtract(otherMotion)
                              val var21: VehicleEntityContacts = VehicleEntityContacts.INSTANCE
                              val var10002: java.util.List = VehicleEntityContacts.INSTANCE.parts(other)
                              val var22: VehicleEntityContacts.Impact = var21.impact(var10000, var10002, var17)
                              if (var22 != null) {
                                 this.resolvedTick.put(other.getId(), gameTime)
                                 other.getCollisionResponse$superbwarfare().resolvedTick.put(this.vehicle.getId(), gameTime)
                                 this.resolve(other, var22, gameTime)
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public fun afterMove() {
      if (!this.vehicle.level().isClientSide) {
         this.movedTick = this.vehicle.level().getGameTime()
      }
   }

   private fun resolve(other: VehicleEntity, impact: Impact, gameTime: Long) {
      val ownAircraft: Boolean = Companion.isAircraft(this.vehicle)
      val otherAircraft: Boolean = Companion.isAircraft(other)
      var normal: Vec3 = impact.getNormal()
      var ownVelocity: Vec3 = this.vehicle.getDeltaMovement()
      var otherVelocity: Vec3 = other.getDeltaMovement()
      if (!ownAircraft && !otherAircraft) {
         val outcome: Vec3 = Vec3(normal.x, 0.0, normal.z)
         if (outcome.lengthSqr() >= 0.12249999999999998) {
            normal = outcome.normalize()
         } else {
            if (!(impact.getDepth() > 0.3)) {
               return
            }

            val previous: Vec3 = this.vehicle.position().subtract(other.position()).multiply(1.0, 0.0, 1.0)
            val var10000: Vec3
            if (previous.lengthSqr() > 1.0E-6) {
               var10000 = previous.normalize()
            } else {
               var10000 = if (this.vehicle.getId() < other.getId()) Vec3(1.0, 0.0, 0.0) else Vec3(-1.0, 0.0, 0.0)
            }

            normal = var10000
            ownVelocity = Vec3.ZERO
            otherVelocity = Vec3.ZERO
         }
      }

      if (this.solidTo(other)) {
         this.contactTick = gameTime
      }

      if (this.solidTo(this.vehicle)) {
         other.getCollisionResponse$superbwarfare().contactTick = gameTime
      }

      val var17: VehicleImpactModel = VehicleImpactModel.INSTANCE
      var var10003: Double = this.vehicle.getMass()
      val var10001: VehicleImpactModel.Body = VehicleImpactModel.Body(var10003, ownVelocity, ownAircraft, impact.getOwnZones())
      val var10004: Double = other.getMass()
      val var15: VehicleImpactModel.Outcome = var17.resolve(
         var10001, VehicleImpactModel.Body(var10004, otherVelocity, otherAircraft, impact.getOtherZones()), normal, impact.getDepth()
      )
      this.applyDelta(this.vehicle, var15.getDeltaA())
      this.applyDelta(other, var15.getDeltaB())
      if (var15.getDamages()) {
         val var16: Pair = this.lastHit.get(other.getId())
         if (var16 == null
            || gameTime - (var16.getFirst() as java.lang.Number).longValue() >= 10L
            || !(var15.getClosingSpeed() < (var16.getSecond() as java.lang.Number).doubleValue() * 1.5)) {
            this.lastHit.put(other.getId(), TuplesKt.to(gameTime, var15.getClosingSpeed()))
            other.getCollisionResponse$superbwarfare().lastHit.put(this.vehicle.getId(), TuplesKt.to(gameTime, var15.getClosingSpeed()))
            this.vehicle.level().playSound(null, this.vehicle, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, this.vehicle.getSoundSource(), 1.0F, 1.0F)
            val incoming: Vec3 = this.vehicle.getDeltaMovement().subtract(var15.getDeltaA())
            val otherIncoming: Vec3 = other.getDeltaMovement().subtract(var15.getDeltaB())
            val var20: VehicleEntity = this.vehicle
            var10003 = var15.getDamageA()
            val var23: Boolean = var15.getLethalA()
            var var10005: Boolean = var15.getShearA()
            var var10006: Boolean = var15.getProtectedA()
            var var10007: java.util.Set = impact.getOwnZones()
            this.damage(var20, other, var10003, var23, var10005, var10006, var10007, incoming)
            val var10002: VehicleEntity = this.vehicle
            var10003 = var15.getDamageB()
            val var24: Boolean = var15.getLethalB()
            var10005 = var15.getShearB()
            var10006 = var15.getProtectedB()
            var10007 = impact.getOtherZones()
            this.damage(other, var10002, var10003, var24, var10005, var10006, var10007, otherIncoming)
            val var18: Level = this.vehicle.level()
            if (EliteDiagnostics.isEnabled(var18)) {
               EliteDiagnostics.record(
                  this.vehicle,
                  "vehicle_impact",
                  "HIT",
                  "other",
                  other.getStringUUID(),
                  "closing_blocks_per_tick",
                  var15.getClosingSpeed(),
                  "mass",
                  this.vehicle.getMass(),
                  "other_mass",
                  other.getMass(),
                  "damage_fraction",
                  var15.getDamageA(),
                  "other_damage_fraction",
                  var15.getDamageB(),
                  "zones",
                  CollectionsKt.joinToString$default(impact.getOwnZones(), null, null, null, 0, null, null, 63, null),
                  "other_zones",
                  CollectionsKt.joinToString$default(impact.getOtherZones(), null, null, null, 0, null, null, 63, null)
               )
            }
         }
      }
   }

   private fun damage(
      target: VehicleEntity,
      striker: VehicleEntity,
      fraction: Double,
      lethal: Boolean,
      shear: Boolean,
      protected: Boolean,
      zones: Set<Zone>,
      incoming: Vec3
   ) {
      if (!target.isWreck() && !target.isRemoved() && !(fraction <= 0.0)) {
         if (shear && !zones.contains(VehicleImpactModel.Zone.BODY)) {
            val source: Int = this.wingSide(target, striker)
            if (source != 0) {
               AircraftWreckBreakup.INSTANCE.detach(target, source, incoming)
            }
         }

         val var10000: RegistryAccess = target.level().registryAccess()
         val var10001: Entity = striker
         var var10002: Entity = striker.getLastDriver()
         if (var10002 == null) {
            var10002 = striker
         }

         val var13: DamageSource = ModDamageTypes.causeVehicleStrikeDamage(var10000, var10001, var10002)
         var amount: Float = (float)(target.getMaxHealth() * fraction)
         if (var7) {
            amount = Math.min(amount, target.getHealth() - 1.0F)
         }

         if (amount > 0.0F) {
            if (target.applyResolvedDamage(
                     ResolvedVehicleDamageRequest(var13, amount, ResolvedVehicleModulePolicy.SKIP_NATIVE, null, false, lethal, 24, null)
                  )
                  .getAccepted()
               && target.getHealth() <= 0.0F
               && Companion.isAircraft(target)) {
               AircraftWreckBreakup.INSTANCE.detach(target, 3, incoming)
            }
         }
      }
   }

   private fun wingSide(target: VehicleEntity, striker: VehicleEntity): Int {
      val var10000: AircraftCollisionSnapshot = target.getAircraftCollisionSnapshot(1.0F)
      if (var10000 == null) {
         return 0
      } else {
         val point: Vec3 = striker.position()
         var best: Int = 0
         var bestDistance: Double = java.lang.Double.POSITIVE_INFINITY

         for (AircraftCollisionPart part : var10000.getParts()) {
            if (part.getActive() && part.getWingSide() != 0) {
               val distance: Double = part.getWorldBounds().getCenter().distanceToSqr(point)
               if (distance < bestDistance) {
                  bestDistance = distance
                  best = part.getWingSide()
               }
            }
         }

         return best
      }
   }

   private fun applyDelta(target: VehicleEntity, delta: Vec3) {
      if (!(delta.lengthSqr() < 1.0E-10)) {
         val var10001: Vec3 = target.getDeltaMovement().add(delta)
         target.setDeltaMovement(var10001)
         target.hasImpulse = true
      }
   }

   private fun solidTo(partner: VehicleEntity): Boolean {
      return partner.canBeCollidedWith() || partner.usesAircraftPhysicalCollision$superbwarfare()
   }

   private fun prune(gameTime: Long) {
      this.resolvedTick.values().removeIf(VehicleCollisionResponseService::prune$lambda$4)
      this.lastHit.values().removeIf(VehicleCollisionResponseService::prune$lambda$6)
   }

   @JvmStatic
   fun `tick$lambda$0`(`this$0`: VehicleCollisionResponseService, other: VehicleEntity): Boolean {
      return other != `this$0`.vehicle
         && other.isAlive()
         && !other.noPhysics
         && other.getVehicle() == null
         && other.getVehicleType() != VehicleType.DRONE
         && other !is DeckSurfaceEntity
         && !`this$0`.vehicle.hasPassenger(other)
         && !other.hasPassenger(`this$0`.vehicle)
   }

   @JvmStatic
   fun `tick$lambda$1`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `prune$lambda$3`(`$gameTime`: Long, it: java.lang.Long): Boolean {
      return `$gameTime` - it > 2L
   }

   @JvmStatic
   fun `prune$lambda$4`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `prune$lambda$5`(`$gameTime`: Long, it: Pair): Boolean {
      return `$gameTime` - (it.getFirst() as java.lang.Number).longValue() > 10L
   }

   @JvmStatic
   fun `prune$lambda$6`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   public companion object {
      public const val QUERY_MARGIN: Double
      public const val FLAT_NORMAL_MIN: Double
      public const val DAMAGE_COOLDOWN: Long
      public const val MERGED_DEPTH: Double

      public fun isAircraft(vehicle: VehicleEntity): Boolean {
         return vehicle.getVehicleType() === VehicleType.AIRPLANE || vehicle.getVehicleType() === VehicleType.HELICOPTER
      }
   }
}
