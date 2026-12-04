package com.atsuishio.superbwarfare.client.renderer.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus;
import com.atsuishio.superbwarfare.client.ClientRenderHandler;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.data.projectile.ProjectileModelScale;
import com.atsuishio.superbwarfare.data.projectile.ProjectileModelScales;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.projectile.BasicGeoProjectileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils;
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
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class BasicProjectileRenderer<T extends Entity & BasicGeoProjectileEntity> extends EntityRenderer<T> {
   @NotNull
   public static final BasicProjectileRenderer.Companion Companion = new BasicProjectileRenderer.Companion(null);
   @NotNull
   private final ProjectileVisualRenderHost visualHost;
   @NotNull
   private final WeakHashMap<Entity, Double> diagnosticSamples;
   @NotNull
   private final IdentityHashMap<EntityType<?>, ResourceLocation> textures;
   @NotNull
   private static final EulerAdditiveBlender BLENDER = (EulerAdditiveBlender)(
      new SimpleEulerAdditiveBlender((BoneTransformFactory)(new ZYXBoneTransformFactory()), BasicProjectileRenderer::BLENDER$lambda$3)
   );
   @NotNull
   private static final ResourceLocation FLARE_TEXTURE = Mod.Companion.loc("textures/bedrock/projectile/flare.png");
   private static final boolean DIAGNOSTICS = Boolean.getBoolean("bvp.diagnostics.scenarios");

   public BasicProjectileRenderer(@NotNull Context manager) {
      Intrinsics.checkNotNullParameter(manager, "manager");
      super(manager);
      this.visualHost = new ProjectileVisualRenderHost(manager);
      this.diagnosticSamples = new WeakHashMap<>();
      this.textures = new IdentityHashMap<>();
   }

   private final void recordRendered(T entity, float partialTick) {
      if (DIAGNOSTICS && EliteDiagnostics.isClientEnabled()) {
         double renderTick = (double)entity.level().getGameTime() + partialTick;
         Double var10001 = this.diagnosticSamples.get(entity);
         if (!(renderTick - (var10001 != null ? var10001 : Double.NEGATIVE_INFINITY) < 0.25)) {
            Double var6 = renderTick;
            this.diagnosticSamples.put(entity, var6);
            Object[] var5 = new Object[]{"render_tick", renderTick, "partial_tick", partialTick, "position", entity.getPosition(partialTick)};
            EliteDiagnostics.record(entity, "elite_flight", "PROJECTILE_RENDERED", var5);
         }
      }
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull T entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Map $this$getOrPut$iv = this.textures;
      Object key$iv = entity.getType();
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(key$iv);
      Object var9;
      if (value$iv == null) {
         int $i$a$_getOrPut_BasicProjectileRenderer$getTextureLocation$1 = 0;
         var9 = Mod.Companion;
         String var10001 = entity.getType().getDescriptionId();
         Intrinsics.checkNotNullExpressionValue(var10001, "getDescriptionId(...)");
         CharSequence var10 = var10001;
         String[] var7 = new String[]{"."};
         Object answer$iv = var9.loc("textures/bedrock/projectile/" + StringsKt.split$default(var10, var7, false, 0, 6, null).get(2) + ".png");
         $this$getOrPut$iv.put(key$iv, answer$iv);
         var9 = (Mod.Companion)answer$iv;
      } else {
         var9 = (Mod.Companion)value$iv;
      }

      Intrinsics.checkNotNullExpressionValue(var9, "getOrPut(...)");
      return (ResourceLocation)var9;
   }

   protected boolean shouldShowName(@NotNull T pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return false;
   }

   public void render(@NotNull T entity, float yaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      FlightRoundClientSample sample = ClientRenderHandler.projectileRenderSample(entity, partialTick);
      if (!ClientRenderHandler.hideProjectileModel(sample)) {
         boolean historical = sample.getStatus() == FlightRoundSampleStatus.ACTIVE;
         double renderAge = historical ? sample.getSimulationAge() : entity.tickCount;
         if (this.visualHost.render(entity, yaw, partialTick, poseStack, buffer, packedLight)) {
            this.recordRendered((T)entity, partialTick);
         } else if (!(renderAge <= ((BasicGeoProjectileEntity)entity).getHiddenTicks())) {
            BedrockModel var10000 = BedrockModelLoader.getModel(((BasicGeoProjectileEntity)entity).getModel());
            if (var10000 != null) {
               BedrockModel model = var10000;
               poseStack.pushPose();
               if (historical) {
                  ClientRenderHandler.transformProjectileModel(poseStack, entity, partialTick, sample);
               }

               poseStack.translate(0.0F, entity.getBbHeight() / 2, 0.0F);
               Vec3 var23;
               if (historical) {
                  var23 = sample.getVelocity().normalize();
               } else {
                  Vec3 vertexConsumer = Vec3.directionFromRotation(
                     Mth.lerp(partialTick, entity.xRotO, entity.getXRot()), Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())
                  );
                  int $i$a$_takeIf_BasicProjectileRenderer$render$look$1 = 0;
                  var23 = vertexConsumer.lengthSqr() > 1.0E-6 ? vertexConsumer : null;
                  if (var23 == null) {
                     var23 = entity.getLookAngle();
                  }
               }

               Vec3 look = var23;
               Axis var10001 = Axis.YP;
               Intrinsics.checkNotNull(look);
               poseStack.mulPose(var10001.rotationDegrees((float)VehicleVecUtils.getYRotFromVector(look)));
               poseStack.mulPose(Axis.XP.rotationDegrees(-((float)VehicleVecUtils.getXRotFromVector(look)) + 180.0F));
               String var24 = EntityType.getKey(entity.getType()).toString();
               Intrinsics.checkNotNullExpressionValue(var24, "toString(...)");
               ProjectileModelScale var25 = ProjectileModelScales.forType(var24);
               if (var25 != null) {
                  ProjectileModelScale it = var25;
                  int $i$a$_let_BasicProjectileRenderer$render$1 = 0;
                  poseStack.scale(it.getDiameterScale(), it.getDiameterScale(), it.getLengthScale());
               }

               RenderType renderType = RenderType.entityTranslucent(this.getTextureLocation((T)entity));
               VertexConsumer vertexConsumerx = buffer.getBuffer(renderType);
               if (((BasicGeoProjectileEntity)entity).getAnimationInstance() != null) {
                  BasicProjectileAnimationInstance var26 = ((BasicGeoProjectileEntity)entity).getAnimationInstance();
                  Intrinsics.checkNotNull(var26);
                  BasicProjectileAnimationInstance ani = var26;
                  ani.getContext().setPartialTick(partialTick);
                  ani.tick();
                  model.applyPose(BLENDER.blend(model.getBindPose(), ani.getPose()));
               }

               BedrockBone flare = model.getBone("flare");
               boolean flag = flare != null;
               if (flag) {
                  flare.visible = false;
               }

               model.renderToBuffer(poseStack, vertexConsumerx, packedLight, OverlayTexture.NO_OVERLAY);
               this.recordRendered((T)entity, partialTick);
               ResourceLocation texture = ((BasicGeoProjectileEntity)entity).getEmissiveTexture();
               if (texture != null) {
                  model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(texture)), packedLight, OverlayTexture.NO_OVERLAY);
               }

               if (flag && renderAge > ((BasicGeoProjectileEntity)entity).getFlareHiddenTicks()) {
                  flare.visible = true;
                  flare.rotation.rotationZ(2.5F * ((float)Math.random() - 0.5F));
                  flare.xScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6);
                  flare.yScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6);
                  flare.zScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6);
                  flare.render(poseStack, buffer.getBuffer(RenderType.eyes(FLARE_TEXTURE)), packedLight, OverlayTexture.NO_OVERLAY);
               }

               poseStack.popPose();
            }
         }
      }
   }

   private static final PoseBuilder BLENDER$lambda$3() {
      return (PoseBuilder)(new ArrayPoseBuilder());
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final EulerAdditiveBlender getBLENDER() {
         return BasicProjectileRenderer.BLENDER;
      }

      @NotNull
      public final ResourceLocation getFLARE_TEXTURE() {
         return BasicProjectileRenderer.FLARE_TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
