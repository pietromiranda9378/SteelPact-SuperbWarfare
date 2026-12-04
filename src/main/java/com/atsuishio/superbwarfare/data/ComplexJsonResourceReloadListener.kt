package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.event.LoadingDataEvent
import com.atsuishio.superbwarfare.api.event.LoadingJsonEvent
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunRpmDataValidator
import com.atsuishio.superbwarfare.data.projectile.DefaultProjectileProfile
import com.atsuishio.superbwarfare.data.projectile.ProjectileProfileDataValidator
import com.atsuishio.superbwarfare.data.vehicle.AircraftTailMountDataValidator
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.EngineBoxDataValidator
import com.atsuishio.superbwarfare.data.vehicle.VehicleAttachmentDataValidator
import com.atsuishio.superbwarfare.tools.MinecraftUtil.postEvent
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.serializer
import net.minecraft.resources.FileToIdConverter
import net.minecraft.server.packs.PackType
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimplePreparableReloadListener
import net.minecraft.util.profiling.ProfilerFiller

class ComplexJsonResourceReloadListener(
    private val data: MutableMap<String, DataLoader.GeneralData<*>>,
    private val packType: PackType
) : SimplePreparableReloadListener<List<ComplexJsonResourceReloadListener.PreparedData>>() {

    data class PreparedData(
        val data: DataLoader.GeneralData<*>,
        val map: HashMap<String, Any>
    )

    override fun prepare(resourceManager: ResourceManager, profiler: ProfilerFiller): List<PreparedData> {
        return prepareAll(resourceManager)
    }

    internal fun prepareAll(
        resourceManager: ResourceManager,
        load: (DataLoader.GeneralData<*>, String, String, String) -> Any = ::loadFile
    ): List<PreparedData> {
        val refusals = ArrayList<SbwDataFileRefusal>()
        val preparedByDir = HashMap<String, HashMap<String, Any>>()
        val fileMetaByDir = HashMap<String, HashMap<String, Pair<String, String>>>()

        val prepared = this.data.map { (name, value) ->
            val map = HashMap<String, Any>()
            val meta = HashMap<String, Pair<String, String>>()
            preparedByDir[name] = map
            fileMetaByDir[name] = meta

            val converter = FileToIdConverter.json(name)
            for (entry in converter.listMatchingResources(resourceManager).entries) {
                val location = entry.key
                val pathLocation = converter.fileToId(location)
                val id = pathLocation.toString()

                try {
                    val jsonStr = entry.value.openAsReader().use { reader ->
                        reader.lineSequence().joinToString("\n")
                    }
                    map[id] = load(value, id, location.toString(), jsonStr)
                    meta[id] = location.toString() to entry.value.sourcePackId()
                } catch (exception: Exception) {
                    Mod.LOGGER.error("Couldn't parse data file {} from {}", pathLocation, location, exception)
                    refusals.add(SbwDataFileRefusal(name, id, location.toString(), entry.value.sourcePackId(), exception))
                }
            }

            PreparedData(value, map)
        }

        if (packType == PackType.SERVER_DATA) {
            validateBvpVehicleProjectileProfiles(preparedByDir, fileMetaByDir, refusals)
        }

        if (refusals.isNotEmpty()) {
            when (packType) {
                PackType.SERVER_DATA -> {
                    val failure = SbwDataLoadException(refusals)
                    Mod.LOGGER.error(failure.message)
                    throw failure
                }

                PackType.CLIENT_RESOURCES -> {
                    Mod.LOGGER.error(
                        "Superb Warfare refused {} resource-pack file(s) under assets/*/sbw/; they are left out, the rest loads:{}",
                        refusals.size,
                        SbwDataFileRefusal.list(refusals)
                    )
                }
            }
        }

        return prepared
    }

    private fun validateBvpVehicleProjectileProfiles(
        preparedByDir: Map<String, HashMap<String, Any>>,
        fileMetaByDir: Map<String, HashMap<String, Pair<String, String>>>,
        refusals: MutableList<SbwDataFileRefusal>
    ) {
        val vehiclesMap = preparedByDir["sbw/vehicles"] ?: return
        val profilesMap = preparedByDir["sbw/projectile_profiles"] ?: return
        val loadedProfiles = profilesMap.keys
        val vehicleMeta = fileMetaByDir["sbw/vehicles"] ?: emptyMap()

        for (vehicleId in vehiclesMap.keys.sorted()) {
            if (!vehicleId.startsWith("berts_vehicle_pack:")) continue
            val vehicle = vehiclesMap[vehicleId] as? DefaultVehicleData ?: continue
            val problems = ArrayList<String>()

            for ((weaponName, weaponJson) in vehicle.weaponJson()) {
                val baseProj = weaponJson["Projectile"] as? JsonObject
                val baseProfile = (baseProj?.get("Profile") as? JsonPrimitive)
                    ?.takeIf { it.isString }
                    ?.content
                    ?.trim()

                if (baseProfile.isNullOrEmpty()) {
                    problems.add("weapon '$weaponName' Projectile.Profile is missing or blank")
                } else if (baseProfile !in loadedProfiles) {
                    problems.add("weapon '$weaponName' Projectile.Profile '$baseProfile' does not exist in sbw/projectile_profiles")
                }

                for (listKey in listOf("AmmoType", "ProjectileBeltAmmoType")) {
                    val rawList = weaponJson[listKey] ?: continue
                    val items = if (rawList is JsonArray) rawList else listOf(rawList)
                    items.forEachIndexed { index, item ->
                        val overrideObj = (item as? JsonObject)?.get("Override") as? JsonObject ?: return@forEachIndexed
                        val projEl = overrideObj["Projectile"] ?: return@forEachIndexed
                        val overrideProfile = ((projEl as? JsonObject)?.get("Profile") as? JsonPrimitive)
                            ?.takeIf { it.isString }
                            ?.content
                            ?.trim()

                        if (overrideProfile.isNullOrEmpty()) {
                            problems.add("weapon '$weaponName' $listKey[$index].Override.Projectile.Profile is missing or blank")
                        } else if (overrideProfile !in loadedProfiles) {
                            problems.add(
                                "weapon '$weaponName' $listKey[$index].Override.Projectile.Profile '$overrideProfile' does not exist in sbw/projectile_profiles"
                            )
                        }
                    }
                }
            }

            if (problems.isNotEmpty()) {
                val (location, packId) = vehicleMeta[vehicleId] ?: (vehicleId to "<unknown>")
                val err = IllegalArgumentException(
                    "Vehicle '$vehicleId' ($location) has invalid/unresolved projectile profile(s): ${problems.joinToString("; ")}"
                )
                Mod.LOGGER.error("Couldn't validate vehicle data {} from {}", vehicleId, location, err)
                refusals.add(SbwDataFileRefusal("sbw/vehicles", vehicleId, location, packId, err))
            }
        }
    }

    internal fun loadFile(value: DataLoader.GeneralData<*>, id: String, location: String, json: String): Any {
        var jsonStr = json
        val jsonEvent = LoadingJsonEvent(id, jsonStr)
        if (!postEvent(jsonEvent)) {
            jsonStr = jsonEvent.jsonStr
        }

        var data: Any? = if (value.isKtData) {
            DataLoader.JSON.decodeFromString(serializer(value.type), jsonStr)
        } else {
            DataLoader.GSON.fromJson(jsonStr, value.type)
        }

        if (data is IDBasedData<*>) {
            data.id = id
        }

        if (data is DefaultProjectileProfile) {
            ProjectileProfileDataValidator.validate(id, jsonStr)
        }

        if (data is DefaultGunData) {
            val event = LoadingDataEvent.Gun(id, data)
            if (!postEvent(event)) {
                data = event.data
            }
            GunRpmDataValidator.validateGun(location, jsonStr)
        }

        if (data is DefaultVehicleData) {
            val event = LoadingDataEvent.Vehicle(id, data)
            if (!postEvent(event)) {
                data = event.data
            }
            VehicleAttachmentDataValidator.validate(id, data)
            GunRpmDataValidator.validateVehicleWeapons(location, data.weaponJson())
            AircraftTailMountDataValidator.validate(id, location, jsonStr, data.aircraftDamageLayout)
            EngineBoxDataValidator.validate(location, data)
        }

        return data ?: throw IllegalArgumentException("$location is empty: it decodes to nothing")
    }

    override fun apply(prepared: List<PreparedData>, resourceManager: ResourceManager, profiler: ProfilerFiller) {
        for ((data, map) in prepared) {
            data.dataMap = map
            data.onReload?.accept(map)
        }
    }
}
