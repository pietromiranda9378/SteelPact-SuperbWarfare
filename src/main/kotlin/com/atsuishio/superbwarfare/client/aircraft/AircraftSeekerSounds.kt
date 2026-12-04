package com.atsuishio.superbwarfare.client.aircraft

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.sound.PlaySoundSourceEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object AircraftSeekerSounds {
   private final var playingLock: com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerSounds.ToneSound?
   private final var playingGrowl: com.atsuishio.superbwarfare.client.aircraft.AircraftSeekerSounds.GrowlSound?
   private final val confirmation: AircraftLockConfirmation = AircraftLockConfirmation()

   public fun update(seek: AircraftSeekView?) {
      val mc: Minecraft = Minecraft.getInstance()
      val tone: AircraftSeekerPresentation.Tone = AircraftSeekerPresentation.Companion.tone(seek)
      val infrared: Boolean = (if (seek != null) seek.getGuidanceMode() else null) == "INFRARED"
      if (infrared && (tone === AircraftSeekerPresentation.Tone.SEARCH || tone === AircraftSeekerPresentation.Tone.ACQUIRE)) {
         val currentLock: AircraftSeekerSounds.GrowlSound = playingGrowl
         if (playingGrowl == null || playingGrowl.getCancelled() || currentLock.isStopped()) {
            val it: AircraftSeekerSounds.GrowlSound = AircraftSeekerSounds.GrowlSound()
            mc.getSoundManager().play(it as SoundInstance)
            playingGrowl = it
         }

         if (playingGrowl != null) {
            playingGrowl.setAcquiring(tone === AircraftSeekerPresentation.Tone.ACQUIRE)
         }
      } else {
         if (playingGrowl != null) {
            playingGrowl.cancel()
         }

         playingGrowl = null
      }

      if (tone != AircraftSeekerPresentation.Tone.LOCK) {
         if (playingLock != null) {
            playingLock.cancel()
         }

         playingLock = null
      } else if (infrared) {
         val var9: AircraftSeekerSounds.ToneSound = playingLock
         if (playingLock == null || playingLock.getCancelled() || var9.isStopped() || !var9.getInfraredWarble()) {
            if (playingLock != null) {
               playingLock.cancel()
            }

            val var11: AircraftSeekerSounds.ToneSound = AircraftSeekerSounds.ToneSound(false, true)
            mc.getSoundManager().play(var11 as SoundInstance)
            playingLock = var11
         }
      } else if (confirmation.update(seek, if (mc.level != null) mc.level.getGameTime() else 0L)) {
         if (playingLock != null) {
            playingLock.cancel()
         }

         val var10: AircraftSeekerSounds.ToneSound = AircraftSeekerSounds.ToneSound(
            (if (seek != null) seek.getGuidanceMode() else null) == "ANTI_RADIATION", false
         )
         mc.getSoundManager().play(var10 as SoundInstance)
         playingLock = var10
      }
   }

   public fun reset() {
      if (playingLock != null) {
         playingLock.cancel()
      }

      playingLock = null
      if (playingGrowl != null) {
         playingGrowl.cancel()
      }

      playingGrowl = null
      confirmation.reset()
   }

   @SubscribeEvent
   public fun sourceReady(event: PlaySoundSourceEvent) {
      val growl: SoundInstance = event.getSound()
      if ((growl as? AircraftSeekerSounds.ToneSound) != null && (growl as? AircraftSeekerSounds.ToneSound).getCancelled()) {
         event.getChannel().stop()
      }

      val var4: SoundInstance = event.getSound()
      if ((var4 as? AircraftSeekerSounds.GrowlSound) != null && (var4 as? AircraftSeekerSounds.GrowlSound).getCancelled()) {
         event.getChannel().stop()
      }
   }

   private class GrowlSound : AbstractTickableSoundInstance(
         SoundEvent.createVariableRangeEvent(ResourceLocation("superbwarfare", "missile_locking")), SoundSource.PLAYERS, RandomSource.create()
      ) {
      public final var cancelled: Boolean
         private set

      public final var acquiring: Boolean
         internal set

      private final var age: Int

      init {
         this.looping = true
         this.delay = 0
         this.volume = 0.16F
         this.pitch = 0.52F
         this.relative = true
         this.attenuation = Attenuation.NONE
      }

      public open fun canPlaySound(): Boolean {
         return !this.cancelled
      }

      public open fun tick() {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null
            && mc.player != null
            && mc.player.isAlive()
            && mc.player != null
            && mc.player.isPassenger()
            && AircraftSeekerSounds.access$getPlayingGrowl$p() === this) {
            val var2: Int = this.age++
            this.volume = if (this.acquiring) 0.22F else 0.16F
            this.pitch = if (this.acquiring)
               0.68F + 0.03F * Math.sin.toFloat()(this.age.toDouble() * 0.6)
               else
               0.52F + 0.015F * Math.sin.toFloat()(this.age.toDouble() * 0.35)
         } else {
            this.cancel()
         }
      }

      public fun cancel() {
         if (!this.cancelled) {
            this.cancelled = true
            this.stop()
            Minecraft.getInstance().getSoundManager().stop(this as SoundInstance)
         }
      }
   }

   private class ToneSound(antiRadiation: Boolean, infraredWarble: Boolean) : AbstractTickableSoundInstance(
         SoundEvent.createVariableRangeEvent(ResourceLocation("superbwarfare", if (antiRadiation) "arm_lock" else "aam_lock")),
         SoundSource.PLAYERS,
         RandomSource.create()
      ) {
      public final val infraredWarble: Boolean

      public final var cancelled: Boolean
         private set

      private final var age: Int

      init {
         this.infraredWarble = infraredWarble
         this.looping = this.infraredWarble
         this.delay = 0
         this.volume = if (this.infraredWarble) 0.32F else 0.35F
         this.pitch = if (this.infraredWarble) 1.12F else 1.0F
         this.relative = true
         this.attenuation = Attenuation.NONE
      }

      public open fun canPlaySound(): Boolean {
         return !this.cancelled
      }

      public open fun tick() {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.level != null
            && mc.player != null
            && mc.player.isAlive()
            && mc.player != null
            && mc.player.isPassenger()
            && AircraftSeekerSounds.access$getPlayingLock$p() === this) {
            if (this.infraredWarble) {
               val var2: Int = this.age++
               this.pitch = 1.12F + 0.08F * Math.sin.toFloat()(this.age.toDouble() * 1.25)
            }
         } else {
            this.cancel()
         }
      }

      public fun cancel() {
         if (!this.cancelled) {
            this.cancelled = true
            this.stop()
            Minecraft.getInstance().getSoundManager().stop(this as SoundInstance)
         }
      }
   }
}
