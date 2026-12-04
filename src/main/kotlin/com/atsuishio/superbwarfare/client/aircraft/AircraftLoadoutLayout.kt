package com.atsuishio.superbwarfare.client.aircraft

import java.util.ArrayList

internal object AircraftLoadoutLayout {
   public const val BUTTON_WIDTH: Int = 20
   public const val BUTTON_HEIGHT: Int = 14
   public const val HOTBAR_CLEARANCE: Int = 48

   public fun place(
      anchors: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutLayout.Anchor>,
      width: Int,
      height: Int,
      bayRows: Int,
      bottomClearance: Int = 48,
      leftClearance: Int = 2
   ): List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutLayout.Placement> {
      val left: Int = RangesKt.coerceIn(leftClearance, 2, RangesKt.coerceAtLeast(width - 20 - 2, 2))
      val right: Int = RangesKt.coerceAtLeast(width - 20 - 2, left)
      val bottom: Int = RangesKt.coerceAtLeast(height - bottomClearance - 14 - bayRows * 23, 52)
      val assigned: ArrayList = ArrayList()

      for (AircraftLoadoutLayout.Anchor anchor : CollectionsKt.sortedWith(anchors, new AircraftLoadoutLayout$place$$inlined$sortedBy$1())) {
         val var38: Pair = TuplesKt.to(RangesKt.coerceIn(var37.getX() - 10, left, right), RangesKt.coerceIn(var37.getY() + 12, 52, bottom))
         var var10000: java.util.Collection = CollectionsKt.listOf(var38)
         val position: java.lang.Iterable = RangesKt.step((IntRange(52, bottom)) as IntProgression, 18) as java.lang.Iterable
         val `$i$f$minByOrNull`: java.util.Collection = ArrayList()
         var `minElem$iv`: Any = position.iterator()

         while (minElem$iv.hasNext()) {
            val `e$iv`: Int = (`minElem$iv` as IntIterator).nextInt()
            val var26: java.lang.Iterable = RangesKt.step((IntRange(left, right)) as IntProgression, 24) as java.lang.Iterable
            val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var26, 10))
            val `$i$f$none`: java.util.Iterator = var26.iterator()

            while ($i$f$none.hasNext()) {
               `destination$iv$ivx`.add(TuplesKt.to((`$i$f$none` as IntIterator).nextInt(), `e$iv`))
            }

            CollectionsKt.addAll(`$i$f$minByOrNull`, `destination$iv$ivx` as java.util.List)
         }

         val `$this$minByOrNull$iv`: java.lang.Iterable = CollectionsKt.plus(var10000, `$i$f$minByOrNull` as java.util.List)
         val `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filter$iv) {
            val y: Int = ((var53 as Pair).component1() as java.lang.Number).intValue()
            val var63: Int = ((var53 as Pair).component2() as java.lang.Number).intValue()
            val var64: java.lang.Iterable = assigned
            var var68: Boolean
            if (assigned is java.util.Collection && (assigned as java.util.Collection).isEmpty()) {
               var68 = true
            } else {
               val var66: java.util.Iterator = var64.iterator()

               while (true) {
                  if (!var66.hasNext()) {
                     var68 = true
                     break
                  }

                  val it: AircraftLoadoutLayout.Placement = var66.next() as AircraftLoadoutLayout.Placement
                  if (y < it.getX() + 20 + 3 && y + 20 + 3 > it.getX() && var63 < it.getY() + 14 + 3 && var63 + 14 + 3 > it.getY()) {
                     var68 = false
                     break
                  }
               }
            }

            if (var68) {
               `destination$iv$ivx`.add(var53)
            }
         }

         val var43: java.util.Iterator = (`destination$iv$ivx` as java.util.List).iterator()
         if (!var43.hasNext()) {
            var10000 = null
         } else {
            `minElem$iv` = var43.next()
            if (!var43.hasNext()) {
               var10000 = (java.util.Collection)`minElem$iv`
            } else {
               var var48: Double = Math.pow(
                     (double)(((`minElem$iv` as Pair).component1() as java.lang.Number).intValue() - (var38.getFirst() as java.lang.Number).intValue()),
                     2.toDouble()
                  )
                  + Math.pow(
                     (double)(((`minElem$iv` as Pair).component2() as java.lang.Number).intValue() - (var38.getSecond() as java.lang.Number).intValue()),
                     2.toDouble()
                  )

               do {
                  val var52: Any = var43.next()
                  val var56: Double = Math.pow(
                        (double)(((var52 as Pair).component1() as java.lang.Number).intValue() - (var38.getFirst() as java.lang.Number).intValue()), 2.toDouble()
                     )
                     + Math.pow(
                        (double)(((var52 as Pair).component2() as java.lang.Number).intValue() - (var38.getSecond() as java.lang.Number).intValue()), 2.toDouble()
                     )
                  if (java.lang.Double.compare(var48, var56) > 0) {
                     `minElem$iv` = var52
                     var48 = var56
                  }
               } while (iterator$iv.hasNext())

               var10000 = (java.util.Collection)`minElem$iv`
            }
         }

         var var70: Pair = var10000 as Pair
         if (var10000 as Pair == null) {
            var70 = var38
         }

         assigned.add(
            AircraftLoadoutLayout.Placement(var37, (var70.getFirst() as java.lang.Number).intValue(), (var70.getSecond() as java.lang.Number).intValue())
         )
      }

      return assigned
   }

   public data class Anchor(id: String, name: String, x: Int, y: Int) {
      public final val id: String
      public final val name: String
      public final val x: Int
      public final val y: Int

      init {
         this.id = id
         this.name = name
         this.x = x
         this.y = y
      }

      public operator fun component1(): String {
         return this.id
      }

      public operator fun component2(): String {
         return this.name
      }

      public operator fun component3(): Int {
         return this.x
      }

      public operator fun component4(): Int {
         return this.y
      }

      public fun copy(id: String = this.id, name: String = this.name, x: Int = this.x, y: Int = this.y): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutLayout.Anchor {
         return AircraftLoadoutLayout.Anchor(id, name, x, y)
      }

      public override fun toString(): String {
         return "Anchor(id=${this.id}, name=${this.name}, x=${this.x}, y=${this.y})"
      }

      public override fun hashCode(): Int {
         return ((this.id.hashCode() * 31 + this.name.hashCode()) * 31 + Integer.hashCode(this.x)) * 31 + Integer.hashCode(this.y)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutLayout.Anchor) {
            return false
         } else {
            val var2: AircraftLoadoutLayout.Anchor = other as AircraftLoadoutLayout.Anchor
            if (!(this.id == (other as AircraftLoadoutLayout.Anchor).id)) {
               return false
            } else if (!(this.name == var2.name)) {
               return false
            } else if (this.x != var2.x) {
               return false
            } else {
               return this.y == var2.y
            }
         }
      }
   }

   public data class Placement(anchor: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutLayout.Anchor, x: Int, y: Int) {
      public final val anchor: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutLayout.Anchor
      public final val x: Int
      public final val y: Int

      init {
         this.anchor = anchor
         this.x = x
         this.y = y
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutLayout.Anchor {
         return this.anchor
      }

      public operator fun component2(): Int {
         return this.x
      }

      public operator fun component3(): Int {
         return this.y
      }

      public fun copy(anchor: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutLayout.Anchor = this.anchor, x: Int = this.x, y: Int = this.y): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutLayout.Placement {
         return AircraftLoadoutLayout.Placement(anchor, x, y)
      }

      public override fun toString(): String {
         return "Placement(anchor=${this.anchor}, x=${this.x}, y=${this.y})"
      }

      public override fun hashCode(): Int {
         return (this.anchor.hashCode() * 31 + Integer.hashCode(this.x)) * 31 + Integer.hashCode(this.y)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutLayout.Placement) {
            return false
         } else {
            val var2: AircraftLoadoutLayout.Placement = other as AircraftLoadoutLayout.Placement
            if (!(this.anchor == (other as AircraftLoadoutLayout.Placement).anchor)) {
               return false
            } else if (this.x != var2.x) {
               return false
            } else {
               return this.y == var2.y
            }
         }
      }
   }
}
