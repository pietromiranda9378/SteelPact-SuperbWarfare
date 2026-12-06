package com.atsuishio.superbwarfare.client.aircraft;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundSourceEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftSeekerSounds {
   @NotNull
   public static final AircraftSeekerSounds INSTANCE = new AircraftSeekerSounds();
   @Nullable
   private static AircraftSeekerSounds.ToneSound playingLock;
   @Nullable
   private static AircraftSeekerSounds.GrowlSound playingGrowl;
   @NotNull
   private static final AircraftLockConfirmation confirmation = new AircraftLockConfirmation();

   private AircraftSeekerSounds() {
   }

   public final void update(@Nullable AircraftSeekView seek) {
      Minecraft mc = Minecraft.getInstance();
      AircraftSeekerPresentation.Tone tone = AircraftSeekerPresentation.Companion.tone(seek);
      boolean infrared = Intrinsics.areEqual(seek != null ? seek.getGuidanceMode() : null, "INFRARED");
      if (infrared && (tone == AircraftSeekerPresentation.Tone.SEARCH || tone == AircraftSeekerPresentation.Tone.ACQUIRE)) {
         AircraftSeekerSounds.GrowlSound currentGrowl = playingGrowl;
         if (currentGrowl == null || currentGrowl.getCancelled() || currentGrowl.isStopped()) {
            AircraftSeekerSounds.GrowlSound it = new AircraftSeekerSounds.GrowlSound();
            int $i$a$_also_AircraftSeekerSounds$update$1 = 0;
            mc.getSoundManager().play((SoundInstance)it);
            playingGrowl = it;
         }

         if (playingGrowl != null) {
            playingGrowl.setAcquiring(tone == AircraftSeekerPresentation.Tone.ACQUIRE);
         }
      } else {
         if (playingGrowl != null) {
            playingGrowl.cancel();
         }

         playingGrowl = null;
      }

      if (tone != AircraftSeekerPresentation.Tone.LOCK) {
         if (playingLock != null) {
            playingLock.cancel();
         }

         playingLock = null;
      } else if (infrared) {
         AircraftSeekerSounds.ToneSound currentLock = playingLock;
         if (currentLock == null || currentLock.getCancelled() || currentLock.isStopped() || !currentLock.getInfraredWarble()) {
            if (currentLock != null) {
               currentLock.cancel();
            }

            AircraftSeekerSounds.ToneSound var11 = new AircraftSeekerSounds.ToneSound(false, true);
            int $i$a$_also_AircraftSeekerSounds$update$2 = 0;
            mc.getSoundManager().play((SoundInstance)var11);
            playingLock = var11;
         }
      } else if (confirmation.update(seek, mc.level != null ? mc.level.getGameTime() : 0L)) {
         if (playingLock != null) {
            playingLock.cancel();
         }

         AircraftSeekerSounds.ToneSound var10 = new AircraftSeekerSounds.ToneSound(
            Intrinsics.areEqual(seek != null ? seek.getGuidanceMode() : null, "ANTI_RADIATION"), false
         );
         int $i$a$_also_AircraftSeekerSounds$update$3 = 0;
         mc.getSoundManager().play((SoundInstance)var10);
         playingLock = var10;
      }
   }

   public final void reset() {
      if (playingLock != null) {
         playingLock.cancel();
      }

      playingLock = null;
      if (playingGrowl != null) {
         playingGrowl.cancel();
      }

      playingGrowl = null;
      confirmation.reset();
   }

   @SubscribeEvent
   public static void __sub_sourceReady_1(@NotNull PlaySoundSourceEvent event) {
      INSTANCE.sourceReady(event);
   }

   public final void sourceReady(@NotNull PlaySoundSourceEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      SoundInstance growl = event.getSound();
      AircraftSeekerSounds.ToneSound tone = growl instanceof AircraftSeekerSounds.ToneSound ? (AircraftSeekerSounds.ToneSound)growl : null;
      if (tone != null && tone.getCancelled()) {
         event.getChannel().stop();
      }

      SoundInstance var4 = event.getSound();
      AircraftSeekerSounds.GrowlSound growlx = var4 instanceof AircraftSeekerSounds.GrowlSound ? (AircraftSeekerSounds.GrowlSound)var4 : null;
      if (growlx != null && growlx.getCancelled()) {
         event.getChannel().stop();
      }
   }

      private static final class GrowlSound extends AbstractTickableSoundInstance {
      private volatile boolean cancelled;
      private volatile boolean acquiring;
      private int age;

      public GrowlSound() {
         super(SoundEvent.createVariableRangeEvent(new ResourceLocation("superbwarfare", "missile_locking")), SoundSource.PLAYERS, RandomSource.create());
         super.looping = true;
         super.delay = 0;
         super.volume = 0.16F;
         super.pitch = 0.52F;
         super.relative = true;
         super.attenuation = Attenuation.NONE;
      }

      public final boolean getCancelled() {
         return this.cancelled;
      }

      public final boolean getAcquiring() {
         return this.acquiring;
      }

      public final void setAcquiring(boolean var1) {
         this.acquiring = var1;
      }

      public boolean canPlaySound() {
         return !this.cancelled;
      }

      public void tick() {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null
            && (mc.player != null ? mc.player.isAlive() : false)
            && (mc.player != null ? mc.player.isPassenger() : false)
            && AircraftSeekerSounds.playingGrowl == this) {
            int var2 = this.age++;
            super.volume = this.acquiring ? 0.22F : 0.16F;
            super.pitch = this.acquiring ? 0.68F + 0.03F * (float)Math.sin(this.age * 0.6) : 0.52F + 0.015F * (float)Math.sin(this.age * 0.35);
         } else {
            this.cancel();
         }
      }

      public final void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.stop();
            Minecraft.getInstance().getSoundManager().stop((SoundInstance)this);
         }
      }
   }

      private static final class ToneSound extends AbstractTickableSoundInstance {
      private final boolean infraredWarble;
      private volatile boolean cancelled;
      private int age;

      public ToneSound(boolean antiRadiation, boolean infraredWarble) {
         super(
            SoundEvent.createVariableRangeEvent(new ResourceLocation("superbwarfare", antiRadiation ? "arm_lock" : "aam_lock")),
            SoundSource.PLAYERS,
            RandomSource.create()
         );
         this.infraredWarble = infraredWarble;
         super.looping = this.infraredWarble;
         super.delay = 0;
         super.volume = this.infraredWarble ? 0.32F : 0.35F;
         super.pitch = this.infraredWarble ? 1.12F : 1.0F;
         super.relative = true;
         super.attenuation = Attenuation.NONE;
      }

      public final boolean getInfraredWarble() {
         return this.infraredWarble;
      }

      public final boolean getCancelled() {
         return this.cancelled;
      }

      public boolean canPlaySound() {
         return !this.cancelled;
      }

      public void tick() {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null
            && (mc.player != null ? mc.player.isAlive() : false)
            && (mc.player != null ? mc.player.isPassenger() : false)
            && AircraftSeekerSounds.playingLock == this) {
            if (this.infraredWarble) {
               int var2 = this.age++;
               super.pitch = 1.12F + 0.08F * (float)Math.sin(this.age * 1.25);
            }
         } else {
            this.cancel();
         }
      }

      public final void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.stop();
            Minecraft.getInstance().getSoundManager().stop((SoundInstance)this);
         }
      }
   }
}
