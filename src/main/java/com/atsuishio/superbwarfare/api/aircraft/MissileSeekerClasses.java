package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.compat.ffa.AircraftFfaBridge;
import com.atsuishio.superbwarfare.config.server.CountermeasureConfig;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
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
public final class MissileSeekerClasses {
   @NotNull
   public static final MissileSeekerClasses INSTANCE = new MissileSeekerClasses();
   @NotNull
   private static final Set<String> AIR_TO_AIR_MODES;
   @NotNull
   private static final Set<String> RESOLVABLE_MODES;
   @NotNull
   private static final Set<String> IRCCM_MODES;
   private static final double WORLD_SCALE = 0.32651888421966885;
   @NotNull
   private static MissileSeekerClasses.Table table = new MissileSeekerClasses.Table(MapsKt.emptyMap(), MapsKt.emptyMap());

   private MissileSeekerClasses() {
   }

   @NotNull
   public final Set<String> getIRCCM_MODES() {
      return IRCCM_MODES;
   }

   @NotNull
   public final MissileSeekerClasses.Table getTable() {
      return table;
   }

   @Nullable
   public final MissileSeekerClasses.SeekerClass resolve(@NotNull JsonObject store) {
      Intrinsics.checkNotNullParameter(store, "store");
      MissileSeekerClasses var2 = this;

      MissileSeekerClasses $this$resolve_u24lambda_u240;
      try {
         $this$resolve_u24lambda_u240 = var2;
         int $i$a$_runCatching_MissileSeekerClasses$resolve$1 = 0;
         $this$resolve_u24lambda_u240 = (MissileSeekerClasses)((Object)(table.resolve(store)));
      } catch (Throwable var5) {
         $this$resolve_u24lambda_u240 = (MissileSeekerClasses)((Object)(ResultKt.createFailure(var5)));
      }

      return (MissileSeekerClasses.SeekerClass)((($this$resolve_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$resolve_u24lambda_u240);
   }

   public final boolean writeTo(
      @NotNull CompoundTag tag, @NotNull JsonObject store, @Nullable MissileMotorTable.Entry motor, double dopplerGateMs, boolean terrainMask
   ) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      Intrinsics.checkNotNullParameter(store, "store");
      MissileSeekerClasses.SeekerClass var10000 = this.resolve(store);
      if (var10000 == null) {
         return false;
      } else {
         MissileSeekerClasses.SeekerClass c;
         label44: {
            c = var10000;
            if (motor != null) {
               MissileMotorTable.Seeker var12 = motor.getSeeker();
               if (var12 != null) {
                  MissileMotorTable.Seeker var9 = var12;
                  int $i$a$_takeIf_MissileSeekerClasses$writeTo$seeker$1 = 0;
                  var13 = Intrinsics.areEqual(var9.getKind(), "IR") == c.getInfrared() ? var9 : null;
                  break label44;
               }
            }

            var13 = null;
         }

         MissileMotorTable.Seeker seeker = var13;
         tag.putString("SeekerClass", c.getId());
         tag.putBoolean("SeekerInfrared", c.getInfrared());
         tag.putDouble("SeekerThreshold", c.getThreshold());
         tag.putDouble("SeekerRejection", c.getRejection());
         tag.putDouble("SeekerGateDegrees", c.getGateDegrees());
         tag.putBoolean("SeekerReacquire", c.getReacquire());
         tag.putDouble("SeekerReacquireSeconds", c.getReacquireSeconds());
         tag.putBoolean("SeekerRearAspectOnly", c.getRearAspectOnly());
         tag.putBoolean("SeekerDoppler", c.getDoppler());
         tag.putDouble("SeekerSusceptibility", c.getSusceptibility());
         tag.putDouble("SeekerEccm", c.getEccm());
         tag.putDouble("SeekerNotchAlone", c.getNotchAlone());
         Double var10002 = c.getFovDegrees();
         double var14;
         if (var10002 != null) {
            var14 = var10002;
         } else {
            Double var15 = seeker != null ? seeker.getFovDegrees() : null;
            var14 = var15 != null ? var15 : (c.getInfrared() ? 4.0 : 30.0);
         }

         tag.putDouble("SeekerFovDegrees", RangesKt.coerceIn(var14, 0.05, 120.0));
         tag.putDouble("DopplerGateBlocksPerTick", this.dopplerGateBlocksPerTick(dopplerGateMs));
         tag.putBoolean("SeekerTerrainMask", terrainMask);
         tag.putDouble("SeekerTerrainMemorySeconds", RangesKt.coerceIn(seeker != null ? seeker.getMemorySeconds() : 1.0, 0.0, 30.0));
         tag.putString("SeekerIrccmMode", c.getIrccmMode());
         tag.putDouble("SeekerSuspensionSeconds", c.getSuspensionSeconds());
         tag.putDouble("SeekerDopplerGateScale", c.getDopplerGateScale());
         tag.putBoolean("SeekerMultipathSensitive", c.getMultipathSensitive());
         return true;
      }
   }

   // $VF: synthetic method
   public static boolean writeTo$default(
      MissileSeekerClasses var0, CompoundTag var1, JsonObject var2, MissileMotorTable.Entry var3, double var4, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 4) != 0) {
         var3 = MissileMotorTable.INSTANCE.resolve(var2);
      }

      if ((var7 & 8) != 0) {
         var4 = CountermeasureConfig.dopplerGateMs();
      }

      if ((var7 & 16) != 0) {
         var6 = CountermeasureConfig.terrainMask();
      }

      return var0.writeTo(var1, var2, var3, var4, var6);
   }

   public final void writeIfKinematic(@NotNull CompoundTag tag, @NotNull JsonObject store, @Nullable MissileMotorTable.Entry motor) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      Intrinsics.checkNotNullParameter(store, "store");
      if (CountermeasureConfig.kinematic() && AircraftFfaBridge.INSTANCE.kinematicSeekers()) {
         MissileMotorTable.Entry var10003 = motor;
         if (motor == null) {
            var10003 = MissileMotorTable.INSTANCE.resolve(store);
         }

         writeTo$default(this, tag, store, var10003, 0.0, false, 24, null);
      }
   }

   public final double dopplerGateBlocksPerTick(double ms) {
      return RangesKt.coerceIn(ms * 0.32651888421966885 / 20, 1.0E-4, 20.0);
   }

   private final double number(JsonObject json, String key, double fallback) {
      JsonElement var10000 = json.get(key);
      if (var10000 == null) {
         return fallback;
      } else {
         JsonElement element = var10000;
         if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            int $i$a$_require_MissileSeekerClasses$number$1 = 0;
            String var7 = key + " must be a number";
            throw new IllegalArgumentException(var7.toString());
         } else {
            return element.getAsDouble();
         }
      }
   }

   private final boolean flag(JsonObject json, String key, boolean fallback) {
      JsonElement var10000 = json.get(key);
      if (var10000 == null) {
         return fallback;
      } else {
         JsonElement element = var10000;
         if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
            int $i$a$_require_MissileSeekerClasses$flag$1 = 0;
            String var6 = key + " must be a boolean";
            throw new IllegalArgumentException(var6.toString());
         } else {
            return element.getAsBoolean();
         }
      }
   }

   private final String text(JsonObject json, String key, String fallback) {
      JsonElement var10000 = json.get(key);
      if (var10000 == null) {
         return fallback;
      } else {
         JsonElement element = var10000;
         if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            int $i$a$_require_MissileSeekerClasses$text$1 = 0;
            String var6 = key + " must be a string";
            throw new IllegalArgumentException(var6.toString());
         } else {
            String var7 = element.getAsString();
            Intrinsics.checkNotNullExpressionValue(var7, "getAsString(...)");
            return var7;
         }
      }
   }

   @NotNull
   public final MissileSeekerClasses.SeekerClass parseClass$superbwarfare(
      @NotNull String id, @NotNull JsonObject json, @Nullable MissileSeekerClasses.SeekerClass base
   ) {
      boolean infrared;
      String var10000;
      label109: {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(json, "json");
         infrared = base != null ? base.getInfrared() : this.flag(json, "Infrared", false);
         if (base != null) {
            var10000 = base.getId();
            if (var10000 != null) {
               break label109;
            }
         }

         var10000 = id;
      }

      boolean var10001 = infrared;
      double var10002 = this.number(json, "Threshold", base != null ? base.getThreshold() : 0.0);
      double var10003 = this.number(json, "Rejection", base != null ? base.getRejection() : 0.0);
      double var10004 = this.number(json, "GateDegrees", base != null ? base.getGateDegrees() : 0.0);
      boolean var10005 = this.flag(json, "Reacquire", base != null ? base.getReacquire() : false);
      double var10006 = this.number(json, "ReacquireSeconds", base != null ? base.getReacquireSeconds() : 0.0);
      boolean var10007 = this.flag(json, "RearAspectOnly", base != null ? base.getRearAspectOnly() : false);
      boolean var10008 = this.flag(json, "Doppler", base != null ? base.getDoppler() : false);
      double var10009 = this.number(json, "Susceptibility", base != null ? base.getSusceptibility() : 0.0);
      double var10010 = this.number(json, "Eccm", base != null ? base.getEccm() : 0.0);
      double var10011 = this.number(json, "NotchAlone", base != null ? base.getNotchAlone() : 0.0);
      Double var10012;
      if (json.get("FovDegrees") != null) {
         double var24 = var10011;
         double var22 = var10010;
         double var20 = var10009;
         boolean var19 = var10008;
         boolean var18 = var10007;
         double var16 = var10006;
         boolean var15 = var10005;
         double var13 = var10004;
         double var11 = var10003;
         double var9 = var10002;
         String var7 = var10000;
         int $i$a$_let_MissileSeekerClasses$parseClass$1 = 0;
         double var26 = INSTANCE.number(json, "FovDegrees", 0.0);
         var10000 = var7;
         var10001 = infrared;
         var10002 = var9;
         var10003 = var11;
         var10004 = var13;
         var10005 = var15;
         var10006 = var16;
         var10007 = var18;
         var10008 = var19;
         var10009 = var20;
         var10010 = var22;
         var10011 = var24;
         var10012 = var26;
      } else {
         var10012 = base != null ? base.getFovDegrees() : null;
      }

      String var10016;
      label103: {
         if (base != null) {
            var10016 = base.getIrccmMode();
            if (var10016 != null) {
               break label103;
            }
         }

         var10016 = "NONE";
      }

      String var10013 = this.text(json, "IrccmMode", var10016);
      double var10014 = this.number(json, "SuspensionSeconds", base != null ? base.getSuspensionSeconds() : 0.45);
      double var10015 = this.number(json, "DopplerGateScale", base != null ? base.getDopplerGateScale() : 1.0);
      boolean var56 = this.flag(json, "MultipathSensitive", base != null ? base.getMultipathSensitive() : !infrared);
      boolean var10017 = this.flag(json, "AntiRadiation", base != null ? base.getAntiRadiation() : false);
      boolean var28 = this.flag(json, "GroundInfrared", base != null ? base.getGroundInfrared() : false);
      boolean var29 = var10017;
      boolean var30 = var56;
      double var31 = var10015;
      double var33 = var10014;
      String var35 = var10013;
      Double var36 = var10012;
      double var37 = var10011;
      double var39 = var10010;
      double var41 = var10009;
      boolean var43 = var10008;
      boolean var44 = var10007;
      double var45 = var10006;
      boolean var47 = var10005;
      double var48 = var10004;
      double var50 = var10003;
      double var52 = var10002;
      boolean var54 = var10001;
      String var55 = var10000;
      return new MissileSeekerClasses.SeekerClass(
         var55, var54, var52, var50, var48, var47, var45, var44, var43, var41, var39, var37, var36, var35, var33, var31, var30, var29, var28
      );
   }

   // $VF: synthetic method
   public static MissileSeekerClasses.SeekerClass parseClass$superbwarfare$default(
      MissileSeekerClasses var0, String var1, JsonObject var2, MissileSeekerClasses.SeekerClass var3, int var4, Object var5
   ) {
      if ((var4 & 4) != 0) {
         var3 = null;
      }

      return var0.parseClass$superbwarfare(var1, var2, var3);
   }

   @NotNull
   public final MissileSeekerClasses.Table parse$superbwarfare(
      @NotNull Collection<JsonObject> files, @NotNull Function2<? super String, ? super Exception, Unit> log
   ) {
      Intrinsics.checkNotNullParameter(files, "files");
      Intrinsics.checkNotNullParameter(log, "log");
      LinkedHashMap classes = new LinkedHashMap();
      LinkedHashMap missiles = new LinkedHashMap();

      for (JsonObject file : files) {
         JsonElement var10000 = file.get("Schema");
         if (var10000 != null ? var10000.getAsInt() != 1 : true) {
            int $i$a$_require_MissileSeekerClasses$parse$2 = 0;
            String var26 = "Schema must be 1";
            throw new IllegalArgumentException(var26.toString());
         }

         JsonObject var41 = file.getAsJsonObject("Classes");
         if (var41 != null) {
            Set var42 = var41.entrySet();
            if (var42 != null) {
               Iterable $this$forEach$iv = var42;
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  Entry var12 = (Entry)element$iv;
                  int $i$a$_forEach_MissileSeekerClasses$parse$3 = 0;
                  Intrinsics.checkNotNull(var12);
                  String id = (String)var12.getKey();
                  JsonElement value = (JsonElement)var12.getValue();

                  try {
                     Map e = classes;
                     MissileSeekerClasses var43 = INSTANCE;
                     Intrinsics.checkNotNull(id);
                     JsonObject var10002 = value.getAsJsonObject();
                     Intrinsics.checkNotNullExpressionValue(var10002, "getAsJsonObject(...)");
                     MissileSeekerClasses.SeekerClass var17 = parseClass$superbwarfare$default(var43, id, var10002, null, 4, null);
                     e.put(id, var17);
                  } catch (Exception var23) {
                     Intrinsics.checkNotNull(id);
                     log.invoke(id, var23);
                  }
               }
            }
         }
      }

      for (JsonObject file : files) {
         JsonObject var44 = file.getAsJsonObject("Missiles");
         if (var44 != null) {
            Set var45 = var44.entrySet();
            if (var45 != null) {
               Iterable $this$forEach$iv = var45;
               int $i$f$forEach = 0;

               for (Object element$iv : $this$forEach$iv) {
                  Entry var31 = (Entry)element$iv;
                  int $i$a$_forEach_MissileSeekerClasses$parse$4 = 0;
                  Intrinsics.checkNotNull(var31);
                  String id = (String)var31.getKey();
                  JsonElement value = (JsonElement)var31.getValue();

                  try {
                     Map var35 = missiles;
                     MissileMotorTable var46 = MissileMotorTable.INSTANCE;
                     Intrinsics.checkNotNull(id);
                     String var36 = var46.normalize(id);
                     MissileSeekerClasses.SeekerClass var48;
                     if (value.isJsonPrimitive()) {
                        Object var47 = classes.get(value.getAsString());
                        if (var47 == null) {
                           int $i$a$_requireNotNull_MissileSeekerClasses$parse$4$1 = 0;
                           String var37 = "Unknown seeker class " + value.getAsString();
                           throw new IllegalArgumentException(var37.toString());
                        }

                        var48 = (MissileSeekerClasses.SeekerClass)var47;
                     } else {
                        JsonObject o = value.getAsJsonObject();
                        Map var20 = classes;
                        JsonElement var49 = o.get("Class");
                        MissileSeekerClasses var50 = (MissileSeekerClasses)var20.get(var49 != null ? var49.getAsString() : null);
                        if (var50 == null) {
                           int $i$a$_requireNotNull_MissileSeekerClasses$parse$4$base$1 = 0;
                           String var40 = "Unknown seeker class " + o.get("Class");
                           throw new IllegalArgumentException(var40.toString());
                        }

                        MissileSeekerClasses.SeekerClass base = (MissileSeekerClasses.SeekerClass)var50;
                        var50 = INSTANCE;
                        Intrinsics.checkNotNull(o);
                        var48 = var50.parseClass$superbwarfare(id, o, base);
                     }

                     MissileSeekerClasses.SeekerClass var39 = var48;
                     var35.put(var36, var39);
                  } catch (Exception var22) {
                     Intrinsics.checkNotNull(id);
                     log.invoke(id, var22);
                  }
               }
            }
         }
      }

      return new MissileSeekerClasses.Table(classes, missiles);
   }

   // $VF: synthetic method
   public static MissileSeekerClasses.Table parse$superbwarfare$default(MissileSeekerClasses var0, Collection var1, Function2 var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = MissileSeekerClasses::parse$lambda$6;
      }

      return var0.parse$superbwarfare(var1, var2);
   }

   public final void install$superbwarfare(@NotNull MissileSeekerClasses.Table value) {
      Intrinsics.checkNotNullParameter(value, "value");
      table = value;
   }

   @SubscribeEvent
   public final void reload(@NotNull AddReloadListenerEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.addListener((PreparableReloadListener)(new MissileSeekerClasses.Listener()));
   }

   private static final Unit parse$lambda$6(String var0, Exception var1) {
      Intrinsics.checkNotNullParameter(var0, "<unused var>");
      Intrinsics.checkNotNullParameter(var1, "<unused var>");
      return Unit.INSTANCE;
   }

   static {
      String[] var0 = new String[]{"INFRARED", "ACTIVE_RADAR", "SEMI_ACTIVE_RADAR"};
      AIR_TO_AIR_MODES = SetsKt.setOf(var0);
      Set var10000 = AIR_TO_AIR_MODES;
      var0 = new String[]{"ANTI_RADIATION", "GROUND_INFRARED", "ACTIVE_SURFACE_RADAR"};
      RESOLVABLE_MODES = SetsKt.plus(var10000, SetsKt.setOf(var0));
      var0 = new String[]{"NONE", "FOV_GATE", "SUSPENSION", "DUAL_BAND_IIR", "PHOTOCONTRAST"};
      IRCCM_MODES = SetsKt.setOf(var0);
   }

         private static final class Listener extends SimpleJsonResourceReloadListener {
      public Listener() {
         super(new Gson(), "sbw/countermeasure_tolerance");
      }

      protected void apply(@NotNull Map<ResourceLocation, ? extends JsonElement> input, @NotNull ResourceManager resources, @NotNull ProfilerFiller profiler) {
         Intrinsics.checkNotNullParameter(input, "input");
         Intrinsics.checkNotNullParameter(resources, "resources");
         Intrinsics.checkNotNullParameter(profiler, "profiler");
         int $i$f$mapNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Entry element$iv$iv$iv : input.entrySet()) {
            int $i$a$_forEach_MapsKt___MapsKt$mapNotNullTo$1$iv$iv = 0;
            int $i$a$_mapNotNull_MissileSeekerClasses$Listener$apply$files$1 = 0;
            ResourceLocation id = (ResourceLocation)element$iv$iv$iv.getKey();
            JsonElement value = (JsonElement)element$iv$iv$iv.getValue();
            MissileSeekerClasses.Listener var20 = this;

            MissileSeekerClasses.Listener $this$apply_u24lambda_u242_u24lambda_u240;
            try {
               $this$apply_u24lambda_u242_u24lambda_u240 = var20;
               int $i$a$_runCatching_MissileSeekerClasses$Listener$apply$files$1$1 = 0;
               $this$apply_u24lambda_u242_u24lambda_u240 = (MissileSeekerClasses.Listener)((Object)(value.getAsJsonObject()));
            } catch (Throwable var27) {
               $this$apply_u24lambda_u242_u24lambda_u240 = (MissileSeekerClasses.Listener)((Object)(ResultKt.createFailure(var27)));
            }

            if ((($this$apply_u24lambda_u242_u24lambda_u240) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)($this$apply_u24lambda_u242_u24lambda_u240)).exception : null) != null) {
               int $i$a$_onFailure_MissileSeekerClasses$Listener$apply$files$1$2 = 0;
               Mod.LOGGER.error("Invalid countermeasure tolerance file {}", id);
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
         MissileSeekerClasses.Listener $this$mapNotNull$iv = this;

         try {
            MissileSeekerClasses.Listener $this$apply_u24lambda_u244 = $this$mapNotNull$iv;
            int $i$a$_runCatching_MissileSeekerClasses$Listener$apply$1 = 0;
            var29 = ((Object)(MissileSeekerClasses.INSTANCE.parse$superbwarfare(files, MissileSeekerClasses.Listener::apply$lambda$4$lambda$3)));
         } catch (Throwable var26) {
            var29 = ((Object)(ResultKt.createFailure(var26)));
         }

         Throwable var35 = ((var29) instanceof kotlin.Result.Failure ? ((kotlin.Result.Failure)(var29)).exception : null);
         if (var35 != null) {
            Throwable var31 = var35;
            int $i$a$_onFailure_MissileSeekerClasses$Listener$apply$2 = 0;
            Mod.LOGGER.error("Invalid countermeasure tolerance table: {}", var31.getMessage());
         }

         MissileSeekerClasses.Table var32 = new MissileSeekerClasses.Table(MapsKt.emptyMap(), MapsKt.emptyMap());
         MissileSeekerClasses.table = (MissileSeekerClasses.Table)(((var29) instanceof kotlin.Result.Failure) ? var32 : var29);
      }

      private static final Unit apply$lambda$4$lambda$3(String id, Exception e) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(e, "e");
         Mod.LOGGER.error("Invalid seeker class {}: {}", id, e.getMessage());
         return Unit.INSTANCE;
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void apply(Object p0, ResourceManager p1, ProfilerFiller p2) {
         this.apply((Map<ResourceLocation, ? extends JsonElement>)p0, p1, p2);
      }
   }

         public static final class SeekerClass {
      @NotNull
      private final String id;
      private final boolean infrared;
      private final double threshold;
      private final double rejection;
      private final double gateDegrees;
      private final boolean reacquire;
      private final double reacquireSeconds;
      private final boolean rearAspectOnly;
      private final boolean doppler;
      private final double susceptibility;
      private final double eccm;
      private final double notchAlone;
      @Nullable
      private final Double fovDegrees;
      @NotNull
      private final String irccmMode;
      private final double suspensionSeconds;
      private final double dopplerGateScale;
      private final boolean multipathSensitive;
      private final boolean antiRadiation;
      private final boolean groundInfrared;

      public SeekerClass(
         @NotNull String id,
         boolean infrared,
         double threshold,
         double rejection,
         double gateDegrees,
         boolean reacquire,
         double reacquireSeconds,
         boolean rearAspectOnly,
         boolean doppler,
         double susceptibility,
         double eccm,
         double notchAlone,
         @Nullable Double fovDegrees,
         @NotNull String irccmMode,
         double suspensionSeconds,
         double dopplerGateScale,
         boolean multipathSensitive,
         boolean antiRadiation,
         boolean groundInfrared
      ) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(irccmMode, "irccmMode");
         super();
         this.id = id;
         this.infrared = infrared;
         this.threshold = threshold;
         this.rejection = rejection;
         this.gateDegrees = gateDegrees;
         this.reacquire = reacquire;
         this.reacquireSeconds = reacquireSeconds;
         this.rearAspectOnly = rearAspectOnly;
         this.doppler = doppler;
         this.susceptibility = susceptibility;
         this.eccm = eccm;
         this.notchAlone = notchAlone;
         this.fovDegrees = fovDegrees;
         this.irccmMode = irccmMode;
         this.suspensionSeconds = suspensionSeconds;
         this.dopplerGateScale = dopplerGateScale;
         this.multipathSensitive = multipathSensitive;
         this.antiRadiation = antiRadiation;
         this.groundInfrared = groundInfrared;
         if (StringsKt.isBlank(this.id) || this.id.length() > 16) {
            int $i$a$_require_MissileSeekerClasses$SeekerClass$1 = 0;
            String var37 = "Seeker class id must be 1-16 characters";
            throw new IllegalArgumentException(var37.toString());
         } else {
            _init_$check(this.threshold, RangesKt.rangeTo(0.0, 100.0), "Threshold");
            _init_$check(this.rejection, RangesKt.rangeTo(0.0, 1.0), "Rejection");
            _init_$check(this.gateDegrees, RangesKt.rangeTo(0.0, 30.0), "GateDegrees");
            _init_$check(this.reacquireSeconds, RangesKt.rangeTo(0.0, 30.0), "ReacquireSeconds");
            _init_$check(this.susceptibility, RangesKt.rangeTo(0.0, 1.0), "Susceptibility");
            _init_$check(this.eccm, RangesKt.rangeTo(0.0, 1.0), "Eccm");
            _init_$check(this.notchAlone, RangesKt.rangeTo(0.0, 1.0), "NotchAlone");
            _init_$check(this.suspensionSeconds, RangesKt.rangeTo(0.0, 10.0), "SuspensionSeconds");
            _init_$check(this.dopplerGateScale, RangesKt.rangeTo(0.1, 5.0), "DopplerGateScale");
            if (!MissileSeekerClasses.INSTANCE.getIRCCM_MODES().contains(this.irccmMode)) {
               int $i$a$_require_MissileSeekerClasses$SeekerClass$2 = 0;
               String var35 = "Seeker IrccmMode invalid: " + this.irccmMode;
               throw new IllegalArgumentException(var35.toString());
            } else {
               if (this.fovDegrees != null) {
                  double it = this.fovDegrees.doubleValue();
                  int $i$a$_let_MissileSeekerClasses$SeekerClass$3 = 0;
                  _init_$check(it, RangesKt.rangeTo(0.05, 120.0), "FovDegrees");
               }

               if (this.infrared && !(this.threshold > 0.0)) {
                  int $i$a$_require_MissileSeekerClasses$SeekerClass$4 = 0;
                  String var33 = "An infrared class needs a threshold";
                  throw new IllegalArgumentException(var33.toString());
               }
            }
         }
      }

      // $VF: synthetic method
      public SeekerClass(
         String var1,
         boolean var2,
         double var3,
         double var5,
         double var7,
         boolean var9,
         double var10,
         boolean var12,
         boolean var13,
         double var14,
         double var16,
         double var18,
         Double var20,
         String var21,
         double var22,
         double var24,
         boolean var26,
         boolean var27,
         boolean var28,
         int var29,
         DefaultConstructorMarker var30
      ) {
         if ((var29 & 4) != 0) {
            var3 = 0.0;
         }

         if ((var29 & 8) != 0) {
            var5 = 0.0;
         }

         if ((var29 & 16) != 0) {
            var7 = 0.0;
         }

         if ((var29 & 32) != 0) {
            var9 = false;
         }

         if ((var29 & 64) != 0) {
            var10 = 0.0;
         }

         if ((var29 & 128) != 0) {
            var12 = false;
         }

         if ((var29 & 256) != 0) {
            var13 = false;
         }

         if ((var29 & 512) != 0) {
            var14 = 0.0;
         }

         if ((var29 & 1024) != 0) {
            var16 = 0.0;
         }

         if ((var29 & 2048) != 0) {
            var18 = 0.0;
         }

         if ((var29 & 4096) != 0) {
            var20 = null;
         }

         if ((var29 & 8192) != 0) {
            var21 = "NONE";
         }

         if ((var29 & 16384) != 0) {
            var22 = 0.45;
         }

         if ((var29 & 32768) != 0) {
            var24 = 1.0;
         }

         if ((var29 & 65536) != 0) {
            var26 = !var2;
         }

         if ((var29 & 131072) != 0) {
            var27 = false;
         }

         if ((var29 & 262144) != 0) {
            var28 = false;
         }

         this(var1, var2, var3, var5, var7, var9, var10, var12, var13, var14, var16, var18, var20, var21, var22, var24, var26, var27, var28);
      }

      @NotNull
      public final String getId() {
         return this.id;
      }

      public final boolean getInfrared() {
         return this.infrared;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final double getRejection() {
         return this.rejection;
      }

      public final double getGateDegrees() {
         return this.gateDegrees;
      }

      public final boolean getReacquire() {
         return this.reacquire;
      }

      public final double getReacquireSeconds() {
         return this.reacquireSeconds;
      }

      public final boolean getRearAspectOnly() {
         return this.rearAspectOnly;
      }

      public final boolean getDoppler() {
         return this.doppler;
      }

      public final double getSusceptibility() {
         return this.susceptibility;
      }

      public final double getEccm() {
         return this.eccm;
      }

      public final double getNotchAlone() {
         return this.notchAlone;
      }

      @Nullable
      public final Double getFovDegrees() {
         return this.fovDegrees;
      }

      @NotNull
      public final String getIrccmMode() {
         return this.irccmMode;
      }

      public final double getSuspensionSeconds() {
         return this.suspensionSeconds;
      }

      public final double getDopplerGateScale() {
         return this.dopplerGateScale;
      }

      public final boolean getMultipathSensitive() {
         return this.multipathSensitive;
      }

      public final boolean getAntiRadiation() {
         return this.antiRadiation;
      }

      public final boolean getGroundInfrared() {
         return this.groundInfrared;
      }

      @NotNull
      public final String component1() {
         return this.id;
      }

      public final boolean component2() {
         return this.infrared;
      }

      public final double component3() {
         return this.threshold;
      }

      public final double component4() {
         return this.rejection;
      }

      public final double component5() {
         return this.gateDegrees;
      }

      public final boolean component6() {
         return this.reacquire;
      }

      public final double component7() {
         return this.reacquireSeconds;
      }

      public final boolean component8() {
         return this.rearAspectOnly;
      }

      public final boolean component9() {
         return this.doppler;
      }

      public final double component10() {
         return this.susceptibility;
      }

      public final double component11() {
         return this.eccm;
      }

      public final double component12() {
         return this.notchAlone;
      }

      @Nullable
      public final Double component13() {
         return this.fovDegrees;
      }

      @NotNull
      public final String component14() {
         return this.irccmMode;
      }

      public final double component15() {
         return this.suspensionSeconds;
      }

      public final double component16() {
         return this.dopplerGateScale;
      }

      public final boolean component17() {
         return this.multipathSensitive;
      }

      public final boolean component18() {
         return this.antiRadiation;
      }

      public final boolean component19() {
         return this.groundInfrared;
      }

      @NotNull
      public final MissileSeekerClasses.SeekerClass copy(
         @NotNull String id,
         boolean infrared,
         double threshold,
         double rejection,
         double gateDegrees,
         boolean reacquire,
         double reacquireSeconds,
         boolean rearAspectOnly,
         boolean doppler,
         double susceptibility,
         double eccm,
         double notchAlone,
         @Nullable Double fovDegrees,
         @NotNull String irccmMode,
         double suspensionSeconds,
         double dopplerGateScale,
         boolean multipathSensitive,
         boolean antiRadiation,
         boolean groundInfrared
      ) {
         Intrinsics.checkNotNullParameter(id, "id");
         Intrinsics.checkNotNullParameter(irccmMode, "irccmMode");
         return new MissileSeekerClasses.SeekerClass(
            id,
            infrared,
            threshold,
            rejection,
            gateDegrees,
            reacquire,
            reacquireSeconds,
            rearAspectOnly,
            doppler,
            susceptibility,
            eccm,
            notchAlone,
            fovDegrees,
            irccmMode,
            suspensionSeconds,
            dopplerGateScale,
            multipathSensitive,
            antiRadiation,
            groundInfrared
         );
      }

      // $VF: synthetic method
      public static MissileSeekerClasses.SeekerClass copy$default(
         MissileSeekerClasses.SeekerClass var0,
         String var1,
         boolean var2,
         double var3,
         double var5,
         double var7,
         boolean var9,
         double var10,
         boolean var12,
         boolean var13,
         double var14,
         double var16,
         double var18,
         Double var20,
         String var21,
         double var22,
         double var24,
         boolean var26,
         boolean var27,
         boolean var28,
         int var29,
         Object var30
      ) {
         if ((var29 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var29 & 2) != 0) {
            var2 = var0.infrared;
         }

         if ((var29 & 4) != 0) {
            var3 = var0.threshold;
         }

         if ((var29 & 8) != 0) {
            var5 = var0.rejection;
         }

         if ((var29 & 16) != 0) {
            var7 = var0.gateDegrees;
         }

         if ((var29 & 32) != 0) {
            var9 = var0.reacquire;
         }

         if ((var29 & 64) != 0) {
            var10 = var0.reacquireSeconds;
         }

         if ((var29 & 128) != 0) {
            var12 = var0.rearAspectOnly;
         }

         if ((var29 & 256) != 0) {
            var13 = var0.doppler;
         }

         if ((var29 & 512) != 0) {
            var14 = var0.susceptibility;
         }

         if ((var29 & 1024) != 0) {
            var16 = var0.eccm;
         }

         if ((var29 & 2048) != 0) {
            var18 = var0.notchAlone;
         }

         if ((var29 & 4096) != 0) {
            var20 = var0.fovDegrees;
         }

         if ((var29 & 8192) != 0) {
            var21 = var0.irccmMode;
         }

         if ((var29 & 16384) != 0) {
            var22 = var0.suspensionSeconds;
         }

         if ((var29 & 32768) != 0) {
            var24 = var0.dopplerGateScale;
         }

         if ((var29 & 65536) != 0) {
            var26 = var0.multipathSensitive;
         }

         if ((var29 & 131072) != 0) {
            var27 = var0.antiRadiation;
         }

         if ((var29 & 262144) != 0) {
            var28 = var0.groundInfrared;
         }

         return var0.copy(var1, var2, var3, var5, var7, var9, var10, var12, var13, var14, var16, var18, var20, var21, var22, var24, var26, var27, var28);
      }

      @NotNull
      @Override
      public String toString() {
         return "SeekerClass(id="
            + this.id
            + ", infrared="
            + this.infrared
            + ", threshold="
            + this.threshold
            + ", rejection="
            + this.rejection
            + ", gateDegrees="
            + this.gateDegrees
            + ", reacquire="
            + this.reacquire
            + ", reacquireSeconds="
            + this.reacquireSeconds
            + ", rearAspectOnly="
            + this.rearAspectOnly
            + ", doppler="
            + this.doppler
            + ", susceptibility="
            + this.susceptibility
            + ", eccm="
            + this.eccm
            + ", notchAlone="
            + this.notchAlone
            + ", fovDegrees="
            + this.fovDegrees
            + ", irccmMode="
            + this.irccmMode
            + ", suspensionSeconds="
            + this.suspensionSeconds
            + ", dopplerGateScale="
            + this.dopplerGateScale
            + ", multipathSensitive="
            + this.multipathSensitive
            + ", antiRadiation="
            + this.antiRadiation
            + ", groundInfrared="
            + this.groundInfrared
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         result = result * 31 + Boolean.hashCode(this.infrared);
         result = result * 31 + Double.hashCode(this.threshold);
         result = result * 31 + Double.hashCode(this.rejection);
         result = result * 31 + Double.hashCode(this.gateDegrees);
         result = result * 31 + Boolean.hashCode(this.reacquire);
         result = result * 31 + Double.hashCode(this.reacquireSeconds);
         result = result * 31 + Boolean.hashCode(this.rearAspectOnly);
         result = result * 31 + Boolean.hashCode(this.doppler);
         result = result * 31 + Double.hashCode(this.susceptibility);
         result = result * 31 + Double.hashCode(this.eccm);
         result = result * 31 + Double.hashCode(this.notchAlone);
         result = result * 31 + (this.fovDegrees == null ? 0 : this.fovDegrees.hashCode());
         result = result * 31 + this.irccmMode.hashCode();
         result = result * 31 + Double.hashCode(this.suspensionSeconds);
         result = result * 31 + Double.hashCode(this.dopplerGateScale);
         result = result * 31 + Boolean.hashCode(this.multipathSensitive);
         result = result * 31 + Boolean.hashCode(this.antiRadiation);
         return result * 31 + Boolean.hashCode(this.groundInfrared);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MissileSeekerClasses.SeekerClass var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.id, var2.id)) {
            return false;
         } else if (this.infrared != var2.infrared) {
            return false;
         } else if (Double.compare(this.threshold, var2.threshold) != 0) {
            return false;
         } else if (Double.compare(this.rejection, var2.rejection) != 0) {
            return false;
         } else if (Double.compare(this.gateDegrees, var2.gateDegrees) != 0) {
            return false;
         } else if (this.reacquire != var2.reacquire) {
            return false;
         } else if (Double.compare(this.reacquireSeconds, var2.reacquireSeconds) != 0) {
            return false;
         } else if (this.rearAspectOnly != var2.rearAspectOnly) {
            return false;
         } else if (this.doppler != var2.doppler) {
            return false;
         } else if (Double.compare(this.susceptibility, var2.susceptibility) != 0) {
            return false;
         } else if (Double.compare(this.eccm, var2.eccm) != 0) {
            return false;
         } else if (Double.compare(this.notchAlone, var2.notchAlone) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.fovDegrees, var2.fovDegrees)) {
            return false;
         } else if (!Intrinsics.areEqual(this.irccmMode, var2.irccmMode)) {
            return false;
         } else if (Double.compare(this.suspensionSeconds, var2.suspensionSeconds) != 0) {
            return false;
         } else if (Double.compare(this.dopplerGateScale, var2.dopplerGateScale) != 0) {
            return false;
         } else if (this.multipathSensitive != var2.multipathSensitive) {
            return false;
         } else {
            return this.antiRadiation != var2.antiRadiation ? false : this.groundInfrared == var2.groundInfrared;
         }
      }

      private static final void _init_$check(double x, ClosedFloatingPointRange<Double> range, String name) {
         if (Double.isInfinite(x) || Double.isNaN(x) || !range.contains(x)) {
            int $i$a$_require_MissileSeekerClasses$SeekerClass$check$1 = 0;
            String var6 = "Seeker " + name + " out of range: " + x;
            throw new IllegalArgumentException(var6.toString());
         }
      }
   }

         public static final class Table {
      @NotNull
      private final Map<String, MissileSeekerClasses.SeekerClass> classes;
      @NotNull
      private final Map<String, MissileSeekerClasses.SeekerClass> missiles;

      public Table(@NotNull Map<String, MissileSeekerClasses.SeekerClass> classes, @NotNull Map<String, MissileSeekerClasses.SeekerClass> missiles) {
         Intrinsics.checkNotNullParameter(classes, "classes");
         Intrinsics.checkNotNullParameter(missiles, "missiles");
         super();
         this.classes = classes;
         this.missiles = missiles;
      }

      @NotNull
      public final Map<String, MissileSeekerClasses.SeekerClass> getClasses() {
         return this.classes;
      }

      @NotNull
      public final Map<String, MissileSeekerClasses.SeekerClass> getMissiles() {
         return this.missiles;
      }

      @Nullable
      public final MissileSeekerClasses.SeekerClass resolve(@NotNull JsonObject store) {
         Intrinsics.checkNotNullParameter(store, "store");
         MissileSeekerClasses.Table var4 = this;

         MissileSeekerClasses.Table $this$resolve_u24lambda_u240;
         try {
            String var25;
            label131: {
               $this$resolve_u24lambda_u240 = var4;
               int $i$a$_runCatching_MissileSeekerClasses$Table$resolve$mode$1 = 0;
               JsonObject var10000 = store.getAsJsonObject("Guidance");
               if (var10000 != null) {
                  JsonElement var24 = var10000.get("Mode");
                  if (var24 != null) {
                     var25 = var24.getAsString();
                     break label131;
                  }
               }

               var25 = null;
            }

            $this$resolve_u24lambda_u240 = (MissileSeekerClasses.Table)((Object)(var25));
         } catch (Throwable var12) {
            $this$resolve_u24lambda_u240 = (MissileSeekerClasses.Table)((Object)(ResultKt.createFailure(var12)));
         }

         String var26 = (String)((($this$resolve_u24lambda_u240) instanceof kotlin.Result.Failure) ? null : $this$resolve_u24lambda_u240);
         if (var26 == null) {
            return null;
         } else {
            String mode = var26;
            if (!MissileSeekerClasses.RESOLVABLE_MODES.contains(mode)) {
               return null;
            } else {
               List var13 = CollectionsKt.createListBuilder();
               int $i$a$_buildList_MissileSeekerClasses$Table$resolve$keys$1 = 0;
               JsonElement var27 = store.get("MissileId");
               if (var27 != null) {
                  var26 = var27.getAsString();
                  if (var26 != null) {
                     String it = var26;
                     int $i$a$_let_MissileSeekerClasses$Table$resolve$keys$1$1 = 0;
                     var13.add(MissileMotorTable.INSTANCE.normalize(it));
                  }
               }

               MissileMotorTable var10001 = MissileMotorTable.INSTANCE;
               JsonElement var10002 = store.get("Name");
               String var36 = var10002 != null ? var10002.getAsString() : null;
               if (var36 == null) {
                  var36 = "";
               }

               var13.addAll(var10001.designations$superbwarfare(var36));
               MissileMotorTable.Entry var29 = MissileMotorTable.INSTANCE.resolve(store);
               if (var29 != null) {
                  var26 = var29.getId();
                  if (var26 != null) {
                     String it = var26;
                     int $i$a$_let_MissileSeekerClasses$Table$resolve$keys$1$2 = 0;
                     var13.add(MissileMotorTable.INSTANCE.normalize(it));
                  }
               }

               var26 = AircraftMissileLauncher.INSTANCE.visualModel$superbwarfare(store);
               if (var26 != null) {
                  String it = var26;
                  int $i$a$_let_MissileSeekerClasses$Table$resolve$keys$1$3 = 0;
                  var13.add(MissileMotorTable.INSTANCE.normalize(it));
               }

               List keys = CollectionsKt.build(var13);
               $this$resolve_u24lambda_u240 = keys.iterator();

               while (true) {
                  if (!$this$resolve_u24lambda_u240.hasNext()) {
                     var35 = null;
                     break;
                  }

                  String key = (String)$this$resolve_u24lambda_u240.next();
                  int $i$a$_firstNotNullOfOrNull_MissileSeekerClasses$Table$resolve$1 = 0;
                  MissileSeekerClasses.SeekerClass var32 = this.missiles.get(key);
                  MissileSeekerClasses.SeekerClass var34;
                  if (var32 != null) {
                     MissileSeekerClasses.SeekerClass var23;
                     label105: {
                        label138: {
                           var23 = var32;
                           int $i$a$_takeIf_MissileSeekerClasses$Table$resolve$1$1 = 0;
                           switch (mode.hashCode()) {
                              case -313061255:
                                 if (mode.equals("GROUND_INFRARED")) {
                                    var33 = var23.getGroundInfrared();
                                    break label105;
                                 }
                                 break label138;
                              case 256162206:
                                 if (!mode.equals("SEMI_ACTIVE_RADAR")) {
                                    break label138;
                                 }
                                 break;
                              case 307764027:
                                 if (!mode.equals("ACTIVE_SURFACE_RADAR")) {
                                    break label138;
                                 }
                                 break;
                              case 327883716:
                                 if (mode.equals("ANTI_RADIATION")) {
                                    var33 = var23.getAntiRadiation();
                                    break label105;
                                 }
                                 break label138;
                              case 704910445:
                                 if (!mode.equals("ACTIVE_RADAR")) {
                                    break label138;
                                 }
                                 break;
                              case 963732673:
                                 if (mode.equals("INFRARED")) {
                                    if (var23.getInfrared() && !var23.getGroundInfrared() && !var23.getAntiRadiation()) {
                                       var33 = true;
                                       break label105;
                                    }

                                    var33 = false;
                                    break label105;
                                 }
                              default:
                                 break label138;
                           }

                           if (!var23.getInfrared() && !var23.getGroundInfrared() && !var23.getAntiRadiation()) {
                              var33 = true;
                              break label105;
                           }

                           var33 = false;
                           break label105;
                        }

                        var33 = false;
                     }

                     var34 = var33 ? var23 : null;
                  } else {
                     var34 = null;
                  }

                  MissileSeekerClasses.SeekerClass var18 = var34;
                  if (var18 != null) {
                     var35 = var18;
                     break;
                  }
               }

               return var35;
            }
         }
      }

      @NotNull
      public final Map<String, MissileSeekerClasses.SeekerClass> component1() {
         return this.classes;
      }

      @NotNull
      public final Map<String, MissileSeekerClasses.SeekerClass> component2() {
         return this.missiles;
      }

      @NotNull
      public final MissileSeekerClasses.Table copy(
         @NotNull Map<String, MissileSeekerClasses.SeekerClass> classes, @NotNull Map<String, MissileSeekerClasses.SeekerClass> missiles
      ) {
         Intrinsics.checkNotNullParameter(classes, "classes");
         Intrinsics.checkNotNullParameter(missiles, "missiles");
         return new MissileSeekerClasses.Table(classes, missiles);
      }

      // $VF: synthetic method
      public static MissileSeekerClasses.Table copy$default(MissileSeekerClasses.Table var0, Map var1, Map var2, int var3, Object var4) {
         if ((var3 & 1) != 0) {
            var1 = var0.classes;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.missiles;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "Table(classes=" + this.classes + ", missiles=" + this.missiles + ")";
      }

      @Override
      public int hashCode() {
         int result = this.classes.hashCode();
         return result * 31 + this.missiles.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MissileSeekerClasses.Table var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.classes, var2.classes) ? false : Intrinsics.areEqual(this.missiles, var2.missiles);
         }
      }
   }
}
