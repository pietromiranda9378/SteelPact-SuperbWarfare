package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleFcsZeroState;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleFcsZeroStatus;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.VehicleGeometricZeroDistanceAckMessage;
import com.atsuishio.superbwarfare.network.message.send.SetVehicleGeometricZeroDistanceMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.UUID;
import java.util.WeakHashMap;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public final class VehicleGeometricZeroDistanceTransport {
   @NotNull
   public static final VehicleGeometricZeroDistanceTransport INSTANCE = new VehicleGeometricZeroDistanceTransport();
   public static final int MAX_SEAT_INDEX = 2047;
   public static final double MAX_FCS_ZERO_RANGE_BLOCKS = 8192.0;
   public static final double MAX_FCS_ZERO_ELEVATION_DEGREES = 180.0;
   @NotNull
   private static final WeakHashMap<Connection, Long> lastAcceptedSequence = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<Connection, Long> pending = new WeakHashMap<>();

   private VehicleGeometricZeroDistanceTransport() {
   }

   @JvmStatic
   public static final synchronized boolean admit(@NotNull ServerPlayer player, @NotNull SetVehicleGeometricZeroDistanceMessage message) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(message, "message");
      Integer requestedDistance = message.getRequestedDistanceBlocks();
      if (player.isAlive() && !player.isSpectator() && !player.isRemoved()) {
         if (message.getVehicleId() >= 0) {
            int vehicle = message.getSeatIndex();
            if ((0 <= vehicle ? vehicle < 2048 : false)
               && message.getSelectedWeaponIndex() >= 0
               && message.getRequestSequence() > 0L
               && (requestedDistance == null || VehicleAimProfile.Companion.isSupportedGeometricZeroDistance(requestedDistance))) {
               Entity profile = player.getVehicle();
               VehicleEntity var10000 = profile instanceof VehicleEntity ? (VehicleEntity)profile : null;
               if ((profile instanceof VehicleEntity ? (VehicleEntity)profile : null) == null) {
                  return false;
               }

               VehicleEntity vehiclex = var10000;
               if (vehiclex.getId() == message.getVehicleId()
                  && Intrinsics.areEqual(vehiclex.getUUID(), message.getVehicleUuid())
                  && vehiclex.level() == player.level()
                  && Intrinsics.areEqual(vehiclex.level().dimension().location(), message.getDimension())
                  && !vehiclex.isRemoved()
                  && !vehiclex.isWreck()) {
                  if (vehiclex.getSeatIndex((Entity)player) == message.getSeatIndex()
                     && vehiclex.getNthEntity(message.getSeatIndex()) == player
                     && vehiclex.getTurretControllerIndex() == message.getSeatIndex()
                     && vehiclex.getNthEntity(vehiclex.getTurretControllerIndex()) == player) {
                     int selectedWeaponIndex = vehiclex.getSelectedWeapon(message.getSeatIndex());
                     if (selectedWeaponIndex == message.getSelectedWeaponIndex() && vehiclex.resolveVehicleFlightStrategy() == null) {
                        VehicleAimProfile hasFcs = vehiclex.resolveVehicleAimProfile(message.getSeatIndex(), selectedWeaponIndex);
                        if (hasFcs != null) {
                           int $i$a$_takeIf_VehicleGeometricZeroDistanceTransport$admit$profile$1 = 0;
                           VehicleAimProfile connection = hasFcs.getChannel() == VehicleAimChannel.TURRET
                                 && hasFcs.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM
                              ? hasFcs
                              : null;
                           if (connection != null) {
                              boolean hasFcsx = VehicleLaserRangefinder.INSTANCE.enabled(vehiclex, message.getSeatIndex(), selectedWeaponIndex);
                              if ((!hasFcsx || requestedDistance == null) && (hasFcsx || requestedDistance != null)) {
                                 Connection connectionx = player.connection.connection;
                                 Long previous = lastAcceptedSequence.get(connectionx);
                                 if (previous != null && message.getRequestSequence() <= previous) {
                                    return false;
                                 }

                                 if (pending.containsKey(connectionx)) {
                                    return false;
                                 }

                                 if (hasFcsx) {
                                    lastAcceptedSequence.put(connectionx, message.getRequestSequence());
                                    pending.put(connectionx, message.getRequestSequence());
                                    vehiclex.requestVehicleFcsZeroAsync((Entity)player, message.getRequestSequence())
                                       .whenComplete((_a0, _a1) -> VehicleGeometricZeroDistanceTransport.admit$lambda$4(player, connectionx, vehiclex, message, (VehicleFcsZeroState)_a0, (Throwable)_a1));
                                    return true;
                                 }

                                 if (requestedDistance != null) {
                                    int distance = requestedDistance;
                                    if (!vehiclex.setVehicleGeometricZeroDistance((Entity)player, distance)) {
                                       return false;
                                    }

                                    VehicleGeometricZeroDistanceAckMessage acknowledgement = INSTANCE.manualAcknowledgement(player, vehiclex, message, distance);
                                    lastAcceptedSequence.put(connectionx, message.getRequestSequence());
                                    MinecraftUtil.sendPacketTo((Player)player, acknowledgement);
                                    return true;
                                 }

                                 return false;
                              }

                              return false;
                           }
                        }

                        return false;
                     }

                     return false;
                  }

                  return false;
               }

               return false;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private final VehicleGeometricZeroDistanceAckMessage manualAcknowledgement(
      ServerPlayer player, VehicleEntity vehicle, SetVehicleGeometricZeroDistanceMessage message, int distance
   ) {
      int var10002 = vehicle.getId();
      UUID var10003 = vehicle.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
      ResourceLocation var10004 = vehicle.level().dimension().location();
      Intrinsics.checkNotNullExpressionValue(var10004, "location(...)");
      return new VehicleGeometricZeroDistanceAckMessage(
         var10002,
         var10003,
         var10004,
         player.getUUID(),
         message.getSeatIndex(),
         message.getSelectedWeaponIndex(),
         message.getRequestSequence(),
         0L,
         0L,
         vehicle.level().getGameTime(),
         VehicleGeometricZeroWireStatus.MANUAL,
         distance,
         null,
         null,
         -1,
         -1L
      );
   }

   private final VehicleGeometricZeroDistanceAckMessage fcsAcknowledgement(
      ServerPlayer player, VehicleEntity vehicle, SetVehicleGeometricZeroDistanceMessage message, VehicleFcsZeroState state
   ) {
      if (Intrinsics.areEqual(state.getVehicleUuid(), vehicle.getUUID())
         && state.getRequestSequence() == message.getRequestSequence()
         && (state.getOperatorUuid() == null || Intrinsics.areEqual(state.getOperatorUuid(), player.getUUID()))
         && (state.getSeatIndex() < 0 || state.getSeatIndex() == message.getSeatIndex())
         && (state.getSelectedWeaponIndex() < 0 || state.getSelectedWeaponIndex() == message.getSelectedWeaponIndex())
         && this.wireSafe(state)) {
         UUID var10000 = state.getOperatorUuid();
         if (var10000 == null) {
            var10000 = player.getUUID();
         }

         UUID operatorUuid = var10000;
         int seatIndex = state.getSeatIndex() >= 0 ? state.getSeatIndex() : message.getSeatIndex();
         int selectedWeaponIndex = state.getSelectedWeaponIndex() >= 0 ? state.getSelectedWeaponIndex() : message.getSelectedWeaponIndex();
         int var10002 = vehicle.getId();
         UUID var10003 = vehicle.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
         ResourceLocation var10004 = vehicle.level().dimension().location();
         Intrinsics.checkNotNullExpressionValue(var10004, "location(...)");
         return new VehicleGeometricZeroDistanceAckMessage(
            var10002,
            var10003,
            var10004,
            operatorUuid,
            seatIndex,
            selectedWeaponIndex,
            state.getRequestSequence(),
            state.getRevision(),
            state.getContextEpoch(),
            state.getAuthoritativeServerTick(),
            this.wireStatus(state.getStatus()),
            null,
            state.getMeasuredRangeBlocks(),
            state.getElevationOffsetDegrees(),
            state.getSourceTransformSequence(),
            state.getSourceTransformServerTick()
         );
      } else {
         return null;
      }
   }

   private final VehicleGeometricZeroWireStatus wireStatus(VehicleFcsZeroStatus status) {
      return switch (status) {
         case INACTIVE -> VehicleGeometricZeroWireStatus.INACTIVE;
         case UNSUPPORTED -> VehicleGeometricZeroWireStatus.UNSUPPORTED;
         case NO_BLOCK_HIT -> VehicleGeometricZeroWireStatus.NO_BLOCK_HIT;
         case NO_SOLUTION -> VehicleGeometricZeroWireStatus.NO_SOLUTION;
         case SOLUTION -> VehicleGeometricZeroWireStatus.SOLUTION;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private final boolean wireSafe(VehicleFcsZeroState state) {
      if (state.getRequestSequence() > 0L
         && state.getRevision() >= 0L
         && state.getContextEpoch() >= 0L
         && state.getAuthoritativeServerTick() >= 0L
         && state.getSourceTransformServerTick() >= -1L) {
         Double range = state.getMeasuredRangeBlocks();
         if (range != null) {
            double elevation = range;
            if (Double.isInfinite(elevation) || Double.isNaN(elevation) || range < 0.0 || range > 8192.0) {
               return false;
            }
         }

         Double elevation = state.getElevationOffsetDegrees();
         if (elevation != null) {
            double var4 = elevation;
            if (Double.isInfinite(var4) || Double.isNaN(var4) || Math.abs(elevation) > 180.0) {
               return false;
            }
         }
         return switch (state.getStatus()) {
            case INACTIVE, NO_BLOCK_HIT -> range == null && elevation == null;
            case UNSUPPORTED -> elevation == null;
            case NO_SOLUTION -> range != null && elevation == null;
            case SOLUTION -> range != null && elevation != null;
            default -> throw new NoWhenBranchMatchedException();
         };
      } else {
         return false;
      }
   }

   // $VF: Extended synchronized range to monitorexit
   private static final void admit$lambda$4$lambda$3(
      ServerPlayer $player,
      Connection $connection,
      Throwable $error,
      VehicleFcsZeroState $result,
      VehicleEntity $vehicle,
      SetVehicleGeometricZeroDistanceMessage $message
   ) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($message, "$message");
      VehicleGeometricZeroDistanceTransport var7 = INSTANCE;
      synchronized (var7) {
         int $i$a$_synchronized_VehicleGeometricZeroDistanceTransport$admit$1$1$1 = 0;
         Long var12 = pending.remove($connection);
      }

      if ($player.connection.connection == $connection) {
         VehicleFcsZeroState var13;
         if ($error == null && $result != null) {
            var13 = $result;
         } else {
            VehicleFcsZeroState.Companion var10000 = VehicleFcsZeroState.Companion;
            UUID var10001 = $vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
            var13 = var10000.inactive(var10001, 0L, 0L, $vehicle.level().getGameTime(), $message.getRequestSequence());
         }

         VehicleFcsZeroState completed = var13;
         VehicleGeometricZeroDistanceAckMessage var14 = INSTANCE.fcsAcknowledgement($player, $vehicle, $message, completed);
         if (var14 != null) {
            VehicleGeometricZeroDistanceAckMessage it = var14;
            int $i$a$_let_VehicleGeometricZeroDistanceTransport$admit$1$1$2 = 0;
            MinecraftUtil.sendPacketTo((Player)$player, it);
         }
      }
   }

   private static final Unit admit$lambda$4(
      ServerPlayer $player,
      Connection $connection,
      VehicleEntity $vehicle,
      SetVehicleGeometricZeroDistanceMessage $message,
      VehicleFcsZeroState result,
      Throwable error
   ) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($message, "$message");
      $player.server.execute(() -> VehicleGeometricZeroDistanceTransport.admit$lambda$4$lambda$3($player, $connection, error, result, $vehicle, $message));
      return Unit.INSTANCE;
   }

   private static final void admit$lambda$5(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      $tmp0.invoke(p0, p1);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleFcsZeroStatus.values().length];

         try {
            var0[VehicleFcsZeroStatus.INACTIVE.ordinal()] = 1;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleFcsZeroStatus.UNSUPPORTED.ordinal()] = 2;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleFcsZeroStatus.NO_BLOCK_HIT.ordinal()] = 3;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleFcsZeroStatus.NO_SOLUTION.ordinal()] = 4;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleFcsZeroStatus.SOLUTION.ordinal()] = 5;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
