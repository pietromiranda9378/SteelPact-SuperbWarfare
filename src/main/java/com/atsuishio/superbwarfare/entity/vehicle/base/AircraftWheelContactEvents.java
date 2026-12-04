package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelTouchdown;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class AircraftWheelContactEvents {
   @NotNull
   private final Map<AircraftWheelContactGroup, AircraftGearImpactGate> gates;
   private long sequence;

   public AircraftWheelContactEvents() {
      Iterable $this$associateWith$iv = (Iterable)AircraftWheelContactGroup.getEntries();
      int $i$f$associateWith = 0;
      LinkedHashMap result$iv = new LinkedHashMap(
         RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateWith$iv, 10)), 16)
      );
      int $i$f$associateWithTo = 0;

      for (Object element$iv$iv : $this$associateWith$iv) {
         Map var10000 = result$iv;
         AircraftWheelContactGroup it = (AircraftWheelContactGroup)element$iv$iv;
         Map var11 = var10000;
         int $i$a$-associateWith-AircraftWheelContactEvents$gates$1 = 0;
         AircraftGearImpactGate var13 = new AircraftGearImpactGate(1.0E-5);
         var11.put(element$iv$iv, var13);
      }

      this.gates = result$iv;
   }

   @NotNull
   public final List<AircraftWheelTouchdown> sample(
      long tick,
      boolean complete,
      @NotNull Map<AircraftWheelContactGroup, ? extends List<? extends Vec3>> contacts,
      @NotNull Map<AircraftWheelContactGroup, Double> speeds
   ) {
      Intrinsics.checkNotNullParameter(contacts, "contacts");
      Intrinsics.checkNotNullParameter(speeds, "speeds");
      Iterable $this$mapNotNull$iv = (Iterable)AircraftWheelContactGroup.getEntries();
      int $i$f$mapNotNull = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
         int $i$a$-forEach-CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
         AircraftWheelContactGroup group = (AircraftWheelContactGroup)element$iv$iv$iv;
         int $i$a$-mapNotNull-AircraftWheelContactEvents$sample$1 = 0;
         List var10000 = (List)contacts.get(group);
         if (var10000 == null) {
            var10000 = CollectionsKt.emptyList();
         }

         List points = var10000;
         AircraftGearImpactGate var24 = (AircraftGearImpactGate)MapsKt.getValue(this.gates, group);
         boolean var10003 = !points.isEmpty();
         Double var10004 = (Double)speeds.get(group);
         double speed = var24.sample(tick, complete, var10003, var10004 != null ? var10004 : 0.0);
         AircraftWheelTouchdown var25;
         if (speed <= 0.0) {
            var25 = null;
         } else {
            this.sequence++;
            var25 = new AircraftWheelTouchdown(this.sequence, tick, group, points, speed);
         }

         if (var25 != null) {
            Object it$iv$iv = var25;
            int $i$a$-let-CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
            destination$iv$iv.add(it$iv$iv);
         }
      }

      return (List<AircraftWheelTouchdown>)destination$iv$iv;
   }
}
