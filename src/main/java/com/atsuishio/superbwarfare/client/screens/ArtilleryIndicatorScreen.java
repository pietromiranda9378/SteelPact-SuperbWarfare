package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.network.message.send.FiringParametersEditMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import net.minecraft.ChatFormatting;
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
public class ArtilleryIndicatorScreen extends Screen {
   @NotNull
   public static final ArtilleryIndicatorScreen.Companion Companion = new ArtilleryIndicatorScreen.Companion(null);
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
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/artillery_indicator.png");

   public ArtilleryIndicatorScreen(@NotNull ItemStack stack, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(hand, "hand");
      super((Component)Component.translatable("item.superbwarfare.artillery_indicator"));
      this.stack = stack;
      this.hand = hand;
      this.imageWidth = 176;
      this.imageHeight = 84;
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

   public boolean isPauseScreen() {
      return false;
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
      pGuiGraphics.blit(TEXTURE, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
      if (pMouseX >= i + 98 && pMouseX <= i + 162 && pMouseY >= j + 19 && pMouseY <= j + 49) {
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

      pGuiGraphics.drawString(super.font, super.title, i + 6, j + 6, 4210752, false);
   }

   protected void init() {
      super.init();
      this.subInit();
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      ArtilleryIndicatorScreen.ModeButton modeButton = new ArtilleryIndicatorScreen.ModeButton(i + 99, j + 19, 64, 30);
      this.addRenderableWidget((GuiEventListener)modeButton);
      ArtilleryIndicatorScreen.DoneButton doneButton = new ArtilleryIndicatorScreen.DoneButton(i + 113, j + 54, 48, 15);
      this.addRenderableWidget((GuiEventListener)doneButton);
   }

   protected final void subInit() {
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      this.setPosX(new EditBox(super.font, i + 24, j + 20, 60, 12, (Component)Component.empty()));
      this.initEditBox(this.getPosX());
      this.setPosY(new EditBox(super.font, i + 24, j + 33, 60, 12, (Component)Component.empty()));
      this.initEditBox(this.getPosY());
      this.setPosZ(new EditBox(super.font, i + 24, j + 46, 60, 12, (Component)Component.empty()));
      this.initEditBox(this.getPosZ());
      this.setRadius(new EditBox(super.font, i + 24, j + 59, 20, 12, (Component)Component.empty()));
      this.initEditBox(this.getRadius());
      this.getRadius().setMaxLength(2);
      this.getRadius().setFilter(ArtilleryIndicatorScreen::subInit$lambda$0);
   }

   protected final void initEditBox(@NotNull EditBox editBox) {
      Intrinsics.checkNotNullParameter(editBox, "editBox");
      editBox.setCanLoseFocus(true);
      editBox.setTextColor(-1);
      editBox.setTextColorUneditable(-1);
      editBox.setBordered(false);
      editBox.setMaxLength(9);
      this.addWidget((GuiEventListener)editBox);
      editBox.setEditable(true);
      editBox.setFilter(ArtilleryIndicatorScreen::initEditBox$lambda$1);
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
   public static final Minecraft access$getMinecraft$p(ArtilleryIndicatorScreen $this) {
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
         if (ArtilleryIndicatorScreen.this.init) {
            if (ArtilleryIndicatorScreen.access$getMinecraft$p(ArtilleryIndicatorScreen.this) != null) {
               Minecraft var10000 = ArtilleryIndicatorScreen.access$getMinecraft$p(ArtilleryIndicatorScreen.this);
               Intrinsics.checkNotNull(var10000);
               var10000.setScreen(null);
            }

            String var10003 = ArtilleryIndicatorScreen.this.getPosX().getValue();
            Intrinsics.checkNotNullExpressionValue(var10003, "getValue(...)");
            int var10002 = this.getEditBoxValue(var10003);
            String var10004 = ArtilleryIndicatorScreen.this.getPosY().getValue();
            Intrinsics.checkNotNullExpressionValue(var10004, "getValue(...)");
            int var3 = this.getEditBoxValue(var10004);
            String var10005 = ArtilleryIndicatorScreen.this.getPosZ().getValue();
            Intrinsics.checkNotNullExpressionValue(var10005, "getValue(...)");
            int var4 = this.getEditBoxValue(var10005);
            byte var1 = 0;
            String var10006 = ArtilleryIndicatorScreen.this.getRadius().getValue();
            Intrinsics.checkNotNullExpressionValue(var10006, "getValue(...)");
            int var2 = this.getEditBoxValue(var10006);
            MinecraftUtil.sendPacketToServer(
               new FiringParametersEditMessage(
                  var10002,
                  var3,
                  var4,
                  Math.max(var1, var2),
                  ArtilleryIndicatorScreen.this.isDepressed(),
                  ArtilleryIndicatorScreen.this.hand == InteractionHand.MAIN_HAND
               )
            );
         }
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         pGuiGraphics.blit(ArtilleryIndicatorScreen.TEXTURE, this.getX(), this.getY(), 177.0F, super.isHovered ? 16 : 0, 48, 15, 256, 256);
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
         ArtilleryIndicatorScreen.this.setDepressed(!ArtilleryIndicatorScreen.this.isDepressed());
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         boolean isDepressed = ArtilleryIndicatorScreen.this.isDepressed();
         pGuiGraphics.blit(
            ArtilleryIndicatorScreen.TEXTURE,
            this.getX(),
            isDepressed ? this.getY() + 14 : this.getY(),
            177.0F,
            isDepressed ? 62 : 33,
            61,
            isDepressed ? 14 : 28,
            256,
            256
         );
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }
   }
}
