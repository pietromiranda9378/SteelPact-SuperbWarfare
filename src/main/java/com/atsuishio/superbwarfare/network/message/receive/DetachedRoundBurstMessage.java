package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.DetachedRoundsClient;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import java.util.Arrays;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class DetachedRoundBurstMessage extends ClientPacketPayload {
   @NotNull
   public static final DetachedRoundBurstMessage.Companion Companion = new DetachedRoundBurstMessage.Companion(null);
   @NotNull
   private final byte[] records;
   public static final int MAX_BYTES = 122880;

   public DetachedRoundBurstMessage(@NotNull byte[] records) {
      Intrinsics.checkNotNullParameter(records, "records");
      super();
      this.records = records;
   }

   @NotNull
   public final byte[] getRecords() {
      return this.records;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Serializable(with = DetachedRoundBytes.class)
   public static void getRecords$annotations() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      DetachedRoundsClient.accept(this.records);
   }

   @NotNull
   public final byte[] component1() {
      return this.records;
   }

   @NotNull
   public final DetachedRoundBurstMessage copy(@NotNull byte[] records) {
      Intrinsics.checkNotNullParameter(records, "records");
      return new DetachedRoundBurstMessage(records);
   }

   // $VF: synthetic method
   public static DetachedRoundBurstMessage copy$default(DetachedRoundBurstMessage var0, byte[] var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.records;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "DetachedRoundBurstMessage(records=" + Arrays.toString(this.records) + ")";
   }

   @Override
   public int hashCode() {
      return Arrays.hashCode(this.records);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof DetachedRoundBurstMessage var2) ? false : Intrinsics.areEqual(this.records, var2.records);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(DetachedRoundBurstMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)DetachedRoundBytes.INSTANCE, self.records);
   }

   // $VF: synthetic method
   public DetachedRoundBurstMessage(int seen0, byte[] records, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, DetachedRoundBurstMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.records = records;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<DetachedRoundBurstMessage> {
      @NotNull
      public static final DetachedRoundBurstMessage.$serializer INSTANCE = new DetachedRoundBurstMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull DetachedRoundBurstMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         DetachedRoundBurstMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final DetachedRoundBurstMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         byte[] var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = (byte[])var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)DetachedRoundBytes.INSTANCE, var6);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (byte[])var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)DetachedRoundBytes.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new DetachedRoundBurstMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{DetachedRoundBytes.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (DetachedRoundBurstMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.DetachedRoundBurstMessage", INSTANCE, 1
         );
         var0.addElement("records", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<DetachedRoundBurstMessage> serializer() {
         return (KSerializer<DetachedRoundBurstMessage>)DetachedRoundBurstMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
