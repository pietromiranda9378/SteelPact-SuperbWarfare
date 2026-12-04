package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.inventory.menu.EnergyMenu;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.List;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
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
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class ContainerDataMessage extends ClientPacketPayload {
   @NotNull
   public static final ContainerDataMessage.Companion Companion = new ContainerDataMessage.Companion(null);
   private final int containerId;
   @NotNull
   private final List<ContainerDataMessage.Pair> data;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public ContainerDataMessage(int containerId, @NotNull List<ContainerDataMessage.Pair> data) {
      Intrinsics.checkNotNullParameter(data, "data");
      super();
      this.containerId = containerId;
      this.data = data;
   }

   public final int getContainerId() {
      return this.containerId;
   }

   @NotNull
   public final List<ContainerDataMessage.Pair> getData() {
      return this.data;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      LocalPlayer var10000 = MinecraftUtil.getLocalPlayer();
      if (var10000 != null) {
         LocalPlayer localPlayer = var10000;
         if (localPlayer.containerMenu.containerId == this.containerId) {
            Iterable $this$forEach$iv = this.data;
            int $i$f$forEach = 0;

            for (Object element$iv : $this$forEach$iv) {
               ContainerDataMessage.Pair p = (ContainerDataMessage.Pair)element$iv;
               int $i$a$-forEach-ContainerDataMessage$handler$1 = 0;
               AbstractContainerMenu var9 = localPlayer.containerMenu;
               Intrinsics.checkNotNull(localPlayer.containerMenu, "null cannot be cast to non-null type com.atsuishio.superbwarfare.inventory.menu.EnergyMenu");
               ((EnergyMenu)var9).setData(p.getId(), p.getData());
            }
         }
      }
   }

   public final int component1() {
      return this.containerId;
   }

   @NotNull
   public final List<ContainerDataMessage.Pair> component2() {
      return this.data;
   }

   @NotNull
   public final ContainerDataMessage copy(int containerId, @NotNull List<ContainerDataMessage.Pair> data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return new ContainerDataMessage(containerId, data);
   }

   // $VF: synthetic method
   public static ContainerDataMessage copy$default(ContainerDataMessage var0, int var1, List var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.containerId;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.data;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "ContainerDataMessage(containerId=" + this.containerId + ", data=" + this.data + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.containerId);
      return result * 31 + this.data.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ContainerDataMessage var2)) {
         return false;
      } else {
         return this.containerId != var2.containerId ? false : Intrinsics.areEqual(this.data, var2.data);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(ContainerDataMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeIntElement(serialDesc, 0, self.containerId);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.data);
   }

   // $VF: synthetic method
   public ContainerDataMessage(int seen0, int containerId, List data, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, ContainerDataMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.containerId = containerId;
      this.data = data;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, new ArrayListSerializer(ContainerDataPairSerializer.INSTANCE)};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<ContainerDataMessage> {
      @NotNull
      public static final ContainerDataMessage.$serializer INSTANCE = new ContainerDataMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull ContainerDataMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         ContainerDataMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final ContainerDataMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         List var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         KSerializer[] var9 = ContainerDataMessage.$childSerializers;
         if (var8.decodeSequentially()) {
            var6 = var8.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (List)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)var9[1], var7);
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
                     var7 = (List)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)var9[1], var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new ContainerDataMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = ContainerDataMessage.$childSerializers;
         return new KSerializer[]{IntSerializer.INSTANCE, var1[1]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (ContainerDataMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.ContainerDataMessage", INSTANCE, 2
         );
         var0.addElement("containerId", false);
         var0.addElement("data", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<ContainerDataMessage> serializer() {
         return (KSerializer<ContainerDataMessage>)ContainerDataMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Pair {
      private final int id;
      private final long data;

      public Pair(int id, long data) {
         this.id = id;
         this.data = data;
      }

      public final int getId() {
         return this.id;
      }

      public final long getData() {
         return this.data;
      }
   }
}
