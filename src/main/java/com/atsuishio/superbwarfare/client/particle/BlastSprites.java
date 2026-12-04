package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.Mod;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class BlastSprites {
   @NotNull
   public static final BlastSprites INSTANCE = new BlastSprites();
   public static final int FIREBALL_FRAMES = 8;
   public static final int SOOT_FRAMES = 6;
   public static final double PUFF_FILL = 1.35;
   @Nullable
   private static volatile SpriteSet fireballSet;
   @Nullable
   private static volatile SpriteSet sootSet;
   @Nullable
   private static volatile SpriteSet shockwaveSet;
   private static volatile boolean warned;
   @NotNull
   private static final ParticleProvider<SimpleParticleType> NONE = BlastSprites::NONE$lambda$0;

   private BlastSprites() {
   }

   @NotNull
   public final ParticleProvider<SimpleParticleType> fireball(@NotNull SpriteSet set) {
      Intrinsics.checkNotNullParameter(set, "set");
      fireballSet = set;
      return NONE;
   }

   @NotNull
   public final ParticleProvider<SimpleParticleType> soot(@NotNull SpriteSet set) {
      Intrinsics.checkNotNullParameter(set, "set");
      sootSet = set;
      return NONE;
   }

   @NotNull
   public final ParticleProvider<SimpleParticleType> shockwave(@NotNull SpriteSet set) {
      Intrinsics.checkNotNullParameter(set, "set");
      shockwaveSet = set;
      return NONE;
   }

   @Nullable
   public final TextureAtlasSprite[] fireballFrames() {
      return this.frames(fireballSet, 8, "blast_fireball");
   }

   @Nullable
   public final TextureAtlasSprite[] sootFrames() {
      return this.frames(sootSet, 6, "blast_soot");
   }

   @Nullable
   public final TextureAtlasSprite[] glowSprites() {
      return this.frames(shockwaveSet, 2, "blast_shockwave");
   }

   private final TextureAtlasSprite[] frames(SpriteSet set, int count, String name) {
      if (set == null) {
         if (!warned) {
            warned = true;
            Mod.LOGGER.warn("TNT blast sprites '{}' are not registered; blast presentation skipped", name);
         }

         return null;
      } else {
         int lifetime = Math.max(1, count - 1);
         int var5 = 0;

         TextureAtlasSprite[] var6;
         for (var6 = new TextureAtlasSprite[count]; var5 < count; var5++) {
            TextureAtlasSprite var10002 = set.get(var5, lifetime);
            Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
            var6[var5] = var10002;
         }

         return var6;
      }
   }

   private static final Particle NONE$lambda$0(
      SimpleParticleType var0, ClientLevel var1, double var2, double var4, double var6, double var8, double var10, double var12
   ) {
      return null;
   }
}
