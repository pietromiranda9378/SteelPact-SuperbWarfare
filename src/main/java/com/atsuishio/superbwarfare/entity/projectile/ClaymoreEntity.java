package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModifier;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData;
import java.util.Optional;
import java.util.UUID;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ClaymoreEntity extends Entity implements OwnableEntity {
   @NotNull
   public static final ClaymoreEntity.Companion Companion = new ClaymoreEntity.Companion(null);
   @JvmField
   @NotNull
   protected static final EntityDataAccessor<Optional<UUID>> OWNER_UUID;
   @JvmField
   @NotNull
   protected static final EntityDataAccessor<String> LAST_ATTACKER_UUID;
   @JvmField
   @NotNull
   public static final EntityDataAccessor<Float> HEALTH;
   @NotNull
   private static final DamageModifier DAMAGE_MODIFIER = DamageModifier.Companion
      .createDefaultModifier()
      .multiply(0.2F, ModDamageTypes.CUSTOM_EXPLOSION)
      .multiply(0.2F, ModDamageTypes.MINE)
      .multiply(0.2F, ModDamageTypes.PROJECTILE_EXPLOSION);

   public ClaymoreEntity(@NotNull EntityType<ClaymoreEntity> type, @NotNull Level level) {
      super(type, level);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(level, "level");
      super.noCulling = true;
   }

   public ClaymoreEntity(@Nullable LivingEntity owner, @NotNull Level level) {
      Intrinsics.checkNotNullParameter(level, "level");
      Object var10001 = ModEntities.CLAYMORE.get();
      Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
      this((EntityType<ClaymoreEntity>)var10001, level);
      if (owner != null) {
         this.setOwnerUUID(owner.getUUID());
      }
   }

   protected void defineSynchedData() {
      super.entityData.define(OWNER_UUID, Optional.empty());
      super.entityData.define(LAST_ATTACKER_UUID, "undefined");
      super.entityData.define(HEALTH, 10.0F);
   }

   public boolean isPickable() {
      return !this.isRemoved();
   }

   public boolean hurt(@NotNull DamageSource source, float amount) {
      Intrinsics.checkNotNullParameter(source, "source");
      float amountx = DAMAGE_MODIFIER.compute(source, amount);
      if (source.getEntity() != null) {
         SynchedEntityData var10000 = super.entityData;
         EntityDataAccessor var10001 = LAST_ATTACKER_UUID;
         Entity var10002 = source.getEntity();
         Intrinsics.checkNotNull(var10002);
         var10000.set(var10001, var10002.getStringUUID());
      }

      Level level = (Level)this.level();
      if (level instanceof ServerLevel var5) {
         Object var6 = ModParticleTypes.FIRE_STAR.get();
         Intrinsics.checkNotNullExpressionValue(var6, "get(...)");
         ParticleTool.sendParticle(var5, (ParticleOptions)var6, this.getX(), this.getY() + 0.2, this.getZ(), 2, 0.02, 0.02, 0.02, 0.1, false);
      }

      level.playSound(null, this.getOnPos(), (SoundEvent)ModSounds.HIT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      super.entityData.set(HEALTH, ((Number)super.entityData.get(HEALTH)).floatValue() - amountx);
      return super.hurt(source, amountx);
   }

   public final void setOwnerUUID(@Nullable UUID pUuid) {
      super.entityData.set(OWNER_UUID, Optional.ofNullable(pUuid));
   }

   @Nullable
   public UUID getOwnerUUID() {
      return (UUID)((Optional)super.entityData.get(OWNER_UUID)).orElse(null);
   }

   public final boolean isOwnedBy(@Nullable LivingEntity pEntity) {
      return pEntity == this.getOwner();
   }

   public void addAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      Object var10002 = super.entityData.get(HEALTH);
      Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
      compound.putFloat("Health", ((Number)var10002).floatValue());
      compound.putString("LastAttacker", (String)super.entityData.get(LAST_ATTACKER_UUID));
      if (this.getOwnerUUID() != null) {
         var10002 = this.getOwnerUUID();
         Intrinsics.checkNotNull(var10002);
         compound.putUUID("Owner", (UUID)var10002);
      }
   }

   public void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      if (compound.contains("Health")) {
         super.entityData.set(HEALTH, compound.getFloat("Health"));
      }

      if (compound.contains("LastAttacker")) {
         super.entityData.set(LAST_ATTACKER_UUID, compound.getString("LastAttacker"));
      }

      UUID uuid = null;
      if (compound.hasUUID("Owner")) {
         uuid = compound.getUUID("Owner");
      } else {
         String s = compound.getString("Owner");

         try {
            UUID var10000;
            if (this.getServer() == null) {
               var10000 = UUID.fromString(s);
            } else {
               MinecraftServer var8 = this.getServer();
               Intrinsics.checkNotNull(var8);
               var10000 = OldUsersConverter.convertMobOwnerIfNecessary(var8, s);
            }

            uuid = var10000;
         } catch (Exception var6) {
            Mod.LOGGER.error("Couldn't load owner UUID of {}: {}", this, var6);
            uuid = null;
         }
      }

      if (uuid != null) {
         try {
            this.setOwnerUUID(uuid);
         } catch (Throwable var5) {
         }
      }
   }

   @NotNull
   public InteractionResult interact(@NotNull Player player, @NotNull InteractionHand hand) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(hand, "hand");
      if (this.isOwnedBy((LivingEntity)player) && player.isShiftKeyDown()) {
         if (!this.level().isClientSide()) {
            this.discard();
         }

         if (!player.getAbilities().instabuild) {
            ItemHandlerHelper.giveItemToPlayer(player, new ItemStack((ItemLike)ModItems.CLAYMORE_MINE.get()));
         }
      }

      InteractionResult var10000 = InteractionResult.sidedSuccess(this.level().isClientSide());
      Intrinsics.checkNotNullExpressionValue(var10000, "sidedSuccess(...)");
      return var10000;
   }

   public void tick() {
      super.tick();
      Level level = (Level)this.level();
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      if (super.tickCount >= 12000 && !this.level().isClientSide()) {
         this.discard();
      }

      if (super.tickCount >= 40) {
         Vec3 center = new Vec3(x + 1.5 * this.getLookAngle().x, y + 1.5 * this.getLookAngle().y, z + 1.5 * this.getLookAngle().z);

         for (Entity target : level.getEntitiesOfClass(Entity.class, new AABB(center, center).inflate(1.25), _a0 -> ClaymoreEntity.tick$lambda$0((Entity)_a0))) {
            boolean var16;
            label92: {
               if (this.getOwner() != target
                  && (target instanceof LivingEntity || target instanceof VehicleEntity)
                  && !(target instanceof TargetEntity)
                  && (!(target instanceof Player) || !((Player)target).isCreative() && !((Player)target).isSpectator())
                  && !target.isShiftKeyDown()) {
                  if ((Boolean)ExplosionConfig.FRIENDLY_MINES.get()) {
                     if (this.getOwner() == null) {
                        var16 = true;
                     } else {
                        label105: {
                           if (!Intrinsics.areEqual(this.getOwner(), target)) {
                              LivingEntity var15 = this.getOwner();
                              Intrinsics.checkNotNull(var15);
                              if (!var15.isAlliedTo(target)) {
                                 var16 = true;
                                 break label105;
                              }
                           }

                           var16 = false;
                        }
                     }
                  } else {
                     label104: {
                        label75: {
                           if (this.getOwner() != null && !Intrinsics.areEqual(this.getOwner(), target)) {
                              LivingEntity var10000 = this.getOwner();
                              Intrinsics.checkNotNull(var10000);
                              if (!var10000.isAlliedTo(target)) {
                                 break label75;
                              }
                           }

                           if (target.getTeam() != null && !TDMSavedData.Companion.enabledTDM(target)) {
                              var16 = false;
                              break label104;
                           }
                        }

                        var16 = true;
                     }
                  }

                  if (var16) {
                     var16 = true;
                     break label92;
                  }
               }

               var16 = false;
            }

            boolean condition = var16;
            if (condition) {
               Level var17 = (Level)this.level();
               Vec3 var10001 = this.position();
               Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
               ParticleTool.spawnMediumExplosionParticles$default(var17, var10001, false, 4, null);
               this.discard();
               Mod.Companion.queueServerWork(1, () -> ClaymoreEntity.tick$lambda$2(level, this));
               break;
            }
         }
      }

      this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.03, 0.0));
      if (!this.level().noCollision(this.getBoundingBox())) {
         this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
      }

      this.move(MoverType.SELF, this.getDeltaMovement());
      float f = 0.98F;
      if (this.onGround()) {
         BlockPos pos = this.getBlockPosBelowThatAffectsMyMovement();
         f = this.level().getBlockState(pos).getFriction((LevelReader)this.level(), pos, this) * 0.98F;
      }

      this.setDeltaMovement(this.getDeltaMovement().multiply(f, 0.98, f));
      if (this.onGround()) {
         this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, -0.9, 1.0));
      }

      if (((Number)super.entityData.get(HEALTH)).floatValue() <= 0.0F) {
         this.destroy();
      }

      this.refreshDimensions();
   }

   public final void destroy() {
      if (this.level() instanceof ServerLevel) {
         Level var10000 = (Level)this.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         Entity attacker = EntityFindUtil.findEntity(var10000, (String)super.entityData.get(LAST_ATTACKER_UUID));
         CustomExplosion.Builder var2;
         Entity var10002 = attacker;
         if (attacker == null) {
            var10002 = this;
         }

         var2 = new CustomExplosion.Builder(var10002);
         CustomExplosion.Builder var3 = var2.damage((float)((Number)ExplosionConfig.CLAYMORE_EXPLOSION_DAMAGE.get()).intValue() / 5)
            .radius(((Number)ExplosionConfig.CLAYMORE_EXPLOSION_RADIUS.get()).intValue());
         Vec3 var10001 = this.position();
         Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
         var3.position(var10001)
            .withParticleType(ParticleTool.ParticleType.MEDIUM)
            .tntEquivalent(TntBlast.configuredCharge(this, ExplosionConfig.CLAYMORE_TNT_EQUIVALENT_KG, "superbwarfare:claymore") * 0.2)
            .explode();
         this.discard();
      }
   }

   private final void triggerExplode() {
      new CustomExplosion.Builder(this)
         .attacker((Entity)this.getOwner())
         .damage(((Number)ExplosionConfig.CLAYMORE_EXPLOSION_DAMAGE.get()).intValue())
         .radius(((Number)ExplosionConfig.CLAYMORE_EXPLOSION_RADIUS.get()).intValue())
         .withParticleType(ParticleTool.ParticleType.MEDIUM)
         .tntEquivalent(TntBlast.configuredCharge(this, ExplosionConfig.CLAYMORE_TNT_EQUIVALENT_KG, "superbwarfare:claymore"))
         .explode();
   }

   public boolean isPushable() {
      return true;
   }

   private static final boolean tick$lambda$0(Entity it) {
      return true;
   }

   private static final boolean tick$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

   private static final void tick$lambda$2(Level $level, ClaymoreEntity this$0) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (!$level.isClientSide()) {
         this$0.triggerExplode();
      }
   }

   // $VF: synthetic method
   // $VF: bridge method
   public EntityGetter level() {
      return (EntityGetter)this.level();
   }

   static {
      EntityDataAccessor var10000 = SynchedEntityData.defineId(ClaymoreEntity.class, EntityDataSerializers.OPTIONAL_UUID);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      OWNER_UUID = var10000;
      var10000 = SynchedEntityData.defineId(ClaymoreEntity.class, EntityDataSerializers.STRING);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      LAST_ATTACKER_UUID = var10000;
      var10000 = SynchedEntityData.defineId(ClaymoreEntity.class, EntityDataSerializers.FLOAT);
      Intrinsics.checkNotNullExpressionValue(var10000, "defineId(...)");
      HEALTH = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
