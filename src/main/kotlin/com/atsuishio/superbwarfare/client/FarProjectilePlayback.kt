package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.network.message.receive.FarProjectileStateMessage
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.WeakHashMap
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.entity.EntityJoinLevelEvent
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object FarProjectilePlayback {
   private final val paused: WeakHashMap<Entity, com.atsuishio.superbwarfare.client.FarProjectilePlayback.PausedFlight> = WeakHashMap()
   private final val pending: WeakHashMap<Level, LinkedHashMap<Int, FarProjectileStateMessage>> = WeakHashMap()
   private final val afterSpawn: ArrayList<Pair<Entity, FarProjectileStateMessage>> = ArrayList()

   public fun accept(message: FarProjectileStateMessage) {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 != null) {
         val entity: Entity = var10000.getEntity(message.getId())
         if (entity == null) {
            val `$this$getOrPut$iv`: java.util.Map = pending
            val `value$iv`: Any = pending.get(var10000)
            val var10: Any
            if (`value$iv` == null) {
               val var9: Any = LinkedHashMap()
               `$this$getOrPut$iv`.put(var10000, var9)
               var10 = var9
            } else {
               var10 = `value$iv`
            }

            val queue: LinkedHashMap = var10 as LinkedHashMap
            if ((var10 as LinkedHashMap).size() >= 4096) {
               val var10001: java.util.Set = queue.keySet()
               queue.remove(CollectionsKt.first(var10001))
            }

            queue.put(message.getId(), message)
         } else {
            this.apply(entity, message)
         }
      }
   }

   @SubscribeEvent
   public fun joined(event: EntityJoinLevelEvent) {
      if (event.getLevel().isClientSide) {
         val var10000: LinkedHashMap = pending.get(event.getLevel())
         if (var10000 != null) {
            val var4: FarProjectileStateMessage = var10000.remove(event.getEntity().getId()) as FarProjectileStateMessage
            if (var4 != null) {
               val var5: FarProjectilePlayback = INSTANCE
               val var10001: Entity = event.getEntity()
               var5.apply(var10001, var4)
            }
         }
      }
   }

   @SubscribeEvent
   public fun left(event: EntityLeaveLevelEvent) {
      if (event.getLevel().isClientSide) {
         paused.remove(event.getEntity())
         val var10000: LinkedHashMap = pending.get(event.getLevel())
         if (var10000 != null) {
            val var2: FarProjectileStateMessage = var10000.remove(event.getEntity().getId()) as FarProjectileStateMessage
         }
      }
   }

   @SubscribeEvent
   public fun tickStarted(event: ClientTickEvent) {
      if (event.phase === Phase.START && !afterSpawn.isEmpty()) {
         val ready: ArrayList = new ArrayList<>(afterSpawn)
         afterSpawn.clear()
         val var10000: java.util.Iterator = ready.iterator()
         val var3: java.util.Iterator = var10000

         while (var3.hasNext()) {
            val var4: Pair = var3.next() as Pair
            val entity: Entity = var4.component1() as Entity
            val message: FarProjectileStateMessage = var4.component2() as FarProjectileStateMessage
            if (!entity.isRemoved()) {
               if (entity is SmoothedBallisticProjectile
                  && (entity as SmoothedBallisticProjectile).smoothsBallisticFlight()
                  && java.lang.Double.isNaN((entity as SmoothedBallisticProjectile).clientPresentedSteps())) {
                  throw IllegalStateException(
                     ("Far-projectile state for client-flown ${entity.getStringUUID()}: still no presentation at the client tick after its spawn").toString()
                  )
               }

               this.apply(entity, message)
            }
         }
      }
   }

   private fun apply(entity: Entity, message: FarProjectileStateMessage) {
      if (entity is FarProjectileAccess && entity.getStringUUID() == message.getUuid() && !entity.isRemoved()) {
         if (!ClientProjectileTerrainImpacts.ended(entity)) {
            if (entity is SmoothedBallisticProjectile
               && (entity as SmoothedBallisticProjectile).smoothsBallisticFlight()
               && java.lang.Double.isNaN((entity as SmoothedBallisticProjectile).clientPresentedSteps())) {
               afterSpawn.add(TuplesKt.to(entity, message))
            } else {
               val position: Vec3 = Vec3(message.getX(), message.getY(), message.getZ())
               val velocity: Vec3 = Vec3(message.getVx(), message.getVy(), message.getVz())
               if (entity is SmoothedBallisticProjectile && (entity as SmoothedBallisticProjectile).smoothsBallisticFlight()) {
                  if (message.getPaused()) {
                     if (paused.get(entity) == null) {
                        val var7: Vec3 = entity.position()
                        val var10002: Vec3 = entity.position()
                        FarFlightPauseReport.paused(entity, var7, var10002, velocity)
                     }

                     (entity as SmoothedBallisticProjectile).clientFarFlightPaused(true)
                     paused.put(entity, FarProjectilePlayback.PausedFlight(position, velocity))
                  } else {
                     (entity as SmoothedBallisticProjectile).clientFarFlightPaused(false)
                     (entity as SmoothedBallisticProjectile).acceptBallisticState(message.getSimulationTick(), position, velocity)
                     paused.remove(entity)
                  }

                  EliteDiagnostics.record(
                     entity, "far_projectile", "CLIENT_SIMULATION_STATE", "paused", message.getPaused(), "position", position, "velocity", velocity
                  )
               } else {
                  if (message.getPaused() && paused.get(entity) == null) {
                     val var10001: Vec3 = entity.position()
                     FarFlightPauseReport.paused(entity, var10001, position, velocity)
                  }

                  entity.setPos(position)
                  entity.xo = message.getX()
                  entity.yo = message.getY()
                  entity.zo = message.getZ()
                  entity.xOld = message.getX()
                  entity.yOld = message.getY()
                  entity.zOld = message.getZ()
                  entity.setDeltaMovement(if (message.getPaused()) Vec3.ZERO else velocity)
                  if (message.getPaused()) {
                     paused.put(entity, FarProjectilePlayback.PausedFlight(position, velocity))
                  } else {
                     paused.remove(entity)
                  }

                  EliteDiagnostics.record(
                     entity,
                     "far_projectile",
                     "CLIENT_SIMULATION_STATE",
                     "paused",
                     message.getPaused(),
                     "position",
                     position,
                     "velocity",
                     entity.getDeltaMovement()
                  )
               }
            }
         }
      }
   }

   public fun finalImpactArrived(entity: Entity) {
      if (entity !is SmoothedBallisticProjectile || !(entity as SmoothedBallisticProjectile).smoothsBallisticFlight()) {
         throw IllegalStateException(("Final impact point for ${entity.getStringUUID()}: not a client-flown round").toString())
      } else if (paused.remove(entity) != null) {
         (entity as SmoothedBallisticProjectile).clientFarFlightPaused(false)
         EliteDiagnostics.record(entity, "far_projectile", "CLIENT_SIMULATION_STATE", "paused", false, "ended_by", "final_impact_point")
      }
   }

   @JvmStatic
   public fun pausedVelocity(entity: Entity): Vec3? {
      val var10000: FarProjectilePlayback.PausedFlight = paused.get(entity)
      return if (var10000 != null) var10000.getVelocity() else null
   }

   @JvmStatic
   public fun hold(entity: Entity): Boolean {
      val var10000: FarProjectilePlayback.PausedFlight = paused.get(entity)
      if (var10000 != null) {
         val var2: Vec3 = var10000.getPosition()
         if (var2 != null) {
            if (entity is SmoothedBallisticProjectile && (entity as SmoothedBallisticProjectile).smoothsBallisticFlight()) {
               return false
            }

            entity.setPos(var2)
            entity.setDeltaMovement(Vec3.ZERO)
            entity.xo = var2.x
            entity.yo = var2.y
            entity.zo = var2.z
            entity.xOld = var2.x
            entity.yOld = var2.y
            entity.zOld = var2.z
            return true
         }
      }

      return false
   }

   private data class PausedFlight(position: Vec3, velocity: Vec3) {
      public final val position: Vec3
      public final val velocity: Vec3

      init {
         this.position = position
         this.velocity = velocity
      }

      public operator fun component1(): Vec3 {
         return this.position
      }

      public operator fun component2(): Vec3 {
         return this.velocity
      }

      public fun copy(position: Vec3 = this.position, velocity: Vec3 = this.velocity): com.atsuishio.superbwarfare.client.FarProjectilePlayback.PausedFlight {
         return FarProjectilePlayback.PausedFlight(position, velocity)
      }

      public override fun toString(): String {
         return "PausedFlight(position=${this.position}, velocity=${this.velocity})"
      }

      public override fun hashCode(): Int {
         return this.position.hashCode() * 31 + this.velocity.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FarProjectilePlayback.PausedFlight) {
            return false
         } else {
            val var2: FarProjectilePlayback.PausedFlight = other as FarProjectilePlayback.PausedFlight
            if (!(this.position == (other as FarProjectilePlayback.PausedFlight).position)) {
               return false
            } else {
               return this.velocity == var2.velocity
            }
         }
      }
   }
}
