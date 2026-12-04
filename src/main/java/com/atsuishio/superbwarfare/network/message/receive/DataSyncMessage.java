package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.CompressedStringSerializer;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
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
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class DataSyncMessage extends ClientPacketPayload {
   @NotNull
   public static final DataSyncMessage.Companion Companion = new DataSyncMessage.Companion(null);
   @NotNull
   private final String path;
   @NotNull
   private final String jsonData;
   @NotNull
   public static final String CHUNK_MARKER = "#chunk/";
   public static final int MAX_SYNC_CHUNKS = 128;

   public DataSyncMessage(@NotNull String path, @NotNull String jsonData) {
      Intrinsics.checkNotNullParameter(path, "path");
      Intrinsics.checkNotNullParameter(jsonData, "jsonData");
      super();
      this.path = path;
      this.jsonData = jsonData;
   }

   @NotNull
   public final String getPath() {
      return this.path;
   }

   @NotNull
   public final String getJsonData() {
      return this.jsonData;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");

      try {
         DataSyncMessageKt.applyDataSync(this.path, this.jsonData);
      } catch (Exception var3) {
         Mod.LOGGER.error("Superb Warfare could not apply the server's {} data; disconnecting", this.path, var3);
         Connection var10000 = ((Context)$this$handler.get()).getNetworkManager();
         String var10001 = this.path;
         String var10002 = var3.getMessage();
         if (var10002 == null) {
            var10002 = var3.getClass().getSimpleName();
         }

         var10000.disconnect(
            (Component)Component.literal("Superb Warfare could not apply the server's " + var10001 + " data: " + var10002 + ". See the client log.")
         );
      }
   }

   @NotNull
   public final String component1() {
      return this.path;
   }

   @NotNull
   public final String component2() {
      return this.jsonData;
   }

   @NotNull
   public final DataSyncMessage copy(@NotNull String path, @NotNull String jsonData) {
      Intrinsics.checkNotNullParameter(path, "path");
      Intrinsics.checkNotNullParameter(jsonData, "jsonData");
      return new DataSyncMessage(path, jsonData);
   }

   // $VF: synthetic method
   public static DataSyncMessage copy$default(DataSyncMessage var0, String var1, String var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.path;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.jsonData;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "DataSyncMessage(path=" + this.path + ", jsonData=" + this.jsonData + ")";
   }

   @Override
   public int hashCode() {
      int result = this.path.hashCode();
      return result * 31 + this.jsonData.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DataSyncMessage var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.path, var2.path) ? false : Intrinsics.areEqual(this.jsonData, var2.jsonData);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(DataSyncMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeStringElement(serialDesc, 0, self.path);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)CompressedStringSerializer.INSTANCE, self.jsonData);
   }

   // $VF: synthetic method
   public DataSyncMessage(int seen0, String path, String jsonData, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, DataSyncMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.path = path;
      this.jsonData = jsonData;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<DataSyncMessage> {
      @NotNull
      public static final DataSyncMessage.$serializer INSTANCE = new DataSyncMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull DataSyncMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         DataSyncMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final DataSyncMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = (String)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)CompressedStringSerializer.INSTANCE, var7);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (String)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)CompressedStringSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new DataSyncMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, CompressedStringSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (DataSyncMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.DataSyncMessage", INSTANCE, 2
         );
         var0.addElement("path", false);
         var0.addElement("jsonData", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final String chunkPath$superbwarfare(@NotNull String directory, long syncId, int index, int total) {
         Intrinsics.checkNotNullParameter(directory, "directory");
         if (StringsKt.contains$default(directory, "#chunk/", false, 2, null)) {
            int $i$a$-require-DataSyncMessage$Companion$chunkPath$1 = 0;
            String var11 = "Data directory '" + directory + "' must not contain '#chunk/'";
            throw new IllegalArgumentException(var11.toString());
         } else if (2 <= total ? total >= 129 : true) {
            int $i$a$-require-DataSyncMessage$Companion$chunkPath$2 = 0;
            String var9 = "Invalid data sync chunk total " + total + " for '" + directory + "'";
            throw new IllegalArgumentException(var9.toString());
         } else if (0 <= index ? index >= total : true) {
            int $i$a$-require-DataSyncMessage$Companion$chunkPath$3 = 0;
            String var7 = "Invalid data sync chunk index " + index + "/" + total + " for '" + directory + "'";
            throw new IllegalArgumentException(var7.toString());
         } else {
            return directory + "#chunk/" + syncId + "/" + index + "/" + total;
         }
      }

      @NotNull
      public final KSerializer<DataSyncMessage> serializer() {
         return (KSerializer<DataSyncMessage>)DataSyncMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
