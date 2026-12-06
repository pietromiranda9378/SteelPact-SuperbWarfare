package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ProjectileServerEffectsMixin {
   @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileSpawn(Entity entity, CallbackInfoReturnable<Boolean> cir) {
      ServerLevel level = (ServerLevel)(Object)this;
      if (!ProjectileCollisionQueries.allowsInteraction(level, entity.getX(), entity.getZ())
         || !ProjectileCollisionQueries.allowsEffectCenter(level, entity.getX(), entity.getY(), entity.getZ())) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "gameEvent", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileGameEvent(GameEvent event, Vec3 pos, Context context, CallbackInfo ci) {
      if (!ProjectileCollisionQueries.allowsEffectCenter((ServerLevel)(Object)this, pos.x, pos.y, pos.z)) {
         ci.cancel();
      }
   }

   @Inject(method = "levelEvent", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileLevelEvent(Player player, int event, BlockPos pos, int data, CallbackInfo ci) {
      if (!ProjectileCollisionQueries.allowsInteraction((ServerLevel)(Object)this, pos.getX(), pos.getZ())) {
         ci.cancel();
      }
   }

   @Inject(method = "globalLevelEvent", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileGlobalEvent(int event, BlockPos pos, int data, CallbackInfo ci) {
      if (!ProjectileCollisionQueries.allowsInteraction((ServerLevel)(Object)this, pos.getX(), pos.getZ())) {
         ci.cancel();
      }
   }

   @Inject(method = "blockEvent", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileBlockEvent(BlockPos pos, Block block, int event, int data, CallbackInfo ci) {
      if (!ProjectileCollisionQueries.allowsInteraction((ServerLevel)(Object)this, pos.getX(), pos.getZ())) {
         ci.cancel();
      }
   }

   @Inject(
      method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void sbw$loadedProjectileSound(
      Player player, double x, double y, double z, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed, CallbackInfo ci
   ) {
      if (!ProjectileCollisionQueries.allowsEffectCenter((ServerLevel)(Object)this, x, y, z)) {
         ci.cancel();
      }
   }

   @Inject(
      method = "playSeededSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void sbw$loadedProjectileEntitySound(
      Player player, Entity entity, Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, long seed, CallbackInfo ci
   ) {
      if (!ProjectileCollisionQueries.allowsEffectCenter((ServerLevel)(Object)this, entity.getX(), entity.getY(), entity.getZ())) {
         ci.cancel();
      }
   }
}
