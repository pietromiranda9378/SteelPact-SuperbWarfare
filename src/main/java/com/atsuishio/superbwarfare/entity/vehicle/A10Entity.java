package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public final class A10Entity extends GeoVehicleEntity {
   @NotNull
   private static final A10Entity.Companion Companion = new A10Entity.Companion(null);
   private float barrelRoll;
   private float prevBarrelRoll;
   private float barrelSpinSpeed;
   @Deprecated
   public static final float BARREL_SPIN_PER_TICK = 0.62F;
   @Deprecated
   public static final float SPIN_UP_TICKS = 3.5F;
   @Deprecated
   public static final float SPIN_DOWN_TICKS = 18.0F;
   @Deprecated
   public static final float FULL_TURN = (float) (Math.PI * 2);

   public A10Entity(@NotNull EntityType<A10Entity> type, @NotNull Level world) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      super(type, world);
   }

   public final float getBarrelRoll() {
      return this.barrelRoll;
   }

   public final void setBarrelRoll(float var1) {
      this.barrelRoll = <set-?>;
   }

   public final float getPrevBarrelRoll() {
      return this.prevBarrelRoll;
   }

   public final void setPrevBarrelRoll(float var1) {
      this.prevBarrelRoll = <set-?>;
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.level().isClientSide) {
         GunData var10000 = this.getGunData("Cannon");
         if (var10000 == null) {
            var10000 = this.getGunData(0, 0);
         }

         GunData cannon = var10000;
         boolean firing = (cannon != null && cannon.shootTimer != null ? cannon.shootTimer.get() : 0) > 0;
         this.barrelSpinSpeed = firing ? Math.min(this.barrelSpinSpeed + 0.2857143F, 1.0F) : Math.max(this.barrelSpinSpeed - 0.055555556F, 0.0F);
         this.prevBarrelRoll = this.barrelRoll;
         this.barrelRoll = this.barrelRoll + 0.62F * this.barrelSpinSpeed;
         if (this.barrelRoll > (float) (Math.PI * 2)) {
            this.barrelRoll -= (float) (Math.PI * 2);
            this.prevBarrelRoll -= (float) (Math.PI * 2);
         }
      }
   }

   @Override
   public void onEngine1Damaged(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      if (this.level().isClientSide) {
         float random = 2 * (super.random.nextFloat() - 0.5F);
         Object var10001 = ModParticleTypes.FIRE_STAR.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         var10001 = (ParticleOptions)var10001;
         Level var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.0F, var10004, 0.25F, 5);
         var10001 = ParticleTypes.LARGE_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
         var10001 = (ParticleOptions)var10001;
         var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 0.001F, 1);
         var10001 = new CustomCloudOption(1.0F, 0.25F, 0.0F, (int)(240 + 40 * random), 2.5F + 0.5F * random, -0.07F, true, true);
         var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 1.5F, 1);
      }
   }

   @Override
   public void onEngine2Damaged(@NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      if (this.level().isClientSide) {
         float random = 2 * (super.random.nextFloat() - 0.5F);
         Object var10001 = ModParticleTypes.FIRE_STAR.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         var10001 = (ParticleOptions)var10001;
         Level var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.0F, var10004, 0.25F, 5);
         var10001 = ParticleTypes.LARGE_SMOKE;
         Intrinsics.checkNotNullExpressionValue(ParticleTypes.LARGE_SMOKE, "LARGE_SMOKE");
         var10001 = (ParticleOptions)var10001;
         var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 0.001F, 1);
         var10001 = new CustomCloudOption(1.0F, 0.25F, 0.0F, (int)(240 + 40 * random), 2.5F + 0.5F * random, -0.07F, true, true);
         var10004 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10004, "level(...)");
         this.addRandomParticle((ParticleOptions)var10001, pos, 0.5F, var10004, 1.5F, 1);
      }
   }

      private static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
