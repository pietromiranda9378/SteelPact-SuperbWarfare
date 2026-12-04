package com.atsuishio.superbwarfare.network.message.receive;

import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.descriptors.SerialDescriptorsKt;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LongSerializer;
import org.jetbrains.annotations.NotNull;

final class ContainerDataPairSerializer implements KSerializer<ContainerDataMessage.Pair> {
   @NotNull
   public static final ContainerDataPairSerializer INSTANCE = new ContainerDataPairSerializer();
   @NotNull
   private static final SerialDescriptor descriptor = SerialDescriptorsKt.buildClassSerialDescriptor(
      "ContainerDataPair", new SerialDescriptor[0], ContainerDataPairSerializer::descriptor$lambda$0
   );

   private ContainerDataPairSerializer() {
   }

   @NotNull
   public SerialDescriptor getDescriptor() {
      return descriptor;
   }

   public void serialize(@NotNull Encoder encoder, @NotNull ContainerDataMessage.Pair value) {
      Intrinsics.checkNotNullParameter(encoder, "encoder");
      Intrinsics.checkNotNullParameter(value, "value");
      encoder.encodeInt(value.getId());
      encoder.encodeLong(value.getData());
   }

   @NotNull
   public ContainerDataMessage.Pair deserialize(@NotNull Decoder decoder) {
      Intrinsics.checkNotNullParameter(decoder, "decoder");
      return new ContainerDataMessage.Pair(decoder.decodeInt(), decoder.decodeLong());
   }

   private static final Unit descriptor$lambda$0(ClassSerialDescriptorBuilder $this$buildClassSerialDescriptor) {
      Intrinsics.checkNotNullParameter($this$buildClassSerialDescriptor, "$this$buildClassSerialDescriptor");
      String elementName$iv = "id";
      List annotations$iv = CollectionsKt.emptyList();
      boolean isOptional$iv = false;
      int $i$f$element = 0;
      SerialDescriptor descriptor$iv = IntSerializer.INSTANCE.getDescriptor();
      $this$buildClassSerialDescriptor.element(elementName$iv, descriptor$iv, annotations$iv, isOptional$iv);
      elementName$iv = "data";
      annotations$iv = CollectionsKt.emptyList();
      isOptional$iv = false;
      $i$f$element = 0;
      descriptor$iv = LongSerializer.INSTANCE.getDescriptor();
      $this$buildClassSerialDescriptor.element(elementName$iv, descriptor$iv, annotations$iv, isOptional$iv);
      return Unit.INSTANCE;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void serialize(Encoder encoder, Object value) {
      this.serialize(encoder, (ContainerDataMessage.Pair)value);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object deserialize(Decoder decoder) {
      return this.deserialize(decoder);
   }
}
