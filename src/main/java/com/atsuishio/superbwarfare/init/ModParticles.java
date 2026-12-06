package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.api.effect.ExplosionBurstEmitter;
import com.atsuishio.superbwarfare.api.effect.ExplosionBurstPresentations;
import com.atsuishio.superbwarfare.api.effect.FireballEmitter;
import com.atsuishio.superbwarfare.api.effect.FireballPresentations;
import com.atsuishio.superbwarfare.api.effect.RicochetTracerEmitter;
import com.atsuishio.superbwarfare.api.effect.RicochetTracerPresentations;
import com.atsuishio.superbwarfare.api.effect.ShockwaveEmitter;
import com.atsuishio.superbwarfare.api.effect.ShockwavePresentations;
import com.atsuishio.superbwarfare.client.particle.BlastEffects;
import com.atsuishio.superbwarfare.client.particle.BlastSprites;
import com.atsuishio.superbwarfare.client.particle.BulletDecalParticle;
import com.atsuishio.superbwarfare.client.particle.CannonMuzzleFlareParticle;
import com.atsuishio.superbwarfare.client.particle.ChaffBurstParticle;
import com.atsuishio.superbwarfare.client.particle.CustomCloudParticle;
import com.atsuishio.superbwarfare.client.particle.CustomSmokeParticle;
import com.atsuishio.superbwarfare.client.particle.ExplosionBurstClient;
import com.atsuishio.superbwarfare.client.particle.FireStarParticle;
import com.atsuishio.superbwarfare.client.particle.ImpactDebrisParticle;
import com.atsuishio.superbwarfare.client.particle.RisingSmokeParticle;
import com.atsuishio.superbwarfare.client.particle.WhiteStarParticle;
import com.atsuishio.superbwarfare.client.renderer.RicochetTracers;
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage;
import com.atsuishio.superbwarfare.network.message.receive.FireballMessage;
import com.atsuishio.superbwarfare.network.message.receive.RicochetTracerMessage;
import com.atsuishio.superbwarfare.network.message.receive.ShockwaveMessage;
import kotlin.Function;
import kotlin.jvm.internal.FunctionAdapter;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD)
public final class ModParticles {
   @NotNull
   public static final ModParticles INSTANCE = new ModParticles();

   private ModParticles() {
   }

   @SubscribeEvent
   public static void __sub_registerParticles_1(@NotNull RegisterParticleProvidersEvent event) {
      INSTANCE.registerParticles(event);
   }

   public final void registerParticles(@NotNull RegisterParticleProvidersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      ExplosionBurstPresentations.registerClientEmitter(p0 -> ExplosionBurstClient.spawn(p0));
      ShockwavePresentations.registerClientEmitter(p0 -> BlastEffects.onShockwave(p0));
      FireballPresentations.registerClientEmitter(p0 -> BlastEffects.onFireball(p0));
      RicochetTracerPresentations.registerClientEmitter(p0 -> RicochetTracers.spawn(p0));
      int $i$a$_with_ModParticles$registerParticles$5 = 0;
      event.registerSpriteSet((ParticleType)ModParticleTypes.FIRE_STAR.get(), ModParticles::registerParticles$lambda$10$lambda$0);
      event.registerSpriteSet((ParticleType)ModParticleTypes.WHITE_STAR.get(), ModParticles::registerParticles$lambda$10$lambda$1);
      event.registerSpriteSet((ParticleType)ModParticleTypes.CHAFF_BURST.get(), ModParticles::registerParticles$lambda$10$lambda$2);
      event.registerSpriteSet((ParticleType)ModParticleTypes.RISING_SMOKE.get(), ModParticles::registerParticles$lambda$10$lambda$3);
      event.registerSpecial((ParticleType)ModParticleTypes.BULLET_DECAL.get(), new BulletDecalParticle.Provider());
      event.registerSpecial((ParticleType)ModParticleTypes.IMPACT_DEBRIS.get(), new ImpactDebrisParticle.Provider());
      event.registerSpriteSet((ParticleType)ModParticleTypes.CUSTOM_CLOUD.get(), ModParticles::registerParticles$lambda$10$lambda$4);
      event.registerSpriteSet((ParticleType)ModParticleTypes.CUSTOM_SMOKE.get(), ModParticles::registerParticles$lambda$10$lambda$5);
      event.registerSpriteSet((ParticleType)ModParticleTypes.CANNON_MUZZLE_FLARE.get(), ModParticles::registerParticles$lambda$10$lambda$6);
      event.registerSpriteSet((ParticleType)ModParticleTypes.BLAST_FIREBALL.get(), ModParticles::registerParticles$lambda$10$lambda$7);
      event.registerSpriteSet((ParticleType)ModParticleTypes.BLAST_SOOT.get(), ModParticles::registerParticles$lambda$10$lambda$8);
      event.registerSpriteSet((ParticleType)ModParticleTypes.BLAST_SHOCKWAVE.get(), ModParticles::registerParticles$lambda$10$lambda$9);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$0(SpriteSet it) {
      FireStarParticle.Companion var10000 = FireStarParticle.Companion;
      Intrinsics.checkNotNull(it);
      return var10000.provider(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$1(SpriteSet it) {
      WhiteStarParticle.Companion var10000 = WhiteStarParticle.Companion;
      Intrinsics.checkNotNull(it);
      return var10000.provider(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$2(SpriteSet it) {
      Intrinsics.checkNotNull(it);
      return new ChaffBurstParticle.Provider(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$3(SpriteSet it) {
      RisingSmokeParticle.Companion var10000 = RisingSmokeParticle.Companion;
      Intrinsics.checkNotNull(it);
      return var10000.provider(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$4(SpriteSet it) {
      Intrinsics.checkNotNull(it);
      return new CustomCloudParticle.Provider(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$5(SpriteSet it) {
      Intrinsics.checkNotNull(it);
      return new CustomSmokeParticle.Provider(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$6(SpriteSet it) {
      Intrinsics.checkNotNull(it);
      return new CannonMuzzleFlareParticle.Provider(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$7(SpriteSet it) {
      BlastSprites var10000 = BlastSprites.INSTANCE;
      Intrinsics.checkNotNull(it);
      return var10000.fireball(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$8(SpriteSet it) {
      BlastSprites var10000 = BlastSprites.INSTANCE;
      Intrinsics.checkNotNull(it);
      return var10000.soot(it);
   }

   private static final ParticleProvider registerParticles$lambda$10$lambda$9(SpriteSet it) {
      BlastSprites var10000 = BlastSprites.INSTANCE;
      Intrinsics.checkNotNull(it);
      return var10000.shockwave(it);
   }
}
