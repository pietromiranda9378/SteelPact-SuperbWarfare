package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.network.VehicleHelicopterAtgmCameraRayTransport;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vector3fSerializer;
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
import org.joml.Vector3f;

@Serializable
public final class VehicleHelicopterAtgmCameraRayMessage extends ServerPacketPayload {
   @NotNull
   public static final VehicleHelicopterAtgmCameraRayMessage.Companion Companion = new VehicleHelicopterAtgmCameraRayMessage.Companion(null);
   @NotNull
   private final UUID playerUuid;
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final ResourceLocation dimension;
   private final int seatIndex;
   private final long contextEpoch;
   private final long sequence;
   private final long clientTick;
   @NotNull
   private final Vector3f origin;
   @NotNull
   private final Vector3f direction;

   public VehicleHelicopterAtgmCameraRayMessage(
      @NotNull UUID playerUuid,
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      int seatIndex,
      long contextEpoch,
      long sequence,
      long clientTick,
      @NotNull Vector3f origin,
      @NotNull Vector3f direction
   ) {
      Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(direction, "direction");
      super();
      this.playerUuid = playerUuid;
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.seatIndex = seatIndex;
      this.contextEpoch = contextEpoch;
      this.sequence = sequence;
      this.clientTick = clientTick;
      this.origin = origin;
      this.direction = direction;
   }

   @NotNull
   public final UUID getPlayerUuid() {
      return this.playerUuid;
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

   public final long getContextEpoch() {
      return this.contextEpoch;
   }

   public final long getSequence() {
      return this.sequence;
   }

   public final long getClientTick() {
      return this.clientTick;
   }

   @NotNull
   public final Vector3f getOrigin() {
      return this.origin;
   }

   @NotNull
   public final Vector3f getDirection() {
      return this.direction;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      VehicleHelicopterAtgmCameraRayTransport.admit(this.sender($this$handler), this);
   }

   @NotNull
   public final UUID component1() {
      return this.playerUuid;
   }

   public final int component2() {
      return this.vehicleId;
   }

   @NotNull
   public final UUID component3() {
      return this.vehicleUuid;
   }

   @NotNull
   public final ResourceLocation component4() {
      return this.dimension;
   }

   public final int component5() {
      return this.seatIndex;
   }

   public final long component6() {
      return this.contextEpoch;
   }

   public final long component7() {
      return this.sequence;
   }

   public final long component8() {
      return this.clientTick;
   }

   @NotNull
   public final Vector3f component9() {
      return this.origin;
   }

   @NotNull
   public final Vector3f component10() {
      return this.direction;
   }

   @NotNull
   public final VehicleHelicopterAtgmCameraRayMessage copy(
      @NotNull UUID playerUuid,
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      int seatIndex,
      long contextEpoch,
      long sequence,
      long clientTick,
      @NotNull Vector3f origin,
      @NotNull Vector3f direction
   ) {
      Intrinsics.checkNotNullParameter(playerUuid, "playerUuid");
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(origin, "origin");
      Intrinsics.checkNotNullParameter(direction, "direction");
      return new VehicleHelicopterAtgmCameraRayMessage(
         playerUuid, vehicleId, vehicleUuid, dimension, seatIndex, contextEpoch, sequence, clientTick, origin, direction
      );
   }

   // $VF: synthetic method
   public static VehicleHelicopterAtgmCameraRayMessage copy$default(
      VehicleHelicopterAtgmCameraRayMessage var0,
      UUID var1,
      int var2,
      UUID var3,
      ResourceLocation var4,
      int var5,
      long var6,
      long var8,
      long var10,
      Vector3f var12,
      Vector3f var13,
      int var14,
      Object var15
   ) {
      if ((var14 & 1) != 0) {
         var1 = var0.playerUuid;
      }

      if ((var14 & 2) != 0) {
         var2 = var0.vehicleId;
      }

      if ((var14 & 4) != 0) {
         var3 = var0.vehicleUuid;
      }

      if ((var14 & 8) != 0) {
         var4 = var0.dimension;
      }

      if ((var14 & 16) != 0) {
         var5 = var0.seatIndex;
      }

      if ((var14 & 32) != 0) {
         var6 = var0.contextEpoch;
      }

      if ((var14 & 64) != 0) {
         var8 = var0.sequence;
      }

      if ((var14 & 128) != 0) {
         var10 = var0.clientTick;
      }

      if ((var14 & 256) != 0) {
         var12 = var0.origin;
      }

      if ((var14 & 512) != 0) {
         var13 = var0.direction;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var8, var10, var12, var13);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleHelicopterAtgmCameraRayMessage(playerUuid="
         + this.playerUuid
         + ", vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", dimension="
         + this.dimension
         + ", seatIndex="
         + this.seatIndex
         + ", contextEpoch="
         + this.contextEpoch
         + ", sequence="
         + this.sequence
         + ", clientTick="
         + this.clientTick
         + ", origin="
         + this.origin
         + ", direction="
         + this.direction
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.playerUuid.hashCode();
      result = result * 31 + Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Integer.hashCode(this.seatIndex);
      result = result * 31 + Long.hashCode(this.contextEpoch);
      result = result * 31 + Long.hashCode(this.sequence);
      result = result * 31 + Long.hashCode(this.clientTick);
      result = result * 31 + this.origin.hashCode();
      return result * 31 + this.direction.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleHelicopterAtgmCameraRayMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.playerUuid, var2.playerUuid)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.seatIndex != var2.seatIndex) {
         return false;
      } else if (this.contextEpoch != var2.contextEpoch) {
         return false;
      } else if (this.sequence != var2.sequence) {
         return false;
      } else if (this.clientTick != var2.clientTick) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.origin, var2.origin) ? false : Intrinsics.areEqual(this.direction, var2.direction);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleHelicopterAtgmCameraRayMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.playerUuid);
      output.encodeIntElement(serialDesc, 1, self.vehicleId);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicleUuid);
      output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeIntElement(serialDesc, 4, self.seatIndex);
      output.encodeLongElement(serialDesc, 5, self.contextEpoch);
      output.encodeLongElement(serialDesc, 6, self.sequence);
      output.encodeLongElement(serialDesc, 7, self.clientTick);
      output.encodeSerializableElement(serialDesc, 8, (SerializationStrategy)Vector3fSerializer.INSTANCE, self.origin);
      output.encodeSerializableElement(serialDesc, 9, (SerializationStrategy)Vector3fSerializer.INSTANCE, self.direction);
   }

   // $VF: synthetic method
   public VehicleHelicopterAtgmCameraRayMessage(
      int seen0,
      UUID playerUuid,
      int vehicleId,
      UUID vehicleUuid,
      ResourceLocation dimension,
      int seatIndex,
      long contextEpoch,
      long sequence,
      long clientTick,
      Vector3f origin,
      Vector3f direction,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (1023 != (1023 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1023, VehicleHelicopterAtgmCameraRayMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.playerUuid = playerUuid;
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.seatIndex = seatIndex;
      this.contextEpoch = contextEpoch;
      this.sequence = sequence;
      this.clientTick = clientTick;
      this.origin = origin;
      this.direction = direction;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleHelicopterAtgmCameraRayMessage> {
      @NotNull
      public static final VehicleHelicopterAtgmCameraRayMessage.$serializer INSTANCE = new VehicleHelicopterAtgmCameraRayMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleHelicopterAtgmCameraRayMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleHelicopterAtgmCameraRayMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleHelicopterAtgmCameraRayMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         UUID var6 = null;
         int var7 = 0;
         UUID var8 = null;
         ResourceLocation var9 = null;
         int var10 = 0;
         long var11 = 0L;
         long var13 = 0L;
         long var15 = 0L;
         Vector3f var17 = null;
         Vector3f var18 = null;
         CompositeDecoder var19 = decoder.beginStructure(var2);
         if (var19.decodeSequentially()) {
            var6 = (UUID)var19.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = var19.decodeIntElement(var2, 1);
            var5 |= 2;
            var8 = (UUID)var19.decodeSerializableElement(var2, 2, (DeserializationStrategy)UUIDSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (ResourceLocation)var19.decodeSerializableElement(var2, 3, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = var19.decodeIntElement(var2, 4);
            var5 |= 16;
            var11 = var19.decodeLongElement(var2, 5);
            var5 |= 32;
            var13 = var19.decodeLongElement(var2, 6);
            var5 |= 64;
            var15 = var19.decodeLongElement(var2, 7);
            var5 |= 128;
            var17 = (Vector3f)var19.decodeSerializableElement(var2, 8, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var17);
            var5 |= 256;
            var18 = (Vector3f)var19.decodeSerializableElement(var2, 9, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var18);
            var5 |= 512;
         } else {
            while (var3) {
               int var4 = var19.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (UUID)var19.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var19.decodeIntElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (UUID)var19.decodeSerializableElement(var2, 2, (DeserializationStrategy)UUIDSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (ResourceLocation)var19.decodeSerializableElement(var2, 3, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var19.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var19.decodeLongElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var13 = var19.decodeLongElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var15 = var19.decodeLongElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var17 = (Vector3f)var19.decodeSerializableElement(var2, 8, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var17);
                     var5 |= 256;
                     break;
                  case 9:
                     var18 = (Vector3f)var19.decodeSerializableElement(var2, 9, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var18);
                     var5 |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var19.endStructure(var2);
         return new VehicleHelicopterAtgmCameraRayMessage(var5, var6, var7, var8, var9, var10, var11, var13, var15, var17, var18, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            UUIDSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            UUIDSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            Vector3fSerializer.INSTANCE,
            Vector3fSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (VehicleHelicopterAtgmCameraRayMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.VehicleHelicopterAtgmCameraRayMessage", INSTANCE, 10
         );
         var0.addElement("playerUuid", false);
         var0.addElement("vehicleId", false);
         var0.addElement("vehicleUuid", false);
         var0.addElement("dimension", false);
         var0.addElement("seatIndex", false);
         var0.addElement("contextEpoch", false);
         var0.addElement("sequence", false);
         var0.addElement("clientTick", false);
         var0.addElement("origin", false);
         var0.addElement("direction", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleHelicopterAtgmCameraRayMessage> serializer() {
         return (KSerializer<VehicleHelicopterAtgmCameraRayMessage>)VehicleHelicopterAtgmCameraRayMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
