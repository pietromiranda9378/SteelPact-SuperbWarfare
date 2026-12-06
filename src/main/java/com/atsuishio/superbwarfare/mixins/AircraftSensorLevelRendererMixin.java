package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorLevelAccess;
import com.atsuishio.superbwarfare.client.flightdisplay.AircraftSensorRenderPass;
import com.mojang.blaze3d.pipeline.RenderTarget;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class AircraftSensorLevelRendererMixin implements AircraftSensorLevelAccess {
   @Shadow
   @Final
   private ObjectArrayList<?> renderChunksInFrustum;
   @Shadow
   private Frustum cullingFrustum;
   @Shadow
   private Frustum capturedFrustum;
   @Shadow
   private boolean captureFrustum;
   @Shadow
   private PostChain entityEffect;
   @Shadow
   private PostChain transparencyChain;
   @Shadow
   private RenderTarget entityTarget;
   @Shadow
   private RenderTarget translucentTarget;
   @Shadow
   private RenderTarget itemEntityTarget;
   @Shadow
   private RenderTarget particlesTarget;
   @Shadow
   private RenderTarget weatherTarget;
   @Shadow
   private RenderTarget cloudsTarget;
   @Shadow
   private double xTransparentOld;
   @Shadow
   private double yTransparentOld;
   @Shadow
   private double zTransparentOld;

   @Shadow
   protected abstract void applyFrustum(Frustum var1);

   @Override
   public Runnable sbw$beginSensorPass(Vec3 eye) {
      ObjectArrayList oldChunks = new ObjectArrayList(this.renderChunksInFrustum);
      Frustum oldCull = this.cullingFrustum;
      Frustum oldCapture = this.capturedFrustum;
      boolean oldCaptureRequested = this.captureFrustum;
      PostChain oldEntity = this.entityEffect;
      PostChain oldTransparency = this.transparencyChain;
      RenderTarget[] targets = new RenderTarget[]{this.entityTarget, this.translucentTarget, this.itemEntityTarget, this.particlesTarget, this.weatherTarget, this.cloudsTarget};
      double oldX = this.xTransparentOld;
      double oldY = this.yTransparentOld;
      double oldZ = this.zTransparentOld;
      this.capturedFrustum = null;
      this.captureFrustum = false;
      this.entityEffect = null;
      this.transparencyChain = null;
      this.entityTarget = null;
      this.translucentTarget = null;
      this.itemEntityTarget = null;
      this.particlesTarget = null;
      this.weatherTarget = null;
      this.cloudsTarget = null;
      this.xTransparentOld = eye.x;
      this.yTransparentOld = eye.y;
      this.zTransparentOld = eye.z;
      return () -> {
         this.cullingFrustum = oldCull;
         this.capturedFrustum = oldCapture;
         this.captureFrustum = oldCaptureRequested;
         this.renderChunksInFrustum.clear();
         this.renderChunksInFrustum.addAll(oldChunks);
         this.entityEffect = oldEntity;
         this.transparencyChain = oldTransparency;
         this.entityTarget = targets[0];
         this.translucentTarget = targets[1];
         this.itemEntityTarget = targets[2];
         this.particlesTarget = targets[3];
         this.weatherTarget = targets[4];
         this.cloudsTarget = targets[5];
         this.xTransparentOld = oldX;
         this.yTransparentOld = oldY;
         this.zTransparentOld = oldZ;
      };
   }

   @Inject(method = "setupRender", at = @At("HEAD"), cancellable = true)
   private void sbw$sensorCull(Camera camera, Frustum frustum, boolean captured, boolean spectator, CallbackInfo ci) {
      if (AircraftSensorRenderPass.active()) {
         this.applyFrustum(new Frustum(frustum));
         ci.cancel();
      }
   }

   @Inject(method = "compileChunks", at = @At("HEAD"), cancellable = true)
   private void sbw$keepMainChunkCompilation(Camera camera, CallbackInfo ci) {
      if (AircraftSensorRenderPass.active()) {
         ci.cancel();
      }
   }
}
