package com.atsuishio.superbwarfare.client.animation.entity;

import com.atsuishio.superbwarfare.entity.projectile.Ptkm1rEntity;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.maydaymemory.mae.basic.Pose;
import com.maydaymemory.mae.control.statemachine.AnimationStateMachine;
import com.maydaymemory.mae.control.statemachine.IAnimationState;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public final class Ptkm1rAnimationInstance {
   @NotNull
   private final BasicEntityContext<Ptkm1rEntity> context;
   @NotNull
   private final AnimationStateMachine<BasicEntityContext<Ptkm1rEntity>> stateMachine;

   public Ptkm1rAnimationInstance(@NotNull Ptkm1rEntity entity) {
      super();
      Intrinsics.checkNotNullParameter(entity, "entity");
      this.context = new BasicEntityContext<>(entity, (ResourceLocation)BedrockModelLoader.INSTANCE.getPTKM_1R_MA().getSecond());
      this.stateMachine = new AnimationStateMachine(
         (IAnimationState)Ptkm1rStates.INSTANCE.getINIT(), this.context, Ptkm1rAnimationInstance::stateMachine$lambda$0
      );
   }

   @NotNull
   public final BasicEntityContext<Ptkm1rEntity> getContext() {
      return this.context;
   }

   public final void tick() {
      this.stateMachine.tick();
      this.context.tick();
   }

   @NotNull
   public final Pose getPose() {
      Pose var10000 = this.stateMachine.getPose();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPose(...)");
      return var10000;
   }

   private static final long stateMachine$lambda$0() {
      return System.nanoTime();
   }
}
