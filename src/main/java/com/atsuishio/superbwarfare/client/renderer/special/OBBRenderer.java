package com.atsuishio.superbwarfare.client.renderer.special;

import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4d;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector4d;

public final class OBBRenderer {
   @NotNull
   public static final OBBRenderer INSTANCE = new OBBRenderer();

   private OBBRenderer() {
   }

   public final void render(
      @NotNull VehicleEntity entity,
      @NotNull List<OBB> obbList,
      @NotNull PoseStack poseStack,
      @NotNull VertexConsumer buffer,
      float red,
      float green,
      float blue,
      float alpha,
      float pPartialTicks
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(obbList, "obbList");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      boolean providerPresentation = entity.resolveVehiclePoseProvider() != null && !entity.getFlightStrategyOwnsAttitudeThisTick();
      List var40;
      if (providerPresentation) {
         Iterable $this$mapIndexedNotNull$iv = entity.getObb();
         int $i$f$mapIndexedNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapIndexedNotNullTo = 0;
         int $i$f$forEachIndexed = 0;
         int index$iv$iv$iv = 0;

         for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
            int var22 = index$iv$iv$iv++;
            if (var22 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            int $i$a$_forEachIndexed_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$iv$iv = 0;
            OBBInfo info = (OBBInfo)item$iv$iv$iv;
            int $i$a$_mapIndexedNotNull_OBBRenderer$render$renderedObbs$1 = 0;
            OBB var38 = (OBB)CollectionsKt.getOrNull(obbList, var22);
            OBB var39;
            if (var38 == null) {
               var39 = null;
            } else {
               OBB authoritative = var38;
               Matrix4d transform = entity.getTransformFromString(info.getTransform(), pPartialTicks);
               Vector4d world = entity.transformPosition(transform, info.getPosition().x, info.getPosition().y, info.getPosition().z);
               Vector3d var10002 = new Vector3d(world.x, world.y, world.z);
               Vector3d var10003 = new Vector3d((Vector3dc)authoritative.extents());
               Quaterniond var10004 = transform.getNormalizedRotation(new Quaterniond());
               Intrinsics.checkNotNullExpressionValue(var10004, "getNormalizedRotation(...)");
               var39 = new OBB(var10002, var10003, var10004, authoritative.part);
            }

            if (var39 != null) {
               Object it$iv$iv = var39;
               int $i$a$_let_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         var40 = (List)destination$iv$iv;
      } else {
         var40 = obbList;
      }

      List renderedObbs = var40;
      Vec3 position = entity.getLegacyInterpolatedPosition(pPartialTicks);

      for (OBB obb : (java.lang.Iterable<OBB>)(renderedObbs)) {
         Vector3d center = obb.center;
         Vector3d halfExtents = obb.extents();
         Quaterniond rotation = obb.rotation();
         if (obb.part == OBB.Part.INTERACTIVE) {
            this.renderOBB(
               poseStack,
               buffer,
               center.x() - position.x(),
               center.y() - position.y(),
               center.z() - position.z(),
               rotation,
               halfExtents.x(),
               halfExtents.y(),
               halfExtents.z(),
               1.0F,
               0.8F,
               0.0F,
               1.0F
            );
         } else {
            this.renderOBB(
               poseStack,
               buffer,
               center.x() - position.x(),
               center.y() - position.y(),
               center.z() - position.z(),
               rotation,
               halfExtents.x(),
               halfExtents.y(),
               halfExtents.z(),
               red,
               green,
               blue,
               alpha
            );
         }
      }
   }

   public final void renderOBB(
      @NotNull PoseStack poseStack,
      @NotNull VertexConsumer buffer,
      double centerX,
      double centerY,
      double centerZ,
      @NotNull Quaterniond rotation,
      double halfX,
      double halfY,
      double halfZ,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      Intrinsics.checkNotNullParameter(rotation, "rotation");
      poseStack.pushPose();
      poseStack.translate(centerX, centerY, centerZ);
      poseStack.mulPose(new Quaternionf(rotation.x, rotation.y, rotation.z, rotation.w));
      LevelRenderer.renderLineBox(poseStack, buffer, -halfX, -halfY, -halfZ, halfX, halfY, halfZ, red, green, blue, alpha);
      poseStack.popPose();
   }
}
