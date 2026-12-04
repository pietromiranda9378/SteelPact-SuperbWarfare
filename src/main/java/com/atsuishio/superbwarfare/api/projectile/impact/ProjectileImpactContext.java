package com.atsuishio.superbwarfare.api.projectile.impact;

import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class ProjectileImpactContext {
   private final ProjectileImpactContext.Kind kind;
   private final Entity owner;
   private final Projectile projectile;
   private final Vec3 hitVec;
   private final Vec3 incomingVelocity;
   private final Entity target;
   private final BlockPos blockPos;
   private final BlockState blockState;
   private final Direction blockFace;
   private final DamageSource damageSource;
   private final VehicleImpactVolumeResult vehicleImpactVolumes;

   private ProjectileImpactContext(
      ProjectileImpactContext.Kind kind,
      Entity owner,
      Projectile projectile,
      Vec3 hitVec,
      Entity target,
      BlockPos blockPos,
      BlockState blockState,
      Direction blockFace,
      DamageSource damageSource,
      VehicleImpactVolumeResult vehicleImpactVolumes,
      Vec3 incomingVelocity
   ) {
      this.kind = Objects.requireNonNull(kind, "kind");
      this.owner = owner;
      this.projectile = Objects.requireNonNull(projectile, "projectile");
      this.hitVec = Objects.requireNonNull(hitVec, "hitVec");
      this.incomingVelocity = Objects.requireNonNull(incomingVelocity, "incomingVelocity");
      this.target = target;
      this.blockPos = blockPos;
      this.blockState = blockState;
      this.blockFace = blockFace;
      this.damageSource = damageSource;
      this.vehicleImpactVolumes = Objects.requireNonNull(vehicleImpactVolumes, "vehicleImpactVolumes");
   }

   public static ProjectileImpactContext entity(Entity owner, Projectile projectile, Entity target, Vec3 hitVec) {
      return entity(owner, projectile, target, hitVec, target.damageSources().thrown(projectile, owner));
   }

   public static ProjectileImpactContext entity(Entity owner, Projectile projectile, Entity target, Vec3 hitVec, DamageSource damageSource) {
      return new ProjectileImpactContext(
         ProjectileImpactContext.Kind.ENTITY,
         owner,
         projectile,
         hitVec,
         Objects.requireNonNull(target, "target"),
         null,
         null,
         null,
         Objects.requireNonNull(damageSource, "damageSource"),
         VehicleImpactVolumeResult.empty(),
         projectile.getDeltaMovement()
      );
   }

   public static ProjectileImpactContext block(Entity owner, Projectile projectile, Vec3 hitVec, BlockPos blockPos, BlockState blockState, Direction blockFace) {
      return new ProjectileImpactContext(
         ProjectileImpactContext.Kind.BLOCK,
         owner,
         projectile,
         hitVec,
         null,
         Objects.requireNonNull(blockPos, "blockPos"),
         Objects.requireNonNull(blockState, "blockState"),
         Objects.requireNonNull(blockFace, "blockFace"),
         null,
         VehicleImpactVolumeResult.empty(),
         projectile.getDeltaMovement()
      );
   }

   ProjectileImpactContext withVehicleImpactVolumes(VehicleImpactVolumeResult result) {
      return new ProjectileImpactContext(
         this.kind,
         this.owner,
         this.projectile,
         this.hitVec,
         this.target,
         this.blockPos,
         this.blockState,
         this.blockFace,
         this.damageSource,
         result,
         this.incomingVelocity
      );
   }

   public ProjectileImpactContext.Kind getKind() {
      return this.kind;
   }

   public Entity getOwner() {
      return this.owner;
   }

   public Projectile getProjectile() {
      return this.projectile;
   }

   public Vec3 getHitVec() {
      return this.hitVec;
   }

   public Vec3 getIncomingVelocity() {
      return this.incomingVelocity;
   }

   public Entity getTarget() {
      return this.target;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   public Direction getBlockFace() {
      return this.blockFace;
   }

   public DamageSource getDamageSource() {
      return this.damageSource;
   }

   public VehicleImpactVolumeResult getVehicleImpactVolumes() {
      return this.vehicleImpactVolumes;
   }

   public static enum Kind {
      ENTITY,
      BLOCK;

      // $VF: synthetic method
      private static ProjectileImpactContext.Kind[] $values() {
         return new ProjectileImpactContext.Kind[]{ENTITY, BLOCK};
      }
   }
}
