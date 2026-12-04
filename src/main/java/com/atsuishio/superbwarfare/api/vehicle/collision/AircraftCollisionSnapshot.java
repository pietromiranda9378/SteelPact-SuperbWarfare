package com.atsuishio.superbwarfare.api.vehicle.collision;

import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftWheelContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class AircraftCollisionSnapshot {
   @NotNull
   public static final AircraftCollisionSnapshot.Companion Companion = new AircraftCollisionSnapshot.Companion(null);
   @NotNull
   private final List<AircraftCollisionPart> parts;
   @NotNull
   private final AABB queryBounds;

   private AircraftCollisionSnapshot(List<AircraftCollisionPart> parts) {
      List var10001 = Collections.unmodifiableList(parts);
      Intrinsics.checkNotNullExpressionValue(var10001, "unmodifiableList(...)");
      this.parts = var10001;
      Iterable $this$reduce$iv = parts;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$reduce$iv) {
         AircraftCollisionPart it = (AircraftCollisionPart)element$iv$iv;
         int $i$a$_filter_AircraftCollisionSnapshot$queryBounds$1 = 0;
         if (it.getActive()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$reduce$iv = (Iterable & List)destination$iv$iv;
      $i$f$filter = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$reduce$iv, 10));
      $i$f$filterTo = 0;

      for (Object item$iv$iv : $this$reduce$iv) {
         AircraftCollisionPart var25 = (AircraftCollisionPart)item$iv$iv;
         int $i$a$_map_AircraftCollisionSnapshot$queryBounds$2 = 0;
         destination$iv$iv.add(var25.getWorldBounds());
      }

      $this$reduce$iv = (Iterable & List)destination$iv$iv;
      $i$f$filter = 0;
      Iterator iterator$iv = $this$reduce$iv.iterator();
      if (!iterator$iv.hasNext()) {
         throw new UnsupportedOperationException("Empty collection can't be reduced.");
      } else {
         destination$iv$iv = (Collection)iterator$iv.next();

         while (iterator$iv.hasNext()) {
            AABB var20 = (AABB)iterator$iv.next();
            AABB p0 = (AABB)destination$iv$iv;
            int $i$a$_reduce_AircraftCollisionSnapshot$queryBounds$3 = 0;
            destination$iv$iv = p0.minmax(var20);
         }

         this.queryBounds = (AABB)destination$iv$iv;
      }
   }

   @NotNull
   public final List<AircraftCollisionPart> getParts() {
      return this.parts;
   }

   @NotNull
   public final AABB getQueryBounds() {
      return this.queryBounds;
   }

   @NotNull
   public final List<OBB> activeObbs$superbwarfare() {
      Iterable $this$filter$iv = this.parts;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftCollisionPart it = (AircraftCollisionPart)element$iv$iv;
         int $i$a$_filter_AircraftCollisionSnapshot$activeObbs$1 = 0;
         if (it.getActive()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$filter$iv = (Iterable & List)destination$iv$iv;
      $i$f$filter = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
      $i$f$filterTo = 0;

      for (Object item$iv$iv : $this$filter$iv) {
         AircraftCollisionPart var17 = (AircraftCollisionPart)item$iv$iv;
         int $i$a$_map_AircraftCollisionSnapshot$activeObbs$2 = 0;
         destination$iv$iv.add(var17.toObb$superbwarfare());
      }

      return (List<OBB>)destination$iv$iv;
   }

   @NotNull
   public final List<OBBInfo> terrainInfos$superbwarfare() {
      Iterable $this$filter$iv = this.parts;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftCollisionPart it = (AircraftCollisionPart)element$iv$iv;
         int $i$a$_filter_AircraftCollisionSnapshot$terrainInfos$1 = 0;
         if (it.getActive()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      $this$filter$iv = (Iterable & List)destination$iv$iv;
      $i$f$filter = 0;
      destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
      $i$f$filterTo = 0;

      for (Object item$iv$iv : $this$filter$iv) {
         AircraftCollisionPart var17 = (AircraftCollisionPart)item$iv$iv;
         int $i$a$_map_AircraftCollisionSnapshot$terrainInfos$2 = 0;
         destination$iv$iv.add(var17.toTerrainInfo$superbwarfare());
      }

      return (List<OBBInfo>)destination$iv$iv;
   }

   @Nullable
   public final Vec3 clip(@NotNull Vec3 start, @NotNull Vec3 end) {
      Intrinsics.checkNotNullParameter(start, "start");
      Intrinsics.checkNotNullParameter(end, "end");
      Sequence $this$minByOrNull$iv = SequencesKt.mapNotNull(
         SequencesKt.filter(CollectionsKt.asSequence(this.parts), AircraftCollisionSnapshot::clip$lambda$6), _a0 -> AircraftCollisionSnapshot.clip$lambda$7(start, end, _a0)
      );
      int $i$f$minByOrNull = 0;
      Iterator iterator$iv = $this$minByOrNull$iv.iterator();
      Object var10000;
      if (!iterator$iv.hasNext()) {
         var10000 = null;
      } else {
         Object minElem$iv = iterator$iv.next();
         if (!iterator$iv.hasNext()) {
            var10000 = minElem$iv;
         } else {
            Vec3 it = (Vec3)minElem$iv;
            int $i$a$_minByOrNull_AircraftCollisionSnapshot$clip$3 = 0;
            double minValue$iv = start.distanceToSqr(it);

            do {
               Object e$iv = iterator$iv.next();
               Vec3 itx = (Vec3)e$iv;
               int $i$a$_minByOrNull_AircraftCollisionSnapshot$clip$3x = 0;
               double v$iv = start.distanceToSqr(itx);
               if (Double.compare(minValue$iv, v$iv) > 0) {
                  minElem$iv = e$iv;
                  minValue$iv = v$iv;
               }
            } while (iterator$iv.hasNext());

            var10000 = minElem$iv;
         }
      }

      return (Vec3)var10000;
   }

   private static final boolean clip$lambda$6(AircraftCollisionPart it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getActive();
   }

   private static final Vec3 clip$lambda$7(Vec3 $start, Vec3 $end, AircraftCollisionPart it) {
      Intrinsics.checkNotNullParameter($start, "$start");
      Intrinsics.checkNotNullParameter($end, "$end");
      Intrinsics.checkNotNullParameter(it, "it");
      return it.clip$superbwarfare($start, $end);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final AircraftCollisionSnapshot create(
      @NotNull AircraftTerrainContact definition,
      @NotNull Matrix4d frame,
      float gearFraction,
      int detachedWings,
      boolean fragmented,
      @Nullable Function1<? super String, ? extends Matrix4d> bonePose,
      @NotNull List<AircraftTerrainBox> goneBoxes,
      @NotNull List<AircraftTerrainBox> sectionBoxes
   ) {
      return Companion.create(definition, frame, gearFraction, detachedWings, fragmented, bonePose, goneBoxes, sectionBoxes);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final AircraftCollisionSnapshot create(
      @NotNull AircraftTerrainContact definition,
      @NotNull Matrix4d frame,
      float gearFraction,
      int detachedWings,
      boolean fragmented,
      @Nullable Function1<? super String, ? extends Matrix4d> bonePose,
      @NotNull List<AircraftTerrainBox> goneBoxes
   ) {
      return Companion.create(definition, frame, gearFraction, detachedWings, fragmented, bonePose, goneBoxes);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final AircraftCollisionSnapshot create(
      @NotNull AircraftTerrainContact definition,
      @NotNull Matrix4d frame,
      float gearFraction,
      int detachedWings,
      boolean fragmented,
      @Nullable Function1<? super String, ? extends Matrix4d> bonePose
   ) {
      return Companion.create(definition, frame, gearFraction, detachedWings, fragmented, bonePose);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final AircraftCollisionSnapshot create(
      @NotNull AircraftTerrainContact definition, @NotNull Matrix4d frame, float gearFraction, int detachedWings, boolean fragmented
   ) {
      return Companion.create(definition, frame, gearFraction, detachedWings, fragmented);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final AircraftCollisionSnapshot create(
      @NotNull AircraftTerrainContact definition, @NotNull Matrix4d frame, float gearFraction, int detachedWings
   ) {
      return Companion.create(definition, frame, gearFraction, detachedWings);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final AircraftCollisionSnapshot create(@NotNull AircraftTerrainContact definition, @NotNull Matrix4d frame, float gearFraction) {
      return Companion.create(definition, frame, gearFraction);
   }

   // $VF: synthetic method
   public AircraftCollisionSnapshot(List parts, DefaultConstructorMarker $constructor_marker) {
      this(parts);
   }

         public static final class Companion {
      private Companion() {
      }

      public final boolean covered$superbwarfare(@NotNull AircraftTerrainBox box, @NotNull List<AircraftTerrainBox> others) {
         Intrinsics.checkNotNullParameter(box, "box");
         Intrinsics.checkNotNullParameter(others, "others");
         if (others.isEmpty()) {
            return false;
         } else {
            Vec3 size = box.getMaximum().subtract(box.getMinimum());
            double volume = size.x * size.y * size.z;
            if (volume <= 0.0) {
               return false;
            } else {
               double inside = 0.0;

               for (AircraftTerrainBox other : others) {
                  double x = Math.min(box.getMaximum().x, other.getMaximum().x) - Math.max(box.getMinimum().x, other.getMinimum().x);
                  double y = Math.min(box.getMaximum().y, other.getMaximum().y) - Math.max(box.getMinimum().y, other.getMinimum().y);
                  double z = Math.min(box.getMaximum().z, other.getMaximum().z) - Math.max(box.getMinimum().z, other.getMinimum().z);
                  if (x > 0.0 && y > 0.0 && z > 0.0) {
                     inside += x * y * z;
                  }
               }

               return inside / volume >= 0.6;
            }
         }
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final AircraftCollisionSnapshot create(
         @NotNull AircraftTerrainContact definition,
         @NotNull Matrix4d frame,
         float gearFraction,
         int detachedWings,
         boolean fragmented,
         @Nullable Function1<? super String, ? extends Matrix4d> bonePose,
         @NotNull List<AircraftTerrainBox> goneBoxes,
         @NotNull List<AircraftTerrainBox> sectionBoxes
      ) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(frame, "frame");
         Intrinsics.checkNotNullParameter(goneBoxes, "goneBoxes");
         Intrinsics.checkNotNullParameter(sectionBoxes, "sectionBoxes");
         if (!definition.valid()) {
            String var26 = "Failed requirement.";
            throw new IllegalArgumentException(var26.toString());
         } else {
            Quaterniond orientation = frame.getNormalizedRotation(new Quaterniond());
            if (fragmented && definition.getWreckSections().size() == 4) {
               return new AircraftCollisionSnapshot(
                  CollectionsKt.listOf(
                     create$part$default(
                        frame, bonePose, orientation, AircraftCollisionRole.FUSELAGE, definition.getWreckSections().get(1), true, 0, false, 192, null
                     )
                  ),
                  null
               );
            } else {
               Iterable $this$map$iv = definition.bodyVolumes();
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  AircraftTerrainBox item$iv$ivx = (AircraftTerrainBox)item$iv$iv;
                  int $i$a$_map_AircraftCollisionSnapshot$Companion$create$bodies$1 = 0;
                  int side = item$iv$ivx.getWingSide() >= 0
                     ? item$iv$ivx.getWingSide()
                     : (item$iv$ivx.getMinimum().x >= 0.0 ? 1 : (item$iv$ivx.getMaximum().x <= 0.0 ? 2 : 0));
                  destination$iv$iv.add(
                     create$part(
                        frame,
                        bonePose,
                        orientation,
                        AircraftCollisionRole.FUSELAGE,
                        item$iv$ivx,
                        (detachedWings & side) == 0 && !AircraftCollisionSnapshot.Companion.covered$superbwarfare(item$iv$ivx, goneBoxes),
                        side,
                        AircraftCollisionSnapshot.Companion.covered$superbwarfare(item$iv$ivx, sectionBoxes)
                     )
                  );
               }

               List bodies = (List)destination$iv$iv;
               List var43;
               if (definition.hasWheelVolumes()) {
                  Iterable $this$map$ivx = definition.getWheelContacts();
                  int $i$f$mapx = 0;
                  var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                  int $i$f$mapTox = 0;

                  for (Object item$iv$iv : $this$map$ivx) {
                     AircraftWheelContact var39 = (AircraftWheelContact)item$iv$iv;
                     int $i$a$_map_AircraftCollisionSnapshot$Companion$create$gear$1 = 0;
                     AircraftTerrainBox var10000 = var39.getBounds();
                     Intrinsics.checkNotNull(var10000);
                     destination$iv$ivx.add(var10000);
                  }

                  var43 = (List)destination$iv$ivx;
               } else {
                  var43 = CollectionsKt.listOf(definition.getLandingGear());
               }

               List gear = var43;
               Collection var44 = bodies;
               Iterable var29 = gear;
               Collection var22 = var44;
               int $i$f$mapx = 0;
               var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var29, 10));
               int $i$f$mapTox = 0;

               for (Object item$iv$iv : var29) {
                  AircraftTerrainBox var40 = (AircraftTerrainBox)item$iv$iv;
                  int $i$a$_map_AircraftCollisionSnapshot$Companion$create$1 = 0;
                  destination$iv$ivx.add(
                     create$part$default(
                        frame, bonePose, orientation, AircraftCollisionRole.LANDING_GEAR, var40, definition.gearDeployed(gearFraction), 0, false, 192, null
                     )
                  );
               }

               var43 = CollectionsKt.plus(var22, (Iterable & List)destination$iv$ivx);
               Object var24 = null;
               List var25 = var43;
               return new AircraftCollisionSnapshot(var25, (DefaultConstructorMarker)var24);
            }
         }
      }

      // $VF: synthetic method
      public static AircraftCollisionSnapshot create$default(
         AircraftCollisionSnapshot.Companion var0,
         AircraftTerrainContact var1,
         Matrix4d var2,
         float var3,
         int var4,
         boolean var5,
         Function1 var6,
         List var7,
         List var8,
         int var9,
         Object var10
      ) {
         if ((var9 & 8) != 0) {
            var4 = 0;
         }

         if ((var9 & 16) != 0) {
            var5 = false;
         }

         if ((var9 & 32) != 0) {
            var6 = null;
         }

         if ((var9 & 64) != 0) {
            var7 = CollectionsKt.emptyList();
         }

         if ((var9 & 128) != 0) {
            var8 = CollectionsKt.emptyList();
         }

         return var0.create(var1, var2, var3, var4, var5, var6, var7, var8);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final AircraftCollisionSnapshot create(
         @NotNull AircraftTerrainContact definition,
         @NotNull Matrix4d frame,
         float gearFraction,
         int detachedWings,
         boolean fragmented,
         @Nullable Function1<? super String, ? extends Matrix4d> bonePose,
         @NotNull List<AircraftTerrainBox> goneBoxes
      ) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(frame, "frame");
         Intrinsics.checkNotNullParameter(goneBoxes, "goneBoxes");
         return create$default(this, definition, frame, gearFraction, detachedWings, fragmented, bonePose, goneBoxes, null, 128, null);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final AircraftCollisionSnapshot create(
         @NotNull AircraftTerrainContact definition,
         @NotNull Matrix4d frame,
         float gearFraction,
         int detachedWings,
         boolean fragmented,
         @Nullable Function1<? super String, ? extends Matrix4d> bonePose
      ) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(frame, "frame");
         return create$default(this, definition, frame, gearFraction, detachedWings, fragmented, bonePose, null, null, 192, null);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final AircraftCollisionSnapshot create(
         @NotNull AircraftTerrainContact definition, @NotNull Matrix4d frame, float gearFraction, int detachedWings, boolean fragmented
      ) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(frame, "frame");
         return create$default(this, definition, frame, gearFraction, detachedWings, fragmented, null, null, null, 224, null);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final AircraftCollisionSnapshot create(@NotNull AircraftTerrainContact definition, @NotNull Matrix4d frame, float gearFraction, int detachedWings) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(frame, "frame");
         return create$default(this, definition, frame, gearFraction, detachedWings, false, null, null, null, 240, null);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final AircraftCollisionSnapshot create(@NotNull AircraftTerrainContact definition, @NotNull Matrix4d frame, float gearFraction) {
         Intrinsics.checkNotNullParameter(definition, "definition");
         Intrinsics.checkNotNullParameter(frame, "frame");
         return create$default(this, definition, frame, gearFraction, 0, false, null, null, null, 248, null);
      }

      private static final AircraftCollisionPart create$part(
         Matrix4d $frame,
         Function1<? super String, ? extends Matrix4d> $bonePose,
         Quaterniond orientation,
         AircraftCollisionRole role,
         AircraftTerrainBox source,
         boolean active,
         int side,
         boolean onSection
      ) {
         Matrix4d var10000;
         if (Intrinsics.areEqual(source.getBone(), "hull")) {
            var10000 = $frame;
         } else {
            var10000 = new Matrix4d((Matrix4dc)$frame);
            if ($bonePose == null) {
               int $i$a$_requireNotNull_AircraftCollisionSnapshot$Companion$create$part$partFrame$1 = 0;
               String var14 = "Missing physical bone pose: " + source.getBone();
               throw new IllegalArgumentException(var14.toString());
            }

            var10000 = var10000.mul((Matrix4dc)$bonePose.invoke(source.getBone()));
         }

         Matrix4d partFrame = var10000;
         Vec3 localCenter = source.getMinimum().add(source.getMaximum()).scale(0.5);
         Vector3d world = partFrame.transformPosition(new Vector3d(localCenter.x, localCenter.y, localCenter.z));
         Vec3 var10004 = new Vec3(world.x, world.y, world.z);
         Vec3 var10005 = source.getMaximum().subtract(source.getMinimum()).scale(0.5);
         Intrinsics.checkNotNullExpressionValue(var10005, "scale(...)");
         Quaterniond var11 = partFrame == $frame ? orientation : partFrame.getNormalizedRotation(new Quaterniond());
         Intrinsics.checkNotNull(var11);
         return new AircraftCollisionPart(role, active, var10004, var10005, var11, side, onSection);
      }

      // $VF: synthetic method
      static AircraftCollisionPart create$part$default(
         Matrix4d var0,
         Function1 var1,
         Quaterniond var2,
         AircraftCollisionRole var3,
         AircraftTerrainBox var4,
         boolean var5,
         int var6,
         boolean var7,
         int var8,
         Object var9
      ) {
         if ((var8 & 64) != 0) {
            var6 = 0;
         }

         if ((var8 & 128) != 0) {
            var7 = false;
         }

         return create$part(var0, var1, var2, var3, var4, var5, var6, var7);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
