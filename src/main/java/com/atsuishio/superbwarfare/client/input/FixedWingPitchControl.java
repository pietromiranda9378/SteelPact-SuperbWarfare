package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.config.client.PlaneControlConfig;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

public final class FixedWingPitchControl {
   @NotNull
   public static final FixedWingPitchControl INSTANCE = new FixedWingPitchControl();
   public static final boolean DEFAULT_INVERTED = false;

   private FixedWingPitchControl() {
   }

   @JvmStatic
   public static final boolean isInverted() {
      Object var10000 = PlaneControlConfig.INVERT_POINTING_PITCH.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Boolean)var10000;
   }

   @JvmStatic
   public static final void setAndSave(boolean inverted) {
      if (!Intrinsics.areEqual(PlaneControlConfig.INVERT_POINTING_PITCH.get(), inverted)) {
         PlaneControlConfig.INVERT_POINTING_PITCH.set(inverted);
         PlaneControlConfig.INVERT_POINTING_PITCH.save();
      }
   }

   @JvmStatic
   public static final double apply(double delta) {
      return isInverted() ? -delta : delta;
   }
}
