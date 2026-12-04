package com.atsuishio.superbwarfare.client.renderer

import com.mojang.blaze3d.platform.NativeImage
import java.util.HashMap
import net.minecraft.client.renderer.texture.DynamicTexture
import net.minecraft.resources.ResourceLocation

public object TextureBrightnessHandler {
   private final val BRIGHTENED_TEXTURES: MutableMap<Pair<ResourceLocation, Int>, ResourceLocation> = (HashMap()) as java.util.Map

   public fun getBrightenedTexture(originalTextureLoc: ResourceLocation, brightnessMultiplier: Float): ResourceLocation {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.initExprents(IfStatement.java:276)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:189)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:148)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc "originalTextureLoc"
      // 003: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 006: aload 1
      // 007: fload 2
      // 008: invokestatic java/lang/Float.floatToIntBits (F)I
      // 00b: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 00e: invokestatic kotlin/TuplesKt.to (Ljava/lang/Object;Ljava/lang/Object;)Lkotlin/Pair
      // 011: astore 3
      // 012: getstatic com/atsuishio/superbwarfare/client/renderer/TextureBrightnessHandler.BRIGHTENED_TEXTURES Ljava/util/Map
      // 015: aload 3
      // 016: invokeinterface java/util/Map.get (Ljava/lang/Object;)Ljava/lang/Object; 2
      // 01b: checkcast net/minecraft/resources/ResourceLocation
      // 01e: astore 4
      // 020: aload 4
      // 022: ifnull 02f
      // 025: aload 4
      // 027: astore 6
      // 029: bipush 0
      // 02a: istore 7
      // 02c: aload 6
      // 02e: areturn
      // 02f: nop
      // 030: invokestatic com/atsuishio/superbwarfare/tools/MinecraftUtil.getMc ()Lnet/minecraft/client/Minecraft
      // 033: invokevirtual net/minecraft/client/Minecraft.getResourceManager ()Lnet/minecraft/server/packs/resources/ResourceManager
      // 036: astore 4
      // 038: aload 4
      // 03a: aload 1
      // 03b: invokeinterface net/minecraft/server/packs/resources/ResourceManager.getResource (Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional; 2
      // 040: invokevirtual java/util/Optional.orElseThrow ()Ljava/lang/Object
      // 043: checkcast net/minecraft/server/packs/resources/Resource
      // 046: astore 5
      // 048: aload 5
      // 04a: invokevirtual net/minecraft/server/packs/resources/Resource.open ()Ljava/io/InputStream
      // 04d: checkcast java/io/Closeable
      // 050: astore 7
      // 052: aconst_null
      // 053: astore 8
      // 055: nop
      // 056: aload 7
      // 058: checkcast java/io/InputStream
      // 05b: astore 9
      // 05d: bipush 0
      // 05e: istore 10
      // 060: aload 9
      // 062: invokestatic com/mojang/blaze3d/platform/NativeImage.read (Ljava/io/InputStream;)Lcom/mojang/blaze3d/platform/NativeImage
      // 065: checkcast java/lang/AutoCloseable
      // 068: astore 11
      // 06a: aconst_null
      // 06b: astore 12
      // 06d: nop
      // 06e: aload 11
      // 070: checkcast com/mojang/blaze3d/platform/NativeImage
      // 073: astore 13
      // 075: bipush 0
      // 076: istore 14
      // 078: getstatic com/atsuishio/superbwarfare/client/renderer/TextureBrightnessHandler.INSTANCE Lcom/atsuishio/superbwarfare/client/renderer/TextureBrightnessHandler
      // 07b: aload 13
      // 07d: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 080: aload 13
      // 082: fload 2
      // 083: invokevirtual com/atsuishio/superbwarfare/client/renderer/TextureBrightnessHandler.brightenImage (Lcom/mojang/blaze3d/platform/NativeImage;F)Lcom/mojang/blaze3d/platform/NativeImage
      // 086: astore 13
      // 088: aload 11
      // 08a: aload 12
      // 08c: invokestatic kotlin/jdk7/AutoCloseableKt.closeFinally (Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
      // 08f: aload 13
      // 091: goto 0a9
      // 094: astore 13
      // 096: aload 13
      // 098: astore 12
      // 09a: aload 13
      // 09c: athrow
      // 09d: astore 13
      // 09f: aload 11
      // 0a1: aload 12
      // 0a3: invokestatic kotlin/jdk7/AutoCloseableKt.closeFinally (Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
      // 0a6: aload 13
      // 0a8: athrow
      // 0a9: nop
      // 0aa: astore 9
      // 0ac: aload 7
      // 0ae: aload 8
      // 0b0: invokestatic kotlin/io/CloseableKt.closeFinally (Ljava/io/Closeable;Ljava/lang/Throwable;)V
      // 0b3: aload 9
      // 0b5: goto 0cd
      // 0b8: astore 9
      // 0ba: aload 9
      // 0bc: astore 8
      // 0be: aload 9
      // 0c0: athrow
      // 0c1: astore 9
      // 0c3: aload 7
      // 0c5: aload 8
      // 0c7: invokestatic kotlin/io/CloseableKt.closeFinally (Ljava/io/Closeable;Ljava/lang/Throwable;)V
      // 0ca: aload 9
      // 0cc: athrow
      // 0cd: astore 6
      // 0cf: new net/minecraft/resources/ResourceLocation
      // 0d2: dup
      // 0d3: aload 1
      // 0d4: invokevirtual net/minecraft/resources/ResourceLocation.getNamespace ()Ljava/lang/String
      // 0d7: aload 1
      // 0d8: invokevirtual net/minecraft/resources/ResourceLocation.getPath ()Ljava/lang/String
      // 0db: dup
      // 0dc: ldc "getPath(...)"
      // 0de: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 0e1: ldc ".png"
      // 0e3: aload 3
      // 0e4: invokevirtual kotlin/Pair.getSecond ()Ljava/lang/Object
      // 0e7: invokedynamic makeConcatWithConstants (Ljava/lang/Object;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "_bright_\u0001.png" ]
      // 0ec: bipush 0
      // 0ed: bipush 4
      // 0ee: aconst_null
      // 0ef: invokestatic kotlin/text/StringsKt.replace$default (Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Ljava/lang/String
      // 0f2: invokespecial net/minecraft/resources/ResourceLocation.<init> (Ljava/lang/String;Ljava/lang/String;)V
      // 0f5: astore 7
      // 0f7: new com/atsuishio/superbwarfare/client/renderer/TextureBrightnessHandler$UploadedTexture
      // 0fa: dup
      // 0fb: aload 6
      // 0fd: invokespecial com/atsuishio/superbwarfare/client/renderer/TextureBrightnessHandler$UploadedTexture.<init> (Lcom/mojang/blaze3d/platform/NativeImage;)V
      // 100: astore 8
      // 102: invokestatic com/atsuishio/superbwarfare/tools/MinecraftUtil.getMc ()Lnet/minecraft/client/Minecraft
      // 105: getfield net/minecraft/client/Minecraft.textureManager Lnet/minecraft/client/renderer/texture/TextureManager
      // 108: aload 7
      // 10a: aload 8
      // 10c: checkcast net/minecraft/client/renderer/texture/AbstractTexture
      // 10f: invokevirtual net/minecraft/client/renderer/texture/TextureManager.register (Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/renderer/texture/AbstractTexture;)V
      // 112: invokestatic com/mojang/blaze3d/systems/RenderSystem.isOnRenderThread ()Z
      // 115: ifeq 11e
      // 118: aload 8
      // 11a: aconst_null
      // 11b: invokevirtual com/atsuishio/superbwarfare/client/renderer/TextureBrightnessHandler$UploadedTexture.setPixels (Lcom/mojang/blaze3d/platform/NativeImage;)V
      // 11e: getstatic com/atsuishio/superbwarfare/client/renderer/TextureBrightnessHandler.BRIGHTENED_TEXTURES Ljava/util/Map
      // 121: aload 3
      // 122: aload 7
      // 124: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 129: pop
      // 12a: aload 7
      // 12c: areturn
      // 12d: astore 5
      // 12f: aload 5
      // 131: invokevirtual java/lang/Exception.printStackTrace ()V
      // 134: aload 1
      // 135: areturn
   }

   public fun brightenImage(original: NativeImage, multiplier: Float): NativeImage {
      val brightened: NativeImage = NativeImage(original.getWidth(), original.getHeight(), false)
      var x: Int = 0

      for (int var5 = original.getWidth(); x < var5; x++) {
         var y: Int = 0

         for (int var7 = original.getHeight(); y < var7; y++) {
            val color: Int = original.getPixelRGBA(x, y)
            brightened.setPixelRGBA(
               x,
               y,
               (color shr 24 and 255) shl 24 or Math.min(255, (int)((color shr 16 and 255).toFloat() * multiplier)) shl 16 or Math.min(
                  255, (int)((color shr 8 and 255).toFloat() * multiplier)
               ) shl 8 or Math.min(255, (int)((color and 255).toFloat() * multiplier))
            )
         }
      }

      return brightened
   }

   private class UploadedTexture(image: NativeImage) : DynamicTexture(image) {
      public open fun close() {
         super.close()
         this.releaseId()
      }
   }
}
