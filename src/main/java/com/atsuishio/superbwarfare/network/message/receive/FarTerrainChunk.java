package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.FarTerrainClient;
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
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FarTerrainChunk extends ClientPacketPayload {
   @NotNull
   public static final FarTerrainChunk.Companion Companion = new FarTerrainChunk.Companion(null);
   @NotNull
   private final String token;
   @NotNull
   private final String dimension;
   private final long revision;
   private final long chunk;
   @NotNull
   private final byte[] data;

   public FarTerrainChunk(@NotNull String token, @NotNull String dimension, long revision, long chunk, @NotNull byte[] data) {
      Intrinsics.checkNotNullParameter(token, "token");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(data, "data");
      super();
      this.token = token;
      this.dimension = dimension;
      this.revision = revision;
      this.chunk = chunk;
      this.data = data;
   }

   @NotNull
   public final String getToken() {
      return this.token;
   }

   @NotNull
   public final String getDimension() {
      return this.dimension;
   }

   public final long getRevision() {
      return this.revision;
   }

   public final long getChunk() {
      return this.chunk;
   }

   @NotNull
   public final byte[] getData() {
      return this.data;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Serializable(with = FarTerrainBytes.class)
   public static void getData$annotations() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FarTerrainClient.INSTANCE.receive(this);
   }

   @NotNull
   public final String component1() {
      return this.token;
   }

   @NotNull
   public final String component2() {
      return this.dimension;
   }

   public final long component3() {
      return this.revision;
   }

   public final long component4() {
      return this.chunk;
   }

   @NotNull
   public final byte[] component5() {
      return this.data;
   }

   @NotNull
   public final FarTerrainChunk copy(@NotNull String token, @NotNull String dimension, long revision, long chunk, @NotNull byte[] data) {
      Intrinsics.checkNotNullParameter(token, "token");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(data, "data");
      return new FarTerrainChunk(token, dimension, revision, chunk, data);
   }

   // $VF: synthetic method
   public static FarTerrainChunk copy$default(FarTerrainChunk var0, String var1, String var2, long var3, long var5, byte[] var7, int var8, Object var9) {
      if ((var8 & 1) != 0) {
         var1 = var0.token;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.dimension;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.revision;
      }

      if ((var8 & 8) != 0) {
         var5 = var0.chunk;
      }

      if ((var8 & 16) != 0) {
         var7 = var0.data;
      }

      return var0.copy(var1, var2, var3, var5, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "FarTerrainChunk(token="
         + this.token
         + ", dimension="
         + this.dimension
         + ", revision="
         + this.revision
         + ", chunk="
         + this.chunk
         + ", data="
         + Arrays.toString(this.data)
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.token.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Long.hashCode(this.revision);
      result = result * 31 + Long.hashCode(this.chunk);
      return result * 31 + Arrays.hashCode(this.data);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarTerrainChunk var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.token, var2.token)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.revision != var2.revision) {
         return false;
      } else {
         return this.chunk != var2.chunk ? false : Intrinsics.areEqual(this.data, var2.data);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FarTerrainChunk self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeStringElement(serialDesc, 0, self.token);
      output.encodeStringElement(serialDesc, 1, self.dimension);
      output.encodeLongElement(serialDesc, 2, self.revision);
      output.encodeLongElement(serialDesc, 3, self.chunk);
      output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)FarTerrainBytes.INSTANCE, self.data);
   }

   // $VF: synthetic method
   public FarTerrainChunk(
      int seen0, String token, String dimension, long revision, long chunk, byte[] data, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (31 != (31 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 31, FarTerrainChunk.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.token = token;
      this.dimension = dimension;
      this.revision = revision;
      this.chunk = chunk;
      this.data = data;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FarTerrainChunk> {
      @NotNull
      public static final FarTerrainChunk.$serializer INSTANCE = new FarTerrainChunk.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FarTerrainChunk value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FarTerrainChunk.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FarTerrainChunk deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         long var8 = 0L;
         long var10 = 0L;
         byte[] var12 = null;
         CompositeDecoder var13 = decoder.beginStructure(var2);
         if (var13.decodeSequentially()) {
            var6 = var13.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var13.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = var13.decodeLongElement(var2, 2);
            var5 |= 4;
            var10 = var13.decodeLongElement(var2, 3);
            var5 |= 8;
            var12 = (byte[])var13.decodeSerializableElement(var2, 4, (DeserializationStrategy)FarTerrainBytes.INSTANCE, var12);
            var5 |= 16;
         } else {
            while (var3) {
               int var4 = var13.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var13.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var13.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var13.decodeLongElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var10 = var13.decodeLongElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var12 = (byte[])var13.decodeSerializableElement(var2, 4, (DeserializationStrategy)FarTerrainBytes.INSTANCE, var12);
                     var5 |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var13.endStructure(var2);
         return new FarTerrainChunk(var5, var6, var7, var8, var10, var12, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE, StringSerializer.INSTANCE, LongSerializer.INSTANCE, LongSerializer.INSTANCE, FarTerrainBytes.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FarTerrainChunk)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FarTerrainChunk", INSTANCE, 5
         );
         var0.addElement("token", false);
         var0.addElement("dimension", false);
         var0.addElement("revision", false);
         var0.addElement("chunk", false);
         var0.addElement("data", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FarTerrainChunk> serializer() {
         return (KSerializer<FarTerrainChunk>)FarTerrainChunk.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
