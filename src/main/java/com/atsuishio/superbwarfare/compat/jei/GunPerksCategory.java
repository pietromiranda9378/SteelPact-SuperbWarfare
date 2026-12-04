package com.atsuishio.superbwarfare.compat.jei;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.List;
import kotlin.Deprecated;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public final class GunPerksCategory implements IRecipeCategory<ItemStack> {
   @NotNull
   public static final GunPerksCategory.Companion Companion = new GunPerksCategory.Companion(null);
   @NotNull
   private final IDrawable background;
   @NotNull
   private final IDrawable icon;
   @NotNull
   private static final ResourceLocation TEXTURE = Mod.Companion.loc("textures/gui/jei_gun_perks.png");
   @NotNull
   private static final RecipeType<ItemStack> TYPE;

   public GunPerksCategory(@NotNull IGuiHelper helper) {
      super();
      Intrinsics.checkNotNullParameter(helper, "helper");
      IDrawableStatic var10001 = helper.drawableBuilder(TEXTURE, 0, 0, 144, 128).setTextureSize(144, 128).build();
      Intrinsics.checkNotNullExpressionValue(var10001, "build(...)");
      this.background = (IDrawable)var10001;
      IIngredientType var10002 = (IIngredientType)VanillaTypes.ITEM_STACK;
      RegistryObject var10005 = ModItems.AP_BULLET;
      Intrinsics.checkNotNull(ModItems.AP_BULLET);
      IDrawable var2 = helper.createDrawableIngredient(var10002, new ItemStack((ItemLike)var10005.get()));
      Intrinsics.checkNotNullExpressionValue(var2, "createDrawableIngredient(...)");
      this.icon = var2;
   }

   public void draw(@NotNull ItemStack recipe, @NotNull IRecipeSlotsView recipeSlotsView, @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
      Intrinsics.checkNotNullParameter(recipe, "recipe");
      Intrinsics.checkNotNullParameter(recipeSlotsView, "recipeSlotsView");
      Intrinsics.checkNotNullParameter(guiGraphics, "guiGraphics");
      Component name = recipe.getHoverName();
      guiGraphics.drawString(MinecraftUtil.getMc().font, name, 80 - MinecraftUtil.getMc().font.width((FormattedText)name) / 2, 5, 5592405, false);
   }

   /** @deprecated */
   @Deprecated(message = "Deprecated in Java")
   @NotNull
   public IDrawable getBackground() {
      return this.background;
   }

   @NotNull
   public RecipeType<ItemStack> getRecipeType() {
      return TYPE;
   }

   @NotNull
   public Component getTitle() {
      MutableComponent var10000 = Component.translatable("jei.superbwarfare.gun_perks");
      Intrinsics.checkNotNullExpressionValue(var10000, "translatable(...)");
      return (Component)var10000;
   }

   @NotNull
   public IDrawable getIcon() {
      return this.icon;
   }

   public int getWidth() {
      return 144;
   }

   public int getHeight() {
      return 128;
   }

   public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull ItemStack stack, @NotNull IFocusGroup focuses) {
      Intrinsics.checkNotNullParameter(builder, "builder");
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(focuses, "focuses");
      if (stack.getItem() instanceof GunItem) {
         GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
         List perks = data.availablePerks();
         List sortedPerks = CollectionsKt.toMutableList(perks);
         CollectionsKt.sortWith(sortedPerks, (_a0, _a1) -> GunPerksCategory.setRecipe$lambda$1(tmp0, _a0, _a1));
         builder.addSlot(RecipeIngredientRole.INPUT, 1, 1).addItemStack(stack);
         int i = 0;

         for (int var8 = sortedPerks.size(); i < var8; i++) {
            Object var10000 = ((Perk)sortedPerks.get(i)).getItem().get();
            Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
            Item perkItem = (Item)var10000;
            builder.addSlot(RecipeIngredientRole.INPUT, 1 + i % 8 * 18, 21 + i / 8 * 18).addItemStack(perkItem.getDefaultInstance());
         }
      }
   }

   private static final int setRecipe$lambda$0(Perk a, Perk b) {
      GunPerksCategory.Companion var10000 = Companion;
      Intrinsics.checkNotNull(a);
      int aIndex = var10000.getIndex(a);
      var10000 = Companion;
      Intrinsics.checkNotNull(b);
      int bIndex = var10000.getIndex(b);
      return aIndex == bIndex ? a.getName().compareTo(b.getName()) : aIndex - bIndex;
   }

   private static final int setRecipe$lambda$1(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return ((Number)$tmp0.invoke(p0, p1)).intValue();
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void draw(Object p0, IRecipeSlotsView p1, GuiGraphics p2, double p3, double p4) {
      this.draw((ItemStack)p0, p1, p2, p3, p4);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void setRecipe(IRecipeLayoutBuilder p0, Object p1, IFocusGroup p2) {
      this.setRecipe(p0, (ItemStack)p1, p2);
   }

   static {
      RecipeType var10000 = RecipeType.create("superbwarfare", "gun_perks", ItemStack.class);
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      TYPE = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getTEXTURE() {
         return GunPerksCategory.TEXTURE;
      }

      @NotNull
      public final RecipeType<ItemStack> getTYPE() {
         return GunPerksCategory.TYPE;
      }

      private final int getIndex(Perk perk) {
         return switch (perk.getType()) {
            case AMMO -> 0;
            case FUNCTIONAL -> 1;
            case DAMAGE -> 2;
            default -> throw new NoWhenBranchMatchedException();
         };
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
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
