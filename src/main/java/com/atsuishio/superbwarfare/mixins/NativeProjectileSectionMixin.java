package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.NativeProjectileSweep;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.EntitySection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntitySection.class)
public abstract class NativeProjectileSectionMixin implements NativeProjectileSweep.Section {
   @Unique
   private int sbw$potentialBodies;
   @Unique
   private int sbw$potentialAntiAir;
   @Unique
   private int sbw$sectionY;
   @Unique
   private NativeProjectileSweep.Height sbw$owner;

   @Override
   public void sbw$bindProjectileSection(NativeProjectileSweep.Height owner, int y) {
      this.sbw$owner = owner;
      this.sbw$sectionY = y;
   }

   @Override
   public boolean sbw$hasProjectileCandidate(boolean antiAir) {
      return antiAir ? this.sbw$potentialAntiAir != 0 : this.sbw$potentialBodies != 0;
   }

   @Inject(method = "add", at = @At("RETURN"))
   private void sbw$requireCandidate(EntityAccess entity, CallbackInfo ci) {
      boolean body = NativeProjectileSweep.ordinaryTarget(entity);
      boolean antiAir = NativeProjectileSweep.antiAirTarget(entity);
      if (body) {
         this.sbw$potentialBodies++;
      }

      if (antiAir) {
         this.sbw$potentialAntiAir++;
      }

      if ((body || antiAir) && this.sbw$owner != null) {
         this.sbw$owner.sbw$noteCandidateHeight(this.sbw$sectionY, body, antiAir);
      }
   }

   @Inject(method = "remove", at = @At("RETURN"))
   private void sbw$removeCandidate(EntityAccess entity, CallbackInfoReturnable<Boolean> cir) {
      if (cir.getReturnValueZ()) {
         if (NativeProjectileSweep.ordinaryTarget(entity)) {
            this.sbw$potentialBodies--;
         }

         if (NativeProjectileSweep.antiAirTarget(entity)) {
            this.sbw$potentialAntiAir--;
         }
      }
   }
}
