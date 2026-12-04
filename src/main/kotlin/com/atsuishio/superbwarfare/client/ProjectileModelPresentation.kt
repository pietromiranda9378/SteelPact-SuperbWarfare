package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.world.phys.Vec3

internal object ProjectileModelPresentation {
   public fun hidden(sample: FlightRoundClientSample): Boolean {
      return sample.getStatus() === FlightRoundSampleStatus.WAITING || sample.getStatus() === FlightRoundSampleStatus.ENDED
   }

   public fun apply(stack: PoseStack, dispatcherPosition: Vec3, sample: FlightRoundClientSample): Boolean {
      if (sample.getStatus() === FlightRoundSampleStatus.UNOWNED) {
         return false
      } else {
         if (sample.getStatus() === FlightRoundSampleStatus.ACTIVE) {
            val offset: Vec3 = sample.getPosition().subtract(dispatcherPosition)
            stack.translate(offset.x, offset.y, offset.z)
         }

         return true
      }
   }
}
