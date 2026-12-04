package com.atsuishio.superbwarfare.data.vehicle.subdata;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleEngineUtils;
import com.atsuishio.superbwarfare.serialization.kserializer.SoundEventSerializer;
import java.lang.annotation.Annotation;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.PolymorphicSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.NotNull;

@Serializable
public abstract class EngineInfo {
   @NotNull
   public static final EngineInfo.Companion Companion = new EngineInfo.Companion(null);
   private double energyCostRate;
   private double buoyancy;
   private float increment;
   private float decrement;
   private float engineSoundVolume;
   @NotNull
   private static final Lazy<KSerializer<Object>> $cachedSerializer$delegate = LazyKt.lazy(
      LazyThreadSafetyMode.PUBLICATION, () -> (KSerializer)(new PolymorphicSerializer(Reflection.getOrCreateKotlinClass(EngineInfo.class), new Annotation[0]))
   );

   public EngineInfo() {
      this.energyCostRate = 1.0;
      this.increment = 0.001F;
      this.decrement = 0.001F;
      this.engineSoundVolume = 0.4F;
   }

   public final double getEnergyCostRate() {
      return this.energyCostRate;
   }

   public final void setEnergyCostRate(double var1) {
      this.energyCostRate = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EnergyCostRate")
   public static void getEnergyCostRate$annotations() {
   }

   public final double getBuoyancy() {
      return this.buoyancy;
   }

   public final void setBuoyancy(double var1) {
      this.buoyancy = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Buoyancy")
   public static void getBuoyancy$annotations() {
   }

   public final float getIncrement() {
      return this.increment;
   }

   public final void setIncrement(float var1) {
      this.increment = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Increment")
   public static void getIncrement$annotations() {
   }

   public final float getDecrement() {
      return this.decrement;
   }

   public final void setDecrement(float var1) {
      this.decrement = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("Decrement")
   public static void getDecrement$annotations() {
   }

   public final float getEngineSoundVolume() {
      return this.engineSoundVolume;
   }

   public final void setEngineSoundVolume(float var1) {
      this.engineSoundVolume = <set-?>;
   }

   /** @deprecated */
   // $VF: synthetic method
   @SerialName("EngineSoundVolume")
   public static void getEngineSoundVolume$annotations() {
   }

   public abstract void work(@NotNull VehicleEntity var1);

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self(EngineInfo self, CompositeEncoder output, SerialDescriptor serialDesc) {
      if (output.shouldEncodeElementDefault(serialDesc, 0) ? true : Double.compare(self.energyCostRate, 1.0) != 0) {
         output.encodeDoubleElement(serialDesc, 0, self.energyCostRate);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : Double.compare(self.buoyancy, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 1, self.buoyancy);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 2) ? true : Float.compare(self.increment, 0.001F) != 0) {
         output.encodeFloatElement(serialDesc, 2, self.increment);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 3) ? true : Float.compare(self.decrement, 0.001F) != 0) {
         output.encodeFloatElement(serialDesc, 3, self.decrement);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : Float.compare(self.engineSoundVolume, 0.4F) != 0) {
         output.encodeFloatElement(serialDesc, 4, self.engineSoundVolume);
      }
   }

   // $VF: synthetic method
   public EngineInfo(
      int seen0,
      double energyCostRate,
      double buoyancy,
      float increment,
      float decrement,
      float engineSoundVolume,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if ((seen0 & 1) == 0) {
         this.energyCostRate = 1.0;
      } else {
         this.energyCostRate = energyCostRate;
      }

      if ((seen0 & 2) == 0) {
         this.buoyancy = 0.0;
      } else {
         this.buoyancy = buoyancy;
      }

      if ((seen0 & 4) == 0) {
         this.increment = 0.001F;
      } else {
         this.increment = increment;
      }

      if ((seen0 & 8) == 0) {
         this.decrement = 0.001F;
      } else {
         this.decrement = decrement;
      }

      if ((seen0 & 16) == 0) {
         this.engineSoundVolume = 0.4F;
      } else {
         this.engineSoundVolume = engineSoundVolume;
      }
   }

   @Serializable
      public static class Aircraft extends EngineInfo.Helicopter {
      @NotNull
      public static final EngineInfo.Aircraft.Companion Companion = new EngineInfo.Aircraft.Companion(null);
      private float speedRate = 1.0F;
      private float gearRotateAngle = 85.0F;
      private boolean hasGear = true;
      private boolean hasStukaSound;
      private float resistance = 1.0F;

      public Aircraft() {
      }

      public final float getSpeedRate() {
         return this.speedRate;
      }

      public final void setSpeedRate(float var1) {
         this.speedRate = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("SpeedRate")
      public static void getSpeedRate$annotations() {
      }

      public final float getGearRotateAngle() {
         return this.gearRotateAngle;
      }

      public final void setGearRotateAngle(float var1) {
         this.gearRotateAngle = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("GearRotateAngle")
      public static void getGearRotateAngle$annotations() {
      }

      public final boolean getHasGear() {
         return this.hasGear;
      }

      public final void setHasGear(boolean var1) {
         this.hasGear = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("HasGear")
      public static void getHasGear$annotations() {
      }

      public final boolean getHasStukaSound() {
         return this.hasStukaSound;
      }

      public final void setHasStukaSound(boolean var1) {
         this.hasStukaSound = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("HasStukaSound")
      public static void getHasStukaSound$annotations() {
      }

      public final float getResistance() {
         return this.resistance;
      }

      public final void setResistance(float var1) {
         this.resistance = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("Resistance")
      public static void getResistance$annotations() {
      }

      @Override
      public void work(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         VehicleEngineUtils.aircraftEngine(vehicle, this);
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self(EngineInfo.Aircraft self, CompositeEncoder output, SerialDescriptor serialDesc) {
         EngineInfo.Helicopter.write$Self(self, output, serialDesc);
         if (output.shouldEncodeElementDefault(serialDesc, 11) ? true : Float.compare(self.speedRate, 1.0F) != 0) {
            output.encodeFloatElement(serialDesc, 11, self.speedRate);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 12) ? true : Float.compare(self.gearRotateAngle, 85.0F) != 0) {
            output.encodeFloatElement(serialDesc, 12, self.gearRotateAngle);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 13) ? true : !self.hasGear) {
            output.encodeBooleanElement(serialDesc, 13, self.hasGear);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 14) ? true : self.hasStukaSound) {
            output.encodeBooleanElement(serialDesc, 14, self.hasStukaSound);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 15) ? true : Float.compare(self.resistance, 1.0F) != 0) {
            output.encodeFloatElement(serialDesc, 15, self.resistance);
         }
      }

      // $VF: synthetic method
      public Aircraft(
         int seen0,
         double energyCostRate,
         double buoyancy,
         float increment,
         float decrement,
         float engineSoundVolume,
         float pitchSpeed,
         float yawSpeed,
         float rollSpeed,
         float liftSpeed,
         float speed,
         SoundEvent engineStartSound,
         float speedRate,
         float gearRotateAngle,
         boolean hasGear,
         boolean hasStukaSound,
         float resistance,
         SerializationConstructorMarker serializationConstructorMarker
      ) {
         if ((0 & seen0) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 0, EngineInfo.Aircraft.$serializer.INSTANCE.getDescriptor());
         }

         super(
            seen0,
            energyCostRate,
            buoyancy,
            increment,
            decrement,
            engineSoundVolume,
            pitchSpeed,
            yawSpeed,
            rollSpeed,
            liftSpeed,
            speed,
            engineStartSound,
            serializationConstructorMarker
         );
         if ((seen0 & 2048) == 0) {
            this.speedRate = 1.0F;
         } else {
            this.speedRate = speedRate;
         }

         if ((seen0 & 4096) == 0) {
            this.gearRotateAngle = 85.0F;
         } else {
            this.gearRotateAngle = gearRotateAngle;
         }

         if ((seen0 & 8192) == 0) {
            this.hasGear = true;
         } else {
            this.hasGear = hasGear;
         }

         if ((seen0 & 16384) == 0) {
            this.hasStukaSound = false;
         } else {
            this.hasStukaSound = hasStukaSound;
         }

         if ((seen0 & 32768) == 0) {
            this.resistance = 1.0F;
         } else {
            this.resistance = resistance;
         }
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<EngineInfo.Aircraft> {
         @NotNull
         public static final EngineInfo.Aircraft.$serializer INSTANCE = new EngineInfo.Aircraft.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull EngineInfo.Aircraft value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            EngineInfo.Aircraft.write$Self(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final EngineInfo.Aircraft deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            double var6 = 0.0;
            double var8 = 0.0;
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = 0.0F;
            float var13 = 0.0F;
            float var14 = 0.0F;
            float var15 = 0.0F;
            float var16 = 0.0F;
            float var17 = 0.0F;
            SoundEvent var18 = null;
            float var19 = 0.0F;
            float var20 = 0.0F;
            boolean var21 = false;
            boolean var22 = false;
            float var23 = 0.0F;
            CompositeDecoder var24 = decoder.beginStructure(var2);
            if (var24.decodeSequentially()) {
               var6 = var24.decodeDoubleElement(var2, 0);
               var5 |= 1;
               var8 = var24.decodeDoubleElement(var2, 1);
               var5 |= 2;
               var10 = var24.decodeFloatElement(var2, 2);
               var5 |= 4;
               var11 = var24.decodeFloatElement(var2, 3);
               var5 |= 8;
               var12 = var24.decodeFloatElement(var2, 4);
               var5 |= 16;
               var13 = var24.decodeFloatElement(var2, 5);
               var5 |= 32;
               var14 = var24.decodeFloatElement(var2, 6);
               var5 |= 64;
               var15 = var24.decodeFloatElement(var2, 7);
               var5 |= 128;
               var16 = var24.decodeFloatElement(var2, 8);
               var5 |= 256;
               var17 = var24.decodeFloatElement(var2, 9);
               var5 |= 512;
               var18 = (SoundEvent)var24.decodeSerializableElement(var2, 10, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var18);
               var5 |= 1024;
               var19 = var24.decodeFloatElement(var2, 11);
               var5 |= 2048;
               var20 = var24.decodeFloatElement(var2, 12);
               var5 |= 4096;
               var21 = var24.decodeBooleanElement(var2, 13);
               var5 |= 8192;
               var22 = var24.decodeBooleanElement(var2, 14);
               var5 |= 16384;
               var23 = var24.decodeFloatElement(var2, 15);
               var5 |= 32768;
            } else {
               while (var3) {
                  int var4 = var24.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = var24.decodeDoubleElement(var2, 0);
                        var5 |= 1;
                        break;
                     case 1:
                        var8 = var24.decodeDoubleElement(var2, 1);
                        var5 |= 2;
                        break;
                     case 2:
                        var10 = var24.decodeFloatElement(var2, 2);
                        var5 |= 4;
                        break;
                     case 3:
                        var11 = var24.decodeFloatElement(var2, 3);
                        var5 |= 8;
                        break;
                     case 4:
                        var12 = var24.decodeFloatElement(var2, 4);
                        var5 |= 16;
                        break;
                     case 5:
                        var13 = var24.decodeFloatElement(var2, 5);
                        var5 |= 32;
                        break;
                     case 6:
                        var14 = var24.decodeFloatElement(var2, 6);
                        var5 |= 64;
                        break;
                     case 7:
                        var15 = var24.decodeFloatElement(var2, 7);
                        var5 |= 128;
                        break;
                     case 8:
                        var16 = var24.decodeFloatElement(var2, 8);
                        var5 |= 256;
                        break;
                     case 9:
                        var17 = var24.decodeFloatElement(var2, 9);
                        var5 |= 512;
                        break;
                     case 10:
                        var18 = (SoundEvent)var24.decodeSerializableElement(var2, 10, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var18);
                        var5 |= 1024;
                        break;
                     case 11:
                        var19 = var24.decodeFloatElement(var2, 11);
                        var5 |= 2048;
                        break;
                     case 12:
                        var20 = var24.decodeFloatElement(var2, 12);
                        var5 |= 4096;
                        break;
                     case 13:
                        var21 = var24.decodeBooleanElement(var2, 13);
                        var5 |= 8192;
                        break;
                     case 14:
                        var22 = var24.decodeBooleanElement(var2, 14);
                        var5 |= 16384;
                        break;
                     case 15:
                        var23 = var24.decodeFloatElement(var2, 15);
                        var5 |= 32768;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var24.endStructure(var2);
            return new EngineInfo.Aircraft(
               var5, var6, var8, var10, var11, var12, var13, var14, var15, var16, var17, var18, var19, var20, var21, var22, var23, null
            );
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               SoundEventSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               BooleanSerializer.INSTANCE,
               BooleanSerializer.INSTANCE,
               FloatSerializer.INSTANCE
            };
         }

         @NotNull
         public KSerializer<?>[] typeParametersSerializers() {
            return DefaultImpls.typeParametersSerializers(this);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public void serialize(Encoder encoder, Object value) {
            this.serialize(encoder, (EngineInfo.Aircraft)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Aircraft", INSTANCE, 16
            );
            var0.addElement("EnergyCostRate", true);
            var0.addElement("Buoyancy", true);
            var0.addElement("Increment", true);
            var0.addElement("Decrement", true);
            var0.addElement("EngineSoundVolume", true);
            var0.addElement("PitchSpeed", true);
            var0.addElement("YawSpeed", true);
            var0.addElement("RollSpeed", true);
            var0.addElement("LiftSpeed", true);
            var0.addElement("Speed", true);
            var0.addElement("EngineStartSound", true);
            var0.addElement("SpeedRate", true);
            var0.addElement("GearRotateAngle", true);
            var0.addElement("HasGear", true);
            var0.addElement("HasStukaSound", true);
            var0.addElement("Resistance", true);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<EngineInfo.Aircraft> serializer() {
            return (KSerializer<EngineInfo.Aircraft>)EngineInfo.Aircraft.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<EngineInfo> serializer() {
         return this.get$cachedSerializer();
      }

      // $VF: synthetic method
      private final KSerializer get$cachedSerializer() {
         return (KSerializer)EngineInfo.$cachedSerializer$delegate.getValue();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   @Serializable
      public static class Helicopter extends EngineInfo {
      @NotNull
      public static final EngineInfo.Helicopter.Companion Companion = new EngineInfo.Helicopter.Companion(null);
      private float pitchSpeed = 1.0F;
      private float yawSpeed = 1.0F;
      private float rollSpeed = 1.0F;
      private float liftSpeed = 1.0F;
      private float speed = 1.0F;
      @NotNull
      private SoundEvent engineStartSound;

      public Helicopter() {
         SoundEvent var10001 = SoundEvents.EMPTY;
         Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
         this.engineStartSound = var10001;
      }

      public final float getPitchSpeed() {
         return this.pitchSpeed;
      }

      public final void setPitchSpeed(float var1) {
         this.pitchSpeed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("PitchSpeed")
      public static void getPitchSpeed$annotations() {
      }

      public final float getYawSpeed() {
         return this.yawSpeed;
      }

      public final void setYawSpeed(float var1) {
         this.yawSpeed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("YawSpeed")
      public static void getYawSpeed$annotations() {
      }

      public final float getRollSpeed() {
         return this.rollSpeed;
      }

      public final void setRollSpeed(float var1) {
         this.rollSpeed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("RollSpeed")
      public static void getRollSpeed$annotations() {
      }

      public final float getLiftSpeed() {
         return this.liftSpeed;
      }

      public final void setLiftSpeed(float var1) {
         this.liftSpeed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("LiftSpeed")
      public static void getLiftSpeed$annotations() {
      }

      public final float getSpeed() {
         return this.speed;
      }

      public final void setSpeed(float var1) {
         this.speed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("Speed")
      public static void getSpeed$annotations() {
      }

      @NotNull
      public final SoundEvent getEngineStartSound() {
         return this.engineStartSound;
      }

      public final void setEngineStartSound(@NotNull SoundEvent var1) {
         Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
         this.engineStartSound = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("EngineStartSound")
      public static void getEngineStartSound$annotations() {
      }

      @Override
      public void work(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         VehicleEngineUtils.helicopterEngine(vehicle, this);
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self(EngineInfo.Helicopter self, CompositeEncoder output, SerialDescriptor serialDesc) {
         EngineInfo.write$Self(self, output, serialDesc);
         if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : Float.compare(self.pitchSpeed, 1.0F) != 0) {
            output.encodeFloatElement(serialDesc, 5, self.pitchSpeed);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : Float.compare(self.yawSpeed, 1.0F) != 0) {
            output.encodeFloatElement(serialDesc, 6, self.yawSpeed);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : Float.compare(self.rollSpeed, 1.0F) != 0) {
            output.encodeFloatElement(serialDesc, 7, self.rollSpeed);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : Float.compare(self.liftSpeed, 1.0F) != 0) {
            output.encodeFloatElement(serialDesc, 8, self.liftSpeed);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : Float.compare(self.speed, 1.0F) != 0) {
            output.encodeFloatElement(serialDesc, 9, self.speed);
         }

         boolean var10000;
         if (output.shouldEncodeElementDefault(serialDesc, 10)) {
            var10000 = true;
         } else {
            SoundEvent var3 = self.engineStartSound;
            SoundEvent var10001 = SoundEvents.EMPTY;
            Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
            var10000 = !Intrinsics.areEqual(var3, var10001);
         }

         if (var10000) {
            output.encodeSerializableElement(serialDesc, 10, (SerializationStrategy)SoundEventSerializer.INSTANCE, self.engineStartSound);
         }
      }

      // $VF: synthetic method
      public Helicopter(
         int seen0,
         double energyCostRate,
         double buoyancy,
         float increment,
         float decrement,
         float engineSoundVolume,
         float pitchSpeed,
         float yawSpeed,
         float rollSpeed,
         float liftSpeed,
         float speed,
         SoundEvent engineStartSound,
         SerializationConstructorMarker serializationConstructorMarker
      ) {
         if ((0 & seen0) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 0, EngineInfo.Helicopter.$serializer.INSTANCE.getDescriptor());
         }

         super(seen0, energyCostRate, buoyancy, increment, decrement, engineSoundVolume, serializationConstructorMarker);
         if ((seen0 & 32) == 0) {
            this.pitchSpeed = 1.0F;
         } else {
            this.pitchSpeed = pitchSpeed;
         }

         if ((seen0 & 64) == 0) {
            this.yawSpeed = 1.0F;
         } else {
            this.yawSpeed = yawSpeed;
         }

         if ((seen0 & 128) == 0) {
            this.rollSpeed = 1.0F;
         } else {
            this.rollSpeed = rollSpeed;
         }

         if ((seen0 & 256) == 0) {
            this.liftSpeed = 1.0F;
         } else {
            this.liftSpeed = liftSpeed;
         }

         if ((seen0 & 512) == 0) {
            this.speed = 1.0F;
         } else {
            this.speed = speed;
         }

         if ((seen0 & 1024) == 0) {
            SoundEvent var10001 = SoundEvents.EMPTY;
            Intrinsics.checkNotNullExpressionValue(SoundEvents.EMPTY, "EMPTY");
            this.engineStartSound = var10001;
         } else {
            this.engineStartSound = engineStartSound;
         }
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<EngineInfo.Helicopter> {
         @NotNull
         public static final EngineInfo.Helicopter.$serializer INSTANCE = new EngineInfo.Helicopter.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull EngineInfo.Helicopter value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            EngineInfo.Helicopter.write$Self(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final EngineInfo.Helicopter deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            double var6 = 0.0;
            double var8 = 0.0;
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = 0.0F;
            float var13 = 0.0F;
            float var14 = 0.0F;
            float var15 = 0.0F;
            float var16 = 0.0F;
            float var17 = 0.0F;
            SoundEvent var18 = null;
            CompositeDecoder var19 = decoder.beginStructure(var2);
            if (var19.decodeSequentially()) {
               var6 = var19.decodeDoubleElement(var2, 0);
               var5 |= 1;
               var8 = var19.decodeDoubleElement(var2, 1);
               var5 |= 2;
               var10 = var19.decodeFloatElement(var2, 2);
               var5 |= 4;
               var11 = var19.decodeFloatElement(var2, 3);
               var5 |= 8;
               var12 = var19.decodeFloatElement(var2, 4);
               var5 |= 16;
               var13 = var19.decodeFloatElement(var2, 5);
               var5 |= 32;
               var14 = var19.decodeFloatElement(var2, 6);
               var5 |= 64;
               var15 = var19.decodeFloatElement(var2, 7);
               var5 |= 128;
               var16 = var19.decodeFloatElement(var2, 8);
               var5 |= 256;
               var17 = var19.decodeFloatElement(var2, 9);
               var5 |= 512;
               var18 = (SoundEvent)var19.decodeSerializableElement(var2, 10, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var18);
               var5 |= 1024;
            } else {
               while (var3) {
                  int var4 = var19.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = var19.decodeDoubleElement(var2, 0);
                        var5 |= 1;
                        break;
                     case 1:
                        var8 = var19.decodeDoubleElement(var2, 1);
                        var5 |= 2;
                        break;
                     case 2:
                        var10 = var19.decodeFloatElement(var2, 2);
                        var5 |= 4;
                        break;
                     case 3:
                        var11 = var19.decodeFloatElement(var2, 3);
                        var5 |= 8;
                        break;
                     case 4:
                        var12 = var19.decodeFloatElement(var2, 4);
                        var5 |= 16;
                        break;
                     case 5:
                        var13 = var19.decodeFloatElement(var2, 5);
                        var5 |= 32;
                        break;
                     case 6:
                        var14 = var19.decodeFloatElement(var2, 6);
                        var5 |= 64;
                        break;
                     case 7:
                        var15 = var19.decodeFloatElement(var2, 7);
                        var5 |= 128;
                        break;
                     case 8:
                        var16 = var19.decodeFloatElement(var2, 8);
                        var5 |= 256;
                        break;
                     case 9:
                        var17 = var19.decodeFloatElement(var2, 9);
                        var5 |= 512;
                        break;
                     case 10:
                        var18 = (SoundEvent)var19.decodeSerializableElement(var2, 10, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var18);
                        var5 |= 1024;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var19.endStructure(var2);
            return new EngineInfo.Helicopter(var5, var6, var8, var10, var11, var12, var13, var14, var15, var16, var17, var18, null);
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               SoundEventSerializer.INSTANCE
            };
         }

         @NotNull
         public KSerializer<?>[] typeParametersSerializers() {
            return DefaultImpls.typeParametersSerializers(this);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public void serialize(Encoder encoder, Object value) {
            this.serialize(encoder, (EngineInfo.Helicopter)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Helicopter", INSTANCE, 11
            );
            var0.addElement("EnergyCostRate", true);
            var0.addElement("Buoyancy", true);
            var0.addElement("Increment", true);
            var0.addElement("Decrement", true);
            var0.addElement("EngineSoundVolume", true);
            var0.addElement("PitchSpeed", true);
            var0.addElement("YawSpeed", true);
            var0.addElement("RollSpeed", true);
            var0.addElement("LiftSpeed", true);
            var0.addElement("Speed", true);
            var0.addElement("EngineStartSound", true);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<EngineInfo.Helicopter> serializer() {
            return (KSerializer<EngineInfo.Helicopter>)EngineInfo.Helicopter.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

   @Serializable
      public static final class Ship extends EngineInfo {
      @NotNull
      public static final EngineInfo.Ship.Companion Companion = new EngineInfo.Ship.Companion(null);
      private double bodyPitchRate = 1.0;
      private float steeringSpeed = 0.1F;
      private float maxForwardSpeedRate = 0.2F;
      private float maxBackwardSpeedRate = -0.1F;

      public Ship() {
      }

      public final double getBodyPitchRate() {
         return this.bodyPitchRate;
      }

      public final void setBodyPitchRate(double var1) {
         this.bodyPitchRate = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("BodyPitchRate")
      public static void getBodyPitchRate$annotations() {
      }

      public final float getSteeringSpeed() {
         return this.steeringSpeed;
      }

      public final void setSteeringSpeed(float var1) {
         this.steeringSpeed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("SteeringSpeed")
      public static void getSteeringSpeed$annotations() {
      }

      public final float getMaxForwardSpeedRate() {
         return this.maxForwardSpeedRate;
      }

      public final void setMaxForwardSpeedRate(float var1) {
         this.maxForwardSpeedRate = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("MaxForwardSpeedRate")
      public static void getMaxForwardSpeedRate$annotations() {
      }

      public final float getMaxBackwardSpeedRate() {
         return this.maxBackwardSpeedRate;
      }

      public final void setMaxBackwardSpeedRate(float var1) {
         this.maxBackwardSpeedRate = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("MaxBackwardSpeedRate")
      public static void getMaxBackwardSpeedRate$annotations() {
      }

      @Override
      public void work(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         VehicleEngineUtils.shipEngine(vehicle, this);
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self$superbwarfare(EngineInfo.Ship self, CompositeEncoder output, SerialDescriptor serialDesc) {
         EngineInfo.write$Self(self, output, serialDesc);
         if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : Double.compare(self.bodyPitchRate, 1.0) != 0) {
            output.encodeDoubleElement(serialDesc, 5, self.bodyPitchRate);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : Float.compare(self.steeringSpeed, 0.1F) != 0) {
            output.encodeFloatElement(serialDesc, 6, self.steeringSpeed);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : Float.compare(self.maxForwardSpeedRate, 0.2F) != 0) {
            output.encodeFloatElement(serialDesc, 7, self.maxForwardSpeedRate);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : Float.compare(self.maxBackwardSpeedRate, -0.1F) != 0) {
            output.encodeFloatElement(serialDesc, 8, self.maxBackwardSpeedRate);
         }
      }

      // $VF: synthetic method
      public Ship(
         int seen0,
         double energyCostRate,
         double buoyancy,
         float increment,
         float decrement,
         float engineSoundVolume,
         double bodyPitchRate,
         float steeringSpeed,
         float maxForwardSpeedRate,
         float maxBackwardSpeedRate,
         SerializationConstructorMarker serializationConstructorMarker
      ) {
         if ((0 & seen0) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 0, EngineInfo.Ship.$serializer.INSTANCE.getDescriptor());
         }

         super(seen0, energyCostRate, buoyancy, increment, decrement, engineSoundVolume, serializationConstructorMarker);
         if ((seen0 & 32) == 0) {
            this.bodyPitchRate = 1.0;
         } else {
            this.bodyPitchRate = bodyPitchRate;
         }

         if ((seen0 & 64) == 0) {
            this.steeringSpeed = 0.1F;
         } else {
            this.steeringSpeed = steeringSpeed;
         }

         if ((seen0 & 128) == 0) {
            this.maxForwardSpeedRate = 0.2F;
         } else {
            this.maxForwardSpeedRate = maxForwardSpeedRate;
         }

         if ((seen0 & 256) == 0) {
            this.maxBackwardSpeedRate = -0.1F;
         } else {
            this.maxBackwardSpeedRate = maxBackwardSpeedRate;
         }
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<EngineInfo.Ship> {
         @NotNull
         public static final EngineInfo.Ship.$serializer INSTANCE = new EngineInfo.Ship.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull EngineInfo.Ship value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            EngineInfo.Ship.write$Self$superbwarfare(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final EngineInfo.Ship deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            double var6 = 0.0;
            double var8 = 0.0;
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = 0.0F;
            double var13 = 0.0;
            float var15 = 0.0F;
            float var16 = 0.0F;
            float var17 = 0.0F;
            CompositeDecoder var18 = decoder.beginStructure(var2);
            if (var18.decodeSequentially()) {
               var6 = var18.decodeDoubleElement(var2, 0);
               var5 |= 1;
               var8 = var18.decodeDoubleElement(var2, 1);
               var5 |= 2;
               var10 = var18.decodeFloatElement(var2, 2);
               var5 |= 4;
               var11 = var18.decodeFloatElement(var2, 3);
               var5 |= 8;
               var12 = var18.decodeFloatElement(var2, 4);
               var5 |= 16;
               var13 = var18.decodeDoubleElement(var2, 5);
               var5 |= 32;
               var15 = var18.decodeFloatElement(var2, 6);
               var5 |= 64;
               var16 = var18.decodeFloatElement(var2, 7);
               var5 |= 128;
               var17 = var18.decodeFloatElement(var2, 8);
               var5 |= 256;
            } else {
               while (var3) {
                  int var4 = var18.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = var18.decodeDoubleElement(var2, 0);
                        var5 |= 1;
                        break;
                     case 1:
                        var8 = var18.decodeDoubleElement(var2, 1);
                        var5 |= 2;
                        break;
                     case 2:
                        var10 = var18.decodeFloatElement(var2, 2);
                        var5 |= 4;
                        break;
                     case 3:
                        var11 = var18.decodeFloatElement(var2, 3);
                        var5 |= 8;
                        break;
                     case 4:
                        var12 = var18.decodeFloatElement(var2, 4);
                        var5 |= 16;
                        break;
                     case 5:
                        var13 = var18.decodeDoubleElement(var2, 5);
                        var5 |= 32;
                        break;
                     case 6:
                        var15 = var18.decodeFloatElement(var2, 6);
                        var5 |= 64;
                        break;
                     case 7:
                        var16 = var18.decodeFloatElement(var2, 7);
                        var5 |= 128;
                        break;
                     case 8:
                        var17 = var18.decodeFloatElement(var2, 8);
                        var5 |= 256;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var18.endStructure(var2);
            return new EngineInfo.Ship(var5, var6, var8, var10, var11, var12, var13, var15, var16, var17, null);
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE
            };
         }

         @NotNull
         public KSerializer<?>[] typeParametersSerializers() {
            return DefaultImpls.typeParametersSerializers(this);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public void serialize(Encoder encoder, Object value) {
            this.serialize(encoder, (EngineInfo.Ship)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Ship", INSTANCE, 9
            );
            var0.addElement("EnergyCostRate", true);
            var0.addElement("Buoyancy", true);
            var0.addElement("Increment", true);
            var0.addElement("Decrement", true);
            var0.addElement("EngineSoundVolume", true);
            var0.addElement("BodyPitchRate", true);
            var0.addElement("SteeringSpeed", true);
            var0.addElement("MaxForwardSpeedRate", true);
            var0.addElement("MaxBackwardSpeedRate", true);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<EngineInfo.Ship> serializer() {
            return (KSerializer<EngineInfo.Ship>)EngineInfo.Ship.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

   @Serializable
      public static final class Tom6 extends EngineInfo.Aircraft {
      @NotNull
      public static final EngineInfo.Tom6.Companion Companion = new EngineInfo.Tom6.Companion(null);

      public Tom6() {
      }

      @Override
      public void work(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         VehicleEngineUtils.tomEngine(vehicle, this);
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self$superbwarfare(EngineInfo.Tom6 self, CompositeEncoder output, SerialDescriptor serialDesc) {
         EngineInfo.Aircraft.write$Self(self, output, serialDesc);
      }

      // $VF: synthetic method
      public Tom6(
         int seen0,
         double energyCostRate,
         double buoyancy,
         float increment,
         float decrement,
         float engineSoundVolume,
         float pitchSpeed,
         float yawSpeed,
         float rollSpeed,
         float liftSpeed,
         float speed,
         SoundEvent engineStartSound,
         float speedRate,
         float gearRotateAngle,
         boolean hasGear,
         boolean hasStukaSound,
         float resistance,
         SerializationConstructorMarker serializationConstructorMarker
      ) {
         if ((0 & seen0) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 0, EngineInfo.Tom6.$serializer.INSTANCE.getDescriptor());
         }

         super(
            seen0,
            energyCostRate,
            buoyancy,
            increment,
            decrement,
            engineSoundVolume,
            pitchSpeed,
            yawSpeed,
            rollSpeed,
            liftSpeed,
            speed,
            engineStartSound,
            speedRate,
            gearRotateAngle,
            hasGear,
            hasStukaSound,
            resistance,
            serializationConstructorMarker
         );
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<EngineInfo.Tom6> {
         @NotNull
         public static final EngineInfo.Tom6.$serializer INSTANCE = new EngineInfo.Tom6.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull EngineInfo.Tom6 value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            EngineInfo.Tom6.write$Self$superbwarfare(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final EngineInfo.Tom6 deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            double var6 = 0.0;
            double var8 = 0.0;
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = 0.0F;
            float var13 = 0.0F;
            float var14 = 0.0F;
            float var15 = 0.0F;
            float var16 = 0.0F;
            float var17 = 0.0F;
            SoundEvent var18 = null;
            float var19 = 0.0F;
            float var20 = 0.0F;
            boolean var21 = false;
            boolean var22 = false;
            float var23 = 0.0F;
            CompositeDecoder var24 = decoder.beginStructure(var2);
            if (var24.decodeSequentially()) {
               var6 = var24.decodeDoubleElement(var2, 0);
               var5 |= 1;
               var8 = var24.decodeDoubleElement(var2, 1);
               var5 |= 2;
               var10 = var24.decodeFloatElement(var2, 2);
               var5 |= 4;
               var11 = var24.decodeFloatElement(var2, 3);
               var5 |= 8;
               var12 = var24.decodeFloatElement(var2, 4);
               var5 |= 16;
               var13 = var24.decodeFloatElement(var2, 5);
               var5 |= 32;
               var14 = var24.decodeFloatElement(var2, 6);
               var5 |= 64;
               var15 = var24.decodeFloatElement(var2, 7);
               var5 |= 128;
               var16 = var24.decodeFloatElement(var2, 8);
               var5 |= 256;
               var17 = var24.decodeFloatElement(var2, 9);
               var5 |= 512;
               var18 = (SoundEvent)var24.decodeSerializableElement(var2, 10, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var18);
               var5 |= 1024;
               var19 = var24.decodeFloatElement(var2, 11);
               var5 |= 2048;
               var20 = var24.decodeFloatElement(var2, 12);
               var5 |= 4096;
               var21 = var24.decodeBooleanElement(var2, 13);
               var5 |= 8192;
               var22 = var24.decodeBooleanElement(var2, 14);
               var5 |= 16384;
               var23 = var24.decodeFloatElement(var2, 15);
               var5 |= 32768;
            } else {
               while (var3) {
                  int var4 = var24.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = var24.decodeDoubleElement(var2, 0);
                        var5 |= 1;
                        break;
                     case 1:
                        var8 = var24.decodeDoubleElement(var2, 1);
                        var5 |= 2;
                        break;
                     case 2:
                        var10 = var24.decodeFloatElement(var2, 2);
                        var5 |= 4;
                        break;
                     case 3:
                        var11 = var24.decodeFloatElement(var2, 3);
                        var5 |= 8;
                        break;
                     case 4:
                        var12 = var24.decodeFloatElement(var2, 4);
                        var5 |= 16;
                        break;
                     case 5:
                        var13 = var24.decodeFloatElement(var2, 5);
                        var5 |= 32;
                        break;
                     case 6:
                        var14 = var24.decodeFloatElement(var2, 6);
                        var5 |= 64;
                        break;
                     case 7:
                        var15 = var24.decodeFloatElement(var2, 7);
                        var5 |= 128;
                        break;
                     case 8:
                        var16 = var24.decodeFloatElement(var2, 8);
                        var5 |= 256;
                        break;
                     case 9:
                        var17 = var24.decodeFloatElement(var2, 9);
                        var5 |= 512;
                        break;
                     case 10:
                        var18 = (SoundEvent)var24.decodeSerializableElement(var2, 10, (DeserializationStrategy)SoundEventSerializer.INSTANCE, var18);
                        var5 |= 1024;
                        break;
                     case 11:
                        var19 = var24.decodeFloatElement(var2, 11);
                        var5 |= 2048;
                        break;
                     case 12:
                        var20 = var24.decodeFloatElement(var2, 12);
                        var5 |= 4096;
                        break;
                     case 13:
                        var21 = var24.decodeBooleanElement(var2, 13);
                        var5 |= 8192;
                        break;
                     case 14:
                        var22 = var24.decodeBooleanElement(var2, 14);
                        var5 |= 16384;
                        break;
                     case 15:
                        var23 = var24.decodeFloatElement(var2, 15);
                        var5 |= 32768;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var24.endStructure(var2);
            return new EngineInfo.Tom6(var5, var6, var8, var10, var11, var12, var13, var14, var15, var16, var17, var18, var19, var20, var21, var22, var23, null);
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               SoundEventSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               BooleanSerializer.INSTANCE,
               BooleanSerializer.INSTANCE,
               FloatSerializer.INSTANCE
            };
         }

         @NotNull
         public KSerializer<?>[] typeParametersSerializers() {
            return DefaultImpls.typeParametersSerializers(this);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public void serialize(Encoder encoder, Object value) {
            this.serialize(encoder, (EngineInfo.Tom6)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Tom6", INSTANCE, 16
            );
            var0.addElement("EnergyCostRate", true);
            var0.addElement("Buoyancy", true);
            var0.addElement("Increment", true);
            var0.addElement("Decrement", true);
            var0.addElement("EngineSoundVolume", true);
            var0.addElement("PitchSpeed", true);
            var0.addElement("YawSpeed", true);
            var0.addElement("RollSpeed", true);
            var0.addElement("LiftSpeed", true);
            var0.addElement("Speed", true);
            var0.addElement("EngineStartSound", true);
            var0.addElement("SpeedRate", true);
            var0.addElement("GearRotateAngle", true);
            var0.addElement("HasGear", true);
            var0.addElement("HasStukaSound", true);
            var0.addElement("Resistance", true);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<EngineInfo.Tom6> serializer() {
            return (KSerializer<EngineInfo.Tom6>)EngineInfo.Tom6.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

   @Serializable
      public static final class Track extends EngineInfo.Wheel {
      @NotNull
      public static final EngineInfo.Track.Companion Companion = new EngineInfo.Track.Companion(null);
      private double trackRotSpeed;
      private double trackDifferential;

      public Track() {
      }

      public final double getTrackRotSpeed() {
         return this.trackRotSpeed;
      }

      public final void setTrackRotSpeed(double var1) {
         this.trackRotSpeed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("TrackRotSpeed")
      public static void getTrackRotSpeed$annotations() {
      }

      public final double getTrackDifferential() {
         return this.trackDifferential;
      }

      public final void setTrackDifferential(double var1) {
         this.trackDifferential = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("TrackDifferential")
      public static void getTrackDifferential$annotations() {
      }

      @Override
      public void work(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         VehicleEngineUtils.trackEngine(vehicle, this);
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self$superbwarfare(EngineInfo.Track self, CompositeEncoder output, SerialDescriptor serialDesc) {
         EngineInfo.Wheel.write$Self(self, output, serialDesc);
         if (output.shouldEncodeElementDefault(serialDesc, 10) ? true : Double.compare(self.trackRotSpeed, 0.0) != 0) {
            output.encodeDoubleElement(serialDesc, 10, self.trackRotSpeed);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 11) ? true : Double.compare(self.trackDifferential, 0.0) != 0) {
            output.encodeDoubleElement(serialDesc, 11, self.trackDifferential);
         }
      }

      // $VF: synthetic method
      public Track(
         int seen0,
         double energyCostRate,
         double buoyancy,
         float increment,
         float decrement,
         float engineSoundVolume,
         double wheelRotSpeed,
         double wheelDifferential,
         float steeringSpeed,
         float maxForwardSpeedRate,
         float maxBackwardSpeedRate,
         double trackRotSpeed,
         double trackDifferential,
         SerializationConstructorMarker serializationConstructorMarker
      ) {
         if ((0 & seen0) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 0, EngineInfo.Track.$serializer.INSTANCE.getDescriptor());
         }

         super(
            seen0,
            energyCostRate,
            buoyancy,
            increment,
            decrement,
            engineSoundVolume,
            wheelRotSpeed,
            wheelDifferential,
            steeringSpeed,
            maxForwardSpeedRate,
            maxBackwardSpeedRate,
            serializationConstructorMarker
         );
         if ((seen0 & 1024) == 0) {
            this.trackRotSpeed = 0.0;
         } else {
            this.trackRotSpeed = trackRotSpeed;
         }

         if ((seen0 & 2048) == 0) {
            this.trackDifferential = 0.0;
         } else {
            this.trackDifferential = trackDifferential;
         }
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<EngineInfo.Track> {
         @NotNull
         public static final EngineInfo.Track.$serializer INSTANCE = new EngineInfo.Track.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull EngineInfo.Track value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            EngineInfo.Track.write$Self$superbwarfare(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final EngineInfo.Track deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            double var6 = 0.0;
            double var8 = 0.0;
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = 0.0F;
            double var13 = 0.0;
            double var15 = 0.0;
            float var17 = 0.0F;
            float var18 = 0.0F;
            float var19 = 0.0F;
            double var20 = 0.0;
            double var22 = 0.0;
            CompositeDecoder var24 = decoder.beginStructure(var2);
            if (var24.decodeSequentially()) {
               var6 = var24.decodeDoubleElement(var2, 0);
               var5 |= 1;
               var8 = var24.decodeDoubleElement(var2, 1);
               var5 |= 2;
               var10 = var24.decodeFloatElement(var2, 2);
               var5 |= 4;
               var11 = var24.decodeFloatElement(var2, 3);
               var5 |= 8;
               var12 = var24.decodeFloatElement(var2, 4);
               var5 |= 16;
               var13 = var24.decodeDoubleElement(var2, 5);
               var5 |= 32;
               var15 = var24.decodeDoubleElement(var2, 6);
               var5 |= 64;
               var17 = var24.decodeFloatElement(var2, 7);
               var5 |= 128;
               var18 = var24.decodeFloatElement(var2, 8);
               var5 |= 256;
               var19 = var24.decodeFloatElement(var2, 9);
               var5 |= 512;
               var20 = var24.decodeDoubleElement(var2, 10);
               var5 |= 1024;
               var22 = var24.decodeDoubleElement(var2, 11);
               var5 |= 2048;
            } else {
               while (var3) {
                  int var4 = var24.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = var24.decodeDoubleElement(var2, 0);
                        var5 |= 1;
                        break;
                     case 1:
                        var8 = var24.decodeDoubleElement(var2, 1);
                        var5 |= 2;
                        break;
                     case 2:
                        var10 = var24.decodeFloatElement(var2, 2);
                        var5 |= 4;
                        break;
                     case 3:
                        var11 = var24.decodeFloatElement(var2, 3);
                        var5 |= 8;
                        break;
                     case 4:
                        var12 = var24.decodeFloatElement(var2, 4);
                        var5 |= 16;
                        break;
                     case 5:
                        var13 = var24.decodeDoubleElement(var2, 5);
                        var5 |= 32;
                        break;
                     case 6:
                        var15 = var24.decodeDoubleElement(var2, 6);
                        var5 |= 64;
                        break;
                     case 7:
                        var17 = var24.decodeFloatElement(var2, 7);
                        var5 |= 128;
                        break;
                     case 8:
                        var18 = var24.decodeFloatElement(var2, 8);
                        var5 |= 256;
                        break;
                     case 9:
                        var19 = var24.decodeFloatElement(var2, 9);
                        var5 |= 512;
                        break;
                     case 10:
                        var20 = var24.decodeDoubleElement(var2, 10);
                        var5 |= 1024;
                        break;
                     case 11:
                        var22 = var24.decodeDoubleElement(var2, 11);
                        var5 |= 2048;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var24.endStructure(var2);
            return new EngineInfo.Track(var5, var6, var8, var10, var11, var12, var13, var15, var17, var18, var19, var20, var22, null);
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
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
            this.serialize(encoder, (EngineInfo.Track)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Track", INSTANCE, 12
            );
            var0.addElement("EnergyCostRate", true);
            var0.addElement("Buoyancy", true);
            var0.addElement("Increment", true);
            var0.addElement("Decrement", true);
            var0.addElement("EngineSoundVolume", true);
            var0.addElement("WheelRotSpeed", true);
            var0.addElement("WheelDifferential", true);
            var0.addElement("SteeringSpeed", true);
            var0.addElement("MaxForwardSpeedRate", true);
            var0.addElement("MaxBackwardSpeedRate", true);
            var0.addElement("TrackRotSpeed", true);
            var0.addElement("TrackDifferential", true);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<EngineInfo.Track> serializer() {
            return (KSerializer<EngineInfo.Track>)EngineInfo.Track.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

   @Serializable
      public static class Wheel extends EngineInfo {
      @NotNull
      public static final EngineInfo.Wheel.Companion Companion = new EngineInfo.Wheel.Companion(null);
      private double wheelRotSpeed;
      private double wheelDifferential;
      private float steeringSpeed = 0.1F;
      private float maxForwardSpeedRate = 0.2F;
      private float maxBackwardSpeedRate = -0.1F;

      public Wheel() {
      }

      public final double getWheelRotSpeed() {
         return this.wheelRotSpeed;
      }

      public final void setWheelRotSpeed(double var1) {
         this.wheelRotSpeed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("WheelRotSpeed")
      public static void getWheelRotSpeed$annotations() {
      }

      public final double getWheelDifferential() {
         return this.wheelDifferential;
      }

      public final void setWheelDifferential(double var1) {
         this.wheelDifferential = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("WheelDifferential")
      public static void getWheelDifferential$annotations() {
      }

      public final float getSteeringSpeed() {
         return this.steeringSpeed;
      }

      public final void setSteeringSpeed(float var1) {
         this.steeringSpeed = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("SteeringSpeed")
      public static void getSteeringSpeed$annotations() {
      }

      public final float getMaxForwardSpeedRate() {
         return this.maxForwardSpeedRate;
      }

      public final void setMaxForwardSpeedRate(float var1) {
         this.maxForwardSpeedRate = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("MaxForwardSpeedRate")
      public static void getMaxForwardSpeedRate$annotations() {
      }

      public final float getMaxBackwardSpeedRate() {
         return this.maxBackwardSpeedRate;
      }

      public final void setMaxBackwardSpeedRate(float var1) {
         this.maxBackwardSpeedRate = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("MaxBackwardSpeedRate")
      public static void getMaxBackwardSpeedRate$annotations() {
      }

      @Override
      public void work(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         VehicleEngineUtils.wheelEngine(vehicle, this);
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self(EngineInfo.Wheel self, CompositeEncoder output, SerialDescriptor serialDesc) {
         EngineInfo.write$Self(self, output, serialDesc);
         if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : Double.compare(self.wheelRotSpeed, 0.0) != 0) {
            output.encodeDoubleElement(serialDesc, 5, self.wheelRotSpeed);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : Double.compare(self.wheelDifferential, 0.0) != 0) {
            output.encodeDoubleElement(serialDesc, 6, self.wheelDifferential);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : Float.compare(self.steeringSpeed, 0.1F) != 0) {
            output.encodeFloatElement(serialDesc, 7, self.steeringSpeed);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : Float.compare(self.maxForwardSpeedRate, 0.2F) != 0) {
            output.encodeFloatElement(serialDesc, 8, self.maxForwardSpeedRate);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : Float.compare(self.maxBackwardSpeedRate, -0.1F) != 0) {
            output.encodeFloatElement(serialDesc, 9, self.maxBackwardSpeedRate);
         }
      }

      // $VF: synthetic method
      public Wheel(
         int seen0,
         double energyCostRate,
         double buoyancy,
         float increment,
         float decrement,
         float engineSoundVolume,
         double wheelRotSpeed,
         double wheelDifferential,
         float steeringSpeed,
         float maxForwardSpeedRate,
         float maxBackwardSpeedRate,
         SerializationConstructorMarker serializationConstructorMarker
      ) {
         if ((0 & seen0) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 0, EngineInfo.Wheel.$serializer.INSTANCE.getDescriptor());
         }

         super(seen0, energyCostRate, buoyancy, increment, decrement, engineSoundVolume, serializationConstructorMarker);
         if ((seen0 & 32) == 0) {
            this.wheelRotSpeed = 0.0;
         } else {
            this.wheelRotSpeed = wheelRotSpeed;
         }

         if ((seen0 & 64) == 0) {
            this.wheelDifferential = 0.0;
         } else {
            this.wheelDifferential = wheelDifferential;
         }

         if ((seen0 & 128) == 0) {
            this.steeringSpeed = 0.1F;
         } else {
            this.steeringSpeed = steeringSpeed;
         }

         if ((seen0 & 256) == 0) {
            this.maxForwardSpeedRate = 0.2F;
         } else {
            this.maxForwardSpeedRate = maxForwardSpeedRate;
         }

         if ((seen0 & 512) == 0) {
            this.maxBackwardSpeedRate = -0.1F;
         } else {
            this.maxBackwardSpeedRate = maxBackwardSpeedRate;
         }
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<EngineInfo.Wheel> {
         @NotNull
         public static final EngineInfo.Wheel.$serializer INSTANCE = new EngineInfo.Wheel.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull EngineInfo.Wheel value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            EngineInfo.Wheel.write$Self(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final EngineInfo.Wheel deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            double var6 = 0.0;
            double var8 = 0.0;
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = 0.0F;
            double var13 = 0.0;
            double var15 = 0.0;
            float var17 = 0.0F;
            float var18 = 0.0F;
            float var19 = 0.0F;
            CompositeDecoder var20 = decoder.beginStructure(var2);
            if (var20.decodeSequentially()) {
               var6 = var20.decodeDoubleElement(var2, 0);
               var5 |= 1;
               var8 = var20.decodeDoubleElement(var2, 1);
               var5 |= 2;
               var10 = var20.decodeFloatElement(var2, 2);
               var5 |= 4;
               var11 = var20.decodeFloatElement(var2, 3);
               var5 |= 8;
               var12 = var20.decodeFloatElement(var2, 4);
               var5 |= 16;
               var13 = var20.decodeDoubleElement(var2, 5);
               var5 |= 32;
               var15 = var20.decodeDoubleElement(var2, 6);
               var5 |= 64;
               var17 = var20.decodeFloatElement(var2, 7);
               var5 |= 128;
               var18 = var20.decodeFloatElement(var2, 8);
               var5 |= 256;
               var19 = var20.decodeFloatElement(var2, 9);
               var5 |= 512;
            } else {
               while (var3) {
                  int var4 = var20.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = var20.decodeDoubleElement(var2, 0);
                        var5 |= 1;
                        break;
                     case 1:
                        var8 = var20.decodeDoubleElement(var2, 1);
                        var5 |= 2;
                        break;
                     case 2:
                        var10 = var20.decodeFloatElement(var2, 2);
                        var5 |= 4;
                        break;
                     case 3:
                        var11 = var20.decodeFloatElement(var2, 3);
                        var5 |= 8;
                        break;
                     case 4:
                        var12 = var20.decodeFloatElement(var2, 4);
                        var5 |= 16;
                        break;
                     case 5:
                        var13 = var20.decodeDoubleElement(var2, 5);
                        var5 |= 32;
                        break;
                     case 6:
                        var15 = var20.decodeDoubleElement(var2, 6);
                        var5 |= 64;
                        break;
                     case 7:
                        var17 = var20.decodeFloatElement(var2, 7);
                        var5 |= 128;
                        break;
                     case 8:
                        var18 = var20.decodeFloatElement(var2, 8);
                        var5 |= 256;
                        break;
                     case 9:
                        var19 = var20.decodeFloatElement(var2, 9);
                        var5 |= 512;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var20.endStructure(var2);
            return new EngineInfo.Wheel(var5, var6, var8, var10, var11, var12, var13, var15, var17, var18, var19, null);
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE
            };
         }

         @NotNull
         public KSerializer<?>[] typeParametersSerializers() {
            return DefaultImpls.typeParametersSerializers(this);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public void serialize(Encoder encoder, Object value) {
            this.serialize(encoder, (EngineInfo.Wheel)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.Wheel", INSTANCE, 10
            );
            var0.addElement("EnergyCostRate", true);
            var0.addElement("Buoyancy", true);
            var0.addElement("Increment", true);
            var0.addElement("Decrement", true);
            var0.addElement("EngineSoundVolume", true);
            var0.addElement("WheelRotSpeed", true);
            var0.addElement("WheelDifferential", true);
            var0.addElement("SteeringSpeed", true);
            var0.addElement("MaxForwardSpeedRate", true);
            var0.addElement("MaxBackwardSpeedRate", true);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<EngineInfo.Wheel> serializer() {
            return (KSerializer<EngineInfo.Wheel>)EngineInfo.Wheel.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }

   @Serializable
      public static final class WheelChair extends EngineInfo.Wheel {
      @NotNull
      public static final EngineInfo.WheelChair.Companion Companion = new EngineInfo.WheelChair.Companion(null);
      private boolean canJump;
      private int jumpEnergyCost = 400;
      private int jumpCoolDown = 3;
      private double jumpForce = 0.6;

      public WheelChair() {
      }

      public final boolean getCanJump() {
         return this.canJump;
      }

      public final void setCanJump(boolean var1) {
         this.canJump = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("CanJump")
      public static void getCanJump$annotations() {
      }

      public final int getJumpEnergyCost() {
         return this.jumpEnergyCost;
      }

      public final void setJumpEnergyCost(int var1) {
         this.jumpEnergyCost = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("JumpEnergyCost")
      public static void getJumpEnergyCost$annotations() {
      }

      public final int getJumpCoolDown() {
         return this.jumpCoolDown;
      }

      public final void setJumpCoolDown(int var1) {
         this.jumpCoolDown = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("JumpCoolDown")
      public static void getJumpCoolDown$annotations() {
      }

      public final double getJumpForce() {
         return this.jumpForce;
      }

      public final void setJumpForce(double var1) {
         this.jumpForce = <set-?>;
      }

      /** @deprecated */
      // $VF: synthetic method
      @SerialName("JumpForce")
      public static void getJumpForce$annotations() {
      }

      @Override
      public void work(@NotNull VehicleEntity vehicle) {
         Intrinsics.checkNotNullParameter(vehicle, "vehicle");
         VehicleEngineUtils.wheelChairEngine(vehicle, this);
      }

      // $VF: synthetic method
      @JvmStatic
      public static final void write$Self$superbwarfare(EngineInfo.WheelChair self, CompositeEncoder output, SerialDescriptor serialDesc) {
         EngineInfo.Wheel.write$Self(self, output, serialDesc);
         if (output.shouldEncodeElementDefault(serialDesc, 10) ? true : self.canJump) {
            output.encodeBooleanElement(serialDesc, 10, self.canJump);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 11) ? true : self.jumpEnergyCost != 400) {
            output.encodeIntElement(serialDesc, 11, self.jumpEnergyCost);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 12) ? true : self.jumpCoolDown != 3) {
            output.encodeIntElement(serialDesc, 12, self.jumpCoolDown);
         }

         if (output.shouldEncodeElementDefault(serialDesc, 13) ? true : Double.compare(self.jumpForce, 0.6) != 0) {
            output.encodeDoubleElement(serialDesc, 13, self.jumpForce);
         }
      }

      // $VF: synthetic method
      public WheelChair(
         int seen0,
         double energyCostRate,
         double buoyancy,
         float increment,
         float decrement,
         float engineSoundVolume,
         double wheelRotSpeed,
         double wheelDifferential,
         float steeringSpeed,
         float maxForwardSpeedRate,
         float maxBackwardSpeedRate,
         boolean canJump,
         int jumpEnergyCost,
         int jumpCoolDown,
         double jumpForce,
         SerializationConstructorMarker serializationConstructorMarker
      ) {
         if ((0 & seen0) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seen0, 0, EngineInfo.WheelChair.$serializer.INSTANCE.getDescriptor());
         }

         super(
            seen0,
            energyCostRate,
            buoyancy,
            increment,
            decrement,
            engineSoundVolume,
            wheelRotSpeed,
            wheelDifferential,
            steeringSpeed,
            maxForwardSpeedRate,
            maxBackwardSpeedRate,
            serializationConstructorMarker
         );
         if ((seen0 & 1024) == 0) {
            this.canJump = false;
         } else {
            this.canJump = canJump;
         }

         if ((seen0 & 2048) == 0) {
            this.jumpEnergyCost = 400;
         } else {
            this.jumpEnergyCost = jumpEnergyCost;
         }

         if ((seen0 & 4096) == 0) {
            this.jumpCoolDown = 3;
         } else {
            this.jumpCoolDown = jumpCoolDown;
         }

         if ((seen0 & 8192) == 0) {
            this.jumpForce = 0.6;
         } else {
            this.jumpForce = jumpForce;
         }
      }

      /** @deprecated */
      // $VF: synthetic class
      @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
            public class $serializer implements GeneratedSerializer<EngineInfo.WheelChair> {
         @NotNull
         public static final EngineInfo.WheelChair.$serializer INSTANCE = new EngineInfo.WheelChair.$serializer();
         @NotNull
         private static final SerialDescriptor descriptor;

         private $serializer() {
         }

         public final void serialize(@NotNull Encoder encoder, @NotNull EngineInfo.WheelChair value) {
            Intrinsics.checkNotNullParameter(encoder, "encoder");
            Intrinsics.checkNotNullParameter(value, "value");
            SerialDescriptor var3 = descriptor;
            CompositeEncoder var4 = encoder.beginStructure(var3);
            EngineInfo.WheelChair.write$Self$superbwarfare(value, var4, var3);
            var4.endStructure(var3);
         }

         @NotNull
         public final EngineInfo.WheelChair deserialize(@NotNull Decoder decoder) {
            Intrinsics.checkNotNullParameter(decoder, "decoder");
            SerialDescriptor var2 = descriptor;
            boolean var3 = true;
            int var5 = 0;
            double var6 = 0.0;
            double var8 = 0.0;
            float var10 = 0.0F;
            float var11 = 0.0F;
            float var12 = 0.0F;
            double var13 = 0.0;
            double var15 = 0.0;
            float var17 = 0.0F;
            float var18 = 0.0F;
            float var19 = 0.0F;
            boolean var20 = false;
            int var21 = 0;
            int var22 = 0;
            double var23 = 0.0;
            CompositeDecoder var25 = decoder.beginStructure(var2);
            if (var25.decodeSequentially()) {
               var6 = var25.decodeDoubleElement(var2, 0);
               var5 |= 1;
               var8 = var25.decodeDoubleElement(var2, 1);
               var5 |= 2;
               var10 = var25.decodeFloatElement(var2, 2);
               var5 |= 4;
               var11 = var25.decodeFloatElement(var2, 3);
               var5 |= 8;
               var12 = var25.decodeFloatElement(var2, 4);
               var5 |= 16;
               var13 = var25.decodeDoubleElement(var2, 5);
               var5 |= 32;
               var15 = var25.decodeDoubleElement(var2, 6);
               var5 |= 64;
               var17 = var25.decodeFloatElement(var2, 7);
               var5 |= 128;
               var18 = var25.decodeFloatElement(var2, 8);
               var5 |= 256;
               var19 = var25.decodeFloatElement(var2, 9);
               var5 |= 512;
               var20 = var25.decodeBooleanElement(var2, 10);
               var5 |= 1024;
               var21 = var25.decodeIntElement(var2, 11);
               var5 |= 2048;
               var22 = var25.decodeIntElement(var2, 12);
               var5 |= 4096;
               var23 = var25.decodeDoubleElement(var2, 13);
               var5 |= 8192;
            } else {
               while (var3) {
                  int var4 = var25.decodeElementIndex(var2);
                  switch (var4) {
                     case -1:
                        var3 = false;
                        break;
                     case 0:
                        var6 = var25.decodeDoubleElement(var2, 0);
                        var5 |= 1;
                        break;
                     case 1:
                        var8 = var25.decodeDoubleElement(var2, 1);
                        var5 |= 2;
                        break;
                     case 2:
                        var10 = var25.decodeFloatElement(var2, 2);
                        var5 |= 4;
                        break;
                     case 3:
                        var11 = var25.decodeFloatElement(var2, 3);
                        var5 |= 8;
                        break;
                     case 4:
                        var12 = var25.decodeFloatElement(var2, 4);
                        var5 |= 16;
                        break;
                     case 5:
                        var13 = var25.decodeDoubleElement(var2, 5);
                        var5 |= 32;
                        break;
                     case 6:
                        var15 = var25.decodeDoubleElement(var2, 6);
                        var5 |= 64;
                        break;
                     case 7:
                        var17 = var25.decodeFloatElement(var2, 7);
                        var5 |= 128;
                        break;
                     case 8:
                        var18 = var25.decodeFloatElement(var2, 8);
                        var5 |= 256;
                        break;
                     case 9:
                        var19 = var25.decodeFloatElement(var2, 9);
                        var5 |= 512;
                        break;
                     case 10:
                        var20 = var25.decodeBooleanElement(var2, 10);
                        var5 |= 1024;
                        break;
                     case 11:
                        var21 = var25.decodeIntElement(var2, 11);
                        var5 |= 2048;
                        break;
                     case 12:
                        var22 = var25.decodeIntElement(var2, 12);
                        var5 |= 4096;
                        break;
                     case 13:
                        var23 = var25.decodeDoubleElement(var2, 13);
                        var5 |= 8192;
                        break;
                     default:
                        throw new UnknownFieldException(var4);
                  }
               }
            }

            var25.endStructure(var2);
            return new EngineInfo.WheelChair(var5, var6, var8, var10, var11, var12, var13, var15, var17, var18, var19, var20, var21, var22, var23, null);
         }

         @NotNull
         public final SerialDescriptor getDescriptor() {
            return descriptor;
         }

         @NotNull
         public final KSerializer<?>[] childSerializers() {
            return new KSerializer[]{
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               DoubleSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               FloatSerializer.INSTANCE,
               BooleanSerializer.INSTANCE,
               IntSerializer.INSTANCE,
               IntSerializer.INSTANCE,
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
            this.serialize(encoder, (EngineInfo.WheelChair)value);
         }

         // $VF: synthetic method
         // $VF: bridge method
         public Object deserialize(Decoder decoder) {
            return this.deserialize(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
               "com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo.WheelChair", INSTANCE, 14
            );
            var0.addElement("EnergyCostRate", true);
            var0.addElement("Buoyancy", true);
            var0.addElement("Increment", true);
            var0.addElement("Decrement", true);
            var0.addElement("EngineSoundVolume", true);
            var0.addElement("WheelRotSpeed", true);
            var0.addElement("WheelDifferential", true);
            var0.addElement("SteeringSpeed", true);
            var0.addElement("MaxForwardSpeedRate", true);
            var0.addElement("MaxBackwardSpeedRate", true);
            var0.addElement("CanJump", true);
            var0.addElement("JumpEnergyCost", true);
            var0.addElement("JumpCoolDown", true);
            var0.addElement("JumpForce", true);
            descriptor = (SerialDescriptor)var0;
         }
      }

            public static final class Companion {
         private Companion() {
         }

         @NotNull
         public final KSerializer<EngineInfo.WheelChair> serializer() {
            return (KSerializer<EngineInfo.WheelChair>)EngineInfo.WheelChair.$serializer.INSTANCE;
         }

         // $VF: synthetic method
         public Companion(DefaultConstructorMarker $constructor_marker) {
            this();
         }
      }
   }
}
