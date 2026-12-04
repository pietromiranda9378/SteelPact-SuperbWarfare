package com.atsuishio.superbwarfare.client.sound

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundChannel
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import net.minecraft.resources.ResourceLocation
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public fun interface VehicleLoopSoundProvider {
   public abstract fun tickLoop(vehicle: VehicleEntity, channel: VehicleLoopSoundChannel, profileId: ResourceLocation) {
   }
}
