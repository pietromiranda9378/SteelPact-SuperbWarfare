package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.entity.living.SteelCoilEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockBone;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionfc;

public final class SteelCoilRenderer extends EntityRenderer<SteelCoilEntity> {
   @NotNull
   public static final SteelCoilRenderer.Companion Companion = new SteelCoilRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/entity/steel_coil.png");
   @NotNull
   private static final ResourceLocation TEXTURE_ALTER = Mod.Companion.loc("textures/bedrock/entity/steel_coil_alter.png");

   public SteelCoilRenderer(@NotNull Context renderManager) {
      super(renderManager);
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
   }

   public void render(
      @NotNull SteelCoilEntity entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getSTEEL_COIL_MODEL());
      if (var10000 != null) {
         BedrockModel model = var10000;
         BedrockBone var9 = model.getBone("main");
         if (var9 != null) {
            BedrockBone bone = var9;
            poseStack.pushPose();
            poseStack.scale(2.0F, 2.0F, 2.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw + 180.0F));
            bone.rotation.mul((Quaternionfc)Axis.XP.rotationDegrees(-entity.getRotation(partialTick)));
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutout(this.getTextureLocation(entity))), packedLight, OverlayTexture.NO_OVERLAY);
            model.applyPose(model.getBindPose());
            poseStack.popPose();
         }
      }
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull SteelCoilEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity.getUUID().getLeastSignificantBits() % 810 == 0L ? TEXTURE_ALTER : TEXTURE;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((SteelCoilEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((SteelCoilEntity)p0);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return SteelCoilRenderer.TEXTURE;
      }

      @NotNull
      public final ResourceLocation getTEXTURE_ALTER() {
         return SteelCoilRenderer.TEXTURE_ALTER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
