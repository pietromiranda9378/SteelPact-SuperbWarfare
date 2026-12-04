package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializationException;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.descriptors.SerialDescriptorsKt;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import org.jetbrains.annotations.NotNull;

public final class NativeProjectileEventRecords implements KSerializer<List<? extends ClientPacketPayload>> {
   @NotNull
   public static final NativeProjectileEventRecords INSTANCE = new NativeProjectileEventRecords();
   @NotNull
   private static final SerialDescriptor descriptor = SerialDescriptorsKt.buildClassSerialDescriptor$default(
      "NativeProjectileEventRecords", new SerialDescriptor[0], null, 4, null
   );

   private NativeProjectileEventRecords() {
   }

   @NotNull
   public SerialDescriptor getDescriptor() {
      return descriptor;
   }

   public void serialize(@NotNull Encoder encoder, @NotNull List<? extends ClientPacketPayload> value) {
      Intrinsics.checkNotNullParameter(encoder, "encoder");
      Intrinsics.checkNotNullParameter(value, "value");
      int var3 = value.size();
      if (2 <= var3 ? var3 >= 65 : true) {
         String var7 = "Failed requirement.";
         throw new IllegalArgumentException(var7.toString());
      } else {
         encoder.encodeInt(value.size());

         for (ClientPacketPayload record : value) {
            if (record instanceof ClientMotionSyncMessage) {
               encoder.encodeByte((byte)3);
               encoder.encodeSerializableValue((SerializationStrategy)ClientMotionSyncMessage.Companion.serializer(), record);
            } else if (record instanceof ProjectileImpactPointMessage) {
               encoder.encodeByte((byte)92);
               encoder.encodeSerializableValue((SerializationStrategy)ProjectileImpactPointMessage.Companion.serializer(), record);
            } else if (record instanceof ProjectileContactWithdrawnMessage) {
               encoder.encodeByte((byte)94);
               encoder.encodeSerializableValue((SerializationStrategy)ProjectileContactWithdrawnMessage.Companion.serializer(), record);
            } else {
               if (!(record instanceof ProjectileVisualContinuationMessage)) {
                  throw new SerializationException("Unsupported native projectile event " + record.getClass().getName());
               }

               encoder.encodeByte((byte)96);
               encoder.encodeSerializableValue((SerializationStrategy)ProjectileVisualContinuationMessage.Companion.serializer(), record);
            }
         }
      }
   }

   @NotNull
   public List<ClientPacketPayload> deserialize(@NotNull Decoder decoder) {
      Intrinsics.checkNotNullParameter(decoder, "decoder");
      int count = decoder.decodeInt();
      if (2 <= count ? count >= 65 : true) {
         throw new SerializationException("Invalid native projectile event count " + count);
      } else {
         ArrayList var3 = new ArrayList(count);

         for (int var4 = 0; var4 < count; var4++) {
            int $i$a$_List_NativeProjectileEventRecords$deserialize$1 = 0;
            int tag = decoder.decodeByte();

            var3.add(
               switch (tag) {
                  case 3 -> (ClientPacketPayload)decoder.decodeSerializableValue((DeserializationStrategy)ClientMotionSyncMessage.Companion.serializer());
                  case 92 -> (ClientPacketPayload)decoder.decodeSerializableValue((DeserializationStrategy)ProjectileImpactPointMessage.Companion.serializer());
                  case 94 -> (ClientPacketPayload)decoder.decodeSerializableValue(
                     (DeserializationStrategy)ProjectileContactWithdrawnMessage.Companion.serializer()
                  );
                  case 96 -> (ClientPacketPayload)decoder.decodeSerializableValue(
                     (DeserializationStrategy)ProjectileVisualContinuationMessage.Companion.serializer()
                  );
                  default -> throw new SerializationException("Unknown native projectile event tag " + tag);
               }
            );
         }

         return var3;
      }
   }

   // $VF: synthetic method
   // $VF: bridge method
   public void serialize(Encoder encoder, Object value) {
      this.serialize(encoder, (List<? extends ClientPacketPayload>)value);
   }

   // $VF: synthetic method
   // $VF: bridge method
   public Object deserialize(Decoder decoder) {
      return this.deserialize(decoder);
   }
}
