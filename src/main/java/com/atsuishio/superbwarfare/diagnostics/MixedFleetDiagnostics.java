package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentRegistry;
import com.atsuishio.superbwarfare.api.aircraft.AircraftPylonRacks;
import com.atsuishio.superbwarfare.api.aircraft.AircraftTargetingPods;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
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
public final class MixedFleetDiagnostics {
   @NotNull
   public static final MixedFleetDiagnostics INSTANCE = new MixedFleetDiagnostics();
   @Nullable
   private static MixedFleetDiagnostics.Run active;
   @NotNull
   private static final List<String> ids;
   @NotNull
   private static final List<String> phases;

   private MixedFleetDiagnostics() {
   }

   private final boolean privateOperator(ServerPlayer p) {
      SocketAddress var4 = p.connection.connection.getRemoteAddress();
      InetSocketAddress var10000 = var4 instanceof InetSocketAddress ? (InetSocketAddress)var4 : null;
      if ((var4 instanceof InetSocketAddress ? (InetSocketAddress)var4 : null) == null) {
         return false;
      } else {
         InetSocketAddress remote = var10000;
         if (DebugFeaturePolicy.isDiagnosticPropertyEnabled("bvp.diagnostics.scenarios")
            && p.server.isDedicatedServer()
            && !p.server.usesAuthentication()
            && Intrinsics.areEqual(p.server.getLocalIp(), "127.0.0.1")
            && p.server.getPort() == 25579
            && p.server.getPlayerCount() == 1
            && Intrinsics.areEqual(p.level().dimension(), Level.OVERWORLD)
            && p.isAlive()
            && !p.isSpectator()
            && p.getAbilities().instabuild
            && remote.getAddress().isLoopbackAddress()
            && Intrinsics.areEqual(p.getGameProfile().getName(), "BvpDiagnostics")) {
            UUID var5 = p.getUUID();
            String var3 = "OfflinePlayer:BvpDiagnostics";
            Charset var10001 = StandardCharsets.UTF_8;
            Intrinsics.checkNotNullExpressionValue(StandardCharsets.UTF_8, "UTF_8");
            byte[] var7 = var3.getBytes(var10001);
            Intrinsics.checkNotNullExpressionValue(var7, "getBytes(...)");
            if (Intrinsics.areEqual(var5, UUID.nameUUIDFromBytes(var7))) {
               return true;
            }
         }

         return false;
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
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_mixed_fleet_test").requires(MixedFleetDiagnostics::commands$lambda$0))
                  .executes(MixedFleetDiagnostics::commands$lambda$1)
            );
         event.getDispatcher()
            .register(
               (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("bvp_mixed_fleet_stop").requires(MixedFleetDiagnostics::commands$lambda$2))
                  .executes(MixedFleetDiagnostics::commands$lambda$3)
            );
      }
   }

   @SubscribeEvent
   public static void __sub_tick_2(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (active != null) {
         MixedFleetDiagnostics.Run run = active;
         if (Intrinsics.areEqual(event.getServer(), run.getPlayer().server)) {
            try {
               if (event.phase == Phase.START) {
                  run.hold();
               } else {
                  run.tick();
               }
            } catch (Exception var4) {
               run.finish("ERROR", var4.toString());
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopping_3(@NotNull ServerStoppingEvent event) {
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

   private static final boolean commands$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int commands$lambda$1(CommandContext context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)context.getSource()).getPlayerOrException();
      if (active == null) {
         MixedFleetDiagnostics var10000 = INSTANCE;
         Intrinsics.checkNotNull(player);
         if (var10000.privateOperator(player) && player.getVehicle() == null && !EliteDiagnostics.isServerEnabled()) {
            MixedFleetDiagnostics.Run run = new MixedFleetDiagnostics.Run(player);
            active = run;

            try {
               run.prepare();
            } catch (Exception var4) {
               run.finish("ERROR", var4.toString());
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

   static {
      String[] var0 = new String[]{
         "f_14a",
         "f_14d",
         "b_1b",
         "su_35",
         "a_10",
         "su_39",
         "heli_ah_1g",
         "heli_mi_24p",
         "bmd_1",
         "btr_zd",
         "bmp2",
         "marder_1a2",
         "cv9040_no_net",
         "lav25",
         "zsl_92",
         "gaz_3937_vodnik_aa"
      };
      ids = CollectionsKt.listOf(var0);
      var0 = new String[]{"empty", "clean", "loaded", "removed", "cleanup"};
      phases = CollectionsKt.listOf(var0);
   }

         private static final class Run {
      @NotNull
      private final ServerPlayer player;
      private final ServerLevel level;
      private final Vec3 saved;
      private final float yaw;
      private final float pitch;
      private final boolean flying;
      @NotNull
      private final Vec3 origin;
      private final Vec3 observer;
      @NotNull
      private final LinkedHashMap<VehicleEntity, Vec3> fleet;
      private int age;
      @NotNull
      private String phase;
      private boolean capture;
      private boolean grantedAmmoBox;

      public Run(@NotNull ServerPlayer player) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         this.player = player;
         this.level = this.player.serverLevel();
         this.saved = this.player.position();
         this.yaw = this.player.getYRot();
         this.pitch = this.player.getXRot();
         this.flying = this.player.getAbilities().flying;
         this.origin = new Vec3(Math.floor(this.saved.x), this.saved.y + 4, Math.floor(this.saved.z));
         this.observer = this.origin.add(72.0, 40.0, -145.0);
         this.fleet = new LinkedHashMap<>();
         this.phase = "setup";
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      public final void record(@NotNull String event, @NotNull Pair<String, ? extends Object>... values) {
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(values, "values");
         Pair[] $this$flatMap$iv = new Pair[]{TuplesKt.to("age", this.age), TuplesKt.to("phase", this.phase)};
         Iterable $this$flatMap$ivx = CollectionsKt.plus(CollectionsKt.listOf($this$flatMap$iv), values);
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$iv : $this$flatMap$ivx) {
            Pair it = (Pair)element$iv$iv;
            int $i$a$_flatMap_MixedFleetDiagnostics$Run$record$fields$1 = 0;
            Object[] var13 = new Object[]{it.getFirst(), it.getSecond()};
            Iterable list$iv$iv = CollectionsKt.listOf(var13);
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         List fields = (List)destination$iv$iv;
         Entity var10000 = (Entity)this.player;
         Collection $this$toTypedArray$iv = fields;
         int $i$f$toTypedArray = 0;
         Object[] var15 = ((java.util.Collection<Object>)$this$toTypedArray$iv).toArray(new Object[0]);
         EliteDiagnostics.record(var10000, "mixed_fleet", event, Arrays.copyOf(var15, var15.length));
      }

      public final void prepare() {
         EliteDiagnostics var10000 = EliteDiagnostics.INSTANCE;
         MinecraftServer var10001 = this.player.server;
         Intrinsics.checkNotNullExpressionValue(this.player.server, "server");
         if (!StringsKt.startsWith(var10000.start(var10001), "Elite diagnostics enabled", false)) {
            String var4 = "Check failed.";
            throw new IllegalStateException(var4.toString());
         } else {
            this.capture = true;
            this.player.getAbilities().flying = true;
            this.player.onUpdateAbilities();
            if (!this.player.isCreative() && !InventoryTool.hasCreativeAmmoBox((Entity)this.player)) {
               if (!this.player.getInventory().add(new ItemStack((ItemLike)ModItems.CREATIVE_AMMO_BOX.get()))) {
                  int $i$a$_check_MixedFleetDiagnostics$Run$prepare$1 = 0;
                  String var3 = "No room for a creative ammo box";
                  throw new IllegalStateException(var3.toString());
               }

               this.grantedAmmoBox = true;
            }

            this.observe();
            Pair[] var1 = new Pair[]{
               TuplesKt.to("vehicles", 16),
               TuplesKt.to("ids", MixedFleetDiagnostics.ids),
               TuplesKt.to("phases", MixedFleetDiagnostics.phases),
               TuplesKt.to("warmup_ticks_per_phase", 200),
               TuplesKt.to("measure_ticks_per_phase", 600),
               TuplesKt.to("required_client_view_chunks", 24),
               TuplesKt.to("anchored_render_fixture", true),
               TuplesKt.to("observer", this.observer.toString())
            };
            this.record("START", var1);
         }
      }

      private final void observe() {
         this.player.stopRiding();
         this.player.teleportTo(this.level, this.observer.x, this.observer.y, this.observer.z, 0.0F, 10.5F);
         this.player.setDeltaMovement(Vec3.ZERO);
      }

      public final void hold() {
         if (!MixedFleetDiagnostics.INSTANCE.privateOperator(this.player) || this.player.getVehicle() != null) {
            int $i$a$_check_MixedFleetDiagnostics$Run$hold$1 = 0;
            String var7 = "Private observer context changed";
            throw new IllegalStateException(var7.toString());
         } else {
            for (Entry var2 : (java.util.Set<Entry>)(java.util.Set)this.fleet.entrySet()) {
               VehicleEntity vehicle = (VehicleEntity)var2.getKey();
               Vec3 position = (Vec3)var2.getValue();
               if (vehicle.isRemoved() || vehicle.isWreck()) {
                  int $i$a$_check_MixedFleetDiagnostics$Run$hold$2 = 0;
                  String var8 = "Fixture vehicle lost";
                  throw new IllegalStateException(var8.toString());
               }

               vehicle.setPos(position);
               vehicle.setDeltaMovement(Vec3.ZERO);
               vehicle.setOnGround(true);
            }
         }
      }

      private final void spawn() {
         for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 4; column++) {
               String id = MixedFleetDiagnostics.ids.get(row * 4 + column);
               EntityType type = (EntityType)ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("berts_vehicle_pack", id));
               Entity var7 = type != null ? type.create((Level)this.level) : null;
               VehicleEntity var10000 = var7 instanceof VehicleEntity ? (VehicleEntity)var7 : null;
               if ((var7 instanceof VehicleEntity ? (VehicleEntity)var7 : null) == null) {
                  throw new IllegalStateException(("Missing fixture " + id).toString());
               }

               VehicleEntity vehicle = var10000;
               Vec3 point = this.origin.add(column * 48.0, 0.0, row * 48.0);
               this.level.getChunk((int)Math.floor(point.x) >> 4, (int)Math.floor(point.z) >> 4);
               vehicle.load(new CompoundTag());
               vehicle.moveTo(point.x, point.y, point.z, 180.0F, 0.0F);
               vehicle.setNoGravity(true);
               vehicle.setOnGround(true);
               if (!this.level.addFreshEntity(vehicle)) {
                  int $i$a$_check_MixedFleetDiagnostics$Run$spawn$1 = 0;
                  String var10 = "Fixture insertion failed " + id;
                  throw new IllegalStateException(var10.toString());
               }

               this.fleet.put(vehicle, point);
               Pair[] var9 = new Pair[]{
                  TuplesKt.to("vehicle", vehicle.getUUID().toString()), TuplesKt.to("type", id), TuplesKt.to("position", point.toString())
               };
               this.record("SPAWN", var9);
            }
         }
      }

      private final void fit(boolean loaded) {
         for (Object _vehObj : this.fleet.keySet()) {
            VehicleEntity vehicle = (VehicleEntity)_vehObj;
            Intrinsics.checkNotNullExpressionValue(vehicle, "next(...)");
            JsonObject _defObj = AircraftArmamentManager.definition(vehicle);
            if (_defObj != null) {
               JsonObject definition = _defObj;
               if (!AircraftArmamentRegistry.INSTANCE.mounts(definition).isEmpty()) {
                  JsonObject choices = new JsonObject();
                  LinkedHashMap selected = new LinkedHashMap();
                  if (loaded) {
                     for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(definition)) {
                        String key = mount.get("Id").getAsString();
                        var _allowedArr = mount.getAsJsonArray("AllowedStores");
                        Intrinsics.checkNotNullExpressionValue(_allowedArr, "getAsJsonArray(...)");
                        Iterable $this$mapNotNull$iv = (Iterable)_allowedArr;
                        int $i$f$mapNotNull = 0;
                        var destination$iv$iv = new ArrayList();
                        int $i$f$mapNotNullTo = 0;
                        int $i$f$forEach = 0;

                        for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
                           int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                           JsonElement value = (JsonElement)element$iv$iv$iv;
                           int $i$a$_mapNotNull_MixedFleetDiagnostics$Run$fit$candidates$1 = 0;
                           String id = value.getAsString();
                           JsonObject _storeObj = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation(id));
                           Pair _storePair;
                           if (_storeObj != null) {
                              JsonObject it = _storeObj;
                              int $i$a$_let_MixedFleetDiagnostics$Run$fit$candidates$1$1 = 0;
                              _storePair = TuplesKt.to(id, it);
                           } else {
                              _storePair = null;
                           }

                           if (_storePair != null) {
                              Object it$iv$iv = _storePair;
                              int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                              destination$iv$iv.add(it$iv$iv);
                           }
                        }

                        $this$mapNotNull$iv = (List)destination$iv$iv;
                        $i$f$mapNotNull = 0;
                        destination$iv$iv = new ArrayList();
                        $i$f$mapNotNullTo = 0;

                        for (Object element$iv$iv : $this$mapNotNull$iv) {
                           Pair var66 = (Pair)element$iv$iv;
                           int $i$a$_filterNot_MixedFleetDiagnostics$Run$fit$candidates$2 = 0;
                           JsonObject store = (JsonObject)var66.component2();
                           if (!AircraftTargetingPods.INSTANCE.isPod(store)) {
                              destination$iv$iv.add(element$iv$iv);
                           }
                        }

                        $this$mapNotNull$iv = (List)destination$iv$iv;
                        $i$f$mapNotNull = 0;
                        List candidates = CollectionsKt.sortedWith(
                           (Iterable<Pair<String, JsonObject>>)$this$mapNotNull$iv,
                           java.util.Comparator.comparingDouble((Pair<String, JsonObject> _p) -> {
                              JsonObject _s = (JsonObject)_p.getSecond();
                              JsonElement _m = _s.get("MassKg");
                              JsonElement _c = _s.get("Capacity");
                              return (_m != null ? _m.getAsDouble() : 0.0) * (_c != null ? _c.getAsInt() : 1);
                           })
                        );
                        Iterable $this$firstOrNull$iv = candidates;
                        int $i$f$firstOrNull = 0;
                        Iterator var62 = $this$firstOrNull$iv.iterator();
                        Pair var86 = null;

                        while (true) {
                           if (!var62.hasNext()) {
                              var86 = null;
                              break;
                           }

                           Object element$iv = var62.next();
                           Pair var65 = (Pair)element$iv;
                           int $i$a$_firstOrNull_MixedFleetDiagnostics$Run$fit$chosen$1 = 0;
                           String idx = (String)var65.component1();
                           JsonObject store = (JsonObject)var65.component2();
                           var _massEl = store.get("MassKg");
                           double var82 = _massEl != null ? _massEl.getAsDouble() : 0.0;
                           JsonElement var10001 = store.get("Capacity");
                           double mass = var82 * (var10001 != null ? var10001.getAsInt() : 1);
                           Set var83 = choices.keySet();
                           Intrinsics.checkNotNullExpressionValue(var83, "keySet(...)");
                           Iterable $this$associateWith$iv = var83;
                           int $i$f$associateWith = 0;
                           LinkedHashMap result$iv = new LinkedHashMap(
                              RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$iv, 10)), 16)
                           );
                           int $i$f$associateWithTo = 0;

                           for (Object element$iv$ivx : $this$associateWith$iv) {
                              Map var84 = result$iv;
                              String it = (String)element$iv$ivx;
                              Map var32 = var84;
                              int $i$a$_associateWith_MixedFleetDiagnostics$Run$fit$chosen$1$nextChoices$1 = 0;
                              String var34 = choices.get(it).getAsString();
                              var32.put(element$iv$ivx, var34);
                           }

                           Map nextChoices = MapsKt.plus(result$iv, TuplesKt.to(key, idx));
                           if (mass > 0.0
                              && AircraftPylonRacks.INSTANCE.maxCopies(definition, mount, store) >= 1
                              && AircraftArmamentRegistry.INSTANCE.loadoutRules(definition).evaluate(nextChoices, MapsKt.emptyMap()).isEmpty()) {
                              var86 = (Pair)element$iv;
                              break;
                           }
                        }

                        if (var86 != null) {
                           Pair chosen = var86;
                           choices.addProperty(key, (String)chosen.getFirst());
                           selected.put(key, chosen.getSecond());
                        }
                     }
                  }

                  if (loaded && choices.size() <= 0) {
                     int $i$a$_check_MixedFleetDiagnostics$Run$fit$1 = 0;
                     String var41 = "No eligible stores on " + vehicle.getType();
                     throw new IllegalStateException(var41.toString());
                  }

                  if (!this.player.startRiding(vehicle, true)) {
                     int $i$a$_check_MixedFleetDiagnostics$Run$fit$2 = 0;
                     String var39 = "Cannot operate fixture aircraft";
                     throw new IllegalStateException(var39.toString());
                  }

                  vehicle.setDeltaMovement(Vec3.ZERO);
                  vehicle.setOnGround(true);
                  JsonObject result = new JsonObject();
                  int $i$a$_also_MixedFleetDiagnostics$Run$fit$body$1 = 0;
                  result.addProperty("Revision", AircraftArmamentManager.snapshot(vehicle).get("Revision").getAsLong());
                  result.add("Selections", (JsonElement)choices);
                  AircraftArmamentManager.diagnosticRequest$superbwarfare$default(
                     AircraftArmamentManager.INSTANCE, this.player, vehicle, "APPLY", result, false, false, 48, null
                  );
                  if (!Intrinsics.areEqual(AircraftArmamentManager.snapshot(vehicle).getAsJsonObject("Selections"), choices)) {
                     AircraftArmamentManager.diagnosticRequest$superbwarfare$default(
                        AircraftArmamentManager.INSTANCE, this.player, vehicle, "APPLY", result, false, false, 48, null
                     );
                  }

                  result = AircraftArmamentManager.snapshot(vehicle);
                  if (!Intrinsics.areEqual(result.getAsJsonObject("Selections"), choices)) {
                     $i$a$_also_MixedFleetDiagnostics$Run$fit$body$1 = 0;
                     String var46 = "Actual loadout admission failed";
                     throw new IllegalStateException(var46.toString());
                  }

                  JsonObject var43 = new JsonObject();
                  JsonObject compact = var43;
                  int $i$a$_also_MixedFleetDiagnostics$Run$fit$receipt$1 = 0;
                  String[] var56 = new String[]{"Revision", "Selections", "Counts"};

                  for (String key : CollectionsKt.listOf(var56)) {
                     compact.add(key, result.get(key));
                  }

                  if (var43.toString().length() > 4096) {
                     int $i$a$_check_MixedFleetDiagnostics$Run$fit$4 = 0;
                     String var52 = "Loadout receipt exceeds diagnostic scalar limit";
                     throw new IllegalStateException(var52.toString());
                  }

                  Pair[] var44 = new Pair[]{
                     TuplesKt.to("vehicle", vehicle.getUUID().toString()),
                     TuplesKt.to("loaded", loaded),
                     TuplesKt.to("selections", choices.toString()),
                     TuplesKt.to("snapshot", var43.toString())
                  };
                  this.record("LOADOUT", var44);
                  this.player.stopRiding();
               }
            }
         }

         this.observe();
      }

      public final void tick() {
         int frame = this.age % 800;
         if (frame == 0) {
            this.phase = MixedFleetDiagnostics.phases.get(this.age / 800);
            String var2 = this.phase;
            switch (var2.hashCode()) {
               case -1097519099:
                  if (var2.equals("loaded")) {
                     this.fit(true);
                  }
                  break;
               case 94746185:
                  if (var2.equals("clean")) {
                     this.spawn();
                  }
                  break;
               case 856774308:
                  if (!var2.equals("cleanup")) {
                     break;
                  }

                  Set var10000 = this.fleet.keySet();
                  Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
                  Iterable $this$forEach$iv = var10000;
                  int $i$f$forEach = 0;

                  for (Object element$iv : $this$forEach$iv) {
                     VehicleEntity it = (VehicleEntity)element$iv;
                     int $i$a$_forEach_MixedFleetDiagnostics$Run$tick$1 = 0;
                     it.discard();
                  }

                  this.fleet.clear();
                  break;
               case 1091836000:
                  if (var2.equals("removed")) {
                     this.fit(false);
                  }
            }

            Pair[] var9 = new Pair[]{TuplesKt.to("live_vehicles", this.fleet.size())};
            this.record("PHASE_START", var9);
         }

         if (frame == 200) {
            Pair[] var10 = new Pair[]{TuplesKt.to("live_vehicles", this.fleet.size())};
            this.record("WINDOW_START", var10);
         }

         if (frame == 799) {
            Pair[] var11 = new Pair[]{TuplesKt.to("live_vehicles", this.fleet.size())};
            this.record("WINDOW_END", var11);
         }

         int var12 = this.age++;
         if (this.age == 4000) {
            this.finish("PASS", "All real loadout transitions admitted; rendering/performance awaits client evidence");
         }
      }

      public final void finish(@NotNull String status, @NotNull String reason) {
         Intrinsics.checkNotNullParameter(status, "status");
         Intrinsics.checkNotNullParameter(reason, "reason");

         try {
            this.player.stopRiding();
            Set var21 = this.fleet.keySet();
            Intrinsics.checkNotNullExpressionValue(var21, "<get-keys>(...)");
            Iterable $this$forEach$iv = var21;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               VehicleEntity it = (VehicleEntity)element$iv;
               int $i$a$_forEach_MixedFleetDiagnostics$Run$finish$1 = 0;
               it.discard();
            }

            this.fleet.clear();
            Pair[] var12 = new Pair[]{TuplesKt.to("status", status), TuplesKt.to("reason", reason), TuplesKt.to("owned_live_vehicles", 0)};
            this.record("COMPLETE", var12);
            this.player.teleportTo(this.level, this.saved.x, this.saved.y, this.saved.z, this.yaw, this.pitch);
            this.player.getAbilities().flying = this.flying;
            this.player.onUpdateAbilities();
            if (this.grantedAmmoBox) {
               this.grantedAmmoBox = false;
               Iterable $this$firstOrNull$iv = (Iterable)RangesKt.until(0, this.player.getInventory().getContainerSize());
               int $i$f$firstOrNull = 0;
               Iterator var17 = $this$firstOrNull$iv.iterator();

               Integer var13 = null;
               while (true) {
                  if (!var17.hasNext()) {
                     var13 = null;
                     break;
                  }

                  Object element$iv = var17.next();
                  int it = ((Number)element$iv).intValue();
                  int $i$a$_firstOrNull_MixedFleetDiagnostics$Run$finish$2 = 0;
                  if (this.player.getInventory().getItem(it).is((Item)ModItems.CREATIVE_AMMO_BOX.get())) {
                     var13 = (Integer)element$iv;
                     break;
                  }
               }

               if (var13 != null) {
                  $i$f$firstOrNull = var13.intValue();
                  int $i$a$_let_MixedFleetDiagnostics$Run$finish$3 = 0;
                  this.player.getInventory().removeItem($i$f$firstOrNull, 1);
               }
            }
         } finally {
            if (this.capture) {
               EliteDiagnostics var10000 = EliteDiagnostics.INSTANCE;
               MinecraftServer var10001 = this.player.server;
               Intrinsics.checkNotNullExpressionValue(this.player.server, "server");
               var10000.stop(var10001);
            }

            MixedFleetDiagnostics.active = null;
         }
      }
   }
}
