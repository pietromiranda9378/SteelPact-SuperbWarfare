package com.atsuishio.superbwarfare.api.vehicle.destruction;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class VehicleDestructionContext {
   @Nullable
   private final Entity directSource;
   @Nullable
   private final Entity attacker;
   private final TurretEjectionPolicy turretPolicy;
   @Nullable
   private final Vec3 turretImpulse;
   @Nullable
   private final ResourceLocation turretCrushPolicyId;
   @Nullable
   private final ResourceLocation explosionCauseId;
   @Nullable
   private final ResourceLocation explosionProfileId;
   @Nullable
   private final ResourceLocation wreckVisualId;
   @Nullable
   private final Vec3 gameplayPosition;
   @Nullable
   private final Vec3 particlePosition;
   private final boolean emitExplosionFx;

   private VehicleDestructionContext(VehicleDestructionContext.Builder builder) {
      this.directSource = builder.directSource;
      this.attacker = builder.attacker;
      this.turretPolicy = Objects.requireNonNull(builder.turretPolicy, "turretPolicy");
      this.turretImpulse = builder.turretImpulse;
      this.turretCrushPolicyId = builder.turretCrushPolicyId;
      this.explosionCauseId = builder.explosionCauseId;
      this.explosionProfileId = builder.explosionProfileId;
      this.wreckVisualId = builder.wreckVisualId;
      this.gameplayPosition = builder.gameplayPosition;
      this.particlePosition = builder.particlePosition;
      this.emitExplosionFx = builder.emitExplosionFx;
   }

   public static VehicleDestructionContext.Builder builder() {
      return new VehicleDestructionContext.Builder();
   }

   public VehicleDestructionContext.Builder toBuilder() {
      return new VehicleDestructionContext.Builder(this);
   }

   @Nullable
   public Entity directSource() {
      return this.directSource;
   }

   @Nullable
   public Entity attacker() {
      return this.attacker;
   }

   public TurretEjectionPolicy turretPolicy() {
      return this.turretPolicy;
   }

   @Nullable
   public Vec3 turretImpulse() {
      return this.turretImpulse;
   }

   @Nullable
   public ResourceLocation turretCrushPolicyId() {
      return this.turretCrushPolicyId;
   }

   @Nullable
   public ResourceLocation explosionCauseId() {
      return this.explosionCauseId;
   }

   @Nullable
   public ResourceLocation explosionProfileId() {
      return this.explosionProfileId;
   }

   @Nullable
   public ResourceLocation wreckVisualId() {
      return this.wreckVisualId;
   }

   @Nullable
   public Vec3 gameplayPosition() {
      return this.gameplayPosition;
   }

   @Nullable
   public Vec3 particlePosition() {
      return this.particlePosition;
   }

   public boolean emitExplosionFx() {
      return this.emitExplosionFx;
   }

   public static final class Builder {
      @Nullable
      private Entity directSource;
      @Nullable
      private Entity attacker;
      private TurretEjectionPolicy turretPolicy = TurretEjectionPolicy.DEFAULT;
      @Nullable
      private Vec3 turretImpulse;
      @Nullable
      private ResourceLocation turretCrushPolicyId;
      @Nullable
      private ResourceLocation explosionCauseId;
      @Nullable
      private ResourceLocation explosionProfileId;
      @Nullable
      private ResourceLocation wreckVisualId;
      @Nullable
      private Vec3 gameplayPosition;
      @Nullable
      private Vec3 particlePosition;
      private boolean emitExplosionFx = true;

      private Builder() {
      }

      private Builder(VehicleDestructionContext context) {
         this.directSource = context.directSource;
         this.attacker = context.attacker;
         this.turretPolicy = context.turretPolicy;
         this.turretImpulse = context.turretImpulse;
         this.turretCrushPolicyId = context.turretCrushPolicyId;
         this.explosionCauseId = context.explosionCauseId;
         this.explosionProfileId = context.explosionProfileId;
         this.wreckVisualId = context.wreckVisualId;
         this.gameplayPosition = context.gameplayPosition;
         this.particlePosition = context.particlePosition;
         this.emitExplosionFx = context.emitExplosionFx;
      }

      public VehicleDestructionContext.Builder directSource(@Nullable Entity directSource) {
         this.directSource = directSource;
         return this;
      }

      public VehicleDestructionContext.Builder attacker(@Nullable Entity attacker) {
         this.attacker = attacker;
         return this;
      }

      public VehicleDestructionContext.Builder turretPolicy(TurretEjectionPolicy turretPolicy) {
         this.turretPolicy = Objects.requireNonNull(turretPolicy, "turretPolicy");
         return this;
      }

      public VehicleDestructionContext.Builder turretImpulse(@Nullable Vec3 turretImpulse) {
         this.turretImpulse = turretImpulse;
         return this;
      }

      public VehicleDestructionContext.Builder turretCrushPolicy(@Nullable ResourceLocation turretCrushPolicyId) {
         this.turretCrushPolicyId = turretCrushPolicyId;
         return this;
      }

      public VehicleDestructionContext.Builder explosionCause(@Nullable ResourceLocation explosionCauseId) {
         this.explosionCauseId = explosionCauseId;
         return this;
      }

      public VehicleDestructionContext.Builder explosionProfile(@Nullable ResourceLocation explosionProfileId) {
         this.explosionProfileId = explosionProfileId;
         return this;
      }

      public VehicleDestructionContext.Builder wreckVisual(@Nullable ResourceLocation wreckVisualId) {
         this.wreckVisualId = wreckVisualId;
         return this;
      }

      public VehicleDestructionContext.Builder gameplayPosition(@Nullable Vec3 gameplayPosition) {
         this.gameplayPosition = gameplayPosition;
         return this;
      }

      public VehicleDestructionContext.Builder particlePosition(@Nullable Vec3 particlePosition) {
         this.particlePosition = particlePosition;
         return this;
      }

      public VehicleDestructionContext.Builder emitExplosionFx(boolean emitExplosionFx) {
         this.emitExplosionFx = emitExplosionFx;
         return this;
      }

      public VehicleDestructionContext build() {
         return new VehicleDestructionContext(this);
      }
   }
}
