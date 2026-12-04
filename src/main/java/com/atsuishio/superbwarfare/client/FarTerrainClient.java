package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainCoverageCache;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainFrameGate;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainLight;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainPolicy;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainVisibility;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleLighting;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore;
import com.atsuishio.superbwarfare.client.renderer.FarTerrainMeshes;
import com.atsuishio.superbwarfare.compat.voxy.FarTerrainVoxy;
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.NetworkRegistry;
import com.atsuishio.superbwarfare.network.message.receive.FarTerrainChunk;
import com.atsuishio.superbwarfare.network.message.receive.FarTerrainPlan;
import com.atsuishio.superbwarfare.network.message.send.FarTerrainAck;
import com.atsuishio.superbwarfare.network.message.send.FarTerrainRequest;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacketData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.simple.SimpleChannel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FarTerrainClient implements BlockAndTintGetter {
   @NotNull
   public static final FarTerrainClient INSTANCE = new FarTerrainClient();
   @NotNull
   private static final Map<Long, FarTerrainClient.Terrain> terrain = (Map<Long, FarTerrainClient.Terrain>)(new Long2ObjectLinkedOpenHashMap());
   @NotNull
   private static Set<Long> desired = SetsKt.emptySet();
   @NotNull
   private static String token;
   @NotNull
   private static final FarTerrainFrameGate gate = new FarTerrainFrameGate();
   private static long ticks;
   private static boolean enabled;
   private static int view;
   private static int radius;
   @NotNull
   private static Set<Long> lastAcked = SetsKt.emptySet();
   @NotNull
   private static final LongOpenHashSet pendingUpdates = new LongOpenHashSet();
   @NotNull
   private static List<String> visibleVehicles = CollectionsKt.emptyList();
   @NotNull
   private static final FarTerrainCoverageCache coverageCache = new FarTerrainCoverageCache(256, 65536);
   private static int radiusMemo = Integer.MIN_VALUE;
   private static double radiusMemoX = Double.NaN;
   private static double radiusMemoY = Double.NaN;
   private static double radiusMemoZ = Double.NaN;
   private static long radiusMemoRevision = -1L;
   private static int radiusMemoBase = Integer.MIN_VALUE;
   @Nullable
   private static Object radiusMemoStore;

   private FarTerrainClient() {
   }

   private final long getRevision() {
      return gate.getRevision();
   }

   private final long getAcknowledged() {
      return gate.getAcknowledged();
   }

   public final void prioritize(@NotNull List<? extends VehicleEntity> vehicles) {
      Intrinsics.checkNotNullParameter(vehicles, "vehicles");
      Iterable $this$map$iv = CollectionsKt.take(vehicles, 256);
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         VehicleEntity it = (VehicleEntity)item$iv$iv;
         int $i$a$_map_FarTerrainClient$prioritize$1 = 0;
         destination$iv$iv.add(it.getStringUUID());
      }

      visibleVehicles = CollectionsKt.distinct((Iterable & List)destination$iv$iv);
   }

   @JvmStatic
   public static final void clear() {
      coverageCache.clear();
      FarEffectsClient.clear();
      FarTerrainMeshes.clear();
      FarTerrainVoxy.INSTANCE.clear();
      terrain.clear();
      desired = SetsKt.emptySet();
      token = UUID.randomUUID().toString();
      gate.clear();
      ticks = 0L;
      radius = 0;
      view = 0;
      enabled = false;
      lastAcked = SetsKt.emptySet();
      pendingUpdates.clear();
      visibleVehicles = CollectionsKt.emptyList();
   }

   public final void tick() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         ClientLevel level = mc.level;
         int nextView = (int)(ticks++);
         SimpleChannel var10000 = (SimpleChannel)mc.options.renderDistance().get();
         Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
         nextView = RangesKt.coerceIn(((Number)var10000).intValue(), 2, 32);
         Boolean nextEnabled = (Boolean)FarVehicleRenderConfig.ENABLED.get();
         if (view != nextView || !Intrinsics.areEqual(enabled, nextEnabled) || ticks % 5L == 1L) {
            if (view != nextView || !Intrinsics.areEqual(enabled, nextEnabled)) {
               clear();
               FarVehicleClient.INSTANCE.getStore().clear();
            }

            view = nextView;
            enabled = nextEnabled;
            Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
            double dx = camera.x - (mc.player != null ? mc.player.getX() : camera.x);
            double dz = camera.z - (mc.player != null ? mc.player.getZ() : camera.z);
            double scale = Math.min(1.0, 128.0 / RangesKt.coerceAtLeast(Math.hypot(dx, dz), 0.001));
            var10000 = NetworkRegistry.PACKET_HANDLER;
            String var10003 = token;
            String var10004 = level.dimension().location().toString();
            Intrinsics.checkNotNullExpressionValue(var10004, "toString(...)");
            var10000.sendToServer(new FarTerrainRequest(var10003, var10004, view, enabled, visibleVehicles, dx * scale, dz * scale));
         }

         if (!enabled) {
            FarTerrainMeshes.clear();
            terrain.clear();
            desired = SetsKt.emptySet();
            radius = 0;
         } else if (ticks % 5L == 0L) {
            Iterable var23 = terrain.keySet();
            var destination$iv = (LongOpenHashSet)(new LongOpenHashSet());
            int $i$f$filterTo = 0;

            for (Object element$iv : var23) {
               long it = ((Number)element$iv).longValue();
               int $i$a$_filterTo_FarTerrainClient$tick$complete$1 = 0;
               if (desired.contains(it) && !pendingUpdates.contains(it)) {
                  destination$iv.add(element$iv);
               }
            }

            var complete = (LongOpenHashSet & Collection)destination$iv;
            if (ticks % 20L == 0L && EliteDiagnostics.isClientEnabled()) {
               long var34 = level.getGameTime();
               Object[] var24 = new Object[32];
               var24[0] = "token";
               var24[1] = token;
               var24[2] = "revision";
               var24[3] = this.getRevision();
               var24[4] = "acknowledged";
               var24[5] = this.getAcknowledged();
               var24[6] = "committed";
               var24[7] = gate.getCommitted();
               var24[8] = "radius";
               var24[9] = radius;
               var24[10] = "desired_chunks";
               var24[11] = desired.size();
               var24[12] = "received_chunks";
               var24[13] = terrain.size();
               var24[14] = "refresh_pending_chunks";
               var24[15] = pendingUpdates.size();
               var24[16] = "mesh_ready_chunks";
               Iterable var25 = (Iterable)complete;
               byte var19 = 17;
               String var17 = "CLIENT_STATE";
               String var16 = "far_terrain";
               long var14 = var34;
               $i$f$filterTo = 0;
               int var35;
               if (var25 instanceof Collection && ((Collection)var25).isEmpty()) {
                  var35 = 0;
               } else {
                  int count$iv = 0;

                  for (Object element$ivx : var25) {
                     Long it = (Long)element$ivx;
                     int $i$a$_count_FarTerrainClient$tick$1 = 0;
                     Intrinsics.checkNotNull(it);
                     if (FarTerrainMeshes.ready(it)) {
                        if (++count$iv < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  var35 = count$iv;
               }

               int var20 = var35;
               var24[var19] = var20;
               var24[18] = "mesh_pending_sections";
               var24[19] = FarTerrainMeshes.pendingSections();
               var24[20] = "mesh_bytes";
               var24[21] = FarTerrainMeshes.allocatedBytes();
               var24[22] = "mesh_budget_blocked";
               var24[23] = FarTerrainMeshes.budgetBlockedSections();
               var24[24] = "mesh_failed_sections";
               var24[25] = FarTerrainMeshes.failedSections();
               var24[26] = "plan_age";
               var24[27] = gate.age(ticks);
               var24[28] = "ready";
               var24[29] = ready();
               var24[30] = "voxy";
               var24[31] = FarTerrainVoxy.INSTANCE.status();
               EliteDiagnostics.recordClient(var14, var16, var17, var24);
            }

            if (this.getRevision() >= 0L && (this.getAcknowledged() != this.getRevision() || !Intrinsics.areEqual(complete, lastAcked)) && ticks % 5L == 0L) {
               gate.acknowledge();
               lastAcked = (Set<Long>)complete;
               var10000 = NetworkRegistry.PACKET_HANDLER;
               String var37 = token;
               String var38 = level.dimension().location().toString();
               Intrinsics.checkNotNullExpressionValue(var38, "toString(...)");
               var10000.sendToServer(new FarTerrainAck(var37, var38, this.getRevision(), CollectionsKt.toList((Iterable)complete)));
            }
         }
      }
   }

   public final void plan(@NotNull FarTerrainPlan message) {
      Intrinsics.checkNotNullParameter(message, "message");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel level = var10000;
         LongLinkedOpenHashSet requested = new LongLinkedOpenHashSet(message.getChunks());
         if (enabled
            && Intrinsics.areEqual(message.getToken(), token)
            && Intrinsics.areEqual(message.getDimension(), level.dimension().location().toString())
            && message.getRevision() >= this.getRevision()) {
            int removed = message.getRadius();
            if ((160 <= removed ? removed < 2561 : false)
               && message.getChunks().isEmpty()
               && message.getInvalidated().isEmpty()
               && requested.size() == message.getChunks().size()
               && requested.containsAll(message.getInvalidated())) {
               if (!gate.plan(message.getRevision(), ticks)) {
                  return;
               }

               radius = message.getRadius();
               long var22 = level.getGameTime();
               Object[] var15 = new Object[]{
                  "token",
                  token,
                  "revision",
                  this.getRevision(),
                  "radius",
                  radius,
                  "chunks",
                  message.getChunks().size(),
                  "invalidated",
                  message.getInvalidated().size()
               };
               EliteDiagnostics.recordClient(var22, "far_terrain", "PLAN_RECEIVED", var15);
               desired = (Set<Long>)requested;
               Iterable $this$filter$iv = terrain.keySet();
               int $i$f$filter = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$filterTo = 0;

               for (Object element$iv$iv : $this$filter$iv) {
                  long it = ((Number)element$iv$iv).longValue();
                  int $i$a$_filter_FarTerrainClient$plan$removed$1 = 0;
                  if (!desired.contains(it)) {
                     destination$iv$iv.add(element$iv$iv);
                  }
               }

               List removedx = (List)destination$iv$iv;
               $this$filter$iv = removedx;
               $i$f$filter = 0;

               for (Object element$iv : $this$filter$iv) {
                  long it = ((Number)element$iv).longValue();
                  int $i$a$_forEach_FarTerrainClient$plan$1 = 0;
                  terrain.remove(it);
                  FarTerrainMeshes.invalidate(it);
               }

               pendingUpdates.retainAll(desired);
               pendingUpdates.addAll(message.getInvalidated());
               return;
            }
         }
      }
   }

   public final void receive(@NotNull FarTerrainChunk message) {
      Intrinsics.checkNotNullParameter(message, "message");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel level = var10000;
         if (enabled
            && Intrinsics.areEqual(message.getToken(), token)
            && Intrinsics.areEqual(message.getDimension(), level.dimension().location().toString())
            && message.getRevision() == this.getRevision()
            && desired.contains(message.getChunk())
            && message.getData().length <= 1044480) {
            FriendlyByteBuf input = new FriendlyByteBuf(Unpooled.wrappedBuffer(message.getData()));

            try {
               ClientboundLevelChunkWithLightPacket packet = new ClientboundLevelChunkWithLightPacket(input);
               if (input.readableBytes() != 0 || ChunkPos.asLong(packet.getX(), packet.getZ()) != message.getChunk()) {
                  int $i$a$_require_FarTerrainClient$receive$1 = 0;
                  String var24 = "Mismatched far terrain chunk";
                  throw new IllegalArgumentException(var24.toString());
               }

               LevelChunk chunk = new LevelChunk((Level)level, new ChunkPos(packet.getX(), packet.getZ()));
               FriendlyByteBuf chunkInput = packet.getChunkData().getReadBuffer();

               try {
                  chunk.replaceWithPacketData(
                     chunkInput, packet.getChunkData().getHeightmaps(), packet.getChunkData().getBlockEntitiesTagsConsumer(packet.getX(), packet.getZ())
                  );
               } finally {
                  chunkInput.release();
               }

               ClientboundLightUpdatePacketData light = packet.getLightData();
               BitSet var10004 = light.getSkyYMask();
               Intrinsics.checkNotNullExpressionValue(var10004, "getSkyYMask(...)");
               BitSet var10005 = light.getEmptySkyYMask();
               Intrinsics.checkNotNullExpressionValue(var10005, "getEmptySkyYMask(...)");
               List var10006 = light.getSkyUpdates();
               Intrinsics.checkNotNullExpressionValue(var10006, "getSkyUpdates(...)");
               Map var10003 = receive$lights(level, var10004, var10005, var10006);
               var10005 = light.getBlockYMask();
               Intrinsics.checkNotNullExpressionValue(var10005, "getBlockYMask(...)");
               BitSet var26 = light.getEmptyBlockYMask();
               Intrinsics.checkNotNullExpressionValue(var26, "getEmptyBlockYMask(...)");
               List var10007 = light.getBlockUpdates();
               Intrinsics.checkNotNullExpressionValue(var10007, "getBlockUpdates(...)");
               FarTerrainClient.Terrain record = new FarTerrainClient.Terrain(chunk, var10003, receive$lights(level, var10005, var26, var10007));
               FarTerrainClient.Terrain previous = terrain.put(message.getChunk(), record);
               pendingUpdates.remove(message.getChunk());
               if (previous != null) {
                  boolean lightChanged = !this.sameLights(previous.getSky(), record.getSky()) || !this.sameLights(previous.getBlock(), record.getBlock());
                  int index = 0;

                  for (int var12 = chunk.getSections().length; index < var12; index++) {
                     if (!lightChanged) {
                        LevelChunkSection var10001 = previous.getChunk().getSections()[index];
                        Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                        LevelChunkSection var10002 = chunk.getSections()[index];
                        Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
                        if (this.sameSection(var10001, var10002)) {
                           continue;
                        }
                     }

                     int y = chunk.getMinSection() + index;

                     for (int dx = -1; dx < 2; dx++) {
                        for (int dz = -1; dz < 2; dz++) {
                           for (int dy = -1; dy < 2; dy++) {
                              FarTerrainMeshes.refresh(FarTerrainPolicy.INSTANCE.key(packet.getX() + dx, packet.getZ() + dz), y + dy);
                           }
                        }
                     }
                  }
               }

               FarTerrainVoxy.INSTANCE.ingest(record);
            } finally {
               input.release();
            }
         }
      }
   }

   private final boolean sameLights(Map<Integer, ? extends DataLayer> a, Map<Integer, ? extends DataLayer> b) {
      if (Intrinsics.areEqual(a.keySet(), b.keySet())) {
         int $i$f$all = 0;
         boolean var10000;
         if (a.isEmpty()) {
            var10000 = true;
         } else {
            Iterator var5 = a.entrySet().iterator();

            while (true) {
               if (!var5.hasNext()) {
                  var10000 = true;
                  break;
               }

               Entry element$iv = (Entry)var5.next();
               int $i$a$_all_FarTerrainClient$sameLights$1 = 0;
               int y = ((Number)element$iv.getKey()).intValue();
               DataLayer layer = (DataLayer)element$iv.getValue();
               if (!Arrays.equals(layer.getData(), ((DataLayer)MapsKt.getValue(b, y)).getData())) {
                  var10000 = false;
                  break;
               }
            }
         }

         if (var10000) {
            return true;
         }
      }

      return false;
   }

   private final boolean sameSection(LevelChunkSection a, LevelChunkSection b) {
      FriendlyByteBuf first = new FriendlyByteBuf(Unpooled.buffer());
      FriendlyByteBuf second = new FriendlyByteBuf(Unpooled.buffer());

      boolean var5;
      try {
         a.write(first);
         b.write(second);
         var5 = ByteBufUtil.equals((ByteBuf)first, (ByteBuf)second);
      } finally {
         first.release();
         second.release();
      }

      return var5;
   }

   public final boolean acceptFrame(@NotNull String frameToken, long frameRevision) {
      Intrinsics.checkNotNullParameter(frameToken, "frameToken");
      return enabled && Intrinsics.areEqual(frameToken, token) && gate.acceptFrame(frameRevision, ticks);
   }

   public final void frameCommitted(long frameRevision) {
      gate.commit(frameRevision);
   }

   @JvmStatic
   public static final boolean ready() {
      return enabled && gate.ready(ticks);
   }

   @JvmStatic
   public static final int radius() {
      return enabled ? radius : 0;
   }

   @JvmStatic
   public static final int renderRadius() {
      if (!enabled) {
         return 0;
      } else {
         Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
         FarVehicleStore store = FarVehicleClient.INSTANCE.getStore();
         if (radiusMemo != Integer.MIN_VALUE
            && camera.x == radiusMemoX
            && camera.y == radiusMemoY
            && camera.z == radiusMemoZ
            && store == radiusMemoStore
            && store.getRevision() == radiusMemoRevision
            && radius == radiusMemoBase) {
            return radiusMemo;
         } else {
            Iterator var5 = store.values().iterator();
            Double var10000;
            if (!var5.hasNext()) {
               var10000 = null;
            } else {
               FarVehicleStore.Entry it = (FarVehicleStore.Entry)var5.next();
               int $i$a$_maxOfOrNull_FarTerrainClient$renderRadius$farthest$1 = 0;
               double var8 = Math.sqrt(it.getCurrent().distanceSquared(camera.x, camera.y, camera.z)) + 64.0;

               while (var5.hasNext()) {
                  FarVehicleStore.Entry itx = (FarVehicleStore.Entry)var5.next();
                  int $i$a$_maxOfOrNull_FarTerrainClient$renderRadius$farthest$1x = 0;
                  double var12 = Math.sqrt(itx.getCurrent().distanceSquared(camera.x, camera.y, camera.z)) + 64.0;
                  var8 = Math.max(var8, var12);
               }

               var10000 = var8;
            }

            double farthest = var10000 != null ? var10000 : 0.0;
            int result = Math.max(radius, Math.max(16384, (int)Math.ceil(farthest)));
            radiusMemo = result;
            radiusMemoX = camera.x;
            radiusMemoY = camera.y;
            radiusMemoZ = camera.z;
            radiusMemoRevision = store.getRevision();
            radiusMemoBase = radius;
            radiusMemoStore = store;
            return result;
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final Collection<FarTerrainClient.Terrain> chunks() {
      return terrain.values();
   }

   @JvmStatic
   public static final boolean contains(long key) {
      Long var2 = key;
      return terrain.containsKey(var2);
   }

   @JvmStatic
   public static final boolean allReceived() {
      return terrain.keySet().containsAll(desired);
   }

   @NotNull
   public final Set<FarTerrainVisibility.Section> sections(@NotNull Vec3 camera, @NotNull AABB box) {
      Intrinsics.checkNotNullParameter(camera, "camera");
      Intrinsics.checkNotNullParameter(box, "box");
      return coverageCache.get(camera, box, this.getMinSection(), this.getMaxSection()).getSections();
   }

   public final boolean covers(double px, double pz, @NotNull AABB box) {
      Intrinsics.checkNotNullParameter(box, "box");
      return covers$default(this, new Vec3(px, Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y, pz), box, null, 4, null);
   }

   @JvmOverloads
   public final boolean covers(@NotNull Vec3 camera, @NotNull AABB box, @Nullable Set<FarTerrainVisibility.Section> prepared) {
      Intrinsics.checkNotNullParameter(camera, "camera");
      Intrinsics.checkNotNullParameter(box, "box");
      if (!ready()) {
         return false;
      } else {
         FarTerrainVisibility.Coverage coverage = coverageCache.get(camera, box, this.getMinSection(), this.getMaxSection());
         if (coverage.getChunks().size() <= 2048) {
            var $this$all$iv = coverage.getChunks();
            int $i$f$all = 0;
            boolean var10000;
            if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
               var10000 = true;
            } else {
               Iterator var7 = $this$all$iv.iterator();

               while (true) {
                  if (!var7.hasNext()) {
                     var10000 = true;
                     break;
                  }

                  Object element$iv = var7.next();
                  long it = ((Number)element$iv).longValue();
                  int $i$a$_all_FarTerrainClient$covers$1 = 0;
                  if (!desired.contains(it) || !terrain.containsKey(it)) {
                     var10000 = false;
                     break;
                  }
               }
            }

            if (var10000) {
               Set var17 = prepared;
               if (prepared == null) {
                  var17 = coverage.getSections();
               }

               $this$all$iv = var17;
               $i$f$all = 0;
               if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                  var10000 = true;
               } else {
                  Iterator var14 = $this$all$iv.iterator();

                  while (true) {
                     if (!var14.hasNext()) {
                        var10000 = true;
                        break;
                     }

                     Object element$iv = var14.next();
                     FarTerrainVisibility.Section it = (FarTerrainVisibility.Section)element$iv;
                     int $i$a$_all_FarTerrainClient$covers$2 = 0;
                     if (!FarTerrainMeshes.ready(it)) {
                        var10000 = false;
                        break;
                     }
                  }
               }

               if (var10000) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   // $VF: synthetic method
   public static boolean covers$default(FarTerrainClient var0, Vec3 var1, AABB var2, Set var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = null;
      }

      return var0.covers(var1, var2, var3);
   }

   @JvmStatic
   @Nullable
   public static final FarTerrainClient.Terrain terrain(long key) {
      return terrain.get(key);
   }

   @JvmStatic
   public static final boolean deferNative(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (FarVehicleClient.INSTANCE.shouldUseRenderCopy(vehicle)) {
         return true;
      } else {
         Minecraft mc = Minecraft.getInstance();
         Vec3 camera = mc.gameRenderer.getMainCamera().getPosition();
         double dx = vehicle.getX() - camera.x;
         double dz = vehicle.getZ() - camera.z;
         AABB box = vehicle.getBoundingBox();
         FarTerrainPolicy var10000 = FarTerrainPolicy.INSTANCE;
         double var10001 = dx * dx + dz * dz;
         int var10002 = mc.options.getEffectiveRenderDistance();
         double var10003 = Math.max(box.getXsize(), box.getZsize()) / 2.0;
         Object var10004 = FarVehicleRenderConfig.ENABLED.get();
         Intrinsics.checkNotNullExpressionValue(var10004, "get(...)");
         boolean var18 = (Boolean)var10004;
         boolean var10005;
         if (mc.player != null) {
            LocalPlayer it = mc.player;
            boolean var16 = var18;
            double var14 = var10003;
            int var13 = var10002;
            double var11 = var10001;
            FarTerrainPolicy var10 = var10000;
            int $i$a$_let_FarTerrainClient$deferNative$1 = 0;
            boolean var17 = vehicle.hasPassenger((Entity)it);
            var10000 = var10;
            var10001 = var11;
            var10002 = var13;
            var10003 = var14;
            var18 = var16;
            var10005 = var17;
         } else {
            var10005 = false;
         }

         return var10000.deferNative(var10001, var10002, var10003, var18, var10005);
      }
   }

   public int getHeight() {
      ClientLevel var10000 = Minecraft.getInstance().level;
      return var10000 != null ? var10000.getHeight() : 384;
   }

   public int getMinBuildHeight() {
      ClientLevel var10000 = Minecraft.getInstance().level;
      return var10000 != null ? var10000.getMinBuildHeight() : -64;
   }

   @Nullable
   public BlockEntity getBlockEntity(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      FarTerrainClient.Terrain record = terrain.get(ChunkPos.asLong(pos));
      BlockEntity var10000;
      if (record != null) {
         var10000 = (BlockEntity)record.getChunk().getBlockEntities().get(pos);
      } else {
         ClientLevel var3 = Minecraft.getInstance().level;
         var10000 = var3 != null ? var3.getBlockEntity(pos) : null;
      }

      return var10000;
   }

   @NotNull
   public BlockState getBlockState(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      FarTerrainClient.Terrain var10000 = terrain.get(ChunkPos.asLong(pos));
      if (var10000 != null) {
         LevelChunk var2 = var10000.getChunk();
         if (var2 != null) {
            BlockState var3 = var2.getBlockState(pos);
            if (var3 != null) {
               return var3;
            }
         }
      }

      ClientLevel var4 = Minecraft.getInstance().level;
      BlockState var5 = var4 != null ? var4.getBlockState(pos) : null;
      if (var5 == null) {
         var5 = Blocks.AIR.defaultBlockState();
         Intrinsics.checkNotNullExpressionValue(var5, "defaultBlockState(...)");
      }

      return var5;
   }

   @NotNull
   public FluidState getFluidState(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      FluidState var10000 = this.getBlockState(pos).getFluidState();
      Intrinsics.checkNotNullExpressionValue(var10000, "getFluidState(...)");
      return var10000;
   }

   public float getShade(@NotNull Direction direction, boolean shade) {
      Intrinsics.checkNotNullParameter(direction, "direction");
      ClientLevel var10000 = Minecraft.getInstance().level;
      Intrinsics.checkNotNull(var10000);
      return var10000.getShade(direction, shade);
   }

   @NotNull
   public LevelLightEngine getLightEngine() {
      ClientLevel var10000 = Minecraft.getInstance().level;
      Intrinsics.checkNotNull(var10000);
      LevelLightEngine var1 = var10000.getLightEngine();
      Intrinsics.checkNotNullExpressionValue(var1, "getLightEngine(...)");
      return var1;
   }

   @JvmStatic
   @Nullable
   public static final Integer lightOverride(@NotNull LightLayer layer, @NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(layer, "layer");
      Intrinsics.checkNotNullParameter(pos, "pos");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 == null) {
         return null;
      } else {
         ClientLevel level = var10000;
         return ready() && level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null
            ? FarVehicleLighting.INSTANCE.unloaded(layer == LightLayer.SKY, level.dimensionType().hasSkyLight(), pos.getY(), level.getMinBuildHeight())
            : null;
      }
   }

   public int getBrightness(@NotNull LightLayer layer, @NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(layer, "layer");
      Intrinsics.checkNotNullParameter(pos, "pos");
      FarTerrainClient.Terrain var10000 = terrain.get(ChunkPos.asLong(pos));
      if (var10000 == null) {
         Integer var7 = lightOverride(layer, pos);
         int var8;
         if (var7 != null) {
            var8 = var7;
         } else {
            ClientLevel var9 = Minecraft.getInstance().level;
            Intrinsics.checkNotNull(var9);
            var8 = var9.getBrightness(layer, pos);
         }

         return var8;
      } else {
         FarTerrainClient.Terrain record = var10000;
         int section = pos.getY() >> 4;
         if (layer == LightLayer.BLOCK) {
            DataLayer var6 = record.getBlock().get(section);
            return var6 != null ? var6.get(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15) : 0;
         } else {
            FarTerrainLight var5 = FarTerrainLight.INSTANCE;
            ClientLevel var10001 = Minecraft.getInstance().level;
            if (var10001 != null) {
               DimensionType var10 = var10001.dimensionType();
               if (var10 != null) {
                  return var5.sky(var10.hasSkyLight(), record.getSky(), pos);
               }
            }

            return var5.sky(false, record.getSky(), pos);
         }
      }
   }

   public int getRawBrightness(@NotNull BlockPos pos, int darken) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      return Math.max(this.getBrightness(LightLayer.BLOCK, pos), this.getBrightness(LightLayer.SKY, pos) - darken);
   }

   public int getBlockTint(@NotNull BlockPos pos, @NotNull ColorResolver resolver) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(resolver, "resolver");
      FarTerrainClient.Terrain var10000 = terrain.get(ChunkPos.asLong(pos));
      if (var10000 != null) {
         LevelChunk var4 = var10000.getChunk();
         if (var4 != null) {
            LevelChunk chunk = var4;
            return resolver.getColor((Biome)chunk.getNoiseBiome(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2).value(), pos.getX(), pos.getZ());
         }
      }

      ClientLevel var5 = Minecraft.getInstance().level;
      Intrinsics.checkNotNull(var5);
      return var5.getBlockTint(pos, resolver);
   }

   @JvmOverloads
   public final boolean covers(@NotNull Vec3 camera, @NotNull AABB box) {
      Intrinsics.checkNotNullParameter(camera, "camera");
      Intrinsics.checkNotNullParameter(box, "box");
      return covers$default(this, camera, box, null, 4, null);
   }

   private static final Map<Integer, DataLayer> receive$lights(ClientLevel level, BitSet mask, BitSet empty, List<byte[]> updates) {
      HashMap result = new HashMap();
      int index = 0;
      int min = level.getMinSection() - 1;
      if (mask.length() > level.getSectionsCount() + 2 || empty.length() > level.getSectionsCount() + 2) {
         String var11 = "Failed requirement.";
         throw new IllegalArgumentException(var11.toString());
      } else {
         int bit = 0;

         for (int var8 = level.getSectionsCount() + 2; bit < var8; bit++) {
            if (mask.get(bit)) {
               if (index >= updates.size() || ((byte[])updates.get(index)).length != 2048) {
                  String var9 = "Failed requirement.";
                  throw new IllegalArgumentException(var9.toString());
               }

               result.put(min + bit, new DataLayer((byte[])updates.get(index++)));
            } else if (empty.get(bit)) {
               result.put(min + bit, new DataLayer());
            }
         }

         if (index != updates.size()) {
            String var10 = "Failed requirement.";
            throw new IllegalArgumentException(var10.toString());
         } else {
            return result;
         }
      }
   }

   static {
      String var10000 = UUID.randomUUID().toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      token = var10000;
   }

      public static final class Terrain {
      @NotNull
      private final LevelChunk chunk;
      @NotNull
      private final Map<Integer, DataLayer> sky;
      @NotNull
      private final Map<Integer, DataLayer> block;

      public Terrain(@NotNull LevelChunk chunk, @NotNull Map<Integer, ? extends DataLayer> sky, @NotNull Map<Integer, ? extends DataLayer> block) {
         super();
         Intrinsics.checkNotNullParameter(chunk, "chunk");
         Intrinsics.checkNotNullParameter(sky, "sky");
         Intrinsics.checkNotNullParameter(block, "block");
         this.chunk = chunk;
         this.sky = (Map<Integer,DataLayer>)(Object)(Map<Integer,DataLayer>)(Object)(sky);
         this.block = (Map<Integer,DataLayer>)(Object)(Map<Integer,DataLayer>)(Object)(block);
      }

      @NotNull
      public final LevelChunk getChunk() {
         return this.chunk;
      }

      @NotNull
      public final Map<Integer, DataLayer> getSky() {
         return this.sky;
      }

      @NotNull
      public final Map<Integer, DataLayer> getBlock() {
         return this.block;
      }

      @NotNull
      public final LevelChunk component1() {
         return this.chunk;
      }

      @NotNull
      public final Map<Integer, DataLayer> component2() {
         return this.sky;
      }

      @NotNull
      public final Map<Integer, DataLayer> component3() {
         return this.block;
      }

      @NotNull
      public final FarTerrainClient.Terrain copy(
         @NotNull LevelChunk chunk, @NotNull Map<Integer, ? extends DataLayer> sky, @NotNull Map<Integer, ? extends DataLayer> block
      ) {
         Intrinsics.checkNotNullParameter(chunk, "chunk");
         Intrinsics.checkNotNullParameter(sky, "sky");
         Intrinsics.checkNotNullParameter(block, "block");
         return new FarTerrainClient.Terrain(chunk, sky, block);
      }

      // $VF: synthetic method
      public static FarTerrainClient.Terrain copy$default(FarTerrainClient.Terrain var0, LevelChunk var1, Map var2, Map var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.chunk;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.sky;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.block;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Terrain(chunk=" + this.chunk + ", sky=" + this.sky + ", block=" + this.block + ")";
      }

      @Override
      public int hashCode() {
         int result = this.chunk.hashCode();
         result = result * 31 + this.sky.hashCode();
         return result * 31 + this.block.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarTerrainClient.Terrain var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.chunk, var2.chunk)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.sky, var2.sky) ? false : Intrinsics.areEqual(this.block, var2.block);
         }
      }
   }
}
