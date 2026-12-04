package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.event.ClientEventHandler;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData;
import java.util.Set;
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
import kotlinx.serialization.internal.LinkedHashSetSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class TDMSyncMessage extends ClientPacketPayload {
   @NotNull
   public static final TDMSyncMessage.Companion Companion = new TDMSyncMessage.Companion(null);
   @JvmField
   @NotNull
   public final Set<String> data;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public TDMSyncMessage(@NotNull Set<String> data) {
      Intrinsics.checkNotNullParameter(data, "data");
      super();
      this.data = data;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientEventHandler.tdmSavedData = new TDMSavedData(this.data);
   }

   @NotNull
   public final Set<String> component1() {
      return this.data;
   }

   @NotNull
   public final TDMSyncMessage copy(@NotNull Set<String> data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return new TDMSyncMessage(data);
   }

   // $VF: synthetic method
   public static TDMSyncMessage copy$default(TDMSyncMessage var0, Set var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.data;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "TDMSyncMessage(data=" + this.data + ")";
   }

   @Override
   public int hashCode() {
      return this.data.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof TDMSyncMessage var2) ? false : Intrinsics.areEqual(this.data, var2.data);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(TDMSyncMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)var3[0], self.data);
   }

   // $VF: synthetic method
   public TDMSyncMessage(int seen0, Set data, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, TDMSyncMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.data = data;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{new LinkedHashSetSerializer((KSerializer)StringSerializer.INSTANCE)};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<TDMSyncMessage> {
      @NotNull
      public static final TDMSyncMessage.$serializer INSTANCE = new TDMSyncMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull TDMSyncMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         TDMSyncMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final TDMSyncMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         Set var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         KSerializer[] var8 = TDMSyncMessage.$childSerializers;
         if (var7.decodeSequentially()) {
            var6 = (Set)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)var8[0], var6);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (Set)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)var8[0], var6);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new TDMSyncMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = TDMSyncMessage.$childSerializers;
         return new KSerializer[]{var1[0]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (TDMSyncMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.TDMSyncMessage", INSTANCE, 1
         );
         var0.addElement("data", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<TDMSyncMessage> serializer() {
         return (KSerializer<TDMSyncMessage>)TDMSyncMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
