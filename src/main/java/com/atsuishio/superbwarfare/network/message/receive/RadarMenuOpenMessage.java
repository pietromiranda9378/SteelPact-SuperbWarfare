package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.client.screens.FuMO25ScreenHelper;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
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
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class RadarMenuOpenMessage extends ClientPacketPayload {
   @NotNull
   public static final RadarMenuOpenMessage.Companion Companion = new RadarMenuOpenMessage.Companion(null);
   @NotNull
   private BlockPos pos;

   public RadarMenuOpenMessage(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      super();
      this.pos = pos;
   }

   @NotNull
   public final BlockPos getPos() {
      return this.pos;
   }

   public final void setPos(@NotNull BlockPos var1) {
      Intrinsics.checkNotNullParameter(<set-?>, "<set-?>");
      this.pos = <set-?>;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      FuMO25ScreenHelper.resetEntities();
      FuMO25ScreenHelper.setPos(this.pos);
   }

   @NotNull
   public final BlockPos component1() {
      return this.pos;
   }

   @NotNull
   public final RadarMenuOpenMessage copy(@NotNull BlockPos pos) {
      Intrinsics.checkNotNullParameter(pos, "pos");
      return new RadarMenuOpenMessage(pos);
   }

   // $VF: synthetic method
   public static RadarMenuOpenMessage copy$default(RadarMenuOpenMessage var0, BlockPos var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.pos;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "RadarMenuOpenMessage(pos=" + this.pos + ")";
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
         return !(other instanceof RadarMenuOpenMessage var2) ? false : Intrinsics.areEqual(this.pos, var2.pos);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(RadarMenuOpenMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)BlockPosSerializer.INSTANCE, self.pos);
   }

   // $VF: synthetic method
   public RadarMenuOpenMessage(int seen0, BlockPos pos, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, RadarMenuOpenMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.pos = pos;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<RadarMenuOpenMessage> {
      @NotNull
      public static final RadarMenuOpenMessage.$serializer INSTANCE = new RadarMenuOpenMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull RadarMenuOpenMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         RadarMenuOpenMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final RadarMenuOpenMessage deserialize(@NotNull Decoder decoder) {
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
         return new RadarMenuOpenMessage(var5, var6, null);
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
         this.serialize(encoder, (RadarMenuOpenMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.RadarMenuOpenMessage", INSTANCE, 1
         );
         var0.addElement("pos", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<RadarMenuOpenMessage> serializer() {
         return (KSerializer<RadarMenuOpenMessage>)RadarMenuOpenMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
