package com.atsuishio.superbwarfare.data.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.Mod.Companion.loc
import com.atsuishio.superbwarfare.annotation.ServerOnly
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.*
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.vehicle.subdata.*
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify
import com.atsuishio.superbwarfare.serialization.kserializer.*
import com.atsuishio.superbwarfare.tools.toKxJson
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.jsonObject
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.minecraftforge.common.ForgeConfigSpec
import java.util.*
import kotlin.math.max

@Suppress("unused")
@Serializable
class DefaultVehicleData : IDBasedData<DefaultVehicleData> {
    @Transient
    @kotlinx.serialization.Transient
    private var id = ""

    @JvmField
    @Transient
    @kotlinx.serialization.Transient
    var isDefaultData: Boolean = true

    override fun getId(): String {
        return this.id
    }

    override fun setId(id: String) {
        this.id = id
    }

    @SerialName("MaxHealth")
    var maxHealth: Float = 50f

    @ServerOnly
    @SerialName("LethalDirectCaliberMm")
    var lethalDirectCaliberMm: Double? = null

    @ServerOnly
    @SerialName("RepairCooldown")
    var repairCooldown: Int = getConfigOrDefault(VehicleConfig.REPAIR_COOLDOWN)

    @ServerOnly
    @SerialName("RepairAmount")
    var repairAmount: Float = getConfigOrDefault(VehicleConfig.REPAIR_AMOUNT).toFloat()

    /**
     * 开始自动扣血时的血量比例
     */
    @ServerOnly
    @SerialName("SelfHurtPercent")
    var selfHurtPercent: Float = 0.1f

    /**
     * 自动扣血每tick扣血量
     */
    @ServerOnly
    @SerialName("SelfHurtAmount")
    var selfHurtAmount: Float = 0.1f

    @SerialName("MaxEnergy")
    var maxEnergy: Int = Int.MAX_VALUE

    @SerialName("OBB")
    var obb: MutableList<OBBInfo> = mutableListOf()

    @SerialName("AircraftDamageLayout")
    var aircraftDamageLayout: AircraftDamageLayout? = null

    @SerialName("AircraftTerrainContact")
    var aircraftTerrainContact: AircraftTerrainContact? = null

    @SerialName("AircraftSurfaceModules")
    var aircraftSurfaceModules: List<AircraftSurfaceModuleInfo> = emptyList()

    @SerialName("AircraftSurfaceTransforms")
    var aircraftSurfaceTransforms: Map<String, AircraftSurfaceTransform> = emptyMap()

    @SerialName("Attachments")
    var attachments: MutableMap<String, VehicleAttachmentInfo> = linkedMapOf()

    @SerialName("RoofCoaxPitch")
    var roofCoaxPitch: VehicleRoofCoaxPitchFrame? = null

    @SerialName("Ags30Pitch")
    var ags30Pitch: VehicleAgs30PitchFrame? = null

    @SerialName("Seats")
    private var seats: ObjectToList<SeatInfo>? = ObjectToList()

    @Transient
    @kotlinx.serialization.Transient
    private var seatListView: SeatListView? = null

    fun seats(): MutableList<SeatInfo> {
        val owner = seats ?: return mutableListOf()
        val source = owner.list
        val cached = seatListView
        if (cached != null && cached.source === source) {
            return cached.view
        }
        return SeatListView(source).also { seatListView = it }.view
    }

    @SerialName("WeaponPairs")
    var weaponPairs: ObjectToList<VehicleWeaponPairData> = ObjectToList()

    @SerialName("UpStep")
    var upStep: Float = 0f

    @JvmField
    @SerialName("TrackDistanceMultiply")
    var trackDistanceMultiply: Double = 1.0

    @SerialName("KeepChunkLoaded")
    var keepChunkLoaded: Boolean = true

    @ServerOnly
    @SerialName("ParkingBrakeWhenUnoccupied")
    var parkingBrakeWhenUnoccupied: Boolean = false

    @SerialName("MouseSensitivity")
    var mouseSensitivity: Double = 0.4

    @SerialName("PassengerRenderScale")
    var passengerRenderScale: Float = 1f

    @SerialName("AllowFreeCam")
    var allowFreeCam: Boolean = false

    @SerialName("HasDecoy")
    var hasDecoy: Boolean = false

    @SerialName("Countermeasures")
    var countermeasures: AircraftCountermeasureDefinition? = null

    @JvmField
    @ServerOnly
    @SerialName("ApplyDefaultDamageModifiers")
    var applyDefaultDamageModifiers: Boolean = true

    @ServerOnly
    @SerialName("LightlyArmored")
    var lightlyArmored: Boolean = false

    @SerialName("DamageClass")
    var damageClass: String? = null

    @ServerOnly
    @SerialName("DeathChargeKg")
    var deathChargeKg: Double = 0.0

    @SerialName("Afterburner")
    var afterburner: Boolean = false

    @ServerOnly
    @SerialName("SendHitParticles")
    var sendHitParticles: Boolean = true

    @JvmField
    @ServerOnly
    @SerialName("DamageModifiers")
    var damageModifiers: ObjectToList<StringToObject<DamageModify>> = ObjectToList()

    @ServerOnly
    @SerialName("Mass")
    var mass: Float = 1f

    @ServerOnly
    @SerialName("DestroyInfo")
    var destroyInfo: DestroyInfo = DestroyInfo()

    @SerialName("SeekInfo")
    var seekInfo: SeekInfo? = null

    @SerialName("VehicleContainerType")
    var vehicleContainerType: VehicleContainerType = VehicleContainerType.MEDIUM

    @SerialName("HasUpgradeSlots")
    var hasUpgradeSlots: Boolean = false

    @SerialName("VehicleIcon")
    var vehicleIcon: SerializedResourceLocation = loc("textures/gun_icon/default_icon.png")

    @SerialName("ContainerIcon")
    var containerIcon: SerializedResourceLocation? = null

    @SerialName("HUDColor")
    var hudColor: ModColor = ModColor(0x66FF00)

    @SerialName("Type")
    var type: VehicleType = VehicleType.EMPTY

    @SerialName("EngineType")
    var engineType: EngineType = EngineType.EMPTY

    @ServerOnly
    @SerialName("DriveAuthority")
    var driveAuthority: Boolean = true

    @SerialName("EngineInfo")
    var engineInfo: SerializedGsonObject = JsonObject()

    // 引擎音效
    @SerialName("EngineSound")
    var engineSound: SerializedSoundEvent = SoundEvents.EMPTY

    @SerialName("EngineSoundMode")
    var engineSoundMode: VehicleLoopSoundMode = VehicleLoopSoundMode.NATIVE

    @SerialName("TrackSoundMode")
    var trackSoundMode: VehicleLoopSoundMode = VehicleLoopSoundMode.NATIVE

    @SerialName("CustomSoundProfileId")
    var customSoundProfileId: SerializedResourceLocation? = null

    // 喇叭音效
    @SerialName("HornSound")
    var hornSound: SerializedSoundEvent = SoundEvents.EMPTY

    // 第三人称视角
    @SerialName("ThirdPersonCameraPos")
    var thirdPersonCameraPos: SerializedVec3 = Vec3(0.0, 1.0, 3.0)

    @SerialName("HasLowHealthWarning")
    var hasLowHealthWarning: Boolean = true

    @SerialName("RotateOffsetHeight")
    var rotateOffsetHeight: Float = 0f

    @SerialName("Weapons")
    private var weapons: MutableMap<String, SerializedGsonObject> = mutableMapOf()

    @Transient
    @kotlinx.serialization.Transient
    private var processedWeapons: MutableMap<String, DefaultGunData>? = null

    fun weapons(): MutableMap<String, DefaultGunData> {
        if (processedWeapons != null) return processedWeapons!!

        val map = hashMapOf<String, DefaultGunData>()

        for (entry in weapons.entries) {
            val value = resolveWeaponTemplate(weapons, entry.value)
            val gunData = try {
                DataLoader.JSON.decodeFromJsonElement(
                    DefaultGunData.serializer(),
                    value.asJsonObject.toKxJson(),
                )
            } catch (e: Exception) {
                Mod.LOGGER.error("Skipping malformed weapon '${entry.key}' for vehicle '${this.id}'", e)
                continue
            }

            if (type !in setOf(VehicleType.AIRPLANE, VehicleType.HELICOPTER, VehicleType.DRONE, VehicleType.BOAT)) {
                gunData.overheatEnabled = false
                gunData.heatPerShoot = 0.0
            }

            map[entry.key] = gunData
        }

        processedWeapons = Collections.unmodifiableMap(map)
        return processedWeapons!!
    }

    fun weaponJson(): Map<String, kotlinx.serialization.json.JsonObject> {
        return weapons.mapValues { (_, own) ->
            resolveWeaponTemplate(weapons, own).toKxJson().jsonObject
        }
    }

    /**
     * 碰撞等级，范围是0~4
     * 0 - 无法撞坏方块
     * 1 - 允许撞坏软方块
     * 2 - 允许撞坏普通方块
     * 3 - 允许撞坏硬方块
     * 4 - 允许野兽撞击模式
     */
    @SerialName("CollisionLevel")
    var collisionLevel: CollisionLevel = CollisionLevel()

    // 主武器位
    @SerialName("TurretPos")
    var turretPos: SerializedVec3? = null

    @SerialName("TurretTurnSpeed")
    var turretTurnSpeed: SerializedVec2 = Vec2(5f, 5f)

    @SerialName("TurretYawRange")
    var turretYawRange: SerializedVec2 = Vec2(-514f, 514f)

    @SerialName("TurretPitchRange")
    var turretPitchRange: SerializedVec2 = Vec2(-10f, 30f)

    @SerialName("HullAimTraverseSpeed")
    var hullAimTraverseSpeed: Float = 0f

    @SerialName("TurretControllerIndex")
    var turretControllerIndex: Int = 0

    @SerialName("TurretCustomPitch")
    var turretCustomPitch: Float = 0f

    @SerialName("HudType")
    var hudType: String = "@Empty"

    @SerialName("BarrelPos")
    var barrelPos: SerializedVec3 = Vec3.ZERO

    // 乘客位武器
    @SerialName("PassengerWeaponStationPos")
    var passengerWeaponStationPos: SerializedVec3? = null

    @SerialName("PassengerWeaponStationBarrelPos")
    var passengerWeaponStationBarrelPos: SerializedVec3 = Vec3.ZERO

    @SerialName("PassengerWeaponStationBinding")
    var passengerWeaponStationBinding: PassengerWeaponStationBinding? = null

    @SerialName("PassengerWeaponStationTurnSpeed")
    var passengerWeaponStationTurnSpeed: SerializedVec2 = Vec2(5f, 5f)

    @SerialName("PassengerWeaponStationYawRange")
    var passengerWeaponStationYawRange: SerializedVec2 = Vec2(-514f, 514f)

    @SerialName("PassengerWeaponStationPitchRange")
    var passengerWeaponStationPitchRange: SerializedVec2 = Vec2(-10f, 30f)

    @SerialName("PassengerWeaponStationControllerIndex")
    var passengerWeaponStationControllerIndex: Int = 1

    @SerialName("RemoteWeaponStation")
    var remoteWeaponStation: Boolean = false

    @SerialName("HasCCIP")
    var hasCCIP: Boolean = false

    @SerialName("HasFCS")
    var hasFCS: Boolean = false

    @SerialName("HasERA")
    var hasERA: Boolean = false

    @SerialName("OpticalZoomRange")
    var opticalZoomRange: SerializedVec2 = Vec2(2f, 12f)

    @SerialName("HasNVD")
    var hasNVD: Boolean = false

    @SerialName("HasTVD")
    var hasTVD: Boolean = false

    @SerialName("HasAutoloader")
    var hasAutoloader: Boolean = false

    @SerialName("Fires")
    var fires: MutableList<String> = mutableListOf()

    @JvmField
    @SerialName("UsePassengerCreativeAmmoBox")
    var usePassengerCreativeAmmoBox: Boolean = true

    @SerialName("Gravity")
    var gravity: Double = 0.06

    @SerialName("TerrainCompat")
    var terrainCompat: MutableList<SerializedVec3> = mutableListOf()

    @SerialName("TerrainCompatRotateRate")
    var terrainCompatRotateRate: Float = 1f

    @SerialName("TerrainCompatFitPlane")
    var terrainCompatFitPlane: Boolean = false

    // 受惯性影响的旋转幅度
    @SerialName("InertiaRotateRate")
    var inertiaRotateRate: Float = 0f

    override fun limit() {
        AircraftSurfaceModules.validate(this)
        aircraftTerrainContact?.let {
            require(it.valid()) { "AircraftTerrainContact requires two finite nonempty boxes" }
        }
        this.maxHealth = max(this.maxHealth, 0f)
        this.repairCooldown = max(this.repairCooldown, 0)
        this.maxEnergy = max(this.maxEnergy, 0)
        if (this.obb.isEmpty() && this.aircraftTerrainContact != null) {
            this.obb = this.aircraftTerrainContact!!.collisionObbs()
        }
        this.obb = this.obb.map {
            it.limit()
            it
        }.toMutableList()

        this.collisionLevel.level = this.collisionLevel.level.coerceIn(0, 4)
    }

    private class SeatListView(
        val source: MutableList<SeatInfo>,
    ) {
        val view: MutableList<SeatInfo> = Collections.unmodifiableList(source)
    }

    companion object {
        private const val SOUND_INFO = "SoundInfo"

        @JvmStatic
        fun resolveWeaponTemplate(weapons: Map<String, JsonObject>, own: JsonObject): JsonObject {
            var value = own.deepCopy()
            val primitive = value.get("Template")
            if (primitive is JsonPrimitive && primitive.isString) {
                value.remove("Template")
                val templateValue = weapons[primitive.asString]
                if (templateValue != null) {
                    val newValue = templateValue.deepCopy()
                    for (kv in value.entrySet()) {
                        newValue.add(kv.key, kv.value)
                    }
                    val templateSound = templateValue.get(SOUND_INFO)
                    val ownSound = value.get(SOUND_INFO)
                    if (templateSound is JsonObject && ownSound is JsonObject) {
                        val merged = templateSound.deepCopy()
                        for (kv in ownSound.entrySet()) {
                            merged.add(kv.key, kv.value.deepCopy())
                        }
                        newValue.add(SOUND_INFO, merged)
                    }
                    value = newValue
                }
            }
            return value
        }

        private fun <T> getConfigOrDefault(config: ForgeConfigSpec.ConfigValue<T>): T {
            return try {
                config.get()
            } catch (exception: Exception) {
                config.getDefault()
            }
        }
    }
}
