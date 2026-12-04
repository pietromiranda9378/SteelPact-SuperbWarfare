package com.atsuishio.superbwarfare.client.renderer.block

import com.atsuishio.superbwarfare.block.VehicleAssemblingTableBlock
import com.atsuishio.superbwarfare.block.entity.VehicleAssemblingTableBlockEntity
import com.atsuishio.superbwarfare.block.property.BlockPart
import com.atsuishio.superbwarfare.client.model.block.VehicleAssemblingTableBlockModel
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.phys.Vec3
import software.bernie.geckolib.core.animatable.GeoAnimatable
import software.bernie.geckolib.renderer.GeoBlockRenderer

public class VehicleAssemblingTableBlockEntityRenderer : GeoBlockRenderer(VehicleAssemblingTableBlockModel()) {
   public open fun getRenderType(
      animatable: VehicleAssemblingTableBlockEntity,
      texture: ResourceLocation?,
      bufferSource: MultiBufferSource?,
      partialTick: Float
   ): RenderType {
      val var10000: RenderType = RenderType.entityTranslucent(this.getTextureLocation(animatable as GeoAnimatable))
      return var10000
   }

   public open fun shouldRender(blockEntity: VehicleAssemblingTableBlockEntity, cameraPos: Vec3): Boolean {
      return blockEntity.getBlockState().getValue(VehicleAssemblingTableBlock.BLOCK_PART as Property) === BlockPart.FLB
   }
}
