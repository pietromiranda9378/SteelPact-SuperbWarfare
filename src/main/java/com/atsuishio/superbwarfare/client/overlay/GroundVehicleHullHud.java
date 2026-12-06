package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.resource.ModelResource;
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class GroundVehicleHullHud {
   @NotNull
   public static final GroundVehicleHullHud INSTANCE = new GroundVehicleHullHud();
   @NotNull
   private static final HashMap<ResourceLocation, ResourceLocation> backendModels = new HashMap<>();
   @NotNull
   private static final LinkedHashMap<ResourceLocation, GroundVehicleHullHud.Entry> cache = new LinkedHashMap<>(16, 0.75F, true);

   private GroundVehicleHullHud() {
   }

   @JvmStatic
   public static final void registerModel(@NotNull ResourceLocation backend, @NotNull ResourceLocation model) {
      Intrinsics.checkNotNullParameter(backend, "backend");
      Intrinsics.checkNotNullParameter(model, "model");
      if (backendModels.size() < 512 || backendModels.containsKey(backend)) {
         backendModels.put(backend, model);
      }
   }

   @SubscribeEvent
   public static void __sub_reload_1(@NotNull RegisterClientReloadListenersEvent event) {
      INSTANCE.reload(event);
   }

   public final void reload(@NotNull RegisterClientReloadListenersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)(_a0 -> GroundVehicleHullHud.reload$lambda$1((ResourceManager)_a0)));
   }

   private final void close(GroundVehicleHullHud.Entry entry) {
      entry.getFuture().cancel(false);
      ResourceLocation var10000 = entry.getTexture();
      if (var10000 != null) {
         ResourceLocation it = var10000;
         int $i$a$_let_GroundVehicleHullHud$close$1 = 0;
         Minecraft.getInstance().textureManager.release(it);
      }
   }

   @Nullable
   public final ResourceLocation sourceOf(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      ModelResource model = VehicleResource.getDefault(vehicle).getModel();
      return model.getGeometryBackend() != null ? backendModels.get(model.getGeometryBackend()) : model.model;
   }

   @Nullable
   public final VehicleHullRaster.Image draw(@NotNull GuiGraphics g, @NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      ResourceLocation var10000 = this.sourceOf(vehicle);
      if (var10000 == null) {
         return null;
      } else {
         ResourceLocation source = var10000;
         Minecraft minecraft = Minecraft.getInstance();
         Map $this$getOrPut$iv = cache;
         int $i$f$getOrPut = 0;
         Object value$iv = $this$getOrPut$iv.get(source);
         GroundVehicleHullHud.Entry entry;
         if (value$iv == null) {
            int $i$a$_getOrPut_GroundVehicleHullHud$draw$entry$1 = 0;
            if (cache.size() >= 64) {
               Iterator oldest = cache.entrySet().iterator();
               Object _oldestNext = oldest.next();
               Intrinsics.checkNotNullExpressionValue(_oldestNext, "next(...)");
               Map.Entry value = (Map.Entry)_oldestNext;
               GroundVehicleHullHud var25 = INSTANCE;
               Object var10001 = value.getValue();
               Intrinsics.checkNotNullExpressionValue(var10001, "<get-value>(...)");
               var25.close((GroundVehicleHullHud.Entry)var10001);
               oldest.remove();
            }

            ResourceManager resources = minecraft.getResourceManager();
            CompletableFuture var10002 = CompletableFuture.supplyAsync(() -> GroundVehicleHullHud.draw$lambda$6$lambda$5(resources, source), Util.backgroundExecutor());
            Intrinsics.checkNotNullExpressionValue(var10002, "supplyAsync(...)");
            GroundVehicleHullHud.Entry answer$iv = new GroundVehicleHullHud.Entry(var10002, null, 2, null);
            $this$getOrPut$iv.put(source, answer$iv);
            entry = answer$iv;
         } else {
            entry = (GroundVehicleHullHud.Entry)value$iv;
         }
         VehicleHullRaster.Image var27 = entry.getFuture().getNow(null);
         if (var27 == null) {
            return null;
         } else {
            VehicleHullRaster.Image raster = var27;
            if (entry.getTexture() == null) {
               NativeImage image = new NativeImage(raster.getSize(), raster.getSize(), false);
               int y = 0;

               for (int var20 = raster.getSize(); y < var20; y++) {
                  int x = 0;

                  for (int var23 = raster.getSize(); x < var23; x++) {
                     image.setPixelRGBA(x, y, (raster.getAlpha()[y * raster.getSize() + x] & 255) << 24 | 16777215);
                  }
               }

               DynamicTexture _dynTex = new DynamicTexture(image);
               _dynTex.setFilter(true, false);
               entry.setTexture(minecraft.textureManager.register("vehicle_hud_hull", _dynTex));
            }

            g.flush();
            RenderSystem.enableBlend();
            RenderSystem.setShaderColor(0.6F, 0.66F, 0.72F, 0.85F);

            try {
               ResourceLocation var29 = entry.getTexture();
               Intrinsics.checkNotNull(var29);
               g.blit(var29, -18, -18, 0.0F, 0.0F, 36, 36, 36, 36);
            } finally {
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }

            if (EliteDiagnostics.isClientEnabled()) {
               long var28 = vehicle.level().getGameTime();
               Object[] var17 = new Object[]{
                  "vehicle",
                  vehicle.getUUID(),
                  "model",
                  source,
                  "texture",
                  entry.getTexture(),
                  "pixels",
                  raster.getSize(),
                  "polygons",
                  raster.getPolygonCount()
               };
               EliteDiagnostics.recordClient(var28, "ground_hud", "hull_draw", var17);
            }

            return raster;
         }
      }
   }

   private static final void reload$lambda$1$lambda$0() {
      for (Object var10000 : cache.values()) {
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         GroundVehicleHullHud.Entry entry = (GroundVehicleHullHud.Entry)var10000;
         INSTANCE.close(entry);
      }

      cache.clear();
   }

   private static final void reload$lambda$1(ResourceManager it) {
      Minecraft.getInstance().execute(GroundVehicleHullHud::reload$lambda$1$lambda$0);
   }

   private static final VehicleHullRaster.Image draw$lambda$6$lambda$5(ResourceManager $resources, ResourceLocation $source) {
      Intrinsics.checkNotNullParameter($source, "$source");

      VehicleHullRaster.Image var2;
      try {
         var var14 = ((Resource)$resources.getResource($source).orElseThrow()).open();
         Throwable failure = null;

         VehicleHullRaster.Image var15;
         try {
            InputStream input = var14;
            int $i$a$_use_GroundVehicleHullHud$draw$entry$1$1$1 = 0;
            byte[] bytes = input.readNBytes(67108865);
            if (bytes.length > 67108864) {
               int $i$a$_require_GroundVehicleHullHud$draw$entry$1$1$1$1 = 0;
               String var16 = "Hull source exceeds size bound";
               throw new IllegalArgumentException(var16.toString());
            }

            VehicleHullRaster var10000 = VehicleHullRaster.INSTANCE;
            Intrinsics.checkNotNull(bytes);
            JsonObject var10001 = JsonParser.parseString(new String(bytes, Charsets.UTF_8)).getAsJsonObject();
            Intrinsics.checkNotNullExpressionValue(var10001, "getAsJsonObject(...)");
            var15 = VehicleHullRaster.create$default(var10000, var10001, 0, 2, null);
         } catch (Throwable var11) {
            failure = var11;
            throw var11;
         } finally {
            CloseableKt.closeFinally(var14, failure);
         }

         var2 = var15;
      } catch (Exception var13) {
         Mod.LOGGER.warn("Cannot load vehicle HUD hull {}", $source, var13);
         var2 = null;
      }

      return var2;
   }

      private static final class Entry {
      @NotNull
      private final CompletableFuture<VehicleHullRaster.Image> future;
      @Nullable
      private ResourceLocation texture;

      public Entry(@NotNull CompletableFuture<VehicleHullRaster.Image> future, @Nullable ResourceLocation texture) {
         super();
         Intrinsics.checkNotNullParameter(future, "future");
         this.future = future;
         this.texture = texture;
      }

      // $VF: synthetic method
      public Entry(CompletableFuture var1, ResourceLocation var2, int var3, DefaultConstructorMarker var4) {
      this(var1, ((var3 & 2) != 0 ? (null) : var2));
   }

      @NotNull
      public final CompletableFuture<VehicleHullRaster.Image> getFuture() {
         return this.future;
      }

      @Nullable
      public final ResourceLocation getTexture() {
         return this.texture;
      }

      public final void setTexture(@Nullable ResourceLocation var1) {
         this.texture = var1;
      }

      @NotNull
      public final CompletableFuture<VehicleHullRaster.Image> component1() {
         return this.future;
      }

      @Nullable
      public final ResourceLocation component2() {
         return this.texture;
      }

      @NotNull
      public final GroundVehicleHullHud.Entry copy(@NotNull CompletableFuture<VehicleHullRaster.Image> future, @Nullable ResourceLocation texture) {
         Intrinsics.checkNotNullParameter(future, "future");
         return new GroundVehicleHullHud.Entry(future, texture);
      }

      // $VF: synthetic method
      public static GroundVehicleHullHud.Entry copy$default(
         GroundVehicleHullHud.Entry var0, CompletableFuture var1, ResourceLocation var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.future;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.texture;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Entry(future=" + this.future + ", texture=" + this.texture + ")";
      }

      @Override
      public int hashCode() {
         int result = this.future.hashCode();
         return result * 31 + (this.texture == null ? 0 : this.texture.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GroundVehicleHullHud.Entry var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.future, var2.future) ? false : Intrinsics.areEqual(this.texture, var2.texture);
         }
      }
   }
}
