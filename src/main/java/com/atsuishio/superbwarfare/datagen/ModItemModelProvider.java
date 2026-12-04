package com.atsuishio.superbwarfare.datagen;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.datagen.builder.CustomSeparateModelBuilder;
import com.atsuishio.superbwarfare.init.ModBlocks;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModPerks;
import java.util.Collection;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.renderer.block.model.BlockModel.GuiLight;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelBuilder;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.client.model.generators.ModelFile.UncheckedModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public final class ModItemModelProvider extends ItemModelProvider {
   public ModItemModelProvider(@NotNull PackOutput output, @NotNull ExistingFileHelper existingFileHelper) {
      super(output, "superbwarfare", existingFileHelper);
      Intrinsics.checkNotNullParameter(output, "output");
      Intrinsics.checkNotNullParameter(existingFileHelper, "existingFileHelper");
   }

   protected void registerModels() {
      gunItem$default(this, ModItems.AA_12, null, 2, null);
      gunItem$default(this, ModItems.AK_12, null, 2, null);
      gunItem$default(this, ModItems.AK_47, null, 2, null);
      gunItem$default(this, ModItems.BOCEK, null, 2, null);
      gunItem$default(this, ModItems.DEVOTION, null, 2, null);
      gunItem$default(this, ModItems.GLOCK_17, null, 2, null);
      this.gunItem(ModItems.GLOCK_18, "glock_17");
      gunItem$default(this, ModItems.HK_416, null, 2, null);
      gunItem$default(this, ModItems.HOMEMADE_SHOTGUN, null, 2, null);
      gunItem$default(this, ModItems.HUNTING_RIFLE, null, 2, null);
      gunItem$default(this, ModItems.INSIDIOUS, null, 2, null);
      gunItem$default(this, ModItems.JAVELIN, null, 2, null);
      gunItem$default(this, ModItems.K_98, null, 2, null);
      gunItem$default(this, ModItems.M_4, null, 2, null);
      gunItem$default(this, ModItems.M_60, null, 2, null);
      gunItem$default(this, ModItems.M_79, null, 2, null);
      gunItem$default(this, ModItems.M_1911, null, 2, null);
      gunItem$default(this, ModItems.M_870, null, 2, null);
      gunItem$default(this, ModItems.M_98B, null, 2, null);
      gunItem$default(this, ModItems.MARLIN, null, 2, null);
      gunItem$default(this, ModItems.MINIGUN, null, 2, null);
      gunItem$default(this, ModItems.MK_14, null, 2, null);
      gunItem$default(this, ModItems.MOSIN_NAGANT, null, 2, null);
      gunItem$default(this, ModItems.MP_443, null, 2, null);
      gunItem$default(this, ModItems.NTW_20, null, 2, null);
      gunItem$default(this, ModItems.QBZ_95, null, 2, null);
      gunItem$default(this, ModItems.RPG, null, 2, null);
      gunItem$default(this, ModItems.RPK, null, 2, null);
      gunItem$default(this, ModItems.SECONDARY_CATACLYSM, null, 2, null);
      gunItem$default(this, ModItems.SENTINEL, null, 2, null);
      gunItem$default(this, ModItems.SKS, null, 2, null);
      gunItem$default(this, ModItems.SVD, null, 2, null);
      gunItem$default(this, ModItems.TASER, null, 2, null);
      gunItem$default(this, ModItems.TRACHELIUM, null, 2, null);
      gunItem$default(this, ModItems.VECTOR, null, 2, null);
      gunItem$default(this, ModItems.MP_5, null, 2, null);
      gunItem$default(this, ModItems.M_2_HB, null, 2, null);
      gunItem$default(this, ModItems.QBZ_191, null, 2, null);
      gunItem$default(this, ModItems.AWM, null, 2, null);
      gunItem$default(this, ModItems.IGLA_9K38, null, 2, null);
      gunItem$default(this, ModItems.REPAIR_TOOL, null, 2, null);
      gunItem$default(this, ModItems.QL_1031, null, 2, null);
      gunItem$default(this, ModItems.SUPER_STAR_SHOOTER, null, 2, null);
      simpleItem$default(this, ModItems.VEHICLE_GUN, null, 2, null);
      simpleItem$default(this, ModItems.MORTAR_SHELL, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_SHELL_AP, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_SHELL_HE, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_SHELL_CM, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_SHELL_WP, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_SHELL_GS, null, 2, null);
      simpleItem$default(this, ModItems.JAVELIN_MISSILE, null, 2, null);
      simpleItem$default(this, ModItems.ANCIENT_CPU, null, 2, null);
      simpleItem$default(this, ModItems.PROPELLER, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_PROPELLER, null, 2, null);
      simpleItem$default(this, ModItems.MOTOR, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_MOTOR, null, 2, null);
      simpleItem$default(this, ModItems.WHEEL, null, 2, null);
      simpleItem$default(this, ModItems.TRACK, null, 2, null);
      simpleItem$default(this, ModItems.DRONE, null, 2, null);
      simpleItem$default(this, ModItems.LIGHT_ARMAMENT_MODULE, null, 2, null);
      simpleItem$default(this, ModItems.MEDIUM_ARMAMENT_MODULE, null, 2, null);
      simpleItem$default(this, ModItems.HEAVY_ARMAMENT_MODULE, null, 2, null);
      simpleItem$default(this, ModItems.TARGET_DEPLOYER, null, 2, null);
      simpleItem$default(this, ModItems.DPS_GENERATOR_DEPLOYER, null, 2, null);
      simpleItem$default(this, ModItems.MORTAR_DEPLOYER, null, 2, null);
      simpleItem$default(this, ModItems.MORTAR_BARREL, null, 2, null);
      simpleItem$default(this, ModItems.MORTAR_BASE_PLATE, null, 2, null);
      simpleItem$default(this, ModItems.MORTAR_BIPOD, null, 2, null);
      simpleItem$default(this, ModItems.SEEKER, null, 2, null);
      simpleItem$default(this, ModItems.MISSILE_ENGINE, null, 2, null);
      simpleItem$default(this, ModItems.FUSEE, null, 2, null);
      simpleItem$default(this, ModItems.PRIMER, null, 2, null);
      simpleItem$default(this, ModItems.BLU_43_MINE, null, 2, null);
      simpleItem$default(this, ModItems.AP_HEAD, null, 2, null);
      simpleItem$default(this, ModItems.HE_HEAD, null, 2, null);
      simpleItem$default(this, ModItems.CM_HEAD, null, 2, null);
      simpleItem$default(this, ModItems.GS_HEAD, null, 2, null);
      simpleItem$default(this, ModItems.CANNON_CORE, null, 2, null);
      simpleItem$default(this, ModItems.COPPER_PLATE, null, 2, null);
      simpleItem$default(this, ModItems.STEEL_INGOT, null, 2, null);
      simpleItem$default(this, ModItems.LEAD_INGOT, null, 2, null);
      simpleItem$default(this, ModItems.TUNGSTEN_INGOT, null, 2, null);
      simpleItem$default(this, ModItems.CEMENTED_CARBIDE_INGOT, null, 2, null);
      simpleItem$default(this, ModItems.HIGH_ENERGY_EXPLOSIVES, null, 2, null);
      simpleItem$default(this, ModItems.GRAIN, null, 2, null);
      simpleItem$default(this, ModItems.IRON_POWDER, null, 2, null);
      simpleItem$default(this, ModItems.TUNGSTEN_POWDER, null, 2, null);
      simpleItem$default(this, ModItems.COAL_POWDER, null, 2, null);
      simpleItem$default(this, ModItems.COAL_IRON_POWDER, null, 2, null);
      simpleItem$default(this, ModItems.RAW_CEMENTED_CARBIDE_POWDER, null, 2, null);
      simpleItem$default(this, ModItems.GALENA, null, 2, null);
      simpleItem$default(this, ModItems.SCHEELITE, null, 2, null);
      simpleItem$default(this, ModItems.DOG_TAG, null, 2, null);
      simpleItem$default(this, ModItems.IFF, null, 2, null);
      simpleItem$default(this, ModItems.TRANSCRIPT, null, 2, null);
      simpleItem$default(this, ModItems.RAW_SILVER, null, 2, null);
      simpleItem$default(this, ModItems.SILVER_INGOT, null, 2, null);
      this.handheldItem(ModItems.BEAST);
      this.handheldItem(ModItems.CROWBAR);
      this.handheldItem(ModItems.DEFUSER);
      simpleItem$default(this, ModItems.FIRING_PARAMETERS, null, 2, null);
      simpleItem$default(this, ModItems.HANDGUN_AMMO, null, 2, null);
      simpleItem$default(this, ModItems.RIFLE_AMMO, null, 2, null);
      simpleItem$default(this, ModItems.SNIPER_AMMO, null, 2, null);
      simpleItem$default(this, ModItems.SHOTGUN_AMMO, null, 2, null);
      simpleItem$default(this, ModItems.HEAVY_AMMO, null, 2, null);
      simpleItem$default(this, ModItems.SMALL_ROCKET, null, 2, null);
      simpleItem$default(this, ModItems.MEDIUM_ROCKET_AP, null, 2, null);
      simpleItem$default(this, ModItems.MEDIUM_ROCKET_HE, null, 2, null);
      simpleItem$default(this, ModItems.MEDIUM_ROCKET_CM, null, 2, null);
      simpleItem$default(this, ModItems.MEDIUM_ANTI_GROUND_MISSILE, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_ANTI_GROUND_MISSILE, null, 2, null);
      simpleItem$default(this, ModItems.SMALL_SHELL_AP, null, 2, null);
      simpleItem$default(this, ModItems.SMALL_SHELL_HE, null, 2, null);
      simpleItem$default(this, ModItems.SMALL_SHELL_GS, null, 2, null);
      simpleItem$default(this, ModItems.SMALL_SHELL_AA, null, 2, null);
      simpleItem$default(this, ModItems.SWARM_DRONE, null, 2, null);
      simpleItem$default(this, ModItems.SMALL_AERIAL_BOMB, null, 2, null);
      simpleItem$default(this, ModItems.MEDIUM_AERIAL_BOMB, null, 2, null);
      simpleItem$default(this, ModItems.SMALL_BATTERY_PACK, null, 2, null);
      simpleItem$default(this, ModItems.MEDIUM_BATTERY_PACK, null, 2, null);
      simpleItem$default(this, ModItems.LARGE_BATTERY_PACK, null, 2, null);
      simpleItem$default(this, ModItems.MEDICAL_KIT, null, 2, null);
      simpleItem$default(this, ModItems.PARACHUTE, null, 2, null);
      simpleItem$default(this, ModItems.THERMAL_IMAGING_GOGGLES, null, 2, null);
      simpleItem$default(this, ModItems.VEHICLE_DAMAGE_ANALYZER, null, 2, null);
      simpleItem$default(this, ModItems.MEDIUM_ANTI_AIR_MISSILE, null, 2, null);
      simpleItem$default(this, ModItems.LASER_UNIT, null, 2, null);
      simpleItem$default(this, ModItems.TOW_DEPLOYER, null, 2, null);
      simpleItem$default(this, ModItems.VEHICLE_RESET_KIT, null, 2, null);
      this.handheldItem(ModItems.RPG_ROCKET_STANDARD);
      this.handheldItem(ModItems.RPG_ROCKET_TBG);
      simpleItem$default(this, ModItems.MORTAR_SHELL_WP, null, 2, null);
      simpleItem$default(this, ModItems.WP_HEAD, null, 2, null);
      simpleItem$default(this, ModItems.TUNGSTEN_ROD, null, 2, null);
      simpleItem$default(this, ModItems.GRENADE_40MM, null, 2, null);
      this.simpleMaterials(ModItems.IRON_MATERIALS);
      this.simpleMaterials(ModItems.STEEL_MATERIALS);
      this.simpleMaterials(ModItems.CEMENTED_CARBIDE_MATERIALS);
      this.simpleMaterials(ModItems.NETHERITE_MATERIALS);
      this.simpleMaterials(ModItems.CRYSTAL_MATERIALS);
      simpleItem$default(this, ModItems.COMMON_MATERIAL_PACK, null, 2, null);
      simpleItem$default(this, ModItems.RARE_MATERIAL_PACK, null, 2, null);
      simpleItem$default(this, ModItems.EPIC_MATERIAL_PACK, null, 2, null);
      simpleItem$default(this, ModItems.LEGENDARY_MATERIAL_PACK, null, 2, null);
      simpleItem$default(this, ModItems.SUPERB_MATERIAL_PACK, null, 2, null);
      simpleItem$default(this, ModItems.VIRTUAL_MATERIAL_PACK, null, 2, null);
      simpleItem$default(this, ModItems.DATA_CHIP_SUBSTRATE, null, 2, null);
      simpleItem$default(this, ModItems.COMMON_BLUEPRINT_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.RARE_BLUEPRINT_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.EPIC_BLUEPRINT_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.LEGENDARY_BLUEPRINT_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.SUPERB_BLUEPRINT_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.VIRTUAL_BLUEPRINT_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.AMMO_PERK_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.FUNCTIONAL_PERK_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.DAMAGE_PERK_DATA_CHIP, null, 2, null);
      simpleItem$default(this, ModItems.DIRECTIONAL_RESEARCH_MODULE, null, 2, null);
      simpleItem$default(this, ModItems.ENLARGEMENT_RESEARCH_MODULE, null, 2, null);
      simpleItem$default(this, ModItems.EFFECTIVE_RESEARCH_MODULE, null, 2, null);
      simpleItem$default(this, ModItems.BOOST_RESEARCH_MODULE, null, 2, null);
      simpleItem$default(this, ModItems.SHORTCUT_PACK, null, 2, null);
      simpleItem$default(this, ModItems.EMPTY_PERK, null, 2, null);
      Collection var10000 = ModPerks.AMMO_PERKS.getEntries();
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntries(...)");
      Iterable $this$forEach$iv = var10000;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         RegistryObject it = (RegistryObject)element$iv;
         int $i$a$_forEach_ModItemModelProvider$registerModels$1 = 0;
         Object var10001 = ModItems.PERK_ITEMS.get(it);
         Intrinsics.checkNotNull(var10001);
         simpleItem$default(this, (RegistryObject)var10001, null, 2, null);
      }

      var10000 = ModPerks.FUNC_PERKS.getEntries();
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntries(...)");
      $this$forEach$iv = var10000;
      $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         RegistryObject it = (RegistryObject)element$iv;
         int $i$a$_forEach_ModItemModelProvider$registerModels$2 = 0;
         Object var21 = ModItems.PERK_ITEMS.get(it);
         Intrinsics.checkNotNull(var21);
         simpleItem$default(this, (RegistryObject)var21, null, 2, null);
      }

      var10000 = ModPerks.DAMAGE_PERKS.getEntries();
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntries(...)");
      $this$forEach$iv = var10000;
      $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         RegistryObject it = (RegistryObject)element$iv;
         int $i$a$_forEach_ModItemModelProvider$registerModels$3 = 0;
         Object var22 = ModItems.PERK_ITEMS.get(it);
         Intrinsics.checkNotNull(var22);
         simpleItem$default(this, (RegistryObject)var22, null, 2, null);
      }

      simpleItem$default(this, ModItems.RU_HELMET_6B47, null, 2, null);
      simpleItem$default(this, ModItems.RU_CHEST_6B43, null, 2, null);
      simpleItem$default(this, ModItems.US_HELMET_PASGT, null, 2, null);
      simpleItem$default(this, ModItems.US_CHEST_IOTV, null, 2, null);
      simpleItem$default(this, ModItems.GE_HELMET_M_35, null, 2, null);
      this.gunBlueprintItem(ModItems.TRACHELIUM_BLUEPRINT);
      this.gunBlueprintItem(ModItems.GLOCK_17_BLUEPRINT);
      this.gunBlueprintItem(ModItems.GLOCK_18_BLUEPRINT);
      this.gunBlueprintItem(ModItems.MP_443_BLUEPRINT);
      this.gunBlueprintItem(ModItems.HUNTING_RIFLE_BLUEPRINT);
      this.gunBlueprintItem(ModItems.M_79_BLUEPRINT);
      this.gunBlueprintItem(ModItems.RPG_BLUEPRINT);
      this.gunBlueprintItem(ModItems.BOCEK_BLUEPRINT);
      this.gunBlueprintItem(ModItems.M_4_BLUEPRINT);
      this.gunBlueprintItem(ModItems.AA_12_BLUEPRINT);
      this.gunBlueprintItem(ModItems.HK_416_BLUEPRINT);
      this.gunBlueprintItem(ModItems.RPK_BLUEPRINT);
      this.gunBlueprintItem(ModItems.SKS_BLUEPRINT);
      this.gunBlueprintItem(ModItems.NTW_20_BLUEPRINT);
      this.gunBlueprintItem(ModItems.VECTOR_BLUEPRINT);
      this.gunBlueprintItem(ModItems.MINIGUN_BLUEPRINT);
      this.gunBlueprintItem(ModItems.MK_14_BLUEPRINT);
      this.gunBlueprintItem(ModItems.SENTINEL_BLUEPRINT);
      this.gunBlueprintItem(ModItems.M_60_BLUEPRINT);
      this.gunBlueprintItem(ModItems.SVD_BLUEPRINT);
      this.gunBlueprintItem(ModItems.MARLIN_BLUEPRINT);
      this.gunBlueprintItem(ModItems.M_870_BLUEPRINT);
      this.gunBlueprintItem(ModItems.AWM_BLUEPRINT);
      this.gunBlueprintItem(ModItems.M_98B_BLUEPRINT);
      this.gunBlueprintItem(ModItems.AK_12_BLUEPRINT);
      this.gunBlueprintItem(ModItems.AK_47_BLUEPRINT);
      this.gunBlueprintItem(ModItems.DEVOTION_BLUEPRINT);
      this.gunBlueprintItem(ModItems.TASER_BLUEPRINT);
      this.gunBlueprintItem(ModItems.M_1911_BLUEPRINT);
      this.gunBlueprintItem(ModItems.QBZ_95_BLUEPRINT);
      this.gunBlueprintItem(ModItems.K_98_BLUEPRINT);
      this.gunBlueprintItem(ModItems.MOSIN_NAGANT_BLUEPRINT);
      this.gunBlueprintItem(ModItems.JAVELIN_BLUEPRINT);
      this.cannonBlueprintItem(ModItems.MK_42_BLUEPRINT);
      this.cannonBlueprintItem(ModItems.MLE_1934_BLUEPRINT);
      this.cannonBlueprintItem(ModItems.ANNIHILATOR_BLUEPRINT);
      this.cannonBlueprintItem(ModItems.HPJ_11_BLUEPRINT);
      this.cannonBlueprintItem(ModItems.BL_132_BLUEPRINT);
      this.gunBlueprintItem(ModItems.M_2_HB_BLUEPRINT);
      this.gunBlueprintItem(ModItems.SECONDARY_CATACLYSM_BLUEPRINT);
      this.gunBlueprintItem(ModItems.INSIDIOUS_BLUEPRINT);
      this.gunBlueprintItem(ModItems.MP_5_BLUEPRINT);
      this.gunBlueprintItem(ModItems.QBZ_191_BLUEPRINT);
      this.gunBlueprintItem(ModItems.IGLA_BLUEPRINT);
      this.gunBlueprintItem(ModItems.QL_1031_BLUEPRINT);
      this.gunBlueprintItem(ModItems.SUPER_STAR_SHOOTER_BLUEPRINT);
      this.evenSimplerBlockItem(ModBlocks.BARBED_WIRE);
      this.evenSimplerBlockItem(ModBlocks.JUMP_PAD);
      this.evenSimplerBlockItem(ModBlocks.REFORGING_TABLE);
      this.evenSimplerBlockItem(ModBlocks.CHARGING_STATION);
      this.evenSimplerBlockItem(ModBlocks.CREATIVE_CHARGING_STATION);
      this.evenSimplerBlockItem(ModBlocks.VEHICLE_DEPLOYER);
      this.evenSimplerBlockItem(ModBlocks.AIRCRAFT_CATAPULT);
      this.evenSimplerBlockItem(ModBlocks.SUPERB_ITEM_INTERFACE);
      this.evenSimplerBlockItem(ModBlocks.CREATIVE_SUPERB_ITEM_INTERFACE);
      this.evenSimplerBlockItem(ModBlocks.BIOGAS_GENERATOR);
      simpleItem$default(this, ModItems.FUMO_25, null, 2, null);
   }

   private final void simpleMaterials(ModItems.Materials materials) {
      simpleItem$default(this, materials.action(), null, 2, null);
      simpleItem$default(this, materials.barrel(), null, 2, null);
      simpleItem$default(this, materials.trigger(), null, 2, null);
      simpleItem$default(this, materials.spring(), null, 2, null);
   }

   private final ItemModelBuilder simpleItem(RegistryObject<Item> item, String location) {
      ModelBuilder var10000 = ((ItemModelBuilder)this.withExistingParent(item.getId().getPath(), new ResourceLocation("item/generated")))
         .texture("layer0", Mod.Companion.loc("item/" + location + item.getId().getPath()));
      Intrinsics.checkNotNullExpressionValue(var10000, "texture(...)");
      return (ItemModelBuilder)var10000;
   }

   // $VF: synthetic method
   static ItemModelBuilder simpleItem$default(ModItemModelProvider var0, RegistryObject var1, String var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = "";
      }

      return var0.simpleItem(var1, var2);
   }

   private final ItemModelBuilder simpleItem(RegistryObject<Item> item, String location, String renderType) {
      ModelBuilder var10000 = ((ItemModelBuilder)((ItemModelBuilder)this.withExistingParent(item.getId().getPath(), new ResourceLocation("item/generated")))
            .texture("layer0", Mod.Companion.loc("item/" + location + item.getId().getPath())))
         .renderType(renderType);
      Intrinsics.checkNotNullExpressionValue(var10000, "renderType(...)");
      return (ItemModelBuilder)var10000;
   }

   public final void evenSimplerBlockItem(@NotNull RegistryObject<Block> block) {
      Intrinsics.checkNotNullParameter(block, "block");
      ResourceLocation var10001 = ForgeRegistries.BLOCKS.getKey(block.get());
      Intrinsics.checkNotNull(var10001);
      String var2 = "superbwarfare:" + var10001.getPath();
      ResourceLocation var10003 = ForgeRegistries.BLOCKS.getKey(block.get());
      Intrinsics.checkNotNull(var10003);
      this.withExistingParent(var2, this.modLoc("block/" + var10003.getPath()));
   }

   private final ItemModelBuilder gunBlueprintItem(RegistryObject<Item> item) {
      ModelBuilder var10000 = ((ItemModelBuilder)this.withExistingParent(item.getId().getPath(), new ResourceLocation("item/generated")))
         .texture("layer0", Mod.Companion.loc("item/gun_blueprint"));
      Intrinsics.checkNotNullExpressionValue(var10000, "texture(...)");
      return (ItemModelBuilder)var10000;
   }

   private final ItemModelBuilder cannonBlueprintItem(RegistryObject<Item> item) {
      ModelBuilder var10000 = ((ItemModelBuilder)this.withExistingParent(item.getId().getPath(), new ResourceLocation("item/generated")))
         .texture("layer0", Mod.Companion.loc("item/cannon_blueprint"));
      Intrinsics.checkNotNullExpressionValue(var10000, "texture(...)");
      return (ItemModelBuilder)var10000;
   }

   private final ItemModelBuilder handheldItem(RegistryObject<Item> item) {
      ModelBuilder var10000 = ((ItemModelBuilder)this.withExistingParent(item.getId().getPath(), new ResourceLocation("item/handheld")))
         .texture("layer0", Mod.Companion.loc("item/" + item.getId().getPath()));
      Intrinsics.checkNotNullExpressionValue(var10000, "texture(...)");
      return (ItemModelBuilder)var10000;
   }

   private final ItemModelBuilder gunIcon(RegistryObject<Item> item, String name) {
      ModelBuilder var10000 = ((ItemModelBuilder)this.withExistingParent(item.getId().getPath() + "_icon", new ResourceLocation("item/generated")))
         .texture("layer0", Mod.Companion.loc("item/" + name + "_icon"));
      Intrinsics.checkNotNullExpressionValue(var10000, "texture(...)");
      return (ItemModelBuilder)var10000;
   }

   private final ItemModelBuilder gunBase(RegistryObject<Item> item, String name) {
      ModelBuilder var10000 = ((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(item.getId().getPath() + "_base"))
            .parent((ModelFile)(new UncheckedModelFile(this.modLoc("displaysettings/" + name + ".item")))))
         .texture("layer0", Mod.Companion.loc("item/" + name));
      Intrinsics.checkNotNullExpressionValue(var10000, "texture(...)");
      return (ItemModelBuilder)var10000;
   }

   private final ItemModelBuilder customSeparatedGunModel(RegistryObject<Item> item, String name) {
      String var10000 = this.modLoc("item/" + name + "_base").toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      String base = var10000;
      var10000 = this.modLoc("item/" + name + "_icon").toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      String icon = var10000;
      CustomSeparateModelBuilder var7 = ((CustomSeparateModelBuilder)((ItemModelBuilder)((ItemModelBuilder)this.getBuilder(item.getId().getPath()))
               .guiLight(GuiLight.FRONT))
            .customLoader(ModItemModelProvider::customSeparatedGunModel$lambda$3))
         .base(base)
         .perspective(ItemDisplayContext.GUI, icon);
      ResourceLocation var10002 = this.modLoc("item/" + name + "_icon");
      Intrinsics.checkNotNullExpressionValue(var10002, "modLoc(...)");
      ModelBuilder var5 = var7.texture("particle", var10002).end();
      Intrinsics.checkNotNullExpressionValue(var5, "end(...)");
      return (ItemModelBuilder)var5;
   }

   @JvmOverloads
   public final void gunItem(@NotNull RegistryObject<Item> item, @NotNull String name) {
      Intrinsics.checkNotNullParameter(item, "item");
      Intrinsics.checkNotNullParameter(name, "name");
      this.gunIcon(item, name);
      this.gunBase(item, name);
      this.customSeparatedGunModel(item, name);
   }

   // $VF: synthetic method
   public static void gunItem$default(ModItemModelProvider var0, RegistryObject var1, String var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = var1.getId().getPath();
      }

      var0.gunItem(var1, var2);
   }

   @JvmOverloads
   public final void gunItem(@NotNull RegistryObject<Item> item) {
      Intrinsics.checkNotNullParameter(item, "item");
      gunItem$default(this, item, null, 2, null);
   }

   private static final CustomSeparateModelBuilder customSeparatedGunModel$lambda$3(ItemModelBuilder parent, ExistingFileHelper existingFileHelper) {
      CustomSeparateModelBuilder.Companion var10000 = CustomSeparateModelBuilder.Companion;
      Intrinsics.checkNotNull(parent);
      ModelBuilder var10001 = (ModelBuilder)parent;
      Intrinsics.checkNotNull(existingFileHelper);
      return var10000.begin(var10001, existingFileHelper);
   }
}
