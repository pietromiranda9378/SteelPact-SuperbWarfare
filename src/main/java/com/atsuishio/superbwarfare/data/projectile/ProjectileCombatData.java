package com.atsuishio.superbwarfare.data.projectile;

import com.atsuishio.superbwarfare.api.projectile.ProjectileHullDamageClass;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ProjectileCombatData {
   @NotNull
   public static final ProjectileCombatData.Companion Companion = new ProjectileCombatData.Companion(null);
   @Nullable
   private ResourceLocation weaponId;
   @Nullable
   private ResourceLocation roundId;
   @Nullable
   private ResourceLocation munitionType;
   @Nullable
   private ResourceLocation damageType;
   @Nullable
   private Double caliberMm;
   @Nullable
   private Double diameterMm;
   @Nullable
   private ProjectileHullDamageClass hullDamageClass;
   @Nullable
   private Integer hullDamage;
   @Nullable
   private Integer moduleDamage;
   @Nullable
   private Double penetrationMm;
   @Nullable
   private PenetrationCurve penetrationCurve;
   @Nullable
   private RicochetCurve ricochetCurve;
   private boolean tandem;
   @Nullable
   private ProjectileHeAspectData heAspect;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public ProjectileCombatData(
      @Nullable ResourceLocation weaponId,
      @Nullable ResourceLocation roundId,
      @Nullable ResourceLocation munitionType,
      @Nullable ResourceLocation damageType,
      @Nullable Double caliberMm,
      @Nullable Double diameterMm,
      @Nullable ProjectileHullDamageClass hullDamageClass,
      @Nullable Integer hullDamage,
      @Nullable Integer moduleDamage,
      @Nullable Double penetrationMm,
      @Nullable PenetrationCurve penetrationCurve,
      @Nullable RicochetCurve ricochetCurve,
      boolean tandem,
      @Nullable ProjectileHeAspectData heAspect
   ) {
      this.weaponId = weaponId;
      this.roundId = roundId;
      this.munitionType = munitionType;
      this.damageType = damageType;
      this.caliberMm = caliberMm;
      this.diameterMm = diameterMm;
      this.hullDamageClass = hullDamageClass;
      this.hullDamage = hullDamage;
      this.moduleDamage = moduleDamage;
      this.penetrationMm = penetrationMm;
      this.penetrationCurve = penetrationCurve;
      this.ricochetCurve = ricochetCurve;
      this.tandem = tandem;
      this.heAspect = heAspect;
   }

   // $VF: synthetic method
   public ProjectileCombatData(
      ResourceLocation var1,
      ResourceLocation var2,
      ResourceLocation var3,
      ResourceLocation var4,
      Double var5,
      Double var6,
      ProjectileHullDamageClass var7,
      Integer var8,
      Integer var9,
      Double var10,
      PenetrationCurve var11,
      RicochetCurve var12,
      boolean var13,
      ProjectileHeAspectData var14,
      int var15,
      DefaultConstructorMarker var16
   ) {
      if ((var15 & 1) != 0) {
         var1 = null;
      }

      if ((var15 & 2) != 0) {
         var2 = null;
      }

      if ((var15 & 4) != 0) {
         var3 = null;
      }

      if ((var15 & 8) != 0) {
         var4 = null;
      }

      if ((var15 & 16) != 0) {
         var5 = null;
      }

      if ((var15 & 32) != 0) {
         var6 = null;
      }

      if ((var15 & 64) != 0) {
         var7 = null;
      }

      if ((var15 & 128) != 0) {
         var8 = null;
      }

      if ((var15 & 256) != 0) {
         var9 = null;
      }

      if ((var15 & 512) != 0) {
         var10 = null;
      }

      if ((var15 & 1024) != 0) {
         var11 = null;
      }

      if ((var15 & 2048) != 0) {
         var12 = null;
      }

      if ((var15 & 4096) != 0) {
         var13 = false;
      }

      if ((var15 & 8192) != 0) {
         var14 = null;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14);
   }

   @Nullable
   public final ResourceLocation getWeaponId() {
      return this.weaponId;
   }

   public final void setWeaponId(@Nullable ResourceLocation var1) {
      this.weaponId = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("WeaponId")
   public static void getWeaponId$annotations() {
   }

   @Nullable
   public final ResourceLocation getRoundId() {
      return this.roundId;
   }

   public final void setRoundId(@Nullable ResourceLocation var1) {
      this.roundId = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RoundId")
   public static void getRoundId$annotations() {
   }

   @Nullable
   public final ResourceLocation getMunitionType() {
      return this.munitionType;
   }

   public final void setMunitionType(@Nullable ResourceLocation var1) {
      this.munitionType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MunitionType")
   public static void getMunitionType$annotations() {
   }

   @Nullable
   public final ResourceLocation getDamageType() {
      return this.damageType;
   }

   public final void setDamageType(@Nullable ResourceLocation var1) {
      this.damageType = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DamageType")
   public static void getDamageType$annotations() {
   }

   @Nullable
   public final Double getCaliberMm() {
      return this.caliberMm;
   }

   public final void setCaliberMm(@Nullable Double var1) {
      this.caliberMm = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("CaliberMm")
   public static void getCaliberMm$annotations() {
   }

   @Nullable
   public final Double getDiameterMm() {
      return this.diameterMm;
   }

   public final void setDiameterMm(@Nullable Double var1) {
      this.diameterMm = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("DiameterMm")
   public static void getDiameterMm$annotations() {
   }

   @Nullable
   public final ProjectileHullDamageClass getHullDamageClass() {
      return this.hullDamageClass;
   }

   public final void setHullDamageClass(@Nullable ProjectileHullDamageClass var1) {
      this.hullDamageClass = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HullDamageClass")
   public static void getHullDamageClass$annotations() {
   }

   @Nullable
   public final Integer getHullDamage() {
      return this.hullDamage;
   }

   public final void setHullDamage(@Nullable Integer var1) {
      this.hullDamage = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HullDamage")
   public static void getHullDamage$annotations() {
   }

   @Nullable
   public final Integer getModuleDamage() {
      return this.moduleDamage;
   }

   public final void setModuleDamage(@Nullable Integer var1) {
      this.moduleDamage = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ModuleDamage")
   public static void getModuleDamage$annotations() {
   }

   @Nullable
   public final Double getPenetrationMm() {
      return this.penetrationMm;
   }

   public final void setPenetrationMm(@Nullable Double var1) {
      this.penetrationMm = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PenetrationMm")
   public static void getPenetrationMm$annotations() {
   }

   @Nullable
   public final PenetrationCurve getPenetrationCurve() {
      return this.penetrationCurve;
   }

   public final void setPenetrationCurve(@Nullable PenetrationCurve var1) {
      this.penetrationCurve = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("PenetrationCurve")
   public static void getPenetrationCurve$annotations() {
   }

   @Nullable
   public final RicochetCurve getRicochetCurve() {
      return this.ricochetCurve;
   }

   public final void setRicochetCurve(@Nullable RicochetCurve var1) {
      this.ricochetCurve = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("RicochetCurve")
   public static void getRicochetCurve$annotations() {
   }

   public final boolean getTandem() {
      return this.tandem;
   }

   public final void setTandem(boolean var1) {
      this.tandem = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Tandem")
   public static void getTandem$annotations() {
   }

   @Nullable
   public final ProjectileHeAspectData getHeAspect() {
      return this.heAspect;
   }

   public final void setHeAspect(@Nullable ProjectileHeAspectData var1) {
      this.heAspect = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("HeAspect")
   public static void getHeAspect$annotations() {
   }

   @Nullable
   public final ResourceLocation component1() {
      return this.weaponId;
   }

   @Nullable
   public final ResourceLocation component2() {
      return this.roundId;
   }

   @Nullable
   public final ResourceLocation component3() {
      return this.munitionType;
   }

   @Nullable
   public final ResourceLocation component4() {
      return this.damageType;
   }

   @Nullable
   public final Double component5() {
      return this.caliberMm;
   }

   @Nullable
   public final Double component6() {
      return this.diameterMm;
   }

   @Nullable
   public final ProjectileHullDamageClass component7() {
      return this.hullDamageClass;
   }

   @Nullable
   public final Integer component8() {
      return this.hullDamage;
   }

   @Nullable
   public final Integer component9() {
      return this.moduleDamage;
   }

   @Nullable
   public final Double component10() {
      return this.penetrationMm;
   }

   @Nullable
   public final PenetrationCurve component11() {
      return this.penetrationCurve;
   }

   @Nullable
   public final RicochetCurve component12() {
      return this.ricochetCurve;
   }

   public final boolean component13() {
      return this.tandem;
   }

   @Nullable
   public final ProjectileHeAspectData component14() {
      return this.heAspect;
   }

   @NotNull
   public final ProjectileCombatData copy(
      @Nullable ResourceLocation weaponId,
      @Nullable ResourceLocation roundId,
      @Nullable ResourceLocation munitionType,
      @Nullable ResourceLocation damageType,
      @Nullable Double caliberMm,
      @Nullable Double diameterMm,
      @Nullable ProjectileHullDamageClass hullDamageClass,
      @Nullable Integer hullDamage,
      @Nullable Integer moduleDamage,
      @Nullable Double penetrationMm,
      @Nullable PenetrationCurve penetrationCurve,
      @Nullable RicochetCurve ricochetCurve,
      boolean tandem,
      @Nullable ProjectileHeAspectData heAspect
   ) {
      return new ProjectileCombatData(
         weaponId,
         roundId,
         munitionType,
         damageType,
         caliberMm,
         diameterMm,
         hullDamageClass,
         hullDamage,
         moduleDamage,
         penetrationMm,
         penetrationCurve,
         ricochetCurve,
         tandem,
         heAspect
      );
   }

   // $VF: synthetic method
   public static ProjectileCombatData copy$default(
      ProjectileCombatData var0,
      ResourceLocation var1,
      ResourceLocation var2,
      ResourceLocation var3,
      ResourceLocation var4,
      Double var5,
      Double var6,
      ProjectileHullDamageClass var7,
      Integer var8,
      Integer var9,
      Double var10,
      PenetrationCurve var11,
      RicochetCurve var12,
      boolean var13,
      ProjectileHeAspectData var14,
      int var15,
      Object var16
   ) {
      if ((var15 & 1) != 0) {
         var1 = var0.weaponId;
      }

      if ((var15 & 2) != 0) {
         var2 = var0.roundId;
      }

      if ((var15 & 4) != 0) {
         var3 = var0.munitionType;
      }

      if ((var15 & 8) != 0) {
         var4 = var0.damageType;
      }

      if ((var15 & 16) != 0) {
         var5 = var0.caliberMm;
      }

      if ((var15 & 32) != 0) {
         var6 = var0.diameterMm;
      }

      if ((var15 & 64) != 0) {
         var7 = var0.hullDamageClass;
      }

      if ((var15 & 128) != 0) {
         var8 = var0.hullDamage;
      }

      if ((var15 & 256) != 0) {
         var9 = var0.moduleDamage;
      }

      if ((var15 & 512) != 0) {
         var10 = var0.penetrationMm;
      }

      if ((var15 & 1024) != 0) {
         var11 = var0.penetrationCurve;
      }

      if ((var15 & 2048) != 0) {
         var12 = var0.ricochetCurve;
      }

      if ((var15 & 4096) != 0) {
         var13 = var0.tandem;
      }

      if ((var15 & 8192) != 0) {
         var14 = var0.heAspect;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileCombatData(weaponId="
         + this.weaponId
         + ", roundId="
         + this.roundId
         + ", munitionType="
         + this.munitionType
         + ", damageType="
         + this.damageType
         + ", caliberMm="
         + this.caliberMm
         + ", diameterMm="
         + this.diameterMm
         + ", hullDamageClass="
         + this.hullDamageClass
         + ", hullDamage="
         + this.hullDamage
         + ", moduleDamage="
         + this.moduleDamage
         + ", penetrationMm="
         + this.penetrationMm
         + ", penetrationCurve="
         + this.penetrationCurve
         + ", ricochetCurve="
         + this.ricochetCurve
         + ", tandem="
         + this.tandem
         + ", heAspect="
         + this.heAspect
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.weaponId == null ? 0 : this.weaponId.hashCode();
      result = result * 31 + (this.roundId == null ? 0 : this.roundId.hashCode());
      result = result * 31 + (this.munitionType == null ? 0 : this.munitionType.hashCode());
      result = result * 31 + (this.damageType == null ? 0 : this.damageType.hashCode());
      result = result * 31 + (this.caliberMm == null ? 0 : this.caliberMm.hashCode());
      result = result * 31 + (this.diameterMm == null ? 0 : this.diameterMm.hashCode());
      result = result * 31 + (this.hullDamageClass == null ? 0 : this.hullDamageClass.hashCode());
      result = result * 31 + (this.hullDamage == null ? 0 : this.hullDamage.hashCode());
      result = result * 31 + (this.moduleDamage == null ? 0 : this.moduleDamage.hashCode());
      result = result * 31 + (this.penetrationMm == null ? 0 : this.penetrationMm.hashCode());
      result = result * 31 + (this.penetrationCurve == null ? 0 : this.penetrationCurve.hashCode());
      result = result * 31 + (this.ricochetCurve == null ? 0 : this.ricochetCurve.hashCode());
      result = result * 31 + Boolean.hashCode(this.tandem);
      return result * 31 + (this.heAspect == null ? 0 : this.heAspect.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileCombatData var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.weaponId, var2.weaponId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.roundId, var2.roundId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.munitionType, var2.munitionType)) {
         return false;
      } else if (!Intrinsics.areEqual(this.damageType, var2.damageType)) {
         return false;
      } else if (!Intrinsics.areEqual(this.caliberMm, var2.caliberMm)) {
         return false;
      } else if (!Intrinsics.areEqual(this.diameterMm, var2.diameterMm)) {
         return false;
      } else if (this.hullDamageClass != var2.hullDamageClass) {
         return false;
      } else if (!Intrinsics.areEqual(this.hullDamage, var2.hullDamage)) {
         return false;
      } else if (!Intrinsics.areEqual(this.moduleDamage, var2.moduleDamage)) {
         return false;
      } else if (!Intrinsics.areEqual(this.penetrationMm, var2.penetrationMm)) {
         return false;
      } else if (!Intrinsics.areEqual(this.penetrationCurve, var2.penetrationCurve)) {
         return false;
      } else if (!Intrinsics.areEqual(this.ricochetCurve, var2.ricochetCurve)) {
         return false;
      } else {
         return this.tandem != var2.tandem ? false : Intrinsics.areEqual(this.heAspect, var2.heAspect);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ProjectileCombatData self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : self.weaponId != null) {
         output.encodeNullableSerializableElement(serialDesc, 0, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.weaponId);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.roundId != null) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.roundId);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : self.munitionType != null) {
         output.encodeNullableSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.munitionType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.damageType != null) {
         output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.damageType);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : self.caliberMm != null) {
         output.encodeNullableSerializableElement(serialDesc, 4, (SerializationStrategy)DoubleSerializer.INSTANCE, self.caliberMm);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : self.diameterMm != null) {
         output.encodeNullableSerializableElement(serialDesc, 5, (SerializationStrategy)DoubleSerializer.INSTANCE, self.diameterMm);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : self.hullDamageClass != null) {
         output.encodeNullableSerializableElement(serialDesc, 6, (SerializationStrategy)var3[6], self.hullDamageClass);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : self.hullDamage != null) {
         output.encodeNullableSerializableElement(serialDesc, 7, (SerializationStrategy)IntSerializer.INSTANCE, self.hullDamage);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : self.moduleDamage != null) {
         output.encodeNullableSerializableElement(serialDesc, 8, (SerializationStrategy)IntSerializer.INSTANCE, self.moduleDamage);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : self.penetrationMm != null) {
         output.encodeNullableSerializableElement(serialDesc, 9, (SerializationStrategy)DoubleSerializer.INSTANCE, self.penetrationMm);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 10) ? true : self.penetrationCurve != null) {
         output.encodeNullableSerializableElement(serialDesc, 10, (SerializationStrategy)PenetrationCurve.$serializer.INSTANCE, self.penetrationCurve);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 11) ? true : self.ricochetCurve != null) {
         output.encodeNullableSerializableElement(serialDesc, 11, (SerializationStrategy)RicochetCurve.$serializer.INSTANCE, self.ricochetCurve);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 12) ? true : self.tandem) {
         output.encodeBooleanElement(serialDesc, 12, self.tandem);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 13) ? true : self.heAspect != null) {
         output.encodeNullableSerializableElement(serialDesc, 13, (SerializationStrategy)ProjectileHeAspectData.$serializer.INSTANCE, self.heAspect);
      }
   }

   // $VF: synthetic method
   public ProjectileCombatData(
      int seen0,
      ResourceLocation weaponId,
      ResourceLocation roundId,
      ResourceLocation munitionType,
      ResourceLocation damageType,
      Double caliberMm,
      Double diameterMm,
      ProjectileHullDamageClass hullDamageClass,
      Integer hullDamage,
      Integer moduleDamage,
      Double penetrationMm,
      PenetrationCurve penetrationCurve,
      RicochetCurve ricochetCurve,
      boolean tandem,
      ProjectileHeAspectData heAspect,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, ProjectileCombatData.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.weaponId = null;
      } else {
         this.weaponId = weaponId;
      }

      if ((seen0 & 2) == 0) {
         this.roundId = null;
      } else {
         this.roundId = roundId;
      }

      if ((seen0 & 4) == 0) {
         this.munitionType = null;
      } else {
         this.munitionType = munitionType;
      }

      if ((seen0 & 8) == 0) {
         this.damageType = null;
      } else {
         this.damageType = damageType;
      }

      if ((seen0 & 16) == 0) {
         this.caliberMm = null;
      } else {
         this.caliberMm = caliberMm;
      }

      if ((seen0 & 32) == 0) {
         this.diameterMm = null;
      } else {
         this.diameterMm = diameterMm;
      }

      if ((seen0 & 64) == 0) {
         this.hullDamageClass = null;
      } else {
         this.hullDamageClass = hullDamageClass;
      }

      if ((seen0 & 128) == 0) {
         this.hullDamage = null;
      } else {
         this.hullDamage = hullDamage;
      }

      if ((seen0 & 256) == 0) {
         this.moduleDamage = null;
      } else {
         this.moduleDamage = moduleDamage;
      }

      if ((seen0 & 512) == 0) {
         this.penetrationMm = null;
      } else {
         this.penetrationMm = penetrationMm;
      }

      if ((seen0 & 1024) == 0) {
         this.penetrationCurve = null;
      } else {
         this.penetrationCurve = penetrationCurve;
      }

      if ((seen0 & 2048) == 0) {
         this.ricochetCurve = null;
      } else {
         this.ricochetCurve = ricochetCurve;
      }

      if ((seen0 & 4096) == 0) {
         this.tandem = false;
      } else {
         this.tandem = tandem;
      }

      if ((seen0 & 8192) == 0) {
         this.heAspect = null;
      } else {
         this.heAspect = heAspect;
      }
   }

   public ProjectileCombatData() {
      this(null, null, null, null, null, null, null, null, null, null, null, null, false, null, 16383, null);
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null, null, null, null, null, null, ProjectileHullDamageClass.Companion.serializer(), null, null, null, null, null, null, null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ProjectileCombatData> {
      @NotNull
      public static final ProjectileCombatData.$serializer INSTANCE = new ProjectileCombatData.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ProjectileCombatData value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ProjectileCombatData.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ProjectileCombatData deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         ResourceLocation var6 = null;
         ResourceLocation var7 = null;
         ResourceLocation var8 = null;
         ResourceLocation var9 = null;
         Double var10 = null;
         Double var11 = null;
         ProjectileHullDamageClass var12 = null;
         Integer var13 = null;
         Integer var14 = null;
         Double var15 = null;
         PenetrationCurve var16 = null;
         RicochetCurve var17 = null;
         boolean var18 = false;
         ProjectileHeAspectData var19 = null;
         CompositeDecoder var20 = decoder.beginStructure(var2);
         KSerializer[] var21 = ProjectileCombatData.$childSerializers;
         if (var20.decodeSequentially()) {
            var6 = (ResourceLocation)var20.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (ResourceLocation)var20.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var20.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (ResourceLocation)var20.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = (Double)var20.decodeNullableSerializableElement(var2, 4, (DeserializationStrategy)DoubleSerializer.INSTANCE, var10);
            var5 |= 16;
            var11 = (Double)var20.decodeNullableSerializableElement(var2, 5, (DeserializationStrategy)DoubleSerializer.INSTANCE, var11);
            var5 |= 32;
            var12 = (ProjectileHullDamageClass)var20.decodeNullableSerializableElement(var2, 6, (DeserializationStrategy)var21[6], var12);
            var5 |= 64;
            var13 = (Integer)var20.decodeNullableSerializableElement(var2, 7, (DeserializationStrategy)IntSerializer.INSTANCE, var13);
            var5 |= 128;
            var14 = (Integer)var20.decodeNullableSerializableElement(var2, 8, (DeserializationStrategy)IntSerializer.INSTANCE, var14);
            var5 |= 256;
            var15 = (Double)var20.decodeNullableSerializableElement(var2, 9, (DeserializationStrategy)DoubleSerializer.INSTANCE, var15);
            var5 |= 512;
            var16 = (PenetrationCurve)var20.decodeNullableSerializableElement(var2, 10, (DeserializationStrategy)PenetrationCurve.$serializer.INSTANCE, var16);
            var5 |= 1024;
            var17 = (RicochetCurve)var20.decodeNullableSerializableElement(var2, 11, (DeserializationStrategy)RicochetCurve.$serializer.INSTANCE, var17);
            var5 |= 2048;
            var18 = var20.decodeBooleanElement(var2, 12);
            var5 |= 4096;
            var19 = (ProjectileHeAspectData)var20.decodeNullableSerializableElement(
               var2, 13, (DeserializationStrategy)ProjectileHeAspectData.$serializer.INSTANCE, var19
            );
            var5 |= 8192;
         } else {
            while (var3) {
               int var4 = var20.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (ResourceLocation)var20.decodeNullableSerializableElement(
                        var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6
                     );
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (ResourceLocation)var20.decodeNullableSerializableElement(
                        var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7
                     );
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var20.decodeNullableSerializableElement(
                        var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8
                     );
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (ResourceLocation)var20.decodeNullableSerializableElement(
                        var2, 3, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var9
                     );
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (Double)var20.decodeNullableSerializableElement(var2, 4, (DeserializationStrategy)DoubleSerializer.INSTANCE, var10);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = (Double)var20.decodeNullableSerializableElement(var2, 5, (DeserializationStrategy)DoubleSerializer.INSTANCE, var11);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = (ProjectileHullDamageClass)var20.decodeNullableSerializableElement(var2, 6, (DeserializationStrategy)var21[6], var12);
                     var5 |= 64;
                     break;
                  case 7:
                     var13 = (Integer)var20.decodeNullableSerializableElement(var2, 7, (DeserializationStrategy)IntSerializer.INSTANCE, var13);
                     var5 |= 128;
                     break;
                  case 8:
                     var14 = (Integer)var20.decodeNullableSerializableElement(var2, 8, (DeserializationStrategy)IntSerializer.INSTANCE, var14);
                     var5 |= 256;
                     break;
                  case 9:
                     var15 = (Double)var20.decodeNullableSerializableElement(var2, 9, (DeserializationStrategy)DoubleSerializer.INSTANCE, var15);
                     var5 |= 512;
                     break;
                  case 10:
                     var16 = (PenetrationCurve)var20.decodeNullableSerializableElement(
                        var2, 10, (DeserializationStrategy)PenetrationCurve.$serializer.INSTANCE, var16
                     );
                     var5 |= 1024;
                     break;
                  case 11:
                     var17 = (RicochetCurve)var20.decodeNullableSerializableElement(
                        var2, 11, (DeserializationStrategy)RicochetCurve.$serializer.INSTANCE, var17
                     );
                     var5 |= 2048;
                     break;
                  case 12:
                     var18 = var20.decodeBooleanElement(var2, 12);
                     var5 |= 4096;
                     break;
                  case 13:
                     var19 = (ProjectileHeAspectData)var20.decodeNullableSerializableElement(
                        var2, 13, (DeserializationStrategy)ProjectileHeAspectData.$serializer.INSTANCE, var19
                     );
                     var5 |= 8192;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var20.endStructure(var2);
         return new ProjectileCombatData(var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18, var19, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = ProjectileCombatData.$childSerializers;
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(var1[6]),
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)PenetrationCurve.$serializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)RicochetCurve.$serializer.INSTANCE),
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)ProjectileHeAspectData.$serializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ProjectileCombatData)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.projectile.ProjectileCombatData", INSTANCE, 14
         );
         var0.addElement("WeaponId", true);
         var0.addElement("RoundId", true);
         var0.addElement("MunitionType", true);
         var0.addElement("DamageType", true);
         var0.addElement("CaliberMm", true);
         var0.addElement("DiameterMm", true);
         var0.addElement("HullDamageClass", true);
         var0.addElement("HullDamage", true);
         var0.addElement("ModuleDamage", true);
         var0.addElement("PenetrationMm", true);
         var0.addElement("PenetrationCurve", true);
         var0.addElement("RicochetCurve", true);
         var0.addElement("Tandem", true);
         var0.addElement("HeAspect", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ProjectileCombatData> serializer() {
         return (KSerializer<ProjectileCombatData>)ProjectileCombatData.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
