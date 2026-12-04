package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.NativeProjectileSweep;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.entity.EntitySection;
import net.minecraft.world.level.entity.EntitySectionStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntitySectionStorage.class)
public abstract class NativeProjectileSectionStorageMixin implements NativeProjectileSweep.Height {
   @Unique
   private int sbw$highestBody = Integer.MIN_VALUE;
   @Unique
   private int sbw$highestAntiAir = Integer.MIN_VALUE;

   @Inject(method = "createSection", at = @At("RETURN"))
   private void sbw$bindProjectileSection(long key, CallbackInfoReturnable<EntitySection<?>> cir) {
      ((NativeProjectileSweep.Section)cir.getReturnValue()).sbw$bindProjectileSection(this, SectionPos.y(key));
   }

   @Override
   public void sbw$noteCandidateHeight(int sectionY, boolean normal, boolean antiAir) {
      if (normal && sectionY > this.sbw$highestBody) {
         this.sbw$highestBody = sectionY;
      }

      if (antiAir && sectionY > this.sbw$highestAntiAir) {
         this.sbw$highestAntiAir = sectionY;
      }
   }

   @Override
   public int sbw$highestCandidate(boolean antiAir) {
      return antiAir ? this.sbw$highestAntiAir : this.sbw$highestBody;
   }
}
