package com.atsuishio.superbwarfare.client.aircraft;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftLoadoutFraming {
   @NotNull
   public static final AircraftLoadoutFraming INSTANCE = new AircraftLoadoutFraming();
   public static final float PITCH = 12.0F;
   public static final float MIN_PITCH = -35.0F;
   public static final double EYE_CLEARANCE_BLOCKS = 0.5;
   private static final int PITCH_SEARCH_STEPS = 24;
   public static final float ORBIT_MIN_PITCH = -60.0F;
   public static final float ORBIT_MAX_PITCH = 85.0F;
   public static final double WING_CENTERLINE_EPSILON = 0.15;
   public static final float WING_VIEW_YAW_OFFSET = 10.0F;
   public static final double STORE_DROP_CLEARANCE = 0.65;
   public static final double GLIDE_DURATION_SECONDS = 0.25;

   private AircraftLoadoutFraming() {
   }

   public final float viewYawOffset(@NotNull AircraftLoadoutFraming.WingView view) {
      Intrinsics.checkNotNullParameter(view, "view");

      return switch (view) {
         case RIGHT_WING -> -10.0F;
         case LEFT_WING -> 10.0F;
         case FULL_AIRCRAFT -> 0.0F;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @NotNull
   public final List<Vec3> boxCorners(@NotNull AircraftLoadoutFraming.LocalBox box) {
      Intrinsics.checkNotNullParameter(box, "box");
      Iterable $this$map$iv = (Iterable)(new IntRange(0, 7));
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;
      Iterator var7 = $this$map$iv.iterator();

      while (var7.hasNext()) {
         int item$iv$iv = ((IntIterator)var7).nextInt();
         int $i$a$_map_AircraftLoadoutFraming$boxCorners$1 = 0;
         destination$iv$iv.add(
            new Vec3(
               (item$iv$iv & 1) == 0 ? box.getMin().x : box.getMax().x,
               (item$iv$iv & 2) == 0 ? box.getMin().y : box.getMax().y,
               (item$iv$iv & 4) == 0 ? box.getMin().z : box.getMax().z
            )
         );
      }

      return (List<Vec3>)destination$iv$iv;
   }

   @NotNull
   public final AircraftLoadoutFraming.WingTarget wingTarget(
      @NotNull AircraftLoadoutFraming.WingView view,
      @NotNull List<? extends Vec3> mountPoints,
      @NotNull List<AircraftLoadoutFraming.LocalBox> boxes,
      @NotNull Vec3 fuselageCenter
   ) {
      Intrinsics.checkNotNullParameter(view, "view");
      Intrinsics.checkNotNullParameter(mountPoints, "mountPoints");
      Intrinsics.checkNotNullParameter(boxes, "boxes");
      Intrinsics.checkNotNullParameter(fuselageCenter, "fuselageCenter");
      if (view == AircraftLoadoutFraming.WingView.FULL_AIRCRAFT) {
         Collection var99 = mountPoints;
         Iterable $this$flatMap$iv = boxes;
         Collection var30 = var99;
         int $i$f$flatMap = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$iv : $this$flatMap$iv) {
            AircraftLoadoutFraming.LocalBox p0 = (AircraftLoadoutFraming.LocalBox)element$iv$iv;
            int $i$a$_flatMap_AircraftLoadoutFraming$wingTarget$allPoints$1 = 0;
            Iterable list$iv$iv = this.boxCorners(p0);
            CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
         }

         List allPoints = CollectionsKt.plus(var30, (Iterable & List)destination$iv$iv);
         Vec3 var100 = fuselageCenter;
         Collection var35 = allPoints;
         Object var10001;
         if (var35.isEmpty()) {
            $i$f$flatMap = 0;
            var10001 = CollectionsKt.listOf(fuselageCenter);
            var100 = fuselageCenter;
         } else {
            var10001 = var35;
         }

         List var32 = (List)var10001;
         Vec3 var33 = var100;
         return new AircraftLoadoutFraming.WingTarget(var33, var32);
      } else {
         double sideSign = view == AircraftLoadoutFraming.WingView.RIGHT_WING ? -1.0 : 1.0;
         int targetWingSide = view == AircraftLoadoutFraming.WingView.RIGHT_WING ? 2 : 1;
         Iterable $this$filter$iv = mountPoints;
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            Vec3 it = (Vec3)element$iv$iv;
            int $i$a$_filter_AircraftLoadoutFraming$wingTarget$wingMounts$1 = 0;
            if (it.x * sideSign > 0.15) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List wingMounts = (List)destination$iv$iv;
         Iterable $this$filter$ivx = mountPoints;
         int $i$f$filterx = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$filterTox = 0;

         for (Object element$iv$ivx : $this$filter$ivx) {
            Vec3 it = (Vec3)element$iv$ivx;
            int $i$a$_filter_AircraftLoadoutFraming$wingTarget$centerlineMounts$1 = 0;
            if (Math.abs(it.x) <= 0.15) {
               destination$iv$ivx.add(element$iv$ivx);
            }
         }

         List centerlineMounts = (List)destination$iv$ivx;
         Iterable $this$filter$ivxx = boxes;
         int $i$f$filterxx = 0;
         var destination$iv$ivxx = new ArrayList();
         int $i$f$filterToxx = 0;

         for (Object element$iv$ivxx : $this$filter$ivxx) {
            AircraftLoadoutFraming.LocalBox it = (AircraftLoadoutFraming.LocalBox)element$iv$ivxx;
            int $i$a$_filter_AircraftLoadoutFraming$wingTarget$explicitWingBoxes$1 = 0;
            if (it.getWingSide() == targetWingSide) {
               destination$iv$ivxx.add(element$iv$ivxx);
            }
         }

         List explicitWingBoxes = (List)destination$iv$ivxx;
         destination$iv$iv = explicitWingBoxes;
         Object var10000;
         if (destination$iv$iv.isEmpty()) {
            $i$f$filterTo = 0;
            Iterable $this$filter$ivxxx = boxes;
            $i$f$filterToxx = 0;
            var destination$iv$ivxxx = new ArrayList();
            int $i$f$filterToxxx = 0;

            for (Object element$iv$ivxxx : $this$filter$ivxxx) {
               AircraftLoadoutFraming.LocalBox it = (AircraftLoadoutFraming.LocalBox)element$iv$ivxxx;
               int $i$a$_filter_AircraftLoadoutFraming$wingTarget$sideBoxes$1$1 = 0;
               if ((it.getMin().x + it.getMax().x) * 0.5 * sideSign > 0.15) {
                  destination$iv$ivxxx.add(element$iv$ivxxx);
               }
            }

            var10000 = (List)destination$iv$ivxxx;
         } else {
            var10000 = destination$iv$iv;
         }

         List sideBoxes = (List)var10000;
         Collection var52 = sideBoxes;
         if (var52.isEmpty()) {
            $i$f$filterTox = 0;
            Iterable $this$mapNotNull$iv = boxes;
            int $i$f$mapNotNull = 0;
            var destination$iv$ivxxx = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            int $i$f$forEach = 0;

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               AircraftLoadoutFraming.LocalBox box = (AircraftLoadoutFraming.LocalBox)element$iv$iv$iv;
               int $i$a$_mapNotNull_AircraftLoadoutFraming$wingTarget$wingBoxes$1$1 = 0;
               var10000 = INSTANCE.clampBoxToSide(box, sideSign, targetWingSide);
               if (var10000 != null) {
                  Object it$iv$iv = var10000;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$ivxxx.add(it$iv$iv);
               }
            }

            var10000 = (List)destination$iv$ivxxx;
         } else {
            var10000 = var52;
         }

         List wingBoxes = (List)var10000;
         Iterable $this$flatMap$iv = wingBoxes;
         $i$f$filterToxx = 0;
         var destination$iv$ivxxx = new ArrayList();
         int $i$f$flatMapTo = 0;

         for (Object element$iv$ivxxxx : $this$flatMap$iv) {
            AircraftLoadoutFraming.LocalBox p0 = (AircraftLoadoutFraming.LocalBox)element$iv$ivxxxx;
            int $i$a$_flatMap_AircraftLoadoutFraming$wingTarget$wingBoxCorners$1 = 0;
            Iterable list$iv$iv = this.boxCorners(p0);
            CollectionsKt.addAll(destination$iv$ivxxx, list$iv$iv);
         }

         List wingBoxCorners = (List)destination$iv$ivxxx;
         List centerRef = !wingMounts.isEmpty() && !wingBoxCorners.isEmpty()
            ? CollectionsKt.plus(wingMounts, wingBoxCorners)
            : (!wingMounts.isEmpty() ? wingMounts : (!wingBoxCorners.isEmpty() ? wingBoxCorners : CollectionsKt.emptyList()));
         Vec3 localCenter = !centerRef.isEmpty() ? this.boundingMidpoint(centerRef) : fuselageCenter.add(sideSign * 2.5, 0.0, 0.0);
         destination$iv$ivxxx = CollectionsKt.createListBuilder();
         List $this$wingTarget_u24lambda_u2410 = destination$iv$ivxxx;
         int $i$a$_buildList_AircraftLoadoutFraming$wingTarget$framingPoints$1 = 0;
         destination$iv$ivxxx.addAll(wingMounts);

         for (Vec3 m : wingMounts) {
            $this$wingTarget_u24lambda_u2410.add(m.add(0.0, -0.65, 0.0));
         }

         $this$wingTarget_u24lambda_u2410.addAll(wingBoxCorners);
         $this$wingTarget_u24lambda_u2410.addAll(centerlineMounts);

         for (Vec3 m : centerlineMounts) {
            $this$wingTarget_u24lambda_u2410.add(m.add(0.0, -0.65, 0.0));
         }

         if ($this$wingTarget_u24lambda_u2410.isEmpty()) {
            $this$wingTarget_u24lambda_u2410.add(localCenter);
         }

         List framingPoints = CollectionsKt.build(destination$iv$ivxxx);
         Intrinsics.checkNotNull(localCenter);
         return new AircraftLoadoutFraming.WingTarget(localCenter, framingPoints);
      }
   }

   public final double smoothStep(double t) {
      double u = RangesKt.coerceIn(t, 0.0, 1.0);
      return u * u * (3.0 - 2.0 * u);
   }

   @NotNull
   public final AircraftLoadoutFraming.Fit lerpFit(@NotNull AircraftLoadoutFraming.Fit from, @NotNull AircraftLoadoutFraming.Fit to, double progress) {
      Intrinsics.checkNotNullParameter(from, "from");
      Intrinsics.checkNotNullParameter(to, "to");
      double t = this.smoothStep(progress);
      float deltaYaw = this.wrapDegrees(to.getYaw() - from.getYaw());
      return new AircraftLoadoutFraming.Fit(
         new Vec3(
            from.getPosition().x + (to.getPosition().x - from.getPosition().x) * t,
            from.getPosition().y + (to.getPosition().y - from.getPosition().y) * t,
            from.getPosition().z + (to.getPosition().z - from.getPosition().z) * t
         ),
         from.getDistance() + (to.getDistance() - from.getDistance()) * t,
         from.getPitch() + (to.getPitch() - from.getPitch()) * (float)t,
         this.wrapDegrees(from.getYaw() + deltaYaw * (float)t)
      );
   }

   private final AircraftLoadoutFraming.LocalBox clampBoxToSide(AircraftLoadoutFraming.LocalBox box, double sideSign, int wingSide) {
      AircraftLoadoutFraming.LocalBox var10000;
      if (sideSign < 0.0) {
         double maxX = Math.min(box.getMax().x, 0.0);
         var10000 = box.getMin().x < maxX - 1.0E-4
            ? new AircraftLoadoutFraming.LocalBox(box.getMin(), new Vec3(maxX, box.getMax().y, box.getMax().z), wingSide)
            : null;
      } else {
         double minX = Math.max(box.getMin().x, 0.0);
         var10000 = minX < box.getMax().x - 1.0E-4
            ? new AircraftLoadoutFraming.LocalBox(new Vec3(minX, box.getMin().y, box.getMin().z), box.getMax(), wingSide)
            : null;
      }

      return var10000;
   }

   private final Vec3 boundingMidpoint(List<? extends Vec3> points) {
      double minX = Double.POSITIVE_INFINITY;
      double maxX = Double.NEGATIVE_INFINITY;
      double minY = Double.POSITIVE_INFINITY;
      double maxY = Double.NEGATIVE_INFINITY;
      double minZ = Double.POSITIVE_INFINITY;
      double maxZ = Double.NEGATIVE_INFINITY;

      for (Vec3 p : points) {
         if (p.x < minX) {
            minX = p.x;
         }

         if (p.x > maxX) {
            maxX = p.x;
         }

         if (p.y < minY) {
            minY = p.y;
         }

         if (p.y > maxY) {
            maxY = p.y;
         }

         if (p.z < minZ) {
            minZ = p.z;
         }

         if (p.z > maxZ) {
            maxZ = p.z;
         }
      }

      return new Vec3((minX + maxX) * 0.5, (minY + maxY) * 0.5, (minZ + maxZ) * 0.5);
   }

   private final float wrapDegrees(float degrees) {
      float d = degrees % 360.0F;
      if (d >= 180.0F) {
         d -= 360.0F;
      }

      if (d < -180.0F) {
         d += 360.0F;
      }

      return d;
   }

   @NotNull
   public final AircraftLoadoutFraming.Fit fit(
      @NotNull Vec3 center,
      @NotNull List<? extends Vec3> points,
      float yaw,
      int width,
      int height,
      double verticalFov,
      int bayRows,
      float pitch,
      int leftInset,
      double distanceScale
   ) {
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(points, "points");
      double w = RangesKt.coerceAtLeast(width, 1);
      double h = RangesKt.coerceAtLeast(height, 1);
      Vec3 forward = Vec3.directionFromRotation(pitch, yaw).normalize();
      Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      Vec3 up = right.cross(forward).normalize();
      double tangent = Math.tan(Math.toRadians(RangesKt.coerceIn(verticalFov, 30.0, 110.0) * 0.5));
      double aspect = w / h;
      double rightMargin = Math.min(24.0, w * 0.1);
      double leftMargin = leftInset > 0 ? RangesKt.coerceAtMost(Math.max(rightMargin, leftInset + 12.0), w * 0.56) : rightMargin;
      double rightEdge = RangesKt.coerceAtLeast(w - rightMargin, leftMargin + w * 0.25);
      double leftSlope = (1.0 - 2.0 * leftMargin / w) * tangent * aspect;
      double rightSlope = (2.0 * rightEdge / w - 1.0) * tangent * aspect;
      double horizOffsetSlope = ((leftMargin + rightEdge) / w - 1.0) * tangent * aspect;
      double top = Math.min(66.0, h * 0.3);
      double bottom = RangesKt.coerceAtMost(Math.max(top + h * 0.25, h - 46.0 - bayRows * 23.0), h - 16.0);
      double upperSlope = (1.0 - 2.0 * top / h) * tangent;
      double lowerSlope = (2.0 * bottom / h - 1.0) * tangent;
      double offsetSlope = ((top + bottom) / h - 1.0) * tangent;
      double distance = 4.0;

      for (Vec3 world : points) {
         Vec3 p = world.subtract(center);
         double depth = p.dot(forward);
         double horiz = p.dot(right);
         double vertical = p.dot(up);
         double[] var57 = new double[]{
            1.0 - depth,
            (horiz - rightSlope * depth) / (rightSlope - horizOffsetSlope),
            (-horiz - leftSlope * depth) / (leftSlope + horizOffsetSlope),
            (vertical - upperSlope * depth) / (upperSlope + offsetSlope),
            (-vertical - lowerSlope * depth) / (lowerSlope - offsetSlope)
         };
         distance = ComparisonsKt.maxOf(distance, var57);
      }

      distance = RangesKt.coerceAtLeast((distance + 0.35) * RangesKt.coerceIn(distanceScale, 0.45, 1.65), 2.0);
      Vec3 var10002 = center.subtract(forward.scale(distance)).add(up.scale(offsetSlope * distance)).subtract(right.scale(horizOffsetSlope * distance));
      Intrinsics.checkNotNullExpressionValue(var10002, "subtract(...)");
      return new AircraftLoadoutFraming.Fit(var10002, distance, pitch, yaw);
   }

   // $VF: synthetic method
   public static AircraftLoadoutFraming.Fit fit$default(
      AircraftLoadoutFraming var0,
      Vec3 var1,
      List var2,
      float var3,
      int var4,
      int var5,
      double var6,
      int var8,
      float var9,
      int var10,
      double var11,
      int var13,
      Object var14
   ) {
      if ((var13 & 128) != 0) {
         var9 = 12.0F;
      }

      if ((var13 & 256) != 0) {
         var10 = 0;
      }

      if ((var13 & 512) != 0) {
         var11 = 1.0;
      }

      return var0.fit(var1, var2, var3, var4, var5, var6, var8, var9, var10, var11);
   }

   @NotNull
   public final AircraftLoadoutFraming.Fit fitFromGround(
      @NotNull Vec3 center,
      @NotNull List<? extends Vec3> points,
      float yaw,
      int width,
      int height,
      double verticalFov,
      int bayRows,
      double groundY,
      int leftInset,
      double distanceScale
   ) {
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(points, "points");
      double targetY = groundY + 0.5;
      AircraftLoadoutFraming.Fit highest = fitFromGround$at(center, points, yaw, width, height, verticalFov, bayRows, leftInset, distanceScale, 12.0F);
      if (!Double.isInfinite(targetY) && !Double.isNaN(targetY) && !(highest.getPosition().y <= targetY)) {
         Object below = null;
         below = fitFromGround$at(center, points, yaw, width, height, verticalFov, bayRows, leftInset, distanceScale, -35.0F);
         if (((AircraftLoadoutFraming.Fit)below).getPosition().y >= targetY) {
            return (AircraftLoadoutFraming.Fit)below;
         } else {
            Object above = null;
            above = highest;
            byte var19 = 24;

            for (int var20 = 0; var20 < var19; var20++) {
               int $i$a$_repeat_AircraftLoadoutFraming$fitFromGround$1 = 0;
               AircraftLoadoutFraming.Fit middle = fitFromGround$at(
                  center,
                  points,
                  yaw,
                  width,
                  height,
                  verticalFov,
                  bayRows,
                  leftInset,
                  distanceScale,
                  (((AircraftLoadoutFraming.Fit)above).getPitch() + ((AircraftLoadoutFraming.Fit)below).getPitch()) * 0.5F
               );
               if (middle.getPosition().y >= targetY) {
                  above = middle;
               } else {
                  below = middle;
               }
            }

            return (AircraftLoadoutFraming.Fit)above;
         }
      } else {
         return highest;
      }
   }

   // $VF: synthetic method
   public static AircraftLoadoutFraming.Fit fitFromGround$default(
      AircraftLoadoutFraming var0,
      Vec3 var1,
      List var2,
      float var3,
      int var4,
      int var5,
      double var6,
      int var8,
      double var9,
      int var11,
      double var12,
      int var14,
      Object var15
   ) {
      if ((var14 & 256) != 0) {
         var11 = 0;
      }

      if ((var14 & 512) != 0) {
         var12 = 1.0;
      }

      return var0.fitFromGround(var1, var2, var3, var4, var5, var6, var8, var9, var11, var12);
   }

   @NotNull
   public final AircraftLoadoutFraming.Fit unobstructed(
      @NotNull Vec3 center, @NotNull AircraftLoadoutFraming.Fit fit, double clearance, @NotNull Function1<? super Vec3, Double> obstruction
   ) {
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(fit, "fit");
      Intrinsics.checkNotNullParameter(obstruction, "obstruction");
      Vec3 offset = fit.getPosition().subtract(center);
      double length = offset.length();
      if (!(length > 1.0E-6)) {
         return fit;
      } else {
         Double var10000 = (Double)obstruction.invoke(fit.getPosition());
         if (var10000 != null) {
            double blocked = var10000;
            double allowed = RangesKt.coerceIn(blocked - clearance, 0.0, length);
            Vec3 var10001 = center.add(offset.scale(allowed / length));
            Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
            return AircraftLoadoutFraming.Fit.copy$default(fit, var10001, 0.0, 0.0F, 0.0F, 14, null);
         } else {
            return fit;
         }
      }
   }

   private static final AircraftLoadoutFraming.Fit fitFromGround$at(
      Vec3 $center,
      List<? extends Vec3> $points,
      float $yaw,
      int $width,
      int $height,
      double $verticalFov,
      int $bayRows,
      int $leftInset,
      double $distanceScale,
      float pitch
   ) {
      return INSTANCE.fit($center, $points, $yaw, $width, $height, $verticalFov, $bayRows, pitch, $leftInset, $distanceScale);
   }

      public static final class Fit {
      @NotNull
      private final Vec3 position;
      private final double distance;
      private final float pitch;
      private final float yaw;

      public Fit(@NotNull Vec3 position, double distance, float pitch, float yaw) {
         Intrinsics.checkNotNullParameter(position, "position");
         super();
         this.position = position;
         this.distance = distance;
         this.pitch = pitch;
         this.yaw = yaw;
      }

      // $VF: synthetic method
      public Fit(Vec3 var1, double var2, float var4, float var5, int var6, DefaultConstructorMarker var7) {
         if ((var6 & 4) != 0) {
            var4 = 12.0F;
         }

         if ((var6 & 8) != 0) {
            var5 = 0.0F;
         }

         this(var1, var2, var4, var5);
      }

      @NotNull
      public final Vec3 getPosition() {
         return this.position;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final float getPitch() {
         return this.pitch;
      }

      public final float getYaw() {
         return this.yaw;
      }

      @NotNull
      public final Vec3 component1() {
         return this.position;
      }

      public final double component2() {
         return this.distance;
      }

      public final float component3() {
         return this.pitch;
      }

      public final float component4() {
         return this.yaw;
      }

      @NotNull
      public final AircraftLoadoutFraming.Fit copy(@NotNull Vec3 position, double distance, float pitch, float yaw) {
         Intrinsics.checkNotNullParameter(position, "position");
         return new AircraftLoadoutFraming.Fit(position, distance, pitch, yaw);
      }

      // $VF: synthetic method
      public static AircraftLoadoutFraming.Fit copy$default(
         AircraftLoadoutFraming.Fit var0, Vec3 var1, double var2, float var4, float var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.position;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.distance;
         }

         if ((var6 & 4) != 0) {
            var4 = var0.pitch;
         }

         if ((var6 & 8) != 0) {
            var5 = var0.yaw;
         }

         return var0.copy(var1, var2, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Fit(position=" + this.position + ", distance=" + this.distance + ", pitch=" + this.pitch + ", yaw=" + this.yaw + ")";
      }

      @Override
      public int hashCode() {
         int result = this.position.hashCode();
         result = result * 31 + Double.hashCode(this.distance);
         result = result * 31 + Float.hashCode(this.pitch);
         return result * 31 + Float.hashCode(this.yaw);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutFraming.Fit var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.position, var2.position)) {
            return false;
         } else if (Double.compare(this.distance, var2.distance) != 0) {
            return false;
         } else {
            return Float.compare(this.pitch, var2.pitch) != 0 ? false : Float.compare(this.yaw, var2.yaw) == 0;
         }
      }
   }

      public static final class LocalBox {
      @NotNull
      private final Vec3 min;
      @NotNull
      private final Vec3 max;
      private final int wingSide;

      public LocalBox(@NotNull Vec3 min, @NotNull Vec3 max, int wingSide) {
         Intrinsics.checkNotNullParameter(min, "min");
         Intrinsics.checkNotNullParameter(max, "max");
         super();
         this.min = min;
         this.max = max;
         this.wingSide = wingSide;
      }

      // $VF: synthetic method
      public LocalBox(Vec3 var1, Vec3 var2, int var3, int var4, DefaultConstructorMarker var5) {
         if ((var4 & 4) != 0) {
            var3 = -1;
         }

         this(var1, var2, var3);
      }

      @NotNull
      public final Vec3 getMin() {
         return this.min;
      }

      @NotNull
      public final Vec3 getMax() {
         return this.max;
      }

      public final int getWingSide() {
         return this.wingSide;
      }

      @NotNull
      public final Vec3 component1() {
         return this.min;
      }

      @NotNull
      public final Vec3 component2() {
         return this.max;
      }

      public final int component3() {
         return this.wingSide;
      }

      @NotNull
      public final AircraftLoadoutFraming.LocalBox copy(@NotNull Vec3 min, @NotNull Vec3 max, int wingSide) {
         Intrinsics.checkNotNullParameter(min, "min");
         Intrinsics.checkNotNullParameter(max, "max");
         return new AircraftLoadoutFraming.LocalBox(min, max, wingSide);
      }

      // $VF: synthetic method
      public static AircraftLoadoutFraming.LocalBox copy$default(AircraftLoadoutFraming.LocalBox var0, Vec3 var1, Vec3 var2, int var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.min;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.max;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.wingSide;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "LocalBox(min=" + this.min + ", max=" + this.max + ", wingSide=" + this.wingSide + ")";
      }

      @Override
      public int hashCode() {
         int result = this.min.hashCode();
         result = result * 31 + this.max.hashCode();
         return result * 31 + Integer.hashCode(this.wingSide);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutFraming.LocalBox var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.min, var2.min)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.max, var2.max) ? false : this.wingSide == var2.wingSide;
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[AircraftLoadoutFraming.WingView.values().length];

         try {
            var0[AircraftLoadoutFraming.WingView.RIGHT_WING.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[AircraftLoadoutFraming.WingView.LEFT_WING.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[AircraftLoadoutFraming.WingView.FULL_AIRCRAFT.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }

      public static final class WingTarget {
      @NotNull
      private final Vec3 localCenter;
      @NotNull
      private final List<Vec3> localPoints;

      public WingTarget(@NotNull Vec3 localCenter, @NotNull List<? extends Vec3> localPoints) {
         Intrinsics.checkNotNullParameter(localCenter, "localCenter");
         Intrinsics.checkNotNullParameter(localPoints, "localPoints");
         super();
         this.localCenter = localCenter;
         this.localPoints = localPoints;
      }

      @NotNull
      public final Vec3 getLocalCenter() {
         return this.localCenter;
      }

      @NotNull
      public final List<Vec3> getLocalPoints() {
         return this.localPoints;
      }

      @NotNull
      public final Vec3 component1() {
         return this.localCenter;
      }

      @NotNull
      public final List<Vec3> component2() {
         return this.localPoints;
      }

      @NotNull
      public final AircraftLoadoutFraming.WingTarget copy(@NotNull Vec3 localCenter, @NotNull List<? extends Vec3> localPoints) {
         Intrinsics.checkNotNullParameter(localCenter, "localCenter");
         Intrinsics.checkNotNullParameter(localPoints, "localPoints");
         return new AircraftLoadoutFraming.WingTarget(localCenter, localPoints);
      }

      // $VF: synthetic method
      public static AircraftLoadoutFraming.WingTarget copy$default(AircraftLoadoutFraming.WingTarget var0, Vec3 var1, List var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.localCenter;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.localPoints;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "WingTarget(localCenter=" + this.localCenter + ", localPoints=" + this.localPoints + ")";
      }

      @Override
      public int hashCode() {
         int result = this.localCenter.hashCode();
         return result * 31 + this.localPoints.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftLoadoutFraming.WingTarget var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.localCenter, var2.localCenter) ? false : Intrinsics.areEqual(this.localPoints, var2.localPoints);
         }
      }
   }

      public static enum WingView {
      RIGHT_WING("Right Wing"),
      LEFT_WING("Left Wing"),
      FULL_AIRCRAFT("Full View");

      @NotNull
      private final String label;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      private WingView(String label) {
         this.label = label;
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      @NotNull
      public final AircraftLoadoutFraming.WingView oppositeWing() {
         return switch (this) {
            case RIGHT_WING -> LEFT_WING;
            case LEFT_WING -> RIGHT_WING;
            case FULL_AIRCRAFT -> RIGHT_WING;
            default -> throw new NoWhenBranchMatchedException();
         };
      }

      @NotNull
      public static EnumEntries<AircraftLoadoutFraming.WingView> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AircraftLoadoutFraming.WingView[] $values() {
         return new AircraftLoadoutFraming.WingView[]{RIGHT_WING, LEFT_WING, FULL_AIRCRAFT};
      }

      // $VF: synthetic class
            public class WhenMappings {
         // $VF: synthetic field
         public static final int[] $EnumSwitchMapping$0;

         static {
            int[] var0 = new int[AircraftLoadoutFraming.WingView.values().length];

            try {
               var0[AircraftLoadoutFraming.WingView.RIGHT_WING.ordinal()] = 1;
            } catch (NoSuchFieldError var4) {
            }

            try {
               var0[AircraftLoadoutFraming.WingView.LEFT_WING.ordinal()] = 2;
            } catch (NoSuchFieldError var3) {
            }

            try {
               var0[AircraftLoadoutFraming.WingView.FULL_AIRCRAFT.ordinal()] = 3;
            } catch (NoSuchFieldError var2) {
            }

            $EnumSwitchMapping$0 = var0;
         }
      }
   }
}
