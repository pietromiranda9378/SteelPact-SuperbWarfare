package com.atsuishio.superbwarfare.client.overlay.components;

import com.atsuishio.superbwarfare.client.overlay.RenderContext;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

public final class StringComponent extends BaseComponent {
   @NotNull
   private Font font;
   @NotNull
   private MutableComponent component;
   private int color;
   private boolean dropShadow;

   public StringComponent(
      @NotNull AnchorPoint baseAnchorPoint,
      @NotNull AnchorPoint componentAnchorPoint,
      @NotNull Font font,
      @NotNull MutableComponent component,
      int color,
      boolean dropShadow
   ) {
      Intrinsics.checkNotNullParameter(baseAnchorPoint, "baseAnchorPoint");
      Intrinsics.checkNotNullParameter(componentAnchorPoint, "componentAnchorPoint");
      Intrinsics.checkNotNullParameter(font, "font");
      Intrinsics.checkNotNullParameter(component, "component");
      super(baseAnchorPoint, componentAnchorPoint);
      this.font = font;
      this.component = component;
      this.color = color;
      this.dropShadow = dropShadow;
   }

   // $VF: synthetic method
   public StringComponent(AnchorPoint var1, AnchorPoint var2, Font var3, MutableComponent var4, int var5, boolean var6, int var7, DefaultConstructorMarker var8) {
      if ((var7 & 1) != 0) {
         var1 = AnchorPointKt.getCENTER();
      }

      if ((var7 & 2) != 0) {
         var2 = AnchorPointKt.getLEFT_TOP();
      }

      if ((var7 & 4) != 0) {
         var3 = MinecraftUtil.getFont();
      }

      if ((var7 & 8) != 0) {
         var4 = Component.empty();
      }

      if ((var7 & 16) != 0) {
         var5 = -1;
      }

      if ((var7 & 32) != 0) {
         var6 = false;
      }

      this(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   public final Font getFont() {
      return this.font;
   }

   public final void setFont(@NotNull Font var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.font = <set-?>;
   }

   @NotNull
   public final MutableComponent getComponent() {
      return this.component;
   }

   public final void setComponent(@NotNull MutableComponent var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.component = <set-?>;
   }

   public final int getColor() {
      return this.color;
   }

   public final void setColor(int var1) {
      this.color = <set-?>;
   }

   public final boolean getDropShadow() {
      return this.dropShadow;
   }

   public final void setDropShadow(boolean var1) {
      this.dropShadow = <set-?>;
   }

   @Override
   public float getWidth() {
      return this.font.getSplitter().stringWidth(this.component.getVisualOrderText());
   }

   @Override
   public float getHeight() {
      return this.font.lineHeight;
   }

   @Override
   public void renderComponent(@NotNull RenderContext $this$renderComponent) {
      Intrinsics.checkNotNullParameter($this$renderComponent, "<this>");
      $this$renderComponent.getGuiGraphics()
         .drawString(
            this.font, this.component.getVisualOrderText(), this.getX($this$renderComponent), this.getY($this$renderComponent), this.color, this.dropShadow
         );
   }

   public StringComponent() {
      this(null, null, null, null, 0, false, 63, null);
   }
}
