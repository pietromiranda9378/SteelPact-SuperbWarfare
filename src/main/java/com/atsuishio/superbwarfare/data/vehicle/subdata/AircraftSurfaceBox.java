package com.atsuishio.superbwarfare.data.vehicle.subdata;

import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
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
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

@Serializable
public final class AircraftSurfaceBox {
   @NotNull
   public static final AircraftSurfaceBox.Companion Companion = new AircraftSurfaceBox.Companion(null);
   @NotNull
   private String bone = "hull";
   @NotNull
   private Vec3 min;
   @NotNull
   private Vec3 max;

   public AircraftSurfaceBox() {
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.min = var10001;
      var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.max = var10001;
   }

   @NotNull
   public final String getBone() {
      return this.bone;
   }

   public final void setBone(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.bone = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Bone")
   public static void getBone$annotations() {
   }

   @NotNull
   public final Vec3 getMin() {
      return this.min;
   }

   public final void setMin(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.min = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Min")
   public static void getMin$annotations() {
   }

   @NotNull
   public final Vec3 getMax() {
      return this.max;
   }

   public final void setMax(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.max = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Max")
   public static void getMax$annotations() {
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AircraftSurfaceBox self, CompositeEncoder output, SerialDescriptor serialDesc) {
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.bone, "hull")) {
         output.encodeStringElement(serialDesc, 0, self.bone);
      }

      boolean var10000;
      if (output.shouldEncodeElementDefault(serialDesc, 1)) {
         var10000 = true;
      } else {
         Vec3 var3 = self.min;
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var10000 = !Intrinsics.areEqual(var3, var10001);
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vec3Serializer.INSTANCE, self.min);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2)) {
         var10000 = true;
      } else {
         Vec3 var5 = self.max;
         Vec3 var6 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var10000 = !Intrinsics.areEqual(var5, var6);
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)Vec3Serializer.INSTANCE, self.max);
      }
   }

   // $VF: synthetic method
   public AircraftSurfaceBox(int seen0, String bone, Vec3 min, Vec3 max, SerializationConstructorMarker serializationConstructorMarker) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, AircraftSurfaceBox.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.bone = "hull";
      } else {
         this.bone = bone;
      }

      if ((seen0 & 2) == 0) {
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.min = var10001;
      } else {
         this.min = min;
      }

      if ((seen0 & 4) == 0) {
         Vec3 var6 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.max = var6;
      } else {
         this.max = max;
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AircraftSurfaceBox> {
      @NotNull
      public static final AircraftSurfaceBox.$serializer INSTANCE = new AircraftSurfaceBox.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AircraftSurfaceBox value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AircraftSurfaceBox.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AircraftSurfaceBox deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         Vec3 var7 = null;
         Vec3 var8 = null;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         if (var9.decodeSequentially()) {
            var6 = var9.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = (Vec3)var9.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (Vec3)var9.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var9.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Vec3)var9.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Vec3)var9.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new AircraftSurfaceBox(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, Vec3Serializer.INSTANCE, Vec3Serializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AircraftSurfaceBox)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceBox", INSTANCE, 3
         );
         var0.addElement("Bone", true);
         var0.addElement("Min", true);
         var0.addElement("Max", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AircraftSurfaceBox> serializer() {
         return (KSerializer<AircraftSurfaceBox>)AircraftSurfaceBox.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
