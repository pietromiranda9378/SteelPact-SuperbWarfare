package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.level.LevelEvent.Unload;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class AircraftProximityIndex {
   @NotNull
   public static final AircraftProximityIndex INSTANCE = new AircraftProximityIndex();
   @NotNull
   private static final WeakHashMap<ServerLevel, Set<VehicleEntity>> levels = new WeakHashMap<>();

   private AircraftProximityIndex() {
   }

   private final boolean isTrackableAircraft(Entity entity) {
      return entity instanceof VehicleEntity && AircraftCountermeasures.Companion.isAircraft((VehicleEntity)entity);
   }

   @SubscribeEvent
   public static void __sub_onJoin_1(@NotNull EntityJoinLevelEvent event) {
      INSTANCE.onJoin(event);
   }

   public final void onJoin(@NotNull EntityJoinLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (!event.getLevel().isClientSide) {
         Entity var10000 = event.getEntity();
         Intrinsics.checkNotNullExpressionValue(var10000, "getEntity(...)");
         tracked(var10000);
      }
   }

   @JvmStatic
   public static final void tracked(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Level var3 = entity.level();
      ServerLevel var10000 = var3 instanceof ServerLevel ? (ServerLevel)var3 : null;
      if ((var3 instanceof ServerLevel ? (ServerLevel)var3 : null) != null) {
         ServerLevel level = var10000;
         if (INSTANCE.isTrackableAircraft(entity)) {
            VehicleEntity vehicle = (VehicleEntity)entity;
            levels.computeIfAbsent(level, _a0 -> AircraftProximityIndex.tracked$lambda$0((ServerLevel)_a0)).add(vehicle);
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onLeave_2(@NotNull EntityLeaveLevelEvent event) {
      INSTANCE.onLeave(event);
   }

   public final void onLeave(@NotNull EntityLeaveLevelEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Level var4 = event.getLevel();
      ServerLevel var10000 = var4 instanceof ServerLevel ? (ServerLevel)var4 : null;
      if ((var4 instanceof ServerLevel ? (ServerLevel)var4 : null) != null) {
         ServerLevel level = var10000;
         Entity var5 = event.getEntity();
         VehicleEntity var6 = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
         if ((var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null) != null) {
            VehicleEntity vehicle = var6;
            Set var7 = levels.get(level);
            if (var7 != null) {
               var7.remove(vehicle);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onWorldUnload_3(@NotNull Unload event) {
      INSTANCE.onWorldUnload(event);
   }

   public final void onWorldUnload(@NotNull Unload event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LevelAccessor var3 = event.getLevel();
      ServerLevel var10000 = var3 instanceof ServerLevel ? (ServerLevel)var3 : null;
      if ((var3 instanceof ServerLevel ? (ServerLevel)var3 : null) != null) {
         ServerLevel level = var10000;
         levels.remove(level);
      }
   }

   @SubscribeEvent
   public static void __sub_onServerStopped_4(@NotNull ServerStoppedEvent event) {
      INSTANCE.onServerStopped(event);
   }

   public final void onServerStopped(@NotNull ServerStoppedEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      levels.clear();
   }

   @JvmStatic
   public static final void forEachAircraft(@NotNull ServerLevel level, @NotNull Function1<? super VehicleEntity, Unit> action) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(action, "action");
      Set var10000 = levels.get(level);
      if (var10000 != null) {
         Set set = var10000;
         Iterator iterator = set.iterator();

         while (iterator.hasNext()) {
            VehicleEntity vehicle = (VehicleEntity)iterator.next();
            if (vehicle.isRemoved() || !vehicle.isAlive() || vehicle.level() != level) {
               iterator.remove();
            } else if (!vehicle.isWreck()) {
               ((kotlin.jvm.functions.Function1)action).invoke(vehicle);
            }
         }
      }
   }

   @JvmStatic
   public static final void forEachAirborne(@NotNull ServerLevel level, @NotNull Function1<? super VehicleEntity, Unit> action) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(action, "action");
      Set var10000 = levels.get(level);
      if (var10000 != null) {
         Set set = var10000;
         if (!set.isEmpty()) {
            Iterator iterator = set.iterator();

            while (iterator.hasNext()) {
               VehicleEntity aircraft = (VehicleEntity)iterator.next();
               if (aircraft.isRemoved() || !aircraft.isAlive() || aircraft.level() != level) {
                  iterator.remove();
               } else if (!aircraft.isWreck() && !aircraft.onGround()) {
                  ((kotlin.jvm.functions.Function1)action).invoke(aircraft);
               }
            }
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final List<VehicleEntity> airborne(@NotNull ServerLevel level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Set var10000 = levels.get(level);
      if (var10000 == null) {
         return CollectionsKt.emptyList();
      } else {
         Set set = var10000;
         if (set.isEmpty()) {
            return CollectionsKt.emptyList();
         } else {
            ArrayList out = new ArrayList(set.size());
            forEachAirborne(level, _a0 -> AircraftProximityIndex.airborne$lambda$2(out, _a0));
            return out;
         }
      }
   }

   @JvmStatic
   @Nullable
   public static final AircraftProximityIndex.ProximityHit sweptProximityCpa(
      @NotNull Vec3 shellStart, @NotNull Vec3 shellEnd, @NotNull AABB targetEndBox, @NotNull Vec3 targetShift, double fuzeRadius
   ) {
      Intrinsics.checkNotNullParameter(shellStart, "shellStart");
      Intrinsics.checkNotNullParameter(shellEnd, "shellEnd");
      Intrinsics.checkNotNullParameter(targetEndBox, "targetEndBox");
      Intrinsics.checkNotNullParameter(targetShift, "targetShift");
      if (fuzeRadius <= 0.0 || Double.isInfinite(fuzeRadius) || Double.isNaN(fuzeRadius)) {
         return null;
      } else if (INSTANCE.finite(shellStart) && INSTANCE.finite(shellEnd) && INSTANCE.finite(targetShift)) {
         Vec3 relStart = shellStart.add(targetShift);
         Vec3 seg = shellEnd.subtract(relStart);
         double segLenSq = seg.lengthSqr();
         AABB expanded = targetEndBox.inflate(fuzeRadius);
         double minX = Math.min(relStart.x, shellEnd.x);
         double maxX = Math.max(relStart.x, shellEnd.x);
         double minY = Math.min(relStart.y, shellEnd.y);
         double maxY = Math.max(relStart.y, shellEnd.y);
         double minZ = Math.min(relStart.z, shellEnd.z);
         double maxZ = Math.max(relStart.z, shellEnd.z);
         if (!(maxX < expanded.minX)
            && !(minX > expanded.maxX)
            && !(maxY < expanded.minY)
            && !(minY > expanded.maxY)
            && !(maxZ < expanded.minZ)
            && !(minZ > expanded.maxZ)) {
            Vec3 center = targetEndBox.getCenter();
            double tCenter = segLenSq > 1.0E-12 ? RangesKt.coerceIn(center.subtract(relStart).dot(seg) / segLenSq, 0.0, 1.0) : 0.0;
            double bestT = tCenter;
            AircraftProximityIndex var10000 = INSTANCE;
            Vec3 var10001 = relStart.add(seg.scale(tCenter));
            Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
            double bestDistSq = var10000.distanceToBoxSqr(var10001, targetEndBox);
            double[] worldBurst = new double[]{0.0, 1.0, tCenter * 0.5, (tCenter + 1.0) * 0.5};
            double[] candidates = worldBurst;
            int var38 = 0;

            for (int tClip = worldBurst.length; var38 < tClip; var38++) {
               double t = candidates[var38];
               var10000 = INSTANCE;
               var10001 = relStart.add(seg.scale(t));
               Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
               double dSq = var10000.distanceToBoxSqr(var10001, targetEndBox);
               if (dSq < bestDistSq) {
                  bestDistSq = dSq;
                  bestT = t;
               }
            }

            if (bestDistSq > fuzeRadius * fuzeRadius && segLenSq > 1.0E-12) {
               Vec3 clipped = (Vec3)expanded.clip(relStart, shellEnd).orElse(null);
               if (clipped != null) {
                  double tClipx = RangesKt.coerceIn(clipped.subtract(relStart).dot(seg) / segLenSq, 0.0, 1.0);
                  var10000 = INSTANCE;
                  var10001 = relStart.add(seg.scale(tClipx));
                  Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
                  double dSq = var10000.distanceToBoxSqr(var10001, targetEndBox);
                  if (dSq < bestDistSq) {
                     bestDistSq = dSq;
                     bestT = tClipx;
                  }
               }
            }

            if (bestDistSq > fuzeRadius * fuzeRadius) {
               return null;
            } else {
               Vec3 worldBurstx = shellStart.lerp(shellEnd, bestT);
               Intrinsics.checkNotNull(worldBurstx);
               return new AircraftProximityIndex.ProximityHit(bestT, worldBurstx, Math.sqrt(bestDistSq));
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private final double distanceToBoxSqr(Vec3 point, AABB box) {
      double dx = Math.max(box.minX - point.x, Math.max(0.0, point.x - box.maxX));
      double dy = Math.max(box.minY - point.y, Math.max(0.0, point.y - box.maxY));
      double dz = Math.max(box.minZ - point.z, Math.max(0.0, point.z - box.maxZ));
      return dx * dx + dy * dy + dz * dz;
   }

   private final boolean finite(Vec3 v) {
      double var2 = v.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = v.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = v.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private static final Set tracked$lambda$0(ServerLevel it) {
      return Collections.newSetFromMap(new IdentityHashMap());
   }

   private static final Set tracked$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Set<VehicleEntity>)$tmp0.invoke(p0);
   }

   private static final Unit airborne$lambda$2(ArrayList $out, VehicleEntity it) {
      Intrinsics.checkNotNullParameter($out, "$out");
      Intrinsics.checkNotNullParameter(it, "it");
      $out.add(it);
      return Unit.INSTANCE;
   }

      public static final class LevelSet<T> {
      @NotNull
      private final Set<T> entries;

      public LevelSet() {
         Set var10001 = Collections.newSetFromMap(new IdentityHashMap());
         Intrinsics.checkNotNullExpressionValue(var10001, "newSetFromMap(...)");
         this.entries = var10001;
      }

      public final boolean add(@NotNull T entry) {
         Intrinsics.checkNotNullParameter(entry, "entry");
         return this.entries.add((T)entry);
      }

      public final boolean remove(@NotNull T entry) {
         Intrinsics.checkNotNullParameter(entry, "entry");
         return this.entries.remove(entry);
      }

      public final void clear() {
         this.entries.clear();
      }

      public final int getSize() {
         return this.entries.size();
      }

      public final void filterLive(
         @NotNull Function1<? super T, Boolean> stale, @NotNull Function1<? super T, Boolean> airborne, @NotNull Function1<? super T, Unit> action
      ) {
         Intrinsics.checkNotNullParameter(stale, "stale");
         Intrinsics.checkNotNullParameter(airborne, "airborne");
         Intrinsics.checkNotNullParameter(action, "action");
         Iterator iterator = this.entries.iterator();

         while (iterator.hasNext()) {
            Object entry = iterator.next();
            if ((Boolean)((kotlin.jvm.functions.Function1)stale).invoke(entry)) {
               iterator.remove();
            } else if ((Boolean)((kotlin.jvm.functions.Function1)airborne).invoke(entry)) {
               ((kotlin.jvm.functions.Function1)action).invoke(entry);
            }
         }
      }
   }

      public static final class ProximityHit {
      private final double fraction;
      @NotNull
      private final Vec3 burstPoint;
      private final double distance;

      public ProximityHit(double fraction, @NotNull Vec3 burstPoint, double distance) {
         super();
         Intrinsics.checkNotNullParameter(burstPoint, "burstPoint");
         this.fraction = fraction;
         this.burstPoint = burstPoint;
         this.distance = distance;
      }

      public final double getFraction() {
         return this.fraction;
      }

      @NotNull
      public final Vec3 getBurstPoint() {
         return this.burstPoint;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double component1() {
         return this.fraction;
      }

      @NotNull
      public final Vec3 component2() {
         return this.burstPoint;
      }

      public final double component3() {
         return this.distance;
      }

      @NotNull
      public final AircraftProximityIndex.ProximityHit copy(double fraction, @NotNull Vec3 burstPoint, double distance) {
         Intrinsics.checkNotNullParameter(burstPoint, "burstPoint");
         return new AircraftProximityIndex.ProximityHit(fraction, burstPoint, distance);
      }

      // $VF: synthetic method
      public static AircraftProximityIndex.ProximityHit copy$default(
         AircraftProximityIndex.ProximityHit var0, double var1, Vec3 var3, double var4, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.fraction;
         }

         if ((var6 & 2) != 0) {
            var3 = var0.burstPoint;
         }

         if ((var6 & 4) != 0) {
            var4 = var0.distance;
         }

         return var0.copy(var1, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "ProximityHit(fraction=" + this.fraction + ", burstPoint=" + this.burstPoint + ", distance=" + this.distance + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.fraction);
         result = result * 31 + this.burstPoint.hashCode();
         return result * 31 + Double.hashCode(this.distance);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftProximityIndex.ProximityHit var2)) {
            return false;
         } else if (Double.compare(this.fraction, var2.fraction) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.burstPoint, var2.burstPoint) ? false : Double.compare(this.distance, var2.distance) == 0;
         }
      }
   }
}
