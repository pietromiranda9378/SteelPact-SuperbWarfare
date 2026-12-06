package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.entity.projectile.WireGuideMissileEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class AircraftLaserLaunchTestScenario {
   @NotNull
   public static final AircraftLaserLaunchTestScenario INSTANCE = new AircraftLaserLaunchTestScenario();
   @NotNull
   private static final List<AircraftLaserLaunchTestScenario.Case> cases;
   private static final UUID identity;
   @Nullable
   private static AircraftLaserLaunchTestScenario.Run active;

   private AircraftLaserLaunchTestScenario() {
   }

   private final boolean allowed(ServerPlayer player) {
      MinecraftServer server = player.server;
      int $i$a$_let_AircraftLaserLaunchTestScenario$allowed$1 = 0;
      return DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")
         && server.isDedicatedServer()
         && !server.usesAuthentication()
         && Intrinsics.areEqual(server.getLocalIp(), "127.0.0.1")
         && server.getPort() == 25579
         && server.getPlayerCount() == 1
         && Intrinsics.areEqual(player.getGameProfile().getName(), "BvpDiagnostics")
         && Intrinsics.areEqual(player.getUUID(), identity)
         && player.getAbilities().instabuild
         && !player.isSpectator()
         && Intrinsics.areEqual(player.level().dimension(), Level.OVERWORLD)
         && Files.isRegularFile(server.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"));
   }

   @SubscribeEvent
   public static void __sub_register_1(@NotNull RegisterCommandsEvent event) {
      INSTANCE.register(event);
   }

   public final void register(@NotNull RegisterCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) {
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                              "sbw_aircraft_laser_launch_test"
                           )
                           .requires(AircraftLaserLaunchTestScenario::register$lambda$1))
                        .executes(AircraftLaserLaunchTestScenario::register$lambda$2))
                     .then(Commands.literal("trajectory").executes(AircraftLaserLaunchTestScenario::register$lambda$3)))
                  .then(Commands.literal("trajectory_kh29ml").executes(AircraftLaserLaunchTestScenario::register$lambda$4))
            );
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("sbw_aircraft_laser_launch_cancel")
                     .requires(AircraftLaserLaunchTestScenario::register$lambda$5))
                  .executes(AircraftLaserLaunchTestScenario::register$lambda$6)
            );
      }
   }

   @SubscribeEvent
   public static void __sub_tick_2(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         if (active != null) {
            AircraftLaserLaunchTestScenario.Run run = active;

            try {
               if (run.tick()) {
                  run.finish(null);
                  active = null;
               }
            } catch (Exception var4) {
               run.finish("FAILED: " + var4.getMessage());
               active = null;
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopping_3(@NotNull ServerStoppingEvent event) {
      INSTANCE.stopping(event);
   }

   public final void stopping(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         active.finish("SERVER_STOPPING");
      }

      active = null;
   }

   private static final boolean register$lambda$1(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int register$lambda$2(CommandContext context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      AircraftLaserLaunchTestScenario var10000 = INSTANCE;
      Intrinsics.checkNotNull(player);
      if (var10000.allowed(player) && active == null && !EliteDiagnostics.isServerEnabled()) {
         AircraftLaserLaunchTestScenario.Run run = new AircraftLaserLaunchTestScenario.Run(player, false, false, 6, null);
         active = run;

         byte var3;
         try {
            run.prepare();
            var3 = 1;
         } catch (Exception var5) {
            run.finish("PREPARE_FAILED: " + var5.getMessage());
            active = null;
            var3 = 0;
         }

         return var3;
      } else {
         return 0;
      }
   }

   private static final int register$lambda$3(CommandContext context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      AircraftLaserLaunchTestScenario var10000 = INSTANCE;
      Intrinsics.checkNotNull(player);
      if (var10000.allowed(player) && active == null && !EliteDiagnostics.isServerEnabled()) {
         AircraftLaserLaunchTestScenario.Run run = new AircraftLaserLaunchTestScenario.Run(player, true, false, 4, null);
         active = run;

         byte var3;
         try {
            run.prepare();
            var3 = 1;
         } catch (Exception var5) {
            run.finish("PREPARE_FAILED: " + var5.getMessage());
            active = null;
            var3 = 0;
         }

         return var3;
      } else {
         return 0;
      }
   }

   private static final int register$lambda$4(CommandContext context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      AircraftLaserLaunchTestScenario var10000 = INSTANCE;
      Intrinsics.checkNotNull(player);
      if (var10000.allowed(player) && active == null && !EliteDiagnostics.isServerEnabled()) {
         AircraftLaserLaunchTestScenario.Run run = new AircraftLaserLaunchTestScenario.Run(player, true, true);
         active = run;

         byte var3;
         try {
            run.prepare();
            var3 = 1;
         } catch (Exception var5) {
            run.finish("PREPARE_FAILED: " + var5.getMessage());
            active = null;
            var3 = 0;
         }

         return var3;
      } else {
         return 0;
      }
   }

   private static final boolean register$lambda$5(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int register$lambda$6(CommandContext context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      if (active == null) {
         return 0;
      } else {
         AircraftLaserLaunchTestScenario.Run run = active;
         if (run.getPlayer() != ((CommandSourceStack)context.getSource()).getPlayerOrException()) {
            return 0;
         } else {
            run.finish("CANCELLED");
            active = null;
            return 1;
         }
      }
   }

   static {
      AircraftLaserLaunchTestScenario.Case[] var0 = new AircraftLaserLaunchTestScenario.Case[]{
         new AircraftLaserLaunchTestScenario.Case("berts_vehicle_pack:su_25", "berts_vehicle_pack:kh29l", "pylon_1"),
         new AircraftLaserLaunchTestScenario.Case("berts_vehicle_pack:su_25", "berts_vehicle_pack:kh25l", "pylon_1"),
         new AircraftLaserLaunchTestScenario.Case("berts_vehicle_pack:fa_18e", "berts_vehicle_pack:fa18e/agm65", "outer")
      };
      cases = CollectionsKt.listOf(var0);
      byte[] var10000 = "OfflinePlayer:BvpDiagnostics".getBytes(Charsets.UTF_8);
      Intrinsics.checkNotNullExpressionValue(var10000, "getBytes(...)");
      identity = UUID.nameUUIDFromBytes(var10000);
   }

      private static final class Case {
      @NotNull
      private final String aircraft;
      @NotNull
      private final String store;
      @NotNull
      private final String mount;

      public Case(@NotNull String aircraft, @NotNull String store, @NotNull String mount) {
         super();
         Intrinsics.checkNotNullParameter(aircraft, "aircraft");
         Intrinsics.checkNotNullParameter(store, "store");
         Intrinsics.checkNotNullParameter(mount, "mount");
         this.aircraft = aircraft;
         this.store = store;
         this.mount = mount;
      }

      @NotNull
      public final String getAircraft() {
         return this.aircraft;
      }

      @NotNull
      public final String getStore() {
         return this.store;
      }

      @NotNull
      public final String getMount() {
         return this.mount;
      }

      @NotNull
      public final String component1() {
         return this.aircraft;
      }

      @NotNull
      public final String component2() {
         return this.store;
      }

      @NotNull
      public final String component3() {
         return this.mount;
      }

      @NotNull
      public final AircraftLaserLaunchTestScenario.Case copy(@NotNull String aircraft, @NotNull String store, @NotNull String mount) {
         Intrinsics.checkNotNullParameter(aircraft, "aircraft");
         Intrinsics.checkNotNullParameter(store, "store");
         Intrinsics.checkNotNullParameter(mount, "mount");
         return new AircraftLaserLaunchTestScenario.Case(aircraft, store, mount);
      }

      // $VF: synthetic method
      public static AircraftLaserLaunchTestScenario.Case copy$default(
         AircraftLaserLaunchTestScenario.Case var0, String var1, String var2, String var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.aircraft;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.store;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.mount;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Case(aircraft=" + this.aircraft + ", store=" + this.store + ", mount=" + this.mount + ")";
      }

      @Override
      public int hashCode() {
         int result = this.aircraft.hashCode();
         result = result * 31 + this.store.hashCode();
         return result * 31 + this.mount.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLaserLaunchTestScenario.Case var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.aircraft, var2.aircraft)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.store, var2.store) ? false : Intrinsics.areEqual(this.mount, var2.mount);
         }
      }
   }

         private static final class Run {
      @NotNull
      private final ServerPlayer player;
      private final boolean trajectory;
      @NotNull
      private final List<AircraftLaserLaunchTestScenario.Case> runCases;
      private final ServerLevel level;
      private final Vec3 oldPosition;
      private final float oldYaw;
      private final float oldPitch;
      @Nullable
      private final Entity oldVehicle;
      private final GameType oldGameType;
      private final boolean oldInstabuild;
      private final boolean oldFlying;
      private final CompoundTag oldPresets;
      @NotNull
      private final JsonArray output;
      private int index;
      private int age;
      @Nullable
      private VehicleEntity aircraft;
      @Nullable
      private WireGuideMissileEntity missile;
      @Nullable
      private JsonObject row;
      private boolean finished;
      @Nullable
      private Vec3 paintedPoint;
      @Nullable
      private Vec3 previousMissilePoint;
      private double closestApproach;
      private int setupDelay;
      @NotNull
      private final List<Pair<Integer, ItemStack>> stash;
      @Nullable
      private Item caseAmmo;

      public Run(@NotNull ServerPlayer player, boolean trajectory, boolean kh29Only) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         this.player = player;
         this.trajectory = trajectory;
         this.runCases = kh29Only
            ? CollectionsKt.take(AircraftLaserLaunchTestScenario.cases, 1)
            : (this.trajectory ? CollectionsKt.take(AircraftLaserLaunchTestScenario.cases, 2) : AircraftLaserLaunchTestScenario.cases);
         this.level = this.player.serverLevel();
         this.oldPosition = this.player.position();
         this.oldYaw = this.player.getYRot();
         this.oldPitch = this.player.getXRot();
         this.oldVehicle = this.player.getVehicle();
         this.oldGameType = this.player.gameMode.getGameModeForPlayer();
         this.oldInstabuild = this.player.getAbilities().instabuild;
         this.oldFlying = this.player.getAbilities().flying;
         this.oldPresets = this.player.getPersistentData().getCompound("BvpAircraftPresets").copy();
         this.output = new JsonArray();
         this.closestApproach = Double.POSITIVE_INFINITY;
         this.setupDelay = 5;
         this.stash = new ArrayList<>();
      }

      // $VF: synthetic method
      public Run(ServerPlayer var1, boolean var2, boolean var3, int var4, DefaultConstructorMarker var5) {
      this(var1, ((var4 & 2) != 0 ? (false) : var2), ((var4 & 4) != 0 ? (false) : var3));
   }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      public final void prepare() {
         this.level.getChunk(273, 466);
         this.player.teleportTo(this.level, 4380.5, 260.0, 7460.5, 0.0F, 0.0F);
         this.player.setGameMode(GameType.SURVIVAL);
         this.player.getAbilities().instabuild = false;
         this.player.getAbilities().flying = false;
         this.player.onUpdateAbilities();
         if (this.player.isCreative()) {
            int $i$a$_check_AircraftLaserLaunchTestScenario$Run$prepare$1 = 0;
            String var2 = "Ammunition consumption requires non-creative admission";
            throw new IllegalStateException(var2.toString());
         }
      }

      private final int ammoCount(VehicleEntity vehicle, Item item) {
         Iterable var3 = (Iterable)RangesKt.until(0, vehicle.getInventory().getSlots());
         int var4 = 0;
         Iterator var5 = var3.iterator();

         while (var5.hasNext()) {
            int var6 = ((IntIterator)var5).nextInt();
            int $i$a$_sumOfInt_AircraftLaserLaunchTestScenario$Run$ammoCount$1 = 0;
            ItemStack var9 = vehicle.getInventory().getStackInSlot(var6);
            int $i$a$_takeIf_AircraftLaserLaunchTestScenario$Run$ammoCount$1$1 = 0;
            ItemStack var10000 = var9.is(item) ? var9 : null;
            int var13 = var10000 != null ? var10000.getCount() : 0;
            var4 += var13;
         }

         return var4;
      }

      private final int pilotCount(Item item) {
         Iterable var2 = (Iterable)RangesKt.until(0, this.player.getInventory().getContainerSize());
         int var3 = 0;
         Iterator var4 = var2.iterator();

         while (var4.hasNext()) {
            int var5 = ((IntIterator)var4).nextInt();
            int $i$a$_sumOfInt_AircraftLaserLaunchTestScenario$Run$pilotCount$1 = 0;
            ItemStack var8 = this.player.getInventory().getItem(var5);
            int $i$a$_takeIf_AircraftLaserLaunchTestScenario$Run$pilotCount$1$1 = 0;
            ItemStack var10000 = var8.is(item) ? var8 : null;
            int var12 = var10000 != null ? var10000.getCount() : 0;
            var3 += var12;
         }

         return var3;
      }

      private final void supplyPilot(Item item, int count) {
         this.caseAmmo = item;
         int slot = 0;

         for (int var4 = this.player.getInventory().getContainerSize(); slot < var4; slot++) {
            ItemStack stack = this.player.getInventory().getItem(slot);
            if (stack.is(item) || stack.is((Item)ModItems.CREATIVE_AMMO_BOX.get())) {
               this.stash.add(TuplesKt.to(slot, stack.copy()));
               this.player.getInventory().setItem(slot, ItemStack.EMPTY);
            }
         }

         if (!this.player.getInventory().add(new ItemStack((ItemLike)item, count)) || this.pilotCount(item) != count) {
            int $i$a$_check_AircraftLaserLaunchTestScenario$Run$supplyPilot$1 = 0;
            String var7 = "Pilot inventory rejected authored ammunition";
            throw new IllegalStateException(var7.toString());
         }
      }

      private final void restorePilot() {
         if (this.caseAmmo != null) {
            Item item = this.caseAmmo;
            int $i$a$_let_AircraftLaserLaunchTestScenario$Run$restorePilot$1 = 0;
            int slot = 0;

            for (int var6 = this.player.getInventory().getContainerSize(); slot < var6; slot++) {
               if (this.player.getInventory().getItem(slot).is(item)) {
                  this.player.getInventory().setItem(slot, ItemStack.EMPTY);
               }
            }
         }

         this.caseAmmo = null;

         for (Pair var2 : this.stash) {
            int slot = ((Number)var2.component1()).intValue();
            ItemStack stack = (ItemStack)var2.component2();
            if (this.player.getInventory().getItem(slot).isEmpty()) {
               this.player.getInventory().setItem(slot, stack);
            } else {
               this.player.getInventory().placeItemBackInInventory(stack);
            }
         }

         this.stash.clear();
      }

      private final void begin() {
         if (this.index < this.runCases.size()) {
            AircraftLaserLaunchTestScenario.Case caseVal = this.runCases.get(this.index);
            this.age = 0;
            this.paintedPoint = null;
            this.previousMissilePoint = null;
            this.closestApproach = Double.POSITIVE_INFINITY;
            JsonObject store = new JsonObject();
            int $i$a$_also_AircraftLaserLaunchTestScenario$Run$begin$result$1 = 0;
            store.addProperty("Aircraft", caseVal.getAircraft());
            store.addProperty("Store", caseVal.getStore());
            store.addProperty("Mount", caseVal.getMount());
            this.output.add((JsonElement)store);
            JsonObject result = store;
            this.row = store;

            try {
               JsonElement var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation(caseVal.getStore()));
               if (var10000 == null) {
                  $i$a$_also_AircraftLaserLaunchTestScenario$Run$begin$result$1 = 0;
                  String var35 = "Authored store unavailable";
                  throw new IllegalArgumentException(var35.toString());
               } else {
                  store = (JsonObject)var10000;
                  var10000 = store.get("Category");
                  if (!Intrinsics.areEqual(var10000 != null ? var10000.getAsString() : null, "LASER_GUIDED")) {
                     $i$a$_also_AircraftLaserLaunchTestScenario$Run$begin$result$1 = 0;
                     String var33 = "Store is not laser guided";
                     throw new IllegalStateException(var33.toString());
                  } else {
                     var10000 = store.get("LaunchGunProfile");
                     if (var10000 != null) {
                        String var83 = var10000.getAsString();
                        if (var83 != null) {
                           int var100 = 0;
                           String var90 = null;
                           String var97 = null;
                           String var85 = null;
                           String gunId;
                           label264: {
                              gunId = var83;
                              var10000 = store.get("ProjectileProfile");
                              if (var10000 != null) {
                                 var85 = var10000.getAsString();
                                 if (var85 != null) {
                                    break label264;
                                 }
                              }

                              var85 = "";
                           }

                           ResourceLocation var86 = ResourceLocation.tryParse(var85);
                           if (var86 == null) {
                              throw new IllegalStateException("No authored projectile profile".toString());
                           }

                           ResourceLocation profileId = var86;
                           result.addProperty("LaunchGunPresent", CustomData.GUN_DATA.containsKey(gunId));
                           result.addProperty("ProjectileProfilePresent", ProjectileProfiles.resolve(profileId) != null);
                           if (!CustomData.GUN_DATA.containsKey(gunId) || ProjectileProfiles.resolve(profileId) == null) {
                              int $i$a$_check_AircraftLaserLaunchTestScenario$Run$begin$2 = 0;
                              String var37 = "Authored launch gun or projectile profile missing from candidate";
                              throw new IllegalStateException(var37.toString());
                           }

                           EntityType var87 = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(caseVal.getAircraft()));
                           if (var87 == null) {
                              throw new IllegalStateException("Authored aircraft entity unavailable".toString());
                           }

                           EntityType type = var87;
                           Entity ammo = type.create((Level)this.level);
                           VehicleEntity var88 = ammo instanceof VehicleEntity ? (VehicleEntity)ammo : null;
                           if ((ammo instanceof VehicleEntity ? (VehicleEntity)ammo : null) == null) {
                              throw new IllegalStateException("Aircraft entity cannot spawn".toString());
                           }

                           VehicleEntity vehicle = var88;
                           this.aircraft = vehicle;
                           vehicle.moveTo(4380.5, 260.0, 7460.5, 0.0F, 0.0F);
                           vehicle.setNoGravity(true);
                           vehicle.addTag("sbw_aircraft_laser_launch_test");
                           if (!this.level.addFreshEntity(vehicle)) {
                              int $i$a$_check_AircraftLaserLaunchTestScenario$Run$begin$3 = 0;
                              String var46 = "Aircraft insertion failed";
                              throw new IllegalStateException(var46.toString());
                           }

                           if (this.level.getEntity(vehicle.getUUID()) != vehicle) {
                              int $i$a$_check_AircraftLaserLaunchTestScenario$Run$begin$4 = 0;
                              String var44 = "Fixture chunk is not entity-visible yet";
                              throw new IllegalStateException(var44.toString());
                           }

                           if (AircraftArmamentManager.definition(vehicle) == null) {
                              int $i$a$_check_AircraftLaserLaunchTestScenario$Run$begin$5 = 0;
                              String var42 = "Authored aircraft definition unavailable";
                              throw new IllegalStateException(var42.toString());
                           }

                           if (!this.player.startRiding(vehicle, true)) {
                              int $i$a$_check_AircraftLaserLaunchTestScenario$Run$begin$6 = 0;
                              String var40 = "Pilot seat unavailable";
                              throw new IllegalStateException(var40.toString());
                           }

                           label238: {
                              vehicle.setDeltaMovement(Vec3.ZERO);
                              vehicle.setOnGround(true);
                              var10000 = store.get("AmmoItem");
                              if (var10000 != null) {
                                 var90 = var10000.getAsString();
                                 if (var90 != null) {
                                    break label238;
                                 }
                              }

                              var90 = "";
                           }

                           ResourceLocation var91 = ResourceLocation.tryParse(var90);
                           if (var91 == null) {
                              throw new IllegalStateException("No authored ammunition item".toString());
                           }

                           ResourceLocation ammoId = var91;
                           Item var92 = (Item)ForgeRegistries.ITEMS.getValue(ammoId);
                           if (var92 == null) {
                              throw new IllegalStateException("Authored ammunition item unavailable".toString());
                           }

                           Item ammox = var92;
                           AircraftArmamentRegistry var93 = AircraftArmamentRegistry.INSTANCE;
                           JsonObject var10001 = AircraftArmamentManager.definition(vehicle);
                           if (var10001 == null) {
                              String var51 = "Required value was null.";
                              throw new IllegalArgumentException(var51.toString());
                           }

                           Iterable apply = var93.mounts(var10001);
                           int $i$f$firstOrNull = 0;
                           Iterator weapon = apply.iterator();

                           while (true) {
                              if (!weapon.hasNext()) {
                                 var10000 = null;
                                 break;
                              }

                              Object element$iv = weapon.next();
                              JsonObject it = (JsonObject)element$iv;
                              int $i$a$_firstOrNull_AircraftLaserLaunchTestScenario$Run$begin$pair$1 = 0;
                              if (Intrinsics.areEqual(it.get("Id").getAsString(), caseVal.getMount())) {
                                 var10000 = (JsonElement)element$iv;
                                 break;
                              }
                           }

                           JsonObject var95 = (JsonObject)var10000;
                           if ((JsonObject)var10000 == null) {
                              throw new IllegalStateException("Authored hardpoint unavailable".toString());
                           }

                           JsonObject pair = var95;
                           AircraftArmamentRegistry var96 = AircraftArmamentRegistry.INSTANCE;
                           JsonElement var105 = store.get("Capacity");
                           int required = var96.mountCapacity(pair, var105 != null ? var105.getAsInt() : 1);
                           this.supplyPilot(ammox, required);
                           if (InventoryTool.hasCreativeAmmoBoxForVehicle(vehicle)) {
                              $i$f$firstOrNull = 0;
                              String var50 = "Fresh aircraft carries a creative ammo box";
                              throw new IllegalStateException(var50.toString());
                           }

                           label223: {
                              result.addProperty("AmmoRequired", required);
                              result.addProperty("AmmoBefore", this.pilotCount(ammox));
                              AircraftArmamentManager.diagnosticRequest$superbwarfare$default(
                                 AircraftArmamentManager.INSTANCE, this.player, vehicle, "OPEN", new JsonObject(), false, false, 48, null
                              );
                              JsonObject var47 = new JsonObject();
                              int $i$a$_also_AircraftLaserLaunchTestScenario$Run$begin$apply$1 = 0;
                              var47.addProperty("Revision", AircraftArmamentManager.snapshot(vehicle).get("Revision").getAsLong());
                              JsonObject var59 = new JsonObject();
                              String fired = "Selections";
                              int $i$a$_also_AircraftLaserLaunchTestScenario$Run$begin$apply$1$1 = 0;
                              var59.addProperty(caseVal.getMount(), caseVal.getStore());
                              Unit it = Unit.INSTANCE;
                              var47.add(fired, (JsonElement)var59);
                              var59 = new JsonObject();
                              fired = "Counts";
                              $i$a$_also_AircraftLaserLaunchTestScenario$Run$begin$apply$1$1 = 0;
                              var59.addProperty(caseVal.getMount(), 1);
                              it = Unit.INSTANCE;
                              var47.add(fired, (JsonElement)var59);
                              AircraftArmamentManager.diagnosticRequest$superbwarfare$default(
                                 AircraftArmamentManager.INSTANCE, this.player, vehicle, "APPLY", var47, false, false, 48, null
                              );
                              JsonObject var52 = AircraftArmamentManager.snapshot(vehicle).getAsJsonObject("Selections");
                              if (var52 != null) {
                                 JsonElement var57 = var52.get(caseVal.getMount());
                                 if (var57 != null) {
                                    var97 = var57.getAsString();
                                    break label223;
                                 }
                              }

                              var97 = null;
                           }

                           boolean selected = Intrinsics.areEqual(var97, caseVal.getStore());
                           result.addProperty("LoadoutApplied", selected);
                           result.addProperty("AmmoAfterFit", this.pilotCount(ammox));
                           result.addProperty("AmmoCharged", this.pilotCount(ammox) == 0 && this.ammoCount(vehicle, ammox) == 0);
                           if (!selected) {
                              int $i$a$_check_AircraftLaserLaunchTestScenario$Run$begin$8 = 0;
                              String var55 = "Real authored APPLY did not equip the store";
                              throw new IllegalStateException(var55.toString());
                           }

                           String weaponx = "AircraftStore:" + caseVal.getMount();
                           int slot = vehicle.getWeaponIds(0).indexOf(weaponx);
                           if (slot < 0) {
                              int $i$a$_check_AircraftLaserLaunchTestScenario$Run$begin$9 = 0;
                              String var66 = "Store command slot unavailable";
                              throw new IllegalStateException(var66.toString());
                           }

                           vehicle.setWeaponIndex(0, slot);
                           if (!Intrinsics.areEqual(vehicle.getGunName(0), weaponx)) {
                              int $i$a$_check_AircraftLaserLaunchTestScenario$Run$begin$10 = 0;
                              String var64 = "Store command slot not selected";
                              throw new IllegalStateException(var64.toString());
                           }

                           vehicle.setPos(vehicle.getX(), vehicle.getY() + 60.0, vehicle.getZ());
                           vehicle.setOnGround(false);
                           if (this.trajectory) {
                              vehicle.setDeltaMovement(new Vec3(2.5, 0.0, 0.0));
                           }

                           label204: {
                              AircraftDesignationData.Companion var106 = AircraftDesignationData.Companion;
                              ServerLevel var10003 = this.level;
                              Intrinsics.checkNotNullExpressionValue(this.level, "level");
                              AircraftDesignationData var107 = var106.get(var10003);
                              UUID var110 = vehicle.getUUID();
                              Intrinsics.checkNotNullExpressionValue(var110, "getUUID(...)");
                              AircraftDesignationData.Point var108 = var107.get(var110);
                              result.addProperty("NoDesignationAtLaunch", (var108 != null ? var108.getPosition() : null) == null);
                              JsonObject after = new JsonObject();
                              int $i$a$_also_AircraftLaserLaunchTestScenario$Run$begin$fire$1 = 0;
                              after.addProperty("Pair", caseVal.getMount());
                              AircraftArmamentManager.diagnosticRequest$superbwarfare$default(
                                 AircraftArmamentManager.INSTANCE, this.player, vehicle, "FIRE", after, false, false, 48, null
                              );
                              after = AircraftArmamentManager.snapshot(vehicle);
                              JsonObject var98 = after.getAsJsonObject("Fired");
                              if (var98 != null) {
                                 var10000 = var98.get(caseVal.getMount());
                                 if (var10000 != null) {
                                    var100 = var10000.getAsInt();
                                    break label204;
                                 }
                              }

                              var100 = 0;
                           }

                           int fired = var100;
                           result.addProperty("FiredAfter", fired);
                           result.addProperty("AmmoAfterShot", this.pilotCount(ammox));
                           Iterable var103 = this.level.getAllEntities();
                           Intrinsics.checkNotNullExpressionValue(var103, "getAllEntities(...)");
                           Iterable var69 = var103;
                           int $i$f$filterIsInstance = 0;
                           var destination$iv$iv = new ArrayList();
                           int $i$f$filterIsInstanceTo = 0;

                           for (Object element$iv$iv : var69) {
                              if (element$iv$iv instanceof WireGuideMissileEntity) {
                                 destination$iv$iv.add(element$iv$iv);
                              }
                           }

                           var69 = (List)destination$iv$iv;
                           $i$f$filterIsInstance = 0;
                           Iterator var75 = var69.iterator();

                           WireGuideMissileEntity _mslFound = null;
                           while (true) {
                              if (!var75.hasNext()) {
                                 _mslFound = null;
                                 break;
                              }

                              Object _elem_819 = var75.next();
                              WireGuideMissileEntity it = (WireGuideMissileEntity)_elem_819;
                              int $i$a$_firstOrNull_AircraftLaserLaunchTestScenario$Run$begin$11 = 0;
                              if (it.getPersistentData().hasUUID("BvpLaserAircraft")
                                 && Intrinsics.areEqual(it.getPersistentData().getUUID("BvpLaserAircraft"), vehicle.getUUID())) {
                                 _mslFound = it;
                                 break;
                              }
                           }

                           this.missile = _mslFound;
                           result.addProperty("MissileSpawned", this.missile != null);
                           JsonObject var102 = result;
                           String var104 = "ProfileMatched";
                           boolean var109;
                           if (this.missile != null) {
                              WireGuideMissileEntity var76 = this.missile;
                              String var27 = "ProfileMatched";
                              int $i$a$_let_AircraftLaserLaunchTestScenario$Run$begin$12 = 0;
                              boolean var28 = Intrinsics.areEqual(ProjectileProfiles.profileId((Entity)var76), profileId);
                              var102 = result;
                              var104 = var27;
                              var109 = var28;
                           } else {
                              var109 = false;
                           }

                           var102.addProperty(var104, var109);
                           result.addProperty("ShotAccepted", fired == 1 && this.pilotCount(ammox) == 0 && this.ammoCount(vehicle, ammox) == 0);
                           return;
                        }
                     }

                     throw new IllegalStateException("No authored launch gun".toString());
                  }
               }
            } catch (Exception var29) {
               String var10002 = var29.getMessage();
               if (var10002 == null) {
                  var10002 = var29.getClass().getSimpleName();
               }

               store.addProperty("Error", var10002);
            }
         }
      }

      public final boolean tick() {
         if (this.index >= this.runCases.size()) {
            return true;
         } else if (this.setupDelay > 0) {
            this.setupDelay += -1;
            if (this.setupDelay == 0) {
               this.begin();
            }

            return false;
         } else if (this.row == null) {
            return true;
         } else {
            JsonObject result = this.row;
            int $this$all$iv = this.age++;
            if (this.trajectory) {
               VehicleEntity source = this.aircraft;
               WireGuideMissileEntity projectile = this.missile;
               if (this.age == 5 && source != null && projectile != null) {
                  int targetX = 4380;
                  int targetZ = 8060;
                  int height = this.level.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, targetX, targetZ);
                  this.paintedPoint = new Vec3(targetX + 0.5, height, targetZ + 0.5);
                  AircraftDesignationData.Companion var10000 = AircraftDesignationData.Companion;
                  ServerLevel var10001 = this.level;
                  Intrinsics.checkNotNullExpressionValue(this.level, "level");
                  AircraftDesignationData var31 = var10000.get(var10001);
                  UUID var37 = source.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var37, "getUUID(...)");
                  Vec3 var10002 = this.paintedPoint;
                  Intrinsics.checkNotNull(this.paintedPoint);
                  var31.put(var37, var10002, null);
                  CompoundTag saved = new CompoundTag();
                  projectile.addAdditionalSaveData(saved);
                  result.addProperty("InheritedSidewaysSpeed", saved.getDouble("GuidedPropulsionInheritedX"));
               }

               if (projectile != null) {
                  Vec3 next = projectile.position();
                  Vec3 var32 = this.previousMissilePoint;
                  if (this.previousMissilePoint == null) {
                     var32 = next;
                  }

                  Vec3 previous = var32;
                  if (this.paintedPoint != null) {
                     Vec3 target = this.paintedPoint;
                     int $i$a$_let_AircraftLaserLaunchTestScenario$Run$tick$1 = 0;
                     Vec3 segment = next.subtract(previous);
                     double fraction = segment.lengthSqr() > 1.0E-12
                        ? RangesKt.coerceIn(target.subtract(previous).dot(segment) / segment.lengthSqr(), 0.0, 1.0)
                        : 0.0;
                     this.closestApproach = Math.min(this.closestApproach, previous.add(segment.scale(fraction)).distanceTo(target));
                  }

                  this.previousMissilePoint = next;
               }
            }

            if (this.age == 2 || this.age == 5) {
               boolean var34;
               if (this.missile != null) {
                  WireGuideMissileEntity it = this.missile;
                  int $i$a$_let_AircraftLaserLaunchTestScenario$Run$tick$present$1 = 0;
                  Entity var33 = this.level.getEntity(it.getUUID());
                  var34 = var33 != null ? var33.isAlive() : false;
               } else {
                  var34 = false;
               }

               boolean present = var34;
               result.addProperty(this.age == 2 ? "AliveAfterTwoTicks" : "AliveAfterFiveTicks", present);
            }

            if (this.age < (this.trajectory ? 260 : 5)) {
               return false;
            } else {
               String[] var18 = new String[]{
                  "LoadoutApplied",
                  "AmmoCharged",
                  "NoDesignationAtLaunch",
                  "MissileSpawned",
                  "ProfileMatched",
                  "ShotAccepted",
                  "AliveAfterTwoTicks",
                  "AliveAfterFiveTicks"
               };
               var var19 = CollectionsKt.listOf(var18);
               String var14 = "Pass";
               int $i$f$all = 0;
               boolean var36;
               if (var19 instanceof Collection && ((Collection)var19).isEmpty()) {
                  var36 = true;
               } else {
                  label177: {
                     for (Object element$iv : var19) {
                        String it = (String)element$iv;
                        int $i$a$_all_AircraftLaserLaunchTestScenario$Run$tick$2 = 0;
                        JsonElement var35 = result.get(it);
                        if (var35 != null ? !var35.getAsBoolean() : true) {
                           var36 = false;
                           break label177;
                        }
                     }

                     var36 = true;
                  }
               }

               boolean var15 = var36;
               result.addProperty(var14, var15);
               if (this.trajectory) {
                  boolean var39;
                  label123: {
                     double var20 = this.closestApproach;
                     result.addProperty("ClosestApproachBlocks", (Number)(!Double.isInfinite(var20) && !Double.isNaN(var20) ? this.closestApproach : -1));
                     if (result.get("Pass").getAsBoolean() && this.closestApproach < 2.5) {
                        JsonElement var38 = result.get("InheritedSidewaysSpeed");
                        if ((var38 != null ? var38.getAsDouble() : 0.0) > 2.0) {
                           var39 = true;
                           break label123;
                        }
                     }

                     var39 = false;
                  }

                  result.addProperty("Pass", var39);
               }

               this.cleanupCase();
               $this$all$iv = this.index++;
               if (this.index < this.runCases.size()) {
                  this.setupDelay = 5;
               }

               return this.index >= this.runCases.size();
            }
         }
      }

      private final void cleanupCase() {
         this.restorePilot();
         if (this.player.getVehicle() == this.aircraft) {
            this.player.stopRiding();
         }

         if (this.missile != null) {
            this.missile.discard();
         }

         if (this.aircraft != null) {
            this.aircraft.discard();
         }

         this.missile = null;
         this.aircraft = null;
      }

      public final void finish(@Nullable String reason) {
         if (!this.finished) {
            this.finished = true;

            try {
               this.cleanupCase();
               this.player.getPersistentData().put("BvpAircraftPresets", (Tag)this.oldPresets);
               this.player.teleportTo(this.level, this.oldPosition.x, this.oldPosition.y, this.oldPosition.z, this.oldYaw, this.oldPitch);
               if (this.oldVehicle != null ? this.oldVehicle.isAlive() : false) {
                  this.player.startRiding(this.oldVehicle, true);
               }

               this.player.setGameMode(this.oldGameType);
               this.player.getAbilities().instabuild = this.oldInstabuild;
               this.player.getAbilities().flying = this.oldFlying;
               this.player.onUpdateAbilities();
            } finally {
               boolean var16;
               label166: {
                  if (reason == null && this.output.size() == this.runCases.size()) {
                     Iterable $this$all$iv = (Iterable)this.output;
                     int $i$f$all = 0;
                     if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                        var16 = true;
                     } else {
                        label188: {
                           for (Object element$iv : $this$all$iv) {
                              JsonElement it = (JsonElement)element$iv;
                              int $i$a$_all_AircraftLaserLaunchTestScenario$Run$finish$passed$1 = 0;
                              JsonElement var10000 = it.getAsJsonObject().get("Pass");
                              if (var10000 != null ? !var10000.getAsBoolean() : true) {
                                 var16 = false;
                                 break label188;
                              }
                           }

                           var16 = true;
                        }
                     }

                     if (var16) {
                        var16 = true;
                        break label166;
                     }
                  }

                  var16 = false;
               }

               boolean passed = var16;
               JsonObject var12 = new JsonObject();
               int $i$a$_also_AircraftLaserLaunchTestScenario$Run$finish$report$1 = 0;
               var12.addProperty("Status", passed ? "PASS" : "FAIL");
               if (reason != null) {
                  int $i$a$_let_AircraftLaserLaunchTestScenario$Run$finish$report$1$1 = 0;
                  var12.addProperty("Reason", reason);
               }

               var12.add("Cases", (JsonElement)this.output);
               try {
                  Files.writeString(
                     this.player.server.getWorldPath(LevelResource.ROOT).resolve("sbw-aircraft-laser-launch-acceptance.json"),
                     new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)var12)
                  );
               } catch (java.io.IOException e) {
                  throw new java.io.UncheckedIOException(e);
               }
               this.player.sendSystemMessage((Component)Component.literal("Aircraft laser launch: " + var12.get("Status").getAsString()));
            }
         }
      }
   }
}
