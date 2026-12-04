package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.network.AircraftArmamentNetwork;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Result;
import kotlin.ResultKt;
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
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class AircraftArmamentStateMessage extends ClientPacketPayload {
   @NotNull
   public static final AircraftArmamentStateMessage.Companion Companion = new AircraftArmamentStateMessage.Companion(null);
   @NotNull
   private final String body;

   public AircraftArmamentStateMessage(@NotNull String body) {
      Intrinsics.checkNotNullParameter(body, "body");
      super();
      this.body = body;
   }

   @NotNull
   public final String getBody() {
      return this.body;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      if (this.body.length() <= 786432) {
         JsonObject p0;
         try {
            int $i$a$_runCatching_AircraftArmamentStateMessage$handler$1 = 0;
            p0 = (JsonObject)Result.constructor-impl(JsonParser.parseString(this.body).getAsJsonObject());
         } catch (Throwable var5) {
            p0 = (JsonObject)Result.constructor-impl(ResultKt.createFailure(var5));
         }

         JsonObject var10000 = Result.isFailure-impl(p0) ? null : p0;
         if (var10000 != null) {
            p0 = var10000;
            int $i$a$_let_AircraftArmamentStateMessage$handler$2 = 0;
            AircraftArmamentNetwork.receive(p0);
         }
      }
   }

   @NotNull
   public final String component1() {
      return this.body;
   }

   @NotNull
   public final AircraftArmamentStateMessage copy(@NotNull String body) {
      Intrinsics.checkNotNullParameter(body, "body");
      return new AircraftArmamentStateMessage(body);
   }

   // $VF: synthetic method
   public static AircraftArmamentStateMessage copy$default(AircraftArmamentStateMessage var0, String var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.body;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftArmamentStateMessage(body=" + this.body + ")";
   }

   @Override
   public int hashCode() {
      return this.body.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof AircraftArmamentStateMessage var2) ? false : Intrinsics.areEqual(this.body, var2.body);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AircraftArmamentStateMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeStringElement(serialDesc, 0, self.body);
   }

   // $VF: synthetic method
   public AircraftArmamentStateMessage(int seen0, String body, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, AircraftArmamentStateMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.body = body;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AircraftArmamentStateMessage> {
      @NotNull
      public static final AircraftArmamentStateMessage.$serializer INSTANCE = new AircraftArmamentStateMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AircraftArmamentStateMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AircraftArmamentStateMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AircraftArmamentStateMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         String var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = var7.decodeStringElement(var2, 0);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var7.decodeStringElement(var2, 0);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new AircraftArmamentStateMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{StringSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AircraftArmamentStateMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.AircraftArmamentStateMessage", INSTANCE, 1
         );
         var0.addElement("body", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AircraftArmamentStateMessage> serializer() {
         return (KSerializer<AircraftArmamentStateMessage>)AircraftArmamentStateMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
