package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.block.ContainerBlock;
import com.atsuishio.superbwarfare.client.RenderHelper;
import com.atsuishio.superbwarfare.client.animation.AnimationCurves;
import com.atsuishio.superbwarfare.client.animation.AnimationTimer;
import com.atsuishio.superbwarfare.client.animation.ValueAnimator;
import com.atsuishio.superbwarfare.client.screens.component.AssembleButton;
import com.atsuishio.superbwarfare.client.screens.component.CategoryButton;
import com.atsuishio.superbwarfare.client.screens.component.PageButton;
import com.atsuishio.superbwarfare.client.screens.component.RecipeButton;
import com.atsuishio.superbwarfare.compat.jei.JeiCompatHolder;
import com.atsuishio.superbwarfare.compat.jei.SbwJEIPlugin;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModRecipes;
import com.atsuishio.superbwarfare.inventory.menu.VehicleAssemblingMenu;
import com.atsuishio.superbwarfare.network.message.send.AssembleVehicleMessage;
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingIngredient;
import com.atsuishio.superbwarfare.recipe.vehicle.VehicleAssemblingRecipe;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public class VehicleAssemblingScreen extends AbstractContainerScreen<VehicleAssemblingMenu> {
   @NotNull
   public static final VehicleAssemblingScreen.Companion Companion = new VehicleAssemblingScreen.Companion(null);
   @NotNull
   private final Map<VehicleAssemblingRecipe.Category, List<ResourceLocation>> recipes;
   @NotNull
   private VehicleAssemblingRecipe.Category currentCategory;
   @Nullable
   private List<ResourceLocation> currentRecipes;
   @Nullable
   private VehicleAssemblingRecipe currentRecipe;
   @Nullable
   private Int2IntArrayMap materialCount;
   private int pageIndex;
   @NotNull
   private String entityNameCache;
   @Nullable
   private Entity entityCache;
   @NotNull
   private final ValueAnimator<Float> scaleAnimator;
   @NotNull
   private final ValueAnimator<Vec2> modelPosAnimator;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/vehicle_assembling_table.png");
   public static final int IMAGE_SIZE = 356;
   public static final int PAGE_SIZE = 9;
   public static final float DEFAULT_MODEL_SCALE = 50.0F;
   public static final float MIN_MODEL_SCALE = 10.0F;
   public static final float MAX_MODEL_SCALE = 200.0F;
   public static final int DEFAULT_MODEL_X = 234;
   public static final int DEFAULT_MODEL_Y = 80;

   public VehicleAssemblingScreen(@NotNull VehicleAssemblingMenu menu, @NotNull Inventory inventory, @NotNull Component title) {
      ResourceLocation var6;
      label12: {
         Intrinsics.checkNotNullParameter(menu, "menu");
         Intrinsics.checkNotNullParameter(inventory, "inventory");
         Intrinsics.checkNotNullParameter(title, "title");
         super(menu, inventory, title);
         this.recipes = new LinkedHashMap<>();
         this.currentCategory = VehicleAssemblingRecipe.Category.LAND;
         this.currentRecipes = new ArrayList<>();
         this.entityNameCache = "";
         AnimationTimer var4 = new ValueAnimator<>(300L, 50.0F).animation(AnimationCurves.EASE_OUT_EXPO);
         Intrinsics.checkNotNull(var4, "null cannot be cast to non-null type com.atsuishio.superbwarfare.client.animation.ValueAnimator<kotlin.Float>");
         this.scaleAnimator = (ValueAnimator<Float>)var4;
         var4 = new ValueAnimator<>(300L, new Vec2(234.0F, 80.0F)).animation(AnimationCurves.EASE_OUT_EXPO);
         Intrinsics.checkNotNull(
            var4, "null cannot be cast to non-null type com.atsuishio.superbwarfare.client.animation.ValueAnimator<net.minecraft.world.phys.Vec2>"
         );
         this.modelPosAnimator = (ValueAnimator<Vec2>)var4;
         super.imageWidth = 356;
         super.imageHeight = 181;
         this.initRecipes();
         this.pageIndex = 0;
         if (this.currentRecipes != null) {
            List var10002 = this.currentRecipes;
            Intrinsics.checkNotNull(this.currentRecipes);
            if (!var10002.isEmpty()) {
               List var7 = this.currentRecipes;
               Intrinsics.checkNotNull(this.currentRecipes);
               var6 = (ResourceLocation)var7.get(0);
               break label12;
            }
         }

         var6 = null;
      }

      this.currentRecipe = this.getRecipeById(var6);
      this.calculateMaterialCount(this.currentRecipe);
   }

   @Nullable
   public final VehicleAssemblingRecipe getCurrentRecipe() {
      return this.currentRecipe;
   }

   protected void init() {
      super.init();
      this.initRecipes();
      this.clearWidgets();
      int posX = (super.width - super.imageWidth) / 2;
      int posY = (super.height - super.imageHeight) / 2;
      this.addCategoryButtons(posX, posY);
      this.addRecipeButtons(posX, posY);
      this.addPageButtons(posX, posY);
      this.addAssembleButton(posX, posY);
      this.addScaleButtons(posX, posY);
   }

   public final void initRecipes() {
      this.recipes.clear();
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      if (var10000 != null) {
         ClientLevel level = var10000;
         RecipeManager recipeManager = level.getRecipeManager();

         for (VehicleAssemblingRecipe recipe : recipeManager.getAllRecipesFor((RecipeType)ModRecipes.VEHICLE_ASSEMBLING_TYPE.get())) {
            this.recipes.computeIfAbsent(recipe.category, _a0 -> VehicleAssemblingScreen.initRecipes$lambda$0((VehicleAssemblingRecipe.Category)_a0)).add(recipe.getId());
         }

         this.currentRecipes = this.recipes.get(this.currentCategory);
      }
   }

   public final void addCategoryButtons(int posX, int posY) {
      Iterator var3 = ((Iterable)VehicleAssemblingRecipe.Category.getEntries()).iterator();
      int var4 = 0;

      while (var3.hasNext()) {
         int i = var4++;
         VehicleAssemblingRecipe.Category category = (VehicleAssemblingRecipe.Category)var3.next();
         CategoryButton button = new CategoryButton(posX, posY + 21 + i * 23, category, _a0 -> VehicleAssemblingScreen.addCategoryButtons$lambda$2(this, category, _a0));
         if (this.currentCategory == category) {
            button.setSelected(true);
         }

         this.addRenderableWidget(button);
      }
   }

   public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      this.renderBackground(guiGraphics);
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
      if (this.currentRecipe != null) {
         VehicleAssemblingRecipe var10001 = this.currentRecipe;
         Intrinsics.checkNotNull(this.currentRecipe);
         this.renderModel(var10001, guiGraphics);
         var10001 = this.currentRecipe;
         Intrinsics.checkNotNull(this.currentRecipe);
         this.renderRecipeInfo(var10001, guiGraphics, mouseX, mouseY);
         Font var22 = super.font;
         Object[] $this$forEach$iv = new Object[1];
         VehicleAssemblingRecipe var10005 = this.currentRecipe;
         Intrinsics.checkNotNull(this.currentRecipe);
         $this$forEach$iv[0] = var10005.result.getResult().getCount();
         guiGraphics.drawString(
            var22,
            (Component)Component.translatable("container.superbwarfare.vehicle_assembling_table.count", $this$forEach$iv),
            super.leftPos + 214,
            super.topPos + 164,
            5592405,
            false
         );
      }

      if (this.currentRecipes != null) {
         List var10000 = this.currentRecipes;
         Intrinsics.checkNotNull(this.currentRecipes);
         if (!var10000.isEmpty()) {
            this.renderIngredients(guiGraphics, mouseX, mouseY);
         }
      }

      List var20 = super.renderables;
      Intrinsics.checkNotNullExpressionValue(super.renderables, "renderables");
      Iterable var14 = var20;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : var14) {
         Renderable it = (Renderable)element$iv$iv;
         int $i$a$_filter_VehicleAssemblingScreen$render$1 = 0;
         if (it instanceof RecipeButton || it instanceof CategoryButton) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      var14 = (Iterable & List)destination$iv$iv;
      $i$f$filter = 0;

      for (Object element$iv : var14) {
         Renderable it = (Renderable)element$iv;
         int $i$a$_forEach_VehicleAssemblingScreen$render$2 = 0;
         if (it instanceof RecipeButton) {
            ((RecipeButton)it).renderTooltips(guiGraphics, mouseX, mouseY);
         }

         if (it instanceof CategoryButton) {
            ((CategoryButton)it).renderTooltips(guiGraphics, mouseX, mouseY);
         }
      }
   }

   public void renderBg(@NotNull GuiGraphics pGuiGraphics, float pPartialTick, int pMouseX, int pMouseY) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      int i = (super.width - super.imageWidth) / 2;
      int j = (super.height - super.imageHeight) / 2;
      pGuiGraphics.blit(TEXTURE, i, j, 0.0F, 0.0F, super.imageWidth, super.imageHeight, 356, 356);
   }

   protected void renderLabels(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
   }

   private final VehicleAssemblingRecipe getRecipeById(ResourceLocation recipeId) {
      if (recipeId == null) {
         return null;
      } else {
         ClientLevel var10000 = MinecraftUtil.getClientLevel();
         if (var10000 == null) {
            return null;
         } else {
            ClientLevel level = var10000;
            RecipeManager recipeManager = level.getRecipeManager();
            Recipe recipe = (Recipe)recipeManager.byKey(recipeId).orElse(null);
            return recipe instanceof VehicleAssemblingRecipe ? (VehicleAssemblingRecipe)recipe : null;
         }
      }
   }

   public final void calculateMaterialCount(@Nullable VehicleAssemblingRecipe recipe) {
      if (recipe != null) {
         LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
         if (var10000 != null) {
            LocalPlayer player = var10000;
            List ingredients = recipe.inputs;
            int size = ingredients.size();
            this.materialCount = new Int2IntArrayMap(size);

            for (int i = 0; i < size; i++) {
               VehicleAssemblingIngredient ingredient = (VehicleAssemblingIngredient)ingredients.get(i);
               int count = 0;
               Iterator var10 = player.getInventory().items.iterator();
               Intrinsics.checkNotNullExpressionValue(var10, "iterator(...)");
               Iterator var8 = var10;

               while (var8.hasNext()) {
                  ItemStack stack = (ItemStack)var8.next();
                  if (!stack.isEmpty() && ingredient.getIngredient().test(stack)) {
                     count += stack.getCount();
                  }
               }

               Int2IntArrayMap var11 = this.materialCount;
               Intrinsics.checkNotNull(this.materialCount);
               var11.put(i, count);
            }
         }
      }
   }

   public final void addRecipeButtons(int posX, int posY) {
      if (this.currentRecipes != null) {
         List var10000 = this.currentRecipes;
         Intrinsics.checkNotNull(this.currentRecipes);
         if (!var10000.isEmpty()) {
            for (int i = 0; i < 9; i++) {
               int index = i + this.pageIndex * 9;
               List var10001 = this.currentRecipes;
               Intrinsics.checkNotNull(this.currentRecipes);
               if (index >= var10001.size()) {
                  break;
               }

               var10000 = this.currentRecipes;
               Intrinsics.checkNotNull(this.currentRecipes);
               ResourceLocation id = (ResourceLocation)var10000.get(index);
               VehicleAssemblingRecipe var9 = this.getRecipeById(id);
               if (var9 == null) {
                  break;
               }

               VehicleAssemblingRecipe recipe = var9;
               RecipeButton button = (RecipeButton)this.addRenderableWidget((
                     new RecipeButton(posX + 26, posY + 21 + i * 17, recipe.result.getResult(), _a0 -> VehicleAssemblingScreen.addRecipeButtons$lambda$5(this, recipe, _a0))
                  )
               );
               if (this.currentRecipe != null) {
                  ResourceLocation var10 = recipe.getId();
                  VehicleAssemblingRecipe var11 = this.currentRecipe;
                  Intrinsics.checkNotNull(this.currentRecipe);
                  if (Intrinsics.areEqual(var10, var11.getId())) {
                     button.setSelected(true);
                  }
               }
            }
         }
      }
   }

   private final void renderIngredients(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      if (this.currentRecipe != null) {
         VehicleAssemblingRecipe var10000 = this.currentRecipe;
         Intrinsics.checkNotNull(this.currentRecipe);
         List inputs = var10000.inputs;
         int x = (super.width - super.imageWidth) / 2;
         int y = (super.height - super.imageHeight) / 2;

         for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) {
               int index = i * 4 + j;
               if (index >= inputs.size()) {
                  return;
               }

               int posX = x + 215 + j * 34;
               int posY = y + 118 + i * 14;
               VehicleAssemblingIngredient input = (VehicleAssemblingIngredient)inputs.get(index);
               Ingredient ingredient = input.getIngredient();
               ItemStack[] items = ingredient.getItems();
               if (items.length != 0) {
                  int itemIndex = (int)(System.currentTimeMillis() / 1000L) % items.length;
                  ItemStack var23 = items[itemIndex];
                  Intrinsics.checkNotNull(items[itemIndex]);
                  ItemStack itemStack = var23;
                  PoseStack pose = guiGraphics.pose();
                  pose.pushPose();
                  pose.scale(0.8F, 0.8F, 1.0F);
                  guiGraphics.renderFakeItem(itemStack, (int)(posX * 1.25F), (int)(posY * 1.25F));
                  pose.popPose();
                  if (mouseX >= posX && mouseY >= posY && mouseX < posX + 12.8F && mouseY < posY + 12.8F) {
                     guiGraphics.renderTooltip(super.font, itemStack, mouseX, mouseY);
                  }

                  label68: {
                     pose.pushPose();
                     pose.scale(0.5F, 0.5F, 1.0F);
                     pose.translate(0.0F, 0.0F, 200.0F);
                     int count = input.count;
                     if (Minecraft.getInstance().player != null) {
                        LocalPlayer var24 = Minecraft.getInstance().player;
                        Intrinsics.checkNotNull(var24);
                        if (var24.isCreative()) {
                           MutableComponent var27 = Component.literal(count + "/∞");
                           Intrinsics.checkNotNullExpressionValue(var27, "literal(...)");
                           Component text = (Component)var27;
                           guiGraphics.drawString(super.font, text, (posX + 14) * 2, (posY + 8) * 2, 2896193, false);
                           break label68;
                        }
                     }

                     int hasCount = 0;
                     if (this.materialCount != null) {
                        Int2IntArrayMap var10001 = this.materialCount;
                        Intrinsics.checkNotNull(this.materialCount);
                        if (index < var10001.size()) {
                           Int2IntArrayMap var25 = this.materialCount;
                           Intrinsics.checkNotNull(this.materialCount);
                           hasCount = var25.get(index);
                        }
                     }

                     int color = hasCount >= count ? 2896193 : 16010593;
                     MutableComponent var26 = Component.literal(count + "/" + hasCount);
                     Intrinsics.checkNotNullExpressionValue(var26, "literal(...)");
                     Component text = (Component)var26;
                     guiGraphics.drawString(super.font, text, (posX + 14) * 2, (posY + 8) * 2, color, false);
                  }

                  pose.popPose();
               }
            }
         }
      }
   }

   public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY) {
      if (pMouseX >= super.leftPos + 114 && pMouseX <= super.leftPos + 354 && pMouseY >= super.topPos && pMouseY <= super.topPos + 99) {
         Vec2 newVec = this.modelPosAnimator.newValue();
         double posX = Mth.clamp(newVec.x + pDragX, 34.0, 434.0);
         double posY = Mth.clamp(newVec.y + pDragY, -70.0, 230.0);
         this.modelPosAnimator.update(new Vec2((float)posX, (float)posY));
         return true;
      } else {
         return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
      }
   }

   public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta) {
      if (pMouseX >= super.leftPos + 26 && pMouseX <= super.leftPos + 106 && pMouseY >= super.topPos + 21 && pMouseY <= super.topPos + 175) {
         if (pDelta > 0.0) {
            this.pageIndex = Math.max(0, this.pageIndex - 1);
         } else if (this.currentRecipes != null) {
            List var10 = this.currentRecipes;
            Intrinsics.checkNotNull(this.currentRecipes);
            if (!var10.isEmpty()) {
               List var14 = this.currentRecipes;
               Intrinsics.checkNotNull(this.currentRecipes);
               this.pageIndex = Math.min((var14.size() - 1) / 9, this.pageIndex + 1);
            }
         }

         this.init();
         return true;
      } else if (pMouseX >= super.leftPos + 114 && pMouseX <= super.leftPos + 354 && pMouseY >= super.topPos && pMouseY <= super.topPos + 99) {
         float targetScale = 0.0F;
         if (pDelta > 0.0) {
            ValueAnimator var10000 = this.scaleAnimator;
            Object var10001 = this.scaleAnimator.oldValue();
            Intrinsics.checkNotNull(var10001);
            float var11 = ((Number)var10001).floatValue();
            Object var10002 = this.scaleAnimator.newValue();
            Intrinsics.checkNotNull(var10002);
            targetScale = Math.min(var10000.lerp(var11, ((Number)var10002).floatValue(), System.currentTimeMillis()) + 20, 200.0F);
         } else {
            ValueAnimator var9 = this.scaleAnimator;
            Object var12 = this.scaleAnimator.oldValue();
            Intrinsics.checkNotNull(var12);
            float var13 = ((Number)var12).floatValue();
            Object var15 = this.scaleAnimator.newValue();
            Intrinsics.checkNotNull(var15);
            targetScale = Math.max(var9.lerp(var13, ((Number)var15).floatValue(), System.currentTimeMillis()) - 20, 10.0F);
         }

         this.scaleAnimator.update(targetScale);
         this.scaleAnimator.beginForward(System.currentTimeMillis());
         return true;
      } else {
         return super.mouseScrolled(pMouseX, pMouseY, pDelta);
      }
   }

   public boolean mouseClicked(double pMouseX, double pMouseY, int pButton) {
      List list = this.getIngredientAreas();
      if (!list.isEmpty()
         && pMouseX >= super.leftPos + 214
         && pMouseY >= super.topPos + 117
         && pMouseX <= super.leftPos + 350
         && pMouseY <= super.topPos + 160
         && JeiCompatHolder.hasJEI()) {
         Iterable $this$firstOrNull$iv = list;
         int $i$f$firstOrNull = 0;
         Iterator var10 = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (!var10.hasNext()) {
               var10000 = null;
               break;
            }

            Object element$iv = var10.next();
            VehicleAssemblingScreen.IngredientArea it = (VehicleAssemblingScreen.IngredientArea)element$iv;
            int $i$a$_firstOrNull_VehicleAssemblingScreen$mouseClicked$ingredientArea$1 = 0;
            if (it.contains(pMouseX, pMouseY)) {
               var10000 = (Ingredient)element$iv;
               break;
            }
         }

         VehicleAssemblingScreen.IngredientArea ingredientArea = (VehicleAssemblingScreen.IngredientArea)var10000;
         if (ingredientArea != null) {
            var10000 = ingredientArea.ingredient();
            Intrinsics.checkNotNull(var10000);
            ItemStack[] items = var10000.getItems();
            $i$f$firstOrNull = (int)(System.currentTimeMillis() / 1000L) % items.length;
            SbwJEIPlugin.Companion var17 = SbwJEIPlugin.Companion;
            ItemStack var10001 = items[$i$f$firstOrNull];
            Intrinsics.checkNotNull(items[$i$f$firstOrNull]);
            var17.showRecipes(var10001);
            return true;
         }
      }

      return super.mouseClicked(pMouseX, pMouseY, pButton);
   }

   public final void addPageButtons(int posX, int posY) {
      PageButton left = (PageButton)this.addRenderableWidget((new PageButton(posX + 95, posY - 1, true, _a0 -> VehicleAssemblingScreen.addPageButtons$lambda$7(this, _a0)))
      );
      PageButton right = (PageButton)this.addRenderableWidget((new PageButton(posX + 103, posY - 1, false, _a0 -> VehicleAssemblingScreen.addPageButtons$lambda$8(this, _a0)))
      );
      if (this.currentRecipes != null) {
         List var10000 = this.currentRecipes;
         Intrinsics.checkNotNull(this.currentRecipes);
         if (!var10000.isEmpty()) {
            left.active = this.pageIndex > 0;
            int var10001 = this.pageIndex;
            List var10002 = this.currentRecipes;
            Intrinsics.checkNotNull(this.currentRecipes);
            right.active = var10001 < (var10002.size() - 1) / 9;
            return;
         }
      }

      left.active = false;
      right.active = false;
   }

   public final void addAssembleButton(int posX, int posY) {
      this.addRenderableWidget((new AssembleButton(posX + 295, posY + 163, _a0 -> VehicleAssemblingScreen.addAssembleButton$lambda$9(this, _a0))));
   }

   public final void finishAssembling() {
      if (this.currentRecipe != null) {
         this.calculateMaterialCount(this.currentRecipe);
      }

      this.init();
   }

   public final void addScaleButtons(int posX, int posY) {
      this.addRenderableWidget((new ImageButton(posX + 324, posY + 90, 9, 9, 149, 182, 10, TEXTURE, 356, 356, _a0 -> VehicleAssemblingScreen.addScaleButtons$lambda$10(this, _a0)))
      );
      this.addRenderableWidget((new ImageButton(posX + 334, posY + 90, 9, 9, 159, 182, 10, TEXTURE, 356, 356, _a0 -> VehicleAssemblingScreen.addScaleButtons$lambda$11(this, _a0)))
      );
      this.addRenderableWidget((new ImageButton(posX + 344, posY + 90, 9, 9, 169, 182, 10, TEXTURE, 356, 356, _a0 -> VehicleAssemblingScreen.addScaleButtons$lambda$12(this, _a0)))
      );
   }

   public final void renderModel(@NotNull VehicleAssemblingRecipe recipe, @NotNull GuiGraphics guiGraphics) {
      Intrinsics.checkNotNullParameter(recipe, "recipe");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         ClientLevel level = mc.level;
         RenderHelper.markGuiRenderTimestamp();
         ItemStack stack = recipe.result.getResult();
         Entity renderEntity = null;
         if (stack.is((Item)ModItems.CONTAINER.get())) {
            CompoundTag tag = BlockItem.getBlockEntityData(stack);
            if (tag != null && tag.contains("EntityType")) {
               String key = tag.getString("EntityType");
               if (Intrinsics.areEqual(this.entityNameCache, key) && this.entityCache != null) {
                  renderEntity = this.entityCache;
               } else {
                  renderEntity = EntityType.byString(key).map(_a0 -> VehicleAssemblingScreen.renderModel$lambda$13(level, (EntityType)_a0)).orElse(null);
                  if (renderEntity != null) {
                     this.entityNameCache = key;
                     this.entityCache = renderEntity;
                  }
               }
            }
         }

         if (renderEntity == null) {
            this.renderDefaultItemModel(stack);
         } else {
            this.renderEntityModel(guiGraphics, renderEntity);
         }
      }
   }

   private final void renderDefaultItemModel(ItemStack stack) {
      float rotationPeriod = 8.0F;
      int width = 240;
      int height = 99;
      float rotPitch = 15.0F;
      Window window = MinecraftUtil.getMc().getWindow();
      double windowGuiScale = window.getGuiScale();
      int scissorX = (int)((super.leftPos + 114) * windowGuiScale);
      int scissorY = (int)(window.getHeight() - (super.topPos + height) * windowGuiScale);
      int scissorW = (int)(width * windowGuiScale);
      int scissorH = (int)(height * windowGuiScale);
      RenderSystem.enableScissor(scissorX, scissorY, scissorW, scissorH);
      Minecraft.getInstance().textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, false);
      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      PoseStack posestack = RenderSystem.getModelViewStack();
      posestack.pushPose();
      Vec2 oldVec = this.modelPosAnimator.oldValue();
      Vec2 newVec = this.modelPosAnimator.newValue();
      float xOffset = this.modelPosAnimator.lerp(oldVec.x, newVec.x, System.currentTimeMillis());
      float yOffset = this.modelPosAnimator.lerp(oldVec.y, newVec.y, System.currentTimeMillis());
      posestack.translate(super.leftPos + xOffset, super.topPos + yOffset - 20, 200.0F);
      posestack.translate(8.0, 8.0, 0.0);
      posestack.scale(1.0F, -1.0F, 1.0F);
      ValueAnimator var10000 = this.scaleAnimator;
      Object var10001 = this.scaleAnimator.oldValue();
      Intrinsics.checkNotNull(var10001);
      float var22 = ((Number)var10001).floatValue();
      Object var10002 = this.scaleAnimator.newValue();
      Intrinsics.checkNotNull(var10002);
      float currentScale = var10000.lerp(var22, ((Number)var10002).floatValue(), System.currentTimeMillis());
      posestack.scale(currentScale, currentScale, currentScale);
      float rot = (float)(System.currentTimeMillis() % (int)(rotationPeriod * 1000.0F)) * (360.0F / (rotationPeriod * 1000.0F));
      posestack.mulPose(Axis.XP.rotationDegrees(rotPitch));
      posestack.mulPose(Axis.YP.rotationDegrees(rot));
      RenderSystem.applyModelViewMatrix();
      PoseStack tmpPose = new PoseStack();
      BufferSource bufferSource = MinecraftUtil.getMc().renderBuffers().bufferSource();
      Lighting.setupForFlatItems();
      MinecraftUtil.getMc()
         .getItemRenderer()
         .renderStatic(stack, ItemDisplayContext.FIXED, 15728880, OverlayTexture.NO_OVERLAY, tmpPose, (MultiBufferSource)bufferSource, null, 0);
      bufferSource.endBatch();
      RenderSystem.enableDepthTest();
      Lighting.setupFor3DItems();
      posestack.popPose();
      RenderSystem.applyModelViewMatrix();
      RenderSystem.disableScissor();
   }

   private final void renderEntityModel(GuiGraphics guiGraphics, Entity renderEntity) {
      if (renderEntity != null) {
         PoseStack posestack = guiGraphics.pose();
         int width = 240;
         int height = 99;
         Window window = MinecraftUtil.getMc().getWindow();
         double windowGuiScale = window.getGuiScale();
         int scissorX = (int)((super.leftPos + 114) * windowGuiScale);
         int scissorY = (int)(window.getHeight() - (super.topPos + height) * windowGuiScale);
         int scissorW = (int)(width * windowGuiScale);
         int scissorH = (int)(height * windowGuiScale);
         RenderSystem.enableScissor(scissorX, scissorY, scissorW, scissorH);
         posestack.pushPose();
         Vec2 oldVec = this.modelPosAnimator.oldValue();
         Vec2 newVec = this.modelPosAnimator.newValue();
         float xOffset = this.modelPosAnimator.lerp(oldVec.x, newVec.x, System.currentTimeMillis());
         float yOffset = this.modelPosAnimator.lerp(oldVec.y, newVec.y, System.currentTimeMillis());
         posestack.translate(super.leftPos + xOffset, super.topPos + yOffset, 50.0F);
         ValueAnimator var10000 = this.scaleAnimator;
         Object var10001 = this.scaleAnimator.oldValue();
         Intrinsics.checkNotNull(var10001);
         float var24 = ((Number)var10001).floatValue();
         Object var10002 = this.scaleAnimator.newValue();
         Intrinsics.checkNotNull(var10002);
         float currentScale = var10000.lerp(var24, ((Number)var10002).floatValue(), System.currentTimeMillis());
         posestack.scale(currentScale, currentScale, -currentScale);
         float size = (float)renderEntity.getBoundingBox().getSize();
         float resizeScale = 1.0F / Math.max(size, 1.25F);
         posestack.scale(resizeScale, resizeScale, resizeScale);
         Lighting.setupForEntityInInventory();
         EntityRenderDispatcher entityRenderDispatcher = MinecraftUtil.getMc().getEntityRenderDispatcher();
         float rotationPeriod = 12.0F;
         float rotPitch = 195.0F;
         float rot = (float)(System.currentTimeMillis() % (int)(rotationPeriod * 1000.0F)) * (360.0F / (rotationPeriod * 1000.0F));
         posestack.mulPose(Axis.XP.rotationDegrees(rotPitch));
         posestack.mulPose(Axis.YP.rotationDegrees(rot));
         entityRenderDispatcher.setRenderShadow(false);
         entityRenderDispatcher.render(renderEntity, 0.0, 0.0, 0.0, 0.0F, 1.0F, posestack, (MultiBufferSource)guiGraphics.bufferSource(), 15728880);
         guiGraphics.flush();
         entityRenderDispatcher.setRenderShadow(true);
         posestack.popPose();
         Lighting.setupFor3DItems();
         RenderSystem.disableScissor();
      }
   }

   public final void renderRecipeInfo(@NotNull VehicleAssemblingRecipe recipe, @NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
      Intrinsics.checkNotNullParameter(recipe, "recipe");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      ItemStack stack = recipe.result.getResult();
      boolean renderItemName = true;
      if (stack.is((Item)ModItems.CONTAINER.get())) {
         CompoundTag tag = BlockItem.getBlockEntityData(stack);
         if (tag != null && tag.contains("EntityType")) {
            String key = tag.getString("EntityType");
            EntityType entityType = (EntityType)EntityType.byString(key).orElse(null);
            if (entityType != null) {
               Intrinsics.checkNotNull(key);
               this.renderContainerInfo(key, guiGraphics, mouseX, mouseY);
               renderItemName = false;
            }
         }
      }

      PoseStack pose = guiGraphics.pose();
      pose.pushPose();
      pose.scale(0.75F, 0.75F, 1.0F);
      if (renderItemName) {
         RenderHelper.renderScrollingString(
            guiGraphics,
            super.font,
            (Component)Component.empty().append(stack.getHoverName()).withStyle(ChatFormatting.UNDERLINE).withStyle(ChatFormatting.YELLOW),
            0.75F,
            (int)((super.leftPos + 122) / 0.75F),
            (int)((super.topPos + 119) / 0.75F),
            (int)((super.leftPos + 198) / 0.75F),
            (int)((super.topPos + 130) / 0.75F),
            16777215
         );
      }

      MutableComponent modName = Component.translatableWithFallback("info." + recipe.getId().getNamespace() + ".mod_id", recipe.getId().getNamespace());
      Object[] var10 = new Object[]{modName.withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.AQUA)};
      MutableComponent modInfo = Component.translatable("container.superbwarfare.mod_info", var10);
      RenderHelper.renderScrollingString(
         guiGraphics,
         super.font,
         (Component)modInfo,
         0.75F,
         (int)((super.leftPos + 122) / 0.75F),
         (int)((super.topPos + 167) / 0.75F),
         (int)((super.leftPos + 198) / 0.75F),
         (int)((super.topPos + 178) / 0.75F),
         16777215
      );
      pose.popPose();
   }

   private final void renderContainerInfo(String typeName, GuiGraphics guiGraphics, int mouseX, int mouseY) {
      PoseStack pose = guiGraphics.pose();
      String var10000 = ContainerBlock.Companion.getEntityTranslationKey(typeName);
      if (var10000 != null) {
         String key;
         label95: {
            Object var44 = null;
            key = var10000;
            CharSequence info = typeName;
            Regex infoComponents = new Regex(":");
            byte hoverName = 0;
            List $this$dropLastWhile$iv = infoComponents.split(info, hoverName);
            int $i$f$dropLastWhile = 0;
            if (!$this$dropLastWhile$iv.isEmpty()) {
               ListIterator iterator$iv = $this$dropLastWhile$iv.listIterator($this$dropLastWhile$iv.size());

               while (iterator$iv.hasPrevious()) {
                  String it = (String)iterator$iv.previous();
                  int $i$a$_dropLastWhile_VehicleAssemblingScreen$renderContainerInfo$1 = 0;
                  if (it.length() != 0) {
                     var44 = CollectionsKt.take($this$dropLastWhile$iv, iterator$iv.nextIndex() + 1);
                     break label95;
                  }
               }
            }

            var44 = CollectionsKt.emptyList();
         }

         Collection $this$toTypedArray$iv = var44;
         int $i$f$toTypedArray = 0;
         if (((java.util.Collection<String>)$this$toTypedArray$iv).toArray(new String[0]).length >= 2) {
            label83: {
               Object var45 = null;
               CharSequence var19 = typeName;
               Regex var27 = new Regex(":");
               byte var34 = 0;
               List var20 = var27.split(var19, var34);
               int $i$f$dropLastWhile = 0;
               if (!var20.isEmpty()) {
                  ListIterator iterator$iv = var20.listIterator(var20.size());

                  while (iterator$iv.hasPrevious()) {
                     String it = (String)iterator$iv.previous();
                     int $i$a$_dropLastWhile_VehicleAssemblingScreen$renderContainerInfo$info$1 = 0;
                     if (it.length() != 0) {
                        var45 = CollectionsKt.take(var20, iterator$iv.nextIndex() + 1);
                        break label83;
                     }
                  }
               }

               var45 = CollectionsKt.emptyList();
            }

            String var13;
            label72: {
               Object var47 = null;
               Collection var21 = var45;
               int $i$f$toTypedArrayx = 0;
               var10000 = ((String[])var21.toArray(new String[0]))[0];
               CharSequence var22 = typeName;
               Regex var30 = new Regex(":");
               byte var36 = 0;
               List var23 = var30.split(var22, var36);
               var13 = var10000;
               $i$f$toTypedArrayx = 0;
               if (!var23.isEmpty()) {
                  ListIterator iterator$iv = var23.listIterator(var23.size());

                  while (iterator$iv.hasPrevious()) {
                     String it = (String)iterator$iv.previous();
                     int $i$a$_dropLastWhile_VehicleAssemblingScreen$renderContainerInfo$info$2 = 0;
                     if (it.length() != 0) {
                        var47 = CollectionsKt.take(var23, iterator$iv.nextIndex() + 1);
                        break label72;
                     }
                  }
               }

               var47 = CollectionsKt.emptyList();
            }

            Collection var24 = var47;
            int $i$f$toTypedArrayx = 0;
            MutableComponent info = Component.translatableWithFallback(
               "info." + var13 + "." + ((String[])var24.toArray(new String[0]))[1], Component.translatable("info.superbwarfare.no_info").getString()
            );
            List infoComponents = super.font.split(FormattedText.of(info.getString()), 100);
            pose.pushPose();
            pose.scale(0.75F, 0.75F, 1.0F);
            MutableComponent hoverName = Component.translatable(key).withStyle(ChatFormatting.UNDERLINE).withStyle(ChatFormatting.YELLOW);
            RenderHelper.renderScrollingString(
               guiGraphics,
               super.font,
               (Component)hoverName,
               0.75F,
               (int)((super.leftPos + 122) / 0.75F),
               (int)((super.topPos + 119) / 0.75F),
               (int)((super.leftPos + 198) / 0.75F),
               (int)((super.topPos + 130) / 0.75F),
               16777215
            );
            guiGraphics.enableScissor(super.leftPos + 120, super.topPos + 129, super.leftPos + 198, super.topPos + 165);
            int j = 0;

            for (int var41 = infoComponents.size(); j < var41; j++) {
               FormattedCharSequence var48 = j > 3 ? Component.literal("...").getVisualOrderText() : (FormattedCharSequence)infoComponents.get(j);
               Intrinsics.checkNotNull(var48);
               FormattedCharSequence cachedComponent = var48;
               guiGraphics.drawString(
                  super.font, cachedComponent, (int)((super.leftPos + 122) / 0.75F), (int)((super.topPos + 129 + j * 7.5F) / 0.75F), 2896193, false
               );
            }

            guiGraphics.disableScissor();
            pose.popPose();
            if (mouseX >= super.leftPos + 120 && mouseX <= super.leftPos + 200 && mouseY >= super.topPos + 117 && mouseY <= super.topPos + 175) {
               guiGraphics.renderTooltip(super.font, super.font.split(FormattedText.of(info.getString()), 200), mouseX, mouseY);
            }
         }
      }
   }

   @NotNull
   public final List<VehicleAssemblingScreen.IngredientArea> getIngredientAreas() {
      List areas = new ArrayList();
      if (this.currentRecipe != null) {
         VehicleAssemblingRecipe var10000 = this.currentRecipe;
         Intrinsics.checkNotNull(this.currentRecipe);
         List inputs = var10000.inputs;

         for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) {
               int index = i * 4 + j;
               if (index >= inputs.size()) {
                  return areas;
               }

               VehicleAssemblingIngredient input = (VehicleAssemblingIngredient)inputs.get(index);
               Ingredient ingredient = input.getIngredient();
               ItemStack[] items = ingredient.getItems();
               if (items.length != 0) {
                  int x = super.leftPos + 215 + j * 34;
                  int y = super.topPos + 118 + i * 14;
                  areas.add(new VehicleAssemblingScreen.IngredientArea(ingredient, x, y, 12.8, 12.8));
               }
            }
         }
      }

      return areas;
   }

   private static final List initRecipes$lambda$0(VehicleAssemblingRecipe.Category it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return new ArrayList();
   }

   private static final List initRecipes$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (List<ResourceLocation>)$tmp0.invoke(p0);
   }

   private static final void addCategoryButtons$lambda$2(VehicleAssemblingScreen this$0, VehicleAssemblingRecipe.Category $category, Button it) {
      ResourceLocation var3;
      label12: {
         Intrinsics.checkNotNullParameter(this$0, "this$0");
         Intrinsics.checkNotNullParameter($category, "$category");
         this$0.currentCategory = $category;
         this$0.currentRecipes = this$0.recipes.get($category);
         if (this$0.currentRecipes != null) {
            List var10002 = this$0.currentRecipes;
            Intrinsics.checkNotNull(this$0.currentRecipes);
            if (!var10002.isEmpty()) {
               List var4 = this$0.currentRecipes;
               Intrinsics.checkNotNull(this$0.currentRecipes);
               var3 = (ResourceLocation)var4.get(0);
               break label12;
            }
         }

         var3 = null;
      }

      this$0.currentRecipe = this$0.getRecipeById(var3);
      this$0.pageIndex = 0;
      this$0.calculateMaterialCount(this$0.currentRecipe);
      this$0.init();
   }

   private static final void addRecipeButtons$lambda$5(VehicleAssemblingScreen this$0, VehicleAssemblingRecipe $recipe, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($recipe, "$recipe");
      this$0.currentRecipe = $recipe;
      this$0.calculateMaterialCount($recipe);
      this$0.init();
   }

   private static final void addPageButtons$lambda$7(VehicleAssemblingScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.pageIndex = Math.max(0, this$0.pageIndex - 1);
      this$0.init();
   }

   private static final void addPageButtons$lambda$8(VehicleAssemblingScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (this$0.currentRecipes != null) {
         List var10000 = this$0.currentRecipes;
         Intrinsics.checkNotNull(this$0.currentRecipes);
         if (!var10000.isEmpty()) {
            List var10001 = this$0.currentRecipes;
            Intrinsics.checkNotNull(this$0.currentRecipes);
            this$0.pageIndex = Math.min((var10001.size() - 1) / 9, this$0.pageIndex + 1);
            this$0.init();
         }
      }
   }

   private static final void addAssembleButton$lambda$9(VehicleAssemblingScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (this$0.currentRecipe != null && this$0.materialCount != null) {
         VehicleAssemblingRecipe var10000 = this$0.currentRecipe;
         Intrinsics.checkNotNull(this$0.currentRecipe);
         List inputs = var10000.inputs;
         int size = inputs.size();

         for (int i = 0; i < size; i++) {
            boolean var10 = false;
            Int2IntArrayMap var10001 = this$0.materialCount;
            Intrinsics.checkNotNull(this$0.materialCount);
            if (i >= var10001.size()) {
               return;
            }

            int hasCount;
            int needCount;
            label30: {
               Int2IntArrayMap var8 = this$0.materialCount;
               Intrinsics.checkNotNull(this$0.materialCount);
               hasCount = var8.get(i);
               needCount = ((VehicleAssemblingIngredient)inputs.get(i)).count;
               if (MinecraftUtil.getLocalPlayer() != null) {
                  LocalPlayer var9 = MinecraftUtil.getLocalPlayer();
                  Intrinsics.checkNotNull(var9);
                  if (var9.isCreative()) {
                     var10 = true;
                     break label30;
                  }
               }

               var10 = false;
            }

            boolean isCreative = var10;
            if (hasCount < needCount && !isCreative) {
               return;
            }
         }

         VehicleAssemblingRecipe var10002 = this$0.currentRecipe;
         Intrinsics.checkNotNull(this$0.currentRecipe);
         ResourceLocation var11 = var10002.getId();
         AbstractContainerMenu var10003 = this$0.menu;
         Intrinsics.checkNotNull(this$0.menu);
         MinecraftUtil.sendPacketToServer(new AssembleVehicleMessage(var11, ((VehicleAssemblingMenu)var10003).containerId));
      }
   }

   private static final void addScaleButtons$lambda$10(VehicleAssemblingScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      long time = System.currentTimeMillis();
      this$0.scaleAnimator.update(50.0F);
      this$0.scaleAnimator.beginForward(time);
      this$0.modelPosAnimator.update(new Vec2(234.0F, 80.0F));
      this$0.modelPosAnimator.beginForward(time);
   }

   private static final void addScaleButtons$lambda$11(VehicleAssemblingScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      ValueAnimator var10000 = this$0.scaleAnimator;
      ValueAnimator var10001 = this$0.scaleAnimator;
      Object var10002 = this$0.scaleAnimator.oldValue();
      Intrinsics.checkNotNull(var10002);
      float var2 = ((Number)var10002).floatValue();
      Object var10003 = this$0.scaleAnimator.newValue();
      Intrinsics.checkNotNull(var10003);
      var10000.update(Math.max(var10001.lerp(var2, ((Number)var10003).floatValue(), System.currentTimeMillis()) - 20, 10.0F));
      this$0.scaleAnimator.beginForward(System.currentTimeMillis());
   }

   private static final void addScaleButtons$lambda$12(VehicleAssemblingScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      ValueAnimator var10000 = this$0.scaleAnimator;
      ValueAnimator var10001 = this$0.scaleAnimator;
      Object var10002 = this$0.scaleAnimator.oldValue();
      Intrinsics.checkNotNull(var10002);
      float var2 = ((Number)var10002).floatValue();
      Object var10003 = this$0.scaleAnimator.newValue();
      Intrinsics.checkNotNull(var10003);
      var10000.update(Math.min(var10001.lerp(var2, ((Number)var10003).floatValue(), System.currentTimeMillis()) + 20, 200.0F));
      this$0.scaleAnimator.beginForward(System.currentTimeMillis());
   }

   private static final Entity renderModel$lambda$13(ClientLevel $level, EntityType type) {
      Intrinsics.checkNotNullParameter($level, "$level");
      return type.create((Level)$level);
   }

   private static final Entity renderModel$lambda$14(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Entity)$tmp0.invoke(p0);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return VehicleAssemblingScreen.TEXTURE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public record IngredientArea(@Nullable Ingredient ingredient, double x, double y, double width, double height) {
      public final boolean contains(double mouseX, double mouseY) {
         return mouseX >= this.x && mouseX <= this.x + this.width && mouseY >= this.y && mouseY <= this.y + this.height;
      }

      @Nullable
      public final Ingredient component1() {
         return this.ingredient;
      }

      public final double component2() {
         return this.x;
      }

      public final double component3() {
         return this.y;
      }

      public final double component4() {
         return this.width;
      }

      public final double component5() {
         return this.height;
      }

      @NotNull
      public final VehicleAssemblingScreen.IngredientArea copy(@Nullable Ingredient ingredient, double x, double y, double width, double height) {
         return new VehicleAssemblingScreen.IngredientArea(ingredient, x, y, width, height);
      }

      // $VF: synthetic method
      public static VehicleAssemblingScreen.IngredientArea copy$default(
         VehicleAssemblingScreen.IngredientArea var0, Ingredient var1, double var2, double var4, double var6, double var8, int var10, Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.ingredient;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.x;
         }

         if ((var10 & 4) != 0) {
            var4 = var0.y;
         }

         if ((var10 & 8) != 0) {
            var6 = var0.width;
         }

         if ((var10 & 16) != 0) {
            var8 = var0.height;
         }

         return var0.copy(var1, var2, var4, var6, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "IngredientArea(ingredient=" + this.ingredient + ", x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + ")";
      }

      @Override
      public int hashCode() {
         int result = this.ingredient == null ? 0 : this.ingredient.hashCode();
         result = result * 31 + Double.hashCode(this.x);
         result = result * 31 + Double.hashCode(this.y);
         result = result * 31 + Double.hashCode(this.width);
         return result * 31 + Double.hashCode(this.height);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAssemblingScreen.IngredientArea var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.ingredient, var2.ingredient)) {
            return false;
         } else if (Double.compare(this.x, var2.x) != 0) {
            return false;
         } else if (Double.compare(this.y, var2.y) != 0) {
            return false;
         } else {
            return Double.compare(this.width, var2.width) != 0 ? false : Double.compare(this.height, var2.height) == 0;
         }
      }
   }
}
