package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftManualCommand {
   @NotNull
   public static final AircraftManualCommand INSTANCE = new AircraftManualCommand();
   @NotNull
   private static final WeakHashMap<VehicleEntity, AircraftManualCommand.Sample> inputs = new WeakHashMap<>();

   private AircraftManualCommand() {
   }

   public final void accept(@NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull JsonObject body, long tick) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(body, "body");
      if (player.getVehicle() != vehicle || !AircraftMissileLaunchers.isWeaponSeat(vehicle, vehicle.getSeatIndex((Entity)player))) {
         String var18 = "Failed requirement.";
         throw new IllegalArgumentException(var18.toString());
      } else {
         int yaw = body.get("Yaw").getAsBigDecimal().intValueExact();
         int pitch = body.get("Pitch").getAsBigDecimal().intValueExact();
         if ((-1 <= yaw ? yaw >= 2 : true) || (-1 <= pitch ? pitch >= 2 : true)) {
            String var20 = "Failed requirement.";
            throw new IllegalArgumentException(var20.toString());
         } else {
            JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
            if (var10000 != null) {
               JsonObject definition = var10000;
               var $this$any$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
               int $i$f$any = 0;
               boolean var25;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var25 = false;
               } else {
                  Iterator var11 = $this$any$iv.iterator();

                  while (true) {
                     String var24 = null;
                     if (!var11.hasNext()) {
                        var25 = false;
                        break;
                     }

                     label59: {
                        Object element$iv = var11.next();
                        JsonObject mount = (JsonObject)element$iv;
                        int $i$a$_any_AircraftManualCommand$accept$1 = 0;
                        AircraftArmamentManager var23 = AircraftArmamentManager.INSTANCE;
                        String var10002 = mount.get("Id").getAsString();
                        Intrinsics.checkNotNullExpressionValue(var10002, "getAsString(...)");
                        JsonObject var15 = var23.equippedStore$superbwarfare(vehicle, var10002);
                        if (var15 != null) {
                           JsonObject var16 = var15.getAsJsonObject("CommandGuidance");
                           if (var16 != null) {
                              JsonElement var17 = var16.get("Mode");
                              if (var17 != null) {
                                 var24 = var17.getAsString();
                                 break label59;
                              }
                           }
                        }

                        var24 = null;
                     }

                     if (Intrinsics.areEqual(var24, "MCLOS")) {
                        var25 = true;
                        break;
                     }
                  }
               }

               if (!var25) {
                  String var22 = "Failed requirement.";
                  throw new IllegalArgumentException(var22.toString());
               } else {
                  Map var19 = inputs;
                  UUID var26 = player.getUUID();
                  Intrinsics.checkNotNullExpressionValue(var26, "getUUID(...)");
                  AircraftManualCommand.Sample var21 = new AircraftManualCommand.Sample(var26, tick, yaw, pitch);
                  var19.put(vehicle, var21);
               }
            }
         }
      }
   }

   @NotNull
   public final Vec3 direction(
      @NotNull VehicleEntity vehicle, @NotNull ServerPlayer player, @NotNull Vec3 current, @NotNull Vec3 referenceUp, double turnDegreesPerSecond
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(current, "current");
      Intrinsics.checkNotNullParameter(referenceUp, "referenceUp");
      AircraftManualCommand.Sample var10000 = inputs.get(vehicle);
      if (var10000 == null) {
         return current;
      } else {
         AircraftManualCommand.Sample sample = var10000;
         UUID var10001 = sample.getController();
         UUID var10002 = player.getUUID();
         Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
         return this.fresh$superbwarfare(var10001, var10002, sample.getTick(), vehicle.level().getGameTime())
               && player.getVehicle() == vehicle
               && player.isAlive()
               && !player.isSpectator()
               && !vehicle.isWreck()
               && !vehicle.isRemoved()
               && AircraftMissileLaunchers.isWeaponSeat(vehicle, vehicle.getSeatIndex((Entity)player))
            ? this.steer$superbwarfare(current, referenceUp, sample.getYaw(), sample.getPitch(), turnDegreesPerSecond / 20.0)
            : current;
      }
   }

   public final boolean fresh$superbwarfare(@NotNull UUID controller, @NotNull UUID expected, long tick, long now) {
      Intrinsics.checkNotNullParameter(controller, "controller");
      Intrinsics.checkNotNullParameter(expected, "expected");
      if (Intrinsics.areEqual(controller, expected)) {
         long var7 = now - tick;
         if (0L <= var7 ? var7 < 5L : false) {
            return true;
         }
      }

      return false;
   }

   @NotNull
   public final Vec3 steer$superbwarfare(@NotNull Vec3 current, @NotNull Vec3 referenceUp, int yaw, int pitch, double degrees) {
      Intrinsics.checkNotNullParameter(current, "current");
      Intrinsics.checkNotNullParameter(referenceUp, "referenceUp");
      if (!(current.lengthSqr() < 1.0E-12)) {
         double forward = current.lengthSqr();
         if (!Double.isInfinite(forward)
            && !Double.isNaN(forward)
            && !Double.isInfinite(degrees)
            && !Double.isNaN(degrees)
            && !(degrees <= 0.0)
            && (yaw != 0 || pitch != 0)) {
            Vec3 forwardx = current.normalize();
            Vec3 right = forwardx.cross(referenceUp).normalize();
            if (right.lengthSqr() < 1.0E-8) {
               right = forwardx.cross(new Vec3(0.0, 0.0, 1.0)).normalize();
            }

            if (right.lengthSqr() < 1.0E-8) {
               right = forwardx.cross(new Vec3(1.0, 0.0, 0.0)).normalize();
            }

            Vec3 up = right.cross(forwardx).normalize();
            Vec3 command = right.scale(RangesKt.coerceIn(yaw, -1, 1)).add(up.scale(RangesKt.coerceIn(pitch, -1, 1))).normalize();
            double angle = Math.toRadians(RangesKt.coerceAtMost(degrees, 18.0));
            Vec3 var10000 = forwardx.scale(Math.cos(angle)).add(command.scale(Math.sin(angle))).scale(current.length());
            Intrinsics.checkNotNullExpressionValue(var10000, "scale(...)");
            return var10000;
         }
      }

      return current;
   }

      private static final class Sample {
      @NotNull
      private final UUID controller;
      private final long tick;
      private final int yaw;
      private final int pitch;

      public Sample(@NotNull UUID controller, long tick, int yaw, int pitch) {
         super();
         Intrinsics.checkNotNullParameter(controller, "controller");
         this.controller = controller;
         this.tick = tick;
         this.yaw = yaw;
         this.pitch = pitch;
      }

      @NotNull
      public final UUID getController() {
         return this.controller;
      }

      public final long getTick() {
         return this.tick;
      }

      public final int getYaw() {
         return this.yaw;
      }

      public final int getPitch() {
         return this.pitch;
      }

      @NotNull
      public final UUID component1() {
         return this.controller;
      }

      public final long component2() {
         return this.tick;
      }

      public final int component3() {
         return this.yaw;
      }

      public final int component4() {
         return this.pitch;
      }

      @NotNull
      public final AircraftManualCommand.Sample copy(@NotNull UUID controller, long tick, int yaw, int pitch) {
         Intrinsics.checkNotNullParameter(controller, "controller");
         return new AircraftManualCommand.Sample(controller, tick, yaw, pitch);
      }

      // $VF: synthetic method
      public static AircraftManualCommand.Sample copy$default(
         AircraftManualCommand.Sample var0, UUID var1, long var2, int var4, int var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.controller;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.tick;
         }

         if ((var6 & 4) != 0) {
            var4 = var0.yaw;
         }

         if ((var6 & 8) != 0) {
            var5 = var0.pitch;
         }

         return var0.copy(var1, var2, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Sample(controller=" + this.controller + ", tick=" + this.tick + ", yaw=" + this.yaw + ", pitch=" + this.pitch + ")";
      }

      @Override
      public int hashCode() {
         int result = this.controller.hashCode();
         result = result * 31 + Long.hashCode(this.tick);
         result = result * 31 + Integer.hashCode(this.yaw);
         return result * 31 + Integer.hashCode(this.pitch);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftManualCommand.Sample var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.controller, var2.controller)) {
            return false;
         } else if (this.tick != var2.tick) {
            return false;
         } else {
            return this.yaw != var2.yaw ? false : this.pitch == var2.pitch;
         }
      }
   }
}
