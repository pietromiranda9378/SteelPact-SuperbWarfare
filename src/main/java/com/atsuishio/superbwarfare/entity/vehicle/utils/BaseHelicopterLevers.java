package com.atsuishio.superbwarfare.entity.vehicle.utils;

import com.atsuishio.superbwarfare.api.vehicle.flight.BaseHelicopterPower;
import com.atsuishio.superbwarfare.api.vehicle.flight.HelicopterLevers;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class BaseHelicopterLevers {
   @NotNull
   public static final BaseHelicopterLevers INSTANCE = new BaseHelicopterLevers();
   @NotNull
   private static final WeakHashMap<VehicleEntity, BaseHelicopterLevers.State> states = new WeakHashMap<>();

   private BaseHelicopterLevers() {
   }

   private final BaseHelicopterLevers.State state(VehicleEntity vehicle) {
      if (vehicle.level().isClientSide) {
         int $i$a$-check-BaseHelicopterLevers$state$1 = 0;
         String var7 = "Base helicopter levers are server side";
         throw new IllegalStateException(var7.toString());
      } else {
         Map $this$getOrPut$iv = states;
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(vehicle);
         Object var10000;
         if (value$iv == null) {
            int $i$a$-getOrPut-BaseHelicopterLevers$state$2 = 0;
            Object answer$iv = new BaseHelicopterLevers.State();
            $this$getOrPut$iv.put(vehicle, answer$iv);
            var10000 = answer$iv;
         } else {
            var10000 = value$iv;
         }

         return (BaseHelicopterLevers.State)var10000;
      }
   }

   @JvmStatic
   public static final double move(@NotNull VehicleEntity vehicle, @NotNull Entity pilot) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(pilot, "pilot");
      BaseHelicopterLevers.State state = INSTANCE.state(vehicle);
      long tick = vehicle.level().getGameTime();
      if (!Intrinsics.areEqual(state.getPilot(), pilot.getUUID()) || state.getLastTick() != tick - 1L) {
         if (vehicle.onGround()) {
            state.getLevers().parkOnTheGround();
         } else {
            state.getLevers().takeOverInTheAir();
         }

         state.setPilot(pilot.getUUID());
      }

      state.setLastTick(tick);
      state.getLevers().move(vehicle.downInputDown(), vehicle.sprintInputDown(), vehicle.forwardInputDown(), vehicle.backInputDown());
      return state.getLevers().throttle();
   }

   @JvmStatic
   public static final float power(@NotNull VehicleEntity vehicle, @NotNull EngineInfo.Helicopter engineInfo, float power) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(engineInfo, "engineInfo");
      HelicopterLevers levers = INSTANCE.state(vehicle).getLevers();
      double target = BaseHelicopterPower.target(
         levers.throttle(), levers.collective(), vehicle.onGround(), engineInfo.getLiftSpeed(), vehicle.computed().getGravity(), vehicle.getUpVec(1.0F).y
      );
      return (float)BaseHelicopterPower.step(power, target, engineInfo.getIncrement(), engineInfo.getDecrement());
   }

   @JvmStatic
   @Nullable
   public static final HelicopterLevers levers(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      BaseHelicopterLevers.State var10000 = states.get(vehicle);
      return var10000 != null ? var10000.getLevers() : null;
   }

      private static final class State {
      @NotNull
      private final HelicopterLevers levers = new HelicopterLevers();
      @Nullable
      private UUID pilot;
      private long lastTick = Long.MIN_VALUE;

      public State() {
      }

      @NotNull
      public final HelicopterLevers getLevers() {
         return this.levers;
      }

      @Nullable
      public final UUID getPilot() {
         return this.pilot;
      }

      public final void setPilot(@Nullable UUID var1) {
         this.pilot = <set-?>;
      }

      public final long getLastTick() {
         return this.lastTick;
      }

      public final void setLastTick(long var1) {
         this.lastTick = <set-?>;
      }
   }
}
