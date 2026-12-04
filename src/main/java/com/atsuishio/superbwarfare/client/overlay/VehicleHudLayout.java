package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.Mod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class VehicleHudLayout extends SimplePreparableReloadListener<JsonElement> {
   @NotNull
   public static final VehicleHudLayout INSTANCE = new VehicleHudLayout();
   @NotNull
   public static final String EDITABLE_LAYOUT_PATH = "assets/superbwarfare/hud/vehicle_ground_layout.json";
   @NotNull
   private static final String RESOURCE_PATH = "hud/vehicle_ground_layout.json";
   private static final int SCHEMA = 1;
   private static final float DEFAULT_MIN_TEXT_SCALE = 0.72F;
   private static final float DEFAULT_SAFE_PADDING = 0.025F;
   public static final float INFO_PANEL_TOP_INSET_LINES = 1.15F;
   public static final float INFO_PANEL_LINE_SPACING = 1.1F;
   @NotNull
   private static final ResourceLocation layoutResource = new ResourceLocation("superbwarfare", "hud/vehicle_ground_layout.json");
   @NotNull
   private static final List<String> requiredZones;
   @NotNull
   private static final List<String> requiredElements;
   @NotNull
   private static final VehicleHudLayout.Snapshot defaultSnapshot = new VehicleHudLayout.Snapshot(INSTANCE.defaultZones(), INSTANCE.defaultAssignments());
   @NotNull
   private static volatile VehicleHudLayout.Snapshot currentSnapshot = defaultSnapshot;
   @Nullable
   private static volatile VehicleHudLayout.ScaledLayout scaledCache;
   private static boolean invalidDiagnosticEmitted;

   private VehicleHudLayout() {
   }

   @NotNull
   protected JsonElement prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
      Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
      Intrinsics.checkNotNullParameter(profiler, "profiler");

      JsonElement resource;
      try {
         Optional resourcex = resourceManager.getResource(layoutResource);
         JsonElement var10000;
         if (resourcex.isEmpty()) {
            var10000 = (JsonElement)JsonNull.INSTANCE;
         } else {
            var var4 = ((Resource)resourcex.get()).open();
            Throwable var5 = null;

            JsonElement var28;
            try {
               InputStream input = var4;
               int $i$a$_use_VehicleHudLayout$prepare$1 = 0;
               var var8 = new InputStreamReader(input, StandardCharsets.UTF_8);
               Throwable var9 = null;

               JsonElement var29;
               try {
                  Reader p0 = var8;
                  int $i$a$_use_VehicleHudLayout$prepare$1$1 = 0;
                  var29 = JsonParser.parseReader(p0);
               } catch (Throwable var22) {
                  var9 = var22;
                  throw var22;
               } finally {
                  CloseableKt.closeFinally(var8, var9);
               }

               var28 = var29;
            } catch (Throwable var24) {
               var5 = var24;
               throw var24;
            } finally {
               CloseableKt.closeFinally(var4, var5);
            }

            var10000 = var28;
         }

         resource = var10000;
      } catch (Exception var26) {
         resource = (JsonElement)JsonNull.INSTANCE;
      }

      return resource;
   }

   // $VF: Extended synchronized range to monitorexit
   protected void apply(@NotNull JsonElement prepared, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
      Intrinsics.checkNotNullParameter(prepared, "prepared");
      Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
      Intrinsics.checkNotNullParameter(profiler, "profiler");
      VehicleHudLayout.Snapshot next = this.parse(prepared);
      synchronized (this) {
         int $i$a$_synchronized_VehicleHudLayout$apply$1 = 0;
         VehicleHudLayout.Snapshot var10000 = next;
         if (next == null) {
            VehicleHudLayout $this$apply_u24lambda_u242_u24lambda_u241 = INSTANCE;
            int $i$a$_run_VehicleHudLayout$apply$1$1 = 0;
            $this$apply_u24lambda_u242_u24lambda_u241.emitInvalidDiagnostic();
            var10000 = defaultSnapshot;
         }

         currentSnapshot = var10000;
         scaledCache = null;
         if (next != null) {
            invalidDiagnosticEmitted = false;
         }

         Unit var10 = Unit.INSTANCE;
      }
   }

   @SubscribeEvent
   public final void registerReloadListener(@NotNull RegisterClientReloadListenersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerReloadListener((PreparableReloadListener)this);
   }

   @JvmStatic
   @NotNull
   public static final VehicleHudLayout.Snapshot snapshot() {
      return currentSnapshot;
   }

   @JvmStatic
   @NotNull
   public static final VehicleHudLayout.ScaledLayout scaled(int width, int height, int lineHeight) {
      VehicleHudLayout.Snapshot snapshot = currentSnapshot;
      VehicleHudLayout.ScaledLayout cached = scaledCache;
      if (cached != null && cached.snapshot == snapshot && cached.width == width && cached.height == height && cached.lineHeight == lineHeight) {
         return cached;
      } else {
         VehicleHudLayout var5 = INSTANCE;
         VehicleHudLayout.ScaledLayout var12;
         synchronized (var5) {
            int $i$a$_synchronized_VehicleHudLayout$scaled$1 = 0;
            VehicleHudLayout.ScaledLayout existing = scaledCache;
            if (existing == null || existing.snapshot != snapshot || existing.width != width || existing.height != height || existing.lineHeight != lineHeight) {
               VehicleHudLayout.ScaledLayout var8 = new VehicleHudLayout.ScaledLayout(snapshot, width, height, lineHeight);
               int $i$a$_also_VehicleHudLayout$scaled$1$1 = 0;
               scaledCache = var8;
               return var8;
            }

            var12 = existing;
         }

         return var12;
      }
   }

   @JvmStatic
   @NotNull
   public static final VehicleHudLayout.ScaledLayout scaled(int width, int height) {
      return scaled(width, height, Minecraft.getInstance().font.lineHeight);
   }

   private final VehicleHudLayout.Snapshot parse(JsonElement root) {
      try {
         if (root != null) {
            int $i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1 = 0;
            JsonElement var10000 = root.isJsonObject() ? root : null;
            if (var10000 != null) {
               JsonObject var66 = var10000.getAsJsonObject();
               if (var66 != null) {
                  JsonObject objectRoot = var66;
                  if (!Intrinsics.areEqual(this.number(objectRoot, "schema"), 1.0)) {
                     return null;
                  }

                  var10000 = objectRoot.get("zones");
                  if (var10000 != null) {
                     JsonElement var24 = var10000;
                     int $i$a$_takeIf_VehicleHudLayout$parse$zoneArray$1 = 0;
                     var10000 = var24.isJsonArray() ? var24 : null;
                     if (var10000 != null) {
                        JsonArray var69 = var10000.getAsJsonArray();
                        if (var69 != null) {
                           JsonArray zoneArray = var69;
                           LinkedHashMap zones = new LinkedHashMap(requiredZones.size());
                           Iterator var70 = zoneArray.iterator();
                           Intrinsics.checkNotNullExpressionValue(var70, "iterator(...)");
                           Iterator zoneValues = var70;

                           while (zoneValues.hasNext()) {
                              JsonElement element = (JsonElement)zoneValues.next();
                              int $i$a$_takeIf_VehicleHudLayout$parse$zone$1 = 0;
                              var10000 = element.isJsonObject() ? element : null;
                              if (var10000 != null) {
                                 JsonObject var72 = var10000.getAsJsonObject();
                                 if (var72 != null) {
                                    JsonObject zone = var72;
                                    var10000 = zone.get("id");
                                    if (var10000 != null) {
                                       JsonElement var53 = var10000;
                                       int $i$a$_takeIf_VehicleHudLayout$parse$id$1 = 0;
                                       var10000 = var53.isJsonPrimitive() && var53.getAsJsonPrimitive().isString() ? var53 : null;
                                       if (var10000 != null) {
                                          String var75 = var10000.getAsString();
                                          if (var75 != null) {
                                             String id = var75;
                                             if (!requiredZones.contains(id) || zones.containsKey(id)) {
                                                return null;
                                             }

                                             Double var76 = this.number(zone, "x");
                                             if (var76 == null) {
                                                return null;
                                             }

                                             float $i$f$map = (float)var76.doubleValue();
                                             Double var77 = this.number(zone, "y");
                                             if (var77 == null) {
                                                return null;
                                             }

                                             float $this$mapTo$iv$iv = (float)var77.doubleValue();
                                             Double var78 = this.number(zone, "width");
                                             if (var78 == null) {
                                                return null;
                                             }

                                             float var54 = (float)var78.doubleValue();
                                             Double var79 = this.number(zone, "height");
                                             if (var79 == null) {
                                                return null;
                                             }

                                             float $i$f$mapTo = (float)var79.doubleValue();
                                             Double var80 = this.number(zone, "safePadding");
                                             if (var80 == null) {
                                                return null;
                                             }

                                             float var60 = (float)var80.doubleValue();
                                             float var82;
                                             if (zone.has("minTextScale")) {
                                                Double var81 = this.number(zone, "minTextScale");
                                                if (var81 == null) {
                                                   return null;
                                                }

                                                var82 = (float)var81.doubleValue();
                                             } else {
                                                var82 = 0.72F;
                                             }

                                             float minimumScale = var82;
                                             VehicleHudLayout.ZoneSpec spec = new VehicleHudLayout.ZoneSpec(
                                                id, $i$f$map, $this$mapTo$iv$iv, var54, $i$f$mapTo, var60, minimumScale
                                             );
                                             if (!spec.isValid()) {
                                                return null;
                                             }

                                             zones.put(id, spec);
                                             continue;
                                          }
                                       }
                                    }

                                    return null;
                                 }
                              }

                              return null;
                           }

                           if (!Intrinsics.areEqual(zones.keySet(), CollectionsKt.toSet(requiredZones))) {
                              return null;
                           }

                           Collection var83 = zones.values();
                           Intrinsics.checkNotNullExpressionValue(var83, "<get-values>(...)");
                           var $this$any$iv = var83;
                           $i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1 = 0;
                           boolean var84;
                           if (((Collection)$this$any$iv).isEmpty()) {
                              var84 = false;
                           } else {
                              Iterator var31 = $this$any$iv.iterator();

                              while (true) {
                                 if (!var31.hasNext()) {
                                    var84 = false;
                                    break;
                                 }

                                 Object element$iv = var31.next();
                                 VehicleHudLayout.ZoneSpec it = (VehicleHudLayout.ZoneSpec)element$iv;
                                 int $i$a$_any_VehicleHudLayout$parse$1 = 0;
                                 if (it.x + it.width > 1.0F || it.y + it.height > 1.0F) {
                                    var84 = true;
                                    break;
                                 }
                              }
                           }

                           if (var84) {
                              return null;
                           }

                           Collection var85 = zones.values();
                           Intrinsics.checkNotNullExpressionValue(var85, "<get-values>(...)");
                           var $this$any$ivx = var85;
                           $i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1 = 0;
                           boolean var86;
                           if (((Collection)$this$any$ivx).isEmpty()) {
                              var86 = false;
                           } else {
                              Iterator var32 = $this$any$ivx.iterator();

                              while (true) {
                                 if (!var32.hasNext()) {
                                    var86 = false;
                                    break;
                                 }

                                 Object element$iv = var32.next();
                                 VehicleHudLayout.ZoneSpec it = (VehicleHudLayout.ZoneSpec)element$iv;
                                 int $i$a$_any_VehicleHudLayout$parse$2 = 0;
                                 if (it.x + it.safePadding < 0.0F
                                    || it.y + it.safePadding < 0.0F
                                    || it.x + it.width - it.safePadding > 1.0F
                                    || it.y + it.height - it.safePadding > 1.0F) {
                                    var86 = true;
                                    break;
                                 }
                              }
                           }

                           if (var86) {
                              return null;
                           }

                           Collection var87 = zones.values();
                           Intrinsics.checkNotNullExpressionValue(var87, "<get-values>(...)");
                           var $this$any$ivxx = var87;
                           $i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1 = 0;
                           boolean var88;
                           if (((Collection)$this$any$ivxx).isEmpty()) {
                              var88 = false;
                           } else {
                              Iterator var33 = $this$any$ivxx.iterator();

                              while (true) {
                                 if (!var33.hasNext()) {
                                    var88 = false;
                                    break;
                                 }

                                 Object element$iv = var33.next();
                                 VehicleHudLayout.ZoneSpec it = (VehicleHudLayout.ZoneSpec)element$iv;
                                 int $i$a$_any_VehicleHudLayout$parse$3 = 0;
                                 if (it.getContentWidth() <= 0.0F || it.getContentHeight() <= 0.0F) {
                                    var88 = true;
                                    break;
                                 }
                              }
                           }

                           if (var88) {
                              return null;
                           }

                           Collection var89 = zones.values();
                           Intrinsics.checkNotNullExpressionValue(var89, "<get-values>(...)");
                           List zoneValuesx = CollectionsKt.toList(var89);
                           $i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1 = 0;

                           for (int var34 = zoneValuesx.size();
                              $i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1 < var34;
                              $i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1++
                           ) {
                              $i$a$_takeIf_VehicleHudLayout$parse$zoneArray$1 = $i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1 + 1;

                              for (int var46 = zoneValuesx.size();
                                 $i$a$_takeIf_VehicleHudLayout$parse$zoneArray$1 < var46;
                                 $i$a$_takeIf_VehicleHudLayout$parse$zoneArray$1++
                              ) {
                                 VehicleHudLayout.ZoneSpec var90 = (VehicleHudLayout.ZoneSpec)zoneValuesx.get($i$a$_takeIf_VehicleHudLayout$parse$objectRoot$1);
                                 Object var10001 = zoneValuesx.get($i$a$_takeIf_VehicleHudLayout$parse$zoneArray$1);
                                 Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
                                 if (var90.overlaps((VehicleHudLayout.ZoneSpec)var10001)) {
                                    return null;
                                 }
                              }
                           }

                           var10000 = objectRoot.get("elements");
                           if (var10000 != null) {
                              JsonElement var47 = var10000;
                              int $i$a$_takeIf_VehicleHudLayout$parse$elementObject$1 = 0;
                              var10000 = var47.isJsonObject() ? var47 : null;
                              if (var10000 != null) {
                                 JsonObject var93 = var10000.getAsJsonObject();
                                 if (var93 != null) {
                                    JsonObject elementObject = var93;
                                    LinkedHashMap assignments = new LinkedHashMap(requiredElements.size());

                                    for (String element : requiredElements) {
                                       JsonElement var56 = elementObject.get(element);
                                       if (var56 != null) {
                                          int $i$a$_takeIf_VehicleHudLayout$parse$assigned$1 = 0;
                                          JsonElement var58 = var56.isJsonPrimitive() && var56.getAsJsonPrimitive().isString() ? var56 : null;
                                          if (var58 != null) {
                                             String var61 = var58.getAsString();
                                             if (var61 != null) {
                                                if (!zones.containsKey(var61)) {
                                                   return null;
                                                }

                                                assignments.put(element, var61);
                                                continue;
                                             }
                                          }
                                       }

                                       return null;
                                    }

                                    Set var94 = elementObject.entrySet();
                                    Intrinsics.checkNotNullExpressionValue(var94, "entrySet(...)");
                                    Iterable $this$map$iv = var94;
                                    int $i$f$mapx = 0;
                                    var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                                    int $i$f$mapTox = 0;

                                    for (Object item$iv$iv : $this$map$iv) {
                                       Entry var65 = (Entry)item$iv$iv;
                                       int $i$a$_map_VehicleHudLayout$parse$4 = 0;
                                       destination$iv$iv.add((String)var65.getKey());
                                    }

                                    if (!Intrinsics.areEqual(CollectionsKt.toSet((Iterable & List)destination$iv$iv), CollectionsKt.toSet(requiredElements))) {
                                       return null;
                                    }

                                    return new VehicleHudLayout.Snapshot(MapsKt.toMap(zones), MapsKt.toMap(assignments));
                                 }
                              }
                           }

                           return null;
                        }
                     }
                  }

                  return null;
               }
            }
         }

         return null;
      } catch (RuntimeException var18) {
         return null;
      }
   }

   private final Double number(JsonObject objectRoot, String name) {
      JsonElement var10000 = objectRoot.get(name);
      if (var10000 == null) {
         return null;
      } else {
         JsonElement value = var10000;
         if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
            double number = value.getAsDouble();
            Double var6 = number;
            double it = var6.doubleValue();
            int $i$a$_takeIf_VehicleHudLayout$number$1 = 0;
            return !Double.isInfinite(it) && !Double.isNaN(it) ? var6 : null;
         } else {
            return null;
         }
      }
   }

   private final void emitInvalidDiagnostic() {
      if (!invalidDiagnosticEmitted) {
         invalidDiagnosticEmitted = true;
         Mod.LOGGER.warn("Invalid {}; using built-in ground HUD layout", "assets/superbwarfare/hud/vehicle_ground_layout.json");
      }
   }

   private final Map<String, VehicleHudLayout.ZoneSpec> defaultZones() {
      LinkedHashMap zones = new LinkedHashMap(requiredZones.size());

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 3; column++) {
            String id = switch (row) {
               case 0 -> {
                  String[] var7 = new String[]{"upper_left", "upper_center", "upper_right"};
                  yield (String)CollectionsKt.listOf(var7).get(column);
               }
               case 1 -> {
                  String[] var6 = new String[]{"middle_left", "middle_center", "middle_right"};
                  yield (String)CollectionsKt.listOf(var6).get(column);
               }
               default -> {
                  String[] var5 = new String[]{"lower_left", "lower_center", "lower_right"};
                  yield (String)CollectionsKt.listOf(var5).get(column);
               }
            };
            zones.put(id, new VehicleHudLayout.ZoneSpec(id, column / 3.0F, row / 3.0F, 0.33333334F, 0.33333334F, 0.025F, 0.72F));
         }
      }

      return zones;
   }

   private final Map<String, String> defaultAssignments() {
      Pair[] var1 = new Pair[]{
         TuplesKt.to("info1", "upper_left"),
         TuplesKt.to("info2", "upper_right"),
         TuplesKt.to("module_status", "upper_left"),
         TuplesKt.to("orientation", "upper_center"),
         TuplesKt.to("speed", "upper_left"),
         TuplesKt.to("ammo", "lower_left"),
         TuplesKt.to("reload", "upper_right"),
         TuplesKt.to("selection", "upper_right"),
         TuplesKt.to("zero", "upper_left"),
         TuplesKt.to("selected_ammo", "upper_right"),
         TuplesKt.to("zoom", "upper_left"),
         TuplesKt.to("decoy", "middle_center")
      };
      return MapsKt.linkedMapOf(var1);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object prepare(ResourceManager p0, ProfilerFiller p1) {
      return this.prepare(p0, p1);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void apply(Object p0, ResourceManager p1, ProfilerFiller p2) {
      this.apply((JsonElement)p0, p1, p2);
   }

   static {
      String[] var0 = new String[]{
         "upper_left", "upper_center", "upper_right", "middle_left", "middle_center", "middle_right", "lower_left", "lower_center", "lower_right"
      };
      requiredZones = CollectionsKt.listOf(var0);
      var0 = new String[]{"info1", "info2", "module_status", "orientation", "speed", "ammo", "reload", "selection", "zero", "selected_ammo", "zoom", "decoy"};
      requiredElements = CollectionsKt.listOf(var0);
   }

         public static final class ScaledLayout {
      @JvmField
      @NotNull
      public final VehicleHudLayout.Snapshot snapshot;
      @JvmField
      public final int width;
      @JvmField
      public final int height;
      @JvmField
      public final int lineHeight;
      @NotNull
      private final Map<String, VehicleHudLayout.ScaledZone> scaledZones;

      public ScaledLayout(@NotNull VehicleHudLayout.Snapshot snapshot, int width, int height, int lineHeight) {
         Intrinsics.checkNotNullParameter(snapshot, "snapshot");
         super();
         this.snapshot = snapshot;
         this.width = width;
         this.height = height;
         this.lineHeight = lineHeight;
         Map $this$mapValues$iv = this.snapshot.getZones();
         int $i$f$mapValues = 0;
         Map destination$iv$iv = new LinkedHashMap(MapsKt.mapCapacity($this$mapValues$iv.size()));
         int $i$f$mapValuesTo = 0;
         Iterable $this$associateByTo$iv$iv$iv = $this$mapValues$iv.entrySet();
         int $i$f$associateByTo = 0;

         for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
            Entry it$iv$iv = (Entry)element$iv$iv$iv;
            int $i$a$_associateByTo_MapsKt__MapsKt$mapValuesTo$1$iv$iv = 0;
            Object var10001 = it$iv$iv.getKey();
            Entry var17 = (Entry)element$iv$iv$iv;
            Object var22 = var10001;
            int $i$a$_mapValues_VehicleHudLayout$ScaledLayout$scaledZones$1 = 0;
            VehicleHudLayout.ZoneSpec spec = (VehicleHudLayout.ZoneSpec)var17.getValue();
            VehicleHudLayout.ScaledZone var23 = new VehicleHudLayout.ScaledZone(spec, this.width, this.height, this.lineHeight);
            destination$iv$iv.put(var22, var23);
         }

         Map var24 = Collections.unmodifiableMap(destination$iv$iv);
         Intrinsics.checkNotNullExpressionValue(var24, "unmodifiableMap(...)");
         this.scaledZones = var24;
      }

      @NotNull
      public final VehicleHudLayout.ScaledZone zone(@NotNull String id) {
         Intrinsics.checkNotNullParameter(id, "id");
         VehicleHudLayout.ScaledZone var10000 = this.scaledZones.get(id);
         if (var10000 == null) {
            var10000 = (VehicleHudLayout.ScaledZone)MapsKt.getValue(this.scaledZones, "middle_center");
         }

         return var10000;
      }

      @NotNull
      public final VehicleHudLayout.ScaledZone element(@NotNull String element) {
         Intrinsics.checkNotNullParameter(element, "element");
         String var10001 = this.snapshot.getAssignments().get(element);
         if (var10001 == null) {
            var10001 = "middle_center";
         }

         return this.zone(var10001);
      }
   }

      public static final class ScaledZone {
      @JvmField
      public final int lineHeight;
      @JvmField
      public final int left;
      @JvmField
      public final int top;
      @JvmField
      public final int right;
      @JvmField
      public final int bottom;
      @JvmField
      public final int width;
      @JvmField
      public final int height;
      @JvmField
      public final int centerX;
      @JvmField
      public final int centerY;
      @JvmField
      public final int maxTextWidth;
      @JvmField
      public final float minTextScale;
      private final int baselineLimit;
      @JvmField
      public final int baseline;

      public ScaledZone(@NotNull VehicleHudLayout.ZoneSpec spec, int viewportWidth, int viewportHeight, int lineHeight) {
         Intrinsics.checkNotNullParameter(spec, "spec");
         super();
         this.lineHeight = lineHeight;
         this.left = MathKt.roundToInt((spec.x + spec.safePadding) * viewportWidth);
         this.top = MathKt.roundToInt((spec.y + spec.safePadding) * viewportHeight);
         this.right = MathKt.roundToInt((spec.x + spec.width - spec.safePadding) * viewportWidth);
         this.bottom = MathKt.roundToInt((spec.y + spec.height - spec.safePadding) * viewportHeight);
         this.width = Math.max(1, this.right - this.left);
         this.height = Math.max(1, this.bottom - this.top);
         this.centerX = (this.left + this.right) / 2;
         this.centerY = (this.top + this.bottom) / 2;
         this.maxTextWidth = this.width;
         this.minTextScale = spec.minTextScale;
         this.baselineLimit = Math.max(this.top, this.bottom - this.lineHeight);
         this.baseline = RangesKt.coerceAtMost(this.top + Math.max(2, this.lineHeight / 3), this.baselineLimit);
      }

      public final int baseline(int offset) {
         return RangesKt.coerceAtLeast(RangesKt.coerceAtMost(this.baseline + offset * this.lineHeight, this.baselineLimit), this.top);
      }

      public final int panelBaseline(int offset) {
         return RangesKt.coerceAtLeast(
            RangesKt.coerceAtMost(
               this.baseline + MathKt.roundToInt(1.15F * this.lineHeight) + MathKt.roundToInt(offset * this.lineHeight * 1.1F), this.baselineLimit
            ),
            this.top
         );
      }
   }

         public static final class Snapshot {
      @NotNull
      private final Map<String, VehicleHudLayout.ZoneSpec> zones;
      @NotNull
      private final Map<String, String> assignments;

      public Snapshot(@NotNull Map<String, VehicleHudLayout.ZoneSpec> zones, @NotNull Map<String, String> assignments) {
         Intrinsics.checkNotNullParameter(zones, "zones");
         Intrinsics.checkNotNullParameter(assignments, "assignments");
         super();
         Map var10001 = Collections.unmodifiableMap(new LinkedHashMap(zones));
         Intrinsics.checkNotNullExpressionValue(var10001, "unmodifiableMap(...)");
         this.zones = var10001;
         var10001 = Collections.unmodifiableMap(new LinkedHashMap(assignments));
         Intrinsics.checkNotNullExpressionValue(var10001, "unmodifiableMap(...)");
         this.assignments = var10001;
      }

      @NotNull
      public final Map<String, VehicleHudLayout.ZoneSpec> getZones() {
         return this.zones;
      }

      @NotNull
      public final Map<String, String> getAssignments() {
         return this.assignments;
      }

      @Nullable
      public final VehicleHudLayout.ZoneSpec zone(@NotNull String id) {
         Intrinsics.checkNotNullParameter(id, "id");
         return this.zones.get(id);
      }

      @Nullable
      public final VehicleHudLayout.ZoneSpec elementZone(@NotNull String element) {
         Intrinsics.checkNotNullParameter(element, "element");
         String var10000 = this.assignments.get(element);
         VehicleHudLayout.ZoneSpec var6;
         if (var10000 != null) {
            String var2 = var10000;
            Map var3 = this.zones;
            int $i$a$_let_VehicleHudLayout$Snapshot$elementZone$1 = 0;
            var6 = (VehicleHudLayout.ZoneSpec)var3.get(var2);
         } else {
            var6 = null;
         }

         return var6;
      }
   }

      public static final class ZoneSpec {
      @JvmField
      @NotNull
      public final String id;
      @JvmField
      public final float x;
      @JvmField
      public final float y;
      @JvmField
      public final float width;
      @JvmField
      public final float height;
      @JvmField
      public final float safePadding;
      @JvmField
      public final float minTextScale;

      public ZoneSpec(@NotNull String id, float x, float y, float width, float height, float safePadding, float minTextScale) {
         Intrinsics.checkNotNullParameter(id, "id");
         super();
         this.id = id;
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
         this.safePadding = safePadding;
         this.minTextScale = minTextScale;
      }

      public final float getContentWidth() {
         return this.width - this.safePadding * 2.0F;
      }

      public final float getContentHeight() {
         return this.height - this.safePadding * 2.0F;
      }

      public final boolean isValid() {
         float var1 = this.x;
         if (!Float.isInfinite(var1) && !Float.isNaN(var1)) {
            var1 = this.y;
            if (!Float.isInfinite(var1) && !Float.isNaN(var1)) {
               var1 = this.width;
               if (!Float.isInfinite(var1) && !Float.isNaN(var1)) {
                  var1 = this.height;
                  if (!Float.isInfinite(var1) && !Float.isNaN(var1)) {
                     var1 = this.safePadding;
                     if (!Float.isInfinite(var1) && !Float.isNaN(var1)) {
                        var1 = this.minTextScale;
                        if (!Float.isInfinite(var1)
                           && !Float.isNaN(var1)
                           && this.width > 0.0F
                           && this.height > 0.0F
                           && this.safePadding >= 0.0F
                           && this.minTextScale > 0.0F
                           && this.minTextScale <= 1.0F
                           && this.getContentWidth() > 0.0F
                           && this.getContentHeight() > 0.0F) {
                           return true;
                        }
                     }
                  }
               }
            }
         }

         return false;
      }

      public final boolean overlaps(@NotNull VehicleHudLayout.ZoneSpec other) {
         Intrinsics.checkNotNullParameter(other, "other");
         return this.x < other.x + other.width && other.x < this.x + this.width && this.y < other.y + other.height && other.y < this.y + this.height;
      }
   }
}
