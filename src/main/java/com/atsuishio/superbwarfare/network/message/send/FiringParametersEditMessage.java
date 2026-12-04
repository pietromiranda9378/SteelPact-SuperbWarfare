package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem;
import com.atsuishio.superbwarfare.item.misc.FiringParametersItemKt;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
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
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class FiringParametersEditMessage extends ServerPacketPayload {
   @NotNull
   public static final FiringParametersEditMessage.Companion Companion = new FiringParametersEditMessage.Companion(null);
   private final int x;
   private final int y;
   private final int z;
   private final int radius;
   private final boolean isDepressed;
   private final boolean mainHand;

   public FiringParametersEditMessage(int x, int y, int z, int radius, boolean isDepressed, boolean mainHand) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.radius = radius;
      this.isDepressed = isDepressed;
      this.mainHand = mainHand;
   }

   public final int getX() {
      return this.x;
   }

   public final int getY() {
      return this.y;
   }

   public final int getZ() {
      return this.z;
   }

   public final int getRadius() {
      return this.radius;
   }

   public final boolean isDepressed() {
      return this.isDepressed;
   }

   public final boolean getMainHand() {
      return this.mainHand;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = this.mainHand ? player.getMainHandItem() : player.getOffhandItem();
      Intrinsics.checkNotNull(stack);
      RegistryObject[] item = new RegistryObject[]{ModItems.FIRING_PARAMETERS, ModItems.ARTILLERY_INDICATOR};
      if (MinecraftUtil.is(stack, item)) {
         FiringParametersItemKt.setFiringParameters(
            stack, new FiringParametersItem.Parameters(new BlockPos(this.x, this.y, this.z), this.radius, this.isDepressed)
         );
         Item itemx = stack.getItem();
         if (itemx instanceof ArtilleryIndicatorItem) {
            ((ArtilleryIndicatorItem)itemx).setTarget(stack, (Player)player);
         }
      }
   }

   public final int component1() {
      return this.x;
   }

   public final int component2() {
      return this.y;
   }

   public final int component3() {
      return this.z;
   }

   public final int component4() {
      return this.radius;
   }

   public final boolean component5() {
      return this.isDepressed;
   }

   public final boolean component6() {
      return this.mainHand;
   }

   @NotNull
   public final FiringParametersEditMessage copy(int x, int y, int z, int radius, boolean isDepressed, boolean mainHand) {
      return new FiringParametersEditMessage(x, y, z, radius, isDepressed, mainHand);
   }

   // $VF: synthetic method
   public static FiringParametersEditMessage copy$default(
      FiringParametersEditMessage var0, int var1, int var2, int var3, int var4, boolean var5, boolean var6, int var7, Object var8
   ) {
      if ((var7 & 1) != 0) {
         var1 = var0.x;
      }

      if ((var7 & 2) != 0) {
         var2 = var0.y;
      }

      if ((var7 & 4) != 0) {
         var3 = var0.z;
      }

      if ((var7 & 8) != 0) {
         var4 = var0.radius;
      }

      if ((var7 & 16) != 0) {
         var5 = var0.isDepressed;
      }

      if ((var7 & 32) != 0) {
         var6 = var0.mainHand;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6);
   }

   @NotNull
   @Override
   public String toString() {
      return "FiringParametersEditMessage(x="
         + this.x
         + ", y="
         + this.y
         + ", z="
         + this.z
         + ", radius="
         + this.radius
         + ", isDepressed="
         + this.isDepressed
         + ", mainHand="
         + this.mainHand
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.x);
      result = result * 31 + Integer.hashCode(this.y);
      result = result * 31 + Integer.hashCode(this.z);
      result = result * 31 + Integer.hashCode(this.radius);
      result = result * 31 + Boolean.hashCode(this.isDepressed);
      return result * 31 + Boolean.hashCode(this.mainHand);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof FiringParametersEditMessage var2)) {
         return false;
      } else if (this.x != var2.x) {
         return false;
      } else if (this.y != var2.y) {
         return false;
      } else if (this.z != var2.z) {
         return false;
      } else if (this.radius != var2.radius) {
         return false;
      } else {
         return this.isDepressed != var2.isDepressed ? false : this.mainHand == var2.mainHand;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(FiringParametersEditMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.x);
      output.encodeIntElement(serialDesc, 1, self.y);
      output.encodeIntElement(serialDesc, 2, self.z);
      output.encodeIntElement(serialDesc, 3, self.radius);
      output.encodeBooleanElement(serialDesc, 4, self.isDepressed);
      output.encodeBooleanElement(serialDesc, 5, self.mainHand);
   }

   // $VF: synthetic method
   public FiringParametersEditMessage(
      int seen0, int x, int y, int z, int radius, boolean isDepressed, boolean mainHand, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (63 != (63 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 63, FiringParametersEditMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.x = x;
      this.y = y;
      this.z = z;
      this.radius = radius;
      this.isDepressed = isDepressed;
      this.mainHand = mainHand;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<FiringParametersEditMessage> {
      @NotNull
      public static final FiringParametersEditMessage.$serializer INSTANCE = new FiringParametersEditMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull FiringParametersEditMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         FiringParametersEditMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final FiringParametersEditMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         int var8 = 0;
         int var9 = 0;
         boolean var10 = false;
         boolean var11 = false;
         CompositeDecoder var12 = decoder.beginStructure(var2);
         if (var12.decodeSequentially()) {
            var6 = var12.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var12.decodeIntElement(var2, 1);
            var5 |= 2;
            var8 = var12.decodeIntElement(var2, 2);
            var5 |= 4;
            var9 = var12.decodeIntElement(var2, 3);
            var5 |= 8;
            var10 = var12.decodeBooleanElement(var2, 4);
            var5 |= 16;
            var11 = var12.decodeBooleanElement(var2, 5);
            var5 |= 32;
         } else {
            while (var3) {
               int var4 = var12.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var12.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var12.decodeIntElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var12.decodeIntElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = var12.decodeIntElement(var2, 3);
                     var5 |= 8;
                     break;
                  case 4:
                     var10 = var12.decodeBooleanElement(var2, 4);
                     var5 |= 16;
                     break;
                  case 5:
                     var11 = var12.decodeBooleanElement(var2, 5);
                     var5 |= 32;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var12.endStructure(var2);
         return new FiringParametersEditMessage(var5, var6, var7, var8, var9, var10, var11, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            IntSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            BooleanSerializer.INSTANCE
         };
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (FiringParametersEditMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.FiringParametersEditMessage", INSTANCE, 6
         );
         var0.addElement("x", false);
         var0.addElement("y", false);
         var0.addElement("z", false);
         var0.addElement("radius", false);
         var0.addElement("isDepressed", false);
         var0.addElement("mainHand", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<FiringParametersEditMessage> serializer() {
         return (KSerializer<FiringParametersEditMessage>)FiringParametersEditMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
