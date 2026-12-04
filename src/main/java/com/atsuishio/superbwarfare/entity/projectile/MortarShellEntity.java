package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.resource.BedrockModelLoader;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MortarShellEntity extends FastThrowableProjectile implements BasicGeoProjectileEntity {
   @Nullable
   private MortarShellEntity.Type type;
   @NotNull
   private Potion potion;
   @NotNull
   private final Set<MobEffectInstance> effects;

   @Override
   public boolean farProjectileUsesLoadedFlight() {
      return this.type == MortarShellEntity.Type.NORMAL;
   }

   @Override
   public int farProjectileLookAheadTicks() {
      return this.type == MortarShellEntity.Type.WP ? 8 : 0;
   }

   public MortarShellEntity(@NotNull EntityType<? extends MortarShellEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this.type = MortarShellEntity.Type.NORMAL;
      Potion var10001 = Potions.EMPTY;
      Intrinsics.checkNotNullExpressionValue(Potions.EMPTY, "EMPTY");
      this.potion = var10001;
      this.effects = new HashSet<>();
      super.noCulling = true;
      this.setDamageValue(60.0F);
      this.setExplosionDamageValue(100.0F);
      this.setExplosionRadiusValue(8.0F);
   }

   public MortarShellEntity(@NotNull EntityType<? extends MortarShellEntity> type, double x, double y, double z, @NotNull Level level, float gravity) {
      super(type, x, y, z, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      this.type = MortarShellEntity.Type.NORMAL;
      Potion var10001 = Potions.EMPTY;
      Intrinsics.checkNotNullExpressionValue(Potions.EMPTY, "EMPTY");
      this.potion = var10001;
      this.effects = new HashSet<>();
      super.noCulling = true;
      this.setDamageValue(60.0F);
      this.setExplosionDamageValue(100.0F);
      this.setExplosionRadiusValue(8.0F);
      this.setGravityValue(gravity);
   }

   public MortarShellEntity(@Nullable LivingEntity entity, @NotNull Level level, float damage, float explosionDamage, float explosionRadius) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.MORTAR_SHELL.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      super((EntityType<? extends ThrowableItemProjectile>)var10001, (Entity)entity, level);
      this.type = MortarShellEntity.Type.NORMAL;
      var10001 = Potions.EMPTY;
      Intrinsics.checkNotNullExpressionValue(Potions.EMPTY, "EMPTY");
      this.potion = (Potion)var10001;
      this.effects = new HashSet<>();
      super.noCulling = true;
      this.setDamageValue(damage);
      this.setExplosionDamageValue(explosionDamage);
      this.setExplosionRadiusValue(explosionRadius);
   }

   public final void setEffectsFromItem(@NotNull ItemStack pStack) {
      Intrinsics.checkNotNullParameter(pStack, "pStack");
      if (pStack.is((Item)ModItems.POTION_MORTAR_SHELL.get())) {
         this.potion = PotionUtils.getPotion(pStack);
         List collection = PotionUtils.getCustomEffects(pStack);
         if (!collection.isEmpty()) {
            for (MobEffectInstance instance : (java.util.List<MobEffectInstance>)(collection)) {
               this.effects.add(new MobEffectInstance(instance));
            }
         }
      } else if (pStack.is((Item)ModItems.MORTAR_SHELL.get())) {
         this.potion = Potions.EMPTY;
         this.effects.clear();
      }
   }

   public final void setType(@Nullable MortarShellEntity.Type type) {
      this.type = type;
   }

   @Override
   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.addAdditionalSaveData(compound);
      if (this.potion != Potions.EMPTY) {
         compound.putString("Potion", String.valueOf(Objects.requireNonNullElse(ForgeRegistries.POTIONS.getKey(this.potion), "empty")));
      }

      if (!this.effects.isEmpty()) {
         ListTag list = new ListTag();

         for (MobEffectInstance instance : this.effects) {
            list.add(instance.save(new CompoundTag()));
         }

         compound.put("CustomPotionEffects", (Tag)list);
      }
   }

   @Override
   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      super.readAdditionalSaveData(compound);
      if (compound.contains("Potion", 8)) {
         this.potion = PotionUtils.getPotion(compound);
      }

      Set var10000 = this.effects;
      List var10001 = PotionUtils.getCustomEffects(compound);
      Intrinsics.checkNotNullExpressionValue(var10001, "getCustomEffects(...)");
      var10000.addAll(var10001);
   }

   @NotNull
   protected Item getDefaultItem() {
      Object var10000 = ModItems.MORTAR_SHELL.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (Item)var10000;
   }

   @Override
   public boolean bodiesPassOnStep(int step) {
      return step <= 1;
   }

   public void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      Entity owner = this.getOwner();
      if (owner == null || owner.getVehicle() == null || !Intrinsics.areEqual(entity, owner.getVehicle())) {
         if (this.level() instanceof ServerLevel && super.tickCount > 1) {
            if (owner instanceof ServerPlayer) {
               ((ServerPlayer)owner)
                  .level()
                  .playSound(null, ((ServerPlayer)owner).blockPosition(), (SoundEvent)ModSounds.INDICATION.get(), SoundSource.VOICE, 1.0F, 1.0F);
               MinecraftUtil.sendPacketTo((Player)owner, new ClientIndicatorMessage(0, 5));
            }

            RegistryAccess var10001 = this.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeProjectileHitDamage(var10001, (Entity)this, owner), this.getDamageValue());
            if (this.type == MortarShellEntity.Type.WP) {
               if (owner != null) {
                  int $i$a$_let_MortarShellEntity$onHitEntity$1 = 0;
                  Vec3 var6 = result.getLocation();
                  Intrinsics.checkNotNullExpressionValue(var6, "getLocation(...)");
                  this.findNearEntity(var6, owner);
               }
            }

            if (this.level() instanceof ServerLevel) {
               Vec3 var7 = result.getLocation();
               Intrinsics.checkNotNullExpressionValue(var7, "getLocation(...)");
               this.causeExplode(var7);
               Level var8 = this.level();
               Intrinsics.checkNotNullExpressionValue(var8, "level(...)");
               Vec3 var10002 = result.getLocation();
               Intrinsics.checkNotNullExpressionValue(var10002, "getLocation(...)");
               this.createAreaCloud(var8, var10002);
            }

            this.discard();
         }
      }
   }

   public void onHitBlock(@NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitBlock(result);
      BlockPos resultPos = result.getBlockPos();
      BlockState state = this.level().getBlockState(resultPos);
      Block block = state.getBlock();
      if (block instanceof BellBlock) {
         ((BellBlock)block).attemptToRing(this.level(), resultPos, result.getDirection());
      }

      if (this.type == MortarShellEntity.Type.WP && this.getOwner() != null) {
         Vec3 var10001 = result.getLocation();
         Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
         Entity var10002 = this.getOwner();
         Intrinsics.checkNotNull(var10002);
         this.findNearEntity(var10001, var10002);
      }

      if (!this.level().isClientSide() && super.tickCount > 1) {
         Vec3 var5 = result.getLocation();
         Intrinsics.checkNotNullExpressionValue(var5, "getLocation(...)");
         this.causeExplode(var5);
         Level var6 = this.level();
         Intrinsics.checkNotNullExpressionValue(var6, "level(...)");
         Vec3 var7 = result.getLocation();
         Intrinsics.checkNotNullExpressionValue(var7, "getLocation(...)");
         this.createAreaCloud(var6, var7);
      }

      this.discard();
   }

   public final void findNearEntity(@NotNull Vec3 pos, @NotNull Entity shooter) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(shooter, "shooter");
      if (this.level() instanceof ServerLevel) {
         for (Entity e : new SeekTool.Builder(shooter).withinRange(pos, this.getExplosionRadiusValue()).notItsVehicle().baseFilter().noVehicle().build()) {
            double dis = pos.distanceTo(e.position());
            if (e instanceof LivingEntity && this.checkNoClip(e, pos)) {
               if (e instanceof Player && ((Player)e).isCreative()) {
                  return;
               }

               if (!((LivingEntity)e).level().isClientSide()) {
                  ((LivingEntity)e)
                     .addEffect(
                        new MobEffectInstance(
                           (MobEffect)ModMobEffects.PHOSPHORUS_FIRE.get(), (int)(300 - 30 * dis), (int)Math.max(this.getExplosionRadiusValue() - dis, 0.0)
                        ),
                        this.getOwner()
                     );
               }
            }
         }
      }
   }

   @Override
   public void tick() {
      Level level = this.level();
      if (FarProjectileSimulation.isBelowBedrock((Entity)this)) {
         this.discard();
      } else {
         if (super.tickCount > this.getLife() && level instanceof ServerLevel) {
            Vec3 var10002 = this.position();
            Intrinsics.checkNotNullExpressionValue(var10002, "position(...)");
            this.createAreaCloud(level, var10002);
         }

         super.tick();
         if (!this.isRemoved()) {
            if (this.getDeltaMovement().lengthSqr() > 25.0) {
               this.mediumTrail();
            }

            if (this.type == MortarShellEntity.Type.WP) {
               BlockHitResult hitResult = this.level()
                  .clip(
                     new ClipContext(
                        this.position(),
                        this.position().add(this.getDeltaMovement().scale(8.0)),
                        net.minecraft.world.level.ClipContext.Block.VISUAL,
                        Fluid.ANY,
                        (Entity)this
                     )
                  );
               if (hitResult.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                  this.releaseWp(this.getOwner());
               }
            }
         }
      }
   }

   private final void releaseWp(Entity shooter) {
      Level level = this.level();
      if (level instanceof ServerLevel) {
         Vec3 var10001 = this.position();
         Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
         ParticleTool.spawnMediumExplosionParticles$default(level, var10001, false, 4, null);
         byte var3 = 31;

         for (int var4 = 0; var4 < var3; var4++) {
            int $i$a$_repeat_MortarShellEntity$releaseWp$1 = 0;
            WhitePhosphorusProjectileEntity whitePhosphorusProjectileEntity = new WhitePhosphorusProjectileEntity(shooter, level);
            whitePhosphorusProjectileEntity.setPos(this.position().x, this.position().y, this.position().z);
            whitePhosphorusProjectileEntity.shoot(
               this.getDeltaMovement().x,
               this.getDeltaMovement().y,
               this.getDeltaMovement().z,
               (float)(super.random.nextFloat() * 0.05F + 0.1F * this.getDeltaMovement().length()),
               35.0F
            );
            ((ServerLevel)level).addFreshEntity((Entity)whitePhosphorusProjectileEntity);
         }

         this.discard();
      }
   }

   @NotNull
   @Override
   public CustomExplosion.Builder buildExplosion(@NotNull Vec3 vec3) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      return super.buildExplosion(vec3).damageMultiplier(1.25F);
   }

   public final void createAreaCloud(@NotNull Level level, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(pos, "pos");
      if (this.potion != Potions.EMPTY) {
         AreaEffectCloud cloud = new AreaEffectCloud(level, pos.x, pos.y, pos.z);
         cloud.setPotion(this.potion);
         cloud.setDuration((int)this.getExplosionDamageValue());
         cloud.setRadius(this.getExplosionRadiusValue());
         Entity owner = this.getOwner();
         if (owner instanceof LivingEntity) {
            cloud.setOwner((LivingEntity)owner);
         }

         level.addFreshEntity((Entity)cloud);
      }
   }

   @NotNull
   @Override
   public SoundEvent getSound() {
      Object var10000 = ModSounds.SHELL_FLY.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (SoundEvent)var10000;
   }

   @Override
   public float getVolume() {
      return 0.06F;
   }

   @NotNull
   @Override
   public ResourceLocation getModel() {
      return BedrockModelLoader.INSTANCE.getMORTAR_SHELL_MODEL();
   }

   @Override
   public boolean smoothsBallisticFlight() {
      return this.motionSyncMode() != FastThrowableProjectile.MotionSyncMode.NONE;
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

      public static enum Type {
      NORMAL,
      WP;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      @NotNull
      public static EnumEntries<MortarShellEntity.Type> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final MortarShellEntity.Type[] $values() {
         return new MortarShellEntity.Type[]{NORMAL, WP};
      }
   }
}
