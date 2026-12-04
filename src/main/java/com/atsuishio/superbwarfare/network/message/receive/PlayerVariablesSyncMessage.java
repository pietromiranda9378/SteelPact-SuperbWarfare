package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.capability.ModCapabilities;
import com.atsuishio.superbwarfare.capability.player.PlayerVariable;
import com.atsuishio.superbwarfare.data.gun.Ammo;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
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
import kotlinx.serialization.internal.ByteSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class PlayerVariablesSyncMessage extends ClientPacketPayload {
   @NotNull
   public static final PlayerVariablesSyncMessage.Companion Companion = new PlayerVariablesSyncMessage.Companion(null);
   private final int target;
   @NotNull
   private final Map<Byte, Integer> data;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;

   public PlayerVariablesSyncMessage(int target, @NotNull Map<Byte, Integer> data) {
      Intrinsics.checkNotNullParameter(data, "data");
      super();
      this.target = target;
      this.data = data;
   }

   public final int getTarget() {
      return this.target;
   }

   @NotNull
   public final Map<Byte, Integer> getData() {
      return this.data;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      if (var10000 != null) {
         Entity var11 = var10000.getEntity(this.target);
         if (var11 != null) {
            Entity entity = var11;
            PlayerVariable variables = (PlayerVariable)entity.getCapability(ModCapabilities.PLAYER_VARIABLE, null).orElse(new PlayerVariable());

            for (Entry entry : this.data.entrySet()) {
               byte type = ((Number)entry.getKey()).byteValue();
               if (type == -1) {
                  variables.setActiveThermalImaging(((Number)entry.getValue()).intValue() == 1);
               } else {
                  Collection $this$toTypedArray$iv = (Collection)PlayerVariablesSyncMessage.EntriesMappings.entries$0;
                  int $i$f$toTypedArray = 0;
                  Ammo[] types = $this$toTypedArray$iv.toArray(new Ammo[0]);
                  if (type < types.length) {
                     types[type].set(variables, ((Number)entry.getValue()).intValue());
                  }
               }
            }

            return;
         }
      }
   }

   public final int component1() {
      return this.target;
   }

   @NotNull
   public final Map<Byte, Integer> component2() {
      return this.data;
   }

   @NotNull
   public final PlayerVariablesSyncMessage copy(int target, @NotNull Map<Byte, Integer> data) {
      Intrinsics.checkNotNullParameter(data, "data");
      return new PlayerVariablesSyncMessage(target, data);
   }

   // $VF: synthetic method
   public static PlayerVariablesSyncMessage copy$default(PlayerVariablesSyncMessage var0, int var1, Map var2, int var3, Object var4) {
      if ((var3 & 1) != 0) {
         var1 = var0.target;
      }

      if ((var3 & 2) != 0) {
         var2 = var0.data;
      }

      return var0.copy(var1, var2);
   }

   @NotNull
   @Override
   public String toString() {
      return "PlayerVariablesSyncMessage(target=" + this.target + ", data=" + this.data + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.target);
      return result * 31 + this.data.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PlayerVariablesSyncMessage var2)) {
         return false;
      } else {
         return this.target != var2.target ? false : Intrinsics.areEqual(this.data, var2.data);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(PlayerVariablesSyncMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeIntElement(serialDesc, 0, self.target);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)var3[1], self.data);
   }

   // $VF: synthetic method
   public PlayerVariablesSyncMessage(int seen0, int target, Map data, SerializationConstructorMarker serializationConstructorMarker) {
      if (3 != (3 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 3, PlayerVariablesSyncMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.target = target;
      this.data = data;
   }

   static {
      KSerializer[] var0 = new KSerializer[]{null, new LinkedHashMapSerializer((KSerializer)ByteSerializer.INSTANCE, (KSerializer)IntSerializer.INSTANCE)};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<PlayerVariablesSyncMessage> {
      @NotNull
      public static final PlayerVariablesSyncMessage.$serializer INSTANCE = new PlayerVariablesSyncMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull PlayerVariablesSyncMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         PlayerVariablesSyncMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final PlayerVariablesSyncMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         Map var7 = null;
         CompositeDecoder var8 = decoder.beginStructure(var2);
         KSerializer[] var9 = PlayerVariablesSyncMessage.$childSerializers;
         if (var8.decodeSequentially()) {
            var6 = var8.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (Map)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)var9[1], var7);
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
                     var7 = (Map)var8.decodeSerializableElement(var2, 1, (DeserializationStrategy)var9[1], var7);
                     var5 |= 2;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var8.endStructure(var2);
         return new PlayerVariablesSyncMessage(var5, var6, var7, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = PlayerVariablesSyncMessage.$childSerializers;
         return new KSerializer[]{IntSerializer.INSTANCE, var1[1]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (PlayerVariablesSyncMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.PlayerVariablesSyncMessage", INSTANCE, 2
         );
         var0.addElement("target", false);
         var0.addElement("data", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<PlayerVariablesSyncMessage> serializer() {
         return (KSerializer<PlayerVariablesSyncMessage>)PlayerVariablesSyncMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

   // $VF: synthetic class
      public class EntriesMappings {
      // $VF: synthetic field
      public static final EnumEntries<Ammo> entries$0 = EnumEntriesKt.enumEntries(Ammo.values());
   }
}
