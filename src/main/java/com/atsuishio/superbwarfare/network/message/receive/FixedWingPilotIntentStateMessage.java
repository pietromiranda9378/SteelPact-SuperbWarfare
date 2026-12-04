package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.FixedWingPilotIntentClient;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.network.FixedWingPilotIntentWireValue;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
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
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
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
public final class FixedWingPilotIntentStateMessage extends ClientPacketPayload {
   @NotNull
   public static final FixedWingPilotIntentStateMessage.Companion Companion = new FixedWingPilotIntentStateMessage.Companion(null);
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final ResourceLocation dimension;
   @NotNull
   private final UUID operatorUuid;
   private final long controlEpoch;
   private final long serverTick;
   private final boolean active;
   @Nullable
   private final FixedWingPilotIntentWireValue value;

   public FixedWingPilotIntentStateMessage(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      @NotNull UUID operatorUuid,
      long controlEpoch,
      long serverTick,
      boolean active,
      @Nullable FixedWingPilotIntentWireValue value
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(operatorUuid, "operatorUuid");
      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.operatorUuid = operatorUuid;
      this.controlEpoch = controlEpoch;
      this.serverTick = serverTick;
      this.active = active;
      this.value = value;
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

   @NotNull
   public final UUID getOperatorUuid() {
      return this.operatorUuid;
   }

   public final long getControlEpoch() {
      return this.controlEpoch;
   }

   public final long getServerTick() {
      return this.serverTick;
   }

   public final boolean getActive() {
      return this.active;
   }

   @Nullable
   public final FixedWingPilotIntentWireValue getValue() {
      return this.value;
   }

   public final boolean valid() {
      return this.vehicleId >= 0
         && this.controlEpoch > 0L
         && this.serverTick >= 0L
         && (
            !this.active
               ? this.value == null
               : this.value != null
                  && this.value.getAcceptedSequence() >= -1L
                  && this.value.intent() != null
                  && (this.value.getAcceptedSequence() >= 0L || !this.value.getInversionRequested())
         );
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FixedWingPilotIntentClient.accept(this);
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

   @NotNull
   public final UUID component4() {
      return this.operatorUuid;
   }

   public final long component5() {
      return this.controlEpoch;
   }

   public final long component6() {
      return this.serverTick;
   }

   public final boolean component7() {
      return this.active;
   }

   @Nullable
   public final FixedWingPilotIntentWireValue component8() {
      return this.value;
   }

   @NotNull
   public final FixedWingPilotIntentStateMessage copy(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      @NotNull UUID operatorUuid,
      long controlEpoch,
      long serverTick,
      boolean active,
      @Nullable FixedWingPilotIntentWireValue value
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(operatorUuid, "operatorUuid");
      return new FixedWingPilotIntentStateMessage(vehicleId, vehicleUuid, dimension, operatorUuid, controlEpoch, serverTick, active, value);
   }

   // $VF: synthetic method
   public static FixedWingPilotIntentStateMessage copy$default(
      FixedWingPilotIntentStateMessage var0,
      int var1,
      UUID var2,
      ResourceLocation var3,
      UUID var4,
      long var5,
      long var7,
      boolean var9,
      FixedWingPilotIntentWireValue var10,
      int var11,
      Object var12
   ) {
      if ((var11 & 1) != 0) {
         var1 = var0.vehicleId;
      }

      if ((var11 & 2) != 0) {
         var2 = var0.vehicleUuid;
      }

      if ((var11 & 4) != 0) {
         var3 = var0.dimension;
      }

      if ((var11 & 8) != 0) {
         var4 = var0.operatorUuid;
      }

      if ((var11 & 16) != 0) {
         var5 = var0.controlEpoch;
      }

      if ((var11 & 32) != 0) {
         var7 = var0.serverTick;
      }

      if ((var11 & 64) != 0) {
         var9 = var0.active;
      }

      if ((var11 & 128) != 0) {
         var10 = var0.value;
      }

      return var0.copy(var1, var2, var3, var4, var5, var7, var9, var10);
   }

   @NotNull
   @Override
   public String toString() {
      return "FixedWingPilotIntentStateMessage(vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", dimension="
         + this.dimension
         + ", operatorUuid="
         + this.operatorUuid
         + ", controlEpoch="
         + this.controlEpoch
         + ", serverTick="
         + this.serverTick
         + ", active="
         + this.active
         + ", value="
         + this.value
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + this.operatorUuid.hashCode();
      result = result * 31 + Long.hashCode(this.controlEpoch);
      result = result * 31 + Long.hashCode(this.serverTick);
      result = result * 31 + Boolean.hashCode(this.active);
      return result * 31 + (this.value == null ? 0 : this.value.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FixedWingPilotIntentStateMessage var2)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (!Intrinsics.areEqual(this.operatorUuid, var2.operatorUuid)) {
         return false;
      } else if (this.controlEpoch != var2.controlEpoch) {
         return false;
      } else if (this.serverTick != var2.serverTick) {
         return false;
      } else {
         return this.active != var2.active ? false : Intrinsics.areEqual(this.value, var2.value);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FixedWingPilotIntentStateMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.vehicleId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicleUuid);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)UUIDSerializer.INSTANCE, self.operatorUuid);
      output.encodeLongElement(serialDesc, 4, self.controlEpoch);
      output.encodeLongElement(serialDesc, 5, self.serverTick);
      output.encodeBooleanElement(serialDesc, 6, self.active);
      output.encodeNullableSerializableElement(serialDesc, 7, (SerializationStrategy)FixedWingPilotIntentWireValue.$serializer.INSTANCE, self.value);
   }

   // $VF: synthetic method
   public FixedWingPilotIntentStateMessage(
      int seen0,
      int vehicleId,
      UUID vehicleUuid,
      ResourceLocation dimension,
      UUID operatorUuid,
      long controlEpoch,
      long serverTick,
      boolean active,
      FixedWingPilotIntentWireValue value,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (255 != (0xFF & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 255, FixedWingPilotIntentStateMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.operatorUuid = operatorUuid;
      this.controlEpoch = controlEpoch;
      this.serverTick = serverTick;
      this.active = active;
      this.value = value;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FixedWingPilotIntentStateMessage> {
      @NotNull
      public static final FixedWingPilotIntentStateMessage.$serializer INSTANCE = new FixedWingPilotIntentStateMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FixedWingPilotIntentStateMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FixedWingPilotIntentStateMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FixedWingPilotIntentStateMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         UUID var7 = null;
         ResourceLocation var8 = null;
         UUID var9 = null;
         long var10 = 0L;
         long var12 = 0L;
         boolean var14 = false;
         FixedWingPilotIntentWireValue var15 = null;
         CompositeDecoder var16 = decoder.beginStructure(var2);
         if (var16.decodeSequentially()) {
            var6 = var16.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var16.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var16.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (UUID)var16.decodeSerializableElement(var2, 3, (DeserializationStrategy)UUIDSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = var16.decodeLongElement(var2, 4);
            var5 |= 16;
            var12 = var16.decodeLongElement(var2, 5);
            var5 |= 32;
            var14 = var16.decodeBooleanElement(var2, 6);
            var5 |= 64;
            var15 = (FixedWingPilotIntentWireValue)var16.decodeNullableSerializableElement(
               var2, 7, (DeserializationStrategy)FixedWingPilotIntentWireValue.$serializer.INSTANCE, var15
            );
            var5 |= 128;
         } else {
            while (var3) {
               int var4 = var16.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var16.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var16.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var16.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (UUID)var16.decodeSerializableElement(var2, 3, (DeserializationStrategy)UUIDSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var16.decodeLongElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var12 = var16.decodeLongElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var14 = var16.decodeBooleanElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var15 = (FixedWingPilotIntentWireValue)var16.decodeNullableSerializableElement(
                        var2, 7, (DeserializationStrategy)FixedWingPilotIntentWireValue.$serializer.INSTANCE, var15
                     );
                     var5 |= 128;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var16.endStructure(var2);
         return new FixedWingPilotIntentStateMessage(var5, var6, var7, var8, var9, var10, var12, var14, var15, null);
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
            UUIDSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)FixedWingPilotIntentWireValue.$serializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FixedWingPilotIntentStateMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FixedWingPilotIntentStateMessage", INSTANCE, 8
         );
         var0.addElement("vehicleId", false);
         var0.addElement("vehicleUuid", false);
         var0.addElement("dimension", false);
         var0.addElement("operatorUuid", false);
         var0.addElement("controlEpoch", false);
         var0.addElement("serverTick", false);
         var0.addElement("active", false);
         var0.addElement("value", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FixedWingPilotIntentStateMessage> serializer() {
         return (KSerializer<FixedWingPilotIntentStateMessage>)FixedWingPilotIntentStateMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
