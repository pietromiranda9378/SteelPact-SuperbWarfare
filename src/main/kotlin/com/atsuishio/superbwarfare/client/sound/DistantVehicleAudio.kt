package com.atsuishio.superbwarfare.client.sound

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.render.FarVehicleStore
import com.atsuishio.superbwarfare.client.FarVehicleClient
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category
import com.atsuishio.superbwarfare.client.sound.spatial.DopplerSound
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer
import com.atsuishio.superbwarfare.client.sound.spatial.SpatialDoppler
import com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioController
import com.atsuishio.superbwarfare.client.sound.vehicle.VehicleAudioProfiles
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModSounds
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import java.util.function.Function
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation
import net.minecraft.client.sounds.SoundManager
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.event.TickEvent.ClientTickEvent
import net.minecraftforge.event.TickEvent.Phase
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object DistantVehicleAudio {
   private final val loops: LinkedHashMap<UUID, com.atsuishio.superbwarfare.client.sound.DistantVehicleAudio.EngineLoop> = LinkedHashMap()
   private final val providers: LinkedHashMap<String, Function<VehicleEntity, SoundEvent?>> = LinkedHashMap()
   private final var level: Any?

   @JvmStatic
   public fun registerEngineProvider(id: String, provider: Function<VehicleEntity, SoundEvent?>) {
      providers.put(id, provider)
   }

   @SubscribeEvent
   public fun tick(event: ClientTickEvent) {
      if (event.phase === Phase.END) {
         val mc: Minecraft = Minecraft.getInstance()
         if (level != mc.level) {
            val var10000: java.util.Collection = loops.values()
            val world: java.lang.Iterable = var10000
            val eye: SoundManager = mc.getSoundManager()

            for (Object element$iv : world) {
               eye.stop(`$this$sortedBy$iv` as SoundInstance)
            }

            loops.clear()
            level = mc.level
         }

         if (mc.level != null) {
            val var21: ClientLevel = mc.level
            if (!mc.isPaused()) {
               val var22: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
               val var23: HashSet = HashSet()

               for (FarVehicleStore.Entry entry : SequencesKt.take(
                  SequencesKt.sortedWith(
                     SequencesKt.filter(CollectionsKt.asSequence(FarVehicleClient.INSTANCE.getStore().values()), DistantVehicleAudio::tick$lambda$0),
                     new DistantVehicleAudio$tick$$inlined$sortedBy$1(eye)
                  ),
                  12
               )) {
                  val var42: VehicleEntity = FarVehicleClient.INSTANCE.resolve(var28, 1.0F)
                  if (var42 != null) {
                     val var29: VehicleEntity = var42
                     if (mc.player == null || !var42.hasPassenger(mc.player as Entity)) {
                        val authored: VehicleAudioProfiles.Layer = VehicleAudioController.distantLayer(var42)
                        if (authored != null) {
                           val var44: UUID = var42.getUUID()
                           if (VehicleAudioController.voices(var44)) {
                              continue
                           }
                        }

                        val jet: Boolean = var42.getVehicleType() === VehicleType.AIRPLANE
                        var var45: SoundEvent
                        if (authored != null) {
                           var45 = SoundEvent.createVariableRangeEvent(authored.getLoop())
                        } else if (jet) {
                           val ground: VehicleFlightStrategy = var42.resolveVehicleFlightStrategy()
                           val var46: FixedWingFlightStrategy = ground as? FixedWingFlightStrategy
                           if ((ground as? FixedWingFlightStrategy) == null) {
                              continue
                           }

                           if (var46.getHandling().getPropellerPowerReferenceSpeedMps() > 0.0) {
                              continue
                           }

                           var45 = ModSounds.DISTANT_JET_ENGINE.get() as SoundEvent
                        } else {
                           if (!CollectionsKt.contains(
                                 SetsKt.setOf(new VehicleType[]{VehicleType.TANK, VehicleType.APC, VehicleType.AA, VehicleType.CAR, VehicleType.HELICOPTER}),
                                 var42.getVehicleType()
                              )
                              || var42.position().distanceToSqr(var22) > 262144.0) {
                              continue
                           }

                           val var47: java.util.Collection = providers.values()
                           val var35: java.util.Iterator = var47.iterator()

                           while (true) {
                              if (!var35.hasNext()) {
                                 var45 = null
                                 break
                              }

                              val var37: SoundEvent = (var35.next() as Function).apply(var29) as SoundEvent
                              if (var37 != null) {
                                 var45 = var37
                                 break
                              }
                           }

                           if (var45 == null) {
                              var45 = var29.getEngineSound()
                              if (var45 == null) {
                                 continue
                              }
                           }
                        }

                        var23.add(var29.getUUID())
                        val var33: DistantVehicleAudio.EngineLoop = loops.get(var29.getUUID())
                        if (var33 != null && !var33.isStopped()) {
                           var33.setVehicle(var29)
                        } else {
                           val block: DistantVehicleAudio.EngineLoop = DistantVehicleAudio.EngineLoop(
                              var29, var45, jet, if (authored != null) authored.getRange() else null
                           )
                           loops.put(var29.getUUID(), block)
                           mc.getSoundManager().play(block as SoundInstance)
                        }

                        if (jet
                           && var21.getGameTime() % 4L == 0L
                           && var29.getDeltaMovement().lengthSqr() > 2.25
                           && var29.position().distanceToSqr(var22) < 16384.0) {
                           val var34: BlockPos = var29.blockPosition()
                           if (var21.hasChunkAt(var34)) {
                              val var36: Int = var21.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, var34.getX(), var34.getZ())
                              val var39: Double = var29.getY() - var36
                              if (1.0 <= var39 && var39 <= 18.0) {
                                 val var40: BlockState = var21.getBlockState(BlockPos(var34.getX(), var36 - 1, var34.getZ()))
                                 if (!var40.isAir()) {
                                    val var41: Byte = 3

                                    for (int var18 = 0; var18 < var41; var18++) {
                                       var21.addParticle(
                                          (BlockParticleOption(ParticleTypes.BLOCK, var40)) as ParticleOptions,
                                          var29.getX() + (var18 - 1).toDouble() * 1.2,
                                          var36.toDouble() + 0.06,
                                          var29.getZ(),
                                          (var18 - 1).toDouble() * 0.07,
                                          0.06,
                                          0.0
                                       )
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               loops.entrySet().removeIf(DistantVehicleAudio::tick$lambda$7)
            }
         }
      }
   }

   @JvmStatic
   fun `tick$lambda$0`(`$eye`: Vec3, it: FarVehicleStore.Entry): Boolean {
      return !it.getCurrent().getWreck() && it.getCurrent().getPower() > 0.01F && it.getCurrent().distanceSquared(`$eye`.x, `$eye`.y, `$eye`.z) <= 2560000.0
   }

   @JvmStatic
   fun `tick$lambda$6`(`$wanted`: HashSet, `$mc`: Minecraft, var2: Entry): Boolean {
      var var10000: Any = var2.getKey()
      val id: UUID = var10000 as UUID
      var10000 = var2.getValue()
      val sound: DistantVehicleAudio.EngineLoop = var10000 as DistantVehicleAudio.EngineLoop
      val var6: Boolean
      if (!`$wanted`.contains(id)) {
         `$mc`.getSoundManager().stop(sound as SoundInstance)
         var6 = true
      } else {
         var6 = false
      }

      return var6
   }

   @JvmStatic
   fun `tick$lambda$7`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   private class EngineLoop(vehicle: VehicleEntity, sound: SoundEvent, jet: Boolean, authoredRange: Float? = null) : AbstractTickableSoundInstance(
            sound, SoundSource.NEUTRAL, RandomSource.create()
         ),
      DopplerSound,
      VehicleAudioMix.Tagged {
      public final var vehicle: VehicleEntity
         internal set

      public final val jet: Boolean
      public final val authoredRange: Float?

      init {
         this.vehicle = vehicle
         this.jet = jet
         this.authoredRange = authoredRange
         this.looping = true
         this.delay = 0
         this.attenuation = Attenuation.NONE
         this.volume = 0.0F
      }

      public override fun vehicleMixCategory(): Category? {
         return VehicleAudioMix.engineOf(this.vehicle)
      }

      public override fun dopplerVelocity(): Vec3? {
         val moved: Vec3 = SpatialDoppler.entityVelocity(this.vehicle)
         return if (moved.lengthSqr() > 1.0E-8) moved else this.vehicle.getDeltaMovement()
      }

      public open fun canStartSilent(): Boolean {
         return true
      }

      public open fun tick() {
         val mc: Minecraft = Minecraft.getInstance()
         if (this.vehicle.level() === mc.level && !this.vehicle.isRemoved() && !this.vehicle.isWreck()) {
            this.x = this.vehicle.getX()
            this.y = this.vehicle.getY()
            this.z = this.vehicle.getZ()
            val distance: Double = this.vehicle.position().subtract(mc.gameRenderer.getMainCamera().getPosition()).length()
            val speed: Double = this.vehicle.getDeltaMovement().length()
            val nearFade: Double = RangesKt.coerceIn((distance - 64.toDouble()) / 96.toDouble(), 0.0, 1.0)
            val rangeFade: Double = RangesKt.coerceIn(1.toDouble() - distance / (double)(if (this.jet) 1600 else 512), 0.0, 1.0)
            this.volume = if (this.authoredRange != null)
               (float)(SpatialAudioPlayer.gainAt(distance, this.authoredRange.floatValue().toDouble()) * 0.85)
               else
               (float)(
                  (if (this.jet) 0.24 else 0.16) * nearFade * rangeFade * rangeFade
                     + (if (this.jet && speed > 1.5) 0.35 * RangesKt.coerceIn(1.toDouble() - distance / 128.toDouble(), 0.0, 1.0) else 0.0)
               )
            this.pitch = (float)(0.75 + Math.min(0.3, speed * 0.08))
         } else {
            this.stop()
         }
      }
   }
}
