package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainCoverageCache
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainFrameGate
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainLight
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainPolicy
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainVisibility
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleLighting
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainVisibility.Section
import com.atsuishio.superbwarfare.client.renderer.FarTerrainMeshes
import com.atsuishio.superbwarfare.compat.voxy.FarTerrainVoxy
import com.atsuishio.superbwarfare.config.client.FarVehicleRenderConfig
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.NetworkRegistry
import com.atsuishio.superbwarfare.network.message.receive.FarTerrainChunk
import com.atsuishio.superbwarfare.network.message.receive.FarTerrainPlan
import com.atsuishio.superbwarfare.network.message.send.FarTerrainAck
import com.atsuishio.superbwarfare.network.message.send.FarTerrainRequest
import io.netty.buffer.ByteBuf
import io.netty.buffer.ByteBufUtil
import io.netty.buffer.Unpooled
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import java.util.ArrayList
import java.util.Arrays
import java.util.BitSet
import java.util.HashMap
import java.util.UUID
import java.util.Map.Entry
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.BlockAndTintGetter
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.level.ColorResolver
import net.minecraft.world.level.LightLayer
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.chunk.DataLayer
import net.minecraft.world.level.chunk.LevelChunk
import net.minecraft.world.level.chunk.LevelChunkSection
import net.minecraft.world.level.dimension.DimensionType
import net.minecraft.world.level.lighting.LevelLightEngine
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.minecraftforge.network.simple.SimpleChannel

public object FarTerrainClient : BlockAndTintGetter {
   private final val terrain: MutableMap<Long, com.atsuishio.superbwarfare.client.FarTerrainClient.Terrain> =
      (Long2ObjectLinkedOpenHashMap()) as java.util.Map
      private final var desired: Set<Long> = SetsKt.emptySet()
   private final var token: String
   private final val gate: FarTerrainFrameGate = FarTerrainFrameGate()

   private final val revision: Long
      private final get() {
         return gate.getRevision()
      }


   private final val acknowledged: Long
      private final get() {
         return gate.getAcknowledged()
      }


   private final var ticks: Long
   private final var enabled: Boolean
   private final var view: Int
   private final var radius: Int
   private final var lastAcked: Set<Long> = SetsKt.emptySet()
   private final val pendingUpdates: LongOpenHashSet = LongOpenHashSet()
   private final var visibleVehicles: List<String> = CollectionsKt.emptyList()
   private final val coverageCache: FarTerrainCoverageCache = FarTerrainCoverageCache(0, 0, 3, null)
   private final var radiusMemo: Int = Integer.MIN_VALUE
   private final var radiusMemoX: Double = java.lang.Double.NaN
   private final var radiusMemoY: Double = java.lang.Double.NaN
   private final var radiusMemoZ: Double = java.lang.Double.NaN
   private final var radiusMemoRevision: Long = -1L
   private final var radiusMemoBase: Int = Integer.MIN_VALUE
   private final var radiusMemoStore: Any?

   public fun prioritize(vehicles: List<VehicleEntity>) {
      val `$this$map$iv`: java.lang.Iterable = CollectionsKt.take(vehicles, 256)
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (Object item$iv$iv : $this$map$iv) {
         `destination$iv$iv`.add((`item$iv$iv` as VehicleEntity).getStringUUID())
      }

      visibleVehicles = CollectionsKt.distinct(`destination$iv$iv` as java.util.List)
   }

   @JvmStatic
   public fun clear() {
      coverageCache.clear()
      FarEffectsClient.clear()
      FarTerrainMeshes.clear()
      FarTerrainVoxy.INSTANCE.clear()
      terrain.clear()
      desired = SetsKt.emptySet()
      token = UUID.randomUUID().toString()
      gate.clear()
      ticks = 0L
      radius = 0
      view = 0
      enabled = false
      lastAcked = SetsKt.emptySet()
      pendingUpdates.clear()
      visibleVehicles = CollectionsKt.emptyList()
   }

   public fun tick() {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != null) {
         val level: ClientLevel = mc.level
         var nextView: Int = ticks++
         var var10000: SimpleChannel = (SimpleChannel)mc.options.renderDistance().get()
         nextView = RangesKt.coerceIn((var10000 as java.lang.Number).intValue(), 2, 32)
         val nextEnabled: java.lang.Boolean = FarVehicleRenderConfig.ENABLED.get() as java.lang.Boolean
         if (view != nextView || !(enabled == nextEnabled) || ticks % 5L == 1L) {
            if (view != nextView || !(enabled == nextEnabled)) {
               clear()
               FarVehicleClient.INSTANCE.getStore().clear()
            }

            view = nextView
            enabled = nextEnabled
            val complete: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
            val `$this$filterTo$iv`: Double = complete.x - (if (mc.player != null) mc.player.getX() else complete.x)
            val `$i$f$count`: Double = complete.z - (if (mc.player != null) mc.player.getZ() else complete.z)
            val `element$iv`: Double = Math.min(1.0, 128.0 / RangesKt.coerceAtLeast(Math.hypot(`$this$filterTo$iv`, `$i$f$count`), 0.001))
            var10000 = NetworkRegistry.PACKET_HANDLER
            val var10003: java.lang.String = token
            val var10004: java.lang.String = level.dimension().location().toString()
            var10000.sendToServer(
               FarTerrainRequest(var10003, var10004, view, enabled, visibleVehicles, `$this$filterTo$iv` * `element$iv`, `$i$f$count` * `element$iv`)
            )
         }

         if (!enabled) {
            FarTerrainMeshes.clear()
            terrain.clear()
            desired = SetsKt.emptySet()
            radius = 0
         } else if (ticks % 5L == 0L) {
            val var23: java.lang.Iterable = terrain.keySet()
            val `$this$count$iv`: java.util.Collection = (LongOpenHashSet()) as java.util.Collection

            for (Object element$iv : var23) {
               val `element$ivx`: Long = (var29 as java.lang.Number).longValue()
               if (desired.contains(`element$ivx`) && !pendingUpdates.contains(`element$ivx`)) {
                  `$this$count$iv`.add(var29)
               }
            }

            val var22: LongOpenHashSet = `$this$count$iv` as LongOpenHashSet
            if (ticks % 20L == 0L && EliteDiagnostics.isClientEnabled()) {
               val var34: Long = level.getGameTime()
               val var24: Array<Any> = new Object[32]
               var24[0] = "token"
               var24[1] = token
               var24[2] = "revision"
               var24[3] = this.getRevision()
               var24[4] = "acknowledged"
               var24[5] = this.getAcknowledged()
               var24[6] = "committed"
               var24[7] = gate.getCommitted()
               var24[8] = "radius"
               var24[9] = radius
               var24[10] = "desired_chunks"
               var24[11] = desired.size()
               var24[12] = "received_chunks"
               var24[13] = terrain.size()
               var24[14] = "refresh_pending_chunks"
               var24[15] = pendingUpdates.size()
               var24[16] = "mesh_ready_chunks"
               val var25: java.lang.Iterable = var22 as java.lang.Iterable
               val var35: Int
               if (var22 as java.lang.Iterable is java.util.Collection && ((var22 as java.lang.Iterable) as java.util.Collection).isEmpty()) {
                  var35 = 0
               } else {
                  val var28: Int = 0

                  for (Object element$ivx : var25) {
                     val it: java.lang.Long = `element$ivx` as java.lang.Long
                     if (FarTerrainMeshes.ready(it)) {
                        if (++var28 < 0) {
                           CollectionsKt.throwCountOverflow()
                        }
                     }
                  }

                  var35 = var28
               }

               var24[17] = var35
               var24[18] = "mesh_pending_sections"
               var24[19] = FarTerrainMeshes.pendingSections()
               var24[20] = "mesh_bytes"
               var24[21] = FarTerrainMeshes.allocatedBytes()
               var24[22] = "mesh_budget_blocked"
               var24[23] = FarTerrainMeshes.budgetBlockedSections()
               var24[24] = "mesh_failed_sections"
               var24[25] = FarTerrainMeshes.failedSections()
               var24[26] = "plan_age"
               var24[27] = gate.age(ticks)
               var24[28] = "ready"
               var24[29] = ready()
               var24[30] = "voxy"
               var24[31] = FarTerrainVoxy.INSTANCE.status()
               EliteDiagnostics.recordClient(var34, "far_terrain", "CLIENT_STATE", var24)
            }

            if (this.getRevision() >= 0L && (this.getAcknowledged() != this.getRevision() || !(var22 == lastAcked)) && ticks % 5L == 0L) {
               gate.acknowledge()
               lastAcked = var22 as MutableSet<java.lang.Long>
               var10000 = NetworkRegistry.PACKET_HANDLER
               val var37: java.lang.String = token
               val var38: java.lang.String = level.dimension().location().toString()
               var10000.sendToServer(FarTerrainAck(var37, var38, this.getRevision(), CollectionsKt.toList(var22 as java.lang.Iterable)))
            }
         }
      }
   }

   public fun plan(message: FarTerrainPlan) {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 != null) {
         val requested: LongLinkedOpenHashSet = LongLinkedOpenHashSet(message.getChunks())
         if (enabled
            && message.getToken() == token
            && message.getDimension() == var10000.dimension().location().toString()
            && message.getRevision() >= this.getRevision()) {
            val removed: Int = message.getRadius()
            if (160 <= removed
               && removed < 2561
               && message.getChunks().isEmpty()
               && message.getInvalidated().isEmpty()
               && requested.size() == message.getChunks().size()
               && requested.containsAll(message.getInvalidated())) {
               if (!gate.plan(message.getRevision(), ticks)) {
                  return
               }

               radius = message.getRadius()
               EliteDiagnostics.recordClient(
                  var10000.getGameTime(),
                  "far_terrain",
                  "PLAN_RECEIVED",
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
               )
               desired = requested as MutableSet<java.lang.Long>
               val `$this$forEach$iv`: java.lang.Iterable = terrain.keySet()
               val `element$iv`: java.util.Collection = ArrayList()

               for (Object element$iv$iv : $this$filter$iv) {
                  if (!desired.contains((var11 as java.lang.Number).longValue())) {
                     `element$iv`.add(var11)
                  }
               }

               for (Object element$ivx : $this$filter$iv) {
                  val var20: Long = (`element$ivx` as java.lang.Number).longValue()
                  terrain.remove(var20)
                  FarTerrainMeshes.invalidate(var20)
               }

               pendingUpdates.retainAll(desired)
               pendingUpdates.addAll(message.getInvalidated())
               return
            }
         }
      }
   }

   public fun receive(message: FarTerrainChunk) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.AssignmentExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.initExprents(IfStatement.java:276)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:189)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:148)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc_w "message"
      // 004: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 007: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 00a: getfield net/minecraft/client/Minecraft.level Lnet/minecraft/client/multiplayer/ClientLevel
      // 00d: dup
      // 00e: ifnonnull 013
      // 011: pop
      // 012: return
      // 013: astore 2
      // 014: getstatic com/atsuishio/superbwarfare/client/FarTerrainClient.enabled Z
      // 017: ifeq 064
      // 01a: aload 1
      // 01b: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getToken ()Ljava/lang/String
      // 01e: getstatic com/atsuishio/superbwarfare/client/FarTerrainClient.token Ljava/lang/String
      // 021: invokestatic kotlin/jvm/internal/Intrinsics.areEqual (Ljava/lang/Object;Ljava/lang/Object;)Z
      // 024: ifeq 064
      // 027: aload 1
      // 028: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getDimension ()Ljava/lang/String
      // 02b: aload 2
      // 02c: invokevirtual net/minecraft/client/multiplayer/ClientLevel.dimension ()Lnet/minecraft/resources/ResourceKey
      // 02f: invokevirtual net/minecraft/resources/ResourceKey.location ()Lnet/minecraft/resources/ResourceLocation
      // 032: invokevirtual net/minecraft/resources/ResourceLocation.toString ()Ljava/lang/String
      // 035: invokestatic kotlin/jvm/internal/Intrinsics.areEqual (Ljava/lang/Object;Ljava/lang/Object;)Z
      // 038: ifeq 064
      // 03b: aload 1
      // 03c: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getRevision ()J
      // 03f: aload 0
      // 040: invokespecial com/atsuishio/superbwarfare/client/FarTerrainClient.getRevision ()J
      // 043: lcmp
      // 044: ifne 064
      // 047: getstatic com/atsuishio/superbwarfare/client/FarTerrainClient.desired Ljava/util/Set
      // 04a: aload 1
      // 04b: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getChunk ()J
      // 04e: invokestatic java/lang/Long.valueOf (J)Ljava/lang/Long
      // 051: invokeinterface java/util/Set.contains (Ljava/lang/Object;)Z 2
      // 056: ifeq 064
      // 059: aload 1
      // 05a: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getData ()[B
      // 05d: arraylength
      // 05e: ldc_w 1044480
      // 061: if_icmple 065
      // 064: return
      // 065: new net/minecraft/network/FriendlyByteBuf
      // 068: dup
      // 069: aload 1
      // 06a: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getData ()[B
      // 06d: invokestatic io/netty/buffer/Unpooled.wrappedBuffer ([B)Lio/netty/buffer/ByteBuf
      // 070: invokespecial net/minecraft/network/FriendlyByteBuf.<init> (Lio/netty/buffer/ByteBuf;)V
      // 073: astore 3
      // 074: nop
      // 075: new net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket
      // 078: dup
      // 079: aload 3
      // 07a: invokespecial net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.<init> (Lnet/minecraft/network/FriendlyByteBuf;)V
      // 07d: astore 4
      // 07f: aload 3
      // 080: invokevirtual net/minecraft/network/FriendlyByteBuf.readableBytes ()I
      // 083: ifne 09f
      // 086: aload 4
      // 088: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getX ()I
      // 08b: aload 4
      // 08d: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getZ ()I
      // 090: invokestatic net/minecraft/world/level/ChunkPos.asLong (II)J
      // 093: aload 1
      // 094: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getChunk ()J
      // 097: lcmp
      // 098: ifne 09f
      // 09b: bipush 1
      // 09c: goto 0a0
      // 09f: bipush 0
      // 0a0: ifne 0b8
      // 0a3: bipush 0
      // 0a4: istore 6
      // 0a6: ldc_w "Mismatched far terrain chunk"
      // 0a9: astore 6
      // 0ab: new java/lang/IllegalArgumentException
      // 0ae: dup
      // 0af: aload 6
      // 0b1: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 0b4: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 0b7: athrow
      // 0b8: new net/minecraft/world/level/chunk/LevelChunk
      // 0bb: dup
      // 0bc: aload 2
      // 0bd: checkcast net/minecraft/world/level/Level
      // 0c0: new net/minecraft/world/level/ChunkPos
      // 0c3: dup
      // 0c4: aload 4
      // 0c6: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getX ()I
      // 0c9: aload 4
      // 0cb: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getZ ()I
      // 0ce: invokespecial net/minecraft/world/level/ChunkPos.<init> (II)V
      // 0d1: invokespecial net/minecraft/world/level/chunk/LevelChunk.<init> (Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/ChunkPos;)V
      // 0d4: astore 5
      // 0d6: aload 4
      // 0d8: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getChunkData ()Lnet/minecraft/network/protocol/game/ClientboundLevelChunkPacketData
      // 0db: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkPacketData.getReadBuffer ()Lnet/minecraft/network/FriendlyByteBuf
      // 0de: astore 6
      // 0e0: nop
      // 0e1: aload 5
      // 0e3: aload 6
      // 0e5: aload 4
      // 0e7: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getChunkData ()Lnet/minecraft/network/protocol/game/ClientboundLevelChunkPacketData
      // 0ea: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkPacketData.getHeightmaps ()Lnet/minecraft/nbt/CompoundTag
      // 0ed: aload 4
      // 0ef: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getChunkData ()Lnet/minecraft/network/protocol/game/ClientboundLevelChunkPacketData
      // 0f2: aload 4
      // 0f4: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getX ()I
      // 0f7: aload 4
      // 0f9: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getZ ()I
      // 0fc: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkPacketData.getBlockEntitiesTagsConsumer (II)Ljava/util/function/Consumer
      // 0ff: invokevirtual net/minecraft/world/level/chunk/LevelChunk.replaceWithPacketData (Lnet/minecraft/network/FriendlyByteBuf;Lnet/minecraft/nbt/CompoundTag;Ljava/util/function/Consumer;)V
      // 102: aload 6
      // 104: invokevirtual net/minecraft/network/FriendlyByteBuf.release ()Z
      // 107: pop
      // 108: goto 116
      // 10b: astore 7
      // 10d: aload 6
      // 10f: invokevirtual net/minecraft/network/FriendlyByteBuf.release ()Z
      // 112: pop
      // 113: aload 7
      // 115: athrow
      // 116: aload 4
      // 118: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getLightData ()Lnet/minecraft/network/protocol/game/ClientboundLightUpdatePacketData
      // 11b: astore 7
      // 11d: new com/atsuishio/superbwarfare/client/FarTerrainClient$Terrain
      // 120: dup
      // 121: aload 5
      // 123: aload 2
      // 124: aload 7
      // 126: invokevirtual net/minecraft/network/protocol/game/ClientboundLightUpdatePacketData.getSkyYMask ()Ljava/util/BitSet
      // 129: dup
      // 12a: ldc_w "getSkyYMask(...)"
      // 12d: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 130: aload 7
      // 132: invokevirtual net/minecraft/network/protocol/game/ClientboundLightUpdatePacketData.getEmptySkyYMask ()Ljava/util/BitSet
      // 135: dup
      // 136: ldc_w "getEmptySkyYMask(...)"
      // 139: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 13c: aload 7
      // 13e: invokevirtual net/minecraft/network/protocol/game/ClientboundLightUpdatePacketData.getSkyUpdates ()Ljava/util/List
      // 141: dup
      // 142: ldc_w "getSkyUpdates(...)"
      // 145: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 148: invokestatic com/atsuishio/superbwarfare/client/FarTerrainClient.receive$lights (Lnet/minecraft/client/multiplayer/ClientLevel;Ljava/util/BitSet;Ljava/util/BitSet;Ljava/util/List;)Ljava/util/Map
      // 14b: aload 2
      // 14c: aload 7
      // 14e: invokevirtual net/minecraft/network/protocol/game/ClientboundLightUpdatePacketData.getBlockYMask ()Ljava/util/BitSet
      // 151: dup
      // 152: ldc_w "getBlockYMask(...)"
      // 155: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 158: aload 7
      // 15a: invokevirtual net/minecraft/network/protocol/game/ClientboundLightUpdatePacketData.getEmptyBlockYMask ()Ljava/util/BitSet
      // 15d: dup
      // 15e: ldc_w "getEmptyBlockYMask(...)"
      // 161: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 164: aload 7
      // 166: invokevirtual net/minecraft/network/protocol/game/ClientboundLightUpdatePacketData.getBlockUpdates ()Ljava/util/List
      // 169: dup
      // 16a: ldc_w "getBlockUpdates(...)"
      // 16d: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 170: invokestatic com/atsuishio/superbwarfare/client/FarTerrainClient.receive$lights (Lnet/minecraft/client/multiplayer/ClientLevel;Ljava/util/BitSet;Ljava/util/BitSet;Ljava/util/List;)Ljava/util/Map
      // 173: invokespecial com/atsuishio/superbwarfare/client/FarTerrainClient$Terrain.<init> (Lnet/minecraft/world/level/chunk/LevelChunk;Ljava/util/Map;Ljava/util/Map;)V
      // 176: astore 8
      // 178: getstatic com/atsuishio/superbwarfare/client/FarTerrainClient.terrain Ljava/util/Map
      // 17b: aload 1
      // 17c: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getChunk ()J
      // 17f: invokestatic java/lang/Long.valueOf (J)Ljava/lang/Long
      // 182: aload 8
      // 184: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 189: checkcast com/atsuishio/superbwarfare/client/FarTerrainClient$Terrain
      // 18c: astore 9
      // 18e: getstatic com/atsuishio/superbwarfare/client/FarTerrainClient.pendingUpdates Lit/unimi/dsi/fastutil/longs/LongOpenHashSet
      // 191: aload 1
      // 192: invokevirtual com/atsuishio/superbwarfare/network/message/receive/FarTerrainChunk.getChunk ()J
      // 195: invokevirtual it/unimi/dsi/fastutil/longs/LongOpenHashSet.remove (J)Z
      // 198: pop
      // 199: aload 9
      // 19b: ifnull 261
      // 19e: aload 0
      // 19f: aload 9
      // 1a1: invokevirtual com/atsuishio/superbwarfare/client/FarTerrainClient$Terrain.getSky ()Ljava/util/Map
      // 1a4: aload 8
      // 1a6: invokevirtual com/atsuishio/superbwarfare/client/FarTerrainClient$Terrain.getSky ()Ljava/util/Map
      // 1a9: invokespecial com/atsuishio/superbwarfare/client/FarTerrainClient.sameLights (Ljava/util/Map;Ljava/util/Map;)Z
      // 1ac: ifeq 1c0
      // 1af: aload 0
      // 1b0: aload 9
      // 1b2: invokevirtual com/atsuishio/superbwarfare/client/FarTerrainClient$Terrain.getBlock ()Ljava/util/Map
      // 1b5: aload 8
      // 1b7: invokevirtual com/atsuishio/superbwarfare/client/FarTerrainClient$Terrain.getBlock ()Ljava/util/Map
      // 1ba: invokespecial com/atsuishio/superbwarfare/client/FarTerrainClient.sameLights (Ljava/util/Map;Ljava/util/Map;)Z
      // 1bd: ifne 1c4
      // 1c0: bipush 1
      // 1c1: goto 1c5
      // 1c4: bipush 0
      // 1c5: istore 10
      // 1c7: bipush 0
      // 1c8: istore 11
      // 1ca: aload 5
      // 1cc: invokevirtual net/minecraft/world/level/chunk/LevelChunk.getSections ()[Lnet/minecraft/world/level/chunk/LevelChunkSection
      // 1cf: arraylength
      // 1d0: istore 12
      // 1d2: iload 11
      // 1d4: iload 12
      // 1d6: if_icmpge 261
      // 1d9: iload 10
      // 1db: ifne 206
      // 1de: aload 0
      // 1df: aload 9
      // 1e1: invokevirtual com/atsuishio/superbwarfare/client/FarTerrainClient$Terrain.getChunk ()Lnet/minecraft/world/level/chunk/LevelChunk
      // 1e4: invokevirtual net/minecraft/world/level/chunk/LevelChunk.getSections ()[Lnet/minecraft/world/level/chunk/LevelChunkSection
      // 1e7: iload 11
      // 1e9: aaload
      // 1ea: dup
      // 1eb: ldc_w "get(...)"
      // 1ee: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 1f1: aload 5
      // 1f3: invokevirtual net/minecraft/world/level/chunk/LevelChunk.getSections ()[Lnet/minecraft/world/level/chunk/LevelChunkSection
      // 1f6: iload 11
      // 1f8: aaload
      // 1f9: dup
      // 1fa: ldc_w "get(...)"
      // 1fd: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 200: invokespecial com/atsuishio/superbwarfare/client/FarTerrainClient.sameSection (Lnet/minecraft/world/level/chunk/LevelChunkSection;Lnet/minecraft/world/level/chunk/LevelChunkSection;)Z
      // 203: ifne 25b
      // 206: aload 5
      // 208: invokevirtual net/minecraft/world/level/chunk/LevelChunk.getMinSection ()I
      // 20b: iload 11
      // 20d: iadd
      // 20e: istore 13
      // 210: bipush -1
      // 211: istore 14
      // 213: iload 14
      // 215: bipush 2
      // 216: if_icmpge 25b
      // 219: bipush -1
      // 21a: istore 15
      // 21c: iload 15
      // 21e: bipush 2
      // 21f: if_icmpge 255
      // 222: bipush -1
      // 223: istore 16
      // 225: iload 16
      // 227: bipush 2
      // 228: if_icmpge 24f
      // 22b: getstatic com/atsuishio/superbwarfare/api/vehicle/render/FarTerrainPolicy.INSTANCE Lcom/atsuishio/superbwarfare/api/vehicle/render/FarTerrainPolicy
      // 22e: aload 4
      // 230: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getX ()I
      // 233: iload 14
      // 235: iadd
      // 236: aload 4
      // 238: invokevirtual net/minecraft/network/protocol/game/ClientboundLevelChunkWithLightPacket.getZ ()I
      // 23b: iload 15
      // 23d: iadd
      // 23e: invokevirtual com/atsuishio/superbwarfare/api/vehicle/render/FarTerrainPolicy.key (II)J
      // 241: iload 13
      // 243: iload 16
      // 245: iadd
      // 246: invokestatic com/atsuishio/superbwarfare/client/renderer/FarTerrainMeshes.refresh (JI)V
      // 249: iinc 16 1
      // 24c: goto 225
      // 24f: iinc 15 1
      // 252: goto 21c
      // 255: iinc 14 1
      // 258: goto 213
      // 25b: iinc 11 1
      // 25e: goto 1d2
      // 261: getstatic com/atsuishio/superbwarfare/compat/voxy/FarTerrainVoxy.INSTANCE Lcom/atsuishio/superbwarfare/compat/voxy/FarTerrainVoxy
      // 264: aload 8
      // 266: invokevirtual com/atsuishio/superbwarfare/compat/voxy/FarTerrainVoxy.ingest (Lcom/atsuishio/superbwarfare/client/FarTerrainClient$Terrain;)V
      // 269: aload 3
      // 26a: invokevirtual net/minecraft/network/FriendlyByteBuf.release ()Z
      // 26d: pop
      // 26e: goto 27b
      // 271: astore 4
      // 273: aload 3
      // 274: invokevirtual net/minecraft/network/FriendlyByteBuf.release ()Z
      // 277: pop
      // 278: aload 4
      // 27a: athrow
      // 27b: return
   }

   private fun sameLights(a: Map<Int, DataLayer>, b: Map<Int, DataLayer>): Boolean {
      if (a.keySet() == b.keySet()) {
         var var10000: Boolean
         if (a.isEmpty()) {
            var10000 = true
         } else {
            val var5: java.util.Iterator = a.entrySet().iterator()

            while (true) {
               if (!var5.hasNext()) {
                  var10000 = true
                  break
               }

               val `element$iv`: Entry = var5.next() as Entry
               if (!Arrays.equals(
                  (`element$iv`.getValue() as DataLayer).getData(),
                  (MapsKt.getValue(b, (`element$iv`.getKey() as java.lang.Number).intValue()) as DataLayer).getData()
               )) {
                  var10000 = false
                  break
               }
            }
         }

         if (var10000) {
            return true
         }
      }

      return false
   }

   private fun sameSection(a: LevelChunkSection, b: LevelChunkSection): Boolean {
      label15: {
         val first: FriendlyByteBuf = FriendlyByteBuf(Unpooled.buffer())
         val second: FriendlyByteBuf = FriendlyByteBuf(Unpooled.buffer())

         try {
            a.write(first)
            b.write(second)
            val var5: Boolean = ByteBufUtil.equals(first as ByteBuf, second as ByteBuf)
         } catch (var7: java.lang.Throwable) {
            first.release()
            second.release()
         }

         first.release()
         second.release()
      }
   }

   public fun acceptFrame(frameToken: String, frameRevision: Long): Boolean {
      return enabled && frameToken == token && gate.acceptFrame(frameRevision, ticks)
   }

   public fun frameCommitted(frameRevision: Long) {
      gate.commit(frameRevision)
   }

   @JvmStatic
   public fun ready(): Boolean {
      return enabled && gate.ready(ticks)
   }

   @JvmStatic
   public fun radius(): Int {
      return if (enabled) radius else 0
   }

   @JvmStatic
   public fun renderRadius(): Int {
      if (!enabled) {
         return 0
      } else {
         val camera: Vec3 = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
         val store: FarVehicleStore = FarVehicleClient.INSTANCE.getStore()
         if (radiusMemo != Integer.MIN_VALUE
            && camera.x == radiusMemoX
            && camera.y == radiusMemoY
            && camera.z == radiusMemoZ
            && store === radiusMemoStore
            && store.getRevision() == radiusMemoRevision
            && radius == radiusMemoBase) {
            return radiusMemo
         } else {
            val var5: java.util.Iterator = store.values().iterator()
            val var10000: java.lang.Double
            if (!var5.hasNext()) {
               var10000 = null
            } else {
               var var8: Double = Math.sqrt((var5.next() as FarVehicleStore.Entry).getCurrent().distanceSquared(camera.x, camera.y, camera.z)) + 64.0

               while (var5.hasNext()) {
                  var8 = Math.max(var8, Math.sqrt((var5.next() as FarVehicleStore.Entry).getCurrent().distanceSquared(camera.x, camera.y, camera.z)) + 64.0)
               }

               var10000 = var8
            }

            val result: Int = Math.max(radius, Math.max(16384, Math.ceil(var10000 ?: 0.0).toInt()))
            radiusMemo = result
            radiusMemoX = camera.x
            radiusMemoY = camera.y
            radiusMemoZ = camera.z
            radiusMemoRevision = store.getRevision()
            radiusMemoBase = radius
            radiusMemoStore = store
            return result
         }
      }
   }

   @JvmStatic
   public fun chunks(): Collection<com.atsuishio.superbwarfare.client.FarTerrainClient.Terrain> {
      return terrain.values()
   }

   @JvmStatic
   public fun contains(key: Long): Boolean {
      return terrain.containsKey(key)
   }

   @JvmStatic
   public fun allReceived(): Boolean {
      return terrain.keySet().containsAll(desired)
   }

   public fun sections(camera: Vec3, box: AABB): Set<Section> {
      return coverageCache.get(camera, box, this.getMinSection(), this.getMaxSection()).getSections()
   }

   public fun covers(px: Double, pz: Double, box: AABB): Boolean {
      return covers$default(this, Vec3(px, Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y, pz), box, null, 4, null)
   }

   @JvmOverloads
   public fun covers(camera: Vec3, box: AABB, prepared: Set<Section>? = null): Boolean {
      if (!ready()) {
         return false
      } else {
         val coverage: FarTerrainVisibility.Coverage = coverageCache.get(camera, box, this.getMinSection(), this.getMaxSection())
         if (coverage.getChunks().size() <= 2048) {
            var `$this$all$iv`: java.lang.Iterable = coverage.getChunks()
            var var10000: Boolean
            if (`$this$all$iv` is java.util.Collection && (`$this$all$iv` as java.util.Collection).isEmpty()) {
               var10000 = true
            } else {
               val var7: java.util.Iterator = `$this$all$iv`.iterator()

               while (true) {
                  if (!var7.hasNext()) {
                     var10000 = true
                     break
                  }

                  val it: Long = (var7.next() as java.lang.Number).longValue()
                  if (!desired.contains(it) || !terrain.containsKey(it)) {
                     var10000 = false
                     break
                  }
               }
            }

            if (var10000) {
               var var17: java.util.Set = prepared
               if (prepared == null) {
                  var17 = coverage.getSections()
               }

               `$this$all$iv` = var17
               if (var17 is java.util.Collection && (var17 as java.util.Collection).isEmpty()) {
                  var10000 = true
               } else {
                  val var14: java.util.Iterator = `$this$all$iv`.iterator()

                  while (true) {
                     if (!var14.hasNext()) {
                        var10000 = true
                        break
                     }

                     if (!FarTerrainMeshes.ready(var14.next() as FarTerrainVisibility.Section)) {
                        var10000 = false
                        break
                     }
                  }
               }

               if (var10000) {
                  return true
               }
            }
         }

         return false
      }
   }

   @JvmStatic
   public fun terrain(key: Long): com.atsuishio.superbwarfare.client.FarTerrainClient.Terrain? {
      return terrain.get(key)
   }

   @JvmStatic
   public fun deferNative(vehicle: VehicleEntity): Boolean {
      if (FarVehicleClient.INSTANCE.shouldUseRenderCopy(vehicle)) {
         return true
      } else {
         val mc: Minecraft = Minecraft.getInstance()
         val camera: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
         val dx: Double = vehicle.getX() - camera.x
         val dz: Double = vehicle.getZ() - camera.z
         val box: AABB = vehicle.getBoundingBox()
         val var10000: FarTerrainPolicy = FarTerrainPolicy.INSTANCE
         val var10001: Double = dx * dx + dz * dz
         val var10002: Int = mc.options.getEffectiveRenderDistance()
         val var10003: Double = Math.max(box.getXsize(), box.getZsize()) / 2.0
         val var10004: Any = FarVehicleRenderConfig.ENABLED.get()
         return var10000.deferNative(
            var10001, var10002, var10003, var10004 as java.lang.Boolean, mc.player != null && vehicle.hasPassenger(mc.player as Entity)
         )
      }
   }

   public open fun getHeight(): Int {
      val var10000: ClientLevel = Minecraft.getInstance().level
      return if (var10000 != null) var10000.getHeight() else 384
   }

   public open fun getMinBuildHeight(): Int {
      val var10000: ClientLevel = Minecraft.getInstance().level
      return if (var10000 != null) var10000.getMinBuildHeight() else -64
   }

   public open fun getBlockEntity(pos: BlockPos): BlockEntity? {
      val record: FarTerrainClient.Terrain = terrain.get(ChunkPos.asLong(pos))
      val var10000: BlockEntity
      if (record != null) {
         var10000 = record.getChunk().getBlockEntities().get(pos) as BlockEntity
      } else {
         val var3: ClientLevel = Minecraft.getInstance().level
         var10000 = if (var3 != null) var3.getBlockEntity(pos) else null
      }

      return var10000
   }

   public open fun getBlockState(pos: BlockPos): BlockState {
      val var10000: FarTerrainClient.Terrain = terrain.get(ChunkPos.asLong(pos))
      if (var10000 != null) {
         val var2: LevelChunk = var10000.getChunk()
         if (var2 != null) {
            val var3: BlockState = var2.getBlockState(pos)
            if (var3 != null) {
               return var3
            }
         }
      }

      val var4: ClientLevel = Minecraft.getInstance().level
      var var5: BlockState = if (var4 != null) var4.getBlockState(pos) else null
      if (var5 == null) {
         var5 = Blocks.AIR.defaultBlockState()
      }

      return var5
   }

   public open fun getFluidState(pos: BlockPos): FluidState {
      val var10000: FluidState = this.getBlockState(pos).getFluidState()
      return var10000
   }

   public open fun getShade(direction: Direction, shade: Boolean): Float {
      val var10000: ClientLevel = Minecraft.getInstance().level
      return var10000.getShade(direction, shade)
   }

   public open fun getLightEngine(): LevelLightEngine {
      val var10000: ClientLevel = Minecraft.getInstance().level
      val var1: LevelLightEngine = var10000.getLightEngine()
      return var1
   }

   @JvmStatic
   public fun lightOverride(layer: LightLayer, pos: BlockPos): Int? {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 == null) {
         return null
      } else {
         return if (ready() && var10000.getChunkSource().getChunkNow(pos.getX() shr 4, pos.getZ() shr 4) == null)
            FarVehicleLighting.INSTANCE.unloaded(layer === LightLayer.SKY, var10000.dimensionType().hasSkyLight(), pos.getY(), var10000.getMinBuildHeight())
            else
            null
      }
   }

   public open fun getBrightness(layer: LightLayer, pos: BlockPos): Int {
      val var10000: FarTerrainClient.Terrain = terrain.get(ChunkPos.asLong(pos))
      if (var10000 == null) {
         val var7: Int = lightOverride(layer, pos)
         val var8: Int
         if (var7 != null) {
            var8 = var7
         } else {
            val var9: ClientLevel = Minecraft.getInstance().level
            var8 = var9.getBrightness(layer, pos)
         }

         return var8
      } else {
         val section: Int = pos.getY() shr 4
         if (layer === LightLayer.BLOCK) {
            val var6: DataLayer = var10000.getBlock().get(section)
            return if (var6 != null) var6.get(pos.getX() and 15, pos.getY() and 15, pos.getZ() and 15) else 0
         } else {
            val var5: FarTerrainLight = FarTerrainLight.INSTANCE
            val var10001: ClientLevel = Minecraft.getInstance().level
            if (var10001 != null) {
               val var10: DimensionType = var10001.dimensionType()
               if (var10 != null) {
                  return var5.sky(var10.hasSkyLight(), var10000.getSky(), pos)
               }
            }

            return var5.sky(false, var10000.getSky(), pos)
         }
      }
   }

   public open fun getRawBrightness(pos: BlockPos, darken: Int): Int {
      return Math.max(this.getBrightness(LightLayer.BLOCK, pos), this.getBrightness(LightLayer.SKY, pos) - darken)
   }

   public open fun getBlockTint(pos: BlockPos, resolver: ColorResolver): Int {
      val var10000: FarTerrainClient.Terrain = terrain.get(ChunkPos.asLong(pos))
      if (var10000 != null) {
         val var4: LevelChunk = var10000.getChunk()
         if (var4 != null) {
            return resolver.getColor(
               var4.getNoiseBiome(pos.getX() shr 2, pos.getY() shr 2, pos.getZ() shr 2).value() as Biome, pos.getX().toDouble(), pos.getZ().toDouble()
            )
         }
      }

      val var5: ClientLevel = Minecraft.getInstance().level
      return var5.getBlockTint(pos, resolver)
   }

   @JvmOverloads
   fun covers(camera: Vec3, box: AABB): Boolean {
      return covers$default(this, camera, box, null, 4, null)
   }

   @JvmStatic
   fun `receive$lights`(level: ClientLevel, mask: BitSet, empty: BitSet, updates: MutableList<ByteArray>): MutableMap<Int, DataLayer> {
      val result: HashMap = HashMap()
      var index: Int = 0
      val min: Int = level.getMinSection() - 1
      if (mask.length() > level.getSectionsCount() + 2 || empty.length() > level.getSectionsCount() + 2) {
         throw IllegalArgumentException("Failed requirement.".toString())
      } else {
         var bit: Int = 0

         for (int var8 = level.getSectionsCount() + 2; bit < var8; bit++) {
            if (mask.get(bit)) {
               if (index >= updates.size() || (updates.get(index) as ByteArray).length != 2048) {
                  throw IllegalArgumentException("Failed requirement.".toString())
               }

               result.put(min + bit, DataLayer(updates.get(index++) as ByteArray))
            } else if (empty.get(bit)) {
               result.put(min + bit, DataLayer())
            }
         }

         if (index != updates.size()) {
            throw IllegalArgumentException("Failed requirement.".toString())
         } else {
            return result
         }
      }
   }

   @JvmStatic
   fun {
      val var10000: java.lang.String = UUID.randomUUID().toString()
      token = var10000
   }

   public data class Terrain(chunk: LevelChunk, sky: Map<Int, DataLayer>, block: Map<Int, DataLayer>) {
      public final val chunk: LevelChunk
      public final val sky: Map<Int, DataLayer>
      public final val block: Map<Int, DataLayer>

      init {
         this.chunk = chunk
         this.sky = sky
         this.block = block
      }

      public operator fun component1(): LevelChunk {
         return this.chunk
      }

      public operator fun component2(): Map<Int, DataLayer> {
         return this.sky
      }

      public operator fun component3(): Map<Int, DataLayer> {
         return this.block
      }

      public fun copy(chunk: LevelChunk = this.chunk, sky: Map<Int, DataLayer> = this.sky, block: Map<Int, DataLayer> = this.block): com.atsuishio.superbwarfare.client.FarTerrainClient.Terrain {
         return FarTerrainClient.Terrain(chunk, sky, block)
      }

      public override fun toString(): String {
         return "Terrain(chunk=${this.chunk}, sky=${this.sky}, block=${this.block})"
      }

      public override fun hashCode(): Int {
         return (this.chunk.hashCode() * 31 + this.sky.hashCode()) * 31 + this.block.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is FarTerrainClient.Terrain) {
            return false
         } else {
            val var2: FarTerrainClient.Terrain = other as FarTerrainClient.Terrain
            if (!(this.chunk == (other as FarTerrainClient.Terrain).chunk)) {
               return false
            } else if (!(this.sky == var2.sky)) {
               return false
            } else {
               return this.block == var2.block
            }
         }
      }
   }
}
