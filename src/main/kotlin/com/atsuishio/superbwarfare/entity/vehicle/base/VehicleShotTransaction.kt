package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.weapon.ShotRejectionReason
import com.atsuishio.superbwarfare.api.weapon.ShotResult

internal object VehicleShotTransaction {
   public inline fun <Context : Any> execute(
      weaponName: String?,
      wrecked: Boolean,
      serverAuthority: Boolean,
      allowsFire: () -> Boolean,
      resolve: () -> Context?,
      shoot: (Context) -> ShotResult,
      accepted: (Context) -> Unit
   ): ShotResult {
      if (wrecked) {
         return ShotResult.Companion.rejected(ShotRejectionReason.WRECKED, weaponName)
      } else if (!serverAuthority) {
         return ShotResult.Companion.rejected(ShotRejectionReason.NOT_SERVER_AUTHORITY, weaponName)
      } else if (!allowsFire.invoke() as java.lang.Boolean) {
         return ShotResult.Companion.rejected(ShotRejectionReason.ACTION_BLOCKED, weaponName)
      } else {
         val var10000: Any = resolve.invoke()
         if (var10000 == null) {
            return ShotResult.Companion.rejected(ShotRejectionReason.NO_WEAPON, weaponName)
         } else {
            val result: ShotResult = shoot.invoke(var10000) as ShotResult
            if (result.isAccepted()) {
               accepted.invoke(var10000)
            }

            return result
         }
      }
   }
}
