package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.serialization.kserializer.Vec3Serializer;
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.blast.TntBlast;
import java.util.UUID;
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
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Serializable
public final class LungeMineAttackMessage extends ServerPacketPayload {
   @NotNull
   public static final LungeMineAttackMessage.Companion Companion = new LungeMineAttackMessage.Companion(null);
   private final int type;
   @NotNull
   private final UUID uuid;
   @NotNull
   private final Vec3 pos;

   public LungeMineAttackMessage(int type, @NotNull UUID uuid, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      Intrinsics.checkNotNullParameter(pos, "pos");
      super();
      this.type = type;
      this.uuid = uuid;
      this.pos = pos;
   }

   public final int getType() {
      return this.type;
   }

   @NotNull
   public final UUID getUuid() {
      return this.uuid;
   }

   @NotNull
   public final Vec3 getPos() {
      return this.pos;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      ItemStack stack = player.getMainHandItem();
      if (stack.is((Item)ModItems.LUNGE_MINE.get())) {
         if (this.type == 0) {
            Level var10000 = player.level();
            Intrinsics.checkNotNullExpressionValue(var10000, "level(...)");
            Entity lookingEntity = EntityFindUtil.findEntity(var10000, this.uuid.toString());
            if (lookingEntity == null || lookingEntity == player || !lookingEntity.isAlive() || lookingEntity.level() != player.level()) {
               return;
            }

            double strikeReach = player.getEntityReach() + 2.5 + 6.0 * lookingEntity.getDeltaMovement().length();
            if (lookingEntity.getBoundingBox().distanceToSqr(player.getEyePosition()) > strikeReach * strikeReach) {
               return;
            }

            if (!player.isCreative()) {
               stack.shrink(1);
            }

            float damage = ((Number)ExplosionConfig.LUNGE_MINE_ATTACK_DAMAGE.get()).intValue();
            RegistryAccess var10001 = player.level().registryAccess();
            Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
            DamageHandlerKt.forceHurt(
               lookingEntity,
               ModDamageTypes.causeLungeMineDamage(var10001, (Entity)player, (Entity)player),
               lookingEntity instanceof VehicleEntity ? damage : damage / 4.0F
            );
            this.causeLungeMineExplode((Entity)player, lookingEntity);
         } else if (this.type == 1) {
            double blastReach = player.getBlockReach() + 1.5;
            if (!(this.pos.distanceToSqr(player.getEyePosition()) <= blastReach * blastReach)) {
               return;
            }

            if (!player.isCreative()) {
               stack.shrink(1);
            }

            new CustomExplosion.Builder((Entity)player)
               .damage(((Number)ExplosionConfig.LUNGE_MINE_EXPLOSION_DAMAGE.get()).intValue())
               .radius(((Number)ExplosionConfig.LUNGE_MINE_EXPLOSION_RADIUS.get()).intValue())
               .withParticleType(ParticleTool.ParticleType.MEDIUM)
               .position(this.pos)
               .tntEquivalent(TntBlast.configuredCharge(null, ExplosionConfig.LUNGE_MINE_TNT_EQUIVALENT_KG, "superbwarfare:lunge_mine"))
               .explode();
         }

         player.swing(InteractionHand.MAIN_HAND);
      }
   }

   public final void causeLungeMineExplode(@NotNull Entity attacker, @NotNull Entity target) {
      Intrinsics.checkNotNullParameter(attacker, "attacker");
      Intrinsics.checkNotNullParameter(target, "target");
      new CustomExplosion.Builder(target)
         .damage(((Number)ExplosionConfig.LUNGE_MINE_EXPLOSION_DAMAGE.get()).intValue())
         .radius(((Number)ExplosionConfig.LUNGE_MINE_EXPLOSION_RADIUS.get()).intValue())
         .attacker(attacker)
         .withParticleType(ParticleTool.ParticleType.MEDIUM)
         .tntEquivalent(TntBlast.configuredCharge(null, ExplosionConfig.LUNGE_MINE_TNT_EQUIVALENT_KG, "superbwarfare:lunge_mine"))
         .explode();
   }

   public final int component1() {
      return this.type;
   }

   @NotNull
   public final UUID component2() {
      return this.uuid;
   }

   @NotNull
   public final Vec3 component3() {
      return this.pos;
   }

   @NotNull
   public final LungeMineAttackMessage copy(int type, @NotNull UUID uuid, @NotNull Vec3 pos) {
      Intrinsics.checkNotNullParameter(uuid, "uuid");
      Intrinsics.checkNotNullParameter(pos, "pos");
      return new LungeMineAttackMessage(type, uuid, pos);
   }

   // $VF: synthetic method
   public static LungeMineAttackMessage copy$default(LungeMineAttackMessage var0, int var1, UUID var2, Vec3 var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.type;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.uuid;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.pos;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "LungeMineAttackMessage(type=" + this.type + ", uuid=" + this.uuid + ", pos=" + this.pos + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.type);
      result = result * 31 + this.uuid.hashCode();
      return result * 31 + this.pos.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof LungeMineAttackMessage var2)) {
         return false;
      } else if (this.type != var2.type) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.uuid, var2.uuid) ? false : Intrinsics.areEqual(this.pos, var2.pos);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(LungeMineAttackMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      output.encodeIntElement(serialDesc, 0, self.type);
      output.encodeSerializableElement(serialDesc, 1, (SerializationStrategy)UUIDSerializer.INSTANCE, self.uuid);
      output.encodeSerializableElement(serialDesc, 2, (SerializationStrategy)Vec3Serializer.INSTANCE, self.pos);
   }

   // $VF: synthetic method
   public LungeMineAttackMessage(int seen0, int type, UUID uuid, Vec3 pos, SerializationConstructorMarker serializationConstructorMarker) {
      if (7 != (7 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 7, LungeMineAttackMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.type = type;
      this.uuid = uuid;
      this.pos = pos;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<LungeMineAttackMessage> {
      @NotNull
      public static final LungeMineAttackMessage.$serializer INSTANCE = new LungeMineAttackMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull LungeMineAttackMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         LungeMineAttackMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final LungeMineAttackMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         int var5 = 0;
         int var6 = 0;
         UUID var7 = null;
         Vec3 var8 = null;
         CompositeDecoder var9 = decoder.beginStructure(var2);
         if (var9.decodeSequentially()) {
            var6 = var9.decodeIntElement(var2, 0);
            var5 |= 1;
            var7 = (UUID)var9.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
            var5 |= 2;
            var8 = (Vec3)var9.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
            var5 |= 4;
         } else {
            while (var3) {
               int var4 = var9.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = var9.decodeIntElement(var2, 0);
                     var5 |= 1;
                     break;
                  case 1:
                     var7 = (UUID)var9.decodeSerializableElement(var2, 1, (DeserializationStrategy)UUIDSerializer.INSTANCE, var7);
                     var5 |= 2;
                     break;
                  case 2:
                     var8 = (Vec3)var9.decodeSerializableElement(var2, 2, (DeserializationStrategy)Vec3Serializer.INSTANCE, var8);
                     var5 |= 4;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var9.endStructure(var2);
         return new LungeMineAttackMessage(var5, var6, var7, var8, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         return new KSerializer[]{IntSerializer.INSTANCE, UUIDSerializer.INSTANCE, Vec3Serializer.INSTANCE};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (LungeMineAttackMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.LungeMineAttackMessage", INSTANCE, 3
         );
         var0.addElement("type", false);
         var0.addElement("uuid", false);
         var0.addElement("pos", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final KSerializer<LungeMineAttackMessage> serializer() {
         return (KSerializer<LungeMineAttackMessage>)LungeMineAttackMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
