package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor;
import com.atsuishio.superbwarfare.mixins.FarProjectileTrackedEntityAccessor;
import com.atsuishio.superbwarfare.network.message.receive.FarProjectileStateMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class FarProjectileTracking {
   @NotNull
   public static final FarProjectileTracking INSTANCE = new FarProjectileTracking();

   private FarProjectileTracking() {
   }

   @JvmStatic
   public static final void pause(@NotNull Entity entity, boolean value) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (!entity.isRemoved() && entity instanceof Projectile && entity instanceof FarProjectileAccess && entity.level() instanceof ServerLevel) {
         ProjectileTrackingState tracking = (ProjectileTrackingState)entity;
         FlightRoundVisuals.pause(entity, value);
         if (tracking.sbw$isFlightPaused() != value) {
            tracking.sbw$setFlightPaused(value);
            MinecraftUtil.sendPacketToTrackingThis(entity, new FarProjectileStateMessage(entity, value));
         }
      }
   }

   @JvmStatic
   public static final boolean holdsFreeFlight(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      return entity instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight();
   }

   @JvmStatic
   public static final void paired(@NotNull Entity entity, @NotNull ServerPlayer player) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(player, "player");
      if (entity instanceof Projectile && ((ProjectileTrackingState)entity).sbw$isFlightPaused()) {
         MinecraftUtil.sendPacket((Player)player, new FarProjectileStateMessage(entity, true));
      }
   }

   @JvmStatic
   public static final void sent(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (entity instanceof Projectile && entity instanceof FarProjectileAccess) {
         ((ProjectileTrackingState)entity).sbw$markSent(entity.level().getGameTime());
      }
   }

   @JvmStatic
   public static final void flush(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Level var3 = entity.level();
      ServerLevel var10000 = var3 instanceof ServerLevel ? (ServerLevel)var3 : null;
      if ((var3 instanceof ServerLevel ? (ServerLevel)var3 : null) != null) {
         ServerLevel level = var10000;
         if (!entity.isRemoved() && (!(entity instanceof Projectile) || !((ProjectileTrackingState)entity).sbw$sentAt(level.getGameTime()))) {
            ChunkMap var5 = level.getChunkSource().chunkMap;
            Intrinsics.checkNotNull(var5, "null cannot be cast to non-null type com.atsuishio.superbwarfare.mixins.FarProjectileChunkMapAccessor");
            Object var4 = ((FarProjectileChunkMapAccessor)var5).sbw$trackedEntities().get(entity.getId());
            FarProjectileTrackedEntityAccessor var6 = var4 instanceof FarProjectileTrackedEntityAccessor ? (FarProjectileTrackedEntityAccessor)var4 : null;
            if ((var4 instanceof FarProjectileTrackedEntityAccessor ? (FarProjectileTrackedEntityAccessor)var4 : null) != null) {
               FarProjectileTrackedEntityAccessor tracked = var6;
               tracked.sbw$serverEntity().sendChanges();
            }
         }
      }
   }
}
