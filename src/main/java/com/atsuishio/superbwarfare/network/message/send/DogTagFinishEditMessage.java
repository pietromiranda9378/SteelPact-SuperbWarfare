package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import java.util.Arrays;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Reflection;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.ReferenceArraySerializer;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.ShortArraySerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class DogTagFinishEditMessage extends ServerPacketPayload {
   @NotNull
   public static final DogTagFinishEditMessage.Companion Companion = new DogTagFinishEditMessage.Companion(null);
   @NotNull
   private final short[][] colors;
   @NotNull
   private final String name;
   private final boolean mainHand;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public DogTagFinishEditMessage(@NotNull short[][] colors, @NotNull String name, boolean mainHand) {
      Intrinsics.checkNotNullParameter(colors, "colors");
      Intrinsics.checkNotNullParameter(name, "name");
      super();
      this.colors = colors;
      this.name = name;
      this.mainHand = mainHand;
   }

   @NotNull
   public final short[][] getColors() {
      return this.colors;
   }

   @NotNull
   public final String getName() {
      return this.name;
   }

   public final boolean getMainHand() {
      return this.mainHand;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer serverPlayer = this.sender($this$handler);
      ItemStack stack = this.mainHand ? serverPlayer.getMainHandItem() : serverPlayer.getOffhandItem();
      if (stack.is((Item)ModItems.DOG_TAG.get())) {
         CompoundTag colorsTag = new CompoundTag();
         int i = 0;

         for (int var6 = ((Object[])this.colors).length; i < var6; i++) {
            int[] color = new int[this.colors[i].length];
            int j = 0;

            for (int var9 = this.colors[i].length; j < var9; j++) {
               color[j] = this.colors[i][j];
            }

            colorsTag.putIntArray("Color" + i, color);
         }

         stack.getOrCreateTag().put("Colors", (Tag)colorsTag);
         if (this.name.length() != 0) {
            stack.setHoverName((Component)Component.literal(this.name));
         }
      }
   }

   @NotNull
   public final short[][] component1() {
      return this.colors;
   }

   @NotNull
   public final String component2() {
      return this.name;
   }

   public final boolean component3() {
      return this.mainHand;
   }

   @NotNull
   public final DogTagFinishEditMessage copy(@NotNull short[][] colors, @NotNull String name, boolean mainHand) {
      Intrinsics.checkNotNullParameter(colors, "colors");
      Intrinsics.checkNotNullParameter(name, "name");
      return new DogTagFinishEditMessage(colors, name, mainHand);
   }

   // $VF: synthetic method
   public static DogTagFinishEditMessage copy$default(DogTagFinishEditMessage var0, short[][] var1, String var2, boolean var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.colors;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.name;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.mainHand;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "DogTagFinishEditMessage(colors=" + Arrays.toString((Object[])this.colors) + ", name=" + this.name + ", mainHand=" + this.mainHand + ")";
   }

   @Override
   public int hashCode() {
      int result = Arrays.hashCode((Object[])this.colors);
      result = result * 31 + this.name.hashCode();
      return result * 31 + Boolean.hashCode(this.mainHand);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DogTagFinishEditMessage var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.colors, var2.colors)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.name, var2.name) ? false : this.mainHand == var2.mainHand;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(DogTagFinishEditMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)var3[0], self.colors);
      output.encodeStringElement(serialDesc, 1, self.name);
      output.encodeBooleanElement(serialDesc, 2, self.mainHand);
   }

   // $VF: synthetic method
   public DogTagFinishEditMessage(int seen0, short[][] colors, String name, boolean mainHand, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, DogTagFinishEditMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.colors = colors;
      this.name = name;
      this.mainHand = mainHand;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{
         new ReferenceArraySerializer(Reflection.getOrCreateKotlinClass(short[].class), (KSerializer)ShortArraySerializer.INSTANCE), null, null
      };
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<DogTagFinishEditMessage> {
      @NotNull
      public static final DogTagFinishEditMessage.$serializer INSTANCE = new DogTagFinishEditMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull DogTagFinishEditMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         DogTagFinishEditMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final DogTagFinishEditMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         short[][] var6 = null;
         String var7 = null;
         boolean var8 = false;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         KSerializer[] var10 = DogTagFinishEditMessage.$childSerializers;
         if (var9.decodeSequentially()) {
            var6 = (short[][])var9.decodeSerializableElement(var2, 0, (DeserializationStrategy)var10[0], var6);
            var5 |= 1;
            var7 = var9.decodeStringElement(var2, 1);
            var5 |= 2;
            var8 = var9.decodeBooleanElement(var2, 2);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (short[][])var9.decodeSerializableElement(var2, 0, (DeserializationStrategy)var10[0], var6);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var9.decodeStringElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var9.decodeBooleanElement(var2, 2);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new DogTagFinishEditMessage(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = DogTagFinishEditMessage.$childSerializers;
         return new KSerializer[]{var1[0], StringSerializer.INSTANCE, BooleanSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (DogTagFinishEditMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.DogTagFinishEditMessage", INSTANCE, 3
         );
         var0.addElement("colors", false);
         var0.addElement("name", false);
         var0.addElement("mainHand", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<DogTagFinishEditMessage> serializer() {
         return (KSerializer<DogTagFinishEditMessage>)DogTagFinishEditMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
