package com.atsuishio.superbwarfare.mobeffect;

import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.network.message.receive.ClientIndicatorMessage;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent.Added;
import net.minecraftforge.event.entity.living.MobEffectEvent.Expired;
import net.minecraftforge.event.entity.living.MobEffectEvent.Remove;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(bus = Bus.FORGE)
public final class BurnMobEffect extends MobEffect {
   @NotNull
   public static final BurnMobEffect INSTANCE = new BurnMobEffect();
   @NotNull
   public static final String TAG_ATTACKER = "BurnAttacker";

   private BurnMobEffect() {
      super(MobEffectCategory.HARMFUL, -12708330);
   }

   public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Entity attacker = !entity.getPersistentData().contains("BurnAttacker")
         ? null
         : entity.level().getEntity(entity.getPersistentData().getInt("BurnAttacker"));
      Entity var10000 = (Entity)entity;
      RegistryAccess var10001 = entity.level().registryAccess();
      Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
      DamageHandlerKt.forceHurt(var10000, ModDamageTypes.causeBurnDamage(var10001, attacker), 0.6F + 0.3F * amplifier);
      entity.invulnerableTime = 0;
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
      if (instance.getEffect().equals(ModMobEffects.BURN.get())) {
         DamageHandlerKt.forceHurt(
            (Entity)living,
            new DamageSource(
               (Holder)living.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.IN_FIRE), event.getEffectSource()
            ),
            0.6F + 0.3F * instance.getAmplifier()
         );
         living.invulnerableTime = 0;
         Entity source = event.getEffectSource();
         if (source instanceof LivingEntity) {
            living.getPersistentData().putInt("BurnAttacker", ((LivingEntity)source).getId());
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
         if (instance.getEffect().equals(ModMobEffects.BURN.get())) {
            living.getPersistentData().remove("BurnAttacker");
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
         if (instance.getEffect().equals(ModMobEffects.BURN.get())) {
            living.getPersistentData().remove("BurnAttacker");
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
      if (living.hasEffect((MobEffect)ModMobEffects.BURN.get())) {
         living.setRemainingFireTicks(2);
      }

      if (living.isInWater()) {
         living.removeEffect((MobEffect)ModMobEffects.BURN.get());
      }
   }
}
