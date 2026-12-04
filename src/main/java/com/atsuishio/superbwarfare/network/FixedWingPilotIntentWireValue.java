package com.atsuishio.superbwarfare.network;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingPilotIntent;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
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
import kotlinx.serialization.internal.ByteSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FixedWingPilotIntentWireValue {
   @NotNull
   public static final FixedWingPilotIntentWireValue.Companion Companion = new FixedWingPilotIntentWireValue.Companion(null);
   private final long acceptedSequence;
   private final double worldX;
   private final double worldY;
   private final double worldZ;
   private final byte manualMask;
   @Nullable
   private final Float screenRollInput;
   private final boolean firstPerson;
   private final boolean inversionRequested;

   @JvmOverloads
   public FixedWingPilotIntentWireValue(
      long acceptedSequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      @Nullable Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested
   ) {
      this.acceptedSequence = acceptedSequence;
      this.worldX = worldX;
      this.worldY = worldY;
      this.worldZ = worldZ;
      this.manualMask = manualMask;
      this.screenRollInput = screenRollInput;
      this.firstPerson = firstPerson;
      this.inversionRequested = inversionRequested;
   }

   // $VF: synthetic method
   public FixedWingPilotIntentWireValue(
      long var1, double var3, double var5, double var7, byte var9, Float var10, boolean var11, boolean var12, int var13, DefaultConstructorMarker var14
   ) {
      if ((var13 & 32) != 0) {
         var10 = null;
      }

      if ((var13 & 64) != 0) {
         var11 = false;
      }

      if ((var13 & 128) != 0) {
         var12 = false;
      }

      this(var1, var3, var5, var7, var9, var10, var11, var12);
   }

   public final long getAcceptedSequence() {
      return this.acceptedSequence;
   }

   public final double getWorldX() {
      return this.worldX;
   }

   public final double getWorldY() {
      return this.worldY;
   }

   public final double getWorldZ() {
      return this.worldZ;
   }

   public final byte getManualMask() {
      return this.manualMask;
   }

   @Nullable
   public final Float getScreenRollInput() {
      return this.screenRollInput;
   }

   public final boolean getFirstPerson() {
      return this.firstPerson;
   }

   public final boolean getInversionRequested() {
      return this.inversionRequested;
   }

   @Nullable
   public final FixedWingPilotIntent intent() {
      return FixedWingPilotIntent.Companion
         .normalized(this.worldX, this.worldY, this.worldZ, this.manualMask, this.screenRollInput, this.firstPerson, this.inversionRequested);
   }

   public final long component1() {
      return this.acceptedSequence;
   }

   public final double component2() {
      return this.worldX;
   }

   public final double component3() {
      return this.worldY;
   }

   public final double component4() {
      return this.worldZ;
   }

   public final byte component5() {
      return this.manualMask;
   }

   @Nullable
   public final Float component6() {
      return this.screenRollInput;
   }

   public final boolean component7() {
      return this.firstPerson;
   }

   public final boolean component8() {
      return this.inversionRequested;
   }

   @NotNull
   public final FixedWingPilotIntentWireValue copy(
      long acceptedSequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      @Nullable Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested
   ) {
      return new FixedWingPilotIntentWireValue(acceptedSequence, worldX, worldY, worldZ, manualMask, screenRollInput, firstPerson, inversionRequested);
   }

   // $VF: synthetic method
   public static FixedWingPilotIntentWireValue copy$default(
      FixedWingPilotIntentWireValue var0,
      long var1,
      double var3,
      double var5,
      double var7,
      byte var9,
      Float var10,
      boolean var11,
      boolean var12,
      int var13,
      Object var14
   ) {
      if ((var13 & 1) != 0) {
         var1 = var0.acceptedSequence;
      }

      if ((var13 & 2) != 0) {
         var3 = var0.worldX;
      }

      if ((var13 & 4) != 0) {
         var5 = var0.worldY;
      }

      if ((var13 & 8) != 0) {
         var7 = var0.worldZ;
      }

      if ((var13 & 16) != 0) {
         var9 = var0.manualMask;
      }

      if ((var13 & 32) != 0) {
         var10 = var0.screenRollInput;
      }

      if ((var13 & 64) != 0) {
         var11 = var0.firstPerson;
      }

      if ((var13 & 128) != 0) {
         var12 = var0.inversionRequested;
      }

      return var0.copy(var1, var3, var5, var7, var9, var10, var11, var12);
   }

   @NotNull
   @Override
   public String toString() {
      return "FixedWingPilotIntentWireValue(acceptedSequence="
         + this.acceptedSequence
         + ", worldX="
         + this.worldX
         + ", worldY="
         + this.worldY
         + ", worldZ="
         + this.worldZ
         + ", manualMask="
         + this.manualMask
         + ", screenRollInput="
         + this.screenRollInput
         + ", firstPerson="
         + this.firstPerson
         + ", inversionRequested="
         + this.inversionRequested
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Long.hashCode(this.acceptedSequence);
      result = result * 31 + Double.hashCode(this.worldX);
      result = result * 31 + Double.hashCode(this.worldY);
      result = result * 31 + Double.hashCode(this.worldZ);
      result = result * 31 + Byte.hashCode(this.manualMask);
      result = result * 31 + (this.screenRollInput == null ? 0 : this.screenRollInput.hashCode());
      result = result * 31 + Boolean.hashCode(this.firstPerson);
      return result * 31 + Boolean.hashCode(this.inversionRequested);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FixedWingPilotIntentWireValue var2)) {
         return false;
      } else if (this.acceptedSequence != var2.acceptedSequence) {
         return false;
      } else if (Double.compare(this.worldX, var2.worldX) != 0) {
         return false;
      } else if (Double.compare(this.worldY, var2.worldY) != 0) {
         return false;
      } else if (Double.compare(this.worldZ, var2.worldZ) != 0) {
         return false;
      } else if (this.manualMask != var2.manualMask) {
         return false;
      } else if (!Intrinsics.areEqual(this.screenRollInput, var2.screenRollInput)) {
         return false;
      } else {
         return this.firstPerson != var2.firstPerson ? false : this.inversionRequested == var2.inversionRequested;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FixedWingPilotIntentWireValue self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeLongElement(serialDesc, 0, self.acceptedSequence);
      output.encodeDoubleElement(serialDesc, 1, self.worldX);
      output.encodeDoubleElement(serialDesc, 2, self.worldY);
      output.encodeDoubleElement(serialDesc, 3, self.worldZ);
      output.encodeByteElement(serialDesc, 4, self.manualMask);
      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : self.screenRollInput != null) {
         output.encodeNullableSerializableElement(serialDesc, 5, (SerializationStrategy)FloatSerializer.INSTANCE, self.screenRollInput);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : self.firstPerson) {
         output.encodeBooleanElement(serialDesc, 6, self.firstPerson);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : self.inversionRequested) {
         output.encodeBooleanElement(serialDesc, 7, self.inversionRequested);
      }
   }

   // $VF: synthetic method
   public FixedWingPilotIntentWireValue(
      int seen0,
      long acceptedSequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (31 != (31 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 31, FixedWingPilotIntentWireValue.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.acceptedSequence = acceptedSequence;
      this.worldX = worldX;
      this.worldY = worldY;
      this.worldZ = worldZ;
      this.manualMask = manualMask;
      if ((seen0 & 32) == 0) {
         this.screenRollInput = null;
      } else {
         this.screenRollInput = screenRollInput;
      }

      if ((seen0 & 64) == 0) {
         this.firstPerson = false;
      } else {
         this.firstPerson = firstPerson;
      }

      if ((seen0 & 128) == 0) {
         this.inversionRequested = false;
      } else {
         this.inversionRequested = inversionRequested;
      }
   }

   @JvmOverloads
   public FixedWingPilotIntentWireValue(
      long acceptedSequence, double worldX, double worldY, double worldZ, byte manualMask, @Nullable Float screenRollInput, boolean firstPerson
   ) {
      this(acceptedSequence, worldX, worldY, worldZ, manualMask, screenRollInput, firstPerson, false, 128, null);
   }

   @JvmOverloads
   public FixedWingPilotIntentWireValue(long acceptedSequence, double worldX, double worldY, double worldZ, byte manualMask, @Nullable Float screenRollInput) {
      this(acceptedSequence, worldX, worldY, worldZ, manualMask, screenRollInput, false, false, 192, null);
   }

   @JvmOverloads
   public FixedWingPilotIntentWireValue(long acceptedSequence, double worldX, double worldY, double worldZ, byte manualMask) {
      this(acceptedSequence, worldX, worldY, worldZ, manualMask, null, false, false, 224, null);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FixedWingPilotIntentWireValue> {
      @NotNull
      public static final FixedWingPilotIntentWireValue.$serializer INSTANCE = new FixedWingPilotIntentWireValue.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FixedWingPilotIntentWireValue value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FixedWingPilotIntentWireValue.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FixedWingPilotIntentWireValue deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         long var6 = 0L;
         double var8 = 0.0;
         double var10 = 0.0;
         double var12 = 0.0;
         byte var14 = 0;
         Float var15 = null;
         boolean var16 = false;
         boolean var17 = false;
         CompositeDecoder var18 = decoder.beginStructure(var2);
         if (var18.decodeSequentially()) {
            var6 = var18.decodeLongElement(var2, 0);
            var5 |= 1;
            var8 = var18.decodeDoubleElement(var2, 1);
            var5 |= 2;
            var10 = var18.decodeDoubleElement(var2, 2);
            var5 |= 4;
            var12 = var18.decodeDoubleElement(var2, 3);
            var5 |= 8;
            var14 = var18.decodeByteElement(var2, 4);
            var5 |= 16;
            var15 = (Float)var18.decodeNullableSerializableElement(var2, 5, (DeserializationStrategy)FloatSerializer.INSTANCE, var15);
            var5 |= 32;
            var16 = var18.decodeBooleanElement(var2, 6);
            var5 |= 64;
            var17 = var18.decodeBooleanElement(var2, 7);
            var5 |= 128;
         } else {
            while (var3) {
               int var4 = var18.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var18.decodeLongElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var8 = var18.decodeDoubleElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var10 = var18.decodeDoubleElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var12 = var18.decodeDoubleElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var14 = var18.decodeByteElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var15 = (Float)var18.decodeNullableSerializableElement(var2, 5, (DeserializationStrategy)FloatSerializer.INSTANCE, var15);
                     var5 |= 32;
                     break;
                  case 6:
                     var16 = var18.decodeBooleanElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var17 = var18.decodeBooleanElement(var2, 7);
                     var5 |= 128;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var18.endStructure(var2);
         return new FixedWingPilotIntentWireValue(var5, var6, var8, var10, var12, var14, var15, var16, var17, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            LongSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            ByteSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)FloatSerializer.INSTANCE),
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
         this.serialize(encoder, (FixedWingPilotIntentWireValue)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.FixedWingPilotIntentWireValue", INSTANCE, 8
         );
         var0.addElement("acceptedSequence", false);
         var0.addElement("worldX", false);
         var0.addElement("worldY", false);
         var0.addElement("worldZ", false);
         var0.addElement("manualMask", false);
         var0.addElement("screenRollInput", true);
         var0.addElement("firstPerson", true);
         var0.addElement("inversionRequested", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FixedWingPilotIntentWireValue> serializer() {
         return (KSerializer<FixedWingPilotIntentWireValue>)FixedWingPilotIntentWireValue.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
