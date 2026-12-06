package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ActiveProjectileReduction;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileAccess;
import com.atsuishio.superbwarfare.api.projectile.FarProjectileSimulation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class FarProjectileServerTrackingMixin {
   @Inject(
      method = "setRemoved",
      at = @At(
         value = "FIELD",
         target = "Lnet/minecraft/world/entity/Entity;removalReason:Lnet/minecraft/world/entity/Entity$RemovalReason;",
         opcode = 181,
         shift = Shift.AFTER
      )
   )
   private void sbw$releaseVehicleBullet(RemovalReason reason, CallbackInfo callback) {
      Entity entity = (Entity)(Object)this;
      if (entity.level() instanceof ServerLevel) {
         ActiveProjectileReduction.committedRemoval(entity);
      }
   }

   @Inject(method = "saveWithoutId", at = @At("HEAD"))
   private void sbw$writeFlightClock(CompoundTag tag, CallbackInfoReturnable<CompoundTag> callback) {
      Entity entity = (Entity)(Object)this;
      if (entity instanceof Projectile && entity instanceof FarProjectileAccess && entity.level() instanceof ServerLevel) {
         FarProjectileSimulation.flushClock(entity);
      }
   }

   @Inject(method = "load", at = @At("RETURN"))
   private void sbw$reloadFlightClock(CompoundTag tag, CallbackInfo callback) {
      Entity entity = (Entity)(Object)this;
      if (entity instanceof Projectile && entity instanceof FarProjectileAccess && entity.level() instanceof ServerLevel) {
         FarProjectileSimulation.restored(entity);
      }
   }

   @Inject(method = "load", at = @At("HEAD"))
   private void sbw$preserveExistingClock(CompoundTag tag, CallbackInfo callback) {
      Entity entity = (Entity)(Object)this;
      if (entity instanceof Projectile && entity instanceof FarProjectileAccess && entity.level() instanceof ServerLevel && !tag.contains("ForgeData", 10)) {
         FarProjectileSimulation.flushClock(entity);
      }
   }

   @Redirect(method = "setPosRaw", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isAddedToWorld()Z", remap = false))
   private boolean sbw$movementNeedsDestinationChunk(Entity entity) {
      return (!(entity instanceof Projectile) || !(entity instanceof FarProjectileAccess)) && entity.isAddedToWorld();
   }

   @Inject(method = "shouldBeSaved", at = @At("HEAD"), cancellable = true)
   private void sbw$keepFlyingRoundInMemory(CallbackInfoReturnable<Boolean> callback) {
      Entity entity = (Entity)(Object)this;
      if (entity instanceof Projectile && entity instanceof FarProjectileAccess && entity.level() instanceof ServerLevel level) {
         if (!entity.getType().canSerialize() || level.getChunkSource().getChunkNow(entity.chunkPosition().x, entity.chunkPosition().z) == null) {
            callback.setReturnValue(false);
         }
      }
   }

   @Inject(method = "isAlwaysTicking", at = @At("HEAD"), cancellable = true)
   private void sbw$trackRoundAcrossUnloadedColumns(CallbackInfoReturnable<Boolean> callback) {
      Entity entity = (Entity)(Object)this;
      if (entity instanceof Projectile && entity instanceof FarProjectileAccess && !entity.level().isClientSide) {
         callback.setReturnValue(true);
      }
   }
}
