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
   public final void registerParticles(@NotNull RegisterParticleProvidersEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      ExplosionBurstClient $this$registerParticles_u24lambda_u2410 = ExplosionBurstClient.INSTANCE;
      ExplosionBurstPresentations.registerClientEmitter(
         new ExplosionBurstEmitter($this$registerParticles_u24lambda_u2410) {
            // $VF: synthetic field
            final ExplosionBurstClient $tmp0;

            {
               this.$tmp0 = $tmp0;
            }

            @Override
            public final void emit(ExplosionBurstMessage p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               ExplosionBurstClient.spawn(p0);
            }

            public final Function<?> getFunctionDelegate() {
               return (Function<?>)(
                  new FunctionReferenceImpl(
                     1,
                     this.$tmp0,
                     ExplosionBurstClient.class,
                     "spawn",
                     "spawn(Lcom/atsuishio/superbwarfare/network/message/receive/ExplosionBurstMessage;)V",
                     0
                  )
               );
            }

            @Override
            public final boolean equals(Object other) {
               return other instanceof ExplosionBurstEmitter
                  ? (other instanceof FunctionAdapter ? Intrinsics.areEqual(this.getFunctionDelegate(), ((FunctionAdapter)other).getFunctionDelegate()) : false)
                  : false;
            }

            @Override
            public final int hashCode() {
               return this.getFunctionDelegate().hashCode();
            }
         }
      );
      BlastEffects var4 = BlastEffects.INSTANCE;
      ShockwavePresentations.registerClientEmitter(
         new ShockwaveEmitter(var4) {
            // $VF: synthetic field
            final BlastEffects $tmp0;

            {
               this.$tmp0 = $tmp0;
            }

            @Override
            public final void emit(ShockwaveMessage p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               BlastEffects.onShockwave(p0);
            }

            public final Function<?> getFunctionDelegate() {
               return (Function<?>)(
                  new FunctionReferenceImpl(
                     1,
                     this.$tmp0,
                     BlastEffects.class,
                     "onShockwave",
                     "onShockwave(Lcom/atsuishio/superbwarfare/network/message/receive/ShockwaveMessage;)V",
                     0
                  )
               );
            }

            @Override
            public final boolean equals(Object other) {
               return other instanceof ShockwaveEmitter
                  ? (other instanceof FunctionAdapter ? Intrinsics.areEqual(this.getFunctionDelegate(), ((FunctionAdapter)other).getFunctionDelegate()) : false)
                  : false;
            }

            @Override
            public final int hashCode() {
               return this.getFunctionDelegate().hashCode();
            }
         }
      );
      BlastEffects var5 = BlastEffects.INSTANCE;
      FireballPresentations.registerClientEmitter(
         new FireballEmitter(var5) {
            // $VF: synthetic field
            final BlastEffects $tmp0;

            {
               this.$tmp0 = $tmp0;
            }

            @Override
            public final void emit(FireballMessage p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               BlastEffects.onFireball(p0);
            }

            public final Function<?> getFunctionDelegate() {
               return (Function<?>)(
                  new FunctionReferenceImpl(
                     1, this.$tmp0, BlastEffects.class, "onFireball", "onFireball(Lcom/atsuishio/superbwarfare/network/message/receive/FireballMessage;)V", 0
                  )
               );
            }

            @Override
            public final boolean equals(Object other) {
               return other instanceof FireballEmitter
                  ? (other instanceof FunctionAdapter ? Intrinsics.areEqual(this.getFunctionDelegate(), ((FunctionAdapter)other).getFunctionDelegate()) : false)
                  : false;
            }

            @Override
            public final int hashCode() {
               return this.getFunctionDelegate().hashCode();
            }
         }
      );
      RicochetTracers var6 = RicochetTracers.INSTANCE;
      RicochetTracerPresentations.registerClientEmitter(
         new RicochetTracerEmitter(var6) {
            // $VF: synthetic field
            final RicochetTracers $tmp0;

            {
               this.$tmp0 = $tmp0;
            }

            @Override
            public final void emit(RicochetTracerMessage p0) {
               Intrinsics.checkNotNullParameter(p0, "p0");
               RicochetTracers.spawn(p0);
            }

            public final Function<?> getFunctionDelegate() {
               return (Function<?>)(
                  new FunctionReferenceImpl(
                     1, this.$tmp0, RicochetTracers.class, "spawn", "spawn(Lcom/atsuishio/superbwarfare/network/message/receive/RicochetTracerMessage;)V", 0
                  )
               );
            }

            @Override
            public final boolean equals(Object other) {
               return other instanceof RicochetTracerEmitter
                  ? (other instanceof FunctionAdapter ? Intrinsics.areEqual(this.getFunctionDelegate(), ((FunctionAdapter)other).getFunctionDelegate()) : false)
                  : false;
            }

            @Override
            public final int hashCode() {
               return this.getFunctionDelegate().hashCode();
            }
         }
      );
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
