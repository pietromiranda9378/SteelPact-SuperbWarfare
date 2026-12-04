package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class LavAdEntity extends GeoVehicleEntity {
   @NotNull
   private static final LavAdEntity.Companion Companion = new LavAdEntity.Companion(null);
   private float barrelSpin;
   private float barrelSpinO;
   private float barrelSpinSpeed;
   @Deprecated
   public static final float BARREL_SPIN_PER_TICK = 0.8F;
   @Deprecated
   public static final float FULL_TURN = (float) (Math.PI * 2);

   public LavAdEntity(@NotNull EntityType<LavAdEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   public final float getBarrelSpin() {
      return this.barrelSpin;
   }

   public final void setBarrelSpin(float var1) {
      this.barrelSpin = var1;
   }

   public final float getBarrelSpinO() {
      return this.barrelSpinO;
   }

   public final void setBarrelSpinO(float var1) {
      this.barrelSpinO = var1;
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> LavAdEntity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.level().isClientSide) {
         GunData var10000 = this.getGunData(0, 0);
         boolean firing = (var10000 != null && var10000.shootTimer != null ? var10000.shootTimer.get() : 0) > 0;
         this.barrelSpinSpeed = firing ? Math.min(this.barrelSpinSpeed + 0.25F, 1.0F) : Math.max(this.barrelSpinSpeed - 0.06F, 0.0F);
         this.barrelSpinO = this.barrelSpin;
         this.barrelSpin = this.barrelSpin + 0.8F * this.barrelSpinSpeed;
         if (this.barrelSpin > (float) (Math.PI * 2)) {
            this.barrelSpin -= (float) (Math.PI * 2);
            this.barrelSpinO -= (float) (Math.PI * 2);
         }
      }
   }

   private static final float getDamageModifier$lambda$0(LavAdEntity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.15F) * damage;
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
