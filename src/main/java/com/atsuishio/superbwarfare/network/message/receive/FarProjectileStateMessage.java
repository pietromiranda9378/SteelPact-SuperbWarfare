package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.FarProjectilePlayback;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import java.util.Collection;
import java.util.Iterator;
import java.util.function.Supplier;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FarProjectileStateMessage extends ClientPacketPayload {
   @NotNull
   public static final FarProjectileStateMessage.Companion Companion = new FarProjectileStateMessage.Companion(null);
   private final int id;
   @NotNull
   private final String uuid;
   private final boolean paused;
   private final double x;
   private final double y;
   private final double z;
   private final double vx;
   private final double vy;
   private final double vz;
   private final int simulationTick;

   public FarProjectileStateMessage(
      int id, @NotNull String uuid, boolean paused, double x, double y, double z, double vx, double vy, double vz, int simulationTick
   ) {
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      super();
      this.id = id;
      this.uuid = uuid;
      this.paused = paused;
      this.x = x;
      this.y = y;
      this.z = z;
      this.vx = vx;
      this.vy = vy;
      this.vz = vz;
      this.simulationTick = simulationTick;
   }

   // $VF: synthetic method
   public FarProjectileStateMessage(
      int var1,
      String var2,
      boolean var3,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      int var16,
      int var17,
      DefaultConstructorMarker var18
   ) {
      if ((var17 & 512) != 0) {
         var16 = 0;
      }

      this(var1, var2, var3, var4, var6, var8, var10, var12, var14, var16);
   }

   public final int getId() {
      return this.id;
   }

   @NotNull
   public final String getUuid() {
      return this.uuid;
   }

   public final boolean getPaused() {
      return this.paused;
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

   public final double getVx() {
      return this.vx;
   }

   public final double getVy() {
      return this.vy;
   }

   public final double getVz() {
      return this.vz;
   }

   public final int getSimulationTick() {
      return this.simulationTick;
   }

   public FarProjectileStateMessage(@NotNull Entity entity, boolean paused) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      int var10001 = entity.getId();
      String var10002 = entity.getStringUUID();
      Intrinsics.checkNotNullExpressionValue(var10002, "getStringUUID(...)");
      this(
         var10001,
         var10002,
         paused,
         entity.getX(),
         entity.getY(),
         entity.getZ(),
         entity.getDeltaMovement().x,
         entity.getDeltaMovement().y,
         entity.getDeltaMovement().z,
         entity.tickCount
      );
   }

   public final boolean valid() {
      if (this.uuid.length() == 36) {
         Double[] $this$all$iv = new Double[]{this.x, this.y, this.z, this.vx, this.vy, this.vz};
         var $this$all$ivx = CollectionsKt.listOf($this$all$iv);
         int $i$f$all = 0;
         boolean var10000;
         if ($this$all$ivx instanceof Collection && ((Collection)$this$all$ivx).isEmpty()) {
            var10000 = true;
         } else {
            Iterator var3 = $this$all$ivx.iterator();

            while (true) {
               if (!var3.hasNext()) {
                  var10000 = true;
                  break;
               }

               Object element$iv = var3.next();
               double p0 = ((Number)element$iv).doubleValue();
               int $i$a$_all_FarProjectileStateMessage$valid$1 = 0;
               if (Double.isInfinite(p0) || Double.isNaN(p0)) {
                  var10000 = false;
                  break;
               }
            }
         }

         if (var10000 && Math.abs(this.x) <= 3.0E7 && Math.abs(this.z) <= 3.0E7 && Math.abs(this.y) <= 2.0E7) {
            int var11 = this.simulationTick;
            if (0 <= var11 ? var11 < 40001 : false) {
               return true;
            }
         }
      }

      return false;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.valid()) {
         FarProjectilePlayback.INSTANCE.accept(this);
      }
   }

   public final int component1() {
      return this.id;
   }

   @NotNull
   public final String component2() {
      return this.uuid;
   }

   public final boolean component3() {
      return this.paused;
   }

   public final double component4() {
      return this.x;
   }

   public final double component5() {
      return this.y;
   }

   public final double component6() {
      return this.z;
   }

   public final double component7() {
      return this.vx;
   }

   public final double component8() {
      return this.vy;
   }

   public final double component9() {
      return this.vz;
   }

   public final int component10() {
      return this.simulationTick;
   }

   @NotNull
   public final FarProjectileStateMessage copy(
      int id, @NotNull String uuid, boolean paused, double x, double y, double z, double vx, double vy, double vz, int simulationTick
   ) {
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      return new FarProjectileStateMessage(id, uuid, paused, x, y, z, vx, vy, vz, simulationTick);
   }

   // $VF: synthetic method
   public static FarProjectileStateMessage copy$default(
      FarProjectileStateMessage var0,
      int var1,
      String var2,
      boolean var3,
      double var4,
      double var6,
      double var8,
      double var10,
      double var12,
      double var14,
      int var16,
      int var17,
      Object var18
   ) {
      if ((var17 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var17 & 2) != 0) {
         var2 = var0.uuid;
      }

      if ((var17 & 4) != 0) {
         var3 = var0.paused;
      }

      if ((var17 & 8) != 0) {
         var4 = var0.x;
      }

      if ((var17 & 16) != 0) {
         var6 = var0.y;
      }

      if ((var17 & 32) != 0) {
         var8 = var0.z;
      }

      if ((var17 & 64) != 0) {
         var10 = var0.vx;
      }

      if ((var17 & 128) != 0) {
         var12 = var0.vy;
      }

      if ((var17 & 256) != 0) {
         var14 = var0.vz;
      }

      if ((var17 & 512) != 0) {
         var16 = var0.simulationTick;
      }

      return var0.copy(var1, var2, var3, var4, var6, var8, var10, var12, var14, var16);
   }

   @NotNull
   @Override
   public String toString() {
      return "FarProjectileStateMessage(id="
         + this.id
         + ", uuid="
         + this.uuid
         + ", paused="
         + this.paused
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
         + ", simulationTick="
         + this.simulationTick
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.id);
      result = result * 31 + this.uuid.hashCode();
      result = result * 31 + Boolean.hashCode(this.paused);
      result = result * 31 + Double.hashCode(this.x);
      result = result * 31 + Double.hashCode(this.y);
      result = result * 31 + Double.hashCode(this.z);
      result = result * 31 + Double.hashCode(this.vx);
      result = result * 31 + Double.hashCode(this.vy);
      result = result * 31 + Double.hashCode(this.vz);
      return result * 31 + Integer.hashCode(this.simulationTick);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FarProjectileStateMessage var2)) {
         return false;
      } else if (this.id != var2.id) {
         return false;
      } else if (!Intrinsics.areEqual(this.uuid, var2.uuid)) {
         return false;
      } else if (this.paused != var2.paused) {
         return false;
      } else if (Double.compare(this.x, var2.x) != 0) {
         return false;
      } else if (Double.compare(this.y, var2.y) != 0) {
         return false;
      } else if (Double.compare(this.z, var2.z) != 0) {
         return false;
      } else if (Double.compare(this.vx, var2.vx) != 0) {
         return false;
      } else if (Double.compare(this.vy, var2.vy) != 0) {
         return false;
      } else {
         return Double.compare(this.vz, var2.vz) != 0 ? false : this.simulationTick == var2.simulationTick;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FarProjectileStateMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.id);
      output.encodeStringElement(serialDesc, 1, self.uuid);
      output.encodeBooleanElement(serialDesc, 2, self.paused);
      output.encodeDoubleElement(serialDesc, 3, self.x);
      output.encodeDoubleElement(serialDesc, 4, self.y);
      output.encodeDoubleElement(serialDesc, 5, self.z);
      output.encodeDoubleElement(serialDesc, 6, self.vx);
      output.encodeDoubleElement(serialDesc, 7, self.vy);
      output.encodeDoubleElement(serialDesc, 8, self.vz);
      if (output.shouldEncodeElementDefault(serialDesc, 9) ? true : self.simulationTick != 0) {
         output.encodeIntElement(serialDesc, 9, self.simulationTick);
      }
   }

   // $VF: synthetic method
   public FarProjectileStateMessage(
      int seen0,
      int id,
      String uuid,
      boolean paused,
      double x,
      double y,
      double z,
      double vx,
      double vy,
      double vz,
      int simulationTick,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (511 != (511 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 511, FarProjectileStateMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.uuid = uuid;
      this.paused = paused;
      this.x = x;
      this.y = y;
      this.z = z;
      this.vx = vx;
      this.vy = vy;
      this.vz = vz;
      if ((seen0 & 512) == 0) {
         this.simulationTick = 0;
      } else {
         this.simulationTick = simulationTick;
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FarProjectileStateMessage> {
      @NotNull
      public static final FarProjectileStateMessage.$serializer INSTANCE = new FarProjectileStateMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FarProjectileStateMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FarProjectileStateMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FarProjectileStateMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         String var7 = null;
         boolean var8 = false;
         double var9 = 0.0;
         double var11 = 0.0;
         double var13 = 0.0;
         double var15 = 0.0;
         double var17 = 0.0;
         double var19 = 0.0;
         int var21 = 0;
         CompositeDecoder var22 = decoder.beginStructure(var2);
         if (var22.decodeSequentially()) {
            var6 = var22.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var22.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = var22.decodeBooleanElement(var2, 2);
            var5 |= 4;
            var9 = var22.decodeDoubleElement(var2, 3);
            var5 |= 8;
            var11 = var22.decodeDoubleElement(var2, 4);
            var5 |= 16;
            var13 = var22.decodeDoubleElement(var2, 5);
            var5 |= 32;
            var15 = var22.decodeDoubleElement(var2, 6);
            var5 |= 64;
            var17 = var22.decodeDoubleElement(var2, 7);
            var5 |= 128;
            var19 = var22.decodeDoubleElement(var2, 8);
            var5 |= 256;
            var21 = var22.decodeIntElement(var2, 9);
            var5 |= 512;
         } else {
            while (var3) {
               int var4 = var22.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var22.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var22.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var22.decodeBooleanElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var22.decodeDoubleElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var11 = var22.decodeDoubleElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var13 = var22.decodeDoubleElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var15 = var22.decodeDoubleElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var17 = var22.decodeDoubleElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var19 = var22.decodeDoubleElement(var2, 8);
                     var5 |= 256;
                     break;
                  case 9:
                     var21 = var22.decodeIntElement(var2, 9);
                     var5 |= 512;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var22.endStructure(var2);
         return new FarProjectileStateMessage(var5, var6, var7, var8, var9, var11, var13, var15, var17, var19, var21, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            DoubleSerializer.INSTANCE,
            IntSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FarProjectileStateMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FarProjectileStateMessage", INSTANCE, 10
         );
         var0.addElement("id", false);
         var0.addElement("uuid", false);
         var0.addElement("paused", false);
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         var0.addElement("vx", false);
         var0.addElement("vy", false);
         var0.addElement("vz", false);
         var0.addElement("simulationTick", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FarProjectileStateMessage> serializer() {
         return (KSerializer<FarProjectileStateMessage>)FarProjectileStateMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
