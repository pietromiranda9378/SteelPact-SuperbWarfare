package com.atsuishio.superbwarfare.api.aircraft;

import com.google.common.collect.MapMaker;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentMap;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftTargetingPods {
   @NotNull
   public static final AircraftTargetingPods INSTANCE = new AircraftTargetingPods();
   @NotNull
   public static final String CATEGORY = "TARGETING_POD";
   @NotNull
   public static final String POD = "TargetingPod";
   @NotNull
   public static final String ANY_PYLON = "AnyPylon";
   @NotNull
   public static final String EXCEPT_MOUNTS = "ExceptMounts";
   @NotNull
   public static final String MOUNT = "Mount";
   @NotNull
   public static final String MOUNT_POSITION = "MountPosition";
   @NotNull
   private static final Regex MOUNT_ID = new Regex("[a-zA-Z0-9_.-]{1,48}");
   @NotNull
   private static final Map<JsonObject, AircraftTargetingPods.Universal> universal;

   private AircraftTargetingPods() {
   }

   public final void validateStore(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("Category");
      String category = var10000 != null ? var10000.getAsString() : null;
      if (Intrinsics.areEqual(category, "TARGETING_POD") != store.has("TargetingPod")) {
         int $i$a$_require_AircraftTargetingPods$validateStore$1 = 0;
         String var19 = "A TARGETING_POD store needs a TargetingPod block, and only it has one";
         throw new IllegalArgumentException(var19.toString());
      } else {
         var10000 = store.get("AnyPylon");
         if (var10000 != null) {
            JsonElement raw = var10000;
            int $i$a$_let_AircraftTargetingPods$validateStore$2 = 0;
            if (!Intrinsics.areEqual(category, "TARGETING_POD") && !Intrinsics.areEqual(category, "ECM_POD") || !raw.isJsonObject()) {
               int $i$a$_require_AircraftTargetingPods$validateStore$2$1 = 0;
               String var28 = "AnyPylon is an object on a TARGETING_POD or ECM pod store";
               throw new IllegalArgumentException(var28.toString());
            }

            JsonObject block = raw.getAsJsonObject();
            Set var47 = block.keySet();
            Intrinsics.checkNotNullExpressionValue(var47, "keySet(...)");
            var $this$all$iv = var47;
            int $i$f$all = 0;
            boolean var48;
            if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
               var48 = true;
            } else {
               Iterator var10 = $this$all$iv.iterator();

               while (true) {
                  if (!var10.hasNext()) {
                     var48 = true;
                     break;
                  }

                  Object element$iv = var10.next();
                  String it = (String)element$iv;
                  int $i$a$_all_AircraftTargetingPods$validateStore$2$2 = 0;
                  if (!Intrinsics.areEqual(it, "ExceptMounts")) {
                     var48 = false;
                     break;
                  }
               }
            }

            if (!var48) {
               $i$f$all = 0;
               String var36 = "Unknown AnyPylon key";
               throw new IllegalArgumentException(var36.toString());
            }

            var10000 = block.get("ExceptMounts");
            if (var10000 != null) {
               boolean var54 = false;
               label141: {
                  JsonElement except = var10000;
                  int $i$a$_let_AircraftTargetingPods$validateStore$2$4 = 0;
                  if (except.isJsonArray() && except.getAsJsonArray().size() <= 32) {
                     JsonArray var50 = except.getAsJsonArray();
                     Intrinsics.checkNotNullExpressionValue(var50, "getAsJsonArray(...)");
                     Iterable $this$all$ivx = (Iterable)var50;
                     int $i$f$allx = 0;
                     boolean var53;
                     if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                        var53 = true;
                     } else {
                        Iterator var14 = $this$all$ivx.iterator();

                        while (true) {
                           boolean var52 = false;
                           if (!var14.hasNext()) {
                              var53 = true;
                              break;
                           }

                           label133: {
                              Object element$iv = var14.next();
                              JsonElement it = (JsonElement)element$iv;
                              int $i$a$_all_AircraftTargetingPods$validateStore$2$4$1 = 0;
                              if (it.isJsonPrimitive() && it.getAsJsonPrimitive().isString()) {
                                 String var51 = it.getAsString();
                                 Intrinsics.checkNotNullExpressionValue(var51, "getAsString(...)");
                                 if (MOUNT_ID.matches(var51)) {
                                    var52 = true;
                                    break label133;
                                 }
                              }

                              var52 = false;
                           }

                           if (!var52) {
                              var53 = false;
                              break;
                           }
                        }
                     }

                     if (var53) {
                        var54 = true;
                        break label141;
                     }
                  }

                  var54 = false;
               }

               if (!var54) {
                  int $i$a$_require_AircraftTargetingPods$validateStore$2$4$2 = 0;
                  String var45 = "ExceptMounts lists up to 32 mount ids";
                  throw new IllegalArgumentException(var45.toString());
               }
            }
         }

         var10000 = store.get("TargetingPod");
         if (var10000 != null) {
            JsonElement pod = var10000;
            if (!pod.isJsonObject() || !store.has("Model")) {
               int $i$a$_require_AircraftTargetingPods$validateStore$3 = 0;
               String var23 = "TargetingPod describes the eye of a modelled pod";
               throw new IllegalArgumentException(var23.toString());
            } else {
               JsonObject blockx = pod.getAsJsonObject();
               Set var56 = blockx.keySet();
               Intrinsics.checkNotNullExpressionValue(var56, "keySet(...)");
               var $this$all$ivxx = var56;
               int $i$f$allxx = 0;
               boolean var57;
               if ($this$all$ivxx instanceof Collection && ((Collection)$this$all$ivxx).isEmpty()) {
                  var57 = true;
               } else {
                  Iterator var29 = $this$all$ivxx.iterator();

                  while (true) {
                     if (!var29.hasNext()) {
                        var57 = true;
                        break;
                     }

                     Object element$iv = var29.next();
                     String it = (String)element$iv;
                     int $i$a$_all_AircraftTargetingPods$validateStore$4 = 0;
                     String[] var41 = new String[]{"Eye", "YawLimit", "PitchMin", "PitchMax", "MaxZoom", "Range"};
                     if (!SetsKt.setOf(var41).contains(it)) {
                        var57 = false;
                        break;
                     }
                  }
               }

               if (!var57) {
                  $i$f$allxx = 0;
                  String var26 = "Unknown TargetingPod key";
                  throw new IllegalArgumentException(var26.toString());
               } else {
                  Vec3 var58 = AircraftArmamentRegistry.INSTANCE.vector(blockx.get("Eye"));
                  if (var58 == null) {
                     int $i$a$_requireNotNull_AircraftTargetingPods$validateStore$eye$1 = 0;
                     String var33 = "TargetingPod Eye must be a finite [x, y, z]";
                     throw new IllegalArgumentException(var33.toString());
                  } else {
                     Vec3 eye = var58;
                     if (!(eye.length() <= 8.0)) {
                        int $i$a$_require_AircraftTargetingPods$validateStore$6 = 0;
                        String var31 = "TargetingPod Eye is outside the store model";
                        throw new IllegalArgumentException(var31.toString());
                     } else {
                        Intrinsics.checkNotNull(blockx);
                        this.validateGimbal(blockx);
                     }
                  }
               }
            }
         }
      }
   }

   public final void validateGimbal(@NotNull JsonObject pod) {
      Intrinsics.checkNotNullParameter(pod, "pod");
      double var2 = validateGimbal$number(pod, "YawLimit");
      if (0.0 <= var2 ? !(var2 <= 180.0) : true) {
         String var15 = "Failed requirement.";
         throw new IllegalArgumentException(var15.toString());
      } else {
         var2 = validateGimbal$number(pod, "PitchMin");
         if (-90.0 <= var2 ? !(var2 <= 90.0) : true) {
            String var14 = "Failed requirement.";
            throw new IllegalArgumentException(var14.toString());
         } else {
            var2 = pod.get("PitchMin").getAsDouble();
            double it = validateGimbal$number(pod, "PitchMax");
            if (var2 <= it ? !(it <= 90.0) : true) {
               String var3 = "Failed requirement.";
               throw new IllegalArgumentException(var3.toString());
            } else {
               if (pod.get("MaxZoom") != null) {
                  int $i$a$_let_AircraftTargetingPods$validateGimbal$1 = 0;
                  double z = validateGimbal$number(pod, "MaxZoom");
                  int $i$a$_let_AircraftTargetingPods$validateGimbal$1$1 = 0;
                  if (Double.isInfinite(z) || Double.isNaN(z) || (1.0 <= z ? !(z <= 24.0) : true)) {
                     String var11 = "Failed requirement.";
                     throw new IllegalArgumentException(var11.toString());
                  }
               }

               if (pod.get("Range") != null) {
                  int $i$a$_let_AircraftTargetingPods$validateGimbal$2 = 0;
                  double r = validateGimbal$number(pod, "Range");
                  int $i$a$_let_AircraftTargetingPods$validateGimbal$2$1 = 0;
                  if (Double.isInfinite(r) || Double.isNaN(r) || (1.0 <= r ? !(r <= 8192.0) : true)) {
                     String var19 = "Failed requirement.";
                     throw new IllegalArgumentException(var19.toString());
                  }
               }
            }
         }
      }
   }

   public final boolean isPod(@Nullable JsonObject store) {
      if (store != null) {
         JsonElement var10000 = store.get("Category");
         if (var10000 != null) {
            return Intrinsics.areEqual(var10000.getAsString(), "TARGETING_POD") && store.has("TargetingPod");
         }
      }

      return Intrinsics.areEqual(null, "TARGETING_POD") && store.has("TargetingPod");
   }

   public final boolean offeredOn(@NotNull JsonObject store, @NotNull JsonObject mount) {
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(mount, "mount");
      JsonObject var10000 = store.getAsJsonObject("AnyPylon");
      if (var10000 == null) {
         return false;
      } else {
         JsonObject block = var10000;
         if (this.isPod(store) || AircraftEcmPods.INSTANCE.isPod(store)) {
            JsonElement var15 = mount.get("Internal");
            if (var15 != null ? !var15.getAsBoolean() : true) {
               JsonElement var16 = mount.get("AllowUniversalStores");
               if (var16 != null) {
                  JsonElement flag = var16;
                  int $i$a$_let_AircraftTargetingPods$offeredOn$1 = 0;
                  if (!flag.isJsonPrimitive() || !flag.getAsJsonPrimitive().isBoolean()) {
                     int $i$a$_require_AircraftTargetingPods$offeredOn$1$1 = 0;
                     String var13 = "Mount AllowUniversalStores must be Boolean";
                     throw new IllegalArgumentException(var13.toString());
                  }

                  if (!flag.getAsBoolean()) {
                     return false;
                  }
               }

               JsonElement var17 = mount.get("Id");
               if (var17 != null) {
                  String var18 = var17.getAsString();
                  if (var18 != null) {
                     String id = var18;
                     JsonArray var19 = block.getAsJsonArray("ExceptMounts");
                     boolean var20;
                     if (var19 != null) {
                        Iterable $this$none$iv = (Iterable)var19;
                        int $i$f$none = 0;
                        if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                           var20 = true;
                        } else {
                           Iterator var8 = $this$none$iv.iterator();

                           while (true) {
                              if (!var8.hasNext()) {
                                 var20 = true;
                                 break;
                              }

                              Object element$iv = var8.next();
                              JsonElement it = (JsonElement)element$iv;
                              int $i$a$_none_AircraftTargetingPods$offeredOn$2 = 0;
                              if (Intrinsics.areEqual(it.getAsString(), id)) {
                                 var20 = false;
                                 break;
                              }
                           }
                        }
                     } else {
                        var20 = true;
                     }

                     return var20;
                  }
               }

               return false;
            }
         }

         return false;
      }
   }

   @NotNull
   public final JsonObject withUniversalStores(@NotNull JsonObject definition, @NotNull Map<ResourceLocation, JsonObject> stores) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(stores, "stores");
      JsonElement var10000 = definition.get("AllowUniversalStores");
      if (var10000 != null ? !var10000.getAsBoolean() : false) {
         return definition;
      } else {
         AircraftTargetingPods.Universal offered = universal.get(definition);
         if (offered != null) {
            int $i$a$_takeIf_AircraftTargetingPods$withUniversalStores$1 = 0;
            AircraftTargetingPods.Universal result = offered.getStores() == stores ? offered : null;
            if (result != null) {
               $i$a$_takeIf_AircraftTargetingPods$withUniversalStores$1 = 0;
               return result.getDefinition();
            }
         }

         Iterable $this$filter$iv = stores.entrySet();
         int $i$f$filter = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$filterTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            Entry id = (Entry)element$iv$iv;
            int $i$a$_filter_AircraftTargetingPods$withUniversalStores$offered$1 = 0;
            JsonObject store = (JsonObject)id.getValue();
            if (store.has("AnyPylon") && (INSTANCE.isPod(store) || AircraftEcmPods.INSTANCE.isPod(store))) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         List offeredx = (List)destination$iv$iv;
         JsonObject result = definition;
         if (!offeredx.isEmpty()) {
            JsonObject copy = definition.deepCopy();
            boolean changed = false;
            AircraftArmamentRegistry var35 = AircraftArmamentRegistry.INSTANCE;
            Intrinsics.checkNotNull(copy);

            for (JsonObject mount : var35.mounts(copy)) {
               for (Entry var29 : (java.util.List<Entry>)(offeredx)) {
                  ResourceLocation id = (ResourceLocation)var29.getKey();
                  JsonObject store = (JsonObject)var29.getValue();
                  if (this.offeredOn(store, mount)) {
                     JsonArray var36 = mount.getAsJsonArray("AllowedStores");
                     if (var36 == null) {
                        JsonArray $i$f$none = new JsonArray();
                        int $i$a$_also_AircraftTargetingPods$withUniversalStores$allowed$1 = 0;
                        mount.add("AllowedStores", (JsonElement)$i$f$none);
                        var36 = $i$f$none;
                     }

                     JsonArray allowed = var36;
                     Iterable $this$none$iv = (Iterable)allowed;
                     int $i$f$none = 0;
                     boolean var37;
                     if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                        var37 = true;
                     } else {
                        Iterator it = $this$none$iv.iterator();

                        while (true) {
                           if (!it.hasNext()) {
                              var37 = true;
                              break;
                           }

                           Object element$iv = it.next();
                           JsonElement itx = (JsonElement)element$iv;
                           int $i$a$_none_AircraftTargetingPods$withUniversalStores$3 = 0;
                           if (Intrinsics.areEqual(itx.getAsString(), id.toString())) {
                              var37 = false;
                              break;
                           }
                        }
                     }

                     if (var37) {
                        allowed.add(id.toString());
                        changed = true;
                     }
                  }
               }
            }

            if (changed) {
               result = copy;
            }
         }

         universal.put(definition, new AircraftTargetingPods.Universal(stores, result));
         return result;
      }
   }

   @NotNull
   public final Vec3 eye(@NotNull JsonObject mount, @NotNull JsonObject store, @Nullable String storeId, int position) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      AircraftArmamentRegistry var10000 = AircraftArmamentRegistry.INSTANCE;
      JsonObject var10001 = store.getAsJsonObject("TargetingPod");
      Vec3 var15 = var10000.vector(var10001 != null ? var10001.get("Eye") : null);
      if (var15 == null) {
         String var14 = "Required value was null.";
         throw new IllegalArgumentException(var14.toString());
      } else {
         Vec3 eye = var15;
         AircraftStoreAttachment.Anchors anchors = AircraftStoreAttachment.INSTANCE.anchors(store);
         Iterable $this$first$iv = AircraftPylonRacks.INSTANCE.layout(mount, store, 1, storeId).getPlacements();
         int $i$f$first = 0;

         for (Object element$iv : $this$first$iv) {
            AircraftStoreAttachment.Placement it = (AircraftStoreAttachment.Placement)element$iv;
            int $i$a$_first_AircraftTargetingPods$eye$placement$1 = 0;
            if (it.getPosition() == position) {
               AircraftStoreAttachment.Placement placement = (AircraftStoreAttachment.Placement)element$iv;
               Vec3 var16 = placement.getPoint();
               Vec3 var10002 = eye.subtract(placement.getAnchor());
               Intrinsics.checkNotNullExpressionValue(var10002, "subtract(...)");
               Vec3 var17 = var16.add(anchors.hullDelta(var10002));
               Intrinsics.checkNotNullExpressionValue(var17, "add(...)");
               return var17;
            }
         }

         throw new NoSuchElementException("Collection contains no element matching the predicate.");
      }
   }

   @NotNull
   public final JsonObject storePod(@NotNull JsonObject mount, @NotNull JsonObject store, @Nullable String storeId, int position) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      JsonObject gimbal = store.getAsJsonObject("TargetingPod");
      Vec3 eye = this.eye(mount, store, storeId, position);
      JsonObject var7 = new JsonObject();
      JsonObject $this$storePod_u24lambda_u2430 = var7;
      int $i$a$_apply_AircraftTargetingPods$storePod$1 = 0;
      JsonArray var10 = new JsonArray();
      String var12 = "Position";
      int $i$a$_apply_AircraftTargetingPods$storePod$1$1 = 0;
      var10.add(eye.x);
      var10.add(eye.y);
      var10.add(eye.z);
      Unit var15 = Unit.INSTANCE;
      var7.add(var12, (JsonElement)var10);
      String[] key = new String[]{"YawLimit", "PitchMin", "PitchMax", "MaxZoom", "Range"};

      for (String keyx : CollectionsKt.listOf(key)) {
         JsonElement var10000 = gimbal.get(keyx);
         if (var10000 != null) {
            JsonElement it = var10000;
            int $i$a$_let_AircraftTargetingPods$storePod$1$2 = 0;
            $this$storePod_u24lambda_u2430.add(keyx, it.deepCopy());
         }
      }

      String var20;
      label25: {
         JsonElement var10002 = store.get("Name");
         if (var10002 != null) {
            var20 = var10002.getAsString();
            if (var20 != null) {
               break label25;
            }
         }

         var20 = "Targeting pod";
      }

      String var21;
      label20: {
         JsonElement var10003 = mount.get("Name");
         if (var10003 != null) {
            var21 = var10003.getAsString();
            if (var21 != null) {
               break label20;
            }
         }

         var21 = mount.get("Id").getAsString();
      }

      $this$storePod_u24lambda_u2430.addProperty("Source", var20 + " on " + var21);
      $this$storePod_u24lambda_u2430.add("Mount", (JsonElement)(new JsonPrimitive(mount.get("Id").getAsString())));
      $this$storePod_u24lambda_u2430.addProperty("MountPosition", position);
      return var7;
   }

   @Nullable
   public final JsonObject effective(
      @NotNull JsonObject definition,
      @NotNull Function1<? super String, String> selections,
      @NotNull Function1<? super String, JsonObject> store,
      @NotNull Function1<? super Vec3, Boolean> detached
   ) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(selections, "selections");
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(detached, "detached");
      JsonObject var5 = definition.getAsJsonObject("Pod");
      if (var5 != null) {
         int $i$a$_let_AircraftTargetingPods$effective$1 = 0;
         return var5;
      } else {
         for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(definition)) {
            JsonElement var10000 = mount.get("Internal");
            if (var10000 != null ? !var10000.getAsBoolean() : true) {
               String var10001 = mount.get("Id").getAsString();
               Intrinsics.checkNotNullExpressionValue(var10001, "getAsString(...)");
               String var21 = (String)selections.invoke(var10001);
               if (var21 != null) {
                  String id = var21;
                  JsonArray var22 = mount.getAsJsonArray("AllowedStores");
                  boolean var24;
                  if (var22 != null) {
                     Iterable $this$none$iv = (Iterable)var22;
                     int $i$f$none = 0;
                     boolean var23;
                     if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                        var23 = true;
                     } else {
                        Iterator var11 = $this$none$iv.iterator();

                        while (true) {
                           if (!var11.hasNext()) {
                              var23 = true;
                              break;
                           }

                           Object element$iv = var11.next();
                           JsonElement it = (JsonElement)element$iv;
                           int $i$a$_none_AircraftTargetingPods$effective$2 = 0;
                           if (Intrinsics.areEqual(it.getAsString(), id)) {
                              var23 = false;
                              break;
                           }
                        }
                     }

                     var24 = !var23;
                  } else {
                     var24 = false;
                  }

                  if (var24) {
                     JsonObject var25 = (JsonObject)store.invoke(id);
                     if (var25 != null) {
                        JsonObject var19 = var25;
                        int $i$a$_takeIf_AircraftTargetingPods$effective$pod$1 = 0;
                        JsonObject var26 = this.isPod(var19) ? var19 : null;
                        if (var26 != null) {
                           JsonObject pod = var26;

                           for (AircraftStoreAttachment.Placement placement : AircraftPylonRacks.INSTANCE.layout(mount, pod, 1, id).getPlacements()) {
                              if (!(Boolean)detached.invoke(placement.getPoint())) {
                                 return this.storePod(mount, pod, id, placement.getPosition());
                              }
                           }
                        }
                     }
                  }
               }
            }
         }

         return null;
      }
   }

   @Nullable
   public final Vec3 sweptPosition(@NotNull JsonObject definition, @NotNull JsonObject pod, double speed) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(pod, "pod");
      Vec3 var10000 = AircraftArmamentRegistry.INSTANCE.vector(pod.get("Position"));
      if (var10000 == null) {
         return null;
      } else {
         Vec3 base = var10000;
         JsonElement var15 = pod.get("Mount");
         if (var15 != null) {
            String var16 = var15.getAsString();
            if (var16 != null) {
               String mountId = var16;
               Iterable $this$firstOrNull$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
               int $i$f$firstOrNull = 0;
               Iterator var11 = $this$firstOrNull$iv.iterator();

               while (true) {
                  if (var11.hasNext()) {
                     Object element$iv = var11.next();
                     JsonObject it = (JsonObject)element$iv;
                     int $i$a$_firstOrNull_AircraftTargetingPods$sweptPosition$mount$1 = 0;
                     if (!Intrinsics.areEqual(it.get("Id").getAsString(), mountId)) {
                        continue;
                     }

                     var10000 = (Vec3)element$iv;
                     break;
                  }

                  var10000 = null;
                  break;
               }

               JsonObject var18 = (JsonObject)var10000;
               if ((JsonObject)var10000 == null) {
                  return base;
               }

               JsonObject mount = var18;
               JsonElement var19 = pod.get("MountPosition");
               if (var19 != null) {
                  int index = var19.getAsInt();
                  if (0 <= index ? index >= AircraftArmamentRegistry.INSTANCE.mountPositions(mount).size() : true) {
                     return base;
                  }

                  return AircraftMountSweep.Companion.position(mount, index, base, speed);
               }

               return base;
            }
         }

         return base;
      }
   }

   @Nullable
   public final Vec3 sweptPositionAtFraction(@NotNull JsonObject definition, @NotNull JsonObject pod, double fraction) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(pod, "pod");
      Vec3 var10000 = AircraftArmamentRegistry.INSTANCE.vector(pod.get("Position"));
      if (var10000 == null) {
         return null;
      } else {
         Vec3 base = var10000;
         JsonElement var15 = pod.get("Mount");
         if (var15 != null) {
            String var16 = var15.getAsString();
            if (var16 != null) {
               String mountId = var16;
               Iterable $this$firstOrNull$iv = AircraftArmamentRegistry.INSTANCE.mounts(definition);
               int $i$f$firstOrNull = 0;
               Iterator var11 = $this$firstOrNull$iv.iterator();

               while (true) {
                  if (var11.hasNext()) {
                     Object element$iv = var11.next();
                     JsonObject it = (JsonObject)element$iv;
                     int $i$a$_firstOrNull_AircraftTargetingPods$sweptPositionAtFraction$mount$1 = 0;
                     if (!Intrinsics.areEqual(it.get("Id").getAsString(), mountId)) {
                        continue;
                     }

                     var10000 = (Vec3)element$iv;
                     break;
                  }

                  var10000 = null;
                  break;
               }

               JsonObject var18 = (JsonObject)var10000;
               if ((JsonObject)var10000 == null) {
                  return base;
               }

               JsonObject mount = var18;
               JsonElement var19 = pod.get("MountPosition");
               if (var19 != null) {
                  int index = var19.getAsInt();
                  if (0 <= index ? index >= AircraftArmamentRegistry.INSTANCE.mountPositions(mount).size() : true) {
                     return base;
                  }

                  return AircraftMountSweep.Companion.positionAtFraction(mount, index, base, fraction);
               }

               return base;
            }
         }

         return base;
      }
   }

   private static final double validateGimbal$number(JsonObject $pod, String key) {
      JsonElement var10000 = $pod.get(key);
      if (var10000 != null) {
         JsonElement var2 = var10000;
         int $i$a$_takeIf_AircraftTargetingPods$validateGimbal$number$1 = 0;
         var10000 = var2.isJsonPrimitive() && var2.getAsJsonPrimitive().isNumber() ? var2 : null;
      } else {
         var10000 = null;
      }

      if (var10000 == null) {
         int $i$a$_requireNotNull_AircraftTargetingPods$validateGimbal$number$2 = 0;
         String var6 = key + " must be a number";
         throw new IllegalArgumentException(var6.toString());
      } else {
         return var10000.getAsDouble();
      }
   }

   static {
      ConcurrentMap var10000 = new MapMaker().weakKeys().makeMap();
      Intrinsics.checkNotNullExpressionValue(var10000, "makeMap(...)");
      universal = var10000;
   }

      private static final class Universal {
      @NotNull
      private final Map<ResourceLocation, JsonObject> stores;
      @NotNull
      private final JsonObject definition;

      public Universal(@NotNull Map<ResourceLocation, JsonObject> stores, @NotNull JsonObject definition) {
         super();
         Intrinsics.checkNotNullParameter(stores, "stores");
         Intrinsics.checkNotNullParameter(definition, "definition");
         this.stores = stores;
         this.definition = definition;
      }

      @NotNull
      public final Map<ResourceLocation, JsonObject> getStores() {
         return this.stores;
      }

      @NotNull
      public final JsonObject getDefinition() {
         return this.definition;
      }
   }
}
