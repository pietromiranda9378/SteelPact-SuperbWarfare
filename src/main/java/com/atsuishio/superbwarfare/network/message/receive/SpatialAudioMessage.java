package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory;
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ByteSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SpatialAudioMessage extends ClientPacketPayload {
   @NotNull
   public static final SpatialAudioMessage.Companion Companion = new SpatialAudioMessage.Companion(null);
   @Nullable
   private final ResourceLocation firstPerson;
   @Nullable
   private final ResourceLocation near;
   @Nullable
   private final ResourceLocation far;
   @Nullable
   private final ResourceLocation veryFar;
   private final double x;
   private final double y;
   private final double z;
   private final float nearRange;
   private final float farRange;
   private final float maxRange;
   private final float gain;
   private final float pitch;
   private final int sourceId;
   private final int operatorId;
   private final int category;
   @Nullable
   private final String weapon;
   private final byte vehicleCategory;

   public SpatialAudioMessage(
      @Nullable ResourceLocation firstPerson,
      @Nullable ResourceLocation near,
      @Nullable ResourceLocation far,
      @Nullable ResourceLocation veryFar,
      double x,
      double y,
      double z,
      float nearRange,
      float farRange,
      float maxRange,
      float gain,
      float pitch,
      int sourceId,
      int operatorId,
      int category,
      @Nullable String weapon,
      byte vehicleCategory
   ) {
      this.firstPerson = firstPerson;
      this.near = near;
      this.far = far;
      this.veryFar = veryFar;
      this.x = x;
      this.y = y;
      this.z = z;
      this.nearRange = nearRange;
      this.farRange = farRange;
      this.maxRange = maxRange;
      this.gain = gain;
      this.pitch = pitch;
      this.sourceId = sourceId;
      this.operatorId = operatorId;
      this.category = category;
      this.weapon = weapon;
      this.vehicleCategory = vehicleCategory;
      VehicleSettingsCategory.Companion.fromWire(this.vehicleCategory);
   }

   @Nullable
   public final ResourceLocation getFirstPerson() {
      return this.firstPerson;
   }

   @Nullable
   public final ResourceLocation getNear() {
      return this.near;
   }

   @Nullable
   public final ResourceLocation getFar() {
      return this.far;
   }

   @Nullable
   public final ResourceLocation getVeryFar() {
      return this.veryFar;
   }

   public final double getX() {
      return this.x;
   }

   public final double getY() {
      return this.y;
   }

   public final double getZ() {
      return this.z;
   }

   public final float getNearRange() {
      return this.nearRange;
   }

   public final float getFarRange() {
      return this.farRange;
   }

   public final float getMaxRange() {
      return this.maxRange;
   }

   public final float getGain() {
      return this.gain;
   }

   public final float getPitch() {
      return this.pitch;
   }

   public final int getSourceId() {
      return this.sourceId;
   }

   public final int getOperatorId() {
      return this.operatorId;
   }

   public final int getCategory() {
      return this.category;
   }

   @Nullable
   public final String getWeapon() {
      return this.weapon;
   }

   public final byte getVehicleCategory() {
      return this.vehicleCategory;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      double var2 = this.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = this.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = this.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               float var6 = this.maxRange;
               if (1.0F <= var6 ? var6 <= 4096.0F : false) {
                  float var7 = this.gain;
                  if (0.0F <= var7 ? var7 <= 8.0F : false) {
                     float var8 = this.pitch;
                     if (0.1F <= var8 ? var8 <= 8.0F : false) {
                        if (this.weapon != null && this.weapon.length() > 96) {
                           return;
                        }

                        SpatialAudioPlayer.INSTANCE.handle(this);
                        return;
                     }
                  }
               }

               return;
            }
         }
      }
   }

   @Nullable
   public final ResourceLocation component1() {
      return this.firstPerson;
   }

   @Nullable
   public final ResourceLocation component2() {
      return this.near;
   }

   @Nullable
   public final ResourceLocation component3() {
      return this.far;
   }

   @Nullable
   public final ResourceLocation component4() {
      return this.veryFar;
   }

   public final double component5() {
      return this.x;
   }

   public final double component6() {
      return this.y;
   }

   public final double component7() {
      return this.z;
   }

   public final float component8() {
      return this.nearRange;
   }

   public final float component9() {
      return this.farRange;
   }

   public final float component10() {
      return this.maxRange;
   }

   public final float component11() {
      return this.gain;
   }

   public final float component12() {
      return this.pitch;
   }

   public final int component13() {
      return this.sourceId;
   }

   public final int component14() {
      return this.operatorId;
   }

   public final int component15() {
      return this.category;
   }

   @Nullable
   public final String component16() {
      return this.weapon;
   }

   public final byte component17() {
      return this.vehicleCategory;
   }

   @NotNull
   public final SpatialAudioMessage copy(
      @Nullable ResourceLocation firstPerson,
      @Nullable ResourceLocation near,
      @Nullable ResourceLocation far,
      @Nullable ResourceLocation veryFar,
      double x,
      double y,
      double z,
      float nearRange,
      float farRange,
      float maxRange,
      float gain,
      float pitch,
      int sourceId,
      int operatorId,
      int category,
      @Nullable String weapon,
      byte vehicleCategory
   ) {
      return new SpatialAudioMessage(
         firstPerson, near, far, veryFar, x, y, z, nearRange, farRange, maxRange, gain, pitch, sourceId, operatorId, category, weapon, vehicleCategory
      );
   }

   // $VF: synthetic method
   public static SpatialAudioMessage copy$default(
      SpatialAudioMessage var0,
      ResourceLocation var1,
      ResourceLocation var2,
      ResourceLocation var3,
      ResourceLocation var4,
      double var5,
      double var7,
      double var9,
      float var11,
      float var12,
      float var13,
      float var14,
      float var15,
      int var16,
      int var17,
      int var18,
      String var19,
      byte var20,
      int var21,
      Object var22
   ) {
      if ((var21 & 1) != 0) {
         var1 = var0.firstPerson;
      }

      if ((var21 & 2) != 0) {
         var2 = var0.near;
      }

      if ((var21 & 4) != 0) {
         var3 = var0.far;
      }

      if ((var21 & 8) != 0) {
         var4 = var0.veryFar;
      }

      if ((var21 & 16) != 0) {
         var5 = var0.x;
      }

      if ((var21 & 32) != 0) {
         var7 = var0.y;
      }

      if ((var21 & 64) != 0) {
         var9 = var0.z;
      }

      if ((var21 & 128) != 0) {
         var11 = var0.nearRange;
      }

      if ((var21 & 256) != 0) {
         var12 = var0.farRange;
      }

      if ((var21 & 512) != 0) {
         var13 = var0.maxRange;
      }

      if ((var21 & 1024) != 0) {
         var14 = var0.gain;
      }

      if ((var21 & 2048) != 0) {
         var15 = var0.pitch;
      }

      if ((var21 & 4096) != 0) {
         var16 = var0.sourceId;
      }

      if ((var21 & 8192) != 0) {
         var17 = var0.operatorId;
      }

      if ((var21 & 16384) != 0) {
         var18 = var0.category;
      }

      if ((var21 & 32768) != 0) {
         var19 = var0.weapon;
      }

      if ((var21 & 65536) != 0) {
         var20 = var0.vehicleCategory;
      }

      return var0.copy(var1, var2, var3, var4, var5, var7, var9, var11, var12, var13, var14, var15, var16, var17, var18, var19, var20);
   }

   @NotNull
   @Override
   public String toString() {
      return "SpatialAudioMessage(firstPerson="
         + this.firstPerson
         + ", near="
         + this.near
         + ", far="
         + this.far
         + ", veryFar="
         + this.veryFar
         + ", x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ", nearRange="
         + this.nearRange
         + ", farRange="
         + this.farRange
         + ", maxRange="
         + this.maxRange
         + ", gain="
         + this.gain
         + ", pitch="
         + this.pitch
         + ", sourceId="
         + this.sourceId
         + ", operatorId="
         + this.operatorId
         + ", category="
         + this.category
         + ", weapon="
         + this.weapon
         + ", vehicleCategory="
         + this.vehicleCategory
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.firstPerson == null ? 0 : this.firstPerson.hashCode();
      result = result * 31 + (this.near == null ? 0 : this.near.hashCode());
      result = result * 31 + (this.far == null ? 0 : this.far.hashCode());
      result = result * 31 + (this.veryFar == null ? 0 : this.veryFar.hashCode());
      result = result * 31 + Double.hashCode(this.x);
      result = result * 31 + Double.hashCode(this.y);
      result = result * 31 + Double.hashCode(this.z);
      result = result * 31 + Float.hashCode(this.nearRange);
      result = result * 31 + Float.hashCode(this.farRange);
      result = result * 31 + Float.hashCode(this.maxRange);
      result = result * 31 + Float.hashCode(this.gain);
      result = result * 31 + Float.hashCode(this.pitch);
      result = result * 31 + Integer.hashCode(this.sourceId);
      result = result * 31 + Integer.hashCode(this.operatorId);
      result = result * 31 + Integer.hashCode(this.category);
      result = result * 31 + (this.weapon == null ? 0 : this.weapon.hashCode());
      return result * 31 + Byte.hashCode(this.vehicleCategory);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SpatialAudioMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.firstPerson, var2.firstPerson)) {
         return false;
      } else if (!Intrinsics.areEqual(this.near, var2.near)) {
         return false;
      } else if (!Intrinsics.areEqual(this.far, var2.far)) {
         return false;
      } else if (!Intrinsics.areEqual(this.veryFar, var2.veryFar)) {
         return false;
      } else if (Double.compare(this.x, var2.x) != 0) {
         return false;
      } else if (Double.compare(this.y, var2.y) != 0) {
         return false;
      } else if (Double.compare(this.z, var2.z) != 0) {
         return false;
      } else if (Float.compare(this.nearRange, var2.nearRange) != 0) {
         return false;
      } else if (Float.compare(this.farRange, var2.farRange) != 0) {
         return false;
      } else if (Float.compare(this.maxRange, var2.maxRange) != 0) {
         return false;
      } else if (Float.compare(this.gain, var2.gain) != 0) {
         return false;
      } else if (Float.compare(this.pitch, var2.pitch) != 0) {
         return false;
      } else if (this.sourceId != var2.sourceId) {
         return false;
      } else if (this.operatorId != var2.operatorId) {
         return false;
      } else if (this.category != var2.category) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.weapon, var2.weapon) ? false : this.vehicleCategory == var2.vehicleCategory;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SpatialAudioMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeNullableSerializableElement(serialDesc, 0, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.firstPerson);
      output.encodeNullableSerializableElement(serialDesc, 1, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.near);
      output.encodeNullableSerializableElement(serialDesc, 2, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.far);
      output.encodeNullableSerializableElement(serialDesc, 3, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.veryFar);
      output.encodeDoubleElement(serialDesc, 4, self.x);
      output.encodeDoubleElement(serialDesc, 5, self.y);
      output.encodeDoubleElement(serialDesc, 6, self.z);
      output.encodeFloatElement(serialDesc, 7, self.nearRange);
      output.encodeFloatElement(serialDesc, 8, self.farRange);
      output.encodeFloatElement(serialDesc, 9, self.maxRange);
      output.encodeFloatElement(serialDesc, 10, self.gain);
      output.encodeFloatElement(serialDesc, 11, self.pitch);
      output.encodeIntElement(serialDesc, 12, self.sourceId);
      output.encodeIntElement(serialDesc, 13, self.operatorId);
      output.encodeIntElement(serialDesc, 14, self.category);
      output.encodeNullableSerializableElement(serialDesc, 15, (SerializationStrategy)StringSerializer.INSTANCE, self.weapon);
      output.encodeByteElement(serialDesc, 16, self.vehicleCategory);
   }

   // $VF: synthetic method
   public SpatialAudioMessage(
      int seen0,
      ResourceLocation firstPerson,
      ResourceLocation near,
      ResourceLocation far,
      ResourceLocation veryFar,
      double x,
      double y,
      double z,
      float nearRange,
      float farRange,
      float maxRange,
      float gain,
      float pitch,
      int sourceId,
      int operatorId,
      int category,
      String weapon,
      byte vehicleCategory,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (131071 != (131071 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 131071, SpatialAudioMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.firstPerson = firstPerson;
      this.near = near;
      this.far = far;
      this.veryFar = veryFar;
      this.x = x;
      this.y = y;
      this.z = z;
      this.nearRange = nearRange;
      this.farRange = farRange;
      this.maxRange = maxRange;
      this.gain = gain;
      this.pitch = pitch;
      this.sourceId = sourceId;
      this.operatorId = operatorId;
      this.category = category;
      this.weapon = weapon;
      this.vehicleCategory = vehicleCategory;
      VehicleSettingsCategory.Companion.fromWire(this.vehicleCategory);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SpatialAudioMessage> {
      @NotNull
      public static final SpatialAudioMessage.$serializer INSTANCE = new SpatialAudioMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SpatialAudioMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SpatialAudioMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SpatialAudioMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         ResourceLocation var6 = null;
         ResourceLocation var7 = null;
         ResourceLocation var8 = null;
         ResourceLocation var9 = null;
         double var10 = 0.0;
         double var12 = 0.0;
         double var14 = 0.0;
         float var16 = 0.0F;
         float var17 = 0.0F;
         float var18 = 0.0F;
         float var19 = 0.0F;
         float var20 = 0.0F;
         int var21 = 0;
         int var22 = 0;
         int var23 = 0;
         String var24 = null;
         byte var25 = 0;
         CompositeDecoder var26 = decoder.beginStructure(var2);
         if (var26.decodeSequentially()) {
            var6 = (ResourceLocation)var26.decodeNullableSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (ResourceLocation)var26.decodeNullableSerializableElement(var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (ResourceLocation)var26.decodeNullableSerializableElement(var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8);
            var5 |= 4;
            var9 = (ResourceLocation)var26.decodeNullableSerializableElement(var2, 3, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var9);
            var5 |= 8;
            var10 = var26.decodeDoubleElement(var2, 4);
            var5 |= 16;
            var12 = var26.decodeDoubleElement(var2, 5);
            var5 |= 32;
            var14 = var26.decodeDoubleElement(var2, 6);
            var5 |= 64;
            var16 = var26.decodeFloatElement(var2, 7);
            var5 |= 128;
            var17 = var26.decodeFloatElement(var2, 8);
            var5 |= 256;
            var18 = var26.decodeFloatElement(var2, 9);
            var5 |= 512;
            var19 = var26.decodeFloatElement(var2, 10);
            var5 |= 1024;
            var20 = var26.decodeFloatElement(var2, 11);
            var5 |= 2048;
            var21 = var26.decodeIntElement(var2, 12);
            var5 |= 4096;
            var22 = var26.decodeIntElement(var2, 13);
            var5 |= 8192;
            var23 = var26.decodeIntElement(var2, 14);
            var5 |= 16384;
            var24 = (String)var26.decodeNullableSerializableElement(var2, 15, (DeserializationStrategy)StringSerializer.INSTANCE, var24);
            var5 |= 32768;
            var25 = var26.decodeByteElement(var2, 16);
            var5 |= 65536;
         } else {
            while (var3) {
               int var4 = var26.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (ResourceLocation)var26.decodeNullableSerializableElement(
                        var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6
                     );
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (ResourceLocation)var26.decodeNullableSerializableElement(
                        var2, 1, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var7
                     );
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (ResourceLocation)var26.decodeNullableSerializableElement(
                        var2, 2, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var8
                     );
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (ResourceLocation)var26.decodeNullableSerializableElement(
                        var2, 3, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var9
                     );
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var26.decodeDoubleElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var12 = var26.decodeDoubleElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var14 = var26.decodeDoubleElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var16 = var26.decodeFloatElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var17 = var26.decodeFloatElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var18 = var26.decodeFloatElement(var2, 9);
                     var5 |= 512;
                     break;
                  case 10:
                     var19 = var26.decodeFloatElement(var2, 10);
                     var5 |= 1024;
                     break;
                  case 11:
                     var20 = var26.decodeFloatElement(var2, 11);
                     var5 |= 2048;
                     break;
                  case 12:
                     var21 = var26.decodeIntElement(var2, 12);
                     var5 |= 4096;
                     break;
                  case 13:
                     var22 = var26.decodeIntElement(var2, 13);
                     var5 |= 8192;
                     break;
                  case 14:
                     var23 = var26.decodeIntElement(var2, 14);
                     var5 |= 16384;
                     break;
                  case 15:
                     var24 = (String)var26.decodeNullableSerializableElement(var2, 15, (DeserializationStrategy)StringSerializer.INSTANCE, var24);
                     var5 |= 32768;
                     break;
                  case 16:
                     var25 = var26.decodeByteElement(var2, 16);
                     var5 |= 65536;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var26.endStructure(var2);
         return new SpatialAudioMessage(
            var5, var6, var7, var8, var9, var10, var12, var14, var16, var17, var18, var19, var20, var21, var22, var23, var24, var25, null
         );
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            BuiltinSerializersKt.getNullable(ResourceLocationSerializer.INSTANCE),
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable((KSerializer)StringSerializer.INSTANCE),
            ByteSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (SpatialAudioMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.SpatialAudioMessage", INSTANCE, 17
         );
         var0.addElement("firstPerson", false);
         var0.addElement("near", false);
         var0.addElement("far", false);
         var0.addElement("veryFar", false);
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         var0.addElement("nearRange", false);
         var0.addElement("farRange", false);
         var0.addElement("maxRange", false);
         var0.addElement("gain", false);
         var0.addElement("pitch", false);
         var0.addElement("sourceId", false);
         var0.addElement("operatorId", false);
         var0.addElement("category", false);
         var0.addElement("weapon", false);
         var0.addElement("vehicleCategory", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SpatialAudioMessage> serializer() {
         return (KSerializer<SpatialAudioMessage>)SpatialAudioMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
