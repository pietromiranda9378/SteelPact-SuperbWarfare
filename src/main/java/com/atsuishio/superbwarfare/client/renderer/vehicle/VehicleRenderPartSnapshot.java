package com.atsuishio.superbwarfare.client.renderer.vehicle;

import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimChannel;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationFrame;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimPresentationSample;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimProfile;
import com.atsuishio.superbwarfare.api.vehicle.aim.VehicleAimSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.AimPresentationTraceSample;
import com.atsuishio.superbwarfare.network.NetworkTelemetry;
import java.util.Map;
import java.util.WeakHashMap;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class VehicleRenderPartSnapshot {
   @NotNull
   public static final VehicleRenderPartSnapshot.Companion Companion = new VehicleRenderPartSnapshot.Companion(null);
   private final float interpolatedHullYawDegrees;
   private final float hullPitchDegrees;
   private final float hullRollDegrees;
   private final float turretWorldYawDegrees;
   private final float turretPitchDegrees;
   private final float turretYawFromRenderedHullDegrees;
   private final float barrelPitchDegrees;
   private final float stationYawRelativeToTurretDegrees;
   private final float stationYawFromRenderedHullDegrees;
   private final float stationPitchDegrees;
   private final float stationPitchRadians;
   @Nullable
   private final Float ags30PitchDegrees;
   private final float recoilShake;
   private final int cannonRecoilTime;
   private final float cannonRecoilForce;
   private final boolean aimPresentationValid;
   private final boolean stationPresentationValid;
   private final boolean turretHiddenByVehicleState;
   @NotNull
   private static final WeakHashMap<VehicleEntity, VehicleRenderPartSnapshot.Companion.HeldTurretPose> HELD_TURRET_POSES = new WeakHashMap<>();
   @NotNull
   private static final WeakHashMap<VehicleEntity, VehicleRenderPartSnapshot.Companion.HeldStationPose> HELD_STATION_POSES = new WeakHashMap<>();
   private static final long POSE_HOLD_TICKS = 3L;

   public VehicleRenderPartSnapshot(
      float interpolatedHullYawDegrees,
      float hullPitchDegrees,
      float hullRollDegrees,
      float turretWorldYawDegrees,
      float turretPitchDegrees,
      float turretYawFromRenderedHullDegrees,
      float barrelPitchDegrees,
      float stationYawRelativeToTurretDegrees,
      float stationYawFromRenderedHullDegrees,
      float stationPitchDegrees,
      float stationPitchRadians,
      @Nullable Float ags30PitchDegrees,
      float recoilShake,
      int cannonRecoilTime,
      float cannonRecoilForce,
      boolean aimPresentationValid,
      boolean stationPresentationValid,
      boolean turretHiddenByVehicleState
   ) {
      this.interpolatedHullYawDegrees = interpolatedHullYawDegrees;
      this.hullPitchDegrees = hullPitchDegrees;
      this.hullRollDegrees = hullRollDegrees;
      this.turretWorldYawDegrees = turretWorldYawDegrees;
      this.turretPitchDegrees = turretPitchDegrees;
      this.turretYawFromRenderedHullDegrees = turretYawFromRenderedHullDegrees;
      this.barrelPitchDegrees = barrelPitchDegrees;
      this.stationYawRelativeToTurretDegrees = stationYawRelativeToTurretDegrees;
      this.stationYawFromRenderedHullDegrees = stationYawFromRenderedHullDegrees;
      this.stationPitchDegrees = stationPitchDegrees;
      this.stationPitchRadians = stationPitchRadians;
      this.ags30PitchDegrees = ags30PitchDegrees;
      this.recoilShake = recoilShake;
      this.cannonRecoilTime = cannonRecoilTime;
      this.cannonRecoilForce = cannonRecoilForce;
      this.aimPresentationValid = aimPresentationValid;
      this.stationPresentationValid = stationPresentationValid;
      this.turretHiddenByVehicleState = turretHiddenByVehicleState;
   }

   public final float getInterpolatedHullYawDegrees() {
      return this.interpolatedHullYawDegrees;
   }

   public final float getHullPitchDegrees() {
      return this.hullPitchDegrees;
   }

   public final float getHullRollDegrees() {
      return this.hullRollDegrees;
   }

   public final float getTurretWorldYawDegrees() {
      return this.turretWorldYawDegrees;
   }

   public final float getTurretPitchDegrees() {
      return this.turretPitchDegrees;
   }

   public final float getTurretYawFromRenderedHullDegrees() {
      return this.turretYawFromRenderedHullDegrees;
   }

   public final float getBarrelPitchDegrees() {
      return this.barrelPitchDegrees;
   }

   public final float getStationYawRelativeToTurretDegrees() {
      return this.stationYawRelativeToTurretDegrees;
   }

   public final float getStationYawFromRenderedHullDegrees() {
      return this.stationYawFromRenderedHullDegrees;
   }

   public final float getStationPitchDegrees() {
      return this.stationPitchDegrees;
   }

   public final float getStationPitchRadians() {
      return this.stationPitchRadians;
   }

   @Nullable
   public final Float getAgs30PitchDegrees() {
      return this.ags30PitchDegrees;
   }

   public final float getRecoilShake() {
      return this.recoilShake;
   }

   public final int getCannonRecoilTime() {
      return this.cannonRecoilTime;
   }

   public final float getCannonRecoilForce() {
      return this.cannonRecoilForce;
   }

   public final boolean getAimPresentationValid() {
      return this.aimPresentationValid;
   }

   public final boolean getStationPresentationValid() {
      return this.stationPresentationValid;
   }

   public final boolean getTurretHiddenByVehicleState() {
      return this.turretHiddenByVehicleState;
   }

   public final float component1() {
      return this.interpolatedHullYawDegrees;
   }

   public final float component2() {
      return this.hullPitchDegrees;
   }

   public final float component3() {
      return this.hullRollDegrees;
   }

   public final float component4() {
      return this.turretWorldYawDegrees;
   }

   public final float component5() {
      return this.turretPitchDegrees;
   }

   public final float component6() {
      return this.turretYawFromRenderedHullDegrees;
   }

   public final float component7() {
      return this.barrelPitchDegrees;
   }

   public final float component8() {
      return this.stationYawRelativeToTurretDegrees;
   }

   public final float component9() {
      return this.stationYawFromRenderedHullDegrees;
   }

   public final float component10() {
      return this.stationPitchDegrees;
   }

   public final float component11() {
      return this.stationPitchRadians;
   }

   @Nullable
   public final Float component12() {
      return this.ags30PitchDegrees;
   }

   public final float component13() {
      return this.recoilShake;
   }

   public final int component14() {
      return this.cannonRecoilTime;
   }

   public final float component15() {
      return this.cannonRecoilForce;
   }

   public final boolean component16() {
      return this.aimPresentationValid;
   }

   public final boolean component17() {
      return this.stationPresentationValid;
   }

   public final boolean component18() {
      return this.turretHiddenByVehicleState;
   }

   @NotNull
   public final VehicleRenderPartSnapshot copy(
      float interpolatedHullYawDegrees,
      float hullPitchDegrees,
      float hullRollDegrees,
      float turretWorldYawDegrees,
      float turretPitchDegrees,
      float turretYawFromRenderedHullDegrees,
      float barrelPitchDegrees,
      float stationYawRelativeToTurretDegrees,
      float stationYawFromRenderedHullDegrees,
      float stationPitchDegrees,
      float stationPitchRadians,
      @Nullable Float ags30PitchDegrees,
      float recoilShake,
      int cannonRecoilTime,
      float cannonRecoilForce,
      boolean aimPresentationValid,
      boolean stationPresentationValid,
      boolean turretHiddenByVehicleState
   ) {
      return new VehicleRenderPartSnapshot(
         interpolatedHullYawDegrees,
         hullPitchDegrees,
         hullRollDegrees,
         turretWorldYawDegrees,
         turretPitchDegrees,
         turretYawFromRenderedHullDegrees,
         barrelPitchDegrees,
         stationYawRelativeToTurretDegrees,
         stationYawFromRenderedHullDegrees,
         stationPitchDegrees,
         stationPitchRadians,
         ags30PitchDegrees,
         recoilShake,
         cannonRecoilTime,
         cannonRecoilForce,
         aimPresentationValid,
         stationPresentationValid,
         turretHiddenByVehicleState
      );
   }

   // $VF: synthetic method
   public static VehicleRenderPartSnapshot copy$default(
      VehicleRenderPartSnapshot var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      Float var12,
      float var13,
      int var14,
      float var15,
      boolean var16,
      boolean var17,
      boolean var18,
      int var19,
      Object var20
   ) {
      if ((var19 & 1) != 0) {
         var1 = var0.interpolatedHullYawDegrees;
      }

      if ((var19 & 2) != 0) {
         var2 = var0.hullPitchDegrees;
      }

      if ((var19 & 4) != 0) {
         var3 = var0.hullRollDegrees;
      }

      if ((var19 & 8) != 0) {
         var4 = var0.turretWorldYawDegrees;
      }

      if ((var19 & 16) != 0) {
         var5 = var0.turretPitchDegrees;
      }

      if ((var19 & 32) != 0) {
         var6 = var0.turretYawFromRenderedHullDegrees;
      }

      if ((var19 & 64) != 0) {
         var7 = var0.barrelPitchDegrees;
      }

      if ((var19 & 128) != 0) {
         var8 = var0.stationYawRelativeToTurretDegrees;
      }

      if ((var19 & 256) != 0) {
         var9 = var0.stationYawFromRenderedHullDegrees;
      }

      if ((var19 & 512) != 0) {
         var10 = var0.stationPitchDegrees;
      }

      if ((var19 & 1024) != 0) {
         var11 = var0.stationPitchRadians;
      }

      if ((var19 & 2048) != 0) {
         var12 = var0.ags30PitchDegrees;
      }

      if ((var19 & 4096) != 0) {
         var13 = var0.recoilShake;
      }

      if ((var19 & 8192) != 0) {
         var14 = var0.cannonRecoilTime;
      }

      if ((var19 & 16384) != 0) {
         var15 = var0.cannonRecoilForce;
      }

      if ((var19 & 32768) != 0) {
         var16 = var0.aimPresentationValid;
      }

      if ((var19 & 65536) != 0) {
         var17 = var0.stationPresentationValid;
      }

      if ((var19 & 131072) != 0) {
         var18 = var0.turretHiddenByVehicleState;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleRenderPartSnapshot(interpolatedHullYawDegrees="
         + this.interpolatedHullYawDegrees
         + ", hullPitchDegrees="
         + this.hullPitchDegrees
         + ", hullRollDegrees="
         + this.hullRollDegrees
         + ", turretWorldYawDegrees="
         + this.turretWorldYawDegrees
         + ", turretPitchDegrees="
         + this.turretPitchDegrees
         + ", turretYawFromRenderedHullDegrees="
         + this.turretYawFromRenderedHullDegrees
         + ", barrelPitchDegrees="
         + this.barrelPitchDegrees
         + ", stationYawRelativeToTurretDegrees="
         + this.stationYawRelativeToTurretDegrees
         + ", stationYawFromRenderedHullDegrees="
         + this.stationYawFromRenderedHullDegrees
         + ", stationPitchDegrees="
         + this.stationPitchDegrees
         + ", stationPitchRadians="
         + this.stationPitchRadians
         + ", ags30PitchDegrees="
         + this.ags30PitchDegrees
         + ", recoilShake="
         + this.recoilShake
         + ", cannonRecoilTime="
         + this.cannonRecoilTime
         + ", cannonRecoilForce="
         + this.cannonRecoilForce
         + ", aimPresentationValid="
         + this.aimPresentationValid
         + ", stationPresentationValid="
         + this.stationPresentationValid
         + ", turretHiddenByVehicleState="
         + this.turretHiddenByVehicleState
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.interpolatedHullYawDegrees);
      result = result * 31 + Float.hashCode(this.hullPitchDegrees);
      result = result * 31 + Float.hashCode(this.hullRollDegrees);
      result = result * 31 + Float.hashCode(this.turretWorldYawDegrees);
      result = result * 31 + Float.hashCode(this.turretPitchDegrees);
      result = result * 31 + Float.hashCode(this.turretYawFromRenderedHullDegrees);
      result = result * 31 + Float.hashCode(this.barrelPitchDegrees);
      result = result * 31 + Float.hashCode(this.stationYawRelativeToTurretDegrees);
      result = result * 31 + Float.hashCode(this.stationYawFromRenderedHullDegrees);
      result = result * 31 + Float.hashCode(this.stationPitchDegrees);
      result = result * 31 + Float.hashCode(this.stationPitchRadians);
      result = result * 31 + (this.ags30PitchDegrees == null ? 0 : this.ags30PitchDegrees.hashCode());
      result = result * 31 + Float.hashCode(this.recoilShake);
      result = result * 31 + Integer.hashCode(this.cannonRecoilTime);
      result = result * 31 + Float.hashCode(this.cannonRecoilForce);
      result = result * 31 + Boolean.hashCode(this.aimPresentationValid);
      result = result * 31 + Boolean.hashCode(this.stationPresentationValid);
      return result * 31 + Boolean.hashCode(this.turretHiddenByVehicleState);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleRenderPartSnapshot var2)) {
         return false;
      } else if (Float.compare(this.interpolatedHullYawDegrees, var2.interpolatedHullYawDegrees) != 0) {
         return false;
      } else if (Float.compare(this.hullPitchDegrees, var2.hullPitchDegrees) != 0) {
         return false;
      } else if (Float.compare(this.hullRollDegrees, var2.hullRollDegrees) != 0) {
         return false;
      } else if (Float.compare(this.turretWorldYawDegrees, var2.turretWorldYawDegrees) != 0) {
         return false;
      } else if (Float.compare(this.turretPitchDegrees, var2.turretPitchDegrees) != 0) {
         return false;
      } else if (Float.compare(this.turretYawFromRenderedHullDegrees, var2.turretYawFromRenderedHullDegrees) != 0) {
         return false;
      } else if (Float.compare(this.barrelPitchDegrees, var2.barrelPitchDegrees) != 0) {
         return false;
      } else if (Float.compare(this.stationYawRelativeToTurretDegrees, var2.stationYawRelativeToTurretDegrees) != 0) {
         return false;
      } else if (Float.compare(this.stationYawFromRenderedHullDegrees, var2.stationYawFromRenderedHullDegrees) != 0) {
         return false;
      } else if (Float.compare(this.stationPitchDegrees, var2.stationPitchDegrees) != 0) {
         return false;
      } else if (Float.compare(this.stationPitchRadians, var2.stationPitchRadians) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.ags30PitchDegrees, var2.ags30PitchDegrees)) {
         return false;
      } else if (Float.compare(this.recoilShake, var2.recoilShake) != 0) {
         return false;
      } else if (this.cannonRecoilTime != var2.cannonRecoilTime) {
         return false;
      } else if (Float.compare(this.cannonRecoilForce, var2.cannonRecoilForce) != 0) {
         return false;
      } else if (this.aimPresentationValid != var2.aimPresentationValid) {
         return false;
      } else {
         return this.stationPresentationValid != var2.stationPresentationValid ? false : this.turretHiddenByVehicleState == var2.turretHiddenByVehicleState;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleRenderPartSnapshot self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeFloatElement(serialDesc, 0, self.interpolatedHullYawDegrees);
      output.encodeFloatElement(serialDesc, 1, self.hullPitchDegrees);
      output.encodeFloatElement(serialDesc, 2, self.hullRollDegrees);
      output.encodeFloatElement(serialDesc, 3, self.turretWorldYawDegrees);
      output.encodeFloatElement(serialDesc, 4, self.turretPitchDegrees);
      output.encodeFloatElement(serialDesc, 5, self.turretYawFromRenderedHullDegrees);
      output.encodeFloatElement(serialDesc, 6, self.barrelPitchDegrees);
      output.encodeFloatElement(serialDesc, 7, self.stationYawRelativeToTurretDegrees);
      output.encodeFloatElement(serialDesc, 8, self.stationYawFromRenderedHullDegrees);
      output.encodeFloatElement(serialDesc, 9, self.stationPitchDegrees);
      output.encodeFloatElement(serialDesc, 10, self.stationPitchRadians);
      output.encodeNullableSerializableElement(serialDesc, 11, (SerializationStrategy)FloatSerializer.INSTANCE, self.ags30PitchDegrees);
      output.encodeFloatElement(serialDesc, 12, self.recoilShake);
      output.encodeIntElement(serialDesc, 13, self.cannonRecoilTime);
      output.encodeFloatElement(serialDesc, 14, self.cannonRecoilForce);
      output.encodeBooleanElement(serialDesc, 15, self.aimPresentationValid);
      output.encodeBooleanElement(serialDesc, 16, self.stationPresentationValid);
      output.encodeBooleanElement(serialDesc, 17, self.turretHiddenByVehicleState);
   }

   // $VF: synthetic method
   public VehicleRenderPartSnapshot(
      int seen0,
      float interpolatedHullYawDegrees,
      float hullPitchDegrees,
      float hullRollDegrees,
      float turretWorldYawDegrees,
      float turretPitchDegrees,
      float turretYawFromRenderedHullDegrees,
      float barrelPitchDegrees,
      float stationYawRelativeToTurretDegrees,
      float stationYawFromRenderedHullDegrees,
      float stationPitchDegrees,
      float stationPitchRadians,
      Float ags30PitchDegrees,
      float recoilShake,
      int cannonRecoilTime,
      float cannonRecoilForce,
      boolean aimPresentationValid,
      boolean stationPresentationValid,
      boolean turretHiddenByVehicleState,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (262143 != (262143 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 262143, VehicleRenderPartSnapshot.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.interpolatedHullYawDegrees = interpolatedHullYawDegrees;
      this.hullPitchDegrees = hullPitchDegrees;
      this.hullRollDegrees = hullRollDegrees;
      this.turretWorldYawDegrees = turretWorldYawDegrees;
      this.turretPitchDegrees = turretPitchDegrees;
      this.turretYawFromRenderedHullDegrees = turretYawFromRenderedHullDegrees;
      this.barrelPitchDegrees = barrelPitchDegrees;
      this.stationYawRelativeToTurretDegrees = stationYawRelativeToTurretDegrees;
      this.stationYawFromRenderedHullDegrees = stationYawFromRenderedHullDegrees;
      this.stationPitchDegrees = stationPitchDegrees;
      this.stationPitchRadians = stationPitchRadians;
      this.ags30PitchDegrees = ags30PitchDegrees;
      this.recoilShake = recoilShake;
      this.cannonRecoilTime = cannonRecoilTime;
      this.cannonRecoilForce = cannonRecoilForce;
      this.aimPresentationValid = aimPresentationValid;
      this.stationPresentationValid = stationPresentationValid;
      this.turretHiddenByVehicleState = turretHiddenByVehicleState;
   }

   @JvmStatic
   @NotNull
   public static final VehicleRenderPartSnapshot capture(@NotNull VehicleEntity vehicle, float renderedHullYawDegrees, float partialTick) {
      return Companion.capture(vehicle, renderedHullYawDegrees, partialTick);
   }

   @JvmStatic
   @NotNull
   public static final VehicleRenderPartSnapshot capture(@NotNull VehicleEntity vehicle, float partialTick) {
      return Companion.capture(vehicle, partialTick);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleRenderPartSnapshot> {
      @NotNull
      public static final VehicleRenderPartSnapshot.$serializer INSTANCE = new VehicleRenderPartSnapshot.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleRenderPartSnapshot value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleRenderPartSnapshot.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleRenderPartSnapshot deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         float var6 = 0.0F;
         float var7 = 0.0F;
         float var8 = 0.0F;
         float var9 = 0.0F;
         float var10 = 0.0F;
         float var11 = 0.0F;
         float var12 = 0.0F;
         float var13 = 0.0F;
         float var14 = 0.0F;
         float var15 = 0.0F;
         float var16 = 0.0F;
         Float var17 = null;
         float var18 = 0.0F;
         int var19 = 0;
         float var20 = 0.0F;
         boolean var21 = false;
         boolean var22 = false;
         boolean var23 = false;
         CompositeDecoder var24 = decoder.beginStructure(var2);
         if (var24.decodeSequentially()) {
            var6 = var24.decodeFloatElement(var2, 0);
            var5 |= 1;
            var7 = var24.decodeFloatElement(var2, 1);
            var5 |= 2;
            var8 = var24.decodeFloatElement(var2, 2);
            var5 |= 4;
            var9 = var24.decodeFloatElement(var2, 3);
            var5 |= 8;
            var10 = var24.decodeFloatElement(var2, 4);
            var5 |= 16;
            var11 = var24.decodeFloatElement(var2, 5);
            var5 |= 32;
            var12 = var24.decodeFloatElement(var2, 6);
            var5 |= 64;
            var13 = var24.decodeFloatElement(var2, 7);
            var5 |= 128;
            var14 = var24.decodeFloatElement(var2, 8);
            var5 |= 256;
            var15 = var24.decodeFloatElement(var2, 9);
            var5 |= 512;
            var16 = var24.decodeFloatElement(var2, 10);
            var5 |= 1024;
            var17 = (Float)var24.decodeNullableSerializableElement(var2, 11, (DeserializationStrategy)FloatSerializer.INSTANCE, var17);
            var5 |= 2048;
            var18 = var24.decodeFloatElement(var2, 12);
            var5 |= 4096;
            var19 = var24.decodeIntElement(var2, 13);
            var5 |= 8192;
            var20 = var24.decodeFloatElement(var2, 14);
            var5 |= 16384;
            var21 = var24.decodeBooleanElement(var2, 15);
            var5 |= 32768;
            var22 = var24.decodeBooleanElement(var2, 16);
            var5 |= 65536;
            var23 = var24.decodeBooleanElement(var2, 17);
            var5 |= 131072;
         } else {
            while (var3) {
               int var4 = var24.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var24.decodeFloatElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var24.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var24.decodeFloatElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var24.decodeFloatElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var24.decodeFloatElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var24.decodeFloatElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = var24.decodeFloatElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var13 = var24.decodeFloatElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var14 = var24.decodeFloatElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var15 = var24.decodeFloatElement(var2, 9);
                     var5 |= 512;
                     break;
                  case 10:
                     var16 = var24.decodeFloatElement(var2, 10);
                     var5 |= 1024;
                     break;
                  case 11:
                     var17 = (Float)var24.decodeNullableSerializableElement(var2, 11, (DeserializationStrategy)FloatSerializer.INSTANCE, var17);
                     var5 |= 2048;
                     break;
                  case 12:
                     var18 = var24.decodeFloatElement(var2, 12);
                     var5 |= 4096;
                     break;
                  case 13:
                     var19 = var24.decodeIntElement(var2, 13);
                     var5 |= 8192;
                     break;
                  case 14:
                     var20 = var24.decodeFloatElement(var2, 14);
                     var5 |= 16384;
                     break;
                  case 15:
                     var21 = var24.decodeBooleanElement(var2, 15);
                     var5 |= 32768;
                     break;
                  case 16:
                     var22 = var24.decodeBooleanElement(var2, 16);
                     var5 |= 65536;
                     break;
                  case 17:
                     var23 = var24.decodeBooleanElement(var2, 17);
                     var5 |= 131072;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var24.endStructure(var2);
         return new VehicleRenderPartSnapshot(
            var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15, var16, var17, var18, var19, var20, var21, var22, var23, null
         );
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)FloatSerializer.INSTANCE),
            FloatSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (VehicleRenderPartSnapshot)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.client.renderer.vehicle.VehicleRenderPartSnapshot", INSTANCE, 18
         );
         var0.addElement("interpolatedHullYawDegrees", false);
         var0.addElement("hullPitchDegrees", false);
         var0.addElement("hullRollDegrees", false);
         var0.addElement("turretWorldYawDegrees", false);
         var0.addElement("turretPitchDegrees", false);
         var0.addElement("turretYawFromRenderedHullDegrees", false);
         var0.addElement("barrelPitchDegrees", false);
         var0.addElement("stationYawRelativeToTurretDegrees", false);
         var0.addElement("stationYawFromRenderedHullDegrees", false);
         var0.addElement("stationPitchDegrees", false);
         var0.addElement("stationPitchRadians", false);
         var0.addElement("ags30PitchDegrees", false);
         var0.addElement("recoilShake", false);
         var0.addElement("cannonRecoilTime", false);
         var0.addElement("cannonRecoilForce", false);
         var0.addElement("aimPresentationValid", false);
         var0.addElement("stationPresentationValid", false);
         var0.addElement("turretHiddenByVehicleState", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final VehicleRenderPartSnapshot capture(@NotNull VehicleEntity vehicle, float renderedHullYawDegrees, float partialTick) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         FarVehiclePresentation turretSeat = FarVehicleCopies.frame(vehicle);
         if (turretSeat != null) {
            int $i$a$-let-VehicleRenderPartSnapshot$Companion$capture$1 = 0;
            return turretSeat.getSnapshot().getParts();
         } else {
            int turretSeatx = vehicle.getTurretControllerIndex();
            Integer stationWeapon = turretSeatx;
            int it = stationWeapon.intValue();
            int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$turretWeapon$1 = 0;
            Integer var10000 = it >= 0 ? stationWeapon : null;
            int var93;
            if ((it >= 0 ? stationWeapon : null) != null) {
               $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$turretWeapon$1 = var10000.intValue();
               int $i$a$-let-VehicleRenderPartSnapshot$Companion$capture$turretWeapon$2 = 0;
               var93 = vehicle.getSelectedWeapon($i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$turretWeapon$1);
            } else {
               var93 = -1;
            }

            int turretWeapon = var93;
            int stationSeat = vehicle.getPassengerWeaponStationControllerIndex();
            Integer var47 = stationSeat;
            int itx = var47.intValue();
            int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$stationWeapon$1 = 0;
            Integer var94 = itx >= 0 ? var47 : null;
            int var95;
            if ((itx >= 0 ? var47 : null) != null) {
               $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$stationWeapon$1 = var94.intValue();
               int $i$a$-let-VehicleRenderPartSnapshot$Companion$capture$stationWeapon$2 = 0;
               var95 = vehicle.getSelectedWeapon($i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$stationWeapon$1);
            } else {
               var95 = -1;
            }

            int stationWeaponx = var95;
            boolean localStation = vehicle.isPassengerStationLocalAim(stationSeat, stationWeaponx);
            VehicleAimSnapshot var96;
            if (localStation && !vehicle.level().isClientSide && !vehicle.isWreck()) {
               VehicleAimSnapshot var50 = vehicle.getVehicleAimSnapshot(stationSeat, stationWeaponx);
               if (var50 != null) {
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$serverStation$1 = 0;
                  var96 = var50.getChannel() == VehicleAimChannel.PASSENGER_WEAPON ? var50 : null;
               } else {
                  var96 = null;
               }
            } else {
               var96 = null;
            }

            VehicleAimSnapshot serverStation = var96;
            boolean coherentBase = vehicle.level().isClientSide
               && !vehicle.isWreck()
               && (vehicle.resolveVehicleFlightStrategy() == null || vehicle.usesStampedFlightPresentation() || localStation);
            boolean coherentTurret = coherentBase
               && !localStation
               && turretSeatx >= 0
               && turretWeapon >= 0
               && (vehicle.getNthEntity(turretSeatx) instanceof Player || vehicle.usesStampedFlightPresentation())
               && vehicle.resolveVehicleAimProfile(turretSeatx, turretWeapon) != null;
            boolean coherentStation = coherentBase
               && stationSeat >= 0
               && stationWeaponx >= 0
               && (vehicle.getNthEntity(stationSeat) instanceof Player || vehicle.usesStampedFlightPresentation())
               && vehicle.resolveVehicleAimProfile(stationSeat, stationWeaponx) != null;
            boolean coherentAimPresentation = coherentTurret || coherentStation;
            int presentationEpoch = coherentAimPresentation ? vehicle.getAimPresentationEpoch() : Integer.MIN_VALUE;
            VehicleAimPresentationFrame var97;
            if (coherentTurret || coherentStation && !vehicle.isHullParentedPassengerWeaponStation()) {
               VehicleAimPresentationFrame resolvedStation = vehicle.resolveAimPresentationFrame(
                  VehicleAimChannel.TURRET, turretSeatx, turretWeapon, partialTick
               );
               if (resolvedStation != null) {
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$resolvedTurret$1 = 0;
                  var97 = resolvedStation.getPresentationEpoch() == presentationEpoch ? resolvedStation : null;
               } else {
                  var97 = null;
               }
            } else {
               var97 = null;
            }

            VehicleAimPresentationFrame resolvedTurret = var97;
            VehicleAimPresentationFrame var98;
            if (coherentStation) {
               VehicleAimPresentationFrame turretFrame = vehicle.resolveAimPresentationFrame(
                  VehicleAimChannel.PASSENGER_WEAPON, stationSeat, stationWeaponx, partialTick
               );
               if (turretFrame != null) {
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$resolvedStation$1 = 0;
                  var98 = turretFrame.getPresentationEpoch() == presentationEpoch ? turretFrame : null;
               } else {
                  var98 = null;
               }
            } else {
               var98 = null;
            }

            VehicleAimPresentationFrame resolvedStation = var98;
            VehicleAimPresentationFrame var99 = resolvedTurret;
            if (resolvedTurret == null) {
               var99 = resolvedStation;
            }

            VehicleAimPresentationFrame turretFrame = var99;
            long now = vehicle.level().getGameTime();
            if (vehicle.isRemoved() || vehicle.isWreck()) {
               VehicleRenderPartSnapshot.HELD_TURRET_POSES.remove(vehicle);
               VehicleRenderPartSnapshot.HELD_STATION_POSES.remove(vehicle);
            }

            if (coherentAimPresentation && turretFrame != null && !turretFrame.getContinuityReprojected()) {
               VehicleRenderPartSnapshot.HELD_TURRET_POSES
                  .put(
                     vehicle,
                     new VehicleRenderPartSnapshot.Companion.HeldTurretPose(
                        presentationEpoch, turretSeatx, turretWeapon, turretFrame.getPresentedTurretYaw(), turretFrame.getPresentedTurretPitch(), now
                     )
                  );
            }

            if (coherentStation
               && resolvedStation != null
               && !resolvedStation.getContinuityReprojected()
               && resolvedStation.getPresentedStationYaw() != null
               && resolvedStation.getPresentedStationPitch() != null) {
               Map var100 = VehicleRenderPartSnapshot.HELD_STATION_POSES;
               Float var10007 = resolvedStation.getPresentedStationYaw();
               Intrinsics.checkNotNull(var10007);
               float var128 = var10007;
               Float var10008 = resolvedStation.getPresentedStationPitch();
               Intrinsics.checkNotNull(var10008);
               var100.put(
                  vehicle, new VehicleRenderPartSnapshot.Companion.HeldStationPose(presentationEpoch, stationSeat, stationWeaponx, var128, var10008, now)
               );
            }

            VehicleRenderPartSnapshot.Companion.HeldTurretPose var101 = VehicleRenderPartSnapshot.HELD_TURRET_POSES.get(vehicle);
            VehicleRenderPartSnapshot.Companion.HeldTurretPose var103;
            if (var101 != null) {
               VehicleRenderPartSnapshot.Companion.HeldTurretPose synchronizedTurretYaw;
               label537: {
                  synchronizedTurretYaw = var101;
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$heldTurret$1 = 0;
                  if (synchronizedTurretYaw.getEpoch() == presentationEpoch
                     && synchronizedTurretYaw.getSeat() == turretSeatx
                     && synchronizedTurretYaw.getWeapon() == turretWeapon) {
                     long synchronizedStationPitch = now - synchronizedTurretYaw.getCapturedGameTime();
                     if (0L <= synchronizedStationPitch ? synchronizedStationPitch < 4L : false) {
                        var102 = true;
                        break label537;
                     }
                  }

                  var102 = false;
               }

               var103 = var102 ? synchronizedTurretYaw : null;
            } else {
               var103 = null;
            }

            VehicleRenderPartSnapshot.Companion.HeldTurretPose heldTurret = var103;
            VehicleRenderPartSnapshot.Companion.HeldStationPose var104 = VehicleRenderPartSnapshot.HELD_STATION_POSES.get(vehicle);
            VehicleRenderPartSnapshot.Companion.HeldStationPose var106;
            if (var104 != null) {
               VehicleRenderPartSnapshot.Companion.HeldStationPose synchronizedTurretPitch;
               label527: {
                  synchronizedTurretPitch = var104;
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$heldStation$1 = 0;
                  if (synchronizedTurretPitch.getEpoch() == presentationEpoch
                     && synchronizedTurretPitch.getSeat() == stationSeat
                     && synchronizedTurretPitch.getWeapon() == stationWeaponx) {
                     long aimPresentationValid = now - synchronizedTurretPitch.getCapturedGameTime();
                     if (0L <= aimPresentationValid ? aimPresentationValid < 4L : false) {
                        var105 = true;
                        break label527;
                     }
                  }

                  var105 = false;
               }

               var106 = var105 ? synchronizedTurretPitch : null;
            } else {
               var106 = null;
            }

            VehicleRenderPartSnapshot.Companion.HeldStationPose heldStation;
            boolean stationPresentationValid;
            float synchronizedTurretPitch;
            float synchronizedStationYaw;
            float synchronizedStationPitch;
            boolean aimPresentationValid;
            heldStation = var106;
            float synchronizedTurretYaw = VehicleRenderPartAngles.INSTANCE.yaw(vehicle.getTurretYRotO(), vehicle.getTurretYRot(), partialTick);
            synchronizedTurretPitch = VehicleRenderPartAngles.INSTANCE.pitch(vehicle.getTurretXRotO(), vehicle.getTurretXRot(), partialTick);
            synchronizedStationYaw = VehicleRenderPartAngles.INSTANCE.yaw(vehicle.getGunYRotO(), vehicle.getGunYRot(), partialTick);
            synchronizedStationPitch = VehicleRenderPartAngles.INSTANCE.pitch(vehicle.getGunXRotO(), vehicle.getGunXRot(), partialTick);
            aimPresentationValid = true;
            stationPresentationValid = !localStation || resolvedStation != null || serverStation != null;
            label513:
            if (coherentAimPresentation) {
               if (turretFrame != null) {
                  Float stationWorldYaw = turretFrame.getPresentedTurretYaw();
                  float p0 = stationWorldYaw.floatValue();
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$turretWorldYaw$1 = 0;
                  Float var107 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? stationWorldYaw : null;
                  if (var107 != null) {
                     var109 = var107;
                     break label513;
                  }
               }

               Float var108;
               if (heldTurret == null) {
                  var108 = null;
               } else {
                  Float var68 = heldTurret.getYaw();
                  float p0 = var68.floatValue();
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$turretWorldYaw$2 = 0;
                  var108 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var68 : null;
               }

               var109 = var108 != null ? var108 : 0.0F;
            } else {
               var109 = synchronizedTurretYaw;
            }

            float turretWorldYaw;
            turretWorldYaw = var109;
            label492:
            if (coherentAimPresentation) {
               if (turretFrame != null) {
                  Float var66 = turretFrame.getPresentedTurretPitch();
                  float p0 = var66.floatValue();
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$turretPitch$1 = 0;
                  Float var110 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var66 : null;
                  if (var110 != null) {
                     var112 = var110;
                     break label492;
                  }
               }

               Float var111;
               if (heldTurret == null) {
                  var111 = null;
               } else {
                  Float var72 = heldTurret.getPitch();
                  float p0 = var72.floatValue();
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$turretPitch$2 = 0;
                  var111 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var72 : null;
               }

               var112 = var111 != null ? var111 : 0.0F;
            } else {
               var112 = synchronizedTurretPitch;
            }

            float turretPitch;
            float turretYawFromRenderedHull;
            turretPitch = var112;
            turretYawFromRenderedHull = coherentAimPresentation ? turretWorldYaw : Mth.wrapDegrees(renderedHullYawDegrees - vehicle.getBarrelYRot(partialTick));
            label470:
            if (localStation) {
               if (resolvedStation != null) {
                  Float var113 = resolvedStation.getPresentedStationYaw();
                  if (var113 != null) {
                     var114 = var113;
                     break label470;
                  }
               }

               var114 = serverStation != null ? serverStation.getActualYaw() : 0.0F;
            } else {
               label465:
               if (coherentStation) {
                  if (resolvedStation != null) {
                     Float var115 = resolvedStation.getPresentedStationYaw();
                     if (var115 != null) {
                        Float var73 = var115;
                        float p0 = var73.floatValue();
                        int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$stationWorldYaw$1 = 0;
                        Float var116 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var73 : null;
                        if (var116 != null) {
                           var114 = var116;
                           break label465;
                        }
                     }
                  }

                  Float var117;
                  if (heldStation == null) {
                     var117 = null;
                  } else {
                     Float var82 = heldStation.getYaw();
                     float p0 = var82.floatValue();
                     int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$stationWorldYaw$2 = 0;
                     var117 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var82 : null;
                  }

                  var114 = var117 != null ? var117 : 0.0F;
               } else {
                  var114 = synchronizedStationYaw;
               }
            }

            float stationWorldYaw = var114;
            float var120;
            if (localStation) {
               label441: {
                  if (resolvedStation != null) {
                     Float var118 = resolvedStation.getPresentedStationPitch();
                     if (var118 != null) {
                        var119 = var118;
                        break label441;
                     }
                  }

                  var119 = serverStation != null ? serverStation.getActualPitch() : 0.0F;
               }

               var120 = -var119;
            } else if (coherentStation) {
               label620: {
                  if (resolvedStation != null) {
                     Float var121 = resolvedStation.getPresentedStationPitch();
                     if (var121 != null) {
                        Float var78 = var121;
                        float p0 = var78.floatValue();
                        int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$stationPitch$1 = 0;
                        Float var122 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var78 : null;
                        if (var122 != null) {
                           var124 = var122;
                           break label620;
                        }
                     }
                  }

                  Float var123;
                  if (heldStation != null) {
                     Float var86 = heldStation.getPitch();
                     float p0 = var86.floatValue();
                     int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$stationPitch$2 = 0;
                     var123 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var86 : null;
                  } else {
                     var123 = null;
                  }

                  var124 = var123 != null ? var123 : 0.0F;
               }

               float itxx = var124;
               int $i$a$-let-VehicleRenderPartSnapshot$Companion$capture$stationPitch$3 = 0;
               var120 = Mth.clamp(-itxx, vehicle.getPassengerWeaponMinPitch(), vehicle.getPassengerWeaponMaxPitch());
            } else {
               var120 = Mth.clamp(-synchronizedStationPitch, vehicle.getPassengerWeaponMinPitch(), vehicle.getPassengerWeaponMaxPitch());
            }

            float stationPitch = var120;
            float var125;
            if (localStation) {
               var125 = stationWorldYaw;
            } else if (coherentStation) {
               int $i$a$-let-VehicleRenderPartSnapshot$Companion$capture$stationYawRelativeToTurret$1 = 0;
               var125 = Mth.wrapDegrees(stationWorldYaw - turretWorldYaw);
            } else {
               var125 = Mth.wrapDegrees(stationWorldYaw - turretWorldYaw);
            }

            float stationYawRelativeToTurret;
            label415: {
               stationYawRelativeToTurret = var125;
               if (coherentTurret && Intrinsics.areEqual(vehicle.getGunName(turretSeatx, turretWeapon), "GrenadeLauncher")) {
                  VehicleAimProfile var126 = vehicle.resolveVehicleAimProfile(turretSeatx, turretWeapon);
                  if ((var126 != null ? var126.getChannel() : null) == VehicleAimChannel.TURRET) {
                     Float var80 = turretFrame != null ? turretFrame.getPresentedTurretPitch() : (heldTurret != null ? heldTurret.getPitch() : null);
                     if (var80 != null) {
                        float p0 = var80.floatValue();
                        int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$ags30PitchDegrees$1 = 0;
                        Float var84 = !Float.isInfinite(p0) && !Float.isNaN(p0) ? var80 : null;
                        if (var84 != null) {
                           p0 = var84.floatValue();
                           $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$capture$ags30PitchDegrees$1 = 0;
                           var127 = Mth.clamp(-p0, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch());
                           break label415;
                        }
                     }

                     var127 = null;
                     break label415;
                  }
               }

               var127 = null;
            }

            Float ags30PitchDegrees = var127;
            if (coherentTurret || coherentStation) {
               VehicleAimChannel var10002;
               label392: {
                  if (turretFrame != null) {
                     var10002 = turretFrame.getChannel();
                     if (var10002 != null) {
                        break label392;
                     }
                  }

                  var10002 = VehicleAimChannel.TURRET;
               }

               this.recordRendererAimTrace(vehicle, var10002, turretFrame, turretWorldYaw, turretPitch, heldTurret != null, presentationEpoch, partialTick);
               if (coherentStation) {
                  this.recordRendererAimTrace(
                     vehicle,
                     VehicleAimChannel.PASSENGER_WEAPON,
                     resolvedStation,
                     stationWorldYaw,
                     stationPitch,
                     heldStation != null,
                     presentationEpoch,
                     partialTick
                  );
               }
            }

            return new VehicleRenderPartSnapshot(
               vehicle.getYaw(partialTick),
               vehicle.getPitch(partialTick),
               vehicle.getRoll(partialTick),
               turretWorldYaw,
               turretPitch,
               turretYawFromRenderedHull,
               Mth.clamp(-turretPitch, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()),
               stationYawRelativeToTurret,
               localStation
                  ? stationWorldYaw
                  : (
                     coherentStation
                        ? stationYawRelativeToTurret
                        : Mth.wrapDegrees(renderedHullYawDegrees - vehicle.getGunYRot(partialTick) - turretYawFromRenderedHull)
                  ),
               stationPitch,
               stationPitch * (float) (Math.PI / 180.0),
               ags30PitchDegrees,
               Mth.lerp(partialTick, (float)vehicle.getRecoilShakeO(), (float)vehicle.getRecoilShake()),
               vehicle.getCannonRecoilTime(),
               vehicle.getCannonRecoilForce(),
               aimPresentationValid,
               stationPresentationValid,
               vehicle.isWreck() && vehicle.hasTurret() && vehicle.getSympatheticDetonated()
            );
         }
      }

      @JvmStatic
      @NotNull
      public final VehicleRenderPartSnapshot capture(@NotNull VehicleEntity vehicle, float partialTick) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         return this.capture(vehicle, vehicle.getYaw(partialTick), partialTick);
      }

      private final void recordRendererAimTrace(
         VehicleEntity vehicle,
         VehicleAimChannel channel,
         VehicleAimPresentationFrame frame,
         float consumedYaw,
         float consumedPitch,
         boolean heldFallback,
         int epoch,
         float partialTick
      ) {
         if (NetworkTelemetry.INSTANCE.isAimPresentationTraceEnabled()) {
            VehicleAimPresentationSample aim;
            boolean continuity;
            String reason;
            long var71;
            NetworkTelemetry var10000;
            String var10001;
            int var10002;
            int var10003;
            int var10004;
            int var10005;
            int var10006;
            int var10007;
            int var10008;
            int var10009;
            label198: {
               aim = frame != null ? frame.getAim() : null;
               continuity = frame != null ? frame.getContinuityReprojected() : false;
               reason = frame != null && continuity
                  ? "CONTINUITY"
                  : (
                     frame == null || (aim != null ? !aim.getTailHeld() : true) && (aim != null ? !aim.getContextRebound() : true)
                        ? (frame != null ? "FRAME" : (heldFallback ? "HELD_RENDER" : "NEUTRAL_RENDER"))
                        : "HELD_FRAME"
                  );
               var10000 = NetworkTelemetry.INSTANCE;
               var10001 = "RENDERED";
               var10002 = vehicle.getId();
               var10003 = vehicle.tickCount;
               var10004 = Float.floatToRawIntBits(RangesKt.coerceIn(partialTick, 0.0F, 1.0F));
               var10005 = channel.ordinal();
               var10006 = aim != null ? aim.getSeatIndex() : -1;
               var10007 = aim != null ? aim.getSelectedWeaponIndex() : -1;
               var10008 = aim != null ? aim.getUpperSequence() : -1;
               var10009 = aim != null ? aim.getUpperSequence() : -1;
               if (aim != null) {
                  Double var13 = aim.getSourceServerTick();
                  double it = var13.doubleValue();
                  int var28 = var10009;
                  int var27 = var10008;
                  int var26 = var10007;
                  int var25 = var10006;
                  int var24 = var10005;
                  int var23 = var10004;
                  int var22 = var10003;
                  int var21 = var10002;
                  String var20 = "RENDERED";
                  NetworkTelemetry var19 = var10000;
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$recordRendererAimTrace$1 = 0;
                  boolean var29 = !Double.isInfinite(it) && !Double.isNaN(it);
                  var10000 = var19;
                  var10001 = var20;
                  var10002 = var21;
                  var10003 = var22;
                  var10004 = var23;
                  var10005 = var24;
                  var10006 = var25;
                  var10007 = var26;
                  var10008 = var27;
                  var10009 = var28;
                  Double var10010 = var29 ? var13 : null;
                  if ((var29 ? var13 : null) != null) {
                     var71 = (long)var10010.doubleValue();
                     break label198;
                  }
               }

               var71 = -1L;
            }

            double var72;
            label187: {
               if (aim != null) {
                  Double var57 = aim.getSourceServerTick();
                  double var58 = var57.doubleValue();
                  long var70 = var71;
                  int var69 = var10009;
                  int var68 = var10008;
                  int var67 = var10007;
                  int var66 = var10006;
                  int var65 = var10005;
                  int var64 = var10004;
                  int var63 = var10003;
                  int var62 = var10002;
                  String var61 = var10001;
                  NetworkTelemetry var60 = var10000;
                  int $i$a$-takeIf-VehicleRenderPartSnapshot$Companion$recordRendererAimTrace$2 = 0;
                  boolean var31 = !Double.isInfinite(var58) && !Double.isNaN(var58);
                  var10000 = var60;
                  var10001 = var61;
                  var10002 = var62;
                  var10003 = var63;
                  var10004 = var64;
                  var10005 = var65;
                  var10006 = var66;
                  var10007 = var67;
                  var10008 = var68;
                  var10009 = var69;
                  var71 = var70;
                  Double var10011 = var31 ? var57 : null;
                  if ((var31 ? var57 : null) != null) {
                     var72 = var10011;
                     break label187;
                  }
               }

               var72 = -1.0;
            }

            boolean var10015 = frame != null && !continuity && (aim != null ? !aim.getTailHeld() : true) && (aim != null ? !aim.getContextRebound() : true);
            boolean var10017 = (aim != null ? aim.getTailHeld() : false) || heldFallback;
            float var10018 = aim != null ? aim.getAlpha() : 1.0F;
            boolean var10019 = !Float.isInfinite(consumedYaw) && !Float.isNaN(consumedYaw) && !Float.isInfinite(consumedPitch) && !Float.isNaN(consumedPitch);
            float var10020 = aim != null ? aim.getActualYaw() : consumedYaw;
            float var34 = aim != null ? aim.getActualPitch() : consumedPitch;
            float var35 = var10020;
            boolean var36 = var10019;
            float var37 = var10018;
            boolean var38 = var10017;
            boolean var40 = var10015;
            boolean var41 = false;
            double var44 = var72;
            long var46 = var71;
            int var48 = var10009;
            int var49 = var10008;
            int var50 = var10007;
            int var51 = var10006;
            int var52 = var10005;
            int var53 = var10004;
            int var54 = var10003;
            int var55 = var10002;
            String var56 = var10001;
            var10000.recordAimPresentationTrace(
               new AimPresentationTraceSample(
                  var56,
                  var55,
                  var54,
                  var53,
                  var52,
                  var51,
                  var50,
                  var49,
                  var48,
                  var46,
                  var44,
                  epoch,
                  reason,
                  var41,
                  var40,
                  continuity,
                  var38,
                  var37,
                  var36,
                  var35,
                  var34,
                  consumedYaw,
                  consumedPitch
               )
            );
         }
      }

      @NotNull
      public final KSerializer<VehicleRenderPartSnapshot> serializer() {
         return (KSerializer<VehicleRenderPartSnapshot>)VehicleRenderPartSnapshot.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            private static final class HeldStationPose {
         private final int epoch;
         private final int seat;
         private final int weapon;
         private final float yaw;
         private final float pitch;
         private final long capturedGameTime;

         public HeldStationPose(int epoch, int seat, int weapon, float yaw, float pitch, long capturedGameTime) {
            this.epoch = epoch;
            this.seat = seat;
            this.weapon = weapon;
            this.yaw = yaw;
            this.pitch = pitch;
            this.capturedGameTime = capturedGameTime;
         }

         public final int getEpoch() {
            return this.epoch;
         }

         public final int getSeat() {
            return this.seat;
         }

         public final int getWeapon() {
            return this.weapon;
         }

         public final float getYaw() {
            return this.yaw;
         }

         public final float getPitch() {
            return this.pitch;
         }

         public final long getCapturedGameTime() {
            return this.capturedGameTime;
         }

         public final int component1() {
            return this.epoch;
         }

         public final int component2() {
            return this.seat;
         }

         public final int component3() {
            return this.weapon;
         }

         public final float component4() {
            return this.yaw;
         }

         public final float component5() {
            return this.pitch;
         }

         public final long component6() {
            return this.capturedGameTime;
         }

         @NotNull
         public final VehicleRenderPartSnapshot.Companion.HeldStationPose copy(int epoch, int seat, int weapon, float yaw, float pitch, long capturedGameTime) {
            return new VehicleRenderPartSnapshot.Companion.HeldStationPose(epoch, seat, weapon, yaw, pitch, capturedGameTime);
         }

         // $VF: synthetic method
         public static VehicleRenderPartSnapshot.Companion.HeldStationPose copy$default(
            VehicleRenderPartSnapshot.Companion.HeldStationPose var0, int var1, int var2, int var3, float var4, float var5, long var6, int var8, Object var9
         ) {
            if ((var8 & 1) != 0) {
               var1 = var0.epoch;
            }

            if ((var8 & 2) != 0) {
               var2 = var0.seat;
            }

            if ((var8 & 4) != 0) {
               var3 = var0.weapon;
            }

            if ((var8 & 8) != 0) {
               var4 = var0.yaw;
            }

            if ((var8 & 16) != 0) {
               var5 = var0.pitch;
            }

            if ((var8 & 32) != 0) {
               var6 = var0.capturedGameTime;
            }

            return var0.copy(var1, var2, var3, var4, var5, var6);
         }

         @NotNull
         @Override
         public String toString() {
            return "HeldStationPose(epoch="
               + this.epoch
               + ", seat="
               + this.seat
               + ", weapon="
               + this.weapon
               + ", yaw="
               + this.yaw
               + ", pitch="
               + this.pitch
               + ", capturedGameTime="
               + this.capturedGameTime
               + ")";
         }

         @Override
         public int hashCode() {
            int result = Integer.hashCode(this.epoch);
            result = result * 31 + Integer.hashCode(this.seat);
            result = result * 31 + Integer.hashCode(this.weapon);
            result = result * 31 + Float.hashCode(this.yaw);
            result = result * 31 + Float.hashCode(this.pitch);
            return result * 31 + Long.hashCode(this.capturedGameTime);
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof VehicleRenderPartSnapshot.Companion.HeldStationPose var2)) {
               return false;
            } else if (this.epoch != var2.epoch) {
               return false;
            } else if (this.seat != var2.seat) {
               return false;
            } else if (this.weapon != var2.weapon) {
               return false;
            } else if (Float.compare(this.yaw, var2.yaw) != 0) {
               return false;
            } else {
               return Float.compare(this.pitch, var2.pitch) != 0 ? false : this.capturedGameTime == var2.capturedGameTime;
            }
         }
      }

            private static final class HeldTurretPose {
         private final int epoch;
         private final int seat;
         private final int weapon;
         private final float yaw;
         private final float pitch;
         private final long capturedGameTime;

         public HeldTurretPose(int epoch, int seat, int weapon, float yaw, float pitch, long capturedGameTime) {
            this.epoch = epoch;
            this.seat = seat;
            this.weapon = weapon;
            this.yaw = yaw;
            this.pitch = pitch;
            this.capturedGameTime = capturedGameTime;
         }

         public final int getEpoch() {
            return this.epoch;
         }

         public final int getSeat() {
            return this.seat;
         }

         public final int getWeapon() {
            return this.weapon;
         }

         public final float getYaw() {
            return this.yaw;
         }

         public final float getPitch() {
            return this.pitch;
         }

         public final long getCapturedGameTime() {
            return this.capturedGameTime;
         }

         public final int component1() {
            return this.epoch;
         }

         public final int component2() {
            return this.seat;
         }

         public final int component3() {
            return this.weapon;
         }

         public final float component4() {
            return this.yaw;
         }

         public final float component5() {
            return this.pitch;
         }

         public final long component6() {
            return this.capturedGameTime;
         }

         @NotNull
         public final VehicleRenderPartSnapshot.Companion.HeldTurretPose copy(int epoch, int seat, int weapon, float yaw, float pitch, long capturedGameTime) {
            return new VehicleRenderPartSnapshot.Companion.HeldTurretPose(epoch, seat, weapon, yaw, pitch, capturedGameTime);
         }

         // $VF: synthetic method
         public static VehicleRenderPartSnapshot.Companion.HeldTurretPose copy$default(
            VehicleRenderPartSnapshot.Companion.HeldTurretPose var0, int var1, int var2, int var3, float var4, float var5, long var6, int var8, Object var9
         ) {
            if ((var8 & 1) != 0) {
               var1 = var0.epoch;
            }

            if ((var8 & 2) != 0) {
               var2 = var0.seat;
            }

            if ((var8 & 4) != 0) {
               var3 = var0.weapon;
            }

            if ((var8 & 8) != 0) {
               var4 = var0.yaw;
            }

            if ((var8 & 16) != 0) {
               var5 = var0.pitch;
            }

            if ((var8 & 32) != 0) {
               var6 = var0.capturedGameTime;
            }

            return var0.copy(var1, var2, var3, var4, var5, var6);
         }

         @NotNull
         @Override
         public String toString() {
            return "HeldTurretPose(epoch="
               + this.epoch
               + ", seat="
               + this.seat
               + ", weapon="
               + this.weapon
               + ", yaw="
               + this.yaw
               + ", pitch="
               + this.pitch
               + ", capturedGameTime="
               + this.capturedGameTime
               + ")";
         }

         @Override
         public int hashCode() {
            int result = Integer.hashCode(this.epoch);
            result = result * 31 + Integer.hashCode(this.seat);
            result = result * 31 + Integer.hashCode(this.weapon);
            result = result * 31 + Float.hashCode(this.yaw);
            result = result * 31 + Float.hashCode(this.pitch);
            return result * 31 + Long.hashCode(this.capturedGameTime);
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof VehicleRenderPartSnapshot.Companion.HeldTurretPose var2)) {
               return false;
            } else if (this.epoch != var2.epoch) {
               return false;
            } else if (this.seat != var2.seat) {
               return false;
            } else if (this.weapon != var2.weapon) {
               return false;
            } else if (Float.compare(this.yaw, var2.yaw) != 0) {
               return false;
            } else {
               return Float.compare(this.pitch, var2.pitch) != 0 ? false : this.capturedGameTime == var2.capturedGameTime;
            }
         }
      }
   }
}
