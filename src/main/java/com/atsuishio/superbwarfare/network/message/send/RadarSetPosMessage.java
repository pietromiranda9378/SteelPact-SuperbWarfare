package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.inventory.menu.FuMO25Menu;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.BlockPosSerializer;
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
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class RadarSetPosMessage extends ServerPacketPayload {
   @NotNull
   public static final RadarSetPosMessage.Companion Companion = new RadarSetPosMessage.Companion(null);
   @NotNull
   private final BlockPos pos;

   public RadarSetPosMessage(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      super();
      this.pos = pos;
   }

   @NotNull
   public final BlockPos getPos() {
      return this.pos;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      AbstractContainerMenu var4 = player.containerMenu;
      FuMO25Menu var10000 = var4 instanceof FuMO25Menu ? (FuMO25Menu)var4 : null;
      if ((var4 instanceof FuMO25Menu ? (FuMO25Menu)var4 : null) != null) {
         FuMO25Menu menu = var10000;
         if (menu.stillValid((Player)player)) {
            menu.setPos(this.pos.getX(), this.pos.getY(), this.pos.getZ());
         }
      }
   }

   @NotNull
   public final BlockPos component1() {
      return this.pos;
   }

   @NotNull
   public final RadarSetPosMessage copy(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      return new RadarSetPosMessage(pos);
   }

   // $VF: synthetic method
   public static RadarSetPosMessage copy$default(RadarSetPosMessage var0, BlockPos var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.pos;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "RadarSetPosMessage(pos=" + this.pos + ")";
   }

   @Override
   public int hashCode() {
      return this.pos.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof RadarSetPosMessage var2) ? false : Intrinsics.areEqual(this.pos, var2.pos);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(RadarSetPosMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)BlockPosSerializer.INSTANCE, self.pos);
   }

   // $VF: synthetic method
   public RadarSetPosMessage(int seen0, BlockPos pos, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, RadarSetPosMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.pos = pos;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<RadarSetPosMessage> {
      @NotNull
      public static final RadarSetPosMessage.$serializer INSTANCE = new RadarSetPosMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull RadarSetPosMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         RadarSetPosMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final RadarSetPosMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         BlockPos var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = (BlockPos)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)BlockPosSerializer.INSTANCE, var6);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (BlockPos)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)BlockPosSerializer.INSTANCE, var6);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new RadarSetPosMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{BlockPosSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (RadarSetPosMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.RadarSetPosMessage", INSTANCE, 1
         );
         var0.addElement("pos", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<RadarSetPosMessage> serializer() {
         return (KSerializer<RadarSetPosMessage>)RadarSetPosMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
