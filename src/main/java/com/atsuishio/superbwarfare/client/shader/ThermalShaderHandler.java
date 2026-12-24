package com.atsuishio.superbwarfare.client.shader;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ThermalShaderHandler implements ResourceManagerReloadListener {
   @NotNull
   public static final ThermalShaderHandler.Companion Companion = new ThermalShaderHandler.Companion(null);
   @NotNull
   private static final ResourceLocation THERMAL_EFFECT = Mod.Companion.loc("shaders/post/thermal.json");
   private static boolean isActive;
   @Nullable
   private static PostChain thermalChain;
   private static int lastWidth;
   private static int lastHeight;
   private static boolean seeThroughWalls;

   public void onResourceManagerReload(@NotNull ResourceManager resourceManager) {
      Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
      Companion.cleanup();
   }

   @JvmStatic
   public static final void setSeeThroughWalls(boolean seeThrough) {
      Companion.setSeeThroughWalls(seeThrough);
   }

   @JvmStatic
   public static final void setActive(boolean active) {
      Companion.setActive(active);
   }

   @JvmStatic
   public static final boolean isActive() {
      return Companion.isActive();
   }

   @EventBusSubscriber(value = Dist.CLIENT, bus = Bus.FORGE)
      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void setSeeThroughWalls(boolean seeThrough) {
         ThermalShaderHandler.seeThroughWalls = seeThrough;
      }

      @JvmStatic
      public final void setActive(boolean active) {
         if (ThermalShaderHandler.isActive != active) {
            ThermalShaderHandler.isActive = active;
            if (!active) {
               this.cleanup();
            }
         }
      }

      private final void cleanup() {
         if (ThermalShaderHandler.thermalChain != null) {
            PostChain var10000 = ThermalShaderHandler.thermalChain;
            Intrinsics.checkNotNull(var10000);
            var10000.close();
            ThermalShaderHandler.thermalChain = null;
         }
      }

      @JvmStatic
      public final boolean isActive() {
         return ThermalShaderHandler.isActive;
      }

      @SubscribeEvent
      public static void __sub_onThermalShaderRenderLevel_1(@NotNull RenderLevelStageEvent event) {
         Companion.onThermalShaderRenderLevel(event);
      }

      public final void onThermalShaderRenderLevel(@NotNull RenderLevelStageEvent event) {
         Intrinsics.checkNotNullParameter(event, "event");
         RenderSystem.setShaderGameTime(0L, event.getPartialTick());
         if (ThermalShaderHandler.isActive) {
            if (event.getStage() == Stage.AFTER_ENTITIES) {
               PoseStack var10001 = event.getPoseStack();
               Intrinsics.checkNotNullExpressionValue(var10001, "getPoseStack(...)");
               this.prepareAndRenderEntities(var10001, event.getPartialTick());
            } else if (event.getStage() == Stage.AFTER_LEVEL) {
               this.applyPostProcess(event.getPartialTick());
            }
         }
      }

      private final boolean ensureChain(Minecraft mc) {
         if (ThermalShaderHandler.thermalChain == null) {
            try {
               ThermalShaderHandler.thermalChain = new PostChain(
                  mc.textureManager, mc.getResourceManager(), mc.getMainRenderTarget(), ThermalShaderHandler.THERMAL_EFFECT
               );
               PostChain var10000 = ThermalShaderHandler.thermalChain;
               Intrinsics.checkNotNull(var10000);
               var10000.resize(mc.getWindow().getWidth(), mc.getWindow().getHeight());
               ThermalShaderHandler.lastWidth = mc.getWindow().getWidth();
               ThermalShaderHandler.lastHeight = mc.getWindow().getHeight();
            } catch (Exception var3) {
               var3.printStackTrace();
               ThermalShaderHandler.isActive = false;
               return false;
            }
         }

         if (ThermalShaderHandler.lastWidth != mc.getWindow().getWidth() || ThermalShaderHandler.lastHeight != mc.getWindow().getHeight()) {
            ThermalShaderHandler.lastWidth = mc.getWindow().getWidth();
            ThermalShaderHandler.lastHeight = mc.getWindow().getHeight();
            PostChain var4 = ThermalShaderHandler.thermalChain;
            Intrinsics.checkNotNull(var4);
            var4.resize(ThermalShaderHandler.lastWidth, ThermalShaderHandler.lastHeight);
         }

         return true;
      }

      private final void prepareAndRenderEntities(PoseStack poseStack, float partialTick) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null) {
            Intrinsics.checkNotNull(mc);
            if (this.ensureChain(mc)) {
               PostChain var10000 = ThermalShaderHandler.thermalChain;
               Intrinsics.checkNotNull(var10000);
               RenderTarget var7 = var10000.getTempTarget("thermal_buffer");
               if (var7 != null) {
                  RenderTarget thermalBuffer = var7;
                  thermalBuffer.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
                  thermalBuffer.clear(Minecraft.ON_OSX);
                  if (!ThermalShaderHandler.seeThroughWalls) {
                     RenderTarget mainTarget = mc.getMainRenderTarget();
                     if (mainTarget.isStencilEnabled() && !thermalBuffer.isStencilEnabled()) {
                        thermalBuffer.enableStencil();
                     }
                     // Only blit depth when stencil/depth attachment formats match (prevents GL_INVALID_OPERATION 1282 spam)
                     if (thermalBuffer.isStencilEnabled() == mainTarget.isStencilEnabled()) {
                        try {
                           thermalBuffer.copyDepthFrom(mainTarget);
                        } catch (Throwable var6) {
                           ThermalShaderHandler.seeThroughWalls = true;
                        }
                     } else {
                        ThermalShaderHandler.seeThroughWalls = true;
                     }
                  }

                  thermalBuffer.bindWrite(true);
                  poseStack.pushPose();
                  BufferSource bufferSource = mc.renderBuffers().bufferSource();
                  RenderSystem.enablePolygonOffset();
                  RenderSystem.polygonOffset(-1.0F, -1.0F);
                  mc.getEntityRenderDispatcher().setRenderShadow(false);
                  bufferSource.endBatch();
                  RenderSystem.disablePolygonOffset();
                  poseStack.popPose();
                  mc.getMainRenderTarget().bindWrite(true);
               }
            }
         }
      }

      private final void applyPostProcess(float partialTick) {
         if (ThermalShaderHandler.thermalChain != null) {
            try {
               PostChain var10000 = ThermalShaderHandler.thermalChain;
               Intrinsics.checkNotNull(var10000);
               var10000.process(partialTick);
            } catch (Exception var3) {
               this.cleanup();
            }

            MinecraftUtil.getMc().getMainRenderTarget().bindWrite(true);
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
