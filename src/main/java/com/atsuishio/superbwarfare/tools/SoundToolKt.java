package com.atsuishio.superbwarfare.tools;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SoundToolKt {
   public static final void playLocalSound(@Nullable Player $this$playLocalSound, @NotNull SoundEvent sound, float volume, float pitch) {
      Intrinsics.checkNotNullParameter(sound, "sound");
      SoundTool.playLocalSound($this$playLocalSound, sound, volume, pitch);
   }

   // $VF: synthetic method
   public static void playLocalSound$default(Player var0, SoundEvent var1, float var2, float var3, int var4, Object var5) {
      if ((var4 & 2) != 0) {
         var2 = 1.0F;
      }

      if ((var4 & 4) != 0) {
         var3 = 1.0F;
      }

      playLocalSound(var0, var1, var2, var3);
   }

   public static final void playLocalSound(
      @NotNull ServerPlayer $this$playLocalSound, @NotNull SoundEvent sound, @NotNull SoundSource source, float volume, float pitch
   ) {
      Intrinsics.checkNotNullParameter($this$playLocalSound, "<this>");
      Intrinsics.checkNotNullParameter(sound, "sound");
      Intrinsics.checkNotNullParameter(source, "source");
      SoundTool.playLocalSound($this$playLocalSound, sound, source, volume, pitch);
   }

   // $VF: synthetic method
   public static void playLocalSound$default(ServerPlayer var0, SoundEvent var1, SoundSource var2, float var3, float var4, int var5, Object var6) {
      if ((var5 & 2) != 0) {
         var2 = SoundSource.PLAYERS;
      }

      if ((var5 & 4) != 0) {
         var3 = 1.0F;
      }

      if ((var5 & 8) != 0) {
         var4 = 1.0F;
      }

      playLocalSound(var0, var1, var2, var3, var4);
   }

   public static final void stopSound(@NotNull ServerPlayer $this$stopSound, @Nullable ResourceLocation sound, @Nullable SoundSource source) {
      Intrinsics.checkNotNullParameter($this$stopSound, "<this>");
      SoundTool.stopSound($this$stopSound, sound, source);
   }

   // $VF: synthetic method
   public static void stopSound$default(ServerPlayer var0, ResourceLocation var1, SoundSource var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = SoundSource.PLAYERS;
      }

      stopSound(var0, var1, var2);
   }
}
