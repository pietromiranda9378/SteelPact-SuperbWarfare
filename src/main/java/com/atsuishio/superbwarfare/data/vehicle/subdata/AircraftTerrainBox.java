package com.atsuishio.superbwarfare.data.vehicle.subdata;

import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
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
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

@Serializable
public final class AircraftTerrainBox {
   @NotNull
   public static final AircraftTerrainBox.Companion Companion = new AircraftTerrainBox.Companion(null);
   @NotNull
   private String bone = "hull";
   @NotNull
   private Vec3 minimum;
   @NotNull
   private Vec3 maximum;
   private int wingSide;

   public AircraftTerrainBox() {
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.minimum = var10001;
      var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.maximum = var10001;
      this.wingSide = -1;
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
   public final Vec3 getMinimum() {
      return this.minimum;
   }

   public final void setMinimum(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.minimum = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Min")
   public static void getMinimum$annotations() {
   }

   @NotNull
   public final Vec3 getMaximum() {
      return this.maximum;
   }

   public final void setMaximum(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.maximum = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Max")
   public static void getMaximum$annotations() {
   }

   public final int getWingSide() {
      return this.wingSide;
   }

   public final void setWingSide(int var1) {
      this.wingSide = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("WingSide")
   public static void getWingSide$annotations() {
   }

   public final boolean valid() {
      int var1 = this.wingSide;
      if ((-1 <= var1 ? var1 < 3 : false) && !StringsKt.isBlank(this.bone) && this.bone.length() <= 96) {
         double var3 = this.minimum.x;
         if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
            double var4 = this.minimum.y;
            if (!Double.isInfinite(var4) && !Double.isNaN(var4)) {
               double var5 = this.minimum.z;
               if (!Double.isInfinite(var5) && !Double.isNaN(var5)) {
                  double var6 = this.maximum.x;
                  if (!Double.isInfinite(var6) && !Double.isNaN(var6)) {
                     double var7 = this.maximum.y;
                     if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
                        double var8 = this.maximum.z;
                        if (!Double.isInfinite(var8)
                           && !Double.isNaN(var8)
                           && this.minimum.x < this.maximum.x
                           && this.minimum.y < this.maximum.y
                           && this.minimum.z < this.maximum.z) {
                           return true;
                        }
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AircraftTerrainBox self, CompositeEncoder output, SerialDescriptor serialDesc) {
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.bone, "hull")) {
         output.encodeStringElement(serialDesc, 0, self.bone);
      }

      boolean var10000;
      if (output.shouldEncodeElementDefault(serialDesc, 1)) {
         var10000 = true;
      } else {
         Vec3 var3 = self.minimum;
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var10000 = !Intrinsics.areEqual(var3, var10001);
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vec3Serializer.INSTANCE, self.minimum);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2)) {
         var10000 = true;
      } else {
         Vec3 var5 = self.maximum;
         Vec3 var6 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var10000 = !Intrinsics.areEqual(var5, var6);
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)Vec3Serializer.INSTANCE, self.maximum);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.wingSide != -1) {
         output.encodeIntElement(serialDesc, 3, self.wingSide);
      }
   }

   // $VF: synthetic method
   public AircraftTerrainBox(int seen0, String bone, Vec3 minimum, Vec3 maximum, int wingSide, SerializationConstructorMarker serializationConstructorMarker) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, AircraftTerrainBox.$serializer.INSTANCE.getDescriptor());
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
         this.minimum = var10001;
      } else {
         this.minimum = minimum;
      }

      if ((seen0 & 4) == 0) {
         Vec3 var7 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.maximum = var7;
      } else {
         this.maximum = maximum;
      }

      if ((seen0 & 8) == 0) {
         this.wingSide = -1;
      } else {
         this.wingSide = wingSide;
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AircraftTerrainBox> {
      @NotNull
      public static final AircraftTerrainBox.$serializer INSTANCE = new AircraftTerrainBox.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AircraftTerrainBox value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AircraftTerrainBox.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AircraftTerrainBox deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         Vec3 var7 = null;
         Vec3 var8 = null;
         int var9 = 0;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = var10.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = (Vec3)var10.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (Vec3)var10.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
            var5 |= 4;
            var9 = var10.decodeIntElement(var2, 3);
            var5 |= 8;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var10.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Vec3)var10.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Vec3)var10.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var10.decodeIntElement(var2, 3);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new AircraftTerrainBox(var5, var6, var7, var8, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE, Vec3Serializer.INSTANCE, Vec3Serializer.INSTANCE, IntSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AircraftTerrainBox)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox", INSTANCE, 4
         );
         var0.addElement("Bone", true);
         var0.addElement("Min", true);
         var0.addElement("Max", true);
         var0.addElement("WingSide", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AircraftTerrainBox> serializer() {
         return (KSerializer<AircraftTerrainBox>)AircraftTerrainBox.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
