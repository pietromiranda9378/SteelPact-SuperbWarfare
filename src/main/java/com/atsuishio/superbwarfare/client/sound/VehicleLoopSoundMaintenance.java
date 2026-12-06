package com.atsuishio.superbwarfare.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public interface VehicleLoopSoundMaintenance {
   void tick(@NotNull Minecraft var1);
}
