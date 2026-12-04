package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.config.client.DisplayConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.SpritePixelHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.util.RenderUtils;

public final class VehicleDogTagRenderer {
   @NotNull
   public static final VehicleDogTagRenderer INSTANCE = new VehicleDogTagRenderer();

   private VehicleDogTagRenderer() {
   }

   public final void render(
      @NotNull PoseStack poseStack,
      @NotNull VehicleEntity vehicle,
      @NotNull GeoBone bone,
      @NotNull MultiBufferSource bufferSource,
      int packedLight,
      @NotNull ResourceLocation vehicleTexture
   ) {
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(bone, "bone");
      Intrinsics.checkNotNullParameter(bufferSource, "bufferSource");
      Intrinsics.checkNotNullParameter(vehicleTexture, "vehicleTexture");
      List icon = vehicle.getDogTagIcon();
      if ((Boolean)DisplayConfig.DOG_TAG_ICON_VISIBLE.get()) {
         var $this$all$iv = icon;
         int $i$f$all = 0;
         boolean var27;
         if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
            var27 = true;
         } else {
            Iterator consumer = $this$all$iv.iterator();

            while (true) {
               if (!consumer.hasNext()) {
                  var27 = true;
                  break;
               }

               Object element$iv = consumer.next();
               List row = (List)element$iv;
               int $i$a$_all_VehicleDogTagRenderer$render$1 = 0;
               var $this$all$ivx = row;
               int $i$f$allx = 0;
               if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                  var27 = true;
               } else {
                  label113: {
                     for (Object element$ivx : $this$all$ivx) {
                        short it = ((Number)element$ivx).shortValue();
                        int $i$a$_all_VehicleDogTagRenderer$render$1$1 = 0;
                        if (it != -1) {
                           var27 = false;
                           break label113;
                        }
                     }

                     var27 = true;
                  }
               }

               if (!var27) {
                  var27 = false;
                  break;
               }
            }
         }

         if (!var27) {
            List var28 = bone.getCubes();
            Intrinsics.checkNotNullExpressionValue(var28, "getCubes(...)");
            GeoCube var29 = (GeoCube)CollectionsKt.firstOrNull(var28);
            if (var29 == null) {
               return;
            }

            GeoCube cube = var29;
            poseStack.pushPose();

            try {
               RenderUtils.translateMatrixToBone(poseStack, (CoreGeoBone)bone);
               RenderUtils.translateToPivotPoint(poseStack, (CoreGeoBone)bone);
               this.rotateAroundBone(poseStack, (CoreGeoBone)bone);
               RenderUtils.scaleMatrixForBone(poseStack, (CoreGeoBone)bone);
               RenderUtils.translateAwayFromPivotPoint(poseStack, (CoreGeoBone)bone);
               poseStack.translate(bone.getPivotX() / 16, bone.getPivotY() / 16, bone.getPivotZ() / 16);
               poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
               poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
               Pose pose = poseStack.last();
               SpritePixelHelper var10001 = SpritePixelHelper.INSTANCE;
               String var10003 = vehicle.getUUID().toString();
               Intrinsics.checkNotNullExpressionValue(var10003, "toString(...)");
               VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(var10001.getDogTagIcon(icon, var10003)));
               float xSize = (float)cube.size().x / 16;
               float ySize = (float)cube.size().y / 16;
               Intrinsics.checkNotNull(consumer);
               Matrix4f var10002 = pose.pose();
               Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
               Matrix3f var33 = pose.normal();
               Intrinsics.checkNotNullExpressionValue(var33, "normal(...)");
               this.vertex(consumer, var10002, var33, packedLight, -0.5F * xSize, -0.5F * ySize, 0, 1);
               var10002 = pose.pose();
               Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
               Matrix3f var34 = pose.normal();
               Intrinsics.checkNotNullExpressionValue(var34, "normal(...)");
               this.vertex(consumer, var10002, var34, packedLight, 0.5F * xSize, -0.5F * ySize, 1, 1);
               var10002 = pose.pose();
               Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
               Matrix3f var35 = pose.normal();
               Intrinsics.checkNotNullExpressionValue(var35, "normal(...)");
               this.vertex(consumer, var10002, var35, packedLight, 0.5F * xSize, 0.5F * ySize, 1, 0);
               var10002 = pose.pose();
               Intrinsics.checkNotNullExpressionValue(var10002, "pose(...)");
               Matrix3f var36 = pose.normal();
               Intrinsics.checkNotNullExpressionValue(var36, "normal(...)");
               this.vertex(consumer, var10002, var36, packedLight, -0.5F * xSize, 0.5F * ySize, 0, 0);
            } finally {
               poseStack.popPose();
            }

            bufferSource.getBuffer(RenderType.entityTranslucent(vehicleTexture));
            return;
         }
      }
   }

   private final void rotateAroundBone(PoseStack poseStack, CoreGeoBone bone) {
      if (bone.getRotZ() != 0.0F || bone.getRotY() != 0.0F || bone.getRotX() != 0.0F) {
         poseStack.mulPose(new Quaternionf().rotationZYX(bone.getRotZ(), bone.getRotY(), bone.getRotX()));
      }
   }

   private final void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, int light, float x, float z, int u, int v) {
      consumer.vertex(pose, x, 0.0F, -z)
         .color(255, 255, 255, 255)
         .uv(u, v)
         .overlayCoords(OverlayTexture.NO_OVERLAY)
         .uv2(light)
         .normal(normal, 0.0F, 1.0F, 0.0F)
         .endVertex();
   }
}
