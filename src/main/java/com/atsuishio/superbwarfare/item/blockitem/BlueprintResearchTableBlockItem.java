package com.atsuishio.superbwarfare.item.blockitem;

import com.atsuishio.superbwarfare.client.renderer.item.BlueprintResearchingTableBlockItemRenderer;
import com.atsuishio.superbwarfare.init.ModBlocks;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.function.Consumer;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;

public final class BlueprintResearchTableBlockItem extends BlockItem {
   public BlueprintResearchTableBlockItem() {
      super((Block)ModBlocks.BLUEPRINT_RESEARCH_TABLE.get(), new Properties());
   }

   public void initializeClient(@NotNull Consumer<IClientItemExtensions> consumer) {
      Intrinsics.checkNotNullParameter(consumer, "consumer");
      super.initializeClient(consumer);
      consumer.accept(new IClientItemExtensions() {
         private BlockEntityWithoutLevelRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               BlockEntityRenderDispatcher var10003 = MinecraftUtil.getMc().getBlockEntityRenderDispatcher();
               Intrinsics.checkNotNullExpressionValue(var10003, "getBlockEntityRenderDispatcher(...)");
               EntityModelSet var10004 = MinecraftUtil.getMc().getEntityModels();
               Intrinsics.checkNotNullExpressionValue(var10004, "getEntityModels(...)");
               this.renderer = new BlueprintResearchingTableBlockItemRenderer(var10003, var10004);
            }

            BlockEntityWithoutLevelRenderer var10000 = this.renderer;
            Intrinsics.checkNotNull(this.renderer);
            return var10000;
         }
      });
   }
}
