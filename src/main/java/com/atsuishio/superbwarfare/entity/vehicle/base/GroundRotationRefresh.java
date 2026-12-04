package com.atsuishio.superbwarfare.entity.vehicle.base;

import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GroundRotationRefresh {
   @NotNull
   public static final GroundRotationRefresh INSTANCE = new GroundRotationRefresh();
   public static final float JUMP_DEGREES = 10.0F;

   private GroundRotationRefresh() {
   }

   public final float angle(float wireDegrees, float preciseDegrees, boolean stationaryRefresh) {
      if (stationaryRefresh && !Float.isInfinite(wireDegrees) && !Float.isNaN(wireDegrees) && !Float.isInfinite(preciseDegrees) && !Float.isNaN(preciseDegrees)
         )
       {
         byte encoded = (byte)(preciseDegrees * 256.0F / 360.0F);
         float decoded = encoded * 360.0F / 256.0F;
         return Mth.wrapDegrees(decoded - wireDegrees) == 0.0F ? preciseDegrees : wireDegrees;
      } else {
         return wireDegrees;
      }
   }

   @Nullable
   public final Float refreshAngle(float currentDegrees, float wireDegrees, float preciseDegrees) {
      if (Float.isInfinite(wireDegrees) || Float.isNaN(wireDegrees)) {
         return null;
      } else if (Float.isInfinite(currentDegrees) || Float.isNaN(currentDegrees)) {
         return this.angle(wireDegrees, preciseDegrees, true);
      } else {
         return Math.abs(Mth.wrapDegrees(wireDegrees - currentDegrees)) >= 10.0F ? this.angle(wireDegrees, preciseDegrees, true) : null;
      }
   }
}
