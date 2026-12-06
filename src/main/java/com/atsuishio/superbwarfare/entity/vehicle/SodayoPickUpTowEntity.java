package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import java.util.UUID;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SodayoPickUpTowEntity extends GeoVehicleEntity {
   public SodayoPickUpTowEntity(@NotNull EntityType<SodayoPickUpTowEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
   }

   @NotNull
   @Override
   public DamageModifier getDamageModifier() {
      return super.getDamageModifier().custom((_a0, _a1) -> SodayoPickUpTowEntity.getDamageModifier$lambda$0(this, _a0, _a1));
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      if (this.decoyInputDown()) {
         this.horn();
      }
   }

   @NotNull
   @Override
   public ShotResult vehicleShootResult(@Nullable LivingEntity living, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      ShotResult result = super.vehicleShootResult(living, uuid, targetPos);
      if (!result.isAccepted()) {
         return result;
      } else {
         Vec3 barrelVector = this.getBarrelVector(1.0F);
         Vec3 pos = this.getShootPos((Entity)living, 1.0F).add(barrelVector.scale(-0.5));
         AABB ab = new AABB(pos, pos).inflate(0.75).move(barrelVector.scale(-2.0)).expandTowards(barrelVector.scale(-5.0));

         for (Entity entity : this.level().getEntities(EntityTypeTest.forClass(Entity.class), ab, _a0 -> SodayoPickUpTowEntity.vehicleShootResult$lambda$1(this, (Entity)_a0))) {
            RegistryAccess var10001 = entity.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            entity.hurt(ModDamageTypes.causeBurnDamage(var10001, (Entity)living), 30 - 2 * entity.distanceTo(this));
            double force = 4 - 0.7 * entity.distanceTo(this);
            entity.push(-force * barrelVector.x, -force * barrelVector.y, -force * barrelVector.z);
         }

         Level level = this.level();
         if (level instanceof ServerLevel) {
            Vec3 var10000 = VectorToolKt.unaryMinus(barrelVector);
            Intrinsics.checkNotNull(pos);
            ParticleTool.spawnMediumCannonMuzzleParticles(var10000, pos, (ServerLevel)level, this);
            ParticleTool.spawnMediumCannonMuzzleParticles(barrelVector, pos, (ServerLevel)level, this);
         }

         return result;
      }
   }

   private static final float getDamageModifier$lambda$0(SodayoPickUpTowEntity this$0, DamageSource source, float damage) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(source, "source");
      return this$0.getSourceAngle(source, 0.25F) * damage;
   }

   private static final boolean vehicleShootResult$lambda$1(SodayoPickUpTowEntity this$0, Entity target) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return target != this$0 && target != this$0.getFirstPassenger() && target.getVehicle() == null;
   }

   private static final boolean vehicleShootResult$lambda$2(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }
}
