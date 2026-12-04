package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.inventory.menu.ReforgingTableMenu;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.perk.Perk;
import java.util.List;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class SetPerkLevelMessage extends ServerPacketPayload {
   @NotNull
   public static final SetPerkLevelMessage.Companion Companion = new SetPerkLevelMessage.Companion(null);
   private final int msgType;
   private final boolean add;

   public SetPerkLevelMessage(int msgType, boolean add) {
      this.msgType = msgType;
      this.add = add;
   }

   public final int getMsgType() {
      return this.msgType;
   }

   public final boolean getAdd() {
      return this.add;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      AbstractContainerMenu var5 = player.containerMenu;
      ReforgingTableMenu var10000 = var5 instanceof ReforgingTableMenu ? (ReforgingTableMenu)var5 : null;
      if ((var5 instanceof ReforgingTableMenu ? (ReforgingTableMenu)var5 : null) != null) {
         ReforgingTableMenu menu = var10000;
         if (menu.stillValid((Player)player)) {
            Perk.Type var6 = (Perk.Type)CollectionsKt.getOrNull((List)Perk.Type.getEntries(), this.msgType);
            if (var6 != null) {
               Perk.Type type = var6;
               menu.setPerkLevel(type, this.add, player.getAbilities().instabuild);
            }
         }
      }
   }

   public final int component1() {
      return this.msgType;
   }

   public final boolean component2() {
      return this.add;
   }

   @NotNull
   public final SetPerkLevelMessage copy(int msgType, boolean add) {
      return new SetPerkLevelMessage(msgType, add);
   }

   // $VF: synthetic method
   public static SetPerkLevelMessage copy$default(SetPerkLevelMessage var0, int var1, boolean var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.msgType;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.add;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "SetPerkLevelMessage(msgType=" + this.msgType + ", add=" + this.add + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.msgType);
      return result * 31 + Boolean.hashCode(this.add);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof SetPerkLevelMessage var2)) {
         return false;
      } else {
         return this.msgType != var2.msgType ? false : this.add == var2.add;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(SetPerkLevelMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.msgType);
      output.encodeBooleanElement(serialDesc, 1, self.add);
   }

   // $VF: synthetic method
   public SetPerkLevelMessage(int seen0, int msgType, boolean add, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, SetPerkLevelMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.msgType = msgType;
      this.add = add;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<SetPerkLevelMessage> {
      @NotNull
      public static final SetPerkLevelMessage.$serializer INSTANCE = new SetPerkLevelMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull SetPerkLevelMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         SetPerkLevelMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final SetPerkLevelMessage deserialize(@NotNull Decoder decoder) {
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
         return new SetPerkLevelMessage(var5, var6, var7, null);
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
         this.serialize(encoder, (SetPerkLevelMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.SetPerkLevelMessage", INSTANCE, 2
         );
         var0.addElement("msgType", false);
         var0.addElement("add", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<SetPerkLevelMessage> serializer() {
         return (KSerializer<SetPerkLevelMessage>)SetPerkLevelMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
