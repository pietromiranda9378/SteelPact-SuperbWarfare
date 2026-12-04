package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunDataKt;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.SoundTool;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class AdjustZoomFovMessage extends ServerPacketPayload {
   @NotNull
   public static final AdjustZoomFovMessage.Companion Companion = new AdjustZoomFovMessage.Companion(null);
   private final double scroll;

   public AdjustZoomFovMessage(double scroll) {
      this.scroll = scroll;
   }

   public final double getScroll() {
      return this.scroll;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getMainHandItem();
      Intrinsics.checkNotNull(stack);
      GunData var10000 = GunDataKt.toGunData(stack);
      if (var10000 != null) {
         GunData gun = var10000;
         CompoundTag data = gun.data();
         if (stack.is((Item)ModItems.MINIGUN.get())) {
            double minRpm = -900.0;
            double maxRpm = 1200.0;
            int customRPM = data.getInt("CustomRPM");
            int targetCustomRPM = (int)Mth.clamp(customRPM + 50 * this.scroll, minRpm, maxRpm);
            targetCustomRPM = targetCustomRPM == -50 ? -55 : MathKt.roundToInt(targetCustomRPM / 50.0) * 50;
            data.putInt("CustomRPM", targetCustomRPM);
            player.displayClientMessage((Component)Component.literal("RPM: " + FormatTool.format0D$default(customRPM + 1200, null, 2, null)), true);
            if (customRPM > minRpm && customRPM < maxRpm) {
               Object var10001 = ModSounds.ADJUST_FOV.get();
               Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
               SoundTool.playLocalSound(player, (SoundEvent)var10001, 1.0F, 0.7F);
            }
         } else {
            double minZoom = gun.minZoom() - 1.25;
            double maxZoom = gun.maxZoom() - 1.25;
            double customZoom = data.getDouble("CustomZoom");
            data.putDouble("CustomZoom", Mth.clamp(customZoom + 0.5 * this.scroll, minZoom, maxZoom));
            if (customZoom > minZoom && customZoom < maxZoom) {
               Object var16 = ModSounds.ADJUST_FOV.get();
               Intrinsics.checkNotNullExpressionValue(var16, "get(...)");
               SoundTool.playLocalSound(player, (SoundEvent)var16, 1.0F, 0.7F);
            }
         }

         gun.save();
      }
   }

   public final double component1() {
      return this.scroll;
   }

   @NotNull
   public final AdjustZoomFovMessage copy(double scroll) {
      return new AdjustZoomFovMessage(scroll);
   }

   // $VF: synthetic method
   public static AdjustZoomFovMessage copy$default(AdjustZoomFovMessage var0, double var1, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.scroll;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "AdjustZoomFovMessage(scroll=" + this.scroll + ")";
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
         return !(other instanceof AdjustZoomFovMessage var2) ? false : Double.compare(this.scroll, var2.scroll) == 0;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AdjustZoomFovMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeDoubleElement(serialDesc, 0, self.scroll);
   }

   // $VF: synthetic method
   public AdjustZoomFovMessage(int seen0, double scroll, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, AdjustZoomFovMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.scroll = scroll;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AdjustZoomFovMessage> {
      @NotNull
      public static final AdjustZoomFovMessage.$serializer INSTANCE = new AdjustZoomFovMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AdjustZoomFovMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AdjustZoomFovMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AdjustZoomFovMessage deserialize(@NotNull Decoder decoder) {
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
         return new AdjustZoomFovMessage(var5, var6, null);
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
         this.serialize(encoder, (AdjustZoomFovMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.AdjustZoomFovMessage", INSTANCE, 1
         );
         var0.addElement("scroll", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AdjustZoomFovMessage> serializer() {
         return (KSerializer<AdjustZoomFovMessage>)AdjustZoomFovMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
