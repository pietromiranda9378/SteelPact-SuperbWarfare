package com.atsuishio.superbwarfare.client.sound.vehicle

import com.atsuishio.superbwarfare.Mod
import com.mojang.blaze3d.audio.OggAudioStream
import java.io.Closeable
import java.io.InputStream
import java.util.HashMap
import javax.sound.sampled.AudioFormat
import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.Sound
import net.minecraft.client.sounds.SoundManager
import net.minecraft.client.sounds.WeighedSoundEvents
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.util.RandomSource

public object FireLoopClipLength {
   private final val cache: HashMap<ResourceLocation, Double> = HashMap()

   public fun millis(sound: SoundEvent?): Double? {
      if (sound == null) {
         return null
      } else {
         val `$this$getOrPut$iv`: java.util.Map = cache
         val it: Any = sound.getLocation()
         val var5: Any = `$this$getOrPut$iv`.get(it)
         var var12: Any
         if (var5 == null) {
            var12 = INSTANCE
            val var10001: ResourceLocation = sound.getLocation()
            val var11: Any = ((FireLoopClipLength)var12).measure(var10001)
            `$this$getOrPut$iv`.put(it, var11)
            var12 = var11
         } else {
            var12 = var5
         }

         val var9: Double = (var12 as java.lang.Number).doubleValue()
         return (if (!java.lang.Double.isInfinite(var9) && !java.lang.Double.isNaN(var9)) var12 else null) as java.lang.Double
      }
   }

   public fun clear() {
      cache.clear()
   }

   private fun measure(id: ResourceLocation): Double {
      label58: {
         val mc: Minecraft = Minecraft.getInstance()
         val var3: FireLoopClipLength = this

         var it: FireLoopClipLength
         try {
            it = var3
            val var10000: WeighedSoundEvents = mc.getSoundManager().getSoundEvent(id)
            val sound: Sound = if (var10000 != null) var10000.getSound(RandomSource.create()) else null
            val var38: Closeable
            if (sound != null && sound != SoundManager.EMPTY_SOUND) {
               val var7: Closeable = mc.getResourceManager().open(sound.getPath())
               var var8: java.lang.Throwable = null

               try {
                  try {
                     val var12: Closeable = (OggAudioStream(var7 as InputStream)) as Closeable
                     var var13: java.lang.Throwable = null

                     try {
                        try {
                           val stream: OggAudioStream = var12 as OggAudioStream
                           val var39: AudioFormat = (var12 as OggAudioStream).getFormat()
                           val var37: Double = 1000.0
                              * stream.readAll().remaining()
                              / (var39.getFrameSize().toDouble() * var39.getSampleRate())
                              / sound.getPitch().sample(RandomSource.create())
                        } catch (var19: java.lang.Throwable) {
                           var13 = var19
                           throw var19
                        }
                     } catch (var20: java.lang.Throwable) {
                        CloseableKt.closeFinally(var12, var13)
                     }

                     CloseableKt.closeFinally(var12, null)
                  } catch (var21: java.lang.Throwable) {
                     var8 = var21
                     throw var21
                  }
               } catch (var22: java.lang.Throwable) {
                  CloseableKt.closeFinally(var7, var8)
               }

               var38 = var7
               CloseableKt.closeFinally(var7, null)
            } else {
               var38 = java.lang.Double.NaN
            }

            it = (FireLoopClipLength)Result.constructor-impl(java.lang.Double.valueOf(var38.toDouble()))
         } catch (var23: java.lang.Throwable) {
            it = (FireLoopClipLength)Result.constructor-impl(ResultKt.createFailure(var23))
         }

         var var40: java.lang.Throwable = Result.exceptionOrNull-impl(it)
         if (var40 == null) {
            var40 = it
         } else {
            Mod.LOGGER.debug("Fire loop: could not measure {}: {}", id, var40.toString())
            var40 = java.lang.Double.NaN
         }

         return (var40 as java.lang.Number).doubleValue()
      }
   }
}
