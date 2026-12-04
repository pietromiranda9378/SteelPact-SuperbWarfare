package com.atsuishio.superbwarfare.entity.projectile;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SuperStarProjectileEntity extends FastThrowableProjectile {
   @Nullable
   private Entity currentTarget;
   private int tickO;
   private int tick;

   public SuperStarProjectileEntity(@NotNull EntityType<? extends SuperStarProjectileEntity> type, @NotNull Level world) {
      super(type, world);
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(world, "world");
      super.noCulling = true;
   }

   public final int getTickO() {
      return this.tickO;
   }

   public final void setTickO(int var1) {
      this.tickO = var1;
   }

   public final int getTick() {
      return this.tick;
   }

   public final void setTick(int var1) {
      this.tick = var1;
   }

   @NotNull
   protected Item getDefaultItem() {
      Item var10000 = Items.AIR;
      Intrinsics.checkNotNullExpressionValue(Items.AIR, "AIR");
      return var10000;
   }

   protected void onHitEntity(@NotNull EntityHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      Entity var10001 = this.getOwner();
      if (entity != (var10001 != null ? var10001.getVehicle() : null)) {
         if (entity instanceof PartEntity) {
            this.currentTarget = ((PartEntity)entity).getParent();
         } else {
            this.currentTarget = entity;
         }

         Intrinsics.checkNotNull(entity);
         this.hitAndSlash(entity);
      }
   }

   private final void hitAndSlash(Entity entity) {
      Level var4 = this.level();
      ServerLevel var10000 = var4 instanceof ServerLevel ? (ServerLevel)var4 : null;
      if ((var4 instanceof ServerLevel ? (ServerLevel)var4 : null) != null) {
         ServerLevel level = var10000;
         Object hitVec = null;
         hitVec = entity.position();
         if (entity instanceof LivingEntity) {
            hitVec = ((LivingEntity)entity).getEyePosition();
         }

         PrismaticBoltEntity var9 = new PrismaticBoltEntity((Level)level);
         int $i$a$_apply_SuperStarProjectileEntity$hitAndSlash$1 = 0;
         var9.setPos(((Vec3)hitVec).x, ((Vec3)hitVec).y, ((Vec3)hitVec).z);
         level.addFreshEntity(var9);
         RegistryAccess var10001 = level.registryAccess();
         Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
         DamageHandlerKt.forceHurt(entity, ModDamageTypes.causeSuperStarHitDamage(var10001, (Entity)this, this.getOwner()), this.getDamageValue());
         entity.invulnerableTime = 0;
         Mod.Companion.queueServerWork(2, _a0 -> SuperStarProjectileEntity.hitAndSlash$lambda$1(entity, level, _a0));
      }
   }

   public void onHitBlock(@NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(result, "result");
      super.onHitBlock(result);
      BlockPos resultPos = result.getBlockPos();
      Level level = this.level();
      BlockState state = level.getBlockState(resultPos);
      SoundEvent event = state.getBlock().getSoundType(state, (LevelReader)level, resultPos, (Entity)this).getBreakSound();
      float volume = Math.min(4.0F, (float)this.getDeltaMovement().length() / 4.0F + 0.5F);
      level.playSound(null, result.getLocation().x, result.getLocation().y, result.getLocation().z, event, SoundSource.AMBIENT, volume, 1.0F);
      Vec3 hitVec = result.getLocation();
      Intrinsics.checkNotNull(hitVec);
      this.hitBlock(hitVec, result);
      this.discard();
   }

   public final void hitBlock(@NotNull Vec3 location, @NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(location, "location");
      Intrinsics.checkNotNullParameter(result, "result");
      Level face = this.level();
      ServerLevel var10000 = face instanceof ServerLevel ? (ServerLevel)face : null;
      if ((face instanceof ServerLevel ? (ServerLevel)face : null) != null) {
         ServerLevel level = var10000;
         BlockPos pos = result.getBlockPos();
         Direction facex = result.getDirection();
         BlockState state = level.getBlockState(pos);
         double vx = facex.getStepX();
         double vy = facex.getStepY();
         double vz = facex.getStepZ();
         Vec3 dir = new Vec3(vx, vy, vz);
         Intrinsics.checkNotNull(state);
         this.summonVectorParticle(level, state, location, dir);
         this.discard();
         level.playSound(
            null, new BlockPos((int)location.x, (int)location.y, (int)location.z), (SoundEvent)ModSounds.LAND.get(), SoundSource.BLOCKS, 1.0F, 1.0F
         );
      }
   }

   public final void summonVectorParticle(@NotNull ServerLevel serverLevel, @NotNull BlockState state, @NotNull Vec3 pos, @NotNull Vec3 dir) {
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(pos, "pos");
      Intrinsics.checkNotNullParameter(dir, "dir");
      byte soundType = 2;

      for (int var6 = 0; var6 < soundType; var6++) {
         int $i$a$_repeat_SuperStarProjectileEntity$summonVectorParticle$1 = 0;
         Vec3 vec3 = this.randomVec(dir, 80.0);
         Object var10001 = ModParticleTypes.WHITE_STAR.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         ParticleTool.sendParticle(serverLevel, (ParticleOptions)var10001, pos.x, pos.y, pos.z, 0, vec3.x, vec3.y, vec3.z, 0.2 + 0.1 * Math.random(), true);
      }

      SoundType soundTypex = state.getSoundType((LevelReader)serverLevel, BlockPos.containing(pos.x, pos.y, pos.z), null);
      if (soundTypex == SoundType.METAL
         || soundTypex == SoundType.ANVIL
         || soundTypex == SoundType.CHAIN
         || soundTypex == SoundType.COPPER
         || soundTypex == SoundType.NETHERITE_BLOCK) {
         serverLevel.playSound(null, pos.x, pos.y, pos.z, (SoundEvent)ModSounds.HIT.get(), SoundSource.BLOCKS, 2.0F, 1.0F);
      }
   }

   public final void onHitWater(@NotNull Vec3 location, @NotNull BlockHitResult result) {
      Intrinsics.checkNotNullParameter(location, "location");
      Intrinsics.checkNotNullParameter(result, "result");
      Level face = this.level();
      ServerLevel var10000 = face instanceof ServerLevel ? (ServerLevel)face : null;
      if ((face instanceof ServerLevel ? (ServerLevel)face : null) != null) {
         ServerLevel serverLevel = var10000;
         BlockPos pos = result.getBlockPos();
         Direction facex = result.getDirection();
         BlockState state = serverLevel.getBlockState(pos);
         double vx = facex.getStepX();
         double vy = facex.getStepY();
         double vz = facex.getStepZ();
         Vec3 var21 = new Vec3(vx, vy, vz);
         Vec3 var10001 = this.getDeltaMovement().normalize().scale(-0.1);
         Intrinsics.checkNotNullExpressionValue(var10001, "scale(...)");
         Vec3 dir = VectorToolKt.plus(var21, var10001);
         if (state.getBlock() == Blocks.WATER && !this.isInWater()) {
            CustomCloudOption particleData = new CustomCloudOption(1.0F, 1.0F, 1.0F, 80, 0.5F, 1.0F, false, false);
            byte var15 = 9;

            for (int var16 = 0; var16 < var15; var16++) {
               int $i$a$_repeat_SuperStarProjectileEntity$onHitWater$1 = 0;
               Vec3 vec3 = this.randomVec(dir, 40.0);
               ParticleTool.sendParticle(
                  serverLevel,
                  particleData,
                  location.x + 0.12 * var16 * dir.x,
                  location.y + 0.12 * var16 * dir.y,
                  location.z + 0.12 * var16 * dir.z,
                  0,
                  vec3.x,
                  vec3.y,
                  vec3.z,
                  15.0,
                  true
               );
            }

            ParticleTool.spawnBulletHitWaterParticles((Level)serverLevel, location);
            serverLevel.playSound(
               null, new BlockPos((int)location.x, (int)location.y, (int)location.z), (SoundEvent)ModSounds.HIT_WATER.get(), SoundSource.BLOCKS, 1.0F, 1.0F
            );
         }
      }
   }

   @NotNull
   public final Vec3 randomVec(@NotNull Vec3 vec3, double spread) {
      Intrinsics.checkNotNullParameter(vec3, "vec3");
      Vec3 var10000 = vec3.normalize()
         .add(super.random.triangle(0.0, 0.0172275 * spread), super.random.triangle(0.0, 0.0172275 * spread), super.random.triangle(0.0, 0.0172275 * spread));
      Intrinsics.checkNotNullExpressionValue(var10000, "add(...)");
      return var10000;
   }

   @Override
   public void tick() {
      this.tickO = this.tick;
      super.tick();
      if (!this.isRemoved()) {
         int level = this.tick++;
         Level levelx = this.level();
         if (!levelx.isClientSide) {
            Vec3 startVec = this.position();
            Vec3 endVec = startVec.add(this.getDeltaMovement());
            ProjectileEntity.Companion var10000 = ProjectileEntity.Companion;
            Intrinsics.checkNotNull(levelx);
            BlockHitResult fluidResult = var10000.rayTraceBlocks(
               levelx, new ClipContext(startVec, endVec, Block.COLLIDER, Fluid.ANY, (Entity)this), SuperStarProjectileEntity::tick$lambda$4
            );
            Vec3 var10001 = fluidResult.getLocation();
            Intrinsics.checkNotNullExpressionValue(var10001, "getLocation(...)");
            this.onHitWater(var10001, fluidResult);
            Entity target = this.currentTarget;
            if (target != null && this.getBoundingBox().intersects(target.getBoundingBox())) {
               this.hitAndSlash(target);
            }
         } else if (super.tickCount > 1 && super.tickCount % 3 == 0) {
            Vec3 var8 = this.getDeltaMovement();
            Intrinsics.checkNotNullExpressionValue(var8, "getDeltaMovement(...)");
            Vec3 vec3 = this.randomVec(var8, 30.0).normalize().scale(0.4 + 0.05 * Math.random());
            levelx.addAlwaysVisibleParticle((ParticleOptions)ModParticleTypes.WHITE_STAR.get(), true, super.xo, super.yo, super.zo, vec3.x, vec3.y, vec3.z);
         }
      }
   }

   public final float getLerpTick(float tickDelta) {
      return Mth.lerp(tickDelta, this.tickO, this.tick);
   }

   @Override
   public boolean isFastMoving() {
      return false;
   }

   private static final void hitAndSlash$lambda$1(Entity $entity, ServerLevel $level, SuperStarProjectileEntity this$0) {
      Intrinsics.checkNotNullParameter($entity, "$entity");
      Intrinsics.checkNotNullParameter($level, "$level");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      RegistryAccess var10001 = $level.registryAccess();
      Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
      DamageHandlerKt.forceHurt(
         $entity, ModDamageTypes.causeSuperStarSlashDamage(var10001, (Entity)this$0, this$0.getOwner()), this$0.getExplosionDamageValue()
      );
      $level.playSound(null, $entity.getOnPos(), (SoundEvent)ModSounds.KNIFE_FLESH.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
      $entity.invulnerableTime = 0;
      Entity player = this$0.getOwner();
      if (player instanceof ServerPlayer) {
         $level.playSound(null, ((ServerPlayer)player).blockPosition(), (SoundEvent)ModSounds.INDICATION.get(), SoundSource.VOICE, 1.0F, 1.0F);
         MinecraftUtil.sendPacket((Player)player, new ClientIndicatorMessage(0, 5));
      }
   }

   private static final boolean tick$lambda$4(BlockState var0) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      return false;
   }
}
