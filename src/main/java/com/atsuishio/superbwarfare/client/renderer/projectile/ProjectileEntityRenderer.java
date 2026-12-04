package com.atsuishio.superbwarfare.client.renderer.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ProjectileTrailProviders;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus;
import com.atsuishio.superbwarfare.client.ClientRenderHandler;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class ProjectileEntityRenderer extends EntityRenderer<ProjectileEntity> {
   @NotNull
   public static final ProjectileEntityRenderer.Companion Companion = new ProjectileEntityRenderer.Companion(null);
   @NotNull
   private final ProjectileVisualRenderHost visualHost;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/projectile.png");
   @NotNull
   private static final Lazy<RenderType> RENDER_TYPE$delegate = LazyKt.lazy(ProjectileEntityRenderer::RENDER_TYPE_delegate$lambda$0);

   public ProjectileEntityRenderer(@NotNull Context manager) {
      Intrinsics.checkNotNullParameter(manager, "manager");
      super(manager);
      this.visualHost = new ProjectileVisualRenderHost(manager);
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull ProjectileEntity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return Mod.Companion.loc("textures/entity/empty.png");
   }

   public boolean shouldRender(@NotNull ProjectileEntity pLivingEntity, @NotNull Frustum pCamera, double pCamX, double pCamY, double pCamZ) {
      Intrinsics.checkNotNullParameter(pLivingEntity, "pLivingEntity");
      Intrinsics.checkNotNullParameter(pCamera, "pCamera");
      return true;
   }

   public void render(
      @NotNull ProjectileEntity entity, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      FlightRoundClientSample sample = ClientRenderHandler.projectileRenderSample((Entity)entity, partialTick);
      if (!ClientRenderHandler.hideProjectileModel(sample)) {
         boolean historical = sample.getStatus() == FlightRoundSampleStatus.ACTIVE;
         Vec3 renderMotion = historical ? sample.getVelocity() : entity.getDeltaMovement();
         double renderAge = historical ? sample.getSimulationAge() : entity.tickCount;
         if (!this.visualHost.render((Entity)entity, entityYaw, partialTick, poseStack, buffer, packedLight)) {
            if (!ProjectileTrailProviders.suppressesNativeLaunchFx((Entity)entity)) {
               BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getPROJECTILE_MODEL());
               if (var10000 != null) {
                  BedrockModel model = var10000;
                  LocalPlayer var24 = MinecraftUtil.getLocalPlayer();
                  if (var24 != null) {
                     Vec3 var25 = var24.getEyePosition();
                     if (var25 != null) {
                        Vec3 eyePos = var25;
                        ResolvedProjectileProfile var26 = ProjectileProfiles.resolve((Entity)entity);
                        float renderScale = var26 != null ? var26.getRenderScale() : 1.0F;
                        float width = 0.3F * renderScale;
                        Vec3 position = historical ? sample.getPosition() : entity.getPosition(partialTick);
                        double distance = position.distanceTo(eyePos);
                        if (renderAge < 5.0 && distance <= 6.0) {
                           return;
                        }

                        double length = 0.7 * renderMotion.length();
                        poseStack.pushPose();

                        try {
                           if (!historical) {
                              ClientRenderHandler.markBulletRenderVisible(entity, partialTick);
                           }

                           ClientRenderHandler.transformProjectileModel(poseStack, (Entity)entity, partialTick, sample);
                           Axis var10001 = Axis.YP;
                           Intrinsics.checkNotNull(renderMotion);
                           poseStack.mulPose(var10001.rotationDegrees((float)VehicleVecUtils.getYRotFromVector(renderMotion)));
                           poseStack.mulPose(Axis.XP.rotationDegrees(-((float)VehicleVecUtils.getXRotFromVector(renderMotion))));
                           poseStack.scale(width, width, (float)length);
                           RenderType type = Companion.getRENDER_TYPE();
                           VertexConsumer var10002 = buffer.getBuffer(type);
                           int var10004 = OverlayTexture.NO_OVERLAY;
                           Object var10005 = entity.getEntityData().get(ProjectileEntity.COLOR_R);
                           Intrinsics.checkNotNullExpressionValue(var10005, "get(...)");
                           float var27 = ((Number)var10005).floatValue();
                           Object var10006 = entity.getEntityData().get(ProjectileEntity.COLOR_G);
                           Intrinsics.checkNotNullExpressionValue(var10006, "get(...)");
                           float var28 = ((Number)var10006).floatValue();
                           Object var10007 = entity.getEntityData().get(ProjectileEntity.COLOR_B);
                           Intrinsics.checkNotNullExpressionValue(var10007, "get(...)");
                           model.renderToBuffer(poseStack, var10002, packedLight, var10004, var27, var28, ((Number)var10007).floatValue(), 1.0F);
                        } finally {
                           poseStack.popPose();
                        }

                        return;
                     }
                  }
               }
            }
         }
      }
   }

   protected int getBlockLightLevel(@NotNull ProjectileEntity pEntity, @NotNull BlockPos pPos) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      Intrinsics.checkNotNullParameter(pPos, "pPos");
      return 15;
   }

   private static final RenderType RENDER_TYPE_delegate$lambda$0() {
      return RenderType.energySwirl(TEXTURE, 15.0F, 15.0F);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((ProjectileEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public boolean shouldRender(Entity p0, Frustum p1, double p2, double p3, double p4) {
      return this.shouldRender((ProjectileEntity)p0, p1, p2, p3, p4);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(Entity p0, float p1, float p2, PoseStack p3, MultiBufferSource p4, int p5) {
      this.render((ProjectileEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public int getBlockLightLevel(Entity p0, BlockPos p1) {
      return this.getBlockLightLevel((ProjectileEntity)p0, p1);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return ProjectileEntityRenderer.TEXTURE;
      }

      private final RenderType getRENDER_TYPE() {
         Lazy var1 = ProjectileEntityRenderer.RENDER_TYPE$delegate;
         Object var10000 = var1.getValue();
         Intrinsics.checkNotNullExpressionValue(var10000, "getValue(...)");
         return (RenderType)var10000;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
