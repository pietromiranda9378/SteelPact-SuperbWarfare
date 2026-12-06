package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory;
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class VehicleSettings {
   @NotNull
   public static final VehicleSettings INSTANCE = new VehicleSettings();
   @NotNull
   public static final String FILE_NAME = "berts_vehicle_pack_vehicle_settings.json";
   @JvmField
   @NotNull
   public static final List<VehicleSettings.ObsoleteFile> OBSOLETE_FILES;
   @JvmField
   @NotNull
   public static final VehicleSettings.ObsoleteFile OBSOLETE_SETTINGS_FORMAT = new VehicleSettings.ObsoleteFile(
      "berts_vehicle_pack_vehicle_settings.json",
      "Vehicle Settings R1-R3 file (it held controls)",
      "Vehicle Settings R1-R3 format (version 1) with per-category controls. Vehicle controls are key binds in Options > Controls again; this file is not read."
   );
   @NotNull
   private static VehicleSettings.Status status = VehicleSettings.Status.NotLoaded.INSTANCE;
   @Nullable
   private static String saveFailure;
   private static int revision;
   private static boolean levelsDirty;
   @Nullable
   private static Object announcedLevel;

   private VehicleSettings() {
   }

   @NotNull
   public final VehicleSettings.Status getStatus() {
      return status;
   }

   @Nullable
   public final String getSaveFailure() {
      return saveFailure;
   }

   public final int getRevision() {
      return revision;
   }

   private final Path getConfigDir() {
      Path var10000 = FMLPaths.CONFIGDIR.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return var10000;
   }

   private final Path getFile() {
      Path var10000 = this.getConfigDir().resolve("berts_vehicle_pack_vehicle_settings.json");
      Intrinsics.checkNotNullExpressionValue(var10000, "resolve(...)");
      return var10000;
   }

   public final void initialize() {
      if (status == VehicleSettings.Status.NotLoaded.INSTANCE) {
         this.load();
      }
   }

   private final void load() {
      VehicleSettings.Status obsolete;
      try {
         List obsoletex = this.obsoleteFiles$superbwarfare(this.getConfigDir());
         VehicleSettings.Status var8;
         if (obsoletex.isEmpty()) {
            if (Files.exists(this.getFile())) {
               var8 = new VehicleSettings.Status.Ready(VehicleSettingsStore.Companion.load(this.getFile()));
            } else {
               VehicleSettingsStore store = VehicleSettingsStore.Companion.create();
               Mod.LOGGER.info("Vehicle Settings: created {} with every level at 100 %", this.getFile());
               this.save(store);
               var8 = new VehicleSettings.Status.Ready(store);
            }
         } else {
            for (VehicleSettings.ObsoleteFile old : (java.lang.Iterable<VehicleSettings.ObsoleteFile>)(obsoletex)) {
               Mod.LOGGER
                  .error(
                     "Vehicle Settings: found the old file config/{}: {} Vehicle sound levels are NOT applied until it is discarded in Options > Vehicle Settings.",
                     old.getName(),
                     old.getProblem()
                  );
            }

            var8 = new VehicleSettings.Status.Obsolete(obsoletex);
         }

         obsolete = var8;
      } catch (Exception var4) {
         Mod.LOGGER.error("Vehicle Settings: could not read {}; vehicle sound levels are NOT applied", this.getFile(), var4);
         VehicleSettings.Status.ReadError var10000;
         String var10002 = var4.getMessage();
         if (var10002 == null) {
            var10002 = var4.getClass().getSimpleName();
         }

         var10000 = new VehicleSettings.Status.ReadError("Could not read berts_vehicle_pack_vehicle_settings.json: " + var10002);
         obsolete = var10000;
      }

      status = obsolete;
      int var6 = revision++;
      announcedLevel = null;
      this.pushLevels();
   }

   @NotNull
   public final List<VehicleSettings.ObsoleteFile> obsoleteFiles$superbwarfare(@NotNull Path directory) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Iterable $this$filter$iv = OBSOLETE_FILES;
      int $i$f$filter = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$filterTo = 0;

      for (Object element$iv$iv : $this$filter$iv) {
         VehicleSettings.ObsoleteFile it = (VehicleSettings.ObsoleteFile)element$iv$iv;
         int $i$a$_filter_VehicleSettings$obsoleteFiles$found$1 = 0;
         if (Files.exists(directory.resolve(it.getName()))) {
            destination$iv$iv.add(element$iv$iv);
         }
      }

      List found = CollectionsKt.toMutableList((Collection & List)destination$iv$iv);
      Path settings = directory.resolve("berts_vehicle_pack_vehicle_settings.json");
      if (Files.exists(settings)) {
         VehicleSettingsStore.Companion var10000 = VehicleSettingsStore.Companion;
         Intrinsics.checkNotNull(settings);
         Integer var14 = var10000.formatVersion(settings);
         byte var13 = 1;
         if (var14 != null && var14 == var13) {
            found.add(OBSOLETE_SETTINGS_FORMAT);
         }
      }

      return found;
   }

   public final void retry() {
      this.load();
   }

   public final void discardObsoleteFiles() {
      VehicleSettings.Status $this$map$iv = status;
      VehicleSettings.Status.Obsolete var10000 = $this$map$iv instanceof VehicleSettings.Status.Obsolete ? (VehicleSettings.Status.Obsolete)$this$map$iv : null;
      if (($this$map$iv instanceof VehicleSettings.Status.Obsolete ? (VehicleSettings.Status.Obsolete)$this$map$iv : null) != null) {
         VehicleSettings.Status.Obsolete current = var10000;

         try {
            this.discard$superbwarfare(this.getConfigDir(), current.getFiles());
         } catch (Exception var15) {
            String var17 = var15.getMessage();
            if (var17 == null) {
               var17 = var15.getClass().getSimpleName();
            }

            saveFailure = "Could not discard an old file: " + var17;
            Logger var18 = Mod.LOGGER;
            Iterable var16 = current.getFiles();
            String var13 = "Vehicle Settings: could not discard old files {}";
            Logger var12 = var18;
            int $i$f$map = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(var16, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : var16) {
               VehicleSettings.ObsoleteFile it = (VehicleSettings.ObsoleteFile)item$iv$iv;
               int $i$a$_map_VehicleSettings$discardObsoleteFiles$1 = 0;
               destination$iv$iv.add(it.getName());
            }

            List var14 = (List)destination$iv$iv;
            var12.error(var13, var14, var15);
            return;
         }

         saveFailure = null;
         this.load();
      }
   }

   public final void discard$superbwarfare(@NotNull Path directory, @NotNull List<VehicleSettings.ObsoleteFile> files) {
      Intrinsics.checkNotNullParameter(directory, "directory");
      Intrinsics.checkNotNullParameter(files, "files");

      for (VehicleSettings.ObsoleteFile old : files) {
         Path path = directory.resolve(old.getName());
         Path var10001 = path.resolveSibling(old.getName() + ".discarded");
         CopyOption[] var6 = new CopyOption[]{StandardCopyOption.REPLACE_EXISTING};
         try {
            Files.move(path, var10001, var6);
         } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
         }
         Mod.LOGGER.warn("Vehicle Settings: discarded old config/{} (renamed to {}.discarded)", old.getName(), old.getName());
      }
   }

   private final void save(VehicleSettingsStore store) {
      try {
         store.save(this.getFile());
         saveFailure = null;
      } catch (Exception var3) {
         saveFailure = "Could not save berts_vehicle_pack_vehicle_settings.json. Your changes are active for this session only.";
         Mod.LOGGER.error("Vehicle Settings: could not save {}", this.getFile(), var3);
      }
   }

   private final VehicleSettingsStore store() {
      VehicleSettings.Status var1 = status;
      VehicleSettings.Status.Ready var10000 = var1 instanceof VehicleSettings.Status.Ready ? (VehicleSettings.Status.Ready)var1 : null;
      if ((var1 instanceof VehicleSettings.Status.Ready ? (VehicleSettings.Status.Ready)var1 : null) != null) {
         VehicleSettingsStore var2 = var10000.getStore();
         if (var2 != null) {
            return var2;
         }
      }

      throw new IllegalStateException("Vehicle Settings are not loaded: " + status);
   }

   public final float engineVolume(@NotNull VehicleSettingsCategory category) {
      Intrinsics.checkNotNullParameter(category, "category");
      return this.store().engineVolume(category);
   }

   public final float firingVolume(@NotNull VehicleSettingsCategory category) {
      Intrinsics.checkNotNullParameter(category, "category");
      return this.store().firingVolume(category);
   }

   public final float aircraftEffectsVolume() {
      return this.store().getAircraftEffectsVolume();
   }

   public final void setEngineVolume(@NotNull VehicleSettingsCategory category, float value) {
      Intrinsics.checkNotNullParameter(category, "category");
      this.store().setEngineVolume(category, value);
      levelsDirty = true;
      this.pushLevels();
   }

   public final void setFiringVolume(@NotNull VehicleSettingsCategory category, float value) {
      Intrinsics.checkNotNullParameter(category, "category");
      this.store().setFiringVolume(category, value);
      levelsDirty = true;
      this.pushLevels();
   }

   public final void setAircraftEffectsVolume(float value) {
      this.store().setAircraftEffectsVolume(value);
      levelsDirty = true;
      this.pushLevels();
   }

   public final void saveLevelsIfChanged() {
      if (levelsDirty) {
         levelsDirty = false;
         VehicleSettings.Status var1 = status;
         VehicleSettings.Status.Ready var10000 = var1 instanceof VehicleSettings.Status.Ready ? (VehicleSettings.Status.Ready)var1 : null;
         if ((var1 instanceof VehicleSettings.Status.Ready ? (VehicleSettings.Status.Ready)var1 : null) != null) {
            VehicleSettingsStore var4 = var10000.getStore();
            if (var4 != null) {
               VehicleSettingsStore p0 = var4;
               int $i$a$_let_VehicleSettings$saveLevelsIfChanged$1 = 0;
               this.save(p0);
            }
         }
      }
   }

   private final void pushLevels() {
      int store = 0;
      int var3 = VehicleAudioMix.Category.getEntries().size();

      float[] category;
      for (category = new float[var3]; store < var3; store++) {
         category[store] = 1.0F;
      }

      float[] values = category;
      VehicleSettings.Status var8 = status;
      VehicleSettingsStore storex = (var8 instanceof VehicleSettings.Status.Ready ? (VehicleSettings.Status.Ready)var8 : null) != null
         ? (var8 instanceof VehicleSettings.Status.Ready ? (VehicleSettings.Status.Ready)var8 : null).getStore()
         : null;
      if (storex != null) {
         for (VehicleSettingsCategory categoryx : VehicleSettingsCategory.getEntries()) {
            values[VehicleAudioMix.engine(categoryx).ordinal()] = storex.engineVolume(categoryx);
            values[VehicleAudioMix.firing(categoryx).ordinal()] = storex.firingVolume(categoryx);
         }

         values[VehicleAudioMix.Category.AIRCRAFT_EFFECTS.ordinal()] = storex.getAircraftEffectsVolume();
      }

      VehicleAudioMix.applyLevels(values);
   }

   private final void announceStatus() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         LocalPlayer player = mc.player;
         if (mc.level != null) {
            ClientLevel level = mc.level;
            if (level != announcedLevel) {
               VehicleSettings.Status current = status;
               String var10000;
               if (current instanceof VehicleSettings.Status.Obsolete) {
                  var10000 = "old settings file "
                     + CollectionsKt.joinToString(((VehicleSettings.Status.Obsolete)current).getFiles(), " and ", "", "", -1, "...", VehicleSettings::announceStatus$lambda$2)
                     + " is still present";
               } else {
                  if (!(current instanceof VehicleSettings.Status.ReadError)) {
                     return;
                  }

                  var10000 = ((VehicleSettings.Status.ReadError)current).getMessage();
               }

               String reason = var10000;
               announcedLevel = level;
               player.displayClientMessage(
                  (Component)Component.literal(
                        "Vehicle sound levels are NOT applied: " + reason + ". The shipped balance is active. Open Options > Vehicle Settings."
                     )
                     .withStyle(ChatFormatting.RED),
                  false
               );
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onVehicleSettingsTick_1(@NotNull ClientTickEvent event) {
      INSTANCE.onVehicleSettingsTick(event);
   }

   public final void onVehicleSettingsTick(@NotNull ClientTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.phase == Phase.START) {
         this.initialize();
         this.announceStatus();
      }
   }

   private static final CharSequence announceStatus$lambda$2(VehicleSettings.ObsoleteFile it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return "config/" + it.getName();
   }

   static {
      VehicleSettings.ObsoleteFile[] var0 = new VehicleSettings.ObsoleteFile[]{
         new VehicleSettings.ObsoleteFile(
            "berts_vehicle_pack_controls.json",
            "old per-vehicle-type controls file",
            "old per-vehicle-type controls (Bert's Vehicle Pack Controls). Vehicle controls are key binds in Options > Controls; this file is not read."
         ),
         new VehicleSettings.ObsoleteFile(
            "superbwarfare-vehicle-sounds.json",
            "old Vehicle Sounds file",
            "old five-slider vehicle sound mix (Vehicle Sounds). Replaced by Engine Sound and Firing Sound per vehicle kind and Aircraft Effects in berts_vehicle_pack_vehicle_settings.json; not read."
         )
      };
      OBSOLETE_FILES = CollectionsKt.listOf(var0);
   }

      public static final class ObsoleteFile {
      @NotNull
      private final String name;
      @NotNull
      private final String label;
      @NotNull
      private final String problem;

      public ObsoleteFile(@NotNull String name, @NotNull String label, @NotNull String problem) {
         super();
         Intrinsics.checkNotNullParameter(name, "name");
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(problem, "problem");
         this.name = name;
         this.label = label;
         this.problem = problem;
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      @NotNull
      public final String getLabel() {
         return this.label;
      }

      @NotNull
      public final String getProblem() {
         return this.problem;
      }

      @NotNull
      public final String component1() {
         return this.name;
      }

      @NotNull
      public final String component2() {
         return this.label;
      }

      @NotNull
      public final String component3() {
         return this.problem;
      }

      @NotNull
      public final VehicleSettings.ObsoleteFile copy(@NotNull String name, @NotNull String label, @NotNull String problem) {
         Intrinsics.checkNotNullParameter(name, "name");
         Intrinsics.checkNotNullParameter(label, "label");
         Intrinsics.checkNotNullParameter(problem, "problem");
         return new VehicleSettings.ObsoleteFile(name, label, problem);
      }

      // $VF: synthetic method
      public static VehicleSettings.ObsoleteFile copy$default(VehicleSettings.ObsoleteFile var0, String var1, String var2, String var3, int var4, Object var5) {
         if ((var4 & 1) != 0) {
            var1 = var0.name;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.label;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.problem;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "ObsoleteFile(name=" + this.name + ", label=" + this.label + ", problem=" + this.problem + ")";
      }

      @Override
      public int hashCode() {
         int result = this.name.hashCode();
         result = result * 31 + this.label.hashCode();
         return result * 31 + this.problem.hashCode();
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleSettings.ObsoleteFile var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.name, var2.name)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.label, var2.label) ? false : Intrinsics.areEqual(this.problem, var2.problem);
         }
      }
   }

      public sealed interface Status
      permits VehicleSettings.Status.NotLoaded,
      VehicleSettings.Status.Obsolete,
      VehicleSettings.Status.ReadError,
      VehicleSettings.Status.Ready {
            public static final class NotLoaded implements VehicleSettings.Status {
         @NotNull
         public static final VehicleSettings.Status.NotLoaded INSTANCE = new VehicleSettings.Status.NotLoaded();

         private NotLoaded() {
         }
      }

            public static final class Obsolete implements VehicleSettings.Status {
         @NotNull
         private final List<VehicleSettings.ObsoleteFile> files;

         public Obsolete(@NotNull List<VehicleSettings.ObsoleteFile> files) {
            super();
            Intrinsics.checkNotNullParameter(files, "files");
            this.files = files;
         }

         @NotNull
         public final List<VehicleSettings.ObsoleteFile> getFiles() {
            return this.files;
         }
      }

            public static final class ReadError implements VehicleSettings.Status {
         @NotNull
         private final String message;

         public ReadError(@NotNull String message) {
            super();
            Intrinsics.checkNotNullParameter(message, "message");
            this.message = message;
         }

         @NotNull
         public final String getMessage() {
            return this.message;
         }
      }

            public static final class Ready implements VehicleSettings.Status {
         @NotNull
         private final VehicleSettingsStore store;

         public Ready(@NotNull VehicleSettingsStore store) {
            super();
            Intrinsics.checkNotNullParameter(store, "store");
            this.store = store;
         }

         @NotNull
         public final VehicleSettingsStore getStore() {
            return this.store;
         }
      }
   }
}
