package com.atsuishio.superbwarfare.client.sound;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundChannel;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public interface VehicleLoopSoundProvider {
   void tickLoop(@NotNull VehicleEntity var1, @NotNull VehicleLoopSoundChannel var2, @NotNull ResourceLocation var3);
}
