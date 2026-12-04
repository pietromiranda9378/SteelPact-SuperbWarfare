package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.api.projectile.ClientServerClock;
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
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ServerTickClockMessage extends ClientPacketPayload {
   @NotNull
   public static final ServerTickClockMessage.Companion Companion = new ServerTickClockMessage.Companion(null);
   private final long gameTime;

   public ServerTickClockMessage(long gameTime) {
      this.gameTime = gameTime;
   }

   public final long getGameTime() {
      return this.gameTime;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientServerClock.accept(this.gameTime, System.nanoTime());
   }

   public final long component1() {
      return this.gameTime;
   }

   @NotNull
   public final ServerTickClockMessage copy(long gameTime) {
      return new ServerTickClockMessage(gameTime);
   }

   // $VF: synthetic method
   public static ServerTickClockMessage copy$default(ServerTickClockMessage var0, long var1, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.gameTime;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "ServerTickClockMessage(gameTime=" + this.gameTime + ")";
   }

   @Override
   public int hashCode() {
      return Long.hashCode(this.gameTime);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof ServerTickClockMessage var2) ? false : this.gameTime == var2.gameTime;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ServerTickClockMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeLongElement(serialDesc, 0, self.gameTime);
   }

   // $VF: synthetic method
   public ServerTickClockMessage(int seen0, long gameTime, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, ServerTickClockMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.gameTime = gameTime;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ServerTickClockMessage> {
      @NotNull
      public static final ServerTickClockMessage.$serializer INSTANCE = new ServerTickClockMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ServerTickClockMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ServerTickClockMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ServerTickClockMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         long var6 = 0L;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeLongElement(var2, 0);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeLongElement(var2, 0);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new ServerTickClockMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{LongSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ServerTickClockMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ServerTickClockMessage", INSTANCE, 1
         );
         var0.addElement("gameTime", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ServerTickClockMessage> serializer() {
         return (KSerializer<ServerTickClockMessage>)ServerTickClockMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
