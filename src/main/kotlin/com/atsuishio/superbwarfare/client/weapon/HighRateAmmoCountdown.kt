package com.atsuishio.superbwarfare.client.weapon

internal class HighRateAmmoCountdown {
   private final var source: Any?
   private final var mode: Int = -1
   private final var ammoType: Int = -1
   private final var balance: Int = -1
   private final var displayed: Int = -1
   private final var previousFrame: Long = java.lang.Long.MIN_VALUE
   private final var interval: Long
   private final var nextDigit: Long

   public fun readFeed(id: Any, fireMode: Int, selectedAmmo: Int, raw: Int, now: Long, reset: Boolean, rateOnDebit: () -> Long): Int {
      val changed: Boolean = !(this.source == id) || this.mode != fireMode || this.ammoType != selectedAmmo
      this.source = id
      this.mode = fireMode
      this.ammoType = selectedAmmo
      return this.read(raw, now, changed || reset, rateOnDebit)
   }

   public fun read(raw: Int, now: Long, reset: Boolean, rateOnDebit: () -> Long): Int {
      val elapsed: Long = if (this.previousFrame == java.lang.Long.MIN_VALUE) java.lang.Long.MAX_VALUE else now - this.previousFrame
      this.previousFrame = now
      if (!reset
         && raw >= 0
         && raw != Integer.MAX_VALUE
         && this.balance != Integer.MAX_VALUE
         && this.balance >= 0
         && raw <= this.balance
         && 0L <= elapsed
         && elapsed < 500000001L) {
         if (raw < this.balance) {
            val due: Long = (rateOnDebit.invoke() as java.lang.Number).longValue()
            if (due <= 1800L) {
               return this.snap(raw, now)
            }

            this.interval = RangesKt.coerceAtLeast(60000000000L / due, 1L)
            if ((this.displayed.toLong() - raw) * this.interval > 1000000000L) {
               return this.snap(raw, now)
            }

            if (this.displayed == this.balance && this.nextDigit < now - elapsed) {
               this.nextDigit = now
            }

            this.balance = raw
         }

         if (this.displayed > raw && now >= this.nextDigit && elapsed > 0L) {
            val steps: Long = Math.min(
               1L + (now - this.nextDigit) / this.interval,
               Math.min(Math.max(1L, (elapsed + this.interval - 1L) / this.interval), (this.displayed - raw).toLong())
            )
            this.displayed -= steps.toInt()
            this.nextDigit = this.nextDigit + steps * this.interval
         }

         return this.displayed
      } else {
         return this.snap(raw, now)
      }
   }

   private fun snap(raw: Int, now: Long): Int {
      this.balance = raw
      this.displayed = raw
      this.nextDigit = now
      return raw
   }

   public companion object {
      public fun debitRate(logicalRpm: Long, unitsPerShot: Int): Long {
         return if (logicalRpm > 1800L) this.unitsPerMinute(logicalRpm, unitsPerShot) else 0L
      }

      public fun unitsPerMinute(logicalRpm: Long, unitsPerShot: Int): Long {
         return RangesKt.coerceAtMost(RangesKt.coerceAtLeast(logicalRpm, 0L) * RangesKt.coerceAtLeast(unitsPerShot, 0).toLong(), 60000000000L)
      }
   }
}
