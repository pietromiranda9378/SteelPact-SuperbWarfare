package com.atsuishio.superbwarfare.client.renderer.block;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.block.BlueprintResearchTableBlock;
import com.atsuishio.superbwarfare.block.entity.BlueprintResearchTableBlockEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockBone;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionfc;

public final class BlueprintResearchTableBlockEntityRenderer implements BlockEntityRenderer<BlueprintResearchTableBlockEntity> {
   @NotNull
   public static final BlueprintResearchTableBlockEntityRenderer.Companion Companion = new BlueprintResearchTableBlockEntityRenderer.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/bedrock/block/blueprint_research_table.png");
   @NotNull
   private static final ResourceLocation TEXTURE_E = Mod.Companion.loc("textures/bedrock/block/blueprint_research_table_e.png");

   // $VF: Could not properly define all variable types!
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public void render(
      @NotNull BlueprintResearchTableBlockEntity blockEntity,
      float partialTick,
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource buffer,
      int packedLight,
      int packedOverlay
   ) {
      Intrinsics.checkNotNullParameter(blockEntity, "blockEntity");
      Intrinsics.checkNotNullParameter(poseStack, "poseStack");
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      BedrockModel var10000 = BedrockModelLoader.getModel(BedrockModelLoader.INSTANCE.getBLUEPRINT_RESEARCH_TABLE_MODEL());
      if (var10000 != null) {
         BedrockModel model = var10000;
         BedrockBone var10 = model.getBone("rolling");
         if (var10 != null) {
            BedrockBone bone = var10;
            poseStack.pushPose();
            <unknown> var11;

            Direction var13 = (Direction)blockEntity.getBlockState().getValue((Property)BlueprintResearchTableBlock.FACING);
            float rot = switch (var11 == null ? -1 : BlueprintResearchTableBlockEntityRenderer.WhenMappings.$EnumSwitchMapping$0[var11.ordinal()]) {
               case 1 -> -90.0F;
               case 2 -> 180.0F;
               case 3 -> 90.0F;
               default -> 0.0F;
            };
            poseStack.translate(0.5, 0.0, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(rot));
            if (blockEntity.getCrafting()) {
               bone.rotation.mul((Quaternionfc)Axis.XP.rotationDegrees(blockEntity.getTick() * 8 % 360.0F));
            }

            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.entityTranslucent(TEXTURE)), packedLight, packedOverlay);
            model.renderToBuffer(poseStack, buffer.getBuffer(RenderType.eyes(TEXTURE_E)), packedLight, packedOverlay);
            model.applyPose(model.getBindPose());
            poseStack.popPose();
         }
      }
   }

   public boolean shouldRender(@NotNull BlueprintResearchTableBlockEntity pBlockEntity, @NotNull Vec3 pCameraPos) {
      Intrinsics.checkNotNullParameter(pBlockEntity, "pBlockEntity");
      Intrinsics.checkNotNullParameter(pCameraPos, "pCameraPos");
      return pBlockEntity.getBlockState().getValue((Property)BlueprintResearchTableBlock.PART) == BedPart.FOOT;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void render(BlockEntity p0, float p1, PoseStack p2, MultiBufferSource p3, int p4, int p5) {
      this.render((BlueprintResearchTableBlockEntity)p0, p1, p2, p3, p4, p5);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public boolean shouldRender(BlockEntity p0, Vec3 p1) {
      return this.shouldRender((BlueprintResearchTableBlockEntity)p0, p1);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return BlueprintResearchTableBlockEntityRenderer.TEXTURE;
      }

      @NotNull
      public final ResourceLocation getTEXTURE_E() {
         return BlueprintResearchTableBlockEntityRenderer.TEXTURE_E;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[Direction.values().length];

         try {
            var0[Direction.EAST.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Direction.SOUTH.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Direction.WEST.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
