package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombLauncher;
import com.atsuishio.superbwarfare.api.aircraft.AircraftBombTargeting;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDesignationData;
import com.atsuishio.superbwarfare.api.aircraft.AircraftLaserLauncher;
import com.atsuishio.superbwarfare.api.aircraft.AircraftMissileLauncher;
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.diagnostics.VehicleHitObserver;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightInputContext;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightTickResult;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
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
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.ExceptionsKt;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.jvm.JvmStatic;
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
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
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
public final class WarDiagnostics {
   @NotNull
   public static final WarDiagnostics INSTANCE = new WarDiagnostics();
   @NotNull
   private static final List<String> blueGround;
   @NotNull
   private static final List<String> redGround;
   @NotNull
   private static final List<String> blueJets;
   @NotNull
   private static final List<String> redJets;
   @NotNull
   private static final List<String> blueHelis;
   @NotNull
   private static final List<String> redHelis;
   @NotNull
   private static final Set<String> airDefence;
   @NotNull
   private static final List<Pair<String, Integer>> schedule;
   private static final int WARMUP = 40;
   private static final double LANE_HALF = 16.0;
   private static final double FRONT = 40.0;
   @Nullable
   private static WarDiagnostics.Run active;
   @Nullable
   private static Vec3 anchor;
   private static final ThreadMXBean threads = ManagementFactory.getThreadMXBean();

   private WarDiagnostics() {
   }

   @JvmStatic
   @Nullable
   public static final VehicleFlightStrategy flightStrategy(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (active == null) {
         return null;
      } else {
         WarDiagnostics.Run run = active;
         return !vehicle.level().isClientSide && !vehicle.isWreck() ? run.getFlights().get(vehicle) : null;
      }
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
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_war").requires(WarDiagnostics::commands$lambda$0))
                  .then(
                     Commands.argument("label", (ArgumentType)StringArgumentType.word())
                        .then(Commands.argument("size", (ArgumentType)StringArgumentType.word()).executes(WarDiagnostics::commands$lambda$2))
                  )
            );
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_war_stop").requires(WarDiagnostics::commands$lambda$3))
                  .executes(WarDiagnostics::commands$lambda$4)
            );
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void __sub_tickStart_2(@NotNull ServerTickEvent event) {
      INSTANCE.tickStart(event);
   }

   public final void tickStart(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         WarDiagnostics.Run run = active;
         if (event.phase == net.minecraftforge.event.TickEvent.Phase.START && Intrinsics.areEqual(event.getServer(), run.getPlayer().server)) {
            run.setTickStartNanos(System.nanoTime());
            run.setTickStartCpu(this.cpu());
            run.setHarnessNanos(0L);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_tickEnd_3(@NotNull ServerTickEvent event) {
      INSTANCE.tickEnd(event);
   }

   public final void tickEnd(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         WarDiagnostics.Run run = active;
         if (event.phase == net.minecraftforge.event.TickEvent.Phase.END && Intrinsics.areEqual(event.getServer(), run.getPlayer().server)) {
            try {
               run.tick();
            } catch (Exception var4) {
               run.finish("ERROR", StringsKt.take(ExceptionsKt.stackTraceToString(var4), 2000));
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopping_4(@NotNull ServerStoppingEvent event) {
      INSTANCE.stopping(event);
   }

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

   private static final int commands$lambda$2(CommandContext context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      String label = StringArgumentType.getString(context, "label");
      WarDiagnostics run = INSTANCE;

      Object failure;
      try {
         int $i$a$_runCatching_WarDiagnostics$commands$2$size$1 = 0;
         String var10000 = StringArgumentType.getString(context, "size");
         Intrinsics.checkNotNullExpressionValue(var10000, "getString(...)");
         var10000 = var10000.toUpperCase(Locale.ROOT);
         Intrinsics.checkNotNullExpressionValue(var10000, "toUpperCase(...)");
         failure = ((Object)(WarDiagnostics.Size.valueOf(var10000)));
      } catch (Throwable var8) {
         failure = ((Object)(ResultKt.createFailure(var8)));
      }

      WarDiagnostics.Size var12 = (WarDiagnostics.Size)(((failure) instanceof kotlin.Result.Failure) ? null : failure);
      if (var12 == null) {
         return 0;
      } else {
         WarDiagnostics.Size size = var12;
         ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
         if (active == null) {
            Intrinsics.checkNotNull(label);
            CharSequence var9 = label;
            if (new Regex("[A-Za-z0-9_-]{1,40}").matches(var9)
               && player.getVehicle() == null
               && player.server.isDedicatedServer()
               && Intrinsics.areEqual(player.server.getLocalIp(), "127.0.0.1")) {
               Intrinsics.checkNotNull(player);
               WarDiagnostics.Run runx = new WarDiagnostics.Run(player, label, size);
               active = runx;

               try {
                  runx.prepare();
               } catch (Exception var7) {
                  runx.finish("ERROR", var7.toString());
               }

               return active != null ? 1 : 0;
            }
         }

         return 0;
      }
   }

   private static final boolean commands$lambda$3(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$4(CommandContext it) {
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
         "m1a2_abrams_sep_v2",
         "m2_bradley",
         "gepard",
         "leopard_2a4",
         "lav25",
         "challenger_2",
         "cv9040_no_net",
         "marder_1a5",
         "leclerc_s1",
         "k2a1_black_panther",
         "m1_abrams_elite",
         "marder_1a2",
         "type_90",
         "m2_bradley",
         "gepard",
         "leopard_2a4",
         "lav25",
         "m1a2_abrams_sep_v2"
      };
      blueGround = CollectionsKt.listOf(var0);
      var0 = new String[]{
         "t72b",
         "bmp2",
         "9k22_tunguska",
         "9p149_shturm",
         "t90a",
         "btr80a",
         "t80u_obr1985",
         "bmp3m_elite",
         "zsu23_4",
         "9p148",
         "ztz99a",
         "bmp2m",
         "zbd_09",
         "btr_90",
         "t72b3",
         "bmp_1am",
         "t90m",
         "bmd_1"
      };
      redGround = CollectionsKt.listOf(var0);
      var0 = new String[]{"a_10", "f_16c", "fa_18e", "f_15e", "f_111f", "f_16b", "a_7d", "f_15c"};
      blueJets = CollectionsKt.listOf(var0);
      var0 = new String[]{"su_25", "su_24", "su_35", "j_10a", "su_17", "j_11a", "mig_29", "su_39", "q_5", "j_15d"};
      redJets = CollectionsKt.listOf(var0);
      var0 = new String[]{"heli_ah_1g", "heli_ah_1f", "heli_ah_1w", "heli_ah_1z", "heli_ah_6c", "heli_rah_66e", "heli_ah_64d", "heli_apache_ah1"};
      blueHelis = CollectionsKt.listOf(var0);
      var0 = new String[]{"heli_mi_24p", "heli_mi_2urn", "heli_mi_24d", "heli_mi_24a", "heli_mi_35", "heli_mi_28n"};
      redHelis = CollectionsKt.listOf(var0);
      var0 = new String[]{"gepard", "9k22_tunguska", "zsu23_4"};
      airDefence = SetsKt.setOf(var0);
      Pair[] var7 = new Pair[]{TuplesKt.to("war", 300), TuplesKt.to("end", 2300)};
      schedule = CollectionsKt.listOf(var7);
   }

      public static enum Kind {
      GROUND,
      JET,
      HELI;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<WarDiagnostics.Kind> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final WarDiagnostics.Kind[] $values() {
         return new WarDiagnostics.Kind[]{GROUND, JET, HELI};
      }
   }

         private static final class Phase {
      @NotNull
      private final String name;
      @NotNull
      private final ArrayList<Double> wall;
      @NotNull
      private final ArrayList<Double> cpu;
      @NotNull
      private final ArrayList<Double> harness;
      @NotNull
      private final ArrayList<Integer> projectiles;
      @NotNull
      private final LinkedHashMap<String, Long> entitySamples;
      private int entitySampleCount;
      private int accepted;
      @NotNull
      private final LinkedHashMap<String, Integer> rejected;
      @NotNull
      private final LinkedHashMap<String, Integer> firedByWeapon;
      @NotNull
      private final LinkedHashMap<String, Integer> releasesByGuidance;
      @NotNull
      private final ArrayList<Integer> liveVehicles;

      public Phase(@NotNull String name) {
         super();
         Intrinsics.checkNotNullParameter(name, "name");
         this.name = name;
         this.wall = new ArrayList<>();
         this.cpu = new ArrayList<>();
         this.harness = new ArrayList<>();
         this.projectiles = new ArrayList<>();
         this.entitySamples = new LinkedHashMap<>();
         this.rejected = new LinkedHashMap<>();
         this.firedByWeapon = new LinkedHashMap<>();
         this.releasesByGuidance = new LinkedHashMap<>();
         this.liveVehicles = new ArrayList<>();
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
      public final ArrayList<Double> getHarness() {
         return this.harness;
      }

      @NotNull
      public final ArrayList<Integer> getProjectiles() {
         return this.projectiles;
      }

      @NotNull
      public final LinkedHashMap<String, Long> getEntitySamples() {
         return this.entitySamples;
      }

      public final int getEntitySampleCount() {
         return this.entitySampleCount;
      }

      public final void setEntitySampleCount(int var1) {
         this.entitySampleCount = var1;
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
      public final LinkedHashMap<String, Integer> getFiredByWeapon() {
         return this.firedByWeapon;
      }

      @NotNull
      public final LinkedHashMap<String, Integer> getReleasesByGuidance() {
         return this.releasesByGuidance;
      }

      @NotNull
      public final ArrayList<Integer> getLiveVehicles() {
         return this.liveVehicles;
      }

      @NotNull
      public final Map<String, Object> report() {
         Pair[] var1 = new Pair[14];
         var1[0] = TuplesKt.to("name", this.name);
         var1[1] = TuplesKt.to("ticks", this.wall.size());
         var1[2] = TuplesKt.to("tickWallMs", WarDiagnostics.INSTANCE.stats(this.wall));
         var1[3] = TuplesKt.to("tickCpuMs", WarDiagnostics.INSTANCE.stats(this.cpu));
         var1[4] = TuplesKt.to("harnessMs", WarDiagnostics.INSTANCE.stats(this.harness));
         var1[5] = TuplesKt.to("msptMean", this.wall.isEmpty() ? 0.0 : CollectionsKt.sumOfDouble(this.wall) / this.wall.size());
         var1[6] = TuplesKt.to(
            "msptWithoutHarnessMean",
            this.wall.isEmpty() ? 0.0 : (CollectionsKt.sumOfDouble(this.wall) - CollectionsKt.sumOfDouble(this.harness)) / this.wall.size()
         );
         Pair[] $this$associate$iv = new Pair[]{TuplesKt.to("mean", this.projectiles.isEmpty() ? 0.0 : CollectionsKt.averageOfInt(this.projectiles)), null};
         Integer var10006 = (Integer)CollectionsKt.maxOrNull(this.projectiles);
         $this$associate$iv[1] = TuplesKt.to("peak", var10006 != null ? var10006 : 0);
         var1[7] = TuplesKt.to("projectiles", MapsKt.linkedMapOf($this$associate$iv));
         var1[8] = TuplesKt.to("liveVehiclesMean", this.liveVehicles.isEmpty() ? 0.0 : CollectionsKt.averageOfInt(this.liveVehicles));
         Set var10003 = this.entitySamples.entrySet();
         Intrinsics.checkNotNullExpressionValue(var10003, "<get-entries>(...)");
         Iterable $this$sortedByDescending$iv = var10003;
         int $i$f$sortedByDescending = 0;
         Iterable var18 = CollectionsKt.take(
            CollectionsKt.sortedWith((Iterable<Entry<String, Long>>)$this$sortedByDescending$iv, (a, b) -> Long.compare(b.getValue(), a.getValue())), 30
         );
         String var15 = "entitiesByTypeMean";
         byte var14 = 9;
         $i$f$sortedByDescending = 0;
         int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var18, 10)), 16);
         Map destination$iv$iv = new LinkedHashMap(capacity$iv);
         int $i$f$associateTo = 0;

         for (Object element$iv$iv : var18) {
            Entry it = (Entry)element$iv$iv;
            int $i$a$_associate_WarDiagnostics$Phase$report$2 = 0;
            Pair var29 = TuplesKt.to(it.getKey(), (double)((Number)it.getValue()).longValue() / Math.max(1, this.entitySampleCount));
            destination$iv$iv.put(var29.getFirst(), var29.getSecond());
         }

         var1[var14] = TuplesKt.to(var15, destination$iv$iv);
         var1[10] = TuplesKt.to("shotsAccepted", this.accepted);
         var1[11] = TuplesKt.to("shotRejections", this.rejected);
         var1[12] = TuplesKt.to("releasesByGuidance", this.releasesByGuidance);
         var10003 = this.firedByWeapon.entrySet();
         Intrinsics.checkNotNullExpressionValue(var10003, "<get-entries>(...)");
         Iterable $this$sortedByDescending$ivx = var10003;
         $i$f$sortedByDescending = 0;
         Iterable var20 = CollectionsKt.sortedWith((Iterable<Entry<String, Integer>>)$this$sortedByDescending$ivx, (a, b) -> Integer.compare(b.getValue(), a.getValue()));
         var15 = "acceptedByWeapon";
         var14 = 13;
         $i$f$sortedByDescending = 0;
         capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(var20, 10)), 16);
         destination$iv$iv = new LinkedHashMap(capacity$iv);
         $i$f$associateTo = 0;

         for (Object element$iv$iv : var20) {
            Entry it = (Entry)element$iv$iv;
            int $i$a$_associate_WarDiagnostics$Phase$report$4 = 0;
            Pair var31 = TuplesKt.to(it.getKey(), it.getValue());
            destination$iv$iv.put(var31.getFirst(), var31.getSecond());
         }

         var1[var14] = TuplesKt.to(var15, destination$iv$iv);
         return MapsKt.linkedMapOf(var1);
      }
   }

         private static final class Run {
      @NotNull
      private final ServerPlayer player;
      @NotNull
      private final String label;
      @NotNull
      private final WarDiagnostics.Size size;
      private final MinecraftServer server;
      private final ServerLevel level;
      private final long started;
      @NotNull
      private final String startedUtc;
      @NotNull
      private final Vec3 origin;
      @NotNull
      private final ArrayList<WarDiagnostics.Unit> units;
      @NotNull
      private final IdentityHashMap<VehicleEntity, WarDiagnostics.Unit> byVehicle;
      @NotNull
      private final IdentityHashMap<VehicleEntity, WarDiagnostics.WarFlight> flights;
      @NotNull
      private final LinkedHashSet<ChunkPos> forced;
      @NotNull
      private final ArrayList<WarDiagnostics.Phase> phases;
      @NotNull
      private final ArrayList<String> notes;
      @NotNull
      private final LinkedHashMap<String, Integer> kills;
      @NotNull
      private final LinkedHashMap<String, double[]> hits;
      @Nullable
      private WarDiagnostics.Phase phase;
      private int age;
      private long tickStartNanos;
      private long tickStartCpu;
      private long harnessNanos;
      private boolean finished;

      public Run(@NotNull ServerPlayer player, @NotNull String label, @NotNull WarDiagnostics.Size size) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(size, "size");
         this.player = player;
         this.label = label;
         this.size = size;
         this.server = this.player.server;
         this.level = this.player.serverLevel();
         this.started = System.nanoTime();
         String var10001 = Instant.now().toString();
         Intrinsics.checkNotNullExpressionValue(var10001, "toString(...)");
         this.startedUtc = var10001;
         WarDiagnostics.Run var10000 = this;
         Vec3 var8 = WarDiagnostics.anchor;
         if (var8 == null) {
            Vec3 var4 = new Vec3(Math.floor(this.player.getX()) + 8, Math.floor(this.player.getY()), Math.floor(this.player.getZ()) + 8);
            int $i$a$_also_WarDiagnostics$Run$origin$1 = 0;
            WarDiagnostics.anchor = var4;
            var10000 = this;
            var8 = var4;
         }

         this.origin = var8;
         this.units = new ArrayList<>();
         this.byVehicle = new IdentityHashMap<>();
         this.flights = new IdentityHashMap<>();
         this.forced = new LinkedHashSet<>();
         this.phases = new ArrayList<>();
         this.notes = new ArrayList<>();
         this.kills = new LinkedHashMap<>();
         this.hits = new LinkedHashMap<>();
         this.tickStartCpu = -1L;
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      @NotNull
      public final WarDiagnostics.Size getSize() {
         return this.size;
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
      public final ArrayList<WarDiagnostics.Unit> getUnits() {
         return this.units;
      }

      @NotNull
      public final IdentityHashMap<VehicleEntity, WarDiagnostics.Unit> getByVehicle() {
         return this.byVehicle;
      }

      @NotNull
      public final IdentityHashMap<VehicleEntity, WarDiagnostics.WarFlight> getFlights() {
         return this.flights;
      }

      @NotNull
      public final LinkedHashSet<ChunkPos> getForced() {
         return this.forced;
      }

      @NotNull
      public final ArrayList<WarDiagnostics.Phase> getPhases() {
         return this.phases;
      }

      @NotNull
      public final ArrayList<String> getNotes() {
         return this.notes;
      }

      @NotNull
      public final LinkedHashMap<String, Integer> getKills() {
         return this.kills;
      }

      @NotNull
      public final LinkedHashMap<String, double[]> getHits() {
         return this.hits;
      }

      @Nullable
      public final WarDiagnostics.Phase getPhase() {
         return this.phase;
      }

      public final void setPhase(@Nullable WarDiagnostics.Phase var1) {
         this.phase = var1;
      }

      public final int getAge() {
         return this.age;
      }

      public final void setAge(int var1) {
         this.age = var1;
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

      public final long getHarnessNanos() {
         return this.harnessNanos;
      }

      public final void setHarnessNanos(long var1) {
         this.harnessNanos = var1;
      }

      public final boolean getFinished() {
         return this.finished;
      }

      public final void setFinished(boolean var1) {
         this.finished = var1;
      }

      public final void prepare() {
         int x = -130;
         int var2 = ProgressionUtilKt.getProgressionLastElement(-130, 130, 16);
         if (x <= var2) {
            while (true) {
               int z = -170;
               int var4 = ProgressionUtilKt.getProgressionLastElement(-170, 170, 16);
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
         this.fill(-130, -1, -170, 130, -1, 170, var10007);
         x = 0;
         var2 = ProgressionUtilKt.getProgressionLastElement(0, 24, 6);
         if (x <= var2) {
            while (true) {
               int var10005 = x + 5;
               var10007 = Blocks.AIR.defaultBlockState();
               Intrinsics.checkNotNullExpressionValue(var10007, "defaultBlockState(...)");
               this.fill(-130, x, -170, 130, var10005, 170, var10007);
               if (x == var2) {
                  break;
               }

               x += 6;
            }
         }

         this.player.stopRiding();
         this.player.teleportTo(this.level, this.origin.x, this.origin.y + 48, this.origin.z - 150, 0.0F, 16.0F);
         this.player.setDeltaMovement(Vec3.ZERO);
         this.player.getAbilities().flying = true;
         this.player.getAbilities().invulnerable = true;
         this.player.onUpdateAbilities();
         Pair[] var6 = new Pair[2];
         String var10006 = this.size.name().toLowerCase(Locale.ROOT);
         Intrinsics.checkNotNullExpressionValue(var10006, "toLowerCase(...)");
         var6[0] = TuplesKt.to("size", var10006);
         var6[1] = TuplesKt.to("fpsGoal", this.size.getFpsGoal());
         this.log("setup", "READY", var6);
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
      }

      public final void roster() {
         int perSide = this.size.getGround() / 2;

         for (int team = 0; team < 2; team++) {
            List pool = team == 0 ? WarDiagnostics.blueGround : WarDiagnostics.redGround;
            double sign = team == 0 ? -1.0 : 1.0;

            for (int i = 0; i < perSide; i++) {
               int row = i / 6;
               int col = i % 6;
               double x = (col - 2.5) * 40.0 + row % 2 * 12.0;
               double z = sign * (40.0 + row * 14.0);
               ArrayList var10000 = this.units;
               String var10003 = (String)pool.get(i % pool.size());
               WarDiagnostics.Kind var10005 = WarDiagnostics.Kind.GROUND;
               Vec3 var10006 = this.origin.add(x, 0.0, z);
               Intrinsics.checkNotNullExpressionValue(var10006, "add(...)");
               var10000.add(new WarDiagnostics.Unit(var10003, team, var10005, var10006, i));
            }
         }

         int i = 0;

         for (int var15 = this.size.getPlanes(); i < var15; i++) {
            int team = i % 2;
            List pool = team == 0 ? WarDiagnostics.blueJets : WarDiagnostics.redJets;
            this.units.add(new WarDiagnostics.Unit((String)pool.get(i / 2 % pool.size()), team, WarDiagnostics.Kind.JET, this.origin, i));
         }

         i = 0;

         for (int var16 = this.size.getHelis(); i < var16; i++) {
            int team = i % 2;
            List pool = team == 0 ? WarDiagnostics.blueHelis : WarDiagnostics.redHelis;
            double sign = team == 0 ? -1.0 : 1.0;
            ArrayList var21 = this.units;
            String var22 = (String)pool.get(i / 2 % pool.size());
            WarDiagnostics.Kind var23 = WarDiagnostics.Kind.HELI;
            Vec3 var24 = this.origin.add((i - 1) * 45.0, 22.0, sign * 85.0);
            Intrinsics.checkNotNullExpressionValue(var24, "add(...)");
            var21.add(new WarDiagnostics.Unit(var22, team, var23, var24, i));
         }
      }

      public final void spawn(@NotNull WarDiagnostics.Unit unit) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         EntityType type = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("berts_vehicle_pack", unit.getId()));
         Entity facing = type != null ? type.create((Level)this.level) : null;
         VehicleEntity vehicle = facing instanceof VehicleEntity ? (VehicleEntity)facing : null;
         if (vehicle == null) {
            this.notes.add("missing " + unit.getId());
            unit.setRespawnAt(Integer.MAX_VALUE);
         } else {
            vehicle.load(new CompoundTag());
            float facingx = unit.getTeam() == 0 ? 0.0F : 180.0F;
            Vec3 at = unit.getHome();
            if (unit.getKind() == WarDiagnostics.Kind.JET) {
               Vec3 center = this.origin.add(0.0, 56.0 + unit.getSlot() * 5.0, (unit.getTeam() == 0 ? 1.0 : -1.0) * 50.0);
               double radius = 70.0 + unit.getSlot() % 3 * 12.0;
               double start = unit.getSlot() * 1.3;
               Intrinsics.checkNotNull(center);
               WarDiagnostics.WarFlight flight = new WarDiagnostics.WarFlight(
                  center, radius, 3.2 + unit.getSlot() % 3 * 0.4, unit.getSlot() % 2 == 0 ? 1 : -1, false, null, start
               );
               at = new Vec3(center.x + radius * Math.cos(start), center.y, center.z + radius * Math.sin(start));
               this.flights.put(vehicle, flight);
               this.loadout(unit, vehicle);
            } else if (unit.getKind() == WarDiagnostics.Kind.HELI) {
               WarDiagnostics.WarFlight flight = new WarDiagnostics.WarFlight(
                  unit.getHome(), 14.0, 0.5, 1, true, this.origin.add(0.0, 0.0, (unit.getTeam() == 0 ? 1.0 : -1.0) * 40.0), unit.getSlot() * 2.0
               );
               at = new Vec3(unit.getHome().x + 14.0 * Math.cos(flight.getAngle()), unit.getHome().y, unit.getHome().z + 14.0 * Math.sin(flight.getAngle()));
               this.flights.put(vehicle, flight);
               this.loadout(unit, vehicle);
            }

            vehicle.moveTo(at.x, at.y, at.z, facingx, 0.0F);
            WarDiagnostics.Run var15 = this;

            try {
               WarDiagnostics.Run $this$spawn_u24lambda_u241 = var15;
               int $i$a$_runCatching_WarDiagnostics$Run$spawn$1 = 0;
               vehicle.setEnergy(vehicle.getMaxEnergy());
               $this$spawn_u24lambda_u241 = (WarDiagnostics.Run)((Object)(kotlin.Unit.INSTANCE));
            } catch (Throwable var12) {
               Object var16 = ((Object)(ResultKt.createFailure(var12)));
            }

            vehicle.addTag("bvp_war_fixture");
            if (!this.level.addFreshEntity(vehicle)) {
               this.notes.add("insertion failed " + unit.getId());
               unit.setRespawnAt(this.age + 200);
            } else {
               unit.setVehicle(vehicle);
               unit.setWreckedAt(-1);
               unit.setTarget(null);
               this.byVehicle.put(vehicle, unit);
               if (unit.getKind() == WarDiagnostics.Kind.GROUND) {
                  this.crew(unit, vehicle);
               }
            }
         }
      }

      public final void crew(@NotNull WarDiagnostics.Unit unit, @NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Iterable $this$forEach$iv = unit.getCrew();
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            Mob it = (Mob)element$iv;
            int $i$a$_forEach_WarDiagnostics$Run$crew$1 = 0;
            it.discard();
         }

         unit.getCrew().clear();
         int seats = vehicle.computed().seats().size();
         $i$f$forEach = 0;
         if (vehicle.hasTurret()) {
            $i$f$forEach = Math.max($i$f$forEach, vehicle.getTurretControllerIndex());
         }

         if (vehicle.hasPassengerWeaponStation()) {
            $i$f$forEach = Math.max($i$f$forEach, vehicle.getPassengerWeaponStationControllerIndex());
         }

         $i$f$forEach = RangesKt.coerceIn($i$f$forEach, 0, Math.max(0, seats - 1));
         int i = 0;
         int var13 = $i$f$forEach;
         if (i <= $i$f$forEach) {
            while (true) {
               Cow var10000 = (Cow)EntityType.COW.create((Level)this.level);
               if (var10000 == null) {
                  break;
               }

               Cow cow = var10000;
               cow.setNoAi(true);
               cow.setInvulnerable(true);
               cow.setSilent(true);
               cow.setPos(vehicle.position());
               cow.addTag("bvp_war_fixture");
               if (!this.level.addFreshEntity((Entity)cow)) {
                  break;
               }

               if (!cow.startRiding(vehicle, true)) {
                  cow.discard();
                  break;
               }

               unit.getCrew().add(cow);
               if (i == var13) {
                  break;
               }

               i++;
            }
         }

         Entity var14 = vehicle.hasTurret() ? vehicle.getNthEntity(vehicle.getTurretControllerIndex()) : null;
         Mob var10001 = var14 instanceof Mob ? (Mob)var14 : null;
         if ((var14 instanceof Mob ? (Mob)var14 : null) == null) {
            var10001 = (Mob)CollectionsKt.firstOrNull(unit.getCrew());
         }

         unit.setGunner(var10001);
      }

      public final void loadout(@NotNull WarDiagnostics.Unit unit, @NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         JsonObject var10000 = AircraftArmamentRegistry.INSTANCE.getAircraft().get(new ResourceLocation("berts_vehicle_pack", unit.getId()));
         if (var10000 == null) {
            WarDiagnostics.Run $this$loadout_u24lambda_u243 = this;
            int $i$a$_run_WarDiagnostics$Run$loadout$definition$1 = 0;
            $this$loadout_u24lambda_u243.notes.add("no armament " + unit.getId());
         } else {
            JsonObject definition = var10000;
            CompoundTag selections = new CompoundTag();
            CompoundTag counts = new CompoundTag();
            Iterator $this$loadout_u24lambda_u243 = AircraftArmamentRegistry.INSTANCE.mounts(definition).iterator();
            int it = 0;

            label79:
            while ($this$loadout_u24lambda_u243.hasNext()) {
               int mountIndex = it++;
               JsonObject mount = (JsonObject)$this$loadout_u24lambda_u243.next();
               JsonArray var52 = mount.getAsJsonArray("AllowedStores");
               if (var52 != null) {
                  Iterable $this$mapNotNull$iv = (Iterable)var52;
                  int $i$f$mapNotNull = 0;
                  var destination$iv$iv = new ArrayList();
                  int $i$f$mapNotNullTo = 0;
                  int $i$f$forEach = 0;

                  for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                     int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                     JsonElement value = (JsonElement)element$iv$iv$iv;
                     int $i$a$_mapNotNull_WarDiagnostics$Run$loadout$options$1 = 0;
                     var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation(value.getAsString()));
                     Triple var54;
                     if (var10000 == null) {
                        var54 = null;
                     } else {
                        JsonObject store = var10000;
                        int copies = AircraftPylonRacks.INSTANCE.maxCopies(definition, mount, store);
                        var54 = copies >= 1 && !Intrinsics.areEqual(this.guidance(store), "OTHER") ? new Triple(value.getAsString(), store, copies) : null;
                     }

                     if (var54 != null) {
                        Object it$iv$iv = var54;
                        int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                        destination$iv$iv.add(it$iv$iv);
                     }
                  }

                  List options = (List)destination$iv$iv;
                  if (!options.isEmpty()) {
                     Iterable $this$map$iv = options;
                     int $i$f$map = 0;
                     var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                     int $i$f$mapTo = 0;

                     for (Object item$iv$iv : $this$map$iv) {
                        Triple var49 = (Triple)item$iv$iv;
                        int $i$a$_map_WarDiagnostics$Run$loadout$kinds$1 = 0;
                        destination$iv$ivx.add(this.guidance((JsonObject)var49.getSecond()));
                     }

                     List kinds = CollectionsKt.distinct((List)destination$iv$ivx);
                     String kind = (String)kinds.get((mountIndex + unit.getSlot()) % kinds.size());
                     Iterable $this$first$iv = options;
                     int $i$f$first = 0;

                     for (Object element$iv : $this$first$iv) {
                        Triple itx = (Triple)element$iv;
                        $i$f$forEach = 0;
                        if (Intrinsics.areEqual(this.guidance((JsonObject)itx.getSecond()), kind)) {
                           Triple var39 = (Triple)element$iv;
                           String var41 = (String)var39.component1();
                           int var43 = ((Number)var39.component3()).intValue();
                           selections.putString(mount.get("Id").getAsString(), var41);
                           counts.putInt(mount.get("Id").getAsString(), var43);
                           continue label79;
                        }
                     }

                     throw new NoSuchElementException("Collection contains no element matching the predicate.");
                  }
               }
            }

            if (selections.isEmpty()) {
               this.notes.add("no stores for " + unit.getId());
            } else {
               CompoundTag var55 = vehicle.getPersistentData();
               CompoundTag var33 = new CompoundTag();
               String var31 = "BvpAircraftArmament";
               CompoundTag var30 = var55;
               int $i$a$_also_WarDiagnostics$Run$loadout$2 = 0;
               var33.put("Selections", (Tag)selections);
               var33.put("Counts", (Tag)counts);
               kotlin.Unit var32 = kotlin.Unit.INSTANCE;
               var30.put(var31, (Tag)var33);
            }
         }
      }

      @NotNull
      public final String guidance(@NotNull JsonObject store) {
         Intrinsics.checkNotNullParameter(store, "store");
         JsonElement var10000 = store.get("Category");
         if (var10000 != null) {
            String var6 = var10000.getAsString();
            if (var6 != null) {
               String var7 = null;
               label101: {
                  label107: {
                     String var13 = null;
                     String category = var6;
                     switch (category.hashCode()) {
                        case -1499952900:
                           if (category.equals("LASER_GUIDED")) {
                              var7 = "MISSILE_LASER";
                              break label101;
                           }
                           break label107;
                        case -1150626692:
                           if (category.equals("COMMAND_GUIDED")) {
                              String var16 = null;
                              label85: {
                                 JsonObject var14 = store.getAsJsonObject("CommandGuidance");
                                 if (var14 != null) {
                                    var10000 = var14.get("Mode");
                                    if (var10000 != null) {
                                       var16 = var10000.getAsString();
                                       if (var16 != null) {
                                          break label85;
                                       }
                                    }
                                 }

                                 var16 = "?";
                              }

                              var7 = "MISSILE_" + var16;
                              break label101;
                           }
                           break label107;
                        case -912900581:
                           if (!category.equals("AIR_TO_AIR")) {
                              break label107;
                           }
                           break;
                        case -308208906:
                           if (!category.equals("AIR_TO_GROUND")) {
                              break label107;
                           }
                           break;
                        case 2044578:
                           if (category.equals("BOMB")) {
                              String var10 = null;
                              label73: {
                                 JsonObject var8 = store.getAsJsonObject("Bomb");
                                 if (var8 != null) {
                                    var10000 = var8.get("Mode");
                                    if (var10000 != null) {
                                       var10 = var10000.getAsString();
                                       if (var10 != null) {
                                          break label73;
                                       }
                                    }
                                 }

                                 var10 = "DUMB";
                              }

                              JsonObject var10001 = store.getAsJsonObject("Bomb");
                              var7 = "BOMB_" + var10 + ((var10001 != null ? var10001.has("Cluster") : false) ? "_CLUSTER" : "");
                              break label101;
                           }
                           break label107;
                        case 327883716:
                           if (!category.equals("ANTI_RADIATION")) {
                              break label107;
                           }
                           break;
                        case 626485945:
                           if (category.equals("MISSILE_LAUNCHER")) {
                              var7 = "OTHER";
                              break label101;
                           }
                           break label107;
                        case 714151482:
                           if (category.equals("ROCKET_POD")) {
                              var7 = "ROCKETS";
                              break label101;
                           }
                           break label107;
                        case 1096673926:
                           if (category.equals("GUN_POD")) {
                              var7 = "GUN_POD";
                              break label101;
                           }
                        default:
                           break label107;
                     }

                     label79: {
                        JsonObject var11 = store.getAsJsonObject("Guidance");
                        if (var11 != null) {
                           var10000 = var11.get("Mode");
                           if (var10000 != null) {
                              var13 = var10000.getAsString();
                              if (var13 != null) {
                                 break label79;
                              }
                           }
                        }

                        var13 = category;
                     }

                     var7 = "FFA_" + var13;
                     break label101;
                  }

                  var7 = "OTHER";
               }

               String it = var7;
               int $i$a$_let_WarDiagnostics$Run$guidance$1 = 0;
               return !Intrinsics.areEqual(it, "MISSILE_MCLOS") && !Intrinsics.areEqual(it, "MISSILE_SACLOS") ? it : "OTHER";
            }
         }

         return "OTHER";
      }

      @NotNull
      public final List<WarDiagnostics.Unit> enemies(@NotNull WarDiagnostics.Unit unit) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Iterable $this$filter$iv = this.units;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            boolean var14;
            label38: {
               WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv$iv;
               int $i$a$_filter_WarDiagnostics$Run$enemies$1 = 0;
               if (it.getTeam() != unit.getTeam()) {
                  VehicleEntity var10000 = it.getVehicle();
                  if (var10000 == null) {
                     var14 = false;
                  } else {
                     VehicleEntity v = var10000;
                     int $i$a$_let_WarDiagnostics$Run$enemies$1$1 = 0;
                     var14 = !v.isRemoved() && !v.isWreck();
                  }

                  if (var14) {
                     var14 = true;
                     break label38;
                  }
               }

               var14 = false;
            }

            if (var14) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         return (List<WarDiagnostics.Unit>)destination$iv$iv;
      }

      public final void retarget(@NotNull WarDiagnostics.Unit unit, @NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         List foes = this.enemies(unit);
         boolean air = WarDiagnostics.airDefence.contains(unit.getId());
         List var10000;
         if (unit.getKind() == WarDiagnostics.Kind.JET) {
            Iterable $this$filter$iv = foes;
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv$iv;
               int $i$a$_filter_WarDiagnostics$Run$retarget$preferred$1 = 0;
               if (it.getKind() == WarDiagnostics.Kind.GROUND) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            var10000 = (List)destination$iv$iv;
         } else if (air) {
            Iterable $this$filter$iv = foes;
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$ivx : $this$filter$iv) {
               WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv$ivx;
               int $i$a$_filter_WarDiagnostics$Run$retarget$preferred$2 = 0;
               if (it.getKind() != WarDiagnostics.Kind.GROUND) {
                  destination$iv$iv.add(element$iv$ivx);
               }
            }

            var var20 = (Collection & List)destination$iv$iv;
            if (!var20.isEmpty()) {
               var10000 = var20;
            } else {
               $i$f$filter = 0;
               Iterable $this$filter$ivx = foes;
               int $i$f$filterx = 0;
               var destination$iv$ivx = new ArrayList();
               int $i$f$filterTox = 0;

               for (Object element$iv$ivxx : $this$filter$ivx) {
                  WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv$ivxx;
                  int $i$a$_filter_WarDiagnostics$Run$retarget$preferred$3$1 = 0;
                  if (it.getKind() == WarDiagnostics.Kind.GROUND) {
                     destination$iv$ivx.add(element$iv$ivxx);
                  }
               }

               var10000 = (List)destination$iv$ivx;
            }

            var10000 = var10000;
         } else if (unit.getKind() == WarDiagnostics.Kind.HELI) {
            Iterable $this$filter$iv = foes;
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$ivxxx : $this$filter$iv) {
               WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv$ivxxx;
               int $i$a$_filter_WarDiagnostics$Run$retarget$preferred$4 = 0;
               if (it.getKind() == WarDiagnostics.Kind.GROUND) {
                  destination$iv$iv.add(element$iv$ivxxx);
               }
            }

            var10000 = (List)destination$iv$iv;
         } else {
            Iterable $this$filter$iv = foes;
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$ivxxxx : $this$filter$iv) {
               WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv$ivxxxx;
               int $i$a$_filter_WarDiagnostics$Run$retarget$preferred$5 = 0;
               if (it.getKind() != WarDiagnostics.Kind.JET) {
                  destination$iv$iv.add(element$iv$ivxxxx);
               }
            }

            var10000 = (List)destination$iv$iv;
         }

         List preferred = var10000;
         Iterable $this$minByOrNull$iv = preferred;
         int $i$f$minByOrNull = 0;
         Iterator iterator$iv = $this$minByOrNull$iv.iterator();
         WarDiagnostics.Unit _bestUnit = null;
         if (!iterator$iv.hasNext()) {
            _bestUnit = null;
         } else {
            Object minElem$iv = iterator$iv.next();
            if (!iterator$iv.hasNext()) {
               _bestUnit = (WarDiagnostics.Unit)minElem$iv;
            } else {
               WarDiagnostics.Unit it = (WarDiagnostics.Unit)minElem$iv;
               int $i$a$_minByOrNull_WarDiagnostics$Run$retarget$best$1 = 0;
               VehicleEntity var64 = it.getVehicle();
               Intrinsics.checkNotNull(var64);
               double minValue$iv = var64.distanceToSqr(vehicle);

               do {
                  Object e$iv = iterator$iv.next();
                  WarDiagnostics.Unit itx = (WarDiagnostics.Unit)e$iv;
                  int $i$a$_minByOrNull_WarDiagnostics$Run$retarget$best$1x = 0;
                  VehicleEntity var65 = itx.getVehicle();
                  Intrinsics.checkNotNull(var65);
                  double v$iv = var65.distanceToSqr(vehicle);
                  if (Double.compare(minValue$iv, v$iv) > 0) {
                     minElem$iv = e$iv;
                     minValue$iv = v$iv;
                  }
               } while (iterator$iv.hasNext());

               _bestUnit = (WarDiagnostics.Unit)minElem$iv;
            }
         }

         VehicleEntity best = _bestUnit != null ? _bestUnit.getVehicle() : null;
         unit.setTarget(best);
         if (unit.getKind() == WarDiagnostics.Kind.GROUND && best != null) {
            vehicle.setAiTurretTargetUUID(best.getUUID().toString());
            if (vehicle.hasPassengerWeaponStation()) {
               vehicle.setAiPassengerWeaponTargetUUID(best.getUUID().toString());
            }
         }

         if (unit.getKind() == WarDiagnostics.Kind.HELI) {
            WarDiagnostics.WarFlight var66 = this.flights.get(vehicle);
            if (var66 != null) {
               var66.setFace(best != null ? best.position() : null);
            }
         }
      }

      public final void drive(@NotNull WarDiagnostics.Unit unit, @NotNull VehicleEntity vehicle, boolean moving) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Vec3 end = unit.getHome().add(unit.getWaypoint() == 0 ? -16.0 : 16.0, 0.0, 0.0);
         double dx = end.x - vehicle.getX();
         double dz = end.z - vehicle.getZ();
         double distance = Math.sqrt(dx * dx + dz * dz);
         if (distance < 5.0) {
            unit.setWaypoint(1 - unit.getWaypoint());
            unit.setBestDistance(Double.MAX_VALUE);
            unit.setProgressAt(this.age);
         }

         if (distance < unit.getBestDistance() - 1.0) {
            unit.setBestDistance(distance);
            unit.setProgressAt(this.age);
         } else if (this.age - unit.getProgressAt() > 160) {
            unit.setSteerSign(-unit.getSteerSign());
            unit.setProgressAt(this.age);
            unit.setBestDistance(distance);
         }

         float want = (float)Math.toDegrees(Math.atan2(-dx, dz));
         float error = Mth.wrapDegrees(want - vehicle.getYRot()) * unit.getSteerSign();
         vehicle.setForwardInputDown(moving && Math.abs(error) < 100.0F);
         vehicle.setBackInputDown(false);
         vehicle.setLeftInputDown(moving && error < -6.0F);
         vehicle.setRightInputDown(moving && error > 6.0F);
         vehicle.setUpInputDown(false);
         vehicle.setSprintInputDown(false);
      }

      @NotNull
      public final List<String> weapons(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return CollectionsKt.toList(vehicle.getGunDataMap().keySet());
      }

      public final double perTick(@NotNull WarDiagnostics.Unit unit, @NotNull VehicleEntity vehicle, @NotNull String name) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(name, "name");
         Map $this$getOrPut$iv = unit.getCadence();
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(name);
         Object var12;
         if (value$iv == null) {
            int $i$a$_getOrPut_WarDiagnostics$Run$perTick$1 = 0;
            GunData data = vehicle.getGunData(name);
            double var10000;
            if (data == null) {
               var10000 = 0.05;
            } else {
               int rpm = RangesKt.coerceAtLeast(data.get(GunProp.RPM).intValue(), 1);
               int reload = Math.max(data.get(GunProp.EMPTY_RELOAD_TIME).intValue(), data.get(GunProp.NORMAL_RELOAD_TIME).intValue());
               var10000 = data.get(GunProp.MAGAZINE).intValue() <= 1 && reload > 0 ? Math.min(rpm / 1200.0, 1.0 / reload) : rpm / 1200.0;
            }

            Object answer$iv = var10000;
            $this$getOrPut$iv.put(name, answer$iv);
            var12 = answer$iv;
         } else {
            var12 = value$iv;
         }

         return ((Number)var12).doubleValue();
      }

      public final void fireGround(@NotNull WarDiagnostics.Unit unit, @NotNull VehicleEntity vehicle, @NotNull WarDiagnostics.Phase current) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(current, "current");
         VehicleEntity var10000 = unit.getTarget();
         if (var10000 != null) {
            VehicleEntity name = var10000;
            int $i$a$_takeIf_WarDiagnostics$Run$fireGround$target$1 = 0;
            var10000 = !name.isRemoved() && !name.isWreck() ? name : null;
            if (var10000 != null) {
               VehicleEntity target = var10000;
               Mob var14 = unit.getGunner();
               if (var14 == null) {
                  return;
               }

               Mob gunner = var14;
               if (this.age % 2 == 0) {
                  boolean var15;
                  label41: {
                     Vec3 from = vehicle.getShootPos((Entity)gunner, 1.0F);
                     Vec3 to = target.getBoundingBox().getCenter().subtract(from);
                     if (to.lengthSqr() < 160000.0) {
                        Vec3 var10001 = vehicle.getShootDirectionForHud((Entity)gunner, 1.0F);
                        Intrinsics.checkNotNull(to);
                        if (VectorToolKt.angleTo(var10001, to) < 5.0) {
                           var15 = true;
                           break label41;
                        }
                     }

                     var15 = false;
                  }

                  unit.setAligned(var15);
               }

               if (!unit.getAligned()) {
                  return;
               }

               for (String namex : this.weapons(vehicle)) {
                  this.shoot(unit, vehicle, namex, target, current);
               }

               return;
            }
         }
      }

      public final void shoot(
         @NotNull WarDiagnostics.Unit unit,
         @NotNull VehicleEntity vehicle,
         @NotNull String name,
         @Nullable VehicleEntity target,
         @NotNull WarDiagnostics.Phase current
      ) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(name, "name");
         Intrinsics.checkNotNullParameter(current, "current");
         Map $this$getOrPut$iv = unit.getCredit();
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(name);
         Object var10000;
         if (value$iv == null) {
            int $i$a$_getOrPut_WarDiagnostics$Run$shoot$owed$1 = 0;
            Object answer$iv = (unit.getSlot() * 0.37 + name.length() * 0.11) % 1.0;
            $this$getOrPut$iv.put(name, answer$iv);
            var10000 = answer$iv;
         } else {
            var10000 = value$iv;
         }

         double owed = ((Number)var10000).doubleValue() + this.perTick(unit, vehicle, name);
         int shots = 0;

         while (owed >= 1.0 && shots < 3) {
            owed--;
            shots++;
            ShotResult result = vehicle.vehicleShootResult(null, name, target != null ? target.getUUID() : null, null);
            if (result.isAccepted()) {
               int var15 = current.getAccepted();
               current.setAccepted(var15 + 1);
               var10000 = current.getFiredByWeapon().merge(unit.getId() + "/" + name, 1, Integer::sum);
            } else {
               var10000 = current.getRejected().merge(result.getReason().toString(), 1, Integer::sum);
            }
         }

         unit.getCredit().put(name, RangesKt.coerceAtMost(owed, 3.0));
      }

      public final void fireAir(@NotNull WarDiagnostics.Unit unit, @NotNull VehicleEntity vehicle, @NotNull WarDiagnostics.Phase current) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(current, "current");
         VehicleEntity var10000 = unit.getTarget();
         if (var10000 != null) {
            VehicleEntity selections = var10000;
            int $i$a$_takeIf_WarDiagnostics$Run$fireAir$target$1 = 0;
            var10000 = !selections.isRemoved() && !selections.isWreck() ? selections : null;
         } else {
            var10000 = null;
         }

         VehicleEntity target = var10000;
         if (target != null) {
            Vec3 ahead = target.position().subtract(vehicle.position());
            Vec3 nose = vehicle.getLookAngle();
            if (ahead.lengthSqr() < 67600.0) {
               Intrinsics.checkNotNull(nose);
               Intrinsics.checkNotNull(ahead);
               if (VectorToolKt.angleTo(nose, ahead) < (unit.getKind() == WarDiagnostics.Kind.HELI ? 25.0 : 12.0)) {
                  for (String name : this.weapons(vehicle)) {
                     this.shoot(unit, vehicle, name, target, current);
                  }
               }
            }
         }

         JsonObject var68 = AircraftArmamentManager.definition(vehicle);
         if (var68 != null) {
            JsonObject definition = var68;
            CompoundTag selections = vehicle.getPersistentData().getCompound("BvpAircraftArmament").getCompound("Selections");
            Iterable $this$filter$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               JsonObject it = (JsonObject)element$iv$iv;
               int $i$a$_filter_WarDiagnostics$Run$fireAir$mounts$1 = 0;
               if (selections.contains(it.get("Id").getAsString())) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            List mounts = (List)destination$iv$iv;
            if (!mounts.isEmpty()) {
               JsonObject next = (JsonObject)mounts.get(unit.getReleaseCursor() % mounts.size());
               JsonObject var69 = AircraftArmamentRegistry.INSTANCE
                  .getStores()
                  .get(ResourceLocation.tryParse(selections.getString(next.get("Id").getAsString())));
               if (var69 != null) {
                  JsonObject nextStore = var69;
                  String nextKind = this.guidance(nextStore);
                  if (!StringsKt.startsWith(nextKind, "FFA", false)) {
                     var10000 = null;
                  } else {
                     JsonElement var71 = nextStore.get("Category");
                     boolean air = Intrinsics.areEqual(var71 != null ? var71.getAsString() : null, "AIR_TO_AIR");
                     Iterable $this$filter$ivx = this.enemies(unit);
                     int $i$f$filterx = 0;
                     var destination$iv$ivx = new ArrayList();
                     int $i$f$filterTox = 0;

                     for (Object element$iv$ivx : $this$filter$ivx) {
                        WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv$ivx;
                        int $i$a$_filter_WarDiagnostics$Run$fireAir$ffaTarget$1 = 0;
                        if (it.getKind() != WarDiagnostics.Kind.GROUND == air) {
                           destination$iv$ivx.add(element$iv$ivx);
                        }
                     }

                     $this$filter$ivx = (List)destination$iv$ivx;
                     $i$f$filterx = 0;
                     Iterator iterator$iv = $this$filter$ivx.iterator();
                     WarDiagnostics.Unit var41 = null;
                     if (!iterator$iv.hasNext()) {
                        var41 = null;
                     } else {
                        Object _acc = iterator$iv.next();
                        if (!iterator$iv.hasNext()) {
                           var41 = (WarDiagnostics.Unit)_acc;
                        } else {
                           WarDiagnostics.Unit it = (WarDiagnostics.Unit)_acc;
                           int $i$a$_minByOrNull_WarDiagnostics$Run$fireAir$ffaTarget$2 = 0;
                           var10000 = it.getVehicle();
                           Intrinsics.checkNotNull(var10000);
                           double minValue$iv = var10000.distanceToSqr(vehicle);

                           do {
                              Object e$iv = iterator$iv.next();
                              WarDiagnostics.Unit itx = (WarDiagnostics.Unit)e$iv;
                              int $i$a$_minByOrNull_WarDiagnostics$Run$fireAir$ffaTarget$2x = 0;
                              var10000 = itx.getVehicle();
                              Intrinsics.checkNotNull(var10000);
                              double v$iv = var10000.distanceToSqr(vehicle);
                              if (Double.compare(minValue$iv, v$iv) > 0) {
                                 _acc = e$iv;
                                 minValue$iv = v$iv;
                              }
                           } while (iterator$iv.hasNext());

                           var41 = (WarDiagnostics.Unit)_acc;
                        }
                     }

                     var10000 = var41 != null ? var41.getVehicle() : null;
                  }

                  VehicleEntity ffaTarget = var10000;
                  if (ffaTarget != null) {
                     AircraftMissileLauncher var10001 = AircraftMissileLauncher.INSTANCE;
                     ServerPlayer var10003 = this.player;
                     String var10004 = "AircraftStore:" + next.get("Id").getAsString();
                     Vec3 var10005 = ffaTarget.getBoundingBox().getCenter().subtract(vehicle.position()).normalize();
                     Intrinsics.checkNotNullExpressionValue(var10005, "normalize(...)");
                     unit.setFfaLock(var10001.updateToward(vehicle, var10003, var10004, var10005, nextStore));
                  } else if (StringsKt.startsWith(nextKind, "FFA", false)) {
                     unit.setFfaLock(-1);
                  }

                  if ((this.age + unit.getSlot() * 7) % 40 == 0) {
                     if (StringsKt.startsWith(nextKind, "FFA", false)) {
                        if (unit.getFfaLock() != 2) {
                           current.getRejected().merge("FFA_NOT_LOCKED_" + nextKind, 1, Integer::sum);
                           unit.setFfaWait(unit.getFfaWait() + 1);
                           if (unit.getFfaWait() >= 3) {
                              unit.setFfaWait(0);
                              $i$f$filterTo = unit.getReleaseCursor();
                              unit.setReleaseCursor($i$f$filterTo + 1);
                           }

                           return;
                        }

                        unit.setFfaWait(0);
                     } else if (target == null) {
                        return;
                     }

                     int var42 = unit.getReleaseCursor();
                     unit.setReleaseCursor(var42 + 1);
                     JsonObject pair = (JsonObject)mounts.get(var42 % mounts.size());
                     String id = selections.getString(pair.get("Id").getAsString());
                     JsonObject var75 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(id));
                     if (var75 != null) {
                        JsonObject store = var75;
                        String kind = this.guidance(store);
                        var10000 = ffaTarget;
                        if (ffaTarget == null) {
                           var10000 = target;
                           if (target == null) {
                              return;
                           }
                        }

                        VehicleEntity aim = var10000;
                        Vec3 var77 = (Vec3)CollectionsKt.firstOrNull(AircraftArmamentRegistry.INSTANCE.mountPositions(pair));
                        if (var77 != null) {
                           Vec3 mount = var77;
                           String channel = "AircraftStore:" + pair.get("Id").getAsString();
                           if (StringsKt.contains(kind, "LASER", false)
                              || StringsKt.contains(kind, "TV", false)
                              || Intrinsics.areEqual(kind, "MISSILE_TV")) {
                              AircraftDesignationData.Companion var78 = AircraftDesignationData.Companion;
                              ServerLevel var84 = this.level;
                              Intrinsics.checkNotNullExpressionValue(this.level, "level");
                              AircraftDesignationData var79 = var78.get(var84);
                              UUID var85 = vehicle.getUUID();
                              Intrinsics.checkNotNullExpressionValue(var85, "getUUID(...)");
                              var79.put(var85, aim.getBoundingBox().getCenter(), aim);
                           }

                           if (Intrinsics.areEqual(kind, "BOMB_GPS")) {
                              BlockPos var86 = BlockPos.containing((Position)aim.position());
                              Intrinsics.checkNotNullExpressionValue(var86, "containing(...)");
                              AircraftBombTargeting.setDiagnosticGpsTarget(vehicle, var86);
                           }

                           boolean var80;
                           if (StringsKt.startsWith(kind, "BOMB", false)) {
                              var80 = AircraftBombLauncher.launch(vehicle, this.player, mount, store, null, new Vec3(0.0, -2.5, 0.0));
                           } else if (StringsKt.startsWith(kind, "MISSILE", false)) {
                              var80 = AircraftLaserLauncher.launch$default(vehicle, this.player, mount, store, channel, null, 32, null);
                           } else if (StringsKt.startsWith(kind, "FFA", false)) {
                              Vec3 origin = vehicle.position().add(0.0, -1.5, 0.0);
                              AircraftMissileLauncher var81 = AircraftMissileLauncher.INSTANCE;
                              ServerPlayer var10002 = this.player;
                              Intrinsics.checkNotNull(origin);
                              Vec3 var87 = aim.getBoundingBox().getCenter().subtract(origin).normalize();
                              Intrinsics.checkNotNullExpressionValue(var87, "normalize(...)");
                              var80 = var81.launchAt(vehicle, var10002, channel, origin, var87, store);
                           } else if (!Intrinsics.areEqual(kind, "ROCKETS") && !Intrinsics.areEqual(kind, "GUN_POD")) {
                              var80 = false;
                           } else {
                              List natives = AircraftArmamentManager.INSTANCE.nativeWeapons$superbwarfare(pair, id);
                              Iterable $this$forEach$iv = natives;
                              int $i$f$forEach = 0;

                              for (Object element$iv : $this$forEach$iv) {
                                 String it = (String)element$iv;
                                 int $i$a$_forEach_WarDiagnostics$Run$fireAir$ok$1 = 0;
                                 this.shoot(unit, vehicle, it, aim, current);
                              }

                              var80 = !natives.isEmpty();
                           }

                           boolean ok = var80;
                           if (ok) {
                              current.getReleasesByGuidance().merge(kind, 1, Integer::sum);
                              Integer var82 = current.getFiredByWeapon().merge(unit.getId() + "/" + id, 1, Integer::sum);
                           } else {
                              Integer var83 = current.getRejected().merge("RELEASE_FAILED_" + kind, 1, Integer::sum);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      public final void rearm(@NotNull WarDiagnostics.Unit unit, @NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         if ((this.age + unit.getSlot() * 13) % 100 == 0) {
            boolean cycle = (this.age / 100 + unit.getSlot()) % 2 == 0;

            for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)vehicle.getGunDataMap().entrySet()) {
               String name = (String)var5.getKey();
               GunData data = (GunData)var5.getValue();
               int magazine = RangesKt.coerceAtLeast(data.get(GunProp.MAGAZINE).intValue(), 1);
               boolean low = data.ammo.get() < magazine / 3 + 1 || data.overHeat.get();
               int consumers = data.get(GunProp.AMMO_CONSUMER).size();
               if (low || cycle && consumers > 1) {
                  vehicle.modifyGunData(name, _a0 -> WarDiagnostics.Run.rearm$lambda$32(low, magazine, cycle, consumers, vehicle, _a0));
               }
            }
         }
      }

      public final void observeHits(boolean on) {
         VehicleHitObserver.setListener(!on ? null : (_a0, _a1, _a2, _a3) -> WarDiagnostics.Run.observeHits$lambda$35(this, _a0, _a1, _a2, _a3));
      }

      public final void lifecycle(@NotNull WarDiagnostics.Unit unit) {
         Intrinsics.checkNotNullParameter(unit, "unit");
         VehicleEntity vehicle = unit.getVehicle();
         if (vehicle == null) {
            if (this.age >= unit.getRespawnAt()) {
               this.spawn(unit);
            }
         } else {
            if (vehicle.isRemoved() || vehicle.isWreck() || vehicle.getHealth() <= 0.0F) {
               if (unit.getWreckedAt() < 0) {
                  unit.setWreckedAt(this.age);
                  this.kills.merge(unit.getId(), 1, Integer::sum);
               }

               if (this.age - unit.getWreckedAt() >= 100 || vehicle.isRemoved()) {
                  this.byVehicle.remove(vehicle);
                  this.flights.remove(vehicle);
                  Iterable $this$forEach$iv = unit.getCrew();
                  int $i$f$forEach = 0;

                  for (Object element$iv : $this$forEach$iv) {
                     Mob it = (Mob)element$iv;
                     int $i$a$_forEach_WarDiagnostics$Run$lifecycle$2 = 0;
                     it.stopRiding();
                     it.discard();
                  }

                  unit.getCrew().clear();
                  unit.setGunner(null);
                  if (!vehicle.isRemoved()) {
                     vehicle.discard();
                  }

                  unit.setVehicle(null);
                  unit.setRespawnAt(this.age + 20);
               }
            }
         }
      }

      public final void tick() {
         long t0 = System.nanoTime();
         if (this.age == 40) {
            this.roster();
            Iterable $this$forEach$iv = this.units;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv;
               int $i$a$_forEach_WarDiagnostics$Run$tick$1 = 0;
               this.spawn(it);
            }

            Pair[] var16 = new Pair[]{TuplesKt.to("units", this.units.size())};
            this.log("warmup", "START", var16);
         }

         Iterable $this$firstOrNull$iv = WarDiagnostics.schedule;
         int $i$f$firstOrNull = 0;
         Iterator var24 = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (var24.hasNext()) {
               Object element$iv = var24.next();
               Pair it = (Pair)element$iv;
               int $i$a$_firstOrNull_WarDiagnostics$Run$tick$next$1 = 0;
               if (((Number)it.getSecond()).intValue() != this.age) {
                  continue;
               }

               var10000 = (LinkedHashMap)element$iv;
               break;
            }

            var10000 = null;
            break;
         }

         Pair next = (Pair)var10000;
         if (next != null) {
            if (this.phase != null) {
               WarDiagnostics.Phase it = this.phase;
               int $i$a$_let_WarDiagnostics$Run$tick$2 = 0;
               this.log(it.getName(), "END");
            }

            String var19 = (String)next.getFirst();
            if (Intrinsics.areEqual(var19, "war")) {
               this.observeHits(true);
            } else if (Intrinsics.areEqual(var19, "end")) {
               this.finish("COMPLETE", null);
               return;
            }

            WarDiagnostics.Phase var20 = new WarDiagnostics.Phase((String)next.getFirst());
            int $i$a$_also_WarDiagnostics$Run$tick$3 = 0;
            this.phases.add(var20);
            this.phase = var20;
            this.log((String)next.getFirst(), "START");
         }

         WarDiagnostics.Phase current = this.phase;
         boolean war = Intrinsics.areEqual(current != null ? current.getName() : null, "war");
         var10000 = this.units.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         var24 = (Iterator)var10000;

         while (var24.hasNext()) {
            var10000 = var24.next();
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            WarDiagnostics.Unit unit = (WarDiagnostics.Unit)var10000;
            if (this.age < 40) {
               break;
            }

            this.lifecycle(unit);
            var10000 = unit.getVehicle();
            if (var10000 != null) {
               VehicleEntity vehicle = (VehicleEntity)var10000;
               if (!vehicle.isWreck()) {
                  label160: {
                     if ((this.age + unit.getSlot() * 3) % 20 != 0) {
                        var10000 = unit.getTarget();
                        boolean var48;
                        if (var10000 == null) {
                           var48 = false;
                        } else {
                           VehicleEntity it = (VehicleEntity)var10000;
                           int $i$a$_let_WarDiagnostics$Run$tick$4 = 0;
                           var48 = it.isRemoved() || it.isWreck();
                        }

                        if (!var48) {
                           break label160;
                        }
                     }

                     this.retarget(unit, vehicle);
                  }

                  if (unit.getKind() == WarDiagnostics.Kind.GROUND) {
                     this.drive(unit, vehicle, true);
                     if (war && current != null) {
                        this.rearm(unit, vehicle);
                        this.fireGround(unit, vehicle, current);
                     }
                  } else if (war && current != null) {
                     this.rearm(unit, vehicle);
                     this.fireAir(unit, vehicle, current);
                  }
               }
            }
         }

         if (current != null && this.age % 20 == 0) {
            int projectiles = 0;

            for (Entity entity : this.level.getAllEntities()) {
               if (entity instanceof Projectile) {
                  projectiles++;
               }

               if (this.age % 100 == 0) {
                  String var53;
                  label130: {
                     ResourceLocation var10001 = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
                     if (var10001 != null) {
                        var53 = var10001.getPath();
                        if (var53 != null) {
                           break label130;
                        }
                     }

                     var53 = "?";
                  }

                  current.getEntitySamples().merge(var53, 1L, Long::sum);
               }
            }

            if (this.age % 100 == 0) {
               int var35 = current.getEntitySampleCount();
               current.setEntitySampleCount(var35 + 1);
            }

            current.getProjectiles().add(projectiles);
            ArrayList var50 = current.getLiveVehicles();
            var var36 = this.units;
            ArrayList var14 = var50;
            int $i$f$count = 0;
            int var52;
            if (var36 instanceof Collection && var36.isEmpty()) {
               var52 = 0;
            } else {
               int count$iv = 0;

               for (Object element$iv : var36) {
                  WarDiagnostics.Unit it = (WarDiagnostics.Unit)element$iv;
                  int $i$a$_count_WarDiagnostics$Run$tick$6 = 0;
                  VehicleEntity var51 = it.getVehicle();
                  if (var51 != null ? !var51.isWreck() : false) {
                     if (++count$iv < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               var52 = count$iv;
            }

            int var15 = var52;
            var14.add(var15);
         }

         this.harnessNanos = this.harnessNanos + (System.nanoTime() - t0);
         if (current != null) {
            current.getWall().add((System.nanoTime() - this.tickStartNanos) / 1000000.0);
            current.getHarness().add(this.harnessNanos / 1000000.0);
            long cpu = WarDiagnostics.INSTANCE.cpu();
            if (cpu >= 0L && this.tickStartCpu >= 0L) {
               current.getCpu().add((cpu - this.tickStartCpu) / 1000000.0);
            }
         }

         int var30 = this.age++;
      }

      public final void log(@NotNull String phase, @NotNull String event, @NotNull Pair<String, ? extends Object>... extra) {
         Intrinsics.checkNotNullParameter(phase, "phase");
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(extra, "extra");
         Mod.LOGGER
            .info(
               "BVP_WAR {} {} {} {}",
               this.label,
               phase,
               event,
               ArraysKt.joinToString(extra, " ", "", "", -1, "...", WarDiagnostics.Run::log$lambda$45)
            );
      }

      public final void finish(@NotNull String status, @Nullable String error) {
         Intrinsics.checkNotNullParameter(status, "status");
         if (!this.finished) {
            this.finished = true;
            if (this.phase != null) {
               WarDiagnostics.Phase it = this.phase;
               int $i$a$_let_WarDiagnostics$Run$finish$1 = 0;
               this.log(it.getName(), "END");
            } else {
               Object var10000 = null;
            }

            this.phase = null;
            Pair[] dir = new Pair[15];
            dir[0] = TuplesKt.to("schema", 1);
            dir[1] = TuplesKt.to("status", status);
            dir[2] = TuplesKt.to("error", error);
            dir[3] = TuplesKt.to("label", this.label);
            String var10003 = this.size.name().toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(var10003, "toLowerCase(...)");
            dir[4] = TuplesKt.to("size", var10003);
            dir[5] = TuplesKt.to("fpsGoal", this.size.getFpsGoal());
            dir[6] = TuplesKt.to("startedUtc", this.startedUtc);
            dir[7] = TuplesKt.to("completedUtc", Instant.now().toString());
            dir[8] = TuplesKt.to("wallSeconds", (System.nanoTime() - this.started) / 1.0E9);
            dir[9] = TuplesKt.to("ticks", this.age);
            Iterable $this$sortedByDescending$iv = this.units;
            String var39 = "units";
            byte var38 = 10;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$sortedByDescending$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$sortedByDescending$iv) {
               Object var99 = null;
               Pair[] element$iv;
               Pair[] var95;
               byte var10001;
               String var10002;
               label289: {
                  WarDiagnostics.Unit $this$forEach$iv = (WarDiagnostics.Unit)item$iv$iv;
                  int $i$a$_map_WarDiagnostics$Run$finish$report$1 = 0;
                  element$iv = new Pair[]{
                     TuplesKt.to("id", $this$forEach$iv.getId()),
                     TuplesKt.to("team", $this$forEach$iv.getTeam()),
                     TuplesKt.to("kind", $this$forEach$iv.getKind().name()),
                     TuplesKt.to("steerSign", $this$forEach$iv.getSteerSign()),
                     null
                  };
                  var95 = element$iv;
                  var10001 = 4;
                  var10002 = "loadout";
                  VehicleEntity element$ivx = $this$forEach$iv.getVehicle();
                  if (element$ivx != null) {
                     CompoundTag it = element$ivx.getPersistentData();
                     if (it != null) {
                        CompoundTag var17 = it.getCompound("BvpAircraftArmament");
                        if (var17 != null) {
                           CompoundTag var18 = var17.getCompound("Selections");
                           if (var18 != null) {
                              CompoundTag s = var18;
                              String var20 = "loadout";
                              byte var21 = 4;
                              int $i$a$_let_WarDiagnostics$Run$finish$report$1$1 = 0;
                              Set var96 = var18.getAllKeys();
                              Intrinsics.checkNotNullExpressionValue(var96, "getAllKeys(...)");
                              Iterable $this$associateWith$iv = var96;
                              int $i$f$associateWith = 0;
                              LinkedHashMap result$iv = new LinkedHashMap(
                                 RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$iv, 10)), 16)
                              );
                              int $i$f$associateWithTo = 0;

                              for (Object element$iv$iv : $this$associateWith$iv) {
                                 Map var97 = result$iv;
                                 String k = (String)element$iv$iv;
                                 Map var33 = var97;
                                 int $i$a$_associateWith_WarDiagnostics$Run$finish$report$1$1$1 = 0;
                                 String var35 = s.getString(k);
                                 var33.put(element$iv$iv, var35);
                              }

                              Map var36 = result$iv;
                              var95 = element$iv;
                              var10001 = var21;
                              var10002 = var20;
                              var99 = var36;
                              break label289;
                           }
                        }
                     }
                  }

                  var99 = null;
               }

               var95[var10001] = TuplesKt.to(var10002, var99);
               destination$iv$iv.add(MapsKt.linkedMapOf(element$iv));
            }

            List var40 = (List)destination$iv$iv;
            dir[var38] = TuplesKt.to(var39, var40);
            dir[11] = TuplesKt.to("notes", this.notes);
            $this$sortedByDescending$iv = this.phases;
            var39 = "phases";
            var38 = 12;
            $i$f$map = 0;
            destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$sortedByDescending$iv, 10));
            $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$sortedByDescending$iv) {
               WarDiagnostics.Phase var77 = (WarDiagnostics.Phase)item$iv$iv;
               int $i$a$_map_WarDiagnostics$Run$finish$report$2 = 0;
               destination$iv$iv.add(var77.report());
            }

            var40 = (List)destination$iv$iv;
            dir[var38] = TuplesKt.to(var39, var40);
            dir[13] = TuplesKt.to("kills", this.kills);
            Set var100 = this.hits.entrySet();
            Intrinsics.checkNotNullExpressionValue(var100, "<get-entries>(...)");
            $this$sortedByDescending$iv = var100;
            $i$f$map = 0;
            $this$sortedByDescending$iv = CollectionsKt.take(
               CollectionsKt.sortedWith((Iterable<Entry<String, double[]>>)$this$sortedByDescending$iv, (a, b) -> Double.compare(b.getValue()[0], a.getValue()[0])), 60
            );
            var39 = "hits";
            var38 = 14;
            $i$f$map = 0;
            int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$sortedByDescending$iv, 10)), 16);
            Map destination$iv$ivx = new LinkedHashMap(capacity$iv);
            int $i$f$associateTo = 0;

            for (Object element$iv$iv : $this$sortedByDescending$iv) {
               Entry it = (Entry)element$iv$iv;
               int $i$a$_associate_WarDiagnostics$Run$finish$report$4 = 0;
               Pair[] var87 = new Pair[]{
                  TuplesKt.to("hits", (int)((double[])it.getValue())[0]),
                  TuplesKt.to("noDamage", (int)((double[])it.getValue())[1]),
                  TuplesKt.to("damage", ((double[])it.getValue())[2])
               };
               Pair var83 = TuplesKt.to(it.getKey(), MapsKt.linkedMapOf(var87));
               destination$iv$ivx.put(var83.getFirst(), var83.getSecond());
            }

            dir[var38] = TuplesKt.to(var39, destination$iv$ivx);
            LinkedHashMap report = MapsKt.linkedMapOf(dir);

            try {
               String[] var50 = new String[]{"bvp-war"};
               Path dirx = Path.of("logs", var50);
               Files.createDirectories(dirx);
               Files.writeString(dirx.resolve(this.label + ".json"), new GsonBuilder().setPrettyPrinting().serializeNulls().create().toJson(report));
            } catch (Exception var43) {
               Mod.LOGGER.error("BVP_WAR report failed", var43);
            } finally {
               this.observeHits(false);
               this.flights.clear();
               Iterable var98 = this.level.getAllEntities();
               Intrinsics.checkNotNullExpressionValue(var98, "getAllEntities(...)");

               for (Object _entObj : CollectionsKt.toList(var98)) {
                  Entity entity = (Entity)_entObj;
                  if (entity instanceof Projectile || entity.getTags().contains("bvp_war_fixture")) {
                     entity.discard();
                  }
               }

               Iterable $this$forEach$iv = this.units;
               capacity$iv = 0;

               for (Object element$ivx : $this$forEach$iv) {
                  WarDiagnostics.Unit u = (WarDiagnostics.Unit)element$ivx;
                  int $i$a$_forEach_WarDiagnostics$Run$finish$2 = 0;
                  Iterable $this$forEach$ivx = u.getCrew();
                  int $i$f$forEach = 0;

                  for (Object element$ivxx : $this$forEach$ivx) {
                     Mob it = (Mob)element$ivxx;
                     int $i$a$_forEach_WarDiagnostics$Run$finish$2$1 = 0;
                     it.discard();
                  }
               }

               Iterable $this$forEach$ivx = this.forced;
               capacity$iv = 0;

               for (Object element$ivx : $this$forEach$ivx) {
                  ChunkPos it = (ChunkPos)element$ivx;
                  int $i$a$_forEach_WarDiagnostics$Run$finish$3 = 0;
                  this.level.setChunkForced(it.x, it.z, false);
               }

               this.player.getAbilities().invulnerable = this.player.isCreative();
               this.player.onUpdateAbilities();
               Pair[] var58 = new Pair[1];
               String var10006 = error;
               if (error == null) {
                  var10006 = "none";
               }

               var58[0] = TuplesKt.to("error", var10006);
               this.log("run", status, var58);
               this.player.sendSystemMessage((Component)Component.literal("War " + this.label + ": " + status));
               WarDiagnostics.active = null;
            }
         }
      }

      private static final Integer shoot$lambda$21(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer shoot$lambda$22(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer fireAir$lambda$27(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer fireAir$lambda$29(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer fireAir$lambda$30(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Integer fireAir$lambda$31(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final void rearm$lambda$32(boolean $low, int $magazine, boolean $cycle, int $consumers, VehicleEntity $vehicle, GunData d) {
         Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
         Intrinsics.checkNotNullParameter(d, "d");
         if ($low) {
            d.resetStatus();
            d.reload.setPendingProgressPercent(0);
            d.ammo.set(Math.max($magazine, 30));
            d.heat.set(0.0);
            d.overHeat.set(false);
         }

         if ($cycle && $consumers > 1) {
            d.changeAmmoConsumerWithResult((d.selectedAmmoType.get() + 1) % $consumers, $vehicle.getAmmoSupplier(), $vehicle.vehicleReloadTransitionPolicy());
         }
      }

      private static final void observeHits$lambda$35(WarDiagnostics.Run this$0, VehicleEntity vehicle, DamageSource source, float requested, float lost) {
         Intrinsics.checkNotNullParameter(this$0, "this$0");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(source, "source");
         if (vehicle.getTags().contains("bvp_war_fixture")) {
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
                  int $i$a$_let_WarDiagnostics$Run$observeHits$1$cause$1 = 0;
                  ResourceLocation var18 = ForgeRegistries.ENTITY_TYPES.getKey(it.getType());
                  var16 = var18 != null ? var18.getPath() : null;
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
            double[] row;
            if (value$iv == null) {
               int $i$a$_getOrPut_WarDiagnostics$Run$observeHits$1$row$1 = 0;
               double[] answer$iv = new double[3];
               $this$getOrPut$iv.put(key$iv, answer$iv);
               row = answer$iv;
            } else {
               row = (double[])value$iv;
            }
            row[0]++;
            if (!(lost > 0.01F) && requested > 0.0F) {
               row[1]++;
            }

            row[2] += Math.max(0.0F, lost);
         }
      }

      private static final Integer lifecycle$lambda$36(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Integer)$tmp0.invoke(p0, p1);
      }

      private static final Long tick$lambda$43(Function2 $tmp0, Object p0, Object p1) {
         Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
         return (Long)$tmp0.invoke(p0, p1);
      }

      private static final CharSequence log$lambda$45(Pair it) {
         Intrinsics.checkNotNullParameter(it, "it");
         return it.getFirst() + "=" + it.getSecond();
      }
   }

      public static enum Size {
      SMALL(5, 0, 8, 90),
      MEDIUM(5, 3, 12, 60),
      LARGE(10, 3, 24, 40),
      HUGE(15, 3, 36, 20);

      private final int planes;
      private final int helis;
      private final int ground;
      private final int fpsGoal;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private Size(int planes, int helis, int ground, int fpsGoal) {
         this.planes = planes;
         this.helis = helis;
         this.ground = ground;
         this.fpsGoal = fpsGoal;
      }

      public final int getPlanes() {
         return this.planes;
      }

      public final int getHelis() {
         return this.helis;
      }

      public final int getGround() {
         return this.ground;
      }

      public final int getFpsGoal() {
         return this.fpsGoal;
      }

      @NotNull
      public static EnumEntries<WarDiagnostics.Size> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final WarDiagnostics.Size[] $values() {
         return new WarDiagnostics.Size[]{SMALL, MEDIUM, LARGE, HUGE};
      }
   }

      private static final class Unit {
      @NotNull
      private final String id;
      private final int team;
      @NotNull
      private final WarDiagnostics.Kind kind;
      @NotNull
      private final Vec3 home;
      private final int slot;
      @Nullable
      private VehicleEntity vehicle;
      @NotNull
      private final ArrayList<Mob> crew;
      @Nullable
      private Mob gunner;
      private int respawnAt;
      private int wreckedAt;
      private int waypoint;
      private int steerSign;
      private double bestDistance;
      private int progressAt;
      @Nullable
      private VehicleEntity target;
      private boolean aligned;
      private int releaseCursor;
      private int ffaLock;
      private int ffaWait;
      @NotNull
      private final HashMap<String, Double> credit;
      @NotNull
      private final HashMap<String, Double> cadence;

      public Unit(@NotNull String id, int team, @NotNull WarDiagnostics.Kind kind, @NotNull Vec3 home, int slot) {
         super();
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(kind, "kind");
         Intrinsics.checkNotNullParameter(home, "home");
         this.id = id;
         this.team = team;
         this.kind = kind;
         this.home = home;
         this.slot = slot;
         this.crew = new ArrayList<>();
         this.wreckedAt = -1;
         this.steerSign = 1;
         this.bestDistance = Double.MAX_VALUE;
         this.ffaLock = -1;
         this.credit = new HashMap<>();
         this.cadence = new HashMap<>();
      }

      @NotNull
      public final String getId() {
         return this.id;
      }

      public final int getTeam() {
         return this.team;
      }

      @NotNull
      public final WarDiagnostics.Kind getKind() {
         return this.kind;
      }

      @NotNull
      public final Vec3 getHome() {
         return this.home;
      }

      public final int getSlot() {
         return this.slot;
      }

      @Nullable
      public final VehicleEntity getVehicle() {
         return this.vehicle;
      }

      public final void setVehicle(@Nullable VehicleEntity var1) {
         this.vehicle = var1;
      }

      @NotNull
      public final ArrayList<Mob> getCrew() {
         return this.crew;
      }

      @Nullable
      public final Mob getGunner() {
         return this.gunner;
      }

      public final void setGunner(@Nullable Mob var1) {
         this.gunner = var1;
      }

      public final int getRespawnAt() {
         return this.respawnAt;
      }

      public final void setRespawnAt(int var1) {
         this.respawnAt = var1;
      }

      public final int getWreckedAt() {
         return this.wreckedAt;
      }

      public final void setWreckedAt(int var1) {
         this.wreckedAt = var1;
      }

      public final int getWaypoint() {
         return this.waypoint;
      }

      public final void setWaypoint(int var1) {
         this.waypoint = var1;
      }

      public final int getSteerSign() {
         return this.steerSign;
      }

      public final void setSteerSign(int var1) {
         this.steerSign = var1;
      }

      public final double getBestDistance() {
         return this.bestDistance;
      }

      public final void setBestDistance(double var1) {
         this.bestDistance = var1;
      }

      public final int getProgressAt() {
         return this.progressAt;
      }

      public final void setProgressAt(int var1) {
         this.progressAt = var1;
      }

      @Nullable
      public final VehicleEntity getTarget() {
         return this.target;
      }

      public final void setTarget(@Nullable VehicleEntity var1) {
         this.target = var1;
      }

      public final boolean getAligned() {
         return this.aligned;
      }

      public final void setAligned(boolean var1) {
         this.aligned = var1;
      }

      public final int getReleaseCursor() {
         return this.releaseCursor;
      }

      public final void setReleaseCursor(int var1) {
         this.releaseCursor = var1;
      }

      public final int getFfaLock() {
         return this.ffaLock;
      }

      public final void setFfaLock(int var1) {
         this.ffaLock = var1;
      }

      public final int getFfaWait() {
         return this.ffaWait;
      }

      public final void setFfaWait(int var1) {
         this.ffaWait = var1;
      }

      @NotNull
      public final HashMap<String, Double> getCredit() {
         return this.credit;
      }

      @NotNull
      public final HashMap<String, Double> getCadence() {
         return this.cadence;
      }
   }

         public static final class WarFlight extends VehicleFlightStrategy {
      @NotNull
      private final Vec3 center;
      private final double radius;
      private final double speed;
      private final int direction;
      private final boolean heli;
      @Nullable
      private Vec3 face;
      private double angle;

      public WarFlight(@NotNull Vec3 center, double radius, double speed, int direction, boolean heli, @Nullable Vec3 face, double start) {
         super();
         Intrinsics.checkNotNullParameter(center, "center");
         this.center = center;
         this.radius = radius;
         this.speed = speed;
         this.direction = direction;
         this.heli = heli;
         this.face = face;
         this.angle = start;
      }

      @NotNull
      public final Vec3 getCenter() {
         return this.center;
      }

      public final double getRadius() {
         return this.radius;
      }

      public final double getSpeed() {
         return this.speed;
      }

      public final int getDirection() {
         return this.direction;
      }

      public final boolean getHeli() {
         return this.heli;
      }

      @Nullable
      public final Vec3 getFace() {
         return this.face;
      }

      public final void setFace(@Nullable Vec3 var1) {
         this.face = var1;
      }

      public final double getAngle() {
         return this.angle;
      }

      public final void setAngle(double var1) {
         this.angle = var1;
      }

      @NotNull
      @Override
      public VehicleFlightTickResult tickServer(@NotNull VehicleEntity vehicle, @NotNull VehicleFlightInputContext input) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         Intrinsics.checkNotNullParameter(input, "input");
         this.angle = this.angle + this.direction * this.speed / this.radius;
         Vec3 next = new Vec3(this.center.x + this.radius * Math.cos(this.angle), this.center.y, this.center.z + this.radius * Math.sin(this.angle));
         Vec3 motion = next.subtract(vehicle.position());
         double limit = this.speed * 3.0;
         if (motion.lengthSqr() > limit * limit) {
            motion = motion.normalize().scale(limit);
         }

         Vec3 var15;
         Vec3 tangent = new Vec3(-Math.sin(this.angle) * this.direction, 0.0, Math.cos(this.angle) * this.direction);
         label34:
         if (this.heli) {
            if (this.face != null) {
               var15 = this.face.subtract(vehicle.position());
               if (var15 != null) {
                  Vec3 var12 = var15;
                  int $i$a$_takeIf_WarDiagnostics$WarFlight$tickServer$look$1 = 0;
                  var15 = var12.horizontalDistanceSqr() > 1.0 ? var12 : null;
                  if (var15 != null) {
                     break label34;
                  }
               }
            }

            var15 = tangent;
         } else {
            var15 = tangent;
         }

         Vec3 look = var15;
         float yaw = (float)Math.toDegrees(Math.atan2(-look.x, look.z));
         float bank = this.heli
            ? 0.0F
            : RangesKt.coerceIn((float)(-this.direction * Math.toDegrees(Math.atan2(this.speed * this.speed, this.radius * 0.08))), -55.0F, 55.0F);
         Intrinsics.checkNotNull(motion);
         return new VehicleFlightTickResult(motion, 1.0, 0.6, 0.8, 0.8, yaw, 0.0F, bank, true, 1.0);
      }
   }
}
