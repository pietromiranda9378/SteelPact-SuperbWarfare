package com.atsuishio.superbwarfare.tools;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.screens.DogTagEditorScreen;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.List;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.random.Random;
import kotlin.random.Random.Default;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public final class SpritePixelHelper {
   @NotNull
   public static final SpritePixelHelper INSTANCE = new SpritePixelHelper();
   @NotNull
   private static final Default RANDOM = Random.Default;

   private SpritePixelHelper() {
   }

   public final int getRandomPixelRGB(@NotNull TextureAtlasSprite sprite, int frame) {
      Intrinsics.checkNotNullParameter(sprite, "sprite");
      int width = sprite.contents().width();
      int height = sprite.contents().height();
      int x = RANDOM.nextInt(width);
      int y = RANDOM.nextInt(height);
      int colors = sprite.getPixelRGBA(frame, x, y);
      int blue = colors >> 16 & 0xFF;
      int green = colors >> 8 & 0xFF;
      int red = colors & 0xFF;
      return red << 16 | green << 8 | blue;
   }

   @NotNull
   public final ResourceLocation getDogTagIcon(@NotNull List<? extends List<Short>> list, @NotNull String path) {
      Intrinsics.checkNotNullParameter(list, "list");
      Intrinsics.checkNotNullParameter(path, "path");
      NativeImage newDogTagIcon = this.createDogTagImage(list);
      Mod.Companion var10000 = Mod.Companion;
      Locale var10001 = Locale.ROOT;
      Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
      String var6 = path.toLowerCase(var10001);
      Intrinsics.checkNotNullExpressionValue(var6, "toLowerCase(...)");
      ResourceLocation newTextureLoc = var10000.loc(var6 + "_dog_tag.png");
      MinecraftUtil.getMc().textureManager.register(newTextureLoc, (AbstractTexture)(new DynamicTexture(newDogTagIcon)));
      return newTextureLoc;
   }

   private final NativeImage createDogTagImage(List<? extends List<Short>> icon) {
      NativeImage dogTag = new NativeImage(16, 16, false);
      Iterable $this$forEachIndexed$iv = icon;
      int $i$f$forEachIndexed = 0;
      int index$iv = 0;

      for (Object item$iv : $this$forEachIndexed$iv) {
         int var8 = index$iv++;
         if (var8 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         List shorts = (List)item$iv;
         int x = var8;
         int $i$a$-forEachIndexed-SpritePixelHelper$createDogTagImage$1 = 0;
         if (var8 < 16) {
            Iterable $this$forEachIndexed$ivx = shorts;
            int $i$f$forEachIndexedx = 0;
            int index$ivx = 0;

            for (Object item$ivx : $this$forEachIndexed$ivx) {
               int var17 = index$ivx++;
               if (var17 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               short s = ((Number)item$ivx).shortValue();
               int $i$a$-forEachIndexed-SpritePixelHelper$createDogTagImage$1$1 = 0;
               if (var17 < 16) {
                  if (s == -1) {
                     dogTag.setPixelRGBA(x, var17, 0);
                  } else {
                     int color = DogTagEditorScreen.Companion.getColorByNum(s);
                     dogTag.setPixelRGBA(x, var17, INSTANCE.argbToAbgr(color));
                  }
               }
            }
         }
      }

      return dogTag;
   }

   public final int argbToAbgr(int argb) {
      int a = argb >> 24 & 0xFF;
      int r = argb >> 16 & 0xFF;
      int g = argb >> 8 & 0xFF;
      int b = argb & 0xFF;
      return a << 24 | b << 16 | g << 8 | r;
   }
}
