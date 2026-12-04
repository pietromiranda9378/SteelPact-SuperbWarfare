package com.atsuishio.superbwarfare.client.animation.entity;

import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class TargetContext extends BasicEntityContext<TargetEntity> {
   public TargetContext(@NotNull TargetEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      super((Entity)entity, (ResourceLocation)BedrockModelLoader.INSTANCE.getTARGET_MA().getSecond());
   }

   public final boolean isDown() {
      return this.getEntity().getDownTime() > 0;
   }
}
