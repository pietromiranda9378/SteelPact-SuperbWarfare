package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(value = Dist.CLIENT, _interface = ItemSupplier.class)
public class TaserBulletEntity extends AbstractArrow implements BasicGeoProjectileEntity, CustomDamageProjectile {
   @Nullable
   private Vec3 initialPos;
   private float damage;
   private int volt;
   private int wireLength;
   private boolean stopped;

   public TaserBulletEntity(@NotNull EntityType<? extends TaserBulletEntity> type, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super(type, level);
      this.damage = 1.0F;
      super.noCulling = true;
   }

   public final int getVolt() {
      return this.volt;
   }

   public final void setVolt(int var1) {
      this.volt = <set-?>;
   }

   public final int getWireLength() {
      return this.wireLength;
   }

   public final void setWireLength(int var1) {
      this.wireLength = <set-?>;
   }

   public final float getDamage() {
      return this.damage;
   }

   @Override
   public void setDamage(float damage) {
      this.damage = damage;
   }

   @NotNull
   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      Packet var10000 = NetworkHooks.getEntitySpawningPacket((Entity)this);
      Intrinsics.checkNotNullExpressionValue(var10000, "getEntitySpawningPacket(...)");
      return var10000;
   }

   public void playerTouch(@NotNull Player pEntity) {
      Intrinsics.checkNotNullParameter(pEntity, "pEntity");
   }

   @NotNull
   protected ItemStack getPickupItem() {
      ItemStack var10000 = ItemStack.EMPTY;
      Intrinsics.checkNotNullExpressionValue(ItemStack.EMPTY, "EMPTY");
      return var10000;
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      if (owner == null || owner.getVehicle() == null || !Intrinsics.areEqual(entity, owner.getVehicle())) {
         if (owner instanceof ServerPlayer) {
            ((ServerPlayer)owner)
               .level()
               .playSound(null, ((ServerPlayer)owner).blockPosition(), (SoundEvent)ModSounds.INDICATION.get(), SoundSource.VOICE, 1.0F, 1.0F);
            MinecraftUtil.sendPacketTo((Player)owner, new ClientIndicatorMessage(0, 5));
         }

         if (entity instanceof LivingEntity) {
            ((LivingEntity)entity).invulnerableTime = 0;
            RegistryAccess var10001 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeShockDamage(var10001, owner), this.damage);
            if (entity instanceof Player && ((Player)entity).isCreative()) {
               return;
            }

            Level level = ((LivingEntity)entity).level();
            if (level instanceof ServerLevel) {
               if (entity instanceof Creeper) {
                  ((Creeper)entity).thunderHit((ServerLevel)level, new LightningBolt(EntityType.LIGHTNING_BOLT, level));
               } else {
                  ((LivingEntity)entity).addEffect(new MobEffectInstance((MobEffect)ModMobEffects.SHOCK.get(), 100 + this.volt * 30, this.volt), owner);
               }
            }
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
   }

   public void tick() {
      super.tick();
      if (!this.isRemoved()) {
         if (super.tickCount == 1) {
            this.initialPos = this.position();
         }

         if (this.initialPos != null) {
            Vec3 var10000 = this.position();
            Vec3 var10001 = this.initialPos;
            Intrinsics.checkNotNull(this.initialPos);
            if (var10000.distanceTo(var10001) > 10 + 4 * this.wireLength && !this.stopped) {
               this.stopped = true;
               this.setDeltaMovement(new Vec3(0.0, 0.0, 0.0));
            }
         }

         if (super.tickCount > 200) {
            this.discard();
         }
      }
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getTASER_BULLET_MODEL();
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
