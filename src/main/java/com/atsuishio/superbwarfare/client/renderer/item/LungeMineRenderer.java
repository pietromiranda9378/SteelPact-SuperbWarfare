package com.atsuishio.superbwarfare.client.renderer.item;

import com.atsuishio.superbwarfare.client.animation.AnimationHelper;
import com.atsuishio.superbwarfare.client.model.item.LungeMineModel;
import com.atsuishio.superbwarfare.item.LungeMine;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class LungeMineRenderer extends GeoItemRenderer<LungeMine> {
   private boolean renderArms;
   @Nullable
   private MultiBufferSource currentBuffer;
   @Nullable
   private RenderType renderType;
   @Nullable
   private ItemDisplayContext transformType;
   @Nullable
   private LungeMine animatable;

   public LungeMineRenderer() {
      super(new LungeMineModel());
   }

   @NotNull
   public RenderType getRenderType(
      @Nullable LungeMine animatable, @Nullable ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick
   ) {
      RenderType var10000 = RenderType.entityTranslucent(this.getTextureLocation(animatable));
      Intrinsics.checkNotNullExpressionValue(var10000, "entityTranslucent(...)");
      return var10000;
   }

   protected final boolean getRenderArms() {
      return this.renderArms;
   }

   protected final void setRenderArms(boolean var1) {
      this.renderArms = <set-?>;
   }

   @Nullable
   protected final MultiBufferSource getCurrentBuffer() {
      return this.currentBuffer;
   }

   protected final void setCurrentBuffer(@Nullable MultiBufferSource var1) {
      this.currentBuffer = <set-?>;
   }

   @Nullable
   protected final RenderType getRenderType() {
      return this.renderType;
   }

   protected final void setRenderType(@Nullable RenderType var1) {
      this.renderType = <set-?>;
   }

   @Nullable
   public final ItemDisplayContext getTransformType() {
      return this.transformType;
   }

   public final void setTransformType(@Nullable ItemDisplayContext var1) {
      this.transformType = <set-?>;
   }

   @Nullable
   protected final LungeMine getAnimatable() {
      return this.animatable;
   }

   protected final void setAnimatable(@Nullable LungeMine var1) {
      this.animatable = <set-?>;
   }

   public void m_108829_(
      @NotNull ItemStack stack,
      @NotNull ItemDisplayContext transformType,
      @NotNull PoseStack matrixStack,
      @NotNull MultiBufferSource bufferIn,
      int combinedLightIn,
      int packedOverlay
   ) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(transformType, "transformType");
      Intrinsics.checkNotNullParameter(matrixStack, "matrixStack");
      Intrinsics.checkNotNullParameter(bufferIn, "bufferIn");
      this.transformType = transformType;
      if (this.animatable != null) {
         LungeMine var10000 = this.animatable;
         Intrinsics.checkNotNull(this.animatable);
         var10000.getTransformType(transformType);
      }

      super.m_108829_(stack, transformType, matrixStack, bufferIn, combinedLightIn, packedOverlay);
   }

   public void actuallyRender(
      @Nullable PoseStack matrixStackIn,
      @Nullable LungeMine animatable,
      @Nullable BakedGeoModel model,
      @Nullable RenderType type,
      @Nullable MultiBufferSource renderTypeBuffer,
      @Nullable VertexConsumer vertexBuilder,
      boolean isRenderer,
      float partialTicks,
      int packedLightIn,
      int packedOverlayIn,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      this.currentBuffer = renderTypeBuffer;
      this.renderType = type;
      this.animatable = animatable;
      super.actuallyRender(
         matrixStackIn,
         animatable,
         model,
         type,
         renderTypeBuffer,
         vertexBuilder,
         isRenderer,
         partialTicks,
         packedLightIn,
         packedOverlayIn,
         red,
         green,
         blue,
         alpha
      );
      if (this.renderArms) {
         this.renderArms = false;
      }
   }

   public void renderRecursively(
      @Nullable PoseStack stack,
      @Nullable LungeMine animatable,
      @NotNull GeoBone bone,
      @Nullable RenderType type,
      @Nullable MultiBufferSource buffer,
      @Nullable VertexConsumer bufferIn,
      boolean isReRender,
      float partialTick,
      int packedLightIn,
      int packedOverlayIn,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Intrinsics.checkNotNullParameter(bone, "bone");
      String name = bone.getName();
      boolean renderingArms = false;
      if (!Intrinsics.areEqual(name, "Lefthand") && !Intrinsics.areEqual(name, "Righthand")) {
         bone.setHidden(false);
      } else {
         bone.setHidden(true);
         renderingArms = true;
      }

      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         ItemDisplayContext var18 = this.transformType;
         Intrinsics.checkNotNull(this.transformType);
         if (var18.firstPerson() && renderingArms) {
            AnimationHelper.renderArms(player, super.renderPerspective, stack, name, bone, buffer, type, packedLightIn, false);
         }

         super.renderRecursively(
            stack, animatable, bone, type, buffer, bufferIn, isReRender, partialTick, packedLightIn, packedOverlayIn, red, green, blue, alpha
         );
      }
   }

   // $VF: synthetic method
   // $VF: bridge method
   public RenderType getRenderType(GeoAnimatable p0, ResourceLocation p1, MultiBufferSource p2, float p3) {
      return this.getRenderType((LungeMine)p0, p1, p2, p3);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void actuallyRender(
      PoseStack p0,
      Item p1,
      BakedGeoModel p2,
      RenderType p3,
      MultiBufferSource p4,
      VertexConsumer p5,
      boolean p6,
      float p7,
      int p8,
      int p9,
      float p10,
      float p11,
      float p12,
      float p13
   ) {
      this.actuallyRender(p0, (LungeMine)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void actuallyRender(
      PoseStack p0,
      GeoAnimatable p1,
      BakedGeoModel p2,
      RenderType p3,
      MultiBufferSource p4,
      VertexConsumer p5,
      boolean p6,
      float p7,
      int p8,
      int p9,
      float p10,
      float p11,
      float p12,
      float p13
   ) {
      this.actuallyRender(p0, (LungeMine)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void renderRecursively(
      PoseStack p0,
      Item p1,
      GeoBone p2,
      RenderType p3,
      MultiBufferSource p4,
      VertexConsumer p5,
      boolean p6,
      float p7,
      int p8,
      int p9,
      float p10,
      float p11,
      float p12,
      float p13
   ) {
      this.renderRecursively(p0, (LungeMine)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void renderRecursively(
      PoseStack p0,
      GeoAnimatable p1,
      GeoBone p2,
      RenderType p3,
      MultiBufferSource p4,
      VertexConsumer p5,
      boolean p6,
      float p7,
      int p8,
      int p9,
      float p10,
      float p11,
      float p12,
      float p13
   ) {
      this.renderRecursively(p0, (LungeMine)p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
   }
}
