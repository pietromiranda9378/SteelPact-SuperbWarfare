package com.atsuishio.superbwarfare;

import com.atsuishio.superbwarfare.api.event.RegisterContainersEvent;
import com.atsuishio.superbwarfare.client.MouseMovementHandler;
import com.atsuishio.superbwarfare.client.molang.MolangVariable;
import com.atsuishio.superbwarfare.compat.SoundBarrierCompat;
import com.atsuishio.superbwarfare.compat.coldsweat.ColdSweatCompatHandler;
import com.atsuishio.superbwarfare.compat.tacz.TACZGunEventHandler;
import com.atsuishio.superbwarfare.config.ClientConfigKt;
import com.atsuishio.superbwarfare.config.CommonConfigKt;
import com.atsuishio.superbwarfare.config.ServerConfigKt;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.init.ModBlockEntities;
import com.atsuishio.superbwarfare.init.ModBlocks;
import com.atsuishio.superbwarfare.init.ModCommandArguments;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModGameRules;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModMenuTypes;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModPerks;
import com.atsuishio.superbwarfare.init.ModPotions;
import com.atsuishio.superbwarfare.init.ModRecipes;
import com.atsuishio.superbwarfare.init.ModScreens;
import com.atsuishio.superbwarfare.init.ModSerializers;
import com.atsuishio.superbwarfare.init.ModSoundInstances;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTabs;
import com.atsuishio.superbwarfare.init.ModVillagers;
import com.atsuishio.superbwarfare.network.NetworkRegistry;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.AbstractMap.SimpleEntry;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Info;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.resource.PathPackResources;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import thedarkcolour.kotlinforforge.KotlinModLoadingContext;

@net.minecraftforge.fml.common.Mod("superbwarfare")
public final class Mod {
   @NotNull
   public static final Mod.Companion Companion = new Mod.Companion(null);
   @NotNull
   public static final String MODID = "superbwarfare";
   @NotNull
   public static final String ATTRIBUTE_MODIFIER = "superbwarfare_attribute_modifier";
   @JvmField
   @NotNull
   public static final Logger LOGGER;
   @NotNull
   private static final ConcurrentLinkedQueue<SimpleEntry<Runnable, Integer>> SERVER_QUEUE = new ConcurrentLinkedQueue<>();
   @NotNull
   private static final ConcurrentLinkedQueue<SimpleEntry<Runnable, Integer>> CLIENT_QUEUE = new ConcurrentLinkedQueue<>();

   public Mod() {
      ModLoadingContext $this$_init__u24lambda_u240 = ModLoadingContext.get();
      int $i$a$_with_Mod$1 = 0;
      $this$_init__u24lambda_u240.registerConfig(Type.CLIENT, (IConfigSpec)ClientConfigKt.getCLIENT_CONFIG());
      $this$_init__u24lambda_u240.registerConfig(Type.COMMON, (IConfigSpec)CommonConfigKt.getCOMMON_CONFIG());
      $this$_init__u24lambda_u240.registerConfig(Type.SERVER, (IConfigSpec)ServerConfigKt.getSERVER_CONFIG());
      int $i$f$getMOD_BUS = 0;
      IEventBus bus = KotlinModLoadingContext.Companion.get().getKEventBus();
      ModPerks.INSTANCE.register(bus);
      ModSerializers.INSTANCE.getREGISTRY().register(bus);
      ModSounds.INSTANCE.getREGISTRY().register(bus);
      ModBlocks.INSTANCE.getREGISTRY().register(bus);
      ModBlockEntities.REGISTRY.register(bus);
      ModItems.INSTANCE.register(bus);
      ModEntities.INSTANCE.getREGISTRY().register(bus);
      ModTabs.TABS.register(bus);
      ModMobEffects.INSTANCE.getREGISTRY().register(bus);
      ModParticleTypes.INSTANCE.getREGISTRY().register(bus);
      ModPotions.INSTANCE.register(bus);
      ModMenuTypes.REGISTRY.register(bus);
      ModVillagers.INSTANCE.register(bus);
      ModRecipes.INSTANCE.register(bus);
      ModCommandArguments.COMMAND_ARGUMENT_TYPES.register(bus);
      bus.addListener((FMLCommonSetupEvent _a0) -> Mod._init_$lambda$1(this, _a0));
      bus.addListener((FMLClientSetupEvent _a0) -> Mod._init_$lambda$2(this, _a0));
      bus.addListener(Mod::_init_$lambda$3);
      bus.addListener((AddPackFindersEvent _a0) -> Mod._init_$lambda$4(this, _a0));
      if (TACZGunEventHandler.INSTANCE.compatCondition()) {
         MinecraftForge.EVENT_BUS.addListener(TACZGunEventHandler.INSTANCE::entityHurtByTACZGun);
      }

      if (ColdSweatCompatHandler.INSTANCE.hasMod()) {
         MinecraftForge.EVENT_BUS.addListener(ColdSweatCompatHandler::onPlayerInVehicle);
      }

      MinecraftForge.EVENT_BUS.register(this);
      com.atsuishio.superbwarfare.init.JavaEventSubscriberRegistry.registerAll(bus);
      if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT
            && net.minecraftforge.fml.ModList.get().isLoaded("distanthorizons")) {
         com.atsuishio.superbwarfare.compat.dh.DhDepthTexture.registerEventsEarly();
      }
      CustomData.INSTANCE.load();
   }

   @SubscribeEvent
   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         this.executeWork(SERVER_QUEUE);
      }
   }

   @SubscribeEvent
   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         this.executeWork(CLIENT_QUEUE);
      }
   }

   private final void executeWork(Collection<SimpleEntry<Runnable, Integer>> workQueueC) {
      Iterable $this$onEach$iv = workQueueC;
      int $i$f$onEach = 0;
      int $i$a$_apply_CollectionsKt___CollectionsKt$onEach$1$iv = 0;

      for (Object element$iv : $this$onEach$iv) {
         SimpleEntry it = (SimpleEntry)element$iv;
         int $i$a$_onEach_Mod$executeWork$1 = 0;
         it.setValue(((Number)it.getValue()).intValue() - 1);
      }

      $i$f$onEach = 0;
      var destination$iv$iv = new ArrayList();
      $i$a$_apply_CollectionsKt___CollectionsKt$onEach$1$iv = 0;

      for (Object element$iv$iv : $this$onEach$iv) {
         SimpleEntry it = (SimpleEntry)element$iv$iv;
         int $i$a$_filter_Mod$executeWork$2 = 0;
         if (((Number)it.getValue()).intValue() <= 0) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$onEach$iv = (List)destination$iv$iv;
      $i$f$onEach = 0;
      $i$a$_apply_CollectionsKt___CollectionsKt$onEach$1$iv = 0;

      for (Object element$iv : $this$onEach$iv) {
         SimpleEntry it = (SimpleEntry)element$iv;
         int $i$a$_onEach_Mod$executeWork$3 = 0;
         ((Runnable)it.getKey()).run();
      }

      workQueueC.removeAll(CollectionsKt.toSet($this$onEach$iv));
   }

   private final void onCommonSetup(FMLCommonSetupEvent event) {
      NetworkRegistry.register();
      SoundBarrierCompat.INSTANCE.commonSetup();
      int $i$f$getMOD_BUS = 0;
      KotlinModLoadingContext.Companion.get().getKEventBus().post(new RegisterContainersEvent());
      event.enqueueWork(Mod::onCommonSetup$lambda$8);
   }

   private final void onClientSetup(FMLClientSetupEvent event) {
      MouseMovementHandler.INSTANCE.init();
      MolangVariable.INSTANCE.register();
      event.enqueueWork(Mod::onClientSetup$lambda$9);
      event.enqueueWork(Mod::onClientSetup$lambda$10);
   }

   private final void onRegisterBuiltInResourcePacks(AddPackFindersEvent event) {
      Info info = new Info(
         (Component)Component.literal("Superb Warfare - Legacy Textures"),
         SharedConstants.getCurrentVersion().getPackVersion(PackType.SERVER_DATA),
         SharedConstants.getCurrentVersion().getPackVersion(PackType.CLIENT_RESOURCES),
         FeatureFlagSet.of(),
         false
      );
      IModFile var10000 = ModList.get().getModFileById("superbwarfare").getFile();
      String[] pack = new String[]{"resourcepacks/sbw_legacy"};
      Path path = var10000.findResource(pack);
      Pack packx = Pack.create(
         "superbwarfare:resourcepacks/sbw_legacy",
         (Component)Component.translatable("pack.superbwarfare.sbw_legacy"),
         false,
         _a0 -> Mod.onRegisterBuiltInResourcePacks$lambda$11(path, _a0),
         info,
         PackType.CLIENT_RESOURCES,
         Position.TOP,
         false,
         PackSource.BUILT_IN
      );
      event.addRepositorySource(_a0 -> Mod.onRegisterBuiltInResourcePacks$lambda$12(packx, _a0));
   }

   private static final void _init_$lambda$1(Mod this$0, FMLCommonSetupEvent it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(it);
      this$0.onCommonSetup(it);
   }

   private static final void _init_$lambda$2(Mod this$0, FMLClientSetupEvent it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(it);
      this$0.onClientSetup(it);
   }

   private static final void _init_$lambda$3(FMLCommonSetupEvent it) {
      ModItems.INSTANCE.registerDispenserBehavior();
   }

   private static final void _init_$lambda$4(Mod this$0, AddPackFindersEvent it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNull(it);
      this$0.onRegisterBuiltInResourcePacks(it);
   }

   private static final void onCommonSetup$lambda$8() {
      ModGameRules.INSTANCE.bootstrap();
   }

   private static final void onClientSetup$lambda$9() {
      ModScreens.INSTANCE.register();
   }

   private static final void onClientSetup$lambda$10() {
      ModSoundInstances.INSTANCE.init();
   }

   private static final PackResources onRegisterBuiltInResourcePacks$lambda$11(Path $path, String it) {
      return (PackResources)(new PathPackResources(it, true, $path));
   }

   private static final void onRegisterBuiltInResourcePacks$lambda$12(Pack $pack, Consumer it) {
      it.accept($pack);
   }

   @JvmStatic
   @NotNull
   public static final ResourceLocation loc(@NotNull String path) {
      return Companion.loc(path);
   }

   @JvmStatic
   public static final boolean queueServerWork(int tick, @NotNull Runnable action) {
      return Companion.queueServerWork(tick, action);
   }

   @JvmStatic
   public static final boolean queueClientWork(int tick, @NotNull Runnable action) {
      return Companion.queueClientWork(tick, action);
   }

   static {
      Logger var10000 = LogManager.getLogger(net.minecraftforge.fml.common.Mod.class);
      Intrinsics.checkNotNullExpressionValue(var10000, "getLogger(...)");
      LOGGER = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final ResourceLocation loc(@NotNull String path) {
         Intrinsics.checkNotNullParameter(path, "path");
         return new ResourceLocation("superbwarfare", path);
      }

      @JvmStatic
      public final boolean queueServerWork(int tick, @NotNull Runnable action) {
         Intrinsics.checkNotNullParameter(action, "action");
         return Mod.SERVER_QUEUE.add(new SimpleEntry<>(action, tick));
      }

      @JvmStatic
      public final boolean queueClientWork(int tick, @NotNull Runnable action) {
         Intrinsics.checkNotNullParameter(action, "action");
         return Mod.CLIENT_QUEUE.add(new SimpleEntry<>(action, tick));
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
