package com.atsuishio.superbwarfare.item.weapon;

import com.atsuishio.superbwarfare.config.server.MiscConfig;
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity;
import com.atsuishio.superbwarfare.entity.living.TargetEntity;
import com.atsuishio.superbwarfare.entity.mixin.BeastEntityKiller;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModRarities;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.network.message.receive.LivingGunKillMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.atsuishio.superbwarfare.tools.TraceTool;
import java.util.List;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BeastItem extends SwordItem {
   @NotNull
   public static final BeastItem.Companion Companion = new BeastItem.Companion(null);

   public BeastItem() {
      super((Tier)Tiers.NETHERITE, 0, 0.0F, new Properties().stacksTo(1).rarity(ModRarities.LEGENDARY).setNoRepair().durability(114514));
   }

   public boolean isDamageable(@Nullable ItemStack stack) {
      return false;
   }

   public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(target, "target");
      Intrinsics.checkNotNullParameter(attacker, "attacker");
      Companion.beastKill((Entity)attacker, (Entity)target);
      return true;
   }

   @NotNull
   public AABB getSweepHitBox(@NotNull ItemStack stack, @NotNull Player player, @NotNull Entity target) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(target, "target");
      AABB var10000 = super.getSweepHitBox(stack, player, target).inflate(3.0);
      Intrinsics.checkNotNullExpressionValue(var10000, "inflate(...)");
      return var10000;
   }

   public boolean canBeHurtBy(@NotNull DamageSource source) {
      Intrinsics.checkNotNullParameter(source, "source");
      return false;
   }

   public boolean isEnchantable(@NotNull ItemStack stack) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      return false;
   }

   public boolean onEntitySwing(@Nullable ItemStack stack, @NotNull LivingEntity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Entity target = TraceTool.findMeleeEntity((Entity)entity, 51.4);
      if (target != null) {
         Companion.beastKill((Entity)entity, target);
      }

      return super.onEntitySwing(stack, entity);
   }

   public boolean onLeftClickEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(player, "player");
      Intrinsics.checkNotNullParameter(entity, "entity");
      Companion.beastKill((Entity)player, entity);
      return super.onLeftClickEntity(stack, player, entity);
   }

   public boolean canDisableShield(@NotNull ItemStack stack, @NotNull ItemStack shield, @NotNull LivingEntity entity, @NotNull LivingEntity attacker) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(shield, "shield");
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(attacker, "attacker");
      return true;
   }

   public void appendHoverText(@NotNull ItemStack pStack, @Nullable Level pLevel, @NotNull List<Component> pTooltipComponents, @NotNull TooltipFlag pIsAdvanced) {
      Intrinsics.checkNotNullParameter(pStack, "pStack");
      Intrinsics.checkNotNullParameter(pTooltipComponents, "pTooltipComponents");
      Intrinsics.checkNotNullParameter(pIsAdvanced, "pIsAdvanced");
      MutableComponent var10001 = Component.translatable("des.superbwarfare.beast").withStyle(Style.EMPTY.withColor(10840149));
      Intrinsics.checkNotNullExpressionValue(var10001, "withStyle(...)");
      pTooltipComponents.add(var10001);
   }

   @JvmStatic
   public static final void beastKill(@Nullable Entity attacker, @NotNull Entity target) {
      Companion.beastKill(attacker, target);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      public final void beastKill(@Nullable Entity attacker, @NotNull Entity target) {
         Intrinsics.checkNotNullParameter(target, "target");
         Level level = target.level();
         if (!level.isClientSide) {
            if (target instanceof TargetEntity var22) {
               RegistryAccess var23 = level.registryAccess();
               Intrinsics.checkNotNullExpressionValue(var23, "registryAccess(...)");
               var22.hurt(ModDamageTypes.causeBeastDamage(var23, attacker, attacker), 114514.0F);
            } else if (target instanceof DPSGeneratorEntity var21) {
               RegistryAccess var10001 = level.registryAccess();
               Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
               var21.hurt(ModDamageTypes.causeBeastDamage(var10001, attacker, attacker), 114514.0F);
               ((DPSGeneratorEntity)target).beastCharge();
            } else {
               if (attacker instanceof ServerPlayer) {
                  MinecraftUtil.sendPacket((Player)attacker, new ClientIndicatorMessage(0, 5));
                  Holder holder = Holder.direct(ModSounds.INDICATION.get());
                  MinecraftUtil.sendPacketTo(
                     (Player)attacker,
                     new ClientboundSoundPacket(
                        holder,
                        SoundSource.PLAYERS,
                        ((ServerPlayer)attacker).getX(),
                        ((ServerPlayer)attacker).getY(),
                        ((ServerPlayer)attacker).getZ(),
                        1.0F,
                        1.0F,
                        ((ServerPlayer)attacker).level().random.nextLong()
                     )
                  );
                  AABB box = target.getBoundingBox();
                  Level var10000 = ((ServerPlayer)attacker).level();
                  Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type net.minecraft.server.level.ServerLevel");
                  ((ServerLevel)var10000)
                     .sendParticles(
                        (ParticleOptions)ParticleTypes.DAMAGE_INDICATOR,
                        target.getX(),
                        target.getY() + 0.5,
                        target.getZ(),
                        1000,
                        box.getXsize() / 2.5,
                        box.getYsize() / 3,
                        box.getZsize() / 2.5,
                        0.0
                     );
                  if ((Boolean)MiscConfig.SEND_KILL_FEEDBACK.get()) {
                     MinecraftUtil.sendPacketToAll(new LivingGunKillMessage(((ServerPlayer)attacker).getId(), target.getId(), false, ModDamageTypes.BEAST));
                  }
               }

               if (target instanceof ServerPlayer) {
                  ((ServerPlayer)target).setHealth(0.0F);
                  List var19 = level.players();
                  Intrinsics.checkNotNullExpressionValue(var19, "players(...)");
                  Iterable $this$forEach$iv = var19;
                  int $i$f$forEach = 0;

                  for (Object element$iv : $this$forEach$iv) {
                     Player it = (Player)element$iv;
                     int $i$a$-forEach-BeastItem$Companion$beastKill$1 = 0;
                     Object[] var10 = new Object[]{((ServerPlayer)target).getDisplayName(), attacker != null ? attacker.getDisplayName() : ""};
                     it.sendSystemMessage((Component)Component.translatable("death.attack.beast_gun", var10));
                  }
               } else {
                  if (target instanceof LivingEntity) {
                     BeastEntityKiller.Companion.getInstance((LivingEntity)target).sbw$kill();
                     ((LivingEntity)target).setHealth(0.0F);
                  }

                  level.broadcastEntityEvent(target, (byte)60);
                  target.removalReason = RemovalReason.KILLED;
                  List var20 = target.getPassengers();
                  Intrinsics.checkNotNullExpressionValue(var20, "getPassengers(...)");
                  Iterable $this$forEach$iv = var20;
                  int $i$f$forEach = 0;

                  for (Object element$iv : $this$forEach$iv) {
                     Entity it = (Entity)element$iv;
                     int $i$a$-forEach-BeastItem$Companion$beastKill$2 = 0;
                     it.stopRiding();
                  }

                  target.stopRiding();
                  target.levelCallback.onRemove(RemovalReason.KILLED);
                  target.invalidateCaps();
                  target.gameEvent(GameEvent.ENTITY_DIE);
               }

               level.playSound(
                  target,
                  new BlockPos((int)target.getX(), (int)target.getY(), (int)target.getZ()),
                  (SoundEvent)ModSounds.OUCH.get(),
                  SoundSource.PLAYERS,
                  2.0F,
                  1.0F
               );
            }
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
