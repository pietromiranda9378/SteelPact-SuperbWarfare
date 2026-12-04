package com.atsuishio.superbwarfare.api.vehicle.flight;

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceModuleInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.LoggerFactory;

public final class AircraftWreckBreakup {
   @NotNull
   public static final AircraftWreckBreakup INSTANCE = new AircraftWreckBreakup();
   @NotNull
   private static final AtomicBoolean missingShearSoundLogged = new AtomicBoolean(false);
   public static final int LEFT = 1;
   public static final int RIGHT = 2;
   public static final long IMPACT_EVENT_TICKS = 8L;
   @NotNull
   private static final WeakHashMap<VehicleEntity, Long> momentumStamps = new WeakHashMap<>();

   private AircraftWreckBreakup() {
   }

   @JvmStatic
   public static final boolean detachedAt(@NotNull VehicleEntity vehicle, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(point, "point");
      if (AircraftDamageSections.onBrokenSection(vehicle, point)) {
         return true;
      } else {
         int missing = mask(vehicle);
         if (missing == 0) {
            return false;
         } else {
            Pair[] var4 = new Pair[]{TuplesKt.to(1, "superbwarfare:wing_left"), TuplesKt.to(2, "superbwarfare:wing_right")};

            for (Pair var22 : CollectionsKt.listOf(var4)) {
               int side = ((Number)var22.component1()).intValue();
               String id = (String)var22.component2();
               if ((missing & side) != 0) {
                  Iterable $this$firstOrNull$iv = vehicle.computed().getAircraftSurfaceModules();
                  int $i$f$firstOrNull = 0;
                  Iterator var11 = $this$firstOrNull$iv.iterator();

                  Object var10000;
                  while (true) {
                     if (!var11.hasNext()) {
                        var10000 = null;
                        break;
                     }

                     Object element$iv = var11.next();
                     AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv;
                     int $i$a$_firstOrNull_AircraftWreckBreakup$detachedAt$boxes$1 = 0;
                     if (Intrinsics.areEqual(it.getId(), id)) {
                        var10000 = (AircraftSurfaceModuleInfo)element$iv;
                        break;
                     }
                  }

                  var10000 = var10000;
                  if (var10000 != null) {
                     List var38 = var10000.getHitboxes();
                     if (var38 != null) {
                        List boxes = var38;
                        if (!boxes.isEmpty()) {
                           Iterable var8 = boxes;
                           double var18 = point.x;
                           Iterator var24 = var8.iterator();
                           if (!var24.hasNext()) {
                              throw new NoSuchElementException();
                           }

                           AircraftSurfaceBox it = (AircraftSurfaceBox)var24.next();
                           int $i$a$_minOf_AircraftWreckBreakup$detachedAt$1 = 0;
                           double var30 = it.getMin().x;

                           while (var24.hasNext()) {
                              AircraftSurfaceBox itx = (AircraftSurfaceBox)var24.next();
                              int $i$a$_minOf_AircraftWreckBreakup$detachedAt$1x = 0;
                              double var16 = itx.getMin().x;
                              var30 = Math.min(var30, var16);
                           }

                           if (var18 >= var30 - 0.15) {
                              var8 = boxes;
                              var18 = point.x;
                              Iterator var25 = var8.iterator();
                              if (!var25.hasNext()) {
                                 throw new NoSuchElementException();
                              }

                              AircraftSurfaceBox itx = (AircraftSurfaceBox)var25.next();
                              int $i$a$_maxOf_AircraftWreckBreakup$detachedAt$2 = 0;
                              var30 = itx.getMax().x;

                              while (var25.hasNext()) {
                                 AircraftSurfaceBox itxx = (AircraftSurfaceBox)var25.next();
                                 int $i$a$_maxOf_AircraftWreckBreakup$detachedAt$2x = 0;
                                 double var35 = itxx.getMax().x;
                                 var30 = Math.max(var30, var35);
                              }

                              if (var18 <= var30 + 0.15) {
                                 return true;
                              }
                           }
                        }
                     }
                  }
               }
            }

            return false;
         }
      }
   }

   @JvmStatic
   public static final int mask(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return INSTANCE.outcome$superbwarfare(Math.floorMod(id.hashCode(), 100));
   }

   @JvmStatic
   public static final int delayTicks(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return 40 + (int)Math.floorMod(id.getMostSignificantBits() ^ id.getLeastSignificantBits() >>> 17, 161L);
   }

   public final int timedMask$superbwarfare(@NotNull UUID id, long age, boolean impacted) {
      Intrinsics.checkNotNullParameter(id, "id");
      int initial = mask(id);
      if (initial != 0) {
         return initial;
      } else if (age >= delayTicks(id) && !impacted) {
         return (id.getMostSignificantBits() & 1L) == 0L ? 1 : 2;
      } else {
         return 0;
      }
   }

   public final void update(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && vehicle.isWreck()) {
         boolean sectioned = AircraftDamageSections.segmented(vehicle);
         if (sectioned) {
            AircraftDamageSections.onKilled(vehicle);
            if (vehicle.getAircraftWreckWings() < 0) {
               detach$default(this, vehicle, 0, null, 4, null);
            }
         } else if (vehicle.getAircraftWreckWings() < 0) {
            UUID var10002 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10002, "getUUID(...)");
            detach$default(this, vehicle, mask(var10002), null, 4, null);
         }

         if (vehicle.getCrash() && vehicle.hasRecentFixedWingWorldContact()) {
            detach$default(this, vehicle, 3, null, 4, null);
         }

         if (!sectioned && vehicle.getAircraftWreckWings() == 0 && !vehicle.getSympatheticDetonated() && !vehicle.onGround() && !vehicle.isInFluidType()) {
            UUID var10003 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var10003, "getUUID(...)");
            detach$default(
               this, vehicle, this.timedMask$superbwarfare(var10003, vehicle.level().getGameTime() - vehicle.getAircraftWreckStart(), false), null, 4, null
            );
         }
      }
   }

   @JvmStatic
   public static final void recordMomentum(@NotNull VehicleEntity vehicle, @NotNull Vec3 momentum) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(momentum, "momentum");
      if (!vehicle.level().isClientSide) {
         double now = momentum.x;
         if (!Double.isInfinite(now) && !Double.isNaN(now)) {
            now = momentum.y;
            if (!Double.isInfinite(now) && !Double.isNaN(now)) {
               now = momentum.z;
               if (!Double.isInfinite(now) && !Double.isNaN(now)) {
                  long nowx = vehicle.level().getGameTime();
                  Vec3 stored = new Vec3(vehicle.getAircraftWreckMotionX(), vehicle.getAircraftWreckMotionY(), vehicle.getAircraftWreckMotionZ());
                  if (INSTANCE.keepsStoredMomentum$superbwarfare(stored, momentumStamps.get(vehicle), momentum, nowx)) {
                     return;
                  }

                  vehicle.setAircraftWreckMotionX((float)RangesKt.coerceIn(momentum.x, -99.0, 99.0));
                  vehicle.setAircraftWreckMotionY((float)RangesKt.coerceIn(momentum.y, -99.0, 99.0));
                  vehicle.setAircraftWreckMotionZ((float)RangesKt.coerceIn(momentum.z, -99.0, 99.0));
                  Long var5 = nowx;
                  momentumStamps.put(vehicle, var5);
                  return;
               }
            }
         }
      }
   }

   public final boolean keepsStoredMomentum$superbwarfare(@NotNull Vec3 stored, @Nullable Long storedAt, @NotNull Vec3 incoming, long now) {
      Intrinsics.checkNotNullParameter(stored, "stored");
      Intrinsics.checkNotNullParameter(incoming, "incoming");
      if (storedAt != null) {
         long var6 = now - storedAt;
         if ((0L <= var6 ? var6 < 9L : false) && stored.lengthSqr() >= incoming.lengthSqr()) {
            return true;
         }
      }

      return false;
   }

   public final void detach(@NotNull VehicleEntity vehicle, int sides, @NotNull Vec3 momentum) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(momentum, "momentum");
      if (!vehicle.level().isClientSide && this.supported(vehicle)) {
         int previous = RangesKt.coerceAtLeast(vehicle.getAircraftWreckWings(), 0);
         int next = previous | sides & 3;
         if (vehicle.getAircraftWreckStart() < 0L) {
            vehicle.setAircraftWreckStart(vehicle.level().getGameTime());
         }

         if (next != previous || vehicle.getAircraftWreckWings() < 0) {
            recordMomentum(vehicle, momentum);
            vehicle.setAircraftWreckWings(next);
            if (next != previous) {
               AircraftDamageSections.onWingDetached(vehicle, next ^ previous);
               Level soundId = vehicle.level();
               ServerLevel level = soundId instanceof ServerLevel ? (ServerLevel)soundId : null;
               if (level != null) {
                  ResourceLocation soundIdx = new ResourceLocation("berts_vehicle_pack", "impact_metal");
                  SoundEvent sound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(soundIdx);
                  if (sound != null) {
                     Vec3 var10002 = vehicle.getBoundingBox().getCenter();
                     Intrinsics.checkNotNullExpressionValue(var10002, "getCenter(...)");
                     SoundTool.playDistantSound$default(level, sound, var10002, 10.0F, 0.8F, vehicle, vehicle, null, "aircraft_wing_shear", 128, null);
                  } else if (missingShearSoundLogged.compareAndSet(false, true)) {
                     LoggerFactory.getLogger(AircraftWreckBreakup.class)
                        .error("[SBW AircraftBreakup] Missing required wing-shear sound '{}' for vehicle {}", soundIdx, vehicle.getType());
                  }

                  String side = ((next ^ previous) & 1) != 0 ? "superbwarfare:wing_left" : "superbwarfare:wing_right";
                  Vec3 var10000 = AircraftSurfaceModules.INSTANCE.wreckFirePosition(vehicle, new ResourceLocation(side), 1.0F);
                  if (var10000 == null) {
                     var10000 = vehicle.getBoundingBox().getCenter();
                  }

                  Vec3 position = var10000;
                  ExplosionBurstMessage.Companion var12 = ExplosionBurstMessage.Companion;
                  ExplosionBurstMessage.Recipe var13 = ExplosionBurstMessage.Recipe.AIR_MISSILE;
                  Intrinsics.checkNotNull(position);
                  var12.send(level, var13, position, vehicle.isInFluidType());
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static void detach$default(AircraftWreckBreakup var0, VehicleEntity var1, int var2, Vec3 var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = var1.getDeltaMovement();
      }

      var0.detach(var1, var2, var3);
   }

   @JvmStatic
   public static final void syncRepairedWings(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (!vehicle.level().isClientSide && !vehicle.isWreck() && INSTANCE.supported(vehicle)) {
         int current = vehicle.getAircraftWreckWings();
         if (current > 0) {
            AircraftDamageLayout layout = AircraftDamageSections.layout(vehicle);
            int next = current;
            Pair[] var5 = new Pair[]{TuplesKt.to(1, "wing_left"), TuplesKt.to(2, "wing_right")};

            for (Pair var17 : CollectionsKt.listOf(var5)) {
               int bit = ((Number)var17.component1()).intValue();
               String name = (String)var17.component2();
               if ((next & bit) != 0) {
                  AircraftDamageSurface var23;
                  label65: {
                     if (layout != null) {
                        List var10000 = layout.getSurfaces();
                        if (var10000 != null) {
                           Iterable $this$firstOrNull$iv = var10000;
                           int $i$f$firstOrNull = 0;
                           Iterator $i$f$none = $this$firstOrNull$iv.iterator();

                           while (true) {
                              if ($i$f$none.hasNext()) {
                                 Object element$iv = $i$f$none.next();
                                 AircraftDamageSurface it = (AircraftDamageSurface)element$iv;
                                 int $i$a$_firstOrNull_AircraftWreckBreakup$syncRepairedWings$surface$1 = 0;
                                 if (!Intrinsics.areEqual(it.getId(), name)) {
                                    continue;
                                 }

                                 var23 = (AircraftDamageSurface)element$iv;
                                 break;
                              }

                              var23 = null;
                              break;
                           }

                           var23 = var23;
                           break label65;
                        }
                     }

                     var23 = null;
                  }

                  AircraftDamageSurface surface = var23;
                  boolean var25;
                  if (surface != null) {
                     int rootEnd = Math.min(1, CollectionsKt.getLastIndex(surface.getSections()));
                     Iterable $this$none$iv = (Iterable)(new IntRange(0, rootEnd));
                     int $i$f$none = 0;
                     if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                        var25 = true;
                     } else {
                        Iterator var21 = $this$none$iv.iterator();

                        while (true) {
                           if (!var21.hasNext()) {
                              var25 = true;
                              break;
                           }

                           int element$iv = ((IntIterator)var21).nextInt();
                           int $i$a$_none_AircraftWreckBreakup$syncRepairedWings$rootIntact$1 = 0;
                           if (AircraftDamageSections.gone(vehicle, AircraftDamageSections.moduleId(name, element$iv))) {
                              var25 = false;
                              break;
                           }
                        }
                     }
                  } else {
                     var25 = !AircraftSurfaceModules.damaged(vehicle, new ResourceLocation("superbwarfare", name));
                  }

                  boolean rootIntact = var25;
                  if (rootIntact) {
                     next &= ~bit;
                  }
               }
            }

            if (next != current) {
               vehicle.setAircraftWreckWings(next);
               if (next == 0) {
                  vehicle.setAircraftWreckStart(-1L);
               }

               vehicle.refreshSectionCollision$superbwarfare();
            }
         }
      }
   }

   public final int outcome$superbwarfare(int percentile) {
      return (0 <= percentile ? percentile < 25 : false)
         ? 1
         : ((25 <= percentile ? percentile < 50 : false) ? 2 : ((50 <= percentile ? percentile < 70 : false) ? 3 : 0));
   }

   private final boolean supported(VehicleEntity vehicle) {
      if (vehicle.getVehicleType() == VehicleType.AIRPLANE) {
         var $this$any$iv = vehicle.computed().getAircraftSurfaceModules();
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            Iterator var4 = $this$any$iv.iterator();

            while (true) {
               if (!var4.hasNext()) {
                  var10000 = false;
                  break;
               }

               Object element$iv = var4.next();
               AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv;
               int $i$a$_any_AircraftWreckBreakup$supported$1 = 0;
               if (Intrinsics.areEqual(it.getId(), "superbwarfare:wing_left")) {
                  var10000 = true;
                  break;
               }
            }
         }

         if (var10000) {
            $this$any$iv = vehicle.computed().getAircraftSurfaceModules();
            $i$f$any = 0;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var10000 = false;
            } else {
               Iterator var10 = $this$any$iv.iterator();

               while (true) {
                  if (!var10.hasNext()) {
                     var10000 = false;
                     break;
                  }

                  Object element$iv = var10.next();
                  AircraftSurfaceModuleInfo it = (AircraftSurfaceModuleInfo)element$iv;
                  int $i$a$_any_AircraftWreckBreakup$supported$2 = 0;
                  if (Intrinsics.areEqual(it.getId(), "superbwarfare:wing_right")) {
                     var10000 = true;
                     break;
                  }
               }
            }

            if (var10000) {
               return true;
            }
         }
      }

      return false;
   }

   @JvmStatic
   public static final int mask(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      int var4;
      if (INSTANCE.supported(vehicle)) {
         Integer var1 = vehicle.getAircraftWreckWings();
         int it = var1.intValue();
         int $i$a$_takeIf_AircraftWreckBreakup$mask$1 = 0;
         Integer var10000 = it >= 0 ? var1 : null;
         if ((it >= 0 ? var1 : null) != null) {
            var4 = var10000;
         } else if (vehicle.isWreck() && !AircraftDamageSections.segmented(vehicle)) {
            UUID var5 = vehicle.getUUID();
            Intrinsics.checkNotNullExpressionValue(var5, "getUUID(...)");
            var4 = mask(var5);
         } else {
            var4 = 0;
         }
      } else {
         var4 = 0;
      }

      return var4;
   }
}
