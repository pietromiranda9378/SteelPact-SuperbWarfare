package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.RoundManager;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class RoundManagerServerLevelMixin {
   @Inject(method = "addEntity(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
   private void sbw$detachGunRound(Entity entity, CallbackInfoReturnable<Boolean> callback) {
      Boolean added = RoundManager.add((ServerLevel)(Object)this, entity);
      if (added != null) {
         callback.setReturnValue(added);
      }
   }

   @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/EntityTickList;forEach(Ljava/util/function/Consumer;)V"))
   private void sbw$entityLoopStarts(BooleanSupplier hasTime, CallbackInfo callback) {
      RoundManager.entityLoop((ServerLevel)(Object)this);
   }

   @Inject(
      method = "tick",
      at = @At(value = "INVOKE", shift = Shift.AFTER, target = "Lnet/minecraft/world/level/entity/EntityTickList;forEach(Ljava/util/function/Consumer;)V")
   )
   private void sbw$entityLoopEnds(BooleanSupplier hasTime, CallbackInfo callback) {
      RoundManager.tick((ServerLevel)(Object)this);
   }

   @Inject(method = "getEntity(I)Lnet/minecraft/world/entity/Entity;", at = @At("RETURN"), cancellable = true)
   private void sbw$findRoundById(int id, CallbackInfoReturnable<Entity> callback) {
      if (callback.getReturnValue() == null && RoundManager.active()) {
         Entity round = RoundManager.find((ServerLevel)(Object)this, id);
         if (round != null) {
            callback.setReturnValue(round);
         }
      }
   }

   @Inject(method = "getEntity(Ljava/util/UUID;)Lnet/minecraft/world/entity/Entity;", at = @At("RETURN"), cancellable = true)
   private void sbw$findRoundByUuid(UUID id, CallbackInfoReturnable<Entity> callback) {
      if (callback.getReturnValue() == null && RoundManager.active()) {
         Entity round = RoundManager.find((ServerLevel)(Object)this, id);
         if (round != null) {
            callback.setReturnValue(round);
         }
      }
   }
}
