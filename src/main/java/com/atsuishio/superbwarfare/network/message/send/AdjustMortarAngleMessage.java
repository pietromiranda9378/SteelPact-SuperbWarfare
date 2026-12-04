package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.entity.vehicle.MortarEntity;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.SoundTool;
import com.atsuishio.superbwarfare.tools.TraceTool;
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
import kotlinx.serialization.internal.DoubleSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class AdjustMortarAngleMessage extends ServerPacketPayload {
   @NotNull
   public static final AdjustMortarAngleMessage.Companion Companion = new AdjustMortarAngleMessage.Companion(null);
   private final double scroll;

   public AdjustMortarAngleMessage(double scroll) {
      this.scroll = scroll;
   }

   public final double getScroll() {
      return this.scroll;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      Entity var4 = TraceTool.findLookingEntity((Entity)player, 6.0);
      MortarEntity var10000 = var4 instanceof MortarEntity ? (MortarEntity)var4 : null;
      if ((var4 instanceof MortarEntity ? (MortarEntity)var4 : null) != null) {
         MortarEntity looking = var10000;
         looking.getEntityData()
            .set(
               MortarEntity.TARGET_PITCH,
               (float)Mth.clamp(((Number)looking.getEntityData().get(MortarEntity.TARGET_PITCH)).doubleValue() + 0.5 * this.scroll, -89.0, -20.0)
            );
         Object var10001 = ModSounds.ADJUST_FOV.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         SoundTool.playLocalSound(player, (SoundEvent)var10001, 1.0F, 0.7F);
      }
   }

   public final double component1() {
      return this.scroll;
   }

   @NotNull
   public final AdjustMortarAngleMessage copy(double scroll) {
      return new AdjustMortarAngleMessage(scroll);
   }

   // $VF: synthetic method
   public static AdjustMortarAngleMessage copy$default(AdjustMortarAngleMessage var0, double var1, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.scroll;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "AdjustMortarAngleMessage(scroll=" + this.scroll + ")";
   }

   @Override
   public int hashCode() {
      return Double.hashCode(this.scroll);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof AdjustMortarAngleMessage var2) ? false : Double.compare(this.scroll, var2.scroll) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AdjustMortarAngleMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeDoubleElement(serialDesc, 0, self.scroll);
   }

   // $VF: synthetic method
   public AdjustMortarAngleMessage(int seen0, double scroll, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, AdjustMortarAngleMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.scroll = scroll;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AdjustMortarAngleMessage> {
      @NotNull
      public static final AdjustMortarAngleMessage.$serializer INSTANCE = new AdjustMortarAngleMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AdjustMortarAngleMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AdjustMortarAngleMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AdjustMortarAngleMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         double var6 = 0.0;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         if (var8.decodeSequentially()) {
            var6 = var8.decodeDoubleElement(var2, 0);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var8.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var8.decodeDoubleElement(var2, 0);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new AdjustMortarAngleMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{DoubleSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AdjustMortarAngleMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.AdjustMortarAngleMessage", INSTANCE, 1
         );
         var0.addElement("scroll", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AdjustMortarAngleMessage> serializer() {
         return (KSerializer<AdjustMortarAngleMessage>)AdjustMortarAngleMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
