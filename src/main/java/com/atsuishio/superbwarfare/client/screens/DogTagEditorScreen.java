package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.item.curio.DogTagItem;
import com.atsuishio.superbwarfare.network.message.send.DogTagFinishEditMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundRenameItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public class DogTagEditorScreen extends Screen {
   @NotNull
   public static final DogTagEditorScreen.Companion Companion = new DogTagEditorScreen.Companion(null);
   @NotNull
   private ItemStack stack;
   @NotNull
   private final InteractionHand hand;
   public EditBox name;
   private short currentColor;
   @NotNull
   private short[][] icon;
   private boolean init;
   private int imageWidth;
   private int imageHeight;
   @Nullable
   private String itemName;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/dog_tag_editor.png");

   public DogTagEditorScreen(@NotNull ItemStack stack, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(hand, "hand");
      super(GameNarrator.NO_TITLE);
      this.stack = stack;
      this.hand = hand;
      int var3 = 0;

      short[][] var4;
      for (var4 = new short[16][]; var3 < 16; var3++) {
         var4[var3] = new short[16];
      }

      this.icon = var4;
      this.imageWidth = 207;
      this.imageHeight = 185;
   }

   @NotNull
   public final ItemStack getStack() {
      return this.stack;
   }

   public final void setStack(@NotNull ItemStack var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.stack = <set-?>;
   }

   @NotNull
   public final EditBox getName() {
      if (this.name != null) {
         return this.name;
      } else {
         Intrinsics.throwUninitializedPropertyAccessException("name");
         return null;
      }
   }

   public final void setName(@NotNull EditBox var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.name = <set-?>;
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

   protected final void renderBg(@NotNull GuiGraphics pGuiGraphics) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      pGuiGraphics.blit(TEXTURE, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
      pGuiGraphics.renderItem(this.stack, i + 18, j + 36);
      PoseStack pose = pGuiGraphics.pose();
      pose.pushPose();
      int x = 0;

      for (int var6 = ((Object[])this.icon).length; x < var6; x++) {
         int y = 0;

         for (int var8 = ((Object[])this.icon).length; y < var8; y++) {
            short num = this.icon[x][y];
            if (num != -1) {
               pGuiGraphics.fill(i + 66 + x * 9, j + 44 + y * 9, i + 58 + x * 9, j + 36 + y * 9, Companion.getColorByNum(num));
            }
         }
      }

      pose.popPose();
   }

   public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      this.renderBackground(pGuiGraphics);
      this.renderBg(pGuiGraphics);
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      this.getName().render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
   }

   public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
      this.drawColor(pMouseX, pMouseY, pButton);
      return super.mouseClicked(pMouseX, pMouseY, pButton);
   }

   public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY) {
      this.drawColor(pMouseX, pMouseY, pButton);
      return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
   }

   private final void drawColor(double pMouseX, double pMouseY, int pButton) {
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      if (pMouseX >= i + 57 && pMouseX <= i + 201 && pMouseY >= j + 36 && pMouseY <= j + 179) {
         double posX = pMouseX - i - 57;
         double posY = pMouseY - j - 36;
         if (Math.ceil(posX) % 9 == 0.0 || Math.ceil(posY) % 9 == 0.0) {
            return;
         }

         int x = (int)Math.floor(posX / 9);
         int y = (int)Math.floor(posY / 9);
         this.icon[RangesKt.coerceIn(x, 0, 15)][RangesKt.coerceIn(y, 0, 15)] = pButton == 0 ? this.currentColor : -1;
      }
   }

   public void tick() {
      super.tick();
      this.getName().tick();
      if (!this.init) {
         if (!this.stack.isEmpty()) {
            this.getName().setValue(this.stack.getHoverName().getString());
            this.icon = DogTagItem.Companion.getColors(this.stack);
         }

         this.init = true;
      }
   }

   protected void init() {
      super.init();
      this.subInit();
      this.clearColors();
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;

      for (int k = 0; k < 16; k++) {
         DogTagEditorScreen.ColorButton button = new DogTagEditorScreen.ColorButton((short)k, i + 6 + k % 2 * 22, j + 62 + k / 2 * 10, 18, 8);
         this.addRenderableWidget((GuiEventListener)button);
      }

      DogTagEditorScreen.ColorButton eraserButton = new DogTagEditorScreen.ColorButton((short)-1, i + 17, j + 143, 18, 8);
      this.addRenderableWidget((GuiEventListener)eraserButton);
      DogTagEditorScreen.FinishButton finishButton = new DogTagEditorScreen.FinishButton(i + 6, j + 167, 40, 13);
      this.addRenderableWidget((GuiEventListener)finishButton);
   }

   protected final void subInit() {
      int i = (super.width - this.imageWidth) / 2;
      int j = (super.height - this.imageHeight) / 2;
      this.setName(new EditBox(super.font, i + 9, j + 11, 180, 12, (Component)Component.empty()));
      this.getName().setCanLoseFocus(false);
      this.getName().setTextColor(-1);
      this.getName().setTextColorUneditable(-1);
      this.getName().setBordered(false);
      this.getName().setMaxLength(30);
      this.getName().setResponder(DogTagEditorScreen::subInit$lambda$0);
      this.addWidget((GuiEventListener)this.getName());
      this.getName().setEditable(true);
   }

   private final void onNameChanged(String name) {
      String s = name;
      if (!this.stack.hasCustomHoverName() && Intrinsics.areEqual(name, this.stack.getHoverName().getString())) {
         s = "";
      }

      if (this.setItemName(s)) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 == null) {
            return;
         }

         LocalPlayer player = var10000;
         MinecraftUtil.sendPacketTo((Player)player, new ServerboundRenameItemPacket(s));
      }
   }

   public final void clearColors() {
      short[][] var1 = this.icon;
      int var2 = 0;

      for (int var3 = ((Object[])var1).length; var2 < var3; var2++) {
         short[] el = var1[var2];
         Arrays.fill(el, (short)-1);
      }
   }

   public final boolean setItemName(@NotNull String pItemName) {
      Intrinsics.checkNotNullParameter(pItemName, "pItemName");
      String s = Companion.validateName(pItemName);
      if (s != null && !Intrinsics.areEqual(s, this.itemName)) {
         this.itemName = s;
         if (!this.stack.isEmpty()) {
            if (Util.isBlank(s)) {
               this.stack.resetHoverName();
            } else {
               this.stack.setHoverName((Component)Component.literal(s));
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static final void subInit$lambda$0(DogTagEditorScreen this$0, String it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(it);
      this$0.onNameChanged(it);
   }

   // $VF: synthetic method
   public static final Minecraft access$getMinecraft$p(DogTagEditorScreen $this) {
      return $this.minecraft;
   }

   @OnlyIn(Dist.CLIENT)
      public final class ColorButton extends AbstractButton {
      private short color;

      public ColorButton(short color, int pX, int pY, int pWidth, int pHeight) {
         super(pX, pY, pWidth, pHeight, (Component)Component.empty());
         this.color = color;
      }

      public final short getColor() {
         return this.color;
      }

      public final void setColor(short var1) {
         this.color = <set-?>;
      }

      public void onPress() {
         DogTagEditorScreen.this.currentColor = this.color;
         if (this.color == -1 && Screen.hasShiftDown()) {
            DogTagEditorScreen.this.clearColors();
         }
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         if (super.isHovered || DogTagEditorScreen.this.currentColor == this.color) {
            if (this.color == -1) {
               pGuiGraphics.blit(DogTagEditorScreen.TEXTURE, this.getX(), this.getY(), 19.0F, 186.0F, 18, 8, 256, 256);
            } else {
               pGuiGraphics.blit(DogTagEditorScreen.TEXTURE, this.getX(), this.getY(), 0.0F, 186.0F, 18, 8, 256, 256);
            }
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      private final String validateName(String pItemName) {
         String s = SharedConstants.filterText(pItemName);
         return s.length() <= 30 ? s : null;
      }

      public final int getColorByNum(short num) {
         return switch (num) {
            case 0 -> -16777216;
            case 1 -> -1;
            case 2 -> -8355712;
            case 3 -> -2874332;
            case 4 -> -22016;
            case 5 -> -256;
            case 6 -> -12787652;
            case 7 -> -10040065;
            case 8 -> -12955649;
            case 9 -> -4827905;
            case 10 -> -8562623;
            case 11 -> -26713;
            case 12 -> -9005986;
            case 13 -> -15360;
            case 14 -> -11779493;
            case 15 -> -465712;
            default -> -1;
         };
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   @OnlyIn(Dist.CLIENT)
      public class FinishButton extends AbstractButton {
      public FinishButton(int pX, int pY, int pWidth, int pHeight) {
         super(pX, pY, pWidth, pHeight, (Component)Component.empty());
      }

      public void onPress() {
         if (DogTagEditorScreen.this.init) {
            if (DogTagEditorScreen.access$getMinecraft$p(DogTagEditorScreen.this) != null) {
               Minecraft var10000 = DogTagEditorScreen.access$getMinecraft$p(DogTagEditorScreen.this);
               Intrinsics.checkNotNull(var10000);
               var10000.setScreen(null);
            }

            short[][] var10001 = DogTagEditorScreen.this.icon;
            String var10002 = DogTagEditorScreen.this.getName().getValue();
            Intrinsics.checkNotNullExpressionValue(var10002, "getValue(...)");
            this.updateLocal(var10001, var10002);
            short[][] var1 = DogTagEditorScreen.this.icon;
            String var10003 = DogTagEditorScreen.this.getName().getValue();
            Intrinsics.checkNotNullExpressionValue(var10003, "getValue(...)");
            MinecraftUtil.sendPacketToServer(new DogTagFinishEditMessage(var1, var10003, DogTagEditorScreen.this.hand == InteractionHand.MAIN_HAND));
         }
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         if (super.isHovered) {
            pGuiGraphics.blit(DogTagEditorScreen.TEXTURE, this.getX(), this.getY(), 0.0F, 195.0F, 40, 13, 256, 256);
         }
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }

      protected final void updateLocal(@NotNull short[][] colors, @NotNull String name) {
         Intrinsics.checkNotNullParameter(colors, "colors");
         Intrinsics.checkNotNullParameter(name, "name");
         CompoundTag colorsTag = new CompoundTag();
         int i = 0;

         for (int var5 = ((Object[])colors).length; i < var5; i++) {
            int[] color = new int[colors[i].length];
            int j = 0;

            for (int var8 = colors[i].length; j < var8; j++) {
               color[j] = colors[i][j];
            }

            colorsTag.putIntArray("Color" + i, color);
         }

         DogTagEditorScreen.this.getStack().getOrCreateTag().put("Colors", (Tag)colorsTag);
         if (name.length() != 0) {
            DogTagEditorScreen.this.getStack().setHoverName((Component)Component.literal(name));
         }
      }
   }
}
