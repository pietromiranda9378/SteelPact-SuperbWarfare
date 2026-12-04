package com.atsuishio.superbwarfare.client.animation.entity;

import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class DPSGeneratorContext extends BasicEntityContext<DPSGeneratorEntity> {
   public DPSGeneratorContext(@NotNull DPSGeneratorEntity entity) {
      super((Entity)entity, (ResourceLocation)BedrockModelLoader.INSTANCE.getDPS_GENERATOR_MA().getSecond());
      Intrinsics.checkNotNullParameter(entity, "entity");
   }

   public final boolean isDown() {
      return this.getEntity().getDownTime() > 0;
   }
}
