package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.blast.ExternalMunitionBlasts;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Method;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public final class AircraftCruiseLauncher {
   @NotNull
   public static final AircraftCruiseLauncher INSTANCE = new AircraftCruiseLauncher();
   @NotNull
   private static final Lazy launchMethod$delegate = LazyKt.lazy(AircraftCruiseLauncher::launchMethod_delegate$lambda$1);

   private AircraftCruiseLauncher() {
   }

   private final Method getLaunchMethod() {
      Lazy var1 = launchMethod$delegate;
      return (Method)var1.getValue();
   }

   public final boolean launch(
      @NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull Vec3 mount, @NotNull JsonObject store, @Nullable Vec3 launchOffset
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftCruiseLauncher var6 = this;

      Object $this$launch_u24lambda_u247;
      try {
         $this$launch_u24lambda_u247 = var6;
         int $i$a$_runCatching_AircraftCruiseLauncher$launch$1 = 0;
         JsonObject var10000 = store.getAsJsonObject("Flight");
         if (var10000 == null) {
            return false;
         }

         JsonObject flight = var10000;
         Vec3 var10001 = launchOffset;
         if (launchOffset == null) {
            var10001 = AircraftArmamentRegistry.INSTANCE.vector(store.get("LaunchOffset"));
            if (var10001 == null) {
               var10001 = Vec3.ZERO;
            }
         }

         Vec3 local = mount.add(var10001);
         Vector3d origin = vehicle.getVehicleTransform(1.0F).transformPosition(new Vector3d(local.x, local.y, local.z));
         Vector3d heading = vehicle.getVehicleTransform(1.0F).transformDirection(new Vector3d(0.0, 0.0, 1.0)).normalize();
         CompoundTag profile = new CompoundTag();
         String[] gpsStore = new String[]{"InitialSpeed", "MaxSpeed", "AccelerationPerTick", "TurnDegreesPerSecond", "Damage", "BlastRadius", "Range"};

         for (String key : CollectionsKt.listOf(gpsStore)) {
            profile.putDouble(key, flight.get(key).getAsDouble());
         }

         String var39 = AircraftMissileLauncher.INSTANCE.visualModel$superbwarfare(store);
         if (var39 != null) {
            String it = var39;
            int $i$a$_let_AircraftCruiseLauncher$launch$1$1 = 0;
            profile.putString("VisualModel", it);
         }

         JsonElement var40 = flight.get("Trajectory");
         if (var40 != null) {
            JsonElement it = var40;
            int $i$a$_let_AircraftCruiseLauncher$launch$1$2 = 0;
            profile.putString("Trajectory", it.getAsString());
         }

         JsonElement var41 = flight.get("LoftHeight");
         if (var41 != null) {
            JsonElement it = var41;
            int $i$a$_let_AircraftCruiseLauncher$launch$1$3 = 0;
            profile.putDouble("LoftHeight", it.getAsDouble());
         }

         Vec3 start = new Vec3(origin.x, origin.y, origin.z);
         boolean gpsStorex = AircraftBombTargeting.isGpsStore(store);
         double range = Math.floor(flight.get("Range").getAsDouble());
         Vec3 gpsPoint = gpsStorex ? AircraftBombTargeting.gpsTargetWithin(vehicle, start, range) : null;
         if (gpsStorex && gpsPoint == null && AircraftBombTargeting.gpsTarget(vehicle) != null) {
            String reason = "No GPS waypoint within this missile's " + (int)range + " block range.";
            player.displayClientMessage((Component)Component.literal(reason), true);
            throw new AircraftCruiseLauncher.OutOfReach(reason);
         }

         BlockPos var42;
         if (gpsPoint != null) {
            int $i$a$_let_AircraftCruiseLauncher$launch$1$gps$1 = 0;
            var42 = BlockPos.containing((Position)gpsPoint);
         } else {
            var42 = null;
         }

         BlockPos gps = var42;
         double tnt = ExternalMunitionBlasts.storeCharge(store);
         Level var43 = vehicle.level();
         Intrinsics.checkNotNullExpressionValue(var43, "level(...)");
         boolean launched = ExternalMunitionBlasts.<Boolean>launch(var43, tnt, () -> AircraftCruiseLauncher.launch$lambda$7$lambda$6(this_runCatching, vehicle, player, start, heading, gps, profile));
         if (launched && gpsStorex) {
            if (gpsPoint != null) {
               AircraftBombTargeting.consumeGpsTarget(vehicle, gpsPoint);
            } else {
               player.displayClientMessage((Component)Component.literal("No GPS waypoint set: the missile flies straight ahead."), true);
            }
         }

         $this$launch_u24lambda_u247 = (AircraftCruiseLauncher)((Object)(launched));
      } catch (Throwable var26) {
         $this$launch_u24lambda_u247 = (AircraftCruiseLauncher)((Object)(ResultKt.createFailure(var26)));
      }

      Throwable _thr44 = (($this$launch_u24lambda_u247) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$launch_u24lambda_u247)).exception : null);
      Object _res44 = false;
      if (_thr44 == null) {
         _res44 = $this$launch_u24lambda_u247;
      } else {
         Throwable _err7 = _thr44;
         int $i$a$_getOrElse_AircraftCruiseLauncher$launch$2 = 0;
         if ($this$launch_u24lambda_u247 instanceof AircraftCruiseLauncher.OutOfReach) {
            throw new IllegalArgumentException($this$launch_u24lambda_u247.getMessage());
         }

         _res44 = false;
      }

      return (Boolean)_res44;
   }

   // $VF: synthetic method
   public static boolean launch$default(
      AircraftCruiseLauncher var0, VehicleEntity var1, ServerPlayer var2, Vec3 var3, JsonObject var4, Vec3 var5, int var6, Object var7
   ) {
      if ((var6 & 16) != 0) {
         var5 = null;
      }

      return var0.launch(var1, var2, var3, var4, var5);
   }

   private static final Method launchMethod_delegate$lambda$1() {
      AircraftCruiseLauncher var0 = INSTANCE;

      Object $this$launchMethod_delegate_u24lambda_u241_u24lambda_u240;
      try {
         int $i$a$_runCatching_AircraftCruiseLauncher$launchMethod$2$1 = 0;
         Class var10000 = Class.forName("dev.ballistics.AircraftCruiseHooks");
         Class[] var3 = new Class[]{Entity.class, Entity.class, Vec3.class, Vec3.class, BlockPos.class, CompoundTag.class};
         $this$launchMethod_delegate_u24lambda_u241_u24lambda_u240 = ((Object)(var10000.getMethod("launch", var3)));
      } catch (Throwable var4) {
         $this$launchMethod_delegate_u24lambda_u241_u24lambda_u240 = ((Object)(ResultKt.createFailure(var4)));
      }

      return (Method)(
         (($this$launchMethod_delegate_u24lambda_u241_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$launchMethod_delegate_u24lambda_u241_u24lambda_u240
      );
   }

   private static final boolean launch$lambda$7$lambda$6(
      AircraftCruiseLauncher $this_runCatching,
      VehicleEntity $vehicle,
      ServerPlayer $player,
      Vec3 $start,
      Vector3d $heading,
      BlockPos $gps,
      CompoundTag $profile
   ) {
      Intrinsics.checkNotNullParameter($this_runCatching, "$this_runCatching");
      Intrinsics.checkNotNullParameter($vehicle, "$vehicle");
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($start, "$start");
      Intrinsics.checkNotNullParameter($profile, "$profile");
      Method var10000 = $this_runCatching.getLaunchMethod();
      boolean var8;
      if (var10000 != null) {
         Object[] var7 = new Object[]{$vehicle, $player, $start, new Vec3($heading.x, $heading.y, $heading.z), $gps, $profile};
         var8 = Intrinsics.areEqual(var10000.invoke(null, var7), true);
      } else {
         var8 = false;
      }

      return var8;
   }

      private static final class OutOfReach extends IllegalArgumentException {
      public OutOfReach(@NotNull String message) {
         super(message);
         Intrinsics.checkNotNullParameter(message, "message");
      }
   }
}
