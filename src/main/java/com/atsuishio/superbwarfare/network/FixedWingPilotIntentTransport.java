package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntentSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.flight.PilotIntentFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.FixedWingPilotIntentStateMessage;
import com.atsuishio.superbwarfare.network.message.send.FixedWingPilotIntentMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.lang.ref.WeakReference;
import java.net.SocketAddress;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.WeakHashMap;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class FixedWingPilotIntentTransport {
   @NotNull
   public static final FixedWingPilotIntentTransport INSTANCE = new FixedWingPilotIntentTransport();
   @NotNull
   public static final String SERVER_INPUT_DIAGNOSTICS_PROPERTY = "sbw.diagnostics.fixedWingServerInput";
   public static final int MAX_SERVER_INPUT_TICKS = 5400;
   @NotNull
   private static final WeakHashMap<Connection, FixedWingPilotIntentTransport.Session> sessions = new WeakHashMap<>();

   private FixedWingPilotIntentTransport() {
   }

   @JvmStatic
   @Nullable
   public static final FixedWingPilotInputReservation acquireServerInput(
      @NotNull ServerPlayer player, @NotNull VehicleEntity vehicle, @NotNull UUID runToken, int durationTicks
   ) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(runToken, "runToken");
      if (player.server.isSameThread()
         && INSTANCE.privateOperator(player)
         && INSTANCE.pilotVehicle(player) == vehicle
         && FixedWingPilotInputReservation.Companion.validRequest$superbwarfare(runToken, 1L, vehicle.level().getGameTime(), durationTicks)) {
         FixedWingPilotIntentTransport var10000 = INSTANCE;
         MinecraftServer var10001 = player.server;
         Intrinsics.checkNotNullExpressionValue(player.server, "server");
         var10000.retireInvalidReservations(var10001);
         Connection connection = player.connection.connection;
         FixedWingPilotIntentTransport.Session var13 = sessions.get(connection);
         if (var13 == null) {
            FixedWingPilotIntentTransport.Session state = new FixedWingPilotIntentTransport.Session();
            int $i$a$_also_FixedWingPilotIntentTransport$acquireServerInput$session$1 = 0;
            sessions.put(connection, state);
            var13 = state;
         }

         FixedWingPilotIntentTransport.Session session = var13;
         if (session.getReservedInput() != null) {
            if (!INSTANCE.reservationValid(player, session, System.nanoTime())) {
               INSTANCE.finishReservation(session);
            }

            return null;
         } else {
            VehicleFlightStrategy context = vehicle.resolveVehicleFlightStrategy();
            PilotIntentFlightStrategy var14 = context instanceof PilotIntentFlightStrategy ? (PilotIntentFlightStrategy)context : null;
            if ((context instanceof PilotIntentFlightStrategy ? (PilotIntentFlightStrategy)context : null) == null) {
               return null;
            } else {
               PilotIntentFlightStrategy strategy = var14;
               INSTANCE.deactivate(player, session);
               strategy.clearIntentControls();
               FixedWingPilotIntentSnapshot var15 = vehicle.getFixedWingPilotIntentState((Player)player);
               if (var15 == null) {
                  return null;
               } else {
                  FixedWingPilotIntentSnapshot state = var15;
                  if (state.getAcceptedSequence() != -1L) {
                     return null;
                  } else {
                     FixedWingPilotIntentKey contextx = INSTANCE.key(player, vehicle);
                     FixedWingPilotInputReservation var16 = session.getMailbox()
                        .reserve(contextx, runToken, state.getControlEpoch(), state.getServerTick(), System.nanoTime(), durationTicks);
                     if (var16 == null) {
                        return null;
                     } else {
                        FixedWingPilotInputReservation token = var16;
                        session.setKey(contextx);
                        session.setEpoch(state.getControlEpoch());
                        session.setReservedInput(new FixedWingPilotIntentTransport.ReservedInput(token, player, vehicle));
                        return token;
                     }
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   @JvmStatic
   public static final boolean isServerInputReserved(@NotNull ServerPlayer player, @NotNull FixedWingPilotInputReservation token) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(token, "token");
      if (!player.server.isSameThread()) {
         return false;
      } else {
         FixedWingPilotIntentTransport.Session var10000 = INSTANCE.ownedReservation(player, token);
         if (var10000 == null) {
            return false;
         } else {
            FixedWingPilotIntentTransport.Session session = var10000;
            FixedWingPilotIntentTransport.ReservedInput var4 = session.getReservedInput();
            if (var4 == null) {
               return false;
            } else {
               FixedWingPilotIntentTransport.ReservedInput owner = var4;
               if (owner.getToken() != token || owner.getPlayer().get() != player) {
                  return false;
               } else if (INSTANCE.reservationValid(player, session, System.nanoTime())) {
                  return true;
               } else {
                  INSTANCE.finishReservation(session);
                  return false;
               }
            }
         }
      }
   }

   @JvmStatic
   public static final boolean releaseServerInput(@NotNull ServerPlayer player, @NotNull FixedWingPilotInputReservation token) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(token, "token");
      if (!player.server.isSameThread()) {
         return false;
      } else {
         FixedWingPilotIntentTransport.Session var10000 = INSTANCE.ownedReservation(player, token);
         if (var10000 == null) {
            return false;
         } else {
            FixedWingPilotIntentTransport.Session session = var10000;
            FixedWingPilotIntentTransport.ReservedInput var4 = session.getReservedInput();
            if (var4 == null) {
               return false;
            } else {
               FixedWingPilotIntentTransport.ReservedInput owner = var4;
               if (owner.getToken() == token && owner.getPlayer().get() == player) {
                  INSTANCE.finishReservation(session);
                  return true;
               } else {
                  return false;
               }
            }
         }
      }
   }

   @JvmStatic
   public static final boolean admit(@NotNull ServerPlayer player, @NotNull FixedWingPilotIntentMessage message) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(message, "message");
      if (!player.server.isSameThread()) {
         return false;
      } else {
         FixedWingPilotIntentTransport.Session var10000 = sessions.get(player.connection.connection);
         if (var10000 == null) {
            return false;
         } else {
            FixedWingPilotIntentTransport.Session session = var10000;
            if (session.getReservedInput() != null) {
               if (!INSTANCE.reservationValid(player, session, System.nanoTime())) {
                  INSTANCE.finishReservation(session);
               }

               return false;
            } else {
               VehicleEntity var6 = INSTANCE.pilotVehicle(player);
               if (var6 == null) {
                  return false;
               } else {
                  VehicleEntity vehicle = var6;
                  FixedWingPilotIntentKey key = INSTANCE.key(player, vehicle);
                  if (Intrinsics.areEqual(session.getKey(), key) && session.getEpoch() == message.getControlEpoch()) {
                     FixedWingPilotIntentSnapshot var7 = vehicle.getFixedWingPilotIntentState((Player)player);
                     if (var7 == null) {
                        return false;
                     } else {
                        FixedWingPilotIntentSnapshot snapshot = var7;
                        return snapshot.getControlEpoch() != session.getEpoch()
                           ? false
                           : session.getMailbox().offer(message, key, snapshot.getControlEpoch(), System.nanoTime());
                     }
                  } else {
                     return false;
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      MinecraftServer var10000 = ServerLifecycleHooks.getCurrentServer();
      if (var10000 != null) {
         MinecraftServer server = var10000;
         this.retireInvalidReservations(server);
         if (event.phase == Phase.END) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
               Connection connection = player.connection.connection;
               Intrinsics.checkNotNull(player);
               VehicleEntity vehicle = this.pilotVehicle(player);
               FixedWingPilotIntentTransport.Session existing = sessions.get(connection);
               if ((existing != null ? existing.getReservedInput() : null) == null) {
                  if (vehicle == null) {
                     if (existing != null) {
                        this.deactivate(player, existing);
                     }
                  } else {
                     FixedWingPilotIntentTransport.Session var16 = existing;
                     if (existing == null) {
                        FixedWingPilotIntentTransport.Session snapshot = new FixedWingPilotIntentTransport.Session();
                        int $i$a$_also_FixedWingPilotIntentTransport$tick$session$1 = 0;
                        sessions.put(connection, snapshot);
                        var16 = snapshot;
                     }

                     FixedWingPilotIntentTransport.Session session = var16;
                     FixedWingPilotIntentSnapshot snapshot = vehicle.getFixedWingPilotIntentState((Player)player);
                     if (snapshot == null) {
                        this.deactivate(player, session);
                     } else {
                        FixedWingPilotIntentKey context = this.key(player, vehicle);
                        if (!Intrinsics.areEqual(session.getKey(), context) || session.getEpoch() != snapshot.getControlEpoch()) {
                           this.deactivate(player, session);
                           session.setKey(context);
                           session.setEpoch(snapshot.getControlEpoch());
                        }

                        FixedWingPilotIntentMessage pending = session.getMailbox().take();
                        boolean centered = false;
                        if (pending != null
                           && pending.getVehicleId() == vehicle.getId()
                           && Intrinsics.areEqual(pending.getVehicleUuid(), vehicle.getUUID())
                           && Intrinsics.areEqual(pending.getDimension(), context.getDimension())
                           && pending.getControlEpoch() == snapshot.getControlEpoch()) {
                           centered = vehicle.acceptFixedWingPilotIntent(
                                 (Player)player,
                                 pending.getControlEpoch(),
                                 pending.getSequence(),
                                 pending.getWorldX(),
                                 pending.getWorldY(),
                                 pending.getWorldZ(),
                                 pending.getManualMask(),
                                 pending.getCenterAim(),
                                 pending.getScreenRollInput(),
                                 pending.getFirstPerson(),
                                 pending.getInversionRequested()
                              )
                              && pending.getCenterAim();
                           FixedWingPilotIntentSnapshot accepted = vehicle.getFixedWingPilotIntentState((Player)player);
                           if (accepted == null) {
                              this.deactivate(player, session);
                              continue;
                           }

                           snapshot = accepted;
                        }

                        if (FixedWingPilotIntentPublication.INSTANCE
                           .shouldPublish(session.getLastPublished(), snapshot, session.getLastPublishTick(), centered)) {
                           this.publish(player, session, snapshot);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private final void publish(ServerPlayer player, FixedWingPilotIntentTransport.Session session, FixedWingPilotIntentSnapshot state) {
      FixedWingPilotIntentKey var10000 = session.getKey();
      if (var10000 != null) {
         FixedWingPilotIntentKey context = var10000;
         FixedWingPilotIntent intent = state.getIntent();
         FixedWingPilotIntentStateMessage packet = new FixedWingPilotIntentStateMessage(
            context.getVehicleId(),
            context.getVehicleUuid(),
            context.getDimension(),
            context.getOperatorUuid(),
            state.getControlEpoch(),
            state.getServerTick(),
            true,
            new FixedWingPilotIntentWireValue(
               state.getAcceptedSequence(),
               intent.getDirectionX(),
               intent.getDirectionY(),
               intent.getDirectionZ(),
               (byte)intent.getManualMask(),
               intent.getScreenRollInput(),
               intent.getFirstPerson(),
               intent.getInversionRequested()
            )
         );
         if (packet.valid()) {
            MinecraftUtil.sendPacketTo((Player)player, packet);
            session.setLastPublished(state);
            session.setLastPublishTick(state.getServerTick());
         }
      }
   }

   private final void deactivate(ServerPlayer player, FixedWingPilotIntentTransport.Session session) {
      FixedWingPilotIntentKey context = session.getKey();
      if (context != null && session.getEpoch() > 0L) {
         Player var10000 = (Player)player;
         int var10003 = context.getVehicleId();
         UUID var10004 = context.getVehicleUuid();
         ResourceLocation var10005 = context.getDimension();
         UUID var10006 = context.getOperatorUuid();
         long var10007 = session.getEpoch();
         long var4 = player.level().getGameTime();
         FixedWingPilotIntentSnapshot var10008 = session.getLastPublished();
         long var6 = var10008 != null ? var10008.getServerTick() : 0L;
         MinecraftUtil.sendPacketTo(
            var10000, new FixedWingPilotIntentStateMessage(var10003, var10004, var10005, var10006, var10007, Math.max(var4, var6), false, null)
         );
      }

      session.setKey(null);
      session.setEpoch(0L);
      session.setLastPublished(null);
      session.setLastPublishTick(Long.MIN_VALUE);
      session.getMailbox().discardPending();
   }

   private final boolean privateOperator(ServerPlayer player) {
      MinecraftServer server = player.server;
      FixedWingPilotInputDiagnostics var10000 = FixedWingPilotInputDiagnostics.INSTANCE;
      boolean var10001 = Boolean.getBoolean("sbw.diagnostics.fixedWingServerInput");
      boolean var10002 = server.isDedicatedServer();
      boolean var10003 = server.usesAuthentication();
      String var10004 = server.getLocalIp();
      Intrinsics.checkNotNullExpressionValue(var10004, "getLocalIp(...)");
      SocketAddress var10005 = player.connection.connection.getRemoteAddress();
      int var10006 = server.getPlayerCount();
      List var10007 = server.getPlayerList().getPlayers();
      Intrinsics.checkNotNullExpressionValue(var10007, "getPlayers(...)");
      boolean var3 = CollectionsKt.singleOrNull(var10007) == player;
      boolean var10008 = player.hasPermissions(2);
      String var10009 = player.getGameProfile().getName();
      Intrinsics.checkNotNullExpressionValue(var10009, "getName(...)");
      UUID var10010 = player.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10010, "getUUID(...)");
      return var10000.permitted(var10001, var10002, var10003, var10004, var10005, var10006, var3, var10008, var10009, var10010);
   }

   private final boolean reservationValid(ServerPlayer player, FixedWingPilotIntentTransport.Session session, long nowNanos) {
      FixedWingPilotIntentTransport.ReservedInput var10000 = session.getReservedInput();
      if (var10000 == null) {
         return false;
      } else {
         FixedWingPilotIntentTransport.ReservedInput owner = var10000;
         VehicleEntity var8 = owner.getVehicle().get();
         if (var8 == null) {
            return false;
         } else {
            VehicleEntity vehicle = var8;
            if (owner.getIdentity().matches(player.connection.connection, player, vehicle, vehicle.level())
               && session.getMailbox().getReservation() == owner.getToken()
               && this.privateOperator(player)
               && this.pilotVehicle(player) == vehicle) {
               FixedWingPilotIntentSnapshot var9 = vehicle.getFixedWingPilotIntentState((Player)player);
               if (var9 == null) {
                  return false;
               } else {
                  FixedWingPilotIntentSnapshot snapshot = var9;
                  return owner.getToken()
                     .isCurrent$superbwarfare(this.key(player, vehicle), snapshot.getControlEpoch(), vehicle.level().getGameTime(), nowNanos);
               }
            } else {
               return false;
            }
         }
      }
   }

   private final FixedWingPilotIntentTransport.Session ownedReservation(ServerPlayer player, FixedWingPilotInputReservation token) {
      Collection var10000 = sessions.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      Iterable $this$firstOrNull$iv = var10000;
      int $i$f$firstOrNull = 0;
      Iterator var5 = $this$firstOrNull$iv.iterator();

      while (true) {
         if (!var5.hasNext()) {
            var10000 = null;
            break;
         }

         Object element$iv = var5.next();
         FixedWingPilotIntentTransport.Session it = (FixedWingPilotIntentTransport.Session)element$iv;
         int $i$a$_firstOrNull_FixedWingPilotIntentTransport$ownedReservation$1 = 0;
         FixedWingPilotIntentTransport.ReservedInput var11 = it.getReservedInput();
         boolean var12;
         if (var11 != null) {
            FixedWingPilotIntentTransport.ReservedInput owner = var11;
            int $i$a$_let_FixedWingPilotIntentTransport$ownedReservation$1$1 = 0;
            var12 = owner.getToken() == token && owner.getPlayer().get() == player;
         } else {
            var12 = false;
         }

         if (var12) {
            return (FixedWingPilotIntentTransport.Session)element$iv;
         }
      }

      return null;
   }

   private final void retireInvalidReservations(MinecraftServer server) {
      for (FixedWingPilotIntentTransport.Session session : sessions.values()) {
         FixedWingPilotIntentTransport.ReservedInput var10000 = session.getReservedInput();
         if (var10000 != null) {
            FixedWingPilotIntentTransport.ReservedInput owner = var10000;
            ServerPlayer player = owner.getPlayer().get();
            if (player != null && player.server == server) {
               Intrinsics.checkNotNull(session);
               if (this.reservationValid(player, session, System.nanoTime())) {
                  continue;
               }
            }

            Intrinsics.checkNotNull(session);
            this.finishReservation(session);
         }
      }
   }

   private final void finishReservation(FixedWingPilotIntentTransport.Session session) {
      FixedWingPilotIntentTransport.ReservedInput var10000 = session.getReservedInput();
      if (var10000 != null) {
         FixedWingPilotIntentTransport.ReservedInput owner = var10000;
         session.setReservedInput(null);

         try {
            VehicleEntity vehicle = owner.getVehicle().get();
            Entity occupant = vehicle != null ? vehicle.getNthEntity(0) : null;
            if (vehicle != null && (occupant == null || Intrinsics.areEqual(occupant.getUUID(), owner.getToken().getContext().getOperatorUuid()))) {
               VehicleFlightStrategy var5 = vehicle.resolveVehicleFlightStrategy();
               PilotIntentFlightStrategy var8 = var5 instanceof PilotIntentFlightStrategy ? (PilotIntentFlightStrategy)var5 : null;
               if ((var5 instanceof PilotIntentFlightStrategy ? (PilotIntentFlightStrategy)var5 : null) != null) {
                  var8.clearIntentControls();
               }
            }
         } finally {
            session.getMailbox().release(owner.getToken());
            session.setKey(null);
            session.setEpoch(0L);
            session.setLastPublished(null);
            session.setLastPublishTick(Long.MIN_VALUE);
         }
      }
   }

   private final VehicleEntity pilotVehicle(ServerPlayer player) {
      if (player.isAlive() && !player.isRemoved() && !player.isSpectator() && player.connection.player == player && player.connection.connection.isConnected()) {
         Entity it = player.getVehicle();
         VehicleEntity var10000 = it instanceof VehicleEntity ? (VehicleEntity)it : null;
         if ((it instanceof VehicleEntity ? (VehicleEntity)it : null) == null) {
            return null;
         } else {
            VehicleEntity vehicle = var10000;
            int $i$a$_takeIf_FixedWingPilotIntentTransport$pilotVehicle$1 = 0;
            return !vehicle.isRemoved()
                  && !vehicle.isWreck()
                  && vehicle.level() == player.level()
                  && vehicle.getSeatIndex((Entity)player) == 0
                  && vehicle.getNthEntity(0) == player
                  && vehicle.usesPilotIntentSteering()
                  && vehicle.resolveVehicleFlightStrategy() instanceof PilotIntentFlightStrategy
               ? vehicle
               : null;
         }
      } else {
         return null;
      }
   }

   private final FixedWingPilotIntentKey key(ServerPlayer player, VehicleEntity vehicle) {
      UUID var10002 = player.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
      int var10003 = vehicle.getId();
      UUID var10004 = vehicle.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
      ResourceLocation var10005 = vehicle.level().dimension().location();
      Intrinsics.checkNotNullExpressionValue(var10005, "location(...)");
      return new FixedWingPilotIntentKey(var10002, var10003, var10004, var10005);
   }

   @SubscribeEvent
   public static void __sub_logout_2(@NotNull PlayerLoggedOutEvent event) {
      INSTANCE.logout(event);
   }

   public final void logout(@NotNull PlayerLoggedOutEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Player var3 = event.getEntity();
      ServerPlayer var10000 = var3 instanceof ServerPlayer ? (ServerPlayer)var3 : null;
      if ((var3 instanceof ServerPlayer ? (ServerPlayer)var3 : null) != null) {
         ServerPlayer player = var10000;
         FixedWingPilotIntentTransport.Session var6 = sessions.remove(player.connection.connection);
         if (var6 != null) {
            FixedWingPilotIntentTransport.Session p0 = var6;
            int $i$a$_let_FixedWingPilotIntentTransport$logout$1 = 0;
            this.finishReservation(p0);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_mount_3(@NotNull EntityMountEvent event) {
      INSTANCE.mount(event);
   }

   public final void mount(@NotNull EntityMountEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity var3 = event.getEntityMounting();
      ServerPlayer var10000 = var3 instanceof ServerPlayer ? (ServerPlayer)var3 : null;
      if ((var3 instanceof ServerPlayer ? (ServerPlayer)var3 : null) != null) {
         ServerPlayer player = var10000;
         FixedWingPilotIntentTransport.Session var6 = sessions.get(player.connection.connection);
         if (var6 != null) {
            FixedWingPilotIntentTransport.Session p0 = var6;
            int $i$a$_let_FixedWingPilotIntentTransport$mount$1 = 0;
            this.finishReservation(p0);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void __sub_death_4(@NotNull LivingDeathEvent event) {
      INSTANCE.death(event);
   }

   public final void death(@NotNull LivingDeathEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity var3 = event.getEntity();
      ServerPlayer var10000 = var3 instanceof ServerPlayer ? (ServerPlayer)var3 : null;
      if ((var3 instanceof ServerPlayer ? (ServerPlayer)var3 : null) != null) {
         ServerPlayer player = var10000;
         FixedWingPilotIntentTransport.Session var6 = sessions.get(player.connection.connection);
         if (var6 != null) {
            FixedWingPilotIntentTransport.Session p0 = var6;
            int $i$a$_let_FixedWingPilotIntentTransport$death$1 = 0;
            this.finishReservation(p0);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_leaveLevel_5(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.leaveLevel(event);
   }

   public final void leaveLevel(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (!event.getLevel().isClientSide) {
         for (FixedWingPilotIntentTransport.Session session : sessions.values()) {
            FixedWingPilotIntentTransport.ReservedInput var10000 = session.getReservedInput();
            if (var10000 != null) {
               FixedWingPilotIntentTransport.ReservedInput owner = var10000;
               if (owner.getVehicle().get() == event.getEntity() || owner.getPlayer().get() == event.getEntity()) {
                  ServerPlayer player = owner.getPlayer().get();
                  if (!event.getEntity().isRemoved() && player != null) {
                     Intrinsics.checkNotNull(session);
                     if (this.reservationValid(player, session, System.nanoTime())) {
                        continue;
                     }
                  }

                  Intrinsics.checkNotNull(session);
                  this.finishReservation(session);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopping_6(@NotNull ServerStoppingEvent event) {
      INSTANCE.stopping(event);
   }

   public final void stopping(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Collection var10000 = sessions.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      Iterable $this$forEach$iv = var10000;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         FixedWingPilotIntentTransport.Session p0 = (FixedWingPilotIntentTransport.Session)element$iv;
         int $i$a$_forEach_FixedWingPilotIntentTransport$stopping$1 = 0;
         this.finishReservation(p0);
      }
   }

   @SubscribeEvent
   public static void __sub_stopped_7(@NotNull ServerStoppedEvent event) {
      INSTANCE.stopped(event);
   }

   public final void stopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Collection var10000 = sessions.values();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-values>(...)");
      Iterable $this$forEach$iv = var10000;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$forEach$iv) {
         FixedWingPilotIntentTransport.Session p0 = (FixedWingPilotIntentTransport.Session)element$iv;
         int $i$a$_forEach_FixedWingPilotIntentTransport$stopped$1 = 0;
         this.finishReservation(p0);
      }

      sessions.clear();
   }

      private static final class ReservedInput {
      @NotNull
      private final FixedWingPilotInputReservation token;
      @NotNull
      private final FixedWingPilotInputIdentity<Connection, ServerPlayer, VehicleEntity, Level> identity;

      public ReservedInput(@NotNull FixedWingPilotInputReservation token, @NotNull ServerPlayer player, @NotNull VehicleEntity vehicle) {
         super();
         Intrinsics.checkNotNullParameter(token, "token");
         Intrinsics.checkNotNullParameter(player, "player");
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         this.token = token;
         Connection var10003 = player.connection.connection;
         Intrinsics.checkNotNullExpressionValue(player.connection.connection, "connection");
         Level var10006 = vehicle.level();
         Intrinsics.checkNotNullExpressionValue(var10006, "level(...)");
         this.identity = new FixedWingPilotInputIdentity<>(var10003, player, vehicle, var10006);
      }

      @NotNull
      public final FixedWingPilotInputReservation getToken() {
         return this.token;
      }

      @NotNull
      public final FixedWingPilotInputIdentity<Connection, ServerPlayer, VehicleEntity, Level> getIdentity() {
         return this.identity;
      }

      @NotNull
      public final WeakReference<ServerPlayer> getPlayer() {
         return this.identity.getOperator();
      }

      @NotNull
      public final WeakReference<VehicleEntity> getVehicle() {
         return this.identity.getVehicle();
      }
   }

      private static final class Session {
      @NotNull
      private final FixedWingPilotIntentMailbox mailbox = new FixedWingPilotIntentMailbox();
      @Nullable
      private FixedWingPilotIntentKey key;
      private long epoch;
      @Nullable
      private FixedWingPilotIntentSnapshot lastPublished;
      private long lastPublishTick = Long.MIN_VALUE;
      @Nullable
      private FixedWingPilotIntentTransport.ReservedInput reservedInput;

      public Session() {
      }

      @NotNull
      public final FixedWingPilotIntentMailbox getMailbox() {
         return this.mailbox;
      }

      @Nullable
      public final FixedWingPilotIntentKey getKey() {
         return this.key;
      }

      public final void setKey(@Nullable FixedWingPilotIntentKey var1) {
         this.key = var1;
      }

      public final long getEpoch() {
         return this.epoch;
      }

      public final void setEpoch(long var1) {
         this.epoch = var1;
      }

      @Nullable
      public final FixedWingPilotIntentSnapshot getLastPublished() {
         return this.lastPublished;
      }

      public final void setLastPublished(@Nullable FixedWingPilotIntentSnapshot var1) {
         this.lastPublished = var1;
      }

      public final long getLastPublishTick() {
         return this.lastPublishTick;
      }

      public final void setLastPublishTick(long var1) {
         this.lastPublishTick = var1;
      }

      @Nullable
      public final FixedWingPilotIntentTransport.ReservedInput getReservedInput() {
         return this.reservedInput;
      }

      public final void setReservedInput(@Nullable FixedWingPilotIntentTransport.ReservedInput var1) {
         this.reservedInput = var1;
      }
   }
}
