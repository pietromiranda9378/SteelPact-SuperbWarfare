package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.entity.vehicle.base.PhysicalBoundsIndex;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileTargetIndex<T> {
   @NotNull
   private final LinkedHashMap<T, Long> order = new LinkedHashMap<>();
   @NotNull
   private final PhysicalBoundsIndex<T> physical = new PhysicalBoundsIndex<>();
   @NotNull
   private final LinkedHashSet<T> unpublished = new LinkedHashSet<>();
   private long serial;

   @NotNull
   public final LinkedHashMap<T, Long> getOrder$superbwarfare() {
      return this.order;
   }

   public final void add(@NotNull T target) {
      Intrinsics.checkNotNullParameter(target, "target");
      if (!this.order.containsKey(target)) {
         Map var2 = this.order;
         long var3 = (long)(this.serial++);
         Long var5 = var3;
         var2.put(target, var5);
         this.unpublished.add((T)target);
      }
   }

   public final void remove(@NotNull T target) {
      Intrinsics.checkNotNullParameter(target, "target");
      this.order.remove(target);
      this.unpublished.remove(target);
      this.physical.remove((T)target);
   }

   public final void publish(@NotNull T target, @Nullable AABB bounds) {
      Intrinsics.checkNotNullParameter(target, "target");
      this.unpublished.remove(target);
      if (bounds == null) {
         this.physical.remove((T)target);
      } else {
         this.physical.update((T)target, bounds);
      }
   }

   public final void invalidate(@NotNull T target) {
      Intrinsics.checkNotNullParameter(target, "target");
      this.physical.remove((T)target);
      this.unpublished.add((T)target);
   }

   @NotNull
   public final List<T> query(@NotNull AABB bounds, @NotNull Function1<? super T, Boolean> overlaps) {
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      Intrinsics.checkNotNullParameter(overlaps, "overlaps");
      List hits = this.physical.query(bounds);
      if (this.unpublished.isEmpty() && hits.size() <= 1) {
         return hits;
      } else {
         ArrayList selected = new ArrayList(hits);
         Iterator var10000 = this.unpublished.iterator();
         Intrinsics.checkNotNullExpressionValue(var10000, "iterator(...)");
         Iterator $this$sortBy$iv = var10000;

         while ($this$sortBy$iv.hasNext()) {
            var10000 = (Iterator)$this$sortBy$iv.next();
            Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
            Object target = var10000;
            if ((Boolean)((kotlin.jvm.functions.Function1)overlaps).invoke(target)) {
               selected.add(target);
            }
         }

         if (selected.size() > 1) {
            List $this$sortBy$ivx = selected;
            int $i$f$sortBy = 0;
            if ($this$sortBy$ivx.size() > 1) {
               CollectionsKt.sortWith($this$sortBy$ivx, java.util.Comparator.comparingLong(x -> ((Number)kotlin.collections.MapsKt.getValue((java.util.Map)this.order, x)).longValue()));
            }
         }

         return selected;
      }
   }

   public final boolean mayHave(@NotNull AABB bounds, @NotNull Function1<? super T, Boolean> overlaps) {
      Intrinsics.checkNotNullParameter(bounds, "bounds");
      Intrinsics.checkNotNullParameter(overlaps, "overlaps");
      if (this.physical.query(bounds).isEmpty()) {
         var $this$any$iv = this.unpublished;
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            Iterator var5 = $this$any$iv.iterator();

            while (true) {
               if (!var5.hasNext()) {
                  var10000 = false;
                  break;
               }

               Object element$iv = var5.next();
               if ((Boolean)((kotlin.jvm.functions.Function1)overlaps).invoke(element$iv)) {
                  var10000 = true;
                  break;
               }
            }
         }

         if (!var10000) {
            return false;
         }
      }

      return true;
   }
}
