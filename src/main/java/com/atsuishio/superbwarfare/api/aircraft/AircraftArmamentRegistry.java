package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.projectile.HeavyWarheadBlastPolicy;
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class AircraftArmamentRegistry {
   @NotNull
   public static final AircraftArmamentRegistry INSTANCE = new AircraftArmamentRegistry();
   public static final int MAX_STORES_PER_MOUNT = 256;
   public static final int MAX_CATALOGUE_CHARS = 524288;
   public static final int MAX_MOUNTS = 32;
   @NotNull
   private static Map<ResourceLocation, JsonObject> aircraft = MapsKt.emptyMap();
   @NotNull
   private static Map<ResourceLocation, JsonObject> stores = MapsKt.emptyMap();
   private static long revision;
   @NotNull
   private static final Set<String> categories;
   @NotNull
   private static final Set<String> ONE_SIDED_DEFAULT;
   @NotNull
   private static final Set<String> ONE_SIDED_ALLOWED;
   @NotNull
   public static final String ONE_SIDED = "OneSided";
   @NotNull
   public static final String ONE_SIDED_POSITION = "OneSidedPosition";
   @NotNull
   public static final String MIRROR = "Mirror";

   private AircraftArmamentRegistry() {
   }

   @NotNull
   public final Map<ResourceLocation, JsonObject> getAircraft() {
      return aircraft;
   }

   @NotNull
   public final Map<ResourceLocation, JsonObject> getStores() {
      return stores;
   }

   public final long getRevision() {
      return revision;
   }

   @NotNull
   public final Set<String> getCategories() {
      return categories;
   }

   public final double selectionMassKg(@NotNull JsonObject store, int copies) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("SelectionMassKg");
      double var3;
      if (var10000 != null) {
         var3 = var10000.getAsDouble();
      } else {
         var10000 = store.get("MassKg");
         double var5 = var10000 != null ? var10000.getAsDouble() : 0.0;
         JsonElement var10001 = store.get("Capacity");
         double var6 = var5 * (var10001 != null ? var10001.getAsInt() : 1) * copies;
         var10001 = store.get("RackMassKg");
         var3 = var6 + (var10001 != null ? var10001.getAsDouble() : 0.0);
      }

      return var3;
   }

   // $VF: synthetic method
   public static double selectionMassKg$default(AircraftArmamentRegistry var0, JsonObject var1, int var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = 1;
      }

      return var0.selectionMassKg(var1, var2);
   }

   @NotNull
   public final AircraftLoadoutRules loadoutRules(@NotNull JsonObject definition) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      AircraftLoadoutRules.Companion var10000 = AircraftLoadoutRules.Companion;
      Iterable $this$map$iv = this.mounts(definition);
      AircraftLoadoutRules.Companion var11 = var10000;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         JsonObject it = (JsonObject)item$iv$iv;
         int $i$a$_map_AircraftArmamentRegistry$loadoutRules$1 = 0;
         destination$iv$iv.add(it.get("Id").getAsString());
      }

      List var13 = (List)destination$iv$iv;
      return var11.parse(definition, CollectionsKt.toSet(var13));
   }

   public final void validateNativePayloadBindings$superbwarfare(@NotNull JsonObject definition, @NotNull Map<String, JsonObject> availableStores) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(availableStores, "availableStores");
      JsonArray var10000 = definition.getAsJsonArray("SuspendedWeapons");
      List var34;
      if (var10000 != null) {
         Iterable $this$map$iv = (Iterable)var10000;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            JsonElement $this$map$ivx = (JsonElement)item$iv$iv;
            int $i$a$_map_AircraftArmamentRegistry$validateNativePayloadBindings$declared$1 = 0;
            destination$iv$iv.add($this$map$ivx.getAsString());
         }

         var34 = (List)destination$iv$iv;
      } else {
         var34 = null;
      }

      if (var34 == null) {
         var34 = CollectionsKt.emptyList();
      }

      Set declared = CollectionsKt.toSet(var34);

      for (JsonObject mount : this.mounts(definition)) {
         var10000 = mount.getAsJsonArray("AllowedStores");
         if (var10000 == null) {
            var10000 = new JsonArray();
         }

         Iterator var36 = var10000.iterator();
         Intrinsics.checkNotNullExpressionValue(var36, "iterator(...)");
         Iterator var23 = var36;

         while (var23.hasNext()) {
            JsonElement entry = (JsonElement)var23.next();
            String id = entry.getAsString();
            JsonObject var37 = (JsonObject)availableStores.get(id);
            if (var37 != null) {
               JsonObject store = var37;
               JsonElement var38 = store.get("NativePayloadModel");
               if (var38 != null ? var38.getAsBoolean() : false) {
                  JsonElement var43 = null;
                  boolean var41 = false;
                  label121: {
                     if (mount.has("Position")) {
                        JsonElement var39 = mount.get("Internal");
                        if (var39 != null ? !var39.getAsBoolean() : true) {
                           JsonObject var40 = mount.getAsJsonObject("StoreGroups");
                           if (var40 != null ? !var40.has(id) : true) {
                              var41 = true;
                              break label121;
                           }
                        }
                     }

                     var41 = false;
                  }

                  if (!var41) {
                     int $i$a$_require_AircraftArmamentRegistry$validateNativePayloadBindings$1 = 0;
                     String var29 = "Native payload models require a single external dynamic mount.";
                     throw new IllegalArgumentException(var29.toString());
                  }

                  label112: {
                     JsonObject var42 = mount.getAsJsonObject("NativeWeaponIds");
                     if (var42 != null) {
                        var43 = var42.get(id);
                        if (var43 != null) {
                           break label112;
                        }
                     }

                     var43 = mount.get("WeaponId");
                  }

                  JsonElement raw = var43;
                  List var45;
                  if (raw != null ? raw.isJsonArray() : false) {
                     var10000 = raw.getAsJsonArray();
                     Intrinsics.checkNotNullExpressionValue(var10000, "getAsJsonArray(...)");
                     Iterable $this$map$iv = (Iterable)var10000;
                     int $i$f$map = 0;
                     var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                     int $i$f$mapTo = 0;

                     for (Object item$iv$iv : $this$map$iv) {
                        JsonElement it = (JsonElement)item$iv$iv;
                        int $i$a$_map_AircraftArmamentRegistry$validateNativePayloadBindings$channels$1 = 0;
                        destination$iv$iv.add(it.getAsString());
                     }

                     var45 = (List)destination$iv$iv;
                  } else {
                     var45 = CollectionsKt.listOfNotNull(raw != null ? raw.getAsString() : null);
                  }

                  List channels = var45;
                  if (channels.size() != 1 || !declared.contains(CollectionsKt.single(channels)) || !store.has("GunProfile")) {
                     int $i$a$_require_AircraftArmamentRegistry$validateNativePayloadBindings$2 = 0;
                     String var33 = "Native payload " + id + " needs one declared suspended channel and its gun profile.";
                     throw new IllegalArgumentException(var33.toString());
                  }
               }
            }
         }
      }
   }

   public final double loadoutMassKg(@NotNull JsonObject definition, @NotNull Map<String, JsonObject> choices, @NotNull Map<String, Integer> counts) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(choices, "choices");
      Intrinsics.checkNotNullParameter(counts, "counts");
      Iterable var4 = this.mounts(definition);
      double var5 = 0.0;

      for (Object var8 : var4) {
         JsonObject mount = (JsonObject)var8;
         int $i$a$_sumOfDouble_AircraftArmamentRegistry$loadoutMassKg$1 = 0;
         JsonObject var10000 = (JsonObject)choices.get(mount.get("Id").getAsString());
         double var16;
         if (var10000 == null) {
            var16 = 0.0;
         } else {
            JsonObject store = var10000;
            AircraftArmamentRegistry var17 = INSTANCE;
            Integer var10002 = (Integer)counts.get(mount.get("Id").getAsString());
            var16 = var17.selectionMassKg(store, var10002 != null ? var10002 : 1) * INSTANCE.storePositions(mount, store).size();
         }

         double var14 = var16;
         var5 += var14;
      }

      return var5;
   }

   // $VF: synthetic method
   public static double loadoutMassKg$default(AircraftArmamentRegistry var0, JsonObject var1, Map var2, Map var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = MapsKt.emptyMap();
      }

      return var0.loadoutMassKg(var1, var2, var3);
   }

   @NotNull
   public final List<String> validateLoadoutMass(@NotNull JsonObject definition, @NotNull Map<String, JsonObject> choices, @NotNull Map<String, Integer> counts) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(choices, "choices");
      Intrinsics.checkNotNullParameter(counts, "counts");
      ArrayList errors = new ArrayList();
      JsonElement var10000 = definition.get("MaxPylonMassKg");
      Double var40;
      if (var10000 != null) {
         Double mount = var10000.getAsDouble();
         double it = mount.doubleValue();
         int $i$a$_takeIf_AircraftArmamentRegistry$validateLoadoutMass$defaultPylonLimit$1 = 0;
         var40 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? mount : null;
      } else {
         var40 = null;
      }

      Double defaultPylonLimit = var40;
      double totalKg = 0.0;

      for (JsonObject mount : this.mounts(definition)) {
         String id = mount.get("Id").getAsString();
         JsonObject var41 = (JsonObject)choices.get(id);
         if (var41 != null) {
            JsonObject store = var41;
            if (!AircraftGunTurrets.isTurret(store)) {
               Double var47 = 0.0;
               Integer var42 = (Integer)counts.get(id);
               int var43;
               if (var42 != null) {
                  var43 = var42;
               } else {
                  var10000 = store.get("FixedRackCount");
                  Integer var45 = var10000 != null ? var10000.getAsInt() : null;
                  var43 = var45 != null ? var45 : 1;
               }

               double perPylonKg;
               label116: {
                  int copies = RangesKt.coerceAtLeast(var43, 1);
                  perPylonKg = this.selectionMassKg(store, copies);
                  var10000 = mount.get("MaxPylonMassKg");
                  if (var10000 != null) {
                     Double var20 = var10000.getAsDouble();
                     double it = var20.doubleValue();
                     int $i$a$_takeIf_AircraftArmamentRegistry$validateLoadoutMass$pylonLimit$1 = 0;
                     var47 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? var20 : null;
                     if (var47 != null) {
                        break label116;
                     }
                  }

                  var47 = defaultPylonLimit;
               }

               Double pylonLimit = var47;
               if (pylonLimit != null && perPylonKg > pylonLimit + 1.0E-6) {
                  String var49 = null;
                  label97: {
                     var10000 = mount.get("Name");
                     if (var10000 != null) {
                        var49 = var10000.getAsString();
                        if (var49 != null) {
                           break label97;
                        }
                     }

                     var49 = id;
                  }

                  String mountName = var49;
                  Collection var17 = errors;
                  String var18 = mountName + " load (%.0f kg) exceeds %.0f kg pylon limit.";
                  Locale var19 = Locale.ROOT;
                  Object[] var39 = new Object[]{perPylonKg, pylonLimit};
                  String var50 = String.format(var19, var18, Arrays.copyOf(var39, var39.length));
                  Intrinsics.checkNotNullExpressionValue(var50, "format(...)");
                  var18 = var50;
                  var17.add(var18);
               }

               totalKg += perPylonKg * this.storePositions(mount, store).size();
            }
         }
      }

      var10000 = definition.get("MaxPayloadKg");
      Double var52;
      if (var10000 != null) {
         Double var34 = var10000.getAsDouble();
         double it = var34.doubleValue();
         int $i$a$_takeIf_AircraftArmamentRegistry$validateLoadoutMass$maxPayload$1 = 0;
         var52 = !Double.isInfinite(it) && !Double.isNaN(it) && it > 0.0 ? var34 : null;
      } else {
         var52 = null;
      }

      Double maxPayload = var52;
      if (maxPayload != null && totalKg > maxPayload + 1.0E-6) {
         Collection var28 = errors;
         String var30 = "Total payload (%.0f kg) exceeds %.0f kg limit.";
         Locale var32 = Locale.ROOT;
         Object[] var35 = new Object[]{totalKg, maxPayload};
         String var53 = String.format(var32, var30, Arrays.copyOf(var35, var35.length));
         Intrinsics.checkNotNullExpressionValue(var53, "format(...)");
         var30 = var53;
         var28.add(var30);
      }

      return errors;
   }

   // $VF: synthetic method
   public static List validateLoadoutMass$default(AircraftArmamentRegistry var0, JsonObject var1, Map var2, Map var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = MapsKt.emptyMap();
      }

      return var0.validateLoadoutMass(var1, var2, var3);
   }

   @NotNull
   public final Set<String> getONE_SIDED_DEFAULT() {
      return ONE_SIDED_DEFAULT;
   }

   @NotNull
   public final Set<String> getONE_SIDED_ALLOWED() {
      return ONE_SIDED_ALLOWED;
   }

   public final boolean oneSided(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var2 = store.get("OneSided");
      if (var2 != null) {
         int $i$a$_takeIf_AircraftArmamentRegistry$oneSided$1 = 0;
         JsonElement var3 = var2.isJsonPrimitive() && var2.getAsJsonPrimitive().isBoolean() ? var2 : null;
         if (var3 != null) {
            return var3.getAsBoolean();
         }
      }

      Iterable var10000 = ONE_SIDED_DEFAULT;
      JsonElement var10001 = store.get("Category");
      if (var10001 != null) {
         JsonElement var7 = var10001;
         Iterable var10 = var10000;
         int $i$a$_takeIf_AircraftArmamentRegistry$oneSided$2 = 0;
         boolean var11 = var7.isJsonPrimitive();
         var10000 = var10;
         var10001 = var11 ? var7 : null;
         if ((var11 ? var7 : null) != null) {
            return CollectionsKt.contains(var10, var10001.getAsString());
         }
      }

      return CollectionsKt.contains(var10000, null);
   }

   public final int oneSidedPosition(@NotNull JsonObject mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      JsonElement var10000 = mount.get("OneSidedPosition");
      return Intrinsics.areEqual(var10000 != null ? var10000.getAsString() : null, "Left") ? 0 : 1;
   }

   @NotNull
   public final List<Integer> storePositions(@NotNull JsonObject mount, @Nullable JsonObject store) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      int count = this.mountPositions(mount).size();
      return count == 2 && store != null && this.oneSided(store)
         ? CollectionsKt.listOf(this.oneSidedPosition(mount))
         : CollectionsKt.toList((Iterable)RangesKt.until(0, count));
   }

   @NotNull
   public final Function0<Unit> installDiagnosticFixture$superbwarfare(
      @NotNull ResourceLocation id, @NotNull JsonObject definition, @NotNull Map<ResourceLocation, JsonObject> fixtureStores
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(fixtureStores, "fixtureStores");
      if (!Boolean.getBoolean("bvp.diagnostics.scenarios")) {
         String var12 = "Check failed.";
         throw new IllegalStateException(var12.toString());
      } else {
         this.validate(definition, false);
         Iterable $this$forEach$iv = fixtureStores.values();
         int $i$f$forEach = 0;

         for (Object element$iv : $this$forEach$iv) {
            JsonObject it = (JsonObject)element$iv;
            int $i$a$_forEach_AircraftArmamentRegistry$installDiagnosticFixture$1 = 0;
            INSTANCE.validate(it, true);
         }

         Map oldAircraft = aircraft;
         Map oldStores = stores;
         aircraft = MapsKt.plus(aircraft, TuplesKt.to(id, definition));
         stores = MapsKt.plus(stores, fixtureStores);
         int var13 = (int)(revision++);
         return () -> AircraftArmamentRegistry.installDiagnosticFixture$lambda$12(oldAircraft, oldStores);
      }
   }

   @Nullable
   public final Vec3 vector(@Nullable JsonElement value) {
      AircraftArmamentRegistry var2 = this;

      AircraftArmamentRegistry $this$vector_u24lambda_u2413;
      try {
         $this$vector_u24lambda_u2413 = var2;
         int $i$a$_runCatching_AircraftArmamentRegistry$vector$1 = 0;
         Intrinsics.checkNotNull(value);
         JsonArray a = value.getAsJsonArray();
         if (a.size() != 3) {
            String var6 = "Failed requirement.";
            throw new IllegalArgumentException(var6.toString());
         }

         Vec3 v;
         boolean var10000;
         label59: {
            v = new Vec3(a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble());
            double var8 = v.x;
            if (!Double.isInfinite(var8) && !Double.isNaN(var8)) {
               var8 = v.y;
               if (!Double.isInfinite(var8) && !Double.isNaN(var8)) {
                  var8 = v.z;
                  if (!Double.isInfinite(var8) && !Double.isNaN(var8)) {
                     var10000 = true;
                     break label59;
                  }
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            String var10 = "Failed requirement.";
            throw new IllegalArgumentException(var10.toString());
         }

         $this$vector_u24lambda_u2413 = (AircraftArmamentRegistry)((Object)(v));
      } catch (Throwable var11) {
         $this$vector_u24lambda_u2413 = (AircraftArmamentRegistry)((Object)(ResultKt.createFailure(var11)));
      }

      return (Vec3)((($this$vector_u24lambda_u2413) instanceof kotlin.Result.Failure) ? null : $this$vector_u24lambda_u2413);
   }

   @NotNull
   public final List<JsonObject> mounts(@NotNull JsonObject definition) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      String[] $this$flatMap$iv = new String[]{"Pairs", "Singles"};
      Iterable $this$flatMap$ivx = CollectionsKt.listOf($this$flatMap$iv);
      int $i$f$flatMap = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$flatMapTo = 0;

      for (Object element$iv$iv : $this$flatMap$ivx) {
         String key = (String)element$iv$iv;
         int $i$a$_flatMap_AircraftArmamentRegistry$mounts$1 = 0;
         JsonArray var10000 = definition.getAsJsonArray(key);
         List var23;
         if (var10000 == null) {
            var23 = CollectionsKt.emptyList();
         } else {
            Iterable $this$map$iv = (Iterable)var10000;
            int $i$f$map = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               JsonElement it = (JsonElement)item$iv$iv;
               int $i$a$_map_AircraftArmamentRegistry$mounts$1$1 = 0;
               destination$iv$ivx.add(it.getAsJsonObject());
            }

            var23 = (List)destination$iv$ivx;
         }

         Iterable list$iv$iv = var23;
         CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
      }

      return (List<JsonObject>)destination$iv$iv;
   }

   public final void validateMountConflicts(@NotNull JsonObject definition, @NotNull Set<String> selectedMounts) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Intrinsics.checkNotNullParameter(selectedMounts, "selectedMounts");

      for (JsonObject mount : this.mounts(definition)) {
         String id = mount.get("Id").getAsString();
         if (selectedMounts.contains(id)) {
            JsonArray var10000 = mount.getAsJsonArray("ExclusiveWith");
            if (var10000 == null) {
               var10000 = new JsonArray();
            }

            Iterator var10 = var10000.iterator();
            Intrinsics.checkNotNullExpressionValue(var10, "iterator(...)");
            Iterator var6 = var10;

            while (var6.hasNext()) {
               JsonElement other = (JsonElement)var6.next();
               if (selectedMounts.contains(other.getAsString())) {
                  int $i$a$_require_AircraftArmamentRegistry$validateMountConflicts$1 = 0;
                  String var9 = mount.get("Name").getAsString() + " and " + other.getAsString() + " cannot be fitted together.";
                  throw new IllegalArgumentException(var9.toString());
               }
            }
         }
      }
   }

   @NotNull
   public final List<Vec3> mountPositions(@NotNull JsonObject mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      boolean single = mount.has("Position");
      if (single && (mount.has("Left") || mount.has("Right"))) {
         String var18 = "Failed requirement.";
         throw new IllegalArgumentException(var18.toString());
      } else {
         List var10000;
         if (single) {
            var10000 = CollectionsKt.listOf("Position");
         } else {
            String[] $this$map$iv = new String[]{"Left", "Right"};
            var10000 = CollectionsKt.listOf($this$map$iv);
         }

         Iterable $this$map$iv = var10000;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            String key = (String)item$iv$iv;
            int $i$a$_map_AircraftArmamentRegistry$mountPositions$1 = 0;
            Vec3 var19 = INSTANCE.vector(mount.get(key));
            if (var19 == null) {
               String it = "Required value was null.";
               throw new IllegalArgumentException(it.toString());
            }

            Vec3 var13 = var19;
            int $i$a$_also_AircraftArmamentRegistry$mountPositions$1$1 = 0;
            if (!(var13.length() <= 128.0)) {
               String var15 = "Failed requirement.";
               throw new IllegalArgumentException(var15.toString());
            }

            destination$iv$iv.add(var13);
         }

         return (List<Vec3>)destination$iv$iv;
      }
   }

   public final int mountCapacity(@NotNull JsonObject mount, int perPosition) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      if (1 <= perPosition ? perPosition >= 10001 : true) {
         String var3 = "Failed requirement.";
         throw new IllegalArgumentException(var3.toString());
      } else {
         return perPosition * this.mountPositions(mount).size();
      }
   }

   @NotNull
   public final Vec3 launchPosition(@NotNull JsonObject mount, int fired) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      if (fired < 0) {
         String var4 = "Failed requirement.";
         throw new IllegalArgumentException(var4.toString());
      } else {
         List positions = this.mountPositions(mount);
         return (Vec3)positions.get(fired % positions.size());
      }
   }

   private final void requireTntEquivalent(JsonElement value) {
      if (value != null && !value.isJsonNull()) {
         if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            int $i$a$_require_AircraftArmamentRegistry$requireTntEquivalent$1 = 0;
            String var6 = "TntEquivalentKg must be a number";
            throw new IllegalArgumentException(var6.toString());
         } else {
            double kg = value.getAsDouble();
            if (Double.isInfinite(kg) || Double.isNaN(kg) || (0.0 <= kg ? !(kg <= 100000.0) : true)) {
               int $i$a$_require_AircraftArmamentRegistry$requireTntEquivalent$2 = 0;
               String var7 = "TntEquivalentKg must be within 0..100000 kg";
               throw new IllegalArgumentException(var7.toString());
            }
         }
      }
   }

   public final void validate(@NotNull JsonObject json, boolean store) {
      boolean var10000;
      label2658: {
         Intrinsics.checkNotNullParameter(json, "json");
         if (json.toString().length() <= (store ? 16384 : 262144)) {
            JsonElement pairs = json.get("Schema");
            if (pairs != null ? pairs.getAsInt() == 1 : false) {
               var10000 = 1;
               break label2658;
            }
         }

         var10000 = 0;
      }

      boolean var38 = (boolean)var10000;
      if (!var38) {
         String var78 = "Failed requirement.";
         throw new IllegalArgumentException(var78.toString());
      } else {
         Integer var545 = null;
         Object var39 = null;
         label2651: {
            var39 = new IntRange(1, 64);
            JsonElement singles = json.get("Name");
            if (singles != null) {
               String sharedAdapters = singles.getAsString();
               if (sharedAdapters != null) {
                  var545 = sharedAdapters.length();
                  break label2651;
               }
            }

            var545 = null;
         }

         Integer var70 = var545;
         var38 = var70 != null && var39.contains(var70);
         if (!var38) {
            String var77 = "Failed requirement.";
            throw new IllegalArgumentException(var77.toString());
         } else if (store) {
            Iterable var613 = categories;
            JsonElement var46 = json.get("Category");
            var38 = CollectionsKt.contains(var613, var46 != null ? var46.getAsString() : null);
            if (!var38) {
               String var76 = "Failed requirement.";
               throw new IllegalArgumentException(var76.toString());
            } else {
               JsonElement var48 = json.get("Category");
               var38 = Intrinsics.areEqual(var48 != null ? var48.getAsString() : null, "COMMAND_GUIDED") == json.has("CommandGuidance");
               if (!var38) {
                  String var75 = "Failed requirement.";
                  throw new IllegalArgumentException(var75.toString());
               } else {
                  JsonObject var50 = json.getAsJsonObject("CommandGuidance");
                  if (var50 != null) {
                     int $i$a$_let_AircraftArmamentRegistry$validate$1 = 0;
                     String[] var124 = new String[]{"MCLOS", "SACLOS", "TV"};
                     Iterable var614 = SetsKt.setOf(var124);
                     JsonElement var713 = var50.get("Mode");
                     if (!CollectionsKt.contains(var614, var713 != null ? var713.getAsString() : null)) {
                        String var172 = "Failed requirement.";
                        throw new IllegalArgumentException(var172.toString());
                     }

                     if (!json.has("LaunchGunProfile") || !json.has("ProjectileProfile") || json.has("Guidance") || json.has("Flight") || json.has("Bomb")) {
                        String var171 = "Failed requirement.";
                        throw new IllegalArgumentException(var171.toString());
                     }
                  } else {
                     Object var615 = null;
                  }

                  String[] var73 = new String[]{"Item", "AmmoItem", "Model", "Texture", "ProjectileProfile", "LaunchGunProfile", "GunProfile"};

                  for (String key : CollectionsKt.listOf(var73)) {
                     JsonElement var85 = json.get(key);
                     if (var85 != null) {
                        int $i$a$_let_AircraftArmamentRegistry$validate$2 = 0;
                        if (var85.getAsString().length() > 128 || ResourceLocation.tryParse(var85.getAsString()) == null) {
                           String var200 = "Failed requirement.";
                           throw new IllegalArgumentException(var200.toString());
                        }
                     } else {
                        Object var616 = null;
                     }
                  }

                  JsonElement var52 = json.get("MissileId");
                  if (var52 != null) {
                     label2192: {
                        int $i$a$_let_AircraftArmamentRegistry$validate$3 = 0;
                        if (var52.isJsonPrimitive() && var52.getAsJsonPrimitive().isString() && var52.getAsString().length() <= 64) {
                           MissileMotorTable var617 = MissileMotorTable.INSTANCE;
                           String var714 = var52.getAsString();
                           Intrinsics.checkNotNullExpressionValue(var714, "getAsString(...)");
                           if (var617.normalize(var714).length() > 0) {
                              var10000 = (boolean)1;
                              break label2192;
                           }
                        }

                        var10000 = (boolean)0;
                     }

                     if (!var10000) {
                        int $i$a$_require_AircraftArmamentRegistry$validate$3$1 = 0;
                        String var128 = "MissileId must name a missile_motors entry";
                        throw new IllegalArgumentException(var128.toString());
                     }

                     if (!json.has("Guidance")) {
                        int $i$a$_require_AircraftArmamentRegistry$validate$3$2 = 0;
                        String var126 = "Only FFA-guided stores fly a missile motor";
                        throw new IllegalArgumentException(var126.toString());
                     }
                  } else {
                     Object var619 = null;
                  }

                  JsonElement var53 = json.get("Guidance");
                  if (var53 != null) {
                     int $i$a$_let_AircraftArmamentRegistry$validate$4 = 0;
                     String[] var129 = new String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "CRUISE", "BOMB"};
                     Iterable var620 = SetsKt.setOf(var129);
                     JsonElement var715 = json.get("Category");
                     if (!CollectionsKt.contains(var620, var715 != null ? var715.getAsString() : null)) {
                        String var175 = "Failed requirement.";
                        throw new IllegalArgumentException(var175.toString());
                     }

                     AircraftMissileLauncher.Guidance var621 = AircraftMissileLauncher.INSTANCE.guidance(json);
                     if (var621 == null) {
                        String var205 = "Required value was null.";
                        throw new IllegalArgumentException(var205.toString());
                     }

                     AircraftMissileLauncher.Guidance guidance = var621;
                     JsonElement var622 = var53.getAsJsonObject().get("Presentation");
                     if (var622 == null) {
                        Object var624 = null;
                     } else {
                        label2176: {
                           JsonElement presentation = var622;
                           int $i$a$_let_AircraftArmamentRegistry$validate$4$1 = 0;
                           if (presentation.isJsonPrimitive() && presentation.getAsJsonPrimitive().isString()) {
                              String[] var307 = new String[]{"FIRE_AND_FORGET", "TV"};
                              if (SetsKt.setOf(var307).contains(presentation.getAsString()) && Intrinsics.areEqual(guidance.getMode(), "GROUND_INFRARED")) {
                                 var10000 = (boolean)1;
                                 break label2176;
                              }
                           }

                           var10000 = (boolean)0;
                        }

                        if (!var10000) {
                           String var331 = "Failed requirement.";
                           throw new IllegalArgumentException(var331.toString());
                        }
                     }

                     if (Intrinsics.areEqual(json.get("Category").getAsString(), "ANTI_RADIATION") != Intrinsics.areEqual(guidance.getMode(), "ANTI_RADIATION")
                        )
                      {
                        String var204 = "Failed requirement.";
                        throw new IllegalArgumentException(var204.toString());
                     }

                     String[] var174 = new String[]{"AIR_TO_GROUND", "BOMB"};
                     if (SetsKt.setOf(var174).contains(json.get("Category").getAsString()) != Intrinsics.areEqual(guidance.getMode(), "GROUND_INFRARED")) {
                        String var203 = "Failed requirement.";
                        throw new IllegalArgumentException(var203.toString());
                     }

                     if (Intrinsics.areEqual(json.get("Category").getAsString(), "CRUISE") != Intrinsics.areEqual(guidance.getMode(), "ACTIVE_SURFACE_RADAR")) {
                        String var202 = "Failed requirement.";
                        throw new IllegalArgumentException(var202.toString());
                     }

                     if (Intrinsics.areEqual(json.get("Category").getAsString(), "BOMB")) {
                        String var627 = null;
                        label2158: {
                           JsonObject var625 = json.getAsJsonObject("Bomb");
                           if (var625 != null) {
                              JsonElement var626 = var625.get("Mode");
                              if (var626 != null) {
                                 var627 = var626.getAsString();
                                 break label2158;
                              }
                           }

                           var627 = null;
                        }

                        if (!Intrinsics.areEqual(var627, "TV")) {
                           String var201 = "Failed requirement.";
                           throw new IllegalArgumentException(var201.toString());
                        }
                     }
                  } else {
                     Object var628 = null;
                  }

                  AircraftHelmetSight.INSTANCE.validateStore(json);
                  JsonElement var54 = json.get("AirHitClass");
                  if (var54 != null) {
                     label2148: {
                        int $i$a$_let_AircraftArmamentRegistry$validate$5 = 0;
                        JsonElement var629 = json.get("Category");
                        if (Intrinsics.areEqual(var629 != null ? var629.getAsString() : null, "AIR_TO_AIR") && var54.isJsonPrimitive()) {
                           Object[] $this$map$iv = AircraftHitRules.MissileClass.values();
                           int $i$f$map = 0;
                           Object var206 = $this$map$iv;
                           var destination$iv$iv = new ArrayList($this$map$iv.length);
                           int $i$f$mapTo = 0;
                           int var308 = 0;

                           for (int var332 = $this$map$iv.length; var308 < var332; var308++) {
                              Object item$iv$iv = ((Object[])var206)[var308];
                              int $i$a$_map_AircraftArmamentRegistry$validate$5$1 = 0;
                              destination$iv$iv.add(((AircraftHitRules.MissileClass)item$iv$iv).name());
                           }

                           if (((List)destination$iv$iv).contains(var54.getAsString())) {
                              var10000 = (boolean)1;
                              break label2148;
                           }
                        }

                        var10000 = (boolean)0;
                     }

                     if (!var10000) {
                        int $i$a$_require_AircraftArmamentRegistry$validate$5$2 = 0;
                        String var178 = "AirHitClass is SHORT, MEDIUM or EXTREME";
                        throw new IllegalArgumentException(var178.toString());
                     }
                  } else {
                     Object var631 = null;
                  }

                  JsonObject var55 = json.getAsJsonObject("Flight");
                  if (var55 != null) {
                     JsonObject flight = var55;
                     int $i$a$_let_AircraftArmamentRegistry$validate$6 = 0;
                     JsonElement var633 = json.get("Category");
                     if (Intrinsics.areEqual(var633 != null ? var633.getAsString() : null, "BOMB")) {
                        int $i$a$_require_AircraftArmamentRegistry$validate$6$1 = 0;
                        String var165 = "Bombs cannot use powered missile flight";
                        throw new IllegalArgumentException(var165.toString());
                     }

                     label2130: {
                        if (!json.has("Guidance")) {
                           JsonElement var634 = json.get("Category");
                           if (!Intrinsics.areEqual(var634 != null ? var634.getAsString() : null, "CRUISE")) {
                              var10000 = (boolean)0;
                              break label2130;
                           }
                        }

                        var10000 = (boolean)1;
                     }

                     if (!var10000) {
                        String var163 = "Failed requirement.";
                        throw new IllegalArgumentException(var163.toString());
                     }

                     JsonElement var636 = var55.get("LifetimeTicks");
                     if (var636 != null) {
                        JsonElement it = var636;
                        int $i$a$_let_AircraftArmamentRegistry$validate$6$2 = 0;
                        if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isNumber()) {
                           String var249 = "Failed requirement.";
                           throw new IllegalArgumentException(var249.toString());
                        }

                        int var277 = it.getAsBigDecimal().intValueExact();
                        if (20 <= var277 ? var277 >= 4801 : true) {
                           String var248 = "Failed requirement.";
                           throw new IllegalArgumentException(var248.toString());
                        }
                     } else {
                        Object var637 = null;
                     }

                     if (Intrinsics.areEqual(var55.keySet(), SetsKt.setOf("LifetimeTicks"))) {
                        String[] var309 = new String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION"};
                        Iterable var638 = SetsKt.setOf(var309);
                        JsonElement var716 = json.get("Category");
                        if (!CollectionsKt.contains(var638, var716 != null ? var716.getAsString() : null)) {
                           String var132 = "Failed requirement.";
                           throw new IllegalArgumentException(var132.toString());
                        }
                     } else {
                        JsonElement var639 = var55.get("PhysicalMotor");
                        PhysicalRocketFlight.Configuration var640;
                        if (var639 != null) {
                           JsonElement itx = var639;
                           int $i$a$_let_AircraftArmamentRegistry$validate$6$motor$1 = 0;
                           String[] var278 = new String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION"};
                           Iterable var641 = SetsKt.setOf(var278);
                           JsonElement var717 = json.get("Category");
                           if (!CollectionsKt.contains(var641, var717 != null ? var717.getAsString() : null) || !itx.isJsonObject()) {
                              String var351 = "Failed requirement.";
                              throw new IllegalArgumentException(var351.toString());
                           }

                           if (var55.has("AccelerationPerTick")) {
                              int $i$a$_require_AircraftArmamentRegistry$validate$6$motor$1$1 = 0;
                              String var350 = "Staged motors cannot use legacy constant acceleration.";
                              throw new IllegalArgumentException(var350.toString());
                           }

                           PhysicalRocketFlight.Companion var642 = PhysicalRocketFlight.Companion;
                           JsonObject var718 = itx.getAsJsonObject();
                           Intrinsics.checkNotNullExpressionValue(var718, "getAsJsonObject(...)");
                           var640 = var642.parseConfiguration(var718);
                        } else {
                           var640 = null;
                        }

                        PhysicalRocketFlight.Configuration motor = var640;
                        Map var643;
                        if (motor == null) {
                           Pair[] var180 = new Pair[]{
                              TuplesKt.to("InitialSpeed", RangesKt.rangeTo(0.01, 20.0)),
                              TuplesKt.to("MaxSpeed", RangesKt.rangeTo(0.1, 30.0)),
                              TuplesKt.to("AccelerationPerTick", RangesKt.rangeTo(0.001, 2.0)),
                              TuplesKt.to("TurnDegreesPerSecond", RangesKt.rangeTo(0.1, 360.0)),
                              TuplesKt.to("Damage", RangesKt.rangeTo(1.0, 5000.0)),
                              TuplesKt.to("BlastRadius", RangesKt.rangeTo(0.0, 64.0))
                           };
                           var643 = MapsKt.mapOf(var180);
                        } else {
                           Pair[] var181 = new Pair[]{
                              TuplesKt.to("InitialSpeed", RangesKt.rangeTo(0.0, 100.0)),
                              TuplesKt.to("MaxSpeed", RangesKt.rangeTo(0.05, 100.0)),
                              TuplesKt.to("TurnDegreesPerSecond", RangesKt.rangeTo(1.0, 360.0)),
                              TuplesKt.to("Damage", RangesKt.rangeTo(1.0, 5000.0)),
                              TuplesKt.to("BlastRadius", RangesKt.rangeTo(0.5, 32.0))
                           };
                           var643 = MapsKt.mapOf(var181);
                        }

                        Map limitsByKey = var643;

                        for (Entry var209 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)limitsByKey.entrySet()) {
                           String keyx = (String)var209.getKey();
                           ClosedFloatingPointRange limits = (ClosedFloatingPointRange)var209.getValue();
                           JsonElement var644 = flight.get(keyx);
                           if (var644 == null) {
                              throw new IllegalStateException(("Missing missile " + keyx).toString());
                           }

                           double n = var644.getAsDouble();
                           if (Double.isInfinite(n) || Double.isNaN(n) || !limits.contains(n)) {
                              String var454 = "Failed requirement.";
                              throw new IllegalArgumentException(var454.toString());
                           }
                        }

                        if (motor != null) {
                           if (!(Math.abs(flight.get("MaxSpeed").getAsDouble() - motor.getMaximumSpeedMetresPerSecond() / 20.0) <= 1.0E-9)) {
                              String var235 = "Failed requirement.";
                              throw new IllegalArgumentException(var235.toString());
                           }

                           if (!flight.has("MaxLoadFactorG")) {
                              int $i$a$_require_AircraftArmamentRegistry$validate$6$3 = 0;
                              String var234 = "Physical missiles require their body G limit.";
                              throw new IllegalArgumentException(var234.toString());
                           }

                           JsonElement var645 = flight.get("BodyTurnLimitScale");
                           if ((var645 != null ? var645.getAsDouble() : 1.0) != 1.0) {
                              int $i$a$_require_AircraftArmamentRegistry$validate$6$4 = 0;
                              String var232 = "Physical G limits cannot use an arcade turn scale.";
                              throw new IllegalArgumentException(var232.toString());
                           }
                        }

                        if (!(flight.get("InitialSpeed").getAsDouble() <= flight.get("MaxSpeed").getAsDouble())) {
                           String var230 = "Failed requirement.";
                           throw new IllegalArgumentException(var230.toString());
                        }

                        JsonElement var646 = flight.get("ShapedVehicleBlast");
                        if (var646 != null) {
                           JsonElement itxx = var646;
                           int $i$a$_let_AircraftArmamentRegistry$validate$6$5 = 0;
                           HeavyWarheadBlastPolicy.Companion var647 = HeavyWarheadBlastPolicy.Companion;
                           JsonObject var719 = itxx.getAsJsonObject();
                           Intrinsics.checkNotNullExpressionValue(var719, "getAsJsonObject(...)");
                           if (!var647.parse(var719).getOverridesTntVehicleBlast()) {
                              String var333 = "Failed requirement.";
                              throw new IllegalArgumentException(var333.toString());
                           }
                        } else {
                           Object var648 = null;
                        }

                        JsonElement var649 = flight.get("MaxLoadFactorG");
                        if (var649 == null) {
                           Object var650 = null;
                        } else {
                           double itxx = var649.getAsDouble();
                           int $i$a$_let_AircraftArmamentRegistry$validate$6$6 = 0;
                           if (Double.isInfinite(itxx) || Double.isNaN(itxx) || (0.1 <= itxx ? !(itxx <= 50.0) : true)) {
                              String var500 = "Failed requirement.";
                              throw new IllegalArgumentException(var500.toString());
                           }
                        }

                        JsonElement var651 = flight.get("BodyTurnLimitScale");
                        if (var651 == null) {
                           Object var652 = null;
                        } else {
                           double itxxx = var651.getAsDouble();
                           int $i$a$_let_AircraftArmamentRegistry$validate$6$7 = 0;
                           if (!flight.has("MaxLoadFactorG") || Double.isInfinite(itxxx) || Double.isNaN(itxxx) || (1.0 <= itxxx ? !(itxxx <= 3.0) : true)) {
                              String var501 = "Failed requirement.";
                              throw new IllegalArgumentException(var501.toString());
                           }
                        }

                        JsonElement var653 = json.get("Category");
                        if (Intrinsics.areEqual(var653 != null ? var653.getAsString() : null, "CRUISE")) {
                           JsonElement var654 = flight.get("Range");
                           if (var654 == null) {
                              throw new IllegalStateException("Missing cruise Range".toString());
                           }

                           double range = var654.getAsDouble();
                           if (Double.isInfinite(range) || Double.isNaN(range) || (16.0 <= range ? !(range <= 4096.0) : true)) {
                              String var293 = "Failed requirement.";
                              throw new IllegalArgumentException(var293.toString());
                           }

                           JsonElement var655 = flight.get("Trajectory");
                           if (var655 != null) {
                              JsonElement itxxxx = var655;
                              int $i$a$_let_AircraftArmamentRegistry$validate$6$8 = 0;
                              if (!Intrinsics.areEqual(itxxxx.getAsString(), "BALLISTIC") || json.has("Guidance")) {
                                 String var469 = "Failed requirement.";
                                 throw new IllegalArgumentException(var469.toString());
                              }

                              JsonElement var656 = flight.get("LoftHeight");
                              if (var656 == null) {
                                 throw new IllegalStateException("Missing ballistic LoftHeight".toString());
                              }

                              double loft = var656.getAsDouble();
                              if (Double.isInfinite(loft) || Double.isNaN(loft) || (16.0 <= loft ? !(loft <= 256.0) : true)) {
                                 String var542 = "Failed requirement.";
                                 throw new IllegalArgumentException(var542.toString());
                              }
                           } else {
                              Object var657 = null;
                           }
                        }
                     }
                  } else {
                     Object var632 = null;
                  }

                  JsonElement var56 = json.get("MassKg");
                  if (var56 != null) {
                     label1997: {
                        int $i$a$_let_AircraftArmamentRegistry$validate$7 = 0;
                        double var134 = var56.getAsDouble();
                        if (!Double.isInfinite(var134) && !Double.isNaN(var134)) {
                           var134 = var56.getAsDouble();
                           if (0.01 <= var134 ? var134 <= 50000.0 : false) {
                              var10000 = (boolean)1;
                              break label1997;
                           }
                        }

                        var10000 = (boolean)0;
                     }

                     if (!var10000) {
                        String var210 = "Failed requirement.";
                        throw new IllegalArgumentException(var210.toString());
                     }
                  } else {
                     Object var659 = null;
                  }

                  JsonElement var57 = json.get("SelectionMassKg");
                  if (var57 != null) {
                     label1989: {
                        int $i$a$_let_AircraftArmamentRegistry$validate$8 = 0;
                        if (var57.isJsonPrimitive() && var57.getAsJsonPrimitive().isNumber()) {
                           double var136 = var57.getAsDouble();
                           if (!Double.isInfinite(var136) && !Double.isNaN(var136)) {
                              var136 = var57.getAsDouble();
                              if (0.01 <= var136 ? var136 <= 50000.0 : false) {
                                 var10000 = (boolean)1;
                                 break label1989;
                              }
                           }
                        }

                        var10000 = (boolean)0;
                     }

                     if (!var10000) {
                        String var213 = "Failed requirement.";
                        throw new IllegalArgumentException(var213.toString());
                     }

                     JsonElement var661 = json.get("MaxPerPylon");
                     var10000 = var661 != null ? var661.getAsInt() : 1;
                     JsonElement var720 = json.get("FixedRackCount");
                     if (var10000 != (var720 != null ? var720.getAsInt() : 1)) {
                        int $i$a$_require_AircraftArmamentRegistry$validate$8$1 = 0;
                        String var212 = "SelectionMassKg describes one complete fixed option, not a selectable quantity.";
                        throw new IllegalArgumentException(var212.toString());
                     }
                  } else {
                     Object var663 = null;
                  }

                  this.requireTntEquivalent(json.get("TntEquivalentKg"));
                  JsonObject var58 = json.getAsJsonObject("Flight");
                  if (var58 != null) {
                     int $i$a$_let_AircraftArmamentRegistry$validate$9 = 0;
                     INSTANCE.requireTntEquivalent(var58.get("TntEquivalentKg"));
                  } else {
                     Object var664 = null;
                  }

                  JsonObject var59 = json.getAsJsonObject("Bomb");
                  if (var59 != null) {
                     JsonObject bomb = var59;
                     int $i$a$_let_AircraftArmamentRegistry$validate$10 = 0;
                     JsonElement var666 = json.get("Category");
                     if (!Intrinsics.areEqual(var666 != null ? var666.getAsString() : null, "BOMB")) {
                        String var162 = "Failed requirement.";
                        throw new IllegalArgumentException(var162.toString());
                     }

                     INSTANCE.requireTntEquivalent(var59.get("TntEquivalentKg"));
                     String[] var183 = new String[]{"DUMB", "LASER", "GPS", "TV"};
                     Iterable var667 = SetsKt.setOf(var183);
                     JsonElement var721 = var59.get("Mode");
                     if (!CollectionsKt.contains(var667, var721 != null ? var721.getAsString() : null)) {
                        String var161 = "Failed requirement.";
                        throw new IllegalArgumentException(var161.toString());
                     }

                     if (Intrinsics.areEqual(var59.get("Mode").getAsString(), "TV") != json.has("Guidance")) {
                        String var160 = "Failed requirement.";
                        throw new IllegalArgumentException(var160.toString());
                     }

                     if (Intrinsics.areEqual(var59.get("Mode").getAsString(), "TV")) {
                        JsonElement var668 = json.getAsJsonObject("Guidance").get("Presentation");
                        if (!Intrinsics.areEqual(var668 != null ? var668.getAsString() : null, "TV")) {
                           String var159 = "Failed requirement.";
                           throw new IllegalArgumentException(var159.toString());
                        }
                     }

                     JsonElement var669 = var59.get("Retarder");
                     if (var669 != null) {
                        JsonElement raw = var669;
                        int $i$a$_let_AircraftArmamentRegistry$validate$10$1 = 0;
                        if (!raw.isJsonObject() || !Intrinsics.areEqual(var59.get("Mode").getAsString(), "DUMB")) {
                           String var284 = "Failed requirement.";
                           throw new IllegalArgumentException(var284.toString());
                        }

                        if (var59.has("Cluster") || var59.has("Penetrator")) {
                           String var283 = "Failed requirement.";
                           throw new IllegalArgumentException(var283.toString());
                        }

                        JsonElement var670 = var59.get("DragMultiplier");
                        if (!Intrinsics.areEqual(var670 != null ? var670.getAsDouble() : null, 0.0)) {
                           int $i$a$_require_AircraftArmamentRegistry$validate$10$1$1 = 0;
                           String var282 = "SI retarder cannot stack legacy horizontal drag";
                           throw new IllegalArgumentException(var282.toString());
                        }

                        AircraftBombRetarder.Companion var671 = AircraftBombRetarder.Companion;
                        JsonObject var722 = raw.getAsJsonObject();
                        Intrinsics.checkNotNullExpressionValue(var722, "getAsJsonObject(...)");
                        AircraftBombRetarder.Configuration retarder = var671.parse(var722);
                        if (!(Math.abs(retarder.getMassKg() - json.get("MassKg").getAsDouble()) <= 1.0E-6)) {
                           String var335 = "Failed requirement.";
                           throw new IllegalArgumentException(var335.toString());
                        }
                     } else {
                        Object var672 = null;
                     }

                     if (!var59.has("Retarder")) {
                        AircraftBombRetarder.Companion.resolveFromBomb(json, var59);
                     }

                     Pair[] var138 = new Pair[]{
                        TuplesKt.to("LiftToDrag", RangesKt.rangeTo(0.5, 20.0)),
                        TuplesKt.to("BestGlideSpeed", RangesKt.rangeTo(1.0, 40.0)),
                        TuplesKt.to("MaxG", RangesKt.rangeTo(0.5, 10.0))
                     };

                     for (Entry var139 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)MapsKt.mapOf(var138).entrySet()) {
                        String keyxx = (String)var139.getKey();
                        ClosedFloatingPointRange rangex = (ClosedFloatingPointRange)var139.getValue();
                        JsonElement var673 = bomb.get(keyxx);
                        if (var673 != null) {
                           JsonElement itxx = var673;
                           int $i$a$_let_AircraftArmamentRegistry$validate$10$2 = 0;
                           double var410 = itxx.getAsDouble();
                           if (Double.isInfinite(var410) || Double.isNaN(var410) || !rangex.contains(itxx.getAsDouble())) {
                              String var444 = "Failed requirement.";
                              throw new IllegalArgumentException(var444.toString());
                           }
                        } else {
                           Object var674 = null;
                        }
                     }

                     JsonObject var675 = bomb.getAsJsonObject("Penetrator");
                     if (var675 != null) {
                        JsonObject penetrator = var675;
                        int $i$a$_let_AircraftArmamentRegistry$validate$10$3 = 0;
                        Set var676 = penetrator.entrySet();
                        Intrinsics.checkNotNullExpressionValue(var676, "entrySet(...)");
                        Iterable $this$map$iv = var676;
                        int $i$f$map = 0;
                        var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                        int $i$f$mapTo = 0;

                        for (Object item$iv$iv : $this$map$iv) {
                           Entry var482 = (Entry)item$iv$iv;
                           int $i$a$_map_AircraftArmamentRegistry$validate$10$3$1 = 0;
                           destination$iv$iv.add((String)var482.getKey());
                        }

                        Set var677 = CollectionsKt.toSet((Iterable & List)destination$iv$iv);
                        String[] var286 = new String[]{"MaxDepthBlocks", "MaxBlockHardness", "FuzeDelayTicks"};
                        if (!Intrinsics.areEqual(var677, SetsKt.setOf(var286))) {
                           String var315 = "Failed requirement.";
                           throw new IllegalArgumentException(var315.toString());
                        }

                        int var287 = penetrator.get("MaxDepthBlocks").getAsBigDecimal().intValueExact();
                        if (1 <= var287 ? var287 >= 9 : true) {
                           String var314 = "Failed requirement.";
                           throw new IllegalArgumentException(var314.toString());
                        }

                        int var288 = penetrator.get("FuzeDelayTicks").getAsBigDecimal().intValueExact();
                        if (1 <= var288 ? var288 >= 21 : true) {
                           String var313 = "Failed requirement.";
                           throw new IllegalArgumentException(var313.toString());
                        }

                        double hardness = penetrator.get("MaxBlockHardness").getAsDouble();
                        if (Double.isInfinite(hardness) || Double.isNaN(hardness) || (0.1 <= hardness ? !(hardness <= 50.0) : true)) {
                           String var379 = "Failed requirement.";
                           throw new IllegalArgumentException(var379.toString());
                        }
                     } else {
                        Object var678 = null;
                     }

                     JsonObject cluster = bomb.getAsJsonObject("Cluster");
                     if (cluster != null) {
                        boolean var684 = false;
                        boolean var681 = false;
                        String var686 = null;
                        if (!Intrinsics.areEqual(bomb.get("Mode").getAsString(), "DUMB")) {
                           String var229 = "Failed requirement.";
                           throw new IllegalArgumentException(var229.toString());
                        }

                        label1921: {
                           JsonElement var679 = bomb.get("BlastRadius");
                           if (Intrinsics.areEqual(var679 != null ? var679.getAsDouble() : null, 0.0)) {
                              JsonElement var680 = bomb.get("BlastDamage");
                              if (Intrinsics.areEqual(var680 != null ? var680.getAsDouble() : null, 0.0)) {
                                 var681 = true;
                                 break label1921;
                              }
                           }

                           var681 = false;
                        }

                        if (!var681) {
                           String var228 = "Failed requirement.";
                           throw new IllegalArgumentException(var228.toString());
                        }

                        String[] var217 = new String[]{"Count", "ReleaseHeight", "SpreadSpeed", "BombletDamage", "BombletRadius", "LifetimeTicks"};
                        Set required = SetsKt.setOf(var217);
                        String[] var256 = new String[]{
                           "Mode", "BombletProfile", "SensorRadius", "SensorShots", "SensorProjectileProfile", "BombletTntEquivalentKg"
                        };
                        Set optional = SetsKt.setOf(var256);
                        Set var682 = cluster.entrySet();
                        Intrinsics.checkNotNullExpressionValue(var682, "entrySet(...)");
                        Iterable $this$map$iv = var682;
                        int $i$f$map = 0;
                        var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                        int $i$f$mapTo = 0;

                        for (Object item$iv$iv : $this$map$iv) {
                           Entry var483 = (Entry)item$iv$iv;
                           int $i$a$_map_AircraftArmamentRegistry$validate$10$keys$1 = 0;
                           destination$iv$iv.add((String)var483.getKey());
                        }

                        label1909: {
                           Set keys = CollectionsKt.toSet((Iterable & List)destination$iv$iv);
                           if (keys.containsAll(required)) {
                              $this$map$iv = keys;
                              $i$f$map = 0;
                              boolean var683;
                              if ($this$map$iv instanceof Collection && ((Collection)$this$map$iv).isEmpty()) {
                                 var683 = true;
                              } else {
                                 Iterator var337 = $this$map$iv.iterator();

                                 while (true) {
                                    if (!var337.hasNext()) {
                                       var683 = true;
                                       break;
                                    }

                                    destination$iv$iv = (Collection)var337.next();
                                    String itxx = (String)destination$iv$iv;
                                    int $i$a$_all_AircraftArmamentRegistry$validate$10$4 = 0;
                                    if (!required.contains(itxx) && !optional.contains(itxx)) {
                                       var683 = false;
                                       break;
                                    }
                                 }
                              }

                              if (var683) {
                                 var684 = true;
                                 break label1909;
                              }
                           }

                           var684 = false;
                        }

                        if (!var684) {
                           String var323 = "Failed requirement.";
                           throw new IllegalArgumentException(var323.toString());
                        }

                        label1887: {
                           JsonElement var685 = cluster.get("Mode");
                           if (var685 != null) {
                              var686 = var685.getAsString();
                              if (var686 != null) {
                                 break label1887;
                              }
                           }

                           var686 = "HE";
                        }

                        String mode = var686;
                        String[] var318 = new String[]{"HE", "HEAT", "SENSOR_FUZED"};
                        if (!SetsKt.setOf(var318).contains(mode)) {
                           String var348 = "Failed requirement.";
                           throw new IllegalArgumentException(var348.toString());
                        }

                        if (Intrinsics.areEqual(mode, "HEAT") != cluster.has("BombletProfile")) {
                           String var347 = "Failed requirement.";
                           throw new IllegalArgumentException(var347.toString());
                        }

                        if (Intrinsics.areEqual(mode, "SENSOR_FUZED") != cluster.has("SensorProjectileProfile")) {
                           String var346 = "Failed requirement.";
                           throw new IllegalArgumentException(var346.toString());
                        }

                        if (Intrinsics.areEqual(mode, "SENSOR_FUZED") != (cluster.has("SensorRadius") && cluster.has("SensorShots"))) {
                           String var345 = "Failed requirement.";
                           throw new IllegalArgumentException(var345.toString());
                        }

                        String[] var338 = new String[]{"BombletProfile", "SensorProjectileProfile"};

                        for (String keyxx : CollectionsKt.listOf(var338)) {
                           JsonElement var687 = cluster.get(keyxx);
                           if (var687 != null) {
                              JsonElement itxx = var687;
                              int $i$a$_let_AircraftArmamentRegistry$validate$10$5 = 0;
                              if (ResourceLocation.tryParse(itxx.getAsString()) == null) {
                                 String var484 = "Failed requirement.";
                                 throw new IllegalArgumentException(var484.toString());
                              }
                           } else {
                              Object var688 = null;
                           }
                        }

                        if (Intrinsics.areEqual(mode, "SENSOR_FUZED")) {
                           double sensorRadius = cluster.get("SensorRadius").getAsDouble();
                           if (Double.isInfinite(sensorRadius) || Double.isNaN(sensorRadius) || (2.0 <= sensorRadius ? !(sensorRadius <= 16.0) : true)) {
                              String var461 = "Failed requirement.";
                              throw new IllegalArgumentException(var461.toString());
                           }

                           int var382 = cluster.get("SensorShots").getAsBigDecimal().intValueExact();
                           if (1 <= var382 ? var382 >= 5 : true) {
                              String var460 = "Failed requirement.";
                              throw new IllegalArgumentException(var460.toString());
                           }
                        }

                        if (!Intrinsics.areEqual(mode, "HE") && cluster.get("BombletDamage").getAsDouble() != 0.0) {
                           String var344 = "Failed requirement.";
                           throw new IllegalArgumentException(var344.toString());
                        }

                        INSTANCE.requireTntEquivalent(cluster.get("BombletTntEquivalentKg"));
                        $i$f$map = cluster.get("Count").getAsBigDecimal().intValueExact();
                        if (1 <= $i$f$map ? $i$f$map >= 257 : true) {
                           String var343 = "Failed requirement.";
                           throw new IllegalArgumentException(var343.toString());
                        }

                        $i$f$map = cluster.get("LifetimeTicks").getAsBigDecimal().intValueExact();
                        if (20 <= $i$f$map ? $i$f$map >= 201 : true) {
                           String var342 = "Failed requirement.";
                           throw new IllegalArgumentException(var342.toString());
                        }

                        Pair[] var340 = new Pair[]{
                           TuplesKt.to("ReleaseHeight", RangesKt.rangeTo(2.0, 32.0)),
                           TuplesKt.to("SpreadSpeed", RangesKt.rangeTo(0.0, 1.0)),
                           TuplesKt.to("BombletDamage", RangesKt.rangeTo(0.0, 2000.0)),
                           TuplesKt.to("BombletRadius", RangesKt.rangeTo(0.1, 8.0))
                        };

                        for (Entry var341 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)MapsKt.mapOf(var340).entrySet()) {
                           String keyxxx = (String)var341.getKey();
                           ClosedFloatingPointRange rangex = (ClosedFloatingPointRange)var341.getValue();
                           double value = cluster.get(keyxxx).getAsDouble();
                           if (Double.isInfinite(value) || Double.isNaN(value) || !rangex.contains(value)) {
                              String var494 = "Failed requirement.";
                              throw new IllegalArgumentException(var494.toString());
                           }
                        }
                     }

                     Pair[] var219 = new Pair[]{
                        TuplesKt.to("Gravity", RangesKt.rangeTo(0.01, 1.0)),
                        TuplesKt.to("DragMultiplier", RangesKt.rangeTo(0.0, 20.0)),
                        TuplesKt.to("TurnDegreesPerTick", RangesKt.rangeTo(0.0, 15.0)),
                        TuplesKt.to("BlastRadius", cluster == null ? RangesKt.rangeTo(1.0, 64.0) : RangesKt.rangeTo(0.0, 0.0)),
                        TuplesKt.to("BlastDamage", cluster == null ? RangesKt.rangeTo(1.0, 5000.0) : RangesKt.rangeTo(0.0, 0.0))
                     };

                     for (Entry var220 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)MapsKt.mapOf(var219).entrySet()) {
                        String keyxxx = (String)var220.getKey();
                        ClosedFloatingPointRange rangex = (ClosedFloatingPointRange)var220.getValue();
                        JsonElement var689 = bomb.get(keyxxx);
                        if (var689 == null) {
                           throw new IllegalStateException(("Missing bomb " + keyxxx).toString());
                        }

                        double n = var689.getAsDouble();
                        if (Double.isInfinite(n) || Double.isNaN(n) || !rangex.contains(n)) {
                           String var459 = "Failed requirement.";
                           throw new IllegalArgumentException(var459.toString());
                        }
                     }
                  } else {
                     Object var665 = null;
                  }

                  JsonElement var60 = json.get("Capacity");
                  if (var60 != null) {
                     int $i$a$_let_AircraftArmamentRegistry$validate$11 = 0;
                     int var142 = var60.getAsInt();
                     if (1 <= var142 ? var142 >= 10001 : true) {
                        String var186 = "Failed requirement.";
                        throw new IllegalArgumentException(var186.toString());
                     }
                  } else {
                     Object var690 = null;
                  }

                  JsonElement var61 = json.get("MaxPerPylon");
                  if (var61 != null) {
                     int $i$a$_let_AircraftArmamentRegistry$validate$12 = 0;
                     int var143 = var61.getAsBigDecimal().intValueExact();
                     if (1 <= var143 ? var143 >= 13 : true) {
                        String var187 = "Failed requirement.";
                        throw new IllegalArgumentException(var187.toString());
                     }
                  } else {
                     Object var691 = null;
                  }

                  JsonElement var62 = json.get("FixedRackCount");
                  if (var62 != null) {
                     boolean var694 = false;
                     int $i$a$_let_AircraftArmamentRegistry$validate$13 = 0;
                     int copies = var62.getAsBigDecimal().intValueExact();
                     JsonElement var692 = json.get("Category");
                     String category = var692 != null ? var692.getAsString() : null;
                     JsonElement var693 = json.get("Capacity");
                     int cap = var693 != null ? var693.getAsInt() : 1;
                     if (!CollectionsKt.contains(AircraftPylonRacks.INSTANCE.getAUTHORED_FIXED_RACK_CATEGORIES(), category)
                        || cap != 1 && (!CollectionsKt.contains(AircraftPylonRacks.INSTANCE.getMULTI_ROUND_FIXED_RACK_CATEGORIES(), category) || cap < 1)) {
                        String var260 = "Failed requirement.";
                        throw new IllegalArgumentException(var260.toString());
                     }

                     label1758: {
                        if (2 <= copies ? copies < 13 : false) {
                           JsonElement var723 = json.get("MaxPerPylon");
                           if (copies <= (var723 != null ? var723.getAsInt() : 1)) {
                              var694 = true;
                              break label1758;
                           }
                        }

                        var694 = false;
                     }

                     if (!var694) {
                        String var259 = "Failed requirement.";
                        throw new IllegalArgumentException(var259.toString());
                     }
                  } else {
                     Object var695 = null;
                  }

                  JsonElement var63 = json.get("RackSpacing");
                  if (var63 != null) {
                     boolean var697 = false;
                     int $i$a$_let_AircraftArmamentRegistry$validate$14 = 0;
                     Vec3 var696 = INSTANCE.vector(var63);
                     if (var696 == null) {
                        String var146 = "Required value was null.";
                        throw new IllegalArgumentException(var146.toString());
                     }

                     label1747: {
                        Vec3 spacing = var696;
                        double var222 = spacing.x;
                        if (0.1 <= var222 ? var222 <= 4.0 : false) {
                           var222 = spacing.y;
                           if (0.0 <= var222 ? var222 <= 4.0 : false) {
                              var222 = spacing.z;
                              if (0.0 <= var222 ? var222 <= 8.0 : false) {
                                 var697 = true;
                                 break label1747;
                              }
                           }
                        }

                        var697 = false;
                     }

                     if (!var697) {
                        String var145 = "Failed requirement.";
                        throw new IllegalArgumentException(var145.toString());
                     }
                  } else {
                     Object var698 = null;
                  }

                  JsonElement var64 = json.get("RackColumns");
                  if (var64 != null) {
                     int $i$a$_let_AircraftArmamentRegistry$validate$15 = 0;
                     if (!json.has("FixedRackCount")) {
                        String var149 = "Failed requirement.";
                        throw new IllegalArgumentException(var149.toString());
                     }

                     int var190 = json.get("FixedRackCount").getAsInt();
                     int var147 = var64.getAsBigDecimal().intValueExact();
                     if (1 <= var147 ? var147 > var190 : true) {
                        String var148 = "Failed requirement.";
                        throw new IllegalArgumentException(var148.toString());
                     }
                  } else {
                     Object var699 = null;
                  }

                  JsonElement var65 = json.get("RackMassKg");
                  if (var65 != null) {
                     boolean var700 = false;
                     label1736: {
                        int $i$a$_let_AircraftArmamentRegistry$validate$16 = 0;
                        if (json.has("FixedRackCount")) {
                           double var150 = var65.getAsDouble();
                           if (!Double.isInfinite(var150) && !Double.isNaN(var150)) {
                              var150 = var65.getAsDouble();
                              if (0.0 <= var150 ? var150 <= 2000.0 : false) {
                                 var700 = true;
                                 break label1736;
                              }
                           }
                        }

                        var700 = false;
                     }

                     if (!var700) {
                        String var225 = "Failed requirement.";
                        throw new IllegalArgumentException(var225.toString());
                     }
                  } else {
                     Object var701 = null;
                  }

                  JsonElement var66 = json.get("Scale");
                  if (var66 != null) {
                     boolean var702 = false;
                     label1717: {
                        int $i$a$_let_AircraftArmamentRegistry$validate$17 = 0;
                        double var152 = var66.getAsDouble();
                        if (!Double.isInfinite(var152) && !Double.isNaN(var152)) {
                           var152 = var66.getAsDouble();
                           if (0.001 <= var152 ? var152 <= 32.0 : false) {
                              var702 = true;
                              break label1717;
                           }
                        }

                        var702 = false;
                     }

                     if (!var702) {
                        String var226 = "Failed requirement.";
                        throw new IllegalArgumentException(var226.toString());
                     }
                  } else {
                     Object var703 = null;
                  }

                  JsonElement var67 = json.get("OneSided");
                  if (var67 != null) {
                     boolean var705 = false;
                     label1709: {
                        int $i$a$_let_AircraftArmamentRegistry$validate$18 = 0;
                        if (var67.isJsonPrimitive() && var67.getAsJsonPrimitive().isBoolean()) {
                           Iterable var704 = ONE_SIDED_ALLOWED;
                           JsonElement var724 = json.get("Category");
                           if (CollectionsKt.contains(var704, var724 != null ? var724.getAsString() : null)) {
                              var705 = true;
                              break label1709;
                           }
                        }

                        var705 = false;
                     }

                     if (!var705) {
                        int $i$a$_require_AircraftArmamentRegistry$validate$18$1 = 0;
                        String var155 = "OneSided is a boolean on a sensor, ECM or visual-only store";
                        throw new IllegalArgumentException(var155.toString());
                     }
                  } else {
                     Object var706 = null;
                  }

                  AircraftStoreMountAnchor.INSTANCE.validate(json);
                  AircraftStoreAttachment.INSTANCE.validateStore(json);
                  AircraftStoreLaunchDirection.INSTANCE.validateStore(json);
                  AircraftTargetingPods.INSTANCE.validateStore(json);
                  AircraftElectronicSupport.INSTANCE.validateStore(json);
                  AircraftEcmPods.INSTANCE.validateStore(json);
                  AircraftExternalFuelTanks.validateStore(json);
                  AircraftAntiRadiation.validateStore(json);
                  AircraftGunTurrets.INSTANCE.validateStore(json);
                  JsonElement var68 = json.get("ModelForward");
                  if (var68 != null) {
                     int $i$a$_let_AircraftArmamentRegistry$validate$19 = 0;
                     if (!json.has("Model")
                        || !var68.isJsonPrimitive()
                        || !var68.getAsJsonPrimitive().isString()
                        || !AircraftStoreModelForward.INSTANCE.getValues().contains(var68.getAsString())) {
                        int $i$a$_require_AircraftArmamentRegistry$validate$19$1 = 0;
                        String var157 = "ModelForward must be -Z or +Z for a modeled store";
                        throw new IllegalArgumentException(var157.toString());
                     }
                  } else {
                     Object var707 = null;
                  }

                  JsonElement var69 = json.get("LaunchOffset");
                  if (var69 != null) {
                     int $i$a$_let_AircraftArmamentRegistry$validate$20 = 0;
                     Vec3 var708 = INSTANCE.vector(var69);
                     boolean var709;
                     if (var708 != null) {
                        double length = var708.length();
                        int $i$a$_let_AircraftArmamentRegistry$validate$20$1 = 0;
                        var709 = length <= 8.0;
                     } else {
                        var709 = false;
                     }

                     if (!var709) {
                        String var261 = "Failed requirement.";
                        throw new IllegalArgumentException(var261.toString());
                     }
                  } else {
                     Object var710 = null;
                  }
               }
            }
         } else {
            validate$names(json, "BuiltInWeapons");
            validate$names(json, "SuspendedWeapons");
            JsonElement var41 = json.get("AllowUniversalStores");
            if (var41 != null) {
               int $i$a$_let_AircraftArmamentRegistry$validate$21 = 0;
               if (!var41.isJsonPrimitive() || !var41.getAsJsonPrimitive().isBoolean()) {
                  String ids = "Failed requirement.";
                  throw new IllegalArgumentException(ids.toString());
               }
            } else {
               Object var546 = null;
            }

            AircraftHelmetSight.INSTANCE.validateSight(json);
            JsonElement var42 = json.get("MaxPayloadKg");
            if (var42 != null) {
               boolean var547 = false;
               label2626: {
                  int $i$a$_let_AircraftArmamentRegistry$validate$22 = 0;
                  double var116 = var42.getAsDouble();
                  if (!Double.isInfinite(var116) && !Double.isNaN(var116)) {
                     var116 = var42.getAsDouble();
                     if (0.0 <= var116 ? var116 <= 100000.0 : false) {
                        var547 = true;
                        break label2626;
                     }
                  }

                  var547 = false;
               }

               if (!var547) {
                  String allowedByMount = "Failed requirement.";
                  throw new IllegalArgumentException(allowedByMount.toString());
               }
            } else {
               Object var548 = null;
            }

            JsonElement var43 = json.get("MaxPylonMassKg");
            if (var43 != null) {
               boolean var549 = false;
               label2613: {
                  int $i$a$_let_AircraftArmamentRegistry$validate$23 = 0;
                  double var118 = var43.getAsDouble();
                  if (!Double.isInfinite(var118) && !Double.isNaN(var118)) {
                     var118 = var43.getAsDouble();
                     if (0.1 <= var118 ? var118 <= 100000.0 : false) {
                        var549 = true;
                        break label2613;
                     }
                  }

                  var549 = false;
               }

               if (!var549) {
                  String var191 = "Failed requirement.";
                  throw new IllegalArgumentException(var191.toString());
               }
            } else {
               Object var550 = null;
            }

            JsonElement var44 = json.get("MaxWeaponsPerPylon");
            if (var44 != null) {
               int $i$a$_let_AircraftArmamentRegistry$validate$24 = 0;
               int var120 = var44.getAsBigDecimal().intValueExact();
               if (1 <= var120 ? var120 >= 13 : true) {
                  String singleIds = "Failed requirement.";
                  throw new IllegalArgumentException(singleIds.toString());
               }
            } else {
               Object var551 = null;
            }

            JsonArray var71 = json.getAsJsonArray("Pairs");
            JsonArray var552 = var71;
            if (var71 == null) {
               var552 = new JsonArray();
            }

            JsonArray pairs = var552;
            JsonArray var79 = json.getAsJsonArray("Singles");
            JsonArray var553 = var79;
            if (var79 == null) {
               var553 = new JsonArray();
            }

            JsonArray singles = var553;
            if (pairs.size() + singles.size() > 32) {
               String var96 = "Failed requirement.";
               throw new IllegalArgumentException(var96.toString());
            } else {
               Iterable $this$none$iv = (Iterable)pairs;
               int $i$f$none = 0;
               boolean var554;
               if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                  var554 = true;
               } else {
                  Iterator var121 = $this$none$iv.iterator();

                  while (true) {
                     if (!var121.hasNext()) {
                        var554 = true;
                        break;
                     }

                     Object element$iv = var121.next();
                     JsonElement itxx = (JsonElement)element$iv;
                     int $i$a$_none_AircraftArmamentRegistry$validate$25 = 0;
                     if (itxx.getAsJsonObject().has("Position")) {
                        var554 = false;
                        break;
                     }
                  }
               }

               boolean var81 = var554;
               if (!var81) {
                  String var95 = "Failed requirement.";
                  throw new IllegalArgumentException(var95.toString());
               } else {
                  Iterable $this$all$iv = (Iterable)singles;
                  $i$f$none = 0;
                  if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                     var554 = true;
                  } else {
                     Iterator var122 = $this$all$iv.iterator();

                     while (true) {
                        if (!var122.hasNext()) {
                           var554 = true;
                           break;
                        }

                        Object element$iv = var122.next();
                        JsonElement itxx = (JsonElement)element$iv;
                        int $i$a$_all_AircraftArmamentRegistry$validate$26 = 0;
                        if (!itxx.getAsJsonObject().has("Position")) {
                           var554 = false;
                           break;
                        }
                     }
                  }

                  boolean var83 = var554;
                  if (!var83) {
                     String var94 = "Failed requirement.";
                     throw new IllegalArgumentException(var94.toString());
                  } else {
                     Map sharedAdapters = AircraftStoreAttachment.INSTANCE.sharedAdapters(json);
                     Map sharedPylons = AircraftStoreAttachment.INSTANCE.sharedPylonAdapters(json);
                     Set ids = new LinkedHashSet();

                     for (JsonObject pair : this.mounts(json)) {
                        Object allowed = null;
                        String id = pair.get("Id").getAsString();
                        Intrinsics.checkNotNull(id);
                        CharSequence $i$f$associate = id;
                        Regex pod = new Regex("[a-zA-Z0-9_.-]{1,48}");
                        boolean var262 = pod.matches($i$f$associate) && ids.add(id);
                        if (!var262) {
                           String var302 = "Failed requirement.";
                           throw new IllegalArgumentException(var302.toString());
                        }

                        label2401: {
                           JsonElement var263 = pair.get("Name");
                           if (var263 != null) {
                              String var294 = var263.getAsString();
                              if (var294 != null) {
                                 var554 = !StringsKt.isBlank(var294);
                                 break label2401;
                              }
                           }

                           var554 = false;
                        }

                        boolean var264 = var554 && pair.get("Name").getAsString().length() <= 64;
                        if (!var264) {
                           String var301 = "Failed requirement.";
                           throw new IllegalArgumentException(var301.toString());
                        }

                        this.mountPositions(pair);
                        AircraftMountSweep.Companion.decode(pair, this.mountPositions(pair).size());
                        AircraftStoreAttachment.INSTANCE.validateMount(pair, sharedAdapters, sharedPylons);
                        JsonElement var265 = pair.get("Internal");
                        if (var265 == null) {
                           Object var559 = null;
                        } else {
                           int $i$a$_let_AircraftArmamentRegistry$validate$27 = 0;
                           if (!var265.isJsonPrimitive() || !var265.getAsJsonPrimitive().isBoolean() || !pair.has("Position")) {
                              String var384 = "Failed requirement.";
                              throw new IllegalArgumentException(var384.toString());
                           }

                           if (var265.getAsBoolean()) {
                              JsonElement var557 = pair.get("MaxPylonMassKg");
                              if (var557 == null) {
                                 var554 = false;
                              } else {
                                 double var16 = var557.getAsDouble();
                                 var554 = !Double.isInfinite(var16) && !Double.isNaN(var16);
                              }

                              if (!var554) {
                                 String itxx = "Failed requirement.";
                                 throw new IllegalArgumentException(itxx.toString());
                              }
                           }
                        }

                        JsonElement var266 = pair.get("OneSidedPosition");
                        if (var266 == null) {
                           Object var561 = null;
                        } else {
                           label2439: {
                              int $i$a$_let_AircraftArmamentRegistry$validate$28 = 0;
                              if (pair.has("Left") && var266.isJsonPrimitive() && var266.getAsJsonPrimitive().isString()) {
                                 String[] var385 = new String[]{"Left", "Right"};
                                 if (SetsKt.setOf(var385).contains(var266.getAsString())) {
                                    var554 = true;
                                    break label2439;
                                 }
                              }

                              var554 = false;
                           }

                           if (!var554) {
                              int $i$a$_require_AircraftArmamentRegistry$validate$28$1 = 0;
                              String var412 = "OneSidedPosition is Left or Right on a paired mount";
                              throw new IllegalArgumentException(var412.toString());
                           }
                        }

                        JsonElement var267 = pair.get("Mirror");
                        if (var267 == null) {
                           Object var564 = null;
                        } else {
                           label2452: {
                              int $i$a$_let_AircraftArmamentRegistry$validate$29 = 0;
                              if (pair.has("Position")) {
                                 JsonElement var562 = pair.get("Internal");
                                 if ((var562 != null ? !var562.getAsBoolean() : true)
                                    && var267.isJsonPrimitive()
                                    && var267.getAsJsonPrimitive().isString()
                                    && !Intrinsics.areEqual(var267.getAsString(), id)) {
                                    var554 = true;
                                    break label2452;
                                 }
                              }

                              var554 = false;
                           }

                           if (!var554) {
                              int $i$a$_require_AircraftArmamentRegistry$validate$29$1 = 0;
                              String var387 = "Mirror names another external single mount";
                              throw new IllegalArgumentException(var387.toString());
                           }
                        }

                        JsonElement var268 = pair.get("RequiresRetractedGear");
                        if (var268 == null) {
                           Object var565 = null;
                        } else {
                           int $i$a$_let_AircraftArmamentRegistry$validate$30 = 0;
                           if (!var268.isJsonPrimitive() || !var268.getAsJsonPrimitive().isBoolean()) {
                              int $i$a$_require_AircraftArmamentRegistry$validate$30$1 = 0;
                              String var389 = "RequiresRetractedGear must be true or false";
                              throw new IllegalArgumentException(var389.toString());
                           }
                        }

                        JsonElement var269 = pair.get("QuantitySelectable");
                        if (var269 == null) {
                           Object var568 = null;
                        } else {
                           int $i$a$_let_AircraftArmamentRegistry$validate$31 = 0;
                           if (!var269.isJsonPrimitive() || !var269.getAsJsonPrimitive().isBoolean()) {
                              String var391 = "Failed requirement.";
                              throw new IllegalArgumentException(var391.toString());
                           }

                           label2471: {
                              if (var269.getAsBoolean()) {
                                 JsonElement var566 = pair.get("Internal");
                                 if (var566 != null ? !var566.getAsBoolean() : true) {
                                    var554 = false;
                                    break label2471;
                                 }
                              }

                              var554 = true;
                           }

                           if (!var554) {
                              String var390 = "Failed requirement.";
                              throw new IllegalArgumentException(var390.toString());
                           }
                        }

                        JsonElement var270 = pair.get("MaxWeaponsPerPylon");
                        if (var270 != null) {
                           int $i$a$_let_AircraftArmamentRegistry$validate$32 = 0;
                           int var392 = var270.getAsBigDecimal().intValueExact();
                           if (1 <= var392 ? var392 >= 13 : true) {
                              String var413 = "Failed requirement.";
                              throw new IllegalArgumentException(var413.toString());
                           }
                        } else {
                           Object var569 = null;
                        }

                        JsonElement var271 = pair.get("MaxPylonMassKg");
                        if (var271 == null) {
                           Object var571 = null;
                        } else {
                           label2488: {
                              int $i$a$_let_AircraftArmamentRegistry$validate$33 = 0;
                              double var393 = var271.getAsDouble();
                              if (!Double.isInfinite(var393) && !Double.isNaN(var393)) {
                                 var393 = var271.getAsDouble();
                                 if (0.1 <= var393 ? var393 <= 100000.0 : false) {
                                    var554 = true;
                                    break label2488;
                                 }
                              }

                              var554 = false;
                           }

                           if (!var554) {
                              String n = "Failed requirement.";
                              throw new IllegalArgumentException(n.toString());
                           }
                        }

                        JsonArray var295 = pair.getAsJsonArray("AllowedStores");
                        JsonArray var572 = var295;
                        if (var295 == null) {
                           var572 = new JsonArray();
                        }

                        label2516: {
                           allowed = var572;
                           if (allowed.size() <= 256) {
                              Iterable $this$all$ivx = (Iterable)allowed;
                              int $i$f$all = 0;
                              if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                                 var554 = true;
                              } else {
                                 Iterator var358 = $this$all$ivx.iterator();

                                 while (true) {
                                    if (!var358.hasNext()) {
                                       var554 = true;
                                       break;
                                    }

                                    Object element$iv = var358.next();
                                    JsonElement itxx = (JsonElement)element$iv;
                                    int $i$a$_all_AircraftArmamentRegistry$validate$34 = 0;
                                    if (itxx.getAsString().length() > 128 || ResourceLocation.tryParse(itxx.getAsString()) == null) {
                                       var554 = false;
                                       break;
                                    }
                                 }
                              }

                              if (var554) {
                                 var554 = true;
                                 break label2516;
                              }
                           }

                           var554 = false;
                        }

                        boolean var297 = var554;
                        if (!var297) {
                           String var324 = "Failed requirement.";
                           throw new IllegalArgumentException(var324.toString());
                        }

                        JsonElement var298 = pair.get("WeaponId");
                        if (var298 != null) {
                           int $i$a$_let_AircraftArmamentRegistry$validate$35 = 0;
                           int var415 = var298.getAsString().length();
                           if (1 <= var415 ? var415 >= 129 : true) {
                              String var429 = "Failed requirement.";
                              throw new IllegalArgumentException(var429.toString());
                           }
                        } else {
                           Object var575 = null;
                        }

                        JsonElement var299 = pair.get("WeaponChannel");
                        if (var299 != null) {
                           int $i$a$_let_AircraftArmamentRegistry$validate$36 = 0;
                           String var576 = var299.getAsString();
                           JsonElement var10001 = pair.get("WeaponId");
                           if (!Intrinsics.areEqual(var576, var10001 != null ? var10001.getAsString() : null)) {
                              String var416 = "Failed requirement.";
                              throw new IllegalArgumentException(var416.toString());
                           }
                        } else {
                           Object var577 = null;
                        }

                        JsonObject var300 = pair.getAsJsonObject("NativeWeaponIds");
                        if (var300 != null) {
                           int $i$a$_let_AircraftArmamentRegistry$validate$37 = 0;
                           if (var300.size() > 256) {
                              String var418 = "Failed requirement.";
                              throw new IllegalArgumentException(var418.toString());
                           }

                           for (Entry var417 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)var300.entrySet()) {
                              Intrinsics.checkNotNull(var417);
                              String storeId = (String)var417.getKey();
                              JsonElement weapon = (JsonElement)var417.getValue();
                              List var579;
                              if (!weapon.isJsonArray()) {
                                 var579 = CollectionsKt.listOf(weapon.getAsString());
                              } else {
                                 JsonArray var578 = weapon.getAsJsonArray();
                                 Intrinsics.checkNotNullExpressionValue(var578, "getAsJsonArray(...)");
                                 Iterable $this$map$iv = (Iterable)var578;
                                 int $i$f$map = 0;
                                 var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                                 int $i$f$mapTo = 0;

                                 for (Object item$iv$iv : $this$map$iv) {
                                    JsonElement element$iv = (JsonElement)item$iv$iv;
                                    int $i$a$_map_AircraftArmamentRegistry$validate$37$names$1 = 0;
                                    destination$iv$iv.add(element$iv.getAsString());
                                 }

                                 var579 = (List)destination$iv$iv;
                              }

                              List names = var579;
                              Iterable $this$any$iv = (Iterable)allowed;
                              int $i$f$any = 0;
                              if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                                 var554 = false;
                              } else {
                                 Iterator itxx = $this$any$iv.iterator();

                                 while (true) {
                                    if (!itxx.hasNext()) {
                                       var554 = false;
                                       break;
                                    }

                                    Object element$iv = itxx.next();
                                    JsonElement itxxx = (JsonElement)element$iv;
                                    int $i$a$_any_AircraftArmamentRegistry$validate$37$1 = 0;
                                    if (Intrinsics.areEqual(itxxx.getAsString(), storeId)) {
                                       var554 = true;
                                       break;
                                    }
                                 }
                              }

                              label2549: {
                                 if (var554) {
                                    int var475 = names.size();
                                    if ((1 <= var475 ? var475 < 33 : false) && CollectionsKt.distinct(names).size() == names.size()) {
                                       var554 = true;
                                       break label2549;
                                    }
                                 }

                                 var554 = false;
                              }

                              if (!var554) {
                                 String var487 = "Failed requirement.";
                                 throw new IllegalArgumentException(var487.toString());
                              }

                              for (String name : names) {
                                 int var495 = name.length();
                                 if (1 <= var495 ? var495 >= 129 : true) {
                                    String var506 = "Failed requirement.";
                                    throw new IllegalArgumentException(var506.toString());
                                 }

                                 JsonArray var582 = json.getAsJsonArray("SuspendedWeapons");
                                 if (var582 == null) {
                                    var554 = false;
                                 } else {
                                    Iterable $this$any$ivx = (Iterable)var582;
                                    int $i$f$anyx = 0;
                                    if ($this$any$ivx instanceof Collection && ((Collection)$this$any$ivx).isEmpty()) {
                                       var554 = false;
                                    } else {
                                       Iterator var519 = $this$any$ivx.iterator();

                                       while (true) {
                                          if (!var519.hasNext()) {
                                             var554 = false;
                                             break;
                                          }

                                          Object element$iv = var519.next();
                                          JsonElement itxx = (JsonElement)element$iv;
                                          int $i$a$_any_AircraftArmamentRegistry$validate$37$2 = 0;
                                          if (Intrinsics.areEqual(itxx.getAsString(), name)) {
                                             var554 = true;
                                             break;
                                          }
                                       }
                                    }

                                    var554 = var554;
                                 }

                                 if (!var554) {
                                    String var505 = "Failed requirement.";
                                    throw new IllegalArgumentException(var505.toString());
                                 }
                              }
                           }
                        } else {
                           Object var585 = null;
                        }
                     }

                     for (JsonObject mount : this.mounts(json)) {
                        JsonArray var238 = mount.getAsJsonArray("ExclusiveWith");
                        if (var238 == null) {
                           Object var588 = null;
                        } else {
                           label2385: {
                              int $i$a$_let_AircraftArmamentRegistry$validate$38 = 0;
                              if (var238.size() <= 31) {
                                 Iterable $this$map$iv = (Iterable)var238;
                                 int $i$f$map = 0;
                                 var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                                 int $i$f$mapTo = 0;

                                 for (Object item$iv$iv : $this$map$iv) {
                                    JsonElement var488 = (JsonElement)item$iv$iv;
                                    int $i$a$_map_AircraftArmamentRegistry$validate$38$1 = 0;
                                    destination$iv$iv.add(var488.getAsString());
                                 }

                                 if (CollectionsKt.distinct((Iterable & List)destination$iv$iv).size() == var238.size()) {
                                    var554 = true;
                                    break label2385;
                                 }
                              }

                              var554 = false;
                           }

                           if (!var554) {
                              String var402 = "Failed requirement.";
                              throw new IllegalArgumentException(var402.toString());
                           }

                           Iterable $this$all$ivxx = (Iterable)var238;
                           int $i$f$allx = 0;
                           if ($this$all$ivxx instanceof Collection && ((Collection)$this$all$ivxx).isEmpty()) {
                              var554 = true;
                           } else {
                              Iterator var419 = $this$all$ivxx.iterator();

                              while (true) {
                                 if (!var419.hasNext()) {
                                    var554 = true;
                                    break;
                                 }

                                 Object element$iv = var419.next();
                                 JsonElement itxx = (JsonElement)element$iv;
                                 int $i$a$_all_AircraftArmamentRegistry$validate$38$2 = 0;
                                 if (!ids.contains(itxx.getAsString()) || Intrinsics.areEqual(itxx.getAsString(), mount.get("Id").getAsString())) {
                                    var554 = false;
                                    break;
                                 }
                              }
                           }

                           if (!var554) {
                              String var401 = "Failed requirement.";
                              throw new IllegalArgumentException(var401.toString());
                           }
                        }
                     }

                     Iterable $this$filter$iv = this.mounts(json);
                     int $i$f$filter = 0;
                     var destination$iv$iv = new ArrayList();
                     int $i$f$filterTo = 0;

                     for (Object element$iv$iv : $this$filter$iv) {
                        JsonObject itxx = (JsonObject)element$iv$iv;
                        int $i$a$_filter_AircraftArmamentRegistry$validate$singleIds$1 = 0;
                        if (itxx.has("Position")) {
                           destination$iv$iv.add(element$iv$iv);
                        }
                     }

                     $this$filter$iv = (Iterable & List)destination$iv$iv;
                     $i$f$filter = 0;
                     destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
                     $i$f$filterTo = 0;

                     for (Object item$iv$iv : $this$filter$iv) {
                        JsonObject var421 = (JsonObject)item$iv$iv;
                        int $i$a$_map_AircraftArmamentRegistry$validate$singleIds$2 = 0;
                        String var37 = var421.get("Id").getAsString();
                        destination$iv$iv.add(var37);
                     }

                     Set singleIds = CollectionsKt.toSet((Iterable & List)destination$iv$iv);

                     for (JsonObject mountx : this.mounts(json)) {
                        JsonElement var273 = mountx.get("Mirror");
                        if (var273 != null) {
                           int $i$a$_let_AircraftArmamentRegistry$validate$39 = 0;
                           if (!singleIds.contains(var273.getAsString())) {
                              int $i$a$_require_AircraftArmamentRegistry$validate$39$1 = 0;
                              String var406 = "Mirror names an unknown single mount";
                              throw new IllegalArgumentException(var406.toString());
                           }
                        } else {
                           Object var589 = null;
                        }
                     }

                     this.loadoutRules(json);
                     Iterable $this$associate$iv = this.mounts(json);
                     int $i$f$associatex = 0;
                     int capacity$iv = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault($this$associate$iv, 10)), 16);
                     Map destination$iv$ivx = new LinkedHashMap(capacity$iv);
                     int $i$f$associateTo = 0;

                     for (Object element$iv$ivx : $this$associate$iv) {
                        JsonObject mountxx = (JsonObject)element$iv$ivx;
                        int $i$a$_associate_AircraftArmamentRegistry$validate$allowedByMount$1 = 0;
                        String var590 = mountxx.get("Id").getAsString();
                        JsonArray var711 = mountxx.getAsJsonArray("AllowedStores");
                        if (var711 == null) {
                           var711 = new JsonArray();
                        }

                        Iterable var489 = (Iterable)var711;
                        String var496 = var590;
                        int $i$f$map = 0;
                        var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var489, 10));
                        int $i$f$mapTo = 0;

                        for (Object item$iv$iv : var489) {
                           JsonElement var539 = (JsonElement)item$iv$iv;
                           int $i$a$_map_AircraftArmamentRegistry$validate$allowedByMount$1$1 = 0;
                           destination$iv$ivxx.add(var539.getAsString());
                        }

                        Pair var465 = TuplesKt.to(var496, CollectionsKt.toSet((Iterable & List)destination$iv$ivxx));
                        destination$iv$ivx.put(var465.getFirst(), var465.getSecond());
                     }

                     Map allowedByMount = destination$iv$ivx;
                     JsonObject var243 = json.getAsJsonObject("LoadoutRules");
                     if (var243 != null) {
                        JsonObject rules = var243;
                        $i$f$filterTo = 0;
                        Pair[] var365 = new Pair[]{TuplesKt.to("Requires", "AllOf"), TuplesKt.to("Excludes", "With")};

                        for (Pair var366 : CollectionsKt.listOf(var365)) {
                           String keyxxxx = (String)var366.component1();
                           String targets = (String)var366.component2();
                           JsonArray var591 = rules.getAsJsonArray(keyxxxx);
                           if (var591 == null) {
                              var591 = new JsonArray();
                           }

                           Iterator var592 = var591.iterator();
                           Intrinsics.checkNotNullExpressionValue(var592, "iterator(...)");
                           Iterator var450 = var592;

                           while (var450.hasNext()) {
                              JsonElement entry = (JsonElement)var450.next();
                              JsonObject rule = entry.getAsJsonObject();
                              Collection var593 = CollectionsKt.listOf(rule.getAsJsonObject("When"));
                              JsonArray var712 = rule.getAsJsonArray(targets);
                              Intrinsics.checkNotNullExpressionValue(var712, "getAsJsonArray(...)");
                              Iterable var490 = (Iterable)var712;
                              Collection var497 = var593;
                              int $i$f$map = 0;
                              var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var490, 10));
                              int $i$f$mapTo = 0;

                              for (Object item$iv$iv : var490) {
                                 JsonElement var540 = (JsonElement)item$iv$iv;
                                 int $i$a$_map_AircraftArmamentRegistry$validate$40$conditions$1 = 0;
                                 destination$iv$ivxx.add(var540.getAsJsonObject());
                              }

                              for (JsonObject condition : CollectionsKt.plus(var497, (Iterable & List)destination$iv$ivxx)) {
                                 JsonArray var594 = condition.getAsJsonArray("Stores");
                                 Intrinsics.checkNotNullExpressionValue(var594, "getAsJsonArray(...)");
                                 Iterable $this$all$ivxxx = (Iterable)var594;
                                 int $i$f$allxx = 0;
                                 if ($this$all$ivxxx instanceof Collection && ((Collection)$this$all$ivxxx).isEmpty()) {
                                    var554 = true;
                                 } else {
                                    Iterator var528 = $this$all$ivxxx.iterator();

                                    while (true) {
                                       if (!var528.hasNext()) {
                                          var554 = true;
                                          break;
                                       }

                                       Object element$iv = var528.next();
                                       JsonElement itxx = (JsonElement)element$iv;
                                       int $i$a$_all_AircraftArmamentRegistry$validate$40$1 = 0;
                                       if (!((Set)MapsKt.getValue(allowedByMount, condition.get("Mount").getAsString())).contains(itxx.getAsString())) {
                                          var554 = false;
                                          break;
                                       }
                                    }
                                 }

                                 if (!var554) {
                                    int $i$a$_require_AircraftArmamentRegistry$validate$40$2 = 0;
                                    String var524 = "Loadout rule references a store not allowed at its station.";
                                    throw new IllegalArgumentException(var524.toString());
                                 }
                              }
                           }
                        }
                     } else {
                        Object var596 = null;
                     }

                     JsonObject var244 = json.getAsJsonObject("Radar");
                     if (var244 != null) {
                        $i$f$filterTo = 0;
                        JsonElement var597 = var244.get("Enabled");
                        if ((var597 != null ? !var597.isJsonPrimitive() : true) || !var244.get("Enabled").getAsJsonPrimitive().isBoolean()) {
                           String var367 = "Failed requirement.";
                           throw new IllegalArgumentException(var367.toString());
                        }

                        JsonElement var598 = var244.get("Range");
                        if (var598 != null) {
                           JsonElement itxx = var598;
                           int $i$a$_let_AircraftArmamentRegistry$validate$41$1 = 0;
                           double n = itxx.getAsDouble();
                           if (Double.isInfinite(n) || Double.isNaN(n) || n != Math.floor(n) || (16.0 <= n ? !(n <= 5000.0) : true)) {
                              String var492 = "Failed requirement.";
                              throw new IllegalArgumentException(var492.toString());
                           }
                        } else {
                           Object var599 = null;
                        }
                     } else {
                        Object var600 = null;
                     }

                     JsonObject var245 = json.getAsJsonObject("Pod");
                     if (var245 != null) {
                        $i$f$filterTo = 0;
                        Vec3 var601 = INSTANCE.vector(var245.get("Position"));
                        if (var601 != null) {
                           double itxx = var601.length();
                           int $i$a$_let_AircraftArmamentRegistry$validate$42$1 = 0;
                           var554 = itxx <= 128.0;
                        } else {
                           var554 = false;
                        }

                        if (!var554) {
                           String var442 = "Failed requirement.";
                           throw new IllegalArgumentException(var442.toString());
                        }

                        label2264: {
                           JsonElement var603 = var245.get("Source");
                           if (var603 != null) {
                              String var604 = var603.getAsString();
                              if (var604 != null) {
                                 var554 = !StringsKt.isBlank(var604);
                                 break label2264;
                              }
                           }

                           var554 = false;
                        }

                        if (!var554) {
                           String var441 = "Failed requirement.";
                           throw new IllegalArgumentException(var441.toString());
                        }

                        double var451 = var245.get("YawLimit").getAsDouble();
                        if (0.0 <= var451 ? !(var451 <= 180.0) : true) {
                           String var440 = "Failed requirement.";
                           throw new IllegalArgumentException(var440.toString());
                        }

                        var451 = var245.get("PitchMin").getAsDouble();
                        if (-90.0 <= var451 ? !(var451 <= 90.0) : true) {
                           String var439 = "Failed requirement.";
                           throw new IllegalArgumentException(var439.toString());
                        }

                        var451 = var245.get("PitchMin").getAsDouble();
                        double var480 = var245.get("PitchMax").getAsDouble();
                        if (var451 <= var480 ? !(var480 <= 90.0) : true) {
                           String var438 = "Failed requirement.";
                           throw new IllegalArgumentException(var438.toString());
                        }

                        JsonElement var606 = var245.get("MaxZoom");
                        if (var606 == null) {
                           Object var608 = null;
                        } else {
                           label2243: {
                              JsonElement itxx = var606;
                              int $i$a$_let_AircraftArmamentRegistry$validate$42$2 = 0;
                              double var369 = itxx.getAsDouble();
                              if (!Double.isInfinite(var369) && !Double.isNaN(var369)) {
                                 double var370 = itxx.getAsDouble();
                                 if (1.0 <= var370 ? var370 <= 24.0 : false) {
                                    var554 = true;
                                    break label2243;
                                 }
                              }

                              var554 = false;
                           }

                           if (!var554) {
                              String var426 = "Failed requirement.";
                              throw new IllegalArgumentException(var426.toString());
                           }
                        }

                        JsonElement var609 = var245.get("Range");
                        if (var609 != null) {
                           label2229: {
                              JsonElement itxx = var609;
                              int $i$a$_let_AircraftArmamentRegistry$validate$42$3 = 0;
                              double var371 = itxx.getAsDouble();
                              if (!Double.isInfinite(var371) && !Double.isNaN(var371)) {
                                 double var372 = itxx.getAsDouble();
                                 if (1.0 <= var372 ? var372 <= 8192.0 : false) {
                                    var554 = true;
                                    break label2229;
                                 }
                              }

                              var554 = false;
                           }

                           if (!var554) {
                              String var427 = "Failed requirement.";
                              throw new IllegalArgumentException(var427.toString());
                           }
                        } else {
                           Object var611 = null;
                        }
                     } else {
                        Object var612 = null;
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public final void reload(@NotNull AddReloadListenerEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.addListener((PreparableReloadListener)(new AircraftArmamentRegistry.Listener(true)));
      event.addListener((PreparableReloadListener)(new AircraftArmamentRegistry.Listener(false)));
   }

   private static final Unit installDiagnosticFixture$lambda$12(Map $oldAircraft, Map $oldStores) {
      Intrinsics.checkNotNullParameter($oldAircraft, "$oldAircraft");
      Intrinsics.checkNotNullParameter($oldStores, "$oldStores");
      aircraft = $oldAircraft;
      stores = $oldStores;
      int var2 = revision++;
      return Unit.INSTANCE;
   }

   private static final void validate$names(JsonObject $json, String key) {
      boolean var12 = false;
      JsonArray var10000 = $json.getAsJsonArray(key);
      if (var10000 == null) {
         var10000 = new JsonArray();
      }

      label47: {
         JsonArray a = var10000;
         if (a.size() <= 64) {
            Iterable $this$all$iv = (Iterable)a;
            int $i$f$all = 0;
            boolean var11;
            if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
               var11 = true;
            } else {
               label54: {
                  for (Object element$iv : $this$all$iv) {
                     JsonElement it = (JsonElement)element$iv;
                     int $i$a$_all_AircraftArmamentRegistry$validate$names$1 = 0;
                     int var9 = it.getAsString().length();
                     if (1 <= var9 ? var9 >= 129 : true) {
                        var11 = false;
                        break label54;
                     }
                  }

                  var11 = true;
               }
            }

            if (var11) {
               var12 = true;
               break label47;
            }
         }

         var12 = false;
      }

      if (!var12) {
         String var10 = "Failed requirement.";
         throw new IllegalArgumentException(var10.toString());
      }
   }

   static {
      String[] var0 = new String[]{
         "COMMAND_GUIDED",
         "LASER_GUIDED",
         "GUN_POD",
         "BOMB",
         "AIR_TO_AIR",
         "AIR_TO_GROUND",
         "ANTI_RADIATION",
         "CRUISE",
         "ROCKET_POD",
         "MISSILE_LAUNCHER",
         "VISUAL_ONLY",
         "TARGETING_POD",
         "ELECTRONIC_SUPPORT",
         "ECM_POD",
         "FUEL_TANK",
         "GUN_TURRET"
      };
      categories = SetsKt.setOf(var0);
      var0 = new String[]{"TARGETING_POD", "ELECTRONIC_SUPPORT"};
      ONE_SIDED_DEFAULT = SetsKt.setOf(var0);
      Set var10000 = ONE_SIDED_DEFAULT;
      var0 = new String[]{"ECM_POD", "VISUAL_ONLY"};
      ONE_SIDED_ALLOWED = SetsKt.plus(var10000, SetsKt.setOf(var0));
   }

         private static final class Listener extends SimpleJsonResourceReloadListener {
      private final boolean isStore;

      public Listener(boolean isStore) {
         super(new Gson(), isStore ? "sbw/aircraft_stores" : "sbw/aircraft_armaments");
         this.isStore = isStore;
      }

      protected void apply(@NotNull Map<ResourceLocation, ? extends JsonElement> input, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler) {
         Intrinsics.checkNotNullParameter(input, "input");
         Intrinsics.checkNotNullParameter(resources, "resources");
         Intrinsics.checkNotNullParameter(profiler, "profiler");
         LinkedHashMap loaded = new LinkedHashMap();

         for (Entry var6 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)input.entrySet()) {
            ResourceLocation id = (ResourceLocation)var6.getKey();
            JsonElement value = (JsonElement)var6.getValue();

            try {
               JsonObject obj = value.getAsJsonObject();
               AircraftArmamentRegistry var10000 = AircraftArmamentRegistry.INSTANCE;
               Intrinsics.checkNotNull(obj);
               var10000.validate(obj, this.isStore);
               if (this.isStore) {
                  loaded.put(id, obj.deepCopy());
               } else {
                  Map shared = AircraftStoreAttachment.INSTANCE.sharedAdapters(obj);
                  var10000 = AircraftArmamentRegistry.INSTANCE;
                  Map resolved = AircraftArmamentRegistry.INSTANCE.getStores();
                  AircraftArmamentRegistry var32 = var10000;
                  int $i$f$mapKeys = 0;
                  Map destination$iv$iv = new LinkedHashMap(MapsKt.mapCapacity(resolved.size()));
                  int $i$f$mapKeysTo = 0;
                  Iterable $this$associateByTo$iv$iv$iv = resolved.entrySet();
                  int $i$f$associateByTo = 0;

                  for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
                     Entry list$iv$iv = (Entry)element$iv$iv$iv;
                     int $i$a$_mapKeys_AircraftArmamentRegistry$Listener$apply$1 = 0;
                     String var72 = ((ResourceLocation)list$iv$iv.getKey()).toString();
                     Intrinsics.checkNotNullExpressionValue(var72, "toString(...)");
                     Entry $this$map$iv = (Entry)element$iv$iv$iv;
                     String $i$f$map = var72;
                     int $i$a$_associateByTo_MapsKt__MapsKt$mapKeysTo$1$iv$iv = 0;
                     list$iv$iv = (Entry)$this$map$iv.getValue();
                     destination$iv$iv.put($i$f$map, list$iv$iv);
                  }

                  var32.validateNativePayloadBindings$superbwarfare(obj, destination$iv$iv);
                  AircraftGunTurrets.INSTANCE.validateArmament(obj, AircraftArmamentRegistry.Listener::apply$lambda$1);

                  for (JsonObject mount : AircraftArmamentRegistry.INSTANCE.mounts(obj)) {
                     for (Entry var43 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)AircraftStoreAttachment.INSTANCE.mountAdapters(mount, shared).entrySet()) {
                        String storeId = (String)var43.getKey();
                        AircraftStoreAttachment.RackAdapter adapter = (AircraftStoreAttachment.RackAdapter)var43.getValue();
                        Object var73 = AircraftArmamentRegistry.INSTANCE.getStores().get(new ResourceLocation(storeId));
                        if (var73 == null) {
                           int $i$a$_requireNotNull_AircraftArmamentRegistry$Listener$apply$store$1 = 0;
                           String var61 = "Rack adapter store is missing: " + storeId;
                           throw new IllegalArgumentException(var61.toString());
                        }

                        JsonObject store = (JsonObject)var73;
                        int var74 = adapter.getStations().size();
                        JsonElement var10001 = store.get("FixedRackCount");
                        if (var74 != (var10001 != null ? var10001.getAsInt() : 1)) {
                           int $i$a$_require_AircraftArmamentRegistry$Listener$apply$3 = 0;
                           String var59 = "Rack adapter station count does not match " + storeId + ".";
                           throw new IllegalArgumentException(var59.toString());
                        }
                     }
                  }

                  JsonObject resolvedx = AircraftStoreAttachment.INSTANCE.resolveSharedAdapters(obj);
                  Iterable $this$flatMap$iv = AircraftArmamentRegistry.INSTANCE.mounts(resolvedx);
                  int $i$f$flatMap = 0;
                  $this$associateByTo$iv$iv$iv = new ArrayList();
                  $i$f$associateByTo = 0;

                  for (Object element$iv$iv : $this$flatMap$iv) {
                     JsonObject mount = (JsonObject)element$iv$iv;
                     int $i$a$_flatMap_AircraftArmamentRegistry$Listener$apply$used$1 = 0;
                     JsonArray var75 = mount.getAsJsonArray("AllowedStores");
                     List var76;
                     if (var75 == null) {
                        var76 = CollectionsKt.emptyList();
                     } else {
                        Iterable $this$map$iv = (Iterable)var75;
                        int $i$f$map = 0;
                        var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
                        int $i$f$mapTo = 0;

                        for (Object item$iv$iv : $this$map$iv) {
                           JsonElement it = (JsonElement)item$iv$iv;
                           int $i$a$_map_AircraftArmamentRegistry$Listener$apply$used$1$1 = 0;
                           destination$iv$ivx.add(it.getAsString());
                        }

                        var76 = (List)destination$iv$ivx;
                     }

                     Iterable list$iv$iv = var76;
                     CollectionsKt.addAll($this$associateByTo$iv$iv$iv, list$iv$iv);
                  }

                  Set used = CollectionsKt.toSet((Iterable & List)$this$associateByTo$iv$iv$iv);
                  int var77 = resolvedx.toString().length();
                  $this$flatMap$iv = used;
                  int var70 = var77;
                  int var45 = 0;

                  for (Object var52 : $this$flatMap$iv) {
                     int var80 = 0;
                     label86: {
                        String var55 = (String)var52;
                        int $i$a$_sumOfInt_AircraftArmamentRegistry$Listener$apply$4 = 0;
                        JsonObject var78 = AircraftArmamentRegistry.INSTANCE.getStores().get(ResourceLocation.tryParse(var55));
                        if (var78 != null) {
                           String var79 = var78.toString();
                           if (var79 != null) {
                              var80 = var79.length();
                              break label86;
                           }
                        }

                        var80 = 0;
                     }

                     int var34 = var80;
                     var45 += var34;
                  }

                  if (var70 + var45 > 524288) {
                     int $i$a$_require_AircraftArmamentRegistry$Listener$apply$5 = 0;
                     String var47 = "Aircraft catalogue exceeds snapshot budget";
                     throw new IllegalArgumentException(var47.toString());
                  }

                  loaded.put(id, resolvedx);
               }
            } catch (Exception var35) {
               Mod.LOGGER.error("Invalid aircraft {} {}: {}", this.isStore ? "store" : "armament", id, var35.getMessage());
            }
         }

         if (this.isStore) {
            AircraftArmamentRegistry.stores = loaded;
         } else {
            AircraftArmamentRegistry.aircraft = loaded;
         }

         long var36 = AircraftArmamentRegistry.INSTANCE.getRevision();
         AircraftArmamentRegistry.revision = var36 + 1L;
      }

      private static final JsonObject apply$lambda$1(String id) {
         Intrinsics.checkNotNullParameter(id, "id");
         ResourceLocation var10000 = ResourceLocation.tryParse(id);
         JsonObject var5;
         if (var10000 != null) {
            ResourceLocation var1 = var10000;
            Map var2 = AircraftArmamentRegistry.INSTANCE.getStores();
            int $i$a$_let_AircraftArmamentRegistry$Listener$apply$2$1 = 0;
            var5 = (JsonObject)var2.get(var1);
         } else {
            var5 = null;
         }

         return var5;
      }

   }
}
