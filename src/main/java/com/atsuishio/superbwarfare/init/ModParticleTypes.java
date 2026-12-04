package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.client.particle.BulletDecalOption;
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareOption;
import com.atsuishio.superbwarfare.client.particle.CustomCloudOption;
import com.atsuishio.superbwarfare.client.particle.CustomSmokeOption;
import com.atsuishio.superbwarfare.client.particle.ImpactDebrisOption;
import com.mojang.serialization.Codec;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleOptions.Deserializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

public final class ModParticleTypes {
   @NotNull
   public static final ModParticleTypes INSTANCE = new ModParticleTypes();
   @NotNull
   private static final DeferredRegister<ParticleType<?>> REGISTRY;
   @JvmField
   @NotNull
   public static final RegistryObject<SimpleParticleType> FIRE_STAR = registerSimpleParticle$default(INSTANCE, "fire_star", false, 2, null);
   @JvmField
   @NotNull
   public static final RegistryObject<SimpleParticleType> WHITE_STAR = registerSimpleParticle$default(INSTANCE, "white_star", false, 2, null);
   @JvmField
   @NotNull
   public static final RegistryObject<SimpleParticleType> CHAFF_BURST = registerSimpleParticle$default(INSTANCE, "chaff_burst", false, 2, null);
   @JvmField
   @NotNull
   public static final RegistryObject<SimpleParticleType> RISING_SMOKE = registerSimpleParticle$default(INSTANCE, "rising_smoke", false, 2, null);
   @JvmField
   @NotNull
   public static final RegistryObject<SimpleParticleType> BLAST_FIREBALL = registerSimpleParticle$default(INSTANCE, "blast_fireball", false, 2, null);
   @JvmField
   @NotNull
   public static final RegistryObject<SimpleParticleType> BLAST_SOOT = registerSimpleParticle$default(INSTANCE, "blast_soot", false, 2, null);
   @JvmField
   @NotNull
   public static final RegistryObject<SimpleParticleType> BLAST_SHOCKWAVE = registerSimpleParticle$default(INSTANCE, "blast_shockwave", false, 2, null);
   @JvmField
   @NotNull
   public static final RegistryObject<ParticleType<BulletDecalOption>> BULLET_DECAL;
   @JvmField
   @NotNull
   public static final RegistryObject<ParticleType<CustomSmokeOption>> CUSTOM_SMOKE;
   @JvmField
   @NotNull
   public static final RegistryObject<ParticleType<CannonMuzzleFlareOption>> CANNON_MUZZLE_FLARE;
   @JvmField
   @NotNull
   public static final RegistryObject<ParticleType<ImpactDebrisOption>> IMPACT_DEBRIS;
   @JvmField
   @NotNull
   public static final RegistryObject<ParticleType<CustomCloudOption>> CUSTOM_CLOUD;

   private ModParticleTypes() {
   }

   @NotNull
   public final DeferredRegister<ParticleType<?>> getREGISTRY() {
      return REGISTRY;
   }

   @NotNull
   public final <T extends ParticleOptions> ParticleType<T> createOptions(
      @NotNull final Codec<T> codec, boolean pOverrideLimiter, @NotNull Deserializer<T> deserializer
   ) {
      Intrinsics.checkNotNullParameter(codec, "codec");
      Intrinsics.checkNotNullParameter(deserializer, "deserializer");
      return new ParticleType<T>(pOverrideLimiter, deserializer) {
         public Codec<T> codec() {
            return codec;
         }
      };
   }

   @NotNull
   public final RegistryObject<SimpleParticleType> registerSimpleParticle(@NotNull String name, boolean limit) {
      Intrinsics.checkNotNullParameter(name, "name");
      RegistryObject var10000 = REGISTRY.register(name, () -> ModParticleTypes.registerSimpleParticle$lambda$5(limit));
      Intrinsics.checkNotNullExpressionValue(var10000, "register(...)");
      return var10000;
   }

   // $VF: synthetic method
   public static RegistryObject registerSimpleParticle$default(ModParticleTypes var0, String var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = true;
      }

      return var0.registerSimpleParticle(var1, var2);
   }

   private static final ParticleType BULLET_DECAL$lambda$0() {
      return INSTANCE.createOptions(BulletDecalOption.Companion.getCODEC(), true, BulletDecalOption.Companion.getDESERIALIZER());
   }

   private static final ParticleType CUSTOM_SMOKE$lambda$1() {
      return INSTANCE.createOptions(CustomSmokeOption.Companion.getCODEC(), true, CustomSmokeOption.Companion.getDESERIALIZER());
   }

   private static final ParticleType CANNON_MUZZLE_FLARE$lambda$2() {
      return INSTANCE.createOptions(CannonMuzzleFlareOption.Companion.getCODEC(), true, CannonMuzzleFlareOption.Companion.getDESERIALIZER());
   }

   private static final ParticleType IMPACT_DEBRIS$lambda$3() {
      return INSTANCE.createOptions(ImpactDebrisOption.Companion.getCODEC(), false, ImpactDebrisOption.Companion.getDESERIALIZER());
   }

   private static final ParticleType CUSTOM_CLOUD$lambda$4() {
      return INSTANCE.createOptions(CustomCloudOption.Companion.getCODEC(), true, CustomCloudOption.Companion.getDESERIALIZER());
   }

   private static final SimpleParticleType registerSimpleParticle$lambda$5(boolean $limit) {
      return new SimpleParticleType($limit);
   }

   static {
      DeferredRegister var10000 = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "superbwarfare");
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      REGISTRY = var10000;
      RegistryObject var0 = REGISTRY.register("bullet_decal", ModParticleTypes::BULLET_DECAL$lambda$0);
      Intrinsics.checkNotNullExpressionValue(var0, "register(...)");
      BULLET_DECAL = var0;
      RegistryObject var1 = REGISTRY.register("custom_smoke", ModParticleTypes::CUSTOM_SMOKE$lambda$1);
      Intrinsics.checkNotNullExpressionValue(var1, "register(...)");
      CUSTOM_SMOKE = var1;
      RegistryObject var2 = REGISTRY.register("cannon_muzzle_flare", ModParticleTypes::CANNON_MUZZLE_FLARE$lambda$2);
      Intrinsics.checkNotNullExpressionValue(var2, "register(...)");
      CANNON_MUZZLE_FLARE = var2;
      RegistryObject var3 = REGISTRY.register("impact_debris", ModParticleTypes::IMPACT_DEBRIS$lambda$3);
      Intrinsics.checkNotNullExpressionValue(var3, "register(...)");
      IMPACT_DEBRIS = var3;
      RegistryObject var4 = REGISTRY.register("custom_cloud", ModParticleTypes::CUSTOM_CLOUD$lambda$4);
      Intrinsics.checkNotNullExpressionValue(var4, "register(...)");
      CUSTOM_CLOUD = var4;
   }
}
