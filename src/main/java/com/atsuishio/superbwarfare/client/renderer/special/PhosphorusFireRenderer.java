package com.atsuishio.superbwarfare.client.renderer.special;

import com.atsuishio.superbwarfare.capability.living.PhosphorusFireCapability;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.FORGE)
public final class PhosphorusFireRenderer {
   @NotNull
   public static final PhosphorusFireRenderer INSTANCE = new PhosphorusFireRenderer();

   private PhosphorusFireRenderer() {
   }

   @SubscribeEvent
   public static void __sub_onRenderCurseFlame_1(@NotNull RenderLivingEvent<LivingEntity, ? extends EntityModel<LivingEntity>> event) {
      INSTANCE.onRenderCurseFlame(event);
   }

   public final void onRenderCurseFlame(@NotNull RenderLivingEvent<LivingEntity, ? extends EntityModel<LivingEntity>> event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity entity = event.getEntity();
      PhosphorusFireCapability.Companion var10000 = PhosphorusFireCapability.Companion;
      Intrinsics.checkNotNull(entity);
      if (var10000.of(entity).isOnFire()) {
         PoseStack stack = event.getPoseStack();
         TextureAtlasSprite sprite1 = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/soul_fire_0")).sprite();
         TextureAtlasSprite sprite2 = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("block/soul_fire_1")).sprite();
         stack.pushPose();
         float size = entity.getBbWidth() * 1.6F;
         stack.scale(size, size, size);
         float hwRatio = entity.getBbHeight() / size;
         float xOffset = 0.5F;
         float yOffset = (float)(entity.getY() - entity.getBoundingBox().minY);
         float zOffset = 0.0F;
         Quaternionf camera = MinecraftUtil.getMc().getEntityRenderDispatcher().cameraOrientation();
         stack.mulPose(new Quaternionf(0.0F, camera.y, 0.0F, camera.w));
         stack.translate(0.0F, 0.0F, hwRatio * 0.02F);
         int i = 0;
         VertexConsumer vertexConsumer = event.getMultiBufferSource().getBuffer(Sheets.cutoutBlockSheet());

         for (Pose pose = stack.last(); hwRatio > 0.0F; i++) {
            TextureAtlasSprite atlasSprite = i % 2 == 0 ? sprite1 : sprite2;
            float u0 = atlasSprite.getU0();
            float v0 = atlasSprite.getV0();
            float u1 = atlasSprite.getU1();
            float v1 = atlasSprite.getV1();
            if (i / 2 % 2 == 0) {
               float temp = u1;
               u1 = u0;
               u0 = temp;
            }

            Intrinsics.checkNotNull(pose);
            Intrinsics.checkNotNull(vertexConsumer);
            this.fireVertex(pose, vertexConsumer, xOffset - 0.0F, 0.0F - yOffset, zOffset, u1, v1);
            this.fireVertex(pose, vertexConsumer, -xOffset - 0.0F, 0.0F - yOffset, zOffset, u0, v1);
            this.fireVertex(pose, vertexConsumer, -xOffset - 0.0F, 1.4F - yOffset, zOffset, u0, v0);
            this.fireVertex(pose, vertexConsumer, xOffset - 0.0F, 1.4F - yOffset, zOffset, u1, v0);
            hwRatio -= 0.45F;
            yOffset -= 0.45F;
            xOffset *= 0.9F;
            zOffset += 0.03F;
         }

         stack.popPose();
      }
   }

   private final void fireVertex(Pose pMatrixEntry, VertexConsumer pBuffer, float pX, float pY, float pZ, float pTexU, float pTexV) {
      pBuffer.vertex(pMatrixEntry.pose(), pX, pY, pZ)
         .color(150, 150, 255, 255)
         .uv(pTexU, pTexV)
         .overlayCoords(0, 10)
         .uv2(240)
         .normal(pMatrixEntry.normal(), 0.0F, 1.0F, 0.0F)
         .endVertex();
   }
}
