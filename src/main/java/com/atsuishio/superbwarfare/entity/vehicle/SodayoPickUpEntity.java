package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class SodayoPickUpEntity extends GeoVehicleEntity {
   public SodayoPickUpEntity(@NotNull EntityType<SodayoPickUpEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> SodayoPickUpEntity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.decoyInputDown()) {
         this.horn();
      }
   }

   private static final float getDamageModifier$lambda$0(SodayoPickUpEntity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.25F) * damage;
   }
}
