package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.entity.ControllerBuilder;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;

public final class SodayoPickUpHmgEntity extends GeoVehicleEntity {
   public SodayoPickUpHmgEntity(@NotNull EntityType<SodayoPickUpHmgEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> SodayoPickUpHmgEntity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.decoyInputDown()) {
         this.horn();
      }
   }

   @Override
   public void registerControllers(@NotNull ControllerRegistrar data) {
      Intrinsics.checkNotNullParameter(data, "data");
      GeoAnimatable $this$buildControllers$iv = (GeoAnimatable)this;
      int $i$f$buildControllers = 0;
      ControllerBuilder var4 = new ControllerBuilder<>($this$buildControllers$iv, data);
      int $i$a$_buildControllers_SodayoPickUpHmgEntity$registerControllers$1 = 0;
      var4.add("machineGun", 0, _animState -> SodayoPickUpHmgEntity.registerControllers$lambda$2$lambda$1(this, var4, (AnimationState)_animState));
   }

   private static final float getDamageModifier$lambda$0(SodayoPickUpHmgEntity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.25F) * damage;
   }

   private static final PlayState registerControllers$lambda$2$lambda$1(
      SodayoPickUpHmgEntity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(2, 0) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.hmg.fire")
         : $this_buildControllers.thenLoop($this$invoke, "animation.hmg.idle");
   }
}
