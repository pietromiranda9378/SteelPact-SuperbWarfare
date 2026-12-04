package com.atsuishio.superbwarfare.client.aircraft

import com.mojang.blaze3d.vertex.PoseStack
import java.util.LinkedHashMap
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemDisplayContext
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.minecraftforge.registries.ForgeRegistries

public object AircraftStoreItemRenderer {
   private final val assets: LinkedHashMap<ResourceLocation, com.atsuishio.superbwarfare.client.aircraft.AircraftStoreItemRenderer.Asset?> =
      LinkedHashMap()

   @JvmStatic
   public fun resourceExists(id: ResourceLocation): Boolean {
      return Minecraft.getInstance().getResourceManager().getResource(id).isPresent()
   }

   @JvmStatic
   public fun clear() {
      assets.clear()
   }

   @JvmStatic
   public fun render(id: ResourceLocation, pose: PoseStack, buffers: MultiBufferSource, light: Int): Boolean {
      val mc: Minecraft = Minecraft.getInstance()
      if (!assets.containsKey(id)) {
         if (assets.size() >= 64) {
            return false
         }

         val asset: Item = ForgeRegistries.ITEMS.getValue(id) as Item
         val stack: ItemStack = if (asset != null && asset != Items.AIR) ItemStack(asset as ItemLike) else ItemStack.EMPTY
         val model: BakedModel = if (stack.isEmpty()) null else mc.getItemRenderer().getModel(stack, mc.level as Level, null, 0)
         val var10000: java.util.Map = assets
         val var10002: AircraftStoreItemRenderer.Asset
         if (model != null && !model.isCustomRenderer()) {
            var10002 = AircraftStoreItemRenderer.Asset(stack, model)
         } else {
            var10002 = null
         }

         var10000.put(id, var10002)
      }

      val var9: AircraftStoreItemRenderer.Asset = assets.get(id)
      if (var9 == null) {
         return false
      } else {
         mc.getItemRenderer().render(var9.getStack(), ItemDisplayContext.FIXED, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, var9.getModel())
         return true
      }
   }

   private data class Asset(val stack: ItemStack, val model: BakedModel) {
      public final val stack: ItemStack
      public final val model: BakedModel

      init {
         this.stack = stack
         this.model = model
      }

      public operator fun component1(): ItemStack {
         return this.stack
      }

      public operator fun component2(): BakedModel {
         return this.model
      }

      public fun copy(stack: ItemStack = this.stack, model: BakedModel = this.model): com.atsuishio.superbwarfare.client.aircraft.AircraftStoreItemRenderer.Asset {
         return AircraftStoreItemRenderer.Asset(stack, model)
      }

      public override fun toString(): String {
         return "Asset(stack=${this.stack}, model=${this.model})"
      }

      public override fun hashCode(): Int {
         return this.stack.hashCode() * 31 + this.model.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftStoreItemRenderer.Asset) {
            return false
         } else {
            val var2: AircraftStoreItemRenderer.Asset = other as AircraftStoreItemRenderer.Asset
            if (!(this.stack == (other as AircraftStoreItemRenderer.Asset).stack)) {
               return false
            } else {
               return this.model == var2.model
            }
         }
      }
   }
}
