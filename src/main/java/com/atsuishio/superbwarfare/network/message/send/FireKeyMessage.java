package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.event.GunEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.GunShotPairing;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FireKeyMessage extends ServerPacketPayload {
   @NotNull
   public static final FireKeyMessage.Companion Companion = new FireKeyMessage.Companion(null);
   private final int type;
   private final double power;
   private final boolean zoom;

   public FireKeyMessage(int type, double power, boolean zoom) {
      this.type = type;
      this.power = power;
      this.zoom = zoom;
   }

   public final int getType() {
      return this.type;
   }

   public final double getPower() {
      return this.power;
   }

   public final boolean getZoom() {
      return this.zoom;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      if (!player.isSpectator()) {
         if (this.type == 1) {
            GunShotPairing.INSTANCE.release(player);
         }

         ItemStack stack = player.getMainHandItem();
         if (stack.getItem() instanceof GunItem) {
            GunData.Companion var10000 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
            if (this.type == 0) {
               data.item.onFireKeyPress(data, (Player)player, this.zoom);
            } else if (this.type == 1) {
               data.item.onFireKeyRelease(data, (Player)player, Double.isNaN(this.power) ? 0.0 : RangesKt.coerceIn(this.power, 0.0, 1.0), this.zoom);
               Mod.Companion.queueServerWork(4, FireKeyMessage::handler$lambda$0);
            }

            data.save();
         }
      }
   }

   private final void handleGunBolt(Player player, ItemStack stack) {
      if (stack.getItem() instanceof GunItem) {
         GunData data = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null);
         if (data.get(GunProp.BOLT_ACTION_TIME).intValue() > 0
            && data.hasEnoughAmmoToShoot((Entity)player)
            && data.bolt.actionTimer.get() == 0
            && !data.reloading()
            && !data.charging()
            && !player.getCooldowns().isOnCooldown(stack.getItem())
            && data.bolt.needed.get()) {
            data.startBolt();
            GunEventHandler.INSTANCE.playGunBoltSounds((Entity)player, data);
         }
      }
   }

   public final int component1() {
      return this.type;
   }

   public final double component2() {
      return this.power;
   }

   public final boolean component3() {
      return this.zoom;
   }

   @NotNull
   public final FireKeyMessage copy(int type, double power, boolean zoom) {
      return new FireKeyMessage(type, power, zoom);
   }

   // $VF: synthetic method
   public static FireKeyMessage copy$default(FireKeyMessage var0, int var1, double var2, boolean var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.type;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.power;
      }

      if ((var5 & 4) != 0) {
         var4 = var0.zoom;
      }

      return var0.copy(var1, var2, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "FireKeyMessage(type=" + this.type + ", power=" + this.power + ", zoom=" + this.zoom + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.type);
      result = result * 31 + Double.hashCode(this.power);
      return result * 31 + Boolean.hashCode(this.zoom);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FireKeyMessage var2)) {
         return false;
      } else if (this.type != var2.type) {
         return false;
      } else {
         return Double.compare(this.power, var2.power) != 0 ? false : this.zoom == var2.zoom;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FireKeyMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.type);
      output.encodeDoubleElement(serialDesc, 1, self.power);
      output.encodeBooleanElement(serialDesc, 2, self.zoom);
   }

   // $VF: synthetic method
   public FireKeyMessage(int seen0, int type, double power, boolean zoom, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, FireKeyMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.type = type;
      this.power = power;
      this.zoom = zoom;
   }

   private static final void handler$lambda$0(FireKeyMessage this$0, ServerPlayer $player, ItemStack $stack) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($player, "$player");
      Player var10001 = (Player)$player;
      Intrinsics.checkNotNull($stack);
      this$0.handleGunBolt(var10001, $stack);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FireKeyMessage> {
      @NotNull
      public static final FireKeyMessage.$serializer INSTANCE = new FireKeyMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FireKeyMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FireKeyMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FireKeyMessage deserialize(@NotNull Decoder decoder) {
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
         return new FireKeyMessage(var5, var6, var7, var9, null);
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
         this.serialize(encoder, (FireKeyMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.FireKeyMessage", INSTANCE, 3
         );
         var0.addElement("type", false);
         var0.addElement("power", false);
         var0.addElement("zoom", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FireKeyMessage> serializer() {
         return (KSerializer<FireKeyMessage>)FireKeyMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
