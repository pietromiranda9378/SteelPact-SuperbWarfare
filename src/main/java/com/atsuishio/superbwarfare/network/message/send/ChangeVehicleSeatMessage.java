package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ChangeVehicleSeatMessage extends ServerPacketPayload {
   @NotNull
   public static final ChangeVehicleSeatMessage.Companion Companion = new ChangeVehicleSeatMessage.Companion(null);
   private final int index;

   public ChangeVehicleSeatMessage(int index) {
      this.index = index;
   }

   public final int getIndex() {
      return this.index;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      Entity var4 = player.getVehicle();
      VehicleEntity var10000 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
      if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) != null) {
         VehicleEntity vehicle = var10000;
         vehicle.changeSeat((Entity)player, this.index);
      }
   }

   public final int component1() {
      return this.index;
   }

   @NotNull
   public final ChangeVehicleSeatMessage copy(int index) {
      return new ChangeVehicleSeatMessage(index);
   }

   // $VF: synthetic method
   public static ChangeVehicleSeatMessage copy$default(ChangeVehicleSeatMessage var0, int var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.index;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "ChangeVehicleSeatMessage(index=" + this.index + ")";
   }

   @Override
   public int hashCode() {
      return Integer.hashCode(this.index);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof ChangeVehicleSeatMessage var2) ? false : this.index == var2.index;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ChangeVehicleSeatMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.index);
   }

   // $VF: synthetic method
   public ChangeVehicleSeatMessage(int seen0, int index, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, ChangeVehicleSeatMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.index = index;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ChangeVehicleSeatMessage> {
      @NotNull
      public static final ChangeVehicleSeatMessage.$serializer INSTANCE = new ChangeVehicleSeatMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ChangeVehicleSeatMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ChangeVehicleSeatMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ChangeVehicleSeatMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         int var6 = 0;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = var7.decodeIntElement(var2, 0);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var7.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new ChangeVehicleSeatMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ChangeVehicleSeatMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.ChangeVehicleSeatMessage", INSTANCE, 1
         );
         var0.addElement("index", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ChangeVehicleSeatMessage> serializer() {
         return (KSerializer<ChangeVehicleSeatMessage>)ChangeVehicleSeatMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
