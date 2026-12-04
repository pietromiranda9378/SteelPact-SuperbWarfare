package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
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
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.ShortSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class VehicleMovementMessage extends ServerPacketPayload {
   @NotNull
   public static final VehicleMovementMessage.Companion Companion = new VehicleMovementMessage.Companion(null);
   private final short keys;
   private final float opticalZoom;

   public VehicleMovementMessage(short keys, float opticalZoom) {
      this.keys = keys;
      this.opticalZoom = opticalZoom;
   }

   // $VF: synthetic method
   public VehicleMovementMessage(short var1, float var2, int var3, DefaultConstructorMarker var4) {
      if ((var3 & 2) != 0) {
         var2 = 1.0F;
      }

      this(var1, var2);
   }

   public final short getKeys() {
      return this.keys;
   }

   public final float getOpticalZoom() {
      return this.opticalZoom;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      Entity entity = player.getVehicle();
      if (entity instanceof VehicleEntity) {
         ((VehicleEntity)entity).acceptVehicleAimOpticalZoom((Entity)player, this.opticalZoom);
      }

      ItemStack stack = player.getMainHandItem();
      CompoundTag tag = stack.getOrCreateTag();
      VehicleEntity var8;
      if (entity instanceof VehicleEntity && ((VehicleEntity)entity).getFirstPassenger() == player) {
         var8 = (VehicleEntity)entity;
      } else {
         if (entity instanceof VehicleEntity && AircraftCountermeasures.Companion.isAircraft((VehicleEntity)entity)) {
            ((VehicleEntity)entity).acceptCrewCountermeasureInput(player, this.keys);
            return;
         }

         if (!stack.is((Item)ModItems.MONITOR.get()) || !tag.getBoolean("Using") || !tag.getBoolean("Linked")) {
            return;
         }

         Level var10000 = player.level();
         Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
         String var10001 = tag.getString("LinkedDrone");
         Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
         DroneEntity var7 = EntityFindUtil.findDrone(var10000, var10001);
         if (var7 == null) {
            return;
         }

         var8 = var7;
      }

      VehicleEntity vehicle = var8;
      vehicle.processInput(this.keys);
   }

   public final short component1() {
      return this.keys;
   }

   public final float component2() {
      return this.opticalZoom;
   }

   @NotNull
   public final VehicleMovementMessage copy(short keys, float opticalZoom) {
      return new VehicleMovementMessage(keys, opticalZoom);
   }

   // $VF: synthetic method
   public static VehicleMovementMessage copy$default(VehicleMovementMessage var0, short var1, float var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.keys;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.opticalZoom;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleMovementMessage(keys=" + this.keys + ", opticalZoom=" + this.opticalZoom + ")";
   }

   @Override
   public int hashCode() {
      int result = Short.hashCode(this.keys);
      return result * 31 + Float.hashCode(this.opticalZoom);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleMovementMessage var2)) {
         return false;
      } else {
         return this.keys != var2.keys ? false : Float.compare(this.opticalZoom, var2.opticalZoom) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(VehicleMovementMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeShortElement(serialDesc, 0, self.keys);
      if (output.shouldEncodeElementDefault(serialDesc, 1) ? true : Float.compare(self.opticalZoom, 1.0F) != 0) {
         output.encodeFloatElement(serialDesc, 1, self.opticalZoom);
      }
   }

   // $VF: synthetic method
   public VehicleMovementMessage(int seen0, short keys, float opticalZoom, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, VehicleMovementMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.keys = keys;
      if ((seen0 & 2) == 0) {
         this.opticalZoom = 1.0F;
      } else {
         this.opticalZoom = opticalZoom;
      }
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<VehicleMovementMessage> {
      @NotNull
      public static final VehicleMovementMessage.$serializer INSTANCE = new VehicleMovementMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull VehicleMovementMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         VehicleMovementMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final VehicleMovementMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         short var6 = 0;
         float var7 = 0.0F;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeShortElement(var2, 0);
            var5 |= 1;
            var7 = var8.decodeFloatElement(var2, 1);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeShortElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var8.decodeFloatElement(var2, 1);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new VehicleMovementMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{ShortSerializer.INSTANCE, FloatSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (VehicleMovementMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.VehicleMovementMessage", INSTANCE, 2
         );
         var0.addElement("keys", false);
         var0.addElement("opticalZoom", true);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<VehicleMovementMessage> serializer() {
         return (KSerializer<VehicleMovementMessage>)VehicleMovementMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
