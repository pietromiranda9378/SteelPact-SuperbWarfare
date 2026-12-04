package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleSnapshot;
import com.atsuishio.superbwarfare.client.FarVehicleClient;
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
public final class FarVehicleFrameMessage extends ClientPacketPayload {
   @NotNull
   public static final FarVehicleFrameMessage.Companion Companion = new FarVehicleFrameMessage.Companion(null);
   @NotNull
   private final String session;
   @NotNull
   private final String dimension;
   private final long sequence;
   private final long serverTick;
   private final int interval;
   private final int range;
   private final int partIndex;
   private final int partCount;
   @NotNull
   private final List<FarVehicleSnapshot> vehicles;
   @NotNull
   private final String terrainToken;
   private final long terrainRevision;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public FarVehicleFrameMessage(
      @NotNull String session,
      @NotNull String dimension,
      long sequence,
      long serverTick,
      int interval,
      int range,
      int partIndex,
      int partCount,
      @NotNull List<FarVehicleSnapshot> vehicles,
      @NotNull String terrainToken,
      long terrainRevision
   ) {
      Intrinsics.checkNotNullParameter(session, "session");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(vehicles, "vehicles");
      Intrinsics.checkNotNullParameter(terrainToken, "terrainToken");
      super();
      this.session = session;
      this.dimension = dimension;
      this.sequence = sequence;
      this.serverTick = serverTick;
      this.interval = interval;
      this.range = range;
      this.partIndex = partIndex;
      this.partCount = partCount;
      this.vehicles = vehicles;
      this.terrainToken = terrainToken;
      this.terrainRevision = terrainRevision;
   }

   // $VF: synthetic method
   public FarVehicleFrameMessage(
      String var1,
      String var2,
      long var3,
      long var5,
      int var7,
      int var8,
      int var9,
      int var10,
      List var11,
      String var12,
      long var13,
      int var15,
      DefaultConstructorMarker var16
   ) {
      if ((var15 & 512) != 0) {
         var12 = "";
      }

      if ((var15 & 1024) != 0) {
         var13 = -1L;
      }

      this(var1, var2, var3, var5, var7, var8, var9, var10, var11, var12, var13);
   }

   @NotNull
   public final String getSession() {
      return this.session;
   }

   @NotNull
   public final String getDimension() {
      return this.dimension;
   }

   public final long getSequence() {
      return this.sequence;
   }

   public final long getServerTick() {
      return this.serverTick;
   }

   public final int getInterval() {
      return this.interval;
   }

   public final int getRange() {
      return this.range;
   }

   public final int getPartIndex() {
      return this.partIndex;
   }

   public final int getPartCount() {
      return this.partCount;
   }

   @NotNull
   public final List<FarVehicleSnapshot> getVehicles() {
      return this.vehicles;
   }

   @NotNull
   public final String getTerrainToken() {
      return this.terrainToken;
   }

   public final long getTerrainRevision() {
      return this.terrainRevision;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FarVehicleClient.INSTANCE.receive(this);
   }

   @NotNull
   public final String component1() {
      return this.session;
   }

   @NotNull
   public final String component2() {
      return this.dimension;
   }

   public final long component3() {
      return this.sequence;
   }

   public final long component4() {
      return this.serverTick;
   }

   public final int component5() {
      return this.interval;
   }

   public final int component6() {
      return this.range;
   }

   public final int component7() {
      return this.partIndex;
   }

   public final int component8() {
      return this.partCount;
   }

   @NotNull
   public final List<FarVehicleSnapshot> component9() {
      return this.vehicles;
   }

   @NotNull
   public final String component10() {
      return this.terrainToken;
   }

   public final long component11() {
      return this.terrainRevision;
   }

   @NotNull
   public final FarVehicleFrameMessage copy(
      @NotNull String session,
      @NotNull String dimension,
      long sequence,
      long serverTick,
      int interval,
      int range,
      int partIndex,
      int partCount,
      @NotNull List<FarVehicleSnapshot> vehicles,
      @NotNull String terrainToken,
      long terrainRevision
   ) {
      Intrinsics.checkNotNullParameter(session, "session");
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(vehicles, "vehicles");
      Intrinsics.checkNotNullParameter(terrainToken, "terrainToken");
      return new FarVehicleFrameMessage(
         session, dimension, sequence, serverTick, interval, range, partIndex, partCount, vehicles, terrainToken, terrainRevision
      );
   }

   // $VF: synthetic method
   public static FarVehicleFrameMessage copy$default(
      FarVehicleFrameMessage var0,
      String var1,
      String var2,
      long var3,
      long var5,
      int var7,
      int var8,
      int var9,
      int var10,
      List var11,
      String var12,
      long var13,
      int var15,
      Object var16
   ) {
      if ((var15 & 1) != 0) {
         var1 = var0.session;
      }

      if ((var15 & 2) != 0) {
         var2 = var0.dimension;
      }

      if ((var15 & 4) != 0) {
         var3 = var0.sequence;
      }

      if ((var15 & 8) != 0) {
         var5 = var0.serverTick;
      }

      if ((var15 & 16) != 0) {
         var7 = var0.interval;
      }

      if ((var15 & 32) != 0) {
         var8 = var0.range;
      }

      if ((var15 & 64) != 0) {
         var9 = var0.partIndex;
      }

      if ((var15 & 128) != 0) {
         var10 = var0.partCount;
      }

      if ((var15 & 256) != 0) {
         var11 = var0.vehicles;
      }

      if ((var15 & 512) != 0) {
         var12 = var0.terrainToken;
      }

      if ((var15 & 1024) != 0) {
         var13 = var0.terrainRevision;
      }

      return var0.copy(var1, var2, var3, var5, var7, var8, var9, var10, var11, var12, var13);
   }

   @NotNull
   @Override
   public String toString() {
      return "FarVehicleFrameMessage(session="
         + this.session
         + ", dimension="
         + this.dimension
         + ", sequence="
         + this.sequence
         + ", serverTick="
         + this.serverTick
         + ", interval="
         + this.interval
         + ", range="
         + this.range
         + ", partIndex="
         + this.partIndex
         + ", partCount="
         + this.partCount
         + ", vehicles="
         + this.vehicles
         + ", terrainToken="
         + this.terrainToken
         + ", terrainRevision="
         + this.terrainRevision
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.session.hashCode();
      result = result * 31 + this.dimension.hashCode();
      result = result * 31 + Long.hashCode(this.sequence);
      result = result * 31 + Long.hashCode(this.serverTick);
      result = result * 31 + Integer.hashCode(this.interval);
      result = result * 31 + Integer.hashCode(this.range);
      result = result * 31 + Integer.hashCode(this.partIndex);
      result = result * 31 + Integer.hashCode(this.partCount);
      result = result * 31 + this.vehicles.hashCode();
      result = result * 31 + this.terrainToken.hashCode();
      return result * 31 + Long.hashCode(this.terrainRevision);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarVehicleFrameMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.session, var2.session)) {
         return false;
      } else if (!Intrinsics.areEqual(this.dimension, var2.dimension)) {
         return false;
      } else if (this.sequence != var2.sequence) {
         return false;
      } else if (this.serverTick != var2.serverTick) {
         return false;
      } else if (this.interval != var2.interval) {
         return false;
      } else if (this.range != var2.range) {
         return false;
      } else if (this.partIndex != var2.partIndex) {
         return false;
      } else if (this.partCount != var2.partCount) {
         return false;
      } else if (!Intrinsics.areEqual(this.vehicles, var2.vehicles)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.terrainToken, var2.terrainToken) ? false : this.terrainRevision == var2.terrainRevision;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FarVehicleFrameMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeStringElement(serialDesc, 0, self.session);
      output.encodeStringElement(serialDesc, 1, self.dimension);
      output.encodeLongElement(serialDesc, 2, self.sequence);
      output.encodeLongElement(serialDesc, 3, self.serverTick);
      output.encodeIntElement(serialDesc, 4, self.interval);
      output.encodeIntElement(serialDesc, 5, self.range);
      output.encodeIntElement(serialDesc, 6, self.partIndex);
      output.encodeIntElement(serialDesc, 7, self.partCount);
      output.encodeSerializableElement(serialDesc, 8, (SerializationStrategy)var3[8], self.vehicles);
      if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : !Intrinsics.areEqual(self.terrainToken, "")) {
         output.encodeStringElement(serialDesc, 9, self.terrainToken);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 10) ? true : self.terrainRevision != -1L) {
         output.encodeLongElement(serialDesc, 10, self.terrainRevision);
      }
   }

   // $VF: synthetic method
   public FarVehicleFrameMessage(
      int seen0,
      String session,
      String dimension,
      long sequence,
      long serverTick,
      int interval,
      int range,
      int partIndex,
      int partCount,
      List vehicles,
      String terrainToken,
      long terrainRevision,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (511 != (511 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 511, FarVehicleFrameMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.session = session;
      this.dimension = dimension;
      this.sequence = sequence;
      this.serverTick = serverTick;
      this.interval = interval;
      this.range = range;
      this.partIndex = partIndex;
      this.partCount = partCount;
      this.vehicles = vehicles;
      if ((seen0 & 512) == 0) {
         this.terrainToken = "";
      } else {
         this.terrainToken = terrainToken;
      }

      if ((seen0 & 1024) == 0) {
         this.terrainRevision = -1L;
      } else {
         this.terrainRevision = terrainRevision;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null, null, null, null, null, null, null, null, new ArrayListSerializer((KSerializer)FarVehicleSnapshot.$serializer.INSTANCE), null, null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FarVehicleFrameMessage> {
      @NotNull
      public static final FarVehicleFrameMessage.$serializer INSTANCE = new FarVehicleFrameMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FarVehicleFrameMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FarVehicleFrameMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FarVehicleFrameMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         long var8 = 0L;
         long var10 = 0L;
         int var12 = 0;
         int var13 = 0;
         int var14 = 0;
         int var15 = 0;
         List var16 = null;
         String var17 = null;
         long var18 = 0L;
         CompositeDecoder var20 = decoder.beginStructure(var2);
         KSerializer[] var21 = FarVehicleFrameMessage.$childSerializers;
         if (var20.decodeSequentially()) {
            var6 = var20.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var20.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = var20.decodeLongElement(var2, 2);
            var5 |= 4;
            var10 = var20.decodeLongElement(var2, 3);
            var5 |= 8;
            var12 = var20.decodeIntElement(var2, 4);
            var5 |= 16;
            var13 = var20.decodeIntElement(var2, 5);
            var5 |= 32;
            var14 = var20.decodeIntElement(var2, 6);
            var5 |= 64;
            var15 = var20.decodeIntElement(var2, 7);
            var5 |= 128;
            var16 = (List)var20.decodeSerializableElement(var2, 8, (DeserializationStrategy)var21[8], var16);
            var5 |= 256;
            var17 = var20.decodeStringElement(var2, 9);
            var5 |= 512;
            var18 = var20.decodeLongElement(var2, 10);
            var5 |= 1024;
         } else {
            while (var3) {
               int var4 = var20.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var20.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var20.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var20.decodeLongElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var10 = var20.decodeLongElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var12 = var20.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var13 = var20.decodeIntElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var14 = var20.decodeIntElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var15 = var20.decodeIntElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var16 = (List)var20.decodeSerializableElement(var2, 8, (DeserializationStrategy)var21[8], var16);
                     var5 |= 256;
                     break;
                  case 9:
                     var17 = var20.decodeStringElement(var2, 9);
                     var5 |= 512;
                     break;
                  case 10:
                     var18 = var20.decodeLongElement(var2, 10);
                     var5 |= 1024;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var20.endStructure(var2);
         return new FarVehicleFrameMessage(var5, var6, var7, var8, var10, var12, var13, var14, var15, var16, var17, var18, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = FarVehicleFrameMessage.$childSerializers;
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            LongSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            var1[8],
            StringSerializer.INSTANCE,
            LongSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FarVehicleFrameMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FarVehicleFrameMessage", INSTANCE, 11
         );
         var0.addElement("session", false);
         var0.addElement("dimension", false);
         var0.addElement("sequence", false);
         var0.addElement("serverTick", false);
         var0.addElement("interval", false);
         var0.addElement("range", false);
         var0.addElement("partIndex", false);
         var0.addElement("partCount", false);
         var0.addElement("vehicles", false);
         var0.addElement("terrainToken", true);
         var0.addElement("terrainRevision", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FarVehicleFrameMessage> serializer() {
         return (KSerializer<FarVehicleFrameMessage>)FarVehicleFrameMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
