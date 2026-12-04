package com.atsuishio.superbwarfare.client.particle

import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat.Mode
import net.minecraft.client.particle.ParticleRenderType
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager

public object SoftGlowParticleRenderType : ParticleRenderType {
   public open fun begin(builder: BufferBuilder, textureManager: TextureManager) {
      RenderSystem.depthMask(false)
      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES)
      RenderSystem.enableBlend()
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE)
      builder.begin(Mode.QUADS, DefaultVertexFormat.PARTICLE)
   }

   public open fun end(tesselator: Tesselator) {
      tesselator.end()
      RenderSystem.defaultBlendFunc()
      RenderSystem.depthMask(true)
   }

   public override fun toString(): String {
      return "SUPERBWARFARE_SOFT_GLOW"
   }
}
