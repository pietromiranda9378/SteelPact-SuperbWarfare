package com.atsuishio.superbwarfare.client.particle;

import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class ImpactDebrisParticle {
   @NotNull
   public static final ImpactDebrisParticle INSTANCE = new ImpactDebrisParticle();
   public static final double SPREAD = 0.8;
   public static final double LIFT = 0.35;
   public static final double MIN_OUTWARD = 0.15;
   public static final double SURFACE_OFFSET = 0.08;

   private ImpactDebrisParticle() {
   }

   @JvmStatic
   @NotNull
   public static final Vec3 direction(@NotNull Vec3 normal, @NotNull Vec3 random) {
      Vec3 var9;
      label33: {
         Intrinsics.checkNotNullParameter(normal, "normal");
         Intrinsics.checkNotNullParameter(random, "random");
         int $i$a$_takeIf_ImpactDebrisParticle$direction$n$1 = 0;
         var9 = normal.lengthSqr() > 1.0E-8 ? normal : null;
         if (var9 != null) {
            var9 = var9.normalize();
            if (var9 != null) {
               break label33;
            }
         }

         var9 = new Vec3(0.0, 1.0, 0.0);
      }

      Vec3 n = var9;
      Vec3 d = n.add(random.scale(0.8)).add(0.0, 0.35, 0.0);
      if (d.lengthSqr() < 1.0E-8) {
         d = n;
      }

      d = d.normalize();
      double outward = d.dot(n);
      if (outward < 0.15) {
         Vec3 along = d.subtract(n.scale(outward));
         d = along.lengthSqr() < 1.0E-12 ? n : along.normalize().scale(Math.sqrt(0.9775)).add(n.scale(0.15));
      }

      Intrinsics.checkNotNull(d);
      return d;
   }

         public static final class Provider implements ParticleProvider<ImpactDebrisOption> {
      @Nullable
      public Particle createParticle(
         @NotNull ImpactDebrisOption options, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         Intrinsics.checkNotNullParameter(options, "options");
         Intrinsics.checkNotNullParameter(level, "level");
         BlockState state = options.getState();
         if (!state.isAir() && !state.is(Blocks.MOVING_PISTON)) {
            float normal = options.getSpeed();
            if (!Float.isInfinite(normal) && !Float.isNaN(normal)) {
               Vec3 px;
               boolean var10000;
               label65: {
                  px = new Vec3(options.getNx(), options.getNy(), options.getNz());
                  int $i$a$_takeIf_ImpactDebrisParticle$Provider$createParticle$normal$1 = 0;
                  double var21 = px.x;
                  if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
                     var21 = px.y;
                     if (!Double.isInfinite(var21) && !Double.isNaN(var21)) {
                        var21 = px.z;
                        if (!Double.isInfinite(var21) && !Double.isNaN(var21) && px.lengthSqr() > 1.0E-8) {
                           var10000 = true;
                           break label65;
                        }
                     }
                  }

                  var10000 = false;
               }

               label47: {
                  Vec3 random = var10000 ? px : null;
                  if (random != null) {
                     px = random.normalize();
                     if (px != null) {
                        var37 = px;
                        break label47;
                     }
                  }

                  var37 = new Vec3(0.0, 1.0, 0.0);
               }

               Vec3 normalx = var37;
               RandomSource random = level.random;
               double pxx = x + normalx.x * 0.08;
               double py = y + normalx.y * 0.08;
               double pz = z + normalx.z * 0.08;
               Particle particle = new TerrainParticle(level, pxx, py, pz, 0.0, 0.0, 0.0, state, BlockPos.containing(x, y, z))
                  .updateSprite(state, BlockPos.containing(x, y, z));
               Vec3 it = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian());
               int $i$a$_let_ImpactDebrisParticle$Provider$createParticle$unit$1 = 0;
               Vec3 unit = it.lengthSqr() > 1.0E-8 ? it.normalize() : it;
               Intrinsics.checkNotNull(unit);
               Vec3 d = ImpactDebrisParticle.direction(normalx, unit);
               double s = RangesKt.coerceIn(options.getSpeed(), 0.0, 1.0) * (0.45 + 0.8 * random.nextDouble());
               particle.setParticleSpeed(d.x * s, d.y * s, d.z * s);
               particle.setLifetime(14 + random.nextInt(18));
               return particle;
            }
         }

         return null;
      }

      // $VF: synthetic method
      // $VF: bridge method
      public Particle createParticle(ParticleOptions p0, ClientLevel p1, double p2, double p3, double p4, double p5, double p6, double p7) {
         return this.createParticle((ImpactDebrisOption)p0, p1, p2, p3, p4, p5, p6, p7);
      }
   }
}
