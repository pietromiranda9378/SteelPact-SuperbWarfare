package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.projectile.MunitionFlightPlayback;
import com.atsuishio.superbwarfare.client.MunitionFlightClient;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class MunitionFlightMessage extends ClientPacketPayload {
   @NotNull
   public static final MunitionFlightMessage.Companion Companion = new MunitionFlightMessage.Companion(null);
   private final int id;
   private final int stamp;
   private final double x;
   private final double y;
   private final double z;
   private final float vx;
   private final float vy;
   private final float vz;
   private final float yRot;
   private final float xRot;

   public MunitionFlightMessage(int id, int stamp, double x, double y, double z, float vx, float vy, float vz, float yRot, float xRot) {
      this.id = id;
      this.stamp = stamp;
      this.x = x;
      this.y = y;
      this.z = z;
      this.vx = vx;
      this.vy = vy;
      this.vz = vz;
      this.yRot = yRot;
      this.xRot = xRot;
   }

   public final int getId() {
      return this.id;
   }

   public final int getStamp() {
      return this.stamp;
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

   public final float getVx() {
      return this.vx;
   }

   public final float getVy() {
      return this.vy;
   }

   public final float getVz() {
      return this.vz;
   }

   public final float getYRot() {
      return this.yRot;
   }

   public final float getXRot() {
      return this.xRot;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      Entity var3 = var10000 != null ? var10000.getEntity(this.id) : null;
      FastThrowableProjectile var4 = var3 instanceof FastThrowableProjectile ? (FastThrowableProjectile)var3 : null;
      if ((var3 instanceof FastThrowableProjectile ? (FastThrowableProjectile)var3 : null) != null) {
         FastThrowableProjectile entity = var4;
         if (!entity.isRemoved() && entity.interpolatesFlight()) {
            MunitionFlightClient.INSTANCE
               .accept(
                  entity,
                  new MunitionFlightPlayback.Sample(this.stamp, new Vec3(this.x, this.y, this.z), new Vec3(this.vx, this.vy, this.vz), this.yRot, this.xRot)
               );
         }
      }
   }

   public final int component1() {
      return this.id;
   }

   public final int component2() {
      return this.stamp;
   }

   public final double component3() {
      return this.x;
   }

   public final double component4() {
      return this.y;
   }

   public final double component5() {
      return this.z;
   }

   public final float component6() {
      return this.vx;
   }

   public final float component7() {
      return this.vy;
   }

   public final float component8() {
      return this.vz;
   }

   public final float component9() {
      return this.yRot;
   }

   public final float component10() {
      return this.xRot;
   }

   @NotNull
   public final MunitionFlightMessage copy(int id, int stamp, double x, double y, double z, float vx, float vy, float vz, float yRot, float xRot) {
      return new MunitionFlightMessage(id, stamp, x, y, z, vx, vy, vz, yRot, xRot);
   }

   // $VF: synthetic method
   public static MunitionFlightMessage copy$default(
      MunitionFlightMessage var0,
      int var1,
      int var2,
      double var3,
      double var5,
      double var7,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      int var14,
      Object var15
   ) {
      if ((var14 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var14 & 2) != 0) {
         var2 = var0.stamp;
      }

      if ((var14 & 4) != 0) {
         var3 = var0.x;
      }

      if ((var14 & 8) != 0) {
         var5 = var0.y;
      }

      if ((var14 & 16) != 0) {
         var7 = var0.z;
      }

      if ((var14 & 32) != 0) {
         var9 = var0.vx;
      }

      if ((var14 & 64) != 0) {
         var10 = var0.vy;
      }

      if ((var14 & 128) != 0) {
         var11 = var0.vz;
      }

      if ((var14 & 256) != 0) {
         var12 = var0.yRot;
      }

      if ((var14 & 512) != 0) {
         var13 = var0.xRot;
      }

      return var0.copy(var1, var2, var3, var5, var7, var9, var10, var11, var12, var13);
   }

   @NotNull
   @Override
   public String toString() {
      return "MunitionFlightMessage(id="
         + this.id
         + ", stamp="
         + this.stamp
         + ", x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ", vx="
         + this.vx
         + ", vy="
         + this.vy
         + ", vz="
         + this.vz
         + ", yRot="
         + this.yRot
         + ", xRot="
         + this.xRot
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.id);
      result = result * 31 + Integer.hashCode(this.stamp);
      result = result * 31 + Double.hashCode(this.x);
      result = result * 31 + Double.hashCode(this.y);
      result = result * 31 + Double.hashCode(this.z);
      result = result * 31 + Float.hashCode(this.vx);
      result = result * 31 + Float.hashCode(this.vy);
      result = result * 31 + Float.hashCode(this.vz);
      result = result * 31 + Float.hashCode(this.yRot);
      return result * 31 + Float.hashCode(this.xRot);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MunitionFlightMessage var2)) {
         return false;
      } else if (this.id != var2.id) {
         return false;
      } else if (this.stamp != var2.stamp) {
         return false;
      } else if (Double.compare(this.x, var2.x) != 0) {
         return false;
      } else if (Double.compare(this.y, var2.y) != 0) {
         return false;
      } else if (Double.compare(this.z, var2.z) != 0) {
         return false;
      } else if (Float.compare(this.vx, var2.vx) != 0) {
         return false;
      } else if (Float.compare(this.vy, var2.vy) != 0) {
         return false;
      } else if (Float.compare(this.vz, var2.vz) != 0) {
         return false;
      } else {
         return Float.compare(this.yRot, var2.yRot) != 0 ? false : Float.compare(this.xRot, var2.xRot) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(MunitionFlightMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.id);
      output.encodeIntElement(serialDesc, 1, self.stamp);
      output.encodeDoubleElement(serialDesc, 2, self.x);
      output.encodeDoubleElement(serialDesc, 3, self.y);
      output.encodeDoubleElement(serialDesc, 4, self.z);
      output.encodeFloatElement(serialDesc, 5, self.vx);
      output.encodeFloatElement(serialDesc, 6, self.vy);
      output.encodeFloatElement(serialDesc, 7, self.vz);
      output.encodeFloatElement(serialDesc, 8, self.yRot);
      output.encodeFloatElement(serialDesc, 9, self.xRot);
   }

   // $VF: synthetic method
   public MunitionFlightMessage(
      int seen0,
      int id,
      int stamp,
      double x,
      double y,
      double z,
      float vx,
      float vy,
      float vz,
      float yRot,
      float xRot,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (1023 != (1023 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1023, MunitionFlightMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.stamp = stamp;
      this.x = x;
      this.y = y;
      this.z = z;
      this.vx = vx;
      this.vy = vy;
      this.vz = vz;
      this.yRot = yRot;
      this.xRot = xRot;
   }

   @JvmStatic
   @NotNull
   public static final MunitionFlightMessage of(@NotNull FastThrowableProjectile entity, int stamp) {
      return Companion.of(entity, stamp);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<MunitionFlightMessage> {
      @NotNull
      public static final MunitionFlightMessage.$serializer INSTANCE = new MunitionFlightMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull MunitionFlightMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         MunitionFlightMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final MunitionFlightMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         double var8 = 0.0;
         double var10 = 0.0;
         double var12 = 0.0;
         float var14 = 0.0F;
         float var15 = 0.0F;
         float var16 = 0.0F;
         float var17 = 0.0F;
         float var18 = 0.0F;
         CompositeDecoder var19 = decoder.beginStructure(var2);
         if (var19.decodeSequentially()) {
            var6 = var19.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var19.decodeIntElement(var2, 1);
            var5 |= 2;
            var8 = var19.decodeDoubleElement(var2, 2);
            var5 |= 4;
            var10 = var19.decodeDoubleElement(var2, 3);
            var5 |= 8;
            var12 = var19.decodeDoubleElement(var2, 4);
            var5 |= 16;
            var14 = var19.decodeFloatElement(var2, 5);
            var5 |= 32;
            var15 = var19.decodeFloatElement(var2, 6);
            var5 |= 64;
            var16 = var19.decodeFloatElement(var2, 7);
            var5 |= 128;
            var17 = var19.decodeFloatElement(var2, 8);
            var5 |= 256;
            var18 = var19.decodeFloatElement(var2, 9);
            var5 |= 512;
         } else {
            while (var3) {
               int var4 = var19.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var19.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var19.decodeIntElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var19.decodeDoubleElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var10 = var19.decodeDoubleElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var12 = var19.decodeDoubleElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var14 = var19.decodeFloatElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var15 = var19.decodeFloatElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var16 = var19.decodeFloatElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var17 = var19.decodeFloatElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var18 = var19.decodeFloatElement(var2, 9);
                     var5 |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var19.endStructure(var2);
         return new MunitionFlightMessage(var5, var6, var7, var8, var10, var12, var14, var15, var16, var17, var18, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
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
         this.serialize(encoder, (MunitionFlightMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.MunitionFlightMessage", INSTANCE, 10
         );
         var0.addElement("id", false);
         var0.addElement("stamp", false);
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         var0.addElement("vx", false);
         var0.addElement("vy", false);
         var0.addElement("vz", false);
         var0.addElement("yRot", false);
         var0.addElement("xRot", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final MunitionFlightMessage of(@NotNull FastThrowableProjectile entity, int stamp) {
         Intrinsics.checkNotNullParameter(entity, "entity");
         Vec3 motion = entity.getDeltaMovement();
         return new MunitionFlightMessage(
            entity.getId(),
            stamp,
            entity.getX(),
            entity.getY(),
            entity.getZ(),
            (float)motion.x,
            (float)motion.y,
            (float)motion.z,
            entity.getYRot(),
            entity.getXRot()
         );
      }

      @NotNull
      public final KSerializer<MunitionFlightMessage> serializer() {
         return (KSerializer<MunitionFlightMessage>)MunitionFlightMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
