package com.atsuishio.superbwarfare.entity.vehicle.base

import java.util.Collections
import java.util.Map.Entry

internal object WeaponSnapshotPublisher {
   public fun <T> changedSnapshot(live: Map<String, T>, published: Map<String, T>, copy: (T) -> T): Map<String, T>? {
      var changed: Any = null

      for (Entry var6 : live.entrySet()) {
         val p0: java.lang.String = var6.getKey() as java.lang.String
         val var8: Any = var6.getValue()
         if (!(var8 == published.get(p0))) {
            var var10000: Any = changed
            if (changed == null) {
               val var10: java.util.Map = MapsKt.toMutableMap(published)
               changed = var10
               var10000 = var10
            }

            var10000.put(p0, copy.invoke(var8))
         }
      }

      if (!(published.keySet() == live.keySet())) {
         var var17: Any = changed
         if (changed == null) {
            val var14: java.util.Map = MapsKt.toMutableMap(published)
            changed = var14
            var17 = var14
         }

         var17.keySet().retainAll(live.keySet())
      }

      return if (changed != null) Collections.unmodifiableMap((java.util.Map)changed) else null
   }
}
