package com.atsuishio.superbwarfare.client.tooltip;

import com.atsuishio.superbwarfare.client.screens.DogTagEditorScreen;
import com.atsuishio.superbwarfare.client.tooltip.component.DogTagImageComponent;
import com.atsuishio.superbwarfare.item.curio.DogTagItem;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class ClientDogTagImageTooltip implements ClientTooltipComponent {
   @NotNull
   public static final ClientDogTagImageTooltip.Companion Companion = new ClientDogTagImageTooltip.Companion(null);
   private final int tipWidth;
   private final int tipHeight;
   @NotNull
   private final ItemStack stack;

   public ClientDogTagImageTooltip(@NotNull DogTagImageComponent tooltip) {
      super();
      Intrinsics.checkNotNullParameter(tooltip, "tooltip");
      this.tipWidth = tooltip.getWidth();
      this.tipHeight = tooltip.getHeight();
      this.stack = tooltip.getStack();
   }

   protected final int getTipWidth() {
      return this.tipWidth;
   }

   protected final int getTipHeight() {
      return this.tipHeight;
   }

   @NotNull
   protected final ItemStack getStack() {
      return this.stack;
   }

   public void renderImage(@NotNull Font pFont, int pX, int pY, @NotNull GuiGraphics pGuiGraphics) {
      Intrinsics.checkNotNullParameter(pFont, "pFont");
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      if (this.stack.getTag() != null) {
         short[][] colors = DogTagItem.Companion.getColors(this.stack);
         if (!Companion.isAllMinusOne(colors)) {
            pGuiGraphics.pose().pushPose();

            for (int i = 0; i < 16; i++) {
               for (int j = 0; j < 16; j++) {
                  if (colors[i][j] != -1) {
                     pGuiGraphics.fill(
                        5 + pX + i * 4 + 4, 5 + pY + j * 4 + 4, 5 + pX + i * 4, 5 + pY + j * 4, DogTagEditorScreen.Companion.getColorByNum(colors[i][j])
                     );
                  }
               }
            }

            pGuiGraphics.pose().popPose();
         }
      }
   }

   public int getHeight() {
      return !Companion.shouldRenderIcon(this.stack) ? 0 : this.tipHeight;
   }

   public int getWidth(@NotNull Font pFont) {
      Intrinsics.checkNotNullParameter(pFont, "pFont");
      return !Companion.shouldRenderIcon(this.stack) ? 0 : this.tipWidth;
   }

      public static final class Companion {
      private Companion() {
      }

      public final boolean shouldRenderIcon(@NotNull ItemStack stack) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         if (stack.getTag() == null) {
            return false;
         } else {
            short[][] colors = DogTagItem.Companion.getColors(stack);
            return !this.isAllMinusOne(colors);
         }
      }

      public final boolean isAllMinusOne(@NotNull short[][] arr) {
         Intrinsics.checkNotNullParameter(arr, "arr");
         int var2 = 0;

         for (int var3 = ((Object[])arr).length; var2 < var3; var2++) {
            short[] row = arr[var2];
            int var5 = 0;

            for (int var6 = row.length; var5 < var6; var5++) {
               short element = row[var5];
               if (element != -1) {
                  return false;
               }
            }
         }

         return true;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
