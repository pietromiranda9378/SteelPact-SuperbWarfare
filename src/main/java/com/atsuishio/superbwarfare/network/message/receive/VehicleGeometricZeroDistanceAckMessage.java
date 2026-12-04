package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.VehicleGeometricZeroDistanceClient;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.network.VehicleGeometricZeroWireStatus;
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
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.DoubleSerializer;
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
public final class VehicleGeometricZeroDistanceAckMessage extends ClientPacketPayload {
   @NotNull
   public static final VehicleGeometricZeroDistanceAckMessage.Companion Companion = new VehicleGeometricZeroDistanceAckMessage.Companion(null);
   private final int vehicleId;
   @NotNull
   private final UUID vehicleUuid;
   @NotNull
   private final ResourceLocation dimension;
   @Nullable
   private final UUID operatorUuid;
   private final int seatIndex;
   private final int selectedWeaponIndex;
   private final long requestSequence;
   private final long revision;
   private final long contextEpoch;
   private final long authoritativeServerTick;
   @NotNull
   private final VehicleGeometricZeroWireStatus status;
   @Nullable
   private final Integer distanceBlocks;
   @Nullable
   private final Double measuredRangeBlocks;
   @Nullable
   private final Double elevationOffsetDegrees;
   private final int sourceTransformSequence;
   private final long sourceTransformServerTick;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public VehicleGeometricZeroDistanceAckMessage(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      @Nullable UUID operatorUuid,
      int seatIndex,
      int selectedWeaponIndex,
      long requestSequence,
      long revision,
      long contextEpoch,
      long authoritativeServerTick,
      @NotNull VehicleGeometricZeroWireStatus status,
      @Nullable Integer distanceBlocks,
      @Nullable Double measuredRangeBlocks,
      @Nullable Double elevationOffsetDegrees,
      int sourceTransformSequence,
      long sourceTransformServerTick
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(status, "status");
      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.operatorUuid = operatorUuid;
      this.seatIndex = seatIndex;
      this.selectedWeaponIndex = selectedWeaponIndex;
      this.requestSequence = requestSequence;
      this.revision = revision;
      this.contextEpoch = contextEpoch;
      this.authoritativeServerTick = authoritativeServerTick;
      this.status = status;
      this.distanceBlocks = distanceBlocks;
      this.measuredRangeBlocks = measuredRangeBlocks;
      this.elevationOffsetDegrees = elevationOffsetDegrees;
      this.sourceTransformSequence = sourceTransformSequence;
      this.sourceTransformServerTick = sourceTransformServerTick;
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

   @Nullable
   public final UUID getOperatorUuid() {
      return this.operatorUuid;
   }

   public final int getSeatIndex() {
      return this.seatIndex;
   }

   public final int getSelectedWeaponIndex() {
      return this.selectedWeaponIndex;
   }

   public final long getRequestSequence() {
      return this.requestSequence;
   }

   public final long getRevision() {
      return this.revision;
   }

   public final long getContextEpoch() {
      return this.contextEpoch;
   }

   public final long getAuthoritativeServerTick() {
      return this.authoritativeServerTick;
   }

   @NotNull
   public final VehicleGeometricZeroWireStatus getStatus() {
      return this.status;
   }

   @Nullable
   public final Integer getDistanceBlocks() {
      return this.distanceBlocks;
   }

   @Nullable
   public final Double getMeasuredRangeBlocks() {
      return this.measuredRangeBlocks;
   }

   @Nullable
   public final Double getElevationOffsetDegrees() {
      return this.elevationOffsetDegrees;
   }

   public final int getSourceTransformSequence() {
      return this.sourceTransformSequence;
   }

   public final long getSourceTransformServerTick() {
      return this.sourceTransformServerTick;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      VehicleGeometricZeroDistanceClient.accept(this);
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

   @Nullable
   public final UUID component4() {
      return this.operatorUuid;
   }

   public final int component5() {
      return this.seatIndex;
   }

   public final int component6() {
      return this.selectedWeaponIndex;
   }

   public final long component7() {
      return this.requestSequence;
   }

   public final long component8() {
      return this.revision;
   }

   public final long component9() {
      return this.contextEpoch;
   }

   public final long component10() {
      return this.authoritativeServerTick;
   }

   @NotNull
   public final VehicleGeometricZeroWireStatus component11() {
      return this.status;
   }

   @Nullable
   public final Integer component12() {
      return this.distanceBlocks;
   }

   @Nullable
   public final Double component13() {
      return this.measuredRangeBlocks;
   }

   @Nullable
   public final Double component14() {
      return this.elevationOffsetDegrees;
   }

   public final int component15() {
      return this.sourceTransformSequence;
   }

   public final long component16() {
      return this.sourceTransformServerTick;
   }

   @NotNull
   public final VehicleGeometricZeroDistanceAckMessage copy(
      int vehicleId,
      @NotNull UUID vehicleUuid,
      @NotNull ResourceLocation dimension,
      @Nullable UUID operatorUuid,
      int seatIndex,
      int selectedWeaponIndex,
      long requestSequence,
      long revision,
      long contextEpoch,
      long authoritativeServerTick,
      @NotNull VehicleGeometricZeroWireStatus status,
      @Nullable Integer distanceBlocks,
      @Nullable Double measuredRangeBlocks,
      @Nullable Double elevationOffsetDegrees,
      int sourceTransformSequence,
      long sourceTransformServerTick
   ) {
      Intrinsics.checkNotNullParameter(vehicleUuid, "vehicleUuid");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(status, "status");
      return new VehicleGeometricZeroDistanceAckMessage(
         vehicleId,
         vehicleUuid,
         dimension,
         operatorUuid,
         seatIndex,
         selectedWeaponIndex,
         requestSequence,
         revision,
         contextEpoch,
         authoritativeServerTick,
         status,
         distanceBlocks,
         measuredRangeBlocks,
         elevationOffsetDegrees,
         sourceTransformSequence,
         sourceTransformServerTick
      );
   }

   // $VF: synthetic method
   public static VehicleGeometricZeroDistanceAckMessage copy$default(
      VehicleGeometricZeroDistanceAckMessage var0,
      int var1,
      UUID var2,
      ResourceLocation var3,
      UUID var4,
      int var5,
      int var6,
      long var7,
      long var9,
      long var11,
      long var13,
      VehicleGeometricZeroWireStatus var15,
      Integer var16,
      Double var17,
      Double var18,
      int var19,
      long var20,
      int var22,
      Object var23
   ) {
      if ((var22 & 1) != 0) {
         var1 = var0.vehicleId;
      }

      if ((var22 & 2) != 0) {
         var2 = var0.vehicleUuid;
      }

      if ((var22 & 4) != 0) {
         var3 = var0.dimension;
      }

      if ((var22 & 8) != 0) {
         var4 = var0.operatorUuid;
      }

      if ((var22 & 16) != 0) {
         var5 = var0.seatIndex;
      }

      if ((var22 & 32) != 0) {
         var6 = var0.selectedWeaponIndex;
      }

      if ((var22 & 64) != 0) {
         var7 = var0.requestSequence;
      }

      if ((var22 & 128) != 0) {
         var9 = var0.revision;
      }

      if ((var22 & 256) != 0) {
         var11 = var0.contextEpoch;
      }

      if ((var22 & 512) != 0) {
         var13 = var0.authoritativeServerTick;
      }

      if ((var22 & 1024) != 0) {
         var15 = var0.status;
      }

      if ((var22 & 2048) != 0) {
         var16 = var0.distanceBlocks;
      }

      if ((var22 & 4096) != 0) {
         var17 = var0.measuredRangeBlocks;
      }

      if ((var22 & 8192) != 0) {
         var18 = var0.elevationOffsetDegrees;
      }

      if ((var22 & 16384) != 0) {
         var19 = var0.sourceTransformSequence;
      }

      if ((var22 & 32768) != 0) {
         var20 = var0.sourceTransformServerTick;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9, var11, var13, var15, var16, var17, var18, var19, var20);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleGeometricZeroDistanceAckMessage(vehicleId="
         + this.vehicleId
         + ", vehicleUuid="
         + this.vehicleUuid
         + ", dimension="
         + this.dimension
         + ", operatorUuid="
         + this.operatorUuid
         + ", seatIndex="
         + this.seatIndex
         + ", selectedWeaponIndex="
         + this.selectedWeaponIndex
         + ", requestSequence="
         + this.requestSequence
         + ", revision="
         + this.revision
         + ", contextEpoch="
         + this.contextEpoch
         + ", authoritativeServerTick="
         + this.authoritativeServerTick
         + ", status="
         + this.status
         + ", distanceBlocks="
         + this.distanceBlocks
         + ", measuredRangeBlocks="
         + this.measuredRangeBlocks
         + ", elevationOffsetDegrees="
         + this.elevationOffsetDegrees
         + ", sourceTransformSequence="
         + this.sourceTransformSequence
         + ", sourceTransformServerTick="
         + this.sourceTransformServerTick
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.vehicleId);
      result = result * 31 + this.vehicleUuid.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + (this.operatorUuid == null ? 0 : this.operatorUuid.hashCode());
      result = result * 31 + Integer.hashCode(this.seatIndex);
      result = result * 31 + Integer.hashCode(this.selectedWeaponIndex);
      result = result * 31 + Long.hashCode(this.requestSequence);
      result = result * 31 + Long.hashCode(this.revision);
      result = result * 31 + Long.hashCode(this.contextEpoch);
      result = result * 31 + Long.hashCode(this.authoritativeServerTick);
      result = result * 31 + this.status.hashCode();
      result = result * 31 + (this.distanceBlocks == null ? 0 : this.distanceBlocks.hashCode());
      result = result * 31 + (this.measuredRangeBlocks == null ? 0 : this.measuredRangeBlocks.hashCode());
      result = result * 31 + (this.elevationOffsetDegrees == null ? 0 : this.elevationOffsetDegrees.hashCode());
      result = result * 31 + Integer.hashCode(this.sourceTransformSequence);
      return result * 31 + Long.hashCode(this.sourceTransformServerTick);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleGeometricZeroDistanceAckMessage var2)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicleUuid, var2.vehicleUuid)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (!Intrinsics.areEqual(this.operatorUuid, var2.operatorUuid)) {
         return false;
      } else if (this.seatIndex != var2.seatIndex) {
         return false;
      } else if (this.selectedWeaponIndex != var2.selectedWeaponIndex) {
         return false;
      } else if (this.requestSequence != var2.requestSequence) {
         return false;
      } else if (this.revision != var2.revision) {
         return false;
      } else if (this.contextEpoch != var2.contextEpoch) {
         return false;
      } else if (this.authoritativeServerTick != var2.authoritativeServerTick) {
         return false;
      } else if (this.status != var2.status) {
         return false;
      } else if (!Intrinsics.areEqual(this.distanceBlocks, var2.distanceBlocks)) {
         return false;
      } else if (!Intrinsics.areEqual(this.measuredRangeBlocks, var2.measuredRangeBlocks)) {
         return false;
      } else if (!Intrinsics.areEqual(this.elevationOffsetDegrees, var2.elevationOffsetDegrees)) {
         return false;
      } else {
         return this.sourceTransformSequence != var2.sourceTransformSequence ? false : this.sourceTransformServerTick == var2.sourceTransformServerTick;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleGeometricZeroDistanceAckMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeIntElement(serialDesc, 0, self.vehicleId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.vehicleUuid);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.dimension);
      output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)UUIDSerializer.INSTANCE, self.operatorUuid);
      output.encodeIntElement(serialDesc, 4, self.seatIndex);
      output.encodeIntElement(serialDesc, 5, self.selectedWeaponIndex);
      output.encodeLongElement(serialDesc, 6, self.requestSequence);
      output.encodeLongElement(serialDesc, 7, self.revision);
      output.encodeLongElement(serialDesc, 8, self.contextEpoch);
      output.encodeLongElement(serialDesc, 9, self.authoritativeServerTick);
      output.encodeSerializableElement(serialDesc, 10, (SerializationStrategy)var3[10], self.status);
      output.encodeNullableSerializableElement(serialDesc, 11, (SerializationStrategy)IntSerializer.INSTANCE, self.distanceBlocks);
      output.encodeNullableSerializableElement(serialDesc, 12, (SerializationStrategy)DoubleSerializer.INSTANCE, self.measuredRangeBlocks);
      output.encodeNullableSerializableElement(serialDesc, 13, (SerializationStrategy)DoubleSerializer.INSTANCE, self.elevationOffsetDegrees);
      output.encodeIntElement(serialDesc, 14, self.sourceTransformSequence);
      output.encodeLongElement(serialDesc, 15, self.sourceTransformServerTick);
   }

   // $VF: synthetic method
   public VehicleGeometricZeroDistanceAckMessage(
      int seen0,
      int vehicleId,
      UUID vehicleUuid,
      ResourceLocation dimension,
      UUID operatorUuid,
      int seatIndex,
      int selectedWeaponIndex,
      long requestSequence,
      long revision,
      long contextEpoch,
      long authoritativeServerTick,
      VehicleGeometricZeroWireStatus status,
      Integer distanceBlocks,
      Double measuredRangeBlocks,
      Double elevationOffsetDegrees,
      int sourceTransformSequence,
      long sourceTransformServerTick,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (65535 != (65535 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 65535, VehicleGeometricZeroDistanceAckMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.vehicleId = vehicleId;
      this.vehicleUuid = vehicleUuid;
      this.dimension = dimension;
      this.operatorUuid = operatorUuid;
      this.seatIndex = seatIndex;
      this.selectedWeaponIndex = selectedWeaponIndex;
      this.requestSequence = requestSequence;
      this.revision = revision;
      this.contextEpoch = contextEpoch;
      this.authoritativeServerTick = authoritativeServerTick;
      this.status = status;
      this.distanceBlocks = distanceBlocks;
      this.measuredRangeBlocks = measuredRangeBlocks;
      this.elevationOffsetDegrees = elevationOffsetDegrees;
      this.sourceTransformSequence = sourceTransformSequence;
      this.sourceTransformServerTick = sourceTransformServerTick;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null, null, null, null, null, null, null, null, null, null, VehicleGeometricZeroWireStatus.Companion.serializer(), null, null, null, null, null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleGeometricZeroDistanceAckMessage> {
      @NotNull
      public static final VehicleGeometricZeroDistanceAckMessage.$serializer INSTANCE = new VehicleGeometricZeroDistanceAckMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleGeometricZeroDistanceAckMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleGeometricZeroDistanceAckMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleGeometricZeroDistanceAckMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         UUID var7 = null;
         ResourceLocation var8 = null;
         UUID var9 = null;
         int var10 = 0;
         int var11 = 0;
         long var12 = 0L;
         long var14 = 0L;
         long var16 = 0L;
         long var18 = 0L;
         VehicleGeometricZeroWireStatus var20 = null;
         Integer var21 = null;
         Double var22 = null;
         Double var23 = null;
         int var24 = 0;
         long var25 = 0L;
         CompositeDecoder var27 = decoder.beginStructure(var2);
         KSerializer[] var28 = VehicleGeometricZeroDistanceAckMessage.$childSerializers;
         if (var27.decodeSequentially()) {
            var6 = var27.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var27.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var27.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (UUID)var27.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)UUIDSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = var27.decodeIntElement(var2, 4);
            var5 |= 16;
            var11 = var27.decodeIntElement(var2, 5);
            var5 |= 32;
            var12 = var27.decodeLongElement(var2, 6);
            var5 |= 64;
            var14 = var27.decodeLongElement(var2, 7);
            var5 |= 128;
            var16 = var27.decodeLongElement(var2, 8);
            var5 |= 256;
            var18 = var27.decodeLongElement(var2, 9);
            var5 |= 512;
            var20 = (VehicleGeometricZeroWireStatus)var27.decodeSerializableElement(var2, 10, (DeserializationStrategy)var28[10], var20);
            var5 |= 1024;
            var21 = (Integer)var27.decodeNullableSerializableElement(var2, 11, (DeserializationStrategy)IntSerializer.INSTANCE, var21);
            var5 |= 2048;
            var22 = (Double)var27.decodeNullableSerializableElement(var2, 12, (DeserializationStrategy)DoubleSerializer.INSTANCE, var22);
            var5 |= 4096;
            var23 = (Double)var27.decodeNullableSerializableElement(var2, 13, (DeserializationStrategy)DoubleSerializer.INSTANCE, var23);
            var5 |= 8192;
            var24 = var27.decodeIntElement(var2, 14);
            var5 |= 16384;
            var25 = var27.decodeLongElement(var2, 15);
            var5 |= 32768;
         } else {
            while (var3) {
               int var4 = var27.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var27.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var27.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var27.decodeSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (UUID)var27.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)UUIDSerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var27.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var27.decodeIntElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = var27.decodeLongElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var14 = var27.decodeLongElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var16 = var27.decodeLongElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var18 = var27.decodeLongElement(var2, 9);
                     var5 |= 512;
                     break;
                  case 10:
                     var20 = (VehicleGeometricZeroWireStatus)var27.decodeSerializableElement(var2, 10, (DeserializationStrategy)var28[10], var20);
                     var5 |= 1024;
                     break;
                  case 11:
                     var21 = (Integer)var27.decodeNullableSerializableElement(var2, 11, (DeserializationStrategy)IntSerializer.INSTANCE, var21);
                     var5 |= 2048;
                     break;
                  case 12:
                     var22 = (Double)var27.decodeNullableSerializableElement(var2, 12, (DeserializationStrategy)DoubleSerializer.INSTANCE, var22);
                     var5 |= 4096;
                     break;
                  case 13:
                     var23 = (Double)var27.decodeNullableSerializableElement(var2, 13, (DeserializationStrategy)DoubleSerializer.INSTANCE, var23);
                     var5 |= 8192;
                     break;
                  case 14:
                     var24 = var27.decodeIntElement(var2, 14);
                     var5 |= 16384;
                     break;
                  case 15:
                     var25 = var27.decodeLongElement(var2, 15);
                     var5 |= 32768;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var27.endStructure(var2);
         return new VehicleGeometricZeroDistanceAckMessage(
            var5, var6, var7, var8, var9, var10, var11, var12, var14, var16, var18, var20, var21, var22, var23, var24, var25, null
         );
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = VehicleGeometricZeroDistanceAckMessage.$childSerializers;
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            UUIDSerializer.INSTANCE,
            ResourceLocationSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(UUIDSerializer.INSTANCE),
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            var1[10],
            BuiltinSerializersKt.getNullable((KSerializer)IntSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable((KSerializer)DoubleSerializer.INSTANCE),
            IntSerializer.INSTANCE,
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
         this.serialize(encoder, (VehicleGeometricZeroDistanceAckMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.VehicleGeometricZeroDistanceAckMessage", INSTANCE, 16
         );
         var0.addElement("vehicleId", false);
         var0.addElement("vehicleUuid", false);
         var0.addElement("dimension", false);
         var0.addElement("operatorUuid", false);
         var0.addElement("seatIndex", false);
         var0.addElement("selectedWeaponIndex", false);
         var0.addElement("requestSequence", false);
         var0.addElement("revision", false);
         var0.addElement("contextEpoch", false);
         var0.addElement("authoritativeServerTick", false);
         var0.addElement("status", false);
         var0.addElement("distanceBlocks", false);
         var0.addElement("measuredRangeBlocks", false);
         var0.addElement("elevationOffsetDegrees", false);
         var0.addElement("sourceTransformSequence", false);
         var0.addElement("sourceTransformServerTick", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleGeometricZeroDistanceAckMessage> serializer() {
         return (KSerializer<VehicleGeometricZeroDistanceAckMessage>)VehicleGeometricZeroDistanceAckMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
