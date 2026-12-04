package com.atsuishio.superbwarfare.api.projectile;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileHeAspect {
   private final double penetrationMm;
   private final int hullDamage;
   private final int moduleDamage;

   public ProjectileHeAspect(double penetrationMm, int hullDamage, int moduleDamage) {
      this.penetrationMm = penetrationMm;
      this.hullDamage = hullDamage;
      this.moduleDamage = moduleDamage;
      double var5 = this.penetrationMm;
      if (Double.isInfinite(var5) || Double.isNaN(var5) || !(this.penetrationMm >= 0.0)) {
         int $i$a$-require-ProjectileHeAspect$1 = 0;
         String var9 = "HeAspect.PenetrationMm must be finite and non-negative";
         throw new IllegalArgumentException(var9.toString());
      } else if (this.hullDamage < 0 || this.moduleDamage < 0) {
         int $i$a$-require-ProjectileHeAspect$2 = 0;
         String var7 = "HeAspect damage must be non-negative";
         throw new IllegalArgumentException(var7.toString());
      }
   }

   public final double getPenetrationMm() {
      return this.penetrationMm;
   }

   public final int getHullDamage() {
      return this.hullDamage;
   }

   public final int getModuleDamage() {
      return this.moduleDamage;
   }

   public final double component1() {
      return this.penetrationMm;
   }

   public final int component2() {
      return this.hullDamage;
   }

   public final int component3() {
      return this.moduleDamage;
   }

   @NotNull
   public final ProjectileHeAspect copy(double penetrationMm, int hullDamage, int moduleDamage) {
      return new ProjectileHeAspect(penetrationMm, hullDamage, moduleDamage);
   }

   // $VF: synthetic method
   public static ProjectileHeAspect copy$default(ProjectileHeAspect var0, double var1, int var3, int var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.penetrationMm;
      }

      if ((var5 & 2) != 0) {
         var3 = var0.hullDamage;
      }

      if ((var5 & 4) != 0) {
         var4 = var0.moduleDamage;
      }

      return var0.copy(var1, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileHeAspect(penetrationMm=" + this.penetrationMm + ", hullDamage=" + this.hullDamage + ", moduleDamage=" + this.moduleDamage + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.penetrationMm);
      result = result * 31 + Integer.hashCode(this.hullDamage);
      return result * 31 + Integer.hashCode(this.moduleDamage);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileHeAspect var2)) {
         return false;
      } else if (Double.compare(this.penetrationMm, var2.penetrationMm) != 0) {
         return false;
      } else {
         return this.hullDamage != var2.hullDamage ? false : this.moduleDamage == var2.moduleDamage;
      }
   }
}
