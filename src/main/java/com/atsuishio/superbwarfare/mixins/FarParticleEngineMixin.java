package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.FarEffectsClient;
import com.atsuishio.superbwarfare.diagnostics.ParticleProbe;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ParticleEngine.class)
public abstract class FarParticleEngineMixin {
   @Inject(method = "add", at = @At("HEAD"))
   private void sbw$registerFarParticle(Particle particle, CallbackInfo callback) {
      FarEffectsClient.deferParticle(particle);
   }

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/ParticleRenderType;begin(Lcom/mojang/blaze3d/vertex/BufferBuilder;Lnet/minecraft/client/renderer/texture/TextureManager;)V"
      )
   )
   private void sbw$softSheets(ParticleRenderType type, BufferBuilder builder, TextureManager textures) {
      type.begin(builder, textures);
      if (type == ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT || type == ParticleRenderType.PARTICLE_SHEET_LIT) {
         RenderSystem.depthMask(false);
      }
   }

   @Redirect(
      method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;Lnet/minecraft/client/renderer/LightTexture;Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/culling/Frustum;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/Particle;render(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/client/Camera;F)V"
      )
   )
   private void sbw$deferFarParticle(Particle particle, VertexConsumer vertices, Camera camera, float partialTick) {
      if (ParticleProbe.counting) {
         ParticleProbe.count(particle);
      }

      if (!ParticleProbe.hideParticles) {
         if (!FarEffectsClient.deferParticle(particle)) {
            particle.render(vertices, camera, partialTick);
         }
      }
   }
}
