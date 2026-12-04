package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.projectile.MunitionFlightPlayback
import com.atsuishio.superbwarfare.api.projectile.MunitionFlightPlayback.Sample
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import java.util.WeakHashMap
import java.util.Map.Entry
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.event.entity.EntityLeaveLevelEvent
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object MunitionFlightClient {
   private final val flights: WeakHashMap<FastThrowableProjectile, MunitionFlightPlayback> = WeakHashMap()

   public fun accept(entity: FastThrowableProjectile, sample: Sample) {
      if (!ClientProjectileTerrainImpacts.ended(entity as Entity)) {
         val `$this$getOrPut$iv`: java.util.Map = flights
         val `value$iv`: Any = flights.get(entity)
         val var10000: Any
         if (`value$iv` == null) {
            val var7: Any = MunitionFlightPlayback()
            `$this$getOrPut$iv`.put(entity, var7)
            var10000 = var7
         } else {
            var10000 = `value$iv`
         }

         (var10000 as MunitionFlightPlayback).offer(sample)
      }
   }

   @JvmStatic
   public fun playing(entity: FastThrowableProjectile): Boolean {
      val var10000: MunitionFlightPlayback = flights.get(entity)
      return var10000 != null && var10000.active()
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END && !flights.isEmpty()) {
         val mc: Minecraft = Minecraft.getInstance()
         val level: ClientLevel = mc.level
         if (mc.level == null) {
            flights.clear()
         } else if (!mc.isPaused()) {
            val iterator: java.util.Iterator = flights.entrySet().iterator()

            while (iterator.hasNext()) {
               var var10000: Any = iterator.next()
               val entity: FastThrowableProjectile = (var10000 as Entry).getKey() as FastThrowableProjectile
               val playback: MunitionFlightPlayback = (var10000 as Entry).getValue() as MunitionFlightPlayback
               if (!entity.isRemoved() && entity.level() === level) {
                  if (!ClientProjectileTerrainImpacts.ended(entity as Entity)) {
                     if (FarProjectilePlayback.pausedVelocity(entity as Entity) != null) {
                        playback.reset()
                     } else {
                        var10000 = playback.advance()
                        if (var10000 != null) {
                           entity.setPos(((MunitionFlightPlayback.State)var10000).getPosition())
                           entity.setDeltaMovement(((MunitionFlightPlayback.State)var10000).getVelocity())
                           entity.setYRot(((MunitionFlightPlayback.State)var10000).getYRot())
                           entity.setXRot(((MunitionFlightPlayback.State)var10000).getXRot())
                           ClientProjectileTerrainImpacts.presented(entity as Entity)
                        }
                     }
                     continue
                  }
               }

               iterator.remove()
            }
         }
      }
   }

   @SubscribeEvent
   public fun left(event: EntityLeaveLevelEvent) {
      if (event.getLevel().isClientSide) {
         val var2: Entity = event.getEntity()
         val var10000: FastThrowableProjectile = var2 as? FastThrowableProjectile
         if ((var2 as? FastThrowableProjectile) != null) {
            val var7: MunitionFlightPlayback = flights.remove(var10000)
         }
      }
   }
}
