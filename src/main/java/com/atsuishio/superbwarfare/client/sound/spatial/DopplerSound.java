package com.atsuishio.superbwarfare.client.sound.spatial;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public interface DopplerSound {
   @Nullable
   Vec3 dopplerVelocity();
}
