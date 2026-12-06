package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.gun.ProjectileFactoryKt;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
public final class AircraftArmamentDiagnostics {
   @NotNull
   public static final AircraftArmamentDiagnostics INSTANCE = new AircraftArmamentDiagnostics();
   @Nullable
   private static AircraftArmamentDiagnostics.Run run;

   private AircraftArmamentDiagnostics() {
   }

   @SubscribeEvent
   public static void __sub_commands_1(@NotNull RegisterCommandsEvent event) {
      INSTANCE.commands(event);
   }

   public final void commands(@NotNull RegisterCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) {
         Pair[] var3 = new Pair[]{TuplesKt.to("bvp_aircraft_armament_test", false), TuplesKt.to("bvp_aircraft_armament_preview", true)};

         for (Pair var6 : CollectionsKt.listOf(var3)) {
            String command = (String)var6.component1();
            boolean preview = (Boolean)var6.component2();
            event.getDispatcher()
               .register(
                  (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(command).requires(AircraftArmamentDiagnostics::commands$lambda$0))
                     .executes(_a0 -> AircraftArmamentDiagnostics.commands$lambda$1(preview, _a0))
               );
         }

         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_aircraft_armament_stop")
                     .requires(AircraftArmamentDiagnostics::commands$lambda$2))
                  .executes(AircraftArmamentDiagnostics::commands$lambda$3)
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
         if (run != null) {
            AircraftArmamentDiagnostics.Run active = run;

            try {
               if (active.tick()) {
                  active.finish(null);
                  run = null;
               }
            } catch (Exception var4) {
               active.finish(var4);
               run = null;
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stop_3(@NotNull ServerStoppingEvent event) {
      INSTANCE.stop(event);
   }

   public final void stop(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (run != null) {
         run.finish(new IllegalStateException("Server stopped during test"));
      }

      run = null;
   }

   private static final boolean commands$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$1(boolean $preview, CommandContext context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      MinecraftServer server = player.server;
      if (run == null
         && server.isDedicatedServer()
         && !server.usesAuthentication()
         && Intrinsics.areEqual(server.getLocalIp(), "127.0.0.1")
         && server.getPort() == 25579
         && server.getPlayerCount() == 1
         && Intrinsics.areEqual(player.getGameProfile().getName(), "BvpDiagnostics")
         && player.getAbilities().instabuild) {
         Intrinsics.checkNotNull(player);
         AircraftArmamentDiagnostics.Run candidate = new AircraftArmamentDiagnostics.Run(player, $preview);
         run = candidate;

         try {
            candidate.prepare();
         } catch (Exception var6) {
            candidate.finish(var6);
            run = null;
         }

         return 1;
      } else {
         return 0;
      }
   }

   private static final boolean commands$lambda$2(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$3(CommandContext it) {
      if (run != null) {
         run.finish(null);
      }

      run = null;
      return 1;
   }

         private static final class Run {
      @NotNull
      private final ServerPlayer player;
      private final boolean preview;
      private final ServerLevel level;
      private final Vec3 oldPosition;
      @Nullable
      private final Entity oldVehicle;
      private final float oldYaw;
      private final float oldPitch;
      private final CompoundTag oldPresets;
      @NotNull
      private final JsonArray results;
      @NotNull
      private final LinkedHashMap<BlockPos, BlockState> blocks;
      public VehicleEntity aircraft;
      @Nullable
      private Function0<Unit> restore;
      @Nullable
      private DefaultGunData previousGun;
      private boolean gunInstalled;
      private int age;
      @Nullable
      private Vec3 pointA;
      @NotNull
      private List<? extends Entity> launched;

      public Run(@NotNull ServerPlayer player, boolean preview) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         this.player = player;
         this.preview = preview;
         this.level = this.player.serverLevel();
         this.oldPosition = this.player.position();
         this.oldVehicle = this.player.getVehicle();
         this.oldYaw = this.player.getYRot();
         this.oldPitch = this.player.getXRot();
         this.oldPresets = this.player.getPersistentData().getCompound("BvpAircraftPresets").copy();
         this.results = new JsonArray();
         this.blocks = new LinkedHashMap<>();
         this.launched = CollectionsKt.emptyList();
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      public final boolean getPreview() {
         return this.preview;
      }

      public final ServerLevel getLevel() {
         return this.level;
      }

      public final Vec3 getOldPosition() {
         return this.oldPosition;
      }

      @Nullable
      public final Entity getOldVehicle() {
         return this.oldVehicle;
      }

      public final float getOldYaw() {
         return this.oldYaw;
      }

      public final float getOldPitch() {
         return this.oldPitch;
      }

      public final CompoundTag getOldPresets() {
         return this.oldPresets;
      }

      @NotNull
      public final JsonArray getResults() {
         return this.results;
      }

      @NotNull
      public final LinkedHashMap<BlockPos, BlockState> getBlocks() {
         return this.blocks;
      }

      @NotNull
      public final VehicleEntity getAircraft() {
         if (this.aircraft != null) {
            return this.aircraft;
         } else {
            Intrinsics.throwUninitializedPropertyAccessException("aircraft");
            return null;
         }
      }

      public final void setAircraft(@NotNull VehicleEntity var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.aircraft = var1;
      }

      @Nullable
      public final Function0<Unit> getRestore() {
         return this.restore;
      }

      public final void setRestore(@Nullable Function0<Unit> var1) {
         this.restore = var1;
      }

      @Nullable
      public final DefaultGunData getPreviousGun() {
         return this.previousGun;
      }

      public final void setPreviousGun(@Nullable DefaultGunData var1) {
         this.previousGun = var1;
      }

      public final boolean getGunInstalled() {
         return this.gunInstalled;
      }

      public final void setGunInstalled(boolean var1) {
         this.gunInstalled = var1;
      }

      public final int getAge() {
         return this.age;
      }

      public final void setAge(int var1) {
         this.age = var1;
      }

      @Nullable
      public final Vec3 getPointA() {
         return this.pointA;
      }

      public final void setPointA(@Nullable Vec3 var1) {
         this.pointA = var1;
      }

      @NotNull
      public final List<Entity> getLaunched() {
         return (List<Entity>)(Object)((List<Entity>)(Object)(this.launched));
      }

      public final void setLaunched(@NotNull List<? extends Entity> var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.launched = var1;
      }

      public final JsonObject json(@NotNull String text) {
         Intrinsics.checkNotNullParameter(text, "text");
         return JsonParser.parseString(text).getAsJsonObject();
      }

      public final void checkCase(@NotNull String name, boolean good) {
         Intrinsics.checkNotNullParameter(name, "name");
         JsonArray var10000 = this.results;
         JsonObject var3 = new JsonObject();
         JsonArray var6 = var10000;
         int $i$a$_also_AircraftArmamentDiagnostics$Run$checkCase$1 = 0;
         var3.addProperty("case", name);
         var3.addProperty("pass", good);
         var6.add((JsonElement)var3);
         if (!good) {
            int $i$a$_check_AircraftArmamentDiagnostics$Run$checkCase$2 = 0;
            throw new IllegalStateException(name.toString());
         }
      }

      public final void prepare() {
         ResourceLocation id = new ResourceLocation("berts_vehicle_pack:eurofighter_typhoon");
         Pair[] nativeGun = new Pair[]{
            TuplesKt.to(
               new ResourceLocation("bvp_diagnostics:aam"),
               this.json("{\"Schema\":1,\"Name\":\"TEST AAM — visual only\",\"Category\":\"AIR_TO_AIR\",\"Item\":\"minecraft:firework_rocket\",\"Scale\":0.5}")
            ),
            TuplesKt.to(
               new ResourceLocation("bvp_diagnostics:laser"),
               this.json(
                  "{\"Schema\":1,\"Name\":\"TEST laser missile\",\"Category\":\"LASER_GUIDED\",\"Item\":\"minecraft:arrow\",\"Capacity\":2,\"ProjectileProfile\":\"berts_vehicle_pack:qn_506model/micromissile/ammo_00_qn201dd_atgm\"}"
               )
            )
         };
         Map stores = MapsKt.mapOf(nativeGun);
         DefaultVehicleData var10000 = CustomData.VEHICLE_DATA.get("berts_vehicle_pack:qn_506model");
         if (var10000 != null) {
            Map var19 = var10000.weapons();
            if (var19 != null) {
               DefaultGunData var20 = (DefaultGunData)var19.get("MicroMissile");
               if (var20 != null) {
                  DefaultGunData nativeGunx = var20;
                  this.previousGun = CustomData.GUN_DATA.put("bvp_diagnostics:laser", nativeGunx);
                  this.gunInstalled = true;
                  GunData launchData = GunData.Companion
                     .from(new ItemStack((ItemLike)ModItems.VEHICLE_GUN.get()), () -> AircraftArmamentDiagnostics.Run.prepare$lambda$2(nativeGunx));
                  Object var21 = stores.get(new ResourceLocation("bvp_diagnostics:laser"));
                  Intrinsics.checkNotNull(var21);
                  JsonObject definition = (JsonObject)var21;
                  JsonObject it = definition;
                  int $i$a$_also_AircraftArmamentDiagnostics$Run$prepare$1 = 0;
                  it.addProperty("LaunchGunProfile", "bvp_diagnostics:laser");
                  it.addProperty("ProjectileProfile", String.valueOf(ProjectileFactoryKt.resolvedProfileId(launchData.get(GunProp.PROJECTILE))));
                  definition = this.json(
                     "{\"Schema\":1,\"Name\":\"PRIVATE ARMAMENT FIXTURE\",\"BuiltInWeapons\":[\"Cannon\"],\"SuspendedWeapons\":[\"FixtureRocket\"],\"Pairs\":[{\"Id\":\"outer\",\"Name\":\"Outer wing pair\",\"Left\":[-3,1,0],\"Right\":[3,1,0],\"AllowedStores\":[\"bvp_diagnostics:aam\",\"bvp_diagnostics:laser\"]}],\"Pod\":{\"Position\":[0,1,3.5],\"YawLimit\":170,\"PitchMin\":-20,\"PitchMax\":90,\"Source\":\"PRIVATE TEST FIXTURE — no public compatibility\"}}"
                  );
                  AircraftArmamentRegistry var10001 = AircraftArmamentRegistry.INSTANCE;
                  Intrinsics.checkNotNull(definition);
                  this.restore = var10001.installDiagnosticFixture$superbwarfare(id, definition, stores);
                  EntityType var22 = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(id);
                  Entity var18 = var22 != null ? var22.create((Level)this.level) : null;
                  VehicleEntity var23 = var18 instanceof VehicleEntity ? (VehicleEntity)var18 : null;
                  if ((var18 instanceof VehicleEntity ? (VehicleEntity)var18 : null) == null) {
                     throw new IllegalStateException("Fixture aircraft unavailable".toString());
                  }

                  this.setAircraft(var23);
                  double x = this.oldPosition.x + 24;
                  double z = this.oldPosition.z + 24;
                  double y = this.oldPosition.y + 2;

                  for (int dx = -12; dx < 13; dx++) {
                     for (int dz = -12; dz < 13; dz++) {
                        BlockPos pos = BlockPos.containing(x + dx, y - 1, z + dz);
                        this.blocks.put(pos, this.level.getBlockState(pos));
                        this.level.setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
                     }
                  }

                  this.getAircraft().moveTo(x, y, z, 0.0F, 0.0F);
                  this.getAircraft().setNoGravity(true);
                  this.level.addFreshEntity(this.getAircraft());
                  this.player.startRiding(this.getAircraft(), true);
                  return;
               }
            }
         }

         throw new IllegalStateException("Native QN506 diagnostic launch profile unavailable".toString());
      }

      public final void request(@NotNull String op, @NotNull JsonObject body, boolean stale, boolean wrongDimension) {
         Intrinsics.checkNotNullParameter(op, "op");
         Intrinsics.checkNotNullParameter(body, "body");
         AircraftArmamentManager.INSTANCE.diagnosticRequest$superbwarfare(this.player, this.getAircraft(), op, body, stale, wrongDimension);
      }

      // $VF: synthetic method
      public static void request$default(AircraftArmamentDiagnostics.Run var0, String var1, JsonObject var2, boolean var3, boolean var4, int var5, Object var6) {
         if ((var5 & 2) != 0) {
            var2 = new JsonObject();
         }

         if ((var5 & 4) != 0) {
            var3 = false;
         }

         if ((var5 & 8) != 0) {
            var4 = false;
         }

         var0.request(var1, var2, var3, var4);
      }

      public final JsonObject selections() {
         return AircraftArmamentManager.snapshot(this.getAircraft()).getAsJsonObject("Selections");
      }

      public final void apply(@Nullable String id, boolean stale, boolean wrongDimension) {
         JsonObject body = new JsonObject();
         body.addProperty("Revision", AircraftArmamentManager.snapshot(this.getAircraft()).get("Revision").getAsLong());
         JsonObject var5 = new JsonObject();
         String var9 = "Selections";
         int $i$a$_also_AircraftArmamentDiagnostics$Run$apply$1 = 0;
         if (id != null) {
            var5.addProperty("outer", id);
         }

         Unit var10 = Unit.INSTANCE;
         body.add(var9, (JsonElement)var5);
         this.request("APPLY", body, stale, wrongDimension);
      }

      // $VF: synthetic method
      public static void apply$default(AircraftArmamentDiagnostics.Run var0, String var1, boolean var2, boolean var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = null;
         }

         if ((var4 & 2) != 0) {
            var2 = false;
         }

         if ((var4 & 4) != 0) {
            var3 = false;
         }

         var0.apply(var1, var2, var3);
      }

      public final boolean tick() {
         int var1 = this.age++;
         if (this.age < 190) {
            this.getAircraft().setDeltaMovement(Vec3.ZERO);
            this.getAircraft().setOnGround(true);
         }

         if (this.preview && this.age > 20) {
            return this.age >= 2400;
         } else {
            switch (this.age) {
               case 20:
                  this.checkCase("neutral has no suspended selection", this.selections().size() == 0);
                  this.checkCase("built-in gun remains admitted", AircraftArmamentManager.allowsWeapon(this.getAircraft(), "Cannon"));
                  this.checkCase("unequipped suspended channel denied", !AircraftArmamentManager.allowsWeapon(this.getAircraft(), "FixtureRocket"));
                  request$default(this, "OPEN", null, false, false, 14, null);
                  break;
               case 32:
                  JsonObject var35 = this.json("{\"Revision\":0,\"Selections\":{\"outer_left\":\"bvp_diagnostics:aam\"}}");
                  Intrinsics.checkNotNullExpressionValue(var35, "json(...)");
                  request$default(this, "APPLY", var35, false, false, 12, null);
                  this.checkCase("asymmetric key rejected atomically", this.selections().size() == 0);
                  break;
               case 44:
                  apply$default(this, "bvp_diagnostics:aam", false, false, 6, null);
                  JsonElement var34 = this.selections().get("outer");
                  this.checkCase("one pair selection equips both sides", Intrinsics.areEqual(var34 != null ? var34.getAsString() : null, "bvp_diagnostics:aam"));
                  break;
               case 56:
                  JsonObject var33 = this.json("{\"Name\":\"Acceptance\",\"Selections\":{\"outer\":\"bvp_diagnostics:aam\"}}");
                  Intrinsics.checkNotNullExpressionValue(var33, "json(...)");
                  request$default(this, "SAVE_PRESET", var33, false, false, 12, null);
                  this.checkCase(
                     "preset persisted on player",
                     this.player
                        .getPersistentData()
                        .getCompound("BvpAircraftPresets")
                        .getCompound("berts_vehicle_pack:eurofighter_typhoon")
                        .contains("Acceptance")
                  );
                  break;
               case 68:
                  apply$default(this, null, false, false, 7, null);
                  this.checkCase("clean loadout removes stores", this.selections().size() == 0);
                  break;
               case 80:
                  JsonObject var32 = this.json("{\"Name\":\"Acceptance\"}");
                  Intrinsics.checkNotNullExpressionValue(var32, "json(...)");
                  request$default(this, "LOAD_PRESET", var32, false, false, 12, null);
                  this.checkCase("preset restores pair", this.selections().size() == 1);
                  break;
               case 92:
                  apply$default(this, null, true, false, 5, null);
                  this.checkCase("stale writer lease rejected", this.selections().size() == 1);
                  break;
               case 104:
                  apply$default(this, null, false, true, 3, null);
                  this.checkCase("wrong dimension rejected", this.selections().size() == 1);
                  break;
               case 116:
                  this.getAircraft().setOnGround(false);
                  apply$default(this, null, false, false, 7, null);
                  this.checkCase("airborne refit rejected", this.selections().size() == 1);
                  break;
               case 128:
                  Iterable var16 = this.level.getAllEntities();
                  Intrinsics.checkNotNullExpressionValue(var16, "getAllEntities(...)");
                  int before = CollectionsKt.count(var16);
                  JsonObject var30 = this.json("{\"Pair\":\"outer\"}");
                  Intrinsics.checkNotNullExpressionValue(var30, "json(...)");
                  request$default(this, "FIRE", var30, false, false, 12, null);
                  Iterable var31 = this.level.getAllEntities();
                  Intrinsics.checkNotNullExpressionValue(var31, "getAllEntities(...)");
                  this.checkCase("visual AAM has no projectile side effect", CollectionsKt.count(var31) == before);
                  break;
               case 140:
                  apply$default(this, "bvp_diagnostics:laser", false, false, 6, null);
                  JsonElement var29 = this.selections().get("outer");
                  this.checkCase("laser pair equipped", Intrinsics.areEqual(var29 != null ? var29.getAsString() : null, "bvp_diagnostics:laser"));
                  break;
               case 152:
                  JsonObject var28 = this.json("{\"Active\":true}");
                  Intrinsics.checkNotNullExpressionValue(var28, "json(...)");
                  request$default(this, "POD", var28, false, false, 12, null);
                  break;
               case 164:
                  this.getAircraft().setPos(this.getAircraft().getX(), this.getAircraft().getY() + 80, this.getAircraft().getZ());
                  this.getAircraft().setOnGround(false);
                  JsonObject var25 = this.json("{\"Pod\":true,\"Yaw\":0,\"Pitch\":80}");
                  Intrinsics.checkNotNullExpressionValue(var25, "json(...)");
                  request$default(this, "DESIGNATE", var25, false, false, 12, null);
                  AircraftDesignationData.Companion var19 = AircraftDesignationData.Companion;
                  ServerLevel var26 = this.level;
                  Intrinsics.checkNotNullExpressionValue(this.level, "level");
                  AircraftDesignationData var20 = var19.get(var26);
                  UUID var27 = this.getAircraft().getUUID();
                  Intrinsics.checkNotNullExpressionValue(var27, "getUUID(...)");
                  AircraftDesignationData.Point var21 = var20.get(var27);
                  this.pointA = var21 != null ? var21.getPosition() : null;
                  this.checkCase("server pod ray paints terrain", this.pointA != null);
                  break;
               case 176:
                  JsonObject var24 = this.json("{\"Pair\":\"outer\"}");
                  Intrinsics.checkNotNullExpressionValue(var24, "json(...)");
                  request$default(this, "FIRE", var24, false, false, 12, null);
                  Iterable var18 = this.level.getAllEntities();
                  Intrinsics.checkNotNullExpressionValue(var18, "getAllEntities(...)");
                  Iterable var12 = var18;
                  int $i$f$filter = 0;
                  var destination$iv$iv = new ArrayList();
                  int $i$f$filterTo = 0;

                  for (Object element$iv$iv : var12) {
                     Entity it = (Entity)element$iv$iv;
                     int $i$a$_filter_AircraftArmamentDiagnostics$Run$tick$1 = 0;
                     if (it.getPersistentData().hasUUID("BvpLaserAircraft")
                        && Intrinsics.areEqual(it.getPersistentData().getUUID("BvpLaserAircraft"), this.getAircraft().getUUID())) {
                        destination$iv$iv.add(element$iv$iv);
                     }
                  }

                  this.launched = CollectionsKt.toList((List)destination$iv$iv);
                  this.checkCase("laser launch spawns a tagged missile", this.launched.size() == 1);
                  this.checkCase("missile sees designated point", Intrinsics.areEqual(AircraftArmamentManager.laserTarget(this.launched.get(0)), this.pointA));
                  break;
               case 178:
                  Vec3 pointB;
                  boolean var23;
                  label158: {
                     JsonObject var22 = this.json("{\"Pod\":true,\"Yaw\":60,\"Pitch\":80}");
                     Intrinsics.checkNotNullExpressionValue(var22, "json(...)");
                     request$default(this, "DESIGNATE", var22, false, false, 12, null);
                     AircraftDesignationData.Companion var10000 = AircraftDesignationData.Companion;
                     ServerLevel var10001 = this.level;
                     Intrinsics.checkNotNullExpressionValue(this.level, "level");
                     AircraftDesignationData var14 = var10000.get(var10001);
                     UUID var17 = this.getAircraft().getUUID();
                     Intrinsics.checkNotNullExpressionValue(var17, "getUUID(...)");
                     AircraftDesignationData.Point var15 = var14.get(var17);
                     pointB = var15 != null ? var15.getPosition() : null;
                     if (pointB != null) {
                        Vec3 var10003 = this.pointA;
                        Intrinsics.checkNotNull(this.pointA);
                        if (pointB.distanceTo(var10003) > 2.0) {
                           var23 = true;
                           break label158;
                        }
                     }

                     var23 = false;
                  }

                  this.checkCase("repaint changes point", var23);
                  this.checkCase(
                     "in-flight missile follows new designation", Intrinsics.areEqual(AircraftArmamentManager.laserTarget(this.launched.get(0)), pointB)
                  );
                  break;
               case 181:
                  request$default(this, "CLEAR_POINT", null, false, false, 14, null);
                  this.checkCase("explicit clear stops point guidance", AircraftArmamentManager.laserTarget(this.launched.get(0)) == null);
                  break;
               case 184:
                  JsonObject var10002 = this.json("{\"Pod\":true,\"Yaw\":-60,\"Pitch\":80}");
                  Intrinsics.checkNotNullExpressionValue(var10002, "json(...)");
                  request$default(this, "DESIGNATE", var10002, false, false, 12, null);
                  this.checkCase("new designation resumes guidance", AircraftArmamentManager.laserTarget(this.launched.get(0)) != null);
                  break;
               case 187:
                  this.player.stopRiding();
                  this.checkCase("uncrewed carrier retains missile target", AircraftArmamentManager.laserTarget(this.launched.get(0)) != null);
                  this.getAircraft().discard();
                  this.checkCase("removed carrier retains missile target", AircraftArmamentManager.laserTarget(this.launched.get(0)) != null);
                  return true;
            }

            return false;
         }
      }

      public final void finish(@Nullable Exception error) {
         if (error != null) {
            JsonArray var10000 = this.results;
            JsonObject output = new JsonObject();
            JsonArray var11 = var10000;
            int $i$a$_also_AircraftArmamentDiagnostics$Run$finish$1 = 0;
            output.addProperty("error", error.toString());
            output.addProperty("pass", false);
            var11.add((JsonElement)output);
         }

         try {
            if (this.aircraft != null) {
               Iterable var31 = this.level.getAllEntities();
               Intrinsics.checkNotNullExpressionValue(var31, "getAllEntities(...)");
               Iterable $this$filter$iv = var31;
               int $i$f$filter = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$filterTo = 0;

               for (Object element$iv$iv : $this$filter$iv) {
                  Entity it = (Entity)element$iv$iv;
                  int $i$a$_filter_AircraftArmamentDiagnostics$Run$finish$2 = 0;
                  if (it.getPersistentData().hasUUID("BvpLaserAircraft")
                     && Intrinsics.areEqual(it.getPersistentData().getUUID("BvpLaserAircraft"), this.getAircraft().getUUID())) {
                     destination$iv$iv.add(element$iv$iv);
                  }
               }

               $this$filter$iv = CollectionsKt.toList((List)destination$iv$iv);
               $i$f$filter = 0;

               for (Object element$iv : $this$filter$iv) {
                  Entity p0 = (Entity)element$iv;
                  int $i$a$_forEach_AircraftArmamentDiagnostics$Run$finish$3 = 0;
                  p0.discard();
               }

               if (this.player.getVehicle() == this.getAircraft()) {
                  this.player.stopRiding();
               }

               this.getAircraft().discard();
            }

            if (this.restore != null) {
               this.restore.invoke();
            }

            if (this.gunInstalled) {
               if (this.previousGun != null) {
                  DefaultGunData it = this.previousGun;
                  int $i$a$_let_AircraftArmamentDiagnostics$Run$finish$4 = 0;
                  ((Map)CustomData.GUN_DATA).put("bvp_diagnostics:laser", it);
               } else {
                  CustomData.GUN_DATA.remove("bvp_diagnostics:laser");
               }
            }

            this.player.getPersistentData().put("BvpAircraftPresets", (Tag)this.oldPresets);
            this.player.teleportTo(this.level, this.oldPosition.x, this.oldPosition.y, this.oldPosition.z, this.oldYaw, this.oldPitch);
            if (this.oldVehicle != null ? this.oldVehicle.isAlive() : false) {
               this.player.startRiding(this.oldVehicle, true);
            }

            for (Entry var19 : (java.util.Set<Entry>)(java.util.Set)this.blocks.entrySet()) {
               BlockPos pos = (BlockPos)var19.getKey();
               BlockState state = (BlockState)var19.getValue();
               this.level.setBlock(pos, state, 3);
            }
         } finally {
            JsonObject var20 = new JsonObject();
            int $i$a$_also_AircraftArmamentDiagnostics$Run$finish$output$1 = 0;
            var20.addProperty("status", error != null ? "FAIL" : (this.preview ? "PREVIEW_CLOSED" : "PASS"));
            var20.add("cases", (JsonElement)this.results);
            Path path = Path.of(this.preview ? "aircraft-armament-preview.json" : "aircraft-armament-acceptance.json");
            try {
               Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)var20));
            } catch (java.io.IOException e) {
               throw new java.io.UncheckedIOException(e);
            }
            this.player.sendSystemMessage((Component)Component.literal("Aircraft armament acceptance: " + var20.get("status").getAsString()));
         }
      }

      private static final DefaultGunData prepare$lambda$2(DefaultGunData $nativeGun) {
         Intrinsics.checkNotNullParameter($nativeGun, "$nativeGun");
         return $nativeGun;
      }
   }
}
