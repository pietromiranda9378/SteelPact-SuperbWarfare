package com.atsuishio.superbwarfare.client.renderer.vehicle;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleLightSampling {
   @NotNull
   public static final VehicleLightSampling INSTANCE = new VehicleLightSampling();

   private VehicleLightSampling() {
   }

   @Nullable
   public final Integer skyLightOverride(int probeY, int minBuildHeight, int maxBuildHeight, boolean hasSkyLight) {
      if (!this.requiresOverride(probeY, minBuildHeight, maxBuildHeight)) {
         return null;
      } else {
         return probeY >= maxBuildHeight && hasSkyLight ? 15 : 0;
      }
   }

   @Nullable
   public final Integer blockLightOverride(int probeY, int minBuildHeight, int maxBuildHeight, boolean onFire) {
      if (!this.requiresOverride(probeY, minBuildHeight, maxBuildHeight)) {
         return null;
      } else {
         return onFire ? 15 : 0;
      }
   }

   private final boolean requiresOverride(int probeY, int minBuildHeight, int maxBuildHeight) {
      if (minBuildHeight >= maxBuildHeight) {
         return false;
      } else {
         return probeY >= minBuildHeight && probeY < maxBuildHeight ? false : BlockPos.getY(BlockPos.asLong(0, probeY, 0)) != probeY;
      }
   }
}
