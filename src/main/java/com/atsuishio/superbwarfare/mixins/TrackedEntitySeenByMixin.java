package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.vehicle.render.EntityTrackingIndex;
import com.atsuishio.superbwarfare.api.vehicle.render.TrackerObserverSet;
import com.atsuishio.superbwarfare.api.vehicle.render.TrackingStamp;
import java.util.Set;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class TrackedEntitySeenByMixin implements TrackingStamp {
   @Unique
   private long sbw$stamp;

   @Override
   public long sbw$stamp() {
      return this.sbw$stamp;
   }

   @Override
   public void sbw$setStamp(long stamp) {
      this.sbw$stamp = stamp;
   }

   @Redirect(method = "<init>", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/Sets;newIdentityHashSet()Ljava/util/Set;", remap = false))
   private Set<ServerPlayerConnection> sbw$newObserverSet() {
      return new TrackerObserverSet<>();
   }

   @Redirect(
      method = "broadcastRemoved",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerEntity;removePairing(Lnet/minecraft/server/level/ServerPlayer;)V")
   )
   private void sbw$unindexDespawn(ServerEntity tracker, ServerPlayer player) {
      EntityTrackingIndex.removed(player.connection, this);
      tracker.removePairing(player);
   }

   @Redirect(method = "updatePlayer", at = @At(value = "INVOKE", target = "Ljava/util/Set;add(Ljava/lang/Object;)Z"))
   private boolean sbw$indexAdd(Set<Object> seenBy, Object connection) {
      boolean added = seenBy.add(connection);
      if (added) {
         EntityTrackingIndex.added((ServerPlayerConnection)connection, this);
      }

      return added;
   }

   @Redirect(method = "updatePlayer", at = @At(value = "INVOKE", target = "Ljava/util/Set;remove(Ljava/lang/Object;)Z"))
   private boolean sbw$indexRemoveOutOfRange(Set<Object> seenBy, Object connection) {
      boolean removed = seenBy.remove(connection);
      if (removed) {
         EntityTrackingIndex.removed((ServerPlayerConnection)connection, this);
      }

      return removed;
   }

   @Redirect(method = "removePlayer", at = @At(value = "INVOKE", target = "Ljava/util/Set;remove(Ljava/lang/Object;)Z"))
   private boolean sbw$indexRemovePlayer(Set<Object> seenBy, Object connection) {
      boolean removed = seenBy.remove(connection);
      if (removed) {
         EntityTrackingIndex.removed((ServerPlayerConnection)connection, this);
      }

      return removed;
   }
}
