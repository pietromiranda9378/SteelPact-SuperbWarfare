package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.io.CloseableKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.NotNull;

public final class TextureBrightnessHandler {
   @NotNull
   public static final TextureBrightnessHandler INSTANCE = new TextureBrightnessHandler();
   @NotNull
   private static final Map<Pair<ResourceLocation, Integer>, ResourceLocation> BRIGHTENED_TEXTURES = new HashMap<>();

   private TextureBrightnessHandler() {
   }

   @NotNull
   public final ResourceLocation getBrightenedTexture(@NotNull ResourceLocation originalTextureLoc, float brightnessMultiplier) {
      Intrinsics.checkNotNullParameter(originalTextureLoc, "originalTextureLoc");
      Pair key = TuplesKt.to(originalTextureLoc, Float.floatToIntBits(brightnessMultiplier));
      ResourceLocation resourceManager = BRIGHTENED_TEXTURES.get(key);
      if (resourceManager != null) {
         int $i$a$-let-TextureBrightnessHandler$getBrightenedTexture$1 = 0;
         return resourceManager;
      } else {
         try {
            ResourceManager resourceManagerx = MinecraftUtil.getMc().getResourceManager();
            Resource resource = (Resource)resourceManagerx.getResource(originalTextureLoc).orElseThrow();
            var newTextureLoc = resource.open();
            Throwable texture = null;

            NativeImage var34;
            try {
               InputStream stream = newTextureLoc;
               int $i$a$-use-TextureBrightnessHandler$getBrightenedTexture$brightenedImage$1 = 0;
               var var11 = (AutoCloseable & NativeImage)NativeImage.read(stream);
               Throwable var12 = null;

               NativeImage original;
               try {
                  original = (NativeImage)var11;
                  int $i$a$-use-TextureBrightnessHandler$getBrightenedTexture$brightenedImage$1$1 = 0;
                  TextureBrightnessHandler var10000 = INSTANCE;
                  Intrinsics.checkNotNull(original);
                  original = var10000.brightenImage(original, brightnessMultiplier);
               } catch (Throwable var25) {
                  var12 = var25;
                  throw var25;
               } finally {
                  AutoCloseableKt.closeFinally(var11, var12);
               }

               var34 = original;
            } catch (Throwable var27) {
               texture = var27;
               throw var27;
            } finally {
               CloseableKt.closeFinally(newTextureLoc, texture);
            }

            String var10002 = originalTextureLoc.getNamespace();
            String var10003 = originalTextureLoc.getPath();
            Intrinsics.checkNotNullExpressionValue(var10003, "getPath(...)");
            ResourceLocation var31 = new ResourceLocation(
               var10002, StringsKt.replace$default(var10003, ".png", "_bright_" + key.getSecond() + ".png", false, 4, null)
            );
            TextureBrightnessHandler.UploadedTexture var33 = new TextureBrightnessHandler.UploadedTexture(var34);
            MinecraftUtil.getMc().textureManager.register(var31, (AbstractTexture)var33);
            if (RenderSystem.isOnRenderThread()) {
               var33.setPixels(null);
            }

            BRIGHTENED_TEXTURES.put(key, var31);
            return var31;
         } catch (Exception var29) {
            var29.printStackTrace();
            return originalTextureLoc;
         }
      }
   }

   @NotNull
   public final NativeImage brightenImage(@NotNull NativeImage original, float multiplier) {
      Intrinsics.checkNotNullParameter(original, "original");
      NativeImage brightened = new NativeImage(original.getWidth(), original.getHeight(), false);
      int x = 0;

      for (int var5 = original.getWidth(); x < var5; x++) {
         int y = 0;

         for (int var7 = original.getHeight(); y < var7; y++) {
            int color = original.getPixelRGBA(x, y);
            int alpha = color >> 24 & 0xFF;
            int red = color >> 16 & 0xFF;
            int green = color >> 8 & 0xFF;
            int blue = color & 0xFF;
            red = Math.min(255, (int)(red * multiplier));
            green = Math.min(255, (int)(green * multiplier));
            blue = Math.min(255, (int)(blue * multiplier));
            int newColor = alpha << 24 | red << 16 | green << 8 | blue;
            brightened.setPixelRGBA(x, y, newColor);
         }
      }

      return brightened;
   }

      private static final class UploadedTexture extends DynamicTexture {
      public UploadedTexture(@NotNull NativeImage image) {
         Intrinsics.checkNotNullParameter(image, "image");
         super(image);
      }

      public void close() {
         super.close();
         this.releaseId();
      }
   }
}
