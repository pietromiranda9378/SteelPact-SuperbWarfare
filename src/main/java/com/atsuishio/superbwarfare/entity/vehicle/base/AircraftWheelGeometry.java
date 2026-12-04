package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftWheelContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class AircraftWheelGeometry {
   @NotNull
   public static final AircraftWheelGeometry INSTANCE = new AircraftWheelGeometry();

   private AircraftWheelGeometry() {
   }

   @NotNull
   public final OBBInfo pointInfo(@NotNull Vec3 point, @NotNull Quaterniond orientation) {
      Intrinsics.checkNotNullParameter(point, "point");
      Intrinsics.checkNotNullParameter(orientation, "orientation");
      OBBInfo var3 = new OBBInfo();
      int $i$a$_apply_AircraftWheelGeometry$pointInfo$1 = 0;
      var3.setSize(Vec3.ZERO);
      var3.setLandingGear(true);
      var3.getOBB().center.set(point.x, point.y, point.z);
      var3.getOBB().updateRotation(orientation);
      return var3;
   }

   // $VF: synthetic method
   public static OBBInfo pointInfo$default(AircraftWheelGeometry var0, Vec3 var1, Quaterniond var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = new Quaterniond();
      }

      return var0.pointInfo(var1, var2);
   }

   @NotNull
   public final List<AircraftWheelGeometry.Wheel> sample(@NotNull AircraftTerrainContact definition, @NotNull Matrix4d frame) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(frame, "frame");
      Quaterniond orientation = frame.getNormalizedRotation(new Quaterniond());
      Iterable $this$map$iv = definition.getWheelContacts();
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         AircraftWheelContact wheel = (AircraftWheelContact)item$iv$iv;
         int $i$a$_map_AircraftWheelGeometry$sample$1 = 0;
         AircraftTerrainBox bounds = wheel.getBounds();
         AircraftWheelGeometry.Wheel var10000;
         if (bounds == null) {
            Vec3 var53 = INSTANCE.transform(frame, wheel.getPosition());
            Intrinsics.checkNotNull(orientation);
            var10000 = new AircraftWheelGeometry.Wheel(wheel, var53, orientation, null, null, 24, null);
         } else {
            Iterable $this$map$ivx = (Iterable)(new IntRange(0, 7));
            int $i$f$mapx = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
            int $i$f$mapTox = 0;
            Iterator $i$f$reduce = $this$map$ivx.iterator();

            while ($i$f$reduce.hasNext()) {
               int item$iv$ivx = ((IntIterator)$i$f$reduce).nextInt();
               int $i$a$_map_AircraftWheelGeometry$sample$1$corners$1 = 0;
               destination$iv$ivx.add(
                  new Vec3(
                     (item$iv$ivx & 1) == 0 ? bounds.getMinimum().x : bounds.getMaximum().x,
                     (item$iv$ivx & 2) == 0 ? bounds.getMinimum().y : bounds.getMaximum().y,
                     (item$iv$ivx & 4) == 0 ? bounds.getMinimum().z : bounds.getMaximum().z
                  )
               );
            }

            List corners = (List)destination$iv$ivx;
            Iterator var35 = corners.iterator();
            if (!var35.hasNext()) {
               throw new NoSuchElementException();
            }

            Vec3 it = (Vec3)var35.next();
            int $i$a$_minOf_AircraftWheelGeometry$sample$1$lowest$1 = 0;
            double var25 = INSTANCE.transform(frame, it).y;

            while (var35.hasNext()) {
               Vec3 itx = (Vec3)var35.next();
               int $i$a$_minOf_AircraftWheelGeometry$sample$1$lowest$1x = 0;
               double var28 = INSTANCE.transform(frame, itx).y;
               var25 = Math.min(var25, var28);
            }

            double lowest = var25;
            Iterable $this$filter$iv = corners;
            $i$f$mapTox = 0;
            var destination$iv$ivxx = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               Vec3 itx = (Vec3)element$iv$iv;
               int $i$a$_filter_AircraftWheelGeometry$sample$1$supports$1 = 0;
               if (INSTANCE.transform(frame, itx).y <= lowest + 1.0E-8) {
                  destination$iv$ivxx.add(element$iv$iv);
               }
            }

            List supports = (List)destination$iv$ivxx;
            Iterable $this$reduce$iv = supports;
            int $i$f$reducex = 0;
            Iterator iterator$iv = $this$reduce$iv.iterator();
            if (!iterator$iv.hasNext()) {
               throw new UnsupportedOperationException("Empty collection can't be reduced.");
            }

            Object accumulator$iv = iterator$iv.next();

            while (iterator$iv.hasNext()) {
               Vec3 var48 = (Vec3)iterator$iv.next();
               Vec3 p0 = (Vec3)accumulator$iv;
               int $i$a$_reduce_AircraftWheelGeometry$sample$1$local$1 = 0;
               accumulator$iv = p0.add(var48);
            }

            Vec3 local = ((Vec3)accumulator$iv).scale(1.0 / supports.size());
            AircraftWheelGeometry var10003 = INSTANCE;
            Intrinsics.checkNotNull(local);
            Vec3 var52 = var10003.transform(frame, local);
            Intrinsics.checkNotNull(orientation);
            AircraftWheelGeometry var10006 = INSTANCE;
            Vec3 var10008 = bounds.getMinimum().add(bounds.getMaximum()).scale(0.5);
            Intrinsics.checkNotNullExpressionValue(var10008, "scale(...)");
            var10000 = new AircraftWheelGeometry.Wheel(wheel, var52, orientation, local, var10006.transform(frame, var10008));
         }

         destination$iv$iv.add(var10000);
      }

      return (List<AircraftWheelGeometry.Wheel>)destination$iv$iv;
   }

   @NotNull
   public final OBB envelope(@NotNull List<AircraftWheelGeometry.Wheel> wheels) {
      Intrinsics.checkNotNullParameter(wheels, "wheels");
      Iterable $this$map$iv = wheels;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)item$iv$iv;
         int $i$a$_map_AircraftWheelGeometry$envelope$boxes$1 = 0;
         destination$iv$iv.add(new FixedWingContactSweep.Body(it.terrainInfo().getOBB()).getBounds());
      }

      List boxes = (List)destination$iv$iv;
      Iterator center = boxes.iterator();
      if (!center.hasNext()) {
         throw new NoSuchElementException();
      } else {
         AABB it = (AABB)center.next();
         $i$f$mapTo = 0;
         double var56 = it.minX;

         while (center.hasNext()) {
            AABB itx = (AABB)center.next();
            int $i$a$_minOf_AircraftWheelGeometry$envelope$min$1 = 0;
            double var12 = itx.minX;
            var56 = Math.min(var56, var12);
         }

         Iterable var35 = boxes;
         center = var35.iterator();
         if (!center.hasNext()) {
            throw new NoSuchElementException();
         } else {
            it = (AABB)center.next();
            $i$f$mapTo = 0;
            var56 = it.minY;

            while (center.hasNext()) {
               AABB itx = (AABB)center.next();
               int $i$a$_minOf_AircraftWheelGeometry$envelope$min$2 = 0;
               double var74 = itx.minY;
               var56 = Math.min(var56, var74);
            }

            Iterable var36 = boxes;
            center = var36.iterator();
            if (!center.hasNext()) {
               throw new NoSuchElementException();
            } else {
               it = (AABB)center.next();
               $i$f$mapTo = 0;
               var56 = it.minZ;

               while (center.hasNext()) {
                  AABB itx = (AABB)center.next();
                  int $i$a$_minOf_AircraftWheelGeometry$envelope$min$3 = 0;
                  double var75 = itx.minZ;
                  var56 = Math.min(var56, var75);
               }

               Vec3 min = new Vec3(var56, var56, var56);
               Iterator var46 = boxes.iterator();
               if (!var46.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  AABB itx = (AABB)var46.next();
                  int $i$a$_maxOf_AircraftWheelGeometry$envelope$max$1 = 0;
                  double var62 = itx.maxX;

                  while (var46.hasNext()) {
                     AABB itxx = (AABB)var46.next();
                     int $i$a$_maxOf_AircraftWheelGeometry$envelope$max$1x = 0;
                     double var13 = itxx.maxX;
                     var62 = Math.max(var62, var13);
                  }

                  Iterable var40 = boxes;
                  Iterator var47 = var40.iterator();
                  if (!var47.hasNext()) {
                     throw new NoSuchElementException();
                  } else {
                     AABB itxx = (AABB)var47.next();
                     int $i$a$_maxOf_AircraftWheelGeometry$envelope$max$2 = 0;
                     var62 = itxx.maxY;

                     while (var47.hasNext()) {
                        AABB itxxx = (AABB)var47.next();
                        int $i$a$_maxOf_AircraftWheelGeometry$envelope$max$2x = 0;
                        double var79 = itxxx.maxY;
                        var62 = Math.max(var62, var79);
                     }

                     Iterable var41 = boxes;
                     Iterator var48 = var41.iterator();
                     if (!var48.hasNext()) {
                        throw new NoSuchElementException();
                     } else {
                        AABB itxxx = (AABB)var48.next();
                        int $i$a$_maxOf_AircraftWheelGeometry$envelope$max$3 = 0;
                        var62 = itxxx.maxZ;

                        while (var48.hasNext()) {
                           AABB itxxxx = (AABB)var48.next();
                           int $i$a$_maxOf_AircraftWheelGeometry$envelope$max$3x = 0;
                           double var80 = itxxxx.maxZ;
                           var62 = Math.max(var62, var80);
                        }

                        Vec3 max = new Vec3(var62, var62, var62);
                        Vec3 centerx = min.add(max).scale(0.5);
                        Vec3 half = max.subtract(min).scale(0.5);
                        return new OBB(new Vector3d(centerx.x, centerx.y, centerx.z), new Vector3d(half.x, half.y, half.z), new Quaterniond(), OBB.Part.BODY);
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public final Vec3 transform(@NotNull Matrix4d frame, @NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(frame, "frame");
      Intrinsics.checkNotNullParameter(point, "point");
      Vector3d value = frame.transformPosition(new Vector3d(point.x, point.y, point.z));
      return new Vec3(value.x, value.y, value.z);
   }

   @NotNull
   public final Map<String, Vec3> addRotation(
      @NotNull Map<String, ? extends Vec3> expected, @NotNull List<AircraftWheelGeometry.Wheel> before, @NotNull List<AircraftWheelGeometry.Wheel> after
   ) {
      Intrinsics.checkNotNullParameter(expected, "expected");
      Intrinsics.checkNotNullParameter(before, "before");
      Intrinsics.checkNotNullParameter(after, "after");
      Iterable $this$associateBy$iv = before;
      int $i$f$associateBy = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$associateBy$iv) {
         AircraftWheelGeometry.Wheel element$iv$ivx = (AircraftWheelGeometry.Wheel)element$iv$iv;
         int $i$a$_associateBy_AircraftWheelGeometry$addRotation$old$1 = 0;
         destination$iv$iv.put(element$iv$ivx.getId(), element$iv$iv);
      }

      Map old = destination$iv$iv;
      Iterable $this$associateBy$ivx = after;
      capacity$iv = 0;
      int capacity$ivx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$ivx, 10)), 16);
      Map destination$iv$ivx = new LinkedHashMap(capacity$ivx);
      int $i$f$associateByTox = 0;

      for (Object element$iv$iv : $this$associateBy$ivx) {
         AircraftWheelGeometry.Wheel var38 = (AircraftWheelGeometry.Wheel)element$iv$iv;
         int $i$a$_associateBy_AircraftWheelGeometry$addRotation$next$1 = 0;
         destination$iv$ivx.put(var38.getId(), element$iv$iv);
      }

      Map next = destination$iv$ivx;
      capacity$iv = 0;
      destination$iv$iv = new LinkedHashMap(MapsKt.mapCapacity(expected.size()));
      $i$f$associateByTo = 0;
      Iterable $this$associateByTo$iv$iv$iv = expected.entrySet();
      int $i$f$associateByToxx = 0;

      for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
         Entry var40 = (Entry)element$iv$iv$iv;
         int $i$a$_associateByTo_MapsKt__MapsKt$mapValuesTo$1$iv$iv = 0;
         Object var10001 = var40.getKey();
         Entry var18 = (Entry)element$iv$iv$iv;
         Object var23 = var10001;
         int $i$a$_mapValues_AircraftWheelGeometry$addRotation$1 = 0;
         String id = (String)var18.getKey();
         Vec3 position = (Vec3)var18.getValue();
         Vec3 var24 = position.add(
            ((AircraftWheelGeometry.Wheel)MapsKt.getValue(next, id)).getWorld().subtract(((AircraftWheelGeometry.Wheel)MapsKt.getValue(old, id)).getWorld())
         );
         destination$iv$iv.put(var23, var24);
      }

      return destination$iv$iv;
   }

   @NotNull
   public final Map<AircraftWheelContactGroup, Double> closingSpeeds(
      @NotNull List<AircraftWheelSupportKernel.Contact> contacts,
      @NotNull Map<String, ? extends Vec3> previous,
      @NotNull Map<String, ? extends Vec3> initial,
      @NotNull Map<String, ? extends Vec3> expected
   ) {
      Intrinsics.checkNotNullParameter(contacts, "contacts");
      Intrinsics.checkNotNullParameter(previous, "previous");
      Intrinsics.checkNotNullParameter(initial, "initial");
      Intrinsics.checkNotNullParameter(expected, "expected");
      Iterable $this$groupBy$iv = contacts;
      int $i$f$groupBy = 0;
      Map destination$iv$iv = new LinkedHashMap();
      int $i$f$groupByTo = 0;

      for (Object element$iv$iv : $this$groupBy$iv) {
         AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)element$iv$iv;
         int $i$a$_groupBy_AircraftWheelGeometry$closingSpeeds$1 = 0;
         Object key$iv$iv = it.getWheel().getGroup();
         int $i$f$getOrPut = 0;
         Object value$iv$iv$iv = destination$iv$iv.get(key$iv$iv);
         Object var10000;
         if (value$iv$iv$iv == null) {
            int $i$a$_getOrPut_CollectionsKt___CollectionsKt$groupByTo$list$1$iv$iv = 0;
            Object answer$iv$iv$iv = new ArrayList();
            destination$iv$iv.put(key$iv$iv, answer$iv$iv$iv);
            var10000 = answer$iv$iv$iv;
         } else {
            var10000 = value$iv$iv$iv;
         }

         List list$iv$iv = (List)var10000;
         list$iv$iv.add(element$iv$iv);
      }

      $i$f$groupBy = 0;
      Map destination$iv$ivx = new LinkedHashMap(MapsKt.mapCapacity(destination$iv$iv.size()));
      $i$f$groupByTo = 0;
      Iterable $this$associateByTo$iv$iv$iv = destination$iv$iv.entrySet();
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
         Entry var44 = (Entry)element$iv$iv$iv;
         int $i$a$_associateByTo_MapsKt__MapsKt$mapValuesTo$1$iv$iv = 0;
         Object var10001 = var44.getKey();
         Entry var46 = (Entry)element$iv$iv$iv;
         Object var34 = var10001;
         int $i$a$_mapValues_AircraftWheelGeometry$closingSpeeds$2 = 0;
         List rows = (List)var46.getValue();
         Iterator var20 = rows.iterator();
         if (!var20.hasNext()) {
            throw new NoSuchElementException();
         }

         AircraftWheelSupportKernel.Contact row = (AircraftWheelSupportKernel.Contact)var20.next();
         int $i$a$_maxOf_AircraftWheelGeometry$closingSpeeds$2$1 = 0;
         double var23 = 0.0;
         Vec3 var51 = (Vec3)previous.get(row.getWheel().getId());
         if (var51 == null) {
            var51 = (Vec3)MapsKt.getValue(initial, row.getWheel().getId());
         }

         double var25 = var51.y - ((Vec3)MapsKt.getValue(expected, row.getWheel().getId())).y;
         double var27 = Math.max(var23, var25);

         while (var20.hasNext()) {
            AircraftWheelSupportKernel.Contact rowx = (AircraftWheelSupportKernel.Contact)var20.next();
            int $i$a$_maxOf_AircraftWheelGeometry$closingSpeeds$2$1x = 0;
            var25 = 0.0;
            var51 = (Vec3)previous.get(rowx.getWheel().getId());
            if (var51 == null) {
               var51 = (Vec3)MapsKt.getValue(initial, rowx.getWheel().getId());
            }

            double var31 = var51.y - ((Vec3)MapsKt.getValue(expected, rowx.getWheel().getId())).y;
            var23 = Math.max(var25, var31);
            var27 = Math.max(var27, var23);
         }

         Double var35 = var27;
         destination$iv$ivx.put(var34, var35);
      }

      return destination$iv$ivx;
   }

   @NotNull
   public final Matrix4d pitchAround(@NotNull Matrix4d frame, @NotNull Vec3 localAnchor, double rollDegrees, double deltaDegrees) {
      Intrinsics.checkNotNullParameter(frame, "frame");
      Intrinsics.checkNotNullParameter(localAnchor, "localAnchor");
      Matrix4d var10000 = new Matrix4d((Matrix4dc)frame)
         .translate(localAnchor.x, localAnchor.y, localAnchor.z)
         .rotateZ(Math.toRadians(-rollDegrees))
         .rotateX(Math.toRadians(deltaDegrees))
         .rotateZ(Math.toRadians(rollDegrees))
         .translate(-localAnchor.x, -localAnchor.y, -localAnchor.z);
      Intrinsics.checkNotNullExpressionValue(var10000, "translate(...)");
      return var10000;
   }

   @NotNull
   public final Vec3 originCorrection(@NotNull Matrix4d frame, @NotNull Matrix4d pitchedFrame, double nativePivot, double rollDegrees, double deltaDegrees) {
      Intrinsics.checkNotNullParameter(frame, "frame");
      Intrinsics.checkNotNullParameter(pitchedFrame, "pitchedFrame");
      Matrix4d natural = this.pitchAround(frame, new Vec3(0.0, nativePivot, 0.0), rollDegrees, deltaDegrees);
      Vec3 var10002 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      Vec3 var10000 = this.transform(pitchedFrame, var10002);
      Vec3 var10003 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      var10000 = var10000.subtract(this.transform(natural, var10003));
      Intrinsics.checkNotNullExpressionValue(var10000, "subtract(...)");
      return var10000;
   }

   public final double settleDelta(@NotNull Matrix4d frame, @NotNull Vec3 anchor, @NotNull Vec3 secondary, double floorY, double rollDegrees, double weight) {
      Intrinsics.checkNotNullParameter(frame, "frame");
      Intrinsics.checkNotNullParameter(anchor, "anchor");
      Intrinsics.checkNotNullParameter(secondary, "secondary");
      Vec3 current = this.transform(frame, secondary);
      double gap = current.y - floorY;
      if (!(gap <= 1.0E-5) && !(weight <= 0.0)) {
         Vec3 tilted = this.transform(this.pitchAround(frame, anchor, rollDegrees, 0.01), secondary);
         double derivative = (tilted.y - current.y) / 0.01;
         return Math.abs(derivative) < 1.0E-6 ? 0.0 : RangesKt.coerceIn(-gap / derivative * 0.15, -0.4, 0.4) * RangesKt.coerceIn(weight, 0.0, 1.0);
      } else {
         return 0.0;
      }
   }

      public static final class Wheel {
      @NotNull
      private final AircraftWheelContact definition;
      @NotNull
      private final Vec3 world;
      @NotNull
      private final Quaterniond orientation;
      @NotNull
      private final Vec3 localSupport;
      @NotNull
      private final Vec3 center;

      public Wheel(
         @NotNull AircraftWheelContact definition, @NotNull Vec3 world, @NotNull Quaterniond orientation, @NotNull Vec3 localSupport, @NotNull Vec3 center
      ) {
         super();
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(world, "world");
         Intrinsics.checkNotNullParameter(orientation, "orientation");
         Intrinsics.checkNotNullParameter(localSupport, "localSupport");
         Intrinsics.checkNotNullParameter(center, "center");
         this.definition = definition;
         this.world = world;
         this.orientation = orientation;
         this.localSupport = localSupport;
         this.center = center;
      }

      // $VF: synthetic method
      public Wheel(AircraftWheelContact var1, Vec3 var2, Quaterniond var3, Vec3 var4, Vec3 var5, int var6, DefaultConstructorMarker var7) {
         if ((var6 & 8) != 0) {
            var4 = var1.getPosition();
         }

         if ((var6 & 16) != 0) {
            var5 = var2;
         }

         this(var1, var2, var3, var4, var5);
      }

      @NotNull
      public final AircraftWheelContact getDefinition() {
         return this.definition;
      }

      @NotNull
      public final Vec3 getWorld() {
         return this.world;
      }

      @NotNull
      public final Quaterniond getOrientation() {
         return this.orientation;
      }

      @NotNull
      public final Vec3 getLocalSupport() {
         return this.localSupport;
      }

      @NotNull
      public final Vec3 getCenter() {
         return this.center;
      }

      @NotNull
      public final String getId() {
         return this.definition.getId();
      }

      @NotNull
      public final AircraftWheelContactGroup getGroup() {
         return this.definition.getGroup();
      }

      @NotNull
      public final OBBInfo terrainInfo() {
         OBBInfo var1 = AircraftWheelGeometry.INSTANCE.pointInfo(this.center, this.orientation);
         int $i$a$_apply_AircraftWheelGeometry$Wheel$terrainInfo$1 = 0;
         AircraftTerrainBox var10000 = this.definition.getBounds();
         if (var10000 != null) {
            AircraftTerrainBox it = var10000;
            int $i$a$_let_AircraftWheelGeometry$Wheel$terrainInfo$1$1 = 0;
            var1.setSize(it.getMaximum().subtract(it.getMinimum()).scale(0.5));
            var1.getOBB().extents().set(var1.getSize().x, var1.getSize().y, var1.getSize().z);
         }

         return var1;
      }

      @NotNull
      public final AircraftWheelContact component1() {
         return this.definition;
      }

      @NotNull
      public final Vec3 component2() {
         return this.world;
      }

      @NotNull
      public final Quaterniond component3() {
         return this.orientation;
      }

      @NotNull
      public final Vec3 component4() {
         return this.localSupport;
      }

      @NotNull
      public final Vec3 component5() {
         return this.center;
      }

      @NotNull
      public final AircraftWheelGeometry.Wheel copy(
         @NotNull AircraftWheelContact definition, @NotNull Vec3 world, @NotNull Quaterniond orientation, @NotNull Vec3 localSupport, @NotNull Vec3 center
      ) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(world, "world");
         Intrinsics.checkNotNullParameter(orientation, "orientation");
         Intrinsics.checkNotNullParameter(localSupport, "localSupport");
         Intrinsics.checkNotNullParameter(center, "center");
         return new AircraftWheelGeometry.Wheel(definition, world, orientation, localSupport, center);
      }

      // $VF: synthetic method
      public static AircraftWheelGeometry.Wheel copy$default(
         AircraftWheelGeometry.Wheel var0, AircraftWheelContact var1, Vec3 var2, Quaterniond var3, Vec3 var4, Vec3 var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.definition;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.world;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.orientation;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.localSupport;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.center;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Wheel(definition="
            + this.definition
            + ", world="
            + this.world
            + ", orientation="
            + this.orientation
            + ", localSupport="
            + this.localSupport
            + ", center="
            + this.center
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.definition.hashCode();
         result = result * 31 + this.world.hashCode();
         result = result * 31 + this.orientation.hashCode();
         result = result * 31 + this.localSupport.hashCode();
         return result * 31 + this.center.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftWheelGeometry.Wheel var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.definition, var2.definition)) {
            return false;
         } else if (!Intrinsics.areEqual(this.world, var2.world)) {
            return false;
         } else if (!Intrinsics.areEqual(this.orientation, var2.orientation)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.localSupport, var2.localSupport) ? false : Intrinsics.areEqual(this.center, var2.center);
         }
      }
   }
}
