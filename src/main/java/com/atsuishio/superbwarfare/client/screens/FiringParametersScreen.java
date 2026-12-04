package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.network.message.send.FiringParametersEditMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class FiringParametersScreen extends Screen {
   @NotNull
   public static final FiringParametersScreen.Companion Companion = new FiringParametersScreen.Companion(null);
   @NotNull
   private final ItemStack stack;
   @NotNull
   private final InteractionHand hand;
   public EditBox posX;
   public EditBox posY;
   public EditBox posZ;
   public EditBox radius;
   private boolean isDepressed;
   private boolean init;
   private int imageWidth;
   private int imageHeight;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/firing_parameters.png");

   public FiringParametersScreen(@NotNull ItemStack stack, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(hand, "hand");
      super(GameNarrator.NO_TITLE);
      this.stack = stack;
      this.hand = hand;
      this.imageWidth = 94;
      this.imageHeight = 126;
      if (!this.stack.isEmpty()) {
         this.isDepressed = FiringParametersItemKt.getFiringParameters(this.stack).isDepressed();
      }
   }

   @NotNull
   public final EditBox getPosX() {
      if (this.posX != null) {
         return this.posX;
      } else {
         Intrinsics.throwUninitializedPropertyAccessException("posX");
         return null;
      }
   }

   public final void setPosX(@NotNull EditBox var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.posX = <set-?>;
   }

   @NotNull
   public final EditBox getPosY() {
      if (this.posY != null) {
         return this.posY;
      } else {
         Intrinsics.throwUninitializedPropertyAccessException("posY");
         return null;
      }
   }

   public final void setPosY(@NotNull EditBox var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.posY = <set-?>;
   }

   @NotNull
   public final EditBox getPosZ() {
      if (this.posZ != null) {
         return this.posZ;
      } else {
         Intrinsics.throwUninitializedPropertyAccessException("posZ");
         return null;
      }
   }

   public final void setPosZ(@NotNull EditBox var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.posZ = <set-?>;
   }

   @NotNull
   public final EditBox getRadius() {
      if (this.radius != null) {
         return this.radius;
      } else {
         Intrinsics.throwUninitializedPropertyAccessException("radius");
         return null;
      }
   }

   public final void setRadius(@NotNull EditBox var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.radius = <set-?>;
   }

   public final boolean isDepressed() {
      return this.isDepressed;
   }

   public final void setDepressed(boolean var1) {
      this.isDepressed = <set-?>;
   }

   protected final int getImageWidth() {
      return this.imageWidth;
   }

   protected final void setImageWidth(int var1) {
      this.imageWidth = <set-?>;
   }

   protected final int getImageHeight() {
      return this.imageHeight;
   }

   protected final void setImageHeight(int var1) {
      this.imageHeight = <set-?>;
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void tick() {
      super.tick();
      if (!this.init) {
         if (!this.stack.isEmpty()) {
            FiringParametersItem.Parameters parameters = FiringParametersItemKt.getFiringParameters(this.stack);
            BlockPos pos = parameters.pos();
            this.getPosX().setValue(String.valueOf(pos.getX()));
            this.getPosY().setValue(String.valueOf(pos.getY()));
            this.getPosZ().setValue(String.valueOf(pos.getZ()));
            this.getRadius().setValue(String.valueOf(Math.max(0, parameters.radius())));
         }

         this.init = true;
      }
   }

   public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      this.renderBackground(pGuiGraphics);
      this.renderBg(pGuiGraphics, pMouseX, pMouseY);
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      this.renderPositions(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
   }

   protected final void renderPositions(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      PoseStack poseStack = pGuiGraphics.pose();
      poseStack.pushPose();
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      poseStack.rotateAround(Axis.ZP.rotationDegrees(5.0F), i + 41, j + 22, 0.0F);
      this.getPosX().render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      this.getPosY().render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      this.getPosZ().render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      this.getRadius().render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      poseStack.popPose();
   }

   protected final void renderBg(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      pGuiGraphics.blit(TEXTURE, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 140, 140);
      if (pMouseX >= i + 12 && pMouseX <= i + 47 && pMouseY >= j + 89 && pMouseY <= j + 109) {
         pGuiGraphics.renderTooltip(
            super.font,
            (Component)(
               this.isDepressed
                  ? Component.translatable("tips.superbwarfare.mortar.target_pos.depressed_trajectory").withStyle(ChatFormatting.WHITE)
                  : Component.translatable("tips.superbwarfare.mortar.target_pos.lofted_trajectory").withStyle(ChatFormatting.WHITE)
            ),
            pMouseX,
            pMouseY
         );
      }
   }

   protected void init() {
      super.init();
      this.subInit();
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      FiringParametersScreen.ModeButton modeButton = new FiringParametersScreen.ModeButton(i + 12, j + 89, 35, 20);
      this.addRenderableWidget((GuiEventListener)modeButton);
      FiringParametersScreen.DoneButton doneButton = new FiringParametersScreen.DoneButton(i + 50, j + 94, 23, 14);
      this.addRenderableWidget((GuiEventListener)doneButton);
   }

   protected final void subInit() {
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      this.setPosX(new EditBox(super.font, i + 44, j + 20, 60, 12, (Component)Component.empty()));
      this.initEditBox(this.getPosX());
      this.setPosY(new EditBox(super.font, i + 43, j + 37, 60, 12, (Component)Component.empty()));
      this.initEditBox(this.getPosY());
      this.setPosZ(new EditBox(super.font, i + 42, j + 54, 60, 12, (Component)Component.empty()));
      this.initEditBox(this.getPosZ());
      this.setRadius(new EditBox(super.font, i + 41, j + 71, 20, 12, (Component)Component.empty()));
      this.initEditBox(this.getRadius());
      this.getRadius().setMaxLength(2);
      this.getRadius().setFilter(FiringParametersScreen::subInit$lambda$0);
   }

   protected final void initEditBox(@NotNull EditBox editBox) {
      Intrinsics.checkNotNullParameter(editBox, "editBox");
      editBox.setCanLoseFocus(true);
      editBox.setTextColor(11706236);
      editBox.setTextColorUneditable(5983292);
      editBox.setBordered(false);
      editBox.setMaxLength(9);
      this.addWidget((GuiEventListener)editBox);
      editBox.setEditable(true);
      editBox.setFilter(FiringParametersScreen::initEditBox$lambda$1);
   }

   private static final boolean subInit$lambda$0(String it) {
      Intrinsics.checkNotNull(it);
      CharSequence var1 = it;
      return new Regex("\\d*").matches(var1);
   }

   private static final boolean initEditBox$lambda$1(String it) {
      Intrinsics.checkNotNull(it);
      CharSequence var1 = it;
      return new Regex("-?\\d*").matches(var1);
   }

   // $VF: synthetic method
   public static final Minecraft access$getMinecraft$p(FiringParametersScreen $this) {
      return $this.minecraft;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   @OnlyIn(Dist.CLIENT)
      public final class DoneButton extends AbstractButton {
      public DoneButton(int pX, int pY, int pWidth, int pHeight) {
         super(pX, pY, pWidth, pHeight, (Component)Component.empty());
      }

      public void onPress() {
         if (FiringParametersScreen.this.init) {
            if (FiringParametersScreen.access$getMinecraft$p(FiringParametersScreen.this) != null) {
               Minecraft var10000 = FiringParametersScreen.access$getMinecraft$p(FiringParametersScreen.this);
               Intrinsics.checkNotNull(var10000);
               var10000.setScreen(null);
            }

            String var10003 = FiringParametersScreen.this.getPosX().getValue();
            Intrinsics.checkNotNullExpressionValue(var10003, "getValue(...)");
            int var10002 = this.getEditBoxValue(var10003);
            String var10004 = FiringParametersScreen.this.getPosY().getValue();
            Intrinsics.checkNotNullExpressionValue(var10004, "getValue(...)");
            int var3 = this.getEditBoxValue(var10004);
            String var10005 = FiringParametersScreen.this.getPosZ().getValue();
            Intrinsics.checkNotNullExpressionValue(var10005, "getValue(...)");
            int var4 = this.getEditBoxValue(var10005);
            byte var1 = 0;
            String var10006 = FiringParametersScreen.this.getRadius().getValue();
            Intrinsics.checkNotNullExpressionValue(var10006, "getValue(...)");
            int var2 = this.getEditBoxValue(var10006);
            MinecraftUtil.sendPacketToServer(
               new FiringParametersEditMessage(
                  var10002,
                  var3,
                  var4,
                  Math.max(var1, var2),
                  FiringParametersScreen.this.isDepressed(),
                  FiringParametersScreen.this.hand == InteractionHand.MAIN_HAND
               )
            );
         }
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         if (super.isHovered) {
            pGuiGraphics.blit(FiringParametersScreen.TEXTURE, this.getX(), this.getY(), 95.0F, 1.0F, 23, 14, 140, 140);
         }
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }

      public final int getEditBoxValue(@NotNull String value) {
         Intrinsics.checkNotNullParameter(value, "value");
         if (Intrinsics.areEqual(value, "-")) {
            return 0;
         } else {
            int var2;
            try {
               var2 = Integer.parseInt(value);
            } catch (NumberFormatException var4) {
               var2 = 0;
            }

            return var2;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
      public final class ModeButton extends AbstractButton {
      public ModeButton(int pX, int pY, int pWidth, int pHeight) {
         super(pX, pY, pWidth, pHeight, (Component)Component.empty());
      }

      public void onPress() {
         FiringParametersScreen.this.setDepressed(!FiringParametersScreen.this.isDepressed());
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         boolean isDepressed = FiringParametersScreen.this.isDepressed();
         pGuiGraphics.blit(
            FiringParametersScreen.TEXTURE,
            this.getX(),
            isDepressed ? this.getY() + 10 : this.getY(),
            96.0F,
            isDepressed ? 37 : 16,
            35,
            isDepressed ? 10 : 20,
            140,
            140
         );
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }
   }
}
