package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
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
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ClientIndicatorMessage extends ClientPacketPayload {
   @NotNull
   public static final ClientIndicatorMessage.Companion Companion = new ClientIndicatorMessage.Companion(null);
   private final int type;
   private final int value;

   public ClientIndicatorMessage(int type, int value) {
      this.type = type;
      this.value = value;
   }

   public final int getType() {
      return this.type;
   }

   public final int getValue() {
      return this.value;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (Boolean.getBoolean("bvp.diagnostics.scenarios")) {
         Mod.LOGGER.info("Hit indicator received: type {} ({}) for {} ticks", this.type, switch (this.type) {
            case 1 -> "headshot";
            case 2 -> "kill";
            case 3 -> "vehicle";
            default -> "hit";
         }, this.value);
      }

      switch (this.type) {
         case 1:
            CrossHairOverlay.headIndicator = this.value;
            break;
         case 2:
            CrossHairOverlay.killIndicator = this.value;
            break;
         case 3:
            CrossHairOverlay.vehicleIndicator = this.value;
            break;
         default:
            CrossHairOverlay.hitIndicator = this.value;
      }
   }

   public final int component1() {
      return this.type;
   }

   public final int component2() {
      return this.value;
   }

   @NotNull
   public final ClientIndicatorMessage copy(int type, int value) {
      return new ClientIndicatorMessage(type, value);
   }

   // $VF: synthetic method
   public static ClientIndicatorMessage copy$default(ClientIndicatorMessage var0, int var1, int var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.type;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.value;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ClientIndicatorMessage(type=" + this.type + ", value=" + this.value + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.type);
      return result * 31 + Integer.hashCode(this.value);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ClientIndicatorMessage var2)) {
         return false;
      } else {
         return this.type != var2.type ? false : this.value == var2.value;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ClientIndicatorMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.type);
      output.encodeIntElement(serialDesc, 1, self.value);
   }

   // $VF: synthetic method
   public ClientIndicatorMessage(int seen0, int type, int value, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, ClientIndicatorMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.type = type;
      this.value = value;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ClientIndicatorMessage> {
      @NotNull
      public static final ClientIndicatorMessage.$serializer INSTANCE = new ClientIndicatorMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ClientIndicatorMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ClientIndicatorMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ClientIndicatorMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var8.decodeIntElement(var2, 1);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var8.decodeIntElement(var2, 1);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new ClientIndicatorMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, IntSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ClientIndicatorMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage", INSTANCE, 2
         );
         var0.addElement("type", false);
         var0.addElement("value", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ClientIndicatorMessage> serializer() {
         return (KSerializer<ClientIndicatorMessage>)ClientIndicatorMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
