package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.item.gun.GunItem;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SensitivityMessage extends ServerPacketPayload {
   @NotNull
   public static final SensitivityMessage.Companion Companion = new SensitivityMessage.Companion(null);
   private final boolean isAdd;

   public SensitivityMessage(boolean isAdd) {
      this.isAdd = isAdd;
   }

   public final boolean isAdd() {
      return this.isAdd;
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
         if (this.isAdd) {
            data.sensitivity.set(Math.min(10, data.sensitivity.get() + 1));
         } else {
            data.sensitivity.set(Math.max(-10, data.sensitivity.get() - 1));
         }

         data.save();
         Object[] var5 = new Object[]{data.sensitivity.get()};
         player.displayClientMessage((Component)Component.translatable("tips.superbwarfare.sensitivity", var5), true);
      }
   }

   public final boolean component1() {
      return this.isAdd;
   }

   @NotNull
   public final SensitivityMessage copy(boolean isAdd) {
      return new SensitivityMessage(isAdd);
   }

   // $VF: synthetic method
   public static SensitivityMessage copy$default(SensitivityMessage var0, boolean var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.isAdd;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "SensitivityMessage(isAdd=" + this.isAdd + ")";
   }

   @Override
   public int hashCode() {
      return Boolean.hashCode(this.isAdd);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof SensitivityMessage var2) ? false : this.isAdd == var2.isAdd;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SensitivityMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeBooleanElement(serialDesc, 0, self.isAdd);
   }

   // $VF: synthetic method
   public SensitivityMessage(int seen0, boolean isAdd, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, SensitivityMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.isAdd = isAdd;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SensitivityMessage> {
      @NotNull
      public static final SensitivityMessage.$serializer INSTANCE = new SensitivityMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SensitivityMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SensitivityMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SensitivityMessage deserialize(@NotNull Decoder decoder) {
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
         return new SensitivityMessage(var5, var6, null);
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
         this.serialize(encoder, (SensitivityMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.SensitivityMessage", INSTANCE, 1
         );
         var0.addElement("isAdd", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SensitivityMessage> serializer() {
         return (KSerializer<SensitivityMessage>)SensitivityMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
