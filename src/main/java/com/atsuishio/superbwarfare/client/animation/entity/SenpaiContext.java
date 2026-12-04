package com.atsuishio.superbwarfare.client.animation.entity;

import com.atsuishio.superbwarfare.entity.living.SenpaiEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class SenpaiContext extends BasicEntityContext<SenpaiEntity> {
   public SenpaiContext(@NotNull SenpaiEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      super((Entity)entity, (ResourceLocation)BedrockModelLoader.INSTANCE.getSENPAI_MA().getSecond());
   }

   public final boolean isRunner() {
      return this.getEntity().getRunner();
   }

   public final boolean isMoving() {
      Vec3 velocity = this.getEntity().getDeltaMovement();
      float avgVelocity = (float)(Math.abs(velocity.x) + Math.abs(velocity.z)) / 2.0F;
      return avgVelocity > 0.015F;
   }
}
