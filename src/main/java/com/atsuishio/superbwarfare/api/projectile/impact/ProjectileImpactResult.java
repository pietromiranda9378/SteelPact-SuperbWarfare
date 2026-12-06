package com.atsuishio.superbwarfare.api.projectile.impact;

import java.util.Objects;

public final class ProjectileImpactResult {
   private static final ProjectileImpactResult DEFAULT = builder(ProjectileImpactDisposition.DEFAULT).build();
   private final ProjectileImpactDisposition disposition;
   private final ProjectileImpactVisualPolicy visualPolicy;
   private final ProjectileImpactPresentationOutcome presentationOutcome;
   private final boolean consumeProjectile;
   private final boolean suppressNativeModuleDamage;
   private final boolean suppressDefaultExplosion;
   private final Float residualDamage;
   private final Float residualExplosionDamage;
   private final Float residualExplosionRadius;

   private ProjectileImpactResult(ProjectileImpactResult.Builder builder) {
      this.disposition = builder.disposition;
      this.visualPolicy = builder.visualPolicy;
      this.presentationOutcome = builder.presentationOutcome;
      this.consumeProjectile = builder.consumeProjectile;
      this.suppressNativeModuleDamage = builder.suppressNativeModuleDamage;
      this.suppressDefaultExplosion = builder.suppressDefaultExplosion;
      this.residualDamage = builder.residualDamage;
      this.residualExplosionDamage = builder.residualExplosionDamage;
      this.residualExplosionRadius = builder.residualExplosionRadius;
   }

   public static ProjectileImpactResult defaultResult() {
      return DEFAULT;
   }

   public static ProjectileImpactResult.Builder builder(ProjectileImpactDisposition disposition) {
      return new ProjectileImpactResult.Builder(disposition);
   }

   public ProjectileImpactDisposition getDisposition() {
      return this.disposition;
   }

   public ProjectileImpactVisualPolicy getVisualPolicy() {
      return this.visualPolicy;
   }

   public ProjectileImpactPresentationOutcome getPresentationOutcome() {
      return this.presentationOutcome;
   }

   public boolean consumesProjectile() {
      return this.consumeProjectile;
   }

   public boolean suppressesNativeModuleDamage() {
      return this.suppressNativeModuleDamage;
   }

   public boolean suppressesDefaultExplosion() {
      return this.suppressDefaultExplosion;
   }

   public Float getResidualDamage() {
      return this.residualDamage;
   }

   public Float getResidualExplosionDamage() {
      return this.residualExplosionDamage;
   }

   public Float getResidualExplosionRadius() {
      return this.residualExplosionRadius;
   }

   public boolean continuesDefaultPipeline() {
      return this.disposition == ProjectileImpactDisposition.DEFAULT || this.disposition == ProjectileImpactDisposition.PENETRATE;
   }

   public boolean suppressesDefaultVisuals() {
      return this.visualPolicy != ProjectileImpactVisualPolicy.DEFAULT;
   }

   public boolean hasOverrides() {
      return this.disposition != ProjectileImpactDisposition.DEFAULT
         || this.visualPolicy != ProjectileImpactVisualPolicy.DEFAULT
         || this.presentationOutcome != ProjectileImpactPresentationOutcome.DEFAULT
         || this.consumeProjectile
         || this.suppressNativeModuleDamage
         || this.suppressDefaultExplosion
         || this.residualDamage != null
         || this.residualExplosionDamage != null
         || this.residualExplosionRadius != null;
   }

   public static final class Builder {
      private final ProjectileImpactDisposition disposition;
      private ProjectileImpactVisualPolicy visualPolicy = ProjectileImpactVisualPolicy.DEFAULT;
      private ProjectileImpactPresentationOutcome presentationOutcome = ProjectileImpactPresentationOutcome.DEFAULT;
      private boolean consumeProjectile;
      private boolean suppressNativeModuleDamage;
      private boolean suppressDefaultExplosion;
      private Float residualDamage;
      private Float residualExplosionDamage;
      private Float residualExplosionRadius;

      private Builder(ProjectileImpactDisposition disposition) {
         this.disposition = Objects.requireNonNull(disposition, "disposition");
         if (disposition == ProjectileImpactDisposition.BLOCK || disposition == ProjectileImpactDisposition.CONSUME) {
            this.consumeProjectile = true;
            this.suppressDefaultExplosion = true;
         } else if (disposition == ProjectileImpactDisposition.PASS) {
            this.suppressDefaultExplosion = true;
         }
      }

      public ProjectileImpactResult.Builder visualPolicy(ProjectileImpactVisualPolicy visualPolicy) {
         this.visualPolicy = Objects.requireNonNull(visualPolicy, "visualPolicy");
         return this;
      }

      public ProjectileImpactResult.Builder presentationOutcome(ProjectileImpactPresentationOutcome presentationOutcome) {
         this.presentationOutcome = Objects.requireNonNull(presentationOutcome, "presentationOutcome");
         return this;
      }

      public ProjectileImpactResult.Builder consumeProjectile(boolean consumeProjectile) {
         this.consumeProjectile = consumeProjectile;
         return this;
      }

      public ProjectileImpactResult.Builder suppressNativeModuleDamage(boolean suppressNativeModuleDamage) {
         this.suppressNativeModuleDamage = suppressNativeModuleDamage;
         return this;
      }

      public ProjectileImpactResult.Builder suppressDefaultExplosion(boolean suppressDefaultExplosion) {
         this.suppressDefaultExplosion = suppressDefaultExplosion;
         return this;
      }

      public ProjectileImpactResult.Builder residualDamage(float residualDamage) {
         this.residualDamage = Math.max(0.0F, residualDamage);
         return this;
      }

      public ProjectileImpactResult.Builder residualExplosion(float damage, float radius) {
         this.residualExplosionDamage = Math.max(0.0F, damage);
         this.residualExplosionRadius = Math.max(0.0F, radius);
         return this;
      }

      public ProjectileImpactResult build() {
         return new ProjectileImpactResult(this);
      }
   }
}
