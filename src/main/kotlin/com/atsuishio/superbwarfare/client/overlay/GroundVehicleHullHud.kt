package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.overlay.VehicleHullRaster.Image
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.ModelResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.Closeable
import java.io.InputStream
import java.util.HashMap
import java.util.LinkedHashMap
import java.util.concurrent.CompletableFuture
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.Resource
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net/minecraftforge/fml/common/Mod.EventBusSubscriber.Bus

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare", bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
public object GroundVehicleHullHud {
   private final val backendModels: HashMap<ResourceLocation, ResourceLocation> = HashMap()
   private final val cache: LinkedHashMap<ResourceLocation, com.atsuishio.superbwarfare.client.overlay.GroundVehicleHullHud.Entry> =
      LinkedHashMap(16, 0.75F, true)

   @JvmStatic
   public fun registerModel(backend: ResourceLocation, model: ResourceLocation) {
      if (backendModels.size() < 512 || backendModels.containsKey(backend)) {
         backendModels.put(backend, model)
      }
   }

   @SubscribeEvent
   public fun reload(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener((GroundVehicleHullHud::reload$lambda$1) as PreparableReloadListener)
   }

   private fun close(entry: com.atsuishio.superbwarfare.client.overlay.GroundVehicleHullHud.Entry) {
      entry.getFuture().cancel(false)
      val var10000: ResourceLocation = entry.getTexture()
      if (var10000 != null) {
         Minecraft.getInstance().textureManager.release(var10000)
      }
   }

   public fun sourceOf(vehicle: VehicleEntity): ResourceLocation? {
      val model: ModelResource = VehicleResource.getDefault(vehicle).getModel()
      return if (model.getGeometryBackend() != null) backendModels.get(model.getGeometryBackend()) else model.model
   }

   public fun draw(g: GuiGraphics, vehicle: VehicleEntity): Image? {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.initExprents(IfStatement.java:276)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:189)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:148)
      //
      // Bytecode:
      // 000: aload 1
      // 001: ldc "g"
      // 003: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 006: aload 2
      // 007: ldc "vehicle"
      // 009: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullParameter (Ljava/lang/Object;Ljava/lang/String;)V
      // 00c: aload 0
      // 00d: aload 2
      // 00e: invokevirtual com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud.sourceOf (Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;)Lnet/minecraft/resources/ResourceLocation
      // 011: dup
      // 012: ifnonnull 018
      // 015: pop
      // 016: aconst_null
      // 017: areturn
      // 018: astore 3
      // 019: invokestatic net/minecraft/client/Minecraft.getInstance ()Lnet/minecraft/client/Minecraft
      // 01c: astore 4
      // 01e: getstatic com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud.cache Ljava/util/LinkedHashMap
      // 021: checkcast java/util/Map
      // 024: astore 6
      // 026: bipush 0
      // 027: istore 7
      // 029: aload 6
      // 02b: aload 3
      // 02c: invokeinterface java/util/Map.get (Ljava/lang/Object;)Ljava/lang/Object; 2
      // 031: astore 8
      // 033: aload 8
      // 035: ifnonnull 0be
      // 038: bipush 0
      // 039: istore 9
      // 03b: getstatic com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud.cache Ljava/util/LinkedHashMap
      // 03e: invokevirtual java/util/LinkedHashMap.size ()I
      // 041: bipush 64
      // 043: if_icmplt 082
      // 046: getstatic com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud.cache Ljava/util/LinkedHashMap
      // 049: invokevirtual java/util/LinkedHashMap.entrySet ()Ljava/util/Set
      // 04c: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
      // 051: astore 10
      // 053: aload 10
      // 055: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 05a: dup
      // 05b: ldc "next(...)"
      // 05d: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 060: checkcast java/util/Map$Entry
      // 063: astore 11
      // 065: getstatic com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud.INSTANCE Lcom/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud
      // 068: aload 11
      // 06a: invokeinterface java/util/Map$Entry.getValue ()Ljava/lang/Object; 1
      // 06f: dup
      // 070: ldc "<get-value>(...)"
      // 072: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 075: checkcast com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry
      // 078: invokespecial com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud.close (Lcom/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry;)V
      // 07b: aload 10
      // 07d: invokeinterface java/util/Iterator.remove ()V 1
      // 082: aload 4
      // 084: invokevirtual net/minecraft/client/Minecraft.getResourceManager ()Lnet/minecraft/server/packs/resources/ResourceManager
      // 087: astore 10
      // 089: new com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry
      // 08c: dup
      // 08d: aload 10
      // 08f: aload 3
      // 090: invokedynamic get (Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/ResourceLocation;)Ljava/util/function/Supplier; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ ()Ljava/lang/Object;, com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud.draw$lambda$6$lambda$5 (Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/resources/ResourceLocation;)Lcom/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image;, ()Lcom/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image; ]
      // 095: invokestatic net/minecraft/Util.backgroundExecutor ()Ljava/util/concurrent/ExecutorService
      // 098: checkcast java/util/concurrent/Executor
      // 09b: invokestatic java/util/concurrent/CompletableFuture.supplyAsync (Ljava/util/function/Supplier;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/CompletableFuture
      // 09e: dup
      // 09f: ldc_w "supplyAsync(...)"
      // 0a2: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 0a5: aconst_null
      // 0a6: bipush 2
      // 0a7: aconst_null
      // 0a8: invokespecial com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry.<init> (Ljava/util/concurrent/CompletableFuture;Lnet/minecraft/resources/ResourceLocation;ILkotlin/jvm/internal/DefaultConstructorMarker;)V
      // 0ab: nop
      // 0ac: astore 12
      // 0ae: aload 6
      // 0b0: aload 3
      // 0b1: aload 12
      // 0b3: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 0b8: pop
      // 0b9: aload 12
      // 0bb: goto 0c0
      // 0be: aload 8
      // 0c0: nop
      // 0c1: checkcast com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry
      // 0c4: astore 5
      // 0c6: aload 5
      // 0c8: invokevirtual com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry.getFuture ()Ljava/util/concurrent/CompletableFuture
      // 0cb: aconst_null
      // 0cc: invokevirtual java/util/concurrent/CompletableFuture.getNow (Ljava/lang/Object;)Ljava/lang/Object
      // 0cf: checkcast com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image
      // 0d2: dup
      // 0d3: ifnonnull 0d9
      // 0d6: pop
      // 0d7: aconst_null
      // 0d8: areturn
      // 0d9: astore 6
      // 0db: aload 5
      // 0dd: invokevirtual com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry.getTexture ()Lnet/minecraft/resources/ResourceLocation
      // 0e0: ifnonnull 16e
      // 0e3: new com/mojang/blaze3d/platform/NativeImage
      // 0e6: dup
      // 0e7: aload 6
      // 0e9: invokevirtual com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image.getSize ()I
      // 0ec: aload 6
      // 0ee: invokevirtual com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image.getSize ()I
      // 0f1: bipush 0
      // 0f2: invokespecial com/mojang/blaze3d/platform/NativeImage.<init> (IIZ)V
      // 0f5: astore 7
      // 0f7: bipush 0
      // 0f8: istore 8
      // 0fa: aload 6
      // 0fc: invokevirtual com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image.getSize ()I
      // 0ff: istore 9
      // 101: iload 8
      // 103: iload 9
      // 105: if_icmpge 14a
      // 108: bipush 0
      // 109: istore 10
      // 10b: aload 6
      // 10d: invokevirtual com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image.getSize ()I
      // 110: istore 11
      // 112: iload 10
      // 114: iload 11
      // 116: if_icmpge 144
      // 119: aload 7
      // 11b: iload 10
      // 11d: iload 8
      // 11f: aload 6
      // 121: invokevirtual com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image.getAlpha ()[B
      // 124: iload 8
      // 126: aload 6
      // 128: invokevirtual com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image.getSize ()I
      // 12b: imul
      // 12c: iload 10
      // 12e: iadd
      // 12f: baload
      // 130: sipush 255
      // 133: iand
      // 134: bipush 24
      // 136: ishl
      // 137: ldc_w 16777215
      // 13a: ior
      // 13b: invokevirtual com/mojang/blaze3d/platform/NativeImage.setPixelRGBA (III)V
      // 13e: iinc 10 1
      // 141: goto 112
      // 144: iinc 8 1
      // 147: goto 101
      // 14a: new net/minecraft/client/renderer/texture/DynamicTexture
      // 14d: dup
      // 14e: aload 7
      // 150: invokespecial net/minecraft/client/renderer/texture/DynamicTexture.<init> (Lcom/mojang/blaze3d/platform/NativeImage;)V
      // 153: astore 8
      // 155: aload 8
      // 157: bipush 1
      // 158: bipush 0
      // 159: invokevirtual net/minecraft/client/renderer/texture/DynamicTexture.setFilter (ZZ)V
      // 15c: aload 5
      // 15e: aload 4
      // 160: getfield net/minecraft/client/Minecraft.textureManager Lnet/minecraft/client/renderer/texture/TextureManager
      // 163: ldc_w "vehicle_hud_hull"
      // 166: aload 8
      // 168: invokevirtual net/minecraft/client/renderer/texture/TextureManager.register (Ljava/lang/String;Lnet/minecraft/client/renderer/texture/DynamicTexture;)Lnet/minecraft/resources/ResourceLocation
      // 16b: invokevirtual com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry.setTexture (Lnet/minecraft/resources/ResourceLocation;)V
      // 16e: aload 1
      // 16f: invokevirtual net/minecraft/client/gui/GuiGraphics.flush ()V
      // 172: invokestatic com/mojang/blaze3d/systems/RenderSystem.enableBlend ()V
      // 175: ldc_w 0.6
      // 178: ldc_w 0.66
      // 17b: ldc_w 0.72
      // 17e: ldc_w 0.85
      // 181: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderColor (FFFF)V
      // 184: nop
      // 185: aload 1
      // 186: aload 5
      // 188: invokevirtual com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry.getTexture ()Lnet/minecraft/resources/ResourceLocation
      // 18b: dup
      // 18c: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 18f: bipush -18
      // 191: bipush -18
      // 193: fconst_0
      // 194: fconst_0
      // 195: bipush 36
      // 197: bipush 36
      // 199: bipush 36
      // 19b: bipush 36
      // 19d: invokevirtual net/minecraft/client/gui/GuiGraphics.blit (Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V
      // 1a0: fconst_1
      // 1a1: fconst_1
      // 1a2: fconst_1
      // 1a3: fconst_1
      // 1a4: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderColor (FFFF)V
      // 1a7: goto 1b6
      // 1aa: astore 7
      // 1ac: fconst_1
      // 1ad: fconst_1
      // 1ae: fconst_1
      // 1af: fconst_1
      // 1b0: invokestatic com/mojang/blaze3d/systems/RenderSystem.setShaderColor (FFFF)V
      // 1b3: aload 7
      // 1b5: athrow
      // 1b6: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.isClientEnabled ()Z
      // 1b9: ifeq 228
      // 1bc: aload 2
      // 1bd: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity.level ()Lnet/minecraft/world/level/Level
      // 1c0: invokevirtual net/minecraft/world/level/Level.getGameTime ()J
      // 1c3: ldc_w "ground_hud"
      // 1c6: ldc_w "hull_draw"
      // 1c9: bipush 10
      // 1cb: anewarray 4
      // 1ce: astore 7
      // 1d0: aload 7
      // 1d2: bipush 0
      // 1d3: ldc "vehicle"
      // 1d5: aastore
      // 1d6: aload 7
      // 1d8: bipush 1
      // 1d9: aload 2
      // 1da: invokevirtual com/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity.getUUID ()Ljava/util/UUID
      // 1dd: aastore
      // 1de: aload 7
      // 1e0: bipush 2
      // 1e1: ldc "model"
      // 1e3: aastore
      // 1e4: aload 7
      // 1e6: bipush 3
      // 1e7: aload 3
      // 1e8: aastore
      // 1e9: aload 7
      // 1eb: bipush 4
      // 1ec: ldc_w "texture"
      // 1ef: aastore
      // 1f0: aload 7
      // 1f2: bipush 5
      // 1f3: aload 5
      // 1f5: invokevirtual com/atsuishio/superbwarfare/client/overlay/GroundVehicleHullHud$Entry.getTexture ()Lnet/minecraft/resources/ResourceLocation
      // 1f8: aastore
      // 1f9: aload 7
      // 1fb: bipush 6
      // 1fd: ldc_w "pixels"
      // 200: aastore
      // 201: aload 7
      // 203: bipush 7
      // 205: aload 6
      // 207: invokevirtual com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image.getSize ()I
      // 20a: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 20d: aastore
      // 20e: aload 7
      // 210: bipush 8
      // 212: ldc_w "polygons"
      // 215: aastore
      // 216: aload 7
      // 218: bipush 9
      // 21a: aload 6
      // 21c: invokevirtual com/atsuishio/superbwarfare/client/overlay/VehicleHullRaster$Image.getPolygonCount ()I
      // 21f: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 222: aastore
      // 223: aload 7
      // 225: invokestatic com/atsuishio/superbwarfare/diagnostics/EliteDiagnostics.recordClient (JLjava/lang/String;Ljava/lang/String;[Ljava/lang/Object;)V
      // 228: aload 6
      // 22a: areturn
   }

   @JvmStatic
   fun `reload$lambda$1$lambda$0`() {
      for (Object var10000 : cache.values()) {
         INSTANCE.close(var10000 as GroundVehicleHullHud.Entry)
      }

      cache.clear()
   }

   @JvmStatic
   fun `reload$lambda$1`(it: ResourceManager) {
      Minecraft.getInstance().execute(GroundVehicleHullHud::reload$lambda$1$lambda$0)
   }

   @JvmStatic
   fun `draw$lambda$6$lambda$5`(`$resources`: ResourceManager, `$source`: ResourceLocation): VehicleHullRaster.Image {
      run label38@{
         var var2: Closeable
         try {
            var2 = (`$resources`.getResource(`$source`).orElseThrow() as Resource).open()
            var failure: java.lang.Throwable = null

            try {
               try {
                  val bytes: ByteArray = (var2 as InputStream).readNBytes(67108865)
                  if (bytes.length > 67108864) {
                     throw IllegalArgumentException("Hull source exceeds size bound".toString())
                  }

                  val var10000: VehicleHullRaster = VehicleHullRaster.INSTANCE
                  val var10001: JsonObject = JsonParser.parseString(new java.lang.String(bytes, Charsets.UTF_8)).getAsJsonObject()
                  val var14: VehicleHullRaster.Image = VehicleHullRaster.create$default(var10000, var10001, 0, 2, null)
               } catch (var8: java.lang.Throwable) {
                  failure = var8
                  throw var8
               }
            } catch (var9: java.lang.Throwable) {
               CloseableKt.closeFinally(var2, failure)
            }

            CloseableKt.closeFinally(var2, null)
         } catch (var10: Exception) {
            Mod.LOGGER.warn("Cannot load vehicle HUD hull {}", `$source`, var10)
            var2 = null
         }

         return var2
      }
   }

   private data class Entry(future: CompletableFuture<Image?>, texture: ResourceLocation? = null) {
      public final val future: CompletableFuture<Image?>

      public final var texture: ResourceLocation?
         internal set

      init {
         this.future = future
         this.texture = texture
      }

      public operator fun component1(): CompletableFuture<Image?> {
         return this.future
      }

      public operator fun component2(): ResourceLocation? {
         return this.texture
      }

      public fun copy(future: CompletableFuture<Image?> = this.future, texture: ResourceLocation? = this.texture): com.atsuishio.superbwarfare.client.overlay.GroundVehicleHullHud.Entry {
         return GroundVehicleHullHud.Entry(future, texture)
      }

      public override fun toString(): String {
         return "Entry(future=${this.future}, texture=${this.texture})"
      }

      public override fun hashCode(): Int {
         return this.future.hashCode() * 31 + (if (this.texture == null) 0 else this.texture.hashCode())
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is GroundVehicleHullHud.Entry) {
            return false
         } else {
            val var2: GroundVehicleHullHud.Entry = other as GroundVehicleHullHud.Entry
            if (!(this.future == (other as GroundVehicleHullHud.Entry).future)) {
               return false
            } else {
               return this.texture == var2.texture
            }
         }
      }
   }
}
