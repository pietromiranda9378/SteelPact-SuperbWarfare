package com.atsuishio.superbwarfare.client.sound.spatial

import net.minecraft.world.phys.Vec3

public interface DopplerSound {
   public abstract fun dopplerVelocity(): Vec3? {
   }
}
