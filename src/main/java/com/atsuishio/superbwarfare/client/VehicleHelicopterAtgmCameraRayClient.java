package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponGuidance;
import com.atsuishio.superbwarfare.client.camera.VehicleFreeCameraController;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.send.VehicleHelicopterAtgmCameraRayMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Collection;
import java.util.UUID;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@OnlyIn(Dist.CLIENT)
public final class VehicleHelicopterAtgmCameraRayClient {
   @NotNull
   public static final VehicleHelicopterAtgmCameraRayClient INSTANCE = new VehicleHelicopterAtgmCameraRayClient();
   @Nullable
   private static VehicleHelicopterAtgmCameraRayClient.Context context;
   @Nullable
   private static VehicleHelicopterAtgmCameraRayClient.PendingSample pending;
   private static boolean streamWasEligible;
   private static long contextEpoch;
   private static long sequence;
   private static long clientTick;

   private VehicleHelicopterAtgmCameraRayClient() {
   }

   @JvmStatic
   public static final void tickClientEnd() {
      clientTick = INSTANCE.nextNonnegative(clientTick);
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      Entity current = player != null ? player.getVehicle() : null;
      VehicleEntity vehicle = current instanceof VehicleEntity ? (VehicleEntity)current : null;
      VehicleHelicopterAtgmCameraRayClient.Context var10000;
      if (player != null) {
         int $i$a$_let_VehicleHelicopterAtgmCameraRayClient$tickClientEnd$current$1 = 0;
         if (vehicle != null) {
            int $i$a$_let_VehicleHelicopterAtgmCameraRayClient$tickClientEnd$current$1$1 = 0;
            var10000 = INSTANCE.contextOf((Player)player, vehicle);
         } else {
            var10000 = null;
         }
      } else {
         var10000 = null;
      }

      VehicleHelicopterAtgmCameraRayClient.Context currentx = var10000;
      if (player != null && vehicle != null && currentx != null) {
         if (!Intrinsics.areEqual(context, currentx)) {
            context = currentx;
            contextEpoch = INSTANCE.nextNonnegative(contextEpoch);
            streamWasEligible = false;
            pending = null;
         }

         VehicleHelicopterAtgmCameraRayClient var13 = INSTANCE;
         Intrinsics.checkNotNull(minecraft);
         if (!var13.eligible(minecraft, (Player)player, vehicle)) {
            pending = null;
            streamWasEligible = false;
         } else if (!streamWasEligible) {
            streamWasEligible = true;
            contextEpoch = INSTANCE.nextNonnegative(contextEpoch);
            pending = null;
         } else {
            if (pending != null) {
               VehicleHelicopterAtgmCameraRayClient.PendingSample v = pending;
               int $i$a$_takeIf_VehicleHelicopterAtgmCameraRayClient$tickClientEnd$sample$1 = 0;
               VehicleHelicopterAtgmCameraRayClient.PendingSample var14 = Intrinsics.areEqual(v.getContext(), currentx) ? v : null;
               if (var14 != null) {
                  VehicleHelicopterAtgmCameraRayClient.PendingSample sample = var14;
                  pending = null;
                  sequence = INSTANCE.nextNonnegative(sequence);
                  MinecraftUtil.sendPacketToServer(
                     new VehicleHelicopterAtgmCameraRayMessage(
                        currentx.getPlayerUuid(),
                        currentx.getVehicleId(),
                        currentx.getVehicleUuid(),
                        currentx.getDimension(),
                        currentx.getSeatIndex(),
                        contextEpoch,
                        sequence,
                        clientTick,
                        INSTANCE.toSerializedVector(sample.getOrigin()),
                        INSTANCE.toSerializedVector(sample.getDirection())
                     )
                  );
                  return;
               }
            }

            VehicleHelicopterAtgmCameraRayClient $this$tickClientEnd_u24lambda_u243 = INSTANCE;
            int $i$a$_run_VehicleHelicopterAtgmCameraRayClient$tickClientEnd$sample$2 = 0;
            pending = null;
         }
      } else {
         INSTANCE.clearSession();
      }
   }

   @JvmStatic
   public static final void capturePresented() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null) {
         LocalPlayer player = minecraft.player;
         Entity camera = player.getVehicle();
         VehicleEntity var10000 = camera instanceof VehicleEntity ? (VehicleEntity)camera : null;
         if ((camera instanceof VehicleEntity ? (VehicleEntity)camera : null) != null) {
            VehicleEntity vehicle = var10000;
            VehicleHelicopterAtgmCameraRayClient.Context var12 = INSTANCE.contextOf((Player)player, vehicle);
            if (var12 != null) {
               VehicleHelicopterAtgmCameraRayClient.Context current = var12;
               VehicleHelicopterAtgmCameraRayClient var13 = INSTANCE;
               Intrinsics.checkNotNull(minecraft);
               if (var13.eligible(minecraft, (Player)player, vehicle)) {
                  if (!Intrinsics.areEqual(context, current)) {
                     context = current;
                     contextEpoch = INSTANCE.nextNonnegative(contextEpoch);
                     streamWasEligible = false;
                     pending = null;
                  }

                  Camera camerax = minecraft.gameRenderer.getMainCamera();
                  Vec3 origin = camerax.getPosition();
                  Vec3 direction = new Vec3(camerax.getLookVector());
                  VehicleHelicopterAtgmCameraRayClient var14 = INSTANCE;
                  Intrinsics.checkNotNull(origin);
                  if (var14.isFinite(origin) && INSTANCE.isFinite(direction)) {
                     if (!(origin.distanceToSqr(vehicle.position()) > 4096.0)) {
                        double lengthSquared = direction.lengthSqr();
                        if (!(lengthSquared < 1.0E-8) && !Double.isInfinite(lengthSquared) && !Double.isNaN(lengthSquared)) {
                           Vec3 var10004 = direction.normalize();
                           Intrinsics.checkNotNullExpressionValue(var10004, "normalize(...)");
                           pending = new VehicleHelicopterAtgmCameraRayClient.PendingSample(current, origin, var10004);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void clear() {
      INSTANCE.clearSession();
   }

   private final VehicleHelicopterAtgmCameraRayClient.Context contextOf(Player player, VehicleEntity vehicle) {
      if (player.isAlive() && !player.isSpectator() && !player.isRemoved() && !vehicle.isRemoved() && !vehicle.isWreck() && vehicle.level() == player.level()) {
         int seatIndex = vehicle.getSeatIndex((Entity)player);
         if (seatIndex >= 0 && vehicle.getNthEntity(seatIndex) == player) {
            int var10002 = System.identityHashCode(player.level());
            ResourceLocation var10003 = player.level().dimension().location();
            Intrinsics.checkNotNullExpressionValue(var10003, "location(...)");
            UUID var10004 = player.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10004, "getUUID(...)");
            int var10005 = vehicle.getId();
            UUID var10006 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10006, "getUUID(...)");
            return new VehicleHelicopterAtgmCameraRayClient.Context(var10002, var10003, var10004, var10005, var10006, seatIndex);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private final boolean eligible(Minecraft minecraft, Player player, VehicleEntity vehicle) {
      if (minecraft.level != null
         && minecraft.screen == null
         && !minecraft.isPaused()
         && minecraft.isWindowActive()
         && player.isAlive()
         && !player.isSpectator()
         && !vehicle.isRemoved()
         && !vehicle.isWreck()
         && !VehicleFreeCameraController.hasPresentation(player, vehicle)) {
         int seatIndex = vehicle.getSeatIndex((Entity)player);
         return this.hasAtgmCapableSeat(vehicle, seatIndex) || vehicle.streamsPilotTurretAim(seatIndex);
      } else {
         return false;
      }
   }

   private final boolean hasAtgmCapableSeat(VehicleEntity vehicle, int seatIndex) {
      if (vehicle.getSeat(seatIndex) == null) {
         return false;
      } else {
         var $this$any$iv = vehicle.getWeaponIds(seatIndex);
         int $i$f$any = 0;
         boolean var12;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var12 = false;
         } else {
            for (Object element$iv : $this$any$iv) {
               String weaponName = (String)element$iv;
               int $i$a$_any_VehicleHelicopterAtgmCameraRayClient$hasAtgmCapableSeat$1 = 0;
               GunData var10000 = vehicle.getGunData(weaponName);
               if (var10000 != null) {
                  GunData it = var10000;
                  int $i$a$_let_VehicleHelicopterAtgmCameraRayClient$hasAtgmCapableSeat$1$1 = 0;
                  var12 = VehicleWeaponGuidance.isAtgm(it);
               } else {
                  var12 = false;
               }

               if (var12) {
                  return true;
               }
            }

            var12 = false;
         }

         return var12;
      }
   }

   private final void clearSession() {
      context = null;
      pending = null;
      streamWasEligible = false;
   }

   private final long nextNonnegative(long value) {
      return value == Long.MAX_VALUE ? 0L : value + 1L;
   }

   private final boolean isFinite(Vec3 $this$isFinite) {
      double var2 = $this$isFinite.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = $this$isFinite.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = $this$isFinite.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private final Vector3f toSerializedVector(Vec3 $this$toSerializedVector) {
      return new Vector3f((float)$this$toSerializedVector.x, (float)$this$toSerializedVector.y, (float)$this$toSerializedVector.z);
   }

      private static final class Context {
      private final int levelIdentity;
      @NotNull
      private final ResourceLocation dimension;
      @NotNull
      private final UUID playerUuid;
      private final int vehicleId;
      @NotNull
      private final UUID vehicleUuid;
      private final int seatIndex;

      public Context(int levelIdentity, @NotNull ResourceLocation dimension, @NotNull UUID playerUuid, int vehicleId, @NotNull UUID vehicleUuid, int seatIndex) {
         super();
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         this.levelIdentity = levelIdentity;
         this.dimension = dimension;
         this.playerUuid = playerUuid;
         this.vehicleId = vehicleId;
         this.vehicleUuid = vehicleUuid;
         this.seatIndex = seatIndex;
      }

      public final int getLevelIdentity() {
         return this.levelIdentity;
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

      public final int component1() {
         return this.levelIdentity;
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

      @NotNull
      public final VehicleHelicopterAtgmCameraRayClient.Context copy(
         int levelIdentity, @NotNull ResourceLocation dimension, @NotNull UUID playerUuid, int vehicleId, @NotNull UUID vehicleUuid, int seatIndex
      ) {
         Intrinsics.checkNotNullParameter(dimension, "dimension");
         Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
         Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
         return new VehicleHelicopterAtgmCameraRayClient.Context(levelIdentity, dimension, playerUuid, vehicleId, vehicleUuid, seatIndex);
      }

      // $VF: synthetic method
      public static VehicleHelicopterAtgmCameraRayClient.Context copy$default(
         VehicleHelicopterAtgmCameraRayClient.Context var0, int var1, ResourceLocation var2, UUID var3, int var4, UUID var5, int var6, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.levelIdentity;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.dimension;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.playerUuid;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.vehicleId;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.vehicleUuid;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.seatIndex;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Context(levelIdentity="
            + this.levelIdentity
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
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.levelIdentity);
         result = result * 31 + this.dimension.hashCode();
         result = result * 31 + this.playerUuid.hashCode();
         result = result * 31 + Integer.hashCode(this.vehicleId);
         result = result * 31 + this.vehicleUuid.hashCode();
         return result * 31 + Integer.hashCode(this.seatIndex);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleHelicopterAtgmCameraRayClient.Context var2)) {
            return false;
         } else if (this.levelIdentity != var2.levelIdentity) {
            return false;
         } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
            return false;
         } else if (!Intrinsics.areEqual(this.playerUuid, var2.playerUuid)) {
            return false;
         } else if (this.vehicleId != var2.vehicleId) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid) ? false : this.seatIndex == var2.seatIndex;
         }
      }
   }

      private static final class PendingSample {
      @NotNull
      private final VehicleHelicopterAtgmCameraRayClient.Context context;
      @NotNull
      private final Vec3 origin;
      @NotNull
      private final Vec3 direction;

      public PendingSample(@NotNull VehicleHelicopterAtgmCameraRayClient.Context context, @NotNull Vec3 origin, @NotNull Vec3 direction) {
         super();
         Intrinsics.checkNotNullParameter(context, "context");
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(direction, "direction");
         this.context = context;
         this.origin = origin;
         this.direction = direction;
      }

      @NotNull
      public final VehicleHelicopterAtgmCameraRayClient.Context getContext() {
         return this.context;
      }

      @NotNull
      public final Vec3 getOrigin() {
         return this.origin;
      }

      @NotNull
      public final Vec3 getDirection() {
         return this.direction;
      }

      @NotNull
      public final VehicleHelicopterAtgmCameraRayClient.Context component1() {
         return this.context;
      }

      @NotNull
      public final Vec3 component2() {
         return this.origin;
      }

      @NotNull
      public final Vec3 component3() {
         return this.direction;
      }

      @NotNull
      public final VehicleHelicopterAtgmCameraRayClient.PendingSample copy(
         @NotNull VehicleHelicopterAtgmCameraRayClient.Context context, @NotNull Vec3 origin, @NotNull Vec3 direction
      ) {
         Intrinsics.checkNotNullParameter(context, "context");
         Intrinsics.checkNotNullParameter(origin, "origin");
         Intrinsics.checkNotNullParameter(direction, "direction");
         return new VehicleHelicopterAtgmCameraRayClient.PendingSample(context, origin, direction);
      }

      // $VF: synthetic method
      public static VehicleHelicopterAtgmCameraRayClient.PendingSample copy$default(
         VehicleHelicopterAtgmCameraRayClient.PendingSample var0,
         VehicleHelicopterAtgmCameraRayClient.Context var1,
         Vec3 var2,
         Vec3 var3,
         int var4,
         Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.context;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.origin;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.direction;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "PendingSample(context=" + this.context + ", origin=" + this.origin + ", direction=" + this.direction + ")";
      }

      @Override
      public int hashCode() {
         int result = this.context.hashCode();
         result = result * 31 + this.origin.hashCode();
         return result * 31 + this.direction.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleHelicopterAtgmCameraRayClient.PendingSample var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.context, var2.context)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.origin, var2.origin) ? false : Intrinsics.areEqual(this.direction, var2.direction);
         }
      }
   }
}
