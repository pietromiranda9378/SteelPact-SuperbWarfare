package com.atsuishio.superbwarfare.api.projectile;

import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class BallisticArrival {
   @NotNull
   public static final BallisticArrival INSTANCE = new BallisticArrival();

   private BallisticArrival() {
   }

   @JvmStatic
   public static final void arrived(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity.level().isClientSide && !entity.isRemoved()) {
         if (entity instanceof SmoothedBallisticProjectile) {
            ClientBallisticArrival.INSTANCE.arrived$superbwarfare(entity);
         }
      }
   }
}
