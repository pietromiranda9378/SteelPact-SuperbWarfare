package com.atsuishio.superbwarfare.data.vehicle.subdata;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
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
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import org.jetbrains.annotations.NotNull;

@Serializable
public final class PassengerWeaponFireExclusion {
   @NotNull
   public static final PassengerWeaponFireExclusion.Companion Companion = new PassengerWeaponFireExclusion.Companion(null);
   @NotNull
   private List<Float> yaw = CollectionsKt.emptyList();
   @NotNull
   private List<Float> pitch = CollectionsKt.emptyList();
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public PassengerWeaponFireExclusion() {
   }

   @NotNull
   public final List<Float> getYaw() {
      return this.yaw;
   }

   public final void setYaw(@NotNull List<Float> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.yaw = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Yaw")
   public static void getYaw$annotations() {
   }

   @NotNull
   public final List<Float> getPitch() {
      return this.pitch;
   }

   public final void setPitch(@NotNull List<Float> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.pitch = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Pitch")
   public static void getPitch$annotations() {
   }

   public final boolean valid() {
      return this.rangeValid(this.yaw, 180.0F) && this.rangeValid(this.pitch, 90.0F);
   }

   public final boolean contains(float yawDegrees, float pitchDegrees) {
      float var3 = this.yaw.get(0).floatValue();
      if (yawDegrees <= this.yaw.get(1).floatValue() ? var3 <= yawDegrees : false) {
         var3 = this.pitch.get(0).floatValue();
         if (pitchDegrees <= this.pitch.get(1).floatValue() ? var3 <= pitchDegrees : false) {
            return true;
         }
      }

      return false;
   }

   private final boolean rangeValid(List<Float> range, float limit) {
      if (range.size() == 2) {
         var $this$all$iv = range;
         int $i$f$all = 0;
         boolean var10000;
         if ($this$all$iv instanceof Collection && ((Collection)$this$all$iv).isEmpty()) {
            var10000 = true;
         } else {
            Iterator var5 = $this$all$iv.iterator();

            while (true) {
               if (!var5.hasNext()) {
                  var10000 = true;
                  break;
               }

               Object element$iv = var5.next();
               float it = ((Number)element$iv).floatValue();
               int $i$a$-all-PassengerWeaponFireExclusion$rangeValid$1 = 0;
               if (Float.isInfinite(it) || Float.isNaN(it) || (-limit <= it ? !(it <= limit) : true)) {
                  var10000 = false;
                  break;
               }
            }
         }

         if (var10000 && ((Number)range.get(0)).floatValue() <= ((Number)range.get(1)).floatValue()) {
            return true;
         }
      }

      return false;
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(PassengerWeaponFireExclusion self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : !Intrinsics.areEqual(self.yaw, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)var3[0], self.yaw);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : !Intrinsics.areEqual(self.pitch, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.pitch);
      }
   }

   // $VF: synthetic method
   public PassengerWeaponFireExclusion(int seen0, List yaw, List pitch, SerializationConstructorMarker serializationConstructorMarker) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, PassengerWeaponFireExclusion.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.yaw = CollectionsKt.emptyList();
      } else {
         this.yaw = yaw;
      }

      if ((seen0 & 2) == 0) {
         this.pitch = CollectionsKt.emptyList();
      } else {
         this.pitch = pitch;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         new ArrayListSerializer((KSerializer)FloatSerializer.INSTANCE), new ArrayListSerializer((KSerializer)FloatSerializer.INSTANCE)
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<PassengerWeaponFireExclusion> {
      @NotNull
      public static final PassengerWeaponFireExclusion.$serializer INSTANCE = new PassengerWeaponFireExclusion.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull PassengerWeaponFireExclusion value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         PassengerWeaponFireExclusion.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final PassengerWeaponFireExclusion deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         List var6 = null;
         List var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         KSerializer[] var9 = PassengerWeaponFireExclusion.$childSerializers;
         if (var8.decodeSequentially()) {
            var6 = (List)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)var9[0], var6);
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
                     var6 = (List)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)var9[0], var6);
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
         return new PassengerWeaponFireExclusion(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = PassengerWeaponFireExclusion.$childSerializers;
         return new KSerializer[]{var1[0], var1[1]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (PassengerWeaponFireExclusion)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.vehicle.subdata.PassengerWeaponFireExclusion", INSTANCE, 2
         );
         var0.addElement("Yaw", true);
         var0.addElement("Pitch", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<PassengerWeaponFireExclusion> serializer() {
         return (KSerializer<PassengerWeaponFireExclusion>)PassengerWeaponFireExclusion.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
