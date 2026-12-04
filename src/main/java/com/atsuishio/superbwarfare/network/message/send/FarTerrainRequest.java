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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FarTerrainRequest extends ServerPacketPayload {
   @NotNull
   public static final FarTerrainRequest.Companion Companion = new FarTerrainRequest.Companion(null);
   @NotNull
   private final String token;
   @NotNull
   private final String dimension;
   private final int viewChunks;
   private final boolean enabled;
   @NotNull
   private final List<String> visibleVehicles;
   private final double cameraOffsetX;
   private final double cameraOffsetZ;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public FarTerrainRequest(
      @NotNull String token,
      @NotNull String dimension,
      int viewChunks,
      boolean enabled,
      @NotNull List<String> visibleVehicles,
      double cameraOffsetX,
      double cameraOffsetZ
   ) {
      Intrinsics.checkNotNullParameter(token, "token");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(visibleVehicles, "visibleVehicles");
      super();
      this.token = token;
      this.dimension = dimension;
      this.viewChunks = viewChunks;
      this.enabled = enabled;
      this.visibleVehicles = visibleVehicles;
      this.cameraOffsetX = cameraOffsetX;
      this.cameraOffsetZ = cameraOffsetZ;
   }

   // $VF: synthetic method
   public FarTerrainRequest(String var1, String var2, int var3, boolean var4, List var5, double var6, double var8, int var10, DefaultConstructorMarker var11) {
      if ((var10 & 16) != 0) {
         var5 = CollectionsKt.emptyList();
      }

      if ((var10 & 32) != 0) {
         var6 = 0.0;
      }

      if ((var10 & 64) != 0) {
         var8 = 0.0;
      }

      this(var1, var2, var3, var4, var5, var6, var8);
   }

   @NotNull
   public final String getToken() {
      return this.token;
   }

   @NotNull
   public final String getDimension() {
      return this.dimension;
   }

   public final int getViewChunks() {
      return this.viewChunks;
   }

   public final boolean getEnabled() {
      return this.enabled;
   }

   @NotNull
   public final List<String> getVisibleVehicles() {
      return this.visibleVehicles;
   }

   public final double getCameraOffsetX() {
      return this.cameraOffsetX;
   }

   public final double getCameraOffsetZ() {
      return this.cameraOffsetZ;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FarTerrainServer.INSTANCE.request(this.sender($this$handler), this);
   }

   @NotNull
   public final String component1() {
      return this.token;
   }

   @NotNull
   public final String component2() {
      return this.dimension;
   }

   public final int component3() {
      return this.viewChunks;
   }

   public final boolean component4() {
      return this.enabled;
   }

   @NotNull
   public final List<String> component5() {
      return this.visibleVehicles;
   }

   public final double component6() {
      return this.cameraOffsetX;
   }

   public final double component7() {
      return this.cameraOffsetZ;
   }

   @NotNull
   public final FarTerrainRequest copy(
      @NotNull String token,
      @NotNull String dimension,
      int viewChunks,
      boolean enabled,
      @NotNull List<String> visibleVehicles,
      double cameraOffsetX,
      double cameraOffsetZ
   ) {
      Intrinsics.checkNotNullParameter(token, "token");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(visibleVehicles, "visibleVehicles");
      return new FarTerrainRequest(token, dimension, viewChunks, enabled, visibleVehicles, cameraOffsetX, cameraOffsetZ);
   }

   // $VF: synthetic method
   public static FarTerrainRequest copy$default(
      FarTerrainRequest var0, String var1, String var2, int var3, boolean var4, List var5, double var6, double var8, int var10, Object var11
   ) {
      if ((var10 & 1) != 0) {
         var1 = var0.token;
      }

      if ((var10 & 2) != 0) {
         var2 = var0.dimension;
      }

      if ((var10 & 4) != 0) {
         var3 = var0.viewChunks;
      }

      if ((var10 & 8) != 0) {
         var4 = var0.enabled;
      }

      if ((var10 & 16) != 0) {
         var5 = var0.visibleVehicles;
      }

      if ((var10 & 32) != 0) {
         var6 = var0.cameraOffsetX;
      }

      if ((var10 & 64) != 0) {
         var8 = var0.cameraOffsetZ;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var8);
   }

   @NotNull
   @Override
   public String toString() {
      return "FarTerrainRequest(token="
         + this.token
         + ", dimension="
         + this.dimension
         + ", viewChunks="
         + this.viewChunks
         + ", enabled="
         + this.enabled
         + ", visibleVehicles="
         + this.visibleVehicles
         + ", cameraOffsetX="
         + this.cameraOffsetX
         + ", cameraOffsetZ="
         + this.cameraOffsetZ
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.token.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Integer.hashCode(this.viewChunks);
      result = result * 31 + Boolean.hashCode(this.enabled);
      result = result * 31 + this.visibleVehicles.hashCode();
      result = result * 31 + Double.hashCode(this.cameraOffsetX);
      return result * 31 + Double.hashCode(this.cameraOffsetZ);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarTerrainRequest var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.token, var2.token)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.viewChunks != var2.viewChunks) {
         return false;
      } else if (this.enabled != var2.enabled) {
         return false;
      } else if (!Intrinsics.areEqual(this.visibleVehicles, var2.visibleVehicles)) {
         return false;
      } else {
         return Double.compare(this.cameraOffsetX, var2.cameraOffsetX) != 0 ? false : Double.compare(this.cameraOffsetZ, var2.cameraOffsetZ) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FarTerrainRequest self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeStringElement(serialDesc, 0, self.token);
      output.encodeStringElement(serialDesc, 1, self.dimension);
      output.encodeIntElement(serialDesc, 2, self.viewChunks);
      output.encodeBooleanElement(serialDesc, 3, self.enabled);
      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : !Intrinsics.areEqual(self.visibleVehicles, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)var3[4], self.visibleVehicles);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : Double.compare(self.cameraOffsetX, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 5, self.cameraOffsetX);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : Double.compare(self.cameraOffsetZ, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 6, self.cameraOffsetZ);
      }
   }

   // $VF: synthetic method
   public FarTerrainRequest(
      int seen0,
      String token,
      String dimension,
      int viewChunks,
      boolean enabled,
      List visibleVehicles,
      double cameraOffsetX,
      double cameraOffsetZ,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (15 != (15 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 15, FarTerrainRequest.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.token = token;
      this.dimension = dimension;
      this.viewChunks = viewChunks;
      this.enabled = enabled;
      if ((seen0 & 16) == 0) {
         this.visibleVehicles = CollectionsKt.emptyList();
      } else {
         this.visibleVehicles = visibleVehicles;
      }

      if ((seen0 & 32) == 0) {
         this.cameraOffsetX = 0.0;
      } else {
         this.cameraOffsetX = cameraOffsetX;
      }

      if ((seen0 & 64) == 0) {
         this.cameraOffsetZ = 0.0;
      } else {
         this.cameraOffsetZ = cameraOffsetZ;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, null, null, null, new ArrayListSerializer((KSerializer)StringSerializer.INSTANCE), null, null};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FarTerrainRequest> {
      @NotNull
      public static final FarTerrainRequest.$serializer INSTANCE = new FarTerrainRequest.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FarTerrainRequest value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FarTerrainRequest.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FarTerrainRequest deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         int var8 = 0;
         boolean var9 = false;
         List var10 = null;
         double var11 = 0.0;
         double var13 = 0.0;
         CompositeDecoder var15 = decoder.beginStructure(var2);
         KSerializer[] var16 = FarTerrainRequest.$childSerializers;
         if (var15.decodeSequentially()) {
            var6 = var15.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var15.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = var15.decodeIntElement(var2, 2);
            var5 |= 4;
            var9 = var15.decodeBooleanElement(var2, 3);
            var5 |= 8;
            var10 = (List)var15.decodeSerializableElement(var2, 4, (DeserializationStrategy)var16[4], var10);
            var5 |= 16;
            var11 = var15.decodeDoubleElement(var2, 5);
            var5 |= 32;
            var13 = var15.decodeDoubleElement(var2, 6);
            var5 |= 64;
         } else {
            while (var3) {
               int var4 = var15.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var15.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var15.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var15.decodeIntElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var15.decodeBooleanElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (List)var15.decodeSerializableElement(var2, 4, (DeserializationStrategy)var16[4], var10);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var15.decodeDoubleElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var13 = var15.decodeDoubleElement(var2, 6);
                     var5 |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var15.endStructure(var2);
         return new FarTerrainRequest(var5, var6, var7, var8, var9, var10, var11, var13, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = FarTerrainRequest.$childSerializers;
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            var1[4],
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FarTerrainRequest)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.FarTerrainRequest", INSTANCE, 7
         );
         var0.addElement("token", false);
         var0.addElement("dimension", false);
         var0.addElement("viewChunks", false);
         var0.addElement("enabled", false);
         var0.addElement("visibleVehicles", true);
         var0.addElement("cameraOffsetX", true);
         var0.addElement("cameraOffsetZ", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FarTerrainRequest> serializer() {
         return (KSerializer<FarTerrainRequest>)FarTerrainRequest.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
