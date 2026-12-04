package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.Vector3fSerializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.VectorToolKt;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

@Serializable
public final class ClientSetMotionMessage extends ClientPacketPayload {
   @NotNull
   public static final ClientSetMotionMessage.Companion Companion = new ClientSetMotionMessage.Companion(null);
   @NotNull
   private final Vector3f motion;
   @NotNull
   private final Vector3f position;

   public ClientSetMotionMessage(@NotNull Vector3f motion, @NotNull Vector3f position) {
      Intrinsics.checkNotNullParameter(motion, "motion");
      Intrinsics.checkNotNullParameter(position, "position");
      super();
      this.motion = motion;
      this.position = position;
   }

   @NotNull
   public final Vector3f getMotion() {
      return this.motion;
   }

   @NotNull
   public final Vector3f getPosition() {
      return this.position;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer player = var10000;
         player.setPos(VectorToolKt.toVec3(this.position));
         player.setDeltaMovement(VectorToolKt.toVec3(this.motion));
      }
   }

   @NotNull
   public final Vector3f component1() {
      return this.motion;
   }

   @NotNull
   public final Vector3f component2() {
      return this.position;
   }

   @NotNull
   public final ClientSetMotionMessage copy(@NotNull Vector3f motion, @NotNull Vector3f position) {
      Intrinsics.checkNotNullParameter(motion, "motion");
      Intrinsics.checkNotNullParameter(position, "position");
      return new ClientSetMotionMessage(motion, position);
   }

   // $VF: synthetic method
   public static ClientSetMotionMessage copy$default(ClientSetMotionMessage var0, Vector3f var1, Vector3f var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.motion;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.position;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ClientSetMotionMessage(motion=" + this.motion + ", position=" + this.position + ")";
   }

   @Override
   public int hashCode() {
      int result = this.motion.hashCode();
      return result * 31 + this.position.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ClientSetMotionMessage var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.motion, var2.motion) ? false : Intrinsics.areEqual(this.position, var2.position);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ClientSetMotionMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)Vector3fSerializer.INSTANCE, self.motion);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)Vector3fSerializer.INSTANCE, self.position);
   }

   // $VF: synthetic method
   public ClientSetMotionMessage(int seen0, Vector3f motion, Vector3f position, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, ClientSetMotionMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.motion = motion;
      this.position = position;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ClientSetMotionMessage> {
      @NotNull
      public static final ClientSetMotionMessage.$serializer INSTANCE = new ClientSetMotionMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ClientSetMotionMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ClientSetMotionMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ClientSetMotionMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         Vector3f var6 = null;
         Vector3f var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = (Vector3f)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var6);
            var5 |= 1;
            var7 = (Vector3f)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var7);
            var5 |= 2;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (Vector3f)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (Vector3f)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)Vector3fSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new ClientSetMotionMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{Vector3fSerializer.INSTANCE, Vector3fSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ClientSetMotionMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ClientSetMotionMessage", INSTANCE, 2
         );
         var0.addElement("motion", false);
         var0.addElement("position", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ClientSetMotionMessage> serializer() {
         return (KSerializer<ClientSetMotionMessage>)ClientSetMotionMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
