package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler;
import com.atsuishio.superbwarfare.diagnostics.EliteAudioPlayback;
import java.util.Map;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.ChannelAccess.ChannelHandle;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
   @Shadow
   @Final
   private Map<SoundInstance, ChannelHandle> instanceToChannel;

   @Inject(method = "tick(Z)V", at = @At("RETURN"))
   private void superbWarfare$observeActiveSounds(boolean paused, CallbackInfo ci) {
      EliteAudioPlayback.observeExisting(this.instanceToChannel.keySet());
      if (!paused) {
         SpatialDoppler.apply(this.instanceToChannel);
      }
   }

   @Inject(method = "play", at = @At("RETURN"))
   private void superbWarfare$resolvedSound(SoundInstance instance, CallbackInfo ci) {
      if (instance != null) {
         EliteAudioPlayback.resolved(instance);
      }
   }

   @Inject(method = "stop(Lnet/minecraft/client/resources/sounds/SoundInstance;)V", at = @At("HEAD"))
   private void superbWarfare$stoppedSound(SoundInstance instance, CallbackInfo ci) {
      EliteAudioPlayback.stopped(instance, "sound_manager_stop");
   }

   @Shadow
   private float calculateVolume(float volume, SoundSource source) {
      throw new AssertionError();
   }

   @Inject(method = "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F", at = @At("RETURN"), cancellable = true, require = 0)
   private void superbWarfare$vehicleMix(SoundInstance instance, CallbackInfoReturnable<Float> cir) {
      float factor = VehicleAudioMix.factor(instance);
      if (factor != 1.0F) {
         cir.setReturnValue(Math.min(1.0F, cir.getReturnValueF() * factor));
      }
   }

   @Redirect(
      method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundEngine;calculateVolume(FLnet/minecraft/sounds/SoundSource;)F"),
      require = 0
   )
   private float superbWarfare$vehicleMixOnPlay(SoundEngine engine, float volume, SoundSource source, SoundInstance instance) {
      return Math.min(1.0F, this.calculateVolume(volume, source) * VehicleAudioMix.factor(instance));
   }
}
