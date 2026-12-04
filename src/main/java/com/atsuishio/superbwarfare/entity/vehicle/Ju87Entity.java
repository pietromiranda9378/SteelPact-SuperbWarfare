package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.entity.ControllerBuilder;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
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

public final class Ju87Entity extends GeoVehicleEntity {
   private float turretYRot;
   private float turretYRotO;

   public Ju87Entity(@NotNull EntityType<Ju87Entity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      this.turretYRot = 180.0F;
      this.turretYRotO = 180.0F;
   }

   @Override
   public float getTurretYRot() {
      return this.turretYRot;
   }

   @Override
   public void setTurretYRot(float var1) {
      this.turretYRot = var1;
   }

   @Override
   public float getTurretYRotO() {
      return this.turretYRotO;
   }

   @Override
   public void setTurretYRotO(float var1) {
      this.turretYRotO = var1;
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      Level level = living != null ? living.level() : null;
      boolean emitMuzzle = level instanceof ServerLevel && Intrinsics.areEqual(living, this.getFirstPassenger()) && this.getWeaponIndex(0) == 0;
      Vec3 pos = emitMuzzle ? this.getShootPos((Entity)living, 1.0F) : null;
      ShotResult result = super.vehicleShootResult(living, uuid, targetPos);
      if (result.isAccepted() && level instanceof ServerLevel && pos != null) {
         ServerLevel var10000 = (ServerLevel)level;
         SimpleParticleType var10001 = ParticleTypes.CLOUD;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
         ParticleTool.sendParticle(var10000, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 1, 0.1, 0.1, 0.1, 0.0, true);
      }

      return result;
   }

   @Override
   public void registerControllers(@NotNull ControllerRegistrar data) {
      Intrinsics.checkNotNullParameter(data, "data");
      GeoAnimatable $this$buildControllers$iv = (GeoAnimatable)this;
      int $i$f$buildControllers = 0;
      ControllerBuilder var4 = new ControllerBuilder<>($this$buildControllers$iv, data);
      int $i$a$_buildControllers_Ju87Entity$registerControllers$1 = 0;
      var4.add("machineGun", 0, _animState -> Ju87Entity.registerControllers$lambda$1$lambda$0(this, var4, (AnimationState)_animState));
   }

   private static final PlayState registerControllers$lambda$1$lambda$0(
      Ju87Entity this$0, ControllerBuilder $this_buildControllers, AnimationState $this$invoke
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($this_buildControllers, "$this_buildControllers");
      Intrinsics.checkNotNullParameter($this$invoke, "$this$invoke");
      return this$0.getShootAnimationTimer(1, 0) > 0
         ? $this_buildControllers.thenPlay($this$invoke, "animation.mg_17.fire")
         : $this_buildControllers.thenLoop($this$invoke, "animation.mg_17.idle");
   }
}
