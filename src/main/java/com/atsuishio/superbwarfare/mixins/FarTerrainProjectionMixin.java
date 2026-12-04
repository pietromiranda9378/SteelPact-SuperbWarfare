package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.FarEffectsClient;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class FarTerrainProjectionMixin {
   @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
   private void sbw$terrainProjection(double fov, CallbackInfoReturnable<Matrix4f> result) {
      int radius = FarEffectsClient.renderRadius();
      if (radius > 0) {
         Matrix4f original = (Matrix4f)result.getReturnValue();
         float near = original.m32() / (original.m22() - 1.0F);
         float far = radius + 512.0F;
         float existingFar = original.m32() / (original.m22() + 1.0F);
         if (Float.isFinite(existingFar) && !(existingFar >= far)) {
            if (Float.isFinite(near) && near > 0.0F && far > near) {
               result.setReturnValue(new Matrix4f(original).m22(-(far + near) / (far - near)).m32(-(2.0F * far * near) / (far - near)));
            }
         }
      }
   }
}
