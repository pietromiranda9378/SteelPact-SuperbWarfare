package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.serialization.ByteBufDecoder;
import com.atsuishio.superbwarfare.serialization.ByteBufEncoder;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.PrimitiveKind;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.descriptors.SerialDescriptorsKt;
import kotlinx.serialization.descriptors.PrimitiveKind.STRING;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import org.jetbrains.annotations.NotNull;

public final class FarTerrainBytes implements KSerializer<byte[]> {
   @NotNull
   public static final FarTerrainBytes INSTANCE = new FarTerrainBytes();
   @NotNull
   private static final SerialDescriptor descriptor = SerialDescriptorsKt.PrimitiveSerialDescriptor("FarTerrainBytes", (PrimitiveKind)STRING.INSTANCE);

   private FarTerrainBytes() {
   }

   @NotNull
   public SerialDescriptor getDescriptor() {
      return descriptor;
   }

   public void serialize(@NotNull Encoder encoder, @NotNull byte[] value) {
      Intrinsics.checkNotNullParameter(encoder, "encoder");
      Intrinsics.checkNotNullParameter(value, "value");
      ((ByteBufEncoder)encoder).encodeBoundedByteArray(value, 1044480);
   }

   @NotNull
   public byte[] deserialize(@NotNull Decoder decoder) {
      Intrinsics.checkNotNullParameter(decoder, "decoder");
      return ((ByteBufDecoder)decoder).decodeBoundedByteArray(1044480);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void serialize(Encoder encoder, Object value) {
      this.serialize(encoder, (byte[])value);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object deserialize(Decoder decoder) {
      return this.deserialize(decoder);
   }
}
