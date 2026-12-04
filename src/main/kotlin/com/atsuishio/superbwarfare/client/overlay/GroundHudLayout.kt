package com.atsuishio.superbwarfare.client.overlay

public data class GroundHudLayout(val width: Int, val height: Int, val systemCount: Int) {
   public final val width: Int
   public final val height: Int
   public final val systemCount: Int
   public final val slotWidth: Int
   public final val slotHeight: Int
   public final val panelRight: Int
   public final val shellWidth: Int
   public final val perRow: Int
   public final val rows: Int
   public final val firstRowTop: Int
   public final val amberLineY: Int
   public final val shellCenterX: Int

   init {
      this.width = width
      this.height = height
      this.systemCount = systemCount
      this.slotWidth = 40
      this.slotHeight = 38
      this.panelRight = this.width - 12
      this.shellWidth = RangesKt.coerceIn(this.width - 136, 64, 220)
      this.perRow = RangesKt.coerceIn((this.shellWidth + 4) / 44, 1, 6)
      this.rows = (RangesKt.coerceAtLeast(this.systemCount, 1) + this.perRow - 1) / this.perRow
      this.firstRowTop = this.height - 58 - (this.rows - 1) * 76
      this.amberLineY = this.firstRowTop - 47
      this.shellCenterX = this.panelRight - this.shellWidth / 2
   }

   public fun slotLeft(index: Int): Int {
      return this.panelRight - Math.min(this.perRow, this.systemCount - index / this.perRow * this.perRow) * 44 + 4 + index % this.perRow * 44
   }

   public fun slotTop(index: Int): Int {
      return this.firstRowTop + index / this.perRow * 76
   }

   public operator fun component1(): Int {
      return this.width
   }

   public operator fun component2(): Int {
      return this.height
   }

   public operator fun component3(): Int {
      return this.systemCount
   }

   public fun copy(width: Int = this.width, height: Int = this.height, systemCount: Int = this.systemCount): GroundHudLayout {
      return GroundHudLayout(width, height, systemCount)
   }

   public override fun toString(): String {
      return "GroundHudLayout(width=${this.width}, height=${this.height}, systemCount=${this.systemCount})"
   }

   public override fun hashCode(): Int {
      return (Integer.hashCode(this.width) * 31 + Integer.hashCode(this.height)) * 31 + Integer.hashCode(this.systemCount)
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is GroundHudLayout) {
         return false
      } else {
         val var2: GroundHudLayout = other as GroundHudLayout
         if (this.width != (other as GroundHudLayout).width) {
            return false
         } else if (this.height != var2.height) {
            return false
         } else {
            return this.systemCount == var2.systemCount
         }
      }
   }

   public companion object {
      public fun passengerRowY(height: Int, reverseIndex: Int): Int {
         return height - 82 - RangesKt.coerceIn((int)(height.toFloat() * 0.18F), 52, 84) - reverseIndex * 12
      }

      public fun alertLeft(height: Int, passengerCount: Int, top: Int, bottom: Int, fontHeight: Int): Int {
         if (passengerCount == 0) {
            return 12
         } else {
            return if (top < this.passengerRowY(height, 0) + fontHeight && bottom > this.passengerRowY(height, passengerCount - 1)) 124 else 12
         }
      }
   }
}
