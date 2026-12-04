package com.atsuishio.superbwarfare.client.renderer.curio;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.model.curio.ThermalImagingGogglesModel;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public final class ThermalImagingGogglesRenderer implements ICurioRenderer {
   @NotNull
   public static final ThermalImagingGogglesRenderer.Companion Companion = new ThermalImagingGogglesRenderer.Companion(null);
   @NotNull
   private final ThermalImagingGogglesModel model;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/curio/thermal_imaging_goggles.png");

   public ThermalImagingGogglesRenderer() {
      ModelPart var10003 = MinecraftUtil.getMc().getEntityModels().bakeLayer(ThermalImagingGogglesModel.Companion.getLAYER_LOCATION());
      Intrinsics.checkNotNullExpressionValue(var10003, "bakeLayer(...)");
      this.model = new ThermalImagingGogglesModel(var10003);
   }

   public <T extends LivingEntity, M extends EntityModel<T>> void render(
      @NotNull ItemStack stack,
      @NotNull SlotContext slotContext,
      @NotNull PoseStack matrixStack,
      @Nullable RenderLayerParent<T, M> renderLayerParent,
      @NotNull MultiBufferSource renderTypeBuffer,
      int light,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(slotContext, "slotContext");
      Intrinsics.checkNotNullParameter(matrixStack, "matrixStack");
      Intrinsics.checkNotNullParameter(renderTypeBuffer, "renderTypeBuffer");
      matrixStack.pushPose();
      LivingEntity entity = slotContext.entity();
      this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
      this.model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
      ModelPart[] vertexConsumer = new ModelPart[]{this.model.getBone()};
      ICurioRenderer.followHeadRotations(entity, vertexConsumer);
      VertexConsumer vertexConsumerx = ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(TEXTURE), false, stack.hasFoil());
      ThermalImagingGogglesModel var10000 = this.model;
      Intrinsics.checkNotNull(vertexConsumerx);
      var10000.renderToBuffer(matrixStack, vertexConsumerx, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      matrixStack.popPose();
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
