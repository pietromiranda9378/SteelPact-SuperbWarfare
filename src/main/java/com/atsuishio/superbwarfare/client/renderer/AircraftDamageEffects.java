package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageEngine;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;
import org.joml.Vector3f;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftDamageEffects {
   @NotNull
   public static final AircraftDamageEffects INSTANCE = new AircraftDamageEffects();
   private static final long FLAME_TICKS = 100L;
   @NotNull
   private static final DustParticleOptions LEAK = new DustParticleOptions(new Vector3f(0.8F, 0.82F, 0.84F), 1.3F);
   @NotNull
   private static final LinkedHashMap<VehicleEntity, Long> seen = new LinkedHashMap<>();
   @NotNull
   private static final WeakHashMap<VehicleEntity, Map<Integer, Long>> engineDied = new WeakHashMap<>();
   private static long tick;

   private AircraftDamageEffects() {
   }

   public final void observe(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (vehicle.level() == Minecraft.getInstance().level && AircraftDamageSections.segmented(vehicle)) {
         if (seen.size() >= 32 && !seen.containsKey(vehicle)) {
            LinkedHashMap var10000 = seen;
            Set var10001 = seen.keySet();
            Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
            var10000.remove(CollectionsKt.first(var10001));
         }

         seen.put(vehicle, tick);
      }
   }

   @Nullable
   public final Pair<ParticleOptions, Integer> smokeBand$superbwarfare(double fraction) {
      return fraction > 0.6
         ? null
         : (
            fraction > 0.4
               ? TuplesKt.to(ParticleTypes.SMOKE, 3)
               : (
                  fraction > 0.2
                     ? TuplesKt.to(ParticleTypes.LARGE_SMOKE, 2)
                     : (fraction > 0.0 ? TuplesKt.to(ParticleTypes.CAMPFIRE_COSY_SMOKE, 1) : TuplesKt.to(ParticleTypes.SMOKE, 6))
               )
         );
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && !mc.isPaused()) {
            int budget = (int)(tick++);
            seen.entrySet().removeIf(_a0 -> AircraftDamageEffects.tick$lambda$0((Entry)_a0));
            budget = 48;

            for (Object var10000 : seen.keySet()) {
               Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
               VehicleEntity vehicle = (VehicleEntity)var10000;
               var10000 = AircraftDamageSections.layout(vehicle);
               if (var10000 != null) {
                  AircraftDamageLayout layout = (AircraftDamageLayout)var10000;
                  Matrix4d frame = new Matrix4d((Matrix4dc)vehicle.getVehicleTransform(1.0F));
                  Intrinsics.checkNotNull(mc);
                  budget -= this.engines(mc, vehicle, layout, frame, budget);
                  if (budget <= 0) {
                     return;
                  }

                  budget -= this.leaks(mc, vehicle, layout, frame, budget);
                  if (budget <= 0) {
                     return;
                  }
               }
            }
         }
      }
   }

   private final Vec3 world(Matrix4d frame, Vec3 local) {
      Vector3d point = frame.transformPosition(new Vector3d(local.x, local.y, local.z));
      return new Vec3(point.x, point.y, point.z);
   }

   private final int engines(Minecraft mc, VehicleEntity vehicle, AircraftDamageLayout layout, Matrix4d frame, int budget) {
      int used = 0;
      Map $this$getOrPut$iv = engineDied;
      int $i$f$getOrPut = 0;
      Object value$iv = $this$getOrPut$iv.get(vehicle);
      Object var10000;
      Map _diedMap;
      if (value$iv == null) {
         int $i$a$_getOrPut_AircraftDamageEffects$engines$died$1 = 0;
         Map answer$iv = new HashMap();
         $this$getOrPut$iv.put(vehicle, answer$iv);
         _diedMap = answer$iv;
      } else {
         _diedMap = (Map)value$iv;
      }

      Map died = _diedMap;
      Iterator var22 = layout.getEngines().iterator();
      $i$f$getOrPut = 0;

      while (var22.hasNext()) {
         int index = $i$f$getOrPut++;
         AircraftDamageEngine engine = (AircraftDamageEngine)var22.next();
         if (used >= budget) {
            break;
         }

         double fraction = AircraftDamageSections.engineFraction(vehicle, index);
         Vec3 point = this.world(frame, engine.getExhaust());
         if (fraction <= 0.0) {
            Object key$iv = index;
            int $i$f$getOrPutx = 0;
            Object value$ivx = died.get(key$iv);
            if (value$ivx == null) {
               int $i$a$_getOrPut_AircraftDamageEffects$engines$since$1 = 0;
               Object answer$iv = tick;
               died.put(key$iv, answer$iv);
               var10000 = answer$iv;
            } else {
               var10000 = value$ivx;
            }

            long since = ((Number)var10000).longValue();
            if (tick - since < 100L) {
               Vector3d out = frame.transformDirection(new Vector3d(engine.getDirection().x, engine.getDirection().y, engine.getDirection().z));
               ClientLevel _lvl = mc.level;
               Intrinsics.checkNotNull(_lvl);
               _lvl.addParticle((ParticleOptions)ParticleTypes.FLAME, point.x, point.y, point.z, out.x * 0.35, out.y * 0.35, out.z * 0.35);
               _lvl.addParticle((ParticleOptions)ParticleTypes.LAVA, point.x, point.y, point.z, 0.0, 0.0, 0.0);
               used += 2;
            }
         } else {
            died.remove(index);
         }

         Pair var33 = this.smokeBand$superbwarfare(fraction);
         if (var33 != null) {
            Pair var27 = var33;
            ParticleOptions particle = (ParticleOptions)var27.component1();
            int period = ((Number)var27.component2()).intValue();
            if (tick % period == 0L) {
               ClientLevel _lvl2 = mc.level;
               Intrinsics.checkNotNull(_lvl2);
               _lvl2.addAlwaysVisibleParticle(particle, true, point.x, point.y, point.z, 0.0, 0.01, 0.0);
               used++;
            }
         }
      }

      return used;
   }

   private final int leaks(Minecraft mc, VehicleEntity vehicle, AircraftDamageLayout layout, Matrix4d frame, int budget) {
      if (tick % 2L != 0L) {
         return 0;
      } else {
         int used = 0;

         for (AircraftDamageSurface surface : layout.getSurfaces()) {
            if (used >= budget) {
               break;
            }

            Iterable $this$firstOrNull$iv = (Iterable)CollectionsKt.getIndices(surface.getSections());
            int $i$f$firstOrNull = 0;
            Iterator point = $this$firstOrNull$iv.iterator();

            while (true) {
               Object var10000;
               if (point.hasNext()) {
                  Object element$iv = point.next();
                  int it = ((Number)element$iv).intValue();
                  int $i$a$_firstOrNull_AircraftDamageEffects$leaks$brokenFrom$1 = 0;
                  if (!AircraftDamageSections.gone(vehicle, AircraftDamageSections.moduleId(surface.getId(), it))) {
                     continue;
                  }

                  var10000 = (Integer)element$iv;
               } else {
                  var10000 = null;
               }

               var10000 = var10000;
               if (var10000 != null) {
                  int brokenFrom = ((Number)var10000).intValue();
                  if (brokenFrom != 0) {
                     AircraftTerrainBox stump = surface.getSections().get(brokenFrom - 1);
                     Vec3 centre = stump.getMinimum().add(stump.getMaximum()).scale(0.5);
                     Vec3 local = Intrinsics.areEqual(surface.getKind(), "RUDDER")
                        ? new Vec3(centre.x, stump.getMaximum().y, centre.z)
                        : (
                           Intrinsics.areEqual(surface.getKind(), "TAIL")
                              ? new Vec3(centre.x, centre.y, stump.getMinimum().z)
                              : (centre.x >= 0.0 ? new Vec3(stump.getMaximum().x, centre.y, centre.z) : new Vec3(stump.getMinimum().x, centre.y, centre.z))
                        );
                     Vec3 pointx = this.world(frame, local);
                     ClientLevel var21 = mc.level;
                     Intrinsics.checkNotNull(mc.level);
                     var21.addAlwaysVisibleParticle((ParticleOptions)LEAK, true, pointx.x, pointx.y, pointx.z, 0.0, 0.0, 0.0);
                     used++;
                  }
               }
               break;
            }
         }

         return used;
      }
   }

   private static final boolean tick$lambda$0(Entry it) {
      Intrinsics.checkNotNullParameter(it, "it");
      if (!((VehicleEntity)it.getKey()).isRemoved()) {
         long var10000 = tick;
         Object var10001 = it.getValue();
         Intrinsics.checkNotNullExpressionValue(var10001, "<get-value>(...)");
         if (var10000 - ((Number)var10001).longValue() <= 20L) {
            return false;
         }
      }

      return true;
   }

   private static final boolean tick$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }
}
