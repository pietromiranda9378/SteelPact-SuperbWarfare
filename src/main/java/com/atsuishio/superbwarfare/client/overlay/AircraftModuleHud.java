package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageEngine;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftModuleHud {
   @NotNull
   public static final AircraftModuleHud INSTANCE = new AircraftModuleHud();
   private static final int TEX = 256;
   private static final int SUPER = 3;
   private static final int RES = 768;
   private static final int EMPTY = -1;
   @NotNull
   private static final List<String> SKIP;
   @NotNull
   private static final Regex SECTION = new Regex("^wreck_sec_(.+?)_(\\d+)__");
   @NotNull
   private static final ResourceLocation FUSELAGE = AircraftDamageSections.moduleId("fuselage", 1);
   private static final int OUTLINE = -268435456;
   @NotNull
   private static final LinkedHashMap<String, AircraftModuleHud.Entry> cache = new LinkedHashMap<>(16, 0.75F, true);
   @NotNull
   private static final Pair<Integer, Integer>[] NEIGHBOURS;

   private AircraftModuleHud() {
   }

   public final void render(@NotNull GuiGraphics g, @NotNull VehicleEntity vehicle, int width, int height) {
      Intrinsics.checkNotNullParameter(g, "g");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftDamageLayout var10000 = AircraftDamageSections.layout(vehicle);
      if (var10000 != null) {
         AircraftDamageLayout layout = var10000;
         ResourceLocation var60 = GroundVehicleHullHud.INSTANCE.sourceOf(vehicle);
         if (var60 != null) {
            ResourceLocation source = var60;
            Map raster = cache;
            Object key$iv = source.toString();
            int $i$f$getOrPut = 0;
            Object value$iv = raster.get(key$iv);
            if (value$iv == null) {
               int $i$a$-getOrPut-AircraftModuleHud$render$entry$1 = 0;
               if (cache.size() >= 8) {
                  Iterator it = cache.entrySet().iterator();
                  int $i$a$-let-AircraftModuleHud$render$entry$1$1 = 0;
                  var10000 = (AircraftDamageLayout)it.next();
                  Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                  Map.Entry e = (Map.Entry)var10000;
                  AircraftModuleHud var62 = INSTANCE;
                  Object var10001 = e.getValue();
                  Intrinsics.checkNotNullExpressionValue(var10001, "<get-value>(...)");
                  var62.close((AircraftModuleHud.Entry)var10001);
                  it.remove();
               }

               ResourceManager resources = Minecraft.getInstance().getResourceManager();
               CompletableFuture var10002 = CompletableFuture.supplyAsync(AircraftModuleHud::render$lambda$3$lambda$2, Util.backgroundExecutor());
               Intrinsics.checkNotNullExpressionValue(var10002, "supplyAsync(...)");
               Object answer$iv = new AircraftModuleHud.Entry(var10002);
               raster.put(key$iv, answer$iv);
               var10000 = (AircraftDamageLayout)answer$iv;
            } else {
               var10000 = (AircraftDamageLayout)value$iv;
            }

            AircraftModuleHud.Entry entry = (AircraftModuleHud.Entry)var10000;
            AircraftModuleHud.Raster var64 = entry.getFuture().getNow(null);
            if (var64 != null) {
               AircraftModuleHud.Raster rasterx = var64;
               Iterable $this$map$iv = rasterx.getModules();
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  ResourceLocation var50 = (ResourceLocation)item$iv$iv;
                  int $i$a$-map-AircraftModuleHud$render$fractions$1 = 0;
                  destination$iv$iv.add(INSTANCE.moduleFraction(vehicle, var50));
               }

               key$iv = (List)destination$iv$iv;
               value$iv = (Iterable)CollectionsKt.getIndices(layout.getEngines());
               int $i$f$mapx = 0;
               var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault((Iterable)value$iv, 10));
               int $i$f$mapTox = 0;
               Iterator var47 = value$iv.iterator();

               while (var47.hasNext()) {
                  int item$iv$iv = ((IntIterator)var47).nextInt();
                  int $i$a$-map-AircraftModuleHud$render$engines$1 = 0;
                  destination$iv$ivx.add(AircraftDamageSections.fraction(vehicle, AircraftDamageSections.moduleId("engine", item$iv$iv)));
               }

               List engines = (List)destination$iv$ivx;
               Iterable var35 = CollectionsKt.plus((Collection)key$iv, engines);
               long initial$iv = 17L;
               $i$f$mapTox = 0;
               long accumulator$iv = initial$iv;

               for (Object element$iv : var35) {
                  double var58 = ((Number)element$iv).doubleValue();
                  int $i$a$-fold-AircraftModuleHud$render$key$1 = 0;
                  accumulator$iv = accumulator$iv * 31 + (long)(var58 * 32);
               }

               if (entry.getTexture() == null) {
                  DynamicTexture texture = new DynamicTexture(new NativeImage(256, 256, true));
                  texture.setFilter(true, false);
                  entry.setTexture(texture);
                  entry.setLocation(Minecraft.getInstance().textureManager.register("aircraft_module_hud", texture));
               }

               if (entry.getStateKey() != accumulator$iv) {
                  DynamicTexture var66 = entry.getTexture();
                  Intrinsics.checkNotNull(var66);
                  NativeImage var67 = var66.getPixels();
                  Intrinsics.checkNotNull(var67);
                  this.paint(var67, rasterx, (List<Double>)key$iv, layout, engines);
                  DynamicTexture var65 = entry.getTexture();
                  Intrinsics.checkNotNull(var65);
                  var65.upload();
                  entry.setStateKey(accumulator$iv);
               }

               int size = RangesKt.coerceIn((int)(height * 0.24F), 72, 112);
               $i$f$mapTo = 12 + size / 2;
               $i$f$mapTox = height - 40 - size / 2;
               int radius = size / 2;
               int y = -radius;
               if (y <= radius) {
                  while (true) {
                     int dx = (int)Math.sqrt(radius * radius - y * y);
                     g.fill($i$f$mapTo - dx, $i$f$mapTox + y, $i$f$mapTo + dx + 1, $i$f$mapTox + y + 1, 1881156409);
                     if (y == radius) {
                        break;
                     }

                     y++;
                  }
               }

               y = (int)(size * 0.92F);
               int left = $i$f$mapTo - y / 2;
               int top = $i$f$mapTox - y / 2;
               g.flush();
               RenderSystem.enableBlend();
               ResourceLocation var68 = entry.getLocation();
               Intrinsics.checkNotNull(var68);
               g.blit(var68, left, top, 0.0F, 0.0F, y, y, y, y);
               this.drawRudders(g, vehicle, layout, $i$f$mapTo + radius + 4, $i$f$mapTox, RangesKt.coerceAtLeast((int)(y * 0.38F), 18));
            }
         }
      }
   }

   private final double moduleFraction(VehicleEntity vehicle, ResourceLocation id) {
      return Intrinsics.areEqual(id, FUSELAGE)
         ? (vehicle.isWreck() ? 0.0 : AircraftDamageSections.fuselageFraction(vehicle))
         : AircraftDamageSections.fraction(vehicle, id);
   }

   private final void drawRudders(GuiGraphics g, VehicleEntity vehicle, AircraftDamageLayout layout, int x, int cy, int h) {
      Iterable $this$filter$iv = layout.getSurfaces();
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftDamageSurface it = (AircraftDamageSurface)element$iv$iv;
         int $i$a$-filter-AircraftModuleHud$drawRudders$rudders$1 = 0;
         if (Intrinsics.areEqual(it.getKind(), "RUDDER")) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List rudders = (List)destination$iv$iv;
      Iterator var21 = rudders.iterator();
      $i$f$filter = 0;

      while (var21.hasNext()) {
         int n = $i$f$filter++;
         AircraftDamageSurface rudder = (AircraftDamageSurface)var21.next();
         $i$f$filterTo = x + n * 7;
         int count = RangesKt.coerceAtLeast(rudder.getSections().size(), 1);
         int top = cy - h / 2;
         g.fill($i$f$filterTo - 1, top - 1, $i$f$filterTo + 5, top + h + 1, OUTLINE);

         for (int index = 0; index < count; index++) {
            int y1 = top + h - index * h / count;
            int y0 = top + h - (index + 1) * h / count;
            double fraction = AircraftDamageSections.fraction(vehicle, AircraftDamageSections.moduleId(rudder.getId(), index));
            int colour = fraction <= 0.0 ? 1610612736 : this.sectionColour$superbwarfare(fraction);
            g.fill($i$f$filterTo, y0 + (index < count - 1 ? 1 : 0), $i$f$filterTo + 4, y1, colour);
         }
      }
   }

   private final void close(AircraftModuleHud.Entry entry) {
      entry.getFuture().cancel(false);
      ResourceLocation var10000 = entry.getLocation();
      if (var10000 != null) {
         ResourceLocation it = var10000;
         int $i$a$-let-AircraftModuleHud$close$1 = 0;
         Minecraft.getInstance().textureManager.release(it);
      }
   }

   private final double project(AircraftModuleHud.Raster raster, double value, boolean horizontal) {
      return horizontal ? 384.0 + (value + raster.getCentreX()) * raster.getScale() : 384.0 - (value - raster.getCentreZ()) * raster.getScale();
   }

   private final double unproject(AircraftModuleHud.Raster raster, double pixel, boolean horizontal) {
      return horizontal ? -((pixel - 384.0) / raster.getScale() - raster.getCentreX()) : raster.getCentreZ() - (pixel - 384.0) / raster.getScale();
   }

   public final int sectionColour$superbwarfare(double fraction) {
      double f = RangesKt.coerceIn(fraction, 0.0, 1.0);
      Triple var10000;
      if (f > 0.5) {
         int[] r = new int[]{232, 214, 64};
         int[] var9 = new int[]{196, 206, 214};
         var10000 = this.blend(r, var9, (f - 0.5) / 0.5);
      } else {
         int[] var10 = new int[]{214, 40, 32};
         int[] var11 = new int[]{232, 214, 64};
         var10000 = this.blend(var10, var11, f / 0.5);
      }

      Triple var5 = var10000;
      int r = ((Number)var5.component1()).intValue();
      int g = ((Number)var5.component2()).intValue();
      int b = ((Number)var5.component3()).intValue();
      return -536870912 | r << 16 | g << 8 | b;
   }

   public final int engineColour$superbwarfare(double fraction) {
      if (fraction <= 0.0) {
         return -16777216;
      } else {
         double f = RangesKt.coerceIn(fraction, 0.0, 1.0);
         Triple var10000;
         if (f > 0.5) {
            int[] r = new int[]{255, 214, 0};
            int[] var9 = new int[]{40, 200, 60};
            var10000 = this.blend(r, var9, (f - 0.5) / 0.5);
         } else {
            int[] var10 = new int[]{200, 16, 16};
            int[] var11 = new int[]{255, 214, 0};
            var10000 = this.blend(var10, var11, f / 0.5);
         }

         Triple var5 = var10000;
         int r = ((Number)var5.component1()).intValue();
         int g = ((Number)var5.component2()).intValue();
         int b = ((Number)var5.component3()).intValue();
         return 0xFF000000 | r << 16 | g << 8 | b;
      }
   }

   private final Triple<Integer, Integer, Integer> blend(int[] from, int[] to, double t) {
      return new Triple((int)(from[0] + (to[0] - from[0]) * t), (int)(from[1] + (to[1] - from[1]) * t), (int)(from[2] + (to[2] - from[2]) * t));
   }

   private final int abgr(int argb) {
      return argb & -16711936 | argb >> 16 & 0xFF | (argb & 0xFF) << 16;
   }

   private final void paint(NativeImage image, AircraftModuleHud.Raster raster, List<Double> fractions, AircraftDamageLayout layout, List<Double> engines) {
      int colours = 0;

      int[] full;
      for (full = new int[589824]; colours < 589824; colours++) {
         int a = raster.getLabels()[colours];
         int $i$a$-let-AircraftModuleHud$paint$live$1$1 = 0;
         int var32 = a != -1 && !(((Number)fractions.get(a)).doubleValue() <= 0.0) ? a : -1;
         full[colours] = var32;
      }

      int[] live = full;
      int var34 = 0;
      int ty = fractions.size();

      int[] tx;
      for (tx = new int[ty]; var34 < ty; var34++) {
         tx[var34] = INSTANCE.sectionColour$superbwarfare(((Number)fractions.get(var34)).doubleValue());
      }

      int[] coloursx = tx;
      full = new int[589824];

      for (int y = 0; y < 768; y++) {
         for (int x = 0; x < 768; x++) {
            int label = live[y * 768 + x];
            full[y * 768 + x] = label == -1 ? 0 : (this.edge(live, x, y, label) ? OUTLINE : coloursx[label]);
         }
      }

      Iterator var37 = layout.getEngines().iterator();
      int var40 = 0;

      while (var37.hasNext()) {
         int index = var40++;
         AircraftDamageEngine engine = (AircraftDamageEngine)var37.next();
         double x0 = this.project(raster, -engine.getMaximum().x, true);
         double x1 = this.project(raster, -engine.getMinimum().x, true);
         double y0 = this.project(raster, engine.getMaximum().z, false);
         double y1 = this.project(raster, engine.getMinimum().z, false);
         int l = (int)Math.min(x0, x1);
         int r = Math.max((int)Math.max(x0, x1), l + 6);
         int t = (int)Math.min(y0, y1);
         int b = Math.max((int)Math.max(y0, y1), t + 9);
         AircraftModuleHud var10000 = this;
         Object var10001;
         if (0 <= index ? index < engines.size() : false) {
            var10001 = engines.get(index);
         } else {
            int $i$a$-getOrElse-AircraftModuleHud$paint$colour$1 = 0;
            var10001 = 1.0;
            var10000 = this;
         }

         int colour = var10000.engineColour$superbwarfare(((Number)var10001).doubleValue());
         int y = Math.max(0, t - 3);

         for (int it = Math.min(768, b + 3); y < it; y++) {
            int x = Math.max(0, l - 3);

            for (int var29 = Math.min(768, r + 3); x < var29; x++) {
               full[y * 768 + x] = x >= l && x < r && y >= t && y < b ? colour : OUTLINE;
            }
         }
      }

      for (int tyx = 0; tyx < 256; tyx++) {
         for (int txx = 0; txx < 256; txx++) {
            int a = 0;
            int r = 0;
            int g = 0;
            int b = 0;

            for (int sy = 0; sy < 3; sy++) {
               for (int sx = 0; sx < 3; sx++) {
                  int c = full[(tyx * 3 + sy) * 768 + txx * 3 + sx];
                  int alpha = c >>> 24;
                  a += alpha;
                  r += (c >> 16 & 0xFF) * alpha;
                  g += (c >> 8 & 0xFF) * alpha;
                  b += (c & 0xFF) * alpha;
               }
            }

            int argb = a == 0 ? 0 : a / 9 << 24 | r / a << 16 | g / a << 8 | b / a;
            image.setPixelRGBA(txx, tyx, this.abgr(argb));
         }
      }
   }

   private final boolean edge(int[] labels, int x, int y, int label) {
      Pair[] var5 = NEIGHBOURS;
      int var6 = 0;
      int var7 = var5.length;

      while (var6 < var7) {
         Pair var8 = var5[var6];
         int dx = ((Number)var8.component1()).intValue();
         int dy = ((Number)var8.component2()).intValue();
         int nx = x + dx;
         int ny = y + dy;
         if ((0 <= nx ? nx < 768 : false) && (0 <= ny ? ny < 768 : false)) {
            int other = labels[ny * 768 + nx];
            if (other != -1 && (Math.abs(dx) + Math.abs(dy) != 1 || other == label)) {
               var6++;
               continue;
            }

            return true;
         }

         return true;
      }

      return false;
   }

   @Nullable
   public final AircraftModuleHud.Cuts cuts$superbwarfare(@NotNull AircraftDamageSurface surface) {
      Intrinsics.checkNotNullParameter(surface, "surface");
      List boxes = surface.getSections();
      if (boxes.size() < 2) {
         return null;
      } else {
         String var3 = surface.getKind();
         switch (var3.hashCode()) {
            case 2567248:
               if (var3.equals("TAIL")) {
                  int var19 = 0;
                  int $i$f$any = boxes.size() - 1;

                  double[] var25;
                  for (var25 = new double[$i$f$any]; var19 < $i$f$any; var19++) {
                     var25[var19] = (((AircraftTerrainBox)boxes.get(var19)).getMinimum().z + ((AircraftTerrainBox)boxes.get(var19 + 1)).getMaximum().z) / 2.0;
                  }

                  var $this$any$iv = CollectionsKt.zipWithNext(ArraysKt.toList(var25));
                  $i$f$any = 0;
                  boolean var34;
                  if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                     var34 = false;
                  } else {
                     label125: {
                        for (Object element$iv : $this$any$iv) {
                           Pair var29 = (Pair)element$iv;
                           int $i$a$-any-AircraftModuleHud$cuts$2 = 0;
                           double a = ((Number)var29.component1()).doubleValue();
                           double b = ((Number)var29.component2()).doubleValue();
                           if (b >= a) {
                              var34 = true;
                              break label125;
                           }
                        }

                        var34 = false;
                     }
                  }

                  if (var34) {
                     return null;
                  }

                  return new AircraftModuleHud.Cuts(2, Double.POSITIVE_INFINITY, var25, true);
               }

               return null;
            case 2664459:
               if (!var3.equals("WING")) {
                  return null;
               }
               break;
            case 782485742:
               if (!var3.equals("ELEVATOR")) {
                  return null;
               }
               break;
            default:
               return null;
         }

         int $this$any$ivx = 0;
         int $i$f$any = boxes.size() - 1;

         double[] spacing;
         for (spacing = new double[$i$f$any]; $this$any$ivx < $i$f$any; $this$any$ivx++) {
            spacing[$this$any$ivx] = (cuts$outer(boxes, $this$any$ivx) + cuts$inner(boxes, $this$any$ivx + 1)) / 2.0;
         }

         double tip = cuts$outer(boxes, CollectionsKt.getLastIndex(boxes));
         var $this$any$ivxx = CollectionsKt.zipWithNext(ArraysKt.toList(spacing));
         int $i$f$anyx = 0;
         boolean var10000;
         if ($this$any$ivxx instanceof Collection && ((Collection)$this$any$ivxx).isEmpty()) {
            var10000 = false;
         } else {
            Iterator root = $this$any$ivxx.iterator();

            while (true) {
               if (root.hasNext()) {
                  Object element$ivx = root.next();
                  Pair a = (Pair)element$ivx;
                  int $i$a$-any-AircraftModuleHud$cuts$1 = 0;
                  double ax = ((Number)a.component1()).doubleValue();
                  double b = ((Number)a.component2()).doubleValue();
                  if (!(b <= ax)) {
                     continue;
                  }

                  var10000 = true;
                  break;
               }

               var10000 = false;
               break;
            }
         }

         if (var10000 || tip <= ArraysKt.last(spacing)) {
            return null;
         } else {
            double spacingx = (tip - ArraysKt.first(spacing)) / (boxes.size() - 1);
            double root = Intrinsics.areEqual(surface.getKind(), "WING") ? ArraysKt.first(spacing) - spacingx : Double.NEGATIVE_INFINITY;
            return new AircraftModuleHud.Cuts(0, root, spacing, false);
         }
      }
   }

   private final AircraftModuleHud.Raster build(JsonObject file, AircraftDamageLayout layout) {
      JsonObject geometry = file.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
      JsonArray var10000 = geometry.getAsJsonArray("bones");
      Intrinsics.checkNotNullExpressionValue(var10000, "getAsJsonArray(...)");
      Iterable $this$map$iv = (Iterable)var10000;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         JsonElement name = (JsonElement)item$iv$iv;
         int $i$a$-map-AircraftModuleHud$build$bones$1 = 0;
         destination$iv$iv.add(name.getAsJsonObject());
      }

      $this$map$iv = (Iterable & List)destination$iv$iv;
      $i$f$map = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10)), 16);
      Map destination$iv$ivx = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$map$iv) {
         JsonObject var76 = (JsonObject)element$iv$iv;
         int $i$a$-associateBy-AircraftModuleHud$build$bones$2 = 0;
         destination$iv$ivx.put(var76.get("name").getAsString(), element$iv$iv);
      }

      Map bones = destination$iv$ivx;
      ArrayList modules = new ArrayList();
      ArrayList tris = new ArrayList();

            final class Tri {
         private final double[] xs;
         private final double[] zs;
         private final double height;
         private final int label;

         public Tri(double[] xs, double[] zs, double height, int label) {
            Intrinsics.checkNotNullParameter(xs, "xs");
            Intrinsics.checkNotNullParameter(zs, "zs");
            super();
            this.xs = xs;
            this.zs = zs;
            this.height = height;
            this.label = label;
         }

         public final double[] getXs() {
            return this.xs;
         }

         public final double[] getZs() {
            return this.zs;
         }

         public final double getHeight() {
            return this.height;
         }

         public final int getLabel() {
            return this.label;
         }
      }

      for (JsonObject bone : destination$iv$ivx.values()) {
         Object chain = null;
         Object var65 = "";
         JsonObject at = bone;

         while (at != null) {
            label151: {
               var65 = var65 + at.get("name").getAsString() + " ";
               JsonElement var126 = at.get("parent");
               if (var126 != null) {
                  String var127 = var126.getAsString();
                  if (var127 != null) {
                     String it = var127;
                     int $i$a$-let-AircraftModuleHud$build$1 = 0;
                     var128 = (JsonObject)bones.get(it);
                     break label151;
                  }
               }

               var128 = null;
            }

            at = var128;
         }

         var $this$any$iv = SKIP;
         int $i$f$any = 0;
         boolean var129;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var129 = false;
         } else {
            Iterator var77 = $this$any$iv.iterator();

            while (true) {
               if (!var77.hasNext()) {
                  var129 = false;
                  break;
               }

               Object element$iv = var77.next();
               String it = (String)element$iv;
               int $i$a$-any-AircraftModuleHud$build$2 = 0;
               if (StringsKt.contains$default(var65, it, false, 2, null)) {
                  var129 = true;
                  break;
               }
            }
         }

         if (!var129) {
            JsonObject var130 = bone.getAsJsonObject("poly_mesh");
            if (var130 != null) {
               label211: {
                  mesh = var130;
                  String name = bone.get("name").getAsString();
                  Regex var131 = SECTION;
                  Intrinsics.checkNotNull(name);
                  MatchResult var82 = Regex.find$default(var131, name, 0, 2, null);
                  if (var82 != null) {
                     int $i$a$-let-AircraftModuleHud$build$id$1 = 0;
                     ResourceLocation var85 = AircraftDamageSections.moduleId(
                        (String)var82.getGroupValues().get(1), Integer.parseInt((String)var82.getGroupValues().get(2))
                     );
                     if (var85 != null) {
                        int $i$a$-takeIf-AircraftModuleHud$build$id$2 = 0;
                        String var132 = var85.getPath();
                        Intrinsics.checkNotNullExpressionValue(var132, "getPath(...)");
                        ResourceLocation var89 = !StringsKt.startsWith$default(var132, "sec_fuselage_", false, 2, null) ? var85 : null;
                        if (var89 != null) {
                           var133 = var89;
                           break label211;
                        }
                     }
                  }

                  var133 = FUSELAGE;
               }

               ResourceLocation id = var133;
               int index = build$label(modules, id);
               JsonArray positions = mesh.getAsJsonArray("positions");
               Iterator var134 = mesh.getAsJsonArray("polys").iterator();
               Intrinsics.checkNotNullExpressionValue(var134, "iterator(...)");
               Iterator var90 = var134;

               while (var90.hasNext()) {
                  JsonElement polygon = (JsonElement)var90.next();
                  var10000 = polygon.getAsJsonArray();
                  Intrinsics.checkNotNullExpressionValue(var10000, "getAsJsonArray(...)");
                  Iterable $this$map$ivx = (Iterable)var10000;
                  int $i$f$mapx = 0;
                  var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                  int $i$f$mapTox = 0;

                  for (Object item$iv$iv : $this$map$ivx) {
                     JsonElement x = (JsonElement)item$iv$iv;
                     int $i$a$-map-AircraftModuleHud$build$corners$1 = 0;
                     destination$iv$ivxx.add(positions.get(x.getAsJsonArray().get(0).getAsInt()).getAsJsonArray());
                  }

                  List corners = (List)destination$iv$ivxx;
                  int i = 1;

                  for (int var102 = corners.size() - 1; i < var102; i++) {
                     JsonArray[] var107 = new JsonArray[]{(JsonArray)corners.get(0), (JsonArray)corners.get(i), (JsonArray)corners.get(i + 1)};
                     List c = CollectionsKt.listOf(var107);
                     Collection var108 = tris;
                     $i$f$mapTox = 0;

                     double[] var116;
                     for (var116 = new double[3]; $i$f$mapTox < 3; $i$f$mapTox++) {
                        var116[$i$f$mapTox] = ((JsonArray)c.get($i$f$mapTox)).get(0).getAsDouble() / 16;
                     }

                     $i$f$mapTox = 0;

                     for (var116 = new double[3]; $i$f$mapTox < 3; $i$f$mapTox++) {
                        var116[$i$f$mapTox] = -((JsonArray)c.get($i$f$mapTox)).get(2).getAsDouble() / 16;
                     }

                     Iterable var114 = c;
                     double var118 = 0.0;

                     for (Object var123 : var114) {
                        JsonArray sx = (JsonArray)var123;
                        int $i$a$-sumOfDouble-AircraftModuleHud$build$5 = 0;
                        double var41 = sx.get(1).getAsDouble();
                        var118 += var41;
                     }

                     double var44 = var118 / 48;
                     var108.add(new Tri(var116, var116, var44, index));
                  }
               }
            }
         }
      }

      double minX = Double.POSITIVE_INFINITY;
      double maxX = Double.NEGATIVE_INFINITY;
      double minZ = Double.POSITIVE_INFINITY;
      double maxZ = Double.NEGATIVE_INFINITY;
      Iterator var137 = tris.iterator();
      Intrinsics.checkNotNullExpressionValue(var137, "iterator(...)");
      Iterator var87 = var137;

      while (var87.hasNext()) {
         var10000 = (JsonArray)var87.next();
         Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
         Tri t = (Tri)var10000;

         for (int i = 0; i < 3; i++) {
            minX = Math.min(minX, t.getXs()[i]);
            maxX = Math.max(maxX, t.getXs()[i]);
            minZ = Math.min(minZ, t.getZs()[i]);
            maxZ = Math.max(maxZ, t.getZs()[i]);
         }
      }

      double scale = 750 / Math.max(maxX - minX, Math.max(maxZ - minZ, 0.001));
      int var95 = 0;

      int[] var99;
      for (var99 = new int[589824]; var95 < 589824; var95++) {
         var99[var95] = -1;
      }

      List var10001 = modules;
      double var10002 = (minX + maxX) / 2;
      double var50 = (minZ + maxZ) / 2;
      double var52 = var10002;
      List var54 = var10001;
      AircraftModuleHud.Raster raster = new AircraftModuleHud.Raster(var99, var54, var52, var50, scale);
      Iterable $this$sortedBy$iv = tris;
      int $i$f$sortedBy = 0;

      for (Tri t : CollectionsKt.sortedWith($this$sortedBy$iv, new AircraftModuleHud$build$$inlined$sortedBy$1())) {
         int var105 = 0;

         double[] var109;
         for (var109 = new double[3]; var105 < 3; var105++) {
            var109[var105] = INSTANCE.project(raster, -t.getXs()[var105], true);
         }

         double[] px = var109;
         int var110 = 0;

         double[] var115;
         for (var115 = new double[3]; var110 < 3; var110++) {
            var115[var110] = INSTANCE.project(raster, t.getZs()[var110], false);
         }

         double[] py = var115;
         double area = (var109[1] - var109[0]) * (var115[2] - var115[0]) - (var109[2] - var109[0]) * (var115[1] - var115[0]);
         if (!(Math.abs(area) < 1.0E-9)) {
            int y = Math.max(0, (int)ArraysKt.minOrThrow(var115));
            int var120 = Math.min(767, (int)ArraysKt.maxOrThrow(var115));
            if (y <= var120) {
               while (true) {
                  int x = Math.max(0, (int)ArraysKt.minOrThrow(px));
                  int var124 = Math.min(767, (int)ArraysKt.maxOrThrow(px));
                  if (x <= var124) {
                     while (true) {
                        double sx = x + 0.5;
                        double sy = y + 0.5;
                        double w0 = ((px[1] - sx) * (py[2] - sy) - (px[2] - sx) * (py[1] - sy)) / area;
                        double w1 = ((px[2] - sx) * (py[0] - sy) - (px[0] - sx) * (py[2] - sy)) / area;
                        if (w0 >= 0.0 && w1 >= 0.0 && w0 + w1 <= 1.0) {
                           raster.getLabels()[y * 768 + x] = t.getLabel();
                        }

                        if (x == var124) {
                           break;
                        }

                        x++;
                     }
                  }

                  if (y == var120) {
                     break;
                  }

                  y++;
               }
            }
         }
      }

      this.straighten(raster, layout, (Function1<? super ResourceLocation, Integer>)(new Function1<ResourceLocation, Integer>(modules) {
         // $VF: synthetic field
         final ArrayList<ResourceLocation> $modules;

         {
            this.$modules = $modules;
         }

         public final Integer invoke(ResourceLocation p0) {
            Intrinsics.checkNotNullParameter(p0, "p0");
            return AircraftModuleHud.build$label(this.$modules, p0);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object invoke(Object p1) {
            return this.invoke((ResourceLocation)p1);
         }
      }));
      return raster;
   }

   private final void straighten(AircraftModuleHud.Raster raster, AircraftDamageLayout layout, Function1<? super ResourceLocation, Integer> label) {
      int fuselage = ((Number)label.invoke(FUSELAGE)).intValue();

      for (AircraftDamageSurface surface : layout.getSurfaces()) {
         AircraftModuleHud.Cuts var10000 = this.cuts$superbwarfare(surface);
         if (var10000 != null) {
            AircraftModuleHud.Cuts cuts = var10000;
            Iterable $this$map$iv = (Iterable)CollectionsKt.getIndices(surface.getSections());
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;
            Iterator $i$f$mapTox = $this$map$iv.iterator();

            while ($i$f$mapTox.hasNext()) {
               int item$iv$iv = ((IntIterator)$i$f$mapTox).nextInt();
               int $i$a$-map-AircraftModuleHud$straighten$own$1 = 0;
               destination$iv$iv.add(raster.getModules().indexOf(AircraftDamageSections.moduleId(surface.getId(), item$iv$iv)));
            }

            $this$map$iv = (Iterable & List)destination$iv$iv;
            $i$f$map = 0;
            destination$iv$iv = new ArrayList();
            $i$f$mapTo = 0;

            for (Object element$iv$iv : $this$map$iv) {
               int it = ((Number)element$iv$iv).intValue();
               int $i$a$-filter-AircraftModuleHud$straighten$own$2 = 0;
               if (it >= 0) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            Set own = CollectionsKt.toSet((Iterable & List)destination$iv$iv);
            if (!own.isEmpty()) {
               Iterable $this$map$ivx = (Iterable)CollectionsKt.getIndices(surface.getSections());
               int $i$f$mapx = 0;
               var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
               int $i$f$mapToxx = 0;
               Iterator var34 = $this$map$ivx.iterator();

               while (var34.hasNext()) {
                  int item$iv$iv = ((IntIterator)var34).nextInt();
                  int $i$a$-map-AircraftModuleHud$straighten$relabel$1 = 0;
                  destination$iv$ivx.add(((Number)label.invoke(AircraftDamageSections.moduleId(surface.getId(), item$iv$iv))).intValue());
               }

               List relabel = (List)destination$iv$ivx;

               for (int y = 0; y < 768; y++) {
                  for (int x = 0; x < 768; x++) {
                     int at = y * 768 + x;
                     if (own.contains(raster.getLabels()[at])) {
                        double value = cuts.getAxis() == 0 ? Math.abs(this.unproject(raster, x + 0.5, true)) : this.unproject(raster, y + 0.5, false);
                        raster.getLabels()[at] = !cuts.inside(value)
                           ? fuselage
                           : ((Number)relabel.get(RangesKt.coerceAtMost(cuts.section(value), CollectionsKt.getLastIndex(relabel)))).intValue();
                     }
                  }
               }
            }
         }
      }
   }

   private static final AircraftModuleHud.Raster render$lambda$3$lambda$2(ResourceManager $resources, ResourceLocation $source, AircraftDamageLayout $layout) {
      Intrinsics.checkNotNullParameter($source, "$source");
      Intrinsics.checkNotNullParameter($layout, "$layout");

      AircraftModuleHud.Raster var3;
      try {
         var var15 = ((Resource)$resources.getResource($source).orElseThrow()).open();
         Throwable failure = null;

         AircraftModuleHud.Raster var16;
         try {
            InputStream it = var15;
            int $i$a$-use-AircraftModuleHud$render$entry$1$2$1 = 0;
            AircraftModuleHud var10000 = INSTANCE;
            byte[] var10001 = it.readAllBytes();
            Intrinsics.checkNotNullExpressionValue(var10001, "readAllBytes(...)");
            byte[] var7 = var10001;
            Charset var8 = Charsets.UTF_8;
            JsonObject var17 = JsonParser.parseString(new String(var7, var8)).getAsJsonObject();
            Intrinsics.checkNotNullExpressionValue(var17, "getAsJsonObject(...)");
            var16 = var10000.build(var17, $layout);
         } catch (Throwable var12) {
            failure = var12;
            throw var12;
         } finally {
            CloseableKt.closeFinally(var15, failure);
         }

         var3 = var16;
      } catch (Exception var14) {
         Mod.LOGGER.warn("Cannot build aircraft module HUD for {}", $source, var14);
         var3 = null;
      }

      return var3;
   }

   private static final double cuts$inner(List<AircraftTerrainBox> boxes, int i) {
      AircraftTerrainBox it = (AircraftTerrainBox)boxes.get(i);
      int $i$a$-let-AircraftModuleHud$cuts$inner$1 = 0;
      return it.getMinimum().x * it.getMaximum().x <= 0.0 ? 0.0 : Math.min(Math.abs(it.getMinimum().x), Math.abs(it.getMaximum().x));
   }

   private static final double cuts$outer(List<AircraftTerrainBox> boxes, int i) {
      AircraftTerrainBox it = (AircraftTerrainBox)boxes.get(i);
      int $i$a$-let-AircraftModuleHud$cuts$outer$1 = 0;
      return Math.max(Math.abs(it.getMinimum().x), Math.abs(it.getMaximum().x));
   }

   private static final int build$label(ArrayList<ResourceLocation> modules, ResourceLocation id) {
      Integer var2 = modules.indexOf(id);
      int it = var2.intValue();
      int $i$a$-takeIf-AircraftModuleHud$build$label$1 = 0;
      Integer var10000 = it >= 0 ? var2 : null;
      int var8;
      if ((it >= 0 ? var2 : null) != null) {
         var8 = var10000;
      } else {
         var2 = modules.size();
         it = var2.intValue();
         $i$a$-takeIf-AircraftModuleHud$build$label$1 = 0;
         modules.add(id);
         var8 = var2.intValue();
      }

      return var8;
   }

   static {
      String[] var0 = new String[]{
         "cockpit", "pilot", "control_stick", "throttle", "suspended", "rotor", "ropeller", "airscrew", "occluder", "wires", "landing_gear", "gear_"
      };
      SKIP = CollectionsKt.listOf(var0);
      Pair[] var1 = new Pair[]{
         TuplesKt.to(1, 0),
         TuplesKt.to(-1, 0),
         TuplesKt.to(0, 1),
         TuplesKt.to(0, -1),
         TuplesKt.to(2, 0),
         TuplesKt.to(-2, 0),
         TuplesKt.to(0, 2),
         TuplesKt.to(0, -2)
      };
      NEIGHBOURS = var1;
   }

      public static final class Cuts {
      private final int axis;
      private final double root;
      @NotNull
      private final double[] dividers;
      private final boolean descending;

      public Cuts(int axis, double root, @NotNull double[] dividers, boolean descending) {
         Intrinsics.checkNotNullParameter(dividers, "dividers");
         super();
         this.axis = axis;
         this.root = root;
         this.dividers = dividers;
         this.descending = descending;
      }

      public final int getAxis() {
         return this.axis;
      }

      public final double getRoot() {
         return this.root;
      }

      @NotNull
      public final double[] getDividers() {
         return this.dividers;
      }

      public final boolean getDescending() {
         return this.descending;
      }

      public final int section(double value) {
         int index = 0;
         double[] var4 = this.dividers;
         int var5 = 0;

         for (int var6 = var4.length; var5 < var6; var5++) {
            double d = var4[var5];
            if (this.descending ? value < d : value > d) {
               index++;
            }
         }

         return index;
      }

      public final boolean inside(double value) {
         return this.descending ? value <= this.root : value >= this.root;
      }
   }

      private static final class Entry {
      @NotNull
      private final CompletableFuture<AircraftModuleHud.Raster> future;
      @Nullable
      private DynamicTexture texture;
      @Nullable
      private ResourceLocation location;
      private long stateKey;

      public Entry(@NotNull CompletableFuture<AircraftModuleHud.Raster> future) {
         Intrinsics.checkNotNullParameter(future, "future");
         super();
         this.future = future;
         this.stateKey = Long.MIN_VALUE;
      }

      @NotNull
      public final CompletableFuture<AircraftModuleHud.Raster> getFuture() {
         return this.future;
      }

      @Nullable
      public final DynamicTexture getTexture() {
         return this.texture;
      }

      public final void setTexture(@Nullable DynamicTexture var1) {
         this.texture = <set-?>;
      }

      @Nullable
      public final ResourceLocation getLocation() {
         return this.location;
      }

      public final void setLocation(@Nullable ResourceLocation var1) {
         this.location = <set-?>;
      }

      public final long getStateKey() {
         return this.stateKey;
      }

      public final void setStateKey(long var1) {
         this.stateKey = <set-?>;
      }
   }

      private static final class Raster {
      @NotNull
      private final int[] labels;
      @NotNull
      private final List<ResourceLocation> modules;
      private final double centreX;
      private final double centreZ;
      private final double scale;

      public Raster(@NotNull int[] labels, @NotNull List<? extends ResourceLocation> modules, double centreX, double centreZ, double scale) {
         Intrinsics.checkNotNullParameter(labels, "labels");
         Intrinsics.checkNotNullParameter(modules, "modules");
         super();
         this.labels = labels;
         this.modules = modules;
         this.centreX = centreX;
         this.centreZ = centreZ;
         this.scale = scale;
      }

      @NotNull
      public final int[] getLabels() {
         return this.labels;
      }

      @NotNull
      public final List<ResourceLocation> getModules() {
         return this.modules;
      }

      public final double getCentreX() {
         return this.centreX;
      }

      public final double getCentreZ() {
         return this.centreZ;
      }

      public final double getScale() {
         return this.scale;
      }
   }
}
