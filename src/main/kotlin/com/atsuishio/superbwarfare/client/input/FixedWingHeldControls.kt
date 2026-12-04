package com.atsuishio.superbwarfare.client.input

import java.util.LinkedHashMap
import java.util.Map.Entry
import kotlin.jvm.functions.Function1

public class FixedWingHeldControls<K> {
   private final val pressed: LinkedHashMap<Int, Any> = LinkedHashMap(5)
   private final var center: Any?

   public fun press(slot: Int, key: Any): Boolean {
      if (0 <= slot && slot < 5 && !this.pressed.containsKey(slot)) {
         this.pressed.put(slot, (K)key)
         if (slot == 4) {
            this.center = (K)key
         }

         return true
      } else {
         return false
      }
   }

   public fun release(key: Any) {
      this.pressed.entrySet().removeIf(FixedWingHeldControls::release$lambda$1)
   }

   public fun retain(slot: Int, expected: Any) {
      if (!(this.pressed.get(slot) == expected)) {
         this.pressed.remove(slot)
      }

      if (slot == 4 && this.center != null && !(this.center == expected)) {
         this.center = null
      }
   }

   public fun clear() {
      this.pressed.clear()
      this.center = null
   }

   public fun mask(): Int {
      val `$this$fold$iv`: java.lang.Iterable = (IntRange(0, 3)) as java.lang.Iterable
      var `accumulator$iv`: Int = 0
      val var5: java.util.Iterator = `$this$fold$iv`.iterator()

      while (var5.hasNext()) {
         val `element$iv`: Int = (var5 as IntIterator).nextInt()
         `accumulator$iv` = if (this.pressed.containsKey(`element$iv`)) `accumulator$iv` or 1 shl `element$iv` else `accumulator$iv`
      }

      return `accumulator$iv`
   }

   public fun takeCenter(): Boolean {
      val var1: Boolean = this.center != null
      this.center = null
      return var1
   }

   @JvmStatic
   fun `release$lambda$0`(`$key`: Any, it: Entry): Boolean {
      return it.getValue() == `$key`
   }

   @JvmStatic
   fun `release$lambda$1`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }
}
