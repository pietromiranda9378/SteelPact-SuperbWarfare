package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.client.layer.vehicle.DroneLayer;
import com.atsuishio.superbwarfare.client.model.entity.DroneModel;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public final class DroneRenderer extends GeoEntityRenderer<DroneEntity> {
   @NotNull
   private String entityNameCache;
   @Nullable
   private Entity entityCache;
   private int attachedTick;

   public DroneRenderer(@NotNull Context renderManager) {
      super(renderManager, new DroneModel());
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      this.entityNameCache = "";
      this.attachedTick = Integer.MAX_VALUE;
      this.addRenderLayer(new DroneLayer((GeoRenderer<DroneEntity>)this));
      super.f_114477_ = 0.2F;
   }

   @NotNull
   public RenderType getRenderType(
      @NotNull DroneEntity animatable, @Nullable ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick
   ) {
      Intrinsics.checkNotNullParameter(animatable, "animatable");
      RenderType var10000 = RenderType.entityTranslucent(this.m_5478_(animatable));
      Intrinsics.checkNotNullExpressionValue(var10000, "entityTranslucent(...)");
      return var10000;
   }

   public void render(
      @NotNull DroneEntity entityIn, float entityYaw, float partialTicks, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferIn, int packedLightIn
   ) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferIn, "bufferIn");
      poseStack.pushPose();
      poseStack.mulPose(Axis.YP.rotationDegrees(-entityIn.getYaw(partialTicks)));
      poseStack.mulPose(Axis.XP.rotationDegrees(entityIn.getBodyPitch(partialTicks)));
      poseStack.mulPose(Axis.ZP.rotationDegrees(entityIn.getRoll(partialTicks)));
      super.m_7392_(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
      boolean flag = true;
      LocalPlayer player = MinecraftUtil.getLocalPlayer();
      if (player != null
         && (
            MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON
               || MinecraftUtil.getMc().options.getCameraType() == CameraType.THIRD_PERSON_BACK
         )) {
         ItemStack stack = player.getMainHandItem();
         CompoundTag tag = stack.getTag();
         if (tag != null
            && stack.is((Item)ModItems.MONITOR.get())
            && tag.getBoolean("Using")
            && tag.getBoolean("Linked")
            && Intrinsics.areEqual(entityIn.getUUID().toString(), tag.getString("LinkedDrone"))) {
            flag = false;
         }
      }

      if (flag) {
         this.renderAttachments(entityIn, entityYaw, partialTicks, poseStack, bufferIn, packedLightIn);
      }

      poseStack.popPose();
   }

   private final void renderAttachments(DroneEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      SynchedEntityData data = entity.getEntityData();
      String attached = (String)data.get(DroneEntity.DISPLAY_ENTITY);
      Intrinsics.checkNotNull(attached);
      if (attached.length() != 0) {
         Entity renderEntity = null;
         if (Intrinsics.areEqual(this.entityNameCache, attached) && this.entityCache != null) {
            renderEntity = this.entityCache;
         } else {
            renderEntity = EntityType.byString(attached).map(_a0 -> DroneRenderer.renderAttachments$lambda$1(tmp0, _a0)).orElse(null);
            if (renderEntity == null) {
               return;
            }

            CompoundTag tag = (CompoundTag)data.get(DroneEntity.DISPLAY_ENTITY_TAG);
            if (!tag.isEmpty()) {
               renderEntity.load(tag);
            }

            this.entityNameCache = attached;
            this.entityCache = renderEntity;
            this.attachedTick = entity.tickCount;
         }

         List displayData = (List)data.get(DroneEntity.DISPLAY_DATA);
         Intrinsics.checkNotNull(renderEntity);
         renderEntity.tickCount = ((Number)displayData.get(11)).floatValue() >= 0.0F
            ? (int)((Number)displayData.get(11)).floatValue()
            : entity.tickCount - this.attachedTick;
         float[] offset = new float[]{
            ((Number)displayData.get(0)).floatValue(), ((Number)displayData.get(1)).floatValue(), ((Number)displayData.get(2)).floatValue()
         };
         float[] scale = offset;
         float[] rotation = new float[]{
            ((Number)displayData.get(3)).floatValue(), ((Number)displayData.get(4)).floatValue(), ((Number)displayData.get(5)).floatValue()
         };
         offset = rotation;
         float[] xLength = new float[]{
            ((Number)displayData.get(6)).floatValue(), ((Number)displayData.get(7)).floatValue(), ((Number)displayData.get(8)).floatValue()
         };
         rotation = xLength;
         Float xLengthx = (Float)displayData.get(9);
         Float yLength = (Float)displayData.get(10);
         int i = 0;

         for (int var17 = entity.getAmmo(); i < var17; i++) {
            float x = 0.0F;
            float z = 0.0F;
            Integer var10000 = (Integer)data.get(DroneEntity.MAX_AMMO);
            int rows = 1;
            if (var10000 != null && var10000 == rows) {
               x = 0.0F;
               z = 0.0F;
            } else {
               x = xLengthx / 2 * (i % 2 == 0 ? 1 : -1);
               rows = ((Number)data.get(DroneEntity.MAX_AMMO)).intValue() / 2;
               int row = i / 2;
               if (rows < 2) {
                  z = 0.0F;
               } else {
                  float rowLength = yLength / rows;
                  z = -yLength / 2 + rowLength * row;
               }
            }

            poseStack.pushPose();
            poseStack.translate(x + offset[0], offset[1], z + offset[2]);
            poseStack.scale(scale[0], scale[1], scale[2]);
            poseStack.mulPose(Axis.YP.rotationDegrees(rotation[2]));
            poseStack.mulPose(Axis.XP.rotationDegrees(rotation[0]));
            poseStack.mulPose(Axis.ZP.rotationDegrees(rotation[1]));
            super.f_114476_.render(renderEntity, 0.0, 0.0, 0.0, entityYaw, partialTicks, poseStack, buffer, packedLight);
            poseStack.popPose();
         }
      }
   }

   private static final Entity renderAttachments$lambda$0(DroneEntity $entity, EntityType type) {
      Intrinsics.checkNotNullParameter($entity, "$entity");
      return type.create($entity.level());
   }

   private static final Entity renderAttachments$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Entity)$tmp0.invoke(p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public RenderType getRenderType(GeoAnimatable p0, ResourceLocation p1, MultiBufferSource p2, float p3) {
      return this.getRenderType((DroneEntity)p0, p1, p2, p3);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void m_7392_(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((DroneEntity)p0, p1, p2, p3, p4, p5);
   }
}
