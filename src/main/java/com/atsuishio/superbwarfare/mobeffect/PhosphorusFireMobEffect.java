package com.atsuishio.superbwarfare.mobeffect;

import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModMobEffects;
import com.atsuishio.superbwarfare.network.message.receive.ClientPhosphorusFireMessage;
import com.atsuishio.superbwarfare.tools.DamageHandlerKt;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent.Added;
import net.minecraftforge.event.entity.living.MobEffectEvent.Expired;
import net.minecraftforge.event.entity.living.MobEffectEvent.Remove;
import net.minecraftforge.event.entity.player.PlayerEvent.StartTracking;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(bus = Bus.FORGE)
public final class PhosphorusFireMobEffect extends MobEffect {
   @NotNull
   public static final PhosphorusFireMobEffect INSTANCE = new PhosphorusFireMobEffect();
   @NotNull
   public static final String TAG_PHOSPHORUS_FIRE_COUNT = "SbwPhosphorusFireCount";
   @NotNull
   public static final String TAG_PHOSPHORUS_FIRE_ATTACKER = "SbwPhosphorusFireAttacker";

   private PhosphorusFireMobEffect() {
      super(MobEffectCategory.HARMFUL, 11649522);
   }

   public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      Entity attacker = !entity.getPersistentData().contains("SbwPhosphorusFireAttacker")
         ? null
         : entity.level().getEntity(entity.getPersistentData().getInt("SbwPhosphorusFireAttacker"));
      int fireCount = entity.getPersistentData().getInt("SbwPhosphorusFireCount");
      int fireLevel = fireCount / 4;
      float damage = 1.0F + 0.5F * amplifier + RangesKt.coerceAtMost((amplifier + 1) * 5.0F, fireLevel * (amplifier * 0.6F + 1.2F));
      if (entity.isInWater()) {
         damage /= 1.5F;
      }

      if (entity.hasEffect(MobEffects.FIRE_RESISTANCE)) {
         damage /= 2.0F;
      }

      int fireResLevel = EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_PROTECTION, entity);
      damage /= 1 + fireResLevel * 0.1F;
      Entity var10000 = (Entity)entity;
      RegistryAccess var10001 = entity.level().registryAccess();
      Intrinsics.checkNotNullExpressionValue(var10001, "registryAccess(...)");
      DamageHandlerKt.forceHurt(var10000, ModDamageTypes.causePhosphorusFireDamage(var10001, null, attacker), damage);
      entity.invulnerableTime = 0;
      entity.getPersistentData().putInt("SbwPhosphorusFireCount", fireCount + 1);
   }

   public boolean isDurationEffectTick(int pDuration, int pAmplifier) {
      return pDuration % 10 == 0;
   }

   @NotNull
   public List<ItemStack> getCurativeItems() {
      return CollectionsKt.emptyList();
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
      if (instance.getEffect().equals(ModMobEffects.PHOSPHORUS_FIRE.get())) {
         Entity source = event.getEffectSource();
         if (source instanceof LivingEntity) {
            living.getPersistentData().putInt("SbwPhosphorusFireAttacker", ((LivingEntity)source).getId());
         }

         Intrinsics.checkNotNull(living);
         MinecraftUtil.sendPacketToTrackingThis((Entity)living, new ClientPhosphorusFireMessage(living.getId(), true));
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
         if (instance.getEffect().equals(ModMobEffects.PHOSPHORUS_FIRE.get())) {
            living.getPersistentData().remove("SbwPhosphorusFireAttacker");
            living.getPersistentData().remove("SbwPhosphorusFireCount");
            Intrinsics.checkNotNull(living);
            MinecraftUtil.sendPacketToTrackingThis((Entity)living, new ClientPhosphorusFireMessage(living.getId(), false));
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
         if (instance.getEffect().equals(ModMobEffects.PHOSPHORUS_FIRE.get())) {
            living.getPersistentData().remove("SbwPhosphorusFireAttacker");
            living.getPersistentData().remove("SbwPhosphorusFireCount");
            Intrinsics.checkNotNull(living);
            MinecraftUtil.sendPacketToTrackingThis((Entity)living, new ClientPhosphorusFireMessage(living.getId(), false));
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onStartTracking_4(@NotNull StartTracking event) {
      INSTANCE.onStartTracking(event);
   }

   public final void onStartTracking(@NotNull StartTracking event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Entity target = event.getTarget();
      if (target instanceof LivingEntity && ((LivingEntity)target).hasEffect((MobEffect)ModMobEffects.PHOSPHORUS_FIRE.get())) {
         Player var10000 = event.getEntity();
         Intrinsics.checkNotNullExpressionValue(var10000, "getEntity(...)");
         MinecraftUtil.sendPacketToTrackingThis((Entity)var10000, new ClientPhosphorusFireMessage(((LivingEntity)target).getId(), true));
      }
   }

   @SubscribeEvent
   public static void __sub_onLivingTick_5(@NotNull LivingTickEvent event) {
      INSTANCE.onLivingTick(event);
   }

   public final void onLivingTick(@NotNull LivingTickEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      LivingEntity living = event.getEntity();
      if (!living.level().isClientSide && living.hasEffect((MobEffect)ModMobEffects.PHOSPHORUS_FIRE.get()) && living.level().getGameTime() % 1000 == 0L) {
         LivingEntity var10000 = event.getEntity();
         Intrinsics.checkNotNullExpressionValue(var10000, "getEntity(...)");
         MinecraftUtil.sendPacketToTrackingThis((Entity)var10000, new ClientPhosphorusFireMessage(living.getId(), true));
      }
   }
}
