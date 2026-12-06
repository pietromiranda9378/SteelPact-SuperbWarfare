package com.atsuishio.superbwarfare.diagnostics;

import com.atsuishio.superbwarfare.api.diagnostics.DebugFeaturePolicy;
import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleIndex;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.nio.file.Files;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class FarTerrainTestScenario {
   @NotNull
   public static final FarTerrainTestScenario INSTANCE = new FarTerrainTestScenario();
   private static final int X = 4096;
   private static final int Z = 4096;
   private static final int Y = 100;
   private static final int DISTANCE = 160;
   private static final UUID identity;

   private FarTerrainTestScenario() {
   }

   private final FarTerrainTestScenario.Fixture fixture(ServerLevel level) {
      return (FarTerrainTestScenario.Fixture)level.getDataStorage()
         .computeIfAbsent(FarTerrainTestScenario.Fixture.Companion::load, FarTerrainTestScenario.Fixture::new, "sbw_far_test");
   }

   private final boolean allowed(ServerPlayer player) {
      MinecraftServer server = player.server;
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
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                       "sbw_far_test"
                                    )
                                    .requires(FarTerrainTestScenario::register$lambda$0))
                                 .then(
                                    Commands.literal("prepare")
                                       .then(
                                          Commands.argument("entity", (ArgumentType)ResourceLocationArgument.id())
                                             .executes(FarTerrainTestScenario::register$lambda$1)
                                       )
                                 ))
                              .then(Commands.literal("observe").executes(FarTerrainTestScenario::register$lambda$2)))
                           .then(Commands.literal("away").executes(FarTerrainTestScenario::register$lambda$3)))
                        .then(Commands.literal("wall").executes(FarTerrainTestScenario::register$lambda$4)))
                     .then(Commands.literal("reveal").executes(FarTerrainTestScenario::register$lambda$5)))
                  .then(Commands.literal("status").executes(FarTerrainTestScenario::register$lambda$6)))
               .then(Commands.literal("cleanup").executes(FarTerrainTestScenario::register$lambda$7))
         );
   }

   private final int prepare(ServerPlayer player, EntityType<?> type) {
      ServerLevel level = player.serverLevel();
      Entity state = type.create((Level)level);
      VehicleEntity var10000 = state instanceof VehicleEntity ? (VehicleEntity)state : null;
      if ((state instanceof VehicleEntity ? (VehicleEntity)state : null) == null) {
         return 0;
      } else {
         VehicleEntity near = var10000;
         Entity var7 = type.create((Level)level);
         var10000 = var7 instanceof VehicleEntity ? (VehicleEntity)var7 : null;
         if ((var7 instanceof VehicleEntity ? (VehicleEntity)var7 : null) == null) {
            return 0;
         } else {
            VehicleEntity outside = var10000;
            Intrinsics.checkNotNull(level);
            FarTerrainTestScenario.Fixture statex = this.fixture(level);
            if (statex.getNear() == null && statex.getOutside() == null) {
               Pair[] var8 = new Pair[]{TuplesKt.to(near, 160), TuplesKt.to(outside, 256)};

               for (Pair var16 : CollectionsKt.listOf(var8)) {
                  VehicleEntity entity = (VehicleEntity)var16.component1();
                  int distance = ((Number)var16.component2()).intValue();
                  level.getChunk(256, 4096 + distance >> 4);

                  for (int x = 4088; x < 4105; x++) {
                     int z = 4096 + distance - 8;
                     int var13 = 4096 + distance + 8;
                     if (z <= var13) {
                        while (true) {
                           level.setBlock(new BlockPos(x, 99, z), Blocks.STONE.defaultBlockState(), 3);
                           if (z == var13) {
                              break;
                           }

                           z++;
                        }
                     }
                  }

                  entity.moveTo(4096.5, 100.0, 4096 + distance + 0.5, 0.0F, 0.0F);
                  entity.setNoGravity(true);
                  entity.addTag("sbw_far_test");
                  if (!level.addFreshEntity(entity)) {
                     String var17 = "Check failed.";
                     throw new IllegalStateException(var17.toString());
                  }

                  UUID var19 = entity.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var19, "getUUID(...)");
                  EliteDiagnostics.includeServerEntity(var19);
               }

               statex.setNear(near.getUUID());
               statex.setOutside(outside.getUUID());
               statex.setDirty();
               this.observe(player, false);
               player.sendSystemMessage(
                  (Component)Component.literal(
                     "FAR_FIXTURE near="
                        + near.getUUID()
                        + " outside="
                        + outside.getUUID()
                        + " origin=4096,100,4096 target_distance=160; set client/server view distance to4 for radius192"
                  )
               );
               return 1;
            } else {
               return 0;
            }
         }
      }
   }

   private final void observe(ServerPlayer player, boolean away) {
      player.getAbilities().flying = true;
      player.onUpdateAbilities();
      player.teleportTo(player.serverLevel(), 4096.5, 102.0, 4096 + (away ? -512.0 : 0.5), 0.0F, 0.0F);
   }

   private final int run(ServerPlayer player, String operation) {
      if (!this.allowed(player)) {
         return 0;
      } else {
         ServerLevel level;
         FarTerrainTestScenario.Fixture state;
         label165: {
            level = player.serverLevel();
            Intrinsics.checkNotNull(level);
            state = this.fixture(level);
            switch (operation.hashCode()) {
               case -1651322596:
                  if (operation.equals("observe")) {
                     this.observe(player, false);
                  }
                  break label165;
               case -934352947:
                  if (!operation.equals("reveal")) {
                     break label165;
                  }
                  break;
               case 3007214:
                  if (operation.equals("away")) {
                     this.observe(player, true);
                  }
                  break label165;
               case 3641802:
                  if (!operation.equals("wall")) {
                     break label165;
                  }
                  break;
               case 856774308:
                  if (operation.equals("cleanup")) {
                     Pair[] status = new Pair[]{TuplesKt.to(state.getNear(), 160), TuplesKt.to(state.getOutside(), 256)};
                     List fixtures = CollectionsKt.listOf(status);
                     Iterable $this$forEach$iv = fixtures;
                     int $i$f$forEach = 0;

                     for (Object element$iv : $this$forEach$iv) {
                        Pair distance = (Pair)element$iv;
                        int $i$a$_forEach_FarTerrainTestScenario$run$1 = 0;
                        int distancex = ((Number)distance.component2()).intValue();
                        level.getChunk(256, 4096 + distancex >> 4);
                     }

                     var $this$any$iv = fixtures;
                     $i$f$forEach = 0;
                     boolean var10000;
                     if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                        var10000 = false;
                     } else {
                        Iterator var34 = $this$any$iv.iterator();

                        while (true) {
                           if (!var34.hasNext()) {
                              var10000 = false;
                              break;
                           }

                           Object element$iv = var34.next();
                           Pair var46 = (Pair)element$iv;
                           int $i$a$_any_FarTerrainTestScenario$run$2 = 0;
                           UUID id = (UUID)var46.component1();
                           if (id != null && level.getEntity(id) == null && FarVehicleIndex.Companion.get(level).getPositions().containsKey(id)) {
                              var10000 = true;
                              break;
                           }
                        }
                     }

                     if (var10000) {
                        player.sendSystemMessage(
                           (Component)Component.literal(
                              "FAR_FIXTURE cleanup pending entity loading; repeat cleanup after the next server ticks. UUIDs retained."
                           )
                        );
                        return 0;
                     }

                     for (Pair var30 : (java.lang.Iterable<Pair>)(fixtures)) {
                        UUID id = (UUID)var30.component1();
                        int distance = ((Number)var30.component2()).intValue();
                        level.getChunk(256, 4096 + distance >> 4);
                        if (id != null) {
                           int $i$a$_let_FarTerrainTestScenario$run$3 = 0;
                           Entity var58 = level.getEntity(id);
                           if (var58 != null) {
                              Entity var54 = var58;
                              int $i$a$_takeIf_FarTerrainTestScenario$run$4 = 0;
                              Entity var59 = var54.getTags().contains("sbw_far_test") ? var54 : null;
                              if (var59 != null) {
                                 var59.discard();
                              }
                           }
                        }

                        for (int x = 4088; x < 4105; x++) {
                           int z = 4096 + distance - 8;
                           int var55 = 4096 + distance + 8;
                           if (z <= var55) {
                              while (true) {
                                 level.setBlock(new BlockPos(x, 99, z), Blocks.AIR.defaultBlockState(), 3);
                                 if (z == var55) {
                                    break;
                                 }

                                 z++;
                              }
                           }
                        }
                     }

                     this.wall(level, false);
                     state.setNear(null);
                     state.setOutside(null);
                     state.setDirty();
                  }
               default:
                  break label165;
            }

            this.wall(level, Intrinsics.areEqual(operation, "wall"));
         }

         UUID var60 = state.getNear();
         VehicleEntity var61;
         if (var60 != null) {
            UUID it = var60;
            int $i$a$_let_FarTerrainTestScenario$run$near$1 = 0;
            Entity var42 = level.getEntity(it);
            var61 = var42 instanceof VehicleEntity ? (VehicleEntity)var42 : null;
         } else {
            var61 = null;
         }

         VehicleEntity near = var61;
         var60 = state.getOutside();
         VehicleEntity var63;
         if (var60 != null) {
            UUID it = var60;
            int $i$a$_let_FarTerrainTestScenario$run$outside$1 = 0;
            Entity var48 = level.getEntity(it);
            var63 = var48 instanceof VehicleEntity ? (VehicleEntity)var48 : null;
         } else {
            var63 = null;
         }

         VehicleEntity outside = var63;
         String var64 = operation;
         UUID var10001 = state.getNear();
         boolean var10002 = near != null;
         Boolean var10003;
         if (near != null) {
            boolean var22 = var10002;
            UUID var21 = var10001;
            int $i$a$_let_FarTerrainTestScenario$run$status$1 = 0;
            Boolean var23 = FarTerrainServer.INSTANCE.ready(player, near);
            var64 = operation;
            var10001 = var21;
            var10002 = var22;
            var10003 = var23;
         } else {
            var10003 = null;
         }

         String status = "FAR_FIXTURE operation="
            + var64
            + " near="
            + var10001
            + " near_loaded="
            + var10002
            + " near_ready="
            + var10003
            + " outside="
            + state.getOutside()
            + " outside_loaded="
            + (outside != null)
            + " radius="
            + FarTerrainServer.INSTANCE.radius(player)
            + " revision="
            + FarTerrainServer.INSTANCE.revision(player);
         player.sendSystemMessage((Component)Component.literal(status));
         Entity var65 = (Entity)player;
         Object[] var32 = new Object[]{"status", status};
         EliteDiagnostics.record(var65, "far_terrain_test", "STATUS", var32);
         Pair[] var38 = new Pair[]{TuplesKt.to("near", 160), TuplesKt.to("outside", 256), TuplesKt.to("cover", 108)};

         for (Pair var39 : CollectionsKt.listOf(var38)) {
            String label = (String)var39.component1();
            int distance = ((Number)var39.component2()).intValue();
            int chunkX = 256;
            int chunkZ = 4096 + distance >> 4;
            long key = ChunkPos.asLong(chunkX, chunkZ);
            LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
            boolean owned = FarTerrainServer.INSTANCE.ownsTerrainTicket$superbwarfare(level, key);
            boolean entitiesLoaded = level.areEntitiesLoaded(key);
            player.sendSystemMessage(
               (Component)Component.literal(
                  "FAR_CHUNK sample="
                     + label
                     + " x="
                     + chunkX
                     + " z="
                     + chunkZ
                     + " full_present="
                     + (chunk != null)
                     + " entities_loaded="
                     + entitiesLoaded
                     + " terrain_ticket="
                     + owned
               )
            );
            Entity var66 = (Entity)player;
            Object[] var19 = new Object[]{
               "sample", label, "chunk_x", chunkX, "chunk_z", chunkZ, "full_present", chunk != null, "entities_loaded", entitiesLoaded, "terrain_ticket", owned
            };
            EliteDiagnostics.record(var66, "far_terrain_test", "CHUNK_STATE", var19);
         }

         return 1;
      }
   }

   private final void wall(ServerLevel level, boolean solid) {
      for (int x = 4072; x < 4121; x++) {
         for (int y = 97; y < 117; y++) {
            for (int z = 4204; z < 4206; z++) {
               level.setBlock(new BlockPos(x, y, z), (solid ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 3);
            }
         }
      }
   }

   private static final boolean register$lambda$0(CommandSourceStack it) {
      return it.hasPermission(2);
   }

   private static final int register$lambda$1(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      FarTerrainTestScenario var10000 = INSTANCE;
      Intrinsics.checkNotNull(player);
      if (!var10000.allowed(player)) {
         return 0;
      } else {
         ResourceLocation id = ResourceLocationArgument.getId(it, "entity");
         EntityType var4 = (EntityType)BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
         if (var4 == null) {
            return 0;
         } else {
            EntityType type = var4;
            return INSTANCE.prepare(player, type);
         }
      }
   }

   private static final int register$lambda$2(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      FarTerrainTestScenario var10000 = INSTANCE;
      ServerPlayer var10001 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPlayerOrException(...)");
      return var10000.run(var10001, "observe");
   }

   private static final int register$lambda$3(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      FarTerrainTestScenario var10000 = INSTANCE;
      ServerPlayer var10001 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPlayerOrException(...)");
      return var10000.run(var10001, "away");
   }

   private static final int register$lambda$4(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      FarTerrainTestScenario var10000 = INSTANCE;
      ServerPlayer var10001 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPlayerOrException(...)");
      return var10000.run(var10001, "wall");
   }

   private static final int register$lambda$5(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      FarTerrainTestScenario var10000 = INSTANCE;
      ServerPlayer var10001 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPlayerOrException(...)");
      return var10000.run(var10001, "reveal");
   }

   private static final int register$lambda$6(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      FarTerrainTestScenario var10000 = INSTANCE;
      ServerPlayer var10001 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPlayerOrException(...)");
      return var10000.run(var10001, "status");
   }

   private static final int register$lambda$7(CommandContext it) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      FarTerrainTestScenario var10000 = INSTANCE;
      ServerPlayer var10001 = ((CommandSourceStack)it.getSource()).getPlayerOrException();
      Intrinsics.checkNotNullExpressionValue(var10001, "getPlayerOrException(...)");
      return var10000.run(var10001, "cleanup");
   }

   static {
      byte[] var10000 = "OfflinePlayer:BvpDiagnostics".getBytes(Charsets.UTF_8);
      Intrinsics.checkNotNullExpressionValue(var10000, "getBytes(...)");
      identity = UUID.nameUUIDFromBytes(var10000);
   }

         private static final class Fixture extends SavedData {
      @NotNull
      public static final FarTerrainTestScenario.Fixture.Companion Companion = new FarTerrainTestScenario.Fixture.Companion(null);
      @Nullable
      private UUID near;
      @Nullable
      private UUID outside;

      public Fixture() {
      }

      @Nullable
      public final UUID getNear() {
         return this.near;
      }

      public final void setNear(@Nullable UUID var1) {
         this.near = var1;
      }

      @Nullable
      public final UUID getOutside() {
         return this.outside;
      }

      public final void setOutside(@Nullable UUID var1) {
         this.outside = var1;
      }

      @NotNull
      public CompoundTag save(@NotNull CompoundTag tag) {
         Intrinsics.checkNotNullParameter(tag, "tag");
         if (this.near != null) {
            UUID it = this.near;
            int $i$a$_let_FarTerrainTestScenario$Fixture$save$1 = 0;
            tag.putUUID("Near", it);
         }

         if (this.outside != null) {
            UUID it = this.outside;
            int $i$a$_let_FarTerrainTestScenario$Fixture$save$2 = 0;
            tag.putUUID("Outside", it);
         }

         return tag;
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final FarTerrainTestScenario.Fixture load(@NotNull CompoundTag tag) {
            Intrinsics.checkNotNullParameter(tag, "tag");
            FarTerrainTestScenario.Fixture var2 = new FarTerrainTestScenario.Fixture();
            int $i$a$_also_FarTerrainTestScenario$Fixture$Companion$load$1 = 0;
            if (tag.hasUUID("Near")) {
               var2.setNear(tag.getUUID("Near"));
            }

            if (tag.hasUUID("Outside")) {
               var2.setOutside(tag.getUUID("Outside"));
            }

            return var2;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }
}
