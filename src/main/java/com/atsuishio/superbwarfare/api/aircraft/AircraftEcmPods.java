package com.atsuishio.superbwarfare.api.aircraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftEcmPods {
   @NotNull
   public static final AircraftEcmPods INSTANCE = new AircraftEcmPods();
   @NotNull
   public static final String CATEGORY = "ECM_POD";
   @NotNull
   private static final Set<String> EXTRA_CM_CATEGORIES;

   private AircraftEcmPods() {
   }

   public final boolean isPod(@Nullable JsonObject store) {
      if (store != null) {
         JsonElement var10000 = store.get("Category");
         if (var10000 != null) {
            return Intrinsics.areEqual(var10000.getAsString(), "ECM_POD");
         }
      }

      return Intrinsics.areEqual(null, "ECM_POD");
   }

   public final void validateStore(@NotNull JsonObject store) {
      String var27;
      label104: {
         Intrinsics.checkNotNullParameter(store, "store");
         JsonElement var10000 = store.get("Category");
         if (var10000 != null) {
            JsonElement var5 = var10000;
            int $i$a$_takeIf_AircraftEcmPods$validateStore$category$1 = 0;
            JsonElement var26 = var5.isJsonPrimitive() && var5.getAsJsonPrimitive().isString() ? var5 : null;
            if (var26 != null) {
               var27 = var26.getAsString();
               break label104;
            }
         }

         var27 = null;
      }

      String category = var27;
      String[] var4 = new String[]{"ExtraFlares", "ExtraChaff"};

      for (String key : CollectionsKt.listOf(var4)) {
         JsonElement var28 = store.get(key);
         if (var28 != null) {
            boolean var29 = false;
            JsonElement raw = var28;
            int $i$a$_let_AircraftEcmPods$validateStore$1 = 0;
            if (!CollectionsKt.contains(EXTRA_CM_CATEGORIES, category)) {
               int $i$a$_require_AircraftEcmPods$validateStore$1$1 = 0;
               String var25 = key + " is only supported on ECM_POD and AIR_TO_AIR stores.";
               throw new IllegalArgumentException(var25.toString());
            }

            label88: {
               if (raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isNumber()) {
                  int var10 = raw.getAsBigDecimal().intValueExact();
                  if (0 <= var10 ? var10 < 2001 : false) {
                     var29 = true;
                     break label88;
                  }
               }

               var29 = false;
            }

            if (!var29) {
               int $i$a$_require_AircraftEcmPods$validateStore$1$2 = 0;
               String var23 = key + " must be an integer in 0..2000";
               throw new IllegalArgumentException(var23.toString());
            }
         }
      }

      if (Intrinsics.areEqual(category, "ECM_POD")) {
         if (!store.has("Model") || !store.has("Texture")) {
            int $i$a$_require_AircraftEcmPods$validateStore$2 = 0;
            String var18 = "An ECM pod needs its physical model.";
            throw new IllegalArgumentException(var18.toString());
         } else {
            String[] var11 = new String[]{
               "TargetingPod",
               "ElectronicSupport",
               "Guidance",
               "FuelTank",
               "CommandGuidance",
               "Flight",
               "Bomb",
               "ProjectileProfile",
               "LaunchGunProfile",
               "GunProfile",
               "AmmoItem"
            };
            var var12 = CollectionsKt.listOf(var11);
            int $i$f$none = 0;
            boolean var30;
            if (var12 instanceof Collection && ((Collection)var12).isEmpty()) {
               var30 = true;
            } else {
               Iterator var19 = var12.iterator();

               while (true) {
                  if (!var19.hasNext()) {
                     var30 = true;
                     break;
                  }

                  Object element$iv = var19.next();
                  String p0 = (String)element$iv;
                  int $i$a$_none_AircraftEcmPods$validateStore$3 = 0;
                  if (store.has(p0)) {
                     var30 = false;
                     break;
                  }
               }
            }

            if (!var30) {
               int $i$a$_require_AircraftEcmPods$validateStore$4 = 0;
               String var16 = "An ECM pod cannot supply a sensor, fuel or firing payload.";
               throw new IllegalArgumentException(var16.toString());
            }
         }
      }
   }

   @NotNull
   public final Pair<Integer, Integer> extraCartridges(
      @NotNull JsonObject definition,
      @NotNull Function1<? super String, String> selections,
      @NotNull Function1<? super String, JsonObject> store,
      @NotNull Function1<? super Vec3, Boolean> detached
   ) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(detached, "detached");
      int extraFlares = 0;
      int extraChaff = 0;
      AircraftEcmPods sharedPylons = this;

      AircraftEcmPods $this$extraCartridges_u24lambda_u246;
      try {
         $this$extraCartridges_u24lambda_u246 = sharedPylons;
         int $i$a$_runCatching_AircraftEcmPods$extraCartridges$shared$1 = 0;
         $this$extraCartridges_u24lambda_u246 = (AircraftEcmPods)((Object)(AircraftStoreAttachment.INSTANCE.sharedAdapters(definition)));
      } catch (Throwable var32) {
         $this$extraCartridges_u24lambda_u246 = (AircraftEcmPods)((Object)(ResultKt.createFailure(var32)));
      }

      Map var36 = MapsKt.emptyMap();
      Map shared = (Map)((($this$extraCartridges_u24lambda_u246) instanceof kotlin.Result.Failure) ? var36 : $this$extraCartridges_u24lambda_u246);
      $this$extraCartridges_u24lambda_u246 = this;

      AircraftEcmPods $this$extraCartridges_u24lambda_u247;
      try {
         $this$extraCartridges_u24lambda_u247 = $this$extraCartridges_u24lambda_u246;
         int $i$a$_runCatching_AircraftEcmPods$extraCartridges$sharedPylons$1 = 0;
         $this$extraCartridges_u24lambda_u247 = (AircraftEcmPods)((Object)(AircraftStoreAttachment.INSTANCE.sharedPylonAdapters(definition)));
      } catch (Throwable var31) {
         $this$extraCartridges_u24lambda_u247 = (AircraftEcmPods)((Object)(ResultKt.createFailure(var31)));
      }

      Map var42 = MapsKt.emptyMap();
      Map sharedPylonsx = (Map)((($this$extraCartridges_u24lambda_u247) instanceof kotlin.Result.Failure) ? var42 : $this$extraCartridges_u24lambda_u247);

      for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(definition)) {
         String var10001 = mount.get("Id").getAsString();
         Intrinsics.checkNotNullExpressionValue(var10001, "getAsString(...)");
         String var10000 = (String)selections.invoke(var10001);
         if (var10000 != null) {
            String id = var10000;
            JsonArray var66 = mount.getAsJsonArray("AllowedStores");
            boolean var68;
            if (var66 != null) {
               Iterable $this$none$iv = (Iterable)var66;
               int $i$f$none = 0;
               boolean var67;
               if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                  var67 = true;
               } else {
                  Iterator perPosChaff = $this$none$iv.iterator();

                  while (true) {
                     if (!perPosChaff.hasNext()) {
                        var67 = true;
                        break;
                     }

                     Object element$iv = perPosChaff.next();
                     JsonElement it = (JsonElement)element$iv;
                     int $i$a$_none_AircraftEcmPods$extraCartridges$1 = 0;
                     if (Intrinsics.areEqual(it.getAsString(), id)) {
                        var67 = false;
                        break;
                     }
                  }
               }

               var68 = !var67;
            } else {
               var68 = false;
            }

            if (var68) {
               JsonObject var69 = (JsonObject)store.invoke(id);
               if (var69 != null) {
                  JsonObject fitted;
                  label200: {
                     fitted = var69;
                     JsonElement var70 = fitted.get("Category");
                     if (var70 != null) {
                        JsonElement var48 = var70;
                        int $i$a$_takeIf_AircraftEcmPods$extraCartridges$category$1 = 0;
                        JsonElement var71 = var48.isJsonPrimitive() && var48.getAsJsonPrimitive().isString() ? var48 : null;
                        if (var71 != null) {
                           var10000 = var71.getAsString();
                           break label200;
                        }
                     }

                     var10000 = null;
                  }

                  String category = var10000;
                  int perPosFlares = 0;
                  int perPosChaff = 0;
                  if (CollectionsKt.contains(EXTRA_CM_CATEGORIES, category)) {
                     int var81 = 0;
                     int var78 = 0;
                     Object var74 = null;
                     Object var73 = null;
                     label187: {
                        var73 = perPosFlares;
                        JsonElement var76 = fitted.get("ExtraFlares");
                        if (var76 != null) {
                           JsonElement var53 = var76;
                           int $i$a$_takeIf_AircraftEcmPods$extraCartridges$2 = 0;
                           boolean var28 = var53.isJsonPrimitive() && var53.getAsJsonPrimitive().isNumber();
                           var73 = perPosFlares;
                           JsonElement var77 = var28 ? var53 : null;
                           if ((var28 ? var53 : null) != null) {
                              var78 = RangesKt.coerceIn(var77.getAsInt(), 0, 2000);
                              break label187;
                           }
                        }

                        var78 = 0;
                     }

                     label176: {
                        perPosFlares = var73 + var78;
                        var74 = perPosChaff;
                        JsonElement var79 = fitted.get("ExtraChaff");
                        if (var79 != null) {
                           JsonElement var54 = var79;
                           int $i$a$_takeIf_AircraftEcmPods$extraCartridges$3 = 0;
                           boolean var65 = var54.isJsonPrimitive() && var54.getAsJsonPrimitive().isNumber();
                           var74 = perPosChaff;
                           JsonElement var80 = var65 ? var54 : null;
                           if ((var65 ? var54 : null) != null) {
                              var81 = RangesKt.coerceIn(var80.getAsInt(), 0, 2000);
                              break label176;
                           }
                        }

                        var81 = 0;
                     }

                     perPosChaff = var74 + var81;
                  }

                  AircraftEcmPods var50 = this;

                  AircraftEcmPods $this$extraCartridges_u24lambda_u2412;
                  try {
                     $this$extraCartridges_u24lambda_u2412 = var50;
                     int $i$a$_runCatching_AircraftEcmPods$extraCartridges$pylon$1 = 0;
                     $this$extraCartridges_u24lambda_u2412 = (AircraftEcmPods)((Object)(AircraftStoreAttachment.INSTANCE.pylonAdapter(mount, sharedPylonsx, shared)));
                  } catch (Throwable var30) {
                     $this$extraCartridges_u24lambda_u2412 = (AircraftEcmPods)((Object)(ResultKt.createFailure(var30)));
                  }

                  AircraftStoreAttachment.PylonAdapter pylon = (AircraftStoreAttachment.PylonAdapter)(
                     (($this$extraCartridges_u24lambda_u2412) instanceof kotlin.Result.Failure) ? null : $this$extraCartridges_u24lambda_u2412
                  );
                  if (pylon != null && pylon.appliesTo(id)) {
                     perPosFlares += pylon.getExtraFlares();
                     perPosChaff += pylon.getExtraChaff();
                  }

                  $this$extraCartridges_u24lambda_u2412 = this;

                  AircraftEcmPods $this$extraCartridges_u24lambda_u2413;
                  try {
                     $this$extraCartridges_u24lambda_u2413 = $this$extraCartridges_u24lambda_u2412;
                     int $i$a$_runCatching_AircraftEcmPods$extraCartridges$adapter$1 = 0;
                     $this$extraCartridges_u24lambda_u2413 = (AircraftEcmPods)((Object)(AircraftStoreAttachment.INSTANCE.adapter(mount, fitted, id, shared)));
                  } catch (Throwable var29) {
                     $this$extraCartridges_u24lambda_u2413 = (AircraftEcmPods)((Object)(ResultKt.createFailure(var29)));
                  }

                  AircraftStoreAttachment.RackAdapter adapter = (AircraftStoreAttachment.RackAdapter)(
                     (($this$extraCartridges_u24lambda_u2413) instanceof kotlin.Result.Failure) ? null : $this$extraCartridges_u24lambda_u2413
                  );
                  if (adapter != null) {
                     perPosFlares += adapter.getExtraFlares();
                     perPosChaff += adapter.getExtraChaff();
                  }

                  if (perPosFlares != 0 || perPosChaff != 0) {
                     $this$extraCartridges_u24lambda_u2412 = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
                     var $this$count$iv = AircraftArmamentRegistry.INSTANCE.storePositions(mount, fitted);
                     int $i$f$count = 0;
                     int var75;
                     if ($this$count$iv instanceof Collection && ((Collection)$this$count$iv).isEmpty()) {
                        var75 = 0;
                     } else {
                        int count$iv = 0;

                        for (Object element$iv : $this$count$iv) {
                           int it = ((Number)element$iv).intValue();
                           int $i$a$_count_AircraftEcmPods$extraCartridges$intact$1 = 0;
                           if (!(Boolean)detached.invoke($this$extraCartridges_u24lambda_u2412.get(it))) {
                              if (++count$iv < 0) {
                                 CollectionsKt.throwCountOverflow();
                              }
                           }
                        }

                        var75 = count$iv;
                     }

                     int intact = var75;
                     extraFlares = RangesKt.coerceAtMost(extraFlares + perPosFlares * intact, 2000);
                     extraChaff = RangesKt.coerceAtMost(extraChaff + perPosChaff * intact, 2000);
                  }
               }
            }
         }
      }

      return TuplesKt.to(extraFlares, extraChaff);
   }

   public final int count(
      @NotNull JsonObject definition,
      @NotNull Function1<? super String, String> selections,
      @NotNull Function1<? super String, JsonObject> store,
      @NotNull Function1<? super Vec3, Boolean> detached
   ) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(detached, "detached");
      int pods = 0;

      for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(definition)) {
         String var10001 = mount.get("Id").getAsString();
         Intrinsics.checkNotNullExpressionValue(var10001, "getAsString(...)");
         String var10000 = (String)selections.invoke(var10001);
         if (var10000 != null) {
            String id = var10000;
            JsonArray var26 = mount.getAsJsonArray("AllowedStores");
            boolean var28;
            if (var26 != null) {
               Iterable $this$none$iv = (Iterable)var26;
               int $i$f$none = 0;
               boolean var27;
               if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                  var27 = true;
               } else {
                  Iterator $i$f$count = $this$none$iv.iterator();

                  while (true) {
                     if (!$i$f$count.hasNext()) {
                        var27 = true;
                        break;
                     }

                     Object element$iv = $i$f$count.next();
                     JsonElement it = (JsonElement)element$iv;
                     int $i$a$_none_AircraftEcmPods$count$1 = 0;
                     if (Intrinsics.areEqual(it.getAsString(), id)) {
                        var27 = false;
                        break;
                     }
                  }
               }

               var28 = !var27;
            } else {
               var28 = false;
            }

            if (var28) {
               JsonObject pod = (JsonObject)store.invoke(id);
               if (this.isPod(pod)) {
                  List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
                  var var21 = AircraftArmamentRegistry.INSTANCE.storePositions(mount, pod);
                  int $i$f$count = 0;
                  int var29;
                  if (var21 instanceof Collection && ((Collection)var21).isEmpty()) {
                     var29 = 0;
                  } else {
                     int count$iv = 0;

                     for (Object element$iv : var21) {
                        int it = ((Number)element$iv).intValue();
                        int $i$a$_count_AircraftEcmPods$count$2 = 0;
                        if (!(Boolean)detached.invoke(positions.get(it))) {
                           if (++count$iv < 0) {
                              CollectionsKt.throwCountOverflow();
                           }
                        }
                     }

                     var29 = count$iv;
                  }

                  int var19 = var29;
                  pods += var19;
               }
            }
         }
      }

      return pods;
   }

   static {
      String[] var0 = new String[]{"ECM_POD", "AIR_TO_AIR"};
      EXTRA_CM_CATEGORIES = SetsKt.setOf(var0);
   }
}
