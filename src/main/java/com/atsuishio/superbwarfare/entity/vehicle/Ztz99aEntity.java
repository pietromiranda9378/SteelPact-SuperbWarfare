package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.entity.ControllerBuilder;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.core.object.PlayState;

public final class Ztz99aEntity extends GeoVehicleEntity {
   private float turretXRot;
   private float turretXRotO;

   public Ztz99aEntity(@NotNull EntityType<Ztz99aEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      this.turretXRot = -3.0F;
      this.turretXRotO = -3.0F;
   }

   @Override
   public float getTurretXRot() {
      return this.turretXRot;
   }

   @Override
   public void setTurretXRot(float var1) {
      this.turretXRot = var1;
   }

   @Override
   public float getTurretXRotO() {
      return this.turretXRotO;
   }

   @Override
   public void setTurretXRotO(float var1) {
      this.turretXRotO = var1;
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> Ztz99aEntity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   @Override
   public void registerControllers(@NotNull ControllerRegistrar data) {
      Intrinsics.checkNotNullParameter(data, "data");
      GeoAnimatable $this$buildControllers$iv = (GeoAnimatable)this;
      int $i$f$buildControllers = 0;
      ControllerBuilder var4 = new ControllerBuilder<>($this$buildControllers$iv, data);
      int $i$a$_buildControllers_Ztz99aEntity$registerControllers$1 = 0;
      var4.add("cannon", 0, _animState -> Ztz99aEntity.registerControllers$lambda$4$lambda$1(this, var4, (AnimationState)_animState));
      var4.add("coax", 0, _animState -> Ztz99aEntity.registerControllers$lambda$4$lambda$2(this, var4, (AnimationState)_animState));
      var4.add("passengerWeaponStation", 0, _animState -> Ztz99aEntity.registerControllers$lambda$4$lambda$3(this, var4, (AnimationState)_animState));
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      Level level = living != null ? living.level() : null;
      boolean emitMuzzle = level instanceof ServerLevel && Intrinsics.areEqual(living, this.getFirstPassenger()) && this.getWeaponIndex(0) == 0;
      Vec3 direction = emitMuzzle ? this.getShootVec((Entity)living, 1.0F) : null;
      Vec3 position = emitMuzzle ? this.getShootPos((Entity)living, 1.0F) : null;
      ShotResult result = super.vehicleShootResult(living, uuid, targetPos);
      if (result.isAccepted() && level instanceof ServerLevel && direction != null && position != null) {
         ParticleTool.spawnBigCannonMuzzleParticles(direction, position, (ServerLevel)level, this);
      }

      return result;
   }

   @Override
   public float getTurretMaxHealth() {
      return 100.0F;
   }

   @Override
   public float getWheelMaxHealth() {
      return 100.0F;
   }

   @Override
   public float getEngineMaxHealth() {
      return 150.0F;
   }

   private static final float getDamageModifier$lambda$0(Ztz99aEntity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.3F) * damage;
   }

   private static final PlayState registerControllers$lambda$4$lambda$1(
      Ztz99aEntity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(0, 0) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.t_90a.fire")
         : $this_buildControllers.thenLoop($this$invoke, "animation.t_90a.idle");
   }

   private static final PlayState registerControllers$lambda$4$lambda$2(
      Ztz99aEntity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(0, 1) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.t_90a.fire_coax")
         : $this_buildControllers.thenLoop($this$invoke, "animation.t_90a.idle_coax");
   }

   private static final PlayState registerControllers$lambda$4$lambda$3(
      Ztz99aEntity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(1, 0) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.t_90a.fire_weapon_station")
         : $this_buildControllers.thenLoop($this$invoke, "animation.t_90a.idle_weapon_station");
   }
}
