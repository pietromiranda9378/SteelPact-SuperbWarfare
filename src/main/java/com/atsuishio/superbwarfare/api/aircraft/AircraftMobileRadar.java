package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.api.vehicle.weapon.GroundSamLauncher;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.TickEvent.LevelTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(modid = "superbwarfare")
public final class AircraftMobileRadar {
   @NotNull
   public static final AircraftMobileRadar INSTANCE = new AircraftMobileRadar();
   public static final int MAX_RANGE = 5000;
   @NotNull
   private static final WeakHashMap<VehicleEntity, AircraftMobileRadar.RadarState> states = new WeakHashMap<>();
   @NotNull
   private static final Lazy api$delegate = LazyKt.lazy(AircraftMobileRadar::api_delegate$lambda$1);
   @NotNull
   private static final Lazy ffaMaxRange$delegate = LazyKt.lazy(AircraftMobileRadar::ffaMaxRange_delegate$lambda$3);

   private AircraftMobileRadar() {
   }

   private final Pair<Method, Method> getApi() {
      Lazy var1 = api$delegate;
      return (Pair<Method, Method>)var1.getValue();
   }

   public final int getFfaMaxRange$superbwarfare() {
      Lazy var1 = ffaMaxRange$delegate;
      return ((Number)var1.getValue()).intValue();
   }

   private final long currentRevision() {
      return AircraftArmamentRegistry.INSTANCE.getRevision() * 31L + GroundSamLauncher.INSTANCE.getRevision();
   }

   private final void resolveConfig(VehicleEntity vehicle, AircraftMobileRadar.RadarState state, long revision) {
      if (state.getDefRevision() != revision) {
         JsonObject radar;
         Integer groundRange;
         boolean var10;
         label59: {
            JsonObject var10000 = AircraftArmamentManager.definition(vehicle);
            radar = var10000 != null ? var10000.getAsJsonObject("Radar") : null;
            groundRange = radar == null ? GroundSamLauncher.radarRange(vehicle) : null;
            if (radar != null) {
               JsonElement var9 = radar.get("Enabled");
               if (var9 != null) {
                  var10 = var9.getAsBoolean();
                  break label59;
               }
            }

            var10 = false;
         }

         boolean enabledByDef = var10 || groundRange != null;
         int configuredRange;
         if (enabledByDef) {
            if (groundRange != null) {
               configuredRange = groundRange;
            } else {
               Integer var12 = null;
               label45: {
                  if (radar != null) {
                     JsonElement var11 = radar.get("Range");
                     if (var11 != null) {
                        var12 = var11.getAsInt();
                        break label45;
                     }
                  }

                  var12 = null;
               }

               configuredRange = var12 != null ? var12 : 1000;
            }

            configuredRange = RangesKt.coerceAtMost(configuredRange, this.getFfaMaxRange$superbwarfare());
         } else {
            configuredRange = 0;
         }
         state.setHasRadar(enabledByDef);
         state.setRange(configuredRange);
         state.setDefRevision(revision);
      }
   }

   private final void update(VehicleEntity vehicle, AircraftMobileRadar.RadarState state, long revision) {
      if (state.getDefRevision() != revision) {
         this.resolveConfig(vehicle, state, revision);
      }

      if (!state.getHasRadar() && !state.getFfaRegistered()) {
         state.setEnabled(false);
      } else {
         boolean alive = !vehicle.isRemoved() && !vehicle.isWreck() && vehicle.getHealth() > 0.0F;
         boolean shouldRegister = alive && state.getHasRadar() && state.getRange() >= 16;
         int targetRange = shouldRegister ? state.getRange() : -1;
         state.setEnabled(shouldRegister && !vehicle.getPersistentData().getBoolean("FfaRadarOff"));
         if (shouldRegister != state.getFfaRegistered() || targetRange != state.getFfaRange()) {
            AircraftMobileRadar var8 = this;

            try {
               Pair var17;
               AircraftMobileRadar $this$update_u24lambda_u244 = var8;
               int $i$a$_runCatching_AircraftMobileRadar$update$1 = 0;
               label55:
               if (shouldRegister) {
                  var17 = $this$update_u24lambda_u244.getApi();
                  if (var17 != null) {
                     Method var19 = (Method)var17.getFirst();
                     if (var19 != null) {
                        Object[] var15 = new Object[]{vehicle, targetRange};
                        var17 = (Pair)var19.invoke(null, var15);
                        break label55;
                     }
                  }

                  var17 = null;
               } else {
                  label90: {
                     var17 = $this$update_u24lambda_u244.getApi();
                     if (var17 != null) {
                        Method var16 = (Method)var17.getSecond();
                        if (var16 != null) {
                           Object[] var11 = new Object[]{vehicle};
                           var17 = (Pair)var16.invoke(null, var11);
                           break label90;
                        }
                     }

                     var17 = null;
                  }
               }

               Object var14 = ((Object)(var17));
            } catch (Throwable var12) {
               Object $this$update_u24lambda_u244 = ((Object)(ResultKt.createFailure(var12)));
            }

            state.setFfaRegistered(shouldRegister);
            state.setFfaRange(targetRange);
         }
      }
   }

   @JvmStatic
   public static final void refresh(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide) {
         Map $this$getOrPut$iv = states;
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(vehicle);
         Object var10000;
         if (value$iv == null) {
            int $i$a$_getOrPut_AircraftMobileRadar$refresh$state$1 = 0;
            Object answer$iv = new AircraftMobileRadar.RadarState(false, false, 0, 0L, false, 0, 63, null);
            $this$getOrPut$iv.put(vehicle, answer$iv);
            var10000 = answer$iv;
         } else {
            var10000 = value$iv;
         }

         AircraftMobileRadar.RadarState state = (AircraftMobileRadar.RadarState)var10000;
         INSTANCE.update(vehicle, state, INSTANCE.currentRevision());
      }
   }

   @JvmStatic
   public static final boolean isRadarEmitting(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftMobileRadar.RadarState var10000 = states.get(vehicle);
      if (var10000 == null) {
         return false;
      } else {
         AircraftMobileRadar.RadarState state = var10000;
         return state.getHasRadar() && state.getEnabled();
      }
   }

   @JvmStatic
   public static final boolean hasRadar(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftMobileRadar.RadarState var10000 = states.get(vehicle);
      if (var10000 == null) {
         return false;
      } else {
         AircraftMobileRadar.RadarState state = var10000;
         return state.getHasRadar();
      }
   }

   @SubscribeEvent
   public static void __sub_joined_1(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.joined(event);
   }

   public final void joined(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity var10000 = event.getEntity();
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntity(...)");
      tracked(var10000);
   }

   @JvmStatic
   public static final void tracked(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!entity.level().isClientSide) {
         VehicleEntity var10000 = entity instanceof VehicleEntity ? (VehicleEntity)entity : null;
         if ((entity instanceof VehicleEntity ? (VehicleEntity)entity : null) != null) {
            VehicleEntity it = var10000;
            int $i$a$_let_AircraftMobileRadar$tracked$1 = 0;
            Map $this$getOrPut$iv = states;
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(it);
            AircraftMobileRadar.RadarState state;
            if (value$iv == null) {
               int $i$a$_getOrPut_AircraftMobileRadar$tracked$1$state$1 = 0;
               AircraftMobileRadar.RadarState answer$iv = new AircraftMobileRadar.RadarState(false, false, 0, 0L, false, 0, 63, null);
               $this$getOrPut$iv.put(it, answer$iv);
               state = answer$iv;
            } else {
               state = (AircraftMobileRadar.RadarState)value$iv;
            }
            INSTANCE.update(it, state, INSTANCE.currentRevision());
         }
      }
   }

   @SubscribeEvent
   public static void __sub_left_2(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.left(event);
   }

   public final void left(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity var2 = event.getEntity();
      VehicleEntity var10000 = var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null;
      if ((var2 instanceof VehicleEntity ? (VehicleEntity)var2 : null) != null) {
         VehicleEntity vehicle = var10000;
         int $i$a$_let_AircraftMobileRadar$left$1 = 0;
         AircraftMobileRadar.RadarState previous = states.remove(vehicle);
         if (previous != null ? previous.getFfaRegistered() : false) {
            AircraftMobileRadar var6 = INSTANCE;

            try {
               label36: {
                  int $i$a$_runCatching_AircraftMobileRadar$left$1$1 = 0;
                  Pair var12 = var6.getApi();
                  if (var12 != null) {
                     Method var13 = (Method)var12.getSecond();
                     if (var13 != null) {
                        Object[] var9 = new Object[]{vehicle};
                        var10000 = (VehicleEntity)var13.invoke(null, var9);
                        break label36;
                     }
                  }

                  var10000 = null;
               }

               Object var11 = ((Object)(var10000));
            } catch (Throwable var10) {
               Object $this$left_u24lambda_u249_u24lambda_u248 = ((Object)(ResultKt.createFailure(var10)));
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_3(@NotNull LevelTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull LevelTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END && !event.level.isClientSide) {
         if (event.level.getGameTime() % 20L == 0L) {
            long revision = this.currentRevision();
            Iterator iterator = states.entrySet().iterator();

            while (iterator.hasNext()) {
               Entry entry = (Entry)iterator.next();
               Intrinsics.checkNotNullExpressionValue(entry, "next(...)");
               VehicleEntity vehicle = (VehicleEntity)entry.getKey();
               AircraftMobileRadar.RadarState state = (AircraftMobileRadar.RadarState)entry.getValue();
               if (vehicle.isRemoved()) {
                  if (state.getFfaRegistered()) {
                     AircraftMobileRadar var8 = this;

                     try {
                        Object _tickRes;
                        label51: {
                           AircraftMobileRadar $this$tick_u24lambda_u2410 = var8;
                           int $i$a$_runCatching_AircraftMobileRadar$tick$1 = 0;
                           Pair var10000 = $this$tick_u24lambda_u2410.getApi();
                           if (var10000 != null) {
                              Method var16 = (Method)var10000.getSecond();
                              if (var16 != null) {
                                 Object[] var11 = new Object[]{vehicle};
                                 _tickRes = var16.invoke(null, var11);
                                 break label51;
                              }
                           }

                           _tickRes = null;
                        }

                        Object var14 = _tickRes;
                     } catch (Throwable var12) {
                        Object $this$tick_u24lambda_u2410 = ((Object)(ResultKt.createFailure(var12)));
                     }
                  }

                  iterator.remove();
               } else if (vehicle.level() == event.level && (state.getHasRadar() || state.getFfaRegistered() || state.getDefRevision() != revision)) {
                  Intrinsics.checkNotNull(vehicle);
                  Intrinsics.checkNotNull(state);
                  this.update(vehicle, state, revision);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_stopped_4(@NotNull ServerStoppedEvent event) {
      INSTANCE.stopped(event);
   }

   public final void stopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      states.clear();
   }

   private static final Pair api_delegate$lambda$1() {
      AircraftMobileRadar var0 = INSTANCE;

      Object $this$api_delegate_u24lambda_u241_u24lambda_u240;
      try {
         int $i$a$_runCatching_AircraftMobileRadar$api$2$1 = 0;
         Class cls = Class.forName("dev.ballistics.MobileRadarHooks");
         Class[] var4 = new Class[]{Entity.class, int.class};
         Method var10000 = cls.getMethod("setRadar", var4);
         var4 = new Class[]{Entity.class};
         $this$api_delegate_u24lambda_u241_u24lambda_u240 = ((Object)(TuplesKt.to(var10000, cls.getMethod("clearRadar", var4))));
      } catch (Throwable var5) {
         $this$api_delegate_u24lambda_u241_u24lambda_u240 = ((Object)(ResultKt.createFailure(var5)));
      }

      return (Pair)((($this$api_delegate_u24lambda_u241_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$api_delegate_u24lambda_u241_u24lambda_u240);
   }

   private static final int ffaMaxRange_delegate$lambda$3() {
      AircraftMobileRadar var0 = INSTANCE;

      Object $this$ffaMaxRange_delegate_u24lambda_u243_u24lambda_u242;
      try {
         int $i$a$_runCatching_AircraftMobileRadar$ffaMaxRange$2$1 = 0;
         $this$ffaMaxRange_delegate_u24lambda_u243_u24lambda_u242 = ((Object)(Class.forName("dev.ballistics.MobileRadarHooks").getField("MAX_RANGE").getInt(null)));
      } catch (Throwable var3) {
         $this$ffaMaxRange_delegate_u24lambda_u243_u24lambda_u242 = ((Object)(ResultKt.createFailure(var3)));
      }

      Integer var5 = 4096;
      return ((Number)(
            (($this$ffaMaxRange_delegate_u24lambda_u243_u24lambda_u242) instanceof kotlin.Result.Failure) ? var5 : $this$ffaMaxRange_delegate_u24lambda_u243_u24lambda_u242
         ))
         .intValue();
   }

      private static final class RadarState {
      private boolean hasRadar;
      private boolean enabled;
      private int range;
      private long defRevision;
      private boolean ffaRegistered;
      private int ffaRange;

      public RadarState(boolean hasRadar, boolean enabled, int range, long defRevision, boolean ffaRegistered, int ffaRange) {
         this.hasRadar = hasRadar;
         this.enabled = enabled;
         this.range = range;
         this.defRevision = defRevision;
         this.ffaRegistered = ffaRegistered;
         this.ffaRange = ffaRange;
      }

      // $VF: synthetic method
      public RadarState(boolean var1, boolean var2, int var3, long var4, boolean var6, int var7, int var8, DefaultConstructorMarker var9) {
      this(((var8 & 1) != 0 ? (false) : var1), ((var8 & 2) != 0 ? (false) : var2), ((var8 & 4) != 0 ? (0) : var3), ((var8 & 8) != 0 ? (Long.MIN_VALUE) : var4), ((var8 & 16) != 0 ? (false) : var6), ((var8 & 32) != 0 ? (-1) : var7));
   }

      public final boolean getHasRadar() {
         return this.hasRadar;
      }

      public final void setHasRadar(boolean var1) {
         this.hasRadar = var1;
      }

      public final boolean getEnabled() {
         return this.enabled;
      }

      public final void setEnabled(boolean var1) {
         this.enabled = var1;
      }

      public final int getRange() {
         return this.range;
      }

      public final void setRange(int var1) {
         this.range = var1;
      }

      public final long getDefRevision() {
         return this.defRevision;
      }

      public final void setDefRevision(long var1) {
         this.defRevision = var1;
      }

      public final boolean getFfaRegistered() {
         return this.ffaRegistered;
      }

      public final void setFfaRegistered(boolean var1) {
         this.ffaRegistered = var1;
      }

      public final int getFfaRange() {
         return this.ffaRange;
      }

      public final void setFfaRange(int var1) {
         this.ffaRange = var1;
      }

      public RadarState() {
         this(false, false, 0, 0L, false, 0, 63, null);
      }
   }
}
