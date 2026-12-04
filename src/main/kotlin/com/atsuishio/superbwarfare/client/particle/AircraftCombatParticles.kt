package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.client.FarEffectsClient
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage
import java.lang.reflect.Method
import java.util.HashMap
import java.util.Random
import kotlin.math.MathKt
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.phys.Vec3
import net.minecraftforge.registries.ForgeRegistries

public object AircraftCombatParticles {
   private final val diameterMethods: HashMap<Class<*>, Method?> = HashMap()
   private final val random: Random = Random()

   private fun packParticle(name: String): SimpleParticleType? {
      val var2: Any = ForgeRegistries.PARTICLE_TYPES.getValue(ResourceLocation("berts_vehicle_pack", name))
      return var2 as? SimpleParticleType
   }

   public fun emit(options: ParticleOptions, point: Vec3, motion: Vec3 = Vec3.ZERO, diameter: Float? = null) {
      var var10000: Particle = Minecraft.getInstance().particleEngine.createParticle(options, point.x, point.y, point.z, motion.x, motion.y, motion.z)
      if (var10000 != null) {
         val particle: Particle = var10000
         if (diameter != null) {
            val `$this$getOrPut$iv`: java.util.Map = diameterMethods
            val `key$iv`: Any = var10000.getClass()
            val `value$iv`: Any = `$this$getOrPut$iv`.get(`key$iv`)
            if (`value$iv` == null) {
               var var12: Method
               try {
                  var12 = particle.getClass().getMethod("setDiameter", float.class)
               } catch (var15: NoSuchMethodException) {
                  var12 = null
               }

               `$this$getOrPut$iv`.put(`key$iv`, var12)
               var10000 = var12
            } else {
               var10000 = (Particle)`value$iv`
            }

            val method: Method = var10000 as Method
            if (var10000 as Method != null) {
               try {
                  method.invoke(particle, diameter)
               } catch (var14: ReflectiveOperationException) {
               }
            }
         }

         FarEffectsClient.retainParticle$default(FarEffectsClient.INSTANCE, var10000, false, 2, null)
      }
   }

   public fun fire(point: Vec3, diameter: Float, smoke: Boolean) {
      val var10000: SimpleParticleType = this.packParticle(if (smoke) "wreck_smoke" else "tap_exhaust_flame")
      this.emit(
         if (var10000 != null)
            var10000 as ParticleOptions
            else
            CustomCloudOption(
               if (smoke) 0.16F else 1.0F, if (smoke) 0.14F else 0.35F, if (smoke) 0.12F else 0.03F, if (smoke) 35 else 8, diameter, 0.0F, !smoke, true
            ),
         point,
         Vec3(0.0, if (smoke) 0.045 else 0.015, 0.0),
         diameter
      )
   }

   public fun grindingSmoke(point: Vec3, speed: Double) {
      val intensity: Float = RangesKt.coerceIn(speed / 0.8, 0.0, 1.0).toFloat()
      val var10000: SimpleParticleType = this.packParticle("impact_smoke")
      this.emit(
         if (var10000 != null) var10000 as ParticleOptions else CustomCloudOption(0.4F, 0.38F, 0.35F, 18, 1.2F, 0.0F, false, false),
         point,
         Vec3(0.0, 0.015, 0.0),
         0.6F + intensity * 1.8F
      )
   }

   public fun scrape(previous: Vec3?, contact: Vec3, velocity: Vec3, spread: Double, budget: Int, tick: Long): Int {
      if (budget <= 0) {
         return 0
      } else {
         var speed: Double
         var intensity: Double
         var var10000: Vec3
         run label59@{
            speed = velocity.horizontalDistance()
            intensity = RangesKt.coerceIn((speed - 0.02) / 0.8, 0.0, 1.0)
            if (previous != null) {
               var10000 = if (previous.distanceToSqr(contact) < 64.0) previous else null
               if (var10000 != null) {
                  return@label59
               }
            }

            var10000 = contact
         }

         val start: Vec3 = var10000
         val backward: Vec3 = if (speed > 1.0E-6) Vec3(-velocity.x / speed, 0.0, -velocity.z / speed) else Vec3.ZERO
         val lateral: Vec3 = Vec3(-backward.z, 0.0, backward.x)
         val width: Double = RangesKt.coerceIn(spread, 0.0, 3.0)
         var used: Int = 0
         val segments: Int = RangesKt.coerceAtMost(1 + MathKt.roundToInt(intensity * 3.toDouble()), budget)
         var sparks: Int = 1
         if (1 <= segments) {
            while (true) {
               val var10001: Vec3 = start.lerp(contact, sparks.toDouble() / segments.toDouble()).add(lateral.scale((random.nextDouble() - 0.5) * width))
               this.fire(var10001, (0.6 + 1.2 * intensity).toFloat(), false)
               used++
               if (sparks == segments) {
                  break
               }

               sparks++
            }
         }

         sparks = RangesKt.coerceAtMost(if (intensity > 0.15) 2 else 1, budget - used)

         for (int var26 = 0; var26 < segment; var26++) {
            val thrown: Vec3 = backward.scale(0.1 + (0.08 + 0.3 * intensity) * random.nextDouble())
               .add(lateral.scale((random.nextDouble() - 0.5) * 0.16))
               .add(0.0, 0.08 + (0.1 + 0.2 * intensity) * random.nextDouble(), 0.0)
            val var27: AircraftCombatParticles = INSTANCE
            var var28: Any = ModParticleTypes.FIRE_STAR.get()
            var28 = var28 as ParticleOptions
            val var10002: Vec3 = contact.add(lateral.scale((random.nextDouble() - 0.5) * width)).add(0.0, 0.05, 0.0)
            emit$default(var27, (ParticleOptions)var28, var10002, thrown, null, 8, null)
            used++
         }

         if (used < budget && tick % 2L == 0L) {
            val var30: Vec3 = contact.add(0.0, 0.1, 0.0)
            this.grindingSmoke(var30, speed)
            used++
         }

         return used
      }
   }

   public fun wreckSmoke(point: Vec3, diameter: Float) {
      val var10000: SimpleParticleType = this.packParticle("wreck_smoke")
      this.emit(
         if (var10000 != null) var10000 as ParticleOptions else CustomCloudOption(0.23F, 0.23F, 0.23F, 64, diameter, 0.0F, false, true),
         point,
         Vec3(0.0, 0.14, 0.0),
         diameter
      )
   }

   public fun wreckFlame(point: Vec3, strength: Float) {
      if (!(strength <= 0.01F)) {
         this.fire(point, 1.1F * RangesKt.coerceIn(strength, 0.0F, 1.0F), false)
      }
   }

   public fun burst(message: ExplosionBurstMessage) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != null) {
         val level: ClientLevel = mc.level
         val breakup: Boolean = message.getRecipe() === ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP
         val random: Random = Random(message.getSeed())
         val radius: Double = if (breakup) 2.8 else 1.3
         val var10000: SimpleParticleType = this.packParticle("explosion")
         val sprite: ParticleOptions = if (var10000 != null)
            var10000 as ParticleOptions
            else
            CustomCloudOption(1.0F, 0.4F, 0.04F, 16, 3.0F, 0.0F, true, true)
         var var9: Int = if (breakup) 16 else 8

         for (int var10 = 0; var10 < var9; var10++) {
            val offset: Vec3 = Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(radius * 0.55)
            val var18: AircraftCombatParticles = INSTANCE
            val var10002: Vec3 = message.getPosition().add(offset)
            emit$default(var18, sprite, var10002, null, null, 12, null)
            val var19: AircraftCombatParticles = INSTANCE
            val var10001: Vec3 = message.getPosition().add(offset)
            var19.fire(var10001, if (breakup) 3.6F else 2.0F, false)
         }

         var9 = if (breakup) 20 else 12

         for (int var15 = 0; var15 < var9; var15++) {
            val var17: Vec3 = Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(radius)
            val var20: AircraftCombatParticles = INSTANCE
            val var21: Vec3 = message.getPosition().add(var17)
            var20.fire(var21, if (breakup) 4.5F else 2.5F, true)
         }

         level.playLocalSound(
            message.getPosition().x,
            message.getPosition().y,
            message.getPosition().z,
            SoundEvents.GENERIC_EXPLODE,
            SoundSource.HOSTILE,
            if (breakup) 4.0F else 3.0F,
            if (breakup) 0.75F else 1.3F,
            false
         )
      }
   }
}
