package com.atsuishio.superbwarfare.client.particle

import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.TerrainParticle
import net.minecraft.core.BlockPos
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object ImpactDebrisParticle {
   public const val SPREAD: Double = 0.8
   public const val LIFT: Double = 0.35
   public const val MIN_OUTWARD: Double = 0.15
   public const val SURFACE_OFFSET: Double = 0.08

   @JvmStatic
   public fun direction(normal: Vec3, random: Vec3): Vec3 {
      var var9: Vec3
      run label33@{
         var9 = if (normal.lengthSqr() > 1.0E-8) normal else null
         if (var9 != null) {
            var9 = var9.normalize()
            if (var9 != null) {
               return@label33
            }
         }

         var9 = Vec3(0.0, 1.0, 0.0)
      }

      var d: Vec3 = var9.add(random.scale(0.8)).add(0.0, 0.35, 0.0)
      if (d.lengthSqr() < 1.0E-8) {
         d = var9
      }

      d = d.normalize()
      val outward: Double = d.dot(var9)
      if (outward < 0.15) {
         val var8: Vec3 = d.subtract(var9.scale(outward))
         d = if (var8.lengthSqr() < 1.0E-12) var9 else var8.normalize().scale(Math.sqrt(0.9775)).add(var9.scale(0.15))
      }

      return d
   }

      public class Provider : ParticleProvider<ImpactDebrisOption> {
      public open fun createParticle(
         options: ImpactDebrisOption,
         level: ClientLevel,
         x: Double,
         y: Double,
         z: Double,
         xSpeed: Double,
         ySpeed: Double,
         zSpeed: Double
      ): Particle? {
         val state: BlockState = options.getState()
         if (!state.isAir() && !state.is(Blocks.MOVING_PISTON)) {
            val normal: Float = options.getSpeed()
            if (!java.lang.Float.isInfinite(normal) && !java.lang.Float.isNaN(normal)) {
               var px: Vec3
               var var10000: Boolean
               run label65@{
                  px = Vec3(options.getNx(), options.getNy(), options.getNz())
                  var var21: Double = px.x
                  if (!java.lang.Double.isInfinite(px.x) && !java.lang.Double.isNaN(var21)) {
                     var21 = px.y
                     if (!java.lang.Double.isInfinite(px.y) && !java.lang.Double.isNaN(var21)) {
                        var21 = px.z
                        if (!java.lang.Double.isInfinite(px.z) && !java.lang.Double.isNaN(var21) && px.lengthSqr() > 1.0E-8) {
                           var10000 = true
                           return@label65
                        }
                     }
                  }

                  var10000 = false
               }

               run label47@{
                  val random: Vec3 = if (var10000) px else null
                  if ((if (var10000) px else null) != null) {
                     px = random.normalize()
                     if (px != null) {
                        var37 = px
                        return@label47
                     }
                  }

                  var37 = Vec3(0.0, 1.0, 0.0)
               }

               val var30: RandomSource = level.random
               val particle: Particle = TerrainParticle(
                     level, x + var37.x * 0.08, y + var37.y * 0.08, z + var37.z * 0.08, 0.0, 0.0, 0.0, state, BlockPos.containing(x, y, z)
                  )
                  .updateSprite(state, BlockPos.containing(x, y, z))
               val s: Vec3 = Vec3(var30.nextGaussian(), var30.nextGaussian(), var30.nextGaussian())
               val unit: Vec3 = if (s.lengthSqr() > 1.0E-8) s.normalize() else s
               val d: Vec3 = ImpactDebrisParticle.direction(var37, unit)
               val var36: Double = RangesKt.coerceIn(options.getSpeed().toDouble(), 0.0, 1.0) * (0.45 + 0.8 * var30.nextDouble())
               particle.setParticleSpeed(d.x * var36, d.y * var36, d.z * var36)
               particle.setLifetime(14 + var30.nextInt(18))
               return particle
            }
         }

         return null
      }
   }
}
