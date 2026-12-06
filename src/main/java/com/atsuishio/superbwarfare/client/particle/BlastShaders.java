package com.atsuishio.superbwarfare.client.particle;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class BlastShaders {
   @NotNull
   public static final BlastShaders INSTANCE = new BlastShaders();

   private BlastShaders() {
   }

   @SubscribeEvent
   public static void __sub_register_1(@NotNull RegisterShadersEvent event) {
      INSTANCE.register(event);
   }

   public final void register(@NotNull RegisterShadersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      try {
         event.registerShader(
            new ShaderInstance(event.getResourceProvider(), new ResourceLocation("superbwarfare", "blast"), DefaultVertexFormat.PARTICLE),
            BlastShaders::register$lambda$0
         );
         event.registerShader(
            new ShaderInstance(event.getResourceProvider(), new ResourceLocation("superbwarfare", "heat_haze"), DefaultVertexFormat.POSITION_TEX_COLOR),
            BlastShaders::register$lambda$1
         );
         event.registerShader(
            new ShaderInstance(event.getResourceProvider(), new ResourceLocation("superbwarfare", "afterburner"), DefaultVertexFormat.POSITION_TEX_COLOR),
            BlastShaders::register$lambda$2
         );
      } catch (java.io.IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
   }

   private static final void register$lambda$0(ShaderInstance it) {
      BlastEffects.setShader(it);
   }

   private static final void register$lambda$1(ShaderInstance it) {
      AfterburnerPlumes.setShader(it);
   }

   private static final void register$lambda$2(ShaderInstance it) {
      AfterburnerPlumes.setAfterburnerShader(it);
   }
}
