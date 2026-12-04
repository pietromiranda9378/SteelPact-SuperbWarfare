package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GunGrenadeEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   public GunGrenadeEntity(@NotNull EntityType<? extends GunGrenadeEntity> type, @NotNull Level world) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      super(type, world);
      super.noCulling = true;
   }

   public GunGrenadeEntity(@Nullable Entity entity, @NotNull Level level, float damage, float explosionDamage, float explosionRadius) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.GUN_GRENADE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      super((EntityType<? extends ThrowableItemProjectile>)var10001, entity, level);
      super.noCulling = true;
      this.setDamageValue(damage);
      this.setExplosionDamageValue(explosionDamage);
      this.setExplosionRadiusValue(explosionRadius);
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.GRENADE_40MM.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      if (owner == null || owner.getVehicle() == null || !Intrinsics.areEqual(entity, owner.getVehicle())) {
         RegistryAccess var10001 = this.level().registryAccess();
         Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
         DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, owner), this.getDamageValue());
         if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).invulnerableTime = 0;
         }

         if (super.tickCount > 0 && this.level() instanceof ServerLevel) {
            Vec3 var4 = result.getLocation();
            Intrinsics.checkNotNullExpressionValue(var4, "getLocation(...)");
            this.causeExplode(var4);
         }

         this.discard();
      }
   }

   public void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      Intrinsics.checkNotNullParameter(blockHitResult, "blockHitResult");
      super.onHitBlock(blockHitResult);
      BlockPos resultPos = blockHitResult.getBlockPos();
      BlockState state = this.level().getBlockState(resultPos);
      Block block = state.getBlock();
      if (block instanceof BellBlock) {
         ((BellBlock)block).attemptToRing(this.level(), resultPos, blockHitResult.getDirection());
      }

      if (this.level() instanceof ServerLevel) {
         Vec3 var10001 = blockHitResult.getLocation();
         Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
         this.causeExplode(var10001);
      }

      this.discard();
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.smallTrail();
      }
   }

   @Override
   public boolean isFastMoving() {
      return false;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getGUN_GRENADE_MODEL();
   }

   @Override
   public int getHiddenTicks() {
      return 1;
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
   public int getFlareHiddenTicks() {
      return BasicGeoProjectileEntity.DefaultImpls.getFlareHiddenTicks(this);
   }
}
