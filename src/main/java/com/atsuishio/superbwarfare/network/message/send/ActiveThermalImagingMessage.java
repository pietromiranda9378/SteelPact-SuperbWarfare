package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.capability.player.PlayerVariable;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ActiveThermalImagingMessage extends ServerPacketPayload {
   @NotNull
   public static final ActiveThermalImagingMessage.Companion Companion = new ActiveThermalImagingMessage.Companion(null);
   private final boolean active;

   public ActiveThermalImagingMessage(boolean active) {
      this.active = active;
   }

   public final boolean getActive() {
      return this.active;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      PlayerVariable.Companion.modify((Entity)player, ActiveThermalImagingMessage::handler$lambda$0);
   }

   public final boolean component1() {
      return this.active;
   }

   @NotNull
   public final ActiveThermalImagingMessage copy(boolean active) {
      return new ActiveThermalImagingMessage(active);
   }

   // $VF: synthetic method
   public static ActiveThermalImagingMessage copy$default(ActiveThermalImagingMessage var0, boolean var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.active;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "ActiveThermalImagingMessage(active=" + this.active + ")";
   }

   @Override
   public int hashCode() {
      return Boolean.hashCode(this.active);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof ActiveThermalImagingMessage var2) ? false : this.active == var2.active;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ActiveThermalImagingMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeBooleanElement(serialDesc, 0, self.active);
   }

   // $VF: synthetic method
   public ActiveThermalImagingMessage(int seen0, boolean active, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, ActiveThermalImagingMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.active = active;
   }

   private static final void handler$lambda$0(ActiveThermalImagingMessage this$0, PlayerVariable it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter(it, "it");
      it.setActiveThermalImaging(this$0.active);
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ActiveThermalImagingMessage> {
      @NotNull
      public static final ActiveThermalImagingMessage.$serializer INSTANCE = new ActiveThermalImagingMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ActiveThermalImagingMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ActiveThermalImagingMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ActiveThermalImagingMessage deserialize(@NotNull Decoder decoder) {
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
         return new ActiveThermalImagingMessage(var5, var6, null);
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
         this.serialize(encoder, (ActiveThermalImagingMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.ActiveThermalImagingMessage", INSTANCE, 1
         );
         var0.addElement("active", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ActiveThermalImagingMessage> serializer() {
         return (KSerializer<ActiveThermalImagingMessage>)ActiveThermalImagingMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
