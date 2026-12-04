package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCollisionQueries;
import com.atsuishio.superbwarfare.api.projectile.ProjectileColumnResidency;
import com.atsuishio.superbwarfare.api.projectile.VisiblePopulation;
import com.mojang.datafixers.util.Either;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ChunkHolder.ChunkLoadingFailure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerChunkCache.class)
public abstract class ProjectileChunkCacheMixin implements ProjectileColumnResidency.View {
   @Shadow
   @Final
   ServerLevel level;
   @Shadow
   @Final
   private long[] lastChunkPos;
   @Unique
   private final ProjectileColumnResidency.Tiles sbw$projectileTiles = new ProjectileColumnResidency.Tiles();

   @Redirect(method = "tickChunks", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getAllEntities()Ljava/lang/Iterable;"))
   private Iterable<Entity> sbw$mobCountCandidates(ServerLevel world) {
      return VisiblePopulation.forLevel(world);
   }

   @Override
   public boolean sbw$columnsAbsent(int x0, int z0, int x1, int z1) {
      FarProjectileChunkMapAccessor map = (FarProjectileChunkMapAccessor)((ServerChunkCache)(Object)this).chunkMap;
      return this.sbw$projectileTiles.absent(map.sbw$visibleChunkHolders(), this.lastChunkPos, x0, z0, x1, z1, this.level.getServer().getTickCount());
   }

   @Inject(
      method = "getChunk(IILnet/minecraft/world/level/chunk/ChunkStatus;Z)Lnet/minecraft/world/level/chunk/ChunkAccess;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void sbw$loadedProjectileChunk(int x, int z, ChunkStatus status, boolean load, CallbackInfoReturnable<ChunkAccess> cir) {
      if (ProjectileCollisionQueries.inScope(this.level)) {
         cir.setReturnValue(ProjectileCollisionQueries.chunk(this.level, x, z, load));
      }
   }

   @Inject(method = "getChunkFuture", at = @At("HEAD"), cancellable = true)
   private void sbw$loadedProjectileFuture(
      int x, int z, ChunkStatus status, boolean load, CallbackInfoReturnable<CompletableFuture<Either<ChunkAccess, ChunkLoadingFailure>>> cir
   ) {
      if (ProjectileCollisionQueries.inScope(this.level)) {
         LevelChunk chunk = this.level.getChunkSource().getChunkNow(x, z);
         cir.setReturnValue(chunk == null ? ChunkHolder.UNLOADED_CHUNK_FUTURE : CompletableFuture.completedFuture(Either.left(chunk)));
      }
   }
}
