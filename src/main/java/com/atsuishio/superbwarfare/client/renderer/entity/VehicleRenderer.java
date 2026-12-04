package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.api.vehicle.pose.VehiclePoseSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleDiagnostics;
import com.atsuishio.superbwarfare.client.ClientChassisPresentationTelemetry;
import com.atsuishio.superbwarfare.client.FarTerrainClient;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
import com.atsuishio.superbwarfare.client.camera.PilotNoseCamera;
import com.atsuishio.superbwarfare.client.renderer.AircraftCountermeasureEffects;
import com.atsuishio.superbwarfare.client.renderer.AircraftSurfaceSmoke;
import com.atsuishio.superbwarfare.client.renderer.AircraftWreckFire;
import com.atsuishio.superbwarfare.client.renderer.FarVehicleRenderer;
import com.atsuishio.superbwarfare.client.renderer.FriendlyVehicleMarker;
import com.atsuishio.superbwarfare.client.renderer.SmartTextureBrightener;
import com.atsuishio.superbwarfare.client.renderer.TextureBrightnessHandler;
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleLightSampling;
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderBackendContext;
import com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderBackendHost;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.RenderUtils;

public abstract class VehicleRenderer<T extends VehicleEntity & GeoAnimatable> extends GeoEntityRenderer<T> {
   @NotNull
   private final VehicleRenderBackendHost vehicleRenderBackendHost;
   @Nullable
   private VehicleEntity currentRenderEntity;
   @Nullable
   private VehicleRenderer.RenderFrame currentRenderFrame;
   @Nullable
   private VehicleChassisPresentation currentChassisPresentation;
   @Nullable
   private VehicleRenderer.BackendPass currentBackendPass;
   @NotNull
   private final IdentityHashMap<Object, Boolean> dogTagModels;

   public VehicleRenderer(@NotNull Context renderManager, @NotNull GeoModel<T> model) {
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      Intrinsics.checkNotNullParameter(model, "model");
      super(renderManager, model);
      this.vehicleRenderBackendHost = new VehicleRenderBackendHost(renderManager);
      this.dogTagModels = new IdentityHashMap<>();
   }

   @Nullable
   public RenderType getRenderType(@NotNull T vehicle, @NotNull ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(texture, "texture");
      return RenderType.entityTranslucent(this.getTextureLocation((T)vehicle));
   }

   protected int getSkyLightLevel(@NotNull T vehicle, @NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Level level = vehicle.level();
      Integer var4 = FarTerrainClient.lightOverride(LightLayer.SKY, pos);
      if (var4 != null) {
         int it = var4.intValue();
         int $i$a$-let-VehicleRenderer$getSkyLightLevel$1 = 0;
         return it;
      } else {
         Integer var10000 = VehicleLightSampling.INSTANCE
            .skyLightOverride(pos.getY(), level.getMinBuildHeight(), level.getMaxBuildHeight(), level.dimensionType().hasSkyLight());
         int native = var10000 != null ? var10000 : super.m_114508_(vehicle, pos);
         return native < 15
               && level.dimensionType().hasSkyLight()
               && level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)
               && pos.getY() >= level.getHeight(Types.WORLD_SURFACE, pos.getX(), pos.getZ())
            ? 15
            : native;
      }
   }

   protected int getBlockLightLevel(@NotNull T vehicle, @NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Level level = vehicle.level();
      if (vehicle.isOnFire()) {
         return 15;
      } else {
         Integer var4 = FarTerrainClient.lightOverride(LightLayer.BLOCK, pos);
         if (var4 != null) {
            int it = var4.intValue();
            int $i$a$-let-VehicleRenderer$getBlockLightLevel$1 = 0;
            return it;
         } else {
            Integer var10000 = VehicleLightSampling.INSTANCE
               .blockLightOverride(pos.getY(), level.getMinBuildHeight(), level.getMaxBuildHeight(), vehicle.isOnFire());
            return var10000 != null ? var10000 : super.m_6086_(vehicle, pos);
         }
      }
   }

   public void render(
      @NotNull T entityIn, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferIn, int packedLightIn
   ) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferIn, "bufferIn");
      FarVehicleRenderer.INSTANCE.markDrawn(entityIn);
      AircraftSurfaceSmoke.INSTANCE.observe(entityIn);
      AircraftWreckFire.INSTANCE.observe(entityIn);
      AircraftCountermeasureEffects.INSTANCE.observe(entityIn);
      VehicleEntity previousEntity = this.currentRenderEntity;
      VehicleRenderer.RenderFrame previousFrame = this.currentRenderFrame;
      VehicleChassisPresentation previousPresentation = this.currentChassisPresentation;
      this.currentRenderEntity = entityIn;
      ResourceLocation backendId = VehicleResource.getDefault(entityIn).getModel().getGeometryBackend();
      poseStack.pushPose();
      VehicleChassisPresentation presentation = FarVehicleClient.INSTANCE
         .renderPresentation(entityIn, partialTicks, entityIn.resolveChassisPresentation(partialTicks));
      this.currentChassisPresentation = presentation;
      Vec3 chassisOffset = presentation.getAnchor().subtract(entityIn.getLegacyInterpolatedPosition(partialTicks));
      float resolvedEntityYaw = presentation.getChassisYawDegrees();
      poseStack.translate(chassisOffset.x, chassisOffset.y, chassisOffset.z);
      VehicleRenderer var10000 = this;
      VehicleRenderer.RenderFrame var10001;
      if (backendId != null) {
         int $i$a$-let-VehicleRenderer$render$1 = 0;
         Pose entryPose = poseStack.last();
         var10001 = new VehicleRenderer.RenderFrame(
            entityIn, backendId, presentation, resolvedEntityYaw, new Matrix4f((Matrix4fc)entryPose.pose()), new Matrix3f((Matrix3fc)entryPose.normal())
         );
         var10000 = this;
      } else {
         var10001 = null;
      }

      var10000.currentRenderFrame = var10001;
      FarVehicleRenderer.VehicleFog farFog = FarVehicleRenderer.INSTANCE.beginVehicleFog(entityIn, bufferIn);

      try {
         ClientChassisPresentationTelemetry.recordRender(entityIn, presentation, partialTicks);
         FriendlyVehicleMarker.INSTANCE.render(entityIn, poseStack, bufferIn);
         FarVehicleDiagnostics.lighting(entityIn, packedLightIn);
         this.vehicleAxis((T)entityIn, poseStack, resolvedEntityYaw, partialTicks);
         super.m_7392_(entityIn, resolvedEntityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
      } finally {
         poseStack.popPose();
         this.currentRenderFrame = previousFrame;
         this.currentChassisPresentation = previousPresentation;
         this.currentRenderEntity = previousEntity;
         FarVehicleRenderer.INSTANCE.endVehicleFog(farFog);
      }
   }

   public void actuallyRender(
      @NotNull PoseStack poseStack,
      @NotNull T animatable,
      @NotNull BakedGeoModel model,
      @Nullable RenderType renderType,
      @NotNull MultiBufferSource bufferSource,
      @Nullable VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(animatable, "animatable");
      Intrinsics.checkNotNullParameter(model, "model");
      Intrinsics.checkNotNullParameter(bufferSource, "bufferSource");
      VehicleRenderer.RenderFrame var10000;
      if (this.currentRenderFrame != null) {
         VehicleRenderer.RenderFrame preVehicleAxisPose = this.currentRenderFrame;
         int $i$a$-takeIf-VehicleRenderer$actuallyRender$frame$1 = 0;
         var10000 = preVehicleAxisPose.getVehicle() == animatable ? preVehicleAxisPose : null;
      } else {
         var10000 = null;
      }

      VehicleRenderer.RenderFrame frame;
      label151: {
         frame = var10000;
         if (frame != null) {
            var32 = frame.getBackendId();
            if (var32 != null) {
               break label151;
            }
         }

         var32 = this.currentRenderEntity == animatable ? null : VehicleResource.getDefault(animatable).getModel().getGeometryBackend();
      }

      ResourceLocation backendId = var32;
      if (backendId == null) {
         VehicleRenderer.BackendPass previousPass = this.currentBackendPass;
         this.currentBackendPass = null;

         try {
            super.actuallyRender(
               poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
            );
         } finally {
            this.currentBackendPass = previousPass;
         }
      } else {
         label145: {
            if (frame != null) {
               var33 = frame.getPreVehicleAxisPose();
               if (var33 != null) {
                  break label145;
               }
            }

            var33 = new Matrix4f((Matrix4fc)poseStack.last().pose());
         }

         Matrix4f preVehicleAxisPose;
         label140: {
            preVehicleAxisPose = var33;
            if (frame != null) {
               var34 = frame.getPreVehicleAxisNormal();
               if (var34 != null) {
                  break label140;
               }
            }

            var34 = new Matrix3f((Matrix3fc)poseStack.last().normal());
         }

         Matrix3f preVehicleAxisNormal;
         label135: {
            preVehicleAxisNormal = var34;
            if (frame != null) {
               var35 = frame.getChassisPresentation();
               if (var35 != null) {
                  break label135;
               }
            }

            var35 = animatable.resolveChassisPresentation(partialTick);
         }

         VehicleChassisPresentation chassisPresentation = var35;
         VehicleRenderer.BackendPass backendPass = new VehicleRenderer.BackendPass(
            new VehicleRenderBackendContext(
               backendId,
               animatable,
               chassisPresentation,
               chassisPresentation.getChassisYawDegrees(),
               partialTick,
               poseStack,
               new Matrix4f((Matrix4fc)preVehicleAxisPose),
               new Matrix3f((Matrix3fc)preVehicleAxisNormal),
               bufferSource,
               model,
               renderType,
               buffer,
               this.getTextureLocation((T)animatable),
               isReRender,
               packedLight,
               packedOverlay
            ),
            false,
            false,
            6,
            null
         );
         VehicleRenderer.BackendPass previousPass = this.currentBackendPass;
         this.currentBackendPass = backendPass;

         try {
            super.actuallyRender(
               poseStack, animatable, model, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
            );
         } finally {
            this.currentBackendPass = previousPass;
         }
      }
   }

   public void renderRecursively(
      @NotNull PoseStack poseStack,
      @NotNull T animatable,
      @NotNull GeoBone bone,
      @Nullable RenderType renderType,
      @NotNull MultiBufferSource bufferSource,
      @Nullable VertexConsumer bufferIn,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(animatable, "animatable");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(bufferSource, "bufferSource");
      VehicleRenderer.BackendPass backendPass = this.currentBackendPass;
      if (backendPass != null) {
         if (!backendPass.getAttempted()) {
            backendPass.setAttempted(true);
            backendPass.setHandled(this.vehicleRenderBackendHost.render(backendPass.getContext()));
            label32:
            if (backendPass.getHandled()) {
               List var10000 = this.getRenderLayers();
               Intrinsics.checkNotNullExpressionValue(var10000, "getRenderLayers(...)");
               if (var10000.isEmpty()) {
                  Map name = this.dogTagModels;
                  Object key$iv = backendPass.getContext().getNativeModel();
                  int $i$f$getOrPut = 0;
                  Object value$iv = name.get(key$iv);
                  if (value$iv == null) {
                     int $i$a$-getOrPut-VehicleRenderer$renderRecursively$1 = 0;
                     List var10001 = backendPass.getContext().getNativeModel().topLevelBones();
                     Intrinsics.checkNotNullExpressionValue(var10001, "topLevelBones(...)");
                     Object answer$iv = this.hasDogTag(var10001);
                     name.put(key$iv, answer$iv);
                     var10000 = (List)answer$iv;
                  } else {
                     var10000 = (List)value$iv;
                  }

                  if (!(Boolean)var10000) {
                     break label32;
                  }
               }

               List var10003 = backendPass.getContext().getNativeModel().topLevelBones();
               Intrinsics.checkNotNullExpressionValue(var10003, "topLevelBones(...)");
               this.renderNativeBoneLifecycleOnly(
                  poseStack,
                  (T)animatable,
                  var10003,
                  backendPass.getContext().getNativeRenderType(),
                  bufferSource,
                  backendPass.getContext().getNativeVertexConsumer(),
                  backendPass.getContext().isReRender(),
                  backendPass.getContext().getPartialTick(),
                  packedLight,
                  backendPass.getContext().getPackedOverlay()
               );
            }
         }

         if (backendPass.getHandled()) {
            return;
         }
      }

      String namex = bone.getName();
      Intrinsics.checkNotNull(namex);
      if (StringsKt.endsWith$default(namex, "_dogTag", false, 2, null)) {
         bone.setHidden(true);
         VehicleDogTagRenderer.INSTANCE.render(poseStack, animatable, bone, bufferSource, packedLight, this.getTextureLocation((T)animatable));
      }

      super.renderRecursively(
         poseStack, animatable, bone, renderType, bufferSource, bufferIn, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha
      );
   }

   private final boolean hasDogTag(Iterable<? extends GeoBone> bones) {
      int $i$f$any = 0;
      boolean var9;
      if (bones instanceof Collection && ((Collection)bones).isEmpty()) {
         var9 = false;
      } else {
         Iterator var4 = bones.iterator();

         while (true) {
            if (!var4.hasNext()) {
               var9 = false;
               break;
            }

            label24: {
               Object element$iv = var4.next();
               GeoBone it = (GeoBone)element$iv;
               int $i$a$-any-VehicleRenderer$hasDogTag$1 = 0;
               String var10000 = it.getName();
               Intrinsics.checkNotNullExpressionValue(var10000, "getName(...)");
               if (!StringsKt.endsWith$default(var10000, "_dogTag", false, 2, null)) {
                  List var10001 = it.getChildBones();
                  Intrinsics.checkNotNullExpressionValue(var10001, "getChildBones(...)");
                  if (!this.hasDogTag(var10001)) {
                     var9 = false;
                     break label24;
                  }
               }

               var9 = true;
            }

            if (var9) {
               var9 = true;
               break;
            }
         }
      }

      return var9;
   }

   private final void renderNativeBoneLifecycleOnly(
      PoseStack poseStack,
      T animatable,
      Iterable<? extends GeoBone> bones,
      RenderType renderType,
      MultiBufferSource bufferSource,
      VertexConsumer buffer,
      boolean isReRender,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      for (GeoBone bone : bones) {
         poseStack.pushPose();
         String var10000 = bone.getName();
         Intrinsics.checkNotNullExpressionValue(var10000, "getName(...)");
         if (StringsKt.endsWith$default(var10000, "_dogTag", false, 2, null)) {
            bone.setHidden(true);
            VehicleDogTagRenderer.INSTANCE.render(poseStack, animatable, bone, bufferSource, packedLight, this.getTextureLocation((T)animatable));
         }

         RenderUtils.prepMatrixForBone(poseStack, (CoreGeoBone)bone);
         if (!isReRender) {
            this.applyRenderLayersForBone(poseStack, (GeoAnimatable)animatable, bone, renderType, bufferSource, buffer, partialTick, packedLight, packedOverlay);
         }

         if (!bone.isHidingChildren()) {
            List var10003 = bone.getChildBones();
            Intrinsics.checkNotNullExpressionValue(var10003, "getChildBones(...)");
            this.renderNativeBoneLifecycleOnly(
               poseStack, (T)animatable, var10003, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay
            );
         }

         poseStack.popPose();
      }
   }

   public void vehicleAxis(@NotNull T entityIn, @NotNull PoseStack poseStack, float entityYaw, float partialTicks) {
      Vec3 root;
      VehiclePoseSnapshot var10000;
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      root = new Vec3(0.0, entityIn.getRotateOffsetHeight(), 0.0);
      label33:
      if (!entityIn.getFlightStrategyOwnsAttitudeThisTick() && entityIn.resolveVehiclePoseProvider() != null) {
         if (this.currentChassisPresentation != null) {
            var10000 = this.currentChassisPresentation.getPose();
            if (var10000 != null) {
               break label33;
            }
         }

         var10000 = entityIn.getVehiclePoseSnapshot(partialTicks);
      } else {
         var10000 = null;
      }

      VehiclePoseSnapshot layeredPose = var10000;
      poseStack.rotateAround(Axis.YP.rotationDegrees(-entityYaw), (float)root.x, (float)root.y, (float)root.z);
      poseStack.rotateAround(
         Axis.XP.rotationDegrees(layeredPose != null ? layeredPose.getBasePitchDegrees() : entityIn.getPitch(partialTicks)),
         (float)root.x,
         (float)root.y,
         (float)root.z
      );
      poseStack.rotateAround(
         Axis.ZP.rotationDegrees(layeredPose != null ? layeredPose.getBaseRollDegrees() : entityIn.getRoll(partialTicks)),
         (float)root.x,
         (float)root.y,
         (float)root.z
      );
      if (layeredPose != null && !layeredPose.isExtensionIdentity()) {
         poseStack.translate(0.0, layeredPose.getVerticalOffset(), 0.0);
         poseStack.rotateAround(Axis.XP.rotationDegrees(layeredPose.getPitchDegrees()), (float)root.x, (float)root.y, (float)root.z);
         poseStack.rotateAround(Axis.ZP.rotationDegrees(layeredPose.getRollDegrees()), (float)root.x, (float)root.y, (float)root.z);
      }
   }

   public boolean shouldRender(@NotNull T vehicle, @NotNull Frustum pCamera, double pCamX, double pCamY, double pCamZ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(pCamera, "pCamera");
      if (PilotNoseCamera.hidesAirframe(vehicle)) {
         return false;
      } else if (!vehicle.shouldRender(pCamX, pCamY, pCamZ)) {
         return false;
      } else if (vehicle.noCulling) {
         return true;
      } else {
         AABB aabb = vehicle.getBoundingBoxForCulling().inflate(5.0);
         if (aabb.hasNaN() || aabb.getSize() == 0.0) {
            aabb = new AABB(vehicle.getX() - 8.0, vehicle.getY() - 6.0, vehicle.getZ() - 8.0, vehicle.getX() + 8.0, vehicle.getY() + 6.0, vehicle.getZ() + 8.0);
         }

         return pCamera.isVisible(aabb);
      }
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull T animatable) {
      Intrinsics.checkNotNullParameter(animatable, "animatable");
      boolean aircraft = animatable.getVehicleType() == VehicleType.AIRPLANE || animatable.getVehicleType() == VehicleType.HELICOPTER;
      boolean darkWreck = animatable.isWreck() && (!aircraft || animatable.getSympatheticDetonated());
      ResourceLocation explicitWreckTexture = darkWreck && !aircraft ? VehicleResource.getDefault(animatable).getModel().getWreckTexture() : null;
      ResourceLocation var10000 = explicitWreckTexture;
      if (explicitWreckTexture == null) {
         var10000 = super.m_5478_(animatable);
      }

      ResourceLocation res = var10000;
      if (ClientEventHandler.activeThermalImaging) {
         Intrinsics.checkNotNull(res);
         return SmartTextureBrightener.getSmartBrightenedTexture(res, 3.0F);
      } else if (darkWreck && explicitWreckTexture == null) {
         if (animatable.getVehicleType() != VehicleType.AIRPLANE && animatable.getVehicleType() != VehicleType.HELICOPTER) {
            TextureBrightnessHandler var9 = TextureBrightnessHandler.INSTANCE;
            Intrinsics.checkNotNull(res);
            var10000 = var9.getBrightenedTexture(res, 0.3F);
         } else if (animatable.getSympatheticDetonated()) {
            TextureBrightnessHandler var7 = TextureBrightnessHandler.INSTANCE;
            Intrinsics.checkNotNull(res);
            var10000 = var7.getBrightenedTexture(res, 0.7F);
         } else {
            Intrinsics.checkNotNull(res);
            var10000 = res;
         }

         return var10000;
      } else {
         Intrinsics.checkNotNull(res);
         return res;
      }
   }

   // $VF: synthetic method
   // $VF: bridge method
   public RenderType getRenderType(GeoAnimatable p0, ResourceLocation p1, MultiBufferSource p2, float p3) {
      return this.getRenderType((T)p0, p1, p2, p3);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public int m_114508_(Entity p0, BlockPos p1) {
      return this.getSkyLightLevel((T)p0, p1);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public int m_6086_(Entity p0, BlockPos p1) {
      return this.getBlockLightLevel((T)p0, p1);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void m_7392_(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((T)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void actuallyRender(
      PoseStack p0,
      Entity p1,
      BakedGeoModel p2,
      RenderType p3,
      MultiBufferSource p4,
      VertexConsumer p5,
      boolean p6,
      float p7,
      int p8,
      int p9,
      float p10,
      float p11,
      float p12,
      float p13
   ) {
      this.actuallyRender(p0, (T)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void actuallyRender(
      PoseStack p0,
      GeoAnimatable p1,
      BakedGeoModel p2,
      RenderType p3,
      MultiBufferSource p4,
      VertexConsumer p5,
      boolean p6,
      float p7,
      int p8,
      int p9,
      float p10,
      float p11,
      float p12,
      float p13
   ) {
      this.actuallyRender(p0, (T)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void renderRecursively(
      PoseStack p0,
      Entity p1,
      GeoBone p2,
      RenderType p3,
      MultiBufferSource p4,
      VertexConsumer p5,
      boolean p6,
      float p7,
      int p8,
      int p9,
      float p10,
      float p11,
      float p12,
      float p13
   ) {
      this.renderRecursively(p0, (T)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void renderRecursively(
      PoseStack p0,
      GeoAnimatable p1,
      GeoBone p2,
      RenderType p3,
      MultiBufferSource p4,
      VertexConsumer p5,
      boolean p6,
      float p7,
      int p8,
      int p9,
      float p10,
      float p11,
      float p12,
      float p13
   ) {
      this.renderRecursively(p0, (T)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public boolean m_5523_(Entity p0, Frustum p1, double p2, double p3, double p4) {
      return this.shouldRender((T)p0, p1, p2, p3, p4);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation m_5478_(Entity p0) {
      return this.getTextureLocation((T)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(GeoAnimatable p0) {
      return this.getTextureLocation((T)p0);
   }

      private static final class BackendPass {
      @NotNull
      private final VehicleRenderBackendContext context;
      private boolean attempted;
      private boolean handled;

      public BackendPass(@NotNull VehicleRenderBackendContext context, boolean attempted, boolean handled) {
         Intrinsics.checkNotNullParameter(context, "context");
         super();
         this.context = context;
         this.attempted = attempted;
         this.handled = handled;
      }

      // $VF: synthetic method
      public BackendPass(VehicleRenderBackendContext var1, boolean var2, boolean var3, int var4, DefaultConstructorMarker var5) {
         if ((var4 & 2) != 0) {
            var2 = false;
         }

         if ((var4 & 4) != 0) {
            var3 = false;
         }

         this(var1, var2, var3);
      }

      @NotNull
      public final VehicleRenderBackendContext getContext() {
         return this.context;
      }

      public final boolean getAttempted() {
         return this.attempted;
      }

      public final void setAttempted(boolean var1) {
         this.attempted = <set-?>;
      }

      public final boolean getHandled() {
         return this.handled;
      }

      public final void setHandled(boolean var1) {
         this.handled = <set-?>;
      }

      @NotNull
      public final VehicleRenderBackendContext component1() {
         return this.context;
      }

      public final boolean component2() {
         return this.attempted;
      }

      public final boolean component3() {
         return this.handled;
      }

      @NotNull
      public final VehicleRenderer.BackendPass copy(@NotNull VehicleRenderBackendContext context, boolean attempted, boolean handled) {
         Intrinsics.checkNotNullParameter(context, "context");
         return new VehicleRenderer.BackendPass(context, attempted, handled);
      }

      // $VF: synthetic method
      public static VehicleRenderer.BackendPass copy$default(
         VehicleRenderer.BackendPass var0, VehicleRenderBackendContext var1, boolean var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.context;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.attempted;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.handled;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "BackendPass(context=" + this.context + ", attempted=" + this.attempted + ", handled=" + this.handled + ")";
      }

      @Override
      public int hashCode() {
         int result = this.context.hashCode();
         result = result * 31 + Boolean.hashCode(this.attempted);
         return result * 31 + Boolean.hashCode(this.handled);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleRenderer.BackendPass var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.context, var2.context)) {
            return false;
         } else {
            return this.attempted != var2.attempted ? false : this.handled == var2.handled;
         }
      }
   }

      private static final class RenderFrame {
      @NotNull
      private final VehicleEntity vehicle;
      @NotNull
      private final ResourceLocation backendId;
      @NotNull
      private final VehicleChassisPresentation chassisPresentation;
      private final float entityYaw;
      @NotNull
      private final Matrix4f preVehicleAxisPose;
      @NotNull
      private final Matrix3f preVehicleAxisNormal;

      public RenderFrame(
         @NotNull VehicleEntity vehicle,
         @NotNull ResourceLocation backendId,
         @NotNull VehicleChassisPresentation chassisPresentation,
         float entityYaw,
         @NotNull Matrix4f preVehicleAxisPose,
         @NotNull Matrix3f preVehicleAxisNormal
      ) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(backendId, "backendId");
         Intrinsics.checkNotNullParameter(chassisPresentation, "chassisPresentation");
         Intrinsics.checkNotNullParameter(preVehicleAxisPose, "preVehicleAxisPose");
         Intrinsics.checkNotNullParameter(preVehicleAxisNormal, "preVehicleAxisNormal");
         super();
         this.vehicle = vehicle;
         this.backendId = backendId;
         this.chassisPresentation = chassisPresentation;
         this.entityYaw = entityYaw;
         this.preVehicleAxisPose = preVehicleAxisPose;
         this.preVehicleAxisNormal = preVehicleAxisNormal;
      }

      @NotNull
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      @NotNull
      public final ResourceLocation getBackendId() {
         return this.backendId;
      }

      @NotNull
      public final VehicleChassisPresentation getChassisPresentation() {
         return this.chassisPresentation;
      }

      public final float getEntityYaw() {
         return this.entityYaw;
      }

      @NotNull
      public final Matrix4f getPreVehicleAxisPose() {
         return this.preVehicleAxisPose;
      }

      @NotNull
      public final Matrix3f getPreVehicleAxisNormal() {
         return this.preVehicleAxisNormal;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.vehicle;
      }

      @NotNull
      public final ResourceLocation component2() {
         return this.backendId;
      }

      @NotNull
      public final VehicleChassisPresentation component3() {
         return this.chassisPresentation;
      }

      public final float component4() {
         return this.entityYaw;
      }

      @NotNull
      public final Matrix4f component5() {
         return this.preVehicleAxisPose;
      }

      @NotNull
      public final Matrix3f component6() {
         return this.preVehicleAxisNormal;
      }

      @NotNull
      public final VehicleRenderer.RenderFrame copy(
         @NotNull VehicleEntity vehicle,
         @NotNull ResourceLocation backendId,
         @NotNull VehicleChassisPresentation chassisPresentation,
         float entityYaw,
         @NotNull Matrix4f preVehicleAxisPose,
         @NotNull Matrix3f preVehicleAxisNormal
      ) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(backendId, "backendId");
         Intrinsics.checkNotNullParameter(chassisPresentation, "chassisPresentation");
         Intrinsics.checkNotNullParameter(preVehicleAxisPose, "preVehicleAxisPose");
         Intrinsics.checkNotNullParameter(preVehicleAxisNormal, "preVehicleAxisNormal");
         return new VehicleRenderer.RenderFrame(vehicle, backendId, chassisPresentation, entityYaw, preVehicleAxisPose, preVehicleAxisNormal);
      }

      // $VF: synthetic method
      public static VehicleRenderer.RenderFrame copy$default(
         VehicleRenderer.RenderFrame var0,
         VehicleEntity var1,
         ResourceLocation var2,
         VehicleChassisPresentation var3,
         float var4,
         Matrix4f var5,
         Matrix3f var6,
         int var7,
         Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.vehicle;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.backendId;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.chassisPresentation;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.entityYaw;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.preVehicleAxisPose;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.preVehicleAxisNormal;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "RenderFrame(vehicle="
            + this.vehicle
            + ", backendId="
            + this.backendId
            + ", chassisPresentation="
            + this.chassisPresentation
            + ", entityYaw="
            + this.entityYaw
            + ", preVehicleAxisPose="
            + this.preVehicleAxisPose
            + ", preVehicleAxisNormal="
            + this.preVehicleAxisNormal
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicle.hashCode();
         result = result * 31 + this.backendId.hashCode();
         result = result * 31 + this.chassisPresentation.hashCode();
         result = result * 31 + Float.hashCode(this.entityYaw);
         result = result * 31 + this.preVehicleAxisPose.hashCode();
         return result * 31 + this.preVehicleAxisNormal.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleRenderer.RenderFrame var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
            return false;
         } else if (!Intrinsics.areEqual(this.backendId, var2.backendId)) {
            return false;
         } else if (!Intrinsics.areEqual(this.chassisPresentation, var2.chassisPresentation)) {
            return false;
         } else if (Float.compare(this.entityYaw, var2.entityYaw) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.preVehicleAxisPose, var2.preVehicleAxisPose)
               ? false
               : Intrinsics.areEqual(this.preVehicleAxisNormal, var2.preVehicleAxisNormal);
         }
      }
   }
}
