package com.atsuishio.superbwarfare.client.renderer.vehicle

import net.minecraft.core.BlockPos

internal object VehicleLightSampling {
   public fun skyLightOverride(probeY: Int, minBuildHeight: Int, maxBuildHeight: Int, hasSkyLight: Boolean): Int? {
      if (!this.requiresOverride(probeY, minBuildHeight, maxBuildHeight)) {
         return null
      } else {
         return if (probeY >= maxBuildHeight && hasSkyLight) 15 else 0
      }
   }

   public fun blockLightOverride(probeY: Int, minBuildHeight: Int, maxBuildHeight: Int, onFire: Boolean): Int? {
      if (!this.requiresOverride(probeY, minBuildHeight, maxBuildHeight)) {
         return null
      } else {
         return if (onFire) 15 else 0
      }
   }

   private fun requiresOverride(probeY: Int, minBuildHeight: Int, maxBuildHeight: Int): Boolean {
      if (minBuildHeight >= maxBuildHeight) {
         return false
      } else if (probeY >= minBuildHeight && probeY < maxBuildHeight) {
         return false
      } else {
         return BlockPos.getY(BlockPos.asLong(0, probeY, 0)) != probeY
      }
   }
}
