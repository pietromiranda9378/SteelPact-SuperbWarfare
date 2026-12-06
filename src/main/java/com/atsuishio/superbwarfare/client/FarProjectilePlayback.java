package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.network.message.receive.FarProjectileStateMessage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class FarProjectilePlayback {
   @NotNull
   public static final FarProjectilePlayback INSTANCE = new FarProjectilePlayback();
   @NotNull
   private static final WeakHashMap<Entity, FarProjectilePlayback.PausedFlight> paused = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<Level, LinkedHashMap<Integer, FarProjectileStateMessage>> pending = new WeakHashMap<>();
   @NotNull
   private static final ArrayList<Pair<Entity, FarProjectileStateMessage>> afterSpawn = new ArrayList<>();

   private FarProjectilePlayback() {
   }

   public final void accept(@NotNull FarProjectileStateMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel level = var10000;
         Entity entity = level.getEntity(message.getId());
         if (entity == null) {
            Map $this$getOrPut$iv = pending;
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(level);
            Object _queue;
            if (value$iv == null) {
               int $i$a$_getOrPut_FarProjectilePlayback$accept$queue$1 = 0;
               Object answer$iv = new LinkedHashMap();
               $this$getOrPut$iv.put(level, answer$iv);
               _queue = answer$iv;
            } else {
               _queue = value$iv;
            }

            LinkedHashMap queue = (LinkedHashMap)_queue;
            if (queue.size() >= 4096) {
               Set var10001 = queue.keySet();
               Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
               queue.remove(CollectionsKt.first(var10001));
            }

            queue.put(message.getId(), message);
         } else {
            this.apply(entity, message);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_joined_1(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.joined(event);
   }

   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getLevel().isClientSide) {
         LinkedHashMap var10000 = pending.get(event.getLevel());
         if (var10000 != null) {
            FarProjectileStateMessage var4 = (FarProjectileStateMessage)var10000.remove(event.getEntity().getId());
            if (var4 != null) {
               FarProjectileStateMessage it = var4;
               int $i$a$_let_FarProjectilePlayback$joined$1 = 0;
               FarProjectilePlayback var5 = INSTANCE;
               Entity var10001 = event.getEntity();
               Intrinsics.checkNotNullExpressionValue(var10001, "getEntity(...)");
               var5.apply(var10001, it);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_left_2(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.left(event);
   }

   public final void left(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getLevel().isClientSide) {
         paused.remove(event.getEntity());
         LinkedHashMap var10000 = pending.get(event.getLevel());
         if (var10000 != null) {
            FarProjectileStateMessage var2 = (FarProjectileStateMessage)var10000.remove(event.getEntity().getId());
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tickStarted_3(@NotNull ClientTickEvent event) {
      INSTANCE.tickStarted(event);
   }

   public final void tickStarted(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START && !afterSpawn.isEmpty()) {
         ArrayList ready = new ArrayList<>(afterSpawn);
         afterSpawn.clear();
         Iterator var10000 = ready.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         Iterator var3 = var10000;

         while (var3.hasNext()) {
            Pair var4 = (Pair)var3.next();
            Entity entity = (Entity)var4.component1();
            FarProjectileStateMessage message = (FarProjectileStateMessage)var4.component2();
            if (!entity.isRemoved()) {
               if (entity instanceof SmoothedBallisticProjectile
                  && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()
                  && Double.isNaN(((SmoothedBallisticProjectile)entity).clientPresentedSteps())) {
                  int $i$a$_check_FarProjectilePlayback$tickStarted$1 = 0;
                  String var8 = "Far-projectile state for client-flown "
                     + entity.getStringUUID()
                     + ": still no presentation at the client tick after its spawn";
                  throw new IllegalStateException(var8.toString());
               }

               this.apply(entity, message);
            }
         }
      }
   }

   private final void apply(Entity entity, FarProjectileStateMessage message) {
      if (entity instanceof FarProjectileAccess && Intrinsics.areEqual(entity.getStringUUID(), message.getUuid()) && !entity.isRemoved()) {
         if (!ClientProjectileTerrainImpacts.ended(entity)) {
            if (entity instanceof SmoothedBallisticProjectile
               && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()
               && Double.isNaN(((SmoothedBallisticProjectile)entity).clientPresentedSteps())) {
               afterSpawn.add(TuplesKt.to(entity, message));
            } else {
               Vec3 position = new Vec3(message.getX(), message.getY(), message.getZ());
               Vec3 velocity = new Vec3(message.getVx(), message.getVy(), message.getVz());
               if (entity instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()) {
                  if (message.getPaused()) {
                     if (paused.get(entity) == null) {
                        Vec3 var7 = entity.position();
                        Intrinsics.checkNotNullExpressionValue(var7, "position(...)");
                        Vec3 var10002 = entity.position();
                        Intrinsics.checkNotNullExpressionValue(var10002, "position(...)");
                        FarFlightPauseReport.paused(entity, var7, var10002, velocity);
                     }

                     ((SmoothedBallisticProjectile)entity).clientFarFlightPaused(true);
                     paused.put(entity, new FarProjectilePlayback.PausedFlight(position, velocity));
                  } else {
                     ((SmoothedBallisticProjectile)entity).clientFarFlightPaused(false);
                     ((SmoothedBallisticProjectile)entity).acceptBallisticState(message.getSimulationTick(), position, velocity);
                     paused.remove(entity);
                  }

                  Object[] var6 = new Object[]{"paused", message.getPaused(), "position", position, "velocity", velocity};
                  EliteDiagnostics.record(entity, "far_projectile", "CLIENT_SIMULATION_STATE", var6);
               } else {
                  if (message.getPaused() && paused.get(entity) == null) {
                     Vec3 var10001 = entity.position();
                     Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
                     FarFlightPauseReport.paused(entity, var10001, position, velocity);
                  }

                  entity.setPos(position);
                  entity.xo = message.getX();
                  entity.yo = message.getY();
                  entity.zo = message.getZ();
                  entity.xOld = message.getX();
                  entity.yOld = message.getY();
                  entity.zOld = message.getZ();
                  entity.setDeltaMovement(message.getPaused() ? Vec3.ZERO : velocity);
                  if (message.getPaused()) {
                     paused.put(entity, new FarProjectilePlayback.PausedFlight(position, velocity));
                  } else {
                     paused.remove(entity);
                  }

                  Object[] var5 = new Object[]{"paused", message.getPaused(), "position", position, "velocity", entity.getDeltaMovement()};
                  EliteDiagnostics.record(entity, "far_projectile", "CLIENT_SIMULATION_STATE", var5);
               }
            }
         }
      }
   }

   public final void finalImpactArrived(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!(entity instanceof SmoothedBallisticProjectile) || !((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()) {
         int $i$a$_check_FarProjectilePlayback$finalImpactArrived$1 = 0;
         String var4 = "Final impact point for " + entity.getStringUUID() + ": not a client-flown round";
         throw new IllegalStateException(var4.toString());
      } else if (paused.remove(entity) != null) {
         ((SmoothedBallisticProjectile)entity).clientFarFlightPaused(false);
         Object[] var2 = new Object[]{"paused", false, "ended_by", "final_impact_point"};
         EliteDiagnostics.record(entity, "far_projectile", "CLIENT_SIMULATION_STATE", var2);
      }
   }

   @JvmStatic
   @Nullable
   public static final Vec3 pausedVelocity(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      FarProjectilePlayback.PausedFlight var10000 = paused.get(entity);
      return var10000 != null ? var10000.getVelocity() : null;
   }

   @JvmStatic
   public static final boolean hold(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      FarProjectilePlayback.PausedFlight var10000 = paused.get(entity);
      if (var10000 != null) {
         Vec3 var2 = var10000.getPosition();
         if (var2 != null) {
            Vec3 position = var2;
            if (entity instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()) {
               return false;
            }

            entity.setPos(position);
            entity.setDeltaMovement(Vec3.ZERO);
            entity.xo = position.x;
            entity.yo = position.y;
            entity.zo = position.z;
            entity.xOld = position.x;
            entity.yOld = position.y;
            entity.zOld = position.z;
            return true;
         }
      }

      return false;
   }

      private static final class PausedFlight {
      @NotNull
      private final Vec3 position;
      @NotNull
      private final Vec3 velocity;

      public PausedFlight(@NotNull Vec3 position, @NotNull Vec3 velocity) {
         super();
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         this.position = position;
         this.velocity = velocity;
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      @NotNull
      public final Vec3 getVelocity() {
         return this.velocity;
      }

      @NotNull
      public final Vec3 component1() {
         return this.position;
      }

      @NotNull
      public final Vec3 component2() {
         return this.velocity;
      }

      @NotNull
      public final FarProjectilePlayback.PausedFlight copy(@NotNull Vec3 position, @NotNull Vec3 velocity) {
         Intrinsics.checkNotNullParameter(position, "position");
         Intrinsics.checkNotNullParameter(velocity, "velocity");
         return new FarProjectilePlayback.PausedFlight(position, velocity);
      }

      // $VF: synthetic method
      public static FarProjectilePlayback.PausedFlight copy$default(FarProjectilePlayback.PausedFlight var0, Vec3 var1, Vec3 var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.position;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.velocity;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "PausedFlight(position=" + this.position + ", velocity=" + this.velocity + ")";
      }

      @Override
      public int hashCode() {
         int result = this.position.hashCode();
         return result * 31 + this.velocity.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarProjectilePlayback.PausedFlight var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.position, var2.position) ? false : Intrinsics.areEqual(this.velocity, var2.velocity);
         }
      }
   }
}
