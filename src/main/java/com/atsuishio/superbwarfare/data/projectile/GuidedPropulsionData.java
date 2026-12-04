package com.atsuishio.superbwarfare.data.projectile;

import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmOverloads;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class GuidedPropulsionData {
   @NotNull
   public static final GuidedPropulsionData.Companion Companion = new GuidedPropulsionData.Companion(null);
   @Nullable
   private Double initialSpeed;
   @Nullable
   private Double maxSpeed;
   @Nullable
   private Double accelerationPerTick;
   @Nullable
   private Integer thrustDurationTicks;
   @Nullable
   private Double maxTurnRateDegreesPerSecond;
   @Nullable
   private Integer guidanceLookAheadTicks;
   @Nullable
   private Integer ignitionDelayTicks;
   @Nullable
   private Double ejectionSpeed;
   @Nullable
   private Double ejectionGravityPerTick;
   @Nullable
   private Double glideDragAreaM2;
   @Nullable
   private Double glideMassKg;

   @JvmOverloads
   public GuidedPropulsionData(
      @Nullable Double initialSpeed,
      @Nullable Double maxSpeed,
      @Nullable Double accelerationPerTick,
      @Nullable Integer thrustDurationTicks,
      @Nullable Double maxTurnRateDegreesPerSecond,
      @Nullable Integer guidanceLookAheadTicks,
      @Nullable Integer ignitionDelayTicks,
      @Nullable Double ejectionSpeed,
      @Nullable Double ejectionGravityPerTick,
      @Nullable Double glideDragAreaM2,
      @Nullable Double glideMassKg
   ) {
      this.initialSpeed = initialSpeed;
      this.maxSpeed = maxSpeed;
      this.accelerationPerTick = accelerationPerTick;
      this.thrustDurationTicks = thrustDurationTicks;
      this.maxTurnRateDegreesPerSecond = maxTurnRateDegreesPerSecond;
      this.guidanceLookAheadTicks = guidanceLookAheadTicks;
      this.ignitionDelayTicks = ignitionDelayTicks;
      this.ejectionSpeed = ejectionSpeed;
      this.ejectionGravityPerTick = ejectionGravityPerTick;
      this.glideDragAreaM2 = glideDragAreaM2;
      this.glideMassKg = glideMassKg;
   }

   // $VF: synthetic method
   public GuidedPropulsionData(
      Double var1,
      Double var2,
      Double var3,
      Integer var4,
      Double var5,
      Integer var6,
      Integer var7,
      Double var8,
      Double var9,
      Double var10,
      Double var11,
      int var12,
      DefaultConstructorMarker var13
   ) {
      if ((var12 & 1) != 0) {
         var1 = null;
      }

      if ((var12 & 2) != 0) {
         var2 = null;
      }

      if ((var12 & 4) != 0) {
         var3 = null;
      }

      if ((var12 & 8) != 0) {
         var4 = null;
      }

      if ((var12 & 16) != 0) {
         var5 = null;
      }

      if ((var12 & 32) != 0) {
         var6 = null;
      }

      if ((var12 & 64) != 0) {
         var7 = null;
      }

      if ((var12 & 128) != 0) {
         var8 = null;
      }

      if ((var12 & 256) != 0) {
         var9 = null;
      }

      if ((var12 & 512) != 0) {
         var10 = null;
      }

      if ((var12 & 1024) != 0) {
         var11 = null;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
   }

   @Nullable
   public final Double getInitialSpeed() {
      return this.initialSpeed;
   }

   public final void setInitialSpeed(@Nullable Double var1) {
      this.initialSpeed = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("InitialSpeed")
   public static void getInitialSpeed$annotations() {
   }

   @Nullable
   public final Double getMaxSpeed() {
      return this.maxSpeed;
   }

   public final void setMaxSpeed(@Nullable Double var1) {
      this.maxSpeed = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxSpeed")
   public static void getMaxSpeed$annotations() {
   }

   @Nullable
   public final Double getAccelerationPerTick() {
      return this.accelerationPerTick;
   }

   public final void setAccelerationPerTick(@Nullable Double var1) {
      this.accelerationPerTick = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AccelerationPerTick")
   public static void getAccelerationPerTick$annotations() {
   }

   @Nullable
   public final Integer getThrustDurationTicks() {
      return this.thrustDurationTicks;
   }

   public final void setThrustDurationTicks(@Nullable Integer var1) {
      this.thrustDurationTicks = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ThrustDurationTicks")
   public static void getThrustDurationTicks$annotations() {
   }

   @Nullable
   public final Double getMaxTurnRateDegreesPerSecond() {
      return this.maxTurnRateDegreesPerSecond;
   }

   public final void setMaxTurnRateDegreesPerSecond(@Nullable Double var1) {
      this.maxTurnRateDegreesPerSecond = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxTurnRateDegreesPerSecond")
   public static void getMaxTurnRateDegreesPerSecond$annotations() {
   }

   @Nullable
   public final Integer getGuidanceLookAheadTicks() {
      return this.guidanceLookAheadTicks;
   }

   public final void setGuidanceLookAheadTicks(@Nullable Integer var1) {
      this.guidanceLookAheadTicks = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("GuidanceLookAheadTicks")
   public static void getGuidanceLookAheadTicks$annotations() {
   }

   @Nullable
   public final Integer getIgnitionDelayTicks() {
      return this.ignitionDelayTicks;
   }

   public final void setIgnitionDelayTicks(@Nullable Integer var1) {
      this.ignitionDelayTicks = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("IgnitionDelayTicks")
   public static void getIgnitionDelayTicks$annotations() {
   }

   @Nullable
   public final Double getEjectionSpeed() {
      return this.ejectionSpeed;
   }

   public final void setEjectionSpeed(@Nullable Double var1) {
      this.ejectionSpeed = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EjectionSpeed")
   public static void getEjectionSpeed$annotations() {
   }

   @Nullable
   public final Double getEjectionGravityPerTick() {
      return this.ejectionGravityPerTick;
   }

   public final void setEjectionGravityPerTick(@Nullable Double var1) {
      this.ejectionGravityPerTick = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EjectionGravityPerTick")
   public static void getEjectionGravityPerTick$annotations() {
   }

   @Nullable
   public final Double getGlideDragAreaM2() {
      return this.glideDragAreaM2;
   }

   public final void setGlideDragAreaM2(@Nullable Double var1) {
      this.glideDragAreaM2 = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("GlideDragAreaM2")
   public static void getGlideDragAreaM2$annotations() {
   }

   @Nullable
   public final Double getGlideMassKg() {
      return this.glideMassKg;
   }

   public final void setGlideMassKg(@Nullable Double var1) {
      this.glideMassKg = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("GlideMassKg")
   public static void getGlideMassKg$annotations() {
   }

   @Nullable
   public final Double component1() {
      return this.initialSpeed;
   }

   @Nullable
   public final Double component2() {
      return this.maxSpeed;
   }

   @Nullable
   public final Double component3() {
      return this.accelerationPerTick;
   }

   @Nullable
   public final Integer component4() {
      return this.thrustDurationTicks;
   }

   @Nullable
   public final Double component5() {
      return this.maxTurnRateDegreesPerSecond;
   }

   @Nullable
   public final Integer component6() {
      return this.guidanceLookAheadTicks;
   }

   @Nullable
   public final Integer component7() {
      return this.ignitionDelayTicks;
   }

   @Nullable
   public final Double component8() {
      return this.ejectionSpeed;
   }

   @Nullable
   public final Double component9() {
      return this.ejectionGravityPerTick;
   }

   @Nullable
   public final Double component10() {
      return this.glideDragAreaM2;
   }

   @Nullable
   public final Double component11() {
      return this.glideMassKg;
   }

   @NotNull
   public final GuidedPropulsionData copy(
      @Nullable Double initialSpeed,
      @Nullable Double maxSpeed,
      @Nullable Double accelerationPerTick,
      @Nullable Integer thrustDurationTicks,
      @Nullable Double maxTurnRateDegreesPerSecond,
      @Nullable Integer guidanceLookAheadTicks,
      @Nullable Integer ignitionDelayTicks,
      @Nullable Double ejectionSpeed,
      @Nullable Double ejectionGravityPerTick,
      @Nullable Double glideDragAreaM2,
      @Nullable Double glideMassKg
   ) {
      return new GuidedPropulsionData(
         initialSpeed,
         maxSpeed,
         accelerationPerTick,
         thrustDurationTicks,
         maxTurnRateDegreesPerSecond,
         guidanceLookAheadTicks,
         ignitionDelayTicks,
         ejectionSpeed,
         ejectionGravityPerTick,
         glideDragAreaM2,
         glideMassKg
      );
   }

   // $VF: synthetic method
   public static GuidedPropulsionData copy$default(
      GuidedPropulsionData var0,
      Double var1,
      Double var2,
      Double var3,
      Integer var4,
      Double var5,
      Integer var6,
      Integer var7,
      Double var8,
      Double var9,
      Double var10,
      Double var11,
      int var12,
      Object var13
   ) {
      if ((var12 & 1) != 0) {
         var1 = var0.initialSpeed;
      }

      if ((var12 & 2) != 0) {
         var2 = var0.maxSpeed;
      }

      if ((var12 & 4) != 0) {
         var3 = var0.accelerationPerTick;
      }

      if ((var12 & 8) != 0) {
         var4 = var0.thrustDurationTicks;
      }

      if ((var12 & 16) != 0) {
         var5 = var0.maxTurnRateDegreesPerSecond;
      }

      if ((var12 & 32) != 0) {
         var6 = var0.guidanceLookAheadTicks;
      }

      if ((var12 & 64) != 0) {
         var7 = var0.ignitionDelayTicks;
      }

      if ((var12 & 128) != 0) {
         var8 = var0.ejectionSpeed;
      }

      if ((var12 & 256) != 0) {
         var9 = var0.ejectionGravityPerTick;
      }

      if ((var12 & 512) != 0) {
         var10 = var0.glideDragAreaM2;
      }

      if ((var12 & 1024) != 0) {
         var11 = var0.glideMassKg;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
   }

   @NotNull
   @Override
   public String toString() {
      return "GuidedPropulsionData(initialSpeed="
         + this.initialSpeed
         + ", maxSpeed="
         + this.maxSpeed
         + ", accelerationPerTick="
         + this.accelerationPerTick
         + ", thrustDurationTicks="
         + this.thrustDurationTicks
         + ", maxTurnRateDegreesPerSecond="
         + this.maxTurnRateDegreesPerSecond
         + ", guidanceLookAheadTicks="
         + this.guidanceLookAheadTicks
         + ", ignitionDelayTicks="
         + this.ignitionDelayTicks
         + ", ejectionSpeed="
         + this.ejectionSpeed
         + ", ejectionGravityPerTick="
         + this.ejectionGravityPerTick
         + ", glideDragAreaM2="
         + this.glideDragAreaM2
         + ", glideMassKg="
         + this.glideMassKg
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.initialSpeed == null ? 0 : this.initialSpeed.hashCode();
      result = result * 31 + (this.maxSpeed == null ? 0 : this.maxSpeed.hashCode());
      result = result * 31 + (this.accelerationPerTick == null ? 0 : this.accelerationPerTick.hashCode());
      result = result * 31 + (this.thrustDurationTicks == null ? 0 : this.thrustDurationTicks.hashCode());
      result = result * 31 + (this.maxTurnRateDegreesPerSecond == null ? 0 : this.maxTurnRateDegreesPerSecond.hashCode());
      result = result * 31 + (this.guidanceLookAheadTicks == null ? 0 : this.guidanceLookAheadTicks.hashCode());
      result = result * 31 + (this.ignitionDelayTicks == null ? 0 : this.ignitionDelayTicks.hashCode());
      result = result * 31 + (this.ejectionSpeed == null ? 0 : this.ejectionSpeed.hashCode());
      result = result * 31 + (this.ejectionGravityPerTick == null ? 0 : this.ejectionGravityPerTick.hashCode());
      result = result * 31 + (this.glideDragAreaM2 == null ? 0 : this.glideDragAreaM2.hashCode());
      return result * 31 + (this.glideMassKg == null ? 0 : this.glideMassKg.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof GuidedPropulsionData var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.initialSpeed, var2.initialSpeed)) {
         return false;
      } else if (!Intrinsics.areEqual(this.maxSpeed, var2.maxSpeed)) {
         return false;
      } else if (!Intrinsics.areEqual(this.accelerationPerTick, var2.accelerationPerTick)) {
         return false;
      } else if (!Intrinsics.areEqual(this.thrustDurationTicks, var2.thrustDurationTicks)) {
         return false;
      } else if (!Intrinsics.areEqual(this.maxTurnRateDegreesPerSecond, var2.maxTurnRateDegreesPerSecond)) {
         return false;
      } else if (!Intrinsics.areEqual(this.guidanceLookAheadTicks, var2.guidanceLookAheadTicks)) {
         return false;
      } else if (!Intrinsics.areEqual(this.ignitionDelayTicks, var2.ignitionDelayTicks)) {
         return false;
      } else if (!Intrinsics.areEqual(this.ejectionSpeed, var2.ejectionSpeed)) {
         return false;
      } else if (!Intrinsics.areEqual(this.ejectionGravityPerTick, var2.ejectionGravityPerTick)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.glideDragAreaM2, var2.glideDragAreaM2) ? false : Intrinsics.areEqual(this.glideMassKg, var2.glideMassKg);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(GuidedPropulsionData self, CompositeEncoder output, SerialDescriptor serialDesc) {
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : self.initialSpeed != null) {
         output.encodeNullableSerializableElement(serialDesc, 0, (SerializationStrategy)DoubleSerializer.INSTANCE, self.initialSpeed);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.maxSpeed != null) {
         output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)DoubleSerializer.INSTANCE, self.maxSpeed);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : self.accelerationPerTick != null) {
         output.encodeNullableSerializableElement(serialDesc, 2, (SerializationStrategy)DoubleSerializer.INSTANCE, self.accelerationPerTick);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.thrustDurationTicks != null) {
         output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)IntSerializer.INSTANCE, self.thrustDurationTicks);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : self.maxTurnRateDegreesPerSecond != null) {
         output.encodeNullableSerializableElement(serialDesc, 4, (SerializationStrategy)DoubleSerializer.INSTANCE, self.maxTurnRateDegreesPerSecond);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : self.guidanceLookAheadTicks != null) {
         output.encodeNullableSerializableElement(serialDesc, 5, (SerializationStrategy)IntSerializer.INSTANCE, self.guidanceLookAheadTicks);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : self.ignitionDelayTicks != null) {
         output.encodeNullableSerializableElement(serialDesc, 6, (SerializationStrategy)IntSerializer.INSTANCE, self.ignitionDelayTicks);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : self.ejectionSpeed != null) {
         output.encodeNullableSerializableElement(serialDesc, 7, (SerializationStrategy)DoubleSerializer.INSTANCE, self.ejectionSpeed);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : self.ejectionGravityPerTick != null) {
         output.encodeNullableSerializableElement(serialDesc, 8, (SerializationStrategy)DoubleSerializer.INSTANCE, self.ejectionGravityPerTick);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : self.glideDragAreaM2 != null) {
         output.encodeNullableSerializableElement(serialDesc, 9, (SerializationStrategy)DoubleSerializer.INSTANCE, self.glideDragAreaM2);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 10) ? true : self.glideMassKg != null) {
         output.encodeNullableSerializableElement(serialDesc, 10, (SerializationStrategy)DoubleSerializer.INSTANCE, self.glideMassKg);
      }
   }

   // $VF: synthetic method
   public GuidedPropulsionData(
      int seen0,
      Double initialSpeed,
      Double maxSpeed,
      Double accelerationPerTick,
      Integer thrustDurationTicks,
      Double maxTurnRateDegreesPerSecond,
      Integer guidanceLookAheadTicks,
      Integer ignitionDelayTicks,
      Double ejectionSpeed,
      Double ejectionGravityPerTick,
      Double glideDragAreaM2,
      Double glideMassKg,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, GuidedPropulsionData.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.initialSpeed = null;
      } else {
         this.initialSpeed = initialSpeed;
      }

      if ((seen0 & 2) == 0) {
         this.maxSpeed = null;
      } else {
         this.maxSpeed = maxSpeed;
      }

      if ((seen0 & 4) == 0) {
         this.accelerationPerTick = null;
      } else {
         this.accelerationPerTick = accelerationPerTick;
      }

      if ((seen0 & 8) == 0) {
         this.thrustDurationTicks = null;
      } else {
         this.thrustDurationTicks = thrustDurationTicks;
      }

      if ((seen0 & 16) == 0) {
         this.maxTurnRateDegreesPerSecond = null;
      } else {
         this.maxTurnRateDegreesPerSecond = maxTurnRateDegreesPerSecond;
      }

      if ((seen0 & 32) == 0) {
         this.guidanceLookAheadTicks = null;
      } else {
         this.guidanceLookAheadTicks = guidanceLookAheadTicks;
      }

      if ((seen0 & 64) == 0) {
         this.ignitionDelayTicks = null;
      } else {
         this.ignitionDelayTicks = ignitionDelayTicks;
      }

      if ((seen0 & 128) == 0) {
         this.ejectionSpeed = null;
      } else {
         this.ejectionSpeed = ejectionSpeed;
      }

      if ((seen0 & 256) == 0) {
         this.ejectionGravityPerTick = null;
      } else {
         this.ejectionGravityPerTick = ejectionGravityPerTick;
      }

      if ((seen0 & 512) == 0) {
         this.glideDragAreaM2 = null;
      } else {
         this.glideDragAreaM2 = glideDragAreaM2;
      }

      if ((seen0 & 1024) == 0) {
         this.glideMassKg = null;
      } else {
         this.glideMassKg = glideMassKg;
      }
   }

   @JvmOverloads
   public GuidedPropulsionData(
      @Nullable Double initialSpeed,
      @Nullable Double maxSpeed,
      @Nullable Double accelerationPerTick,
      @Nullable Integer thrustDurationTicks,
      @Nullable Double maxTurnRateDegreesPerSecond,
      @Nullable Integer guidanceLookAheadTicks,
      @Nullable Integer ignitionDelayTicks,
      @Nullable Double ejectionSpeed,
      @Nullable Double ejectionGravityPerTick,
      @Nullable Double glideDragAreaM2
   ) {
      this(
         initialSpeed,
         maxSpeed,
         accelerationPerTick,
         thrustDurationTicks,
         maxTurnRateDegreesPerSecond,
         guidanceLookAheadTicks,
         ignitionDelayTicks,
         ejectionSpeed,
         ejectionGravityPerTick,
         glideDragAreaM2,
         null,
         1024,
         null
      );
   }

   @JvmOverloads
   public GuidedPropulsionData(
      @Nullable Double initialSpeed,
      @Nullable Double maxSpeed,
      @Nullable Double accelerationPerTick,
      @Nullable Integer thrustDurationTicks,
      @Nullable Double maxTurnRateDegreesPerSecond,
      @Nullable Integer guidanceLookAheadTicks,
      @Nullable Integer ignitionDelayTicks,
      @Nullable Double ejectionSpeed,
      @Nullable Double ejectionGravityPerTick
   ) {
      this(
         initialSpeed,
         maxSpeed,
         accelerationPerTick,
         thrustDurationTicks,
         maxTurnRateDegreesPerSecond,
         guidanceLookAheadTicks,
         ignitionDelayTicks,
         ejectionSpeed,
         ejectionGravityPerTick,
         null,
         null,
         1536,
         null
      );
   }

   @JvmOverloads
   public GuidedPropulsionData(
      @Nullable Double initialSpeed,
      @Nullable Double maxSpeed,
      @Nullable Double accelerationPerTick,
      @Nullable Integer thrustDurationTicks,
      @Nullable Double maxTurnRateDegreesPerSecond,
      @Nullable Integer guidanceLookAheadTicks,
      @Nullable Integer ignitionDelayTicks,
      @Nullable Double ejectionSpeed
   ) {
      this(
         initialSpeed,
         maxSpeed,
         accelerationPerTick,
         thrustDurationTicks,
         maxTurnRateDegreesPerSecond,
         guidanceLookAheadTicks,
         ignitionDelayTicks,
         ejectionSpeed,
         null,
         null,
         null,
         1792,
         null
      );
   }

   @JvmOverloads
   public GuidedPropulsionData(
      @Nullable Double initialSpeed,
      @Nullable Double maxSpeed,
      @Nullable Double accelerationPerTick,
      @Nullable Integer thrustDurationTicks,
      @Nullable Double maxTurnRateDegreesPerSecond,
      @Nullable Integer guidanceLookAheadTicks,
      @Nullable Integer ignitionDelayTicks
   ) {
      this(
         initialSpeed,
         maxSpeed,
         accelerationPerTick,
         thrustDurationTicks,
         maxTurnRateDegreesPerSecond,
         guidanceLookAheadTicks,
         ignitionDelayTicks,
         null,
         null,
         null,
         null,
         1920,
         null
      );
   }

   @JvmOverloads
   public GuidedPropulsionData(
      @Nullable Double initialSpeed,
      @Nullable Double maxSpeed,
      @Nullable Double accelerationPerTick,
      @Nullable Integer thrustDurationTicks,
      @Nullable Double maxTurnRateDegreesPerSecond,
      @Nullable Integer guidanceLookAheadTicks
   ) {
      this(
         initialSpeed,
         maxSpeed,
         accelerationPerTick,
         thrustDurationTicks,
         maxTurnRateDegreesPerSecond,
         guidanceLookAheadTicks,
         null,
         null,
         null,
         null,
         null,
         1984,
         null
      );
   }

   @JvmOverloads
   public GuidedPropulsionData(
      @Nullable Double initialSpeed,
      @Nullable Double maxSpeed,
      @Nullable Double accelerationPerTick,
      @Nullable Integer thrustDurationTicks,
      @Nullable Double maxTurnRateDegreesPerSecond
   ) {
      this(initialSpeed, maxSpeed, accelerationPerTick, thrustDurationTicks, maxTurnRateDegreesPerSecond, null, null, null, null, null, null, 2016, null);
   }

   @JvmOverloads
   public GuidedPropulsionData(
      @Nullable Double initialSpeed, @Nullable Double maxSpeed, @Nullable Double accelerationPerTick, @Nullable Integer thrustDurationTicks
   ) {
      this(initialSpeed, maxSpeed, accelerationPerTick, thrustDurationTicks, null, null, null, null, null, null, null, 2032, null);
   }

   @JvmOverloads
   public GuidedPropulsionData(@Nullable Double initialSpeed, @Nullable Double maxSpeed, @Nullable Double accelerationPerTick) {
      this(initialSpeed, maxSpeed, accelerationPerTick, null, null, null, null, null, null, null, null, 2040, null);
   }

   @JvmOverloads
   public GuidedPropulsionData(@Nullable Double initialSpeed, @Nullable Double maxSpeed) {
      this(initialSpeed, maxSpeed, null, null, null, null, null, null, null, null, null, 2044, null);
   }

   @JvmOverloads
   public GuidedPropulsionData(@Nullable Double initialSpeed) {
      this(initialSpeed, null, null, null, null, null, null, null, null, null, null, 2046, null);
   }

   @JvmOverloads
   public GuidedPropulsionData() {
      this(null, null, null, null, null, null, null, null, null, null, null, 2047, null);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<GuidedPropulsionData> {
      @NotNull
      public static final GuidedPropulsionData.$serializer INSTANCE = new GuidedPropulsionData.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull GuidedPropulsionData value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         GuidedPropulsionData.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final GuidedPropulsionData deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         Double var6 = null;
         Double var7 = null;
         Double var8 = null;
         Integer var9 = null;
         Double var10 = null;
         Integer var11 = null;
         Integer var12 = null;
         Double var13 = null;
         Double var14 = null;
         Double var15 = null;
         Double var16 = null;
         CompositeDecoder var17 = decoder.beginStructure(var2);
         if (var17.decodeSequentially()) {
            var6 = (Double)var17.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)DoubleSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (Double)var17.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)DoubleSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (Double)var17.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)DoubleSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (Integer)var17.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)IntSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = (Double)var17.decodeNullableSerializableElement(var2, 4, (DeserializationStrategy)DoubleSerializer.INSTANCE, var10);
            var5 |= 16;
            var11 = (Integer)var17.decodeNullableSerializableElement(var2, 5, (DeserializationStrategy)IntSerializer.INSTANCE, var11);
            var5 |= 32;
            var12 = (Integer)var17.decodeNullableSerializableElement(var2, 6, (DeserializationStrategy)IntSerializer.INSTANCE, var12);
            var5 |= 64;
            var13 = (Double)var17.decodeNullableSerializableElement(var2, 7, (DeserializationStrategy)DoubleSerializer.INSTANCE, var13);
            var5 |= 128;
            var14 = (Double)var17.decodeNullableSerializableElement(var2, 8, (DeserializationStrategy)DoubleSerializer.INSTANCE, var14);
            var5 |= 256;
            var15 = (Double)var17.decodeNullableSerializableElement(var2, 9, (DeserializationStrategy)DoubleSerializer.INSTANCE, var15);
            var5 |= 512;
            var16 = (Double)var17.decodeNullableSerializableElement(var2, 10, (DeserializationStrategy)DoubleSerializer.INSTANCE, var16);
            var5 |= 1024;
         } else {
            while (var3) {
               int var4 = var17.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (Double)var17.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)DoubleSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Double)var17.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)DoubleSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Double)var17.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)DoubleSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (Integer)var17.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)IntSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (Double)var17.decodeNullableSerializableElement(var2, 4, (DeserializationStrategy)DoubleSerializer.INSTANCE, var10);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = (Integer)var17.decodeNullableSerializableElement(var2, 5, (DeserializationStrategy)IntSerializer.INSTANCE, var11);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = (Integer)var17.decodeNullableSerializableElement(var2, 6, (DeserializationStrategy)IntSerializer.INSTANCE, var12);
                     var5 |= 64;
                     break;
                  case 7:
                     var13 = (Double)var17.decodeNullableSerializableElement(var2, 7, (DeserializationStrategy)DoubleSerializer.INSTANCE, var13);
                     var5 |= 128;
                     break;
                  case 8:
                     var14 = (Double)var17.decodeNullableSerializableElement(var2, 8, (DeserializationStrategy)DoubleSerializer.INSTANCE, var14);
                     var5 |= 256;
                     break;
                  case 9:
                     var15 = (Double)var17.decodeNullableSerializableElement(var2, 9, (DeserializationStrategy)DoubleSerializer.INSTANCE, var15);
                     var5 |= 512;
                     break;
                  case 10:
                     var16 = (Double)var17.decodeNullableSerializableElement(var2, 10, (DeserializationStrategy)DoubleSerializer.INSTANCE, var16);
                     var5 |= 1024;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var17.endStructure(var2);
         return new GuidedPropulsionData(var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (GuidedPropulsionData)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.projectile.GuidedPropulsionData", INSTANCE, 11
         );
         var0.addElement("InitialSpeed", true);
         var0.addElement("MaxSpeed", true);
         var0.addElement("AccelerationPerTick", true);
         var0.addElement("ThrustDurationTicks", true);
         var0.addElement("MaxTurnRateDegreesPerSecond", true);
         var0.addElement("GuidanceLookAheadTicks", true);
         var0.addElement("IgnitionDelayTicks", true);
         var0.addElement("EjectionSpeed", true);
         var0.addElement("EjectionGravityPerTick", true);
         var0.addElement("GlideDragAreaM2", true);
         var0.addElement("GlideMassKg", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<GuidedPropulsionData> serializer() {
         return (KSerializer<GuidedPropulsionData>)GuidedPropulsionData.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
