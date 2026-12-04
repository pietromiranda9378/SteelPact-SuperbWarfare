package com.atsuishio.superbwarfare.entity.vehicle.base

import java.util.ArrayList

internal data class VehicleWeaponSlots(val primary: List<Int>, val secondary: List<Int>) {
   public final val primary: List<Int>
   public final val secondary: List<Int>

   init {
      this.primary = primary
      this.secondary = secondary
   }

   public fun select(valid: List<List<Int>>, seat: Int, primaryIndex: Int, secondaryIndex: Int?): VehicleWeaponSlots? {
      if (0 <= seat && seat < valid.size() && this.primary.size() == valid.size() && this.secondary.size() == valid.size()) {
         val ordered: java.util.List = valid.get(seat) as java.util.List
         if (ordered.contains(primaryIndex)) {
            if (secondaryIndex != null) {
               if (secondaryIndex == primaryIndex) {
                  return null
               }
            }

            if (secondaryIndex == null || ordered.contains(secondaryIndex)) {
               val s: java.util.List = CollectionsKt.toMutableList(this.primary)
               s.set(seat, primaryIndex)
               val it: java.util.List = CollectionsKt.toMutableList(this.secondary)
               it.set(seat, Integer.valueOf((secondaryIndex ?: -1).toInt()))
               return VehicleWeaponSlots(CollectionsKt.toList(s), CollectionsKt.toList(it))
            }
         }

         return null
      } else {
         return null
      }
   }

   public operator fun component1(): List<Int> {
      return this.primary
   }

   public operator fun component2(): List<Int> {
      return this.secondary
   }

   public fun copy(primary: List<Int> = this.primary, secondary: List<Int> = this.secondary): VehicleWeaponSlots {
      return VehicleWeaponSlots(primary, secondary)
   }

   public override fun toString(): String {
      return "VehicleWeaponSlots(primary=${this.primary}, secondary=${this.secondary})"
   }

   public override fun hashCode(): Int {
      return this.primary.hashCode() * 31 + this.secondary.hashCode()
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is VehicleWeaponSlots) {
         return false
      } else {
         val var2: VehicleWeaponSlots = other as VehicleWeaponSlots
         if (!(this.primary == (other as VehicleWeaponSlots).primary)) {
            return false
         } else {
            return this.secondary == var2.secondary
         }
      }
   }

      public companion object {
      public fun normalize(valid: List<List<Int>>, primary: List<Int>, secondary: List<Int>): VehicleWeaponSlots {
         val p: ArrayList = ArrayList(valid.size())
         val s: ArrayList = ArrayList(valid.size())
         val var6: java.util.Iterator = valid.iterator()
         var var7: Int = 0

         while (var6.hasNext()) {
            var seat: Int
            var ordered: java.util.List
            var var27: Int
            run label48@{
               seat = var7++
               ordered = var6.next() as java.util.List
               var var10000: Int = CollectionsKt.getOrNull(primary, seat) as Int
               if (var10000 != null) {
                  var10000 = if (ordered.contains(var10000.toInt())) var10000 else null
                  if (var10000 != null) {
                     var27 = var10000
                     return@label48
                  }
               }

               var10000 = CollectionsKt.firstOrNull(ordered) as Int
               var27 = (var10000 ?: -1).toInt()
            }

            var var32: Int
            run label74@{
               val selected: Int = var27
               p.add(var27)
               var28 = s
               var var10001: Int = CollectionsKt.getOrNull(secondary, seat) as Int
               if (var10001 != null) {
                  val var21: Int = var10001.toInt()
                  val var19: Boolean = ordered.contains(var21) && var21 != var27
                  var28 = s
                  var10001 = if (var19) var10001 else null
                  if ((if (var19) var10001 else null) != null) {
                     var32 = var10001
                     return@label74
                  }
               }

               val var14: java.util.Iterator = ordered.iterator()

               while (true) {
                  if (var14.hasNext()) {
                     val `element$iv`: Any = var14.next()
                     if ((`element$iv` as java.lang.Number).toInt() == selected) {
                        continue
                     }

                     var29 = `element$iv`
                     break
                  }

                  var29 = null
                  break
               }

               var32 = if (var29 as Int != null) var29 as Int else -1
            }

            var28.add(var32)
         }

         return VehicleWeaponSlots(CollectionsKt.toList(p), CollectionsKt.toList(s))
      }
   }
}
