package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SwarmDroneEntity extends MissileProjectile implements BasicGeoProjectileEntity {
   @Nullable
   private final BasicProjectileAnimationInstance<?> anim;
   private float randomFloat;

   public SwarmDroneEntity(@NotNull EntityType<? extends SwarmDroneEntity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      this.anim = this.level().isClientSide ? new BasicProjectileAnimationInstance((Entity)this, true) : null;
      super.noCulling = true;
      this.setExplosionDamageValue(80.0F);
      this.setExplosionRadiusValue(5.0F);
      this.randomFloat = super.random.nextFloat();
   }

   @Nullable
   public final BasicProjectileAnimationInstance<?> getAnim() {
      return this.anim;
   }

   public final float getRandomFloat() {
      return this.randomFloat;
   }

   public final void setRandomFloat(float var1) {
      this.randomFloat = <set-?>;
   }

   @Override
   public boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      Entity entity = source.getDirectEntity();
      return entity instanceof SwarmDroneEntity && Intrinsics.areEqual(((SwarmDroneEntity)entity).getOwner(), this.getOwner())
         ? false
         : super.hurt(source, amount);
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.SWARM_DRONE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   @Override
   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      if (!(entity instanceof SwarmDroneEntity)) {
         Entity owner = this.getOwner();
         if (owner == null || owner.getVehicle() == null || !Intrinsics.areEqual(entity, owner.getVehicle())) {
            if (this.level() instanceof ServerLevel) {
               Vec3 var10001 = result.getLocation();
               Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
               this.causeExplode(var10001);
            }
         }
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         Level var10000 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         Entity entity = EntityFindUtil.findEntity(var10000, (String)super.entityData.get(MissileProjectile.TARGET_UUID));
         if (!this.distracted) {
            Entity var18 = SeekTool.seekDecoy((Entity)this, 32.0, 90.0);
            if (var18 != null) {
               Entity it = var18;
               int $i$a$_let_SwarmDroneEntity$tick$1 = 0;
               super.entityData.set(MissileProjectile.TARGET_UUID, it.getStringUUID());
               this.distracted = true;
            }
         }

         if (super.tickCount == 1) {
            Level level = this.level();
            if (level instanceof ServerLevel var19) {
               SimpleParticleType var10001 = ParticleTypes.CLOUD;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.CLOUD, "CLOUD");
               ParticleTool.sendParticle(var19, (ParticleOptions)var10001, super.xo, super.yo, super.zo, 15, 0.8, 0.8, 0.8, 0.01, true);
               ServerLevel var20 = (ServerLevel)level;
               var10001 = ParticleTypes.CAMPFIRE_COSY_SMOKE;
               Intrinsics.checkNotNullExpressionValue(ParticleTypes.CAMPFIRE_COSY_SMOKE, "CAMPFIRE_COSY_SMOKE");
               ParticleTool.sendParticle(var20, (ParticleOptions)var10001, super.xo, super.yo, super.zo, 10, 0.8, 0.8, 0.8, 0.01, true);
            }
         }

         Entity owner = this.getOwner();
         if (super.tickCount > 10 && owner != null) {
            Vec3 targetPos = null;
            if (this.guideType == 0 && entity != null) {
               Vec3 targetVec = new Vec3(entity.getDeltaMovement().x, 0.0, entity.getDeltaMovement().z);
               targetPos = entity.getEyePosition().add(targetVec);
               this.targetPos = targetPos;
            } else if (this.targetPos != null) {
               targetPos = this.targetPos;
            } else {
               BlockHitResult result = owner.level()
                  .clip(new ClipContext(owner.getEyePosition(), owner.getEyePosition().add(owner.getLookAngle().scale(512.0)), Block.OUTLINE, Fluid.ANY, owner));
               targetPos = result.getLocation();
            }

            if (super.tickCount % 5 == 0) {
               this.randomFloat = 2 * (super.random.nextFloat() - 0.5F);
            }

            double dis = this.position().vectorTo(owner.position()).horizontalDistance();
            double dis2 = this.position().distanceToSqr(targetPos);
            double disShooter = owner.position().vectorTo(targetPos).horizontalDistance();
            double randomPos = (float)Math.cos((float)RangesKt.coerceIn(dis / disShooter, 0.0, 1.0) * 1.5F * (float) Math.PI) * dis * 4 * this.randomFloat;
            Vec3 toVec = this.position()
               .vectorTo(targetPos)
               .add(new Vec3(-randomPos, Math.abs((float)randomPos) * 0.02, randomPos).scale(1 - Mth.clamp(0.02 * (super.tickCount - 20), 0.0, 1.0)))
               .normalize();
            Intrinsics.checkNotNull(toVec);
            this.turn(toVec, 90.0F);
            this.setDeltaMovement(this.getDeltaMovement().add(this.position().vectorTo(targetPos).normalize().scale(0.1)));
            if (dis2 < 1.0) {
               if (this.level() instanceof ServerLevel) {
                  Vec3 var22 = this.position();
                  Intrinsics.checkNotNullExpressionValue(var22, "position(...)");
                  this.causeExplode(var22);
               }

               this.discard();
            }

            this.setDeltaMovement(this.getDeltaMovement().multiply(0.55, 0.55, 0.55));
         } else {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.97, 0.97, 0.97));
         }

         if (super.tickCount > 13) {
            this.setDeltaMovement(this.getDeltaMovement().add(this.getLookAngle()));
         }
      }
   }

   @NotNull
   @Override
   public SoundEvent getSound() {
      Object var10000 = ModSounds.DRONE_ENGINE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (SoundEvent)var10000;
   }

   @Override
   public float getVolume() {
      return 0.6F;
   }

   @Override
   public float getMaxHealth() {
      return 4.0F;
   }

   public final void setRotate(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      double d0 = vec3.horizontalDistance();
      this.setYRot((float)(-Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI));
      this.setXRot((float)(-Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI));
      super.yRotO = this.getYRot();
      super.xRotO = this.getXRot();
   }

   @Override
   public void shoot(double pX, double pY, double pZ, float pVelocity, float pInaccuracy) {
      Vec3 vec3 = new Vec3(pX, pY, pZ)
         .normalize()
         .add(
            super.random.triangle(0.0, 0.0172275 * pInaccuracy),
            super.random.triangle(0.0, 0.0172275 * pInaccuracy),
            super.random.triangle(0.0, 0.0172275 * pInaccuracy)
         )
         .scale(pVelocity);
      this.setDeltaMovement(vec3);
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return (ResourceLocation)BedrockModelLoader.INSTANCE.getSWARM_DRONE_MA().getFirst();
   }

   @Nullable
   @Override
   public BasicProjectileAnimationInstance<?> getAnimationInstance() {
      return this.anim;
   }

   @NotNull
   @Override
   public ResourceLocation getAnimation() {
      return (ResourceLocation)BedrockModelLoader.INSTANCE.getSWARM_DRONE_MA().getSecond();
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
