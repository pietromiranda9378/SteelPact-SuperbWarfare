package com.atsuishio.superbwarfare.client.particle;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import org.jetbrains.annotations.NotNull;

public final class SoftGlowParticleRenderType implements ParticleRenderType {
   @NotNull
   public static final SoftGlowParticleRenderType INSTANCE = new SoftGlowParticleRenderType();

   private SoftGlowParticleRenderType() {
   }

   public void begin(@NotNull BufferBuilder builder, @NotNull TextureManager textureManager) {
      Intrinsics.checkNotNullParameter(builder, "builder");
      Intrinsics.checkNotNullParameter(textureManager, "textureManager");
      RenderSystem.depthMask(false);
      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
      builder.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE);
   }

   public void end(@NotNull Tesselator tesselator) {
      Intrinsics.checkNotNullParameter(tesselator, "tesselator");
      tesselator.end();
      RenderSystem.defaultBlendFunc();
      RenderSystem.depthMask(true);
   }

   @NotNull
   @Override
   public String toString() {
      return "SUPERBWARFARE_SOFT_GLOW";
   }
}
