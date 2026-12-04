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
public final class AircraftDamageEngine {
   @NotNull
   public static final AircraftDamageEngine.Companion Companion = new AircraftDamageEngine.Companion(null);
   @NotNull
   private String role = "";
   @NotNull
   private Vec3 exhaust = new Vec3(Double.NaN, Double.NaN, Double.NaN);
   @NotNull
   private Vec3 direction = new Vec3(0.0, 0.0, -1.0);
   @NotNull
   private Vec3 minimum = new Vec3(Double.NaN, Double.NaN, Double.NaN);
   @NotNull
   private Vec3 maximum = new Vec3(Double.NaN, Double.NaN, Double.NaN);

   public AircraftDamageEngine() {
   }

   @NotNull
   public final String getRole() {
      return this.role;
   }

   public final void setRole(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.role = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Role")
   public static void getRole$annotations() {
   }

   @NotNull
   public final Vec3 getExhaust() {
      return this.exhaust;
   }

   public final void setExhaust(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.exhaust = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Exhaust")
   public static void getExhaust$annotations() {
   }

   @NotNull
   public final Vec3 getDirection() {
      return this.direction;
   }

   public final void setDirection(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.direction = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Direction")
   public static void getDirection$annotations() {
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

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AircraftDamageEngine self, CompositeEncoder output, SerialDescriptor serialDesc) {
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.role, "")) {
         output.encodeStringElement(serialDesc, 0, self.role);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : !Intrinsics.areEqual(self.exhaust, new Vec3(Double.NaN, Double.NaN, Double.NaN))) {
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vec3Serializer.INSTANCE, self.exhaust);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : !Intrinsics.areEqual(self.direction, new Vec3(0.0, 0.0, -1.0))) {
         output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)Vec3Serializer.INSTANCE, self.direction);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : !Intrinsics.areEqual(self.minimum, new Vec3(Double.NaN, Double.NaN, Double.NaN))) {
         output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)Vec3Serializer.INSTANCE, self.minimum);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : !Intrinsics.areEqual(self.maximum, new Vec3(Double.NaN, Double.NaN, Double.NaN))) {
         output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)Vec3Serializer.INSTANCE, self.maximum);
      }
   }

   // $VF: synthetic method
   public AircraftDamageEngine(
      int seen0, String role, Vec3 exhaust, Vec3 direction, Vec3 minimum, Vec3 maximum, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, AircraftDamageEngine.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.role = "";
      } else {
         this.role = role;
      }

      if ((seen0 & 2) == 0) {
         this.exhaust = new Vec3(Double.NaN, Double.NaN, Double.NaN);
      } else {
         this.exhaust = exhaust;
      }

      if ((seen0 & 4) == 0) {
         this.direction = new Vec3(0.0, 0.0, -1.0);
      } else {
         this.direction = direction;
      }

      if ((seen0 & 8) == 0) {
         this.minimum = new Vec3(Double.NaN, Double.NaN, Double.NaN);
      } else {
         this.minimum = minimum;
      }

      if ((seen0 & 16) == 0) {
         this.maximum = new Vec3(Double.NaN, Double.NaN, Double.NaN);
      } else {
         this.maximum = maximum;
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AircraftDamageEngine> {
      @NotNull
      public static final AircraftDamageEngine.$serializer INSTANCE = new AircraftDamageEngine.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AircraftDamageEngine value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AircraftDamageEngine.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AircraftDamageEngine deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         Vec3 var7 = null;
         Vec3 var8 = null;
         Vec3 var9 = null;
         Vec3 var10 = null;
         CompositeDecoder var11 = decoder.beginStructure(var2);
         if (var11.decodeSequentially()) {
            var6 = var11.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = (Vec3)var11.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (Vec3)var11.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (Vec3)var11.decodeSerializableElement(var2, 3, (DeserializationStrategy)Vec3Serializer.INSTANCE, var9);
            var5 |= 8;
            var10 = (Vec3)var11.decodeSerializableElement(var2, 4, (DeserializationStrategy)Vec3Serializer.INSTANCE, var10);
            var5 |= 16;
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
                     var7 = (Vec3)var11.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vec3Serializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Vec3)var11.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (Vec3)var11.decodeSerializableElement(var2, 3, (DeserializationStrategy)Vec3Serializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (Vec3)var11.decodeSerializableElement(var2, 4, (DeserializationStrategy)Vec3Serializer.INSTANCE, var10);
                     var5 |= 16;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var11.endStructure(var2);
         return new AircraftDamageEngine(var5, var6, var7, var8, var9, var10, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE, Vec3Serializer.INSTANCE, Vec3Serializer.INSTANCE, Vec3Serializer.INSTANCE, Vec3Serializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AircraftDamageEngine)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageEngine", INSTANCE, 5
         );
         var0.addElement("Role", true);
         var0.addElement("Exhaust", true);
         var0.addElement("Direction", true);
         var0.addElement("Min", true);
         var0.addElement("Max", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AircraftDamageEngine> serializer() {
         return (KSerializer<AircraftDamageEngine>)AircraftDamageEngine.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
