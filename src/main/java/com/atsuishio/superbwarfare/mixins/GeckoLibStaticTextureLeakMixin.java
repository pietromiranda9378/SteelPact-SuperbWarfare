package com.atsuishio.superbwarfare.mixins;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.cache.texture.AnimatableTexture;

@Mixin(AnimatableTexture.class)
public abstract class GeckoLibStaticTextureLeakMixin {
   @Unique
   private static final String SBW$VERIFIED_GECKOLIB = "4.8.4";
   @Unique
   private static volatile boolean sbw$geckoLibVerified;
   @Unique
   private NativeImage sbw$decodedImage;

   @Shadow(remap = false)
   public abstract boolean isAnimated();

   @ModifyVariable(method = "load", at = @At("STORE"), ordinal = 0, require = 1, allow = 1)
   private NativeImage sbw$rememberDecodedImage(NativeImage image) {
      if (this.sbw$decodedImage != null) {
         throw new IllegalStateException(
            "GeckoLib AnimatableTexture.load decoded a second image before the first was handled; GeckoLibStaticTextureLeakMixin no longer matches GeckoLib"
         );
      } else {
         this.sbw$decodedImage = image;
         return image;
      }
   }

   @Inject(method = "load", at = @At("RETURN"), require = 1)
   private void sbw$closeAbandonedImage(ResourceManager manager, CallbackInfo ci) {
      sbw$requireVerifiedGeckoLib();
      NativeImage image = this.sbw$decodedImage;
      this.sbw$decodedImage = null;
      if (image == null) {
         throw new IllegalStateException(
            "GeckoLib AnimatableTexture.load returned without a decoded image; GeckoLibStaticTextureLeakMixin no longer matches GeckoLib"
         );
      } else {
         if (!this.isAnimated()) {
            image.close();
         }
      }
   }

   @Unique
   private static void sbw$requireVerifiedGeckoLib() {
      if (!sbw$geckoLibVerified) {
         String version = ((ModContainer)ModList.get()
               .getModContainerById("geckolib")
               .orElseThrow(() -> new IllegalStateException("GeckoLibStaticTextureLeakMixin applied but GeckoLib is not loaded")))
            .getModInfo()
            .getVersion()
            .toString();
         if (!"4.8.4".equals(version)) {
            throw new IllegalStateException(
               "GeckoLib "
                  + version
                  + " is not the bytecode-verified 4.8.4: re-verify AnimatableTexture.load before GeckoLibStaticTextureLeakMixin closes its image"
            );
         } else {
            sbw$geckoLibVerified = true;
         }
      }
   }
}
