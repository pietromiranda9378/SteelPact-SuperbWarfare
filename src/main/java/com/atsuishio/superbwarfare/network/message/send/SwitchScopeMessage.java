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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SwitchScopeMessage extends ServerPacketPayload {
   @NotNull
   public static final SwitchScopeMessage.Companion Companion = new SwitchScopeMessage.Companion(null);
   private final double scroll;

   public SwitchScopeMessage(double scroll) {
      this.scroll = scroll;
   }

   public final double getScroll() {
      return this.scroll;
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
         CompoundTag tag = data.tag();
         tag.putBoolean("ScopeAlt", !tag.getBoolean("ScopeAlt"));
         data.save();
      }
   }

   public final double component1() {
      return this.scroll;
   }

   @NotNull
   public final SwitchScopeMessage copy(double scroll) {
      return new SwitchScopeMessage(scroll);
   }

   // $VF: synthetic method
   public static SwitchScopeMessage copy$default(SwitchScopeMessage var0, double var1, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.scroll;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "SwitchScopeMessage(scroll=" + this.scroll + ")";
   }

   @Override
   public int hashCode() {
      return Double.hashCode(this.scroll);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof SwitchScopeMessage var2) ? false : Double.compare(this.scroll, var2.scroll) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SwitchScopeMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeDoubleElement(serialDesc, 0, self.scroll);
   }

   // $VF: synthetic method
   public SwitchScopeMessage(int seen0, double scroll, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, SwitchScopeMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.scroll = scroll;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SwitchScopeMessage> {
      @NotNull
      public static final SwitchScopeMessage.$serializer INSTANCE = new SwitchScopeMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SwitchScopeMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SwitchScopeMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SwitchScopeMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         double var6 = 0.0;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeDoubleElement(var2, 0);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeDoubleElement(var2, 0);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new SwitchScopeMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{DoubleSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (SwitchScopeMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.SwitchScopeMessage", INSTANCE, 1
         );
         var0.addElement("scroll", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SwitchScopeMessage> serializer() {
         return (KSerializer<SwitchScopeMessage>)SwitchScopeMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
