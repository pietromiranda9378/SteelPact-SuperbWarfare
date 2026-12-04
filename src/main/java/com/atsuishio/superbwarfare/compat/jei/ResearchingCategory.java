package com.atsuishio.superbwarfare.compat.jei;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModTags;
import com.atsuishio.superbwarfare.recipe.ResearchingRecipe;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import kotlin.Deprecated;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.drawable.IDrawableAnimated.StartDirection;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

public final class ResearchingCategory implements IRecipeCategory<ResearchingRecipe> {
   @NotNull
   public static final ResearchingCategory.Companion Companion = new ResearchingCategory.Companion(null);
   @NotNull
   private final IDrawable background;
   @NotNull
   private final IDrawable icon;
   @NotNull
   private final IDrawableAnimated progress;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/jei_blueprint_research_table.png");
   @NotNull
   private static final RecipeType<ResearchingRecipe> TYPE = new RecipeType(Mod.Companion.loc("researching"), ResearchingRecipe.class);

   public ResearchingCategory(@NotNull IGuiHelper helper) {
      Intrinsics.checkNotNullParameter(helper, "helper");
      super();
      IDrawableStatic var10001 = helper.drawableBuilder(TEXTURE, 0, 0, 138, 58).setTextureSize(256, 128).build();
      Intrinsics.checkNotNullExpressionValue(var10001, "build(...)");
      this.background = (IDrawable)var10001;
      IDrawable var2 = helper.createDrawableIngredient(
         (IIngredientType)VanillaTypes.ITEM_STACK, new ItemStack((ItemLike)ModItems.BLUEPRINT_RESEARCH_TABLE.get())
      );
      Intrinsics.checkNotNullExpressionValue(var2, "createDrawableIngredient(...)");
      this.icon = var2;
      IDrawableAnimated var3 = helper.drawableBuilder(TEXTURE, 0, 59, 128, 32).setTextureSize(256, 128).buildAnimated(100, StartDirection.LEFT, false);
      Intrinsics.checkNotNullExpressionValue(var3, "buildAnimated(...)");
      this.progress = var3;
   }

   /** @deprecated */
   @Deprecated(message = "Deprecated in Java")
   @NotNull
   public IDrawable getBackground() {
      return this.background;
   }

   public int getWidth() {
      return 138;
   }

   public int getHeight() {
      return 58;
   }

   @NotNull
   public RecipeType<ResearchingRecipe> getRecipeType() {
      return TYPE;
   }

   @NotNull
   public Component getTitle() {
      MutableComponent var10000 = Component.translatable("jei.superbwarfare.researching");
      Intrinsics.checkNotNullExpressionValue(var10000, "translatable(...)");
      return (Component)var10000;
   }

   @NotNull
   public IDrawable getIcon() {
      return this.icon;
   }

   public void draw(
      @NotNull ResearchingRecipe recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY
   ) {
      Intrinsics.checkNotNullParameter(recipe, "recipe");
      Intrinsics.checkNotNullParameter(recipeSlotsView, "recipeSlotsView");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      this.progress.draw(guiGraphics, 5, 24);
      Font var10001 = MinecraftUtil.getMc().font;
      Object[] color = new Object[1];
      String colorU = String.valueOf(recipe.getTime() / 20.0F);
      Object[] colorV = new Object[]{"##.#"};
      String var10005 = String.format(colorU, Arrays.copyOf(colorV, colorV.length));
      Intrinsics.checkNotNullExpressionValue(var10005, "format(...)");
      color[0] = var10005;
      guiGraphics.drawString(var10001, (Component)Component.translatable("gui.jei.category.smelting.time.seconds", color), 36, 3, 14606046, false);
      if (recipe.getSelectable()) {
         guiGraphics.drawString(
            MinecraftUtil.getMc().font, (Component)Component.translatable("jei.superbwarfare.researching.selectable"), 36, 13, 16745510, false
         );
      }

      int color = recipe.getColor();

      int colorU = switch (color) {
         case 1, 3 -> 139;
         default -> 176;
      };

      int colorVx = switch (color) {
         case 1, 2 -> 0;
         default -> 25;
      };
      if (color != 0) {
         guiGraphics.blit(TEXTURE, 50, 28, colorU, colorVx, 36, 24, 256, 128);
      }
   }

   public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull ResearchingRecipe recipe, @NotNull IFocusGroup focuses) {
      Intrinsics.checkNotNullParameter(builder, "builder");
      Intrinsics.checkNotNullParameter(recipe, "recipe");
      Intrinsics.checkNotNullParameter(focuses, "focuses");
      builder.addSlot(RecipeIngredientRole.INPUT, 11, 32).addIngredients(recipe.getInput());
      builder.addSlot(RecipeIngredientRole.INPUT, 99, 3).addIngredients(recipe.getBase());
      builder.addSlot(RecipeIngredientRole.INPUT, 119, 3).addIngredients(recipe.getAddition());
      builder.addSlot(RecipeIngredientRole.CATALYST, 60, 32).addIngredients(recipe.getSpecial());
      ResearchingRecipe.Result result = recipe.getResult();
      if (!result.isRandom()) {
         ItemStack resItem = result.getResult();
         IRecipeSlotBuilder var10000 = (IRecipeSlotBuilder)builder.addSlot(RecipeIngredientRole.OUTPUT, 109, 32).addItemStack(resItem);
      } else {
         List resItems = result.getResultList();
         int count = result.getCount();
         Iterable $this$map$iv = resItems;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            Item it = (Item)item$iv$iv;
            int $i$a$_map_ResearchingCategory$setRecipe$list$1 = 0;
            destination$iv$iv.add(new ItemStack((ItemLike)it, count));
         }

         List list = CollectionsKt.toMutableList((Collection & List)destination$iv$iv);
         IRecipeSlotBuilder var19 = (IRecipeSlotBuilder)builder.addSlot(RecipeIngredientRole.OUTPUT, 109, 32).addItemStacks(list);
      }

      builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 11, 3).addIngredients(Ingredient.of(ModTags.Items.RESEARCH_FUEL));
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void draw(Object p0, IRecipeSlotsView p1, GuiGraphics p2, double p3, double p4) {
      this.draw((ResearchingRecipe)p0, p1, p2, p3, p4);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void setRecipe(IRecipeLayoutBuilder p0, Object p1, IFocusGroup p2) {
      this.setRecipe(p0, (ResearchingRecipe)p1, p2);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return ResearchingCategory.TEXTURE;
      }

      @NotNull
      public final RecipeType<ResearchingRecipe> getTYPE() {
         return ResearchingCategory.TYPE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
