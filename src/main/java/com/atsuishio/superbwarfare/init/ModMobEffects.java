package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.mobeffect.BurnMobEffect;
import com.atsuishio.superbwarfare.mobeffect.PhosphorusFireMobEffect;
import com.atsuishio.superbwarfare.mobeffect.ShockMobEffect;
import com.atsuishio.superbwarfare.mobeffect.StrikeProtectionMobEffect;
import com.atsuishio.superbwarfare.mobeffect.TraumaMobEffect;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public final class ModMobEffects {
   @NotNull
   public static final ModMobEffects INSTANCE = new ModMobEffects();
   @NotNull
   private static final DeferredRegister<MobEffect> REGISTRY;
   @JvmField
   @NotNull
   public static final RegistryObject<MobEffect> SHOCK = INSTANCE.register("shock", ShockMobEffect.INSTANCE);
   @JvmField
   @NotNull
   public static final RegistryObject<MobEffect> BURN = INSTANCE.register("burn", BurnMobEffect.INSTANCE);
   @JvmField
   @NotNull
   public static final RegistryObject<MobEffect> STRIKE_PROTECTION = INSTANCE.register("strike_protection", StrikeProtectionMobEffect.INSTANCE);
   @JvmField
   @NotNull
   public static final RegistryObject<MobEffect> TRAUMA = INSTANCE.register("trauma", TraumaMobEffect.INSTANCE);
   @JvmField
   @NotNull
   public static final RegistryObject<MobEffect> PHOSPHORUS_FIRE = INSTANCE.register("phosphorus_fire", PhosphorusFireMobEffect.INSTANCE);

   private ModMobEffects() {
   }

   @NotNull
   public final DeferredRegister<MobEffect> getREGISTRY() {
      return REGISTRY;
   }

   @NotNull
   public final <T extends MobEffect> RegistryObject<MobEffect> register(@NotNull String name, @NotNull T effect) {
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(effect, "effect");
      RegistryObject var10000 = REGISTRY.register(name, () -> ModMobEffects.register$lambda$0(effect));
      Intrinsics.checkNotNullExpressionValue(var10000, "register(...)");
      return var10000;
   }

   private static final MobEffect register$lambda$0(MobEffect $effect) {
      Intrinsics.checkNotNullParameter($effect, "$effect");
      return $effect;
   }

   static {
      DeferredRegister var10000 = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, "superbwarfare");
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      REGISTRY = var10000;
   }
}
