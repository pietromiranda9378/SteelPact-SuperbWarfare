package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.network.message.receive.SonicParticleBurst;
import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class SonicBoomClient {
   @NotNull
   public static final SonicBoomClient INSTANCE = new SonicBoomClient();
   @Nullable
   private static Object lastLevel;
   private static long lastTick = Long.MIN_VALUE;
   private static int cones;

   private SonicBoomClient() {
   }

   public final void emitNative(@NotNull List<SonicParticleBurst> bursts) {
      Intrinsics.checkNotNullParameter(bursts, "bursts");
      ClientLevel var10000 = Minecraft.getInstance().level;
      if (var10000 != null) {
         ClientLevel level = var10000;
         if (lastLevel != level || lastTick != level.getGameTime()) {
            lastLevel = level;
            lastTick = level.getGameTime();
            cones = 0;
         }

         int var3 = cones++;
         if (var3 < 3) {
            for (SonicParticleBurst burst : bursts) {
               ResourceLocation var13 = ResourceLocation.tryParse(burst.getParticle());
               if (var13 != null) {
                  ResourceLocation id = var13;
                  Object var8 = ForgeRegistries.PARTICLE_TYPES.getValue(id);
                  SimpleParticleType var14 = var8 instanceof SimpleParticleType ? (SimpleParticleType)var8 : null;
                  if ((var8 instanceof SimpleParticleType ? (SimpleParticleType)var8 : null) != null) {
                     SimpleParticleType type = var14;
                     if (burst.getCount() == 0) {
                        level.addAlwaysVisibleParticle(
                           (ParticleOptions)type,
                           true,
                           burst.getX(),
                           burst.getY(),
                           burst.getZ(),
                           burst.getDx() * burst.getSpeed(),
                           burst.getDy() * burst.getSpeed(),
                           burst.getDz() * burst.getSpeed()
                        );
                     } else {
                        int var7 = burst.getCount();

                        for (int var12 = 0; var12 < var7; var12++) {
                           int $i$a$_repeat_SonicBoomClient$emitNative$1 = 0;
                           level.addAlwaysVisibleParticle(
                              (ParticleOptions)type,
                              true,
                              burst.getX() + level.random.nextGaussian() * burst.getDx(),
                              burst.getY() + level.random.nextGaussian() * burst.getDy(),
                              burst.getZ() + level.random.nextGaussian() * burst.getDz(),
                              level.random.nextGaussian() * burst.getSpeed(),
                              level.random.nextGaussian() * burst.getSpeed(),
                              level.random.nextGaussian() * burst.getSpeed()
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final void emit(@NotNull Vec3 center, @NotNull Vec3 direction, float size) {
      Intrinsics.checkNotNullParameter(center, "center");
      Intrinsics.checkNotNullParameter(direction, "direction");
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         ClientLevel level = mc.level;
         if (lastLevel != level || lastTick != level.getGameTime()) {
            lastLevel = level;
            lastTick = level.getGameTime();
            cones = 0;
         }

         int forward = cones++;
         if (forward < 3 && !(direction.lengthSqr() < 1.0E-8)) {
            Vec3 forwardx = direction.normalize();
            Vec3 side = forwardx.cross(Math.abs(forwardx.y) < 0.95 ? new Vec3(0.0, 1.0, 0.0) : new Vec3(1.0, 0.0, 0.0)).normalize();
            Vec3 up = side.cross(forwardx).normalize();
            CustomCloudOption smoke = new CustomCloudOption(0.92F, 0.94F, 0.98F, 12, size * 0.22F, 0.0F, false, false);

            for (int ring = 1; ring < 4; ring++) {
               for (int i = 0; i < 24; i++) {
                  double angle = (i + ring * 0.35) * 2 * Math.PI / 24;
                  Vec3 radial = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                  Vec3 point = center.subtract(forwardx.scale(ring * size * 0.32)).add(radial.scale(ring * size * 0.24));
                  level.addAlwaysVisibleParticle(smoke, true, point.x, point.y, point.z, radial.x * 3, radial.y * 3, radial.z * 3);
               }
            }
         }
      }
   }
}
