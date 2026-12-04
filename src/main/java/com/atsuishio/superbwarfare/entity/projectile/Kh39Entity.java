package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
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

public class Kh39Entity extends MissileProjectile implements BasicGeoProjectileEntity {
   public Kh39Entity(@NotNull EntityType<? extends Kh39Entity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      super.noCulling = true;
      this.setDamageValue(825.0F);
      this.setExplosionDamageValue(135.0F);
      this.setExplosionRadiusValue(12.0F);
      this.distracted = false;
      this.setDurability(25);
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.LARGE_ANTI_GROUND_MISSILE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.largeTrail();
         Level var10000 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         Entity entity = EntityFindUtil.findEntity(var10000, this.getTargetUUID());
         if (!this.distracted) {
            Entity var14 = SeekTool.seekDecoy((Entity)this, 32.0, 90.0);
            if (var14 != null) {
               Entity e = var14;
               int $i$a$_let_Kh39Entity$tick$1 = 0;
               this.setTargetUUID(e.getStringUUID());
               this.distracted = true;
            }
         }

         Vec3 toVec = this.getLookAngle();
         Level level = this.level();
         if (this.guideType == 0) {
            if (!Intrinsics.areEqual(this.getTargetUUID(), "none") && entity != null && level instanceof ServerLevel) {
               if ((!entity.getPassengers().isEmpty() || entity instanceof VehicleEntity)
                  && entity.tickCount % (int)Math.max(0.04 * this.distanceTo(entity), 2.0) == 0) {
                  ((ServerLevel)level)
                     .playSound(
                        null,
                        entity.getOnPos(),
                        entity instanceof Pig ? SoundEvents.PIG_HURT : (SoundEvent)ModSounds.MISSILE_WARNING.get(),
                        SoundSource.PLAYERS,
                        2.0F,
                        1.0F
                     );
               }

               double dis = entity.position().vectorTo(this.position()).horizontalDistance();
               double height = dis > 30.0 ? 0.4 * (dis - 30) : 0.0;
               Vec3 targetPos = new Vec3(entity.getX(), entity.getY() + (entity instanceof EnderDragon ? -2 : 0) + height, entity.getZ());
               Vec3 var15 = this.position();
               Intrinsics.checkNotNullExpressionValue(var15, "position(...)");
               Vec3 var10002 = entity.getDeltaMovement();
               Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
               toVec = RangeTool.calculateFiringSolution(var15, targetPos, var10002, this.getDeltaMovement().length(), 0.0);
            }
         } else if (this.level() instanceof ServerLevel && this.targetPos != null) {
            Vec3 var16 = this.targetPos;
            Intrinsics.checkNotNull(this.targetPos);
            double dis = var16.vectorTo(this.position()).horizontalDistance();
            double height = dis > 30.0 ? 0.4 * (dis - 30) : 0.0;
            Vec3 var17 = this.targetPos;
            Intrinsics.checkNotNull(this.targetPos);
            Vec3 targetPos = var17.add(0.0, height, 0.0);
            Vec3 var18 = this.position();
            Intrinsics.checkNotNullExpressionValue(var18, "position(...)");
            Intrinsics.checkNotNull(targetPos);
            Vec3 var24 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
            toVec = RangeTool.calculateFiringSolution(var18, targetPos, var24, this.getDeltaMovement().length(), 0.0);
         }

         if (super.tickCount > 8) {
            NativeMissileThrust var10001 = NativeMissileThrust.INSTANCE;
            Vec3 var25 = this.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var25, "getDeltaMovement(...)");
            Vec3 var10003 = this.getLookAngle();
            Intrinsics.checkNotNullExpressionValue(var10003, "getLookAngle(...)");
            this.setDeltaMovement(var10001.step(var25, var10003, super.tickCount, 6.8, 0.18));
            Vec3 var19 = this.getLookAngle();
            Intrinsics.checkNotNullExpressionValue(var19, "getLookAngle(...)");
            Intrinsics.checkNotNull(toVec);
            boolean lostTarget = VectorTool.calculateAngle(var19, toVec) > 170.0;
            if (!lostTarget) {
               Intrinsics.checkNotNull(toVec);
               this.turn(toVec, RangesKt.coerceIn((super.tickCount - 8) * 0.5F, 0.0F, 15.0F));
            }
         } else {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.06, 0.0));
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.99, 0.99, 0.99));
         }

         if (super.tickCount == 8) {
            level.playSound(null, BlockPos.containing((Position)this.position()), (SoundEvent)ModSounds.MISSILE_START.get(), SoundSource.PLAYERS, 4.0F, 1.0F);
            if (level instanceof ServerLevel var20) {
               SimpleParticleType var22 = ParticleTypes.CLOUD;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
               ParticleTool.sendParticle(var20, (ParticleOptions)var22, super.xo, super.yo, super.zo, 15, 0.8, 0.8, 0.8, 0.01, true);
               ServerLevel var21 = (ServerLevel)level;
               var22 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
               ParticleTool.sendParticle(var21, (ParticleOptions)var22, super.xo, super.yo, super.zo, 10, 0.8, 0.8, 0.8, 0.01, true);
            }
         }
      }
   }

   @Override
   public float getGravity() {
      return super.tickCount < 8 ? 0.15F : super.getGravity();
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
      return 0.7F;
   }

   @Override
   public float getMaxHealth() {
      return 70.0F;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getKH_39_MODEL();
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
