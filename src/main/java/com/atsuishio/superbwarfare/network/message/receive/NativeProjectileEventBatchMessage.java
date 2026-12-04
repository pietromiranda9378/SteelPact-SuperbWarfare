package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.network.PacketFailureLog;
import java.util.List;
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
public final class NativeProjectileEventBatchMessage extends ClientPacketPayload {
   @NotNull
   public static final NativeProjectileEventBatchMessage.Companion Companion = new NativeProjectileEventBatchMessage.Companion(null);
   @NotNull
   private final List<ClientPacketPayload> records;
   public static final int MAX_RECORDS = 64;
   public static final int MAX_WIRE_BYTES = 3073;

   public NativeProjectileEventBatchMessage(@NotNull List<? extends ClientPacketPayload> records) {
      Intrinsics.checkNotNullParameter(records, "records");
      super();
      this.records = records;
      int var2 = this.records.size();
      if (2 <= var2 ? var2 >= 65 : true) {
         String var3 = "Failed requirement.";
         throw new IllegalArgumentException(var3.toString());
      }
   }

   @NotNull
   public final List<ClientPacketPayload> getRecords() {
      return this.records;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Serializable(with = NativeProjectileEventRecords.class)
   public static void getRecords$annotations() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      Supplier context = $this$handler;

      for (ClientPacketPayload record : this.records) {
         try {
            int $i$a$_with_NativeProjectileEventBatchMessage$handler$1 = 0;
            record.handler(context);
         } catch (Throwable var7) {
            PacketFailureLog.INSTANCE.report("client", record, var7);
         }
      }
   }

   @NotNull
   public final List<ClientPacketPayload> component1() {
      return this.records;
   }

   @NotNull
   public final NativeProjectileEventBatchMessage copy(@NotNull List<? extends ClientPacketPayload> records) {
      Intrinsics.checkNotNullParameter(records, "records");
      return new NativeProjectileEventBatchMessage(records);
   }

   // $VF: synthetic method
   public static NativeProjectileEventBatchMessage copy$default(NativeProjectileEventBatchMessage var0, List var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.records;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "NativeProjectileEventBatchMessage(records=" + this.records + ")";
   }

   @Override
   public int hashCode() {
      return this.records.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof NativeProjectileEventBatchMessage var2) ? false : Intrinsics.areEqual(this.records, var2.records);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(NativeProjectileEventBatchMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)NativeProjectileEventRecords.INSTANCE, self.records);
   }

   // $VF: synthetic method
   public NativeProjectileEventBatchMessage(int seen0, List records, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, NativeProjectileEventBatchMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.records = records;
      int var4 = this.records.size();
      if (2 <= var4 ? var4 >= 65 : true) {
         String var5 = "Failed requirement.";
         throw new IllegalArgumentException(var5.toString());
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<NativeProjectileEventBatchMessage> {
      @NotNull
      public static final NativeProjectileEventBatchMessage.$serializer INSTANCE = new NativeProjectileEventBatchMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull NativeProjectileEventBatchMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         NativeProjectileEventBatchMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final NativeProjectileEventBatchMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         List var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = (List)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)NativeProjectileEventRecords.INSTANCE, var6);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (List)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)NativeProjectileEventRecords.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new NativeProjectileEventBatchMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{NativeProjectileEventRecords.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (NativeProjectileEventBatchMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.NativeProjectileEventBatchMessage", INSTANCE, 1
         );
         var0.addElement("records", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<NativeProjectileEventBatchMessage> serializer() {
         return (KSerializer<NativeProjectileEventBatchMessage>)NativeProjectileEventBatchMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
