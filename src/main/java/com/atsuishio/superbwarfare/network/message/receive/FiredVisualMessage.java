package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.weapon.FiredVisualProviders;
import com.atsuishio.superbwarfare.api.weapon.FiredVisualRecord;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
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
public final class FiredVisualMessage extends ClientPacketPayload {
   @NotNull
   public static final FiredVisualMessage.Companion Companion = new FiredVisualMessage.Companion(null);
   @NotNull
   private final FiredVisualRecord record;

   public FiredVisualMessage(@NotNull FiredVisualRecord record) {
      Intrinsics.checkNotNullParameter(record, "record");
      super();
      this.record = record;
   }

   @NotNull
   public final FiredVisualRecord getRecord() {
      return this.record;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FiredVisualProviders.dispatch(this.record);
   }

   @NotNull
   public final FiredVisualRecord component1() {
      return this.record;
   }

   @NotNull
   public final FiredVisualMessage copy(@NotNull FiredVisualRecord record) {
      Intrinsics.checkNotNullParameter(record, "record");
      return new FiredVisualMessage(record);
   }

   // $VF: synthetic method
   public static FiredVisualMessage copy$default(FiredVisualMessage var0, FiredVisualRecord var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.record;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "FiredVisualMessage(record=" + this.record + ")";
   }

   @Override
   public int hashCode() {
      return this.record.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof FiredVisualMessage var2) ? false : Intrinsics.areEqual(this.record, var2.record);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FiredVisualMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)FiredVisualRecord.$serializer.INSTANCE, self.record);
   }

   // $VF: synthetic method
   public FiredVisualMessage(int seen0, FiredVisualRecord record, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, FiredVisualMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.record = record;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FiredVisualMessage> {
      @NotNull
      public static final FiredVisualMessage.$serializer INSTANCE = new FiredVisualMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FiredVisualMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FiredVisualMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FiredVisualMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         FiredVisualRecord var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = (FiredVisualRecord)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)FiredVisualRecord.$serializer.INSTANCE, var6);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (FiredVisualRecord)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)FiredVisualRecord.$serializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new FiredVisualMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{FiredVisualRecord.$serializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FiredVisualMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FiredVisualMessage", INSTANCE, 1
         );
         var0.addElement("record", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FiredVisualMessage> serializer() {
         return (KSerializer<FiredVisualMessage>)FiredVisualMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
