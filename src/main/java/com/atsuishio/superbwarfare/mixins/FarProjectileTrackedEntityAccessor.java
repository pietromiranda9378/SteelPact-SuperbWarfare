package com.atsuishio.superbwarfare.mixins;

import java.util.Set;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public interface FarProjectileTrackedEntityAccessor {
   @Accessor("serverEntity")
   ServerEntity sbw$serverEntity();

   @Accessor("seenBy")
   Set<ServerPlayerConnection> sbw$seenBy();

   @Accessor("entity")
   Entity sbw$entity();
}
