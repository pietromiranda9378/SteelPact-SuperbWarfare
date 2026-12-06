package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.destruction.VehicleDestructionContexts;
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity;
import com.atsuishio.superbwarfare.init.ModEntities;
import java.util.ArrayList;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = "superbwarfare")
public final class TurretLandingCrush {
   @NotNull
   public static final TurretLandingCrush INSTANCE = new TurretLandingCrush();
   private static final double GRAVITY = 0.04;
   private static final double DRAG = 0.98;
   private static final int MAX_TICKS = 200;
   @NotNull
   private static final ArrayList<TurretLandingCrush.Flight> flights = new ArrayList<>();

   private TurretLandingCrush() {
   }

   public final void start(@NotNull VehicleEntity vehicle, @NotNull Vec3 position, @NotNull Vec3 velocity, @NotNull ResourceLocation policy) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(position, "position");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      Intrinsics.checkNotNullParameter(policy, "policy");
      Level var7 = vehicle.level();
      ServerLevel var10000 = var7 instanceof ServerLevel ? (ServerLevel)var7 : null;
      if ((var7 instanceof ServerLevel ? (ServerLevel)var7 : null) != null) {
         ServerLevel level = var10000;
         Object var10002 = ModEntities.TURRET_WRECK.get();
         Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
         TurretWreckEntity probe = new TurretWreckEntity((EntityType<TurretWreckEntity>)var10002, (Level)level);
         probe.setVehicleName(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(vehicle.getType())));
         probe.setPos(position.x, position.y, position.z);
         flights.add(new TurretLandingCrush.Flight(level, probe, position, velocity, policy));
      }
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ServerTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ServerTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && !flights.isEmpty()) {
         flights.removeIf(_a0 -> TurretLandingCrush.tick$lambda$0(event, (TurretLandingCrush.Flight)_a0));
      }
   }

   private final boolean step(TurretLandingCrush.Flight flight) {
      Vec3 from = flight.getPosition();
      Vec3 to = from.add(flight.getVelocity());
      BlockHitResult hit = flight.getLevel().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.ANY, null));
      boolean landed = hit.getType() != Type.MISS && flight.getVelocity().y < 0.0;
      TurretWreckEntity probe = flight.getProbe();
      flight.setPosition(hit.getType() == Type.MISS ? to : hit.getLocation());
      probe.setPos(flight.getPosition().x, flight.getPosition().y, flight.getPosition().z);
      probe.setDeltaMovement(flight.getVelocity());
      probe.setLastTickVerticalSpeed(flight.getVelocity().y);
      probe.setOnGround(landed);
      VehicleDestructionContexts.applyCrushPolicy(probe, flight.getPolicy());
      flight.setVelocity(flight.getVelocity().multiply(0.98, 0.98, 0.98).add(0.0, -0.04, 0.0));
      if (!landed) {
         flight.setTicks(flight.getTicks() + 1);
         if (flight.getTicks() < 200) {
            return true;
         }
      }

      return false;
   }

   @SubscribeEvent
   public static void __sub_stopping_2(@NotNull ServerStoppingEvent event) {
      INSTANCE.stopping(event);
   }

   public final void stopping(@NotNull ServerStoppingEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      flights.removeIf(_a0 -> TurretLandingCrush.stopping$lambda$2(event, (TurretLandingCrush.Flight)_a0));
   }

   private static final boolean tick$lambda$0(ServerTickEvent $event, TurretLandingCrush.Flight flight) {
      Intrinsics.checkNotNullParameter($event, "$event");
      Intrinsics.checkNotNullParameter(flight, "flight");
      return !Intrinsics.areEqual(flight.getLevel().getServer(), $event.getServer()) ? false : !INSTANCE.step(flight);
   }

   private static final boolean tick$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final boolean stopping$lambda$2(ServerStoppingEvent $event, TurretLandingCrush.Flight it) {
      Intrinsics.checkNotNullParameter($event, "$event");
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(it.getLevel().getServer(), $event.getServer());
   }

   private static final boolean stopping$lambda$3(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      private static final class Flight {
      @NotNull
      private final ServerLevel level;
      @NotNull
      private final TurretWreckEntity probe;
      @NotNull
      private Vec3 position;
      @NotNull
      private Vec3 velocity;
      @NotNull
      private final ResourceLocation policy;
      private int ticks;

      public Flight(
         @NotNull ServerLevel level, @NotNull TurretWreckEntity probe, @NotNull Vec3 position, @NotNull Vec3 velocity, @NotNull ResourceLocation policy
      ) {
         super();
         Intrinsics.checkNotNullParameter(level, "level");
         Intrinsics.checkNotNullParameter(probe, "probe");
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         Intrinsics.checkNotNullParameter(policy, "policy");
         this.level = level;
         this.probe = probe;
         this.position = position;
         this.velocity = velocity;
         this.policy = policy;
      }

      @NotNull
      public final ServerLevel getLevel() {
         return this.level;
      }

      @NotNull
      public final TurretWreckEntity getProbe() {
         return this.probe;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      public final void setPosition(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.position = var1;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      public final void setVelocity(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.velocity = var1;
      }

      @NotNull
      public final ResourceLocation getPolicy() {
         return this.policy;
      }

      public final int getTicks() {
         return this.ticks;
      }

      public final void setTicks(int var1) {
         this.ticks = var1;
      }
   }
}
