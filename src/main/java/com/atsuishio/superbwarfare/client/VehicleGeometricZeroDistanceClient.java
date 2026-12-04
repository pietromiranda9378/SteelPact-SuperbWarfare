package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimMode;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleLaserRangefinder;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus;
import com.atsuishio.superbwarfare.network.message.receive.VehicleGeometricZeroDistanceAckMessage;
import com.atsuishio.superbwarfare.network.message.send.SetVehicleGeometricZeroDistanceMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class VehicleGeometricZeroDistanceClient {
   @NotNull
   public static final VehicleGeometricZeroDistanceClient INSTANCE = new VehicleGeometricZeroDistanceClient();
   public static final int DEFAULT_DISTANCE_BLOCKS = 100;
   public static final double MAX_FCS_ZERO_RANGE_BLOCKS = 8192.0;
   public static final double MAX_FCS_ZERO_ELEVATION_DEGREES = 180.0;
   @Nullable
   private static ClientPacketListener observedConnection;
   private static long nextSequence;
   @Nullable
   private static VehicleGeometricZeroDistanceClient.State state;

   private VehicleGeometricZeroDistanceClient() {
   }

   @JvmStatic
   public static final boolean requestCycle(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      Minecraft minecraft = Minecraft.getInstance();
      ClientPacketListener var10000 = minecraft.getConnection();
      if (var10000 == null) {
         return false;
      } else {
         ClientPacketListener connection = var10000;
         if (minecraft.player != player) {
            return false;
         } else {
            VehicleGeometricZeroDistanceClient.Context var9 = INSTANCE.contextOf(player);
            if (var9 == null) {
               VehicleGeometricZeroDistanceClient $this$requestCycle_u24lambda_u240 = INSTANCE;
               int $i$a$_run_VehicleGeometricZeroDistanceClient$requestCycle$context$1 = 0;
               $this$requestCycle_u24lambda_u240.resetContext();
               return false;
            } else {
               VehicleGeometricZeroDistanceClient.Context context = var9;
               INSTANCE.observeConnection(connection);
               VehicleGeometricZeroDistanceClient.State var10 = INSTANCE.ensureState(context);
               if (var10 == null) {
                  return false;
               } else {
                  VehicleGeometricZeroDistanceClient.State current = var10;
                  if (current.getPendingFcsSequence() != null) {
                     return false;
                  } else if (nextSequence == Long.MAX_VALUE) {
                     return false;
                  } else {
                     nextSequence++;
                     current.setLastSentSequence(nextSequence);
                     Integer var11;
                     if (context.getHasFcs()) {
                        current.setPendingDistance(null);
                        current.setFcsState(null);
                        current.setPendingFcsSequence(nextSequence);
                        var11 = null;
                     } else {
                        current.setPendingFcsSequence(null);
                        VehicleGeometricZeroDistanceClient var12 = INSTANCE;
                        Integer var10001 = current.getPendingDistance();
                        int value = var12.nextDistance(var10001 != null ? var10001 : current.getAuthoritativeDistance());
                        current.setPendingDistance(value);
                        var11 = value;
                     }

                     Integer requested = var11;
                     MinecraftUtil.sendPacketToServer(
                        new SetVehicleGeometricZeroDistanceMessage(
                           context.getVehicleId(),
                           context.getVehicleUuid(),
                           context.getDimension(),
                           context.getSeatIndex(),
                           context.getSelectedWeaponIndex(),
                           requested,
                           nextSequence
                        )
                     );
                     return true;
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final Integer activeDistance(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      VehicleGeometricZeroDistanceClient.Context var10000 = INSTANCE.currentContext(player);
      if (var10000 == null) {
         return null;
      } else {
         VehicleGeometricZeroDistanceClient.Context context = var10000;
         VehicleGeometricZeroDistanceClient.State var3 = INSTANCE.ensureState(context);
         if (var3 == null) {
            return null;
         } else {
            VehicleGeometricZeroDistanceClient.State current = var3;
            if (context.getHasFcs()) {
               return null;
            } else {
               Integer var4 = current.getPendingDistance();
               return var4 != null ? var4 : current.getAuthoritativeDistance();
            }
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleGeometricZeroDistanceClient.ActiveFcsView activeFcsState(@NotNull Player player) {
      Intrinsics.checkNotNullParameter(player, "player");
      VehicleGeometricZeroDistanceClient.Context var10000 = INSTANCE.currentContext(player);
      if (var10000 == null) {
         return null;
      } else {
         VehicleGeometricZeroDistanceClient.Context context = var10000;
         if (!context.getHasFcs()) {
            return null;
         } else {
            VehicleGeometricZeroDistanceClient.State var7 = INSTANCE.ensureState(context);
            if (var7 == null) {
               return null;
            } else {
               VehicleGeometricZeroDistanceClient.State current = var7;
               VehicleGeometricZeroDistanceClient.ActiveFcsView var8 = current.getFcsState();
               if (var8 == null) {
                  return null;
               } else {
                  VehicleGeometricZeroDistanceClient.ActiveFcsView view = var8;
                  if (view.getStatus() != VehicleGeometricZeroWireStatus.INACTIVE) {
                     Long var9 = current.getPendingFcsSequence();
                     boolean var10;
                     if (var9 != null) {
                        long it = var9.longValue();
                        int $i$a$_let_VehicleGeometricZeroDistanceClient$activeFcsState$1 = 0;
                        var10 = view.getRequestSequence() < it;
                     } else {
                        var10 = false;
                     }

                     if (!var10 && INSTANCE.matches(view, context, current)) {
                        return view;
                     }
                  }

                  return null;
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void accept(@NotNull VehicleGeometricZeroDistanceAckMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      Minecraft minecraft = Minecraft.getInstance();
      ClientPacketListener var10000 = minecraft.getConnection();
      if (var10000 == null) {
         VehicleGeometricZeroDistanceClient $this$accept_u24lambda_u242 = INSTANCE;
         int $i$a$_run_VehicleGeometricZeroDistanceClient$accept$connection$1 = 0;
         clear();
      } else {
         ClientPacketListener connection = var10000;
         INSTANCE.observeConnection(connection);
         if (minecraft.player == null) {
            VehicleGeometricZeroDistanceClient $this$accept_u24lambda_u243 = INSTANCE;
            int $i$a$_run_VehicleGeometricZeroDistanceClient$accept$player$1 = 0;
            $this$accept_u24lambda_u243.resetContext();
         } else {
            LocalPlayer player = minecraft.player;
            VehicleGeometricZeroDistanceClient.Context var13 = INSTANCE.currentContext((Player)player);
            if (var13 != null) {
               VehicleGeometricZeroDistanceClient.Context context = var13;
               VehicleGeometricZeroDistanceClient.State var14 = INSTANCE.ensureState(context);
               if (var14 != null) {
                  VehicleGeometricZeroDistanceClient.State current = var14;
                  if (INSTANCE.messageContextMatches(message, context)
                     && Intrinsics.areEqual(message.getOperatorUuid(), context.getPlayerUuid())
                     && message.getRequestSequence() > current.getLastAcknowledgedSequence()
                     && message.getRequestSequence() <= current.getLastSentSequence()
                     && INSTANCE.wireSafe(message)) {
                     switch (message.getStatus()) {
                        case MANUAL:
                           if (context.getHasFcs() || message.getDistanceBlocks() == null) {
                              return;
                           }

                           current.setAuthoritativeDistance(message.getDistanceBlocks());
                           current.setPendingFcsSequence(null);
                           if (message.getRequestSequence() == current.getLastSentSequence()) {
                              current.setPendingDistance(null);
                           }
                           break;
                        case INACTIVE:
                        case UNSUPPORTED:
                        case NO_BLOCK_HIT:
                        case NO_SOLUTION:
                        case SOLUTION:
                           if (!context.getHasFcs() || message.getDistanceBlocks() != null) {
                              return;
                           }

                           Long pending = current.getPendingFcsSequence();
                           if (pending != null && message.getRequestSequence() < pending) {
                              return;
                           }

                           current.setFcsState(
                              message.getStatus() == VehicleGeometricZeroWireStatus.INACTIVE
                                 ? null
                                 : new VehicleGeometricZeroDistanceClient.ActiveFcsView(
                                    message.getVehicleId(),
                                    message.getVehicleUuid(),
                                    message.getDimension(),
                                    message.getOperatorUuid(),
                                    message.getSeatIndex(),
                                    message.getSelectedWeaponIndex(),
                                    message.getRequestSequence(),
                                    message.getRevision(),
                                    message.getContextEpoch(),
                                    message.getAuthoritativeServerTick(),
                                    message.getStatus(),
                                    message.getMeasuredRangeBlocks(),
                                    message.getElevationOffsetDegrees(),
                                    message.getSourceTransformSequence(),
                                    message.getSourceTransformServerTick()
                                 )
                           );
                           long var9 = message.getRequestSequence();
                           if (pending != null && pending == var9) {
                              current.setPendingFcsSequence(null);
                           }
                           break;
                        default:
                           throw new NoWhenBranchMatchedException();
                     }

                     current.setLastAcknowledgedSequence(message.getRequestSequence());
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void clear() {
      observedConnection = null;
      nextSequence = 0L;
      state = null;
   }

   private final void resetContext() {
      state = null;
   }

   private final VehicleGeometricZeroDistanceClient.Context currentContext(Player player) {
      Minecraft minecraft = Minecraft.getInstance();
      ClientPacketListener var10000 = minecraft.getConnection();
      if (var10000 == null) {
         VehicleGeometricZeroDistanceClient $this$currentContext_u24lambda_u244 = this;
         int $i$a$_run_VehicleGeometricZeroDistanceClient$currentContext$connection$1 = 0;
         clear();
         return null;
      } else {
         ClientPacketListener connection = var10000;
         if (minecraft.player != player) {
            this.resetContext();
            return null;
         } else {
            this.observeConnection(connection);
            VehicleGeometricZeroDistanceClient.Context var8 = this.contextOf(player);
            if (var8 == null) {
               VehicleGeometricZeroDistanceClient $this$currentContext_u24lambda_u245 = this;
               int $i$a$_run_VehicleGeometricZeroDistanceClient$currentContext$1 = 0;
               $this$currentContext_u24lambda_u245.resetContext();
               var8 = null;
            }

            return var8;
         }
      }
   }

   private final VehicleGeometricZeroDistanceClient.Context contextOf(Player player) {
      Entity selectedWeaponIndex = player.getVehicle();
      VehicleEntity var10000 = selectedWeaponIndex instanceof VehicleEntity ? (VehicleEntity)selectedWeaponIndex : null;
      if ((selectedWeaponIndex instanceof VehicleEntity ? (VehicleEntity)selectedWeaponIndex : null) == null) {
         return null;
      } else {
         VehicleEntity vehicle = var10000;
         if (player.isAlive()
            && !player.isSpectator()
            && !player.isRemoved()
            && !vehicle.isRemoved()
            && !vehicle.isWreck()
            && vehicle.level() == player.level()
            && vehicle.resolveVehicleFlightStrategy() == null) {
            int seatIndex = vehicle.getSeatIndex((Entity)player);
            if (seatIndex >= 0
               && vehicle.getNthEntity(seatIndex) == player
               && vehicle.getTurretControllerIndex() == seatIndex
               && vehicle.getNthEntity(vehicle.getTurretControllerIndex()) == player) {
               int selectedWeaponIndexx = vehicle.getSelectedWeapon(seatIndex);
               VehicleAimProfile var6 = vehicle.getVehicleAimPresentationProfile((Entity)player, VehicleAimChannel.TURRET);
               if (var6 != null) {
                  int $i$a$_takeIf_VehicleGeometricZeroDistanceClient$contextOf$profile$1 = 0;
                  VehicleAimProfile var7 = var6.getDefaultMode() == VehicleAimMode.PLAYER_LOOK_AIM ? var6 : null;
                  if (var7 != null) {
                     Level var10002 = vehicle.level();
                     Intrinsics.checkNotNullExpressionValue(var10002, "level(...)");
                     ResourceLocation var10003 = vehicle.level().dimension().location();
                     Intrinsics.checkNotNullExpressionValue(var10003, "location(...)");
                     UUID var10004 = player.getUUID();
                     Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
                     int var10005 = vehicle.getId();
                     UUID var10006 = vehicle.getUUID();
                     Intrinsics.checkNotNullExpressionValue(var10006, "getUUID(...)");
                     return new VehicleGeometricZeroDistanceClient.Context(
                        var10002,
                        var10003,
                        var10004,
                        var10005,
                        var10006,
                        seatIndex,
                        selectedWeaponIndexx,
                        var7,
                        VehicleLaserRangefinder.INSTANCE.enabled(vehicle, seatIndex, selectedWeaponIndexx)
                     );
                  }
               }

               return null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   private final void observeConnection(ClientPacketListener connection) {
      if (observedConnection != connection) {
         observedConnection = connection;
         nextSequence = 0L;
         state = null;
      }
   }

   private final VehicleGeometricZeroDistanceClient.State ensureState(VehicleGeometricZeroDistanceClient.Context context) {
      VehicleGeometricZeroDistanceClient.State previous = state;
      if (previous == null) {
         VehicleGeometricZeroDistanceClient.State var7 = this.freshState(context);
         int $i$a$_also_VehicleGeometricZeroDistanceClient$ensureState$1 = 0;
         state = var7;
         return var7;
      } else if (previous.getContext().getLevel() != context.getLevel()
         || !Intrinsics.areEqual(previous.getContext().getDimension(), context.getDimension())
         || !Intrinsics.areEqual(previous.getContext().getPlayerUuid(), context.getPlayerUuid())
         || previous.getContext().getVehicleId() != context.getVehicleId()
         || !Intrinsics.areEqual(previous.getContext().getVehicleUuid(), context.getVehicleUuid())
         || previous.getContext().getSeatIndex() != context.getSeatIndex()) {
         VehicleGeometricZeroDistanceClient.State var6 = this.freshState(context);
         int $i$a$_also_VehicleGeometricZeroDistanceClient$ensureState$2 = 0;
         state = var6;
         return var6;
      } else if (this.compatible(previous.getContext().getProfile(), context.getProfile()) && previous.getContext().getHasFcs() == context.getHasFcs()) {
         if (previous.getContext().getSelectedWeaponIndex() != context.getSelectedWeaponIndex()) {
            previous.setLastSentSequence(Math.max(previous.getLastSentSequence(), nextSequence));
            previous.setLastAcknowledgedSequence(Math.max(previous.getLastAcknowledgedSequence(), nextSequence));
            previous.setPendingDistance(null);
            previous.setFcsState(null);
            previous.setPendingFcsSequence(null);
         }

         previous.setContext(context);
         return previous;
      } else {
         VehicleGeometricZeroDistanceClient.State var3 = this.freshState(context);
         int $i$a$_also_VehicleGeometricZeroDistanceClient$ensureState$3 = 0;
         state = var3;
         return var3;
      }
   }

   private final VehicleGeometricZeroDistanceClient.State freshState(VehicleGeometricZeroDistanceClient.Context context) {
      return new VehicleGeometricZeroDistanceClient.State(context, 0, null, null, null, nextSequence, nextSequence, 30, null);
   }

   private final boolean messageContextMatches(VehicleGeometricZeroDistanceAckMessage message, VehicleGeometricZeroDistanceClient.Context context) {
      return message.getVehicleId() == context.getVehicleId()
         && Intrinsics.areEqual(message.getVehicleUuid(), context.getVehicleUuid())
         && Intrinsics.areEqual(message.getDimension(), context.getDimension())
         && message.getSeatIndex() == context.getSeatIndex()
         && message.getSelectedWeaponIndex() == context.getSelectedWeaponIndex();
   }

   private final boolean matches(
      VehicleGeometricZeroDistanceClient.ActiveFcsView message,
      VehicleGeometricZeroDistanceClient.Context context,
      VehicleGeometricZeroDistanceClient.State current
   ) {
      return message.getVehicleId() == context.getVehicleId()
         && Intrinsics.areEqual(message.getVehicleUuid(), context.getVehicleUuid())
         && Intrinsics.areEqual(message.getDimension(), context.getDimension())
         && Intrinsics.areEqual(message.getOperatorUuid(), context.getPlayerUuid())
         && message.getSeatIndex() == context.getSeatIndex()
         && message.getSelectedWeaponIndex() == context.getSelectedWeaponIndex()
         && message.getRequestSequence() <= current.getLastSentSequence()
         && message.getRequestSequence() == current.getLastAcknowledgedSequence();
   }

   private final boolean wireSafe(VehicleGeometricZeroDistanceAckMessage message) {
      if (message.getRequestSequence() <= 0L
         || message.getRevision() < 0L
         || message.getContextEpoch() < 0L
         || message.getAuthoritativeServerTick() < 0L
         || message.getSourceTransformServerTick() < -1L) {
         return false;
      } else if (message.getDistanceBlocks() != null && !VehicleAimProfile.Companion.isSupportedGeometricZeroDistance(message.getDistanceBlocks())) {
         return false;
      } else {
         Double range = message.getMeasuredRangeBlocks();
         if (range != null) {
            double elevation = range;
            if (Double.isInfinite(elevation) || Double.isNaN(elevation) || range < 0.0 || range > 8192.0) {
               return false;
            }
         }

         Double elevation = message.getElevationOffsetDegrees();
         if (elevation != null) {
            double var4 = elevation;
            if (Double.isInfinite(var4) || Double.isNaN(var4) || Math.abs(elevation) > 180.0) {
               return false;
            }
         }
         return switch (message.getStatus()) {
            case MANUAL -> message.getDistanceBlocks() != null
               && message.getMeasuredRangeBlocks() == null
               && message.getElevationOffsetDegrees() == null
               && message.getSourceTransformSequence() == -1
               && message.getSourceTransformServerTick() == -1L;
            case INACTIVE, NO_BLOCK_HIT -> message.getDistanceBlocks() == null && range == null && elevation == null;
            case UNSUPPORTED -> message.getDistanceBlocks() == null && elevation == null;
            case NO_SOLUTION -> message.getDistanceBlocks() == null && range != null && elevation == null;
            case SOLUTION -> message.getDistanceBlocks() == null && range != null && elevation != null;
            default -> throw new NoWhenBranchMatchedException();
         };
      }
   }

   private final boolean compatible(VehicleAimProfile previous, VehicleAimProfile selected) {
      return previous.getChannel() == selected.getChannel()
         && previous.getYawRateDegreesPerSecond() == selected.getYawRateDegreesPerSecond()
         && previous.getPitchRateDegreesPerSecond() == selected.getPitchRateDegreesPerSecond()
         && previous.getMinYaw() == selected.getMinYaw()
         && previous.getMaxYaw() == selected.getMaxYaw()
         && previous.getMinPitch() == selected.getMinPitch()
         && previous.getMaxPitch() == selected.getMaxPitch()
         && previous.getSoftYawLimitDegrees() == selected.getSoftYawLimitDegrees()
         && previous.getSoftPitchLimitDegrees() == selected.getSoftPitchLimitDegrees()
         && previous.getDefaultMode() == selected.getDefaultMode()
         && previous.getSnapToNeutralWhenInactive() == selected.getSnapToNeutralWhenInactive()
         && previous.getNeutralYaw() == selected.getNeutralYaw()
         && previous.getNeutralPitch() == selected.getNeutralPitch()
         && previous.getGeometricZeroDistanceBlocks() == selected.getGeometricZeroDistanceBlocks();
   }

   private final int nextDistance(int current) {
      return switch (current) {
         case 50 -> 100;
         case 100 -> 200;
         default -> 50;
      };
   }

      public static final class ActiveFcsView {
      private final int vehicleId;
      @NotNull
      private final UUID vehicleUuid;
      @NotNull
      private final ResourceLocation dimension;
      @NotNull
      private final UUID operatorUuid;
      private final int seatIndex;
      private final int selectedWeaponIndex;
      private final long requestSequence;
      private final long revision;
      private final long contextEpoch;
      private final long authoritativeServerTick;
      @NotNull
      private final VehicleGeometricZeroWireStatus status;
      @Nullable
      private final Double measuredRangeBlocks;
      @Nullable
      private final Double elevationOffsetDegrees;
      private final int sourceTransformSequence;
      private final long sourceTransformServerTick;

      public ActiveFcsView(
         int vehicleId,
         @NotNull UUID vehicleUuid,
         @NotNull ResourceLocation dimension,
         @NotNull UUID operatorUuid,
         int seatIndex,
         int selectedWeaponIndex,
         long requestSequence,
         long revision,
         long contextEpoch,
         long authoritativeServerTick,
         @NotNull VehicleGeometricZeroWireStatus status,
         @Nullable Double measuredRangeBlocks,
         @Nullable Double elevationOffsetDegrees,
         int sourceTransformSequence,
         long sourceTransformServerTick
      ) {
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(operatorUuid, "operatorUuid");
         Intrinsics.checkNotNullParameter(status, "status");
         super();
         this.vehicleId = vehicleId;
         this.vehicleUuid = vehicleUuid;
         this.dimension = dimension;
         this.operatorUuid = operatorUuid;
         this.seatIndex = seatIndex;
         this.selectedWeaponIndex = selectedWeaponIndex;
         this.requestSequence = requestSequence;
         this.revision = revision;
         this.contextEpoch = contextEpoch;
         this.authoritativeServerTick = authoritativeServerTick;
         this.status = status;
         this.measuredRangeBlocks = measuredRangeBlocks;
         this.elevationOffsetDegrees = elevationOffsetDegrees;
         this.sourceTransformSequence = sourceTransformSequence;
         this.sourceTransformServerTick = sourceTransformServerTick;
      }

      public final int getVehicleId() {
         return this.vehicleId;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      @NotNull
      public final ResourceLocation getDimension() {
         return this.dimension;
      }

      @NotNull
      public final UUID getOperatorUuid() {
         return this.operatorUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getSelectedWeaponIndex() {
         return this.selectedWeaponIndex;
      }

      public final long getRequestSequence() {
         return this.requestSequence;
      }

      public final long getRevision() {
         return this.revision;
      }

      public final long getContextEpoch() {
         return this.contextEpoch;
      }

      public final long getAuthoritativeServerTick() {
         return this.authoritativeServerTick;
      }

      @NotNull
      public final VehicleGeometricZeroWireStatus getStatus() {
         return this.status;
      }

      @Nullable
      public final Double getMeasuredRangeBlocks() {
         return this.measuredRangeBlocks;
      }

      @Nullable
      public final Double getElevationOffsetDegrees() {
         return this.elevationOffsetDegrees;
      }

      public final int getSourceTransformSequence() {
         return this.sourceTransformSequence;
      }

      public final long getSourceTransformServerTick() {
         return this.sourceTransformServerTick;
      }

      public final int component1() {
         return this.vehicleId;
      }

      @NotNull
      public final UUID component2() {
         return this.vehicleUuid;
      }

      @NotNull
      public final ResourceLocation component3() {
         return this.dimension;
      }

      @NotNull
      public final UUID component4() {
         return this.operatorUuid;
      }

      public final int component5() {
         return this.seatIndex;
      }

      public final int component6() {
         return this.selectedWeaponIndex;
      }

      public final long component7() {
         return this.requestSequence;
      }

      public final long component8() {
         return this.revision;
      }

      public final long component9() {
         return this.contextEpoch;
      }

      public final long component10() {
         return this.authoritativeServerTick;
      }

      @NotNull
      public final VehicleGeometricZeroWireStatus component11() {
         return this.status;
      }

      @Nullable
      public final Double component12() {
         return this.measuredRangeBlocks;
      }

      @Nullable
      public final Double component13() {
         return this.elevationOffsetDegrees;
      }

      public final int component14() {
         return this.sourceTransformSequence;
      }

      public final long component15() {
         return this.sourceTransformServerTick;
      }

      @NotNull
      public final VehicleGeometricZeroDistanceClient.ActiveFcsView copy(
         int vehicleId,
         @NotNull UUID vehicleUuid,
         @NotNull ResourceLocation dimension,
         @NotNull UUID operatorUuid,
         int seatIndex,
         int selectedWeaponIndex,
         long requestSequence,
         long revision,
         long contextEpoch,
         long authoritativeServerTick,
         @NotNull VehicleGeometricZeroWireStatus status,
         @Nullable Double measuredRangeBlocks,
         @Nullable Double elevationOffsetDegrees,
         int sourceTransformSequence,
         long sourceTransformServerTick
      ) {
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(operatorUuid, "operatorUuid");
         Intrinsics.checkNotNullParameter(status, "status");
         return new VehicleGeometricZeroDistanceClient.ActiveFcsView(
            vehicleId,
            vehicleUuid,
            dimension,
            operatorUuid,
            seatIndex,
            selectedWeaponIndex,
            requestSequence,
            revision,
            contextEpoch,
            authoritativeServerTick,
            status,
            measuredRangeBlocks,
            elevationOffsetDegrees,
            sourceTransformSequence,
            sourceTransformServerTick
         );
      }

      // $VF: synthetic method
      public static VehicleGeometricZeroDistanceClient.ActiveFcsView copy$default(
         VehicleGeometricZeroDistanceClient.ActiveFcsView var0,
         int var1,
         UUID var2,
         ResourceLocation var3,
         UUID var4,
         int var5,
         int var6,
         long var7,
         long var9,
         long var11,
         long var13,
         VehicleGeometricZeroWireStatus var15,
         Double var16,
         Double var17,
         int var18,
         long var19,
         int var21,
         Object var22
      ) {
         if ((var21 & 1) != 0) {
            var1 = var0.vehicleId;
         }

         if ((var21 & 2) != 0) {
            var2 = var0.vehicleUuid;
         }

         if ((var21 & 4) != 0) {
            var3 = var0.dimension;
         }

         if ((var21 & 8) != 0) {
            var4 = var0.operatorUuid;
         }

         if ((var21 & 16) != 0) {
            var5 = var0.seatIndex;
         }

         if ((var21 & 32) != 0) {
            var6 = var0.selectedWeaponIndex;
         }

         if ((var21 & 64) != 0) {
            var7 = var0.requestSequence;
         }

         if ((var21 & 128) != 0) {
            var9 = var0.revision;
         }

         if ((var21 & 256) != 0) {
            var11 = var0.contextEpoch;
         }

         if ((var21 & 512) != 0) {
            var13 = var0.authoritativeServerTick;
         }

         if ((var21 & 1024) != 0) {
            var15 = var0.status;
         }

         if ((var21 & 2048) != 0) {
            var16 = var0.measuredRangeBlocks;
         }

         if ((var21 & 4096) != 0) {
            var17 = var0.elevationOffsetDegrees;
         }

         if ((var21 & 8192) != 0) {
            var18 = var0.sourceTransformSequence;
         }

         if ((var21 & 16384) != 0) {
            var19 = var0.sourceTransformServerTick;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9, var11, var13, var15, var16, var17, var18, var19);
      }

      @NotNull
      @Override
      public String toString() {
         return "ActiveFcsView(vehicleId="
            + this.vehicleId
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", dimension="
            + this.dimension
            + ", operatorUuid="
            + this.operatorUuid
            + ", seatIndex="
            + this.seatIndex
            + ", selectedWeaponIndex="
            + this.selectedWeaponIndex
            + ", requestSequence="
            + this.requestSequence
            + ", revision="
            + this.revision
            + ", contextEpoch="
            + this.contextEpoch
            + ", authoritativeServerTick="
            + this.authoritativeServerTick
            + ", status="
            + this.status
            + ", measuredRangeBlocks="
            + this.measuredRangeBlocks
            + ", elevationOffsetDegrees="
            + this.elevationOffsetDegrees
            + ", sourceTransformSequence="
            + this.sourceTransformSequence
            + ", sourceTransformServerTick="
            + this.sourceTransformServerTick
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.vehicleId);
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + this.dimension.hashCode();
         result = result * 31 + this.operatorUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + Integer.hashCode(this.selectedWeaponIndex);
         result = result * 31 + Long.hashCode(this.requestSequence);
         result = result * 31 + Long.hashCode(this.revision);
         result = result * 31 + Long.hashCode(this.contextEpoch);
         result = result * 31 + Long.hashCode(this.authoritativeServerTick);
         result = result * 31 + this.status.hashCode();
         result = result * 31 + (this.measuredRangeBlocks == null ? 0 : this.measuredRangeBlocks.hashCode());
         result = result * 31 + (this.elevationOffsetDegrees == null ? 0 : this.elevationOffsetDegrees.hashCode());
         result = result * 31 + Integer.hashCode(this.sourceTransformSequence);
         return result * 31 + Long.hashCode(this.sourceTransformServerTick);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleGeometricZeroDistanceClient.ActiveFcsView var2)) {
            return false;
         } else if (this.vehicleId != var2.vehicleId) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
            return false;
         } else if (!Intrinsics.areEqual(this.operatorUuid, var2.operatorUuid)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
            return false;
         } else if (this.requestSequence != var2.requestSequence) {
            return false;
         } else if (this.revision != var2.revision) {
            return false;
         } else if (this.contextEpoch != var2.contextEpoch) {
            return false;
         } else if (this.authoritativeServerTick != var2.authoritativeServerTick) {
            return false;
         } else if (this.status != var2.status) {
            return false;
         } else if (!Intrinsics.areEqual(this.measuredRangeBlocks, var2.measuredRangeBlocks)) {
            return false;
         } else if (!Intrinsics.areEqual(this.elevationOffsetDegrees, var2.elevationOffsetDegrees)) {
            return false;
         } else {
            return this.sourceTransformSequence != var2.sourceTransformSequence ? false : this.sourceTransformServerTick == var2.sourceTransformServerTick;
         }
      }
   }

      private static final class Context {
      @NotNull
      private final Level level;
      @NotNull
      private final ResourceLocation dimension;
      @NotNull
      private final UUID playerUuid;
      private final int vehicleId;
      @NotNull
      private final UUID vehicleUuid;
      private final int seatIndex;
      private final int selectedWeaponIndex;
      @NotNull
      private final VehicleAimProfile profile;
      private final boolean hasFcs;

      public Context(
         @NotNull Level level,
         @NotNull ResourceLocation dimension,
         @NotNull UUID playerUuid,
         int vehicleId,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         int selectedWeaponIndex,
         @NotNull VehicleAimProfile profile,
         boolean hasFcs
      ) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(profile, "profile");
         super();
         this.level = level;
         this.dimension = dimension;
         this.playerUuid = playerUuid;
         this.vehicleId = vehicleId;
         this.vehicleUuid = vehicleUuid;
         this.seatIndex = seatIndex;
         this.selectedWeaponIndex = selectedWeaponIndex;
         this.profile = profile;
         this.hasFcs = hasFcs;
      }

      @NotNull
      public final Level getLevel() {
         return this.level;
      }

      @NotNull
      public final ResourceLocation getDimension() {
         return this.dimension;
      }

      @NotNull
      public final UUID getPlayerUuid() {
         return this.playerUuid;
      }

      public final int getVehicleId() {
         return this.vehicleId;
      }

      @NotNull
      public final UUID getVehicleUuid() {
         return this.vehicleUuid;
      }

      public final int getSeatIndex() {
         return this.seatIndex;
      }

      public final int getSelectedWeaponIndex() {
         return this.selectedWeaponIndex;
      }

      @NotNull
      public final VehicleAimProfile getProfile() {
         return this.profile;
      }

      public final boolean getHasFcs() {
         return this.hasFcs;
      }

      @NotNull
      public final Level component1() {
         return this.level;
      }

      @NotNull
      public final ResourceLocation component2() {
         return this.dimension;
      }

      @NotNull
      public final UUID component3() {
         return this.playerUuid;
      }

      public final int component4() {
         return this.vehicleId;
      }

      @NotNull
      public final UUID component5() {
         return this.vehicleUuid;
      }

      public final int component6() {
         return this.seatIndex;
      }

      public final int component7() {
         return this.selectedWeaponIndex;
      }

      @NotNull
      public final VehicleAimProfile component8() {
         return this.profile;
      }

      public final boolean component9() {
         return this.hasFcs;
      }

      @NotNull
      public final VehicleGeometricZeroDistanceClient.Context copy(
         @NotNull Level level,
         @NotNull ResourceLocation dimension,
         @NotNull UUID playerUuid,
         int vehicleId,
         @NotNull UUID vehicleUuid,
         int seatIndex,
         int selectedWeaponIndex,
         @NotNull VehicleAimProfile profile,
         boolean hasFcs
      ) {
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         Intrinsics.checkNotNullParameter(profile, "profile");
         return new VehicleGeometricZeroDistanceClient.Context(
            level, dimension, playerUuid, vehicleId, vehicleUuid, seatIndex, selectedWeaponIndex, profile, hasFcs
         );
      }

      // $VF: synthetic method
      public static VehicleGeometricZeroDistanceClient.Context copy$default(
         VehicleGeometricZeroDistanceClient.Context var0,
         Level var1,
         ResourceLocation var2,
         UUID var3,
         int var4,
         UUID var5,
         int var6,
         int var7,
         VehicleAimProfile var8,
         boolean var9,
         int var10,
         Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.level;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.dimension;
         }

         if ((var10 & 4) != 0) {
            var3 = var0.playerUuid;
         }

         if ((var10 & 8) != 0) {
            var4 = var0.vehicleId;
         }

         if ((var10 & 16) != 0) {
            var5 = var0.vehicleUuid;
         }

         if ((var10 & 32) != 0) {
            var6 = var0.seatIndex;
         }

         if ((var10 & 64) != 0) {
            var7 = var0.selectedWeaponIndex;
         }

         if ((var10 & 128) != 0) {
            var8 = var0.profile;
         }

         if ((var10 & 256) != 0) {
            var9 = var0.hasFcs;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9);
      }

      @NotNull
      @Override
      public String toString() {
         return "Context(level="
            + this.level
            + ", dimension="
            + this.dimension
            + ", playerUuid="
            + this.playerUuid
            + ", vehicleId="
            + this.vehicleId
            + ", vehicleUuid="
            + this.vehicleUuid
            + ", seatIndex="
            + this.seatIndex
            + ", selectedWeaponIndex="
            + this.selectedWeaponIndex
            + ", profile="
            + this.profile
            + ", hasFcs="
            + this.hasFcs
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.level.hashCode();
         result = result * 31 + this.dimension.hashCode();
         result = result * 31 + this.playerUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.vehicleId);
         result = result * 31 + this.vehicleUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.seatIndex);
         result = result * 31 + Integer.hashCode(this.selectedWeaponIndex);
         result = result * 31 + this.profile.hashCode();
         return result * 31 + Boolean.hashCode(this.hasFcs);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleGeometricZeroDistanceClient.Context var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.level, var2.level)) {
            return false;
         } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
            return false;
         } else if (!Intrinsics.areEqual(this.playerUuid, var2.playerUuid)) {
            return false;
         } else if (this.vehicleId != var2.vehicleId) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
            return false;
         } else if (this.seatIndex != var2.seatIndex) {
            return false;
         } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.profile, var2.profile) ? false : this.hasFcs == var2.hasFcs;
         }
      }
   }

      private static final class State {
      @NotNull
      private VehicleGeometricZeroDistanceClient.Context context;
      private int authoritativeDistance;
      @Nullable
      private Integer pendingDistance;
      @Nullable
      private VehicleGeometricZeroDistanceClient.ActiveFcsView fcsState;
      @Nullable
      private Long pendingFcsSequence;
      private long lastSentSequence;
      private long lastAcknowledgedSequence;

      public State(
         @NotNull VehicleGeometricZeroDistanceClient.Context context,
         int authoritativeDistance,
         @Nullable Integer pendingDistance,
         @Nullable VehicleGeometricZeroDistanceClient.ActiveFcsView fcsState,
         @Nullable Long pendingFcsSequence,
         long lastSentSequence,
         long lastAcknowledgedSequence
      ) {
         Intrinsics.checkNotNullParameter(context, "context");
         super();
         this.context = context;
         this.authoritativeDistance = authoritativeDistance;
         this.pendingDistance = pendingDistance;
         this.fcsState = fcsState;
         this.pendingFcsSequence = pendingFcsSequence;
         this.lastSentSequence = lastSentSequence;
         this.lastAcknowledgedSequence = lastAcknowledgedSequence;
      }

      // $VF: synthetic method
      public State(
         VehicleGeometricZeroDistanceClient.Context var1,
         int var2,
         Integer var3,
         VehicleGeometricZeroDistanceClient.ActiveFcsView var4,
         Long var5,
         long var6,
         long var8,
         int var10,
         DefaultConstructorMarker var11
      ) {
         if ((var10 & 2) != 0) {
            var2 = 100;
         }

         if ((var10 & 4) != 0) {
            var3 = null;
         }

         if ((var10 & 8) != 0) {
            var4 = null;
         }

         if ((var10 & 16) != 0) {
            var5 = null;
         }

         if ((var10 & 32) != 0) {
            var6 = 0L;
         }

         if ((var10 & 64) != 0) {
            var8 = 0L;
         }

         this(var1, var2, var3, var4, var5, var6, var8);
      }

      @NotNull
      public final VehicleGeometricZeroDistanceClient.Context getContext() {
         return this.context;
      }

      public final void setContext(@NotNull VehicleGeometricZeroDistanceClient.Context var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.context = <set-?>;
      }

      public final int getAuthoritativeDistance() {
         return this.authoritativeDistance;
      }

      public final void setAuthoritativeDistance(int var1) {
         this.authoritativeDistance = <set-?>;
      }

      @Nullable
      public final Integer getPendingDistance() {
         return this.pendingDistance;
      }

      public final void setPendingDistance(@Nullable Integer var1) {
         this.pendingDistance = <set-?>;
      }

      @Nullable
      public final VehicleGeometricZeroDistanceClient.ActiveFcsView getFcsState() {
         return this.fcsState;
      }

      public final void setFcsState(@Nullable VehicleGeometricZeroDistanceClient.ActiveFcsView var1) {
         this.fcsState = <set-?>;
      }

      @Nullable
      public final Long getPendingFcsSequence() {
         return this.pendingFcsSequence;
      }

      public final void setPendingFcsSequence(@Nullable Long var1) {
         this.pendingFcsSequence = <set-?>;
      }

      public final long getLastSentSequence() {
         return this.lastSentSequence;
      }

      public final void setLastSentSequence(long var1) {
         this.lastSentSequence = <set-?>;
      }

      public final long getLastAcknowledgedSequence() {
         return this.lastAcknowledgedSequence;
      }

      public final void setLastAcknowledgedSequence(long var1) {
         this.lastAcknowledgedSequence = <set-?>;
      }

      @NotNull
      public final VehicleGeometricZeroDistanceClient.Context component1() {
         return this.context;
      }

      public final int component2() {
         return this.authoritativeDistance;
      }

      @Nullable
      public final Integer component3() {
         return this.pendingDistance;
      }

      @Nullable
      public final VehicleGeometricZeroDistanceClient.ActiveFcsView component4() {
         return this.fcsState;
      }

      @Nullable
      public final Long component5() {
         return this.pendingFcsSequence;
      }

      public final long component6() {
         return this.lastSentSequence;
      }

      public final long component7() {
         return this.lastAcknowledgedSequence;
      }

      @NotNull
      public final VehicleGeometricZeroDistanceClient.State copy(
         @NotNull VehicleGeometricZeroDistanceClient.Context context,
         int authoritativeDistance,
         @Nullable Integer pendingDistance,
         @Nullable VehicleGeometricZeroDistanceClient.ActiveFcsView fcsState,
         @Nullable Long pendingFcsSequence,
         long lastSentSequence,
         long lastAcknowledgedSequence
      ) {
         Intrinsics.checkNotNullParameter(context, "context");
         return new VehicleGeometricZeroDistanceClient.State(
            context, authoritativeDistance, pendingDistance, fcsState, pendingFcsSequence, lastSentSequence, lastAcknowledgedSequence
         );
      }

      // $VF: synthetic method
      public static VehicleGeometricZeroDistanceClient.State copy$default(
         VehicleGeometricZeroDistanceClient.State var0,
         VehicleGeometricZeroDistanceClient.Context var1,
         int var2,
         Integer var3,
         VehicleGeometricZeroDistanceClient.ActiveFcsView var4,
         Long var5,
         long var6,
         long var8,
         int var10,
         Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.context;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.authoritativeDistance;
         }

         if ((var10 & 4) != 0) {
            var3 = var0.pendingDistance;
         }

         if ((var10 & 8) != 0) {
            var4 = var0.fcsState;
         }

         if ((var10 & 16) != 0) {
            var5 = var0.pendingFcsSequence;
         }

         if ((var10 & 32) != 0) {
            var6 = var0.lastSentSequence;
         }

         if ((var10 & 64) != 0) {
            var8 = var0.lastAcknowledgedSequence;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var8);
      }

      @NotNull
      @Override
      public String toString() {
         return "State(context="
            + this.context
            + ", authoritativeDistance="
            + this.authoritativeDistance
            + ", pendingDistance="
            + this.pendingDistance
            + ", fcsState="
            + this.fcsState
            + ", pendingFcsSequence="
            + this.pendingFcsSequence
            + ", lastSentSequence="
            + this.lastSentSequence
            + ", lastAcknowledgedSequence="
            + this.lastAcknowledgedSequence
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.context.hashCode();
         result = result * 31 + Integer.hashCode(this.authoritativeDistance);
         result = result * 31 + (this.pendingDistance == null ? 0 : this.pendingDistance.hashCode());
         result = result * 31 + (this.fcsState == null ? 0 : this.fcsState.hashCode());
         result = result * 31 + (this.pendingFcsSequence == null ? 0 : this.pendingFcsSequence.hashCode());
         result = result * 31 + Long.hashCode(this.lastSentSequence);
         return result * 31 + Long.hashCode(this.lastAcknowledgedSequence);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleGeometricZeroDistanceClient.State var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.context, var2.context)) {
            return false;
         } else if (this.authoritativeDistance != var2.authoritativeDistance) {
            return false;
         } else if (!Intrinsics.areEqual(this.pendingDistance, var2.pendingDistance)) {
            return false;
         } else if (!Intrinsics.areEqual(this.fcsState, var2.fcsState)) {
            return false;
         } else if (!Intrinsics.areEqual(this.pendingFcsSequence, var2.pendingFcsSequence)) {
            return false;
         } else {
            return this.lastSentSequence != var2.lastSentSequence ? false : this.lastAcknowledgedSequence == var2.lastAcknowledgedSequence;
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleGeometricZeroWireStatus.values().length];

         try {
            var0[VehicleGeometricZeroWireStatus.MANUAL.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[VehicleGeometricZeroWireStatus.INACTIVE.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[VehicleGeometricZeroWireStatus.UNSUPPORTED.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         try {
            var0[VehicleGeometricZeroWireStatus.NO_BLOCK_HIT.ordinal()] = 4;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleGeometricZeroWireStatus.NO_SOLUTION.ordinal()] = 5;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleGeometricZeroWireStatus.SOLUTION.ordinal()] = 6;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
