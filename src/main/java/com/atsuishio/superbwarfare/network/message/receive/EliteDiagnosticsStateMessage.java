package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import java.util.UUID;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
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
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class EliteDiagnosticsStateMessage extends ClientPacketPayload {
   @NotNull
   public static final EliteDiagnosticsStateMessage.Companion Companion = new EliteDiagnosticsStateMessage.Companion(null);
   @NotNull
   private final UUID session;
   private final boolean enabled;

   public EliteDiagnosticsStateMessage(@NotNull UUID session, boolean enabled) {
      Intrinsics.checkNotNullParameter(session, "session");
      super();
      this.session = session;
      this.enabled = enabled;
   }

   @NotNull
   public final UUID getSession() {
      return this.session;
   }

   public final boolean getEnabled() {
      return this.enabled;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      EliteDiagnostics.setClientSession(this.session, this.enabled);
   }

   @NotNull
   public final UUID component1() {
      return this.session;
   }

   public final boolean component2() {
      return this.enabled;
   }

   @NotNull
   public final EliteDiagnosticsStateMessage copy(@NotNull UUID session, boolean enabled) {
      Intrinsics.checkNotNullParameter(session, "session");
      return new EliteDiagnosticsStateMessage(session, enabled);
   }

   // $VF: synthetic method
   public static EliteDiagnosticsStateMessage copy$default(EliteDiagnosticsStateMessage var0, UUID var1, boolean var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.session;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.enabled;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "EliteDiagnosticsStateMessage(session=" + this.session + ", enabled=" + this.enabled + ")";
   }

   @Override
   public int hashCode() {
      int result = this.session.hashCode();
      return result * 31 + Boolean.hashCode(this.enabled);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EliteDiagnosticsStateMessage var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.session, var2.session) ? false : this.enabled == var2.enabled;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(EliteDiagnosticsStateMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)UUIDSerializer.INSTANCE, self.session);
      output.encodeBooleanElement(serialDesc, 1, self.enabled);
   }

   // $VF: synthetic method
   public EliteDiagnosticsStateMessage(int seen0, UUID session, boolean enabled, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, EliteDiagnosticsStateMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.session = session;
      this.enabled = enabled;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<EliteDiagnosticsStateMessage> {
      @NotNull
      public static final EliteDiagnosticsStateMessage.$serializer INSTANCE = new EliteDiagnosticsStateMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull EliteDiagnosticsStateMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         EliteDiagnosticsStateMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final EliteDiagnosticsStateMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         UUID var6 = null;
         boolean var7 = false;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = (UUID)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = var8.decodeBooleanElement(var2, 1);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (UUID)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)UUIDSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var8.decodeBooleanElement(var2, 1);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new EliteDiagnosticsStateMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{UUIDSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (EliteDiagnosticsStateMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.EliteDiagnosticsStateMessage", INSTANCE, 2
         );
         var0.addElement("session", false);
         var0.addElement("enabled", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<EliteDiagnosticsStateMessage> serializer() {
         return (KSerializer<EliteDiagnosticsStateMessage>)EliteDiagnosticsStateMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
