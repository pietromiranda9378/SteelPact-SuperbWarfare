package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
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
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SwitchVehicleWeaponMessage extends ServerPacketPayload {
   @NotNull
   public static final SwitchVehicleWeaponMessage.Companion Companion = new SwitchVehicleWeaponMessage.Companion(null);
   private final int index;
   private final double value;
   private final boolean isScroll;

   public SwitchVehicleWeaponMessage(int index, double value, boolean isScroll) {
      this.index = index;
      this.value = value;
      this.isScroll = isScroll;
   }

   public final int getIndex() {
      return this.index;
   }

   public final double getValue() {
      return this.value;
   }

   public final boolean isScroll() {
      return this.isScroll;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      Entity boundedValue = player.getVehicle();
      VehicleEntity var10000 = boundedValue instanceof VehicleEntity ? (VehicleEntity)boundedValue : null;
      if ((boundedValue instanceof VehicleEntity ? (VehicleEntity)boundedValue : null) != null) {
         VehicleEntity vehicle = var10000;
         int actualSeatIndex = vehicle.getSeatIndex((Entity)player);
         if (this.index == actualSeatIndex) {
            double var7 = this.value;
            if (!Double.isInfinite(var7) && !Double.isNaN(var7) && vehicle.hasWeapon(actualSeatIndex)) {
               int boundedValuex = this.isScroll ? RangesKt.coerceIn(this.value > 0.0 ? Mth.ceil(this.value) : Mth.floor(this.value), -1, 1) : (int)this.value;
               vehicle.changeWeapon(actualSeatIndex, boundedValuex, this.isScroll);
               return;
            }
         }
      }
   }

   public final int component1() {
      return this.index;
   }

   public final double component2() {
      return this.value;
   }

   public final boolean component3() {
      return this.isScroll;
   }

   @NotNull
   public final SwitchVehicleWeaponMessage copy(int index, double value, boolean isScroll) {
      return new SwitchVehicleWeaponMessage(index, value, isScroll);
   }

   // $VF: synthetic method
   public static SwitchVehicleWeaponMessage copy$default(SwitchVehicleWeaponMessage var0, int var1, double var2, boolean var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.index;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.value;
      }

      if ((var5 & 4) != 0) {
         var4 = var0.isScroll;
      }

      return var0.copy(var1, var2, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "SwitchVehicleWeaponMessage(index=" + this.index + ", value=" + this.value + ", isScroll=" + this.isScroll + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.index);
      result = result * 31 + Double.hashCode(this.value);
      return result * 31 + Boolean.hashCode(this.isScroll);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SwitchVehicleWeaponMessage var2)) {
         return false;
      } else if (this.index != var2.index) {
         return false;
      } else {
         return Double.compare(this.value, var2.value) != 0 ? false : this.isScroll == var2.isScroll;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SwitchVehicleWeaponMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.index);
      output.encodeDoubleElement(serialDesc, 1, self.value);
      output.encodeBooleanElement(serialDesc, 2, self.isScroll);
   }

   // $VF: synthetic method
   public SwitchVehicleWeaponMessage(int seen0, int index, double value, boolean isScroll, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, SwitchVehicleWeaponMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.index = index;
      this.value = value;
      this.isScroll = isScroll;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SwitchVehicleWeaponMessage> {
      @NotNull
      public static final SwitchVehicleWeaponMessage.$serializer INSTANCE = new SwitchVehicleWeaponMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SwitchVehicleWeaponMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SwitchVehicleWeaponMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SwitchVehicleWeaponMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         double var7 = 0.0;
         boolean var9 = false;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = var10.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var10.decodeDoubleElement(var2, 1);
            var5 |= 2;
            var9 = var10.decodeBooleanElement(var2, 2);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var10.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var10.decodeDoubleElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var9 = var10.decodeBooleanElement(var2, 2);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new SwitchVehicleWeaponMessage(var5, var6, var7, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, DoubleSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (SwitchVehicleWeaponMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.SwitchVehicleWeaponMessage", INSTANCE, 3
         );
         var0.addElement("index", false);
         var0.addElement("value", false);
         var0.addElement("isScroll", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SwitchVehicleWeaponMessage> serializer() {
         return (KSerializer<SwitchVehicleWeaponMessage>)SwitchVehicleWeaponMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
