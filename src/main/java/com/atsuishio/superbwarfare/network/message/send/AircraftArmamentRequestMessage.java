package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.google.gson.JsonObject;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class AircraftArmamentRequestMessage extends ServerPacketPayload {
   @NotNull
   public static final AircraftArmamentRequestMessage.Companion Companion = new AircraftArmamentRequestMessage.Companion(null);
   @NotNull
   private final UUID vehicle;
   @NotNull
   private final ResourceLocation dimension;
   private final long epoch;
   private final long sequence;
   @NotNull
   private final String operation;
   @NotNull
   private final String body;

   public AircraftArmamentRequestMessage(
      @NotNull UUID vehicle, @NotNull ResourceLocation dimension, long epoch, long sequence, @NotNull String operation, @NotNull String body
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(operation, "operation");
      Intrinsics.checkNotNullParameter(body, "body");
      super();
      this.vehicle = vehicle;
      this.dimension = dimension;
      this.epoch = epoch;
      this.sequence = sequence;
      this.operation = operation;
      this.body = body;
   }

   @NotNull
   public final UUID getVehicle() {
      return this.vehicle;
   }

   @NotNull
   public final ResourceLocation getDimension() {
      return this.dimension;
   }

   public final long getEpoch() {
      return this.epoch;
   }

   public final long getSequence() {
      return this.sequence;
   }

   @NotNull
   public final String getOperation() {
      return this.operation;
   }

   @NotNull
   public final String getBody() {
      return this.body;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.operation.length() <= 24 && this.sequence > 0L) {
         JsonObject var10000 = AircraftArmamentNetwork.INSTANCE.parseRequest(this.body);
         if (var10000 != null) {
            JsonObject json = var10000;
            AircraftArmamentManager.handle(this.sender($this$handler), this, json);
         }
      }
   }

   @NotNull
   public final UUID component1() {
      return this.vehicle;
   }

   @NotNull
   public final ResourceLocation component2() {
      return this.dimension;
   }

   public final long component3() {
      return this.epoch;
   }

   public final long component4() {
      return this.sequence;
   }

   @NotNull
   public final String component5() {
      return this.operation;
   }

   @NotNull
   public final String component6() {
      return this.body;
   }

   @NotNull
   public final AircraftArmamentRequestMessage copy(
      @NotNull UUID vehicle, @NotNull ResourceLocation dimension, long epoch, long sequence, @NotNull String operation, @NotNull String body
   ) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(operation, "operation");
      Intrinsics.checkNotNullParameter(body, "body");
      return new AircraftArmamentRequestMessage(vehicle, dimension, epoch, sequence, operation, body);
   }

   // $VF: synthetic method
   public static AircraftArmamentRequestMessage copy$default(
      AircraftArmamentRequestMessage var0, UUID var1, ResourceLocation var2, long var3, long var5, String var7, String var8, int var9, Object var10
   ) {
      if ((var9 & 1) != 0) {
         var1 = var0.vehicle;
      }

      if ((var9 & 2) != 0) {
         var2 = var0.dimension;
      }

      if ((var9 & 4) != 0) {
         var3 = var0.epoch;
      }

      if ((var9 & 8) != 0) {
         var5 = var0.sequence;
      }

      if ((var9 & 16) != 0) {
         var7 = var0.operation;
      }

      if ((var9 & 32) != 0) {
         var8 = var0.body;
      }

      return var0.copy(var1, var2, var3, var5, var7, var8);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftArmamentRequestMessage(vehicle="
         + this.vehicle
         + ", dimension="
         + this.dimension
         + ", epoch="
         + this.epoch
         + ", sequence="
         + this.sequence
         + ", operation="
         + this.operation
         + ", body="
         + this.body
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.vehicle.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Long.hashCode(this.epoch);
      result = result * 31 + Long.hashCode(this.sequence);
      result = result * 31 + this.operation.hashCode();
      return result * 31 + this.body.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftArmamentRequestMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicle, var2.vehicle)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.epoch != var2.epoch) {
         return false;
      } else if (this.sequence != var2.sequence) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.operation, var2.operation) ? false : Intrinsics.areEqual(this.body, var2.body);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AircraftArmamentRequestMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicle);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeLongElement(serialDesc, 2, self.epoch);
      output.encodeLongElement(serialDesc, 3, self.sequence);
      output.encodeStringElement(serialDesc, 4, self.operation);
      output.encodeStringElement(serialDesc, 5, self.body);
   }

   // $VF: synthetic method
   public AircraftArmamentRequestMessage(
      int seen0,
      UUID vehicle,
      ResourceLocation dimension,
      long epoch,
      long sequence,
      String operation,
      String body,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, AircraftArmamentRequestMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.vehicle = vehicle;
      this.dimension = dimension;
      this.epoch = epoch;
      this.sequence = sequence;
      this.operation = operation;
      this.body = body;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AircraftArmamentRequestMessage> {
      @NotNull
      public static final AircraftArmamentRequestMessage.$serializer INSTANCE = new AircraftArmamentRequestMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AircraftArmamentRequestMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AircraftArmamentRequestMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AircraftArmamentRequestMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         UUID var6 = null;
         ResourceLocation var7 = null;
         long var8 = 0L;
         long var10 = 0L;
         String var12 = null;
         String var13 = null;
         CompositeDecoder var14 = decoder.beginStructure(var2);
         if (var14.decodeSequentially()) {
            var6 = (UUID)var14.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (ResourceLocation)var14.decodeSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = var14.decodeLongElement(var2, 2);
            var5 |= 4;
            var10 = var14.decodeLongElement(var2, 3);
            var5 |= 8;
            var12 = var14.decodeStringElement(var2, 4);
            var5 |= 16;
            var13 = var14.decodeStringElement(var2, 5);
            var5 |= 32;
         } else {
            while (var3) {
               int var4 = var14.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (UUID)var14.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (ResourceLocation)var14.decodeSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var14.decodeLongElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var10 = var14.decodeLongElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var12 = var14.decodeStringElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var13 = var14.decodeStringElement(var2, 5);
                     var5 |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var14.endStructure(var2);
         return new AircraftArmamentRequestMessage(var5, var6, var7, var8, var10, var12, var13, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            UUIDSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AircraftArmamentRequestMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.AircraftArmamentRequestMessage", INSTANCE, 6
         );
         var0.addElement("vehicle", false);
         var0.addElement("dimension", false);
         var0.addElement("epoch", false);
         var0.addElement("sequence", false);
         var0.addElement("operation", false);
         var0.addElement("body", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AircraftArmamentRequestMessage> serializer() {
         return (KSerializer<AircraftArmamentRequestMessage>)AircraftArmamentRequestMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
