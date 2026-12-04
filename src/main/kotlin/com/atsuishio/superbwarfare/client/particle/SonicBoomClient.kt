package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.network.message.receive.SonicParticleBurst
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries

public object SonicBoomClient {
   private final var lastLevel: Any?
   private final var lastTick: Long = java.lang.Long.MIN_VALUE
   private final var cones: Int

   public fun emitNative(bursts: List<SonicParticleBurst>) {
      val var10000: ClientLevel = Minecraft.getInstance().level
      if (var10000 != null) {
         val level: ClientLevel = var10000
         if (lastLevel != var10000 || lastTick != var10000.getGameTime()) {
            lastLevel = var10000
            lastTick = var10000.getGameTime()
            cones = 0
         }

         if (cones++ < 3) {
            for (SonicParticleBurst burst : bursts) {
               val var13: ResourceLocation = ResourceLocation.tryParse(burst.getParticle())
               if (var13 != null) {
                  val var8: Any = ForgeRegistries.PARTICLE_TYPES.getValue(var13)
                  val var14: SimpleParticleType = var8 as? SimpleParticleType
                  if ((var8 as? SimpleParticleType) != null) {
                     val type: SimpleParticleType = var14
                     if (burst.getCount() == 0) {
                        level.addAlwaysVisibleParticle(
                           var14 as ParticleOptions,
                           true,
                           burst.getX(),
                           burst.getY(),
                           burst.getZ(),
                           burst.getDx() * burst.getSpeed(),
                           burst.getDy() * burst.getSpeed(),
                           burst.getDz() * burst.getSpeed()
                        )
                     } else {
                        val var7: Int = burst.getCount()

                        for (int var12 = 0; var12 < var7; var12++) {
                           level.addAlwaysVisibleParticle(
                              type as ParticleOptions,
                              true,
                              burst.getX() + level.random.nextGaussian() * burst.getDx(),
                              burst.getY() + level.random.nextGaussian() * burst.getDy(),
                              burst.getZ() + level.random.nextGaussian() * burst.getDz(),
                              level.random.nextGaussian() * burst.getSpeed(),
                              level.random.nextGaussian() * burst.getSpeed(),
                              level.random.nextGaussian() * burst.getSpeed()
                           )
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public fun emit(center: Vec3, direction: Vec3, size: Float) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != null) {
         val level: ClientLevel = mc.level
         if (lastLevel != mc.level || lastTick != mc.level.getGameTime()) {
            lastLevel = mc.level
            lastTick = level.getGameTime()
            cones = 0
         }

         if (cones++ < 3 && !(direction.lengthSqr() < 1.0E-8)) {
            val var16: Vec3 = direction.normalize()
            val side: Vec3 = var16.cross(if (Math.abs(var16.y) < 0.95) Vec3(0.0, 1.0, 0.0) else Vec3(1.0, 0.0, 0.0)).normalize()
            val up: Vec3 = side.cross(var16).normalize()
            val smoke: CustomCloudOption = CustomCloudOption(0.92F, 0.94F, 0.98F, 12, size * 0.22F, 0.0F, false, false)

            for (int ring = 1; ring < 4; ring++) {
               for (int i = 0; i < 24; i++) {
                  val radial: Vec3 = side.scale(Math.cos((i.toDouble() + ring.toDouble() * 0.35) * 2.toDouble() * Math.PI / 24.toDouble()))
                     .add(up.scale(Math.sin((i.toDouble() + ring.toDouble() * 0.35) * 2.toDouble() * Math.PI / 24.toDouble())))
                  val point: Vec3 = center.subtract(var16.scale((double)(ring.toFloat() * size) * 0.32)).add(radial.scale((double)(ring.toFloat() * size) * 0.24))
                  level.addAlwaysVisibleParticle(smoke, true, point.x, point.y, point.z, radial.x * 3.toDouble(), radial.y * 3.toDouble(), radial.z * 3.toDouble())
               }
            }
         }
      }
   }
}
