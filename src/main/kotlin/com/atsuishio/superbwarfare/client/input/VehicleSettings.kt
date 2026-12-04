package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.ArrayList
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.network.chat.Component
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.fml.loading.FMLPaths
import org.apache.logging.log4j.Logger

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object VehicleSettings {
   public const val FILE_NAME: String = "berts_vehicle_pack_vehicle_settings.json"
   public final val OBSOLETE_FILES: List<com.atsuishio.superbwarfare.client.input.VehicleSettings.ObsoleteFile> =
      CollectionsKt.listOf(
         new VehicleSettings.ObsoleteFile[]{
            VehicleSettings.ObsoleteFile(
               "berts_vehicle_pack_controls.json",
               "old per-vehicle-type controls file",
               "old per-vehicle-type controls (Bert's Vehicle Pack Controls). Vehicle controls are key binds in Options > Controls; this file is not read."
            ),
            VehicleSettings.ObsoleteFile(
               "superbwarfare-vehicle-sounds.json",
               "old Vehicle Sounds file",
               "old five-slider vehicle sound mix (Vehicle Sounds). Replaced by Engine Sound and Firing Sound per vehicle kind and Aircraft Effects in berts_vehicle_pack_vehicle_settings.json; not read."
            )
         }
      )
      public final val OBSOLETE_SETTINGS_FORMAT: com.atsuishio.superbwarfare.client.input.VehicleSettings.ObsoleteFile =
      VehicleSettings.ObsoleteFile(
         "berts_vehicle_pack_vehicle_settings.json",
         "Vehicle Settings R1-R3 file (it held controls)",
         "Vehicle Settings R1-R3 format (version 1) with per-category controls. Vehicle controls are key binds in Options > Controls again; this file is not read."
      )

   public final var status: com.atsuishio.superbwarfare.client.input.VehicleSettings.Status =
      VehicleSettings.Status.NotLoaded.INSTANCE as VehicleSettings.Status
         private set

   public final var saveFailure: String?
      private set

   public final var revision: Int
      private set

   private final var levelsDirty: Boolean
   private final var announcedLevel: Any?

   private final val configDir: Path
      private final get() {
         val var10000: Path = FMLPaths.CONFIGDIR.get()
         return var10000
      }


   private final val file: Path
      private final get() {
         val var10000: Path = this.getConfigDir().resolve("berts_vehicle_pack_vehicle_settings.json")
         return var10000
      }


   public fun initialize() {
      if (status === VehicleSettings.Status.NotLoaded.INSTANCE) {
         this.load()
      }
   }

   private fun load() {
      var obsolete: VehicleSettings.Status
      try {
         val var5: java.util.List = this.obsoleteFiles$superbwarfare(this.getConfigDir())
         val var8: VehicleSettings.Status
         if (var5.isEmpty()) {
            if (Files.exists(this.getFile())) {
               var8 = VehicleSettings.Status.Ready(VehicleSettingsStore.Companion.load(this.getFile()))
            } else {
               val var7: VehicleSettingsStore = VehicleSettingsStore.Companion.create()
               Mod.LOGGER.info("Vehicle Settings: created {} with every level at 100 %", this.getFile())
               this.save(var7)
               var8 = VehicleSettings.Status.Ready(var7)
            }
         } else {
            for (VehicleSettings.ObsoleteFile old : obsolete) {
               Mod.LOGGER
                  .error(
                     "Vehicle Settings: found the old file config/{}: {} Vehicle sound levels are NOT applied until it is discarded in Options > Vehicle Settings.",
                     old.getName(),
                     old.getProblem()
                  )
            }

            var8 = VehicleSettings.Status.Obsolete(var5)
         }

         obsolete = var8
      } catch (var4: Exception) {
         Mod.LOGGER.error("Vehicle Settings: could not read {}; vehicle sound levels are NOT applied", this.getFile(), var4)
         val var10000: VehicleSettings.Status.ReadError = new VehicleSettings.Status.ReadError
         var var10002: java.lang.String = var4.getMessage()
         if (var10002 == null) {
            var10002 = var4.getClass().getSimpleName()
         }

         var10000./* $VF: Unable to resugar constructor */<init>("Could not read berts_vehicle_pack_vehicle_settings.json: $var10002")
         obsolete = var10000
      }

      status = obsolete
      val var6: Int = revision++
      announcedLevel = null
      this.pushLevels()
   }

   internal fun obsoleteFiles(directory: Path): List<com.atsuishio.superbwarfare.client.input.VehicleSettings.ObsoleteFile> {
      val settings: java.lang.Iterable = OBSOLETE_FILES
      val `destination$iv$iv`: java.util.Collection = ArrayList()

      for (Object element$iv$iv : $this$filter$iv) {
         if (Files.exists(directory.resolve((`element$iv$iv` as VehicleSettings.ObsoleteFile).getName()))) {
            `destination$iv$iv`.add(`element$iv$iv`)
         }
      }

      val found: java.util.List = CollectionsKt.toMutableList(`destination$iv$iv` as java.util.List)
      val var12: Path = directory.resolve("berts_vehicle_pack_vehicle_settings.json")
      if (Files.exists(var12)) {
         val var10000: VehicleSettingsStore.Companion = VehicleSettingsStore.Companion
         val var14: Int = var10000.formatVersion(var12)
         if (var14 != null) {
            if (var14 == 1) {
               found.add(OBSOLETE_SETTINGS_FORMAT)
            }
         }
      }

      return found
   }

   public fun retry() {
      this.load()
   }

   public fun discardObsoleteFiles() {
      val `$this$map$iv`: VehicleSettings.Status = status
      val var10000: VehicleSettings.Status.Obsolete = status as? VehicleSettings.Status.Obsolete
      if ((status as? VehicleSettings.Status.Obsolete) != null) {
         val current: VehicleSettings.Status.Obsolete = var10000

         try {
            this.discard$superbwarfare(this.getConfigDir(), current.getFiles())
         } catch (var15: Exception) {
            var var17: java.lang.String = var15.getMessage()
            if (var17 == null) {
               var17 = var15.getClass().getSimpleName()
            }

            saveFailure = "Could not discard an old file: $var17"
            val var18: Logger = Mod.LOGGER
            val var16: java.lang.Iterable = var10000.getFiles()
            val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var16, 10))

            for (Object item$iv$iv : var16) {
               `destination$iv$iv`.add((`item$iv$iv` as VehicleSettings.ObsoleteFile).getName())
            }

            var18.error("Vehicle Settings: could not discard old files {}", `destination$iv$iv` as java.util.List, var15)
            return
         }

         saveFailure = null
         this.load()
      }
   }

   internal fun discard(directory: Path, files: List<com.atsuishio.superbwarfare.client.input.VehicleSettings.ObsoleteFile>) {
      for (VehicleSettings.ObsoleteFile old : files) {
         val path: Path = directory.resolve(old.getName())
         Files.move(path, path.resolveSibling("${old.getName()}.discarded"), StandardCopyOption.REPLACE_EXISTING)
         Mod.LOGGER.warn("Vehicle Settings: discarded old config/{} (renamed to {}.discarded)", old.getName(), old.getName())
      }
   }

   private fun save(store: VehicleSettingsStore) {
      try {
         store.save(this.getFile())
         saveFailure = null
      } catch (var3: Exception) {
         saveFailure = "Could not save berts_vehicle_pack_vehicle_settings.json. Your changes are active for this session only."
         Mod.LOGGER.error("Vehicle Settings: could not save {}", this.getFile(), var3)
      }
   }

   private fun store(): VehicleSettingsStore {
      val var1: VehicleSettings.Status = status
      val var10000: VehicleSettings.Status.Ready = status as? VehicleSettings.Status.Ready
      if ((status as? VehicleSettings.Status.Ready) != null) {
         val var2: VehicleSettingsStore = var10000.getStore()
         if (var2 != null) {
            return var2
         }
      }

      throw IllegalStateException("Vehicle Settings are not loaded: ${status}")
   }

   public fun engineVolume(category: VehicleSettingsCategory): Float {
      return this.store().engineVolume(category)
   }

   public fun firingVolume(category: VehicleSettingsCategory): Float {
      return this.store().firingVolume(category)
   }

   public fun aircraftEffectsVolume(): Float {
      return this.store().getAircraftEffectsVolume()
   }

   public fun setEngineVolume(category: VehicleSettingsCategory, value: Float) {
      this.store().setEngineVolume(category, value)
      levelsDirty = true
      this.pushLevels()
   }

   public fun setFiringVolume(category: VehicleSettingsCategory, value: Float) {
      this.store().setFiringVolume(category, value)
      levelsDirty = true
      this.pushLevels()
   }

   public fun setAircraftEffectsVolume(value: Float) {
      this.store().setAircraftEffectsVolume(value)
      levelsDirty = true
      this.pushLevels()
   }

   public fun saveLevelsIfChanged() {
      if (levelsDirty) {
         levelsDirty = false
         val var1: VehicleSettings.Status = status
         val var10000: VehicleSettings.Status.Ready = status as? VehicleSettings.Status.Ready
         if ((status as? VehicleSettings.Status.Ready) != null) {
            val var4: VehicleSettingsStore = var10000.getStore()
            if (var4 != null) {
               this.save(var4)
            }
         }
      }
   }

   private fun pushLevels() {
      var store: Int = 0
      val var3: Int = VehicleAudioMix.Category.getEntries().size()

      val category: FloatArray
      for (category = new float[var3]; store < var3; store++) {
         category[store] = 1.0F
      }

      val values: FloatArray = category
      val var8: VehicleSettings.Status = status
      val var6: VehicleSettingsStore = if ((status as? VehicleSettings.Status.Ready) != null) (status as? VehicleSettings.Status.Ready).getStore() else null
      if (var6 != null) {
         for (VehicleSettingsCategory categoryx : VehicleSettingsCategory.getEntries()) {
            values[VehicleAudioMix.engine(categoryx).ordinal()] = var6.engineVolume(categoryx)
            values[VehicleAudioMix.firing(categoryx).ordinal()] = var6.firingVolume(categoryx)
         }

         values[VehicleAudioMix.Category.AIRCRAFT_EFFECTS.ordinal()] = var6.getAircraftEffectsVolume()
      }

      VehicleAudioMix.applyLevels(values)
   }

   private fun announceStatus() {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.player != null) {
         val player: LocalPlayer = mc.player
         if (mc.level != null) {
            val level: ClientLevel = mc.level
            if (mc.level != announcedLevel) {
               val var10000: java.lang.String
               if (status is VehicleSettings.Status.Obsolete) {
                  var10000 = "old settings file ${CollectionsKt.joinToString$default(
                     (status as VehicleSettings.Status.Obsolete).getFiles(), " and ", null, null, 0, null, VehicleSettings::announceStatus$lambda$2, 30, null
                  )} is still present"
               } else {
                  if (status !is VehicleSettings.Status.ReadError) {
                     return
                  }

                  var10000 = (status as VehicleSettings.Status.ReadError).getMessage()
               }

               announcedLevel = level
               player.displayClientMessage(
                  Component.literal("Vehicle sound levels are NOT applied: $var10000. The shipped balance is active. Open Options > Vehicle Settings.")
                     .withStyle(ChatFormatting.RED) as Component,
                  false
               )
            }
         }
      }
   }

   @SubscribeEvent
   public fun onVehicleSettingsTick(event: ClientTickEvent) {
      if (event.phase === Phase.START) {
         this.initialize()
         this.announceStatus()
      }
   }

   @JvmStatic
   fun `announceStatus$lambda$2`(it: VehicleSettings.ObsoleteFile): java.lang.CharSequence {
      return "config/${it.getName()}"
   }

   public data class ObsoleteFile(name: String, label: String, problem: String) {
      public final val name: String
      public final val label: String
      public final val problem: String

      init {
         this.name = name
         this.label = label
         this.problem = problem
      }

      public operator fun component1(): String {
         return this.name
      }

      public operator fun component2(): String {
         return this.label
      }

      public operator fun component3(): String {
         return this.problem
      }

      public fun copy(name: String = this.name, label: String = this.label, problem: String = this.problem): com.atsuishio.superbwarfare.client.input.VehicleSettings.ObsoleteFile {
         return VehicleSettings.ObsoleteFile(name, label, problem)
      }

      public override fun toString(): String {
         return "ObsoleteFile(name=${this.name}, label=${this.label}, problem=${this.problem})"
      }

      public override fun hashCode(): Int {
         return (this.name.hashCode() * 31 + this.label.hashCode()) * 31 + this.problem.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleSettings.ObsoleteFile) {
            return false
         } else {
            val var2: VehicleSettings.ObsoleteFile = other as VehicleSettings.ObsoleteFile
            if (!(this.name == (other as VehicleSettings.ObsoleteFile).name)) {
               return false
            } else if (!(this.label == var2.label)) {
               return false
            } else {
               return this.problem == var2.problem
            }
         }
      }
   }

   public sealed interface Status {
      public object NotLoaded : VehicleSettings.Status

      public class Obsolete(files: List<com.atsuishio.superbwarfare.client.input.VehicleSettings.ObsoleteFile>) : VehicleSettings.Status {
         public final val files: List<com.atsuishio.superbwarfare.client.input.VehicleSettings.ObsoleteFile>

         init {
            this.files = files
         }
      }

      public class ReadError(message: String) : VehicleSettings.Status {
         public final val message: String

         init {
            this.message = message
         }
      }

      public class Ready(store: VehicleSettingsStore) : VehicleSettings.Status {
         public final val store: VehicleSettingsStore

         init {
            this.store = store
         }
      }
   }
}
