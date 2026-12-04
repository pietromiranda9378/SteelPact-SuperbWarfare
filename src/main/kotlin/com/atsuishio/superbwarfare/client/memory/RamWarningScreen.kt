package com.atsuishio.superbwarfare.client.memory

import com.atsuishio.superbwarfare.client.memory.ClientRamWarning.Attempt
import java.util.ArrayList
import java.util.Arrays
import java.util.Locale
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.MultiLineLabel
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText

public class RamWarningScreen(parent: Screen, maximumHeap: Long) : Screen(Component.literal("Bert’s Vehicle Pack: low memory") as Component) {
   private final val parent: Screen
   private final val maximumHeap: Long
   private final var message: MultiLineLabel
   private final var status: String?
   private final var attempt: Attempt?
   private final var busy: Boolean
   private final var controls: ArrayList<Button>
   private final var cancelButton: Button?

   init {
      this.parent = parent
      this.maximumHeap = maximumHeap
      this.message = MultiLineLabel.EMPTY
      this.controls = new ArrayList<>()
   }

   protected open fun init() {
      this.controls.clear()
      val buttonWidth: Locale = Locale.ROOT
      val `$this$forEach$iv`: Array<Any> = new Object[]{this.maximumHeap.toDouble() / 1073741824L.toDouble()}
      val var10000: java.lang.String = java.lang.String.format(buttonWidth, "%.1f", Arrays.copyOf(`$this$forEach$iv`, `$this$forEach$iv`.length))
      this.message = MultiLineLabel.create(
         this.font,
         Component.literal(
            "Minecraft is limited to $var10000 GiB of memory. At least 8 GiB is recommended for Bert’s Vehicle Pack. Restarting will open this same modpack with a 16 GiB maximum heap."
         ) as FormattedText,
         this.width - 36
      )
      val x: Int = this.width / 2 - Math.min(150, (this.width - 24) / 2)
      val var11: Int = Math.min(300, this.width - 24)
      val var12: Int = RangesKt.coerceAtLeast(this.height - 80, 110)
      this.controls
         .add(
            this.addRenderableWidget(
               Button.builder(Component.literal("Don’t show again") as Component, RamWarningScreen::init$lambda$0).bounds(x, var12, var11, 20).build() as GuiEventListener
            )
         )
      this.controls
         .add(
            this.addRenderableWidget(
               Button.builder(Component.literal("Allocate 16GB and restart") as Component, RamWarningScreen::init$lambda$2)
                  .bounds(x, var12 + 24, var11, 20)
                  .build() as GuiEventListener
            )
         )
      this.cancelButton = this.addRenderableWidget(
         Button.builder(Component.literal(if (this.busy) "Cancel" else "Continue") as Component, RamWarningScreen::init$lambda$3)
            .bounds(x, var12 + 48, var11, 20)
            .build() as GuiEventListener
      ) as Button

      for (Object element$iv : $this$forEach$iv) {
         (`element$iv` as Button).active = !this.busy
      }
   }

   public fun restarting() {
      this.status = "Restarting with 16GB…"
   }

   public fun failed() {
      this.busy = false
      this.attempt = null

      val `$this$forEach$iv`: java.lang.Iterable
      for (Object element$iv : $this$forEach$iv) {
         (`element$iv` as Button).active = true
      }

      if (this.cancelButton != null) {
         this.cancelButton.setMessage(Component.literal("Continue") as Component)
      }

      this.status = "Restart could not be prepared. Your game is still open."
   }

   public open fun onClose() {
      if (this.attempt != null) {
         this.attempt.cancel()
      }

      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent)
      }
   }

   public open fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      this.renderBackground(graphics)
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, 16777215)
      this.message.renderCentered(graphics, this.width / 2, 43, 11, 16777215)
      if (this.status != null) {
         graphics.drawCenteredString(
            this.font, this.font.plainSubstrByWidth(this.status, this.width - 24), this.width / 2, RangesKt.coerceAtLeast(this.height - 95, 96), 16764006
         )
      }

      super.render(graphics, mouseX, mouseY, partialTick)
   }

   @JvmStatic
   fun `init$lambda$0`(`this$0`: RamWarningScreen, it: Button) {
      if (ClientRamWarning.INSTANCE.hide()) {
         `this$0`.onClose()
      } else {
         `this$0`.status = "Could not save this preference. You can continue without saving."
      }
   }

   @JvmStatic
   fun `init$lambda$2`(`this$0`: RamWarningScreen, it: Button) {
      `this$0`.busy = true
      `this$0`.status = "Preparing restart…"

      val `$this$forEach$iv`: java.lang.Iterable
      for (Object element$iv : $this$forEach$iv) {
         (`element$iv` as Button).active = false
      }

      if (`this$0`.cancelButton != null) {
         `this$0`.cancelButton.setMessage(Component.literal("Cancel") as Component)
      }

      `this$0`.attempt = ClientRamWarning.INSTANCE.restart(`this$0`)
   }

   @JvmStatic
   fun `init$lambda$3`(`this$0`: RamWarningScreen, it: Button) {
      `this$0`.onClose()
   }
}
