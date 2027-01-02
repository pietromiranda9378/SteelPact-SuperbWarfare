package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Ru9m336MissileEntity extends MissileProjectile implements BasicGeoProjectileEntity {
   public Ru9m336MissileEntity(@NotNull EntityType<? extends Ru9m336MissileEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super.noCulling = true;
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.MEDIUM_ANTI_AIR_MISSILE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.mediumTrail();
         Level var10000 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         Entity entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID());
         if (!this.distracted) {
            Entity var6 = SeekTool.seekDecoy((Entity)this, 42.0, 110.0);
            if (var6 != null) {
               Entity e = var6;
               int $i$a$_let_Ru9m336MissileEntity$tick$1 = 0;
               this.setTargetUUID(e.getStringUUID());
               this.distracted = true;
            }
         }

         if (entity != null && !Intrinsics.areEqual(this.getTargetUUID(), "none")) {
            if ((!entity.getPassengers().isEmpty() || entity instanceof VehicleEntity)
               && entity.tickCount % (int)Math.max(0.04 * this.distanceTo(entity), 2.0) == 0) {
               entity.level()
                  .playSound(
                     null,
                     entity.getOnPos(),
                     entity instanceof Pig ? SoundEvents.PIG_HURT : (SoundEvent)ModSounds.MISSILE_WARNING.get(),
                     SoundSource.PLAYERS,
                     2.0F,
                     1.0F
                  );
            }

            Vec3 targetPos = new Vec3(entity.getX(), entity.getY() + 0.5F * entity.getBbHeight() + (entity instanceof EnderDragon ? -3 : 0), entity.getZ());
            Vec3 var7 = this.position();
            Intrinsics.checkNotNullExpressionValue(var7, "position(...)");
            Vec3 var10002 = entity.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
            Vec3 toVec = RangeTool.calculateFiringSolution(var7, targetPos, var10002, this.getDeltaMovement().length(), 0.0);
            if (super.tickCount > 1) {
               Vec3 var10001 = this.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10001, "getDeltaMovement(...)");
               if (!this.distracted) {
                  this.lostTarget = VectorTool.calculateAngle(var10001, toVec) > 135.0 && !this.lostTarget;
               } else {
                  this.lostTarget = false;
               }
               if (!this.lostTarget) {
                  float turnLimit = this.distracted ? 22.0F : RangesKt.coerceIn(6.0F + (super.tickCount - 1) * 0.85F, 6.0F, 18.0F);
                  this.turn(toVec, turnLimit);
                  NativeMissileThrust var8 = NativeMissileThrust.INSTANCE;
                  var10002 = this.getDeltaMovement();
                  Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
                  Vec3 var10003 = this.getLookAngle();
                  Intrinsics.checkNotNullExpressionValue(var10003, "getLookAngle(...)");
                  this.setDeltaMovement(var8.step(var10002, var10003, super.tickCount, 8.8, 0.28));
               }

               if (this.lostTarget) {
                  this.setTargetUUID("none");
               }
            }
         }
      }
   }

   @NotNull
   @Override
   public SoundEvent getSound() {
      Object var10000 = ModSounds.ROCKET_FLY.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (SoundEvent)var10000;
   }

   @Override
   public float getVolume() {
      return 0.4F;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getRU_9M336_MISSILE_MODEL();
   }

   @Nullable
   @Override
   public ResourceLocation getAnimation() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimation(this);
   }

   @Nullable
   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return BasicGeoProjectileEntity.DefaultImpls.getAnimationInstance(this);
   }

   @Nullable
   @Override
   public ResourceLocation getEmissiveTexture() {
      return BasicGeoProjectileEntity.DefaultImpls.getEmissiveTexture(this);
   }

   @Override
   public int getHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getHiddenTicks(this);
   }

   @Override
   public int getFlareHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this);
   }
}
