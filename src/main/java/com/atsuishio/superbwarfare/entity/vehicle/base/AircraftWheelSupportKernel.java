package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Vector3d;

public final class AircraftWheelSupportKernel {
   @NotNull
   private static final AircraftWheelSupportKernel.Companion Companion = new AircraftWheelSupportKernel.Companion(null);
   @NotNull
   private final Function3<List<OBBInfo>, Vec3, Vec3, AircraftWheelSupportKernel.Probe> query;
   @Deprecated
   public static final double CONTACT_EPSILON = 0.003;

   public AircraftWheelSupportKernel(@NotNull Function3<? super List<OBBInfo>, ? super Vec3, ? super Vec3, AircraftWheelSupportKernel.Probe> query) {
      super();
      Intrinsics.checkNotNullParameter(query, "query");
      this.query = (Function3<List<OBBInfo>,Vec3,Vec3,Probe>)(Object)(Function3<List<OBBInfo>,Vec3,Vec3,Probe>)(Object)(query);
   }

   private final AircraftWheelSupportKernel.Floor floor(AircraftWheelGeometry.Wheel wheel, double reach) {
      Vec3 down = new Vec3(0.0, -reach - 0.003, 0.0);
      AircraftWheelSupportKernel.Probe sample = (AircraftWheelSupportKernel.Probe)this.query
         .invoke(CollectionsKt.listOf(wheel.terrainInfo()), down, new Vec3(0.0, 0.003, 0.0));
      FixedWingContactSweep.Contact hit = sample.getContact();
      return new AircraftWheelSupportKernel.Floor(
         sample.getComplete() && hit != null && hit.getNormal().y > 0.5 && hit.getPenetrationDepth() <= 1.0E-6
            ? wheel.getWorld().add(0.0, 0.003 + down.y * hit.getFraction(), 0.0)
            : null,
         sample.getComplete()
      );
   }

   // $VF: synthetic method
   static AircraftWheelSupportKernel.Floor floor$default(AircraftWheelSupportKernel var0, AircraftWheelGeometry.Wheel var1, double var2, int var4, Object var5) {
      if ((var4 & 2) != 0) {
         var2 = 0.003;
      }

      return var0.floor(var1, var2);
   }

   @NotNull
   public final AircraftWheelSupportKernel.Contacts contacts(@NotNull List<AircraftWheelGeometry.Wheel> samples) {
      Intrinsics.checkNotNullParameter(samples, "samples");
      boolean complete = false;
      complete = true;
      Iterable $this$mapNotNull$iv = samples;
      int $i$f$mapNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
         AircraftWheelGeometry.Wheel wheel = (AircraftWheelGeometry.Wheel)element$iv$iv$iv;
         int $i$a$_mapNotNull_AircraftWheelSupportKernel$contacts$rows$1 = 0;
         AircraftWheelSupportKernel.Floor result = floor$default(this, wheel, 0.0, 2, null);
         complete = complete && result.getComplete();
         Vec3 var10000 = result.getPoint();
         AircraftWheelSupportKernel.Contact var23;
         if (var10000 != null) {
            Vec3 it = var10000;
            int $i$a$_let_AircraftWheelSupportKernel$contacts$rows$1$1 = 0;
            var23 = new AircraftWheelSupportKernel.Contact(wheel, it);
         } else {
            var23 = null;
         }

         if (var23 != null) {
            Object it$iv$iv = var23;
            int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      List rows = (List)destination$iv$iv;
      return new AircraftWheelSupportKernel.Contacts(rows, complete);
   }

   @NotNull
   public final AircraftWheelSupportKernel.Plan plan(
      @NotNull AircraftTerrainContact data,
      @NotNull Matrix4d frame,
      double roll,
      double weight,
      double captureGap,
      @Nullable Function1<? super String, ? extends Matrix4d> bonePose
   ) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(frame, "frame");
      List samples = AircraftWheelGeometry.INSTANCE.sample(data, frame);
      AircraftWheelSupportKernel.Contacts support = this.contacts(samples);
      AircraftWheelSupportKernel.Plan unchanged = new AircraftWheelSupportKernel.Plan(frame, 0.0, support);
      if (!support.getComplete() || weight <= 0.0 || Math.abs(roll) > 15.0) {
         return unchanged;
      } else if (support.getRows().isEmpty() && captureGap > 0.0) {
         Iterable $this$map$iv = samples;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftWheelGeometry.Wheel var114 = (AircraftWheelGeometry.Wheel)item$iv$iv;
            int $i$a$_map_AircraftWheelSupportKernel$plan$floors$1 = 0;
            destination$iv$iv.add(TuplesKt.to(var114, this.floor(var114, RangesKt.coerceIn(captureGap, 0.0, 0.15))));
         }

         List floors = (List)destination$iv$iv;
         $this$map$iv = floors;
         $i$f$map = 0;
         boolean var176;
         if ($this$map$iv instanceof Collection && ((Collection)$this$map$iv).isEmpty()) {
            var176 = false;
         } else {
            label470: {
               for (Object element$iv : $this$map$iv) {
                  Pair it = (Pair)element$iv;
                  int $i$a$_any_AircraftWheelSupportKernel$plan$1 = 0;
                  if (!((AircraftWheelSupportKernel.Floor)it.getSecond()).getComplete()) {
                     var176 = true;
                     break label470;
                  }
               }

               var176 = false;
            }
         }

         if (var176) {
            return unchanged;
         } else {
            Iterable $this$mapNotNull$iv = floors;
            $i$f$mapTo = 0;
            var destination$iv$ivx = new ArrayList();
            int $i$f$mapNotNullTo = 0;
            int $i$f$forEach = 0;

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               Pair var149 = (Pair)element$iv$iv$iv;
               int $i$a$_mapNotNull_AircraftWheelSupportKernel$plan$gap$1 = 0;
               AircraftWheelGeometry.Wheel wheel = (AircraftWheelGeometry.Wheel)var149.component1();
               AircraftWheelSupportKernel.Floor floor = (AircraftWheelSupportKernel.Floor)var149.component2();
               Vec3 var177 = floor.getPoint();
               Double var178;
               if (var177 != null) {
                  Vec3 it = var177;
                  int $i$a$_let_AircraftWheelSupportKernel$plan$gap$1$1 = 0;
                  var178 = wheel.getWorld().y - it.y;
               } else {
                  var178 = null;
               }

               if (var178 != null) {
                  Object it$iv$iv = var178;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                  destination$iv$ivx.add(it$iv$iv);
               }
            }

            $this$mapNotNull$iv = (List)destination$iv$ivx;
            $i$f$mapTo = 0;
            destination$iv$ivx = new ArrayList();
            $i$f$mapNotNullTo = 0;

            for (Object element$iv$iv : $this$mapNotNull$iv) {
               double it = ((Number)element$iv$iv).doubleValue();
               int $i$a$_filter_AircraftWheelSupportKernel$plan$gap$2 = 0;
               if (0.0 <= it ? it <= RangesKt.coerceAtMost(captureGap, 0.15) : false) {
                  destination$iv$ivx.add(element$iv$iv);
               }
            }

            Double var179 = CollectionsKt.minOrNull((Iterable<Double>)(List)destination$iv$ivx);
            if (var179 == null) {
               return unchanged;
            } else {
               double var48 = var179;
               Vec3 var63 = new Vec3(0.0, -var48, 0.0);
               List var75 = AircraftCollisionSnapshot.Companion.create$default(
                     AircraftCollisionSnapshot.Companion, data, frame, 0.0F, 0, false, bonePose, null, null, 216, null
                  )
                  .terrainInfos$superbwarfare();
               Function3 var180 = this.query;
               Vec3 var10003 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
               AircraftWheelSupportKernel.Probe clearance = (AircraftWheelSupportKernel.Probe)var180.invoke(var75, var63, var10003);
               if (clearance.getComplete() && !clearance.getBodyOverlap()) {
                  FixedWingContactSweep.Contact var181 = clearance.getContact();
                  if (var181 == null) {
                     var176 = false;
                  } else {
                     FixedWingContactSweep.Contact it = var181;
                     int $i$a$_let_AircraftWheelSupportKernel$plan$2 = 0;
                     var176 = it.getFraction() < 0.999999 || it.getPenetrationDepth() > 1.0E-6;
                  }

                  if (!var176) {
                     Matrix4d lowered = new Matrix4d().translation(0.0, -var48, 0.0).mul((Matrix4dc)frame);
                     Intrinsics.checkNotNull(lowered);
                     return plan$default(this, data, lowered, roll, weight, 0.0, bonePose, 16, null);
                  }
               }

               return unchanged;
            }
         }
      } else {
         Iterable $this$filter$iv = support.getRows();
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$ivx : $this$filter$iv) {
            AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)element$iv$ivx;
            int $i$a$_filter_AircraftWheelSupportKernel$plan$mains$1 = 0;
            if (it.getWheel().getGroup() == AircraftWheelContactGroup.MAIN) {
               destination$iv$iv.add(element$iv$ivx);
            }
         }

         var var44 = (Collection & List)destination$iv$iv;
         Object var10000;
         if (var44.isEmpty()) {
            $i$f$filter = 0;
            var10000 = support.getRows();
         } else {
            var10000 = var44;
         }

         List mains = (List)var10000;
         var $this$any$iv = samples;
         int $i$f$any = 0;
         boolean var167;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var167 = false;
         } else {
            label472: {
               for (Object element$ivx : $this$any$iv) {
                  AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$ivx;
                  int $i$a$_any_AircraftWheelSupportKernel$plan$secondaryGroup$1 = 0;
                  if (it.getGroup() == AircraftWheelContactGroup.NOSE) {
                     var167 = true;
                     break label472;
                  }
               }

               var167 = false;
            }
         }

         if (var167) {
            var10000 = AircraftWheelContactGroup.NOSE;
         } else {
            var $this$any$ivx = samples;
            $i$f$any = 0;
            boolean var169;
            if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
               var169 = false;
            } else {
               label473: {
                  for (Object element$ivxx : $this$any$ivx) {
                     AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$ivxx;
                     int $i$a$_any_AircraftWheelSupportKernel$plan$secondaryGroup$2 = 0;
                     if (it.getGroup() == AircraftWheelContactGroup.TAIL) {
                        var169 = true;
                        break label473;
                     }
                  }

                  var169 = false;
               }
            }

            var10000 = var169 ? AircraftWheelContactGroup.TAIL : AircraftWheelContactGroup.MAIN;
         }

         AircraftWheelContactGroup secondaryGroup = (AircraftWheelContactGroup)var10000;
         if (mains.isEmpty()) {
            return unchanged;
         } else {
            if (secondaryGroup != AircraftWheelContactGroup.MAIN) {
               var $this$any$ivx = support.getRows();
               $i$f$any = 0;
               boolean var170;
               if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                  var170 = false;
               } else {
                  label474: {
                     for (Object element$ivxxx : $this$any$ivx) {
                        AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)element$ivxxx;
                        int $i$a$_any_AircraftWheelSupportKernel$plan$3 = 0;
                        if (it.getWheel().getGroup() == AircraftWheelContactGroup.MAIN) {
                           var170 = true;
                           break label474;
                        }
                     }

                     var170 = false;
                  }
               }

               if (var170) {
                  var $this$any$ivxx = support.getRows();
                  $i$f$any = 0;
                  boolean var171;
                  if ($this$any$ivxx instanceof Collection && ((Collection)$this$any$ivxx).isEmpty()) {
                     var171 = false;
                  } else {
                     label475: {
                        for (Object element$ivxxxx : $this$any$ivxx) {
                           AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)element$ivxxxx;
                           int $i$a$_any_AircraftWheelSupportKernel$plan$4 = 0;
                           if (it.getWheel().getGroup() == secondaryGroup) {
                              var171 = true;
                              break label475;
                           }
                        }

                        var171 = false;
                     }
                  }

                  if (var171) {
                     return unchanged;
                  }
               }
            }

            Iterable $this$map$iv = support.getRows();
            int $i$f$map = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               AircraftWheelSupportKernel.Contact next = (AircraftWheelSupportKernel.Contact)item$iv$iv;
               int $i$a$_map_AircraftWheelSupportKernel$plan$supportedIds$1 = 0;
               destination$iv$ivx.add(next.getWheel().getId());
            }

            Set supportedIds = CollectionsKt.toSet((List)destination$iv$ivx);
            var $this$any$ivxxx = support.getRows();
            $i$f$filterTo = 0;
            boolean var172;
            if ($this$any$ivxxx instanceof Collection && ((Collection)$this$any$ivxxx).isEmpty()) {
               var172 = false;
            } else {
               label476: {
                  for (Object element$ivxxxxx : $this$any$ivxxx) {
                     AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)element$ivxxxxx;
                     int $i$a$_any_AircraftWheelSupportKernel$plan$targetGroup$1 = 0;
                     if (it.getWheel().getGroup() == AircraftWheelContactGroup.MAIN) {
                        var172 = true;
                        break label476;
                     }
                  }

                  var172 = false;
               }
            }

            AircraftWheelContactGroup targetGroup = var172 ? secondaryGroup : AircraftWheelContactGroup.MAIN;
            Iterable $this$filter$ivx = samples;
            $i$f$mapTo = 0;
            var destination$iv$ivxx = new ArrayList();
            int $i$f$filterTox = 0;

            for (Object element$iv$ivxx : $this$filter$ivx) {
               AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$iv$ivxx;
               int $i$a$_filter_AircraftWheelSupportKernel$plan$secondary$1 = 0;
               if (!supportedIds.contains(it.getId())) {
                  destination$iv$ivxx.add(element$iv$ivxx);
               }
            }

            List _rem = (List)destination$iv$ivxx;
            Comparator<AircraftWheelGeometry.Wheel> var94 = Comparator.<AircraftWheelGeometry.Wheel>comparingInt(it -> it.getGroup() == targetGroup ? 0 : 1)
               .thenComparingDouble(it -> it.getWorld().y);
            AircraftWheelGeometry.Wheel _secWheel = CollectionsKt.minWithOrNull((Iterable<AircraftWheelGeometry.Wheel>)_rem, var94);
            if (_secWheel == null) {
               return unchanged;
            } else {
               AircraftWheelGeometry.Wheel secondary = _secWheel;
               AircraftWheelSupportKernel.Floor target = this.floor(
                  secondary,
                  RangesKt.coerceAtMost(
                     Math.abs(secondary.getWorld().y - ((AircraftWheelSupportKernel.Contact)CollectionsKt.first(mains)).getPoint().y) + 1.0, 16.0
                  )
               );
               if (target.getComplete() && target.getPoint() != null) {
                  label329:
                  for (AircraftWheelSupportKernel.Contact main : (java.lang.Iterable<AircraftWheelSupportKernel.Contact>)(mains)) {
                     Object anchor = null;
                     anchor = main.getWheel().getLocalSupport();
                     double delta = 0.0;
                     delta = AircraftWheelGeometry.INSTANCE.settleDelta(frame, (Vec3)anchor, secondary.getLocalSupport(), target.getPoint().y, roll, weight);
                     if (!(Math.abs(delta) <= 1.0E-7)) {
                        label290:
                        if (main.getWheel().getDefinition().getBounds() != null) {
                           Matrix4d probe = AircraftWheelGeometry.INSTANCE.pitchAround(frame, (Vec3)anchor, roll, delta);
                           Iterable $this$first$iv = AircraftWheelGeometry.INSTANCE.sample(data, probe);
                           int $i$f$first = 0;

                           for (Object element$ivxxxxxx : $this$first$iv) {
                              AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$ivxxxxxx;
                              int $i$a$_first_AircraftWheelSupportKernel$plan$nextAnchor$1 = 0;
                              if (Intrinsics.areEqual(it.getId(), main.getWheel().getId())) {
                                 Vec3 var130 = ((AircraftWheelGeometry.Wheel)element$ivxxxxxx).getLocalSupport();
                                 double gap = AircraftWheelGeometry.INSTANCE.transform(frame, var130).y - main.getWheel().getWorld().y;
                                 if (gap > 1.0E-8 && var130.distanceToSqr((Vec3)anchor) > 1.0E-12) {
                                    double low = 0.0;
                                    double high = 0.0;
                                    high = 1.0;
                                    byte var150 = 30;

                                    for (int var154 = 0; var154 < var150; var154++) {
                                       int $i$a$_repeat_AircraftWheelSupportKernel$plan$5 = 0;
                                       double fraction = (low + high) * 0.5;
                                       Matrix4d middle = AircraftWheelGeometry.INSTANCE.pitchAround(frame, (Vec3)anchor, roll, delta * fraction);
                                       if (AircraftWheelGeometry.INSTANCE.transform(middle, var130).y > main.getWheel().getWorld().y) {
                                          low = fraction;
                                       } else {
                                          high = fraction;
                                       }
                                    }

                                    delta *= (low + high) * 0.5;
                                 } else {
                                    anchor = var130;
                                    delta = AircraftWheelGeometry.INSTANCE
                                       .settleDelta(frame, var130, secondary.getLocalSupport(), target.getPoint().y, roll, weight);
                                 }

                                 if (!(Math.abs(delta) <= 1.0E-7)) {
                                    break label290;
                                 }
                                 continue label329;
                              }
                           }

                           throw new NoSuchElementException("Collection contains no element matching the predicate.");
                        }

                        Matrix4d next = AircraftWheelGeometry.INSTANCE.pitchAround(frame, (Vec3)anchor, roll, delta);
                        Iterable $this$associateBy$iv = AircraftWheelGeometry.INSTANCE.sample(data, next);
                        int $i$f$associateBy = 0;
                        int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
                        Map destination$iv$ivxxx = new LinkedHashMap(capacity$iv);
                        int $i$f$associateByTo = 0;

                        for (Object element$iv$ivxxx : $this$associateBy$iv) {
                           AircraftWheelGeometry.Wheel var161 = (AircraftWheelGeometry.Wheel)element$iv$ivxxx;
                           int $i$a$_associateBy_AircraftWheelSupportKernel$plan$nextWheels$1 = 0;
                           destination$iv$ivxxx.put(var161.getId(), element$iv$ivxxx);
                        }

                        Map nextWheels = destination$iv$ivxxx;
                        $this$associateBy$iv = support.getRows();
                        $i$f$associateBy = 0;
                        boolean var175;
                        if ($this$associateBy$iv instanceof Collection && ((Collection)$this$associateBy$iv).isEmpty()) {
                           var175 = false;
                        } else {
                           label477: {
                              for (Object element$ivxxxxxxx : $this$associateBy$iv) {
                                 AircraftWheelSupportKernel.Contact it = (AircraftWheelSupportKernel.Contact)element$ivxxxxxxx;
                                 $i$f$associateByTo = 0;
                                 if (((AircraftWheelGeometry.Wheel)MapsKt.getValue(nextWheels, it.getWheel().getId())).getWorld().y < it.getPoint().y - 1.0E-6) {
                                    var175 = true;
                                    break label477;
                                 }
                              }

                              var175 = false;
                           }
                        }

                        if (!var175 && this.clearSettlingPath(data, frame, next, samples, (Vec3)anchor, roll, delta, bonePose)) {
                           AircraftWheelSupportKernel.Contacts settledContacts = this.contacts(AircraftWheelGeometry.INSTANCE.sample(data, next));
                           if (!settledContacts.getComplete()) {
                              return unchanged;
                           }

                           return new AircraftWheelSupportKernel.Plan(next, delta, settledContacts);
                        }
                     }
                  }

                  return unchanged;
               } else {
                  return unchanged;
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static AircraftWheelSupportKernel.Plan plan$default(
      AircraftWheelSupportKernel var0,
      AircraftTerrainContact var1,
      Matrix4d var2,
      double var3,
      double var5,
      double var7,
      Function1 var9,
      int var10,
      Object var11
   ) {
      if ((var10 & 16) != 0) {
         var7 = 0.0;
      }

      if ((var10 & 32) != 0) {
         var9 = null;
      }

      return var0.plan(var1, var2, var3, var5, var7, var9);
   }

   private final boolean clearSettlingPath(
      AircraftTerrainContact data,
      Matrix4d frame,
      Matrix4d next,
      List<AircraftWheelGeometry.Wheel> samples,
      Vec3 anchor,
      double roll,
      double delta,
      Function1<? super String, ? extends Matrix4d> bonePose
   ) {
      Matrix4d midpoint = AircraftWheelGeometry.INSTANCE.pitchAround(frame, anchor, roll, delta * 0.5);
      Iterable $this$filterNot$iv = AircraftCollisionSnapshot.Companion.create$default(
            AircraftCollisionSnapshot.Companion, data, midpoint, 0.0F, 0, false, bonePose, null, null, 216, null
         )
         .terrainInfos$superbwarfare();
      int $i$f$filterNot = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterNotTo = 0;

      for (Object element$iv$iv : $this$filterNot$iv) {
         OBBInfo it = (OBBInfo)element$iv$iv;
         int $i$a$_filterNot_AircraftWheelSupportKernel$clearSettlingPath$bodies$1 = 0;
         if (!it.getLandingGear()) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List bodies = (List)destination$iv$iv;

      for (Object _pairObj : CollectionsKt.zip(bodies, data.bodyVolumes())) {
         Pair var31 = (Pair)_pairObj;
         OBBInfo body = (OBBInfo)var31.component1();
         AircraftTerrainBox volume = (AircraftTerrainBox)var31.component2();
         Vec3 localCenter = volume.getMinimum().add(volume.getMaximum()).scale(0.5);
         if (!Intrinsics.areEqual(volume.getBone(), "hull")) {
            if (bonePose == null) {
               String var49 = "Required value was null.";
               throw new IllegalArgumentException(var49.toString());
            }

            Vector3d posed = ((Matrix4d)bonePose.invoke(volume.getBone())).transformPosition(new Vector3d(localCenter.x, localCenter.y, localCenter.z));
            localCenter = new Vec3(posed.x, posed.y, posed.z);
         }

         double radius = localCenter.distanceTo(anchor) + volume.getMaximum().subtract(volume.getMinimum()).length() * 0.5;
         double margin = 2.0 * radius * Math.sin(Math.toRadians(Math.abs(delta)) * 0.25);
         body.getOBB().extents().add(margin, margin, margin);
      }

      Function3 var10000 = this.query;
      Vec3 var10002 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      Vec3 var10003 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      AircraftWheelSupportKernel.Probe clearance = (AircraftWheelSupportKernel.Probe)var10000.invoke(bodies, var10002, var10003);
      if (clearance.getComplete() && !clearance.getBodyOverlap() && clearance.getContact() == null) {
         Iterable $this$associateBy$iv = AircraftWheelGeometry.INSTANCE.sample(data, next);
         int $i$f$associateBy = 0;
         $i$f$filterNotTo = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
         Map destination$iv$ivx = new LinkedHashMap($i$f$filterNotTo);
         int $i$f$associateByTo = 0;

         for (Object element$iv$ivx : $this$associateBy$iv) {
            AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)element$iv$ivx;
            int $i$a$_associateBy_AircraftWheelSupportKernel$clearSettlingPath$end$1 = 0;
            destination$iv$ivx.put(it.getId(), element$iv$ivx);
         }

         Map end = destination$iv$ivx;
         if (data.hasWheelVolumes()) {
            Matrix4d[] var38 = new Matrix4d[]{midpoint, next};

            for (Matrix4d pose : CollectionsKt.listOf(var38)) {
               var10000 = this.query;
               Iterable var47 = AircraftWheelGeometry.INSTANCE.sample(data, pose);
               Function3 var27 = var10000;
               int $i$f$map = 0;
               var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var47, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : var47) {
                  AircraftWheelGeometry.Wheel it = (AircraftWheelGeometry.Wheel)item$iv$iv;
                  int $i$a$_map_AircraftWheelSupportKernel$clearSettlingPath$gearClearance$1 = 0;
                  destination$iv$ivxx.add(it.terrainInfo());
               }

               List var10001 = (List)destination$iv$ivxx;
               var10002 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
               var10003 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
               AircraftWheelSupportKernel.Probe gearClearance = (AircraftWheelSupportKernel.Probe)var27.invoke(var10001, var10002, var10003);
               if (!gearClearance.getComplete() || gearClearance.getBodyOverlap()) {
                  return false;
               }

               FixedWingContactSweep.Contact var64 = gearClearance.getContact();
               boolean var65;
               if (var64 != null) {
                  FixedWingContactSweep.Contact it = var64;
                  int $i$a$_let_AircraftWheelSupportKernel$clearSettlingPath$1 = 0;
                  var65 = it.getPenetrationDepth() > 1.0E-6;
               } else {
                  var65 = false;
               }

               if (var65) {
                  return false;
               }
            }
         }

         Iterator var35 = samples.iterator();

         while (true) {
            if (!var35.hasNext()) {
               return true;
            }

            AircraftWheelGeometry.Wheel wheel = (AircraftWheelGeometry.Wheel)var35.next();
            Vec3 movement = ((AircraftWheelGeometry.Wheel)MapsKt.getValue(end, wheel.getId())).getWorld().subtract(wheel.getWorld());
            if (!(movement.lengthSqr() <= 1.0E-14)) {
               var10000 = this.query;
               List var69 = CollectionsKt.listOf(AircraftWheelGeometry.INSTANCE.pointInfo(wheel.getWorld(), wheel.getOrientation()));
               Intrinsics.checkNotNull(movement);
               var10003 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
               AircraftWheelSupportKernel.Probe hit = (AircraftWheelSupportKernel.Probe)var10000.invoke(var69, movement, var10003);
               if (!hit.getComplete()) {
                  break;
               }

               FixedWingContactSweep.Contact var67 = hit.getContact();
               boolean var68;
               if (var67 != null) {
                  FixedWingContactSweep.Contact it = var67;
                  int $i$a$_let_AircraftWheelSupportKernel$clearSettlingPath$2 = 0;
                  var68 = it.getFraction() < 0.999999 || it.getPenetrationDepth() > 1.0E-6;
               } else {
                  var68 = false;
               }

               if (var68) {
                  break;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

      private static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Contact {
      @NotNull
      private final AircraftWheelGeometry.Wheel wheel;
      @NotNull
      private final Vec3 point;

      public Contact(@NotNull AircraftWheelGeometry.Wheel wheel, @NotNull Vec3 point) {
         super();
         Intrinsics.checkNotNullParameter(wheel, "wheel");
         Intrinsics.checkNotNullParameter(point, "point");
         this.wheel = wheel;
         this.point = point;
      }

      @NotNull
      public final AircraftWheelGeometry.Wheel getWheel() {
         return this.wheel;
      }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      @NotNull
      public final AircraftWheelGeometry.Wheel component1() {
         return this.wheel;
      }

      @NotNull
      public final Vec3 component2() {
         return this.point;
      }

      @NotNull
      public final AircraftWheelSupportKernel.Contact copy(@NotNull AircraftWheelGeometry.Wheel wheel, @NotNull Vec3 point) {
         Intrinsics.checkNotNullParameter(wheel, "wheel");
         Intrinsics.checkNotNullParameter(point, "point");
         return new AircraftWheelSupportKernel.Contact(wheel, point);
      }

      // $VF: synthetic method
      public static AircraftWheelSupportKernel.Contact copy$default(
         AircraftWheelSupportKernel.Contact var0, AircraftWheelGeometry.Wheel var1, Vec3 var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.wheel;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.point;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Contact(wheel=" + this.wheel + ", point=" + this.point + ")";
      }

      @Override
      public int hashCode() {
         int result = this.wheel.hashCode();
         return result * 31 + this.point.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftWheelSupportKernel.Contact var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.wheel, var2.wheel) ? false : Intrinsics.areEqual(this.point, var2.point);
         }
      }
   }

      public static final class Contacts {
      @NotNull
      private final List<AircraftWheelSupportKernel.Contact> rows;
      private final boolean complete;

      public Contacts(@NotNull List<AircraftWheelSupportKernel.Contact> rows, boolean complete) {
         super();
         Intrinsics.checkNotNullParameter(rows, "rows");
         this.rows = rows;
         this.complete = complete;
      }

      @NotNull
      public final List<AircraftWheelSupportKernel.Contact> getRows() {
         return this.rows;
      }

      public final boolean getComplete() {
         return this.complete;
      }

      @NotNull
      public final List<AircraftWheelSupportKernel.Contact> component1() {
         return this.rows;
      }

      public final boolean component2() {
         return this.complete;
      }

      @NotNull
      public final AircraftWheelSupportKernel.Contacts copy(@NotNull List<AircraftWheelSupportKernel.Contact> rows, boolean complete) {
         Intrinsics.checkNotNullParameter(rows, "rows");
         return new AircraftWheelSupportKernel.Contacts(rows, complete);
      }

      // $VF: synthetic method
      public static AircraftWheelSupportKernel.Contacts copy$default(AircraftWheelSupportKernel.Contacts var0, List var1, boolean var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.rows;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.complete;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Contacts(rows=" + this.rows + ", complete=" + this.complete + ")";
      }

      @Override
      public int hashCode() {
         int result = this.rows.hashCode();
         return result * 31 + Boolean.hashCode(this.complete);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftWheelSupportKernel.Contacts var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.rows, var2.rows) ? false : this.complete == var2.complete;
         }
      }
   }

      private static final class Floor {
      @Nullable
      private final Vec3 point;
      private final boolean complete;

      public Floor(@Nullable Vec3 point, boolean complete) {
         this.point = point;
         this.complete = complete;
      }

      @Nullable
      public final Vec3 getPoint() {
         return this.point;
      }

      public final boolean getComplete() {
         return this.complete;
      }

      @Nullable
      public final Vec3 component1() {
         return this.point;
      }

      public final boolean component2() {
         return this.complete;
      }

      @NotNull
      public final AircraftWheelSupportKernel.Floor copy(@Nullable Vec3 point, boolean complete) {
         return new AircraftWheelSupportKernel.Floor(point, complete);
      }

      // $VF: synthetic method
      public static AircraftWheelSupportKernel.Floor copy$default(AircraftWheelSupportKernel.Floor var0, Vec3 var1, boolean var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.point;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.complete;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Floor(point=" + this.point + ", complete=" + this.complete + ")";
      }

      @Override
      public int hashCode() {
         int result = this.point == null ? 0 : this.point.hashCode();
         return result * 31 + Boolean.hashCode(this.complete);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftWheelSupportKernel.Floor var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.point, var2.point) ? false : this.complete == var2.complete;
         }
      }
   }

      public static final class Plan {
      @NotNull
      private final Matrix4d frame;
      private final double deltaPitch;
      @NotNull
      private final AircraftWheelSupportKernel.Contacts contacts;

      public Plan(@NotNull Matrix4d frame, double deltaPitch, @NotNull AircraftWheelSupportKernel.Contacts contacts) {
         super();
         Intrinsics.checkNotNullParameter(frame, "frame");
         Intrinsics.checkNotNullParameter(contacts, "contacts");
         this.frame = frame;
         this.deltaPitch = deltaPitch;
         this.contacts = contacts;
      }

      @NotNull
      public final Matrix4d getFrame() {
         return this.frame;
      }

      public final double getDeltaPitch() {
         return this.deltaPitch;
      }

      @NotNull
      public final AircraftWheelSupportKernel.Contacts getContacts() {
         return this.contacts;
      }

      @NotNull
      public final Matrix4d component1() {
         return this.frame;
      }

      public final double component2() {
         return this.deltaPitch;
      }

      @NotNull
      public final AircraftWheelSupportKernel.Contacts component3() {
         return this.contacts;
      }

      @NotNull
      public final AircraftWheelSupportKernel.Plan copy(@NotNull Matrix4d frame, double deltaPitch, @NotNull AircraftWheelSupportKernel.Contacts contacts) {
         Intrinsics.checkNotNullParameter(frame, "frame");
         Intrinsics.checkNotNullParameter(contacts, "contacts");
         return new AircraftWheelSupportKernel.Plan(frame, deltaPitch, contacts);
      }

      // $VF: synthetic method
      public static AircraftWheelSupportKernel.Plan copy$default(
         AircraftWheelSupportKernel.Plan var0, Matrix4d var1, double var2, AircraftWheelSupportKernel.Contacts var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.frame;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.deltaPitch;
         }

         if ((var5 & 4) != 0) {
            var4 = var0.contacts;
         }

         return var0.copy(var1, var2, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Plan(frame=" + this.frame + ", deltaPitch=" + this.deltaPitch + ", contacts=" + this.contacts + ")";
      }

      @Override
      public int hashCode() {
         int result = this.frame.hashCode();
         result = result * 31 + Double.hashCode(this.deltaPitch);
         return result * 31 + this.contacts.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftWheelSupportKernel.Plan var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.frame, var2.frame)) {
            return false;
         } else {
            return Double.compare(this.deltaPitch, var2.deltaPitch) != 0 ? false : Intrinsics.areEqual(this.contacts, var2.contacts);
         }
      }
   }

      public static final class Probe {
      @Nullable
      private final FixedWingContactSweep.Contact contact;
      private final boolean complete;
      private final boolean bodyOverlap;

      public Probe(@Nullable FixedWingContactSweep.Contact contact, boolean complete, boolean bodyOverlap) {
         this.contact = contact;
         this.complete = complete;
         this.bodyOverlap = bodyOverlap;
      }

      // $VF: synthetic method
      public Probe(FixedWingContactSweep.Contact var1, boolean var2, boolean var3, int var4, DefaultConstructorMarker var5) {
      this(var1, var2, ((var4 & 4) != 0 ? (false) : var3));
   }

      @Nullable
      public final FixedWingContactSweep.Contact getContact() {
         return this.contact;
      }

      public final boolean getComplete() {
         return this.complete;
      }

      public final boolean getBodyOverlap() {
         return this.bodyOverlap;
      }

      @Nullable
      public final FixedWingContactSweep.Contact component1() {
         return this.contact;
      }

      public final boolean component2() {
         return this.complete;
      }

      public final boolean component3() {
         return this.bodyOverlap;
      }

      @NotNull
      public final AircraftWheelSupportKernel.Probe copy(@Nullable FixedWingContactSweep.Contact contact, boolean complete, boolean bodyOverlap) {
         return new AircraftWheelSupportKernel.Probe(contact, complete, bodyOverlap);
      }

      // $VF: synthetic method
      public static AircraftWheelSupportKernel.Probe copy$default(
         AircraftWheelSupportKernel.Probe var0, FixedWingContactSweep.Contact var1, boolean var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.contact;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.complete;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.bodyOverlap;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Probe(contact=" + this.contact + ", complete=" + this.complete + ", bodyOverlap=" + this.bodyOverlap + ")";
      }

      @Override
      public int hashCode() {
         int result = this.contact == null ? 0 : this.contact.hashCode();
         result = result * 31 + Boolean.hashCode(this.complete);
         return result * 31 + Boolean.hashCode(this.bodyOverlap);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftWheelSupportKernel.Probe var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.contact, var2.contact)) {
            return false;
         } else {
            return this.complete != var2.complete ? false : this.bodyOverlap == var2.bodyOverlap;
         }
      }
   }
}
