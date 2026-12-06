package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.api.vehicle.render.EntityTrackingIndex;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkMap.class)
public abstract class TrackingIndexChunkMapMixin {
   @Shadow
   int viewDistance;

   @Redirect(
      method = "move",
      at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/ints/Int2ObjectMap;values()Lit/unimi/dsi/fastutil/objects/ObjectCollection;")
   )
   private ObjectCollection<?> sbw$trackingCandidates(Int2ObjectMap<?> entityMap, ServerPlayer player) {
      return EntityTrackingIndex.candidates(entityMap, player, this.viewDistance);
   }

   @Inject(method = {"addEntity", "removeEntity"}, at = @At("HEAD"))
   private void sbw$trackedEntitiesChanged(Entity entity, CallbackInfo callback) {
      EntityTrackingIndex.mapChanged();
   }
}
