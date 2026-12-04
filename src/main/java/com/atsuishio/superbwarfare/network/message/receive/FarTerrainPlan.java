package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.FarTerrainClient;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import java.util.List;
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
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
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
public final class FarTerrainPlan extends ClientPacketPayload {
   @NotNull
   public static final FarTerrainPlan.Companion Companion = new FarTerrainPlan.Companion(null);
   @NotNull
   private final String token;
   @NotNull
   private final String dimension;
   private final long revision;
   private final int radius;
   @NotNull
   private final List<Long> chunks;
   @NotNull
   private final List<Long> invalidated;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public FarTerrainPlan(
      @NotNull String token, @NotNull String dimension, long revision, int radius, @NotNull List<Long> chunks, @NotNull List<Long> invalidated
   ) {
      Intrinsics.checkNotNullParameter(token, "token");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(chunks, "chunks");
      Intrinsics.checkNotNullParameter(invalidated, "invalidated");
      super();
      this.token = token;
      this.dimension = dimension;
      this.revision = revision;
      this.radius = radius;
      this.chunks = chunks;
      this.invalidated = invalidated;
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

   public final int getRadius() {
      return this.radius;
   }

   @NotNull
   public final List<Long> getChunks() {
      return this.chunks;
   }

   @NotNull
   public final List<Long> getInvalidated() {
      return this.invalidated;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FarTerrainClient.INSTANCE.plan(this);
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

   public final int component4() {
      return this.radius;
   }

   @NotNull
   public final List<Long> component5() {
      return this.chunks;
   }

   @NotNull
   public final List<Long> component6() {
      return this.invalidated;
   }

   @NotNull
   public final FarTerrainPlan copy(
      @NotNull String token, @NotNull String dimension, long revision, int radius, @NotNull List<Long> chunks, @NotNull List<Long> invalidated
   ) {
      Intrinsics.checkNotNullParameter(token, "token");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(chunks, "chunks");
      Intrinsics.checkNotNullParameter(invalidated, "invalidated");
      return new FarTerrainPlan(token, dimension, revision, radius, chunks, invalidated);
   }

   // $VF: synthetic method
   public static FarTerrainPlan copy$default(FarTerrainPlan var0, String var1, String var2, long var3, int var5, List var6, List var7, int var8, Object var9) {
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
         var5 = var0.radius;
      }

      if ((var8 & 16) != 0) {
         var6 = var0.chunks;
      }

      if ((var8 & 32) != 0) {
         var7 = var0.invalidated;
      }

      return var0.copy(var1, var2, var3, var5, var6, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "FarTerrainPlan(token="
         + this.token
         + ", dimension="
         + this.dimension
         + ", revision="
         + this.revision
         + ", radius="
         + this.radius
         + ", chunks="
         + this.chunks
         + ", invalidated="
         + this.invalidated
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.token.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Long.hashCode(this.revision);
      result = result * 31 + Integer.hashCode(this.radius);
      result = result * 31 + this.chunks.hashCode();
      return result * 31 + this.invalidated.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarTerrainPlan var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.token, var2.token)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.revision != var2.revision) {
         return false;
      } else if (this.radius != var2.radius) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.chunks, var2.chunks) ? false : Intrinsics.areEqual(this.invalidated, var2.invalidated);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FarTerrainPlan self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeStringElement(serialDesc, 0, self.token);
      output.encodeStringElement(serialDesc, 1, self.dimension);
      output.encodeLongElement(serialDesc, 2, self.revision);
      output.encodeIntElement(serialDesc, 3, self.radius);
      output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)var3[4], self.chunks);
      output.encodeSerializableElement(serialDesc, 5, (SerializationStrategy)var3[5], self.invalidated);
   }

   // $VF: synthetic method
   public FarTerrainPlan(
      int seen0,
      String token,
      String dimension,
      long revision,
      int radius,
      List chunks,
      List invalidated,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, FarTerrainPlan.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.token = token;
      this.dimension = dimension;
      this.revision = revision;
      this.radius = radius;
      this.chunks = chunks;
      this.invalidated = invalidated;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null, null, null, null, new ArrayListSerializer((KSerializer)LongSerializer.INSTANCE), new ArrayListSerializer((KSerializer)LongSerializer.INSTANCE)
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FarTerrainPlan> {
      @NotNull
      public static final FarTerrainPlan.$serializer INSTANCE = new FarTerrainPlan.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FarTerrainPlan value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FarTerrainPlan.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FarTerrainPlan deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         long var8 = 0L;
         int var10 = 0;
         List var11 = null;
         List var12 = null;
         CompositeDecoder var13 = decoder.beginStructure(var2);
         KSerializer[] var14 = FarTerrainPlan.$childSerializers;
         if (var13.decodeSequentially()) {
            var6 = var13.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var13.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = var13.decodeLongElement(var2, 2);
            var5 |= 4;
            var10 = var13.decodeIntElement(var2, 3);
            var5 |= 8;
            var11 = (List)var13.decodeSerializableElement(var2, 4, (DeserializationStrategy)var14[4], var11);
            var5 |= 16;
            var12 = (List)var13.decodeSerializableElement(var2, 5, (DeserializationStrategy)var14[5], var12);
            var5 |= 32;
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
                     var10 = var13.decodeIntElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var11 = (List)var13.decodeSerializableElement(var2, 4, (DeserializationStrategy)var14[4], var11);
                     var5 |= 16;
                     break;
                  case 5:
                     var12 = (List)var13.decodeSerializableElement(var2, 5, (DeserializationStrategy)var14[5], var12);
                     var5 |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var13.endStructure(var2);
         return new FarTerrainPlan(var5, var6, var7, var8, var10, var11, var12, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = FarTerrainPlan.$childSerializers;
         return new KSerializer[]{StringSerializer.INSTANCE, StringSerializer.INSTANCE, LongSerializer.INSTANCE, IntSerializer.INSTANCE, var1[4], var1[5]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FarTerrainPlan)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FarTerrainPlan", INSTANCE, 6
         );
         var0.addElement("token", false);
         var0.addElement("dimension", false);
         var0.addElement("revision", false);
         var0.addElement("radius", false);
         var0.addElement("chunks", false);
         var0.addElement("invalidated", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FarTerrainPlan> serializer() {
         return (KSerializer<FarTerrainPlan>)FarTerrainPlan.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
