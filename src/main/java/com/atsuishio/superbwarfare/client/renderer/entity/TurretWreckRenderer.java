package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class TurretWreckRenderer extends EntityRenderer<TurretWreckEntity> {
   @NotNull
   public static final TurretWreckRenderer.Companion Companion = new TurretWreckRenderer.Companion(null);
   @NotNull
   private final TurretWreckVisualHost visualHost;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/entity/empty.png");

   public TurretWreckRenderer(@NotNull Context renderManager) {
      super(renderManager);
      Intrinsics.checkNotNullParameter(renderManager, "renderManager");
      this.visualHost = new TurretWreckVisualHost();
      super.shadowRadius = 1.0F;
   }

   public final void renderWreck(
      @NotNull PoseStack poseStack,
      @NotNull TurretWreckEntity wreckEntity,
      @NotNull MultiBufferSource bufferSource,
      float partialTick,
      int packedLight,
      int packedOverlay
   ) {
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(wreckEntity, "wreckEntity");
      Intrinsics.checkNotNullParameter(bufferSource, "bufferSource");
      Optional type = EntityType.byString(wreckEntity.getVehicleName());
      if (!type.isEmpty()) {
         Entity var10000 = ((EntityType)type.get()).create(wreckEntity.level());
         if (var10000 != null) {
            Entity entity = var10000;
            EntityRenderer renderer = MinecraftUtil.getMc().getEntityRenderDispatcher().getRenderer(entity);
            if (entity instanceof VehicleEntity && entity instanceof GeoAnimatable && renderer instanceof GeoEntityRenderer) {
               GeoModel model = ((GeoEntityRenderer)renderer).getGeoModel();
               if (!(model instanceof VehicleModel)) {
                  return;
               }

               ResourceLocation var22 = ((VehicleModel)model).getPreciseModelResource((VehicleEntity)entity);
               if (var22 == null) {
                  return;
               }

               ResourceLocation modelResource = var22;
               ResourceLocation var23 = ((VehicleModel)model).getPreciseTextureResource((VehicleEntity)entity);
               if (var23 == null) {
                  return;
               }

               ResourceLocation textureResource = var23;
               BakedGeoModel bakedModel = ((VehicleModel)model).getBakedModel(modelResource);
               Optional optionalBone = bakedModel.getBone("turret");
               if (optionalBone.isEmpty()) {
                  return;
               }

               Optional barrelBone = bakedModel.getBone("barrel");
               barrelBone.ifPresent(_a0 -> TurretWreckRenderer.renderWreck$lambda$1(tmp0, _a0));
               Optional passerWeaponPitch = bakedModel.getBone("passengerWeaponStationPitch");
               passerWeaponPitch.ifPresent(_a0 -> TurretWreckRenderer.renderWreck$lambda$3(tmp0, _a0));
               Optional passerWeaponYaw = bakedModel.getBone("passengerWeaponStationYaw");
               passerWeaponYaw.ifPresent(_a0 -> TurretWreckRenderer.renderWreck$lambda$5(tmp0, _a0));
               ((GeoBone)optionalBone.get()).setHidden(false);
               Vec3 turretPos = ((VehicleEntity)entity).getTurretPos();
               poseStack.pushPose();
               if (turretPos != null) {
                  poseStack.translate(turretPos.x, -turretPos.y, turretPos.z);
               }

               var10000 = (Entity)optionalBone.get();
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               GeoBone tBone = (GeoBone)var10000;
               RenderType renderType = RenderType.entityTranslucent(textureResource);
               VertexConsumer source = bufferSource.getBuffer(renderType);
               ((GeoEntityRenderer)renderer).renderCubesOfBone(poseStack, tBone, source, packedLight, packedOverlay, 0.3F, 0.3F, 0.3F, 1.0F);
               ((GeoEntityRenderer)renderer)
                  .renderChildBones(
                     poseStack,
                     (GeoAnimatable)entity,
                     tBone,
                     renderType,
                     bufferSource,
                     source,
                     false,
                     partialTick,
                     packedLight,
                     packedOverlay,
                     0.3F,
                     0.3F,
                     0.3F,
                     1.0F
                  );
               poseStack.popPose();
            }
         }
      }
   }

   public void render(
      @NotNull TurretWreckEntity entityIn,
      float entityYaw,
      float partialTicks,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource bufferIn,
      int packedLightIn
   ) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(bufferIn, "bufferIn");
      poseStack.pushPose();
      poseStack.rotateAround(new Quaternionf((Quaternionfc)entityIn.getQuaternion(partialTicks)), 0.0F, 0.6F, 0.0F);
      ResourceLocation visualId = ResourceLocation.tryParse(entityIn.getWreckVisualId());
      boolean handled = visualId != null
         && this.visualHost
            .render(new TurretWreckVisualContext(visualId, entityIn, poseStack, bufferIn, partialTicks, packedLightIn, OverlayTexture.NO_OVERLAY));
      if (!handled) {
         this.renderWreck(poseStack, entityIn, bufferIn, partialTicks, packedLightIn, OverlayTexture.NO_OVERLAY);
      }

      poseStack.popPose();
      if (super.entityRenderDispatcher.shouldRenderHitBoxes() && !entityIn.isInvisible() && !MinecraftUtil.getMc().showOnlyReducedInfo()) {
         Matrix4f matrix4f = poseStack.last().pose();
         Matrix3f matrix3f = poseStack.last().normal();
         VertexConsumer buffer = bufferIn.getBuffer(RenderType.lines());
         Vec3 frontVec = entityIn.getFrontVec(partialTicks);
         Intrinsics.checkNotNull(matrix3f);
         Intrinsics.checkNotNull(matrix4f);
         Intrinsics.checkNotNull(buffer);
         this.renderAxis(entityIn, matrix3f, matrix4f, frontVec, buffer, 0, 0, 255);
         Vec3 upVec = entityIn.getUpVec(partialTicks);
         this.renderAxis(entityIn, matrix3f, matrix4f, upVec, buffer, 0, 255, 0);
         Vec3 rightVec = entityIn.getRightVec(partialTicks);
         this.renderAxis(entityIn, matrix3f, matrix4f, rightVec, buffer, 255, 0, 0);
      }
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull TurretWreckEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return TEXTURE;
   }

   public final void renderAxis(
      @NotNull TurretWreckEntity entityIn,
      @NotNull Matrix3f matrix3f,
      @NotNull Matrix4f matrix4f,
      @NotNull Vec3 vec3,
      @NotNull VertexConsumer buffer,
      int r,
      int g,
      int b
   ) {
      Intrinsics.checkNotNullParameter(entityIn, "entityIn");
      Intrinsics.checkNotNullParameter(matrix3f, "matrix3f");
      Intrinsics.checkNotNullParameter(matrix4f, "matrix4f");
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      buffer.vertex(matrix4f, 0.0F, 0.6F, 0.0F).color(r, g, b, 255).normal(matrix3f, (float)vec3.x, (float)vec3.y, (float)vec3.z).endVertex();
      buffer.vertex(matrix4f, (float)(vec3.x * 4.0), (float)(entityIn.getEyeHeight() + vec3.y * 4.0), (float)(vec3.z * 4.0))
         .color(r, g, b, 255)
         .normal(matrix3f, (float)vec3.x, (float)vec3.y, (float)vec3.z)
         .endVertex();
   }

   private static final Unit renderWreck$lambda$0(TurretWreckEntity $wreckEntity, GeoBone it) {
      Intrinsics.checkNotNullParameter($wreckEntity, "$wreckEntity");
      Intrinsics.checkNotNullParameter(it, "it");
      it.setRotX(-$wreckEntity.xRotO * (float) (Math.PI / 180.0));
      return Unit.INSTANCE;
   }

   private static final void renderWreck$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit renderWreck$lambda$2(GeoBone it) {
      Intrinsics.checkNotNullParameter(it, "it");
      it.setRotX(0.0F);
      return Unit.INSTANCE;
   }

   private static final void renderWreck$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   private static final Unit renderWreck$lambda$4(GeoBone it) {
      Intrinsics.checkNotNullParameter(it, "it");
      it.setRotY(0.0F);
      return Unit.INSTANCE;
   }

   private static final void renderWreck$lambda$5(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((TurretWreckEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((TurretWreckEntity)p0);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return TurretWreckRenderer.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
