package com.atsuishio.superbwarfare.client.input;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class FixedWingHeldControls<K> {
   @NotNull
   private final LinkedHashMap<Integer, K> pressed = new LinkedHashMap<>(5);
   @Nullable
   private K center;

   public final boolean press(int slot, K key) {
      if ((0 <= slot ? slot < 5 : false) && !this.pressed.containsKey(slot)) {
         Integer var3 = slot;
         this.pressed.put(var3, (K)key);
         if (slot == 4) {
            this.center = (K)key;
         }

         return true;
      } else {
         return false;
      }
   }

   public final void release(K key) {
      this.pressed.entrySet().removeIf(_a0 -> FixedWingHeldControls.release$lambda$0(key, (Entry)_a0));
   }

   public final void retain(int slot, K expected) {
      if (!Intrinsics.areEqual(this.pressed.get(slot), expected)) {
         this.pressed.remove(slot);
      }

      if (slot == 4 && this.center != null && !Intrinsics.areEqual(this.center, expected)) {
         this.center = null;
      }
   }

   public final void clear() {
      this.pressed.clear();
      this.center = null;
   }

   public final int mask() {
      Iterable $this$fold$iv = (Iterable)(new IntRange(0, 3));
      int initial$iv = 0;
      int $i$f$fold = 0;
      int accumulator$iv = initial$iv;
      Iterator var5 = $this$fold$iv.iterator();

      while (var5.hasNext()) {
         int element$iv = ((IntIterator)var5).nextInt();
         int $i$a$_fold_FixedWingHeldControls$mask$1 = 0;
         accumulator$iv = this.pressed.containsKey(element$iv) ? accumulator$iv | 1 << element$iv : accumulator$iv;
      }

      return accumulator$iv;
   }

   public final boolean takeCenter() {
      boolean var1 = this.center != null;
      int $i$a$_also_FixedWingHeldControls$takeCenter$1 = 0;
      this.center = null;
      return var1;
   }

   private static final boolean release$lambda$0(Object $key, Entry it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return Intrinsics.areEqual(it.getValue(), $key);
   }

   private static final boolean release$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }
}
