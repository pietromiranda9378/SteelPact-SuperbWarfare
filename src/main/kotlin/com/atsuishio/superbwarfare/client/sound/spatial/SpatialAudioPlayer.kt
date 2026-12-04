package com.atsuishio.superbwarfare.client.sound.spatial

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.audio.ImpactCueLimiter
import com.atsuishio.superbwarfare.api.audio.SpatialAudio
import com.atsuishio.superbwarfare.api.audio.SpatialAudio.Category
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.atsuishio.superbwarfare.client.sound.AttributedVehicleSound
import com.atsuishio.superbwarfare.client.sound.VehicleAudioMix
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.network.message.receive.SpatialAudioMessage
import java.util.ArrayList
import java.util.Arrays
import java.util.HashMap
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance
import net.minecraft.client.resources.sounds.SoundInstance
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3

public object SpatialAudioPlayer {
   public const val REFERENCE_DISTANCE: Double = 6.0
   public const val SOUND_BLOCKS_PER_TICK: Double = 17.165
   private const val MIN_AUDIBLE: Float = 0.012F
   public const val VOICE_HALF_LIFE_SECONDS: Double = 0.5
   private final val active: Array<ArrayList<com.atsuishio.superbwarfare.client.sound.spatial.SpatialAudioPlayer.OneShot>>
   private final val lastPlayed: HashMap<Long, Long>
   private final val impacts: ImpactCueLimiter

   @JvmStatic
   public fun gainAt(distance: Double, maxRange: Double): Double {
      return Math.sqrt(6.0 / Math.max(distance, 6.0)) * (1.0 - INSTANCE.smoothstep(0.75 * maxRange, maxRange, distance))
   }

   @JvmStatic
   public fun bandWeights(distance: Double, nearRange: Double, farRange: Double, maxRange: Double): DoubleArray {
      val near: Double = 1.0 - INSTANCE.smoothstep(nearRange - 0.15 * maxRange / 2.toDouble(), nearRange + 0.15 * maxRange / 2.toDouble(), distance)
      val veryFar: Double = INSTANCE.smoothstep(farRange - 0.15 * maxRange / 2.toDouble(), farRange + 0.15 * maxRange / 2.toDouble(), distance)
      return new double[]{near, RangesKt.coerceAtLeast(1.0 - near - veryFar, 0.0), veryFar}
   }

   @JvmStatic
   public fun remap(weights: DoubleArray, present: BooleanArray): DoubleArray {
      val var10000: DoubleArray = Arrays.copyOf(weights, weights.length)
      val out: DoubleArray = var10000
      val order: Array<IntArray> = new int[][]{{1, 2}, if (weights[2] > weights[0]) new int[]{2, 0} else new int[]{0, 2}, {1, 0}}

      for (int i = 0; i < 3; i++) {
         if (!present[var13] && out[var13] != 0.0) {
            val `$this$firstOrNull$iv`: IntArray = order[var13]
            var var8: Int = 0
            val var9: Int = `$this$firstOrNull$iv`.length

            while (true) {
               if (var8 >= var9) {
                  var18 = null
                  break
               }

               val `element$iv`: Int = `$this$firstOrNull$iv`[var8]
               if (present[`$this$firstOrNull$iv`[var8]]) {
                  var18 = `element$iv`
                  break
               }

               var8++
            }

            if (var18 != null) {
               val var17: Int = var18
               out[var17] += out[var13]
               out[var13] = 0.0
            }
         }
      }

      return out
   }

   private fun smoothstep(a: Double, b: Double, x: Double): Double {
      if (b <= a) {
         return if (x >= b) 1.0 else 0.0
      } else {
         val t: Double = RangesKt.coerceIn((x - a) / (b - a), 0.0, 1.0)
         return t * t * (3 - 2 * t)
      }
   }

   @JvmStatic
   public fun voiceWeight(level: Float, ageSeconds: Double): Double {
      return level * Math.pow(0.5, Math.max(ageSeconds, 0.0) / 0.5)
   }

   public fun handle(message: SpatialAudioMessage) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != null) {
         val level: ClientLevel = mc.level
         if (mc.player != null) {
            val player: LocalPlayer = mc.player
            val pos: Vec3 = Vec3(message.getX(), message.getY(), message.getZ())
            val source: Entity = if (message.getSourceId() >= 0) level.getEntity(message.getSourceId()) else null
            val isOperator: Boolean = message.getOperatorId() >= 0 && player.getId() == message.getOperatorId()
            val isCrew: Boolean = source != null && player.getVehicle() != null && player.getRootVehicle() === source.getRootVehicle()
            val mix: java.util.List = SpatialAudio.Category.getEntries() as java.util.List
            val camera: Int = message.getCategory()
            val category: SpatialAudio.Category = (if (0 <= camera && camera < mix.size()) mix.get(camera) else SpatialAudio.Category.WEAPON) as SpatialAudio.Category
            val var37: VehicleAudioMix.Category
            if (category === SpatialAudio.Category.WEAPON) {
               val var27: VehicleSettingsCategory = VehicleSettingsCategory.Companion.fromWire(message.getVehicleCategory())
               var37 = if (var27 != null) VehicleAudioMix.firing(var27) else null
            } else {
               var37 = null
            }

            val var26: VehicleAudioMix.Category = var37
            if (!isOperator && !isCrew) {
               val var30: Double = mc.gameRenderer.getMainCamera().getPosition().distanceTo(pos)
               if (!(var30 > message.getMaxRange())) {
                  val var32: Double = gainAt(var30, message.getMaxRange().toDouble()) * message.getGain()
                  if (!(var32 < 0.012F)) {
                     val slots: Array<ResourceLocation> = new ResourceLocation[]{message.getNear(), message.getFar(), message.getVeryFar()}
                     val var39: DoubleArray = bandWeights(var30, message.getNearRange().toDouble(), message.getFarRange().toDouble(), message.getMaxRange().toDouble())
                     var velocity: Int = 0
                     val delay: BooleanArray = new boolean[3]

                     for (; velocity < 3; velocity++) {
                        delay[velocity] = slots[velocity] != null
                     }

                     val var33: DoubleArray = remap(var39, delay)
                     val var34: Vec3 = if (source != null) SpatialDoppler.entityVelocity(source) else null
                     val var35: Int = (var30 / 17.165).toInt()

                     for (int i = 0; i < 3; i++) {
                        val var41: ResourceLocation = slots[i]
                        if (slots[i] != null) {
                           val volume: Float = (var32 * var33[i]).toFloat()
                           if (!((var32 * var33[i]).toFloat() < 0.012F)) {
                              if (var35 > 0) {
                                 Mod.Companion
                                    .queueClientWork(
                                       var35,
                                       new SpatialAudioPlayer$handle$$inlined$queueClientWorkIfDelayed$1(
                                          level, category, var41, pos, volume, message, var34, var26
                                       )
                                    )
                              } else if (Minecraft.getInstance().level === level) {
                                 access$play(INSTANCE, category, var41, pos, volume, message.getPitch(), var34, false, message, var26)
                              }
                           }
                        }
                     }
                  }
               }
            } else {
               val var28: Boolean = mc.options.getCameraType().isFirstPerson() || ClientEventHandler.zoomVehicle
               var var38: ResourceLocation
               if (var28) {
                  var38 = message.getFirstPerson()
                  if (var38 == null) {
                     var38 = message.getNear()
                     if (var38 == null) {
                        var38 = message.getFar()
                        if (var38 == null) {
                           var38 = message.getVeryFar()
                        }
                     }
                  }
               } else {
                  var38 = message.getNear()
                  if (var38 == null) {
                     var38 = message.getFirstPerson()
                     if (var38 == null) {
                        var38 = message.getFar()
                        if (var38 == null) {
                           var38 = message.getVeryFar()
                        }
                     }
                  }
               }

               if (var38 != null) {
                  this.play(
                     category,
                     var38,
                     pos,
                     RangesKt.coerceAtMost(message.getGain(), 1.0F),
                     message.getPitch(),
                     null,
                     var28 && message.getFirstPerson() != null,
                     message,
                     var37
                  )
               }
            }
         }
      }
   }

   private fun play(
      category: Category,
      sound: ResourceLocation,
      pos: Vec3,
      volume: Float,
      pitch: Float,
      velocity: Vec3?,
      relative: Boolean,
      message: SpatialAudioMessage,
      mix: com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category? = null
   ) {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.level != null) {
         val level: ClientLevel = mc.level
         val key: Long = message.getSourceId().toLong() shl 32 xor sound.hashCode()
         val now: Long = level.getGameTime()
         if (message.getSourceId() >= 0) {
            val var10000: java.lang.Long = lastPlayed.put(key, now)
            if (var10000 != null) {
               if (var10000 == now) {
                  return
               }
            }
         }

         if (lastPlayed.size() > 512) {
            lastPlayed.entrySet().removeIf(SpatialAudioPlayer::play$lambda$5)
         }

         if (category != SpatialAudio.Category.EXPLOSION || message.getSourceId() >= 0 || impacts.admit(sound.hashCode(), pos.x, pos.y, pos.z, now)) {
            val voices: ArrayList = active[category.ordinal()]
            voices.removeIf(SpatialAudioPlayer::play$lambda$7)
            if (voices.size() >= category.getCap()) {
               val instance: Long = System.nanoTime()
               val `iterator$iv`: java.util.Iterator = voices.iterator()
               var var34: Any
               if (!`iterator$iv`.hasNext()) {
                  var34 = null
               } else {
                  var `minElem$iv`: Any = `iterator$iv`.next()
                  if (!`iterator$iv`.hasNext()) {
                     var34 = (SpatialAudioPlayer.OneShot)`minElem$iv`
                  } else {
                     var var31: Double = (`minElem$iv` as SpatialAudioPlayer.OneShot).weight(instance)

                     do {
                        val var32: Any = `iterator$iv`.next()
                        val var33: Double = (var32 as SpatialAudioPlayer.OneShot).weight(instance)
                        if (java.lang.Double.compare(var31, var33) > 0) {
                           `minElem$iv` = var32
                           var31 = var33
                        }
                     } while (iterator$iv.hasNext())

                     var34 = (SpatialAudioPlayer.OneShot)`minElem$iv`
                  }
               }

               var34 = var34
               if (var34 == null) {
                  return
               }

               if (var34.weight(instance) >= volume) {
                  return
               }

               var34.cut()
               voices.remove(var34)
            }

            val var10002: SoundEvent = SoundEvent.createVariableRangeEvent(sound)
            val var30: SpatialAudioPlayer.OneShot = SpatialAudioPlayer.OneShot(var10002, volume, pitch, pos, velocity, relative, message, mix)
            voices.add(var30)
            mc.getSoundManager().play(var30 as SoundInstance)
         }
      }
   }

   public fun clear() {
      for (ArrayList list : active) {
         list.clear()
      }

      lastPlayed.clear()
      impacts.clear()
   }

   @JvmStatic
   fun `play$lambda$4`(`$now`: Long, it: Entry): Boolean {
      val var10001: Any = it.getValue()
      return `$now` - (var10001 as java.lang.Number).longValue() > 40L
   }

   @JvmStatic
   fun `play$lambda$5`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun `play$lambda$6`(it: SpatialAudioPlayer.OneShot): Boolean {
      return it.finished()
   }

   @JvmStatic
   fun `play$lambda$7`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   @JvmStatic
   fun {
      var var0: Int = 0
      val var1: Int = SpatialAudio.Category.getEntries().size()

      val var2: Array<ArrayList>
      for (var2 = new ArrayList[var1]; var0 < var1; var0++) {
         var2[var0] = ArrayList()
      }

      active = var2
      lastPlayed = new HashMap<>()
      impacts = ImpactCueLimiter(0L, 0, 3, null)
   }

   public class OneShot(event: SoundEvent,
         level: Float,
         pitch: Float,
         pos: Vec3,
         velocity: Vec3?,
         relative: Boolean,
         origin: SpatialAudioMessage,
         mix: com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category? = null
      ) : AbstractTickableSoundInstance(event, SoundSource.BLOCKS, RandomSource.create()),
      DopplerSound,
      AttributedVehicleSound,
      VehicleAudioMix.Tagged {
      public final val level: Float
      private final val velocity: Vec3?
      private final val origin: SpatialAudioMessage
      private final val mix: com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category?
      private final val started: Long

      init {
         this.level = level
         this.velocity = velocity
         this.origin = origin
         this.mix = mix
         this.started = System.nanoTime()
         this.volume = this.level
         this.pitch = pitch
         this.looping = false
         this.delay = 0
         this.relative = relative
         this.attenuation = Attenuation.NONE
         if (relative) {
            this.x = 0.0
            this.y = 0.0
            this.z = 0.0
         } else {
            this.x = pos.x
            this.y = pos.y
            this.z = pos.z
         }
      }

      public override fun vehicleMixCategory(): com.atsuishio.superbwarfare.client.sound.VehicleAudioMix.Category? {
         return this.mix
      }

      public open fun tick() {
      }

      public override fun dopplerVelocity(): Vec3? {
         return this.velocity
      }

      public override fun eliteSourceEntity(): UUID? {
         return null
      }

      public override fun eliteWeapon(): String? {
         return this.origin.getWeapon()
      }

      public override fun eliteChannel(): String {
         return "spatial"
      }

      public fun cut() {
         this.stop()
         Minecraft.getInstance().getSoundManager().stop(this as SoundInstance)
      }

      public fun weight(nanos: Long): Double {
         return SpatialAudioPlayer.voiceWeight(this.level, (nanos - this.started).toDouble() / 1.0E9)
      }

      public fun finished(): Boolean {
         return this.isStopped() || !Minecraft.getInstance().getSoundManager().isActive(this as SoundInstance) && System.nanoTime() - this.started > 250000000L
      }
   }
}
