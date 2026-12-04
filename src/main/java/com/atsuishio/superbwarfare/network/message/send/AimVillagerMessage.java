package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.network.ServerPacketPayload;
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
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.gossip.GossipType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class AimVillagerMessage extends ServerPacketPayload {
   @NotNull
   public static final AimVillagerMessage.Companion Companion = new AimVillagerMessage.Companion(null);
   private final int villagerId;

   public AimVillagerMessage(int villagerId) {
      this.villagerId = villagerId;
   }

   public final int getVillagerId() {
      return this.villagerId;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer sender = this.sender($this$handler);
      Entity var4 = sender.level().getEntity(this.villagerId);
      AbstractVillager var10000 = var4 instanceof AbstractVillager ? (AbstractVillager)var4 : null;
      if ((var4 instanceof AbstractVillager ? (AbstractVillager)var4 : null) != null) {
         AbstractVillager entity = var10000;
         if (entity instanceof Villager) {
            ((Villager)entity).getGossips().add(sender.getUUID(), GossipType.MINOR_NEGATIVE, 10);
         }

         entity.getBrain().setActiveActivityIfPossible(Activity.PANIC);
      }
   }

   public final int component1() {
      return this.villagerId;
   }

   @NotNull
   public final AimVillagerMessage copy(int villagerId) {
      return new AimVillagerMessage(villagerId);
   }

   // $VF: synthetic method
   public static AimVillagerMessage copy$default(AimVillagerMessage var0, int var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.villagerId;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "AimVillagerMessage(villagerId=" + this.villagerId + ")";
   }

   @Override
   public int hashCode() {
      return Integer.hashCode(this.villagerId);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof AimVillagerMessage var2) ? false : this.villagerId == var2.villagerId;
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(AimVillagerMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.villagerId);
   }

   // $VF: synthetic method
   public AimVillagerMessage(int seen0, int villagerId, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, AimVillagerMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.villagerId = villagerId;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<AimVillagerMessage> {
      @NotNull
      public static final AimVillagerMessage.$serializer INSTANCE = new AimVillagerMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull AimVillagerMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         AimVillagerMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final AimVillagerMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         int var6 = 0;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         if (var7.decodeSequentially()) {
            var6 = var7.decodeIntElement(var2, 0);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var7.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new AimVillagerMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (AimVillagerMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.AimVillagerMessage", INSTANCE, 1
         );
         var0.addElement("villagerId", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<AimVillagerMessage> serializer() {
         return (KSerializer<AimVillagerMessage>)AimVillagerMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
