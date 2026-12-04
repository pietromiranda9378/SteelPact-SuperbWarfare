package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.NotNull;

public final class SmartTextureBrightener {
   @NotNull
   public static final SmartTextureBrightener INSTANCE = new SmartTextureBrightener();
   @NotNull
   private static final Map<ResourceLocation, Float> BRIGHTNESS_CACHE = new HashMap<>();
   @NotNull
   private static final Map<ResourceLocation, ResourceLocation> PROCESSED_TEXTURES = new HashMap<>();

   private SmartTextureBrightener() {
   }

   public final float calculatePerceivedBrightness(@NotNull NativeImage image) {
      Intrinsics.checkNotNullParameter(image, "image");
      long totalLuminance = 0L;
      int pixelCount = 0;
      int x = 0;

      for (int var6 = image.getWidth(); x < var6; x++) {
         int y = 0;

         for (int var8 = image.getHeight(); y < var8; y++) {
            int color = image.getPixelRGBA(x, y);
            int alpha = color >> 24 & 0xFF;
            if (alpha > 10) {
               float r = (color >> 16 & 0xFF) / 255.0F;
               float g = (color >> 8 & 0xFF) / 255.0F;
               float b = (color & 0xFF) / 255.0F;
               float luminance = 0.2126F * r + 0.7152F * g + 0.0722F * b;
               totalLuminance += (int)(luminance * 255);
               pixelCount++;
            }
         }
      }

      return pixelCount == 0 ? 0.5F : (float)totalLuminance / (pixelCount * 255);
   }

   @NotNull
   public final SmartTextureBrightener.BrightnessCategory analyzeBrightnessDistribution(@NotNull NativeImage image) {
      Intrinsics.checkNotNullParameter(image, "image");
      int darkPixels = 0;
      int midPixels = 0;
      int brightPixels = 0;
      int totalPixels = 0;
      int x = 0;

      for (int brightRatio = image.getWidth(); x < brightRatio; x++) {
         int y = 0;

         for (int var9 = image.getHeight(); y < var9; y++) {
            int color = image.getPixelRGBA(x, y);
            int alpha = color >> 24 & 0xFF;
            if (alpha > 10) {
               float r = (color >> 16 & 0xFF) / 255.0F;
               float g = (color >> 8 & 0xFF) / 255.0F;
               float b = (color & 0xFF) / 255.0F;
               float luminance = 0.2126F * r + 0.7152F * g + 0.0722F * b;
               if (luminance < 0.3F) {
                  darkPixels++;
               } else if (luminance < 0.7F) {
                  midPixels++;
               } else {
                  brightPixels++;
               }

               totalPixels++;
            }
         }
      }

      if (totalPixels == 0) {
         return SmartTextureBrightener.BrightnessCategory.NORMAL;
      } else {
         float darkRatio = (float)darkPixels / totalPixels;
         float brightRatio = (float)brightPixels / totalPixels;
         if (darkRatio > 0.6F) {
            return SmartTextureBrightener.BrightnessCategory.DARK;
         } else {
            return brightRatio > 0.6F ? SmartTextureBrightener.BrightnessCategory.BRIGHT : SmartTextureBrightener.BrightnessCategory.NORMAL;
         }
      }
   }

   public final float calculateDynamicBrightnessFactor(@NotNull NativeImage image) {
      Intrinsics.checkNotNullParameter(image, "image");
      float averageBrightness = this.calculatePerceivedBrightness(image);
      SmartTextureBrightener.BrightnessCategory category = this.analyzeBrightnessDistribution(image);
      float baseFactor = 0.0F;
      if (averageBrightness < 0.2F) {
         baseFactor = 1.8F + (0.2F - averageBrightness) * 2.0F;
      } else if (averageBrightness < 0.4F) {
         baseFactor = 1.3F + (0.4F - averageBrightness) * 1.25F;
      } else if (averageBrightness < 0.6F) {
         baseFactor = 1.0F + (0.6F - averageBrightness) * 0.5F;
      } else if (averageBrightness < 0.8F) {
         baseFactor = 1.0F - (averageBrightness - 0.6F) * 0.25F;
      } else {
         baseFactor = 0.85F - (averageBrightness - 0.8F) * 0.5F;
      }
      baseFactor *= switch (category) {
         case DARK -> 1.1F;
         case BRIGHT -> 0.9F;
         default -> 1.0F;
      };
      return Math.max(0.5F, Math.min(3.0F, baseFactor));
   }

   @NotNull
   public final NativeImage smartBrighten(@NotNull NativeImage original, float targetBrightness) {
      Intrinsics.checkNotNullParameter(original, "original");
      float currentBrightness = this.calculatePerceivedBrightness(original);
      float dynamicFactor = this.calculateDynamicBrightnessFactor(original);
      float factor = 0.0F;
      if (targetBrightness > 0.0F) {
         factor = targetBrightness / Math.max(currentBrightness, 0.01F);
         factor = (factor + dynamicFactor) / 2.0F;
      } else {
         factor = dynamicFactor;
      }

      return this.applyAdaptiveBrightness(original, factor);
   }

   @NotNull
   public final NativeImage applyAdaptiveBrightness(@NotNull NativeImage original, float baseFactor) {
      Intrinsics.checkNotNullParameter(original, "original");
      NativeImage result = new NativeImage(original.getWidth(), original.getHeight(), false);
      int x = 0;

      for (int var5 = original.getWidth(); x < var5; x++) {
         int y = 0;

         for (int var7 = original.getHeight(); y < var7; y++) {
            int color = original.getPixelRGBA(x, y);
            int alpha = color >> 24 & 0xFF;
            if (alpha > 10) {
               float r = (color >> 16 & 0xFF) / 255.0F;
               float g = (color >> 8 & 0xFF) / 255.0F;
               float b = (color & 0xFF) / 255.0F;
               float luminance = 0.2126F * r + 0.7152F * g + 0.0722F * b;
               float localFactor = luminance < 0.2F
                  ? baseFactor * 1.1F
                  : (luminance < 0.5F ? baseFactor : (luminance < 0.8F ? baseFactor * 0.95F : baseFactor * 0.9F));
               r = this.applyBrightnessCurve(r + 0.05F, localFactor);
               g = this.applyBrightnessCurve(g + 0.05F, localFactor);
               b = this.applyBrightnessCurve(b + 0.05F, localFactor);
               int newColor = alpha << 24 | (int)(r * 255) << 16 | (int)(g * 255) << 8 | (int)(b * 255);
               result.setPixelRGBA(x, y, newColor);
            } else {
               result.setPixelRGBA(x, y, color);
            }
         }
      }

      return result;
   }

   private final float applyBrightnessCurve(float value, float factor) {
      return factor >= 1.0F ? 1.0F - (float)Math.exp(-factor * value) : (float)Math.pow(value, 1.0F / factor);
   }

   @JvmStatic
   @NotNull
   public static final ResourceLocation getSmartBrightenedTexture(@NotNull ResourceLocation originalLoc, float targetBrightness) {
      Intrinsics.checkNotNullParameter(originalLoc, "originalLoc");
      if (PROCESSED_TEXTURES.containsKey(originalLoc)) {
         Object var10 = PROCESSED_TEXTURES.get(originalLoc);
         Intrinsics.checkNotNull(var10);
         return (ResourceLocation)var10;
      } else {
         try {
            ResourceManager resourceManager = MinecraftUtil.getMc().getResourceManager();
            Resource resource = (Resource)resourceManager.getResource(originalLoc).orElseThrow();
            NativeImage originalImage = NativeImage.read(resource.open());
            SmartTextureBrightener var10000 = INSTANCE;
            Intrinsics.checkNotNull(originalImage);
            NativeImage brightenedImage = var10000.smartBrighten(originalImage, targetBrightness);
            originalImage.close();
            String var10002 = originalLoc.getNamespace();
            String var10003 = originalLoc.getPath();
            Intrinsics.checkNotNullExpressionValue(var10003, "getPath(...)");
            ResourceLocation newTextureLoc = new ResourceLocation(var10002, StringsKt.replace$default(var10003, ".png", "_smartbright.png", false, 4, null));
            Minecraft.getInstance().getTextureManager().register(newTextureLoc, (AbstractTexture)(new DynamicTexture(brightenedImage)));
            float usedFactor = INSTANCE.calculateDynamicBrightnessFactor(brightenedImage);
            Float var8 = usedFactor;
            BRIGHTNESS_CACHE.put(originalLoc, var8);
            PROCESSED_TEXTURES.put(originalLoc, newTextureLoc);
            brightenedImage.close();
            return newTextureLoc;
         } catch (Exception var9) {
            var9.printStackTrace();
            return originalLoc;
         }
      }
   }

      public static enum BrightnessCategory {
      DARK,
      NORMAL,
      BRIGHT;

      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

      @NotNull
      public static EnumEntries<SmartTextureBrightener.BrightnessCategory> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final SmartTextureBrightener.BrightnessCategory[] $values() {
         return new SmartTextureBrightener.BrightnessCategory[]{DARK, NORMAL, BRIGHT};
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[SmartTextureBrightener.BrightnessCategory.values().length];

         try {
            var0[SmartTextureBrightener.BrightnessCategory.DARK.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[SmartTextureBrightener.BrightnessCategory.BRIGHT.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
