package com.atsuishio.superbwarfare.client.input;

import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponSelectionGesture {
   @NotNull
   public static final VehicleWeaponSelectionGesture.Companion Companion = new VehicleWeaponSelectionGesture.Companion(null);
   @Nullable
   private Long startedAt;
   private boolean completed;
   @NotNull
   private Object binding = Unit.INSTANCE;
   public static final long HOLD_MILLIS = 400L;
   public static final long FEEDBACK_DELAY_MILLIS = 100L;
   public static final long HOLD_NANOS = 400000000L;
   public static final long FEEDBACK_DELAY_NANOS = 100000000L;
   private static final float FEEDBACK_START_PROGRESS = 0.25F;

   public final void bind(@NotNull Object identity) {
      Intrinsics.checkNotNullParameter(identity, "identity");
      if (!Intrinsics.areEqual(this.binding, identity)) {
         this.cancel();
         this.binding = identity;
      }
   }

   public final void press(long nowNanos) {
      if (this.startedAt == null) {
         this.startedAt = nowNanos;
         this.completed = false;
      }
   }

   @NotNull
   public final VehicleWeaponSelectionGesture.Action advance(long nowNanos) {
      if (this.startedAt != null) {
         long start = this.startedAt;
         if (nowNanos - start < 0L) {
            this.cancel();
            return VehicleWeaponSelectionGesture.Action.NONE;
         } else if (!this.completed && nowNanos - start >= 400000000L) {
            this.completed = true;
            return VehicleWeaponSelectionGesture.Action.CYCLE_SECONDARY;
         } else {
            return VehicleWeaponSelectionGesture.Action.NONE;
         }
      } else {
         return VehicleWeaponSelectionGesture.Action.NONE;
      }
   }

   @NotNull
   public final VehicleWeaponSelectionGesture.Action release(long nowNanos) {
      if (this.startedAt == null) {
         return VehicleWeaponSelectionGesture.Action.NONE;
      } else {
         VehicleWeaponSelectionGesture.Action thresholdAction = this.advance(nowNanos);
         VehicleWeaponSelectionGesture.Action result = thresholdAction != VehicleWeaponSelectionGesture.Action.NONE
            ? thresholdAction
            : (this.startedAt != null && !this.completed ? VehicleWeaponSelectionGesture.Action.SELECT_PRIMARY_TWO : VehicleWeaponSelectionGesture.Action.NONE);
         this.cancel();
         return result;
      }
   }

   @Nullable
   public final Float progress(long nowNanos) {
      Float var10000;
      if (this.startedAt != null) {
         long it = this.startedAt.longValue();
         int $i$a$_let_VehicleWeaponSelectionGesture$progress$1 = 0;
         var10000 = (float)RangesKt.coerceIn((double)(nowNanos - it) / 400000000L, 0.0, 1.0);
      } else {
         var10000 = null;
      }

      return var10000;
   }

   public final void cancel() {
      this.startedAt = null;
      this.completed = false;
   }

   @JvmStatic
   @Nullable
   public static final Float feedbackProgress(@Nullable Float fullHoldProgress) {
      return Companion.feedbackProgress(fullHoldProgress);
   }

      public static enum Action {
      NONE,
      SELECT_PRIMARY_TWO,
      CYCLE_SECONDARY;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<VehicleWeaponSelectionGesture.Action> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final VehicleWeaponSelectionGesture.Action[] $values() {
         return new VehicleWeaponSelectionGesture.Action[]{NONE, SELECT_PRIMARY_TWO, CYCLE_SECONDARY};
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @Nullable
      public final Float feedbackProgress(@Nullable Float fullHoldProgress) {
         if (fullHoldProgress != null) {
            float it = fullHoldProgress.floatValue();
            int $i$a$_takeIf_VehicleWeaponSelectionGesture$Companion$feedbackProgress$progress$1 = 0;
            Float var10000 = !Float.isInfinite(it) && !Float.isNaN(it) && it >= 0.25F ? fullHoldProgress : null;
            if (var10000 != null) {
               float progress = var10000;
               return RangesKt.coerceIn((progress - 0.25F) / 0.75F, 0.0F, 1.0F);
            }
         }

         return null;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
