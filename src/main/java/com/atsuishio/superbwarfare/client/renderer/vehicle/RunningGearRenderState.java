package com.atsuishio.superbwarfare.client.renderer.vehicle;

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleCopies;
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehiclePresentation;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class RunningGearRenderState {
   @NotNull
   public static final RunningGearRenderState.Companion Companion = new RunningGearRenderState.Companion(null);
   private final float leftWheelRotation;
   private final float rightWheelRotation;
   private final float leftTrackPhase;
   private final float rightTrackPhase;
   private final float rudderRotation;
   private final int trackAnimationLength;

   public RunningGearRenderState(
      float leftWheelRotation, float rightWheelRotation, float leftTrackPhase, float rightTrackPhase, float rudderRotation, int trackAnimationLength
   ) {
      this.leftWheelRotation = leftWheelRotation;
      this.rightWheelRotation = rightWheelRotation;
      this.leftTrackPhase = leftTrackPhase;
      this.rightTrackPhase = rightTrackPhase;
      this.rudderRotation = rudderRotation;
      this.trackAnimationLength = trackAnimationLength;
   }

   public final float getLeftWheelRotation() {
      return this.leftWheelRotation;
   }

   public final float getRightWheelRotation() {
      return this.rightWheelRotation;
   }

   public final float getLeftTrackPhase() {
      return this.leftTrackPhase;
   }

   public final float getRightTrackPhase() {
      return this.rightTrackPhase;
   }

   public final float getRudderRotation() {
      return this.rudderRotation;
   }

   public final int getTrackAnimationLength() {
      return this.trackAnimationLength;
   }

   public final float component1() {
      return this.leftWheelRotation;
   }

   public final float component2() {
      return this.rightWheelRotation;
   }

   public final float component3() {
      return this.leftTrackPhase;
   }

   public final float component4() {
      return this.rightTrackPhase;
   }

   public final float component5() {
      return this.rudderRotation;
   }

   public final int component6() {
      return this.trackAnimationLength;
   }

   @NotNull
   public final RunningGearRenderState copy(
      float leftWheelRotation, float rightWheelRotation, float leftTrackPhase, float rightTrackPhase, float rudderRotation, int trackAnimationLength
   ) {
      return new RunningGearRenderState(leftWheelRotation, rightWheelRotation, leftTrackPhase, rightTrackPhase, rudderRotation, trackAnimationLength);
   }

   // $VF: synthetic method
   public static RunningGearRenderState copy$default(
      RunningGearRenderState var0, float var1, float var2, float var3, float var4, float var5, int var6, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.leftWheelRotation;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.rightWheelRotation;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.leftTrackPhase;
      }

      if ((var7 & 8) != 0) {
         var4 = var0.rightTrackPhase;
      }

      if ((var7 & 16) != 0) {
         var5 = var0.rudderRotation;
      }

      if ((var7 & 32) != 0) {
         var6 = var0.trackAnimationLength;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "RunningGearRenderState(leftWheelRotation="
         + this.leftWheelRotation
         + ", rightWheelRotation="
         + this.rightWheelRotation
         + ", leftTrackPhase="
         + this.leftTrackPhase
         + ", rightTrackPhase="
         + this.rightTrackPhase
         + ", rudderRotation="
         + this.rudderRotation
         + ", trackAnimationLength="
         + this.trackAnimationLength
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Float.hashCode(this.leftWheelRotation);
      result = result * 31 + Float.hashCode(this.rightWheelRotation);
      result = result * 31 + Float.hashCode(this.leftTrackPhase);
      result = result * 31 + Float.hashCode(this.rightTrackPhase);
      result = result * 31 + Float.hashCode(this.rudderRotation);
      return result * 31 + Integer.hashCode(this.trackAnimationLength);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RunningGearRenderState var2)) {
         return false;
      } else if (Float.compare(this.leftWheelRotation, var2.leftWheelRotation) != 0) {
         return false;
      } else if (Float.compare(this.rightWheelRotation, var2.rightWheelRotation) != 0) {
         return false;
      } else if (Float.compare(this.leftTrackPhase, var2.leftTrackPhase) != 0) {
         return false;
      } else if (Float.compare(this.rightTrackPhase, var2.rightTrackPhase) != 0) {
         return false;
      } else {
         return Float.compare(this.rudderRotation, var2.rudderRotation) != 0 ? false : this.trackAnimationLength == var2.trackAnimationLength;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(RunningGearRenderState self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeFloatElement(serialDesc, 0, self.leftWheelRotation);
      output.encodeFloatElement(serialDesc, 1, self.rightWheelRotation);
      output.encodeFloatElement(serialDesc, 2, self.leftTrackPhase);
      output.encodeFloatElement(serialDesc, 3, self.rightTrackPhase);
      output.encodeFloatElement(serialDesc, 4, self.rudderRotation);
      output.encodeIntElement(serialDesc, 5, self.trackAnimationLength);
   }

   // $VF: synthetic method
   public RunningGearRenderState(
      int seen0,
      float leftWheelRotation,
      float rightWheelRotation,
      float leftTrackPhase,
      float rightTrackPhase,
      float rudderRotation,
      int trackAnimationLength,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, RunningGearRenderState.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.leftWheelRotation = leftWheelRotation;
      this.rightWheelRotation = rightWheelRotation;
      this.leftTrackPhase = leftTrackPhase;
      this.rightTrackPhase = rightTrackPhase;
      this.rudderRotation = rudderRotation;
      this.trackAnimationLength = trackAnimationLength;
   }

   @JvmStatic
   @NotNull
   public static final RunningGearRenderState capture(@NotNull VehicleEntity vehicle, float partialTick) {
      return Companion.capture(vehicle, partialTick);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<RunningGearRenderState> {
      @NotNull
      public static final RunningGearRenderState.$serializer INSTANCE = new RunningGearRenderState.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull RunningGearRenderState value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         RunningGearRenderState.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final RunningGearRenderState deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         float var6 = 0.0F;
         float var7 = 0.0F;
         float var8 = 0.0F;
         float var9 = 0.0F;
         float var10 = 0.0F;
         int var11 = 0;
         CompositeDecoder var12 = decoder.beginStructure(var2);
         if (var12.decodeSequentially()) {
            var6 = var12.decodeFloatElement(var2, 0);
            var5 |= 1;
            var7 = var12.decodeFloatElement(var2, 1);
            var5 |= 2;
            var8 = var12.decodeFloatElement(var2, 2);
            var5 |= 4;
            var9 = var12.decodeFloatElement(var2, 3);
            var5 |= 8;
            var10 = var12.decodeFloatElement(var2, 4);
            var5 |= 16;
            var11 = var12.decodeIntElement(var2, 5);
            var5 |= 32;
         } else {
            while (var3) {
               int var4 = var12.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var12.decodeFloatElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var12.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var12.decodeFloatElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var12.decodeFloatElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var12.decodeFloatElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var12.decodeIntElement(var2, 5);
                     var5 |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var12.endStructure(var2);
         return new RunningGearRenderState(var5, var6, var7, var8, var9, var10, var11, null);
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
            IntSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (RunningGearRenderState)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearRenderState", INSTANCE, 6
         );
         var0.addElement("leftWheelRotation", false);
         var0.addElement("rightWheelRotation", false);
         var0.addElement("leftTrackPhase", false);
         var0.addElement("rightTrackPhase", false);
         var0.addElement("rudderRotation", false);
         var0.addElement("trackAnimationLength", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final RunningGearRenderState capture(@NotNull VehicleEntity vehicle, float partialTick) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         FarVehiclePresentation var10000 = FarVehicleCopies.frame(vehicle);
         if (var10000 != null) {
            FarVehiclePresentation it = var10000;
            int $i$a$-let-RunningGearRenderState$Companion$capture$1 = 0;
            return it.getSnapshot().getRunningGear();
         } else {
            return new RunningGearRenderState(
               Mth.lerp(partialTick, vehicle.getLeftWheelRotO(), vehicle.getLeftWheelRot()),
               Mth.lerp(partialTick, vehicle.getRightWheelRotO(), vehicle.getRightWheelRot()),
               Mth.lerp(partialTick, vehicle.getLeftTrackO(), vehicle.getLeftTrack()),
               Mth.lerp(partialTick, vehicle.getRightTrackO(), vehicle.getRightTrack()),
               Mth.lerp(partialTick, vehicle.getRudderRotO(), vehicle.getRudderRot()),
               vehicle.getTrackAnimationLength()
            );
         }
      }

      @NotNull
      public final KSerializer<RunningGearRenderState> serializer() {
         return (KSerializer<RunningGearRenderState>)RunningGearRenderState.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
