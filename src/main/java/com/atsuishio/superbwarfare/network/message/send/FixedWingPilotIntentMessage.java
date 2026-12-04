package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.network.FixedWingPilotIntentTransport;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import java.util.UUID;
import java.util.function.Supplier;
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
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FixedWingPilotIntentMessage extends ServerPacketPayload {
   @NotNull
   public static final FixedWingPilotIntentMessage.Companion Companion = new FixedWingPilotIntentMessage.Companion(null);
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final ResourceLocation dimension;
   private final long controlEpoch;
   private final long sequence;
   private final double worldX;
   private final double worldY;
   private final double worldZ;
   private final byte manualMask;
   private final boolean centerAim;
   @Nullable
   private final Float screenRollInput;
   private final boolean firstPerson;
   private final boolean inversionRequested;

   @JvmOverloads
   public FixedWingPilotIntentMessage(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.controlEpoch = controlEpoch;
      this.sequence = sequence;
      this.worldX = worldX;
      this.worldY = worldY;
      this.worldZ = worldZ;
      this.manualMask = manualMask;
      this.centerAim = centerAim;
      this.screenRollInput = screenRollInput;
      this.firstPerson = firstPerson;
      this.inversionRequested = inversionRequested;
   }

   // $VF: synthetic method
   public FixedWingPilotIntentMessage(
      int var1,
      UUID var2,
      ResourceLocation var3,
      long var4,
      long var6,
      double var8,
      double var10,
      double var12,
      byte var14,
      boolean var15,
      Float var16,
      boolean var17,
      boolean var18,
      int var19,
      DefaultConstructorMarker var20
   ) {
      if ((var19 & 1024) != 0) {
         var16 = null;
      }

      if ((var19 & 2048) != 0) {
         var17 = false;
      }

      if ((var19 & 4096) != 0) {
         var18 = false;
      }

      this(var1, var2, var3, var4, var6, var8, var10, var12, var14, var15, var16, var17, var18);
   }

   public final int getVehicleId() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID getVehicleUuid() {
      return this.vehicleUuid;
   }

   @NotNull
   public final ResourceLocation getDimension() {
      return this.dimension;
   }

   public final long getControlEpoch() {
      return this.controlEpoch;
   }

   public final long getSequence() {
      return this.sequence;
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

   public final boolean getCenterAim() {
      return this.centerAim;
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

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FixedWingPilotIntentTransport.admit(this.sender($this$handler), this);
   }

   public final int component1() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID component2() {
      return this.vehicleUuid;
   }

   @NotNull
   public final ResourceLocation component3() {
      return this.dimension;
   }

   public final long component4() {
      return this.controlEpoch;
   }

   public final long component5() {
      return this.sequence;
   }

   public final double component6() {
      return this.worldX;
   }

   public final double component7() {
      return this.worldY;
   }

   public final double component8() {
      return this.worldZ;
   }

   public final byte component9() {
      return this.manualMask;
   }

   public final boolean component10() {
      return this.centerAim;
   }

   @Nullable
   public final Float component11() {
      return this.screenRollInput;
   }

   public final boolean component12() {
      return this.firstPerson;
   }

   public final boolean component13() {
      return this.inversionRequested;
   }

   @NotNull
   public final FixedWingPilotIntentMessage copy(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      return new FixedWingPilotIntentMessage(
         vehicleId,
         vehicleUuid,
         dimension,
         controlEpoch,
         sequence,
         worldX,
         worldY,
         worldZ,
         manualMask,
         centerAim,
         screenRollInput,
         firstPerson,
         inversionRequested
      );
   }

   // $VF: synthetic method
   public static FixedWingPilotIntentMessage copy$default(
      FixedWingPilotIntentMessage var0,
      int var1,
      UUID var2,
      ResourceLocation var3,
      long var4,
      long var6,
      double var8,
      double var10,
      double var12,
      byte var14,
      boolean var15,
      Float var16,
      boolean var17,
      boolean var18,
      int var19,
      Object var20
   ) {
      if ((var19 & 1) != 0) {
         var1 = var0.vehicleId;
      }

      if ((var19 & 2) != 0) {
         var2 = var0.vehicleUuid;
      }

      if ((var19 & 4) != 0) {
         var3 = var0.dimension;
      }

      if ((var19 & 8) != 0) {
         var4 = var0.controlEpoch;
      }

      if ((var19 & 16) != 0) {
         var6 = var0.sequence;
      }

      if ((var19 & 32) != 0) {
         var8 = var0.worldX;
      }

      if ((var19 & 64) != 0) {
         var10 = var0.worldY;
      }

      if ((var19 & 128) != 0) {
         var12 = var0.worldZ;
      }

      if ((var19 & 256) != 0) {
         var14 = var0.manualMask;
      }

      if ((var19 & 512) != 0) {
         var15 = var0.centerAim;
      }

      if ((var19 & 1024) != 0) {
         var16 = var0.screenRollInput;
      }

      if ((var19 & 2048) != 0) {
         var17 = var0.firstPerson;
      }

      if ((var19 & 4096) != 0) {
         var18 = var0.inversionRequested;
      }

      return var0.copy(var1, var2, var3, var4, var6, var8, var10, var12, var14, var15, var16, var17, var18);
   }

   @NotNull
   @Override
   public String toString() {
      return "FixedWingPilotIntentMessage(vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", dimension="
         + this.dimension
         + ", controlEpoch="
         + this.controlEpoch
         + ", sequence="
         + this.sequence
         + ", worldX="
         + this.worldX
         + ", worldY="
         + this.worldY
         + ", worldZ="
         + this.worldZ
         + ", manualMask="
         + this.manualMask
         + ", centerAim="
         + this.centerAim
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
      int result = Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Long.hashCode(this.controlEpoch);
      result = result * 31 + Long.hashCode(this.sequence);
      result = result * 31 + Double.hashCode(this.worldX);
      result = result * 31 + Double.hashCode(this.worldY);
      result = result * 31 + Double.hashCode(this.worldZ);
      result = result * 31 + Byte.hashCode(this.manualMask);
      result = result * 31 + Boolean.hashCode(this.centerAim);
      result = result * 31 + (this.screenRollInput == null ? 0 : this.screenRollInput.hashCode());
      result = result * 31 + Boolean.hashCode(this.firstPerson);
      return result * 31 + Boolean.hashCode(this.inversionRequested);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FixedWingPilotIntentMessage var2)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.controlEpoch != var2.controlEpoch) {
         return false;
      } else if (this.sequence != var2.sequence) {
         return false;
      } else if (Double.compare(this.worldX, var2.worldX) != 0) {
         return false;
      } else if (Double.compare(this.worldY, var2.worldY) != 0) {
         return false;
      } else if (Double.compare(this.worldZ, var2.worldZ) != 0) {
         return false;
      } else if (this.manualMask != var2.manualMask) {
         return false;
      } else if (this.centerAim != var2.centerAim) {
         return false;
      } else if (!Intrinsics.areEqual(this.screenRollInput, var2.screenRollInput)) {
         return false;
      } else {
         return this.firstPerson != var2.firstPerson ? false : this.inversionRequested == var2.inversionRequested;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FixedWingPilotIntentMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.vehicleId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicleUuid);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeLongElement(serialDesc, 3, self.controlEpoch);
      output.encodeLongElement(serialDesc, 4, self.sequence);
      output.encodeDoubleElement(serialDesc, 5, self.worldX);
      output.encodeDoubleElement(serialDesc, 6, self.worldY);
      output.encodeDoubleElement(serialDesc, 7, self.worldZ);
      output.encodeByteElement(serialDesc, 8, self.manualMask);
      output.encodeBooleanElement(serialDesc, 9, self.centerAim);
      if (output.shouldEncodeElementDefault(serialDesc, 10) ? true : self.screenRollInput != null) {
         output.encodeNullableSerializableElement(serialDesc, 10, (SerializationStrategy)FloatSerializer.INSTANCE, self.screenRollInput);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 11) ? true : self.firstPerson) {
         output.encodeBooleanElement(serialDesc, 11, self.firstPerson);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 12) ? true : self.inversionRequested) {
         output.encodeBooleanElement(serialDesc, 12, self.inversionRequested);
      }
   }

   // $VF: synthetic method
   public FixedWingPilotIntentMessage(
      int seen0,
      int vehicleId,
      UUID vehicleUuid,
      ResourceLocation dimension,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      boolean centerAim,
      Float screenRollInput,
      boolean firstPerson,
      boolean inversionRequested,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (1023 != (1023 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1023, FixedWingPilotIntentMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.controlEpoch = controlEpoch;
      this.sequence = sequence;
      this.worldX = worldX;
      this.worldY = worldY;
      this.worldZ = worldZ;
      this.manualMask = manualMask;
      this.centerAim = centerAim;
      if ((seen0 & 1024) == 0) {
         this.screenRollInput = null;
      } else {
         this.screenRollInput = screenRollInput;
      }

      if ((seen0 & 2048) == 0) {
         this.firstPerson = false;
      } else {
         this.firstPerson = firstPerson;
      }

      if ((seen0 & 4096) == 0) {
         this.inversionRequested = false;
      } else {
         this.inversionRequested = inversionRequested;
      }
   }

   @JvmOverloads
   public FixedWingPilotIntentMessage(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput,
      boolean firstPerson
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      this(
         vehicleId,
         vehicleUuid,
         dimension,
         controlEpoch,
         sequence,
         worldX,
         worldY,
         worldZ,
         manualMask,
         centerAim,
         screenRollInput,
         firstPerson,
         false,
         4096,
         null
      );
   }

   @JvmOverloads
   public FixedWingPilotIntentMessage(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      boolean centerAim,
      @Nullable Float screenRollInput
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      this(vehicleId, vehicleUuid, dimension, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, screenRollInput, false, false, 6144, null);
   }

   @JvmOverloads
   public FixedWingPilotIntentMessage(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      long controlEpoch,
      long sequence,
      double worldX,
      double worldY,
      double worldZ,
      byte manualMask,
      boolean centerAim
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      this(vehicleId, vehicleUuid, dimension, controlEpoch, sequence, worldX, worldY, worldZ, manualMask, centerAim, null, false, false, 7168, null);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FixedWingPilotIntentMessage> {
      @NotNull
      public static final FixedWingPilotIntentMessage.$serializer INSTANCE = new FixedWingPilotIntentMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FixedWingPilotIntentMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FixedWingPilotIntentMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FixedWingPilotIntentMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         UUID var7 = null;
         ResourceLocation var8 = null;
         long var9 = 0L;
         long var11 = 0L;
         double var13 = 0.0;
         double var15 = 0.0;
         double var17 = 0.0;
         byte var19 = 0;
         boolean var20 = false;
         Float var21 = null;
         boolean var22 = false;
         boolean var23 = false;
         CompositeDecoder var24 = decoder.beginStructure(var2);
         if (var24.decodeSequentially()) {
            var6 = var24.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var24.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var24.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = var24.decodeLongElement(var2, 3);
            var5 |= 8;
            var11 = var24.decodeLongElement(var2, 4);
            var5 |= 16;
            var13 = var24.decodeDoubleElement(var2, 5);
            var5 |= 32;
            var15 = var24.decodeDoubleElement(var2, 6);
            var5 |= 64;
            var17 = var24.decodeDoubleElement(var2, 7);
            var5 |= 128;
            var19 = var24.decodeByteElement(var2, 8);
            var5 |= 256;
            var20 = var24.decodeBooleanElement(var2, 9);
            var5 |= 512;
            var21 = (Float)var24.decodeNullableSerializableElement(var2, 10, (DeserializationStrategy)FloatSerializer.INSTANCE, var21);
            var5 |= 1024;
            var22 = var24.decodeBooleanElement(var2, 11);
            var5 |= 2048;
            var23 = var24.decodeBooleanElement(var2, 12);
            var5 |= 4096;
         } else {
            while (var3) {
               int var4 = var24.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var24.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var24.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var24.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var24.decodeLongElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var11 = var24.decodeLongElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var13 = var24.decodeDoubleElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var15 = var24.decodeDoubleElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var17 = var24.decodeDoubleElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var19 = var24.decodeByteElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var20 = var24.decodeBooleanElement(var2, 9);
                     var5 |= 512;
                     break;
                  case 10:
                     var21 = (Float)var24.decodeNullableSerializableElement(var2, 10, (DeserializationStrategy)FloatSerializer.INSTANCE, var21);
                     var5 |= 1024;
                     break;
                  case 11:
                     var22 = var24.decodeBooleanElement(var2, 11);
                     var5 |= 2048;
                     break;
                  case 12:
                     var23 = var24.decodeBooleanElement(var2, 12);
                     var5 |= 4096;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var24.endStructure(var2);
         return new FixedWingPilotIntentMessage(var5, var6, var7, var8, var9, var11, var13, var15, var17, var19, var20, var21, var22, var23, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            UUIDSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            ByteSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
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
         this.serialize(encoder, (FixedWingPilotIntentMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.FixedWingPilotIntentMessage", INSTANCE, 13
         );
         var0.addElement("vehicleId", false);
         var0.addElement("vehicleUuid", false);
         var0.addElement("dimension", false);
         var0.addElement("controlEpoch", false);
         var0.addElement("sequence", false);
         var0.addElement("worldX", false);
         var0.addElement("worldY", false);
         var0.addElement("worldZ", false);
         var0.addElement("manualMask", false);
         var0.addElement("centerAim", false);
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
      public final KSerializer<FixedWingPilotIntentMessage> serializer() {
         return (KSerializer<FixedWingPilotIntentMessage>)FixedWingPilotIntentMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
