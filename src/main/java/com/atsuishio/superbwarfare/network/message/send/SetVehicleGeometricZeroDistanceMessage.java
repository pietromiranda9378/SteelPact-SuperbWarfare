package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroDistanceTransport;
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
public final class SetVehicleGeometricZeroDistanceMessage extends ServerPacketPayload {
   @NotNull
   public static final SetVehicleGeometricZeroDistanceMessage.Companion Companion = new SetVehicleGeometricZeroDistanceMessage.Companion(null);
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final ResourceLocation dimension;
   private final int seatIndex;
   private final int selectedWeaponIndex;
   @Nullable
   private final Integer requestedDistanceBlocks;
   private final long requestSequence;

   public SetVehicleGeometricZeroDistanceMessage(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      int seatIndex,
      int selectedWeaponIndex,
      @Nullable Integer requestedDistanceBlocks,
      long requestSequence
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.seatIndex = seatIndex;
      this.selectedWeaponIndex = selectedWeaponIndex;
      this.requestedDistanceBlocks = requestedDistanceBlocks;
      this.requestSequence = requestSequence;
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

   public final int getSeatIndex() {
      return this.seatIndex;
   }

   public final int getSelectedWeaponIndex() {
      return this.selectedWeaponIndex;
   }

   @Nullable
   public final Integer getRequestedDistanceBlocks() {
      return this.requestedDistanceBlocks;
   }

   public final long getRequestSequence() {
      return this.requestSequence;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      VehicleGeometricZeroDistanceTransport.admit(this.sender($this$handler), this);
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

   public final int component4() {
      return this.seatIndex;
   }

   public final int component5() {
      return this.selectedWeaponIndex;
   }

   @Nullable
   public final Integer component6() {
      return this.requestedDistanceBlocks;
   }

   public final long component7() {
      return this.requestSequence;
   }

   @NotNull
   public final SetVehicleGeometricZeroDistanceMessage copy(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      int seatIndex,
      int selectedWeaponIndex,
      @Nullable Integer requestedDistanceBlocks,
      long requestSequence
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      return new SetVehicleGeometricZeroDistanceMessage(
         vehicleId, vehicleUuid, dimension, seatIndex, selectedWeaponIndex, requestedDistanceBlocks, requestSequence
      );
   }

   // $VF: synthetic method
   public static SetVehicleGeometricZeroDistanceMessage copy$default(
      SetVehicleGeometricZeroDistanceMessage var0,
      int var1,
      UUID var2,
      ResourceLocation var3,
      int var4,
      int var5,
      Integer var6,
      long var7,
      int var9,
      Object var10
   ) {
      if ((var9 & 1) != 0) {
         var1 = var0.vehicleId;
      }

      if ((var9 & 2) != 0) {
         var2 = var0.vehicleUuid;
      }

      if ((var9 & 4) != 0) {
         var3 = var0.dimension;
      }

      if ((var9 & 8) != 0) {
         var4 = var0.seatIndex;
      }

      if ((var9 & 16) != 0) {
         var5 = var0.selectedWeaponIndex;
      }

      if ((var9 & 32) != 0) {
         var6 = var0.requestedDistanceBlocks;
      }

      if ((var9 & 64) != 0) {
         var7 = var0.requestSequence;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "SetVehicleGeometricZeroDistanceMessage(vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", dimension="
         + this.dimension
         + ", seatIndex="
         + this.seatIndex
         + ", selectedWeaponIndex="
         + this.selectedWeaponIndex
         + ", requestedDistanceBlocks="
         + this.requestedDistanceBlocks
         + ", requestSequence="
         + this.requestSequence
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Integer.hashCode(this.seatIndex);
      result = result * 31 + Integer.hashCode(this.selectedWeaponIndex);
      result = result * 31 + (this.requestedDistanceBlocks == null ? 0 : this.requestedDistanceBlocks.hashCode());
      return result * 31 + Long.hashCode(this.requestSequence);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SetVehicleGeometricZeroDistanceMessage var2)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.seatIndex != var2.seatIndex) {
         return false;
      } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.requestedDistanceBlocks, var2.requestedDistanceBlocks) ? false : this.requestSequence == var2.requestSequence;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SetVehicleGeometricZeroDistanceMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.vehicleId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicleUuid);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeIntElement(serialDesc, 3, self.seatIndex);
      output.encodeIntElement(serialDesc, 4, self.selectedWeaponIndex);
      output.encodeNullableSerializableElement(serialDesc, 5, (SerializationStrategy)IntSerializer.INSTANCE, self.requestedDistanceBlocks);
      output.encodeLongElement(serialDesc, 6, self.requestSequence);
   }

   // $VF: synthetic method
   public SetVehicleGeometricZeroDistanceMessage(
      int seen0,
      int vehicleId,
      UUID vehicleUuid,
      ResourceLocation dimension,
      int seatIndex,
      int selectedWeaponIndex,
      Integer requestedDistanceBlocks,
      long requestSequence,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (127 != (127 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 127, SetVehicleGeometricZeroDistanceMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.seatIndex = seatIndex;
      this.selectedWeaponIndex = selectedWeaponIndex;
      this.requestedDistanceBlocks = requestedDistanceBlocks;
      this.requestSequence = requestSequence;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SetVehicleGeometricZeroDistanceMessage> {
      @NotNull
      public static final SetVehicleGeometricZeroDistanceMessage.$serializer INSTANCE = new SetVehicleGeometricZeroDistanceMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SetVehicleGeometricZeroDistanceMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SetVehicleGeometricZeroDistanceMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SetVehicleGeometricZeroDistanceMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         UUID var7 = null;
         ResourceLocation var8 = null;
         int var9 = 0;
         int var10 = 0;
         Integer var11 = null;
         long var12 = 0L;
         CompositeDecoder var14 = decoder.beginStructure(var2);
         if (var14.decodeSequentially()) {
            var6 = var14.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var14.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var14.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = var14.decodeIntElement(var2, 3);
            var5 |= 8;
            var10 = var14.decodeIntElement(var2, 4);
            var5 |= 16;
            var11 = (Integer)var14.decodeNullableSerializableElement(var2, 5, (DeserializationStrategy)IntSerializer.INSTANCE, var11);
            var5 |= 32;
            var12 = var14.decodeLongElement(var2, 6);
            var5 |= 64;
         } else {
            while (var3) {
               int var4 = var14.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var14.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var14.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var14.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var14.decodeIntElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var14.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = (Integer)var14.decodeNullableSerializableElement(var2, 5, (DeserializationStrategy)IntSerializer.INSTANCE, var11);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = var14.decodeLongElement(var2, 6);
                     var5 |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var14.endStructure(var2);
         return new SetVehicleGeometricZeroDistanceMessage(var5, var6, var7, var8, var9, var10, var11, var12, null);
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
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE),
            LongSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (SetVehicleGeometricZeroDistanceMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.SetVehicleGeometricZeroDistanceMessage", INSTANCE, 7
         );
         var0.addElement("vehicleId", false);
         var0.addElement("vehicleUuid", false);
         var0.addElement("dimension", false);
         var0.addElement("seatIndex", false);
         var0.addElement("selectedWeaponIndex", false);
         var0.addElement("requestedDistanceBlocks", false);
         var0.addElement("requestSequence", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SetVehicleGeometricZeroDistanceMessage> serializer() {
         return (KSerializer<SetVehicleGeometricZeroDistanceMessage>)SetVehicleGeometricZeroDistanceMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
