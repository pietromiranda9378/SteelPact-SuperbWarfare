package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.config.server.ProjectileConfig;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.mixins.RoundManagerChunkMapAccessor;
import com.atsuishio.superbwarfare.network.NetworkRegistry;
import com.atsuishio.superbwarfare.network.message.receive.DetachedRoundBurstMessage;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.level.LevelEvent.Unload;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class RoundManager {
   @NotNull
   public static final RoundManager INSTANCE = new RoundManager();
   private static final long NOT_INDEXED = Long.MIN_VALUE;
   private static final int BURST_BYTES = 98304;
   private static final long PAIRING_INTERVAL = 4L;
   @NotNull
   private static final IdentityHashMap<ServerLevel, RoundManager.Rounds> levels = new IdentityHashMap<>();
   @NotNull
   private static final IdentityHashMap<ServerPlayer, RoundManager.Out> outs = new IdentityHashMap<>();
   private static int count;
   @Nullable
   private static ServerLevel entityLoopLevel;

   private RoundManager() {
   }

   @JvmStatic
   public static final boolean active() {
      return count > 0;
   }

   @JvmStatic
   public static final int count(@NotNull ServerLevel level) {
      Intrinsics.checkNotNullParameter(level, "level");
      RoundManager.Rounds var10000 = levels.get(level);
      if (var10000 != null) {
         Int2ObjectOpenHashMap var1 = var10000.getById();
         if (var1 != null) {
            return var1.size();
         }
      }

      return 0;
   }

   @JvmStatic
   public static final boolean isDetached(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return INSTANCE.roundOf(entity) != null;
   }

   private final boolean eligible(Entity entity) {
      if (entity.getType() == ModEntities.PROJECTILE.get() || entity.getType() == ModEntities.SMALL_CANNON_SHELL.get()) {
         Intrinsics.checkNotNull(entity, "null cannot be cast to non-null type com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile");
         if (((SmoothedBallisticProjectile)entity).smoothsBallisticFlight() && !entity.isPassenger() && !entity.isVehicle()) {
            return true;
         }
      }

      return false;
   }

   private final RoundManager.Round roundOf(Entity entity) {
      Level var3 = entity.level();
      ServerLevel var10000 = var3 instanceof ServerLevel ? (ServerLevel)var3 : null;
      if ((var3 instanceof ServerLevel ? (ServerLevel)var3 : null) == null) {
         return null;
      } else {
         ServerLevel level = var10000;
         if (count == 0) {
            return null;
         } else {
            RoundManager.Rounds var7 = levels.get(level);
            if (var7 != null) {
               Int2ObjectOpenHashMap var8 = var7.getById();
               if (var8 != null) {
                  RoundManager.Round var9 = (RoundManager.Round)var8.get(entity.getId());
                  if (var9 != null) {
                     RoundManager.Round var4 = var9;
                     int $i$a$_takeIf_RoundManager$roundOf$1 = 0;
                     return var4.getEntity() == entity ? var4 : null;
                  }
               }
            }

            return null;
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Boolean add(@NotNull ServerLevel level, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!entity.isRemoved() && INSTANCE.eligible(entity) && (Boolean)ProjectileConfig.DETACHED_GUN_ROUNDS.get()) {
         if (FarProjectileSimulation.isBelowBedrock((Level)level, entity.position().y)) {
            entity.discard();
            return false;
         } else {
            Map $this$getOrPut$iv = levels;
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(level);
            Object var10000;
            if (value$iv == null) {
               int $i$a$_getOrPut_RoundManager$add$rounds$1 = 0;
               Object answer$iv = new RoundManager.Rounds(level);
               $this$getOrPut$iv.put(level, answer$iv);
               var10000 = (RoundManager)answer$iv;
            } else {
               var10000 = (RoundManager)value$iv;
            }

            RoundManager.Rounds rounds = (RoundManager.Rounds)var10000;
            if (!rounds.getByUuid().containsKey(entity.getUUID()) && level.getEntities().get(entity.getUUID()) == null) {
               if (!MinecraftForge.EVENT_BUS.post((Event)(new EntityJoinLevelEvent(entity, (Level)level, false))) && !entity.isRemoved()) {
                  RoundManager.Round round = new RoundManager.Round(entity, rounds);
                  if (entityLoopLevel == level) {
                     round.setSkipTick(level.getGameTime());
                  }

                  rounds.getList().add(round);
                  rounds.getById().put(entity.getId(), round);
                  rounds.getByUuid().put(entity.getUUID(), round);
                  $i$f$getOrPut = count++;
                  entity.setLevelCallback(round);
                  if (entity instanceof ProjectileEntity) {
                     rounds.index(round);
                  }

                  var10000 = INSTANCE;
                  List var10002 = level.players();
                  Intrinsics.checkNotNullExpressionValue(var10002, "players(...)");
                  var10000.pair(round, var10002, INSTANCE.trackingRange(level, entity));
                  entity.onAddedToWorld();
                  ActiveProjectileReduction.admitted(entity);
                  return true;
               } else {
                  return false;
               }
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   @JvmStatic
   @Nullable
   public static final Entity find(@NotNull ServerLevel level, int id) {
      Intrinsics.checkNotNullParameter(level, "level");
      RoundManager.Rounds var10000 = levels.get(level);
      if (var10000 != null) {
         Int2ObjectOpenHashMap var2 = var10000.getById();
         if (var2 != null) {
            RoundManager.Round var3 = (RoundManager.Round)var2.get(id);
            if (var3 != null) {
               return var3.getEntity();
            }
         }
      }

      return null;
   }

   @JvmStatic
   @Nullable
   public static final Entity find(@NotNull ServerLevel level, @NotNull UUID uuid) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      RoundManager.Rounds var10000 = levels.get(level);
      if (var10000 != null) {
         HashMap var2 = var10000.getByUuid();
         if (var2 != null) {
            RoundManager.Round var3 = (RoundManager.Round)var2.get(uuid);
            if (var3 != null) {
               return var3.getEntity();
            }
         }
      }

      return null;
   }

   @JvmStatic
   public static final <T extends Entity> void addTargets(
      @NotNull Level level, @NotNull AABB box, @NotNull List<? super T> out, @Nullable Entity except, @NotNull Class<T> type
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(box, "box");
      Intrinsics.checkNotNullParameter(out, "out");
      Intrinsics.checkNotNullParameter(type, "type");
      if (count != 0) {
         ServerLevel var10001 = level instanceof ServerLevel ? (ServerLevel)level : null;
         if ((level instanceof ServerLevel ? (ServerLevel)level : null) != null) {
            RoundManager.Rounds var10000 = levels.get(var10001);
            if (var10000 != null) {
               RoundManager.Rounds rounds = var10000;
               if (!rounds.getTargets().isEmpty()) {
                  int x0 = SectionPos.posToSectionCoord(box.minX - 2.0);
                  int x1 = SectionPos.posToSectionCoord(box.maxX + 2.0);
                  int z0 = SectionPos.posToSectionCoord(box.minZ - 2.0);
                  int z1 = SectionPos.posToSectionCoord(box.maxZ + 2.0);
                  if ((long)(x1 - x0 + 1) * (z1 - z0 + 1) > rounds.getTargets().size() * 4L) {
                     ObjectIterator var25 = ((ObjectCollection)rounds.getTargets().values()).iterator();
                     Intrinsics.checkNotNullExpressionValue(var25, "iterator(...)");
                     ObjectIterator var15 = var25;

                     while (var15.hasNext()) {
                        ArrayList list = (ArrayList)var15.next();
                        Intrinsics.checkNotNull(list);
                        ChunkPos chunk = ((RoundManager.Round)CollectionsKt.first(list)).getEntity().chunkPosition();
                        int var18 = chunk.x;
                        if (x0 <= var18 ? var18 <= x1 : false) {
                           var18 = chunk.z;
                           if ((z0 <= var18 ? var18 <= z1 : false) && rounds.getLevel().getChunkSource().getChunkNow(chunk.x, chunk.z) != null) {
                              Iterator var26 = list.iterator();
                              Intrinsics.checkNotNullExpressionValue(var26, "iterator(...)");
                              Iterator var20 = var26;

                              while (var20.hasNext()) {
                                 var10000 = (RoundManager.Rounds)var20.next();
                                 Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                                 RoundManager.Round round = (RoundManager.Round)var10000;
                                 INSTANCE.offer(round.getEntity(), box, out, except, type);
                              }
                           }
                        }
                     }
                  } else {
                     int x = x0;
                     if (x0 <= x1) {
                        while (true) {
                           int z = z0;
                           if (z0 <= z1) {
                              while (true) {
                                 ArrayList var22 = (ArrayList)rounds.getTargets().get(ChunkPos.asLong(x, z));
                                 if (var22 != null) {
                                    ArrayList list = var22;
                                    if (rounds.getLevel().getChunkSource().getChunkNow(x, z) != null) {
                                       Iterator var23 = list.iterator();
                                       Intrinsics.checkNotNullExpressionValue(var23, "iterator(...)");
                                       Iterator var13 = var23;

                                       while (var13.hasNext()) {
                                          var10000 = (RoundManager.Rounds)var13.next();
                                          Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                                          RoundManager.Round round = (RoundManager.Round)var10000;
                                          INSTANCE.offer(round.getEntity(), box, out, except, type);
                                       }
                                    }
                                 }

                                 if (z == z1) {
                                    break;
                                 }

                                 z++;
                              }
                           }

                           if (x == x1) {
                              break;
                           }

                           x++;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private final <T extends Entity> void offer(Entity entity, AABB box, List<? super T> out, Entity except, Class<T> type) {
      if (entity != except && !entity.isRemoved() && type.isInstance(entity) && entity.getBoundingBox().intersects(box)) {
         Object var10001 = type.cast(entity);
         Intrinsics.checkNotNullExpressionValue(var10001, "cast(...)");
         out.add(var10001);
      }
   }

   @JvmStatic
   public static final void entityLoop(@NotNull ServerLevel level) {
      Intrinsics.checkNotNullParameter(level, "level");
      entityLoopLevel = level;
   }

   @JvmStatic
   public static final void tick(@NotNull ServerLevel level) {
      Intrinsics.checkNotNullParameter(level, "level");
      entityLoopLevel = null;
      RoundManager.Rounds var10000 = levels.get(level);
      if (var10000 != null) {
         RoundManager.Rounds rounds = var10000;
         if (!rounds.getList().isEmpty()) {
            ProfilerFiller profiler = level.getProfiler();
            profiler.push("sbw_detached_rounds");
            INSTANCE.updatePairings(rounds);
            INSTANCE.flushAll();
            long now = level.getGameTime();
            int size = rounds.getList().size();

            for (int i = 0; i < size; i++) {
               var10000 = rounds.getList().get(i);
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               RoundManager.Round round = (RoundManager.Round)var10000;
               Entity entity = round.getEntity();
               if (!entity.isRemoved() && round.getSkipTick() != now) {
                  if (FarProjectileSimulation.isBelowBedrock((Level)level, entity.position().y)) {
                     entity.discard();
                  } else {
                     profiler.push("checkDespawn");
                     entity.checkDespawn();
                     profiler.pop();
                     if (level.isPositionEntityTicking(entity.blockPosition())) {
                        profiler.push("tick");
                        if (!entity.isRemoved()) {
                           level.guardEntityTick(level::tickNonPassenger, entity);
                        }

                        profiler.pop();
                        if (!entity.isRemoved()) {
                           INSTANCE.sendDirtyData(round);
                        }
                     }
                  }
               }
            }

            INSTANCE.compact(rounds);
            INSTANCE.flushAll();
            profiler.pop();
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public final void serverTick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         if (count == 0) {
            Collection var10000 = outs.values();
            Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
            var $this$all$iv = var10000;
            int $i$f$all = 0;
            boolean var12;
            if (((Collection)$this$all$iv).isEmpty()) {
               var12 = true;
            } else {
               Iterator var4 = $this$all$iv.iterator();

               while (true) {
                  if (!var4.hasNext()) {
                     var12 = true;
                     break;
                  }

                  Object element$iv = var4.next();
                  RoundManager.Out it = (RoundManager.Out)element$iv;
                  int $i$a$_all_RoundManager$serverTick$1 = 0;
                  if (!it.getSpawns().isEmpty() || !it.getRemoved().isEmpty()) {
                     var12 = false;
                     break;
                  }
               }
            }

            if (var12) {
               return;
            }
         }

         for (RoundManager.Rounds rounds : levels.values()) {
            Iterator var13 = rounds.getList().iterator();
            Intrinsics.checkNotNullExpressionValue(var13, "iterator(...)");
            Iterator var10 = var13;

            while (var10.hasNext()) {
               var13 = (Iterator)var10.next();
               Intrinsics.checkNotNullExpressionValue(var13, "next(...)");
               RoundManager.Round round = (RoundManager.Round)var13;
               if (!round.getEntity().isRemoved()) {
                  this.sendDirtyData(round);
               }
            }

            Intrinsics.checkNotNull(rounds);
            this.compact(rounds);
         }

         this.flushAll();
      }
   }

   @SubscribeEvent
   public final void unloaded(@NotNull Unload event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Map round = levels;
      LevelAccessor var5 = event.getLevel();
      RoundManager.Rounds var10000 = (RoundManager.Rounds)TypeIntrinsics.asMutableMap(round).remove(var5);
      if (var10000 != null) {
         RoundManager.Rounds rounds = var10000;
         Iterator var7 = rounds.getList().iterator();
         Intrinsics.checkNotNullExpressionValue(var7, "iterator(...)");
         Iterator var3 = var7;

         while (var3.hasNext()) {
            var10000 = (RoundManager.Rounds)var3.next();
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            RoundManager.Round roundx = (RoundManager.Round)var10000;
            if (!roundx.getEntity().isRemoved()) {
               roundx.getEntity().discard();
            }
         }

         count = count - rounds.getList().size();
      }
   }

   @SubscribeEvent
   public final void stopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      levels.clear();
      outs.clear();
      count = 0;
      entityLoopLevel = null;
   }

   @SubscribeEvent
   public final void loggedOut(@NotNull PlayerLoggedOutEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player rounds = event.getEntity();
      ServerPlayer var10000 = rounds instanceof ServerPlayer ? (ServerPlayer)rounds : null;
      if ((rounds instanceof ServerPlayer ? (ServerPlayer)rounds : null) != null) {
         ServerPlayer player = var10000;
         outs.remove(player);

         for (RoundManager.Rounds roundsx : levels.values()) {
            Iterator var8 = roundsx.getList().iterator();
            Intrinsics.checkNotNullExpressionValue(var8, "iterator(...)");
            Iterator var5 = var8;

            while (var5.hasNext()) {
               var10000 = (ServerPlayer)var5.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               RoundManager.Round round = (RoundManager.Round)var10000;
               round.getSeenBy().remove(player);
               round.getSentTo().remove(player);
            }
         }
      }
   }

   @JvmStatic
   public static final boolean sendToTracking(@NotNull Entity entity, @NotNull Object packet) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(packet, "packet");
      RoundManager.Round var10000 = INSTANCE.roundOf(entity);
      if (var10000 == null) {
         return false;
      } else {
         RoundManager.Round round = var10000;
         if (round.getSeenBy().isEmpty()) {
            return true;
         } else {
            Packet vanilla = null;
            Collection $this$toTypedArray$iv = round.getSeenBy();
            int $i$f$toTypedArray = 0;
            ServerPlayer[] var4 = ((java.util.Collection<ServerPlayer>)$this$toTypedArray$iv).toArray(new ServerPlayer[0]);
            int var12 = 0;

            for (int var13 = var4.length; var12 < var13; var12++) {
               ServerPlayer player = var4[var12];
               if (!round.getSentTo().contains(player)) {
                  RoundManager.Out var14 = outs.get(player);
                  if (var14 != null) {
                     RoundManager.Out var8 = var14;
                     RoundManager var9 = INSTANCE;
                     int $i$a$_let_RoundManager$sendToTracking$1 = 0;
                     var9.flush(var8);
                  }
               }

               if (round.getSentTo().contains(player) && !player.hasDisconnected()) {
                  if (vanilla == null) {
                     vanilla = NetworkRegistry.PACKET_HANDLER.toVanillaPacket(packet, NetworkDirection.PLAY_TO_CLIENT);
                  }

                  ServerGamePacketListenerImpl var15 = player.connection;
                  Intrinsics.checkNotNull(vanilla);
                  var15.send(vanilla);
               }
            }

            return true;
         }
      }
   }

   private final void compact(RoundManager.Rounds rounds) {
      if (rounds.getHoles()) {
         rounds.setHoles(false);
         int before = rounds.getList().size();
         rounds.getList().removeIf(_a0 -> RoundManager.compact$lambda$3((RoundManager.Round)_a0));
         count = count - (before - rounds.getList().size());
      }
   }

   private final int trackingRange(ServerLevel level, Entity entity) {
      int var3 = level.getServer().getScaledTrackingDistance(entity.getType().clientTrackingRange() * 16);
      ChunkMap var10000 = level.getChunkSource().chunkMap;
      Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type com.atsuishio.superbwarfare.mixins.RoundManagerChunkMapAccessor");
      int var4 = ((RoundManagerChunkMapAccessor)var10000).sbw$viewDistance() * 16;
      return Math.min(var3, var4);
   }

   private final boolean wants(RoundManager.Round round, ServerPlayer player, int range) {
      Entity entity = round.getEntity();
      double dx = player.getX() - entity.getX();
      double dz = player.getZ() - entity.getZ();
      double limit = FarTerrainServer.projectileTrackingRange(player, entity, range);
      return dx * dx + dz * dz <= limit * limit && entity.broadcastToPlayer(player);
   }

   private final void pair(RoundManager.Round round, List<? extends ServerPlayer> players, int range) {
      for (ServerPlayer player : players) {
         if (this.wants(round, player, range)) {
            round.getSeenBy().add(player);
            Map $this$getOrPut$iv = outs;
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(player);
            Object var10000;
            if (value$iv == null) {
               int $i$a$_getOrPut_RoundManager$pair$1 = 0;
               Object answer$iv = new RoundManager.Out(player);
               $this$getOrPut$iv.put(player, answer$iv);
               var10000 = answer$iv;
            } else {
               var10000 = value$iv;
            }

            ((RoundManager.Out)var10000).getSpawns().add(round);
         }
      }
   }

   private final void updatePairings(RoundManager.Rounds rounds) {
      ServerLevel level = rounds.getLevel();
      List players = level.players();
      long phase = level.getGameTime();
      Iterator var10000 = rounds.getList().iterator();
      Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
      Iterator var6 = var10000;

      while (var6.hasNext()) {
         var10000 = (Iterator)var6.next();
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         RoundManager.Round round = (RoundManager.Round)var10000;
         Entity entity = round.getEntity();
         if (!entity.isRemoved() && (entity.getId() + phase) % 4L == 0L) {
            int range = this.trackingRange(level, entity);

            for (ServerPlayer player : (java.util.List<ServerPlayer>)(players)) {
               Intrinsics.checkNotNull(player);
               boolean want = this.wants(round, player, range);
               boolean has = round.getSeenBy().contains(player);
               if (want && !has) {
                  round.getSeenBy().add(player);
                  Map $this$getOrPut$iv = outs;
                  int $i$f$getOrPut = 0;
                  Object value$iv = $this$getOrPut$iv.get(player);
                  if (value$iv == null) {
                     int $i$a$_getOrPut_RoundManager$updatePairings$1 = 0;
                     Object answer$iv = new RoundManager.Out(player);
                     $this$getOrPut$iv.put(player, answer$iv);
                     var10000 = (Iterator)answer$iv;
                  } else {
                     var10000 = (Iterator)value$iv;
                  }

                  ((RoundManager.Out)var10000).getSpawns().add(round);
               } else if (!want && has) {
                  this.unpair(round, player);
               }
            }

            int var18 = round.getSeenBy().size() + -1;
            if (0 <= var18) {
               while (true) {
                  int i = var18--;
                  var10000 = round.getSeenBy().get(i);
                  Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
                  ServerPlayer playerx = (ServerPlayer)var10000;
                  if (playerx.level() != level || playerx.isRemoved()) {
                     this.unpair(round, playerx);
                  }

                  if (0 > var18) {
                     break;
                  }
               }
            }
         }
      }
   }

   private final void unpair(RoundManager.Round round, ServerPlayer player) {
      round.getSeenBy().remove(player);
      if (round.getSentTo().remove(player)) {
         this.unpaired(round.getEntity(), player);
      }
   }

   private final void unpaired(Entity entity, ServerPlayer player) {
      entity.stopSeenByPlayer(player);
      Map $this$getOrPut$iv = outs;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(player);
      Object var10000;
      if (value$iv == null) {
         int $i$a$_getOrPut_RoundManager$unpaired$1 = 0;
         Object answer$iv = new RoundManager.Out(player);
         $this$getOrPut$iv.put(player, answer$iv);
         var10000 = answer$iv;
      } else {
         var10000 = value$iv;
      }

      ((RoundManager.Out)var10000).getRemoved().add(entity.getId());
      ForgeEventFactory.onStopEntityTracking(entity, (Player)player);
   }

   private final void flushAll() {
      if (!outs.isEmpty()) {
         Collection var10000 = outs.values();
         Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
         Collection $this$toTypedArray$iv = var10000;
         int $i$f$toTypedArray = 0;
         RoundManager.Out[] var1 = ((java.util.Collection<RoundManager.Out>)$this$toTypedArray$iv).toArray(new RoundManager.Out[0]);
         int var5 = 0;

         for (int var6 = var1.length; var5 < var6; var5++) {
            RoundManager.Out out = var1[var5];
            Intrinsics.checkNotNull(out);
            this.flush(out);
         }
      }
   }

   private final void flush(RoundManager.Out out) {
      ServerPlayer player = out.getPlayer();
      if (player.hasDisconnected()) {
         out.getSpawns().clear();
         out.getRemoved().clear();
      } else {
         if (!out.getRemoved().isEmpty()) {
            player.connection.send((Packet)(new ClientboundRemoveEntitiesPacket((IntList)(new IntArrayList((IntList)out.getRemoved())))));
            out.getRemoved().clear();
         }

         if (!out.getSpawns().isEmpty()) {
            ArrayList sent = new ArrayList(out.getSpawns().size());
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(4096);
            Iterator var10000 = out.getSpawns().iterator();
            Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
            Iterator var5 = var10000;

            while (var5.hasNext()) {
               var10000 = (Iterator)var5.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               RoundManager.Round round = (RoundManager.Round)var10000;
               if (!round.getEntity().isRemoved() && round.getSeenBy().contains(player) && !round.getSentTo().contains(player)) {
                  ProjectileProfileTable.ensureSent(player, round.getEntity());
                  byte[] record = this.record(round);
                  if (bytes.size() > 0 && bytes.size() + record.length > 98304) {
                     byte[] var10002 = bytes.toByteArray();
                     Intrinsics.checkNotNullExpressionValue(var10002, "toByteArray(...)");
                     this.send(player, var10002);
                     bytes.reset();
                  }

                  bytes.write(record);
                  sent.add(round);
               }
            }

            out.getSpawns().clear();
            if (bytes.size() > 0) {
               byte[] var13 = bytes.toByteArray();
               Intrinsics.checkNotNullExpressionValue(var13, "toByteArray(...)");
               this.send(player, var13);
            }

            var10000 = sent.iterator();
            Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
            var5 = var10000;

            while (var5.hasNext()) {
               var10000 = (Iterator)var5.next();
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               RoundManager.Round round = (RoundManager.Round)var10000;
               round.getSentTo().add(player);
               round.getEntity().startSeenByPlayer(player);
               ForgeEventFactory.onStartEntityTracking(round.getEntity(), (Player)player);
               FarProjectileTracking.paired(round.getEntity(), player);
            }
         }
      }
   }

   private final void send(ServerPlayer player, byte[] records) {
      NetworkRegistry.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> RoundManager.send$lambda$8(player)), new DetachedRoundBurstMessage(records));
   }

   private final byte[] record(RoundManager.Round round) {
      Entity entity = round.getEntity();
      long now = round.getRounds().getLevel().getGameTime();
      byte[] var10000 = round.getRecord();
      if (var10000 != null) {
         byte[] it = var10000;
         int $i$a$_let_RoundManager$record$1 = 0;
         if (round.getRecordTick() == now) {
            return it;
         }
      }

      FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer(256));
      buf.writeVarInt(BuiltInRegistries.ENTITY_TYPE.getId(entity.getType()));
      buf.writeVarInt(entity.getId());
      buf.writeUUID(entity.getUUID());
      buf.writeDouble(entity.getX());
      buf.writeDouble(entity.getY());
      buf.writeDouble(entity.getZ());
      buf.writeByte(Mth.floor(entity.getXRot() * 256.0F / 360.0F));
      buf.writeByte(Mth.floor(entity.getYRot() * 256.0F / 360.0F));
      buf.writeByte((int)(entity.getYHeadRot() * 256.0F / 360.0F));
      Vec3 motion = entity.getDeltaMovement();
      buf.writeShort((int)(Mth.clamp(motion.x, -3.9, 3.9) * 8000.0));
      buf.writeShort((int)(Mth.clamp(motion.y, -3.9, 3.9) * 8000.0));
      buf.writeShort((int)(Mth.clamp(motion.z, -3.9, 3.9) * 8000.0));
      FriendlyByteBuf spawn = new FriendlyByteBuf(Unpooled.buffer(128));
      Intrinsics.checkNotNull(entity, "null cannot be cast to non-null type net.minecraftforge.entity.IEntityAdditionalSpawnData");
      ((IEntityAdditionalSpawnData)entity).writeSpawnData(spawn);
      buf.writeVarInt(spawn.readableBytes());
      buf.writeBytes((ByteBuf)spawn);
      spawn.release();
      List var18 = entity.getEntityData().getNonDefaultValues();
      if (var18 != null) {
         Iterable $this$forEach$iv = var18;
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            DataValue it = (DataValue)element$iv;
            int $i$a$_forEach_RoundManager$record$2 = 0;
            it.write(buf);
         }
      }

      buf.writeByte(255);
      byte[] var16 = new byte[buf.readableBytes()];
      int $i$a$_also_RoundManager$record$bytes$1 = 0;
      buf.readBytes(var16);
      buf.release();
      round.setRecord(var16);
      round.setRecordTick(now);
      return var16;
   }

   private final void sendDirtyData(RoundManager.Round round) {
      SynchedEntityData data = round.getEntity().getEntityData();
      if (data.isDirty()) {
         List var10000 = data.packDirty();
         if (var10000 != null) {
            List values = var10000;
            if (!round.getSentTo().isEmpty()) {
               ClientboundSetEntityDataPacket packet = new ClientboundSetEntityDataPacket(round.getEntity().getId(), values);
               Iterator var7 = round.getSentTo().iterator();
               Intrinsics.checkNotNullExpressionValue(var7, "iterator(...)");
               Iterator var5 = var7;

               while (var5.hasNext()) {
                  var10000 = (List)var5.next();
                  Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                  ServerPlayer player = (ServerPlayer)var10000;
                  player.connection.send((Packet)packet);
               }
            }
         }
      }
   }

   private static final boolean compact$lambda$3(RoundManager.Round it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getEntity().isRemoved();
   }

   private static final boolean compact$lambda$4(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final ServerPlayer send$lambda$8(ServerPlayer $player) {
      Intrinsics.checkNotNullParameter($player, "$player");
      return $player;
   }

      private static final class Out {
      @NotNull
      private final ServerPlayer player;
      @NotNull
      private final ArrayList<RoundManager.Round> spawns;
      @NotNull
      private final IntArrayList removed;

      public Out(@NotNull ServerPlayer player) {
         super();
         Intrinsics.checkNotNullParameter(player, "player");
         this.player = player;
         this.spawns = new ArrayList<>();
         this.removed = new IntArrayList();
      }

      @NotNull
      public final ServerPlayer getPlayer() {
         return this.player;
      }

      @NotNull
      public final ArrayList<RoundManager.Round> getSpawns() {
         return this.spawns;
      }

      @NotNull
      public final IntArrayList getRemoved() {
         return this.removed;
      }
   }

      private static final class Round implements EntityInLevelCallback {
      @NotNull
      private final Entity entity;
      @NotNull
      private final RoundManager.Rounds rounds;
      private long skipTick;
      @NotNull
      private final ArrayList<ServerPlayer> seenBy;
      @NotNull
      private final ArrayList<ServerPlayer> sentTo;
      @Nullable
      private byte[] record;
      private long recordTick;
      private long chunk;

      public Round(@NotNull Entity entity, @NotNull RoundManager.Rounds rounds) {
         super();
         Intrinsics.checkNotNullParameter(entity, "entity");
         Intrinsics.checkNotNullParameter(rounds, "rounds");
         this.entity = entity;
         this.rounds = rounds;
         this.skipTick = Long.MIN_VALUE;
         this.seenBy = new ArrayList<>(2);
         this.sentTo = new ArrayList<>(2);
         this.recordTick = Long.MIN_VALUE;
         this.chunk = Long.MIN_VALUE;
      }

      @NotNull
      public final Entity getEntity() {
         return this.entity;
      }

      @NotNull
      public final RoundManager.Rounds getRounds() {
         return this.rounds;
      }

      public final long getSkipTick() {
         return this.skipTick;
      }

      public final void setSkipTick(long var1) {
         this.skipTick = var1;
      }

      @NotNull
      public final ArrayList<ServerPlayer> getSeenBy() {
         return this.seenBy;
      }

      @NotNull
      public final ArrayList<ServerPlayer> getSentTo() {
         return this.sentTo;
      }

      @Nullable
      public final byte[] getRecord() {
         return this.record;
      }

      public final void setRecord(@Nullable byte[] var1) {
         this.record = var1;
      }

      public final long getRecordTick() {
         return this.recordTick;
      }

      public final void setRecordTick(long var1) {
         this.recordTick = var1;
      }

      public final long getChunk() {
         return this.chunk;
      }

      public final void setChunk(long var1) {
         this.chunk = var1;
      }

      public void onMove() {
         if (this.chunk != Long.MIN_VALUE) {
            this.rounds.moved(this);
         }
      }

      public void onRemove(@NotNull RemovalReason reason) {
         Intrinsics.checkNotNullParameter(reason, "reason");
         this.rounds.removed(this);
      }
   }

      private static final class Rounds {
      @NotNull
      private final ServerLevel level;
      @NotNull
      private final ArrayList<RoundManager.Round> list;
      @NotNull
      private final Int2ObjectOpenHashMap<RoundManager.Round> byId;
      @NotNull
      private final HashMap<UUID, RoundManager.Round> byUuid;
      @NotNull
      private final Long2ObjectOpenHashMap<ArrayList<RoundManager.Round>> targets;
      private boolean holes;

      public Rounds(@NotNull ServerLevel level) {
         super();
         Intrinsics.checkNotNullParameter(level, "level");
         this.level = level;
         this.list = new ArrayList<>();
         this.byId = new Int2ObjectOpenHashMap();
         this.byUuid = new HashMap<>();
         this.targets = new Long2ObjectOpenHashMap();
      }

      @NotNull
      public final ServerLevel getLevel() {
         return this.level;
      }

      @NotNull
      public final ArrayList<RoundManager.Round> getList() {
         return this.list;
      }

      @NotNull
      public final Int2ObjectOpenHashMap<RoundManager.Round> getById() {
         return this.byId;
      }

      @NotNull
      public final HashMap<UUID, RoundManager.Round> getByUuid() {
         return this.byUuid;
      }

      @NotNull
      public final Long2ObjectOpenHashMap<ArrayList<RoundManager.Round>> getTargets() {
         return this.targets;
      }

      public final boolean getHoles() {
         return this.holes;
      }

      public final void setHoles(boolean var1) {
         this.holes = var1;
      }

      public final void index(@NotNull RoundManager.Round round) {
         Intrinsics.checkNotNullParameter(round, "round");
         round.setChunk(round.getEntity().chunkPosition().toLong());
         ((ArrayList)this.targets.computeIfAbsent(round.getChunk(), RoundManager.Rounds::index$lambda$0)).add(round);
      }

      public final void unindex(@NotNull RoundManager.Round round) {
         Intrinsics.checkNotNullParameter(round, "round");
         if (round.getChunk() != Long.MIN_VALUE) {
            ArrayList list = (ArrayList)this.targets.get(round.getChunk());
            if (list != null && list.remove(round) && list.isEmpty()) {
               this.targets.remove(round.getChunk());
            }

            round.setChunk(Long.MIN_VALUE);
         }
      }

      public final void moved(@NotNull RoundManager.Round round) {
         Intrinsics.checkNotNullParameter(round, "round");
         if (round.getEntity().chunkPosition().toLong() != round.getChunk()) {
            this.unindex(round);
            this.index(round);
         }
      }

      public final void removed(@NotNull RoundManager.Round round) {
         Intrinsics.checkNotNullParameter(round, "round");
         Entity entity = round.getEntity();
         entity.setLevelCallback(EntityInLevelCallback.NULL);
         this.unindex(round);
         Iterator var10000 = round.getSentTo().iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         Iterator var3 = var10000;

         while (var3.hasNext()) {
            var10000 = (Iterator)var3.next();
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            ServerPlayer player = (ServerPlayer)var10000;
            RoundManager.INSTANCE.unpaired(entity, player);
         }

         round.getSentTo().clear();
         round.getSeenBy().clear();
         this.byId.remove(entity.getId());
         this.byUuid.remove(entity.getUUID());
         this.holes = true;
         entity.onRemovedFromWorld();
         MinecraftForge.EVENT_BUS.post((Event)(new EntityLeaveLevelEvent(entity, (Level)this.level)));
      }

      private static final ArrayList index$lambda$0(long it) {
         return new ArrayList(4);
      }
   }
}
