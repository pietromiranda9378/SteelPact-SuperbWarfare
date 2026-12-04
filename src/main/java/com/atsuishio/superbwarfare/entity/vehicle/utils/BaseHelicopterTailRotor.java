package com.atsuishio.superbwarfare.entity.vehicle.utils;

import com.atsuishio.superbwarfare.api.vehicle.flight.TailRotorYaw;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class BaseHelicopterTailRotor {
   @NotNull
   public static final BaseHelicopterTailRotor INSTANCE = new BaseHelicopterTailRotor();
   public static final double PEDAL_DEGREES_PER_TICK = 2.0;
   public static final double RESPONSE_SECONDS = 0.5;
   public static final double AT_SPEED_RATE_SHARE = 0.35;
   public static final double FULL_SPEED_MPS = 40.0;
   public static final double SLIP_MIN_MPS = 1.0;
   @NotNull
   private static final Map<String, Integer> TORQUE_SENSE;
   @NotNull
   private static final WeakHashMap<VehicleEntity, BaseHelicopterTailRotor.State> states = new WeakHashMap<>();

   private BaseHelicopterTailRotor() {
   }

   @JvmStatic
   @NotNull
   public static final TailRotorYaw.Spec spec(@NotNull String typeId, float yawSpeed) {
      Intrinsics.checkNotNullParameter(typeId, "typeId");
      Integer var10000 = TORQUE_SENSE.get(typeId);
      if (var10000 == null) {
         throw new IllegalStateException("Base helicopter " + typeId + " has no main rotor sense in BaseHelicopterTailRotor: its tail rotor cannot be modelled");
      } else {
         int sense = var10000;
         if (Float.isInfinite(yawSpeed) || Float.isNaN(yawSpeed) || !(yawSpeed > 0.0F)) {
            int $i$a$-require-BaseHelicopterTailRotor$spec$1 = 0;
            String var5 = "Base helicopter " + typeId + ": YawSpeed " + yawSpeed + " is not above 0";
            throw new IllegalArgumentException(var5.toString());
         } else {
            double rate = 40.0 * yawSpeed;
            return new TailRotorYaw.Spec(rate / 0.5, rate, 0.35, sense);
         }
      }
   }

   @JvmStatic
   public static final float step(@NotNull VehicleEntity vehicle, @NotNull EngineInfo.Helicopter engineInfo, int direction, boolean tailLost) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      if (-1 <= direction ? direction >= 2 : true) {
         int $i$a$-require-BaseHelicopterTailRotor$step$1 = 0;
         String var24 = "Helicopter pedal direction " + direction + " is not -1, 0 or 1";
         throw new IllegalArgumentException(var24.toString());
      } else {
         String var10000 = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType()).toString();
         Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
         String typeId = var10000;
         Map $this$getOrPut$iv = states;
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(vehicle);
         if (value$iv == null) {
            int $i$a$-getOrPut-BaseHelicopterTailRotor$step$state$1 = 0;
            Object answer$iv = new BaseHelicopterTailRotor.State(new TailRotorYaw(spec(typeId, engineInfo.getYawSpeed())));
            $this$getOrPut$iv.put(vehicle, answer$iv);
            var10000 = (String)answer$iv;
         } else {
            var10000 = (String)value$iv;
         }

         BaseHelicopterTailRotor.State state = (BaseHelicopterTailRotor.State)var10000;
         TailRotorYaw tail = state.getTail();
         long tick = vehicle.level().getGameTime();
         if (state.getLastTick() != tick - 1L) {
            tail.reset();
         }

         state.setLastTick(tick);
         Vec3 motion = vehicle.getDeltaMovement();
         double vx = motion.x * 20.0;
         double vz = motion.z * 20.0;
         double yaw = Math.toRadians(vehicle.getYRot());
         double forward = vx * -Math.sin(yaw) + vz * Math.cos(yaw);
         double side = vx * -Math.cos(yaw) + vz * -Math.sin(yaw);
         double slip = Math.hypot(forward, side) > 1.0 ? Math.toDegrees(Math.atan2(side, forward)) : 0.0;
         TailRotorYaw.Air air = new TailRotorYaw.Air(
            RangesKt.coerceIn(vehicle.getSynchedPropellerRot() / 0.12, 0.0, 1.0),
            tailLost ? 0.0 : 1.0,
            vehicle.onGround(),
            RangesKt.coerceIn(forward / 40.0, 0.0, 1.0),
            slip,
            0.0
         );
         return (float)(tail.step(direction, air, 0.05) * 0.05);
      }
   }

   static {
      Pair[] var0 = new Pair[]{TuplesKt.to("superbwarfare:ah_6", 1), TuplesKt.to("superbwarfare:mi_28", -1)};
      TORQUE_SENSE = MapsKt.mapOf(var0);
   }

      private static final class State {
      @NotNull
      private final TailRotorYaw tail;
      private long lastTick;

      public State(@NotNull TailRotorYaw tail) {
         Intrinsics.checkNotNullParameter(tail, "tail");
         super();
         this.tail = tail;
         this.lastTick = Long.MIN_VALUE;
      }

      @NotNull
      public final TailRotorYaw getTail() {
         return this.tail;
      }

      public final long getLastTick() {
         return this.lastTick;
      }

      public final void setLastTick(long var1) {
         this.lastTick = <set-?>;
      }
   }
}
