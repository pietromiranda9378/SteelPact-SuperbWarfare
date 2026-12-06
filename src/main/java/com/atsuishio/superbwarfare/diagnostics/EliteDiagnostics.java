package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.performance.ClientRenderPerformanceDiagnostics;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.EliteDiagnosticsStateMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.io.Serializable;
import java.net.URL;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntProgression;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class EliteDiagnostics {
   @NotNull
   public static final EliteDiagnostics INSTANCE = new EliteDiagnostics();
   @Nullable
   private static volatile EliteDiagnosticSink serverSink;
   @Nullable
   private static volatile EliteDiagnosticSink clientSink;
   @Nullable
   private static volatile Set<UUID> serverEntityScope;
   private static int startedServerTick;
   @NotNull
   private static String lastOutcome = "Elite diagnostics disabled";
   private static final int MAX_CAPTURE_TICKS = 6000;
   private static final boolean clientCountersOnly = Boolean.getBoolean("bvp.diagnostics.countersOnly");

   private EliteDiagnostics() {
   }

   private final boolean clientCategoryEnabled(String category) {
      return !clientCountersOnly || Intrinsics.areEqual(category, "performance");
   }

   @JvmStatic
   public static final boolean isServerEnabled() {
      return DebugFeaturePolicy.allowsDebugTools() && (serverSink != null ? serverSink.getAccepting() : false);
   }

   @JvmStatic
   public static final boolean isClientEnabled() {
      return DebugFeaturePolicy.allowsDebugTools() && (clientSink != null ? clientSink.getAccepting() : false);
   }

   @JvmStatic
   @Nullable
   public static final UUID clientSessionId() {
      if (clientSink != null) {
         EliteDiagnosticSink var0 = clientSink;
         int $i$a$_takeIf_EliteDiagnostics$clientSessionId$1 = 0;
         EliteDiagnosticSink var10000 = var0.getAccepting() ? var0 : null;
         if (var10000 != null) {
            return var10000.getSession();
         }
      }

      return null;
   }

   @JvmStatic
   public static final boolean isEnabled(@NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      return level.isClientSide ? isClientEnabled() : isServerEnabled();
   }

   @NotNull
   public final String start(@NotNull MinecraftServer server) {
      Intrinsics.checkNotNullParameter(server, "server");
      return this.startWithScope(server, null);
   }

   @NotNull
   public final String startForEntities(@NotNull MinecraftServer server, @NotNull Set<UUID> entityIds) {
      Intrinsics.checkNotNullParameter(server, "server");
      Intrinsics.checkNotNullParameter(entityIds, "entityIds");
      if (entityIds.isEmpty() || entityIds.size() > 256) {
         int $i$a$_require_EliteDiagnostics$startForEntities$1 = 0;
         String var4 = "Expected 1 to 256 diagnostic entities";
         throw new IllegalArgumentException(var4.toString());
      } else {
         return this.startWithScope(server, CollectionsKt.toSet(entityIds));
      }
   }

   @JvmStatic
   public static final void includeServerEntity(@NotNull UUID entityId) {
      Intrinsics.checkNotNullParameter(entityId, "entityId");
      if (serverEntityScope != null) {
         Set scope = serverEntityScope;
         if (!scope.contains(entityId)) {
            if (scope.size() >= 256) {
               int $i$a$_require_EliteDiagnostics$includeServerEntity$1 = 0;
               String var3 = "Diagnostic entity selection is full";
               throw new IllegalArgumentException(var3.toString());
            } else {
               serverEntityScope = SetsKt.plus(scope, entityId);
               if (serverSink != null) {
                  serverSink.offer(-1L, "session", "entity_scope_added", MapsKt.mapOf(TuplesKt.to("entity_uuid", entityId.toString())));
               }
            }
         }
      }
   }

   private final String startWithScope(MinecraftServer server, Set<UUID> entityIds) {
      if (!DebugFeaturePolicy.allowsDebugTools()) {
         return "Elite diagnostics are disabled in this playtest artifact";
      } else {
         this.stop(server);
         NetworkTelemetry.INSTANCE.resetElite();
         UUID session = UUID.randomUUID();
         serverEntityScope = entityIds;
         Intrinsics.checkNotNull(session);
         serverSink = this.open(session, "server", entityIds);
         startedServerTick = server.getTickCount();
         List var10000 = server.getPlayerList().getPlayers();
         Intrinsics.checkNotNullExpressionValue(var10000, "getPlayers(...)");
         Iterable $this$forEach$iv = var10000;
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            ServerPlayer it = (ServerPlayer)element$iv;
            int $i$a$_forEach_EliteDiagnostics$startWithScope$1 = 0;
            Intrinsics.checkNotNull(it);
            MinecraftUtil.sendPacketTo((Player)it, new EliteDiagnosticsStateMessage(session, true));
         }

         EliteDiagnosticSink var10 = serverSink;
         Intrinsics.checkNotNull(serverSink);
         return "Elite diagnostics enabled (all categories, maximum 5 minutes). Output: " + var10.getPath();
      }
   }

   @NotNull
   public final String stop(@NotNull MinecraftServer server) {
      String var18 = null;
      Intrinsics.checkNotNullParameter(server, "server");
      NetworkTelemetry.INSTANCE.flushElite(true);
      EliteDiagnosticSink previous = serverSink;
      serverSink = null;
      serverEntityScope = null;
      if (previous != null) {
         previous.close();
      }

      List var10000 = server.getPlayerList().getPlayers();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPlayers(...)");
      Iterable $this$forEach$iv = var10000;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         Player var16 = null;
         EliteDiagnosticsStateMessage var10001;
         UUID var10003;
         label37: {
            ServerPlayer it = (ServerPlayer)element$iv;
            int $i$a$_forEach_EliteDiagnostics$stop$1 = 0;
            Intrinsics.checkNotNull(it);
            var16 = (Player)it;
            // allocated below
            if (previous != null) {
               var10003 = previous.getSession();
               if (var10003 != null) {
                  break label37;
               }
            }

            var10003 = new UUID(0L, 0L);
         }

         var10001 = new EliteDiagnosticsStateMessage(var10003, false);
         MinecraftUtil.sendPacketTo(var16, var10001);
      }

      label30: {
         if (previous != null) {
            Path var17 = null;
            long var19;
            String var20;
            label27: {
               int $i$a$_let_EliteDiagnostics$stop$2 = 0;
               var17 = previous.getPath();
               var19 = previous.getDropped().get();
               var20 = previous.getFailure();
               if (var20 != null) {
                  String var14 = var20;
                  long var15 = var19;
                  Path var10 = var17;
                  int $i$a$_let_EliteDiagnostics$stop$2$1 = 0;
                  String var12 = "; error=" + var14;
                  var17 = var10;
                  var19 = var15;
                  var20 = var12;
                  if (var12 != null) {
                     break label27;
                  }
               }

               var20 = "";
            }

            var18 = "; output: " + var17 + "; dropped=" + var19 + var20;
            if ("; output: " + var17 + "; dropped=" + var19 + var20 != null) {
               break label30;
            }
         }

         var18 = "";
      }

      lastOutcome = "Elite diagnostics disabled" + var18;
      return lastOutcome;
   }

   @NotNull
   public final String status() {
      if (serverSink != null) {
         String var11;
         String var10000;
         long var10001;
         Path var10002;
         label20: {
            EliteDiagnosticSink it = serverSink;
            int $i$a$_let_EliteDiagnostics$status$1 = 0;
            var10000 = it.getAccepting() ? "enabled" : "stopped";
            var10001 = it.getDropped().get();
            var10002 = it.getPath();
            var11 = it.getFailure();
            if (var11 != null) {
               String failure = var11;
               Path var4 = var10002;
               long var5 = var10001;
               String var7 = var10000;
               int $i$a$_let_EliteDiagnostics$status$1$1 = 0;
               String var9 = "; error=" + failure;
               var10000 = var7;
               var10001 = var5;
               var10002 = var4;
               var11 = var9;
               if (var9 != null) {
                  break label20;
               }
            }

            var11 = "";
         }

         var10000 = "Elite diagnostics " + var10000 + "; dropped=" + var10001 + "; output=" + var10002 + var11;
         if ("Elite diagnostics " + var10000 + "; dropped=" + var10001 + "; output=" + var10002 + var11 != null) {
            return var10000;
         }
      }

      return lastOutcome;
   }

   @JvmStatic
   public static final void setClientSession(@NotNull UUID session, boolean enabled) {
      Intrinsics.checkNotNullParameter(session, "session");
      if (!DebugFeaturePolicy.allowsDebugTools()) {
         ClientRenderPerformanceDiagnostics.setEnabled(false);
      } else if (!enabled || !Intrinsics.areEqual(clientSink != null ? clientSink.getSession() : null, session) || !isClientEnabled()) {
         if (!isServerEnabled() && !isClientEnabled() && enabled) {
            NetworkTelemetry.INSTANCE.resetElite();
         }

         if (!enabled) {
            NetworkTelemetry.INSTANCE.flushElite(true);
         }

         if (clientSink != null) {
            clientSink.close();
         }

         clientSink = enabled ? open$default(INSTANCE, session, "client", null, 4, null) : null;
         if (!ClientRenderPerformanceDiagnostics.isProbeActive()) {
            ClientRenderPerformanceDiagnostics.setEnabled(enabled);
         }
      }
   }

   private final EliteDiagnosticSink open(UUID session, String side, Set<UUID> entityIds) {
      Object artifacts = null;
      Pair[] var40 = null;
      Path var63 = null;
      List var10000 = ModList.get().getMods();
      Intrinsics.checkNotNullExpressionValue(var10000, "getMods(...)");
      Iterable $this$filter$iv = var10000;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         IModInfo it = (IModInfo)element$iv$iv;
         int $i$a$_filter_EliteDiagnostics$open$versions$1 = 0;
         String[] item$iv$iv = new String[]{"superbwarfare", "berts_vehicle_pack", "ballistics", "tacz", "clowder_modern"};
         if (SetsKt.setOf(item$iv$iv).contains(it.getModId())) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$filter$iv = (List)destination$iv$iv;
      $i$f$filter = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10)), 16);
      Map destination$iv$ivx = new LinkedHashMap(capacity$iv);
      int $i$f$associateTo = 0;

      for (Object element$iv$ivx : $this$filter$iv) {
         IModInfo it = (IModInfo)element$iv$ivx;
         int $i$a$_associate_EliteDiagnostics$open$versions$2 = 0;
         Pair var57 = TuplesKt.to(it.getModId(), it.getVersion().toString());
         destination$iv$ivx.put(var57.getFirst(), var57.getSecond());
      }

      Iterable $this$associateWith$iv = destination$iv$ivx.keySet();
      capacity$iv = 0;
      LinkedHashMap result$iv = new LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$iv, 10)), 16)
      );
      $i$f$associateTo = 0;

      for (Object element$iv$ivx : $this$associateWith$iv) {
         Map var62 = result$iv;
         String var54 = (String)element$iv$ivx;
         Map var17 = var62;
         int $i$a$_associateWith_EliteDiagnostics$open$artifacts$1 = 0;
         String var19 = ModList.get().getModFileById(var54).getFile().getFilePath().toString();
         var17.put(element$iv$ivx, var19);
      }

      String var66;
      UUID var10001;
      String var10002;
      label51: {
         artifacts = result$iv;
         var63 = FMLPaths.GAMEDIR.get().resolve("logs/elite-diagnostics/" + session + "-" + side + ".jsonl");
         Intrinsics.checkNotNullExpressionValue(var63, "resolve(...)");
         var10001 = session;
         var10002 = side;
         var40 = new Pair[7];
         var40[0] = TuplesKt.to("mods", destination$iv$ivx);
         CodeSource var10006 = EliteDiagnostics.class.getProtectionDomain().getCodeSource();
         if (var10006 != null) {
            URL var65 = var10006.getLocation();
            if (var65 != null) {
               var66 = var65.toString();
               break label51;
            }
         }

         var66 = null;
      }

      var40[1] = TuplesKt.to("code_source", var66);
      var40[2] = TuplesKt.to("artifacts", artifacts);
      var40[3] = TuplesKt.to("max_seconds", 300);
      var40[4] = TuplesKt.to("client_probe_mode", Intrinsics.areEqual(side, "client") && clientCountersOnly ? "performance_counters_only" : "full");
      var40[5] = TuplesKt.to(
         "scope",
         entityIds == null
            ? "loaded vehicles and projectiles; no chat/input content"
            : "selected server entities; process counters remain aggregate; no chat/input content"
      );
      Pair[] var10003 = var40;
      byte var10004 = 6;
      String var10005 = "selected_entity_uuids";
      List var67;
      if (entityIds != null) {
         Iterable var43 = entityIds;
         String var24 = "selected_entity_uuids";
         byte var23 = 6;
         Path var61 = var63;
         $i$f$filterTo = 0;
         var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var43, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : var43) {
            UUID var60 = (UUID)item$iv$iv;
            int $i$a$_map_EliteDiagnostics$open$1 = 0;
            destination$iv$ivxx.add(var60.toString());
         }

         List var25 = (List)destination$iv$ivxx;
         var63 = var61;
         var10001 = session;
         var10002 = side;
         var10003 = var40;
         var10004 = var23;
         var10005 = var24;
         var67 = CollectionsKt.sorted(var25);
      } else {
         var67 = null;
      }

      var10003[var10004] = TuplesKt.to(var10005, var67);
      Map var64 = MapsKt.mapOf(var40);
      Function1 var68 = _a0 -> EliteDiagnostics.open$lambda$12(side, (String)_a0);
      Object var26 = null;
      byte var27 = 48;
      Function1 var28 = var68;
      long var29 = 0L;
      byte var31 = 0;
      Map var32 = var64;
      String var33 = var10002;
      UUID var34 = var10001;
      Path var35 = var63;
      return new EliteDiagnosticSink(var35, var34, var33, var32, 8192, 67108864L, var28);
   }

   // $VF: synthetic method
   static EliteDiagnosticSink open$default(EliteDiagnostics var0, UUID var1, String var2, Set var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = null;
      }

      return var0.open(var1, var2, var3);
   }

   @JvmStatic
   public static final void record(@NotNull Entity entity, @NotNull String category, @NotNull String event, @NotNull Object... fields) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(event, "event");
      Intrinsics.checkNotNullParameter(fields, "fields");
      Level var10000 = entity.level();
      Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
      if (isEnabled(var10000)) {
         if (!entity.level().isClientSide || INSTANCE.clientCategoryEnabled(category)) {
            if (entity.level().isClientSide || (serverEntityScope != null ? serverEntityScope.contains(entity.getUUID()) : true)) {
               Map data = INSTANCE.pairs(fields);
               data.put("entity_uuid", entity.getUUID().toString());
               data.put("entity_id", entity.getId());
               data.put("entity_type", String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType())));
               data.put("dimension", entity.level().dimension().location().toString());
               INSTANCE.emit(entity.level().isClientSide, entity.level().getGameTime(), category, event, data);
            }
         }
      }
   }

   @JvmStatic
   public static final void recordClient(long tick, @NotNull String category, @NotNull String event, @NotNull Object... fields) {
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(event, "event");
      Intrinsics.checkNotNullParameter(fields, "fields");
      if (isClientEnabled() && INSTANCE.clientCategoryEnabled(category)) {
         INSTANCE.emit(true, tick, category, event, INSTANCE.pairs(fields));
      }
   }

   public final void recordProcess$superbwarfare(@NotNull String category, @NotNull String event, @NotNull Pair<String, ? extends Object>... fields) {
      EliteDiagnosticSink var10000;
      label36: {
         Intrinsics.checkNotNullParameter(category, "category");
         Intrinsics.checkNotNullParameter(event, "event");
         Intrinsics.checkNotNullParameter(fields, "fields");
         if (serverSink != null) {
            EliteDiagnosticSink var5 = serverSink;
            int $i$a$_takeIf_EliteDiagnostics$recordProcess$sink$1 = 0;
            var10000 = var5.getAccepting() ? var5 : null;
            if (var10000 != null) {
               break label36;
            }
         }

         if (clientSink != null) {
            EliteDiagnosticSink var10 = clientSink;
            int $i$a$_takeIf_EliteDiagnostics$recordProcess$sink$2 = 0;
            var10000 = var10.getAccepting() ? var10 : null;
         } else {
            var10000 = null;
         }

         if (var10000 == null) {
            return;
         }
      }

      EliteDiagnosticSink sink = var10000;
      if (sink != clientSink || this.clientCategoryEnabled(category)) {
         sink.offer(-1L, category, event, MapsKt.plus(MapsKt.toMap(fields), TuplesKt.to("scope", "process_aggregate")));
      }
   }

   private final void emit(boolean client, long tick, String category, String event, Map<String, ? extends Object> data) {
      EliteDiagnosticSink var10000 = client ? clientSink : serverSink;
      if ((client ? clientSink : serverSink) != null) {
         var10000.offer(tick, category, event, data);
      }
   }

   private final Map<String, Object> pairs(Object[] fields) {
      LinkedHashMap result = new LinkedHashMap(fields.length / 2);
      IntProgression var3 = RangesKt.step((IntProgression)RangesKt.until(0, fields.length - 1), 2);
      int index = var3.getFirst();
      int var5 = var3.getLast();
      int var6 = var3.getStep();
      if (var6 > 0 && index <= var5 || var6 < 0 && var5 <= index) {
         while (true) {
            Object value = fields[index + 1];
            Map var8 = result;
            String var9 = StringsKt.take(String.valueOf(fields[index]), 96);
            Serializable var10000;
            if (value == null || value instanceof Boolean) {
               var10000 = (Serializable)value;
            } else if (value instanceof Number) {
               double var11 = ((Number)value).doubleValue();
               var10000 = !Double.isInfinite(var11) && !Double.isNaN(var11) ? (Number)value : null;
            } else {
               var10000 = StringsKt.take(value.toString(), 4096);
            }

            Serializable var10 = var10000;
            var8.put(var9, var10);
            if (index == var5) {
               break;
            }

            index += var6;
         }
      }

      return result;
   }

   @SubscribeEvent
   public static void __sub_login_1(@NotNull PlayerLoggedInEvent event) {
      INSTANCE.login(event);
   }

   public final void login(@NotNull PlayerLoggedInEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player var4 = event.getEntity();
      ServerPlayer var10000 = var4 instanceof ServerPlayer ? (ServerPlayer)var4 : null;
      if ((var4 instanceof ServerPlayer ? (ServerPlayer)var4 : null) != null) {
         ServerPlayer player = var10000;
         if (serverSink != null) {
            EliteDiagnosticSink var5 = serverSink;
            int $i$a$_takeIf_EliteDiagnostics$login$sink$1 = 0;
            EliteDiagnosticSink var8 = var5.getAccepting() ? var5 : null;
            if (var8 != null) {
               EliteDiagnosticSink sink = var8;
               MinecraftUtil.sendPacketTo((Player)player, new EliteDiagnosticsStateMessage(sink.getSession(), true));
               return;
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_2(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && serverSink != null) {
         if (!isServerEnabled() || event.getServer().getTickCount() - startedServerTick >= 6000) {
            MinecraftServer var10001 = event.getServer();
            Intrinsics.checkNotNullExpressionValue(var10001, "getServer(...)");
            this.stop(var10001);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_shutdown_3(@NotNull ServerStoppingEvent event) {
      INSTANCE.shutdown(event);
   }

   public final void shutdown(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      MinecraftServer var10001 = event.getServer();
      Intrinsics.checkNotNullExpressionValue(var10001, "getServer(...)");
      this.stop(var10001);
   }

   private static final Unit open$lambda$12(String $side, String it) {
      Intrinsics.checkNotNullParameter($side, "$side");
      Intrinsics.checkNotNullParameter(it, "it");
      Mod.LOGGER.error("Elite diagnostics {} writer failed: {}", $side, it);
      return Unit.INSTANCE;
   }
}
