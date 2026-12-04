package com.atsuishio.superbwarfare.data.vehicle.subdata;

import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftWheelContactGroup;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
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
import kotlinx.serialization.builtins.BuiltinSerializersKt;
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
import org.jetbrains.annotations.Nullable;

@Serializable
public final class AircraftWheelContact {
   @NotNull
   public static final AircraftWheelContact.Companion Companion = new AircraftWheelContact.Companion(null);
   @NotNull
   private String id = "";
   @NotNull
   private AircraftWheelContactGroup group = AircraftWheelContactGroup.MAIN;
   @NotNull
   private Vec3 position;
   @Nullable
   private AircraftTerrainBox bounds;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public AircraftWheelContact() {
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.position = var10001;
   }

   @NotNull
   public final String getId() {
      return this.id;
   }

   public final void setId(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.id = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Id")
   public static void getId$annotations() {
   }

   @NotNull
   public final AircraftWheelContactGroup getGroup() {
      return this.group;
   }

   public final void setGroup(@NotNull AircraftWheelContactGroup var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.group = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Group")
   public static void getGroup$annotations() {
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   public final void setPosition(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.position = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Position")
   public static void getPosition$annotations() {
   }

   @Nullable
   public final AircraftTerrainBox getBounds() {
      return this.bounds;
   }

   public final void setBounds(@Nullable AircraftTerrainBox var1) {
      this.bounds = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Bounds")
   public static void getBounds$annotations() {
   }

   public final boolean valid() {
      if (!StringsKt.isBlank(this.id) && this.id.length() <= 96) {
         double var1 = this.position.x;
         if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
            var1 = this.position.y;
            if (!Double.isInfinite(var1) && !Double.isNaN(var1)) {
               var1 = this.position.z;
               if (!Double.isInfinite(var1) && !Double.isNaN(var1) && (this.bounds != null ? this.bounds.valid() : true)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AircraftWheelContact self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.id, "")) {
         output.encodeStringElement(serialDesc, 0, self.id);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : self.group != AircraftWheelContactGroup.MAIN) {
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.group);
      }

      boolean var10000;
      if (output.shouldEncodeElementDefault(serialDesc, 2)) {
         var10000 = true;
      } else {
         Vec3 var4 = self.position;
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var10000 = !Intrinsics.areEqual(var4, var10001);
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)Vec3Serializer.INSTANCE, self.position);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : self.bounds != null) {
         output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)AircraftTerrainBox.$serializer.INSTANCE, self.bounds);
      }
   }

   // $VF: synthetic method
   public AircraftWheelContact(
      int seen0,
      String id,
      AircraftWheelContactGroup group,
      Vec3 position,
      AircraftTerrainBox bounds,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, AircraftWheelContact.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.id = "";
      } else {
         this.id = id;
      }

      if ((seen0 & 2) == 0) {
         this.group = AircraftWheelContactGroup.MAIN;
      } else {
         this.group = group;
      }

      if ((seen0 & 4) == 0) {
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.position = var10001;
      } else {
         this.position = position;
      }

      if ((seen0 & 8) == 0) {
         this.bounds = null;
      } else {
         this.bounds = bounds;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, AircraftWheelContactGroup.Companion.serializer(), null, null};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AircraftWheelContact> {
      @NotNull
      public static final AircraftWheelContact.$serializer INSTANCE = new AircraftWheelContact.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AircraftWheelContact value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AircraftWheelContact.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AircraftWheelContact deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         AircraftWheelContactGroup var7 = null;
         Vec3 var8 = null;
         AircraftTerrainBox var9 = null;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         KSerializer[] var11 = AircraftWheelContact.$childSerializers;
         if (var10.decodeSequentially()) {
            var6 = var10.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = (AircraftWheelContactGroup)var10.decodeSerializableElement(var2, 1, (DeserializationStrategy)var11[1], var7);
            var5 |= 2;
            var8 = (Vec3)var10.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (AircraftTerrainBox)var10.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)AircraftTerrainBox.$serializer.INSTANCE, var9);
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
                     var7 = (AircraftWheelContactGroup)var10.decodeSerializableElement(var2, 1, (DeserializationStrategy)var11[1], var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Vec3)var10.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (AircraftTerrainBox)var10.decodeNullableSerializableElement(
                        var2, 3, (DeserializationStrategy)AircraftTerrainBox.$serializer.INSTANCE, var9
                     );
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new AircraftWheelContact(var5, var6, var7, var8, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = AircraftWheelContact.$childSerializers;
         return new KSerializer[]{
            StringSerializer.INSTANCE, var1[1], Vec3Serializer.INSTANCE, BuiltinSerializersKt.getNullable((KSerializer)AircraftTerrainBox.$serializer.INSTANCE)
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AircraftWheelContact)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftWheelContact", INSTANCE, 4
         );
         var0.addElement("Id", true);
         var0.addElement("Group", true);
         var0.addElement("Position", true);
         var0.addElement("Bounds", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AircraftWheelContact> serializer() {
         return (KSerializer<AircraftWheelContact>)AircraftWheelContact.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
