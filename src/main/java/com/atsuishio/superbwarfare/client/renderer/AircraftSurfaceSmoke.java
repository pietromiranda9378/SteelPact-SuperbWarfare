package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class AircraftSurfaceSmoke {
   @NotNull
   public static final AircraftSurfaceSmoke INSTANCE = new AircraftSurfaceSmoke();
   @NotNull
   private static final LinkedHashMap<VehicleEntity, Long> seen = new LinkedHashMap<>();
   @Nullable
   private static Object level;
   private static long tick;
   private static long nextObserveDiagnostic;
   private static long nextEmitDiagnostic;

   private AircraftSurfaceSmoke() {
   }

   private final boolean damaged(VehicleEntity vehicle, ResourceLocation id) {
      if (!FarVehicleCopies.isCopy(vehicle)) {
         return AircraftSurfaceModules.damaged(vehicle, id);
      } else {
         FarVehiclePresentation index = FarVehicleCopies.frame(vehicle);
         if (index != null) {
            FarVehicleSnapshot var5 = index.getSnapshot();
            if (var5 != null) {
               Map var6 = var5.getVisualData();
               if (var6 != null) {
                  String var7 = (String)var6.get("sbw_surface_damage");
                  if (var7 != null) {
                     Integer var8 = StringsKt.toIntOrNull(var7);
                     if (var8 != null) {
                        int bits = var8;
                        int indexx = AircraftSurfaceModules.ids.indexOf(id);
                        return indexx >= 0 && (bits & 1 << indexx) != 0;
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   public final void observe(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageEffects.INSTANCE.observe(vehicle);
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         long gameTime = var10000.getGameTime();
         if (vehicle.getVehicleType() == VehicleType.AIRPLANE && EliteDiagnostics.isClientEnabled() && gameTime >= nextObserveDiagnostic) {
            nextObserveDiagnostic = gameTime + 20;
            Object[] var4 = new Object[]{
               "vehicle",
               vehicle.getUUID(),
               "same_level",
               vehicle.level() == Minecraft.getInstance().level,
               "fixed_wing",
               vehicle.isFixedWingFlightVehicle(),
               "copy",
               FarVehicleCopies.isCopy(vehicle),
               "left",
               this.damaged(vehicle, AircraftSurfaceModules.WING_LEFT),
               "right",
               this.damaged(vehicle, AircraftSurfaceModules.WING_RIGHT),
               "module_count",
               vehicle.computed().getAircraftSurfaceModules().size(),
               "module_snapshot",
               vehicle.getEntityData().get(VehicleEntity.MODULE_STATE_SNAPSHOT),
               "client_clock",
               tick
            };
            EliteDiagnostics.recordClient(gameTime, "aircraft_surface_smoke", "OBSERVED", var4);
         }

         if (vehicle.level() == Minecraft.getInstance().level && vehicle.isFixedWingFlightVehicle()) {
            if (this.damaged(vehicle, AircraftSurfaceModules.WING_LEFT) || this.damaged(vehicle, AircraftSurfaceModules.WING_RIGHT)) {
               if (seen.size() >= 64 && !seen.containsKey(vehicle)) {
                  LinkedHashMap var5 = seen;
                  Set var10001 = seen.keySet();
                  Intrinsics.checkNotNullExpressionValue(var10001, "<get-keys>(...)");
                  var5.remove(CollectionsKt.first(var10001));
               }

               seen.put(vehicle, tick);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_tick_1(@NotNull ClientTickEvent event) {
      INSTANCE.tick(event);
   }

   public final void tick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (level != mc.level) {
            seen.clear();
            level = mc.level;
            tick = 0L;
            nextObserveDiagnostic = 0L;
            nextEmitDiagnostic = 0L;
         }

         if (mc.level != null && !mc.isPaused()) {
            int remaining = (int)(tick++);
            if (tick % 20L == 0L && EliteDiagnostics.isClientEnabled()) {
               ClientLevel var10000 = mc.level;
               Intrinsics.checkNotNull(mc.level);
               long var16 = var10000.getGameTime();
               Object[] var13 = new Object[]{"seen", seen.size(), "client_clock", tick};
               EliteDiagnostics.recordClient(var16, "aircraft_surface_smoke", "TICK", var13);
            }

            seen.entrySet().removeIf(_a0 -> AircraftSurfaceSmoke.tick$lambda$0((Entry)_a0));
            if (tick % 4L == 0L) {
               remaining = 32;

               for (VehicleEntity vehicle : (java.util.Set<VehicleEntity>)seen.keySet()) {
                  Intrinsics.checkNotNullExpressionValue(vehicle, "next(...)");
                  ResourceLocation[] id = new ResourceLocation[]{AircraftSurfaceModules.WING_LEFT, AircraftSurfaceModules.WING_RIGHT};

                  for (ResourceLocation idx : CollectionsKt.listOf(id)) {
                     if (remaining <= 0) {
                        return;
                     }

                     if (this.damaged(vehicle, idx)) {
                        Vec3 point = AircraftSurfaceModules.INSTANCE.smokeEmissionPosition(vehicle, idx, 1.0F);
                        Particle _p;
                        if (point != null) {
                           int $i$a$_let_AircraftSurfaceSmoke$tick$particle$1 = 0;
                           _p = mc.particleEngine.createParticle((ParticleOptions)ParticleTypes.LARGE_SMOKE, point.x, point.y, point.z, 0.0, 0.035, 0.0);
                        } else {
                           _p = null;
                        }

                        Particle particle = _p;
                        if (EliteDiagnostics.isClientEnabled()) {
                           ClientLevel _lvl = mc.level;
                           Intrinsics.checkNotNull(mc.level);
                           if (_lvl.getGameTime() >= nextEmitDiagnostic) {
                              _lvl = mc.level;
                              Intrinsics.checkNotNull(mc.level);
                              nextEmitDiagnostic = _lvl.getGameTime() + 20;
                              _lvl = mc.level;
                              Intrinsics.checkNotNull(mc.level);
                              long var22 = _lvl.getGameTime();
                              Object[] var10 = new Object[]{"vehicle", vehicle.getUUID(), "surface", idx, "point", point, "created", particle != null};
                              EliteDiagnostics.recordClient(var22, "aircraft_surface_smoke", "EMIT", var10);
                           }
                        }

                        if (point != null) {
                           remaining--;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static final boolean tick$lambda$0(Entry it) {
      Intrinsics.checkNotNullParameter(it, "it");
      if (!((VehicleEntity)it.getKey()).isRemoved() && !((VehicleEntity)it.getKey()).isWreck()) {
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
