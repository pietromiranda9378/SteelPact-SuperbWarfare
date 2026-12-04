package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.AutoAimableEntity;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class Hpj11Entity extends AutoAimableEntity {
   @NotNull
   private static final Hpj11Entity.Companion Companion = new Hpj11Entity.Companion(null);
   private float barrelRoll;
   private float prevBarrelRoll;
   private float barrelSpinSpeed;
   @Deprecated
   public static final float BARREL_SPIN_PER_TICK = 0.42F;
   @Deprecated
   public static final float SPIN_UP_TICKS = 3.5F;
   @Deprecated
   public static final float SPIN_DOWN_TICKS = 18.0F;
   @Deprecated
   public static final float FULL_TURN = (float) (Math.PI * 2);

   public Hpj11Entity(@NotNull EntityType<Hpj11Entity> type, @NotNull Level world) {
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
         GunData var10000 = this.getGunData(0, 0);
         boolean firing = (var10000 != null && var10000.shootTimer != null ? var10000.shootTimer.get() : 0) > 0;
         this.barrelSpinSpeed = firing ? Math.min(this.barrelSpinSpeed + 0.2857143F, 1.0F) : Math.max(this.barrelSpinSpeed - 0.055555556F, 0.0F);
         this.prevBarrelRoll = this.barrelRoll;
         this.barrelRoll = this.barrelRoll + 0.42F * this.barrelSpinSpeed;
         if (this.barrelRoll > (float) (Math.PI * 2)) {
            this.barrelRoll -= (float) (Math.PI * 2);
            this.prevBarrelRoll -= (float) (Math.PI * 2);
         }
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
