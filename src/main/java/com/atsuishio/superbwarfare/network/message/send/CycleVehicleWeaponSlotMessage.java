package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleWeaponSlot;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.network.VehicleWeaponSlotCycleTransport;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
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

@Serializable
public final class CycleVehicleWeaponSlotMessage extends ServerPacketPayload {
   @NotNull
   public static final CycleVehicleWeaponSlotMessage.Companion Companion = new CycleVehicleWeaponSlotMessage.Companion(null);
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final ResourceLocation dimension;
   private final int seatIndex;
   @NotNull
   private final VehicleWeaponSlot slot;
   private final long sequence;
   private final int direction;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public CycleVehicleWeaponSlotMessage(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      int seatIndex,
      @NotNull VehicleWeaponSlot slot,
      long sequence,
      int direction
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(slot, "slot");
      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.seatIndex = seatIndex;
      this.slot = slot;
      this.sequence = sequence;
      this.direction = direction;
   }

   // $VF: synthetic method
   public CycleVehicleWeaponSlotMessage(
      int var1, UUID var2, ResourceLocation var3, int var4, VehicleWeaponSlot var5, long var6, int var8, int var9, DefaultConstructorMarker var10
   ) {
      if ((var9 & 64) != 0) {
         var8 = 1;
      }

      this(var1, var2, var3, var4, var5, var6, var8);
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

   @NotNull
   public final VehicleWeaponSlot getSlot() {
      return this.slot;
   }

   public final long getSequence() {
      return this.sequence;
   }

   public final int getDirection() {
      return this.direction;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      VehicleWeaponSlotCycleTransport.admit(this.sender($this$handler), this);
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

   @NotNull
   public final VehicleWeaponSlot component5() {
      return this.slot;
   }

   public final long component6() {
      return this.sequence;
   }

   public final int component7() {
      return this.direction;
   }

   @NotNull
   public final CycleVehicleWeaponSlotMessage copy(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      int seatIndex,
      @NotNull VehicleWeaponSlot slot,
      long sequence,
      int direction
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(slot, "slot");
      return new CycleVehicleWeaponSlotMessage(vehicleId, vehicleUuid, dimension, seatIndex, slot, sequence, direction);
   }

   // $VF: synthetic method
   public static CycleVehicleWeaponSlotMessage copy$default(
      CycleVehicleWeaponSlotMessage var0,
      int var1,
      UUID var2,
      ResourceLocation var3,
      int var4,
      VehicleWeaponSlot var5,
      long var6,
      int var8,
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
         var5 = var0.slot;
      }

      if ((var9 & 32) != 0) {
         var6 = var0.sequence;
      }

      if ((var9 & 64) != 0) {
         var8 = var0.direction;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var8);
   }

   @NotNull
   @Override
   public String toString() {
      return "CycleVehicleWeaponSlotMessage(vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", dimension="
         + this.dimension
         + ", seatIndex="
         + this.seatIndex
         + ", slot="
         + this.slot
         + ", sequence="
         + this.sequence
         + ", direction="
         + this.direction
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Integer.hashCode(this.seatIndex);
      result = result * 31 + this.slot.hashCode();
      result = result * 31 + Long.hashCode(this.sequence);
      return result * 31 + Integer.hashCode(this.direction);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CycleVehicleWeaponSlotMessage var2)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.seatIndex != var2.seatIndex) {
         return false;
      } else if (this.slot != var2.slot) {
         return false;
      } else {
         return this.sequence != var2.sequence ? false : this.direction == var2.direction;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(CycleVehicleWeaponSlotMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeIntElement(serialDesc, 0, self.vehicleId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicleUuid);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeIntElement(serialDesc, 3, self.seatIndex);
      output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)var3[4], self.slot);
      output.encodeLongElement(serialDesc, 5, self.sequence);
      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : self.direction != 1) {
         output.encodeIntElement(serialDesc, 6, self.direction);
      }
   }

   // $VF: synthetic method
   public CycleVehicleWeaponSlotMessage(
      int seen0,
      int vehicleId,
      UUID vehicleUuid,
      ResourceLocation dimension,
      int seatIndex,
      VehicleWeaponSlot slot,
      long sequence,
      int direction,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, CycleVehicleWeaponSlotMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.seatIndex = seatIndex;
      this.slot = slot;
      this.sequence = sequence;
      if ((seen0 & 64) == 0) {
         this.direction = 1;
      } else {
         this.direction = direction;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, null, null, null, VehicleWeaponSlot.Companion.serializer(), null, null};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<CycleVehicleWeaponSlotMessage> {
      @NotNull
      public static final CycleVehicleWeaponSlotMessage.$serializer INSTANCE = new CycleVehicleWeaponSlotMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull CycleVehicleWeaponSlotMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         CycleVehicleWeaponSlotMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final CycleVehicleWeaponSlotMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         UUID var7 = null;
         ResourceLocation var8 = null;
         int var9 = 0;
         VehicleWeaponSlot var10 = null;
         long var11 = 0L;
         int var13 = 0;
         CompositeDecoder var14 = decoder.beginStructure(var2);
         KSerializer[] var15 = CycleVehicleWeaponSlotMessage.$childSerializers;
         if (var14.decodeSequentially()) {
            var6 = var14.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var14.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var14.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = var14.decodeIntElement(var2, 3);
            var5 |= 8;
            var10 = (VehicleWeaponSlot)var14.decodeSerializableElement(var2, 4, (DeserializationStrategy)var15[4], var10);
            var5 |= 16;
            var11 = var14.decodeLongElement(var2, 5);
            var5 |= 32;
            var13 = var14.decodeIntElement(var2, 6);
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
                     var10 = (VehicleWeaponSlot)var14.decodeSerializableElement(var2, 4, (DeserializationStrategy)var15[4], var10);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var14.decodeLongElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var13 = var14.decodeIntElement(var2, 6);
                     var5 |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var14.endStructure(var2);
         return new CycleVehicleWeaponSlotMessage(var5, var6, var7, var8, var9, var10, var11, var13, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = CycleVehicleWeaponSlotMessage.$childSerializers;
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            UUIDSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            var1[4],
            LongSerializer.INSTANCE,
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
         this.serialize(encoder, (CycleVehicleWeaponSlotMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.CycleVehicleWeaponSlotMessage", INSTANCE, 7
         );
         var0.addElement("vehicleId", false);
         var0.addElement("vehicleUuid", false);
         var0.addElement("dimension", false);
         var0.addElement("seatIndex", false);
         var0.addElement("slot", false);
         var0.addElement("sequence", false);
         var0.addElement("direction", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<CycleVehicleWeaponSlotMessage> serializer() {
         return (KSerializer<CycleVehicleWeaponSlotMessage>)CycleVehicleWeaponSlotMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
