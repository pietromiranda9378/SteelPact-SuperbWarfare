package com.atsuishio.superbwarfare.network.message.receive;

import com.atsuishio.superbwarfare.config.client.KillMessageConfig;
import com.atsuishio.superbwarfare.event.KillMessageHandler;
import com.atsuishio.superbwarfare.network.ClientPacketPayload;
import com.atsuishio.superbwarfare.tools.LivingKillRecord;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Queue;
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
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class LivingGunKillMessage extends ClientPacketPayload {
   @NotNull
   public static final LivingGunKillMessage.Companion Companion = new LivingGunKillMessage.Companion(null);
   private final int attackerId;
   private final int targetId;
   private final boolean headshot;
   @NotNull
   private final ResourceKey<DamageType> damageType;

   public LivingGunKillMessage(int attackerId, int targetId, boolean headshot, @NotNull ResourceKey<DamageType> damageType) {
      Intrinsics.checkNotNullParameter(damageType, "damageType");
      super();
      this.attackerId = attackerId;
      this.targetId = targetId;
      this.headshot = headshot;
      this.damageType = damageType;
   }

   public final int getAttackerId() {
      return this.attackerId;
   }

   public final int getTargetId() {
      return this.targetId;
   }

   public final boolean getHeadshot() {
      return this.headshot;
   }

   @NotNull
   public final ResourceKey<DamageType> getDamageType() {
      return this.damageType;
   }

   /** @deprecated */
   // $VF: synthetic method
   @Serializable(with = DamageTypeResourceKeySerializer.class)
   public static void getDamageType$annotations() {
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ClientLevel var10000 = MinecraftUtil.getClientLevel();
      if (var10000 != null) {
         ClientLevel level = var10000;
         Entity target = level.getEntity(this.attackerId);
         LivingEntity var10 = target instanceof LivingEntity ? (LivingEntity)target : null;
         if ((target instanceof LivingEntity ? (LivingEntity)target : null) != null) {
            LivingEntity entity = var10;
            int $i$a$-takeIf-LivingGunKillMessage$handler$attacker$1 = 0;
            LivingEntity var11 = entity instanceof Player || entity instanceof OwnableEntity && ((OwnableEntity)entity).getOwner() instanceof Player
               ? entity
               : null;
            if (var11 != null) {
               LivingEntity attacker = var11;
               Entity var12 = level.getEntity(this.targetId);
               if (var12 != null) {
                  target = var12;
                  if (KillMessageHandler.INSTANCE.getQUEUE().size() >= ((Number)KillMessageConfig.KILL_MESSAGE_COUNT.get()).intValue()) {
                     KillMessageHandler.INSTANCE.getQUEUE().poll();
                  }

                  Queue var13 = KillMessageHandler.INSTANCE.getQUEUE();
                  ItemStack var10005 = attacker.getMainHandItem();
                  Intrinsics.checkNotNullExpressionValue(var10005, "getMainHandItem(...)");
                  var13.offer(new LivingKillRecord(attacker, target, var10005, this.headshot, this.damageType));
               }
            }
         }
      }
   }

   public final int component1() {
      return this.attackerId;
   }

   public final int component2() {
      return this.targetId;
   }

   public final boolean component3() {
      return this.headshot;
   }

   @NotNull
   public final ResourceKey<DamageType> component4() {
      return this.damageType;
   }

   @NotNull
   public final LivingGunKillMessage copy(int attackerId, int targetId, boolean headshot, @NotNull ResourceKey<DamageType> damageType) {
      Intrinsics.checkNotNullParameter(damageType, "damageType");
      return new LivingGunKillMessage(attackerId, targetId, headshot, damageType);
   }

   // $VF: synthetic method
   public static LivingGunKillMessage copy$default(LivingGunKillMessage var0, int var1, int var2, boolean var3, ResourceKey var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.attackerId;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.targetId;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.headshot;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.damageType;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "LivingGunKillMessage(attackerId="
         + this.attackerId
         + ", targetId="
         + this.targetId
         + ", headshot="
         + this.headshot
         + ", damageType="
         + this.damageType
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.attackerId);
      result = result * 31 + Integer.hashCode(this.targetId);
      result = result * 31 + Boolean.hashCode(this.headshot);
      return result * 31 + this.damageType.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LivingGunKillMessage var2)) {
         return false;
      } else if (this.attackerId != var2.attackerId) {
         return false;
      } else if (this.targetId != var2.targetId) {
         return false;
      } else {
         return this.headshot != var2.headshot ? false : Intrinsics.areEqual(this.damageType, var2.damageType);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(LivingGunKillMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.attackerId);
      output.encodeIntElement(serialDesc, 1, self.targetId);
      output.encodeBooleanElement(serialDesc, 2, self.headshot);
      output.encodeSerializableElement(serialDesc, 3, (SerializationStrategy)DamageTypeResourceKeySerializer.INSTANCE, self.damageType);
   }

   // $VF: synthetic method
   public LivingGunKillMessage(
      int seen0, int attackerId, int targetId, boolean headshot, ResourceKey damageType, SerializationConstructorMarker serializationConstructorMarker
   ) {
      if (15 != (15 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 15, LivingGunKillMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.attackerId = attackerId;
      this.targetId = targetId;
      this.headshot = headshot;
      this.damageType = damageType;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<LivingGunKillMessage> {
      @NotNull
      public static final LivingGunKillMessage.$serializer INSTANCE = new LivingGunKillMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull LivingGunKillMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         LivingGunKillMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final LivingGunKillMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         int var7 = 0;
         boolean var8 = false;
         ResourceKey var9 = null;
         CompositeDecoder var10 = decoder.beginStructure(var2);
         if (var10.decodeSequentially()) {
            var6 = var10.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = var10.decodeIntElement(var2, 1);
            var5 |= 2;
            var8 = var10.decodeBooleanElement(var2, 2);
            var5 |= 4;
            var9 = (ResourceKey)var10.decodeSerializableElement(var2, 3, (DeserializationStrategy)DamageTypeResourceKeySerializer.INSTANCE, var9);
            var5 |= 8;
         } else {
            while (var3) {
               int var4 = var10.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var10.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = var10.decodeIntElement(var2, 1);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = var10.decodeBooleanElement(var2, 2);
                     var5 |= 4;
                     break;
                  case 3:
                     var9 = (ResourceKey)var10.decodeSerializableElement(var2, 3, (DeserializationStrategy)DamageTypeResourceKeySerializer.INSTANCE, var9);
                     var5 |= 8;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var10.endStructure(var2);
         return new LivingGunKillMessage(var5, var6, var7, var8, var9, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, IntSerializer.INSTANCE, BooleanSerializer.INSTANCE, DamageTypeResourceKeySerializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (LivingGunKillMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.receive.LivingGunKillMessage", INSTANCE, 4
         );
         var0.addElement("attackerId", false);
         var0.addElement("targetId", false);
         var0.addElement("headshot", false);
         var0.addElement("damageType", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<LivingGunKillMessage> serializer() {
         return (KSerializer<LivingGunKillMessage>)LivingGunKillMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
