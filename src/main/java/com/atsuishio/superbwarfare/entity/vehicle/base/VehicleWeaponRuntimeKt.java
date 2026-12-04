package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.data.gun.GunData;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponRuntimeKt {
   public static final boolean permitsLandingGearShot(boolean required, boolean gearUp, float retraction) {
      return !required || gearUp && !Float.isInfinite(retraction) && !Float.isNaN(retraction) && retraction == 1.0F;
   }

   @Nullable
   public static final Integer weaponForSelectionKey(@NotNull List<Integer> candidates, int key) {
      Intrinsics.checkNotNullParameter(candidates, "candidates");
      return !candidates.isEmpty() && key >= 0 ? (Integer)candidates.get(RangesKt.coerceAtMost(key, CollectionsKt.getLastIndex(candidates))) : null;
   }

   public static final boolean matchesVehicleWeaponAmmo(@NotNull List<Pair<String, Integer>> snapshot, @NotNull Map<String, GunData> live) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      Intrinsics.checkNotNullParameter(live, "live");
      if (snapshot.size() != live.size()) {
         return false;
      } else if (snapshot.isEmpty()) {
         return true;
      } else {
         int index = 0;

         for (Entry var4 : (java.util.Set<Entry>)(java.util.Set)live.entrySet()) {
            String name = (String)var4.getKey();
            GunData data = (GunData)var4.getValue();
            Pair expected = (Pair)snapshot.get(index++);
            if (!Intrinsics.areEqual(expected.getFirst(), name) || ((Number)expected.getSecond()).intValue() != data.ammo.get()) {
               return false;
            }
         }

         return true;
      }
   }
}
