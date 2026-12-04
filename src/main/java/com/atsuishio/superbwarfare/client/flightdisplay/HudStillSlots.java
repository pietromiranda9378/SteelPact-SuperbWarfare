package com.atsuishio.superbwarfare.client.flightdisplay;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HudStillSlots<K, V> {
   private final int capacity;
   @NotNull
   private final Function2<K, Integer, V> create;
   @NotNull
   private final Function1<V, Unit> dispose;
   @NotNull
   private final Map<Integer, HudStillSlots.Entry<K, V>> slots;
   private boolean preparing;
   private long clock;

   public HudStillSlots(int capacity, @NotNull Function2<? super K, ? super Integer, ? extends V> create, @NotNull Function1<? super V, Unit> dispose) {
      super();
      Intrinsics.checkNotNullParameter(create, "create");
      Intrinsics.checkNotNullParameter(dispose, "dispose");
      this.capacity = capacity;
      this.create = (Function2<K,Integer,V>)(Object)(Function2<K,Integer,V>)(Object)(create);
      this.dispose = (Function1<V,Unit>)(Object)(Function1<V,Unit>)(Object)(dispose);
      this.slots = new LinkedHashMap<>();
      if (this.capacity <= 0) {
         String var4 = "Failed requirement.";
         throw new IllegalArgumentException(var4.toString());
      }
   }

   public final void beginFrame() {
      if (this.preparing) {
         String var7 = "Check failed.";
         throw new IllegalStateException(var7.toString());
      } else {
         this.preparing = true;
         Iterable $this$forEach$iv = this.slots.values();
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            HudStillSlots.Entry it = (HudStillSlots.Entry)element$iv;
            int $i$a$_forEach_HudStillSlots$beginFrame$1 = 0;
            it.setLeased(false);
         }
      }
   }

   public final void endPreparation() {
      this.preparing = false;
   }

   @Nullable
   public final V lease(@NotNull K key) {
      Intrinsics.checkNotNullParameter(key, "key");
      Iterable $this$firstOrNull$iv = this.slots.values();
      int $i$f$firstOrNull = 0;
      Iterator var4 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (var4.hasNext()) {
            Object element$iv = var4.next();
            HudStillSlots.Entry it = (HudStillSlots.Entry)element$iv;
            int $i$a$_firstOrNull_HudStillSlots$lease$1 = 0;
            if (it.getKey() != key) {
               continue;
            }

            var10000 = element$iv;
            break;
         }

         var10000 = null;
         break;
      }

      var10000 = (HudStillSlots.Entry)var10000;
      if ((HudStillSlots.Entry)var10000 != null) {
         HudStillSlots.Entry it = (HudStillSlots.Entry)var10000;
         int $i$a$_let_HudStillSlots$lease$2 = 0;
         it.setLeased(true);
         this.clock++;
         it.setUsed(this.clock);
         var10000 = it.getValue();
      } else {
         var10000 = null;
      }

      return (V)var10000;
   }

   @Nullable
   public final V prepare(@NotNull K key) {
      Intrinsics.checkNotNullParameter(key, "key");
      if (!this.preparing) {
         int $i$a$_check_HudStillSlots$prepare$1 = 0;
         String var19 = "HUD target mutation outside frame preparation";
         throw new IllegalStateException(var19.toString());
      } else {
         Object slot = this.lease((K)key);
         if (slot != null) {
            int $i$a$_let_HudStillSlots$prepare$2 = 0;
            return (V)slot;
         } else {
            Iterable $this$firstOrNull$iv = (Iterable)RangesKt.until(0, this.capacity);
            int $i$f$firstOrNull = 0;
            Iterator var6 = $this$firstOrNull$iv.iterator();

            Object var10000;
            while (true) {
               if (var6.hasNext()) {
                  Object element$iv = var6.next();
                  int it = ((Number)element$iv).intValue();
                  int $i$a$_firstOrNull_HudStillSlots$prepare$slot$1 = 0;
                  Integer minValue$iv = it;
                  if (this.slots.containsKey(minValue$iv)) {
                     continue;
                  }

                  var10000 = (Integer)element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            var10000 = var10000;
            int var40;
            if (var10000 != null) {
               var40 = ((Number)var10000).intValue();
            } else {
               Iterable $this$filter$iv = this.slots.entrySet();
               int $i$f$filter = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$filterTo = 0;

               for (Object element$iv$iv : $this$filter$iv) {
                  Map.Entry it = (Map.Entry)element$iv$iv;
                  int $i$a$_filter_HudStillSlots$prepare$slot$2 = 0;
                  if (!((HudStillSlots.Entry)it.getValue()).getLeased()) {
                     destination$iv$iv.add(element$iv$iv);
                  }
               }

               var $this$minByOrNull$iv = (Iterable & List)destination$iv$iv;
               $i$f$filter = 0;
               Iterator iterator$iv = $this$minByOrNull$iv.iterator();
               Object var41;
               if (!iterator$iv.hasNext()) {
                  var41 = null;
               } else {
                  Object _acc$iv = iterator$iv.next();
                  if (!iterator$iv.hasNext()) {
                     var41 = _acc$iv;
                  } else {
                     Map.Entry it = (Map.Entry)_acc$iv;
                     int $i$a$_minByOrNull_HudStillSlots$prepare$slot$3 = 0;
                     long minValue$iv = ((HudStillSlots.Entry)it.getValue()).getUsed();

                     do {
                        Object e$iv = iterator$iv.next();
                        Map.Entry itx = (Map.Entry)e$iv;
                        int $i$a$_minByOrNull_HudStillSlots$prepare$slot$3x = 0;
                        long v$iv = ((HudStillSlots.Entry)itx.getValue()).getUsed();
                        if (minValue$iv > v$iv) {
                           _acc$iv = e$iv;
                           minValue$iv = v$iv;
                        }
                     } while (iterator$iv.hasNext());

                     var41 = _acc$iv;
                  }
               }

               Integer var42 = (Map.Entry)var41 != null ? (Integer)((Map.Entry)var41).getKey() : null;
               if (var42 == null) {
                  return null;
               }

               var40 = var42;
            }

            int slotx = var40;
            HudStillSlots.Entry var43 = this.slots.remove(slotx);
            if (var43 != null) {
               HudStillSlots.Entry it = var43;
               int $i$a$_let_HudStillSlots$prepare$3 = 0;
               this.dispose.invoke(it.getValue());
            }

            Object value = this.create.invoke(key, slotx);
            Integer var21 = slotx;
            Map var44 = this.slots;
            this.clock++;
            var44.put(var21, new HudStillSlots.Entry<>(key, value, this.clock, true));
            return (V)value;
         }
      }
   }

   public final void clear() {
      Iterable $this$map$iv = this.slots.values();
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         HudStillSlots.Entry it = (HudStillSlots.Entry)item$iv$iv;
         int $i$a$_map_HudStillSlots$clear$old$1 = 0;
         destination$iv$iv.add(it.getValue());
      }

      List old = (List)destination$iv$iv;
      this.slots.clear();
      this.preparing = false;
      this.clock = 0L;
      $this$map$iv = old;
      Function1 action$iv = this.dispose;
      int $i$f$forEach = 0;

      for (Object element$iv : $this$map$iv) {
         action$iv.invoke(element$iv);
      }
   }

   public final int getSize$superbwarfare() {
      return this.slots.size();
   }

      private static final class Entry<K, V> {
      private final K key;
      private final V value;
      private long used;
      private boolean leased;

      public Entry(K key, V value, long used, boolean leased) {
         this.key = (K)key;
         this.value = (V)value;
         this.used = used;
         this.leased = leased;
      }

      public final K getKey() {
         return this.key;
      }

      public final V getValue() {
         return this.value;
      }

      public final long getUsed() {
         return this.used;
      }

      public final void setUsed(long var1) {
         this.used = var1;
      }

      public final boolean getLeased() {
         return this.leased;
      }

      public final void setLeased(boolean var1) {
         this.leased = var1;
      }
   }
}
