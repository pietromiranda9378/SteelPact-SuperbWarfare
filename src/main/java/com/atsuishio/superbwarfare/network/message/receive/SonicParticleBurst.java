package com.atsuishio.superbwarfare.network.message.receive;

import java.util.Collection;
import java.util.Iterator;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SonicParticleBurst {
   @NotNull
   public static final SonicParticleBurst.Companion Companion = new SonicParticleBurst.Companion(null);
   @NotNull
   private final String particle;
   private final double x;
   private final double y;
   private final double z;
   private final int count;
   private final double dx;
   private final double dy;
   private final double dz;
   private final double speed;

   public SonicParticleBurst(@NotNull String particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
      Intrinsics.checkNotNullParameter(particle, "particle");
      super();
      this.particle = particle;
      this.x = x;
      this.y = y;
      this.z = z;
      this.count = count;
      this.dx = dx;
      this.dy = dy;
      this.dz = dz;
      this.speed = speed;
   }

   @NotNull
   public final String getParticle() {
      return this.particle;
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

   public final int getCount() {
      return this.count;
   }

   public final double getDx() {
      return this.dx;
   }

   public final double getDy() {
      return this.dy;
   }

   public final double getDz() {
      return this.dz;
   }

   public final double getSpeed() {
      return this.speed;
   }

   public final boolean valid(@NotNull Vec3 center) {
      Intrinsics.checkNotNullParameter(center, "center");
      if (this.particle.length() <= 128) {
         int $this$all$iv = this.count;
         if (0 <= $this$all$iv ? $this$all$iv < 513 : false) {
            Double[] var11 = new Double[]{this.x, this.y, this.z, this.dx, this.dy, this.dz, this.speed};
            var $this$all$ivx = CollectionsKt.listOf(var11);
            int $i$f$all = 0;
            boolean var10000;
            if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
               var10000 = true;
            } else {
               Iterator var4 = $this$all$ivx.iterator();

               while (true) {
                  if (!var4.hasNext()) {
                     var10000 = true;
                     break;
                  }

                  Object element$iv = var4.next();
                  double it = ((Number)element$iv).doubleValue();
                  int $i$a$-all-SonicParticleBurst$valid$1 = 0;
                  if (Double.isInfinite(it) || Double.isNaN(it)) {
                     var10000 = false;
                     break;
                  }
               }
            }

            if (var10000
               && center.distanceToSqr(this.x, this.y, this.z) < 256.0
               && Math.abs(this.dx) <= 4.0
               && Math.abs(this.dy) <= 4.0
               && Math.abs(this.dz) <= 4.0) {
               double var13 = this.speed;
               if (0.0 <= var13 ? var13 <= 4.0 : false) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @NotNull
   public final String component1() {
      return this.particle;
   }

   public final double component2() {
      return this.x;
   }

   public final double component3() {
      return this.y;
   }

   public final double component4() {
      return this.z;
   }

   public final int component5() {
      return this.count;
   }

   public final double component6() {
      return this.dx;
   }

   public final double component7() {
      return this.dy;
   }

   public final double component8() {
      return this.dz;
   }

   public final double component9() {
      return this.speed;
   }

   @NotNull
   public final SonicParticleBurst copy(@NotNull String particle, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
      Intrinsics.checkNotNullParameter(particle, "particle");
      return new SonicParticleBurst(particle, x, y, z, count, dx, dy, dz, speed);
   }

   // $VF: synthetic method
   public static SonicParticleBurst copy$default(
      SonicParticleBurst var0,
      String var1,
      double var2,
      double var4,
      double var6,
      int var8,
      double var9,
      double var11,
      double var13,
      double var15,
      int var17,
      Object var18
   ) {
      if ((var17 & 1) != 0) {
         var1 = var0.particle;
      }

      if ((var17 & 2) != 0) {
         var2 = var0.x;
      }

      if ((var17 & 4) != 0) {
         var4 = var0.y;
      }

      if ((var17 & 8) != 0) {
         var6 = var0.z;
      }

      if ((var17 & 16) != 0) {
         var8 = var0.count;
      }

      if ((var17 & 32) != 0) {
         var9 = var0.dx;
      }

      if ((var17 & 64) != 0) {
         var11 = var0.dy;
      }

      if ((var17 & 128) != 0) {
         var13 = var0.dz;
      }

      if ((var17 & 256) != 0) {
         var15 = var0.speed;
      }

      return var0.copy(var1, var2, var4, var6, var8, var9, var11, var13, var15);
   }

   @NotNull
   @Override
   public String toString() {
      return "SonicParticleBurst(particle="
         + this.particle
         + ", x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ", count="
         + this.count
         + ", dx="
         + this.dx
         + ", dy="
         + this.dy
         + ", dz="
         + this.dz
         + ", speed="
         + this.speed
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.particle.hashCode();
      result = result * 31 + Double.hashCode(this.x);
      result = result * 31 + Double.hashCode(this.y);
      result = result * 31 + Double.hashCode(this.z);
      result = result * 31 + Integer.hashCode(this.count);
      result = result * 31 + Double.hashCode(this.dx);
      result = result * 31 + Double.hashCode(this.dy);
      result = result * 31 + Double.hashCode(this.dz);
      return result * 31 + Double.hashCode(this.speed);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SonicParticleBurst var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.particle, var2.particle)) {
         return false;
      } else if (Double.compare(this.x, var2.x) != 0) {
         return false;
      } else if (Double.compare(this.y, var2.y) != 0) {
         return false;
      } else if (Double.compare(this.z, var2.z) != 0) {
         return false;
      } else if (this.count != var2.count) {
         return false;
      } else if (Double.compare(this.dx, var2.dx) != 0) {
         return false;
      } else if (Double.compare(this.dy, var2.dy) != 0) {
         return false;
      } else {
         return Double.compare(this.dz, var2.dz) != 0 ? false : Double.compare(this.speed, var2.speed) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SonicParticleBurst self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeStringElement(serialDesc, 0, self.particle);
      output.encodeDoubleElement(serialDesc, 1, self.x);
      output.encodeDoubleElement(serialDesc, 2, self.y);
      output.encodeDoubleElement(serialDesc, 3, self.z);
      output.encodeIntElement(serialDesc, 4, self.count);
      output.encodeDoubleElement(serialDesc, 5, self.dx);
      output.encodeDoubleElement(serialDesc, 6, self.dy);
      output.encodeDoubleElement(serialDesc, 7, self.dz);
      output.encodeDoubleElement(serialDesc, 8, self.speed);
   }

   // $VF: synthetic method
   public SonicParticleBurst(
      int seen0,
      String particle,
      double x,
      double y,
      double z,
      int count,
      double dx,
      double dy,
      double dz,
      double speed,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (511 != (511 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 511, SonicParticleBurst.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.particle = particle;
      this.x = x;
      this.y = y;
      this.z = z;
      this.count = count;
      this.dx = dx;
      this.dy = dy;
      this.dz = dz;
      this.speed = speed;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SonicParticleBurst> {
      @NotNull
      public static final SonicParticleBurst.$serializer INSTANCE = new SonicParticleBurst.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SonicParticleBurst value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SonicParticleBurst.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SonicParticleBurst deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         String var6 = null;
         double var7 = 0.0;
         double var9 = 0.0;
         double var11 = 0.0;
         int var13 = 0;
         double var14 = 0.0;
         double var16 = 0.0;
         double var18 = 0.0;
         double var20 = 0.0;
         CompositeDecoder var22 = decoder.beginStructure(var2);
         if (var22.decodeSequentially()) {
            var6 = var22.decodeStringElement(var2, 0);
            var5 |= 1;
            var7 = var22.decodeDoubleElement(var2, 1);
            var5 |= 2;
            var9 = var22.decodeDoubleElement(var2, 2);
            var5 |= 4;
            var11 = var22.decodeDoubleElement(var2, 3);
            var5 |= 8;
            var13 = var22.decodeIntElement(var2, 4);
            var5 |= 16;
            var14 = var22.decodeDoubleElement(var2, 5);
            var5 |= 32;
            var16 = var22.decodeDoubleElement(var2, 6);
            var5 |= 64;
            var18 = var22.decodeDoubleElement(var2, 7);
            var5 |= 128;
            var20 = var22.decodeDoubleElement(var2, 8);
            var5 |= 256;
         } else {
            while (var3) {
               int var4 = var22.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var22.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var22.decodeDoubleElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var9 = var22.decodeDoubleElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var11 = var22.decodeDoubleElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var13 = var22.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var14 = var22.decodeDoubleElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var16 = var22.decodeDoubleElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var18 = var22.decodeDoubleElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var20 = var22.decodeDoubleElement(var2, 8);
                     var5 |= 256;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var22.endStructure(var2);
         return new SonicParticleBurst(var5, var6, var7, var9, var11, var13, var14, var16, var18, var20, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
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
         this.serialize(encoder, (SonicParticleBurst)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.SonicParticleBurst", INSTANCE, 9
         );
         var0.addElement("particle", false);
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         var0.addElement("count", false);
         var0.addElement("dx", false);
         var0.addElement("dy", false);
         var0.addElement("dz", false);
         var0.addElement("speed", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SonicParticleBurst> serializer() {
         return (KSerializer<SonicParticleBurst>)SonicParticleBurst.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
