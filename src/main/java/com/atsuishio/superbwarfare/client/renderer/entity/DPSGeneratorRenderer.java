package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.animation.entity.DPSGeneratorAnimationInstance;
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockBone;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.maydaymemory.mae.basic.ArrayPoseBuilder;
import com.maydaymemory.mae.basic.BoneTransformFactory;
import com.maydaymemory.mae.basic.PoseBuilder;
import com.maydaymemory.mae.basic.ZYXBoneTransformFactory;
import com.maydaymemory.mae.blend.EulerAdditiveBlender;
import com.maydaymemory.mae.blend.SimpleEulerAdditiveBlender;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class DPSGeneratorRenderer extends EntityRenderer<DPSGeneratorEntity> {
   @NotNull
   public static final DPSGeneratorRenderer.Companion Companion = new DPSGeneratorRenderer.Companion(null);
   @NotNull
   private static final ArrayList<ResourceLocation> TEXTURES;
   @NotNull
   private static final ResourceLocation TEXTURE_E;
   @NotNull
   private static final EulerAdditiveBlender BLENDER;

   public DPSGeneratorRenderer(@NotNull Context renderManager) {
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      super(renderManager);
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull DPSGeneratorEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      Object var10000 = TEXTURES.get(RangesKt.coerceIn(pEntity.getGeneratorLevel(), 0, 7));
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (ResourceLocation)var10000;
   }

   public void render(
      @NotNull DPSGeneratorEntity entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      BedrockModel var10000 = BedrockModelLoader.getModel((ResourceLocation)BedrockModelLoader.INSTANCE.getDPS_GENERATOR_MA().getFirst());
      if (var10000 != null) {
         BedrockModel model = var10000;
         DPSGeneratorAnimationInstance var13 = entity.getAnimationInstance();
         if (var13 != null) {
            DPSGeneratorAnimationInstance ani = var13;
            poseStack.pushPose();
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getViewYRot(partialTick)));
            RenderType renderType = RenderType.entityTranslucent(this.getTextureLocation(entity));
            VertexConsumer vertexConsumer = buffer.getBuffer(renderType);
            ani.getContext().setPartialTick(partialTick);
            ani.tick();
            model.applyPose(BLENDER.blend(model.getBindPose(), ani.getPose()));
            model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.pack(0.0F, entity.hurtTime > 0 || entity.deathTime > 0));
            poseStack.pushPose();
            BedrockBone bone = model.getBone("ba");
            VertexConsumer boneConsumer = buffer.getBuffer(RenderType.eyes(TEXTURE_E));
            bone.render(poseStack, boneConsumer, packedLight, OverlayTexture.NO_OVERLAY);
            poseStack.popPose();
            poseStack.popPose();
         }
      }
   }

   private static final PoseBuilder BLENDER$lambda$1() {
      return (PoseBuilder)(new ArrayPoseBuilder());
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((DPSGeneratorEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((DPSGeneratorEntity)p0, p1, p2, p3, p4, p5);
   }

   static {
      Iterable $this$map$iv = (Iterable)(new IntRange(0, 7));
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;
      Iterator var5 = $this$map$iv.iterator();

      while (var5.hasNext()) {
         int item$iv$iv = ((IntIterator)var5).nextInt();
         int $i$a$_map_DPSGeneratorRenderer$Companion$TEXTURES$1 = 0;
         destination$iv$iv.add(Mod.Companion.loc("textures/bedrock/entity/dps_generator_tier_" + item$iv$iv + ".png"));
      }

      var var10 = (Collection & List)destination$iv$iv;
      TEXTURES = new ArrayList<>(var10);
      TEXTURE_E = Mod.Companion.loc("textures/bedrock/entity/dps_generator_e.png");
      BLENDER = (EulerAdditiveBlender)(
         new SimpleEulerAdditiveBlender((BoneTransformFactory)(new ZYXBoneTransformFactory()), DPSGeneratorRenderer::BLENDER$lambda$1)
      );
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ArrayList<ResourceLocation> getTEXTURES() {
         return DPSGeneratorRenderer.TEXTURES;
      }

      @NotNull
      public final ResourceLocation getTEXTURE_E() {
         return DPSGeneratorRenderer.TEXTURE_E;
      }

      @NotNull
      public final EulerAdditiveBlender getBLENDER() {
         return DPSGeneratorRenderer.BLENDER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
