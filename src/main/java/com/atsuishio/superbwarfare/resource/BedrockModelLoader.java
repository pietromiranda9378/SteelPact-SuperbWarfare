package com.atsuishio.superbwarfare.resource;

import com.atsuishio.superbwarfare.Mod;
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.model.BedrockArmorModel;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.model.BedrockModel;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.GsonUtil;
import com.github.mcmodderanchor.simplebedrockmodel.v1.event.RegisterBedrockAnimationEvent;
import com.github.mcmodderanchor.simplebedrockmodel.v1.event.RegisterBedrockModelEvent;
import com.github.mcmodderanchor.simplebedrockmodel.v1.event.RegisterBedrockModelReloadListenerEvent;
import com.github.mcmodderanchor.simplebedrockmodel.v1.resource.BedrockAnimationResourceSet;
import com.github.mcmodderanchor.simplebedrockmodel.v1.resource.BedrockModelResourceSet;
import com.github.mcmodderanchor.simplebedrockmodel.v1.resource.RawResourceLoader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD)
public final class BedrockModelLoader {
   @NotNull
   public static final BedrockModelLoader INSTANCE = new BedrockModelLoader();
   @NotNull
   private static final List<ResourceLocation> COMMON_MODELS = new ArrayList<>();
   @NotNull
   private static final HashMap<ResourceLocation, ResourceLocation> COMMON_MODELS_AND_ANIMATIONS = new HashMap<>();
   @NotNull
   private static final List<ResourceLocation> ARMOR_MODELS = new ArrayList<>();
   @NotNull
   private static final HashMap<ResourceLocation, BedrockArmorModel> ARMOR_MODELS_POJO = new HashMap<>();
   @NotNull
   private static final Pair<ResourceLocation, ResourceLocation> SENPAI_MA = INSTANCE.registerCommonModelAndAnimation("entity/senpai");
   @NotNull
   private static final Pair<ResourceLocation, ResourceLocation> TARGET_MA = INSTANCE.registerCommonModelAndAnimation("entity/target");
   @NotNull
   private static final Pair<ResourceLocation, ResourceLocation> DPS_GENERATOR_MA = INSTANCE.registerCommonModelAndAnimation("entity/dps_generator");
   @NotNull
   private static final Pair<ResourceLocation, ResourceLocation> MK_82_MA = INSTANCE.registerCommonModelAndAnimation("projectile/mk_82");
   @NotNull
   private static final Pair<ResourceLocation, ResourceLocation> SWARM_DRONE_MA = INSTANCE.registerCommonModelAndAnimation("projectile/swarm_drone");
   @NotNull
   private static final Pair<ResourceLocation, ResourceLocation> PTKM_1R_MA = INSTANCE.registerCommonModelAndAnimation("projectile/ptkm_1r");
   @NotNull
   private static final ResourceLocation GE_HELMET_M_35_MODEL = INSTANCE.registerArmorModel("armor/ge_helmet_m_35");
   @NotNull
   private static final ResourceLocation RU_CHEST_6B43_MODEL = INSTANCE.registerArmorModel("armor/ru_chest_6b43");
   @NotNull
   private static final ResourceLocation RU_HELMET_6B47_MODEL = INSTANCE.registerArmorModel("armor/ru_helmet_6b47");
   @NotNull
   private static final ResourceLocation US_CHEST_IOTV_MODEL = INSTANCE.registerArmorModel("armor/us_chest_iotv");
   @NotNull
   private static final ResourceLocation US_HELMET_PASGT_MODEL = INSTANCE.registerArmorModel("armor/us_helmet_pasgt");
   @NotNull
   private static final ResourceLocation STEEL_COIL_MODEL = INSTANCE.registerCommonModel("entity/steel_coil");
   @NotNull
   private static final ResourceLocation PROJECTILE_MODEL = INSTANCE.registerCommonModel("projectile/projectile");
   @NotNull
   private static final ResourceLocation HAND_GRENADE_MODEL = INSTANCE.registerCommonModel("projectile/hand_grenade");
   @NotNull
   private static final ResourceLocation RGO_GRENADE_MODEL = INSTANCE.registerCommonModel("projectile/rgo_grenade");
   @NotNull
   private static final ResourceLocation M18_SMOKE_GRENADE_MODEL = INSTANCE.registerCommonModel("projectile/m18_smoke_grenade");
   @NotNull
   private static final ResourceLocation SC_50_MODEL = INSTANCE.registerCommonModel("projectile/sc_50");
   @NotNull
   private static final ResourceLocation SC_250_MODEL = INSTANCE.registerCommonModel("projectile/sc_250");
   @NotNull
   private static final ResourceLocation SMALL_CANNON_SHELL_MODEL = INSTANCE.registerCommonModel("projectile/small_cannon_shell");
   @NotNull
   private static final ResourceLocation PTKM_PROJECTILE_MODEL = INSTANCE.registerCommonModel("projectile/ptkm_projectile");
   @NotNull
   private static final ResourceLocation AGM_65_MODEL = INSTANCE.registerCommonModel("projectile/agm_65");
   @NotNull
   private static final ResourceLocation GUN_GRENADE_MODEL = INSTANCE.registerCommonModel("projectile/gun_grenade");
   @NotNull
   private static final ResourceLocation CANNON_SHELL_MODEL = INSTANCE.registerCommonModel("projectile/cannon_shell");
   @NotNull
   private static final ResourceLocation RPG_ROCKET_STANDARD_MODEL = INSTANCE.registerCommonModel("projectile/rpg_rocket_standard");
   @NotNull
   private static final ResourceLocation RPG_ROCKET_TBG_MODEL = INSTANCE.registerCommonModel("projectile/rpg_rocket_tbg");
   @NotNull
   private static final ResourceLocation IGLA_9K38_MISSILE_MODEL = INSTANCE.registerCommonModel("projectile/igla_9k38_missile");
   @NotNull
   private static final ResourceLocation RU_9M336_MISSILE_MODEL = INSTANCE.registerCommonModel("projectile/ru_9m336_missile");
   @NotNull
   private static final ResourceLocation WIRE_GUIDE_MISSILE_MODEL = INSTANCE.registerCommonModel("projectile/wire_guide_missile");
   @NotNull
   private static final ResourceLocation KH_39_MODEL = INSTANCE.registerCommonModel("projectile/kh_39");
   @NotNull
   private static final ResourceLocation JAVELIN_MISSILE_MODEL = INSTANCE.registerCommonModel("projectile/javelin_missile");
   @NotNull
   private static final ResourceLocation SMALL_ROCKET_MODEL = INSTANCE.registerCommonModel("projectile/small_rocket");
   @NotNull
   private static final ResourceLocation MEDIUM_ROCKET_MODEL = INSTANCE.registerCommonModel("projectile/medium_rocket");
   @NotNull
   private static final ResourceLocation MORTAR_SHELL_MODEL = INSTANCE.registerCommonModel("projectile/mortar_shell");
   @NotNull
   private static final ResourceLocation TASER_BULLET_MODEL = INSTANCE.registerCommonModel("projectile/taser_bullet");
   @NotNull
   private static final ResourceLocation CLAYMORE_MODEL = INSTANCE.registerCommonModel("projectile/claymore");
   @NotNull
   private static final ResourceLocation MEDICAL_KIT_MODEL = INSTANCE.registerCommonModel("projectile/medical_kit");
   @NotNull
   private static final ResourceLocation BLU_43_MODEL = INSTANCE.registerCommonModel("projectile/blu_43");
   @NotNull
   private static final ResourceLocation C4_MODEL = INSTANCE.registerCommonModel("projectile/c4");
   @NotNull
   private static final ResourceLocation TM_62_MODEL = INSTANCE.registerCommonModel("projectile/tm_62");
   @NotNull
   private static final ResourceLocation EDD_MODEL = INSTANCE.registerCommonModel("projectile/edd");
   @NotNull
   private static final ResourceLocation BLUEPRINT_RESEARCH_TABLE_MODEL = INSTANCE.registerCommonModel("block/blueprint_research_table");
   @NotNull
   private static final ResourceLocation FUMO_25_MODEL = INSTANCE.registerCommonModel("block/fumo_25");
   @NotNull
   private static final RawResourceLoader COMMON_LOADER = new RawResourceLoader() {
      public <T> T load(InputStream inputStream, Class<T> clazz) {
         Intrinsics.checkNotNullParameter(inputStream, "inputStream");
         Intrinsics.checkNotNullParameter(clazz, "clazz");

         try (var reader = new InputStreamReader(inputStream)) {
            return (T)GsonUtil.CLIENT_GSON.fromJson(reader, clazz);
         } catch (IOException var13) {
            throw new RuntimeException(var13);
         }
      }
   };

   private BedrockModelLoader() {
   }

   @NotNull
   public final Pair<ResourceLocation, ResourceLocation> getSENPAI_MA() {
      return SENPAI_MA;
   }

   @NotNull
   public final Pair<ResourceLocation, ResourceLocation> getTARGET_MA() {
      return TARGET_MA;
   }

   @NotNull
   public final Pair<ResourceLocation, ResourceLocation> getDPS_GENERATOR_MA() {
      return DPS_GENERATOR_MA;
   }

   @NotNull
   public final Pair<ResourceLocation, ResourceLocation> getMK_82_MA() {
      return MK_82_MA;
   }

   @NotNull
   public final Pair<ResourceLocation, ResourceLocation> getSWARM_DRONE_MA() {
      return SWARM_DRONE_MA;
   }

   @NotNull
   public final Pair<ResourceLocation, ResourceLocation> getPTKM_1R_MA() {
      return PTKM_1R_MA;
   }

   @NotNull
   public final ResourceLocation getGE_HELMET_M_35_MODEL() {
      return GE_HELMET_M_35_MODEL;
   }

   @NotNull
   public final ResourceLocation getRU_CHEST_6B43_MODEL() {
      return RU_CHEST_6B43_MODEL;
   }

   @NotNull
   public final ResourceLocation getRU_HELMET_6B47_MODEL() {
      return RU_HELMET_6B47_MODEL;
   }

   @NotNull
   public final ResourceLocation getUS_CHEST_IOTV_MODEL() {
      return US_CHEST_IOTV_MODEL;
   }

   @NotNull
   public final ResourceLocation getUS_HELMET_PASGT_MODEL() {
      return US_HELMET_PASGT_MODEL;
   }

   @NotNull
   public final ResourceLocation getSTEEL_COIL_MODEL() {
      return STEEL_COIL_MODEL;
   }

   @NotNull
   public final ResourceLocation getPROJECTILE_MODEL() {
      return PROJECTILE_MODEL;
   }

   @NotNull
   public final ResourceLocation getHAND_GRENADE_MODEL() {
      return HAND_GRENADE_MODEL;
   }

   @NotNull
   public final ResourceLocation getRGO_GRENADE_MODEL() {
      return RGO_GRENADE_MODEL;
   }

   @NotNull
   public final ResourceLocation getM18_SMOKE_GRENADE_MODEL() {
      return M18_SMOKE_GRENADE_MODEL;
   }

   @NotNull
   public final ResourceLocation getSC_50_MODEL() {
      return SC_50_MODEL;
   }

   @NotNull
   public final ResourceLocation getSC_250_MODEL() {
      return SC_250_MODEL;
   }

   @NotNull
   public final ResourceLocation getSMALL_CANNON_SHELL_MODEL() {
      return SMALL_CANNON_SHELL_MODEL;
   }

   @NotNull
   public final ResourceLocation getPTKM_PROJECTILE_MODEL() {
      return PTKM_PROJECTILE_MODEL;
   }

   @NotNull
   public final ResourceLocation getAGM_65_MODEL() {
      return AGM_65_MODEL;
   }

   @NotNull
   public final ResourceLocation getGUN_GRENADE_MODEL() {
      return GUN_GRENADE_MODEL;
   }

   @NotNull
   public final ResourceLocation getCANNON_SHELL_MODEL() {
      return CANNON_SHELL_MODEL;
   }

   @NotNull
   public final ResourceLocation getRPG_ROCKET_STANDARD_MODEL() {
      return RPG_ROCKET_STANDARD_MODEL;
   }

   @NotNull
   public final ResourceLocation getRPG_ROCKET_TBG_MODEL() {
      return RPG_ROCKET_TBG_MODEL;
   }

   @NotNull
   public final ResourceLocation getIGLA_9K38_MISSILE_MODEL() {
      return IGLA_9K38_MISSILE_MODEL;
   }

   @NotNull
   public final ResourceLocation getRU_9M336_MISSILE_MODEL() {
      return RU_9M336_MISSILE_MODEL;
   }

   @NotNull
   public final ResourceLocation getWIRE_GUIDE_MISSILE_MODEL() {
      return WIRE_GUIDE_MISSILE_MODEL;
   }

   @NotNull
   public final ResourceLocation getKH_39_MODEL() {
      return KH_39_MODEL;
   }

   @NotNull
   public final ResourceLocation getJAVELIN_MISSILE_MODEL() {
      return JAVELIN_MISSILE_MODEL;
   }

   @NotNull
   public final ResourceLocation getSMALL_ROCKET_MODEL() {
      return SMALL_ROCKET_MODEL;
   }

   @NotNull
   public final ResourceLocation getMEDIUM_ROCKET_MODEL() {
      return MEDIUM_ROCKET_MODEL;
   }

   @NotNull
   public final ResourceLocation getMORTAR_SHELL_MODEL() {
      return MORTAR_SHELL_MODEL;
   }

   @NotNull
   public final ResourceLocation getTASER_BULLET_MODEL() {
      return TASER_BULLET_MODEL;
   }

   @NotNull
   public final ResourceLocation getCLAYMORE_MODEL() {
      return CLAYMORE_MODEL;
   }

   @NotNull
   public final ResourceLocation getMEDICAL_KIT_MODEL() {
      return MEDICAL_KIT_MODEL;
   }

   @NotNull
   public final ResourceLocation getBLU_43_MODEL() {
      return BLU_43_MODEL;
   }

   @NotNull
   public final ResourceLocation getC4_MODEL() {
      return C4_MODEL;
   }

   @NotNull
   public final ResourceLocation getTM_62_MODEL() {
      return TM_62_MODEL;
   }

   @NotNull
   public final ResourceLocation getEDD_MODEL() {
      return EDD_MODEL;
   }

   @NotNull
   public final ResourceLocation getBLUEPRINT_RESEARCH_TABLE_MODEL() {
      return BLUEPRINT_RESEARCH_TABLE_MODEL;
   }

   @NotNull
   public final ResourceLocation getFUMO_25_MODEL() {
      return FUMO_25_MODEL;
   }

   @NotNull
   public final RawResourceLoader getCOMMON_LOADER() {
      return COMMON_LOADER;
   }

   @NotNull
   public final ResourceLocation registerCommonModel(@NotNull String path) {
      Intrinsics.checkNotNullParameter(path, "path");
      ResourceLocation rl = Mod.Companion.loc(path + ".geo");
      COMMON_MODELS.add(rl);
      return rl;
   }

   @NotNull
   public final Pair<ResourceLocation, ResourceLocation> registerCommonModelAndAnimation(@NotNull String path) {
      Intrinsics.checkNotNullParameter(path, "path");
      ResourceLocation modelRl = Mod.Companion.loc(path + ".geo");
      ResourceLocation aniRl = Mod.Companion.loc(path + ".animation");
      COMMON_MODELS_AND_ANIMATIONS.put(modelRl, aniRl);
      return new Pair(modelRl, aniRl);
   }

   @NotNull
   public final ResourceLocation registerArmorModel(@NotNull String path) {
      Intrinsics.checkNotNullParameter(path, "path");
      ResourceLocation rl = Mod.Companion.loc(path + ".geo");
      ARMOR_MODELS.add(rl);
      return rl;
   }

   @SubscribeEvent
   public static void __sub_onRegisterBedrockModels_1(@NotNull RegisterBedrockModelEvent event) {
      INSTANCE.onRegisterBedrockModels(event);
   }

   public final void onRegisterBedrockModels(@NotNull RegisterBedrockModelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      RegisterBedrockModelEvent $this$onRegisterBedrockModels_u24lambda_u243 = event;
      int $i$a$_with_BedrockModelLoader$onRegisterBedrockModels$1 = 0;
      Iterable $this$forEach$iv = COMMON_MODELS;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         ResourceLocation it = (ResourceLocation)element$iv;
         int $i$a$_forEach_BedrockModelLoader$onRegisterBedrockModels$1$1 = 0;
         $this$onRegisterBedrockModels_u24lambda_u243.register(it, COMMON_LOADER);
      }

      Map $this$forEach$ivx = COMMON_MODELS_AND_ANIMATIONS;
      $i$f$forEach = 0;

      for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)$this$forEach$ivx.entrySet()) {
         int $i$a$_forEach_BedrockModelLoader$onRegisterBedrockModels$1$2 = 0;
         $this$onRegisterBedrockModels_u24lambda_u243.register((ResourceLocation)element$iv.getKey(), COMMON_LOADER);
      }

      $this$forEach$iv = ARMOR_MODELS;
      $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         ResourceLocation it = (ResourceLocation)element$iv;
         int $i$a$_forEach_BedrockModelLoader$onRegisterBedrockModels$1$3 = 0;
         $this$onRegisterBedrockModels_u24lambda_u243.register(it, COMMON_LOADER, BedrockArmorModel::new);
      }
   }

   @SubscribeEvent
   public static void __sub_onRegisterBedrockAnimations_2(@NotNull RegisterBedrockAnimationEvent event) {
      INSTANCE.onRegisterBedrockAnimations(event);
   }

   public final void onRegisterBedrockAnimations(@NotNull RegisterBedrockAnimationEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      RegisterBedrockAnimationEvent $this$onRegisterBedrockAnimations_u24lambda_u245 = event;
      int $i$a$_with_BedrockModelLoader$onRegisterBedrockAnimations$1 = 0;
      Map $this$forEach$iv = COMMON_MODELS_AND_ANIMATIONS;
      int $i$f$forEach = 0;

      for (Entry element$iv : (java.util.Set<Entry>)(java.util.Set)$this$forEach$iv.entrySet()) {
         int $i$a$_forEach_BedrockModelLoader$onRegisterBedrockAnimations$1$1 = 0;
         $this$onRegisterBedrockAnimations_u24lambda_u245.register(
            (ResourceLocation)element$iv.getValue(), (ResourceLocation)element$iv.getKey(), COMMON_LOADER
         );
      }
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void __sub_onModelLoaded_3(@NotNull RegisterBedrockModelReloadListenerEvent event) {
      INSTANCE.onModelLoaded(event);
   }

   public final void onModelLoaded(@NotNull RegisterBedrockModelReloadListenerEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.register(BedrockModelLoader::onModelLoaded$lambda$7);
   }

   @JvmStatic
   @Nullable
   public static final BedrockModel getModel(@NotNull ResourceLocation location) {
      Intrinsics.checkNotNullParameter(location, "location");
      return BedrockModelResourceSet.getInstance().getModel(location);
   }

   @JvmStatic
   @Nullable
   public static final BedrockArmorModel getArmorModel(@NotNull ResourceLocation location) {
      Intrinsics.checkNotNullParameter(location, "location");
      return ARMOR_MODELS_POJO.get(location);
   }

   @JvmStatic
   @Nullable
   public static final List<BedrockAnimation> getAnimations(@NotNull ResourceLocation location) {
      Intrinsics.checkNotNullParameter(location, "location");
      return BedrockAnimationResourceSet.getInstance().getAnimations(location);
   }

   private static final void onModelLoaded$lambda$7(Map it) {
      Iterable $this$forEach$iv = ARMOR_MODELS;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         ResourceLocation path = (ResourceLocation)element$iv;
         int $i$a$_forEach_BedrockModelLoader$onModelLoaded$1$1 = 0;
         Object var7 = it.get(path);
         BedrockArmorModel var10000 = var7 instanceof BedrockArmorModel ? (BedrockArmorModel)var7 : null;
         if ((var7 instanceof BedrockArmorModel ? (BedrockArmorModel)var7 : null) != null) {
            BedrockArmorModel model = var10000;
            ARMOR_MODELS_POJO.put(path, model);
         }
      }
   }
}
