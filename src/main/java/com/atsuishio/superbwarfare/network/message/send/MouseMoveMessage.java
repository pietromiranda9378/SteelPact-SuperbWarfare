package com.atsuishio.superbwarfare.network.message.send;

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
import kotlin.ranges.RangesKt;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class MouseMoveMessage extends ServerPacketPayload {
   @NotNull
   public static final MouseMoveMessage.Companion Companion = new MouseMoveMessage.Companion(null);
   private final double speedX;
   private final double speedY;
   private static final double MAX_MOUSE_SPEED = 512.0;

   public MouseMoveMessage(double speedX, double speedY) {
      this.speedX = speedX;
      this.speedY = speedY;
   }

   public final double getSpeedX() {
      return this.speedX;
   }

   public final double getSpeedY() {
      return this.speedY;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      double player = this.speedX;
      if (!Double.isInfinite(player) && !Double.isNaN(player)) {
         player = this.speedY;
         if (!Double.isInfinite(player) && !Double.isNaN(player)) {
            ServerPlayer playerx = this.sender($this$handler);
            double boundedX = RangesKt.coerceIn(this.speedX, -512.0, 512.0);
            double boundedY = RangesKt.coerceIn(this.speedY, -512.0, 512.0);
            ItemStack stack = playerx.getMainHandItem();
            CompoundTag tag = stack.getOrCreateTag();
            if (stack.is((Item)ModItems.MONITOR.get()) && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
               Level var10000 = playerx.level();
               Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
               String var10001 = tag.getString("LinkedDrone");
               Intrinsics.checkNotNullExpressionValue(var10001, "getString(...)");
               DroneEntity drone = EntityFindUtil.findDrone(var10000, var10001);
               if (drone != null) {
                  drone.mouseInput(boundedX, boundedY);
               }

               return;
            }

            Entity entity = playerx.getVehicle();
            if (entity instanceof VehicleEntity && ((VehicleEntity)entity).getFirstPassenger() == playerx) {
               ((VehicleEntity)entity).acceptVehicleMouseInput((Player)playerx, boundedX, boundedY);
            }

            return;
         }
      }
   }

   public final double component1() {
      return this.speedX;
   }

   public final double component2() {
      return this.speedY;
   }

   @NotNull
   public final MouseMoveMessage copy(double speedX, double speedY) {
      return new MouseMoveMessage(speedX, speedY);
   }

   // $VF: synthetic method
   public static MouseMoveMessage copy$default(MouseMoveMessage var0, double var1, double var3, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.speedX;
      }

      if ((var5 & 2) != 0) {
         var3 = var0.speedY;
      }

      return var0.copy(var1, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "MouseMoveMessage(speedX=" + this.speedX + ", speedY=" + this.speedY + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.speedX);
      return result * 31 + Double.hashCode(this.speedY);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof MouseMoveMessage var2)) {
         return false;
      } else {
         return Double.compare(this.speedX, var2.speedX) != 0 ? false : Double.compare(this.speedY, var2.speedY) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(MouseMoveMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeDoubleElement(serialDesc, 0, self.speedX);
      output.encodeDoubleElement(serialDesc, 1, self.speedY);
   }

   // $VF: synthetic method
   public MouseMoveMessage(int seen0, double speedX, double speedY, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, MouseMoveMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.speedX = speedX;
      this.speedY = speedY;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<MouseMoveMessage> {
      @NotNull
      public static final MouseMoveMessage.$serializer INSTANCE = new MouseMoveMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull MouseMoveMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         MouseMoveMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final MouseMoveMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         double var6 = 0.0;
         double var8 = 0.0;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = var10.decodeDoubleElement(var2, 0);
            var5 |= 1;
            var8 = var10.decodeDoubleElement(var2, 1);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var10.decodeDoubleElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var8 = var10.decodeDoubleElement(var2, 1);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new MouseMoveMessage(var5, var6, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{DoubleSerializer.INSTANCE, DoubleSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (MouseMoveMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.MouseMoveMessage", INSTANCE, 2
         );
         var0.addElement("speedX", false);
         var0.addElement("speedY", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<MouseMoveMessage> serializer() {
         return (KSerializer<MouseMoveMessage>)MouseMoveMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
