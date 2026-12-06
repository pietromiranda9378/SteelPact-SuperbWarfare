package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.entity.ControllerBuilder;
import com.atsuishio.superbwarfare.entity.vehicle.base.ArtilleryEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;

public final class Plz05Entity extends ArtilleryEntity {
   public Plz05Entity(@NotNull EntityType<Plz05Entity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> Plz05Entity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.getNthEntity(this.getTurretControllerIndex()) == null) {
         if (this.getDeltaMovement().horizontalDistanceSqr() > 0.007) {
            this.setShootVec(this.getViewVec(this, 1.0F).toVector3f());
            if (VectorToolKt.angleTo(VectorToolKt.toVec3(this.getShootVec()), this.getShootVec("Main", 1.0F)) < 0.1) {
               this.setLockTurret(true);
            }
         }
      } else {
         this.setLockTurret(false);
      }
   }

   @Override
   public void registerControllers(@NotNull ControllerRegistrar data) {
      Intrinsics.checkNotNullParameter(data, "data");
      GeoAnimatable $this$buildControllers$iv = (GeoAnimatable)this;
      int $i$f$buildControllers = 0;
      ControllerBuilder var4 = new ControllerBuilder<>($this$buildControllers$iv, data);
      int $i$a$_buildControllers_Plz05Entity$registerControllers$1 = 0;
      var4.add("shoot", 0, _animState -> Plz05Entity.registerControllers$lambda$3$lambda$1(this, var4, (AnimationState)_animState));
      var4.add("lockTurret", 10, _animState -> Plz05Entity.registerControllers$lambda$3$lambda$2(this, var4, (AnimationState)_animState));
   }

   @Override
   public boolean canBind() {
      return true;
   }

   private static final float getDamageModifier$lambda$0(Plz05Entity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.3F) * damage;
   }

   private static final PlayState registerControllers$lambda$3$lambda$1(
      Plz05Entity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(1, 0) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.plz_05.shoot")
         : $this_buildControllers.thenLoop($this$invoke, "animation.plz_05.idle");
   }

   private static final PlayState registerControllers$lambda$3$lambda$2(
      Plz05Entity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getLockTurret()
         ? $this_buildControllers.thenPlay($this$invoke, "animation.plz_05.lock_turret")
         : $this_buildControllers.thenLoop($this$invoke, "animation.plz_05.idle");
   }
}
