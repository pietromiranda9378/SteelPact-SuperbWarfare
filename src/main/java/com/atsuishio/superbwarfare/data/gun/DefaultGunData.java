package com.atsuishio.superbwarfare.data.gun;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.annotation.ServerOnly;
import com.atsuishio.superbwarfare.data.IDBasedData;
import com.atsuishio.superbwarfare.data.ModColor;
import com.atsuishio.superbwarfare.data.ModColorSerializer;
import com.atsuishio.superbwarfare.data.ObjectToList;
import com.atsuishio.superbwarfare.data.StringToObject;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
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
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class DefaultGunData implements IDBasedData<DefaultGunData> {
   @NotNull
   public static final DefaultGunData.Companion Companion = new DefaultGunData.Companion(null);
   @NotNull
   private transient String itemId = "";
   private transient boolean isDefaultData = true;
   private int maxDurability;
   @ServerOnly
   private int durabilityPerShoot = 1;
   private int maxEnergy;
   @ServerOnly
   private int maxReceiveEnergy = -1;
   @ServerOnly
   private int maxExtractEnergy = -1;
   private double recoilX;
   private double recoilY;
   private double recoil;
   private int recoilTime;
   private float recoilForce;
   @ServerOnly
   @Nullable
   private Vec3 shootShake;
   private double defaultZoom = 1.25;
   private double minZoom = this.defaultZoom;
   private double maxZoom = this.defaultZoom;
   private double spread;
   @JvmField
   public double damage;
   private double headshot = 1.5;
   @JvmField
   public double velocity;
   private int magazine;
   private int range = 128;
   private double meleeDamage;
   private int meleeDuration = 16;
   private int meleeDamageTime = 6;
   private int meleeAngle = 30;
   private double meleeRange;
   @ServerOnly
   @JvmField
   @NotNull
   public StringToObject<ProjectileInfo> projectile = new StringToObject<>(new ProjectileInfo());
   @ServerOnly
   @Nullable
   private ProjectileBeltProfile projectileBelt;
   @ServerOnly
   @NotNull
   private ObjectToList<StringToObject<AmmoConsumer>> projectileBeltAmmoType = new ObjectToList<>();
   private boolean requiresRetractedLandingGear;
   @Nullable
   private NominalBallisticsDescriptor nominalBallistics;
   @ServerOnly
   @NotNull
   private ShootPos shootPos = new ShootPos();
   @Nullable
   private SeekWeaponInfo seekWeaponInfo;
   private int ammoCostPerShoot = 1;
   private int projectileAmount = 1;
   private double weight = 1.0;
   @NotNull
   private String defaultFireMode = FireMode.SEMI.getTypeName();
   @NotNull
   private ObjectToList<StringToObject<FireModeInfo>> availableFireModes;
   @NotNull
   private Set<? extends ReloadType> reloadTypes;
   @Nullable
   private SeekType seekType;
   @NotNull
   private GunType gunType;
   @Nullable
   private Boolean autoReload;
   private boolean withdrawAmmoWhenChangeSlot;
   private boolean zoomReload;
   private boolean clearHoldProgressAfterShoot;
   private int burstAmount;
   private double bypassesArmor;
   @NotNull
   private ObjectToList<StringToObject<AmmoConsumer>> ammoConsumers;
   @Nullable
   private transient List<AmmoConsumer> ammoConsumersCache;
   @Nullable
   private transient List<FireModeInfo> fireModesCache;
   private boolean beltFed;
   private int normalReloadTime;
   private int emptyReloadTime;
   private boolean barrelMarker;
   @NotNull
   private List<? extends List<Double>> depletionReload;
   @NotNull
   private String mountGroup;
   @NotNull
   private String simultaneousFireGroup;
   private double simultaneousFireSpreadMultiplier;
   private int boltActionTime;
   private int prepareTime;
   private int prepareLoadTime;
   private int prepareAmmoLoadTime;
   private int prepareEmptyTime;
   private int iterativeTime;
   private int iterativeAmmoLoadTime;
   private int iterativeLoadAmount;
   private int finishTime;
   private int burstCooldown;
   @ServerOnly
   private double soundRadius;
   private int rpm;
   private double explosionDamage;
   private double explosionRadius;
   private double tntEquivalentKg;
   private double gravity;
   private int shootDelay;
   private boolean overheatEnabled;
   private double vehicleDirectDamageScale;
   @ServerOnly
   private double heatPerShoot;
   @NotNull
   private ObjectToList<String> availablePerks;
   @ServerOnly
   @NotNull
   private DamageReduce damageReduce;
   @ServerOnly
   private double naturalCooldown;
   @ServerOnly
   private double inWaterCooldownRate;
   @ServerOnly
   private double inSnowCooldownRate;
   @ServerOnly
   private double inFireCooldownRate;
   @ServerOnly
   private double inLavaCooldownRate;
   private double zoomSpreadRate;
   private int seekTime;
   private double seekAngle;
   private double seekRange;
   private double maxGuidedRange;
   private boolean canGuidedByRadar;
   private boolean affectedByStealthTarget;
   private double minTargetHeight;
   private double maxTargetHeight;
   @NotNull
   private SoundInfo soundInfo;
   @ServerOnly
   private int shootAnimationTime;
   @ServerOnly
   private int spreadAmount;
   @ServerOnly
   private int apDurability;
   @ServerOnly
   private int spreadAngle;
   @ServerOnly
   @NotNull
   private String shellType;
   @ServerOnly
   private int projectileLife;
   @ServerOnly
   private double proximityFuzeRadius;
   @ServerOnly
   private double proximityArmDistance;
   private boolean addShooterDeltaMovement;
   @NotNull
   private ResourceLocation icon;
   @NotNull
   private String crosshair;
   @NotNull
   private String crosshairZooming;
   @NotNull
   private ModColor crosshairColor;
   @Nullable
   private String name;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;
   @NotNull
   private static final ResourceLocation DEFAULT_ICON = Mod.Companion.loc("textures/gun_icon/default_icon.png");

   public DefaultGunData() {
      StringToObject[] var1 = new StringToObject[]{new StringToObject<>(new FireModeInfo())};
      this.availableFireModes = new ObjectToList<>(var1);
      this.reloadTypes = SetsKt.setOf(ReloadType.MAGAZINE);
      this.seekType = SeekType.NONE;
      this.gunType = GunType.SPECIAL;
      this.zoomReload = true;
      this.ammoConsumers = new ObjectToList<>();
      this.depletionReload = CollectionsKt.emptyList();
      this.mountGroup = "";
      this.simultaneousFireGroup = "";
      this.simultaneousFireSpreadMultiplier = 1.0;
      this.prepareAmmoLoadTime = 1;
      this.iterativeAmmoLoadTime = 1;
      this.iterativeLoadAmount = 1;
      this.burstCooldown = 30;
      this.rpm = 600;
      this.gravity = 0.05;
      this.overheatEnabled = true;
      this.vehicleDirectDamageScale = 1.0;
      String[] var2 = new String[]{
         "@Ammo",
         "superbwarfare:field_doctor",
         "superbwarfare:powerful_attraction",
         "superbwarfare:intelligent_chip",
         "superbwarfare:monster_hunter",
         "superbwarfare:vorpal_weapon",
         "!superbwarfare:micro_missile",
         "!superbwarfare:longer_wire",
         "!superbwarfare:cupid_arrow"
      };
      this.availablePerks = new ObjectToList<>(var2);
      this.damageReduce = new DamageReduce(null, 1, null);
      this.naturalCooldown = 0.25;
      this.inWaterCooldownRate = 1.1;
      this.inSnowCooldownRate = 1.5;
      this.inFireCooldownRate = 0.6;
      this.inLavaCooldownRate = 0.2;
      this.zoomSpreadRate = 0.1;
      this.seekTime = 20;
      this.seekAngle = 10.0;
      this.seekRange = 384.0;
      this.maxGuidedRange = 1024.0;
      this.canGuidedByRadar = true;
      this.affectedByStealthTarget = true;
      this.maxTargetHeight = 114514.0;
      this.soundInfo = new SoundInfo();
      this.spreadAmount = 10;
      this.apDurability = 50;
      this.spreadAngle = 15;
      this.shellType = "Default";
      this.projectileLife = 400;
      this.proximityArmDistance = 15.0;
      this.icon = DEFAULT_ICON;
      this.crosshair = "@GunDefault";
      this.crosshairZooming = "@Empty";
      this.crosshairColor = new ModColor();
   }

   @NotNull
   public final String getItemId() {
      return this.itemId;
   }

   public final void setItemId(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.itemId = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void getItemId$annotations() {
   }

   @NotNull
   @Override
   public String getId() {
      return this.itemId;
   }

   @Override
   public void setId(@NotNull String id) {
      Intrinsics.checkNotNullParameter(id, "id");
      this.itemId = id;
   }

   public final boolean isDefaultData() {
      return this.isDefaultData;
   }

   public final void setDefaultData(boolean var1) {
      this.isDefaultData = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   public static void isDefaultData$annotations() {
   }

   public final int getMaxDurability() {
      return this.maxDurability;
   }

   public final void setMaxDurability(int var1) {
      this.maxDurability = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxDurability")
   public static void getMaxDurability$annotations() {
   }

   public final int getDurabilityPerShoot() {
      return this.durabilityPerShoot;
   }

   public final void setDurabilityPerShoot(int var1) {
      this.durabilityPerShoot = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DurabilityPerShoot")
   public static void getDurabilityPerShoot$annotations() {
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

   public final int getMaxReceiveEnergy() {
      return this.maxReceiveEnergy;
   }

   public final void setMaxReceiveEnergy(int var1) {
      this.maxReceiveEnergy = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxReceiveEnergy")
   public static void getMaxReceiveEnergy$annotations() {
   }

   public final int getMaxExtractEnergy() {
      return this.maxExtractEnergy;
   }

   public final void setMaxExtractEnergy(int var1) {
      this.maxExtractEnergy = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxExtractEnergy")
   public static void getMaxExtractEnergy$annotations() {
   }

   public final double getRecoilX() {
      return this.recoilX;
   }

   public final void setRecoilX(double var1) {
      this.recoilX = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RecoilX")
   public static void getRecoilX$annotations() {
   }

   public final double getRecoilY() {
      return this.recoilY;
   }

   public final void setRecoilY(double var1) {
      this.recoilY = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RecoilY")
   public static void getRecoilY$annotations() {
   }

   public final double getRecoil() {
      return this.recoil;
   }

   public final void setRecoil(double var1) {
      this.recoil = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Recoil")
   public static void getRecoil$annotations() {
   }

   public final int getRecoilTime() {
      return this.recoilTime;
   }

   public final void setRecoilTime(int var1) {
      this.recoilTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RecoilTime")
   public static void getRecoilTime$annotations() {
   }

   public final float getRecoilForce() {
      return this.recoilForce;
   }

   public final void setRecoilForce(float var1) {
      this.recoilForce = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RecoilForce")
   public static void getRecoilForce$annotations() {
   }

   @Nullable
   public final Vec3 getShootShake() {
      return this.shootShake;
   }

   public final void setShootShake(@Nullable Vec3 var1) {
      this.shootShake = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ShootShake")
   public static void getShootShake$annotations() {
   }

   public final double getDefaultZoom() {
      return this.defaultZoom;
   }

   public final void setDefaultZoom(double var1) {
      this.defaultZoom = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DefaultZoom")
   public static void getDefaultZoom$annotations() {
   }

   public final double getMinZoom() {
      return this.minZoom;
   }

   public final void setMinZoom(double var1) {
      this.minZoom = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MinZoom")
   public static void getMinZoom$annotations() {
   }

   public final double getMaxZoom() {
      return this.maxZoom;
   }

   public final void setMaxZoom(double var1) {
      this.maxZoom = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxZoom")
   public static void getMaxZoom$annotations() {
   }

   public final double getSpread() {
      return this.spread;
   }

   public final void setSpread(double var1) {
      this.spread = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Spread")
   public static void getSpread$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Damage")
   public static void getDamage$annotations() {
   }

   public final double getHeadshot() {
      return this.headshot;
   }

   public final void setHeadshot(double var1) {
      this.headshot = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Headshot")
   public static void getHeadshot$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Velocity")
   public static void getVelocity$annotations() {
   }

   public final int getMagazine() {
      return this.magazine;
   }

   public final void setMagazine(int var1) {
      this.magazine = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Magazine")
   public static void getMagazine$annotations() {
   }

   public final int getRange() {
      return this.range;
   }

   public final void setRange(int var1) {
      this.range = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Range")
   public static void getRange$annotations() {
   }

   public final double getMeleeDamage() {
      return this.meleeDamage;
   }

   public final void setMeleeDamage(double var1) {
      this.meleeDamage = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MeleeDamage")
   public static void getMeleeDamage$annotations() {
   }

   public final int getMeleeDuration() {
      return this.meleeDuration;
   }

   public final void setMeleeDuration(int var1) {
      this.meleeDuration = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MeleeDuration")
   public static void getMeleeDuration$annotations() {
   }

   public final int getMeleeDamageTime() {
      return this.meleeDamageTime;
   }

   public final void setMeleeDamageTime(int var1) {
      this.meleeDamageTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MeleeDamageTime")
   public static void getMeleeDamageTime$annotations() {
   }

   public final int getMeleeAngle() {
      return this.meleeAngle;
   }

   public final void setMeleeAngle(int var1) {
      this.meleeAngle = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MeleeAngle")
   public static void getMeleeAngle$annotations() {
   }

   public final double getMeleeRange() {
      return this.meleeRange;
   }

   public final void setMeleeRange(double var1) {
      this.meleeRange = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MeleeRange")
   public static void getMeleeRange$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Projectile")
   public static void getProjectile$annotations() {
   }

   @Nullable
   public final ProjectileBeltProfile getProjectileBelt() {
      return this.projectileBelt;
   }

   public final void setProjectileBelt(@Nullable ProjectileBeltProfile var1) {
      this.projectileBelt = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ProjectileBelt")
   public static void getProjectileBelt$annotations() {
   }

   @NotNull
   public final ObjectToList<StringToObject<AmmoConsumer>> getProjectileBeltAmmoType() {
      return this.projectileBeltAmmoType;
   }

   public final void setProjectileBeltAmmoType(@NotNull ObjectToList<StringToObject<AmmoConsumer>> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.projectileBeltAmmoType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ProjectileBeltAmmoType")
   public static void getProjectileBeltAmmoType$annotations() {
   }

   @NotNull
   public final ProjectileInfo projectile() {
      return this.projectile.value;
   }

   public final boolean getRequiresRetractedLandingGear() {
      return this.requiresRetractedLandingGear;
   }

   public final void setRequiresRetractedLandingGear(boolean var1) {
      this.requiresRetractedLandingGear = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RequiresRetractedLandingGear")
   public static void getRequiresRetractedLandingGear$annotations() {
   }

   @Nullable
   public final NominalBallisticsDescriptor getNominalBallistics() {
      return this.nominalBallistics;
   }

   public final void setNominalBallistics(@Nullable NominalBallisticsDescriptor var1) {
      this.nominalBallistics = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("NominalBallistics")
   public static void getNominalBallistics$annotations() {
   }

   @NotNull
   public final ShootPos getShootPos() {
      return this.shootPos;
   }

   public final void setShootPos(@NotNull ShootPos var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.shootPos = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ShootPos")
   public static void getShootPos$annotations() {
   }

   @Nullable
   public final SeekWeaponInfo getSeekWeaponInfo() {
      return this.seekWeaponInfo;
   }

   public final void setSeekWeaponInfo(@Nullable SeekWeaponInfo var1) {
      this.seekWeaponInfo = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SeekWeaponInfo")
   public static void getSeekWeaponInfo$annotations() {
   }

   public final int getAmmoCostPerShoot() {
      return this.ammoCostPerShoot;
   }

   public final void setAmmoCostPerShoot(int var1) {
      this.ammoCostPerShoot = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AmmoCostPerShoot")
   public static void getAmmoCostPerShoot$annotations() {
   }

   public final int getProjectileAmount() {
      return this.projectileAmount;
   }

   public final void setProjectileAmount(int var1) {
      this.projectileAmount = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ProjectileAmount")
   public static void getProjectileAmount$annotations() {
   }

   public final double getWeight() {
      return this.weight;
   }

   public final void setWeight(double var1) {
      this.weight = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Weight")
   public static void getWeight$annotations() {
   }

   @NotNull
   public final String getDefaultFireMode() {
      return this.defaultFireMode;
   }

   public final void setDefaultFireMode(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.defaultFireMode = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DefaultFireMode")
   public static void getDefaultFireMode$annotations() {
   }

   @NotNull
   public final ObjectToList<StringToObject<FireModeInfo>> getAvailableFireModes() {
      return this.availableFireModes;
   }

   public final void setAvailableFireModes(@NotNull ObjectToList<StringToObject<FireModeInfo>> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.availableFireModes = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AvailableFireModes")
   public static void getAvailableFireModes$annotations() {
   }

   @NotNull
   public final List<FireModeInfo> availableFireModes() {
      Iterable $this$map$iv = this.availableFireModes.list;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         StringToObject it = (StringToObject)item$iv$iv;
         int $i$a$-map-DefaultGunData$availableFireModes$1 = 0;
         destination$iv$iv.add(it.value);
      }

      return (List<FireModeInfo>)destination$iv$iv;
   }

   @NotNull
   public final Set<ReloadType> getReloadTypes() {
      return this.reloadTypes;
   }

   public final void setReloadTypes(@NotNull Set<? extends ReloadType> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.reloadTypes = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ReloadTypes")
   public static void getReloadTypes$annotations() {
   }

   @Nullable
   public final SeekType getSeekType() {
      return this.seekType;
   }

   public final void setSeekType(@Nullable SeekType var1) {
      this.seekType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SeekType")
   public static void getSeekType$annotations() {
   }

   @NotNull
   public final GunType getGunType() {
      return this.gunType;
   }

   public final void setGunType(@NotNull GunType var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.gunType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("GunType")
   public static void getGunType$annotations() {
   }

   @Nullable
   public final Boolean getAutoReload() {
      return this.autoReload;
   }

   public final void setAutoReload(@Nullable Boolean var1) {
      this.autoReload = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AutoReload")
   public static void getAutoReload$annotations() {
   }

   public final boolean getWithdrawAmmoWhenChangeSlot() {
      return this.withdrawAmmoWhenChangeSlot;
   }

   public final void setWithdrawAmmoWhenChangeSlot(boolean var1) {
      this.withdrawAmmoWhenChangeSlot = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("WithdrawAmmoWhenChangeSlot")
   public static void getWithdrawAmmoWhenChangeSlot$annotations() {
   }

   public final boolean getZoomReload() {
      return this.zoomReload;
   }

   public final void setZoomReload(boolean var1) {
      this.zoomReload = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ZoomReload")
   public static void getZoomReload$annotations() {
   }

   public final boolean getClearHoldProgressAfterShoot() {
      return this.clearHoldProgressAfterShoot;
   }

   public final void setClearHoldProgressAfterShoot(boolean var1) {
      this.clearHoldProgressAfterShoot = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ClearHoldProgressAfterShoot")
   public static void getClearHoldProgressAfterShoot$annotations() {
   }

   public final int getBurstAmount() {
      return this.burstAmount;
   }

   public final void setBurstAmount(int var1) {
      this.burstAmount = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("BurstAmount")
   public static void getBurstAmount$annotations() {
   }

   public final double getBypassesArmor() {
      return this.bypassesArmor;
   }

   public final void setBypassesArmor(double var1) {
      this.bypassesArmor = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("BypassesArmor")
   public static void getBypassesArmor$annotations() {
   }

   @NotNull
   public final ObjectToList<StringToObject<AmmoConsumer>> getAmmoConsumers() {
      return this.ammoConsumers;
   }

   public final void setAmmoConsumers(@NotNull ObjectToList<StringToObject<AmmoConsumer>> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.ammoConsumers = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AmmoType")
   public static void getAmmoConsumers$annotations() {
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getAmmoConsumersCache$annotations() {
   }

   @NotNull
   public final List<AmmoConsumer> getProcessedAmmoConsumers() {
      if (this.ammoConsumersCache == null) {
         Iterable $this$filter$iv = this.ammoConsumers.list;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$filter$iv) {
            StringToObject c = (StringToObject)item$iv$iv;
            int $i$a$-map-DefaultGunData$getProcessedAmmoConsumers$1 = 0;
            if (!((AmmoConsumer)c.value).initialized()) {
               ((AmmoConsumer)c.value).init();
            }

            destination$iv$iv.add(c.value);
         }

         $this$filter$iv = (Iterable & List)destination$iv$iv;
         $i$f$map = 0;
         destination$iv$iv = new ArrayList();
         $i$f$mapTo = 0;

         for (Object element$iv$iv : $this$filter$iv) {
            AmmoConsumer c = (AmmoConsumer)element$iv$iv;
            int $i$a$-filter-DefaultGunData$getProcessedAmmoConsumers$2 = 0;
            boolean var10000;
            if (c.getType() == AmmoConsumer.AmmoConsumeType.INVALID) {
               Mod.LOGGER.warn("invalid ammo string {} for {}", c.getAmmo(), this.getId());
               var10000 = false;
            } else {
               var10000 = true;
            }

            if (var10000) {
               destination$iv$iv.add(element$iv$iv);
            }
         }

         this.ammoConsumersCache = (List<AmmoConsumer>)destination$iv$iv;
      }

      List var20 = this.ammoConsumersCache;
      Intrinsics.checkNotNull(this.ammoConsumersCache);
      return var20;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Transient
   private static void getFireModesCache$annotations() {
   }

   @NotNull
   public final List<FireModeInfo> getFireModes() {
      if (this.fireModesCache == null) {
         Iterable $this$map$iv = this.availableFireModes.list;
         int $i$f$map = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
         int $i$f$mapTo = 0;

         for (Object item$iv$iv : $this$map$iv) {
            StringToObject it = (StringToObject)item$iv$iv;
            int $i$a$-map-DefaultGunData$fireModes$1 = 0;
            destination$iv$iv.add(it.value);
         }

         this.fireModesCache = (List<FireModeInfo>)destination$iv$iv;
      }

      List var10000 = this.fireModesCache;
      Intrinsics.checkNotNull(this.fireModesCache);
      return var10000;
   }

   public final boolean getBeltFed() {
      return this.beltFed;
   }

   public final void setBeltFed(boolean var1) {
      this.beltFed = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("BeltFed")
   public static void getBeltFed$annotations() {
   }

   public final int getNormalReloadTime() {
      return this.normalReloadTime;
   }

   public final void setNormalReloadTime(int var1) {
      this.normalReloadTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("NormalReloadTime")
   public static void getNormalReloadTime$annotations() {
   }

   public final int getEmptyReloadTime() {
      return this.emptyReloadTime;
   }

   public final void setEmptyReloadTime(int var1) {
      this.emptyReloadTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EmptyReloadTime")
   public static void getEmptyReloadTime$annotations() {
   }

   public final boolean getBarrelMarker() {
      return this.barrelMarker;
   }

   public final void setBarrelMarker(boolean var1) {
      this.barrelMarker = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("BarrelMarker")
   public static void getBarrelMarker$annotations() {
   }

   @NotNull
   public final List<List<Double>> getDepletionReload() {
      return (List<List<Double>>)this.depletionReload;
   }

   public final void setDepletionReload(@NotNull List<? extends List<Double>> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.depletionReload = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DepletionReload")
   public static void getDepletionReload$annotations() {
   }

   @NotNull
   public final String getMountGroup() {
      return this.mountGroup;
   }

   public final void setMountGroup(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.mountGroup = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MountGroup")
   public static void getMountGroup$annotations() {
   }

   @NotNull
   public final String getSimultaneousFireGroup() {
      return this.simultaneousFireGroup;
   }

   public final void setSimultaneousFireGroup(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.simultaneousFireGroup = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SimultaneousFireGroup")
   public static void getSimultaneousFireGroup$annotations() {
   }

   public final double getSimultaneousFireSpreadMultiplier() {
      return this.simultaneousFireSpreadMultiplier;
   }

   public final void setSimultaneousFireSpreadMultiplier(double var1) {
      this.simultaneousFireSpreadMultiplier = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SimultaneousFireSpreadMultiplier")
   public static void getSimultaneousFireSpreadMultiplier$annotations() {
   }

   public final int getBoltActionTime() {
      return this.boltActionTime;
   }

   public final void setBoltActionTime(int var1) {
      this.boltActionTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("BoltActionTime")
   public static void getBoltActionTime$annotations() {
   }

   public final int getPrepareTime() {
      return this.prepareTime;
   }

   public final void setPrepareTime(int var1) {
      this.prepareTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PrepareTime")
   public static void getPrepareTime$annotations() {
   }

   public final int getPrepareLoadTime() {
      return this.prepareLoadTime;
   }

   public final void setPrepareLoadTime(int var1) {
      this.prepareLoadTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PrepareLoadTime")
   public static void getPrepareLoadTime$annotations() {
   }

   public final int getPrepareAmmoLoadTime() {
      return this.prepareAmmoLoadTime;
   }

   public final void setPrepareAmmoLoadTime(int var1) {
      this.prepareAmmoLoadTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PrepareAmmoLoadTime")
   public static void getPrepareAmmoLoadTime$annotations() {
   }

   public final int getPrepareEmptyTime() {
      return this.prepareEmptyTime;
   }

   public final void setPrepareEmptyTime(int var1) {
      this.prepareEmptyTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PrepareEmptyTime")
   public static void getPrepareEmptyTime$annotations() {
   }

   public final int getIterativeTime() {
      return this.iterativeTime;
   }

   public final void setIterativeTime(int var1) {
      this.iterativeTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("IterativeTime")
   public static void getIterativeTime$annotations() {
   }

   public final int getIterativeAmmoLoadTime() {
      return this.iterativeAmmoLoadTime;
   }

   public final void setIterativeAmmoLoadTime(int var1) {
      this.iterativeAmmoLoadTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("IterativeAmmoLoadTime")
   public static void getIterativeAmmoLoadTime$annotations() {
   }

   public final int getIterativeLoadAmount() {
      return this.iterativeLoadAmount;
   }

   public final void setIterativeLoadAmount(int var1) {
      this.iterativeLoadAmount = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("IterativeLoadAmount")
   public static void getIterativeLoadAmount$annotations() {
   }

   public final int getFinishTime() {
      return this.finishTime;
   }

   public final void setFinishTime(int var1) {
      this.finishTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("FinishTime")
   public static void getFinishTime$annotations() {
   }

   public final int getBurstCooldown() {
      return this.burstCooldown;
   }

   public final void setBurstCooldown(int var1) {
      this.burstCooldown = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("BurstCooldown")
   public static void getBurstCooldown$annotations() {
   }

   public final double getSoundRadius() {
      return this.soundRadius;
   }

   public final void setSoundRadius(double var1) {
      this.soundRadius = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SoundRadius")
   public static void getSoundRadius$annotations() {
   }

   public final int getRpm() {
      return this.rpm;
   }

   public final void setRpm(int var1) {
      this.rpm = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RPM")
   public static void getRpm$annotations() {
   }

   public final double getExplosionDamage() {
      return this.explosionDamage;
   }

   public final void setExplosionDamage(double var1) {
      this.explosionDamage = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ExplosionDamage")
   public static void getExplosionDamage$annotations() {
   }

   public final double getExplosionRadius() {
      return this.explosionRadius;
   }

   public final void setExplosionRadius(double var1) {
      this.explosionRadius = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ExplosionRadius")
   public static void getExplosionRadius$annotations() {
   }

   public final double getTntEquivalentKg() {
      return this.tntEquivalentKg;
   }

   public final void setTntEquivalentKg(double var1) {
      this.tntEquivalentKg = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("TntEquivalentKg")
   public static void getTntEquivalentKg$annotations() {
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

   public final int getShootDelay() {
      return this.shootDelay;
   }

   public final void setShootDelay(int var1) {
      this.shootDelay = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ShootDelay")
   public static void getShootDelay$annotations() {
   }

   public final boolean getOverheatEnabled() {
      return this.overheatEnabled;
   }

   public final void setOverheatEnabled(boolean var1) {
      this.overheatEnabled = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("OverheatEnabled")
   public static void getOverheatEnabled$annotations() {
   }

   public final double getVehicleDirectDamageScale() {
      return this.vehicleDirectDamageScale;
   }

   public final void setVehicleDirectDamageScale(double var1) {
      this.vehicleDirectDamageScale = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("VehicleDirectDamageScale")
   public static void getVehicleDirectDamageScale$annotations() {
   }

   public final double getHeatPerShoot() {
      return this.heatPerShoot;
   }

   public final void setHeatPerShoot(double var1) {
      this.heatPerShoot = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HeatPerShoot")
   public static void getHeatPerShoot$annotations() {
   }

   @NotNull
   public final ObjectToList<String> getAvailablePerks() {
      return this.availablePerks;
   }

   public final void setAvailablePerks(@NotNull ObjectToList<String> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.availablePerks = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AvailablePerks")
   public static void getAvailablePerks$annotations() {
   }

   @NotNull
   public final List<String> availablePerks() {
      return this.availablePerks.list;
   }

   @NotNull
   public final DamageReduce getDamageReduce() {
      return this.damageReduce;
   }

   public final void setDamageReduce(@NotNull DamageReduce var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.damageReduce = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DamageReduce")
   public static void getDamageReduce$annotations() {
   }

   public final double getNaturalCooldown() {
      return this.naturalCooldown;
   }

   public final void setNaturalCooldown(double var1) {
      this.naturalCooldown = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("NaturalCooldown")
   public static void getNaturalCooldown$annotations() {
   }

   public final double getInWaterCooldownRate() {
      return this.inWaterCooldownRate;
   }

   public final void setInWaterCooldownRate(double var1) {
      this.inWaterCooldownRate = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("InWaterCooldownRate")
   public static void getInWaterCooldownRate$annotations() {
   }

   public final double getInSnowCooldownRate() {
      return this.inSnowCooldownRate;
   }

   public final void setInSnowCooldownRate(double var1) {
      this.inSnowCooldownRate = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("InSnowCooldownRate")
   public static void getInSnowCooldownRate$annotations() {
   }

   public final double getInFireCooldownRate() {
      return this.inFireCooldownRate;
   }

   public final void setInFireCooldownRate(double var1) {
      this.inFireCooldownRate = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("InFireCooldownRate")
   public static void getInFireCooldownRate$annotations() {
   }

   public final double getInLavaCooldownRate() {
      return this.inLavaCooldownRate;
   }

   public final void setInLavaCooldownRate(double var1) {
      this.inLavaCooldownRate = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("InLavaCooldownRate")
   public static void getInLavaCooldownRate$annotations() {
   }

   public final double getZoomSpreadRate() {
      return this.zoomSpreadRate;
   }

   public final void setZoomSpreadRate(double var1) {
      this.zoomSpreadRate = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ZoomSpreadRate")
   public static void getZoomSpreadRate$annotations() {
   }

   public final int getSeekTime() {
      return this.seekTime;
   }

   public final void setSeekTime(int var1) {
      this.seekTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SeekTime")
   public static void getSeekTime$annotations() {
   }

   public final double getSeekAngle() {
      return this.seekAngle;
   }

   public final void setSeekAngle(double var1) {
      this.seekAngle = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SeekAngle")
   public static void getSeekAngle$annotations() {
   }

   public final double getSeekRange() {
      return this.seekRange;
   }

   public final void setSeekRange(double var1) {
      this.seekRange = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SeekRange")
   public static void getSeekRange$annotations() {
   }

   public final double getMaxGuidedRange() {
      return this.maxGuidedRange;
   }

   public final void setMaxGuidedRange(double var1) {
      this.maxGuidedRange = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxGuidedRange")
   public static void getMaxGuidedRange$annotations() {
   }

   public final boolean getCanGuidedByRadar() {
      return this.canGuidedByRadar;
   }

   public final void setCanGuidedByRadar(boolean var1) {
      this.canGuidedByRadar = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("CanGuidedByRadar")
   public static void getCanGuidedByRadar$annotations() {
   }

   public final boolean getAffectedByStealthTarget() {
      return this.affectedByStealthTarget;
   }

   public final void setAffectedByStealthTarget(boolean var1) {
      this.affectedByStealthTarget = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AffectedByStealthTarget")
   public static void getAffectedByStealthTarget$annotations() {
   }

   public final double getMinTargetHeight() {
      return this.minTargetHeight;
   }

   public final void setMinTargetHeight(double var1) {
      this.minTargetHeight = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MinTargetHeight")
   public static void getMinTargetHeight$annotations() {
   }

   public final double getMaxTargetHeight() {
      return this.maxTargetHeight;
   }

   public final void setMaxTargetHeight(double var1) {
      this.maxTargetHeight = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxTargetHeight")
   public static void getMaxTargetHeight$annotations() {
   }

   @NotNull
   public final SoundInfo getSoundInfo() {
      return this.soundInfo;
   }

   public final void setSoundInfo(@NotNull SoundInfo var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.soundInfo = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SoundInfo")
   public static void getSoundInfo$annotations() {
   }

   public final int getShootAnimationTime() {
      return this.shootAnimationTime;
   }

   public final void setShootAnimationTime(int var1) {
      this.shootAnimationTime = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ShootAnimationTime")
   public static void getShootAnimationTime$annotations() {
   }

   public final int getSpreadAmount() {
      return this.spreadAmount;
   }

   public final void setSpreadAmount(int var1) {
      this.spreadAmount = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SpreadAmount")
   public static void getSpreadAmount$annotations() {
   }

   public final int getApDurability() {
      return this.apDurability;
   }

   public final void setApDurability(int var1) {
      this.apDurability = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ApDurability")
   public static void getApDurability$annotations() {
   }

   public final int getSpreadAngle() {
      return this.spreadAngle;
   }

   public final void setSpreadAngle(int var1) {
      this.spreadAngle = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SpreadAngle")
   public static void getSpreadAngle$annotations() {
   }

   @NotNull
   public final String getShellType() {
      return this.shellType;
   }

   public final void setShellType(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.shellType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ShellType")
   public static void getShellType$annotations() {
   }

   public final int getProjectileLife() {
      return this.projectileLife;
   }

   public final void setProjectileLife(int var1) {
      this.projectileLife = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ProjectileLife")
   public static void getProjectileLife$annotations() {
   }

   public final double getProximityFuzeRadius() {
      return this.proximityFuzeRadius;
   }

   public final void setProximityFuzeRadius(double var1) {
      this.proximityFuzeRadius = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ProximityFuzeRadius")
   public static void getProximityFuzeRadius$annotations() {
   }

   public final double getProximityArmDistance() {
      return this.proximityArmDistance;
   }

   public final void setProximityArmDistance(double var1) {
      this.proximityArmDistance = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ProximityArmDistance")
   public static void getProximityArmDistance$annotations() {
   }

   public final boolean getAddShooterDeltaMovement() {
      return this.addShooterDeltaMovement;
   }

   public final void setAddShooterDeltaMovement(boolean var1) {
      this.addShooterDeltaMovement = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AddShooterDeltaMovement")
   public static void getAddShooterDeltaMovement$annotations() {
   }

   @NotNull
   public final ResourceLocation getIcon() {
      return this.icon;
   }

   public final void setIcon(@NotNull ResourceLocation var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.icon = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Icon")
   public static void getIcon$annotations() {
   }

   @NotNull
   public final String getCrosshair() {
      return this.crosshair;
   }

   public final void setCrosshair(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.crosshair = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Crosshair")
   public static void getCrosshair$annotations() {
   }

   @NotNull
   public final String getCrosshairZooming() {
      return this.crosshairZooming;
   }

   public final void setCrosshairZooming(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.crosshairZooming = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("CrosshairZooming")
   public static void getCrosshairZooming$annotations() {
   }

   @NotNull
   public final ModColor getCrosshairColor() {
      return this.crosshairColor;
   }

   public final void setCrosshairColor(@NotNull ModColor var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.crosshairColor = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("CrosshairColor")
   public static void getCrosshairColor$annotations() {
   }

   @Nullable
   public final String getName() {
      return this.name;
   }

   public final void setName(@Nullable String var1) {
      this.name = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Name")
   public static void getName$annotations() {
   }

   @Override
   public void limit() {
      this.maxDurability = Math.max(0, this.maxDurability);
      this.durabilityPerShoot = Math.max(0, this.durabilityPerShoot);
      this.maxEnergy = Math.max(0, this.maxEnergy);
      int temp = RangesKt.coerceIn(this.maxReceiveEnergy, -1, this.maxEnergy);
      this.maxReceiveEnergy = temp < 0 ? this.maxEnergy : temp;
      temp = RangesKt.coerceIn(this.maxExtractEnergy, -1, this.maxEnergy);
      this.maxExtractEnergy = temp < 0 ? this.maxEnergy : temp;
      this.meleeDuration = Math.max(1, this.meleeDuration);
      this.meleeAngle = RangesKt.coerceIn(this.meleeAngle, 1, 180);
      this.zoomSpreadRate = RangesKt.coerceIn(this.zoomSpreadRate, 0.0, 1.0);
      this.range = Math.max(1, this.range);
      this.meleeDamageTime = Math.min(this.meleeDuration - 1, this.meleeDamageTime);
      this.ammoCostPerShoot = Math.max(0, this.ammoCostPerShoot);
      this.projectileAmount = Math.max(0, this.projectileAmount);
      this.weight = Math.max(1.0, this.weight);
      this.magazine = this.projectileAmount == 0 && this.meleeDamage > 0.0 ? 0 : Math.max(0, this.magazine);
      if (this.seekType == null) {
         this.seekType = SeekType.NONE;
      }

      this.burstAmount = Math.max(0, this.burstAmount);
      this.rpm = RangesKt.coerceIn(this.rpm, 1, 114514);
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(DefaultGunData self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : self.maxDurability != 0) {
         output.encodeIntElement(serialDesc, 0, self.maxDurability);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.durabilityPerShoot != 1) {
         output.encodeIntElement(serialDesc, 1, self.durabilityPerShoot);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : self.maxEnergy != 0) {
         output.encodeIntElement(serialDesc, 2, self.maxEnergy);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.maxReceiveEnergy != -1) {
         output.encodeIntElement(serialDesc, 3, self.maxReceiveEnergy);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : self.maxExtractEnergy != -1) {
         output.encodeIntElement(serialDesc, 4, self.maxExtractEnergy);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : Double.compare(self.recoilX, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 5, self.recoilX);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : Double.compare(self.recoilY, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 6, self.recoilY);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : Double.compare(self.recoil, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 7, self.recoil);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : self.recoilTime != 0) {
         output.encodeIntElement(serialDesc, 8, self.recoilTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : Float.compare(self.recoilForce, 0.0F) != 0) {
         output.encodeFloatElement(serialDesc, 9, self.recoilForce);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 10) ? true : self.shootShake != null) {
         output.encodeNullableSerializableElement(serialDesc, 10, (SerializationStrategy)Vec3Serializer.INSTANCE, self.shootShake);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 11) ? true : Double.compare(self.defaultZoom, 1.25) != 0) {
         output.encodeDoubleElement(serialDesc, 11, self.defaultZoom);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 12) ? true : Double.compare(self.minZoom, self.defaultZoom) != 0) {
         output.encodeDoubleElement(serialDesc, 12, self.minZoom);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 13) ? true : Double.compare(self.maxZoom, self.defaultZoom) != 0) {
         output.encodeDoubleElement(serialDesc, 13, self.maxZoom);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 14) ? true : Double.compare(self.spread, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 14, self.spread);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 15) ? true : Double.compare(self.damage, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 15, self.damage);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 16) ? true : Double.compare(self.headshot, 1.5) != 0) {
         output.encodeDoubleElement(serialDesc, 16, self.headshot);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 17) ? true : Double.compare(self.velocity, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 17, self.velocity);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 18) ? true : self.magazine != 0) {
         output.encodeIntElement(serialDesc, 18, self.magazine);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 19) ? true : self.range != 128) {
         output.encodeIntElement(serialDesc, 19, self.range);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 20) ? true : Double.compare(self.meleeDamage, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 20, self.meleeDamage);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 21) ? true : self.meleeDuration != 16) {
         output.encodeIntElement(serialDesc, 21, self.meleeDuration);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 22) ? true : self.meleeDamageTime != 6) {
         output.encodeIntElement(serialDesc, 22, self.meleeDamageTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 23) ? true : self.meleeAngle != 30) {
         output.encodeIntElement(serialDesc, 23, self.meleeAngle);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 24) ? true : Double.compare(self.meleeRange, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 24, self.meleeRange);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 25) ? true : !Intrinsics.areEqual(self.projectile, new StringToObject<>(new ProjectileInfo()))) {
         output.encodeSerializableElement(serialDesc, 25, (SerializationStrategy)var3[25], self.projectile);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 26) ? true : self.projectileBelt != null) {
         output.encodeNullableSerializableElement(serialDesc, 26, (SerializationStrategy)ProjectileBeltProfile.$serializer.INSTANCE, self.projectileBelt);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 27) ? true : !Intrinsics.areEqual(self.projectileBeltAmmoType, new ObjectToList<>())) {
         output.encodeSerializableElement(serialDesc, 27, (SerializationStrategy)var3[27], self.projectileBeltAmmoType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 28) ? true : self.requiresRetractedLandingGear) {
         output.encodeBooleanElement(serialDesc, 28, self.requiresRetractedLandingGear);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 29) ? true : self.nominalBallistics != null) {
         output.encodeNullableSerializableElement(
            serialDesc, 29, (SerializationStrategy)NominalBallisticsDescriptor.$serializer.INSTANCE, self.nominalBallistics
         );
      }

      if (output.shouldEncodeElementDefault(serialDesc, 30) ? true : !Intrinsics.areEqual(self.shootPos, new ShootPos())) {
         output.encodeSerializableElement(serialDesc, 30, (SerializationStrategy)ShootPos.$serializer.INSTANCE, self.shootPos);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 31) ? true : self.seekWeaponInfo != null) {
         output.encodeNullableSerializableElement(serialDesc, 31, (SerializationStrategy)SeekWeaponInfo.$serializer.INSTANCE, self.seekWeaponInfo);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 32) ? true : self.ammoCostPerShoot != 1) {
         output.encodeIntElement(serialDesc, 32, self.ammoCostPerShoot);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 33) ? true : self.projectileAmount != 1) {
         output.encodeIntElement(serialDesc, 33, self.projectileAmount);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 34) ? true : Double.compare(self.weight, 1.0) != 0) {
         output.encodeDoubleElement(serialDesc, 34, self.weight);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 35) ? true : !Intrinsics.areEqual(self.defaultFireMode, FireMode.SEMI.getTypeName())) {
         output.encodeStringElement(serialDesc, 35, self.defaultFireMode);
      }

      boolean var10000;
      if (output.shouldEncodeElementDefault(serialDesc, 36)) {
         var10000 = true;
      } else {
         ObjectToList var6 = self.availableFireModes;
         StringToObject[] var4 = new StringToObject[]{new StringToObject<>(new FireModeInfo())};
         var10000 = !Intrinsics.areEqual(var6, new ObjectToList<>(var4));
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 36, (SerializationStrategy)var3[36], self.availableFireModes);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 37) ? true : !Intrinsics.areEqual(self.reloadTypes, SetsKt.setOf(ReloadType.MAGAZINE))) {
         output.encodeSerializableElement(serialDesc, 37, (SerializationStrategy)var3[37], self.reloadTypes);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 38) ? true : self.seekType != SeekType.NONE) {
         output.encodeNullableSerializableElement(serialDesc, 38, (SerializationStrategy)var3[38], self.seekType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 39) ? true : self.gunType != GunType.SPECIAL) {
         output.encodeSerializableElement(serialDesc, 39, (SerializationStrategy)var3[39], self.gunType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 40) ? true : self.autoReload != null) {
         output.encodeNullableSerializableElement(serialDesc, 40, (SerializationStrategy)BooleanSerializer.INSTANCE, self.autoReload);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 41) ? true : self.withdrawAmmoWhenChangeSlot) {
         output.encodeBooleanElement(serialDesc, 41, self.withdrawAmmoWhenChangeSlot);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 42) ? true : !self.zoomReload) {
         output.encodeBooleanElement(serialDesc, 42, self.zoomReload);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 43) ? true : self.clearHoldProgressAfterShoot) {
         output.encodeBooleanElement(serialDesc, 43, self.clearHoldProgressAfterShoot);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 44) ? true : self.burstAmount != 0) {
         output.encodeIntElement(serialDesc, 44, self.burstAmount);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 45) ? true : Double.compare(self.bypassesArmor, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 45, self.bypassesArmor);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 46) ? true : !Intrinsics.areEqual(self.ammoConsumers, new ObjectToList<>())) {
         output.encodeSerializableElement(serialDesc, 46, (SerializationStrategy)var3[46], self.ammoConsumers);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 47) ? true : self.beltFed) {
         output.encodeBooleanElement(serialDesc, 47, self.beltFed);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 48) ? true : self.normalReloadTime != 0) {
         output.encodeIntElement(serialDesc, 48, self.normalReloadTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 49) ? true : self.emptyReloadTime != 0) {
         output.encodeIntElement(serialDesc, 49, self.emptyReloadTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 50) ? true : self.barrelMarker) {
         output.encodeBooleanElement(serialDesc, 50, self.barrelMarker);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 51) ? true : !Intrinsics.areEqual(self.depletionReload, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 51, (SerializationStrategy)var3[51], self.depletionReload);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 52) ? true : !Intrinsics.areEqual(self.mountGroup, "")) {
         output.encodeStringElement(serialDesc, 52, self.mountGroup);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 53) ? true : !Intrinsics.areEqual(self.simultaneousFireGroup, "")) {
         output.encodeStringElement(serialDesc, 53, self.simultaneousFireGroup);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 54) ? true : Double.compare(self.simultaneousFireSpreadMultiplier, 1.0) != 0) {
         output.encodeDoubleElement(serialDesc, 54, self.simultaneousFireSpreadMultiplier);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 55) ? true : self.boltActionTime != 0) {
         output.encodeIntElement(serialDesc, 55, self.boltActionTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 56) ? true : self.prepareTime != 0) {
         output.encodeIntElement(serialDesc, 56, self.prepareTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 57) ? true : self.prepareLoadTime != 0) {
         output.encodeIntElement(serialDesc, 57, self.prepareLoadTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 58) ? true : self.prepareAmmoLoadTime != 1) {
         output.encodeIntElement(serialDesc, 58, self.prepareAmmoLoadTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 59) ? true : self.prepareEmptyTime != 0) {
         output.encodeIntElement(serialDesc, 59, self.prepareEmptyTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 60) ? true : self.iterativeTime != 0) {
         output.encodeIntElement(serialDesc, 60, self.iterativeTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 61) ? true : self.iterativeAmmoLoadTime != 1) {
         output.encodeIntElement(serialDesc, 61, self.iterativeAmmoLoadTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 62) ? true : self.iterativeLoadAmount != 1) {
         output.encodeIntElement(serialDesc, 62, self.iterativeLoadAmount);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 63) ? true : self.finishTime != 0) {
         output.encodeIntElement(serialDesc, 63, self.finishTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 64) ? true : self.burstCooldown != 30) {
         output.encodeIntElement(serialDesc, 64, self.burstCooldown);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 65) ? true : Double.compare(self.soundRadius, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 65, self.soundRadius);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 66) ? true : self.rpm != 600) {
         output.encodeIntElement(serialDesc, 66, self.rpm);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 67) ? true : Double.compare(self.explosionDamage, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 67, self.explosionDamage);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 68) ? true : Double.compare(self.explosionRadius, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 68, self.explosionRadius);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 69) ? true : Double.compare(self.tntEquivalentKg, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 69, self.tntEquivalentKg);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 70) ? true : Double.compare(self.gravity, 0.05) != 0) {
         output.encodeDoubleElement(serialDesc, 70, self.gravity);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 71) ? true : self.shootDelay != 0) {
         output.encodeIntElement(serialDesc, 71, self.shootDelay);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 72) ? true : !self.overheatEnabled) {
         output.encodeBooleanElement(serialDesc, 72, self.overheatEnabled);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 73) ? true : Double.compare(self.vehicleDirectDamageScale, 1.0) != 0) {
         output.encodeDoubleElement(serialDesc, 73, self.vehicleDirectDamageScale);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 74) ? true : Double.compare(self.heatPerShoot, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 74, self.heatPerShoot);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 75)) {
         var10000 = true;
      } else {
         ObjectToList var8 = self.availablePerks;
         String[] var5 = new String[]{
            "@Ammo",
            "superbwarfare:field_doctor",
            "superbwarfare:powerful_attraction",
            "superbwarfare:intelligent_chip",
            "superbwarfare:monster_hunter",
            "superbwarfare:vorpal_weapon",
            "!superbwarfare:micro_missile",
            "!superbwarfare:longer_wire",
            "!superbwarfare:cupid_arrow"
         };
         var10000 = !Intrinsics.areEqual(var8, new ObjectToList<>(var5));
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 75, (SerializationStrategy)var3[75], self.availablePerks);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 76) ? true : !Intrinsics.areEqual(self.damageReduce, new DamageReduce(null, 1, null))) {
         output.encodeSerializableElement(serialDesc, 76, (SerializationStrategy)DamageReduce.$serializer.INSTANCE, self.damageReduce);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 77) ? true : Double.compare(self.naturalCooldown, 0.25) != 0) {
         output.encodeDoubleElement(serialDesc, 77, self.naturalCooldown);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 78) ? true : Double.compare(self.inWaterCooldownRate, 1.1) != 0) {
         output.encodeDoubleElement(serialDesc, 78, self.inWaterCooldownRate);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 79) ? true : Double.compare(self.inSnowCooldownRate, 1.5) != 0) {
         output.encodeDoubleElement(serialDesc, 79, self.inSnowCooldownRate);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 80) ? true : Double.compare(self.inFireCooldownRate, 0.6) != 0) {
         output.encodeDoubleElement(serialDesc, 80, self.inFireCooldownRate);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 81) ? true : Double.compare(self.inLavaCooldownRate, 0.2) != 0) {
         output.encodeDoubleElement(serialDesc, 81, self.inLavaCooldownRate);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 82) ? true : Double.compare(self.zoomSpreadRate, 0.1) != 0) {
         output.encodeDoubleElement(serialDesc, 82, self.zoomSpreadRate);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 83) ? true : self.seekTime != 20) {
         output.encodeIntElement(serialDesc, 83, self.seekTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 84) ? true : Double.compare(self.seekAngle, 10.0) != 0) {
         output.encodeDoubleElement(serialDesc, 84, self.seekAngle);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 85) ? true : Double.compare(self.seekRange, 384.0) != 0) {
         output.encodeDoubleElement(serialDesc, 85, self.seekRange);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 86) ? true : Double.compare(self.maxGuidedRange, 1024.0) != 0) {
         output.encodeDoubleElement(serialDesc, 86, self.maxGuidedRange);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 87) ? true : !self.canGuidedByRadar) {
         output.encodeBooleanElement(serialDesc, 87, self.canGuidedByRadar);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 88) ? true : !self.affectedByStealthTarget) {
         output.encodeBooleanElement(serialDesc, 88, self.affectedByStealthTarget);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 89) ? true : Double.compare(self.minTargetHeight, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 89, self.minTargetHeight);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 90) ? true : Double.compare(self.maxTargetHeight, 114514.0) != 0) {
         output.encodeDoubleElement(serialDesc, 90, self.maxTargetHeight);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 91) ? true : !Intrinsics.areEqual(self.soundInfo, new SoundInfo())) {
         output.encodeSerializableElement(serialDesc, 91, (SerializationStrategy)SoundInfo.$serializer.INSTANCE, self.soundInfo);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 92) ? true : self.shootAnimationTime != 0) {
         output.encodeIntElement(serialDesc, 92, self.shootAnimationTime);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 93) ? true : self.spreadAmount != 10) {
         output.encodeIntElement(serialDesc, 93, self.spreadAmount);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 94) ? true : self.apDurability != 50) {
         output.encodeIntElement(serialDesc, 94, self.apDurability);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 95) ? true : self.spreadAngle != 15) {
         output.encodeIntElement(serialDesc, 95, self.spreadAngle);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 96) ? true : !Intrinsics.areEqual(self.shellType, "Default")) {
         output.encodeStringElement(serialDesc, 96, self.shellType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 97) ? true : self.projectileLife != 400) {
         output.encodeIntElement(serialDesc, 97, self.projectileLife);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 98) ? true : Double.compare(self.proximityFuzeRadius, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 98, self.proximityFuzeRadius);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 99) ? true : Double.compare(self.proximityArmDistance, 15.0) != 0) {
         output.encodeDoubleElement(serialDesc, 99, self.proximityArmDistance);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 100) ? true : self.addShooterDeltaMovement) {
         output.encodeBooleanElement(serialDesc, 100, self.addShooterDeltaMovement);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 101) ? true : !Intrinsics.areEqual(self.icon, DEFAULT_ICON)) {
         output.encodeSerializableElement(serialDesc, 101, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.icon);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 102) ? true : !Intrinsics.areEqual(self.crosshair, "@GunDefault")) {
         output.encodeStringElement(serialDesc, 102, self.crosshair);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 103) ? true : !Intrinsics.areEqual(self.crosshairZooming, "@Empty")) {
         output.encodeStringElement(serialDesc, 103, self.crosshairZooming);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 104) ? true : !Intrinsics.areEqual(self.crosshairColor, new ModColor())) {
         output.encodeSerializableElement(serialDesc, 104, (SerializationStrategy)ModColorSerializer.INSTANCE, self.crosshairColor);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 105) ? true : self.name != null) {
         output.encodeNullableSerializableElement(serialDesc, 105, (SerializationStrategy)StringSerializer.INSTANCE, self.name);
      }
   }

   // $VF: synthetic method
   public DefaultGunData(
      int seen0,
      int seen1,
      int seen2,
      int seen3,
      int maxDurability,
      int durabilityPerShoot,
      int maxEnergy,
      int maxReceiveEnergy,
      int maxExtractEnergy,
      double recoilX,
      double recoilY,
      double recoil,
      int recoilTime,
      float recoilForce,
      Vec3 shootShake,
      double defaultZoom,
      double minZoom,
      double maxZoom,
      double spread,
      double damage,
      double headshot,
      double velocity,
      int magazine,
      int range,
      double meleeDamage,
      int meleeDuration,
      int meleeDamageTime,
      int meleeAngle,
      double meleeRange,
      StringToObject projectile,
      ProjectileBeltProfile projectileBelt,
      ObjectToList projectileBeltAmmoType,
      boolean requiresRetractedLandingGear,
      NominalBallisticsDescriptor nominalBallistics,
      ShootPos shootPos,
      SeekWeaponInfo seekWeaponInfo,
      int ammoCostPerShoot,
      int projectileAmount,
      double weight,
      String defaultFireMode,
      ObjectToList availableFireModes,
      Set reloadTypes,
      SeekType seekType,
      GunType gunType,
      Boolean autoReload,
      boolean withdrawAmmoWhenChangeSlot,
      boolean zoomReload,
      boolean clearHoldProgressAfterShoot,
      int burstAmount,
      double bypassesArmor,
      ObjectToList ammoConsumers,
      boolean beltFed,
      int normalReloadTime,
      int emptyReloadTime,
      boolean barrelMarker,
      List depletionReload,
      String mountGroup,
      String simultaneousFireGroup,
      double simultaneousFireSpreadMultiplier,
      int boltActionTime,
      int prepareTime,
      int prepareLoadTime,
      int prepareAmmoLoadTime,
      int prepareEmptyTime,
      int iterativeTime,
      int iterativeAmmoLoadTime,
      int iterativeLoadAmount,
      int finishTime,
      int burstCooldown,
      double soundRadius,
      int rpm,
      double explosionDamage,
      double explosionRadius,
      double tntEquivalentKg,
      double gravity,
      int shootDelay,
      boolean overheatEnabled,
      double vehicleDirectDamageScale,
      double heatPerShoot,
      ObjectToList availablePerks,
      DamageReduce damageReduce,
      double naturalCooldown,
      double inWaterCooldownRate,
      double inSnowCooldownRate,
      double inFireCooldownRate,
      double inLavaCooldownRate,
      double zoomSpreadRate,
      int seekTime,
      double seekAngle,
      double seekRange,
      double maxGuidedRange,
      boolean canGuidedByRadar,
      boolean affectedByStealthTarget,
      double minTargetHeight,
      double maxTargetHeight,
      SoundInfo soundInfo,
      int shootAnimationTime,
      int spreadAmount,
      int apDurability,
      int spreadAngle,
      String shellType,
      int projectileLife,
      double proximityFuzeRadius,
      double proximityArmDistance,
      boolean addShooterDeltaMovement,
      ResourceLocation icon,
      String crosshair,
      String crosshairZooming,
      ModColor crosshairColor,
      String name,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0 | (0 & seen1) != 0 | (0 & seen2) != 0 | (0 & seen3) != 0) {
         int[] var147 = new int[]{seen0, seen1, seen2, seen3};
         int[] var148 = new int[]{0, 0, 0, 0};
         PluginExceptionsKt.throwArrayMissingFieldException(var147, var148, DefaultGunData.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.itemId = "";
      this.isDefaultData = true;
      if ((seen0 & 1) == 0) {
         this.maxDurability = 0;
      } else {
         this.maxDurability = maxDurability;
      }

      if ((seen0 & 2) == 0) {
         this.durabilityPerShoot = 1;
      } else {
         this.durabilityPerShoot = durabilityPerShoot;
      }

      if ((seen0 & 4) == 0) {
         this.maxEnergy = 0;
      } else {
         this.maxEnergy = maxEnergy;
      }

      if ((seen0 & 8) == 0) {
         this.maxReceiveEnergy = -1;
      } else {
         this.maxReceiveEnergy = maxReceiveEnergy;
      }

      if ((seen0 & 16) == 0) {
         this.maxExtractEnergy = -1;
      } else {
         this.maxExtractEnergy = maxExtractEnergy;
      }

      if ((seen0 & 32) == 0) {
         this.recoilX = 0.0;
      } else {
         this.recoilX = recoilX;
      }

      if ((seen0 & 64) == 0) {
         this.recoilY = 0.0;
      } else {
         this.recoilY = recoilY;
      }

      if ((seen0 & 128) == 0) {
         this.recoil = 0.0;
      } else {
         this.recoil = recoil;
      }

      if ((seen0 & 256) == 0) {
         this.recoilTime = 0;
      } else {
         this.recoilTime = recoilTime;
      }

      if ((seen0 & 512) == 0) {
         this.recoilForce = 0.0F;
      } else {
         this.recoilForce = recoilForce;
      }

      if ((seen0 & 1024) == 0) {
         this.shootShake = null;
      } else {
         this.shootShake = shootShake;
      }

      if ((seen0 & 2048) == 0) {
         this.defaultZoom = 1.25;
      } else {
         this.defaultZoom = defaultZoom;
      }

      if ((seen0 & 4096) == 0) {
         this.minZoom = this.defaultZoom;
      } else {
         this.minZoom = minZoom;
      }

      if ((seen0 & 8192) == 0) {
         this.maxZoom = this.defaultZoom;
      } else {
         this.maxZoom = maxZoom;
      }

      if ((seen0 & 16384) == 0) {
         this.spread = 0.0;
      } else {
         this.spread = spread;
      }

      if ((seen0 & 32768) == 0) {
         this.damage = 0.0;
      } else {
         this.damage = damage;
      }

      if ((seen0 & 65536) == 0) {
         this.headshot = 1.5;
      } else {
         this.headshot = headshot;
      }

      if ((seen0 & 131072) == 0) {
         this.velocity = 0.0;
      } else {
         this.velocity = velocity;
      }

      if ((seen0 & 262144) == 0) {
         this.magazine = 0;
      } else {
         this.magazine = magazine;
      }

      if ((seen0 & 524288) == 0) {
         this.range = 128;
      } else {
         this.range = range;
      }

      if ((seen0 & 1048576) == 0) {
         this.meleeDamage = 0.0;
      } else {
         this.meleeDamage = meleeDamage;
      }

      if ((seen0 & 2097152) == 0) {
         this.meleeDuration = 16;
      } else {
         this.meleeDuration = meleeDuration;
      }

      if ((seen0 & 4194304) == 0) {
         this.meleeDamageTime = 6;
      } else {
         this.meleeDamageTime = meleeDamageTime;
      }

      if ((seen0 & 8388608) == 0) {
         this.meleeAngle = 30;
      } else {
         this.meleeAngle = meleeAngle;
      }

      if ((seen0 & 16777216) == 0) {
         this.meleeRange = 0.0;
      } else {
         this.meleeRange = meleeRange;
      }

      if ((seen0 & 33554432) == 0) {
         this.projectile = new StringToObject<>(new ProjectileInfo());
      } else {
         this.projectile = projectile;
      }

      if ((seen0 & 67108864) == 0) {
         this.projectileBelt = null;
      } else {
         this.projectileBelt = projectileBelt;
      }

      if ((seen0 & 134217728) == 0) {
         this.projectileBeltAmmoType = new ObjectToList<>();
      } else {
         this.projectileBeltAmmoType = projectileBeltAmmoType;
      }

      if ((seen0 & 268435456) == 0) {
         this.requiresRetractedLandingGear = false;
      } else {
         this.requiresRetractedLandingGear = requiresRetractedLandingGear;
      }

      if ((seen0 & 536870912) == 0) {
         this.nominalBallistics = null;
      } else {
         this.nominalBallistics = nominalBallistics;
      }

      if ((seen0 & 1073741824) == 0) {
         this.shootPos = new ShootPos();
      } else {
         this.shootPos = shootPos;
      }

      if ((seen0 & -2147483648) == 0) {
         this.seekWeaponInfo = null;
      } else {
         this.seekWeaponInfo = seekWeaponInfo;
      }

      if ((seen1 & 1) == 0) {
         this.ammoCostPerShoot = 1;
      } else {
         this.ammoCostPerShoot = ammoCostPerShoot;
      }

      if ((seen1 & 2) == 0) {
         this.projectileAmount = 1;
      } else {
         this.projectileAmount = projectileAmount;
      }

      if ((seen1 & 4) == 0) {
         this.weight = 1.0;
      } else {
         this.weight = weight;
      }

      if ((seen1 & 8) == 0) {
         this.defaultFireMode = FireMode.SEMI.getTypeName();
      } else {
         this.defaultFireMode = defaultFireMode;
      }

      if ((seen1 & 16) == 0) {
         StringToObject[] var149 = new StringToObject[]{new StringToObject<>(new FireModeInfo())};
         this.availableFireModes = new ObjectToList<>(var149);
      } else {
         this.availableFireModes = availableFireModes;
      }

      if ((seen1 & 32) == 0) {
         this.reloadTypes = SetsKt.setOf(ReloadType.MAGAZINE);
      } else {
         this.reloadTypes = reloadTypes;
      }

      if ((seen1 & 64) == 0) {
         this.seekType = SeekType.NONE;
      } else {
         this.seekType = seekType;
      }

      if ((seen1 & 128) == 0) {
         this.gunType = GunType.SPECIAL;
      } else {
         this.gunType = gunType;
      }

      if ((seen1 & 256) == 0) {
         this.autoReload = null;
      } else {
         this.autoReload = autoReload;
      }

      if ((seen1 & 512) == 0) {
         this.withdrawAmmoWhenChangeSlot = false;
      } else {
         this.withdrawAmmoWhenChangeSlot = withdrawAmmoWhenChangeSlot;
      }

      if ((seen1 & 1024) == 0) {
         this.zoomReload = true;
      } else {
         this.zoomReload = zoomReload;
      }

      if ((seen1 & 2048) == 0) {
         this.clearHoldProgressAfterShoot = false;
      } else {
         this.clearHoldProgressAfterShoot = clearHoldProgressAfterShoot;
      }

      if ((seen1 & 4096) == 0) {
         this.burstAmount = 0;
      } else {
         this.burstAmount = burstAmount;
      }

      if ((seen1 & 8192) == 0) {
         this.bypassesArmor = 0.0;
      } else {
         this.bypassesArmor = bypassesArmor;
      }

      if ((seen1 & 16384) == 0) {
         this.ammoConsumers = new ObjectToList<>();
      } else {
         this.ammoConsumers = ammoConsumers;
      }

      this.ammoConsumersCache = null;
      this.fireModesCache = null;
      if ((seen1 & 32768) == 0) {
         this.beltFed = false;
      } else {
         this.beltFed = beltFed;
      }

      if ((seen1 & 65536) == 0) {
         this.normalReloadTime = 0;
      } else {
         this.normalReloadTime = normalReloadTime;
      }

      if ((seen1 & 131072) == 0) {
         this.emptyReloadTime = 0;
      } else {
         this.emptyReloadTime = emptyReloadTime;
      }

      if ((seen1 & 262144) == 0) {
         this.barrelMarker = false;
      } else {
         this.barrelMarker = barrelMarker;
      }

      if ((seen1 & 524288) == 0) {
         this.depletionReload = CollectionsKt.emptyList();
      } else {
         this.depletionReload = depletionReload;
      }

      if ((seen1 & 1048576) == 0) {
         this.mountGroup = "";
      } else {
         this.mountGroup = mountGroup;
      }

      if ((seen1 & 2097152) == 0) {
         this.simultaneousFireGroup = "";
      } else {
         this.simultaneousFireGroup = simultaneousFireGroup;
      }

      if ((seen1 & 4194304) == 0) {
         this.simultaneousFireSpreadMultiplier = 1.0;
      } else {
         this.simultaneousFireSpreadMultiplier = simultaneousFireSpreadMultiplier;
      }

      if ((seen1 & 8388608) == 0) {
         this.boltActionTime = 0;
      } else {
         this.boltActionTime = boltActionTime;
      }

      if ((seen1 & 16777216) == 0) {
         this.prepareTime = 0;
      } else {
         this.prepareTime = prepareTime;
      }

      if ((seen1 & 33554432) == 0) {
         this.prepareLoadTime = 0;
      } else {
         this.prepareLoadTime = prepareLoadTime;
      }

      if ((seen1 & 67108864) == 0) {
         this.prepareAmmoLoadTime = 1;
      } else {
         this.prepareAmmoLoadTime = prepareAmmoLoadTime;
      }

      if ((seen1 & 134217728) == 0) {
         this.prepareEmptyTime = 0;
      } else {
         this.prepareEmptyTime = prepareEmptyTime;
      }

      if ((seen1 & 268435456) == 0) {
         this.iterativeTime = 0;
      } else {
         this.iterativeTime = iterativeTime;
      }

      if ((seen1 & 536870912) == 0) {
         this.iterativeAmmoLoadTime = 1;
      } else {
         this.iterativeAmmoLoadTime = iterativeAmmoLoadTime;
      }

      if ((seen1 & 1073741824) == 0) {
         this.iterativeLoadAmount = 1;
      } else {
         this.iterativeLoadAmount = iterativeLoadAmount;
      }

      if ((seen1 & -2147483648) == 0) {
         this.finishTime = 0;
      } else {
         this.finishTime = finishTime;
      }

      if ((seen2 & 1) == 0) {
         this.burstCooldown = 30;
      } else {
         this.burstCooldown = burstCooldown;
      }

      if ((seen2 & 2) == 0) {
         this.soundRadius = 0.0;
      } else {
         this.soundRadius = soundRadius;
      }

      if ((seen2 & 4) == 0) {
         this.rpm = 600;
      } else {
         this.rpm = rpm;
      }

      if ((seen2 & 8) == 0) {
         this.explosionDamage = 0.0;
      } else {
         this.explosionDamage = explosionDamage;
      }

      if ((seen2 & 16) == 0) {
         this.explosionRadius = 0.0;
      } else {
         this.explosionRadius = explosionRadius;
      }

      if ((seen2 & 32) == 0) {
         this.tntEquivalentKg = 0.0;
      } else {
         this.tntEquivalentKg = tntEquivalentKg;
      }

      if ((seen2 & 64) == 0) {
         this.gravity = 0.05;
      } else {
         this.gravity = gravity;
      }

      if ((seen2 & 128) == 0) {
         this.shootDelay = 0;
      } else {
         this.shootDelay = shootDelay;
      }

      if ((seen2 & 256) == 0) {
         this.overheatEnabled = true;
      } else {
         this.overheatEnabled = overheatEnabled;
      }

      if ((seen2 & 512) == 0) {
         this.vehicleDirectDamageScale = 1.0;
      } else {
         this.vehicleDirectDamageScale = vehicleDirectDamageScale;
      }

      if ((seen2 & 1024) == 0) {
         this.heatPerShoot = 0.0;
      } else {
         this.heatPerShoot = heatPerShoot;
      }

      if ((seen2 & 2048) == 0) {
         String[] var150 = new String[]{
            "@Ammo",
            "superbwarfare:field_doctor",
            "superbwarfare:powerful_attraction",
            "superbwarfare:intelligent_chip",
            "superbwarfare:monster_hunter",
            "superbwarfare:vorpal_weapon",
            "!superbwarfare:micro_missile",
            "!superbwarfare:longer_wire",
            "!superbwarfare:cupid_arrow"
         };
         this.availablePerks = new ObjectToList<>(var150);
      } else {
         this.availablePerks = availablePerks;
      }

      if ((seen2 & 4096) == 0) {
         this.damageReduce = new DamageReduce(null, 1, null);
      } else {
         this.damageReduce = damageReduce;
      }

      if ((seen2 & 8192) == 0) {
         this.naturalCooldown = 0.25;
      } else {
         this.naturalCooldown = naturalCooldown;
      }

      if ((seen2 & 16384) == 0) {
         this.inWaterCooldownRate = 1.1;
      } else {
         this.inWaterCooldownRate = inWaterCooldownRate;
      }

      if ((seen2 & 32768) == 0) {
         this.inSnowCooldownRate = 1.5;
      } else {
         this.inSnowCooldownRate = inSnowCooldownRate;
      }

      if ((seen2 & 65536) == 0) {
         this.inFireCooldownRate = 0.6;
      } else {
         this.inFireCooldownRate = inFireCooldownRate;
      }

      if ((seen2 & 131072) == 0) {
         this.inLavaCooldownRate = 0.2;
      } else {
         this.inLavaCooldownRate = inLavaCooldownRate;
      }

      if ((seen2 & 262144) == 0) {
         this.zoomSpreadRate = 0.1;
      } else {
         this.zoomSpreadRate = zoomSpreadRate;
      }

      if ((seen2 & 524288) == 0) {
         this.seekTime = 20;
      } else {
         this.seekTime = seekTime;
      }

      if ((seen2 & 1048576) == 0) {
         this.seekAngle = 10.0;
      } else {
         this.seekAngle = seekAngle;
      }

      if ((seen2 & 2097152) == 0) {
         this.seekRange = 384.0;
      } else {
         this.seekRange = seekRange;
      }

      if ((seen2 & 4194304) == 0) {
         this.maxGuidedRange = 1024.0;
      } else {
         this.maxGuidedRange = maxGuidedRange;
      }

      if ((seen2 & 8388608) == 0) {
         this.canGuidedByRadar = true;
      } else {
         this.canGuidedByRadar = canGuidedByRadar;
      }

      if ((seen2 & 16777216) == 0) {
         this.affectedByStealthTarget = true;
      } else {
         this.affectedByStealthTarget = affectedByStealthTarget;
      }

      if ((seen2 & 33554432) == 0) {
         this.minTargetHeight = 0.0;
      } else {
         this.minTargetHeight = minTargetHeight;
      }

      if ((seen2 & 67108864) == 0) {
         this.maxTargetHeight = 114514.0;
      } else {
         this.maxTargetHeight = maxTargetHeight;
      }

      if ((seen2 & 134217728) == 0) {
         this.soundInfo = new SoundInfo();
      } else {
         this.soundInfo = soundInfo;
      }

      if ((seen2 & 268435456) == 0) {
         this.shootAnimationTime = 0;
      } else {
         this.shootAnimationTime = shootAnimationTime;
      }

      if ((seen2 & 536870912) == 0) {
         this.spreadAmount = 10;
      } else {
         this.spreadAmount = spreadAmount;
      }

      if ((seen2 & 1073741824) == 0) {
         this.apDurability = 50;
      } else {
         this.apDurability = apDurability;
      }

      if ((seen2 & -2147483648) == 0) {
         this.spreadAngle = 15;
      } else {
         this.spreadAngle = spreadAngle;
      }

      if ((seen3 & 1) == 0) {
         this.shellType = "Default";
      } else {
         this.shellType = shellType;
      }

      if ((seen3 & 2) == 0) {
         this.projectileLife = 400;
      } else {
         this.projectileLife = projectileLife;
      }

      if ((seen3 & 4) == 0) {
         this.proximityFuzeRadius = 0.0;
      } else {
         this.proximityFuzeRadius = proximityFuzeRadius;
      }

      if ((seen3 & 8) == 0) {
         this.proximityArmDistance = 15.0;
      } else {
         this.proximityArmDistance = proximityArmDistance;
      }

      if ((seen3 & 16) == 0) {
         this.addShooterDeltaMovement = false;
      } else {
         this.addShooterDeltaMovement = addShooterDeltaMovement;
      }

      if ((seen3 & 32) == 0) {
         this.icon = DEFAULT_ICON;
      } else {
         this.icon = icon;
      }

      if ((seen3 & 64) == 0) {
         this.crosshair = "@GunDefault";
      } else {
         this.crosshair = crosshair;
      }

      if ((seen3 & 128) == 0) {
         this.crosshairZooming = "@Empty";
      } else {
         this.crosshairZooming = crosshairZooming;
      }

      if ((seen3 & 256) == 0) {
         this.crosshairColor = new ModColor();
      } else {
         this.crosshairColor = crosshairColor;
      }

      if ((seen3 & 512) == 0) {
         this.name = null;
      } else {
         this.name = name;
      }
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
         StringToObject.Companion.serializer((KSerializer)ProjectileInfo.$serializer.INSTANCE),
         null,
         ObjectToList.Companion.serializer(StringToObject.Companion.serializer((KSerializer)AmmoConsumer.$serializer.INSTANCE)),
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         ObjectToList.Companion.serializer(StringToObject.Companion.serializer((KSerializer)FireModeInfo.$serializer.INSTANCE)),
         new LinkedHashSetSerializer(ReloadType.Companion.serializer()),
         SeekType.Companion.serializer(),
         GunType.Companion.serializer(),
         null,
         null,
         null,
         null,
         null,
         null,
         ObjectToList.Companion.serializer(StringToObject.Companion.serializer((KSerializer)AmmoConsumer.$serializer.INSTANCE)),
         null,
         null,
         null,
         null,
         new ArrayListSerializer((KSerializer)(new ArrayListSerializer((KSerializer)DoubleSerializer.INSTANCE))),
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
         ObjectToList.Companion.serializer((KSerializer)StringSerializer.INSTANCE),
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
         null,
         null,
         null,
         null,
         null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<DefaultGunData> {
      @NotNull
      public static final DefaultGunData.$serializer INSTANCE = new DefaultGunData.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull DefaultGunData value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         DefaultGunData.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final DefaultGunData deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         int var8 = 0;
         int var9 = 0;
         int var10 = 0;
         int var11 = 0;
         int var12 = 0;
         int var13 = 0;
         double var14 = 0.0;
         double var16 = 0.0;
         double var18 = 0.0;
         int var20 = 0;
         float var21 = 0.0F;
         Vec3 var22 = null;
         double var23 = 0.0;
         double var25 = 0.0;
         double var27 = 0.0;
         double var29 = 0.0;
         double var31 = 0.0;
         double var33 = 0.0;
         double var35 = 0.0;
         int var37 = 0;
         int var38 = 0;
         double var39 = 0.0;
         int var41 = 0;
         int var42 = 0;
         int var43 = 0;
         double var44 = 0.0;
         StringToObject var46 = null;
         ProjectileBeltProfile var47 = null;
         ObjectToList var48 = null;
         boolean var49 = false;
         NominalBallisticsDescriptor var50 = null;
         ShootPos var51 = null;
         SeekWeaponInfo var52 = null;
         int var53 = 0;
         int var54 = 0;
         double var55 = 0.0;
         String var57 = null;
         ObjectToList var58 = null;
         Set var59 = null;
         SeekType var60 = null;
         GunType var61 = null;
         Boolean var62 = null;
         boolean var63 = false;
         boolean var64 = false;
         boolean var65 = false;
         int var66 = 0;
         double var67 = 0.0;
         ObjectToList var69 = null;
         boolean var70 = false;
         int var71 = 0;
         int var72 = 0;
         boolean var73 = false;
         List var74 = null;
         String var75 = null;
         String var76 = null;
         double var77 = 0.0;
         int var79 = 0;
         int var80 = 0;
         int var81 = 0;
         int var82 = 0;
         int var83 = 0;
         int var84 = 0;
         int var85 = 0;
         int var86 = 0;
         int var87 = 0;
         int var88 = 0;
         double var89 = 0.0;
         int var91 = 0;
         double var92 = 0.0;
         double var94 = 0.0;
         double var96 = 0.0;
         double var98 = 0.0;
         int var100 = 0;
         boolean var101 = false;
         double var102 = 0.0;
         double var104 = 0.0;
         ObjectToList var106 = null;
         DamageReduce var107 = null;
         double var108 = 0.0;
         double var110 = 0.0;
         double var112 = 0.0;
         double var114 = 0.0;
         double var116 = 0.0;
         double var118 = 0.0;
         int var120 = 0;
         double var121 = 0.0;
         double var123 = 0.0;
         double var125 = 0.0;
         boolean var127 = false;
         boolean var128 = false;
         double var129 = 0.0;
         double var131 = 0.0;
         SoundInfo var133 = null;
         int var134 = 0;
         int var135 = 0;
         int var136 = 0;
         int var137 = 0;
         String var138 = null;
         int var139 = 0;
         double var140 = 0.0;
         double var142 = 0.0;
         boolean var144 = false;
         ResourceLocation var145 = null;
         String var146 = null;
         String var147 = null;
         ModColor var148 = null;
         String var149 = null;
         CompositeDecoder var150 = decoder.beginStructure(var2);
         KSerializer[] var151 = DefaultGunData.$childSerializers;
         if (var150.decodeSequentially()) {
            var9 = var150.decodeIntElement(var2, 0);
            var5 |= 1;
            var10 = var150.decodeIntElement(var2, 1);
            var5 |= 2;
            var11 = var150.decodeIntElement(var2, 2);
            var5 |= 4;
            var12 = var150.decodeIntElement(var2, 3);
            var5 |= 8;
            var13 = var150.decodeIntElement(var2, 4);
            var5 |= 16;
            var14 = var150.decodeDoubleElement(var2, 5);
            var5 |= 32;
            var16 = var150.decodeDoubleElement(var2, 6);
            var5 |= 64;
            var18 = var150.decodeDoubleElement(var2, 7);
            var5 |= 128;
            var20 = var150.decodeIntElement(var2, 8);
            var5 |= 256;
            var21 = var150.decodeFloatElement(var2, 9);
            var5 |= 512;
            var22 = (Vec3)var150.decodeNullableSerializableElement(var2, 10, (DeserializationStrategy)Vec3Serializer.INSTANCE, var22);
            var5 |= 1024;
            var23 = var150.decodeDoubleElement(var2, 11);
            var5 |= 2048;
            var25 = var150.decodeDoubleElement(var2, 12);
            var5 |= 4096;
            var27 = var150.decodeDoubleElement(var2, 13);
            var5 |= 8192;
            var29 = var150.decodeDoubleElement(var2, 14);
            var5 |= 16384;
            var31 = var150.decodeDoubleElement(var2, 15);
            var5 |= 32768;
            var33 = var150.decodeDoubleElement(var2, 16);
            var5 |= 65536;
            var35 = var150.decodeDoubleElement(var2, 17);
            var5 |= 131072;
            var37 = var150.decodeIntElement(var2, 18);
            var5 |= 262144;
            var38 = var150.decodeIntElement(var2, 19);
            var5 |= 524288;
            var39 = var150.decodeDoubleElement(var2, 20);
            var5 |= 1048576;
            var41 = var150.decodeIntElement(var2, 21);
            var5 |= 2097152;
            var42 = var150.decodeIntElement(var2, 22);
            var5 |= 4194304;
            var43 = var150.decodeIntElement(var2, 23);
            var5 |= 8388608;
            var44 = var150.decodeDoubleElement(var2, 24);
            var5 |= 16777216;
            var46 = (StringToObject)var150.decodeSerializableElement(var2, 25, (DeserializationStrategy)var151[25], var46);
            var5 |= 33554432;
            var47 = (ProjectileBeltProfile)var150.decodeNullableSerializableElement(
               var2, 26, (DeserializationStrategy)ProjectileBeltProfile.$serializer.INSTANCE, var47
            );
            var5 |= 67108864;
            var48 = (ObjectToList)var150.decodeSerializableElement(var2, 27, (DeserializationStrategy)var151[27], var48);
            var5 |= 134217728;
            var49 = var150.decodeBooleanElement(var2, 28);
            var5 |= 268435456;
            var50 = (NominalBallisticsDescriptor)var150.decodeNullableSerializableElement(
               var2, 29, (DeserializationStrategy)NominalBallisticsDescriptor.$serializer.INSTANCE, var50
            );
            var5 |= 536870912;
            var51 = (ShootPos)var150.decodeSerializableElement(var2, 30, (DeserializationStrategy)ShootPos.$serializer.INSTANCE, var51);
            var5 |= 1073741824;
            var52 = (SeekWeaponInfo)var150.decodeNullableSerializableElement(var2, 31, (DeserializationStrategy)SeekWeaponInfo.$serializer.INSTANCE, var52);
            var5 |= Integer.MIN_VALUE;
            var53 = var150.decodeIntElement(var2, 32);
            var6 |= 1;
            var54 = var150.decodeIntElement(var2, 33);
            var6 |= 2;
            var55 = var150.decodeDoubleElement(var2, 34);
            var6 |= 4;
            var57 = var150.decodeStringElement(var2, 35);
            var6 |= 8;
            var58 = (ObjectToList)var150.decodeSerializableElement(var2, 36, (DeserializationStrategy)var151[36], var58);
            var6 |= 16;
            var59 = (Set)var150.decodeSerializableElement(var2, 37, (DeserializationStrategy)var151[37], var59);
            var6 |= 32;
            var60 = (SeekType)var150.decodeNullableSerializableElement(var2, 38, (DeserializationStrategy)var151[38], var60);
            var6 |= 64;
            var61 = (GunType)var150.decodeSerializableElement(var2, 39, (DeserializationStrategy)var151[39], var61);
            var6 |= 128;
            var62 = (Boolean)var150.decodeNullableSerializableElement(var2, 40, (DeserializationStrategy)BooleanSerializer.INSTANCE, var62);
            var6 |= 256;
            var63 = var150.decodeBooleanElement(var2, 41);
            var6 |= 512;
            var64 = var150.decodeBooleanElement(var2, 42);
            var6 |= 1024;
            var65 = var150.decodeBooleanElement(var2, 43);
            var6 |= 2048;
            var66 = var150.decodeIntElement(var2, 44);
            var6 |= 4096;
            var67 = var150.decodeDoubleElement(var2, 45);
            var6 |= 8192;
            var69 = (ObjectToList)var150.decodeSerializableElement(var2, 46, (DeserializationStrategy)var151[46], var69);
            var6 |= 16384;
            var70 = var150.decodeBooleanElement(var2, 47);
            var6 |= 32768;
            var71 = var150.decodeIntElement(var2, 48);
            var6 |= 65536;
            var72 = var150.decodeIntElement(var2, 49);
            var6 |= 131072;
            var73 = var150.decodeBooleanElement(var2, 50);
            var6 |= 262144;
            var74 = (List)var150.decodeSerializableElement(var2, 51, (DeserializationStrategy)var151[51], var74);
            var6 |= 524288;
            var75 = var150.decodeStringElement(var2, 52);
            var6 |= 1048576;
            var76 = var150.decodeStringElement(var2, 53);
            var6 |= 2097152;
            var77 = var150.decodeDoubleElement(var2, 54);
            var6 |= 4194304;
            var79 = var150.decodeIntElement(var2, 55);
            var6 |= 8388608;
            var80 = var150.decodeIntElement(var2, 56);
            var6 |= 16777216;
            var81 = var150.decodeIntElement(var2, 57);
            var6 |= 33554432;
            var82 = var150.decodeIntElement(var2, 58);
            var6 |= 67108864;
            var83 = var150.decodeIntElement(var2, 59);
            var6 |= 134217728;
            var84 = var150.decodeIntElement(var2, 60);
            var6 |= 268435456;
            var85 = var150.decodeIntElement(var2, 61);
            var6 |= 536870912;
            var86 = var150.decodeIntElement(var2, 62);
            var6 |= 1073741824;
            var87 = var150.decodeIntElement(var2, 63);
            var6 |= Integer.MIN_VALUE;
            var88 = var150.decodeIntElement(var2, 64);
            var7 |= 1;
            var89 = var150.decodeDoubleElement(var2, 65);
            var7 |= 2;
            var91 = var150.decodeIntElement(var2, 66);
            var7 |= 4;
            var92 = var150.decodeDoubleElement(var2, 67);
            var7 |= 8;
            var94 = var150.decodeDoubleElement(var2, 68);
            var7 |= 16;
            var96 = var150.decodeDoubleElement(var2, 69);
            var7 |= 32;
            var98 = var150.decodeDoubleElement(var2, 70);
            var7 |= 64;
            var100 = var150.decodeIntElement(var2, 71);
            var7 |= 128;
            var101 = var150.decodeBooleanElement(var2, 72);
            var7 |= 256;
            var102 = var150.decodeDoubleElement(var2, 73);
            var7 |= 512;
            var104 = var150.decodeDoubleElement(var2, 74);
            var7 |= 1024;
            var106 = (ObjectToList)var150.decodeSerializableElement(var2, 75, (DeserializationStrategy)var151[75], var106);
            var7 |= 2048;
            var107 = (DamageReduce)var150.decodeSerializableElement(var2, 76, (DeserializationStrategy)DamageReduce.$serializer.INSTANCE, var107);
            var7 |= 4096;
            var108 = var150.decodeDoubleElement(var2, 77);
            var7 |= 8192;
            var110 = var150.decodeDoubleElement(var2, 78);
            var7 |= 16384;
            var112 = var150.decodeDoubleElement(var2, 79);
            var7 |= 32768;
            var114 = var150.decodeDoubleElement(var2, 80);
            var7 |= 65536;
            var116 = var150.decodeDoubleElement(var2, 81);
            var7 |= 131072;
            var118 = var150.decodeDoubleElement(var2, 82);
            var7 |= 262144;
            var120 = var150.decodeIntElement(var2, 83);
            var7 |= 524288;
            var121 = var150.decodeDoubleElement(var2, 84);
            var7 |= 1048576;
            var123 = var150.decodeDoubleElement(var2, 85);
            var7 |= 2097152;
            var125 = var150.decodeDoubleElement(var2, 86);
            var7 |= 4194304;
            var127 = var150.decodeBooleanElement(var2, 87);
            var7 |= 8388608;
            var128 = var150.decodeBooleanElement(var2, 88);
            var7 |= 16777216;
            var129 = var150.decodeDoubleElement(var2, 89);
            var7 |= 33554432;
            var131 = var150.decodeDoubleElement(var2, 90);
            var7 |= 67108864;
            var133 = (SoundInfo)var150.decodeSerializableElement(var2, 91, (DeserializationStrategy)SoundInfo.$serializer.INSTANCE, var133);
            var7 |= 134217728;
            var134 = var150.decodeIntElement(var2, 92);
            var7 |= 268435456;
            var135 = var150.decodeIntElement(var2, 93);
            var7 |= 536870912;
            var136 = var150.decodeIntElement(var2, 94);
            var7 |= 1073741824;
            var137 = var150.decodeIntElement(var2, 95);
            var7 |= Integer.MIN_VALUE;
            var138 = var150.decodeStringElement(var2, 96);
            var8 |= 1;
            var139 = var150.decodeIntElement(var2, 97);
            var8 |= 2;
            var140 = var150.decodeDoubleElement(var2, 98);
            var8 |= 4;
            var142 = var150.decodeDoubleElement(var2, 99);
            var8 |= 8;
            var144 = var150.decodeBooleanElement(var2, 100);
            var8 |= 16;
            var145 = (ResourceLocation)var150.decodeSerializableElement(var2, 101, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var145);
            var8 |= 32;
            var146 = var150.decodeStringElement(var2, 102);
            var8 |= 64;
            var147 = var150.decodeStringElement(var2, 103);
            var8 |= 128;
            var148 = (ModColor)var150.decodeSerializableElement(var2, 104, (DeserializationStrategy)ModColorSerializer.INSTANCE, var148);
            var8 |= 256;
            var149 = (String)var150.decodeNullableSerializableElement(var2, 105, (DeserializationStrategy)StringSerializer.INSTANCE, var149);
            var8 |= 512;
         } else {
            while (var3) {
               int var4 = var150.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var9 = var150.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var10 = var150.decodeIntElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var11 = var150.decodeIntElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var12 = var150.decodeIntElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var13 = var150.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var14 = var150.decodeDoubleElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var16 = var150.decodeDoubleElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var18 = var150.decodeDoubleElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var20 = var150.decodeIntElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var21 = var150.decodeFloatElement(var2, 9);
                     var5 |= 512;
                     break;
                  case 10:
                     var22 = (Vec3)var150.decodeNullableSerializableElement(var2, 10, (DeserializationStrategy)Vec3Serializer.INSTANCE, var22);
                     var5 |= 1024;
                     break;
                  case 11:
                     var23 = var150.decodeDoubleElement(var2, 11);
                     var5 |= 2048;
                     break;
                  case 12:
                     var25 = var150.decodeDoubleElement(var2, 12);
                     var5 |= 4096;
                     break;
                  case 13:
                     var27 = var150.decodeDoubleElement(var2, 13);
                     var5 |= 8192;
                     break;
                  case 14:
                     var29 = var150.decodeDoubleElement(var2, 14);
                     var5 |= 16384;
                     break;
                  case 15:
                     var31 = var150.decodeDoubleElement(var2, 15);
                     var5 |= 32768;
                     break;
                  case 16:
                     var33 = var150.decodeDoubleElement(var2, 16);
                     var5 |= 65536;
                     break;
                  case 17:
                     var35 = var150.decodeDoubleElement(var2, 17);
                     var5 |= 131072;
                     break;
                  case 18:
                     var37 = var150.decodeIntElement(var2, 18);
                     var5 |= 262144;
                     break;
                  case 19:
                     var38 = var150.decodeIntElement(var2, 19);
                     var5 |= 524288;
                     break;
                  case 20:
                     var39 = var150.decodeDoubleElement(var2, 20);
                     var5 |= 1048576;
                     break;
                  case 21:
                     var41 = var150.decodeIntElement(var2, 21);
                     var5 |= 2097152;
                     break;
                  case 22:
                     var42 = var150.decodeIntElement(var2, 22);
                     var5 |= 4194304;
                     break;
                  case 23:
                     var43 = var150.decodeIntElement(var2, 23);
                     var5 |= 8388608;
                     break;
                  case 24:
                     var44 = var150.decodeDoubleElement(var2, 24);
                     var5 |= 16777216;
                     break;
                  case 25:
                     var46 = (StringToObject)var150.decodeSerializableElement(var2, 25, (DeserializationStrategy)var151[25], var46);
                     var5 |= 33554432;
                     break;
                  case 26:
                     var47 = (ProjectileBeltProfile)var150.decodeNullableSerializableElement(
                        var2, 26, (DeserializationStrategy)ProjectileBeltProfile.$serializer.INSTANCE, var47
                     );
                     var5 |= 67108864;
                     break;
                  case 27:
                     var48 = (ObjectToList)var150.decodeSerializableElement(var2, 27, (DeserializationStrategy)var151[27], var48);
                     var5 |= 134217728;
                     break;
                  case 28:
                     var49 = var150.decodeBooleanElement(var2, 28);
                     var5 |= 268435456;
                     break;
                  case 29:
                     var50 = (NominalBallisticsDescriptor)var150.decodeNullableSerializableElement(
                        var2, 29, (DeserializationStrategy)NominalBallisticsDescriptor.$serializer.INSTANCE, var50
                     );
                     var5 |= 536870912;
                     break;
                  case 30:
                     var51 = (ShootPos)var150.decodeSerializableElement(var2, 30, (DeserializationStrategy)ShootPos.$serializer.INSTANCE, var51);
                     var5 |= 1073741824;
                     break;
                  case 31:
                     var52 = (SeekWeaponInfo)var150.decodeNullableSerializableElement(
                        var2, 31, (DeserializationStrategy)SeekWeaponInfo.$serializer.INSTANCE, var52
                     );
                     var5 |= Integer.MIN_VALUE;
                     break;
                  case 32:
                     var53 = var150.decodeIntElement(var2, 32);
                     var6 |= 1;
                     break;
                  case 33:
                     var54 = var150.decodeIntElement(var2, 33);
                     var6 |= 2;
                     break;
                  case 34:
                     var55 = var150.decodeDoubleElement(var2, 34);
                     var6 |= 4;
                     break;
                  case 35:
                     var57 = var150.decodeStringElement(var2, 35);
                     var6 |= 8;
                     break;
                  case 36:
                     var58 = (ObjectToList)var150.decodeSerializableElement(var2, 36, (DeserializationStrategy)var151[36], var58);
                     var6 |= 16;
                     break;
                  case 37:
                     var59 = (Set)var150.decodeSerializableElement(var2, 37, (DeserializationStrategy)var151[37], var59);
                     var6 |= 32;
                     break;
                  case 38:
                     var60 = (SeekType)var150.decodeNullableSerializableElement(var2, 38, (DeserializationStrategy)var151[38], var60);
                     var6 |= 64;
                     break;
                  case 39:
                     var61 = (GunType)var150.decodeSerializableElement(var2, 39, (DeserializationStrategy)var151[39], var61);
                     var6 |= 128;
                     break;
                  case 40:
                     var62 = (Boolean)var150.decodeNullableSerializableElement(var2, 40, (DeserializationStrategy)BooleanSerializer.INSTANCE, var62);
                     var6 |= 256;
                     break;
                  case 41:
                     var63 = var150.decodeBooleanElement(var2, 41);
                     var6 |= 512;
                     break;
                  case 42:
                     var64 = var150.decodeBooleanElement(var2, 42);
                     var6 |= 1024;
                     break;
                  case 43:
                     var65 = var150.decodeBooleanElement(var2, 43);
                     var6 |= 2048;
                     break;
                  case 44:
                     var66 = var150.decodeIntElement(var2, 44);
                     var6 |= 4096;
                     break;
                  case 45:
                     var67 = var150.decodeDoubleElement(var2, 45);
                     var6 |= 8192;
                     break;
                  case 46:
                     var69 = (ObjectToList)var150.decodeSerializableElement(var2, 46, (DeserializationStrategy)var151[46], var69);
                     var6 |= 16384;
                     break;
                  case 47:
                     var70 = var150.decodeBooleanElement(var2, 47);
                     var6 |= 32768;
                     break;
                  case 48:
                     var71 = var150.decodeIntElement(var2, 48);
                     var6 |= 65536;
                     break;
                  case 49:
                     var72 = var150.decodeIntElement(var2, 49);
                     var6 |= 131072;
                     break;
                  case 50:
                     var73 = var150.decodeBooleanElement(var2, 50);
                     var6 |= 262144;
                     break;
                  case 51:
                     var74 = (List)var150.decodeSerializableElement(var2, 51, (DeserializationStrategy)var151[51], var74);
                     var6 |= 524288;
                     break;
                  case 52:
                     var75 = var150.decodeStringElement(var2, 52);
                     var6 |= 1048576;
                     break;
                  case 53:
                     var76 = var150.decodeStringElement(var2, 53);
                     var6 |= 2097152;
                     break;
                  case 54:
                     var77 = var150.decodeDoubleElement(var2, 54);
                     var6 |= 4194304;
                     break;
                  case 55:
                     var79 = var150.decodeIntElement(var2, 55);
                     var6 |= 8388608;
                     break;
                  case 56:
                     var80 = var150.decodeIntElement(var2, 56);
                     var6 |= 16777216;
                     break;
                  case 57:
                     var81 = var150.decodeIntElement(var2, 57);
                     var6 |= 33554432;
                     break;
                  case 58:
                     var82 = var150.decodeIntElement(var2, 58);
                     var6 |= 67108864;
                     break;
                  case 59:
                     var83 = var150.decodeIntElement(var2, 59);
                     var6 |= 134217728;
                     break;
                  case 60:
                     var84 = var150.decodeIntElement(var2, 60);
                     var6 |= 268435456;
                     break;
                  case 61:
                     var85 = var150.decodeIntElement(var2, 61);
                     var6 |= 536870912;
                     break;
                  case 62:
                     var86 = var150.decodeIntElement(var2, 62);
                     var6 |= 1073741824;
                     break;
                  case 63:
                     var87 = var150.decodeIntElement(var2, 63);
                     var6 |= Integer.MIN_VALUE;
                     break;
                  case 64:
                     var88 = var150.decodeIntElement(var2, 64);
                     var7 |= 1;
                     break;
                  case 65:
                     var89 = var150.decodeDoubleElement(var2, 65);
                     var7 |= 2;
                     break;
                  case 66:
                     var91 = var150.decodeIntElement(var2, 66);
                     var7 |= 4;
                     break;
                  case 67:
                     var92 = var150.decodeDoubleElement(var2, 67);
                     var7 |= 8;
                     break;
                  case 68:
                     var94 = var150.decodeDoubleElement(var2, 68);
                     var7 |= 16;
                     break;
                  case 69:
                     var96 = var150.decodeDoubleElement(var2, 69);
                     var7 |= 32;
                     break;
                  case 70:
                     var98 = var150.decodeDoubleElement(var2, 70);
                     var7 |= 64;
                     break;
                  case 71:
                     var100 = var150.decodeIntElement(var2, 71);
                     var7 |= 128;
                     break;
                  case 72:
                     var101 = var150.decodeBooleanElement(var2, 72);
                     var7 |= 256;
                     break;
                  case 73:
                     var102 = var150.decodeDoubleElement(var2, 73);
                     var7 |= 512;
                     break;
                  case 74:
                     var104 = var150.decodeDoubleElement(var2, 74);
                     var7 |= 1024;
                     break;
                  case 75:
                     var106 = (ObjectToList)var150.decodeSerializableElement(var2, 75, (DeserializationStrategy)var151[75], var106);
                     var7 |= 2048;
                     break;
                  case 76:
                     var107 = (DamageReduce)var150.decodeSerializableElement(var2, 76, (DeserializationStrategy)DamageReduce.$serializer.INSTANCE, var107);
                     var7 |= 4096;
                     break;
                  case 77:
                     var108 = var150.decodeDoubleElement(var2, 77);
                     var7 |= 8192;
                     break;
                  case 78:
                     var110 = var150.decodeDoubleElement(var2, 78);
                     var7 |= 16384;
                     break;
                  case 79:
                     var112 = var150.decodeDoubleElement(var2, 79);
                     var7 |= 32768;
                     break;
                  case 80:
                     var114 = var150.decodeDoubleElement(var2, 80);
                     var7 |= 65536;
                     break;
                  case 81:
                     var116 = var150.decodeDoubleElement(var2, 81);
                     var7 |= 131072;
                     break;
                  case 82:
                     var118 = var150.decodeDoubleElement(var2, 82);
                     var7 |= 262144;
                     break;
                  case 83:
                     var120 = var150.decodeIntElement(var2, 83);
                     var7 |= 524288;
                     break;
                  case 84:
                     var121 = var150.decodeDoubleElement(var2, 84);
                     var7 |= 1048576;
                     break;
                  case 85:
                     var123 = var150.decodeDoubleElement(var2, 85);
                     var7 |= 2097152;
                     break;
                  case 86:
                     var125 = var150.decodeDoubleElement(var2, 86);
                     var7 |= 4194304;
                     break;
                  case 87:
                     var127 = var150.decodeBooleanElement(var2, 87);
                     var7 |= 8388608;
                     break;
                  case 88:
                     var128 = var150.decodeBooleanElement(var2, 88);
                     var7 |= 16777216;
                     break;
                  case 89:
                     var129 = var150.decodeDoubleElement(var2, 89);
                     var7 |= 33554432;
                     break;
                  case 90:
                     var131 = var150.decodeDoubleElement(var2, 90);
                     var7 |= 67108864;
                     break;
                  case 91:
                     var133 = (SoundInfo)var150.decodeSerializableElement(var2, 91, (DeserializationStrategy)SoundInfo.$serializer.INSTANCE, var133);
                     var7 |= 134217728;
                     break;
                  case 92:
                     var134 = var150.decodeIntElement(var2, 92);
                     var7 |= 268435456;
                     break;
                  case 93:
                     var135 = var150.decodeIntElement(var2, 93);
                     var7 |= 536870912;
                     break;
                  case 94:
                     var136 = var150.decodeIntElement(var2, 94);
                     var7 |= 1073741824;
                     break;
                  case 95:
                     var137 = var150.decodeIntElement(var2, 95);
                     var7 |= Integer.MIN_VALUE;
                     break;
                  case 96:
                     var138 = var150.decodeStringElement(var2, 96);
                     var8 |= 1;
                     break;
                  case 97:
                     var139 = var150.decodeIntElement(var2, 97);
                     var8 |= 2;
                     break;
                  case 98:
                     var140 = var150.decodeDoubleElement(var2, 98);
                     var8 |= 4;
                     break;
                  case 99:
                     var142 = var150.decodeDoubleElement(var2, 99);
                     var8 |= 8;
                     break;
                  case 100:
                     var144 = var150.decodeBooleanElement(var2, 100);
                     var8 |= 16;
                     break;
                  case 101:
                     var145 = (ResourceLocation)var150.decodeSerializableElement(
                        var2, 101, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var145
                     );
                     var8 |= 32;
                     break;
                  case 102:
                     var146 = var150.decodeStringElement(var2, 102);
                     var8 |= 64;
                     break;
                  case 103:
                     var147 = var150.decodeStringElement(var2, 103);
                     var8 |= 128;
                     break;
                  case 104:
                     var148 = (ModColor)var150.decodeSerializableElement(var2, 104, (DeserializationStrategy)ModColorSerializer.INSTANCE, var148);
                     var8 |= 256;
                     break;
                  case 105:
                     var149 = (String)var150.decodeNullableSerializableElement(var2, 105, (DeserializationStrategy)StringSerializer.INSTANCE, var149);
                     var8 |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var150.endStructure(var2);
         return new DefaultGunData(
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
            var16,
            var18,
            var20,
            var21,
            var22,
            var23,
            var25,
            var27,
            var29,
            var31,
            var33,
            var35,
            var37,
            var38,
            var39,
            var41,
            var42,
            var43,
            var44,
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
            var69,
            var70,
            var71,
            var72,
            var73,
            var74,
            var75,
            var76,
            var77,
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
            var91,
            var92,
            var94,
            var96,
            var98,
            var100,
            var101,
            var102,
            var104,
            var106,
            var107,
            var108,
            var110,
            var112,
            var114,
            var116,
            var118,
            var120,
            var121,
            var123,
            var125,
            var127,
            var128,
            var129,
            var131,
            var133,
            var134,
            var135,
            var136,
            var137,
            var138,
            var139,
            var140,
            var142,
            var144,
            var145,
            var146,
            var147,
            var148,
            var149,
            null
         );
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = DefaultGunData.$childSerializers;
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(Vec3Serializer.INSTANCE),
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            var1[25],
            BuiltinSerializersKt.getNullable((KSerializer)ProjectileBeltProfile.$serializer.INSTANCE),
            var1[27],
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)NominalBallisticsDescriptor.$serializer.INSTANCE),
            ShootPos.$serializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)SeekWeaponInfo.$serializer.INSTANCE),
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            var1[36],
            var1[37],
            BuiltinSerializersKt.getNullable(var1[38]),
            var1[39],
            BuiltinSerializersKt.getNullable((KSerializer)BooleanSerializer.INSTANCE),
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            var1[46],
            BooleanSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            var1[51],
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            var1[75],
            DamageReduce.$serializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            SoundInfo.$serializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            ModColorSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (DefaultGunData)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor("com.atsuishio.superbwarfare.data.gun.DefaultGunData", INSTANCE, 106);
         var0.addElement("MaxDurability", true);
         var0.addElement("DurabilityPerShoot", true);
         var0.addElement("MaxEnergy", true);
         var0.addElement("MaxReceiveEnergy", true);
         var0.addElement("MaxExtractEnergy", true);
         var0.addElement("RecoilX", true);
         var0.addElement("RecoilY", true);
         var0.addElement("Recoil", true);
         var0.addElement("RecoilTime", true);
         var0.addElement("RecoilForce", true);
         var0.addElement("ShootShake", true);
         var0.addElement("DefaultZoom", true);
         var0.addElement("MinZoom", true);
         var0.addElement("MaxZoom", true);
         var0.addElement("Spread", true);
         var0.addElement("Damage", true);
         var0.addElement("Headshot", true);
         var0.addElement("Velocity", true);
         var0.addElement("Magazine", true);
         var0.addElement("Range", true);
         var0.addElement("MeleeDamage", true);
         var0.addElement("MeleeDuration", true);
         var0.addElement("MeleeDamageTime", true);
         var0.addElement("MeleeAngle", true);
         var0.addElement("MeleeRange", true);
         var0.addElement("Projectile", true);
         var0.addElement("ProjectileBelt", true);
         var0.addElement("ProjectileBeltAmmoType", true);
         var0.addElement("RequiresRetractedLandingGear", true);
         var0.addElement("NominalBallistics", true);
         var0.addElement("ShootPos", true);
         var0.addElement("SeekWeaponInfo", true);
         var0.addElement("AmmoCostPerShoot", true);
         var0.addElement("ProjectileAmount", true);
         var0.addElement("Weight", true);
         var0.addElement("DefaultFireMode", true);
         var0.addElement("AvailableFireModes", true);
         var0.addElement("ReloadTypes", true);
         var0.addElement("SeekType", true);
         var0.addElement("GunType", true);
         var0.addElement("AutoReload", true);
         var0.addElement("WithdrawAmmoWhenChangeSlot", true);
         var0.addElement("ZoomReload", true);
         var0.addElement("ClearHoldProgressAfterShoot", true);
         var0.addElement("BurstAmount", true);
         var0.addElement("BypassesArmor", true);
         var0.addElement("AmmoType", true);
         var0.addElement("BeltFed", true);
         var0.addElement("NormalReloadTime", true);
         var0.addElement("EmptyReloadTime", true);
         var0.addElement("BarrelMarker", true);
         var0.addElement("DepletionReload", true);
         var0.addElement("MountGroup", true);
         var0.addElement("SimultaneousFireGroup", true);
         var0.addElement("SimultaneousFireSpreadMultiplier", true);
         var0.addElement("BoltActionTime", true);
         var0.addElement("PrepareTime", true);
         var0.addElement("PrepareLoadTime", true);
         var0.addElement("PrepareAmmoLoadTime", true);
         var0.addElement("PrepareEmptyTime", true);
         var0.addElement("IterativeTime", true);
         var0.addElement("IterativeAmmoLoadTime", true);
         var0.addElement("IterativeLoadAmount", true);
         var0.addElement("FinishTime", true);
         var0.addElement("BurstCooldown", true);
         var0.addElement("SoundRadius", true);
         var0.addElement("RPM", true);
         var0.addElement("ExplosionDamage", true);
         var0.addElement("ExplosionRadius", true);
         var0.addElement("TntEquivalentKg", true);
         var0.addElement("Gravity", true);
         var0.addElement("ShootDelay", true);
         var0.addElement("OverheatEnabled", true);
         var0.addElement("VehicleDirectDamageScale", true);
         var0.addElement("HeatPerShoot", true);
         var0.addElement("AvailablePerks", true);
         var0.addElement("DamageReduce", true);
         var0.addElement("NaturalCooldown", true);
         var0.addElement("InWaterCooldownRate", true);
         var0.addElement("InSnowCooldownRate", true);
         var0.addElement("InFireCooldownRate", true);
         var0.addElement("InLavaCooldownRate", true);
         var0.addElement("ZoomSpreadRate", true);
         var0.addElement("SeekTime", true);
         var0.addElement("SeekAngle", true);
         var0.addElement("SeekRange", true);
         var0.addElement("MaxGuidedRange", true);
         var0.addElement("CanGuidedByRadar", true);
         var0.addElement("AffectedByStealthTarget", true);
         var0.addElement("MinTargetHeight", true);
         var0.addElement("MaxTargetHeight", true);
         var0.addElement("SoundInfo", true);
         var0.addElement("ShootAnimationTime", true);
         var0.addElement("SpreadAmount", true);
         var0.addElement("ApDurability", true);
         var0.addElement("SpreadAngle", true);
         var0.addElement("ShellType", true);
         var0.addElement("ProjectileLife", true);
         var0.addElement("ProximityFuzeRadius", true);
         var0.addElement("ProximityArmDistance", true);
         var0.addElement("AddShooterDeltaMovement", true);
         var0.addElement("Icon", true);
         var0.addElement("Crosshair", true);
         var0.addElement("CrosshairZooming", true);
         var0.addElement("CrosshairColor", true);
         var0.addElement("Name", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final ResourceLocation getDEFAULT_ICON() {
         return DefaultGunData.DEFAULT_ICON;
      }

      @NotNull
      public final KSerializer<DefaultGunData> serializer() {
         return (KSerializer<DefaultGunData>)DefaultGunData.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
