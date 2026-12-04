package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.client.overlay.components.BaseComponent;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public abstract class CommonOverlay implements IGuiOverlay {
   @NotNull
   private final String ID;
   @NotNull
   private final List<BaseComponent> components;
   private RenderContext context;

   public CommonOverlay(@NotNull String id) {
      Intrinsics.checkNotNullParameter(id, "id");
      super();
      this.ID = "superbwarfare_" + id;
      this.components = new ArrayList<>();
   }

   @NotNull
   public final String getID() {
      return this.ID;
   }

   @NotNull
   public final List<BaseComponent> getComponents() {
      return this.components;
   }

   public final void registerComponents(@NotNull BaseComponent... components) {
      Intrinsics.checkNotNullParameter(components, "components");
      CollectionsKt.addAll(this.components, components);
   }

   public void preRender(@NotNull RenderContext $this$preRender) {
      Intrinsics.checkNotNullParameter($this$preRender, "<this>");
   }

   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      Iterable $this$forEach$iv = this.components;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         BaseComponent it = (BaseComponent)element$iv;
         int $i$a$_forEach_CommonOverlay$render$1 = 0;
         if (it.shouldRender()) {
            int $i$a$_apply_CommonOverlay$render$1$1 = 0;
            it.renderComponent($this$render);
         }
      }
   }

   public boolean shouldRender() {
      return !MinecraftUtil.getOptions().hideGui && !MinecraftUtil.isNullOrSpector((Player)MinecraftUtil.getLocalPlayer());
   }

   public void render(@NotNull ForgeGui gui, @NotNull GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
      Intrinsics.checkNotNullParameter(gui, "gui");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      if (this.shouldRender()) {
         if (this.context == null) {
            this.context = new RenderContext(gui, guiGraphics, partialTick, screenWidth, screenHeight);
         } else {
            RenderContext var10000 = this.context;
            if (this.context == null) {
               Intrinsics.throwUninitializedPropertyAccessException("context");
               var10000 = null;
            }

            var10000.setGui(gui);
            var10000 = this.context;
            if (this.context == null) {
               Intrinsics.throwUninitializedPropertyAccessException("context");
               var10000 = null;
            }

            var10000.setGuiGraphics(guiGraphics);
            var10000 = this.context;
            if (this.context == null) {
               Intrinsics.throwUninitializedPropertyAccessException("context");
               var10000 = null;
            }

            var10000.setPartialTick(partialTick);
            var10000 = this.context;
            if (this.context == null) {
               Intrinsics.throwUninitializedPropertyAccessException("context");
               var10000 = null;
            }

            var10000.setScreenWidth(screenWidth);
            var10000 = this.context;
            if (this.context == null) {
               Intrinsics.throwUninitializedPropertyAccessException("context");
               var10000 = null;
            }

            var10000.setScreenHeight(screenHeight);
         }

         RenderContext var12 = this.context;
         if (this.context == null) {
            Intrinsics.throwUninitializedPropertyAccessException("context");
            var12 = null;
         }

         RenderContext $this$render_u24lambda_u242 = var12;
         int $i$a$_with_CommonOverlay$render$2 = 0;
         this.preRender($this$render_u24lambda_u242);
         this.render($this$render_u24lambda_u242);
      }
   }
}
