package com.atsuishio.superbwarfare.network.message.send;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.network.ServerPacketPayload;
import com.atsuishio.superbwarfare.serialization.kserializer.UUIDSerializer;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.math.MathKt;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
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
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.GeneratedSerializer.DefaultImpls;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.network.NetworkEvent.Context;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Serializable
public final class MeleeAttackMessage extends ServerPacketPayload {
   @NotNull
   public static final MeleeAttackMessage.Companion Companion = new MeleeAttackMessage.Companion(null);
   @NotNull
   private final List<UUID> uuidList;
   @JvmField
   @NotNull
   private static final KSerializer<Object>[] $childSerializers;
   private static final Logger LOGGER = LoggerFactory.getLogger(MeleeAttackMessage.class);
   private static final long WARN_INTERVAL_NANOS = 10000000000L;
   @NotNull
   private static final ConcurrentHashMap<UUID, Long> lastWarnNanos = new ConcurrentHashMap<>();
   @NotNull
   private static final MeleeAttackMessage.Companion.CooldownTracker cooldownTracker = new MeleeAttackMessage.Companion.CooldownTracker();

   public MeleeAttackMessage(@NotNull List<UUID> uuidList) {
      Intrinsics.checkNotNullParameter(uuidList, "uuidList");
      super();
      this.uuidList = uuidList;
   }

   @NotNull
   public final List<UUID> getUuidList() {
      return this.uuidList;
   }

   @Override
   public void handler(@NotNull Supplier<Context> $this$handler) {
      Intrinsics.checkNotNullParameter($this$handler, "<this>");
      ServerPlayer player = this.sender($this$handler);
      if (!player.isSpectator() && player.isAlive()) {
         ItemStack stack = player.getMainHandItem();
         Item level = stack.getItem();
         GunItem var10000 = level instanceof GunItem ? (GunItem)level : null;
         if ((level instanceof GunItem ? (GunItem)level : null) != null) {
            GunItem item = var10000;
            GunData.Companion var21 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.Companion.from$default(var21, stack, null, 2, null);
            if (item.hasMeleeAttack(data)) {
               Level levelx = player.level();
               int duration = RangesKt.coerceAtLeast(data.get(GunProp.MELEE_DURATION).intValue(), 1);
               MeleeAttackMessage.Companion.CooldownTracker var22 = cooldownTracker;
               UUID var10001 = player.getUUID();
               Intrinsics.checkNotNullExpressionValue(var10001, "getUUID(...)");
               if (!var22.tryAttack(var10001, levelx.getGameTime(), duration)) {
                  Companion.warnOnce(player, "cooldown (duration=" + duration + "t)");
               } else {
                  double maxDistance = player.getEntityReach() + data.get(GunProp.MELEE_RANGE).doubleValue() + 2.0;
                  double maxDistanceSqr = maxDistance * maxDistance;
                  double halfConeDegrees = RangesKt.coerceAtMost(RangesKt.coerceIn(data.get(GunProp.MELEE_ANGLE).intValue(), 1, 180) * 0.5 + 15.0, 180.0);
                  double minDot = Math.cos(Math.toRadians(halfConeDegrees));
                  Vec3 look = player.getLookAngle().normalize();
                  Vec3 eye = player.getEyePosition();
                  IntRef rejectedByGeometry = new IntRef();
                  List entities = SequencesKt.toList(
                     SequencesKt.filter(
                        SequencesKt.mapNotNull(
                           SequencesKt.take(SequencesKt.distinct(CollectionsKt.asSequence(this.uuidList)), 16), MeleeAttackMessage::handler$lambda$0
                        ),
                        MeleeAttackMessage::handler$lambda$1
                     )
                  );
                  if (rejectedByGeometry.element > 0) {
                     Companion.warnOnce(player, "rejected " + rejectedByGeometry.element + " out-of-cone/occluded target(s)");
                  }

                  if (!entities.isEmpty()) {
                     this.attack((Player)player, entities);
                     player.swing(InteractionHand.MAIN_HAND);
                  }
               }
            }
         }
      }
   }

   public final void attack(@NotNull Player attacker, @NotNull List<? extends Entity> targets) {
      Intrinsics.checkNotNullParameter(attacker, "attacker");
      Intrinsics.checkNotNullParameter(targets, "targets");
      int hurtCount = 0;
      Iterable $this$forEachIndexed$iv = targets;
      int $i$f$forEachIndexed = 0;
      int index$iv = 0;

      for (Object item$iv : $this$forEachIndexed$iv) {
         int var9 = index$iv++;
         if (var9 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         Entity target = (Entity)item$iv;
         int $i$a$-forEachIndexed-MeleeAttackMessage$attack$1 = 0;
         if (ForgeHooks.onPlayerAttackTarget(attacker, target) && target.isAttackable() && !target.skipAttackInteraction((Entity)attacker)) {
            double damage = attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) * Math.max((10.0 - var9) / 10.0, 0.1);
            if (!(damage <= 0.0)) {
               double knockback = attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
               attacker.level()
                  .playSound(
                     null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, attacker.getSoundSource(), 1.0F, 1.0F
                  );
               float currentHealth = (target instanceof LivingEntity ? (LivingEntity)target : null) != null
                  ? (target instanceof LivingEntity ? (LivingEntity)target : null).getHealth()
                  : 0.0F;
               boolean canHurt = target.hurt(attacker.damageSources().playerAttack(attacker), (float)damage);
               if (!canHurt) {
                  attacker.level()
                     .playSound(
                        null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, attacker.getSoundSource(), 1.0F, 1.0F
                     );
               } else {
                  hurtCount++;
                  Vec3 vec = attacker.getDeltaMovement();
                  if (attacker.isSprinting()) {
                     knockback++;
                  }

                  if (knockback > 0.0) {
                     if (target instanceof LivingEntity) {
                        ((LivingEntity)target)
                           .knockback(knockback * 0.5, Math.sin(attacker.getYRot() * Math.PI / 180.0), -Math.cos(attacker.getYRot() * Math.PI / 180.0));
                     } else {
                        target.push(
                           -Math.sin(attacker.getYRot() * Math.PI / 180.0) * knockback / 2.0,
                           0.1,
                           Math.cos(attacker.getYRot() * Math.PI / 180.0) * knockback / 2.0
                        );
                     }

                     attacker.setDeltaMovement(vec.multiply(0.6, 1.0, 0.6));
                     attacker.setSprinting(false);
                  }

                  if (target instanceof ServerPlayer && target.hurtMarked) {
                     MinecraftUtil.sendPacketTo((Player)target, new ClientboundSetEntityMotionPacket(target));
                     target.hurtMarked = false;
                     ((ServerPlayer)target).setDeltaMovement(vec);
                  }

                  if (var9 == 0) {
                     attacker.level()
                        .playSound(
                           null,
                           target,
                           (SoundEvent)ModSounds.MELEE_HIT.get(),
                           SoundSource.PLAYERS,
                           1.0F,
                           (float)((2 * Random.Default.nextDouble() - 1) * 0.1F + 1.0F)
                        );
                     attacker.crit(target);
                  }

                  attacker.setLastHurtMob(target);
                  if (target instanceof LivingEntity) {
                     EnchantmentHelper.doPostHurtEffects((LivingEntity)target, (Entity)attacker);
                  }

                  EnchantmentHelper.doPostDamageEffects((LivingEntity)attacker, target);
                  if (target instanceof LivingEntity) {
                     attacker.awardStat(Stats.DAMAGE_DEALT, MathKt.roundToInt((currentHealth - ((LivingEntity)target).getHealth()) * 10.0F));
                  }
               }

               if (hurtCount > 0) {
                  attacker.sweepAttack();
               }
            }
         }
      }
   }

   @NotNull
   public final List<UUID> component1() {
      return this.uuidList;
   }

   @NotNull
   public final MeleeAttackMessage copy(@NotNull List<UUID> uuidList) {
      Intrinsics.checkNotNullParameter(uuidList, "uuidList");
      return new MeleeAttackMessage(uuidList);
   }

   // $VF: synthetic method
   public static MeleeAttackMessage copy$default(MeleeAttackMessage var0, List var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.uuidList;
      }

      return var0.copy(var1);
   }

   @NotNull
   @Override
   public String toString() {
      return "MeleeAttackMessage(uuidList=" + this.uuidList + ")";
   }

   @Override
   public int hashCode() {
      return this.uuidList.hashCode();
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else {
         return !(other instanceof MeleeAttackMessage var2) ? false : Intrinsics.areEqual(this.uuidList, var2.uuidList);
      }
   }

   // $VF: synthetic method
   @JvmStatic
   public static final void write$Self$superbwarfare(MeleeAttackMessage self, CompositeEncoder output, SerialDescriptor serialDesc) {
      KSerializer[] var3 = $childSerializers;
      output.encodeSerializableElement(serialDesc, 0, (SerializationStrategy)var3[0], self.uuidList);
   }

   // $VF: synthetic method
   public MeleeAttackMessage(int seen0, List uuidList, SerializationConstructorMarker serializationConstructorMarker) {
      if (1 != (1 & seen0)) {
         PluginExceptionsKt.throwMissingFieldException(seen0, 1, MeleeAttackMessage.$serializer.INSTANCE.getDescriptor());
      }

      super();
      this.uuidList = uuidList;
   }

   private static final Entity handler$lambda$0(Level $level, UUID it) {
      Intrinsics.checkNotNullParameter(it, "it");
      Intrinsics.checkNotNull($level);
      return EntityFindUtil.findEntity($level, it.toString());
   }

   private static final boolean handler$lambda$1(
      ServerPlayer $player, Vec3 $eye, double $maxDistanceSqr, IntRef $rejectedByGeometry, Vec3 $look, double $minDot, Level $level, Entity target
   ) {
      Intrinsics.checkNotNullParameter($player, "$player");
      Intrinsics.checkNotNullParameter($rejectedByGeometry, "$rejectedByGeometry");
      Intrinsics.checkNotNullParameter(target, "target");
      if (target != $player && target.isAlive()) {
         if (target.getBoundingBox().distanceToSqr($eye) > $maxDistanceSqr) {
            int var13 = $rejectedByGeometry.element++;
            return false;
         } else {
            Vec3 aimPoint = target.getBoundingBox().getCenter();
            MeleeAttackMessage.Companion var10000 = Companion;
            Intrinsics.checkNotNull($eye);
            Intrinsics.checkNotNull($look);
            Intrinsics.checkNotNull(aimPoint);
            if (!var10000.withinMeleeCone$superbwarfare($eye, $look, aimPoint, $minDot)) {
               int var14 = $rejectedByGeometry.element++;
               return false;
            } else {
               BlockHitResult clip = $level.clip(new ClipContext($eye, aimPoint, Block.COLLIDER, Fluid.NONE, (Entity)$player));
               if (clip.getType() == Type.BLOCK && clip.getLocation().distanceToSqr($eye) + 0.25 < aimPoint.distanceToSqr($eye)) {
                  int var12 = $rejectedByGeometry.element++;
                  return false;
               } else {
                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   static {
      KSerializer[] var0 = new KSerializer[]{new ArrayListSerializer(UUIDSerializer.INSTANCE)};
      $childSerializers = var0;
   }

   /** @deprecated */
   // $VF: synthetic class
   @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
      public class $serializer implements GeneratedSerializer<MeleeAttackMessage> {
      @NotNull
      public static final MeleeAttackMessage.$serializer INSTANCE = new MeleeAttackMessage.$serializer();
      @NotNull
      private static final SerialDescriptor descriptor;

      private $serializer() {
      }

      public final void serialize(@NotNull Encoder encoder, @NotNull MeleeAttackMessage value) {
         Intrinsics.checkNotNullParameter(encoder, "encoder");
         Intrinsics.checkNotNullParameter(value, "value");
         SerialDescriptor var3 = descriptor;
         CompositeEncoder var4 = encoder.beginStructure(var3);
         MeleeAttackMessage.write$Self$superbwarfare(value, var4, var3);
         var4.endStructure(var3);
      }

      @NotNull
      public final MeleeAttackMessage deserialize(@NotNull Decoder decoder) {
         Intrinsics.checkNotNullParameter(decoder, "decoder");
         SerialDescriptor var2 = descriptor;
         boolean var3 = true;
         byte var5 = 0;
         List var6 = null;
         CompositeDecoder var7 = decoder.beginStructure(var2);
         KSerializer[] var8 = MeleeAttackMessage.$childSerializers;
         if (var7.decodeSequentially()) {
            var6 = (List)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)var8[0], var6);
            var5 |= 1;
         } else {
            while (var3) {
               int var4 = var7.decodeElementIndex(var2);
               switch (var4) {
                  case -1:
                     var3 = false;
                     break;
                  case 0:
                     var6 = (List)var7.decodeSerializableElement(var2, 0, (DeserializationStrategy)var8[0], var6);
                     var5 |= 1;
                     break;
                  default:
                     throw new UnknownFieldException(var4);
               }
            }
         }

         var7.endStructure(var2);
         return new MeleeAttackMessage(var5, var6, null);
      }

      @NotNull
      public final SerialDescriptor getDescriptor() {
         return descriptor;
      }

      @NotNull
      public final KSerializer<?>[] childSerializers() {
         KSerializer[] var1 = MeleeAttackMessage.$childSerializers;
         return new KSerializer[]{var1[0]};
      }

      @NotNull
      public KSerializer<?>[] typeParametersSerializers() {
         return DefaultImpls.typeParametersSerializers(this);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public void serialize(Encoder encoder, Object value) {
         this.serialize(encoder, (MeleeAttackMessage)value);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Object deserialize(Decoder decoder) {
         return this.deserialize(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor var0 = new PluginGeneratedSerialDescriptor(
            "com.atsuishio.superbwarfare.network.message.send.MeleeAttackMessage", INSTANCE, 1
         );
         var0.addElement("uuidList", false);
         descriptor = (SerialDescriptor)var0;
      }
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final MeleeAttackMessage.Companion.CooldownTracker getCooldownTracker$superbwarfare() {
         return MeleeAttackMessage.cooldownTracker;
      }

      public final boolean withinMeleeCone$superbwarfare(@NotNull Vec3 eye, @NotNull Vec3 normalizedLook, @NotNull Vec3 targetCenter, double minDot) {
         Intrinsics.checkNotNullParameter(eye, "eye");
         Intrinsics.checkNotNullParameter(normalizedLook, "normalizedLook");
         Intrinsics.checkNotNullParameter(targetCenter, "targetCenter");
         Vec3 delta = targetCenter.subtract(eye);
         double distSqr = delta.lengthSqr();
         return distSqr <= 1.5625 ? true : delta.scale(1.0 / Math.sqrt(distSqr)).dot(normalizedLook) >= minDot;
      }

      private final void warnOnce(ServerPlayer player, String reason) {
         long now = System.nanoTime();
         Long var10000 = MeleeAttackMessage.lastWarnNanos.get(player.getUUID());
         long prev = var10000 != null ? var10000 : 0L;
         if (now - prev >= 10000000000L) {
            Long var7 = now;
            MeleeAttackMessage.lastWarnNanos.put(player.getUUID(), var7);
            MeleeAttackMessage.LOGGER.warn("[SBW Security] MeleeAttackMessage from player={}: {}", player.getGameProfile().getName(), reason);
         }
      }

      @NotNull
      public final KSerializer<MeleeAttackMessage> serializer() {
         return (KSerializer<MeleeAttackMessage>)MeleeAttackMessage.$serializer.INSTANCE;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class CooldownTracker {
         @NotNull
         private final ConcurrentHashMap<UUID, Long> lastSwingTick = new ConcurrentHashMap<>();

         public final boolean tryAttack(@NotNull UUID playerId, long gameTime, int durationTicks) {
            Intrinsics.checkNotNullParameter(playerId, "playerId");
            long minInterval = RangesKt.coerceAtLeast(durationTicks - 1, 1);
            Long prev = this.lastSwingTick.get(playerId);
            if (prev != null && gameTime >= prev && gameTime - prev < minInterval) {
               return false;
            } else {
               if (this.lastSwingTick.size() > 4096) {
                  this.lastSwingTick.clear();
               }

               Long var8 = gameTime;
               this.lastSwingTick.put(playerId, var8);
               return true;
            }
         }

         public final void clear() {
            this.lastSwingTick.clear();
         }
      }
   }
}
