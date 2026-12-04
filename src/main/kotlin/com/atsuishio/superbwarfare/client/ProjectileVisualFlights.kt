package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.projectile.LoadedProjectileFlight
import com.atsuishio.superbwarfare.api.vehicle.weapon.prediction.NominalProjectileMotion
import java.util.LinkedHashMap
import java.util.LinkedHashSet
import java.util.UUID
import net.minecraft.world.phys.Vec3

internal class ProjectileVisualFlights {
   private final val active: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.ProjectileVisualFlights.Flight> = LinkedHashMap()
   private final val launches: LinkedHashSet<UUID> = LinkedHashSet()

   public fun contains(id: UUID): Boolean {
      return this.active.containsKey(id)
   }

   public fun room(transferred: Boolean): Boolean {
      return this.active.size() < 32768 && (transferred || this.launches.size() < 8192)
   }

   public fun reserveTransfer(canYield: (UUID) -> Boolean, end: (UUID) -> Unit): Boolean {
      if (this.room(true)) {
         return true
      } else {
         val var3: Int = Math.min(32, this.launches.size())

         for (int var4 = 0; var4 < var3; var4++) {
            val id: UUID = CollectionsKt.first(this.launches) as UUID
            this.launches.remove(id)
            if (canYield.invoke(id) as java.lang.Boolean) {
               this.active.remove(id)
               end.invoke(id)
               return true
            }

            this.launches.add(id)
         }

         return false
      }
   }

   public fun add(flight: com.atsuishio.superbwarfare.client.ProjectileVisualFlights.Flight) {
      if (!this.room(flight.getTransferred()) || this.active.putIfAbsent(flight.getId(), flight) != null) {
         throw IllegalStateException("Check failed.".toString())
      } else {
         if (!flight.getTransferred()) {
            this.launches.add(flight.getId())
         }
      }
   }

   public fun contact(id: UUID, point: Vec3): Boolean {
      val var10000: ProjectileVisualFlights.Flight = this.active.get(id)
      if (var10000 == null) {
         return false
      } else {
         var10000.setContact(point)
         return true
      }
   }

   public fun tick(
      floor: Int,
      gap: (Vec3, Vec3) -> Boolean,
      sweep: (UUID, Vec3, Vec3, Int, Boolean) -> Unit,
      advance: (UUID, Vec3, Vec3, Vec3) -> Unit,
      end: (UUID) -> Unit
   ) {
      val floorY: Double = floor
      val iterator: java.util.Iterator = this.active.values().iterator()

      while (iterator.hasNext()) {
         var f: ProjectileVisualFlights.Flight
         var var10000: LoadedProjectileFlight = (LoadedProjectileFlight)iterator.next()
         f = var10000 as ProjectileVisualFlights.Flight
         val previous: Vec3 = (var10000 as ProjectileVisualFlights.Flight).getPosition()
         label74:
         if (!(previous.y < floorY)) {
            if (f.getContact() != null) {
               var10000 = f.getContact()
               if (((Vec3)var10000).y < floorY) {
                  break label74
               }
            }

            var displayedVelocity: Vec3 = f.getVelocity()
            if (f.getContact() == null) {
               val startVelocity: Vec3 = f.getVelocity()
               val motion: Vec3 = f.displacement()
               val next: Vec3 = previous.add(motion)
               var10000 = LoadedProjectileFlight.INSTANCE
               val floorPoint: Vec3 = var10000.floorPoint(previous, next, floor)
               if (f.getMayExtend()) {
                  var var10002: Vec3 = floorPoint
                  if (floorPoint == null) {
                     var10002 = next
                  }

                  if (gap.invoke(previous, var10002) as java.lang.Boolean) {
                     f.setRemaining(12000)
                     f.setMayExtend(false)
                  }
               }

               if (f.getTerrain()) {
                  val var10001: UUID = f.getId()
                  var var10003: Vec3 = floorPoint
                  if (floorPoint == null) {
                     var10003 = next
                  }

                  sweep.invoke(var10001, previous, var10003, f.getRemaining(), f.getFast())
               }

               var var19: Vec3 = f.getContact()
               if (var19 == null) {
                  var19 = floorPoint
                  if (floorPoint == null) {
                     var19 = next
                  }
               }

               f.setPosition(var19)
               if (floorPoint != null) {
                  f.setRemaining(1)
               }

               f.setVelocity(
                  if (f.getFast())
                     NominalProjectileMotion.afterFastThrowableAirStep(f.getVelocity(), f.getGravity())
                     else
                     NominalProjectileMotion.afterStep(f.getVelocity(), f.getGravity())
               )
               val var18: Vec3
               if (motion === startVelocity) {
                  var18 = f.getVelocity()
               } else {
                  var18 = f.getVelocity().add(motion.subtract(startVelocity))
               }

               displayedVelocity = var18
            } else {
               val var20: Vec3 = f.getContact()
               f.setPosition(var20)
            }

            advance.invoke(f.getId(), previous, f.getPosition(), displayedVelocity)
            f.setRemaining(f.getRemaining() + -1)
            if (f.getRemaining() > 0 && f.getContact() == null) {
               continue
            }

            iterator.remove()
            if (!f.getTransferred()) {
               this.launches.remove(f.getId())
            }

            end.invoke(f.getId())
            continue
         }

         iterator.remove()
         if (!f.getTransferred()) {
            this.launches.remove(f.getId())
         }

         end.invoke(f.getId())
      }
   }

   public fun clear() {
      this.active.clear()
      this.launches.clear()
   }

   public companion object {
      private final val REJOIN: DoubleArray
      public const val MAX_FLIGHTS: Int
      public const val MAX_LAUNCHES: Int
   }

   public class Flight(id: UUID,
      seed: ProjectileVisualSeed,
      fast: Boolean,
      gravity: Double,
      remaining: Int,
      terrain: Boolean,
      transferred: Boolean,
      mayExtend: Boolean = false
   ) {
      public final val id: UUID
      public final val fast: Boolean
      public final val gravity: Double

      public final var remaining: Int
         internal set

      public final val terrain: Boolean
      public final val transferred: Boolean

      public final var mayExtend: Boolean
         internal set

      public final var position: Vec3
         internal set

      public final var velocity: Vec3
         internal set

      public final var contact: Vec3?
         internal set

      private final var offset: Vec3?
      private final var rejoinStep: Int

      init {
         this.id = id
         this.fast = fast
         this.gravity = gravity
         this.remaining = remaining
         this.terrain = terrain
         this.transferred = transferred
         this.mayExtend = mayExtend
         this.position = seed.getPosition()
         this.velocity = seed.getVelocity()
         val var10001: Vec3
         if (!this.transferred) {
            var10001 = null
         } else {
            val dx: Double = seed.getPosition().x - seed.getPrevious().x - this.velocity.x
            val dy: Double = seed.getPosition().y - seed.getPrevious().y - this.velocity.y
            val dz: Double = seed.getPosition().z - seed.getPrevious().z - this.velocity.z
            val tolerance: Double = Math.max(0.001, Math.max(Math.abs(this.gravity) * 1.01, this.velocity.length() * 0.01))
            var10001 = if (dx * dx + dy * dy + dz * dz <= tolerance * tolerance) null else Vec3(dx, dy, dz)
         }

         this.offset = var10001
      }

      public fun displacement(): Vec3 {
         if (this.offset == null) {
            return this.velocity
         } else {
            val correction: Vec3 = this.offset
            val weight: Double = ProjectileVisualFlights.access$getREJOIN$cp()[this.rejoinStep++]
            if (this.rejoinStep == ProjectileVisualFlights.access$getREJOIN$cp().length) {
               this.offset = null
            }

            val var5: Vec3 = this.velocity.add(correction.scale(weight))
            return var5
         }
      }
   }
}
