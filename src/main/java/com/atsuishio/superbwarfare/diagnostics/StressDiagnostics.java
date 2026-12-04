package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombLauncher;
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreWeapons;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.diagnostics.VehicleHitObserver;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class StressDiagnostics {
   @NotNull
   public static final StressDiagnostics INSTANCE = new StressDiagnostics();
   @NotNull
   private static final List<String> ground;
   @NotNull
   private static final List<String> air;
   @NotNull
   private static final List<String> softTargets;
   @NotNull
   private static final List<String> armourTargets;
   @NotNull
   private static final List<Pair<String, Integer>> schedule;
   @Nullable
   private static StressDiagnostics.Run active;
   private static final ThreadMXBean threads = ManagementFactory.getThreadMXBean();

   private StressDiagnostics() {
   }

   @SubscribeEvent
   public final void commands(@NotNull RegisterCommandsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")) {
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_stress").requires(StressDiagnostics::commands$lambda$0))
                  .then(Commands.argument("label", (ArgumentType)StringArgumentType.word()).executes(StressDiagnostics::commands$lambda$1))
            );
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_stress_stop").requires(StressDiagnostics::commands$lambda$2))
                  .executes(StressDiagnostics::commands$lambda$3)
            );
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public final void tickStart(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         StressDiagnostics.Run run = active;
         if (event.phase == net.minecraftforge.event.TickEvent.Phase.START && Intrinsics.areEqual(event.getServer(), run.getPlayer().server)) {
            run.setTickStartNanos(System.nanoTime());
            run.setTickStartCpu(this.cpu());

            try {
               run.hold();
            } catch (Exception var4) {
               run.finish("ERROR", var4.toString());
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public final void tickEnd(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         StressDiagnostics.Run run = active;
         if (event.phase == net.minecraftforge.event.TickEvent.Phase.END && Intrinsics.areEqual(event.getServer(), run.getPlayer().server)) {
            try {
               run.tick();
            } catch (Exception var4) {
               run.finish("ERROR", var4.toString());
            }
         }
      }
   }

   @SubscribeEvent
   public final void stopping(@NotNull ServerStoppingEvent event) {
      MinecraftServer var2;
      label19: {
         Intrinsics.checkNotNullParameter(event, "event");
         if (active != null) {
            ServerPlayer var10000 = active.getPlayer();
            if (var10000 != null) {
               var2 = var10000.server;
               break label19;
            }
         }

         var2 = null;
      }

      if (var2 == event.getServer()) {
         if (active != null) {
            active.finish("STOPPED", "Server stopping");
         }
      }
   }

   private final long cpu() {
      return threads.isCurrentThreadCpuTimeSupported() && threads.isThreadCpuTimeEnabled() ? threads.getCurrentThreadCpuTime() : -1L;
   }

   private final Map<String, Double> stats(List<Double> samples) {
      if (samples.isEmpty()) {
         return MapsKt.emptyMap();
      } else {
         List sorted = CollectionsKt.sorted(samples);
         Pair[] var3 = new Pair[]{
            TuplesKt.to("mean", CollectionsKt.averageOfDouble(sorted)),
            TuplesKt.to("p50", stats$pct(sorted, 0.5)),
            TuplesKt.to("p95", stats$pct(sorted, 0.95)),
            TuplesKt.to("p99", stats$pct(sorted, 0.99)),
            TuplesKt.to("max", CollectionsKt.last(sorted))
         };
         return MapsKt.linkedMapOf(var3);
      }
   }

   private static final boolean commands$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$1(CommandContext context) {
      String label = StringArgumentType.getString(context, "label");
      ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      if (active == null) {
         Intrinsics.checkNotNull(label);
         CharSequence run = label;
         if (new Regex("[A-Za-z0-9_-]{1,40}").matches(run)
            && player.getVehicle() == null
            && player.server.isDedicatedServer()
            && Intrinsics.areEqual(player.server.getLocalIp(), "127.0.0.1")) {
            Intrinsics.checkNotNull(player);
            StressDiagnostics.Run runx = new StressDiagnostics.Run(player, label);
            active = runx;

            try {
               runx.prepare();
            } catch (Exception var5) {
               runx.finish("ERROR", var5.toString());
            }

            return active != null ? 1 : 0;
         }
      }

      return 0;
   }

   private static final boolean commands$lambda$2(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$3(CommandContext it) {
      if (active != null) {
         active.finish("STOPPED", "Operator request");
      }

      return 1;
   }

   private static final double stats$pct(List<Double> sorted, double p) {
      return ((Number)sorted.get(RangesKt.coerceIn((int)(p * sorted.size()), 0, sorted.size() - 1))).doubleValue();
   }

   static {
      String[] var0 = new String[]{
         "t72b",
         "t90a",
         "m1a2_abrams_sep_v2",
         "leopard_2a4",
         "challenger_2",
         "leclerc_s1",
         "k2a1_black_panther",
         "ztz99a",
         "t80u_obr1985",
         "m1_abrams_elite",
         "bmp2",
         "bmp3m_elite",
         "m2_bradley",
         "cv9040_no_net",
         "marder_1a2",
         "btr80a",
         "lav25",
         "9k22_tunguska",
         "gepard",
         "zsu23_4"
      };
      ground = CollectionsKt.listOf(var0);
      var0 = new String[]{"f_16c", "su_25", "a_10", "f_15c", "su_27", "fa_18e", "mig_29", "su_35", "heli_ah_1g", "heli_mi_24p"};
      air = CollectionsKt.listOf(var0);
      var0 = new String[]{"bmp2", "btr80a", "m2_bradley", "lav25", "zsu23_4", "gepard", "marder_1a2", "9k22_tunguska", "heli_ah_1g", "f_16c"};
      softTargets = CollectionsKt.listOf(var0);
      var0 = new String[]{
         "t72b", "m1a2_abrams_sep_v2", "leopard_2a4", "t90a", "challenger_2", "leclerc_s1", "k2a1_black_panther", "ztz99a", "t80u_obr1985", "m1_abrams_elite"
      };
      armourTargets = CollectionsKt.listOf(var0);
      Pair[] var4 = new Pair[]{
         TuplesKt.to("empty", 60),
         TuplesKt.to("warmup", 300),
         TuplesKt.to("fleet", 600),
         TuplesKt.to("war", 1200),
         TuplesKt.to("ceasefire", 2400),
         TuplesKt.to("end", 2600)
      };
      schedule = CollectionsKt.listOf(var4);
   }

      private static final class Phase {
      @NotNull
      private final String name;
      @NotNull
      private final ArrayList<Double> wall;
      @NotNull
      private final ArrayList<Double> cpu;
      @NotNull
      private final ArrayList<Integer> projectiles;
      private int accepted;
      @NotNull
      private final LinkedHashMap<String, Integer> rejected;
      @NotNull
      private final LinkedHashMap<String, Integer> firedByType;

      public Phase(@NotNull String name) {
         super();
         Intrinsics.checkNotNullParameter(name, "name");
         this.name = name;
         this.wall = new ArrayList<>();
         this.cpu = new ArrayList<>();
         this.projectiles = new ArrayList<>();
         this.rejected = new LinkedHashMap<>();
         this.firedByType = new LinkedHashMap<>();
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      @NotNull
      public final ArrayList<Double> getWall() {
         return this.wall;
      }

      @NotNull
      public final ArrayList<Double> getCpu() {
         return this.cpu;
      }

      @NotNull
      public final ArrayList<Integer> getProjectiles() {
         return this.projectiles;
      }

      public final int getAccepted() {
         return this.accepted;
      }

      public final void setAccepted(int var1) {
         this.accepted = var1;
      }

      @NotNull
      public final LinkedHashMap<String, Integer> getRejected() {
         return this.rejected;
      }

      @NotNull
      public final LinkedHashMap<String, Integer> getFiredByType() {
         return this.firedByType;
      }

      @NotNull
      public final Map<String, Object> report() {
         Pair[] var1 = new Pair[9];
         var1[0] = TuplesKt.to("name", this.name);
         var1[1] = TuplesKt.to("ticks", this.wall.size());
         var1[2] = TuplesKt.to("tickWallMs", StressDiagnostics.INSTANCE.stats(this.wall));
         var1[3] = TuplesKt.to("tickCpuMs", StressDiagnostics.INSTANCE.stats(this.cpu));
         var1[4] = TuplesKt.to("msptMean", this.wall.isEmpty() ? 0.0 : CollectionsKt.sumOfDouble(this.wall) / this.wall.size());
         Pair[] var2 = new Pair[]{TuplesKt.to("mean", this.projectiles.isEmpty() ? 0.0 : CollectionsKt.averageOfInt(this.projectiles)), null};
         Integer var10006 = (Integer)CollectionsKt.maxOrNull(this.projectiles);
         var2[1] = TuplesKt.to("peak", var10006 != null ? var10006 : 0);
         var1[5] = TuplesKt.to("projectiles", MapsKt.linkedMapOf(var2));
         var1[6] = TuplesKt.to("shotsAccepted", this.accepted);
         var1[7] = TuplesKt.to("shotRejections", this.rejected);
         var1[8] = TuplesKt.to("acceptedByWeapon", this.firedByType);
         return MapsKt.linkedMapOf(var1);
      }
   }

         private static final class Run {
      @NotNull
      private final ServerPlayer player;
      @NotNull
      private final String label;
      private final MinecraftServer server;
      private final ServerLevel level;
      private final long started;
      @NotNull
      private final String startedUtc;
      @NotNull
      private final Vec3 origin;
      @NotNull
      private final LinkedHashMap<VehicleEntity, Vec3> fleet;
      @NotNull
      private final HashSet<VehicleEntity> aircraft;
      @NotNull
      private final ArrayList<StressDiagnostics.Run.Target> targets;
      @NotNull
      private final LinkedHashMap<String, Integer> kills;
      @NotNull
      private final LinkedHashMap<String, double[]> hits;
      @NotNull
      private final LinkedHashSet<ChunkPos> forced;
      @NotNull
      private final ArrayList<StressDiagnostics.Phase> phases;
      @NotNull
      private final ArrayList<String> notes;
      @Nullable
      private StressDiagnostics.Phase phase;
      private int age;
      @NotNull
      private final HashMap<Pair<VehicleEntity, String>, Double> credit;
      @NotNull
      private final HashMap<Pair<VehicleEntity, String>, Double> cadence;
      private long tickStartNanos;
      private long tickStartCpu;
      private boolean finished;
      private int lostFixtures;
      @NotNull
      private final HashMap<VehicleEntity, Integer> bombCursor;

      public Run(@NotNull ServerPlayer player, @NotNull String label) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(label, "label");
         this.player = player;
         this.label = label;
         this.server = this.player.server;
         this.level = this.player.serverLevel();
         this.started = System.nanoTime();
         String var10001 = Instant.now().toString();
         Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
         this.startedUtc = var10001;
         this.origin = new Vec3(Math.floor(this.player.getX()) + 8, Math.floor(this.player.getY()), Math.floor(this.player.getZ()) + 8);
         this.fleet = new LinkedHashMap<>();
         this.aircraft = new HashSet<>();
         this.targets = new ArrayList<>();
         this.kills = new LinkedHashMap<>();
         this.hits = new LinkedHashMap<>();
         this.forced = new LinkedHashSet<>();
         this.phases = new ArrayList<>();
         this.notes = new ArrayList<>();
         this.credit = new HashMap<>();
         this.cadence = new HashMap<>();
         this.tickStartCpu = -1L;
         this.bombCursor = new HashMap<>();
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      public final MinecraftServer getServer() {
         return this.server;
      }

      public final ServerLevel getLevel() {
         return this.level;
      }

      public final long getStarted() {
         return this.started;
      }

      @NotNull
      public final String getStartedUtc() {
         return this.startedUtc;
      }

      @NotNull
      public final Vec3 getOrigin() {
         return this.origin;
      }

      @NotNull
      public final LinkedHashMap<VehicleEntity, Vec3> getFleet() {
         return this.fleet;
      }

      @NotNull
      public final HashSet<VehicleEntity> getAircraft() {
         return this.aircraft;
      }

      @NotNull
      public final ArrayList<StressDiagnostics.Run.Target> getTargets() {
         return this.targets;
      }

      @NotNull
      public final LinkedHashMap<String, Integer> getKills() {
         return this.kills;
      }

      @NotNull
      public final LinkedHashMap<String, double[]> getHits() {
         return this.hits;
      }

      @NotNull
      public final LinkedHashSet<ChunkPos> getForced() {
         return this.forced;
      }

      @NotNull
      public final ArrayList<StressDiagnostics.Phase> getPhases() {
         return this.phases;
      }

      @NotNull
      public final ArrayList<String> getNotes() {
         return this.notes;
      }

      @Nullable
      public final StressDiagnostics.Phase getPhase() {
         return this.phase;
      }

      public final void setPhase(@Nullable StressDiagnostics.Phase var1) {
         this.phase = var1;
      }

      public final int getAge() {
         return this.age;
      }

      public final void setAge(int var1) {
         this.age = var1;
      }

      @NotNull
      public final HashMap<Pair<VehicleEntity, String>, Double> getCredit() {
         return this.credit;
      }

      @NotNull
      public final HashMap<Pair<VehicleEntity, String>, Double> getCadence() {
         return this.cadence;
      }

      public final long getTickStartNanos() {
         return this.tickStartNanos;
      }

      public final void setTickStartNanos(long var1) {
         this.tickStartNanos = var1;
      }

      public final long getTickStartCpu() {
         return this.tickStartCpu;
      }

      public final void setTickStartCpu(long var1) {
         this.tickStartCpu = var1;
      }

      public final boolean getFinished() {
         return this.finished;
      }

      public final void setFinished(boolean var1) {
         this.finished = var1;
      }

      public final int getLostFixtures() {
         return this.lostFixtures;
      }

      public final void setLostFixtures(int var1) {
         this.lostFixtures = var1;
      }

      public final void prepare() {
         int x = -10;
         int var2 = ProgressionUtilKt.getProgressionLastElement(-10, 190, 16);
         if (x <= var2) {
            while (true) {
               int z = -110;
               int var4 = ProgressionUtilKt.getProgressionLastElement(-110, 90, 16);
               if (z <= var4) {
                  while (true) {
                     this.force(this.origin.x + x, this.origin.z + z);
                     if (z == var4) {
                        break;
                     }

                     z += 16;
                  }
               }

               if (x == var2) {
                  break;
               }

               x += 16;
            }
         }

         BlockState var10007 = Blocks.STONE.defaultBlockState();
         Intrinsics.checkNotNullExpressionValue(var10007, "defaultBlockState(...)");
         this.fill(-10, -1, -110, 190, -1, 90, var10007);
         x = 0;
         var2 = ProgressionUtilKt.getProgressionLastElement(0, 24, 6);
         if (x <= var2) {
            while (true) {
               int var10005 = x + 5;
               var10007 = Blocks.AIR.defaultBlockState();
               Intrinsics.checkNotNullExpressionValue(var10007, "defaultBlockState(...)");
               this.fill(-10, x, -110, 190, var10005, 90, var10007);
               if (x == var2) {
                  break;
               }

               x += 6;
            }
         }

         var10007 = Blocks.BEDROCK.defaultBlockState();
         Intrinsics.checkNotNullExpressionValue(var10007, "defaultBlockState(...)");
         this.fill(-10, 0, 80, 190, 14, 80, var10007);
         var10007 = Blocks.BEDROCK.defaultBlockState();
         Intrinsics.checkNotNullExpressionValue(var10007, "defaultBlockState(...)");
         this.fill(-10, 0, -100, 190, 14, -100, var10007);
         this.observe();
         this.player.getAbilities().flying = true;
         this.player.getAbilities().invulnerable = true;
         this.player.onUpdateAbilities();
         this.log("setup", "READY");
      }

      public final void fill(int x0, int y0, int z0, int x1, int y1, int z1, @NotNull BlockState state) {
         Intrinsics.checkNotNullParameter(state, "state");
         BlockPos base = BlockPos.containing((Position)this.origin);

         for (BlockPos pos : BlockPos.betweenClosed(base.offset(x0, y0, z0), base.offset(x1, y1, z1))) {
            if (!Intrinsics.areEqual(this.level.getBlockState(pos), state)) {
               this.level.setBlock(pos, state, 2);
            }
         }
      }

      public final void force(double x, double z) {
         ChunkPos pos = new ChunkPos((int)Math.floor(x) >> 4, (int)Math.floor(z) >> 4);
         if (this.level.setChunkForced(pos.x, pos.z, true)) {
            this.forced.add(pos);
         }

         this.level.getChunk(pos.x, pos.z);
      }

      public final void observe() {
         this.player.stopRiding();
         this.player.teleportTo(this.level, this.origin.x + 45, this.origin.y + 26, this.origin.z - 42, 0.0F, 14.0F);
         this.player.setDeltaMovement(Vec3.ZERO);
      }

      public final void spawn() {
         Iterable $this$forEachIndexed$iv = StressDiagnostics.ground;
         int $i$f$forEachIndexed = 0;
         int index$iv = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int var6 = index$iv++;
            if (var6 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String id = (String)item$iv;
            int $i$a$_forEachIndexed_StressDiagnostics$Run$spawn$1 = 0;
            int row = var6 / 10;
            Vec3 point = this.origin.add(var6 % 10 * 9.0 + row * 4.5, 0.0, -row * 14.0);
            Intrinsics.checkNotNull(point);
            this.add(id, point, null);
         }

         $this$forEachIndexed$iv = StressDiagnostics.air;
         $i$f$forEachIndexed = 0;
         index$iv = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int var28 = index$iv++;
            if (var28 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String var31 = (String)item$iv;
            int $i$a$_forEachIndexed_StressDiagnostics$Run$spawn$2 = 0;
            Vec3 var10002 = this.origin.add(var28 * 9.0, 30.0, 40.0 + var28 % 2 * 18.0);
            Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
            this.add(var31, var10002, this.loadout(var31));
         }

         $this$forEachIndexed$iv = StressDiagnostics.softTargets;
         $i$f$forEachIndexed = 0;
         index$iv = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int var29 = index$iv++;
            if (var29 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String var32 = (String)item$iv;
            int $i$a$_forEachIndexed_StressDiagnostics$Run$spawn$3 = 0;
            ArrayList var39 = this.targets;
            Vec3 var10005 = this.origin.add(var29 * 9.0, 0.0, 45.0);
            Intrinsics.checkNotNullExpressionValue(var10005, "add(...)");
            var39.add(new StressDiagnostics.Run.Target(var32, var10005));
         }

         $this$forEachIndexed$iv = StressDiagnostics.armourTargets;
         $i$f$forEachIndexed = 0;
         index$iv = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int var30 = index$iv++;
            if (var30 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            String var33 = (String)item$iv;
            int $i$a$_forEachIndexed_StressDiagnostics$Run$spawn$4 = 0;
            ArrayList var41 = this.targets;
            Vec3 var42 = this.origin.add(var30 * 9.0 + 4.5, 0.0, 62.0);
            Intrinsics.checkNotNullExpressionValue(var42, "add(...)");
            var41.add(new StressDiagnostics.Run.Target(var33, var42));
         }

         Pair[] var15 = new Pair[]{TuplesKt.to("vehicles", this.fleet.size()), TuplesKt.to("aircraft", this.aircraft.size())};
         this.log("fleet", "SPAWNED", var15);
      }

      public final void add(@NotNull String id, @NotNull Vec3 point, @Nullable CompoundTag equipment) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(point, "point");
         EntityType type = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("berts_vehicle_pack", id));
         Entity var6 = type != null ? type.create((Level)this.level) : null;
         VehicleEntity vehicle = var6 instanceof VehicleEntity ? (VehicleEntity)var6 : null;
         if (vehicle == null) {
            this.notes.add("missing fixture " + id);
         } else {
            vehicle.load(new CompoundTag());
            if (equipment != null) {
               vehicle.getPersistentData().put("BvpAircraftArmament", (Tag)equipment);
               this.aircraft.add(vehicle);
            }

            vehicle.moveTo(point.x, point.y, point.z, 0.0F, 0.0F);
            vehicle.setInvulnerable(true);
            vehicle.addTag("bvp_stress_fixture");
            if (!this.level.addFreshEntity(vehicle)) {
               this.notes.add("insertion failed " + id);
            } else {
               this.fleet.put(vehicle, point);
            }
         }
      }

      @Nullable
      public final CompoundTag loadout(@NotNull String id) {
         Intrinsics.checkNotNullParameter(id, "id");
         JsonObject var10000 = AircraftArmamentRegistry.INSTANCE.getAircraft().get(new ResourceLocation("berts_vehicle_pack", id));
         if (var10000 == null) {
            return null;
         } else {
            JsonObject definition = var10000;
            CompoundTag selections = new CompoundTag();
            CompoundTag counts = new CompoundTag();
            Iterator var5 = AircraftArmamentRegistry.INSTANCE.mounts(definition).iterator();
            int it = 0;

            while (var5.hasNext()) {
               int mountIndex = it++;
               JsonObject mount = (JsonObject)var5.next();
               String key = mount.get("Id").getAsString();
               Pair best = null;
               double bestScore = -1.0;
               JsonArray var24 = mount.getAsJsonArray("AllowedStores");
               if (var24 != null) {
                  Iterator var25 = var24.iterator();
                  Intrinsics.checkNotNullExpressionValue(var25, "iterator(...)");
                  Iterator var13 = var25;

                  while (var13.hasNext()) {
                     JsonElement value = (JsonElement)var13.next();
                     var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation(value.getAsString()));
                     if (var10000 != null) {
                        JsonObject store = var10000;
                        int copies = AircraftPylonRacks.INSTANCE.maxCopies(definition, mount, store);
                        if (copies >= 1) {
                           boolean var29 = false;
                           label75: {
                              JsonElement var27 = store.get("Category");
                              if (Intrinsics.areEqual(var27 != null ? var27.getAsString() : null, "BOMB") && store.has("Bomb")) {
                                 JsonElement var28 = store.getAsJsonObject("Bomb").get("Mode");
                                 if (!Intrinsics.areEqual(var28 != null ? var28.getAsString() : null, "TV")) {
                                    var29 = true;
                                    break label75;
                                 }
                              }

                              var29 = false;
                           }

                           boolean bomb = var29;
                           JsonElement var10001 = store.get("Capacity");
                           double var30 = copies * (var10001 != null ? var10001.getAsInt() : 1);
                           var10001 = store.get("MassKg");
                           double score = var30 + (var10001 != null ? var10001.getAsDouble() : 0.0) / 100000.0 + (bomb && mountIndex % 2 == 0 ? 10000.0 : 0.0);
                           if (score > bestScore) {
                              bestScore = score;
                              best = TuplesKt.to(value.getAsString(), copies);
                           }
                        }
                     }
                  }

                  if (best != null) {
                     String store = (String)best.component1();
                     int copies = ((Number)best.component2()).intValue();
                     selections.putString(key, store);
                     counts.putInt(key, copies);
                  }
               }
            }

            if (selections.isEmpty()) {
               this.notes.add("no stores for " + id);
               return null;
            } else {
               CompoundTag var20 = new CompoundTag();
               int $i$a$_also_StressDiagnostics$Run$loadout$1 = 0;
               var20.put("Selections", (Tag)selections);
               var20.put("Counts", (Tag)counts);
               return var20;
            }
         }
      }

      public final void hold() {
         for (Entry var2 : (java.util.Set<Entry>)(java.util.Set)this.fleet.entrySet()) {
            VehicleEntity vehicle = (VehicleEntity)var2.getKey();
            Vec3 point = (Vec3)var2.getValue();
            if (!vehicle.isRemoved() && !vehicle.isWreck()) {
               vehicle.setPos(point);
               vehicle.setDeltaMovement(Vec3.ZERO);
               vehicle.setOnGround(true);
               if (vehicle.getHealth() < vehicle.getMaxHealth()) {
                  vehicle.setHealth(vehicle.getMaxHealth());
               }
            }
         }
      }

      public final void spawnTarget(@NotNull StressDiagnostics.Run.Target t) {
         Intrinsics.checkNotNullParameter(t, "t");
         EntityType type = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("berts_vehicle_pack", t.getId()));
         Entity var4 = type != null ? type.create((Level)this.level) : null;
         VehicleEntity var10000 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
         if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) == null) {
            StressDiagnostics.Run $this$spawnTarget_u24lambda_u245 = this;
            int $i$a$_run_StressDiagnostics$Run$spawnTarget$vehicle$1 = 0;
            $this$spawnTarget_u24lambda_u245.notes.add("missing target " + t.getId());
         } else {
            VehicleEntity vehicle = var10000;
            vehicle.load(new CompoundTag());
            vehicle.moveTo(t.getPoint().x, t.getPoint().y, t.getPoint().z, 180.0F, 0.0F);
            vehicle.addTag("bvp_stress_fixture");
            vehicle.addTag("bvp_stress_target");
            if (this.level.addFreshEntity(vehicle)) {
               t.setEntity(vehicle);
               t.setWreckedAt(-1);
            }
         }
      }

      public final void manageTargets() {
         Iterator var10000 = this.targets.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         Iterator var1 = var10000;

         while (var1.hasNext()) {
            var10000 = (Iterator)var1.next();
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            StressDiagnostics.Run.Target t = (StressDiagnostics.Run.Target)var10000;
            VehicleEntity e = t.getEntity();
            if (e == null) {
               if (this.age >= t.getRespawnAt()) {
                  this.spawnTarget(t);
               }
            } else if (!e.isRemoved() && !e.isWreck() && !(e.getHealth() <= 0.0F)) {
               if (e.position().distanceToSqr(t.getPoint()) > 0.25) {
                  e.setPos(t.getPoint());
                  e.setDeltaMovement(Vec3.ZERO);
               }
            } else {
               if (t.getWreckedAt() < 0) {
                  t.setWreckedAt(this.age);
                  this.kills.merge(t.getId(), 1, (_a0, _a1) -> StressDiagnostics.Run.manageTargets$lambda$6(tmp0, _a0, _a1));
               }

               if (this.age - t.getWreckedAt() >= 40 || e.isRemoved()) {
                  if (!e.isRemoved()) {
                     e.discard();
                  }

                  t.setEntity(null);
                  t.setRespawnAt(this.age + 20);
               }
            }
         }
      }

      public final void observeHits(boolean on) {
         VehicleHitObserver.setListener(!on ? null : StressDiagnostics.(_a0, _a1, _a2, _a3) -> Run.observeHits$lambda$9(this, _a0, _a1, _a2, _a3));
      }

      public final void rearm() {
         for (Object var10000 : this.fleet.keySet()) {
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            VehicleEntity vehicle = (VehicleEntity)var10000;

            for (String name : vehicle.getGunDataMap().keySet()) {
               vehicle.modifyGunData(name, StressDiagnostics.Run::rearm$lambda$10);
            }
         }
      }

      public final void dropBomb(@NotNull VehicleEntity vehicle, @NotNull StressDiagnostics.Phase current) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(current, "current");
         JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
         if (var10000 != null) {
            JsonObject definition = var10000;
            CompoundTag chosen = vehicle.getPersistentData().getCompound("BvpAircraftArmament").getCompound("Selections");
            Iterable $this$mapNotNull$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
            int $i$f$mapNotNull = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            int $i$f$forEach = 0;

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               JsonObject pair = (JsonObject)element$iv$iv$iv;
               int $i$a$_mapNotNull_StressDiagnostics$Run$dropBomb$bombs$1 = 0;
               String bomb = chosen.getString(pair.get("Id").getAsString());
               int $i$a$_takeIf_StressDiagnostics$Run$dropBomb$bombs$1$id$1 = 0;
               Intrinsics.checkNotNull(bomb);
               String var33 = bomb.length() > 0 ? bomb : null;
               Triple var34;
               if (var33 == null) {
                  var34 = null;
               } else {
                  String id = var33;
                  var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(id));
                  if (var10000 == null) {
                     var34 = null;
                  } else {
                     boolean var38 = false;
                     JsonObject store;
                     label73: {
                        store = var10000;
                        JsonElement var36 = store.get("Category");
                        if (Intrinsics.areEqual(var36 != null ? var36.getAsString() : null, "BOMB") && store.has("Bomb")) {
                           JsonElement var37 = store.getAsJsonObject("Bomb").get("Mode");
                           if (!Intrinsics.areEqual(var37 != null ? var37.getAsString() : null, "TV")) {
                              var38 = true;
                              break label73;
                           }
                        }

                        var38 = false;
                     }

                     boolean bombx = var38;
                     var34 = bombx ? new Triple(pair, store, id) : null;
                  }
               }

               if (var34 != null) {
                  Object it$iv$iv = var34;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            List bombs = (List)destination$iv$iv;
            if (!bombs.isEmpty()) {
               var10000 = this.bombCursor.merge(vehicle, 1, (_a0, _a1) -> StressDiagnostics.Run.dropBomb$lambda$13(tmp0, _a0, _a1));
               Intrinsics.checkNotNull(var10000);
               int k = ((Number)var10000).intValue() % bombs.size();
               Triple var27 = (Triple)bombs.get(k);
               JsonObject pairx = (JsonObject)var27.component1();
               JsonObject store = (JsonObject)var27.component2();
               String id = (String)var27.component3();
               Vec3 var40 = (Vec3)CollectionsKt.firstOrNull(AircraftArmamentRegistry.INSTANCE.mountPositions(pairx));
               if (var40 != null) {
                  Vec3 mount = var40;
                  ResourceLocation var41 = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
                  String type = (var41 != null ? var41.getPath() : null) + "/bomb:" + StringsKt.substringAfter$default(id, ':', null, 2, null);
                  if (AircraftBombLauncher.launch(vehicle, this.player, mount, store, null, new Vec3(0.0, -2.5, 0.0))) {
                     int var31 = current.getAccepted();
                     current.setAccepted(var31 + 1);
                     Integer var42 = current.getFiredByType().merge(type, 1, (_a0, _a1) -> StressDiagnostics.Run.dropBomb$lambda$14(tmp0, _a0, _a1));
                  } else {
                     Integer var43 = current.getRejected().merge("BOMB_RELEASE_FAILED", 1, (_a0, _a1) -> StressDiagnostics.Run.dropBomb$lambda$15(tmp0, _a0, _a1));
                  }
               }
            }
         }
      }

      public final void fire() {
         if (this.phase != null) {
            StressDiagnostics.Phase current = this.phase;

            for (ResourceLocation var10000 : this.fleet.keySet()) {
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               VehicleEntity vehicle = (VehicleEntity)var10000;
               if (!vehicle.isRemoved() && !vehicle.isWreck()) {
                  List natives = CollectionsKt.toList(vehicle.getGunDataMap().keySet());
                  if (this.aircraft.contains(vehicle)) {
                     int var29 = this.age;
                     Set var10001 = this.fleet.keySet();
                     Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
                     if ((var29 + CollectionsKt.indexOf(var10001, vehicle) * 4) % 40 == 0) {
                        this.dropBomb(vehicle, current);
                        var10000 = AircraftStoreWeapons.INSTANCE.ids(vehicle, 0, natives);
                     } else {
                        var10000 = natives;
                     }
                  } else {
                     var10000 = natives;
                  }

                  for (String name : var10000) {
                     Pair key = TuplesKt.to(vehicle, name);
                     Map $this$getOrPut$iv = this.cadence;
                     int $i$f$getOrPut = 0;
                     Object value$iv = $this$getOrPut$iv.get(key);
                     if (value$iv != null) {
                        var10000 = value$iv;
                     } else {
                        int $i$a$_getOrPut_StressDiagnostics$Run$fire$perTick$1 = 0;
                        GunData data = vehicle.getGunData(name);
                        double var31;
                        if (data == null) {
                           var31 = 1.0;
                        } else {
                           int rpm = RangesKt.coerceAtLeast(data.get(GunProp.RPM).intValue(), 1);
                           int reload = Math.max(data.get(GunProp.EMPTY_RELOAD_TIME).intValue(), data.get(GunProp.NORMAL_RELOAD_TIME).intValue());
                           var31 = data.get(GunProp.MAGAZINE).intValue() <= 1 && reload > 0 ? Math.min(rpm / 1200.0, 1.0 / reload) : rpm / 1200.0;
                        }

                        Object answer$iv = var31;
                        $this$getOrPut$iv.put(key, answer$iv);
                        var10000 = answer$iv;
                     }

                     double perTick = ((Number)var10000).doubleValue();
                     double var33;
                     if (!natives.contains(name)) {
                        var33 = 1.0;
                     } else {
                        value$iv = this.credit;
                        int $i$f$getOrPutx = 0;
                        Object value$ivx = value$iv.get(key);
                        if (value$ivx == null) {
                           int $i$a$_getOrPut_StressDiagnostics$Run$fire$owed$1 = 0;
                           var10000 = this.fleet.keySet();
                           Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
                           Object answer$iv = (CollectionsKt.indexOf((Iterable)var10000, vehicle) * 0.37 + name.length() * 0.11) % 1.0;
                           value$iv.put(key, answer$iv);
                           var10000 = answer$iv;
                        } else {
                           var10000 = value$ivx;
                        }

                        var33 = ((Number)var10000).doubleValue() + perTick;
                     }

                     double owed = var33;
                     int shots = 0;

                     while (owed >= 1.0 && shots < 3) {
                        owed--;
                        shots++;
                        ShotResult result = vehicle.vehicleShootResult(null, name);
                        if (result.isAccepted()) {
                           int var25 = current.getAccepted();
                           current.setAccepted(var25 + 1);
                           var10000 = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
                           String type = (var10000 != null ? var10000.getPath() : null) + "/" + name;
                           Integer var37 = current.getFiredByType().merge(type, 1, (_a0, _a1) -> StressDiagnostics.Run.fire$lambda$18(tmp0, _a0, _a1));
                        } else {
                           Integer var38 = current.getRejected().merge(result.getReason().toString(), 1, (_a0, _a1) -> StressDiagnostics.Run.fire$lambda$19(tmp0, _a0, _a1));
                        }
                     }

                     this.credit.put(key, RangesKt.coerceAtMost(owed, 3.0));
                  }
               }
            }
         }
      }

      public final void tick() {
         Iterable $this$firstOrNull$iv = StressDiagnostics.schedule;
         int $i$f$firstOrNull = 0;
         Iterator $i$f$count = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if ($i$f$count.hasNext()) {
               Object element$iv = $i$f$count.next();
               Pair it = (Pair)element$iv;
               int $i$a$_firstOrNull_StressDiagnostics$Run$tick$next$1 = 0;
               if (((Number)it.getSecond()).intValue() != this.age) {
                  continue;
               }

               var10000 = element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         Pair next = (Pair)var10000;
         if (next != null) {
            if (this.phase != null) {
               StressDiagnostics.Phase it = this.phase;
               int $i$a$_let_StressDiagnostics$Run$tick$1 = 0;
               this.log(it.getName(), "END");
            }

            String var12 = (String)next.getFirst();
            switch (var12.hashCode()) {
               case -795012128:
                  if (var12.equals("warmup")) {
                     this.spawn();
                     this.phase = null;
                  }
                  break;
               case 100571:
                  if (var12.equals("end")) {
                     this.finish("COMPLETE", null);
                     return;
                  }
                  break;
               case 117480:
                  if (!var12.equals("war")) {
                     break;
                  }

                  this.rearm();
                  Iterable $this$forEach$iv = this.targets;
                  int $i$f$forEach = 0;

                  for (Object element$iv : $this$forEach$iv) {
                     StressDiagnostics.Run.Target it = (StressDiagnostics.Run.Target)element$iv;
                     int $i$a$_forEach_StressDiagnostics$Run$tick$2 = 0;
                     this.spawnTarget(it);
                  }

                  this.observeHits(true);
                  break;
               case 663134343:
                  if (var12.equals("ceasefire")) {
                     this.observeHits(false);
                  }
            }

            if (!Intrinsics.areEqual(next.getFirst(), "warmup")) {
               StressDiagnostics.Phase var13 = new StressDiagnostics.Phase((String)next.getFirst());
               int $i$a$_also_StressDiagnostics$Run$tick$3 = 0;
               this.phases.add(var13);
               this.phase = var13;
               this.log((String)next.getFirst(), "START");
            }
         }

         StressDiagnostics.Phase current = this.phase;
         if (current != null) {
            if (Intrinsics.areEqual(current.getName(), "war")) {
               if (this.age % 20 == 0) {
                  this.rearm();
               }

               this.manageTargets();
               this.fire();
            }

            if (this.age % 10 == 0) {
               var10000 = current.getProjectiles();
               Iterable var10001 = this.level.getAllEntities();
               Intrinsics.checkNotNullExpressionValue(var10001, "getAllEntities(...)");
               Iterable var16 = var10001;
               ArrayList var10 = (ArrayList)var10000;
               int $i$f$countx = 0;
               int var40;
               if (var16 instanceof Collection && ((Collection)var16).isEmpty()) {
                  var40 = 0;
               } else {
                  int count$iv = 0;

                  for (Object element$iv : var16) {
                     Entity it = (Entity)element$iv;
                     int $i$a$_count_StressDiagnostics$Run$tick$4 = 0;
                     if (it instanceof Projectile) {
                        if (++count$iv < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  var40 = count$iv;
               }

               int var11 = var40;
               var10.add(var11);
            }

            current.getWall().add((System.nanoTime() - this.tickStartNanos) / 1000000.0);
            long cpu = StressDiagnostics.INSTANCE.cpu();
            if (cpu >= 0L && this.tickStartCpu >= 0L) {
               current.getCpu().add((cpu - this.tickStartCpu) / 1000000.0);
            }
         }

         Set var42 = this.fleet.keySet();
         Intrinsics.checkNotNullExpressionValue(var42, "<get-keys>(...)");
         var var18 = var42;
         int $i$f$countx = 0;
         int var41;
         if (var18 instanceof Collection && ((Collection)var18).isEmpty()) {
            var41 = 0;
         } else {
            int count$iv = 0;

            for (Object element$ivx : var18) {
               VehicleEntity it = (VehicleEntity)element$ivx;
               int $i$a$_count_StressDiagnostics$Run$tick$5 = 0;
               if (it.isRemoved() || it.isWreck()) {
                  if (++count$iv < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            var41 = count$iv;
         }

         int var38 = var41;
         this.lostFixtures = var38;
         $i$f$firstOrNull = this.age++;
      }

      public final void log(@NotNull String phase, @NotNull String event, @NotNull Pair<String, ? extends Object>... extra) {
         Intrinsics.checkNotNullParameter(phase, "phase");
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(extra, "extra");
         Mod.LOGGER
            .info(
               "BVP_STRESS {} {} {} {}",
               this.label,
               phase,
               event,
               ArraysKt.joinToString$default(extra, " ", null, null, 0, null, StressDiagnostics.Run::log$lambda$26, 30, null)
            );
      }

      public final void finish(@NotNull String status, @Nullable String error) {
         Intrinsics.checkNotNullParameter(status, "status");
         if (!this.finished) {
            this.finished = true;
            if (this.phase != null) {
               StressDiagnostics.Phase it = this.phase;
               int $i$a$_let_StressDiagnostics$Run$finish$1 = 0;
               this.log(it.getName(), "END");
            }

            this.phase = null;
            Pair[] dir = new Pair[]{
               TuplesKt.to("schema", 1),
               TuplesKt.to("status", status),
               TuplesKt.to("error", error),
               TuplesKt.to("label", this.label),
               TuplesKt.to("startedUtc", this.startedUtc),
               TuplesKt.to("completedUtc", Instant.now().toString()),
               TuplesKt.to("wallSeconds", (System.nanoTime() - this.started) / 1.0E9),
               TuplesKt.to("ticks", this.age),
               TuplesKt.to("ground", StressDiagnostics.ground),
               TuplesKt.to("aircraft", StressDiagnostics.air),
               TuplesKt.to("lostFixtures", this.lostFixtures),
               TuplesKt.to("notes", this.notes),
               null,
               null,
               null
            };
            Iterable $this$sortedByDescending$iv = this.phases;
            String var19 = "phases";
            byte var18 = 12;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$sortedByDescending$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$sortedByDescending$iv) {
               StressDiagnostics.Phase element$iv$iv = (StressDiagnostics.Phase)item$iv$iv;
               int $i$a$_map_StressDiagnostics$Run$finish$report$1 = 0;
               destination$iv$iv.add(element$iv$iv.report());
            }

            List var20 = (List)destination$iv$iv;
            dir[var18] = TuplesKt.to(var19, var20);
            dir[13] = TuplesKt.to("warKills", this.kills);
            Set var10003 = this.hits.entrySet();
            Intrinsics.checkNotNullExpressionValue(var10003, "<get-entries>(...)");
            $this$sortedByDescending$iv = var10003;
            $i$f$map = 0;
            $this$sortedByDescending$iv = CollectionsKt.sortedWith(
               $this$sortedByDescending$iv, new StressDiagnostics$Run$finish$$inlined$sortedByDescending$1()
            );
            var19 = "warHits";
            var18 = 14;
            $i$f$map = 0;
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$sortedByDescending$iv, 10)), 16);
            Map destination$iv$ivx = new LinkedHashMap(capacity$iv);
            int $i$f$associateTo = 0;

            for (Object element$iv$iv : $this$sortedByDescending$iv) {
               Entry it = (Entry)element$iv$iv;
               int $i$a$_associate_StressDiagnostics$Run$finish$report$3 = 0;
               Pair[] var16 = new Pair[]{
                  TuplesKt.to("hits", (int)((double[])it.getValue())[0]),
                  TuplesKt.to("noDamage", (int)((double[])it.getValue())[1]),
                  TuplesKt.to("damage", ((double[])it.getValue())[2])
               };
               Pair var46 = TuplesKt.to(it.getKey(), MapsKt.linkedMapOf(var16));
               destination$iv$ivx.put(var46.getFirst(), var46.getSecond());
            }

            dir[var18] = TuplesKt.to(var19, destination$iv$ivx);
            LinkedHashMap report = MapsKt.linkedMapOf(dir);

            try {
               String[] var29 = new String[]{"bvp-stress"};
               Path dirx = Path.of("logs", var29);
               Files.createDirectories(dirx);
               Files.writeString(dirx.resolve(this.label + ".json"), new GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(report));
            } catch (Exception var23) {
               Mod.LOGGER.error("BVP_STRESS report failed", var23);
            } finally {
               this.observeHits(false);
               Iterable var10000 = this.level.getAllEntities();
               Intrinsics.checkNotNullExpressionValue(var10000, "getAllEntities(...)");

               for (Entity entity : CollectionsKt.toList(var10000)) {
                  if (entity instanceof Projectile || entity.getTags().contains("bvp_stress_fixture")) {
                     entity.discard();
                  }
               }

               this.fleet.clear();
               Iterable $this$forEach$iv = this.forced;
               capacity$iv = 0;

               for (Object element$iv : $this$forEach$iv) {
                  ChunkPos it = (ChunkPos)element$iv;
                  int $i$a$_forEach_StressDiagnostics$Run$finish$2 = 0;
                  this.level.setChunkForced(it.x, it.z, false);
               }

               this.player.getAbilities().invulnerable = this.player.isCreative();
               this.player.onUpdateAbilities();
               Pair[] var35 = new Pair[1];
               String var10006 = error;
               if (error == null) {
                  var10006 = "none";
               }

               var35[0] = TuplesKt.to("error", var10006);
               this.log("run", status, var35);
               this.player.sendSystemMessage((Component)Component.literal("Stress run " + this.label + ": " + status));
               StressDiagnostics.active = null;
            }
         }
      }

      private static final Integer manageTargets$lambda$6(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final void observeHits$lambda$9(StressDiagnostics.Run this$0, VehicleEntity vehicle, DamageSource source, float requested, float lost) {
         Intrinsics.checkNotNullParameter(this$0, "this$0");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(source, "source");
         if (vehicle.getTags().contains("bvp_stress_target")) {
            String var16;
            label38: {
               ResourceLocation var10000 = ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType());
               if (var10000 != null) {
                  var16 = var10000.getPath();
                  if (var16 != null) {
                     break label38;
                  }
               }

               var16 = "?";
            }

            String type;
            label33: {
               type = var16;
               Entity var17 = source.getDirectEntity();
               if (var17 != null) {
                  Entity it = var17;
                  int $i$a$_let_StressDiagnostics$Run$observeHits$1$cause$1 = 0;
                  ResourceLocation var18 = ForgeRegistries.ENTITY_TYPES.getKey(it.getType());
                  var16 = var18 != null ? var18.toString() : null;
                  if (var16 != null) {
                     break label33;
                  }
               }

               var16 = source.type().msgId();
            }

            String cause = var16;
            Map $this$getOrPut$iv = this$0.hits;
            Object key$iv = type + " <- " + cause;
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(key$iv);
            if (value$iv == null) {
               int $i$a$_getOrPut_StressDiagnostics$Run$observeHits$1$row$1 = 0;
               Object answer$iv = new double[3];
               $this$getOrPut$iv.put(key$iv, answer$iv);
               var16 = (String)answer$iv;
            } else {
               var16 = (String)value$iv;
            }

            double[] row = (double[])var16;
            row[0]++;
            if (!(lost > 0.01F) && requested > 0.0F) {
               row[1]++;
            }

            row[2] += Math.max(0.0F, lost);
         }
      }

      private static final void rearm$lambda$10(GunData data) {
         Intrinsics.checkNotNullParameter(data, "data");
         data.resetStatus();
         data.reload.setPendingProgressPercent(0);
         data.ammo.set(500);
         data.virtualAmmo.set(0);
         data.heat.set(0.0);
         data.overHeat.set(false);
      }

      private static final Integer dropBomb$lambda$13(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer dropBomb$lambda$14(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer dropBomb$lambda$15(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer fire$lambda$18(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer fire$lambda$19(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final CharSequence log$lambda$26(Pair it) {
         Intrinsics.checkNotNullParameter(it, "it");
         return it.getFirst() + "=" + it.getSecond();
      }

            public final class Target {
         @NotNull
         private final String id;
         @NotNull
         private final Vec3 point;
         @Nullable
         private VehicleEntity entity;
         private int wreckedAt;
         private int respawnAt;

         public Target(@NotNull String id, @NotNull Vec3 point) {
            super();
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(point, "point");
            this.id = id;
            this.point = point;
            this.wreckedAt = -1;
         }

         @NotNull
         public final String getId() {
            return this.id;
         }

         @NotNull
         public final Vec3 getPoint() {
            return this.point;
         }

         @Nullable
         public final VehicleEntity getEntity() {
            return this.entity;
         }

         public final void setEntity(@Nullable VehicleEntity var1) {
            this.entity = var1;
         }

         public final int getWreckedAt() {
            return this.wreckedAt;
         }

         public final void setWreckedAt(int var1) {
            this.wreckedAt = var1;
         }

         public final int getRespawnAt() {
            return this.respawnAt;
         }

         public final void setRespawnAt(int var1) {
            this.respawnAt = var1;
         }
      }
   }
}
