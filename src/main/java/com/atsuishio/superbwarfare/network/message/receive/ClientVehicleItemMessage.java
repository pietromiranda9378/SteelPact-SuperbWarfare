package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.TagSerializer;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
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
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ClientVehicleItemMessage extends ClientPacketPayload {
   @NotNull
   public static final ClientVehicleItemMessage.Companion Companion = new ClientVehicleItemMessage.Companion(null);
   private final int id;
   @NotNull
   private final Tag tag;

   public ClientVehicleItemMessage(int id, @NotNull Tag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      super();
      this.id = id;
      this.tag = tag;
   }

   public final int getId() {
      return this.id;
   }

   @NotNull
   public final Tag getTag() {
      return this.tag;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      Entity var4 = var10000 != null ? var10000.getEntity(this.id) : null;
      VehicleEntity var6 = var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null;
      if ((var4 instanceof VehicleEntity ? (VehicleEntity)var4 : null) != null) {
         VehicleEntity entity = var6;
         Tag var5 = this.tag;
         CompoundTag var7 = var5 instanceof CompoundTag ? (CompoundTag)var5 : null;
         if ((var5 instanceof CompoundTag ? (CompoundTag)var5 : null) != null) {
            CompoundTag tag = var7;
            entity.getInventory().deserializeNBT(tag);
         }
      }
   }

   public final int component1() {
      return this.id;
   }

   @NotNull
   public final Tag component2() {
      return this.tag;
   }

   @NotNull
   public final ClientVehicleItemMessage copy(int id, @NotNull Tag tag) {
      Intrinsics.checkNotNullParameter(tag, "tag");
      return new ClientVehicleItemMessage(id, tag);
   }

   // $VF: synthetic method
   public static ClientVehicleItemMessage copy$default(ClientVehicleItemMessage var0, int var1, Tag var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.tag;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ClientVehicleItemMessage(id=" + this.id + ", tag=" + this.tag + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.id);
      return result * 31 + this.tag.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ClientVehicleItemMessage var2)) {
         return false;
      } else {
         return this.id != var2.id ? false : Intrinsics.areEqual(this.tag, var2.tag);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ClientVehicleItemMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.id);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)TagSerializer.INSTANCE, self.tag);
   }

   // $VF: synthetic method
   public ClientVehicleItemMessage(int seen0, int id, Tag tag, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, ClientVehicleItemMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.tag = tag;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ClientVehicleItemMessage> {
      @NotNull
      public static final ClientVehicleItemMessage.$serializer INSTANCE = new ClientVehicleItemMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ClientVehicleItemMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ClientVehicleItemMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ClientVehicleItemMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         Tag var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (Tag)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)TagSerializer.INSTANCE, var7);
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
                     var7 = (Tag)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)TagSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new ClientVehicleItemMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, TagSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ClientVehicleItemMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ClientVehicleItemMessage", INSTANCE, 2
         );
         var0.addElement("id", false);
         var0.addElement("tag", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ClientVehicleItemMessage> serializer() {
         return (KSerializer<ClientVehicleItemMessage>)ClientVehicleItemMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
