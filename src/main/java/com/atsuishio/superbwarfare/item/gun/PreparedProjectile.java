package com.atsuishio.superbwarfare.item.gun;

import com.atsuishio.superbwarfare.api.projectile.GuidedPhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight;
import com.atsuishio.superbwarfare.api.projectile.RocketMotorFlight;
import com.atsuishio.superbwarfare.api.projectile.TvPhysicalRocketFlight;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PreparedProjectile {
   @NotNull
   private final Entity entity;
   private final float velocity;
   @Nullable
   private final PhysicalRocketFlight.Configuration physicalRocket;
   @Nullable
   private final GuidedPhysicalRocketFlight.Configuration physicalLaser;
   @Nullable
   private final TvPhysicalRocketFlight.Configuration physicalTv;
   @Nullable
   private final RocketMotorFlight.Motor rocketMotor;
   private boolean visualOnly;

   public PreparedProjectile(
      @NotNull Entity entity,
      float velocity,
      @Nullable PhysicalRocketFlight.Configuration physicalRocket,
      @Nullable GuidedPhysicalRocketFlight.Configuration physicalLaser,
      @Nullable TvPhysicalRocketFlight.Configuration physicalTv,
      @Nullable RocketMotorFlight.Motor rocketMotor
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      super();
      this.entity = entity;
      this.velocity = velocity;
      this.physicalRocket = physicalRocket;
      this.physicalLaser = physicalLaser;
      this.physicalTv = physicalTv;
      this.rocketMotor = rocketMotor;
   }

   // $VF: synthetic method
   public PreparedProjectile(
      Entity var1,
      float var2,
      PhysicalRocketFlight.Configuration var3,
      GuidedPhysicalRocketFlight.Configuration var4,
      TvPhysicalRocketFlight.Configuration var5,
      RocketMotorFlight.Motor var6,
      int var7,
      DefaultConstructorMarker var8
   ) {
      if ((var7 & 4) != 0) {
         var3 = null;
      }

      if ((var7 & 8) != 0) {
         var4 = null;
      }

      if ((var7 & 16) != 0) {
         var5 = null;
      }

      if ((var7 & 32) != 0) {
         var6 = null;
      }

      this(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   public final Entity getEntity() {
      return this.entity;
   }

   public final float getVelocity() {
      return this.velocity;
   }

   @Nullable
   public final PhysicalRocketFlight.Configuration getPhysicalRocket() {
      return this.physicalRocket;
   }

   @Nullable
   public final GuidedPhysicalRocketFlight.Configuration getPhysicalLaser() {
      return this.physicalLaser;
   }

   @Nullable
   public final TvPhysicalRocketFlight.Configuration getPhysicalTv() {
      return this.physicalTv;
   }

   @Nullable
   public final RocketMotorFlight.Motor getRocketMotor() {
      return this.rocketMotor;
   }

   public final boolean getVisualOnly() {
      return this.visualOnly;
   }

   public final void setVisualOnly(boolean var1) {
      this.visualOnly = <set-?>;
   }

   @NotNull
   public final Entity component1() {
      return this.entity;
   }

   public final float component2() {
      return this.velocity;
   }

   @Nullable
   public final PhysicalRocketFlight.Configuration component3() {
      return this.physicalRocket;
   }

   @Nullable
   public final GuidedPhysicalRocketFlight.Configuration component4() {
      return this.physicalLaser;
   }

   @Nullable
   public final TvPhysicalRocketFlight.Configuration component5() {
      return this.physicalTv;
   }

   @Nullable
   public final RocketMotorFlight.Motor component6() {
      return this.rocketMotor;
   }

   @NotNull
   public final PreparedProjectile copy(
      @NotNull Entity entity,
      float velocity,
      @Nullable PhysicalRocketFlight.Configuration physicalRocket,
      @Nullable GuidedPhysicalRocketFlight.Configuration physicalLaser,
      @Nullable TvPhysicalRocketFlight.Configuration physicalTv,
      @Nullable RocketMotorFlight.Motor rocketMotor
   ) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return new PreparedProjectile(entity, velocity, physicalRocket, physicalLaser, physicalTv, rocketMotor);
   }

   // $VF: synthetic method
   public static PreparedProjectile copy$default(
      PreparedProjectile var0,
      Entity var1,
      float var2,
      PhysicalRocketFlight.Configuration var3,
      GuidedPhysicalRocketFlight.Configuration var4,
      TvPhysicalRocketFlight.Configuration var5,
      RocketMotorFlight.Motor var6,
      int var7,
      Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.entity;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.velocity;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.physicalRocket;
      }

      if ((var7 & 8) != 0) {
         var4 = var0.physicalLaser;
      }

      if ((var7 & 16) != 0) {
         var5 = var0.physicalTv;
      }

      if ((var7 & 32) != 0) {
         var6 = var0.rocketMotor;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "PreparedProjectile(entity="
         + this.entity
         + ", velocity="
         + this.velocity
         + ", physicalRocket="
         + this.physicalRocket
         + ", physicalLaser="
         + this.physicalLaser
         + ", physicalTv="
         + this.physicalTv
         + ", rocketMotor="
         + this.rocketMotor
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.entity.hashCode();
      result = result * 31 + Float.hashCode(this.velocity);
      result = result * 31 + (this.physicalRocket == null ? 0 : this.physicalRocket.hashCode());
      result = result * 31 + (this.physicalLaser == null ? 0 : this.physicalLaser.hashCode());
      result = result * 31 + (this.physicalTv == null ? 0 : this.physicalTv.hashCode());
      return result * 31 + (this.rocketMotor == null ? 0 : this.rocketMotor.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PreparedProjectile var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.entity, var2.entity)) {
         return false;
      } else if (Float.compare(this.velocity, var2.velocity) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.physicalRocket, var2.physicalRocket)) {
         return false;
      } else if (!Intrinsics.areEqual(this.physicalLaser, var2.physicalLaser)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.physicalTv, var2.physicalTv) ? false : Intrinsics.areEqual(this.rocketMotor, var2.rocketMotor);
      }
   }
}
