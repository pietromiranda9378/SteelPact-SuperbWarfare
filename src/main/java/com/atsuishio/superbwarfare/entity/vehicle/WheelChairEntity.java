package com.atsuishio.superbwarfare.entity.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.advancement.CriteriaRegister;
import com.atsuishio.superbwarfare.entity.vehicle.base.GeoVehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;

public class WheelChairEntity extends GeoVehicleEntity {
   public WheelChairEntity(@NotNull EntityType<WheelChairEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
   }

   public void playerTouch(@NotNull Player pPlayer) {
      Intrinsics.checkNotNullParameter(pPlayer, "pPlayer");
      if (!(this.position().distanceTo(pPlayer.position()) > 1.4) && (pPlayer != this.getFirstPassenger() || !(pPlayer.position().y > this.position().y))) {
         if (!this.level().isClientSide && pPlayer.getY() < this.getY() + this.getBbHeight() && pPlayer.getY() + pPlayer.getBbHeight() > this.getY()) {
            double entitySize = pPlayer.getBbWidth() * pPlayer.getBbHeight();
            double thisSize = this.getBbWidth() * this.getBbHeight();
            double f = Math.min(entitySize / thisSize, 2.0);
            Vec3 var10001 = this.getDeltaMovement()
               .add(new Vec3(pPlayer.position().vectorTo(this.position()).toVector3f()).scale(0.5 * f * pPlayer.getDeltaMovement().length()));
            Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
            this.setDeltaMovement(var10001);
            this.setYRot(pPlayer.getYHeadRot());
         }
      }
   }

   @Override
   protected void afterVehicleTick() {
      super.afterVehicleTick();
      this.attractEntity();
   }

   public boolean hasEnoughSpaceFor(@NotNull Entity pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
      return pEntity.getBbWidth() < this.getBbWidth();
   }

   public void attractEntity() {
      List list = this.level().getEntities(this, this.getBoundingBox().inflate(0.2, -0.01, 0.2));
      if (!list.isEmpty()) {
         boolean flag = !this.level().isClientSide && !(this.getControllingPassenger() instanceof Player);

         for (Entity entity : (java.lang.Iterable<Entity>)(list)) {
            if (!entity.hasPassenger(this) && flag && !entity.isPassenger()) {
               Intrinsics.checkNotNull(entity);
               if (this.hasEnoughSpaceFor(entity)
                  && (entity instanceof LivingEntity || entity instanceof MortarEntity)
                  && !(entity instanceof WaterAnimal)
                  && !(entity instanceof Player)) {
                  entity.startRiding(this);
               }
            }
         }
      }
   }

   @Override
   protected void addPassenger(@NotNull Entity pPassenger) {
      Intrinsics.checkNotNullParameter(pPassenger, "pPassenger");
      super.addPassenger(pPassenger);
      if (pPassenger instanceof ServerPlayer
         && (
            Intrinsics.areEqual(((ServerPlayer)pPassenger).getMainHandItem().getItem(), ModItems.ELECTRIC_BATON.get())
               || Intrinsics.areEqual(((ServerPlayer)pPassenger).getOffhandItem().getItem(), ModItems.ELECTRIC_BATON.get())
         )) {
         CriteriaRegister.INSTANCE.getOTTO_SPRINT().trigger((ServerPlayer)pPassenger);
      }
   }

   @Override
   public void bounceHorizontal(@NotNull Direction direction) {
      Intrinsics.checkNotNullParameter(direction, "direction");

      for (Entity entity : this.getPassengers()) {
         if (entity != null && this.level() instanceof ServerLevel) {
            entity.stopRiding();
            double speed = this.getDeltaMovementO().length();
            if (speed > 0.4) {
               Vec3 dir = this.getDeltaMovementO().normalize().add(this.getUpVec(1.0F).scale(0.6));
               Mod.Companion.queueServerWork(1, () -> WheelChairEntity.bounceHorizontal$lambda$0(entity, dir, speed));
            }
         }
      }

      super.bounceHorizontal(direction);
   }

   private static final void bounceHorizontal$lambda$0(Entity $entity, Vec3 $dir, double $speed) {
      if ($entity instanceof Player && ((Player)$entity).level().isClientSide) {
         ((Player)$entity).setDeltaMovement($dir.normalize().scale($speed));
      } else {
         $entity.setDeltaMovement($dir.normalize().scale($speed));
      }
   }
}
