package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.inventory.menu.VehicleAssemblingMenu;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.ResourceLocationSerializer;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class AssembleVehicleMessage extends ServerPacketPayload {
   @NotNull
   public static final AssembleVehicleMessage.Companion Companion = new AssembleVehicleMessage.Companion(null);
   @NotNull
   private final ResourceLocation id;
   private final int containerId;

   public AssembleVehicleMessage(@NotNull ResourceLocation id, int containerId) {
      Intrinsics.checkNotNullParameter(id, "id");
      super();
      this.id = id;
      this.containerId = containerId;
   }

   @NotNull
   public final ResourceLocation getId() {
      return this.id;
   }

   public final int getContainerId() {
      return this.containerId;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      AbstractContainerMenu var4 = player.containerMenu;
      VehicleAssemblingMenu var10000 = var4 instanceof VehicleAssemblingMenu ? (VehicleAssemblingMenu)var4 : null;
      if ((var4 instanceof VehicleAssemblingMenu ? (VehicleAssemblingMenu)var4 : null) != null) {
         VehicleAssemblingMenu menu = var10000;
         if (menu.containerId == this.containerId) {
            menu.assembleVehicle(this.id, player);
         }
      }
   }

   @NotNull
   public final ResourceLocation component1() {
      return this.id;
   }

   public final int component2() {
      return this.containerId;
   }

   @NotNull
   public final AssembleVehicleMessage copy(@NotNull ResourceLocation id, int containerId) {
      Intrinsics.checkNotNullParameter(id, "id");
      return new AssembleVehicleMessage(id, containerId);
   }

   // $VF: synthetic method
   public static AssembleVehicleMessage copy$default(AssembleVehicleMessage var0, ResourceLocation var1, int var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.containerId;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "AssembleVehicleMessage(id=" + this.id + ", containerId=" + this.containerId + ")";
   }

   @Override
   public int hashCode() {
      int result = this.id.hashCode();
      return result * 31 + Integer.hashCode(this.containerId);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AssembleVehicleMessage var2)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.id, var2.id) ? false : this.containerId == var2.containerId;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AssembleVehicleMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)ResourceLocationSerializer.INSTANCE, self.id);
      output.encodeIntElement(serialDesc, 1, self.containerId);
   }

   // $VF: synthetic method
   public AssembleVehicleMessage(int seen0, ResourceLocation id, int containerId, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, AssembleVehicleMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.id = id;
      this.containerId = containerId;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AssembleVehicleMessage> {
      @NotNull
      public static final AssembleVehicleMessage.$serializer INSTANCE = new AssembleVehicleMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AssembleVehicleMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AssembleVehicleMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AssembleVehicleMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         ResourceLocation var6 = null;
         int var7 = 0;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = (ResourceLocation)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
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
                     var6 = (ResourceLocation)var8.decodeSerializableElement(var2, 0, (DeserializationStrategy)ResourceLocationSerializer.INSTANCE, var6);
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
         return new AssembleVehicleMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{ResourceLocationSerializer.INSTANCE, IntSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AssembleVehicleMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.AssembleVehicleMessage", INSTANCE, 2
         );
         var0.addElement("id", false);
         var0.addElement("containerId", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AssembleVehicleMessage> serializer() {
         return (KSerializer<AssembleVehicleMessage>)AssembleVehicleMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
