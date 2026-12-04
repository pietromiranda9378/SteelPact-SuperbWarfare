package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.entity.effect.TransientLightEntity
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.inventory.InventoryMenu

public class TransientLightRenderer(context: Context) : EntityRenderer(context) {
   public open fun getTextureLocation(entity: TransientLightEntity): ResourceLocation {
      val var10000: ResourceLocation = InventoryMenu.BLOCK_ATLAS
      return var10000
   }

   protected open fun shouldShowName(entity: TransientLightEntity): Boolean {
      return false
   }
}
