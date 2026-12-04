package com.atsuishio.superbwarfare.client.sound.spatial

import com.atsuishio.superbwarfare.client.aircraft.AircraftTvClient
import com.atsuishio.superbwarfare.mixins.ChannelAccessor
import com.mojang.blaze3d.audio.Channel
import java.util.Map.Entry
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.sounds.ChannelAccess.ChannelHandle
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.lwjgl.openal.AL10

public object SpatialDoppler {
   private const val MAX_RELATIVE_BLOCKS_PER_SECOND: Double = 188.81500000000003
   private const val SMOOTHING: Double = 0.35

   @JvmStatic
   public fun apply(channels: Map<SoundInstance, ChannelHandle>) {
      if (!channels.isEmpty()) {
         val listener: Vec3 = listenerVelocity()

         for (Entry var3 : channels.entrySet()) {
            val instance: SoundInstance = var3.getKey() as SoundInstance
            val handle: ChannelHandle = var3.getValue() as ChannelHandle
            if (instance is DopplerSound) {
               val ridden: java.lang.Boolean = if ((instance as? RiddenSound) != null) (instance as? RiddenSound).listenerRides() else null
               if (ridden != null) {
                  handle.execute(SpatialDoppler::apply$lambda$0)
                  if (ridden) {
                     continue
                  }
               } else if (instance.isRelative()) {
                  continue
               }

               var var10000: Vec3 = (instance as DopplerSound).dopplerVelocity()
               if (var10000 != null) {
                  var10000 = relativeVelocity(var10000, listener)
                  if (var10000 != null) {
                     handle.execute(SpatialDoppler::apply$lambda$1)
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun relativeVelocity(source: Vec3, listener: Vec3): Vec3? {
      val relative: Vec3 = source.subtract(listener).scale(20.0)
      val speed: Double = relative.length()
      if (java.lang.Double.isInfinite(speed) || java.lang.Double.isNaN(speed)) {
         return null
      } else {
         return if (speed > 188.81500000000003) relative.scale(188.81500000000003 / speed) else relative
      }
   }

   @JvmStatic
   public fun smoothed(previous: Vec3?, sample: Vec3): Vec3 {
      val var10000: Vec3
      if (previous == null) {
         var10000 = sample
      } else {
         var10000 = previous.add(sample.subtract(previous).scale(0.35))
      }

      return var10000
   }

   @JvmStatic
   public fun listenerVelocity(): Vec3 {
      var var10000: Entity = AircraftTvClient.viewedMunition()
      if (var10000 != null) {
         return entityVelocity(var10000)
      } else {
         var10000 = Minecraft.getInstance().cameraEntity
         if (var10000 == null) {
            val var5: Vec3 = Vec3.ZERO
            return var5
         } else {
            var10000 = var10000.getRootVehicle()
            return entityVelocity(var10000)
         }
      }
   }

   @JvmStatic
   public fun entityVelocity(entity: Entity): Vec3 {
      return Vec3(entity.getX() - entity.xo, entity.getY() - entity.yo, entity.getZ() - entity.zo)
   }

   @JvmStatic
   fun `apply$lambda$0`(`$ridden`: java.lang.Boolean, channel: Channel) {
      val source: Int = (channel as ChannelAccessor).superbwarfare$source()
      AL10.alSourcei(source, 514, if (`$ridden`) 1 else 0)
      if (`$ridden`) {
         AL10.alSource3f(source, 4102, 0.0F, 0.0F, 0.0F)
      }
   }

   @JvmStatic
   fun `apply$lambda$1`(`$fx`: Float, `$fy`: Float, `$fz`: Float, channel: Channel) {
      AL10.alSource3f((channel as ChannelAccessor).superbwarfare$source(), 4102, `$fx`, `$fy`, `$fz`)
   }
}
