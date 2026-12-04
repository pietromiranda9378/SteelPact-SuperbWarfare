package com.atsuishio.superbwarfare.data.vehicle;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.annotation.ServerOnly;
import com.atsuishio.superbwarfare.api.aircraft.AircraftSurfaceModules;
import com.atsuishio.superbwarfare.config.server.VehicleConfig;
import com.atsuishio.superbwarfare.data.DataLoader;
import com.atsuishio.superbwarfare.data.IDBasedData;
import com.atsuishio.superbwarfare.data.ModColor;
import com.atsuishio.superbwarfare.data.ModColorSerializer;
import com.atsuishio.superbwarfare.data.ObjectToList;
import com.atsuishio.superbwarfare.data.StringToObject;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceModuleInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceTransform;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainContact;
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel;
import com.atsuishio.superbwarfare.data.vehicle.subdata.DestroyInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponStationBinding;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeekInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleAgs30PitchFrame;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleAttachmentInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleContainerType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleLoopSoundMode;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleRoofCoaxPitchFrame;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleWeaponPairData;
import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify;
import com.atsuishio.superbwarfare.serialization.kserializer.GsonObjectSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.SoundEventSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec2Serializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import com.atsuishio.superbwarfare.tools.JsonUtil;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.Transient;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonElementKt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class DefaultVehicleData implements IDBasedData<DefaultVehicleData> {
   @NotNull
   public static final DefaultVehicleData.Companion Companion = new DefaultVehicleData.Companion(null);
   @NotNull
   private transient String id = "";
   @JvmField
   public transient boolean isDefaultData = true;
   private float maxHealth = 50.0F;
   @ServerOnly
   @Nullable
   private Double lethalDirectCaliberMm;
   @ServerOnly
   private int repairCooldown;
   @ServerOnly
   private float repairAmount;
   @ServerOnly
   private float selfHurtPercent;
   @ServerOnly
   private float selfHurtAmount;
   private int maxEnergy;
   @NotNull
   private List<OBBInfo> obb;
   @Nullable
   private AircraftDamageLayout aircraftDamageLayout;
   @Nullable
   private AircraftTerrainContact aircraftTerrainContact;
   @NotNull
   private List<AircraftSurfaceModuleInfo> aircraftSurfaceModules;
   @NotNull
   private Map<String, AircraftSurfaceTransform> aircraftSurfaceTransforms;
   @NotNull
   private Map<String, VehicleAttachmentInfo> attachments;
   @Nullable
   private VehicleRoofCoaxPitchFrame roofCoaxPitch;
   @Nullable
   private VehicleAgs30PitchFrame ags30Pitch;
   @Nullable
   private ObjectToList<SeatInfo> seats;
   @Nullable
   private transient DefaultVehicleData.SeatListView seatListView;
   @NotNull
   private ObjectToList<VehicleWeaponPairData> weaponPairs;
   private float upStep;
   @JvmField
   public double trackDistanceMultiply;
   private boolean keepChunkLoaded;
   @ServerOnly
   private boolean parkingBrakeWhenUnoccupied;
   private double mouseSensitivity;
   private float passengerRenderScale;
   private boolean allowFreeCam;
   private boolean hasDecoy;
   @Nullable
   private AircraftCountermeasureDefinition countermeasures;
   @ServerOnly
   @JvmField
   public boolean applyDefaultDamageModifiers;
   @ServerOnly
   private boolean lightlyArmored;
   @Nullable
   private String damageClass;
   @ServerOnly
   private double deathChargeKg;
   private boolean afterburner;
   @ServerOnly
   private boolean sendHitParticles;
   @ServerOnly
   @JvmField
   @NotNull
   public ObjectToList<StringToObject<DamageModify>> damageModifiers;
   @ServerOnly
   private float mass;
   @ServerOnly
   @NotNull
   private DestroyInfo destroyInfo;
   @Nullable
   private SeekInfo seekInfo;
   @NotNull
   private VehicleContainerType vehicleContainerType;
   private boolean hasUpgradeSlots;
   @NotNull
   private ResourceLocation vehicleIcon;
   @Nullable
   private ResourceLocation containerIcon;
   @NotNull
   private ModColor hudColor;
   @NotNull
   private VehicleType type;
   @NotNull
   private EngineType engineType;
   @ServerOnly
   private boolean driveAuthority;
   @NotNull
   private JsonObject engineInfo;
   @NotNull
   private SoundEvent engineSound;
   @NotNull
   private VehicleLoopSoundMode engineSoundMode;
   @NotNull
   private VehicleLoopSoundMode trackSoundMode;
   @Nullable
   private ResourceLocation customSoundProfileId;
   @NotNull
   private SoundEvent hornSound;
   @NotNull
   private Vec3 thirdPersonCameraPos;
   private boolean hasLowHealthWarning;
   private float rotateOffsetHeight;
   @NotNull
   private Map<String, JsonObject> weapons;
   @Nullable
   private transient Map<String, DefaultGunData> processedWeapons;
   @NotNull
   private CollisionLevel collisionLevel;
   @Nullable
   private Vec3 turretPos;
   @NotNull
   private Vec2 turretTurnSpeed;
   @NotNull
   private Vec2 turretYawRange;
   @NotNull
   private Vec2 turretPitchRange;
   private float hullAimTraverseSpeed;
   private int turretControllerIndex;
   private float turretCustomPitch;
   @NotNull
   private String hudType;
   @NotNull
   private Vec3 barrelPos;
   @Nullable
   private Vec3 passengerWeaponStationPos;
   @NotNull
   private Vec3 passengerWeaponStationBarrelPos;
   @Nullable
   private PassengerWeaponStationBinding passengerWeaponStationBinding;
   @NotNull
   private Vec2 passengerWeaponStationTurnSpeed;
   @NotNull
   private Vec2 passengerWeaponStationYawRange;
   @NotNull
   private Vec2 passengerWeaponStationPitchRange;
   private int passengerWeaponStationControllerIndex;
   private boolean remoteWeaponStation;
   private boolean hasCCIP;
   private boolean hasFCS;
   private boolean hasERA;
   @NotNull
   private Vec2 opticalZoomRange;
   private boolean hasNVD;
   private boolean hasTVD;
   private boolean hasAutoloader;
   @NotNull
   private List<String> fires;
   @JvmField
   public boolean usePassengerCreativeAmmoBox;
   private double gravity;
   @NotNull
   private List<Vec3> terrainCompat;
   private float terrainCompatRotateRate;
   private boolean terrainCompatFitPlane;
   private float inertiaRotateRate;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;
   @NotNull
   private static final String SOUND_INFO = "SoundInfo";

   public DefaultVehicleData() {
      Object var10001 = Companion.getConfigOrDefault((ConfigValue)VehicleConfig.REPAIR_COOLDOWN);
      Intrinsics.checkNotNullExpressionValue(var10001, "access$getConfigOrDefault(...)");
      this.repairCooldown = ((Number)var10001).intValue();
      this.repairAmount = (float)Companion.<Number>getConfigOrDefault((ConfigValue<Number>)VehicleConfig.REPAIR_AMOUNT).doubleValue();
      this.selfHurtPercent = 0.1F;
      this.selfHurtAmount = 0.1F;
      this.maxEnergy = Integer.MAX_VALUE;
      this.obb = new ArrayList<>();
      this.aircraftSurfaceModules = CollectionsKt.emptyList();
      this.aircraftSurfaceTransforms = MapsKt.emptyMap();
      this.attachments = new LinkedHashMap<>();
      this.seats = new ObjectToList<>();
      this.weaponPairs = new ObjectToList<>();
      this.trackDistanceMultiply = 1.0;
      this.keepChunkLoaded = true;
      this.mouseSensitivity = 0.4;
      this.passengerRenderScale = 1.0F;
      this.applyDefaultDamageModifiers = true;
      this.sendHitParticles = true;
      this.damageModifiers = new ObjectToList<>();
      this.mass = 1.0F;
      this.destroyInfo = new DestroyInfo();
      this.vehicleContainerType = VehicleContainerType.MEDIUM;
      this.vehicleIcon = Mod.Companion.loc("textures/gun_icon/default_icon.png");
      this.hudColor = new ModColor(6749952);
      this.type = VehicleType.EMPTY;
      this.engineType = EngineType.EMPTY;
      this.driveAuthority = true;
      this.engineInfo = new JsonObject();
      var10001 = SoundEvents.EMPTY;
      Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
      this.engineSound = (SoundEvent)var10001;
      this.engineSoundMode = VehicleLoopSoundMode.NATIVE;
      this.trackSoundMode = VehicleLoopSoundMode.NATIVE;
      var10001 = SoundEvents.EMPTY;
      Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
      this.hornSound = (SoundEvent)var10001;
      this.thirdPersonCameraPos = new Vec3(0.0, 1.0, 3.0);
      this.hasLowHealthWarning = true;
      this.weapons = new LinkedHashMap<>();
      this.collisionLevel = new CollisionLevel();
      this.turretTurnSpeed = new Vec2(5.0F, 5.0F);
      this.turretYawRange = new Vec2(-514.0F, 514.0F);
      this.turretPitchRange = new Vec2(-10.0F, 30.0F);
      this.hudType = "@Empty";
      var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.barrelPos = (Vec3)var10001;
      var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.passengerWeaponStationBarrelPos = (Vec3)var10001;
      this.passengerWeaponStationTurnSpeed = new Vec2(5.0F, 5.0F);
      this.passengerWeaponStationYawRange = new Vec2(-514.0F, 514.0F);
      this.passengerWeaponStationPitchRange = new Vec2(-10.0F, 30.0F);
      this.passengerWeaponStationControllerIndex = 1;
      this.opticalZoomRange = new Vec2(2.0F, 12.0F);
      this.fires = new ArrayList<>();
      this.usePassengerCreativeAmmoBox = true;
      this.gravity = 0.06;
      this.terrainCompat = new ArrayList<>();
      this.terrainCompatRotateRate = 1.0F;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getId$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void isDefaultData$annotations() {
   }

   @NotNull
   @Override
   public String getId() {
      return this.id;
   }

   @Override
   public void setId(@NotNull String id) {
      Intrinsics.checkNotNullParameter(id, "id");
      this.id = id;
   }

   public final float getMaxHealth() {
      return this.maxHealth;
   }

   public final void setMaxHealth(float var1) {
      this.maxHealth = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxHealth")
   public static void getMaxHealth$annotations() {
   }

   @Nullable
   public final Double getLethalDirectCaliberMm() {
      return this.lethalDirectCaliberMm;
   }

   public final void setLethalDirectCaliberMm(@Nullable Double var1) {
      this.lethalDirectCaliberMm = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("LethalDirectCaliberMm")
   public static void getLethalDirectCaliberMm$annotations() {
   }

   public final int getRepairCooldown() {
      return this.repairCooldown;
   }

   public final void setRepairCooldown(int var1) {
      this.repairCooldown = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RepairCooldown")
   public static void getRepairCooldown$annotations() {
   }

   public final float getRepairAmount() {
      return this.repairAmount;
   }

   public final void setRepairAmount(float var1) {
      this.repairAmount = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RepairAmount")
   public static void getRepairAmount$annotations() {
   }

   public final float getSelfHurtPercent() {
      return this.selfHurtPercent;
   }

   public final void setSelfHurtPercent(float var1) {
      this.selfHurtPercent = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SelfHurtPercent")
   public static void getSelfHurtPercent$annotations() {
   }

   public final float getSelfHurtAmount() {
      return this.selfHurtAmount;
   }

   public final void setSelfHurtAmount(float var1) {
      this.selfHurtAmount = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SelfHurtAmount")
   public static void getSelfHurtAmount$annotations() {
   }

   public final int getMaxEnergy() {
      return this.maxEnergy;
   }

   public final void setMaxEnergy(int var1) {
      this.maxEnergy = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxEnergy")
   public static void getMaxEnergy$annotations() {
   }

   @NotNull
   public final List<OBBInfo> getObb() {
      return this.obb;
   }

   public final void setObb(@NotNull List<OBBInfo> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.obb = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("OBB")
   public static void getObb$annotations() {
   }

   @Nullable
   public final AircraftDamageLayout getAircraftDamageLayout() {
      return this.aircraftDamageLayout;
   }

   public final void setAircraftDamageLayout(@Nullable AircraftDamageLayout var1) {
      this.aircraftDamageLayout = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AircraftDamageLayout")
   public static void getAircraftDamageLayout$annotations() {
   }

   @Nullable
   public final AircraftTerrainContact getAircraftTerrainContact() {
      return this.aircraftTerrainContact;
   }

   public final void setAircraftTerrainContact(@Nullable AircraftTerrainContact var1) {
      this.aircraftTerrainContact = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AircraftTerrainContact")
   public static void getAircraftTerrainContact$annotations() {
   }

   @NotNull
   public final List<AircraftSurfaceModuleInfo> getAircraftSurfaceModules() {
      return this.aircraftSurfaceModules;
   }

   public final void setAircraftSurfaceModules(@NotNull List<AircraftSurfaceModuleInfo> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.aircraftSurfaceModules = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AircraftSurfaceModules")
   public static void getAircraftSurfaceModules$annotations() {
   }

   @NotNull
   public final Map<String, AircraftSurfaceTransform> getAircraftSurfaceTransforms() {
      return this.aircraftSurfaceTransforms;
   }

   public final void setAircraftSurfaceTransforms(@NotNull Map<String, AircraftSurfaceTransform> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.aircraftSurfaceTransforms = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AircraftSurfaceTransforms")
   public static void getAircraftSurfaceTransforms$annotations() {
   }

   @NotNull
   public final Map<String, VehicleAttachmentInfo> getAttachments() {
      return this.attachments;
   }

   public final void setAttachments(@NotNull Map<String, VehicleAttachmentInfo> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.attachments = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Attachments")
   public static void getAttachments$annotations() {
   }

   @Nullable
   public final VehicleRoofCoaxPitchFrame getRoofCoaxPitch() {
      return this.roofCoaxPitch;
   }

   public final void setRoofCoaxPitch(@Nullable VehicleRoofCoaxPitchFrame var1) {
      this.roofCoaxPitch = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RoofCoaxPitch")
   public static void getRoofCoaxPitch$annotations() {
   }

   @Nullable
   public final VehicleAgs30PitchFrame getAgs30Pitch() {
      return this.ags30Pitch;
   }

   public final void setAgs30Pitch(@Nullable VehicleAgs30PitchFrame var1) {
      this.ags30Pitch = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Ags30Pitch")
   public static void getAgs30Pitch$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Seats")
   private static void getSeats$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getSeatListView$annotations() {
   }

   @NotNull
   public final List<SeatInfo> seats() {
      if (this.seats == null) {
         return new ArrayList<>();
      } else {
         ObjectToList owner = this.seats;
         List source = owner.list;
         DefaultVehicleData.SeatListView cached = this.seatListView;
         if (cached != null && cached.getSource() == source) {
            return cached.getView();
         } else {
            DefaultVehicleData.SeatListView var4 = new DefaultVehicleData.SeatListView(source);
            int $i$a$_also_DefaultVehicleData$seats$1 = 0;
            this.seatListView = var4;
            return var4.getView();
         }
      }
   }

   @NotNull
   public final ObjectToList<VehicleWeaponPairData> getWeaponPairs() {
      return this.weaponPairs;
   }

   public final void setWeaponPairs(@NotNull ObjectToList<VehicleWeaponPairData> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.weaponPairs = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("WeaponPairs")
   public static void getWeaponPairs$annotations() {
   }

   public final float getUpStep() {
      return this.upStep;
   }

   public final void setUpStep(float var1) {
      this.upStep = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("UpStep")
   public static void getUpStep$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TrackDistanceMultiply")
   public static void getTrackDistanceMultiply$annotations() {
   }

   public final boolean getKeepChunkLoaded() {
      return this.keepChunkLoaded;
   }

   public final void setKeepChunkLoaded(boolean var1) {
      this.keepChunkLoaded = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("KeepChunkLoaded")
   public static void getKeepChunkLoaded$annotations() {
   }

   public final boolean getParkingBrakeWhenUnoccupied() {
      return this.parkingBrakeWhenUnoccupied;
   }

   public final void setParkingBrakeWhenUnoccupied(boolean var1) {
      this.parkingBrakeWhenUnoccupied = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ParkingBrakeWhenUnoccupied")
   public static void getParkingBrakeWhenUnoccupied$annotations() {
   }

   public final double getMouseSensitivity() {
      return this.mouseSensitivity;
   }

   public final void setMouseSensitivity(double var1) {
      this.mouseSensitivity = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MouseSensitivity")
   public static void getMouseSensitivity$annotations() {
   }

   public final float getPassengerRenderScale() {
      return this.passengerRenderScale;
   }

   public final void setPassengerRenderScale(float var1) {
      this.passengerRenderScale = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PassengerRenderScale")
   public static void getPassengerRenderScale$annotations() {
   }

   public final boolean getAllowFreeCam() {
      return this.allowFreeCam;
   }

   public final void setAllowFreeCam(boolean var1) {
      this.allowFreeCam = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AllowFreeCam")
   public static void getAllowFreeCam$annotations() {
   }

   public final boolean getHasDecoy() {
      return this.hasDecoy;
   }

   public final void setHasDecoy(boolean var1) {
      this.hasDecoy = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasDecoy")
   public static void getHasDecoy$annotations() {
   }

   @Nullable
   public final AircraftCountermeasureDefinition getCountermeasures() {
      return this.countermeasures;
   }

   public final void setCountermeasures(@Nullable AircraftCountermeasureDefinition var1) {
      this.countermeasures = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Countermeasures")
   public static void getCountermeasures$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ApplyDefaultDamageModifiers")
   public static void getApplyDefaultDamageModifiers$annotations() {
   }

   public final boolean getLightlyArmored() {
      return this.lightlyArmored;
   }

   public final void setLightlyArmored(boolean var1) {
      this.lightlyArmored = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("LightlyArmored")
   public static void getLightlyArmored$annotations() {
   }

   @Nullable
   public final String getDamageClass() {
      return this.damageClass;
   }

   public final void setDamageClass(@Nullable String var1) {
      this.damageClass = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DamageClass")
   public static void getDamageClass$annotations() {
   }

   public final double getDeathChargeKg() {
      return this.deathChargeKg;
   }

   public final void setDeathChargeKg(double var1) {
      this.deathChargeKg = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DeathChargeKg")
   public static void getDeathChargeKg$annotations() {
   }

   public final boolean getAfterburner() {
      return this.afterburner;
   }

   public final void setAfterburner(boolean var1) {
      this.afterburner = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Afterburner")
   public static void getAfterburner$annotations() {
   }

   public final boolean getSendHitParticles() {
      return this.sendHitParticles;
   }

   public final void setSendHitParticles(boolean var1) {
      this.sendHitParticles = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SendHitParticles")
   public static void getSendHitParticles$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DamageModifiers")
   public static void getDamageModifiers$annotations() {
   }

   public final float getMass() {
      return this.mass;
   }

   public final void setMass(float var1) {
      this.mass = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Mass")
   public static void getMass$annotations() {
   }

   @NotNull
   public final DestroyInfo getDestroyInfo() {
      return this.destroyInfo;
   }

   public final void setDestroyInfo(@NotNull DestroyInfo var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.destroyInfo = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DestroyInfo")
   public static void getDestroyInfo$annotations() {
   }

   @Nullable
   public final SeekInfo getSeekInfo() {
      return this.seekInfo;
   }

   public final void setSeekInfo(@Nullable SeekInfo var1) {
      this.seekInfo = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SeekInfo")
   public static void getSeekInfo$annotations() {
   }

   @NotNull
   public final VehicleContainerType getVehicleContainerType() {
      return this.vehicleContainerType;
   }

   public final void setVehicleContainerType(@NotNull VehicleContainerType var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.vehicleContainerType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("VehicleContainerType")
   public static void getVehicleContainerType$annotations() {
   }

   public final boolean getHasUpgradeSlots() {
      return this.hasUpgradeSlots;
   }

   public final void setHasUpgradeSlots(boolean var1) {
      this.hasUpgradeSlots = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasUpgradeSlots")
   public static void getHasUpgradeSlots$annotations() {
   }

   @NotNull
   public final ResourceLocation getVehicleIcon() {
      return this.vehicleIcon;
   }

   public final void setVehicleIcon(@NotNull ResourceLocation var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.vehicleIcon = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("VehicleIcon")
   public static void getVehicleIcon$annotations() {
   }

   @Nullable
   public final ResourceLocation getContainerIcon() {
      return this.containerIcon;
   }

   public final void setContainerIcon(@Nullable ResourceLocation var1) {
      this.containerIcon = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ContainerIcon")
   public static void getContainerIcon$annotations() {
   }

   @NotNull
   public final ModColor getHudColor() {
      return this.hudColor;
   }

   public final void setHudColor(@NotNull ModColor var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.hudColor = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HUDColor")
   public static void getHudColor$annotations() {
   }

   @NotNull
   public final VehicleType getType() {
      return this.type;
   }

   public final void setType(@NotNull VehicleType var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.type = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Type")
   public static void getType$annotations() {
   }

   @NotNull
   public final EngineType getEngineType() {
      return this.engineType;
   }

   public final void setEngineType(@NotNull EngineType var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.engineType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EngineType")
   public static void getEngineType$annotations() {
   }

   public final boolean getDriveAuthority() {
      return this.driveAuthority;
   }

   public final void setDriveAuthority(boolean var1) {
      this.driveAuthority = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DriveAuthority")
   public static void getDriveAuthority$annotations() {
   }

   @NotNull
   public final JsonObject getEngineInfo() {
      return this.engineInfo;
   }

   public final void setEngineInfo(@NotNull JsonObject var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.engineInfo = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EngineInfo")
   public static void getEngineInfo$annotations() {
   }

   @NotNull
   public final SoundEvent getEngineSound() {
      return this.engineSound;
   }

   public final void setEngineSound(@NotNull SoundEvent var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.engineSound = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EngineSound")
   public static void getEngineSound$annotations() {
   }

   @NotNull
   public final VehicleLoopSoundMode getEngineSoundMode() {
      return this.engineSoundMode;
   }

   public final void setEngineSoundMode(@NotNull VehicleLoopSoundMode var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.engineSoundMode = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EngineSoundMode")
   public static void getEngineSoundMode$annotations() {
   }

   @NotNull
   public final VehicleLoopSoundMode getTrackSoundMode() {
      return this.trackSoundMode;
   }

   public final void setTrackSoundMode(@NotNull VehicleLoopSoundMode var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.trackSoundMode = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TrackSoundMode")
   public static void getTrackSoundMode$annotations() {
   }

   @Nullable
   public final ResourceLocation getCustomSoundProfileId() {
      return this.customSoundProfileId;
   }

   public final void setCustomSoundProfileId(@Nullable ResourceLocation var1) {
      this.customSoundProfileId = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("CustomSoundProfileId")
   public static void getCustomSoundProfileId$annotations() {
   }

   @NotNull
   public final SoundEvent getHornSound() {
      return this.hornSound;
   }

   public final void setHornSound(@NotNull SoundEvent var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.hornSound = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HornSound")
   public static void getHornSound$annotations() {
   }

   @NotNull
   public final Vec3 getThirdPersonCameraPos() {
      return this.thirdPersonCameraPos;
   }

   public final void setThirdPersonCameraPos(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.thirdPersonCameraPos = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ThirdPersonCameraPos")
   public static void getThirdPersonCameraPos$annotations() {
   }

   public final boolean getHasLowHealthWarning() {
      return this.hasLowHealthWarning;
   }

   public final void setHasLowHealthWarning(boolean var1) {
      this.hasLowHealthWarning = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasLowHealthWarning")
   public static void getHasLowHealthWarning$annotations() {
   }

   public final float getRotateOffsetHeight() {
      return this.rotateOffsetHeight;
   }

   public final void setRotateOffsetHeight(float var1) {
      this.rotateOffsetHeight = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RotateOffsetHeight")
   public static void getRotateOffsetHeight$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Weapons")
   private static void getWeapons$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getProcessedWeapons$annotations() {
   }

   @NotNull
   public final Map<String, DefaultGunData> weapons() {
      if (this.processedWeapons != null) {
         Map var11 = this.processedWeapons;
         Intrinsics.checkNotNull(this.processedWeapons);
         return var11;
      } else {
         HashMap map = new HashMap();

         for (Entry entry : this.weapons.entrySet()) {
            JsonObject value = Companion.resolveWeaponTemplate(this.weapons, (JsonObject)entry.getValue());

            DefaultGunData var6;
            try {
               Json var10000 = DataLoader.INSTANCE.getJSON();
               DeserializationStrategy var10001 = (DeserializationStrategy)DefaultGunData.Companion.serializer();
               JsonObject var10002 = value.getAsJsonObject();
               Intrinsics.checkNotNullExpressionValue(var10002, "getAsJsonObject(...)");
               var6 = (DefaultGunData)var10000.decodeFromJsonElement(var10001, JsonUtil.toKxJson((JsonElement)var10002));
            } catch (Exception var8) {
               Mod.LOGGER.error("Skipping malformed weapon '" + entry.getKey() + "' for vehicle '" + this.id + "'", var8);
               continue;
            }

            VehicleType[] var9 = new VehicleType[]{VehicleType.AIRPLANE, VehicleType.HELICOPTER, VehicleType.DRONE, VehicleType.BOAT};
            if (!SetsKt.setOf(var9).contains(this.type)) {
               var6.setOverheatEnabled(false);
               var6.setHeatPerShoot(0.0);
            }

            map.put(entry.getKey(), var6);
         }

         this.processedWeapons = Collections.unmodifiableMap(map);
         Map var10 = this.processedWeapons;
         Intrinsics.checkNotNull(this.processedWeapons);
         return var10;
      }
   }

   @NotNull
   public final Map<String, kotlinx.serialization.json.JsonObject> weaponJson() {
      Map $this$mapValues$iv = this.weapons;
      int $i$f$mapValues = 0;
      Map destination$iv$iv = new LinkedHashMap(MapsKt.mapCapacity($this$mapValues$iv.size()));
      int $i$f$mapValuesTo = 0;
      Iterable $this$associateByTo$iv$iv$iv = $this$mapValues$iv.entrySet();
      int $i$f$associateByTo = 0;

      for (Object element$iv$iv$iv : $this$associateByTo$iv$iv$iv) {
         Entry it$iv$iv = (Entry)element$iv$iv$iv;
         int $i$a$_associateByTo_MapsKt__MapsKt$mapValuesTo$1$iv$iv = 0;
         Object var10001 = it$iv$iv.getKey();
         Entry it = (Entry)element$iv$iv$iv;
         Object var16 = var10001;
         int $i$a$_mapValues_DefaultVehicleData$weaponJson$1 = 0;
         kotlinx.serialization.json.JsonObject var17 = JsonElementKt.getJsonObject(
            JsonUtil.toKxJson((JsonElement)Companion.resolveWeaponTemplate(this.weapons, (JsonObject)it.getValue()))
         );
         destination$iv$iv.put(var16, var17);
      }

      return destination$iv$iv;
   }

   @NotNull
   public final CollisionLevel getCollisionLevel() {
      return this.collisionLevel;
   }

   public final void setCollisionLevel(@NotNull CollisionLevel var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.collisionLevel = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("CollisionLevel")
   public static void getCollisionLevel$annotations() {
   }

   @Nullable
   public final Vec3 getTurretPos() {
      return this.turretPos;
   }

   public final void setTurretPos(@Nullable Vec3 var1) {
      this.turretPos = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TurretPos")
   public static void getTurretPos$annotations() {
   }

   @NotNull
   public final Vec2 getTurretTurnSpeed() {
      return this.turretTurnSpeed;
   }

   public final void setTurretTurnSpeed(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.turretTurnSpeed = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TurretTurnSpeed")
   public static void getTurretTurnSpeed$annotations() {
   }

   @NotNull
   public final Vec2 getTurretYawRange() {
      return this.turretYawRange;
   }

   public final void setTurretYawRange(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.turretYawRange = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TurretYawRange")
   public static void getTurretYawRange$annotations() {
   }

   @NotNull
   public final Vec2 getTurretPitchRange() {
      return this.turretPitchRange;
   }

   public final void setTurretPitchRange(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.turretPitchRange = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TurretPitchRange")
   public static void getTurretPitchRange$annotations() {
   }

   public final float getHullAimTraverseSpeed() {
      return this.hullAimTraverseSpeed;
   }

   public final void setHullAimTraverseSpeed(float var1) {
      this.hullAimTraverseSpeed = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HullAimTraverseSpeed")
   public static void getHullAimTraverseSpeed$annotations() {
   }

   public final int getTurretControllerIndex() {
      return this.turretControllerIndex;
   }

   public final void setTurretControllerIndex(int var1) {
      this.turretControllerIndex = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TurretControllerIndex")
   public static void getTurretControllerIndex$annotations() {
   }

   public final float getTurretCustomPitch() {
      return this.turretCustomPitch;
   }

   public final void setTurretCustomPitch(float var1) {
      this.turretCustomPitch = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TurretCustomPitch")
   public static void getTurretCustomPitch$annotations() {
   }

   @NotNull
   public final String getHudType() {
      return this.hudType;
   }

   public final void setHudType(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.hudType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HudType")
   public static void getHudType$annotations() {
   }

   @NotNull
   public final Vec3 getBarrelPos() {
      return this.barrelPos;
   }

   public final void setBarrelPos(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.barrelPos = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("BarrelPos")
   public static void getBarrelPos$annotations() {
   }

   @Nullable
   public final Vec3 getPassengerWeaponStationPos() {
      return this.passengerWeaponStationPos;
   }

   public final void setPassengerWeaponStationPos(@Nullable Vec3 var1) {
      this.passengerWeaponStationPos = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PassengerWeaponStationPos")
   public static void getPassengerWeaponStationPos$annotations() {
   }

   @NotNull
   public final Vec3 getPassengerWeaponStationBarrelPos() {
      return this.passengerWeaponStationBarrelPos;
   }

   public final void setPassengerWeaponStationBarrelPos(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.passengerWeaponStationBarrelPos = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PassengerWeaponStationBarrelPos")
   public static void getPassengerWeaponStationBarrelPos$annotations() {
   }

   @Nullable
   public final PassengerWeaponStationBinding getPassengerWeaponStationBinding() {
      return this.passengerWeaponStationBinding;
   }

   public final void setPassengerWeaponStationBinding(@Nullable PassengerWeaponStationBinding var1) {
      this.passengerWeaponStationBinding = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PassengerWeaponStationBinding")
   public static void getPassengerWeaponStationBinding$annotations() {
   }

   @NotNull
   public final Vec2 getPassengerWeaponStationTurnSpeed() {
      return this.passengerWeaponStationTurnSpeed;
   }

   public final void setPassengerWeaponStationTurnSpeed(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.passengerWeaponStationTurnSpeed = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PassengerWeaponStationTurnSpeed")
   public static void getPassengerWeaponStationTurnSpeed$annotations() {
   }

   @NotNull
   public final Vec2 getPassengerWeaponStationYawRange() {
      return this.passengerWeaponStationYawRange;
   }

   public final void setPassengerWeaponStationYawRange(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.passengerWeaponStationYawRange = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PassengerWeaponStationYawRange")
   public static void getPassengerWeaponStationYawRange$annotations() {
   }

   @NotNull
   public final Vec2 getPassengerWeaponStationPitchRange() {
      return this.passengerWeaponStationPitchRange;
   }

   public final void setPassengerWeaponStationPitchRange(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.passengerWeaponStationPitchRange = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PassengerWeaponStationPitchRange")
   public static void getPassengerWeaponStationPitchRange$annotations() {
   }

   public final int getPassengerWeaponStationControllerIndex() {
      return this.passengerWeaponStationControllerIndex;
   }

   public final void setPassengerWeaponStationControllerIndex(int var1) {
      this.passengerWeaponStationControllerIndex = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PassengerWeaponStationControllerIndex")
   public static void getPassengerWeaponStationControllerIndex$annotations() {
   }

   public final boolean getRemoteWeaponStation() {
      return this.remoteWeaponStation;
   }

   public final void setRemoteWeaponStation(boolean var1) {
      this.remoteWeaponStation = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RemoteWeaponStation")
   public static void getRemoteWeaponStation$annotations() {
   }

   public final boolean getHasCCIP() {
      return this.hasCCIP;
   }

   public final void setHasCCIP(boolean var1) {
      this.hasCCIP = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasCCIP")
   public static void getHasCCIP$annotations() {
   }

   public final boolean getHasFCS() {
      return this.hasFCS;
   }

   public final void setHasFCS(boolean var1) {
      this.hasFCS = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasFCS")
   public static void getHasFCS$annotations() {
   }

   public final boolean getHasERA() {
      return this.hasERA;
   }

   public final void setHasERA(boolean var1) {
      this.hasERA = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasERA")
   public static void getHasERA$annotations() {
   }

   @NotNull
   public final Vec2 getOpticalZoomRange() {
      return this.opticalZoomRange;
   }

   public final void setOpticalZoomRange(@NotNull Vec2 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.opticalZoomRange = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("OpticalZoomRange")
   public static void getOpticalZoomRange$annotations() {
   }

   public final boolean getHasNVD() {
      return this.hasNVD;
   }

   public final void setHasNVD(boolean var1) {
      this.hasNVD = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasNVD")
   public static void getHasNVD$annotations() {
   }

   public final boolean getHasTVD() {
      return this.hasTVD;
   }

   public final void setHasTVD(boolean var1) {
      this.hasTVD = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasTVD")
   public static void getHasTVD$annotations() {
   }

   public final boolean getHasAutoloader() {
      return this.hasAutoloader;
   }

   public final void setHasAutoloader(boolean var1) {
      this.hasAutoloader = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HasAutoloader")
   public static void getHasAutoloader$annotations() {
   }

   @NotNull
   public final List<String> getFires() {
      return this.fires;
   }

   public final void setFires(@NotNull List<String> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.fires = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Fires")
   public static void getFires$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("UsePassengerCreativeAmmoBox")
   public static void getUsePassengerCreativeAmmoBox$annotations() {
   }

   public final double getGravity() {
      return this.gravity;
   }

   public final void setGravity(double var1) {
      this.gravity = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Gravity")
   public static void getGravity$annotations() {
   }

   @NotNull
   public final List<Vec3> getTerrainCompat() {
      return this.terrainCompat;
   }

   public final void setTerrainCompat(@NotNull List<Vec3> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.terrainCompat = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TerrainCompat")
   public static void getTerrainCompat$annotations() {
   }

   public final float getTerrainCompatRotateRate() {
      return this.terrainCompatRotateRate;
   }

   public final void setTerrainCompatRotateRate(float var1) {
      this.terrainCompatRotateRate = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TerrainCompatRotateRate")
   public static void getTerrainCompatRotateRate$annotations() {
   }

   public final boolean getTerrainCompatFitPlane() {
      return this.terrainCompatFitPlane;
   }

   public final void setTerrainCompatFitPlane(boolean var1) {
      this.terrainCompatFitPlane = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TerrainCompatFitPlane")
   public static void getTerrainCompatFitPlane$annotations() {
   }

   public final float getInertiaRotateRate() {
      return this.inertiaRotateRate;
   }

   public final void setInertiaRotateRate(float var1) {
      this.inertiaRotateRate = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("InertiaRotateRate")
   public static void getInertiaRotateRate$annotations() {
   }

   @Override
   public void limit() {
      AircraftSurfaceModules.validate(this);
      if (this.aircraftTerrainContact != null ? !this.aircraftTerrainContact.valid() : false) {
         int $i$a$_require_DefaultVehicleData$limit$1 = 0;
         String var13 = "AircraftTerrainContact requires two finite nonempty boxes";
         throw new IllegalArgumentException(var13.toString());
      } else {
         this.maxHealth = Math.max(this.maxHealth, 0.0F);
         this.repairCooldown = Math.max(this.repairCooldown, 0);
         this.maxEnergy = Math.max(this.maxEnergy, 0);
         if (this.obb.isEmpty()) {
            if (this.aircraftTerrainContact != null) {
               AircraftTerrainContact it = this.aircraftTerrainContact;
               int $i$a$_let_DefaultVehicleData$limit$2 = 0;
               this.obb = it.collisionObbs();
            }
         }

         Iterable $this$map$iv = this.obb;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            OBBInfo it = (OBBInfo)item$iv$iv;
            int $i$a$_map_DefaultVehicleData$limit$3 = 0;
            it.limit();
            destination$iv$iv.add(it);
         }

         this.obb = CollectionsKt.toMutableList((Collection & List)destination$iv$iv);
         this.collisionLevel.setLevel(RangesKt.coerceIn(this.collisionLevel.getLevel(), 0, 4));
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(DefaultVehicleData self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : Float.compare(self.maxHealth, 50.0F) != 0) {
         output.encodeFloatElement(serialDesc, 0, self.maxHealth);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.lethalDirectCaliberMm != null) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)DoubleSerializer.INSTANCE, self.lethalDirectCaliberMm);
      }

      boolean var10000;
      if (output.shouldEncodeElementDefault(serialDesc, 2)) {
         var10000 = 1;
      } else {
         var10000 = self.repairCooldown;
         Object var10001 = Companion.getConfigOrDefault((ConfigValue)VehicleConfig.REPAIR_COOLDOWN);
         Intrinsics.checkNotNullExpressionValue(var10001, "access$getConfigOrDefault(...)");
         var10000 = var10000 != ((Number)var10001).intValue();
      }

      if (var10000) {
         output.encodeIntElement(serialDesc, 2, self.repairCooldown);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3)
         ? true
         : Float.compare(self.repairAmount, (float)Companion.<Number>getConfigOrDefault((ConfigValue<Number>)VehicleConfig.REPAIR_AMOUNT).doubleValue()) != 0) {
         output.encodeFloatElement(serialDesc, 3, self.repairAmount);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : Float.compare(self.selfHurtPercent, 0.1F) != 0) {
         output.encodeFloatElement(serialDesc, 4, self.selfHurtPercent);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : Float.compare(self.selfHurtAmount, 0.1F) != 0) {
         output.encodeFloatElement(serialDesc, 5, self.selfHurtAmount);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : self.maxEnergy != Integer.MAX_VALUE) {
         output.encodeIntElement(serialDesc, 6, self.maxEnergy);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : !Intrinsics.areEqual(self.obb, new ArrayList())) {
         output.encodeSerializableElement(serialDesc, 7, (SerializationStrategy)var3[7], self.obb);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : self.aircraftDamageLayout != null) {
         output.encodeNullableSerializableElement(serialDesc, 8, (SerializationStrategy)AircraftDamageLayout.$serializer.INSTANCE, self.aircraftDamageLayout);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : self.aircraftTerrainContact != null) {
         output.encodeNullableSerializableElement(
            serialDesc, 9, (SerializationStrategy)AircraftTerrainContact.$serializer.INSTANCE, self.aircraftTerrainContact
         );
      }

      if (output.shouldEncodeElementDefault(serialDesc, 10) ? true : !Intrinsics.areEqual(self.aircraftSurfaceModules, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 10, (SerializationStrategy)var3[10], self.aircraftSurfaceModules);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 11) ? true : !Intrinsics.areEqual(self.aircraftSurfaceTransforms, MapsKt.emptyMap())) {
         output.encodeSerializableElement(serialDesc, 11, (SerializationStrategy)var3[11], self.aircraftSurfaceTransforms);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 12) ? true : !Intrinsics.areEqual(self.attachments, new LinkedHashMap())) {
         output.encodeSerializableElement(serialDesc, 12, (SerializationStrategy)var3[12], self.attachments);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 13) ? true : self.roofCoaxPitch != null) {
         output.encodeNullableSerializableElement(serialDesc, 13, (SerializationStrategy)VehicleRoofCoaxPitchFrame.$serializer.INSTANCE, self.roofCoaxPitch);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 14) ? true : self.ags30Pitch != null) {
         output.encodeNullableSerializableElement(serialDesc, 14, (SerializationStrategy)VehicleAgs30PitchFrame.$serializer.INSTANCE, self.ags30Pitch);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 15) ? true : !Intrinsics.areEqual(self.seats, new ObjectToList<>())) {
         output.encodeNullableSerializableElement(serialDesc, 15, (SerializationStrategy)var3[15], self.seats);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 16) ? true : !Intrinsics.areEqual(self.weaponPairs, new ObjectToList<>())) {
         output.encodeSerializableElement(serialDesc, 16, (SerializationStrategy)var3[16], self.weaponPairs);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 17) ? true : Float.compare(self.upStep, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 17, self.upStep);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 18) ? true : Double.compare(self.trackDistanceMultiply, 1.0) != 0) {
         output.encodeDoubleElement(serialDesc, 18, self.trackDistanceMultiply);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 19) ? true : !self.keepChunkLoaded) {
         output.encodeBooleanElement(serialDesc, 19, self.keepChunkLoaded);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 20) ? true : self.parkingBrakeWhenUnoccupied) {
         output.encodeBooleanElement(serialDesc, 20, self.parkingBrakeWhenUnoccupied);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 21) ? true : Double.compare(self.mouseSensitivity, 0.4) != 0) {
         output.encodeDoubleElement(serialDesc, 21, self.mouseSensitivity);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 22) ? true : Float.compare(self.passengerRenderScale, 1.0F) != 0) {
         output.encodeFloatElement(serialDesc, 22, self.passengerRenderScale);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 23) ? true : self.allowFreeCam) {
         output.encodeBooleanElement(serialDesc, 23, self.allowFreeCam);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 24) ? true : self.hasDecoy) {
         output.encodeBooleanElement(serialDesc, 24, self.hasDecoy);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 25) ? true : self.countermeasures != null) {
         output.encodeNullableSerializableElement(
            serialDesc, 25, (SerializationStrategy)AircraftCountermeasureDefinition.$serializer.INSTANCE, self.countermeasures
         );
      }

      if (output.shouldEncodeElementDefault(serialDesc, 26) ? true : !self.applyDefaultDamageModifiers) {
         output.encodeBooleanElement(serialDesc, 26, self.applyDefaultDamageModifiers);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 27) ? true : self.lightlyArmored) {
         output.encodeBooleanElement(serialDesc, 27, self.lightlyArmored);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 28) ? true : self.damageClass != null) {
         output.encodeNullableSerializableElement(serialDesc, 28, (SerializationStrategy)StringSerializer.INSTANCE, self.damageClass);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 29) ? true : Double.compare(self.deathChargeKg, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 29, self.deathChargeKg);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 30) ? true : self.afterburner) {
         output.encodeBooleanElement(serialDesc, 30, self.afterburner);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 31) ? true : !self.sendHitParticles) {
         output.encodeBooleanElement(serialDesc, 31, self.sendHitParticles);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 32) ? true : !Intrinsics.areEqual(self.damageModifiers, new ObjectToList<>())) {
         output.encodeSerializableElement(serialDesc, 32, (SerializationStrategy)var3[32], self.damageModifiers);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 33) ? true : Float.compare(self.mass, 1.0F) != 0) {
         output.encodeFloatElement(serialDesc, 33, self.mass);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 34) ? true : !Intrinsics.areEqual(self.destroyInfo, new DestroyInfo())) {
         output.encodeSerializableElement(serialDesc, 34, (SerializationStrategy)DestroyInfo.$serializer.INSTANCE, self.destroyInfo);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 35) ? true : self.seekInfo != null) {
         output.encodeNullableSerializableElement(serialDesc, 35, (SerializationStrategy)SeekInfo.$serializer.INSTANCE, self.seekInfo);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 36) ? true : self.vehicleContainerType != VehicleContainerType.MEDIUM) {
         output.encodeSerializableElement(serialDesc, 36, (SerializationStrategy)var3[36], self.vehicleContainerType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 37) ? true : self.hasUpgradeSlots) {
         output.encodeBooleanElement(serialDesc, 37, self.hasUpgradeSlots);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 38)
         ? true
         : !Intrinsics.areEqual(self.vehicleIcon, Mod.Companion.loc("textures/gun_icon/default_icon.png"))) {
         output.encodeSerializableElement(serialDesc, 38, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.vehicleIcon);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 39) ? true : self.containerIcon != null) {
         output.encodeNullableSerializableElement(serialDesc, 39, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.containerIcon);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 40) ? true : !Intrinsics.areEqual(self.hudColor, new ModColor(6749952))) {
         output.encodeSerializableElement(serialDesc, 40, (SerializationStrategy)ModColorSerializer.INSTANCE, self.hudColor);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 41) ? true : self.type != VehicleType.EMPTY) {
         output.encodeSerializableElement(serialDesc, 41, (SerializationStrategy)var3[41], self.type);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 42) ? true : self.engineType != EngineType.EMPTY) {
         output.encodeSerializableElement(serialDesc, 42, (SerializationStrategy)var3[42], self.engineType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 43) ? true : !self.driveAuthority) {
         output.encodeBooleanElement(serialDesc, 43, self.driveAuthority);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 44) ? true : !Intrinsics.areEqual(self.engineInfo, new JsonObject())) {
         output.encodeSerializableElement(serialDesc, 44, (SerializationStrategy)GsonObjectSerializer.INSTANCE, self.engineInfo);
      }

      boolean var5;
      if (output.shouldEncodeElementDefault(serialDesc, 45)) {
         var5 = true;
      } else {
         SoundEvent var6 = self.engineSound;
         SoundEvent var13 = SoundEvents.EMPTY;
         Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
         var5 = !Intrinsics.areEqual(var6, var13);
      }

      if (var5) {
         output.encodeSerializableElement(serialDesc, 45, (SerializationStrategy)SoundEventSerializer.INSTANCE, self.engineSound);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 46) ? true : self.engineSoundMode != VehicleLoopSoundMode.NATIVE) {
         output.encodeSerializableElement(serialDesc, 46, (SerializationStrategy)var3[46], self.engineSoundMode);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 47) ? true : self.trackSoundMode != VehicleLoopSoundMode.NATIVE) {
         output.encodeSerializableElement(serialDesc, 47, (SerializationStrategy)var3[47], self.trackSoundMode);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 48) ? true : self.customSoundProfileId != null) {
         output.encodeNullableSerializableElement(serialDesc, 48, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.customSoundProfileId);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 49)) {
         var5 = true;
      } else {
         SoundEvent var8 = self.hornSound;
         SoundEvent var14 = SoundEvents.EMPTY;
         Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
         var5 = !Intrinsics.areEqual(var8, var14);
      }

      if (var5) {
         output.encodeSerializableElement(serialDesc, 49, (SerializationStrategy)SoundEventSerializer.INSTANCE, self.hornSound);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 50) ? true : !Intrinsics.areEqual(self.thirdPersonCameraPos, new Vec3(0.0, 1.0, 3.0))) {
         output.encodeSerializableElement(serialDesc, 50, (SerializationStrategy)Vec3Serializer.INSTANCE, self.thirdPersonCameraPos);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 51) ? true : !self.hasLowHealthWarning) {
         output.encodeBooleanElement(serialDesc, 51, self.hasLowHealthWarning);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 52) ? true : Float.compare(self.rotateOffsetHeight, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 52, self.rotateOffsetHeight);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 53) ? true : !Intrinsics.areEqual(self.weapons, new LinkedHashMap())) {
         output.encodeSerializableElement(serialDesc, 53, (SerializationStrategy)var3[53], self.weapons);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 54) ? true : !Intrinsics.areEqual(self.collisionLevel, new CollisionLevel())) {
         output.encodeSerializableElement(serialDesc, 54, (SerializationStrategy)CollisionLevel.$serializer.INSTANCE, self.collisionLevel);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 55) ? true : self.turretPos != null) {
         output.encodeNullableSerializableElement(serialDesc, 55, (SerializationStrategy)Vec3Serializer.INSTANCE, self.turretPos);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 56) ? true : !Intrinsics.areEqual(self.turretTurnSpeed, new Vec2(5.0F, 5.0F))) {
         output.encodeSerializableElement(serialDesc, 56, (SerializationStrategy)Vec2Serializer.INSTANCE, self.turretTurnSpeed);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 57) ? true : !Intrinsics.areEqual(self.turretYawRange, new Vec2(-514.0F, 514.0F))) {
         output.encodeSerializableElement(serialDesc, 57, (SerializationStrategy)Vec2Serializer.INSTANCE, self.turretYawRange);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 58) ? true : !Intrinsics.areEqual(self.turretPitchRange, new Vec2(-10.0F, 30.0F))) {
         output.encodeSerializableElement(serialDesc, 58, (SerializationStrategy)Vec2Serializer.INSTANCE, self.turretPitchRange);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 59) ? true : Float.compare(self.hullAimTraverseSpeed, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 59, self.hullAimTraverseSpeed);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 60) ? true : self.turretControllerIndex != 0) {
         output.encodeIntElement(serialDesc, 60, self.turretControllerIndex);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 61) ? true : Float.compare(self.turretCustomPitch, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 61, self.turretCustomPitch);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 62) ? true : !Intrinsics.areEqual(self.hudType, "@Empty")) {
         output.encodeStringElement(serialDesc, 62, self.hudType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 63)) {
         var5 = true;
      } else {
         Vec3 var10 = self.barrelPos;
         Vec3 var15 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var5 = !Intrinsics.areEqual(var10, var15);
      }

      if (var5) {
         output.encodeSerializableElement(serialDesc, 63, (SerializationStrategy)Vec3Serializer.INSTANCE, self.barrelPos);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 64) ? true : self.passengerWeaponStationPos != null) {
         output.encodeNullableSerializableElement(serialDesc, 64, (SerializationStrategy)Vec3Serializer.INSTANCE, self.passengerWeaponStationPos);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 65)) {
         var5 = true;
      } else {
         Vec3 var12 = self.passengerWeaponStationBarrelPos;
         Vec3 var16 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var5 = !Intrinsics.areEqual(var12, var16);
      }

      if (var5) {
         output.encodeSerializableElement(serialDesc, 65, (SerializationStrategy)Vec3Serializer.INSTANCE, self.passengerWeaponStationBarrelPos);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 66) ? true : self.passengerWeaponStationBinding != null) {
         output.encodeNullableSerializableElement(
            serialDesc, 66, (SerializationStrategy)PassengerWeaponStationBinding.$serializer.INSTANCE, self.passengerWeaponStationBinding
         );
      }

      if (output.shouldEncodeElementDefault(serialDesc, 67) ? true : !Intrinsics.areEqual(self.passengerWeaponStationTurnSpeed, new Vec2(5.0F, 5.0F))) {
         output.encodeSerializableElement(serialDesc, 67, (SerializationStrategy)Vec2Serializer.INSTANCE, self.passengerWeaponStationTurnSpeed);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 68) ? true : !Intrinsics.areEqual(self.passengerWeaponStationYawRange, new Vec2(-514.0F, 514.0F))) {
         output.encodeSerializableElement(serialDesc, 68, (SerializationStrategy)Vec2Serializer.INSTANCE, self.passengerWeaponStationYawRange);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 69) ? true : !Intrinsics.areEqual(self.passengerWeaponStationPitchRange, new Vec2(-10.0F, 30.0F))) {
         output.encodeSerializableElement(serialDesc, 69, (SerializationStrategy)Vec2Serializer.INSTANCE, self.passengerWeaponStationPitchRange);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 70) ? true : self.passengerWeaponStationControllerIndex != 1) {
         output.encodeIntElement(serialDesc, 70, self.passengerWeaponStationControllerIndex);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 71) ? true : self.remoteWeaponStation) {
         output.encodeBooleanElement(serialDesc, 71, self.remoteWeaponStation);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 72) ? true : self.hasCCIP) {
         output.encodeBooleanElement(serialDesc, 72, self.hasCCIP);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 73) ? true : self.hasFCS) {
         output.encodeBooleanElement(serialDesc, 73, self.hasFCS);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 74) ? true : self.hasERA) {
         output.encodeBooleanElement(serialDesc, 74, self.hasERA);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 75) ? true : !Intrinsics.areEqual(self.opticalZoomRange, new Vec2(2.0F, 12.0F))) {
         output.encodeSerializableElement(serialDesc, 75, (SerializationStrategy)Vec2Serializer.INSTANCE, self.opticalZoomRange);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 76) ? true : self.hasNVD) {
         output.encodeBooleanElement(serialDesc, 76, self.hasNVD);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 77) ? true : self.hasTVD) {
         output.encodeBooleanElement(serialDesc, 77, self.hasTVD);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 78) ? true : self.hasAutoloader) {
         output.encodeBooleanElement(serialDesc, 78, self.hasAutoloader);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 79) ? true : !Intrinsics.areEqual(self.fires, new ArrayList())) {
         output.encodeSerializableElement(serialDesc, 79, (SerializationStrategy)var3[79], self.fires);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 80) ? true : !self.usePassengerCreativeAmmoBox) {
         output.encodeBooleanElement(serialDesc, 80, self.usePassengerCreativeAmmoBox);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 81) ? true : Double.compare(self.gravity, 0.06) != 0) {
         output.encodeDoubleElement(serialDesc, 81, self.gravity);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 82) ? true : !Intrinsics.areEqual(self.terrainCompat, new ArrayList())) {
         output.encodeSerializableElement(serialDesc, 82, (SerializationStrategy)var3[82], self.terrainCompat);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 83) ? true : Float.compare(self.terrainCompatRotateRate, 1.0F) != 0) {
         output.encodeFloatElement(serialDesc, 83, self.terrainCompatRotateRate);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 84) ? true : self.terrainCompatFitPlane) {
         output.encodeBooleanElement(serialDesc, 84, self.terrainCompatFitPlane);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 85) ? true : Float.compare(self.inertiaRotateRate, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 85, self.inertiaRotateRate);
      }
   }

   // $VF: synthetic method
   public DefaultVehicleData(
      int seen0,
      int seen1,
      int seen2,
      float maxHealth,
      Double lethalDirectCaliberMm,
      int repairCooldown,
      float repairAmount,
      float selfHurtPercent,
      float selfHurtAmount,
      int maxEnergy,
      List obb,
      AircraftDamageLayout aircraftDamageLayout,
      AircraftTerrainContact aircraftTerrainContact,
      List aircraftSurfaceModules,
      Map aircraftSurfaceTransforms,
      Map attachments,
      VehicleRoofCoaxPitchFrame roofCoaxPitch,
      VehicleAgs30PitchFrame ags30Pitch,
      ObjectToList seats,
      ObjectToList weaponPairs,
      float upStep,
      double trackDistanceMultiply,
      boolean keepChunkLoaded,
      boolean parkingBrakeWhenUnoccupied,
      double mouseSensitivity,
      float passengerRenderScale,
      boolean allowFreeCam,
      boolean hasDecoy,
      AircraftCountermeasureDefinition countermeasures,
      boolean applyDefaultDamageModifiers,
      boolean lightlyArmored,
      String damageClass,
      double deathChargeKg,
      boolean afterburner,
      boolean sendHitParticles,
      ObjectToList damageModifiers,
      float mass,
      DestroyInfo destroyInfo,
      SeekInfo seekInfo,
      VehicleContainerType vehicleContainerType,
      boolean hasUpgradeSlots,
      ResourceLocation vehicleIcon,
      ResourceLocation containerIcon,
      ModColor hudColor,
      VehicleType type,
      EngineType engineType,
      boolean driveAuthority,
      JsonObject engineInfo,
      SoundEvent engineSound,
      VehicleLoopSoundMode engineSoundMode,
      VehicleLoopSoundMode trackSoundMode,
      ResourceLocation customSoundProfileId,
      SoundEvent hornSound,
      Vec3 thirdPersonCameraPos,
      boolean hasLowHealthWarning,
      float rotateOffsetHeight,
      Map weapons,
      CollisionLevel collisionLevel,
      Vec3 turretPos,
      Vec2 turretTurnSpeed,
      Vec2 turretYawRange,
      Vec2 turretPitchRange,
      float hullAimTraverseSpeed,
      int turretControllerIndex,
      float turretCustomPitch,
      String hudType,
      Vec3 barrelPos,
      Vec3 passengerWeaponStationPos,
      Vec3 passengerWeaponStationBarrelPos,
      PassengerWeaponStationBinding passengerWeaponStationBinding,
      Vec2 passengerWeaponStationTurnSpeed,
      Vec2 passengerWeaponStationYawRange,
      Vec2 passengerWeaponStationPitchRange,
      int passengerWeaponStationControllerIndex,
      boolean remoteWeaponStation,
      boolean hasCCIP,
      boolean hasFCS,
      boolean hasERA,
      Vec2 opticalZoomRange,
      boolean hasNVD,
      boolean hasTVD,
      boolean hasAutoloader,
      List fires,
      boolean usePassengerCreativeAmmoBox,
      double gravity,
      List terrainCompat,
      float terrainCompatRotateRate,
      boolean terrainCompatFitPlane,
      float inertiaRotateRate,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0 | (0 & seen1) != 0 | (0 & seen2) != 0) {
         int[] var95 = new int[]{seen0, seen1, seen2};
         int[] var96 = new int[]{0, 0, 0};
         PluginExceptionsKt.throwArrayMissingFieldException(var95, var96, DefaultVehicleData.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = "";
      this.isDefaultData = true;
      if ((seen0 & 1) == 0) {
         this.maxHealth = 50.0F;
      } else {
         this.maxHealth = maxHealth;
      }

      if ((seen0 & 2) == 0) {
         this.lethalDirectCaliberMm = null;
      } else {
         this.lethalDirectCaliberMm = lethalDirectCaliberMm;
      }

      if ((seen0 & 4) == 0) {
         Object var10001 = Companion.getConfigOrDefault((ConfigValue)VehicleConfig.REPAIR_COOLDOWN);
         Intrinsics.checkNotNullExpressionValue(var10001, "access$getConfigOrDefault(...)");
         this.repairCooldown = ((Number)var10001).intValue();
      } else {
         this.repairCooldown = repairCooldown;
      }

      if ((seen0 & 8) == 0) {
         this.repairAmount = (float)Companion.<Number>getConfigOrDefault((ConfigValue<Number>)VehicleConfig.REPAIR_AMOUNT).doubleValue();
      } else {
         this.repairAmount = repairAmount;
      }

      if ((seen0 & 16) == 0) {
         this.selfHurtPercent = 0.1F;
      } else {
         this.selfHurtPercent = selfHurtPercent;
      }

      if ((seen0 & 32) == 0) {
         this.selfHurtAmount = 0.1F;
      } else {
         this.selfHurtAmount = selfHurtAmount;
      }

      if ((seen0 & 64) == 0) {
         this.maxEnergy = Integer.MAX_VALUE;
      } else {
         this.maxEnergy = maxEnergy;
      }

      if ((seen0 & 128) == 0) {
         this.obb = new ArrayList<>();
      } else {
         this.obb = obb;
      }

      if ((seen0 & 256) == 0) {
         this.aircraftDamageLayout = null;
      } else {
         this.aircraftDamageLayout = aircraftDamageLayout;
      }

      if ((seen0 & 512) == 0) {
         this.aircraftTerrainContact = null;
      } else {
         this.aircraftTerrainContact = aircraftTerrainContact;
      }

      if ((seen0 & 1024) == 0) {
         this.aircraftSurfaceModules = CollectionsKt.emptyList();
      } else {
         this.aircraftSurfaceModules = aircraftSurfaceModules;
      }

      if ((seen0 & 2048) == 0) {
         this.aircraftSurfaceTransforms = MapsKt.emptyMap();
      } else {
         this.aircraftSurfaceTransforms = aircraftSurfaceTransforms;
      }

      if ((seen0 & 4096) == 0) {
         this.attachments = new LinkedHashMap<>();
      } else {
         this.attachments = attachments;
      }

      if ((seen0 & 8192) == 0) {
         this.roofCoaxPitch = null;
      } else {
         this.roofCoaxPitch = roofCoaxPitch;
      }

      if ((seen0 & 16384) == 0) {
         this.ags30Pitch = null;
      } else {
         this.ags30Pitch = ags30Pitch;
      }

      if ((seen0 & 32768) == 0) {
         this.seats = new ObjectToList<>();
      } else {
         this.seats = seats;
      }

      this.seatListView = null;
      if ((seen0 & 65536) == 0) {
         this.weaponPairs = new ObjectToList<>();
      } else {
         this.weaponPairs = weaponPairs;
      }

      if ((seen0 & 131072) == 0) {
         this.upStep = 0.0F;
      } else {
         this.upStep = upStep;
      }

      if ((seen0 & 262144) == 0) {
         this.trackDistanceMultiply = 1.0;
      } else {
         this.trackDistanceMultiply = trackDistanceMultiply;
      }

      if ((seen0 & 524288) == 0) {
         this.keepChunkLoaded = true;
      } else {
         this.keepChunkLoaded = keepChunkLoaded;
      }

      if ((seen0 & 1048576) == 0) {
         this.parkingBrakeWhenUnoccupied = false;
      } else {
         this.parkingBrakeWhenUnoccupied = parkingBrakeWhenUnoccupied;
      }

      if ((seen0 & 2097152) == 0) {
         this.mouseSensitivity = 0.4;
      } else {
         this.mouseSensitivity = mouseSensitivity;
      }

      if ((seen0 & 4194304) == 0) {
         this.passengerRenderScale = 1.0F;
      } else {
         this.passengerRenderScale = passengerRenderScale;
      }

      if ((seen0 & 8388608) == 0) {
         this.allowFreeCam = false;
      } else {
         this.allowFreeCam = allowFreeCam;
      }

      if ((seen0 & 16777216) == 0) {
         this.hasDecoy = false;
      } else {
         this.hasDecoy = hasDecoy;
      }

      if ((seen0 & 33554432) == 0) {
         this.countermeasures = null;
      } else {
         this.countermeasures = countermeasures;
      }

      if ((seen0 & 67108864) == 0) {
         this.applyDefaultDamageModifiers = true;
      } else {
         this.applyDefaultDamageModifiers = applyDefaultDamageModifiers;
      }

      if ((seen0 & 134217728) == 0) {
         this.lightlyArmored = false;
      } else {
         this.lightlyArmored = lightlyArmored;
      }

      if ((seen0 & 268435456) == 0) {
         this.damageClass = null;
      } else {
         this.damageClass = damageClass;
      }

      if ((seen0 & 536870912) == 0) {
         this.deathChargeKg = 0.0;
      } else {
         this.deathChargeKg = deathChargeKg;
      }

      if ((seen0 & 1073741824) == 0) {
         this.afterburner = false;
      } else {
         this.afterburner = afterburner;
      }

      if ((seen0 & -2147483648) == 0) {
         this.sendHitParticles = true;
      } else {
         this.sendHitParticles = sendHitParticles;
      }

      if ((seen1 & 1) == 0) {
         this.damageModifiers = new ObjectToList<>();
      } else {
         this.damageModifiers = damageModifiers;
      }

      if ((seen1 & 2) == 0) {
         this.mass = 1.0F;
      } else {
         this.mass = mass;
      }

      if ((seen1 & 4) == 0) {
         this.destroyInfo = new DestroyInfo();
      } else {
         this.destroyInfo = destroyInfo;
      }

      if ((seen1 & 8) == 0) {
         this.seekInfo = null;
      } else {
         this.seekInfo = seekInfo;
      }

      if ((seen1 & 16) == 0) {
         this.vehicleContainerType = VehicleContainerType.MEDIUM;
      } else {
         this.vehicleContainerType = vehicleContainerType;
      }

      if ((seen1 & 32) == 0) {
         this.hasUpgradeSlots = false;
      } else {
         this.hasUpgradeSlots = hasUpgradeSlots;
      }

      if ((seen1 & 64) == 0) {
         this.vehicleIcon = Mod.Companion.loc("textures/gun_icon/default_icon.png");
      } else {
         this.vehicleIcon = vehicleIcon;
      }

      if ((seen1 & 128) == 0) {
         this.containerIcon = null;
      } else {
         this.containerIcon = containerIcon;
      }

      if ((seen1 & 256) == 0) {
         this.hudColor = new ModColor(6749952);
      } else {
         this.hudColor = hudColor;
      }

      if ((seen1 & 512) == 0) {
         this.type = VehicleType.EMPTY;
      } else {
         this.type = type;
      }

      if ((seen1 & 1024) == 0) {
         this.engineType = EngineType.EMPTY;
      } else {
         this.engineType = engineType;
      }

      if ((seen1 & 2048) == 0) {
         this.driveAuthority = true;
      } else {
         this.driveAuthority = driveAuthority;
      }

      if ((seen1 & 4096) == 0) {
         this.engineInfo = new JsonObject();
      } else {
         this.engineInfo = engineInfo;
      }

      if ((seen1 & 8192) == 0) {
         SoundEvent var97 = SoundEvents.EMPTY;
         Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
         this.engineSound = var97;
      } else {
         this.engineSound = engineSound;
      }

      if ((seen1 & 16384) == 0) {
         this.engineSoundMode = VehicleLoopSoundMode.NATIVE;
      } else {
         this.engineSoundMode = engineSoundMode;
      }

      if ((seen1 & 32768) == 0) {
         this.trackSoundMode = VehicleLoopSoundMode.NATIVE;
      } else {
         this.trackSoundMode = trackSoundMode;
      }

      if ((seen1 & 65536) == 0) {
         this.customSoundProfileId = null;
      } else {
         this.customSoundProfileId = customSoundProfileId;
      }

      if ((seen1 & 131072) == 0) {
         SoundEvent var98 = SoundEvents.EMPTY;
         Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
         this.hornSound = var98;
      } else {
         this.hornSound = hornSound;
      }

      if ((seen1 & 262144) == 0) {
         this.thirdPersonCameraPos = new Vec3(0.0, 1.0, 3.0);
      } else {
         this.thirdPersonCameraPos = thirdPersonCameraPos;
      }

      if ((seen1 & 524288) == 0) {
         this.hasLowHealthWarning = true;
      } else {
         this.hasLowHealthWarning = hasLowHealthWarning;
      }

      if ((seen1 & 1048576) == 0) {
         this.rotateOffsetHeight = 0.0F;
      } else {
         this.rotateOffsetHeight = rotateOffsetHeight;
      }

      if ((seen1 & 2097152) == 0) {
         this.weapons = new LinkedHashMap<>();
      } else {
         this.weapons = weapons;
      }

      this.processedWeapons = null;
      if ((seen1 & 4194304) == 0) {
         this.collisionLevel = new CollisionLevel();
      } else {
         this.collisionLevel = collisionLevel;
      }

      if ((seen1 & 8388608) == 0) {
         this.turretPos = null;
      } else {
         this.turretPos = turretPos;
      }

      if ((seen1 & 16777216) == 0) {
         this.turretTurnSpeed = new Vec2(5.0F, 5.0F);
      } else {
         this.turretTurnSpeed = turretTurnSpeed;
      }

      if ((seen1 & 33554432) == 0) {
         this.turretYawRange = new Vec2(-514.0F, 514.0F);
      } else {
         this.turretYawRange = turretYawRange;
      }

      if ((seen1 & 67108864) == 0) {
         this.turretPitchRange = new Vec2(-10.0F, 30.0F);
      } else {
         this.turretPitchRange = turretPitchRange;
      }

      if ((seen1 & 134217728) == 0) {
         this.hullAimTraverseSpeed = 0.0F;
      } else {
         this.hullAimTraverseSpeed = hullAimTraverseSpeed;
      }

      if ((seen1 & 268435456) == 0) {
         this.turretControllerIndex = 0;
      } else {
         this.turretControllerIndex = turretControllerIndex;
      }

      if ((seen1 & 536870912) == 0) {
         this.turretCustomPitch = 0.0F;
      } else {
         this.turretCustomPitch = turretCustomPitch;
      }

      if ((seen1 & 1073741824) == 0) {
         this.hudType = "@Empty";
      } else {
         this.hudType = hudType;
      }

      if ((seen1 & -2147483648) == 0) {
         Vec3 var99 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.barrelPos = var99;
      } else {
         this.barrelPos = barrelPos;
      }

      if ((seen2 & 1) == 0) {
         this.passengerWeaponStationPos = null;
      } else {
         this.passengerWeaponStationPos = passengerWeaponStationPos;
      }

      if ((seen2 & 2) == 0) {
         Vec3 var100 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.passengerWeaponStationBarrelPos = var100;
      } else {
         this.passengerWeaponStationBarrelPos = passengerWeaponStationBarrelPos;
      }

      if ((seen2 & 4) == 0) {
         this.passengerWeaponStationBinding = null;
      } else {
         this.passengerWeaponStationBinding = passengerWeaponStationBinding;
      }

      if ((seen2 & 8) == 0) {
         this.passengerWeaponStationTurnSpeed = new Vec2(5.0F, 5.0F);
      } else {
         this.passengerWeaponStationTurnSpeed = passengerWeaponStationTurnSpeed;
      }

      if ((seen2 & 16) == 0) {
         this.passengerWeaponStationYawRange = new Vec2(-514.0F, 514.0F);
      } else {
         this.passengerWeaponStationYawRange = passengerWeaponStationYawRange;
      }

      if ((seen2 & 32) == 0) {
         this.passengerWeaponStationPitchRange = new Vec2(-10.0F, 30.0F);
      } else {
         this.passengerWeaponStationPitchRange = passengerWeaponStationPitchRange;
      }

      if ((seen2 & 64) == 0) {
         this.passengerWeaponStationControllerIndex = 1;
      } else {
         this.passengerWeaponStationControllerIndex = passengerWeaponStationControllerIndex;
      }

      if ((seen2 & 128) == 0) {
         this.remoteWeaponStation = false;
      } else {
         this.remoteWeaponStation = remoteWeaponStation;
      }

      if ((seen2 & 256) == 0) {
         this.hasCCIP = false;
      } else {
         this.hasCCIP = hasCCIP;
      }

      if ((seen2 & 512) == 0) {
         this.hasFCS = false;
      } else {
         this.hasFCS = hasFCS;
      }

      if ((seen2 & 1024) == 0) {
         this.hasERA = false;
      } else {
         this.hasERA = hasERA;
      }

      if ((seen2 & 2048) == 0) {
         this.opticalZoomRange = new Vec2(2.0F, 12.0F);
      } else {
         this.opticalZoomRange = opticalZoomRange;
      }

      if ((seen2 & 4096) == 0) {
         this.hasNVD = false;
      } else {
         this.hasNVD = hasNVD;
      }

      if ((seen2 & 8192) == 0) {
         this.hasTVD = false;
      } else {
         this.hasTVD = hasTVD;
      }

      if ((seen2 & 16384) == 0) {
         this.hasAutoloader = false;
      } else {
         this.hasAutoloader = hasAutoloader;
      }

      if ((seen2 & 32768) == 0) {
         this.fires = new ArrayList<>();
      } else {
         this.fires = fires;
      }

      if ((seen2 & 65536) == 0) {
         this.usePassengerCreativeAmmoBox = true;
      } else {
         this.usePassengerCreativeAmmoBox = usePassengerCreativeAmmoBox;
      }

      if ((seen2 & 131072) == 0) {
         this.gravity = 0.06;
      } else {
         this.gravity = gravity;
      }

      if ((seen2 & 262144) == 0) {
         this.terrainCompat = new ArrayList<>();
      } else {
         this.terrainCompat = terrainCompat;
      }

      if ((seen2 & 524288) == 0) {
         this.terrainCompatRotateRate = 1.0F;
      } else {
         this.terrainCompatRotateRate = terrainCompatRotateRate;
      }

      if ((seen2 & 1048576) == 0) {
         this.terrainCompatFitPlane = false;
      } else {
         this.terrainCompatFitPlane = terrainCompatFitPlane;
      }

      if ((seen2 & 2097152) == 0) {
         this.inertiaRotateRate = 0.0F;
      } else {
         this.inertiaRotateRate = inertiaRotateRate;
      }
   }

   @JvmStatic
   @NotNull
   public static final JsonObject resolveWeaponTemplate(@NotNull Map<String, JsonObject> weapons, @NotNull JsonObject own) {
      return Companion.resolveWeaponTemplate(weapons, own);
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         new ArrayListSerializer((KSerializer)OBBInfo.$serializer.INSTANCE),
         null,
         null,
         new ArrayListSerializer((KSerializer)AircraftSurfaceModuleInfo.$serializer.INSTANCE),
         new LinkedHashMapSerializer((KSerializer)StringSerializer.INSTANCE, (KSerializer)AircraftSurfaceTransform.$serializer.INSTANCE),
         new LinkedHashMapSerializer((KSerializer)StringSerializer.INSTANCE, (KSerializer)VehicleAttachmentInfo.$serializer.INSTANCE),
         null,
         null,
         ObjectToList.Companion.serializer((KSerializer)SeatInfo.$serializer.INSTANCE),
         ObjectToList.Companion.serializer((KSerializer)VehicleWeaponPairData.$serializer.INSTANCE),
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         ObjectToList.Companion.serializer(StringToObject.Companion.serializer((KSerializer)DamageModify.$serializer.INSTANCE)),
         null,
         null,
         null,
         VehicleContainerType.Companion.serializer(),
         null,
         null,
         null,
         null,
         VehicleType.Companion.serializer(),
         EngineType.Companion.serializer(),
         null,
         null,
         null,
         VehicleLoopSoundMode.Companion.serializer(),
         VehicleLoopSoundMode.Companion.serializer(),
         null,
         null,
         null,
         null,
         null,
         new LinkedHashMapSerializer((KSerializer)StringSerializer.INSTANCE, GsonObjectSerializer.INSTANCE),
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         new ArrayListSerializer((KSerializer)StringSerializer.INSTANCE),
         null,
         null,
         new ArrayListSerializer(Vec3Serializer.INSTANCE),
         null,
         null,
         null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<DefaultVehicleData> {
      @NotNull
      public static final DefaultVehicleData.$serializer INSTANCE = new DefaultVehicleData.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull DefaultVehicleData value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         DefaultVehicleData.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final DefaultVehicleData deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         float var8 = 0.0F;
         Double var9 = null;
         int var10 = 0;
         float var11 = 0.0F;
         float var12 = 0.0F;
         float var13 = 0.0F;
         int var14 = 0;
         List var15 = null;
         AircraftDamageLayout var16 = null;
         AircraftTerrainContact var17 = null;
         List var18 = null;
         Map var19 = null;
         Map var20 = null;
         VehicleRoofCoaxPitchFrame var21 = null;
         VehicleAgs30PitchFrame var22 = null;
         ObjectToList var23 = null;
         ObjectToList var24 = null;
         float var25 = 0.0F;
         double var26 = 0.0;
         boolean var28 = false;
         boolean var29 = false;
         double var30 = 0.0;
         float var32 = 0.0F;
         boolean var33 = false;
         boolean var34 = false;
         AircraftCountermeasureDefinition var35 = null;
         boolean var36 = false;
         boolean var37 = false;
         String var38 = null;
         double var39 = 0.0;
         boolean var41 = false;
         boolean var42 = false;
         ObjectToList var43 = null;
         float var44 = 0.0F;
         DestroyInfo var45 = null;
         SeekInfo var46 = null;
         VehicleContainerType var47 = null;
         boolean var48 = false;
         ResourceLocation var49 = null;
         ResourceLocation var50 = null;
         ModColor var51 = null;
         VehicleType var52 = null;
         EngineType var53 = null;
         boolean var54 = false;
         JsonObject var55 = null;
         SoundEvent var56 = null;
         VehicleLoopSoundMode var57 = null;
         VehicleLoopSoundMode var58 = null;
         ResourceLocation var59 = null;
         SoundEvent var60 = null;
         Vec3 var61 = null;
         boolean var62 = false;
         float var63 = 0.0F;
         Map var64 = null;
         CollisionLevel var65 = null;
         Vec3 var66 = null;
         Vec2 var67 = null;
         Vec2 var68 = null;
         Vec2 var69 = null;
         float var70 = 0.0F;
         int var71 = 0;
         float var72 = 0.0F;
         String var73 = null;
         Vec3 var74 = null;
         Vec3 var75 = null;
         Vec3 var76 = null;
         PassengerWeaponStationBinding var77 = null;
         Vec2 var78 = null;
         Vec2 var79 = null;
         Vec2 var80 = null;
         int var81 = 0;
         boolean var82 = false;
         boolean var83 = false;
         boolean var84 = false;
         boolean var85 = false;
         Vec2 var86 = null;
         boolean var87 = false;
         boolean var88 = false;
         boolean var89 = false;
         List var90 = null;
         boolean var91 = false;
         double var92 = 0.0;
         List var94 = null;
         float var95 = 0.0F;
         boolean var96 = false;
         float var97 = 0.0F;
         CompositeDecoder var98 = decoder.beginStructure(var2);
         KSerializer[] var99 = DefaultVehicleData.$childSerializers;
         if (var98.decodeSequentially()) {
            var8 = var98.decodeFloatElement(var2, 0);
            var5 |= 1;
            var9 = (Double)var98.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)DoubleSerializer.INSTANCE, var9);
            var5 |= 2;
            var10 = var98.decodeIntElement(var2, 2);
            var5 |= 4;
            var11 = var98.decodeFloatElement(var2, 3);
            var5 |= 8;
            var12 = var98.decodeFloatElement(var2, 4);
            var5 |= 16;
            var13 = var98.decodeFloatElement(var2, 5);
            var5 |= 32;
            var14 = var98.decodeIntElement(var2, 6);
            var5 |= 64;
            var15 = (List)var98.decodeSerializableElement(var2, 7, (DeserializationStrategy)var99[7], var15);
            var5 |= 128;
            var16 = (AircraftDamageLayout)var98.decodeNullableSerializableElement(
               var2, 8, (DeserializationStrategy)AircraftDamageLayout.$serializer.INSTANCE, var16
            );
            var5 |= 256;
            var17 = (AircraftTerrainContact)var98.decodeNullableSerializableElement(
               var2, 9, (DeserializationStrategy)AircraftTerrainContact.$serializer.INSTANCE, var17
            );
            var5 |= 512;
            var18 = (List)var98.decodeSerializableElement(var2, 10, (DeserializationStrategy)var99[10], var18);
            var5 |= 1024;
            var19 = (Map)var98.decodeSerializableElement(var2, 11, (DeserializationStrategy)var99[11], var19);
            var5 |= 2048;
            var20 = (Map)var98.decodeSerializableElement(var2, 12, (DeserializationStrategy)var99[12], var20);
            var5 |= 4096;
            var21 = (VehicleRoofCoaxPitchFrame)var98.decodeNullableSerializableElement(
               var2, 13, (DeserializationStrategy)VehicleRoofCoaxPitchFrame.$serializer.INSTANCE, var21
            );
            var5 |= 8192;
            var22 = (VehicleAgs30PitchFrame)var98.decodeNullableSerializableElement(
               var2, 14, (DeserializationStrategy)VehicleAgs30PitchFrame.$serializer.INSTANCE, var22
            );
            var5 |= 16384;
            var23 = (ObjectToList)var98.decodeNullableSerializableElement(var2, 15, (DeserializationStrategy)var99[15], var23);
            var5 |= 32768;
            var24 = (ObjectToList)var98.decodeSerializableElement(var2, 16, (DeserializationStrategy)var99[16], var24);
            var5 |= 65536;
            var25 = var98.decodeFloatElement(var2, 17);
            var5 |= 131072;
            var26 = var98.decodeDoubleElement(var2, 18);
            var5 |= 262144;
            var28 = var98.decodeBooleanElement(var2, 19);
            var5 |= 524288;
            var29 = var98.decodeBooleanElement(var2, 20);
            var5 |= 1048576;
            var30 = var98.decodeDoubleElement(var2, 21);
            var5 |= 2097152;
            var32 = var98.decodeFloatElement(var2, 22);
            var5 |= 4194304;
            var33 = var98.decodeBooleanElement(var2, 23);
            var5 |= 8388608;
            var34 = var98.decodeBooleanElement(var2, 24);
            var5 |= 16777216;
            var35 = (AircraftCountermeasureDefinition)var98.decodeNullableSerializableElement(
               var2, 25, (DeserializationStrategy)AircraftCountermeasureDefinition.$serializer.INSTANCE, var35
            );
            var5 |= 33554432;
            var36 = var98.decodeBooleanElement(var2, 26);
            var5 |= 67108864;
            var37 = var98.decodeBooleanElement(var2, 27);
            var5 |= 134217728;
            var38 = (String)var98.decodeNullableSerializableElement(var2, 28, (DeserializationStrategy)StringSerializer.INSTANCE, var38);
            var5 |= 268435456;
            var39 = var98.decodeDoubleElement(var2, 29);
            var5 |= 536870912;
            var41 = var98.decodeBooleanElement(var2, 30);
            var5 |= 1073741824;
            var42 = var98.decodeBooleanElement(var2, 31);
            var5 |= Integer.MIN_VALUE;
            var43 = (ObjectToList)var98.decodeSerializableElement(var2, 32, (DeserializationStrategy)var99[32], var43);
            var6 |= 1;
            var44 = var98.decodeFloatElement(var2, 33);
            var6 |= 2;
            var45 = (DestroyInfo)var98.decodeSerializableElement(var2, 34, (DeserializationStrategy)DestroyInfo.$serializer.INSTANCE, var45);
            var6 |= 4;
            var46 = (SeekInfo)var98.decodeNullableSerializableElement(var2, 35, (DeserializationStrategy)SeekInfo.$serializer.INSTANCE, var46);
            var6 |= 8;
            var47 = (VehicleContainerType)var98.decodeSerializableElement(var2, 36, (DeserializationStrategy)var99[36], var47);
            var6 |= 16;
            var48 = var98.decodeBooleanElement(var2, 37);
            var6 |= 32;
            var49 = (ResourceLocation)var98.decodeSerializableElement(var2, 38, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var49);
            var6 |= 64;
            var50 = (ResourceLocation)var98.decodeNullableSerializableElement(var2, 39, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var50);
            var6 |= 128;
            var51 = (ModColor)var98.decodeSerializableElement(var2, 40, (DeserializationStrategy)ModColorSerializer.INSTANCE, var51);
            var6 |= 256;
            var52 = (VehicleType)var98.decodeSerializableElement(var2, 41, (DeserializationStrategy)var99[41], var52);
            var6 |= 512;
            var53 = (EngineType)var98.decodeSerializableElement(var2, 42, (DeserializationStrategy)var99[42], var53);
            var6 |= 1024;
            var54 = var98.decodeBooleanElement(var2, 43);
            var6 |= 2048;
            var55 = (JsonObject)var98.decodeSerializableElement(var2, 44, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var55);
            var6 |= 4096;
            var56 = (SoundEvent)var98.decodeSerializableElement(var2, 45, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var56);
            var6 |= 8192;
            var57 = (VehicleLoopSoundMode)var98.decodeSerializableElement(var2, 46, (DeserializationStrategy)var99[46], var57);
            var6 |= 16384;
            var58 = (VehicleLoopSoundMode)var98.decodeSerializableElement(var2, 47, (DeserializationStrategy)var99[47], var58);
            var6 |= 32768;
            var59 = (ResourceLocation)var98.decodeNullableSerializableElement(var2, 48, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var59);
            var6 |= 65536;
            var60 = (SoundEvent)var98.decodeSerializableElement(var2, 49, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var60);
            var6 |= 131072;
            var61 = (Vec3)var98.decodeSerializableElement(var2, 50, (DeserializationStrategy)Vec3Serializer.INSTANCE, var61);
            var6 |= 262144;
            var62 = var98.decodeBooleanElement(var2, 51);
            var6 |= 524288;
            var63 = var98.decodeFloatElement(var2, 52);
            var6 |= 1048576;
            var64 = (Map)var98.decodeSerializableElement(var2, 53, (DeserializationStrategy)var99[53], var64);
            var6 |= 2097152;
            var65 = (CollisionLevel)var98.decodeSerializableElement(var2, 54, (DeserializationStrategy)CollisionLevel.$serializer.INSTANCE, var65);
            var6 |= 4194304;
            var66 = (Vec3)var98.decodeNullableSerializableElement(var2, 55, (DeserializationStrategy)Vec3Serializer.INSTANCE, var66);
            var6 |= 8388608;
            var67 = (Vec2)var98.decodeSerializableElement(var2, 56, (DeserializationStrategy)Vec2Serializer.INSTANCE, var67);
            var6 |= 16777216;
            var68 = (Vec2)var98.decodeSerializableElement(var2, 57, (DeserializationStrategy)Vec2Serializer.INSTANCE, var68);
            var6 |= 33554432;
            var69 = (Vec2)var98.decodeSerializableElement(var2, 58, (DeserializationStrategy)Vec2Serializer.INSTANCE, var69);
            var6 |= 67108864;
            var70 = var98.decodeFloatElement(var2, 59);
            var6 |= 134217728;
            var71 = var98.decodeIntElement(var2, 60);
            var6 |= 268435456;
            var72 = var98.decodeFloatElement(var2, 61);
            var6 |= 536870912;
            var73 = var98.decodeStringElement(var2, 62);
            var6 |= 1073741824;
            var74 = (Vec3)var98.decodeSerializableElement(var2, 63, (DeserializationStrategy)Vec3Serializer.INSTANCE, var74);
            var6 |= Integer.MIN_VALUE;
            var75 = (Vec3)var98.decodeNullableSerializableElement(var2, 64, (DeserializationStrategy)Vec3Serializer.INSTANCE, var75);
            var7 |= 1;
            var76 = (Vec3)var98.decodeSerializableElement(var2, 65, (DeserializationStrategy)Vec3Serializer.INSTANCE, var76);
            var7 |= 2;
            var77 = (PassengerWeaponStationBinding)var98.decodeNullableSerializableElement(
               var2, 66, (DeserializationStrategy)PassengerWeaponStationBinding.$serializer.INSTANCE, var77
            );
            var7 |= 4;
            var78 = (Vec2)var98.decodeSerializableElement(var2, 67, (DeserializationStrategy)Vec2Serializer.INSTANCE, var78);
            var7 |= 8;
            var79 = (Vec2)var98.decodeSerializableElement(var2, 68, (DeserializationStrategy)Vec2Serializer.INSTANCE, var79);
            var7 |= 16;
            var80 = (Vec2)var98.decodeSerializableElement(var2, 69, (DeserializationStrategy)Vec2Serializer.INSTANCE, var80);
            var7 |= 32;
            var81 = var98.decodeIntElement(var2, 70);
            var7 |= 64;
            var82 = var98.decodeBooleanElement(var2, 71);
            var7 |= 128;
            var83 = var98.decodeBooleanElement(var2, 72);
            var7 |= 256;
            var84 = var98.decodeBooleanElement(var2, 73);
            var7 |= 512;
            var85 = var98.decodeBooleanElement(var2, 74);
            var7 |= 1024;
            var86 = (Vec2)var98.decodeSerializableElement(var2, 75, (DeserializationStrategy)Vec2Serializer.INSTANCE, var86);
            var7 |= 2048;
            var87 = var98.decodeBooleanElement(var2, 76);
            var7 |= 4096;
            var88 = var98.decodeBooleanElement(var2, 77);
            var7 |= 8192;
            var89 = var98.decodeBooleanElement(var2, 78);
            var7 |= 16384;
            var90 = (List)var98.decodeSerializableElement(var2, 79, (DeserializationStrategy)var99[79], var90);
            var7 |= 32768;
            var91 = var98.decodeBooleanElement(var2, 80);
            var7 |= 65536;
            var92 = var98.decodeDoubleElement(var2, 81);
            var7 |= 131072;
            var94 = (List)var98.decodeSerializableElement(var2, 82, (DeserializationStrategy)var99[82], var94);
            var7 |= 262144;
            var95 = var98.decodeFloatElement(var2, 83);
            var7 |= 524288;
            var96 = var98.decodeBooleanElement(var2, 84);
            var7 |= 1048576;
            var97 = var98.decodeFloatElement(var2, 85);
            var7 |= 2097152;
         } else {
            while (var3) {
               int var4 = var98.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var8 = var98.decodeFloatElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var9 = (Double)var98.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)DoubleSerializer.INSTANCE, var9);
                     var5 |= 2;
                     break;
                  case 2:
                     var10 = var98.decodeIntElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var11 = var98.decodeFloatElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var12 = var98.decodeFloatElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var13 = var98.decodeFloatElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var14 = var98.decodeIntElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var15 = (List)var98.decodeSerializableElement(var2, 7, (DeserializationStrategy)var99[7], var15);
                     var5 |= 128;
                     break;
                  case 8:
                     var16 = (AircraftDamageLayout)var98.decodeNullableSerializableElement(
                        var2, 8, (DeserializationStrategy)AircraftDamageLayout.$serializer.INSTANCE, var16
                     );
                     var5 |= 256;
                     break;
                  case 9:
                     var17 = (AircraftTerrainContact)var98.decodeNullableSerializableElement(
                        var2, 9, (DeserializationStrategy)AircraftTerrainContact.$serializer.INSTANCE, var17
                     );
                     var5 |= 512;
                     break;
                  case 10:
                     var18 = (List)var98.decodeSerializableElement(var2, 10, (DeserializationStrategy)var99[10], var18);
                     var5 |= 1024;
                     break;
                  case 11:
                     var19 = (Map)var98.decodeSerializableElement(var2, 11, (DeserializationStrategy)var99[11], var19);
                     var5 |= 2048;
                     break;
                  case 12:
                     var20 = (Map)var98.decodeSerializableElement(var2, 12, (DeserializationStrategy)var99[12], var20);
                     var5 |= 4096;
                     break;
                  case 13:
                     var21 = (VehicleRoofCoaxPitchFrame)var98.decodeNullableSerializableElement(
                        var2, 13, (DeserializationStrategy)VehicleRoofCoaxPitchFrame.$serializer.INSTANCE, var21
                     );
                     var5 |= 8192;
                     break;
                  case 14:
                     var22 = (VehicleAgs30PitchFrame)var98.decodeNullableSerializableElement(
                        var2, 14, (DeserializationStrategy)VehicleAgs30PitchFrame.$serializer.INSTANCE, var22
                     );
                     var5 |= 16384;
                     break;
                  case 15:
                     var23 = (ObjectToList)var98.decodeNullableSerializableElement(var2, 15, (DeserializationStrategy)var99[15], var23);
                     var5 |= 32768;
                     break;
                  case 16:
                     var24 = (ObjectToList)var98.decodeSerializableElement(var2, 16, (DeserializationStrategy)var99[16], var24);
                     var5 |= 65536;
                     break;
                  case 17:
                     var25 = var98.decodeFloatElement(var2, 17);
                     var5 |= 131072;
                     break;
                  case 18:
                     var26 = var98.decodeDoubleElement(var2, 18);
                     var5 |= 262144;
                     break;
                  case 19:
                     var28 = var98.decodeBooleanElement(var2, 19);
                     var5 |= 524288;
                     break;
                  case 20:
                     var29 = var98.decodeBooleanElement(var2, 20);
                     var5 |= 1048576;
                     break;
                  case 21:
                     var30 = var98.decodeDoubleElement(var2, 21);
                     var5 |= 2097152;
                     break;
                  case 22:
                     var32 = var98.decodeFloatElement(var2, 22);
                     var5 |= 4194304;
                     break;
                  case 23:
                     var33 = var98.decodeBooleanElement(var2, 23);
                     var5 |= 8388608;
                     break;
                  case 24:
                     var34 = var98.decodeBooleanElement(var2, 24);
                     var5 |= 16777216;
                     break;
                  case 25:
                     var35 = (AircraftCountermeasureDefinition)var98.decodeNullableSerializableElement(
                        var2, 25, (DeserializationStrategy)AircraftCountermeasureDefinition.$serializer.INSTANCE, var35
                     );
                     var5 |= 33554432;
                     break;
                  case 26:
                     var36 = var98.decodeBooleanElement(var2, 26);
                     var5 |= 67108864;
                     break;
                  case 27:
                     var37 = var98.decodeBooleanElement(var2, 27);
                     var5 |= 134217728;
                     break;
                  case 28:
                     var38 = (String)var98.decodeNullableSerializableElement(var2, 28, (DeserializationStrategy)StringSerializer.INSTANCE, var38);
                     var5 |= 268435456;
                     break;
                  case 29:
                     var39 = var98.decodeDoubleElement(var2, 29);
                     var5 |= 536870912;
                     break;
                  case 30:
                     var41 = var98.decodeBooleanElement(var2, 30);
                     var5 |= 1073741824;
                     break;
                  case 31:
                     var42 = var98.decodeBooleanElement(var2, 31);
                     var5 |= Integer.MIN_VALUE;
                     break;
                  case 32:
                     var43 = (ObjectToList)var98.decodeSerializableElement(var2, 32, (DeserializationStrategy)var99[32], var43);
                     var6 |= 1;
                     break;
                  case 33:
                     var44 = var98.decodeFloatElement(var2, 33);
                     var6 |= 2;
                     break;
                  case 34:
                     var45 = (DestroyInfo)var98.decodeSerializableElement(var2, 34, (DeserializationStrategy)DestroyInfo.$serializer.INSTANCE, var45);
                     var6 |= 4;
                     break;
                  case 35:
                     var46 = (SeekInfo)var98.decodeNullableSerializableElement(var2, 35, (DeserializationStrategy)SeekInfo.$serializer.INSTANCE, var46);
                     var6 |= 8;
                     break;
                  case 36:
                     var47 = (VehicleContainerType)var98.decodeSerializableElement(var2, 36, (DeserializationStrategy)var99[36], var47);
                     var6 |= 16;
                     break;
                  case 37:
                     var48 = var98.decodeBooleanElement(var2, 37);
                     var6 |= 32;
                     break;
                  case 38:
                     var49 = (ResourceLocation)var98.decodeSerializableElement(var2, 38, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var49);
                     var6 |= 64;
                     break;
                  case 39:
                     var50 = (ResourceLocation)var98.decodeNullableSerializableElement(
                        var2, 39, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var50
                     );
                     var6 |= 128;
                     break;
                  case 40:
                     var51 = (ModColor)var98.decodeSerializableElement(var2, 40, (DeserializationStrategy)ModColorSerializer.INSTANCE, var51);
                     var6 |= 256;
                     break;
                  case 41:
                     var52 = (VehicleType)var98.decodeSerializableElement(var2, 41, (DeserializationStrategy)var99[41], var52);
                     var6 |= 512;
                     break;
                  case 42:
                     var53 = (EngineType)var98.decodeSerializableElement(var2, 42, (DeserializationStrategy)var99[42], var53);
                     var6 |= 1024;
                     break;
                  case 43:
                     var54 = var98.decodeBooleanElement(var2, 43);
                     var6 |= 2048;
                     break;
                  case 44:
                     var55 = (JsonObject)var98.decodeSerializableElement(var2, 44, (DeserializationStrategy)GsonObjectSerializer.INSTANCE, var55);
                     var6 |= 4096;
                     break;
                  case 45:
                     var56 = (SoundEvent)var98.decodeSerializableElement(var2, 45, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var56);
                     var6 |= 8192;
                     break;
                  case 46:
                     var57 = (VehicleLoopSoundMode)var98.decodeSerializableElement(var2, 46, (DeserializationStrategy)var99[46], var57);
                     var6 |= 16384;
                     break;
                  case 47:
                     var58 = (VehicleLoopSoundMode)var98.decodeSerializableElement(var2, 47, (DeserializationStrategy)var99[47], var58);
                     var6 |= 32768;
                     break;
                  case 48:
                     var59 = (ResourceLocation)var98.decodeNullableSerializableElement(
                        var2, 48, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var59
                     );
                     var6 |= 65536;
                     break;
                  case 49:
                     var60 = (SoundEvent)var98.decodeSerializableElement(var2, 49, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var60);
                     var6 |= 131072;
                     break;
                  case 50:
                     var61 = (Vec3)var98.decodeSerializableElement(var2, 50, (DeserializationStrategy)Vec3Serializer.INSTANCE, var61);
                     var6 |= 262144;
                     break;
                  case 51:
                     var62 = var98.decodeBooleanElement(var2, 51);
                     var6 |= 524288;
                     break;
                  case 52:
                     var63 = var98.decodeFloatElement(var2, 52);
                     var6 |= 1048576;
                     break;
                  case 53:
                     var64 = (Map)var98.decodeSerializableElement(var2, 53, (DeserializationStrategy)var99[53], var64);
                     var6 |= 2097152;
                     break;
                  case 54:
                     var65 = (CollisionLevel)var98.decodeSerializableElement(var2, 54, (DeserializationStrategy)CollisionLevel.$serializer.INSTANCE, var65);
                     var6 |= 4194304;
                     break;
                  case 55:
                     var66 = (Vec3)var98.decodeNullableSerializableElement(var2, 55, (DeserializationStrategy)Vec3Serializer.INSTANCE, var66);
                     var6 |= 8388608;
                     break;
                  case 56:
                     var67 = (Vec2)var98.decodeSerializableElement(var2, 56, (DeserializationStrategy)Vec2Serializer.INSTANCE, var67);
                     var6 |= 16777216;
                     break;
                  case 57:
                     var68 = (Vec2)var98.decodeSerializableElement(var2, 57, (DeserializationStrategy)Vec2Serializer.INSTANCE, var68);
                     var6 |= 33554432;
                     break;
                  case 58:
                     var69 = (Vec2)var98.decodeSerializableElement(var2, 58, (DeserializationStrategy)Vec2Serializer.INSTANCE, var69);
                     var6 |= 67108864;
                     break;
                  case 59:
                     var70 = var98.decodeFloatElement(var2, 59);
                     var6 |= 134217728;
                     break;
                  case 60:
                     var71 = var98.decodeIntElement(var2, 60);
                     var6 |= 268435456;
                     break;
                  case 61:
                     var72 = var98.decodeFloatElement(var2, 61);
                     var6 |= 536870912;
                     break;
                  case 62:
                     var73 = var98.decodeStringElement(var2, 62);
                     var6 |= 1073741824;
                     break;
                  case 63:
                     var74 = (Vec3)var98.decodeSerializableElement(var2, 63, (DeserializationStrategy)Vec3Serializer.INSTANCE, var74);
                     var6 |= Integer.MIN_VALUE;
                     break;
                  case 64:
                     var75 = (Vec3)var98.decodeNullableSerializableElement(var2, 64, (DeserializationStrategy)Vec3Serializer.INSTANCE, var75);
                     var7 |= 1;
                     break;
                  case 65:
                     var76 = (Vec3)var98.decodeSerializableElement(var2, 65, (DeserializationStrategy)Vec3Serializer.INSTANCE, var76);
                     var7 |= 2;
                     break;
                  case 66:
                     var77 = (PassengerWeaponStationBinding)var98.decodeNullableSerializableElement(
                        var2, 66, (DeserializationStrategy)PassengerWeaponStationBinding.$serializer.INSTANCE, var77
                     );
                     var7 |= 4;
                     break;
                  case 67:
                     var78 = (Vec2)var98.decodeSerializableElement(var2, 67, (DeserializationStrategy)Vec2Serializer.INSTANCE, var78);
                     var7 |= 8;
                     break;
                  case 68:
                     var79 = (Vec2)var98.decodeSerializableElement(var2, 68, (DeserializationStrategy)Vec2Serializer.INSTANCE, var79);
                     var7 |= 16;
                     break;
                  case 69:
                     var80 = (Vec2)var98.decodeSerializableElement(var2, 69, (DeserializationStrategy)Vec2Serializer.INSTANCE, var80);
                     var7 |= 32;
                     break;
                  case 70:
                     var81 = var98.decodeIntElement(var2, 70);
                     var7 |= 64;
                     break;
                  case 71:
                     var82 = var98.decodeBooleanElement(var2, 71);
                     var7 |= 128;
                     break;
                  case 72:
                     var83 = var98.decodeBooleanElement(var2, 72);
                     var7 |= 256;
                     break;
                  case 73:
                     var84 = var98.decodeBooleanElement(var2, 73);
                     var7 |= 512;
                     break;
                  case 74:
                     var85 = var98.decodeBooleanElement(var2, 74);
                     var7 |= 1024;
                     break;
                  case 75:
                     var86 = (Vec2)var98.decodeSerializableElement(var2, 75, (DeserializationStrategy)Vec2Serializer.INSTANCE, var86);
                     var7 |= 2048;
                     break;
                  case 76:
                     var87 = var98.decodeBooleanElement(var2, 76);
                     var7 |= 4096;
                     break;
                  case 77:
                     var88 = var98.decodeBooleanElement(var2, 77);
                     var7 |= 8192;
                     break;
                  case 78:
                     var89 = var98.decodeBooleanElement(var2, 78);
                     var7 |= 16384;
                     break;
                  case 79:
                     var90 = (List)var98.decodeSerializableElement(var2, 79, (DeserializationStrategy)var99[79], var90);
                     var7 |= 32768;
                     break;
                  case 80:
                     var91 = var98.decodeBooleanElement(var2, 80);
                     var7 |= 65536;
                     break;
                  case 81:
                     var92 = var98.decodeDoubleElement(var2, 81);
                     var7 |= 131072;
                     break;
                  case 82:
                     var94 = (List)var98.decodeSerializableElement(var2, 82, (DeserializationStrategy)var99[82], var94);
                     var7 |= 262144;
                     break;
                  case 83:
                     var95 = var98.decodeFloatElement(var2, 83);
                     var7 |= 524288;
                     break;
                  case 84:
                     var96 = var98.decodeBooleanElement(var2, 84);
                     var7 |= 1048576;
                     break;
                  case 85:
                     var97 = var98.decodeFloatElement(var2, 85);
                     var7 |= 2097152;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var98.endStructure(var2);
         return new DefaultVehicleData(
            var5,
            var6,
            var7,
            var8,
            var9,
            var10,
            var11,
            var12,
            var13,
            var14,
            var15,
            var16,
            var17,
            var18,
            var19,
            var20,
            var21,
            var22,
            var23,
            var24,
            var25,
            var26,
            var28,
            var29,
            var30,
            var32,
            var33,
            var34,
            var35,
            var36,
            var37,
            var38,
            var39,
            var41,
            var42,
            var43,
            var44,
            var45,
            var46,
            var47,
            var48,
            var49,
            var50,
            var51,
            var52,
            var53,
            var54,
            var55,
            var56,
            var57,
            var58,
            var59,
            var60,
            var61,
            var62,
            var63,
            var64,
            var65,
            var66,
            var67,
            var68,
            var69,
            var70,
            var71,
            var72,
            var73,
            var74,
            var75,
            var76,
            var77,
            var78,
            var79,
            var80,
            var81,
            var82,
            var83,
            var84,
            var85,
            var86,
            var87,
            var88,
            var89,
            var90,
            var91,
            var92,
            var94,
            var95,
            var96,
            var97,
            null
         );
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = DefaultVehicleData.$childSerializers;
         return new KSerializer[]{
            FloatSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            IntSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            var1[7],
            BuiltinSerializersKt.getNullable((KSerializer)AircraftDamageLayout.$serializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)AircraftTerrainContact.$serializer.INSTANCE),
            var1[10],
            var1[11],
            var1[12],
            BuiltinSerializersKt.getNullable((KSerializer)VehicleRoofCoaxPitchFrame.$serializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)VehicleAgs30PitchFrame.$serializer.INSTANCE),
            BuiltinSerializersKt.getNullable(var1[15]),
            var1[16],
            FloatSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)AircraftCountermeasureDefinition.$serializer.INSTANCE),
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            DoubleSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            var1[32],
            FloatSerializer.INSTANCE,
            DestroyInfo.$serializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)SeekInfo.$serializer.INSTANCE),
            var1[36],
            BooleanSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            ModColorSerializer.INSTANCE,
            var1[41],
            var1[42],
            BooleanSerializer.INSTANCE,
            GsonObjectSerializer.INSTANCE,
            SoundEventSerializer.INSTANCE,
            var1[46],
            var1[47],
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            SoundEventSerializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            var1[53],
            CollisionLevel.$serializer.INSTANCE,
            BuiltinSerializersKt.getNullable(Vec3Serializer.INSTANCE),
            Vec2Serializer.INSTANCE,
            Vec2Serializer.INSTANCE,
            Vec2Serializer.INSTANCE,
            FloatSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            BuiltinSerializersKt.getNullable(Vec3Serializer.INSTANCE),
            Vec3Serializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)PassengerWeaponStationBinding.$serializer.INSTANCE),
            Vec2Serializer.INSTANCE,
            Vec2Serializer.INSTANCE,
            Vec2Serializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            Vec2Serializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            var1[79],
            BooleanSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            var1[82],
            FloatSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            FloatSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (DefaultVehicleData)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor("com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData", INSTANCE, 86);
         var0.addElement("MaxHealth", true);
         var0.addElement("LethalDirectCaliberMm", true);
         var0.addElement("RepairCooldown", true);
         var0.addElement("RepairAmount", true);
         var0.addElement("SelfHurtPercent", true);
         var0.addElement("SelfHurtAmount", true);
         var0.addElement("MaxEnergy", true);
         var0.addElement("OBB", true);
         var0.addElement("AircraftDamageLayout", true);
         var0.addElement("AircraftTerrainContact", true);
         var0.addElement("AircraftSurfaceModules", true);
         var0.addElement("AircraftSurfaceTransforms", true);
         var0.addElement("Attachments", true);
         var0.addElement("RoofCoaxPitch", true);
         var0.addElement("Ags30Pitch", true);
         var0.addElement("Seats", true);
         var0.addElement("WeaponPairs", true);
         var0.addElement("UpStep", true);
         var0.addElement("TrackDistanceMultiply", true);
         var0.addElement("KeepChunkLoaded", true);
         var0.addElement("ParkingBrakeWhenUnoccupied", true);
         var0.addElement("MouseSensitivity", true);
         var0.addElement("PassengerRenderScale", true);
         var0.addElement("AllowFreeCam", true);
         var0.addElement("HasDecoy", true);
         var0.addElement("Countermeasures", true);
         var0.addElement("ApplyDefaultDamageModifiers", true);
         var0.addElement("LightlyArmored", true);
         var0.addElement("DamageClass", true);
         var0.addElement("DeathChargeKg", true);
         var0.addElement("Afterburner", true);
         var0.addElement("SendHitParticles", true);
         var0.addElement("DamageModifiers", true);
         var0.addElement("Mass", true);
         var0.addElement("DestroyInfo", true);
         var0.addElement("SeekInfo", true);
         var0.addElement("VehicleContainerType", true);
         var0.addElement("HasUpgradeSlots", true);
         var0.addElement("VehicleIcon", true);
         var0.addElement("ContainerIcon", true);
         var0.addElement("HUDColor", true);
         var0.addElement("Type", true);
         var0.addElement("EngineType", true);
         var0.addElement("DriveAuthority", true);
         var0.addElement("EngineInfo", true);
         var0.addElement("EngineSound", true);
         var0.addElement("EngineSoundMode", true);
         var0.addElement("TrackSoundMode", true);
         var0.addElement("CustomSoundProfileId", true);
         var0.addElement("HornSound", true);
         var0.addElement("ThirdPersonCameraPos", true);
         var0.addElement("HasLowHealthWarning", true);
         var0.addElement("RotateOffsetHeight", true);
         var0.addElement("Weapons", true);
         var0.addElement("CollisionLevel", true);
         var0.addElement("TurretPos", true);
         var0.addElement("TurretTurnSpeed", true);
         var0.addElement("TurretYawRange", true);
         var0.addElement("TurretPitchRange", true);
         var0.addElement("HullAimTraverseSpeed", true);
         var0.addElement("TurretControllerIndex", true);
         var0.addElement("TurretCustomPitch", true);
         var0.addElement("HudType", true);
         var0.addElement("BarrelPos", true);
         var0.addElement("PassengerWeaponStationPos", true);
         var0.addElement("PassengerWeaponStationBarrelPos", true);
         var0.addElement("PassengerWeaponStationBinding", true);
         var0.addElement("PassengerWeaponStationTurnSpeed", true);
         var0.addElement("PassengerWeaponStationYawRange", true);
         var0.addElement("PassengerWeaponStationPitchRange", true);
         var0.addElement("PassengerWeaponStationControllerIndex", true);
         var0.addElement("RemoteWeaponStation", true);
         var0.addElement("HasCCIP", true);
         var0.addElement("HasFCS", true);
         var0.addElement("HasERA", true);
         var0.addElement("OpticalZoomRange", true);
         var0.addElement("HasNVD", true);
         var0.addElement("HasTVD", true);
         var0.addElement("HasAutoloader", true);
         var0.addElement("Fires", true);
         var0.addElement("UsePassengerCreativeAmmoBox", true);
         var0.addElement("Gravity", true);
         var0.addElement("TerrainCompat", true);
         var0.addElement("TerrainCompatRotateRate", true);
         var0.addElement("TerrainCompatFitPlane", true);
         var0.addElement("InertiaRotateRate", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final JsonObject resolveWeaponTemplate(@NotNull Map<String, JsonObject> weapons, @NotNull JsonObject own) {
         Intrinsics.checkNotNullParameter(weapons, "weapons");
         Intrinsics.checkNotNullParameter(own, "own");
         JsonObject value = own.deepCopy();
         JsonElement primitive = value.get("Template");
         if (primitive instanceof JsonPrimitive && ((JsonPrimitive)primitive).isString()) {
            value.remove("Template");
            JsonObject templateValue = (JsonObject)weapons.get(((JsonPrimitive)primitive).getAsString());
            if (templateValue != null) {
               JsonObject newValue = templateValue.deepCopy();

               for (Entry kv : value.entrySet()) {
                  newValue.add((String)kv.getKey(), (JsonElement)kv.getValue());
               }

               JsonElement templateSound = templateValue.get("SoundInfo");
               JsonElement ownSound = value.get("SoundInfo");
               if (templateSound instanceof JsonObject && ownSound instanceof JsonObject) {
                  JsonObject merged = ((JsonObject)templateSound).deepCopy();

                  for (Entry kv : ((JsonObject)ownSound).entrySet()) {
                     merged.add((String)kv.getKey(), ((JsonElement)kv.getValue()).deepCopy());
                  }

                  newValue.add("SoundInfo", (JsonElement)merged);
               }

               value = newValue;
            }
         }

         Intrinsics.checkNotNull(value);
         return value;
      }

      private final <T> T getConfigOrDefault(ConfigValue<T> config) {
         Object var2;
         try {
            var2 = config.get();
         } catch (Exception var4) {
            var2 = config.getDefault();
         }

         return (T)var2;
      }

      @NotNull
      public final KSerializer<DefaultVehicleData> serializer() {
         return (KSerializer<DefaultVehicleData>)DefaultVehicleData.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class SeatListView {
      @NotNull
      private final List<SeatInfo> source;
      @NotNull
      private final List<SeatInfo> view;

      public SeatListView(@NotNull List<SeatInfo> source) {
         Intrinsics.checkNotNullParameter(source, "source");
         super();
         this.source = source;
         List var10001 = Collections.unmodifiableList(this.source);
         Intrinsics.checkNotNullExpressionValue(var10001, "unmodifiableList(...)");
         this.view = var10001;
      }

      @NotNull
      public final List<SeatInfo> getSource() {
         return this.source;
      }

      @NotNull
      public final List<SeatInfo> getView() {
         return this.view;
      }
   }
}
