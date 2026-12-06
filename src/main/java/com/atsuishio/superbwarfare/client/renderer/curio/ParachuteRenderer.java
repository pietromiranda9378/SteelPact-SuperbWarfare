package com.atsuishio.superbwarfare.client.renderer.curio;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.model.curio.ParachuteModel;
import com.atsuishio.superbwarfare.item.curio.ParachuteItem;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.CameraType;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.client.event.RenderLivingEvent.Post;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public final class ParachuteRenderer implements ICurioRenderer {
   @NotNull
   public static final ParachuteRenderer.Companion Companion = new ParachuteRenderer.Companion(null);
   @NotNull
   private final ParachuteModel model;
   @Nullable
   private static ParachuteModel parachuteModel;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/curio/parachute.png");

   public ParachuteRenderer() {
      ModelPart var10003 = MinecraftUtil.getMc().getEntityModels().bakeLayer(ParachuteModel.Companion.getLAYER_LOCATION());
      Intrinsics.checkNotNullExpressionValue(var10003, "bakeLayer(...)");
      this.model = new ParachuteModel(var10003);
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
      matrixStack.scale(0.5F, 0.5F, 0.5F);
      matrixStack.translate(0.0, 1.25, 0.0);
      if (stack.getOrCreateTag().getBoolean("Open")) {
         LivingEntity entity = slotContext.entity();
         this.model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTicks);
         ParachuteModel var10000 = this.model;
         Intrinsics.checkNotNull(entity);
         var10000.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
         VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(renderTypeBuffer, RenderType.armorCutoutNoCull(TEXTURE), false, stack.hasFoil());
         var10000 = this.model;
         Intrinsics.checkNotNull(vertexConsumer);
         var10000.renderToBuffer(matrixStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      }

      matrixStack.popPose();
   }

   @EventBusSubscriber(value = Dist.CLIENT, bus = Bus.FORGE)
      public static final class Companion {
      private Companion() {
      }

      @SubscribeEvent
      public static void __sub_onRenderLevelStage_1(@NotNull RenderLevelStageEvent event) {
         Companion.onRenderLevelStage(event);
      }

      public final void onRenderLevelStage(@NotNull RenderLevelStageEvent event) {
         Intrinsics.checkNotNullParameter(event, "event");
         RenderBuffers buffers = MinecraftUtil.getMc().renderBuffers();
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            if (ParachuteItem.Companion.isParachuteOpen((LivingEntity)player)) {
               if (ParachuteItem.Companion.isParachuteVisible((LivingEntity)player)) {
                  PoseStack stack = event.getPoseStack();
                  if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS && MinecraftUtil.getMc().options.getCameraType() == CameraType.FIRST_PERSON) {
                     stack.pushPose();
                     if (ParachuteRenderer.parachuteModel == null) {
                        ModelPart var10002 = MinecraftUtil.getMc().getEntityModels().bakeLayer(ParachuteModel.Companion.getLAYER_LOCATION());
                        Intrinsics.checkNotNullExpressionValue(var10002, "bakeLayer(...)");
                        ParachuteRenderer.parachuteModel = new ParachuteModel(var10002);
                     }

                     stack.mulPose(Axis.XP.rotationDegrees(180.0F));
                     stack.mulPose(Axis.YP.rotationDegrees(player.getViewYRot(1.0F)));
                     stack.translate(0.0, 1.5, 0.0);
                     ParachuteModel var5 = ParachuteRenderer.parachuteModel;
                     Intrinsics.checkNotNull(var5);
                     var5.prepareMobModel((LivingEntity)player, 0.0F, 0.0F, event.getPartialTick());
                     ParachuteModel var6 = ParachuteRenderer.parachuteModel;
                     Intrinsics.checkNotNull(var6);
                     var6.setupAnim((LivingEntity)player, 0.0F, 0.0F, (float)player.tickCount, 0.0F, 0.0F);
                     ParachuteModel var7 = ParachuteRenderer.parachuteModel;
                     Intrinsics.checkNotNull(var7);
                     Intrinsics.checkNotNull(stack);
                     VertexConsumer var8 = buffers.bufferSource().getBuffer(RenderType.armorCutoutNoCull(ParachuteRenderer.TEXTURE));
                     Intrinsics.checkNotNullExpressionValue(var8, "getBuffer(...)");
                     var7.renderToBuffer(stack, var8, 16777215, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                     stack.popPose();
                  }
               }
            }
         }
      }

      @SubscribeEvent
      public static void __sub_onRenderLiving_2(@NotNull Post<LivingEntity, EntityModel<LivingEntity>> event) {
         Companion.onRenderLiving(event);
      }

      public final void onRenderLiving(@NotNull Post<LivingEntity, EntityModel<LivingEntity>> event) {
         Intrinsics.checkNotNullParameter(event, "event");
         LivingEntity var10000 = event.getEntity();
         if (var10000 != null) {
            LivingEntity entity = var10000;
            if (!(entity instanceof Player)) {
               if (ParachuteItem.Companion.isParachuteOpen(entity)) {
                  if (ParachuteItem.Companion.isParachuteVisible(entity)) {
                     PoseStack stack = event.getPoseStack();
                     stack.pushPose();
                     if (ParachuteRenderer.parachuteModel == null) {
                        ModelPart var10002 = MinecraftUtil.getMc().getEntityModels().bakeLayer(ParachuteModel.Companion.getLAYER_LOCATION());
                        Intrinsics.checkNotNullExpressionValue(var10002, "bakeLayer(...)");
                        ParachuteRenderer.parachuteModel = new ParachuteModel(var10002);
                     }

                     RenderBuffers buffers = MinecraftUtil.getMc().renderBuffers();
                     stack.scale(0.5F, 0.5F, 0.5F);
                     stack.mulPose(Axis.XP.rotationDegrees(180.0F));
                     stack.mulPose(Axis.YP.rotationDegrees(entity.getViewYRot(1.0F)));
                     stack.translate(0.0, -1.5, 0.0);
                     ParachuteModel var5 = ParachuteRenderer.parachuteModel;
                     Intrinsics.checkNotNull(var5);
                     var5.prepareMobModel(entity, 0.0F, 0.0F, event.getPartialTick());
                     ParachuteModel var6 = ParachuteRenderer.parachuteModel;
                     Intrinsics.checkNotNull(var6);
                     var6.setupAnim(entity, 0.0F, 0.0F, (float)entity.tickCount, 0.0F, 0.0F);
                     ParachuteModel var7 = ParachuteRenderer.parachuteModel;
                     Intrinsics.checkNotNull(var7);
                     Intrinsics.checkNotNull(stack);
                     VertexConsumer var8 = buffers.bufferSource().getBuffer(RenderType.armorCutoutNoCull(ParachuteRenderer.TEXTURE));
                     Intrinsics.checkNotNullExpressionValue(var8, "getBuffer(...)");
                     var7.renderToBuffer(stack, var8, 16777215, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
                     stack.popPose();
                  }
               }
            }
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
