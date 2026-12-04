package com.atsuishio.superbwarfare.api.projectile;

import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public interface PresentedRound {
   @NotNull
   Vec3 position();

   void setPosition(@NotNull Vec3 var1);

   int getSteps();

   void setSteps(int var1);

   boolean getRemoved();

   void step();
}
