package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class VehicleBlastImpulseMessage extends ClientPacketPayload {
   @NotNull
   public static final VehicleBlastImpulseMessage.Companion Companion = new VehicleBlastImpulseMessage.Companion(null);
   private final int entityId;
   private final float vx;
   private final float vy;
   private final float vz;
   private final float yawSpin;
   private final float pitchSpin;
   private final float rollSpin;

   public VehicleBlastImpulseMessage(int entityId, float vx, float vy, float vz, float yawSpin, float pitchSpin, float rollSpin) {
      this.entityId = entityId;
      this.vx = vx;
      this.vy = vy;
      this.vz = vz;
      this.yawSpin = yawSpin;
      this.pitchSpin = pitchSpin;
      this.rollSpin = rollSpin;
   }

   public final int getEntityId() {
      return this.entityId;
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

   public final float getYawSpin() {
      return this.yawSpin;
   }

   public final float getPitchSpin() {
      return this.pitchSpin;
   }

   public final float getRollSpin() {
      return this.rollSpin;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.valid()) {
         ClientLevel var10000 = MinecraftUtil.getClientLevel();
         Entity var3 = var10000 != null ? var10000.getEntity(this.entityId) : null;
         VehicleEntity var4 = var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null;
         if ((var3 instanceof VehicleEntity ? (VehicleEntity)var3 : null) != null) {
            VehicleEntity vehicle = var4;
            if (vehicle.isControlledByLocalInstance()) {
               vehicle.receiveBlastImpulse(this.vx, this.vy, this.vz, this.yawSpin, this.pitchSpin, this.rollSpin);
            }
         }
      }
   }

   public final boolean valid() {
      Float[] $this$all$iv = new Float[]{this.vx, this.vy, this.vz, this.yawSpin, this.pitchSpin, this.rollSpin};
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
            float it = ((Number)element$iv).floatValue();
            int $i$a$_all_VehicleBlastImpulseMessage$valid$1 = 0;
            if (Float.isInfinite(it) || Float.isNaN(it) || (-64.0F <= it ? !(it <= 64.0F) : true)) {
               var10000 = false;
               break;
            }
         }
      }

      return var10000;
   }

   public final int component1() {
      return this.entityId;
   }

   public final float component2() {
      return this.vx;
   }

   public final float component3() {
      return this.vy;
   }

   public final float component4() {
      return this.vz;
   }

   public final float component5() {
      return this.yawSpin;
   }

   public final float component6() {
      return this.pitchSpin;
   }

   public final float component7() {
      return this.rollSpin;
   }

   @NotNull
   public final VehicleBlastImpulseMessage copy(int entityId, float vx, float vy, float vz, float yawSpin, float pitchSpin, float rollSpin) {
      return new VehicleBlastImpulseMessage(entityId, vx, vy, vz, yawSpin, pitchSpin, rollSpin);
   }

   // $VF: synthetic method
   public static VehicleBlastImpulseMessage copy$default(
      VehicleBlastImpulseMessage var0, int var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8, Object var9
   ) {
      if ((var8 & 1) != 0) {
         var1 = var0.entityId;
      }

      if ((var8 & 2) != 0) {
         var2 = var0.vx;
      }

      if ((var8 & 4) != 0) {
         var3 = var0.vy;
      }

      if ((var8 & 8) != 0) {
         var4 = var0.vz;
      }

      if ((var8 & 16) != 0) {
         var5 = var0.yawSpin;
      }

      if ((var8 & 32) != 0) {
         var6 = var0.pitchSpin;
      }

      if ((var8 & 64) != 0) {
         var7 = var0.rollSpin;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleBlastImpulseMessage(entityId="
         + this.entityId
         + ", vx="
         + this.vx
         + ", vy="
         + this.vy
         + ", vz="
         + this.vz
         + ", yawSpin="
         + this.yawSpin
         + ", pitchSpin="
         + this.pitchSpin
         + ", rollSpin="
         + this.rollSpin
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.entityId);
      result = result * 31 + Float.hashCode(this.vx);
      result = result * 31 + Float.hashCode(this.vy);
      result = result * 31 + Float.hashCode(this.vz);
      result = result * 31 + Float.hashCode(this.yawSpin);
      result = result * 31 + Float.hashCode(this.pitchSpin);
      return result * 31 + Float.hashCode(this.rollSpin);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleBlastImpulseMessage var2)) {
         return false;
      } else if (this.entityId != var2.entityId) {
         return false;
      } else if (Float.compare(this.vx, var2.vx) != 0) {
         return false;
      } else if (Float.compare(this.vy, var2.vy) != 0) {
         return false;
      } else if (Float.compare(this.vz, var2.vz) != 0) {
         return false;
      } else if (Float.compare(this.yawSpin, var2.yawSpin) != 0) {
         return false;
      } else {
         return Float.compare(this.pitchSpin, var2.pitchSpin) != 0 ? false : Float.compare(this.rollSpin, var2.rollSpin) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleBlastImpulseMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.entityId);
      output.encodeFloatElement(serialDesc, 1, self.vx);
      output.encodeFloatElement(serialDesc, 2, self.vy);
      output.encodeFloatElement(serialDesc, 3, self.vz);
      output.encodeFloatElement(serialDesc, 4, self.yawSpin);
      output.encodeFloatElement(serialDesc, 5, self.pitchSpin);
      output.encodeFloatElement(serialDesc, 6, self.rollSpin);
   }

   // $VF: synthetic method
   public VehicleBlastImpulseMessage(
      int seen0,
      int entityId,
      float vx,
      float vy,
      float vz,
      float yawSpin,
      float pitchSpin,
      float rollSpin,
      SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (127 != (127 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 127, VehicleBlastImpulseMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.entityId = entityId;
      this.vx = vx;
      this.vy = vy;
      this.vz = vz;
      this.yawSpin = yawSpin;
      this.pitchSpin = pitchSpin;
      this.rollSpin = rollSpin;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleBlastImpulseMessage> {
      @NotNull
      public static final VehicleBlastImpulseMessage.$serializer INSTANCE = new VehicleBlastImpulseMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleBlastImpulseMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleBlastImpulseMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleBlastImpulseMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         float var7 = 0.0F;
         float var8 = 0.0F;
         float var9 = 0.0F;
         float var10 = 0.0F;
         float var11 = 0.0F;
         float var12 = 0.0F;
         CompositeDecoder var13 = decoder.beginStructure(var2);
         if (var13.decodeSequentially()) {
            var6 = var13.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var13.decodeFloatElement(var2, 1);
            var5 |= 2;
            var8 = var13.decodeFloatElement(var2, 2);
            var5 |= 4;
            var9 = var13.decodeFloatElement(var2, 3);
            var5 |= 8;
            var10 = var13.decodeFloatElement(var2, 4);
            var5 |= 16;
            var11 = var13.decodeFloatElement(var2, 5);
            var5 |= 32;
            var12 = var13.decodeFloatElement(var2, 6);
            var5 |= 64;
         } else {
            while (var3) {
               int var4 = var13.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var13.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var13.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var13.decodeFloatElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var13.decodeFloatElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var13.decodeFloatElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var13.decodeFloatElement(var2, 5);
                     var5 |= 32;
                     break;
                  case 6:
                     var12 = var13.decodeFloatElement(var2, 6);
                     var5 |= 64;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var13.endStructure(var2);
         return new VehicleBlastImpulseMessage(var5, var6, var7, var8, var9, var10, var11, var12, null);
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
         this.serialize(encoder, (VehicleBlastImpulseMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.VehicleBlastImpulseMessage", INSTANCE, 7
         );
         var0.addElement("entityId", false);
         var0.addElement("vx", false);
         var0.addElement("vy", false);
         var0.addElement("vz", false);
         var0.addElement("yawSpin", false);
         var0.addElement("pitchSpin", false);
         var0.addElement("rollSpin", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleBlastImpulseMessage> serializer() {
         return (KSerializer<VehicleBlastImpulseMessage>)VehicleBlastImpulseMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
