package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.item.gun.GunItem;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class ItemRendererFixOverlay extends CommonOverlay {
   @NotNull
   public static final ItemRendererFixOverlay INSTANCE = new ItemRendererFixOverlay();

   private ItemRendererFixOverlay() {
      super("item_renderer_fix");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      ItemStack stack = $this$render.getPlayer().getMainHandItem();
      if (stack.getItem() instanceof GunItem) {
         $this$render.getGuiGraphics().pose().pushPose();
         $this$render.getGuiGraphics().pose().translate(-1145.0F, 0.0F, 0.0F);
         $this$render.getGui()
            .getMinecraft()
            .gameRenderer
            .itemInHandRenderer
            .renderItem(
               (LivingEntity)$this$render.getPlayer(),
               stack,
               ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
               false,
               $this$render.getGuiGraphics().pose(),
               (MultiBufferSource)$this$render.getGuiGraphics().bufferSource(),
               0
            );
         $this$render.getGuiGraphics().pose().popPose();
      }
   }
}
