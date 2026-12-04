package com.atsuishio.superbwarfare.client.memory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RamWarningScreen extends Screen {
   @NotNull
   private final Screen parent;
   private final long maximumHeap;
   private MultiLineLabel message;
   @Nullable
   private String status;
   @Nullable
   private ClientRamWarning.Attempt attempt;
   private boolean busy;
   @NotNull
   private ArrayList<Button> controls;
   @Nullable
   private Button cancelButton;

   public RamWarningScreen(@NotNull Screen parent, long maximumHeap) {
      Intrinsics.checkNotNullParameter(parent, "parent");
      super((Component)Component.literal("Bert’s Vehicle Pack: low memory"));
      this.parent = parent;
      this.maximumHeap = maximumHeap;
      this.message = MultiLineLabel.EMPTY;
      this.controls = new ArrayList<>();
   }

   protected void init() {
      this.controls.clear();
      Locale buttonWidth = Locale.ROOT;
      String y = "%.1f";
      Object[] $this$forEach$iv = new Object[]{(double)this.maximumHeap / 1073741824L};
      String var10000 = String.format(buttonWidth, y, Arrays.copyOf($this$forEach$iv, $this$forEach$iv.length));
      Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
      String allocated = var10000;
      this.message = MultiLineLabel.create(
         super.font,
         (FormattedText)Component.literal(
            "Minecraft is limited to "
               + allocated
               + " GiB of memory. At least 8 GiB is recommended for Bert’s Vehicle Pack. Restarting will open this same modpack with a 16 GiB maximum heap."
         ),
         super.width - 36
      );
      int x = super.width / 2 - Math.min(150, (super.width - 24) / 2);
      int buttonWidthx = Math.min(300, super.width - 24);
      int yx = RangesKt.coerceAtLeast(super.height - 80, 110);
      this.controls
         .add(
            this.addRenderableWidget(
               (GuiEventListener)Button.builder((Component)Component.literal("Don’t show again"), RamWarningScreen::init$lambda$0)
                  .bounds(x, yx, buttonWidthx, 20)
                  .build()
            )
         );
      this.controls
         .add(
            this.addRenderableWidget(
               (GuiEventListener)Button.builder((Component)Component.literal("Allocate 16GB and restart"), RamWarningScreen::init$lambda$2)
                  .bounds(x, yx + 24, buttonWidthx, 20)
                  .build()
            )
         );
      this.cancelButton = (Button)this.addRenderableWidget(
         (GuiEventListener)Button.builder((Component)Component.literal(this.busy ? "Cancel" : "Continue"), RamWarningScreen::init$lambda$3)
            .bounds(x, yx + 48, buttonWidthx, 20)
            .build()
      );
      Iterable $this$forEach$ivx = this.controls;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$ivx) {
         Button it = (Button)element$iv;
         int $i$a$_forEach_RamWarningScreen$init$4 = 0;
         it.active = !this.busy;
      }
   }

   public final void restarting() {
      this.status = "Restarting with 16GB…";
   }

   public final void failed() {
      this.busy = false;
      this.attempt = null;
      Iterable $this$forEach$iv = this.controls;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         Button it = (Button)element$iv;
         int $i$a$_forEach_RamWarningScreen$failed$1 = 0;
         it.active = true;
      }

      if (this.cancelButton != null) {
         this.cancelButton.setMessage((Component)Component.literal("Continue"));
      }

      this.status = "Restart could not be prepared. Your game is still open.";
   }

   public void onClose() {
      if (this.attempt != null) {
         this.attempt.cancel();
      }

      if (super.minecraft != null) {
         super.minecraft.setScreen(this.parent);
      }
   }

   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      this.renderBackground(graphics);
      graphics.drawCenteredString(super.font, super.title, super.width / 2, 16, 16777215);
      this.message.renderCentered(graphics, super.width / 2, 43, 11, 16777215);
      if (this.status != null) {
         String it = this.status;
         int $i$a$_let_RamWarningScreen$render$1 = 0;
         graphics.drawCenteredString(
            super.font, super.font.plainSubstrByWidth(it, super.width - 24), super.width / 2, RangesKt.coerceAtLeast(super.height - 95, 96), 16764006
         );
      }

      super.render(graphics, mouseX, mouseY, partialTick);
   }

   private static final void init$lambda$0(RamWarningScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (ClientRamWarning.INSTANCE.hide()) {
         this$0.onClose();
      } else {
         this$0.status = "Could not save this preference. You can continue without saving.";
      }
   }

   private static final void init$lambda$2(RamWarningScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.busy = true;
      this$0.status = "Preparing restart…";
      Iterable $this$forEach$iv = this$0.controls;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         Button itx = (Button)element$iv;
         int $i$a$_forEach_RamWarningScreen$init$2$1 = 0;
         itx.active = false;
      }

      if (this$0.cancelButton != null) {
         this$0.cancelButton.setMessage((Component)Component.literal("Cancel"));
      }

      this$0.attempt = ClientRamWarning.INSTANCE.restart(this$0);
   }

   private static final void init$lambda$3(RamWarningScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.onClose();
   }
}
