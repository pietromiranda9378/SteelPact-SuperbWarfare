package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainServer;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.List;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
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
import kotlinx.serialization.internal.ArrayListSerializer;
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
public final class FarTerrainAck extends ServerPacketPayload {
   @NotNull
   public static final FarTerrainAck.Companion Companion = new FarTerrainAck.Companion(null);
   @NotNull
   private final String token;
   @NotNull
   private final String dimension;
   private final long revision;
   @NotNull
   private final List<Long> chunks;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public FarTerrainAck(@NotNull String token, @NotNull String dimension, long revision, @NotNull List<Long> chunks) {
      Intrinsics.checkNotNullParameter(token, "token");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(chunks, "chunks");
      super();
      this.token = token;
      this.dimension = dimension;
      this.revision = revision;
      this.chunks = chunks;
   }

   // $VF: synthetic method
   public FarTerrainAck(String var1, String var2, long var3, List var5, int var6, DefaultConstructorMarker var7) {
      if ((var6 & 8) != 0) {
         var5 = CollectionsKt.emptyList();
      }

      this(var1, var2, var3, var5);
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

   @NotNull
   public final List<Long> getChunks() {
      return this.chunks;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FarTerrainServer.INSTANCE.ack(this.sender($this$handler), this);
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

   @NotNull
   public final List<Long> component4() {
      return this.chunks;
   }

   @NotNull
   public final FarTerrainAck copy(@NotNull String token, @NotNull String dimension, long revision, @NotNull List<Long> chunks) {
      Intrinsics.checkNotNullParameter(token, "token");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(chunks, "chunks");
      return new FarTerrainAck(token, dimension, revision, chunks);
   }

   // $VF: synthetic method
   public static FarTerrainAck copy$default(FarTerrainAck var0, String var1, String var2, long var3, List var5, int var6, Object var7) {
      if ((var6 & 1) != 0) {
         var1 = var0.token;
      }

      if ((var6 & 2) != 0) {
         var2 = var0.dimension;
      }

      if ((var6 & 4) != 0) {
         var3 = var0.revision;
      }

      if ((var6 & 8) != 0) {
         var5 = var0.chunks;
      }

      return var0.copy(var1, var2, var3, var5);
   }

   @NotNull
   @Override
   public String toString() {
      return "FarTerrainAck(token=" + this.token + ", dimension=" + this.dimension + ", revision=" + this.revision + ", chunks=" + this.chunks + ")";
   }

   @Override
   public int hashCode() {
      int result = this.token.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Long.hashCode(this.revision);
      return result * 31 + this.chunks.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarTerrainAck var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.token, var2.token)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else {
         return this.revision != var2.revision ? false : Intrinsics.areEqual(this.chunks, var2.chunks);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FarTerrainAck self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeStringElement(serialDesc, 0, self.token);
      output.encodeStringElement(serialDesc, 1, self.dimension);
      output.encodeLongElement(serialDesc, 2, self.revision);
      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : !Intrinsics.areEqual(self.chunks, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)var3[3], self.chunks);
      }
   }

   // $VF: synthetic method
   public FarTerrainAck(int seen0, String token, String dimension, long revision, List chunks, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, FarTerrainAck.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.token = token;
      this.dimension = dimension;
      this.revision = revision;
      if ((seen0 & 8) == 0) {
         this.chunks = CollectionsKt.emptyList();
      } else {
         this.chunks = chunks;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, null, null, new ArrayListSerializer((KSerializer)LongSerializer.INSTANCE)};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FarTerrainAck> {
      @NotNull
      public static final FarTerrainAck.$serializer INSTANCE = new FarTerrainAck.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FarTerrainAck value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FarTerrainAck.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FarTerrainAck deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         long var8 = 0L;
         List var10 = null;
         CompositeDecoder var11 = decoder.beginStructure(var2);
         KSerializer[] var12 = FarTerrainAck.$childSerializers;
         if (var11.decodeSequentially()) {
            var6 = var11.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var11.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = var11.decodeLongElement(var2, 2);
            var5 |= 4;
            var10 = (List)var11.decodeSerializableElement(var2, 3, (DeserializationStrategy)var12[3], var10);
            var5 |= 8;
         } else {
            while (var3) {
               int var4 = var11.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var11.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var11.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var11.decodeLongElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var10 = (List)var11.decodeSerializableElement(var2, 3, (DeserializationStrategy)var12[3], var10);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var11.endStructure(var2);
         return new FarTerrainAck(var5, var6, var7, var8, var10, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = FarTerrainAck.$childSerializers;
         return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, LongSerializer.INSTANCE, var1[3]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FarTerrainAck)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.FarTerrainAck", INSTANCE, 4
         );
         var0.addElement("token", false);
         var0.addElement("dimension", false);
         var0.addElement("revision", false);
         var0.addElement("chunks", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FarTerrainAck> serializer() {
         return (KSerializer<FarTerrainAck>)FarTerrainAck.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
