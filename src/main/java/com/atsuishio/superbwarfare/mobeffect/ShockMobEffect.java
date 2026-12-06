package com.atsuishio.superbwarfare.mobeffect;

import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent.Added;
import net.minecraftforge.event.entity.living.MobEffectEvent.Expired;
import net.minecraftforge.event.entity.living.MobEffectEvent.Remove;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(bus = Bus.FORGE)
public final class ShockMobEffect extends MobEffect {
   @NotNull
   public static final ShockMobEffect INSTANCE = new ShockMobEffect();
   @NotNull
   public static final String TAG_ATTACKER = "TargetShockAttacker";

   private ShockMobEffect() {
      super(MobEffectCategory.HARMFUL, -256);
   }

   public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Entity attacker = !entity.getPersistentData().contains("TargetShockAttacker")
         ? null
         : entity.level().getEntity(entity.getPersistentData().getInt("TargetShockAttacker"));
      Entity var10000 = (Entity)entity;
      RegistryAccess var10001 = entity.level().registryAccess();
      Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
      DamageHandlerKt.forceHurt(var10000, ModDamageTypes.causeShockDamage(var10001, attacker), 2 + 1.25F * amplifier);
      entity.level().playSound(null, entity.getOnPos(), (SoundEvent)ModSounds.ELECTRIC.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      if (attacker != null) {
         Level var6 = attacker.level();
         if (var6 != null) {
            Level level = var6;
            ServerPlayer var7 = attacker instanceof ServerPlayer ? (ServerPlayer)attacker : null;
            if ((attacker instanceof ServerPlayer ? (ServerPlayer)attacker : null) == null) {
               return;
            }

            ServerPlayer player = var7;
            if (level instanceof ServerLevel) {
               ((ServerLevel)level).playSound(null, player.blockPosition(), (SoundEvent)ModSounds.INDICATION.get(), SoundSource.VOICE, 1.0F, 1.0F);
               MinecraftUtil.sendPacket((Player)player, new ClientIndicatorMessage(0, 5));
            }

            return;
         }
      }
   }

   public boolean isDurationEffectTick(int pDuration, int pAmplifier) {
      return pDuration % 20 == 0;
   }

   @SubscribeEvent
   public static void __sub_onEffectAdded_1(@NotNull Added event) {
      INSTANCE.onEffectAdded(event);
   }

   public final void onEffectAdded(@NotNull Added event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity living = event.getEntity();
      MobEffectInstance var10000 = event.getEffectInstance();
      Intrinsics.checkNotNullExpressionValue(var10000, "getEffectInstance(...)");
      MobEffectInstance instance = var10000;
      if (instance.getEffect().equals(ModMobEffects.SHOCK.get())) {
         if (living instanceof Player) {
            if (!((Player)living).level().isClientSide()) {
               ((Player)living)
                  .level()
                  .playSound(
                     null,
                     BlockPos.containing(((Player)living).getX(), ((Player)living).getY(), ((Player)living).getZ()),
                     (SoundEvent)ModSounds.SHOCK.get(),
                     SoundSource.HOSTILE,
                     1.0F,
                     1.0F
                  );
            } else {
               ((Player)living)
                  .level()
                  .playLocalSound(
                     ((Player)living).getX(),
                     ((Player)living).getY(),
                     ((Player)living).getZ(),
                     (SoundEvent)ModSounds.SHOCK.get(),
                     SoundSource.HOSTILE,
                     1.0F,
                     1.0F,
                     false
                  );
            }
         }

         Entity var5 = (Entity)living;
         RegistryAccess var10001 = living.level().registryAccess();
         Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
         DamageHandlerKt.forceHurt(var5, ModDamageTypes.causeShockDamage(var10001, event.getEffectSource()), 2 + 1.25F * instance.getAmplifier());
         Entity source = event.getEffectSource();
         if (source instanceof LivingEntity) {
            living.getPersistentData().putInt("TargetShockAttacker", ((LivingEntity)source).getId());
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onEffectExpired_2(@NotNull Expired event) {
      INSTANCE.onEffectExpired(event);
   }

   public final void onEffectExpired(@NotNull Expired event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity living = event.getEntity();
      MobEffectInstance var10000 = event.getEffectInstance();
      if (var10000 != null) {
         MobEffectInstance instance = var10000;
         if (instance.getEffect().equals(ModMobEffects.SHOCK.get())) {
            living.getPersistentData().remove("TargetShockAttacker");
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onEffectRemoved_3(@NotNull Remove event) {
      INSTANCE.onEffectRemoved(event);
   }

   public final void onEffectRemoved(@NotNull Remove event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity living = event.getEntity();
      MobEffectInstance var10000 = event.getEffectInstance();
      if (var10000 != null) {
         MobEffectInstance instance = var10000;
         if (instance.getEffect().equals(ModMobEffects.SHOCK.get())) {
            living.getPersistentData().remove("TargetShockAttacker");
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onLivingTick_4(@NotNull LivingTickEvent event) {
      INSTANCE.onLivingTick(event);
   }

   public final void onLivingTick(@NotNull LivingTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity living = event.getEntity();
      if (living.hasEffect((MobEffect)ModMobEffects.SHOCK.get())) {
         living.setXRot((float)Mth.nextDouble(RandomSource.create(), -23.0, -36.0));
         living.xRotO = living.getXRot();
      }
   }

   @SubscribeEvent
   public static void __sub_onEntityAttacked_5(@NotNull LivingAttackEvent event) {
      INSTANCE.onEntityAttacked(event);
   }

   public final void onEntityAttacked(@NotNull LivingAttackEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      if (event.getEntity() != null) {
         DamageSource source = event.getSource();
         Entity var10000 = source.getDirectEntity();
         if (var10000 != null) {
            Entity entity = var10000;
            if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect((MobEffect)ModMobEffects.SHOCK.get())) {
               event.setCanceled(true);
            }
         }
      }
   }

   static {
      INSTANCE.addAttributeModifier(Attributes.MOVEMENT_SPEED, "7107DE5E-7CE8-4030-940E-514C1F160890", -10.0, Operation.ADDITION);
   }
}
