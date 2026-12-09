package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockGetter.class)
public interface DhBlockGetterClipMixin {
    @Inject(method = "clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;", at = @At("RETURN"), cancellable = true)
    private void sbw$clipDistantHorizonsLod(ClipContext context, CallbackInfoReturnable<BlockHitResult> cir) {
        if ((Object) this instanceof ServerLevel serverLevel
                && ProjectileCollisionQueries.inScope(serverLevel)
                && cir.getReturnValue() != null
                && cir.getReturnValue().getType() == HitResult.Type.MISS) {
            BlockHitResult dhHit = ProjectileCollisionQueries.clipWithDistantHorizons(serverLevel, context);
            if (dhHit != null && dhHit.getType() != HitResult.Type.MISS) {
                cir.setReturnValue(dhHit);
            }
        }
    }
}
