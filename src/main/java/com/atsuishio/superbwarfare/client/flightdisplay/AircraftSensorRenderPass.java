package com.atsuishio.superbwarfare.client.flightdisplay;

import com.atsuishio.superbwarfare.client.renderer.FarVehicleRenderer;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.mixins.AircraftSensorCameraAccess;
import com.atsuishio.superbwarfare.mixins.AircraftSensorGameRendererAccess;
import com.atsuishio.superbwarfare.mixins.AircraftSensorMinecraftAccess;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class AircraftSensorRenderPass {
   private static boolean rendering;

   private AircraftSensorRenderPass() {
   }

   public static boolean active() {
      return rendering;
   }

   public static Runnable saveGraphicsState() {
      AircraftSensorRenderPass.GlState state = new AircraftSensorRenderPass.GlState();
      return state::restore;
   }

   public static boolean render(RenderTarget target, Vec3 eye, Vec3 direction, float partialTick, float fov) {
      Minecraft mc = Minecraft.getInstance();
      if (!rendering && mc.level != null && mc.player != null && Float.isFinite(partialTick) && !(direction.lengthSqr() < 1.0E-8)) {
         RenderSystem.assertOnRenderThread();
         Camera oldCamera = mc.gameRenderer.getMainCamera();
         RenderTarget oldTarget = mc.getMainRenderTarget();
         float oldDistance = mc.gameRenderer.getRenderDistance();
         boolean oldPanoramic = mc.gameRenderer.isPanoramicMode();
         Matrix4f oldView = ClientEventHandler.modelViewMatrix;
         Matrix4f oldProjection = ClientEventHandler.projectionMatrix;
         boolean oldThermal = ClientEventHandler.activeThermalImaging;
         AircraftSensorRenderPass.GlState gl = new AircraftSensorRenderPass.GlState();
         PoseStack modelView = RenderSystem.getModelViewStack();
         Pose base = modelView.last();
         Runnable restoreLevel = null;
         Runnable restoreFar = FarVehicleRenderer.beginSensorPass();
         rendering = true;

         boolean var25;
         try {
            Camera camera = new Camera();
            AircraftSensorCameraAccess access = (AircraftSensorCameraAccess)camera;
            access.sbw$setSensorInitialized(true);
            access.sbw$setSensorLevel(mc.level);
            access.sbw$setSensorEntity(mc.player);
            access.sbw$setSensorDetached(true);
            float yaw = (float)Math.toDegrees(Math.atan2(-direction.x, direction.z));
            float pitch = (float)Math.toDegrees(Math.atan2(-direction.y, Math.hypot(direction.x, direction.z)));
            access.sbw$setSensorRotation(yaw, pitch);
            access.sbw$setSensorPosition(eye.x, eye.y, eye.z);
            restoreLevel = ((AircraftSensorLevelAccess)mc.levelRenderer).sbw$beginSensorPass(eye);
            ((AircraftSensorMinecraftAccess)mc).sbw$setSensorRenderTarget(target);
            ((AircraftSensorGameRendererAccess)mc.gameRenderer).sbw$setSensorCamera(camera);
            mc.gameRenderer.setPanoramicMode(true);
            float far = Math.max(32, mc.options.getEffectiveRenderDistance() * 16);
            ((AircraftSensorGameRendererAccess)mc.gameRenderer).sbw$setSensorRenderDistance(far);
            ClientEventHandler.activeThermalImaging = false;
            target.bindWrite(true);
            RenderSystem.disableScissor();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            modelView.pushPose();
            modelView.setIdentity();
            RenderSystem.applyModelViewMatrix();
            Matrix4f projection = new Matrix4f().setPerspective((float)Math.toRadians(fov), (float)target.width / target.height, 0.05F, far * 4.0F);
            RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
            PoseStack view = new PoseStack();
            view.mulPose(Axis.XP.rotationDegrees(pitch));
            view.mulPose(Axis.YP.rotationDegrees(yaw + 180.0F));
            RenderSystem.setInverseViewRotationMatrix(new Matrix3f(view.last().normal()).invert());
            mc.gameRenderer.lightTexture().updateLightTexture(partialTick);
            mc.levelRenderer.prepareCullFrustum(view, eye, projection);
            mc.getProfiler().push("aircraft_sensor");

            try {
               mc.levelRenderer.renderLevel(view, partialTick, 0L, false, camera, mc.gameRenderer, mc.gameRenderer.lightTexture(), projection);
               mc.renderBuffers().bufferSource().endBatch();
            } finally {
               mc.getProfiler().pop();
            }

            var25 = true;
         } finally {
            try {
               try {
                  if (restoreLevel != null) {
                     restoreLevel.run();
                  }
               } finally {
                  ((AircraftSensorGameRendererAccess)mc.gameRenderer).sbw$setSensorCamera(oldCamera);
                  ((AircraftSensorGameRendererAccess)mc.gameRenderer).sbw$setSensorRenderDistance(oldDistance);
                  mc.gameRenderer.setPanoramicMode(oldPanoramic);
                  ((AircraftSensorMinecraftAccess)mc).sbw$setSensorRenderTarget(oldTarget);
                  ClientEventHandler.modelViewMatrix = oldView;
                  ClientEventHandler.projectionMatrix = oldProjection;
                  ClientEventHandler.activeThermalImaging = oldThermal;

                  try {
                     mc.getEntityRenderDispatcher().prepare(mc.level, oldCamera, mc.crosshairPickEntity);
                     mc.getBlockEntityRenderDispatcher().prepare(mc.level, oldCamera, mc.hitResult);

                     while (modelView.last() != base) {
                        modelView.popPose();
                     }

                     RenderSystem.applyModelViewMatrix();
                  } finally {
                     gl.restore();
                  }
               }
            } finally {
               try {
                  restoreFar.run();
               } finally {
                  rendering = false;
               }
            }
         }

         return var25;
      } else {
         return false;
      }
   }

   private static final class GlState {
      final Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
      final Matrix3f inverse = new Matrix3f(RenderSystem.getInverseViewRotationMatrix());
      final VertexSorting sorting = RenderSystem.getVertexSorting();
      final ShaderInstance shader = RenderSystem.getShader();
      final float[] color = (float[])RenderSystem.getShaderColor().clone();
      final float[] fog = (float[])RenderSystem.getShaderFogColor().clone();
      final float fogStart = RenderSystem.getShaderFogStart();
      final float fogEnd = RenderSystem.getShaderFogEnd();
      final FogShape fogShape = RenderSystem.getShaderFogShape();
      final boolean depth = GL11.glIsEnabled(2929);
      final boolean blend = GL11.glIsEnabled(3042);
      final boolean cull = GL11.glIsEnabled(2884);
      final boolean scissor = GL11.glIsEnabled(3089);
      final boolean depthWrite = GL11.glGetBoolean(2930);
      final int draw = GL11.glGetInteger(36006);
      final int read = GL11.glGetInteger(36010);
      final int activeTexture = GL11.glGetInteger(34016);
      final int srcRgb = GL11.glGetInteger(32969);
      final int dstRgb = GL11.glGetInteger(32968);
      final int srcAlpha = GL11.glGetInteger(32971);
      final int dstAlpha = GL11.glGetInteger(32970);
      final int[] viewport = new int[4];
      final int[] scissorBox = new int[4];
      final int[] textures = new int[12];
      final float[] clearColor = new float[4];

      GlState() {
         GL11.glGetIntegerv(2978, this.viewport);
         GL11.glGetIntegerv(3088, this.scissorBox);
         GL11.glGetFloatv(3106, this.clearColor);

         for (int i = 0; i < this.textures.length; i++) {
            this.textures[i] = RenderSystem.getShaderTexture(i);
         }
      }

      void restore() {
         RenderSystem.setProjectionMatrix(this.projection, this.sorting);
         RenderSystem.setInverseViewRotationMatrix(this.inverse);
         RenderSystem.setShader(() -> this.shader);
         RenderSystem.setShaderColor(this.color[0], this.color[1], this.color[2], this.color[3]);
         RenderSystem.setShaderFogStart(this.fogStart);
         RenderSystem.setShaderFogEnd(this.fogEnd);
         RenderSystem.setShaderFogColor(this.fog[0], this.fog[1], this.fog[2], this.fog[3]);
         RenderSystem.setShaderFogShape(this.fogShape);
         RenderSystem.clearColor(this.clearColor[0], this.clearColor[1], this.clearColor[2], this.clearColor[3]);

         for (int i = 0; i < this.textures.length; i++) {
            RenderSystem.setShaderTexture(i, this.textures[i]);
         }

         RenderSystem.activeTexture(this.activeTexture);
         if (this.depth) {
            RenderSystem.enableDepthTest();
         } else {
            RenderSystem.disableDepthTest();
         }

         if (this.blend) {
            RenderSystem.enableBlend();
         } else {
            RenderSystem.disableBlend();
         }

         if (this.cull) {
            RenderSystem.enableCull();
         } else {
            RenderSystem.disableCull();
         }

         RenderSystem.depthMask(this.depthWrite);
         RenderSystem.blendFuncSeparate(this.srcRgb, this.dstRgb, this.srcAlpha, this.dstAlpha);
         if (this.scissor) {
            RenderSystem.enableScissor(this.scissorBox[0], this.scissorBox[1], this.scissorBox[2], this.scissorBox[3]);
         } else {
            RenderSystem.disableScissor();
         }

         GL30.glBindFramebuffer(36009, this.draw);
         GL30.glBindFramebuffer(36008, this.read);
         RenderSystem.viewport(this.viewport[0], this.viewport[1], this.viewport[2], this.viewport[3]);
      }
   }
}
