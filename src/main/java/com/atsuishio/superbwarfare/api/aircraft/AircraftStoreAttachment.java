package com.atsuishio.superbwarfare.api.aircraft;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftStoreAttachment {
   @NotNull
   public static final AircraftStoreAttachment INSTANCE = new AircraftStoreAttachment();
   @NotNull
   public static final String STATIONS = "Stations";
   @NotNull
   public static final String LEFT_STATIONS = "LeftStations";
   @NotNull
   public static final String RIGHT_STATIONS = "RightStations";
   @NotNull
   public static final String SIDE_ANCHORS = "SideMountAnchors";
   @NotNull
   public static final String SIDE_MODELS = "SideModels";
   @NotNull
   public static final String AXIS = "MountAxis";
   @NotNull
   public static final String LAUNCH_OFFSET_OVERRIDE = "LaunchOffsetOverride";
   @NotNull
   public static final String RACK_ADAPTER = "RackAdapter";
   @NotNull
   public static final String MOUNT_ADAPTERS = "RackAdapters";
   @NotNull
   public static final String ADAPTERS = "Adapters";
   @NotNull
   public static final String ADAPTER_REF = "AdapterRef";
   @NotNull
   public static final String PYLON_ADAPTER = "PylonAdapter";
   @NotNull
   public static final String PYLON_ADAPTERS = "PylonAdapters";
   @NotNull
   public static final String PYLON_ADAPTER_REF = "PylonAdapterRef";
   @NotNull
   public static final String LUG_OFFSET = "LugOffset";
   @NotNull
   public static final String RIGHT_MODEL = "RightModel";
   @NotNull
   public static final String RIGHT_TEXTURE = "RightTexture";
   @NotNull
   public static final String MIRROR_RIGHT = "MirrorRight";
   @NotNull
   public static final String EXCEPT_STORES = "ExceptStores";
   @NotNull
   public static final String ONLY_STORES = "OnlyStores";
   @NotNull
   public static final String ROTATION = "Rotation";
   @NotNull
   public static final String PREFER_ADAPTER = "PreferRackAdapter";
   public static final int MAX_STATIONS = 32;
   public static final int MAX_SHARED_ADAPTERS = 192;
   public static final double MAX_STATION_REACH = 4.0;
   public static final double MAX_ADAPTER_REACH = 4.0;
   @NotNull
   private static final Set<String> ADAPTER_KEYS;
   @NotNull
   private static final Set<String> PYLON_ADAPTER_KEYS;

   private AircraftStoreAttachment() {
   }

   private final double negateZeroSafe(double v) {
      return v == 0.0 ? 0.0 : -v;
   }

   private final Vec3 mirrorRotation(Vec3 rot) {
      return new Vec3(rot.x, this.negateZeroSafe(rot.y), this.negateZeroSafe(rot.z));
   }

   private final Vec3 combineRotation(Vec3 a, Vec3 b) {
      return a == null ? b : (b == null ? a : a.add(b));
   }

   @Nullable
   public final List<AircraftStoreAttachment.Station> stationsFor(@NotNull List<AircraftStoreAttachment.Station> stations, int copies, @Nullable String store) {
      Intrinsics.checkNotNullParameter(stations, "stations");
      Iterable $this$filter$iv = stations;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         AircraftStoreAttachment.Station it = (AircraftStoreAttachment.Station)element$iv$iv;
         int $i$a$_filter_AircraftStoreAttachment$stationsFor$usable$1 = 0;
         if (it.serves(copies, store)) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List usable = (List)destination$iv$iv;
      return usable.size() >= copies ? CollectionsKt.take(usable, copies) : null;
   }

   @NotNull
   public final Vec3 primary(@NotNull List<AircraftStoreAttachment.Station> stations, @NotNull Vec3 position) {
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(position, "position");
      Iterable $this$firstOrNull$iv = stations;
      int $i$f$firstOrNull = 0;
      Iterator var6 = $this$firstOrNull$iv.iterator();

      Object var10000;
      while (true) {
         if (!var6.hasNext()) {
            var10000 = null;
            break;
         }

         Object element$iv = var6.next();
         AircraftStoreAttachment.Station it = (AircraftStoreAttachment.Station)element$iv;
         int $i$a$_firstOrNull_AircraftStoreAttachment$primary$1 = 0;
         if (it.getFace() == AircraftStoreAttachment.Face.BOTTOM && it.getStores() == null && (it.getCopies() == null || it.getCopies().contains(1))) {
            var10000 = element$iv;
            break;
         }
      }

      AircraftStoreAttachment.Station var3 = (AircraftStoreAttachment.Station)var10000;
      if (var3 != null) {
         Vec3 var10 = var3.getPoint();
         if (var10 != null) {
            return var10;
         }
      }

      return position;
   }

   @JvmOverloads
   @NotNull
   public final AircraftStoreAttachment.Layout layout(
      @NotNull List<? extends Vec3> positions,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      boolean pair,
      boolean internal,
      @NotNull AircraftStoreAttachment.Anchors anchors,
      @Nullable AircraftStoreAttachment.RackAdapter adapter,
      int copies,
      @NotNull Vec3 spacing,
      @Nullable Integer columns,
      @Nullable String store,
      boolean preferAdapter,
      @Nullable Integer only,
      @Nullable AircraftStoreAttachment.PylonAdapter pylonAdapter
   ) {
      Intrinsics.checkNotNullParameter(positions, "positions");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      Intrinsics.checkNotNullParameter(spacing, "spacing");
      if (copies < 1) {
         String var66 = "Failed requirement.";
         throw new IllegalArgumentException(var66.toString());
      } else if (only != null && !CollectionsKt.getIndices(positions).contains(only)) {
         String var65 = "Failed requirement.";
         throw new IllegalArgumentException(var65.toString());
      } else {
         boolean var164 = false;
         AircraftStoreAttachment.PylonAdapter var10000;
         if (pylonAdapter != null) {
            int $i$a$_takeIf_AircraftStoreAttachment$layout$activePylon$1 = 0;
            var10000 = pylonAdapter.appliesTo(store) ? pylonAdapter : null;
         } else {
            var10000 = null;
         }

         AircraftStoreAttachment.PylonAdapter activePylon;
         label368: {
            activePylon = var10000;
            if (internal) {
               var $this$any$iv = stations;
               int $i$f$any = 0;
               boolean var163;
               if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
                  var163 = false;
               } else {
                  label369: {
                     for (Object element$iv : $this$any$iv) {
                        List it = (List)element$iv;
                        int $i$a$_any_AircraftStoreAttachment$layout$hasInternalLayout$1 = 0;
                        if (!it.isEmpty()) {
                           var163 = true;
                           break label369;
                        }
                     }

                     var163 = false;
                  }
               }

               if (var163 || adapter != null) {
                  var164 = true;
                  break label368;
               }
            }

            var164 = false;
         }

         boolean hasInternalLayout = var164;
         if (internal && !hasInternalLayout) {
            if (activePylon == null) {
               Iterable $this$flatMap$iv = (Iterable)RangesKt.until(0, copies);
               int $i$f$flatMap = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$flatMapTo = 0;
               Iterator var88 = $this$flatMap$iv.iterator();

               while (var88.hasNext()) {
                  int element$iv$iv = ((IntIterator)var88).nextInt();
                  int $i$a$_flatMap_AircraftStoreAttachment$layout$1 = 0;
                  Iterable $this$mapIndexed$iv = positions;
                  int $i$f$mapIndexed = 0;
                  var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
                  int $i$f$mapIndexedTo = 0;
                  int index$iv$iv = 0;

                  for (Object item$iv$iv : $this$mapIndexed$iv) {
                     int var121 = index$iv$iv++;
                     if (var121 < 0) {
                        CollectionsKt.throwIndexOverflow();
                     }

                     Vec3 var124 = (Vec3)item$iv$iv;
                     int $i$a$_mapIndexed_AircraftStoreAttachment$layout$1$1 = 0;
                     AircraftStoreAttachment.Face var180 = AircraftStoreAttachment.Face.BOTTOM;
                     Vec3 var181 = anchors.getTop();
                     Vec3 var182 = var124.add(anchors.getLaunchOffset());
                     Intrinsics.checkNotNullExpressionValue(var182, "add(...)");
                     destination$iv$ivx.add(new AircraftStoreAttachment.Placement(var124, var180, var181, var182, var121, null, 32, null));
                  }

                  var list$iv$iv = (Iterable & List)destination$iv$ivx;
                  CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
               }

               List var177 = (List)destination$iv$iv;
               List var61 = CollectionsKt.emptyList();
               List var62 = var177;
               return new AircraftStoreAttachment.Layout(var62, var61);
            } else {
               ArrayList pylonAdapters = new ArrayList();
               Iterable $this$mapIndexedNotNull$iv = positions;
               int $i$f$mapIndexedNotNull = 0;
               var destination$iv$iv = new ArrayList();
               int $i$f$mapIndexedNotNullTo = 0;
               int $i$f$forEachIndexed = 0;
               int index$iv$iv$iv = 0;

               for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
                  int var111 = index$iv$iv$iv++;
                  if (var111 < 0) {
                     CollectionsKt.throwIndexOverflow();
                  }

                  int $i$a$_forEachIndexed_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$iv$iv = 0;
                  Vec3 var118 = (Vec3)item$iv$iv$iv;
                  int $i$a$_mapIndexedNotNull_AircraftStoreAttachment$layout$perPos$1 = 0;
                  AircraftStoreAttachment.Placement var175;
                  if (only != null && var111 != only) {
                     var175 = null;
                  } else {
                     boolean mirror = activePylon.shouldMirror(pair, var111, var118);
                     Vec3 lug = activePylon.effectiveLugOffset(mirror);
                     Vec3 pylonRot = activePylon.effectiveRotationDeg(mirror);
                     Vec3 lugRot = activePylon.effectiveLugRotationDeg(mirror);
                     pylonAdapters.add(new AircraftStoreAttachment.AdapterPlacement(var111, var118, activePylon.getAdapter(), pylonRot));
                     Vec3 eff = var118.add(lug);
                     Intrinsics.checkNotNull(eff);
                     AircraftStoreAttachment.Face var10003 = activePylon.effectiveLugFace(mirror);
                     Vec3 var10004 = anchors.getTop();
                     Vec3 var10005 = eff.add(anchors.getLaunchOffset());
                     Intrinsics.checkNotNullExpressionValue(var10005, "add(...)");
                     var175 = new AircraftStoreAttachment.Placement(eff, var10003, var10004, var10005, var111, lugRot);
                  }

                  if (var175 != null) {
                     Object it$iv$iv = var175;
                     int $i$a$_let_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$1$iv$iv = 0;
                     destination$iv$iv.add(it$iv$iv);
                  }
               }

               List perPos = (List)destination$iv$iv;
               $this$mapIndexedNotNull$iv = (Iterable)RangesKt.until(0, copies);
               $i$f$mapIndexedNotNull = 0;
               destination$iv$iv = new ArrayList();
               $i$f$mapIndexedNotNullTo = 0;
               Iterator var93 = $this$mapIndexedNotNull$iv.iterator();

               while (var93.hasNext()) {
                  $i$f$forEachIndexed = ((IntIterator)var93).nextInt();
                  int $i$a$_flatMap_AircraftStoreAttachment$layout$2 = 0;
                  Iterable list$iv$iv = perPos;
                  CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
               }

               List var176 = (List)destination$iv$iv;
               List var63 = pylonAdapters;
               List var64 = var176;
               return new AircraftStoreAttachment.Layout(var64, var63);
            }
         } else {
            ArrayList adapters = new ArrayList();
            Iterable $this$mapIndexedNotNull$iv = positions;
            int $i$f$mapIndexedNotNull = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$mapIndexedNotNullTo = 0;
            int $i$f$forEachIndexed = 0;
            int index$iv$iv$iv = 0;

            for (Object item$iv$iv$iv : $this$mapIndexedNotNull$iv) {
               int $this$map$iv = index$iv$iv$iv++;
               if ($this$map$iv < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               int $i$a$_forEachIndexed_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$iv$ivx = 0;
               Vec3 $i$f$mapTo = (Vec3)item$iv$iv$iv;
               int index = $this$map$iv;
               int $i$a$_mapIndexedNotNull_AircraftStoreAttachment$layout$perPosition$1 = 0;
               List var173;
               if (only != null && $this$map$iv != only) {
                  var173 = null;
               } else {
                  AircraftStoreAttachment.Face var168 = null;
                  Object var167 = null;
                  List var166 = (List)CollectionsKt.getOrNull(stations, $this$map$iv);
                  if (var166 == null) {
                     var166 = CollectionsKt.emptyList();
                  }

                  List chosen;
                  Vec3 base;
                  boolean mirrorPylon;
                  label295: {
                     List own = var166;
                     chosen = INSTANCE.stationsFor(own, copies, store);
                     base = INSTANCE.primary(own, $i$f$mapTo);
                     mirrorPylon = activePylon != null ? activePylon.shouldMirror(pair, $this$map$iv, $i$f$mapTo) : false;
                     if (activePylon != null) {
                        var167 = activePylon.effectiveLugOffset(mirrorPylon);
                        if (var167 != null) {
                           break label295;
                        }
                     }

                     var167 = Vec3.ZERO;
                  }

                  Vec3 pylonRot;
                  Vec3 lugOffset;
                  Vec3 lugRot;
                  label289: {
                     lugOffset = ((Vec3)var167);
                     pylonRot = activePylon != null ? activePylon.effectiveRotationDeg(mirrorPylon) : null;
                     lugRot = activePylon != null ? activePylon.effectiveLugRotationDeg(mirrorPylon) : null;
                     if (activePylon != null) {
                        var168 = activePylon.effectiveLugFace(mirrorPylon);
                        if (var168 != null) {
                           break label289;
                        }
                     }

                     var168 = AircraftStoreAttachment.Face.BOTTOM;
                  }

                  AircraftStoreAttachment.Face lugFace = var168;
                  Vec3 effectiveBase = activePylon != null ? base.add(lugOffset) : base;
                  if (activePylon != null) {
                     adapters.add(new AircraftStoreAttachment.AdapterPlacement($this$map$iv, base, activePylon.getAdapter(), pylonRot));
                  }

                  List var169;
                  if (chosen == null || preferAdapter && adapter != null && adapter.getStations().size() == copies) {
                     if (adapter != null && adapter.getStations().size() == copies) {
                        boolean mirror = pair && $this$map$iv == 1;
                        Vec3 var171;
                        if (mirror) {
                           Vec3 var170 = adapter.getRotationDeg();
                           if (var170 != null) {
                              Vec3 var142 = var170;
                              AircraftStoreAttachment var146 = INSTANCE;
                              int $i$a$_let_AircraftStoreAttachment$layout$perPosition$1$adapterRot$1 = 0;
                              var171 = var146.mirrorRotation(var142);
                           } else {
                              var171 = null;
                           }
                        } else {
                           var171 = adapter.getRotationDeg();
                        }

                        Vec3 adapterRot = var171;
                        Vec3 stackedAdapterRot = lugRot != null ? INSTANCE.combineRotation(lugRot, adapterRot) : null;
                        Collection var172 = adapters;
                        Intrinsics.checkNotNull(effectiveBase);
                        var172.add(new AircraftStoreAttachment.AdapterPlacement($this$map$iv, effectiveBase, adapter, stackedAdapterRot));
                        Vec3 combinedRackRot = INSTANCE.combineRotation(lugRot, adapterRot);
                        Iterable $this$map$ivx = adapter.getStations();
                        int $i$f$map = 0;
                        var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                        int $i$f$mapTox = 0;

                        for (Object item$iv$iv : $this$map$ivx) {
                           AircraftStoreAttachment.Station s = (AircraftStoreAttachment.Station)item$iv$iv;
                           int $i$a$_map_AircraftStoreAttachment$layout$perPosition$1$2 = 0;
                           AircraftStoreAttachment.Station station = mirror ? s.mirrored() : s;
                           Vec3 var178 = effectiveBase.add(station.getPoint());
                           Intrinsics.checkNotNullExpressionValue(var178, "add(...)");
                           destination$iv$ivx.add(
                              anchors.placement(var178, station.getFace(), INSTANCE.combineRotation(combinedRackRot, station.getRotationDeg()))
                           );
                        }

                        var169 = (List)destination$iv$ivx;
                     } else {
                        Iterable $this$map$ivx = (Iterable)RangesKt.until(0, copies);
                        int $i$f$map = 0;
                        var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                        int $i$f$mapTox = 0;
                        Iterator var149 = $this$map$ivx.iterator();

                        while (var149.hasNext()) {
                           int item$iv$iv = ((IntIterator)var149).nextInt();
                           int $i$a$_map_AircraftStoreAttachment$layout$perPosition$1$3 = 0;
                           Vec3 rel = internal && copies > 12 ? Vec3.ZERO : AircraftPylonRacks.INSTANCE.offset(item$iv$iv, copies, spacing, columns);
                           Vec3 var10001 = effectiveBase.add(rel);
                           Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
                           destination$iv$ivx.add(anchors.placement(var10001, lugFace, lugRot));
                        }

                        var169 = (List)destination$iv$ivx;
                     }
                  } else {
                     Iterable $this$map$ivx = chosen;
                     int $i$f$map = 0;
                     var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                     int $i$f$mapTox = 0;

                     for (Object item$iv$iv : $this$map$ivx) {
                        AircraftStoreAttachment.Station it = (AircraftStoreAttachment.Station)item$iv$iv;
                        int $i$a$_map_AircraftStoreAttachment$layout$perPosition$1$1 = 0;
                        Vec3 pt = activePylon != null ? it.getPoint().add(lugOffset) : it.getPoint();
                        AircraftStoreAttachment.Face face = activePylon != null
                              && it.getFace() == AircraftStoreAttachment.Face.BOTTOM
                              && lugFace != AircraftStoreAttachment.Face.BOTTOM
                           ? lugFace
                           : it.getFace();
                        Intrinsics.checkNotNull(pt);
                        destination$iv$ivx.add(anchors.placement(pt, face, INSTANCE.combineRotation(lugRot, it.getRotationDeg())));
                     }

                     var169 = (List)destination$iv$ivx;
                  }

                  Iterable var137 = var169;
                  int $i$f$map = 0;
                  var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var137, 10));
                  int $i$f$mapTox = 0;

                  for (Object item$iv$iv : var137) {
                     AircraftStoreAttachment.Placement var156 = (AircraftStoreAttachment.Placement)item$iv$iv;
                     int $i$a$_map_AircraftStoreAttachment$layout$perPosition$1$4 = 0;
                     destination$iv$ivx.add(AircraftStoreAttachment.Placement.copy$default(var156, null, null, null, null, index, null, 47, null));
                  }

                  var173 = (List)destination$iv$ivx;
               }

               if (var173 != null) {
                  Object it$iv$iv = var173;
                  int $i$a$_let_CollectionsKt___CollectionsKt$mapIndexedNotNullTo$1$1$iv$iv = 0;
                  destination$iv$iv.add(it$iv$iv);
               }
            }

            List perPosition = (List)destination$iv$iv;
            Iterable $this$flatMap$iv = (Iterable)RangesKt.until(0, copies);
            int $i$f$flatMap = 0;
            var destination$iv$ivx = new ArrayList();
            int $i$f$flatMapTo = 0;
            Iterator var95 = $this$flatMap$iv.iterator();

            while (var95.hasNext()) {
               index$iv$iv$iv = ((IntIterator)var95).nextInt();
               int copy = index$iv$iv$iv;
               int $i$a$_flatMap_AircraftStoreAttachment$layout$placements$1 = 0;
               Iterable $this$map$ivx = perPosition;
               int $i$f$map = 0;
               var destination$iv$ivxx = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
               int $i$f$mapTox = 0;

               for (Object item$iv$iv : $this$map$ivx) {
                  List var125 = (List)item$iv$iv;
                  int $i$a$_map_AircraftStoreAttachment$layout$placements$1$1 = 0;
                  destination$iv$ivxx.add((AircraftStoreAttachment.Placement)var125.get(copy));
               }

               var list$iv$iv = (Iterable & List)destination$iv$ivxx;
               CollectionsKt.addAll(destination$iv$ivx, list$iv$iv);
            }

            List placements = (List)destination$iv$ivx;
            return new AircraftStoreAttachment.Layout(placements, adapters);
         }
      }
   }

   // $VF: synthetic method
   public static AircraftStoreAttachment.Layout layout$default(
      AircraftStoreAttachment var0,
      List var1,
      List var2,
      boolean var3,
      boolean var4,
      AircraftStoreAttachment.Anchors var5,
      AircraftStoreAttachment.RackAdapter var6,
      int var7,
      Vec3 var8,
      Integer var9,
      String var10,
      boolean var11,
      Integer var12,
      AircraftStoreAttachment.PylonAdapter var13,
      int var14,
      Object var15
   ) {
      if ((var14 & 256) != 0) {
         var9 = null;
      }

      if ((var14 & 512) != 0) {
         var10 = null;
      }

      if ((var14 & 1024) != 0) {
         var11 = false;
      }

      if ((var14 & 2048) != 0) {
         var12 = null;
      }

      if ((var14 & 4096) != 0) {
         var13 = null;
      }

      return var0.layout(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13);
   }

   private final Vec3 vector(JsonElement value, double limit, String what) {
      Vec3 var10000 = AircraftArmamentRegistry.INSTANCE.vector(value);
      if (var10000 == null) {
         int $i$a$_requireNotNull_AircraftStoreAttachment$vector$v$1 = 0;
         String var9 = what + " must be a finite [x, y, z]";
         throw new IllegalArgumentException(var9.toString());
      } else {
         Vec3 v = var10000;
         if (!(v.length() <= limit)) {
            int $i$a$_require_AircraftStoreAttachment$vector$1 = 0;
            String var7 = what + " is too far from its reference point";
            throw new IllegalArgumentException(var7.toString());
         } else {
            return v;
         }
      }
   }

   private final Set<String> ids(JsonElement element, String what, int minSize) {
      JsonArray var10000 = element instanceof JsonArray ? (JsonArray)element : null;
      if ((element instanceof JsonArray ? (JsonArray)element : null) == null) {
         int $i$a$_requireNotNull_AircraftStoreAttachment$ids$array$1 = 0;
         String var24 = what + " must be a list of store ids";
         throw new IllegalArgumentException(var24.toString());
      } else {
         JsonArray array = var10000;
         int out = array.size();
         if (minSize <= out ? out >= 257 : true) {
            int $i$a$_require_AircraftStoreAttachment$ids$1 = 0;
            String var22 = what + " must list " + minSize + " to 256 stores";
            throw new IllegalArgumentException(var22.toString());
         } else {
            Iterable $this$map$iv = (Iterable)array;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$iv) {
               JsonElement it = (JsonElement)item$iv$iv;
               int $i$a$_map_AircraftStoreAttachment$ids$out$1 = 0;
               if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isString()) {
                  int $i$a$_require_AircraftStoreAttachment$ids$out$1$1 = 0;
                  String var27 = what + " must be a list of store ids";
                  throw new IllegalArgumentException(var27.toString());
               }

               String var16 = it.getAsString();
               int $i$a$_also_AircraftStoreAttachment$ids$out$1$2 = 0;
               if (var16.length() > 128 || ResourceLocation.tryParse(var16) == null) {
                  int $i$a$_require_AircraftStoreAttachment$ids$out$1$2$1 = 0;
                  String var28 = what + " contains invalid store id: " + var16;
                  throw new IllegalArgumentException(var28.toString());
               }

               destination$iv$iv.add(var16);
            }

            List outx = (List)destination$iv$iv;
            if (CollectionsKt.distinct(outx).size() != outx.size()) {
               $i$f$map = 0;
               String var26 = what + " cannot contain duplicate store ids";
               throw new IllegalArgumentException(var26.toString());
            } else {
               return (Set<String>)CollectionsKt.toCollection(outx, new LinkedHashSet());
            }
         }
      }
   }

   // $VF: synthetic method
   static Set ids$default(AircraftStoreAttachment var0, JsonElement var1, String var2, int var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = 1;
      }

      return var0.ids(var1, var2, var3);
   }

   private final Vec3 rotation(JsonElement value, String what) {
      Vec3 var10000 = AircraftArmamentRegistry.INSTANCE.vector(value);
      if (var10000 == null) {
         int $i$a$_requireNotNull_AircraftStoreAttachment$rotation$v$1 = 0;
         String var10 = what + " must be a finite [pitch, yaw, roll]";
         throw new IllegalArgumentException(var10.toString());
      } else {
         boolean var11 = false;
         Vec3 v;
         label43: {
            v = var10000;
            double var4 = v.x;
            if (-180.0 <= var4 ? var4 <= 180.0 : false) {
               var4 = v.y;
               if (-180.0 <= var4 ? var4 <= 180.0 : false) {
                  var4 = v.z;
                  if (-180.0 <= var4 ? var4 <= 180.0 : false) {
                     var11 = true;
                     break label43;
                  }
               }
            }

            var11 = false;
         }

         if (!var11) {
            int $i$a$_require_AircraftStoreAttachment$rotation$1 = 0;
            String var8 = what + " angles must be within -180..180 degrees";
            throw new IllegalArgumentException(var8.toString());
         } else {
            return v;
         }
      }
   }

   @NotNull
   public final AircraftStoreAttachment.Station station(@NotNull JsonElement json, @NotNull Vec3 reference, double reach) {
      Intrinsics.checkNotNullParameter(json, "json");
      Intrinsics.checkNotNullParameter(reference, "reference");
      if (!json.isJsonObject()) {
         int $i$a$_require_AircraftStoreAttachment$station$1 = 0;
         String var41 = "A station must be an object";
         throw new IllegalArgumentException(var41.toString());
      } else {
         JsonObject obj = json.getAsJsonObject();
         Set var10000 = obj.keySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "keySet(...)");
         var $this$all$iv = var10000;
         int $i$f$all = 0;
         boolean var68;
         if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
            var68 = true;
         } else {
            Iterator copies = $this$all$iv.iterator();

            while (true) {
               if (!copies.hasNext()) {
                  var68 = true;
                  break;
               }

               Object element$iv = copies.next();
               String it = (String)element$iv;
               int $i$a$_all_AircraftStoreAttachment$station$2 = 0;
               String[] itx = new String[]{"Point", "Face", "Copies", "Stores", "ExceptStores", "Rotation"};
               if (!SetsKt.setOf(itx).contains(it)) {
                  var68 = false;
                  break;
               }
            }
         }

         if (!var68) {
            $i$f$all = 0;
            String var44 = "Unknown station key";
            throw new IllegalArgumentException(var44.toString());
         } else {
            Vec3 point = this.vector(obj.get("Point"), 128.0, "Station Point");
            if (!(point.distanceTo(reference) <= reach)) {
               int $i$a$_require_AircraftStoreAttachment$station$4 = 0;
               String var47 = "Station Point is too far from its mount";
               throw new IllegalArgumentException(var47.toString());
            } else {
               AircraftStoreAttachment.Face var71 = null;
               label119: {
                  JsonElement var69 = obj.get("Face");
                  if (var69 != null) {
                     JsonElement it = var69;
                     int $i$a$_let_AircraftStoreAttachment$station$face$1 = 0;
                     if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isString()) {
                        int $i$a$_require_AircraftStoreAttachment$station$face$1$1 = 0;
                        String var62 = "Face must be a string";
                        throw new IllegalArgumentException(var62.toString());
                     }

                     AircraftStoreAttachment.Face.Companion var70 = AircraftStoreAttachment.Face.Companion;
                     String var10001 = it.getAsString();
                     Intrinsics.checkNotNullExpressionValue(var10001, "getAsString(...)");
                     var71 = var70.of(var10001);
                     if (var71 != null) {
                        break label119;
                     }
                  }

                  var71 = AircraftStoreAttachment.Face.BOTTOM;
               }

               AircraftStoreAttachment.Face face = var71;
               JsonElement var72 = obj.get("Copies");
               if (var72 != null) {
                  JsonElement raw = var72;
                  int $i$a$_let_AircraftStoreAttachment$station$copies$1 = 0;
                  JsonArray var73 = raw instanceof JsonArray ? (JsonArray)raw : null;
                  if ((raw instanceof JsonArray ? (JsonArray)raw : null) == null) {
                     int $i$a$_requireNotNull_AircraftStoreAttachment$station$copies$1$array$1 = 0;
                     String var57 = "Copies must be a list";
                     throw new IllegalArgumentException(var57.toString());
                  }

                  JsonArray array = var73;
                  int $this$map$iv = array.size();
                  if (1 <= $this$map$iv ? $this$map$iv >= 13 : true) {
                     String var55 = "Failed requirement.";
                     throw new IllegalArgumentException(var55.toString());
                  }

                  Iterable $this$map$ivx = (Iterable)array;
                  int $i$f$map = 0;
                  var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
                  int $i$f$mapTo = 0;

                  for (Object item$iv$iv : $this$map$ivx) {
                     JsonElement itx = (JsonElement)item$iv$iv;
                     int $i$a$_map_AircraftStoreAttachment$station$copies$1$1 = 0;
                     int var24 = itx.getAsBigDecimal().intValueExact();
                     int $i$a$_also_AircraftStoreAttachment$station$copies$1$1$1 = 0;
                     if (1 <= var24 ? var24 >= 13 : true) {
                        String var27 = "Failed requirement.";
                        throw new IllegalArgumentException(var27.toString());
                     }

                     destination$iv$iv.add(var24);
                  }

                  List var65 = (List)destination$iv$iv;
                  int $i$a$_also_AircraftStoreAttachment$station$copies$1$2 = 0;
                  if (CollectionsKt.distinct(var65).size() != var65.size()) {
                     String var66 = "Failed requirement.";
                     throw new IllegalArgumentException(var66.toString());
                  }

                  var10000 = CollectionsKt.toSet(var65);
               } else {
                  var10000 = null;
               }

               Set copies = var10000;
               JsonElement var75 = obj.get("Rotation");
               Vec3 var76;
               if (var75 != null) {
                  JsonElement itx = var75;
                  int $i$a$_let_AircraftStoreAttachment$station$rot$1 = 0;
                  var76 = INSTANCE.rotation(itx, "Station Rotation");
               } else {
                  var76 = null;
               }

               Vec3 rot = var76;
               Vec3 var77 = point;
               AircraftStoreAttachment.Face var78 = face;
               Set var10002 = copies;
               JsonElement var10003 = obj.get("Stores");
               Set var79;
               if (var10003 != null) {
                  JsonElement var54 = var10003;
                  int $i$a$_let_AircraftStoreAttachment$station$5 = 0;
                  Set var31 = ids$default(INSTANCE, var54, "Stores", 0, 4, null);
                  var77 = point;
                  var78 = face;
                  var10002 = copies;
                  var79 = var31;
               } else {
                  var79 = null;
               }

               Set var80;
               label99: {
                  JsonElement var10004 = obj.get("ExceptStores");
                  if (var10004 != null) {
                     JsonElement var60 = var10004;
                     Set var67 = var79;
                     Set var30 = var10002;
                     AircraftStoreAttachment.Face var29 = var78;
                     Vec3 var28 = var77;
                     int $i$a$_let_AircraftStoreAttachment$station$6 = 0;
                     Set var32 = ids$default(INSTANCE, var60, "ExceptStores", 0, 4, null);
                     var77 = var28;
                     var78 = var29;
                     var10002 = var30;
                     var79 = var67;
                     var80 = var32;
                     if (var32 != null) {
                        break label99;
                     }
                  }

                  var80 = SetsKt.emptySet();
               }

               Set var34 = var80;
               Set var35 = var79;
               Set var36 = var10002;
               AircraftStoreAttachment.Face var37 = var78;
               Vec3 var38 = var77;
               return new AircraftStoreAttachment.Station(var38, var37, var36, var35, var34, rot);
            }
         }
      }
   }

   // $VF: synthetic method
   public static AircraftStoreAttachment.Station station$default(AircraftStoreAttachment var0, JsonElement var1, Vec3 var2, double var3, int var5, Object var6) {
      if ((var5 & 4) != 0) {
         var3 = 4.0;
      }

      return var0.station(var1, var2, var3);
   }

   private final List<AircraftStoreAttachment.Station> stationList(JsonElement json, Vec3 reference) {
      if (json == null) {
         return CollectionsKt.emptyList();
      } else {
         JsonArray var10000 = json instanceof JsonArray ? (JsonArray)json : null;
         if ((json instanceof JsonArray ? (JsonArray)json : null) == null) {
            int $i$a$_requireNotNull_AircraftStoreAttachment$stationList$array$1 = 0;
            String var18 = "Stations must be a list";
            throw new IllegalArgumentException(var18.toString());
         } else {
            JsonArray array = var10000;
            int $this$map$iv = array.size();
            if (1 <= $this$map$iv ? $this$map$iv >= 33 : true) {
               int $i$a$_require_AircraftStoreAttachment$stationList$1 = 0;
               String var16 = "A mount has 1 to 32 stations";
               throw new IllegalArgumentException(var16.toString());
            } else {
               Iterable $this$map$ivx = (Iterable)array;
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$ivx) {
                  JsonElement it = (JsonElement)item$iv$iv;
                  int $i$a$_map_AircraftStoreAttachment$stationList$2 = 0;
                  AircraftStoreAttachment var19 = INSTANCE;
                  Intrinsics.checkNotNull(it);
                  destination$iv$iv.add(station$default(var19, it, reference, 0.0, 4, null));
               }

               return (List<AircraftStoreAttachment.Station>)destination$iv$iv;
            }
         }
      }
   }

   @NotNull
   public final List<List<AircraftStoreAttachment.Station>> stations(@NotNull JsonObject mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      List positions = AircraftArmamentRegistry.INSTANCE.mountPositions(mount);
      List var10000;
      if (mount.has("Position")) {
         var10000 = CollectionsKt.listOf(this.stationList(mount.get("Stations"), (Vec3)positions.get(0)));
      } else {
         List[] var3 = new List[]{
            this.stationList(mount.get("LeftStations"), (Vec3)positions.get(0)), this.stationList(mount.get("RightStations"), (Vec3)positions.get(1))
         };
         var10000 = CollectionsKt.listOf(var3);
      }

      return var10000;
   }

   @JvmOverloads
   public final void validateMount(@NotNull JsonObject mount, @NotNull Map<String, JsonObject> shared, @NotNull Map<String, JsonObject> sharedPylons) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(shared, "shared");
      Intrinsics.checkNotNullParameter(sharedPylons, "sharedPylons");
      this.mountAdapters(mount, shared);
      this.pylonAdapter(mount, sharedPylons, shared);
      boolean single = mount.has("Position");
      if (single) {
         if (mount.has("LeftStations") || mount.has("RightStations")) {
            int $i$a$_require_AircraftStoreAttachment$validateMount$1 = 0;
            String var18 = "A single mount uses Stations";
            throw new IllegalArgumentException(var18.toString());
         }
      } else if (mount.has("Stations")) {
         int $i$a$_require_AircraftStoreAttachment$validateMount$2 = 0;
         String var22 = "A paired mount uses LeftStations and RightStations";
         throw new IllegalArgumentException(var22.toString());
      }

      List lists = this.stations(mount);
      var $this$all$iv = lists;
      int $i$f$all = 0;
      boolean var10000;
      if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
         var10000 = true;
      } else {
         Iterator right = $this$all$iv.iterator();

         while (true) {
            if (!right.hasNext()) {
               var10000 = true;
               break;
            }

            Object element$iv = right.next();
            List it = (List)element$iv;
            int $i$a$_all_AircraftStoreAttachment$validateMount$3 = 0;
            if (!it.isEmpty()) {
               var10000 = false;
               break;
            }
         }
      }

      if (!var10000) {
         JsonArray var54 = mount.getAsJsonArray("AllowedStores");
         if (var54 == null) {
            var54 = new JsonArray();
         }

         Iterable $this$map$iv = (Iterable)var54;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            JsonElement var14 = (JsonElement)item$iv$iv;
            int $i$a$_map_AircraftStoreAttachment$validateMount$allowed$1 = 0;
            destination$iv$iv.add(var14.getAsString());
         }

         Set allowed = CollectionsKt.toSet((Iterable & List)destination$iv$iv);

         for (List list : (java.util.List<List>)(lists)) {
            for (AircraftStoreAttachment.Station station : (java.util.List<AircraftStoreAttachment.Station>)(list)) {
               Set var55 = station.getStores();
               if (var55 == null) {
                  var55 = SetsKt.emptySet();
               }

               var $this$all$ivx = var55;
               int $i$f$allx = 0;
               if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
                  var10000 = true;
               } else {
                  Iterator var45 = $this$all$ivx.iterator();

                  while (true) {
                     if (!var45.hasNext()) {
                        var10000 = true;
                        break;
                     }

                     Object element$iv = var45.next();
                     String it = (String)element$iv;
                     int $i$a$_all_AircraftStoreAttachment$validateMount$4 = 0;
                     if (!allowed.contains(it)) {
                        var10000 = false;
                        break;
                     }
                  }
               }

               label134: {
                  if (var10000) {
                     var $this$all$ivxx = station.getExcept();
                     $i$f$allx = 0;
                     if ($this$all$ivxx instanceof Collection && ((Collection)$this$all$ivxx).isEmpty()) {
                        var10000 = true;
                     } else {
                        Iterator var46 = $this$all$ivxx.iterator();

                        while (true) {
                           if (!var46.hasNext()) {
                              var10000 = true;
                              break;
                           }

                           Object element$iv = var46.next();
                           String it = (String)element$iv;
                           int $i$a$_all_AircraftStoreAttachment$validateMount$5 = 0;
                           if (!allowed.contains(it)) {
                              var10000 = false;
                              break;
                           }
                        }
                     }

                     if (var10000) {
                        var10000 = true;
                        break label134;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  $i$f$allx = 0;
                  String var43 = "Station stores must be allowed on the mount";
                  throw new IllegalArgumentException(var43.toString());
               }
            }
         }

         if (!single) {
            List left = (List)lists.get(0);
            List right = (List)lists.get(1);
            if (left.size() != right.size()) {
               int $i$a$_require_AircraftStoreAttachment$validateMount$7 = 0;
               String var35 = "LeftStations and RightStations must mirror each other";
               throw new IllegalArgumentException(var35.toString());
            }

            for (Pair var33 : CollectionsKt.zip(left, right)) {
               AircraftStoreAttachment.Station l = (AircraftStoreAttachment.Station)var33.component1();
               AircraftStoreAttachment.Station r = (AircraftStoreAttachment.Station)var33.component2();
               if (l.getFace().mirrored() != r.getFace()
                  || !Intrinsics.areEqual(l.getCopies(), r.getCopies())
                  || !Intrinsics.areEqual(l.getStores(), r.getStores())
                  || !Intrinsics.areEqual(l.getExcept(), r.getExcept())) {
                  int $i$a$_require_AircraftStoreAttachment$validateMount$8 = 0;
                  String var50 = "LeftStations and RightStations must mirror each other";
                  throw new IllegalArgumentException(var50.toString());
               }
            }
         }
      }
   }

   // $VF: synthetic method
   public static void validateMount$default(AircraftStoreAttachment var0, JsonObject var1, Map var2, Map var3, int var4, Object var5) {
      if ((var4 & 2) != 0) {
         var2 = MapsKt.emptyMap();
      }

      if ((var4 & 4) != 0) {
         var3 = MapsKt.emptyMap();
      }

      var0.validateMount(var1, var2, var3);
   }

   @Nullable
   public final AircraftStoreAttachment.SideModel sideModel(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("SideModels");
      if (var10000 == null) {
         return null;
      } else {
         JsonElement raw = var10000;
         if (!raw.isJsonObject() || !store.has("Model")) {
            int $i$a$_require_AircraftStoreAttachment$sideModel$1 = 0;
            String var8 = "SideModels describes an authored model";
            throw new IllegalArgumentException(var8.toString());
         } else {
            JsonObject sides = raw.getAsJsonObject();
            if (!Intrinsics.areEqual(sides.keySet(), SetsKt.setOf("Right"))) {
               int $i$a$_require_AircraftStoreAttachment$sideModel$2 = 0;
               String var10 = "SideModels holds the Right model";
               throw new IllegalArgumentException(var10.toString());
            } else {
               boolean var13 = false;
               JsonElement right;
               label28: {
                  right = sides.get("Right");
                  if (right.isJsonObject()) {
                     Set var12 = right.getAsJsonObject().keySet();
                     String[] var5 = new String[]{"Model", "Texture"};
                     if (Intrinsics.areEqual(var12, SetsKt.setOf(var5))) {
                        var13 = true;
                        break label28;
                     }
                  }

                  var13 = false;
               }

               if (!var13) {
                  int $i$a$_require_AircraftStoreAttachment$sideModel$3 = 0;
                  String var11 = "SideModels Right needs Model and Texture";
                  throw new IllegalArgumentException(var11.toString());
               } else {
                  return new AircraftStoreAttachment.SideModel(sideModel$location(right, "Model"), sideModel$location(right, "Texture"));
               }
            }
         }
      }
   }

   @NotNull
   public final AircraftStoreAttachment.Anchors anchors(@NotNull JsonObject store) {
      JsonObject sides;
      Vec3 var31;
      Vec3 var10000;
      label51: {
         Intrinsics.checkNotNullParameter(store, "store");
         sides = store.getAsJsonObject("SideMountAnchors");
         var10000 = AircraftStoreMountAnchor.INSTANCE.read(store);
         if (sides != null) {
            JsonElement var10001 = sides.get("Left");
            if (var10001 != null) {
               JsonElement var4 = var10001;
               AircraftArmamentRegistry var5 = AircraftArmamentRegistry.INSTANCE;
               Vec3 var8 = var10000;
               int $i$a$_let_AircraftStoreAttachment$anchors$1 = 0;
               var31 = var5.vector(var4);
               var10000 = var8;
               break label51;
            }
         }

         var31 = null;
      }

      Vec3 var32;
      label46: {
         if (sides != null) {
            JsonElement var10002 = sides.get("Right");
            if (var10002 != null) {
               JsonElement var21 = var10002;
               AircraftArmamentRegistry var23 = AircraftArmamentRegistry.INSTANCE;
               Vec3 var9 = var31;
               Vec3 var27 = var10000;
               int $i$a$_let_AircraftStoreAttachment$anchors$2 = 0;
               Vec3 var10 = var23.vector(var21);
               var10000 = var27;
               var31 = var9;
               var32 = var10;
               break label46;
            }
         }

         var32 = null;
      }

      JsonElement var10003 = store.get("MountAxis");
      Vec3 var33;
      if (var10003 != null) {
         JsonElement var22 = var10003;
         AircraftArmamentRegistry var24 = AircraftArmamentRegistry.INSTANCE;
         Vec3 var30 = var32;
         Vec3 var29 = var31;
         Vec3 var28 = var10000;
         int $i$a$_let_AircraftStoreAttachment$anchors$3 = 0;
         Vec3 var11 = var24.vector(var22);
         var10000 = var28;
         var31 = var29;
         var32 = var30;
         var33 = var11;
      } else {
         var33 = null;
      }

      String var34;
      label40: {
         JsonElement var10004 = store.get("ModelForward");
         if (var10004 != null) {
            var34 = var10004.getAsString();
            if (var34 != null) {
               break label40;
            }
         }

         var34 = "-Z";
      }

      JsonElement var10005 = store.get("Scale");
      double var35 = var10005 != null ? var10005.getAsDouble() : 1.0;
      Vec3 var10006 = AircraftArmamentRegistry.INSTANCE.vector(store.get("LaunchOffset"));
      if (var10006 == null) {
         var10006 = Vec3.ZERO;
      }

      Vec3 var3 = var10006;
      Intrinsics.checkNotNull(var3);
      JsonElement var10007 = store.get("LaunchOffsetOverride");
      boolean var12 = var10007 != null ? var10007.getAsBoolean() : false;
      double var14 = var35;
      String var16 = var34;
      Vec3 var17 = var33;
      Vec3 var18 = var32;
      Vec3 var19 = var31;
      Vec3 var20 = var10000;
      return new AircraftStoreAttachment.Anchors(var20, var19, var18, var17, var16, var14, var3, var12);
   }

   @NotNull
   public final Map<String, JsonObject> sharedAdapters(@NotNull JsonObject definition) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      JsonElement var10000 = definition.get("Adapters");
      if (var10000 == null) {
         return MapsKt.emptyMap();
      } else {
         JsonElement raw = var10000;
         if (!raw.isJsonObject() || raw.getAsJsonObject().size() > 192) {
            int $i$a$_require_AircraftStoreAttachment$sharedAdapters$1 = 0;
            String var12 = "Adapters must be an object with at most 192 entries";
            throw new IllegalArgumentException(var12.toString());
         } else {
            LinkedHashMap out = new LinkedHashMap();

            for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)raw.getAsJsonObject().entrySet()) {
               Intrinsics.checkNotNull(var5);
               String name = (String)var5.getKey();
               JsonElement value = (JsonElement)var5.getValue();
               Intrinsics.checkNotNull(name);
               CharSequence obj = name;
               if (!new Regex("[a-zA-Z0-9_.:/-]{1,64}").matches(obj)) {
                  int $i$a$_require_AircraftStoreAttachment$sharedAdapters$2 = 0;
                  String var16 = "Invalid shared adapter ID: " + name;
                  throw new IllegalArgumentException(var16.toString());
               }

               if (!value.isJsonObject()) {
                  int $i$a$_require_AircraftStoreAttachment$sharedAdapters$3 = 0;
                  String var14 = "Shared adapter " + name + " must be an object";
                  throw new IllegalArgumentException(var14.toString());
               }

               JsonObject objx = value.getAsJsonObject();
               if (objx.has("AdapterRef")) {
                  int $i$a$_require_AircraftStoreAttachment$sharedAdapters$4 = 0;
                  String var17 = "Shared adapter " + name + " cannot chain AdapterRef";
                  throw new IllegalArgumentException(var17.toString());
               }

               Intrinsics.checkNotNull(objx);
               parseAdapter$default(this, objx, null, 2, null);
               out.put(name, objx);
            }

            Map var18 = Collections.unmodifiableMap(out);
            Intrinsics.checkNotNullExpressionValue(var18, "unmodifiableMap(...)");
            return var18;
         }
      }
   }

   @NotNull
   public final Map<String, JsonObject> sharedPylonAdapters(@NotNull JsonObject definition) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      JsonElement var10000 = definition.get("PylonAdapters");
      if (var10000 == null) {
         return MapsKt.emptyMap();
      } else {
         JsonElement raw = var10000;
         if (raw.isJsonNull()) {
            return MapsKt.emptyMap();
         } else if (!raw.isJsonObject() || raw.getAsJsonObject().size() > 192) {
            int $i$a$_require_AircraftStoreAttachment$sharedPylonAdapters$1 = 0;
            String var12 = "PylonAdapters must be an object with at most 192 entries";
            throw new IllegalArgumentException(var12.toString());
         } else {
            LinkedHashMap out = new LinkedHashMap();

            for (Entry var5 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)raw.getAsJsonObject().entrySet()) {
               Intrinsics.checkNotNull(var5);
               String name = (String)var5.getKey();
               JsonElement value = (JsonElement)var5.getValue();
               Intrinsics.checkNotNull(name);
               CharSequence obj = name;
               if (!new Regex("[a-zA-Z0-9_.:/-]{1,64}").matches(obj)) {
                  int $i$a$_require_AircraftStoreAttachment$sharedPylonAdapters$2 = 0;
                  String var16 = "Invalid shared pylon adapter ID: " + name;
                  throw new IllegalArgumentException(var16.toString());
               }

               if (!value.isJsonObject()) {
                  int $i$a$_require_AircraftStoreAttachment$sharedPylonAdapters$3 = 0;
                  String var14 = "Shared pylon adapter " + name + " must be an object";
                  throw new IllegalArgumentException(var14.toString());
               }

               JsonObject objx = value.getAsJsonObject();
               if (objx.has("AdapterRef") || objx.has("PylonAdapterRef")) {
                  int $i$a$_require_AircraftStoreAttachment$sharedPylonAdapters$4 = 0;
                  String var17 = "Shared pylon adapter " + name + " cannot chain AdapterRef or PylonAdapterRef";
                  throw new IllegalArgumentException(var17.toString());
               }

               Intrinsics.checkNotNull(objx);
               parsePylonAdapter$default(this, (JsonElement)objx, null, null, "Shared pylon adapter '" + name + "'", 6, null);
               out.put(name, objx);
            }

            Map var18 = Collections.unmodifiableMap(out);
            Intrinsics.checkNotNullExpressionValue(var18, "unmodifiableMap(...)");
            return var18;
         }
      }
   }

   private final JsonObject mergePylonTemplate(JsonObject template, JsonObject override, String context) {
      if (override.has("LugOffset") && override.has("Stations")) {
         int $i$a$_require_AircraftStoreAttachment$mergePylonTemplate$1 = 0;
         String var12 = context + ": cannot specify both LugOffset and Stations";
         throw new IllegalArgumentException(var12.toString());
      } else if (override.has("SideModels") && (override.has("RightModel") || override.has("RightTexture"))) {
         int $i$a$_require_AircraftStoreAttachment$mergePylonTemplate$2 = 0;
         String var10 = context + ": cannot combine SideModels with RightModel/RightTexture";
         throw new IllegalArgumentException(var10.toString());
      } else {
         JsonObject merged = template.deepCopy();
         if (override.has("LugOffset")) {
            merged.remove("Stations");
         }

         if (override.has("Stations")) {
            merged.remove("LugOffset");
         }

         if (override.has("SideModels")) {
            merged.remove("RightModel");
            merged.remove("RightTexture");
         }

         if (override.has("RightModel") || override.has("RightTexture")) {
            merged.remove("SideModels");
         }

         for (Entry var6 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)override.entrySet()) {
            Intrinsics.checkNotNull(var6);
            String k = (String)var6.getKey();
            JsonElement v = (JsonElement)var6.getValue();
            if (!Intrinsics.areEqual(k, "AdapterRef") && !Intrinsics.areEqual(k, "PylonAdapterRef")) {
               merged.add(k, v.deepCopy());
            }
         }

         Intrinsics.checkNotNull(merged);
         return merged;
      }
   }

   @NotNull
   public final JsonObject resolveSharedAdapters(@NotNull JsonObject definition) {
      Intrinsics.checkNotNullParameter(definition, "definition");
      Map shared = this.sharedAdapters(definition);
      Map sharedPylons = this.sharedPylonAdapters(definition);
      if (shared.isEmpty() && sharedPylons.isEmpty()) {
         JsonObject var52 = definition.deepCopy();
         Intrinsics.checkNotNullExpressionValue(var52, "deepCopy(...)");
         return var52;
      } else {
         JsonObject copy = definition.deepCopy();
         AircraftArmamentRegistry var10000 = AircraftArmamentRegistry.INSTANCE;
         Intrinsics.checkNotNull(copy);

         for (JsonObject mount : var10000.mounts(copy)) {
            JsonObject map = mount.getAsJsonObject("RackAdapters");
            if (map != null) {
               Set var42 = map.entrySet();
               Intrinsics.checkNotNullExpressionValue(var42, "entrySet(...)");

               for (Entry mountId : CollectionsKt.toList(var42)) {
                  Intrinsics.checkNotNull(mountId);
                  String storeId = (String)mountId.getKey();
                  JsonElement entry = (JsonElement)mountId.getValue();
                  if (entry.isJsonObject()) {
                     JsonObject obj = entry.getAsJsonObject();
                     JsonElement var43 = obj.get("AdapterRef");
                     if (var43 != null) {
                        JsonElement var16 = var43;
                        int $i$a$_takeIf_AircraftStoreAttachment$resolveSharedAdapters$ref$1 = 0;
                        JsonElement var44 = var16.isJsonPrimitive() && var16.getAsJsonPrimitive().isString() ? var16 : null;
                        if (var44 != null) {
                           String var45 = var44.getAsString();
                           if (var45 != null) {
                              String ref = var45;
                              var10000 = (AircraftArmamentRegistry)shared.get(ref);
                              if (var10000 == null) {
                                 int $i$a$_requireNotNull_AircraftStoreAttachment$resolveSharedAdapters$template$1 = 0;
                                 String var38 = "Unknown AdapterRef: " + ref;
                                 throw new IllegalArgumentException(var38.toString());
                              }

                              JsonObject template = (JsonObject)var10000;
                              JsonObject merged = template.deepCopy();

                              for (Entry var17 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)obj.entrySet()) {
                                 Intrinsics.checkNotNull(var17);
                                 String k = (String)var17.getKey();
                                 JsonElement v = (JsonElement)var17.getValue();
                                 if (!Intrinsics.areEqual(k, "AdapterRef")) {
                                    merged.add(k, v.deepCopy());
                                 }
                              }

                              map.add(storeId, (JsonElement)merged);
                           }
                        }
                     }
                  }
               }
            }

            JsonElement rawPylon = mount.get("PylonAdapter");
            if (rawPylon != null && !rawPylon.isJsonNull()) {
               String var49 = null;
               label152: {
                  JsonElement var47 = mount.get("Id");
                  if (var47 != null) {
                     JsonElement var25 = var47;
                     int $i$a$_takeIf_AircraftStoreAttachment$resolveSharedAdapters$mountId$1 = 0;
                     JsonElement var48 = var25.isJsonPrimitive() && var25.getAsJsonPrimitive().isString() ? var25 : null;
                     if (var48 != null) {
                        var49 = var48.getAsString();
                        if (var49 != null) {
                           break label152;
                        }
                     }
                  }

                  var49 = "<unnamed>";
               }

               String mountIdx = var49;
               String context = "PylonAdapter on mount " + mountIdx;
               if (rawPylon.isJsonPrimitive() && rawPylon.getAsJsonPrimitive().isString()) {
                  String ref = rawPylon.getAsString();
                  JsonObject var51 = (JsonObject)sharedPylons.get(ref);
                  if (var51 == null) {
                     var51 = (JsonObject)shared.get(ref);
                  }

                  if (var51 == null) {
                     int $i$a$_requireNotNull_AircraftStoreAttachment$resolveSharedAdapters$template$2 = 0;
                     String var32 = context + ": Unknown PylonAdapterRef '" + ref + "'";
                     throw new IllegalArgumentException(var32.toString());
                  }

                  JsonObject template = var51;
                  mount.add("PylonAdapter", (JsonElement)template.deepCopy());
               } else if (rawPylon.isJsonObject()) {
                  JsonObject obj = rawPylon.getAsJsonObject();
                  if (obj.has("PylonAdapterRef") && obj.has("AdapterRef")) {
                     throw new IllegalArgumentException(context + ": cannot specify both AdapterRef and PylonAdapterRef");
                  }

                  String refKey = obj.has("PylonAdapterRef") ? "PylonAdapterRef" : (obj.has("AdapterRef") ? "AdapterRef" : null);
                  if (refKey != null) {
                     JsonElement refEl = obj.get(refKey);
                     if (!refEl.isJsonPrimitive() || !refEl.getAsJsonPrimitive().isString()) {
                        int $i$a$_require_AircraftStoreAttachment$resolveSharedAdapters$1 = 0;
                        String var35 = context + ": " + refKey + " must be a string";
                        throw new IllegalArgumentException(var35.toString());
                     }

                     String refx = refEl.getAsString();
                     JsonObject var50 = (JsonObject)sharedPylons.get(refx);
                     if (var50 == null) {
                        var50 = (JsonObject)shared.get(refx);
                     }

                     if (var50 == null) {
                        int $i$a$_requireNotNull_AircraftStoreAttachment$resolveSharedAdapters$template$3 = 0;
                        String var40 = context + ": Unknown " + refKey + " '" + refx + "'";
                        throw new IllegalArgumentException(var40.toString());
                     }

                     JsonObject template = var50;
                     Intrinsics.checkNotNull(obj);
                     mount.add("PylonAdapter", (JsonElement)this.mergePylonTemplate(template, obj, context));
                  }
               }
            }
         }

         return copy;
      }
   }

   @JvmOverloads
   @Nullable
   public final AircraftStoreAttachment.PylonAdapter pylonAdapter(
      @NotNull JsonObject mount, @NotNull Map<String, JsonObject> sharedPylons, @NotNull Map<String, JsonObject> sharedAdapters
   ) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(sharedPylons, "sharedPylons");
      Intrinsics.checkNotNullParameter(sharedAdapters, "sharedAdapters");
      JsonElement var10000 = mount.get("PylonAdapter");
      if (var10000 == null) {
         return null;
      } else {
         JsonElement raw = var10000;
         if (raw.isJsonNull()) {
            return null;
         } else {
            String var11 = null;
            label32: {
               var10000 = mount.get("Id");
               if (var10000 != null) {
                  JsonElement var6 = var10000;
                  int $i$a$_takeIf_AircraftStoreAttachment$pylonAdapter$mountId$1 = 0;
                  var10000 = var6.isJsonPrimitive() && var6.getAsJsonPrimitive().isString() ? var6 : null;
                  if (var10000 != null) {
                     var11 = var10000.getAsString();
                     if (var11 != null) {
                        break label32;
                     }
                  }
               }

               var11 = "<unnamed>";
            }

            String mountId = var11;
            return this.parsePylonAdapter(raw, sharedPylons, sharedAdapters, "PylonAdapter on mount " + mountId);
         }
      }
   }

   // $VF: synthetic method
   public static AircraftStoreAttachment.PylonAdapter pylonAdapter$default(
      AircraftStoreAttachment var0, JsonObject var1, Map var2, Map var3, int var4, Object var5
   ) {
      if ((var4 & 2) != 0) {
         var2 = MapsKt.emptyMap();
      }

      if ((var4 & 4) != 0) {
         var3 = MapsKt.emptyMap();
      }

      return var0.pylonAdapter(var1, var2, var3);
   }

   @Nullable
   public final AircraftStoreAttachment.RackAdapter adapter(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("RackAdapter");
      if (var10000 == null) {
         return null;
      } else {
         JsonElement value = var10000;
         if (!value.isJsonObject()) {
            int $i$a$_require_AircraftStoreAttachment$adapter$1 = 0;
            String var4 = "RackAdapter must be an object";
            throw new IllegalArgumentException(var4.toString());
         } else {
            JsonObject var10001 = value.getAsJsonObject();
            Intrinsics.checkNotNullExpressionValue(var10001, "getAsJsonObject(...)");
            return parseAdapter$default(this, var10001, null, 2, null);
         }
      }
   }

   @JvmOverloads
   @NotNull
   public final Map<String, AircraftStoreAttachment.RackAdapter> mountAdapters(@NotNull JsonObject mount, @NotNull Map<String, JsonObject> shared) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(shared, "shared");
      JsonElement var10000 = mount.get("RackAdapters");
      if (var10000 == null) {
         return MapsKt.emptyMap();
      } else {
         JsonElement raw = var10000;
         if (!raw.isJsonObject() || raw.getAsJsonObject().size() > 256) {
            int $i$a$_require_AircraftStoreAttachment$mountAdapters$1 = 0;
            String var13 = "RackAdapters exceeds the bounded store catalogue";
            throw new IllegalArgumentException(var13.toString());
         } else {
            var10000 = mount.get("AllowedStores");
            Set var25;
            if (var10000 != null) {
               JsonElement it = var10000;
               int $i$a$_let_AircraftStoreAttachment$mountAdapters$allowed$1 = 0;
               if (!it.isJsonArray() || it.getAsJsonArray().size() > 256) {
                  int $i$a$_require_AircraftStoreAttachment$mountAdapters$allowed$1$1 = 0;
                  String var16 = "AllowedStores must be a bounded list";
                  throw new IllegalArgumentException(var16.toString());
               }

               var25 = it.getAsJsonArray().size() == 0 ? SetsKt.emptySet() : ids$default(INSTANCE, it, "AllowedStores", 0, 4, null);
            } else {
               var25 = null;
            }

            Set allowed = var25;
            LinkedHashMap result = new LinkedHashMap();

            for (Entry var14 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)raw.getAsJsonObject().entrySet()) {
               Intrinsics.checkNotNull(var14);
               String id = (String)var14.getKey();
               JsonElement value = (JsonElement)var14.getValue();
               if (id.length() > 128 || ResourceLocation.tryParse(id) == null) {
                  int $i$a$_require_AircraftStoreAttachment$mountAdapters$2 = 0;
                  String var23 = "Invalid RackAdapters store ID";
                  throw new IllegalArgumentException(var23.toString());
               }

               if (allowed != null && !allowed.contains(id)) {
                  int $i$a$_require_AircraftStoreAttachment$mountAdapters$3 = 0;
                  String var21 = "RackAdapters store must be allowed on mount: " + id;
                  throw new IllegalArgumentException(var21.toString());
               }

               if (!value.isJsonObject()) {
                  int $i$a$_require_AircraftStoreAttachment$mountAdapters$4 = 0;
                  String var19 = "RackAdapters descriptor must be an object";
                  throw new IllegalArgumentException(var19.toString());
               }

               Map var10 = result;
               JsonObject var10001 = value.getAsJsonObject();
               Intrinsics.checkNotNullExpressionValue(var10001, "getAsJsonObject(...)");
               AircraftStoreAttachment.RackAdapter var11 = this.parseAdapter(var10001, shared);
               var10.put(id, var11);
            }

            Map var26 = Collections.unmodifiableMap(result);
            Intrinsics.checkNotNullExpressionValue(var26, "unmodifiableMap(...)");
            return var26;
         }
      }
   }

   // $VF: synthetic method
   public static Map mountAdapters$default(AircraftStoreAttachment var0, JsonObject var1, Map var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = MapsKt.emptyMap();
      }

      return var0.mountAdapters(var1, var2);
   }

   @JvmOverloads
   @Nullable
   public final AircraftStoreAttachment.RackAdapter adapter(
      @NotNull JsonObject mount, @NotNull JsonObject store, @Nullable String storeId, @NotNull Map<String, JsonObject> shared
   ) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(shared, "shared");
      AircraftStoreAttachment.RackAdapter var10000 = this.mountAdapters(mount, shared).get(storeId);
      if (var10000 == null) {
         var10000 = this.adapter(store);
      }

      return var10000;
   }

   // $VF: synthetic method
   public static AircraftStoreAttachment.RackAdapter adapter$default(
      AircraftStoreAttachment var0, JsonObject var1, JsonObject var2, String var3, Map var4, int var5, Object var6
   ) {
      if ((var5 & 8) != 0) {
         var4 = MapsKt.emptyMap();
      }

      return var0.adapter(var1, var2, var3, var4);
   }

   @JvmOverloads
   public final boolean prefersAdapter(@NotNull JsonObject mount, @NotNull JsonObject store, @Nullable String storeId, @NotNull Map<String, JsonObject> shared) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      Intrinsics.checkNotNullParameter(shared, "shared");
      return this.mountAdapters(mount, shared).containsKey(storeId) || this.prefersAdapter(store);
   }

   // $VF: synthetic method
   public static boolean prefersAdapter$default(AircraftStoreAttachment var0, JsonObject var1, JsonObject var2, String var3, Map var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var4 = MapsKt.emptyMap();
      }

      return var0.prefersAdapter(var1, var2, var3, var4);
   }

   public final boolean prefersAdapter(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      JsonElement var10000 = store.get("PreferRackAdapter");
      if (var10000 == null) {
         return false;
      } else {
         JsonElement raw = var10000;
         if (!raw.isJsonPrimitive() || !raw.getAsJsonPrimitive().isBoolean()) {
            int $i$a$_require_AircraftStoreAttachment$prefersAdapter$1 = 0;
            String var4 = "PreferRackAdapter must be boolean";
            throw new IllegalArgumentException(var4.toString());
         } else {
            return raw.getAsBoolean();
         }
      }
   }

   private final ResourceLocation parseResourceLocation(JsonElement element, String what) {
      String var12;
      label43: {
         if (element != null) {
            int $i$a$_takeIf_AircraftStoreAttachment$parseResourceLocation$text$1 = 0;
            JsonElement var10000 = element.isJsonPrimitive() && element.getAsJsonPrimitive().isString() ? element : null;
            if (var10000 != null) {
               var12 = var10000.getAsString();
               break label43;
            }
         }

         var12 = null;
      }

      String text = var12;
      if (text == null) {
         int $i$a$_requireNotNull_AircraftStoreAttachment$parseResourceLocation$1 = 0;
         String var8 = what + " is required";
         throw new IllegalArgumentException(var8.toString());
      } else if (text.length() > 128) {
         int $i$a$_require_AircraftStoreAttachment$parseResourceLocation$2 = 0;
         String var11 = what + " is too long";
         throw new IllegalArgumentException(var11.toString());
      } else {
         ResourceLocation var13 = ResourceLocation.tryParse(text);
         if (var13 == null) {
            int $i$a$_requireNotNull_AircraftStoreAttachment$parseResourceLocation$3 = 0;
            String var9 = what + " must be a resource location";
            throw new IllegalArgumentException(var9.toString());
         } else {
            return var13;
         }
      }
   }

   private final AircraftStoreAttachment.SideModel parseAdapterSideModel(JsonElement sideRaw, ResourceLocation fallbackTexture, String context) {
      if (!sideRaw.isJsonObject() || !Intrinsics.areEqual(sideRaw.getAsJsonObject().keySet(), SetsKt.setOf("Right"))) {
         int $i$a$_require_AircraftStoreAttachment$parseAdapterSideModel$1 = 0;
         String var18 = context + " SideModels holds Right";
         throw new IllegalArgumentException(var18.toString());
      } else {
         JsonElement rightEl = sideRaw.getAsJsonObject().get("Right");
         AircraftStoreAttachment.SideModel var32;
         if (rightEl.isJsonPrimitive() && rightEl.getAsJsonPrimitive().isString()) {
            String mText = rightEl.getAsString();
            if (mText.length() > 128) {
               int $i$a$_require_AircraftStoreAttachment$parseAdapterSideModel$2 = 0;
               String var26 = context + " SideModels Right model too long";
               throw new IllegalArgumentException(var26.toString());
            }

            ResourceLocation var33 = ResourceLocation.tryParse(mText);
            if (var33 == null) {
               int $i$a$_requireNotNull_AircraftStoreAttachment$parseAdapterSideModel$3 = 0;
               String var24 = "Invalid " + context + " Right model";
               throw new IllegalArgumentException(var24.toString());
            }

            ResourceLocation var14 = var33;
            var32 = new AircraftStoreAttachment.SideModel(var14, fallbackTexture);
         } else {
            ResourceLocation var31 = null;
            boolean var29 = false;
            label68: {
               if (rightEl.isJsonObject()) {
                  Set var10000 = rightEl.getAsJsonObject().keySet();
                  Intrinsics.checkNotNullExpressionValue(var10000, "keySet(...)");
                  var $this$all$iv = var10000;
                  int $i$f$all = 0;
                  boolean var28;
                  if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
                     var28 = true;
                  } else {
                     Iterator rTex = $this$all$iv.iterator();

                     while (true) {
                        if (!rTex.hasNext()) {
                           var28 = true;
                           break;
                        }

                        Object element$iv = rTex.next();
                        String it = (String)element$iv;
                        int $i$a$_all_AircraftStoreAttachment$parseAdapterSideModel$4 = 0;
                        String[] itx = new String[]{"Model", "Texture"};
                        if (!SetsKt.setOf(itx).contains(it)) {
                           var28 = false;
                           break;
                        }
                     }
                  }

                  if (var28 && rightEl.getAsJsonObject().has("Model")) {
                     var29 = true;
                     break label68;
                  }
               }

               var29 = false;
            }

            if (!var29) {
               int $i$a$_require_AircraftStoreAttachment$parseAdapterSideModel$5 = 0;
               String var21 = context + " SideModels Right needs Model (and optional Texture)";
               throw new IllegalArgumentException(var21.toString());
            }

            ResourceLocation rModel;
            label51: {
               JsonObject rObj = rightEl.getAsJsonObject();
               rModel = this.parseResourceLocation(rObj.get("Model"), context + " SideModels Model");
               JsonElement var30 = rObj.get("Texture");
               if (var30 != null) {
                  JsonElement it = var30;
                  int $i$a$_let_AircraftStoreAttachment$parseAdapterSideModel$rTex$1 = 0;
                  var31 = INSTANCE.parseResourceLocation(it, context + " SideModels Texture");
                  if (var31 != null) {
                     break label51;
                  }
               }

               var31 = fallbackTexture;
            }

            ResourceLocation rTex = var31;
            var32 = new AircraftStoreAttachment.SideModel(rModel, rTex);
         }

         return var32;
      }
   }

   private final double parseAdapterScale(JsonElement element, String context) {
      double var10000;
      if (element != null) {
         int $i$a$_let_AircraftStoreAttachment$parseAdapterScale$1 = 0;
         if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            int $i$a$_require_AircraftStoreAttachment$parseAdapterScale$1$1 = 0;
            String var14 = context + " Scale must be numeric";
            throw new IllegalArgumentException(var14.toString());
         }

         double var6 = element.getAsDouble();
         int $i$a$_also_AircraftStoreAttachment$parseAdapterScale$1$2 = 0;
         if (Double.isInfinite(var6) || Double.isNaN(var6) || (0.001 <= var6 ? !(var6 <= 32.0) : true)) {
            int $i$a$_require_AircraftStoreAttachment$parseAdapterScale$1$2$1 = 0;
            String var15 = context + " Scale out of range";
            throw new IllegalArgumentException(var15.toString());
         }

         var10000 = var6;
      } else {
         var10000 = 1.0;
      }

      return var10000;
   }

   private final String parseAdapterForward(JsonElement element, String context) {
      if (element != null) {
         int $i$a$_let_AircraftStoreAttachment$parseAdapterForward$1 = 0;
         if (!element.isJsonPrimitive()
            || !element.getAsJsonPrimitive().isString()
            || !AircraftStoreModelForward.INSTANCE.getValues().contains(element.getAsString())) {
            int $i$a$_require_AircraftStoreAttachment$parseAdapterForward$1$1 = 0;
            String var6 = context + " ModelForward must be -Z or +Z";
            throw new IllegalArgumentException(var6.toString());
         }

         String var10000 = element.getAsString();
         if (var10000 != null) {
            return var10000;
         }
      }

      return "-Z";
   }

   private final int parseAdapterExtraCm(JsonObject effective, String key, String context) {
      JsonElement var10000 = effective.get(key);
      int var10;
      if (var10000 != null) {
         boolean var9 = false;
         JsonElement el;
         label29: {
            el = var10000;
            int $i$a$_let_AircraftStoreAttachment$parseAdapterExtraCm$1 = 0;
            if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()) {
               int var6 = el.getAsBigDecimal().intValueExact();
               if (0 <= var6 ? var6 < 2001 : false) {
                  var9 = true;
                  break label29;
               }
            }

            var9 = false;
         }

         if (!var9) {
            int $i$a$_require_AircraftStoreAttachment$parseAdapterExtraCm$1$1 = 0;
            String var8 = context + " " + key + " must be an integer in 0..2000";
            throw new IllegalArgumentException(var8.toString());
         }

         var10 = el.getAsInt();
      } else {
         var10 = 0;
      }

      return var10;
   }

   private final AircraftStoreAttachment.PylonAdapter parsePylonAdapter(
      JsonElement raw, Map<String, JsonObject> sharedPylons, Map<String, JsonObject> sharedAdapters, String context
   ) {
      JsonObject var109;
      if (raw.isJsonPrimitive() && raw.getAsJsonPrimitive().isString()) {
         String ref = raw.getAsString();
         var109 = (JsonObject)sharedPylons.get(ref);
         if (var109 == null) {
            var109 = (JsonObject)sharedAdapters.get(ref);
         }

         if (var109 == null) {
            int $i$a$_requireNotNull_AircraftStoreAttachment$parsePylonAdapter$effective$1 = 0;
            String var52 = context + ": Unknown PylonAdapterRef '" + ref + "'";
            throw new IllegalArgumentException(var52.toString());
         }
      } else {
         if (!raw.isJsonObject()) {
            throw new IllegalArgumentException(context + " must be an object or shared adapter ID");
         }

         JsonObject obj = raw.getAsJsonObject();
         Set var10000 = obj.keySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "keySet(...)");
         Iterable $this$firstOrNull$iv = var10000;
         int $i$f$firstOrNull = 0;

         label302: {
            for (Object element$iv : $this$firstOrNull$iv) {
               String it = (String)element$iv;
               int $i$a$_firstOrNull_AircraftStoreAttachment$parsePylonAdapter$effective$badKey$1 = 0;
               if (!PYLON_ADAPTER_KEYS.contains(it)) {
                  var109 = (JsonObject)element$iv;
                  break label302;
               }
            }

            var109 = null;
         }

         String badKey = (String)var109;
         if (badKey != null) {
            $i$f$firstOrNull = 0;
            String var61 = context + ": Unknown key '" + badKey + "'";
            throw new IllegalArgumentException(var61.toString());
         }

         if (obj.has("AdapterRef") && obj.has("PylonAdapterRef")) {
            $i$f$firstOrNull = 0;
            String var59 = context + ": cannot specify both AdapterRef and PylonAdapterRef";
            throw new IllegalArgumentException(var59.toString());
         }

         if (obj.has("LugOffset") && obj.has("Stations")) {
            $i$f$firstOrNull = 0;
            String var57 = context + ": cannot specify both LugOffset and Stations";
            throw new IllegalArgumentException(var57.toString());
         }

         if (obj.has("SideModels") && (obj.has("RightModel") || obj.has("RightTexture"))) {
            $i$f$firstOrNull = 0;
            String var55 = context + ": cannot combine SideModels with RightModel/RightTexture";
            throw new IllegalArgumentException(var55.toString());
         }

         String refKey = obj.has("PylonAdapterRef") ? "PylonAdapterRef" : (obj.has("AdapterRef") ? "AdapterRef" : null);
         if (refKey != null) {
            JsonElement refEl = obj.get(refKey);
            if (!refEl.isJsonPrimitive() || !refEl.getAsJsonPrimitive().isString()) {
               int $i$a$_require_AircraftStoreAttachment$parsePylonAdapter$effective$6 = 0;
               String var70 = context + ": " + refKey + " must be a string";
               throw new IllegalArgumentException(var70.toString());
            }

            String refx = refEl.getAsString();
            var109 = (JsonObject)sharedPylons.get(refx);
            if (var109 == null) {
               var109 = (JsonObject)sharedAdapters.get(refx);
            }

            if (var109 == null) {
               int $i$a$_requireNotNull_AircraftStoreAttachment$parsePylonAdapter$effective$template$1 = 0;
               String var78 = context + ": Unknown " + refKey + " '" + refx + "'";
               throw new IllegalArgumentException(var78.toString());
            }

            JsonObject template = var109;
            Intrinsics.checkNotNull(obj);
            var109 = this.mergePylonTemplate(template, obj, context);
         } else {
            Intrinsics.checkNotNull(obj);
            var109 = obj;
         }
      }

      JsonObject effective = var109;
      Set var110 = effective.keySet();
      Intrinsics.checkNotNullExpressionValue(var110, "keySet(...)");
      Iterable $this$firstOrNull$iv = var110;
      int $i$f$firstOrNull = 0;
      Iterator var62 = $this$firstOrNull$iv.iterator();

      while (true) {
         if (var62.hasNext()) {
            Object element$ivx = var62.next();
            String it = (String)element$ivx;
            int $i$a$_firstOrNull_AircraftStoreAttachment$parsePylonAdapter$badKey$1 = 0;
            if (PYLON_ADAPTER_KEYS.contains(it)) {
               continue;
            }

            var109 = (JsonObject)element$ivx;
            break;
         }

         var109 = null;
         break;
      }

      String badKeyx = (String)var109;
      if (badKeyx != null) {
         $i$f$firstOrNull = 0;
         String var50 = context + ": Unknown key '" + badKeyx + "'";
         throw new IllegalArgumentException(var50.toString());
      } else if (effective.has("LugOffset") && effective.has("Stations")) {
         $i$f$firstOrNull = 0;
         String var48 = context + ": cannot specify both LugOffset and Stations";
         throw new IllegalArgumentException(var48.toString());
      } else if (effective.has("SideModels") && (effective.has("RightModel") || effective.has("RightTexture"))) {
         $i$f$firstOrNull = 0;
         String var46 = context + ": cannot combine SideModels with RightModel/RightTexture";
         throw new IllegalArgumentException(var46.toString());
      } else {
         com.google.gson.JsonElement texture = null;
         com.google.gson.JsonElement model = null;
         Vec3 var113 = null;
         Set var125 = null;
         label236: {
            model = this.parseResourceLocation(effective.get("Model"), context + " Model");
            texture = this.parseResourceLocation(effective.get("Texture"), context + " Texture");
            JsonElement var112 = effective.get("MountAnchor");
            if (var112 != null) {
               JsonElement it = var112;
               int $i$a$_let_AircraftStoreAttachment$parsePylonAdapter$anchor$1 = 0;
               var113 = INSTANCE.vector(it, 8.0, context + " MountAnchor");
               if (var113 != null) {
                  break label236;
               }
            }

            var113 = Vec3.ZERO;
         }

         Vec3 anchor = var113;
         Vec3 lugOffset = null;
         AircraftStoreAttachment.Face lugFace = null;
         Vec3 lugRotationDeg = null;
         if (effective.has("LugOffset")) {
            lugOffset = this.vector(effective.get("LugOffset"), 4.0, context + " LugOffset");
            lugFace = AircraftStoreAttachment.Face.BOTTOM;
            lugRotationDeg = null;
         } else if (effective.has("Stations")) {
            JsonElement var82 = effective.get("Stations");
            JsonArray var114 = var82 instanceof JsonArray ? (JsonArray)var82 : null;
            if ((var82 instanceof JsonArray ? (JsonArray)var82 : null) == null) {
               int $i$a$_requireNotNull_AircraftStoreAttachment$parsePylonAdapter$list$1 = 0;
               String var87 = context + " Stations must be a list";
               throw new IllegalArgumentException(var87.toString());
            }

            JsonArray list = var114;
            if (list.size() != 1) {
               int $i$a$_require_AircraftStoreAttachment$parsePylonAdapter$4 = 0;
               String var85 = context + " Stations must have exactly 1 entry (bottom lug)";
               throw new IllegalArgumentException(var85.toString());
            }

            JsonElement var10001 = list.get(0);
            Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
            Vec3 var10002 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
            AircraftStoreAttachment.Station lugStation = this.station(var10001, var10002, 4.0);
            if (lugStation.getCopies() != null || lugStation.getStores() != null || !lugStation.getExcept().isEmpty()) {
               int $i$a$_require_AircraftStoreAttachment$parsePylonAdapter$5 = 0;
               String var90 = context + " station cannot filter copies or stores";
               throw new IllegalArgumentException(var90.toString());
            }

            lugOffset = lugStation.getPoint();
            lugFace = lugStation.getFace();
            lugRotationDeg = lugStation.getRotationDeg();
         } else {
            lugOffset = Vec3.ZERO;
            lugFace = AircraftStoreAttachment.Face.BOTTOM;
            lugRotationDeg = null;
         }

         JsonElement var115 = effective.get("Rotation");
         Vec3 var116;
         if (var115 != null) {
            JsonElement it = var115;
            int $i$a$_let_AircraftStoreAttachment$parsePylonAdapter$rot$1 = 0;
            var116 = INSTANCE.rotation(it, context + " Rotation");
         } else {
            var116 = null;
         }

         Vec3 rot = var116;
         AircraftStoreAttachment.SideModel var117;
         if (effective.has("SideModels")) {
            JsonElement var129 = effective.get("SideModels");
            Intrinsics.checkNotNullExpressionValue(var129, "get(...)");
            var117 = this.parseAdapterSideModel(var129, texture, context);
         } else if (!effective.has("RightModel") && !effective.has("RightTexture")) {
            var117 = null;
         } else {
            Object var119 = null;
            ResourceLocation var121 = null;
            label211: {
               JsonElement var118 = effective.get("RightModel");
               if (var118 != null) {
                  JsonElement it = var118;
                  int $i$a$_let_AircraftStoreAttachment$parsePylonAdapter$rightModel$rModel$1 = 0;
                  var119 = INSTANCE.parseResourceLocation(it, context + " RightModel");
                  if (var119 != null) {
                     break label211;
                  }
               }

               var119 = model;
            }

            ResourceLocation rModel;
            label206: {
               rModel = ((ResourceLocation)var119);
               JsonElement var120 = effective.get("RightTexture");
               if (var120 != null) {
                  JsonElement it = var120;
                  int $i$a$_let_AircraftStoreAttachment$parsePylonAdapter$rightModel$rTex$1 = 0;
                  var121 = INSTANCE.parseResourceLocation(it, context + " RightTexture");
                  if (var121 != null) {
                     break label206;
                  }
               }

               var121 = texture;
            }

            ResourceLocation rTex = var121;
            var117 = new AircraftStoreAttachment.SideModel(rModel, rTex);
         }

         AircraftStoreAttachment.SideModel rightModel = var117;
         double scale = this.parseAdapterScale(effective.get("Scale"), context);
         String forward = this.parseAdapterForward(effective.get("ModelForward"), context);
         JsonElement var122 = effective.get("MirrorRight");
         Boolean var123;
         if (var122 != null) {
            JsonElement mrEl = var122;
            int $i$a$_let_AircraftStoreAttachment$parsePylonAdapter$mirrorRight$1 = 0;
            if (!mrEl.isJsonPrimitive() || !mrEl.getAsJsonPrimitive().isBoolean()) {
               int $i$a$_require_AircraftStoreAttachment$parsePylonAdapter$mirrorRight$1$1 = 0;
               String var100 = context + " MirrorRight must be boolean";
               throw new IllegalArgumentException(var100.toString());
            }

            var123 = mrEl.getAsBoolean();
         } else {
            var123 = null;
         }

         Boolean mirrorRight;
         label194: {
            mirrorRight = var123;
            JsonElement var124 = effective.get("ExceptStores");
            if (var124 != null) {
               JsonElement it = var124;
               int $i$a$_let_AircraftStoreAttachment$parsePylonAdapter$exceptStores$1 = 0;
               var125 = INSTANCE.ids(it, context + " ExceptStores", 0);
               if (var125 != null) {
                  break label194;
               }
            }

            var125 = SetsKt.emptySet();
         }

         Set exceptStores = var125;
         JsonElement var126 = effective.get("OnlyStores");
         Set var127;
         if (var126 != null) {
            JsonElement it = var126;
            int $i$a$_let_AircraftStoreAttachment$parsePylonAdapter$onlyStores$1 = 0;
            var127 = INSTANCE.ids(it, context + " OnlyStores", 1);
         } else {
            var127 = null;
         }

         Set onlyStores = var127;
         if (onlyStores != null) {
            Set overlap = CollectionsKt.intersect(onlyStores, exceptStores);
            if (!overlap.isEmpty()) {
               int $i$a$_require_AircraftStoreAttachment$parsePylonAdapter$6 = 0;
               String var104 = context + ": OnlyStores and ExceptStores cannot overlap: " + overlap;
               throw new IllegalArgumentException(var104.toString());
            }
         }

         Intrinsics.checkNotNull(anchor);
         List var10005 = Collections.singletonList(new AircraftStoreAttachment.Station(lugOffset, lugFace, null, null, null, lugRotationDeg, 28, null));
         Intrinsics.checkNotNullExpressionValue(var10005, "singletonList(...)");
         AircraftStoreAttachment.RackAdapter rack = new AircraftStoreAttachment.RackAdapter(
            model,
            texture,
            anchor,
            var10005,
            rot,
            rightModel,
            scale,
            forward,
            this.parseAdapterExtraCm(effective, "ExtraFlares", context),
            this.parseAdapterExtraCm(effective, "ExtraChaff", context)
         );
         AircraftStoreAttachment.RackAdapter var128 = rack;
         Vec3 var130 = lugOffset;
         AircraftStoreAttachment.Face var131 = lugFace;
         Vec3 var10003 = lugRotationDeg;
         Set var10004 = Collections.unmodifiableSet(exceptStores);
         Intrinsics.checkNotNullExpressionValue(var10004, "unmodifiableSet(...)");
         Set var132;
         if (onlyStores != null) {
            Set var29 = var10004;
            int $i$a$_let_AircraftStoreAttachment$parsePylonAdapter$7 = 0;
            Set var30 = Collections.unmodifiableSet(onlyStores);
            var128 = rack;
            var130 = lugOffset;
            var131 = lugFace;
            var10003 = lugRotationDeg;
            var10004 = var29;
            var132 = var30;
         } else {
            var132 = null;
         }

         Set var32 = var132;
         Set var33 = var10004;
         Vec3 var34 = var10003;
         AircraftStoreAttachment.Face var35 = var131;
         Vec3 var36 = var130;
         AircraftStoreAttachment.RackAdapter var37 = var128;
         return new AircraftStoreAttachment.PylonAdapter(var37, var36, var35, var34, var33, var32, mirrorRight);
      }
   }

   // $VF: synthetic method
   static AircraftStoreAttachment.PylonAdapter parsePylonAdapter$default(
      AircraftStoreAttachment var0, JsonElement var1, Map var2, Map var3, String var4, int var5, Object var6
   ) {
      if ((var5 & 2) != 0) {
         var2 = MapsKt.emptyMap();
      }

      if ((var5 & 4) != 0) {
         var3 = MapsKt.emptyMap();
      }

      if ((var5 & 8) != 0) {
         var4 = "PylonAdapter";
      }

      return var0.parsePylonAdapter(var1, var2, var3, var4);
   }

   private final AircraftStoreAttachment.RackAdapter parseAdapter(JsonObject raw, Map<String, JsonObject> shared) {
      Set var10000 = raw.keySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "keySet(...)");
      var $this$all$iv = var10000;
      int $i$f$all = 0;
      boolean var64;
      if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
         var64 = true;
      } else {
         Iterator texture = $this$all$iv.iterator();

         while (true) {
            if (!texture.hasNext()) {
               var64 = true;
               break;
            }

            Object element$iv = texture.next();
            String it = (String)element$iv;
            int $i$a$_all_AircraftStoreAttachment$parseAdapter$1 = 0;
            if (!ADAPTER_KEYS.contains(it)) {
               var64 = false;
               break;
            }
         }
      }

      if (!var64) {
         $i$f$all = 0;
         String var22 = "Unknown RackAdapter key";
         throw new IllegalArgumentException(var22.toString());
      } else {
         JsonObject effective = null;
         com.google.gson.JsonElement model = null;
         Vec3 var69 = null;
         Object var67 = null;
         label133: {
            JsonElement var65 = raw.get("AdapterRef");
            if (var65 != null) {
               JsonElement refEl = var65;
               int $i$a$_let_AircraftStoreAttachment$parseAdapter$effective$1 = 0;
               if (!refEl.isJsonPrimitive() || !refEl.getAsJsonPrimitive().isString()) {
                  int $i$a$_require_AircraftStoreAttachment$parseAdapter$effective$1$1 = 0;
                  String var39 = "AdapterRef must be a string";
                  throw new IllegalArgumentException(var39.toString());
               }

               var10000 = (Set)shared.get(refEl.getAsString());
               if (var10000 == null) {
                  int $i$a$_requireNotNull_AircraftStoreAttachment$parseAdapter$effective$1$template$1 = 0;
                  String var47 = "Unknown AdapterRef: " + refEl.getAsString();
                  throw new IllegalArgumentException(var47.toString());
               }

               JsonObject template = (JsonObject)var10000;
               JsonObject rot = template.deepCopy();
               JsonObject merged = rot;
               int $i$a$_also_AircraftStoreAttachment$parseAdapter$effective$1$2 = 0;

               for (Entry var14 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)raw.entrySet()) {
                  Intrinsics.checkNotNull(var14);
                  String k = (String)var14.getKey();
                  JsonElement v = (JsonElement)var14.getValue();
                  if (!Intrinsics.areEqual(k, "AdapterRef")) {
                     merged.add(k, v);
                  }
               }

               var67 = rot;
               if (rot != null) {
                  break label133;
               }
            }

            var67 = raw;
         }

         ResourceLocation texture;
         label117: {
            effective = ((JsonObject)var67);
            model = this.parseResourceLocation(effective.get("Model"), "RackAdapter Model");
            texture = this.parseResourceLocation(effective.get("Texture"), "RackAdapter Texture");
            JsonElement var68 = effective.get("MountAnchor");
            if (var68 != null) {
               JsonElement it = var68;
               int $i$a$_let_AircraftStoreAttachment$parseAdapter$anchor$1 = 0;
               var69 = INSTANCE.vector(it, 8.0, "RackAdapter MountAnchor");
               if (var69 != null) {
                  break label117;
               }
            }

            var69 = Vec3.ZERO;
         }

         Vec3 anchor = var69;
         JsonElement var28 = effective.get("Stations");
         JsonArray var70 = var28 instanceof JsonArray ? (JsonArray)var28 : null;
         if ((var28 instanceof JsonArray ? (JsonArray)var28 : null) == null) {
            int $i$a$_requireNotNull_AircraftStoreAttachment$parseAdapter$list$1 = 0;
            String var37 = "RackAdapter Stations must be a list";
            throw new IllegalArgumentException(var37.toString());
         } else {
            JsonArray list = var70;
            int var29 = list.size();
            if (1 <= var29 ? var29 >= 13 : true) {
               int $i$a$_require_AircraftStoreAttachment$parseAdapter$3 = 0;
               String var35 = "RackAdapter carries 1 to 12 copies";
               throw new IllegalArgumentException(var35.toString());
            } else {
               Iterable $this$map$iv = (Iterable)list;
               int $i$f$map = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  JsonElement var63 = (JsonElement)item$iv$iv;
                  int $i$a$_map_AircraftStoreAttachment$parseAdapter$stations$1 = 0;
                  AircraftStoreAttachment var71 = INSTANCE;
                  Intrinsics.checkNotNull(var63);
                  Vec3 var10002 = Vec3.ZERO;
                  Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                  destination$iv$iv.add(var71.station(var63, var10002, 4.0));
               }

               List stations = (List)destination$iv$iv;
               $this$map$iv = stations;
               $i$f$map = 0;
               boolean var72;
               if ($this$map$iv instanceof Collection && ((Collection)$this$map$iv).isEmpty()) {
                  var72 = true;
               } else {
                  Iterator var49 = $this$map$iv.iterator();

                  while (true) {
                     if (!var49.hasNext()) {
                        var72 = true;
                        break;
                     }

                     destination$iv$iv = (Collection)var49.next();
                     AircraftStoreAttachment.Station it = (AircraftStoreAttachment.Station)destination$iv$iv;
                     int $i$a$_all_AircraftStoreAttachment$parseAdapter$4 = 0;
                     if (it.getCopies() != null || it.getStores() != null || !it.getExcept().isEmpty()) {
                        var72 = false;
                        break;
                     }
                  }
               }

               if (!var72) {
                  $i$f$map = 0;
                  String var45 = "RackAdapter stations carry every copy";
                  throw new IllegalArgumentException(var45.toString());
               } else {
                  JsonElement var73 = effective.get("Rotation");
                  Vec3 var74;
                  if (var73 != null) {
                     JsonElement it = var73;
                     $i$f$mapTo = 0;
                     var74 = INSTANCE.rotation(it, "RackAdapter Rotation");
                  } else {
                     var74 = null;
                  }

                  Vec3 rot = var74;
                  JsonElement var75 = effective.get("SideModels");
                  AircraftStoreAttachment.SideModel var76;
                  if (var75 != null) {
                     JsonElement it = var75;
                     int $i$a$_let_AircraftStoreAttachment$parseAdapter$rightModel$1 = 0;
                     var76 = INSTANCE.parseAdapterSideModel(it, texture, "RackAdapter");
                  } else {
                     var76 = null;
                  }

                  AircraftStoreAttachment.SideModel rightModel = var76;
                  double scale = this.parseAdapterScale(effective.get("Scale"), "RackAdapter");
                  String forward = this.parseAdapterForward(effective.get("ModelForward"), "RackAdapter");
                  Intrinsics.checkNotNull(anchor);
                  List var10005 = Collections.unmodifiableList(stations);
                  Intrinsics.checkNotNullExpressionValue(var10005, "unmodifiableList(...)");
                  return new AircraftStoreAttachment.RackAdapter(
                     model,
                     texture,
                     anchor,
                     var10005,
                     rot,
                     rightModel,
                     scale,
                     forward,
                     this.parseAdapterExtraCm(effective, "ExtraFlares", "RackAdapter"),
                     this.parseAdapterExtraCm(effective, "ExtraChaff", "RackAdapter")
                  );
               }
            }
         }
      }
   }

   // $VF: synthetic method
   static AircraftStoreAttachment.RackAdapter parseAdapter$default(AircraftStoreAttachment var0, JsonObject var1, Map var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = MapsKt.emptyMap();
      }

      return var0.parseAdapter(var1, var2);
   }

   public final void validateStore(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      this.prefersAdapter(store);
      JsonElement var10000 = store.get("NativePayloadModel");
      if (var10000 != null) {
         JsonElement it = var10000;
         int $i$a$_let_AircraftStoreAttachment$validateStore$1 = 0;
         if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isBoolean()) {
            int $i$a$_require_AircraftStoreAttachment$validateStore$1$1 = 0;
            String var22 = "NativePayloadModel must be boolean";
            throw new IllegalArgumentException(var22.toString());
         }

         if (it.getAsBoolean()) {
            boolean var47 = false;
            label182: {
               var10000 = store.get("Category");
               if (Intrinsics.areEqual(var10000 != null ? var10000.getAsString() : null, "ROCKET_POD")) {
                  var10000 = store.get("Capacity");
                  boolean var46;
                  if (var10000 == null) {
                     var46 = false;
                  } else {
                     JsonElement capacity = var10000;
                     int $i$a$_let_AircraftStoreAttachment$validateStore$1$2 = 0;
                     var46 = capacity.isJsonPrimitive()
                        && capacity.getAsJsonPrimitive().isNumber()
                        && capacity.getAsBigDecimal().compareTo(BigDecimal.ONE) == 0;
                  }

                  if (var46 && store.get("FixedRackCount") == null) {
                     var47 = true;
                     break label182;
                  }
               }

               var47 = false;
            }

            if (!var47) {
               int $i$a$_require_AircraftStoreAttachment$validateStore$1$3 = 0;
               String var20 = "NativePayloadModel requires one native rocket";
               throw new IllegalArgumentException(var20.toString());
            }

            String[] var4 = new String[]{"Model", "Texture"};

            for (String key : CollectionsKt.listOf(var4)) {
               var10000 = store.get(key);
               boolean var49;
               if (var10000 != null) {
                  JsonElement value = var10000;
                  int $i$a$_let_AircraftStoreAttachment$validateStore$1$4 = 0;
                  var49 = value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() && ResourceLocation.tryParse(value.getAsString()) != null;
               } else {
                  var49 = false;
               }

               if (!var49) {
                  int $i$a$_require_AircraftStoreAttachment$validateStore$1$5 = 0;
                  String var38 = "NativePayloadModel requires " + key;
                  throw new IllegalArgumentException(var38.toString());
               }
            }
         }
      }

      var10000 = store.get("SideMountAnchors");
      if (var10000 != null) {
         JsonElement itx = var10000;
         int $i$a$_let_AircraftStoreAttachment$validateStore$2 = 0;
         if (!store.has("Model") || !itx.isJsonObject()) {
            int $i$a$_require_AircraftStoreAttachment$validateStore$2$1 = 0;
            String var26 = "SideMountAnchors describes an authored model";
            throw new IllegalArgumentException(var26.toString());
         }

         JsonObject obj = itx.getAsJsonObject();
         Set var51 = obj.keySet();
         String[] var23 = new String[]{"Left", "Right"};
         if (!Intrinsics.areEqual(var51, SetsKt.setOf(var23))) {
            int $i$a$_require_AircraftStoreAttachment$validateStore$2$2 = 0;
            String var42 = "SideMountAnchors needs Left and Right";
            throw new IllegalArgumentException(var42.toString());
         }

         String[] var39 = new String[]{"Left", "Right"};

         for (String key : CollectionsKt.listOf(var39)) {
            INSTANCE.vector(obj.get(key), 8.0, "SideMountAnchors " + key);
         }
      }

      this.sideModel(store);
      var10000 = store.get("MountAxis");
      if (var10000 != null) {
         JsonElement itxx = var10000;
         int $i$a$_let_AircraftStoreAttachment$validateStore$3 = 0;
         if (!store.has("Model")) {
            int $i$a$_require_AircraftStoreAttachment$validateStore$3$1 = 0;
            String var28 = "MountAxis describes an authored model";
            throw new IllegalArgumentException(var28.toString());
         }

         INSTANCE.vector(itxx, 8.0, "MountAxis");
      }

      var10000 = store.get("LaunchOffsetOverride");
      if (var10000 != null) {
         JsonElement itxx = var10000;
         int $i$a$_let_AircraftStoreAttachment$validateStore$4 = 0;
         if (!itxx.isJsonPrimitive() || !itxx.getAsJsonPrimitive().isBoolean() || !store.has("LaunchOffset")) {
            int $i$a$_require_AircraftStoreAttachment$validateStore$4$1 = 0;
            String var30 = "LaunchOffsetOverride is a boolean that needs LaunchOffset";
            throw new IllegalArgumentException(var30.toString());
         }
      }

      var10000 = store.get("RackAdapter");
      if (var10000 != null) {
         JsonElement itxx = var10000;
         int $i$a$_let_AircraftStoreAttachment$validateStore$5 = 0;
         if (!itxx.isJsonObject() || !store.has("Model")) {
            int $i$a$_require_AircraftStoreAttachment$validateStore$5$1 = 0;
            String var32 = "RackAdapter belongs to a modelled fixed rack store";
            throw new IllegalArgumentException(var32.toString());
         }

         AircraftStoreAttachment.RackAdapter var55 = INSTANCE.adapter(store);
         if (var55 == null) {
            String var36 = "Required value was null.";
            throw new IllegalArgumentException(var36.toString());
         }

         AircraftStoreAttachment.RackAdapter adapter = var55;
         int var56 = adapter.getStations().size();
         JsonElement var10001 = store.get("FixedRackCount");
         if (var56 != (var10001 != null ? var10001.getAsInt() : 1)) {
            int $i$a$_require_AircraftStoreAttachment$validateStore$5$2 = 0;
            String var35 = "RackAdapter needs one station per rack copy";
            throw new IllegalArgumentException(var35.toString());
         }
      }
   }

   @JvmOverloads
   @NotNull
   public final AircraftStoreAttachment.Layout layout(
      @NotNull List<? extends Vec3> positions,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      boolean pair,
      boolean internal,
      @NotNull AircraftStoreAttachment.Anchors anchors,
      @Nullable AircraftStoreAttachment.RackAdapter adapter,
      int copies,
      @NotNull Vec3 spacing,
      @Nullable Integer columns,
      @Nullable String store,
      boolean preferAdapter,
      @Nullable Integer only
   ) {
      Intrinsics.checkNotNullParameter(positions, "positions");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      Intrinsics.checkNotNullParameter(spacing, "spacing");
      return layout$default(this, positions, stations, pair, internal, anchors, adapter, copies, spacing, columns, store, preferAdapter, only, null, 4096, null);
   }

   @JvmOverloads
   @NotNull
   public final AircraftStoreAttachment.Layout layout(
      @NotNull List<? extends Vec3> positions,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      boolean pair,
      boolean internal,
      @NotNull AircraftStoreAttachment.Anchors anchors,
      @Nullable AircraftStoreAttachment.RackAdapter adapter,
      int copies,
      @NotNull Vec3 spacing,
      @Nullable Integer columns,
      @Nullable String store,
      boolean preferAdapter
   ) {
      Intrinsics.checkNotNullParameter(positions, "positions");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      Intrinsics.checkNotNullParameter(spacing, "spacing");
      return layout$default(this, positions, stations, pair, internal, anchors, adapter, copies, spacing, columns, store, preferAdapter, null, null, 6144, null);
   }

   @JvmOverloads
   @NotNull
   public final AircraftStoreAttachment.Layout layout(
      @NotNull List<? extends Vec3> positions,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      boolean pair,
      boolean internal,
      @NotNull AircraftStoreAttachment.Anchors anchors,
      @Nullable AircraftStoreAttachment.RackAdapter adapter,
      int copies,
      @NotNull Vec3 spacing,
      @Nullable Integer columns,
      @Nullable String store
   ) {
      Intrinsics.checkNotNullParameter(positions, "positions");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      Intrinsics.checkNotNullParameter(spacing, "spacing");
      return layout$default(this, positions, stations, pair, internal, anchors, adapter, copies, spacing, columns, store, false, null, null, 7168, null);
   }

   @JvmOverloads
   @NotNull
   public final AircraftStoreAttachment.Layout layout(
      @NotNull List<? extends Vec3> positions,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      boolean pair,
      boolean internal,
      @NotNull AircraftStoreAttachment.Anchors anchors,
      @Nullable AircraftStoreAttachment.RackAdapter adapter,
      int copies,
      @NotNull Vec3 spacing,
      @Nullable Integer columns
   ) {
      Intrinsics.checkNotNullParameter(positions, "positions");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      Intrinsics.checkNotNullParameter(spacing, "spacing");
      return layout$default(this, positions, stations, pair, internal, anchors, adapter, copies, spacing, columns, null, false, null, null, 7680, null);
   }

   @JvmOverloads
   @NotNull
   public final AircraftStoreAttachment.Layout layout(
      @NotNull List<? extends Vec3> positions,
      @NotNull List<? extends List<AircraftStoreAttachment.Station>> stations,
      boolean pair,
      boolean internal,
      @NotNull AircraftStoreAttachment.Anchors anchors,
      @Nullable AircraftStoreAttachment.RackAdapter adapter,
      int copies,
      @NotNull Vec3 spacing
   ) {
      Intrinsics.checkNotNullParameter(positions, "positions");
      Intrinsics.checkNotNullParameter(stations, "stations");
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      Intrinsics.checkNotNullParameter(spacing, "spacing");
      return layout$default(this, positions, stations, pair, internal, anchors, adapter, copies, spacing, null, null, false, null, null, 7936, null);
   }

   @JvmOverloads
   public final void validateMount(@NotNull JsonObject mount, @NotNull Map<String, JsonObject> shared) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(shared, "shared");
      validateMount$default(this, mount, shared, null, 4, null);
   }

   @JvmOverloads
   public final void validateMount(@NotNull JsonObject mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      validateMount$default(this, mount, null, null, 6, null);
   }

   @JvmOverloads
   @Nullable
   public final AircraftStoreAttachment.PylonAdapter pylonAdapter(@NotNull JsonObject mount, @NotNull Map<String, JsonObject> sharedPylons) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(sharedPylons, "sharedPylons");
      return pylonAdapter$default(this, mount, sharedPylons, null, 4, null);
   }

   @JvmOverloads
   @Nullable
   public final AircraftStoreAttachment.PylonAdapter pylonAdapter(@NotNull JsonObject mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      return pylonAdapter$default(this, mount, null, null, 6, null);
   }

   @JvmOverloads
   @NotNull
   public final Map<String, AircraftStoreAttachment.RackAdapter> mountAdapters(@NotNull JsonObject mount) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      return mountAdapters$default(this, mount, null, 2, null);
   }

   @JvmOverloads
   @Nullable
   public final AircraftStoreAttachment.RackAdapter adapter(@NotNull JsonObject mount, @NotNull JsonObject store, @Nullable String storeId) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return adapter$default(this, mount, store, storeId, null, 8, null);
   }

   @JvmOverloads
   public final boolean prefersAdapter(@NotNull JsonObject mount, @NotNull JsonObject store, @Nullable String storeId) {
      Intrinsics.checkNotNullParameter(mount, "mount");
      Intrinsics.checkNotNullParameter(store, "store");
      return prefersAdapter$default(this, mount, store, storeId, null, 8, null);
   }

   private static final ResourceLocation sideModel$location(JsonElement right, String key) {
      String var11;
      label43: {
         JsonElement var10000 = right.getAsJsonObject().get(key);
         if (var10000 != null) {
            JsonElement var4 = var10000;
            int $i$a$_takeIf_AircraftStoreAttachment$sideModel$location$text$1 = 0;
            JsonElement var10 = var4.isJsonPrimitive() && var4.getAsJsonPrimitive().isString() ? var4 : null;
            if (var10 != null) {
               var11 = var10.getAsString();
               break label43;
            }
         }

         var11 = null;
      }

      String text = var11;
      if (text == null || text.length() > 128) {
         int $i$a$_require_AircraftStoreAttachment$sideModel$location$1 = 0;
         String var9 = "SideModels " + key + " must be a resource location";
         throw new IllegalArgumentException(var9.toString());
      } else {
         ResourceLocation var12 = ResourceLocation.tryParse(text);
         if (var12 == null) {
            int $i$a$_requireNotNull_AircraftStoreAttachment$sideModel$location$2 = 0;
            String var7 = "SideModels " + key + " must be a resource location";
            throw new IllegalArgumentException(var7.toString());
         } else {
            return var12;
         }
      }
   }

   static {
      String[] var0 = new String[]{
         "Model", "Texture", "MountAnchor", "Stations", "AdapterRef", "Rotation", "SideModels", "Scale", "ModelForward", "ExtraFlares", "ExtraChaff"
      };
      ADAPTER_KEYS = SetsKt.setOf(var0);
      Set var10000 = ADAPTER_KEYS;
      var0 = new String[]{"PylonAdapterRef", "LugOffset", "RightModel", "RightTexture", "MirrorRight", "ExceptStores", "OnlyStores"};
      PYLON_ADAPTER_KEYS = SetsKt.plus(var10000, SetsKt.setOf(var0));
   }

      public static final class AdapterPlacement {
      private final int position;
      @NotNull
      private final Vec3 point;
      @NotNull
      private final AircraftStoreAttachment.RackAdapter adapter;
      @Nullable
      private final Vec3 rotationDeg;

      @JvmOverloads
      public AdapterPlacement(int position, @NotNull Vec3 point, @NotNull AircraftStoreAttachment.RackAdapter adapter, @Nullable Vec3 rotationDeg) {
         super();
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         this.position = position;
         this.point = point;
         this.adapter = adapter;
         this.rotationDeg = rotationDeg;
      }

      // $VF: synthetic method
      public AdapterPlacement(int var1, Vec3 var2, AircraftStoreAttachment.RackAdapter var3, Vec3 var4, int var5, DefaultConstructorMarker var6) {
      this(var1, var2, var3, ((var5 & 8) != 0 ? (null) : var4));
   }

      public final int getPosition() {
         return this.position;
      }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      @NotNull
      public final AircraftStoreAttachment.RackAdapter getAdapter() {
         return this.adapter;
      }

      @Nullable
      public final Vec3 getRotationDeg() {
         return this.rotationDeg;
      }

      @NotNull
      public final AircraftStoreAttachment.AdapterPlacement translated(@NotNull Vec3 offset) {
         Intrinsics.checkNotNullParameter(offset, "offset");
         Vec3 var10002 = this.point.add(offset);
         Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
         return copy$default(this, 0, var10002, null, null, 13, null);
      }

      public final int component1() {
         return this.position;
      }

      @NotNull
      public final Vec3 component2() {
         return this.point;
      }

      @NotNull
      public final AircraftStoreAttachment.RackAdapter component3() {
         return this.adapter;
      }

      @Nullable
      public final Vec3 component4() {
         return this.rotationDeg;
      }

      @NotNull
      public final AircraftStoreAttachment.AdapterPlacement copy(
         int position, @NotNull Vec3 point, @NotNull AircraftStoreAttachment.RackAdapter adapter, @Nullable Vec3 rotationDeg
      ) {
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         return new AircraftStoreAttachment.AdapterPlacement(position, point, adapter, rotationDeg);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.AdapterPlacement copy$default(
         AircraftStoreAttachment.AdapterPlacement var0, int var1, Vec3 var2, AircraftStoreAttachment.RackAdapter var3, Vec3 var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.position;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.point;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.adapter;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.rotationDeg;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "AdapterPlacement(position="
            + this.position
            + ", point="
            + this.point
            + ", adapter="
            + this.adapter
            + ", rotationDeg="
            + this.rotationDeg
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.position);
         result = result * 31 + this.point.hashCode();
         result = result * 31 + this.adapter.hashCode();
         return result * 31 + (this.rotationDeg == null ? 0 : this.rotationDeg.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreAttachment.AdapterPlacement var2)) {
            return false;
         } else if (this.position != var2.position) {
            return false;
         } else if (!Intrinsics.areEqual(this.point, var2.point)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.adapter, var2.adapter) ? false : Intrinsics.areEqual(this.rotationDeg, var2.rotationDeg);
         }
      }

      @JvmOverloads
      public AdapterPlacement(int position, @NotNull Vec3 point, @NotNull AircraftStoreAttachment.RackAdapter adapter) {
         this(position, point, adapter, null, 8, null);
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(adapter, "adapter");
      }
   }

      public static final class Anchors {
      @NotNull
      private final Vec3 top;
      @Nullable
      private final Vec3 left;
      @Nullable
      private final Vec3 right;
      @Nullable
      private final Vec3 axis;
      @NotNull
      private final String modelForward;
      private final double scale;
      @NotNull
      private final Vec3 launchOffset;
      private final boolean launchOffsetOverride;

      @JvmOverloads
      public Anchors(
         @NotNull Vec3 top,
         @Nullable Vec3 left,
         @Nullable Vec3 right,
         @Nullable Vec3 axis,
         @NotNull String modelForward,
         double scale,
         @NotNull Vec3 launchOffset,
         boolean launchOffsetOverride
      ) {
         super();
         Intrinsics.checkNotNullParameter(top, "top");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
         Intrinsics.checkNotNullParameter(launchOffset, "launchOffset");
         this.top = top;
         this.left = left;
         this.right = right;
         this.axis = axis;
         this.modelForward = modelForward;
         this.scale = scale;
         this.launchOffset = launchOffset;
         this.launchOffsetOverride = launchOffsetOverride;
      }

      // $VF: synthetic method
      public Anchors(Vec3 var1, Vec3 var2, Vec3 var3, Vec3 var4, String var5, double var6, Vec3 var8, boolean var9, int var10, DefaultConstructorMarker var11) {
      this(((var10 & 1) != 0 ? (Vec3.ZERO) : var1), ((var10 & 2) != 0 ? (null) : var2), ((var10 & 4) != 0 ? (null) : var3), ((var10 & 8) != 0 ? (null) : var4), ((var10 & 16) != 0 ? ("-Z") : var5), ((var10 & 32) != 0 ? (1.0) : var6), ((var10 & 64) != 0 ? (Vec3.ZERO) : var8), ((var10 & 128) != 0 ? (false) : var9));
   }

      @NotNull
      public final Vec3 getTop() {
         return this.top;
      }

      @Nullable
      public final Vec3 getLeft() {
         return this.left;
      }

      @Nullable
      public final Vec3 getRight() {
         return this.right;
      }

      @Nullable
      public final Vec3 getAxis() {
         return this.axis;
      }

      @NotNull
      public final String getModelForward() {
         return this.modelForward;
      }

      public final double getScale() {
         return this.scale;
      }

      @NotNull
      public final Vec3 getLaunchOffset() {
         return this.launchOffset;
      }

      public final boolean getLaunchOffsetOverride() {
         return this.launchOffsetOverride;
      }

      @NotNull
      public final Vec3 anchor(@NotNull AircraftStoreAttachment.Face face) {
         Intrinsics.checkNotNullParameter(face, "face");

         return switch (face) {
            case BOTTOM -> this.top;
            case LEFT -> {
               yield this.right;
               if (this.right == null) {
                  yield this.top;
               }
            }
            case RIGHT -> {
               yield this.left;
               if (this.left == null) {
                  yield this.top;
               }
            }
            default -> throw new NoWhenBranchMatchedException();
         };
      }

      @NotNull
      public final Vec3 hullDelta(@NotNull Vec3 model) {
         Intrinsics.checkNotNullParameter(model, "model");
         Vec3 d = model.scale(this.scale);
         Vec3 var10000;
         if (Intrinsics.areEqual(this.modelForward, "+Z")) {
            Intrinsics.checkNotNull(d);
            var10000 = d;
         } else {
            var10000 = new Vec3(-d.x, d.y, -d.z);
         }

         return var10000;
      }

      @JvmOverloads
      @NotNull
      public final AircraftStoreAttachment.Placement placement(@NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face, @Nullable Vec3 rotationDeg) {
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         Vec3 anchor = this.anchor(face);
         Vec3 var10000;
         if (this.axis != null && !this.launchOffsetOverride) {
            Vec3 var10002 = this.axis.subtract(anchor);
            Intrinsics.checkNotNullExpressionValue(var10002, "subtract(...)");
            var10000 = point.add(this.hullDelta(var10002));
         } else {
            var10000 = point.add(this.launchOffset);
         }

         Vec3 launch = var10000;
         Intrinsics.checkNotNull(launch);
         return new AircraftStoreAttachment.Placement(point, face, anchor, launch, 0, rotationDeg, 16, null);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.Placement placement$default(
         AircraftStoreAttachment.Anchors var0, Vec3 var1, AircraftStoreAttachment.Face var2, Vec3 var3, int var4, Object var5
      ) {
         if ((var4 & 4) != 0) {
            var3 = null;
         }

         return var0.placement(var1, var2, var3);
      }

      @NotNull
      public final Vec3 component1() {
         return this.top;
      }

      @Nullable
      public final Vec3 component2() {
         return this.left;
      }

      @Nullable
      public final Vec3 component3() {
         return this.right;
      }

      @Nullable
      public final Vec3 component4() {
         return this.axis;
      }

      @NotNull
      public final String component5() {
         return this.modelForward;
      }

      public final double component6() {
         return this.scale;
      }

      @NotNull
      public final Vec3 component7() {
         return this.launchOffset;
      }

      public final boolean component8() {
         return this.launchOffsetOverride;
      }

      @NotNull
      public final AircraftStoreAttachment.Anchors copy(
         @NotNull Vec3 top,
         @Nullable Vec3 left,
         @Nullable Vec3 right,
         @Nullable Vec3 axis,
         @NotNull String modelForward,
         double scale,
         @NotNull Vec3 launchOffset,
         boolean launchOffsetOverride
      ) {
         Intrinsics.checkNotNullParameter(top, "top");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
         Intrinsics.checkNotNullParameter(launchOffset, "launchOffset");
         return new AircraftStoreAttachment.Anchors(top, left, right, axis, modelForward, scale, launchOffset, launchOffsetOverride);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.Anchors copy$default(
         AircraftStoreAttachment.Anchors var0,
         Vec3 var1,
         Vec3 var2,
         Vec3 var3,
         Vec3 var4,
         String var5,
         double var6,
         Vec3 var8,
         boolean var9,
         int var10,
         Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.top;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.left;
         }

         if ((var10 & 4) != 0) {
            var3 = var0.right;
         }

         if ((var10 & 8) != 0) {
            var4 = var0.axis;
         }

         if ((var10 & 16) != 0) {
            var5 = var0.modelForward;
         }

         if ((var10 & 32) != 0) {
            var6 = var0.scale;
         }

         if ((var10 & 64) != 0) {
            var8 = var0.launchOffset;
         }

         if ((var10 & 128) != 0) {
            var9 = var0.launchOffsetOverride;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var8, var9);
      }

      @NotNull
      @Override
      public String toString() {
         return "Anchors(top="
            + this.top
            + ", left="
            + this.left
            + ", right="
            + this.right
            + ", axis="
            + this.axis
            + ", modelForward="
            + this.modelForward
            + ", scale="
            + this.scale
            + ", launchOffset="
            + this.launchOffset
            + ", launchOffsetOverride="
            + this.launchOffsetOverride
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.top.hashCode();
         result = result * 31 + (this.left == null ? 0 : this.left.hashCode());
         result = result * 31 + (this.right == null ? 0 : this.right.hashCode());
         result = result * 31 + (this.axis == null ? 0 : this.axis.hashCode());
         result = result * 31 + this.modelForward.hashCode();
         result = result * 31 + Double.hashCode(this.scale);
         result = result * 31 + this.launchOffset.hashCode();
         return result * 31 + Boolean.hashCode(this.launchOffsetOverride);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreAttachment.Anchors var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.top, var2.top)) {
            return false;
         } else if (!Intrinsics.areEqual(this.left, var2.left)) {
            return false;
         } else if (!Intrinsics.areEqual(this.right, var2.right)) {
            return false;
         } else if (!Intrinsics.areEqual(this.axis, var2.axis)) {
            return false;
         } else if (!Intrinsics.areEqual(this.modelForward, var2.modelForward)) {
            return false;
         } else if (Double.compare(this.scale, var2.scale) != 0) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.launchOffset, var2.launchOffset) ? false : this.launchOffsetOverride == var2.launchOffsetOverride;
         }
      }

      @JvmOverloads
      public Anchors(
         @NotNull Vec3 top,
         @Nullable Vec3 left,
         @Nullable Vec3 right,
         @Nullable Vec3 axis,
         @NotNull String modelForward,
         double scale,
         @NotNull Vec3 launchOffset
      ) {
         this(top, left, right, axis, modelForward, scale, launchOffset, false, 128, null);
         Intrinsics.checkNotNullParameter(top, "top");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
         Intrinsics.checkNotNullParameter(launchOffset, "launchOffset");
      }

      @JvmOverloads
      public Anchors(@NotNull Vec3 top, @Nullable Vec3 left, @Nullable Vec3 right, @Nullable Vec3 axis, @NotNull String modelForward, double scale) {
         this(top, left, right, axis, modelForward, scale, null, false, 192, null);
         Intrinsics.checkNotNullParameter(top, "top");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
      }

      @JvmOverloads
      public Anchors(@NotNull Vec3 top, @Nullable Vec3 left, @Nullable Vec3 right, @Nullable Vec3 axis, @NotNull String modelForward) {
         this(top, left, right, axis, modelForward, 0.0, null, false, 224, null);
         Intrinsics.checkNotNullParameter(top, "top");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
      }

      @JvmOverloads
      public Anchors(@NotNull Vec3 top, @Nullable Vec3 left, @Nullable Vec3 right, @Nullable Vec3 axis) {
         this(top, left, right, axis, null, 0.0, null, false, 240, null);
         Intrinsics.checkNotNullParameter(top, "top");
      }

      @JvmOverloads
      public Anchors(@NotNull Vec3 top, @Nullable Vec3 left, @Nullable Vec3 right) {
         this(top, left, right, null, null, 0.0, null, false, 248, null);
         Intrinsics.checkNotNullParameter(top, "top");
      }

      @JvmOverloads
      public Anchors(@NotNull Vec3 top, @Nullable Vec3 left) {
         this(top, left, null, null, null, 0.0, null, false, 252, null);
         Intrinsics.checkNotNullParameter(top, "top");
      }

      @JvmOverloads
      public Anchors(@NotNull Vec3 top) {
         this(top, null, null, null, null, 0.0, null, false, 254, null);
         Intrinsics.checkNotNullParameter(top, "top");
      }

      @JvmOverloads
      public Anchors() {
         this(null, null, null, null, null, 0.0, null, false, 255, null);
      }

      @JvmOverloads
      @NotNull
      public final AircraftStoreAttachment.Placement placement(@NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face) {
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         return placement$default(this, point, face, null, 4, null);
      }

      // $VF: synthetic class
            public class WhenMappings {
         // $VF: synthetic field
         public static final int[] $EnumSwitchMapping$0;

         static {
            int[] var0 = new int[AircraftStoreAttachment.Face.values().length];

            try {
               var0[AircraftStoreAttachment.Face.BOTTOM.ordinal()] = 1;
            } catch (NoSuchFieldError var4) {
            }

            try {
               var0[AircraftStoreAttachment.Face.LEFT.ordinal()] = 2;
            } catch (NoSuchFieldError var3) {
            }

            try {
               var0[AircraftStoreAttachment.Face.RIGHT.ordinal()] = 3;
            } catch (NoSuchFieldError var2) {
            }

            $EnumSwitchMapping$0 = var0;
         }
      }
   }

      public static enum Face {
      BOTTOM("bottom"),
      LEFT("left"),
      RIGHT("right");

      @NotNull
      public static final AircraftStoreAttachment.Face.Companion Companion = new AircraftStoreAttachment.Face.Companion(null);
      @NotNull
      private final String key;
      // $VF: synthetic field
      private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

      private Face(String key) {
         this.key = key;
      }

      @NotNull
      public final String getKey() {
         return this.key;
      }

      @NotNull
      public final AircraftStoreAttachment.Face mirrored() {
         return switch (this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case BOTTOM -> BOTTOM;
            default -> throw new NoWhenBranchMatchedException();
         };
      }

      @NotNull
      public static EnumEntries<AircraftStoreAttachment.Face> getEntries() {
         return $ENTRIES;
      }

      // $VF: synthetic method
      private static final AircraftStoreAttachment.Face[] $values() {
         return new AircraftStoreAttachment.Face[]{BOTTOM, LEFT, RIGHT};
      }

      @JvmStatic
      @NotNull
      public static final AircraftStoreAttachment.Face of(@NotNull String key) {
         return Companion.of(key);
      }

                  public static final class Companion {
         private Companion() {
         }

         @JvmStatic
         @NotNull
         public final AircraftStoreAttachment.Face of(@NotNull String key) {
            Intrinsics.checkNotNullParameter(key, "key");
            Iterable $this$firstOrNull$iv = (Iterable)AircraftStoreAttachment.Face.getEntries();
            int $i$f$firstOrNull = 0;
            Iterator var4 = $this$firstOrNull$iv.iterator();

            Object var10000;
            while (true) {
               if (var4.hasNext()) {
                  Object element$iv = var4.next();
                  AircraftStoreAttachment.Face it = (AircraftStoreAttachment.Face)element$iv;
                  int $i$a$_firstOrNull_AircraftStoreAttachment$Face$Companion$of$1 = 0;
                  if (!Intrinsics.areEqual(it.getKey(), key)) {
                     continue;
                  }

                  var10000 = (AircraftStoreAttachment.Face)element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            var10000 = var10000;
            if (var10000 == null) {
               throw new IllegalArgumentException("Face must be bottom, left or right");
            } else {
               return ((Face)var10000);
            }
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }

      // $VF: synthetic class
            public class WhenMappings {
         // $VF: synthetic field
         public static final int[] $EnumSwitchMapping$0;

         static {
            int[] var0 = new int[AircraftStoreAttachment.Face.values().length];

            try {
               var0[AircraftStoreAttachment.Face.LEFT.ordinal()] = 1;
            } catch (NoSuchFieldError var4) {
            }

            try {
               var0[AircraftStoreAttachment.Face.RIGHT.ordinal()] = 2;
            } catch (NoSuchFieldError var3) {
            }

            try {
               var0[AircraftStoreAttachment.Face.BOTTOM.ordinal()] = 3;
            } catch (NoSuchFieldError var2) {
            }

            $EnumSwitchMapping$0 = var0;
         }
      }
   }

         public static final class Layout {
      @NotNull
      private final List<AircraftStoreAttachment.Placement> placements;
      @NotNull
      private final List<AircraftStoreAttachment.AdapterPlacement> adapters;

      public Layout(@NotNull List<AircraftStoreAttachment.Placement> placements, @NotNull List<AircraftStoreAttachment.AdapterPlacement> adapters) {
         super();
         Intrinsics.checkNotNullParameter(placements, "placements");
         Intrinsics.checkNotNullParameter(adapters, "adapters");
         this.placements = placements;
         this.adapters = adapters;
      }

      @NotNull
      public final List<AircraftStoreAttachment.Placement> getPlacements() {
         return this.placements;
      }

      @NotNull
      public final List<AircraftStoreAttachment.AdapterPlacement> getAdapters() {
         return this.adapters;
      }

      @NotNull
      public final List<Vec3> getPoints() {
         Iterable $this$map$iv = this.placements;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            AircraftStoreAttachment.Placement it = (AircraftStoreAttachment.Placement)item$iv$iv;
            int $i$a$_map_AircraftStoreAttachment$Layout$points$1 = 0;
            destination$iv$iv.add(it.getPoint());
         }

         return (List<Vec3>)destination$iv$iv;
      }

      @NotNull
      public final List<AircraftStoreAttachment.Placement> component1() {
         return this.placements;
      }

      @NotNull
      public final List<AircraftStoreAttachment.AdapterPlacement> component2() {
         return this.adapters;
      }

      @NotNull
      public final AircraftStoreAttachment.Layout copy(
         @NotNull List<AircraftStoreAttachment.Placement> placements, @NotNull List<AircraftStoreAttachment.AdapterPlacement> adapters
      ) {
         Intrinsics.checkNotNullParameter(placements, "placements");
         Intrinsics.checkNotNullParameter(adapters, "adapters");
         return new AircraftStoreAttachment.Layout(placements, adapters);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.Layout copy$default(AircraftStoreAttachment.Layout var0, List var1, List var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.placements;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.adapters;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Layout(placements=" + this.placements + ", adapters=" + this.adapters + ")";
      }

      @Override
      public int hashCode() {
         int result = this.placements.hashCode();
         return result * 31 + this.adapters.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreAttachment.Layout var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.placements, var2.placements) ? false : Intrinsics.areEqual(this.adapters, var2.adapters);
         }
      }
   }

      public static final class Placement {
      @NotNull
      private final Vec3 point;
      @NotNull
      private final AircraftStoreAttachment.Face face;
      @NotNull
      private final Vec3 anchor;
      @NotNull
      private final Vec3 launch;
      private final int position;
      @Nullable
      private final Vec3 rotationDeg;

      @JvmOverloads
      public Placement(
         @NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face, @NotNull Vec3 anchor, @NotNull Vec3 launch, int position, @Nullable Vec3 rotationDeg
      ) {
         super();
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(launch, "launch");
         this.point = point;
         this.face = face;
         this.anchor = anchor;
         this.launch = launch;
         this.position = position;
         this.rotationDeg = rotationDeg;
      }

      // $VF: synthetic method
      public Placement(Vec3 var1, AircraftStoreAttachment.Face var2, Vec3 var3, Vec3 var4, int var5, Vec3 var6, int var7, DefaultConstructorMarker var8) {
      this(var1, var2, var3, var4, ((var7 & 16) != 0 ? (-1) : var5), ((var7 & 32) != 0 ? (null) : var6));
   }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      @NotNull
      public final AircraftStoreAttachment.Face getFace() {
         return this.face;
      }

      @NotNull
      public final Vec3 getAnchor() {
         return this.anchor;
      }

      @NotNull
      public final Vec3 getLaunch() {
         return this.launch;
      }

      public final int getPosition() {
         return this.position;
      }

      @Nullable
      public final Vec3 getRotationDeg() {
         return this.rotationDeg;
      }

      @NotNull
      public final AircraftStoreAttachment.Placement translated(@NotNull Vec3 offset) {
         Intrinsics.checkNotNullParameter(offset, "offset");
         Vec3 var10001 = this.point.add(offset);
         Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
         Vec3 var10004 = this.launch.add(offset);
         Intrinsics.checkNotNullExpressionValue(var10004, "add(...)");
         return copy$default(this, var10001, null, null, var10004, 0, null, 54, null);
      }

      @NotNull
      public final Vec3 component1() {
         return this.point;
      }

      @NotNull
      public final AircraftStoreAttachment.Face component2() {
         return this.face;
      }

      @NotNull
      public final Vec3 component3() {
         return this.anchor;
      }

      @NotNull
      public final Vec3 component4() {
         return this.launch;
      }

      public final int component5() {
         return this.position;
      }

      @Nullable
      public final Vec3 component6() {
         return this.rotationDeg;
      }

      @NotNull
      public final AircraftStoreAttachment.Placement copy(
         @NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face, @NotNull Vec3 anchor, @NotNull Vec3 launch, int position, @Nullable Vec3 rotationDeg
      ) {
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(launch, "launch");
         return new AircraftStoreAttachment.Placement(point, face, anchor, launch, position, rotationDeg);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.Placement copy$default(
         AircraftStoreAttachment.Placement var0, Vec3 var1, AircraftStoreAttachment.Face var2, Vec3 var3, Vec3 var4, int var5, Vec3 var6, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.point;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.face;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.anchor;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.launch;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.position;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.rotationDeg;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Placement(point="
            + this.point
            + ", face="
            + this.face
            + ", anchor="
            + this.anchor
            + ", launch="
            + this.launch
            + ", position="
            + this.position
            + ", rotationDeg="
            + this.rotationDeg
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.point.hashCode();
         result = result * 31 + this.face.hashCode();
         result = result * 31 + this.anchor.hashCode();
         result = result * 31 + this.launch.hashCode();
         result = result * 31 + Integer.hashCode(this.position);
         return result * 31 + (this.rotationDeg == null ? 0 : this.rotationDeg.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreAttachment.Placement var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.point, var2.point)) {
            return false;
         } else if (this.face != var2.face) {
            return false;
         } else if (!Intrinsics.areEqual(this.anchor, var2.anchor)) {
            return false;
         } else if (!Intrinsics.areEqual(this.launch, var2.launch)) {
            return false;
         } else {
            return this.position != var2.position ? false : Intrinsics.areEqual(this.rotationDeg, var2.rotationDeg);
         }
      }

      @JvmOverloads
      public Placement(@NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face, @NotNull Vec3 anchor, @NotNull Vec3 launch, int position) {
         this(point, face, anchor, launch, position, null, 32, null);
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(launch, "launch");
      }

      @JvmOverloads
      public Placement(@NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face, @NotNull Vec3 anchor, @NotNull Vec3 launch) {
         this(point, face, anchor, launch, 0, null, 48, null);
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(launch, "launch");
      }
   }

         public static final class PylonAdapter {
      @NotNull
      private final AircraftStoreAttachment.RackAdapter adapter;
      @NotNull
      private final Vec3 lugOffset;
      @NotNull
      private final AircraftStoreAttachment.Face lugFace;
      @Nullable
      private final Vec3 lugRotationDeg;
      @NotNull
      private final Set<String> exceptStores;
      @Nullable
      private final Set<String> onlyStores;
      @Nullable
      private final Boolean mirrorRight;

      @JvmOverloads
      public PylonAdapter(
         @NotNull AircraftStoreAttachment.RackAdapter adapter,
         @NotNull Vec3 lugOffset,
         @NotNull AircraftStoreAttachment.Face lugFace,
         @Nullable Vec3 lugRotationDeg,
         @NotNull Set<String> exceptStores,
         @Nullable Set<String> onlyStores,
         @Nullable Boolean mirrorRight
      ) {
         super();
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         Intrinsics.checkNotNullParameter(lugOffset, "lugOffset");
         Intrinsics.checkNotNullParameter(lugFace, "lugFace");
         Intrinsics.checkNotNullParameter(exceptStores, "exceptStores");
         this.adapter = adapter;
         this.lugOffset = lugOffset;
         this.lugFace = lugFace;
         this.lugRotationDeg = lugRotationDeg;
         this.exceptStores = exceptStores;
         this.onlyStores = onlyStores;
         this.mirrorRight = mirrorRight;
      }

      // $VF: synthetic method
      public PylonAdapter(
         AircraftStoreAttachment.RackAdapter var1,
         Vec3 var2,
         AircraftStoreAttachment.Face var3,
         Vec3 var4,
         Set var5,
         Set var6,
         Boolean var7,
         int var8,
         DefaultConstructorMarker var9
      ) {
      this(var1, ((var8 & 2) != 0 ? (Vec3.ZERO) : var2), ((var8 & 4) != 0 ? (AircraftStoreAttachment.Face.BOTTOM) : var3), ((var8 & 8) != 0 ? (null) : var4), ((var8 & 16) != 0 ? (SetsKt.emptySet()) : var5), ((var8 & 32) != 0 ? (null) : var6), ((var8 & 64) != 0 ? (null) : var7));
   }

      @NotNull
      public final AircraftStoreAttachment.RackAdapter getAdapter() {
         return this.adapter;
      }

      @NotNull
      public final Vec3 getLugOffset() {
         return this.lugOffset;
      }

      @NotNull
      public final AircraftStoreAttachment.Face getLugFace() {
         return this.lugFace;
      }

      @Nullable
      public final Vec3 getLugRotationDeg() {
         return this.lugRotationDeg;
      }

      @NotNull
      public final Set<String> getExceptStores() {
         return this.exceptStores;
      }

      @Nullable
      public final Set<String> getOnlyStores() {
         return this.onlyStores;
      }

      @Nullable
      public final Boolean getMirrorRight() {
         return this.mirrorRight;
      }

      @NotNull
      public final ResourceLocation getModel() {
         return this.adapter.getModel();
      }

      @NotNull
      public final ResourceLocation getTexture() {
         return this.adapter.getTexture();
      }

      @NotNull
      public final Vec3 getAnchor() {
         return this.adapter.getAnchor();
      }

      @Nullable
      public final Vec3 getRotationDeg() {
         return this.adapter.getRotationDeg();
      }

      @Nullable
      public final AircraftStoreAttachment.SideModel getRightModel() {
         return this.adapter.getRightModel();
      }

      public final double getScale() {
         return this.adapter.getScale();
      }

      @NotNull
      public final String getModelForward() {
         return this.adapter.getModelForward();
      }

      public final int getExtraFlares() {
         return this.adapter.getExtraFlares();
      }

      public final int getExtraChaff() {
         return this.adapter.getExtraChaff();
      }

      public final boolean appliesTo(@Nullable String storeId) {
         if (storeId != null && this.exceptStores.contains(storeId)) {
            return false;
         } else {
            return this.onlyStores == null ? true : storeId != null && this.onlyStores.contains(storeId);
         }
      }

      public final boolean shouldMirror(boolean pair, int index, @NotNull Vec3 position) {
         Intrinsics.checkNotNullParameter(position, "position");
         return pair ? (this.mirrorRight != null ? this.mirrorRight : true) && index == 1 : Intrinsics.areEqual(this.mirrorRight, true) && position.x < 0.0;
      }

      @NotNull
      public final Vec3 effectiveLugOffset(boolean mirror) {
         return mirror && this.lugOffset.x != 0.0 ? new Vec3(-this.lugOffset.x, this.lugOffset.y, this.lugOffset.z) : this.lugOffset;
      }

      @NotNull
      public final AircraftStoreAttachment.Face effectiveLugFace(boolean mirror) {
         return mirror ? this.lugFace.mirrored() : this.lugFace;
      }

      @Nullable
      public final Vec3 effectiveRotationDeg(boolean mirror) {
         Vec3 var6;
         if (mirror) {
            var6 = this.adapter.getRotationDeg();
            if (var6 != null) {
               Vec3 var2 = var6;
               AircraftStoreAttachment var3 = AircraftStoreAttachment.INSTANCE;
               int $i$a$_let_AircraftStoreAttachment$PylonAdapter$effectiveRotationDeg$1 = 0;
               var6 = var3.mirrorRotation(var2);
            } else {
               var6 = null;
            }
         } else {
            var6 = this.adapter.getRotationDeg();
         }

         return var6;
      }

      @Nullable
      public final Vec3 effectiveLugRotationDeg(boolean mirror) {
         Vec3 pylonRot = this.effectiveRotationDeg(mirror);
         Vec3 var10000;
         if (mirror) {
            if (this.lugRotationDeg != null) {
               Vec3 var4 = this.lugRotationDeg;
               AircraftStoreAttachment var5 = AircraftStoreAttachment.INSTANCE;
               int $i$a$_let_AircraftStoreAttachment$PylonAdapter$effectiveLugRotationDeg$stationRot$1 = 0;
               var10000 = var5.mirrorRotation(var4);
            } else {
               var10000 = null;
            }
         } else {
            var10000 = this.lugRotationDeg;
         }

         Vec3 stationRot = var10000;
         return AircraftStoreAttachment.INSTANCE.combineRotation(pylonRot, stationRot);
      }

      @NotNull
      public final AircraftStoreAttachment.RackAdapter component1() {
         return this.adapter;
      }

      @NotNull
      public final Vec3 component2() {
         return this.lugOffset;
      }

      @NotNull
      public final AircraftStoreAttachment.Face component3() {
         return this.lugFace;
      }

      @Nullable
      public final Vec3 component4() {
         return this.lugRotationDeg;
      }

      @NotNull
      public final Set<String> component5() {
         return this.exceptStores;
      }

      @Nullable
      public final Set<String> component6() {
         return this.onlyStores;
      }

      @Nullable
      public final Boolean component7() {
         return this.mirrorRight;
      }

      @NotNull
      public final AircraftStoreAttachment.PylonAdapter copy(
         @NotNull AircraftStoreAttachment.RackAdapter adapter,
         @NotNull Vec3 lugOffset,
         @NotNull AircraftStoreAttachment.Face lugFace,
         @Nullable Vec3 lugRotationDeg,
         @NotNull Set<String> exceptStores,
         @Nullable Set<String> onlyStores,
         @Nullable Boolean mirrorRight
      ) {
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         Intrinsics.checkNotNullParameter(lugOffset, "lugOffset");
         Intrinsics.checkNotNullParameter(lugFace, "lugFace");
         Intrinsics.checkNotNullParameter(exceptStores, "exceptStores");
         return new AircraftStoreAttachment.PylonAdapter(adapter, lugOffset, lugFace, lugRotationDeg, exceptStores, onlyStores, mirrorRight);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.PylonAdapter copy$default(
         AircraftStoreAttachment.PylonAdapter var0,
         AircraftStoreAttachment.RackAdapter var1,
         Vec3 var2,
         AircraftStoreAttachment.Face var3,
         Vec3 var4,
         Set var5,
         Set var6,
         Boolean var7,
         int var8,
         Object var9
      ) {
         if ((var8 & 1) != 0) {
            var1 = var0.adapter;
         }

         if ((var8 & 2) != 0) {
            var2 = var0.lugOffset;
         }

         if ((var8 & 4) != 0) {
            var3 = var0.lugFace;
         }

         if ((var8 & 8) != 0) {
            var4 = var0.lugRotationDeg;
         }

         if ((var8 & 16) != 0) {
            var5 = var0.exceptStores;
         }

         if ((var8 & 32) != 0) {
            var6 = var0.onlyStores;
         }

         if ((var8 & 64) != 0) {
            var7 = var0.mirrorRight;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "PylonAdapter(adapter="
            + this.adapter
            + ", lugOffset="
            + this.lugOffset
            + ", lugFace="
            + this.lugFace
            + ", lugRotationDeg="
            + this.lugRotationDeg
            + ", exceptStores="
            + this.exceptStores
            + ", onlyStores="
            + this.onlyStores
            + ", mirrorRight="
            + this.mirrorRight
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.adapter.hashCode();
         result = result * 31 + this.lugOffset.hashCode();
         result = result * 31 + this.lugFace.hashCode();
         result = result * 31 + (this.lugRotationDeg == null ? 0 : this.lugRotationDeg.hashCode());
         result = result * 31 + this.exceptStores.hashCode();
         result = result * 31 + (this.onlyStores == null ? 0 : this.onlyStores.hashCode());
         return result * 31 + (this.mirrorRight == null ? 0 : this.mirrorRight.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreAttachment.PylonAdapter var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.adapter, var2.adapter)) {
            return false;
         } else if (!Intrinsics.areEqual(this.lugOffset, var2.lugOffset)) {
            return false;
         } else if (this.lugFace != var2.lugFace) {
            return false;
         } else if (!Intrinsics.areEqual(this.lugRotationDeg, var2.lugRotationDeg)) {
            return false;
         } else if (!Intrinsics.areEqual(this.exceptStores, var2.exceptStores)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.onlyStores, var2.onlyStores) ? false : Intrinsics.areEqual(this.mirrorRight, var2.mirrorRight);
         }
      }

      @JvmOverloads
      public PylonAdapter(
         @NotNull AircraftStoreAttachment.RackAdapter adapter,
         @NotNull Vec3 lugOffset,
         @NotNull AircraftStoreAttachment.Face lugFace,
         @Nullable Vec3 lugRotationDeg,
         @NotNull Set<String> exceptStores,
         @Nullable Set<String> onlyStores
      ) {
         this(adapter, lugOffset, lugFace, lugRotationDeg, exceptStores, onlyStores, null, 64, null);
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         Intrinsics.checkNotNullParameter(lugOffset, "lugOffset");
         Intrinsics.checkNotNullParameter(lugFace, "lugFace");
         Intrinsics.checkNotNullParameter(exceptStores, "exceptStores");
      }

      @JvmOverloads
      public PylonAdapter(
         @NotNull AircraftStoreAttachment.RackAdapter adapter,
         @NotNull Vec3 lugOffset,
         @NotNull AircraftStoreAttachment.Face lugFace,
         @Nullable Vec3 lugRotationDeg,
         @NotNull Set<String> exceptStores
      ) {
         this(adapter, lugOffset, lugFace, lugRotationDeg, exceptStores, null, null, 96, null);
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         Intrinsics.checkNotNullParameter(lugOffset, "lugOffset");
         Intrinsics.checkNotNullParameter(lugFace, "lugFace");
         Intrinsics.checkNotNullParameter(exceptStores, "exceptStores");
      }

      @JvmOverloads
      public PylonAdapter(
         @NotNull AircraftStoreAttachment.RackAdapter adapter,
         @NotNull Vec3 lugOffset,
         @NotNull AircraftStoreAttachment.Face lugFace,
         @Nullable Vec3 lugRotationDeg
      ) {
         this(adapter, lugOffset, lugFace, lugRotationDeg, null, null, null, 112, null);
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         Intrinsics.checkNotNullParameter(lugOffset, "lugOffset");
         Intrinsics.checkNotNullParameter(lugFace, "lugFace");
      }

      @JvmOverloads
      public PylonAdapter(@NotNull AircraftStoreAttachment.RackAdapter adapter, @NotNull Vec3 lugOffset, @NotNull AircraftStoreAttachment.Face lugFace) {
         this(adapter, lugOffset, lugFace, null, null, null, null, 120, null);
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         Intrinsics.checkNotNullParameter(lugOffset, "lugOffset");
         Intrinsics.checkNotNullParameter(lugFace, "lugFace");
      }

      @JvmOverloads
      public PylonAdapter(@NotNull AircraftStoreAttachment.RackAdapter adapter, @NotNull Vec3 lugOffset) {
         this(adapter, lugOffset, null, null, null, null, null, 124, null);
         Intrinsics.checkNotNullParameter(adapter, "adapter");
         Intrinsics.checkNotNullParameter(lugOffset, "lugOffset");
      }

      @JvmOverloads
      public PylonAdapter(@NotNull AircraftStoreAttachment.RackAdapter adapter) {
         this(adapter, null, null, null, null, null, null, 126, null);
         Intrinsics.checkNotNullParameter(adapter, "adapter");
      }
   }

      public static final class RackAdapter {
      @NotNull
      private final ResourceLocation model;
      @NotNull
      private final ResourceLocation texture;
      @NotNull
      private final Vec3 anchor;
      @NotNull
      private final List<AircraftStoreAttachment.Station> stations;
      @Nullable
      private final Vec3 rotationDeg;
      @Nullable
      private final AircraftStoreAttachment.SideModel rightModel;
      private final double scale;
      @NotNull
      private final String modelForward;
      private final int extraFlares;
      private final int extraChaff;

      @JvmOverloads
      public RackAdapter(
         @NotNull ResourceLocation model,
         @NotNull ResourceLocation texture,
         @NotNull Vec3 anchor,
         @NotNull List<AircraftStoreAttachment.Station> stations,
         @Nullable Vec3 rotationDeg,
         @Nullable AircraftStoreAttachment.SideModel rightModel,
         double scale,
         @NotNull String modelForward,
         int extraFlares,
         int extraChaff
      ) {
         super();
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(stations, "stations");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
         this.model = model;
         this.texture = texture;
         this.anchor = anchor;
         this.stations = stations;
         this.rotationDeg = rotationDeg;
         this.rightModel = rightModel;
         this.scale = scale;
         this.modelForward = modelForward;
         this.extraFlares = extraFlares;
         this.extraChaff = extraChaff;
      }

      // $VF: synthetic method
      public RackAdapter(
         ResourceLocation var1,
         ResourceLocation var2,
         Vec3 var3,
         List var4,
         Vec3 var5,
         AircraftStoreAttachment.SideModel var6,
         double var7,
         String var9,
         int var10,
         int var11,
         int var12,
         DefaultConstructorMarker var13
      ) {
      this(var1, var2, var3, var4, ((var12 & 16) != 0 ? (null) : var5), ((var12 & 32) != 0 ? (null) : var6), ((var12 & 64) != 0 ? (1.0) : var7), ((var12 & 128) != 0 ? ("-Z") : var9), ((var12 & 256) != 0 ? (0) : var10), ((var12 & 512) != 0 ? (0) : var11));
   }

      @NotNull
      public final ResourceLocation getModel() {
         return this.model;
      }

      @NotNull
      public final ResourceLocation getTexture() {
         return this.texture;
      }

      @NotNull
      public final Vec3 getAnchor() {
         return this.anchor;
      }

      @NotNull
      public final List<AircraftStoreAttachment.Station> getStations() {
         return this.stations;
      }

      @Nullable
      public final Vec3 getRotationDeg() {
         return this.rotationDeg;
      }

      @Nullable
      public final AircraftStoreAttachment.SideModel getRightModel() {
         return this.rightModel;
      }

      public final double getScale() {
         return this.scale;
      }

      @NotNull
      public final String getModelForward() {
         return this.modelForward;
      }

      public final int getExtraFlares() {
         return this.extraFlares;
      }

      public final int getExtraChaff() {
         return this.extraChaff;
      }

      @NotNull
      public final ResourceLocation modelAt(@NotNull Vec3 point) {
         Intrinsics.checkNotNullParameter(point, "point");
         return point.x < 0.0 && this.rightModel != null ? this.rightModel.getModel() : this.model;
      }

      @NotNull
      public final ResourceLocation textureAt(@NotNull Vec3 point) {
         Intrinsics.checkNotNullParameter(point, "point");
         return point.x < 0.0 && this.rightModel != null ? this.rightModel.getTexture() : this.texture;
      }

      public final float getMountYawDegrees() {
         return AircraftStoreModelForward.INSTANCE.mountYawDegrees(this.modelForward);
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.model;
      }

      @NotNull
      public final ResourceLocation component2() {
         return this.texture;
      }

      @NotNull
      public final Vec3 component3() {
         return this.anchor;
      }

      @NotNull
      public final List<AircraftStoreAttachment.Station> component4() {
         return this.stations;
      }

      @Nullable
      public final Vec3 component5() {
         return this.rotationDeg;
      }

      @Nullable
      public final AircraftStoreAttachment.SideModel component6() {
         return this.rightModel;
      }

      public final double component7() {
         return this.scale;
      }

      @NotNull
      public final String component8() {
         return this.modelForward;
      }

      public final int component9() {
         return this.extraFlares;
      }

      public final int component10() {
         return this.extraChaff;
      }

      @NotNull
      public final AircraftStoreAttachment.RackAdapter copy(
         @NotNull ResourceLocation model,
         @NotNull ResourceLocation texture,
         @NotNull Vec3 anchor,
         @NotNull List<AircraftStoreAttachment.Station> stations,
         @Nullable Vec3 rotationDeg,
         @Nullable AircraftStoreAttachment.SideModel rightModel,
         double scale,
         @NotNull String modelForward,
         int extraFlares,
         int extraChaff
      ) {
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(stations, "stations");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
         return new AircraftStoreAttachment.RackAdapter(model, texture, anchor, stations, rotationDeg, rightModel, scale, modelForward, extraFlares, extraChaff);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.RackAdapter copy$default(
         AircraftStoreAttachment.RackAdapter var0,
         ResourceLocation var1,
         ResourceLocation var2,
         Vec3 var3,
         List var4,
         Vec3 var5,
         AircraftStoreAttachment.SideModel var6,
         double var7,
         String var9,
         int var10,
         int var11,
         int var12,
         Object var13
      ) {
         if ((var12 & 1) != 0) {
            var1 = var0.model;
         }

         if ((var12 & 2) != 0) {
            var2 = var0.texture;
         }

         if ((var12 & 4) != 0) {
            var3 = var0.anchor;
         }

         if ((var12 & 8) != 0) {
            var4 = var0.stations;
         }

         if ((var12 & 16) != 0) {
            var5 = var0.rotationDeg;
         }

         if ((var12 & 32) != 0) {
            var6 = var0.rightModel;
         }

         if ((var12 & 64) != 0) {
            var7 = var0.scale;
         }

         if ((var12 & 128) != 0) {
            var9 = var0.modelForward;
         }

         if ((var12 & 256) != 0) {
            var10 = var0.extraFlares;
         }

         if ((var12 & 512) != 0) {
            var11 = var0.extraChaff;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9, var10, var11);
      }

      @NotNull
      @Override
      public String toString() {
         return "RackAdapter(model="
            + this.model
            + ", texture="
            + this.texture
            + ", anchor="
            + this.anchor
            + ", stations="
            + this.stations
            + ", rotationDeg="
            + this.rotationDeg
            + ", rightModel="
            + this.rightModel
            + ", scale="
            + this.scale
            + ", modelForward="
            + this.modelForward
            + ", extraFlares="
            + this.extraFlares
            + ", extraChaff="
            + this.extraChaff
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.model.hashCode();
         result = result * 31 + this.texture.hashCode();
         result = result * 31 + this.anchor.hashCode();
         result = result * 31 + this.stations.hashCode();
         result = result * 31 + (this.rotationDeg == null ? 0 : this.rotationDeg.hashCode());
         result = result * 31 + (this.rightModel == null ? 0 : this.rightModel.hashCode());
         result = result * 31 + Double.hashCode(this.scale);
         result = result * 31 + this.modelForward.hashCode();
         result = result * 31 + Integer.hashCode(this.extraFlares);
         return result * 31 + Integer.hashCode(this.extraChaff);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreAttachment.RackAdapter var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.model, var2.model)) {
            return false;
         } else if (!Intrinsics.areEqual(this.texture, var2.texture)) {
            return false;
         } else if (!Intrinsics.areEqual(this.anchor, var2.anchor)) {
            return false;
         } else if (!Intrinsics.areEqual(this.stations, var2.stations)) {
            return false;
         } else if (!Intrinsics.areEqual(this.rotationDeg, var2.rotationDeg)) {
            return false;
         } else if (!Intrinsics.areEqual(this.rightModel, var2.rightModel)) {
            return false;
         } else if (Double.compare(this.scale, var2.scale) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.modelForward, var2.modelForward)) {
            return false;
         } else {
            return this.extraFlares != var2.extraFlares ? false : this.extraChaff == var2.extraChaff;
         }
      }

      @JvmOverloads
      public RackAdapter(
         @NotNull ResourceLocation model,
         @NotNull ResourceLocation texture,
         @NotNull Vec3 anchor,
         @NotNull List<AircraftStoreAttachment.Station> stations,
         @Nullable Vec3 rotationDeg,
         @Nullable AircraftStoreAttachment.SideModel rightModel,
         double scale,
         @NotNull String modelForward,
         int extraFlares
      ) {
         this(model, texture, anchor, stations, rotationDeg, rightModel, scale, modelForward, extraFlares, 0, 512, null);
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(stations, "stations");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
      }

      @JvmOverloads
      public RackAdapter(
         @NotNull ResourceLocation model,
         @NotNull ResourceLocation texture,
         @NotNull Vec3 anchor,
         @NotNull List<AircraftStoreAttachment.Station> stations,
         @Nullable Vec3 rotationDeg,
         @Nullable AircraftStoreAttachment.SideModel rightModel,
         double scale,
         @NotNull String modelForward
      ) {
         this(model, texture, anchor, stations, rotationDeg, rightModel, scale, modelForward, 0, 0, 768, null);
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(stations, "stations");
         Intrinsics.checkNotNullParameter(modelForward, "modelForward");
      }

      @JvmOverloads
      public RackAdapter(
         @NotNull ResourceLocation model,
         @NotNull ResourceLocation texture,
         @NotNull Vec3 anchor,
         @NotNull List<AircraftStoreAttachment.Station> stations,
         @Nullable Vec3 rotationDeg,
         @Nullable AircraftStoreAttachment.SideModel rightModel,
         double scale
      ) {
         this(model, texture, anchor, stations, rotationDeg, rightModel, scale, null, 0, 0, 896, null);
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(stations, "stations");
      }

      @JvmOverloads
      public RackAdapter(
         @NotNull ResourceLocation model,
         @NotNull ResourceLocation texture,
         @NotNull Vec3 anchor,
         @NotNull List<AircraftStoreAttachment.Station> stations,
         @Nullable Vec3 rotationDeg,
         @Nullable AircraftStoreAttachment.SideModel rightModel
      ) {
         this(model, texture, anchor, stations, rotationDeg, rightModel, 0.0, null, 0, 0, 960, null);
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(stations, "stations");
      }

      @JvmOverloads
      public RackAdapter(
         @NotNull ResourceLocation model,
         @NotNull ResourceLocation texture,
         @NotNull Vec3 anchor,
         @NotNull List<AircraftStoreAttachment.Station> stations,
         @Nullable Vec3 rotationDeg
      ) {
         this(model, texture, anchor, stations, rotationDeg, null, 0.0, null, 0, 0, 992, null);
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(stations, "stations");
      }

      @JvmOverloads
      public RackAdapter(
         @NotNull ResourceLocation model, @NotNull ResourceLocation texture, @NotNull Vec3 anchor, @NotNull List<AircraftStoreAttachment.Station> stations
      ) {
         this(model, texture, anchor, stations, null, null, 0.0, null, 0, 0, 1008, null);
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         Intrinsics.checkNotNullParameter(anchor, "anchor");
         Intrinsics.checkNotNullParameter(stations, "stations");
      }
   }

      public static final class SideModel {
      @NotNull
      private final ResourceLocation model;
      @NotNull
      private final ResourceLocation texture;

      public SideModel(@NotNull ResourceLocation model, @NotNull ResourceLocation texture) {
         super();
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         this.model = model;
         this.texture = texture;
      }

      @NotNull
      public final ResourceLocation getModel() {
         return this.model;
      }

      @NotNull
      public final ResourceLocation getTexture() {
         return this.texture;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.model;
      }

      @NotNull
      public final ResourceLocation component2() {
         return this.texture;
      }

      @NotNull
      public final AircraftStoreAttachment.SideModel copy(@NotNull ResourceLocation model, @NotNull ResourceLocation texture) {
         Intrinsics.checkNotNullParameter(model, "model");
         Intrinsics.checkNotNullParameter(texture, "texture");
         return new AircraftStoreAttachment.SideModel(model, texture);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.SideModel copy$default(
         AircraftStoreAttachment.SideModel var0, ResourceLocation var1, ResourceLocation var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.model;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.texture;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "SideModel(model=" + this.model + ", texture=" + this.texture + ")";
      }

      @Override
      public int hashCode() {
         int result = this.model.hashCode();
         return result * 31 + this.texture.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreAttachment.SideModel var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.model, var2.model) ? false : Intrinsics.areEqual(this.texture, var2.texture);
         }
      }
   }

         public static final class Station {
      @NotNull
      private final Vec3 point;
      @NotNull
      private final AircraftStoreAttachment.Face face;
      @Nullable
      private final Set<Integer> copies;
      @Nullable
      private final Set<String> stores;
      @NotNull
      private final Set<String> except;
      @Nullable
      private final Vec3 rotationDeg;

      @JvmOverloads
      public Station(
         @NotNull Vec3 point,
         @NotNull AircraftStoreAttachment.Face face,
         @Nullable Set<Integer> copies,
         @Nullable Set<String> stores,
         @NotNull Set<String> except,
         @Nullable Vec3 rotationDeg
      ) {
         super();
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         Intrinsics.checkNotNullParameter(except, "except");
         this.point = point;
         this.face = face;
         this.copies = copies;
         this.stores = stores;
         this.except = except;
         this.rotationDeg = rotationDeg;
      }

      // $VF: synthetic method
      public Station(Vec3 var1, AircraftStoreAttachment.Face var2, Set var3, Set var4, Set var5, Vec3 var6, int var7, DefaultConstructorMarker var8) {
      this(var1, ((var7 & 2) != 0 ? (AircraftStoreAttachment.Face.BOTTOM) : var2), ((var7 & 4) != 0 ? (null) : var3), ((var7 & 8) != 0 ? (null) : var4), ((var7 & 16) != 0 ? (SetsKt.emptySet()) : var5), ((var7 & 32) != 0 ? (null) : var6));
   }

      @NotNull
      public final Vec3 getPoint() {
         return this.point;
      }

      @NotNull
      public final AircraftStoreAttachment.Face getFace() {
         return this.face;
      }

      @Nullable
      public final Set<Integer> getCopies() {
         return this.copies;
      }

      @Nullable
      public final Set<String> getStores() {
         return this.stores;
      }

      @NotNull
      public final Set<String> getExcept() {
         return this.except;
      }

      @Nullable
      public final Vec3 getRotationDeg() {
         return this.rotationDeg;
      }

      public final boolean serves(int copies, @Nullable String store) {
         return (this.copies == null || this.copies.contains(copies))
            && (this.stores == null || CollectionsKt.contains(this.stores, store))
            && !CollectionsKt.contains(this.except, store);
      }

      @NotNull
      public final AircraftStoreAttachment.Station mirrored() {
         AircraftStoreAttachment.Station var10000 = this;
         Vec3 var10001 = new Vec3(-this.point.x, this.point.y, this.point.z);
         AircraftStoreAttachment.Face var10002 = this.face.mirrored();
         Object var10003 = null;
         Object var10004 = null;
         Object var10005 = null;
         Vec3 var10006;
         if (this.rotationDeg != null) {
            Vec3 it = this.rotationDeg;
            Object var8 = null;
            Object var7 = null;
            Object var6 = null;
            AircraftStoreAttachment.Face var5 = var10002;
            Vec3 var4 = var10001;
            int $i$a$_let_AircraftStoreAttachment$Station$mirrored$1 = 0;
            Vec3 var9 = new Vec3(it.x, -it.y, -it.z);
            var10000 = this;
            var10001 = var4;
            var10002 = var5;
            var10003 = var6;
            var10004 = var7;
            var10005 = var8;
            var10006 = var9;
         } else {
            var10006 = null;
         }

         return copy$default(var10000, var10001, var10002, (Set)var10003, (Set)var10004, (Set)var10005, var10006, 28, null);
      }

      @NotNull
      public final Vec3 component1() {
         return this.point;
      }

      @NotNull
      public final AircraftStoreAttachment.Face component2() {
         return this.face;
      }

      @Nullable
      public final Set<Integer> component3() {
         return this.copies;
      }

      @Nullable
      public final Set<String> component4() {
         return this.stores;
      }

      @NotNull
      public final Set<String> component5() {
         return this.except;
      }

      @Nullable
      public final Vec3 component6() {
         return this.rotationDeg;
      }

      @NotNull
      public final AircraftStoreAttachment.Station copy(
         @NotNull Vec3 point,
         @NotNull AircraftStoreAttachment.Face face,
         @Nullable Set<Integer> copies,
         @Nullable Set<String> stores,
         @NotNull Set<String> except,
         @Nullable Vec3 rotationDeg
      ) {
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         Intrinsics.checkNotNullParameter(except, "except");
         return new AircraftStoreAttachment.Station(point, face, copies, stores, except, rotationDeg);
      }

      // $VF: synthetic method
      public static AircraftStoreAttachment.Station copy$default(
         AircraftStoreAttachment.Station var0, Vec3 var1, AircraftStoreAttachment.Face var2, Set var3, Set var4, Set var5, Vec3 var6, int var7, Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.point;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.face;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.copies;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.stores;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.except;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.rotationDeg;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Station(point="
            + this.point
            + ", face="
            + this.face
            + ", copies="
            + this.copies
            + ", stores="
            + this.stores
            + ", except="
            + this.except
            + ", rotationDeg="
            + this.rotationDeg
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.point.hashCode();
         result = result * 31 + this.face.hashCode();
         result = result * 31 + (this.copies == null ? 0 : this.copies.hashCode());
         result = result * 31 + (this.stores == null ? 0 : this.stores.hashCode());
         result = result * 31 + this.except.hashCode();
         return result * 31 + (this.rotationDeg == null ? 0 : this.rotationDeg.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftStoreAttachment.Station var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.point, var2.point)) {
            return false;
         } else if (this.face != var2.face) {
            return false;
         } else if (!Intrinsics.areEqual(this.copies, var2.copies)) {
            return false;
         } else if (!Intrinsics.areEqual(this.stores, var2.stores)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.except, var2.except) ? false : Intrinsics.areEqual(this.rotationDeg, var2.rotationDeg);
         }
      }

      @JvmOverloads
      public Station(
         @NotNull Vec3 point,
         @NotNull AircraftStoreAttachment.Face face,
         @Nullable Set<Integer> copies,
         @Nullable Set<String> stores,
         @NotNull Set<String> except
      ) {
         this(point, face, copies, stores, except, null, 32, null);
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
         Intrinsics.checkNotNullParameter(except, "except");
      }

      @JvmOverloads
      public Station(@NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face, @Nullable Set<Integer> copies, @Nullable Set<String> stores) {
         this(point, face, copies, stores, null, null, 48, null);
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
      }

      @JvmOverloads
      public Station(@NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face, @Nullable Set<Integer> copies) {
         this(point, face, copies, null, null, null, 56, null);
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
      }

      @JvmOverloads
      public Station(@NotNull Vec3 point, @NotNull AircraftStoreAttachment.Face face) {
         this(point, face, null, null, null, null, 60, null);
         Intrinsics.checkNotNullParameter(point, "point");
         Intrinsics.checkNotNullParameter(face, "face");
      }

      @JvmOverloads
      public Station(@NotNull Vec3 point) {
         this(point, null, null, null, null, null, 62, null);
         Intrinsics.checkNotNullParameter(point, "point");
      }
   }
}
