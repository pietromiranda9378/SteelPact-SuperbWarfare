package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.client.ClientProjectileTerrainImpacts;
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
import kotlinx.serialization.internal.BooleanSerializer;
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
public final class ClientMotionSyncMessage extends ClientPacketPayload {
   @NotNull
   public static final ClientMotionSyncMessage.Companion Companion = new ClientMotionSyncMessage.Companion(null);
   private final int id;
   private final float x;
   private final float y;
   private final float z;
   private final int tick;
   private final boolean positioned;
   private final double px;
   private final double py;
   private final double pz;

   public ClientMotionSyncMessage(int id, float x, float y, float z, int tick, boolean positioned, double px, double py, double pz) {
      this.id = id;
      this.x = x;
      this.y = y;
      this.z = z;
      this.tick = tick;
      this.positioned = positioned;
      this.px = px;
      this.py = py;
      this.pz = pz;
   }

   // $VF: synthetic method
   public ClientMotionSyncMessage(
      int var1, float var2, float var3, float var4, int var5, boolean var6, double var7, double var9, double var11, int var13, DefaultConstructorMarker var14
   ) {
      if ((var13 & 16) != 0) {
         var5 = -1;
      }

      if ((var13 & 32) != 0) {
         var6 = false;
      }

      if ((var13 & 64) != 0) {
         var7 = 0.0;
      }

      if ((var13 & 128) != 0) {
         var9 = 0.0;
      }

      if ((var13 & 256) != 0) {
         var11 = 0.0;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var9, var11);
   }

   public final int getId() {
      return this.id;
   }

   public final float getX() {
      return this.x;
   }

   public final float getY() {
      return this.y;
   }

   public final float getZ() {
      return this.z;
   }

   public final int getTick() {
      return this.tick;
   }

   public final boolean getPositioned() {
      return this.positioned;
   }

   public final double getPx() {
      return this.px;
   }

   public final double getPy() {
      return this.py;
   }

   public final double getPz() {
      return this.pz;
   }

   public ClientMotionSyncMessage(int id, @NotNull Vec3 motion) {
      Intrinsics.checkNotNullParameter(motion, "motion");
      this(id, (float)motion.x, (float)motion.y, (float)motion.z, 0, false, 0.0, 0.0, 0.0, 496, null);
   }

   public ClientMotionSyncMessage(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      int var10001 = entity.getId();
      Vec3 var10002 = entity.getDeltaMovement();
      Intrinsics.checkNotNullExpressionValue(var10002, "getDeltaMovement(...)");
      this(var10001, var10002);
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      if (var10000 != null) {
         Entity var10 = var10000.getEntity(this.id);
         if (var10 != null) {
            Entity entity = var10;
            if (ClientProjectileTerrainImpacts.ended(entity)) {
               return;
            }

            if (this.positioned && entity instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)entity).smoothsBallisticFlight()) {
               double var3 = this.px;
               if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
                  var3 = this.py;
                  if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
                     var3 = this.pz;
                     if (!Double.isInfinite(var3) && !Double.isNaN(var3)) {
                        float var7 = this.x;
                        if (!Float.isInfinite(var7) && !Float.isNaN(var7)) {
                           float var8 = this.y;
                           if (!Float.isInfinite(var8) && !Float.isNaN(var8)) {
                              float var9 = this.z;
                              if (!Float.isInfinite(var9) && !Float.isNaN(var9)) {
                                 ((SmoothedBallisticProjectile)entity)
                                    .acceptBallisticState(this.tick, new Vec3(this.px, this.py, this.pz), new Vec3(this.x, this.y, this.z));
                                 return;
                              }
                           }
                        }
                     }
                  }
               }
            }

            entity.lerpMotion(this.x, this.y, this.z);
            return;
         }
      }
   }

   public final int component1() {
      return this.id;
   }

   public final float component2() {
      return this.x;
   }

   public final float component3() {
      return this.y;
   }

   public final float component4() {
      return this.z;
   }

   public final int component5() {
      return this.tick;
   }

   public final boolean component6() {
      return this.positioned;
   }

   public final double component7() {
      return this.px;
   }

   public final double component8() {
      return this.py;
   }

   public final double component9() {
      return this.pz;
   }

   @NotNull
   public final ClientMotionSyncMessage copy(int id, float x, float y, float z, int tick, boolean positioned, double px, double py, double pz) {
      return new ClientMotionSyncMessage(id, x, y, z, tick, positioned, px, py, pz);
   }

   // $VF: synthetic method
   public static ClientMotionSyncMessage copy$default(
      ClientMotionSyncMessage var0,
      int var1,
      float var2,
      float var3,
      float var4,
      int var5,
      boolean var6,
      double var7,
      double var9,
      double var11,
      int var13,
      Object var14
   ) {
      if ((var13 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var13 & 2) != 0) {
         var2 = var0.x;
      }

      if ((var13 & 4) != 0) {
         var3 = var0.y;
      }

      if ((var13 & 8) != 0) {
         var4 = var0.z;
      }

      if ((var13 & 16) != 0) {
         var5 = var0.tick;
      }

      if ((var13 & 32) != 0) {
         var6 = var0.positioned;
      }

      if ((var13 & 64) != 0) {
         var7 = var0.px;
      }

      if ((var13 & 128) != 0) {
         var9 = var0.py;
      }

      if ((var13 & 256) != 0) {
         var11 = var0.pz;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var9, var11);
   }

   @NotNull
   @Override
   public String toString() {
      return "ClientMotionSyncMessage(id="
         + this.id
         + ", x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ", tick="
         + this.tick
         + ", positioned="
         + this.positioned
         + ", px="
         + this.px
         + ", py="
         + this.py
         + ", pz="
         + this.pz
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.id);
      result = result * 31 + Float.hashCode(this.x);
      result = result * 31 + Float.hashCode(this.y);
      result = result * 31 + Float.hashCode(this.z);
      result = result * 31 + Integer.hashCode(this.tick);
      result = result * 31 + Boolean.hashCode(this.positioned);
      result = result * 31 + Double.hashCode(this.px);
      result = result * 31 + Double.hashCode(this.py);
      return result * 31 + Double.hashCode(this.pz);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ClientMotionSyncMessage var2)) {
         return false;
      } else if (this.id != var2.id) {
         return false;
      } else if (Float.compare(this.x, var2.x) != 0) {
         return false;
      } else if (Float.compare(this.y, var2.y) != 0) {
         return false;
      } else if (Float.compare(this.z, var2.z) != 0) {
         return false;
      } else if (this.tick != var2.tick) {
         return false;
      } else if (this.positioned != var2.positioned) {
         return false;
      } else if (Double.compare(this.px, var2.px) != 0) {
         return false;
      } else {
         return Double.compare(this.py, var2.py) != 0 ? false : Double.compare(this.pz, var2.pz) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ClientMotionSyncMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.id);
      output.encodeFloatElement(serialDesc, 1, self.x);
      output.encodeFloatElement(serialDesc, 2, self.y);
      output.encodeFloatElement(serialDesc, 3, self.z);
      if (output.shouldEncodeElementDefault(serialDesc, 4) ? true : self.tick != -1) {
         output.encodeIntElement(serialDesc, 4, self.tick);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 5) ? true : self.positioned) {
         output.encodeBooleanElement(serialDesc, 5, self.positioned);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 6) ? true : Double.compare(self.px, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 6, self.px);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 7) ? true : Double.compare(self.py, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 7, self.py);
      }

      if (output.shouldEncodeElementDefault(serialDesc, 8) ? true : Double.compare(self.pz, 0.0) != 0) {
         output.encodeDoubleElement(serialDesc, 8, self.pz);
      }
   }

   // $VF: synthetic method
   public ClientMotionSyncMessage(
      int seen0,
      int id,
      float x,
      float y,
      float z,
      int tick,
      boolean positioned,
      double px,
      double py,
      double pz,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (15 != (15 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 15, ClientMotionSyncMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.x = x;
      this.y = y;
      this.z = z;
      if ((seen0 & 16) == 0) {
         this.tick = -1;
      } else {
         this.tick = tick;
      }

      if ((seen0 & 32) == 0) {
         this.positioned = false;
      } else {
         this.positioned = positioned;
      }

      if ((seen0 & 64) == 0) {
         this.px = 0.0;
      } else {
         this.px = px;
      }

      if ((seen0 & 128) == 0) {
         this.py = 0.0;
      } else {
         this.py = py;
      }

      if ((seen0 & 256) == 0) {
         this.pz = 0.0;
      } else {
         this.pz = pz;
      }
   }

   @JvmStatic
   @NotNull
   public static final ClientMotionSyncMessage ballistic(@NotNull Entity entity) {
      return Companion.ballistic(entity);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ClientMotionSyncMessage> {
      @NotNull
      public static final ClientMotionSyncMessage.$serializer INSTANCE = new ClientMotionSyncMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ClientMotionSyncMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ClientMotionSyncMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ClientMotionSyncMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         float var7 = 0.0F;
         float var8 = 0.0F;
         float var9 = 0.0F;
         int var10 = 0;
         boolean var11 = false;
         double var12 = 0.0;
         double var14 = 0.0;
         double var16 = 0.0;
         CompositeDecoder var18 = decoder.beginStructure(var2);
         if (var18.decodeSequentially()) {
            var6 = var18.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var18.decodeFloatElement(var2, 1);
            var5 |= 2;
            var8 = var18.decodeFloatElement(var2, 2);
            var5 |= 4;
            var9 = var18.decodeFloatElement(var2, 3);
            var5 |= 8;
            var10 = var18.decodeIntElement(var2, 4);
            var5 |= 16;
            var11 = var18.decodeBooleanElement(var2, 5);
            var5 |= 32;
            var12 = var18.decodeDoubleElement(var2, 6);
            var5 |= 64;
            var14 = var18.decodeDoubleElement(var2, 7);
            var5 |= 128;
            var16 = var18.decodeDoubleElement(var2, 8);
            var5 |= 256;
         } else {
            while (var3) {
               int var4 = var18.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var18.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var18.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var18.decodeFloatElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var18.decodeFloatElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var18.decodeIntElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var18.decodeBooleanElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = var18.decodeDoubleElement(var2, 6);
                     var5 |= 64;
                     break;
                  case 7:
                     var14 = var18.decodeDoubleElement(var2, 7);
                     var5 |= 128;
                     break;
                  case 8:
                     var16 = var18.decodeDoubleElement(var2, 8);
                     var5 |= 256;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var18.endStructure(var2);
         return new ClientMotionSyncMessage(var5, var6, var7, var8, var9, var10, var11, var12, var14, var16, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            FloatSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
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
         this.serialize(encoder, (ClientMotionSyncMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ClientMotionSyncMessage", INSTANCE, 9
         );
         var0.addElement("id", false);
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         var0.addElement("tick", true);
         var0.addElement("positioned", true);
         var0.addElement("px", true);
         var0.addElement("py", true);
         var0.addElement("pz", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final ClientMotionSyncMessage ballistic(@NotNull Entity entity) {
         Intrinsics.checkNotNullParameter(entity, "entity");
         Vec3 motion = entity.getDeltaMovement();
         return new ClientMotionSyncMessage(
            entity.getId(), (float)motion.x, (float)motion.y, (float)motion.z, entity.tickCount, true, entity.getX(), entity.getY(), entity.getZ()
         );
      }

      @NotNull
      public final KSerializer<ClientMotionSyncMessage> serializer() {
         return (KSerializer<ClientMotionSyncMessage>)ClientMotionSyncMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
