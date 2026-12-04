package com.atsuishio.superbwarfare.api.aircraft

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.projectile.HeavyWarheadBlastPolicy
import com.atsuishio.superbwarfare.api.projectile.PhysicalRocketFlight
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener
import net.minecraft.util.profiling.ProfilerFiller
import net.minecraft.world.phys.Vec3
import net.minecraftforge.event.AddReloadListenerEvent
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

@EventBusSubscriber(modid = Mod.MODID)
object AircraftArmamentRegistry {
    const val MAX_STORES_PER_MOUNT: Int = 256
    const val MAX_CATALOGUE_CHARS: Int = 524288
    const val MAX_MOUNTS: Int = 32

    var aircraft: Map<ResourceLocation, JsonObject> = emptyMap()
        private set

    var stores: Map<ResourceLocation, JsonObject> = emptyMap()
        private set

    var revision: Long = 0L
        private set

    val categories: Set<String> = setOf(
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
        "GUN_TURRET",
    )

    val ONE_SIDED_DEFAULT: Set<String> = setOf("TARGETING_POD", "ELECTRONIC_SUPPORT")
    val ONE_SIDED_ALLOWED: Set<String> = ONE_SIDED_DEFAULT + setOf("ECM_POD", "VISUAL_ONLY")
    const val ONE_SIDED: String = "OneSided"
    const val ONE_SIDED_POSITION: String = "OneSidedPosition"
    const val MIRROR: String = "Mirror"

    fun selectionMassKg(store: JsonObject, copies: Int = 1): Double {
        store.get("SelectionMassKg")?.let { return it.asDouble }
        val unitMass = store.get("MassKg")?.asDouble ?: 0.0
        val capacity = store.get("Capacity")?.asInt ?: 1
        val rackMass = store.get("RackMassKg")?.asDouble ?: 0.0
        return unitMass * capacity * copies + rackMass
    }

    fun loadoutRules(definition: JsonObject): AircraftLoadoutRules {
        return AircraftLoadoutRules.parse(definition, mounts(definition).map { it.get("Id").asString }.toSet())
    }

    internal fun validateNativePayloadBindings(definition: JsonObject, availableStores: Map<String, JsonObject>) {
        val declared = definition.getAsJsonArray("SuspendedWeapons")?.map { it.asString }?.toSet() ?: emptySet()
        for (mount in mounts(definition)) {
            val allowed = mount.getAsJsonArray("AllowedStores") ?: JsonArray()
            for (el in allowed) {
                val storeId = el.asString
                val store = availableStores[storeId] ?: continue
                if (store.get("NativePayloadModel")?.asBoolean != true) continue

                val validMount = mount.has("Position") &&
                    mount.get("Internal")?.asBoolean != true &&
                    mount.getAsJsonObject("StoreGroups")?.has(storeId) != true
                require(validMount) { "Native payload models require a single external dynamic mount." }

                val rawChannel = mount.getAsJsonObject("NativeWeaponIds")?.get(storeId) ?: mount.get("WeaponId")
                val channels = if (rawChannel != null && rawChannel.isJsonArray) {
                    rawChannel.asJsonArray.map { it.asString }
                } else {
                    listOfNotNull(rawChannel?.asString)
                }
                require(channels.size == 1 && channels.single() in declared && store.has("GunProfile")) {
                    "Native payload $storeId needs one declared suspended channel and its gun profile."
                }
            }
        }
    }

    fun loadoutMassKg(
        definition: JsonObject,
        choices: Map<String, JsonObject>,
        counts: Map<String, Int> = emptyMap(),
    ): Double {
        return mounts(definition).sumOf { mount ->
            val id = mount.get("Id").asString
            val store = choices[id] ?: return@sumOf 0.0
            selectionMassKg(store, counts[id] ?: 1) * storePositions(mount, store).size
        }
    }

    fun validateLoadoutMass(
        definition: JsonObject,
        choices: Map<String, JsonObject>,
        counts: Map<String, Int> = emptyMap(),
    ): List<String> {
        val errors = ArrayList<String>()
        val defaultPylonLimit = definition.get("MaxPylonMassKg")?.asDouble?.takeIf { it.isFinite() && it > 0.0 }
        var totalKg = 0.0
        for (mount in mounts(definition)) {
            val id = mount.get("Id").asString
            val store = choices[id] ?: continue
            if (AircraftGunTurrets.isTurret(store)) continue
            val count = counts[id] ?: store.get("FixedRackCount")?.asInt ?: 1
            val mass = selectionMassKg(store, count.coerceAtLeast(1))
            val pylonLimit = mount.get("MaxPylonMassKg")?.asDouble?.takeIf { it.isFinite() && it > 0.0 }
                ?: defaultPylonLimit
            if (pylonLimit != null && mass > pylonLimit + 1.0E-6) {
                val mountName = mount.get("Name")?.asString ?: id
                errors.add(java.lang.String.format(Locale.ROOT, "$mountName load (%.0f kg) exceeds %.0f kg pylon limit.", mass, pylonLimit))
            }
            totalKg += mass * storePositions(mount, store).size
        }
        val maxPayload = definition.get("MaxPayloadKg")?.asDouble?.takeIf { it.isFinite() && it > 0.0 }
        if (maxPayload != null && totalKg > maxPayload + 1.0E-6) {
            errors.add(java.lang.String.format(Locale.ROOT, "Total payload (%.0f kg) exceeds %.0f kg limit.", totalKg, maxPayload))
        }
        return errors
    }

    fun oneSided(store: JsonObject): Boolean {
        store.get(ONE_SIDED)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.let {
            return it.asBoolean
        }
        val category = store.get("Category")?.takeIf { it.isJsonPrimitive }?.asString
        return category in ONE_SIDED_DEFAULT
    }

    fun oneSidedPosition(mount: JsonObject): Int {
        return if (mount.get(ONE_SIDED_POSITION)?.asString == "Left") 0 else 1
    }

    fun storePositions(mount: JsonObject, store: JsonObject?): List<Int> {
        val count = mountPositions(mount).size
        return if (count == 2 && store != null && oneSided(store)) {
            listOf(oneSidedPosition(mount))
        } else {
            (0 until count).toList()
        }
    }

    internal fun installDiagnosticFixture(
        id: ResourceLocation,
        definition: JsonObject,
        fixtureStores: Map<ResourceLocation, JsonObject>,
    ): () -> Unit {
        check(Boolean.getBoolean("bvp.diagnostics.scenarios"))
        validate(definition, false)
        for (store in fixtureStores.values) {
            validate(store, true)
        }
        val oldAircraft = aircraft
        val oldStores = stores
        aircraft = aircraft + (id to definition)
        stores = stores + fixtureStores
        revision++
        return {
            aircraft = oldAircraft
            stores = oldStores
            revision++
        }
    }

    fun vector(value: JsonElement?): Vec3? {
        return runCatching {
            val a = value!!.asJsonArray
            require(a.size() == 3)
            val v = Vec3(a[0].asDouble, a[1].asDouble, a[2].asDouble)
            require(v.x.isFinite() && v.y.isFinite() && v.z.isFinite())
            v
        }.getOrNull()
    }

    fun mounts(definition: JsonObject): List<JsonObject> {
        return listOf("Pairs", "Singles").flatMap { key ->
            definition.getAsJsonArray(key)?.map { it.asJsonObject } ?: emptyList()
        }
    }

    fun validateMountConflicts(definition: JsonObject, selectedMounts: Set<String>) {
        for (mount in mounts(definition)) {
            if (mount.get("Id").asString !in selectedMounts) continue
            val exclusive = mount.getAsJsonArray("ExclusiveWith") ?: JsonArray()
            for (other in exclusive) {
                if (other.asString in selectedMounts) {
                    throw IllegalArgumentException(
                        "${mount.get("Name").asString} and ${other.asString} cannot be fitted together."
                    )
                }
            }
        }
    }

    fun mountPositions(mount: JsonObject): List<Vec3> {
        val single = mount.has("Position")
        require(!(single && (mount.has("Left") || mount.has("Right"))))
        val keys = if (single) listOf("Position") else listOf("Left", "Right")
        return keys.map { key ->
            val v = requireNotNull(vector(mount.get(key)))
            require(v.length() <= 128.0)
            v
        }
    }

    fun mountCapacity(mount: JsonObject, perPosition: Int): Int {
        require(perPosition in 1..10000)
        return perPosition * mountPositions(mount).size
    }

    fun launchPosition(mount: JsonObject, fired: Int): Vec3 {
        require(fired >= 0)
        val positions = mountPositions(mount)
        return positions[fired % positions.size]
    }

    private fun requireTntEquivalent(value: JsonElement?) {
        if (value == null || value.isJsonNull) return
        require(value.isJsonPrimitive && value.asJsonPrimitive.isNumber) { "TntEquivalentKg must be a number" }
        val kg = value.asDouble
        require(kg.isFinite() && kg in 0.0..100000.0) { "TntEquivalentKg must be within 0..100000 kg" }
    }

    fun validate(json: JsonObject, store: Boolean) {
        require(json.toString().length <= (if (store) 16384 else 262144) && json.get("Schema")?.asInt == 1)
        val nameLen = json.get("Name")?.asString?.length
        require(nameLen != null && nameLen in 1..64)

        if (store) {
            validateStore(json)
        } else {
            validateAircraft(json)
        }
    }

    private fun validateStore(json: JsonObject) {
        val category = json.get("Category")?.asString
        require(category in categories)
        require((category == "COMMAND_GUIDED") == json.has("CommandGuidance"))

        json.getAsJsonObject("CommandGuidance")?.let { cg ->
            require(cg.get("Mode")?.asString in setOf("MCLOS", "SACLOS", "TV"))
            require(json.has("LaunchGunProfile") && json.has("ProjectileProfile") && !json.has("Guidance") && !json.has("Flight") && !json.has("Bomb"))
        }

        for (key in listOf("Item", "AmmoItem", "Model", "Texture", "ProjectileProfile", "LaunchGunProfile", "GunProfile")) {
            val el = json.get(key) ?: continue
            require(el.asString.length <= 128 && ResourceLocation.tryParse(el.asString) != null)
        }

        json.get("MissileId")?.let { missileId ->
            require(
                missileId.isJsonPrimitive &&
                    missileId.asJsonPrimitive.isString &&
                    missileId.asString.length <= 64 &&
                    MissileMotorTable.normalize(missileId.asString).isNotEmpty()
            ) { "MissileId must name a missile_motors entry" }
            require(json.has("Guidance")) { "Only FFA-guided stores fly a missile motor" }
        }

        json.get("Guidance")?.let { guidanceEl ->
            require(category in setOf("AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION", "CRUISE", "BOMB"))
            val guidance = checkNotNull(AircraftMissileLauncher.guidance(json))
            val presentation = guidanceEl.asJsonObject.get("Presentation")
            if (presentation != null) {
                require(
                    presentation.isJsonPrimitive &&
                        presentation.asJsonPrimitive.isString &&
                        presentation.asString in setOf("FIRE_AND_FORGET", "TV") &&
                        guidance.mode == "GROUND_INFRARED"
                )
            }
            require((category == "ANTI_RADIATION") == (guidance.mode == "ANTI_RADIATION"))
            require((category in setOf("AIR_TO_GROUND", "BOMB")) == (guidance.mode == "GROUND_INFRARED"))
            require((category == "CRUISE") == (guidance.mode == "ACTIVE_SURFACE_RADAR"))
            if (category == "BOMB") {
                require(json.getAsJsonObject("Bomb")?.get("Mode")?.asString == "TV")
            }
        }

        AircraftHelmetSight.validateStore(json)

        json.get("AirHitClass")?.let { hitClass ->
            val valid = category == "AIR_TO_AIR" &&
                hitClass.isJsonPrimitive &&
                hitClass.asString in AircraftHitRules.MissileClass.entries.map { it.name }
            require(valid) { "AirHitClass is SHORT, MEDIUM or EXTREME" }
        }

        json.getAsJsonObject("Flight")?.let { flight ->
            require(category != "BOMB") { "Bombs cannot use powered missile flight" }
            require(json.has("Guidance") || category == "CRUISE")
            flight.get("LifetimeTicks")?.let { lt ->
                require(lt.isJsonPrimitive && lt.asJsonPrimitive.isNumber)
                require(lt.asBigDecimal.intValueExact() in 20..4800)
            }
            if (flight.keySet() == setOf("LifetimeTicks")) {
                require(category in setOf("AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION"))
            } else {
                val physical = flight.get("PhysicalMotor")?.let { motorEl ->
                    require(category in setOf("AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION") && motorEl.isJsonObject)
                    require(!flight.has("AccelerationPerTick")) { "Staged motors cannot use legacy constant acceleration." }
                    PhysicalRocketFlight.parseConfiguration(motorEl.asJsonObject)
                }
                val ranges = if (physical == null) {
                    mapOf(
                        "InitialSpeed" to 0.01..20.0,
                        "MaxSpeed" to 0.1..30.0,
                        "AccelerationPerTick" to 0.001..2.0,
                        "TurnDegreesPerSecond" to 0.1..360.0,
                        "Damage" to 1.0..5000.0,
                        "BlastRadius" to 0.0..64.0,
                    )
                } else {
                    mapOf(
                        "InitialSpeed" to 0.0..100.0,
                        "MaxSpeed" to 0.05..100.0,
                        "TurnDegreesPerSecond" to 1.0..360.0,
                        "Damage" to 1.0..5000.0,
                        "BlastRadius" to 0.5..32.0,
                    )
                }
                for ((key, range) in ranges) {
                    val el = flight.get(key) ?: throw IllegalStateException("Missing missile $key")
                    val v = el.asDouble
                    require(v.isFinite() && v in range)
                }
                if (physical != null) {
                    require(abs(flight.get("MaxSpeed").asDouble - physical.maximumSpeedMetresPerSecond / 20.0) <= 1.0E-9)
                    require(flight.has("MaxLoadFactorG")) { "Physical missiles require their body G limit." }
                    require((flight.get("BodyTurnLimitScale")?.asDouble ?: 1.0) == 1.0) {
                        "Physical G limits cannot use an arcade turn scale."
                    }
                }
                require(flight.get("InitialSpeed").asDouble <= flight.get("MaxSpeed").asDouble)
                flight.get("ShapedVehicleBlast")?.let {
                    require(HeavyWarheadBlastPolicy.parse(it.asJsonObject).overridesTntVehicleBlast)
                }
                flight.get("MaxLoadFactorG")?.let {
                    val v = it.asDouble
                    require(v.isFinite() && v in 0.1..50.0)
                }
                flight.get("BodyTurnLimitScale")?.let {
                    val v = it.asDouble
                    require(flight.has("MaxLoadFactorG") && v.isFinite() && v in 1.0..3.0)
                }
                if (category == "CRUISE") {
                    val range = flight.get("Range")?.asDouble ?: throw IllegalStateException("Missing cruise Range")
                    require(range.isFinite() && range in 16.0..4096.0)
                    flight.get("Trajectory")?.let { traj ->
                        require(traj.asString == "BALLISTIC" && !json.has("Guidance"))
                        val loft = flight.get("LoftHeight")?.asDouble
                            ?: throw IllegalStateException("Missing ballistic LoftHeight")
                        require(loft.isFinite() && loft in 16.0..256.0)
                    }
                }
            }
        }

        json.get("MassKg")?.let {
            val v = it.asDouble
            require(v.isFinite() && v in 0.01..50000.0)
        }
        json.get("SelectionMassKg")?.let { el ->
            val v = el.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asDouble
            require(v != null && v.isFinite() && v in 0.01..50000.0)
            require((json.get("MaxPerPylon")?.asInt ?: 1) == (json.get("FixedRackCount")?.asInt ?: 1)) {
                "SelectionMassKg describes one complete fixed option, not a selectable quantity."
            }
        }
        requireTntEquivalent(json.get("TntEquivalentKg"))
        json.getAsJsonObject("Flight")?.let { requireTntEquivalent(it.get("TntEquivalentKg")) }

        json.getAsJsonObject("Bomb")?.let { bomb ->
            require(category == "BOMB")
            requireTntEquivalent(bomb.get("TntEquivalentKg"))
            val mode = bomb.get("Mode")?.asString
            require(mode in setOf("DUMB", "LASER", "GPS", "TV"))
            require((mode == "TV") == json.has("Guidance"))
            if (mode == "TV") {
                require(json.getAsJsonObject("Guidance")?.get("Presentation")?.asString == "TV")
            }
            bomb.get("Retarder")?.let { retarderEl ->
                require(retarderEl.isJsonObject && mode == "DUMB")
                require(!bomb.has("Cluster") && !bomb.has("Penetrator"))
                require(bomb.get("DragMultiplier")?.asDouble == 0.0) {
                    "SI retarder cannot stack legacy horizontal drag"
                }
                require(abs(AircraftBombRetarder.parse(retarderEl.asJsonObject).massKg - json.get("MassKg").asDouble) <= 1.0E-6)
            }
            if (!bomb.has("Retarder")) {
                AircraftBombRetarder.resolveFromBomb(json, bomb)
            }
            for ((key, range) in mapOf(
                "LiftToDrag" to 0.5..20.0,
                "BestGlideSpeed" to 1.0..40.0,
                "MaxG" to 0.5..10.0,
            )) {
                bomb.get(key)?.let { el ->
                    val v = el.asDouble
                    require(v.isFinite() && v in range)
                }
            }
            bomb.getAsJsonObject("Penetrator")?.let { pen ->
                require(pen.entrySet().map { it.key }.toSet() == setOf("MaxDepthBlocks", "MaxBlockHardness", "FuzeDelayTicks"))
                require(pen.get("MaxDepthBlocks").asBigDecimal.intValueExact() in 1..8)
                require(pen.get("FuzeDelayTicks").asBigDecimal.intValueExact() in 1..20)
                val hardness = pen.get("MaxBlockHardness").asDouble
                require(hardness.isFinite() && hardness in 0.1..50.0)
            }
            val cluster = bomb.getAsJsonObject("Cluster")
            if (cluster != null) {
                require(mode == "DUMB")
                require(bomb.get("BlastRadius")?.asDouble == 0.0 && bomb.get("BlastDamage")?.asDouble == 0.0)
                val requiredKeys = setOf("Count", "ReleaseHeight", "SpreadSpeed", "BombletDamage", "BombletRadius", "LifetimeTicks")
                val optionalKeys = setOf("Mode", "BombletProfile", "SensorRadius", "SensorShots", "SensorProjectileProfile", "BombletTntEquivalentKg")
                val clusterKeys = cluster.entrySet().map { it.key }.toSet()
                require(clusterKeys.containsAll(requiredKeys) && clusterKeys.all { it in requiredKeys || it in optionalKeys })
                val clusterMode = cluster.get("Mode")?.asString ?: "HE"
                require(clusterMode in setOf("HE", "HEAT", "SENSOR_FUZED"))
                require((clusterMode == "HEAT") == cluster.has("BombletProfile"))
                require((clusterMode == "SENSOR_FUZED") == cluster.has("SensorProjectileProfile"))
                require((clusterMode == "SENSOR_FUZED") == (cluster.has("SensorRadius") && cluster.has("SensorShots")))
                for (key in listOf("BombletProfile", "SensorProjectileProfile")) {
                    cluster.get(key)?.let { require(ResourceLocation.tryParse(it.asString) != null) }
                }
                if (clusterMode == "SENSOR_FUZED") {
                    val sr = cluster.get("SensorRadius").asDouble
                    require(sr.isFinite() && sr in 2.0..16.0)
                    require(cluster.get("SensorShots").asBigDecimal.intValueExact() in 1..4)
                }
                if (clusterMode != "HE") {
                    require(cluster.get("BombletDamage").asDouble == 0.0)
                }
                requireTntEquivalent(cluster.get("BombletTntEquivalentKg"))
                require(cluster.get("Count").asBigDecimal.intValueExact() in 1..256)
                require(cluster.get("LifetimeTicks").asBigDecimal.intValueExact() in 20..200)
                for ((key, range) in mapOf(
                    "ReleaseHeight" to 2.0..32.0,
                    "SpreadSpeed" to 0.0..1.0,
                    "BombletDamage" to 0.0..2000.0,
                    "BombletRadius" to 0.1..8.0,
                )) {
                    val v = cluster.get(key).asDouble
                    require(v.isFinite() && v in range)
                }
            }
            for ((key, range) in mapOf(
                "Gravity" to 0.01..1.0,
                "DragMultiplier" to 0.0..20.0,
                "TurnDegreesPerTick" to 0.0..15.0,
                "BlastRadius" to if (cluster == null) 1.0..64.0 else 0.0..0.0,
                "BlastDamage" to if (cluster == null) 1.0..5000.0 else 0.0..0.0,
            )) {
                val v = bomb.get(key)?.asDouble ?: throw IllegalStateException("Missing bomb $key")
                require(v.isFinite() && v in range)
            }
        }

        json.get("Capacity")?.let { require(it.asInt in 1..10000) }
        json.get("MaxPerPylon")?.let { require(it.asBigDecimal.intValueExact() in 1..12) }
        json.get("FixedRackCount")?.let { fixedEl ->
            val fixed = fixedEl.asBigDecimal.intValueExact()
            val cap = json.get("Capacity")?.asInt ?: 1
            require(
                category in AircraftPylonRacks.AUTHORED_FIXED_RACK_CATEGORIES &&
                    (cap == 1 || (category in AircraftPylonRacks.MULTI_ROUND_FIXED_RACK_CATEGORIES && cap >= 1))
            )
            require(fixed in 2..12 && fixed <= (json.get("MaxPerPylon")?.asInt ?: 1))
        }
        json.get("RackSpacing")?.let { spacingEl ->
            val v = requireNotNull(vector(spacingEl))
            require(v.x in 0.1..4.0 && v.y in 0.0..4.0 && v.z in 0.0..8.0)
        }
        json.get("RackColumns")?.let { colsEl ->
            require(json.has("FixedRackCount"))
            require(colsEl.asBigDecimal.intValueExact() in 1..json.get("FixedRackCount").asInt)
        }
        json.get("RackMassKg")?.let { rackMassEl ->
            require(json.has("FixedRackCount"))
            val v = rackMassEl.asDouble
            require(v.isFinite() && v in 0.0..2000.0)
        }
        json.get("Scale")?.let { scaleEl ->
            val v = scaleEl.asDouble
            require(v.isFinite() && v in 0.001..32.0)
        }
        json.get("OneSided")?.let { oneSidedEl ->
            require(
                oneSidedEl.isJsonPrimitive &&
                    oneSidedEl.asJsonPrimitive.isBoolean &&
                    category in ONE_SIDED_ALLOWED
            ) { "OneSided is a boolean on a sensor, ECM or visual-only store" }
        }

        AircraftStoreMountAnchor.validate(json)
        AircraftStoreAttachment.validateStore(json)
        AircraftStoreLaunchDirection.validateStore(json)
        AircraftTargetingPods.validateStore(json)
        AircraftElectronicSupport.validateStore(json)
        AircraftEcmPods.validateStore(json)
        AircraftExternalFuelTanks.validateStore(json)
        AircraftAntiRadiation.validateStore(json)
        AircraftGunTurrets.validateStore(json)

        json.get("ModelForward")?.let { mf ->
            require(
                json.has("Model") &&
                    mf.isJsonPrimitive &&
                    mf.asJsonPrimitive.isString &&
                    mf.asString in AircraftStoreModelForward.values
            ) { "ModelForward must be -Z or +Z for a modeled store" }
        }
        json.get("LaunchOffset")?.let { offsetEl ->
            val v = vector(offsetEl)
            require(v != null && v.length() <= 8.0)
        }
    }

    private fun validateAircraft(json: JsonObject) {
        fun names(key: String) {
            val a = json.getAsJsonArray(key) ?: JsonArray()
            require(a.size() <= 64 && a.all { it.asString.length in 1..128 })
        }

        names("BuiltInWeapons")
        names("SuspendedWeapons")
        json.get("AllowUniversalStores")?.let { require(it.isJsonPrimitive && it.asJsonPrimitive.isBoolean) }
        AircraftHelmetSight.validateSight(json)

        json.get("MaxPayloadKg")?.let {
            val v = it.asDouble
            require(v.isFinite() && v in 0.0..100000.0)
        }
        json.get("MaxPylonMassKg")?.let {
            val v = it.asDouble
            require(v.isFinite() && v in 0.1..100000.0)
        }
        json.get("MaxWeaponsPerPylon")?.let {
            require(it.asBigDecimal.intValueExact() in 1..12)
        }

        val pairs = json.getAsJsonArray("Pairs") ?: JsonArray()
        val singles = json.getAsJsonArray("Singles") ?: JsonArray()
        require(pairs.size() + singles.size() <= MAX_MOUNTS)
        require(pairs.all { !it.asJsonObject.has("Position") })
        require(singles.all { it.asJsonObject.has("Position") })

        val sharedAdapters = AircraftStoreAttachment.sharedAdapters(json)
        val sharedPylonAdapters = AircraftStoreAttachment.sharedPylonAdapters(json)
        val ids = LinkedHashSet<String>()
        val idRegex = Regex("[a-zA-Z0-9_.-]{1,48}")

        for (mount in mounts(json)) {
            val id = mount.get("Id").asString
            require(idRegex.matches(id) && ids.add(id))
            val name = mount.get("Name")?.asString
            require(name != null && name.isNotBlank() && name.length <= 64)
            val positions = mountPositions(mount)
            AircraftMountSweep.decode(mount, positions.size)
            AircraftStoreAttachment.validateMount(mount, sharedAdapters, sharedPylonAdapters)

            mount.get("Internal")?.let { internalEl ->
                require(internalEl.isJsonPrimitive && internalEl.asJsonPrimitive.isBoolean && mount.has("Position"))
                if (internalEl.asBoolean) {
                    val limit = mount.get("MaxPylonMassKg")?.asDouble
                    require(limit != null && limit.isFinite())
                }
            }
            mount.get(ONE_SIDED_POSITION)?.let { posEl ->
                require(
                    mount.has("Left") &&
                        posEl.isJsonPrimitive &&
                        posEl.asJsonPrimitive.isString &&
                        posEl.asString in setOf("Left", "Right")
                ) { "OneSidedPosition is Left or Right on a paired mount" }
            }
            mount.get(MIRROR)?.let { mirrorEl ->
                require(
                    mount.has("Position") &&
                        mount.get("Internal")?.asBoolean != true &&
                        mirrorEl.isJsonPrimitive &&
                        mirrorEl.asJsonPrimitive.isString &&
                        mirrorEl.asString != id
                ) { "Mirror names another external single mount" }
            }
            mount.get("RequiresRetractedGear")?.let {
                require(it.isJsonPrimitive && it.asJsonPrimitive.isBoolean) {
                    "RequiresRetractedGear must be true or false"
                }
            }
            mount.get("QuantitySelectable")?.let { qs ->
                require(qs.isJsonPrimitive && qs.asJsonPrimitive.isBoolean)
                require(!qs.asBoolean || mount.get("Internal")?.asBoolean == true)
            }
            mount.get("MaxWeaponsPerPylon")?.let {
                require(it.asBigDecimal.intValueExact() in 1..12)
            }
            mount.get("MaxPylonMassKg")?.let {
                val v = it.asDouble
                require(v.isFinite() && v in 0.1..100000.0)
            }

            val allowed = mount.getAsJsonArray("AllowedStores") ?: JsonArray()
            require(allowed.size() <= MAX_STORES_PER_MOUNT && allowed.all {
                it.asString.length <= 128 && ResourceLocation.tryParse(it.asString) != null
            })

            mount.get("WeaponId")?.let { require(it.asString.length in 1..128) }
            mount.get("WeaponChannel")?.let { require(it.asString == mount.get("WeaponId")?.asString) }

            mount.getAsJsonObject("NativeWeaponIds")?.let { nativeIds ->
                require(nativeIds.size() <= MAX_STORES_PER_MOUNT)
                for ((storeKey, entry) in nativeIds.entrySet()) {
                    val weaponNames = if (entry.isJsonArray) {
                        entry.asJsonArray.map { it.asString }
                    } else {
                        listOf(entry.asString)
                    }
                    require(
                        allowed.any { it.asString == storeKey } &&
                            weaponNames.size in 1..32 &&
                            weaponNames.distinct().size == weaponNames.size
                    )
                    val suspended = json.getAsJsonArray("SuspendedWeapons")
                    for (weaponName in weaponNames) {
                        require(weaponName.length in 1..128)
                        require(suspended != null && suspended.any { it.asString == weaponName })
                    }
                }
            }
        }

        for (mount in mounts(json)) {
            val exclusive = mount.getAsJsonArray("ExclusiveWith") ?: continue
            require(exclusive.size() <= 31 && exclusive.map { it.asString }.distinct().size == exclusive.size())
            require(exclusive.all { it.asString in ids && it.asString != mount.get("Id").asString })
        }

        val singleIds = mounts(json).filter { it.has("Position") }.map { it.get("Id").asString }.toSet()
        for (mount in mounts(json)) {
            mount.get(MIRROR)?.let {
                require(it.asString in singleIds) { "Mirror names an unknown single mount" }
            }
        }

        loadoutRules(json)
        val allowedByMount = mounts(json).associate { m ->
            m.get("Id").asString to (m.getAsJsonArray("AllowedStores")?.map { it.asString }?.toSet() ?: emptySet())
        }
        json.getAsJsonObject("LoadoutRules")?.let { rulesObj ->
            for ((key, targetsKey) in listOf("Requires" to "AllOf", "Excludes" to "With")) {
                val list = rulesObj.getAsJsonArray(key) ?: JsonArray()
                for (entryEl in list) {
                    val ruleObj = entryEl.asJsonObject
                    val conditions = listOf(ruleObj.getAsJsonObject("When")) +
                        ruleObj.getAsJsonArray(targetsKey).map { it.asJsonObject }
                    for (cond in conditions) {
                        val condAllowed = allowedByMount.getValue(cond.get("Mount").asString)
                        require(cond.getAsJsonArray("Stores").all { it.asString in condAllowed }) {
                            "Loadout rule references a store not allowed at its station."
                        }
                    }
                }
            }
        }

        json.getAsJsonObject("Radar")?.let { radar ->
            val enabled = radar.get("Enabled")
            require(enabled != null && enabled.isJsonPrimitive && enabled.asJsonPrimitive.isBoolean)
            radar.get("Range")?.let {
                val r = it.asDouble
                require(r.isFinite() && r == floor(r) && r in 16.0..5000.0)
            }
        }

        json.getAsJsonObject("Pod")?.let { pod ->
            val pos = vector(pod.get("Position"))
            require(pos != null && pos.length() <= 128.0)
            require(!pod.get("Source")?.asString.isNullOrBlank())
            require(pod.get("YawLimit").asDouble in 0.0..180.0)
            val pitchMin = pod.get("PitchMin").asDouble
            val pitchMax = pod.get("PitchMax").asDouble
            require(pitchMin in -90.0..90.0 && pitchMin <= pitchMax && pitchMax <= 90.0)
            pod.get("MaxZoom")?.let {
                val z = it.asDouble
                require(z.isFinite() && z in 1.0..24.0)
            }
            pod.get("Range")?.let {
                val r = it.asDouble
                require(r.isFinite() && r in 1.0..8192.0)
            }
        }
    }

    @SubscribeEvent
    fun reload(event: AddReloadListenerEvent) {
        event.addListener(Listener(true))
        event.addListener(Listener(false))
    }

    private class Listener(private val isStore: Boolean) :
        SimpleJsonResourceReloadListener(Gson(), if (isStore) "sbw/aircraft_stores" else "sbw/aircraft_armaments") {

        override fun apply(
            input: Map<ResourceLocation, JsonElement>,
            resources: ResourceManager,
            profiler: ProfilerFiller,
        ) {
            val loaded = LinkedHashMap<ResourceLocation, JsonObject>()
            for ((id, value) in input) {
                try {
                    val obj = value.asJsonObject
                    validate(obj, isStore)
                    if (isStore) {
                        loaded[id] = obj.deepCopy()
                    } else {
                        val shared = AircraftStoreAttachment.sharedAdapters(obj)
                        validateNativePayloadBindings(obj, stores.mapKeys { it.key.toString() })
                        AircraftGunTurrets.validateArmament(obj) { storeId ->
                            ResourceLocation.tryParse(storeId)?.let { stores[it] }
                        }
                        for (mount in mounts(obj)) {
                            for ((storeId, adapter) in AircraftStoreAttachment.mountAdapters(mount, shared)) {
                                val storeObj = stores[ResourceLocation(storeId)]
                                    ?: throw IllegalArgumentException("Rack adapter store is missing: $storeId")
                                val fixed = storeObj.get("FixedRackCount")?.asInt ?: 1
                                require(adapter.stations.size == fixed) {
                                    "Rack adapter station count does not match $storeId."
                                }
                            }
                        }
                        val resolved = AircraftStoreAttachment.resolveSharedAdapters(obj)
                        val referencedIds = mounts(resolved).flatMap { m ->
                            m.getAsJsonArray("AllowedStores")?.map { it.asString } ?: emptyList()
                        }.toSet()
                        val totalChars = resolved.toString().length + referencedIds.sumOf { refId ->
                            ResourceLocation.tryParse(refId)?.let { stores[it]?.toString()?.length } ?: 0
                        }
                        require(totalChars <= MAX_CATALOGUE_CHARS) { "Aircraft catalogue exceeds snapshot budget" }
                        loaded[id] = resolved
                    }
                } catch (e: Exception) {
                    Mod.LOGGER.error(
                        "Invalid aircraft {} {}: {}",
                        if (isStore) "store" else "armament",
                        id,
                        e.message,
                    )
                }
            }
            if (isStore) {
                stores = loaded
            } else {
                aircraft = loaded
            }
            revision++
        }
    }
}
