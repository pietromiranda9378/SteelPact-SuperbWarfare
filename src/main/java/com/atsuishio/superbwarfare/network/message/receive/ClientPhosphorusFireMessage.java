package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.capability.living.PhosphorusFireCapability;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ClientPhosphorusFireMessage extends ClientPacketPayload {
   @NotNull
   public static final ClientPhosphorusFireMessage.Companion Companion = new ClientPhosphorusFireMessage.Companion(null);
   private final int id;
   private final boolean flag;

   public ClientPhosphorusFireMessage(int id, boolean flag) {
      this.id = id;
      this.flag = flag;
   }

   public final int getId() {
      return this.id;
   }

   public final boolean getFlag() {
      return this.flag;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      Entity var3 = var10000 != null ? var10000.getEntity(this.id) : null;
      LivingEntity var4 = var3 instanceof LivingEntity ? (LivingEntity)var3 : null;
      if ((var3 instanceof LivingEntity ? (LivingEntity)var3 : null) != null) {
         LivingEntity entity = var4;
         PhosphorusFireCapability.Companion.of(entity).setOnFire(this.flag);
      }
   }

   public final int component1() {
      return this.id;
   }

   public final boolean component2() {
      return this.flag;
   }

   @NotNull
   public final ClientPhosphorusFireMessage copy(int id, boolean flag) {
      return new ClientPhosphorusFireMessage(id, flag);
   }

   // $VF: synthetic method
   public static ClientPhosphorusFireMessage copy$default(ClientPhosphorusFireMessage var0, int var1, boolean var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.flag;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ClientPhosphorusFireMessage(id=" + this.id + ", flag=" + this.flag + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.id);
      return result * 31 + Boolean.hashCode(this.flag);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ClientPhosphorusFireMessage var2)) {
         return false;
      } else {
         return this.id != var2.id ? false : this.flag == var2.flag;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ClientPhosphorusFireMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.id);
      output.encodeBooleanElement(serialDesc, 1, self.flag);
   }

   // $VF: synthetic method
   public ClientPhosphorusFireMessage(int seen0, int id, boolean flag, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, ClientPhosphorusFireMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.flag = flag;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ClientPhosphorusFireMessage> {
      @NotNull
      public static final ClientPhosphorusFireMessage.$serializer INSTANCE = new ClientPhosphorusFireMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ClientPhosphorusFireMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ClientPhosphorusFireMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ClientPhosphorusFireMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         boolean var7 = false;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeIntElement(var2, 0);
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
                     var6 = var8.decodeIntElement(var2, 0);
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
         return new ClientPhosphorusFireMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ClientPhosphorusFireMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ClientPhosphorusFireMessage", INSTANCE, 2
         );
         var0.addElement("id", false);
         var0.addElement("flag", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ClientPhosphorusFireMessage> serializer() {
         return (KSerializer<ClientPhosphorusFireMessage>)ClientPhosphorusFireMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
