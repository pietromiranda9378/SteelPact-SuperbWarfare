package com.atsuishio.superbwarfare.client.sound.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare", bus = Bus.MOD)
public final class VehicleAudioProfiles extends SimplePreparableReloadListener<Map<ResourceLocation, ? extends JsonObject>> {
   @NotNull
   public static final VehicleAudioProfiles INSTANCE = new VehicleAudioProfiles();
   @NotNull
   private static final String FOLDER = "sbw/vehicle_audio";
   @NotNull
   private static volatile Map<ResourceLocation, VehicleAudioProfiles.Profile> profiles = MapsKt.emptyMap();

   private VehicleAudioProfiles() {
   }

   private final Logger getLOGGER() {
      return Mod.LOGGER;
   }

   @JvmStatic
   @Nullable
   public static final VehicleAudioProfiles.Profile forType(@Nullable ResourceLocation type) {
      return type == null ? null : profiles.get(type);
   }

   @JvmStatic
   public static final int count() {
      return profiles.size();
   }

   @NotNull
   protected Map<ResourceLocation, JsonObject> prepare(@NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
      Intrinsics.checkNotNullParameter(manager, "manager");
      Intrinsics.checkNotNullParameter(profiler, "profiler");
      HashMap out = new HashMap();
      Map var10000 = manager.listResources("sbw/vehicle_audio", VehicleAudioProfiles::prepare$lambda$0);
      Intrinsics.checkNotNullExpressionValue(var10000, "listResources(...)");

      for (Entry var5 : var10000.entrySet()) {
         ResourceLocation file = (ResourceLocation)var5.getKey();
         Resource resource = (Resource)var5.getValue();
         String var24 = file.getPath();
         Intrinsics.checkNotNullExpressionValue(var24, "getPath(...)");
         String e = var24;
         byte var10 = 18;
         int reader = file.getPath().length() - 5;
         String var25 = e.substring(var10, reader);
         Intrinsics.checkNotNullExpressionValue(var25, "substring(...)");
         String path = var25;

         try {
            var var20 = resource.openAsReader();
            Throwable var21 = null;

            try {
               BufferedReader readerx = var20;
               int $i$a$_use_VehicleAudioProfiles$prepare$2 = 0;
               JsonElement json = JsonParser.parseReader(readerx);
               if (json.isJsonObject()) {
                  out.put(new ResourceLocation(file.getNamespace(), path), json.getAsJsonObject());
               }

               Unit var23 = Unit.INSTANCE;
            } catch (Throwable var17) {
               var21 = var17;
               throw var17;
            } finally {
               CloseableKt.closeFinally(var20, var21);
            }
         } catch (Exception var19) {
            this.getLOGGER().warn("Vehicle audio profile {} is unreadable: {}", file, var19.toString());
         }
      }

      return out;
   }

   protected void apply(@NotNull Map<ResourceLocation, JsonObject> raw, @NotNull ResourceManager manager, @NotNull ProfilerFiller profiler) {
      Intrinsics.checkNotNullParameter(raw, "raw");
      Intrinsics.checkNotNullParameter(manager, "manager");
      Intrinsics.checkNotNullParameter(profiler, "profiler");
      HashMap resolved = new HashMap();

      for (ResourceLocation id : raw.keySet()) {
         String var10000 = id.getPath();
         Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
         if (!StringsKt.startsWith$default(var10000, "shared/", false, 2, null)) {
            JsonObject var10 = this.flatten(id, raw, 0);
            if (var10 != null) {
               JsonObject merged = var10;

               try {
                  resolved.put(id, parse(id, merged));
               } catch (Exception var9) {
                  this.getLOGGER().warn("Vehicle audio profile {} is invalid: {}", id, var9.toString());
               }
            }
         }
      }

      profiles = resolved;
      VehicleAudioController.INSTANCE.clear();
      this.getLOGGER().info("Loaded {} authored vehicle audio profiles", resolved.size());
   }

   @JvmStatic
   @NotNull
   public static final VehicleAudioProfiles.Profile parse(@NotNull ResourceLocation id, @NotNull JsonObject merged) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(merged, "merged");
      return new VehicleAudioProfiles.Profile(
         id,
         INSTANCE.engine(INSTANCE.obj(merged, "engine")),
         INSTANCE.tracks(INSTANCE.obj(merged, "tracks")),
         INSTANCE.turret(INSTANCE.obj(merged, "turret")),
         INSTANCE.layer(INSTANCE.obj(merged, "boost"), 256.0F, 0.75F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "distant"), 1024.0F, 0.0F, 96.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "rotor"), 320.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "interior"), 16.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "afterburner"), 1024.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "airflow"), 192.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "flyby"), 48.0F, 0.0F, 0.0F),
         INSTANCE.layer(INSTANCE.obj(merged, "afterburnerBody"), 1024.0F, 0.0F, 0.0F)
      );
   }

   private final JsonObject obj(JsonObject $this$obj, String key) {
      JsonElement var10000 = $this$obj.get(key);
      if (var10000 != null) {
         JsonElement var3 = var10000;
         int $i$a$_takeIf_VehicleAudioProfiles$obj$1 = 0;
         var10000 = var3.isJsonObject() ? var3 : null;
         if (var10000 != null) {
            return var10000.getAsJsonObject();
         }
      }

      return null;
   }

   private final JsonObject flatten(ResourceLocation id, Map<ResourceLocation, JsonObject> raw, int depth) {
      JsonObject var10000 = (JsonObject)raw.get(id);
      if (var10000 == null) {
         return null;
      } else {
         JsonObject own;
         label57: {
            own = var10000;
            JsonElement var20 = own.get("extends");
            if (var20 != null) {
               String var21 = var20.getAsString();
               if (var21 != null) {
                  String p0 = var21;
                  int $i$a$_let_VehicleAudioProfiles$flatten$parentId$1 = 0;
                  var22 = ResourceLocation.tryParse(p0);
                  break label57;
               }
            }

            var22 = null;
         }

         ResourceLocation parentId = var22;
         if (parentId != null && depth <= 8) {
            var10000 = this.flatten(parentId, raw, depth + 1);
            if (var10000 == null) {
               return own;
            } else {
               JsonObject parent = var10000;
               JsonObject out = parent.deepCopy();

               for (Entry var18 : own.entrySet()) {
                  Intrinsics.checkNotNull(var18);
                  String key = (String)var18.getKey();
                  JsonElement value = (JsonElement)var18.getValue();
                  if (!Intrinsics.areEqual(key, "extends")) {
                     JsonElement base = out.get(key);
                     if (value.isJsonObject() && base != null && base.isJsonObject()) {
                        JsonObject section = base.getAsJsonObject().deepCopy();

                        for (Entry var15 : value.getAsJsonObject().entrySet()) {
                           Intrinsics.checkNotNull(var15);
                           String k = (String)var15.getKey();
                           JsonElement v = (JsonElement)var15.getValue();
                           section.add(k, v);
                        }

                        out.add(key, (JsonElement)section);
                     } else {
                        out.add(key, value);
                     }
                  }
               }

               return out;
            }
         } else {
            return own;
         }
      }
   }

   private final ResourceLocation sound(JsonObject $this$sound, String key) {
      JsonElement var10000 = $this$sound.get(key);
      if (var10000 != null) {
         JsonElement var3 = var10000;
         int $i$a$_takeIf_VehicleAudioProfiles$sound$1 = 0;
         var10000 = var3.isJsonPrimitive() ? var3 : null;
         if (var10000 != null) {
            String var9 = var10000.getAsString();
            if (var9 != null) {
               String p0 = var9;
               int $i$a$_let_VehicleAudioProfiles$sound$2 = 0;
               return ResourceLocation.tryParse(p0);
            }
         }
      }

      return null;
   }

   private final float readFloat(JsonObject $this$float, String key, float fallback) {
      JsonElement var10000 = $this$float.get(key);
      if (var10000 != null) {
         JsonElement var4 = var10000;
         int $i$a$_takeIf_VehicleAudioProfiles$float$1 = 0;
         var10000 = var4.isJsonPrimitive() ? var4 : null;
         if (var10000 != null) {
            return var10000.getAsFloat();
         }
      }

      return fallback;
   }

   private final float[] pair(JsonObject $this$pair, String key, float a, float b) {
      JsonElement var10000 = $this$pair.get(key);
      if (var10000 == null) {
         return new float[]{a, b};
      } else {
         JsonElement e = var10000;
         return e.isJsonArray() && e.getAsJsonArray().size() == 2
            ? new float[]{e.getAsJsonArray().get(0).getAsFloat(), e.getAsJsonArray().get(1).getAsFloat()}
            : new float[]{a, b};
      }
   }

   private final VehicleAudioProfiles.Engine engine(JsonObject o) {
      if (o == null) {
         return null;
      } else {
         ResourceLocation idle = this.sound(o, "idle");
         ResourceLocation drive = this.sound(o, "drive");
         return idle == null && drive == null
            ? null
            : new VehicleAudioProfiles.Engine(
               this.sound(o, "start"),
               idle,
               drive,
               this.sound(o, "stop"),
               RangesKt.coerceIn(this.readFloat(o, "startSeconds", 1.5F), 0.0F, 30.0F),
               RangesKt.coerceIn(this.readFloat(o, "range", 96.0F), 8.0F, 1024.0F),
               RangesKt.coerceIn(this.readFloat(o, "volume", 1.0F), 0.0F, 2.0F),
               RangesKt.coerceIn(this.readFloat(o, "interiorVolume", 0.8F), 0.0F, 2.0F),
               this.pair(o, "idlePitch", 1.0F, 1.1F),
               this.pair(o, "drivePitch", 0.9F, 1.3F),
               this.pair(o, "driveVolume", 0.15F, 1.0F),
               this.pair(o, "idleVolume", 1.0F, 1.0F),
               RangesKt.coerceIn(this.readFloat(o, "spoolUp", 0.0F), 0.0F, 30.0F),
               RangesKt.coerceIn(this.readFloat(o, "spoolDown", 0.0F), 0.0F, 30.0F)
            );
      }
   }

   private final VehicleAudioProfiles.Layer layer(JsonObject o, float range, float from, float near) {
      if (o == null) {
         return null;
      } else {
         ResourceLocation var10000 = this.sound(o, "loop");
         if (var10000 == null) {
            return null;
         } else {
            ResourceLocation loop = var10000;
            return new VehicleAudioProfiles.Layer(
               loop,
               RangesKt.coerceIn(this.readFloat(o, "range", range), 4.0F, 2048.0F),
               this.pair(o, "volume", 1.0F, 1.0F),
               this.pair(o, "pitch", 1.0F, 1.0F),
               RangesKt.coerceIn(this.readFloat(o, "from", from), 0.0F, 1.0F),
               RangesKt.coerceIn(this.readFloat(o, "near", near), 0.0F, 1024.0F),
               this.sound(o, "start"),
               RangesKt.coerceIn(this.readFloat(o, "fullSpeed", 0.0F), 0.0F, 64.0F),
               RangesKt.coerceIn(this.readFloat(o, "lead", 1.5F), 0.0F, 5.0F)
            );
         }
      }
   }

   private final VehicleAudioProfiles.Tracks tracks(JsonObject o) {
      if (o == null) {
         return null;
      } else {
         ResourceLocation var10000 = this.sound(o, "loop");
         if (var10000 == null) {
            return null;
         } else {
            ResourceLocation loop = var10000;
            return new VehicleAudioProfiles.Tracks(
               loop,
               RangesKt.coerceIn(this.readFloat(o, "range", 48.0F), 4.0F, 512.0F),
               RangesKt.coerceIn(this.readFloat(o, "volume", 0.8F), 0.0F, 2.0F),
               RangesKt.coerceIn(this.readFloat(o, "fullSpeed", 0.5F), 0.05F, 5.0F)
            );
         }
      }
   }

   private final VehicleAudioProfiles.Turret turret(JsonObject o) {
      if (o == null) {
         return null;
      } else {
         ResourceLocation var10000 = this.sound(o, "loop");
         if (var10000 == null) {
            return null;
         } else {
            ResourceLocation loop = var10000;
            return new VehicleAudioProfiles.Turret(
               loop,
               this.sound(o, "start"),
               this.sound(o, "stop"),
               RangesKt.coerceIn(this.readFloat(o, "range", 32.0F), 4.0F, 256.0F),
               RangesKt.coerceIn(this.readFloat(o, "volume", 0.7F), 0.0F, 2.0F),
               RangesKt.coerceIn(this.readFloat(o, "fullRate", 20.0F), 0.5F, 180.0F)
            );
         }
      }
   }

   @SubscribeEvent
   public final void register(@NotNull RegisterClientReloadListenersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerReloadListener((PreparableReloadListener)this);
   }

   private static final boolean prepare$lambda$0(ResourceLocation it) {
      String var10000 = it.getPath();
      Intrinsics.checkNotNullExpressionValue(var10000, "getPath(...)");
      return StringsKt.endsWith$default(var10000, ".json", false, 2, null);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object prepare(ResourceManager p0, ProfilerFiller p1) {
      return this.prepare(p0, p1);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void apply(Object p0, ResourceManager p1, ProfilerFiller p2) {
      this.apply((Map<ResourceLocation, JsonObject>)p0, p1, p2);
   }

      public static final class Engine {
      @Nullable
      private final ResourceLocation start;
      @Nullable
      private final ResourceLocation idle;
      @Nullable
      private final ResourceLocation drive;
      @Nullable
      private final ResourceLocation stop;
      private final float startSeconds;
      private final float range;
      private final float volume;
      private final float interiorVolume;
      @NotNull
      private final float[] idlePitch;
      @NotNull
      private final float[] drivePitch;
      @NotNull
      private final float[] driveVolume;
      @NotNull
      private final float[] idleVolume;
      private final float spoolUp;
      private final float spoolDown;

      public Engine(
         @Nullable ResourceLocation start,
         @Nullable ResourceLocation idle,
         @Nullable ResourceLocation drive,
         @Nullable ResourceLocation stop,
         float startSeconds,
         float range,
         float volume,
         float interiorVolume,
         @NotNull float[] idlePitch,
         @NotNull float[] drivePitch,
         @NotNull float[] driveVolume,
         @NotNull float[] idleVolume,
         float spoolUp,
         float spoolDown
      ) {
         Intrinsics.checkNotNullParameter(idlePitch, "idlePitch");
         Intrinsics.checkNotNullParameter(drivePitch, "drivePitch");
         Intrinsics.checkNotNullParameter(driveVolume, "driveVolume");
         Intrinsics.checkNotNullParameter(idleVolume, "idleVolume");
         super();
         this.start = start;
         this.idle = idle;
         this.drive = drive;
         this.stop = stop;
         this.startSeconds = startSeconds;
         this.range = range;
         this.volume = volume;
         this.interiorVolume = interiorVolume;
         this.idlePitch = idlePitch;
         this.drivePitch = drivePitch;
         this.driveVolume = driveVolume;
         this.idleVolume = idleVolume;
         this.spoolUp = spoolUp;
         this.spoolDown = spoolDown;
      }

      // $VF: synthetic method
      public Engine(
         ResourceLocation var1,
         ResourceLocation var2,
         ResourceLocation var3,
         ResourceLocation var4,
         float var5,
         float var6,
         float var7,
         float var8,
         float[] var9,
         float[] var10,
         float[] var11,
         float[] var12,
         float var13,
         float var14,
         int var15,
         DefaultConstructorMarker var16
      ) {
         if ((var15 & 2048) != 0) {
            float[] var17 = new float[]{1.0F, 1.0F};
            var12 = var17;
         }

         if ((var15 & 4096) != 0) {
            var13 = 0.0F;
         }

         if ((var15 & 8192) != 0) {
            var14 = 0.0F;
         }

         this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14);
      }

      @Nullable
      public final ResourceLocation getStart() {
         return this.start;
      }

      @Nullable
      public final ResourceLocation getIdle() {
         return this.idle;
      }

      @Nullable
      public final ResourceLocation getDrive() {
         return this.drive;
      }

      @Nullable
      public final ResourceLocation getStop() {
         return this.stop;
      }

      public final float getStartSeconds() {
         return this.startSeconds;
      }

      public final float getRange() {
         return this.range;
      }

      public final float getVolume() {
         return this.volume;
      }

      public final float getInteriorVolume() {
         return this.interiorVolume;
      }

      @NotNull
      public final float[] getIdlePitch() {
         return this.idlePitch;
      }

      @NotNull
      public final float[] getDrivePitch() {
         return this.drivePitch;
      }

      @NotNull
      public final float[] getDriveVolume() {
         return this.driveVolume;
      }

      @NotNull
      public final float[] getIdleVolume() {
         return this.idleVolume;
      }

      public final float getSpoolUp() {
         return this.spoolUp;
      }

      public final float getSpoolDown() {
         return this.spoolDown;
      }

      @Nullable
      public final ResourceLocation component1() {
         return this.start;
      }

      @Nullable
      public final ResourceLocation component2() {
         return this.idle;
      }

      @Nullable
      public final ResourceLocation component3() {
         return this.drive;
      }

      @Nullable
      public final ResourceLocation component4() {
         return this.stop;
      }

      public final float component5() {
         return this.startSeconds;
      }

      public final float component6() {
         return this.range;
      }

      public final float component7() {
         return this.volume;
      }

      public final float component8() {
         return this.interiorVolume;
      }

      @NotNull
      public final float[] component9() {
         return this.idlePitch;
      }

      @NotNull
      public final float[] component10() {
         return this.drivePitch;
      }

      @NotNull
      public final float[] component11() {
         return this.driveVolume;
      }

      @NotNull
      public final float[] component12() {
         return this.idleVolume;
      }

      public final float component13() {
         return this.spoolUp;
      }

      public final float component14() {
         return this.spoolDown;
      }

      @NotNull
      public final VehicleAudioProfiles.Engine copy(
         @Nullable ResourceLocation start,
         @Nullable ResourceLocation idle,
         @Nullable ResourceLocation drive,
         @Nullable ResourceLocation stop,
         float startSeconds,
         float range,
         float volume,
         float interiorVolume,
         @NotNull float[] idlePitch,
         @NotNull float[] drivePitch,
         @NotNull float[] driveVolume,
         @NotNull float[] idleVolume,
         float spoolUp,
         float spoolDown
      ) {
         Intrinsics.checkNotNullParameter(idlePitch, "idlePitch");
         Intrinsics.checkNotNullParameter(drivePitch, "drivePitch");
         Intrinsics.checkNotNullParameter(driveVolume, "driveVolume");
         Intrinsics.checkNotNullParameter(idleVolume, "idleVolume");
         return new VehicleAudioProfiles.Engine(
            start, idle, drive, stop, startSeconds, range, volume, interiorVolume, idlePitch, drivePitch, driveVolume, idleVolume, spoolUp, spoolDown
         );
      }

      // $VF: synthetic method
      public static VehicleAudioProfiles.Engine copy$default(
         VehicleAudioProfiles.Engine var0,
         ResourceLocation var1,
         ResourceLocation var2,
         ResourceLocation var3,
         ResourceLocation var4,
         float var5,
         float var6,
         float var7,
         float var8,
         float[] var9,
         float[] var10,
         float[] var11,
         float[] var12,
         float var13,
         float var14,
         int var15,
         Object var16
      ) {
         if ((var15 & 1) != 0) {
            var1 = var0.start;
         }

         if ((var15 & 2) != 0) {
            var2 = var0.idle;
         }

         if ((var15 & 4) != 0) {
            var3 = var0.drive;
         }

         if ((var15 & 8) != 0) {
            var4 = var0.stop;
         }

         if ((var15 & 16) != 0) {
            var5 = var0.startSeconds;
         }

         if ((var15 & 32) != 0) {
            var6 = var0.range;
         }

         if ((var15 & 64) != 0) {
            var7 = var0.volume;
         }

         if ((var15 & 128) != 0) {
            var8 = var0.interiorVolume;
         }

         if ((var15 & 256) != 0) {
            var9 = var0.idlePitch;
         }

         if ((var15 & 512) != 0) {
            var10 = var0.drivePitch;
         }

         if ((var15 & 1024) != 0) {
            var11 = var0.driveVolume;
         }

         if ((var15 & 2048) != 0) {
            var12 = var0.idleVolume;
         }

         if ((var15 & 4096) != 0) {
            var13 = var0.spoolUp;
         }

         if ((var15 & 8192) != 0) {
            var14 = var0.spoolDown;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14);
      }

      @NotNull
      @Override
      public String toString() {
         return "Engine(start="
            + this.start
            + ", idle="
            + this.idle
            + ", drive="
            + this.drive
            + ", stop="
            + this.stop
            + ", startSeconds="
            + this.startSeconds
            + ", range="
            + this.range
            + ", volume="
            + this.volume
            + ", interiorVolume="
            + this.interiorVolume
            + ", idlePitch="
            + Arrays.toString(this.idlePitch)
            + ", drivePitch="
            + Arrays.toString(this.drivePitch)
            + ", driveVolume="
            + Arrays.toString(this.driveVolume)
            + ", idleVolume="
            + Arrays.toString(this.idleVolume)
            + ", spoolUp="
            + this.spoolUp
            + ", spoolDown="
            + this.spoolDown
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.start == null ? 0 : this.start.hashCode();
         result = result * 31 + (this.idle == null ? 0 : this.idle.hashCode());
         result = result * 31 + (this.drive == null ? 0 : this.drive.hashCode());
         result = result * 31 + (this.stop == null ? 0 : this.stop.hashCode());
         result = result * 31 + Float.hashCode(this.startSeconds);
         result = result * 31 + Float.hashCode(this.range);
         result = result * 31 + Float.hashCode(this.volume);
         result = result * 31 + Float.hashCode(this.interiorVolume);
         result = result * 31 + Arrays.hashCode(this.idlePitch);
         result = result * 31 + Arrays.hashCode(this.drivePitch);
         result = result * 31 + Arrays.hashCode(this.driveVolume);
         result = result * 31 + Arrays.hashCode(this.idleVolume);
         result = result * 31 + Float.hashCode(this.spoolUp);
         return result * 31 + Float.hashCode(this.spoolDown);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAudioProfiles.Engine var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.start, var2.start)) {
            return false;
         } else if (!Intrinsics.areEqual(this.idle, var2.idle)) {
            return false;
         } else if (!Intrinsics.areEqual(this.drive, var2.drive)) {
            return false;
         } else if (!Intrinsics.areEqual(this.stop, var2.stop)) {
            return false;
         } else if (Float.compare(this.startSeconds, var2.startSeconds) != 0) {
            return false;
         } else if (Float.compare(this.range, var2.range) != 0) {
            return false;
         } else if (Float.compare(this.volume, var2.volume) != 0) {
            return false;
         } else if (Float.compare(this.interiorVolume, var2.interiorVolume) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.idlePitch, var2.idlePitch)) {
            return false;
         } else if (!Intrinsics.areEqual(this.drivePitch, var2.drivePitch)) {
            return false;
         } else if (!Intrinsics.areEqual(this.driveVolume, var2.driveVolume)) {
            return false;
         } else if (!Intrinsics.areEqual(this.idleVolume, var2.idleVolume)) {
            return false;
         } else {
            return Float.compare(this.spoolUp, var2.spoolUp) != 0 ? false : Float.compare(this.spoolDown, var2.spoolDown) == 0;
         }
      }
   }

      public static final class Layer {
      @NotNull
      private final ResourceLocation loop;
      private final float range;
      @NotNull
      private final float[] volume;
      @NotNull
      private final float[] pitch;
      private final float from;
      private final float near;
      @Nullable
      private final ResourceLocation start;
      private final float fullSpeed;
      private final float lead;

      public Layer(
         @NotNull ResourceLocation loop,
         float range,
         @NotNull float[] volume,
         @NotNull float[] pitch,
         float from,
         float near,
         @Nullable ResourceLocation start,
         float fullSpeed,
         float lead
      ) {
         Intrinsics.checkNotNullParameter(loop, "loop");
         Intrinsics.checkNotNullParameter(volume, "volume");
         Intrinsics.checkNotNullParameter(pitch, "pitch");
         super();
         this.loop = loop;
         this.range = range;
         this.volume = volume;
         this.pitch = pitch;
         this.from = from;
         this.near = near;
         this.start = start;
         this.fullSpeed = fullSpeed;
         this.lead = lead;
      }

      // $VF: synthetic method
      public Layer(
         ResourceLocation var1,
         float var2,
         float[] var3,
         float[] var4,
         float var5,
         float var6,
         ResourceLocation var7,
         float var8,
         float var9,
         int var10,
         DefaultConstructorMarker var11
      ) {
         if ((var10 & 64) != 0) {
            var7 = null;
         }

         if ((var10 & 128) != 0) {
            var8 = 0.0F;
         }

         if ((var10 & 256) != 0) {
            var9 = 0.0F;
         }

         this(var1, var2, var3, var4, var5, var6, var7, var8, var9);
      }

      @NotNull
      public final ResourceLocation getLoop() {
         return this.loop;
      }

      public final float getRange() {
         return this.range;
      }

      @NotNull
      public final float[] getVolume() {
         return this.volume;
      }

      @NotNull
      public final float[] getPitch() {
         return this.pitch;
      }

      public final float getFrom() {
         return this.from;
      }

      public final float getNear() {
         return this.near;
      }

      @Nullable
      public final ResourceLocation getStart() {
         return this.start;
      }

      public final float getFullSpeed() {
         return this.fullSpeed;
      }

      public final float getLead() {
         return this.lead;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.loop;
      }

      public final float component2() {
         return this.range;
      }

      @NotNull
      public final float[] component3() {
         return this.volume;
      }

      @NotNull
      public final float[] component4() {
         return this.pitch;
      }

      public final float component5() {
         return this.from;
      }

      public final float component6() {
         return this.near;
      }

      @Nullable
      public final ResourceLocation component7() {
         return this.start;
      }

      public final float component8() {
         return this.fullSpeed;
      }

      public final float component9() {
         return this.lead;
      }

      @NotNull
      public final VehicleAudioProfiles.Layer copy(
         @NotNull ResourceLocation loop,
         float range,
         @NotNull float[] volume,
         @NotNull float[] pitch,
         float from,
         float near,
         @Nullable ResourceLocation start,
         float fullSpeed,
         float lead
      ) {
         Intrinsics.checkNotNullParameter(loop, "loop");
         Intrinsics.checkNotNullParameter(volume, "volume");
         Intrinsics.checkNotNullParameter(pitch, "pitch");
         return new VehicleAudioProfiles.Layer(loop, range, volume, pitch, from, near, start, fullSpeed, lead);
      }

      // $VF: synthetic method
      public static VehicleAudioProfiles.Layer copy$default(
         VehicleAudioProfiles.Layer var0,
         ResourceLocation var1,
         float var2,
         float[] var3,
         float[] var4,
         float var5,
         float var6,
         ResourceLocation var7,
         float var8,
         float var9,
         int var10,
         Object var11
      ) {
         if ((var10 & 1) != 0) {
            var1 = var0.loop;
         }

         if ((var10 & 2) != 0) {
            var2 = var0.range;
         }

         if ((var10 & 4) != 0) {
            var3 = var0.volume;
         }

         if ((var10 & 8) != 0) {
            var4 = var0.pitch;
         }

         if ((var10 & 16) != 0) {
            var5 = var0.from;
         }

         if ((var10 & 32) != 0) {
            var6 = var0.near;
         }

         if ((var10 & 64) != 0) {
            var7 = var0.start;
         }

         if ((var10 & 128) != 0) {
            var8 = var0.fullSpeed;
         }

         if ((var10 & 256) != 0) {
            var9 = var0.lead;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9);
      }

      @NotNull
      @Override
      public String toString() {
         return "Layer(loop="
            + this.loop
            + ", range="
            + this.range
            + ", volume="
            + Arrays.toString(this.volume)
            + ", pitch="
            + Arrays.toString(this.pitch)
            + ", from="
            + this.from
            + ", near="
            + this.near
            + ", start="
            + this.start
            + ", fullSpeed="
            + this.fullSpeed
            + ", lead="
            + this.lead
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.loop.hashCode();
         result = result * 31 + Float.hashCode(this.range);
         result = result * 31 + Arrays.hashCode(this.volume);
         result = result * 31 + Arrays.hashCode(this.pitch);
         result = result * 31 + Float.hashCode(this.from);
         result = result * 31 + Float.hashCode(this.near);
         result = result * 31 + (this.start == null ? 0 : this.start.hashCode());
         result = result * 31 + Float.hashCode(this.fullSpeed);
         return result * 31 + Float.hashCode(this.lead);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAudioProfiles.Layer var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.loop, var2.loop)) {
            return false;
         } else if (Float.compare(this.range, var2.range) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.volume, var2.volume)) {
            return false;
         } else if (!Intrinsics.areEqual(this.pitch, var2.pitch)) {
            return false;
         } else if (Float.compare(this.from, var2.from) != 0) {
            return false;
         } else if (Float.compare(this.near, var2.near) != 0) {
            return false;
         } else if (!Intrinsics.areEqual(this.start, var2.start)) {
            return false;
         } else {
            return Float.compare(this.fullSpeed, var2.fullSpeed) != 0 ? false : Float.compare(this.lead, var2.lead) == 0;
         }
      }
   }

      public static final class Profile {
      @NotNull
      private final ResourceLocation id;
      @Nullable
      private final VehicleAudioProfiles.Engine engine;
      @Nullable
      private final VehicleAudioProfiles.Tracks tracks;
      @Nullable
      private final VehicleAudioProfiles.Turret turret;
      @Nullable
      private final VehicleAudioProfiles.Layer boost;
      @Nullable
      private final VehicleAudioProfiles.Layer distant;
      @Nullable
      private final VehicleAudioProfiles.Layer rotor;
      @Nullable
      private final VehicleAudioProfiles.Layer interior;
      @Nullable
      private final VehicleAudioProfiles.Layer afterburner;
      @Nullable
      private final VehicleAudioProfiles.Layer airflow;
      @Nullable
      private final VehicleAudioProfiles.Layer flyby;
      @Nullable
      private final VehicleAudioProfiles.Layer afterburnerBody;

      public Profile(
         @NotNull ResourceLocation id,
         @Nullable VehicleAudioProfiles.Engine engine,
         @Nullable VehicleAudioProfiles.Tracks tracks,
         @Nullable VehicleAudioProfiles.Turret turret,
         @Nullable VehicleAudioProfiles.Layer boost,
         @Nullable VehicleAudioProfiles.Layer distant,
         @Nullable VehicleAudioProfiles.Layer rotor,
         @Nullable VehicleAudioProfiles.Layer interior,
         @Nullable VehicleAudioProfiles.Layer afterburner,
         @Nullable VehicleAudioProfiles.Layer airflow,
         @Nullable VehicleAudioProfiles.Layer flyby,
         @Nullable VehicleAudioProfiles.Layer afterburnerBody
      ) {
         Intrinsics.checkNotNullParameter(id, "id");
         super();
         this.id = id;
         this.engine = engine;
         this.tracks = tracks;
         this.turret = turret;
         this.boost = boost;
         this.distant = distant;
         this.rotor = rotor;
         this.interior = interior;
         this.afterburner = afterburner;
         this.airflow = airflow;
         this.flyby = flyby;
         this.afterburnerBody = afterburnerBody;
      }

      // $VF: synthetic method
      public Profile(
         ResourceLocation var1,
         VehicleAudioProfiles.Engine var2,
         VehicleAudioProfiles.Tracks var3,
         VehicleAudioProfiles.Turret var4,
         VehicleAudioProfiles.Layer var5,
         VehicleAudioProfiles.Layer var6,
         VehicleAudioProfiles.Layer var7,
         VehicleAudioProfiles.Layer var8,
         VehicleAudioProfiles.Layer var9,
         VehicleAudioProfiles.Layer var10,
         VehicleAudioProfiles.Layer var11,
         VehicleAudioProfiles.Layer var12,
         int var13,
         DefaultConstructorMarker var14
      ) {
         if ((var13 & 16) != 0) {
            var5 = null;
         }

         if ((var13 & 32) != 0) {
            var6 = null;
         }

         if ((var13 & 64) != 0) {
            var7 = null;
         }

         if ((var13 & 128) != 0) {
            var8 = null;
         }

         if ((var13 & 256) != 0) {
            var9 = null;
         }

         if ((var13 & 512) != 0) {
            var10 = null;
         }

         if ((var13 & 1024) != 0) {
            var11 = null;
         }

         if ((var13 & 2048) != 0) {
            var12 = null;
         }

         this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12);
      }

      @NotNull
      public final ResourceLocation getId() {
         return this.id;
      }

      @Nullable
      public final VehicleAudioProfiles.Engine getEngine() {
         return this.engine;
      }

      @Nullable
      public final VehicleAudioProfiles.Tracks getTracks() {
         return this.tracks;
      }

      @Nullable
      public final VehicleAudioProfiles.Turret getTurret() {
         return this.turret;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer getBoost() {
         return this.boost;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer getDistant() {
         return this.distant;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer getRotor() {
         return this.rotor;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer getInterior() {
         return this.interior;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer getAfterburner() {
         return this.afterburner;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer getAirflow() {
         return this.airflow;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer getFlyby() {
         return this.flyby;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer getAfterburnerBody() {
         return this.afterburnerBody;
      }

      public final float getReach() {
         float var10000 = this.engine != null ? this.engine.getRange() : 0.0F;
         float[] var1 = new float[]{
            this.tracks != null ? this.tracks.getRange() : 0.0F,
            this.turret != null ? this.turret.getRange() : 0.0F,
            this.boost != null ? this.boost.getRange() : 0.0F,
            this.distant != null ? this.distant.getRange() : 0.0F,
            this.rotor != null ? this.rotor.getRange() : 0.0F,
            this.afterburner != null ? this.afterburner.getRange() : 0.0F,
            this.airflow != null ? this.airflow.getRange() : 0.0F
         };
         return ComparisonsKt.maxOf(var10000, var1);
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.id;
      }

      @Nullable
      public final VehicleAudioProfiles.Engine component2() {
         return this.engine;
      }

      @Nullable
      public final VehicleAudioProfiles.Tracks component3() {
         return this.tracks;
      }

      @Nullable
      public final VehicleAudioProfiles.Turret component4() {
         return this.turret;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer component5() {
         return this.boost;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer component6() {
         return this.distant;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer component7() {
         return this.rotor;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer component8() {
         return this.interior;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer component9() {
         return this.afterburner;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer component10() {
         return this.airflow;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer component11() {
         return this.flyby;
      }

      @Nullable
      public final VehicleAudioProfiles.Layer component12() {
         return this.afterburnerBody;
      }

      @NotNull
      public final VehicleAudioProfiles.Profile copy(
         @NotNull ResourceLocation id,
         @Nullable VehicleAudioProfiles.Engine engine,
         @Nullable VehicleAudioProfiles.Tracks tracks,
         @Nullable VehicleAudioProfiles.Turret turret,
         @Nullable VehicleAudioProfiles.Layer boost,
         @Nullable VehicleAudioProfiles.Layer distant,
         @Nullable VehicleAudioProfiles.Layer rotor,
         @Nullable VehicleAudioProfiles.Layer interior,
         @Nullable VehicleAudioProfiles.Layer afterburner,
         @Nullable VehicleAudioProfiles.Layer airflow,
         @Nullable VehicleAudioProfiles.Layer flyby,
         @Nullable VehicleAudioProfiles.Layer afterburnerBody
      ) {
         Intrinsics.checkNotNullParameter(id, "id");
         return new VehicleAudioProfiles.Profile(id, engine, tracks, turret, boost, distant, rotor, interior, afterburner, airflow, flyby, afterburnerBody);
      }

      // $VF: synthetic method
      public static VehicleAudioProfiles.Profile copy$default(
         VehicleAudioProfiles.Profile var0,
         ResourceLocation var1,
         VehicleAudioProfiles.Engine var2,
         VehicleAudioProfiles.Tracks var3,
         VehicleAudioProfiles.Turret var4,
         VehicleAudioProfiles.Layer var5,
         VehicleAudioProfiles.Layer var6,
         VehicleAudioProfiles.Layer var7,
         VehicleAudioProfiles.Layer var8,
         VehicleAudioProfiles.Layer var9,
         VehicleAudioProfiles.Layer var10,
         VehicleAudioProfiles.Layer var11,
         VehicleAudioProfiles.Layer var12,
         int var13,
         Object var14
      ) {
         if ((var13 & 1) != 0) {
            var1 = var0.id;
         }

         if ((var13 & 2) != 0) {
            var2 = var0.engine;
         }

         if ((var13 & 4) != 0) {
            var3 = var0.tracks;
         }

         if ((var13 & 8) != 0) {
            var4 = var0.turret;
         }

         if ((var13 & 16) != 0) {
            var5 = var0.boost;
         }

         if ((var13 & 32) != 0) {
            var6 = var0.distant;
         }

         if ((var13 & 64) != 0) {
            var7 = var0.rotor;
         }

         if ((var13 & 128) != 0) {
            var8 = var0.interior;
         }

         if ((var13 & 256) != 0) {
            var9 = var0.afterburner;
         }

         if ((var13 & 512) != 0) {
            var10 = var0.airflow;
         }

         if ((var13 & 1024) != 0) {
            var11 = var0.flyby;
         }

         if ((var13 & 2048) != 0) {
            var12 = var0.afterburnerBody;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12);
      }

      @NotNull
      @Override
      public String toString() {
         return "Profile(id="
            + this.id
            + ", engine="
            + this.engine
            + ", tracks="
            + this.tracks
            + ", turret="
            + this.turret
            + ", boost="
            + this.boost
            + ", distant="
            + this.distant
            + ", rotor="
            + this.rotor
            + ", interior="
            + this.interior
            + ", afterburner="
            + this.afterburner
            + ", airflow="
            + this.airflow
            + ", flyby="
            + this.flyby
            + ", afterburnerBody="
            + this.afterburnerBody
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.id.hashCode();
         result = result * 31 + (this.engine == null ? 0 : this.engine.hashCode());
         result = result * 31 + (this.tracks == null ? 0 : this.tracks.hashCode());
         result = result * 31 + (this.turret == null ? 0 : this.turret.hashCode());
         result = result * 31 + (this.boost == null ? 0 : this.boost.hashCode());
         result = result * 31 + (this.distant == null ? 0 : this.distant.hashCode());
         result = result * 31 + (this.rotor == null ? 0 : this.rotor.hashCode());
         result = result * 31 + (this.interior == null ? 0 : this.interior.hashCode());
         result = result * 31 + (this.afterburner == null ? 0 : this.afterburner.hashCode());
         result = result * 31 + (this.airflow == null ? 0 : this.airflow.hashCode());
         result = result * 31 + (this.flyby == null ? 0 : this.flyby.hashCode());
         return result * 31 + (this.afterburnerBody == null ? 0 : this.afterburnerBody.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAudioProfiles.Profile var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.id, var2.id)) {
            return false;
         } else if (!Intrinsics.areEqual(this.engine, var2.engine)) {
            return false;
         } else if (!Intrinsics.areEqual(this.tracks, var2.tracks)) {
            return false;
         } else if (!Intrinsics.areEqual(this.turret, var2.turret)) {
            return false;
         } else if (!Intrinsics.areEqual(this.boost, var2.boost)) {
            return false;
         } else if (!Intrinsics.areEqual(this.distant, var2.distant)) {
            return false;
         } else if (!Intrinsics.areEqual(this.rotor, var2.rotor)) {
            return false;
         } else if (!Intrinsics.areEqual(this.interior, var2.interior)) {
            return false;
         } else if (!Intrinsics.areEqual(this.afterburner, var2.afterburner)) {
            return false;
         } else if (!Intrinsics.areEqual(this.airflow, var2.airflow)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.flyby, var2.flyby) ? false : Intrinsics.areEqual(this.afterburnerBody, var2.afterburnerBody);
         }
      }
   }

      public static final class Tracks {
      @NotNull
      private final ResourceLocation loop;
      private final float range;
      private final float volume;
      private final float fullSpeed;

      public Tracks(@NotNull ResourceLocation loop, float range, float volume, float fullSpeed) {
         Intrinsics.checkNotNullParameter(loop, "loop");
         super();
         this.loop = loop;
         this.range = range;
         this.volume = volume;
         this.fullSpeed = fullSpeed;
      }

      @NotNull
      public final ResourceLocation getLoop() {
         return this.loop;
      }

      public final float getRange() {
         return this.range;
      }

      public final float getVolume() {
         return this.volume;
      }

      public final float getFullSpeed() {
         return this.fullSpeed;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.loop;
      }

      public final float component2() {
         return this.range;
      }

      public final float component3() {
         return this.volume;
      }

      public final float component4() {
         return this.fullSpeed;
      }

      @NotNull
      public final VehicleAudioProfiles.Tracks copy(@NotNull ResourceLocation loop, float range, float volume, float fullSpeed) {
         Intrinsics.checkNotNullParameter(loop, "loop");
         return new VehicleAudioProfiles.Tracks(loop, range, volume, fullSpeed);
      }

      // $VF: synthetic method
      public static VehicleAudioProfiles.Tracks copy$default(
         VehicleAudioProfiles.Tracks var0, ResourceLocation var1, float var2, float var3, float var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.loop;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.range;
         }

         if ((var5 & 4) != 0) {
            var3 = var0.volume;
         }

         if ((var5 & 8) != 0) {
            var4 = var0.fullSpeed;
         }

         return var0.copy(var1, var2, var3, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Tracks(loop=" + this.loop + ", range=" + this.range + ", volume=" + this.volume + ", fullSpeed=" + this.fullSpeed + ")";
      }

      @Override
      public int hashCode() {
         int result = this.loop.hashCode();
         result = result * 31 + Float.hashCode(this.range);
         result = result * 31 + Float.hashCode(this.volume);
         return result * 31 + Float.hashCode(this.fullSpeed);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAudioProfiles.Tracks var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.loop, var2.loop)) {
            return false;
         } else if (Float.compare(this.range, var2.range) != 0) {
            return false;
         } else {
            return Float.compare(this.volume, var2.volume) != 0 ? false : Float.compare(this.fullSpeed, var2.fullSpeed) == 0;
         }
      }
   }

      public static final class Turret {
      @NotNull
      private final ResourceLocation loop;
      @Nullable
      private final ResourceLocation start;
      @Nullable
      private final ResourceLocation stop;
      private final float range;
      private final float volume;
      private final float fullRate;

      public Turret(
         @NotNull ResourceLocation loop, @Nullable ResourceLocation start, @Nullable ResourceLocation stop, float range, float volume, float fullRate
      ) {
         Intrinsics.checkNotNullParameter(loop, "loop");
         super();
         this.loop = loop;
         this.start = start;
         this.stop = stop;
         this.range = range;
         this.volume = volume;
         this.fullRate = fullRate;
      }

      @NotNull
      public final ResourceLocation getLoop() {
         return this.loop;
      }

      @Nullable
      public final ResourceLocation getStart() {
         return this.start;
      }

      @Nullable
      public final ResourceLocation getStop() {
         return this.stop;
      }

      public final float getRange() {
         return this.range;
      }

      public final float getVolume() {
         return this.volume;
      }

      public final float getFullRate() {
         return this.fullRate;
      }

      @NotNull
      public final ResourceLocation component1() {
         return this.loop;
      }

      @Nullable
      public final ResourceLocation component2() {
         return this.start;
      }

      @Nullable
      public final ResourceLocation component3() {
         return this.stop;
      }

      public final float component4() {
         return this.range;
      }

      public final float component5() {
         return this.volume;
      }

      public final float component6() {
         return this.fullRate;
      }

      @NotNull
      public final VehicleAudioProfiles.Turret copy(
         @NotNull ResourceLocation loop, @Nullable ResourceLocation start, @Nullable ResourceLocation stop, float range, float volume, float fullRate
      ) {
         Intrinsics.checkNotNullParameter(loop, "loop");
         return new VehicleAudioProfiles.Turret(loop, start, stop, range, volume, fullRate);
      }

      // $VF: synthetic method
      public static VehicleAudioProfiles.Turret copy$default(
         VehicleAudioProfiles.Turret var0,
         ResourceLocation var1,
         ResourceLocation var2,
         ResourceLocation var3,
         float var4,
         float var5,
         float var6,
         int var7,
         Object var8
      ) {
         if ((var7 & 1) != 0) {
            var1 = var0.loop;
         }

         if ((var7 & 2) != 0) {
            var2 = var0.start;
         }

         if ((var7 & 4) != 0) {
            var3 = var0.stop;
         }

         if ((var7 & 8) != 0) {
            var4 = var0.range;
         }

         if ((var7 & 16) != 0) {
            var5 = var0.volume;
         }

         if ((var7 & 32) != 0) {
            var6 = var0.fullRate;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6);
      }

      @NotNull
      @Override
      public String toString() {
         return "Turret(loop="
            + this.loop
            + ", start="
            + this.start
            + ", stop="
            + this.stop
            + ", range="
            + this.range
            + ", volume="
            + this.volume
            + ", fullRate="
            + this.fullRate
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.loop.hashCode();
         result = result * 31 + (this.start == null ? 0 : this.start.hashCode());
         result = result * 31 + (this.stop == null ? 0 : this.stop.hashCode());
         result = result * 31 + Float.hashCode(this.range);
         result = result * 31 + Float.hashCode(this.volume);
         return result * 31 + Float.hashCode(this.fullRate);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleAudioProfiles.Turret var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.loop, var2.loop)) {
            return false;
         } else if (!Intrinsics.areEqual(this.start, var2.start)) {
            return false;
         } else if (!Intrinsics.areEqual(this.stop, var2.stop)) {
            return false;
         } else if (Float.compare(this.range, var2.range) != 0) {
            return false;
         } else {
            return Float.compare(this.volume, var2.volume) != 0 ? false : Float.compare(this.fullRate, var2.fullRate) == 0;
         }
      }
   }
}
