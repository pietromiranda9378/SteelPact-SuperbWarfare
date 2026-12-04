package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.api.aircraft.AircraftArmamentManager;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class VehicleActionInputMessage extends ServerPacketPayload {
   @NotNull
   public static final VehicleActionInputMessage.Companion Companion = new VehicleActionInputMessage.Companion(null);
   private final int vehicleId;
   @NotNull
   private final String actionId;
   private final int sequence;
   private final boolean held;
   private static final int MAX_ACTION_ID_LENGTH = 128;

   public VehicleActionInputMessage(int vehicleId, @NotNull String actionId, int sequence, boolean held) {
      Intrinsics.checkNotNullParameter(actionId, "actionId");
      super();
      this.vehicleId = vehicleId;
      this.actionId = actionId;
      this.sequence = sequence;
      this.held = held;
   }

   public final int getVehicleId() {
      return this.vehicleId;
   }

   @NotNull
   public final String getActionId() {
      return this.actionId;
   }

   public final int getSequence() {
      return this.sequence;
   }

   public final boolean getHeld() {
      return this.held;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.actionId.length() <= 128) {
         ResourceLocation var10000 = ResourceLocation.tryParse(this.actionId);
         if (var10000 != null) {
            ResourceLocation parsedActionId = var10000;
            ServerPlayer player = this.sender($this$handler);
            Entity var5 = player.getVehicle();
            VehicleEntity var6 = var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null;
            if ((var5 instanceof VehicleEntity ? (VehicleEntity)var5 : null) != null) {
               VehicleEntity vehicle = var6;
               if (Intrinsics.areEqual(this.actionId, "superbwarfare:cycle_cm_program")) {
                  if (this.held && vehicle.getId() == this.vehicleId) {
                     vehicle.cycleCountermeasureProgram(player);
                  }
               } else if (Intrinsics.areEqual(this.actionId, "superbwarfare:jettison_stores")) {
                  if (this.held && vehicle.getId() == this.vehicleId) {
                     AircraftArmamentManager.jettisonStores(player, vehicle);
                  }
               } else {
                  vehicle.requestVehicleActionInput((Player)player, this.vehicleId, parsedActionId, this.sequence, this.held);
               }
            }
         }
      }
   }

   public final int component1() {
      return this.vehicleId;
   }

   @NotNull
   public final String component2() {
      return this.actionId;
   }

   public final int component3() {
      return this.sequence;
   }

   public final boolean component4() {
      return this.held;
   }

   @NotNull
   public final VehicleActionInputMessage copy(int vehicleId, @NotNull String actionId, int sequence, boolean held) {
      Intrinsics.checkNotNullParameter(actionId, "actionId");
      return new VehicleActionInputMessage(vehicleId, actionId, sequence, held);
   }

   // $VF: synthetic method
   public static VehicleActionInputMessage copy$default(VehicleActionInputMessage var0, int var1, String var2, int var3, boolean var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.vehicleId;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.actionId;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.sequence;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.held;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleActionInputMessage(vehicleId="
         + this.vehicleId
         + ", actionId="
         + this.actionId
         + ", sequence="
         + this.sequence
         + ", held="
         + this.held
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.vehicleId);
      result = result * 31 + this.actionId.hashCode();
      result = result * 31 + Integer.hashCode(this.sequence);
      return result * 31 + Boolean.hashCode(this.held);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleActionInputMessage var2)) {
         return false;
      } else if (this.vehicleId != var2.vehicleId) {
         return false;
      } else if (!Intrinsics.areEqual(this.actionId, var2.actionId)) {
         return false;
      } else {
         return this.sequence != var2.sequence ? false : this.held == var2.held;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleActionInputMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.vehicleId);
      output.encodeStringElement(serialDesc, 1, self.actionId);
      output.encodeIntElement(serialDesc, 2, self.sequence);
      output.encodeBooleanElement(serialDesc, 3, self.held);
   }

   // $VF: synthetic method
   public VehicleActionInputMessage(
      int seen0, int vehicleId, String actionId, int sequence, boolean held, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (15 != (15 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 15, VehicleActionInputMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.vehicleId = vehicleId;
      this.actionId = actionId;
      this.sequence = sequence;
      this.held = held;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleActionInputMessage> {
      @NotNull
      public static final VehicleActionInputMessage.$serializer INSTANCE = new VehicleActionInputMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleActionInputMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleActionInputMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleActionInputMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         String var7 = null;
         int var8 = 0;
         boolean var9 = false;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = var10.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var10.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = var10.decodeIntElement(var2, 2);
            var5 |= 4;
            var9 = var10.decodeBooleanElement(var2, 3);
            var5 |= 8;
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
                     var7 = var10.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var10.decodeIntElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var10.decodeBooleanElement(var2, 3);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new VehicleActionInputMessage(var5, var6, var7, var8, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, StringSerializer.INSTANCE, IntSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (VehicleActionInputMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.VehicleActionInputMessage", INSTANCE, 4
         );
         var0.addElement("vehicleId", false);
         var0.addElement("actionId", false);
         var0.addElement("sequence", false);
         var0.addElement("held", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleActionInputMessage> serializer() {
         return (KSerializer<VehicleActionInputMessage>)VehicleActionInputMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
