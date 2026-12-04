package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import org.jetbrains.annotations.NotNull;

final class DamageTypeResourceKeySerializer implements KSerializer<ResourceKey<DamageType>> {
   @NotNull
   public static final DamageTypeResourceKeySerializer INSTANCE = new DamageTypeResourceKeySerializer();
   @NotNull
   private static final SerialDescriptor descriptor = ResourceLocationSerializer.INSTANCE.getDescriptor();

   private DamageTypeResourceKeySerializer() {
   }

   @NotNull
   public SerialDescriptor getDescriptor() {
      return descriptor;
   }

   public void serialize(@NotNull Encoder encoder, @NotNull ResourceKey<DamageType> value) {
      Intrinsics.checkNotNullParameter(encoder, "encoder");
      Intrinsics.checkNotNullParameter(value, "value");
      SerializationStrategy var10001 = (SerializationStrategy)ResourceLocationSerializer.INSTANCE;
      ResourceLocation var10002 = value.location();
      Intrinsics.checkNotNull(var10002);
      encoder.encodeSerializableValue(var10001, var10002);
   }

   @NotNull
   public ResourceKey<DamageType> deserialize(@NotNull Decoder decoder) {
      Intrinsics.checkNotNullParameter(decoder, "decoder");
      ResourceKey var10000 = ResourceKey.create(
         Registries.DAMAGE_TYPE, (ResourceLocation)decoder.decodeSerializableValue((DeserializationStrategy)ResourceLocationSerializer.INSTANCE)
      );
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      return var10000;
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void serialize(Encoder encoder, Object value) {
      this.serialize(encoder, (ResourceKey<DamageType>)value);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object deserialize(Decoder decoder) {
      return this.deserialize(decoder);
   }
}
