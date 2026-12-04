package com.atsuishio.superbwarfare.client.input

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.fml.loading.FMLPaths
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

@EventBusSubscriber(value = [Dist.CLIENT], modid = Mod.MODID)
object VehicleSettings {
    const val FILE_NAME = "berts_vehicle_pack_vehicle_settings.json"

    data class ObsoleteFile(val name: String, val label: String, val problem: String)

    sealed interface Status {
        data object NotLoaded : Status
        class Obsolete(val files: List<ObsoleteFile>) : Status
        class ReadError(val message: String) : Status
        class Ready(val store: VehicleSettingsStore) : Status
    }

    val OBSOLETE_FILES: List<ObsoleteFile> = listOf(
        ObsoleteFile(
            "berts_vehicle_pack_controls.json",
            "old per-vehicle-type controls file",
            "old per-vehicle-type controls (Bert's Vehicle Pack Controls). Vehicle controls are key binds in Options > Controls; this file is not read."
        ),
        ObsoleteFile(
            "superbwarfare-vehicle-sounds.json",
            "old Vehicle Sounds file",
            "old five-slider vehicle sound mix (Vehicle Sounds). Replaced by Engine Sound and Firing Sound per vehicle kind and Aircraft Effects in berts_vehicle_pack_vehicle_settings.json; not read."
        )
    )

    val OBSOLETE_SETTINGS_FORMAT = ObsoleteFile(
        FILE_NAME,
        "Vehicle Settings R1-R3 file (it held controls)",
        "Vehicle Settings R1-R3 format (version 1) with per-category controls. Vehicle controls are key binds in Options > Controls again; this file is not read."
    )

    var status: Status = Status.NotLoaded
        private set

    var saveFailure: String? = null
        private set

    var revision: Int = 0
        private set

    private var levelsDirty = false
    private var announcedLevel: Any? = null

    private val configDir: Path
        get() = FMLPaths.CONFIGDIR.get()

    private val file: Path
        get() = configDir.resolve(FILE_NAME)

    fun initialize() {
        if (status === Status.NotLoaded) {
            load()
        }
    }

    private fun load() {
        status = try {
            val found = obsoleteFiles(configDir)
            if (found.isEmpty()) {
                if (Files.exists(file)) {
                    Status.Ready(VehicleSettingsStore.load(file))
                } else {
                    val created = VehicleSettingsStore.create()
                    Mod.LOGGER.info("Vehicle Settings: created {} with every level at 100 %", file)
                    save(created)
                    Status.Ready(created)
                }
            } else {
                for (old in found) {
                    Mod.LOGGER.error(
                        "Vehicle Settings: found the old file config/{}: {} Vehicle sound levels are NOT applied until it is discarded in Options > Vehicle Settings.",
                        old.name,
                        old.problem
                    )
                }
                Status.Obsolete(found)
            }
        } catch (exception: Exception) {
            Mod.LOGGER.error("Vehicle Settings: could not read {}; vehicle sound levels are NOT applied", file, exception)
            val detail = exception.message ?: exception.javaClass.simpleName
            Status.ReadError("Could not read $FILE_NAME: $detail")
        }

        revision++
        announcedLevel = null
        pushLevels()
    }

    internal fun obsoleteFiles(directory: Path): List<ObsoleteFile> {
        val found = OBSOLETE_FILES.filter { Files.exists(directory.resolve(it.name)) }.toMutableList()
        val settingsPath = directory.resolve(FILE_NAME)
        if (Files.exists(settingsPath) && VehicleSettingsStore.formatVersion(settingsPath) == VehicleSettingsStore.CONTROLS_VERSION) {
            found.add(OBSOLETE_SETTINGS_FORMAT)
        }
        return found
    }

    fun retry() {
        load()
    }

    fun discardObsoleteFiles() {
        val current = status as? Status.Obsolete ?: return
        try {
            discard(configDir, current.files)
        } catch (exception: Exception) {
            val detail = exception.message ?: exception.javaClass.simpleName
            saveFailure = "Could not discard an old file: $detail"
            Mod.LOGGER.error("Vehicle Settings: could not discard old files {}", current.files.map { it.name }, exception)
            return
        }
        saveFailure = null
        load()
    }

    internal fun discard(directory: Path, files: List<ObsoleteFile>) {
        for (old in files) {
            val path = directory.resolve(old.name)
            Files.move(path, path.resolveSibling("${old.name}.discarded"), StandardCopyOption.REPLACE_EXISTING)
            Mod.LOGGER.warn("Vehicle Settings: discarded old config/{} (renamed to {}.discarded)", old.name, old.name)
        }
    }

    private fun save(store: VehicleSettingsStore) {
        try {
            store.save(file)
            saveFailure = null
        } catch (exception: Exception) {
            saveFailure = "Could not save $FILE_NAME. Your changes are active for this session only."
            Mod.LOGGER.error("Vehicle Settings: could not save {}", file, exception)
        }
    }

    private fun store(): VehicleSettingsStore {
        return (status as? Status.Ready)?.store
            ?: throw IllegalStateException("Vehicle Settings are not loaded: $status")
    }

    fun engineVolume(category: VehicleSettingsCategory): Float = store().engineVolume(category)

    fun firingVolume(category: VehicleSettingsCategory): Float = store().firingVolume(category)

    fun aircraftEffectsVolume(): Float = store().aircraftEffectsVolume

    fun setEngineVolume(category: VehicleSettingsCategory, value: Float) {
        store().setEngineVolume(category, value)
        levelsDirty = true
        pushLevels()
    }

    fun setFiringVolume(category: VehicleSettingsCategory, value: Float) {
        store().setFiringVolume(category, value)
        levelsDirty = true
        pushLevels()
    }

    fun setAircraftEffectsVolume(value: Float) {
        store().setAircraftEffectsVolume(value)
        levelsDirty = true
        pushLevels()
    }

    fun saveLevelsIfChanged() {
        if (levelsDirty) {
            levelsDirty = false
            (status as? Status.Ready)?.store?.let(::save)
        }
    }

    private fun pushLevels() {
        val values = FloatArray(VehicleAudioMix.Category.entries.size) { 1.0f }
        val activeStore = (status as? Status.Ready)?.store
        if (activeStore != null) {
            for (category in VehicleSettingsCategory.entries) {
                values[VehicleAudioMix.engine(category).ordinal] = activeStore.engineVolume(category)
                values[VehicleAudioMix.firing(category).ordinal] = activeStore.firingVolume(category)
            }
            values[VehicleAudioMix.Category.AIRCRAFT_EFFECTS.ordinal] = activeStore.aircraftEffectsVolume
        }
        VehicleAudioMix.applyLevels(values)
    }

    private fun announceStatus() {
        val mc = Minecraft.getInstance()
        val player = mc.player ?: return
        val level = mc.level ?: return
        if (level === announcedLevel) {
            return
        }

        val reason = when (val current = status) {
            is Status.Obsolete -> {
                val names = current.files.joinToString(" and ") { "config/${it.name}" }
                "old settings file $names is still present"
            }
            is Status.ReadError -> current.message
            else -> return
        }

        announcedLevel = level
        player.displayClientMessage(
            Component.literal("Vehicle sound levels are NOT applied: $reason. The shipped balance is active. Open Options > Vehicle Settings.")
                .withStyle(ChatFormatting.RED),
            false
        )
    }

    @SubscribeEvent
    fun onVehicleSettingsTick(event: TickEvent.ClientTickEvent) {
        if (event.phase === TickEvent.Phase.START) {
            initialize()
            announceStatus()
        }
    }
}
