package com.atsuishio.superbwarfare.client.renderer.entity;

import com.atsuishio.superbwarfare.entity.effect.TransientLightEntity;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.NotNull;

public final class TransientLightRenderer extends EntityRenderer<TransientLightEntity> {
   public TransientLightRenderer(@NotNull Context context) {
      Intrinsics.checkNotNullParameter(context, "context");
      super(context);
   }

   @NotNull
   public ResourceLocation getTextureLocation(@NotNull TransientLightEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      ResourceLocation var10000 = InventoryMenu.BLOCK_ATLAS;
      Intrinsics.checkNotNullExpressionValue(InventoryMenu.BLOCK_ATLAS, "BLOCK_ATLAS");
      return var10000;
   }

   protected boolean shouldShowName(@NotNull TransientLightEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return false;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public ResourceLocation getTextureLocation(Entity p0) {
      return this.getTextureLocation((TransientLightEntity)p0);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public boolean shouldShowName(Entity p0) {
      return this.shouldShowName((TransientLightEntity)p0);
   }
}
