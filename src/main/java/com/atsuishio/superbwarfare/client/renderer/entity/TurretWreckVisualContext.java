package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class TurretWreckVisualContext {
   @NotNull
   private final ResourceLocation visualId;
   @NotNull
   private final TurretWreckEntity wreckEntity;
   @NotNull
   private final PoseStack poseStack;
   @NotNull
   private final MultiBufferSource bufferSource;
   private final float partialTick;
   private final int packedLight;
   private final int packedOverlay;

   public TurretWreckVisualContext(
      @NotNull ResourceLocation visualId,
      @NotNull TurretWreckEntity wreckEntity,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource bufferSource,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      super();
      Intrinsics.checkNotNullParameter(visualId, "visualId");
      Intrinsics.checkNotNullParameter(wreckEntity, "wreckEntity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferSource, "bufferSource");
      this.visualId = visualId;
      this.wreckEntity = wreckEntity;
      this.poseStack = poseStack;
      this.bufferSource = bufferSource;
      this.partialTick = partialTick;
      this.packedLight = packedLight;
      this.packedOverlay = packedOverlay;
   }

   @NotNull
   public final ResourceLocation getVisualId() {
      return this.visualId;
   }

   @NotNull
   public final TurretWreckEntity getWreckEntity() {
      return this.wreckEntity;
   }

   @NotNull
   public final PoseStack getPoseStack() {
      return this.poseStack;
   }

   @NotNull
   public final MultiBufferSource getBufferSource() {
      return this.bufferSource;
   }

   public final float getPartialTick() {
      return this.partialTick;
   }

   public final int getPackedLight() {
      return this.packedLight;
   }

   public final int getPackedOverlay() {
      return this.packedOverlay;
   }

   @NotNull
   public final ResourceLocation component1() {
      return this.visualId;
   }

   @NotNull
   public final TurretWreckEntity component2() {
      return this.wreckEntity;
   }

   @NotNull
   public final PoseStack component3() {
      return this.poseStack;
   }

   @NotNull
   public final MultiBufferSource component4() {
      return this.bufferSource;
   }

   public final float component5() {
      return this.partialTick;
   }

   public final int component6() {
      return this.packedLight;
   }

   public final int component7() {
      return this.packedOverlay;
   }

   @NotNull
   public final TurretWreckVisualContext copy(
      @NotNull ResourceLocation visualId,
      @NotNull TurretWreckEntity wreckEntity,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource bufferSource,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      Intrinsics.checkNotNullParameter(visualId, "visualId");
      Intrinsics.checkNotNullParameter(wreckEntity, "wreckEntity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferSource, "bufferSource");
      return new TurretWreckVisualContext(visualId, wreckEntity, poseStack, bufferSource, partialTick, packedLight, packedOverlay);
   }

   // $VF: synthetic method
   public static TurretWreckVisualContext copy$default(
      TurretWreckVisualContext var0,
      ResourceLocation var1,
      TurretWreckEntity var2,
      PoseStack var3,
      MultiBufferSource var4,
      float var5,
      int var6,
      int var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 1) != 0) {
         var1 = var0.visualId;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.wreckEntity;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.poseStack;
      }

      if ((var8 & 8) != 0) {
         var4 = var0.bufferSource;
      }

      if ((var8 & 16) != 0) {
         var5 = var0.partialTick;
      }

      if ((var8 & 32) != 0) {
         var6 = var0.packedLight;
      }

      if ((var8 & 64) != 0) {
         var7 = var0.packedOverlay;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "TurretWreckVisualContext(visualId="
         + this.visualId
         + ", wreckEntity="
         + this.wreckEntity
         + ", poseStack="
         + this.poseStack
         + ", bufferSource="
         + this.bufferSource
         + ", partialTick="
         + this.partialTick
         + ", packedLight="
         + this.packedLight
         + ", packedOverlay="
         + this.packedOverlay
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.visualId.hashCode();
      result = result * 31 + this.wreckEntity.hashCode();
      result = result * 31 + this.poseStack.hashCode();
      result = result * 31 + this.bufferSource.hashCode();
      result = result * 31 + Float.hashCode(this.partialTick);
      result = result * 31 + Integer.hashCode(this.packedLight);
      return result * 31 + Integer.hashCode(this.packedOverlay);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof TurretWreckVisualContext var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.visualId, var2.visualId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.wreckEntity, var2.wreckEntity)) {
         return false;
      } else if (!Intrinsics.areEqual(this.poseStack, var2.poseStack)) {
         return false;
      } else if (!Intrinsics.areEqual(this.bufferSource, var2.bufferSource)) {
         return false;
      } else if (Float.compare(this.partialTick, var2.partialTick) != 0) {
         return false;
      } else {
         return this.packedLight != var2.packedLight ? false : this.packedOverlay == var2.packedOverlay;
      }
   }
}
