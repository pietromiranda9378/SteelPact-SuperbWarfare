package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.inventory.menu.ReforgingTableMenu;
import com.atsuishio.superbwarfare.network.message.send.GunReforgeMessage;
import com.atsuishio.superbwarfare.network.message.send.SetPerkLevelMessage;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class ReforgingTableScreen extends AbstractContainerScreen<ReforgingTableMenu> {
   @NotNull
   public static final ReforgingTableScreen.Companion Companion = new ReforgingTableScreen.Companion(null);
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/reforging_table.png");

   public ReforgingTableScreen(@NotNull ReforgingTableMenu pMenu, @NotNull Inventory pPlayerInventory, @NotNull Component pTitle) {
      Intrinsics.checkNotNullParameter(pMenu, "pMenu");
      Intrinsics.checkNotNullParameter(pPlayerInventory, "pPlayerInventory");
      Intrinsics.checkNotNullParameter(pTitle, "pTitle");
      super(pMenu, pPlayerInventory, pTitle);
      super.imageWidth = 176;
      super.imageHeight = 177;
   }

   protected void renderBg(@NotNull GuiGraphics guiGraphics, float partialTicks, int gx, int gy) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      guiGraphics.blit(TEXTURE, super.leftPos, super.topPos, 0.0F, 0.0F, super.imageWidth, super.imageHeight, 200, 200);
      RenderSystem.disableBlend();
   }

   public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      this.renderBackground(pGuiGraphics);
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
      AbstractContainerMenu var10000 = super.menu;
      Intrinsics.checkNotNull(super.menu);
      int ammoPerkLevel = ((ReforgingTableMenu)var10000).ammoPerkLevel.get();
      var10000 = super.menu;
      Intrinsics.checkNotNull(super.menu);
      int funcPerkLevel = ((ReforgingTableMenu)var10000).funcPerkLevel.get();
      var10000 = super.menu;
      Intrinsics.checkNotNull(super.menu);
      int damagePerkLevel = ((ReforgingTableMenu)var10000).damagePerkLevel.get();
      if (ammoPerkLevel > 0) {
         this.renderNumber(pGuiGraphics, super.leftPos + 136, super.topPos + 31, 1, 178, ammoPerkLevel);
      }

      if (funcPerkLevel > 0) {
         this.renderNumber(pGuiGraphics, super.leftPos + 146, super.topPos + 31, 1, 184, funcPerkLevel);
      }

      if (damagePerkLevel > 0) {
         this.renderNumber(pGuiGraphics, super.leftPos + 156, super.topPos + 31, 1, 190, damagePerkLevel);
      }

      var10000 = super.menu;
      Intrinsics.checkNotNull(super.menu);
      int upgradePoint = ((ReforgingTableMenu)var10000).availableLevel();
      this.renderNumber(pGuiGraphics, super.leftPos + 43, super.topPos + 20, 51, 178, upgradePoint);
      this.renderTooltip(pGuiGraphics, pMouseX, pMouseY);
   }

   private final void renderNumber(GuiGraphics guiGraphics, int x, int y, int u, int v, int number) {
      int g = number / 10;
      int s = number % 10;
      guiGraphics.blit(TEXTURE, x, y, u + 5 * g, v, 5, 5, 200, 200);
      guiGraphics.blit(TEXTURE, x + 4, y, u + 5 * s, v, 5, 5, 200, 200);
   }

   protected void init() {
      super.init();
      super.titleLabelX = 8;
      super.titleLabelY = 2;
      super.inventoryLabelX = 8;
      super.inventoryLabelY = 85;
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      ReforgingTableScreen.ReforgeButton button = new ReforgingTableScreen.ReforgeButton(i + 124, j + 70);
      ReforgingTableScreen.UpgradeButton ammoUpgrade = new ReforgingTableScreen.UpgradeButton(i + 98, j + 21, Perk.Type.AMMO);
      ReforgingTableScreen.DowngradeButton ammoDowngrade = new ReforgingTableScreen.DowngradeButton(i + 69, j + 21, Perk.Type.AMMO);
      ReforgingTableScreen.UpgradeButton funcUpgrade = new ReforgingTableScreen.UpgradeButton(i + 98, j + 41, Perk.Type.FUNCTIONAL);
      ReforgingTableScreen.DowngradeButton funcDowngrade = new ReforgingTableScreen.DowngradeButton(i + 69, j + 41, Perk.Type.FUNCTIONAL);
      ReforgingTableScreen.UpgradeButton damageUpgrade = new ReforgingTableScreen.UpgradeButton(i + 98, j + 61, Perk.Type.DAMAGE);
      ReforgingTableScreen.DowngradeButton damageDowngrade = new ReforgingTableScreen.DowngradeButton(i + 69, j + 61, Perk.Type.DAMAGE);
      this.addRenderableWidget((GuiEventListener)button);
      this.addRenderableWidget((GuiEventListener)ammoUpgrade);
      this.addRenderableWidget((GuiEventListener)ammoDowngrade);
      this.addRenderableWidget((GuiEventListener)funcUpgrade);
      this.addRenderableWidget((GuiEventListener)funcDowngrade);
      this.addRenderableWidget((GuiEventListener)damageUpgrade);
      this.addRenderableWidget((GuiEventListener)damageDowngrade);
   }

   // $VF: synthetic method
   public static final AbstractContainerMenu access$getMenu$p(ReforgingTableScreen $this) {
      return $this.menu;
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
      public final class DowngradeButton extends AbstractButton {
      @NotNull
      private Perk.Type type;

      public DowngradeButton(int pX, int pY, @NotNull Perk.Type type) {
         Intrinsics.checkNotNullParameter(type, "type");
         super(pX, pY, 12, 12, (Component)Component.empty());
         this.type = type;
      }

      @NotNull
      public final Perk.Type getType() {
         return this.type;
      }

      public final void setType(@NotNull Perk.Type var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.type = <set-?>;
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         pGuiGraphics.blit(ReforgingTableScreen.TEXTURE, this.getX(), this.getY(), 177.0F, this.isHovered() ? 10 : 0, 9, 9, 200, 200);
      }

      public void onPress() {
         AbstractContainerMenu var10000 = ReforgingTableScreen.access$getMenu$p(ReforgingTableScreen.this);
         Intrinsics.checkNotNull(var10000);
         if (!Intrinsics.areEqual(((ReforgingTableMenu)var10000).getPerkItemBySlot(this.type), ItemStack.EMPTY)) {
            switch (this.type) {
               case AMMO:
                  var10000 = ReforgingTableScreen.access$getMenu$p(ReforgingTableScreen.this);
                  Intrinsics.checkNotNull(var10000);
                  if (((ReforgingTableMenu)var10000).ammoPerkLevel.get() <= 1) {
                     return;
                  }
                  break;
               case FUNCTIONAL:
                  var10000 = ReforgingTableScreen.access$getMenu$p(ReforgingTableScreen.this);
                  Intrinsics.checkNotNull(var10000);
                  if (((ReforgingTableMenu)var10000).funcPerkLevel.get() <= 1) {
                     return;
                  }
                  break;
               case DAMAGE:
                  var10000 = ReforgingTableScreen.access$getMenu$p(ReforgingTableScreen.this);
                  Intrinsics.checkNotNull(var10000);
                  if (((ReforgingTableMenu)var10000).damagePerkLevel.get() <= 1) {
                     return;
                  }
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }

            MinecraftUtil.sendPacketToServer(new SetPerkLevelMessage(this.type.ordinal(), false));
         }
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }

      // $VF: synthetic class
            public class WhenMappings {
         // $VF: synthetic field
         public static final int[] $EnumSwitchMapping$0;

         static {
            int[] var0 = new int[Perk.Type.values().length];

            try {
               var0[Perk.Type.AMMO.ordinal()] = 1;
            } catch (NoSuchFieldError var4) {
            }

            try {
               var0[Perk.Type.FUNCTIONAL.ordinal()] = 2;
            } catch (NoSuchFieldError var3) {
            }

            try {
               var0[Perk.Type.DAMAGE.ordinal()] = 3;
            } catch (NoSuchFieldError var2) {
            }

            $EnumSwitchMapping$0 = var0;
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
      public static final class ReforgeButton extends AbstractButton {
      public ReforgeButton(int pX, int pY) {
         super(pX, pY, 40, 16, (Component)Component.empty());
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         pGuiGraphics.blit(ReforgingTableScreen.TEXTURE, this.getX(), this.getY(), this.isHovered() ? 81 : 51, 184.0F, 29, 15, 200, 200);
      }

      public void onPress() {
         MinecraftUtil.sendPacketToServer(GunReforgeMessage.INSTANCE);
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }
   }

   @OnlyIn(Dist.CLIENT)
      public final class UpgradeButton extends AbstractButton {
      @NotNull
      private Perk.Type type;

      public UpgradeButton(int pX, int pY, @NotNull Perk.Type type) {
         Intrinsics.checkNotNullParameter(type, "type");
         super(pX, pY, 9, 9, (Component)Component.empty());
         this.type = type;
      }

      @NotNull
      public final Perk.Type getType() {
         return this.type;
      }

      public final void setType(@NotNull Perk.Type var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.type = <set-?>;
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         pGuiGraphics.blit(ReforgingTableScreen.TEXTURE, this.getX(), this.getY(), 187.0F, this.isHovered() ? 10 : 0, 9, 9, 200, 200);
      }

      public void onPress() {
         AbstractContainerMenu var10000 = ReforgingTableScreen.access$getMenu$p(ReforgingTableScreen.this);
         Intrinsics.checkNotNull(var10000);
         if (!Intrinsics.areEqual(((ReforgingTableMenu)var10000).getPerkItemBySlot(this.type), ItemStack.EMPTY)) {
            switch (this.type) {
               case AMMO:
                  var10000 = ReforgingTableScreen.access$getMenu$p(ReforgingTableScreen.this);
                  Intrinsics.checkNotNull(var10000);
                  if (((ReforgingTableMenu)var10000).ammoPerkLevel.get() >= 20) {
                     return;
                  }
                  break;
               case FUNCTIONAL:
                  var10000 = ReforgingTableScreen.access$getMenu$p(ReforgingTableScreen.this);
                  Intrinsics.checkNotNull(var10000);
                  if (((ReforgingTableMenu)var10000).funcPerkLevel.get() >= 20) {
                     return;
                  }
                  break;
               case DAMAGE:
                  var10000 = ReforgingTableScreen.access$getMenu$p(ReforgingTableScreen.this);
                  Intrinsics.checkNotNull(var10000);
                  if (((ReforgingTableMenu)var10000).damagePerkLevel.get() >= 20) {
                     return;
                  }
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }

            MinecraftUtil.sendPacketToServer(new SetPerkLevelMessage(this.type.ordinal(), true));
         }
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }

      // $VF: synthetic class
            public class WhenMappings {
         // $VF: synthetic field
         public static final int[] $EnumSwitchMapping$0;

         static {
            int[] var0 = new int[Perk.Type.values().length];

            try {
               var0[Perk.Type.AMMO.ordinal()] = 1;
            } catch (NoSuchFieldError var4) {
            }

            try {
               var0[Perk.Type.FUNCTIONAL.ordinal()] = 2;
            } catch (NoSuchFieldError var3) {
            }

            try {
               var0[Perk.Type.DAMAGE.ordinal()] = 3;
            } catch (NoSuchFieldError var2) {
            }

            $EnumSwitchMapping$0 = var0;
         }
      }
   }
}
