package com.atsuishio.superbwarfare.mixins;

import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkMap.class)
public interface RoundManagerChunkMapAccessor {
   @Accessor("viewDistance")
   int sbw$viewDistance();
}
