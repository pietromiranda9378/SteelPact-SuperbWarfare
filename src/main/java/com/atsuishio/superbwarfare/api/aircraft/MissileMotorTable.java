package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = "superbwarfare")
public final class MissileMotorTable {
   @NotNull
   public static final MissileMotorTable INSTANCE = new MissileMotorTable();
   private static final double SOUND_SPEED = 340.29;
   private static final double GRAVITY = 9.80665;
   @NotNull
   public static final String SUMMARY_KEY = "MotorSummary";
   @NotNull
   private static final Map<String, String> ALIASES = MapsKt.mapOf(TuplesKt.to("aim9g_x2", "aim9g"));
   @NotNull
   private static final Set<String> SMOKE_PROFILES;
   @NotNull
   private static final Set<String> ARM_MEMORY_MODES;
   @NotNull
   private static MissileMotorTable.Table table = new MissileMotorTable.Table(MapsKt.emptyMap(), MapsKt.emptyMap(), SetsKt.emptySet());

   private MissileMotorTable() {
   }

   @NotNull
   public final Map<String, String> getALIASES() {
      return ALIASES;
   }

   @NotNull
   public final Set<String> getSMOKE_PROFILES() {
      return SMOKE_PROFILES;
   }

   @NotNull
   public final Set<String> getARM_MEMORY_MODES() {
      return ARM_MEMORY_MODES;
   }

   @NotNull
   public final MissileMotorTable.Table getTable() {
      return table;
   }

   @Nullable
   public final MissileMotorTable.Entry resolve(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      MissileMotorTable var2 = this;

      MissileMotorTable $this$resolve_u24lambda_u240;
      try {
         $this$resolve_u24lambda_u240 = var2;
         int $i$a$_runCatching_MissileMotorTable$resolve$1 = 0;
         $this$resolve_u24lambda_u240 = (MissileMotorTable)((Object)(table.resolve(store)));
      } catch (Throwable var5) {
         $this$resolve_u24lambda_u240 = (MissileMotorTable)((Object)(ResultKt.createFailure(var5)));
      }

      return (MissileMotorTable.Entry)((($this$resolve_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$resolve_u24lambda_u240);
   }

   @NotNull
   public final String normalize(@NotNull String text) {
      Intrinsics.checkNotNullParameter(text, "text");
      String var10000 = text.toLowerCase(Locale.ROOT);
      Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
      String $this$filter$iv = var10000;
      int $i$f$filter = 0;
      CharSequence $this$filterTo$iv$iv = $this$filter$iv;
      var destination$iv$iv = new StringBuilder();
      int $i$f$filterTo = 0;
      int index$iv$iv = 0;

      for (int var8 = $this$filterTo$iv$iv.length(); index$iv$iv < var8; index$iv$iv++) {
         char element$iv$iv = $this$filterTo$iv$iv.charAt(index$iv$iv);
         int $i$a$_filter_MissileMotorTable$normalize$1 = 0;
         if (('a' <= element$iv$iv ? element$iv$iv < '{' : false) || ('0' <= element$iv$iv ? element$iv$iv < ':' : false)) {
            destination$iv$iv.append(element$iv$iv);
         }
      }

      var10000 = ((StringBuilder)destination$iv$iv).toString();
      Intrinsics.checkNotNullExpressionValue(var10000, "toString(...)");
      return var10000;
   }

   @NotNull
   public final List<String> designations$superbwarfare(@NotNull String name) {
      Intrinsics.checkNotNullParameter(name, "name");
      CharSequence $this$filter$iv = StringsKt.substringBefore$default(name, " ·", null, 2, null);
      Regex $i$f$filter = new Regex("\\([^)]*\\)");
      String $this$filterTo$iv$iv = " ";
      $this$filter$iv = StringsKt.trim($i$f$filter.replace($this$filter$iv, $this$filterTo$iv$iv)).toString();
      $i$f$filter = new Regex("^\\d+\\s*[×xX]\\s*");
      $this$filterTo$iv$iv = "";
      String head = StringsKt.trim($i$f$filter.replace($this$filter$iv, $this$filterTo$iv$iv)).toString();
      String[] var13 = new String[]{this.normalize(head), this.normalize(StringsKt.substringBefore$default(head, ' ', null, 2, null))};
      Iterable $this$filter$ivx = CollectionsKt.listOf(var13);
      int $i$f$filterx = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$ivx) {
         String it = (String)element$iv$iv;
         int $i$a$_filter_MissileMotorTable$designations$1 = 0;
         if (it.length() > 0) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      return CollectionsKt.distinct((Iterable & List)destination$iv$iv);
   }

   private final double bounded(JsonObject json, String key, ClosedFloatingPointRange<Double> range) {
      JsonElement var10000 = json.get(key);
      if (var10000 == null) {
         throw new IllegalStateException(("Missing motor " + key).toString());
      } else {
         JsonElement element = var10000;
         if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            int $i$a$_require_MissileMotorTable$bounded$1 = 0;
            String var13 = "Motor " + key + " must be a number";
            throw new IllegalArgumentException(var13.toString());
         } else {
            double var5 = element.getAsDouble();
            int $i$a$_also_MissileMotorTable$bounded$2 = 0;
            if (Double.isInfinite(var5) || Double.isNaN(var5) || !range.contains(var5)) {
               int $i$a$_require_MissileMotorTable$bounded$2$1 = 0;
               String var14 = "Motor " + key + " out of range: " + var5;
               throw new IllegalArgumentException(var14.toString());
            } else {
               return var5;
            }
         }
      }
   }

   private final double optionalBounded(JsonObject json, String key, ClosedFloatingPointRange<Double> range, double fallback) {
      return json.has(key) ? this.bounded(json, key, range) : fallback;
   }

   private final boolean optionalFlag(JsonObject json, String key, boolean fallback) {
      JsonElement var10000 = json.get(key);
      if (var10000 == null) {
         return fallback;
      } else {
         JsonElement element = var10000;
         if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            int $i$a$_require_MissileMotorTable$optionalFlag$1 = 0;
            String var6 = "Motor " + key + " must be a boolean";
            throw new IllegalArgumentException(var6.toString());
         } else {
            return element.getAsBoolean();
         }
      }
   }

   private final String optionalEnum(JsonObject json, String key, Set<String> allowed, String fallback) {
      JsonElement var10000 = json.get(key);
      if (var10000 == null) {
         return fallback;
      } else {
         JsonElement element = var10000;
         if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            int $i$a$_require_MissileMotorTable$optionalEnum$1 = 0;
            String var9 = "Motor " + key + " must be a string";
            throw new IllegalArgumentException(var9.toString());
         } else {
            String value = element.getAsString();
            if (!allowed.contains(value)) {
               int $i$a$_require_MissileMotorTable$optionalEnum$2 = 0;
               String var10 = "Motor " + key + " invalid value '" + value + "'";
               throw new IllegalArgumentException(var10.toString());
            } else {
               Intrinsics.checkNotNull(value);
               return value;
            }
         }
      }
   }

   @NotNull
   public final MissileMotorTable.Entry parseEntry$superbwarfare(@NotNull String id, @NotNull JsonObject json, double defaultSpeedScale) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(json, "json");
      double massKg = this.bounded(json, "massKg", RangesKt.rangeTo(0.1, 100000.0));
      JsonArray var10000 = json.getAsJsonArray("stages");
      Intrinsics.checkNotNullExpressionValue(var10000, "getAsJsonArray(...)");
      Iterable $this$map$iv = (Iterable)var10000;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         JsonElement raw = (JsonElement)item$iv$iv;
         int $i$a$_map_MissileMotorTable$parseEntry$stages$1 = 0;
         JsonObject stage = raw.getAsJsonObject();
         MissileMotorTable var10002 = INSTANCE;
         Intrinsics.checkNotNull(stage);
         destination$iv$iv.add(
            new MissileMotorTable.Stage(
               var10002.bounded(stage, "seconds", RangesKt.rangeTo(0.001, 1000.0)),
               INSTANCE.bounded(stage, "thrustN", RangesKt.rangeTo(0.0, 1.0E7)),
               INSTANCE.bounded(stage, "massLossKg", RangesKt.rangeTo(0.0, 100000.0))
            )
         );
      }

      List stages = (List)destination$iv$iv;
      int var84 = stages.size();
      if (1 <= var84 ? var84 >= 3 : true) {
         $i$f$map = 0;
         String var90 = "Motors have one or two stages";
         throw new IllegalArgumentException(var90.toString());
      } else {
         $this$map$iv = stages;
         double var86 = 0.0;

         for (Object var93 : $this$map$iv) {
            MissileMotorTable.Stage var94 = (MissileMotorTable.Stage)var93;
            int $i$a$_sumOfDouble_MissileMotorTable$parseEntry$2 = 0;
            double var20 = var94.getMassLossKg();
            var86 += var20;
         }

         if (!(var86 < massKg)) {
            $i$f$map = 0;
            String var88 = "Motor burns more than the missile's mass";
            throw new IllegalArgumentException(var88.toString());
         } else {
            String var96 = id;
            double var10001 = massKg;
            double var97 = this.bounded(json, "motorDelaySeconds", RangesKt.rangeTo(0.0, 60.0));
            List var10003 = stages;
            double var10004 = this.bounded(json, "dragAreaM2", RangesKt.rangeTo(0.0, 100.0));
            double var10005 = this.bounded(json, "machMax", RangesKt.rangeTo(0.1, 10.0));
            double var10006 = this.bounded(json, "maxLoadFactorG", RangesKt.rangeTo(0.1, 120.0));
            double var10007 = this.bounded(json, "cornerMach", RangesKt.rangeTo(0.1, 10.0));
            double var10008 = this.bounded(json, "maxAoaRad", RangesKt.rangeTo(0.0, 1.6));
            double var10009 = this.bounded(json, "thrustVectorRad", RangesKt.rangeTo(0.0, 1.6));
            double var10010 = this.bounded(json, "peakMach", RangesKt.rangeTo(0.1, 10.0));
            double var10011 = this.bounded(json, "boostAcceleration", RangesKt.rangeTo(0.0, 16.0));
            JsonObject var10012 = json.getAsJsonObject("seeker");
            MissileMotorTable.Seeker var98;
            if (var10012 != null) {
               JsonObject p0 = var10012;
               double var41 = var10011;
               double var39 = var10010;
               double var37 = var10009;
               double var35 = var10008;
               double var33 = var10007;
               double var31 = var10006;
               double var29 = var10005;
               double var27 = var10004;
               double var24 = var97;
               int $i$a$_let_MissileMotorTable$parseEntry$4 = 0;
               MissileMotorTable.Seeker var43 = this.parseSeeker$superbwarfare(p0);
               var96 = id;
               var10001 = massKg;
               var97 = var24;
               var10003 = stages;
               var10004 = var27;
               var10005 = var29;
               var10006 = var31;
               var10007 = var33;
               var10008 = var35;
               var10009 = var37;
               var10010 = var39;
               var10011 = var41;
               var98 = var43;
            } else {
               var98 = null;
            }

            double var10013 = json.has("speedScale") ? this.bounded(json, "speedScale", RangesKt.rangeTo(1.0, 4.0)) : defaultSpeedScale;
            String var10014 = this.optionalEnum(json, "smokeProfile", SMOKE_PROFILES, "SMOKY");
            double var10015 = this.optionalBounded(json, "guidanceDelaySeconds", RangesKt.rangeTo(0.0, 10.0), 0.3);
            boolean var10016 = this.optionalFlag(json, "loftEnabled", false);
            double var10017 = this.optionalBounded(json, "loftAngleDeg", RangesKt.rangeTo(0.0, 60.0), 16.0);
            double var10018 = this.optionalBounded(json, "activeRangeBlocks", RangesKt.rangeTo(0.0, 5000.0), 0.0);
            double var10019 = this.optionalBounded(json, "seaSkimAltitude", RangesKt.rangeTo(0.0, 500.0), 0.0);
            double var10020 = this.optionalBounded(json, "proximityRadius", RangesKt.rangeTo(0.0, 50.0), 0.0);
            double var10021 = this.optionalBounded(json, "fuseArmDistance", RangesKt.rangeTo(0.0, 500.0), 18.0);
            String var44 = this.optionalEnum(json, "armMemoryMode", ARM_MEMORY_MODES, "");
            double var45 = var10021;
            double var47 = var10020;
            double var49 = var10019;
            double var51 = var10018;
            double var53 = var10017;
            boolean var55 = var10016;
            double var56 = var10015;
            String var58 = var10014;
            double var59 = var10013;
            MissileMotorTable.Seeker var61 = var98;
            double var62 = var10011;
            double var64 = var10010;
            double var66 = var10009;
            double var68 = var10008;
            double var70 = var10007;
            double var72 = var10006;
            double var74 = var10005;
            double var76 = var10004;
            List var78 = var10003;
            double var79 = var97;
            double var81 = var10001;
            String var83 = var96;
            return new MissileMotorTable.Entry(
               var83,
               var81,
               var79,
               var78,
               var76,
               var74,
               var72,
               var70,
               var68,
               var66,
               var64,
               var62,
               var61,
               var59,
               var58,
               var56,
               var55,
               var53,
               var51,
               var49,
               var47,
               var45,
               var44
            );
         }
      }
   }

   // $VF: synthetic method
   public static MissileMotorTable.Entry parseEntry$superbwarfare$default(
      MissileMotorTable var0, String var1, JsonObject var2, double var3, int var5, Object var6
   ) {
      if ((var5 & 4) != 0) {
         var3 = 1.0;
      }

      return var0.parseEntry$superbwarfare(var1, var2, var3);
   }

   @NotNull
   public final MissileMotorTable.Seeker parseSeeker$superbwarfare(@NotNull JsonObject json) {
      Intrinsics.checkNotNullParameter(json, "json");
      JsonElement var10000 = json.get("kind");
      String kind = var10000 != null ? var10000.getAsString() : null;
      String[] lock = new String[]{"IR", "RADAR"};
      if (!CollectionsKt.contains(SetsKt.setOf(lock), kind)) {
         int $i$a$_require_MissileMotorTable$parseSeeker$1 = 0;
         String var14 = "Seeker kind must be IR or RADAR";
         throw new IllegalArgumentException(var14.toString());
      } else {
         double lockx = this.bounded(json, "lockAngleMaxDeg", RangesKt.rangeTo(1.0, 120.0));
         double gimbal = this.bounded(json, "gimbalDeg", RangesKt.rangeTo(1.0, 120.0));
         if (!(gimbal >= lockx)) {
            int $i$a$_require_MissileMotorTable$parseSeeker$2 = 0;
            String var16 = "Seeker gimbal narrower than its lock limit";
            throw new IllegalArgumentException(var16.toString());
         } else {
            var10000 = json.get("radarDesignation");
            boolean var20;
            if (var10000 != null) {
               JsonElement it = var10000;
               int $i$a$_let_MissileMotorTable$parseSeeker$designation$1 = 0;
               if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isBoolean()) {
                  int $i$a$_require_MissileMotorTable$parseSeeker$designation$1$1 = 0;
                  String var18 = "Seeker radarDesignation must be a boolean";
                  throw new IllegalArgumentException(var18.toString());
               }

               var20 = it.getAsBoolean();
            } else {
               var20 = false;
            }

            boolean designation = var20;
            if (designation && !Intrinsics.areEqual(kind, "IR")) {
               int $i$a$_require_MissileMotorTable$parseSeeker$3 = 0;
               String var17 = "Only an IR seeker is designated by the radar";
               throw new IllegalArgumentException(var17.toString());
            } else {
               double warmUp = this.optionalBounded(json, "warmUpSeconds", RangesKt.rangeTo(0.0, 10.0), 0.0);
               Intrinsics.checkNotNull(kind);
               return new MissileMotorTable.Seeker(
                  kind,
                  this.bounded(json, "fovDeg", RangesKt.rangeTo(0.05, 90.0)),
                  lockx,
                  gimbal,
                  this.bounded(json, "rateMaxDegS", RangesKt.rangeTo(0.5, 1000.0)),
                  this.bounded(json, "memorySeconds", RangesKt.rangeTo(0.0, 30.0)),
                  this.bounded(json, "lockSeconds", RangesKt.rangeTo(0.0, 10.0)),
                  designation,
                  warmUp
               );
            }
         }
      }
   }

   @NotNull
   public final MissileMotorTable.Table parse$superbwarfare(
      @NotNull Collection<JsonObject> files, @NotNull Function2<? super String, ? super Exception, Unit> log
   ) {
      Intrinsics.checkNotNullParameter(files, "files");
      Intrinsics.checkNotNullParameter(log, "log");
      LinkedHashMap entries = new LinkedHashMap();
      LinkedHashMap aliases = new LinkedHashMap();
      Map $this$forEach$iv = ALIASES;
      int $i$f$forEach = 0;

      for (Map.Entry element$iv : $this$forEach$iv.entrySet()) {
         int $i$a$_forEach_MissileMotorTable$parse$2 = 0;
         String from = (String)element$iv.getKey();
         String to = (String)element$iv.getValue();
         aliases.put(INSTANCE.normalize(from), to);
      }

      LinkedHashSet unresolved = new LinkedHashSet();

      for (JsonObject file : files) {
         JsonElement var10000 = file.get("Schema");
         if (var10000 != null ? var10000.getAsInt() != 1 : true) {
            int $i$a$_require_MissileMotorTable$parse$3 = 0;
            String var25 = "Schema must be 1";
            throw new IllegalArgumentException(var25.toString());
         }

         double speedScale = file.has("SpeedScale") ? this.bounded(file, "SpeedScale", RangesKt.rangeTo(1.0, 4.0)) : 1.0;

         for (Map.Entry var27 : file.getAsJsonObject("Missiles").entrySet()) {
            Intrinsics.checkNotNull(var27);
            String id = (String)var27.getKey();
            JsonElement value = (JsonElement)var27.getValue();

            try {
               Map element$iv = entries;
               Intrinsics.checkNotNull(id);
               String it = this.normalize(id);
               JsonObject var10002 = value.getAsJsonObject();
               Intrinsics.checkNotNullExpressionValue(var10002, "getAsJsonObject(...)");
               MissileMotorTable.Entry var16 = this.parseEntry$superbwarfare(id, var10002, speedScale);
               element$iv.put(it, var16);
            } catch (Exception var20) {
               Intrinsics.checkNotNull(id);
               log.invoke(id, var20);
            }
         }

         JsonObject var41 = file.getAsJsonObject("Aliases");
         if (var41 != null) {
            Set var42 = var41.entrySet();
            if (var42 != null) {
               Iterable $this$forEach$ivx = var42;
               int $i$f$forEachx = 0;

               for (Object element$iv : $this$forEach$ivx) {
                  Map.Entry var38 = (Map.Entry)element$iv;
                  int $i$a$_forEach_MissileMotorTable$parse$4 = 0;
                  Intrinsics.checkNotNull(var38);
                  String from = (String)var38.getKey();
                  JsonElement to = (JsonElement)var38.getValue();
                  Map var43 = aliases;
                  MissileMotorTable var10001 = INSTANCE;
                  Intrinsics.checkNotNull(from);
                  var43.put(var10001.normalize(from), to.getAsString());
               }
            }
         }

         JsonArray var44 = file.getAsJsonArray("Unresolved");
         if (var44 != null) {
            Iterable $this$forEach$ivx = (Iterable)var44;
            int $i$f$forEachx = 0;

            for (Object element$iv : $this$forEach$ivx) {
               JsonElement it = (JsonElement)element$iv;
               int $i$a$_forEach_MissileMotorTable$parse$5 = 0;
               Collection var40 = unresolved;
               MissileMotorTable var45 = INSTANCE;
               String var46 = it.getAsString();
               Intrinsics.checkNotNullExpressionValue(var46, "getAsString(...)");
               var40.add(var45.normalize(var46));
            }
         }
      }

      return new MissileMotorTable.Table(entries, aliases, unresolved);
   }

   // $VF: synthetic method
   public static MissileMotorTable.Table parse$superbwarfare$default(MissileMotorTable var0, Collection var1, Function2 var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = MissileMotorTable::parse$lambda$18;
      }

      return var0.parse$superbwarfare(var1, var2);
   }

   public final void install$superbwarfare(@NotNull MissileMotorTable.Table value) {
      Intrinsics.checkNotNullParameter(value, "value");
      table = value;
   }

   @SubscribeEvent
   public final void reload(@NotNull AddReloadListenerEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.addListener((PreparableReloadListener)(new MissileMotorTable.Listener()));
   }

   private static final Unit parse$lambda$18(String var0, Exception var1) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      Intrinsics.checkNotNullParameter(var1, "<unused var>");
      return Unit.INSTANCE;
   }

   static {
      String[] var0 = new String[]{"SMOKELESS", "LOW_SMOKE", "SMOKY", "HEAVY"};
      SMOKE_PROFILES = SetsKt.setOf(var0);
      var0 = new String[]{"", "NONE", "INS_STATIC", "MMW_TERMINAL"};
      ARM_MEMORY_MODES = SetsKt.setOf(var0);
   }

         public static final class Entry {
      @NotNull
      private final String id;
      private final double massKg;
      private final double motorDelaySeconds;
      @NotNull
      private final List<MissileMotorTable.Stage> stages;
      private final double dragAreaM2;
      private final double machMax;
      private final double maxLoadFactorG;
      private final double cornerMach;
      private final double maxAoaRad;
      private final double thrustVectorRad;
      private final double peakMach;
      private final double boostAcceleration;
      @Nullable
      private final MissileMotorTable.Seeker seeker;
      private final double speedScale;
      @NotNull
      private final String smokeProfile;
      private final double guidanceDelaySeconds;
      private final boolean loftEnabled;
      private final double loftAngleDeg;
      private final double activeRangeBlocks;
      private final double seaSkimAltitude;
      private final double proximityRadius;
      private final double fuseArmDistance;
      @NotNull
      private final String armMemoryMode;

      public Entry(
         @NotNull String id,
         double massKg,
         double motorDelaySeconds,
         @NotNull List<MissileMotorTable.Stage> stages,
         double dragAreaM2,
         double machMax,
         double maxLoadFactorG,
         double cornerMach,
         double maxAoaRad,
         double thrustVectorRad,
         double peakMach,
         double boostAcceleration,
         @Nullable MissileMotorTable.Seeker seeker,
         double speedScale,
         @NotNull String smokeProfile,
         double guidanceDelaySeconds,
         boolean loftEnabled,
         double loftAngleDeg,
         double activeRangeBlocks,
         double seaSkimAltitude,
         double proximityRadius,
         double fuseArmDistance,
         @NotNull String armMemoryMode
      ) {
         super();
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(stages, "stages");
         Intrinsics.checkNotNullParameter(smokeProfile, "smokeProfile");
         Intrinsics.checkNotNullParameter(armMemoryMode, "armMemoryMode");
         this.id = id;
         this.massKg = massKg;
         this.motorDelaySeconds = motorDelaySeconds;
         this.stages = stages;
         this.dragAreaM2 = dragAreaM2;
         this.machMax = machMax;
         this.maxLoadFactorG = maxLoadFactorG;
         this.cornerMach = cornerMach;
         this.maxAoaRad = maxAoaRad;
         this.thrustVectorRad = thrustVectorRad;
         this.peakMach = peakMach;
         this.boostAcceleration = boostAcceleration;
         this.seeker = seeker;
         this.speedScale = speedScale;
         this.smokeProfile = smokeProfile;
         this.guidanceDelaySeconds = guidanceDelaySeconds;
         this.loftEnabled = loftEnabled;
         this.loftAngleDeg = loftAngleDeg;
         this.activeRangeBlocks = activeRangeBlocks;
         this.seaSkimAltitude = seaSkimAltitude;
         this.proximityRadius = proximityRadius;
         this.fuseArmDistance = fuseArmDistance;
         this.armMemoryMode = armMemoryMode;
      }

      // $VF: synthetic method
      public Entry(
         String var1,
         double var2,
         double var4,
         List var6,
         double var7,
         double var9,
         double var11,
         double var13,
         double var15,
         double var17,
         double var19,
         double var21,
         MissileMotorTable.Seeker var23,
         double var24,
         String var26,
         double var27,
         boolean var29,
         double var30,
         double var32,
         double var34,
         double var36,
         double var38,
         String var40,
         int var41,
         DefaultConstructorMarker var42
      ) {
         if ((var41 & 4096) != 0) {
            var23 = null;
         }

         if ((var41 & 8192) != 0) {
            var24 = 1.0;
         }

         if ((var41 & 16384) != 0) {
            var26 = "SMOKY";
         }

         if ((var41 & 32768) != 0) {
            var27 = 0.3;
         }

         if ((var41 & 65536) != 0) {
            var29 = false;
         }

         if ((var41 & 131072) != 0) {
            var30 = 16.0;
         }

         if ((var41 & 262144) != 0) {
            var32 = 0.0;
         }

         if ((var41 & 524288) != 0) {
            var34 = 0.0;
         }

         if ((var41 & 1048576) != 0) {
            var36 = 0.0;
         }

         if ((var41 & 2097152) != 0) {
            var38 = 18.0;
         }

         if ((var41 & 4194304) != 0) {
            var40 = "";
         }

         this(
            var1,
            var2,
            var4,
            var6,
            var7,
            var9,
            var11,
            var13,
            var15,
            var17,
            var19,
            var21,
            var23,
            var24,
            var26,
            var27,
            var29,
            var30,
            var32,
            var34,
            var36,
            var38,
            var40
         );
      }

      @NotNull
      public final String getId() {
         return this.id;
      }

      public final double getMassKg() {
         return this.massKg;
      }

      public final double getMotorDelaySeconds() {
         return this.motorDelaySeconds;
      }

      @NotNull
      public final List<MissileMotorTable.Stage> getStages() {
         return this.stages;
      }

      public final double getDragAreaM2() {
         return this.dragAreaM2;
      }

      public final double getMachMax() {
         return this.machMax;
      }

      public final double getMaxLoadFactorG() {
         return this.maxLoadFactorG;
      }

      public final double getCornerMach() {
         return this.cornerMach;
      }

      public final double getMaxAoaRad() {
         return this.maxAoaRad;
      }

      public final double getThrustVectorRad() {
         return this.thrustVectorRad;
      }

      public final double getPeakMach() {
         return this.peakMach;
      }

      public final double getBoostAcceleration() {
         return this.boostAcceleration;
      }

      @Nullable
      public final MissileMotorTable.Seeker getSeeker() {
         return this.seeker;
      }

      public final double getSpeedScale() {
         return this.speedScale;
      }

      @NotNull
      public final String getSmokeProfile() {
         return this.smokeProfile;
      }

      public final double getGuidanceDelaySeconds() {
         return this.guidanceDelaySeconds;
      }

      public final boolean getLoftEnabled() {
         return this.loftEnabled;
      }

      public final double getLoftAngleDeg() {
         return this.loftAngleDeg;
      }

      public final double getActiveRangeBlocks() {
         return this.activeRangeBlocks;
      }

      public final double getSeaSkimAltitude() {
         return this.seaSkimAltitude;
      }

      public final double getProximityRadius() {
         return this.proximityRadius;
      }

      public final double getFuseArmDistance() {
         return this.fuseArmDistance;
      }

      @NotNull
      public final String getArmMemoryMode() {
         return this.armMemoryMode;
      }

      public final double getBurnSeconds() {
         Iterable var1 = this.stages;
         double var2 = 0.0;

         for (Object var5 : var1) {
            MissileMotorTable.Stage it = (MissileMotorTable.Stage)var5;
            int $i$a$_sumOfDouble_MissileMotorTable$Entry$burnSeconds$1 = 0;
            double var10 = it.getSeconds();
            var2 += var10;
         }

         return var2;
      }

      public final double getCornerTurnDegrees() {
         return Math.toDegrees(9.80665 * this.maxLoadFactorG / (this.cornerMach * 340.29));
      }

      public final void writeTo(@NotNull CompoundTag tag) {
         Intrinsics.checkNotNullParameter(tag, "tag");
         tag.putString("MissileId", this.id);
         tag.putDouble("MassKg", this.massKg);
         tag.putDouble("MotorDelaySeconds", this.motorDelaySeconds);
         Iterable $this$forEachIndexed$iv = this.stages;
         int $i$f$forEachIndexed = 0;
         int index$iv = 0;

         for (Object item$iv : $this$forEachIndexed$iv) {
            int var7 = index$iv++;
            if (var7 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            MissileMotorTable.Stage stage = (MissileMotorTable.Stage)item$iv;
            int $i$a$_forEachIndexed_MissileMotorTable$Entry$writeTo$1 = 0;
            tag.putDouble("Stage" + var7 + "Seconds", stage.getSeconds());
            tag.putDouble("Stage" + var7 + "ThrustN", stage.getThrustN());
            tag.putDouble("Stage" + var7 + "MassLossKg", stage.getMassLossKg());
         }

         tag.putDouble("DragAreaM2", this.dragAreaM2);
         tag.putDouble("MachMax", this.machMax);
         tag.putDouble("MaxLoadFactorG", this.maxLoadFactorG);
         tag.putDouble("CornerMach", this.cornerMach);
         tag.putDouble("MaxAoaRad", this.maxAoaRad);
         tag.putDouble("ThrustVectorRad", this.thrustVectorRad);
         if (this.speedScale != 1.0) {
            tag.putDouble("SpeedScale", this.speedScale);
         }

         tag.putString("SmokeProfile", this.smokeProfile);
         tag.putDouble("GuidanceDelaySeconds", this.guidanceDelaySeconds);
         tag.putBoolean("LoftEnabled", this.loftEnabled);
         tag.putDouble("LoftAngleDeg", this.loftAngleDeg);
         if (this.activeRangeBlocks > 0.0) {
            tag.putDouble("ActiveRangeBlocks", this.activeRangeBlocks);
         }

         if (this.seaSkimAltitude > 0.0) {
            tag.putDouble("SeaSkimAltitude", this.seaSkimAltitude);
         }

         if (this.proximityRadius > 0.0) {
            tag.putDouble("ProximityRadius", this.proximityRadius);
         }

         tag.putDouble("FuseArmDistance", this.fuseArmDistance);
         if (this.armMemoryMode.length() > 0) {
            tag.putString("ArmMemoryMode", this.armMemoryMode);
         }
      }

      @NotNull
      public final JsonObject summary() {
         JsonObject var1 = new JsonObject();
         int $i$a$_apply_MissileMotorTable$Entry$summary$1 = 0;
         var1.addProperty("G", this.maxLoadFactorG);
         var1.addProperty("B", this.getBurnSeconds());
         var1.addProperty("M", this.peakMach);
         var1.addProperty("A", this.boostAcceleration);
         var1.addProperty("T", this.getCornerTurnDegrees());
         if (this.speedScale != 1.0) {
            var1.addProperty("S", this.speedScale);
         }

         return var1;
      }

      @NotNull
      public final String component1() {
         return this.id;
      }

      public final double component2() {
         return this.massKg;
      }

      public final double component3() {
         return this.motorDelaySeconds;
      }

      @NotNull
      public final List<MissileMotorTable.Stage> component4() {
         return this.stages;
      }

      public final double component5() {
         return this.dragAreaM2;
      }

      public final double component6() {
         return this.machMax;
      }

      public final double component7() {
         return this.maxLoadFactorG;
      }

      public final double component8() {
         return this.cornerMach;
      }

      public final double component9() {
         return this.maxAoaRad;
      }

      public final double component10() {
         return this.thrustVectorRad;
      }

      public final double component11() {
         return this.peakMach;
      }

      public final double component12() {
         return this.boostAcceleration;
      }

      @Nullable
      public final MissileMotorTable.Seeker component13() {
         return this.seeker;
      }

      public final double component14() {
         return this.speedScale;
      }

      @NotNull
      public final String component15() {
         return this.smokeProfile;
      }

      public final double component16() {
         return this.guidanceDelaySeconds;
      }

      public final boolean component17() {
         return this.loftEnabled;
      }

      public final double component18() {
         return this.loftAngleDeg;
      }

      public final double component19() {
         return this.activeRangeBlocks;
      }

      public final double component20() {
         return this.seaSkimAltitude;
      }

      public final double component21() {
         return this.proximityRadius;
      }

      public final double component22() {
         return this.fuseArmDistance;
      }

      @NotNull
      public final String component23() {
         return this.armMemoryMode;
      }

      @NotNull
      public final MissileMotorTable.Entry copy(
         @NotNull String id,
         double massKg,
         double motorDelaySeconds,
         @NotNull List<MissileMotorTable.Stage> stages,
         double dragAreaM2,
         double machMax,
         double maxLoadFactorG,
         double cornerMach,
         double maxAoaRad,
         double thrustVectorRad,
         double peakMach,
         double boostAcceleration,
         @Nullable MissileMotorTable.Seeker seeker,
         double speedScale,
         @NotNull String smokeProfile,
         double guidanceDelaySeconds,
         boolean loftEnabled,
         double loftAngleDeg,
         double activeRangeBlocks,
         double seaSkimAltitude,
         double proximityRadius,
         double fuseArmDistance,
         @NotNull String armMemoryMode
      ) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(stages, "stages");
         Intrinsics.checkNotNullParameter(smokeProfile, "smokeProfile");
         Intrinsics.checkNotNullParameter(armMemoryMode, "armMemoryMode");
         return new MissileMotorTable.Entry(
            id,
            massKg,
            motorDelaySeconds,
            stages,
            dragAreaM2,
            machMax,
            maxLoadFactorG,
            cornerMach,
            maxAoaRad,
            thrustVectorRad,
            peakMach,
            boostAcceleration,
            seeker,
            speedScale,
            smokeProfile,
            guidanceDelaySeconds,
            loftEnabled,
            loftAngleDeg,
            activeRangeBlocks,
            seaSkimAltitude,
            proximityRadius,
            fuseArmDistance,
            armMemoryMode
         );
      }

      // $VF: synthetic method
      public static MissileMotorTable.Entry copy$default(
         MissileMotorTable.Entry var0,
         String var1,
         double var2,
         double var4,
         List var6,
         double var7,
         double var9,
         double var11,
         double var13,
         double var15,
         double var17,
         double var19,
         double var21,
         MissileMotorTable.Seeker var23,
         double var24,
         String var26,
         double var27,
         boolean var29,
         double var30,
         double var32,
         double var34,
         double var36,
         double var38,
         String var40,
         int var41,
         Object var42
      ) {
         if ((var41 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var41 & 2) != 0) {
            var2 = var0.massKg;
         }

         if ((var41 & 4) != 0) {
            var4 = var0.motorDelaySeconds;
         }

         if ((var41 & 8) != 0) {
            var6 = var0.stages;
         }

         if ((var41 & 16) != 0) {
            var7 = var0.dragAreaM2;
         }

         if ((var41 & 32) != 0) {
            var9 = var0.machMax;
         }

         if ((var41 & 64) != 0) {
            var11 = var0.maxLoadFactorG;
         }

         if ((var41 & 128) != 0) {
            var13 = var0.cornerMach;
         }

         if ((var41 & 256) != 0) {
            var15 = var0.maxAoaRad;
         }

         if ((var41 & 512) != 0) {
            var17 = var0.thrustVectorRad;
         }

         if ((var41 & 1024) != 0) {
            var19 = var0.peakMach;
         }

         if ((var41 & 2048) != 0) {
            var21 = var0.boostAcceleration;
         }

         if ((var41 & 4096) != 0) {
            var23 = var0.seeker;
         }

         if ((var41 & 8192) != 0) {
            var24 = var0.speedScale;
         }

         if ((var41 & 16384) != 0) {
            var26 = var0.smokeProfile;
         }

         if ((var41 & 32768) != 0) {
            var27 = var0.guidanceDelaySeconds;
         }

         if ((var41 & 65536) != 0) {
            var29 = var0.loftEnabled;
         }

         if ((var41 & 131072) != 0) {
            var30 = var0.loftAngleDeg;
         }

         if ((var41 & 262144) != 0) {
            var32 = var0.activeRangeBlocks;
         }

         if ((var41 & 524288) != 0) {
            var34 = var0.seaSkimAltitude;
         }

         if ((var41 & 1048576) != 0) {
            var36 = var0.proximityRadius;
         }

         if ((var41 & 2097152) != 0) {
            var38 = var0.fuseArmDistance;
         }

         if ((var41 & 4194304) != 0) {
            var40 = var0.armMemoryMode;
         }

         return var0.copy(
            var1,
            var2,
            var4,
            var6,
            var7,
            var9,
            var11,
            var13,
            var15,
            var17,
            var19,
            var21,
            var23,
            var24,
            var26,
            var27,
            var29,
            var30,
            var32,
            var34,
            var36,
            var38,
            var40
         );
      }

      @NotNull
      @Override
      public String toString() {
         return "Entry(id="
            + this.id
            + ", massKg="
            + this.massKg
            + ", motorDelaySeconds="
            + this.motorDelaySeconds
            + ", stages="
            + this.stages
            + ", dragAreaM2="
            + this.dragAreaM2
            + ", machMax="
            + this.machMax
            + ", maxLoadFactorG="
            + this.maxLoadFactorG
            + ", cornerMach="
            + this.cornerMach
            + ", maxAoaRad="
            + this.maxAoaRad
            + ", thrustVectorRad="
            + this.thrustVectorRad
            + ", peakMach="
            + this.peakMach
            + ", boostAcceleration="
            + this.boostAcceleration
            + ", seeker="
            + this.seeker
            + ", speedScale="
            + this.speedScale
            + ", smokeProfile="
            + this.smokeProfile
            + ", guidanceDelaySeconds="
            + this.guidanceDelaySeconds
            + ", loftEnabled="
            + this.loftEnabled
            + ", loftAngleDeg="
            + this.loftAngleDeg
            + ", activeRangeBlocks="
            + this.activeRangeBlocks
            + ", seaSkimAltitude="
            + this.seaSkimAltitude
            + ", proximityRadius="
            + this.proximityRadius
            + ", fuseArmDistance="
            + this.fuseArmDistance
            + ", armMemoryMode="
            + this.armMemoryMode
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         result = result * 31 + Double.hashCode(this.massKg);
         result = result * 31 + Double.hashCode(this.motorDelaySeconds);
         result = result * 31 + this.stages.hashCode();
         result = result * 31 + Double.hashCode(this.dragAreaM2);
         result = result * 31 + Double.hashCode(this.machMax);
         result = result * 31 + Double.hashCode(this.maxLoadFactorG);
         result = result * 31 + Double.hashCode(this.cornerMach);
         result = result * 31 + Double.hashCode(this.maxAoaRad);
         result = result * 31 + Double.hashCode(this.thrustVectorRad);
         result = result * 31 + Double.hashCode(this.peakMach);
         result = result * 31 + Double.hashCode(this.boostAcceleration);
         result = result * 31 + (this.seeker == null ? 0 : this.seeker.hashCode());
         result = result * 31 + Double.hashCode(this.speedScale);
         result = result * 31 + this.smokeProfile.hashCode();
         result = result * 31 + Double.hashCode(this.guidanceDelaySeconds);
         result = result * 31 + Boolean.hashCode(this.loftEnabled);
         result = result * 31 + Double.hashCode(this.loftAngleDeg);
         result = result * 31 + Double.hashCode(this.activeRangeBlocks);
         result = result * 31 + Double.hashCode(this.seaSkimAltitude);
         result = result * 31 + Double.hashCode(this.proximityRadius);
         result = result * 31 + Double.hashCode(this.fuseArmDistance);
         return result * 31 + this.armMemoryMode.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MissileMotorTable.Entry var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.id, var2.id)) {
            return false;
         } else if (Double.compare(this.massKg, var2.massKg) != 0) {
            return false;
         } else if (Double.compare(this.motorDelaySeconds, var2.motorDelaySeconds) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.stages, var2.stages)) {
            return false;
         } else if (Double.compare(this.dragAreaM2, var2.dragAreaM2) != 0) {
            return false;
         } else if (Double.compare(this.machMax, var2.machMax) != 0) {
            return false;
         } else if (Double.compare(this.maxLoadFactorG, var2.maxLoadFactorG) != 0) {
            return false;
         } else if (Double.compare(this.cornerMach, var2.cornerMach) != 0) {
            return false;
         } else if (Double.compare(this.maxAoaRad, var2.maxAoaRad) != 0) {
            return false;
         } else if (Double.compare(this.thrustVectorRad, var2.thrustVectorRad) != 0) {
            return false;
         } else if (Double.compare(this.peakMach, var2.peakMach) != 0) {
            return false;
         } else if (Double.compare(this.boostAcceleration, var2.boostAcceleration) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.seeker, var2.seeker)) {
            return false;
         } else if (Double.compare(this.speedScale, var2.speedScale) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.smokeProfile, var2.smokeProfile)) {
            return false;
         } else if (Double.compare(this.guidanceDelaySeconds, var2.guidanceDelaySeconds) != 0) {
            return false;
         } else if (this.loftEnabled != var2.loftEnabled) {
            return false;
         } else if (Double.compare(this.loftAngleDeg, var2.loftAngleDeg) != 0) {
            return false;
         } else if (Double.compare(this.activeRangeBlocks, var2.activeRangeBlocks) != 0) {
            return false;
         } else if (Double.compare(this.seaSkimAltitude, var2.seaSkimAltitude) != 0) {
            return false;
         } else if (Double.compare(this.proximityRadius, var2.proximityRadius) != 0) {
            return false;
         } else {
            return Double.compare(this.fuseArmDistance, var2.fuseArmDistance) != 0 ? false : Intrinsics.areEqual(this.armMemoryMode, var2.armMemoryMode);
         }
      }
   }

         private static final class Listener extends SimpleJsonResourceReloadListener {
      public Listener() {
         super(new Gson(), "sbw/missile_motors");
      }

      protected void apply(@NotNull Map<ResourceLocation, ? extends JsonElement> input, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler) {
         Intrinsics.checkNotNullParameter(input, "input");
         Intrinsics.checkNotNullParameter(resources, "resources");
         Intrinsics.checkNotNullParameter(profiler, "profiler");
         int $i$f$mapNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Map.Entry element$iv$iv$iv : input.entrySet()) {
            int $i$a$_forEach_MapsKt___MapsKt$mapNotNullTo$1$iv$iv = 0;
            int $i$a$_mapNotNull_MissileMotorTable$Listener$apply$files$1 = 0;
            ResourceLocation id = (ResourceLocation)element$iv$iv$iv.getKey();
            JsonElement value = (JsonElement)element$iv$iv$iv.getValue();
            MissileMotorTable.Listener var20 = this;

            MissileMotorTable.Listener $this$apply_u24lambda_u242_u24lambda_u240;
            try {
               $this$apply_u24lambda_u242_u24lambda_u240 = var20;
               int $i$a$_runCatching_MissileMotorTable$Listener$apply$files$1$1 = 0;
               $this$apply_u24lambda_u242_u24lambda_u240 = (MissileMotorTable.Listener)((Object)(value.getAsJsonObject()));
            } catch (Throwable var27) {
               $this$apply_u24lambda_u242_u24lambda_u240 = (MissileMotorTable.Listener)((Object)(ResultKt.createFailure(var27)));
            }

            if ((($this$apply_u24lambda_u242_u24lambda_u240) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$apply_u24lambda_u242_u24lambda_u240)).exception : null) != null) {
               int $i$a$_onFailure_MissileMotorTable$Listener$apply$files$1$2 = 0;
               Mod.LOGGER.error("Invalid missile motor file {}", id);
            }

            JsonObject var10000 = (JsonObject)(
               (($this$apply_u24lambda_u242_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$apply_u24lambda_u242_u24lambda_u240
            );
            if (var10000 != null) {
               Object it$iv$iv = var10000;
               int $i$a$_let_MapsKt___MapsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         List files = (List)destination$iv$iv;
         MissileMotorTable.Listener $this$mapNotNull$iv = this;

         try {
            MissileMotorTable.Listener $this$apply_u24lambda_u244 = $this$mapNotNull$iv;
            int $i$a$_runCatching_MissileMotorTable$Listener$apply$1 = 0;
            var29 = ((Object)(MissileMotorTable.INSTANCE.parse$superbwarfare(files, MissileMotorTable.Listener::apply$lambda$4$lambda$3)));
         } catch (Throwable var26) {
            var29 = ((Object)(ResultKt.createFailure(var26)));
         }

         Throwable var35 = ((var29) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)(var29)).exception : null);
         if (var35 != null) {
            Throwable var31 = var35;
            int $i$a$_onFailure_MissileMotorTable$Listener$apply$2 = 0;
            Mod.LOGGER.error("Invalid missile motor table: {}", var31.getMessage());
         }

         MissileMotorTable.Table var32 = new MissileMotorTable.Table(MapsKt.emptyMap(), MapsKt.emptyMap(), SetsKt.emptySet());
         MissileMotorTable.table = (MissileMotorTable.Table)(((var29) instanceof kotlin.Result.Failure) ? var32 : var29);
      }

      private static final Unit apply$lambda$4$lambda$3(String id, Exception e) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(e, "e");
         Mod.LOGGER.error("Invalid missile motor {}: {}", id, e.getMessage());
         return Unit.INSTANCE;
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void apply(Object p0, ResourceManager p1, ProfilerFiller p2) {
         this.apply((Map<ResourceLocation, ? extends JsonElement>)p0, p1, p2);
      }
   }

      public static final class Seeker {
      @NotNull
      private final String kind;
      private final double fovDegrees;
      private final double lockAngleMaxDegrees;
      private final double gimbalDegrees;
      private final double rateMaxDegreesPerSecond;
      private final double memorySeconds;
      private final double lockSeconds;
      private final boolean radarDesignation;
      private final double warmUpSeconds;

      public Seeker(
         @NotNull String kind,
         double fovDegrees,
         double lockAngleMaxDegrees,
         double gimbalDegrees,
         double rateMaxDegreesPerSecond,
         double memorySeconds,
         double lockSeconds,
         boolean radarDesignation,
         double warmUpSeconds
      ) {
         super();
         Intrinsics.checkNotNullParameter(kind, "kind");
         this.kind = kind;
         this.fovDegrees = fovDegrees;
         this.lockAngleMaxDegrees = lockAngleMaxDegrees;
         this.gimbalDegrees = gimbalDegrees;
         this.rateMaxDegreesPerSecond = rateMaxDegreesPerSecond;
         this.memorySeconds = memorySeconds;
         this.lockSeconds = lockSeconds;
         this.radarDesignation = radarDesignation;
         this.warmUpSeconds = warmUpSeconds;
      }

      // $VF: synthetic method
      public Seeker(
         String var1,
         double var2,
         double var4,
         double var6,
         double var8,
         double var10,
         double var12,
         boolean var14,
         double var15,
         int var17,
         DefaultConstructorMarker var18
      ) {
         if ((var17 & 128) != 0) {
            var14 = false;
         }

         if ((var17 & 256) != 0) {
            var15 = 0.0;
         }

         this(var1, var2, var4, var6, var8, var10, var12, var14, var15);
      }

      @NotNull
      public final String getKind() {
         return this.kind;
      }

      public final double getFovDegrees() {
         return this.fovDegrees;
      }

      public final double getLockAngleMaxDegrees() {
         return this.lockAngleMaxDegrees;
      }

      public final double getGimbalDegrees() {
         return this.gimbalDegrees;
      }

      public final double getRateMaxDegreesPerSecond() {
         return this.rateMaxDegreesPerSecond;
      }

      public final double getMemorySeconds() {
         return this.memorySeconds;
      }

      public final double getLockSeconds() {
         return this.lockSeconds;
      }

      public final boolean getRadarDesignation() {
         return this.radarDesignation;
      }

      public final double getWarmUpSeconds() {
         return this.warmUpSeconds;
      }

      @NotNull
      public final CompoundTag toTag() {
         CompoundTag var1 = new CompoundTag();
         int $i$a$_apply_MissileMotorTable$Seeker$toTag$1 = 0;
         var1.putDouble("FovDegrees", this.fovDegrees);
         var1.putDouble("LockAngleMaxDegrees", this.lockAngleMaxDegrees);
         var1.putDouble("GimbalDegrees", this.gimbalDegrees);
         var1.putDouble("RateMaxDegreesPerSecond", this.rateMaxDegreesPerSecond);
         var1.putDouble("MemorySeconds", this.memorySeconds);
         var1.putDouble("LockSeconds", this.lockSeconds);
         if (this.radarDesignation) {
            var1.putBoolean("RadarDesignation", true);
         }

         if (this.warmUpSeconds > 0.0) {
            var1.putDouble("WarmUpSeconds", this.warmUpSeconds);
         }

         return var1;
      }

      @NotNull
      public final String component1() {
         return this.kind;
      }

      public final double component2() {
         return this.fovDegrees;
      }

      public final double component3() {
         return this.lockAngleMaxDegrees;
      }

      public final double component4() {
         return this.gimbalDegrees;
      }

      public final double component5() {
         return this.rateMaxDegreesPerSecond;
      }

      public final double component6() {
         return this.memorySeconds;
      }

      public final double component7() {
         return this.lockSeconds;
      }

      public final boolean component8() {
         return this.radarDesignation;
      }

      public final double component9() {
         return this.warmUpSeconds;
      }

      @NotNull
      public final MissileMotorTable.Seeker copy(
         @NotNull String kind,
         double fovDegrees,
         double lockAngleMaxDegrees,
         double gimbalDegrees,
         double rateMaxDegreesPerSecond,
         double memorySeconds,
         double lockSeconds,
         boolean radarDesignation,
         double warmUpSeconds
      ) {
         Intrinsics.checkNotNullParameter(kind, "kind");
         return new MissileMotorTable.Seeker(
            kind, fovDegrees, lockAngleMaxDegrees, gimbalDegrees, rateMaxDegreesPerSecond, memorySeconds, lockSeconds, radarDesignation, warmUpSeconds
         );
      }

      // $VF: synthetic method
      public static MissileMotorTable.Seeker copy$default(
         MissileMotorTable.Seeker var0,
         String var1,
         double var2,
         double var4,
         double var6,
         double var8,
         double var10,
         double var12,
         boolean var14,
         double var15,
         int var17,
         Object var18
      ) {
         if ((var17 & 1) != 0) {
            var1 = var0.kind;
         }

         if ((var17 & 2) != 0) {
            var2 = var0.fovDegrees;
         }

         if ((var17 & 4) != 0) {
            var4 = var0.lockAngleMaxDegrees;
         }

         if ((var17 & 8) != 0) {
            var6 = var0.gimbalDegrees;
         }

         if ((var17 & 16) != 0) {
            var8 = var0.rateMaxDegreesPerSecond;
         }

         if ((var17 & 32) != 0) {
            var10 = var0.memorySeconds;
         }

         if ((var17 & 64) != 0) {
            var12 = var0.lockSeconds;
         }

         if ((var17 & 128) != 0) {
            var14 = var0.radarDesignation;
         }

         if ((var17 & 256) != 0) {
            var15 = var0.warmUpSeconds;
         }

         return var0.copy(var1, var2, var4, var6, var8, var10, var12, var14, var15);
      }

      @NotNull
      @Override
      public String toString() {
         return "Seeker(kind="
            + this.kind
            + ", fovDegrees="
            + this.fovDegrees
            + ", lockAngleMaxDegrees="
            + this.lockAngleMaxDegrees
            + ", gimbalDegrees="
            + this.gimbalDegrees
            + ", rateMaxDegreesPerSecond="
            + this.rateMaxDegreesPerSecond
            + ", memorySeconds="
            + this.memorySeconds
            + ", lockSeconds="
            + this.lockSeconds
            + ", radarDesignation="
            + this.radarDesignation
            + ", warmUpSeconds="
            + this.warmUpSeconds
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.kind.hashCode();
         result = result * 31 + Double.hashCode(this.fovDegrees);
         result = result * 31 + Double.hashCode(this.lockAngleMaxDegrees);
         result = result * 31 + Double.hashCode(this.gimbalDegrees);
         result = result * 31 + Double.hashCode(this.rateMaxDegreesPerSecond);
         result = result * 31 + Double.hashCode(this.memorySeconds);
         result = result * 31 + Double.hashCode(this.lockSeconds);
         result = result * 31 + Boolean.hashCode(this.radarDesignation);
         return result * 31 + Double.hashCode(this.warmUpSeconds);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MissileMotorTable.Seeker var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.kind, var2.kind)) {
            return false;
         } else if (Double.compare(this.fovDegrees, var2.fovDegrees) != 0) {
            return false;
         } else if (Double.compare(this.lockAngleMaxDegrees, var2.lockAngleMaxDegrees) != 0) {
            return false;
         } else if (Double.compare(this.gimbalDegrees, var2.gimbalDegrees) != 0) {
            return false;
         } else if (Double.compare(this.rateMaxDegreesPerSecond, var2.rateMaxDegreesPerSecond) != 0) {
            return false;
         } else if (Double.compare(this.memorySeconds, var2.memorySeconds) != 0) {
            return false;
         } else if (Double.compare(this.lockSeconds, var2.lockSeconds) != 0) {
            return false;
         } else {
            return this.radarDesignation != var2.radarDesignation ? false : Double.compare(this.warmUpSeconds, var2.warmUpSeconds) == 0;
         }
      }
   }

      public static final class Stage {
      private final double seconds;
      private final double thrustN;
      private final double massLossKg;

      public Stage(double seconds, double thrustN, double massLossKg) {
         this.seconds = seconds;
         this.thrustN = thrustN;
         this.massLossKg = massLossKg;
      }

      public final double getSeconds() {
         return this.seconds;
      }

      public final double getThrustN() {
         return this.thrustN;
      }

      public final double getMassLossKg() {
         return this.massLossKg;
      }

      public final double component1() {
         return this.seconds;
      }

      public final double component2() {
         return this.thrustN;
      }

      public final double component3() {
         return this.massLossKg;
      }

      @NotNull
      public final MissileMotorTable.Stage copy(double seconds, double thrustN, double massLossKg) {
         return new MissileMotorTable.Stage(seconds, thrustN, massLossKg);
      }

      // $VF: synthetic method
      public static MissileMotorTable.Stage copy$default(MissileMotorTable.Stage var0, double var1, double var3, double var5, int var7, Object var8) {
         if ((var7 & 1) != 0) {
            var1 = var0.seconds;
         }

         if ((var7 & 2) != 0) {
            var3 = var0.thrustN;
         }

         if ((var7 & 4) != 0) {
            var5 = var0.massLossKg;
         }

         return var0.copy(var1, var3, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "Stage(seconds=" + this.seconds + ", thrustN=" + this.thrustN + ", massLossKg=" + this.massLossKg + ")";
      }

      @Override
      public int hashCode() {
         int result = Double.hashCode(this.seconds);
         result = result * 31 + Double.hashCode(this.thrustN);
         return result * 31 + Double.hashCode(this.massLossKg);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MissileMotorTable.Stage var2)) {
            return false;
         } else if (Double.compare(this.seconds, var2.seconds) != 0) {
            return false;
         } else {
            return Double.compare(this.thrustN, var2.thrustN) != 0 ? false : Double.compare(this.massLossKg, var2.massLossKg) == 0;
         }
      }
   }

         public static final class Table {
      @NotNull
      private final Map<String, MissileMotorTable.Entry> entries;
      @NotNull
      private final Map<String, String> aliases;
      @NotNull
      private final Set<String> unresolved;

      public Table(@NotNull Map<String, MissileMotorTable.Entry> entries, @NotNull Map<String, String> aliases, @NotNull Set<String> unresolved) {
         super();
         Intrinsics.checkNotNullParameter(entries, "entries");
         Intrinsics.checkNotNullParameter(aliases, "aliases");
         Intrinsics.checkNotNullParameter(unresolved, "unresolved");
         this.entries = entries;
         this.aliases = aliases;
         this.unresolved = unresolved;
      }

      @NotNull
      public final Map<String, MissileMotorTable.Entry> getEntries() {
         return this.entries;
      }

      @NotNull
      public final Map<String, String> getAliases() {
         return this.aliases;
      }

      @NotNull
      public final Set<String> getUnresolved() {
         return this.unresolved;
      }

      @Nullable
      public final MissileMotorTable.Entry resolve(@NotNull JsonObject store) {
         Intrinsics.checkNotNullParameter(store, "store");
         JsonElement var2 = store.get("MissileId");
         if (var2 != null) {
            String designation = var2.getAsString();
            if (designation != null) {
               int $i$a$_let_MissileMotorTable$Table$resolve$1 = 0;
               return this.entries.get(MissileMotorTable.INSTANCE.normalize(designation));
            }
         }

         MissileMotorTable var10000 = MissileMotorTable.INSTANCE;
         JsonElement var10001 = store.get("Name");
         String var13 = var10001 != null ? var10001.getAsString() : null;
         if (var13 == null) {
            var13 = "";
         }

         for (String designation : var10000.designations$superbwarfare(var13)) {
            MissileMotorTable.Entry it = this.lookup(designation);
            if (it != null) {
               int $i$a$_let_MissileMotorTable$Table$resolve$2 = 0;
               return it;
            }
         }

         String var11 = AircraftMissileLauncher.INSTANCE.visualModel$superbwarfare(store);
         MissileMotorTable.Entry var12;
         if (var11 != null) {
            String it = var11;
            int $i$a$_let_MissileMotorTable$Table$resolve$3 = 0;
            var12 = this.lookup(MissileMotorTable.INSTANCE.normalize(it));
         } else {
            var12 = null;
         }

         return var12;
      }

      private final MissileMotorTable.Entry lookup(String key) {
         MissileMotorTable.Entry target = this.entries.get(key);
         if (target != null) {
            int $i$a$_let_MissileMotorTable$Table$lookup$1 = 0;
            return target;
         } else {
            String var10000 = this.aliases.get(key);
            if (var10000 == null) {
               Iterable $this$firstOrNull$iv = MissileMotorTable.INSTANCE.getALIASES().entrySet();
               int $i$f$firstOrNull = 0;
               Iterator var7 = $this$firstOrNull$iv.iterator();

               while (true) {
                  if (!var7.hasNext()) {
                     var10000 = null;
                     break;
                  }

                  Object element$iv = var7.next();
                  Map.Entry it = (Map.Entry)element$iv;
                  int $i$a$_firstOrNull_MissileMotorTable$Table$lookup$target$1 = 0;
                  if (Intrinsics.areEqual(MissileMotorTable.INSTANCE.normalize((String)it.getKey()), key)) {
                     var10000 = (String)element$iv;
                     break;
                  }
               }

               var10000 = (Map.Entry)var10000 != null ? (String)((Map.Entry)var10000).getValue() : null;
               if (var10000 == null) {
                  return null;
               }
            }

            String targetx = var10000;
            return this.entries.get(MissileMotorTable.INSTANCE.normalize(targetx));
         }
      }

      public final boolean legacy(@NotNull JsonObject store) {
         Intrinsics.checkNotNullParameter(store, "store");
         MissileMotorTable var10000 = MissileMotorTable.INSTANCE;
         JsonElement var10001 = store.get("Name");
         String var9 = var10001 != null ? var10001.getAsString() : null;
         if (var9 == null) {
            var9 = "";
         }

         var $this$any$iv = var10000.designations$superbwarfare(var9);
         int $i$f$any = 0;
         boolean var8;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var8 = false;
         } else {
            Iterator var4 = $this$any$iv.iterator();

            while (true) {
               if (!var4.hasNext()) {
                  var8 = false;
                  break;
               }

               Object element$iv = var4.next();
               String it = (String)element$iv;
               int $i$a$_any_MissileMotorTable$Table$legacy$1 = 0;
               if (this.unresolved.contains(it)) {
                  var8 = true;
                  break;
               }
            }
         }

         return var8;
      }

      @NotNull
      public final Map<String, MissileMotorTable.Entry> component1() {
         return this.entries;
      }

      @NotNull
      public final Map<String, String> component2() {
         return this.aliases;
      }

      @NotNull
      public final Set<String> component3() {
         return this.unresolved;
      }

      @NotNull
      public final MissileMotorTable.Table copy(
         @NotNull Map<String, MissileMotorTable.Entry> entries, @NotNull Map<String, String> aliases, @NotNull Set<String> unresolved
      ) {
         Intrinsics.checkNotNullParameter(entries, "entries");
         Intrinsics.checkNotNullParameter(aliases, "aliases");
         Intrinsics.checkNotNullParameter(unresolved, "unresolved");
         return new MissileMotorTable.Table(entries, aliases, unresolved);
      }

      // $VF: synthetic method
      public static MissileMotorTable.Table copy$default(MissileMotorTable.Table var0, Map var1, Map var2, Set var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.entries;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.aliases;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.unresolved;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "Table(entries=" + this.entries + ", aliases=" + this.aliases + ", unresolved=" + this.unresolved + ")";
      }

      @Override
      public int hashCode() {
         int result = this.entries.hashCode();
         result = result * 31 + this.aliases.hashCode();
         return result * 31 + this.unresolved.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MissileMotorTable.Table var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.entries, var2.entries)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.aliases, var2.aliases) ? false : Intrinsics.areEqual(this.unresolved, var2.unresolved);
         }
      }
   }
}
