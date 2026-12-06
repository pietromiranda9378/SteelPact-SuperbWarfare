package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.BlockEpochHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public abstract class LevelChunkBlockEpochMixin implements BlockEpochHolder {
   @Unique
   private int sbw$blockEpoch;

   @Override
   public int sbw$blockEpoch() {
      return this.sbw$blockEpoch;
   }

   @Inject(method = "setBlockState", at = @At("RETURN"))
   private void sbw$noteBlockChange(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir) {
      if (cir.getReturnValue() != null) {
         this.sbw$blockEpoch++;
      }
   }
}
