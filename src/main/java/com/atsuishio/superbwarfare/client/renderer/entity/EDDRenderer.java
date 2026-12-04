package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.EDDEntity;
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
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class EDDRenderer extends EntityRenderer<EDDEntity> {
   @NotNull
   public static final EDDRenderer.Companion Companion = new EDDRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/edd.png");
   @NotNull
   private static final ResourceLocation TEXTURE_ALTER = Mod.Companion.loc("textures/bedrock/projectile/edd_alter.png");

   public EDDRenderer(@NotNull Context renderManager) {
      super(renderManager);
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
   }

   public void render(@NotNull EDDEntity entity, float yaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getEDD_MODEL());
      if (var10000 != null) {
         BedrockModel model = var10000;
         BedrockBone var10 = model.getBone("laser");
         if (var10 != null) {
            BedrockBone bone = var10;
            poseStack.pushPose();
            Direction direction = entity.getDirection();
            poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            poseStack.mulPose(Axis.YN.rotationDegrees(direction.toYRot() + 180.0F));
            if (direction == Direction.EAST || direction == Direction.WEST) {
               poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            }

            if (!entity.isFacingLeft()) {
               poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            }

            bone.visible = entity.tickCount <= 20;
            bone.zScale = ((Number)ExplosionConfig.EDD_TRACE_RANGE.get()).intValue();
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityCutout(this.getTextureLocation(entity))), packedLight, OverlayTexture.NO_OVERLAY);
            model.applyPose(model.getBindPose());
            poseStack.popPose();
         }
      }
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull EDDEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity.getUUID().getLeastSignificantBits() % 191 == 0L ? TEXTURE_ALTER : TEXTURE;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((EDDEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((EDDEntity)p0);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return EDDRenderer.TEXTURE;
      }

      @NotNull
      public final ResourceLocation getTEXTURE_ALTER() {
         return EDDRenderer.TEXTURE_ALTER;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
