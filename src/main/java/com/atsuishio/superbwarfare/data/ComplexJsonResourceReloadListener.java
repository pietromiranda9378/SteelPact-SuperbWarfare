package com.atsuishio.superbwarfare.data;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.event.LoadingDataEvent;
import com.atsuishio.superbwarfare.api.event.LoadingJsonEvent;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunRpmDataValidator;
import com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile;
import com.atsuishio.superbwarfare.data.projectile.ProjectileProfileDataValidator;
import com.atsuishio.superbwarfare.data.vehicle.AircraftTailMountDataValidator;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.EngineBoxDataValidator;
import com.atsuishio.superbwarfare.data.vehicle.VehicleAttachmentDataValidator;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.SerializersKt;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ComplexJsonResourceReloadListener extends SimplePreparableReloadListener<List<? extends ComplexJsonResourceReloadListener.PreparedData>> {
   @NotNull
   private final Map<String, DataLoader.GeneralData<?>> data;
   @NotNull
   private final PackType packType;

   public ComplexJsonResourceReloadListener(@NotNull Map<String, DataLoader.GeneralData<?>> data, @NotNull PackType packType) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(packType, "packType");
      super();
      this.data = data;
      this.packType = packType;
   }

   @NotNull
   protected List<ComplexJsonResourceReloadListener.PreparedData> prepare(@NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
      Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
      Intrinsics.checkNotNullParameter(profiler, "profiler");
      return prepareAll$superbwarfare$default(this, resourceManager, null, 2, null);
   }

   @NotNull
   public final List<ComplexJsonResourceReloadListener.PreparedData> prepareAll$superbwarfare(
      @NotNull ResourceManager resourceManager,
      @NotNull Function4<? super DataLoader.GeneralData<?>, ? super String, ? super String, ? super String, ? extends Object> load
   ) {
      Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
      Intrinsics.checkNotNullParameter(load, "load");
      ArrayList refusals = new ArrayList();
      HashMap preparedByDir = new HashMap();
      HashMap fileMetaByDir = new HashMap();
      Map $this$map$iv = this.data;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList($this$map$iv.size());
      int $i$f$mapTo = 0;

      for (Entry item$iv$iv : $this$map$iv.entrySet()) {
         int $i$a$_map_ComplexJsonResourceReloadListener$prepareAll$prepared$1 = 0;
         String name = (String)item$iv$iv.getKey();
         DataLoader.GeneralData value = (DataLoader.GeneralData)item$iv$iv.getValue();
         HashMap map = new HashMap();
         HashMap meta = new HashMap();
         preparedByDir.put(name, map);
         fileMetaByDir.put(name, meta);
         FileToIdConverter converter = FileToIdConverter.json(name);

         for (Entry entry : converter.listMatchingResources(resourceManager).entrySet()) {
            ResourceLocation location = (ResourceLocation)entry.getKey();
            ResourceLocation pathLocation = converter.fileToId(location);
            String var10000 = pathLocation.toString();
            Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
            String id = var10000;

            try {
               var var38 = ((Resource)entry.getValue()).openAsReader();
               Throwable var27 = null;

               String var41;
               try {
                  BufferedReader reader = var38;
                  int $i$a$_use_ComplexJsonResourceReloadListener$prepareAll$prepared$1$jsonStr$1 = 0;
                  Intrinsics.checkNotNull(reader);
                  var41 = SequencesKt.joinToString$default(TextStreamsKt.lineSequence(reader), "\n", null, null, 0, null, null, 62, null);
               } catch (Throwable var35) {
                  var27 = var35;
                  throw var35;
               } finally {
                  CloseableKt.closeFinally(var38, var27);
               }

               Map var39 = map;
               String var10003 = location.toString();
               Intrinsics.checkNotNullExpressionValue(var10003, "toString(...)");
               var27 = (Throwable)load.invoke(value, id, var10003, var41);
               var39.put(id, var27);
               meta.put(id, TuplesKt.to(location.toString(), ((Resource)entry.getValue()).sourcePackId()));
            } catch (Exception var37) {
               Mod.LOGGER.error("Couldn't parse data file {} from {}", pathLocation, location, var37);
               Collection var26 = refusals;
               String var10004 = location.toString();
               Intrinsics.checkNotNullExpressionValue(var10004, "toString(...)");
               String var10005 = ((Resource)entry.getValue()).sourcePackId();
               Intrinsics.checkNotNullExpressionValue(var10005, "sourcePackId(...)");
               var26.add(new SbwDataFileRefusal(name, id, var10004, var10005, var37));
            }
         }

         destination$iv$iv.add(new ComplexJsonResourceReloadListener.PreparedData(value, map));
      }

      List prepared = (List)destination$iv$iv;
      if (this.packType == PackType.SERVER_DATA) {
         this.validateBvpVehicleProjectileProfiles(preparedByDir, fileMetaByDir, refusals);
      }

      if (!refusals.isEmpty()) {
         switch (this.packType) {
            case SERVER_DATA:
               SbwDataLoadException failure = new SbwDataLoadException(refusals);
               Mod.LOGGER.error(failure.getMessage());
               throw failure;
            case CLIENT_RESOURCES:
               Mod.LOGGER
                  .error(
                     "Superb Warfare refused {} resource-pack file(s) under assets/*/sbw/; they are left out, the rest loads:{}",
                     refusals.size(),
                     SbwDataFileRefusal.Companion.list(refusals)
                  );
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }

      return prepared;
   }

   // $VF: synthetic method
   public static List prepareAll$superbwarfare$default(ComplexJsonResourceReloadListener var0, ResourceManager var1, Function4 var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = (Function4)(new Function4<DataLoader.GeneralData<?>, String, String, String, Object>(var0) {
            public final Object invoke(DataLoader.GeneralData<?> p0, String p1, String p2, String p3) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               Intrinsics.checkNotNullParameter(p1, "p1");
               Intrinsics.checkNotNullParameter(p2, "p2");
               Intrinsics.checkNotNullParameter(p3, "p3");
               return ((ComplexJsonResourceReloadListener)this.receiver).loadFile$superbwarfare(p0, p1, p2, p3);
            }

            // $VF: synthetic method
            // $VF: bridge method
            public Object invoke(Object p1, Object p2, Object p3, Object p4) {
               return this.invoke((DataLoader.GeneralData<?>)p1, (String)p2, (String)p3, (String)p4);
            }
         });
      }

      return var0.prepareAll$superbwarfare(var1, var2);
   }

   private final void validateBvpVehicleProjectileProfiles(
      Map<String, ? extends HashMap<String, Object>> preparedByDir,
      Map<String, ? extends HashMap<String, Pair<String, String>>> fileMetaByDir,
      List<SbwDataFileRefusal> refusals
   ) {
      HashMap var10000 = (HashMap)preparedByDir.get("sbw/vehicles");
      if (var10000 != null) {
         HashMap vehiclesMap = var10000;
         var10000 = (HashMap)preparedByDir.get("sbw/projectile_profiles");
         if (var10000 != null) {
            HashMap profilesMap = var10000;
            Set var52 = profilesMap.keySet();
            Intrinsics.checkNotNullExpressionValue(var52, "<get-keys>(...)");
            Set loadedProfiles = var52;
            Map var53 = (Map)fileMetaByDir.get("sbw/vehicles");
            if (var53 == null) {
               var53 = MapsKt.emptyMap();
            }

            Map vehicleMeta = var53;
            Set var54 = vehiclesMap.keySet();
            Intrinsics.checkNotNullExpressionValue(var54, "<get-keys>(...)");

            for (Object var55 : CollectionsKt.sorted(var54)) {
               Intrinsics.checkNotNullExpressionValue(var55, "next(...)");
               String vehicleId = (String)var55;
               if (StringsKt.startsWith$default(vehicleId, "berts_vehicle_pack:", false, 2, null)) {
                  Iterator var12 = (Iterator)vehiclesMap.get(vehicleId);
                  DefaultVehicleData var56 = var12 instanceof DefaultVehicleData ? (DefaultVehicleData)var12 : null;
                  if ((var12 instanceof DefaultVehicleData ? (DefaultVehicleData)var12 : null) != null) {
                     DefaultVehicleData vehicle = var56;
                     ArrayList problems = new ArrayList();
                     var12 = vehicle.weaponJson().entrySet().iterator();

                     label194:
                     while (true) {
                        if (var12.hasNext()) {
                           String weaponName;
                           JsonObject weaponJson;
                           label189: {
                              Entry var37 = (Entry)var12.next();
                              weaponName = (String)var37.getKey();
                              weaponJson = (JsonObject)var37.getValue();
                              Object baseProfile = weaponJson.get("Projectile");
                              JsonObject baseProj = baseProfile instanceof JsonObject ? (JsonObject)baseProfile : null;
                              JsonElement listKey = baseProj != null ? (JsonElement)baseProj.get("Profile") : null;
                              JsonPrimitive var18 = listKey instanceof JsonPrimitive ? (JsonPrimitive)listKey : null;
                              if (var18 != null) {
                                 int $i$a$_takeIf_ComplexJsonResourceReloadListener$validateBvpVehicleProjectileProfiles$baseProfile$1 = 0;
                                 JsonPrimitive var43 = var18.isString() ? var18 : null;
                                 if (var43 != null) {
                                    String rawList = var43.getContent();
                                    if (rawList != null) {
                                       var58 = StringsKt.trim(rawList).toString();
                                       break label189;
                                    }
                                 }
                              }

                              var58 = null;
                           }

                           String baseProfile = var58;
                           CharSequence var41 = baseProfile;
                           if (var41 == null || var41.length() == 0) {
                              problems.add("weapon '" + weaponName + "' Projectile.Profile is missing or blank");
                           } else if (!loadedProfiles.contains(baseProfile)) {
                              problems.add("weapon '" + weaponName + "' Projectile.Profile '" + baseProfile + "' does not exist in sbw/projectile_profiles");
                           }

                           String[] var44 = new String[]{"AmmoType", "ProjectileBeltAmmoType"};
                           Iterator var42 = CollectionsKt.listOf(var44).iterator();

                           while (true) {
                              if (!var42.hasNext()) {
                                 continue label194;
                              }

                              String listKey = (String)var42.next();
                              JsonElement var59 = (JsonElement)weaponJson.get(listKey);
                              if (var59 != null) {
                                 JsonElement rawList = var59;
                                 List items = rawList instanceof JsonArray ? (List)rawList : CollectionsKt.listOf(rawList);
                                 Iterator var47 = items.iterator();
                                 int var23 = 0;

                                 while (var47.hasNext()) {
                                    int index = var23++;
                                    JsonElement item = (JsonElement)var47.next();
                                    JsonElement projObj = (item instanceof JsonObject ? (JsonObject)item : null) != null
                                       ? (JsonElement)(item instanceof JsonObject ? (JsonObject)item : null).get("Override")
                                       : null;
                                    JsonObject var60 = projObj instanceof JsonObject ? (JsonObject)projObj : null;
                                    if ((projObj instanceof JsonObject ? (JsonObject)projObj : null) != null) {
                                       JsonObject overrideObj = var60;
                                       JsonElement var61 = (JsonElement)overrideObj.get("Projectile");
                                       if (var61 != null) {
                                          label166: {
                                             JsonElement projEl = var61;
                                             JsonObject projObjx = projEl instanceof JsonObject ? (JsonObject)projEl : null;
                                             JsonElement var31 = projObjx != null ? (JsonElement)projObjx.get("Profile") : null;
                                             JsonPrimitive var30 = var31 instanceof JsonPrimitive ? (JsonPrimitive)var31 : null;
                                             if (var30 != null) {
                                                int $i$a$_takeIf_ComplexJsonResourceReloadListener$validateBvpVehicleProjectileProfiles$overrideProfile$1 = 0;
                                                JsonPrimitive var50 = var30.isString() ? var30 : null;
                                                if (var50 != null) {
                                                   String var32 = var50.getContent();
                                                   if (var32 != null) {
                                                      var62 = StringsKt.trim(var32).toString();
                                                      break label166;
                                                   }
                                                }
                                             }

                                             var62 = null;
                                          }

                                          String overrideProfile = var62;
                                          CharSequence var49 = overrideProfile;
                                          if (var49 == null || var49.length() == 0) {
                                             problems.add(
                                                "weapon '" + weaponName + "' " + listKey + "[" + index + "].Override.Projectile.Profile is missing or blank"
                                             );
                                          } else if (!loadedProfiles.contains(overrideProfile)) {
                                             problems.add(
                                                "weapon '"
                                                   + weaponName
                                                   + "' "
                                                   + listKey
                                                   + "["
                                                   + index
                                                   + "].Override.Projectile.Profile '"
                                                   + overrideProfile
                                                   + "' does not exist in sbw/projectile_profiles"
                                             );
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }

                        if (!problems.isEmpty()) {
                           Pair var57 = (Pair)vehicleMeta.get(vehicleId);
                           if (var57 == null) {
                              var57 = TuplesKt.to(vehicleId, "<unknown>");
                           }

                           Pair var36 = var57;
                           String location = (String)var36.component1();
                           String packId = (String)var36.component2();
                           IllegalArgumentException err = new IllegalArgumentException(
                              "Vehicle '"
                                 + vehicleId
                                 + "' ("
                                 + location
                                 + ") has invalid/unresolved projectile profile(s): "
                                 + CollectionsKt.joinToString$default(problems, "; ", null, null, 0, null, null, 62, null)
                           );
                           Mod.LOGGER.error("Couldn't validate vehicle data {} from {}", vehicleId, location, err);
                           refusals.add(new SbwDataFileRefusal("sbw/vehicles", vehicleId, location, packId, err));
                        }
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   @NotNull
   public final Object loadFile$superbwarfare(@NotNull DataLoader.GeneralData<?> value, @NotNull String id, @NotNull String location, @NotNull String json) {
      Intrinsics.checkNotNullParameter(value, "value");
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(location, "location");
      Intrinsics.checkNotNullParameter(json, "json");
      String jsonStr = json;
      LoadingJsonEvent jsonEvent = new LoadingJsonEvent(id, json);
      if (!MinecraftUtil.postEvent(jsonEvent)) {
         jsonStr = jsonEvent.getJsonStr();
      }

      Object data = value.isKtData()
         ? DataLoader.INSTANCE.getJSON().decodeFromString((DeserializationStrategy)SerializersKt.serializer(value.getType()), jsonStr)
         : DataLoader.GSON.fromJson(jsonStr, value.getType());
      if (data instanceof IDBasedData) {
         ((IDBasedData)data).setId(id);
      }

      if (data instanceof DefaultProjectileProfile) {
         ProjectileProfileDataValidator.validate(id, jsonStr);
      }

      if (data instanceof DefaultGunData) {
         LoadingDataEvent.Gun event = new LoadingDataEvent.Gun(id, (DefaultGunData)data);
         if (!MinecraftUtil.postEvent(event)) {
            data = event.getData();
         }

         GunRpmDataValidator.validateGun(location, jsonStr);
      }

      if (data instanceof DefaultVehicleData) {
         LoadingDataEvent.Vehicle event = new LoadingDataEvent.Vehicle(id, (DefaultVehicleData)data);
         if (!MinecraftUtil.postEvent(event)) {
            data = event.getData();
         }

         VehicleAttachmentDataValidator.validate(id, (DefaultVehicleData)data);
         GunRpmDataValidator.validateVehicleWeapons(location, ((DefaultVehicleData)data).weaponJson());
         AircraftTailMountDataValidator.validate(id, location, jsonStr, ((DefaultVehicleData)data).getAircraftDamageLayout());
         EngineBoxDataValidator.validate(location, (DefaultVehicleData)data);
      }

      return data;
   }

   protected void apply(
      @NotNull List<ComplexJsonResourceReloadListener.PreparedData> prepared, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler
   ) {
      Intrinsics.checkNotNullParameter(prepared, "prepared");
      Intrinsics.checkNotNullParameter(resourceManager, "resourceManager");
      Intrinsics.checkNotNullParameter(profiler, "profiler");

      for (ComplexJsonResourceReloadListener.PreparedData var5 : prepared) {
         DataLoader.GeneralData data = var5.component1();
         HashMap map = var5.component2();
         data.setDataMap(map);
         Consumer var10000 = data.getOnReload();
         if (var10000 != null) {
            var10000.accept(map);
         }
      }
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object prepare(ResourceManager p0, ProfilerFiller p1) {
      return this.prepare(p0, p1);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void apply(Object p0, ResourceManager p1, ProfilerFiller p2) {
      this.apply((List<ComplexJsonResourceReloadListener.PreparedData>)p0, p1, p2);
   }

      public static final class PreparedData {
      @NotNull
      private final DataLoader.GeneralData<?> data;
      @NotNull
      private final HashMap<String, Object> map;

      public PreparedData(@NotNull DataLoader.GeneralData<?> data, @NotNull HashMap<String, Object> map) {
         Intrinsics.checkNotNullParameter(data, "data");
         Intrinsics.checkNotNullParameter(map, "map");
         super();
         this.data = data;
         this.map = map;
      }

      @NotNull
      public final DataLoader.GeneralData<?> getData() {
         return this.data;
      }

      @NotNull
      public final HashMap<String, Object> getMap() {
         return this.map;
      }

      @NotNull
      public final DataLoader.GeneralData<?> component1() {
         return this.data;
      }

      @NotNull
      public final HashMap<String, Object> component2() {
         return this.map;
      }

      @NotNull
      public final ComplexJsonResourceReloadListener.PreparedData copy(@NotNull DataLoader.GeneralData<?> data, @NotNull HashMap<String, Object> map) {
         Intrinsics.checkNotNullParameter(data, "data");
         Intrinsics.checkNotNullParameter(map, "map");
         return new ComplexJsonResourceReloadListener.PreparedData(data, map);
      }

      // $VF: synthetic method
      public static ComplexJsonResourceReloadListener.PreparedData copy$default(
         ComplexJsonResourceReloadListener.PreparedData var0, DataLoader.GeneralData var1, HashMap var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.data;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.map;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "PreparedData(data=" + this.data + ", map=" + this.map + ")";
      }

      @Override
      public int hashCode() {
         int result = this.data.hashCode();
         return result * 31 + this.map.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ComplexJsonResourceReloadListener.PreparedData var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.data, var2.data) ? false : Intrinsics.areEqual(this.map, var2.map);
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[PackType.values().length];

         try {
            var0[PackType.SERVER_DATA.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[PackType.CLIENT_RESOURCES.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
