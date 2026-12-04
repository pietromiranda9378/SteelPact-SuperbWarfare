package com.atsuishio.superbwarfare.client.input

import kotlin.enums.EnumEntries

public class VehicleWeaponSelectionGesture {
   private final var startedAt: Long?
   private final var completed: Boolean
   private final var binding: Any = Unit.INSTANCE

   public fun bind(identity: Any) {
      if (!(this.binding == identity)) {
         this.cancel()
         this.binding = identity
      }
   }

   public fun press(nowNanos: Long) {
      if (this.startedAt == null) {
         this.startedAt = nowNanos
         this.completed = false
      }
   }

   public fun advance(nowNanos: Long): com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionGesture.Action {
      if (this.startedAt != null) {
         val start: Long = this.startedAt
         if (nowNanos - start < 0L) {
            this.cancel()
            return VehicleWeaponSelectionGesture.Action.NONE
         } else if (!this.completed && nowNanos - start >= 400000000L) {
            this.completed = true
            return VehicleWeaponSelectionGesture.Action.CYCLE_SECONDARY
         } else {
            return VehicleWeaponSelectionGesture.Action.NONE
         }
      } else {
         return VehicleWeaponSelectionGesture.Action.NONE
      }
   }

   public fun release(nowNanos: Long): com.atsuishio.superbwarfare.client.input.VehicleWeaponSelectionGesture.Action {
      if (this.startedAt == null) {
         return VehicleWeaponSelectionGesture.Action.NONE
      } else {
         val thresholdAction: VehicleWeaponSelectionGesture.Action = this.advance(nowNanos)
         val result: VehicleWeaponSelectionGesture.Action = if (thresholdAction != VehicleWeaponSelectionGesture.Action.NONE)
            thresholdAction
            else
            (
               if (this.startedAt != null && !this.completed)
                  VehicleWeaponSelectionGesture.Action.SELECT_PRIMARY_TWO
                  else
                  VehicleWeaponSelectionGesture.Action.NONE
            )
         this.cancel()
         return result
      }
   }

   public fun progress(nowNanos: Long): Float? {
      return if (this.startedAt != null) RangesKt.coerceIn.toFloat()((double)(nowNanos - this.startedAt.longValue()) / 400000000L.toDouble(), 0.0, 1.0) else null
   }

   public fun cancel() {
      this.startedAt = null
      this.completed = false
   }

   public enum class Action {
      NONE,
      SELECT_PRIMARY_TWO,
      CYCLE_SECONDARY
      @JvmStatic
      fun getEntries(): EnumEntries<VehicleWeaponSelectionGesture.Action> {
         return $ENTRIES;
      }
   }

      public companion object {
      public const val HOLD_MILLIS: Long
      public const val FEEDBACK_DELAY_MILLIS: Long
      public const val HOLD_NANOS: Long
      public const val FEEDBACK_DELAY_NANOS: Long
      private const val FEEDBACK_START_PROGRESS: Float

      public fun feedbackProgress(fullHoldProgress: Float?): Float? {
         if (fullHoldProgress != null) {
            val it: Float = fullHoldProgress.floatValue()
            val var10000: java.lang.Float = if (!java.lang.Float.isInfinite(it) && !java.lang.Float.isNaN(it) && it >= 0.25F) fullHoldProgress else null
            if (var10000 != null) {
               return RangesKt.coerceIn((var10000 - 0.25F) / 0.75F, 0.0F, 1.0F)
            }
         }

         return null
      }
   }
}
