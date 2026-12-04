package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ProjectileProfileTable;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public abstract class ProjectileProfileServerEntityMixin {
   @Shadow
   @Final
   private Entity entity;

   @Inject(method = "addPairing", at = @At("HEAD"))
   private void sbw$sendProfileSnapshot(ServerPlayer player, CallbackInfo callback) {
      ProjectileProfileTable.ensureSent(player, this.entity);
   }
}
