package com.atsuishio.superbwarfare.client.renderer.block;

import com.atsuishio.superbwarfare.block.VehicleAssemblingTableBlock;
import com.atsuishio.superbwarfare.block.entity.VehicleAssemblingTableBlockEntity;
import com.atsuishio.superbwarfare.block.property.BlockPart;
import com.atsuishio.superbwarfare.client.layer.block.VehicleAssemblingTableBlockLayer;
import com.atsuishio.superbwarfare.client.model.block.VehicleAssemblingTableBlockModel;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public final class VehicleAssemblingTableBlockEntityRenderer extends GeoBlockRenderer<VehicleAssemblingTableBlockEntity> {
   public VehicleAssemblingTableBlockEntityRenderer() {
      super(new VehicleAssemblingTableBlockModel());
      this.addRenderLayer(new VehicleAssemblingTableBlockLayer((GeoRenderer<VehicleAssemblingTableBlockEntity>)this));
   }

   @NotNull
   public RenderType getRenderType(
      @NotNull VehicleAssemblingTableBlockEntity animatable, @Nullable ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick
   ) {
      Intrinsics.checkNotNullParameter(animatable, "animatable");
      RenderType var10000 = RenderType.entityTranslucent(this.getTextureLocation((GeoAnimatable)animatable));
      Intrinsics.checkNotNullExpressionValue(var10000, "entityTranslucent(...)");
      return var10000;
   }

   public boolean shouldRender(@NotNull VehicleAssemblingTableBlockEntity blockEntity, @NotNull Vec3 cameraPos) {
      Intrinsics.checkNotNullParameter(blockEntity, "blockEntity");
      Intrinsics.checkNotNullParameter(cameraPos, "cameraPos");
      return blockEntity.getBlockState().getValue((Property)VehicleAssemblingTableBlock.BLOCK_PART) == BlockPart.FLB;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public RenderType getRenderType(GeoAnimatable p0, ResourceLocation p1, MultiBufferSource p2, float p3) {
      return this.getRenderType((VehicleAssemblingTableBlockEntity)p0, p1, p2, p3);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public boolean m_142756_(BlockEntity p0, Vec3 p1) {
      return this.shouldRender((VehicleAssemblingTableBlockEntity)p0, p1);
   }
}
