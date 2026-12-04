package com.atsuishio.superbwarfare.api.vehicle.weapon.prediction;

import com.atsuishio.superbwarfare.entity.OBBEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public final class VehicleNominalCollision {
   @NotNull
   public static final VehicleNominalCollision INSTANCE = new VehicleNominalCollision();
   private static final int MAX_CANDIDATES = 64;
   private static final double SWEEP_INFLATE = 1.0;

   private VehicleNominalCollision() {
   }

   @NotNull
   public final VehicleNominalCollision.Capture capturePath(
      @NotNull Level level,
      @Nullable VehicleEntity source,
      @NotNull Vec3 origin,
      @NotNull double[] positionX,
      @NotNull double[] positionY,
      @NotNull double[] positionZ,
      @NotNull double[] cumulativeTravel,
      int stepCount,
      double supportedRangeBlocks,
      long deadlineNanos
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(positionX, "positionX");
      Intrinsics.checkNotNullParameter(positionY, "positionY");
      Intrinsics.checkNotNullParameter(positionZ, "positionZ");
      Intrinsics.checkNotNullParameter(cumulativeTravel, "cumulativeTravel");
      if (source != null && !source.isRemoved() && source.level() == level) {
         Vec3 var10001 = source.position();
         Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
         if (this.finite(var10001)
            && this.finite(origin)
            && stepCount >= 0
            && stepCount < positionX.length
            && stepCount < positionY.length
            && stepCount < positionZ.length
            && stepCount <= cumulativeTravel.length
            && !Double.isInfinite(supportedRangeBlocks)
            && !Double.isNaN(supportedRangeBlocks)
            && !(supportedRangeBlocks <= 0.0)) {
            if (this.deadlineReached(deadlineNanos)) {
               return new VehicleNominalCollision.Capture(null, false, true, 2, null);
            }

            int limit = Math.min(stepCount, cumulativeTravel.length);
            double minX = origin.x;
            double minY = origin.y;
            double minZ = origin.z;
            double maxX = origin.x;
            double maxY = origin.y;
            double maxZ = origin.z;

            for (int pointIndex = 0; pointIndex <= limit && (pointIndex <= 0 || !(cumulativeTravel[pointIndex - 1] > supportedRangeBlocks)); pointIndex++) {
               double x = origin.x + positionX[pointIndex];
               double y = origin.y + positionY[pointIndex];
               double z = origin.z + positionZ[pointIndex];
               if (Double.isInfinite(x) || Double.isNaN(x) || Double.isInfinite(y) || Double.isNaN(y) || Double.isInfinite(z) || Double.isNaN(z)) {
                  return new VehicleNominalCollision.Capture(null, true, false, 4, null);
               }

               minX = Math.min(minX, x);
               minY = Math.min(minY, y);
               minZ = Math.min(minZ, z);
               maxX = Math.max(maxX, x);
               maxY = Math.max(maxY, y);
               maxZ = Math.max(maxZ, z);
            }

            AABB sweep = new AABB(minX, minY, minZ, maxX, maxY, maxZ).inflate(1.0);
            Intrinsics.checkNotNull(sweep);
            return this.captureCandidates(level, source, sweep, deadlineNanos);
         }
      }

      return new VehicleNominalCollision.Capture(null, true, false, 4, null);
   }

   // $VF: synthetic method
   public static VehicleNominalCollision.Capture capturePath$default(
      VehicleNominalCollision var0,
      Level var1,
      VehicleEntity var2,
      Vec3 var3,
      double[] var4,
      double[] var5,
      double[] var6,
      double[] var7,
      int var8,
      double var9,
      long var11,
      int var13,
      Object var14
   ) {
      if ((var13 & 512) != 0) {
         var11 = 0L;
      }

      return var0.capturePath(var1, var2, var3, var4, var5, var6, var7, var8, var9, var11);
   }

   @NotNull
   public final VehicleNominalCollision.Begin beginSegment(
      @NotNull Level level, @Nullable VehicleNominalCollision.Candidates candidates, @NotNull Vec3 start, @NotNull Vec3 end, long deadlineNanos
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      if (candidates == null || candidates.getSource().isRemoved() || candidates.getSource().level() != level || !this.finite(start) || !this.finite(end)) {
         return new VehicleNominalCollision.Begin(null, true, false, 4, null);
      } else {
         return this.deadlineReached(deadlineNanos)
            ? new VehicleNominalCollision.Begin(null, false, true, 2, null)
            : new VehicleNominalCollision.Begin(
               new VehicleNominalCollision.Cursor(start, end, candidates.getSource(), candidates.getVehicles(), 0, null, 48, null),
               false,
               this.deadlineReached(deadlineNanos),
               2,
               null
            );
      }
   }

   // $VF: synthetic method
   public static VehicleNominalCollision.Begin beginSegment$default(
      VehicleNominalCollision var0, Level var1, VehicleNominalCollision.Candidates var2, Vec3 var3, Vec3 var4, long var5, int var7, Object var8
   ) {
      if ((var7 & 16) != 0) {
         var5 = 0L;
      }

      return var0.beginSegment(var1, var2, var3, var4, var5);
   }

   @NotNull
   public final VehicleNominalCollision.Begin begin(
      @NotNull Level level, @Nullable VehicleEntity source, @NotNull Vec3 start, @NotNull Vec3 end, long deadlineNanos
   ) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      AABB var10003 = new AABB(
            Math.min(start.x, end.x),
            Math.min(start.y, end.y),
            Math.min(start.z, end.z),
            Math.max(start.x, end.x),
            Math.max(start.y, end.y),
            Math.max(start.z, end.z)
         )
         .inflate(1.0);
      Intrinsics.checkNotNullExpressionValue(var10003, "inflate(...)");
      VehicleNominalCollision.Capture captured = this.captureCandidates(level, source, var10003, deadlineNanos);
      return captured.getContextUnavailable()
         ? new VehicleNominalCollision.Begin(null, true, false, 4, null)
         : VehicleNominalCollision.Begin.copy$default(
            this.beginSegment(level, captured.getCandidates(), start, end, deadlineNanos),
            null,
            false,
            captured.getDeadlineExceeded() || this.deadlineReached(deadlineNanos),
            3,
            null
         );
   }

   // $VF: synthetic method
   public static VehicleNominalCollision.Begin begin$default(
      VehicleNominalCollision var0, Level var1, VehicleEntity var2, Vec3 var3, Vec3 var4, long var5, int var7, Object var8
   ) {
      if ((var7 & 16) != 0) {
         var5 = 0L;
      }

      return var0.begin(var1, var2, var3, var4, var5);
   }

   @NotNull
   public final VehicleNominalCollision.Advance advance(@NotNull Level level, @NotNull VehicleNominalCollision.Cursor initial, long deadlineNanos) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(initial, "initial");
      VehicleNominalCollision.Cursor cursor = initial;
      int visited = 0;

      while (cursor.getIndex() < cursor.getCandidates().size()) {
         if (this.deadlineReached(deadlineNanos)) {
            return new VehicleNominalCollision.Advance(cursor, null, visited);
         }

         VehicleEntity candidate = cursor.getCandidates().get(cursor.getIndex());
         if (candidate.isRemoved() || candidate.level() != level) {
            cursor = VehicleNominalCollision.Cursor.copy$default(cursor, null, null, null, null, cursor.getIndex() + 1, null, 47, null);
            visited++;
         } else if (candidate.isAlive()
            && candidate.isPickable()
            && candidate != cursor.getSource()
            && candidate.getRootVehicle() != cursor.getSource().getRootVehicle()) {
            VehicleNominalCollision.ClipResult clipped = this.clip(candidate, cursor.getStart(), cursor.getEnd(), deadlineNanos);
            if (clipped.getDeadlineExceeded()) {
               return new VehicleNominalCollision.Advance(cursor, null, visited);
            }

            Vec3 point = clipped.getPoint();
            VehicleNominalCollision.Hit nearest = cursor.getNearest();
            if (point != null) {
               if (!this.finite(point)) {
                  return new VehicleNominalCollision.Advance(null, new VehicleNominalCollision.Query(null, true, 1, null), visited);
               }

               double segmentLength = cursor.getStart().distanceTo(cursor.getEnd());
               double fraction = segmentLength <= 1.0E-9 ? 0.0 : cursor.getStart().distanceTo(point) / segmentLength;
               if (Double.isInfinite(fraction) || Double.isNaN(fraction) || fraction < -1.0E-9 || fraction > 1.000000001) {
                  return new VehicleNominalCollision.Advance(null, new VehicleNominalCollision.Query(null, true, 1, null), visited);
               }

               double boundedFraction = RangesKt.coerceIn(fraction, 0.0, 1.0);
               VehicleNominalCollision.Hit current = new VehicleNominalCollision.Hit(point, boundedFraction, candidate.getId());
               if (nearest == null
                  || boundedFraction < nearest.getFraction() - 1.0E-9
                  || Math.abs(boundedFraction - nearest.getFraction()) <= 1.0E-9 && candidate.getId() < nearest.getEntityId()) {
                  nearest = current;
               }
            }

            cursor = VehicleNominalCollision.Cursor.copy$default(cursor, null, null, null, null, cursor.getIndex() + 1, nearest, 15, null);
            visited++;
            if (this.deadlineReached(deadlineNanos)) {
               return new VehicleNominalCollision.Advance(cursor, null, visited);
            }
         } else {
            cursor = VehicleNominalCollision.Cursor.copy$default(cursor, null, null, null, null, cursor.getIndex() + 1, null, 47, null);
            visited++;
         }
      }

      return new VehicleNominalCollision.Advance(null, new VehicleNominalCollision.Query(cursor.getNearest(), false, 2, null), visited);
   }

   // $VF: synthetic method
   public static VehicleNominalCollision.Advance advance$default(
      VehicleNominalCollision var0, Level var1, VehicleNominalCollision.Cursor var2, long var3, int var5, Object var6
   ) {
      if ((var5 & 4) != 0) {
         var3 = 0L;
      }

      return var0.advance(var1, var2, var3);
   }

   @NotNull
   public final VehicleNominalCollision.Query query(@NotNull Level level, @Nullable VehicleEntity source, @NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      VehicleNominalCollision.Begin started = begin$default(this, level, source, start, end, 0L, 16, null);
      if (!started.getContextUnavailable() && started.getCursor() != null) {
         VehicleNominalCollision.Cursor var10000 = started.getCursor();
         if (var10000 == null) {
            String var12 = "Required value was null.";
            throw new IllegalArgumentException(var12.toString());
         } else {
            VehicleNominalCollision.Cursor cursor = var10000;

            while (true) {
               VehicleNominalCollision.Advance advanced = advance$default(this, level, cursor, 0L, 4, null);
               VehicleNominalCollision.Query var8 = advanced.getResult();
               if (var8 != null) {
                  int $i$a$_let_VehicleNominalCollision$query$1 = 0;
                  return var8;
               }

               var10000 = advanced.getCursor();
               if (var10000 == null) {
                  String var9 = "Required value was null.";
                  throw new IllegalArgumentException(var9.toString());
               }

               cursor = var10000;
            }
         }
      } else {
         return new VehicleNominalCollision.Query(null, true, 1, null);
      }
   }

   private final VehicleNominalCollision.Capture captureCandidates(Level level, VehicleEntity source, AABB sweep, long deadlineNanos) {
      if (source != null && !source.isRemoved() && source.level() == level) {
         Vec3 var10001 = source.position();
         Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
         if (this.finite(var10001)) {
            if (this.deadlineReached(deadlineNanos)) {
               return new VehicleNominalCollision.Capture(null, false, true, 2, null);
            }

            Entity sourceRoot = source.getRootVehicle();
            IntRef eligibleCount = new IntRef();
            BooleanRef overCandidateCap = new BooleanRef();
            List candidates = level.getEntitiesOfClass(VehicleEntity.class, sweep, VehicleNominalCollision::captureCandidates$lambda$2);
            if (!overCandidateCap.element && candidates.size() <= 64) {
               Intrinsics.checkNotNull(candidates);
               return new VehicleNominalCollision.Capture(
                  new VehicleNominalCollision.Candidates(source, CollectionsKt.toList(candidates)), false, this.deadlineReached(deadlineNanos), 2, null
               );
            }

            return new VehicleNominalCollision.Capture(null, true, false, 4, null);
         }
      }

      return new VehicleNominalCollision.Capture(null, true, false, 4, null);
   }

   private final VehicleNominalCollision.ClipResult clip(VehicleEntity vehicle, Vec3 start, Vec3 end, long deadlineNanos) {
      if (vehicle instanceof OBBEntity && !vehicle.enableAABB()) {
         Vec3 nearest = null;
         double nearestDistance = Double.POSITIVE_INFINITY;

         for (OBB obb : vehicle.getOBBs()) {
            if (this.deadlineReached(deadlineNanos)) {
               return new VehicleNominalCollision.ClipResult(null, true);
            }

            Vector3d distance = obb.clip(OBB.Companion.vec3ToVector3d(start), OBB.Companion.vec3ToVector3d(end)).orElse(null);
            if (distance != null) {
               int $i$a$_let_VehicleNominalCollision$clip$hit$1 = 0;
               Vec3 var13 = OBB.Companion.vector3dToVec3(distance);
               if (var13 != null) {
                  double distancex = start.distanceToSqr(var13);
                  if (distancex < nearestDistance) {
                     nearest = var13;
                     nearestDistance = distancex;
                  }
               }
            }
         }

         return new VehicleNominalCollision.ClipResult(nearest, false, 2, null);
      } else {
         return new VehicleNominalCollision.ClipResult((Vec3)vehicle.getBoundingBox().clip(start, end).orElse(null), false, 2, null);
      }
   }

   private final boolean deadlineReached(long deadlineNanos) {
      return deadlineNanos != 0L && System.nanoTime() >= deadlineNanos;
   }

   private final boolean finite(Vec3 vector) {
      double var2 = vector.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = vector.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = vector.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   private static final boolean captureCandidates$lambda$1(
      VehicleEntity $source, Entity $sourceRoot, IntRef $eligibleCount, BooleanRef $overCandidateCap, VehicleEntity candidate
   ) {
      Intrinsics.checkNotNullParameter($eligibleCount, "$eligibleCount");
      Intrinsics.checkNotNullParameter($overCandidateCap, "$overCandidateCap");
      boolean eligible = candidate != $source
         && !candidate.isRemoved()
         && candidate.isAlive()
         && candidate.isPickable()
         && candidate.getRootVehicle() != $sourceRoot;
      if (!eligible) {
         return false;
      } else {
         int var6 = $eligibleCount.element++;
         boolean var10000;
         if ($eligibleCount.element > 64) {
            $overCandidateCap.element = true;
            var10000 = false;
         } else {
            var10000 = true;
         }

         return var10000;
      }
   }

   private static final boolean captureCandidates$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      public static final class Advance {
      @Nullable
      private final VehicleNominalCollision.Cursor cursor;
      @Nullable
      private final VehicleNominalCollision.Query result;
      private final int visited;

      public Advance(@Nullable VehicleNominalCollision.Cursor cursor, @Nullable VehicleNominalCollision.Query result, int visited) {
         this.cursor = cursor;
         this.result = result;
         this.visited = visited;
      }

      @Nullable
      public final VehicleNominalCollision.Cursor getCursor() {
         return this.cursor;
      }

      @Nullable
      public final VehicleNominalCollision.Query getResult() {
         return this.result;
      }

      public final int getVisited() {
         return this.visited;
      }

      @Nullable
      public final VehicleNominalCollision.Cursor component1() {
         return this.cursor;
      }

      @Nullable
      public final VehicleNominalCollision.Query component2() {
         return this.result;
      }

      public final int component3() {
         return this.visited;
      }

      @NotNull
      public final VehicleNominalCollision.Advance copy(
         @Nullable VehicleNominalCollision.Cursor cursor, @Nullable VehicleNominalCollision.Query result, int visited
      ) {
         return new VehicleNominalCollision.Advance(cursor, result, visited);
      }

      // $VF: synthetic method
      public static VehicleNominalCollision.Advance copy$default(
         VehicleNominalCollision.Advance var0, VehicleNominalCollision.Cursor var1, VehicleNominalCollision.Query var2, int var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.cursor;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.result;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.visited;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Advance(cursor=" + this.cursor + ", result=" + this.result + ", visited=" + this.visited + ")";
      }

      @Override
      public int hashCode() {
         int result = this.cursor == null ? 0 : this.cursor.hashCode();
         result = result * 31 + (this.result == null ? 0 : this.result.hashCode());
         return result * 31 + Integer.hashCode(this.visited);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNominalCollision.Advance var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.cursor, var2.cursor)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.result, var2.result) ? false : this.visited == var2.visited;
         }
      }
   }

      public static final class Begin {
      @Nullable
      private final VehicleNominalCollision.Cursor cursor;
      private final boolean contextUnavailable;
      private final boolean deadlineExceeded;

      public Begin(@Nullable VehicleNominalCollision.Cursor cursor, boolean contextUnavailable, boolean deadlineExceeded) {
         this.cursor = cursor;
         this.contextUnavailable = contextUnavailable;
         this.deadlineExceeded = deadlineExceeded;
      }

      // $VF: synthetic method
      public Begin(VehicleNominalCollision.Cursor var1, boolean var2, boolean var3, int var4, DefaultConstructorMarker var5) {
         if ((var4 & 2) != 0) {
            var2 = false;
         }

         if ((var4 & 4) != 0) {
            var3 = false;
         }

         this(var1, var2, var3);
      }

      @Nullable
      public final VehicleNominalCollision.Cursor getCursor() {
         return this.cursor;
      }

      public final boolean getContextUnavailable() {
         return this.contextUnavailable;
      }

      public final boolean getDeadlineExceeded() {
         return this.deadlineExceeded;
      }

      @Nullable
      public final VehicleNominalCollision.Cursor component1() {
         return this.cursor;
      }

      public final boolean component2() {
         return this.contextUnavailable;
      }

      public final boolean component3() {
         return this.deadlineExceeded;
      }

      @NotNull
      public final VehicleNominalCollision.Begin copy(@Nullable VehicleNominalCollision.Cursor cursor, boolean contextUnavailable, boolean deadlineExceeded) {
         return new VehicleNominalCollision.Begin(cursor, contextUnavailable, deadlineExceeded);
      }

      // $VF: synthetic method
      public static VehicleNominalCollision.Begin copy$default(
         VehicleNominalCollision.Begin var0, VehicleNominalCollision.Cursor var1, boolean var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.cursor;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.contextUnavailable;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.deadlineExceeded;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Begin(cursor=" + this.cursor + ", contextUnavailable=" + this.contextUnavailable + ", deadlineExceeded=" + this.deadlineExceeded + ")";
      }

      @Override
      public int hashCode() {
         int result = this.cursor == null ? 0 : this.cursor.hashCode();
         result = result * 31 + Boolean.hashCode(this.contextUnavailable);
         return result * 31 + Boolean.hashCode(this.deadlineExceeded);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNominalCollision.Begin var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.cursor, var2.cursor)) {
            return false;
         } else {
            return this.contextUnavailable != var2.contextUnavailable ? false : this.deadlineExceeded == var2.deadlineExceeded;
         }
      }
   }

      public static final class Candidates {
      @NotNull
      private final VehicleEntity source;
      @NotNull
      private final List<VehicleEntity> vehicles;

      public Candidates(@NotNull VehicleEntity source, @NotNull List<? extends VehicleEntity> vehicles) {
         super();
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(vehicles, "vehicles");
         this.source = source;
         this.vehicles = vehicles;
      }

      @NotNull
      public final VehicleEntity getSource() {
         return this.source;
      }

      @NotNull
      public final List<VehicleEntity> getVehicles() {
         return this.vehicles;
      }

      @NotNull
      public final VehicleEntity component1() {
         return this.source;
      }

      @NotNull
      public final List<VehicleEntity> component2() {
         return this.vehicles;
      }

      @NotNull
      public final VehicleNominalCollision.Candidates copy(@NotNull VehicleEntity source, @NotNull List<? extends VehicleEntity> vehicles) {
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(vehicles, "vehicles");
         return new VehicleNominalCollision.Candidates(source, vehicles);
      }

      // $VF: synthetic method
      public static VehicleNominalCollision.Candidates copy$default(
         VehicleNominalCollision.Candidates var0, VehicleEntity var1, List var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.source;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.vehicles;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Candidates(source=" + this.source + ", vehicles=" + this.vehicles + ")";
      }

      @Override
      public int hashCode() {
         int result = this.source.hashCode();
         return result * 31 + this.vehicles.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNominalCollision.Candidates var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.source, var2.source) ? false : Intrinsics.areEqual(this.vehicles, var2.vehicles);
         }
      }
   }

      public static final class Capture {
      @Nullable
      private final VehicleNominalCollision.Candidates candidates;
      private final boolean contextUnavailable;
      private final boolean deadlineExceeded;

      public Capture(@Nullable VehicleNominalCollision.Candidates candidates, boolean contextUnavailable, boolean deadlineExceeded) {
         this.candidates = candidates;
         this.contextUnavailable = contextUnavailable;
         this.deadlineExceeded = deadlineExceeded;
      }

      // $VF: synthetic method
      public Capture(VehicleNominalCollision.Candidates var1, boolean var2, boolean var3, int var4, DefaultConstructorMarker var5) {
         if ((var4 & 2) != 0) {
            var2 = false;
         }

         if ((var4 & 4) != 0) {
            var3 = false;
         }

         this(var1, var2, var3);
      }

      @Nullable
      public final VehicleNominalCollision.Candidates getCandidates() {
         return this.candidates;
      }

      public final boolean getContextUnavailable() {
         return this.contextUnavailable;
      }

      public final boolean getDeadlineExceeded() {
         return this.deadlineExceeded;
      }

      @Nullable
      public final VehicleNominalCollision.Candidates component1() {
         return this.candidates;
      }

      public final boolean component2() {
         return this.contextUnavailable;
      }

      public final boolean component3() {
         return this.deadlineExceeded;
      }

      @NotNull
      public final VehicleNominalCollision.Capture copy(
         @Nullable VehicleNominalCollision.Candidates candidates, boolean contextUnavailable, boolean deadlineExceeded
      ) {
         return new VehicleNominalCollision.Capture(candidates, contextUnavailable, deadlineExceeded);
      }

      // $VF: synthetic method
      public static VehicleNominalCollision.Capture copy$default(
         VehicleNominalCollision.Capture var0, VehicleNominalCollision.Candidates var1, boolean var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.candidates;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.contextUnavailable;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.deadlineExceeded;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Capture(candidates="
            + this.candidates
            + ", contextUnavailable="
            + this.contextUnavailable
            + ", deadlineExceeded="
            + this.deadlineExceeded
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.candidates == null ? 0 : this.candidates.hashCode();
         result = result * 31 + Boolean.hashCode(this.contextUnavailable);
         return result * 31 + Boolean.hashCode(this.deadlineExceeded);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNominalCollision.Capture var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.candidates, var2.candidates)) {
            return false;
         } else {
            return this.contextUnavailable != var2.contextUnavailable ? false : this.deadlineExceeded == var2.deadlineExceeded;
         }
      }
   }

      private static final class ClipResult {
      @Nullable
      private final Vec3 point;
      private final boolean deadlineExceeded;

      public ClipResult(@Nullable Vec3 point, boolean deadlineExceeded) {
         this.point = point;
         this.deadlineExceeded = deadlineExceeded;
      }

      // $VF: synthetic method
      public ClipResult(Vec3 var1, boolean var2, int var3, DefaultConstructorMarker var4) {
         if ((var3 & 2) != 0) {
            var2 = false;
         }

         this(var1, var2);
      }

      @Nullable
      public final Vec3 getPoint() {
         return this.point;
      }

      public final boolean getDeadlineExceeded() {
         return this.deadlineExceeded;
      }

      @Nullable
      public final Vec3 component1() {
         return this.point;
      }

      public final boolean component2() {
         return this.deadlineExceeded;
      }

      @NotNull
      public final VehicleNominalCollision.ClipResult copy(@Nullable Vec3 point, boolean deadlineExceeded) {
         return new VehicleNominalCollision.ClipResult(point, deadlineExceeded);
      }

      // $VF: synthetic method
      public static VehicleNominalCollision.ClipResult copy$default(VehicleNominalCollision.ClipResult var0, Vec3 var1, boolean var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.point;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.deadlineExceeded;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "ClipResult(point=" + this.point + ", deadlineExceeded=" + this.deadlineExceeded + ")";
      }

      @Override
      public int hashCode() {
         int result = this.point == null ? 0 : this.point.hashCode();
         return result * 31 + Boolean.hashCode(this.deadlineExceeded);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNominalCollision.ClipResult var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.point, var2.point) ? false : this.deadlineExceeded == var2.deadlineExceeded;
         }
      }
   }

      public static final class Cursor {
      @NotNull
      private final Vec3 start;
      @NotNull
      private final Vec3 end;
      @NotNull
      private final VehicleEntity source;
      @NotNull
      private final List<VehicleEntity> candidates;
      private final int index;
      @Nullable
      private final VehicleNominalCollision.Hit nearest;

      public Cursor(
         @NotNull Vec3 start,
         @NotNull Vec3 end,
         @NotNull VehicleEntity source,
         @NotNull List<? extends VehicleEntity> candidates,
         int index,
         @Nullable VehicleNominalCollision.Hit nearest
      ) {
         super();
         Intrinsics.checkNotNullParameter(start, "start");
         Intrinsics.checkNotNullParameter(end, "end");
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(candidates, "candidates");
         this.start = start;
         this.end = end;
         this.source = source;
         this.candidates = candidates;
         this.index = index;
         this.nearest = nearest;
      }

      // $VF: synthetic method
      public Cursor(Vec3 var1, Vec3 var2, VehicleEntity var3, List var4, int var5, VehicleNominalCollision.Hit var6, int var7, DefaultConstructorMarker var8) {
         if ((var7 & 16) != 0) {
            var5 = 0;
         }

         if ((var7 & 32) != 0) {
            var6 = null;
         }

         this(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      public final Vec3 getStart() {
         return this.start;
      }

      @NotNull
      public final Vec3 getEnd() {
         return this.end;
      }

      @NotNull
      public final VehicleEntity getSource() {
         return this.source;
      }

      @NotNull
      public final List<VehicleEntity> getCandidates() {
         return this.candidates;
      }

      public final int getIndex() {
         return this.index;
      }

      @Nullable
      public final VehicleNominalCollision.Hit getNearest() {
         return this.nearest;
      }

      @NotNull
      public final Vec3 component1() {
         return this.start;
      }

      @NotNull
      public final Vec3 component2() {
         return this.end;
      }

      @NotNull
      public final VehicleEntity component3() {
         return this.source;
      }

      @NotNull
      public final List<VehicleEntity> component4() {
         return this.candidates;
      }

      public final int component5() {
         return this.index;
      }

      @Nullable
      public final VehicleNominalCollision.Hit component6() {
         return this.nearest;
      }

      @NotNull
      public final VehicleNominalCollision.Cursor copy(
         @NotNull Vec3 start,
         @NotNull Vec3 end,
         @NotNull VehicleEntity source,
         @NotNull List<? extends VehicleEntity> candidates,
         int index,
         @Nullable VehicleNominalCollision.Hit nearest
      ) {
         Intrinsics.checkNotNullParameter(start, "start");
         Intrinsics.checkNotNullParameter(end, "end");
         Intrinsics.checkNotNullParameter(source, "source");
         Intrinsics.checkNotNullParameter(candidates, "candidates");
         return new VehicleNominalCollision.Cursor(start, end, source, candidates, index, nearest);
      }

      // $VF: synthetic method
      public static VehicleNominalCollision.Cursor copy$default(
         VehicleNominalCollision.Cursor var0,
         Vec3 var1,
         Vec3 var2,
         VehicleEntity var3,
         List var4,
         int var5,
         VehicleNominalCollision.Hit var6,
         int var7,
         Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.start;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.end;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.source;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.candidates;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.index;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.nearest;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Cursor(start="
            + this.start
            + ", end="
            + this.end
            + ", source="
            + this.source
            + ", candidates="
            + this.candidates
            + ", index="
            + this.index
            + ", nearest="
            + this.nearest
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.start.hashCode();
         result = result * 31 + this.end.hashCode();
         result = result * 31 + this.source.hashCode();
         result = result * 31 + this.candidates.hashCode();
         result = result * 31 + Integer.hashCode(this.index);
         return result * 31 + (this.nearest == null ? 0 : this.nearest.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNominalCollision.Cursor var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.start, var2.start)) {
            return false;
         } else if (!Intrinsics.areEqual(this.end, var2.end)) {
            return false;
         } else if (!Intrinsics.areEqual(this.source, var2.source)) {
            return false;
         } else if (!Intrinsics.areEqual(this.candidates, var2.candidates)) {
            return false;
         } else {
            return this.index != var2.index ? false : Intrinsics.areEqual(this.nearest, var2.nearest);
         }
      }
   }

      public static final class Hit {
      @NotNull
      private final Vec3 point;
      private final double fraction;
      private final int entityId;

      public Hit(@NotNull Vec3 point, double fraction, int entityId) {
         super();
         Intrinsics.checkNotNullParameter(point, "point");
         this.point = point;
         this.fraction = fraction;
         this.entityId = entityId;
      }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      public final double getFraction() {
         return this.fraction;
      }

      public final int getEntityId() {
         return this.entityId;
      }

      @NotNull
      public final Vec3 component1() {
         return this.point;
      }

      public final double component2() {
         return this.fraction;
      }

      public final int component3() {
         return this.entityId;
      }

      @NotNull
      public final VehicleNominalCollision.Hit copy(@NotNull Vec3 point, double fraction, int entityId) {
         Intrinsics.checkNotNullParameter(point, "point");
         return new VehicleNominalCollision.Hit(point, fraction, entityId);
      }

      // $VF: synthetic method
      public static VehicleNominalCollision.Hit copy$default(VehicleNominalCollision.Hit var0, Vec3 var1, double var2, int var4, int var5, Object var6) {
         if ((var5 & 1) != 0) {
            var1 = var0.point;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.fraction;
         }

         if ((var5 & 4) != 0) {
            var4 = var0.entityId;
         }

         return var0.copy(var1, var2, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Hit(point=" + this.point + ", fraction=" + this.fraction + ", entityId=" + this.entityId + ")";
      }

      @Override
      public int hashCode() {
         int result = this.point.hashCode();
         result = result * 31 + Double.hashCode(this.fraction);
         return result * 31 + Integer.hashCode(this.entityId);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNominalCollision.Hit var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.point, var2.point)) {
            return false;
         } else {
            return Double.compare(this.fraction, var2.fraction) != 0 ? false : this.entityId == var2.entityId;
         }
      }
   }

      public static final class Query {
      @Nullable
      private final VehicleNominalCollision.Hit hit;
      private final boolean contextUnavailable;

      public Query(@Nullable VehicleNominalCollision.Hit hit, boolean contextUnavailable) {
         this.hit = hit;
         this.contextUnavailable = contextUnavailable;
      }

      // $VF: synthetic method
      public Query(VehicleNominalCollision.Hit var1, boolean var2, int var3, DefaultConstructorMarker var4) {
         if ((var3 & 1) != 0) {
            var1 = null;
         }

         if ((var3 & 2) != 0) {
            var2 = false;
         }

         this(var1, var2);
      }

      @Nullable
      public final VehicleNominalCollision.Hit getHit() {
         return this.hit;
      }

      public final boolean getContextUnavailable() {
         return this.contextUnavailable;
      }

      @Nullable
      public final VehicleNominalCollision.Hit component1() {
         return this.hit;
      }

      public final boolean component2() {
         return this.contextUnavailable;
      }

      @NotNull
      public final VehicleNominalCollision.Query copy(@Nullable VehicleNominalCollision.Hit hit, boolean contextUnavailable) {
         return new VehicleNominalCollision.Query(hit, contextUnavailable);
      }

      // $VF: synthetic method
      public static VehicleNominalCollision.Query copy$default(
         VehicleNominalCollision.Query var0, VehicleNominalCollision.Hit var1, boolean var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.hit;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.contextUnavailable;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Query(hit=" + this.hit + ", contextUnavailable=" + this.contextUnavailable + ")";
      }

      @Override
      public int hashCode() {
         int result = this.hit == null ? 0 : this.hit.hashCode();
         return result * 31 + Boolean.hashCode(this.contextUnavailable);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleNominalCollision.Query var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.hit, var2.hit) ? false : this.contextUnavailable == var2.contextUnavailable;
         }
      }

      public Query() {
         this(null, false, 3, null);
      }
   }
}
