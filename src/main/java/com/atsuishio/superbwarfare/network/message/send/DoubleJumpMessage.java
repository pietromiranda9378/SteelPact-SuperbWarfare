package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DoubleJumpMessage extends ServerPacketPayload {
   @NotNull
   public static final DoubleJumpMessage INSTANCE = new DoubleJumpMessage();
   private static final Logger LOGGER = LoggerFactory.getLogger(DoubleJumpMessage.class);
   private static final long WARN_INTERVAL_NANOS = 10000000000L;
   @NotNull
   private static final DoubleJumpMessage.BounceTracker tracker = new DoubleJumpMessage.BounceTracker(10L);
   @NotNull
   private static final ConcurrentHashMap<UUID, Long> lastWarnNanos = new ConcurrentHashMap<>();

   private DoubleJumpMessage() {
   }

   @NotNull
   public final DoubleJumpMessage.BounceTracker getTracker$superbwarfare() {
      return tracker;
   }

   @JvmStatic
   public static final void recordJumpPadBounce(@NotNull ServerPlayer player, long gameTime) {
      Intrinsics.checkNotNullParameter(player, "player");
      DoubleJumpMessage.BounceTracker var10000 = tracker;
      UUID var10001 = player.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
      var10000.recordBounce(var10001, gameTime);
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      Level level = player.level();
      DoubleJumpMessage.BounceTracker var10000 = tracker;
      UUID var10001 = player.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
      if (!var10000.consumeIfValid(var10001, level.getGameTime())) {
         long now = System.nanoTime();
         Long var9 = lastWarnNanos.get(player.getUUID());
         long prev = var9 != null ? var9 : 0L;
         if (now - prev >= 10000000000L) {
            Long var8 = now;
            lastWarnNanos.put(player.getUUID(), var8);
            LOGGER.warn("[SBW Security] Rejected DoubleJumpMessage without recent jump-pad bounce from player={}", player.getGameProfile().getName());
         }
      } else {
         level.playSound(
            null, BlockPos.containing(player.getX(), player.getY(), player.getZ()), (SoundEvent)ModSounds.DOUBLE_JUMP.get(), SoundSource.BLOCKS, 1.0F, 1.0F
         );
      }
   }

      public static final class BounceTracker {
      private final long windowTicks;
      @NotNull
      private final ConcurrentHashMap<UUID, Long> bounces;

      public BounceTracker(long windowTicks) {
         this.windowTicks = windowTicks;
         this.bounces = new ConcurrentHashMap<>();
      }

      // $VF: synthetic method
      public BounceTracker(long var1, int var3, DefaultConstructorMarker var4) {
         if ((var3 & 1) != 0) {
            var1 = 10L;
         }

         this(var1);
      }

      public final void recordBounce(@NotNull UUID playerId, long gameTime) {
         Intrinsics.checkNotNullParameter(playerId, "playerId");
         if (this.bounces.size() > 4096) {
            this.bounces.clear();
         }

         Long var4 = gameTime;
         this.bounces.put(playerId, var4);
      }

      public final boolean consumeIfValid(@NotNull UUID playerId, long gameTime) {
         Intrinsics.checkNotNullParameter(playerId, "playerId");
         Long var10000 = this.bounces.remove(playerId);
         if (var10000 != null) {
            long stamped = var10000;
            long age = gameTime - stamped;
            return 0L <= age ? age <= this.windowTicks : false;
         } else {
            return false;
         }
      }

      public final void clear() {
         this.bounces.clear();
      }

      public BounceTracker() {
         this(0L, 1, null);
      }
   }
}
