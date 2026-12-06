package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombFlight;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombLauncher;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPredictor;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombRetarder;
import com.atsuishio.superbwarfare.api.aircraft.AircraftMountSweep;
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class BombImpactPredictorDiagnostics {
   @NotNull
   public static final BombImpactPredictorDiagnostics INSTANCE = new BombImpactPredictorDiagnostics();
   @NotNull
   private static final String STORE = "berts_vehicle_pack:fab_250";
   private static final double PASS_MISS_BLOCKS = 0.5;
   @Nullable
   private static BombImpactPredictorDiagnostics.Run active;
   @NotNull
   private static final List<BombImpactPredictorDiagnostics.Case> CASES;

   private BombImpactPredictorDiagnostics() {
   }

   @SubscribeEvent
   public static void __sub_commands_1(@NotNull RegisterCommandsEvent event) {
      INSTANCE.commands(event);
   }

   public final void commands(@NotNull RegisterCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) {
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_bomb_ccip_test")
                     .requires(BombImpactPredictorDiagnostics::commands$lambda$0))
                  .executes(BombImpactPredictorDiagnostics::commands$lambda$1)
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
            BombImpactPredictorDiagnostics.Run run = active;

            try {
               if (run.tick()) {
                  this.finish(null);
               }
            } catch (Exception var4) {
               this.finish(var4);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_impact_3(@NotNull ProjectileImpactEvent event) {
      INSTANCE.impact(event);
   }

   public final void impact(@NotNull ProjectileImpactEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         BombImpactPredictorDiagnostics.Run run = active;
         if (event.getEntity() == run.getBomb() && event.getRayTraceResult().getType() == Type.BLOCK && run.getImpact() == null) {
            run.setImpact(event.getRayTraceResult().getLocation());
            BombImpactPredictorDiagnostics.Run var10000 = run;
            HitResult var3 = event.getRayTraceResult();
            BlockHitResult var10001 = var3 instanceof BlockHitResult ? (BlockHitResult)var3 : null;
            String var8;
            if ((var3 instanceof BlockHitResult ? (BlockHitResult)var3 : null) != null) {
               BlockHitResult hit = var10001;
               int $i$a$_let_BombImpactPredictorDiagnostics$impact$1 = 0;
               ResourceLocation var7 = ForgeRegistries.BLOCKS.getKey(run.getLevel().getBlockState(hit.getBlockPos()).getBlock());
               var8 = var7 != null ? var7.toString() : null;
               var10000 = run;
            } else {
               var8 = null;
            }

            var10000.setImpactBlock(var8);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stop_4(@NotNull ServerStoppingEvent event) {
      INSTANCE.stop(event);
   }

   public final void stop(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         this.finish(new IllegalStateException("Server stopped"));
      }
   }

   private final void finish(Exception error) {
      BombImpactPredictorDiagnostics.Run run = active;
      active = null;
      if (run != null) {
         run.finish(error);
      }
   }

   private static final boolean commands$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$1(CommandContext it) {
      MinecraftServer s = ((CommandSourceStack)it.getSource()).getServer();
      ServerLevel var10000 = s.getLevel(Level.OVERWORLD);
      if (var10000 == null) {
         return 0;
      } else {
         ServerLevel level = var10000;
         ServerPlayer online = ((CommandSourceStack)it.getSource()).getPlayer();
         boolean valid = online != null
            ? Intrinsics.areEqual(online.getGameProfile().getName(), "BvpDiagnostics") && s.getPlayerCount() == 1
            : s.getPlayerCount() == 0;
         if (active == null
            && valid
            && s.isDedicatedServer()
            && !s.usesAuthentication()
            && Intrinsics.areEqual(s.getLocalIp(), "127.0.0.1")
            && s.getPort() == 25579
            && Files.isRegularFile(s.getWorldPath(LevelResource.ROOT).resolve("sbw-disposable-tests.marker"))) {
            BombImpactPredictorDiagnostics.Run var7;
            ServerPlayer var10003 = online;
            if (online == null) {
               String var6 = "BvpDiagnostics";
               byte[] var10006 = var6.getBytes(Charsets.UTF_8);
               Intrinsics.checkNotNullExpressionValue(var10006, "getBytes(...)");
               var10003 = (ServerPlayer)FakePlayerFactory.get(level, new GameProfile(UUID.nameUUIDFromBytes(var10006), "BvpDiagnostics"));
            }

            ServerPlayer var5 = var10003;
            Intrinsics.checkNotNull(var5);
            var7 = new BombImpactPredictorDiagnostics.Run(level, var5);
            active = var7;
            return 1;
         } else {
            return 0;
         }
      }
   }

   static {
      BombImpactPredictorDiagnostics.Case[] var0 = new BombImpactPredictorDiagnostics.Case[]{
         new BombImpactPredictorDiagnostics.Case("level_4_bpt", 4.0, 0.0, 0.0, 150.0),
         new BombImpactPredictorDiagnostics.Case("level_8_bpt", 8.0, 0.0, 90.0, 150.0),
         new BombImpactPredictorDiagnostics.Case("climb_18_deg", 6.0, 18.0, 180.0, 120.0),
         new BombImpactPredictorDiagnostics.Case("dive_40_deg", 6.0, -40.0, 270.0, 200.0),
         new BombImpactPredictorDiagnostics.Case("low_40_agl", 5.0, 0.0, 45.0, 40.0),
         new BombImpactPredictorDiagnostics.Case("high_250_agl", 5.0, 0.0, 225.0, 250.0)
      };
      CASES = CollectionsKt.listOf(var0);
   }

      private static final class Case {
      @NotNull
      private final String name;
      private final double speed;
      private final double pitch;
      private final double yaw;
      private final double agl;

      public Case(@NotNull String name, double speed, double pitch, double yaw, double agl) {
         super();
         Intrinsics.checkNotNullParameter(name, "name");
         this.name = name;
         this.speed = speed;
         this.pitch = pitch;
         this.yaw = yaw;
         this.agl = agl;
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      public final double getSpeed() {
         return this.speed;
      }

      public final double getPitch() {
         return this.pitch;
      }

      public final double getYaw() {
         return this.yaw;
      }

      public final double getAgl() {
         return this.agl;
      }
   }

         private static final class Run {
      @NotNull
      private final ServerLevel level;
      @NotNull
      private final ServerPlayer player;
      @NotNull
      private final JsonArray results;
      @NotNull
      private final Set<ChunkPos> forced;
      private int index;
      private int waiting;
      @Nullable
      private Vec3 site;
      private double ground;
      @Nullable
      private AerialBombEntity bomb;
      @Nullable
      private Vec3 impact;
      @Nullable
      private String impactBlock;
      private int age;
      @Nullable
      private Vec3 viaHud;
      @Nullable
      private Vec3 viaTrace;
      private int failures;
      @NotNull
      private final JsonObject store;
      private final JsonObject bombData;
      private final double drag;

      public Run(@NotNull ServerLevel level, @NotNull ServerPlayer player) {
         super();
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(player, "player");
         this.level = level;
         this.player = player;
         this.results = new JsonArray();
         this.forced = new LinkedHashSet<>();
         JsonObject var10001 = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation("berts_vehicle_pack:fab_250"));
         if (var10001 == null) {
            throw new IllegalStateException("Real authored bomb missing".toString());
         } else {
            this.store = var10001;
            this.bombData = this.store.getAsJsonObject("Bomb");
            this.drag = this.bombData.get("DragMultiplier").getAsDouble();
         }
      }

      @NotNull
      public final ServerLevel getLevel() {
         return this.level;
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      @NotNull
      public final JsonArray getResults() {
         return this.results;
      }

      @NotNull
      public final Set<ChunkPos> getForced() {
         return this.forced;
      }

      public final int getIndex() {
         return this.index;
      }

      public final void setIndex(int var1) {
         this.index = var1;
      }

      public final int getWaiting() {
         return this.waiting;
      }

      public final void setWaiting(int var1) {
         this.waiting = var1;
      }

      @Nullable
      public final Vec3 getSite() {
         return this.site;
      }

      public final void setSite(@Nullable Vec3 var1) {
         this.site = var1;
      }

      public final double getGround() {
         return this.ground;
      }

      public final void setGround(double var1) {
         this.ground = var1;
      }

      @Nullable
      public final AerialBombEntity getBomb() {
         return this.bomb;
      }

      public final void setBomb(@Nullable AerialBombEntity var1) {
         this.bomb = var1;
      }

      @Nullable
      public final Vec3 getImpact() {
         return this.impact;
      }

      public final void setImpact(@Nullable Vec3 var1) {
         this.impact = var1;
      }

      @Nullable
      public final String getImpactBlock() {
         return this.impactBlock;
      }

      public final void setImpactBlock(@Nullable String var1) {
         this.impactBlock = var1;
      }

      public final int getAge() {
         return this.age;
      }

      public final void setAge(int var1) {
         this.age = var1;
      }

      @Nullable
      public final Vec3 getViaHud() {
         return this.viaHud;
      }

      public final void setViaHud(@Nullable Vec3 var1) {
         this.viaHud = var1;
      }

      @Nullable
      public final Vec3 getViaTrace() {
         return this.viaTrace;
      }

      public final void setViaTrace(@Nullable Vec3 var1) {
         this.viaTrace = var1;
      }

      public final int getFailures() {
         return this.failures;
      }

      public final void setFailures(int var1) {
         this.failures = var1;
      }

      @NotNull
      public final JsonObject getStore() {
         return this.store;
      }

      public final JsonObject getBombData() {
         return this.bombData;
      }

      public final double getDrag() {
         return this.drag;
      }

      @NotNull
      public final Vec3 direction(@NotNull BombImpactPredictorDiagnostics.Case caseVal) {
         Intrinsics.checkNotNullParameter(caseVal, "case");
         double yaw = Math.toRadians(caseVal.getYaw());
         double pitch = Math.toRadians(caseVal.getPitch());
         return new Vec3(-Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
      }

      @NotNull
      public final BlockPos siteOf(int number) {
         return new BlockPos(2048 + number * 4096, 0, 2048);
      }

      public final void force(@NotNull ChunkPos chunk) {
         Intrinsics.checkNotNullParameter(chunk, "chunk");

         for (int dx = -1; dx < 2; dx++) {
            for (int dz = -1; dz < 2; dz++) {
               ChunkPos near = new ChunkPos(chunk.x + dx, chunk.z + dz);
               if (this.forced.add(near)) {
                  this.level.setChunkForced(near.x, near.z, true);
               }
            }
         }
      }

      public final void prepare(@NotNull BombImpactPredictorDiagnostics.Case caseVal) {
         Intrinsics.checkNotNullParameter(caseVal, "case");
         BlockPos base = this.siteOf(this.index);
         this.force(new ChunkPos(base));
         this.ground = this.level.getChunk(base).getHeight(Types.MOTION_BLOCKING, base.getX(), base.getZ()) + 1.0;
         Vec3 origin = new Vec3(base.getX() + 0.5, this.ground + caseVal.getAgl(), base.getZ() + 0.5);
         AircraftBombPredictor $this$forEach$iv = AircraftBombPredictor.INSTANCE;
         Vec3 var10000 = this.direction(caseVal).scale(caseVal.getSpeed());
         Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
         Vec3 $i$f$forEach = AircraftBombFlight.initialMotion(var10000);
         JsonObject var30 = this.bombData;
         Intrinsics.checkNotNullExpressionValue(this.bombData, "bombData");
         double gravity$iv = AircraftBombPredictor.entityGravity(var30);
         double it = this.drag;
         AircraftBombRetarder retarder$iv = null;
         int $i$f$trace$superbwarfare = 0;
         double var12 = origin.x;
         if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
            var12 = origin.y;
            if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
               var12 = origin.z;
               if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
                  var12 = $i$f$forEach.x;
                  if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
                     var12 = $i$f$forEach.y;
                     if (!Double.isInfinite(var12) && !Double.isNaN(var12)) {
                        var12 = $i$f$forEach.z;
                        if (!Double.isInfinite(var12)
                           && !Double.isNaN(var12)
                           && !Double.isInfinite(gravity$iv)
                           && !Double.isNaN(gravity$iv)
                           && !Double.isInfinite(it)
                           && !Double.isNaN(it)) {
                           Vec3 point$iv = origin;
                           Vec3 velocity$iv = $i$f$forEach;

                           for (int tick$iv = 0; tick$iv < 600; tick$iv++) {
                              Vec3 next$iv = point$iv.add(velocity$iv);
                              Intrinsics.checkNotNull(next$iv);
                              int $i$a$_trace$superbwarfare$default_BombImpactPredictorDiagnostics$Run$prepare$1 = 0;
                              this.force(new ChunkPos(BlockPos.containing((Position)next$iv)));
                              AircraftBombPredictor.Hit hit$iv = next$iv.y < this.ground - 64.0
                                 ? AircraftBombPredictor.Hit.UNKNOWN
                                 : AircraftBombPredictor.Hit.NONE;
                              if (hit$iv == AircraftBombPredictor.Hit.UNKNOWN) {
                                 break;
                              }

                              if (hit$iv.getPoint() != null) {
                                 hit$iv.getPoint();
                                 break;
                              }

                              point$iv = next$iv;
                              velocity$iv = AircraftBombFlight.afterPredictedAirStep(velocity$iv, gravity$iv, it, retarder$iv);
                           }
                        }
                     }
                  }
               }
            }
         }

         Iterable $this$forEach$ivx = this.forced;
         int $i$f$forEachx = 0;

         for (Object element$iv : $this$forEach$ivx) {
            ChunkPos itx = (ChunkPos)element$iv;
            int $i$a$_forEach_BombImpactPredictorDiagnostics$Run$prepare$2 = 0;
            this.level.getChunk(itx.x, itx.z);
         }

         this.site = origin;
         this.waiting = 0;
      }

      public final void release(@NotNull BombImpactPredictorDiagnostics.Case caseVal, @NotNull Vec3 origin) {
         Intrinsics.checkNotNullParameter(caseVal, "case");
         Intrinsics.checkNotNullParameter(origin, "origin");
         EntityType var10000 = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("berts_vehicle_pack:su_25"));
         Entity mount = var10000 != null ? var10000.create((Level)this.level) : null;
         VehicleEntity var69 = mount instanceof VehicleEntity ? (VehicleEntity)mount : null;
         if ((mount instanceof VehicleEntity ? (VehicleEntity)mount : null) == null) {
            throw new IllegalStateException("Carrier unavailable".toString());
         } else {
            VehicleEntity plane = var69;
            plane.setPos(origin);
            plane.setYRot((float)caseVal.getYaw());
            plane.yRotO = plane.getYRot();
            plane.setXRot((float)(-caseVal.getPitch()));
            plane.xRotO = plane.getXRot();
            plane.setDeltaMovement(this.direction(caseVal).scale(caseVal.getSpeed()));
            if (!this.level.addFreshEntity(plane)) {
               int $i$a$_check_BombImpactPredictorDiagnostics$Run$release$1 = 0;
               String var33 = "Carrier refused";
               throw new IllegalStateException(var33.toString());
            } else {
               JsonObject var70 = AircraftArmamentManager.definition(plane);
               if (var70 == null) {
                  throw new IllegalStateException("Carrier has no armament definition".toString());
               } else {
                  Object var74 = null;
                  JsonObject definition = var70;
                  Iterable $this$firstOrNull$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
                  int $i$f$firstOrNull = 0;
                  Iterator _itMount = $this$firstOrNull$iv.iterator();

                  while (true) {
                     if (!_itMount.hasNext()) {
                        var74 = null;
                        break;
                     }

                     Object element$iv = _itMount.next();
                     JsonObject pair = (JsonObject)element$iv;
                     int $i$a$_firstOrNull_BombImpactPredictorDiagnostics$Run$release$mount$1 = 0;
                     JsonArray var71 = pair.getAsJsonArray("AllowedStores");
                     boolean var73;
                     if (var71 != null) {
                        Iterable $this$any$iv = (Iterable)var71;
                        int $i$f$any = 0;
                        boolean var72;
                        if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                           var72 = false;
                        } else {
                           Iterator $i$f$filterIsInstanceTo = $this$any$iv.iterator();

                           while (true) {
                              if (!$i$f$filterIsInstanceTo.hasNext()) {
                                 var72 = false;
                                 break;
                              }

                              Object element$ivx = $i$f$filterIsInstanceTo.next();
                              JsonElement it = (JsonElement)element$ivx;
                              int $i$a$_any_BombImpactPredictorDiagnostics$Run$release$mount$1$1 = 0;
                              if (Intrinsics.areEqual(it.getAsString(), "berts_vehicle_pack:fab_250")) {
                                 var72 = true;
                                 break;
                              }
                           }
                        }

                        var73 = var72;
                     } else {
                        var73 = false;
                     }

                     if (var73) {
                        var74 = element$iv;
                        break;
                     }
                  }

                  JsonObject var75 = (JsonObject)var74;
                  if ((JsonObject)var74 == null) {
                     throw new IllegalStateException("No su_25 mount carries berts_vehicle_pack:fab_250".toString());
                  } else {
                     net.minecraft.world.phys.Vec3 mountPoint = null;
                     Vec3 var77 = null;
                     Vec3 offset = null;
                     label193: {
                        JsonObject mountx = var75;
                        String key = mountx.get("Id").getAsString();
                        CompoundTag var35 = new CompoundTag();
                        int $i$a$_also_BombImpactPredictorDiagnostics$Run$release$selections$1 = 0;
                        var35.putString(key, "berts_vehicle_pack:fab_250");
                        CompoundTag var76 = plane.getPersistentData();
                        CompoundTag var36 = new CompoundTag();
                        String var29 = "BvpAircraftArmament";
                        CompoundTag var28 = var76;
                        $i$a$_also_BombImpactPredictorDiagnostics$Run$release$selections$1 = 0;
                        var36.put("Selections", (Tag)var35);
                        Unit var30 = Unit.INSTANCE;
                        var28.put(var29, (Tag)var36);
                        mountPoint = AircraftMountSweep.Companion
                           .position(
                              mountx,
                              0,
                              AircraftPylonRacks.INSTANCE.launchPosition(mountx, this.store, 1, 0, "berts_vehicle_pack:fab_250"),
                              plane.getDeltaMovement().length()
                           );
                        offset = AircraftPylonRacks.INSTANCE.launchOffset(mountx, this.store, 1, 0, "berts_vehicle_pack:fab_250");
                        this.viaHud = AircraftBombPredictor.predictImpact$default(plane, "AircraftStore:" + key, null, 4, null);
                        Vec3 var10001 = mountPoint.add(offset);
                        Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
                        Vec3 launchPoint = AircraftBombFlight.launchOrigin(plane, var10001);
                        AircraftBombPredictor var42 = AircraftBombPredictor.INSTANCE;
                        var10001 = plane.getDeltaMovement();
                        Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
                        Vec3 var45 = AircraftBombFlight.initialMotion(var10001);
                        JsonObject var79 = this.bombData;
                        Intrinsics.checkNotNullExpressionValue(this.bombData, "bombData");
                        double var50 = AircraftBombPredictor.entityGravity(var79);
                        double var54 = this.drag;
                        AircraftBombRetarder retarder$iv = null;
                        int $i$f$trace$superbwarfare = 0;
                        double var19 = launchPoint.x;
                        if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                           var19 = launchPoint.y;
                           if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                              var19 = launchPoint.z;
                              if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                                 var19 = var45.x;
                                 if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                                    var19 = var45.y;
                                    if (!Double.isInfinite(var19) && !Double.isNaN(var19)) {
                                       var19 = var45.z;
                                       if (!Double.isInfinite(var19)
                                          && !Double.isNaN(var19)
                                          && !Double.isInfinite(var50)
                                          && !Double.isNaN(var50)
                                          && !Double.isInfinite(var54)
                                          && !Double.isNaN(var54)) {
                                          Vec3 point$iv = launchPoint;
                                          Vec3 velocity$iv = var45;

                                          for (int tick$iv = 0; tick$iv < 600; tick$iv++) {
                                             Vec3 next$iv = point$iv.add(velocity$iv);
                                             Intrinsics.checkNotNull(next$iv);
                                             int $i$a$_trace$superbwarfare$default_BombImpactPredictorDiagnostics$Run$release$3 = 0;
                                             AircraftBombPredictor.Hit hit$iv = AircraftBombPredictor.terrainSegment(
                                                (Level)this.level, point$iv, next$iv, plane
                                             );
                                             if (hit$iv == AircraftBombPredictor.Hit.UNKNOWN) {
                                                var77 = null;
                                                break label193;
                                             }

                                             if (hit$iv.getPoint() != null) {
                                                var77 = hit$iv.getPoint();
                                                break label193;
                                             }

                                             point$iv = next$iv;
                                             velocity$iv = AircraftBombFlight.afterPredictedAirStep(velocity$iv, var50, var54, retarder$iv);
                                          }

                                          var77 = null;
                                          break label193;
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        var77 = null;
                     }

                     this.viaTrace = var77;
                     if (!AircraftBombLauncher.launch(plane, this.player, mountPoint, this.store, null, offset)) {
                        int $i$a$_check_BombImpactPredictorDiagnostics$Run$release$4 = 0;
                        String var49 = "Launch refused";
                        throw new IllegalStateException(var49.toString());
                     } else {
                        Iterable var80 = this.level.getAllEntities();
                        Intrinsics.checkNotNullExpressionValue(var80, "getAllEntities(...)");
                        Iterable var43 = var80;
                        int $i$f$filterIsInstance = 0;
                        var destination$iv$iv = new ArrayList();
                        int $i$f$filterIsInstanceTo = 0;

                        for (Object element$iv$iv : var43) {
                           if (element$iv$iv instanceof AerialBombEntity) {
                              destination$iv$iv.add(element$iv$iv);
                           }
                        }

                        var43 = (List)destination$iv$iv;
                        $i$f$filterIsInstance = 0;
                        Object single$iv = null;
                        boolean found$iv = false;

                        for (Object element$ivx : var43) {
                           AerialBombEntity it = (AerialBombEntity)element$ivx;
                           int $i$a$_single_BombImpactPredictorDiagnostics$Run$release$5 = 0;
                           if (it.getPersistentData().hasUUID("BvpBombAircraft")
                              && Intrinsics.areEqual(it.getPersistentData().getUUID("BvpBombAircraft"), plane.getUUID())) {
                              if (found$iv) {
                                 throw new IllegalArgumentException("Collection contains more than one matching element.");
                              }

                              single$iv = element$ivx;
                              found$iv = true;
                           }
                        }

                        if (!found$iv) {
                           throw new NoSuchElementException("Collection contains no element matching the predicate.");
                        } else {
                           this.bomb = (AerialBombEntity)single$iv;
                           plane.discard();
                        }
                     }
                  }
               }
            }
         }
      }

      public final boolean tick() {
         if (this.index >= BombImpactPredictorDiagnostics.CASES.size()) {
            return true;
         } else {
            BombImpactPredictorDiagnostics.Case caseVal = BombImpactPredictorDiagnostics.CASES.get(this.index);
            AerialBombEntity shot = this.bomb;
            if (shot == null) {
               if (this.site == null) {
                  this.prepare(caseVal);
                  return false;
               } else {
                  var $this$all$iv = this.forced;
                  int $i$f$all = 0;
                  boolean var10000;
                  if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                     var10000 = true;
                  } else {
                     Iterator var6 = $this$all$iv.iterator();

                     while (true) {
                        if (!var6.hasNext()) {
                           var10000 = true;
                           break;
                        }

                        Object element$iv = var6.next();
                        ChunkPos it = (ChunkPos)element$iv;
                        int $i$a$_all_BombImpactPredictorDiagnostics$Run$tick$ready$1 = 0;
                        if (!this.level.isPositionEntityTicking(it.getWorldPosition())) {
                           var10000 = false;
                           break;
                        }
                     }
                  }

                  boolean ready = var10000;
                  if (!ready) {
                     this.waiting++;
                     if (this.waiting >= 1200) {
                        $i$f$all = 0;
                        String var15 = "Chunks never reached entity ticking";
                        throw new IllegalStateException(var15.toString());
                     } else {
                        return false;
                     }
                  } else {
                     this.impact = null;
                     this.impactBlock = null;
                     this.age = 0;
                     Vec3 var10002 = this.site;
                     Intrinsics.checkNotNull(this.site);
                     this.release(caseVal, var10002);
                     return false;
                  }
               }
            } else {
               int ready = this.age++;
               if (!shot.isRemoved()) {
                  if (this.age >= 620) {
                     int $i$a$_check_BombImpactPredictorDiagnostics$Run$tick$2 = 0;
                     String var12 = caseVal.getName() + ": bomb outlived its 600-tick life";
                     throw new IllegalStateException(var12.toString());
                  } else {
                     return false;
                  }
               } else {
                  this.record(caseVal);
                  this.bomb = null;
                  this.site = null;
                  ready = this.index++;
                  return false;
               }
            }
         }
      }

      public final double horizontal(@NotNull Vec3 a, @NotNull Vec3 b) {
         Intrinsics.checkNotNullParameter(a, "a");
         Intrinsics.checkNotNullParameter(b, "b");
         return a.subtract(b).horizontalDistance();
      }

      public final void record(@NotNull BombImpactPredictorDiagnostics.Case caseVal) {
         Intrinsics.checkNotNullParameter(caseVal, "case");
         Vec3 actual = this.impact;
         JsonObject out = new JsonObject();
         out.addProperty("case", caseVal.getName());
         out.addProperty("speedBlocksPerTick", caseVal.getSpeed());
         out.addProperty("pitchDegrees", caseVal.getPitch());
         out.addProperty("yawDegrees", caseVal.getYaw());
         out.addProperty("releaseAgl", caseVal.getAgl());
         out.addProperty("flightTicks", this.age);
         record$vec(out, "predictedPredictImpact", this.viaHud);
         record$vec(out, "predictedTrace", this.viaTrace);
         record$vec(out, "actualImpact", actual);
         out.addProperty("impactBlock", this.impactBlock);
         double var10000;
         if (actual != null && this.viaHud != null) {
            Vec3 var10002 = this.viaHud;
            Intrinsics.checkNotNull(this.viaHud);
            var10000 = this.horizontal(actual, var10002);
         } else {
            var10000 = Double.NaN;
         }

         double hud = var10000;
         if (actual != null && this.viaTrace != null) {
            Vec3 var11 = this.viaTrace;
            Intrinsics.checkNotNull(this.viaTrace);
            var10000 = this.horizontal(actual, var11);
         } else {
            var10000 = Double.NaN;
         }

         double trace = var10000;
         if (!Double.isInfinite(hud) && !Double.isNaN(hud)) {
            out.addProperty("horizontalMissPredictImpact", hud);
         }

         if (!Double.isInfinite(trace) && !Double.isNaN(trace)) {
            out.addProperty("horizontalMissTrace", trace);
         }

         boolean pass = hud < 0.5 && trace < 0.5;
         out.addProperty("pass", pass);
         if (!pass) {
            int var9 = this.failures++;
         }

         this.results.add((JsonElement)out);
      }

      public final void finish(@Nullable Exception error) {
         if (this.bomb != null) {
            AerialBombEntity it = this.bomb;
            Entity p0 = (Entity)it;
            int $i$a$_takeUnless_BombImpactPredictorDiagnostics$Run$finish$1 = 0;
            AerialBombEntity var10000 = !p0.isRemoved() ? it : null;
            if (var10000 != null) {
               var10000.discard();
            }
         }

         Iterable $this$forEach$iv = this.forced;
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            ChunkPos it = (ChunkPos)element$iv;
            int $i$a$_forEach_BombImpactPredictorDiagnostics$Run$finish$2 = 0;
            this.level.setChunkForced(it.x, it.z, false);
         }

         JsonObject var8 = new JsonObject();
         int $i$a$_also_BombImpactPredictorDiagnostics$Run$finish$out$1 = 0;
         var8.addProperty("status", error == null && this.failures == 0 && this.results.size() == BombImpactPredictorDiagnostics.CASES.size() ? "PASS" : "FAIL");
         var8.addProperty("store", "berts_vehicle_pack:fab_250");
         var8.addProperty("carrier", "berts_vehicle_pack:su_25");
         var8.addProperty("passMissBlocks", 0.5);
         var8.add("cases", (JsonElement)this.results);
         if (error != null) {
            int $i$a$_let_BombImpactPredictorDiagnostics$Run$finish$out$1$1 = 0;
            var8.addProperty("error", error.toString());
         }

         try {
            Files.writeString(Path.of("bomb-ccip-accuracy.json"), new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)var8));
         } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
         }
         this.level.getServer().sendSystemMessage((Component)Component.literal("BOMB_CCIP_RESULT " + var8.get("status").getAsString()));
      }

      private static final void record$vec(JsonObject out, String name, Vec3 value) {
         JsonArray var3 = new JsonArray();
         int $i$a$_also_BombImpactPredictorDiagnostics$Run$record$vec$1 = 0;
         if (value != null) {
            int $i$a$_let_BombImpactPredictorDiagnostics$Run$record$vec$1$1 = 0;
            var3.add(value.x);
            var3.add(value.y);
            var3.add(value.z);
         }

         Unit var10 = Unit.INSTANCE;
         out.add(name, (JsonElement)var3);
      }
   }
}
