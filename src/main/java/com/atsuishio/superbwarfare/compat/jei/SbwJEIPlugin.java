package com.atsuishio.superbwarfare.compat.jei;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.screens.BlueprintResearchTableScreen;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModRecipes;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.List;
import java.util.Optional;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
public final class SbwJEIPlugin implements IModPlugin {
   @NotNull
   public static final SbwJEIPlugin.Companion Companion = new SbwJEIPlugin.Companion(null);
   @Nullable
   private static IJeiRuntime jeiRuntime;

   @NotNull
   public ResourceLocation getPluginUid() {
      return Mod.Companion.loc("jei_plugin");
   }

   public void onRuntimeAvailable(@NotNull IJeiRuntime jeiRuntime) {
      Intrinsics.checkNotNullParameter(jeiRuntime, "jeiRuntime");
      SbwJEIPlugin.jeiRuntime = jeiRuntime;
   }

   public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
      Intrinsics.checkNotNullParameter(registration, "registration");
      IRecipeCategory[] var2 = new IRecipeCategory[1];
      IGuiHelper var10005 = registration.getJeiHelpers().getGuiHelper();
      Intrinsics.checkNotNullExpressionValue(var10005, "getGuiHelper(...)");
      var2[0] = new GunPerksCategory(var10005);
      registration.addRecipeCategories(var2);
      var2 = new IRecipeCategory[1];
      var10005 = registration.getJeiHelpers().getGuiHelper();
      Intrinsics.checkNotNullExpressionValue(var10005, "getGuiHelper(...)");
      var2[0] = new VehicleAssemblingCategory(var10005);
      registration.addRecipeCategories(var2);
      var2 = new IRecipeCategory[1];
      var10005 = registration.getJeiHelpers().getGuiHelper();
      Intrinsics.checkNotNullExpressionValue(var10005, "getGuiHelper(...)");
      var2[0] = new ResearchingCategory(var10005);
      registration.addRecipeCategories(var2);
   }

   public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
      Intrinsics.checkNotNullParameter(registration, "registration");
      ItemStack var10001 = new ItemStack((ItemLike)ModItems.REFORGING_TABLE.get());
      RecipeType[] var2 = new RecipeType[]{GunPerksCategory.Companion.getTYPE()};
      registration.addRecipeCatalyst(var10001, var2);
      var10001 = new ItemStack((ItemLike)ModItems.VEHICLE_ASSEMBLING_TABLE.get());
      var2 = new RecipeType[]{VehicleAssemblingCategory.Companion.getTYPE()};
      registration.addRecipeCatalyst(var10001, var2);
      var10001 = new ItemStack((ItemLike)ModItems.BLUEPRINT_RESEARCH_TABLE.get());
      var2 = new RecipeType[]{ResearchingCategory.Companion.getTYPE()};
      registration.addRecipeCatalyst(var10001, var2);
   }

   public void registerRecipes(@NotNull IRecipeRegistration registration) {
      Intrinsics.checkNotNullParameter(registration, "registration");
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      if (var10000 != null) {
         ClientLevel level = var10000;
         RecipeManager recipeManager = level.getRecipeManager();
         List guns = ForgeRegistries.ITEMS
            .getValues()
            .stream()
            .filter(_a0 -> SbwJEIPlugin.registerRecipes$lambda$0((Item)_a0))
            .map(_a0 -> SbwJEIPlugin.registerRecipes$lambda$2((Item)_a0))
            .toList();
         registration.addRecipes(GunPerksCategory.Companion.getTYPE(), guns);
         registration.addRecipes(
            VehicleAssemblingCategory.Companion.getTYPE(),
            recipeManager.getAllRecipesFor((net.minecraft.world.item.crafting.RecipeType)ModRecipes.VEHICLE_ASSEMBLING_TYPE.get())
         );
         registration.addRecipes(
            ResearchingCategory.Companion.getTYPE(),
            recipeManager.getAllRecipesFor((net.minecraft.world.item.crafting.RecipeType)ModRecipes.RESEARCHING_TYPE.get())
         );
         ItemStack var10001 = new ItemStack((ItemLike)ModItems.ANCIENT_CPU.get());
         Component[] specialCraftingRecipes = new Component[]{Component.translatable("jei.superbwarfare.ancient_cpu")};
         registration.addItemStackInfo(var10001, specialCraftingRecipes);
         var10001 = new ItemStack((ItemLike)ModItems.CHARGING_STATION.get());
         specialCraftingRecipes = new Component[]{Component.translatable("jei.superbwarfare.charging_station")};
         registration.addItemStackInfo(var10001, specialCraftingRecipes);
         List specialCraftingRecipesx = PotionMortarShellRecipeMaker.INSTANCE.createRecipes();
         registration.addRecipes(RecipeTypes.CRAFTING, specialCraftingRecipesx);
      }
   }

   public void registerItemSubtypes(@NotNull ISubtypeRegistration registration) {
      Intrinsics.checkNotNullParameter(registration, "registration");
      registration.registerSubtypeInterpreter((Item)ModItems.CONTAINER.get(), SbwJEIPlugin::registerItemSubtypes$lambda$4);
      registration.registerSubtypeInterpreter((Item)ModItems.POTION_MORTAR_SHELL.get(), SbwJEIPlugin::registerItemSubtypes$lambda$5);
      registration.registerSubtypeInterpreter((Item)ModItems.C4_BOMB.get(), SbwJEIPlugin::registerItemSubtypes$lambda$6);
   }

   public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
      Intrinsics.checkNotNullParameter(registration, "registration");
      RecipeType[] var2 = new RecipeType[]{ResearchingCategory.Companion.getTYPE()};
      registration.addRecipeClickArea(BlueprintResearchTableScreen.class, 64, 23, 48, 12, var2);
   }

   private static final boolean registerRecipes$lambda$0(Item it) {
      return it instanceof GunItem;
   }

   private static final boolean registerRecipes$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final ItemStack registerRecipes$lambda$2(Item obj) {
      return obj.getDefaultInstance();
   }

   private static final ItemStack registerRecipes$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (ItemStack)$tmp0.invoke(p0);
   }

   private static final String registerItemSubtypes$lambda$4(ItemStack ingredient, UidContext var1) {
      if (ingredient.getTag() == null) {
         return "";
      } else {
         CompoundTag var10000 = ingredient.getTag();
         Intrinsics.checkNotNull(var10000);
         return var10000.getCompound("BlockEntityTag").getString("EntityType");
      }
   }

   private static final String registerItemSubtypes$lambda$5(ItemStack stack, UidContext var1) {
      if (!stack.hasTag()) {
         return "";
      } else {
         Potion potionType = PotionUtils.getPotion(stack);
         String potionTypeString = potionType.getName("");
         StringBuilder stringBuilder = new StringBuilder(potionTypeString);

         for (MobEffectInstance effect : PotionUtils.getMobEffects(stack)) {
            stringBuilder.append(";").append(effect);
         }

         return stringBuilder.toString();
      }
   }

   private static final String registerItemSubtypes$lambda$6(ItemStack ingredient, UidContext var1) {
      if (ingredient.getTag() == null) {
         return "";
      } else {
         CompoundTag var10000 = ingredient.getTag();
         Intrinsics.checkNotNull(var10000);
         return String.valueOf(var10000.getBoolean("Control"));
      }
   }

   @JvmStatic
   public static final boolean showRecipes(@NotNull ItemStack itemStack) {
      return Companion.showRecipes(itemStack);
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final Optional<IJeiRuntime> getJeiRuntime() {
         Optional var10000 = Optional.ofNullable(SbwJEIPlugin.jeiRuntime);
         Intrinsics.checkNotNullExpressionValue(var10000, "ofNullable(...)");
         return var10000;
      }

      @JvmStatic
      public final boolean showRecipes(@NotNull ItemStack itemStack) {
         Intrinsics.checkNotNullParameter(itemStack, "itemStack");
         boolean[] var3 = new boolean[]{false};
         this.getJeiRuntime().ifPresent(_a0 -> SbwJEIPlugin.Companion.showRecipes$lambda$2(itemStack, result, (IJeiRuntime)_a0));
         return var3[0];
      }

      private static final Unit showRecipes$lambda$2$lambda$0(IJeiRuntime $jeiRuntime, ItemStack $itemStack, boolean[] $result, IIngredientType type) {
         Intrinsics.checkNotNullParameter($jeiRuntime, "$jeiRuntime");
         Intrinsics.checkNotNullParameter($itemStack, "$itemStack");
         Intrinsics.checkNotNullParameter($result, "$result");
         Intrinsics.checkNotNullParameter(type, "type");
         $jeiRuntime.getRecipesGui().show($jeiRuntime.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, type, $itemStack));
         $result[0] = true;
         return Unit.INSTANCE;
      }

      private static final void showRecipes$lambda$2$lambda$1(Function1 $tmp0, Object p0) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         $tmp0.invoke(p0);
      }

      private static final Unit showRecipes$lambda$2(ItemStack $itemStack, boolean[] $result, IJeiRuntime jeiRuntime) {
         Intrinsics.checkNotNullParameter($itemStack, "$itemStack");
         Intrinsics.checkNotNullParameter($result, "$result");
         Intrinsics.checkNotNullParameter(jeiRuntime, "jeiRuntime");
         jeiRuntime.getIngredientManager().getIngredientTypeChecked($itemStack).ifPresent(_a0 -> SbwJEIPlugin.Companion.showRecipes$lambda$2$lambda$0(jeiRuntime, itemStack, result, (IIngredientType)_a0));
         return Unit.INSTANCE;
      }

      private static final void showRecipes$lambda$3(Function1 $tmp0, Object p0) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         $tmp0.invoke(p0);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
