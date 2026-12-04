package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FireModeMessage extends ServerPacketPayload {
   @NotNull
   public static final FireModeMessage.Companion Companion = new FireModeMessage.Companion(null);
   private final boolean forward;

   public FireModeMessage(boolean forward) {
      this.forward = forward;
   }

   public final boolean getForward() {
      return this.forward;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getMainHandItem();
      if (stack.getItem() instanceof GunItem) {
         GunData.Companion var10000 = GunData.Companion;
         Intrinsics.checkNotNull(stack);
         GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
         int selectedFireMode = data.selectedFireMode.get();
         List fireModes = data.get(GunProp.AVAILABLE_FIRE_MODES);
         if (fireModes.size() > 1) {
            int mode = (selectedFireMode + (this.forward ? -1 : 1) + fireModes.size()) % fireModes.size();
            data.selectedFireMode.set(mode);
            Object var13 = ModSounds.FIRE_RATE.get();
            Intrinsics.checkNotNullExpressionValue(var13, "get(...)");
            SoundTool.playLocalSound$default(player, (SoundEvent)var13, 0.0F, 0.0F, 12, null);
         } else {
            if (stack.getItem() == ModItems.SENTINEL.get()
               && !player.isSpectator()
               && !player.getCooldowns().isOnCooldown(stack.getItem())
               && data.reload.time() == 0
               && !data.charging()) {
               Iterator var12 = player.getInventory().items.iterator();
               Intrinsics.checkNotNullExpressionValue(var12, "iterator(...)");
               Iterator mode = var12;

               while (mode.hasNext()) {
                  ItemStack cell = (ItemStack)mode.next();
                  if (cell.is((Item)ModItems.CELL.get())) {
                     boolean[] var10 = new boolean[]{false};
                     cell.getCapability(ForgeCapabilities.ENERGY).ifPresent(FireModeMessage::handler$lambda$1);
                     if (var10[0]) {
                        data.charge.starter.markStart();
                     }
                  }
               }
            }

            if (stack.getItem() == ModItems.JAVELIN.get()) {
               Object var10001 = ModSounds.CANNON_ZOOM_OUT.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               SoundTool.playLocalSound$default(player, (SoundEvent)var10001, 0.0F, 0.0F, 12, null);
            }

            data.save();
         }
      }
   }

   public final boolean component1() {
      return this.forward;
   }

   @NotNull
   public final FireModeMessage copy(boolean forward) {
      return new FireModeMessage(forward);
   }

   // $VF: synthetic method
   public static FireModeMessage copy$default(FireModeMessage var0, boolean var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.forward;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "FireModeMessage(forward=" + this.forward + ")";
   }

   @Override
   public int hashCode() {
      return Boolean.hashCode(this.forward);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof FireModeMessage var2) ? false : this.forward == var2.forward;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FireModeMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeBooleanElement(serialDesc, 0, self.forward);
   }

   // $VF: synthetic method
   public FireModeMessage(int seen0, boolean forward, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, FireModeMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.forward = forward;
   }

   private static final Unit handler$lambda$0(boolean[] $flag, IEnergyStorage iEnergyStorage) {
      Intrinsics.checkNotNullParameter($flag, "$flag");
      Intrinsics.checkNotNullParameter(iEnergyStorage, "iEnergyStorage");
      $flag[0] = iEnergyStorage.getEnergyStored() >= 0;
      return Unit.INSTANCE;
   }

   private static final void handler$lambda$1(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      Intrinsics.checkNotNullParameter(p0, "p0");
      $tmp0.invoke(p0);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FireModeMessage> {
      @NotNull
      public static final FireModeMessage.$serializer INSTANCE = new FireModeMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FireModeMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FireModeMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FireModeMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         boolean var6 = false;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = var7.decodeBooleanElement(var2, 0);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var7.decodeBooleanElement(var2, 0);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new FireModeMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FireModeMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.FireModeMessage", INSTANCE, 1
         );
         var0.addElement("forward", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FireModeMessage> serializer() {
         return (KSerializer<FireModeMessage>)FireModeMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
