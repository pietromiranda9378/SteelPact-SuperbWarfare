package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.entity.ControllerBuilder;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;

public final class Yx100Entity extends GeoVehicleEntity {
   public Yx100Entity(@NotNull EntityType<Yx100Entity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> Yx100Entity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   @Override
   public void registerControllers(@NotNull ControllerRegistrar data) {
      Intrinsics.checkNotNullParameter(data, "data");
      GeoAnimatable $this$buildControllers$iv = (GeoAnimatable)this;
      int $i$f$buildControllers = 0;
      ControllerBuilder var4 = new ControllerBuilder<>($this$buildControllers$iv, data);
      int $i$a$_buildControllers_Yx100Entity$registerControllers$1 = 0;
      var4.add("cannon", 0, _animState -> Yx100Entity.registerControllers$lambda$4$lambda$1(this, var4, (AnimationState)_animState));
      var4.add("coax", 0, _animState -> Yx100Entity.registerControllers$lambda$4$lambda$2(this, var4, (AnimationState)_animState));
      var4.add("passengerWeaponStation", 0, _animState -> Yx100Entity.registerControllers$lambda$4$lambda$3(this, var4, (AnimationState)_animState));
   }

   @Override
   public int getTrackAnimationLength() {
      return 80;
   }

   @Override
   public float getTurretMaxHealth() {
      return 200.0F;
   }

   @Override
   public float getWheelMaxHealth() {
      return 200.0F;
   }

   @Override
   public float getEngineMaxHealth() {
      return 300.0F;
   }

   @Override
   public float getCustomTurretMinPitch() {
      return Mth.abs(this.getTurretYRot()) > 135.0F ? RangesKt.coerceAtMost((Mth.abs(this.getTurretYRot()) - 135) * 0.5F, 5.0F) : 0.0F;
   }

   private static final float getDamageModifier$lambda$0(Yx100Entity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.3F) * damage;
   }

   private static final PlayState registerControllers$lambda$4$lambda$1(
      Yx100Entity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(0, 0) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.yx_100.fire")
         : $this_buildControllers.thenLoop($this$invoke, "animation.yx_100.idle");
   }

   private static final PlayState registerControllers$lambda$4$lambda$2(
      Yx100Entity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(0, 1) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.yx_100.fire_coax")
         : $this_buildControllers.thenLoop($this$invoke, "animation.yx_100.idle_coax");
   }

   private static final PlayState registerControllers$lambda$4$lambda$3(
      Yx100Entity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(1, 0) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.yx_100.fire_weapon_station")
         : $this_buildControllers.thenLoop($this$invoke, "animation.yx_100.idle_weapon_station");
   }
}
