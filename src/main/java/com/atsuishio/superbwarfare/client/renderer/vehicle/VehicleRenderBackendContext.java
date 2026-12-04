package com.atsuishio.superbwarfare.client.renderer.vehicle;

import com.atsuishio.superbwarfare.api.vehicle.pose.VehicleChassisPresentation;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;

public final class VehicleRenderBackendContext {
   @NotNull
   private final ResourceLocation backendId;
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final VehicleChassisPresentation chassisPresentation;
   private final float entityYaw;
   private final float partialTick;
   @NotNull
   private final PoseStack poseStack;
   @NotNull
   private final Matrix4f preVehicleAxisPose;
   @NotNull
   private final Matrix3f preVehicleAxisNormal;
   @NotNull
   private final MultiBufferSource bufferSource;
   @NotNull
   private final BakedGeoModel nativeModel;
   @Nullable
   private final RenderType nativeRenderType;
   @Nullable
   private final VertexConsumer nativeVertexConsumer;
   @NotNull
   private final ResourceLocation resolvedTexture;
   private final boolean isReRender;
   private final int packedLight;
   private final int packedOverlay;

   public VehicleRenderBackendContext(
      @NotNull ResourceLocation backendId,
      @NotNull VehicleEntity vehicle,
      @NotNull VehicleChassisPresentation chassisPresentation,
      float entityYaw,
      float partialTick,
      @NotNull PoseStack poseStack,
      @NotNull Matrix4f preVehicleAxisPose,
      @NotNull Matrix3f preVehicleAxisNormal,
      @NotNull MultiBufferSource bufferSource,
      @NotNull BakedGeoModel nativeModel,
      @Nullable RenderType nativeRenderType,
      @Nullable VertexConsumer nativeVertexConsumer,
      @NotNull ResourceLocation resolvedTexture,
      boolean isReRender,
      int packedLight,
      int packedOverlay
   ) {
      super();
      Intrinsics.checkNotNullParameter(backendId, "backendId");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(chassisPresentation, "chassisPresentation");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(preVehicleAxisPose, "preVehicleAxisPose");
      Intrinsics.checkNotNullParameter(preVehicleAxisNormal, "preVehicleAxisNormal");
      Intrinsics.checkNotNullParameter(bufferSource, "bufferSource");
      Intrinsics.checkNotNullParameter(nativeModel, "nativeModel");
      Intrinsics.checkNotNullParameter(resolvedTexture, "resolvedTexture");
      this.backendId = backendId;
      this.vehicle = vehicle;
      this.chassisPresentation = chassisPresentation;
      this.entityYaw = entityYaw;
      this.partialTick = partialTick;
      this.poseStack = poseStack;
      this.preVehicleAxisPose = preVehicleAxisPose;
      this.preVehicleAxisNormal = preVehicleAxisNormal;
      this.bufferSource = bufferSource;
      this.nativeModel = nativeModel;
      this.nativeRenderType = nativeRenderType;
      this.nativeVertexConsumer = nativeVertexConsumer;
      this.resolvedTexture = resolvedTexture;
      this.isReRender = isReRender;
      this.packedLight = packedLight;
      this.packedOverlay = packedOverlay;
   }

   @NotNull
   public final ResourceLocation getBackendId() {
      return this.backendId;
   }

   @NotNull
   public final VehicleEntity getVehicle() {
      return this.vehicle;
   }

   @NotNull
   public final VehicleChassisPresentation getChassisPresentation() {
      return this.chassisPresentation;
   }

   public final float getEntityYaw() {
      return this.entityYaw;
   }

   public final float getPartialTick() {
      return this.partialTick;
   }

   @NotNull
   public final PoseStack getPoseStack() {
      return this.poseStack;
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
   public final MultiBufferSource getBufferSource() {
      return this.bufferSource;
   }

   @NotNull
   public final BakedGeoModel getNativeModel() {
      return this.nativeModel;
   }

   @Nullable
   public final RenderType getNativeRenderType() {
      return this.nativeRenderType;
   }

   @Nullable
   public final VertexConsumer getNativeVertexConsumer() {
      return this.nativeVertexConsumer;
   }

   @NotNull
   public final ResourceLocation getResolvedTexture() {
      return this.resolvedTexture;
   }

   public final boolean isReRender() {
      return this.isReRender;
   }

   public final int getPackedLight() {
      return this.packedLight;
   }

   public final int getPackedOverlay() {
      return this.packedOverlay;
   }

   @NotNull
   public final ResourceLocation component1() {
      return this.backendId;
   }

   @NotNull
   public final VehicleEntity component2() {
      return this.vehicle;
   }

   @NotNull
   public final VehicleChassisPresentation component3() {
      return this.chassisPresentation;
   }

   public final float component4() {
      return this.entityYaw;
   }

   public final float component5() {
      return this.partialTick;
   }

   @NotNull
   public final PoseStack component6() {
      return this.poseStack;
   }

   @NotNull
   public final Matrix4f component7() {
      return this.preVehicleAxisPose;
   }

   @NotNull
   public final Matrix3f component8() {
      return this.preVehicleAxisNormal;
   }

   @NotNull
   public final MultiBufferSource component9() {
      return this.bufferSource;
   }

   @NotNull
   public final BakedGeoModel component10() {
      return this.nativeModel;
   }

   @Nullable
   public final RenderType component11() {
      return this.nativeRenderType;
   }

   @Nullable
   public final VertexConsumer component12() {
      return this.nativeVertexConsumer;
   }

   @NotNull
   public final ResourceLocation component13() {
      return this.resolvedTexture;
   }

   public final boolean component14() {
      return this.isReRender;
   }

   public final int component15() {
      return this.packedLight;
   }

   public final int component16() {
      return this.packedOverlay;
   }

   @NotNull
   public final VehicleRenderBackendContext copy(
      @NotNull ResourceLocation backendId,
      @NotNull VehicleEntity vehicle,
      @NotNull VehicleChassisPresentation chassisPresentation,
      float entityYaw,
      float partialTick,
      @NotNull PoseStack poseStack,
      @NotNull Matrix4f preVehicleAxisPose,
      @NotNull Matrix3f preVehicleAxisNormal,
      @NotNull MultiBufferSource bufferSource,
      @NotNull BakedGeoModel nativeModel,
      @Nullable RenderType nativeRenderType,
      @Nullable VertexConsumer nativeVertexConsumer,
      @NotNull ResourceLocation resolvedTexture,
      boolean isReRender,
      int packedLight,
      int packedOverlay
   ) {
      Intrinsics.checkNotNullParameter(backendId, "backendId");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(chassisPresentation, "chassisPresentation");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(preVehicleAxisPose, "preVehicleAxisPose");
      Intrinsics.checkNotNullParameter(preVehicleAxisNormal, "preVehicleAxisNormal");
      Intrinsics.checkNotNullParameter(bufferSource, "bufferSource");
      Intrinsics.checkNotNullParameter(nativeModel, "nativeModel");
      Intrinsics.checkNotNullParameter(resolvedTexture, "resolvedTexture");
      return new VehicleRenderBackendContext(
         backendId,
         vehicle,
         chassisPresentation,
         entityYaw,
         partialTick,
         poseStack,
         preVehicleAxisPose,
         preVehicleAxisNormal,
         bufferSource,
         nativeModel,
         nativeRenderType,
         nativeVertexConsumer,
         resolvedTexture,
         isReRender,
         packedLight,
         packedOverlay
      );
   }

   // $VF: synthetic method
   public static VehicleRenderBackendContext copy$default(
      VehicleRenderBackendContext var0,
      ResourceLocation var1,
      VehicleEntity var2,
      VehicleChassisPresentation var3,
      float var4,
      float var5,
      PoseStack var6,
      Matrix4f var7,
      Matrix3f var8,
      MultiBufferSource var9,
      BakedGeoModel var10,
      RenderType var11,
      VertexConsumer var12,
      ResourceLocation var13,
      boolean var14,
      int var15,
      int var16,
      int var17,
      Object var18
   ) {
      if ((var17 & 1) != 0) {
         var1 = var0.backendId;
      }

      if ((var17 & 2) != 0) {
         var2 = var0.vehicle;
      }

      if ((var17 & 4) != 0) {
         var3 = var0.chassisPresentation;
      }

      if ((var17 & 8) != 0) {
         var4 = var0.entityYaw;
      }

      if ((var17 & 16) != 0) {
         var5 = var0.partialTick;
      }

      if ((var17 & 32) != 0) {
         var6 = var0.poseStack;
      }

      if ((var17 & 64) != 0) {
         var7 = var0.preVehicleAxisPose;
      }

      if ((var17 & 128) != 0) {
         var8 = var0.preVehicleAxisNormal;
      }

      if ((var17 & 256) != 0) {
         var9 = var0.bufferSource;
      }

      if ((var17 & 512) != 0) {
         var10 = var0.nativeModel;
      }

      if ((var17 & 1024) != 0) {
         var11 = var0.nativeRenderType;
      }

      if ((var17 & 2048) != 0) {
         var12 = var0.nativeVertexConsumer;
      }

      if ((var17 & 4096) != 0) {
         var13 = var0.resolvedTexture;
      }

      if ((var17 & 8192) != 0) {
         var14 = var0.isReRender;
      }

      if ((var17 & 16384) != 0) {
         var15 = var0.packedLight;
      }

      if ((var17 & 32768) != 0) {
         var16 = var0.packedOverlay;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleRenderBackendContext(backendId="
         + this.backendId
         + ", vehicle="
         + this.vehicle
         + ", chassisPresentation="
         + this.chassisPresentation
         + ", entityYaw="
         + this.entityYaw
         + ", partialTick="
         + this.partialTick
         + ", poseStack="
         + this.poseStack
         + ", preVehicleAxisPose="
         + this.preVehicleAxisPose
         + ", preVehicleAxisNormal="
         + this.preVehicleAxisNormal
         + ", bufferSource="
         + this.bufferSource
         + ", nativeModel="
         + this.nativeModel
         + ", nativeRenderType="
         + this.nativeRenderType
         + ", nativeVertexConsumer="
         + this.nativeVertexConsumer
         + ", resolvedTexture="
         + this.resolvedTexture
         + ", isReRender="
         + this.isReRender
         + ", packedLight="
         + this.packedLight
         + ", packedOverlay="
         + this.packedOverlay
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.backendId.hashCode();
      result = result * 31 + this.vehicle.hashCode();
      result = result * 31 + this.chassisPresentation.hashCode();
      result = result * 31 + Float.hashCode(this.entityYaw);
      result = result * 31 + Float.hashCode(this.partialTick);
      result = result * 31 + this.poseStack.hashCode();
      result = result * 31 + this.preVehicleAxisPose.hashCode();
      result = result * 31 + this.preVehicleAxisNormal.hashCode();
      result = result * 31 + this.bufferSource.hashCode();
      result = result * 31 + this.nativeModel.hashCode();
      result = result * 31 + (this.nativeRenderType == null ? 0 : this.nativeRenderType.hashCode());
      result = result * 31 + (this.nativeVertexConsumer == null ? 0 : this.nativeVertexConsumer.hashCode());
      result = result * 31 + this.resolvedTexture.hashCode();
      result = result * 31 + Boolean.hashCode(this.isReRender);
      result = result * 31 + Integer.hashCode(this.packedLight);
      return result * 31 + Integer.hashCode(this.packedOverlay);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleRenderBackendContext var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.backendId, var2.backendId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
         return false;
      } else if (!Intrinsics.areEqual(this.chassisPresentation, var2.chassisPresentation)) {
         return false;
      } else if (Float.compare(this.entityYaw, var2.entityYaw) != 0) {
         return false;
      } else if (Float.compare(this.partialTick, var2.partialTick) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.poseStack, var2.poseStack)) {
         return false;
      } else if (!Intrinsics.areEqual(this.preVehicleAxisPose, var2.preVehicleAxisPose)) {
         return false;
      } else if (!Intrinsics.areEqual(this.preVehicleAxisNormal, var2.preVehicleAxisNormal)) {
         return false;
      } else if (!Intrinsics.areEqual(this.bufferSource, var2.bufferSource)) {
         return false;
      } else if (!Intrinsics.areEqual(this.nativeModel, var2.nativeModel)) {
         return false;
      } else if (!Intrinsics.areEqual(this.nativeRenderType, var2.nativeRenderType)) {
         return false;
      } else if (!Intrinsics.areEqual(this.nativeVertexConsumer, var2.nativeVertexConsumer)) {
         return false;
      } else if (!Intrinsics.areEqual(this.resolvedTexture, var2.resolvedTexture)) {
         return false;
      } else if (this.isReRender != var2.isReRender) {
         return false;
      } else {
         return this.packedLight != var2.packedLight ? false : this.packedOverlay == var2.packedOverlay;
      }
   }
}
