package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.client.particle.CustomSmokeOption;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class M18SmokeGrenadeEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   private int count;
   private int fuse;
   private float red;
   private float green;
   private float blue;

   public final float getRed() {
      return this.red;
   }

   public final float getGreen() {
      return this.green;
   }

   public final float getBlue() {
      return this.blue;
   }

   public M18SmokeGrenadeEntity(@NotNull EntityType<? extends M18SmokeGrenadeEntity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      this.count = 8;
      this.fuse = 100;
      this.red = 1.0F;
      this.green = 1.0F;
      this.blue = 1.0F;
      super.noCulling = true;
   }

   public M18SmokeGrenadeEntity(@NotNull EntityType<? extends M18SmokeGrenadeEntity> type, double x, double y, double z, @NotNull Level world) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      super(type, x, y, z, world);
      this.count = 8;
      this.fuse = 100;
      this.red = 1.0F;
      this.green = 1.0F;
      this.blue = 1.0F;
      super.noCulling = true;
   }

   public M18SmokeGrenadeEntity(@Nullable LivingEntity entity, @NotNull Level level, int fuse) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.M18_SMOKE_GRENADE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      super((EntityType<? extends ThrowableItemProjectile>)var10001, (Entity)entity, level);
      this.count = 8;
      this.fuse = 100;
      this.red = 1.0F;
      this.green = 1.0F;
      this.blue = 1.0F;
      super.noCulling = true;
      this.fuse = fuse;
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      compound.putFloat("Fuse", this.fuse);
      compound.putInt("Count", this.count);
      compound.putFloat("RColor", this.red);
      compound.putFloat("GColor", this.green);
      compound.putFloat("BColor", this.blue);
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      if (compound.contains("Fuse")) {
         this.fuse = compound.getInt("Fuse");
      }

      if (compound.contains("Count")) {
         this.count = Mth.clamp(compound.getInt("Count"), 1, 64);
      }

      if (compound.contains("RColor")) {
         this.red = compound.getFloat("RColor");
      }

      if (compound.contains("GColor")) {
         this.green = compound.getFloat("GColor");
      }

      if (compound.contains("BColor")) {
         this.blue = compound.getFloat("BColor");
      }
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.M18_SMOKE_GRENADE.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   @Override
   protected void onHit(@NotNull HitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      if (result.getType() != Type.MISS && FarProjectileSimulation.isBelowBedrock(this.level(), result.getLocation().y)) {
         this.discard();
      } else {
         Type var10000 = result.getType();
         switch (var10000 == null ? -1 : M18SmokeGrenadeEntity.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
            case 1:
            default:
               break;
            case 2:
               BlockHitResult blockResult = (BlockHitResult)result;
               BlockPos resultPos = blockResult.getBlockPos();
               BlockState state = this.level().getBlockState(resultPos);
               Block block = state.getBlock();
               SoundEvent event = block.getSoundType(state, (LevelReader)this.level(), resultPos, (Entity)this).getBreakSound();
               double speed = this.getDeltaMovement().length();
               if (speed > 0.1) {
                  float volume = Math.min(4.0F, (float)speed / 4.0F + 0.5F);
                  this.level()
                     .playSound(null, result.getLocation().x, result.getLocation().y, result.getLocation().z, event, SoundSource.AMBIENT, volume, 1.0F);
               }

               Direction var14 = blockResult.getDirection();
               Intrinsics.checkNotNullExpressionValue(var14, "getDirection(...)");
               this.bounce(var14);
               if (block instanceof BellBlock) {
                  ((BellBlock)block).attemptToRing(this.level(), resultPos, blockResult.getDirection());
               }
               break;
            case 3:
               EntityHitResult entityResult = (EntityHitResult)result;
               Entity entity = entityResult.getEntity();
               Entity owner = this.getOwner();
               if (Intrinsics.areEqual(entity, owner) || Intrinsics.areEqual(entity, this.getVehicle())) {
                  return;
               }

               double speedE = this.getDeltaMovement().length();
               if (speedE > 0.1) {
                  if (owner instanceof LivingEntity && owner instanceof ServerPlayer) {
                     ((ServerPlayer)owner)
                        .level()
                        .playSound(null, ((ServerPlayer)owner).blockPosition(), (SoundEvent)ModSounds.INDICATION.get(), SoundSource.VOICE, 1.0F, 1.0F);
                     MinecraftUtil.sendPacketTo((Player)owner, new ClientIndicatorMessage(0, 5));
                  }

                  entity.hurt(entity.damageSources().thrown((Entity)this, owner), 1.0F);
               }

               Direction var10001 = Direction.getNearest(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z()).getOpposite();
               Intrinsics.checkNotNullExpressionValue(var10001, "getOpposite(...)");
               this.bounce(var10001);
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.25, 1.0, 0.25));
         }
      }
   }

   private final void bounce(Direction direction) {
      Axis var10000 = direction.getAxis();
      switch (var10000 == null ? -1 : M18SmokeGrenadeEntity.WhenMappings.$EnumSwitchMapping$1[var10000.ordinal()]) {
         case 1:
            this.setDeltaMovement(this.getDeltaMovement().multiply(-0.5, 0.75, 0.75));
            break;
         case 2:
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.75, -0.25, 0.75));
            if (this.getDeltaMovement().y() < this.getGravity()) {
               this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            }
            break;
         case 3:
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.75, 0.75, -0.5));
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   @Override
   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         this.fuse += -1;
         if (super.tickCount > 200) {
            this.discard();
         }

         if (this.fuse == -20) {
            this.releaseSmoke();
         }

         Level level = this.level();
         if (this.fuse == 0) {
            level.playSound(null, (Entity)this, (SoundEvent)ModSounds.SM0KE_GRENADE_RELEASE.get(), this.getSoundSource(), 2.0F, 1.0F);
         }

         if (this.fuse <= 0 && super.tickCount % 2 == 0 && level instanceof ServerLevel) {
            ParticleTool.sendParticle(
               (ServerLevel)level,
               new CustomSmokeOption(this.red, this.green, this.blue),
               this.getX(),
               this.getY() + this.getBbHeight(),
               this.getZ(),
               8,
               0.075,
               0.01,
               0.075,
               0.08,
               true
            );
         }

         if (this.isInFluidType()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.75));
         }

         if (level instanceof ServerLevel var10000) {
            SimpleParticleType var10001 = ParticleTypes.SMOKE;
            Intrinsics.checkNotNullExpressionValue(ParticleTypes.SMOKE, "SMOKE");
            ParticleTool.sendParticle(var10000, (ParticleOptions)var10001, super.xo, super.yo, super.zo, 1, 0.0, 0.0, 0.0, 0.01, true);
         }
      }
   }

   public final void releaseSmoke() {
      Vec3 vec3 = new Vec3(1.0, 0.05, 0.0);
      int i = 0;

      for (int var3 = this.count; i < var3; i++) {
         Object var10002 = ModEntities.SMOKE_DECOY.get();
         Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
         var10002 = (EntityType)var10002;
         Level var10003 = this.level();
         Intrinsics.checkNotNullExpressionValue(var10003, "level(...)");
         SmokeDecoyEntity decoy = new SmokeDecoyEntity((EntityType<? extends SmokeDecoyEntity>)var10002, var10003, false);
         decoy.setPos(this.getX(), this.getY() + this.getBbHeight(), this.getZ());
         Entity var10001 = (Entity)this;
         var10002 = vec3.yRot(i * (360.0F / this.count) * (float) (Math.PI / 180.0));
         Intrinsics.checkNotNullExpressionValue(var10002, "yRot(...)");
         decoy.decoyShoot(var10001, (Vec3)var10002, 1.5F, 5.0F);
         this.level().addFreshEntity(decoy);
      }
   }

   @Override
   public float getGravity() {
      return 0.07F;
   }

   @NotNull
   public final M18SmokeGrenadeEntity setColor(float r, float g, float b) {
      this.red = r;
      this.green = g;
      this.blue = b;
      return this;
   }

   @Override
   public boolean isFastMoving() {
      return false;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getM18_SMOKE_GRENADE_MODEL();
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

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$1;

      static {
         int[] var0 = new int[Type.values().length];

         try {
            var0[Type.MISS.ordinal()] = 1;
         } catch (NoSuchFieldError var7) {
         }

         try {
            var0[Type.BLOCK.ordinal()] = 2;
         } catch (NoSuchFieldError var6) {
         }

         try {
            var0[Type.ENTITY.ordinal()] = 3;
         } catch (NoSuchFieldError var5) {
         }

         $EnumSwitchMapping$0 = var0;
         var0 = new int[Axis.values().length];

         try {
            var0[Axis.X.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[Axis.Y.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[Axis.Z.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$1 = var0;
      }
   }
}
