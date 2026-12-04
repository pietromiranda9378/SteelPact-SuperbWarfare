package com.atsuishio.superbwarfare.client.particle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.Random
import java.util.concurrent.ThreadLocalRandom
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.SimpleParticleType
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

public object ExplosionBurstClient {
   @JvmStatic
   public fun spawn(message: ExplosionBurstMessage) {
      val var10000: ClientLevel = MinecraftUtil.getClientLevel()
      if (var10000 != null) {
         val position: Vec3 = message.getPosition()
         if (message.getRecipe() === ExplosionBurstMessage.Recipe.AIR_MISSILE || message.getRecipe() === ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP) {
            AircraftCombatParticles.INSTANCE.burst(message)
         } else if (message.getRecipe() != ExplosionBurstMessage.Recipe.FAR_VEHICLE) {
            if (message.getUnderwater()) {
               INSTANCE.spawnHeavyUnderwaterBurst(var10000, position)
            }

            val var10: Random = Random(message.getSeed())
            switch (ExplosionBurstClient.WhenMappings.$EnumSwitchMapping$0[message.getRecipe().ordinal()]) {
               case 1:
                  INSTANCE.spawnLarge(var10000, position, var10)
                  break
               case 2:
                  INSTANCE.spawnHuge(var10000, position, var10)
                  break
               case 3:
                  INSTANCE.spawnGiant(var10000, position, var10)
               case 4:
               case 5:
               case 6:
                  break
               default:
                  throw NoWhenBranchMatchedException()
            }
         } else {
            val var12: java.lang.Iterable = var10000.entitiesForRendering()
            var var13: Boolean
            if (var12 is java.util.Collection && (var12 as java.util.Collection).isEmpty()) {
               var13 = false
            } else {
               val scale: java.util.Iterator = var12.iterator()

               while (true) {
                  if (!scale.hasNext()) {
                     var13 = false
                     break
                  }

                  if ((scale.next() as Entity).getStringUUID() == message.getVehicleUuid()) {
                     var13 = true
                     break
                  }
               }
            }

            if (!var13) {
               val var9: Double = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(position)
               val var11: Double = if (!java.lang.Double.isInfinite(var9) && !java.lang.Double.isNaN(var9)) RangesKt.coerceIn(var9 / 256.0, 1.0, 64.0) else 1.0
               INSTANCE.spawnBatch(
                  var10000,
                  CustomCloudOption(1.0F, 0.45F, 0.08F, 22, 4.0F * var11.toFloat(), 0.0F, true, true),
                  position,
                  5,
                  0.65 * var11,
                  0.65 * var11,
                  0.65 * var11,
                  0.02
               )
               INSTANCE.spawnBatch(
                  var10000,
                  CustomCloudOption(0.24F, 0.22F, 0.2F, 45, 3.0F * var11.toFloat(), 0.0F, false, true),
                  position,
                  4,
                  0.8 * var11,
                  0.8 * var11,
                  0.8 * var11,
                  0.03
               )
            }
         }
      }
   }

   private fun spawnLarge(level: ClientLevel, pos: Vec3, phaseRandom: Random) {
      var var10002: SimpleParticleType = ParticleTypes.CAMPFIRE_COSY_SMOKE
      val var8: ParticleOptions = var10002 as ParticleOptions
      var var10003: Vec3 = pos.add(0.0, 1.0, 0.0)
      this.spawnBatch(level, var8, var10003, 60, 0.5, 2.0, 0.5, 0.02)
      var10002 = ParticleTypes.CAMPFIRE_COSY_SMOKE
      val var10: ParticleOptions = var10002 as ParticleOptions
      var10003 = pos.add(0.0, 0.25, 0.0)
      this.spawnBatch(level, var10, var10003, 120, 5.0, 0.001, 5.0, 0.01)
      val var11: Vec3 = pos.add(0.0, 1.0, 0.0)
      this.spawnFireCore(level, var11, 35, 1.5, 18.0F, 12, 3.0)
      val var4: Byte = 2

      for (int var5 = 0; var5 < var4; var5++) {
         val var10000: ExplosionBurstClient = INSTANCE
         val var12: ParticleOptions = CustomCloudOption(16777215, 25, 2.0F, 0.0F, false, false)
         var10003 = pos.add(0.0, 0.2, 0.0)
         var10000.spawnRadial(level, var12, var10003, 150, (140 - 2 * var5).toDouble(), phaseRandom)
      }
   }

   private fun spawnHuge(level: ClientLevel, pos: Vec3, phaseRandom: Random) {
      val var4: Byte = 4

      for (int var5 = 0; var5 < var4; var5++) {
         val var10000: ExplosionBurstClient = INSTANCE
         val var10002: ParticleOptions = CustomCloudOption(16777215, 25, 4.0F, 0.0F, false, false)
         val var10003: Vec3 = pos.add(0.0, 0.5, 0.0)
         var10000.spawnRadial(level, var10002, var10003, 200, (200 - 2 * var5).toDouble(), phaseRandom)
      }

      val var8: Vec3 = pos.add(0.0, 3.0, 0.0)
      this.spawnFireCore(level, var8, 75, 2.5, 22.0F, 20, 5.0)
      val var9: SimpleParticleType = ParticleTypes.CAMPFIRE_COSY_SMOKE
      val var10: ParticleOptions = var9 as ParticleOptions
      var var14: Vec3 = pos.add(0.0, 3.0, 0.0)
      this.spawnBatch(level, var10, var14, 75, 2.0, 3.0, 2.0, 0.005)
      val var11: SimpleParticleType = ParticleTypes.CAMPFIRE_COSY_SMOKE
      this.spawnBatch(level, var11 as ParticleOptions, pos, 150, 7.0, 0.1, 7.0, 0.005)
      val var12: SimpleParticleType = ParticleTypes.CLOUD
      val var13: ParticleOptions = var12 as ParticleOptions
      var14 = pos.add(0.0, 1.0, 0.0)
      this.spawnBatch(level, var13, var14, 200, 3.0, 4.0, 3.0, 0.4)
   }

   private fun spawnGiant(level: ClientLevel, pos: Vec3, phaseRandom: Random) {
      val var10002: Vec3 = pos.add(0.0, 6.0, 0.0)
      this.spawnFireCore(level, var10002, 100, 6.0, 30.0F, 24, 7.0)
      var var4: Byte = 5

      for (int var5 = 0; var5 < var4; var5++) {
         val var10000: ExplosionBurstClient = INSTANCE
         val var11: ParticleOptions = CustomCloudOption(1.0F, 1.0F, 1.0F, 25, 4.0F, 0.0F, false, false)
         val var10003: Vec3 = pos.add(0.0, 1.0, 0.0)
         var10000.spawnRadial(level, var11, var10003, 200, (500 - 3 * var5).toDouble(), phaseRandom)
      }

      var4 = 24

      for (int var9 = 0; var9 < var4; var9++) {
         Mod.Companion.queueClientWork(var9, ExplosionBurstClient::spawnGiant$lambda$5$lambda$4)
      }
   }

   private fun spawnGiantStage(level: ClientLevel, pos: Vec3, stage: Int) {
      if (stage < 12) {
         var var10002: ParticleOptions = CustomCloudOption(1 - stage / 24.0F, 0.5F - stage / 48.0F, 0.0F, 100, 4.0F, 0.0F, true, true)
         var var10003: Vec3 = pos.add(0.0, 2.0 * stage.toDouble(), 0.0)
         this.spawnBatch(level, var10002, var10003, 35, 2.toDouble() - 0.1 * stage.toDouble(), 0.5, 2.toDouble() - 0.1 * stage.toDouble(), 0.005)
         var10002 = CustomCloudOption(0.8F - stage / 24.0F, 0.4F - stage / 48.0F, 0.0F, 100, 4.0F, 0.0F, true, true)
         var10003 = pos.add(0.0, 0.5, 0.0)
         this.spawnBatch(level, var10002, var10003, 55, 3.toDouble() + 0.5 * stage.toDouble(), 0.3, 3.toDouble() + 0.5 * stage.toDouble(), 0.005)
      }

      if (8 <= stage && stage < 16) {
         val k: Int = stage - 8
         val center: Vec3 = pos.add(0.0, 20.0, 0.0)
         val var7: ParticleOptions = CustomCloudOption(1.0F, 0.5F, 0.0F, 100, 6.0F, 0.0F, true, true)
         this.spawnBatch(level, var7, center, 20 * k, 1.toDouble() + 0.5 * k.toDouble(), 1.toDouble() + 0.2 * k.toDouble(), 1.toDouble() + 0.5 * k.toDouble(), 0.005)
         this.spawnBatch(
            level,
            CustomCloudOption(0.5F, 0.25F, 0.0F, 100, 6.0F, 0.0F, true, true),
            center,
            10 * k,
            1.toDouble() + 0.5 * k.toDouble(),
            1.toDouble() + 0.2 * k.toDouble(),
            1.toDouble() + 0.5 * k.toDouble(),
            0.005
         )
         this.spawnBatch(
            level,
            CustomCloudOption(0.25F, 0.125F, 0.0F, 100, 8.0F, 0.0F, true, true),
            center,
            10 * k,
            1.toDouble() + 0.5 * k.toDouble(),
            1.toDouble() + 0.2 * k.toDouble(),
            1.toDouble() + 0.5 * k.toDouble(),
            0.005
         )
      }

      val var8: ParticleOptions = CustomCloudOption(0.667F, 0.631F, 0.592F, 100, 4.0F, 0.0F, false, false)
      val var10: Vec3 = pos.add(0.0, 0.2, 0.0)
      this.spawnBatch(level, var8, var10, 4 * stage, stage.toDouble(), 0.1, stage.toDouble(), 3.0E-4 * stage.toDouble())
   }

   private fun spawnHeavyUnderwaterBurst(level: ClientLevel, pos: Vec3) {
      var var10002: SimpleParticleType = ParticleTypes.CLOUD
      val var3: ParticleOptions = var10002 as ParticleOptions
      var var10003: Vec3 = pos.add(0.0, 3.0, 0.0)
      this.spawnBatch(level, var3, var10003, 100, 2.0, 6.0, 2.0, 0.01)
      var10002 = ParticleTypes.CLOUD
      val var5: ParticleOptions = var10002 as ParticleOptions
      var10003 = pos.add(0.0, 3.0, 0.0)
      this.spawnBatch(level, var5, var10003, 200, 4.0, 2.0, 4.0, 0.01)
      var10002 = ParticleTypes.FALLING_WATER
      val var7: ParticleOptions = var10002 as ParticleOptions
      var10003 = pos.add(0.0, 3.0, 0.0)
      this.spawnBatch(level, var7, var10003, 500, 3.0, 8.0, 3.0, 1.0)
      var10002 = ParticleTypes.BUBBLE_COLUMN_UP
      this.spawnBatch(level, var10002 as ParticleOptions, pos, 350, 6.0, 1.0, 6.0, 0.1)
   }

   private fun spawnFireCore(level: ClientLevel, center: Vec3, fire: Int, fireSpread: Double, size: Float, flashes: Int, flashSpread: Double) {
      this.spawnBatch(level, CustomCloudOption(1.0F, 0.55F, 0.12F, 14, size, 0.0F, true, true), center, fire, fireSpread, fireSpread, fireSpread, 1.0)
      this.spawnBatch(
         level, CustomCloudOption(1.0F, 0.92F, 0.75F, 4, size * 1.6F, 0.0F, false, true), center, flashes, flashSpread, flashSpread, flashSpread, 1.0
      )
   }

   private fun spawnBatch(
      level: ClientLevel,
      particle: ParticleOptions,
      center: Vec3,
      count: Int,
      xOffset: Double,
      yOffset: Double,
      zOffset: Double,
      speed: Double
   ) {
      if (count == 0) {
         AircraftCombatParticles.emit$default(
            AircraftCombatParticles.INSTANCE, particle, center, Vec3(xOffset * speed, yOffset * speed, zOffset * speed), null, 8, null
         )
      } else {
         val random: ThreadLocalRandom = ThreadLocalRandom.current()

         for (int var14 = 0; var14 < count; var14++) {
            val var10000: AircraftCombatParticles = AircraftCombatParticles.INSTANCE
            val var10002: Vec3 = center.add(random.nextGaussian() * xOffset, random.nextGaussian() * yOffset, random.nextGaussian() * zOffset)
            AircraftCombatParticles.emit$default(
               var10000,
               particle,
               var10002,
               Vec3(random.nextGaussian() * speed, random.nextGaussian() * speed, random.nextGaussian() * speed),
               null,
               8,
               null
            )
         }
      }
   }

   private fun spawnRadial(level: ClientLevel, particle: ParticleOptions, center: Vec3, count: Int, speed: Double, phaseRandom: Random) {
      val phase: Double = phaseRandom.nextDouble() * Math.PI * 2

      for (int var10 = 0; var10 < count; var10++) {
         AircraftCombatParticles.emit$default(
            AircraftCombatParticles.INSTANCE,
            particle,
            center,
            Vec3(
               Math.cos(phase + (Math.PI * 2) * var10.toDouble() / count.toDouble()) * speed,
               0.0,
               -Math.sin(phase + (Math.PI * 2) * var10.toDouble() / count.toDouble()) * speed
            ),
            null,
            8,
            null
         )
      }
   }

   @JvmStatic
   fun `spawnGiant$lambda$5$lambda$4`(`$level`: ClientLevel, `$pos`: Vec3, `$stage`: Int) {
      if (MinecraftUtil.getClientLevel() === `$level`) {
         INSTANCE.spawnGiantStage(`$level`, `$pos`, `$stage`)
      }
   }
}
