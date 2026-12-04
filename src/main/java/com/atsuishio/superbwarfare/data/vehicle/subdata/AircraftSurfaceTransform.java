package com.atsuishio.superbwarfare.data.vehicle.subdata;

import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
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
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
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
public final class AircraftSurfaceTransform {
   @NotNull
   public static final AircraftSurfaceTransform.Companion Companion = new AircraftSurfaceTransform.Companion(null);
   @Nullable
   private String nativeChannel;
   @NotNull
   private String parent = "hull";
   @NotNull
   private Vec3 pivot;
   @NotNull
   private Vec3 axis;
   @NotNull
   private Vec3 controlWeights;
   private double maxDeflectionDegrees;
   @NotNull
   private List<? extends List<Double>> speedSchedule;
   private double angleSign;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public AircraftSurfaceTransform() {
      Vec3 var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.pivot = var10001;
      this.axis = new Vec3(1.0, 0.0, 0.0);
      var10001 = Vec3.ZERO;
      Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      this.controlWeights = var10001;
      this.speedSchedule = CollectionsKt.emptyList();
      this.angleSign = 1.0;
   }

   @Nullable
   public final String getNativeChannel() {
      return this.nativeChannel;
   }

   public final void setNativeChannel(@Nullable String var1) {
      this.nativeChannel = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("NativeChannel")
   public static void getNativeChannel$annotations() {
   }

   @NotNull
   public final String getParent() {
      return this.parent;
   }

   public final void setParent(@NotNull String var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.parent = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Parent")
   public static void getParent$annotations() {
   }

   @NotNull
   public final Vec3 getPivot() {
      return this.pivot;
   }

   public final void setPivot(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.pivot = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Pivot")
   public static void getPivot$annotations() {
   }

   @NotNull
   public final Vec3 getAxis() {
      return this.axis;
   }

   public final void setAxis(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.axis = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Axis")
   public static void getAxis$annotations() {
   }

   @NotNull
   public final Vec3 getControlWeights() {
      return this.controlWeights;
   }

   public final void setControlWeights(@NotNull Vec3 var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.controlWeights = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("ControlWeights")
   public static void getControlWeights$annotations() {
   }

   public final double getMaxDeflectionDegrees() {
      return this.maxDeflectionDegrees;
   }

   public final void setMaxDeflectionDegrees(double var1) {
      this.maxDeflectionDegrees = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("MaxDeflectionDegrees")
   public static void getMaxDeflectionDegrees$annotations() {
   }

   @NotNull
   public final List<List<Double>> getSpeedSchedule() {
      return (List<List<Double>>)this.speedSchedule;
   }

   public final void setSpeedSchedule(@NotNull List<? extends List<Double>> var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.speedSchedule = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("SpeedSchedule")
   public static void getSpeedSchedule$annotations() {
   }

   public final double getAngleSign() {
      return this.angleSign;
   }

   public final void setAngleSign(double var1) {
      this.angleSign = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("AngleSign")
   public static void getAngleSign$annotations() {
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AircraftSurfaceTransform self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : self.nativeChannel != null) {
         output.encodeNullableSerializableElement(serialDesc, 0, (SerializationStrategy)StringSerializer.INSTANCE, self.nativeChannel);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : !Intrinsics.areEqual(self.parent, "hull")) {
         output.encodeStringElement(serialDesc, 1, self.parent);
      }

      boolean var10000;
      if (output.shouldEncodeElementDefault(serialDesc, 2)) {
         var10000 = true;
      } else {
         Vec3 var4 = self.pivot;
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var10000 = !Intrinsics.areEqual(var4, var10001);
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)Vec3Serializer.INSTANCE, self.pivot);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : !Intrinsics.areEqual(self.axis, new Vec3(1.0, 0.0, 0.0))) {
         output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)Vec3Serializer.INSTANCE, self.axis);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4)) {
         var10000 = true;
      } else {
         Vec3 var6 = self.controlWeights;
         Vec3 var7 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         var10000 = !Intrinsics.areEqual(var6, var7);
      }

      if (var10000) {
         output.encodeSerializableElement(serialDesc, 4, (SerializationStrategy)Vec3Serializer.INSTANCE, self.controlWeights);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : Double.compare(self.maxDeflectionDegrees, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 5, self.maxDeflectionDegrees);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : !Intrinsics.areEqual(self.speedSchedule, CollectionsKt.emptyList())) {
         output.encodeSerializableElement(serialDesc, 6, (SerializationStrategy)var3[6], self.speedSchedule);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : Double.compare(self.angleSign, 1.0) != 0) {
         output.encodeDoubleElement(serialDesc, 7, self.angleSign);
      }
   }

   // $VF: synthetic method
   public AircraftSurfaceTransform(
      int seen0,
      String nativeChannel,
      String parent,
      Vec3 pivot,
      Vec3 axis,
      Vec3 controlWeights,
      double maxDeflectionDegrees,
      List speedSchedule,
      double angleSign,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((0 & seen0) != 0) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 0, AircraftSurfaceTransform.$serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((seen0 & 1) == 0) {
         this.nativeChannel = null;
      } else {
         this.nativeChannel = nativeChannel;
      }

      if ((seen0 & 2) == 0) {
         this.parent = "hull";
      } else {
         this.parent = parent;
      }

      if ((seen0 & 4) == 0) {
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.pivot = var10001;
      } else {
         this.pivot = pivot;
      }

      if ((seen0 & 8) == 0) {
         this.axis = new Vec3(1.0, 0.0, 0.0);
      } else {
         this.axis = axis;
      }

      if ((seen0 & 16) == 0) {
         Vec3 var13 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.controlWeights = var13;
      } else {
         this.controlWeights = controlWeights;
      }

      if ((seen0 & 32) == 0) {
         this.maxDeflectionDegrees = 0.0;
      } else {
         this.maxDeflectionDegrees = maxDeflectionDegrees;
      }

      if ((seen0 & 64) == 0) {
         this.speedSchedule = CollectionsKt.emptyList();
      } else {
         this.speedSchedule = speedSchedule;
      }

      if ((seen0 & 128) == 0) {
         this.angleSign = 1.0;
      } else {
         this.angleSign = angleSign;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         null, null, null, null, null, null, new ArrayListSerializer((KSerializer)(new ArrayListSerializer((KSerializer)DoubleSerializer.INSTANCE))), null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AircraftSurfaceTransform> {
      @NotNull
      public static final AircraftSurfaceTransform.$serializer INSTANCE = new AircraftSurfaceTransform.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AircraftSurfaceTransform value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AircraftSurfaceTransform.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AircraftSurfaceTransform deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         String var7 = null;
         Vec3 var8 = null;
         Vec3 var9 = null;
         Vec3 var10 = null;
         double var11 = 0.0;
         List var13 = null;
         double var14 = 0.0;
         CompositeDecoder var16 = decoder.beginStructure(var2);
         KSerializer[] var17 = AircraftSurfaceTransform.$childSerializers;
         if (var16.decodeSequentially()) {
            var6 = (String)var16.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)StringSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = var16.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = (Vec3)var16.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (Vec3)var16.decodeSerializableElement(var2, 3, (DeserializationStrategy)Vec3Serializer.INSTANCE, var9);
            var5 |= 8;
            var10 = (Vec3)var16.decodeSerializableElement(var2, 4, (DeserializationStrategy)Vec3Serializer.INSTANCE, var10);
            var5 |= 16;
            var11 = var16.decodeDoubleElement(var2, 5);
            var5 |= 32;
            var13 = (List)var16.decodeSerializableElement(var2, 6, (DeserializationStrategy)var17[6], var13);
            var5 |= 64;
            var14 = var16.decodeDoubleElement(var2, 7);
            var5 |= 128;
         } else {
            while (var3) {
               int var4 = var16.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (String)var16.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)StringSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var16.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Vec3)var16.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (Vec3)var16.decodeSerializableElement(var2, 3, (DeserializationStrategy)Vec3Serializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = (Vec3)var16.decodeSerializableElement(var2, 4, (DeserializationStrategy)Vec3Serializer.INSTANCE, var10);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var16.decodeDoubleElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var13 = (List)var16.decodeSerializableElement(var2, 6, (DeserializationStrategy)var17[6], var13);
                     var5 |= 64;
                     break;
                  case 7:
                     var14 = var16.decodeDoubleElement(var2, 7);
                     var5 |= 128;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var16.endStructure(var2);
         return new AircraftSurfaceTransform(var5, var6, var7, var8, var9, var10, var11, var13, var14, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = AircraftSurfaceTransform.$childSerializers;
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            StringSerializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            Vec3Serializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            var1[6],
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
         this.serialize(encoder, (AircraftSurfaceTransform)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftSurfaceTransform", INSTANCE, 8
         );
         var0.addElement("NativeChannel", true);
         var0.addElement("Parent", true);
         var0.addElement("Pivot", true);
         var0.addElement("Axis", true);
         var0.addElement("ControlWeights", true);
         var0.addElement("MaxDeflectionDegrees", true);
         var0.addElement("SpeedSchedule", true);
         var0.addElement("AngleSign", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AircraftSurfaceTransform> serializer() {
         return (KSerializer<AircraftSurfaceTransform>)AircraftSurfaceTransform.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
