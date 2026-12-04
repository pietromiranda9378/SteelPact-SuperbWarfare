package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.particle.SoftParticleRenderType;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CampfireSmokeParticle.class)
public abstract class CampfireSmokeParticleMixin {
   @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true, require = 0)
   private void superbwarfare$softRenderType(CallbackInfoReturnable<ParticleRenderType> cir) {
      cir.setReturnValue(SoftParticleRenderType.INSTANCE);
   }
}
