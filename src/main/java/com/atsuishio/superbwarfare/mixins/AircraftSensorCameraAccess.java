package com.atsuishio.superbwarfare.mixins;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Camera.class)
public interface AircraftSensorCameraAccess {
   @Accessor("initialized")
   void sbw$setSensorInitialized(boolean var1);

   @Accessor("level")
   void sbw$setSensorLevel(BlockGetter var1);

   @Accessor("entity")
   void sbw$setSensorEntity(Entity var1);

   @Accessor("detached")
   void sbw$setSensorDetached(boolean var1);

   @Invoker("setRotation")
   void sbw$setSensorRotation(float var1, float var2);

   @Invoker("setPosition")
   void sbw$setSensorPosition(double var1, double var3, double var5);
}
