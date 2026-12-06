package com.atsuishio.superbwarfare.mixins;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkMap.class)
public interface FarProjectileChunkMapAccessor {
   @Accessor("entityMap")
   Int2ObjectMap<?> sbw$trackedEntities();

   @Accessor("visibleChunkMap")
   Long2ObjectLinkedOpenHashMap<ChunkHolder> sbw$visibleChunkHolders();
}
