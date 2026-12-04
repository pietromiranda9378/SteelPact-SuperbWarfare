package com.atsuishio.superbwarfare.client.particle

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import net.minecraft.client.renderer.ShaderInstance
import net.minecraft.resources.ResourceLocation
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterShadersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object BlastShaders {
   @SubscribeEvent
   public fun register(event: RegisterShadersEvent) {
      event.registerShader(
         ShaderInstance(event.getResourceProvider(), ResourceLocation("superbwarfare", "blast"), DefaultVertexFormat.PARTICLE),
         BlastShaders::register$lambda$0
      )
      event.registerShader(
         ShaderInstance(event.getResourceProvider(), ResourceLocation("superbwarfare", "heat_haze"), DefaultVertexFormat.POSITION_TEX_COLOR),
         BlastShaders::register$lambda$1
      )
      event.registerShader(
         ShaderInstance(event.getResourceProvider(), ResourceLocation("superbwarfare", "afterburner"), DefaultVertexFormat.POSITION_TEX_COLOR),
         BlastShaders::register$lambda$2
      )
   }

   @JvmStatic
   fun `register$lambda$0`(it: ShaderInstance) {
      BlastEffects.setShader(it)
   }

   @JvmStatic
   fun `register$lambda$1`(it: ShaderInstance) {
      AfterburnerPlumes.setShader(it)
   }

   @JvmStatic
   fun `register$lambda$2`(it: ShaderInstance) {
      AfterburnerPlumes.setAfterburnerShader(it)
   }
}
