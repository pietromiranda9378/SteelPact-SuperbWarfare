package com.atsuishio.superbwarfare.tools;

import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import com.atsuishio.superbwarfare.network.message.receive.SoundClientMessage;
import java.util.List;
import java.util.UUID;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Direct;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SoundTool {
   @NotNull
   public static final SoundTool INSTANCE = new SoundTool();

   private SoundTool() {
   }

   @JvmStatic
   @JvmOverloads
   public static final void playLocalSound(@Nullable Player player, @NotNull SoundEvent sound, float volume, float pitch) {
      Intrinsics.checkNotNullParameter(sound, "sound");
      if (player instanceof ServerPlayer) {
         playLocalSound((ServerPlayer)player, sound, volume, pitch);
      }
   }

   // $VF: synthetic method
   public static void playLocalSound$default(Player var0, SoundEvent var1, float var2, float var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var2 = 1.0F;
      }

      if ((var4 & 8) != 0) {
         var3 = 1.0F;
      }

      playLocalSound(var0, var1, var2, var3);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playLocalSound(@NotNull ServerPlayer player, @NotNull SoundEvent sound, float volume, float pitch) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(sound, "sound");
      playLocalSound(player, sound, SoundSource.PLAYERS, volume, pitch);
   }

   // $VF: synthetic method
   public static void playLocalSound$default(ServerPlayer var0, SoundEvent var1, float var2, float var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var2 = 1.0F;
      }

      if ((var4 & 8) != 0) {
         var3 = 1.0F;
      }

      playLocalSound(var0, var1, var2, var3);
   }

   @JvmStatic
   public static final void playLocalSound(@NotNull ServerPlayer player, @NotNull SoundEvent sound, @NotNull SoundSource source, float volume, float pitch) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(sound, "sound");
      Intrinsics.checkNotNullParameter(source, "source");
      MinecraftUtil.sendPacketTo(
         (Player)player,
         new ClientboundSoundPacket(
            (Holder)(new Direct(sound)), source, player.getX(), player.getY(), player.getZ(), volume, pitch, player.level().random.nextLong()
         )
      );
   }

   @JvmStatic
   @JvmOverloads
   public static final void stopSound(@NotNull ServerPlayer player, @Nullable ResourceLocation sound, @Nullable SoundSource source) {
      Intrinsics.checkNotNullParameter(player, "player");
      MinecraftUtil.sendPacketTo((Player)player, new ClientboundStopSoundPacket(sound, source));
   }

   // $VF: synthetic method
   public static void stopSound$default(ServerPlayer var0, ResourceLocation var1, SoundSource var2, int var3, Object var4) {
      if ((var3 & 4) != 0) {
         var2 = SoundSource.PLAYERS;
      }

      stopSound(var0, var1, var2);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playDistantSound(
      @NotNull ServerLevel serverLevel,
      @NotNull SoundEvent soundEvent,
      @NotNull Vec3 pos,
      float radius,
      float pitch,
      @Nullable Entity sender,
      @Nullable Entity sourceEntity,
      @Nullable String sourceWeapon,
      @Nullable String channel
   ) {
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      Intrinsics.checkNotNullParameter(soundEvent, "soundEvent");
      Intrinsics.checkNotNullParameter(pos, "pos");
      List players = serverLevel.getPlayers(_a0 -> SoundTool.playDistantSound$lambda$0(pos, radius, (ServerPlayer)_a0));
      NetworkTelemetry.recordSystemWork$default(NetworkTelemetry.INSTANCE, "fx.sound_fanout", players.size(), players.size(), 0, 0, 0L, 56, null);

      for (ServerPlayer serverPlayer : (java.lang.Iterable<ServerPlayer>)(players)) {
         Intrinsics.checkNotNull(serverPlayer);
         Player var10000 = (Player)serverPlayer;
         ResourceLocation var10003 = soundEvent.getLocation();
         Intrinsics.checkNotNullExpressionValue(var10003, "getLocation(...)");
         double var10004 = pos.x;
         double var10005 = pos.y;
         double var10006 = pos.z;
         UUID var12 = sender == null ? UUID.randomUUID() : sender.getUUID();
         Intrinsics.checkNotNull(var12);
         MinecraftUtil.sendPacketTo(
            var10000,
            new SoundClientMessage(
               var10003, var10004, var10005, var10006, radius, pitch, var12, sourceEntity != null ? sourceEntity.getUUID() : null, sourceWeapon, channel
            )
         );
      }
   }

   // $VF: synthetic method
   public static void playDistantSound$default(
      ServerLevel var0, SoundEvent var1, Vec3 var2, float var3, float var4, Entity var5, Entity var6, String var7, String var8, int var9, Object var10
   ) {
      if ((var9 & 64) != 0) {
         var6 = null;
      }

      if ((var9 & 128) != 0) {
         var7 = null;
      }

      if ((var9 & 256) != 0) {
         var8 = null;
      }

      playDistantSound(var0, var1, var2, var3, var4, var5, var6, var7, var8);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playLocalSound(@Nullable Player player, @NotNull SoundEvent sound, float volume) {
      Intrinsics.checkNotNullParameter(sound, "sound");
      playLocalSound$default(player, sound, volume, 0.0F, 8, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playLocalSound(@Nullable Player player, @NotNull SoundEvent sound) {
      Intrinsics.checkNotNullParameter(sound, "sound");
      playLocalSound$default(player, sound, 0.0F, 0.0F, 12, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playLocalSound(@NotNull ServerPlayer player, @NotNull SoundEvent sound, float volume) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(sound, "sound");
      playLocalSound$default(player, sound, volume, 0.0F, 8, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playLocalSound(@NotNull ServerPlayer player, @NotNull SoundEvent sound) {
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(sound, "sound");
      playLocalSound$default(player, sound, 0.0F, 0.0F, 12, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void stopSound(@NotNull ServerPlayer player, @Nullable ResourceLocation sound) {
      Intrinsics.checkNotNullParameter(player, "player");
      stopSound$default(player, sound, null, 4, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playDistantSound(
      @NotNull ServerLevel serverLevel,
      @NotNull SoundEvent soundEvent,
      @NotNull Vec3 pos,
      float radius,
      float pitch,
      @Nullable Entity sender,
      @Nullable Entity sourceEntity,
      @Nullable String sourceWeapon
   ) {
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      Intrinsics.checkNotNullParameter(soundEvent, "soundEvent");
      Intrinsics.checkNotNullParameter(pos, "pos");
      playDistantSound$default(serverLevel, soundEvent, pos, radius, pitch, sender, sourceEntity, sourceWeapon, null, 256, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playDistantSound(
      @NotNull ServerLevel serverLevel,
      @NotNull SoundEvent soundEvent,
      @NotNull Vec3 pos,
      float radius,
      float pitch,
      @Nullable Entity sender,
      @Nullable Entity sourceEntity
   ) {
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      Intrinsics.checkNotNullParameter(soundEvent, "soundEvent");
      Intrinsics.checkNotNullParameter(pos, "pos");
      playDistantSound$default(serverLevel, soundEvent, pos, radius, pitch, sender, sourceEntity, null, null, 384, null);
   }

   @JvmStatic
   @JvmOverloads
   public static final void playDistantSound(
      @NotNull ServerLevel serverLevel, @NotNull SoundEvent soundEvent, @NotNull Vec3 pos, float radius, float pitch, @Nullable Entity sender
   ) {
      Intrinsics.checkNotNullParameter(serverLevel, "serverLevel");
      Intrinsics.checkNotNullParameter(soundEvent, "soundEvent");
      Intrinsics.checkNotNullParameter(pos, "pos");
      playDistantSound$default(serverLevel, soundEvent, pos, radius, pitch, sender, null, null, null, 448, null);
   }

   private static final boolean playDistantSound$lambda$0(Vec3 $pos, float $radius, ServerPlayer it) {
      Intrinsics.checkNotNullParameter($pos, "$pos");
      return it.distanceToSqr($pos) < $radius * $radius * 256;
   }

   private static final boolean playDistantSound$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }
}
