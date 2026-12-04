package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class AircraftDefaultPresets {
   @NotNull
   public static final AircraftDefaultPresets INSTANCE = new AircraftDefaultPresets();
   @NotNull
   public static final String ANTI_AIR = "Anti-Air";
   @NotNull
   public static final String ANTI_GROUND = "Anti-Ground";
   @NotNull
   public static final String MULTIROLE = "Multirole";
   @NotNull
   private static final List<String> ORDERED_NAMES;
   @NotNull
   private static volatile Map<ResourceLocation, ? extends Map<String, ? extends Map<String, String>>> byVehicle = MapsKt.emptyMap();
   private static volatile boolean classpathLoaded;

   private AircraftDefaultPresets() {
   }

   @NotNull
   public final List<String> getORDERED_NAMES() {
      return ORDERED_NAMES;
   }

   @SubscribeEvent
   public final void onAddReloadListeners(@NotNull AddReloadListenerEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.addListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener)(AircraftDefaultPresets::onAddReloadListeners$lambda$0));
   }

   @JvmStatic
   @Nullable
   public static final String canonicalPresetName(@NotNull String roleOrName) {
      Intrinsics.checkNotNullParameter(roleOrName, "roleOrName");
      String var2 = StringsKt.trim(roleOrName).toString();
      Locale var10000 = Locale.ROOT;
      Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
      String var3 = var2.toLowerCase(var10000);
      Intrinsics.checkNotNullExpressionValue(var3, "toLowerCase(...)");
      String var1 = StringsKt.replace(StringsKt.replace$default(StringsKt.replace$default(var3, "-", "", false, 4, null), "_", "", false, 4, null), " ", "", false);
      switch (var1.hashCode()) {
         case -1206054609:
            if (var1.equals("multirole")) {
               return "Multirole";
            }
            break;
         case -1074787479:
            if (var1.equals("antiground")) {
               return "Anti-Ground";
            }
            break;
         case -891985998:
            if (var1.equals("strike")) {
               return "Anti-Ground";
            }
            break;
         case -846896472:
            if (var1.equals("antiair")) {
               return "Anti-Air";
            }
            break;
         case 3104:
            if (var1.equals("aa")) {
               return "Anti-Air";
            }
            break;
         case 3110:
            if (var1.equals("ag")) {
               return "Anti-Ground";
            }
            break;
         case 98261:
            if (var1.equals("cas")) {
               return "Anti-Ground";
            }
            break;
         case 104256825:
            if (var1.equals("multi")) {
               return "Multirole";
            }
      }

      return null;
   }

   @JvmStatic
   @NotNull
   public static final Map<String, Map<String, String>> presetsFor(@NotNull ResourceLocation vehicleTypeId) {
      Intrinsics.checkNotNullParameter(vehicleTypeId, "vehicleTypeId");
      Map current = byVehicle;
      if (current.isEmpty() && !classpathLoaded) {
         current = INSTANCE.loadFromClasspath();
      }

      Map var10000 = (Map)current.get(vehicleTypeId);
      if (var10000 == null) {
         var10000 = MapsKt.emptyMap();
      }

      return var10000;
   }

   @JvmStatic
   @Nullable
   public static final Map<String, String> selectionsForRole(@NotNull ResourceLocation vehicleTypeId, @NotNull String roleOrName) {
      Intrinsics.checkNotNullParameter(vehicleTypeId, "vehicleTypeId");
      Intrinsics.checkNotNullParameter(roleOrName, "roleOrName");
      String var10000 = canonicalPresetName(roleOrName);
      if (var10000 == null) {
         var10000 = roleOrName;
      }

      String canonical = var10000;
      return presetsFor(vehicleTypeId).get(canonical);
   }

   @NotNull
   public final CompoundTag toPresetCompound$superbwarfare(@NotNull JsonObject definition, @NotNull Map<String, String> selections) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(selections, "selections");
      CompoundTag selTag = new CompoundTag();
      CompoundTag countsTag = new CompoundTag();
      Iterable $this$associateBy$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
      int $i$f$associateBy = 0;
      int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associateBy$iv, 10)), 16);
      Map destination$iv$iv = new LinkedHashMap(capacity$iv);
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv : $this$associateBy$iv) {
         JsonObject it = (JsonObject)element$iv$iv;
         int $i$a$_associateBy_AircraftDefaultPresets$toPresetCompound$available$1 = 0;
         destination$iv$iv.put(it.get("Id").getAsString(), element$iv$iv);
      }

      Map available = destination$iv$iv;

      for (Entry var21 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)selections.entrySet()) {
         String mountId = (String)var21.getKey();
         String storeId = (String)var21.getValue();
         JsonObject var10000 = (JsonObject)available.get(mountId);
         if (var10000 != null) {
            JsonObject mount = var10000;
            JsonArray var30 = mount.getAsJsonArray("AllowedStores");
            boolean var32;
            if (var30 != null) {
               Iterable $this$any$iv = (Iterable)var30;
               int $i$f$any = 0;
               boolean var31;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var31 = false;
               } else {
                  Iterator var28 = $this$any$iv.iterator();

                  while (true) {
                     if (!var28.hasNext()) {
                        var31 = false;
                        break;
                     }

                     Object element$iv = var28.next();
                     JsonElement it = (JsonElement)element$iv;
                     int $i$a$_any_AircraftDefaultPresets$toPresetCompound$1 = 0;
                     if (Intrinsics.areEqual(it.getAsString(), storeId)) {
                        var31 = true;
                        break;
                     }
                  }
               }

               var32 = var31;
            } else {
               var32 = false;
            }

            if (var32) {
               var10000 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(storeId));
               if (var10000 != null) {
                  JsonObject store = var10000;
                  selTag.putString(mountId, storeId);
                  JsonElement var10002 = store.get("FixedRackCount");
                  countsTag.putInt(mountId, var10002 != null ? var10002.getAsInt() : 1);
               }
            }
         }
      }

      CompoundTag var20 = new CompoundTag();
      capacity$iv = 0;
      var20.put("Selections", (Tag)selTag);
      var20.put("Counts", (Tag)countsTag);
      return var20;
   }

   private final void reloadFromManager(ResourceManager manager) {
      LinkedHashMap merged = new LinkedHashMap();

      for (String ns : manager.getNamespaces()) {
         ResourceLocation loc = new ResourceLocation(ns, "aircraft_default_presets.json");

         for (Resource res : manager.getResourceStack(loc)) {
            AircraftDefaultPresets var9 = this;

            AircraftDefaultPresets $this$reloadFromManager_u24lambda_u245;
            try {
               $this$reloadFromManager_u24lambda_u245 = var9;
               int $i$a$_runCatching_AircraftDefaultPresets$reloadFromManager$1 = 0;
               var var12 = res.open();
               Throwable var13 = null;

               try {
                  InputStream stream = var12;
                  int $i$a$_use_AircraftDefaultPresets$reloadFromManager$1$1 = 0;
                  JsonObject var10001 = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                  Intrinsics.checkNotNullExpressionValue(var10001, "getAsJsonObject(...)");
                  $this$reloadFromManager_u24lambda_u245.parseInto$superbwarfare(var10001, merged);
                  Unit var25 = Unit.INSTANCE;
               } catch (Throwable var19) {
                  var13 = var19;
                  throw var19;
               } finally {
                  CloseableKt.closeFinally(var12, var13);
               }

               $this$reloadFromManager_u24lambda_u245 = (AircraftDefaultPresets)((Object)(Unit.INSTANCE));
            } catch (Throwable var21) {
               $this$reloadFromManager_u24lambda_u245 = (AircraftDefaultPresets)((Object)(ResultKt.createFailure(var21)));
            }

            Throwable var10000 = (($this$reloadFromManager_u24lambda_u245) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$reloadFromManager_u24lambda_u245)).exception : null);
            if (var10000 != null) {
               Throwable var23 = var10000;
               int $i$a$_onFailure_AircraftDefaultPresets$reloadFromManager$2 = 0;
               Mod.LOGGER.error("Failed to parse default aircraft presets from {}: {}", loc, var23.getMessage());
            }
         }
      }

      if (!merged.isEmpty()) {
         byVehicle = merged;
         classpathLoaded = true;
      }
   }

   private final synchronized Map<ResourceLocation, Map<String, Map<String, String>>> loadFromClasspath() {
      if (!byVehicle.isEmpty()) {
         return (Map<ResourceLocation, Map<String, Map<String, String>>>)byVehicle;
      } else {
         classpathLoaded = true;
         LinkedHashMap merged = new LinkedHashMap();
         String[] ns = new String[]{"berts_vehicle_pack", "superbwarfare"};

         for (String nsx : CollectionsKt.listOf(ns)) {
            String path = "/data/" + nsx + "/aircraft_default_presets.json";
            InputStream var10000 = AircraftDefaultPresets.class.getResourceAsStream(path);
            if (var10000 != null) {
               InputStream stream = var10000;
               AircraftDefaultPresets var6 = this;

               AircraftDefaultPresets $this$loadFromClasspath_u24lambda_u248;
               try {
                  $this$loadFromClasspath_u24lambda_u248 = var6;
                  int $i$a$_runCatching_AircraftDefaultPresets$loadFromClasspath$1 = 0;
                  var var9 = stream;
                  Throwable var10 = null;

                  try {
                     InputStream it = var9;
                     int $i$a$_use_AircraftDefaultPresets$loadFromClasspath$1$1 = 0;
                     JsonObject var10001 = JsonParser.parseReader(new InputStreamReader(it, StandardCharsets.UTF_8)).getAsJsonObject();
                     Intrinsics.checkNotNullExpressionValue(var10001, "getAsJsonObject(...)");
                     $this$loadFromClasspath_u24lambda_u248.parseInto$superbwarfare(var10001, merged);
                     Unit var23 = Unit.INSTANCE;
                  } catch (Throwable var16) {
                     var10 = var16;
                     throw var16;
                  } finally {
                     CloseableKt.closeFinally(var9, var10);
                  }

                  $this$loadFromClasspath_u24lambda_u248 = (AircraftDefaultPresets)((Object)(Unit.INSTANCE));
               } catch (Throwable var18) {
                  $this$loadFromClasspath_u24lambda_u248 = (AircraftDefaultPresets)((Object)(ResultKt.createFailure(var18)));
               }

               Throwable var24 = (($this$loadFromClasspath_u24lambda_u248) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$loadFromClasspath_u24lambda_u248)).exception : null);
               if (var24 != null) {
                  Throwable var21 = var24;
                  int $i$a$_onFailure_AircraftDefaultPresets$loadFromClasspath$2 = 0;
                  Mod.LOGGER.error("Failed to load classpath aircraft presets {}: {}", path, var21.getMessage());
               }
            }
         }

         byVehicle = merged;
         return merged;
      }
   }

   public final void parseInto$superbwarfare(@NotNull JsonObject root, @NotNull Map<ResourceLocation, Map<String, Map<String, String>>> out) {
      Intrinsics.checkNotNullParameter(root, "root");
      Intrinsics.checkNotNullParameter(out, "out");
      JsonElement var10000 = root.get("version");
      if (var10000 != null ? var10000.getAsInt() != 1 : true) {
         int $i$a$_require_AircraftDefaultPresets$parseInto$1 = 0;
         String var22 = "Unsupported aircraft_default_presets version";
         throw new IllegalArgumentException(var22.toString());
      } else {
         JsonObject var23 = root.getAsJsonObject("aircraft");
         if (var23 != null) {
            JsonObject aircraftObj = var23;

            for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)aircraftObj.entrySet()) {
               Intrinsics.checkNotNull(var5);
               String vehKey = (String)var5.getKey();
               JsonElement presetsEl = (JsonElement)var5.getValue();
               ResourceLocation var24 = ResourceLocation.tryParse(vehKey);
               if (var24 != null) {
                  ResourceLocation id = var24;
                  JsonObject presetsObj = presetsEl.getAsJsonObject();
                  LinkedHashMap presetMap = new LinkedHashMap();

                  for (Entry var12 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)presetsObj.entrySet()) {
                     Intrinsics.checkNotNull(var12);
                     String presetName = (String)var12.getKey();
                     JsonElement selEl = (JsonElement)var12.getValue();
                     JsonObject selObj = selEl.getAsJsonObject();
                     LinkedHashMap choices = new LinkedHashMap();

                     for (Entry var18 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)selObj.entrySet()) {
                        Intrinsics.checkNotNull(var18);
                        String mId = (String)var18.getKey();
                        JsonElement sId = (JsonElement)var18.getValue();
                        choices.put(mId, sId.getAsString());
                     }

                     presetMap.put(presetName, choices);
                  }

                  out.put(id, presetMap);
               }
            }
         }
      }
   }

   private static final void onAddReloadListeners$lambda$0(ResourceManager manager) {
      AircraftDefaultPresets var10000 = INSTANCE;
      Intrinsics.checkNotNull(manager);
      var10000.reloadFromManager(manager);
   }

   static {
      String[] var0 = new String[]{"Anti-Air", "Anti-Ground", "Multirole"};
      ORDERED_NAMES = CollectionsKt.listOf(var0);
   }
}
