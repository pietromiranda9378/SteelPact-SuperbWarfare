package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ProjectileTrackingState;
import net.minecraft.world.entity.projectile.Projectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Projectile.class)
public abstract class ProjectileTrackingStateMixin implements ProjectileTrackingState {
   @Unique
   private long sbw$lastNativeSend;
   @Unique
   private boolean sbw$hasNativeSend;
   @Unique
   private boolean sbw$flightPaused;
   @Unique
   private long sbw$originalShooterId = Long.MIN_VALUE;

   @Override
   public boolean sbw$sentAt(long tick) {
      return this.sbw$hasNativeSend && this.sbw$lastNativeSend == tick;
   }

   @Override
   public void sbw$markSent(long tick) {
      this.sbw$hasNativeSend = true;
      this.sbw$lastNativeSend = tick;
   }

   @Override
   public boolean sbw$isFlightPaused() {
      return this.sbw$flightPaused;
   }

   @Override
   public void sbw$setFlightPaused(boolean paused) {
      this.sbw$flightPaused = paused;
   }

   @Override
   public long sbw$originalShooter() {
      return this.sbw$originalShooterId;
   }

   @Override
   public void sbw$rememberOriginalShooter(int entityId) {
      if (this.sbw$originalShooterId == Long.MIN_VALUE) {
         this.sbw$originalShooterId = entityId;
      }
   }
}
