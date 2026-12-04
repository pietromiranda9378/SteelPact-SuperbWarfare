package com.atsuishio.superbwarfare.entity.vehicle.base;

import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class WeaponSnapshotPublisher {
   @NotNull
   public static final WeaponSnapshotPublisher INSTANCE = new WeaponSnapshotPublisher();

   private WeaponSnapshotPublisher() {
   }

   @Nullable
   public final <T> Map<String, T> changedSnapshot(
      @NotNull Map<String, ? extends T> live, @NotNull Map<String, ? extends T> published, @NotNull Function1<? super T, ? extends T> copy
   ) {
      Intrinsics.checkNotNullParameter(live, "live");
      Intrinsics.checkNotNullParameter(published, "published");
      Intrinsics.checkNotNullParameter(copy, "copy");
      Object changed = null;

      for (Entry var6 : (java.util.Set<Entry>)(java.util.Set)live.entrySet()) {
         String name = (String)var6.getKey();
         Object value = var6.getValue();
         if (!Intrinsics.areEqual(value, published.get(name))) {
            Object var10000 = changed;
            if (changed == null) {
               Map var10 = MapsKt.toMutableMap(published);
               int $i$a$_also_WeaponSnapshotPublisher$changedSnapshot$next$1 = 0;
               changed = var10;
               var10000 = var10;
            }

            Map next = (Map)var10000;
            next.put(name, ((kotlin.jvm.functions.Function1)copy).invoke(value));
         }
      }

      if (!Intrinsics.areEqual(published.keySet(), live.keySet())) {
         Object var17 = changed;
         if (changed == null) {
            Map var14 = MapsKt.toMutableMap(published);
            int $i$a$_also_WeaponSnapshotPublisher$changedSnapshot$next$2 = 0;
            changed = var14;
            var17 = var14;
         }

         Map next = (Map)var17;
         next.keySet().retainAll(live.keySet());
      }

      Map var18;
      if (changed != null) {
         int $i$a$_let_WeaponSnapshotPublisher$changedSnapshot$1 = 0;
         var18 = Collections.unmodifiableMap((Map)changed);
      } else {
         var18 = null;
      }

      return var18;
   }
}
