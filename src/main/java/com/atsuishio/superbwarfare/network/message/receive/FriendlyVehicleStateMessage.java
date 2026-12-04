package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.renderer.FriendlyVehicleMarker;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import java.util.Collection;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FriendlyVehicleStateMessage extends ClientPacketPayload {
   @NotNull
   public static final FriendlyVehicleStateMessage.Companion Companion = new FriendlyVehicleStateMessage.Companion(null);
   @NotNull
   private final String dimension;
   @NotNull
   private final List<String> vehicles;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public FriendlyVehicleStateMessage(@NotNull String dimension, @NotNull List<String> vehicles) {
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(vehicles, "vehicles");
      super();
      this.dimension = dimension;
      this.vehicles = vehicles;
   }

   @NotNull
   public final String getDimension() {
      return this.dimension;
   }

   @NotNull
   public final List<String> getVehicles() {
      return this.vehicles;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.dimension.length() <= 256 && this.vehicles.size() <= 256) {
         var $this$any$iv = this.vehicles;
         int $i$f$any = 0;
         boolean var10000;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var10000 = false;
         } else {
            label41: {
               for (Object element$iv : $this$any$iv) {
                  String it = (String)element$iv;
                  int $i$a$-any-FriendlyVehicleStateMessage$handler$1 = 0;
                  if (it.length() != 36) {
                     var10000 = true;
                     break label41;
                  }
               }

               var10000 = false;
            }
         }

         if (!var10000) {
            FriendlyVehicleMarker.INSTANCE.receive(this.dimension, this.vehicles);
            return;
         }
      }
   }

   @NotNull
   public final String component1() {
      return this.dimension;
   }

   @NotNull
   public final List<String> component2() {
      return this.vehicles;
   }

   @NotNull
   public final FriendlyVehicleStateMessage copy(@NotNull String dimension, @NotNull List<String> vehicles) {
      Intrinsics.checkNotNullParameter(dimension, "dimension");
      Intrinsics.checkNotNullParameter(vehicles, "vehicles");
      return new FriendlyVehicleStateMessage(dimension, vehicles);
   }

   // $VF: synthetic method
   public static FriendlyVehicleStateMessage copy$default(FriendlyVehicleStateMessage var0, String var1, List var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.dimension;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.vehicles;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "FriendlyVehicleStateMessage(dimension=" + this.dimension + ", vehicles=" + this.vehicles + ")";
   }

   @Override
   public int hashCode() {
      int result = this.dimension.hashCode();
      return result * 31 + this.vehicles.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FriendlyVehicleStateMessage var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.dimension, var2.dimension) ? false : Intrinsics.areEqual(this.vehicles, var2.vehicles);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FriendlyVehicleStateMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeStringElement(serialDesc, 0, self.dimension);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.vehicles);
   }

   // $VF: synthetic method
   public FriendlyVehicleStateMessage(int seen0, String dimension, List vehicles, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, FriendlyVehicleStateMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.dimension = dimension;
      this.vehicles = vehicles;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, new ArrayListSerializer((KSerializer)StringSerializer.INSTANCE)};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FriendlyVehicleStateMessage> {
      @NotNull
      public static final FriendlyVehicleStateMessage.$serializer INSTANCE = new FriendlyVehicleStateMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FriendlyVehicleStateMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FriendlyVehicleStateMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FriendlyVehicleStateMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         List var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         KSerializer[] var9 = FriendlyVehicleStateMessage.$childSerializers;
         if (var8.decodeSequentially()) {
            var6 = var8.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = (List)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)var9[1], var7);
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
                     var7 = (List)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)var9[1], var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new FriendlyVehicleStateMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = FriendlyVehicleStateMessage.$childSerializers;
         return new KSerializer[]{StringSerializer.INSTANCE, var1[1]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FriendlyVehicleStateMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FriendlyVehicleStateMessage", INSTANCE, 2
         );
         var0.addElement("dimension", false);
         var0.addElement("vehicles", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FriendlyVehicleStateMessage> serializer() {
         return (KSerializer<FriendlyVehicleStateMessage>)FriendlyVehicleStateMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
