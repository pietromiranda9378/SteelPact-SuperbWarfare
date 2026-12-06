package com.atsuishio.superbwarfare.perk.damage;

import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.gun.DefaultGunData;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.FormatTool;
import com.atsuishio.superbwarfare.tools.SoundToolKt;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber
public final class BattleOfWits extends Perk {
   @NotNull
   public static final BattleOfWits INSTANCE = new BattleOfWits();

   private BattleOfWits() {
      super("battle_of_wits", Perk.Type.DAMAGE);
   }

   @Override
   public void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      super.modifyProperty(modifier);
      CompoundTag var10000 = ((GunData)modifier.getData()).perk.getTag(this);
      if (var10000 != null) {
         CompoundTag tag = var10000;
         float rate = tag.getFloat("DamageRate");
         if (rate > 0.0F) {

            modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * (1 + rate));
         }
      }
   }

   @Override
   public void onHit(@NotNull LivingEntity attacker, @NotNull GunData data, @NotNull PerkInstance instance, @NotNull Entity target) {
      Intrinsics.checkNotNullParameter(attacker, "attacker");
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      Intrinsics.checkNotNullParameter(target, "target");
      CompoundTag var10000 = data.perk.getTag(this);
      if (var10000 != null) {
         CompoundTag tag = var10000;
         tag.remove("DamageRate");
         super.onHit(attacker, data, instance, target);
      }
   }

   @Override
   public void tick(@NotNull GunData data, @NotNull PerkInstance instance, @Nullable Entity entity) {
      Intrinsics.checkNotNullParameter(data, "data");
      Intrinsics.checkNotNullParameter(instance, "instance");
      super.tick(data, instance, entity);
      CompoundTag var10000 = data.perk.getTag(this);
      if (var10000 != null) {
         CompoundTag tag = var10000;
         if (!tag.contains("DamageRate")) {
            data.perk.reduceCooldown(this, "Cooldown");
            if (entity instanceof ServerPlayer && tag.getInt("Cooldown") == 1) {
               ((ServerPlayer)entity)
                  .displayClientMessage((Component)Component.translatable("tips.superbwarfare.battle_of_wits.cooldown").withStyle(ChatFormatting.YELLOW), true);
               ServerPlayer var5 = (ServerPlayer)entity;
               SoundEvent var10001 = SoundEvents.ARROW_HIT_PLAYER;
               Intrinsics.checkNotNullExpressionValue(SoundEvents.ARROW_HIT_PLAYER, "ARROW_HIT_PLAYER");
               SoundToolKt.playLocalSound$default(var5, var10001, null, 0.0F, 0.0F, 14, null);
            }
         }
      }
   }

   @SubscribeEvent
   public static void __sub_onChatEvent_1(@NotNull ServerChatEvent event) {
      INSTANCE.onChatEvent(event);
   }

   public final void onChatEvent(@NotNull ServerChatEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      ServerPlayer player = event.getPlayer();
      ItemStack stack = player.getMainHandItem();
      if (stack.getItem() instanceof GunItem) {
         String text = event.getRawText();
         Intrinsics.checkNotNull(text);
         if (text.length() != 0) {
            GunData.Companion var10000 = GunData.Companion;
            Intrinsics.checkNotNull(stack);
            GunData data = GunData.Companion.from$default(var10000, stack, null, 2, null);
            short level = data.perk.getLevel(this);
            if (level > 0) {
               CompoundTag var14 = data.perk.getTag(this);
               if (var14 != null) {
                  CompoundTag tag = var14;
                  if (tag.getInt("Cooldown") <= 0) {
                     String sub = StringsKt.take(text, 20 + level * 4);
                     Pair var9 = TuplesKt.to(StringsKt.toSet(sub).size(), sub.length());
                     int count = ((Number)var9.component1()).intValue();
                     int length = ((Number)var9.component2()).intValue();
                     float rate = (count * 8.5F + length * 7.5F) / 100.0F;
                     tag.putFloat("DamageRate", rate);
                     tag.putInt("Cooldown", 100);
                     Object[] var13 = new Object[]{FormatTool.format1DZ(rate * 100.0) + "%"};
                     player.displayClientMessage(
                        (Component)Component.translatable("tips.superbwarfare.battle_of_wits.active", var13).withStyle(ChatFormatting.LIGHT_PURPLE), false
                     );
                  }
               }
            }
         }
      }
   }
}
