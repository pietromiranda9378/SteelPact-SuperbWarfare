package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.screens.VehicleAssemblingScreen;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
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
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FinishAssemblingVehicleMessage extends ClientPacketPayload {
   @NotNull
   public static final FinishAssemblingVehicleMessage.Companion Companion = new FinishAssemblingVehicleMessage.Companion(null);
   private final int containerId;

   public FinishAssemblingVehicleMessage(int containerId) {
      this.containerId = containerId;
   }

   public final int getContainerId() {
      return this.containerId;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         if (player.containerMenu.containerId == this.containerId) {
            Screen screen = MinecraftUtil.getMc().screen;
            if (screen instanceof VehicleAssemblingScreen) {
               ((VehicleAssemblingScreen)screen).finishAssembling();
            }
         }
      }
   }

   public final int component1() {
      return this.containerId;
   }

   @NotNull
   public final FinishAssemblingVehicleMessage copy(int containerId) {
      return new FinishAssemblingVehicleMessage(containerId);
   }

   // $VF: synthetic method
   public static FinishAssemblingVehicleMessage copy$default(FinishAssemblingVehicleMessage var0, int var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.containerId;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "FinishAssemblingVehicleMessage(containerId=" + this.containerId + ")";
   }

   @Override
   public int hashCode() {
      return Integer.hashCode(this.containerId);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof FinishAssemblingVehicleMessage var2) ? false : this.containerId == var2.containerId;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FinishAssemblingVehicleMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.containerId);
   }

   // $VF: synthetic method
   public FinishAssemblingVehicleMessage(int seen0, int containerId, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, FinishAssemblingVehicleMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.containerId = containerId;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FinishAssemblingVehicleMessage> {
      @NotNull
      public static final FinishAssemblingVehicleMessage.$serializer INSTANCE = new FinishAssemblingVehicleMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FinishAssemblingVehicleMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FinishAssemblingVehicleMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FinishAssemblingVehicleMessage deserialize(@NotNull Decoder decoder) {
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
         return new FinishAssemblingVehicleMessage(var5, var6, null);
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
         this.serialize(encoder, (FinishAssemblingVehicleMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.FinishAssemblingVehicleMessage", INSTANCE, 1
         );
         var0.addElement("containerId", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FinishAssemblingVehicleMessage> serializer() {
         return (KSerializer<FinishAssemblingVehicleMessage>)FinishAssemblingVehicleMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
