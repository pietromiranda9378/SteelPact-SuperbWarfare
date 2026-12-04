package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.block.entity.BlueprintResearchTableBlockEntity;
import com.atsuishio.superbwarfare.init.ModRecipes;
import com.atsuishio.superbwarfare.inventory.menu.BlueprintResearchTableMenu;
import com.atsuishio.superbwarfare.network.message.send.BlueprintCraftMessage;
import com.atsuishio.superbwarfare.network.message.send.BlueprintSetIndexMessage;
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class BlueprintResearchTableScreen extends AbstractContainerScreen<BlueprintResearchTableMenu> {
   @NotNull
   public static final BlueprintResearchTableScreen.Companion Companion = new BlueprintResearchTableScreen.Companion(null);
   @NotNull
   private List<Item> currentResultList;
   private int currentPage;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/blueprint_research_table.png");
   public static final int PAGE_SIZE = 27;

   public BlueprintResearchTableScreen(@NotNull BlueprintResearchTableMenu menu, @NotNull Inventory playerInventory, @NotNull Component title) {
      Intrinsics.checkNotNullParameter(menu, "menu");
      Intrinsics.checkNotNullParameter(playerInventory, "playerInventory");
      Intrinsics.checkNotNullParameter(title, "title");
      super(menu, playerInventory, title);
      this.currentResultList = new ArrayList<>();
      super.imageWidth = 240;
      super.imageHeight = 177;
      super.titleLabelY = 2;
   }

   protected void init() {
      super.init();
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      this.addRenderableWidget((GuiEventListener)(new BlueprintResearchTableScreen.CraftButton(i + 73, j + 75)));
      this.addRenderableWidget((GuiEventListener)(new BlueprintResearchTableScreen.PageButton(i + 182, j + 160, false)));
      this.addRenderableWidget((GuiEventListener)(new BlueprintResearchTableScreen.PageButton(i + 207, j + 160, true)));
   }

   protected void renderLabels(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      pGuiGraphics.drawString(super.font, super.title, super.titleLabelX, super.titleLabelY, 4210752, false);
   }

   protected void renderBg(@NotNull GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      guiGraphics.blit(TEXTURE, i, j, 0, 0, super.imageWidth, super.imageHeight);
      this.renderProgresses(guiGraphics, mouseX, mouseY, partialTick);
      this.renderRecipeOutputs(guiGraphics, mouseX, mouseY, partialTick);
   }

   public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      this.renderBackground(guiGraphics);
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   public final void renderProgresses(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      if (((BlueprintResearchTableMenu)super.menu).getSlot(0).hasItem()) {
         guiGraphics.blit(TEXTURE, i + 29, j + 19, 0, 178, 35, 20);
      }

      double fuelRate = (double)((BlueprintResearchTableMenu)super.menu).getFuel() / BlueprintResearchTableBlockEntity.MAX_FUEL;
      guiGraphics.blit(TEXTURE, i + 68, j + 27, 11, 237, (int)(40 * fuelRate), 4);
      if (((BlueprintResearchTableMenu)super.menu).getSlot(5).hasItem()) {
         guiGraphics.blit(TEXTURE, i + 127, j + 40, 11, 234, 20, 2);
      }

      double progressRate = RangesKt.coerceIn(
         (double)((BlueprintResearchTableMenu)super.menu).getTick() / ((BlueprintResearchTableMenu)super.menu).getMaxProcessTick(), 0.0, 1.0
      );
      guiGraphics.blit(TEXTURE, i + 25, j + 42, 0, 200, (int)(128 * progressRate), 32);
      boolean activated = ((BlueprintResearchTableMenu)super.menu).isActivated();
      if (activated) {
         guiGraphics.blit(TEXTURE, i + 91, j + 77, 11, 242, 2, 2);
      } else {
         guiGraphics.blit(TEXTURE, i + 99, j + 77, 19, 242, 2, 2);
      }

      ResearchingRecipe var10000 = this.getRecipe();
      if (var10000 != null) {
         ResearchingRecipe recipe = var10000;
         int color = recipe.getColor();
         if (color != 0 && color <= 4) {
            int colorU = switch (color) {
               case 1, 3 -> 129;
               default -> 166;
            };

            int colorV = switch (color) {
               case 1, 2 -> 178;
               default -> 203;
            };
            guiGraphics.blit(TEXTURE, i + 70, j + 46, colorU, colorV, 36, 24);
         }
      }
   }

   public final void renderRecipeOutputs(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      ResearchingRecipe recipe = this.getRecipe();
      if (recipe == null) {
         this.currentPage = 0;
         this.currentResultList = new ArrayList<>();
      } else {
         ResearchingRecipe.Result result = recipe.getResult();
         if (result.isRandom()) {
            this.currentResultList = result.getResultList();
            if (!this.currentResultList.isEmpty()) {
               for (int ix = 0; ix < 27; ix++) {
                  int index = this.currentPage * 27 + ix;
                  if (index >= this.currentResultList.size()) {
                     break;
                  }

                  int itemX = i + 182 + ix % 3 * 17;
                  int itemY = j + 8 + ix / 3 % 9 * 17;
                  ItemStack stack = this.currentResultList.get(index).getDefaultInstance();
                  guiGraphics.renderFakeItem(stack, itemX, itemY);
                  if (recipe.getSelectable()) {
                     int selectedIndex = ((BlueprintResearchTableMenu)super.menu).getLastSelectedIndex();
                     if (selectedIndex == index) {
                        guiGraphics.blit(TEXTURE, itemX - 1, itemY - 1, 207, 215, 18, 18);
                     }
                  }

                  if ((itemX <= mouseX ? mouseX <= itemX + 16 : false) && (itemY <= mouseY ? mouseY <= itemY + 16 : false)) {
                     if (recipe.getSelectable()) {
                        guiGraphics.blit(TEXTURE, itemX - 1, itemY - 1, 207, 196, 18, 18);
                     }

                     guiGraphics.renderTooltip(super.font, stack, mouseX, mouseY);
                  }
               }
            }
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int pButton) {
      if (!this.currentResultList.isEmpty()) {
         ResearchingRecipe var10000 = this.getRecipe();
         if ((var10000 != null ? !var10000.getSelectable() : false) || ((BlueprintResearchTableMenu)super.menu).isActivated()) {
            return super.mouseClicked(mouseX, mouseY, pButton);
         }

         int i = (super.width - super.imageWidth) / 2;
         int j = (super.height - super.imageHeight) / 2;

         for (int ix = 0; ix < 27; ix++) {
            int index = this.currentPage * 27 + ix;
            if (index >= this.currentResultList.size()) {
               break;
            }

            int itemX = i + 182 + ix % 3 * 17;
            int itemY = j + 8 + ix / 3 % 9 * 17;
            double var12 = itemX;
            if (mouseX <= itemX + 16.0 ? var12 <= mouseX : false) {
               var12 = itemY;
               if (mouseY <= itemY + 16.0 ? var12 <= mouseY : false) {
                  MinecraftUtil.sendPacketToServer(new BlueprintSetIndexMessage(index));
               }
            }
         }
      }

      return super.mouseClicked(mouseX, mouseY, pButton);
   }

   @Nullable
   public final ResearchingRecipe getRecipe() {
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      if (var10000 == null) {
         return null;
      } else {
         ClientLevel level = var10000;
         RecipeManager manager = level.getRecipeManager();
         SimpleContainer inventory = new SimpleContainer(4);
         inventory.setItem(0, ((BlueprintResearchTableMenu)super.menu).getSlot(1).getItem());
         inventory.setItem(1, ((BlueprintResearchTableMenu)super.menu).getSlot(2).getItem());
         inventory.setItem(2, ((BlueprintResearchTableMenu)super.menu).getSlot(3).getItem());
         inventory.setItem(3, ((BlueprintResearchTableMenu)super.menu).getSlot(4).getItem());
         Optional optionalRecipe = manager.getRecipeFor((RecipeType)ModRecipes.RESEARCHING_TYPE.get(), (Container)inventory, (Level)level);
         Intrinsics.checkNotNull(optionalRecipe);
         return (ResearchingRecipe)OptionalsKt.getOrNull(optionalRecipe);
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return BlueprintResearchTableScreen.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class CraftButton extends AbstractButton {
      public CraftButton(int x, int y) {
         super(x, y, 10, 10, (Component)Component.empty());
      }

      public void onPress() {
         MinecraftUtil.sendPacketToServer(BlueprintCraftMessage.INSTANCE);
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         if (!super.isHovered) {
            pGuiGraphics.blit(BlueprintResearchTableScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 0, 234, 9, 9);
         }
      }
   }

      private final class PageButton extends AbstractButton {
      private final boolean forward;

      public PageButton(int x, int y, boolean forward) {
         super(x, y, 25, 8, (Component)Component.empty());
         this.forward = forward;
      }

      public final boolean getForward() {
         return this.forward;
      }

      public void onPress() {
         ResearchingRecipe var10000 = BlueprintResearchTableScreen.this.getRecipe();
         if (var10000 != null) {
            ResearchingRecipe recipe = var10000;
            if (recipe.getResult().isRandom()) {
               int size = recipe.getResult().getResultList().size();
               if (size >= 27) {
                  int pages = size / 27;
                  if (this.forward) {
                     BlueprintResearchTableScreen.this.currentPage = RangesKt.coerceAtMost(BlueprintResearchTableScreen.this.currentPage + 1, pages);
                  } else {
                     BlueprintResearchTableScreen.this.currentPage = RangesKt.coerceAtLeast(BlueprintResearchTableScreen.this.currentPage - 1, 0);
                  }
               }
            }
         }
      }

      protected void updateWidgetNarration(@NotNull NarrationElementOutput pNarrationElementOutput) {
         Intrinsics.checkNotNullParameter(pNarrationElementOutput, "pNarrationElementOutput");
      }

      protected void renderWidget(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
         Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
         if (super.isHovered) {
            ResearchingRecipe var10000 = BlueprintResearchTableScreen.this.getRecipe();
            if (var10000 != null) {
               ResearchingRecipe recipe = var10000;
               if (recipe.getResult().isRandom()) {
                  int size = recipe.getResult().getResultList().size();
                  int pages = size / 27;
                  if (this.forward) {
                     if (BlueprintResearchTableScreen.this.currentPage < pages) {
                        pGuiGraphics.blit(BlueprintResearchTableScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 207, 178, 25, 8);
                     }
                  } else if (BlueprintResearchTableScreen.this.currentPage > 0) {
                     pGuiGraphics.blit(BlueprintResearchTableScreen.Companion.getTEXTURE(), this.getX(), this.getY(), 207, 187, 25, 8);
                  }
               }
            }
         }
      }
   }
}
